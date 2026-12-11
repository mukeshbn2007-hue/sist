package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.PageResponse;
import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.dto.StatusCount;
import com.time.approvalworkflow.exception.BadRequestException;
import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.ResourceNotFoundException;
import com.time.approvalworkflow.model.Actor;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.Category;
import com.time.approvalworkflow.model.Counter;
import com.time.approvalworkflow.model.Decision;
import com.time.approvalworkflow.model.HistoryEntry;
import com.time.approvalworkflow.model.Priority;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.Sla;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.model.UserRef;
import com.time.approvalworkflow.model.WorkflowConfig;
import com.time.approvalworkflow.repository.ApprovalRequestRepository;
import com.time.approvalworkflow.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * The approval workflow: create, edit, submit, decide, close, archive, delete and the SLA escalation job.
 *
 * Every state change is a "guarded update": all the rules (owner, current status, not deleted) are part of the
 * MongoDB filter and all the changes happen in one atomic findAndModify. If nothing matched, a rule failed, and
 * {@link #diagnose} reads the document once to explain which one. There is no read-then-write gap in which a second
 * request could slip in.
 */
@Service
public class RequestWorkflowService {

    private static final List<RequestStatus> OPEN = Arrays.asList(RequestStatus.PENDING, RequestStatus.ESCALATED);
    private static final List<RequestStatus> DECIDED = Arrays.asList(RequestStatus.APPROVED, RequestStatus.REJECTED);
    private static final FindAndModifyOptions RETURN_NEW = FindAndModifyOptions.options().returnNew(true);

    private final MongoTemplate mongoTemplate;
    private final ApprovalRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final WorkflowConfigService configService;
    private final AuditService auditService;
    private final Clock clock;

    public RequestWorkflowService(MongoTemplate mongoTemplate, ApprovalRequestRepository requestRepository,
                                  UserRepository userRepository, WorkflowConfigService configService,
                                  AuditService auditService, Clock clock) {
        this.mongoTemplate = mongoTemplate;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.configService = configService;
        this.auditService = auditService;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ create / edit / delete

    public ApprovalRequest createRequest(User actor, RequestInputDTO dto) {
        if (actor.getRole() != Role.USER) {
            throw new ForbiddenException("Only a USER can create requests");
        }
        Instant now = clock.instant();

        ApprovalRequest request = new ApprovalRequest();
        request.setRequestNo(nextRequestNumber(now));
        request.setTitle(dto.getTitle().trim());
        request.setDescription(dto.getDescription() == null ? null : dto.getDescription().trim());
        request.setCategory(dto.getCategory());
        request.setPriority(dto.getPriority());
        request.setStatus(RequestStatus.DRAFT);
        request.setCreatedBy(new UserRef(actor.getId(), actor.getName()));
        request.getHistory().add(new HistoryEntry("CREATED", null, RequestStatus.DRAFT, Actor.of(actor), null, now));
        request.setCreatedAt(now);
        request.setUpdatedAt(now);
        request.setVersion(0L);

        ApprovalRequest saved = mongoTemplate.insert(request);
        auditService.log(actor, "REQUEST_CREATED", "REQUEST", saved.getRequestNo(),
                details("title", saved.getTitle(), "priority", saved.getPriority().name()));
        return saved;
    }

    public ApprovalRequest updateRequest(User actor, String requestNo, RequestInputDTO dto) {
        Instant now = clock.instant();
        Query query = Query.query(ownedBy(requestNo, actor).and("status").is(RequestStatus.DRAFT));
        Update update = new Update()
                .set("title", dto.getTitle().trim())
                .set("description", dto.getDescription() == null ? null : dto.getDescription().trim())
                .set("category", dto.getCategory())
                .set("priority", dto.getPriority())
                .set("updatedAt", now)
                .inc("version", 1);

        ApprovalRequest updated = mongoTemplate.findAndModify(query, update, RETURN_NEW, ApprovalRequest.class);
        if (updated == null) {
            throw diagnose(requestNo, "edit", isOwner(actor), "Only the creator can edit this request",
                    RequestStatus.DRAFT);
        }
        auditService.log(actor, "REQUEST_UPDATED", "REQUEST", requestNo, details("title", updated.getTitle()));
        return updated;
    }

    /** Soft delete: a DRAFT is only flagged as deleted, so the audit trail keeps pointing at a real document. */
    public void deleteRequest(User actor, String requestNo) {
        Instant now = clock.instant();
        Query query = Query.query(ownedBy(requestNo, actor).and("status").is(RequestStatus.DRAFT));
        Update update = new Update().set("deleted", true).set("deletedAt", now).set("updatedAt", now).inc("version", 1);

        ApprovalRequest deleted = mongoTemplate.findAndModify(query, update, RETURN_NEW, ApprovalRequest.class);
        if (deleted == null) {
            throw diagnose(requestNo, "delete", isOwner(actor), "Only the creator can delete this request",
                    RequestStatus.DRAFT);
        }
        auditService.log(actor, "REQUEST_DELETED", "REQUEST", requestNo, details());
    }

    // ------------------------------------------------------------------ submit (3 steps)

    /**
     * SUBMIT in three steps: (1) reserve one of the user's active-request slots with a conditional $inc,
     * (2) move DRAFT to PENDING with a guarded update, (3) if step 2 fails, give the slot back (compensation).
     */
    public ApprovalRequest submitRequest(User actor, String requestNo) {
        WorkflowConfig config = configService.getConfig();
        ApprovalRequest current = findVisibleByNumber(requestNo);
        if (!actor.getId().equals(current.getCreatedBy().getUserId())) {
            throw new ForbiddenException("Only the creator can submit this request");
        }
        if (current.getStatus() != RequestStatus.DRAFT) {
            throw new BusinessRuleException("Cannot submit a request in status " + current.getStatus()
                    + " (allowed: [DRAFT])");
        }

        // Step 1: reserve a slot. The limit check and the increment are ONE atomic operation.
        int max = config.getMaxActiveRequestsPerUser();
        Query slot = Query.query(Criteria.where("_id").is(actor.getId()).and("activeRequestCount").lt(max));
        User reserved = mongoTemplate.findAndModify(slot, new Update().inc("activeRequestCount", 1),
                RETURN_NEW, User.class);
        if (reserved == null) {
            throw new BusinessRuleException("Active request limit reached: at most " + max
                    + " PENDING or ESCALATED request(s) per user");
        }

        ApprovalRequest updated;
        try {
            UserRef reviewer = pickReviewer();
            Instant now = clock.instant();
            Integer hours = config.getSlaHours().get(current.getPriority().name());
            if (hours == null) {
                throw new BusinessRuleException("No SLA hours configured for priority " + current.getPriority());
            }
            Sla sla = new Sla(now.plus(Duration.ofHours(hours)), false, null);

            // Step 2: the guarded transition DRAFT -> PENDING.
            Query query = Query.query(ownedBy(requestNo, actor).and("status").is(RequestStatus.DRAFT));
            Update update = new Update()
                    .set("status", RequestStatus.PENDING)
                    .set("assignedReviewer", reviewer)
                    .set("submittedAt", now)
                    .set("sla", sla)
                    .set("updatedAt", now)
                    .inc("version", 1)
                    .push("history", new HistoryEntry("SUBMITTED", RequestStatus.DRAFT, RequestStatus.PENDING,
                            Actor.of(actor), null, now));
            updated = mongoTemplate.findAndModify(query, update, RETURN_NEW, ApprovalRequest.class);
            if (updated == null) {
                throw diagnose(requestNo, "submit", isOwner(actor), "Only the creator can submit this request",
                        RequestStatus.DRAFT);
            }
        } catch (RuntimeException ex) {
            // Step 3: compensation. Give the reserved slot back, then report the original problem.
            releaseSlot(actor.getId());
            throw ex;
        }

        auditService.log(actor, "REQUEST_SUBMITTED", "REQUEST", requestNo,
                details("reviewer", updated.getAssignedReviewer().getName(),
                        "dueAt", String.valueOf(updated.getSla().getDueAt())));
        return updated;
    }

    // ------------------------------------------------------------------ decide / close / archive

    public ApprovalRequest decide(User actor, String requestNo, boolean approve, String reason) {
        if (actor.getRole() == Role.USER) {
            throw new ForbiddenException("Only a REVIEWER or an ADMIN can decide a request");
        }
        if (!approve && (reason == null || reason.trim().isEmpty())) {
            throw new BadRequestException("A reason is required to reject a request");
        }
        Instant now = clock.instant();
        RequestStatus outcome = approve ? RequestStatus.APPROVED : RequestStatus.REJECTED;
        String cleanReason = reason == null || reason.trim().isEmpty() ? null : reason.trim();

        Criteria criteria = baseCriteria(requestNo).and("status").in(OPEN);
        if (actor.getRole() == Role.REVIEWER) {
            criteria = criteria.and("assignedReviewer.userId").is(actor.getId());
        }
        Update update = new Update()
                .set("status", outcome)
                .set("decision", new Decision(outcome, Actor.of(actor), cleanReason, now))
                .set("updatedAt", now)
                .inc("version", 1)
                .push("history", new HistoryEntry(approve ? "APPROVED" : "REJECTED", null, outcome,
                        Actor.of(actor), cleanReason, now));

        ApprovalRequest decided = mongoTemplate.findAndModify(Query.query(criteria), update, RETURN_NEW,
                ApprovalRequest.class);
        if (decided == null) {
            throw diagnose(requestNo, approve ? "approve" : "reject", isAssignedReviewerOrAdmin(actor),
                    "Only the assigned reviewer or an ADMIN can decide this request",
                    RequestStatus.PENDING, RequestStatus.ESCALATED);
        }
        releaseSlot(decided.getCreatedBy().getUserId());
        auditService.log(actor, approve ? "REQUEST_APPROVED" : "REQUEST_REJECTED", "REQUEST", requestNo,
                details("reason", cleanReason));
        return decided;
    }

    public ApprovalRequest closeRequest(User actor, String requestNo, String remarks) {
        if (actor.getRole() == Role.REVIEWER) {
            throw new ForbiddenException("Only the creator or an ADMIN can close a request");
        }
        Instant now = clock.instant();
        Criteria criteria = baseCriteria(requestNo).and("status").in(DECIDED);
        if (actor.getRole() == Role.USER) {
            criteria = criteria.and("createdBy.userId").is(actor.getId());
        }
        Update update = new Update()
                .set("status", RequestStatus.CLOSED)
                .set("closedAt", now)
                .set("updatedAt", now)
                .inc("version", 1)
                .push("history", new HistoryEntry("CLOSED", null, RequestStatus.CLOSED, Actor.of(actor), remarks, now));

        ApprovalRequest closed = mongoTemplate.findAndModify(Query.query(criteria), update, RETURN_NEW,
                ApprovalRequest.class);
        if (closed == null) {
            throw diagnose(requestNo, "close", isOwnerOrAdmin(actor), "Only the creator or an ADMIN can close this request",
                    RequestStatus.APPROVED, RequestStatus.REJECTED);
        }
        auditService.log(actor, "REQUEST_CLOSED", "REQUEST", requestNo, details());
        return closed;
    }

    public ApprovalRequest archiveRequest(User actor, String requestNo) {
        if (actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only an ADMIN can archive a request");
        }
        Instant now = clock.instant();
        Query query = Query.query(baseCriteria(requestNo).and("status").is(RequestStatus.CLOSED)
                .and("archived").is(false));
        Update update = new Update().set("archived", true).set("archivedAt", now).set("updatedAt", now)
                .inc("version", 1);

        ApprovalRequest archived = mongoTemplate.findAndModify(query, update, RETURN_NEW, ApprovalRequest.class);
        if (archived == null) {
            throw diagnose(requestNo, "archive", r -> true, "", RequestStatus.CLOSED);
        }
        auditService.log(actor, "REQUEST_ARCHIVED", "REQUEST", requestNo, details());
        return archived;
    }

    // ------------------------------------------------------------------ reading

    public ApprovalRequest getRequest(User actor, String requestNo) {
        ApprovalRequest request = findVisibleByNumber(requestNo);
        if (!canView(actor, request)) {
            throw new ForbiddenException("You are not allowed to see request " + requestNo);
        }
        return request;
    }

    /** A USER sees own requests, a REVIEWER sees the ones assigned to them, an ADMIN sees all. */
    public PageResponse<ApprovalRequest> listRequests(User actor, RequestStatus status, Category category,
                                                      Priority priority, int page, int size) {
        Criteria criteria = scopeCriteria(actor);
        if (status != null) {
            criteria = criteria.and("status").is(status);
        }
        if (category != null) {
            criteria = criteria.and("category").is(category);
        }
        if (priority != null) {
            criteria = criteria.and("priority").is(priority);
        }
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Query query = Query.query(criteria);
        long total = mongoTemplate.count(query, ApprovalRequest.class);
        query.with(PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<ApprovalRequest> content = mongoTemplate.find(query, ApprovalRequest.class);
        return new PageResponse<>(content, safePage, safeSize, total);
    }

    /** Dashboard numbers: the same pipeline for every role, only the first $match (the scope) changes. */
    public Map<String, Object> dashboard(User actor) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(scopeCriteria(actor)),
                Aggregation.group("status").count().as("count"),
                Aggregation.project("count").and("status").previousOperation());
        List<StatusCount> rows = mongoTemplate.aggregate(aggregation, "requests", StatusCount.class)
                .getMappedResults();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (RequestStatus status : RequestStatus.values()) {
            byStatus.put(status.name(), 0L);
        }
        long total = 0;
        for (StatusCount row : rows) {
            byStatus.put(row.getStatus(), row.getCount());
            total += row.getCount();
        }
        long breached = mongoTemplate.count(Query.query(scopeCriteria(actor).and("sla.breached").is(true)),
                ApprovalRequest.class);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("byStatus", byStatus);
        result.put("slaBreached", breached);
        return result;
    }

    // ------------------------------------------------------------------ system job

    /** Marks PENDING requests whose SLA deadline has passed as ESCALATED. Safe to run twice: it is guarded. */
    public int escalateOverdue() {
        Instant now = clock.instant();
        List<ApprovalRequest> overdue = requestRepository
                .findByStatusAndSlaDueAtBeforeAndDeletedFalse(RequestStatus.PENDING, now);
        int escalated = 0;
        for (ApprovalRequest request : overdue) {
            Query query = Query.query(Criteria.where("_id").is(request.getId()).and("status")
                    .is(RequestStatus.PENDING));
            Update update = new Update()
                    .set("status", RequestStatus.ESCALATED)
                    .set("escalatedAt", now)
                    .set("sla.breached", true)
                    .set("sla.breachedAt", now)
                    .set("updatedAt", now)
                    .inc("version", 1)
                    .push("history", new HistoryEntry("ESCALATED", RequestStatus.PENDING, RequestStatus.ESCALATED,
                            Actor.system(), "SLA deadline passed", now));
            ApprovalRequest result = mongoTemplate.findAndModify(query, update, RETURN_NEW, ApprovalRequest.class);
            if (result != null) {
                escalated++;
                auditService.logSystem("REQUEST_ESCALATED", "REQUEST", result.getRequestNo(),
                        details("dueAt", String.valueOf(request.getSla().getDueAt())));
            }
        }
        return escalated;
    }

    // ------------------------------------------------------------------ helpers

    private String nextRequestNumber(Instant now) {
        int year = now.atZone(ZoneOffset.UTC).getYear();
        Query query = Query.query(Criteria.where("_id").is("requestNo-" + year));
        Counter counter = mongoTemplate.findAndModify(query, new Update().inc("seq", 1),
                FindAndModifyOptions.options().upsert(true).returnNew(true), Counter.class);
        return String.format("REQ-%d-%06d", year, counter.getSeq());
    }

    private UserRef pickReviewer() {
        List<User> reviewers = userRepository.findByRoleAndActiveTrue(Role.REVIEWER);
        if (reviewers.isEmpty()) {
            throw new BusinessRuleException("No active reviewer is available");
        }
        User best = reviewers.stream()
                .min(Comparator.comparingLong((User r) ->
                        requestRepository.countByAssignedReviewerUserIdAndStatusIn(r.getId(), OPEN))
                        .thenComparing(User::getName))
                .get();
        return new UserRef(best.getId(), best.getName());
    }

    private void releaseSlot(String userId) {
        Query query = Query.query(Criteria.where("_id").is(userId).and("activeRequestCount").gt(0));
        mongoTemplate.updateFirst(query, new Update().inc("activeRequestCount", -1), User.class);
    }

    private Criteria baseCriteria(String requestNo) {
        return Criteria.where("requestNo").is(requestNo).and("deleted").is(false);
    }

    private Criteria ownedBy(String requestNo, User actor) {
        return baseCriteria(requestNo).and("createdBy.userId").is(actor.getId());
    }

    private Criteria scopeCriteria(User actor) {
        Criteria criteria = Criteria.where("deleted").is(false);
        if (actor.getRole() == Role.USER) {
            criteria = criteria.and("createdBy.userId").is(actor.getId());
        } else if (actor.getRole() == Role.REVIEWER) {
            criteria = criteria.and("assignedReviewer.userId").is(actor.getId());
        }
        return criteria;
    }

    private ApprovalRequest findVisibleByNumber(String requestNo) {
        return requestRepository.findByRequestNo(requestNo)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + requestNo));
    }

    private boolean canView(User actor, ApprovalRequest request) {
        if (actor.getRole() == Role.ADMIN) {
            return true;
        }
        if (actor.getRole() == Role.REVIEWER) {
            return request.getAssignedReviewer() != null
                    && actor.getId().equals(request.getAssignedReviewer().getUserId());
        }
        return actor.getId().equals(request.getCreatedBy().getUserId());
    }

    private Predicate<ApprovalRequest> isOwner(User actor) {
        return r -> actor.getId().equals(r.getCreatedBy().getUserId());
    }

    private Predicate<ApprovalRequest> isOwnerOrAdmin(User actor) {
        return r -> actor.getRole() == Role.ADMIN || actor.getId().equals(r.getCreatedBy().getUserId());
    }

    private Predicate<ApprovalRequest> isAssignedReviewerOrAdmin(User actor) {
        return r -> actor.getRole() == Role.ADMIN || (r.getAssignedReviewer() != null
                && actor.getId().equals(r.getAssignedReviewer().getUserId()));
    }

    /** A guarded update matched nothing: read the document once to say which rule failed. */
    private RuntimeException diagnose(String requestNo, String action, Predicate<ApprovalRequest> actorAllowed,
                                      String deniedMessage, RequestStatus... allowedStatuses) {
        ApprovalRequest request = requestRepository.findByRequestNo(requestNo).filter(r -> !r.isDeleted())
                .orElse(null);
        if (request == null) {
            return new ResourceNotFoundException("Request not found: " + requestNo);
        }
        if (!actorAllowed.test(request)) {
            return new ForbiddenException(deniedMessage);
        }
        return new BusinessRuleException("Cannot " + action + " a request in status " + request.getStatus()
                + " (allowed: " + Arrays.toString(allowedStatuses) + ")");
    }

    private Map<String, Object> details(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), keyValues[i + 1]);
        }
        return map;
    }
}

package com.time.approvalworkflowjwt.service;

import com.time.approvalworkflowjwt.dto.DecisionDTO;
import com.time.approvalworkflowjwt.dto.RequestInputDTO;
import com.time.approvalworkflowjwt.exception.BadRequestException;
import com.time.approvalworkflowjwt.exception.BusinessRuleException;
import com.time.approvalworkflowjwt.exception.ForbiddenException;
import com.time.approvalworkflowjwt.exception.ResourceNotFoundException;
import com.time.approvalworkflowjwt.model.ApprovalRequest;
import com.time.approvalworkflowjwt.model.RequestStatus;
import com.time.approvalworkflowjwt.model.Role;
import com.time.approvalworkflowjwt.model.User;
import com.time.approvalworkflowjwt.repository.ApprovalRequestRepository;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * The workflow: a request is created PENDING by the logged-in user and is decided exactly once.
 * USERs see only their own requests; APPROVERs and ADMINs see all of them.
 */
@Service
public class RequestService {

    private final ApprovalRequestRepository requestRepository;
    private final MongoTemplate mongoTemplate;
    private final Clock clock;

    public RequestService(ApprovalRequestRepository requestRepository, MongoTemplate mongoTemplate, Clock clock) {
        this.requestRepository = requestRepository;
        this.mongoTemplate = mongoTemplate;
        this.clock = clock;
    }

    public ApprovalRequest create(User actor, RequestInputDTO input) {
        ApprovalRequest request = new ApprovalRequest();
        request.setTitle(input.getTitle().trim());
        request.setDescription(input.getDescription());
        request.setAmount(input.getAmount());
        request.setRequestedBy(actor.getId());
        request.setStatus(RequestStatus.PENDING);
        request.setCreatedAt(clock.instant());
        return requestRepository.save(request);
    }

    public List<ApprovalRequest> list(User actor, RequestStatus status) {
        if (actor.getRole() == Role.USER) {
            return status == null
                    ? requestRepository.findByRequestedByOrderByCreatedAtDesc(actor.getId())
                    : requestRepository.findByRequestedByAndStatusOrderByCreatedAtDesc(actor.getId(), status);
        }
        return status == null
                ? requestRepository.findAllByOrderByCreatedAtDesc()
                : requestRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public ApprovalRequest get(User actor, String id) {
        ApprovalRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
        if (actor.getRole() == Role.USER && !actor.getId().equals(request.getRequestedBy())) {
            throw new ForbiddenException("You can only see your own requests");
        }
        return request;
    }

    public ApprovalRequest approve(User actor, String id, DecisionDTO decision) {
        return decide(actor, id, RequestStatus.APPROVED, comment(decision));
    }

    public ApprovalRequest reject(User actor, String id, DecisionDTO decision) {
        String comment = comment(decision);
        if (comment == null || comment.trim().isEmpty()) {
            throw new BadRequestException("A comment explaining the rejection is required");
        }
        return decide(actor, id, RequestStatus.REJECTED, comment);
    }

    private String comment(DecisionDTO decision) {
        return decision == null ? null : decision.getComment();
    }

    private ApprovalRequest decide(User actor, String id, RequestStatus outcome, String comment) {
        if (actor.getRole() == Role.USER) {
            throw new ForbiddenException("Only an APPROVER or ADMIN can decide requests");
        }
        ApprovalRequest existing = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
        if (actor.getRole() == Role.APPROVER && actor.getId().equals(existing.getRequestedBy())) {
            throw new ForbiddenException("You cannot decide your own request");
        }
        // One guarded update: it only matches while the request is still PENDING, so two approvers
        // clicking at the same moment cannot both win.
        Query pending = new Query(Criteria.where("_id").is(existing.getId()).and("status").is(RequestStatus.PENDING));
        Update update = new Update()
                .set("status", outcome)
                .set("decidedBy", actor.getId())
                .set("decisionComment", comment)
                .set("decidedAt", clock.instant());
        ApprovalRequest decided = mongoTemplate.findAndModify(pending, update,
                FindAndModifyOptions.options().returnNew(true), ApprovalRequest.class);
        if (decided == null) {
            throw new BusinessRuleException("Request " + id + " has already been decided");
        }
        return decided;
    }
}

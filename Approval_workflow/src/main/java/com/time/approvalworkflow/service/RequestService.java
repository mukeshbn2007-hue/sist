package com.time.approvalworkflow.service;

import com.time.approvalworkflow.dto.DecisionDTO;
import com.time.approvalworkflow.dto.RequestInputDTO;
import com.time.approvalworkflow.exception.BadRequestException;
import com.time.approvalworkflow.exception.BusinessRuleException;
import com.time.approvalworkflow.exception.ForbiddenException;
import com.time.approvalworkflow.exception.ResourceNotFoundException;
import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.RequestStatus;
import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import com.time.approvalworkflow.repository.ApprovalRequestRepository;
import com.time.approvalworkflow.repository.UserRepository;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

/**
 * The workflow: a request is created PENDING and is decided exactly once.
 */
@Service
public class RequestService {

    private final ApprovalRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;
    private final Clock clock;

    public RequestService(ApprovalRequestRepository requestRepository, UserRepository userRepository,
                          MongoTemplate mongoTemplate, Clock clock) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
        this.clock = clock;
    }

    public ApprovalRequest create(RequestInputDTO input) {
        User requester = userRepository.findById(input.getRequestedBy())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + input.getRequestedBy()));
        ApprovalRequest request = new ApprovalRequest();
        request.setTitle(input.getTitle().trim());
        request.setDescription(input.getDescription());
        request.setAmount(input.getAmount());
        request.setRequestedBy(requester.getId());
        request.setStatus(RequestStatus.PENDING);
        request.setCreatedAt(clock.instant());
        return requestRepository.save(request);
    }

    public List<ApprovalRequest> list(RequestStatus status, String userId) {
        if (userId != null && status != null) {
            return requestRepository.findByRequestedByAndStatusOrderByCreatedAtDesc(userId, status);
        }
        if (userId != null) {
            return requestRepository.findByRequestedByOrderByCreatedAtDesc(userId);
        }
        if (status != null) {
            return requestRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return requestRepository.findAllByOrderByCreatedAtDesc();
    }

    public ApprovalRequest get(String id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
    }

    public ApprovalRequest approve(String id, DecisionDTO decision) {
        return decide(id, decision, RequestStatus.APPROVED);
    }

    public ApprovalRequest reject(String id, DecisionDTO decision) {
        if (decision.getComment() == null || decision.getComment().trim().isEmpty()) {
            throw new BadRequestException("A comment explaining the rejection is required");
        }
        return decide(id, decision, RequestStatus.REJECTED);
    }

    private ApprovalRequest decide(String id, DecisionDTO decision, RequestStatus outcome) {
        User approver = userRepository.findById(decision.getApproverId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + decision.getApproverId()));
        if (approver.getRole() == Role.USER) {
            throw new ForbiddenException("Only an APPROVER or ADMIN can decide requests");
        }
        ApprovalRequest existing = get(id);
        if (approver.getRole() == Role.APPROVER && approver.getId().equals(existing.getRequestedBy())) {
            throw new ForbiddenException("You cannot decide your own request");
        }
        // One guarded update: it only matches while the request is still PENDING, so two approvers
        // clicking at the same moment cannot both win.
        Query pending = new Query(Criteria.where("_id").is(existing.getId()).and("status").is(RequestStatus.PENDING));
        Update update = new Update()
                .set("status", outcome)
                .set("decidedBy", approver.getId())
                .set("decisionComment", decision.getComment())
                .set("decidedAt", clock.instant());
        ApprovalRequest decided = mongoTemplate.findAndModify(pending, update,
                FindAndModifyOptions.options().returnNew(true), ApprovalRequest.class);
        if (decided == null) {
            throw new BusinessRuleException("Request " + id + " has already been decided");
        }
        return decided;
    }
}

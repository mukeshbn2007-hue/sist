package com.time.approvalworkflow.repository;

import com.time.approvalworkflow.model.ApprovalRequest;
import com.time.approvalworkflow.model.RequestStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalRequestRepository extends MongoRepository<ApprovalRequest, String> {

    Optional<ApprovalRequest> findByRequestNo(String requestNo);

    long countByAssignedReviewerUserIdAndStatusIn(String reviewerId, Collection<RequestStatus> statuses);

    List<ApprovalRequest> findByStatusAndSlaDueAtBeforeAndDeletedFalse(RequestStatus status, Instant before);
}

package com.time.approvalworkflowjwt.repository;

import com.time.approvalworkflowjwt.model.ApprovalRequest;
import com.time.approvalworkflowjwt.model.RequestStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ApprovalRequestRepository extends MongoRepository<ApprovalRequest, String> {

    List<ApprovalRequest> findAllByOrderByCreatedAtDesc();

    List<ApprovalRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);

    List<ApprovalRequest> findByRequestedByOrderByCreatedAtDesc(String requestedBy);

    List<ApprovalRequest> findByRequestedByAndStatusOrderByCreatedAtDesc(String requestedBy, RequestStatus status);
}

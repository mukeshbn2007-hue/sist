package com.time.approvalworkflow.repository;

import com.time.approvalworkflow.model.WorkflowConfig;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkflowConfigRepository extends MongoRepository<WorkflowConfig, String> {
}

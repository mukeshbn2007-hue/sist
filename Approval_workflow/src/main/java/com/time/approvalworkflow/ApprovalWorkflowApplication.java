package com.time.approvalworkflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Approval Workflow REST API: users make requests, approvers approve or reject them (Spring Boot + MongoDB).
 */
@SpringBootApplication
public class ApprovalWorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApprovalWorkflowApplication.class, args);
    }
}

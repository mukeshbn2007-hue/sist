package com.time.approvalworkflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point of the Approval Workflow REST API (Spring Boot + MongoDB).
 */
@SpringBootApplication
@EnableScheduling
public class ApprovalWorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApprovalWorkflowApplication.class, args);
    }
}

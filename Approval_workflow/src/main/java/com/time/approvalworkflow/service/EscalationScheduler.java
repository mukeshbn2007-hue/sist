package com.time.approvalworkflow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Runs the SLA escalation check in the background (default every 5 minutes).
 */
@Component
public class EscalationScheduler {

    private static final Logger log = LoggerFactory.getLogger(EscalationScheduler.class);

    private final RequestWorkflowService workflowService;

    public EscalationScheduler(RequestWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @Scheduled(fixedDelayString = "${workflow.escalation-check-ms:300000}", initialDelay = 60000)
    public void escalateOverdueRequests() {
        try {
            int count = workflowService.escalateOverdue();
            if (count > 0) {
                log.info("Escalated {} overdue request(s)", count);
            }
        } catch (RuntimeException ex) {
            log.warn("Escalation check failed: {}", ex.getMessage());
        }
    }
}

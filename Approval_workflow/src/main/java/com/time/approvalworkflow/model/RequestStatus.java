package com.time.approvalworkflow.model;

/**
 * Life cycle of an approval request.
 */
public enum RequestStatus {
    DRAFT,
    PENDING,
    ESCALATED,
    APPROVED,
    REJECTED,
    CLOSED
}

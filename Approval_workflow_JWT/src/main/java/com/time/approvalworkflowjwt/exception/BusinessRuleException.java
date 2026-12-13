package com.time.approvalworkflowjwt.exception;

/**
 * Thrown when a workflow rule blocks the action (409).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}

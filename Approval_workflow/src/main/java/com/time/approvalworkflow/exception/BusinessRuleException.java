package com.time.approvalworkflow.exception;

/**
 * A workflow rule blocks the action, e.g. wrong status or limit reached (HTTP 409).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}

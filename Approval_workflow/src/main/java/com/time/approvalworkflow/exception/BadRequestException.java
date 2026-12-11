package com.time.approvalworkflow.exception;

/**
 * The request is understood but a business input rule is broken (HTTP 400).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

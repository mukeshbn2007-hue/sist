package com.time.approvalworkflow.exception;

/**
 * The caller is not identified or the user is unknown (HTTP 401).
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}

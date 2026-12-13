package com.time.approvalworkflowjwt.exception;

/**
 * Thrown when the caller is not logged in or the login is wrong (401).
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}

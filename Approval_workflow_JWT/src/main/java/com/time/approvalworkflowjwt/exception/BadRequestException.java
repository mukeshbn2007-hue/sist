package com.time.approvalworkflowjwt.exception;

/**
 * Thrown when the input is invalid (400).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

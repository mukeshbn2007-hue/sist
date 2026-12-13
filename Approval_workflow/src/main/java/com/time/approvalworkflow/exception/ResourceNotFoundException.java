package com.time.approvalworkflow.exception;

/**
 * Thrown when something does not exist (404).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

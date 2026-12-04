package com.time.usermanagement.exception;

/**
 * Thrown when a requested resource (e.g., User) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

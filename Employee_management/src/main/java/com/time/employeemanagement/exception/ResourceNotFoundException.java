package com.time.employeemanagement.exception;

/**
 * Thrown when a requested resource (e.g., Employee) cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

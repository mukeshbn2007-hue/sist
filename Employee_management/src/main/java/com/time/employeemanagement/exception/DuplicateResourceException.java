package com.time.employeemanagement.exception;

/**
 * Thrown when a unique value (employee code or email) already exists.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}

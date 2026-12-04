package com.time.usermanagement.exception;

/**
 * Thrown when attempting to create or update a resource with a duplicate unique field.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}

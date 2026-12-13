package com.time.oops;

/**
 * Thrown when a ride is moved to a state it cannot reach from where it is.
 */
public class InvalidRideStateException extends RideException {

    public InvalidRideStateException(String message) {
        super(message);
    }
}

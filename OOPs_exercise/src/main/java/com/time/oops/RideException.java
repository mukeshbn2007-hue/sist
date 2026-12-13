package com.time.oops;

/**
 * Base class of every problem the ride app reports.
 */
public class RideException extends RuntimeException {

    public RideException(String message) {
        super(message);
    }
}

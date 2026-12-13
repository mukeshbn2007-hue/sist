package com.time.oops;

/**
 * Thrown when no free driver with the requested vehicle is registered.
 */
public class NoDriverAvailableException extends RideException {

    public NoDriverAvailableException(String message) {
        super(message);
    }
}

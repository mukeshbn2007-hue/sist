package com.time.oops;

/**
 * Checked exception: a withdrawal or transfer would take the account below its allowed minimum.
 */
public class InsufficientFundsException extends Exception {

    private static final long serialVersionUID = 1L;

    private final double shortBy;

    public InsufficientFundsException(String message, double shortBy) {
        super(message);
        this.shortBy = shortBy;
    }

    public double getShortBy() {
        return shortBy;
    }
}

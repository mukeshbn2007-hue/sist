package com.time.oops;

/**
 * Thrown when a wallet does not hold enough money.
 */
public class InsufficientBalanceException extends RideException {

    public InsufficientBalanceException(double needed, double available) {
        super(String.format("Need Rs %.2f but the wallet has only Rs %.2f", needed, available));
    }
}

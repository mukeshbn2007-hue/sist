package com.time.oops;

/**
 * Interface: a contract that says WHAT an account can do for transfers, not HOW.
 * Any class can implement it, whatever its parent class is.
 */
public interface Transferable {

    void transferTo(Account target, double amount) throws InsufficientFundsException;

    /** Default method: shared behaviour that implementing classes get for free. */
    default String transferPolicy() {
        return "Transfers are free and instant";
    }
}

package com.time.oops;

/**
 * Another subclass of Account: no interest, but an overdraft limit. It also overrides transferPolicy().
 */
public class CurrentAccount extends Account {

    private final double overdraftLimit;

    public CurrentAccount(String holderName, double openingBalance, double overdraftLimit) {
        super("CUR", holderName, openingBalance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public double calculateMonthlyInterest() {
        return 0.0;
    }

    @Override
    protected double minimumBalance() {
        return -overdraftLimit;
    }

    @Override
    public String transferPolicy() {
        return "Transfers are free; overdraft up to " + overdraftLimit + " is allowed";
    }
}

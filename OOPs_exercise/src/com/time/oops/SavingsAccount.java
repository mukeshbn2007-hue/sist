package com.time.oops;

/**
 * INHERITANCE: SavingsAccount IS-A Account. It reuses deposit, withdraw and transfer and adds its own interest rule.
 */
public class SavingsAccount extends Account {

    private final double annualRatePercent;

    public SavingsAccount(String holderName, double openingBalance, double annualRatePercent) {
        super("SAV", holderName, openingBalance);      // call the parent constructor first
        this.annualRatePercent = annualRatePercent;
    }

    /** METHOD OVERRIDING: the parent only declared this method; here is the savings version. */
    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * annualRatePercent / 100 / 12;
    }

    @Override
    protected double minimumBalance() {
        return 500.0;       // a savings account must keep 500
    }
}

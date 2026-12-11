package com.time.oops;

import java.util.Objects;

/**
 * ABSTRACTION: Account describes what every account has and does, but leaves the interest rule to the subclasses.
 * ENCAPSULATION: the balance is private; the only way to change it is through deposit and withdraw, which validate.
 */
public abstract class Account implements Transferable {

    private static int accountsOpened = 0;      // static: one value shared by the whole class

    private final String accountNumber;         // final: cannot change after construction
    private final String holderName;
    private double balance;

    protected Account(String prefix, String holderName, double openingBalance) {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Holder name is required");
        }
        if (openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        accountsOpened++;
        this.accountNumber = String.format("%s-%04d", prefix, accountsOpened);
        this.holderName = holderName.trim();
        this.balance = openingBalance;
    }

    /** Constructor chaining: an account can be opened with a zero balance. */
    protected Account(String prefix, String holderName) {
        this(prefix, holderName, 0.0);
    }

    /** Abstract method: every concrete account type MUST define how it earns interest. */
    public abstract double calculateMonthlyInterest();

    /** The lowest balance this account type may reach. Subclasses can override (current accounts allow overdraft). */
    protected double minimumBalance() {
        return 0.0;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit must be greater than zero");
        }
        balance += amount;
    }

    /** METHOD OVERLOADING: same name, different parameters, chosen at compile time. */
    public void deposit(double amount, String note) {
        deposit(amount);
        System.out.println("   note: " + note);
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal must be greater than zero");
        }
        double available = balance - minimumBalance();
        if (amount > available) {
            throw new InsufficientFundsException(
                    "Cannot withdraw " + amount + " from " + accountNumber + ": only " + available + " available",
                    amount - available);
        }
        balance -= amount;
    }

    @Override
    public void transferTo(Account target, double amount) throws InsufficientFundsException {
        withdraw(amount);       // if this throws, the target is never touched
        target.deposit(amount);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public static int getAccountsOpened() {
        return accountsOpened;
    }

    @Override
    public String toString() {
        return String.format("%s[%s, %s, balance=%.2f]", getClass().getSimpleName(), accountNumber, holderName, balance);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Account)) {
            return false;
        }
        return accountNumber.equals(((Account) other).accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }
}

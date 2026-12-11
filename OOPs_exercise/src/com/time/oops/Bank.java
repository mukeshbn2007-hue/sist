package com.time.oops;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * COMPOSITION: a Bank HAS accounts. It only knows the Account type, so it works with every subclass
 * (polymorphism) without any if/else on the kind of account.
 */
public class Bank {

    private final String name;
    private final List<Account> accounts = new ArrayList<>();

    public Bank(String name) {
        this.name = name;
    }

    public <T extends Account> T open(T account) {     // generic method: returns the same type it receives
        accounts.add(account);
        return account;
    }

    public double totalDeposits() {
        double total = 0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    /** POLYMORPHISM: calculateMonthlyInterest() runs the version of the real object (savings or current). */
    public double totalMonthlyInterest() {
        double total = 0;
        for (Account account : accounts) {
            total += account.calculateMonthlyInterest();
        }
        return total;
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);      // encapsulation: callers cannot change our list
    }

    public String getName() {
        return name;
    }
}

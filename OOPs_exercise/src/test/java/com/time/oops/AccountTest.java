package com.time.oops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AccountTest {

    @Test
    void deposit_increasesBalance_andRejectsNonPositiveAmounts() {
        SavingsAccount account = new SavingsAccount("Asha Nair", 1_000, 6.0);

        account.deposit(500);

        assertEquals(1_500, account.getBalance(), 0.001);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(0));
        assertThrows(IllegalArgumentException.class, () -> account.deposit(-10));
    }

    @Test
    void savingsAccount_cannotGoBelowMinimumBalance() {
        SavingsAccount account = new SavingsAccount("Asha Nair", 1_000, 6.0);

        InsufficientFundsException ex =
                assertThrows(InsufficientFundsException.class, () -> account.withdraw(600));

        assertEquals(100, ex.getShortBy(), 0.001);
        assertEquals(1_000, account.getBalance(), 0.001);
    }

    @Test
    void currentAccount_allowsOverdraftUpToItsLimit() throws InsufficientFundsException {
        CurrentAccount account = new CurrentAccount("Ravi Kumar", 1_000, 2_000);

        account.withdraw(3_000);

        assertEquals(-2_000, account.getBalance(), 0.001);
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(1));
    }

    @Test
    void polymorphism_eachAccountUsesItsOwnInterestRule() {
        Account savings = new SavingsAccount("Asha Nair", 12_000, 6.0);
        Account current = new CurrentAccount("Ravi Kumar", 12_000, 0);

        assertEquals(60.0, savings.calculateMonthlyInterest(), 0.001);
        assertEquals(0.0, current.calculateMonthlyInterest(), 0.001);
    }

    @Test
    void transfer_movesMoney_andFailedTransferChangesNothing() throws InsufficientFundsException {
        Account from = new CurrentAccount("Ravi Kumar", 1_000, 0);
        Account to = new SavingsAccount("Asha Nair", 1_000, 6.0);

        from.transferTo(to, 400);

        assertEquals(600, from.getBalance(), 0.001);
        assertEquals(1_400, to.getBalance(), 0.001);
        assertThrows(InsufficientFundsException.class, () -> from.transferTo(to, 5_000));
        assertEquals(600, from.getBalance(), 0.001);
        assertEquals(1_400, to.getBalance(), 0.001);
    }

    @Test
    void accountNumbers_areUniqueAndEqualityUsesThem() {
        Account first = new SavingsAccount("Asha Nair", 0, 6.0);
        Account second = new SavingsAccount("Asha Nair", 0, 6.0);

        assertNotEquals(first.getAccountNumber(), second.getAccountNumber());
        assertNotEquals(first, second);
        assertEquals(first, first);
        assertTrue(first.getAccountNumber().startsWith("SAV-"));
    }

    @Test
    void bank_totalsAcrossAllAccountTypes() {
        Bank bank = new Bank("Test Bank");
        bank.open(new SavingsAccount("Asha Nair", 12_000, 6.0));
        bank.open(new CurrentAccount("Ravi Kumar", 3_000, 500));

        assertEquals(15_000, bank.totalDeposits(), 0.001);
        assertEquals(60.0, bank.totalMonthlyInterest(), 0.001);
        assertThrows(UnsupportedOperationException.class, () -> bank.getAccounts().clear());
    }
}

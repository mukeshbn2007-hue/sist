package com.time.oops;

/**
 * Walks through the four pillars of OOP with a small bank. Run it and read the output top to bottom.
 */
public class Main {

    public static void main(String[] args) {
        Bank bank = new Bank("TIME Bank");

        section("1. Encapsulation: the balance can only change through validated methods");
        SavingsAccount asha = bank.open(new SavingsAccount("Asha Nair", 10_000, 6.0));
        CurrentAccount ravi = bank.open(new CurrentAccount("Ravi Kumar", 2_000, 5_000));
        asha.deposit(2_500, "salary credit");                // overloaded deposit(amount, note)
        System.out.println(asha);
        try {
            asha.deposit(-50);
        } catch (IllegalArgumentException ex) {
            System.out.println("   rejected: " + ex.getMessage());
        }

        section("2. Inheritance: both accounts reuse deposit/withdraw/transfer from Account");
        System.out.println(asha.getAccountNumber() + " and " + ravi.getAccountNumber()
                + " are both Accounts: " + (asha instanceof Account && ravi instanceof Account));

        section("3. Polymorphism: same call, different behaviour per real object");
        for (Account account : bank.getAccounts()) {
            System.out.printf("   %s -> monthly interest %.2f, policy: %s%n",
                    account.getAccountNumber(), account.calculateMonthlyInterest(), account.transferPolicy());
        }
        System.out.printf("   bank total monthly interest: %.2f%n", bank.totalMonthlyInterest());

        section("4. Abstraction: Account cannot be created, only its concrete subclasses");
        // Account a = new Account("x");   // would not compile: Account is abstract
        System.out.println("   accounts opened so far (static counter): " + Account.getAccountsOpened());

        section("5. Exceptions and business rules per account type");
        try {
            asha.withdraw(12_500);       // would drop below the 500 minimum
        } catch (InsufficientFundsException ex) {
            System.out.printf("   savings: %s (short by %.2f)%n", ex.getMessage(), ex.getShortBy());
        }
        try {
            ravi.withdraw(6_000);        // allowed: goes to -4000, inside the 5000 overdraft
            System.out.println("   current: overdraft used, " + ravi);
        } catch (InsufficientFundsException ex) {
            System.out.println("   unexpected: " + ex.getMessage());
        }

        section("6. Interface: transfer through the Transferable contract");
        Transferable source = ravi;
        try {
            ravi.deposit(10_000);
            source.transferTo(asha, 3_000);
            System.out.println("   after transfer: " + asha + " | " + ravi);
            source.transferTo(asha, 100_000);
        } catch (InsufficientFundsException ex) {
            System.out.println("   transfer refused, nothing moved: " + ex.getMessage());
        }

        section("7. equals / hashCode / toString");
        System.out.println("   asha.equals(asha): " + asha.equals(asha) + ", asha.equals(ravi): " + asha.equals(ravi));
        System.out.printf("   bank total deposits: %.2f%n", bank.totalDeposits());
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("== " + title);
    }
}

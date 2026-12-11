# OOPs Exercise: Object-Oriented Programming in Java

A small bank that shows the four pillars of OOP in plain Java (a Maven project: JDK 8 or newer, no database needed).

| Concept | Where |
|---|---|
| **Encapsulation** | `Account`: private balance, changed only through validated `deposit` / `withdraw` |
| **Abstraction** | `Account` is abstract (`calculateMonthlyInterest()` has no body); `Transferable` is an interface with a default method |
| **Inheritance** | `SavingsAccount` and `CurrentAccount` extend `Account`; constructors call `super(...)` |
| **Polymorphism** | overriding (`calculateMonthlyInterest`, `minimumBalance`, `transferPolicy`), overloading (`deposit(amount)` / `deposit(amount, note)`), and `Bank` working on `Account` references |
| **Also used** | composition (`Bank` has accounts), static counter, `final` fields, constructor chaining, custom checked exception, generic method, `equals` / `hashCode` / `toString` |

## Run (Maven)

```bash
cd OOPs_exercise
mvn test                                   # 7 unit tests
mvn package                                # builds target/oops-exercise-1.0.0.jar
java -jar target/oops-exercise-1.0.0.jar   # prints the walkthrough below
```

Without Maven you can still compile by hand: `javac -d out $(find src/main/java -name '*.java')` then `java -cp out com.time.oops.Main`.
`target/` and `out/` are ignored by Git (see the root `.gitignore`).

## Files

```
OOPs_exercise/
├── pom.xml
├── README.md
└── src
    ├── main/java/com/time/oops/
    │   ├── Main.java                         runs the walkthrough
    │   ├── Bank.java                         composition + polymorphism
    │   ├── Account.java                      abstract parent
    │   ├── SavingsAccount.java               subclass: interest, minimum balance 500
    │   ├── CurrentAccount.java               subclass: no interest, overdraft
    │   ├── Transferable.java                 interface
    │   └── InsufficientFundsException.java   checked exception
    └── test/java/com/time/oops/
        └── AccountTest.java                  JUnit 5 tests
```

## Expected output

```text

== 1. Encapsulation: the balance can only change through validated methods
   note: salary credit
SavingsAccount[SAV-0001, Asha Nair, balance=12500.00]
   rejected: Deposit must be greater than zero

== 2. Inheritance: both accounts reuse deposit/withdraw/transfer from Account
SAV-0001 and CUR-0002 are both Accounts: true

== 3. Polymorphism: same call, different behaviour per real object
   SAV-0001 -> monthly interest 62.50, policy: Transfers are free and instant
   CUR-0002 -> monthly interest 0.00, policy: Transfers are free; overdraft up to 5000.0 is allowed
   bank total monthly interest: 62.50

== 4. Abstraction: Account cannot be created, only its concrete subclasses
   accounts opened so far (static counter): 2

== 5. Exceptions and business rules per account type
   savings: Cannot withdraw 12500.0 from SAV-0001: only 12000.0 available (short by 500.00)
   current: overdraft used, CurrentAccount[CUR-0002, Ravi Kumar, balance=-4000.00]

== 6. Interface: transfer through the Transferable contract
   after transfer: SavingsAccount[SAV-0001, Asha Nair, balance=15500.00] | CurrentAccount[CUR-0002, Ravi Kumar, balance=3000.00]
   transfer refused, nothing moved: Cannot withdraw 100000.0 from CUR-0002: only 8000.0 available

== 7. equals / hashCode / toString
   asha.equals(asha): true, asha.equals(ravi): false
   bank total deposits: 18500.00
```

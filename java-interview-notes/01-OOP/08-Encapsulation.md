# 08 — Encapsulation

> **Encapsulation** is the OOP principle of bundling an object's state and behavior together while restricting direct access to its internal representation, allowing the object to control how its state changes and maintain its invariants.

---

# Table of Contents

* [Part 1 — Encapsulation Fundamentals](#part-1--encapsulation-fundamentals)

    * [1. What is Encapsulation?](#1-what-is-encapsulation)
    * [2. Why Encapsulation Exists](#2-why-encapsulation-exists)
    * [3. Encapsulation vs Data Hiding](#3-encapsulation-vs-data-hiding)
    * [4. Encapsulation in Java](#4-encapsulation-in-java)
    * [5. Benefits of Encapsulation](#5-benefits-of-encapsulation)

* [Part 2 — Java Access Control](#part-2--java-access-control)

    * [6. Access Modifiers](#6-access-modifiers)
    * [7. private](#7-private)
    * [8. package-private](#8-package-private)
    * [9. protected](#9-protected)
    * [10. public](#10-public)
    * [11. Access Modifier Comparison](#11-access-modifier-comparison)

* [Part 3 — Getters, Setters and Controlled Access](#part-3--getters-setters-and-controlled-access)

    * [12. Getters](#12-getters)
    * [13. Setters](#13-setters)
    * [14. Why Getters and Setters Are Not Enough](#14-why-getters-and-setters-are-not-enough)
    * [15. Behavior Instead of State](#15-behavior-instead-of-state)
    * [16. Controlled Mutation](#16-controlled-mutation)
    * [17. Validation](#17-validation)

* [Part 4 — Encapsulation and Object State](#part-4--encapsulation-and-object-state)

    * [18. Object Invariants](#18-object-invariants)
    * [19. Constructors and Encapsulation](#19-constructors-and-encapsulation)
    * [20. final and Encapsulation](#20-final-and-encapsulation)
    * [21. Mutable State](#21-mutable-state)
    * [22. Immutable State](#22-immutable-state)
    * [23. Immutable Objects](#23-immutable-objects)

* [Part 5 — Defensive Copying](#part-5--defensive-copying)

    * [24. What is Defensive Copying?](#24-what-is-defensive-copying)
    * [25. Defensive Copy with Date](#25-defensive-copy-with-date)
    * [26. Defensive Copy with Arrays](#26-defensive-copy-with-arrays)
    * [27. Defensive Copy with Collections](#27-defensive-copy-with-collections)
    * [28. Encapsulation Leaks](#28-encapsulation-leaks)

* [Part 6 — Collections and Encapsulation](#part-6--collections-and-encapsulation)

    * [29. Returning Internal Collections](#29-returning-internal-collections)
    * [30. Unmodifiable Views](#30-unmodifiable-views)
    * [31. Immutable Collections](#31-immutable-collections)
    * [32. Collections.unmodifiableList vs List.copyOf](#32-collections.unmodifiablelist-vs-listcopyof)

* [Part 7 — Encapsulation with OOP Concepts](#part-7--encapsulation-with-oop-concepts)

    * [33. Encapsulation and Abstraction](#33-encapsulation-and-abstraction)
    * [34. Encapsulation and Inheritance](#34-encapsulation-and-inheritance)
    * [35. Encapsulation and Polymorphism](#35-encapsulation-and-polymorphism)
    * [36. Encapsulation and Composition](#36-encapsulation-and-composition)
    * [37. Encapsulation and Interfaces](#37-encapsulation-and-interfaces)

* [Part 8 — Advanced Design Principles](#part-8--advanced-design-principles)

    * [38. Tell Don't Ask](#38-tell-dont-ask)
    * [39. Law of Demeter](#39-law-of-demeter)
    * [40. Anemic Domain Model](#40-anemic-domain-model)
    * [41. Encapsulation and Coupling](#41-encapsulation-and-coupling)
    * [42. Encapsulation and Cohesion](#42-encapsulation-and-cohesion)
    * [43. Encapsulation and SOLID](#43-encapsulation-and-solid)

* [Part 9 — Encapsulation and Concurrency](#part-9--encapsulation-and-concurrency)

    * [44. Encapsulation and Thread Safety](#44-encapsulation-and-thread-safety)
    * [45. Encapsulating Synchronization](#45-encapsulating-synchronization)
    * [46. Encapsulation and Atomicity](#46-encapsulation-and-atomicity)
    * [47. Encapsulation and the Java Memory Model](#47-encapsulation-and-the-java-memory-model)
    * [48. Immutable Objects and Concurrency](#48-immutable-objects-and-concurrency)

* [Part 10 — JVM Internals](#part-10--jvm-internals)

    * [49. Encapsulation at the JVM Level](#49-encapsulation-at-the-jvm-level)
    * [50. Class File Access Flags](#50-class-file-access-flags)
    * [51. JVM Access Checks](#51-jvm-access-checks)
    * [52. Field Access Bytecodes](#52-field-access-bytecodes)
    * [53. Method Invocation and Encapsulation](#53-method-invocation-and-encapsulation)

* [Part 11 — Reflection and Strong Encapsulation](#part-11--reflection-and-strong-encapsulation)

    * [54. Reflection](#54-reflection)
    * [55. setAccessible](#55-setaccessible)
    * [56. Java Modules](#56-java-modules)
    * [57. Strong Encapsulation](#57-strong-encapsulation)

* [Part 12 — API Design](#part-12--api-design)

    * [58. Encapsulation and API Design](#58-encapsulation-and-api-design)
    * [59. Minimal Public API](#59-minimal-public-api)
    * [60. Implementation Hiding](#60-implementation-hiding)
    * [61. API Evolution](#61-api-evolution)
    * [62. Binary Compatibility](#62-binary-compatibility)

* [Part 13 — Real-World Examples](#part-13--real-world-examples)

    * [63. Bank Account](#63-bank-account)
    * [64. Money](#64-money)
    * [65. Payment](#65-payment)
    * [66. Inventory](#66-inventory)
    * [67. Cache](#67-cache)
    * [68. Rate Limiter](#68-rate-limiter)

* [Part 14 — Bad Encapsulation](#part-14--bad-encapsulation)

    * [69. Public Mutable Fields](#69-public-mutable-fields)
    * [70. Protected State](#70-protected-state)
    * [71. Unrestricted Setters](#71-unrestricted-setters)
    * [72. Returning Internal State](#72-returning-internal-state)
    * [73. Getter Explosion](#73-getter-explosion)
    * [74. Encapsulation Leaks](#74-encapsulation-leaks)

* [Part 15 — Interview Preparation](#part-15--interview-preparation)

    * [75. Beginner Questions](#75-beginner-questions)
    * [76. Intermediate Questions](#76-intermediate-questions)
    * [77. Advanced Questions](#77-advanced-questions)
    * [78. SDE-2/SDE-3 Questions](#78-sde-2sde-3-questions)
    * [79. Interview Traps](#79-interview-traps)
    * [80. Coding Problems](#80-coding-problems)

* [Part 16 — Best Practices and Revision](#part-16--best-practices-and-revision)

    * [81. Best Practices](#81-best-practices)
    * [82. Code Review Checklist](#82-code-review-checklist)
    * [83. Quick Revision](#83-quick-revision)
    * [84. Interview Cheat Sheet](#84-interview-cheat-sheet)
    * [85. Final Mental Model](#85-final-mental-model)

---

# Part 1 — Encapsulation Fundamentals

## 1. What is Encapsulation?

Encapsulation is one of the four fundamental concepts of Object-Oriented Programming:

1. Encapsulation
2. Abstraction
3. Inheritance
4. Polymorphism

Encapsulation means:

> **Bundling data and the operations that manipulate that data into a single unit while controlling access to the internal state.**

In Java, that unit is generally a class.

### Example

```java
public class BankAccount {

    private double balance;

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be positive"
            );
        }

        balance += amount;
    }

    public double getBalance() {
        return balance;
    }
}
```

The field:

```java
private double balance;
```

cannot be directly modified from outside the class.

Instead:

```java
account.deposit(1000);
```

is used.

The class controls how the state changes.

---

## 2. Why Encapsulation Exists

Without encapsulation:

```java
class BankAccount {

    public double balance;
}
```

Any caller can do:

```java
account.balance = -100000;
```

The class has no control over its own state.

With encapsulation:

```java
class BankAccount {

    private double balance;

    public void withdraw(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        if (amount > balance) {
            throw new IllegalStateException(
                    "Insufficient balance"
            );
        }

        balance -= amount;
    }
}
```

The class protects its invariant.

---

## 3. Encapsulation vs Data Hiding

These concepts are closely related but not identical.

### Encapsulation

Focuses on:

```text
Bundling state + behavior
+
Controlling access
+
Maintaining invariants
```

### Data Hiding

Focuses primarily on:

```text
Preventing direct access to implementation details
```

Example:

```java
public class User {

    private String passwordHash;

    public boolean verifyPassword(String password) {
        // Internal implementation
        return true;
    }
}
```

The password hash is hidden.

The behavior is exposed:

```java
verifyPassword(...)
```

### Relationship

```text
                    Encapsulation
                         |
          +--------------+--------------+
          |              |              |
      State +        Controlled      Data
      Behavior          Access       Hiding
```

---

## 4. Encapsulation in Java

Java supports encapsulation using:

* Classes
* Access modifiers
* `private`
* `protected`
* package-private
* `public`
* Constructors
* Methods
* Interfaces
* Immutable objects
* Defensive copying
* Packages
* Modules

A common implementation is:

```java
public class Employee {

    private String name;
    private double salary;

    public String getName() {
        return name;
    }

    public void setName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid name"
            );
        }

        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void increaseSalary(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        salary += amount;
    }
}
```

---

## 5. Benefits of Encapsulation

### 5.1 Data Protection

Prevents uncontrolled modification.

### 5.2 Validation

Invalid state can be rejected.

### 5.3 Invariant Protection

The object can guarantee rules about its state.

### 5.4 Reduced Coupling

Clients depend on behavior instead of implementation details.

### 5.5 Maintainability

Internal implementation can change without changing callers.

### 5.6 Better API Design

Only required operations are exposed.

### 5.7 Testability

Business rules are centralized.

### 5.8 Concurrency Control

Synchronization and state changes can be encapsulated.

### 5.9 Security

Sensitive implementation details can remain inaccessible.

### 5.10 Abstraction

Clients can interact with an object without understanding its internal implementation.

---

# Part 2 — Java Access Control

## 6. Access Modifiers

Java has four effective access levels:

```text
private
package-private
protected
public
```

Example:

```java
class Example {

    private int a;

    int b;

    protected int c;

    public int d;
}
```

---

## 7. private

`private` provides the strongest class-level access restriction.

```java
class User {

    private String password;
}
```

Only the declaring class can directly access the field.

```java
class User {

    private String password;

    public void changePassword(String password) {
        this.password = password;
    }
}
```

Outside code cannot do:

```java
user.password = "secret";
```

---

## 8. package-private

If no modifier is specified:

```java
class User {

    String name;
}
```

the member has package-private access.

It can be accessed by classes in the same package.

```text
Same class        -> Yes
Same package      -> Yes
Different package -> No
```

Package-private is useful for keeping implementation details within a package.

---

## 9. protected

```java
class Parent {

    protected int value;
}
```

`protected` allows:

* Same class
* Same package
* Subclass access

However, `protected` exposes implementation details to subclasses.

Therefore:

> Prefer `private` unless subclass access is intentionally part of the design.

---

## 10. public

```java
public class PaymentService {

    public void processPayment() {
    }
}
```

Public members are accessible from anywhere allowed by Java's type/package/module rules.

Every public member potentially becomes part of your API contract.

---

## 11. Access Modifier Comparison

| Modifier        | Same Class | Same Package |             Subclass | Other Package |
| --------------- | ---------: | -----------: | -------------------: | ------------: |
| `private`       |        Yes |           No |     No direct access |            No |
| package-private |        Yes |          Yes | Yes, if same package |            No |
| `protected`     |        Yes |          Yes |                  Yes |       Limited |
| `public`        |        Yes |          Yes |                  Yes |           Yes |

### General Encapsulation Strength

A useful approximation:

```text
private
   ↓
package-private
   ↓
protected
   ↓
public
```

The more broadly exposed the member is, the more difficult it becomes to change its implementation without affecting consumers.

---

# Part 3 — Getters, Setters and Controlled Access

## 12. Getters

A getter exposes state for reading.

```java
public class User {

    private String name;

    public String getName() {
        return name;
    }
}
```

Usage:

```java
String name = user.getName();
```

A getter is appropriate when callers genuinely need that information.

---

## 13. Setters

A setter exposes mutation.

```java
public void setName(String name) {
    this.name = name;
}
```

However, setters should not automatically be generated for every field.

Ask:

> Should callers really be allowed to arbitrarily change this state?

---

## 14. Why Getters and Setters Are Not Enough

Consider:

```java
public class BankAccount {

    private double balance;

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
```

Technically, the field is private.

But callers can still do:

```java
account.setBalance(-100000);
```

The internal invariant is not protected.

Therefore:

```text
private field
+
getter
+
setter
```

does not automatically mean good encapsulation.

---

## 15. Behavior Instead of State

Prefer:

```java
account.withdraw(100);
```

over:

```java
account.setBalance(
    account.getBalance() - 100
);
```

Why?

Because the object should own the business rule.

The caller should not need to know:

* How balance is stored
* How validation works
* How overdraft is handled
* How transactions are recorded
* Whether an event is published
* Whether the operation is synchronized

---

## 16. Controlled Mutation

Bad:

```java
public void setStatus(String status) {
    this.status = status;
}
```

Better:

```java
public void authorize() {

    if (status != Status.CREATED) {
        throw new IllegalStateException(
                "Payment cannot be authorized"
        );
    }

    status = Status.AUTHORIZED;
}
```

The object controls valid state transitions.

---

## 17. Validation

Encapsulation allows validation to happen at the correct boundary.

```java
public class User {

    private int age;

    public void setAge(int age) {

        if (age < 0 || age > 150) {
            throw new IllegalArgumentException(
                    "Invalid age"
            );
        }

        this.age = age;
    }
}
```

Without encapsulation:

```java
user.age = -100;
```

could create an invalid object.

---

# Part 4 — Encapsulation and Object State

## 18. Object Invariants

An invariant is a condition that must always be true for a valid object.

For a bank account:

```text
balance >= 0
```

For inventory:

```text
quantity >= 0
```

For a payment:

```text
CAPTURED cannot transition back to CREATED
```

Encapsulation allows the object to protect these rules.

Example:

```java
public void withdraw(double amount) {

    if (amount <= 0) {
        throw new IllegalArgumentException();
    }

    if (amount > balance) {
        throw new IllegalStateException(
                "Insufficient balance"
        );
    }

    balance -= amount;
}
```

---

## 19. Constructors and Encapsulation

Constructors establish initial state.

Bad:

```java
class Employee {

    private String name;

    public Employee() {
    }

    public void setName(String name) {
        this.name = name;
    }
}
```

The object can exist without a valid name.

Better:

```java
class Employee {

    private final String name;

    public Employee(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Name is required"
            );
        }

        this.name = name;
    }
}
```

Now:

```text
Successfully constructed object
        ↓
Valid initial state
```

---

## 20. final and Encapsulation

`final` prevents reassignment of a field reference.

```java
class User {

    private final String id;

    public User(String id) {
        this.id = id;
    }
}
```

However:

> `final` does not automatically mean immutable.

Example:

```java
class User {

    private final List<String> roles;

    public User(List<String> roles) {
        this.roles = roles;
    }
}
```

The reference is final:

```text
roles ───────> List
```

But the list may still be mutable.

```java
roles.add("ADMIN");
```

Therefore:

```text
final reference != immutable object
```

---

## 21. Mutable State

A mutable object can change after construction.

```java
class Counter {

    private int value;

    public void increment() {
        value++;
    }
}
```

Mutation is not inherently bad.

The important question is:

> Who controls the mutation?

Good:

```java
counter.increment();
```

Bad:

```java
counter.value++;
```

---

## 22. Immutable State

Immutable state cannot be changed after construction.

Example:

```java
public final class UserId {

    private final String value;

    public UserId(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
```

No setter exists.

---

## 23. Immutable Objects

An immutable object:

> Cannot change its observable state after construction.

Example:

```java
public final class Money {

    private final long amount;
    private final String currency;

    public Money(long amount, String currency) {

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException();
        }

        this.amount = amount;
        this.currency = currency;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}
```

### Typical Rules

1. Make class `final`
2. Make fields `private`
3. Make fields `final`
4. Initialize fields in constructor
5. Do not provide setters
6. Do not expose mutable internal objects
7. Use defensive copying
8. Prefer immutable types

---

# Part 5 — Defensive Copying

## 24. What is Defensive Copying?

Defensive copying means:

> Creating a copy of mutable data so external code cannot directly modify the object's internal state.

---

## 25. Defensive Copy with Date

`Date` is mutable.

Bad:

```java
class User {

    private Date dateOfBirth;

    public User(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }
}
```

Caller:

```java
Date date = user.getDateOfBirth();

date.setTime(0);
```

The internal state has changed.

### Defensive Copy

```java
public User(Date dateOfBirth) {
    this.dateOfBirth =
            new Date(dateOfBirth.getTime());
}

public Date getDateOfBirth() {
    return new Date(dateOfBirth.getTime());
}
```

In modern Java, prefer immutable date/time types such as:

```java
LocalDate
Instant
LocalDateTime
ZonedDateTime
```

where appropriate.

---

## 26. Defensive Copy with Arrays

Bad:

```java
class User {

    private String[] roles;

    public User(String[] roles) {
        this.roles = roles;
    }

    public String[] getRoles() {
        return roles;
    }
}
```

Caller can do:

```java
user.getRoles()[0] = "ADMIN";
```

### Better

```java
public User(String[] roles) {
    this.roles = roles.clone();
}

public String[] getRoles() {
    return roles.clone();
}
```

---

## 27. Defensive Copy with Collections

Bad:

```java
class Team {

    private final List<String> members;

    public Team(List<String> members) {
        this.members = members;
    }

    public List<String> getMembers() {
        return members;
    }
}
```

Caller:

```java
team.getMembers().clear();
```

Internal state changes.

### Better

```java
public Team(List<String> members) {
    this.members = new ArrayList<>(members);
}

public List<String> getMembers() {
    return new ArrayList<>(members);
}
```

Or:

```java
public List<String> getMembers() {
    return List.copyOf(members);
}
```

depending on required semantics.

---

## 28. Encapsulation Leaks

An encapsulation leak occurs when external code can indirectly access or modify internal state.

Common examples:

```java
return internalList;
```

```java
return internalArray;
```

```java
return mutableObject;
```

```java
public MutableObject getState();
```

```java
public Map<String, Object> getInternalData();
```

### Mental Model

```text
Internal State
     |
     | exposed
     ↓
External Caller
     |
     ↓
Internal State Modified
```

A good encapsulation boundary prevents this.

---

# Part 6 — Collections and Encapsulation

## 29. Returning Internal Collections

Bad:

```java
class ShoppingCart {

    private final List<Item> items =
            new ArrayList<>();

    public List<Item> getItems() {
        return items;
    }
}
```

Caller:

```java
cart.getItems().clear();
```

The cart is modified externally.

---

## 30. Unmodifiable Views

```java
public List<Item> getItems() {
    return Collections.unmodifiableList(items);
}
```

Caller cannot mutate through the returned reference:

```java
cart.getItems().clear(); // UnsupportedOperationException
```

But the underlying list can still change internally.

Example:

```java
List<String> original = new ArrayList<>();

List<String> view =
        Collections.unmodifiableList(original);

original.add("Java");

System.out.println(view);
```

The view reflects changes to `original`.

Therefore:

```text
unmodifiable view
!=
immutable snapshot
```

---

## 31. Immutable Collections

Modern Java provides:

```java
List.copyOf(...)
Set.copyOf(...)
Map.copyOf(...)
```

Example:

```java
public List<String> getMembers() {
    return List.copyOf(members);
}
```

The caller cannot mutate the returned list.

---

## 32. Collections.unmodifiableList vs List.copyOf

### `Collections.unmodifiableList`

```java
List<String> view =
        Collections.unmodifiableList(list);
```

Characteristics:

* Creates a read-only view
* Underlying collection can still change
* Changes in original collection are visible

### `List.copyOf`

```java
List<String> copy =
        List.copyOf(list);
```

Characteristics:

* Creates an unmodifiable copy
* Later changes to original list are not reflected
* Result cannot be structurally modified

### Comparison

| Feature                    | `unmodifiableList` | `List.copyOf` |
| -------------------------- | ------------------ | ------------- |
| Mutation through result    | No                 | No            |
| Underlying changes visible | Yes                | No            |
| Snapshot                   | No                 | Yes           |
| Good for immutable API     | Sometimes          | Usually       |

---

# Part 7 — Encapsulation with OOP Concepts

## 33. Encapsulation and Abstraction

These concepts work together.

### Encapsulation

Answers:

> How do we control access to internal state?

### Abstraction

Answers:

> What complexity should the caller see?

Example:

```java
class CoffeeMachine {

    private int waterLevel;

    public void makeCoffee() {
        checkWater();
        heatWater();
        grindBeans();
        brew();
    }

    private void checkWater() {
    }

    private void heatWater() {
    }

    private void grindBeans() {
    }

    private void brew() {
    }
}
```

The caller sees:

```java
machine.makeCoffee();
```

The internal steps are hidden.

---

## 34. Encapsulation and Inheritance

Inheritance can weaken encapsulation.

Example:

```java
class Parent {

    protected int value;
}
```

Subclass:

```java
class Child extends Parent {

    void modify() {
        value = -100;
    }
}
```

The parent has lost control over its state.

Better:

```java
class Parent {

    private int value;

    protected void updateValue(int value) {

        if (value < 0) {
            throw new IllegalArgumentException();
        }

        this.value = value;
    }
}
```

Now the parent controls the invariant.

### Important Principle

> Prefer exposing controlled behavior to subclasses instead of exposing mutable internal state.

---

## 35. Encapsulation and Polymorphism

Consider:

```java
interface PaymentProcessor {

    void pay(double amount);
}
```

Implementation:

```java
class CardPaymentProcessor
        implements PaymentProcessor {

    @Override
    public void pay(double amount) {
        // Card implementation
    }
}
```

Client:

```java
PaymentProcessor processor =
        new CardPaymentProcessor();

processor.pay(1000);
```

The client doesn't need to know the internal implementation.

---

## 36. Encapsulation and Composition

Composition often provides stronger encapsulation than inheritance.

```java
class Order {

    private final PaymentProcessor processor;

    public Order(PaymentProcessor processor) {
        this.processor = processor;
    }

    public void pay(double amount) {
        processor.pay(amount);
    }
}
```

`Order` does not inherit the payment implementation.

It delegates behavior.

---

## 37. Encapsulation and Interfaces

Interfaces create useful API boundaries.

```java
public interface PaymentService {

    PaymentResult process(
            PaymentRequest request
    );
}
```

Implementation:

```java
class PaymentServiceImpl
        implements PaymentService {

    @Override
    public PaymentResult process(
            PaymentRequest request
    ) {
        // Internal implementation
        return null;
    }
}
```

Consumers depend on:

```java
PaymentService
```

rather than:

```java
PaymentServiceImpl
```

This allows implementation changes without necessarily changing clients.

---

# Part 8 — Advanced Design Principles

## 38. Tell Don't Ask

A useful object-oriented principle:

> **Tell an object what to do instead of asking for its internal state and doing the work yourself.**

Bad:

```java
if (account.getBalance() >= amount) {

    account.setBalance(
            account.getBalance() - amount
    );
}
```

Better:

```java
account.withdraw(amount);
```

The second design gives the object ownership of its own business rule.

---

## 39. Law of Demeter

The Law of Demeter encourages minimizing knowledge of internal object structure.

Bad:

```java
order
    .getCustomer()
    .getAddress()
    .getCity()
    .getCountry();
```

This creates tight coupling.

A domain-specific operation may be better:

```java
order.getShippingCountry();
```

The exact design depends on the domain, but the principle is:

> Don't make callers navigate an object's internal structure unnecessarily.

---

## 40. Anemic Domain Model

An anemic model mostly contains getters and setters.

```java
class Account {

    private double balance;

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}
```

Business logic lives elsewhere:

```java
class AccountService {

    public void withdraw(
            Account account,
            double amount
    ) {

        if (account.getBalance() >= amount) {

            account.setBalance(
                    account.getBalance() - amount
            );
        }
    }
}
```

A richer model:

```java
class Account {

    private double balance;

    public void withdraw(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        if (amount > balance) {
            throw new IllegalStateException(
                    "Insufficient balance"
            );
        }

        balance -= amount;
    }
}
```

Now:

```java
account.withdraw(amount);
```

The account owns its invariant.

---

## 41. Encapsulation and Coupling

Bad:

```java
class OrderService {

    void process(Order order) {

        order.status = "PAID";
        order.amount = order.amount - 10;
        order.updatedAt =
                System.currentTimeMillis();
    }
}
```

`OrderService` knows too much about the internals of `Order`.

Better:

```java
class Order {

    private OrderStatus status;
    private Money amount;

    public void markAsPaid() {
        status = OrderStatus.PAID;
    }

    public void applyDiscount(Money discount) {
        // Validation and business rules
    }
}
```

Now:

```java
order.markAsPaid();
order.applyDiscount(discount);
```

---

## 42. Encapsulation and Cohesion

Good encapsulation generally improves cohesion.

A cohesive class owns behavior associated with its state.

```java
class ShoppingCart {

    private final List<Item> items =
            new ArrayList<>();

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public Money calculateTotal() {
        // Cart-specific logic
        return null;
    }
}
```

Instead of external code manipulating:

```java
cart.items
```

---

## 43. Encapsulation and SOLID

Encapsulation supports several SOLID principles.

### Single Responsibility Principle

The class owns responsibility related to its state and behavior.

### Open/Closed Principle

Implementation can evolve without changing clients.

### Liskov Substitution Principle

Encapsulation helps preserve behavioral contracts.

### Interface Segregation Principle

Interfaces expose only required behavior.

### Dependency Inversion Principle

Clients depend on abstractions rather than implementation details.

---

# Part 9 — Encapsulation and Concurrency

## 44. Encapsulation and Thread Safety

Encapsulation is especially important in concurrent systems.

Bad:

```java
class Counter {

    public int count;
}
```

Any thread can modify it.

Better:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

The synchronization policy is encapsulated.

---

## 45. Encapsulating Synchronization

Consider:

```java
class Inventory {

    private int stock;

    public synchronized boolean reserve(
            int quantity
    ) {

        if (quantity > stock) {
            return false;
        }

        stock -= quantity;

        return true;
    }
}
```

The caller only knows:

```java
inventory.reserve(10);
```

It doesn't need to know:

* Which lock is used
* Where synchronization occurs
* How stock is stored
* How race conditions are prevented

---

## 46. Encapsulation and Atomicity

Encapsulation does not automatically make an operation atomic.

This:

```java
count++;
```

is conceptually:

```text
READ
  ↓
ADD
  ↓
WRITE
```

Multiple threads can interleave these operations.

For concurrent counters:

```java
AtomicInteger count =
        new AtomicInteger();
```

or synchronization/locking may be appropriate.

---

## 47. Encapsulation and the Java Memory Model

Consider:

```java
class Counter {

    private int count;

    public void increment() {
        count++;
    }
}
```

`private` only controls access.

It does not guarantee:

* Atomicity
* Visibility
* Ordering
* Thread safety

Concurrency may require:

```text
synchronized
volatile
AtomicInteger
Lock
ConcurrentHashMap
Immutable objects
Thread confinement
```

---

## 48. Immutable Objects and Concurrency

Immutable objects are naturally easier to share across threads.

Example:

```java
public final class Money {

    private final long amount;
    private final String currency;

    public Money(
            long amount,
            String currency
    ) {
        this.amount = amount;
        this.currency = currency;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}
```

After construction:

```text
Thread A ─┐
          ├──> same Money object
Thread B ─┘
```

No thread can mutate its state.

---

# Part 10 — JVM Internals

## 49. Encapsulation at the JVM Level

Java source:

```java
private int balance;
```

is represented in the `.class` file using access flags.

The JVM performs access checks when fields and methods are accessed.

Conceptually:

```text
Java Source
     ↓
javac
     ↓
.class file
     ↓
Access Flags
     ↓
JVM
     ↓
Access Checks
```

---

## 50. Class File Access Flags

Relevant access flags include:

```text
ACC_PUBLIC
ACC_PRIVATE
ACC_PROTECTED
ACC_STATIC
ACC_FINAL
```

For example:

```java
private int balance;
```

will have the corresponding private access information in the class file.

---

## 51. JVM Access Checks

When bytecode references a field or method, the JVM resolves the symbolic reference and performs the required access checks.

The conceptual flow is:

```text
Bytecode
   ↓
Symbolic Reference
   ↓
Resolution
   ↓
Access Check
   ↓
Actual Member
```

If access is not permitted, the JVM can throw an access-related runtime error.

---

## 52. Field Access Bytecodes

Common field-related bytecodes:

```text
getfield
putfield
getstatic
putstatic
```

For instance:

```java
this.balance
```

may involve:

```text
getfield
```

while:

```java
this.balance = 100;
```

may involve:

```text
putfield
```

---

## 53. Method Invocation and Encapsulation

Common method invocation bytecodes include:

```text
invokevirtual
invokespecial
invokeinterface
invokestatic
```

Examples:

```text
invokevirtual
    ↓
Normal virtual method invocation

invokespecial
    ↓
Constructors
    ↓
private methods
    ↓
super calls

invokeinterface
    ↓
Interface method invocation

invokestatic
    ↓
Static methods
```

The JVM uses these instructions according to the method being invoked and its invocation semantics.

---

# Part 11 — Reflection and Strong Encapsulation

## 54. Reflection

Reflection allows Java programs to inspect classes at runtime.

Example:

```java
class User {

    private String password;
}
```

Reflection:

```java
Field field =
        User.class.getDeclaredField(
                "password"
        );
```

Reflection can inspect members that ordinary source-level code cannot directly access.

---

## 55. setAccessible

Historically, reflection could bypass normal Java language access checks:

```java
field.setAccessible(true);
```

This is important because:

> Language-level encapsulation and runtime reflective access are related but not identical concepts.

Modern Java has stronger restrictions around deep reflective access, particularly across module boundaries.

---

## 56. Java Modules

Java Platform Module System was introduced in Java 9.

Example:

```java
module payment.service {

    exports com.example.payment.api;
}
```

Suppose the module contains:

```text
com.example.payment.api
com.example.payment.internal
```

Only the API package is exported.

The internal package can remain hidden from consumers.

---

## 57. Strong Encapsulation

Modules provide an architectural boundary:

```text
payment.service
│
├── api
│    └── exported
│
└── internal
     └── not exported
```

This is especially useful for large systems and libraries.

It allows:

```text
Public API
     ↓
Stable contract

Internal implementation
     ↓
Can change independently
```

---

# Part 12 — API Design

## 58. Encapsulation and API Design

Every public field or method can become part of the API contract.

Bad:

```java
public class Payment {

    public String status;

    public List<Transaction> transactions;
}
```

Now clients may depend on:

```text
status representation
List implementation
field names
mutation behavior
```

Better:

```java
public class Payment {

    private PaymentStatus status;

    public PaymentStatus getStatus() {
        return status;
    }

    public PaymentResult process() {
        // Internal implementation
        return null;
    }
}
```

---

## 59. Minimal Public API

A strong API exposes only what clients need.

Instead of:

```java
public void validateInternalState();
public void recalculateInternalFields();
public void updateInternalCache();
public Map<String, Object> getInternalState();
```

expose meaningful domain operations:

```java
public PaymentResult process();
public void refund();
public PaymentStatus getStatus();
```

---

## 60. Implementation Hiding

Suppose version 1 uses:

```java
HashMap
```

Later you want:

```java
ConcurrentHashMap
```

or:

```java
Caffeine
```

If your API exposes:

```java
HashMap<String, User>
```

changing implementation becomes difficult.

Better:

```java
public User findUser(String id);
```

The implementation can change internally.

---

## 61. API Evolution

Good encapsulation allows:

```text
Version 1
   ↓
Implementation A

Version 2
   ↓
Implementation B

Same public contract
```

Poor encapsulation:

```text
Client
  ↓
Internal implementation
  ↓
Client breaks when implementation changes
```

---

## 62. Binary Compatibility

Suppose version 1 exposes:

```java
class User {

    public String name;
}
```

Clients may compile code that directly accesses:

```java
user.name;
```

Changing it to:

```java
private String name;
```

can break clients.

With proper encapsulation:

```java
private String name;

public String getName() {
    return name;
}
```

the internal representation can potentially change while preserving the API contract.

---

# Part 13 — Real-World Examples

## 63. Bank Account

```java
public class BankAccount {

    private Money balance;

    public BankAccount(Money initialBalance) {

        if (initialBalance == null) {
            throw new IllegalArgumentException();
        }

        this.balance = initialBalance;
    }

    public void deposit(Money amount) {

        validateAmount(amount);

        balance = balance.add(amount);
    }

    public void withdraw(Money amount) {

        validateAmount(amount);

        if (amount.isGreaterThan(balance)) {
            throw new IllegalStateException(
                    "Insufficient balance"
            );
        }

        balance = balance.subtract(amount);
    }

    public Money getBalance() {
        return balance;
    }

    private void validateAmount(Money amount) {

        if (amount == null || amount.isZeroOrNegative()) {
            throw new IllegalArgumentException(
                    "Invalid amount"
            );
        }
    }
}
```

The account owns:

```text
balance
+
deposit
+
withdraw
+
validation
+
invariants
```

---

## 64. Money

A money value object is a classic encapsulation example.

```java
public final class Money {

    private final long amount;
    private final String currency;

    public Money(
            long amount,
            String currency
    ) {
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException();
        }

        this.amount = amount;
        this.currency = currency;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public Money add(Money other) {

        validateCurrency(other);

        return new Money(
                this.amount + other.amount,
                currency
        );
    }

    public Money subtract(Money other) {

        validateCurrency(other);

        return new Money(
                this.amount - other.amount,
                currency
        );
    }

    private void validateCurrency(Money other) {

        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Currency mismatch"
            );
        }
    }
}
```

Notice:

```java
money.add(other);
```

instead of:

```java
money.getAmount() + other.getAmount();
```

---

## 65. Payment

```java
public class Payment {

    private PaymentStatus status;

    public Payment() {
        this.status = PaymentStatus.CREATED;
    }

    public void authorize() {

        if (status != PaymentStatus.CREATED) {
            throw new IllegalStateException(
                    "Invalid state transition"
            );
        }

        status = PaymentStatus.AUTHORIZED;
    }

    public void capture() {

        if (status != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException(
                    "Payment must be authorized first"
            );
        }

        status = PaymentStatus.CAPTURED;
    }

    public void refund() {

        if (status != PaymentStatus.CAPTURED) {
            throw new IllegalStateException(
                    "Only captured payments can be refunded"
            );
        }

        status = PaymentStatus.REFUNDED;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}
```

The caller cannot arbitrarily do:

```java
payment.setStatus(PaymentStatus.REFUNDED);
```

The object controls its state machine.

---

## 66. Inventory

```java
public class InventoryItem {

    private int quantity;

    public InventoryItem(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException();
        }

        this.quantity = quantity;
    }

    public synchronized boolean reserve(
            int amount
    ) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        if (amount > quantity) {
            return false;
        }

        quantity -= amount;

        return true;
    }

    public synchronized void release(
            int amount
    ) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        quantity += amount;
    }

    public synchronized int getQuantity() {
        return quantity;
    }
}
```

Here encapsulation protects both:

```text
Business invariant
+
Concurrency policy
```

---

## 67. Cache

```java
public class Cache<K, V> {

    private final Map<K, V> data =
            new HashMap<>();

    public V get(K key) {
        return data.get(key);
    }

    public void put(K key, V value) {
        data.put(key, value);
    }

    public void remove(K key) {
        data.remove(key);
    }
}
```

The caller does not directly access:

```java
data
```

Therefore the implementation can later change to:

```text
HashMap
   ↓
ConcurrentHashMap
   ↓
LRU Cache
   ↓
Caffeine
   ↓
Redis
```

without necessarily changing the conceptual API.

---

## 68. Rate Limiter

```java
public class RateLimiter {

    private final int limit;
    private int availableTokens;
    private long lastRefillTime;

    public RateLimiter(int limit) {
        this.limit = limit;
        this.availableTokens = limit;
        this.lastRefillTime =
                System.currentTimeMillis();
    }

    public synchronized boolean allowRequest() {

        refill();

        if (availableTokens <= 0) {
            return false;
        }

        availableTokens--;

        return true;
    }

    private void refill() {
        // Internal algorithm
    }
}
```

The caller only knows:

```java
rateLimiter.allowRequest();
```

The caller does not know:

* Token bucket implementation
* Refill algorithm
* Internal state
* Synchronization strategy

---

# Part 14 — Bad Encapsulation

## 69. Public Mutable Fields

Bad:

```java
class User {

    public String name;
}
```

Usage:

```java
user.name = "Pintu";
```

Any code can modify it.

Better:

```java
class User {

    private String name;

    public void rename(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException();
        }

        this.name = name;
    }
}
```

---

## 70. Protected State

Bad:

```java
class Account {

    protected double balance;
}
```

Subclass:

```java
class PremiumAccount extends Account {

    void hackBalance() {
        balance = -100000;
    }
}
```

Better:

```java
class Account {

    private double balance;

    protected void increaseBalance(
            double amount
    ) {
        // Validation
    }
}
```

---

## 71. Unrestricted Setters

Bad:

```java
public void setStatus(String status) {
    this.status = status;
}
```

Better:

```java
public void capture() {

    if (status != PaymentStatus.AUTHORIZED) {
        throw new IllegalStateException();
    }

    status = PaymentStatus.CAPTURED;
}
```

---

## 72. Returning Internal State

Bad:

```java
public List<Item> getItems() {
    return items;
}
```

Better:

```java
public List<Item> getItems() {
    return List.copyOf(items);
}
```

---

## 73. Getter Explosion

A class with:

```java
getField1()
getField2()
getField3()
getField4()
getField5()
getField6()
getField7()
```

may be exposing too much internal state.

Ask:

> Does the caller need raw state, or does the caller actually need a behavior?

Instead of:

```java
if (order.getStatus() == PAID
        && order.getAmount() > 1000
        && order.getCustomer().isVerified()) {
    ...
}
```

a domain-specific method may be better:

```java
if (order.isEligibleForPremiumProcessing()) {
    ...
}
```

---

## 74. Encapsulation Leaks

Common leaks:

```text
Public mutable fields
        ↓
Protected mutable state
        ↓
Internal collections returned directly
        ↓
Internal arrays returned directly
        ↓
Mutable objects returned directly
        ↓
Unrestricted setters
        ↓
Implementation-specific return types
```

---

# Part 15 — Interview Preparation

## 75. Beginner Questions

### Q1. What is encapsulation?

**Answer:**

Encapsulation is the OOP principle of bundling state and behavior together while restricting direct access to internal implementation details and allowing the object to control its state transitions.

---

### Q2. How is encapsulation implemented in Java?

Using:

```text
Classes
Access modifiers
private
protected
package-private
public
Constructors
Methods
Interfaces
Immutable objects
Defensive copying
Packages
Modules
```

---

### Q3. Why should fields generally be private?

Because private fields prevent arbitrary external modification and allow the class to control access, validation, and state transitions.

---

### Q4. What is data hiding?

Data hiding means preventing direct access to internal implementation details.

---

### Q5. Is encapsulation the same as data hiding?

No.

Data hiding is an important aspect of encapsulation.

Encapsulation is broader.

---

## 76. Intermediate Questions

### Q6. Are getters and setters enough for encapsulation?

No.

They may merely hide the fields syntactically while still exposing unrestricted access.

---

### Q7. Why can getters be dangerous?

A getter can expose mutable internal state.

Example:

```java
public List<Item> getItems() {
    return items;
}
```

The caller can modify internal state.

---

### Q8. Why is `protected` weaker than `private`?

Because subclasses can directly depend on and modify protected state.

This increases coupling and makes it harder for the parent class to maintain invariants.

---

### Q9. What is defensive copying?

Creating a copy of mutable state before accepting or returning it so external code cannot modify internal state.

---

### Q10. What is an encapsulation leak?

An encapsulation leak occurs when internal implementation or mutable state becomes accessible to external code.

---

## 77. Advanced Questions

### Q11. Does `private` guarantee immutability?

No.

```java
private final List<String> list;
```

The reference cannot change, but the list can still mutate.

---

### Q12. Does encapsulation guarantee thread safety?

No.

Encapsulation controls access but does not automatically provide:

* Atomicity
* Visibility
* Ordering
* Synchronization

---

### Q13. How does encapsulation help thread safety?

It centralizes state mutation, allowing synchronization and concurrency policies to be implemented in one place.

---

### Q14. How does reflection interact with encapsulation?

Reflection can inspect and potentially access members that normal source-level access rules restrict. Modern Java's module system provides stronger boundaries for deep reflective access.

---

### Q15. How do modules strengthen encapsulation?

Modules allow packages to be explicitly exported.

Unexported implementation packages can remain inaccessible to normal consumers.

---

### Q16. Why is composition often better for encapsulation?

Composition hides the implementation behind contained objects and delegation rather than exposing inheritance relationships and protected state.

---

### Q17. What is Tell Don't Ask?

Instead of retrieving internal state and performing business logic externally, tell the object to perform the operation.

Bad:

```java
if (account.getBalance() >= amount) {
    account.setBalance(
        account.getBalance() - amount
    );
}
```

Good:

```java
account.withdraw(amount);
```

---

## 78. SDE-2/SDE-3 Questions

### Q18. How would you design an encapsulated Money class?

Requirements:

```text
Immutable
Private fields
Final fields
Currency validation
No setters
Value semantics
Safe arithmetic
```

---

### Q19. How would you protect a collection inside a domain object?

Options:

```java
return List.copyOf(items);
```

or:

```java
return Collections.unmodifiableList(items);
```

depending on whether snapshot or live-view semantics are desired.

---

### Q20. How would you encapsulate a payment state machine?

Do not expose:

```java
setStatus(...)
```

Expose valid operations:

```java
authorize()
capture()
refund()
cancel()
```

Each operation validates the current state.

---

### Q21. How would you encapsulate a cache implementation?

Expose:

```java
get()
put()
remove()
containsKey()
```

Keep the actual storage implementation private.

---

### Q22. How would you design a thread-safe mutable object?

Keep state private and expose synchronized/atomic operations.

```java
public synchronized void increment() {
    count++;
}
```

or use appropriate concurrency primitives.

---

### Q23. When is a getter a design smell?

When the caller uses raw state to reproduce business logic that should belong to the object.

---

### Q24. How does encapsulation help API evolution?

It prevents consumers from depending on implementation details.

The implementation can change while the public contract remains stable.

---

### Q25. How would you detect encapsulation problems during code review?

Look for:

```text
public mutable fields
protected state
unrestricted setters
internal collection exposure
internal array exposure
mutable object exposure
implementation-specific return types
excessive getters
business logic outside domain objects
```

---

## 79. Interview Traps

### Trap 1

> "Encapsulation means private variables."

Incomplete.

Better answer:

> Encapsulation means controlling access to an object's internal state and behavior while protecting its invariants. Private fields are one of the primary mechanisms used to achieve it in Java.

---

### Trap 2

> "Private field + getter + setter = perfect encapsulation."

False.

A setter may expose unrestricted mutation.

---

### Trap 3

> "final means immutable."

False.

```java
private final List<String> users;
```

The list can still change.

---

### Trap 4

> "Encapsulation means no one can access the data."

Not necessarily.

Encapsulation means controlled access.

Some state may legitimately be exposed through:

```java
getter
query
domain method
read-only view
immutable value
```

---

### Trap 5

> "Encapsulation makes code thread-safe."

False.

Thread safety requires appropriate concurrency mechanisms.

---

### Trap 6

> "Abstraction and encapsulation are the same."

False.

```text
Encapsulation → controls access
Abstraction   → hides complexity
```

---

### Trap 7

> "Protected provides good encapsulation."

Usually weaker than private because subclasses gain access to implementation details.

---

# Part 16 — Best Practices and Revision

## 81. Best Practices

### 1. Keep fields private

```java
private String name;
```

---

### 2. Expose behavior instead of raw state

Prefer:

```java
account.withdraw(amount);
```

over:

```java
account.setBalance(...);
```

---

### 3. Validate state transitions

```java
public void capture() {

    if (status != AUTHORIZED) {
        throw new IllegalStateException();
    }

    status = CAPTURED;
}
```

---

### 4. Avoid unnecessary setters

Ask:

> Does this field really need to be externally mutable?

---

### 5. Protect collections

```java
return List.copyOf(items);
```

---

### 6. Protect arrays

```java
return array.clone();
```

---

### 7. Protect mutable objects

Use defensive copying or immutable alternatives.

---

### 8. Prefer immutable value objects

Examples:

```text
Money
EmailAddress
PhoneNumber
UserId
DateRange
Coordinates
Percentage
```

---

### 9. Minimize public API

Every public method increases the API contract.

---

### 10. Prefer private implementation details

```java
private void validate();
```

rather than exposing internal helper methods publicly.

---

### 11. Protect invariants inside the class

The class should not depend on every caller behaving correctly.

---

### 12. Prefer composition when it improves boundaries

Composition often allows implementation details to remain private.

---

### 13. Avoid implementation-specific API types

Avoid:

```java
public HashMap<String, User> getUsers();
```

Prefer:

```java
public Map<String, User> getUsers();
```

or even better:

```java
public User findUser(String id);
```

depending on the API.

---

### 14. Encapsulate concurrency policies

Don't make callers responsible for knowing which locks or synchronization mechanisms are required.

---

### 15. Think in invariants

Before implementing a class, ask:

```text
What must always be true?
Who is responsible for enforcing it?
```

The answer should generally be:

> The object itself.

---

## 82. Code Review Checklist

When reviewing a Java class:

```text
[ ] Are fields private?
[ ] Are setters actually necessary?
[ ] Are invariants enforced?
[ ] Is constructor validation present?
[ ] Is mutable state protected?
[ ] Are arrays defensively copied?
[ ] Are collections protected?
[ ] Are mutable objects exposed?
[ ] Is internal state returned directly?
[ ] Is protected access necessary?
[ ] Is the public API minimal?
[ ] Does the class own its behavior?
[ ] Is business logic leaking outside the object?
[ ] Can implementation details change independently?
[ ] Is thread safety required?
[ ] Is synchronization encapsulated?
[ ] Are immutable value objects possible?
[ ] Are implementation-specific types exposed?
[ ] Are there too many getters?
[ ] Is reflection/module access relevant?
```

---

## 83. Quick Revision

### Encapsulation

```text
Encapsulation
     |
     +-- Bundle state + behavior
     |
     +-- Restrict direct access
     |
     +-- Control mutation
     |
     +-- Protect invariants
     |
     +-- Hide implementation details
```

### Main Java mechanisms

```text
private
protected
package-private
public
constructors
methods
interfaces
immutable objects
defensive copies
packages
modules
```

### Good encapsulation

```text
private state
     +
controlled behavior
     +
validation
     +
invariant protection
     +
minimal API
```

### Bad encapsulation

```text
public mutable fields
     +
unrestricted setters
     +
protected mutable state
     +
internal collection exposure
     +
internal array exposure
     +
implementation leakage
```

---

## 84. Interview Cheat Sheet

### What is encapsulation?

> Encapsulation is the practice of bundling an object's state and behavior together while restricting direct access to its internal representation and allowing the object to control its state changes and maintain its invariants.

### How is encapsulation implemented in Java?

```text
Classes
Access modifiers
private
protected
package-private
public
Constructors
Methods
Interfaces
Immutable objects
Defensive copies
Packages
Modules
```

### Encapsulation vs abstraction

```text
Encapsulation
    ↓
How is access controlled?

Abstraction
    ↓
What complexity is exposed?
```

### Encapsulation vs data hiding

```text
Data hiding
    ↓
Hide internal details

Encapsulation
    ↓
Bundle state + behavior
    +
Control access
    +
Protect invariants
```

### Encapsulation vs inheritance

```text
Inheritance
    ↓
IS-A relationship

Encapsulation
    ↓
Protect internal implementation
```

### Encapsulation vs polymorphism

```text
Encapsulation
    ↓
Protect implementation

Polymorphism
    ↓
Allow interchangeable implementations
```

### Does private mean immutable?

```text
No
```

### Does final mean immutable?

```text
No
```

### Does getter/setter mean encapsulation?

```text
Not necessarily
```

### Does encapsulation guarantee thread safety?

```text
No
```

---

# 85. Final Mental Model

The most important mental model is:

```text
                         OBJECT
              ┌─────────────────────────┐
              │                         │
              │      PRIVATE STATE      │
              │                         │
              │      balance            │
              │      status             │
              │      internal data      │
              │                         │
              ├─────────────────────────┤
              │                         │
              │    CONTROLLED BEHAVIOR  │
              │                         │
              │    deposit()            │
              │    withdraw()           │
              │    authorize()          │
              │    capture()            │
              │    refund()             │
              │                         │
              └────────────┬────────────┘
                           │
                      PUBLIC API
                           │
                           ▼
                       CALLER
```

The caller should ideally say:

```java
account.withdraw(100);
```

instead of:

```java
account.setBalance(
        account.getBalance() - 100
);
```

The first approach says:

> **"Object, perform this valid operation."**

The second says:

> **"Give me your internal state so I can manipulate it myself."**

That distinction is at the heart of good encapsulation.

---

# Final Definition for Interviews

> **Encapsulation is the OOP principle of bundling an object's state and behavior together while restricting direct access to its internal representation, allowing the object to control state changes, enforce invariants, and hide implementation details from its consumers.**

---

# Encapsulation — One-Page Summary

```text
                    ENCAPSULATION
                          |
          +---------------+---------------+
          |               |               |
      Data Hiding     Controlled       Invariants
                          Access
          |               |               |
       private        methods/API      validation
          |               |               |
          +---------------+---------------+
                          |
                    Less Coupling
                          |
                    Better Design
                          |
                 Easier Maintenance
```

## Remember

```text
private field
    !=
good encapsulation

getter/setter
    !=
good encapsulation

final
    !=
immutability

encapsulation
    !=
thread safety

encapsulation
    !=
abstraction
```

The real goal is:

```text
Protect State
      +
Own Behavior
      +
Control Mutation
      +
Protect Invariants
      +
Hide Implementation
      +
Expose Minimal API
```

That is **good encapsulation**.

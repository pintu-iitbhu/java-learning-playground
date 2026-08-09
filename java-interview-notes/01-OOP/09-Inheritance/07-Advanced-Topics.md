# Part 10 - Advanced Topics

Inheritance is not merely a language feature.

In production systems, the more important question is:

> **"Should this class inherit from that class?"**

A technically valid inheritance relationship can still be a poor design.

This section covers the major design principles and problems associated with inheritance:

- Liskov Substitution Principle
- Composition over inheritance
- Coupling
- Fragile Base Class Problem
- Multiple interface inheritance
- Default methods
- Interface conflict resolution

---

# 68. Liskov Substitution Principle

## 68.1 Definition

The **Liskov Substitution Principle (LSP)** is the `L` in the SOLID principles.

It states:

> **Objects of a subclass should be usable wherever objects of the superclass are expected without breaking the correctness of the program.**

In simpler terms:

```text
If B extends A,

then B should be usable anywhere A is expected.
```

---

# 68.2 Basic Example

```java
class Bird {

    void eat() {
        System.out.println("Eating");
    }
}
```

```java
class Sparrow extends Bird {

    void fly() {
        System.out.println("Flying");
    }
}
```

This is valid:

```java
Bird bird = new Sparrow();

bird.eat();
```

`Sparrow` can substitute `Bird`.

---

# 68.3 LSP Violation

Consider:

```java
class Bird {

    void fly() {
        System.out.println("Flying");
    }
}
```

Now:

```java
class Penguin extends Bird {

    @Override
    void fly() {
        throw new UnsupportedOperationException();
    }
}
```

Usage:

```java
Bird bird = new Penguin();

bird.fly();
```

The caller expects a valid `Bird` to be able to fly.

Instead:

```text
UnsupportedOperationException
```

The subtype cannot safely substitute the parent.

This violates LSP.

---

# 68.4 Better Design

Instead of:

```java
class Bird {

    void fly() {
    }
}
```

Separate the capability.

```java
class Bird {

    void eat() {
    }
}
```

```java
interface Flyable {

    void fly();
}
```

```java
class Sparrow extends Bird
        implements Flyable {

    @Override
    public void fly() {
        System.out.println("Flying");
    }
}
```

Penguin:

```java
class Penguin extends Bird {

}
```

Now:

```text
Bird
 |
 +-- Sparrow -- Flyable
 |
 +-- Penguin
```

The hierarchy models the domain more accurately.

---

# 68.5 LSP and Method Contracts

LSP is not only about method names.

It is about preserving the **behavioral contract** of the parent.

A subclass should not:

- Strengthen preconditions unexpectedly.
- Weaken postconditions unexpectedly.
- Break parent invariants.
- Throw unexpected exceptions for valid parent operations.
- Change expected semantics.

---

# 68.6 Preconditions

Suppose:

```java
class PaymentService {

    void pay(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        // payment
    }
}
```

A subclass should not unexpectedly require:

```text
amount >= 1000
```

when the parent accepts:

```text
amount > 0
```

Otherwise callers using the parent contract can break.

---

# 68.7 Postconditions

Suppose:

```java
interface Repository {

    User save(User user);
}
```

The contract may imply:

```text
save()
returns the persisted user
```

A subtype should not silently return:

```text
null
```

for valid input.

---

# 68.8 LSP and Exceptions

Bad:

```java
class FileRepository {

    void save(String data) {
    }
}
```

Subclass:

```java
class ReadOnlyRepository extends FileRepository {

    @Override
    void save(String data) {
        throw new UnsupportedOperationException();
    }
}
```

If the parent promises that `save()` is supported, this subclass violates substitutability.

---

# 68.9 LSP Test

Ask:

> "If I replace the parent object with the child object, will existing code continue to behave correctly?"

If the answer is no, reconsider the inheritance relationship.

---

# 68.10 Interview Example - Rectangle and Square

Classic example:

```java
class Rectangle {

    void setWidth(int width) {
        this.width = width;
    }

    void setHeight(int height) {
        this.height = height;
    }

    int width;
    int height;

    int area() {
        return width * height;
    }
}
```

Suppose:

```java
class Square extends Rectangle {

    @Override
    void setWidth(int width) {
        this.width = width;
        this.height = width;
    }

    @Override
    void setHeight(int height) {
        this.width = height;
        this.height = height;
    }
}
```

Now:

```java
Rectangle rectangle = new Square();

rectangle.setWidth(10);
rectangle.setHeight(5);

System.out.println(rectangle.area());
```

Expected by `Rectangle` contract:

```text
50
```

Actual:

```text
25
```

The subclass changes the semantics expected by the parent.

This is a classic LSP violation.

---

# 68.11 How to Fix It

Instead of inheritance:

```java
class Rectangle {

}
```

```java
class Square {

}
```

Or define a common abstraction:

```java
interface Shape {

    int area();
}
```

Then:

```java
class Rectangle implements Shape {

    private final int width;
    private final int height;

    Rectangle(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public int area() {
        return width * height;
    }
}
```

```java
class Square implements Shape {

    private final int side;

    Square(int side) {
        this.side = side;
    }

    @Override
    public int area() {
        return side * side;
    }
}
```

---

# 69. Favor Composition Over Inheritance

## 69.1 Principle

A fundamental object-oriented design guideline is:

> **Favor composition over inheritance.**

This does not mean:

```text
Never use inheritance.
```

It means:

```text
Prefer composition when inheritance does not represent
a strong and stable IS-A relationship.
```

---

# 69.2 Inheritance

Inheritance creates:

```text
IS-A
```

relationship.

```java
class Dog extends Animal {
}
```

```text
Dog IS-A Animal
```

---

# 69.3 Composition

Composition creates:

```text
HAS-A
```

relationship.

```java
class Car {

    private Engine engine;

    Car(Engine engine) {
        this.engine = engine;
    }
}
```

```text
Car HAS-A Engine
```

---

# 69.4 Why Composition Is Often Better

Composition provides:

- Lower coupling
- Better testability
- Better flexibility
- Runtime behavior replacement
- Easier maintenance
- Better separation of concerns

---

# 69.5 Example - Payment Processing

Inheritance approach:

```java
class PaymentService {

    void pay() {
    }
}
```

```java
class StripePaymentService
        extends PaymentService {

}
```

```java
class RazorpayPaymentService
        extends PaymentService {

}
```

This can become problematic if behavior needs to change dynamically.

---

# 69.6 Composition Approach

Define an interface:

```java
interface PaymentGateway {

    void pay();
}
```

Implementations:

```java
class StripeGateway
        implements PaymentGateway {

    @Override
    public void pay() {
        System.out.println("Stripe");
    }
}
```

```java
class RazorpayGateway
        implements PaymentGateway {

    @Override
    public void pay() {
        System.out.println("Razorpay");
    }
}
```

Service:

```java
class PaymentService {

    private final PaymentGateway gateway;

    PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    void pay() {
        gateway.pay();
    }
}
```

Now:

```java
PaymentService service =
        new PaymentService(
                new StripeGateway()
        );
```

Can switch to:

```java
PaymentService service =
        new PaymentService(
                new RazorpayGateway()
        );
```

without changing `PaymentService`.

---

# 69.7 Runtime Composition

Composition allows dependency replacement.

```java
PaymentGateway gateway;
```

The implementation can be:

```text
StripeGateway
RazorpayGateway
MockGateway
TestGateway
```

This is especially useful for:

- Unit testing
- Dependency Injection
- Spring applications
- Microservices
- Plugin architectures

---

# 70. Composition vs Inheritance

## Comparison

| Feature | Inheritance | Composition |
|---|---|---|
| Relationship | IS-A | HAS-A |
| Coupling | Higher | Lower |
| Reuse | Through hierarchy | Through delegation |
| Runtime replacement | Limited | Easy |
| Testing | Can be harder | Usually easier |
| Flexibility | Lower | Higher |
| Hierarchy | Required | Not required |
| Encapsulation | Can be weaker | Usually stronger |
| Recommended | When IS-A is strong | Often preferred |

---

# 70.1 Inheritance Example

```java
class Car extends Vehicle {

}
```

Relationship:

```text
Car IS-A Vehicle
```

---

# 70.2 Composition Example

```java
class Car {

    private Engine engine;
}
```

Relationship:

```text
Car HAS-A Engine
```

---

# 70.3 Delegation

Composition often uses delegation.

```java
class Car {

    private Engine engine;

    void start() {
        engine.start();
    }
}
```

Car delegates engine behavior to `Engine`.

---

# 70.4 Composition Can Use Interfaces

```java
interface Logger {

    void log(String message);
}
```

```java
class Service {

    private final Logger logger;

    Service(Logger logger) {
        this.logger = logger;
    }

    void execute() {
        logger.log("Executing");
    }
}
```

This allows:

```text
ProductionLogger
TestLogger
FileLogger
ConsoleLogger
CloudLogger
```

without changing `Service`.

---

# 71. Tight Coupling

## 71.1 Definition

Two components are tightly coupled when one depends heavily on the internal implementation of another.

Inheritance can create strong coupling between:

```text
Parent
  ↑
Child
```

---

# 71.2 Example

```java
class Parent {

    protected int value;

    protected void calculate() {
    }
}
```

```java
class Child extends Parent {

    void process() {

        value++;

        calculate();
    }
}
```

The child depends on the parent's internal details.

Changing:

```java
protected int value;
```

can break the child.

---

# 71.3 Protected Fields Increase Coupling

Bad:

```java
class Account {

    protected double balance;
}
```

Child:

```java
class SavingsAccount extends Account {

    void withdraw(double amount) {
        balance -= amount;
    }
}
```

The child directly manipulates parent state.

Better:

```java
class Account {

    private double balance;

    protected double getBalance() {
        return balance;
    }

    protected void decreaseBalance(double amount) {
        balance -= amount;
    }
}
```

Even better, expose domain operations:

```java
class Account {

    private double balance;

    public void withdraw(double amount) {

        validateWithdrawal(amount);

        balance -= amount;
    }

    private void validateWithdrawal(double amount) {
        // validation
    }
}
```

---

# 71.4 Coupling Through Overridable Methods

A parent class can also become tightly coupled to child behavior.

Example:

```java
class Parent {

    void process() {

        validate();

        save();

    }

    void validate() {
    }

    void save() {
    }
}
```

Both methods may be overridden.

A child can unexpectedly change the parent's workflow.

This leads to subtle bugs.

---

# 71.5 Template Method Pattern

Controlled inheritance can still be useful.

```java
abstract class DataProcessor {

    public final void process() {

        read();

        transform();

        save();
    }

    protected abstract void read();

    protected abstract void transform();

    protected abstract void save();
}
```

The parent controls the algorithm.

The child provides specific steps.

This is the **Template Method Pattern**.

---

# 72. Fragile Base Class Problem

## 72.1 Definition

The **Fragile Base Class Problem** occurs when a change to a superclass unexpectedly breaks or changes the behavior of subclasses.

---

# 72.2 Example

Initial implementation:

```java
class Parent {

    void process() {

        step1();

        step2();

    }

    void step1() {
    }

    void step2() {
    }
}
```

Child:

```java
class Child extends Parent {

    @Override
    void step1() {
    }
}
```

Everything works.

Now parent changes:

```java
void process() {

    step1();

    step2();

    step1();

}
```

The child behavior changes unexpectedly.

The child did not change.

The parent changed.

---

# 72.3 Why It Happens

Because subclasses depend on:

- Parent implementation details
- Protected fields
- Overridable methods
- Parent method call order
- Internal invariants

---

# 72.4 Real-World Risk

Imagine:

```text
BaseRepository
      |
      +-- UserRepository
      +-- OrderRepository
      +-- PaymentRepository
      +-- ProductRepository
```

Changing:

```text
BaseRepository
```

could affect every subclass.

---

# 72.5 Reducing Fragility

Use:

- Composition
- Interfaces
- Encapsulation
- `private` fields
- `final` methods where appropriate
- Small inheritance hierarchies
- Stable base-class contracts

---

# 72.6 Final Methods

A base class can prevent subclasses from changing critical algorithms.

```java
class Processor {

    public final void process() {

        validate();

        execute();

    }

    protected void validate() {
    }

    protected void execute() {
    }
}
```

The overall workflow cannot be changed.

Subclasses only customize controlled extension points.

---

# 73. Multiple Interface Inheritance

Java does not support:

```java
class C extends A, B {
}
```

But Java allows:

```java
class C implements A, B {
}
```

---

# 73.1 Example

```java
interface Flyable {

    void fly();
}
```

```java
interface Swimmable {

    void swim();
}
```

```java
class Duck
        implements Flyable, Swimmable {

    @Override
    public void fly() {
        System.out.println("Flying");
    }

    @Override
    public void swim() {
        System.out.println("Swimming");
    }
}
```

---

# 73.2 Why This Is Safe

If interfaces contain only abstract methods:

```java
interface A {

    void test();
}
```

```java
interface B {

    void test();
}
```

```java
class C implements A, B {

    @Override
    public void test() {
        System.out.println("C");
    }
}
```

There is no implementation conflict.

The class provides one implementation.

---

# 73.3 Multiple Interface Inheritance of Type

A class can have multiple types.

```java
class Duck
        implements Flyable, Swimmable {
}
```

Therefore:

```java
Duck
```

is both:

```text
Flyable
Swimmable
```

This is called:

> **Multiple inheritance of type.**

---

# 73.4 Multiple Interface Inheritance of Behavior

Java 8 introduced default methods.

Now interfaces can contain implementation.

This creates potential conflicts.

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void test() {
        System.out.println("B");
    }
}
```

```java
class C implements A, B {
}
```

Compilation error.

Java requires explicit resolution.

---

# 74. Default Methods

## 74.1 What Is a Default Method?

A default method is an interface method that provides an implementation.

Introduced in:

```text
Java 8
```

Syntax:

```java
interface Logger {

    default void log() {

        System.out.println("Logging");

    }
}
```

---

# 74.2 Why Default Methods Were Introduced

Before Java 8:

```java
interface Collection {

    void add();
}
```

If millions of classes implemented the interface, adding a new abstract method would break all implementations.

Default methods allow interfaces to evolve.

Example:

```java
interface Collection {

    void add();

    default void print() {
        System.out.println("Collection");
    }
}
```

Existing implementations automatically receive the default implementation.

---

# 74.3 Default Method Example

```java
interface Vehicle {

    default void start() {
        System.out.println("Vehicle started");
    }
}
```

```java
class Car implements Vehicle {

}
```

```java
Car car = new Car();

car.start();
```

Output:

```text
Vehicle started
```

---

# 74.4 Overriding a Default Method

```java
class Car implements Vehicle {

    @Override
    public void start() {
        System.out.println("Car started");
    }
}
```

Now:

```java
new Car().start();
```

Output:

```text
Car started
```

---

# 74.5 Default Methods Are Inherited

If a class does not override the default method:

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
class B implements A {

}
```

`B` receives the default behavior.

---

# 74.6 Default Method vs Abstract Method

Abstract:

```java
interface A {

    void test();
}
```

Implementation required.

Default:

```java
interface A {

    default void test() {
    }
}
```

Implementation optional.

---

# 74.7 Default Methods Cannot Be Static

This is invalid:

```java
interface A {

    static default void test() {
    }
}
```

A method cannot be both:

```text
static
```

and

```text
default
```

---

# 74.8 Default Methods and `Object`

An interface cannot provide a default implementation for methods corresponding to public methods of `Object`.

For example, this is not allowed:

```java
interface A {

    default String toString() {
        return "A";
    }
}
```

The reason is that `Object` is the ultimate class implementation source for these methods, and interface default methods cannot override `Object` methods.

---

# 75. Interface Conflict Resolution

Java has well-defined rules for resolving interface method conflicts.

A useful rule hierarchy is:

```text
1. Class method wins
2. More specific interface wins
3. Conflicting unrelated defaults require override
```

---

# 75.1 Rule 1 - Class Wins Over Interface

```java
interface A {

    default void test() {
        System.out.println("Interface");
    }
}
```

```java
class Parent {

    public void test() {
        System.out.println("Parent");
    }
}
```

```java
class Child
        extends Parent
        implements A {
}
```

Usage:

```java
new Child().test();
```

Output:

```text
Parent
```

The class implementation wins.

---

# 75.2 Rule 2 - More Specific Interface Wins

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
interface B extends A {

    @Override
    default void test() {
        System.out.println("B");
    }
}
```

```java
class C implements B {
}
```

Usage:

```java
new C().test();
```

Output:

```text
B
```

`B` is more specific than `A`.

---

# 75.3 Rule 3 - Unrelated Interfaces Cause Conflict

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void test() {
        System.out.println("B");
    }
}
```

```java
class C implements A, B {
}
```

Compilation error.

Java cannot choose between:

```text
A.test()

B.test()
```

---

# 75.4 Explicit Conflict Resolution

```java
class C implements A, B {

    @Override
    public void test() {

        A.super.test();

    }
}
```

Or:

```java
class C implements A, B {

    @Override
    public void test() {

        B.super.test();

    }
}
```

---

# 75.5 Combining Both Implementations

You can call both:

```java
class C implements A, B {

    @Override
    public void test() {

        A.super.test();

        B.super.test();

    }
}
```

Output:

```text
A
B
```

---

# 75.6 `InterfaceName.super`

Syntax:

```java
InterfaceName.super.method();
```

Example:

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void test() {
        System.out.println("B");
    }
}
```

```java
class C implements A, B {

    @Override
    public void test() {

        A.super.test();

    }
}
```

This explicitly selects the interface default implementation.

---

# 75.7 You Cannot Use Arbitrary Interface

You cannot write:

```java
A.super.test();
```

unless:

```text
C directly implements A
```

or the interface relationship makes that qualified super invocation legal.

You cannot use it as a general-purpose way to access any interface implementation anywhere in the hierarchy.

---

# 75.8 Interface Conflict with Abstract Class

Suppose:

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
abstract class Parent {

    abstract void test();
}
```

```java
class Child
        extends Parent
        implements A {
}
```

`Child` still has to satisfy the abstract class contract.

The inherited abstract class method takes precedence over the interface default.

A concrete child must implement:

```java
@Override
public void test() {
}
```

---

# 75.9 Conflict Resolution Example

Consider:

```java
interface A {

    default void print() {
        System.out.println("A");
    }
}
```

```java
interface B extends A {

    default void print() {
        System.out.println("B");
    }
}
```

```java
interface C extends A {

    default void print() {
        System.out.println("C");
    }
}
```

Now:

```java
class D implements B, C {
}
```

`B` and `C` are unrelated interfaces.

Both provide a default implementation.

Therefore:

```text
Compilation Error
```

Resolve:

```java
class D implements B, C {

    @Override
    public void print() {

        B.super.print();

    }
}
```

---

# 75.10 Interface Inheritance Graph

```text
        A
       / \
      B   C
       \ /
        D
```

If:

```text
B -> print()
C -> print()
```

and both are unrelated,

then:

```text
D
|
+-- B.print()
|
+-- C.print()
```

is ambiguous.

Therefore D must resolve it.

---

# 75.11 Conflict Resolution Cheat Sheet

```text
Class method
     |
     | wins
     ↓
Interface default
```

For interfaces:

```text
More specific interface
        |
        ↓
Less specific interface
```

If two unrelated interfaces provide defaults:

```text
Conflict
   ↓
Child must override
```

---

# 75.12 Complete Example

```java
interface A {

    default void process() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void process() {
        System.out.println("B");
    }
}
```

```java
class Service implements A, B {

    @Override
    public void process() {

        System.out.println("Service");

        A.super.process();

        B.super.process();
    }
}
```

Usage:

```java
Service service = new Service();

service.process();
```

Output:

```text
Service
A
B
```

---

# Design Principles Summary

## Liskov Substitution Principle

Ask:

```text
Can the child safely replace the parent?
```

If no:

```text
Inheritance may be wrong.
```

---

## Composition Over Inheritance

Ask:

```text
Is this really IS-A?
```

If not:

```text
Use composition.
```

---

## Tight Coupling

Inheritance creates a stronger dependency:

```text
Parent
  ↑
Child
```

Composition often reduces it:

```text
Service
   |
   +---- Dependency
```

---

## Fragile Base Class

Changing:

```text
Parent
```

can unexpectedly change:

```text
Child
```

Therefore:

```text
Keep inheritance contracts stable.
```

---

## Multiple Interfaces

Java supports:

```java
class C implements A, B, C {
}
```

This enables multiple capabilities.

---

## Default Methods

Default methods provide reusable interface behavior.

```java
default void method() {
}
```

---

## Interface Conflict

If two unrelated interfaces provide the same default:

```text
A.defaultMethod()
B.defaultMethod()
```

The implementing class must resolve the conflict.

---

# Interview Questions

## LSP

1. What is Liskov Substitution Principle?
2. Give a real-world example of LSP violation.
3. Explain the Rectangle-Square problem.
4. How do you identify an LSP violation?
5. How does LSP relate to method overriding?

---

## Composition

6. Why favor composition over inheritance?
7. Difference between composition and inheritance?
8. When should inheritance be preferred?
9. How does dependency injection use composition?
10. How does composition improve testability?

---

## Coupling

11. Why does inheritance create tight coupling?
12. How can protected fields increase coupling?
13. What is the fragile base class problem?
14. How can `final` methods reduce inheritance fragility?

---

## Interfaces

15. Can a class implement multiple interfaces?
16. Can an interface extend multiple interfaces?
17. What is multiple inheritance of type?
18. How does Java avoid the Diamond Problem with interfaces?

---

## Default Methods

19. Why were default methods introduced?
20. Can an interface have multiple default methods?
21. Can a default method be static?
22. Can a default method override `Object.toString()`?
23. What happens when two interfaces have the same default method?

---

## Advanced

24. Explain interface conflict resolution.
25. What happens when a class method conflicts with an interface default?
26. What happens when two unrelated interfaces provide the same default?
27. What happens when one interface extends another and both define the same default?
28. Explain `InterfaceName.super.method()`.
29. Why does the class implementation have priority over interface defaults?
30. How do default methods affect binary compatibility?

---

# Key Takeaways

- **LSP** requires subclasses to remain behaviorally substitutable for their parent.
- A syntactically valid inheritance relationship can still be a bad design.
- **Composition** is often preferable because it reduces coupling and increases flexibility.
- Inheritance creates a strong dependency between the parent and child.
- The **Fragile Base Class Problem** occurs when superclass changes unexpectedly affect subclasses.
- Java supports **multiple inheritance of type** through interfaces.
- Java does not support multiple inheritance of classes.
- Default methods allow interfaces to provide behavior.
- When two unrelated interfaces provide conflicting default methods, the implementing class must resolve the conflict.
- Class methods take precedence over interface default methods.
- More-specific interface methods take precedence over less-specific interface methods.
- `InterfaceName.super.method()` explicitly selects a permitted interface default implementation.
- Good inheritance design is about **behavioral contracts and substitutability**, not merely code reuse.

---

# Final Mental Model

```text
                    Inheritance
                         |
          +--------------+--------------+
          |                             |
      Is it truly IS-A?              No
          |                             |
         Yes                       Composition
          |
      Can child safely
      replace parent?
          |
     +----+----+
     |         |
    Yes        No
     |         |
   LSP OK   Redesign
     |
     |
  Inheritance
     |
     +----------------------------+
     |                            |
 Shared behavior             Controlled hierarchy
     |                            |
 Abstract Class             Final / Sealed
     |
     |
 Multiple capabilities?
     |
 Interface
     |
     +----------------------------+
     |
 Default methods
     |
     +----------------------------+
     |
 Conflicts?
     |
     +------ No ------> Use inherited default
     |
    Yes
     |
 Implementing class resolves conflict
     |
 InterfaceName.super.method()
```
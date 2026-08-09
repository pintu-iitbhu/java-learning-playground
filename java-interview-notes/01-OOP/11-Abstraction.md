# Abstraction in Java

> **Abstraction is the process of exposing only the essential behavior of an object while hiding unnecessary implementation details.**

Abstraction answers:

> **"What should this object do?"**

rather than:

> **"How exactly does this object do it?"**

In Java, abstraction is primarily achieved using:

1. **Abstract Classes**
2. **Interfaces**

---

# 1. What is Abstraction?

Abstraction is an Object-Oriented Programming principle where we expose the **essential characteristics and behaviors** of an object while hiding the implementation details.

### Real-world example

Consider an ATM.

You can:

```text
Insert Card
Enter PIN
Withdraw Money
Check Balance
```

You don't need to know:

```text
How the bank validates the PIN
How the database is queried
How the transaction is persisted
How the bank communicates with another service
```

The ATM exposes the **contract** and hides the **implementation**.

```text
                ATM
                 |
        ---------------------
        |        |          |
     Withdraw  Deposit   Balance
        |
        ↓
   Hidden Implementation
        |
   ----------------
   |              |
 Database      Bank APIs
```

This is abstraction.

---

# 2. Abstraction vs Encapsulation

These concepts are related but different.

## Abstraction

Focuses on:

> **What should be exposed?**

It hides implementation complexity.

Example:

```java
interface PaymentService {

    void pay(double amount);
}
```

The caller only knows:

```java
pay(1000);
```

It doesn't know how payment happens.

---

## Encapsulation

Focuses on:

> **How should data and implementation be protected?**

Example:

```java
class BankAccount {

    private double balance;

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
        }
    }
}
```

The `balance` field is hidden using `private`.

---

## Key Difference

| Abstraction                                | Encapsulation                           |
| ------------------------------------------ | --------------------------------------- |
| Hides implementation complexity            | Hides/protects internal state           |
| Focuses on behavior                        | Focuses on data + implementation        |
| Answers "What?"                            | Answers "How is access controlled?"     |
| Achieved using interfaces/abstract classes | Achieved using access modifiers/classes |
| Design-level concept                       | Implementation-level mechanism          |

---

# 3. Why Do We Need Abstraction?

Without abstraction, clients become tightly coupled to implementation details.

Consider:

```java
class PaymentService {

    public void pay() {

        MySQLConnection connection = new MySQLConnection();

        connection.connect();

        // payment logic
    }
}
```

The `PaymentService` directly depends on MySQL.

If we move to PostgreSQL:

```java
class PaymentService {

    public void pay() {

        PostgreSQLConnection connection = new PostgreSQLConnection();

        connection.connect();

        // payment logic
    }
}
```

We have to modify the business logic.

With abstraction:

```java
interface Database {

    void connect();
}
```

Implementations:

```java
class MySQLDatabase implements Database {

    @Override
    public void connect() {
        System.out.println("Connecting to MySQL");
    }
}
```

```java
class PostgreSQLDatabase implements Database {

    @Override
    public void connect() {
        System.out.println("Connecting to PostgreSQL");
    }
}
```

Business logic:

```java
class PaymentService {

    private final Database database;

    PaymentService(Database database) {
        this.database = database;
    }

    public void pay() {

        database.connect();

        // payment logic
    }
}
```

Now:

```java
Database database = new MySQLDatabase();

PaymentService service = new PaymentService(database);
```

or:

```java
Database database = new PostgreSQLDatabase();

PaymentService service = new PaymentService(database);
```

The business logic doesn't change.

---

# 4. Abstraction in Java

Java provides two primary mechanisms:

```text
                 Abstraction
                     |
             -----------------
             |               |
      Abstract Class      Interface
```

---

# 5. Abstract Class

An abstract class is a class declared using the `abstract` keyword.

```java
abstract class Animal {

    abstract void makeSound();
}
```

An abstract class:

* Cannot be instantiated directly
* Can contain abstract methods
* Can contain concrete methods
* Can contain fields
* Can have constructors
* Can have static methods
* Can have final methods
* Can have instance methods
* Can participate in inheritance

---

# 6. Basic Abstract Class Example

```java
abstract class Animal {

    abstract void makeSound();

    void sleep() {
        System.out.println("Sleeping");
    }
}
```

Child class:

```java
class Dog extends Animal {

    @Override
    void makeSound() {
        System.out.println("Bark");
    }
}
```

Usage:

```java
Animal animal = new Dog();

animal.makeSound();
animal.sleep();
```

Output:

```text
Bark
Sleeping
```

Notice:

```java
Animal animal = new Dog();
```

The reference type is:

```text
Animal
```

but the actual object is:

```text
Dog
```

This combines:

* Abstraction
* Inheritance
* Polymorphism
* Dynamic method dispatch

---

# 7. Why Can't We Instantiate an Abstract Class?

This is illegal:

```java
abstract class Animal {
}
```

```java
Animal animal = new Animal();
```

Compilation error.

Why?

Because an abstract class may contain incomplete behavior.

Example:

```java
abstract class Animal {

    abstract void makeSound();
}
```

What should this do?

```java
Animal animal = new Animal();

animal.makeSound();
```

There is no implementation for `makeSound()`.

Therefore Java prevents direct instantiation.

---

# 8. Can Abstract Classes Have Constructors?

Yes.

This is an important interview question.

```java
abstract class Animal {

    Animal() {
        System.out.println("Animal constructor");
    }
}
```

```java
class Dog extends Animal {

    Dog() {
        System.out.println("Dog constructor");
    }
}
```

```java
Dog dog = new Dog();
```

Output:

```text
Animal constructor
Dog constructor
```

Even though `Animal` cannot be instantiated directly, its constructor executes when a subclass object is created.

---

# 9. Why Does an Abstract Class Need a Constructor?

Because the abstract class can contain state.

```java
abstract class Animal {

    protected String name;

    Animal(String name) {
        this.name = name;
    }
}
```

```java
class Dog extends Animal {

    Dog(String name) {
        super(name);
    }
}
```

```java
Dog dog = new Dog("Bruno");
```

The parent portion of the object must be initialized.

Conceptually:

```text
Dog Object
-----------------------
| Animal state        |
| name = "Bruno"      |
-----------------------
| Dog state           |
-----------------------
```

---

# 10. Abstract Method

An abstract method is a method declared without an implementation.

```java
abstract void makeSound();
```

It ends with:

```java
;
```

instead of:

```java
{
}
```

Example:

```java
abstract class Animal {

    abstract void makeSound();
}
```

Subclass must provide implementation:

```java
class Dog extends Animal {

    @Override
    void makeSound() {
        System.out.println("Bark");
    }
}
```

---

# 11. Abstract Method Rules

An abstract method:

* Has no method body
* Must be overridden by a concrete subclass
* Cannot be `private`
* Cannot be `final`
* Cannot be `static`
* Can have visibility such as `public`, `protected`, or package-private

---

# 12. Why Can't an Abstract Method Be Final?

`abstract` means:

> "Subclass must provide an implementation."

`final` means:

> "Subclass cannot override this method."

Therefore:

```java
abstract final void test();
```

is contradictory.

Java doesn't allow it.

---

# 13. Why Can't an Abstract Method Be Private?

A private method is not inherited by subclasses.

But an abstract method requires subclass implementation.

Therefore:

```java
abstract private void test();
```

is illegal.

---

# 14. Why Can't an Abstract Method Be Static?

Static methods belong to the class rather than an object.

They are not dynamically overridden.

Abstract methods require subclass implementation and participate in overriding.

Therefore:

```java
abstract static void test();
```

is illegal.

---

# 15. Abstract Class Can Contain Concrete Methods

An abstract class doesn't mean:

> "All methods must be abstract."

It can contain both:

```text
Abstract methods
+
Concrete methods
```

Example:

```java
abstract class Vehicle {

    abstract void start();

    void stop() {
        System.out.println("Vehicle stopped");
    }
}
```

Subclass:

```java
class Car extends Vehicle {

    @Override
    void start() {
        System.out.println("Car started");
    }
}
```

---

# 16. Abstract Class Can Contain Fields

```java
abstract class Employee {

    protected String name;

    protected double salary;
}
```

Subclass:

```java
class Developer extends Employee {

    void printDetails() {
        System.out.println(name);
        System.out.println(salary);
    }
}
```

---

# 17. Abstract Class Can Have Static Members

```java
abstract class Animal {

    static int count = 0;

    static void printCount() {
        System.out.println(count);
    }
}
```

This is completely valid.

---

# 18. Abstract Class Can Have Final Methods

```java
abstract class Animal {

    final void breathe() {
        System.out.println("Breathing");
    }

    abstract void makeSound();
}
```

Subclass:

```java
class Dog extends Animal {

    @Override
    void makeSound() {
        System.out.println("Bark");
    }
}
```

The subclass cannot override:

```java
breathe()
```

---

# 19. Abstract Class Can Have Private Methods

Yes.

```java
abstract class PaymentService {

    private void validate() {
        System.out.println("Validating");
    }

    abstract void pay();
}
```

The private method is implementation detail of the abstract class.

---

# 20. Can an Abstract Class Be Final?

No.

```java
abstract final class Animal {
}
```

is illegal.

Reason:

```text
abstract
    ↓
expects inheritance

final
    ↓
prevents inheritance
```

These concepts conflict.

---

# 21. Abstract Class and Inheritance

Abstract classes are designed to be inherited.

```java
abstract class Animal {

    abstract void makeSound();
}
```

```java
class Dog extends Animal {

    @Override
    void makeSound() {
        System.out.println("Bark");
    }
}
```

---

# 22. What Happens If a Subclass Doesn't Implement Abstract Methods?

Suppose:

```java
abstract class Animal {

    abstract void makeSound();
}
```

Child:

```java
class Dog extends Animal {
}
```

This is illegal because `Dog` is concrete.

But this is valid:

```java
abstract class Dog extends Animal {
}
```

An abstract subclass can postpone implementation.

---

# 23. Multi-Level Abstraction

```java
abstract class Animal {

    abstract void eat();
}
```

```java
abstract class Mammal extends Animal {

    abstract void walk();
}
```

```java
class Dog extends Mammal {

    @Override
    void eat() {
        System.out.println("Dog eats");
    }

    @Override
    void walk() {
        System.out.println("Dog walks");
    }
}
```

The concrete class must implement all inherited abstract methods.

---

# 24. Abstract Class Reference

You can have:

```java
Animal animal;
```

but cannot have:

```java
new Animal();
```

Example:

```java
Animal animal = new Dog();
```

This is valid.

The reference type determines what members are accessible at compile time.

The actual object determines overridden behavior at runtime.

---

# 25. Abstraction + Polymorphism

This is one of the most important combinations in Java.

```java
abstract class Payment {

    abstract void pay();
}
```

Implementations:

```java
class CardPayment extends Payment {

    @Override
    void pay() {
        System.out.println("Card payment");
    }
}
```

```java
class UPIPayment extends Payment {

    @Override
    void pay() {
        System.out.println("UPI payment");
    }
}
```

Client:

```java
void processPayment(Payment payment) {
    payment.pay();
}
```

Now:

```java
processPayment(new CardPayment());

processPayment(new UPIPayment());
```

The client depends on:

```text
Payment abstraction
```

rather than:

```text
CardPayment
UPIPayment
```

This is a major software-design principle.

---

# 26. Interface

An interface defines a contract that classes can implement.

```java
interface Payment {

    void pay();
}
```

Implementation:

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Card payment");
    }
}
```

---

# 27. Interface as Abstraction

An interface typically represents:

> **A capability or contract.**

Example:

```java
interface Flyable {

    void fly();
}
```

Classes:

```java
class Bird implements Flyable {

    @Override
    public void fly() {
        System.out.println("Bird flying");
    }
}
```

```java
class Airplane implements Flyable {

    @Override
    public void fly() {
        System.out.println("Airplane flying");
    }
}
```

Both classes have completely different implementations.

But both satisfy:

```text
Flyable
```

---

# 28. Abstract Class vs Interface

| Feature              | Abstract Class                      | Interface                                         |
| -------------------- | ----------------------------------- | ------------------------------------------------- |
| Keyword              | `abstract class`                    | `interface`                                       |
| Inheritance          | `extends`                           | `implements`                                      |
| Multiple inheritance | No                                  | Multiple interfaces allowed                       |
| Constructor          | Yes                                 | No                                                |
| Instance fields      | Yes                                 | No traditional instance fields                    |
| Static fields        | Yes                                 | Yes                                               |
| Abstract methods     | Yes                                 | Yes                                               |
| Concrete methods     | Yes                                 | Yes                                               |
| `private` methods    | Yes                                 | Supported since Java 9                            |
| `default` methods    | No special concept                  | Yes                                               |
| `static` methods     | Yes                                 | Yes                                               |
| `final` methods      | Yes                                 | No instance final methods as a contract mechanism |
| Object state         | Can maintain state                  | Cannot have instance state                        |
| Primary purpose      | Shared abstraction + implementation | Contract/capability                               |

---

# 29. Java 8 Interface Default Methods

Before Java 8, interfaces primarily contained abstract method declarations.

Java 8 introduced:

```java
default
```

Example:

```java
interface Vehicle {

    void start();

    default void stop() {
        System.out.println("Vehicle stopped");
    }
}
```

Implementation:

```java
class Car implements Vehicle {

    @Override
    public void start() {
        System.out.println("Car started");
    }
}
```

`Car` automatically inherits the default method.

---

# 30. Why Were Default Methods Introduced?

Main reason:

> **Interface evolution without breaking existing implementations.**

Suppose:

```java
interface Payment {

    void pay();
}
```

Hundreds of classes implement it.

If we add:

```java
void refund();
```

every implementation breaks.

Default method allows:

```java
interface Payment {

    void pay();

    default void refund() {
        System.out.println("Default refund");
    }
}
```

Existing implementations continue working.

---

# 31. Interface Static Methods

Interfaces can contain static methods.

```java
interface MathUtil {

    static int square(int n) {
        return n * n;
    }
}
```

Call:

```java
int result = MathUtil.square(5);
```

Not:

```java
MathUtil util = new MathUtil();
util.square(5);
```

Static interface methods belong to the interface itself.

---

# 32. Interface Private Methods

Since Java 9, interfaces can contain private methods.

```java
interface Payment {

    default void pay() {
        validate();
        System.out.println("Payment");
    }

    private void validate() {
        System.out.println("Validation");
    }
}
```

Private methods help share implementation between default methods.

They are not inherited by implementing classes.

---

# 33. Interface Fields

Fields declared inside an interface are implicitly:

```java
public static final
```

Example:

```java
interface Constants {

    int MAX_RETRIES = 3;
}
```

Equivalent to:

```java
public static final int MAX_RETRIES = 3;
```

Therefore:

```java
Constants.MAX_RETRIES
```

---

# 34. Why Interface Fields Are Constants

Interfaces represent contracts.

Historically, Java used interface fields primarily for constants.

Modern Java generally recommends dedicated constant classes/enums/configuration instead of abusing interfaces as constant containers.

Avoid:

```java
interface AppConstants {

    int MAX_USERS = 1000;
}
```

Prefer:

```java
final class AppConstants {

    private AppConstants() {
    }

    static final int MAX_USERS = 1000;
}
```

---

# 35. Multiple Interfaces

Java does not allow:

```java
class Dog extends Animal, Mammal {
}
```

because Java doesn't support multiple class inheritance.

But it allows:

```java
class Dog implements Runnable, Serializable {
}
```

A class can implement multiple interfaces.

---

# 36. Interface Multiple Inheritance

Interfaces can extend multiple interfaces.

```java
interface A {

    void a();
}
```

```java
interface B {

    void b();
}
```

```java
interface C extends A, B {

    void c();
}
```

Implementation:

```java
class Test implements C {

    @Override
    public void a() {
    }

    @Override
    public void b() {
    }

    @Override
    public void c() {
    }
}
```

---

# 37. Diamond Problem

Consider:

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

Now:

```java
class C implements A, B {
}
```

Which `test()` should execute?

Java requires the class to resolve the conflict.

```java
class C implements A, B {

    @Override
    public void test() {
        A.super.test();
    }
}
```

---

# 38. Interface Default Method Resolution Rules

Important hierarchy:

```text
Class method
     ↓
More specific interface
     ↓
Inherited default method
```

If a class already has a concrete method, it generally wins over an interface default method.

Example:

```java
class Parent {

    public void test() {
        System.out.println("Parent");
    }
}
```

```java
interface A {

    default void test() {
        System.out.println("A");
    }
}
```

```java
class Child extends Parent implements A {
}
```

Calling:

```java
new Child().test();
```

prints:

```text
Parent
```

---

# 39. Abstract Class vs Interface: Design Perspective

Use an abstract class when:

```text
Objects share:
- State
- Common implementation
- Constructor logic
- Strong IS-A relationship
```

Use an interface when:

```text
Objects share:
- Contract
- Capability
- Behavior
- Role
```

Example:

```java
abstract class Vehicle {

    protected String registrationNumber;

    abstract void start();
}
```

Interface:

```java
interface Electric {

    void charge();
}
```

A car can:

```java
class ElectricCar extends Vehicle implements Electric {
}
```

This gives:

```text
Vehicle → identity/common state
Electric → capability
```

---

# 40. Template Method Pattern

Abstract classes are frequently used to implement the Template Method pattern.

```java
abstract class DataProcessor {

    public final void process() {

        readData();

        processData();

        saveData();
    }

    protected abstract void readData();

    protected abstract void processData();

    protected abstract void saveData();
}
```

Implementation:

```java
class CSVProcessor extends DataProcessor {

    @Override
    protected void readData() {
        System.out.println("Read CSV");
    }

    @Override
    protected void processData() {
        System.out.println("Process CSV");
    }

    @Override
    protected void saveData() {
        System.out.println("Save CSV");
    }
}
```

The algorithm is fixed:

```text
read
 ↓
process
 ↓
save
```

Implementation details vary.

This is abstraction.

---

# 41. Abstraction in Framework Design

Frameworks heavily rely on abstraction.

Example:

```java
interface Repository<T> {

    T findById(Long id);

    void save(T entity);
}
```

Different implementations:

```java
class MySQLRepository implements Repository<User> {
}
```

```java
class MongoRepository implements Repository<User> {
}
```

Application code can depend on:

```java
Repository<User>
```

rather than a concrete database implementation.

---

# 42. Abstraction and Dependency Inversion

Abstraction is strongly connected to the Dependency Inversion Principle.

Bad:

```java
class OrderService {

    private final MySQLRepository repository =
        new MySQLRepository();
}
```

High-level code directly depends on low-level implementation.

Better:

```java
interface OrderRepository {

    void save(Order order);
}
```

```java
class OrderService {

    private final OrderRepository repository;

    OrderService(OrderRepository repository) {
        this.repository = repository;
    }
}
```

Now:

```text
OrderService
     |
     ↓
OrderRepository
     ↑
     |
MySQLRepository
```

The abstraction sits between the high-level and low-level components.

---

# 43. Abstraction and Dependency Injection

Abstraction works extremely well with Dependency Injection.

```java
interface PaymentGateway {

    void charge(double amount);
}
```

Implementation:

```java
class StripeGateway implements PaymentGateway {

    @Override
    public void charge(double amount) {
        System.out.println("Stripe payment");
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

    void pay(double amount) {
        gateway.charge(amount);
    }
}
```

Now:

```java
PaymentGateway gateway = new StripeGateway();

PaymentService service =
    new PaymentService(gateway);
```

The service depends on the abstraction.

---

# 44. Abstraction and Testing

Abstraction makes testing easier.

Production:

```java
class PaymentService {

    private final PaymentGateway gateway;

    PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }
}
```

Test:

```java
class MockPaymentGateway implements PaymentGateway {

    @Override
    public void charge(double amount) {
        System.out.println("Mock payment");
    }
}
```

Test:

```java
PaymentGateway gateway = new MockPaymentGateway();

PaymentService service =
    new PaymentService(gateway);
```

We can test business logic without calling a real payment provider.

---

# 45. Abstraction and Loose Coupling

Without abstraction:

```text
Service
  |
  ↓
Concrete Implementation
```

Strong coupling.

With abstraction:

```text
Service
  |
  ↓
Interface
  ↑
  |
Implementation
```

Loose coupling.

Benefits:

* Easier testing
* Easier replacement
* Easier maintenance
* Easier extension
* Lower coupling
* Better separation of concerns

---

# 46. Abstraction and Open/Closed Principle

The Open/Closed Principle says software entities should be:

> Open for extension, closed for modification.

Example:

```java
interface NotificationSender {

    void send(String message);
}
```

Implementations:

```java
class EmailSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("Email");
    }
}
```

```java
class SmsSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("SMS");
    }
}
```

Later:

```java
class PushSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("Push");
    }
}
```

Existing code doesn't necessarily need modification.

---

# 47. Abstraction and Liskov Substitution Principle

Suppose:

```java
interface Bird {

    void fly();
}
```

Then:

```java
class Penguin implements Bird {

    @Override
    public void fly() {
        throw new UnsupportedOperationException();
    }
}
```

This abstraction is wrong.

Not every bird can fly.

Better:

```java
interface Bird {
}
```

```java
interface FlyingBird extends Bird {

    void fly();
}
```

Now:

```java
class Sparrow implements FlyingBird {

    @Override
    public void fly() {
    }
}
```

```java
class Penguin implements Bird {
}
```

Good abstraction should model the domain correctly.

---

# 48. Bad Abstraction

An abstraction is bad when it forces unrelated implementations to implement irrelevant behavior.

Example:

```java
interface Worker {

    void work();

    void eat();

    void sleep();
}
```

Suppose:

```java
class Robot implements Worker {
}
```

A robot doesn't need:

```java
eat();
sleep();
```

This violates Interface Segregation.

Better:

```java
interface Workable {

    void work();
}
```

```java
interface Eatable {

    void eat();
}
```

```java
interface Sleepable {

    void sleep();
}
```

Now classes implement only relevant capabilities.

---

# 49. Abstraction Should Be Stable

A good abstraction should change less frequently than implementations.

Example:

```java
interface PaymentGateway {

    void pay(PaymentRequest request);
}
```

Implementations may change:

```text
Stripe
Razorpay
Adyen
PayPal
Bank Gateway
Mock Gateway
```

The business layer should remain stable.

---

# 50. Leaky Abstraction

A leaky abstraction occurs when implementation details become visible through the abstraction.

Example:

```java
interface Database {

    void query(String sql);
}
```

This leaks SQL/database implementation details.

A higher-level abstraction might be:

```java
interface UserRepository {

    User findById(Long id);
}
```

Now the caller doesn't care whether the implementation uses:

```text
MySQL
PostgreSQL
MongoDB
Redis
External API
```

This is usually a stronger abstraction.

---

# 51. Abstraction vs Hiding

These terms are related but not identical.

### Abstraction

Decides:

```text
What should the client know?
```

### Information hiding

Decides:

```text
What should the client NOT know?
```

### Encapsulation

Provides mechanisms to enforce boundaries.

Example:

```java
class BankAccount {

    private double balance;

    public void withdraw(double amount) {
        // validation + business rules
    }
}
```

The abstraction is:

```text
withdraw()
```

The hidden details are:

```text
validation
database
transaction
logging
security
```

---

# 52. Abstraction in Java Collections

A great example:

```java
List<String> names = new ArrayList<>();
```

The application depends on:

```java
List
```

rather than:

```java
ArrayList
```

You could replace it:

```java
List<String> names = new LinkedList<>();
```

The client still works with the `List` abstraction.

Similarly:

```java
Map<String, Integer> map =
    new HashMap<>();
```

The client depends on:

```java
Map
```

rather than the implementation.

---

# 53. Why Prefer Interface References?

Prefer:

```java
List<String> list = new ArrayList<>();
```

over:

```java
ArrayList<String> list = new ArrayList<>();
```

when the client only needs `List` behavior.

Benefits:

```text
Lower coupling
Better substitution
Easier testing
Easier implementation replacement
Cleaner API design
```

But don't blindly use interfaces if you genuinely need implementation-specific operations.

---

# 54. Abstraction and API Design

Public APIs should expose the minimum necessary abstraction.

Bad:

```java
public ArrayList<User> getUsers() {
    return users;
}
```

Potentially better:

```java
public List<User> getUsers() {
    return users;
}
```

Even better in some cases:

```java
public Collection<User> getUsers() {
    return users;
}
```

Or:

```java
public Stream<User> getUsers() {
    return users.stream();
}
```

The correct abstraction depends on what callers actually need.

---

# 55. Abstract Class Memory Perspective

Suppose:

```java
abstract class Animal {

    int age;

    abstract void makeSound();
}
```

```java
class Dog extends Animal {

    @Override
    void makeSound() {
        System.out.println("Bark");
    }
}
```

When:

```java
Dog dog = new Dog();
```

the heap contains a `Dog` object.

Conceptually:

```text
Heap
--------------------------------
Dog Object
--------------------------------
Object Header
Animal.age
Dog fields
--------------------------------
```

There is **not** a separate `Animal` object.

The object contains inherited state as part of the complete `Dog` object.

---

# 56. Abstract Class and JVM

The JVM does not create a separate "abstract object."

When:

```java
new Dog()
```

is executed:

```text
Dog object
    |
    +-- inherited Animal state
    |
    +-- Dog state
```

The JVM verifies class constraints and resolves method references according to JVM rules.

Abstract methods do not have a normal implementation body in the abstract class.

---

# 57. Abstract Method Invocation

Consider:

```java
abstract class Animal {

    abstract void sound();
}
```

```java
class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Bark");
    }
}
```

```java
Animal animal = new Dog();

animal.sound();
```

At compile time:

```text
Reference type = Animal
```

At runtime:

```text
Actual object = Dog
```

Therefore overridden behavior executes:

```text
Dog.sound()
```

This is runtime polymorphism.

---

# 58. Abstract Class and Method Dispatch

For normal instance methods, JVM bytecode commonly uses:

```text
invokevirtual
```

for virtual dispatch.

Interface method invocation commonly uses:

```text
invokeinterface
```

Some special calls, such as:

```java
super.method()
```

use:

```text
invokespecial
```

The important conceptual point is:

```text
Compile time
    ↓
Determine valid method based on reference type

Runtime
    ↓
Select overridden implementation based on actual object
```

---

# 59. Abstract Method and Bytecode

Consider:

```java
abstract class Animal {

    abstract void sound();
}
```

The abstract method has no normal Java method body.

The class file represents the method as abstract.

The JVM uses class/interface metadata to understand that the method is abstract.

A concrete subclass provides the actual implementation.

---

# 60. Abstract Class Initialization

Example:

```java
abstract class Parent {

    static {
        System.out.println("Parent static block");
    }

    {
        System.out.println("Parent instance block");
    }

    Parent() {
        System.out.println("Parent constructor");
    }
}
```

```java
class Child extends Parent {

    static {
        System.out.println("Child static block");
    }

    {
        System.out.println("Child instance block");
    }

    Child() {
        System.out.println("Child constructor");
    }
}
```

```java
new Child();
```

Typical initialization order:

```text
Parent static initialization
Child static initialization

Parent instance initialization
Parent constructor

Child instance initialization
Child constructor
```

The abstract nature of `Parent` does not prevent initialization of its parent portion.

---

# 61. Abstract Class Can Have Instance Initializers

```java
abstract class Animal {

    {
        System.out.println("Animal instance initializer");
    }

    abstract void sound();
}
```

Valid.

---

# 62. Abstract Class Can Have Static Initializers

```java
abstract class Animal {

    static {
        System.out.println("Animal initialized");
    }
}
```

Valid.

---

# 63. Can an Abstract Class Have No Abstract Methods?

Yes.

```java
abstract class Utility {

    void print() {
        System.out.println("Hello");
    }
}
```

Why make it abstract?

Possibilities:

* Prevent direct instantiation
* Define a base type
* Force subclassing
* Represent an incomplete domain abstraction

---

# 64. Can an Abstract Class Implement an Interface Without Implementing Its Methods?

Yes.

```java
interface Payment {

    void pay();
}
```

```java
abstract class BasePayment implements Payment {
}
```

Because `BasePayment` is abstract, it doesn't have to implement `pay()`.

A concrete subclass must eventually implement it.

---

# 65. Can an Interface Extend an Abstract Class?

No.

An interface can only extend interfaces.

Invalid:

```java
interface A extends AbstractClass {
}
```

A class can:

```java
class A extends AbstractClass
        implements Interface1, Interface2 {
}
```

---

# 66. Can an Abstract Class Implement Multiple Interfaces?

Yes.

```java
abstract class Animal
        implements Runnable, Serializable {
}
```

---

# 67. Can an Interface Extend Multiple Interfaces?

Yes.

```java
interface C extends A, B {
}
```

This is one of Java's forms of multiple inheritance.

---

# 68. Can an Abstract Class Have Main Method?

Yes.

```java
abstract class Test {

    public static void main(String[] args) {
        System.out.println("Main");
    }
}
```

The class being abstract does not prevent its static `main` method from being invoked.

---

# 69. Can an Abstract Class Have a Static Method?

Yes.

```java
abstract class Test {

    static void hello() {
        System.out.println("Hello");
    }
}
```

Call:

```java
Test.hello();
```

---

# 70. Can an Abstract Class Have a Final Method?

Yes.

```java
abstract class Test {

    final void hello() {
        System.out.println("Hello");
    }
}
```

---

# 71. Can an Abstract Class Have Private Methods?

Yes.

```java
abstract class Test {

    private void helper() {
        System.out.println("Helper");
    }
}
```

Private methods are implementation details.

---

# 72. Can an Abstract Class Have Protected Methods?

Yes.

```java
abstract class Test {

    protected abstract void process();
}
```

Subclass can implement with compatible visibility.

---

# 73. Can an Abstract Method Be Protected?

Yes.

```java
abstract class Parent {

    protected abstract void process();
}
```

Subclass:

```java
class Child extends Parent {

    @Override
    protected void process() {
    }
}
```

The implementation cannot reduce visibility.

---

# 74. Can an Abstract Method Be Public?

Yes.

```java
abstract class Parent {

    public abstract void process();
}
```

Implementation:

```java
class Child extends Parent {

    @Override
    public void process() {
    }
}
```

---

# 75. Can an Abstract Method Have Parameters?

Yes.

```java
abstract class Payment {

    abstract void pay(double amount);
}
```

---

# 76. Can an Abstract Method Have a Return Type?

Yes.

```java
abstract class Payment {

    abstract PaymentResult pay(double amount);
}
```

---

# 77. Can an Abstract Method Be Generic?

Yes.

```java
abstract class Repository {

    abstract <T> T find(Class<T> type);
}
```

---

# 78. Can an Abstract Class Be Generic?

Yes.

```java
abstract class Repository<T> {

    abstract T findById(Long id);
}
```

Implementation:

```java
class UserRepository
        extends Repository<User> {

    @Override
    User findById(Long id) {
        return new User();
    }
}
```

---

# 79. Abstract Class with Generics

Generic abstraction is heavily used in frameworks.

```java
abstract class BaseRepository<T, ID> {

    abstract T findById(ID id);

    abstract void save(T entity);
}
```

Implementation:

```java
class UserRepository
        extends BaseRepository<User, Long> {

    @Override
    User findById(Long id) {
        return null;
    }

    @Override
    void save(User user) {
    }
}
```

---

# 80. Covariant Return Types

Abstract methods support covariant return types.

```java
abstract class Animal {

    abstract Animal create();
}
```

Subclass:

```java
class Dog extends Animal {

    @Override
    Dog create() {
        return new Dog();
    }
}
```

`Dog` is a subtype of `Animal`, so this is valid.

---

# 81. Abstraction with Factory Pattern

Abstraction is heavily used in Factory patterns.

```java
interface Payment {

    void pay();
}
```

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
    }
}
```

```java
class UPIPayment implements Payment {

    @Override
    public void pay() {
    }
}
```

Factory:

```java
class PaymentFactory {

    static Payment create(String type) {

        if ("CARD".equals(type)) {
            return new CardPayment();
        }

        if ("UPI".equals(type)) {
            return new UPIPayment();
        }

        throw new IllegalArgumentException();
    }
}
```

Client:

```java
Payment payment =
    PaymentFactory.create("UPI");

payment.pay();
```

The client works with:

```java
Payment
```

rather than concrete classes.

---

# 82. Abstraction with Strategy Pattern

```java
interface PaymentStrategy {

    void pay(double amount);
}
```

Implementations:

```java
class CardStrategy implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Card");
    }
}
```

```java
class UPIStrategy implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("UPI");
    }
}
```

Context:

```java
class PaymentProcessor {

    private final PaymentStrategy strategy;

    PaymentProcessor(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    void process(double amount) {
        strategy.pay(amount);
    }
}
```

Abstraction enables interchangeable algorithms.

---

# 83. Abstraction with Adapter Pattern

```java
interface PaymentProcessor {

    void pay(double amount);
}
```

Legacy implementation:

```java
class LegacyPaymentSystem {

    void makePayment(double amount) {
        System.out.println("Legacy payment");
    }
}
```

Adapter:

```java
class LegacyPaymentAdapter
        implements PaymentProcessor {

    private final LegacyPaymentSystem legacy;

    LegacyPaymentAdapter(
            LegacyPaymentSystem legacy) {
        this.legacy = legacy;
    }

    @Override
    public void pay(double amount) {
        legacy.makePayment(amount);
    }
}
```

The rest of the system depends on:

```java
PaymentProcessor
```

---

# 84. Abstraction in Distributed Systems

In backend systems, abstractions can isolate external dependencies.

Example:

```java
interface PaymentGateway {

    PaymentResponse charge(
        PaymentRequest request
    );
}
```

Implementations:

```text
StripePaymentGateway
AdyenPaymentGateway
RazorpayPaymentGateway
BankPaymentGateway
MockPaymentGateway
```

Business logic:

```java
class PaymentService {

    private final PaymentGateway gateway;

    PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }
}
```

This prevents business logic from becoming tightly coupled to a specific provider.

---

# 85. Abstraction at Microservice Boundaries

Consider:

```text
Order Service
      |
      ↓
PaymentGateway
      |
      +---- Stripe
      |
      +---- Bank
      |
      +---- Internal Payment Service
```

The order service doesn't need to know the internal implementation.

This allows:

```text
provider replacement
failure handling
mocking
testing
routing
fallback
```

without changing core business logic.

---

# 86. Abstraction and Resilience

You can abstract resilience behavior.

```java
interface PaymentGateway {

    PaymentResponse charge(
        PaymentRequest request
    );
}
```

Implementation can internally use:

```text
Retry
Timeout
Circuit Breaker
Fallback
Metrics
Logging
Tracing
```

The caller only sees:

```java
charge(request)
```

However, don't hide important semantics. If retries can cause duplicate payments, idempotency behavior must be clearly designed.

---

# 87. Abstraction and Idempotency

In payment systems:

```java
interface PaymentGateway {

    PaymentResponse charge(
        String idempotencyKey,
        PaymentRequest request
    );
}
```

The abstraction exposes the important contract:

```text
charge
+
idempotency guarantee
```

while hiding:

```text
HTTP
Kafka
Database
Retries
Connection pooling
Serialization
```

Good abstraction hides complexity without hiding important behavior.

---

# 88. Abstraction and Observability

An abstraction can centralize observability:

```java
interface PaymentGateway {

    PaymentResponse charge(
        PaymentRequest request
    );
}
```

Implementation can handle:

```text
Metrics
Tracing
Logging
Latency measurement
Error classification
```

But observability should not make the abstraction misleading.

---

# 89. Abstraction vs Over-Abstraction

Too little abstraction:

```java
PaymentService
    ↓
Stripe SDK
    ↓
HTTP
    ↓
JSON
```

Too much abstraction:

```text
PaymentGateway
PaymentGatewayProvider
PaymentGatewayFactory
PaymentGatewayManager
PaymentGatewayResolver
PaymentGatewayAdapter
PaymentGatewayExecutor
PaymentGatewayStrategy
```

when the system only needs:

```java
PaymentGateway
```

The goal isn't maximum abstraction.

The goal is:

> **Useful abstraction at the right boundary.**

---

# 90. Abstraction Cost

Every abstraction introduces some cost:

```text
More types
More indirection
More interfaces
More navigation
Potential cognitive overhead
```

Therefore:

> Don't create abstractions simply because abstraction is an OOP principle.

Create them where they provide meaningful separation or variation.

---

# 91. Premature Abstraction

Bad:

```java
interface UserNameProvider {
    String getUserName();
}

class DefaultUserNameProvider
        implements UserNameProvider {
}
```

If there is only one implementation and no meaningful variation, this may add unnecessary complexity.

Better:

```java
class UserService {

    String getUserName() {
        return "Pintu";
    }
}
```

Introduce an abstraction when there is a real boundary or reason.

---

# 92. Abstraction and Composition

Modern Java design often combines:

```text
Interfaces
+
Composition
+
Dependency Injection
```

rather than relying heavily on deep inheritance hierarchies.

Example:

```java
interface NotificationSender {

    void send(String message);
}
```

```java
class NotificationService {

    private final NotificationSender sender;

    NotificationService(NotificationSender sender) {
        this.sender = sender;
    }
}
```

This is often more flexible than:

```text
BaseNotificationService
        |
        ↓
EmailNotificationService
        |
        ↓
SpecialEmailNotificationService
```

---

# 93. Abstraction and SOLID

Abstraction plays an important role in:

```text
S → Single Responsibility Principle
O → Open/Closed Principle
L → Liskov Substitution Principle
I → Interface Segregation Principle
D → Dependency Inversion Principle
```

Especially:

```text
DIP
ISP
OCP
LSP
```

---

# 94. Good Abstraction Characteristics

A good abstraction should:

1. Have a clear purpose
2. Expose only necessary behavior
3. Hide implementation details
4. Have stable semantics
5. Be easy to substitute
6. Avoid leaking implementation details
7. Avoid unnecessary methods
8. Represent a meaningful domain concept
9. Minimize coupling
10. Make testing easier

---

# 95. Signs of a Bad Abstraction

Watch for:

```text
Too many methods
Methods that don't apply to all implementations
Implementation-specific methods
Leaking database details
Frequent breaking changes
Deep inheritance hierarchy
Large interfaces
Unused methods
Many conditional checks
```

Example:

```java
interface Payment {

    void pay();

    void refund();

    void generateInvoice();

    void connectToStripe();

    void executeSQL();

    void retryHttpRequest();
}
```

This is probably multiple responsibilities mixed together.

---

# 96. Abstraction and Domain Modeling

A useful abstraction should represent domain concepts.

Bad:

```java
interface DataManager {

    void doSomething();
}
```

Good:

```java
interface PaymentGateway {

    PaymentResponse charge(
        PaymentRequest request
    );
}
```

The second abstraction communicates intent.

---

# 97. Interface Segregation

Instead of:

```java
interface Worker {

    void work();

    void eat();

    void sleep();
}
```

Use smaller abstractions:

```java
interface Workable {

    void work();
}
```

```java
interface Eatable {

    void eat();
}
```

```java
interface Sleepable {

    void sleep();
}
```

Classes implement only what they need.

---

# 98. Abstraction and Access Modifiers

Abstraction is commonly combined with access control.

Example:

```java
public class BankAccount {

    private double balance;

    public void withdraw(double amount) {
        validate(amount);
        balance -= amount;
    }

    private void validate(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException();
        }
    }
}
```

Public abstraction:

```java
withdraw()
```

Hidden implementation:

```java
validate()
balance
```

---

# 99. Abstraction and API Stability

Suppose an API exposes:

```java
public List<User> getUsers()
```

Internally:

```java
ArrayList<User>
```

can later become:

```java
LinkedList<User>
```

without necessarily changing the public API.

This is one reason abstraction is useful at API boundaries.

---

# 100. Abstraction and Binary Compatibility

Changing a public abstraction can be expensive.

For example, adding a new abstract method to an interface can break existing implementing classes.

Default methods can sometimes help evolve interfaces without forcing every implementation to immediately provide a new method.

But default methods should not be used merely to hide a poor API evolution strategy.

---

# 101. Abstract Class vs Interface: Interview Decision

### Choose abstract class when:

```text
There is shared state
There is shared implementation
There is constructor logic
There is a strong base-type relationship
You want protected helper methods
You control the inheritance hierarchy
```

### Choose interface when:

```text
You need a contract
You need multiple inheritance of type
You model a capability
Implementations are otherwise unrelated
You want loose coupling
You expect multiple implementations
```

---

# 102. Real-World Example: Storage

Abstraction:

```java
interface Storage {

    void save(String key, String value);

    String get(String key);
}
```

Implementations:

```java
class RedisStorage implements Storage {

    @Override
    public void save(String key, String value) {
    }

    @Override
    public String get(String key) {
        return null;
    }
}
```

```java
class DatabaseStorage implements Storage {

    @Override
    public void save(String key, String value) {
    }

    @Override
    public String get(String key) {
        return null;
    }
}
```

Service:

```java
class UserService {

    private final Storage storage;

    UserService(Storage storage) {
        this.storage = storage;
    }
}
```

Now storage implementation can change independently.

---

# 103. Real-World Example: Message Queue

```java
interface MessagePublisher {

    void publish(String topic, String message);
}
```

Implementations:

```java
class KafkaPublisher implements MessagePublisher {

    @Override
    public void publish(
            String topic,
            String message) {

        // Kafka implementation
    }
}
```

```java
class SqsPublisher implements MessagePublisher {

    @Override
    public void publish(
            String topic,
            String message) {

        // SQS implementation
    }
}
```

Application:

```java
class OrderService {

    private final MessagePublisher publisher;

    OrderService(MessagePublisher publisher) {
        this.publisher = publisher;
    }

    void createOrder() {

        // business logic

        publisher.publish(
            "orders",
            "ORDER_CREATED"
        );
    }
}
```

This is abstraction at a real backend boundary.

---

# 104. Real-World Example: Database

```java
interface UserRepository {

    User findById(Long id);

    void save(User user);
}
```

Implementation:

```java
class MySqlUserRepository
        implements UserRepository {

    @Override
    public User findById(Long id) {
        return null;
    }

    @Override
    public void save(User user) {
    }
}
```

Service:

```java
class UserService {

    private final UserRepository repository;

    UserService(UserRepository repository) {
        this.repository = repository;
    }
}
```

This is preferable to exposing JDBC/SQL details throughout the service layer.

---

# 105. Abstraction and Hexagonal Architecture

In Hexagonal Architecture:

```text
              Domain
                |
       -------------------
       |                 |
   Port Interface    Port Interface
       |                 |
       ↓                 ↓
   Database           Payment
   Adapter            Adapter
```

For example:

```java
interface PaymentPort {

    PaymentResult pay(PaymentRequest request);
}
```

External implementations become adapters.

The domain depends on the abstraction.

This is abstraction used architecturally rather than just at the class level.

---

# 106. Abstraction and Clean Architecture

A typical dependency direction:

```text
        UI
         |
         ↓
   Application Layer
         |
         ↓
      Domain
         |
         ↓
   Abstractions
         ↑
         |
 Infrastructure
```

Infrastructure implements abstractions defined closer to the business/domain layer.

This helps protect business logic from infrastructure details.

---

# 107. Abstraction and Ports & Adapters

Port:

```java
interface PaymentPort {

    PaymentResponse pay(
        PaymentRequest request
    );
}
```

Adapter:

```java
class StripePaymentAdapter
        implements PaymentPort {
}
```

The port is the abstraction.

The adapter is the implementation.

---

# 108. Abstraction and Event-Driven Systems

Example:

```java
interface EventPublisher {

    void publish(DomainEvent event);
}
```

Implementations:

```text
KafkaEventPublisher
SqsEventPublisher
InMemoryEventPublisher
MockEventPublisher
```

Business logic:

```java
class OrderService {

    private final EventPublisher publisher;

    OrderService(EventPublisher publisher) {
        this.publisher = publisher;
    }
}
```

The business layer doesn't need to know whether the event is published using Kafka or SQS.

---

# 109. Abstraction and Concurrency

You can abstract concurrency mechanisms.

```java
interface TaskExecutor {

    void execute(Runnable task);
}
```

Implementation:

```java
class ThreadPoolExecutorAdapter
        implements TaskExecutor {

    private final ExecutorService executor;

    ThreadPoolExecutorAdapter(
            ExecutorService executor) {

        this.executor = executor;
    }

    @Override
    public void execute(Runnable task) {
        executor.submit(task);
    }
}
```

Business logic depends on:

```java
TaskExecutor
```

rather than directly depending on the thread-pool implementation.

---

# 110. Abstraction and Caching

```java
interface Cache<K, V> {

    V get(K key);

    void put(K key, V value);

    void remove(K key);
}
```

Implementations:

```text
RedisCache
CaffeineCache
GuavaCache
InMemoryCache
MockCache
```

Business logic remains independent of the cache technology.

---

# 111. Abstraction and Security

An abstraction can hide authentication mechanisms.

```java
interface IdentityProvider {

    User authenticate(String token);
}
```

Implementations:

```text
OAuthIdentityProvider
JwtIdentityProvider
InternalIdentityProvider
MockIdentityProvider
```

The application doesn't need to know the authentication implementation.

---

# 112. Abstraction and Logging

Instead of coupling business logic to a custom logging system:

```java
interface AuditLogger {

    void log(AuditEvent event);
}
```

Implementations:

```text
KafkaAuditLogger
DatabaseAuditLogger
CloudAuditLogger
MockAuditLogger
```

This is useful when the destination may evolve.

---

# 113. Abstraction and Error Handling

Be careful when abstracting errors.

Bad:

```java
interface PaymentGateway {

    void pay();
}
```

with every implementation throwing completely different exceptions.

Better:

```java
interface PaymentGateway {

    PaymentResponse pay(
        PaymentRequest request
    )
        throws PaymentException;
}
```

The abstraction defines meaningful domain-level failure semantics.

---

# 114. Abstraction Should Hide Mechanism, Not Meaning

This is an important design principle.

Hide:

```text
HTTP
TCP
SQL
Kafka
Redis
JSON
Serialization
Connection pooling
```

Don't hide:

```text
Payment failed
Payment pending
Payment duplicated
Payment requires authentication
Payment timed out
```

The caller needs meaningful business semantics.

---

# 115. Abstraction Boundary

A useful mental model:

```text
              Abstraction Boundary
                     |
                     ↓
        --------------------------
        |                        |
     Consumer              Implementation
        |                        |
     What?                     How?
        |                        |
        --------------------------
```

The consumer should depend on the "what."

The implementation owns the "how."

---

# 116. Abstraction Leakage Example

Bad:

```java
interface PaymentGateway {

    HttpResponse execute(
        HttpRequest request
    );
}
```

Now consumers know:

```text
HTTP
HttpRequest
HttpResponse
```

Better:

```java
interface PaymentGateway {

    PaymentResponse pay(
        PaymentRequest request
    );
}
```

The HTTP mechanism is hidden.

---

# 117. Abstraction and Contracts

An abstraction defines a contract.

For:

```java
interface PaymentGateway {

    PaymentResponse pay(
        PaymentRequest request
    );
}
```

The contract should clarify:

```text
Input
Output
Failure semantics
Idempotency
Timeout behavior
Thread safety
Consistency guarantees
```

A method signature alone is often not the complete abstraction.

---

# 118. Behavioral Contract

A strong abstraction defines not only syntax but behavior.

Example:

```java
interface Cache<K, V> {

    V get(K key);

    void put(K key, V value);
}
```

Questions:

```text
Does get return null?
Does get throw exception?
Is it thread-safe?
Does put overwrite?
Is TTL supported?
Is null allowed?
```

These are part of the abstraction's contract.

---

# 119. Abstraction and Thread Safety

If:

```java
interface Cache<K, V> {
    V get(K key);
    void put(K key, V value);
}
```

one implementation is thread-safe and another isn't, clients may behave incorrectly.

Therefore concurrency guarantees should be documented if they matter.

---

# 120. Abstraction and Immutability

An abstraction can expose immutable views.

Instead of:

```java
public ArrayList<User> getUsers()
```

consider:

```java
public List<User> getUsers()
```

and return an immutable list where appropriate:

```java
return List.copyOf(users);
```

The abstraction prevents callers from modifying internal state.

---

# 121. Abstraction and Encapsulation Together

Strong API design often looks like:

```java
public class Order {

    private final List<OrderItem> items;

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }
}
```

Here:

```text
Abstraction:
    getItems()

Encapsulation:
    items is private

Immutability:
    List.copyOf()
```

These concepts work together.

---

# 122. Abstract Class Example: Payment System

```java
abstract class PaymentProcessor {

    public final PaymentResult process(
            PaymentRequest request) {

        validate(request);

        PaymentResult result =
                execute(request);

        audit(result);

        return result;
    }

    protected void validate(
            PaymentRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                "Request cannot be null"
            );
        }
    }

    protected abstract PaymentResult execute(
            PaymentRequest request
    );

    protected void audit(
            PaymentResult result) {

        System.out.println(
            "Payment audited"
        );
    }
}
```

Implementation:

```java
class CardPaymentProcessor
        extends PaymentProcessor {

    @Override
    protected PaymentResult execute(
            PaymentRequest request) {

        System.out.println(
            "Executing card payment"
        );

        return new PaymentResult();
    }
}
```

This demonstrates:

```text
Abstraction
Template Method
Inheritance
Polymorphism
Encapsulation
Extension points
```

---

# 123. Interface Example: Payment System

```java
interface PaymentGateway {

    PaymentResponse charge(
        PaymentRequest request
    );
}
```

Implementations:

```java
class CardGateway implements PaymentGateway {

    @Override
    public PaymentResponse charge(
            PaymentRequest request) {

        return new PaymentResponse();
    }
}
```

```java
class UpiGateway implements PaymentGateway {

    @Override
    public PaymentResponse charge(
            PaymentRequest request) {

        return new PaymentResponse();
    }
}
```

Client:

```java
class PaymentService {

    private final PaymentGateway gateway;

    PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    PaymentResponse pay(
            PaymentRequest request) {

        return gateway.charge(request);
    }
}
```

This is a clean abstraction boundary.

---

# 124. Common Interview Trap: Abstract Class Object

Question:

> Can we create an object of an abstract class?

Answer:

```text
No, not directly.
```

But:

```java
Animal animal = new Dog();
```

is perfectly valid.

The object is a:

```text
Dog
```

not an:

```text
Animal
```

object.

---

# 125. Common Interview Trap: Abstract Constructor

Question:

> Can a constructor be abstract?

No.

Invalid:

```java
abstract Animal();
```

Constructors are not inherited or overridden, so `abstract` has no meaning for constructors.

---

# 126. Common Interview Trap: Abstract Static Method

Invalid:

```java
abstract static void test();
```

Because:

```text
static → class-level
abstract → requires subclass implementation
```

Static methods are not dynamically overridden.

---

# 127. Common Interview Trap: Abstract Final Method

Invalid:

```java
abstract final void test();
```

Because:

```text
abstract → must override
final → cannot override
```

---

# 128. Common Interview Trap: Abstract Private Method

Invalid:

```java
abstract private void test();
```

Because private methods aren't inherited.

---

# 129. Common Interview Trap: Abstract Final Class

Invalid:

```java
abstract final class Test {
}
```

Because:

```text
abstract → should be extended
final → cannot be extended
```

---

# 130. Common Interview Trap: Abstract Class Without Abstract Methods

Valid:

```java
abstract class Test {

    void hello() {
    }
}
```

There is no requirement for an abstract class to contain an abstract method.

---

# 131. Common Interview Trap: Interface Constructor

Invalid:

```java
interface Payment {

    Payment() {
    }
}
```

Interfaces don't have constructors.

---

# 132. Common Interview Trap: Interface Instance Variables

Invalid conceptually:

```java
interface Test {

    int value;
}
```

Actually this is valid syntax, but:

```java
value
```

is implicitly:

```java
public static final
```

So it is a constant, not an instance variable.

---

# 133. Common Interview Trap: Interface Method Visibility

Traditional interface abstract methods are implicitly:

```java
public abstract
```

Therefore:

```java
interface Payment {

    void pay();
}
```

means:

```java
public abstract void pay();
```

Implementation must not reduce visibility:

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
    }
}
```

This is invalid:

```java
void pay()
```

because it would reduce visibility from `public` to package-private.

---

# 134. Common Interview Trap: Default Method Visibility

Interface default methods are public by default.

```java
interface A {

    default void test() {
    }
}
```

Implementation cannot reduce visibility.

---

# 135. Abstract Class vs Interface: Deep Comparison

```text
Abstract Class
-----------------------------
Represents a base abstraction
Can contain state
Can contain constructors
Can share implementation
Supports single class inheritance
Useful for Template Method
Strong IS-A relationship


Interface
-----------------------------
Represents a contract/capability
No instance state
No constructors
Supports multiple inheritance of type
Excellent for loose coupling
Useful for Strategy/Adapter/Ports
```

---

# 136. The "IS-A" Relationship

Inheritance often represents:

```text
Dog IS-A Animal
```

```java
class Dog extends Animal {
}
```

But interface implementation represents capability:

```text
Bird CAN-FLY
```

```java
class Bird implements Flyable {
}
```

This distinction helps choose between abstract classes and interfaces.

---

# 137. Abstraction Does Not Mean "Only Abstract Methods"

A common beginner misconception:

```text
Abstraction = abstract methods
```

Incorrect.

Abstraction is a **design principle**.

Java provides mechanisms:

```text
abstract classes
interfaces
access control
encapsulation
APIs
composition
```

The `abstract` keyword is only one mechanism.

---

# 138. Abstraction Is Not the Same as Polymorphism

Abstraction:

```text
Hide implementation
Expose contract
```

Polymorphism:

```text
Same interface
Different implementations
```

Example:

```java
Payment payment = new CardPayment();

payment.pay();
```

Abstraction gives us:

```java
Payment
```

Polymorphism gives us:

```text
CardPayment.pay()
```

at runtime.

---

# 139. Abstraction Is Not the Same as Encapsulation

Encapsulation:

```text
Bundle state + behavior
+
control access
```

Abstraction:

```text
Expose essential behavior
+
hide complexity
```

They often work together but solve different problems.

---

# 140. Abstraction and Inheritance

Inheritance is one way to implement abstraction.

But abstraction doesn't require inheritance.

Example:

```java
interface Payment {
    void pay();
}
```

Classes implement the abstraction without sharing implementation.

Therefore:

```text
Abstraction ≠ Inheritance
```

---

# 141. Abstraction and Composition

You can achieve abstraction through composition.

```java
class PaymentService {

    private final PaymentGateway gateway;
}
```

No inheritance is required.

The service depends on an abstraction.

This is often preferable in modern Java applications.

---

# 142. Best Practices

### 1. Depend on abstractions

Prefer:

```java
List<User>
```

over:

```java
ArrayList<User>
```

when possible.

---

### 2. Keep interfaces small

Avoid:

```java
GodInterface
```

Prefer focused contracts.

---

### 3. Don't leak implementation details

Avoid:

```java
PaymentGateway → HttpResponse
```

Prefer:

```java
PaymentGateway → PaymentResponse
```

---

### 4. Don't over-abstract

Don't create an interface for every class automatically.

---

### 5. Use domain language

Prefer:

```java
PaymentGateway
```

over:

```java
ServiceProcessorInterface
```

---

### 6. Document behavioral contracts

Specify:

```text
Thread safety
Null behavior
Exceptions
Idempotency
Timeouts
Consistency
```

when relevant.

---

### 7. Keep abstractions stable

Implementations should be able to evolve without forcing consumers to change.

---

### 8. Prefer composition for behavior variation

Don't build huge inheritance trees simply to reuse behavior.

---

# 143. Abstraction Checklist

When designing an abstraction, ask:

```text
1. What problem does this abstraction solve?

2. What behavior does the consumer actually need?

3. What implementation details should remain hidden?

4. Is the abstraction stable?

5. Can multiple implementations reasonably exist?

6. Is the interface too large?

7. Does every implementation make sense?

8. Am I leaking infrastructure details?

9. Can this be tested independently?

10. Does the abstraction represent a real domain concept?

11. Am I introducing unnecessary indirection?

12. Would composition be better than inheritance?
```

---

# 144. Interview Questions — Basic

### Q1. What is abstraction?

Abstraction is the process of exposing essential behavior while hiding implementation details.

---

### Q2. How is abstraction achieved in Java?

Primarily through:

```text
Abstract classes
Interfaces
```

---

### Q3. Can we instantiate an abstract class?

No, not directly.

---

### Q4. Can an abstract class have a constructor?

Yes.

---

### Q5. Can an abstract class have concrete methods?

Yes.

---

### Q6. Can an abstract class have fields?

Yes.

---

### Q7. Can an abstract class have static methods?

Yes.

---

### Q8. Can an abstract class have final methods?

Yes.

---

### Q9. Can an abstract class have private methods?

Yes.

---

### Q10. Can an abstract class have no abstract methods?

Yes.

---

# 145. Interview Questions — Intermediate

### Q11. Why can't abstract methods be private?

Because private methods aren't inherited, so subclasses couldn't implement them.

---

### Q12. Why can't abstract methods be final?

Because abstract methods must be implemented/overridden, while final methods cannot be overridden.

---

### Q13. Why can't abstract methods be static?

Because static methods belong to the class and aren't dynamically overridden.

---

### Q14. Can an abstract class implement an interface?

Yes.

---

### Q15. Can an abstract class implement an interface without implementing its methods?

Yes.

---

### Q16. Can an interface extend multiple interfaces?

Yes.

---

### Q17. Can a class implement multiple interfaces?

Yes.

---

### Q18. Can an interface have methods with implementations?

Yes.

Since Java 8:

```text
default
static
```

methods can have implementations.

Since Java 9:

```text
private
```

methods can have implementations.

---

### Q19. Can an interface have constructors?

No.

---

### Q20. Can interfaces have fields?

Yes, but they are implicitly:

```java
public static final
```

---

# 146. Interview Questions — Advanced

### Q21. Why were default methods introduced?

Primarily to evolve interfaces while preserving compatibility with existing implementations.

---

### Q22. What happens if two interfaces provide the same default method?

The implementing class must resolve the conflict.

```java
@Override
public void test() {
    A.super.test();
}
```

---

### Q23. Which wins: superclass method or interface default method?

The class/superclass method generally takes precedence over an interface default method.

---

### Q24. What is a leaky abstraction?

An abstraction that exposes details of its underlying implementation to its consumers.

---

### Q25. What is abstraction leakage?

When consumers need to understand implementation-specific details to use the abstraction correctly.

---

### Q26. Why is abstraction important in distributed systems?

It isolates business logic from infrastructure and external dependencies.

Examples:

```text
Database
Kafka
Redis
Payment Gateway
Cloud Provider
External APIs
```

---

### Q27. How does abstraction support Dependency Inversion?

High-level modules depend on abstractions rather than concrete low-level implementations.

---

### Q28. How does abstraction improve testing?

Dependencies can be replaced with fake/mock implementations.

---

### Q29. Can abstraction exist without inheritance?

Yes.

Interfaces + composition + dependency injection are common examples.

---

### Q30. Is abstraction always good?

No.

Over-abstraction can create:

```text
unnecessary interfaces
indirection
complexity
maintenance cost
```

Good abstraction solves a real problem.

---

# 147. Interview Questions — Expert Level

### Q31. What makes a good abstraction?

A good abstraction:

```text
Hides unnecessary details
Exposes meaningful behavior
Has stable semantics
Minimizes coupling
Supports substitution
Doesn't leak implementation details
Is small and cohesive
```

---

### Q32. What is the difference between syntactic and behavioral abstraction?

Syntactic abstraction defines method signatures:

```java
void pay();
```

Behavioral abstraction defines what `pay()` actually guarantees:

```text
Idempotency
Failure semantics
Timeout behavior
Consistency
Thread safety
```

A mature abstraction requires both.

---

### Q33. Why is abstraction important for API design?

It allows internal implementation to evolve without forcing clients to change.

---

### Q34. Why can abstraction become harmful?

Because unnecessary abstraction increases:

```text
indirection
cognitive load
number of classes
maintenance cost
```

---

### Q35. What is abstraction leakage in database APIs?

Example:

```java
interface UserRepository {

    ResultSet execute(String sql);
}
```

The abstraction exposes JDBC details.

Better:

```java
interface UserRepository {

    User findById(Long id);
}
```

---

### Q36. How does abstraction help microservices?

It separates:

```text
business logic
```

from:

```text
infrastructure
external systems
transport protocols
databases
message brokers
```

---

### Q37. How do abstraction and dependency injection work together?

Dependency Injection supplies a concrete implementation through an abstraction.

```java
PaymentService(
    PaymentGateway gateway
)
```

---

### Q38. How do abstraction and SOLID relate?

Abstraction is central to:

```text
OCP
LSP
ISP
DIP
```

and supports good SRP-based design.

---

### Q39. Why is "program to an interface" useful?

Because clients depend on behavior rather than implementation, reducing coupling.

---

### Q40. Should every class have an interface?

No.

An interface should exist when it provides meaningful abstraction, substitution, decoupling, or a stable boundary.

---

# 148. Important One-Liners

```text
Abstraction = What
Implementation = How
```

```text
Encapsulation = Protect internal state
```

```text
Inheritance = Reuse/IS-A relationship
```

```text
Polymorphism = One interface, multiple implementations
```

```text
Interface = Contract / Capability
```

```text
Abstract Class = Partial implementation + shared state
```

```text
Good abstraction hides complexity, not meaning.
```

```text
Depend on abstractions, not concrete implementations.
```

```text
More abstraction ≠ better design.
```

```text
The best abstraction is the one that hides the right details.
```

---

# 149. Mental Model

Remember this hierarchy:

```text
                    Abstraction
                         |
          +--------------+--------------+
          |                             |
    Abstract Class                  Interface
          |                             |
   Shared state                  Contract
   Constructors                 Capability
   Shared behavior              Multiple types
   Partial implementation       Loose coupling
          |                             |
          +--------------+--------------+
                         |
                         ↓
                  Polymorphism
                         |
                         ↓
                Multiple Implementations
                         |
                         ↓
                Loose Coupling
                         |
                         ↓
              Flexible Architecture
```

---

# 150. Final Summary

Abstraction is not simply about using the `abstract` keyword.

It is a **design principle** for controlling complexity.

At the class level:

```java
abstract class PaymentProcessor {
}
```

At the contract level:

```java
interface PaymentGateway {
}
```

At the application level:

```java
PaymentService
        ↓
PaymentGateway
        ↑
        |
StripeGateway
```

At the architecture level:

```text
Business Logic
      |
      ↓
   Abstraction
      ↑
      |
Infrastructure
```

The central idea is:

```text
                WHAT
                 |
                 ↓
          +-------------+
          | Abstraction |
          +-------------+
                 ↑
                 |
                HOW
                 |
                 ↓
        Implementation
```

A strong Java engineer should understand abstraction at **four levels**:

```text
Level 1 — Language
    abstract class
    interface

Level 2 — OOP
    inheritance
    polymorphism
    encapsulation

Level 3 — Design
    SOLID
    Dependency Injection
    Strategy
    Factory
    Adapter
    Template Method

Level 4 — Architecture
    Ports & Adapters
    Clean Architecture
    Microservices boundaries
    Infrastructure isolation
```

The most important principle to remember:

> **Expose what clients need to know; hide what they don't need to know.**

And the most important engineering principle:

> **Don't maximize abstraction. Maximize useful separation of concerns.**

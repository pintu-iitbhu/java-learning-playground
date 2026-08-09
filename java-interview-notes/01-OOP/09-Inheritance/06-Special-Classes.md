# Part 9 - Special Classes

Inheritance behaves differently depending on the kind of type involved.

Java provides several special type mechanisms:

- Abstract classes
- Interfaces
- Records
- Enums
- Final classes
- Sealed classes

Understanding these is important because Java's inheritance model is deliberately restrictive in several places.

---

# 62. Inheritance with Abstract Classes

## 62.1 What is an Abstract Class?

An abstract class is a class declared using the `abstract` keyword.

It can contain:

- Abstract methods
- Concrete methods
- Instance variables
- Static variables
- Constructors
- Static methods
- Final methods
- Initialization blocks
- Nested classes

Example:

```java
abstract class Animal {

    private String name;

    Animal(String name) {
        this.name = name;
    }

    abstract void sound();

    void eat() {
        System.out.println(name + " is eating");
    }
}
```

A subclass can extend it:

```java
class Dog extends Animal {

    Dog(String name) {
        super(name);
    }

    @Override
    void sound() {
        System.out.println("Bark");
    }
}
```

Usage:

```java
Animal animal = new Dog("Rocky");

animal.sound();
animal.eat();
```

Output:

```text
Bark
Rocky is eating
```

---

## 62.2 Abstract Class Cannot Be Instantiated

This is illegal:

```java
abstract class Animal {

}

Animal animal = new Animal();
```

Compilation error.

An abstract class is intended to be a base type.

---

## 62.3 Why Abstract Classes Exist

Abstract classes are useful when multiple subclasses share:

- State
- Common implementation
- Common initialization
- Common behavior

while requiring subclasses to provide specific behavior.

Example:

```text
              Animal
             /      \
            /        \
          Dog        Cat
```

Common:

```text
eat()
sleep()
name
age
```

Specific:

```text
Dog  -> bark()
Cat  -> meow()
```

---

# 62.4 Abstract Method

An abstract method has no implementation.

```java
abstract class Animal {

    abstract void sound();
}
```

A concrete subclass must implement it:

```java
class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Bark");
    }
}
```

---

## 62.5 Abstract Method Rules

An abstract method:

- Cannot have a method body.
- Must be implemented by a concrete subclass.
- Cannot be `private`.
- Cannot be `final`.
- Cannot be `static`.

Invalid:

```java
abstract final void test();
```

Invalid:

```java
private abstract void test();
```

Invalid:

```java
static abstract void test();
```

Reason:

An abstract method requires overriding/implementation, while `final`, `private`, and `static` prevent normal overriding.

---

# 62.6 Abstract Class Can Have Constructors

This is an important interview question.

```java
abstract class Animal {

    Animal() {
        System.out.println("Animal constructor");
    }
}
```

Although you cannot create:

```java
new Animal();
```

the constructor is still executed when a subclass object is created.

```java
class Dog extends Animal {

    Dog() {
        System.out.println("Dog constructor");
    }
}
```

```java
new Dog();
```

Output:

```text
Animal constructor
Dog constructor
```

---

## 62.7 Abstract Class Constructor Flow

```text
new Dog()

     ↓

Dog constructor

     ↓

super()

     ↓

Animal constructor

     ↓

Object constructor

     ↓

Dog initialization completes
```

---

# 62.8 Abstract Class Can Contain State

```java
abstract class Employee {

    protected String name;

    protected double salary;

    Employee(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }

    abstract void work();
}
```

Subclass:

```java
class Developer extends Employee {

    Developer(String name, double salary) {
        super(name, salary);
    }

    @Override
    void work() {
        System.out.println("Writing code");
    }
}
```

This is one of the major differences between abstract classes and interfaces.

---

# 62.9 Abstract Class Can Contain Concrete Methods

```java
abstract class Animal {

    abstract void sound();

    void sleep() {
        System.out.println("Sleeping");
    }
}
```

The child only needs to implement the abstract behavior.

---

# 62.10 Abstract Class Can Implement Interfaces

```java
interface Flyable {

    void fly();
}
```

```java
abstract class Bird implements Flyable {

    void eat() {
        System.out.println("Eating");
    }
}
```

The abstract class does not necessarily need to implement `fly()`.

A concrete subclass can do it:

```java
class Eagle extends Bird {

    @Override
    public void fly() {
        System.out.println("Flying");
    }
}
```

---

# 62.11 Abstract Class Can Extend Another Abstract Class

```java
abstract class Animal {

    abstract void sound();
}
```

```java
abstract class Mammal extends Animal {

    void breathe() {
        System.out.println("Breathing");
    }
}
```

```java
class Dog extends Mammal {

    @Override
    void sound() {
        System.out.println("Bark");
    }
}
```

Hierarchy:

```text
Object
   |
Animal
   |
Mammal
   |
Dog
```

---

# 62. Inheritance with Interfaces

## 63.1 What is an Interface?

An interface defines a contract that classes can implement.

```java
interface Flyable {

    void fly();
}
```

Implementation:

```java
class Bird implements Flyable {

    @Override
    public void fly() {
        System.out.println("Flying");
    }
}
```

---

# 63.2 `implements` vs `extends`

Class inheritance:

```java
class Dog extends Animal {

}
```

Class implementing interface:

```java
class Dog implements Animal {

}
```

Interface inheritance:

```java
interface Dog extends Animal {

}
```

Important:

```text
Class       extends       Class
Class       implements    Interface
Interface   extends       Interface
```

---

# 63.3 Multiple Interface Inheritance

Java does not allow:

```java
class C extends A, B {
}
```

But it allows:

```java
class C implements A, B {
}
```

Example:

```java
interface Flyable {

    void fly();
}

interface Swimmable {

    void swim();
}

class Duck implements Flyable, Swimmable {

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

# 63.4 Interface Extending Interface

An interface can extend another interface.

```java
interface Animal {

    void eat();
}
```

```java
interface Pet extends Animal {

    void play();
}
```

```java
class Dog implements Pet {

    @Override
    public void eat() {
        System.out.println("Eating");
    }

    @Override
    public void play() {
        System.out.println("Playing");
    }
}
```

Hierarchy:

```text
Animal
   |
Pet
   |
Dog
```

---

# 63.5 Interface Can Extend Multiple Interfaces

This is valid:

```java
interface A {

}

interface B {

}

interface C extends A, B {

}
```

Unlike classes, interfaces can have multiple direct superinterfaces.

---

# 63.6 Default Methods

Since Java 8, interfaces can contain default methods.

```java
interface Animal {

    default void eat() {
        System.out.println("Eating");
    }
}
```

Class can inherit it:

```java
class Dog implements Animal {

}
```

```java
new Dog().eat();
```

Output:

```text
Eating
```

---

# 63.7 Default Method Conflict

Suppose:

```java
interface A {

    default void print() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void print() {
        System.out.println("B");
    }
}
```

Now:

```java
class C implements A, B {

}
```

Compilation error.

There are two conflicting default implementations.

---

# 63.8 Resolving Default Method Conflict

The class must explicitly override the method.

```java
class C implements A, B {

    @Override
    public void print() {
        A.super.print();
    }
}
```

Or:

```java
class C implements A, B {

    @Override
    public void print() {
        B.super.print();
    }
}
```

---

# 63.9 Interface Static Methods

Interfaces can contain static methods.

```java
interface MathUtil {

    static int square(int x) {
        return x * x;
    }
}
```

Call:

```java
int result = MathUtil.square(10);
```

Static interface methods are not inherited by implementing classes in the same way instance/default methods are.

This is why:

```java
MathUtil.square(10);
```

is valid, while:

```java
Dog.square(10);
```

is not valid merely because `Dog implements MathUtil`.

---

# 63.10 Private Interface Methods

Since Java 9, interfaces can contain private methods.

```java
interface Logger {

    default void info() {
        log("INFO");
    }

    default void error() {
        log("ERROR");
    }

    private void log(String message) {
        System.out.println(message);
    }
}
```

Private interface methods exist to share implementation between default methods.

They are not inherited by implementing classes.

---

# 63.11 Interface Fields

Every interface field is implicitly:

```text
public static final
```

Example:

```java
interface Constants {

    int MAX = 100;
}
```

Equivalent to:

```java
public static final int MAX = 100;
```

---

# 63.12 Interface and Polymorphism

```java
interface Animal {

    void sound();
}
```

```java
class Dog implements Animal {

    @Override
    public void sound() {
        System.out.println("Bark");
    }
}
```

```java
Animal animal = new Dog();

animal.sound();
```

Runtime dispatch selects:

```text
Dog.sound()
```

This is interface-based runtime polymorphism.

---

# 63.13 Abstract Class vs Interface

| Feature | Abstract Class | Interface |
|---|---|---|
| Multiple inheritance | No | Yes |
| Instance fields | Yes | No ordinary instance fields |
| Constructors | Yes | No |
| Concrete methods | Yes | Yes |
| Abstract methods | Yes | Yes |
| Static methods | Yes | Yes |
| Private methods | Yes | Yes |
| Instance state | Yes | No |
| `extends` | Class extends class | Interface extends interface |
| Class relationship | Strong IS-A | Contract/capability |

---

# 64. Inheritance with Records

## 64.1 What is a Record?

A record is a special kind of class introduced in Java 16.

Example:

```java
record Employee(
        String name,
        int age
) {
}
```

Records are designed primarily for transparent data carriers.

---

# 64.2 Records Are Classes

A record is still a class.

Therefore:

```java
Employee.class
```

is a valid class object.

However, records have special inheritance restrictions.

---

# 64.3 Records Cannot Extend Another Class

This is illegal:

```java
class Person {
}
```

```java
record Employee(String name) extends Person {
}
```

Compilation error.

A record cannot explicitly extend another class.

---

# 64.4 Why Can't Records Extend Classes?

Every record already has a fixed superclass:

```java
java.lang.Record
```

Conceptually:

```text
Object
   |
Record
   |
Employee
```

The direct superclass of every record is `java.lang.Record`.

---

# 64.5 Records Are Final

A record cannot be extended.

Invalid:

```java
record Employee(String name) {
}
```

```java
class Developer extends Employee {
}
```

Compilation error.

Records are implicitly final.

---

# 64.6 Records Can Implement Interfaces

This is allowed:

```java
interface Identifiable {

    long id();
}
```

```java
record Employee(long id, String name)
        implements Identifiable {
}
```

The generated accessor:

```java
id()
```

satisfies the interface contract.

---

# 64.7 Record Inheritance Model

```text
Object
   |
java.lang.Record
   |
Employee
```

You can add interfaces:

```text
             Object
                |
             Record
                |
             Employee
             /     \
      Interface A  Interface B
```

A record can implement multiple interfaces:

```java
record Employee(
        long id,
        String name
) implements Identifiable, Comparable<Employee> {

    @Override
    public int compareTo(Employee other) {
        return Long.compare(id, other.id);
    }
}
```

---

# 64.8 Records and Inheritance - Interview Point

Remember:

```text
Record
 ├── Cannot extend another class
 ├── Cannot be extended
 ├── Can implement interfaces
 └── Implicitly extends java.lang.Record
```

---

# 65. Inheritance with Enums

## 65.1 Enum Is a Special Class

An enum declaration:

```java
enum Day {
    MONDAY,
    TUESDAY,
    WEDNESDAY
}
```

is a special class type.

Conceptually:

```text
Object
   |
Enum
   |
Day
```

---

# 65.2 Enums Cannot Extend Another Class

This is illegal:

```java
class Base {
}
```

```java
enum Day extends Base {
}
```

Compilation error.

Enums cannot explicitly extend another class.

---

# 65.3 Why?

Every enum implicitly extends:

```java
java.lang.Enum
```

And Java does not support multiple class inheritance.

---

# 65.4 Enums Can Implement Interfaces

This is allowed:

```java
interface Printable {

    void print();
}
```

```java
enum Day implements Printable {

    MONDAY,
    TUESDAY;

    @Override
    public void print() {
        System.out.println(this);
    }
}
```

---

# 65.5 Enum Constants Can Have Different Implementations

Advanced enum behavior:

```java
enum Operation {

    ADD {
        @Override
        int apply(int a, int b) {
            return a + b;
        }
    },

    MULTIPLY {
        @Override
        int apply(int a, int b) {
            return a * b;
        }
    };

    abstract int apply(int a, int b);
}
```

Usage:

```java
System.out.println(
        Operation.ADD.apply(10, 20)
);
```

Output:

```text
30
```

Each enum constant can provide its own implementation.

---

# 65.6 Enum Inheritance Model

```text
Object
   |
java.lang.Enum
   |
Operation
```

Enum:

```text
Cannot extend another class
Cannot be extended
Can implement interfaces
```

---

# 66. Final Classes

## 66.1 What is a Final Class?

A final class cannot be extended.

Example:

```java
final class Employee {

}
```

This is illegal:

```java
class Developer extends Employee {

}
```

Compilation error.

---

# 66.2 Why Use Final Classes?

Final classes can be used when the class should not participate in inheritance.

Reasons include:

- Preventing subclassing
- Preserving invariants
- Security
- API design
- Immutability
- Preventing behavior modification

---

# 66.3 Example

```java
final class SecurityToken {

    private final String value;

    SecurityToken(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }
}
```

No subclass can modify its behavior through inheritance.

---

# 66.4 `final` Class vs `final` Method

Final class:

```java
final class A {
}
```

No class can extend A.

Final method:

```java
class A {

    final void test() {
    }
}
```

A child can extend A but cannot override `test()`.

---

# 66.5 Final Class and Immutability

A final class is useful for immutable types because it prevents subclasses from introducing mutable state or overriding behavior.

Example:

```java
public final class Money {

    private final long amount;

    public Money(long amount) {
        this.amount = amount;
    }

    public long amount() {
        return amount;
    }
}
```

However:

> `final` alone does NOT make a class immutable.

You must also ensure:

- Fields are appropriately final.
- Mutable objects are defensively copied.
- Internal state is not exposed.
- Methods do not mutate state.

---

# 66.6 Common Java Final Classes

Examples include:

```text
String
Integer
Long
Double
Boolean
```

For example:

```java
public final class String
```

`String` is final, so you cannot create a subclass of `String`.

---

# 67. Sealed Classes (Java 17)

## 67.1 What Are Sealed Classes?

Sealed classes provide **controlled inheritance**.

They allow a superclass to explicitly define which classes are permitted to extend it.

Example:

```java
public sealed class Shape
        permits Circle, Rectangle, Square {
}
```

Only the permitted classes can directly extend `Shape`.

---

# 67.2 Why Sealed Classes Exist

Traditional inheritance:

```text
Shape
 |
 +-- Circle
 +-- Rectangle
 +-- Anything
 +-- AnythingElse
 +-- UnknownClass
```

A library author has little control over who extends a non-final class.

Sealed classes allow:

```text
Shape
 |
 +-- Circle
 +-- Rectangle
 +-- Square
```

The hierarchy becomes controlled and explicit.

---

# 67.3 Basic Syntax

```java
public sealed class Shape
        permits Circle, Rectangle {
}
```

Permitted subclasses:

```java
public final class Circle extends Shape {
}
```

```java
public final class Rectangle extends Shape {
}
```

---

# 67.4 Every Direct Subclass Must Declare Its Inheritance Policy

A permitted subclass must be one of:

```text
final
sealed
non-sealed
```

---

## Final Subclass

```java
public final class Circle extends Shape {
}
```

No further subclassing.

Hierarchy:

```text
Shape
  |
Circle
```

---

## Sealed Subclass

```java
public sealed class Polygon
        extends Shape
        permits Triangle, Square {
}
```

Further inheritance is controlled.

```text
Shape
  |
Polygon
 /     \
Triangle Square
```

---

## Non-Sealed Subclass

```java
public non-sealed class Rectangle
        extends Shape {
}
```

Now any accessible class can extend `Rectangle`.

Example:

```java
class SpecialRectangle extends Rectangle {
}
```

Hierarchy:

```text
Shape
  |
Rectangle
  |
SpecialRectangle
```

---

# 67.5 Complete Example

```java
sealed class Payment
        permits CardPayment,
                UpiPayment,
                CashPayment {
}
```

```java
final class CardPayment extends Payment {

}
```

```java
final class UpiPayment extends Payment {

}
```

```java
non-sealed class CashPayment extends Payment {

}
```

Now:

```java
class PhysicalCashPayment extends CashPayment {

}
```

is allowed.

But:

```java
class BitcoinPayment extends Payment {

}
```

is not allowed.

---

# 67.6 Sealed Class Rules

A sealed class:

- Uses the `sealed` keyword.
- Specifies permitted direct subclasses.
- Controls direct inheritance.
- Requires each direct subclass to declare `final`, `sealed`, or `non-sealed`.

---

# 67.7 `permits`

Example:

```java
sealed interface Payment
        permits CardPayment, UpiPayment {
}
```

`permits` defines the allowed direct implementations/subtypes.

---

# 67.8 Sealed Interfaces

Interfaces can also be sealed.

```java
sealed interface Payment
        permits CardPayment, UpiPayment {
}
```

Implementations:

```java
final class CardPayment implements Payment {
}
```

```java
final class UpiPayment implements Payment {
}
```

---

# 67.9 Sealed Interfaces and Multiple Inheritance

A class can implement multiple interfaces while still respecting their sealing rules.

```java
sealed interface A
        permits C {
}
```

```java
sealed interface B
        permits C {
}
```

```java
final class C implements A, B {
}
```

This is valid because C is explicitly permitted by both interfaces.

---

# 67.10 Sealed Classes and Pattern Matching

Sealed types work especially well with pattern matching.

Example:

```java
sealed interface Shape
        permits Circle, Rectangle {
}
```

```java
record Circle(double radius)
        implements Shape {
}
```

```java
record Rectangle(double width, double height)
        implements Shape {
}
```

A `switch` can reason about the complete known hierarchy.

Conceptually:

```text
Shape
 |
 +-- Circle
 |
 +-- Rectangle
```

This allows the compiler to perform stronger exhaustiveness analysis in supported `switch` pattern matching.

---

# 67.11 Sealed vs Final vs Abstract

| Feature | `final` | `sealed` | `abstract` |
|---|---|---|---|
| Can instantiate directly | Yes | Usually yes, if not abstract | No |
| Can extend | No | Only permitted types | Yes |
| Controls hierarchy | Completely | Explicitly | No |
| Can have subclasses | No | Yes | Yes |
| Main purpose | Prevent inheritance | Restrict inheritance | Provide base abstraction |

---

# 67.12 Open vs Sealed vs Closed Hierarchy

## Open Hierarchy

```java
class Shape {
}
```

Anyone can extend it.

```text
Shape
 ├── Circle
 ├── Square
 ├── CustomShape
 └── Anything
```

---

## Closed Hierarchy

```java
final class Shape {
}
```

Nobody can extend it.

---

## Controlled Hierarchy

```java
sealed class Shape
        permits Circle, Square {
}
```

Only specified types can extend it.

---

# 67.13 Why Sealed Classes Are Useful

Sealed classes are useful for:

### Domain Modeling

```text
Payment
 ├── CardPayment
 ├── UpiPayment
 └── CashPayment
```

### State Machines

```text
OrderState
 ├── Created
 ├── Paid
 ├── Shipped
 └── Delivered
```

### ASTs / Compiler Design

```text
Expression
 ├── Literal
 ├── BinaryExpression
 └── UnaryExpression
```

### API Design

A framework can define exactly which implementations are supported.

---

# 67.14 Sealed Classes and Records

Records are implicitly final.

Therefore a record can implement a sealed interface:

```java
sealed interface Shape
        permits Circle, Rectangle {
}
```

```java
record Circle(double radius)
        implements Shape {
}
```

```java
record Rectangle(
        double width,
        double height
) implements Shape {
}
```

This is a powerful combination:

```text
Sealed Interface
       |
       +-- final Record
       |
       +-- final Record
```

---

# 67.15 Sealed Class with Record Hierarchy

A sealed interface is often preferable when the implementations are immutable data carriers.

Example:

```java
sealed interface Result
        permits Success, Failure {
}
```

```java
record Success(String value)
        implements Result {
}
```

```java
record Failure(String message)
        implements Result {
}
```

This creates a controlled algebraic-style data model:

```text
Result
 |
 +-- Success
 |
 +-- Failure
```

---

# 67.16 Special Class Inheritance Summary

| Type | Can Extend Class? | Can Be Extended? | Can Implement Interface? |
|---|---:|---:|---:|
| Normal class | Yes | Yes | Yes |
| Abstract class | Yes | Yes | Yes |
| Final class | Yes | No | Yes |
| Record | No explicit class extension | No | Yes |
| Enum | No explicit class extension | No | Yes |
| Sealed class | Yes | Only permitted classes | Yes |

---

# 67.17 Important Interview Comparison

## Abstract Class

Use when:

```text
I want a common base with shared state/implementation.
```

Example:

```java
abstract class Employee {

    protected String name;

    abstract void work();

    void login() {
        System.out.println("Login");
    }
}
```

---

## Interface

Use when:

```text
I want to define a capability or contract.
```

Example:

```java
interface Payable {

    void pay();
}
```

A class can implement multiple interfaces.

---

## Final Class

Use when:

```text
Nobody should extend this class.
```

```java
final class SecurityManager {
}
```

---

## Sealed Class

Use when:

```text
Only these specific types should extend this class.
```

```java
sealed class Payment
        permits CardPayment, UpiPayment {
}
```

---

## Record

Use when:

```text
I primarily need a concise immutable data carrier.
```

```java
record User(
        long id,
        String name
) {
}
```

---

## Enum

Use when:

```text
I have a fixed set of predefined instances.
```

```java
enum Status {

    CREATED,
    PROCESSING,
    COMPLETED
}
```

---

# 67.18 Inheritance Decision Guide

Ask these questions:

```text
Do I need a fixed set of instances?
        |
       YES
        |
      Enum
```

If no:

```text
Do I primarily need a data carrier?
        |
       YES
        |
     Record
```

If no:

```text
Do I want a contract/capability?
        |
       YES
        |
    Interface
```

If no:

```text
Do I need shared state + implementation?
        |
       YES
        |
 Abstract Class
```

Then:

```text
Should anyone extend it?
        |
       NO
        |
     Final
```

Or:

```text
Should only specific classes extend it?
        |
       YES
        |
     Sealed
```

---

# Interview Questions

## Abstract Classes

1. Can an abstract class have a constructor?
2. Can an abstract class have static methods?
3. Can an abstract class have final methods?
4. Can an abstract class implement an interface?
5. Can an abstract class extend another abstract class?
6. Can an abstract class be final?
7. Can an abstract method be private?
8. Why can't an abstract class be instantiated?

---

## Interfaces

9. Difference between `extends` and `implements`?
10. Can an interface extend multiple interfaces?
11. Can a class implement multiple interfaces?
12. Can interfaces have constructors?
13. Can interfaces have instance variables?
14. What are default methods?
15. What happens when two interfaces have the same default method?
16. What is `InterfaceName.super.method()`?
17. Can interfaces have static methods?
18. Can interfaces have private methods?

---

## Records

19. Can a record extend another class?
20. Can a record implement an interface?
21. Can a record be extended?
22. What is the superclass of every record?
23. Why are records final?
24. Can records participate in sealed hierarchies?

---

## Enums

25. Can an enum extend another class?
26. Can an enum implement an interface?
27. What is the superclass of an enum?
28. Can an enum be extended?
29. Can enum constants have different implementations?

---

## Final Classes

30. What is a final class?
31. Why is `String` final?
32. Does final automatically make a class immutable?
33. Difference between final class and final method?

---

## Sealed Classes

34. What is a sealed class?
35. Why were sealed classes introduced?
36. What does `permits` mean?
37. What are `final`, `sealed`, and `non-sealed` subclasses?
38. Can interfaces be sealed?
39. Can records implement sealed interfaces?
40. How do sealed classes help pattern matching?
41. Difference between abstract, final, and sealed classes?

---

# Common Interview Traps

## Trap 1

> "Abstract classes cannot have constructors."

False.

They can.

```java
abstract class Animal {

    Animal() {
        System.out.println("Animal");
    }
}
```

---

## Trap 2

> "Records cannot implement interfaces."

False.

```java
record User(long id)
        implements Identifiable {
}
```

---

## Trap 3

> "Enums are not classes."

Technically, enum declarations define a special kind of class type.

They implicitly extend `java.lang.Enum`.

---

## Trap 4

> "Final means immutable."

False.

```java
final class User {

    List<String> names = new ArrayList<>();
}
```

The reference/class cannot be extended, but the list can still be mutated.

---

## Trap 5

> "Sealed means no inheritance."

False.

Sealed means:

```text
Only explicitly permitted inheritance.
```

---

## Trap 6

> "Interfaces cannot contain implementation."

False since Java 8.

Interfaces can contain:

```text
default methods
static methods
private methods
```

---

# Key Takeaways

- **Abstract classes** provide a shared base with state and implementation while allowing abstract behavior.
- Abstract classes can have constructors even though they cannot be instantiated directly.
- **Interfaces** define contracts and support multiple inheritance of type.
- Interfaces can extend multiple interfaces.
- Classes can implement multiple interfaces.
- **Records** cannot extend arbitrary classes and are implicitly final, but they can implement interfaces.
- Every record directly extends `java.lang.Record`.
- **Enums** cannot extend arbitrary classes and directly extend `java.lang.Enum`.
- Enums can implement interfaces.
- **Final classes** completely prevent subclassing.
- `final` does not automatically make an object immutable.
- **Sealed classes** provide controlled inheritance by explicitly listing permitted subclasses.
- A permitted sealed subclass must be `final`, `sealed`, or `non-sealed`.
- Sealed interfaces are particularly useful with records and pattern matching.
- The major inheritance choices are:

```text
Shared state + implementation
        ↓
   Abstract Class

Contract / Capability
        ↓
     Interface

No subclassing
        ↓
      Final

Controlled subclassing
        ↓
      Sealed

Immutable data carrier
        ↓
      Record

Fixed set of instances
        ↓
       Enum
```

---

# Quick Reference

```text
                 Java Type System
                       |
        +--------------+--------------+
        |              |              |
      Class        Interface       Enum/Record
        |              |
   +----+----+         |
   |         |         |
Abstract   Final     Multiple
   |                  Interface
   |
Sealed
```

The key principle is:

> **Use inheritance deliberately. Abstract classes model shared identity and implementation, interfaces model capabilities/contracts, final classes close a hierarchy, and sealed classes explicitly control who may participate in a hierarchy.**
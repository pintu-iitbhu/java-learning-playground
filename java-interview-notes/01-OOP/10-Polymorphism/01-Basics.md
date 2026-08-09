# 06 - Polymorphism

Polymorphism is one of the four fundamental pillars of Object-Oriented Programming:

1. Encapsulation
2. Inheritance
3. Polymorphism
4. Abstraction

The word **polymorphism** comes from the Greek words:

* **Poly** → many
* **Morph** → forms

Therefore:

> **Polymorphism means "one interface, many implementations/forms."**

In Java, polymorphism allows a single reference, method, or interface to work with objects of different concrete types.

It is one of the most important concepts for understanding:

* Inheritance
* Interfaces
* Method overriding
* Dynamic dispatch
* Abstract classes
* Dependency injection
* Design patterns
* JVM method invocation
* `invokevirtual`
* `invokeinterface`
* JIT optimization
* Liskov Substitution Principle

---

# 1. Introduction

Consider the following hierarchy:

```java
class Animal {

    void sound() {
        System.out.println("Animal sound");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}

class Cat extends Animal {

    @Override
    void sound() {
        System.out.println("Cat meows");
    }
}
```

Now:

```java
Animal animal;

animal = new Dog();
animal.sound();

animal = new Cat();
animal.sound();
```

Output:

```text
Dog barks
Cat meows
```

The reference type is:

```java
Animal
```

But the actual object can be:

```java
Dog
```

or:

```java
Cat
```

This is the essence of **runtime polymorphism**.

The same method call:

```java
animal.sound();
```

can result in different behavior depending on the actual object.

---

# 2. What Is Polymorphism?

Polymorphism is the ability of a single abstraction to represent or operate on multiple concrete implementations.

For example:

```java
Animal animal = new Dog();
```

Here:

* `Animal` is the reference type.
* `Dog` is the runtime object type.

The compiler sees:

```text
Animal
```

The JVM ultimately executes:

```text
Dog
```

for an overridden instance method.

---

## 2.1 Simple Definition

> **Polymorphism allows the same operation to behave differently depending on the type or implementation involved.**

---

## 2.2 Java Example

```java
class Animal {

    void sound() {
        System.out.println("Animal sound");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}

class Cat extends Animal {

    @Override
    void sound() {
        System.out.println("Cat meows");
    }
}
```

Usage:

```java
Animal a1 = new Dog();
Animal a2 = new Cat();

a1.sound();
a2.sound();
```

Output:

```text
Dog barks
Cat meows
```

The same call:

```java
sound()
```

produces different behavior.

---

# 3. Why Does Polymorphism Exist?

Without polymorphism, code often becomes tightly coupled to concrete implementations.

Consider:

```java
class PaymentService {

    void pay(String type) {

        if (type.equals("CARD")) {
            // card payment
        } else if (type.equals("UPI")) {
            // UPI payment
        } else if (type.equals("WALLET")) {
            // wallet payment
        }
    }
}
```

This approach has several problems:

* Large `if-else` chains
* Tight coupling
* Difficult testing
* Difficult extension
* Violates Open/Closed Principle
* Concrete implementations are directly embedded in business logic

Polymorphism allows:

```java
interface PaymentMethod {

    void pay();
}
```

Implementations:

```java
class CardPayment implements PaymentMethod {

    @Override
    public void pay() {
        System.out.println("Pay using card");
    }
}
```

```java
class UpiPayment implements PaymentMethod {

    @Override
    public void pay() {
        System.out.println("Pay using UPI");
    }
}
```

```java
class WalletPayment implements PaymentMethod {

    @Override
    public void pay() {
        System.out.println("Pay using wallet");
    }
}
```

Now:

```java
class PaymentService {

    void process(PaymentMethod paymentMethod) {
        paymentMethod.pay();
    }
}
```

Usage:

```java
PaymentService service = new PaymentService();

service.process(new CardPayment());
service.process(new UpiPayment());
service.process(new WalletPayment());
```

Output:

```text
Pay using card
Pay using UPI
Pay using wallet
```

The service doesn't need to know the concrete implementation.

This gives us:

```text
Loose Coupling
      ↓
Programming to abstraction
      ↓
Polymorphism
      ↓
Extensibility
```

---

# 4. Types of Polymorphism

Java primarily provides two commonly discussed forms of polymorphism:

```text
Polymorphism
│
├── Compile-Time Polymorphism
│   └── Method Overloading
│
└── Runtime Polymorphism
    └── Method Overriding
```

---

## 4.1 Compile-Time Polymorphism

Compile-time polymorphism occurs when the compiler determines which method to invoke.

The classic example is:

> **Method Overloading**

Example:

```java
class Calculator {

    int add(int a, int b) {
        return a + b;
    }

    int add(int a, int b, int c) {
        return a + b + c;
    }

    double add(double a, double b) {
        return a + b;
    }
}
```

Usage:

```java
Calculator calculator = new Calculator();

calculator.add(10, 20);
calculator.add(10, 20, 30);
calculator.add(10.5, 20.5);
```

The compiler determines which overloaded method should be called.

---

## 4.2 Runtime Polymorphism

Runtime polymorphism occurs when the JVM determines the overridden method implementation based on the actual runtime object.

Example:

```java
class Animal {

    void sound() {
        System.out.println("Animal sound");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}
```

```java
Animal animal = new Dog();

animal.sound();
```

Output:

```text
Dog barks
```

The compiler knows that:

```java
Animal
```

has:

```java
sound()
```

But the actual implementation executed is:

```java
Dog.sound()
```

---

# 5. Method Overloading

Method overloading means defining multiple methods with the same name but different parameter lists within the same class or inheritance hierarchy.

Example:

```java
class Printer {

    void print(int value) {
        System.out.println("Integer");
    }

    void print(String value) {
        System.out.println("String");
    }

    void print(double value) {
        System.out.println("Double");
    }
}
```

Usage:

```java
Printer printer = new Printer();

printer.print(10);
printer.print("Hello");
printer.print(10.5);
```

Output:

```text
Integer
String
Double
```

---

## 5.1 What Can Differ in Overloading?

Methods can be overloaded by changing:

* Number of parameters
* Parameter types
* Parameter order

Example:

```java
void test(int a) {
}

void test(int a, int b) {
}

void test(String a) {
}

void test(int a, String b) {
}

void test(String a, int b) {
}
```

All are valid overloads.

---

## 5.2 Return Type Alone Cannot Overload a Method

This is invalid:

```java
class Test {

    int calculate() {
        return 10;
    }

    double calculate() {
        return 10.5;
    }
}
```

Compilation error.

Why?

Because method signature does not include the return type.

Conceptually:

```text
Method signature
=
method name + parameter types
```

Not:

```text
method name + parameters + return type
```

---

## 5.3 Overloading and Type Conversion

Consider:

```java
class Test {

    void process(int value) {
        System.out.println("int");
    }

    void process(long value) {
        System.out.println("long");
    }
}
```

Then:

```java
Test test = new Test();

test.process(10);
```

Output:

```text
int
```

Because `10` is an `int` literal.

---

## 5.4 Widening During Overloading

```java
class Test {

    void process(long value) {
        System.out.println("long");
    }
}
```

Now:

```java
test.process(10);
```

Output:

```text
long
```

The compiler performs widening:

```text
int → long
```

---

## 5.5 Narrowing Is Not Automatically Performed

```java
void process(int value) {
}
```

This does not accept:

```java
double value = 10.5;

process(value);
```

because:

```text
double → int
```

is narrowing and can lose information.

---

## 5.6 Overloading Resolution Happens at Compile Time

Example:

```java
class Test {

    void print(Object value) {
        System.out.println("Object");
    }

    void print(String value) {
        System.out.println("String");
    }
}
```

```java
Test test = new Test();

test.print("Hello");
```

Output:

```text
String
```

The compiler resolves the most specific applicable overload.

---

# 6. Method Overriding

Method overriding occurs when a subclass provides its own implementation of an inherited instance method.

Example:

```java
class Animal {

    void sound() {
        System.out.println("Animal sound");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}
```

The subclass overrides:

```java
Animal.sound()
```

with:

```java
Dog.sound()
```

---

# 6.1 Basic Rules of Method Overriding

For a method to override another method:

### Rule 1 — Same method name

```java
void sound()
```

must remain:

```java
void sound()
```

---

### Rule 2 — Same parameter list

Parent:

```java
void process(int value)
```

Child:

```java
void process(int value)
```

Correct.

But:

```java
void process(long value)
```

is an overload, not an override.

---

### Rule 3 — Return type

The return type must be:

* Same, or
* Covariant

Example:

```java
class Animal {
}

class Dog extends Animal {
}

class Parent {

    Animal getAnimal() {
        return new Animal();
    }
}

class Child extends Parent {

    @Override
    Dog getAnimal() {
        return new Dog();
    }
}
```

This is valid.

Because:

```text
Dog extends Animal
```

---

### Rule 4 — Access Cannot Be Reduced

Parent:

```java
class Parent {

    protected void process() {
    }
}
```

Child:

```java
class Child extends Parent {

    @Override
    public void process() {
    }
}
```

Valid.

But:

```java
class Child extends Parent {

    @Override
    private void process() {
    }
}
```

Invalid.

General rule:

```text
private
  ↓
package-private
  ↓
protected
  ↓
public
```

An overriding method can move toward greater visibility, not lower visibility.

---

# 6.2 @Override Annotation

Always prefer:

```java
@Override
void sound() {
}
```

instead of:

```java
void sound() {
}
```

Why?

Because `@Override` allows the compiler to detect accidental non-overriding methods.

Example:

```java
class Parent {

    void process() {
    }
}
```

Incorrect:

```java
class Child extends Parent {

    @Override
    void Process() {
    }
}
```

The capitalization differs:

```text
process
Process
```

The compiler catches the error.

Without `@Override`, this could silently become a new method.

---

# 7. Runtime Polymorphism

Runtime polymorphism is one of the most important concepts in Java.

Consider:

```java
class Animal {

    void sound() {
        System.out.println("Animal sound");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}

class Cat extends Animal {

    @Override
    void sound() {
        System.out.println("Cat meows");
    }
}
```

Now:

```java
Animal animal = new Dog();

animal.sound();
```

Output:

```text
Dog barks
```

Change the object:

```java
animal = new Cat();

animal.sound();
```

Output:

```text
Cat meows
```

The reference remains:

```java
Animal
```

But behavior changes according to the runtime object.

---

# 7.1 Reference Type vs Object Type

This distinction is fundamental.

```java
Animal animal = new Dog();
```

There are two types involved:

```text
Reference type
    ↓
Animal

Runtime object type
    ↓
Dog
```

The reference type controls what the compiler allows you to access.

The runtime object type determines which overridden instance method implementation executes.

---

## 7.2 Example

```java
class Animal {

    void eat() {
        System.out.println("Animal eats");
    }
}

class Dog extends Animal {

    @Override
    void eat() {
        System.out.println("Dog eats");
    }

    void bark() {
        System.out.println("Dog barks");
    }
}
```

Now:

```java
Animal animal = new Dog();

animal.eat();
```

Valid.

But:

```java
animal.bark();
```

does not compile.

Why?

Because the compiler sees:

```java
Animal
```

and `Animal` does not declare:

```java
bark()
```

Even though the runtime object is a `Dog`.

This gives us a critical rule:

> **Reference type determines what can be called; runtime object type determines overridden method behavior.**

---

# 8. Dynamic Method Dispatch

Dynamic Method Dispatch is the mechanism by which Java selects an overridden instance method implementation at runtime.

Example:

```java
class Animal {

    void sound() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog");
    }
}

class Cat extends Animal {

    @Override
    void sound() {
        System.out.println("Cat");
    }
}
```

```java
Animal animal;

animal = new Dog();
animal.sound();

animal = new Cat();
animal.sound();
```

Output:

```text
Dog
Cat
```

The method call:

```java
animal.sound();
```

is dynamically dispatched.

---

## 8.1 Conceptual Execution

For:

```java
Animal animal = new Dog();

animal.sound();
```

Conceptually:

```text
Compile Time
     │
     ▼
Compiler sees Animal.sound()
     │
     ▼
Runtime
     │
     ▼
Actual object = Dog
     │
     ▼
Dog.sound()
```

---

# 8.2 Dynamic Dispatch Requires Instance Methods

Dynamic dispatch applies to overridable instance methods.

Example:

```java
class Parent {

    void test() {
        System.out.println("Parent");
    }
}

class Child extends Parent {

    @Override
    void test() {
        System.out.println("Child");
    }
}
```

```java
Parent p = new Child();

p.test();
```

Output:

```text
Child
```

---

# 8.3 Static Methods Are Not Dynamically Dispatched

Consider:

```java
class Parent {

    static void test() {
        System.out.println("Parent");
    }
}

class Child extends Parent {

    static void test() {
        System.out.println("Child");
    }
}
```

Now:

```java
Parent p = new Child();

p.test();
```

Output:

```text
Parent
```

Static methods are associated with the class, not dynamically dispatched based on the runtime object.

This is called **method hiding**, not overriding.

---

# 9. Upcasting

Upcasting means assigning a subclass object to a superclass reference.

Example:

```java
Dog dog = new Dog();

Animal animal = dog;
```

Or directly:

```java
Animal animal = new Dog();
```

This is safe because:

```text
Dog IS-A Animal
```

---

## 9.1 Why Is Upcasting Safe?

Suppose:

```java
class Animal {

    void eat() {
    }
}
```

and:

```java
class Dog extends Animal {

    void bark() {
    }
}
```

Every `Dog` is an `Animal`.

Therefore:

```java
Animal animal = new Dog();
```

is safe.

But the reference only exposes the `Animal` API.

---

# 9.2 Upcasting Is Usually Implicit

Java automatically performs upcasting.

```java
Dog dog = new Dog();

Animal animal = dog;
```

No explicit cast is required.

You can also write:

```java
Animal animal = new Dog();
```

---

# 9.3 Upcasting Enables Polymorphism

This is one of the main reasons upcasting is important.

```java
Animal animal = new Dog();

animal.sound();
```

The reference is:

```text
Animal
```

The object is:

```text
Dog
```

Therefore:

```text
Animal reference
       ↓
Dog object
       ↓
Dog.sound()
```

---

# 9.4 Real-World Example

```java
interface Payment {

    void pay();
}
```

Implementations:

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Card payment");
    }
}
```

```java
class UpiPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("UPI payment");
    }
}
```

Now:

```java
Payment payment = new CardPayment();

payment.pay();
```

And:

```java
payment = new UpiPayment();

payment.pay();
```

This is interface-based polymorphism.

---

# 10. Downcasting

Downcasting means converting a superclass reference into a subclass reference.

Example:

```java
Animal animal = new Dog();

Dog dog = (Dog) animal;
```

Now:

```java
dog.bark();
```

can be called.

---

# 10.1 Why Is Explicit Casting Required?

Consider:

```java
Animal animal;
```

The compiler cannot assume that the object is always a `Dog`.

It could be:

```java
Dog
```

or:

```java
Cat
```

or:

```java
Horse
```

Therefore Java requires an explicit cast:

```java
Dog dog = (Dog) animal;
```

---

# 10.2 Valid Downcasting

```java
class Animal {
}

class Dog extends Animal {

    void bark() {
        System.out.println("Bark");
    }
}
```

```java
Animal animal = new Dog();

Dog dog = (Dog) animal;

dog.bark();
```

Output:

```text
Bark
```

---

# 10.3 Invalid Downcasting

```java
class Animal {
}

class Dog extends Animal {
}

class Cat extends Animal {
}
```

Now:

```java
Animal animal = new Cat();

Dog dog = (Dog) animal;
```

This compiles.

But at runtime:

```text
ClassCastException
```

Why?

Because the actual object is:

```text
Cat
```

not:

```text
Dog
```

---

# 10.4 Compiler vs Runtime

This is an important interview distinction.

```java
Animal animal = new Cat();

Dog dog = (Dog) animal;
```

### Compile time

The compiler asks:

> Is it theoretically possible for `Animal` to refer to a `Dog`?

Yes.

Therefore the cast is allowed.

### Runtime

The JVM checks:

> Is this actual object a `Dog`?

The object is:

```text
Cat
```

Therefore:

```text
ClassCastException
```

---

# 10.5 Safe Downcasting Using instanceof

Use:

```java
if (animal instanceof Dog) {
    Dog dog = (Dog) animal;
    dog.bark();
}
```

Modern Java also supports pattern matching:

```java
if (animal instanceof Dog dog) {
    dog.bark();
}
```

This combines:

```text
type check
+
cast
+
variable declaration
```

---

# 10.6 Downcasting Is Often a Design Smell

Consider:

```java
void process(Animal animal) {

    if (animal instanceof Dog) {
        Dog dog = (Dog) animal;
        dog.bark();
    }
}
```

If the code frequently checks concrete subclasses, polymorphism may be a better design.

Instead:

```java
class Animal {

    void performAction() {
    }
}
```

```java
class Dog extends Animal {

    @Override
    void performAction() {
        bark();
    }
}
```

Now:

```java
void process(Animal animal) {
    animal.performAction();
}
```

This is often cleaner.

---

# 10.7 Upcasting vs Downcasting

| Feature           | Upcasting              | Downcasting                    |
| ----------------- | ---------------------- | ------------------------------ |
| Direction         | Child → Parent         | Parent → Child                 |
| Explicit cast     | Usually unnecessary    | Required                       |
| Safety            | Generally safe         | Can fail                       |
| Runtime exception | No                     | `ClassCastException` possible  |
| Purpose           | Polymorphism           | Access child-specific behavior |
| Example           | `Animal a = new Dog()` | `Dog d = (Dog) a`              |

---

# 10.8 The Most Important Mental Model

Always distinguish these three concepts:

```text
Reference Type
Runtime Object Type
Actual Method Implementation
```

Example:

```java
Animal animal = new Dog();
```

Think:

```text
Reference Type
     ↓
Animal

Runtime Object
     ↓
Dog

Overridden Method
     ↓
Dog.sound()
```

---

# 10.9 Classic Interview Example

Consider:

```java
class Parent {

    void show() {
        System.out.println("Parent");
    }
}

class Child extends Parent {

    @Override
    void show() {
        System.out.println("Child");
    }
}

public class Main {

    public static void main(String[] args) {

        Parent p = new Child();

        p.show();
    }
}
```

What is the output?

```text
Child
```

Because `show()` is an overridden instance method and Java uses runtime polymorphism.

---

# 10.10 Another Important Example

```java
class Parent {

    int value = 10;

    void show() {
        System.out.println("Parent");
    }
}

class Child extends Parent {

    int value = 20;

    @Override
    void show() {
        System.out.println("Child");
    }
}
```

Now:

```java
Parent p = new Child();

System.out.println(p.value);
p.show();
```

Output:

```text
10
Child
```

This demonstrates an extremely important rule:

> **Methods are polymorphic; fields are not.**

Fields are resolved based on the reference type.

Methods can be dynamically dispatched based on the runtime object.

We will explore this deeply later in the chapter.

---

# 10.11 Core Rules to Remember

## Rule 1

```java
Parent p = new Child();
```

is valid.

---

## Rule 2

The reference type controls compile-time method availability.

```java
Parent p = new Child();

p.childOnlyMethod(); // compilation error
```

---

## Rule 3

The runtime object controls overridden instance method execution.

```java
Parent p = new Child();

p.overriddenMethod();
```

executes:

```java
Child.overriddenMethod();
```

---

## Rule 4

Static methods are hidden, not overridden.

---

## Rule 5

Fields are hidden, not polymorphic.

---

## Rule 6

Private methods are not overridden.

---

## Rule 7

Final methods cannot be overridden.

---

## Rule 8

Constructors are not overridden.

---

## Rule 9

Downcasting can fail at runtime.

```java
Dog dog = (Dog) animal;
```

can throw:

```text
ClassCastException
```

---

# 11. Polymorphism Mental Model

A useful mental model is:

```text
                 Polymorphism
                      │
          ┌───────────┴───────────┐
          │                       │
     Compile Time             Runtime
          │                       │
    Overloading               Overriding
          │                       │
     Compiler chooses        JVM dispatches
     method signature        implementation
```

For runtime polymorphism:

```text
                 Parent Reference
                       │
                       ▼
                ┌─────────────┐
                │ Parent      │
                │ Reference   │
                └──────┬──────┘
                       │
                       ▼
                  Child Object
                       │
                       ▼
              Overridden Method
                       │
                       ▼
              Child Implementation
```

---

# 12. Interview Perspective

For SDE-2/SDE-3 interviews, don't stop at:

> "Polymorphism means one thing having many forms."

You should be able to explain:

1. Compile-time vs runtime polymorphism
2. Overloading vs overriding
3. Reference type vs runtime type
4. Dynamic method dispatch
5. Upcasting and downcasting
6. Why `ClassCastException` occurs
7. Why static methods aren't polymorphic
8. Why fields aren't polymorphic
9. Why private methods aren't overridden
10. Why final methods cannot be overridden
11. How interfaces enable polymorphism
12. How JVM performs method lookup
13. `invokevirtual`
14. `invokeinterface`
15. vtables
16. JIT devirtualization
17. Bridge methods
18. Type erasure
19. Liskov Substitution Principle
20. How polymorphism reduces coupling

The JVM-specific topics will be covered in the later parts of this chapter.

---

# 13. Quick Comparison

| Concept                  | Compile Time | Runtime |
| ------------------------ | -----------: | ------: |
| Method Overloading       |          Yes |      No |
| Method Overriding        |           No |     Yes |
| Dynamic Dispatch         |           No |     Yes |
| Static Method Resolution |          Yes |      No |
| Field Resolution         |          Yes |      No |
| Constructor Selection    |          Yes |      No |
| `instanceof` Result      |           No |     Yes |
| Downcast Validation      |           No |     Yes |

---

# 14. Summary

Polymorphism allows one abstraction to represent multiple implementations.

The two major forms discussed in Java are:

```text
Compile-Time Polymorphism
        ↓
Method Overloading

Runtime Polymorphism
        ↓
Method Overriding
        ↓
Dynamic Method Dispatch
```

The most important example is:

```java
Animal animal = new Dog();

animal.sound();
```

Here:

```text
Animal
  ↓
Reference type

Dog
  ↓
Runtime object type

Dog.sound()
  ↓
Runtime implementation
```

Upcasting:

```java
Animal animal = new Dog();
```

is safe and implicit.

Downcasting:

```java
Dog dog = (Dog) animal;
```

requires an explicit cast and can fail with:

```text
ClassCastException
```

The most important mental model is:

> **Reference type determines what the compiler allows you to access; runtime object type determines which overridden instance method implementation executes.**

This distinction is fundamental to understanding Java polymorphism and JVM method dispatch.

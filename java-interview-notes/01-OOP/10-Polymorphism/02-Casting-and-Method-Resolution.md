# Part 2 — Polymorphism: Casting, Method Resolution & Object Behavior

> **Continuation of `06-Polymorphism.md`**
>
> This section covers:
>
> * `instanceof`
> * Reference Type vs Runtime Type
> * `getClass()`
> * `super`
> * Static Method Hiding
> * Private Methods
> * Final Methods
> * Fields vs Methods
> * Abstract Classes
> * Interfaces
> * Covariant Return Types
> * Exception Rules
> * Constructors and Polymorphism
> * Initialization Order
> * Common Tricky Cases

---

# 11. `instanceof`

The `instanceof` operator is used to determine whether an object is an instance of a particular type.

Basic syntax:

```java
object instanceof Type
```

It returns:

```text
true
```

or:

```text
false
```

---

## 11.1 Basic Example

```java
class Animal {
}

class Dog extends Animal {
}

public class Main {

    public static void main(String[] args) {

        Animal animal = new Dog();

        System.out.println(animal instanceof Animal);
        System.out.println(animal instanceof Dog);
    }
}
```

Output:

```text
true
true
```

Why?

The actual object is:

```text
Dog
```

and:

```text
Dog IS-A Animal
```

Therefore the object is considered an instance of both:

```text
Dog
Animal
```

---

# 11.2 `instanceof` Checks the Runtime Object

Consider:

```java
Animal animal = new Dog();
```

There are two types:

```text
Reference type = Animal
Runtime type   = Dog
```

When we execute:

```java
animal instanceof Dog
```

Java checks the actual object:

```text
Dog
```

Therefore:

```text
true
```

---

# 11.3 `instanceof` with Parent Type

```java
Animal animal = new Dog();

System.out.println(animal instanceof Animal);
```

Output:

```text
true
```

Because:

```text
Dog extends Animal
```

---

# 11.4 `instanceof` with Grandparent

```java
class LivingBeing {
}

class Animal extends LivingBeing {
}

class Dog extends Animal {
}
```

Now:

```java
LivingBeing object = new Dog();

System.out.println(object instanceof LivingBeing);
System.out.println(object instanceof Animal);
System.out.println(object instanceof Dog);
```

Output:

```text
true
true
true
```

The runtime object is a `Dog`, therefore it is also an instance of every superclass in its inheritance hierarchy.

---

# 11.5 `instanceof` with Interfaces

`instanceof` also works with interfaces.

```java
interface Animal {
}

class Dog implements Animal {
}
```

```java
Animal animal = new Dog();

System.out.println(animal instanceof Animal);
System.out.println(animal instanceof Dog);
```

Output:

```text
true
true
```

---

# 11.6 `instanceof` with Multiple Interfaces

```java
interface Flyable {
}

interface Swimmable {
}

class Duck implements Flyable, Swimmable {
}
```

Now:

```java
Duck duck = new Duck();

System.out.println(duck instanceof Flyable);
System.out.println(duck instanceof Swimmable);
```

Output:

```text
true
true
```

---

# 11.7 `instanceof` and `null`

This is an important interview question.

```java
Dog dog = null;

System.out.println(dog instanceof Dog);
```

Output:

```text
false
```

`instanceof` never returns `true` for `null`.

Conceptually:

```text
null instanceof AnyType
        ↓
      false
```

---

# 11.8 Why Does `instanceof null` Return False?

Because `instanceof` asks:

> "Is this object an instance of this type?"

`null` is not an object instance.

Therefore:

```java
null instanceof Dog
```

is:

```text
false
```

---

# 11.9 Safe Downcasting

Instead of:

```java
Dog dog = (Dog) animal;
```

we can check first:

```java
if (animal instanceof Dog) {

    Dog dog = (Dog) animal;

    dog.bark();
}
```

This prevents an invalid cast.

---

# 11.10 Pattern Matching for `instanceof`

Modern Java allows:

```java
if (animal instanceof Dog dog) {
    dog.bark();
}
```

Instead of:

```java
if (animal instanceof Dog) {
    Dog dog = (Dog) animal;
    dog.bark();
}
```

Pattern matching combines:

```text
type check
+
cast
+
variable declaration
```

---

## 11.11 Scope of Pattern Variable

```java
if (animal instanceof Dog dog) {
    dog.bark();
}
```

The variable:

```java
dog
```

is available only where the pattern has definitely matched.

For example:

```java
if (animal instanceof Dog dog) {
    dog.bark();
}
```

Outside the block:

```java
dog.bark(); // compilation error
```

---

# 12. Reference Type vs Runtime Type

This is one of the most important concepts in Java polymorphism.

Consider:

```java
Animal animal = new Dog();
```

There are two different types involved.

---

## 12.1 Reference Type

The reference type is:

```text
Animal
```

It determines what members the compiler allows you to access.

Example:

```java
animal.eat();
```

is allowed if `Animal` declares:

```java
void eat()
```

But:

```java
animal.bark();
```

is not allowed if `bark()` exists only in `Dog`.

---

## 12.2 Runtime Type

The runtime type is:

```text
Dog
```

The runtime type determines the actual implementation of an overridden instance method.

Example:

```java
animal.sound();
```

If `Dog` overrides `sound()`:

```java
class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog");
    }
}
```

then:

```text
Dog.sound()
```

executes.

---

# 12.3 The Fundamental Rule

> **Reference type controls compile-time member access. Runtime type controls overridden instance-method dispatch.**

This single rule explains a large portion of Java polymorphism.

---

# 12.4 Example

```java
class Animal {

    void eat() {
        System.out.println("Animal eats");
    }

    void sound() {
        System.out.println("Animal sound");
    }
}
```

```java
class Dog extends Animal {

    @Override
    void eat() {
        System.out.println("Dog eats");
    }

    @Override
    void sound() {
        System.out.println("Dog barks");
    }

    void bark() {
        System.out.println("Bark");
    }
}
```

Now:

```java
Animal animal = new Dog();
```

The following works:

```java
animal.eat();
animal.sound();
```

because both methods are declared in `Animal`.

But:

```java
animal.bark();
```

does not compile.

Even though the actual object is a `Dog`.

---

# 12.5 Downcasting Changes the Reference Type

```java
Dog dog = (Dog) animal;
```

Now the reference type becomes:

```text
Dog
```

Therefore:

```java
dog.bark();
```

is allowed.

---

# 12.6 Mental Model

Always think:

```text
Animal animal = new Dog();
```

as:

```text
             Reference
                 │
                 ▼
        ┌────────────────┐
        │ Animal         │
        │ reference      │
        └───────┬────────┘
                │
                ▼
        ┌────────────────┐
        │ Dog object     │
        │                │
        │ eat()          │
        │ sound()        │
        │ bark()         │
        └────────────────┘
```

The reference exposes only the `Animal` API.

The object contains the actual `Dog` implementation.

---

# 13. `getClass()`

`getClass()` is a method defined in `java.lang.Object`.

Every Java class ultimately inherits from `Object`.

Example:

```java
class Animal {
}

class Dog extends Animal {
}
```

Now:

```java
Animal animal = new Dog();

System.out.println(animal.getClass());
```

Output is conceptually:

```text
class Dog
```

---

# 13.1 `getClass()` Returns Runtime Class

This is an important distinction.

Given:

```java
Animal animal = new Dog();
```

the reference type is:

```text
Animal
```

but:

```java
animal.getClass()
```

returns:

```text
Dog.class
```

because `getClass()` is based on the actual runtime object.

---

# 13.2 Comparing `getClass()`

You can write:

```java
if (animal.getClass() == Dog.class) {
    System.out.println("Dog");
}
```

This checks whether the exact runtime class is `Dog`.

---

# 13.3 `getClass()` vs `instanceof`

These are different.

Suppose:

```java
class Animal {
}

class Dog extends Animal {
}

class Labrador extends Dog {
}
```

Now:

```java
Animal animal = new Labrador();
```

### `instanceof`

```java
animal instanceof Dog
```

returns:

```text
true
```

because `Labrador` is a `Dog`.

### `getClass()`

```java
animal.getClass() == Dog.class
```

returns:

```text
false
```

because the exact runtime class is:

```text
Labrador
```

---

# 13.4 Comparison

| Check                         | Meaning                          |
| ----------------------------- | -------------------------------- |
| `obj instanceof Dog`          | Is object compatible with `Dog`? |
| `obj.getClass() == Dog.class` | Is exact runtime class `Dog`?    |
| `obj.getClass()`              | Returns exact runtime class      |

---

# 13.5 `getClass()` and Polymorphism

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
```

```java
Parent p = new Child();

System.out.println(p.getClass());
p.show();
```

Conceptually:

```text
getClass()
    ↓
Child

show()
    ↓
Child.show()
```

Both reflect the runtime object, although they operate through different mechanisms.

---

# 14. `super` and Polymorphism

The `super` keyword refers to the superclass portion of the current object.

It can be used to:

1. Access superclass fields
2. Call superclass methods
3. Call superclass constructors

---

# 14.1 `super.method()`

Example:

```java
class Parent {

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    @Override
    void show() {

        System.out.println("Child");

        super.show();
    }
}
```

Usage:

```java
Child child = new Child();

child.show();
```

Output:

```text
Child
Parent
```

---

# 14.2 Why Does `super.method()` Bypass Normal Dynamic Dispatch?

Consider:

```java
class Parent {

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    @Override
    void show() {
        System.out.println("Child");
    }

    void test() {
        super.show();
    }
}
```

Calling:

```java
child.test();
```

executes:

```text
Parent.show()
```

rather than:

```text
Child.show()
```

because `super.show()` explicitly requests the superclass implementation.

---

# 14.3 `this.method()` vs `super.method()`

Consider:

```java
class Parent {

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    @Override
    void show() {
        System.out.println("Child");
    }

    void test() {

        this.show();
        super.show();
    }
}
```

Output:

```text
Child
Parent
```

`this.show()` participates in normal virtual dispatch.

`super.show()` explicitly invokes the superclass implementation.

---

# 14.4 `super` Is Not a Second Object

This is an important mental model.

Given:

```java
Child child = new Child();
```

there is not a separate `Parent` object inside `child`.

The object is one complete object:

```text
Child object
```

which contains the inherited state and behavior from the superclass hierarchy.

`super` is a language mechanism for referring to the superclass context.

---

# 15. Static Method Hiding

Static methods are associated with classes rather than individual objects.

Therefore static methods are **not overridden**.

They are **hidden**.

---

# 15.1 Example

```java
class Parent {

    static void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    static void show() {
        System.out.println("Child");
    }
}
```

Now:

```java
Parent p = new Child();

p.show();
```

Output:

```text
Parent
```

---

# 15.2 Why?

The compiler resolves the static method using the reference/class type.

The runtime object:

```text
Child
```

does not cause dynamic dispatch for static methods.

---

# 15.3 Calling Through Class Names

The behavior becomes obvious when using class names:

```java
Parent.show();
```

Output:

```text
Parent
```

and:

```java
Child.show();
```

Output:

```text
Child
```

---

# 15.4 Static Method Hiding Example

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

public class Main {

    public static void main(String[] args) {

        Parent p = new Child();
        Child c = new Child();

        p.test();
        c.test();
    }
}
```

Output:

```text
Parent
Child
```

---

# 15.5 Static vs Instance Method

Consider:

```java
class Parent {

    static void staticMethod() {
        System.out.println("Parent static");
    }

    void instanceMethod() {
        System.out.println("Parent instance");
    }
}
```

```java
class Child extends Parent {

    static void staticMethod() {
        System.out.println("Child static");
    }

    @Override
    void instanceMethod() {
        System.out.println("Child instance");
    }
}
```

Now:

```java
Parent p = new Child();

p.staticMethod();
p.instanceMethod();
```

Output:

```text
Parent static
Child instance
```

This is a classic interview question.

---

# 15.6 Important Rule

> **Static methods are resolved using the reference/class type, while overridden instance methods are dynamically dispatched using the runtime object type.**

---

# 16. Private Methods and Polymorphism

Private methods are not inherited in the normal polymorphic sense.

Therefore they cannot be overridden.

---

# 16.1 Example

```java
class Parent {

    private void show() {
        System.out.println("Parent");
    }

    void test() {
        show();
    }
}
```

Child:

```java
class Child extends Parent {

    private void show() {
        System.out.println("Child");
    }
}
```

The child method does not override the parent's private method.

They are two unrelated methods with the same name.

---

# 16.2 Example

```java
class Parent {

    private void show() {
        System.out.println("Parent");
    }

    void test() {
        show();
    }
}
```

```java
class Child extends Parent {

    private void show() {
        System.out.println("Child");
    }
}
```

Now:

```java
Child child = new Child();

child.test();
```

Output:

```text
Parent
```

Why?

`Parent.test()` directly accesses the private method belonging to `Parent`.

The `Child.show()` method does not override it.

---

# 16.3 Why Private Methods Cannot Be Overridden

A private method is accessible only within its declaring class.

The subclass cannot access the parent's private method.

Therefore there is no overriding relationship.

---

# 16.4 Interview Rule

> **Private methods are not overridden because they are not visible to subclasses.**

---

# 17. Final Methods

A `final` instance method cannot be overridden.

Example:

```java
class Parent {

    final void show() {
        System.out.println("Parent");
    }
}
```

This is invalid:

```java
class Child extends Parent {

    @Override
    void show() {
        System.out.println("Child");
    }
}
```

Compilation error.

---

# 17.1 Why Are Final Methods Not Overridable?

`final` means:

> This implementation cannot be replaced by subclasses.

Therefore dynamic overriding is prohibited.

---

# 17.2 Final Method Still Can Be Called Polymorphically

Suppose:

```java
class Parent {

    final void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {
}
```

Now:

```java
Parent p = new Child();

p.show();
```

This works.

Output:

```text
Parent
```

The method is inherited but cannot be overridden.

---

# 17.3 Final Class

A `final` class cannot be subclassed.

Example:

```java
final class Parent {
}
```

This is invalid:

```java
class Child extends Parent {
}
```

---

# 17.4 Why Use Final Methods?

Potential reasons include:

* Preventing behavioral modification
* Preserving class invariants
* Security-sensitive logic
* API design
* Framework restrictions
* Intentional non-extensibility

Example:

```java
class Account {

    final void validateAccount() {
        // validation that subclasses must not alter
    }
}
```

---

# 18. Fields vs Methods

This is one of the most important polymorphism interview topics.

> **Fields are not polymorphic. Instance methods can be polymorphic.**

---

# 18.1 Example

```java
class Parent {

    int value = 10;

    void show() {
        System.out.println("Parent");
    }
}
```

```java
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

---

# 18.2 Why?

Field access:

```java
p.value
```

is resolved based on the reference type:

```text
Parent
```

Method invocation:

```java
p.show()
```

uses dynamic dispatch and therefore selects:

```text
Child.show()
```

---

# 18.3 Fields Are Hidden

The child field:

```java
int value = 20;
```

does not override:

```java
int value = 10;
```

It hides it.

---

# 18.4 Example with Explicit References

```java
Child child = new Child();

System.out.println(child.value);
```

Output:

```text
20
```

But:

```java
Parent parent = child;

System.out.println(parent.value);
```

Output:

```text
10
```

Same object.

Different reference types.

---

# 18.5 Methods Behave Differently

```java
Child child = new Child();

child.show();
```

Output:

```text
Child
```

and:

```java
Parent parent = child;

parent.show();
```

Output:

```text
Child
```

The method implementation is determined dynamically.

---

# 18.6 Important Comparison

| Feature      | Field          | Instance Method              |
| ------------ | -------------- | ---------------------------- |
| Polymorphic  | No             | Yes                          |
| Resolution   | Compile time   | Runtime for overriding       |
| Based on     | Reference type | Runtime object type          |
| Can override | No             | Yes                          |
| Can hide     | Yes            | Static methods can be hidden |

---

# 18.7 Static Fields

Static fields are also associated with the class rather than the object.

Example:

```java
class Parent {

    static int value = 10;
}

class Child extends Parent {

    static int value = 20;
}
```

```java
Parent p = new Child();

System.out.println(p.value);
```

Output:

```text
10
```

Again, resolution is based on the reference/class type.

---

# 19. Polymorphism with Abstract Classes

Abstract classes are frequently used as a foundation for runtime polymorphism.

Example:

```java
abstract class Animal {

    abstract void sound();

    void eat() {
        System.out.println("Animal eats");
    }
}
```

Concrete classes:

```java
class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}
```

```java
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
animal.eat();
```

Output:

```text
Dog barks
Animal eats
```

---

# 19.1 Abstract Reference

You cannot create:

```java
Animal animal = new Animal();
```

if `Animal` is abstract.

But you can create:

```java
Animal animal = new Dog();
```

This is one of the major ways abstract classes enable polymorphism.

---

# 19.2 Abstract Method

An abstract method has no implementation in the abstract class:

```java
abstract class Animal {

    abstract void sound();
}
```

Every concrete subclass must provide an implementation unless the subclass is also abstract.

---

# 19.3 Abstract Class Can Have Concrete Methods

An abstract class can contain:

* Abstract methods
* Concrete methods
* Fields
* Constructors
* Static methods
* Final methods

Example:

```java
abstract class Animal {

    String name;

    Animal(String name) {
        this.name = name;
    }

    abstract void sound();

    void eat() {
        System.out.println(name + " eats");
    }
}
```

---

# 19.4 Why Abstract Classes Are Useful for Polymorphism

They allow us to define:

```text
common state
+
common behavior
+
variable behavior
```

For example:

```text
Animal
├── common: name
├── common: eat()
└── variable: sound()
```

Subclasses provide specialized behavior.

---

# 20. Polymorphism with Interfaces

Interfaces are one of the most important mechanisms for achieving polymorphism in Java.

Example:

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
        System.out.println("Card");
    }
}
```

```java
class UpiPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("UPI");
    }
}
```

Now:

```java
Payment payment = new CardPayment();

payment.pay();
```

Output:

```text
Card
```

Change implementation:

```java
payment = new UpiPayment();

payment.pay();
```

Output:

```text
UPI
```

---

# 20.1 Programming to an Interface

Instead of:

```java
CardPayment payment = new CardPayment();
```

prefer:

```java
Payment payment = new CardPayment();
```

when the consumer only needs the `Payment` contract.

This reduces coupling.

---

# 20.2 Example

```java
class PaymentService {

    void processPayment(Payment payment) {
        payment.pay();
    }
}
```

Now:

```java
PaymentService service = new PaymentService();

service.processPayment(new CardPayment());
service.processPayment(new UpiPayment());
```

The service does not care about the concrete implementation.

This is one of the most practical applications of polymorphism.

---

# 20.3 Interface Polymorphism

A single interface reference can point to different implementations:

```java
Payment payment;

payment = new CardPayment();
payment = new UpiPayment();
payment = new WalletPayment();
```

The caller uses:

```java
payment.pay();
```

without knowing which implementation is currently assigned.

---

# 20.4 Multiple Interface Types

A class can implement multiple interfaces:

```java
interface Printable {
    void print();
}
```

```java
interface Scannable {
    void scan();
}
```

```java
class Printer implements Printable, Scannable {

    @Override
    public void print() {
        System.out.println("Printing");
    }

    @Override
    public void scan() {
        System.out.println("Scanning");
    }
}
```

Now:

```java
Printable p = new Printer();
Scannable s = new Printer();

p.print();
s.scan();
```

The same object is viewed through different abstractions.

---

# 20.5 Interface Polymorphism in Real Systems

A typical backend system might define:

```java
interface PaymentGateway {

    PaymentResponse process(PaymentRequest request);
}
```

Implementations:

```java
class StripePaymentGateway implements PaymentGateway {
}
```

```java
class RazorpayPaymentGateway implements PaymentGateway {
}
```

```java
class AdyenPaymentGateway implements PaymentGateway {
}
```

Business logic:

```java
class PaymentService {

    private final PaymentGateway gateway;

    PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    PaymentResponse process(PaymentRequest request) {
        return gateway.process(request);
    }
}
```

The service depends on:

```text
PaymentGateway
```

rather than:

```text
StripePaymentGateway
```

This is a fundamental design use of polymorphism.

---

# 21. Covariant Return Types

A covariant return type allows an overriding method to return a more specific subtype than the return type declared by the parent method.

---

# 21.1 Basic Example

```java
class Animal {
}
```

```java
class Dog extends Animal {
}
```

Parent:

```java
class Parent {

    Animal getAnimal() {
        return new Animal();
    }
}
```

Child:

```java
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

# 21.2 Why Is This Useful?

Without covariant returns:

```java
Animal animal = child.getAnimal();
```

might require:

```java
Dog dog = (Dog) child.getAnimal();
```

With covariant returns:

```java
Dog dog = child.getAnimal();
```

works directly when the compile-time receiver type is the subclass.

---

# 21.3 Another Example

```java
class Parent {

    Parent create() {
        return new Parent();
    }
}
```

```java
class Child extends Parent {

    @Override
    Child create() {
        return new Child();
    }
}
```

Valid because:

```text
Child IS-A Parent
```

---

# 21.4 Covariance Applies to Return Types

The parameter list must remain the same.

This is an override:

```java
Animal getAnimal()
```

→

```java
Dog getAnimal()
```

But this is not an override:

```java
Animal getAnimal()
```

→

```java
Dog getAnimal(String name)
```

That is a different method.

---

# 21.5 Primitive Types Are Not Covariant

This is invalid:

```java
class Parent {

    int getValue() {
        return 1;
    }
}
```

```java
class Child extends Parent {

    @Override
    long getValue() {
        return 1L;
    }
}
```

Primitive return types do not participate in covariant return types.

---

# 22. Exception Rules in Method Overriding

Exception handling also has rules for overriding.

---

# 22.1 Checked Exceptions

An overriding method cannot declare a broader checked exception than the parent method.

Parent:

```java
class Parent {

    void process() throws IOException {
    }
}
```

Child can declare:

```java
class Child extends Parent {

    @Override
    void process() throws FileNotFoundException {
    }
}
```

because:

```text
FileNotFoundException
        ↓
IOException
```

---

# 22.2 Child Can Throw the Same Checked Exception

```java
class Parent {

    void process() throws IOException {
    }
}
```

```java
class Child extends Parent {

    @Override
    void process() throws IOException {
    }
}
```

Valid.

---

# 22.3 Child Can Throw No Exception

```java
class Child extends Parent {

    @Override
    void process() {
    }
}
```

Valid.

The child can choose to throw fewer checked exceptions.

---

# 22.4 Child Cannot Throw Broader Checked Exception

Parent:

```java
class Parent {

    void process() throws IOException {
    }
}
```

Child:

```java
class Child extends Parent {

    @Override
    void process() throws Exception {
    }
}
```

Invalid.

Why?

Because:

```text
Exception
   ↑
IOException
```

`Exception` is broader.

---

# 22.5 Runtime Exceptions

Unchecked exceptions do not follow the same restriction.

Parent:

```java
class Parent {

    void process() {
    }
}
```

Child:

```java
class Child extends Parent {

    @Override
    void process() throws RuntimeException {
    }
}
```

This is allowed.

---

# 22.6 Why Does Java Restrict Checked Exceptions?

Consider:

```java
Parent p = new Child();

p.process();
```

The caller is compiled against the `Parent` contract.

If `Child.process()` could suddenly introduce an unrelated checked exception, it would violate the guarantees provided by the parent API.

Therefore Java requires overriding methods to preserve substitutability.

---

# 22.7 Exception Rule Summary

| Parent Method        | Child Method                 |
| -------------------- | ---------------------------- |
| No checked exception | No checked exception         |
| `IOException`        | Same `IOException`           |
| `IOException`        | `FileNotFoundException`      |
| `IOException`        | No checked exception         |
| `IOException`        | `Exception` ❌                |
| Any                  | Unchecked exceptions allowed |

---

# 23. Constructors and Polymorphism

Constructors are **not polymorphic**.

Constructors cannot be:

* Overridden
* Inherited in the normal sense
* Dynamically dispatched

However, constructors are closely related to polymorphism because constructor execution interacts with overridden methods.

This creates several important interview traps.

---

# 23.1 Constructors Are Not Overridden

Suppose:

```java
class Parent {

    Parent() {
        System.out.println("Parent constructor");
    }
}
```

```java
class Child extends Parent {

    Child() {
        System.out.println("Child constructor");
    }
}
```

There is no overriding relationship between:

```text
Parent()
```

and:

```text
Child()
```

Constructors belong to their respective classes.

---

# 23.2 Constructor Invocation Order

When creating:

```java
new Child();
```

the superclass constructor executes before the subclass constructor.

Conceptually:

```text
Child object creation
       ↓
Parent constructor
       ↓
Child constructor
```

Example:

```java
class Parent {

    Parent() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    Child() {
        System.out.println("Child");
    }
}
```

```java
new Child();
```

Output:

```text
Parent
Child
```

---

# 23.3 Implicit `super()`

If the child constructor does not explicitly call a superclass constructor:

```java
class Child extends Parent {

    Child() {
        System.out.println("Child");
    }
}
```

Java implicitly inserts:

```java
super();
```

provided the parent has an accessible no-argument constructor.

Conceptually:

```java
Child() {

    super();

    System.out.println("Child");
}
```

---

# 23.4 Explicit `super(...)`

Example:

```java
class Parent {

    Parent(String name) {
        System.out.println(name);
    }
}
```

Child:

```java
class Child extends Parent {

    Child() {
        super("Parent");
        System.out.println("Child");
    }
}
```

Output:

```text
Parent
Child
```

---

# 23.5 Constructor Cannot Be Dynamically Dispatched

Consider:

```java
Parent p = new Child();
```

Which constructor is called?

The answer is determined by:

```text
new Child()
```

The JVM must construct a `Child` object, so the `Child` constructor chain executes.

The reference type:

```text
Parent
```

does not determine constructor selection.

---

# 23.6 Constructor + Overridden Method Trap

This is one of the most important Java interview questions.

Consider:

```java
class Parent {

    Parent() {
        show();
    }

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    int value = 100;

    Child() {
        value = 200;
    }

    @Override
    void show() {
        System.out.println(value);
    }
}
```

Now:

```java
new Child();
```

What happens?

Many developers incorrectly expect:

```text
200
```

But the output is:

```text
0
```

---

# 23.7 Why Does It Print 0?

Object construction proceeds approximately like:

```text
1. Allocate memory
2. Default-initialize fields
3. Execute superclass initialization
4. Execute superclass constructor
5. Execute subclass field initializers
6. Execute subclass constructor body
```

When:

```java
new Child()
```

starts, `value` initially has its default value:

```text
0
```

Then the superclass constructor executes.

Inside it:

```java
show();
```

is called.

Because `show()` is overridable, runtime dispatch selects:

```text
Child.show()
```

But the child constructor has not yet executed:

```java
value = 200;
```

Therefore:

```text
value == 0
```

Output:

```text
0
```

---

# 23.8 Why Calling Overridable Methods from Constructors Is Dangerous

Example:

```java
class Parent {

    Parent() {
        process();
    }

    void process() {
    }
}
```

A subclass may override:

```java
class Child extends Parent {

    private int value;

    Child() {
        value = 100;
    }

    @Override
    void process() {
        System.out.println(value);
    }
}
```

When `Parent` constructor executes, the `Child` object is not fully initialized.

Therefore:

```text
Child.process()
```

may observe partially initialized state.

---

# 23.9 Best Practice

Avoid calling overridable methods from constructors.

Prefer:

```text
constructor
    ↓
initialize state
    ↓
object fully constructed
    ↓
public method
    ↓
polymorphic behavior
```

instead of:

```text
constructor
    ↓
overridable method
    ↓
subclass behavior
```

---

# 23.10 Constructor Initialization Order

For:

```java
new Child();
```

a simplified conceptual sequence is:

```text
Memory allocation
       ↓
Default values
       ↓
Superclass initialization
       ↓
Superclass constructor
       ↓
Subclass field initializers
       ↓
Subclass instance initializer blocks
       ↓
Subclass constructor body
```

For a deeper JVM-level treatment, object initialization and class initialization should be studied separately.

---

# 24. Initialization Order and Polymorphism

Consider:

```java
class Parent {

    int value = 10;

    Parent() {
        show();
    }

    void show() {
        System.out.println(value);
    }
}
```

```java
class Child extends Parent {

    int value = 20;

    Child() {
        value = 30;
    }

    @Override
    void show() {
        System.out.println(value);
    }
}
```

Now:

```java
new Child();
```

The output is:

```text
0
```

---

# 24.1 Why Not 20?

The child field:

```java
int value = 20;
```

has not yet been initialized when the parent constructor runs.

The object's fields begin with default values.

For an `int`:

```text
0
```

Therefore the overridden method sees:

```text
Child.value == 0
```

at that point.

---

# 24.2 Key Lesson

> **Dynamic dispatch can occur during construction, but subclass state may not yet be initialized.**

This is one of the most dangerous interactions between inheritance and polymorphism.

---

# 25. Polymorphism and `Object`

Every Java class ultimately inherits from:

```java
java.lang.Object
```

Therefore methods such as:

```java
toString()
equals()
hashCode()
```

can participate in runtime polymorphism.

---

# 25.1 `toString()`

Example:

```java
class Parent {

    @Override
    public String toString() {
        return "Parent";
    }
}
```

```java
class Child extends Parent {

    @Override
    public String toString() {
        return "Child";
    }
}
```

Now:

```java
Object obj = new Child();

System.out.println(obj);
```

Output:

```text
Child
```

Why?

`println()` ultimately uses the object's string representation, and the overridden `Child.toString()` is selected.

---

# 25.2 `equals()`

Similarly:

```java
Object obj = new Child();
```

can dynamically invoke:

```java
Child.equals(...)
```

if `Child` overrides it.

---

# 25.3 `hashCode()`

The same principle applies to:

```java
hashCode()
```

when overridden.

This is why understanding polymorphism is important when using:

```java
HashMap
HashSet
HashTable
```

and other collection classes.

---

# 26. Common Polymorphism Traps

This section contains common interview traps.

---

## 26.1 Trap — Static Method

```java
class Parent {

    static void show() {
        System.out.println("Parent");
    }
}

class Child extends Parent {

    static void show() {
        System.out.println("Child");
    }
}
```

```java
Parent p = new Child();

p.show();
```

Output:

```text
Parent
```

Static methods are hidden.

---

# 26.2 Trap — Instance Method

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
```

```java
Parent p = new Child();

p.show();
```

Output:

```text
Child
```

Instance methods are dynamically dispatched.

---

# 26.3 Trap — Field

```java
class Parent {

    int value = 10;
}
```

```java
class Child extends Parent {

    int value = 20;
}
```

```java
Parent p = new Child();

System.out.println(p.value);
```

Output:

```text
10
```

Fields are not polymorphic.

---

# 26.4 Trap — Private Method

```java
class Parent {

    private void show() {
        System.out.println("Parent");
    }

    void test() {
        show();
    }
}
```

```java
class Child extends Parent {

    private void show() {
        System.out.println("Child");
    }
}
```

```java
Child c = new Child();

c.test();
```

Output:

```text
Parent
```

The child method does not override the parent's private method.

---

# 26.5 Trap — Final Method

```java
class Parent {

    final void show() {
        System.out.println("Parent");
    }
}
```

The child cannot override:

```java
show()
```

---

# 26.6 Trap — Constructor

Constructors are not overridden.

```java
Parent p = new Child();
```

does not mean:

```text
Parent constructor only
```

The complete constructor chain executes:

```text
Parent constructor
       ↓
Child constructor
```

---

# 26.7 Trap — Overloading vs Overriding

Consider:

```java
class Parent {

    void process(Object value) {
        System.out.println("Parent Object");
    }
}
```

```java
class Child extends Parent {

    @Override
    void process(Object value) {
        System.out.println("Child Object");
    }

    void process(String value) {
        System.out.println("Child String");
    }
}
```

Now:

```java
Parent p = new Child();

p.process("Hello");
```

What happens?

The output is:

```text
Child Object
```

Why?

At compile time, the reference type is:

```text
Parent
```

`Parent` has:

```java
process(Object)
```

It does not have:

```java
process(String)
```

Therefore the compiler selects:

```java
process(Object)
```

At runtime, the overridden implementation is dispatched:

```text
Child.process(Object)
```

---

# 26.8 The Two-Phase Mental Model

This example demonstrates a critical concept:

```text
             Method Call
                  │
                  ▼
       ┌────────────────────┐
       │ Compile Time       │
       │                    │
       │ Find applicable    │
       │ method using       │
       │ reference type     │
       └─────────┬──────────┘
                 │
                 ▼
       ┌────────────────────┐
       │ Runtime            │
       │                    │
       │ Select overridden   │
       │ implementation     │
       │ using object type  │
       └────────────────────┘
```

In simplified terms:

```text
Overloading
    ↓
Compile time

Overriding
    ↓
Runtime
```

This is one of the most important distinctions in Java.

---

# 26.9 Trap — `instanceof`

```java
Animal animal = null;

System.out.println(animal instanceof Animal);
```

Output:

```text
false
```

---

# 26.10 Trap — `getClass()`

```java
Animal animal = new Dog();

System.out.println(animal.getClass() == Animal.class);
```

Output:

```text
false
```

because:

```text
animal.getClass() == Dog.class
```

---

# 26.11 Trap — `getClass()` vs `instanceof`

```java
Animal animal = new Dog();
```

Then:

```java
animal instanceof Animal
```

is:

```text
true
```

while:

```java
animal.getClass() == Animal.class
```

is:

```text
false
```

because `instanceof` checks type compatibility, whereas `getClass()` gives the exact runtime class.

---

# 26.12 Trap — Constructor Calling Overridden Method

```java
class Parent {

    Parent() {
        show();
    }

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    int value = 10;

    @Override
    void show() {
        System.out.println(value);
    }
}
```

```java
new Child();
```

The output is:

```text
0
```

not:

```text
10
```

because the subclass field initializer has not executed yet.

---

# 26.13 Golden Rules

Memorize these:

```text
1. Overloading → compile time
2. Overriding → runtime
3. Static methods → hidden
4. Private methods → not overridden
5. Final methods → cannot be overridden
6. Fields → not polymorphic
7. Constructors → not polymorphic
8. instanceof → runtime type compatibility
9. getClass() → exact runtime class
10. Upcasting → generally safe
11. Downcasting → may throw ClassCastException
12. super.method() → superclass implementation
13. this.method() → normal virtual dispatch
14. Reference type → compile-time member visibility
15. Runtime type → overridden instance method implementation
16. Avoid calling overridable methods from constructors
```

---

# 26.14 Interview Checklist

Before moving to JVM internals, you should be able to answer all of these without hesitation:

### Basic

* What is polymorphism?
* What are the types of polymorphism in Java?
* What is compile-time polymorphism?
* What is runtime polymorphism?
* What is method overloading?
* What is method overriding?

### Casting

* What is upcasting?
* What is downcasting?
* Why is upcasting implicit?
* Why does downcasting require an explicit cast?
* When can downcasting throw `ClassCastException`?
* How does `instanceof` help?

### Reference vs Object

* What is the reference type?
* What is the runtime type?
* Which one determines accessible methods?
* Which one determines overridden method execution?

### Special Cases

* Are static methods overridden?
* Are private methods overridden?
* Are final methods overridden?
* Are constructors overridden?
* Are fields polymorphic?

### Advanced

* What is dynamic method dispatch?
* What is `super.method()`?
* What is covariant return type?
* What are the checked exception rules for overriding?
* Why should overridable methods generally not be called from constructors?
* What is the difference between `instanceof` and `getClass()`?

These questions form the foundation for the JVM-level topics in the next sections.

---

# Part 2 Summary

The central concept of this part is the distinction between:

```text
Reference Type
      +
Runtime Object Type
```

For:

```java
Parent p = new Child();
```

remember:

```text
                  Parent p = new Child()
                         │
             ┌───────────┴───────────┐
             │                       │
       Reference Type          Runtime Type
             │                       │
          Parent                    Child
             │                       │
             ▼                       ▼
    Compile-time access      Runtime dispatch
```

Therefore:

```java
p.method();
```

works in two conceptual stages:

```text
Compile Time
    ↓
Find method using Parent reference type
    ↓
Runtime
    ↓
If method is overridable
    ↓
Dispatch to Child implementation
```

But:

```java
p.field
```

does not use dynamic dispatch.

It is resolved using the reference type.

Similarly:

```java
p.staticMethod();
```

does not use runtime dispatch.

Static methods are resolved based on the class/reference context.

The most important distinction to remember is:

> **Overloading is resolved at compile time; overriding is resolved at runtime.**

And:

> **Methods participate in runtime polymorphism; fields, static methods, private methods, final methods, and constructors do not participate in normal runtime overriding.**

Finally, constructors deserve special attention because although constructors themselves are not polymorphic, **constructor execution can trigger polymorphic method calls**, potentially exposing partially initialized subclass state.

This is why calling overridable methods from constructors is generally considered dangerous.

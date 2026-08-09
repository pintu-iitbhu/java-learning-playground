# Part 3 — Advanced Polymorphism: Interfaces, Generics & Type Erasure

> **Continuation of `06-Polymorphism.md`**
>
> This part covers:
>
> * Abstract classes vs interfaces
> * Interface polymorphism
> * Default methods
> * Static interface methods
> * Private interface methods
> * Multiple interface inheritance
> * Diamond problem
> * Default method conflicts
> * Interface method resolution
> * Generic polymorphism
> * Invariant generics
> * Wildcards
> * Bounded polymorphism
> * PECS
> * Type erasure
> * Raw types
> * Generic method overriding
> * Bridge methods
> * Heap pollution
> * Reifiable vs non-reifiable types

---

# 27. Abstract Classes vs Interfaces

Both abstract classes and interfaces are important tools for achieving polymorphism.

However, they solve somewhat different problems.

---

## 27.1 Abstract Class

An abstract class represents a common base type that can contain both state and behavior.

```java
abstract class Animal {

    private final String name;

    Animal(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }

    abstract void sound();

    void eat() {
        System.out.println(name + " eats");
    }
}
```

Concrete implementation:

```java
class Dog extends Animal {

    Dog(String name) {
        super(name);
    }

    @Override
    void sound() {
        System.out.println("Dog barks");
    }
}
```

Usage:

```java
Animal animal = new Dog("Bruno");

animal.sound();
animal.eat();
```

---

# 27.2 Interface

An interface primarily defines a contract.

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

Usage:

```java
Payment payment = new CardPayment();

payment.pay();
```

---

# 27.3 Key Difference

A useful mental model:

```text
Abstract Class
    ↓
"What are you?"

Interface
    ↓
"What can you do?"
```

For example:

```text
Dog
    ↓
is an Animal

Dog
    ↓
can be Runnable
can be Trainable
can be Serializable
```

---

# 27.4 Multiple Interfaces

Java does not allow multiple class inheritance:

```java
class C extends A, B { // invalid
}
```

But Java allows multiple interfaces:

```java
class C implements A, B {
}
```

Example:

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
class Duck implements Flyable, Swimmable {

    @Override
    public void fly() {
        System.out.println("Duck flies");
    }

    @Override
    public void swim() {
        System.out.println("Duck swims");
    }
}
```

Now:

```java
Flyable flyable = new Duck();
Swimmable swimmable = new Duck();

flyable.fly();
swimmable.swim();
```

The same concrete object can be viewed through multiple abstractions.

---

# 27.5 Abstract Class vs Interface

| Feature              | Abstract Class           | Interface                             |
| -------------------- | ------------------------ | ------------------------------------- |
| Instantiation        | No                       | No                                    |
| Constructors         | Yes                      | No                                    |
| Instance fields      | Yes                      | No instance fields                    |
| Static fields        | Yes                      | Yes, implicitly `public static final` |
| Abstract methods     | Yes                      | Yes                                   |
| Concrete methods     | Yes                      | Yes, including `default`              |
| Static methods       | Yes                      | Yes                                   |
| Private methods      | Yes                      | Yes                                   |
| Multiple inheritance | No                       | Multiple interfaces allowed           |
| State sharing        | Strong                   | Limited                               |
| Primary purpose      | Shared abstraction/state | Contract/capability                   |

---

# 28. Interface Polymorphism

Interfaces are especially powerful because consumers can depend on behavior rather than implementation.

Consider:

```java
interface NotificationSender {

    void send(String message);
}
```

Implementations:

```java
class EmailNotificationSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("Sending email: " + message);
    }
}
```

```java
class SmsNotificationSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("Sending SMS: " + message);
    }
}
```

Consumer:

```java
class NotificationService {

    private final NotificationSender sender;

    NotificationService(NotificationSender sender) {
        this.sender = sender;
    }

    void notifyUser(String message) {
        sender.send(message);
    }
}
```

Usage:

```java
NotificationSender email =
        new EmailNotificationSender();

NotificationService service =
        new NotificationService(email);

service.notifyUser("Hello");
```

Change the implementation:

```java
NotificationSender sms =
        new SmsNotificationSender();

NotificationService service =
        new NotificationService(sms);

service.notifyUser("Hello");
```

The `NotificationService` does not change.

This is one of the most important practical benefits of polymorphism.

---

# 29. Default Methods in Interfaces

Java 8 introduced `default` methods.

A default method provides an implementation inside an interface.

Example:

```java
interface Payment {

    void pay();

    default void validate() {
        System.out.println("Validating payment");
    }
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

Now:

```java
Payment payment = new CardPayment();

payment.validate();
payment.pay();
```

Output:

```text
Validating payment
Card payment
```

---

# 29.1 Why Were Default Methods Introduced?

One major reason was **interface evolution**.

Suppose an existing interface contains:

```java
interface Payment {

    void pay();
}
```

Many classes implement it:

```text
CardPayment
UpiPayment
WalletPayment
BankTransferPayment
```

If Java added a new abstract method:

```java
void refund();
```

every existing implementation would need to implement it.

That could break existing code.

A default method allows:

```java
interface Payment {

    void pay();

    default void refund() {
        // default behavior
    }
}
```

Existing implementations continue to compile.

---

# 29.2 Default Method Can Be Overridden

```java
interface Payment {

    default void validate() {
        System.out.println("Default validation");
    }
}
```

Implementation:

```java
class CardPayment implements Payment {

    @Override
    public void validate() {
        System.out.println("Card validation");
    }
}
```

Now:

```java
Payment payment = new CardPayment();

payment.validate();
```

Output:

```text
Card validation
```

The class implementation wins over the interface default.

---

# 29.3 Interface Default Method Is Polymorphic

Consider:

```java
interface Animal {

    default void eat() {
        System.out.println("Animal eats");
    }
}
```

```java
class Dog implements Animal {

    @Override
    public void eat() {
        System.out.println("Dog eats");
    }
}
```

Then:

```java
Animal animal = new Dog();

animal.eat();
```

Output:

```text
Dog eats
```

The interface reference participates in normal runtime dispatch.

---

# 30. Static Methods in Interfaces

Interfaces can contain static methods.

Example:

```java
interface Payment {

    static void validateAmount(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }
    }
}
```

Call:

```java
Payment.validateAmount(100);
```

---

# 30.1 Interface Static Methods Are Not Inherited

Consider:

```java
interface Payment {

    static void validate() {
        System.out.println("Payment");
    }
}
```

Implementation:

```java
class CardPayment implements Payment {
}
```

This is not valid:

```java
CardPayment.validate();
```

The static method belongs to the interface:

```java
Payment.validate();
```

---

# 30.2 Why?

Static methods are associated with the type that declares them.

Therefore:

```text
Payment.validate()
```

is different from:

```text
CardPayment.validate()
```

---

# 31. Private Methods in Interfaces

Java also allows private methods inside interfaces.

Example:

```java
interface Payment {

    default void process() {
        validate();
        execute();
    }

    private void validate() {
        System.out.println("Validating");
    }

    private void execute() {
        System.out.println("Executing");
    }
}
```

Private interface methods are useful for sharing implementation logic between default methods.

---

# 31.1 Why Private Interface Methods?

Without private methods, multiple default methods might duplicate implementation logic.

Example:

```java
interface Payment {

    default void pay() {
        validate();
        // ...
    }

    default void refund() {
        validate();
        // ...
    }

    private void validate() {
        System.out.println("Validation");
    }
}
```

This improves code reuse inside the interface.

---

# 32. Multiple Interface Inheritance

A class can implement multiple interfaces.

```java
interface A {

    void methodA();
}
```

```java
interface B {

    void methodB();
}
```

```java
class C implements A, B {

    @Override
    public void methodA() {
        System.out.println("A");
    }

    @Override
    public void methodB() {
        System.out.println("B");
    }
}
```

Usage:

```java
A a = new C();
B b = new C();

a.methodA();
b.methodB();
```

This is interface-based polymorphism.

---

# 33. Diamond Problem

Multiple inheritance of implementation can create ambiguity.

Consider the conceptual structure:

```text
        A
       / \
      B   C
       \ /
        D
```

Suppose:

```java
interface A {

    default void show() {
        System.out.println("A");
    }
}
```

Then:

```java
interface B extends A {
}
```

and:

```java
interface C extends A {
}
```

Then:

```java
class D implements B, C {
}
```

There is no ambiguity here because both `B` and `C` inherit the same default implementation from `A`.

But ambiguity occurs when both interfaces provide different implementations.

---

# 34. Default Method Conflict

Consider:

```java
interface A {

    default void show() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void show() {
        System.out.println("B");
    }
}
```

Now:

```java
class C implements A, B {
}
```

This does not compile.

Why?

Java cannot determine whether:

```text
A.show()
```

or:

```text
B.show()
```

should execute.

---

# 34.1 Resolving the Conflict

The class must explicitly override the method.

```java
class C implements A, B {

    @Override
    public void show() {
        System.out.println("C");
    }
}
```

Now:

```java
A a = new C();
B b = new C();

a.show();
b.show();
```

Both execute:

```text
C
C
```

---

# 34.2 Explicitly Selecting an Interface Default

Java allows:

```java
interface A {

    default void show() {
        System.out.println("A");
    }
}
```

```java
interface B {

    default void show() {
        System.out.println("B");
    }
}
```

Class:

```java
class C implements A, B {

    @Override
    public void show() {
        A.super.show();
    }
}
```

Now:

```java
C c = new C();

c.show();
```

Output:

```text
A
```

---

# 34.3 Important Syntax

The syntax is:

```java
InterfaceName.super.method();
```

Example:

```java
A.super.show();
```

You cannot write:

```java
super.show();
```

to choose between unrelated interface defaults.

---

# 35. Interface Default Method Resolution Rules

A useful simplified hierarchy is:

```text
Class implementation
       ↓
More specific interface default
       ↓
Less specific interface default
       ↓
Abstract method requiring implementation
```

---

# 35.1 Class Wins Over Interface

Consider:

```java
class Parent {

    public void show() {
        System.out.println("Parent");
    }
}
```

```java
interface A {

    default void show() {
        System.out.println("A");
    }
}
```

```java
class Child extends Parent implements A {
}
```

Now:

```java
A a = new Child();

a.show();
```

Output:

```text
Parent
```

The class method wins.

---

# 35.2 More Specific Interface Wins

Consider:

```java
interface A {

    default void show() {
        System.out.println("A");
    }
}
```

```java
interface B extends A {

    @Override
    default void show() {
        System.out.println("B");
    }
}
```

Then:

```java
class C implements B {
}
```

Calling:

```java
C c = new C();

c.show();
```

Output:

```text
B
```

`B` is more specific than `A`.

---

# 36. Interface Reference and Default Methods

Consider:

```java
interface A {

    default void show() {
        System.out.println("A");
    }
}
```

```java
class B implements A {

    @Override
    public void show() {
        System.out.println("B");
    }
}
```

Now:

```java
A a = new B();

a.show();
```

Output:

```text
B
```

Again, the runtime object determines the implementation when a class overrides the interface method.

---

# 37. Generic Polymorphism

Polymorphism is not limited to inheritance.

Generics provide another form of abstraction.

Consider:

```java
class Box<T> {

    private T value;

    void set(T value) {
        this.value = value;
    }

    T get() {
        return value;
    }
}
```

Usage:

```java
Box<String> stringBox = new Box<>();

stringBox.set("Hello");

String value = stringBox.get();
```

And:

```java
Box<Integer> integerBox = new Box<>();

integerBox.set(100);

Integer value = integerBox.get();
```

The same generic class works with multiple types.

---

# 37.1 Generic Abstraction

The class:

```java
Box<T>
```

does not commit to one concrete type.

Instead:

```text
T
↓
type parameter
```

can become:

```text
String
Integer
Long
User
Order
Payment
```

etc.

---

# 37.2 Generic Method

Java also supports generic methods.

```java
class Utils {

    static <T> T identity(T value) {
        return value;
    }
}
```

Usage:

```java
String name = Utils.identity("Pintu");

Integer number = Utils.identity(100);
```

The method works with different types.

---

# 38. Invariance of Java Generics

This is a very important concept.

Given:

```java
class Animal {
}
```

and:

```java
class Dog extends Animal {
}
```

you might expect:

```java
List<Dog>
```

to be a subtype of:

```java
List<Animal>
```

But it is not.

This is invalid:

```java
List<Animal> animals = new ArrayList<Dog>();
```

---

# 38.1 Why?

Suppose Java allowed:

```java
List<Animal> animals = new ArrayList<Dog>();
```

Then we could do:

```java
animals.add(new Cat());
```

But the actual list is:

```text
List<Dog>
```

Now a `Cat` would have been inserted into a list that should contain only `Dog`.

Therefore Java generics are invariant.

---

# 38.2 Invariance Rule

If:

```text
Dog extends Animal
```

it does not imply:

```text
List<Dog> extends List<Animal>
```

Instead:

```text
List<Dog>
```

and:

```text
List<Animal>
```

are unrelated parameterized types for assignment purposes.

---

# 39. Wildcard Polymorphism

Wildcards provide controlled flexibility.

Example:

```java
List<? extends Animal>
```

This means:

> A list of some unknown subtype of `Animal`.

It could be:

```text
List<Dog>
List<Cat>
List<Animal>
```

depending on the actual object.

---

# 39.1 Upper-Bounded Wildcard

```java
List<? extends Animal>
```

means:

```text
Some unknown type T
where T extends Animal
```

---

# 39.2 Reading from `extends`

Example:

```java
void printAnimals(List<? extends Animal> animals) {

    for (Animal animal : animals) {
        animal.eat();
    }
}
```

This works with:

```java
List<Dog>
```

and:

```java
List<Cat>
```

because every element is guaranteed to be at least an `Animal`.

---

# 39.3 Why Can't We Add?

Given:

```java
List<? extends Animal> animals;
```

we cannot safely do:

```java
animals.add(new Dog());
```

Why?

The actual list could be:

```text
List<Cat>
```

Adding a `Dog` would be unsafe.

Therefore adding arbitrary `Animal` subtypes is prohibited.

---

# 40. Lower-Bounded Wildcards

A lower-bounded wildcard looks like:

```java
List<? super Dog>
```

This means:

> A list of some type that is `Dog` or a superclass of `Dog`.

Possible types include:

```text
List<Dog>
List<Animal>
List<Object>
```

---

# 40.1 Adding to `super`

Consider:

```java
void addDogs(List<? super Dog> dogs) {

    dogs.add(new Dog());
}
```

This is safe.

Why?

Whatever the actual list type is:

```text
Dog
Animal
Object
```

a `Dog` can legally be stored in it.

---

# 40.2 Reading from `super`

Suppose:

```java
List<? super Dog> dogs;
```

When retrieving:

```java
Object value = dogs.get(0);
```

the safe type is:

```text
Object
```

because the actual list might be:

```text
List<Object>
```

or:

```text
List<Animal>
```

or:

```text
List<Dog>
```

The compiler cannot assume the result is specifically a `Dog`.

---

# 41. PECS

A famous Java generics rule is:

> **PECS — Producer Extends, Consumer Super**

---

## 41.1 Producer

If a collection produces values for you to read:

```java
List<? extends Animal>
```

Use `extends`.

Example:

```java
void process(List<? extends Animal> animals) {

    for (Animal animal : animals) {
        animal.eat();
    }
}
```

The collection is a producer.

---

## 41.2 Consumer

If a collection consumes values:

```java
List<? super Dog>
```

Use `super`.

Example:

```java
void addDogs(List<? super Dog> animals) {

    animals.add(new Dog());
}
```

The collection is a consumer.

---

# 41.3 PECS Cheat Sheet

```text
Reading / Producer
        ↓
? extends T

Writing / Consumer
        ↓
? super T
```

Remember:

```text
Producer → Extends
Consumer → Super
```

---

# 42. Bounded Type Parameters

Instead of:

```java
<T>
```

we can constrain a type parameter.

Example:

```java
<T extends Number>
```

This means:

```text
T must be Number or a subclass of Number
```

---

# 42.1 Example

```java
class Calculator {

    static <T extends Number> double doubleValue(T value) {
        return value.doubleValue() * 2;
    }
}
```

Valid:

```java
Calculator.doubleValue(10);
Calculator.doubleValue(10.5);
```

because:

```text
Integer extends Number
Double extends Number
```

---

# 42.2 Multiple Bounds

Java supports multiple bounds.

Example:

```java
<T extends Number & Comparable<T>>
```

The first bound must be a class if a class is present.

Additional bounds can be interfaces.

Example:

```java
static <T extends Number & Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

---

# 42.3 Why Bounded Generics Matter for Polymorphism

Bounds allow generic code to operate against an abstraction while still guaranteeing specific capabilities.

Example:

```java
<T extends Payment>
```

means:

```text
T is some subtype of Payment
```

The generic method can safely use the `Payment` contract.

---

# 43. Type Erasure

One of the most important advanced Java concepts is **type erasure**.

Java generics are primarily a compile-time feature.

At runtime, generic type parameters are largely erased.

For example:

```java
List<String>
```

and:

```java
List<Integer>
```

are both represented by:

```text
List
```

at runtime.

---

# 43.1 Example

```java
List<String> names = new ArrayList<>();

List<Integer> numbers = new ArrayList<>();
```

At runtime:

```java
names.getClass() == numbers.getClass()
```

is:

```text
true
```

because both are instances of:

```text
java.util.ArrayList
```

---

# 43.2 Why Does Java Erase Generics?

Java generics were designed with backward compatibility in mind.

Existing pre-generics Java bytecode needed to continue working.

Therefore Java uses type erasure rather than creating a separate runtime class for every generic parameterization.

---

# 43.3 What Does Erasure Do?

For an unbounded type parameter:

```java
<T>
```

the erased type is generally:

```text
Object
```

For:

```java
<T extends Number>
```

the erased type is generally:

```text
Number
```

The compiler inserts casts where necessary.

---

# 43.4 Example

Source:

```java
class Box<T> {

    private T value;

    void set(T value) {
        this.value = value;
    }

    T get() {
        return value;
    }
}
```

Conceptually, after erasure it resembles:

```java
class Box {

    private Object value;

    void set(Object value) {
        this.value = value;
    }

    Object get() {
        return value;
    }
}
```

The exact generated bytecode should be inspected with tools such as:

```text
javap -c -v
```

rather than assuming the source-level transformation is literally identical.

---

# 44. Type Erasure and Cast Insertion

Consider:

```java
Box<String> box = new Box<>();

box.set("Hello");

String value = box.get();
```

Conceptually, the compiler handles the generic return as an `Object` at the erased level and inserts the necessary cast at the call site.

Conceptually:

```java
String value = (String) box.get();
```

This is why generic type safety is primarily enforced by the compiler.

---

# 45. Generic Types Are Not Reified

Java generic type parameters are generally not reified.

For example, this is invalid:

```java
if (value instanceof List<String>) {
}
```

You cannot directly perform a runtime check against a parameterized type like:

```text
List<String>
```

because the `String` parameter is not available in the same way at runtime.

You can check:

```java
if (value instanceof List<?>) {
}
```

because `List<?>` is reifiable.

---

# 45.1 Reifiable Types

Examples of reifiable types include:

```text
String
Object
List<?>
List
int
String[]
```

Non-reifiable examples include:

```text
List<String>
List<Integer>
List<? extends Number>
```

---

# 46. Raw Types

A raw type is a generic type used without specifying its type parameter.

Example:

```java
List list = new ArrayList();
```

instead of:

```java
List<String> list = new ArrayList<>();
```

Raw types exist mainly for backward compatibility.

They should generally be avoided in new code.

---

# 46.1 Raw Type Problem

```java
List list = new ArrayList();

list.add("Hello");
list.add(100);
```

Now:

```java
String value = (String) list.get(1);
```

causes:

```text
ClassCastException
```

Generics prevent this kind of error at compile time.

---

# 46.2 Prefer Parameterized Types

Prefer:

```java
List<String> names = new ArrayList<>();
```

Now:

```java
names.add("Pintu");
```

is valid.

But:

```java
names.add(100);
```

does not compile.

---

# 47. Generic Method Overriding

Generics and overriding can interact in subtle ways.

Consider:

```java
class Parent<T> {

    T getValue() {
        return null;
    }
}
```

Child:

```java
class Child extends Parent<String> {

    @Override
    String getValue() {
        return "Hello";
    }
}
```

At source level, this looks straightforward.

But after type erasure, the parent method effectively resembles:

```java
Object getValue()
```

while the child method returns:

```java
String getValue()
```

This creates an important JVM-level problem.

The JVM needs a way to preserve overriding behavior after erasure.

This is where **bridge methods** enter the picture.

---

# 48. Bridge Methods

A bridge method is a compiler-generated synthetic method used to preserve polymorphism after generic type erasure.

This is one of the most important advanced Java interview topics.

---

# 48.1 Example

Consider:

```java
class Parent<T> {

    T getValue() {
        return null;
    }
}
```

Child:

```java
class Child extends Parent<String> {

    @Override
    String getValue() {
        return "Hello";
    }
}
```

At source level:

```text
Parent<T>.getValue()
        ↓
Child.getValue()
```

But after erasure:

```text
Parent.getValue()
    ↓
Object getValue()
```

while:

```text
Child.getValue()
    ↓
String getValue()
```

The JVM method descriptors differ.

---

# 48.2 Why Is a Bridge Method Needed?

Suppose:

```java
Parent<String> parent = new Child();

Object value = parent.getValue();
```

The invocation is based on the erased parent method:

```text
Object getValue()
```

But the actual implementation in `Child` is:

```text
String getValue()
```

The compiler can generate a synthetic bridge method in `Child` conceptually like:

```java
Object getValue() {
    return getValue();
}
```

where the second call resolves to:

```java
String getValue()
```

The actual generated bridge is marked synthetic/bridge in bytecode.

---

# 48.3 Conceptual Child After Compilation

Conceptually:

```java
class Child extends Parent<String> {

    String getValue() {
        return "Hello";
    }

    // Compiler-generated bridge method
    Object getValue() {
        return getValue();
    }
}
```

This is conceptual only; Java source cannot contain two methods with the same name and parameter list differing only by return type.

The compiler-generated bridge exists at the bytecode level.

---

# 48.4 Inspecting Bridge Methods

You can inspect bytecode with:

```bash
javac Child.java
javap -c -v Child
```

Look for flags such as:

```text
ACC_BRIDGE
ACC_SYNTHETIC
```

---

# 48.5 Why Bridge Methods Matter

Bridge methods preserve:

```text
Inheritance
+
Generics
+
Type erasure
+
Polymorphism
```

without breaking existing JVM method dispatch rules.

---

# 49. Bridge Methods and Covariant Returns

Bridge methods can also appear because of covariant return types, not only generics.

Example:

```java
class Parent {

    Object getValue() {
        return new Object();
    }
}
```

Child:

```java
class Child extends Parent {

    @Override
    String getValue() {
        return "Hello";
    }
}
```

The JVM method descriptors include return types, so compiler-generated bridges can help preserve the overriding relationship where needed.

---

# 49.1 Important Distinction

At the Java source level:

```text
Method signature
=
name + parameter types
```

But at the JVM bytecode level, a method descriptor includes:

```text
parameter types + return type
```

This difference is important when studying bridge methods and bytecode.

---

# 50. Generic Polymorphism + Bridge Method Example

Consider:

```java
interface Converter<T> {

    T convert(T value);
}
```

Implementation:

```java
class StringConverter implements Converter<String> {

    @Override
    public String convert(String value) {
        return value.toUpperCase();
    }
}
```

Source-level view:

```text
Converter<String>
        ↓
StringConverter
        ↓
String convert(String)
```

After erasure, the interface method resembles:

```text
Object convert(Object)
```

The implementation method is:

```text
String convert(String)
```

A bridge method can connect these signatures so that interface-based polymorphism continues to work.

---

# 51. Interface Generic Polymorphism

Consider:

```java
interface Repository<T> {

    T findById(long id);
}
```

Implementation:

```java
class UserRepository implements Repository<User> {

    @Override
    public User findById(long id) {
        return new User();
    }
}
```

Usage:

```java
Repository<User> repository =
        new UserRepository();

User user = repository.findById(10);
```

This combines:

```text
Interface polymorphism
+
Generics
+
Type erasure
+
Potential bridge method generation
```

---

# 52. Heap Pollution

Heap pollution occurs when a variable of a parameterized type refers to an object that is not of the expected parameterized type.

A common source is raw types.

Example:

```java
List<String> names = new ArrayList<>();

List raw = names;

raw.add(100);
```

Now:

```java
String name = names.get(0);
```

can result in:

```text
ClassCastException
```

The compiler may issue an unchecked warning when the unsafe operation occurs.

---

# 52.1 Why Heap Pollution Is Dangerous

The generic declaration says:

```text
List<String>
```

but the actual list contains:

```text
Integer
```

The compiler's type assumptions have been violated.

---

# 52.2 Avoiding Heap Pollution

Prefer:

```java
List<String>
```

over:

```java
List
```

Avoid unchecked casts.

Be careful with:

```java
@SuppressWarnings("unchecked")
```

This annotation suppresses warnings; it does not make unsafe code safe.

---

# 53. Generic Arrays

Java does not allow:

```java
List<String>[] array = new List<String>[10];
```

because generic parameterized types are non-reifiable.

However:

```java
List<?>[] array = new List<?>[10];
```

is allowed because `List<?>` is reifiable.

---

# 54. Generic Class vs Generic Method

These are different concepts.

Generic class:

```java
class Box<T> {

    T value;
}
```

Generic method:

```java
class Utils {

    static <T> T identity(T value) {
        return value;
    }
}
```

A class does not need to be generic to contain a generic method.

---

# 55. Type Parameter vs Wildcard

These are often confused.

Type parameter:

```java
<T extends Animal>
```

defines a type variable.

Wildcard:

```java
? extends Animal
```

represents an unknown type.

---

# 55.1 Type Parameter Example

```java
static <T extends Animal> void process(T animal) {
    animal.eat();
}
```

Here:

```text
T
```

is a named type parameter.

---

# 55.2 Wildcard Example

```java
static void process(List<? extends Animal> animals) {
}
```

Here:

```text
?
```

represents an unknown subtype.

---

# 56. Generic Polymorphism vs Runtime Polymorphism

These concepts should not be confused.

### Runtime polymorphism

```java
Animal animal = new Dog();

animal.sound();
```

The JVM dynamically selects the implementation.

### Generic abstraction

```java
Box<String> box = new Box<>();
```

The generic type provides compile-time type safety.

Generics primarily operate through compile-time type checking and erasure rather than runtime subtype dispatch.

---

# 57. Polymorphism Through Composition

Polymorphism is often more powerful when combined with composition.

Example:

```java
interface PaymentGateway {

    void pay();
}
```

Implementation:

```java
class StripeGateway implements PaymentGateway {

    @Override
    public void pay() {
        System.out.println("Stripe");
    }
}
```

Another:

```java
class RazorpayGateway implements PaymentGateway {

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

    void process() {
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

The service uses polymorphism without inheritance between the service and gateway.

This pattern is extremely common in production systems.

---

# 58. Dependency Injection and Polymorphism

Dependency Injection often relies heavily on polymorphism.

Example:

```java
interface MessageQueue {

    void publish(String message);
}
```

Implementations:

```java
class KafkaMessageQueue implements MessageQueue {

    @Override
    public void publish(String message) {
        System.out.println("Kafka");
    }
}
```

```java
class SqsMessageQueue implements MessageQueue {

    @Override
    public void publish(String message) {
        System.out.println("SQS");
    }
}
```

Consumer:

```java
class OrderService {

    private final MessageQueue queue;

    OrderService(MessageQueue queue) {
        this.queue = queue;
    }

    void createOrder() {
        queue.publish("ORDER_CREATED");
    }
}
```

Now the same service can work with:

```text
KafkaMessageQueue
SqsMessageQueue
TestMessageQueue
MockMessageQueue
```

without changing the service implementation.

This is polymorphism applied to dependency inversion.

---

# 59. Polymorphism and Testing

Polymorphism makes testing easier.

Suppose:

```java
interface PaymentGateway {

    PaymentResponse pay(PaymentRequest request);
}
```

Production:

```java
class RealPaymentGateway implements PaymentGateway {
}
```

Testing:

```java
class FakePaymentGateway implements PaymentGateway {

    @Override
    public PaymentResponse pay(PaymentRequest request) {
        return PaymentResponse.success();
    }
}
```

Now:

```java
PaymentService service =
        new PaymentService(
                new FakePaymentGateway()
        );
```

The production service can be tested without contacting the real external payment system.

---

# 60. Common Advanced Interview Questions

## Question 1

Why is:

```java
List<Dog>
```

not a subtype of:

```java
List<Animal>
```

?

### Answer

Because Java generics are invariant.

Allowing that relationship would make it possible to insert an arbitrary `Animal`, such as a `Cat`, into a `List<Dog>`.

---

## Question 2

What does:

```java
List<? extends Animal>
```

mean?

### Answer

A list of some unknown type that is `Animal` or a subtype of `Animal`.

---

## Question 3

What does:

```java
List<? super Dog>
```

mean?

### Answer

A list whose element type is `Dog` or a superclass of `Dog`.

---

## Question 4

What does PECS mean?

### Answer

```text
Producer Extends
Consumer Super
```

---

## Question 5

Why does Java use type erasure?

### Answer

Primarily to preserve compatibility with Java's pre-generics type system and existing bytecode while providing generic type safety at compile time.

---

## Question 6

What is a bridge method?

### Answer

A compiler-generated synthetic method that preserves polymorphic behavior when generic type erasure or covariant returns create a mismatch between source-level method relationships and erased JVM method signatures.

---

## Question 7

How can you inspect bridge methods?

### Answer

Use:

```bash
javap -c -v ClassName
```

and look for:

```text
ACC_BRIDGE
ACC_SYNTHETIC
```

---

## Question 8

Why can't we write:

```java
new List<String>[10]
```

?

### Answer

Because `List<String>` is non-reifiable and allowing generic arrays would create type-safety problems at runtime.

---

## Question 9

Why can we write:

```java
List<?>[] array = new List<?>[10];
```

?

### Answer

Because `List<?>` is reifiable.

---

## Question 10

Why are default interface methods important?

### Answer

They allow interfaces to evolve by adding behavior without necessarily forcing every existing implementation to provide a new implementation.

---

# 61. Part 3 Cheat Sheet

```text
Abstract Class
    ↓
Shared state + shared behavior + abstraction

Interface
    ↓
Contract + capability

default method
    ↓
Interface-provided implementation

static interface method
    ↓
Belongs to interface; not inherited

private interface method
    ↓
Internal helper for interface implementation

Multiple interfaces
    ↓
Supported

Default conflict
    ↓
Implementing class must resolve it

Class method vs interface default
    ↓
Class wins

More specific interface default
    ↓
More specific interface wins

Generics
    ↓
Compile-time type abstraction

List<Dog>
    ↓
NOT a subtype of List<Animal>

? extends Animal
    ↓
Producer / read

? super Dog
    ↓
Consumer / write

PECS
    ↓
Producer Extends
Consumer Super

Type Erasure
    ↓
Generic type information largely removed at runtime

Raw Type
    ↓
Avoid in new code

Bridge Method
    ↓
Preserves polymorphism after erasure

Heap Pollution
    ↓
Generic type safety violated at runtime
```

---

# 62. Part 3 — Key Mental Model

At this point, Java polymorphism can be viewed at several layers:

```text
                    POLYMORPHISM
                         │
       ┌─────────────────┼──────────────────┐
       │                 │                  │
       ▼                 ▼                  ▼
   Overloading      Overriding         Interfaces
       │                 │                  │
   Compile Time      Runtime            Runtime
                         │
                         ▼
                 Dynamic Dispatch
                         │
                         ▼
                   JVM Dispatch
                         │
                         ▼
              invokevirtual / interface
                         │
                         ▼
                  JVM Data Structures
                         │
                         ▼
                     vtable
```

And generics introduce another dimension:

```text
Generics
   │
   ├── Type Parameters
   ├── Wildcards
   ├── Bounds
   ├── PECS
   ├── Type Erasure
   └── Bridge Methods
```

The key insight is:

> **Java source-level polymorphism and JVM-level polymorphism are related but not identical concepts.**

At the source level:

```java
Payment payment = new CardPayment();

payment.pay();
```

looks simple.

But underneath, Java must preserve the relationship between:

```text
Interface contract
        ↓
Generic types if present
        ↓
Erased method signatures
        ↓
Compiler-generated bridge methods if needed
        ↓
JVM method dispatch
        ↓
Actual implementation
```

That JVM dispatch mechanism is the subject of the next part.

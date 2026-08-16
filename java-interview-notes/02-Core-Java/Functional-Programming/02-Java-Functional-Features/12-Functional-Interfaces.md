# Functional Interfaces

## 1. Overview

A **functional interface** is an interface that contains exactly **one abstract method**.

Functional interfaces are the foundation of Java's functional programming features because they provide a target type for:

* Lambda expressions
* Method references
* Constructor references

Java provides many built-in functional interfaces in `java.util.function`, while developers can also create custom functional interfaces.

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

A lambda expression can implement it:

```java
Calculator addition = (a, b) -> a + b;

System.out.println(addition.calculate(10, 20));
```

Output:

```text
30
```

---

## 2. Why Do Functional Interfaces Exist?

Before Java 8, passing behavior as a method argument usually required an anonymous class.

```java
Runnable task = new Runnable() {
    @Override
    public void run() {
        System.out.println("Running...");
    }
};
```

Java 8 introduced lambda expressions:

```java
Runnable task = () -> System.out.println("Running...");
```

But a lambda needs a **target type**.

This is where functional interfaces come in.

```text
Lambda Expression
       ↓
Needs a target type
       ↓
Functional Interface
       ↓
Single Abstract Method
```

Therefore:

> A functional interface provides the type that a lambda expression can implement.

---

## 3. Core Concept

A functional interface has:

```text
Exactly one abstract method
```

For example:

```java
@FunctionalInterface
interface Printer {
    void print(String message);
}
```

The lambda:

```java
Printer printer = message -> System.out.println(message);
```

implements the single abstract method:

```java
void print(String message);
```

### Important

A functional interface may still contain:

* `default` methods
* `static` methods
* methods inherited from `Object`

It is the number of **abstract methods** that matters.

---

## 4. `@FunctionalInterface`

Java provides the `@FunctionalInterface` annotation to explicitly declare that an interface is intended to be functional.

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

The compiler verifies the functional-interface constraint.

For example:

```java
@FunctionalInterface
interface InvalidInterface {

    void methodOne();

    void methodTwo();
}
```

This produces a compilation error because there are two abstract methods.

### Why use the annotation?

It provides:

1. Compiler validation
2. Better documentation
3. Protection against accidentally adding another abstract method
4. Clear developer intent

---

## 5. Functional Interface Rules

A functional interface must have exactly one abstract method.

### Valid

```java
@FunctionalInterface
interface Printer {
    void print(String message);
}
```

### Valid with default method

```java
@FunctionalInterface
interface Printer {

    void print(String message);

    default void printTwice(String message) {
        print(message);
        print(message);
    }
}
```

### Valid with static method

```java
@FunctionalInterface
interface Printer {

    void print(String message);

    static void info() {
        System.out.println("Printer interface");
    }
}
```

### Invalid

```java
@FunctionalInterface
interface Printer {

    void print(String message);

    void printError(String message);
}
```

There are two abstract methods.

---

## 6. Syntax

A general functional interface looks like:

```java
@FunctionalInterface
interface InterfaceName {
    ReturnType methodName(ParameterType parameter);
}
```

Example:

```java
@FunctionalInterface
interface Validator {
    boolean validate(String value);
}
```

Using a lambda:

```java
Validator validator = value -> value != null && !value.isBlank();

System.out.println(validator.validate("Java"));
```

---

## 7. Functional Interfaces and Lambda Expressions

A lambda expression does not exist independently of a target type.

For example:

```java
x -> x * 2
```

does not tell Java whether `x` is an `int`, `long`, `double`, or some custom type.

The target type provides that information.

```java
Function<Integer, Integer> doubleValue = x -> x * 2;
```

Here:

```text
x -> x * 2
      ↓
Function<Integer, Integer>
```

The functional interface defines the method signature that the lambda must satisfy.

---

## 8. Java Examples

### Example 1: Simple Functional Interface

```java
@FunctionalInterface
interface Greeting {
    void greet(String name);
}

public class Main {

    public static void main(String[] args) {

        Greeting greeting =
                name -> System.out.println("Hello, " + name);

        greeting.greet("Pintu");
    }
}
```

---

### Example 2: Returning a Value

```java
@FunctionalInterface
interface Calculator {
    int add(int a, int b);
}

Calculator calculator = (a, b) -> a + b;

int result = calculator.add(10, 20);

System.out.println(result);
```

---

### Example 3: Passing Behavior to a Method

```java
@FunctionalInterface
interface Operation {
    int apply(int a, int b);
}
```

A method can accept the interface:

```java
static int calculate(int a, int b, Operation operation) {
    return operation.apply(a, b);
}
```

Now different behavior can be supplied:

```java
int sum = calculate(10, 20, (a, b) -> a + b);

int product = calculate(10, 20, (a, b) -> a * b);
```

This is an important functional-programming pattern:

```text
Data + Behavior
      ↓
Method accepts behavior as parameter
      ↓
Different implementations can be supplied
```

---

## 9. How It Works

Consider:

```java
Function<Integer, Integer> square = x -> x * x;
```

Conceptually:

```text
Function<Integer, Integer>
        │
        └── functional interface
                │
                └── apply(Integer)
                         ↑
                         │
                  lambda implementation
                         │
                    x -> x * x
```

The interface defines the contract:

```java
R apply(T t);
```

The lambda provides the implementation:

```java
x -> x * x
```

Therefore:

```java
square.apply(5);
```

executes the lambda implementation.

---

## 10. Functional Interface vs Normal Interface

### Normal Interface

```java
interface PaymentService {

    void processPayment();

    void refundPayment();
}
```

It has multiple abstract methods.

It cannot directly be represented by a lambda.

### Functional Interface

```java
@FunctionalInterface
interface PaymentProcessor {
    void process();
}
```

It has exactly one abstract method.

Therefore:

```java
PaymentProcessor processor =
        () -> System.out.println("Processing payment");
```

---

## 11. Default and Static Methods

Functional interfaces can contain additional methods as long as they do not introduce additional abstract methods.

```java
@FunctionalInterface
interface Logger {

    void log(String message);

    default void logError(String message) {
        log("ERROR: " + message);
    }

    static Logger consoleLogger() {
        return System.out::println;
    }
}
```

The interface remains functional because there is still only one abstract method:

```java
void log(String message);
```

---

## 12. Inherited Methods from `Object`

Methods that correspond to public methods from `java.lang.Object` do not break the functional-interface rule.

For example:

```java
@FunctionalInterface
interface Processor {

    void process();

    boolean equals(Object obj);
}
```

This can still qualify because `equals(Object)` corresponds to a method from `Object`.

The important interview point is:

> The functional-interface rule is about abstract methods after considering inheritance and `Object` methods, not simply counting every method declaration.

---

## 13. Built-in Functional Interfaces

Java provides standard functional interfaces in:

```java
java.util.function
```

The most important ones are:

| Interface           | Abstract Method     | Purpose                    |
| ------------------- | ------------------- | -------------------------- |
| `Predicate<T>`      | `boolean test(T)`   | Test a condition           |
| `Function<T,R>`     | `R apply(T)`        | Transform a value          |
| `Consumer<T>`       | `void accept(T)`    | Consume a value            |
| `Supplier<T>`       | `T get()`           | Produce a value            |
| `UnaryOperator<T>`  | `T apply(T)`        | Same type → same type      |
| `BinaryOperator<T>` | `T apply(T,T)`      | Two same types → same type |
| `BiFunction<T,U,R>` | `R apply(T,U)`      | Two inputs → result        |
| `BiPredicate<T,U>`  | `boolean test(T,U)` | Two inputs → boolean       |
| `BiConsumer<T,U>`   | `void accept(T,U)`  | Consume two values         |

These should be studied separately in:

```text
13-Built-in-Functional-Interfaces.md
```

---

## 14. Custom Functional Interfaces

Create a custom functional interface when the behavior has domain-specific meaning.

Example:

```java
@FunctionalInterface
interface PaymentValidator {
    boolean validate(Payment payment);
}
```

Usage:

```java
PaymentValidator validator =
        payment -> payment.getAmount() > 0;
```

This can make domain code more expressive than using a generic `Predicate<Payment>` everywhere.

---

## 15. When Should You Create a Custom Functional Interface?

Prefer a custom interface when:

* The concept has meaningful domain semantics.
* The method name improves readability.
* The interface may evolve with domain-specific default behavior.
* Generic interfaces such as `Function` or `Predicate` would make the code unclear.

Example:

```java
PaymentValidator validator =
        payment -> payment.getAmount() > 0;
```

is often clearer than:

```java
Predicate<Payment> validator =
        payment -> payment.getAmount() > 0;
```

when the business concept is specifically a payment validator.

---

## 16. Functional Interfaces and Method References

Functional interfaces can also receive method references.

```java
@FunctionalInterface
interface Printer {
    void print(String message);
}
```

Instead of:

```java
Printer printer =
        message -> System.out.println(message);
```

we can use:

```java
Printer printer =
        System.out::println;
```

Both provide an implementation of:

```java
void print(String message);
```

---

## 17. Functional Interfaces and Method Overloading

Lambda expressions can create ambiguity when overloaded methods accept different functional interfaces.

Example:

```java
interface StringProcessor {
    void process(String value);
}

interface IntegerProcessor {
    void process(Integer value);
}
```

If overloaded methods accept these interfaces, a lambda may become ambiguous depending on the signatures.

This is an important reminder:

> Lambda expressions are resolved using the target type, so overloaded APIs involving multiple functional interfaces can sometimes become difficult for the compiler and for humans to read.

Good API design should avoid unnecessary ambiguity.

---

## 18. Internal Details

A lambda expression is not simply equivalent to creating a traditional anonymous inner class.

For example:

```java
Runnable task = () -> System.out.println("Hello");
```

The JVM uses the `invokedynamic` mechanism to support lambda creation.

Conceptually:

```text
Lambda Expression
       ↓
Compiler
       ↓
invokedynamic
       ↓
JVM runtime linkage
       ↓
Functional interface implementation
```

This allows the JVM more flexibility in how lambda implementations are represented and optimized.

For interview purposes, remember:

> Java lambdas are implemented using `invokedynamic`, rather than requiring the compiler to generate a traditional anonymous-inner-class object in the same way as pre-Java-8 anonymous classes.

---

## 19. Important Rules

### Rule 1: Exactly one abstract method

```java
@FunctionalInterface
interface Task {
    void execute();
}
```

---

### Rule 2: Default methods are allowed

```java
default void log() {
}
```

They do not count as abstract methods.

---

### Rule 3: Static methods are allowed

```java
static void info() {
}
```

They do not count as abstract methods.

---

### Rule 4: `Object` methods do not normally break the contract

Methods such as:

```java
equals()
hashCode()
toString()
```

are inherited from `Object` and are treated specially.

---

### Rule 5: `@FunctionalInterface` is optional

This is valid:

```java
interface Task {
    void execute();
}
```

But this is preferred:

```java
@FunctionalInterface
interface Task {
    void execute();
}
```

The annotation provides compiler verification and communicates intent.

---

## 20. Common Mistakes

### Mistake 1: Thinking every interface is functional

```java
interface Service {
    void start();
    void stop();
}
```

This is not a functional interface because it has two abstract methods.

---

### Mistake 2: Counting default methods

```java
@FunctionalInterface
interface Service {

    void execute();

    default void log() {
    }
}
```

This is valid.

Only abstract methods matter.

---

### Mistake 3: Using a custom interface unnecessarily

Instead of:

```java
@FunctionalInterface
interface StringTransformer {
    String transform(String value);
}
```

sometimes this is sufficient:

```java
Function<String, String> transformer =
        String::toUpperCase;
```

Use the standard interface when it expresses the intent clearly.

---

### Mistake 4: Assuming lambda = functional interface

A lambda is an implementation of a functional interface's abstract method.

The lambda itself is not a standalone interface.

---

### Mistake 5: Ignoring target typing

This is valid:

```java
Function<Integer, Integer> f =
        x -> x * 2;
```

The compiler knows the type of `x` from the target type.

---

## 21. Best Practices

### 1. Use `@FunctionalInterface`

```java
@FunctionalInterface
interface Validator {
    boolean validate(String value);
}
```

---

### 2. Prefer standard interfaces when appropriate

Use:

```java
Predicate<User>
Function<User, String>
Consumer<User>
Supplier<User>
```

when they clearly represent the behavior.

---

### 3. Create domain-specific interfaces when they improve readability

```java
PaymentValidator
TransactionProcessor
RetryPolicy
PricingStrategy
```

can be more expressive than generic functional interfaces.

---

### 4. Keep functional interfaces small

A functional interface should represent one clear behavior.

---

### 5. Avoid ambiguous functional APIs

APIs with many overloaded methods accepting different functional interfaces can become difficult to use.

---

## 22. Performance Considerations

Functional interfaces themselves are lightweight abstractions, but performance depends on how they are used.

Consider:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

Potential considerations include:

* Lambda allocation/capture behavior
* Boxing and unboxing
* Method invocation overhead
* Stream pipeline overhead
* Object creation
* Primitive vs boxed functional interfaces

For example:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

uses boxed `Integer`.

For primitive-heavy workloads, specialized interfaces can avoid unnecessary boxing:

```java
IntUnaryOperator square =
        x -> x * x;
```

This distinction becomes more important in performance-sensitive code.

---

## 23. Thread-Safety and Concurrency

A functional interface does not automatically make code thread-safe.

Consider:

```java
@FunctionalInterface
interface Counter {
    void increment();
}
```

The implementation may capture mutable state:

```java
AtomicInteger counter = new AtomicInteger();

Counter increment =
        counter::incrementAndGet;
```

This can be safely used according to `AtomicInteger`'s concurrency guarantees.

But shared mutable state can still create problems:

```java
int[] counter = {0};

Runnable task = () -> counter[0]++;
```

The lambda itself does not make the operation atomic or thread-safe.

Important principle:

> Functional interfaces encourage passing behavior, but thread safety depends on the state accessed by that behavior.

---

## 24. Real-World Usage

Functional interfaces are heavily used throughout modern Java.

### Collection processing

```java
users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

`filter()` accepts a `Predicate`.

`map()` accepts a `Function`.

---

### Sorting

```java
users.sort(
        Comparator.comparing(User::getName)
);
```

`Comparator` is also a functional interface.

---

### Asynchronous programming

```java
CompletableFuture
        .supplyAsync(this::loadUser)
        .thenApply(this::transformUser)
        .thenAccept(this::sendResponse);
```

Functional interfaces are fundamental to the `CompletableFuture` API.

---

### Event handling

```java
button.onClick(event -> handleClick(event));
```

The callback is represented through a functional interface.

---

### Strategy pattern

Instead of creating many strategy classes:

```java
Function<Order, BigDecimal> pricingStrategy =
        order -> calculateDiscountedPrice(order);
```

behavior can be supplied dynamically.

---

## 25. Functional Interface vs Lambda vs Method Reference

These concepts are related but different.

```text
Functional Interface
        ↓
Defines the contract

Lambda Expression
        ↓
Provides an implementation

Method Reference
        ↓
Provides an existing method as implementation
```

Example:

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

Lambda:

```java
Calculator c =
        (a, b) -> a + b;
```

Method reference:

```java
Calculator c =
        Integer::sum;
```

---

## 26. Functional Interface vs Abstract Class

A functional interface:

```java
@FunctionalInterface
interface Processor {
    void process();
}
```

can be implemented with:

```java
Processor processor =
        () -> System.out.println("Processing");
```

An abstract class cannot be directly represented by a lambda:

```java
abstract class Processor {
    abstract void process();
}
```

Lambda expressions require a suitable functional-interface target type.

---

# 27. Interview Questions

## SDE-1

### Q1. What is a functional interface?

An interface with exactly one abstract method.

---

### Q2. What is `@FunctionalInterface`?

An annotation that tells the compiler that an interface is intended to be functional and should contain exactly one abstract method.

---

### Q3. Can a functional interface have default methods?

Yes.

```java
@FunctionalInterface
interface Test {
    void execute();

    default void log() {
    }
}
```

---

### Q4. Can a functional interface have static methods?

Yes.

---

### Q5. Can a lambda implement a normal interface with two abstract methods?

No.

A lambda requires a functional interface.

---

### Q6. Name some built-in functional interfaces.

Common examples:

```text
Predicate
Function
Consumer
Supplier
UnaryOperator
BinaryOperator
BiFunction
BiPredicate
BiConsumer
Comparator
Runnable
Callable
```

---

## SDE-2

### Q1. Why does Java need functional interfaces for lambdas?

Because Java is statically typed and a lambda requires a target type. The functional interface provides the method signature that the lambda implements.

---

### Q2. Can a functional interface contain multiple methods?

It can contain multiple methods if only one is abstract.

Default and static methods are allowed.

Methods corresponding to `Object` methods are also treated specially.

---

### Q3. What is target typing?

Target typing means the compiler determines the type of a lambda expression from the context in which it is used.

```java
Function<Integer, Integer> f =
        x -> x * 2;
```

The declared target type tells the compiler that `x` is an `Integer` and the lambda returns an `Integer`.

---

### Q4. What is the difference between a functional interface and a lambda?

A functional interface is a type/contract.

A lambda is an implementation of that contract.

---

### Q5. When would you create a custom functional interface instead of using `Function`?

When the custom interface provides meaningful domain semantics or a clearer API.

For example:

```java
@FunctionalInterface
interface RetryPolicy {
    boolean shouldRetry(Exception exception);
}
```

can be more expressive than:

```java
Function<Exception, Boolean>
```

---

### Q6. Are lambdas implemented as anonymous inner classes?

Not in the same way.

Modern Java uses `invokedynamic` and runtime linkage for lambda implementation.

---

## SDE-3

### Q1. How does `invokedynamic` relate to lambda expressions?

The compiler can translate a lambda expression into an `invokedynamic` call site. The JVM then links the lambda implementation dynamically, giving the runtime flexibility in how the lambda is represented and optimized.

---

### Q2. Why can functional interfaces help API design?

They allow APIs to accept behavior as a parameter.

Instead of hardcoding one behavior:

```java
processOrder(order);
```

an API can accept:

```java
processOrder(order, pricingStrategy);
```

This improves composability and can reduce unnecessary concrete strategy classes.

---

### Q3. Can functional interfaces eliminate all mutable state?

No.

They provide a mechanism for representing behavior. They do not automatically make captured state immutable or thread-safe.

---

### Q4. What performance issues can arise from functional programming in Java?

Potential concerns include:

* Boxing/unboxing
* Object allocation
* Lambda capture
* Stream overhead
* Excessive pipeline construction
* Poor parallelization
* Shared mutable state
* Garbage-collection pressure

The abstraction should be evaluated against the workload rather than assumed to be faster.

---

### Q5. Why are primitive functional interfaces useful?

They can avoid boxing.

Instead of:

```java
Function<Integer, Integer>
```

use:

```java
IntUnaryOperator
```

for primitive `int` operations where appropriate.

---

### Q6. Can a functional interface be used for dependency injection?

Yes.

For example:

```java
@FunctionalInterface
interface PaymentFeeCalculator {
    BigDecimal calculate(Payment payment);
}
```

A service can receive the behavior as a dependency:

```java
class PaymentService {

    private final PaymentFeeCalculator feeCalculator;

    PaymentService(PaymentFeeCalculator feeCalculator) {
        this.feeCalculator = feeCalculator;
    }
}
```

This is effectively a lightweight strategy abstraction.

---

# 28. Quick Revision

```text
Functional Interface
        ↓
Exactly one abstract method
        ↓
Can be implemented using lambda
        ↓
Can be implemented using method reference
```

### Remember

```text
@FunctionalInterface
```

is a compiler-checked declaration of intent.

### Common interfaces

```text
Predicate<T>
    T → boolean

Function<T, R>
    T → R

Consumer<T>
    T → void

Supplier<T>
    () → T

UnaryOperator<T>
    T → T

BinaryOperator<T>
    (T, T) → T
```

### Important distinction

```text
Functional Interface = Contract
Lambda              = Implementation
Method Reference     = Existing method as implementation
```

### Advanced point

```text
Lambda
  ↓
invokedynamic
  ↓
JVM runtime linkage
```

---

# 29. Key Takeaways

1. A functional interface has exactly one abstract method.
2. `@FunctionalInterface` allows the compiler to verify the contract.
3. Functional interfaces provide target types for lambda expressions.
4. Default and static methods do not count as abstract methods.
5. Java provides many functional interfaces through `java.util.function`.
6. Custom functional interfaces are useful when domain semantics improve readability.
7. Functional interfaces enable behavior to be passed as data.
8. Lambdas and method references are implementations of functional-interface contracts.
9. Functional interfaces do not automatically guarantee immutability or thread safety.
10. Primitive functional interfaces can reduce boxing overhead.
11. Java lambdas are supported using `invokedynamic`.
12. Functional interfaces are heavily used by Streams, `CompletableFuture`, `Comparator`, callbacks, and strategy-style APIs.

---

## 30. Related Topics

* [11 - Lambda Expressions](./11-Lambda-Expressions.md)
* [13 - Built-in Functional Interfaces](./13-Built-in-Functional-Interfaces.md)
* [14 - Method References](./14-Method-References.md)
* [15 - Constructor References](./15-Constructor-References.md)
* [16 - Closures and Variable Capture](./16-Closures-and-Variable-Capture.md)
* [17 - Stream API Fundamentals](./17-Stream-API-Fundamentals.md)
* [38 - Function Composition Patterns](./38-Function-Composition-Patterns.md)
* [39 - Functional Programming with Concurrency](./39-Functional-Programming-with-Concurrency.md)

# First-Class Functions

## 1. Overview

**First-class functions** are functions that can be treated like values.

A language supports first-class functions when functions can be:

* Assigned to variables
* Passed as arguments to other functions
* Returned from functions
* Stored in data structures
* Created dynamically
* Used as values in expressions

In functional programming, this allows functions to be composed, passed around, and reused as building blocks.

### Java Perspective

Java does **not** treat methods as first-class values in the same way as languages such as JavaScript, Python, or Scala.

Instead, Java provides first-class-like function behavior through:

* Lambda expressions
* Functional interfaces
* Method references
* Anonymous classes

For example:

```java
Function<Integer, Integer> square = x -> x * x;

System.out.println(square.apply(5)); // 25
```

Here, the lambda expression is represented as an object implementing `Function<Integer, Integer>`, allowing the behavior to be stored in a variable and passed around.

---

## 2. Why Do First-Class Functions Exist?

Traditional imperative programming primarily treats data as values:

```java
int x = 10;
String name = "Pintu";
```

Functions are usually defined separately:

```java
int square(int x) {
    return x * x;
}
```

Functional programming extends the idea of treating values as reusable entities to functions themselves.

Instead of only passing data:

```text
data → function → result
```

we can also pass behavior:

```text
data + behavior → function → result
```

This enables more flexible and composable APIs.

---

## 3. First-Class Functions vs Higher-Order Functions

These concepts are related but different.

### First-Class Function

Describes a **property of the language**.

A function is first-class if it can be treated like a value.

### Higher-Order Function

Describes a **function that operates on functions**.

A higher-order function can:

* Accept a function as an argument
* Return a function
* Or both

Example:

```java
static int applyOperation(
        int value,
        Function<Integer, Integer> operation) {

    return operation.apply(value);
}
```

Usage:

```java
int result = applyOperation(5, x -> x * x);

System.out.println(result); // 25
```

Here:

```text
Function<Integer, Integer>
        ↑
behavior passed as a value
        ↓
applyOperation()
```

### Key Distinction

```text
First-class function
    ↓
Functions can be treated as values

Higher-order function
    ↓
A function accepts/returns another function
```

A language can support higher-order programming using mechanisms that are not literally first-class functions.

---

## 4. First-Class Function Characteristics

A function is considered first-class when it can generally be used in the following ways.

### 4.1 Assign to a Variable

Conceptually:

```java
Function<Integer, Integer> square = x -> x * x;
```

The function behavior is assigned to `square`.

```java
System.out.println(square.apply(5));
```

Output:

```text
25
```

---

### 4.2 Pass as an Argument

```java
static int calculate(
        int value,
        Function<Integer, Integer> operation) {

    return operation.apply(value);
}
```

Usage:

```java
int result = calculate(10, x -> x * 2);
```

Result:

```text
20
```

The caller controls the behavior by supplying a function.

---

### 4.3 Return from Another Function

A function can produce another function.

```java
static Function<Integer, Integer> multiplier(int factor) {
    return value -> value * factor;
}
```

Usage:

```java
Function<Integer, Integer> doubleValue = multiplier(2);

System.out.println(doubleValue.apply(10)); // 20
```

This is an important concept because the returned function can capture state from its surrounding context.

---

### 4.4 Store in Data Structures

Functions can be stored inside collections through functional interfaces.

```java
List<Function<Integer, Integer>> operations = List.of(
        x -> x + 10,
        x -> x * 2,
        x -> x * x
);
```

Usage:

```java
for (Function<Integer, Integer> operation : operations) {
    System.out.println(operation.apply(5));
}
```

Output:

```text
15
10
25
```

This allows behavior itself to become configurable data.

---

## 5. First-Class Functions in Java

Java uses functional interfaces to represent function-like behavior.

A functional interface contains exactly one abstract method.

Example:

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

A lambda can implement it:

```java
Calculator addition = (a, b) -> a + b;

System.out.println(addition.calculate(10, 20));
```

Output:

```text
30
```

The lambda provides the behavior while the functional interface provides the type.

---

## 6. Lambda Expressions as Function Values

Lambda expressions provide a concise way to represent behavior.

```java
x -> x * x
```

The lambda itself does not have an independent named type.

Its target type comes from the context:

```java
Function<Integer, Integer> square = x -> x * x;
```

The compiler understands that the lambda must implement:

```java
Function<Integer, Integer>
```

whose abstract method is:

```java
R apply(T t);
```

Therefore:

```java
x -> x * x
```

becomes behavior compatible with:

```java
Function<Integer, Integer>
```

---

## 7. Passing Behavior Instead of Hard-Coding Behavior

Consider:

```java
static List<Integer> transform(
        List<Integer> numbers,
        Function<Integer, Integer> operation) {

    List<Integer> result = new ArrayList<>();

    for (Integer number : numbers) {
        result.add(operation.apply(number));
    }

    return result;
}
```

Now the same method can perform different transformations.

```java
List<Integer> numbers = List.of(1, 2, 3, 4);
```

Square:

```java
List<Integer> squares =
        transform(numbers, x -> x * x);
```

Double:

```java
List<Integer> doubled =
        transform(numbers, x -> x * 2);
```

Increment:

```java
List<Integer> incremented =
        transform(numbers, x -> x + 1);
```

The algorithm remains the same.

Only the behavior changes.

This is one of the major benefits of functional programming.

---

## 8. Behavior Parameterization

This technique is often called **behavior parameterization**.

Instead of writing separate methods:

```java
filterActiveUsers()
filterPremiumUsers()
filterInactiveUsers()
```

we can parameterize the condition:

```java
static List<User> filter(
        List<User> users,
        Predicate<User> condition) {

    return users.stream()
            .filter(condition)
            .toList();
}
```

Usage:

```java
List<User> activeUsers =
        filter(users, User::isActive);
```

Another condition:

```java
List<User> premiumUsers =
        filter(users, User::isPremium);
```

The filtering algorithm remains unchanged.

The behavior is supplied by the caller.

---

## 9. Returning Functions

Java allows methods to return functional interface instances.

Example:

```java
static Function<Integer, Integer> createMultiplier(int factor) {
    return value -> value * factor;
}
```

Usage:

```java
Function<Integer, Integer> multiplyByTwo =
        createMultiplier(2);

Function<Integer, Integer> multiplyByTen =
        createMultiplier(10);

System.out.println(multiplyByTwo.apply(5));  // 10
System.out.println(multiplyByTen.apply(5));  // 50
```

The returned function remembers the `factor` used when it was created.

This leads directly to the concept of **closures**.

---

## 10. Function Values and Closures

Consider:

```java
static Function<Integer, Integer> createMultiplier(int factor) {
    return value -> value * factor;
}
```

When:

```java
Function<Integer, Integer> multiplyByThree =
        createMultiplier(3);
```

the returned lambda captures:

```text
factor = 3
```

Conceptually:

```text
createMultiplier(3)
        ↓
┌───────────────────────┐
│ Function              │
│                       │
│ value → value * 3     │
└───────────────────────┘
```

This captured surrounding state is related to the concept of a **closure**.

Java's lambda variable capture has specific rules, particularly around local variables being final or effectively final.

Closures are covered in detail in:

```text
16-Closures-and-Variable-Capture.md
```

---

## 11. Function Composition

Once functions can be treated as values, they can be combined.

For example:

```java
Function<Integer, Integer> multiplyByTwo =
        x -> x * 2;

Function<Integer, Integer> addTen =
        x -> x + 10;
```

They can be composed:

```java
Function<Integer, Integer> composed =
        multiplyByTwo.andThen(addTen);
```

Then:

```java
System.out.println(composed.apply(5));
```

Execution:

```text
5
 ↓
multiplyByTwo
 ↓
10
 ↓
addTen
 ↓
20
```

This is a major foundation of functional programming.

---

## 12. Functions as Configuration

Functions can also be used to configure behavior.

For example:

```java
static List<User> sortUsers(
        List<User> users,
        Comparator<User> comparator) {

    return users.stream()
            .sorted(comparator)
            .toList();
}
```

Different sorting strategies can be supplied:

```java
sortUsers(users, Comparator.comparing(User::getName));
```

or:

```java
sortUsers(
        users,
        Comparator.comparing(User::getAge)
);
```

The method doesn't need to know the exact sorting rule.

---

## 13. Functions and Strategy Pattern

First-class function techniques can simplify certain uses of the Strategy Pattern.

Traditional approach:

```java
interface PaymentStrategy {
    void pay(double amount);
}
```

Different implementations:

```java
class CardPayment implements PaymentStrategy {
    @Override
    public void pay(double amount) {
        // card payment
    }
}
```

With functional interfaces, a simple strategy can sometimes be represented directly:

```java
Consumer<Double> paymentStrategy =
        amount -> processCardPayment(amount);
```

Then:

```java
paymentStrategy.accept(100.0);
```

This can reduce boilerplate when the strategy is small and stateless.

However, complex domain behavior may still benefit from a dedicated class.

---

## 14. First-Class Functions and Stream API

The Stream API heavily relies on passing behavior.

Example:

```java
List<String> names = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

Here:

```text
filter()
    ↓
Predicate<User>

map()
    ↓
Function<User, String>

toList()
    ↓
Terminal operation
```

The Stream API is therefore one of the most common places where Java developers use first-class-like function behavior.

---

## 15. Common Functional Interfaces

Java provides several standard functional interfaces.

| Interface           | Input | Output  | Typical Use          |
| ------------------- | ----- | ------- | -------------------- |
| `Function<T, R>`    | T     | R       | Transform            |
| `Predicate<T>`      | T     | boolean | Test                 |
| `Consumer<T>`       | T     | void    | Consume              |
| `Supplier<T>`       | none  | T       | Produce              |
| `UnaryOperator<T>`  | T     | T       | Transform same type  |
| `BinaryOperator<T>` | T, T  | T       | Combine same type    |
| `BiFunction<T,U,R>` | T, U  | R       | Transform two inputs |
| `BiPredicate<T,U>`  | T, U  | boolean | Test two inputs      |
| `BiConsumer<T,U>`   | T, U  | void    | Consume two inputs   |

Examples:

```java
Function<String, Integer> length =
        String::length;

Predicate<Integer> even =
        x -> x % 2 == 0;

Consumer<String> print =
        System.out::println;

Supplier<Double> random =
        Math::random;
```

---

## 16. First-Class Functions vs Objects

In Java, lambda expressions are integrated into an object-oriented type system.

For example:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

You can call:

```java
square.apply(5);
```

But Java does not allow arbitrary function types such as:

```text
(Integer) -> Integer
```

as a standalone language type.

Instead, the function behavior must have a target functional interface:

```java
Function<Integer, Integer>
```

This is an important distinction when comparing Java with languages designed more heavily around functional programming.

---

## 17. Java Does Not Have Pure First-Class Methods

Consider:

```java
static int square(int x) {
    return x * x;
}
```

You cannot directly write:

```java
Function<Integer, Integer> f = square;
```

Instead, use a method reference:

```java
Function<Integer, Integer> f =
        MyClass::square;
```

The method reference provides a function-like value compatible with the target functional interface.

---

## 18. Method References

Method references provide another way to represent behavior.

Lambda:

```java
x -> x.toUpperCase()
```

Method reference:

```java
String::toUpperCase
```

Another example:

```java
x -> System.out.println(x)
```

becomes:

```java
System.out::println
```

Method references are covered in detail in:

```text
14-Method-References.md
```

---

## 19. Benefits

### 19.1 Reusable Behavior

The same algorithm can work with different behavior.

### 19.2 Better Composition

Functions can be combined to create larger operations.

### 19.3 Reduced Boilerplate

Lambdas can replace small anonymous classes.

### 19.4 Better Abstraction

Implementation can depend on behavior rather than concrete strategies.

### 19.5 Useful for Data Processing

Streams heavily use function-like values.

### 19.6 Enables Declarative Code

Instead of describing every step of execution:

```java
for (User user : users) {
    if (user.isActive()) {
        ...
    }
}
```

we can express intent:

```java
users.stream()
        .filter(User::isActive)
        ...
```

---

## 20. Limitations in Java

Java's implementation is not identical to languages with native first-class functions.

Important limitations and differences include:

* Functions are represented through functional interfaces.
* Lambdas require a target type.
* Java methods are not standalone function values.
* Primitive types can lead to boxing with generic functional interfaces.
* Captured local variables must be final or effectively final.
* Excessive functional composition can reduce readability.
* Lambda-heavy code can make debugging more difficult.
* Side effects inside functional operations can make code harder to reason about.

---

## 21. Performance Considerations

First-class function usage does not automatically mean better performance.

Consider:

```java
numbers.stream()
        .map(x -> x * 2)
        .toList();
```

versus:

```java
List<Integer> result = new ArrayList<>();

for (int x : numbers) {
    result.add(x * 2);
}
```

The Stream version provides a different abstraction, but it may introduce overhead depending on the workload.

Important considerations include:

* Object allocation
* Boxing/unboxing
* Lambda invocation
* Stream pipeline overhead
* Collection size
* Sequential vs parallel execution
* HotSpot JIT optimizations
* Primitive streams

For performance-sensitive code, measure rather than assuming.

---

## 22. Common Mistakes

### Mistake 1: Confusing First-Class Functions with Higher-Order Functions

They are related but not identical.

```text
First-class function
→ property of the language

Higher-order function
→ function accepting/returning functions
```

---

### Mistake 2: Assuming Java Is a Pure Functional Language

Java supports functional programming but is not purely functional.

It allows:

```java
mutableState++;
```

and:

```java
list.add(value);
```

---

### Mistake 3: Using Lambdas Everywhere

Not every operation becomes clearer with a lambda.

Bad:

```java
doSomething(x -> {
    // 30 lines of complicated logic
});
```

A named method or class may be clearer.

---

### Mistake 4: Ignoring Side Effects

This:

```java
int[] total = {0};

numbers.forEach(x -> total[0] += x);
```

uses mutable external state.

Prefer transformations that avoid unnecessary shared mutation.

---

### Mistake 5: Ignoring Readability

Functional programming is a tool, not a goal.

Prefer:

```java
users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

over an unnecessarily complex chain that is difficult to understand.

---

## 23. Best Practices

### Prefer Named Functional Interfaces for Domain Concepts

Instead of:

```java
Function<Order, Boolean>
```

sometimes define:

```java
@FunctionalInterface
interface OrderValidator {
    boolean isValid(Order order);
}
```

This makes the domain intent clearer.

---

### Keep Lambdas Small

Good:

```java
x -> x * 2
```

Avoid putting large business logic inside lambdas.

---

### Prefer Pure Functions Where Practical

Pure functions are:

* Easier to test
* Easier to reason about
* Safer to reuse
* Easier to compose
* Better suited to concurrent execution

---

### Avoid Unnecessary Side Effects

Especially inside:

* `map`
* `filter`
* `reduce`
* Parallel streams

---

### Use Standard Functional Interfaces When They Express the Domain Clearly

Prefer:

```java
Predicate<User>
```

when the behavior genuinely represents a boolean condition.

Use a custom functional interface when domain semantics improve readability.

---

## 24. Real-World Applications

First-class function concepts appear throughout modern Java applications.

### Validation

```java
Predicate<User> validUser =
        user -> user.isActive() && user.isVerified();
```

### Transformation

```java
Function<User, UserDTO> mapper =
        UserMapper::toDTO;
```

### Sorting

```java
Comparator<User> byAge =
        Comparator.comparing(User::getAge);
```

### Event Handling

```java
Consumer<Event> handler =
        event -> processEvent(event);
```

### Lazy Value Creation

```java
Supplier<Connection> connectionSupplier =
        this::createConnection;
```

### Retry Policies

Behavior can be passed into a reusable retry mechanism:

```java
<T> T retry(
        Supplier<T> operation,
        int maxAttempts) {
    // retry logic
}
```

The retry algorithm remains generic while the operation is supplied by the caller.

---

## 25. First-Class Functions and Concurrency

First-class functions can help separate **what should execute** from **how execution is managed**.

For example:

```java
ExecutorService executor = Executors.newFixedThreadPool(4);

executor.submit(() -> processPayment());
```

The lambda represents the task to execute.

The executor manages:

* Thread allocation
* Scheduling
* Execution
* Lifecycle

This separation is important in concurrent systems.

However, functions containing shared mutable state can still introduce race conditions.

Therefore:

```text
First-class functions
        ↓
Behavior abstraction
        ↓
Does NOT automatically mean
thread safety
```

Functional programming becomes especially valuable for concurrency when combined with immutability and minimized shared mutable state.

---

## 26. Interview Questions

### SDE-1

1. What does first-class function mean?
2. Does Java support first-class functions?
3. How does Java represent function-like behavior?
4. What is a functional interface?
5. What is a lambda expression?
6. What is the difference between a lambda and a method?
7. What is a method reference?
8. What is a higher-order function?
9. Give an example of passing a function as an argument.
10. Can a function be returned from another function in Java?
11. What is `Function<T, R>`?
12. What is the difference between `Function`, `Predicate`, `Consumer`, and `Supplier`?

---

### SDE-2

1. What is the difference between first-class functions and higher-order functions?
2. How does Java implement lambda expressions?
3. Why does a lambda require a target type?
4. How does a lambda capture local variables?
5. What does "effectively final" mean?
6. How are lambdas related to functional interfaces?
7. When would you create a custom functional interface?
8. How does behavior parameterization improve code reuse?
9. How are first-class functions used by the Stream API?
10. How does function composition work in Java?
11. What is the difference between `compose()` and `andThen()`?
12. How can first-class functions simplify the Strategy Pattern?
13. What are the risks of using side effects inside lambdas?
14. Can lambda-heavy code negatively affect readability?
15. What performance overhead can functional programming introduce?

---

### SDE-3

1. Is Java truly a functional programming language? Why or why not?
2. How are lambdas represented and executed by the JVM?
3. What is the role of `invokedynamic` in lambda implementation?
4. How does lambda capture affect allocation and lifecycle?
5. How would you design a reusable functional API for a large codebase?
6. When should a functional interface be preferred over an abstract class?
7. When does functional composition become harder to maintain?
8. How does immutability make function-based designs safer for concurrency?
9. What problems can shared mutable state introduce into function-based APIs?
10. How would you design a retry framework using higher-order functions?
11. How would you design a generic validation pipeline using functions?
12. When would you deliberately choose imperative code over functional code?
13. How can excessive lambda usage affect debugging and observability?
14. How do boxing and unboxing affect function-oriented Java code?
15. How would you evaluate whether a functional abstraction actually improves production performance?

---

## 27. Quick Revision

```text
First-Class Function
        ↓
Function treated like a value
        ↓
Can be:
 ├── Assigned
 ├── Passed
 ├── Returned
 └── Stored
```

In Java:

```text
Lambda
   ↓
Functional Interface
   ↓
Function-like behavior
```

Common interfaces:

```text
Function<T, R>      → T → R
Predicate<T>        → T → boolean
Consumer<T>         → T → void
Supplier<T>         → () → T
UnaryOperator<T>    → T → T
BinaryOperator<T>   → (T, T) → T
```

Core distinction:

```text
First-class function
→ functions can be treated as values

Higher-order function
→ function accepts or returns functions
```

Most important idea:

> **First-class functions allow behavior to be treated as data, making behavior parameterization, composition, and reusable abstractions possible.**

---

## 28. Related Topics

* `03-Functional-Programming-Principles.md`
* `04-Pure-Functions.md`
* `05-Referential-Transparency.md`
* `06-Immutability.md`
* `07-Side-Effects.md`
* `09-Higher-Order-Functions.md`
* `10-Function-Composition.md`
* `11-Lambda-Expressions.md`
* `12-Functional-Interfaces.md`
* `14-Method-References.md`
* `16-Closures-and-Variable-Capture.md`
* `17-Stream-API-Fundamentals.md`
* `39-Functional-Programming-with-Concurrency.md`

---

## 29. One-Line Interview Definition

> **A first-class function is a function that can be treated like a value—assigned, passed as an argument, returned, or stored—and Java provides this capability primarily through functional interfaces, lambdas, and method references.**

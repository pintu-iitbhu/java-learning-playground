# Higher-Order Functions

## 1. Overview

A **Higher-Order Function (HOF)** is a function that does at least one of the following:

1. Accepts another function as an argument.
2. Returns another function as its result.

Higher-order functions are a fundamental concept in Functional Programming because they allow functions to be treated as **values** and composed into reusable behavior.

In Java, higher-order functions are implemented primarily using:

* Lambda expressions
* Functional interfaces
* Method references
* Function composition
* Stream API

Java does not have standalone function types in the same way as languages such as JavaScript or Python. Instead, Java represents functions using **functional interfaces**.

---

## 2. Why Do Higher-Order Functions Exist?

Without higher-order functions, behavior often has to be hard-coded.

For example:

```java
public List<Integer> filterEvenNumbers(List<Integer> numbers) {
    List<Integer> result = new ArrayList<>();

    for (Integer number : numbers) {
        if (number % 2 == 0) {
            result.add(number);
        }
    }

    return result;
}
```

If we also want to filter numbers greater than 10, we would need another method or duplicate the filtering logic.

With a higher-order function, the filtering behavior can be passed into a reusable method:

```java
public List<Integer> filter(
        List<Integer> numbers,
        Predicate<Integer> condition) {

    List<Integer> result = new ArrayList<>();

    for (Integer number : numbers) {
        if (condition.test(number)) {
            result.add(number);
        }
    }

    return result;
}
```

Now the behavior can be supplied by the caller:

```java
List<Integer> evenNumbers =
        filter(numbers, number -> number % 2 == 0);

List<Integer> greaterThanTen =
        filter(numbers, number -> number > 10);
```

The data-processing logic is reusable while the behavior is configurable.

---

## 3. Core Concept

A higher-order function operates on other functions.

There are two fundamental forms:

```text
Higher-Order Function
        │
        ├── Takes a function as input
        │
        └── Returns a function as output
```

### Function as Input

```java
public static int calculate(
        int value,
        Function<Integer, Integer> operation) {

    return operation.apply(value);
}
```

Usage:

```java
int result = calculate(5, x -> x * 2);

System.out.println(result); // 10
```

Here:

```java
x -> x * 2
```

is behavior passed into `calculate()`.

---

### Function as Output

A method can also return a function:

```java
public static Function<Integer, Integer> multiplier(int factor) {
    return value -> value * factor;
}
```

Usage:

```java
Function<Integer, Integer> doubleValue = multiplier(2);

System.out.println(doubleValue.apply(5)); // 10
```

The method `multiplier()` is a higher-order function because it returns a function.

---

## 4. Higher-Order Functions vs First-Class Functions

These concepts are related but not identical.

### First-Class Functions

First-class functions means functions can be treated like values.

They can be:

* Assigned to variables
* Passed as arguments
* Returned from methods
* Stored in data structures

Java approximates this behavior using functional interfaces.

```java
Function<Integer, Integer> square = x -> x * x;
```

---

### Higher-Order Functions

A higher-order function is a function that:

* Accepts another function, or
* Returns another function.

Example:

```java
public static int apply(
        int value,
        Function<Integer, Integer> function) {

    return function.apply(value);
}
```

### Relationship

```text
First-Class Functions
        ↓
Functions can be treated as values
        ↓
Higher-Order Functions
        ↓
Functions can be passed around and composed
```

---

## 5. Higher-Order Functions in Java

Java uses functional interfaces to represent functions.

Common functional interfaces include:

| Interface             | Purpose                                    |
| --------------------- | ------------------------------------------ |
| `Function<T, R>`      | Takes one argument and returns a result    |
| `BiFunction<T, U, R>` | Takes two arguments and returns a result   |
| `Predicate<T>`        | Takes an argument and returns `boolean`    |
| `Consumer<T>`         | Takes an argument and returns nothing      |
| `Supplier<T>`         | Takes no argument and supplies a value     |
| `UnaryOperator<T>`    | Takes and returns the same type            |
| `BinaryOperator<T>`   | Takes two values and returns the same type |

Example:

```java
Function<Integer, Integer> square = x -> x * x;

Predicate<Integer> isEven = x -> x % 2 == 0;

Consumer<String> printer = System.out::println;

Supplier<Double> randomNumber = Math::random;
```

These functions can then be passed to other methods.

---

## 6. Accepting Functions as Arguments

Consider a reusable transformation method:

```java
public static <T, R> List<R> transform(
        List<T> values,
        Function<T, R> mapper) {

    List<R> result = new ArrayList<>();

    for (T value : values) {
        result.add(mapper.apply(value));
    }

    return result;
}
```

Usage:

```java
List<Integer> numbers = List.of(1, 2, 3, 4);

List<Integer> squares =
        transform(numbers, x -> x * x);
```

Result:

```text
[1, 4, 9, 16]
```

We can reuse the same method for a completely different transformation:

```java
List<String> strings =
        transform(numbers, String::valueOf);
```

Result:

```text
["1", "2", "3", "4"]
```

The algorithm does not need to know what transformation will be performed.

---

## 7. Returning Functions

A higher-order function can generate behavior dynamically.

```java
public static Function<Integer, Integer> createMultiplier(int factor) {
    return value -> value * factor;
}
```

Usage:

```java
Function<Integer, Integer> doubleValue =
        createMultiplier(2);

Function<Integer, Integer> tripleValue =
        createMultiplier(3);

System.out.println(doubleValue.apply(10)); // 20
System.out.println(tripleValue.apply(10)); // 30
```

This is powerful because behavior can be created dynamically.

---

## 8. Closures and Higher-Order Functions

Higher-order functions often work together with **closures**.

Consider:

```java
public static Function<Integer, Integer> createMultiplier(int factor) {
    return value -> value * factor;
}
```

The returned lambda captures:

```java
factor
```

from the surrounding scope.

```text
createMultiplier(5)
       │
       ↓
factor = 5
       │
       ↓
value -> value * 5
```

The returned function retains access to the captured value.

The captured local variable must be final or effectively final:

```java
int factor = 5;

Function<Integer, Integer> multiplier =
        value -> value * factor;
```

This is valid because `factor` is not modified.

---

## 9. Function Composition

Higher-order functions make it possible to compose smaller functions into larger operations.

Suppose:

```java
Function<Integer, Integer> multiplyByTwo =
        x -> x * 2;

Function<Integer, Integer> addTen =
        x -> x + 10;
```

We can compose them:

```java
Function<Integer, Integer> composed =
        multiplyByTwo.andThen(addTen);
```

Then:

```java
composed.apply(5);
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

Java's `Function` interface provides:

```java
andThen()
compose()
```

---

## 10. `andThen()` vs `compose()`

This is a common interview question.

Given:

```java
Function<Integer, Integer> multiplyByTwo =
        x -> x * 2;

Function<Integer, Integer> addTen =
        x -> x + 10;
```

### `andThen()`

```java
Function<Integer, Integer> result =
        multiplyByTwo.andThen(addTen);
```

Execution:

```text
input
  ↓
multiplyByTwo
  ↓
addTen
```

For input `5`:

```text
5 → 10 → 20
```

---

### `compose()`

```java
Function<Integer, Integer> result =
        multiplyByTwo.compose(addTen);
```

Execution:

```text
input
  ↓
addTen
  ↓
multiplyByTwo
```

For input `5`:

```text
5 → 15 → 30
```

### Remember

```text
f.andThen(g)
→ g(f(x))

f.compose(g)
→ f(g(x))
```

---

## 11. Higher-Order Functions with `Predicate`

A predicate can be passed as filtering behavior.

```java
public static <T> List<T> filter(
        List<T> values,
        Predicate<T> predicate) {

    List<T> result = new ArrayList<>();

    for (T value : values) {
        if (predicate.test(value)) {
            result.add(value);
        }
    }

    return result;
}
```

Usage:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6);

List<Integer> even =
        filter(numbers, x -> x % 2 == 0);
```

We can compose predicates:

```java
Predicate<Integer> positive =
        x -> x > 0;

Predicate<Integer> even =
        x -> x % 2 == 0;

Predicate<Integer> positiveEven =
        positive.and(even);
```

---

## 12. Higher-Order Functions with `Consumer`

A `Consumer` represents an operation that accepts a value but does not return a result.

```java
public static <T> void process(
        List<T> values,
        Consumer<T> action) {

    for (T value : values) {
        action.accept(value);
    }
}
```

Usage:

```java
process(
        List.of("Java", "Go", "C++"),
        System.out::println
);
```

The processing algorithm is separated from the behavior.

---

## 13. Higher-Order Functions with `Supplier`

A `Supplier` represents deferred value creation.

```java
public static <T> T getValue(Supplier<T> supplier) {
    return supplier.get();
}
```

Usage:

```java
String value = getValue(() -> "Hello");
```

This becomes particularly useful when the value should be created only when required.

For example:

```java
Optional<String> optional = Optional.empty();

String value = optional.orElseGet(() -> expensiveOperation());
```

Here the supplier allows the fallback computation to remain deferred.

---

## 14. Higher-Order Functions and Stream API

The Java Stream API heavily relies on higher-order functions.

Example:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

Here:

```java
filter(User::isActive)
```

accepts a function-like object.

```java
map(User::getName)
```

also accepts a function-like object.

Conceptually:

```text
Stream
  │
  ├── filter(Predicate)
  │
  ├── map(Function)
  │
  └── collect(...)
```

This is one of the most important practical applications of higher-order functions in Java.

---

## 15. Higher-Order Functions and Reusability

One of the biggest benefits is separating:

```text
WHAT to do
```

from:

```text
HOW to do it
```

Example:

```java
public static <T> List<T> process(
        List<T> values,
        Predicate<T> filter,
        UnaryOperator<T> transform) {

    return values.stream()
            .filter(filter)
            .map(transform)
            .toList();
}
```

Usage:

```java
List<Integer> result =
        process(
                numbers,
                x -> x % 2 == 0,
                x -> x * 10
        );
```

The method defines the processing structure.

The caller provides the behavior.

---

## 16. Higher-Order Functions and Separation of Concerns

Higher-order functions can help isolate responsibilities.

Instead of:

```java
public void processOrder(Order order) {
    // validation
    // logging
    // transformation
    // persistence
    // notification
}
```

Behavior can be passed explicitly:

```java
public void processOrder(
        Order order,
        Consumer<Order> processor) {

    processor.accept(order);
}
```

This can be useful for:

* Validation
* Transformation
* Retry strategies
* Callbacks
* Event handlers
* Authorization rules
* Sorting strategies
* Filtering
* Mapping
* Configuration-driven behavior

---

## 17. Higher-Order Functions and Strategy Pattern

Higher-order functions can sometimes provide a lightweight alternative to the Strategy Design Pattern.

Traditional Strategy Pattern:

```java
interface PricingStrategy {
    double calculatePrice(Order order);
}
```

Multiple implementations:

```java
class RegularPricing implements PricingStrategy {
    // ...
}

class PremiumPricing implements PricingStrategy {
    // ...
}
```

With a functional interface:

```java
Function<Order, Double> pricingStrategy;
```

Then:

```java
Function<Order, Double> regularPricing =
        order -> order.getAmount();

Function<Order, Double> premiumPricing =
        order -> order.getAmount() * 0.9;
```

The behavior can be passed directly.

### Important

Higher-order functions do **not** replace every design pattern.

If the strategy has:

* Multiple operations
* Significant state
* Complex lifecycle
* Multiple collaborating methods

a dedicated class hierarchy may still be more appropriate.

---

## 18. Higher-Order Functions and Callbacks

A callback is another common application.

```java
public static void execute(
        Runnable callback) {

    System.out.println("Before execution");

    callback.run();

    System.out.println("After execution");
}
```

Usage:

```java
execute(() -> System.out.println("Callback executed"));
```

The caller supplies behavior that the method executes later.

Callbacks are common in:

* Event processing
* Asynchronous APIs
* Framework hooks
* Retry mechanisms
* Scheduling
* Notification systems

---

## 19. Higher-Order Functions and Recursion

Higher-order functions can also represent recursive behavior.

A simple example is a function that accepts another function:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

More advanced functional programming techniques can represent recursive computations through function composition or recursive functional interfaces.

However, Java's type system and stack-based recursion mean that purely functional recursion is not always the best implementation choice.

For production Java code, an iterative solution may be preferable when recursion could cause stack overflow or unnecessary overhead.

---

## 20. Higher-Order Functions and Immutability

Higher-order functions work particularly well with immutable data.

Example:

```java
List<Integer> numbers = List.of(1, 2, 3, 4);

List<Integer> doubled =
        numbers.stream()
                .map(x -> x * 2)
                .toList();
```

Instead of modifying the original collection:

```text
Original
[1, 2, 3, 4]

        ↓ map

New result
[2, 4, 6, 8]
```

This reduces shared mutable state and makes transformations easier to reason about.

---

## 21. Higher-Order Functions and Side Effects

Higher-order functions themselves do not guarantee purity.

This function accepts another function:

```java
public static <T> void process(
        List<T> values,
        Consumer<T> action) {

    for (T value : values) {
        action.accept(value);
    }
}
```

But the supplied function may have side effects:

```java
List<String> output = new ArrayList<>();

process(
        names,
        name -> output.add(name)
);
```

Therefore:

> Using lambdas or higher-order functions does not automatically make code functional or side-effect free.

The behavior passed into the higher-order function matters.

---

## 22. Higher-Order Functions and Concurrency

Higher-order functions can make concurrent code easier to structure, especially when operations are independent.

For example:

```java
List<Integer> result =
        numbers.parallelStream()
                .map(this::expensiveCalculation)
                .toList();
```

If:

```java
expensiveCalculation()
```

is stateless and has no unsafe shared mutable state, parallel execution can be easier to reason about.

But this is dangerous:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .forEach(number -> result.add(number));
```

The lambda captures mutable shared state.

The problem is not the higher-order function itself.

The problem is:

```text
Higher-Order Function
        +
Shared Mutable State
        ↓
Potential Race Conditions
```

---

## 23. Performance Considerations

Higher-order functions can improve abstraction and readability, but they are not automatically faster.

Potential costs include:

### Lambda allocation

Depending on the lambda and runtime, objects or invocation machinery may be involved.

### Boxing

Using:

```java
Function<Integer, Integer>
```

can involve boxing/unboxing.

Primitive-specialized interfaces such as:

```java
IntFunction
IntPredicate
IntUnaryOperator
```

can avoid some boxing overhead.

### Stream overhead

For small collections, a simple loop may be faster and clearer.

### Composition depth

Large chains of function composition can become harder to debug and reason about.

### Parallel execution

Parallel streams introduce:

* Thread-pool overhead
* Task partitioning
* Synchronization/coordination costs
* Possible ordering constraints

Therefore:

> Higher-order functions should be chosen primarily for appropriate abstraction and correctness, not because they are assumed to be faster.

---

## 24. Common Mistakes

### Mistake 1: Confusing lambda with higher-order function

A lambda is a function-like expression.

A higher-order function is a function that accepts or returns another function.

---

### Mistake 2: Assuming every lambda is pure

This is not pure:

```java
AtomicInteger counter = new AtomicInteger();

Function<Integer, Integer> function =
        x -> {
            counter.incrementAndGet();
            return x * 2;
        };
```

It has an observable side effect.

---

### Mistake 3: Overusing functional abstractions

Bad:

```java
Function<Integer, Integer> addOne =
        x -> x + 1;
```

if it is used only once and makes the code less readable.

Sometimes:

```java
int result = value + 1;
```

is better.

---

### Mistake 4: Mutating external state

Avoid patterns like:

```java
List<String> result = new ArrayList<>();

users.stream()
        .filter(User::isActive)
        .forEach(user -> result.add(user.getName()));
```

Prefer:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

---

### Mistake 5: Deeply nested functions

Highly nested functional code can become difficult to understand and debug.

Prefer small, named functions when the logic becomes complex.

---

## 25. Best Practices

### 1. Prefer small functions

```java
Function<User, String> getName =
        User::getName;
```

Small functions are easier to compose and test.

### 2. Keep functions focused

A function should ideally have one clear responsibility.

### 3. Avoid unnecessary side effects

Prefer:

```java
.map(User::getName)
```

over mutating external state inside:

```java
.forEach(...)
```

### 4. Use meaningful functional interfaces

Choose the interface that communicates intent:

```java
Predicate<User>
```

is clearer than a generic custom function returning `Boolean`.

### 5. Use method references when they improve readability

```java
.map(User::getName)
```

can be clearer than:

```java
.map(user -> user.getName())
```

### 6. Don't force functional programming

Use loops when they are clearer or more appropriate.

### 7. Be careful with shared mutable state

Especially when functions are executed concurrently.

---

## 26. Higher-Order Functions vs Traditional Methods

### Traditional approach

```java
public int square(int value) {
    return value * value;
}
```

The behavior is fixed.

### Higher-order approach

```java
public int apply(
        int value,
        Function<Integer, Integer> operation) {

    return operation.apply(value);
}
```

Now behavior is supplied externally.

```java
apply(5, x -> x * x);

apply(5, x -> x * 10);

apply(5, x -> x + 100);
```

The processing method is reusable.

---

## 27. Real-World Usage

Higher-order functions are commonly useful in:

### Data transformation

```java
.map(...)
```

### Filtering

```java
.filter(...)
```

### Validation

```java
Predicate<User>
```

### Retry strategies

```java
executeWithRetry(operation, retryPolicy);
```

### Callbacks

```java
registerCallback(callback);
```

### Event handling

```java
registerHandler(eventHandler);
```

### Sorting

```java
users.sort(Comparator.comparing(User::getName));
```

### Configuration

```java
configure(builder -> {
    builder.timeout(Duration.ofSeconds(5));
});
```

### Asynchronous programming

Functions can represent callbacks and completion actions.

---

## 28. Interview Questions

### SDE-1

1. What is a higher-order function?
2. What is the difference between a first-class function and a higher-order function?
3. Does Java support higher-order functions?
4. How does Java represent functions?
5. What is a functional interface?
6. How can a lambda be passed as an argument?
7. Can a Java method return a function?
8. What is the difference between `Function` and `Predicate`?
9. What is a callback?
10. Give a practical example of a higher-order function in Java.

---

### SDE-2

1. How does the Stream API use higher-order functions?
2. Explain `Function.andThen()` and `Function.compose()`.
3. How can higher-order functions replace the Strategy Pattern?
4. When would you prefer a strategy class over a lambda?
5. How do closures relate to higher-order functions?
6. What happens when a lambda captures a local variable?
7. Why must captured local variables be final or effectively final?
8. Can a higher-order function have side effects?
9. How do higher-order functions help with code reuse?
10. How can higher-order functions improve testability?
11. How would you design a generic retry mechanism using a function?
12. How would you design a reusable filtering utility?
13. What are the performance implications of using functional interfaces?
14. How can boxing affect functional programming performance in Java?
15. When would you avoid a functional approach?

---

### SDE-3

1. How would you evaluate the trade-offs between functional and imperative implementations?
2. How can higher-order functions help reduce shared mutable state?
3. How do higher-order functions interact with concurrent execution?
4. What problems can occur when captured state is mutable?
5. How would you design a composable retry framework using higher-order functions?
6. How would you model middleware using function composition?
7. How would you implement a reusable pipeline abstraction?
8. How can higher-order functions improve extensibility without inheritance?
9. When can excessive function composition hurt maintainability?
10. How would you reason about the performance of deeply composed functions?
11. How do higher-order functions relate to dependency injection?
12. How can functional programming principles improve distributed-system reliability?
13. How would you design a side-effect boundary around otherwise pure transformations?
14. How would you use higher-order functions to implement configurable business rules?
15. When is a traditional object-oriented design better than a functional design?

---

## 29. Quick Revision

### Definition

> A higher-order function is a function that accepts another function as an argument or returns another function.

### Java Representation

```java
Function<T, R>
Predicate<T>
Consumer<T>
Supplier<T>
UnaryOperator<T>
BinaryOperator<T>
```

### Accepting a Function

```java
static int apply(
        int value,
        Function<Integer, Integer> function) {

    return function.apply(value);
}
```

### Returning a Function

```java
static Function<Integer, Integer> multiplier(int factor) {
    return value -> value * factor;
}
```

### Composition

```java
f.andThen(g)
```

means:

```text
g(f(x))
```

while:

```java
f.compose(g)
```

means:

```text
f(g(x))
```

### Key Benefits

```text
Higher-Order Functions
        ↓
Reusable Behavior
        ↓
Function Composition
        ↓
Separation of Data and Behavior
        ↓
Extensible Designs
```

### Key Warning

> Higher-order functions do not automatically make code functional, pure, immutable, thread-safe, or faster.

---

## 30. Related Topics

* [First-Class Functions](./08-First-Class-Functions.md)
* [Function Composition](./10-Function-Composition.md)
* [Pure Functions](./04-Pure-Functions.md)
* [Referential Transparency](./05-Referential-Transparency.md)
* [Immutability](./06-Immutability.md)
* [Side Effects](./07-Side-Effects.md)
* Lambda Expressions
* Functional Interfaces
* Stream API
* Optional
* Concurrency and Multithreading

---

## 31. One-Minute Interview Summary

If asked **"What is a higher-order function?"**, a strong concise answer is:

> A higher-order function is a function that accepts another function as an argument or returns a function as its result. In Java, this is achieved using functional interfaces and lambda expressions. The Stream API heavily relies on this concept through operations such as `map`, `filter`, and `reduce`. Higher-order functions help separate data-processing logic from behavior, enabling reusable and composable code, although they do not inherently guarantee purity, immutability, thread safety, or better performance.

# Built-in Functional Interfaces

## 1. Overview

Java provides a set of **built-in functional interfaces** in the `java.util.function` package.

These interfaces provide standard types for representing common kinds of behavior:

* Testing a condition
* Transforming a value
* Consuming a value
* Producing a value
* Operating on one value
* Operating on two values

The most important interfaces are:

```text
Predicate
Function
Consumer
Supplier
UnaryOperator
BinaryOperator
BiPredicate
BiFunction
BiConsumer
```

They are heavily used by:

* Lambda expressions
* Stream API
* Collection APIs
* `Optional`
* `CompletableFuture`
* Callbacks
* Strategy-based designs

---

## 2. Why Do Built-in Functional Interfaces Exist?

Without built-in interfaces, developers would repeatedly create interfaces like:

```java
interface Validator {
    boolean validate(User user);
}

interface Transformer {
    String transform(User user);
}

interface Logger {
    void log(User user);
}

interface UserFactory {
    User create();
}
```

Java provides generic interfaces for these common patterns.

```java
Predicate<User>
Function<User, String>
Consumer<User>
Supplier<User>
```

This reduces unnecessary boilerplate.

The core idea is:

```text
Common behavior pattern
        ↓
Standard functional interface
        ↓
Lambda / method reference
```

---

# 3. The Core Functional Interfaces

A useful way to remember them is:

```text
Predicate  → asks a question
Function   → transforms something
Consumer   → uses something
Supplier   → provides something
```

Example:

```java
Predicate<User> active =
        User::isActive;

Function<User, String> name =
        User::getName;

Consumer<User> logger =
        System.out::println;

Supplier<User> factory =
        User::new;
```

---

# 4. Predicate<T>

## 4.1 Definition

`Predicate<T>` represents a function that accepts one argument and returns a boolean.

Conceptually:

```text
T → boolean
```

Its abstract method is:

```java
boolean test(T t);
```

Import:

```java
import java.util.function.Predicate;
```

---

## 4.2 Example

```java
Predicate<Integer> isEven =
        number -> number % 2 == 0;

System.out.println(isEven.test(10));
```

Output:

```text
true
```

---

## 4.3 Real-World Example

```java
Predicate<User> isActive =
        User::isActive;
```

Usage:

```java
if (isActive.test(user)) {
    System.out.println("User is active");
}
```

---

## 4.4 Predicate Composition

Predicates can be combined.

### `and()`

```java
Predicate<Integer> positive =
        n -> n > 0;

Predicate<Integer> even =
        n -> n % 2 == 0;

Predicate<Integer> positiveAndEven =
        positive.and(even);
```

---

### `or()`

```java
Predicate<Integer> positiveOrEven =
        positive.or(even);
```

---

### `negate()`

```java
Predicate<Integer> odd =
        even.negate();
```

These operations allow predicates to be composed:

```text
Predicate A
    +
Predicate B
    ↓
Combined Predicate
```

---

## 4.5 Predicate in Streams

One of the most common uses:

```java
List<User> activeUsers =
        users.stream()
                .filter(User::isActive)
                .toList();
```

`filter()` accepts a `Predicate`.

Conceptually:

```java
filter(Predicate<? super T> predicate)
```

Therefore:

```java
.filter(User::isActive)
```

provides a predicate.

---

# 5. Function<T, R>

## 5.1 Definition

`Function<T, R>` represents a function that:

* Accepts one input of type `T`
* Returns a result of type `R`

Conceptually:

```text
T → R
```

Its abstract method:

```java
R apply(T t);
```

Import:

```java
import java.util.function.Function;
```

---

## 5.2 Example

```java
Function<String, Integer> length =
        String::length;

System.out.println(length.apply("Java"));
```

Output:

```text
4
```

---

## 5.3 Transformation

A common pattern:

```java
Function<User, String> getName =
        User::getName;
```

```java
String name = getName.apply(user);
```

---

## 5.4 Function Composition

`Function` supports:

* `andThen()`
* `compose()`

### `andThen()`

```java
Function<Integer, Integer> multiplyByTwo =
        n -> n * 2;

Function<Integer, Integer> addTen =
        n -> n + 10;

Function<Integer, Integer> operation =
        multiplyByTwo.andThen(addTen);
```

Execution:

```text
5
 ↓
× 2
 ↓
10
 ↓
+ 10
 ↓
20
```

---

### `compose()`

```java
Function<Integer, Integer> operation =
        multiplyByTwo.compose(addTen);
```

Execution:

```text
5
 ↓
+ 10
 ↓
15
 ↓
× 2
 ↓
30
```

Important:

```text
andThen:
A → B → C

compose:
C ← B ← A
```

---

# 6. Consumer<T>

## 6.1 Definition

`Consumer<T>` represents an operation that accepts one argument and returns nothing.

Conceptually:

```text
T → void
```

Its abstract method:

```java
void accept(T t);
```

Import:

```java
import java.util.function.Consumer;
```

---

## 6.2 Example

```java
Consumer<String> printer =
        System.out::println;

printer.accept("Hello");
```

---

## 6.3 Real-World Example

```java
Consumer<User> logger =
        user -> System.out.println(
                "User: " + user.getName()
        );
```

Usage:

```java
logger.accept(user);
```

---

## 6.4 Consumer in Streams

```java
users.stream()
        .forEach(System.out::println);
```

`forEach()` accepts a `Consumer`.

Conceptually:

```java
void forEach(Consumer<? super T> action)
```

---

## 6.5 Consumer Chaining

`Consumer` supports:

```java
andThen()
```

Example:

```java
Consumer<String> print =
        System.out::println;

Consumer<String> log =
        value -> System.out.println("LOG: " + value);

Consumer<String> combined =
        print.andThen(log);
```

Execution:

```text
Input
 ↓
print
 ↓
log
```

---

# 7. Supplier<T>

## 7.1 Definition

`Supplier<T>` represents a function that takes no arguments and produces a value.

Conceptually:

```text
() → T
```

Its abstract method:

```java
T get();
```

Import:

```java
import java.util.function.Supplier;
```

---

## 7.2 Example

```java
Supplier<String> message =
        () -> "Hello Java";

System.out.println(message.get());
```

---

## 7.3 Lazy Value Creation

A key use case is delayed/lazy value creation.

```java
Supplier<User> userSupplier =
        () -> new User();
```

The user object is created when:

```java
userSupplier.get();
```

is called.

This becomes particularly important with:

```java
Optional.orElseGet()
```

Example:

```java
userOptional.orElseGet(() -> createDefaultUser());
```

The supplier is evaluated only when needed.

---

# 8. UnaryOperator<T>

## 8.1 Definition

`UnaryOperator<T>` represents an operation where:

```text
T → T
```

It is a specialized form of:

```java
Function<T, T>
```

Its abstract method is:

```java
T apply(T t);
```

Import:

```java
import java.util.function.UnaryOperator;
```

---

## 8.2 Example

```java
UnaryOperator<Integer> square =
        n -> n * n;

System.out.println(square.apply(5));
```

Output:

```text
25
```

---

## 8.3 Why Use UnaryOperator?

Compare:

```java
Function<Integer, Integer> square =
        n -> n * n;
```

with:

```java
UnaryOperator<Integer> square =
        n -> n * n;
```

Both work.

`UnaryOperator` communicates the intent more precisely:

> The input and output are the same type.

---

# 9. BinaryOperator<T>

## 9.1 Definition

`BinaryOperator<T>` represents an operation that accepts two values of the same type and returns the same type.

Conceptually:

```text
(T, T) → T
```

It is a specialized form of:

```java
BiFunction<T, T, T>
```

---

## 9.2 Example

```java
BinaryOperator<Integer> add =
        Integer::sum;

System.out.println(add.apply(10, 20));
```

Output:

```text
30
```

---

## 9.3 Common Use

`reduce()` frequently works with a `BinaryOperator`.

```java
int sum =
        numbers.stream()
                .reduce(0, Integer::sum);
```

Conceptually:

```text
value + value → value
```

---

# 10. BiFunction<T, U, R>

## 10.1 Definition

`BiFunction<T, U, R>` accepts two arguments and returns a result.

Conceptually:

```text
(T, U) → R
```

Method:

```java
R apply(T t, U u);
```

---

## 10.2 Example

```java
BiFunction<Integer, Integer, Integer> add =
        Integer::sum;

System.out.println(add.apply(10, 20));
```

---

## 10.3 Different Input and Output Types

```java
BiFunction<String, Integer, String> repeat =
        (text, count) -> text.repeat(count);

System.out.println(repeat.apply("Java ", 3));
```

Output:

```text
Java Java Java
```

Unlike `BinaryOperator`, the result type does not have to be the same as the input types.

---

# 11. BiPredicate<T, U>

## 11.1 Definition

`BiPredicate<T, U>` accepts two arguments and returns a boolean.

Conceptually:

```text
(T, U) → boolean
```

Method:

```java
boolean test(T t, U u);
```

---

## 11.2 Example

```java
BiPredicate<String, String> sameLength =
        (a, b) -> a.length() == b.length();

System.out.println(
        sameLength.test("Java", "Code")
);
```

Output:

```text
true
```

---

## 11.3 Composition

Like `Predicate`, `BiPredicate` supports:

```java
and()
or()
negate()
```

Example:

```java
BiPredicate<Integer, Integer> bothPositive =
        (a, b) -> a > 0 && b > 0;

BiPredicate<Integer, Integer> same =
        (a, b) -> a.equals(b);

BiPredicate<Integer, Integer> valid =
        bothPositive.and(same);
```

---

# 12. BiConsumer<T, U>

## 12.1 Definition

`BiConsumer<T, U>` accepts two arguments and returns nothing.

Conceptually:

```text
(T, U) → void
```

Method:

```java
void accept(T t, U u);
```

---

## 12.2 Example

```java
BiConsumer<String, Integer> printer =
        (name, age) ->
                System.out.println(name + ": " + age);

printer.accept("Pintu", 28);
```

---

## 12.3 Real-World Example

A `Map` provides:

```java
map.forEach((key, value) -> {
    System.out.println(key + " = " + value);
});
```

The callback passed to `Map.forEach()` behaves as a `BiConsumer`.

---

# 13. Complete Comparison

| Interface           | Input | Output    | Method     |
| ------------------- | ----- | --------- | ---------- |
| `Predicate<T>`      | `T`   | `boolean` | `test()`   |
| `Function<T,R>`     | `T`   | `R`       | `apply()`  |
| `Consumer<T>`       | `T`   | `void`    | `accept()` |
| `Supplier<T>`       | none  | `T`       | `get()`    |
| `UnaryOperator<T>`  | `T`   | `T`       | `apply()`  |
| `BinaryOperator<T>` | `T,T` | `T`       | `apply()`  |
| `BiPredicate<T,U>`  | `T,U` | `boolean` | `test()`   |
| `BiFunction<T,U,R>` | `T,U` | `R`       | `apply()`  |
| `BiConsumer<T,U>`   | `T,U` | `void`    | `accept()` |

---

# 14. The Mental Model

A useful interview shortcut:

```text
                  Functional Interfaces

                         ┌───────────┐
                         │ Predicate │
                         │ T → bool  │
                         └───────────┘

                         ┌───────────┐
                         │ Function  │
                         │ T → R     │
                         └───────────┘

                         ┌───────────┐
                         │ Consumer  │
                         │ T → void  │
                         └───────────┘

                         ┌───────────┐
                         │ Supplier  │
                         │ () → T    │
                         └───────────┘
```

Then:

```text
Function<T,T>
      ↓
UnaryOperator<T>

BiFunction<T,T,T>
      ↓
BinaryOperator<T>
```

And:

```text
Predicate<T>
      ↓
BiPredicate<T,U>
```

Conceptually, the `Bi*` interfaces operate on two inputs.

---

# 15. Primitive Functional Interfaces

Generic functional interfaces often involve wrapper types.

For example:

```java
Function<Integer, Integer>
```

may involve boxing and unboxing.

Java provides specialized interfaces for primitives.

## `IntFunction<R>`

```text
int → R
```

Example:

```java
IntFunction<String> converter =
        number -> "Number: " + number;
```

---

## `ToIntFunction<T>`

```text
T → int
```

Example:

```java
ToIntFunction<String> length =
        String::length;
```

---

## `IntPredicate`

```text
int → boolean
```

Example:

```java
IntPredicate even =
        n -> n % 2 == 0;
```

---

## `IntConsumer`

```text
int → void
```

Example:

```java
IntConsumer printer =
        System.out::println;
```

---

## `IntSupplier`

```text
() → int
```

Example:

```java
IntSupplier random =
        () -> ThreadLocalRandom.current().nextInt();
```

---

## `IntUnaryOperator`

```text
int → int
```

Example:

```java
IntUnaryOperator square =
        n -> n * n;
```

---

## `IntBinaryOperator`

```text
(int, int) → int
```

Example:

```java
IntBinaryOperator add =
        Integer::sum;
```

Equivalent families exist for:

```text
int
long
double
```

such as:

```text
IntPredicate
LongPredicate
DoublePredicate

IntConsumer
LongConsumer
DoubleConsumer

IntSupplier
LongSupplier
DoubleSupplier

IntFunction<R>
LongFunction<R>
DoubleFunction<R>

IntUnaryOperator
LongUnaryOperator
DoubleUnaryOperator

IntBinaryOperator
LongBinaryOperator
DoubleBinaryOperator
```

---

# 16. Why Primitive Interfaces Matter

Consider:

```java
Function<Integer, Integer> square =
        n -> n * n;
```

The value is represented using `Integer`.

For large computations, repeated boxing and unboxing can create unnecessary overhead.

Instead:

```java
IntUnaryOperator square =
        n -> n * n;
```

works directly with primitive `int`.

This matters particularly in:

* Large numerical computations
* Hot loops
* Stream processing
* Performance-sensitive systems

However:

> Do not use primitive interfaces everywhere just because they may avoid boxing. Choose the type that makes the API clear and appropriate for the workload.

---

# 17. Comparator as a Functional Interface

`Comparator<T>` is another important functional interface.

```java
Comparator<User> byName =
        Comparator.comparing(User::getName);
```

Its abstract method is:

```java
int compare(T o1, T o2);
```

Conceptually:

```text
(T, T) → int
```

The result indicates ordering:

```text
negative → first comes before second
zero     → equivalent ordering
positive → first comes after second
```

Example:

```java
users.sort(
        Comparator.comparing(User::getName)
);
```

This is an important real-world example of functional interfaces outside `java.util.function`.

---

# 18. Runnable and Callable

Some important functional interfaces existed before Java 8.

## Runnable

```java
@FunctionalInterface
public interface Runnable {
    void run();
}
```

Conceptually:

```text
() → void
```

Example:

```java
Runnable task =
        () -> System.out.println("Running");
```

---

## Callable<V>

Conceptually:

```text
() → V
```

It has:

```java
V call() throws Exception;
```

Example:

```java
Callable<Integer> task =
        () -> 42;
```

Difference:

```text
Runnable
    → no result
    → cannot declare checked exception

Callable<V>
    → returns V
    → can throw Exception
```

---

# 19. Common API Mappings

Understanding where these interfaces appear is more important than memorizing them.

| API                               | Functional Interface             |
| --------------------------------- | -------------------------------- |
| `Stream.filter()`                 | `Predicate`                      |
| `Stream.map()`                    | `Function`                       |
| `Stream.forEach()`                | `Consumer`                       |
| `Stream.reduce()`                 | `BinaryOperator` / related forms |
| `Optional.filter()`               | `Predicate`                      |
| `Optional.map()`                  | `Function`                       |
| `Optional.orElseGet()`            | `Supplier`                       |
| `Map.forEach()`                   | `BiConsumer`                     |
| `Map.computeIfAbsent()`           | `Function`                       |
| `Map.computeIfPresent()`          | `BiFunction`                     |
| `Map.merge()`                     | `BiFunction`                     |
| `Comparator`                      | Functional interface             |
| `CompletableFuture.thenApply()`   | `Function`                       |
| `CompletableFuture.thenAccept()`  | `Consumer`                       |
| `CompletableFuture.supplyAsync()` | `Supplier`                       |

This mapping is extremely useful for interviews.

---

# 20. Functional Interfaces in Stream API

Consider:

```java
List<String> names =
        users.stream()
                .filter(User::isActive)
                .map(User::getName)
                .toList();
```

The pipeline contains different functional interfaces:

```text
filter()
   ↓
Predicate<User>

map()
   ↓
Function<User, String>

toList()
   ↓
Collector
```

This demonstrates why functional interfaces are foundational to the Stream API.

---

# 21. Functional Interfaces in Optional

Consider:

```java
String name =
        userOptional
                .filter(User::isActive)
                .map(User::getName)
                .orElseGet(() -> "Unknown");
```

Conceptually:

```text
filter()
    → Predicate

map()
    → Function

orElseGet()
    → Supplier
```

This is a very useful interview connection.

---

# 22. Functional Interfaces in CompletableFuture

Consider:

```java
CompletableFuture<User> future =
        CompletableFuture.supplyAsync(
                this::loadUser
        );
```

`supplyAsync()` accepts a `Supplier`.

Then:

```java
future.thenApply(this::transform);
```

uses a `Function`.

Then:

```java
future.thenAccept(this::sendResponse);
```

uses a `Consumer`.

Conceptually:

```text
Supplier
   ↓
load data

Function
   ↓
transform data

Consumer
   ↓
consume result
```

---

# 23. Common Mistakes

## Mistake 1: Confusing `Function` and `Consumer`

`Function` returns a value:

```java
Function<User, String> getName =
        User::getName;
```

`Consumer` does not:

```java
Consumer<User> print =
        System.out::println;
```

---

## Mistake 2: Confusing `Predicate` and `Function`

Predicate:

```java
Predicate<User> active =
        User::isActive;
```

returns:

```text
boolean
```

Function:

```java
Function<User, String> name =
        User::getName;
```

returns:

```text
String
```

---

## Mistake 3: Confusing `Supplier` and `Function`

Supplier takes no input:

```java
Supplier<User> supplier =
        User::new;
```

Function takes an input:

```java
Function<User, String> name =
        User::getName;
```

---

## Mistake 4: Confusing `UnaryOperator` and `Function`

Both can represent:

```text
T → T
```

But:

```java
UnaryOperator<Integer>
```

communicates that the input and output are intentionally the same type.

---

## Mistake 5: Confusing `BinaryOperator` and `BiFunction`

`BinaryOperator<T>`:

```text
(T, T) → T
```

`BiFunction<T, U, R>`:

```text
(T, U) → R
```

The two input types and output type of `BiFunction` may all be different.

---

# 24. Best Practices

### 1. Choose the most expressive interface

Prefer:

```java
Predicate<User>
```

when the operation represents a boolean condition.

Prefer:

```java
Function<User, String>
```

when transforming a user into a string.

Prefer:

```java
Consumer<User>
```

when only consuming the user.

Prefer:

```java
Supplier<User>
```

when producing a user without input.

---

### 2. Prefer specialized interfaces when semantics match

Use:

```java
UnaryOperator<T>
```

instead of:

```java
Function<T, T>
```

when the operation is naturally a same-type transformation.

Use:

```java
BinaryOperator<T>
```

instead of:

```java
BiFunction<T, T, T>
```

when all types are the same.

---

### 3. Use primitive specializations when appropriate

For numeric hot paths:

```java
IntUnaryOperator
IntPredicate
IntConsumer
```

can avoid unnecessary boxing.

---

### 4. Don't create custom interfaces unnecessarily

Before creating:

```java
interface StringTransformer {
    String transform(String value);
}
```

ask whether:

```java
Function<String, String>
```

already communicates the intent sufficiently.

---

# 25. SDE-1 Interview Questions

### Q1. What is `Predicate`?

A functional interface representing:

```text
T → boolean
```

with the method:

```java
boolean test(T value);
```

---

### Q2. What is `Function`?

A functional interface representing:

```text
T → R
```

with:

```java
R apply(T value);
```

---

### Q3. What is `Consumer`?

A functional interface representing:

```text
T → void
```

with:

```java
void accept(T value);
```

---

### Q4. What is `Supplier`?

A functional interface representing:

```text
() → T
```

with:

```java
T get();
```

---

### Q5. Difference between `Function` and `UnaryOperator`?

`UnaryOperator<T>` is a specialized `Function<T,T>`.

---

### Q6. Difference between `BiFunction` and `BinaryOperator`?

`BinaryOperator<T>` is a specialized `BiFunction<T,T,T>`.

---

### Q7. Which functional interface is commonly used by `Stream.filter()`?

`Predicate`.

---

### Q8. Which one is used by `Stream.map()`?

`Function`.

---

### Q9. Which one is commonly used by `Stream.forEach()`?

`Consumer`.

---

### Q10. Which one is commonly used by `Optional.orElseGet()`?

`Supplier`.

---

# 26. SDE-2 Interview Questions

### Q1. Why does `Optional.orElseGet()` accept a `Supplier`?

Because the fallback value can be created lazily.

```java
optional.orElseGet(() -> createDefault());
```

The supplier is invoked only when the `Optional` is empty.

---

### Q2. What is the difference between `orElse()` and `orElseGet()`?

```java
optional.orElse(createDefault());
```

evaluates the argument before calling `orElse()`.

Whereas:

```java
optional.orElseGet(() -> createDefault());
```

allows lazy evaluation.

---

### Q3. Why does `Stream.filter()` use `Predicate`?

Because filtering requires a function that answers:

```text
Should this element remain?
```

Therefore its natural shape is:

```text
T → boolean
```

---

### Q4. Why does `Stream.map()` use `Function`?

Because mapping transforms:

```text
T → R
```

---

### Q5. Why does `Stream.reduce()` commonly use `BinaryOperator`?

Because reduction combines values of the same type:

```text
(T, T) → T
```

For example:

```java
Integer::sum
```

---

### Q6. When would you choose `UnaryOperator` instead of `Function`?

When the operation intentionally transforms a value into another value of the same type.

---

### Q7. What problem do primitive functional interfaces solve?

They can reduce boxing and unboxing overhead for primitive values.

---

# 27. SDE-3 Interview Questions

### Q1. How would you design an API that accepts configurable business behavior?

Use a functional interface when the behavior is small and composable.

Example:

```java
class PricingService {

    private final Function<Order, BigDecimal> pricingStrategy;

    PricingService(
            Function<Order, BigDecimal> pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }
}
```

For domain-heavy APIs, a custom functional interface may be more expressive:

```java
@FunctionalInterface
interface PricingStrategy {
    BigDecimal calculate(Order order);
}
```

---

### Q2. What are the trade-offs of using generic functional interfaces everywhere?

Advantages:

* Less boilerplate
* Composability
* Familiar APIs
* Easy lambda usage

Disadvantages:

* Reduced domain semantics
* Potentially harder debugging
* Generic signatures can become difficult to read
* Primitive boxing may occur
* Excessive functional abstraction can reduce readability

---

### Q3. Why can primitive functional interfaces matter in high-throughput systems?

Generic interfaces often work with reference types:

```java
Function<Integer, Integer>
```

which can involve boxing.

Specialized interfaces such as:

```java
IntUnaryOperator
```

operate directly on primitives and can reduce allocation and conversion overhead in appropriate workloads.

---

### Q4. Does using functional interfaces make a system functional or immutable?

No.

A functional interface only defines a behavioral contract.

This is still possible:

```java
List<String> names = new ArrayList<>();

Consumer<String> add =
        names::add;
```

The consumer captures mutable state.

Functional interfaces enable functional-style design; they do not guarantee functional purity.

---

### Q5. How do functional interfaces support composition?

Some interfaces expose composition methods.

`Predicate`:

```java
and()
or()
negate()
```

`Function`:

```java
andThen()
compose()
```

`Consumer`:

```java
andThen()
```

This allows small behaviors to be combined into larger behaviors.

---

# 28. Quick Revision

```text
Predicate<T>
    T → boolean
    test()

Function<T,R>
    T → R
    apply()

Consumer<T>
    T → void
    accept()

Supplier<T>
    () → T
    get()

UnaryOperator<T>
    T → T
    apply()

BinaryOperator<T>
    (T,T) → T
    apply()

BiPredicate<T,U>
    (T,U) → boolean
    test()

BiFunction<T,U,R>
    (T,U) → R
    apply()

BiConsumer<T,U>
    (T,U) → void
    accept()
```

### Memory Trick

```text
Predicate  → "Is it?"
Function   → "Convert it"
Consumer   → "Use it"
Supplier   → "Give me one"
```

And:

```text
Unary  → one input
Binary → two inputs
Bi     → two inputs
```

---

# 29. One-Minute Interview Cheat Sheet

If asked:

> "Which functional interface would you use?"

Think:

```text
Need boolean?
    → Predicate

Need transformation?
    → Function

Need side effect / no result?
    → Consumer

Need value with no input?
    → Supplier

Same input/output type?
    → UnaryOperator

Two same-type inputs → same type?
    → BinaryOperator

Two inputs → result?
    → BiFunction

Two inputs → boolean?
    → BiPredicate

Two inputs → no result?
    → BiConsumer
```

---

# 30. Key Takeaways

1. `java.util.function` provides standard functional interfaces.
2. `Predicate` represents `T → boolean`.
3. `Function` represents `T → R`.
4. `Consumer` represents `T → void`.
5. `Supplier` represents `() → T`.
6. `UnaryOperator<T>` is a specialized `Function<T,T>`.
7. `BinaryOperator<T>` is a specialized `BiFunction<T,T,T>`.
8. `BiFunction`, `BiPredicate`, and `BiConsumer` accept two inputs.
9. Primitive specializations help avoid boxing in appropriate workloads.
10. `Comparator`, `Runnable`, and `Callable` are also important functional interfaces.
11. Streams, Optional, Collections, and CompletableFuture heavily use functional interfaces.
12. Functional interfaces enable composition and behavior injection.
13. Functional interfaces do not automatically provide immutability or thread safety.
14. Choose the interface based on the shape and meaning of the operation.

---

## 31. Related Topics

* [11 - Lambda Expressions](./11-Lambda-Expressions.md)
* [12 - Functional Interfaces](./12-Functional-Interfaces.md)
* [14 - Method References](./14-Method-References.md)
* [15 - Constructor References](./15-Constructor-References.md)
* [16 - Closures and Variable Capture](./16-Closures-and-Variable-Capture.md)
* [17 - Stream API Fundamentals](./17-Stream-API-Fundamentals.md)
* [20 - Map, Filter, Reduce](./20-Map-Filter-Reduce.md)
* [24 - Collect and Collectors](./24-Collect-and-Collectors.md)
* [33 - Optional Fundamentals](./33-Optional-Fundamentals.md)
* [39 - Functional Programming with Concurrency](./39-Functional-Programming-with-Concurrency.md)

# Lambda Expressions

## 1. Overview

A **lambda expression** is a concise way to represent a function-like behavior without explicitly creating a named method or anonymous class.

Lambda expressions were introduced in **Java 8** to enable functional programming and make it easier to pass behavior as a value.

A lambda is commonly used with a **functional interface**.

```java
(parameters) -> expression
```

or:

```java
(parameters) -> {
    statements;
}
```

Example:

```java
Function<Integer, Integer> square = x -> x * x;
```

Here:

* `x` is the parameter.
* `x * x` is the function body.
* The lambda implements the `Function<Integer, Integer>` functional interface.

---

## 2. Why Do Lambda Expressions Exist?

Before Java 8, behavior was commonly passed using anonymous classes.

### Before Java 8

```java
List<String> names = Arrays.asList("Pintu", "Amit", "Rahul");

Collections.sort(names, new Comparator<String>() {
    @Override
    public int compare(String a, String b) {
        return a.compareTo(b);
    }
});
```

With lambda expressions:

```java
List<String> names = Arrays.asList("Pintu", "Amit", "Rahul");

Collections.sort(names, (a, b) -> a.compareTo(b));
```

The lambda removes boilerplate while preserving the important part:

```text
What behavior should be performed?
```

---

## 3. Core Concept

A lambda expression represents **behavior**.

Consider:

```java
x -> x * 2
```

Conceptually:

```text
Input
  ↓
 x
  ↓
x * 2
  ↓
Output
```

For example:

```java
Function<Integer, Integer> doubleValue = x -> x * 2;

System.out.println(doubleValue.apply(10));
```

Output:

```text
20
```

The lambda itself does not have a standalone type.

Its type comes from the **target functional interface**.

---

## 4. Lambda Syntax

The general syntax is:

```java
(parameters) -> expression
```

or:

```java
(parameters) -> {
    statements;
}
```

### One parameter

```java
x -> x * x
```

Parentheses are optional for a single inferred parameter.

Equivalent:

```java
(x) -> x * x
```

### Multiple parameters

```java
(a, b) -> a + b
```

### No parameters

```java
() -> System.out.println("Hello");
```

### Multiple statements

```java
x -> {
    int result = x * 2;
    return result;
}
```

When using a block body, an explicit `return` is required when the functional interface expects a return value.

---

## 5. Lambda Expression Examples

### Example 1 — No parameters

```java
Runnable task = () -> System.out.println("Running task");

task.run();
```

### Example 2 — One parameter

```java
Function<Integer, Integer> square = x -> x * x;

System.out.println(square.apply(5));
```

### Example 3 — Multiple parameters

```java
BinaryOperator<Integer> add = (a, b) -> a + b;

System.out.println(add.apply(10, 20));
```

### Example 4 — Multiple statements

```java
Function<Integer, Integer> calculate = x -> {
    int doubled = x * 2;
    int result = doubled + 10;
    return result;
};
```

---

## 6. Lambda Expressions and Functional Interfaces

A lambda expression requires a **target type**.

That target type is normally a functional interface.

For example:

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

A lambda can implement it:

```java

Calculator addition= new Calculator(){

    @Override
    int calculate(int a, int b){
        return a+b;
    }
};

Here we are creating an anonymous inner class that implements the Calculator interface.

Here, Compiler is creating the anonymous inner class at runtime.
We don't need to write the anonymous inner class explicitly and implement the method.

Calculator addition = (a, b) -> a + b;

System.out.println(addition.calculate(10, 20));
```

The relationship is:

```text
Lambda Expression
       ↓
Functional Interface
       ↓
Abstract Method
       ↓
Lambda Implementation
```

The lambda provides the implementation of the functional interface's abstract method.

---

## 7. Why Can't a Lambda Exist by Itself?

This is an important interview concept.

This is invalid:

```java
var operation = x -> x * 2;
```

The compiler does not know what functional interface the lambda should implement.

It needs a target type:

```java
Function<Integer, Integer> operation = x -> x * 2;
```

The compiler now knows:

```text
Input  → Integer
Output → Integer
Method → apply(Integer)
```

Therefore, lambda expressions are **target-typed**.

---

## 8. Target Typing

Java determines the type of a lambda from its context.

Example:

```java
Predicate<String> isEmpty = value -> value.isEmpty();
```

The compiler knows that:

```java
Predicate<String>
```

expects:

```java
boolean test(String value)
```

Therefore:

```java
value -> value.isEmpty()
```

can be used as its implementation.

The same lambda syntax can therefore represent different behaviors depending on the target type.

```java
Function<String, Integer> length =
        value -> value.length();

Predicate<String> empty =
        value -> value.isEmpty();
```

Both use:

```java
value -> ...
```

but have different target types.

---

## 9. Lambda vs Anonymous Class

### Anonymous class

```java
Runnable task = new Runnable() {
    @Override
    public void run() {
        System.out.println("Running");
    }
};
```

### Lambda

```java
Runnable task = () -> System.out.println("Running");
```

### Key Difference

Lambda:

```text
Focuses on behavior
```

Anonymous class:

```text
Creates an anonymous class instance
```

A lambda is not simply syntactic sugar for every aspect of an anonymous class. Their semantics differ in areas such as `this`, class identity, and how the runtime represents the implementation.

---

## 10. `this` Inside a Lambda

One important difference is the meaning of `this`.

Consider:

```java
class UserService {

    private String name = "Pintu";

    void execute() {
        Runnable task = () -> {
            System.out.println(this.name);
        };

        task.run();
    }
}
```

Inside the lambda:

```java
this
```

refers to the enclosing `UserService` object.

A lambda does **not introduce a new `this` context**.

This differs from an anonymous class, where `this` refers to the anonymous class instance.

---

## 11. Lambda Variable Capture

Lambdas can access variables from their enclosing scope.

Example:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

This is called **variable capture**.

However, local variables captured by a lambda must be:

* `final`, or
* **effectively final**

Example:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

This is valid because `multiplier` is never changed.

---

## 12. Effectively Final

A variable is effectively final if it is not explicitly declared `final` but is never reassigned after initialization.

Valid:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

Also valid:

```java
final int multiplier = 10;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

Invalid:

```java
int multiplier = 10;

multiplier = 20;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

The variable is no longer effectively final.

---

## 13. Why Must Captured Local Variables Be Effectively Final?

Local variables normally live on the stack and have a limited lifetime.

A lambda may execute after the surrounding method has returned.

Therefore, Java captures the **value** of the local variable rather than allowing the lambda to directly depend on a mutable local stack variable.

Conceptually:

```text
Method Stack
     │
     │ multiplier = 10
     ↓
Lambda captures value
     │
     ↓
Lambda can execute later
```

This is one reason Java requires captured local variables to be final or effectively final.

---

## 14. Capturing Object References

Effectively final applies to the **reference**, not necessarily to the object.

Example:

```java
List<String> names = new ArrayList<>();

Consumer<String> addName =
        name -> names.add(name);
```

This is allowed because the variable `names` is not reassigned.

However, the object itself is mutable.

```java
names.add("Pintu");
names.add("Amit");
```

So:

```text
Effectively final reference
        ≠
Immutable object
```

This distinction is extremely important.

---

## 15. Lambda Expressions and Immutability

Lambda expressions do not automatically make code immutable.

This is perfectly possible:

```java
List<String> names = new ArrayList<>();

Consumer<String> addName =
        name -> names.add(name);
```

The lambda is functional in syntax, but it introduces a side effect:

```text
Lambda
  ↓
Mutates shared object
  ↓
Side effect
```

Functional programming generally encourages minimizing such side effects.

---

## 16. Lambda with Collections

Lambda expressions are frequently used with collections.

### `forEach`

```java
List<String> names =
        List.of("Pintu", "Amit", "Rahul");

names.forEach(name ->
        System.out.println(name));
```

### Sorting

```java
names.sort((a, b) -> a.compareTo(b));
```

### Filtering

Filtering is normally expressed through the Stream API:

```java
List<String> result =
        names.stream()
             .filter(name -> name.startsWith("P"))
             .toList();
```

Here the lambda:

```java
name -> name.startsWith("P")
```

implements a predicate-like behavior.

---

## 17. Lambda with `Comparator`

A common real-world use is custom sorting.

```java
List<User> users = new ArrayList<>();

users.sort((u1, u2) ->
        Integer.compare(u1.getAge(), u2.getAge()));
```

This can also be written using a method reference:

```java
users.sort(
        Comparator.comparingInt(User::getAge)
);
```

The second version is often clearer when the comparison logic is straightforward.

---

## 18. Lambda with Threads

Lambda expressions can simplify thread creation.

```java
Thread thread = new Thread(() -> {
    System.out.println("Running in another thread");
});

thread.start();
```

Because `Runnable` is a functional interface:

```java
@FunctionalInterface
public interface Runnable {
    void run();
}
```

the lambda can provide its implementation.

---

## 19. Lambda with Streams

Lambda expressions are one of the foundations of the Stream API.

Example:

```java
List<Integer> numbers =
        List.of(1, 2, 3, 4, 5);

List<Integer> result =
        numbers.stream()
               .filter(x -> x % 2 == 0)
               .map(x -> x * x)
               .toList();
```

The pipeline contains two lambdas:

```java
x -> x % 2 == 0
```

and:

```java
x -> x * x
```

Conceptually:

```text
1 2 3 4 5
    │
    ↓
 filter
    │
    ↓
  2 4
    │
    ↓
  map
    │
    ↓
  4 16
```

---

## 20. Method References vs Lambdas

Some lambdas can be replaced with method references.

Lambda:

```java
names.forEach(name -> System.out.println(name));
```

Method reference:

```java
names.forEach(System.out::println);
```

Lambda:

```java
users.stream()
     .map(user -> user.getName());
```

Method reference:

```java
users.stream()
     .map(User::getName);
```

Use method references when they make the intent clearer.

---

## 21. Lambda Expressions Are Not Always Better

Do not use lambdas simply because they are shorter.

For complex business logic:

```java
users.stream()
     .filter(user -> {
         // many lines of business logic
         // validation
         // database checks
         // state mutation
         // logging
         // exception handling
         return true;
     });
```

This can become difficult to read and test.

A named method may be better:

```java
users.stream()
     .filter(this::isEligibleUser);
```

with:

```java
private boolean isEligibleUser(User user) {
    // complex business logic
}
```

A useful rule:

> Use a lambda when the behavior is small, local, and obvious. Prefer a named method when the behavior has meaningful business semantics or significant complexity.

---

## 22. Common Mistakes

### Mistake 1 — Thinking lambda is a function object with its own type

Incorrect:

```text
Lambda has its own independent type.
```

Correct:

```text
A lambda expression gets its target type from a functional interface.
```

---

### Mistake 2 — Assuming lambda means immutable

```java
Consumer<List<String>> add =
        list -> list.add("Pintu");
```

This lambda mutates the list.

Lambda syntax does not guarantee immutability.

---

### Mistake 3 — Capturing mutable state carelessly

```java
List<String> result = new ArrayList<>();

users.forEach(user ->
        result.add(user.getName()));
```

This may be acceptable in sequential code, but shared mutable state becomes dangerous when the same pattern is used with parallel execution.

---

### Mistake 4 — Making lambdas too large

Avoid:

```java
users.stream()
     .filter(user -> {
         // 30 lines
         // complicated logic
         // database access
         // logging
         // mutation
         return true;
     });
```

Prefer:

```java
users.stream()
     .filter(this::isEligible);
```

---

### Mistake 5 — Assuming lambda is always faster

Lambda expressions primarily improve:

* expressiveness
* composability
* readability
* ability to pass behavior

They do **not automatically improve performance**.

---

## 23. Performance Considerations

Lambda expressions themselves should not be treated as a performance optimization.

When performance matters, consider:

### Allocation

Depending on the lambda and runtime context, objects or runtime structures may be involved.

### Boxing

This:

```java
Function<Integer, Integer>
```

works with boxed `Integer` values.

For numerical workloads, primitive functional interfaces can avoid unnecessary boxing:

```java
IntFunction<Integer>
```

or:

```java
IntUnaryOperator
```

### Stream overhead

A stream pipeline may introduce overhead compared with a simple loop.

Therefore:

```text
Lambda ≠ automatically faster
Stream ≠ automatically faster
Functional style ≠ automatically faster
```

Choose based on clarity first, then measure when performance matters.

---

## 24. Concurrency Considerations

Lambda expressions are particularly useful with concurrency APIs:

```java
executorService.submit(() -> {
    processPayment();
});
```

However, lambda syntax does not make the operation thread-safe.

This code can still have race conditions:

```java
int[] counter = {0};

Runnable task = () -> counter[0]++;
```

If multiple threads execute it concurrently, the mutation is not automatically safe.

Therefore:

```text
Lambda
  ↓
Encapsulates behavior
  ↓
Does NOT guarantee
  ├── thread safety
  ├── immutability
  ├── atomicity
  └── absence of side effects
```

---

## 25. Functional Programming Perspective

Lambda expressions are most powerful when combined with functional programming principles.

For example:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

This is:

* deterministic
* stateless
* free from observable side effects
* composable

It can be composed with another function:

```java
Function<Integer, Integer> addTen =
        x -> x + 10;

Function<Integer, Integer> pipeline =
        square.andThen(addTen);
```

Conceptually:

```text
x
 ↓
square
 ↓
x²
 ↓
addTen
 ↓
x² + 10
```

This connects lambda expressions directly to **function composition**.

---

## 26. Real-World Usage

Lambda expressions are commonly used in:

### Collections

```java
users.sort((a, b) -> a.getName().compareTo(b.getName()));
```

### Streams

```java
users.stream()
     .filter(User::isActive)
     .map(User::getName)
     .toList();
```

### Concurrency

```java
executor.submit(() -> processOrder(order));
```

### Event handlers

```java
button.onClick(() -> handleClick());
```

### Callbacks

```java
retry(operation, () -> reconnect());
```

### Configuration

```java
configure(builder -> builder.timeout(5000));
```

---

# 27. Important Rules

1. A lambda expression represents behavior.
2. A lambda requires a target type.
3. The target type is generally a functional interface.
4. A functional interface has exactly one abstract method.
5. Lambda parameters can often have inferred types.
6. Captured local variables must be final or effectively final.
7. A lambda does not introduce a new `this`.
8. Lambda expressions do not automatically make code immutable.
9. Lambda expressions do not automatically make code thread-safe.
10. Lambda expressions are not inherently a performance optimization.
11. Lambdas work especially well with Streams and functional interfaces.
12. Complex lambdas should usually become named methods.

---

# 28. Lambda Expression Mental Model

Remember:

```text
                Lambda Expression
                       │
                       ↓
              Represents behavior
                       │
                       ↓
              Needs a target type
                       │
                       ↓
             Functional Interface
                       │
                       ↓
               Abstract Method
                       │
                       ↓
              Lambda implementation
```

Example:

```java
Predicate<User> active =
        user -> user.isActive();
```

Think:

```text
Predicate<User>
      ↓
boolean test(User)
      ↓
user -> user.isActive()
```

---

# 29. Interview Questions

## SDE-1

### Q1. What is a lambda expression?

A lambda expression is a concise representation of behavior that can be used where a functional interface is expected.

---

### Q2. What is the syntax of a lambda?

```java
(parameters) -> expression
```

or:

```java
(parameters) -> {
    statements;
}
```

---

### Q3. Can a lambda exist without a functional interface?

Not as a standalone expression with an inferred type.

A lambda needs a target type, typically a functional interface.

---

### Q4. What is a functional interface?

An interface with exactly one abstract method.

Example:

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

---

### Q5. What is the difference between a lambda and an anonymous class?

A lambda represents behavior for a functional interface and has different semantics from an anonymous class, including how `this` is interpreted.

---

### Q6. What does effectively final mean?

A local variable that is not explicitly declared `final` but is never reassigned.

---

## SDE-2

### Q1. Why does Java require captured local variables to be effectively final?

Because lambdas capture the value of local variables rather than providing unrestricted access to mutable local stack variables.

---

### Q2. Does a lambda create an object?

Lambda implementation is represented at runtime through JVM mechanisms such as `invokedynamic`; you should avoid oversimplifying it as always being equivalent to `new AnonymousClass()`.

---

### Q3. Does lambda improve performance?

Not inherently.

Lambda primarily improves expressiveness and composability. Performance depends on the surrounding operation and runtime behavior.

---

### Q4. Does lambda make code thread-safe?

No.

A lambda can still access and mutate shared state.

---

### Q5. Why can a lambda access a mutable object even though the captured variable must be effectively final?

Because the reference must remain unchanged, but the referenced object may still be mutable.

```java
List<String> list = new ArrayList<>();

Consumer<String> consumer =
        value -> list.add(value);
```

The reference `list` does not change, but the object does.

---

### Q6. What is target typing?

Target typing means the compiler determines the type of a lambda from the context in which the lambda is used.

---

## SDE-3

### Q1. Is a lambda equivalent to an anonymous inner class?

No.

Although both can implement functional interfaces, their runtime and language semantics differ.

Important differences include:

* `this`
* class identity
* variable capture
* runtime implementation
* serialization considerations

---

### Q2. How does lambda capture work?

A lambda can capture variables from its enclosing lexical scope. Captured local variables must be final or effectively final.

Captured object references may still refer to mutable objects.

---

### Q3. Why can unrestricted mutable captured variables create problems?

Because mutable captured state can introduce:

* hidden dependencies
* race conditions
* difficult reasoning
* synchronization requirements
* reduced composability

This becomes particularly important with concurrent or parallel execution.

---

### Q4. When should you avoid lambdas?

Consider avoiding them when:

* logic is complex
* behavior deserves a meaningful name
* debugging becomes difficult
* multiple side effects are involved
* the lambda becomes deeply nested
* readability is worse than a normal method

---

### Q5. How do lambdas contribute to functional programming?

They allow behavior to be treated as a value, making it easier to:

* pass functions as arguments
* return behavior
* compose operations
* build declarative pipelines
* reduce boilerplate
* work with higher-order functions

---

### Q6. What is the relationship between lambda expressions and Stream API?

Streams use functional interfaces extensively.

For example:

```java
numbers.stream()
       .filter(x -> x > 10)
       .map(x -> x * 2)
       .toList();
```

The lambdas provide the behavior used by stream operations.

---

# 30. Quick Revision

```text
Lambda Expression
        ↓
Represents behavior
        ↓
Requires target type
        ↓
Usually Functional Interface
        ↓
Used heavily with:
  ├── Collections
  ├── Streams
  ├── Concurrency
  ├── Callbacks
  └── Functional composition
```

### Syntax

```java
x -> x * 2
```

```java
(a, b) -> a + b
```

```java
() -> System.out.println("Hello")
```

```java
x -> {
    int result = x * 2;
    return result;
}
```

### Remember

```text
Lambda ≠ Function type
Lambda → Target Type → Functional Interface

Lambda ≠ Immutable
Lambda ≠ Thread-safe
Lambda ≠ Automatically Faster
```

---

# 31. Related Topics

* [Functional Programming Fundamentals](01-Functional-Programming-Fundamentals.md)
* [Functional Programming Principles](03-Functional-Programming-Principles.md)
* [First-Class Functions](08-First-Class-Functions.md)
* [Higher-Order Functions](09-Higher-Order-Functions.md)
* [Function Composition](10-Function-Composition.md)
* [Functional Interfaces](12-Functional-Interfaces.md)
* [Built-in Functional Interfaces](13-Built-in-Functional-Interfaces.md)
* [Method References](14-Method-References.md)
* [Closures and Variable Capture](16-Closures-and-Variable-Capture.md)
* [Stream API Fundamentals](17-Stream-API-Fundamentals.md)


1. What problem am I solving?

2. What is the imperative approach?

3. What is the functional approach?

4. Which functional concept is being used?

5. Which functional interface is involved?

6. What happens internally?

7. Is the operation lazy or eager?

8. Is there any mutable state?

9. Are there any side effects?

10. What are the time and space complexities?

11. Which implementation would I choose in production and why?
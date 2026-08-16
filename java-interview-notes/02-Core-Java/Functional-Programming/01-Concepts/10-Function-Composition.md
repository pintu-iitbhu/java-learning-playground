# Function Composition

## 1. Overview

**Function composition** is the process of combining two or more functions to create a new function.

The output of one function becomes the input of another function.

Mathematically:

[
(f \circ g)(x) = f(g(x))
]

This means:

1. Apply `g` to `x`.
2. Pass the result to `f`.
3. The final result is `f(g(x))`.

In Functional Programming, function composition is a fundamental technique for building complex behavior from smaller, reusable functions.

Java supports function composition primarily through the `Function` interface and methods such as:

* `andThen()`
* `compose()`

---

## 2. Why Does Function Composition Exist?

Without composition, complex transformations often require intermediate variables:

```java
String name = "pintu";

String trimmed = name.trim();
String upper = trimmed.toUpperCase();
String result = upper.substring(0, 3);
```

Function composition allows these transformations to be represented as reusable functions:

```java
Function<String, String> trim = String::trim;
Function<String, String> upper = String::toUpperCase;
Function<String, String> firstThree = value -> value.substring(0, 3);
```

These functions can then be composed into a larger operation.

The main benefits are:

* Reusability
* Composability
* Separation of concerns
* Readability
* Testability
* Easier transformation pipelines
* Building complex behavior from small functions

---

## 3. Core Concept

Suppose we have two functions:

```text
g(x) → intermediate result
         ↓
f(result) → final result
```

The composed function becomes:

```text
x → g(x) → f(g(x))
```

Therefore:

```text
(f ∘ g)(x) = f(g(x))
```

### Example

Suppose:

```text
g(x) = x + 2
f(x) = x * 3
```

Then:

```text
(f ∘ g)(x)
= f(g(x))
= f(x + 2)
= (x + 2) * 3
```

For:

```text
x = 4
```

the result is:

```text
(4 + 2) * 3
= 18
```

The important point is that **composition connects compatible functions**.

---

## 4. Function Composition in Java

Java provides function composition through:

```java
java.util.function.Function
```

The important methods are:

```java
Function<T, R> compose(Function<? super V, ? extends T> before);

Function<T, V> andThen(Function<? super R, ? extends V> after);
```

The two methods represent opposite directions of composition.

### `compose()`

```java
f.compose(g)
```

means:

```text
f(g(x))
```

`g` executes first.

### `andThen()`

```java
f.andThen(g)
```

means:

```text
g(f(x))
```

`f` executes first.

---

## 5. `compose()` vs `andThen()`

This is an important interview topic.

Suppose:

```java
Function<Integer, Integer> multiplyByTwo =
        x -> x * 2;

Function<Integer, Integer> addThree =
        x -> x + 3;
```

### Using `andThen()`

```java
Function<Integer, Integer> result =
        multiplyByTwo.andThen(addThree);
```

Execution:

```text
input
  ↓
multiplyByTwo
  ↓
addThree
  ↓
output
```

For `5`:

```text
5
↓
10
↓
13
```

Therefore:

```java
result.apply(5); // 13
```

### Using `compose()`

```java
Function<Integer, Integer> result =
        multiplyByTwo.compose(addThree);
```

Execution:

```text
input
  ↓
addThree
  ↓
multiplyByTwo
  ↓
output
```

For `5`:

```text
5
↓
8
↓
16
```

Therefore:

```java
result.apply(5); // 16
```

### Quick rule

```text
f.andThen(g)
    ↓
f → g

f.compose(g)
    ↓
g → f
```

A simple memory trick:

> **`andThen` means "do this, and then that."**

> **`compose` means "compose this function with another function that runs before it."**

---

## 6. Basic Java Example

```java
import java.util.function.Function;

public class FunctionCompositionExample {

    public static void main(String[] args) {

        Function<Integer, Integer> multiplyByTwo =
                x -> x * 2;

        Function<Integer, Integer> addThree =
                x -> x + 3;

        Function<Integer, Integer> pipeline =
                multiplyByTwo.andThen(addThree);

        System.out.println(pipeline.apply(5));
    }
}
```

Output:

```text
13
```

Execution:

```text
5
→ multiplyByTwo
→ 10
→ addThree
→ 13
```

---

## 7. Composition with Different Types

Function composition does not require the input and output types to be the same.

For example:

```java
Function<String, Integer> length =
        String::length;

Function<Integer, Boolean> isLong =
        value -> value > 5;
```

These functions can be composed:

```java
Function<String, Boolean> pipeline =
        length.andThen(isLong);
```

Execution:

```text
String
  ↓
length()
  ↓
Integer
  ↓
isLong()
  ↓
Boolean
```

Example:

```java
System.out.println(pipeline.apply("Pintu Kumar"));
```

Result:

```text
true
```

This is one of the major advantages of composition: **the output type of one function can become the input type of another.**

---

## 8. Function Composition as a Pipeline

Composition naturally creates pipelines.

Consider:

```java
Function<String, String> trim =
        String::trim;

Function<String, String> lowercase =
        String::toLowerCase;

Function<String, String> normalize =
        trim.andThen(lowercase);
```

The pipeline is:

```text
Input
  ↓
trim
  ↓
lowercase
  ↓
Output
```

Example:

```java
String result = normalize.apply("  HELLO WORLD  ");
```

Result:

```text
hello world
```

This pattern is extremely common in data processing systems.

---

## 9. Composition vs Method Chaining

These concepts can look similar but are different.

### Method chaining

```java
String result =
        name.trim()
            .toLowerCase()
            .substring(0, 3);
```

The operations are directly invoked on the value.

### Function composition

```java
Function<String, String> trim =
        String::trim;

Function<String, String> lowercase =
        String::toLowerCase;

Function<String, String> firstThree =
        value -> value.substring(0, 3);

Function<String, String> pipeline =
        trim.andThen(lowercase)
            .andThen(firstThree);
```

Here we are creating a **new reusable function**.

The distinction is:

```text
Method chaining
    → execute operations on a value

Function composition
    → build a reusable function from other functions
```

---

## 10. Composition with `Predicate`

`Predicate` represents a function that returns a boolean.

```java
Predicate<User> isActive =
        User::isActive;

Predicate<User> isAdult =
        user -> user.getAge() >= 18;
```

Predicates can be combined using:

```java
and()
or()
negate()
```

Example:

```java
Predicate<User> eligible =
        isActive.and(isAdult);
```

This represents:

```text
isActive(user) AND isAdult(user)
```

Example:

```java
if (eligible.test(user)) {
    // user is active and adult
}
```

This is a form of logical composition.

---

## 11. Composition with `Consumer`

Consumers can also be chained.

```java
Consumer<String> print =
        System.out::println;

Consumer<String> log =
        value -> System.out.println("LOG: " + value);
```

Compose them using:

```java
Consumer<String> action =
        print.andThen(log);
```

Execution:

```text
input
  ↓
print
  ↓
log
```

Unlike `Function`, a `Consumer` does not return a value.

Therefore, this is **behavior composition**, rather than value transformation.

---

## 12. Composition with `UnaryOperator`

`UnaryOperator<T>` is useful when input and output have the same type.

```java
UnaryOperator<String> trim =
        String::trim;

UnaryOperator<String> lowercase =
        String::toLowerCase;
```

Composition:

```java
UnaryOperator<String> normalize =
        trim.andThen(lowercase);
```

This is useful for transformation pipelines where the type remains unchanged.

---

## 13. Composition and Pure Functions

Function composition works particularly well with pure functions.

Consider:

```java
Function<Integer, Integer> addTen =
        x -> x + 10;

Function<Integer, Integer> square =
        x -> x * x;
```

Both are pure functions.

They can safely be composed:

```java
Function<Integer, Integer> pipeline =
        addTen.andThen(square);
```

Conceptually:

```text
x
↓
x + 10
↓
(x + 10)²
```

Because these functions do not depend on external mutable state, the composed function is easier to reason about and test.

---

## 14. Composition and Side Effects

Composition becomes more difficult to reason about when functions contain side effects.

Example:

```java
Function<Integer, Integer> function =
        x -> {
            System.out.println("Processing " + x);
            return x * 2;
        };
```

This function produces both:

```text
value
+
side effect
```

When multiple side-effecting functions are composed:

```java
Function<Integer, Integer> pipeline =
        function1.andThen(function2);
```

the order of execution becomes important.

Therefore:

> **Pure functions are easier to compose than side-effecting functions.**

This is one of the central ideas behind Functional Programming.

---

## 15. Composition and Immutability

Composition naturally fits immutable data transformations.

Instead of modifying an object:

```java
user.setName(...);
user.setEmail(...);
```

we can conceptually create transformations:

```text
User
 ↓
normalizeUser
 ↓
validateUser
 ↓
prepareUser
 ↓
User
```

Each transformation can produce a new value.

This reduces hidden state changes and makes pipelines easier to reason about.

---

## 16. Function Composition with Streams

Streams frequently combine function composition with data processing.

Example:

```java
List<String> names = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .map(String::toUpperCase)
        .toList();
```

Conceptually:

```text
Users
 ↓
filter
 ↓
map User → Name
 ↓
map Name → Uppercase Name
 ↓
List
```

Each transformation is represented by a function.

Streams provide the **data-processing pipeline**, while function composition provides a way to build reusable transformations.

---

## 17. Building Reusable Pipelines

Instead of embedding everything directly inside a Stream:

```java
List<String> result = users.stream()
        .filter(user -> user.isActive())
        .map(user -> user.getName().trim())
        .map(String::toLowerCase)
        .toList();
```

we can extract reusable functions:

```java
Predicate<User> activeUser =
        User::isActive;

Function<User, String> extractName =
        User::getName;

Function<String, String> normalizeName =
        String::trim;

normalizeName =
        normalizeName.andThen(String::toLowerCase);
```

Then:

```java
List<String> result = users.stream()
        .filter(activeUser)
        .map(extractName)
        .map(normalizeName)
        .toList();
```

This can improve:

* Reusability
* Unit testing
* Separation of concerns
* Readability

However, excessive extraction can also make simple code harder to follow.

---

## 18. Associativity

Function composition is associative.

For functions `f`, `g`, and `h`:

```text
(f ∘ g) ∘ h
=
f ∘ (g ∘ h)
```

In practical terms:

```java
f.andThen(g).andThen(h)
```

and the equivalent grouping of the composed functions represent the same ordering of transformations, assuming compatible functions and no observable differences caused by side effects.

This property is important when reasoning about larger pipelines.

### Important caveat

While the mathematical composition operation is associative, **side effects can make regrouping or restructuring real program logic observably different**.

Therefore, the cleanest reasoning applies to pure functions.

---

## 19. Composition Direction

One common source of confusion is that mathematical notation and Java method names can appear reversed.

Mathematics:

```text
(f ∘ g)(x) = f(g(x))
```

Therefore:

```text
g executes first
f executes second
```

Java:

```java
f.compose(g)
```

also means:

```text
g → f
```

while:

```java
f.andThen(g)
```

means:

```text
f → g
```

### Interview shortcut

```text
f.compose(g)
    = g → f

f.andThen(g)
    = f → g
```

---

## 20. Common Mistakes

### Mistake 1: Confusing `compose()` and `andThen()`

Incorrect assumption:

```java
f.compose(g)
```

means:

```text
f → g
```

Correct:

```text
g → f
```

---

### Mistake 2: Assuming every function can be composed

Types must be compatible.

For:

```java
Function<A, B>
```

and:

```java
Function<C, D>
```

composition requires the output/input types to be compatible.

For example:

```text
A → B
B → C
```

can be composed:

```text
A → C
```

But:

```text
A → B
X → Y
```

cannot be directly composed unless `B` and `X` are compatible.

---

### Mistake 3: Overusing composition

Bad:

```java
Function<String, String> pipeline =
        f1.andThen(f2)
          .andThen(f3)
          .andThen(f4)
          .andThen(f5)
          .andThen(f6)
          .andThen(f7);
```

if the resulting code becomes difficult to understand.

Composition is a tool, not a goal.

---

### Mistake 4: Ignoring side effects

A function that looks like a simple transformation may actually:

* modify shared state
* write to a database
* send a message
* log
* access external state

Such functions are harder to reason about when composed.

---

## 21. Best Practices

### Prefer small functions

Good:

```java
Function<String, String> trim = String::trim;

Function<String, String> lowercase =
        String::toLowerCase;
```

Small functions are easier to:

* test
* reuse
* compose
* reason about

---

### Prefer pure functions when possible

Prefer:

```java
x -> x * 2
```

over functions that unexpectedly modify external state.

---

### Use composition when it improves readability

Good:

```java
Function<String, String> normalize =
        String::trim;

normalize =
        normalize.andThen(String::toLowerCase);
```

But avoid creating abstractions for trivial one-off operations if they make the code harder to read.

---

### Keep function responsibilities narrow

Prefer:

```text
validate
→ normalize
→ transform
→ enrich
```

rather than one giant function that performs everything.

---

## 22. Performance Considerations

Function composition itself does not automatically make code faster.

The primary benefit is:

```text
composition
→ abstraction
→ reuse
→ readability
→ testability
```

Potential performance considerations include:

### Additional function calls

Deep chains can introduce additional invocation overhead.

For most application-level code this is usually insignificant, but it can matter in extremely hot paths.

### Boxing

Using:

```java
Function<Integer, Integer>
```

may involve boxing/unboxing.

For performance-sensitive numerical processing, primitive functional interfaces can be preferable:

```java
IntFunction
IntUnaryOperator
IntPredicate
ToIntFunction
```

### Allocation and capturing lambdas

Captured state may have different allocation/runtime implications depending on the JVM and context.

Do not optimize based solely on assumptions; measure with profiling or benchmarking when performance is actually important.

---

## 23. Function Composition vs Inheritance

Function composition is one of the mechanisms behind the principle:

> **Composition over inheritance.**

Instead of creating a deep inheritance hierarchy:

```text
BaseProcessor
    ↓
PaymentProcessor
    ↓
ValidatedPaymentProcessor
    ↓
LoggedValidatedPaymentProcessor
```

we can conceptually compose behaviors:

```text
validate
   ↓
log
   ↓
process
   ↓
persist
```

This can reduce coupling and make behavior easier to rearrange.

However, function composition and object composition are related concepts, not identical concepts.

---

## 24. Real-World Example

Suppose a payment service needs to process a transaction:

```text
Transaction
    ↓
Validate
    ↓
Normalize
    ↓
Calculate Fee
    ↓
Apply Rules
    ↓
Create Result
```

Each step can conceptually be represented as:

```java
Function<Transaction, Transaction> validate;
Function<Transaction, Transaction> normalize;
Function<Transaction, Transaction> calculateFee;
Function<Transaction, Transaction> applyRules;
```

They can then be composed into a processing pipeline.

```java
Function<Transaction, Transaction> processor =
        validate
                .andThen(normalize)
                .andThen(calculateFee)
                .andThen(applyRules);
```

Now the overall processor becomes a reusable function:

```java
Transaction result = processor.apply(transaction);
```

This approach can be particularly useful when individual transformations have clear responsibilities.

---

## 25. Function Composition vs Pipeline Processing

These concepts are related but should not be treated as identical.

### Function composition

Focuses on:

```text
Function + Function → New Function
```

Example:

```java
Function<A, C> composed =
        functionA.andThen(functionB);
```

### Stream pipeline

Focuses on:

```text
Collection/Stream
        ↓
Transformation operations
        ↓
Result
```

Example:

```java
users.stream()
        .filter(...)
        .map(...)
        .toList();
```

### Relationship

```text
Function Composition
        ↓
Build reusable transformations

Stream Pipeline
        ↓
Apply transformations to data
```

They complement each other.

---

# 26. Interview Questions

## SDE-1

### Q1. What is function composition?

Function composition combines multiple functions into a new function where the output of one function becomes the input of another.

---

### Q2. What is `f.compose(g)`?

It means:

```text
g executes first
f executes second
```

Equivalent to:

```text
f(g(x))
```

---

### Q3. What is `f.andThen(g)`?

It means:

```text
f executes first
g executes second
```

Equivalent to:

```text
g(f(x))
```

---

### Q4. What is the difference between `compose()` and `andThen()`?

```text
f.compose(g) → g → f

f.andThen(g) → f → g
```

---

### Q5. Can functions with different input/output types be composed?

Yes, as long as the output type of one function is compatible with the input type of the next function.

---

### Q6. Why is function composition useful?

It allows complex behavior to be constructed from small, reusable, testable functions.

---

## SDE-2

### Q1. Why is function composition closely related to pure functions?

Pure functions have predictable outputs and no observable side effects, making them easier to combine and reason about.

---

### Q2. How does function composition relate to Streams?

Stream operations such as `map()` and `filter()` accept functional interfaces, allowing functions to be chained into transformation pipelines.

---

### Q3. What happens when composed functions contain side effects?

Execution order becomes important and reasoning about the composed function becomes more difficult.

---

### Q4. Why might you avoid excessive function composition?

Deep or overly abstract compositions can reduce readability and make debugging harder.

---

### Q5. Is function composition always more performant?

No. Composition is primarily an abstraction and design technique. Performance depends on the actual implementation and execution context.

---

### Q6. How does composition support the Single Responsibility Principle?

Each function can perform one focused transformation, while composition combines those responsibilities into a larger workflow.

---

## SDE-3

### Q1. How would you design a configurable processing pipeline using function composition?

Represent each processing stage as a compatible function:

```text
Input
 ↓
Validation
 ↓
Normalization
 ↓
Business Rules
 ↓
Enrichment
 ↓
Output
```

Then compose the stages dynamically based on configuration.

---

### Q2. What problems can side effects introduce into a composed pipeline?

They can introduce:

* ordering dependencies
* race conditions
* hidden coupling
* difficult testing
* non-deterministic behavior
* difficulty with parallel execution

---

### Q3. How does function composition help with concurrency?

When transformations are pure and immutable, there is less shared mutable state, which makes independent operations easier to execute concurrently.

---

### Q4. When would you choose a loop instead of a functional pipeline?

Use a loop when:

* control flow is complex
* stateful processing is required
* debugging clarity is more important
* performance is extremely sensitive
* the functional abstraction makes the code harder to understand

---

### Q5. How would you handle exceptions in composed functions?

Possible approaches include:

* explicit exception propagation
* wrapper functions
* returning a result type
* representing failure using `Optional` for absence-only cases
* using a custom `Try`/`Result` abstraction when appropriate

The appropriate approach depends on the application's error model.

---

### Q6. How does composition relate to "composition over inheritance"?

Both encourage assembling behavior from smaller components rather than relying on rigid inheritance hierarchies. Function composition is specifically about combining functions, while object composition combines objects/components.

---

# 27. Quick Revision

```text
Function Composition
        ↓
Combine functions
        ↓
Create a new function
```

### Core equation

```text
(f ∘ g)(x) = f(g(x))
```

### Java

```java
f.compose(g)
```

means:

```text
g → f
```

While:

```java
f.andThen(g)
```

means:

```text
f → g
```

### Main benefits

```text
Small Functions
      ↓
Composition
      ↓
Reusable Behavior
      ↓
Readable Pipelines
      ↓
Testability
```

### Important relationships

```text
Pure Functions
      ↓
Easier Composition

Immutability
      ↓
Less Shared State
      ↓
Easier Concurrency

Function Composition
      ↓
Transformation Pipelines
      ↓
Stream API
```

### Remember

> **Function composition is about building larger functions by combining smaller functions.**

---

# 28. Related Topics

* [Pure Functions](./04-Pure-Functions.md)
* [Referential Transparency](./05-Referential-Transparency.md)
* [Immutability](./06-Immutability.md)
* [Side Effects](./07-Side-Effects.md)
* [First-Class Functions](./08-First-Class-Functions.md)
* [Higher-Order Functions](./09-Higher-Order-Functions.md)
* Lambda Expressions
* Functional Interfaces
* Stream API
* `map()`, `filter()`, and `reduce()`
* Function Composition Patterns
* Functional Programming with Concurrency
* Immutability and Concurrency

# Pure Functions

## 1. Overview

A **pure function** is a function that:

1. Always produces the same output for the same input.
2. Does not produce observable side effects.

In functional programming, pure functions are fundamental because they make code easier to understand, test, compose, and execute safely in concurrent environments.

### Simple Example

```java
public int add(int a, int b) {
    return a + b;
}
```

`add(10, 20)` will always return `30`, and the function does not modify anything outside itself.

---

## 2. Why Do Pure Functions Exist?

Pure functions help reduce complexity caused by **mutable state and side effects**.

Consider:

```java
private int counter = 0;

public int increment() {
    return ++counter;
}
```

The result depends on the previous state of `counter`.

Calling:

```java
increment(); // 1
increment(); // 2
increment(); // 3
```

means the function does not have a fixed result for the same input because its behavior depends on external mutable state.

A pure alternative is:

```java
public int increment(int value) {
    return value + 1;
}
```

Now:

```java
increment(10); // 11
increment(10); // 11
increment(10); // 11
```

The behavior is deterministic.

---

## 3. Core Concept

A pure function can be thought of as:

```text
Input
  |
  v
+----------------+
| Pure Function  |
+----------------+
  |
  v
Output
```

There is no hidden dependency on external mutable state.

Formally:

```text
f(x) = y
```

For the same `x`:

```text
f(x) == y
```

every time.

### Two Fundamental Properties

A function is pure when:

```text
Pure Function
     |
     +---- Deterministic output
     |
     +---- No observable side effects
```

Both properties matter.

---

## 4. Deterministic Output

A pure function must return the same result for the same input.

### Pure

```java
public int square(int number) {
    return number * number;
}
```

```java
square(5); // 25
square(5); // 25
square(5); // 25
```

### Impure

```java
public int getRandomNumber() {
    return new Random().nextInt();
}
```

The function has no explicit input, but its output can differ between calls.

Therefore it is not pure.

---

## 5. No Observable Side Effects

A side effect occurs when a function changes or interacts with state outside its local computation.

Examples include:

* Modifying a global variable
* Modifying an object passed from outside
* Writing to a file
* Writing to a database
* Sending a network request
* Printing to the console
* Updating shared mutable state
* Publishing an event
* Reading changing external state

### Impure Example

```java
private int total = 0;

public int addToTotal(int amount) {
    total += amount;
    return total;
}
```

The function modifies external state.

### Pure Alternative

```java
public int addToTotal(int currentTotal, int amount) {
    return currentTotal + amount;
}
```

The caller owns the state and explicitly passes it into the function.

---

## 6. Pure vs Impure Functions

| Property                          | Pure Function | Impure Function          |
| --------------------------------- | ------------- | ------------------------ |
| Same input → same output          | Yes           | Not necessarily          |
| Depends on external mutable state | No            | May                      |
| Modifies external state           | No            | May                      |
| Side effects                      | No            | May                      |
| Easy to test                      | Yes           | Usually harder           |
| Easy to reason about              | Yes           | Usually harder           |
| Safe to execute concurrently      | Easier        | Requires additional care |
| Referentially transparent         | Yes           | Not necessarily          |

---

## 7. Java Examples

### Example 1: Pure Arithmetic

```java
public int multiply(int a, int b) {
    return a * b;
}
```

Pure because:

* Result depends only on inputs.
* No external state is modified.
* No external interaction occurs.

---

### Example 2: Pure String Transformation

```java
public String normalizeName(String name) {
    return name.trim().toLowerCase();
}
```

The method transforms its input and returns a result without modifying external state.

---

### Example 3: Pure Collection Transformation

```java
public List<Integer> doubleNumbers(List<Integer> numbers) {
    return numbers.stream()
            .map(number -> number * 2)
            .toList();
}
```

The function creates a new result rather than modifying the original collection.

---

### Example 4: Impure Collection Mutation

```java
public void doubleNumbers(List<Integer> numbers) {
    for (int i = 0; i < numbers.size(); i++) {
        numbers.set(i, numbers.get(i) * 2);
    }
}
```

The input collection is modified.

The method therefore has an observable side effect.

A functional alternative is:

```java
public List<Integer> doubleNumbers(List<Integer> numbers) {
    return numbers.stream()
            .map(number -> number * 2)
            .toList();
}
```

---

## 8. Input Mutation Also Matters

A function can return a value based only on its parameters and still be impure if it modifies an input object.

### Impure

```java
public void activate(User user) {
    user.setActive(true);
}
```

The function changes the object supplied by the caller.

### More Functional Approach

```java
public User activate(User user) {
    return new User(
            user.getId(),
            user.getName(),
            true
    );
}
```

The original object remains unchanged.

This illustrates the relationship between:

```text
Pure Functions
      +
Immutability
      ↓
Predictable Programs
```

---

## 9. Pure Functions and Referential Transparency

A pure function is closely related to **referential transparency**.

If:

```java
int result = square(5);
```

and:

```java
square(5)
```

can safely be replaced with:

```java
25
```

without changing the program's behavior, the expression is referentially transparent.

For example:

```java
int x = square(5) + square(5);
```

can conceptually become:

```java
int x = 25 + 25;
```

because `square(5)` always means `25`.

This property enables important optimizations and reasoning techniques.

---

## 10. Pure Functions and Local Variables

Local mutation does not automatically make a function impure.

For example:

```java
public int sum(List<Integer> numbers) {
    int total = 0;

    for (int number : numbers) {
        total += number;
    }

    return total;
}
```

`total` is mutable, but it is local to the function.

The function does not expose or modify external state.

Therefore, the function can still be considered pure assuming the input list itself is not changing during execution.

### Important Distinction

```text
Local mutable state
        ≠
External mutable state
```

Functional programming generally discourages unnecessary mutation, but purity specifically concerns **observable behavior and dependencies**.

---

## 11. Functions Reading External State

Reading external state can also make a function impure.

### Impure

```java
private double taxRate = 0.18;

public double calculateTax(double amount) {
    return amount * taxRate;
}
```

The result depends on external state.

If `taxRate` changes:

```java
calculateTax(1000)
```

can produce different results.

### Pure Alternative

```java
public double calculateTax(double amount, double taxRate) {
    return amount * taxRate;
}
```

Now all required information is explicit.

---

## 12. Time and Randomness

Functions that depend on changing external conditions are generally impure.

### Current Time

```java
public long getCurrentTime() {
    return System.currentTimeMillis();
}
```

The result changes over time.

### Randomness

```java
public int generateRandomNumber() {
    return ThreadLocalRandom.current().nextInt();
}
```

The output is not determined solely by the function's explicit inputs.

### Better Design

Separate the impure operation from the pure computation.

```java
public int calculateDiscount(int price, int discountPercentage) {
    return price * discountPercentage / 100;
}
```

Then obtain the changing value outside the pure function:

```java
int discountPercentage = fetchDiscountPercentage();

int discountedPrice =
        calculateDiscount(price, discountPercentage);
```

This creates a useful boundary:

```text
External World
     |
     v
Impure Boundary
     |
     v
Pure Business Logic
     |
     v
Result
```

---

## 13. I/O and Database Operations

Database operations are inherently side-effecting.

```java
public void saveUser(User user) {
    userRepository.save(user);
}
```

This is not a pure function because it changes external state.

Similarly:

```java
public User fetchUser(long id) {
    return userRepository.findById(id);
}
```

depends on external state and therefore is not pure in the strict functional sense.

### Production Design

A useful approach is to keep:

```text
I/O / External Systems
        |
        v
Pure Business Logic
        |
        v
I/O / External Systems
```

For example:

```java
User user = repository.findById(id);

User updatedUser = calculateUpdatedUser(user);

repository.save(updatedUser);
```

The business transformation can remain pure:

```java
public User calculateUpdatedUser(User user) {
    return user.withUpdatedStatus(Status.ACTIVE);
}
```

---

## 14. Pure Functions and Testing

Pure functions are extremely easy to unit test.

Example:

```java
public int calculateDiscount(int price, int percentage) {
    return price * percentage / 100;
}
```

Test:

```java
@Test
void shouldCalculateDiscount() {
    assertEquals(
            200,
            calculateDiscount(1000, 20)
    );
}
```

There is no need to:

* Mock a database
* Mock a network service
* Configure global state
* Control system time
* Reset shared state

This leads to highly deterministic tests.

---

## 15. Pure Functions and Concurrency

Pure functions are easier to execute concurrently because they do not modify shared mutable state.

Suppose:

```java
public int square(int number) {
    return number * number;
}
```

Multiple threads can safely execute:

```java
square(10);
square(20);
square(30);
square(40);
```

without coordinating access to shared state.

Contrast that with:

```java
private int total;

public void add(int value) {
    total += value;
}
```

Concurrent calls can create race conditions.

### Key Idea

```text
No shared mutable state
          ↓
Less synchronization
          ↓
Simpler concurrency
          ↓
Easier reasoning
```

Pure functions do not eliminate every concurrency problem, but they significantly reduce one major source of complexity: shared mutable state.

---

## 16. Pure Functions and Parallel Streams

Pure functions are particularly useful with parallel stream processing.

Example:

```java
List<Integer> squares = numbers.parallelStream()
        .map(number -> number * number)
        .toList();
```

The mapping function:

```java
number -> number * number
```

is pure.

Each element can therefore be processed independently.

### Dangerous Example

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .map(number -> number * number)
        .forEach(result::add);
```

The mapping itself may be pure, but `result::add` introduces shared mutable state.

This can lead to:

* Race conditions
* Incorrect results
* Difficult debugging
* Poor scalability

---

## 17. Pure Functions and Function Composition

Pure functions compose naturally.

Consider:

```java
public int doubleValue(int value) {
    return value * 2;
}

public int increment(int value) {
    return value + 1;
}
```

They can be composed:

```text
doubleValue
     ↓
increment
```

Mathematically:

```text
increment(doubleValue(x))
```

For `x = 5`:

```text
5
 ↓ double
10
 ↓ increment
11
```

Because both functions are pure, the composition is predictable.

---

## 18. Pure Functions in Stream Pipelines

Pure transformations are a natural fit for Stream API.

```java
List<String> result = users.stream()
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
active users
  ↓
map
  ↓
names
  ↓
map
  ↓
uppercase names
  ↓
List
```

Keeping transformation functions pure makes the pipeline easier to reason about.

---

## 19. Important Rules

### Rule 1: Same input should produce the same output

```java
square(5) == 25
```

every time.

### Rule 2: Avoid external mutable state

Avoid:

```java
private int counter;
```

inside computations where possible.

### Rule 3: Avoid mutating parameters

Prefer:

```java
return newObject;
```

over:

```java
input.setValue(...);
```

### Rule 4: Make dependencies explicit

Prefer:

```java
calculateTax(amount, taxRate);
```

over:

```java
calculateTax(amount);
```

when `taxRate` is external mutable state.

### Rule 5: Isolate side effects

Keep database, network, file, time, and messaging operations near system boundaries.

---

## 20. Common Mistakes

### Mistake 1: Thinking "no return value" means impure

This is not the definition.

The important question is whether the function has observable side effects and whether its result depends on external state.

---

### Mistake 2: Thinking local variables cannot be mutable

Local mutation does not automatically make a function impure.

```java
int total = 0;

for (...) {
    total += value;
}
```

can still be part of a pure function.

---

### Mistake 3: Mutating input objects

```java
user.setStatus(ACTIVE);
```

changes externally observable state.

---

### Mistake 4: Using global configuration directly

```java
return amount * GLOBAL_TAX_RATE;
```

creates an implicit dependency.

Prefer:

```java
return calculateTax(amount, taxRate);
```

---

### Mistake 5: Performing I/O inside business logic

```java
public Order calculateOrder(...) {
    database.save(...);
    httpClient.send(...);
    ...
}
```

This mixes pure computation with side effects and makes testing harder.

---

### Mistake 6: Assuming Streams automatically make code functional

This:

```java
users.stream()
        .forEach(user -> database.save(user));
```

still performs side effects.

Using a Stream API does not automatically make the program purely functional.

---

## 21. Best Practices

### Prefer explicit inputs

```java
calculatePrice(price, tax, discount);
```

instead of relying on global mutable state.

### Prefer returning new values

```java
User updatedUser = user.withStatus(ACTIVE);
```

instead of mutating:

```java
user.setStatus(ACTIVE);
```

### Keep business logic pure where practical

Separate:

```text
Business Rules
```

from:

```text
Database / Network / Messaging / File I/O
```

### Minimize the side-effect surface

Side effects are unavoidable in most real applications.

The goal is not:

```text
Zero side effects everywhere
```

but rather:

```text
Small, controlled side-effect boundaries
```

---

## 22. Performance Considerations

Pure functions can make optimization easier because deterministic computations can potentially be:

* Cached
* Memoized
* Reused
* Reordered in appropriate contexts
* Executed independently
* Parallelized

For example:

```java
public long fibonacci(int n) {
    ...
}
```

If the function is pure, memoization can safely reuse previously computed results.

Conceptually:

```text
Input
  ↓
Cache lookup
  ↓
Already computed? ── Yes → Return cached result
  │
  No
  ↓
Compute
  ↓
Cache result
```

However, memoization itself introduces state, so the **memoization mechanism** may be stateful even though the underlying function is pure.

---

## 23. Production Usage

Pure functions are especially valuable in:

* Financial calculations
* Pricing engines
* Tax calculations
* Validation
* Data transformation
* Serialization transformations
* Event processing
* Rule engines
* ETL pipelines
* Stream processing
* Distributed systems
* Concurrent computation

For example, a payment service might separate:

```text
Payment Request
      ↓
Validate Payment        ← Pure
      ↓
Calculate Fees         ← Pure
      ↓
Calculate Final Amount ← Pure
      ↓
Persist Payment        ← Side Effect
      ↓
Publish Event          ← Side Effect
```

This separation makes critical business rules easier to test and reason about.

---

# 24. Interview Questions

## SDE-1

### 1. What is a pure function?

A function that always returns the same result for the same inputs and does not produce observable side effects.

### 2. Give an example of a pure function.

```java
public int add(int a, int b) {
    return a + b;
}
```

### 3. What is an impure function?

A function whose result depends on changing external state or which produces observable side effects.

### 4. Is modifying a local variable allowed in a pure function?

Yes. Local mutation does not necessarily create an externally observable side effect.

### 5. Is database access a pure operation?

No. Database access interacts with external state.

---

## SDE-2

### 1. Why are pure functions easier to test?

Because their output depends only on explicit inputs and they do not require external state or side-effecting dependencies.

### 2. Why are pure functions useful in concurrency?

They reduce dependence on shared mutable state, making independent execution easier and reducing synchronization requirements.

### 3. Can a function modify an input object and still be pure?

Generally no, if that mutation is observable outside the function.

### 4. Are Stream operations automatically pure?

No.

For example:

```java
stream.forEach(database::save);
```

contains a side effect.

### 5. How can you isolate side effects?

Keep I/O and external interactions at system boundaries and keep business transformations as pure as practical.

---

## SDE-3

### 1. Are pure functions always faster?

No.

Purity improves reasoning and enables certain optimizations, but creating new objects or avoiding mutation can sometimes increase allocation or processing costs.

### 2. Can a pure function use caching?

The underlying computation can be pure while the caching mechanism is stateful.

The observable contract of the function must remain equivalent to the original computation.

### 3. Why does purity help distributed systems?

Pure computations are deterministic and have fewer dependencies on local process state, which makes them easier to retry, reproduce, test, parallelize, and reason about.

### 4. Why is retrying a pure function easier?

If:

```text
f(input) = output
```

is deterministic and side-effect free, repeating the computation does not introduce additional external effects.

### 5. Is every deterministic function pure?

No.

A function can return the same value while still producing side effects.

For example:

```java
public int calculate(int value) {
    System.out.println("Calculating...");
    return value * 2;
}
```

The result is deterministic, but printing is an observable side effect.

### 6. Is every side-effect-free function pure?

Not necessarily if its result depends on external changing state.

For example:

```java
public int getCurrentSecond() {
    return LocalTime.now().getSecond();
}
```

It may not mutate state, but its result depends on external time.

---

# 25. Quick Revision

```text
Pure Function
    ↓
Same input
    ↓
Same output
    +
No observable side effects
```

### Remember

```text
Pure Function
    ├── Deterministic
    ├── No external mutable state
    ├── No observable side effects
    ├── Easy to test
    ├── Easy to compose
    ├── Easier to parallelize
    └── Easier to reason about
```

### Core Example

```java
public int calculateTax(int amount, int taxRate) {
    return amount * taxRate / 100;
}
```

### Avoid

```java
private int taxRate;

public int calculateTax(int amount) {
    return amount * taxRate / 100;
}
```

because the function has an implicit external dependency.

---

# 26. Related Topics

* [03-Functional-Programming-Principles](./03-Functional-Programming-Principles.md)
* [05-Referential-Transparency](./05-Referential-Transparency.md)
* [06-Immutability](./06-Immutability.md)
* [07-Side-Effects](./07-Side-Effects.md)
* [08-First-Class-Functions](./08-First-Class-Functions.md)
* [09-Higher-Order-Functions](./09-Higher-Order-Functions.md)
* [10-Function-Composition](./10-Function-Composition.md)
* [11-Lambda-Expressions](./11-Lambda-Expressions.md)
* [17-Stream-API-Fundamentals](./17-Stream-API-Fundamentals.md)
* [31-Parallel-Streams](./31-Parallel-Streams.md)
* [39-Functional-Programming-with-Concurrency](./39-Functional-Programming-with-Concurrency.md)

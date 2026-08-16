# Side Effects

## 1. Overview

A **side effect** is any observable interaction a function performs with the world outside its own input and return value.

A function has a side effect when executing it changes or depends on something outside its local computation.

Examples of side effects include:

* Modifying a variable outside the function
* Modifying an object passed from outside
* Writing to a database
* Sending an HTTP request
* Writing to a file
* Printing to the console
* Logging
* Modifying global or shared state
* Reading the current time
* Generating random values
* Throwing exceptions
* Publishing messages to Kafka or another event system

In Functional Programming, side effects are not necessarily forbidden. The goal is to **control, isolate, and reason about them**.

---

## 2. Why Do Side Effects Matter?

Side effects make program behavior harder to reason about because the result of a function may depend on more than its explicit parameters.

Consider:

```java
int discount = 10;

int calculatePrice(int price) {
    return price - discount;
}
```

The function appears to depend only on `price`, but it also depends on the external variable `discount`.

Changing `discount` changes the result:

```java
discount = 10;
calculatePrice(100); // 90

discount = 20;
calculatePrice(100); // 80
```

The function therefore has an external dependency.

Compare this with:

```java
int calculatePrice(int price, int discount) {
    return price - discount;
}
```

Now all required information is explicitly provided.

```text
Input
  ↓
Function
  ↓
Output
```

This makes the function easier to:

* Understand
* Test
* Reuse
* Cache
* Parallelize
* Reason about
* Refactor

---

## 3. What Exactly Is a Side Effect?

A useful mental model is:

```text
Pure computation:

Input → Function → Output


Side-effecting computation:

Input → Function → Output
             │
             ├── Database
             ├── File
             ├── Network
             ├── Console
             ├── Shared State
             └── External System
```

A side effect occurs when evaluating a function causes an observable change or interaction outside the function's local calculation.

---

## 4. Common Types of Side Effects

### 4.1 Mutating External State

```java
int total = 0;

void add(int value) {
    total += value;
}
```

The method modifies state outside its local scope.

---

### 4.2 Mutating Input Objects

```java
void addUser(List<String> users, String user) {
    users.add(user);
}
```

The method changes the object supplied by its caller.

The caller can observe the change:

```java
List<String> users = new ArrayList<>();

addUser(users, "Pintu");

System.out.println(users);
// [Pintu]
```

---

### 4.3 Modifying Global State

```java
static int counter = 0;

static void increment() {
    counter++;
}
```

Global or static mutable state is a common source of side effects.

It can become particularly problematic when multiple threads access it.

---

### 4.4 Console Output

```java
void greet(String name) {
    System.out.println("Hello " + name);
}
```

The method does more than calculate and return a value. It interacts with the external environment.

---

### 4.5 Logging

```java
void processOrder(Order order) {
    logger.info("Processing order {}", order.getId());
}
```

Logging is also a side effect because it performs an external operation.

Logging is usually an acceptable and intentional side effect in production systems.

---

### 4.6 File I/O

```java
void save(String data) throws IOException {
    Files.writeString(Path.of("data.txt"), data);
}
```

The filesystem exists outside the function's local computation.

Therefore file I/O is a side effect.

---

### 4.7 Database Operations

```java
void saveUser(User user) {
    userRepository.save(user);
}
```

Writing to a database changes external state.

---

### 4.8 Network Calls

```java
User fetchUser(long id) {
    return userClient.getUser(id);
}
```

The result depends on an external system.

The operation therefore has an external effect/dependency.

---

### 4.9 Reading External State

Side effects are not limited to modifying state.

Consider:

```java
boolean isBusinessHour() {
    return LocalTime.now().getHour() < 18;
}
```

The function depends on the current system time.

Its result can change without changing its arguments.

Similarly:

```java
String getEnvironment() {
    return System.getenv("ENV");
}
```

The result depends on external state.

---

### 4.10 Randomness

```java
int generateId() {
    return new Random().nextInt();
}
```

The output cannot be determined solely from the input because randomness is involved.

---

## 5. Side Effects vs Pure Functions

A pure function:

```java
int square(int x) {
    return x * x;
}
```

has:

```text
Input → Output
```

and does not modify external state.

A side-effecting function:

```java
int saveAndReturn(int value) {
    database.save(value);
    return value;
}
```

does:

```text
Input → Output
          │
          └── Database modification
```

The function produces a value **and** interacts with the external world.

---

## 6. Side Effects and Referential Transparency

A function is referentially transparent when an expression can be replaced by its result without changing program behavior.

Consider:

```java
int square(int x) {
    return x * x;
}
```

This is referentially transparent:

```java
square(5)
```

can always be replaced with:

```java
25
```

Now consider:

```java
int getCurrentSecond() {
    return LocalTime.now().getSecond();
}
```

Replacing:

```java
getCurrentSecond()
```

with a previously observed value may change program behavior.

Therefore, it is not referentially transparent.

```text
Pure Function
    ↓
No relevant side effects
    ↓
Stable result for same input
    ↓
Referential Transparency
```

These concepts are strongly related but should not be treated as identical definitions.

---

## 7. Side Effects and Immutability

Mutable state makes side effects easier to introduce.

Example:

```java
class Account {
    private double balance;

    void deposit(double amount) {
        balance += amount;
    }
}
```

Calling:

```java
account.deposit(100);
```

changes the object's state.

An immutable approach could instead create a new object:

```java
record Account(double balance) {

    Account deposit(double amount) {
        return new Account(balance + amount);
    }
}
```

Usage:

```java
Account updated = account.deposit(100);
```

The original object remains unchanged.

```text
Mutable approach:

Object
  ↓
State changes


Immutable approach:

Old Object
    ↓
New Object
```

Immutability does not eliminate every possible side effect, but it significantly reduces shared mutable state.

---

## 8. Side Effects in Stream API

One of the most important interview topics is using side effects inside streams.

Consider:

```java
List<String> result = new ArrayList<>();

users.stream()
        .filter(User::isActive)
        .forEach(user -> result.add(user.getName()));
```

This introduces mutation outside the stream pipeline.

A better approach is:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

The second version expresses the transformation directly.

```text
Avoid:

Stream → External Mutable State


Prefer:

Stream → Transformation → Result
```

---

## 9. Why Side Effects Are Especially Dangerous in Parallel Streams

Consider:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .map(this::calculate)
        .forEach(result::add);
```

Multiple threads may attempt to modify `result` concurrently.

This can cause:

* Race conditions
* Data corruption
* Unexpected results
* Difficult debugging
* Poor scalability

Prefer:

```java
List<Integer> result = numbers.parallelStream()
        .map(this::calculate)
        .toList();
```

The stream framework can manage the result collection.

However, parallel streams themselves should not automatically be considered better. The workload, data size, ordering requirements, CPU cost, and execution environment all matter.

---

## 10. Side Effects in `peek()`

`peek()` is frequently misused.

Bad:

```java
users.stream()
        .peek(user -> database.save(user))
        .map(User::getName)
        .toList();
```

`peek()` is primarily intended for observing elements during pipeline processing, especially debugging.

Example:

```java
users.stream()
        .peek(user -> logger.debug("User: {}", user))
        .filter(User::isActive)
        .toList();
```

Even here, remember that `peek()` is an intermediate operation and is lazy.

Without a terminal operation:

```java
users.stream()
        .peek(System.out::println);
```

nothing is necessarily executed.

---

## 11. Side Effects and Testing

Side-effect-free functions are generally easier to test.

Consider:

```java
int calculateTax(double amount) {
    return (int) (amount * 0.18);
}
```

Testing is straightforward:

```java
assertEquals(18, calculateTax(100));
```

Now consider:

```java
int calculateTaxAndSave(double amount) {
    int tax = (int) (amount * 0.18);
    database.save(tax);
    return tax;
}
```

Testing now requires dealing with an external dependency.

You may need:

* Mocking
* Test databases
* Transaction management
* External-service setup
* Cleanup

This is one reason functional programming encourages separating pure computation from side effects.

---

## 12. Isolating Side Effects

A practical architecture is:

```text
                 ┌─────────────────┐
Input ──────────→│ Pure Computation │──────────→ Result
                 └─────────────────┘
                          │
                          │
                          ↓
                  Side Effect Layer
                          │
                ┌─────────┼─────────┐
                ↓         ↓         ↓
             Database   Kafka      HTTP
```

For example:

```java
Order calculateOrder(OrderRequest request) {
    // Pure business calculation
}
```

Then:

```java
void processOrder(OrderRequest request) {
    Order order = calculateOrder(request);
    orderRepository.save(order);
    eventPublisher.publish(order);
}
```

The calculation is isolated from external interactions.

This makes the core business logic easier to test and reason about.

---

## 13. Functional Core, Imperative Shell

A useful software design pattern is:

> **Functional Core, Imperative Shell**

### Functional Core

Contains:

* Business rules
* Transformations
* Calculations
* Validation
* Pure functions
* Immutable data where practical

### Imperative Shell

Handles:

* Database
* HTTP
* Kafka
* Files
* Logging
* Configuration
* Time
* External services

Example:

```java
Order calculateOrder(OrderRequest request) {
    BigDecimal total = request.items()
            .stream()
            .map(Item::price)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    return new Order(request.customerId(), total);
}
```

Then the shell:

```java
void createOrder(OrderRequest request) {
    Order order = calculateOrder(request);

    orderRepository.save(order);
    kafkaProducer.publish(order);
}
```

This separation provides a useful boundary between deterministic business logic and the outside world.

---

## 14. Side Effects Are Not Always Bad

Functional programming does **not** mean:

> "Never use side effects."

Real software must interact with the outside world.

A payment service needs to:

```text
Receive request
      ↓
Validate
      ↓
Calculate
      ↓
Update database
      ↓
Publish event
      ↓
Send response
```

Database writes and event publishing are unavoidable side effects.

The goal is to:

* Minimize unnecessary side effects
* Make side effects explicit
* Keep them at clear boundaries
* Avoid hidden shared mutable state
* Keep core business logic as pure as practical

---

## 15. Side Effects in Distributed Systems

Side effects become even more important in distributed systems.

Consider:

```java
paymentService.process(payment);
```

The operation may:

```text
1. Update payment database
2. Call bank API
3. Publish Kafka event
4. Update ledger
5. Send notification
```

If the operation fails halfway through, consistency becomes a concern.

For example:

```text
Database Update
      ↓
Success
      ↓
Kafka Publish
      ↓
Failure
```

Now the database says the payment succeeded, but downstream consumers may not know about it.

This is why side-effect management connects directly to distributed-system concepts such as:

* Transactions
* Idempotency
* Retry
* Outbox Pattern
* Eventual Consistency
* Exactly-once processing semantics
* Compensating actions
* Failure handling

Functional programming does not solve these problems by itself, but minimizing and isolating side effects can make the business logic easier to reason about.

---

## 16. Hidden Side Effects

A function can appear harmless while hiding side effects.

Example:

```java
boolean isValid(User user) {
    auditService.logValidation(user);
    return user.getAge() >= 18;
}
```

The name suggests validation, but the function also performs logging.

This can make the function surprising to callers.

Prefer separating responsibilities when practical:

```java
boolean isValid(User user) {
    return user.getAge() >= 18;
}
```

and:

```java
void auditValidation(User user) {
    auditService.logValidation(user);
}
```

---

## 17. Common Mistakes

### Mistake 1: Assuming all side effects are bad

Incorrect:

> Side effects should never exist.

Better:

> Side effects should be controlled and isolated.

---

### Mistake 2: Mutating external collections inside streams

Avoid:

```java
List<String> result = new ArrayList<>();

users.stream()
        .map(User::getName)
        .forEach(result::add);
```

Prefer:

```java
List<String> result = users.stream()
        .map(User::getName)
        .toList();
```

---

### Mistake 3: Using `peek()` for business logic

Avoid:

```java
stream.peek(this::saveToDatabase);
```

Use explicit operations where the side effect is intentional and visible.

---

### Mistake 4: Assuming logging makes a function pure

Logging is a side effect:

```java
int calculate(int x) {
    logger.info("Calculating");
    return x * 2;
}
```

The calculation itself may be pure, but the overall function performs a side effect.

---

### Mistake 5: Ignoring external reads

This is not purely deterministic:

```java
boolean enabled() {
    return featureFlagService.isEnabled();
}
```

The function depends on external state even though it does not modify anything.

---

## 18. Best Practices

### Prefer explicit inputs

Instead of:

```java
int calculate(int amount) {
    return amount * taxRate;
}
```

prefer:

```java
int calculate(int amount, int taxRate) {
    return amount * taxRate;
}
```

when the dependency is part of the function's conceptual input.

---

### Prefer immutable data

Prefer:

```java
record Money(BigDecimal amount, String currency) {}
```

over exposing mutable state unnecessarily.

---

### Keep business calculations pure where practical

```java
Price calculatePrice(Order order)
```

should ideally calculate rather than unexpectedly persist, publish, or call external services.

---

### Keep side effects at boundaries

```text
Controller
    ↓
Application Service
    ↓
Pure Domain Logic
    ↓
Repository / Event Publisher
```

The exact architecture can vary, but the principle remains useful.

---

### Make side-effecting operations obvious

A method named:

```java
calculateTotal()
```

should generally not unexpectedly write to a database.

A method named:

```java
saveOrder()
```

clearly communicates that external state is being changed.

---

## 19. Performance Considerations

Reducing side effects can improve performance indirectly by making code easier to:

* Parallelize
* Cache
* Memoize
* Batch
* Retry
* Test
* Optimize

However, functional-style code is **not automatically faster**.

For example:

```java
numbers.stream()
        .map(...)
        .filter(...)
        .toList();
```

is not inherently faster than a traditional loop.

There may also be overhead from:

* Lambda objects
* Stream pipelines
* Boxing
* Temporary objects
* Collector operations
* Parallelization overhead

Performance should therefore be measured rather than assumed.

---

## 20. Side Effects and Concurrency

Shared mutable state plus concurrency is particularly dangerous.

Example:

```java
class Counter {

    private int count;

    void increment() {
        count++;
    }
}
```

Multiple threads calling `increment()` can produce race conditions.

Reducing shared mutable state can simplify concurrency.

For example:

```java
record Counter(int value) {

    Counter increment() {
        return new Counter(value + 1);
    }
}
```

Now state transitions produce new values instead of mutating shared state.

This does not automatically make an entire application thread-safe, but it reduces one major source of concurrency problems.

---

## 21. Side Effects and Memoization

Pure functions are good candidates for memoization.

Example:

```java
int square(int x) {
    return x * x;
}
```

For the same input:

```text
square(5) → 25
square(5) → 25
square(5) → 25
```

The result is stable.

Therefore, caching the result can be safe.

Compare:

```java
int currentTime() {
    return (int) System.currentTimeMillis();
}
```

Caching this result changes the semantics because the value is expected to change over time.

This is one practical reason purity matters for optimization.

---

## 22. Side Effects and Function Composition

Pure functions compose naturally:

```java
Function<Integer, Integer> addOne = x -> x + 1;
Function<Integer, Integer> doubleValue = x -> x * 2;

Function<Integer, Integer> composed =
        addOne.andThen(doubleValue);
```

Conceptually:

```text
Input
  ↓
addOne
  ↓
doubleValue
  ↓
Output
```

When functions have uncontrolled side effects, composition becomes harder to reason about because execution order and external state become important.

---

## 23. Side Effects: Interview Perspective

### SDE-1

**Q: What is a side effect?**

A side effect is an observable interaction or change outside a function's local computation, such as modifying state, writing to a database, logging, or performing I/O.

**Q: Is modifying a passed object a side effect?**

Yes. If the caller can observe the object's mutation, the function has a side effect.

**Q: Is logging a side effect?**

Yes. Logging interacts with an external output system.

**Q: Is reading the current time a side effect?**

It is an external dependency because the result depends on changing environmental state.

---

### SDE-2

**Q: Why are side effects problematic in streams?**

They can make pipelines harder to reason about and can introduce race conditions when streams execute in parallel.

**Q: Why should business logic be separated from side effects?**

It makes core logic easier to test, reason about, reuse, cache, and potentially execute concurrently.

**Q: Is `peek()` intended for side effects?**

It can observe elements, but it should not normally be used to implement business logic or required state changes.

**Q: Are side effects forbidden in Functional Programming?**

No. Functional programming generally aims to minimize, control, and isolate side effects rather than eliminate interaction with the external world.

---

### SDE-3

**Q: How would you design a system to isolate side effects?**

Separate deterministic business/domain logic from infrastructure operations.

```text
Functional Core
      ↓
Application Boundary
      ↓
Infrastructure
```

The core performs transformations and business calculations, while the outer layer handles databases, messaging, HTTP, files, and other external systems.

**Q: How does minimizing side effects help concurrency?**

Less shared mutable state reduces synchronization requirements and makes independent computations easier to execute concurrently.

**Q: How do side effects relate to distributed-system reliability?**

External operations can fail independently. Isolating them makes retry, idempotency, transaction boundaries, event publication, and failure recovery easier to reason about.

---

## 24. Quick Revision

```text
Side Effect
    ↓
Observable interaction/change outside local computation
```

### Common examples

```text
Database write
File write
HTTP request
Kafka publish
Console output
Logging
Global state mutation
Object mutation
Current time
Randomness
External state read
```

### Functional Programming goal

```text
Do NOT think:

"No side effects."

Think:

"Make side effects explicit, controlled, and isolated."
```

### Preferred architecture

```text
Pure Business Logic
        ↓
Side-Effect Boundary
        ↓
Database / Kafka / HTTP / File System
```

### Important relationship

```text
Pure Functions
      ↓
Referential Transparency
      ↓
Easier Testing
      ↓
Easier Reasoning
      ↓
Less Shared Mutable State
      ↓
Easier Concurrency
```

---

## 25. Key Takeaways

1. A side effect is an observable interaction outside a function's local computation.
2. Mutating external state is a side effect.
3. Database, network, file, and messaging operations are side effects.
4. Reading external state can also make a function non-deterministic.
5. Logging is a side effect.
6. Functional Programming does not require eliminating all side effects.
7. The goal is to minimize, control, and isolate side effects.
8. Side effects inside stream pipelines can make code harder to reason about.
9. Shared mutable state becomes especially dangerous with parallel execution.
10. Separating pure business logic from infrastructure operations improves testability and maintainability.
11. Functional Core + Imperative Shell is a useful architectural approach.
12. Reducing side effects can simplify concurrency, caching, retries, and reasoning about distributed systems.

---

## 26. Related Topics

* [Pure Functions](05-Pure-Functions.md)
* [Referential Transparency](06-Referential-Transparency.md)
* [Immutability](07-Immutability.md)
* [First-Class Functions](08-First-Class-Functions.md)
* [Higher-Order Functions](09-Higher-Order-Functions.md)
* [Function Composition](10-Function-Composition.md)
* [Lambda Expressions](11-Lambda-Expressions.md)
* [Stream API](17-Stream-API-Fundamentals.md)
* [Parallel Streams](31-Parallel-Streams.md)
* [Functional Programming with Concurrency](39-Functional-Programming-with-Concurrency.md)
* [Immutability and Concurrency](40-Immutability-and-Concurrency.md)

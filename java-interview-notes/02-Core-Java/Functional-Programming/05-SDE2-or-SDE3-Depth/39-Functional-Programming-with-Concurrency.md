# Functional Programming with Concurrency

## 1. Overview

Functional programming and concurrency complement each other because functional programming encourages:

* Immutability
* Pure functions
* Stateless operations
* Explicit data flow
* Reduced shared mutable state
* Function composition

Concurrency becomes easier to reason about when multiple threads do not modify the same mutable state.

The central idea is:

> **Minimize shared mutable state and make concurrent work independent whenever possible.**

For example, this function is naturally safe to execute concurrently:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

It has:

* No shared mutable state
* No side effects
* Deterministic output
* No synchronization requirement

Multiple threads can execute it simultaneously without coordination.

---

# 2. Why Does Functional Programming Help Concurrency?

Consider mutable shared state:

```java
int counter = 0;

counter++;
```

If multiple threads execute:

```java
counter++;
```

concurrently, the operation is not atomic.

The problem is:

```text
Thread 1 ──┐
           ├──> shared mutable state
Thread 2 ──┘
```

This creates the possibility of:

* Race conditions
* Lost updates
* Visibility problems
* Synchronization requirements

Functional programming attempts to reduce this problem by preferring:

```text
Input
  ↓
Pure Function
  ↓
Output
```

instead of:

```text
Input
  ↓
Shared Mutable State
  ↓
Mutation
  ↓
Output
```

---

# 3. Core Principle

A useful mental model is:

```text
Functional Concurrency
        │
        ├── Immutable Data
        │
        ├── Pure Functions
        │
        ├── Stateless Operations
        │
        ├── Isolated State
        │
        ├── Message Passing
        │
        └── Explicit Data Dependencies
```

The goal is not to eliminate synchronization completely.

The goal is to **reduce the amount of shared mutable state that requires synchronization**.

---

# 4. Pure Functions and Concurrency

A pure function:

1. Produces the same output for the same input.
2. Does not modify external state.

Example:

```java
static int calculateDiscount(int price, int percentage) {
    return price * percentage / 100;
}
```

Multiple threads can safely execute:

```java
calculateDiscount(1000, 10);
```

without synchronization.

Conceptually:

```text
Thread 1 → calculateDiscount(1000, 10) → 100
Thread 2 → calculateDiscount(2000, 20) → 400
Thread 3 → calculateDiscount(5000, 15) → 750
```

Each invocation is independent.

---

# 5. Stateless Functions

Consider:

```java
Function<Integer, Integer> square =
        value -> value * value;
```

The function does not store execution-specific state.

This is different from:

```java
class Calculator {

    private int lastValue;

    int square(int value) {
        lastValue = value;
        return value * value;
    }
}
```

The second implementation contains mutable shared state if the same object is accessed concurrently.

Stateless functions are generally much easier to reuse across threads.

---

# 6. Immutability and Concurrency

Immutable objects cannot be modified after construction.

Example:

```java
record User(
        long id,
        String name
) {}
```

Once created:

```java
User user = new User(1, "Pintu");
```

the `User` object's fields cannot be reassigned.

This provides a major concurrency advantage:

```text
Thread 1 ──┐
Thread 2 ──┼──> same immutable object
Thread 3 ──┘
```

No thread can mutate its state.

Therefore, readers do not need to coordinate with writers because there are no writers.

---

# 7. Immutability Does Not Mean Deep Immutability Automatically

Consider:

```java
record User(
        String name,
        List<String> roles
) {}
```

The record reference is final, but the list can still be mutable:

```java
user.roles().add("ADMIN");
```

Therefore:

```text
Immutable reference
        ≠
Deeply immutable object
```

For concurrency, consider the entire object graph.

A defensive copy may be necessary:

```java
record User(
        String name,
        List<String> roles
) {
    User {
        roles = List.copyOf(roles);
    }
}
```

Now the exposed list cannot be modified through the returned reference.

---

# 8. Shared Mutable State

The most important concurrency problem in imperative code is often:

```text
Multiple threads
      ↓
Shared mutable state
      ↓
Coordination required
```

Example:

```java
class Counter {

    private int value;

    void increment() {
        value++;
    }

    int getValue() {
        return value;
    }
}
```

Multiple threads modifying `value` create a race condition.

The solution might involve:

```java
synchronized
Lock
AtomicInteger
AtomicLong
```

But functional programming asks a different question:

> Can we avoid sharing mutable state in the first place?

---

# 9. Local Mutable State vs Shared Mutable State

Not all mutation is equally dangerous.

Consider:

```java
int sum = 0;

for (int value : values) {
    sum += value;
}
```

The state is local to the current execution.

Now consider:

```java
class Calculator {

    private int sum;

    void add(int value) {
        sum += value;
    }
}
```

If multiple threads use the same object, `sum` becomes shared mutable state.

A useful distinction is:

```text
Local mutable state
        ↓
Usually easier to reason about

Shared mutable state
        ↓
Requires coordination
```

---

# 10. Functional Data Transformation

Consider:

```java
List<Integer> result =
        numbers.stream()
                .map(x -> x * 2)
                .filter(x -> x > 10)
                .toList();
```

The transformation can be viewed as:

```text
Input Collection
      ↓
map
      ↓
filter
      ↓
Output Collection
```

The individual operations do not need to coordinate through shared mutable variables.

This makes the computation easier to parallelize conceptually.

---

# 11. Sequential vs Parallel Execution

A stream can execute sequentially:

```java
numbers.stream()
        .map(this::process)
        .toList();
```

or in parallel:

```java
numbers.parallelStream()
        .map(this::process)
        .toList();
```

The functional transformation is conceptually the same:

```text
numbers
   ↓
process
   ↓
results
```

The execution model changes.

Sequential:

```text
Thread
  ↓
1 → 2 → 3 → 4
```

Parallel:

```text
Thread 1 → 1
Thread 2 → 2
Thread 3 → 3
Thread 4 → 4
```

However, parallel execution is safe only when the operations themselves are appropriate for concurrent execution.

---

# 12. Stateless Stream Operations

This is a good parallelizable operation:

```java
numbers.parallelStream()
        .map(x -> x * 2)
        .toList();
```

Each element can be processed independently.

Conceptually:

```text
1 → 2
2 → 4
3 → 6
4 → 8
```

There is no shared mutable state between the mapping operations.

---

# 13. Stateful Stream Operations

Consider:

```java
Set<Integer> seen = new HashSet<>();

numbers.parallelStream()
        .filter(seen::add)
        .toList();
```

This is problematic because multiple threads access:

```java
seen
```

which is mutable shared state.

`HashSet` is not thread-safe.

The functional-looking syntax does not automatically make the operation thread-safe.

---

# 14. Functional Style Does Not Guarantee Thread Safety

This is an important interview point:

> **Using lambdas or Streams does not automatically make code thread-safe.**

For example:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .map(x -> x * 2)
        .forEach(result::add);
```

The lambda syntax is functional-looking, but:

```java
result
```

is shared mutable state.

This can lead to incorrect behavior.

Prefer:

```java
List<Integer> result =
        numbers.parallelStream()
                .map(x -> x * 2)
                .toList();
```

The Stream API manages the collection operation.

---

# 15. Side Effects and Concurrent Execution

Consider:

```java
AtomicInteger counter = new AtomicInteger();

numbers.parallelStream()
        .map(x -> {
            counter.incrementAndGet();
            return x * 2;
        })
        .toList();
```

This is thread-safe because `AtomicInteger` supports concurrent updates.

But it is still not a pure function.

The operation has a side effect:

```text
counter.incrementAndGet()
```

Therefore:

```text
Thread-safe
    ≠
Pure
```

and:

```text
Functional syntax
    ≠
No side effects
```

---

# 16. Pure Functions as Concurrent Building Blocks

Pure functions provide a useful concurrency property:

```text
Input
  ↓
Pure Function
  ↓
Output
```

There is no need for:

```text
locks
synchronized blocks
shared state coordination
```

for the function itself.

Example:

```java
static Price calculatePrice(Order order) {
    return new Price(
            order.basePrice()
                    .multiply(order.taxRate())
    );
}
```

If `Order` and related values are immutable, multiple threads can safely execute the function.

---

# 17. Function Composition and Concurrency

Suppose:

```java
Function<Request, Request> validate =
        this::validate;

Function<Request, Request> normalize =
        this::normalize;

Function<Request, Response> process =
        this::process;
```

Compose:

```java
Function<Request, Response> pipeline =
        validate
                .andThen(normalize)
                .andThen(process);
```

If these functions are:

* stateless
* deterministic
* free from unsafe shared state

the composed function is much easier to execute concurrently.

For example:

```java
executor.submit(() -> pipeline.apply(request1));
executor.submit(() -> pipeline.apply(request2));
executor.submit(() -> pipeline.apply(request3));
```

Each invocation can be independent.

---

# 18. Thread Safety of Composed Functions

Composition itself does not guarantee thread safety.

Suppose:

```java
Function<Request, Request> validate =
        request -> {
            validationCount++;
            return request;
        };
```

Then:

```java
Function<Request, Response> pipeline =
        validate.andThen(process);
```

The composed pipeline contains shared mutable state.

Therefore, its thread safety depends on the implementation of each component.

A useful rule is:

> **The thread-safety properties of a composition are constrained by the least safe component involved.**

---

# 19. Data Parallelism

Functional transformations are naturally suited to data parallelism.

Example:

```java
List<Result> results =
        orders.parallelStream()
                .map(this::calculate)
                .toList();
```

Conceptually:

```text
Orders
   |
   +---- Order 1 → calculate
   |
   +---- Order 2 → calculate
   |
   +---- Order 3 → calculate
   |
   +---- Order N → calculate
   |
   v
Results
```

This works well when:

* elements are independent
* computation is CPU-heavy
* operations are stateless
* input is sufficiently large

---

# 20. Data Dependencies Limit Parallelism

Consider:

```text
Task A
  ↓
Task B
  ↓
Task C
```

These tasks cannot execute independently because:

```text
B depends on A
C depends on B
```

Functional programming does not magically remove dependencies.

The key question is:

> Which parts of the computation are independent?

For example:

```text
Load Customer ──┐
                ├──> Calculate Result
Load Account ───┘
```

The two loading operations may be executed concurrently if they are independent.

---

# 21. `CompletableFuture` and Functional Composition

`CompletableFuture` provides a strong example of asynchronous functional composition.

Example:

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(this::loadUser);
```

Then:

```java
CompletableFuture<Account> accountFuture =
        userFuture.thenApply(this::loadAccount);
```

The pipeline is:

```text
loadUser
   ↓
thenApply
   ↓
loadAccount
```

The functions describe what should happen after the previous stage completes.

---

# 22. `thenApply()` vs `thenCompose()`

This distinction is important for SDE-2 interviews.

Suppose:

```java
CompletableFuture<User> loadUser();
```

and:

```java
CompletableFuture<Account> loadAccount(User user);
```

If we use:

```java
thenApply(this::loadAccount)
```

we get:

```java
CompletableFuture<CompletableFuture<Account>>
```

which is nested.

Instead:

```java
thenCompose(this::loadAccount)
```

produces:

```java
CompletableFuture<Account>
```

Conceptually:

```text
thenApply
T → R
Future<T> → Future<R>

thenCompose
T → Future<R>
Future<T> → Future<R>
```

This is closely related to `map()` vs `flatMap()`.

---

# 23. `map` vs `flatMap` vs `thenApply` vs `thenCompose`

These concepts are strongly related.

### Optional

```text
map
T → R

flatMap
T → Optional<R>
```

### Stream

```text
map
T → R

flatMap
T → Stream<R>
```

### CompletableFuture

```text
thenApply
T → R

thenCompose
T → CompletableFuture<R>
```

The recurring principle is:

> **Flatten nested computational contexts when the next operation already returns the same kind of context.**

---

# 24. Parallel `CompletableFuture` Composition

Suppose two operations are independent:

```text
Load User
     \
      \
       → Combine
      /
     /
Load Account
```

They can potentially execute concurrently:

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(this::loadUser);

CompletableFuture<Account> accountFuture =
        CompletableFuture.supplyAsync(this::loadAccount);
```

Then combine:

```java
CompletableFuture<Result> result =
        userFuture.thenCombine(
                accountFuture,
                this::combine
        );
```

This expresses the dependency graph directly.

---

# 25. Sequential vs Parallel Composition

Sequential:

```java
loadUser()
    .thenCompose(this::loadAccount)
    .thenApply(this::calculate);
```

Dependency:

```text
User
 ↓
Account
 ↓
Calculate
```

Parallel:

```java
userFuture.thenCombine(
        accountFuture,
        this::combine
);
```

Dependency:

```text
User ──────┐
           ├──> Combine
Account ───┘
```

The ability to express dependencies explicitly is valuable in concurrent system design.

---

# 26. Immutability and Message Passing

Another functional concurrency pattern is to communicate using immutable messages.

Instead of:

```text
Thread A
   ↓
modify shared object
   ↓
Thread B reads object
```

prefer:

```text
Thread A
   ↓
create immutable message
   ↓
queue
   ↓
Thread B
```

For example:

```java
record PaymentRequest(
        String paymentId,
        BigDecimal amount
) {}
```

Once created, the message can safely be passed between threads if its contents are also safely immutable.

This pattern is common in:

* message queues
* actor systems
* event-driven architectures
* Kafka consumers/producers
* asynchronous services

---

# 27. Functional Programming and Actor-Like Models

Functional programming aligns well with actor-style concurrency.

Conceptually:

```text
Actor A
  |
  | immutable message
  v
Actor B
  |
  | immutable message
  v
Actor C
```

Each actor can own its internal state instead of sharing state directly with other actors.

This changes the concurrency model from:

```text
Shared Memory
```

to:

```text
Message Passing
```

This can dramatically reduce synchronization complexity.

---

# 28. Functional Programming and Atomic Operations

Functional design does not eliminate the need for atomic state.

Sometimes shared state is unavoidable.

For example:

```java
AtomicLong counter = new AtomicLong();

Function<Request, Response> process =
        request -> {
            counter.incrementAndGet();
            return handle(request);
        };
```

The state mutation is isolated.

A better architecture might further isolate the metric side effect:

```text
Request
   ↓
Pure business function
   ↓
Response
   ↓
Metrics / logging
```

The goal is to minimize the scope of mutable shared state.

---

# 29. Functional Programming and Locks

Locks are sometimes necessary.

For example:

```java
lock.lock();

try {
    updateSharedState();
} finally {
    lock.unlock();
}
```

Functional programming does not say:

> "Never use locks."

Instead:

> **Avoid needing locks where the architecture can avoid shared mutable state.**

A small synchronized boundary is often preferable to spreading synchronization throughout the application.

---

# 30. Thread Confinement

Thread confinement is another useful strategy.

Instead of sharing mutable state:

```text
Thread A ──┐
Thread B ──┼──> shared state
Thread C ──┘
```

each thread owns its local state:

```text
Thread A → local state
Thread B → local state
Thread C → local state
```

Functional programming complements this because transformations can operate on local values and return new values.

---

# 31. Reduction in Parallel Computation

Reduction is particularly important for functional concurrency.

Example:

```java
int sum = numbers.parallelStream()
        .reduce(0, Integer::sum);
```

Conceptually:

```text
Numbers
   |
   +---- Partition 1 → partial sum
   |
   +---- Partition 2 → partial sum
   |
   +---- Partition 3 → partial sum
   |
   v
Combine partial results
   |
   v
Final result
```

For parallel reduction to work correctly, the reduction operation should generally be associative.

For addition:

```text
(a + b) + c
=
a + (b + c)
```

This allows different grouping of operations.

---

# 32. Associativity and Parallelism

Consider:

```java
numbers.parallelStream()
        .reduce(0, Integer::sum);
```

Addition is associative.

But consider subtraction:

```text
(10 - 5) - 2 = 3
10 - (5 - 2) = 7
```

Subtraction is not associative.

Therefore, parallel reduction with subtraction can produce unexpected results depending on how data is partitioned and combined.

This is a critical SDE-2/SDE-3 interview concept.

---

# 33. Identity in Parallel Reduction

For:

```java
reduce(identity, accumulator)
```

the identity should be compatible with the operation.

For addition:

```java
reduce(0, Integer::sum)
```

because:

```text
0 + x = x
```

For multiplication:

```java
reduce(1, (a, b) -> a * b)
```

because:

```text
1 * x = x
```

Choosing an incorrect identity can produce incorrect results.

---

# 34. Side Effects in `reduce()`

Avoid:

```java
int[] state = {0};

numbers.parallelStream()
        .reduce(
                0,
                (sum, value) -> {
                    state[0]++;
                    return sum + value;
                },
                Integer::sum
        );
```

The side effect:

```java
state[0]++
```

is unrelated to the actual reduction and introduces concurrency concerns.

Prefer a pure reduction:

```java
numbers.parallelStream()
        .reduce(0, Integer::sum);
```

---

# 35. Functional Concurrency and `collect()`

Collectors are designed to support reduction of stream elements.

For example:

```java
List<String> names =
        users.parallelStream()
                .map(User::getName)
                .toList();
```

The collection process is handled by the stream implementation rather than requiring you to manually synchronize a shared list.

This is generally preferable to:

```java
List<String> names =
        Collections.synchronizedList(new ArrayList<>());

users.parallelStream()
        .map(User::getName)
        .forEach(names::add);
```

The second approach introduces unnecessary shared mutable state.

---

# 36. Concurrency and External Side Effects

Functional programming becomes more difficult when operations involve:

* Database writes
* Network requests
* File operations
* Payment processing
* External APIs

Example:

```java
orders.parallelStream()
        .forEach(this::chargeCustomer);
```

This may execute multiple external operations concurrently.

Potential concerns:

* Rate limits
* Duplicate requests
* Ordering
* Resource exhaustion
* Transaction boundaries
* Retry behavior
* Idempotency

Therefore:

> A function that is logically independent is not necessarily safe to execute concurrently against an external system.

---

# 37. CPU-Bound vs I/O-Bound Work

Parallelism should also consider workload type.

### CPU-bound

Examples:

```text
Image processing
Encryption
Numerical computation
Large transformations
```

Parallel execution can often improve throughput when enough CPU cores are available.

### I/O-bound

Examples:

```text
HTTP calls
Database queries
File I/O
External service calls
```

Using a large number of threads can instead cause:

* Connection exhaustion
* Thread contention
* Rate limiting
* Increased latency

Functional composition helps express the work, but concurrency strategy must still match the workload.

---

# 38. Common Anti-Patterns

## 38.1 Shared Mutable Collection

Bad:

```java
List<Result> results = new ArrayList<>();

items.parallelStream()
        .map(this::process)
        .forEach(results::add);
```

Prefer:

```java
List<Result> results =
        items.parallelStream()
                .map(this::process)
                .toList();
```

---

## 38.2 Mutable Counter Inside Parallel Stream

Bad:

```java
int[] counter = {0};

items.parallelStream()
        .forEach(item -> counter[0]++);
```

The result is unsafe.

---

## 38.3 Assuming Lambda Means Thread Safety

Bad assumption:

```text
lambda
  ↓
functional
  ↓
thread-safe
```

This implication is false.

---

## 38.4 Parallelizing Everything

Bad:

```java
everything.parallelStream()
```

Parallelism introduces overhead and complexity.

Use it only when the workload benefits from it.

---

## 38.5 Shared Mutable Objects

Bad:

```java
sharedObject.update(...)
```

inside concurrently executing functions unless synchronization and consistency are explicitly designed.

---

## 38.6 Side Effects Hidden Inside Functions

Bad:

```java
Function<Order, Order> process =
        order -> {
            database.save(order);
            metrics.increment();
            cache.put(order.id(), order);
            return order;
        };
```

The function appears to be a transformation but performs multiple external side effects.

---

# 39. Best Practices

### 1. Prefer immutable data

Immutable data reduces synchronization requirements.

### 2. Prefer pure functions

Pure functions are naturally easier to execute concurrently.

### 3. Minimize shared mutable state

This is one of the most important principles.

### 4. Isolate side effects

Keep external effects at clear architectural boundaries.

### 5. Use message passing where appropriate

Prefer immutable messages over direct shared-memory mutation when the architecture supports it.

### 6. Use parallel streams selectively

Parallelism is not automatically faster.

### 7. Understand reduction requirements

For parallel reduction, consider:

* identity
* associativity
* compatibility of accumulator/combiner

### 8. Use `CompletableFuture` for asynchronous composition when appropriate

Especially when representing dependent asynchronous operations.

### 9. Match concurrency strategy to workload

Distinguish CPU-bound and I/O-bound work.

### 10. Measure before optimizing

Use profiling and production metrics rather than assumptions.

---

# 40. Performance Considerations

Functional concurrency introduces several potential costs:

* Task scheduling
* Thread-pool overhead
* Context switching
* Object allocation
* Lambda invocation
* Stream partitioning
* Synchronization
* Queueing
* Cache contention

For small workloads:

```java
numbers.parallelStream()
```

can be slower than:

```java
numbers.stream()
```

because parallelism itself has overhead.

A useful mental model is:

```text
Potential parallel speedup
        =
Useful parallel work
        -
Parallelization overhead
```

Parallelism is beneficial only when the useful work outweighs the overhead.

---

# 41. ForkJoinPool and Parallel Streams

Java parallel streams commonly use the common `ForkJoinPool`.

This matters because applications may already have other workloads using shared executor resources.

At SDE-2/SDE-3 level, know that:

> `parallelStream()` is not equivalent to creating a dedicated thread pool for every stream.

This is one reason blindly using parallel streams inside backend services can be problematic.

For controlled asynchronous workloads, explicit executors and `CompletableFuture` may provide better control.

---

# 42. Functional Concurrency and Backpressure

When producing work faster than consumers can process it:

```text
Producer
   ↓↓↓↓↓↓↓
Queue
   ↓
Consumer
```

the system can become overloaded.

Functional transformations do not automatically solve backpressure.

For high-throughput systems, concurrency design may require:

* bounded queues
* rate limiting
* backpressure
* batching
* load shedding
* bounded concurrency

This becomes especially important when functional pipelines interact with external services.

---

# 43. Functional Concurrency in Distributed Systems

Functional principles also apply beyond threads.

Consider:

```text
Service A
   ↓
Kafka
   ↓
Service B
   ↓
Kafka
   ↓
Service C
```

Immutable event payloads and stateless processing can simplify concurrent and distributed execution.

For example:

```text
PaymentCreated
      ↓
Validate
      ↓
Reserve
      ↓
Process
      ↓
PaymentCompleted
```

Each stage can consume an immutable event and produce a new event.

This is conceptually similar to functional composition:

```text
Event
  ↓
f
  ↓
g
  ↓
h
  ↓
Event
```

However, distributed systems introduce additional concerns such as:

* retries
* duplicate delivery
* ordering
* idempotency
* partial failure
* eventual consistency

---

# 44. Functional Programming and Idempotency

A function can be pure:

```java
calculatePayment(payment)
```

but an external operation may not be idempotent:

```java
chargeCard(payment)
```

This distinction matters.

```text
Pure calculation
    ↓
Safe to repeat

External side effect
    ↓
May not be safe to repeat
```

When concurrency introduces retries, idempotency becomes essential.

For example:

```text
Request
  ↓
Charge
  ↓
Timeout
  ↓
Retry
```

The first charge may have succeeded even though the response was lost.

Therefore:

> Functional reasoning about computation does not remove distributed-systems failure semantics.

---

# 45. Functional Concurrency and Transactions

A functional pipeline may look like:

```text
validate
   ↓
reserve
   ↓
charge
   ↓
persist
```

But if these involve different systems, they may not form one atomic transaction.

A failure after `charge` but before `persist` creates a partial failure.

Functional composition can describe the sequence:

```text
A → B → C → D
```

but does not automatically provide:

```text
atomic(A, B, C, D)
```

At SDE-3 level, distinguish:

```text
Function composition
```

from:

```text
Distributed transaction semantics
```

---

# 46. Testing Concurrent Functional Code

Pure functions are easy to unit test:

```java
assertEquals(100, calculateDiscount(1000, 10));
```

Concurrent pipelines require additional tests.

Test:

* deterministic output
* thread safety
* race conditions
* ordering requirements
* failure behavior
* cancellation
* timeout
* retry behavior
* resource usage

A good design makes the business logic pure and keeps concurrency orchestration separate.

For example:

```text
Pure Business Logic
        ↓
Easy unit tests

Concurrency Layer
        ↓
Focused concurrency/integration tests
```

---

# 47. Real-World Backend Example

Consider a payment service processing independent transaction calculations.

```java
List<PaymentResult> results =
        payments.parallelStream()
                .map(this::validate)
                .map(this::calculateFees)
                .map(this::buildResult)
                .toList();
```

This can be reasonable if:

* operations are CPU-bound
* each payment is independent
* functions are stateless
* there are no unsafe shared side effects

But if:

```java
.map(this::chargeExternalProvider)
```

is added, the concurrency model must be reconsidered.

Now you have:

```text
parallelism
+
external I/O
+
rate limits
+
retries
+
idempotency
+
provider capacity
```

A controlled asynchronous architecture may be more appropriate than a parallel stream.

---

# 48. Interview Questions

## SDE-1

### Q1. Why is immutability useful in concurrent programming?

Immutable objects cannot be modified after creation, reducing the need for synchronization when multiple threads access them.

### Q2. Are lambda expressions automatically thread-safe?

No.

Thread safety depends on the state and operations captured or accessed by the lambda.

### Q3. Is a pure function thread-safe?

A properly implemented pure function is naturally safe to execute concurrently because it does not depend on mutable shared state.

### Q4. Can parallel streams modify shared state?

They can, but doing so is dangerous unless the state is explicitly designed for concurrent access.

### Q5. What is the difference between sequential and parallel streams?

Sequential streams normally process elements in one execution context, while parallel streams partition work for concurrent execution.

---

## SDE-2

### Q6. Why does functional programming reduce concurrency problems?

Because it encourages:

* immutability
* stateless functions
* pure transformations
* reduced shared mutable state

### Q7. Why is this code dangerous?

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .map(x -> x * 2)
        .forEach(result::add);
```

Because multiple threads may mutate the same non-thread-safe `ArrayList`.

### Q8. What makes an operation suitable for parallel reduction?

The operation should generally have:

* an appropriate identity
* associative combination
* compatible accumulator/combiner behavior

### Q9. What is the difference between `thenApply()` and `thenCompose()`?

`thenApply()` maps a value to another value.

`thenCompose()` is used when the mapping function already returns a `CompletableFuture`, avoiding nested futures.

### Q10. How does immutability help message passing?

Immutable messages can be safely shared between threads without requiring coordination around mutation.

### Q11. Why isn't `parallelStream()` always faster?

Because parallelism has overhead, and small or poorly partitionable workloads may cost more to parallelize than they gain.

### Q12. When would you prefer `CompletableFuture` over a parallel stream?

When you need explicit asynchronous orchestration, dependency management, combining independent tasks, error handling, or controlled executors.

---

## SDE-3

### Q13. Does functional programming eliminate synchronization?

No.

It reduces the amount of shared mutable state that requires synchronization.

### Q14. Can a thread-safe function still have side effects?

Yes.

For example, a function using `AtomicInteger` may be thread-safe but still mutate shared state.

### Q15. How would you design a concurrent pipeline for CPU-bound work?

Use independent/stateless transformations, partition work appropriately, avoid shared mutable state, and measure whether parallel execution provides a real benefit.

### Q16. How would you design a concurrent pipeline for I/O-bound work?

Use controlled asynchronous execution with appropriate executors, bounded concurrency, timeouts, retries, and backpressure rather than blindly using `parallelStream()`.

### Q17. Why can retrying a function be safe in one case and dangerous in another?

Pure calculations can generally be repeated safely.

External side effects such as payments or writes may not be idempotent and can produce duplicate effects.

### Q18. How does functional programming help distributed systems?

Stateless processing, immutable messages, explicit transformations, and reduced shared state can simplify concurrent and distributed execution.

### Q19. Does function composition guarantee thread safety?

No.

The composed function inherits the concurrency characteristics of the functions and state it uses.

### Q20. How would you handle a pipeline containing both pure computation and external side effects?

Separate the pure computation from side-effecting operations:

```text
Input
  ↓
Pure transformations
  ↓
Business decision
  ↓
Controlled side effect
  ↓
Result
```

Then explicitly design the side-effect boundary for concurrency, retries, idempotency, and failure handling.

---

# 49. Quick Revision

```text
Functional Programming + Concurrency
│
├── Core Principles
│   ├── Immutability
│   ├── Pure Functions
│   ├── Statelessness
│   └── Reduced Shared State
│
├── Shared Mutable State
│   ├── Race Conditions
│   ├── Visibility
│   └── Synchronization
│
├── Stream API
│   ├── Sequential Streams
│   ├── Parallel Streams
│   ├── Stateless Operations
│   └── Reduction
│
├── Parallel Reduction
│   ├── Identity
│   ├── Associativity
│   └── Combiner
│
├── CompletableFuture
│   ├── thenApply()
│   ├── thenCompose()
│   ├── thenCombine()
│   └── Error Handling
│
├── Concurrency Models
│   ├── Shared Memory
│   ├── Thread Confinement
│   └── Message Passing
│
├── Production Concerns
│   ├── External I/O
│   ├── Idempotency
│   ├── Retries
│   ├── Backpressure
│   ├── Rate Limits
│   └── Transactions
│
└── SDE-3
    ├── Concurrency Architecture
    ├── Distributed Systems
    ├── Failure Semantics
    └── Performance
```

---

# 50. Key Takeaways

1. **Functional programming and concurrency complement each other because immutability and pure functions reduce shared mutable state.**
2. Pure functions are naturally easier to execute concurrently.
3. Immutability reduces synchronization requirements.
4. Lambda expressions and Streams do **not** automatically make code thread-safe.
5. Shared mutable state remains the primary concurrency risk.
6. Parallel streams work best with independent, stateless operations.
7. Parallel reduction requires careful consideration of identity and associativity.
8. `thenApply()` and `thenCompose()` provide functional composition for asynchronous computation.
9. Immutable messages support safe message-passing architectures.
10. Thread-safe code is not necessarily pure code.
11. Functional programming does not eliminate locks, atomics, or synchronization—it reduces where they are needed.
12. External side effects require additional consideration around retries, idempotency, rate limits, and transactions.
13. `parallelStream()` should not be used blindly, especially for I/O-heavy backend workloads.
14. At SDE-3 level, functional concurrency should be evaluated together with **execution models, workload characteristics, backpressure, distributed failures, idempotency, and system architecture**.

---

# 51. Related Topics

* [06-Immutability](../01-Functional-Programming-Fundamentals/06-Immutability.md)
* [07-Side-Effects](../01-Functional-Programming-Fundamentals/07-Side-Effects.md)
* [10-Function-Composition](../01-Functional-Programming-Fundamentals/10-Function-Composition.md)
* [28-Stream-Laziness](../03-Stream-API/28-Stream-Laziness.md)
* [31-Parallel-Streams](../03-Stream-API/31-Parallel-Streams.md)
* [37-Functional-Exception-Handling](./37-Functional-Exception-Handling.md)
* [38-Function-Composition-Patterns](./38-Function-Composition-Patterns.md)
* [40-Immutability-and-Concurrency](./40-Immutability-and-Concurrency.md)
* [43-Performance-Considerations](./43-Performance-Considerations.md)
* [44-Common-Mistakes-and-Anti-Patterns](./44-Common-Mistakes-and-Anti-Patterns.md)
* [45-Functional-Programming-Interview-Questions](./45-Functional-Programming-Interview-Questions.md)

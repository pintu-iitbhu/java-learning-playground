# Common Mistakes and Anti-Patterns

## 1. Overview

Functional programming provides powerful abstractions for writing predictable, composable, and maintainable Java code.

However, functional programming can be misused.

A common mistake is assuming:

> "Functional code is always better than imperative code."

That is not true.

Good production Java uses functional programming where it improves:

* Readability
* Correctness
* Composability
* Testability
* Maintainability
* Concurrency safety

This chapter covers common mistakes and anti-patterns that appear when using:

* Lambda expressions
* Functional interfaces
* Streams
* Optional
* Collectors
* Immutability
* Function composition
* Parallel streams

The goal is not to avoid functional programming.

The goal is to **use it appropriately**.

---

# 2. Functional Programming Anti-Pattern Categories

The most common problems can be grouped into:

```text
Functional Programming
        │
        ├── Readability Problems
        │
        ├── Stream Misuse
        │
        ├── Side Effects
        │
        ├── Optional Misuse
        │
        ├── Lambda Misuse
        │
        ├── Immutability Misuse
        │
        ├── Parallelism Problems
        │
        ├── Performance Problems
        │
        └── Abstraction Overuse
```

---

# 3. Mistake: Using Streams Everywhere

One of the most common mistakes is replacing every loop with a Stream.

### Bad

```java
for (Order order : orders) {
    if (!order.isValid()) {
        continue;
    }

    if (order.requiresManualReview()) {
        break;
    }

    process(order);
}
```

Trying to force this into a Stream can make the logic unnecessarily complicated.

### Better

Use the loop.

Functional programming is a tool, not a requirement.

### Rule

> Use Streams when the problem naturally represents a data transformation or aggregation.

---

# 4. Mistake: Writing Extremely Long Stream Pipelines

Consider:

```java
orders.stream()
        .filter(...)
        .map(...)
        .flatMap(...)
        .filter(...)
        .sorted(...)
        .peek(...)
        .distinct()
        .map(...)
        .collect(...)
```

This may be technically valid but difficult to understand.

Problems include:

* Harder debugging
* Difficult reasoning
* Hidden business rules
* Difficult performance analysis
* Harder code review

### Better

Extract meaningful operations:

```java
List<Order> validOrders =
        orders.stream()
                .filter(this::isValidOrder)
                .toList();

List<Customer> customers =
        validOrders.stream()
                .map(this::extractCustomer)
                .toList();
```

Multiple clear transformations can be better than one extremely clever pipeline.

---

# 5. Mistake: Using `peek()` for Business Logic

`peek()` is commonly misunderstood.

### Bad

```java
orders.stream()
        .filter(Order::isValid)
        .peek(order -> database.save(order))
        .map(this::calculateTotal)
        .toList();
```

This hides a database side effect inside a Stream pipeline.

### Why This Is Bad

`peek()` is primarily intended for observing elements during processing, often for debugging.

Using it for business side effects creates:

* Hidden behavior
* Unexpected execution timing
* Difficult testing
* Problems with parallel streams

### Better

Make the side effect explicit:

```java
List<Order> validOrders =
        orders.stream()
                .filter(Order::isValid)
                .toList();

validOrders.forEach(database::save);
```

---

# 6. Mistake: Mutating External State from a Stream

### Bad

```java
List<String> names = new ArrayList<>();

users.stream()
        .filter(User::isActive)
        .forEach(user -> names.add(user.name()));
```

The Stream is now modifying external mutable state.

### Better

```java
List<String> names =
        users.stream()
                .filter(User::isActive)
                .map(User::name)
                .toList();
```

This expresses the transformation directly.

---

# 7. Mistake: Shared Mutable State in Parallel Streams

This is especially dangerous:

```java
List<Result> results = new ArrayList<>();

items.parallelStream()
        .map(this::process)
        .forEach(results::add);
```

Multiple threads may modify the same collection concurrently.

Possible consequences:

* Race conditions
* Data corruption
* Lost updates
* Unexpected results
* Difficult-to-reproduce bugs

### Better

Use a collector:

```java
List<Result> results =
        items.parallelStream()
                .map(this::process)
                .toList();
```

Even then, verify that `process()` itself does not access unsafe shared state.

---

# 8. Mistake: Assuming `parallelStream()` Is Free Concurrency

This is a common SDE-2 interview trap.

Bad assumption:

```java
items.parallelStream()
```

means:

> "Make this code faster."

It actually introduces:

* Task splitting
* Scheduling
* Thread coordination
* Synchronization
* Common pool usage
* Additional overhead

For small workloads:

```text
Parallelization overhead
        >
Actual computation
```

Therefore:

> Parallel streams should be used only when their performance characteristics fit the workload and have been measured.

---

# 9. Mistake: Using Parallel Streams for Blocking I/O

Avoid:

```java
users.parallelStream()
        .map(user -> paymentClient.getBalance(user.id()))
        .toList();
```

The operation performs network I/O.

This can consume threads while they are waiting for external services.

It can also interact poorly with:

* Connection pools
* External rate limits
* Timeouts
* Retries
* Service capacity

For controlled concurrency, explicit concurrency mechanisms are often more appropriate.

---

# 10. Mistake: Assuming Streams Are Faster Than Loops

Consider:

```java
long sum =
        numbers.stream()
                .mapToLong(Long::longValue)
                .sum();
```

versus:

```java
long sum = 0;

for (long number : numbers) {
    sum += number;
}
```

The performance difference depends on the workload and JVM behavior.

Never use:

> "Streams are slower."

or:

> "Streams are faster."

as a universal rule.

### Better Principle

> Measure the actual workload.

---

# 11. Mistake: Ignoring Algorithmic Complexity

A Stream can make an inefficient algorithm look elegant.

For example:

```java
for (User user : users) {
    roles.stream()
            .filter(role -> role.userId().equals(user.id()))
            .findFirst();
}
```

This may result in:

```text
O(users × roles)
```

complexity.

A lookup map may reduce the operation substantially:

```java
Map<String, Role> rolesByUser =
        roles.stream()
                .collect(Collectors.toMap(
                        Role::userId,
                        Function.identity()
                ));
```

Then:

```java
for (User user : users) {
    Role role = rolesByUser.get(user.id());
}
```

The important optimization was not:

```text
Stream → Loop
```

It was:

```text
Repeated Search → Indexed Lookup
```

---

# 12. Mistake: Calling Database APIs Inside Streams

### Bad

```java
users.stream()
        .map(user -> orderRepository.findByUserId(user.id()))
        .toList();
```

If there are 100,000 users:

```text
100,000 users
      ↓
100,000 database queries
```

This is a classic N+1 problem.

The Stream abstraction hides the expensive I/O.

### Better

Fetch data in bulk where possible:

```text
Users
  ↓
Bulk Load Orders
  ↓
Build Lookup
  ↓
Transform In Memory
```

---

# 13. Mistake: Calling External APIs Inside Streams

### Bad

```java
users.stream()
        .map(user -> externalService.getProfile(user.id()))
        .toList();
```

The code looks simple, but every element may trigger a network request.

Problems include:

* High latency
* Rate limiting
* Connection exhaustion
* Retry storms
* Cascading failures

The functional syntax does not change the distributed-systems characteristics.

---

# 14. Mistake: Using `forEach()` When a Transformation Is Needed

Consider:

```java
List<String> names = new ArrayList<>();

users.stream()
        .forEach(user -> names.add(user.name()));
```

This uses `forEach()` for a transformation.

### Better

```java
List<String> names =
        users.stream()
                .map(User::name)
                .toList();
```

Use:

```text
map()
```

for transformation.

Use:

```text
filter()
```

for selection.

Use:

```text
reduce()
```

for reduction.

Use:

```text
collect()
```

for aggregation.

Use:

```text
forEach()
```

when you genuinely need a terminal side effect.

---

# 15. Mistake: Using `reduce()` for Everything

`reduce()` is powerful but often misused.

### Bad

```java
String result =
        names.stream()
                .reduce(
                        "",
                        (a, b) -> a + "," + b
                );
```

Repeated string concatenation can be inefficient.

### Better

```java
String result =
        names.stream()
                .collect(Collectors.joining(","));
```

Use specialized collectors when the operation naturally represents a collection or aggregation.

---

# 16. Mistake: Misusing `reduce()` with Mutable State

Avoid:

```java
List<String> result =
        users.stream()
                .reduce(
                        new ArrayList<>(),
                        (list, user) -> {
                            list.add(user.name());
                            return list;
                        },
                        (a, b) -> {
                            a.addAll(b);
                            return a;
                        }
                );
```

This mixes reduction with mutation and makes semantics harder to understand.

### Better

```java
List<String> result =
        users.stream()
                .map(User::name)
                .toList();
```

Or:

```java
List<String> result =
        users.stream()
                .map(User::name)
                .collect(Collectors.toList());
```

---

# 17. Mistake: Using `Optional` as a Field

Avoid:

```java
class User {

    private Optional<String> middleName;
}
```

This often adds unnecessary complexity to the domain model and serialization frameworks.

Prefer:

```java
class User {

    private String middleName;
}
```

and expose absence explicitly where appropriate:

```java
Optional<String> middleName() {
    return Optional.ofNullable(middleName);
}
```

The exact choice depends on the domain and framework.

---

# 18. Mistake: Using `Optional` as a Method Parameter

Avoid:

```java
void createUser(Optional<String> name)
```

Usually prefer:

```java
void createUser(String name)
```

or:

```java
void createUser(String name, String nickname)
```

depending on the API semantics.

`Optional` is generally most useful for expressing an optional return value.

---

# 19. Mistake: Calling `get()` Without Checking

This defeats the purpose of `Optional`.

### Bad

```java
User user = userRepository.findById(id).get();
```

This can throw:

```text
NoSuchElementException
```

### Better

```java
User user =
        userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id));
```

Now the failure behavior is explicit.

---

# 20. Mistake: Misusing `isPresent()` + `get()`

Avoid:

```java
Optional<User> optional = findUser(id);

if (optional.isPresent()) {
    User user = optional.get();
    process(user);
}
```

Prefer:

```java
findUser(id)
        .ifPresent(this::process);
```

Or, when a value is required:

```java
User user =
        findUser(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id));
```

---

# 21. Mistake: Confusing `orElse()` and `orElseGet()`

### Potentially Expensive

```java
user.orElse(createExpensiveDefault());
```

The default expression is evaluated eagerly.

### Lazy

```java
user.orElseGet(this::createExpensiveDefault);
```

The default is created only when necessary.

This matters when the fallback:

* Performs computation
* Allocates objects
* Calls another service
* Performs database access

---

# 22. Mistake: Using `Optional` Everywhere

Bad:

```java
Optional<String> value1;
Optional<Integer> value2;
Optional<User> value3;
Optional<Address> value4;
Optional<Account> value5;
```

Optional should communicate meaningful absence.

Using it everywhere can make code:

* Verbose
* Harder to read
* Difficult to integrate with frameworks
* More complex to debug

### Rule

> Use Optional where it improves the API contract, not simply because null exists.

---

# 23. Mistake: Deeply Nested Optional Chains

This can become difficult to read:

```java
user.getAddress()
        .flatMap(Address::getCity)
        .flatMap(City::getCountry)
        .flatMap(Country::getCurrency)
        .map(Currency::code)
        .orElse("UNKNOWN");
```

A short chain may be fine.

But when business logic becomes complicated, extracting methods often improves readability.

```java
String currencyCode =
        resolveCurrencyCode(user)
                .orElse("UNKNOWN");
```

---

# 24. Mistake: Using Lambdas for Complex Business Logic

Avoid:

```java
processor.process(user,
        u -> {
            if (...) {
                ...
            } else if (...) {
                ...
            } else if (...) {
                ...
            }

            ...
        });
```

Large lambdas are difficult to read and test.

### Better

Extract a named method:

```java
processor.process(user, this::processUser);
```

Then:

```java
private Result processUser(User user) {
    ...
}
```

Named methods provide meaningful names and easier debugging.

---

# 25. Mistake: Overusing Method References

Method references are useful:

```java
users.map(User::name);
```

But this:

```java
service.process(this::validate,
                this::normalize,
                this::transform,
                this::enrich,
                this::persist);
```

can become difficult to understand if the methods have unclear semantics.

Choose method references based on readability, not because they look more "functional."

---

# 26. Mistake: Capturing Mutable State in Lambdas

Example:

```java
int total = 0;

orders.forEach(order -> {
    // total++; // not allowed
});
```

Java prevents mutation of local variables captured by lambdas unless they are effectively final.

Developers sometimes work around this with mutable holders:

```java
AtomicInteger total = new AtomicInteger();

orders.forEach(order ->
        total.addAndGet(order.amount()));
```

This may technically work but can be a code smell when the operation is simply an aggregation.

### Better

```java
int total =
        orders.stream()
                .mapToInt(Order::amount)
                .sum();
```

---

# 27. Mistake: Using `AtomicInteger` as a Lambda Workaround

This:

```java
AtomicInteger counter =
        new AtomicInteger();

items.forEach(item ->
        counter.incrementAndGet());
```

is often used only because:

```java
int counter;
```

cannot be mutated inside the lambda.

Ask whether the operation should instead be:

```java
long count = items.stream().count();
```

or:

```java
int count =
        items.stream()
                .mapToInt(...)
                .sum();
```

Do not introduce concurrency primitives merely to bypass lambda restrictions.

---

# 28. Mistake: Hidden Side Effects in Functions

Consider:

```java
Function<Order, Order> process =
        order -> {
            database.save(order);
            metrics.increment("orders");
            return transform(order);
        };
```

The type:

```java
Function<Order, Order>
```

looks like a transformation.

But the function also:

* Writes to a database
* Modifies metrics

This makes the function's behavior misleading.

### Better

Separate:

```text
Pure Transformation
        +
Explicit Side Effects
```

---

# 29. Mistake: Assuming Pure Functions Solve Everything

Pure functions help with deterministic computation.

They do not automatically solve:

* Distributed transactions
* Database consistency
* Network failures
* Retries
* Timeouts
* Message ordering
* Idempotency
* Authentication
* Authorization
* Resource limits

Functional programming is one design tool within a larger system architecture.

---

# 30. Mistake: Ignoring Exception Handling in Functional Pipelines

This can become awkward:

```java
files.stream()
        .map(file -> readFile(file))
        .toList();
```

when:

```java
readFile()
```

throws a checked exception.

Do not create unnecessarily complicated exception wrappers simply to force everything into a Stream.

Sometimes a loop provides a cleaner error-handling model.

Alternatively, define a carefully designed functional abstraction for operations that may fail.

---

# 31. Mistake: Treating Exceptions as Data Everywhere

Functional error handling can model failures explicitly.

However, converting every exception into:

```java
Result<T, Error>
```

or a custom wrapper can make ordinary Java code excessively complicated.

Use explicit result types when failure is part of the expected business outcome.

Use exceptions where they appropriately represent unexpected or exceptional failures.

---

# 32. Mistake: Excessive Function Composition

Function composition can be elegant:

```java
Function<A, B> pipeline =
        validate
                .andThen(normalize)
                .andThen(transform)
                .andThen(enrich);
```

But excessive composition can make debugging difficult.

A production developer should be able to answer:

```text
Where did this value change?
Which function failed?
What data entered this function?
What data came out?
```

If composition makes those answers difficult, simplify the design.

---

# 33. Mistake: Treating Immutability as Absolute

Immutability is useful, but not every object needs to be deeply immutable.

For example, creating multiple copies of a huge object graph for every minor update can create unnecessary overhead.

The practical goal is:

> Use immutability where it reduces complexity and shared-state risk.

Use controlled mutation when it is:

* Local
* Encapsulated
* Well understood
* Performance justified
* Not exposing unsafe shared state

---

# 34. Mistake: Ignoring Mutable Collections Inside Immutable Objects

Consider:

```java
public record User(
        String name,
        List<String> roles
) {}
```

The record itself is immutable in terms of field references.

But:

```java
roles.add("ADMIN");
```

may still mutate the underlying list.

This is **shallow immutability**, not deep immutability.

For stronger immutability:

```java
public record User(
        String name,
        List<String> roles
) {

    public User {
        roles = List.copyOf(roles);
    }
}
```

Now the internal list cannot be modified through the supplied reference.

---

# 35. Mistake: Using Mutable Objects in Parallel Pipelines

Bad:

```java
Map<String, Integer> counts =
        new HashMap<>();

items.parallelStream()
        .forEach(item ->
                counts.merge(
                        item.category(),
                        1,
                        Integer::sum
                ));
```

The map is not safely shared across concurrent operations.

### Better

Use an appropriate collector:

```java
Map<String, Long> counts =
        items.parallelStream()
                .collect(
                        Collectors.groupingByConcurrent(
                                Item::category,
                                Collectors.counting()
                        )
                );
```

The correct collector depends on ordering and concurrency requirements.

---

# 36. Mistake: Ignoring Ordering Requirements

Some operations preserve encounter order.

Others may not require it.

If ordering is not important, requiring unnecessary ordering can restrict optimization.

For example:

```java
parallelStream()
        .forEachOrdered(...)
```

may impose ordering constraints.

Ask:

> Does the business requirement actually require order?

If not, do not introduce unnecessary ordering guarantees.

---

# 37. Mistake: Overusing `collect()`

Sometimes developers use collectors even when simpler operations exist.

Instead of:

```java
long count =
        users.stream()
                .collect(Collectors.counting());
```

prefer:

```java
long count =
        users.stream()
                .count();
```

Use the most direct API for the operation.

---

# 38. Mistake: Using `collect(toList())` When `toList()` Is Enough

Modern Java provides:

```java
List<User> users =
        stream.toList();
```

This can be clearer than:

```java
List<User> users =
        stream.collect(Collectors.toList());
```

However, the two APIs have different mutability characteristics.

Do not blindly replace one with the other.

Understand whether downstream code requires a mutable list.

---

# 39. Mistake: Ignoring Null Handling

Functional programming does not eliminate nulls.

This can still fail:

```java
users.stream()
        .map(User::getAddress)
        .map(Address::getCity)
        .toList();
```

if:

```text
User → null Address
```

or:

```text
Address → null City
```

Potential solutions include:

* Validating domain invariants
* Using `Optional` appropriately
* Normalizing data
* Handling null at system boundaries

Avoid creating deeply nested null-handling expressions everywhere.

---

# 40. Mistake: Functional Code That Hides Domain Meaning

Compare:

```java
result = data.stream()
        .filter(x -> x.a() > 10)
        .filter(x -> x.b() != null)
        .map(x -> x.c() * x.d())
        .reduce(0, Integer::sum);
```

with:

```java
result =
        eligibleTransactions(transactions)
                .stream()
                .map(this::calculateTransactionValue)
                .mapToInt(Integer::intValue)
                .sum();
```

The second version exposes domain concepts:

```text
eligibleTransactions
calculateTransactionValue
```

### Production Rule

> Functional code should express domain intent, not just technical operations.

---

# 41. Mistake: Premature Micro-Optimization

Examples:

* Avoiding every lambda
* Replacing every Stream with a loop
* Avoiding Optional everywhere
* Manually optimizing allocation without profiling
* Using parallel streams because the CPU has many cores

These changes can increase complexity without solving a real problem.

Correct process:

```text
Problem
  ↓
Measure
  ↓
Profile
  ↓
Optimize
  ↓
Benchmark
  ↓
Validate
```

---

# 42. Mistake: Ignoring Debuggability

Highly composed functional code can make stack traces and debugging less intuitive.

When debugging becomes difficult:

* Extract named methods
* Introduce intermediate variables
* Add meaningful domain objects
* Add targeted logging at boundaries
* Simplify the pipeline

Readable production code is more valuable than clever code.

---

# 43. Mistake: Using Functional Programming as an Ideology

This is perhaps the biggest anti-pattern.

Bad mindset:

> "Functional programming is better, therefore everything should be functional."

Better mindset:

> "Functional programming gives me useful tools. I will use them where they improve the design."

Production Java often looks like:

```text
Object-Oriented Architecture
          +
Functional Business Logic
          +
Imperative Infrastructure
          +
Controlled Mutation
          +
Concurrency Primitives
```

This hybrid approach is often more practical than enforcing one paradigm everywhere.

---

# 44. A Better Functional Programming Decision Framework

Before introducing a functional abstraction, ask:

```text
1. Does it make the code clearer?
        ↓
2. Does it represent the problem naturally?
        ↓
3. Does it reduce mutable state?
        ↓
4. Does it improve testability?
        ↓
5. Does it preserve important performance characteristics?
        ↓
6. Can another engineer understand it easily?
        ↓
7. Is the abstraction justified by the domain?
```

If several answers are "No", prefer a simpler implementation.

---

# 45. Production Code Review Checklist

When reviewing functional Java code:

* [ ] Is the Stream actually improving readability?
* [ ] Are side effects explicit?
* [ ] Is `peek()` being misused?
* [ ] Is external mutable state being modified?
* [ ] Is there shared mutable state?
* [ ] Is `parallelStream()` actually justified?
* [ ] Are blocking operations inside the pipeline?
* [ ] Are database calls hidden inside streams?
* [ ] Are network calls hidden inside streams?
* [ ] Is `Optional` being used appropriately?
* [ ] Is `Optional.get()` avoided?
* [ ] Is `orElseGet()` preferable to `orElse()`?
* [ ] Are lambdas small and readable?
* [ ] Are complex lambdas extracted into named methods?
* [ ] Is `reduce()` being used appropriately?
* [ ] Could a specialized collector be clearer?
* [ ] Are stateful operations necessary?
* [ ] Is algorithmic complexity acceptable?
* [ ] Are unnecessary allocations being created?
* [ ] Has performance actually been measured?

---

# 46. SDE-1 Interview Questions

### Q1. Should every loop be replaced with a Stream?

No. Streams should be used when they make data transformation or aggregation clearer.

### Q2. What is wrong with modifying an external list inside `forEach()`?

It introduces side effects and shared mutable state, which can make code harder to reason about and unsafe with parallel execution.

### Q3. Why should `peek()` not normally be used for business logic?

Because it is intended primarily for observing stream elements and can hide side effects inside a lazy pipeline.

### Q4. What is the problem with `Optional.get()`?

It can throw `NoSuchElementException` when the value is absent.

### Q5. Why use `map()` instead of `forEach()` for transformation?

`map()` explicitly represents a transformation and produces a new stream, while `forEach()` is intended for terminal processing and side effects.

---

# 47. SDE-2 Interview Questions

### Q1. What are common Stream API anti-patterns?

Common examples include:

* Long unreadable pipelines
* Side effects inside streams
* Database calls inside streams
* Network calls inside streams
* Unnecessary parallel streams
* Misusing `reduce()`
* Using `peek()` for business logic
* Repeated traversals
* Ignoring algorithmic complexity

### Q2. When would you choose a loop instead of a Stream?

When the control flow is complex, the imperative implementation is clearer, or profiling demonstrates a meaningful performance requirement.

### Q3. Why is mutable state dangerous in parallel streams?

Multiple threads can access the same state concurrently, causing race conditions, inconsistent results, or data corruption.

### Q4. What is wrong with using `AtomicInteger` inside a Stream?

It may be used as a workaround for mutable local state rather than expressing the computation using proper stream operations such as `sum()`, `count()`, or `reduce()`.

### Q5. How would you improve a long Stream pipeline?

Extract domain-specific operations into named methods, split the pipeline into meaningful stages, remove unnecessary operations, and ensure that side effects occur explicitly at appropriate boundaries.

---

# 48. SDE-3 Interview Questions

### Q1. How would you review functional code in a production-critical service?

I would evaluate:

```text
Correctness
    ↓
Domain Clarity
    ↓
Side Effects
    ↓
Concurrency
    ↓
Resource Usage
    ↓
Algorithmic Complexity
    ↓
Performance
    ↓
Observability
    ↓
Maintainability
```

The objective would not be to maximize functional programming usage.

It would be to ensure that the abstraction improves the system.

---

### Q2. How would you migrate imperative legacy code toward functional design?

I would not perform a wholesale rewrite.

Instead:

```text
Identify Business Logic
        ↓
Extract Pure Functions
        ↓
Introduce Immutable Models
        ↓
Isolate Infrastructure
        ↓
Add Tests
        ↓
Refactor Incrementally
        ↓
Measure
```

This reduces migration risk.

---

### Q3. How would you detect functional programming anti-patterns during code review?

Look for signals such as:

* Long Stream chains
* `peek()` containing side effects
* External mutable collections
* `AtomicInteger` used for simple aggregation
* Database/network calls inside streams
* `parallelStream()` without justification
* Deep Optional chains
* Complex nested lambdas
* Generic functions hiding domain logic
* Excessive object copying
* Functional abstractions that make debugging difficult

---

### Q4. Is functional programming always better for concurrency?

No.

Functional principles can reduce shared mutable state and make independent computation easier to execute concurrently, but concurrency still requires careful handling of:

* Thread pools
* Resource limits
* Ordering
* Backpressure
* Synchronization
* Failure handling
* Timeouts
* Retries

---

### Q5. How do you balance functional purity with production side effects?

Keep the core business logic as pure as practical and isolate side effects at system boundaries.

For example:

```text
Repository Read
      ↓
Pure Business Decision
      ↓
State Transformation
      ↓
Repository Write
      ↓
Event Publication
```

This provides the benefits of functional design without pretending that a production system has no side effects.

---

# 49. Quick Revision

### Anti-Pattern #1

```text
Every loop → Stream
```

**Fix:** Use the clearest abstraction.

---

### Anti-Pattern #2

```text
Stream → Side Effects
```

**Fix:** Keep transformations pure where practical.

---

### Anti-Pattern #3

```text
parallelStream() → Automatic Performance
```

**Fix:** Measure and understand workload characteristics.

---

### Anti-Pattern #4

```text
Optional.get()
```

**Fix:** Use `orElse`, `orElseGet`, `orElseThrow`, `map`, or `ifPresent` appropriately.

---

### Anti-Pattern #5

```text
Stream → Database Call
```

**Fix:** Avoid N+1 operations and prefer bulk access.

---

### Anti-Pattern #6

```text
Complex Lambda
```

**Fix:** Extract a named method.

---

### Anti-Pattern #7

```text
Functional Programming Everywhere
```

**Fix:** Use the right paradigm for the problem.

---

# 50. Key Takeaways

The most important production lessons are:

```text
Functional Programming
        ↓
Not About Eliminating Loops
        ↓
Not About Eliminating Objects
        ↓
Not About Eliminating Exceptions
        ↓
Not About Eliminating Mutation Completely
        ↓
Not About Using Streams Everywhere
        ↓
It Is About Better Control of
State + Data + Side Effects
```

Remember these principles:

> **Use Streams for transformations, not because loops are "bad".**

> **Avoid hidden side effects.**

> **Do not use parallel streams as a generic concurrency mechanism.**

> **Do not hide expensive I/O inside functional pipelines.**

> **Use Optional to communicate meaningful absence, not everywhere.**

> **Prefer domain-oriented functions over clever generic compositions.**

> **Optimize based on measurements, not assumptions.**

> **Choose simplicity over functional purity when simplicity produces better production code.**

The strongest functional Java code is not the code that contains the most lambdas.

It is the code where **the functional abstraction makes the system easier to understand, test, maintain, and operate**.

---

# 51. Related Topics

* [Functional Programming in Production](./42-Functional-Programming-in-Production.md)
* [Performance Considerations](./43-Performance-Considerations.md)
* [Pure Functions](../01-Fundamentals/04-Pure-Functions.md)
* [Immutability](../01-Fundamentals/06-Immutability.md)
* [Side Effects](../01-Fundamentals/07-Side-Effects.md)
* [Function Composition](../01-Fundamentals/10-Function-Composition.md)
* [Lambda Expressions](../02-Java-Functional-Features/11-Lambda-Expressions.md)
* [Functional Interfaces](../02-Java-Functional-Features/12-Functional-Interfaces.md)
* [Stream API Fundamentals](../03-Stream-API/17-Stream-API-Fundamentals.md)
* [Stream Operations](../03-Stream-API/18-Stream-Operations.md)
* [Parallel Streams](../03-Stream-API/31-Parallel-Streams.md)
* [Optional Best Practices](../04-Optional/35-Optional-Best-Practices.md)
* [Functional Programming with Concurrency](./39-Functional-Programming-with-Concurrency.md)
* [Immutability and Concurrency](./40-Immutability-and-Concurrency.md)
* [Functional Programming and Design Patterns](./41-Functional-Programming-and-Design-Patterns.md)
* [Functional Programming Interview Questions](./45-Functional-Programming-Interview-Questions.md)

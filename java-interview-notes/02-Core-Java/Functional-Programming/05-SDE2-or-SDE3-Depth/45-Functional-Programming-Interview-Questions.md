# Functional Programming Interview Questions

## 1. Overview

Functional Programming is an important part of modern Java interviews, especially from **SDE-2 onward**.

Interviewers usually do not focus only on syntax such as:

```java
stream()
lambda
map()
filter()
reduce()
Optional
```

At higher levels, they evaluate whether you understand:

* Why functional programming exists
* Functional programming principles
* Pure functions
* Immutability
* Side effects
* Function composition
* Lambda expressions
* Functional interfaces
* Stream execution
* Lazy evaluation
* Collectors
* Optional
* Parallel streams
* Performance
* Concurrency
* Production trade-offs

The most important progression is:

```text
SDE-1
  ↓
API Knowledge
  ↓
SDE-2
  ↓
Conceptual Understanding
  ↓
SDE-3
  ↓
Design + Trade-offs + Production Reasoning
```

---

# 2. Interview Preparation Strategy

For every topic, prepare at three levels:

```text
Level 1 → What is it?
Level 2 → How does it work?
Level 3 → When should / shouldn't I use it?
```

For SDE-3, add:

```text
Level 4 → What are the trade-offs at scale?
```

Example:

### Stream

```text
SDE-1:
What is a Stream?

SDE-2:
How does lazy execution work?

SDE-3:
What are the performance and concurrency implications
of using Streams in a high-throughput service?
```

---

# 3. Functional Programming Fundamentals

## Q1. What is Functional Programming?

Functional programming is a programming paradigm that emphasizes:

* Functions
* Immutable data
* Declarative transformations
* Pure computation
* Minimizing side effects
* Function composition

Instead of describing every state mutation, functional code often describes **what transformation should happen**.

---

## Q2. Is Java a functional programming language?

Java is a **multi-paradigm language**.

It supports:

* Object-oriented programming
* Imperative programming
* Generic programming
* Functional programming

Java added major functional programming capabilities through Java 8, including:

* Lambda expressions
* Functional interfaces
* Method references
* Stream API

Modern Java versions continue expanding these capabilities.

---

## Q3. What are the core principles of functional programming?

Common principles include:

```text
Pure Functions
Immutability
Referential Transparency
First-Class Functions
Higher-Order Functions
Function Composition
Minimal Side Effects
Declarative Data Processing
```

---

## Q4. What is a pure function?

A pure function:

1. Produces the same output for the same input.
2. Does not produce observable side effects.

Example:

```java
int square(int value) {
    return value * value;
}
```

This is pure.

---

## Q5. Give an example of an impure function.

```java
private int counter = 0;

int next() {
    return ++counter;
}
```

The result depends on external mutable state.

Therefore:

```text
same input
    ↓
different state
    ↓
potentially different output
```

---

## Q6. Why are pure functions useful?

They provide:

* Deterministic behavior
* Easier testing
* Easier debugging
* Safer reuse
* Easier reasoning
* Better composability
* Easier parallel execution

---

## Q7. What is referential transparency?

An expression is referentially transparent when it can be replaced by its resulting value without changing program behavior.

For example:

```java
int square(int x) {
    return x * x;
}
```

Then:

```java
square(5)
```

can conceptually be replaced with:

```java
25
```

without changing the behavior.

---

## Q8. What is a side effect?

A side effect is an observable interaction beyond simply computing and returning a value.

Examples:

```text
Database write
File write
Network request
Logging
Changing shared state
Updating a global variable
Sending a message
```

---

## Q9. Is logging a side effect?

Yes.

For example:

```java
int calculate(int x) {
    log.info("Calculating");
    return x * 2;
}
```

The return value may be deterministic, but logging is an observable side effect.

---

## Q10. Should production code eliminate all side effects?

No.

Production systems inherently need side effects:

```text
Database
Kafka
HTTP
Logging
Metrics
Cache
File System
```

The practical goal is:

> **Isolate and control side effects rather than eliminate them completely.**

---

# 4. Immutability

## Q11. What is immutability?

An immutable object cannot have its state changed after creation.

Example:

```java
record User(
        String id,
        String name
) {}
```

Instead of modifying the object, create another value.

---

## Q12. Why is immutability useful?

It can provide:

* Safer concurrency
* Easier reasoning
* Reduced shared-state problems
* Easier testing
* Safer caching
* Predictable behavior

---

## Q13. Is `final` enough to make an object immutable?

No.

Consider:

```java
final List<String> names = new ArrayList<>();
```

The reference cannot change:

```java
names = anotherList; // not allowed
```

But the list can still change:

```java
names.add("Pintu");
```

Therefore:

```text
final reference ≠ immutable object
```

---

## Q14. What is shallow vs deep immutability?

Shallow immutability means the object's references cannot change, but referenced objects may still be mutable.

Deep immutability means the entire reachable object graph is immutable.

Example:

```java
record User(List<String> roles) {}
```

The record is not necessarily deeply immutable because the list may be mutable.

---

## Q15. How can you make a collection field safer?

Use defensive copying:

```java
record User(List<String> roles) {

    public User {
        roles = List.copyOf(roles);
    }
}
```

Now the internal list cannot be modified through the original mutable collection.

---

# 5. First-Class and Higher-Order Functions

## Q16. What does it mean for functions to be first-class?

A language treats functions as first-class values when they can be:

* Assigned
* Passed as arguments
* Returned from functions
* Stored in data structures

Java supports this behavior through functional interfaces and lambdas.

---

## Q17. What is a higher-order function?

A higher-order function either:

* Accepts a function as an argument, or
* Returns a function.

Example:

```java
Function<Integer, Integer> createMultiplier(int factor) {
    return value -> value * factor;
}
```

---

## Q18. Is Java truly supporting first-class functions?

Java does not have standalone function types in the same way as some functional languages.

Instead, Java represents behavior using:

```text
Functional Interface
        +
Lambda
```

Example:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

---

# 6. Lambda Expressions

## Q19. What is a lambda expression?

A lambda is a concise way to represent behavior that can be passed to a functional interface.

Example:

```java
x -> x * 2
```

---

## Q20. What is the difference between a lambda and an anonymous class?

Anonymous class:

```java
Runnable task = new Runnable() {
    @Override
    public void run() {
        System.out.println("Running");
    }
};
```

Lambda:

```java
Runnable task =
        () -> System.out.println("Running");
```

Lambdas are more concise and interact differently with `this`.

---

## Q21. How does `this` behave inside a lambda?

Inside a lambda, `this` refers to the enclosing object.

Example:

```java
class Example {

    void execute() {

        Runnable task = () -> {
            System.out.println(this);
        };
    }
}
```

The lambda does not introduce a new `this` context.

---

## Q22. What variables can a lambda capture?

A lambda can capture local variables that are:

* `final`
* Effectively final

Example:

```java
int multiplier = 10;

Function<Integer, Integer> function =
        value -> value * multiplier;
```

`multiplier` must not be reassigned after capture.

---

## Q23. Why must captured local variables be effectively final?

Local variables live on the stack, while lambdas may outlive the method invocation.

Java captures the value rather than exposing the mutable local variable itself.

The effectively-final restriction avoids confusing mutable-local semantics.

---

# 7. Functional Interfaces

## Q24. What is a functional interface?

An interface with exactly one abstract method.

Example:

```java
@FunctionalInterface
interface Calculator {
    int calculate(int a, int b);
}
```

It can be used with a lambda:

```java
Calculator add =
        (a, b) -> a + b;
```

---

## Q25. Can a functional interface have default methods?

Yes.

It can contain:

* One abstract method
* Multiple default methods
* Multiple static methods

Example:

```java
@FunctionalInterface
interface Calculator {

    int calculate(int a, int b);

    default int square(int x) {
        return x * x;
    }
}
```

---

## Q26. Can a functional interface have methods inherited from `Object`?

Yes.

Methods corresponding to `Object` methods do not count as additional abstract methods for functional-interface purposes.

---

# 8. Built-in Functional Interfaces

## Q27. What is `Predicate<T>`?

Represents a boolean-valued function.

```java
Predicate<User> active =
        User::isActive;
```

Usage:

```java
active.test(user);
```

---

## Q28. What is `Function<T, R>`?

Represents:

```text
T → R
```

Example:

```java
Function<User, String> getName =
        User::name;
```

---

## Q29. What is `Consumer<T>`?

Consumes a value and returns nothing.

```java
Consumer<User> logger =
        user -> System.out.println(user.name());
```

---

## Q30. What is `Supplier<T>`?

Produces a value without taking an input.

```java
Supplier<User> supplier =
        User::new;
```

---

## Q31. Difference between `Function`, `Consumer`, `Predicate`, and `Supplier`

| Interface       | Input | Output  | Typical Usage  |
| --------------- | ----- | ------- | -------------- |
| `Function<T,R>` | T     | R       | Transformation |
| `Predicate<T>`  | T     | boolean | Condition      |
| `Consumer<T>`   | T     | void    | Side effect    |
| `Supplier<T>`   | None  | T       | Value creation |

---

# 9. Method References

## Q32. What is a method reference?

A method reference is a shorthand for certain lambda expressions.

Instead of:

```java
users.stream()
        .map(user -> user.name());
```

you can write:

```java
users.stream()
        .map(User::name);
```

---

## Q33. What are the types of method references?

Common forms:

```text
1. Static method
2. Instance method of a particular object
3. Instance method of an arbitrary object
4. Constructor reference
```

Examples:

```java
Math::abs
System.out::println
String::length
ArrayList::new
```

---

# 10. Function Composition

## Q34. What is function composition?

Combining multiple functions to create a larger function.

Example:

```java
Function<String, String> normalize =
        String::trim;

Function<String, String> lowercase =
        String::toLowerCase;

Function<String, String> normalized =
        normalize.andThen(lowercase);
```

---

## Q35. Difference between `compose()` and `andThen()`?

Given:

```java
Function<A, B> f;
Function<B, C> g;
```

`andThen()`:

```text
f → g
```

```java
f.andThen(g)
```

`compose()`:

```text
g → f
```

```java
f.compose(g)
```

---

# 11. Stream API Fundamentals

## Q36. What is a Stream?

A Stream is a sequence of elements supporting declarative data-processing operations.

Example:

```java
users.stream()
        .filter(User::isActive)
        .map(User::name)
        .toList();
```

A Stream is not a data structure.

---

## Q37. Does a Stream store data?

No.

A Stream represents a computation pipeline over a data source.

The source might be:

```text
Collection
Array
I/O source
Generator
Another Stream
```

---

## Q38. Can a Stream be reused?

No.

Once a terminal operation has been invoked, the Stream is consumed.

```java
Stream<User> stream = users.stream();

stream.count();

stream.toList(); // IllegalStateException
```

---

# 12. Intermediate vs Terminal Operations

## Q39. What are intermediate operations?

Operations that return another Stream.

Examples:

```text
filter()
map()
flatMap()
sorted()
distinct()
limit()
skip()
```

---

## Q40. What are terminal operations?

Operations that produce a final result or side effect.

Examples:

```text
collect()
toList()
reduce()
count()
forEach()
findFirst()
anyMatch()
```

---

## Q41. Why are intermediate operations lazy?

Because the Stream pipeline represents a computation that does not need to execute until a result is requested.

This enables:

* Short-circuiting
* Pipeline fusion
* Avoiding unnecessary work

---

# 13. Stream Laziness

## Q42. What does lazy evaluation mean in Streams?

Consider:

```java
Stream<User> stream =
        users.stream()
                .filter(User::isActive)
                .map(User::name);
```

The operations are not necessarily executed when the pipeline is created.

Execution starts when a terminal operation is invoked:

```java
stream.toList();
```

---

## Q43. Why is laziness useful?

It enables the Stream implementation to avoid unnecessary processing.

Example:

```java
users.stream()
        .filter(User::isActive)
        .findFirst();
```

Once the first matching user is found, processing can stop.

---

# 14. `map()` vs `filter()`

## Q44. Difference between `map()` and `filter()`?

`map()` transforms each element.

```java
users.stream()
        .map(User::name);
```

`filter()` selects elements.

```java
users.stream()
        .filter(User::isActive);
```

Conceptually:

```text
map:
A → B

filter:
A → boolean
```

---

# 15. `map()` vs `flatMap()`

## Q45. What is the difference?

`map()` produces one output per input.

```java
users.stream()
        .map(User::orders);
```

This may produce:

```text
Stream<List<Order>>
```

`flatMap()` flattens nested structures:

```java
users.stream()
        .flatMap(user -> user.orders().stream());
```

Result:

```text
Stream<Order>
```

---

## Q46. When should you use `flatMap()`?

Use it when each input element produces multiple elements and you want one flattened stream.

Common cases:

```text
List<List<T>>
List<User> → orders
Optional<Optional<T>>
Nested collections
```

---

# 16. `reduce()`

## Q47. What does `reduce()` do?

It combines stream elements into a single result.

Example:

```java
int sum =
        numbers.stream()
                .reduce(0, Integer::sum);
```

Conceptually:

```text
1 + 2 + 3 + 4
        ↓
10
```

---

## Q48. What makes a reduction suitable for parallel execution?

The operation should generally be:

* Associative
* Compatible with the identity value
* Suitable for independent partial results

For example:

```text
(a + b) + c = a + (b + c)
```

---

## Q49. Why is subtraction problematic for parallel reduction?

Because subtraction is not associative.

```text
(a - b) - c
```

is generally not equal to:

```text
a - (b - c)
```

Parallel reduction may therefore produce unexpected results.

---

# 17. `collect()` vs `reduce()`

## Q50. Difference between `collect()` and `reduce()`?

`reduce()` is generally used to combine values into one result.

`collect()` is designed for mutable result containers and more complex aggregation.

Example:

```java
int sum =
        numbers.stream()
                .reduce(0, Integer::sum);
```

versus:

```java
List<String> names =
        users.stream()
                .map(User::name)
                .collect(Collectors.toList());
```

---

# 18. Stateful vs Stateless Stream Operations

## Q51. What is a stateless operation?

An operation that can process an element without maintaining information about previously processed elements.

Examples:

```text
map()
filter()
```

---

## Q52. What is a stateful operation?

An operation that may need information about multiple elements.

Examples:

```text
sorted()
distinct()
```

Stateful operations can require additional memory or coordination.

---

# 19. Short-Circuiting

## Q53. What are short-circuiting Stream operations?

Operations that can stop processing before consuming the entire stream.

Examples:

```text
anyMatch()
allMatch()
noneMatch()
findFirst()
findAny()
limit()
```

---

## Q54. Why is `anyMatch()` often better than `filter().count() > 0`?

Compare:

```java
stream.filter(predicate).count() > 0;
```

with:

```java
stream.anyMatch(predicate);
```

`anyMatch()` directly expresses the requirement and can stop after the first match.

---

# 20. Collectors

## Q55. What is a Collector?

A Collector describes how Stream elements should be accumulated into a final result.

Examples:

```java
Collectors.toList()
Collectors.toSet()
Collectors.groupingBy(...)
Collectors.partitioningBy(...)
Collectors.joining(...)
```

---

## Q56. What is `groupingBy()` used for?

It groups elements based on a classifier.

Example:

```java
Map<String, List<User>> usersByCountry =
        users.stream()
                .collect(
                        Collectors.groupingBy(
                                User::country
                        )
                );
```

---

## Q57. Difference between `groupingBy()` and `partitioningBy()`?

`groupingBy()` can create multiple groups.

```text
country → users
```

`partitioningBy()` creates two groups based on a boolean condition:

```text
true  → matching
false → non-matching
```

---

# 21. Primitive Streams

## Q58. Why do primitive streams exist?

To reduce boxing/unboxing overhead when processing primitive values.

Examples:

```text
IntStream
LongStream
DoubleStream
```

---

## Q59. How would you calculate an integer sum efficiently?

```java
int sum =
        users.stream()
                .mapToInt(User::age)
                .sum();
```

---

# 22. Optional

## Q60. Why was `Optional` introduced?

Primarily to model the possible absence of a value and make APIs more explicit.

Example:

```java
Optional<User> findUser(String id);
```

This communicates:

```text
User may exist
        OR
User may not exist
```

---

## Q61. Difference between `of()` and `ofNullable()`?

```java
Optional.of(value)
```

expects a non-null value.

If value is null:

```text
NullPointerException
```

`ofNullable()` accepts null:

```java
Optional.ofNullable(value)
```

and produces:

```text
Optional.empty()
```

---

## Q62. Difference between `orElse()` and `orElseGet()`?

```java
optional.orElse(defaultValue);
```

evaluates the default eagerly.

```java
optional.orElseGet(this::createDefault);
```

evaluates it lazily when necessary.

---

## Q63. When should you use `orElseThrow()`?

When absence represents an error condition.

```java
User user =
        repository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id));
```

---

## Q64. Should Optional be used as a field?

Usually not by default.

It can introduce complexity for:

* Serialization
* Persistence
* Framework integration
* Domain modeling

Prefer using Optional where it provides a meaningful API contract.

---

# 23. Functional Exception Handling

## Q65. How do checked exceptions interact with lambdas?

Java's standard functional interfaces generally do not declare checked exceptions.

Therefore:

```java
files.stream()
        .map(file -> read(file));
```

can become problematic if:

```java
read(file)
```

throws a checked exception.

Possible solutions include:

* Handle the exception inside the lambda
* Wrap the exception
* Create custom functional interfaces
* Use a loop when it is clearer

---

## Q66. Should all exceptions be converted into functional result types?

No.

Use explicit result types when failure is an expected part of the domain.

Use exceptions when they appropriately represent exceptional technical failures.

---

# 24. Functional Programming and Concurrency

## Q67. Why can immutability help concurrency?

Immutable objects cannot be changed after creation.

Therefore, multiple threads can safely read the same object without synchronization for mutation.

---

## Q68. Does functional programming automatically make code thread-safe?

No.

Functional principles can reduce shared mutable state, but thread safety still depends on:

* Shared resources
* External systems
* Mutable collections
* Thread pools
* Synchronization
* Atomicity
* Resource management

---

## Q69. Why is shared mutable state dangerous?

Consider:

```java
int counter;
```

Multiple threads modifying it can create race conditions.

Functional programming encourages returning new values rather than mutating shared state.

---

# 25. Parallel Streams

## Q70. When should you use `parallelStream()`?

Potentially when:

* Work is CPU-intensive
* Tasks are independent
* Dataset is large enough
* Operations are suitable for parallel execution
* Performance has been measured

---

## Q71. When should you avoid parallel streams?

Avoid or carefully evaluate them for:

* Blocking I/O
* Small datasets
* Shared mutable state
* Strong ordering requirements
* Resource-constrained systems
* Workloads where parallelization overhead dominates

---

## Q72. Which thread pool does a parallel Stream normally use?

Parallel Streams normally use the common `ForkJoinPool`.

This is an important production consideration because unrelated workloads can potentially compete for common-pool resources.

---

# 26. Performance Questions

## Q73. Are Streams slower than loops?

There is no universal answer.

Streams can introduce abstraction overhead, but JVM optimizations can reduce some overhead.

Actual performance depends on:

* Dataset size
* Pipeline complexity
* Allocation
* JVM optimizations
* Work performed
* CPU characteristics

Benchmark representative workloads.

---

## Q74. What affects Stream performance?

Important factors include:

```text
Algorithm Complexity
Data Size
Operation Ordering
Stateful Operations
Allocation
Boxing
Short-Circuiting
Parallelism
Memory Locality
I/O
Garbage Collection
```

---

## Q75. How would you optimize a slow Stream pipeline?

I would:

1. Measure the problem.
2. Profile the application.
3. Identify the actual bottleneck.
4. Check algorithmic complexity.
5. Reorder operations where possible.
6. Remove unnecessary work.
7. Consider primitive streams.
8. Reduce unnecessary allocations.
9. Evaluate parallelism.
10. Benchmark the change.

---

# 27. Production Questions

## Q76. Should business logic be implemented entirely with Streams?

No.

Streams work well for transformations and aggregation, but complex business workflows may be clearer with ordinary methods and control flow.

---

## Q77. How would you use functional programming in a microservice?

A practical design is:

```text
Controller
    ↓
Application Layer
    ↓
Pure Business Logic
    ↓
Domain Result
    ↓
Repository / External Service
    ↓
Response
```

Keep infrastructure side effects outside the core business transformations where practical.

---

## Q78. How does functional programming improve testability?

Pure business logic can be tested without requiring:

* Database
* Kafka
* HTTP
* External services
* Application context

This results in faster and more deterministic tests.

---

## Q79. How can functional programming help distributed systems?

Functional principles can make transformations:

* Deterministic
* Composable
* Easier to retry
* Easier to test
* Easier to reason about

However, functional programming does not automatically solve distributed-system problems such as:

* Duplicate messages
* Ordering
* Network failures
* Eventual consistency
* Distributed transactions

---

# 28. Architecture and Design Questions

## Q80. How would you isolate side effects?

Use a structure such as:

```text
Input
 ↓
Validation
 ↓
Pure Business Rules
 ↓
State Transformation
 ↓
Database Write
 ↓
Event Publication
```

The pure logic remains independent of infrastructure.

---

## Q81. How would you introduce functional programming into a legacy Java system?

Do not rewrite everything.

Instead:

```text
Identify Business Logic
        ↓
Extract Pure Functions
        ↓
Reduce Shared Mutable State
        ↓
Introduce Immutable Models
        ↓
Isolate Side Effects
        ↓
Add Tests
        ↓
Refactor Incrementally
```

---

## Q82. What is the biggest mistake when adopting functional programming?

Treating it as an ideology rather than a tool.

The goal is not:

```text
Maximum Lambdas
```

The goal is:

```text
Maximum Clarity + Correctness + Maintainability
```

---

# 29. Scenario-Based Questions

## Q83. You have 1 million records and need to filter and transform them. Would you use Streams?

Possibly.

I would first determine:

* Where the data comes from
* Whether all records need to be in memory
* Whether filtering can be pushed to the database
* CPU cost of transformation
* Memory requirements
* Whether processing can be batched

The Stream itself is not the primary architectural decision.

---

## Q84. You need to call an external API for every element. Would you use `parallelStream()`?

Not automatically.

I would consider:

```text
Concurrency Limit
Timeout
Retry Policy
Rate Limit
Connection Pool
Backpressure
Failure Isolation
```

A controlled executor or asynchronous processing model may be more appropriate.

---

## Q85. A Stream pipeline is slow in production. What do you do?

Do not immediately replace it with a loop.

First:

```text
Observe
 ↓
Measure
 ↓
Profile
 ↓
Identify Bottleneck
 ↓
Optimize
 ↓
Benchmark
 ↓
Deploy
 ↓
Validate
```

The bottleneck may actually be a database query or network call.

---

## Q86. You see `AtomicInteger` inside a Stream. Is it wrong?

Not necessarily, but it is worth investigating.

Example:

```java
AtomicInteger count = new AtomicInteger();

items.forEach(item ->
        count.incrementAndGet());
```

If the intent is simply counting elements, use:

```java
long count = items.stream().count();
```

The atomic variable may indicate that the computation is being expressed incorrectly.

---

# 30. Code-Based Interview Questions

## Q87. What is wrong with this code?

```java
List<String> result = new ArrayList<>();

users.stream()
        .filter(User::isActive)
        .forEach(user -> result.add(user.name()));
```

### Answer

The stream is modifying external mutable state.

Prefer:

```java
List<String> result =
        users.stream()
                .filter(User::isActive)
                .map(User::name)
                .toList();
```

---

## Q88. What is wrong with this code?

```java
users.parallelStream()
        .forEach(user ->
                database.save(user));
```

### Answer

Potential problems include:

* Blocking database calls
* Uncontrolled concurrency
* Connection pool exhaustion
* Database overload
* Common ForkJoinPool usage
* Difficult failure handling

Parallel streams are not a general-purpose database concurrency mechanism.

---

## Q89. What is wrong with this code?

```java
User user =
        repository.findById(id).get();
```

### Answer

`get()` throws `NoSuchElementException` when the value is absent.

Prefer:

```java
User user =
        repository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(id));
```

---

## Q90. What is wrong with this code?

```java
optional.orElse(createExpensiveObject());
```

### Answer

The fallback expression is evaluated eagerly.

Prefer:

```java
optional.orElseGet(this::createExpensiveObject);
```

when lazy evaluation is desired.

---

# 31. Advanced SDE-3 Questions

## Q91. Is functional programming useful in high-scale distributed systems?

Yes, particularly for:

* Deterministic transformations
* Immutable state
* Business rules
* Event processing
* Concurrent computation
* Testability

But it must be combined with appropriate distributed-system techniques.

---

## Q92. How would you design an event-processing pipeline using functional principles?

Example:

```text
Event
 ↓
Deserialize
 ↓
Validate
 ↓
Normalize
 ↓
Enrich
 ↓
Apply Business Rules
 ↓
Create Domain Event
 ↓
Persist / Publish
```

Keep transformations deterministic where practical and isolate infrastructure operations.

---

## Q93. How do you handle retries with functional business logic?

Make the transformation deterministic and ensure side effects are appropriately idempotent.

For example:

```text
Input Event
    ↓
Pure Transformation
    ↓
Idempotent Side Effect
```

This makes retries easier to reason about.

---

## Q94. How does immutability affect distributed systems?

Immutable data can make:

* Event payloads safer to reason about
* State transitions clearer
* Concurrent processing easier
* Debugging simpler

But distributed systems still require explicit handling of:

* Ordering
* Duplication
* Consistency
* Failures
* Retries

---

## Q95. How would you balance functional purity with real-world side effects?

Keep the business core as pure as practical:

```text
          External World
                ↓
          Input / State
                ↓
       ┌─────────────────┐
       │  Pure Business  │
       │     Logic       │
       └─────────────────┘
                ↓
          Domain Result
                ↓
          External World
```

The boundaries handle effects.

---

# 32. Tricky Interview Questions

## Q96. Is `final List<T>` immutable?

No.

`final` prevents reassignment of the reference, not mutation of the object.

---

## Q97. Is `Stream` a collection?

No.

A collection stores data.

A Stream represents a computation over a data source.

---

## Q98. Can a Stream execute without a terminal operation?

Intermediate operations are lazy and generally require a terminal operation to trigger processing.

---

## Q99. Does `map()` modify the original collection?

No.

It produces another Stream containing transformed values.

Whether the mapped objects themselves are mutable is a separate question.

---

## Q100. Is `forEach()` always executed in encounter order?

For a sequential ordered stream, processing follows encounter order.

For parallel streams, `forEach()` does not guarantee encounter order.

If order matters:

```java
forEachOrdered(...)
```

may be used, with potential performance implications.

---

## Q101. Does `parallelStream()` always create new threads?

Parallel Streams use the ForkJoin framework and normally the common `ForkJoinPool`. Work may execute across multiple worker threads, but developers should not treat it as a simple "create N threads" abstraction.

---

## Q102. Can a pure function use a database?

A function that reads a database depends on external mutable state, so it is not generally considered pure.

Even if it does not modify the database, the result can change for the same input because the database state can change.

---

# 33. Compare-and-Explain Questions

## Q103. `map()` vs `flatMap()`

```text
map
A → B

flatMap
A → Stream<B>
then flatten
```

---

## Q104. `reduce()` vs `collect()`

```text
reduce
Many values → One value

collect
Many values → Result container / aggregation
```

---

## Q105. `findFirst()` vs `findAny()`

```text
findFirst
Preserves encounter-order semantics

findAny
Any matching element is acceptable
```

---

## Q106. `orElse()` vs `orElseGet()`

```text
orElse
Eager fallback evaluation

orElseGet
Lazy fallback evaluation
```

---

## Q107. Loop vs Stream

### Loop

Better when:

* Complex control flow
* Multiple mutable local variables
* Early breaks/continues
* Imperative logic is clearer

### Stream

Better when:

* Transforming data
* Filtering
* Mapping
* Aggregating
* Grouping
* Declarative processing improves readability

---

# 34. Production Design Exercise

## Scenario

You are processing payment transactions:

```text
10 million transactions/day
```

Requirements:

* Validate transactions
* Calculate fees
* Detect suspicious transactions
* Persist results
* Publish events

### Question

How would you use functional programming?

### Strong Answer

Separate deterministic business logic:

```text
Transaction
      ↓
validate()
      ↓
calculateFee()
      ↓
evaluateRisk()
      ↓
createDecision()
```

from infrastructure:

```text
Database
Kafka
External Risk Service
Metrics
Logging
```

Use immutable domain values where practical.

Use functional transformations for deterministic calculations.

Do not blindly use:

```java
parallelStream()
```

for database or network operations.

Measure throughput, latency, memory, and CPU before optimizing.

---

# 35. Interviewer's Expected SDE-Level Progression

## SDE-1

Expected:

```text
Lambda
Functional Interfaces
Stream API
map
filter
reduce
collect
Optional
Basic immutability
```

---

## SDE-2

Expected:

```text
Pure Functions
Side Effects
Function Composition
Stream Laziness
Pipeline Execution
Collectors
Parallel Streams
Optional Trade-offs
Performance
Concurrency
Production Usage
```

---

## SDE-3

Expected:

```text
Functional Architecture
Immutability Strategy
State Isolation
Concurrency Model
Performance Trade-offs
Distributed Systems
Event Processing
Failure Handling
Idempotency
Backpressure
Production Migration
Observability
System-Level Trade-offs
```

---

# 36. Rapid-Fire Revision

Before an interview, make sure you can answer these quickly:

```text
What is Functional Programming?
What is a pure function?
What is referential transparency?
What is a side effect?
Why is immutability useful?
Is Java purely functional?
What is a functional interface?
What is a lambda?
What is a closure?
What is variable capture?
What is Function<T,R>?
What is Predicate<T>?
What is Consumer<T>?
What is Supplier<T>?
What is method reference?
What is function composition?
What is a Stream?
Is Stream a collection?
What is lazy evaluation?
What is an intermediate operation?
What is a terminal operation?
map vs filter?
map vs flatMap?
reduce vs collect?
What is short-circuiting?
What is a stateful Stream operation?
What is groupingBy?
What is partitioningBy?
Why primitive streams?
What is Optional?
of vs ofNullable?
orElse vs orElseGet?
Why avoid Optional.get()?
Should Optional be a field?
How does lambda capture work?
Why must captured variables be effectively final?
When should you use parallelStream()?
Why can parallelStream() be dangerous?
How does immutability help concurrency?
How do you handle checked exceptions in lambdas?
How would you isolate side effects?
How would you optimize a Stream pipeline?
When would you choose a loop?
How would you introduce FP into a legacy system?
How does FP help distributed systems?
What are common FP anti-patterns?
```

---

# 37. SDE-2 Must-Know Questions

If time is limited, prioritize these:

```text
1. Pure function vs impure function
2. Immutability and thread safety
3. Side effects
4. Lambda and functional interface
5. Function vs Predicate vs Consumer vs Supplier
6. map vs flatMap
7. reduce vs collect
8. Lazy Stream execution
9. Stateful vs stateless operations
10. Short-circuiting
11. groupingBy / partitioningBy
12. Parallel streams
13. Optional best practices
14. orElse vs orElseGet
15. Functional exception handling
16. Stream performance
17. Functional programming + concurrency
18. Functional programming in production
19. Common anti-patterns
20. When not to use functional programming
```

---

# 38. SDE-3 Must-Know Questions

Prioritize these for senior-level interviews:

```text
1. How does FP reduce shared mutable state?
2. How would you isolate side effects?
3. How would you introduce FP into a legacy system?
4. How does immutability affect concurrency?
5. How would you design a functional event-processing pipeline?
6. How does FP help retryability?
7. How does FP interact with idempotency?
8. When are parallel streams inappropriate?
9. How would you control concurrency for external APIs?
10. How would you optimize a large functional pipeline?
11. How would you reason about allocation and GC?
12. How do you balance purity and production requirements?
13. How does FP fit into microservice architecture?
14. How does FP interact with distributed systems?
15. What are the trade-offs of immutable data?
16. How do you prevent functional abstractions from hurting readability?
17. When should imperative code be preferred?
18. How do you benchmark functional code?
19. How would you debug a complex functional pipeline?
20. What functional programming principles would you actually enforce in a production codebase?
```

---

# 39. Final Interview Mental Model

When you encounter a Functional Programming question, think in this order:

```text
                  Functional Programming
                           │
             ┌─────────────┴─────────────┐
             ↓                           ↓
          Principles                   Java
             │                           │
       ┌─────┼─────┐             ┌──────┼──────┐
       ↓     ↓     ↓             ↓      ↓      ↓
     Pure  Immutable Side      Lambda Stream Optional
    Func     Data   Effects
       │       │       │           │
       └───────┼───────┘           │
               ↓                   ↓
          Predictability      Composition
               │                   │
               └────────┬──────────┘
                        ↓
                   Concurrency
                        ↓
                   Performance
                        ↓
                   Production
                        ↓
                 Trade-offs
```

The strongest interview answer is rarely:

> "This is how the API works."

A stronger SDE-2/SDE-3 answer is:

> "This is how it works, this is why the abstraction exists, these are its trade-offs, this is when I would use it, this is when I would avoid it, and this is how I would reason about it in production."

---

# 40. Final Takeaways

Remember these principles:

```text
Functional Programming ≠ Streams Everywhere

Pure Functions → Predictability

Immutability → Reduced Shared State

Composition → Reusable Logic

Streams → Declarative Data Processing

Optional → Explicit Absence

Collectors → Structured Aggregation

Parallel Streams → Specialized Tool, Not Generic Concurrency

Functional Programming → Not Automatic Performance

Production FP → Controlled Side Effects + Clear Boundaries
```

The ultimate goal is:

> **Use functional programming to make software easier to reason about, test, compose, and operate—not merely to make the code look functional.**

For SDE-2/SDE-3 interviews, always move beyond **"what API does this?"** toward:

```text
What?
  ↓
Why?
  ↓
How?
  ↓
Trade-offs?
  ↓
When to use?
  ↓
When not to use?
  ↓
Production impact?
```

That is the level of reasoning expected from an engineer designing and operating production systems.

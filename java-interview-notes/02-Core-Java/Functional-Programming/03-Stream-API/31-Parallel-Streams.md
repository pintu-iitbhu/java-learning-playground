# Parallel Streams

## 1. Overview

A **Parallel Stream** allows a Stream pipeline to process elements concurrently using multiple threads.

Java provides two common ways to create a parallel Stream:

```java
numbers.parallelStream();
```

and:

```java
numbers.stream()
       .parallel();
```

Example:

```java
List<Integer> result = numbers.parallelStream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 2)
        .toList();
```

Conceptually:

```text
                    Source
                      ↓
                 Split / Partition
                 ↙             ↘
             Partition A    Partition B
                ↓               ↓
             Worker          Worker
                ↓               ↓
             Partial         Partial
             Result          Result
                 ↘             ↙
                   Combine
                      ↓
                    Result
```

Parallel Streams are built on top of the Java Stream API and use the **Fork/Join framework** for parallel execution.

---

## 2. Why Does Parallel Stream Exist?

Sequential Streams process elements sequentially:

```java
numbers.stream()
        .map(this::expensiveOperation)
        .toList();
```

Parallel Streams allow independent work to be processed concurrently:

```java
numbers.parallelStream()
        .map(this::expensiveOperation)
        .toList();
```

Parallel execution can be useful when:

* The dataset is sufficiently large.
* Operations are computationally expensive.
* Individual elements can be processed independently.
* The workload can be efficiently split.
* The overhead of parallel execution is smaller than the performance benefit.

However:

> **Parallel Stream does not automatically mean faster execution.**

For small datasets or cheap operations, parallelization overhead can make the code slower.

---

## 3. Creating a Parallel Stream

### Using `parallelStream()`

For collections:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

numbers.parallelStream()
        .map(n -> n * 2)
        .toList();
```

### Using `parallel()`

You can convert an existing Stream:

```java
numbers.stream()
        .parallel()
        .map(n -> n * 2)
        .toList();
```

### Checking Parallelism

```java
boolean parallel = numbers.stream()
        .parallel()
        .isParallel();
```

Result:

```text
true
```

---

## 4. Sequential vs Parallel Stream

### Sequential

```java
numbers.stream()
        .map(this::process)
        .toList();
```

Conceptually:

```text
1 → process
2 → process
3 → process
4 → process
5 → process
```

### Parallel

```java
numbers.parallelStream()
        .map(this::process)
        .toList();
```

Conceptually:

```text
Partition A        Partition B

1 → process        4 → process
2 → process        5 → process
3 → process
```

The exact execution order and thread assignment should not be assumed.

---

## 5. Parallel Stream Execution Model

A useful high-level model is:

```text
Source
  ↓
Spliterator
  ↓
Split source
  ↓
Multiple tasks
  ↓
Fork/Join worker threads
  ↓
Process partitions
  ↓
Combine results
```

The key components are:

### Source

Provides the elements.

### Spliterator

Traverses and potentially splits the source.

### Fork/Join Framework

Executes parallel tasks.

### Worker Threads

Perform processing on different partitions.

### Combination

Partial results are combined into the final result.

---

## 6. Role of `Spliterator`

A `Spliterator` is important for parallel Stream execution.

It provides operations for:

* Traversing elements.
* Splitting elements into partitions.
* Reporting source characteristics.

Example:

```java
Spliterator<Integer> spliterator =
        numbers.spliterator();
```

The important method for parallel processing is:

```java
trySplit()
```

Conceptually:

```text
Original Spliterator
        ↓
   trySplit()
     ↙    ↘
Part A   Part B
```

The framework can recursively split work into smaller tasks.

---

## 7. Fork/Join Framework

Parallel Streams use the Java Fork/Join infrastructure for executing parallel stream tasks.

Conceptually:

```text
Large Task
    ↓
 Split
  ↙   ↘
Task A Task B
  ↓      ↓
Split   Split
  ↓      ↓
Workers process tasks
    ↓
Results combined
```

The Fork/Join framework uses a pool of worker threads to execute these tasks.

By default, parallel Stream operations use the **common ForkJoinPool**.

---

## 8. Common ForkJoinPool

Parallel Streams normally execute using the common ForkJoinPool.

You can inspect its parallelism:

```java
ForkJoinPool.commonPool().getParallelism();
```

The common pool is shared by other framework components that use it.

This has important production implications.

For example, if a parallel Stream performs blocking operations, it can interfere with other work using the same common pool.

---

## 9. CPU-Bound vs I/O-Bound Work

Parallel Streams are generally more appropriate for **CPU-bound** work.

Example:

```java
numbers.parallelStream()
        .map(this::calculateHash)
        .toList();
```

This can potentially benefit from multiple CPU cores if the workload is sufficiently large and independent.

Be cautious with blocking I/O:

```java
users.parallelStream()
        .map(this::callExternalService)
        .toList();
```

This can be problematic because:

* Threads may block waiting for I/O.
* The common ForkJoinPool can become occupied.
* External services may be overloaded.
* Latency may become unpredictable.

For application-level I/O concurrency, explicit concurrency mechanisms are often more appropriate.

---

## 10. Parallel Stream Does Not Create One Thread Per Element

A common misconception is:

```text
1000 elements
↓
1000 threads
```

This is not how Parallel Streams work.

Instead:

```text
1000 elements
     ↓
Partitions / Tasks
     ↓
Limited worker threads
     ↓
Concurrent execution
```

The number of worker threads is limited by the execution framework and available parallelism.

---

## 11. Parallelism vs Concurrency

These concepts are related but different.

### Concurrency

Multiple tasks can make progress during overlapping periods.

### Parallelism

Multiple tasks execute simultaneously on multiple processing resources.

Parallel Streams are specifically designed to exploit parallel execution when possible.

Example:

```text
CPU Core 1 → Task A
CPU Core 2 → Task B
CPU Core 3 → Task C
CPU Core 4 → Task D
```

---

## 12. When Parallel Streams Can Help

Parallel Streams are more likely to be useful when:

```text
Large dataset
+
CPU-intensive operation
+
Independent elements
+
Efficient splitting
+
Low coordination cost
```

Example:

```java
long count = numbers.parallelStream()
        .filter(this::expensiveCalculation)
        .count();
```

If `expensiveCalculation()` consumes meaningful CPU time and the dataset is large enough, parallel execution may provide a benefit.

---

## 13. When Parallel Streams Can Hurt

Parallel Streams can be slower when:

```text
Small dataset
+
Cheap operation
+
High coordination overhead
```

Example:

```java
List<Integer> result = List.of(1, 2, 3, 4)
        .parallelStream()
        .map(n -> n * 2)
        .toList();
```

Creating and coordinating parallel tasks can cost more than simply processing four integers sequentially.

---

## 14. Parallel Stream Overhead

Parallel processing has costs:

* Task creation
* Source splitting
* Thread scheduling
* Context switching
* Synchronization
* Result combination
* Coordination
* Maintaining ordering when required

Therefore:

```text
Parallel Performance
=
Computation Benefit
-
Parallelization Overhead
```

The computation must be large enough to justify the overhead.

---

## 15. Stateless Operations and Parallelism

Operations such as:

```java
filter()
map()
flatMap()
```

are often easier to parallelize when the functions are independent and side-effect-free.

Example:

```java
List<Integer> result = numbers.parallelStream()
        .map(n -> n * n)
        .toList();
```

Each transformation depends only on its own input.

Conceptually:

```text
1 → square ┐
2 → square │
3 → square ├→ combine
4 → square │
5 → square ┘
```

---

## 16. Shared Mutable State

One of the biggest dangers of Parallel Streams is shared mutable state.

Bad:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .filter(n -> n > 10)
        .forEach(result::add);
```

Multiple worker threads may attempt to modify `result` concurrently.

`ArrayList` is not designed for concurrent modification.

This can result in:

* Race conditions
* Incorrect results
* Data corruption
* Exceptions
* Difficult-to-reproduce bugs

Prefer:

```java
List<Integer> result = numbers.parallelStream()
        .filter(n -> n > 10)
        .toList();
```

Let the Stream framework manage the collection process.

---

## 17. Side Effects in Parallel Streams

Avoid:

```java
numbers.parallelStream()
        .map(n -> {
            total += n;
            return n;
        })
        .toList();
```

If `total` is shared mutable state, multiple threads may update it concurrently.

This creates a race condition.

Instead:

```java
int total = numbers.parallelStream()
        .mapToInt(Integer::intValue)
        .sum();
```

The reduction operation is designed for Stream processing.

---

## 18. Associativity and Reduction

Parallel reduction requires an operation that can be safely grouped.

For example:

```java
int sum = numbers.parallelStream()
        .reduce(0, Integer::sum);
```

Addition is associative:

```text
(a + b) + c
=
a + (b + c)
```

This allows partial results to be combined safely.

Consider multiplication:

```text
(a × b) × c
=
a × (b × c)
```

also associative.

But subtraction is not:

```text
(a - b) - c
≠
a - (b - c)
```

Therefore, careless use of non-associative reduction operations can produce unexpected results in parallel execution.

---

## 19. Example of Incorrect Reduction

Consider:

```java
int result = numbers.parallelStream()
        .reduce(0, (a, b) -> a - b);
```

Subtraction is not associative.

Different grouping of elements can produce different results.

This is a key interview concept:

> A reduction operation used for parallel processing should have suitable mathematical properties, especially associativity.

---

## 20. Identity Value

For a reduction:

```java
numbers.parallelStream()
        .reduce(identity, accumulator, combiner);
```

the identity should represent a neutral value.

Examples:

### Addition

```java
reduce(0, Integer::sum)
```

Identity:

```text
0
```

### Multiplication

```java
reduce(1, (a, b) -> a * b)
```

Identity:

```text
1
```

An incorrect identity can cause incorrect parallel results.

---

## 21. Three-Argument `reduce()`

For parallel reduction, Java provides:

```java
reduce(
    identity,
    accumulator,
    combiner
)
```

Example:

```java
int total = numbers.parallelStream()
        .reduce(
                0,
                Integer::sum,
                Integer::sum
        );
```

Conceptually:

```text
Partition A → partial result
Partition B → partial result
Partition C → partial result
        ↓
      combine
        ↓
      final result
```

The `combiner` combines partial results produced by different partitions.

---

## 22. `reduce()` vs `collect()`

Use `reduce()` for immutable-style reduction into a value.

Example:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Use `collect()` when accumulating into a mutable result container.

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .collect(Collectors.toList());
```

Collectors have explicit characteristics and combination behavior designed for collection.

---

## 23. Ordering

Streams may have an **encounter order**.

For example:

```java
List<Integer> numbers =
        List.of(1, 2, 3, 4, 5);
```

has an encounter order.

A parallel Stream may process elements out of order internally.

However, some terminal operations preserve encounter-order semantics.

Example:

```java
List<Integer> result = numbers.parallelStream()
        .map(n -> n * 2)
        .toList();
```

The resulting list preserves the encounter order of the ordered source.

This does **not** mean the mapping functions execute in that order.

---

## 24. `forEach()` vs `forEachOrdered()`

This is an important interview question.

### `forEach()`

```java
numbers.parallelStream()
        .forEach(System.out::println);
```

does not guarantee encounter order.

Possible output:

```text
3
1
5
2
4
```

### `forEachOrdered()`

```java
numbers.parallelStream()
        .forEachOrdered(System.out::println);
```

respects encounter order for an ordered Stream.

Output:

```text
1
2
3
4
5
```

However, enforcing ordering can reduce some of the freedom available to parallel execution.

---

## 25. Ordering Has a Cost

Suppose:

```java
numbers.parallelStream()
        .map(this::process)
        .forEach(System.out::println);
```

The framework has more freedom to process results without preserving encounter order.

With:

```java
numbers.parallelStream()
        .map(this::process)
        .forEachOrdered(System.out::println);
```

results must be emitted according to encounter order.

Therefore:

```text
More ordering constraints
        ↓
Less execution freedom
        ↓
Potentially lower parallel performance
```

The actual impact depends on the pipeline.

---

## 26. Ordered vs Unordered Streams

You can explicitly declare that encounter order is not important:

```java
numbers.parallelStream()
        .unordered()
        .filter(...)
        .findAny();
```

`unordered()` does not randomly shuffle the data.

It tells the Stream framework that downstream operations do not need to preserve encounter-order semantics.

This can provide additional optimization opportunities.

---

## 27. `findFirst()` vs `findAny()` in Parallel Streams

Consider:

```java
numbers.parallelStream()
        .filter(this::isValid)
        .findFirst();
```

`findFirst()` must respect encounter-order semantics when the Stream has an encounter order.

This may require additional coordination.

If the business requirement is:

> Any valid element is acceptable.

then:

```java
numbers.parallelStream()
        .filter(this::isValid)
        .findAny();
```

can provide the framework with more freedom.

### Interview Rule

> Use `findFirst()` when order matters; use `findAny()` when it does not.

---

## 28. Parallel Stream and Short-Circuiting

Consider:

```java
boolean found = numbers.parallelStream()
        .anyMatch(this::isValid);
```

Multiple partitions may be processing simultaneously.

Once one partition finds a valid element, the overall result is known.

The framework can attempt to cancel unnecessary work.

However:

> Already-running tasks may continue executing.

Therefore, do not assume that short-circuiting immediately terminates every worker.

---

## 29. Parallel Stream and Stateful Operations

Operations such as:

```java
sorted()
distinct()
```

can be more expensive in parallel pipelines.

Example:

```java
numbers.parallelStream()
        .sorted()
        .toList();
```

The framework must coordinate data across partitions to produce the globally correct ordering.

This can involve:

* buffering
* merging
* additional memory
* synchronization
* coordination

Parallelism does not automatically eliminate the cost of stateful operations.

---

## 30. Parallel Stream and `sorted()`

Consider:

```java
numbers.parallelStream()
        .sorted()
        .toList();
```

Conceptually:

```text
Source
  ↓
Split
 ↙   ↘
A     B
↓     ↓
sort  sort
 ↘   ↙
  merge
    ↓
 final ordered result
```

The exact implementation is more complex, but the important concept is:

> Global ordering requires coordination between partitions.

---

## 31. Parallel Stream and `distinct()`

Consider:

```java
numbers.parallelStream()
        .distinct()
        .toList();
```

Each partition may encounter duplicate values.

The final result must ensure global distinctness.

Therefore, parallel execution may require coordination to determine which values are duplicates across partitions.

This can reduce the benefits of parallelism.

---

## 32. Source Splittability

Not all data sources split equally well.

Examples of sources that generally support effective splitting:

* `ArrayList`
* Arrays
* Range-based primitive streams

Some sources are more difficult to split efficiently.

For example, a poorly splittable source may result in:

```text
Poor splitting
    ↓
Uneven work
    ↓
Worker idle time
    ↓
Low parallel efficiency
```

Therefore, source characteristics matter when evaluating parallel Stream performance.

---

## 33. Workload Balance

Good parallel execution requires reasonably balanced partitions.

Ideal:

```text
Partition A → 25% work
Partition B → 25% work
Partition C → 25% work
Partition D → 25% work
```

Poor:

```text
Partition A → 90% work
Partition B → 5% work
Partition C → 3% work
Partition D → 2% work
```

In the second case, most workers become idle while one worker continues processing.

This is called **work imbalance**.

---

## 34. Granularity

The amount of work per element matters.

Very cheap operation:

```java
n -> n * 2
```

Parallelization overhead may dominate.

Expensive operation:

```java
n -> performComplexCalculation(n)
```

may provide enough work to justify parallel execution.

Therefore:

```text
Too little work per element
        ↓
Overhead dominates

Enough work per element
        ↓
Parallelism may help
```

---

## 35. Amdahl's Law Perspective

Parallel performance is limited by the portion of work that cannot be parallelized.

A simplified Amdahl's Law model is:

```text
Speedup = 1 / (S + (P / N))
```

where:

* `S` = serial fraction
* `P` = parallel fraction
* `N` = number of processing units

The practical lesson:

> Adding more threads cannot provide unlimited speedup if significant portions of the workload remain sequential.

---

## 36. Parallel Stream Is Not a Replacement for ExecutorService

Do not treat:

```java
parallelStream()
```

as a general-purpose task execution framework.

If you need:

* custom thread pool
* explicit task lifecycle
* task prioritization
* custom rejection policies
* explicit resource management
* isolation between workloads

then an executor-based design may be more appropriate.

Parallel Streams intentionally provide a higher-level abstraction.

---

## 37. Blocking Operations

Avoid patterns such as:

```java
users.parallelStream()
        .map(this::callDatabase)
        .toList();
```

or:

```java
users.parallelStream()
        .map(this::callRemoteService)
        .toList();
```

without carefully understanding the consequences.

Potential problems:

```text
Blocking operation
       ↓
ForkJoin worker blocked
       ↓
Pool capacity consumed
       ↓
Other tasks delayed
       ↓
Throughput / latency problems
```

It can also create pressure on downstream systems such as databases and APIs.

---

## 38. Parallel Stream in Web Applications

Be especially careful when using Parallel Streams inside request-handling code.

For example:

```java
@GetMapping("/users")
public List<User> getUsers() {
    return users.parallelStream()
            .map(this::process)
            .toList();
}
```

The request thread may wait for the parallel processing to complete, while work is delegated to the common ForkJoinPool.

This means application-level concurrency can become coupled to the common pool.

For high-throughput services, explicit concurrency architecture is often easier to reason about.

---

## 39. Thread Safety

A parallel Stream does not automatically make the code thread-safe.

This:

```java
numbers.parallelStream()
        .map(this::process)
        .toList();
```

is safe only if the relevant operations themselves are safe for concurrent execution.

If:

```java
process()
```

modifies shared mutable state, thread-safety problems can still occur.

### Important Principle

> Parallel execution requires the functions participating in the pipeline to be safe under concurrent invocation.

---

## 40. Thread-Safe Operations Are Not Enough

Even if a shared structure is thread-safe, it may still be a poor design.

Example:

```java
List<Integer> result =
        Collections.synchronizedList(new ArrayList<>());
```

Using:

```java
numbers.parallelStream()
        .forEach(result::add);
```

may avoid some basic data-race issues, but now multiple threads contend on synchronization.

The result may be:

```text
Parallel work
    ↓
Synchronization
    ↓
Contention
    ↓
Reduced scalability
```

Prefer Stream collectors where appropriate.

---

## 41. Common Mistakes

### Mistake 1 — Assuming parallel is always faster

```java
numbers.parallelStream()
```

does not guarantee better performance.

---

### Mistake 2 — Using shared mutable state

Bad:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .forEach(result::add);
```

---

### Mistake 3 — Performing blocking I/O

Avoid blindly using Parallel Streams for:

```text
Database calls
HTTP calls
File I/O
Remote service calls
```

---

### Mistake 4 — Ignoring ordering

Do not assume:

```java
parallelStream().forEach(...)
```

will execute in encounter order.

---

### Mistake 5 — Using `forEachOrdered()` everywhere

Ordering can reduce the freedom available to parallel execution.

Use it only when order matters.

---

### Mistake 6 — Using non-associative reductions

Bad:

```java
parallelStream()
        .reduce(0, (a, b) -> a - b);
```

---

### Mistake 7 — Ignoring source splitting

A source that splits poorly may not benefit much from parallel execution.

---

### Mistake 8 — Ignoring workload size

Parallelizing a tiny workload can cost more than sequential execution.

---

### Mistake 9 — Assuming more CPU cores means linear speedup

Parallel execution is limited by:

* serial work
* overhead
* contention
* memory bandwidth
* task imbalance
* synchronization

---

## 42. Best Practices

1. Prefer sequential Streams by default.
2. Consider parallel Streams only when there is a demonstrated need.
3. Measure performance instead of assuming.
4. Prefer CPU-bound independent operations.
5. Avoid blocking I/O inside Parallel Streams.
6. Avoid shared mutable state.
7. Prefer associative and stateless operations.
8. Understand encounter-order requirements.
9. Use `findAny()` when ordering does not matter.
10. Use `findFirst()` when encounter order matters.
11. Avoid unnecessary `forEachOrdered()`.
12. Understand the common ForkJoinPool.
13. Consider source splittability.
14. Consider workload size and granularity.
15. Be aware of stateful operations such as `sorted()` and `distinct()`.
16. Use explicit concurrency mechanisms when you need fine-grained control over threads and task execution.
17. Benchmark representative production-like workloads.

---

## 43. When Should You Use Parallel Streams?

A reasonable decision process is:

```text
                 Need Stream?
                     ↓
                    Yes
                     ↓
              Is work CPU-bound?
                ↙          ↘
              No            Yes
              ↓              ↓
        Prefer other      Large enough
        concurrency       workload?
        mechanisms          ↙    ↘
                          No      Yes
                          ↓        ↓
                       Sequential  Independent?
                                  ↙       ↘
                                No         Yes
                                ↓           ↓
                           Sequential    Benchmark
                                            ↓
                                      Faster enough?
                                        ↙       ↘
                                      No         Yes
                                      ↓           ↓
                                  Sequential   Parallel
```

The final decision should be based on **measurement and workload characteristics**, not simply on dataset size.

---

## 44. Production Considerations

Before introducing a Parallel Stream in production, consider:

### CPU

Are enough CPU resources available?

### Workload

Is the operation expensive enough?

### Data Size

Is the dataset large enough to benefit?

### Thread Pool

Will the common ForkJoinPool be appropriate?

### Blocking

Does the operation perform I/O?

### Thread Safety

Are all functions safe under concurrent execution?

### Ordering

Does the application require encounter order?

### Downstream Systems

Could parallelism overload:

* Database
* HTTP service
* Message broker
* External API

### Observability

Can you measure:

* latency
* CPU usage
* throughput
* thread utilization
* queueing
* errors

---

## 45. Interview Questions

### SDE-1

1. What is a Parallel Stream?
2. How do you create a Parallel Stream?
3. What is the difference between `stream()` and `parallelStream()`?
4. Does a Parallel Stream create a new thread for every element?
5. What is `forEachOrdered()`?
6. What is the difference between `findFirst()` and `findAny()`?
7. Can Parallel Streams execute operations out of order?
8. Are Parallel Streams always faster?
9. What is a common problem with shared mutable state?
10. What is the default thread pool used by Parallel Streams?

### SDE-2

1. Explain how Parallel Streams execute internally.
2. What is the role of `Spliterator`?
3. How does the Fork/Join framework participate in Parallel Stream execution?
4. What is the common ForkJoinPool?
5. Why can Parallel Streams be slower than sequential Streams?
6. What type of workloads benefit most from Parallel Streams?
7. Why are CPU-bound operations generally better candidates?
8. Why are blocking I/O operations problematic?
9. What is the difference between `forEach()` and `forEachOrdered()`?
10. How does encounter order affect parallel execution?
11. Why can `findAny()` be more suitable than `findFirst()` in parallel execution?
12. Why must reduction operations be associative?
13. How does source splitting affect performance?
14. What is work imbalance?
15. How do stateful operations affect parallel performance?

### SDE-3

1. Explain the complete high-level execution model of a Parallel Stream.
2. How does a `Spliterator` divide work?
3. How does Fork/Join work stealing affect Parallel Stream execution?
4. What determines whether a source can be efficiently parallelized?
5. How does task granularity affect performance?
6. Why doesn't doubling CPU cores necessarily double throughput?
7. Explain the effect of Amdahl's Law on Parallel Streams.
8. How does encounter order affect parallel reduction?
9. Why can `findFirst()` be more expensive than `findAny()`?
10. How does short-circuiting work in parallel execution?
11. Why can already-running tasks continue after short-circuiting?
12. Why can `sorted()` significantly reduce the benefits of parallelism?
13. How would you identify whether a Parallel Stream is actually improving performance?
14. How would you benchmark sequential vs parallel Stream execution correctly?
15. Why can blocking operations starve the common ForkJoinPool?
16. When would you use `ExecutorService` instead of Parallel Streams?
17. How would you safely perform concurrent aggregation?
18. What are the risks of using Parallel Streams inside a high-throughput web service?
19. How can shared mutable state destroy the benefits of parallel execution?
20. What production signals would you monitor after introducing Parallel Streams?

---

## 46. Quick Revision

### Parallel Stream

```text
parallelStream()
      ↓
Source
      ↓
Spliterator
      ↓
Split / Partition
      ↓
ForkJoinPool
      ↓
Worker Threads
      ↓
Parallel Processing
      ↓
Combine
      ↓
Final Result
```

### Good Candidate

```text
Large dataset
+
CPU-bound
+
Expensive computation
+
Independent elements
+
Good source splitting
+
Low synchronization
```

### Poor Candidate

```text
Small dataset
+
Cheap computation
+
Blocking I/O
+
Shared mutable state
+
Heavy synchronization
+
Strict ordering requirements
```

### Critical Rules

```text
Parallel ≠ Automatically Faster

Parallel ≠ Thread per Element

Parallel ≠ Automatically Thread-Safe

Parallel ≠ Good for Blocking I/O
```

### Interview Mental Model

> **A Parallel Stream divides a stream's work into tasks that can execute concurrently, typically using the Fork/Join framework. Its performance depends on workload size, computational cost, source splittability, task granularity, ordering, synchronization, and available CPU resources.**

---

## 47. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)
* [39 - Functional Programming with Concurrency](39-Functional-Programming-with-Concurrency.md)
* [40 - Immutability and Concurrency](40-Immutability-and-Concurrency.md)

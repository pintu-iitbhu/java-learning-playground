# Stream Performance and Pitfalls

## 1. Overview

The Java Stream API provides a powerful abstraction for processing data, but using Streams does **not automatically make code faster**.

Stream performance depends on:

* Dataset size
* Operation complexity
* Pipeline structure
* Operation ordering
* Laziness
* Short-circuiting
* Stateful operations
* Boxing and unboxing
* Memory allocation
* Source characteristics
* Sequential vs parallel execution
* Side effects
* Collection strategy

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .toList();
```

This can be concise and efficient.

But an equivalent loop may sometimes be faster:

```java
List<Integer> result = new ArrayList<>();

for (Integer n : numbers) {
    if (n > 10) {
        result.add(n * 2);
    }
}
```

The correct question is not:

> "Are Streams faster than loops?"

The better question is:

> **"Which implementation provides the required correctness, readability, and performance for this workload?"**

---

## 2. Why Does Stream Performance Matter?

Streams introduce an abstraction layer over data processing.

That abstraction provides:

* Declarative code
* Composability
* Lazy evaluation
* Short-circuiting
* Convenient parallel execution
* Built-in collectors

But abstractions can also introduce:

* Lambda invocation overhead
* Pipeline traversal overhead
* Object allocation
* Boxing/unboxing
* Collector overhead
* Parallelization overhead

For normal application code, these costs are often acceptable.

For performance-critical code, they should be measured rather than assumed.

---

## 3. Stream Performance Mental Model

A useful model is:

```text
Stream Performance
        │
        ├── Source
        │     └── Splittability / characteristics
        │
        ├── Pipeline
        │     ├── Number of operations
        │     ├── Operation ordering
        │     ├── Stateless/stateful
        │     └── Short-circuiting
        │
        ├── Data
        │     ├── Size
        │     └── Type
        │
        ├── Execution
        │     ├── Sequential
        │     └── Parallel
        │
        └── Result
              └── Collection / reduction / terminal action
```

There is no single factor that determines performance.

---

## 4. Stream vs Loop

Consider:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .toList();
```

Compared with:

```java
List<Integer> result = new ArrayList<>();

for (Integer n : numbers) {
    if (n > 10) {
        result.add(n * 2);
    }
}
```

The loop can sometimes have lower overhead.

Why?

A loop has:

* Direct iteration
* No Stream pipeline abstraction
* No lambda invocation layer
* Fewer framework objects

However, the Stream version can provide:

* Better composability
* More declarative intent
* Easy transformation pipelines
* Built-in short-circuiting
* Easier parallelization

Therefore:

> Do not optimize away Streams solely because a loop might be faster in a microbenchmark.

---

## 5. Readability vs Performance

A Stream can be more readable:

```java
List<String> activeNames = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

Equivalent loop:

```java
List<String> activeNames = new ArrayList<>();

for (User user : users) {
    if (user.isActive()) {
        activeNames.add(user.getName());
    }
}
```

Both are reasonable.

Prefer the Stream when the transformation is naturally expressed as:

```text
filter → transform → collect
```

Prefer a loop when:

* Control flow is complicated
* Multiple mutable states are involved
* Early exits are complex
* Debugging is easier with explicit iteration
* Performance measurements demonstrate a meaningful benefit

---

## 6. Common Performance Pitfall: Overusing Streams

Bad:

```java
users.stream()
        .map(User::getAddress)
        .map(Address::getCity)
        .map(String::trim)
        .map(String::toLowerCase)
        .filter(...)
        .map(...)
        .collect(...);
```

A long pipeline is not automatically bad, but excessive chaining can make code:

* Difficult to debug
* Difficult to profile
* Difficult to understand
* Difficult to optimize

The goal should be **clear data transformation**, not maximum Stream usage.

---

## 7. Operation Ordering

Operation ordering can significantly affect performance.

Consider:

```java
numbers.stream()
        .map(this::expensiveOperation)
        .filter(this::isValid)
        .toList();
```

If `isValid()` could eliminate many elements before the expensive operation, this may perform unnecessary work.

Potentially better:

```java
numbers.stream()
        .filter(this::isValid)
        .map(this::expensiveOperation)
        .toList();
```

Conceptually:

```text
Bad:

All elements
    ↓
Expensive operation
    ↓
Filter


Potentially better:

All elements
    ↓
Cheap selective filter
    ↓
Expensive operation
```

### Important

Only reorder operations when doing so preserves semantics.

---

## 8. Stateful Operations

Some operations require additional state.

Examples:

```java
sorted()
distinct()
```

These can have higher memory and computational costs than simple stateless operations.

Example:

```java
numbers.stream()
        .sorted()
        .limit(10)
        .toList();
```

A common misconception is:

> "`limit(10)` means only 10 elements need to be sorted."

Not necessarily.

Because `sorted()` must determine the ordering before the first sorted results can generally be known, it may need to process and buffer a large portion of the input.

---

## 9. `distinct()` Performance

Consider:

```java
numbers.stream()
        .distinct()
        .toList();
```

The operation needs to track values that have already been seen.

Conceptually:

```text
Input
 ↓
Seen values
 ↓
If new → output
If duplicate → discard
```

This requires additional state.

For large datasets, memory usage can become significant.

---

## 10. Short-Circuiting as a Performance Tool

Short-circuiting can avoid unnecessary computation.

Example:

```java
Optional<User> user = users.stream()
        .filter(User::isActive)
        .filter(User::isAdmin)
        .findFirst();
```

If the first matching user appears early, the remaining users may never be processed.

Other useful operations include:

```java
findFirst()
findAny()
anyMatch()
allMatch()
noneMatch()
limit()
takeWhile()
```

Short-circuiting is especially useful when:

* Dataset is large
* Matching element is likely to occur early
* Predicate is inexpensive
* Downstream processing is expensive

---

## 11. Avoid Unnecessary Traversals

Bad:

```java
boolean exists = users.stream()
        .filter(User::isActive)
        .count() > 0;
```

Better:

```java
boolean exists = users.stream()
        .anyMatch(User::isActive);
```

The first version may process every matching user.

The second can stop after the first match.

### General Principle

> Choose a terminal operation that expresses the actual requirement.

If you need to know whether something exists, use an existence operation rather than counting everything.

---

## 12. `count() > 0` vs `anyMatch()`

Consider:

```java
boolean exists = numbers.stream()
        .filter(n -> n > 100)
        .count() > 0;
```

This generally requires determining the total number of matching elements.

Instead:

```java
boolean exists = numbers.stream()
        .anyMatch(n -> n > 100);
```

can terminate at the first match.

This is both more expressive and potentially more efficient.

---

## 13. Avoid Repeated Stream Traversals

Bad:

```java
long activeCount = users.stream()
        .filter(User::isActive)
        .count();

long adminCount = users.stream()
        .filter(User::isAdmin)
        .count();

long premiumCount = users.stream()
        .filter(User::isPremium)
        .count();
```

This traverses the collection multiple times.

Sometimes multiple traversals are perfectly acceptable and clearer.

But if profiling shows traversal cost is significant, consider whether a single-pass design is appropriate.

Do not combine everything into one complicated pipeline merely to avoid a few traversals.

---

## 14. Stream Reuse Is Not Possible

This does not work:

```java
Stream<User> stream = users.stream();

long activeCount = stream
        .filter(User::isActive)
        .count();

long adminCount = stream
        .filter(User::isAdmin)
        .count();
```

A Stream is consumed after a terminal operation.

Create separate Streams:

```java
long activeCount = users.stream()
        .filter(User::isActive)
        .count();

long adminCount = users.stream()
        .filter(User::isAdmin)
        .count();
```

---

## 15. Boxing and Unboxing

One of the most important Stream performance topics is **boxing**.

Consider:

```java
Stream<Integer> stream = numbers.stream();
```

If the source contains `Integer`, primitive values may involve object references and unboxing during arithmetic.

Primitive Streams are available:

```java
IntStream
LongStream
DoubleStream
```

Example:

```java
int sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

Instead of:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Both can be appropriate, but primitive streams can avoid some boxing-related overhead.

---

## 16. Primitive Streams

Use:

```java
IntStream
LongStream
DoubleStream
```

for primitive numeric processing where appropriate.

Example:

```java
int sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

Other operations include:

```java
sum()
average()
min()
max()
summaryStatistics()
```

Primitive Streams are covered in greater detail in:

```text
27-Primitive-Streams.md
```

---

## 17. Boxing in `map()`

Consider:

```java
List<Integer> result = numbers.stream()
        .map(n -> n * 2)
        .toList();
```

The result requires `Integer` objects because it is a `List<Integer>`.

For pure numeric computation, consider:

```java
int sum = numbers.stream()
        .mapToInt(n -> n * 2)
        .sum();
```

This avoids unnecessary boxing during the intermediate numeric computation.

---

## 18. Object Allocation

Streams can involve allocations for:

* Pipeline stages
* Lambda objects or captured state
* Collector state
* Result containers
* Intermediate objects created by mapping functions

Modern JVM optimizations can eliminate or reduce some allocation costs.

Still, allocation patterns matter in high-throughput systems.

Example:

```java
users.stream()
        .map(user -> new UserDto(
                user.getId(),
                user.getName()))
        .toList();
```

creates a new DTO for every selected user.

This may be necessary, but it is worth understanding the allocation cost when processing millions of elements.

---

## 19. Avoid Creating Unnecessary Intermediate Objects

Consider:

```java
numbers.stream()
        .map(n -> n.toString())
        .map(String::trim)
        .map(String::toLowerCase)
        .toList();
```

Depending on the operations, multiple intermediate String objects may be created.

Sometimes combining transformations is possible:

```java
numbers.stream()
        .map(n -> n.toString().trim().toLowerCase())
        .toList();
```

However:

> Do not combine operations purely for performance unless profiling demonstrates that it matters.

Readability should remain a priority.

---

## 20. `map()` vs `mapToInt()`

If you need a numeric result:

```java
int total = users.stream()
        .map(User::getAge)
        .reduce(0, Integer::sum);
```

Consider:

```java
int total = users.stream()
        .mapToInt(User::getAge)
        .sum();
```

The second version expresses the numeric intent more directly and avoids unnecessary boxing during the numeric pipeline.

---

## 21. `collect()` vs `toList()`

Modern Java provides:

```java
List<User> result = users.stream()
        .filter(User::isActive)
        .toList();
```

For a straightforward unmodifiable result list, this is concise.

For more control:

```java
List<User> result = users.stream()
        .filter(User::isActive)
        .collect(Collectors.toCollection(ArrayList::new));
```

Choose based on the required semantics.

Do not assume one is universally faster.

---

## 22. `reduce()` vs `collect()`

Use `reduce()` for reduction into a value:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Use `collect()` for mutable accumulation:

```java
Map<String, List<User>> usersByCity =
        users.stream()
                .collect(Collectors.groupingBy(User::getCity));
```

Using `reduce()` to mutate a collection is generally a bad idea.

Bad:

```java
List<Integer> result = numbers.stream()
        .reduce(
                new ArrayList<>(),
                (list, n) -> {
                    list.add(n);
                    return list;
                },
                (a, b) -> {
                    a.addAll(b);
                    return a;
                });
```

Use:

```java
List<Integer> result = numbers.stream()
        .toList();
```

instead.

---

## 23. Side Effects

One of the most important Stream pitfalls is side effects.

Bad:

```java
List<Integer> result = new ArrayList<>();

numbers.stream()
        .filter(n -> n > 10)
        .forEach(result::add);
```

Although this may work sequentially, it makes the pipeline dependent on external mutable state.

Prefer:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .toList();
```

---

## 24. Side Effects Become More Dangerous in Parallel Streams

This is particularly dangerous:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .filter(n -> n > 10)
        .forEach(result::add);
```

Potential problems include:

* Race conditions
* Incorrect results
* Data corruption
* Unexpected behavior

Prefer:

```java
List<Integer> result = numbers.parallelStream()
        .filter(n -> n > 10)
        .toList();
```

---

## 25. `peek()` Misuse

`peek()` is intended primarily for observing elements as they pass through the pipeline.

Example:

```java
numbers.stream()
        .peek(System.out::println)
        .filter(n -> n > 10)
        .toList();
```

Using it for business logic is a common anti-pattern.

Bad:

```java
orders.stream()
        .peek(this::saveAuditRecord)
        .filter(Order::isValid)
        .toList();
```

Why is this problematic?

Because:

* It hides side effects.
* It depends on pipeline execution.
* Short-circuiting may prevent some elements from reaching `peek()`.
* Debugging becomes harder.
* Parallel execution can complicate behavior.

---

## 26. Nested Streams and Complexity

Consider:

```java
users.stream()
        .filter(user ->
                roles.stream()
                        .anyMatch(role ->
                                role.getUserId().equals(user.getId())))
        .toList();
```

If there are:

```text
N users
M roles
```

the worst-case complexity can approach:

```text
O(N × M)
```

The Stream API does not automatically optimize nested iteration.

A better approach may be to create a lookup structure:

```java
Set<Long> userIds = roles.stream()
        .map(Role::getUserId)
        .collect(Collectors.toSet());

List<User> result = users.stream()
        .filter(user -> userIds.contains(user.getId()))
        .toList();
```

This can reduce lookup cost substantially.

### Important Principle

> Stream syntax does not eliminate algorithmic complexity.

You still need to reason about:

* Time complexity
* Space complexity
* Data structures
* Number of traversals

---

## 27. Stream Does Not Fix a Bad Algorithm

Bad:

```java
for (User user : users) {
    for (Order order : orders) {
        if (order.getUserId().equals(user.getId())) {
            ...
        }
    }
}
```

Replacing it with:

```java
users.stream()
        .filter(user ->
                orders.stream()
                        .anyMatch(order ->
                                order.getUserId().equals(user.getId())))
        .toList();
```

does not magically change the fundamental complexity.

The code looks more functional, but the algorithm is still potentially:

```text
O(N × M)
```

Always analyze the underlying algorithm.

---

## 28. Database Calls Inside Streams

A major production pitfall:

```java
users.stream()
        .map(user -> userRepository.findOrders(user.getId()))
        .toList();
```

If there are 10,000 users, this may result in approximately 10,000 database calls.

This is the classic **N+1 query problem**.

Using a Stream does not solve it.

Better approaches may include:

* Batch queries
* Joins
* Fetch strategies
* `IN` queries
* Bulk APIs

The right solution depends on the persistence layer and access pattern.

---

## 29. Remote Calls Inside Streams

Similar problem:

```java
users.stream()
        .map(user -> externalService.getProfile(user.getId()))
        .toList();
```

This can generate one remote call per user.

Potential problems:

* High latency
* Network overhead
* Rate limiting
* Service overload
* Cascading failures

Streams are not a substitute for proper batching or asynchronous I/O architecture.

---

## 30. Parallel Streams for I/O

Avoid blindly doing:

```java
users.parallelStream()
        .map(externalService::getProfile)
        .toList();
```

This may:

* Occupy common ForkJoinPool threads
* Generate too many concurrent requests
* Overload the remote service
* Cause timeouts
* Create unpredictable latency

Use an explicit concurrency model when controlled I/O concurrency is required.

---

## 31. Exception Handling

Checked exceptions can make Stream pipelines awkward.

Suppose:

```java
InputStream input = ...;
```

and a mapping operation can throw a checked exception.

You cannot directly write:

```java
files.stream()
        .map(file -> readFile(file))
        .toList();
```

if `readFile()` throws a checked exception that the functional interface does not allow.

Common solutions include:

* Wrapping exceptions
* Creating helper functional interfaces
* Handling errors before/after the Stream
* Using explicit loops where clearer

Do not make exception handling unnecessarily complicated just to preserve a Stream pipeline.

---

## 32. Debugging Complex Pipelines

Complex Stream pipelines can be harder to debug than loops.

Example:

```java
result = orders.stream()
        .filter(...)
        .map(...)
        .flatMap(...)
        .filter(...)
        .sorted(...)
        .collect(...);
```

Potential issues become difficult to isolate.

A practical approach is to break the pipeline into meaningful steps:

```java
List<Order> validOrders = orders.stream()
        .filter(Order::isValid)
        .toList();

List<Item> items = validOrders.stream()
        .flatMap(Order::getItems)
        .toList();
```

This can improve:

* Debugging
* Logging
* Profiling
* Readability

Do not optimize for "one giant Stream pipeline."

---

## 33. Performance Pitfall: Excessive `sorted()`

Sorting is often expensive.

For `N` elements, comparison-based sorting is generally:

```text
O(N log N)
```

If you only need to know whether an element exists, do not sort first.

Bad:

```java
numbers.stream()
        .sorted()
        .filter(n -> n > 100)
        .findFirst();
```

Potentially better:

```java
numbers.stream()
        .filter(n -> n > 100)
        .findFirst();
```

assuming ordering is not part of the requirement.

---

## 34. Performance Pitfall: Sorting Just to Find a Maximum

Bad:

```java
Optional<Integer> max = numbers.stream()
        .sorted()
        .reduce((a, b) -> b);
```

Better:

```java
Optional<Integer> max = numbers.stream()
        .max(Integer::compareTo);
```

The sorting approach performs unnecessary work.

A maximum can generally be found in:

```text
O(N)
```

rather than:

```text
O(N log N)
```

---

## 35. Performance Pitfall: Sorting to Get Top N

Consider:

```java
List<Integer> top10 = numbers.stream()
        .sorted(Comparator.reverseOrder())
        .limit(10)
        .toList();
```

This may require sorting the entire dataset.

For very large datasets, a specialized top-N algorithm or data structure such as a bounded heap may be more appropriate.

The Stream API itself does not automatically choose the optimal algorithm for every problem.

---

## 36. Performance Pitfall: Repeated `distinct()`

Repeated deduplication can introduce unnecessary state and memory usage.

Bad design:

```java
stream
        .distinct()
        .map(...)
        .distinct()
        .toList();
```

Ask whether both distinct operations are actually required.

---

## 37. Performance Pitfall: `Optional` in Hot Loops

`Optional` is useful for expressing absence, but excessive object-oriented wrapping in extremely hot code paths can sometimes add overhead.

For example:

```java
for (...) {
    Optional<Result> result = find(...);
}
```

Do not optimize this blindly.

Instead:

1. Write clear code.
2. Profile.
3. Optimize only if measurements demonstrate a meaningful issue.

---

## 38. Parallel Streams: Small Dataset Trap

Bad assumption:

```java
List<Integer> result = smallList.parallelStream()
        .map(n -> n * 2)
        .toList();
```

The workload is tiny.

The overhead of:

* splitting
* scheduling
* synchronization
* combining

may exceed the cost of the actual computation.

Sequential execution is often better.

---

## 39. Parallel Streams: Expensive Independent Work

A better candidate:

```java
List<Result> results = largeDataset.parallelStream()
        .map(this::expensiveCpuCalculation)
        .toList();
```

when:

* dataset is sufficiently large
* computation is CPU-bound
* operations are independent
* source splits efficiently
* no significant shared state exists

Even then, benchmark it.

---

## 40. Parallel Stream and Common ForkJoinPool

Parallel Streams normally use the common ForkJoinPool.

This can become a hidden source of contention in applications.

For example:

```text
HTTP Request A
     ↓
parallelStream()
     ↓
common ForkJoinPool

HTTP Request B
     ↓
parallelStream()
     ↓
same common ForkJoinPool
```

Multiple requests can compete for the same worker resources.

This is especially important in backend services.

---

## 41. Benchmarking Streams Correctly

Do not benchmark Streams using simplistic timing such as:

```java
long start = System.nanoTime();

numbers.stream()
        .map(this::process)
        .toList();

long end = System.nanoTime();
```

and conclude that one implementation is always faster.

JVM performance is affected by:

* JIT compilation
* Warm-up
* Dead-code elimination
* Garbage collection
* CPU frequency scaling
* Memory effects
* Benchmark environment

For serious JVM benchmarking, use a framework such as **JMH (Java Microbenchmark Harness)**.

A proper benchmark should:

* Warm up the JVM.
* Run multiple iterations.
* Prevent dead-code elimination.
* Measure representative data.
* Compare equivalent implementations.
* Report meaningful statistics.

---

## 42. Measure Before Optimizing

A good engineering workflow is:

```text
Write clear implementation
        ↓
Measure real workload
        ↓
Identify bottleneck
        ↓
Form optimization hypothesis
        ↓
Change implementation
        ↓
Benchmark again
        ↓
Validate correctness
        ↓
Deploy / monitor
```

Avoid:

```text
"I heard Streams are slower."
        ↓
Replace every Stream with loops
```

and:

```text
"I heard Parallel Streams are faster."
        ↓
Make every Stream parallel
```

Both are poor engineering decisions.

---

## 43. Complexity Still Matters

Streams do not change algorithmic complexity automatically.

Example:

```java
users.stream()
        .filter(user ->
                users.stream()
                        .anyMatch(other -> ...))
        .toList();
```

can still have quadratic behavior.

Always ask:

```text
What is the time complexity?
What is the space complexity?
How many times is the data traversed?
What data structures are used?
```

---

## 44. Stream Performance Checklist

Before optimizing a Stream pipeline, ask:

### Data

* How many elements are processed?
* Is the dataset small, medium, or huge?

### Operations

* Are operations cheap or expensive?
* Are there stateful operations?
* Are there expensive object allocations?

### Pipeline

* Can filtering happen earlier?
* Can short-circuiting be used?
* Are there unnecessary transformations?

### Algorithm

* Is the algorithm efficient?
* Are there nested Streams?
* Are there repeated traversals?
* Would a better data structure help?

### Execution

* Sequential or parallel?
* Is parallelism actually beneficial?
* Is ordering required?

### External Systems

* Are there database calls?
* Are there network calls?
* Are there blocking operations?

### Measurement

* Has the performance problem actually been measured?

---

## 45. Common Anti-Patterns

### Anti-Pattern 1 — Stream Everywhere

Using Streams for every loop.

### Anti-Pattern 2 — Giant Pipelines

Creating unreadable chains of 10+ transformations.

### Anti-Pattern 3 — Side Effects

Mutating external state from `map()`, `filter()`, or `peek()`.

### Anti-Pattern 4 — Parallel by Default

Using:

```java
parallelStream()
```

without measurement.

### Anti-Pattern 5 — Database Calls in Streams

Creating N+1 database queries.

### Anti-Pattern 6 — Remote Calls in Streams

Generating uncontrolled network concurrency.

### Anti-Pattern 7 — Sorting Unnecessarily

Using `sorted()` when `min()`, `max()`, or another operation is sufficient.

### Anti-Pattern 8 — Counting for Existence

Using:

```java
count() > 0
```

instead of:

```java
anyMatch()
```

### Anti-Pattern 9 — Ignoring Boxing

Using object streams for heavy primitive numeric processing without considering primitive streams.

### Anti-Pattern 10 — Optimizing Without Measurement

Changing code based on assumptions instead of profiling.

---

## 46. Best Practices

1. Prefer readable Stream pipelines.
2. Use Streams when they naturally express the data transformation.
3. Do not assume Streams are faster than loops.
4. Do not assume loops are always faster either.
5. Filter early when the filter is selective and semantics allow.
6. Use short-circuiting operations when appropriate.
7. Avoid unnecessary `sorted()` and `distinct()`.
8. Use primitive Streams for intensive primitive numeric processing when appropriate.
9. Avoid side effects.
10. Avoid shared mutable state.
11. Do not use Streams to hide poor algorithms.
12. Avoid database and network calls inside simple Stream pipelines.
13. Be cautious with Parallel Streams.
14. Understand the common ForkJoinPool.
15. Benchmark performance-critical code using JMH or an equivalent reliable methodology.
16. Profile before optimizing.
17. Prefer explicit loops when complex control flow makes them clearer.
18. Keep performance optimizations justified by measurements.

---

## 47. Interview Questions

### SDE-1

1. Are Streams faster than loops?
2. Why are Stream operations lazy?
3. What is short-circuiting?
4. What is the difference between `map()` and `mapToInt()`?
5. Why are primitive Streams useful?
6. What is the difference between `findFirst()` and `findAny()`?
7. Why should you avoid side effects in Streams?
8. What is the problem with using `parallelStream()` on small datasets?
9. What is the difference between `count() > 0` and `anyMatch()`?
10. Can Streams change the algorithmic complexity of a problem automatically?

### SDE-2

1. What factors affect Stream performance?
2. When can a loop outperform a Stream?
3. Why can operation ordering affect performance?
4. Why should selective filters generally come before expensive transformations?
5. What are stateful Stream operations?
6. Why can `sorted()` be expensive?
7. Why can `distinct()` consume additional memory?
8. What is boxing and why can it affect Stream performance?
9. When should you use `IntStream`?
10. Why are side effects problematic?
11. Why can nested Streams lead to poor complexity?
12. Why can database calls inside Streams create N+1 problems?
13. Why can Parallel Streams be slower?
14. What is the common ForkJoinPool?
15. Why can blocking operations be dangerous in Parallel Streams?

### SDE-3

1. How would you profile a slow Stream pipeline?
2. How would you benchmark a Stream against an imperative loop?
3. Why is JMH preferable to simple `System.nanoTime()` benchmarks?
4. How does pipeline fusion affect performance?
5. How do stateful operations affect memory and execution?
6. How does source splittability affect Parallel Stream performance?
7. How does workload granularity affect parallel speedup?
8. Explain how Amdahl's Law applies to Parallel Streams.
9. How can encounter order reduce parallel performance?
10. Why can `findFirst()` be more expensive than `findAny()` in parallel execution?
11. How would you optimize a pipeline containing an expensive transformation?
12. How would you replace an O(N²) nested Stream operation?
13. How would you handle batch database processing instead of database calls inside a Stream?
14. When would you replace a Stream with a traditional loop?
15. When would you replace a Parallel Stream with `ExecutorService` or another concurrency mechanism?
16. How can shared mutable state destroy the scalability of a Parallel Stream?
17. How would you determine whether boxing is actually a performance problem?
18. What production metrics would you monitor after optimizing a Stream pipeline?
19. How would you distinguish CPU bottlenecks from allocation or GC bottlenecks?
20. How would you design a high-throughput data-processing pipeline while preserving readability?

---

## 48. Quick Revision

### Stream Performance

```text
Performance
    │
    ├── Data size
    ├── Operation cost
    ├── Operation ordering
    ├── Short-circuiting
    ├── Stateful operations
    ├── Boxing
    ├── Allocation
    ├── Source characteristics
    └── Sequential vs Parallel
```

### Good Pipeline

```text
Source
  ↓
Selective cheap filter
  ↓
Expensive transformation
  ↓
Short-circuit / collect
```

### Common Problems

```text
Unnecessary sorted()
        ↓
Extra work

count() > 0
        ↓
Use anyMatch()

Nested Streams
        ↓
Potential O(N²)

Object numeric processing
        ↓
Consider primitive Streams

Side effects
        ↓
Thread-safety / correctness risk

parallelStream()
        ↓
Measure before using
```

### Most Important Rule

> **Stream API is an abstraction for expressing data processing, not a performance guarantee.**

### SDE-2/SDE-3 Mental Model

When reviewing a Stream pipeline, ask:

```text
1. What is the algorithmic complexity?
2. How many times is the source traversed?
3. Can processing short-circuit?
4. Are operations stateless or stateful?
5. Are there unnecessary allocations?
6. Is boxing involved?
7. Is operation ordering optimal?
8. Is there shared mutable state?
9. Is parallelism actually appropriate?
10. Has the performance issue been measured?
```

---

## 49. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [18 - Stream Operations](18-Stream-Operations.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [20 - Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [21 - FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [24 - Collect and Collectors](24-Collect-and-Collectors.md)
* [27 - Primitive Streams](27-Primitive-Streams.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [43 - Performance Considerations](43-Performance-Considerations.md)
* [44 - Common Mistakes and Anti-Patterns](44-Common-Mistakes-and-Anti-Patterns.md)

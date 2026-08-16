# Stream Pipeline Execution

## 1. Overview

A **Stream pipeline** is the sequence of operations used to process data through the Java Stream API.

A typical pipeline consists of:

```text
Source
  ↓
Intermediate Operations
  ↓
Terminal Operation
```

Example:

```java
List<String> result = names.stream()
        .filter(name -> name.length() > 4)
        .map(String::toUpperCase)
        .toList();
```

Conceptually:

```text
names
  ↓
Stream Source
  ↓
filter()
  ↓
map()
  ↓
toList()
  ↓
Result
```

However, Java Streams do not generally execute each operation independently from beginning to end.

Instead, once a terminal operation is invoked, the Stream framework builds and executes a pipeline in which elements flow through the required operations.

Understanding this execution model is important for:

* Stream performance
* Lazy evaluation
* Short-circuiting
* Stateful operations
* Parallel Streams
* Debugging
* SDE-2/SDE-3 interviews

---

## 2. Why Does Pipeline Execution Matter?

Consider:

```java
numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .filter(n -> n < 100)
        .toList();
```

A beginner may imagine:

```text
Run filter() on every element
        ↓
Create another collection
        ↓
Run map() on every element
        ↓
Create another collection
        ↓
Run filter() on every element
        ↓
Create final collection
```

That is generally not how the Stream pipeline operates.

A better mental model is:

```text
Element
   ↓
filter
   ↓
map
   ↓
filter
   ↓
next element
```

This allows Java Streams to avoid unnecessary intermediate materialization and enables operations such as short-circuiting.

---

## 3. Stream Pipeline Structure

A Stream pipeline contains three conceptual components:

```text
┌──────────────┐
│    Source    │
└──────┬───────┘
       ↓
┌─────────────────────────┐
│ Intermediate Operations │
│                         │
│ filter → map → flatMap  │
└───────────┬─────────────┘
            ↓
┌────────────────────┐
│ Terminal Operation │
└─────────┬──────────┘
          ↓
       Result
```

### Source

Examples:

```java
collection.stream();
```

```java
Arrays.stream(array);
```

```java
Stream.of(1, 2, 3);
```

```java
Stream.iterate(1, n -> n + 1);
```

### Intermediate Operations

Examples:

```java
filter()
map()
flatMap()
sorted()
distinct()
limit()
skip()
```

### Terminal Operation

Examples:

```java
toList()
collect()
reduce()
count()
findFirst()
anyMatch()
forEach()
```

---

## 4. Pipeline Creation vs Pipeline Execution

These are two different stages.

### Pipeline Creation

```java
Stream<Integer> stream = numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2);
```

At this point:

```text
Source
  ↓
filter
  ↓
map
```

The pipeline has been defined.

The elements have not necessarily been traversed yet.

### Pipeline Execution

```java
List<Integer> result = stream.toList();
```

The terminal operation causes the source to be traversed and the pipeline to be evaluated.

---

## 5. Example of Pipeline Execution

Consider:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 10)
        .toList();
```

The result is:

```text
[20, 40]
```

A useful conceptual execution is:

```text
1
 ↓
filter → false
 ↓
discard

2
 ↓
filter → true
 ↓
map → 20
 ↓
result

3
 ↓
filter → false
 ↓
discard

4
 ↓
filter → true
 ↓
map → 40
 ↓
result

5
 ↓
filter → false
 ↓
discard
```

The important point is that `filter()` and `map()` participate in processing the same element before the next element is processed.

---

## 6. Pipeline Execution Is Triggered by the Terminal Operation

Consider:

```java
Stream<Integer> stream = numbers.stream()
        .filter(n -> n > 2)
        .map(n -> n * 10);
```

No terminal operation exists.

Therefore, the pipeline is not consumed.

Now:

```java
stream.forEach(System.out::println);
```

The terminal operation starts the traversal.

---

## 7. Intermediate Operations Build the Pipeline

Intermediate operations return another Stream.

For example:

```java
Stream<Integer> stream = numbers.stream();

Stream<Integer> filtered =
        stream.filter(n -> n > 10);

Stream<Integer> mapped =
        filtered.map(n -> n * 2);
```

Conceptually:

```text
stream
  ↓
filter
  ↓
mapped stream
```

The intermediate operations describe the computation rather than immediately executing it.

This is one of the reasons Stream pipelines can be composed.

---

## 8. Element-by-Element Processing

Consider:

```java
numbers.stream()
        .filter(n -> n > 5)
        .map(n -> n * 2)
        .filter(n -> n < 20)
        .toList();
```

For an element `6`:

```text
6
 ↓
n > 5       → true
 ↓
n * 2       → 12
 ↓
n < 20      → true
 ↓
result
```

For an element `10`:

```text
10
 ↓
n > 5       → true
 ↓
n * 2       → 20
 ↓
n < 20      → false
 ↓
discard
```

For an element `3`:

```text
3
 ↓
n > 5       → false
 ↓
discard
```

This is why operation ordering can affect performance.

---

## 9. Operation Ordering

Consider:

```java
numbers.stream()
        .map(this::expensiveOperation)
        .filter(this::isValid)
        .toList();
```

The expensive operation may execute for every element.

Instead:

```java
numbers.stream()
        .filter(this::isValid)
        .map(this::expensiveOperation)
        .toList();
```

Now the expensive operation only executes for elements that pass the filter.

Conceptually:

```text
Less efficient:

All elements
    ↓
expensive operation
    ↓
filter


Potentially more efficient:

All elements
    ↓
cheap filter
    ↓
expensive operation
```

### Rule

> Put inexpensive, highly selective filters before expensive transformations when doing so preserves the required semantics.

---

## 10. Stream Pipeline Fusion

Stream operations can often be conceptually viewed as being **fused** into a single traversal.

Example:

```java
numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .filter(n -> n < 100)
        .toList();
```

Instead of thinking:

```text
filter entire collection
       ↓
map entire collection
       ↓
filter entire collection
```

think:

```text
For each element:

filter
  ↓
map
  ↓
filter
  ↓
collect if accepted
```

This avoids the need to create an intermediate collection after every operation.

---

## 11. Intermediate Collections Are Usually Not Created

Consider:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .toList();
```

The Stream API does not conceptually require:

```text
numbers
  ↓
temporary filtered List
  ↓
temporary mapped List
  ↓
final List
```

Instead, the pipeline can process elements through the operations and send accepted results toward the terminal operation.

This is one of the important performance characteristics of Streams.

---

## 12. Stateless Operations

Stateless operations generally process an element without requiring information about other elements.

Examples:

```java
filter()
map()
flatMap()
peek()
```

Example:

```java
numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .toList();
```

Each element can generally be processed independently.

Conceptually:

```text
element
   ↓
filter
   ↓
map
   ↓
next element
```

---

## 13. Stateful Operations

Some intermediate operations need information about multiple elements.

Common examples:

```java
sorted()
distinct()
```

Consider:

```java
numbers.stream()
        .sorted()
        .toList();
```

The implementation cannot simply output the first element immediately because it needs enough information to determine the ordering.

Similarly:

```java
numbers.stream()
        .distinct()
        .toList();
```

needs to track previously encountered values.

Stateful operations can therefore require:

* additional memory
* buffering
* additional computation
* more complex execution behavior

---

## 14. Stateful Operations and Pipeline Execution

Example:

```java
numbers.stream()
        .filter(n -> n > 10)
        .sorted()
        .map(n -> n * 2)
        .toList();
```

A useful conceptual model is:

```text
Source
  ↓
filter
  ↓
buffer qualifying elements
  ↓
sort
  ↓
map
  ↓
collect
```

The exact implementation details depend on the Stream implementation and execution mode, but the important idea is that `sorted()` introduces a stateful stage.

---

## 15. Short-Circuiting Pipeline Execution

Some terminal operations can stop the pipeline early.

Examples:

```java
findFirst()
findAny()
anyMatch()
allMatch()
noneMatch()
```

Also:

```java
limit()
```

can constrain the amount of processing.

Example:

```java
Optional<Integer> result = numbers.stream()
        .filter(n -> n > 100)
        .findFirst();
```

Once a matching element is found:

```text
element
  ↓
filter
  ↓
match
  ↓
findFirst()
  ↓
STOP
```

The remaining source elements may never be processed.

---

## 16. Example: `findFirst()`

```java
List<Integer> numbers =
        List.of(1, 3, 5, 8, 10, 12, 14);

Optional<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .findFirst();
```

Execution can be viewed as:

```text
1  → false
3  → false
5  → false
8  → true → STOP
```

The stream does not need to evaluate:

```text
10
12
14
```

---

## 17. Terminal Operation Determines the Final Behavior

Different terminal operations require different kinds of processing.

### `forEach()`

Consumes elements and performs an action:

```java
numbers.stream()
        .forEach(System.out::println);
```

### `count()`

Consumes elements to determine the count:

```java
long count = numbers.stream()
        .filter(n -> n > 10)
        .count();
```

### `reduce()`

Combines elements:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

### `findFirst()`

May stop early:

```java
Optional<Integer> first = numbers.stream()
        .filter(n -> n > 10)
        .findFirst();
```

Therefore, the terminal operation has a major influence on how the pipeline is executed.

---

## 18. `forEach()` vs `findFirst()`

Consider:

```java
numbers.stream()
        .filter(n -> n > 10)
        .forEach(System.out::println);
```

All relevant elements generally need to be consumed.

But:

```java
numbers.stream()
        .filter(n -> n > 10)
        .findFirst();
```

may stop after the first match.

Conceptually:

```text
forEach:
element → pipeline → continue
element → pipeline → continue
element → pipeline → continue
...

findFirst:
element → pipeline → continue
element → pipeline → MATCH → STOP
```

---

## 19. `limit()` and Pipeline Execution

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .limit(3)
        .toList();
```

The pipeline only needs three matching elements.

Conceptually:

```text
source
  ↓
filter
  ↓
match #1
  ↓
match #2
  ↓
match #3
  ↓
limit reached
  ↓
STOP
```

This is especially useful with large or infinite streams.

---

## 20. Pipeline Execution with `flatMap()`

Consider:

```java
List<List<Integer>> numbers = List.of(
        List.of(1, 2),
        List.of(3, 4),
        List.of(5, 6)
);

List<Integer> result = numbers.stream()
        .flatMap(List::stream)
        .filter(n -> n % 2 == 0)
        .toList();
```

Conceptually:

```text
[1, 2]
   ↓
1 → filter → false
2 → filter → true

[3, 4]
   ↓
3 → filter → false
4 → filter → true

[5, 6]
   ↓
5 → filter → false
6 → filter → true
```

Result:

```text
[2, 4, 6]
```

`flatMap()` integrates nested streams into the downstream pipeline.

---

## 21. Pipeline Execution and `peek()`

`peek()` can be useful for understanding execution:

```java
numbers.stream()
        .peek(n -> System.out.println("source: " + n))
        .filter(n -> n > 2)
        .peek(n -> System.out.println("after filter: " + n))
        .map(n -> n * 10)
        .peek(n -> System.out.println("after map: " + n))
        .toList();
```

You can observe how individual elements move through the pipeline.

However, `peek()` should not be treated as a general-purpose processing mechanism.

Avoid using it for important business side effects.

---

## 22. Pipeline Execution Without a Terminal Operation

This pipeline does not execute:

```java
numbers.stream()
        .filter(n -> {
            System.out.println("Filtering " + n);
            return n > 10;
        })
        .map(n -> {
            System.out.println("Mapping " + n);
            return n * 2;
        });
```

There is no terminal operation.

Therefore:

```text
No traversal
No filtering
No mapping
No output
```

Add:

```java
.toList();
```

and execution occurs.

---

## 23. Pipeline Execution and Exceptions

Exceptions inside a pipeline occur when the relevant operation is actually evaluated.

Example:

```java
Stream<Integer> stream = numbers.stream()
        .map(n -> 100 / n);
```

The division does not necessarily occur when the `map()` operation is declared.

It occurs during terminal evaluation:

```java
stream.toList();
```

If an element is `0`, an exception can occur during pipeline execution.

This is another consequence of lazy evaluation.

---

## 24. Pipeline Execution and Side Effects

Avoid:

```java
List<Integer> result = new ArrayList<>();

numbers.stream()
        .filter(n -> n > 10)
        .forEach(result::add);
```

The code may work sequentially, but it introduces mutable external state.

This becomes particularly dangerous when changing to:

```java
numbers.parallelStream()
        .filter(n -> n > 10)
        .forEach(result::add);
```

because multiple threads may interact with the same mutable collection.

Prefer:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .toList();
```

Use Stream's reduction/collection mechanisms instead of manually managing shared mutable state where practical.

---

## 25. Sequential Pipeline Execution

A sequential stream processes the pipeline in a single sequential execution context.

Example:

```java
numbers.stream()
        .filter(...)
        .map(...)
        .toList();
```

Conceptually:

```text
Element 1 → filter → map
Element 2 → filter → map
Element 3 → filter → map
...
```

The exact implementation should not be reduced to a simplistic guarantee about one internal method call per element, but for reasoning about normal sequential pipelines, this is a useful mental model.

---

## 26. Parallel Pipeline Execution

With:

```java
numbers.parallelStream()
        .filter(...)
        .map(...)
        .toList();
```

the Stream framework may divide the source into portions and process those portions concurrently.

Conceptually:

```text
                 Source
                   ↓
             Split / Partition
              ↙          ↘
          Chunk A       Chunk B
            ↓             ↓
        pipeline       pipeline
            ↓             ↓
          result        result
              ↘         ↙
               combine
```

Parallel execution introduces additional considerations:

* ordering
* thread safety
* splitting
* combining
* synchronization
* overhead
* shared mutable state

Parallel Streams are covered in greater detail in:

```text
31-Parallel-Streams.md
```

---

## 27. Pipeline Execution and Spliterator

Streams use a `Spliterator` to traverse and potentially split the source.

A `Spliterator` provides mechanisms for:

* traversing elements
* splitting a source
* reporting characteristics
* supporting parallel execution

Example:

```java
Spliterator<Integer> spliterator =
        numbers.spliterator();
```

For sequential processing, traversal is the primary concern.

For parallel processing, splitting becomes especially important.

This is an advanced topic and becomes relevant when discussing Stream internals and parallel execution.

---

## 28. High-Level Internal Model

At a high level, the Stream implementation can be thought of as having:

```text
Stream Source
     ↓
Pipeline Stages
     ↓
Terminal Operation
     ↓
Traversal
```

Intermediate operations contribute stages to the pipeline.

The terminal operation initiates evaluation.

During evaluation, the Stream implementation coordinates traversal of the source and propagation of elements through the pipeline stages.

The actual JDK implementation uses internal classes such as pipeline stages, sinks, and spliterators.

You should understand these concepts at a high level before diving into JDK source code.

---

## 29. Sink-Based Execution Model

A useful advanced mental model is the **Sink chain**.

Suppose we have:

```java
numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .forEach(System.out::println);
```

Conceptually, the pipeline can be viewed as:

```text
forEach Sink
     ↑
map Sink
     ↑
filter Sink
     ↑
source
```

An element enters the pipeline and is passed through the appropriate stages.

Conceptually:

```text
source
  ↓
filter sink
  ↓
map sink
  ↓
terminal sink
```

This helps explain how multiple operations can participate in a single traversal.

---

## 30. `accept()` Mental Model

At a high level, a pipeline stage can pass an element to the next stage.

Conceptually:

```java
filterStage.accept(element);
```

If the element satisfies the filter:

```java
nextStage.accept(element);
```

The mapping stage transforms it:

```java
nextStage.accept(mappedElement);
```

Eventually the terminal stage consumes it.

This is a simplified conceptual model rather than the complete JDK implementation.

---

## 31. Why Pipeline Fusion Matters

Suppose we have:

```java
numbers.stream()
        .filter(...)
        .map(...)
        .filter(...)
        .toList();
```

Pipeline-style execution can avoid creating intermediate collections such as:

```text
filteredList
mappedList
filteredAgainList
```

Instead:

```text
source
  ↓
filter
  ↓
map
  ↓
filter
  ↓
terminal result
```

Benefits can include:

* fewer intermediate objects
* fewer traversals
* reduced memory pressure
* better opportunities for short-circuiting

However, actual performance depends on the operations, data source, JVM, and workload.

---

## 32. Example: Optimizing Pipeline Order

Suppose:

```java
orders.stream()
        .map(this::loadCustomerDetails)
        .filter(Customer::isActive)
        .toList();
```

If `loadCustomerDetails()` is expensive, this may perform unnecessary work.

If the required information is already available to determine eligibility:

```java
orders.stream()
        .filter(Order::isEligible)
        .map(this::loadCustomerDetails)
        .filter(Customer::isActive)
        .toList();
```

can reduce expensive processing.

### Important

Do not reorder operations blindly.

Changing order is valid only when the semantics remain correct.

---

## 33. Common Mistakes

### Mistake 1 — Thinking each intermediate operation creates a collection

Incorrect mental model:

```text
filter → List
map → List
filter → List
```

Streams generally don't require this model.

Better:

```text
source → pipeline stages → terminal operation
```

---

### Mistake 2 — Forgetting laziness

```java
Stream<Integer> stream =
        numbers.stream()
               .filter(n -> n > 10);
```

The filter does not immediately traverse the source.

---

### Mistake 3 — Assuming all operations are stateless

`sorted()` and `distinct()` can require state.

---

### Mistake 4 — Ignoring operation order

An expensive operation before a selective filter may cause unnecessary computation.

---

### Mistake 5 — Using shared mutable state

Avoid:

```java
List<Integer> result = new ArrayList<>();

numbers.stream()
        .filter(...)
        .forEach(result::add);
```

when a collector or terminal operation can express the intended result directly.

---

### Mistake 6 — Assuming Streams always improve performance

Streams provide a powerful abstraction, but an explicit loop can sometimes be faster or clearer, especially for simple operations or hot performance-critical paths.

---

## 34. Best Practices

1. Think of Streams as **pipelines**, not collections.
2. Separate source, intermediate operations, and terminal operation mentally.
3. Remember that intermediate operations are lazy.
4. Identify whether operations are stateless or stateful.
5. Use short-circuiting operations where appropriate.
6. Place selective inexpensive filters before expensive transformations when semantics allow.
7. Avoid unnecessary side effects.
8. Prefer built-in collectors over manually mutating external collections.
9. Do not assume every Stream pipeline is faster than a loop.
10. Use parallel Streams only after understanding the workload and measuring performance.
11. Understand the high-level role of `Spliterator` when studying parallel execution.
12. Use `peek()` primarily for debugging rather than business logic.

---

## 35. Interview Questions

### SDE-1

1. What is a Stream pipeline?
2. What are the three parts of a Stream pipeline?
3. What is a source?
4. What is an intermediate operation?
5. What is a terminal operation?
6. When does a Stream pipeline execute?
7. Why are intermediate operations lazy?
8. Give an example of a Stream pipeline.
9. What happens if there is no terminal operation?
10. Can a Stream be reused after a terminal operation?

### SDE-2

1. Explain how a Stream pipeline is executed.
2. Does every intermediate operation traverse the entire collection?
3. Explain element-by-element Stream processing.
4. What is pipeline fusion?
5. Why don't Stream pipelines generally require intermediate collections?
6. What is the difference between stateless and stateful operations?
7. Why is `sorted()` stateful?
8. How does `findFirst()` affect pipeline execution?
9. How does `limit()` affect pipeline execution?
10. How does operation ordering affect performance?
11. Why can placing `filter()` before `map()` improve performance?
12. What happens when a terminal operation is invoked?
13. What is the role of `Spliterator`?
14. Why are side effects problematic in Stream pipelines?
15. How does sequential Stream execution differ from parallel execution?

### SDE-3

1. Explain the high-level internal execution model of a Stream pipeline.
2. What role do pipeline stages play in Stream execution?
3. Explain the conceptual Sink chain used during Stream evaluation.
4. How does a terminal operation trigger pipeline evaluation?
5. How does pipeline fusion reduce intermediate processing?
6. How do stateful operations affect pipeline execution?
7. Why can `sorted()` require buffering?
8. How does short-circuiting interact with pipeline traversal?
9. How does a `Spliterator` support parallel Stream execution?
10. What characteristics of a source influence Stream processing?
11. How can operation ordering affect CPU and memory consumption?
12. How would you diagnose a slow Stream pipeline?
13. When would you replace a Stream pipeline with an explicit loop?
14. What are the performance trade-offs of Stream abstraction?
15. How does shared mutable state affect correctness in parallel pipelines?
16. Why can a seemingly functional pipeline still contain concurrency problems?
17. How would you design a pipeline for large datasets while minimizing unnecessary work?
18. What are the trade-offs between sequential and parallel pipeline execution?

---

## 36. Quick Revision

### Stream Pipeline

```text
Source
  ↓
Intermediate Operations
  ↓
Terminal Operation
```

### Execution

```text
Pipeline definition
       ↓
Terminal operation
       ↓
Source traversal
       ↓
Elements flow through stages
       ↓
Final result / side effect
```

### Key Concepts

```text
Intermediate operations
        ↓
Lazy

Terminal operation
        ↓
Triggers evaluation

Stateless operations
        ↓
filter / map / flatMap

Stateful operations
        ↓
sorted / distinct

Short-circuiting
        ↓
findFirst / findAny / anyMatch / limit

Parallel execution
        ↓
Spliterator + partitioning + combining
```

### Most Important Interview Mental Model

> **A Stream pipeline is a description of a computation. The terminal operation triggers evaluation, and elements are processed through the pipeline stages rather than requiring a separate collection for every intermediate operation.**

---

## 37. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [18 - Stream Operations](18-Stream-Operations.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [20 - Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [21 - FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [23 - Match and Find Operations](23-Match-and-Find-Operations.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

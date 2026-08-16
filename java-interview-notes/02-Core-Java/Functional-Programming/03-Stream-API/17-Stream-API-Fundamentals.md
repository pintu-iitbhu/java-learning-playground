# Stream API Fundamentals

## 1. Overview

The **Stream API** was introduced in Java 8 to process collections and other data sources in a declarative and functional style.

A Stream represents a **sequence of elements that can be processed through a pipeline of operations**.

A Stream is not a data structure and does not store elements itself. Instead, it provides a way to describe and execute computations over a data source.

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

List<Integer> evenNumbers = numbers.stream()
        .filter(n -> n % 2 == 0)
        .toList();

System.out.println(evenNumbers);
```

Output:

```text
[2, 4]
```

The pipeline can be viewed as:

```text
Data Source
    ↓
Stream
    ↓
filter()
    ↓
toList()
    ↓
Result
```

---

## 2. Why Does Stream API Exist?

Before Java 8, collection processing was commonly written using explicit loops.

### Traditional approach

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

List<Integer> evenNumbers = new ArrayList<>();

for (Integer number : numbers) {
    if (number % 2 == 0) {
        evenNumbers.add(number);
    }
}
```

Using Stream API:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

List<Integer> evenNumbers = numbers.stream()
        .filter(number -> number % 2 == 0)
        .toList();
```

The Stream version expresses **what should happen** rather than explicitly describing every iteration step.

### Main goals

Stream API provides:

* Declarative data processing
* Functional-style programming
* Composable operations
* Lazy evaluation
* Pipeline-based processing
* Easier transformation of collections
* Support for parallel processing
* Reduction and aggregation operations

---

## 3. What Is a Stream?

A Stream is a sequence of elements supporting sequential and parallel aggregate operations.

Conceptually:

```text
Source → Stream → Operations → Result
```

For example:

```java
List<String> names = List.of("Alice", "Bob", "Charlie");

long count = names.stream()
        .filter(name -> name.length() > 3)
        .count();
```

Here:

```text
names
  ↓
stream()
  ↓
filter()
  ↓
count()
```

The Stream does not modify the original `names` list.

---

## 4. Stream Is Not a Collection

This is an important interview distinction.

### Collection

A Collection:

* Stores data
* Represents a data structure
* Can generally be traversed multiple times
* Provides operations for managing elements

Example:

```java
List<Integer> numbers = List.of(1, 2, 3, 4);
```

### Stream

A Stream:

* Does not store elements
* Represents a computation over a data source
* Is consumed after a terminal operation
* Provides functional-style processing

Example:

```java
Stream<Integer> stream = numbers.stream();
```

Conceptually:

```text
Collection
    ↓
stores elements

Stream
    ↓
processes elements
```

---

## 5. Stream Characteristics

A Stream has several important characteristics.

### 5.1 Does Not Store Data

A Stream operates on a source.

```java
List<Integer> numbers = List.of(1, 2, 3);

Stream<Integer> stream = numbers.stream();
```

The stream does not create another collection containing the same elements.

---

### 5.2 Does Not Modify the Source by Default

Consider:

```java
List<Integer> numbers = new ArrayList<>(List.of(1, 2, 3));

List<Integer> result = numbers.stream()
        .map(n -> n * 2)
        .toList();
```

The original list remains:

```text
numbers = [1, 2, 3]
result  = [2, 4, 6]
```

Stream operations generally produce a new result rather than modifying the source.

However, side effects inside lambda expressions can still mutate external state, which should generally be avoided.

---

### 5.3 Streams Are Consumable

A Stream can normally be traversed only once.

```java
Stream<Integer> stream = Stream.of(1, 2, 3);

stream.count();

stream.forEach(System.out::println);
```

The second operation throws:

```text
java.lang.IllegalStateException:
stream has already been operated upon or closed
```

If another traversal is required, create another stream:

```java
Stream<Integer> stream1 = numbers.stream();
long count = stream1.count();

Stream<Integer> stream2 = numbers.stream();
stream2.forEach(System.out::println);
```

---

### 5.4 Streams Are Lazy

Most Stream operations do not execute immediately.

For example:

```java
Stream<Integer> stream = numbers.stream()
        .filter(n -> {
            System.out.println("Filtering: " + n);
            return n % 2 == 0;
        });
```

Nothing is printed yet.

Execution starts when a terminal operation is invoked:

```java
stream.toList();
```

This is because `filter()` is an intermediate operation while `toList()` is a terminal operation.

---

## 6. Stream Pipeline

A Stream pipeline consists of three major parts:

```text
Source
  ↓
Intermediate Operations
  ↓
Terminal Operation
```

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 10)
        .toList();
```

Breakdown:

### Source

```java
numbers.stream()
```

### Intermediate operations

```java
.filter(...)
.map(...)
```

### Terminal operation

```java
.toList()
```

Complete pipeline:

```text
numbers
   ↓
stream()
   ↓
filter()
   ↓
map()
   ↓
toList()
   ↓
result
```

---

## 7. Stream Sources

Streams can be created from many different sources.

### 7.1 Collection

```java
List<String> names = List.of("Alice", "Bob");

Stream<String> stream = names.stream();
```

---

### 7.2 Set

```java
Set<Integer> numbers = Set.of(1, 2, 3);

Stream<Integer> stream = numbers.stream();
```

---

### 7.3 Arrays

```java
int[] numbers = {1, 2, 3, 4};

IntStream stream = Arrays.stream(numbers);
```

---

### 7.4 Stream.of()

```java
Stream<String> stream =
        Stream.of("Java", "Go", "C++");
```

---

### 7.5 Stream.generate()

Creates an potentially infinite stream.

```java
Stream<Double> randomNumbers =
        Stream.generate(Math::random);
```

Usually combined with a short-circuiting or limiting operation:

```java
List<Double> numbers = Stream.generate(Math::random)
        .limit(5)
        .toList();
```

---

### 7.6 Stream.iterate()

Creates a stream based on repeated computation.

```java
List<Integer> numbers = Stream.iterate(
        1,
        n -> n + 1
)
.limit(5)
.toList();
```

Result:

```text
[1, 2, 3, 4, 5]
```

---

## 8. Intermediate Operations

Intermediate operations transform or configure a Stream.

Examples:

```java
filter()
map()
flatMap()
distinct()
sorted()
limit()
skip()
peek()
```

Example:

```java
List<String> result = names.stream()
        .filter(name -> name.length() > 3)
        .map(String::toUpperCase)
        .toList();
```

Intermediate operations return another Stream.

Conceptually:

```text
Stream
  ↓
filter()
  ↓
Stream
  ↓
map()
  ↓
Stream
```

They do not normally execute immediately.

---

## 9. Terminal Operations

A terminal operation triggers stream processing and produces a final result or side effect.

Examples:

```java
toList()
collect()
forEach()
count()
reduce()
min()
max()
findFirst()
findAny()
anyMatch()
allMatch()
noneMatch()
```

Example:

```java
long count = numbers.stream()
        .filter(n -> n > 10)
        .count();
```

`count()` terminates the pipeline.

After the terminal operation, the Stream cannot be reused.

---

## 10. Stateless vs Stateful Operations

This distinction becomes important for SDE-2/SDE-3 interviews.

### Stateless operations

An operation can process an element without remembering previous elements.

Examples:

```java
filter()
map()
flatMap()
peek()
```

For example:

```java
numbers.stream()
        .map(n -> n * 2);
```

Each element can be transformed independently.

---

### Stateful operations

Some operations need information about multiple elements.

Examples:

```java
sorted()
distinct()
```

For example:

```java
numbers.stream()
        .sorted()
        .toList();
```

To produce sorted output, the implementation may need to examine and retain elements before producing the final ordering.

This can affect memory usage and performance.

---

## 11. Intermediate vs Terminal Operations

| Type         | Examples    | Executes Immediately? | Returns       |
| ------------ | ----------- | --------------------: | ------------- |
| Intermediate | `filter()`  |                    No | `Stream`      |
| Intermediate | `map()`     |                    No | `Stream`      |
| Intermediate | `flatMap()` |                    No | `Stream`      |
| Intermediate | `sorted()`  |                    No | `Stream`      |
| Terminal     | `toList()`  |                   Yes | `List`        |
| Terminal     | `collect()` |                   Yes | Result        |
| Terminal     | `count()`   |                   Yes | `long`        |
| Terminal     | `reduce()`  |                   Yes | Reduced value |
| Terminal     | `forEach()` |                   Yes | `void`        |

---

## 12. Example: Complete Pipeline

Consider:

```java
List<String> names = List.of(
        "Alice",
        "Bob",
        "Alexander",
        "John",
        "Andrew"
);

List<String> result = names.stream()
        .filter(name -> name.length() > 4)
        .map(String::toUpperCase)
        .sorted()
        .toList();
```

Conceptually:

```text
Source
  │
  ▼
names
  │
  ▼
filter(length > 4)
  │
  ▼
map(toUpperCase)
  │
  ▼
sorted
  │
  ▼
toList()
  │
  ▼
Result
```

Result:

```text
[ALEXANDER, ALICE, ANDREW]
```

---

## 13. Streams Process Data Through Pipelines

It is useful to understand that Stream processing is not necessarily equivalent to creating a separate collection after every operation.

Consider:

```java
numbers.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 10)
        .toList();
```

Conceptually, an element can flow through the pipeline:

```text
1 → filter → rejected

2 → filter → map → 20 → result

3 → filter → rejected

4 → filter → map → 40 → result
```

This pipeline-oriented model is one of the key ideas behind the Stream API.

---

## 14. Stream Does Not Necessarily Mean "Loop Replacement"

A common misconception is:

> "Streams are just a shorter syntax for loops."

This is incomplete.

Streams provide a higher-level abstraction for:

* Transformation
* Filtering
* Aggregation
* Reduction
* Composition
* Lazy processing
* Potential parallel execution

For example:

```java
int total = orders.stream()
        .filter(Order::isCompleted)
        .mapToInt(Order::getAmount)
        .sum();
```

The code expresses the computation:

```text
Orders
  ↓
Completed orders
  ↓
Amounts
  ↓
Sum
```

rather than explicitly controlling iteration.

---

## 15. Stream vs Collection

| Feature             | Collection            | Stream                                   |
| ------------------- | --------------------- | ---------------------------------------- |
| Stores data         | Yes                   | No                                       |
| Represents          | Data                  | Computation                              |
| Traversal           | Multiple              | Normally once                            |
| Lazy                | No                    | Yes                                      |
| Data transformation | Limited               | Core purpose                             |
| Pipeline operations | No                    | Yes                                      |
| Parallel processing | Not directly          | Supported                                |
| Modification        | Depends on collection | Operations generally don't modify source |

---

## 16. Sequential Streams

A normal stream is sequential by default.

```java
numbers.stream()
        .map(this::process)
        .toList();
```

Processing occurs sequentially unless a parallel stream is explicitly used.

---

## 17. Parallel Streams

A stream can be converted into a parallel stream:

```java
numbers.parallelStream()
        .map(this::process)
        .toList();
```

Or:

```java
numbers.stream()
        .parallel()
        .map(this::process)
        .toList();
```

Parallel streams use Java's common Fork/Join infrastructure by default.

However:

> **Parallel streams are not automatically faster.**

They introduce overhead related to:

* Splitting work
* Scheduling tasks
* Synchronization
* Combining results
* Thread management

They are most useful when the workload is suitable for parallel processing.

Parallel streams are covered in detail in:

```text
31-Parallel-Streams.md
```

---

## 18. Stream Ordering

Some streams have an encounter order.

For example:

```java
List<Integer> numbers = List.of(1, 2, 3, 4);
```

Generally:

```java
numbers.stream()
        .forEach(System.out::println);
```

preserves the encounter order for a sequential ordered stream.

Parallel processing introduces additional considerations.

For ordered streams:

```java
numbers.parallelStream()
        .forEachOrdered(System.out::println);
```

can preserve encounter order for the terminal operation.

However, preserving ordering can reduce some of the benefits of parallel execution.

---

## 19. Streams and Side Effects

Avoid unnecessary side effects inside stream operations.

Avoid:

```java
List<Integer> result = new ArrayList<>();

numbers.stream()
        .filter(n -> n % 2 == 0)
        .forEach(result::add);
```

Prefer:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .toList();
```

The second version expresses the result directly.

This becomes particularly important with parallel streams.

Bad:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .forEach(result::add);
```

This introduces shared mutable state and can cause correctness and thread-safety problems.

---

## 20. Streams Are Not Always the Best Choice

Streams are useful, but they should not be forced into every situation.

A traditional loop can sometimes be clearer:

```java
for (Order order : orders) {
    if (order.isInvalid()) {
        throw new IllegalStateException();
    }

    process(order);
}
```

Trying to force this into a complicated Stream pipeline may make the code harder to understand.

The goal is not:

```text
Maximum Streams
```

The goal is:

```text
Clear + Correct + Maintainable Code
```

---

## 21. Common Mistakes

### Mistake 1: Reusing a Stream

```java
Stream<Integer> stream = numbers.stream();

stream.count();
stream.toList(); // Error
```

Create a new Stream when another traversal is required.

---

### Mistake 2: Assuming Intermediate Operations Execute Immediately

```java
numbers.stream()
        .filter(n -> {
            System.out.println(n);
            return n > 2;
        });
```

Nothing is necessarily processed because there is no terminal operation.

---

### Mistake 3: Using `peek()` for Business Logic

Avoid:

```java
orders.stream()
        .peek(this::saveOrder)
        .toList();
```

`peek()` is primarily intended for debugging/inspection, not business-side effects.

---

### Mistake 4: Mutating External State

Avoid:

```java
List<String> result = new ArrayList<>();

users.stream()
        .filter(User::isActive)
        .forEach(user -> result.add(user.getName()));
```

Prefer:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

---

### Mistake 5: Assuming Parallel Means Faster

This:

```java
numbers.parallelStream()
```

does not guarantee better performance.

Parallelism should be evaluated based on:

* Dataset size
* Work per element
* CPU availability
* Operation characteristics
* Ordering requirements
* Splitting/combining overhead
* Shared-state behavior

---

## 22. Important Rules

### Rule 1

A Stream is **not a Collection**.

### Rule 2

A Stream does **not store data**.

### Rule 3

Streams are normally **single-use**.

### Rule 4

Intermediate operations are generally **lazy**.

### Rule 5

A terminal operation triggers pipeline evaluation.

### Rule 6

Intermediate operations return another Stream.

### Rule 7

Avoid side effects inside stream pipelines.

### Rule 8

Do not assume parallel streams are faster.

### Rule 9

Streams generally should not modify their source.

### Rule 10

Prefer readability over unnecessarily complex Stream pipelines.

---

## 23. How to Think About a Stream

When reading:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .sorted()
        .toList();
```

Think:

```text
What is my source?
        ↓
users

What elements do I want?
        ↓
active users

What transformation do I need?
        ↓
User → name

How should the result be ordered?
        ↓
sorted

What should I produce?
        ↓
List<String>
```

This mental model is more valuable than memorizing individual Stream methods.

---

## 24. Interview Questions

### SDE-1

1. What is the Stream API?
2. Why was Stream API introduced?
3. What is the difference between a Stream and a Collection?
4. Does a Stream store data?
5. Can a Stream be reused?
6. What is a Stream pipeline?
7. What are intermediate operations?
8. What are terminal operations?
9. Give examples of intermediate operations.
10. Give examples of terminal operations.
11. What does lazy evaluation mean in Streams?
12. Does `filter()` execute immediately?
13. What triggers Stream execution?
14. How do you create a Stream from a Collection?
15. How do you create a Stream from an array?
16. What is `parallelStream()`?

---

### SDE-2

1. Why are Stream intermediate operations lazy?
2. How does a Stream pipeline execute?
3. What is the difference between stateless and stateful Stream operations?
4. Why is `sorted()` considered stateful?
5. Why should side effects generally be avoided in Stream pipelines?
6. What happens when a Stream is consumed twice?
7. How does Stream processing differ from manually iterating over a Collection?
8. What is the difference between `stream()` and `parallelStream()`?
9. When should you avoid parallel streams?
10. Why doesn't parallel execution automatically improve performance?
11. How does encounter order affect Stream processing?
12. Why can `forEach()` be problematic with parallel streams?
13. What is the purpose of `forEachOrdered()`?
14. Why is `peek()` generally not suitable for business logic?
15. Can Stream operations modify the original Collection?
16. What are the performance implications of stateful Stream operations?

---

### SDE-3

1. Explain the internal architecture of a Stream pipeline.
2. How does lazy evaluation enable pipeline optimization?
3. How are elements propagated through a Stream pipeline?
4. How do stateful operations affect memory consumption?
5. How does parallel Stream execution partition work?
6. What role does `Spliterator` play in Stream processing?
7. What are the trade-offs of ordered vs unordered streams?
8. How does shared mutable state affect parallel Streams?
9. When would you choose an explicit ExecutorService instead of parallel streams?
10. How would you benchmark a sequential Stream against a parallel Stream?
11. What types of workloads benefit from parallel Streams?
12. Why can a Stream pipeline be slower than a traditional loop?
13. How do boxing and unboxing affect Stream performance?
14. When would you use primitive Streams such as `IntStream`?
15. How would you design a Stream-based API for a high-throughput backend system?
16. When should Stream API be avoided in production code?
17. How do laziness and short-circuiting interact?
18. What are the concurrency implications of stateful operations in parallel pipelines?

---

## 25. Quick Revision

```text
Stream API
│
├── Represents a computation over data
│
├── Does not store data
│
├── Usually single-use
│
├── Supports functional-style processing
│
├── Pipeline
│   ├── Source
│   ├── Intermediate Operations
│   └── Terminal Operation
│
├── Intermediate Operations
│   ├── filter
│   ├── map
│   ├── flatMap
│   ├── sorted
│   ├── distinct
│   ├── limit
│   └── skip
│
├── Terminal Operations
│   ├── toList
│   ├── collect
│   ├── reduce
│   ├── count
│   ├── forEach
│   ├── findFirst
│   └── matching operations
│
├── Important Properties
│   ├── Lazy
│   ├── Composable
│   ├── Single-use
│   └── Supports parallel execution
│
└── Important Cautions
    ├── Avoid side effects
    ├── Don't assume parallel is faster
    ├── Don't overuse streams
    └── Prefer readable pipelines
```

---

## 26. Key Takeaways

1. **A Stream represents a computation, not stored data.**
2. **Streams process elements from a source through a pipeline.**
3. **A pipeline consists of a source, intermediate operations, and a terminal operation.**
4. **Intermediate operations are generally lazy.**
5. **Terminal operations trigger execution.**
6. **Streams are normally single-use.**
7. **Streams support sequential and parallel processing.**
8. **Avoid shared mutable state and unnecessary side effects.**
9. **Parallel Streams are not automatically faster.**
10. **The goal of Stream API is declarative and composable data processing, not simply replacing every loop.**

---

## 27. Related Topics

* [18 - Stream Operations](18-Stream-Operations.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [20 - Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [21 - FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [24 - Collect and Collectors](24-Collect-and-Collectors.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

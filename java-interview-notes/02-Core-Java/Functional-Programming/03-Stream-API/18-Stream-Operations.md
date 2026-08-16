# Stream Operations

## 1. Overview

Stream operations are the building blocks used to process elements in a Java Stream pipeline.

They can be broadly divided into:

```text
Stream Operations
│
├── Intermediate Operations
│   ├── filter()
│   ├── map()
│   ├── flatMap()
│   ├── distinct()
│   ├── sorted()
│   ├── peek()
│   ├── limit()
│   ├── skip()
│   ├── takeWhile()
│   └── dropWhile()
│
└── Terminal Operations
    ├── forEach()
    ├── forEachOrdered()
    ├── toList()
    ├── collect()
    ├── reduce()
    ├── count()
    ├── min()
    ├── max()
    ├── findFirst()
    ├── findAny()
    ├── anyMatch()
    ├── allMatch()
    └── noneMatch()
```

A typical Stream pipeline looks like:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .sorted()
        .toList();
```

The operations form a pipeline:

```text
Source
  ↓
filter()
  ↓
map()
  ↓
sorted()
  ↓
toList()
  ↓
Result
```

---

## 2. Why Stream Operations Exist

Without Stream API, collection processing usually requires explicit control flow.

```java
List<String> result = new ArrayList<>();

for (User user : users) {
    if (user.isActive()) {
        result.add(user.getName());
    }
}

result.sort(String::compareTo);
```

Using Stream operations:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .sorted()
        .toList();
```

The Stream version expresses the transformation as a sequence of operations.

---

## 3. Classification of Stream Operations

### Intermediate Operations

Intermediate operations:

* Return another Stream
* Are generally lazy
* Can be chained
* Configure or transform the pipeline

Example:

```java
Stream<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2);
```

Neither `filter()` nor `map()` produces the final result.

---

### Terminal Operations

Terminal operations:

* Trigger Stream execution
* Produce a final result or side effect
* Consume the Stream

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 10)
        .map(n -> n * 2)
        .toList();
```

Here `toList()` is the terminal operation.

---

## 4. `filter()`

`filter()` selects elements that satisfy a condition.

### Syntax

```java
stream.filter(Predicate<T>)
```

### Example

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

List<Integer> evenNumbers = numbers.stream()
        .filter(n -> n % 2 == 0)
        .toList();
```

Result:

```text
[2, 4]
```

### Important Point

`filter()` does not transform an element.

It decides whether an element should continue through the pipeline.

```text
Input
 ↓
Predicate
 ↓
true  → continue
false → discard
```

### Method Reference Example

```java
List<User> activeUsers = users.stream()
        .filter(User::isActive)
        .toList();
```

---

## 5. `map()`

`map()` transforms every element into another value.

### Syntax

```java
stream.map(Function<T, R>)
```

### Example

```java
List<String> names = List.of("Alice", "Bob", "Charlie");

List<Integer> lengths = names.stream()
        .map(String::length)
        .toList();
```

Result:

```text
[5, 3, 7]
```

Conceptually:

```text
Alice   → 5
Bob     → 3
Charlie → 7
```

### Important Property

`map()` normally maintains the number of elements.

```text
N input elements
      ↓
map()
      ↓
N output elements
```

This is one important difference between `map()` and `filter()`.

---

## 6. `map()` with Objects

Suppose:

```java
class User {
    private String name;
    private boolean active;

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}
```

We can transform:

```java
List<String> names = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

The pipeline becomes:

```text
User
 ↓
filter active users
 ↓
User
 ↓
extract name
 ↓
String
```

---

## 7. `mapToInt()`, `mapToLong()` and `mapToDouble()`

When transforming objects into primitive numeric values, primitive Stream operations can be useful.

Example:

```java
int totalAge = users.stream()
        .mapToInt(User::getAge)
        .sum();
```

Instead of:

```java
int totalAge = users.stream()
        .map(User::getAge)
        .reduce(0, Integer::sum);
```

Primitive Streams avoid unnecessary boxing in many situations.

Available variants include:

```java
mapToInt()
mapToLong()
mapToDouble()
```

---

## 8. `flatMap()`

`flatMap()` transforms each element into a Stream and then flattens the resulting Streams into one Stream.

This is particularly useful for nested collections.

Example:

```java
List<List<Integer>> numbers = List.of(
        List.of(1, 2),
        List.of(3, 4),
        List.of(5, 6)
);
```

Using `flatMap()`:

```java
List<Integer> result = numbers.stream()
        .flatMap(List::stream)
        .toList();
```

Result:

```text
[1, 2, 3, 4, 5, 6]
```

Conceptually:

```text
[List(1,2), List(3,4), List(5,6)]
              ↓
           flatMap()
              ↓
[1, 2, 3, 4, 5, 6]
```

Detailed `flatMap()` behavior is covered in:

```text
21-FlatMap-and-Nested-Data.md
```

---

## 9. `distinct()`

`distinct()` removes duplicate elements.

```java
List<Integer> numbers =
        List.of(1, 2, 2, 3, 3, 3, 4);

List<Integer> result = numbers.stream()
        .distinct()
        .toList();
```

Result:

```text
[1, 2, 3, 4]
```

### Important Point

`distinct()` uses equality semantics.

For objects, correct `equals()` and `hashCode()` implementations are important.

```java
users.stream()
        .distinct()
        .toList();
```

Whether duplicate users are recognized depends on how `equals()` and `hashCode()` are implemented.

### Performance Consideration

`distinct()` may require maintaining state about previously encountered elements.

Therefore, it is a **stateful intermediate operation**.

---

## 10. `sorted()`

`sorted()` sorts Stream elements.

### Natural Ordering

```java
List<Integer> result = numbers.stream()
        .sorted()
        .toList();
```

Result:

```text
[1, 2, 3, 4, 5]
```

### Custom Ordering

```java
List<String> result = names.stream()
        .sorted(Comparator.comparingInt(String::length))
        .toList();
```

### Reverse Ordering

```java
List<Integer> result = numbers.stream()
        .sorted(Comparator.reverseOrder())
        .toList();
```

### Important Point

`sorted()` is a **stateful intermediate operation** because sorting requires knowledge of multiple elements.

---

## 11. `peek()`

`peek()` allows inspection of elements as they pass through the pipeline.

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .peek(n -> System.out.println("After filter: " + n))
        .map(n -> n * 10)
        .toList();
```

It is primarily useful for debugging or observing pipeline behavior.

### Avoid Using `peek()` for Business Logic

Avoid:

```java
users.stream()
        .peek(this::saveUser)
        .toList();
```

Business logic should generally be expressed using appropriate operations rather than relying on `peek()`.

### Important

`peek()` is lazy.

This does not execute the lambda:

```java
numbers.stream()
        .peek(System.out::println);
```

A terminal operation is required:

```java
numbers.stream()
        .peek(System.out::println)
        .toList();
```

---

## 12. `limit()`

`limit()` restricts the number of elements processed.

```java
List<Integer> result = Stream.of(1, 2, 3, 4, 5)
        .limit(3)
        .toList();
```

Result:

```text
[1, 2, 3]
```

It is especially useful with potentially infinite streams.

```java
List<Integer> numbers = Stream.iterate(1, n -> n + 1)
        .limit(10)
        .toList();
```

---

## 13. `skip()`

`skip()` skips the first N elements.

```java
List<Integer> result = Stream.of(1, 2, 3, 4, 5)
        .skip(2)
        .toList();
```

Result:

```text
[3, 4, 5]
```

A common combination is:

```java
List<Integer> page = numbers.stream()
        .skip(20)
        .limit(10)
        .toList();
```

Conceptually:

```text
skip first 20
      ↓
take next 10
```

For large datasets, however, Stream-based pagination is not automatically a substitute for database-level pagination.

---

## 14. `takeWhile()`

`takeWhile()` takes elements while the predicate remains true.

Example:

```java
List<Integer> result = Stream.of(2, 4, 6, 7, 8, 10)
        .takeWhile(n -> n % 2 == 0)
        .toList();
```

Result:

```text
[2, 4, 6]
```

Processing stops when `7` is encountered.

Conceptually:

```text
2 → true  → take
4 → true  → take
6 → true  → take
7 → false → stop
8 → not processed
10 → not processed
```

`takeWhile()` was introduced in Java 9.

---

## 15. `dropWhile()`

`dropWhile()` skips elements while the predicate remains true.

```java
List<Integer> result = Stream.of(2, 4, 6, 7, 8, 10)
        .dropWhile(n -> n % 2 == 0)
        .toList();
```

Result:

```text
[7, 8, 10]
```

Conceptually:

```text
2 → true  → drop
4 → true  → drop
6 → true  → drop
7 → false → start retaining
8 → retain
10 → retain
```

`dropWhile()` was introduced in Java 9.

---

# 16. `forEach()`

`forEach()` performs an action for every element.

```java
numbers.stream()
        .forEach(System.out::println);
```

Example:

```java
users.stream()
        .forEach(user -> sendNotification(user));
```

### Important

`forEach()` is a terminal operation.

It returns:

```text
void
```

### Side Effects

`forEach()` is often used for side effects, so use it carefully.

For example, this is generally fine:

```java
users.stream()
        .forEach(this::sendNotification);
```

when sending the notification is explicitly the desired terminal action.

But avoid using `forEach()` merely to construct a result:

```java
List<String> names = new ArrayList<>();

users.stream()
        .forEach(user -> names.add(user.getName()));
```

Prefer:

```java
List<String> names = users.stream()
        .map(User::getName)
        .toList();
```

---

## 17. `forEachOrdered()`

`forEachOrdered()` performs an action while respecting encounter order when the stream has one.

```java
numbers.parallelStream()
        .forEachOrdered(System.out::println);
```

This is particularly relevant when using parallel streams.

### `forEach()` vs `forEachOrdered()`

```text
forEach()
    ↓
ordering may not be preserved in parallel execution

forEachOrdered()
    ↓
preserves encounter order
```

Ordering constraints can reduce parallel processing benefits.

---

## 18. `count()`

`count()` returns the number of elements.

```java
long count = numbers.stream()
        .filter(n -> n % 2 == 0)
        .count();
```

Example:

```text
numbers = [1,2,3,4,5]

filter even
    ↓
[2,4]

count
    ↓
2
```

Return type:

```java
long
```

not `int`.

---

## 19. `min()` and `max()`

These operations find the minimum or maximum element according to a comparator.

```java
Optional<Integer> minimum = numbers.stream()
        .min(Integer::compareTo);
```

Maximum:

```java
Optional<Integer> maximum = numbers.stream()
        .max(Integer::compareTo);
```

The result is an `Optional` because the Stream might be empty.

Example:

```java
Optional<Integer> max = numbers.stream()
        .max(Integer::compareTo);

max.ifPresent(System.out::println);
```

---

## 20. `findFirst()`

`findFirst()` returns the first element according to encounter order.

```java
Optional<Integer> first = numbers.stream()
        .filter(n -> n > 3)
        .findFirst();
```

Because there might be no matching element, the result is:

```java
Optional<Integer>
```

---

## 21. `findAny()`

`findAny()` returns any element from the Stream.

```java
Optional<Integer> result = numbers.parallelStream()
        .filter(n -> n > 3)
        .findAny();
```

`findAny()` can be useful when the exact element does not matter and parallel execution is involved.

### `findFirst()` vs `findAny()`

```text
findFirst()
    ↓
requires first element according to encounter order

findAny()
    ↓
any matching element is acceptable
```

This distinction can matter for parallel Streams.

---

## 22. `anyMatch()`

Returns `true` if at least one element matches the predicate.

```java
boolean exists = numbers.stream()
        .anyMatch(n -> n > 10);
```

Conceptually:

```text
Element
 ↓
matches?
 ↓
true → stop
false → continue
```

This is a **short-circuiting terminal operation**.

---

## 23. `allMatch()`

Returns `true` if all elements match the predicate.

```java
boolean allPositive = numbers.stream()
        .allMatch(n -> n > 0);
```

It can terminate early when a non-matching element is found.

```text
Element
 ↓
matches?
 ↓
false → stop
true → continue
```

---

## 24. `noneMatch()`

Returns `true` if no element matches the predicate.

```java
boolean noneNegative = numbers.stream()
        .noneMatch(n -> n < 0);
```

It can terminate early when a matching element is found.

---

## 25. Match Operations Summary

| Operation     | Returns `true` when   | Can stop early? |
| ------------- | --------------------- | --------------: |
| `anyMatch()`  | At least one matches  |             Yes |
| `allMatch()`  | Every element matches |             Yes |
| `noneMatch()` | No element matches    |             Yes |

These are short-circuiting terminal operations.

---

## 26. `reduce()`

`reduce()` combines multiple elements into a single result.

Example:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Conceptually:

```text
0 + 1 + 2 + 3 + 4 + 5
                ↓
               15
```

Another example:

```java
int product = numbers.stream()
        .reduce(1, (a, b) -> a * b);
```

Detailed reduction concepts are covered in:

```text
20-Map-Filter-Reduce.md
```

---

## 27. `collect()`

`collect()` performs a mutable reduction and is commonly used to create collections or aggregate data.

Example:

```java
List<String> result = names.stream()
        .filter(name -> name.length() > 4)
        .collect(Collectors.toList());
```

Modern Java can use:

```java
List<String> result = names.stream()
        .filter(name -> name.length() > 4)
        .toList();
```

`collect()` becomes particularly powerful with `Collectors`.

Examples:

```java
Collectors.groupingBy(...)
Collectors.partitioningBy(...)
Collectors.toMap(...)
Collectors.joining(...)
```

These are covered in:

```text
24-Collect-and-Collectors.md
25-Grouping-and-Partitioning.md
26-Advanced-Collectors.md
```

---

# 28. Operation Categories

A useful way to remember Stream operations is to categorize them by what they do.

### Filtering

```text
filter()
distinct()
takeWhile()
dropWhile()
```

### Transformation

```text
map()
mapToInt()
mapToLong()
mapToDouble()
flatMap()
```

### Ordering

```text
sorted()
```

### Limiting

```text
limit()
skip()
```

### Inspection

```text
peek()
```

### Aggregation

```text
count()
min()
max()
reduce()
collect()
```

### Finding

```text
findFirst()
findAny()
```

### Matching

```text
anyMatch()
allMatch()
noneMatch()
```

### Iteration

```text
forEach()
forEachOrdered()
```

---

# 29. Stateful vs Stateless Operations

| Operation     | Type                                      |
| ------------- | ----------------------------------------- |
| `filter()`    | Stateless                                 |
| `map()`       | Stateless                                 |
| `flatMap()`   | Stateless                                 |
| `peek()`      | Stateless                                 |
| `limit()`     | Stateful/short-circuiting characteristics |
| `skip()`      | Stateful characteristics                  |
| `distinct()`  | Stateful                                  |
| `sorted()`    | Stateful                                  |
| `takeWhile()` | Stateful characteristics                  |
| `dropWhile()` | Stateful characteristics                  |

The important idea is that stateful operations may need to retain or coordinate information across elements.

This can affect:

* Memory usage
* Parallel execution
* Performance
* Pipeline behavior

---

# 30. Short-Circuiting Operations

Some operations can stop processing before consuming the entire source.

Examples:

```java
anyMatch()
allMatch()
noneMatch()
findFirst()
findAny()
limit()
takeWhile()
```

Example:

```java
boolean found = Stream.of(1, 2, 3, 4, 5)
        .anyMatch(n -> n == 3);
```

Conceptually:

```text
1 → false
2 → false
3 → true
       ↓
     STOP
```

There is no need to inspect `4` and `5`.

Detailed behavior is covered in:

```text
30-Short-Circuiting.md
```

---

# 31. Combining Multiple Operations

The real power of Streams comes from composing operations.

Example:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .filter(user -> user.getAge() >= 18)
        .map(User::getName)
        .map(String::toUpperCase)
        .sorted()
        .toList();
```

Pipeline:

```text
Users
  ↓
Active users
  ↓
Adults
  ↓
Names
  ↓
Uppercase
  ↓
Sorted
  ↓
List
```

This is a declarative description of a data transformation.

---

# 32. Example: Real-World Order Processing

Suppose we have:

```java
class Order {
    boolean isCompleted();
    BigDecimal getAmount();
}
```

We want the total amount of completed orders.

```java
BigDecimal total = orders.stream()
        .filter(Order::isCompleted)
        .map(Order::getAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
```

Pipeline:

```text
Orders
  ↓
completed orders
  ↓
amounts
  ↓
sum
```

This style is particularly useful for data transformation and aggregation.

---

# 33. Performance Considerations

Stream API introduces abstraction and sometimes additional overhead.

Potential sources of overhead include:

* Lambda invocation
* Object allocation
* Boxing/unboxing
* Pipeline construction
* Stateful operations
* Parallel task management
* Synchronization
* Ordering constraints

For numeric-heavy workloads, primitive streams can help:

```java
int sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

instead of:

```java
Integer sum = numbers.stream()
        .reduce(0, Integer::sum);
```

However, performance should be measured rather than assumed.

---

# 34. Readability vs Cleverness

Avoid unnecessarily complicated pipelines.

Hard to read:

```java
Map<Boolean, List<String>> result = users.stream()
        .collect(Collectors.partitioningBy(
                User::isActive,
                Collectors.mapping(
                        User::getName,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted()
                                        .toList()
                        )
                )
        ));
```

Sometimes breaking the operation into multiple clearly named steps is better.

The goal is:

```text
Readable
+
Correct
+
Maintainable
```

not:

```text
Maximum number of Stream operations
```

---

# 35. Common Interview Traps

### Trap 1

`map()` does not filter elements.

```java
map()
```

transforms.

```java
filter()
```

selects.

---

### Trap 2

`filter()` does not transform the element.

It either keeps or discards it.

---

### Trap 3

`sorted()` is not stateless.

It needs information about multiple elements.

---

### Trap 4

`findAny()` does not guarantee the first element.

Use `findFirst()` when encounter order matters.

---

### Trap 5

`count()` returns `long`.

```java
long count = stream.count();
```

---

### Trap 6

`anyMatch()` can stop early.

It does not necessarily process every element.

---

### Trap 7

`peek()` is not intended as a general-purpose side-effect mechanism.

---

### Trap 8

A Stream pipeline without a terminal operation may not execute.

```java
numbers.stream()
        .filter(n -> n > 10);
```

does not produce a result.

---

### Trap 9

Parallel Streams do not automatically improve performance.

---

### Trap 10

`map()` and `flatMap()` are not interchangeable.

```text
map()
    one input → one output

flatMap()
    one input → multiple outputs → flattened
```

---

# 36. Interview Questions

## SDE-1

1. What are Stream operations?
2. What is the difference between intermediate and terminal operations?
3. What does `filter()` do?
4. What does `map()` do?
5. What is the difference between `map()` and `filter()`?
6. What does `flatMap()` do?
7. What does `distinct()` do?
8. What does `sorted()` do?
9. What does `peek()` do?
10. What is `limit()`?
11. What is `skip()`?
12. What does `count()` return?
13. What does `findFirst()` return?
14. What does `findAny()` return?
15. What is `anyMatch()`?
16. What is `allMatch()`?
17. What is `noneMatch()`?
18. What is `reduce()`?
19. What is `collect()`?
20. Which Stream operations are terminal operations?

---

## SDE-2

1. Why are intermediate Stream operations lazy?
2. What is the difference between stateless and stateful operations?
3. Why is `sorted()` stateful?
4. Why is `distinct()` stateful?
5. What is the difference between `map()` and `flatMap()`?
6. What is the difference between `findFirst()` and `findAny()`?
7. Why can `anyMatch()` terminate early?
8. Why can `allMatch()` terminate early?
9. Why can `noneMatch()` terminate early?
10. What happens if a Stream contains `filter()`, `map()`, and `limit()`?
11. How does short-circuiting affect pipeline execution?
12. Why should `peek()` not be used for business logic?
13. What are the risks of using mutable state inside `forEach()`?
14. How does `forEach()` differ from `forEachOrdered()`?
15. When should primitive Stream types be used?
16. What are the performance implications of `sorted()`?
17. Why can `parallelStream()` perform worse than `stream()`?
18. How does encounter order affect Stream operations?

---

## SDE-3

1. Explain how a Stream pipeline processes elements internally.
2. How does lazy evaluation enable optimization?
3. How do stateless operations differ from stateful operations internally?
4. How do stateful operations affect parallel Stream execution?
5. How does `Spliterator` relate to Stream processing?
6. What happens when a stateful operation such as `sorted()` appears in a parallel pipeline?
7. How do ordering guarantees affect parallel performance?
8. Why can `findAny()` be more suitable than `findFirst()` for parallel processing?
9. What are the trade-offs between `reduce()` and `collect()`?
10. How does boxing affect Stream performance?
11. When would you use `IntStream` instead of `Stream<Integer>`?
12. How would you optimize a CPU-intensive Stream pipeline?
13. How would you identify whether a Stream pipeline is actually faster than a loop?
14. What types of workloads are suitable for parallel Streams?
15. Why can side effects break assumptions in parallel pipelines?
16. How would you design a safe aggregation operation for parallel execution?
17. When should Stream API be avoided in production code?
18. How would you reason about memory consumption in a pipeline containing `distinct()` and `sorted()`?
19. How do short-circuiting operations interact with stateful operations?
20. What factors should be considered before replacing an imperative implementation with Streams?

---

# 37. Quick Revision

```text
Stream Operations
│
├── Intermediate
│   │
│   ├── Filtering
│   │   ├── filter()
│   │   ├── distinct()
│   │   ├── takeWhile()
│   │   └── dropWhile()
│   │
│   ├── Transformation
│   │   ├── map()
│   │   ├── mapToInt()
│   │   ├── mapToLong()
│   │   ├── mapToDouble()
│   │   └── flatMap()
│   │
│   ├── Ordering
│   │   └── sorted()
│   │
│   ├── Limiting
│   │   ├── limit()
│   │   └── skip()
│   │
│   └── Inspection
│       └── peek()
│
└── Terminal
    │
    ├── Iteration
    │   ├── forEach()
    │   └── forEachOrdered()
    │
    ├── Aggregation
    │   ├── count()
    │   ├── min()
    │   ├── max()
    │   ├── reduce()
    │   └── collect()
    │
    ├── Finding
    │   ├── findFirst()
    │   └── findAny()
    │
    └── Matching
        ├── anyMatch()
        ├── allMatch()
        └── noneMatch()
```

---

# 38. Key Takeaways

1. **Stream operations are divided into intermediate and terminal operations.**
2. **Intermediate operations are generally lazy and return another Stream.**
3. **Terminal operations trigger execution and consume the Stream.**
4. **`filter()` selects elements.**
5. **`map()` transforms elements.**
6. **`flatMap()` transforms and flattens nested structures.**
7. **`distinct()` removes duplicates.**
8. **`sorted()` orders elements and is stateful.**
9. **`limit()` and `skip()` control the number of processed elements.**
10. **`peek()` is primarily useful for inspection/debugging.**
11. **`reduce()` combines elements into a single result.**
12. **`collect()` performs mutable reduction and is heavily used with Collectors.**
13. **`findFirst()`, `findAny()`, `anyMatch()`, `allMatch()`, and `noneMatch()` can short-circuit.**
14. **Primitive Streams can reduce boxing overhead.**
15. **Streams should be used to improve clarity and composition, not merely to replace loops.**

---

## 39. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [20 - Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [21 - FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [22 - Sorted, Distinct, Limit and Skip](22-Sorted-Distinct-Limit-Skip.md)
* [23 - Match and Find Operations](23-Match-and-Find-Operations.md)
* [24 - Collect and Collectors](24-Collect-and-Collectors.md)
* [27 - Primitive Streams](27-Primitive-Streams.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

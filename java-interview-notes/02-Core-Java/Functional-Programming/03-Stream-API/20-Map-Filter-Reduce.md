# Map, Filter and Reduce

## 1. Overview

`map()`, `filter()`, and `reduce()` are three of the most important operations for understanding functional-style data processing with the Java Stream API.

They represent three fundamentally different types of computation:

```text
filter() → Select elements
map()    → Transform elements
reduce() → Combine elements
```

A common pipeline is:

```java
int sum = numbers.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 10)
        .reduce(0, Integer::sum);
```

Conceptually:

```text
Source
  ↓
filter()
  ↓
map()
  ↓
reduce()
  ↓
Single Result
```

Example:

```text
[1, 2, 3, 4, 5]
       ↓
filter(even)
       ↓
[2, 4]
       ↓
map(*10)
       ↓
[20, 40]
       ↓
reduce(sum)
       ↓
60
```

These three operations form a fundamental pattern in functional programming:

```text
Select → Transform → Aggregate
```

---

# 2. Why Map, Filter and Reduce Matter

These operations are not specific to Java.

The same conceptual operations appear in many functional programming languages and data-processing systems.

They provide a way to describe data transformations without explicitly managing iteration.

Traditional approach:

```java
int sum = 0;

for (int number : numbers) {
    if (number % 2 == 0) {
        sum += number * 10;
    }
}
```

Functional approach:

```java
int sum = numbers.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 10)
        .reduce(0, Integer::sum);
```

The Stream version describes:

```text
Keep even numbers
      ↓
Transform them
      ↓
Combine them
```

---

# 3. The Three Core Concepts

| Operation  | Main Purpose | Input             | Output                  |
| ---------- | ------------ | ----------------- | ----------------------- |
| `filter()` | Select       | One element       | Same element or nothing |
| `map()`    | Transform    | One element       | One transformed element |
| `reduce()` | Aggregate    | Multiple elements | One result              |

A useful mental model:

```text
filter()
    ↓
Should this element continue?

map()
    ↓
What should this element become?

reduce()
    ↓
How should all elements be combined?
```

---

# 4. `filter()`

## 4.1 Definition

`filter()` selects elements that satisfy a given condition.

It takes a `Predicate<T>`:

```java
Predicate<T>
```

and returns another Stream containing only elements for which the predicate returns `true`.

---

## 4.2 Syntax

```java
stream.filter(predicate)
```

Example:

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

---

## 4.3 How `filter()` Works

Input:

```text
[1, 2, 3, 4, 5]
```

Predicate:

```java
n -> n % 2 == 0
```

Processing:

```text
1 → false → discard
2 → true  → keep
3 → false → discard
4 → true  → keep
5 → false → discard
```

Result:

```text
[2, 4]
```

---

## 4.4 `filter()` Does Not Transform

Consider:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n > 2)
        .toList();
```

The elements remain integers with the same values.

```text
[1, 2, 3, 4, 5]
       ↓
filter(n > 2)
       ↓
[3, 4, 5]
```

`filter()` only decides whether an element continues through the pipeline.

---

## 4.5 `filter()` Can Reduce the Number of Elements

If the input contains `N` elements, the output can contain:

```text
0 to N elements
```

For example:

```text
Input  → 5 elements
Output → 3 elements
```

This differs from `map()`.

---

## 4.6 Filtering Objects

Suppose:

```java
class User {
    String getName();
    boolean isActive();
}
```

We can write:

```java
List<User> activeUsers = users.stream()
        .filter(User::isActive)
        .toList();
```

The type remains:

```text
User → User
```

Only some elements are removed.

---

# 5. `map()`

## 5.1 Definition

`map()` transforms each element into another value.

It takes a `Function<T, R>`:

```java
Function<T, R>
```

and returns a Stream of the transformed values.

---

## 5.2 Syntax

```java
stream.map(function)
```

Example:

```java
List<String> names = List.of(
        "Alice",
        "Bob",
        "Charlie"
);

List<Integer> lengths = names.stream()
        .map(String::length)
        .toList();
```

Result:

```text
[5, 3, 7]
```

---

## 5.3 How `map()` Works

Input:

```text
[Alice, Bob, Charlie]
```

Function:

```java
String::length
```

Processing:

```text
Alice   → 5
Bob     → 3
Charlie → 7
```

Result:

```text
[5, 3, 7]
```

---

## 5.4 `map()` Usually Preserves Element Count

If the input has `N` elements:

```text
N input elements
      ↓
    map()
      ↓
N output elements
```

For example:

```text
[1, 2, 3, 4]
       ↓
map(n -> n * 2)
       ↓
[2, 4, 6, 8]
```

The number of elements remains four.

The values change.

---

# 6. `filter()` vs `map()`

This distinction is extremely important for interviews.

### `filter()`

```java
numbers.stream()
        .filter(n -> n > 10);
```

Means:

> Keep elements that satisfy the condition.

### `map()`

```java
numbers.stream()
        .map(n -> n * 10);
```

Means:

> Transform every element.

Comparison:

```text
filter()
Input  → N
Output → 0..N

map()
Input  → N
Output → N
```

---

# 7. `map()` Can Change the Type

This is one of the most important characteristics of `map()`.

Example:

```java
List<String> names = List.of("Alice", "Bob");

List<Integer> lengths = names.stream()
        .map(String::length)
        .toList();
```

Type transformation:

```text
Stream<String>
      ↓
map()
      ↓
Stream<Integer>
```

Another example:

```java
List<User> users = ...;

List<String> names = users.stream()
        .map(User::getName)
        .toList();
```

Transformation:

```text
User → String
```

---

# 8. `map()` with Objects

Suppose:

```java
class User {
    private String name;
    private int age;

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
```

We can transform:

```java
List<String> names = users.stream()
        .map(User::getName)
        .toList();
```

Pipeline:

```text
User
 ↓
map()
 ↓
String
```

This is commonly used to extract fields from domain objects.

---

# 9. `mapToInt()`, `mapToLong()` and `mapToDouble()`

For numeric transformations, Java provides primitive Stream variants.

Example:

```java
int totalAge = users.stream()
        .mapToInt(User::getAge)
        .sum();
```

Available operations:

```text
mapToInt()
mapToLong()
mapToDouble()
```

These produce:

```text
IntStream
LongStream
DoubleStream
```

rather than:

```text
Stream<Integer>
Stream<Long>
Stream<Double>
```

Primitive Streams can help avoid unnecessary boxing and unboxing.

---

# 10. `reduce()`

## 10.1 Definition

`reduce()` combines Stream elements into a single result.

For example, summing numbers:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Input:

```text
[1, 2, 3, 4, 5]
```

Reduction:

```text
0 + 1 = 1
1 + 2 = 3
3 + 3 = 6
6 + 4 = 10
10 + 5 = 15
```

Result:

```text
15
```

---

# 11. Why Is It Called Reduction?

Reduction means taking multiple values and reducing them into fewer values, ultimately producing one result.

Example:

```text
[1, 2, 3, 4, 5]
        ↓
      reduce
        ↓
       15
```

Other examples:

```text
Numbers → Sum
Numbers → Product
Strings → Concatenated String
Objects → Aggregate Object
```

---

# 12. `reduce()` Overload 1 — Identity + Accumulator

One common form is:

```java
T reduce(T identity, BinaryOperator<T> accumulator)
```

Example:

```java
int sum = numbers.stream()
        .reduce(0, (a, b) -> a + b);
```

The identity is:

```java
0
```

The accumulator is:

```java
(a, b) -> a + b
```

---

# 13. Understanding Identity

For addition:

```java
0
```

is the identity because:

```text
0 + x = x
```

For multiplication:

```java
1
```

is the identity because:

```text
1 × x = x
```

Example:

```java
int product = numbers.stream()
        .reduce(1, (a, b) -> a * b);
```

For string concatenation:

```java
String result = names.stream()
        .reduce("", (a, b) -> a + b);
```

Identity selection is important, particularly for parallel reduction.

---

# 14. Understanding the Accumulator

The accumulator describes how two values are combined.

For sum:

```java
(a, b) -> a + b
```

For multiplication:

```java
(a, b) -> a * b
```

For maximum:

```java
Integer::max
```

Example:

```java
int maximum = numbers.stream()
        .reduce(Integer.MIN_VALUE, Integer::max);
```

---

# 15. `reduce()` Overload 2 — Without Identity

Another form is:

```java
Optional<T> reduce(BinaryOperator<T> accumulator)
```

Example:

```java
Optional<Integer> sum = numbers.stream()
        .reduce(Integer::sum);
```

Why does it return `Optional<Integer>`?

Because the Stream might be empty.

```java
List<Integer> numbers = List.of();

Optional<Integer> result = numbers.stream()
        .reduce(Integer::sum);
```

There may be no value to return.

Therefore:

```text
Non-empty Stream → Optional containing result
Empty Stream     → Optional.empty()
```

---

# 16. `reduce()` Overload 3 — Identity + Accumulator + Combiner

There is also a three-argument form:

```java
<U> U reduce(
        U identity,
        BiFunction<U, ? super T, U> accumulator,
        BinaryOperator<U> combiner
)
```

Example:

```java
int sum = numbers.parallelStream()
        .reduce(
                0,
                Integer::sum,
                Integer::sum
        );
```

The three components are:

```text
Identity
    ↓
Initial value

Accumulator
    ↓
Combines an element into the current result

Combiner
    ↓
Combines partial results
```

The combiner is particularly important for parallel execution.

---

# 17. Sequential Reduction

For:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Conceptually:

```text
Initial result = 0

0 + 1 → 1
1 + 2 → 3
3 + 3 → 6
6 + 4 → 10
10 + 5 → 15
```

Final result:

```text
15
```

---

# 18. Parallel Reduction

Suppose:

```text
[1, 2, 3, 4, 5, 6]
```

A parallel implementation may conceptually split the data:

```text
          [1,2,3,4,5,6]
             /     \
        [1,2,3]   [4,5,6]
            ↓         ↓
            6         15
             \       /
              combine
                 ↓
                21
```

This is why the reduction operation must be suitable for combination.

---

# 19. Requirements for Safe Reduction

For reliable reduction, the reduction function should have properties that allow results to be combined consistently.

Important concepts include:

### Identity

The identity should not change the result:

```text
combine(identity, x) = x
```

### Associativity

The operation should satisfy:

```text
(a op b) op c
=
a op (b op c)
```

Addition:

```text
(1 + 2) + 3
=
1 + (2 + 3)
```

Both equal:

```text
6
```

This property is especially important for parallel reduction.

---

# 20. Why Associativity Matters

Consider:

```java
numbers.parallelStream()
        .reduce(0, Integer::sum);
```

The implementation may group operations differently:

```text
(1 + 2) + (3 + 4)
```

or:

```text
1 + (2 + (3 + 4))
```

For addition, the result remains correct because addition is associative.

But consider floating-point arithmetic:

```java
double result = values.parallelStream()
        .reduce(0.0, Double::sum);
```

Floating-point addition is not perfectly associative because of rounding behavior.

Therefore, parallel reduction can produce subtle numerical differences.

---

# 21. `map()` + `filter()` + `reduce()`

These operations become particularly powerful when combined.

Example:

```java
int sum = numbers.stream()
        .filter(n -> n % 2 == 0)
        .map(n -> n * 10)
        .reduce(0, Integer::sum);
```

Input:

```text
[1, 2, 3, 4, 5]
```

Step 1 — `filter()`:

```text
[2, 4]
```

Step 2 — `map()`:

```text
[20, 40]
```

Step 3 — `reduce()`:

```text
20 + 40 = 60
```

Final result:

```text
60
```

---

# 22. Important Concept: `map()` Is Not `reduce()`

Consider:

```java
numbers.stream()
        .map(n -> n * 2)
```

The result is still a Stream:

```text
[2, 4, 6, 8]
```

Whereas:

```java
numbers.stream()
        .reduce(0, Integer::sum);
```

produces one value:

```text
10
```

Conceptually:

```text
map()
    N → N

reduce()
    N → 1
```

---

# 23. Important Concept: `filter()` Is Not `reduce()`

`filter()`:

```text
N → 0..N
```

`reduce()`:

```text
N → 1
```

Example:

```text
filter:
[1,2,3,4,5] → [2,4]

reduce:
[1,2,3,4,5] → 15
```

---

# 24. Important Concept: `map()` + `reduce()` Can Replace Some Aggregations

Example:

```java
int totalAge = users.stream()
        .mapToInt(User::getAge)
        .sum();
```

Conceptually this is:

```text
User
 ↓
extract age
 ↓
aggregate
```

You could express a similar computation using reduction:

```java
int totalAge = users.stream()
        .map(User::getAge)
        .reduce(0, Integer::sum);
```

The primitive Stream version is generally more natural for numeric aggregation.

---

# 25. `reduce()` vs `collect()`

This is an important SDE-2 interview topic.

### `reduce()`

Best suited for producing a single immutable result through an associative reduction.

Example:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

### `collect()`

Best suited for mutable reduction and accumulation into structures such as:

```text
List
Set
Map
Grouped data
```

Example:

```java
List<String> names = users.stream()
        .map(User::getName)
        .collect(Collectors.toList());
```

Mental model:

```text
reduce()
    ↓
Combine values into one result

collect()
    ↓
Accumulate values into a mutable result container
```

Detailed `collect()` behavior is covered in:

```text
24-Collect-and-Collectors.md
```

---

# 26. Real-World Example: Order Amount

Suppose:

```java
class Order {
    boolean isCompleted();
    BigDecimal getAmount();
}
```

Requirement:

> Calculate the total amount of completed orders.

Implementation:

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
filter completed
   ↓
extract amount
   ↓
sum
   ↓
total
```

This is a very common backend programming pattern.

---

# 27. Real-World Example: Find Maximum Salary

```java
Optional<BigDecimal> maximumSalary = employees.stream()
        .map(Employee::getSalary)
        .reduce(BigDecimal::max);
```

Pipeline:

```text
Employees
    ↓
map salary
    ↓
reduce maximum
    ↓
Optional<BigDecimal>
```

Alternatively, Stream API provides:

```java
Optional<BigDecimal> maximumSalary = employees.stream()
        .map(Employee::getSalary)
        .max(BigDecimal::compareTo);
```

For this particular case, `max()` is more expressive.

---

# 28. Real-World Example: String Concatenation

```java
String result = names.stream()
        .reduce("", (a, b) -> a + b);
```

For example:

```text
["Java", " ", "Stream"]
```

produces:

```text
"Java Stream"
```

However, repeatedly concatenating immutable Strings can be inefficient for large datasets.

For larger concatenation tasks, prefer:

```java
String result = names.stream()
        .collect(Collectors.joining());
```

This is a good example of choosing the right abstraction instead of blindly using `reduce()`.

---

# 29. `filter()` + `map()` Ordering

Consider:

```java
numbers.stream()
        .filter(n -> n > 100)
        .map(this::expensiveCalculation)
        .toList();
```

versus:

```java
numbers.stream()
        .map(this::expensiveCalculation)
        .filter(n -> n > 100)
        .toList();
```

If the filter can remove many elements before the expensive calculation, the first pipeline can perform less work.

General principle:

```text
Cheap selective operation
        ↓
Expensive transformation
```

when the operations can legally be reordered without changing semantics.

---

# 30. Lazy Evaluation with Map and Filter

Consider:

```java
numbers.stream()
        .filter(n -> {
            System.out.println("filter: " + n);
            return n % 2 == 0;
        })
        .map(n -> {
            System.out.println("map: " + n);
            return n * 10;
        })
        .limit(2)
        .toList();
```

The Stream does not necessarily process all elements through every operation.

Elements can flow through the pipeline:

```text
1
 ↓
filter → rejected

2
 ↓
filter → accepted
 ↓
map → 20

3
 ↓
filter → rejected

4
 ↓
filter → accepted
 ↓
map → 40
 ↓
limit(2)
 ↓
STOP
```

This is a key example of:

```text
Lazy evaluation
+
Pipeline processing
+
Short-circuiting
```

---

# 31. Common Mistakes

## Mistake 1: Using `map()` for filtering

Incorrect:

```java
numbers.stream()
        .map(n -> n > 10 ? n : null);
```

Prefer:

```java
numbers.stream()
        .filter(n -> n > 10);
```

---

## Mistake 2: Using `filter()` for transformation

Incorrect mental model:

```java
filter(n -> n * 2)
```

A predicate must produce a boolean.

Correct:

```java
map(n -> n * 2)
```

---

## Mistake 3: Using `reduce()` when `sum()` is clearer

Instead of:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

for an `IntStream`, prefer:

```java
int sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

The latter communicates intent more clearly.

---

## Mistake 4: Using `reduce()` to build mutable collections

Avoid:

```java
List<String> result = names.stream()
        .reduce(
                new ArrayList<>(),
                (list, name) -> {
                    list.add(name);
                    return list;
                },
                (left, right) -> {
                    left.addAll(right);
                    return left;
                }
        );
```

Prefer:

```java
List<String> result = names.stream()
        .collect(Collectors.toList());
```

`collect()` is designed for this type of mutable reduction.

---

## Mistake 5: Ignoring identity requirements

For:

```java
reduce(identity, accumulator)
```

the identity should behave correctly with the accumulator.

For sum:

```java
0
```

For multiplication:

```java
1
```

Using the wrong identity produces incorrect results.

---

## Mistake 6: Assuming all reduction operations are safe in parallel

A reduction operation should be suitable for parallel combination.

Operations that depend on ordering or non-associative behavior can produce incorrect or unexpected results.

---

# 32. Performance Considerations

## `filter()`

Filtering can improve performance when it removes elements early.

```text
Large input
   ↓
filter early
   ↓
Smaller dataset
   ↓
Expensive processing
```

---

## `map()`

The cost depends on the transformation function.

A cheap mapping:

```java
.map(User::getName)
```

is very different from:

```java
.map(this::expensiveComputation)
```

---

## `reduce()`

Reduction can be efficient when the operation is:

* Associative
* Stateless
* Suitable for combination
* Independent of shared mutable state

Parallel reduction may benefit CPU-intensive workloads, but overhead must be considered.

---

# 33. Map, Filter and Reduce in Functional Programming

These operations represent common functional programming patterns.

```text
filter
  ↓
Selection

map
  ↓
Transformation

reduce
  ↓
Aggregation
```

This pattern can be generalized to:

```text
Input
 ↓
Select relevant data
 ↓
Transform data
 ↓
Aggregate result
```

This is one of the most useful mental models for functional data processing.

---

# 34. Interview Comparison

| Operation  | Question It Answers                | Cardinality |
| ---------- | ---------------------------------- | ----------- |
| `filter()` | Should this element remain?        | `N → 0..N`  |
| `map()`    | What should this element become?   | `N → N`     |
| `reduce()` | How should all values be combined? | `N → 1`     |

Example:

```text
[1,2,3,4,5]
    ↓
filter(even)
    ↓
[2,4]
    ↓
map(*10)
    ↓
[20,40]
    ↓
reduce(sum)
    ↓
60
```

---

# 35. Interview Questions

## SDE-1

1. What does `filter()` do?
2. What does `map()` do?
3. What does `reduce()` do?
4. What is the difference between `filter()` and `map()`?
5. Can `map()` change the type of elements?
6. Can `filter()` change the type of elements?
7. How many elements can `filter()` return?
8. How many elements does `map()` normally return?
9. Why does `reduce()` return a single result?
10. What is the identity value in `reduce()`?
11. How do you calculate a sum using `reduce()`?
12. How do you calculate a product using `reduce()`?
13. Why can `reduce()` return `Optional`?
14. What is `mapToInt()`?
15. What is the difference between `reduce()` and `collect()`?

---

## SDE-2

1. Explain `filter()`, `map()`, and `reduce()` with a real-world example.
2. Why is `map()` generally cardinality-preserving?
3. Why can `filter()` reduce the number of elements?
4. What is the purpose of the identity value in `reduce()`?
5. Why is associativity important for reduction?
6. Why is associativity especially important for parallel Streams?
7. What is the purpose of the combiner in the three-argument `reduce()`?
8. When should `reduce()` be preferred over `collect()`?
9. Why should mutable collections generally not be built using `reduce()`?
10. Why can filtering before an expensive mapping operation improve performance?
11. What happens when `filter()`, `map()`, and `limit()` are combined?
12. How does lazy evaluation affect map/filter/reduce pipelines?
13. Why can primitive Streams improve numeric processing?
14. What is the difference between `map()` and `flatMap()`?
15. When is `max()` preferable to `reduce()`?

---

## SDE-3

1. Explain the algebraic properties required for safe parallel reduction.
2. Why must a reduction operation generally be associative?
3. What role does the identity value play during parallel reduction?
4. How does the combiner participate in parallel reduction?
5. What happens if the accumulator is not associative?
6. What problems can occur when a reduction operation depends on encounter order?
7. How would you evaluate whether a reduction should be parallelized?
8. Why can floating-point reduction produce different results under parallel execution?
9. Why is mutable accumulation generally better expressed with `collect()`?
10. How does operation ordering affect the performance of a map/filter pipeline?
11. How can short-circuiting reduce the amount of work in a map/filter pipeline?
12. When would you replace a Stream pipeline with an explicit loop?
13. How would you design a custom reduction for a distributed processing system?
14. How do `mapToInt().sum()` and `map().reduce()` differ from a performance perspective?
15. What makes a transformation suitable for parallel execution?
16. How would shared mutable state affect a parallel map/filter/reduce pipeline?

---

# 36. Quick Revision

```text
MAP / FILTER / REDUCE
│
├── filter()
│   ├── Selects elements
│   ├── Uses Predicate<T>
│   ├── Returns Stream<T>
│   └── N → 0..N
│
├── map()
│   ├── Transforms elements
│   ├── Uses Function<T,R>
│   ├── Can change element type
│   ├── Returns Stream<R>
│   └── N → N
│
└── reduce()
    ├── Aggregates elements
    ├── Produces one result
    ├── Uses accumulator
    ├── May use identity
    ├── May use combiner
    └── N → 1
```

Pipeline:

```text
Input
  ↓
filter()
  ↓
map()
  ↓
reduce()
  ↓
Result
```

Mental model:

```text
filter() → SELECT
map()    → TRANSFORM
reduce() → COMBINE
```

---

# 37. Key Takeaways

1. **`filter()` selects elements based on a predicate.**
2. **`map()` transforms each element into another value.**
3. **`reduce()` combines multiple elements into a single result.**
4. **`filter()` can reduce the number of elements.**
5. **`map()` normally preserves the number of elements.**
6. **`map()` can change the element type.**
7. **`reduce()` can return `Optional` when no identity value is supplied.**
8. **Identity values are important for correct reduction.**
9. **Associativity is critical for safe parallel reduction.**
10. **The combiner is used to combine partial results in the three-argument reduction form.**
11. **Use `collect()` rather than `reduce()` for most mutable collection accumulation.**
12. **Filtering early can reduce the amount of expensive downstream work.**
13. **Primitive Streams such as `IntStream` can avoid unnecessary boxing.**
14. **`map()`, `filter()`, and `reduce()` together form a fundamental functional data-processing pattern.**
15. **Understanding these three operations is essential for mastering the Java Stream API.**

---

# 38. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [18 - Stream Operations](18-Stream-Operations.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [21 - FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [24 - Collect and Collectors](24-Collect-and-Collectors.md)
* [27 - Primitive Streams](27-Primitive-Streams.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

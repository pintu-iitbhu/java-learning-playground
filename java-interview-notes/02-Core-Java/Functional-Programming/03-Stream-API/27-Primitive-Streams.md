# Primitive Streams

Java Stream API provides specialized streams for primitive data types to avoid unnecessary boxing and unboxing.

The three primitive stream types are:

```text
IntStream
LongStream
DoubleStream
```

They are part of:

```java
java.util.stream
```

Primitive streams are especially useful when processing large amounts of numeric data because they can reduce object allocation and boxing overhead.

---

# 1. Overview

Regular streams operate on objects:

```java
Stream<Integer>
Stream<Long>
Stream<Double>
```

Primitive streams operate directly on primitive values:

```java
IntStream
LongStream
DoubleStream
```

Conceptually:

```text
Object Stream

Integer
   ↓
Stream<Integer>
   ↓
boxing / unboxing
```

versus:

```text
Primitive Stream

int
 ↓
IntStream
 ↓
primitive processing
```

---

# 2. Why Do Primitive Streams Exist?

Consider:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);
```

A normal stream is:

```java
Stream<Integer> stream = numbers.stream();
```

Each value is an `Integer` object.

For numeric processing, Java may need to convert between:

```text
int ↔ Integer
```

This is called:

```text
Boxing
Unboxing
```

Primitive streams allow numeric operations to work directly with primitive values.

---

# 3. The Three Primitive Stream Types

Java provides:

```java
IntStream
LongStream
DoubleStream
```

There is no:

```text
BooleanStream
CharStream
ByteStream
ShortStream
FloatStream
```

The API focuses on the primitive types most useful for numerical stream processing.

---

# 4. `IntStream`

`IntStream` processes primitive `int` values.

Example:

```java
IntStream numbers = IntStream.of(1, 2, 3, 4, 5);
```

You can perform:

```java
int sum = numbers.sum();
```

Other operations include:

```java
average()
min()
max()
count()
summaryStatistics()
```

---

# 5. `LongStream`

`LongStream` processes primitive `long` values.

Example:

```java
LongStream numbers = LongStream.of(
        100L,
        200L,
        300L
);
```

Example:

```java
long sum = LongStream.of(100L, 200L, 300L)
        .sum();
```

Useful for:

* IDs
* Timestamps
* Large counters
* Financial amounts represented as minor units
* Large numeric values

---

# 6. `DoubleStream`

`DoubleStream` processes primitive `double` values.

Example:

```java
DoubleStream prices = DoubleStream.of(
        10.5,
        20.75,
        30.25
);
```

Example:

```java
double average = prices.average()
        .orElse(0.0);
```

Useful for:

* Measurements
* Statistical calculations
* Decimal numerical calculations where `double` is appropriate

For financial calculations requiring exact decimal semantics, prefer appropriate decimal representations such as `BigDecimal` rather than assuming `double` is suitable.

---

# 7. Creating Primitive Streams

Primitive streams can be created in several ways.

---

## 7.1 `IntStream.of()`

```java
IntStream stream = IntStream.of(1, 2, 3, 4, 5);
```

---

## 7.2 `IntStream.range()`

```java
IntStream stream = IntStream.range(1, 6);
```

Produces:

```text
1 2 3 4 5
```

The upper bound is exclusive.

Conceptually:

```text
range(startInclusive, endExclusive)
```

---

## 7.3 `IntStream.rangeClosed()`

```java
IntStream stream = IntStream.rangeClosed(1, 5);
```

Produces:

```text
1 2 3 4 5
```

The upper bound is inclusive.

---

# 8. `range()` vs `rangeClosed()`

This is a common interview question.

### `range()`

```java
IntStream.range(1, 5)
```

Produces:

```text
1 2 3 4
```

### `rangeClosed()`

```java
IntStream.rangeClosed(1, 5)
```

Produces:

```text
1 2 3 4 5
```

Remember:

```text
range()
    → end exclusive

rangeClosed()
    → end inclusive
```

---

# 9. Creating Primitive Streams from Arrays

For an `int[]`:

```java
int[] numbers = {1, 2, 3, 4, 5};

IntStream stream = Arrays.stream(numbers);
```

Similarly:

```java
long[] values = {10L, 20L, 30L};

LongStream stream = Arrays.stream(values);
```

and:

```java
double[] prices = {10.5, 20.5, 30.5};

DoubleStream stream = Arrays.stream(prices);
```

---

# 10. Primitive Stream from `Collection`

A collection of wrapper objects produces an object stream:

```java
List<Integer> numbers = List.of(1, 2, 3, 4);

Stream<Integer> stream = numbers.stream();
```

To convert it to a primitive stream:

```java
IntStream intStream = numbers.stream()
        .mapToInt(Integer::intValue);
```

This conversion is very important.

---

# 11. `mapToInt()`

`mapToInt()` converts an object stream into an `IntStream`.

Example:

```java
List<Employee> employees = ...;

IntStream ages = employees.stream()
        .mapToInt(Employee::getAge);
```

Conceptually:

```text
Stream<Employee>
       ↓
mapToInt()
       ↓
IntStream
```

---

# 12. `mapToLong()`

Similarly:

```java
LongStream salaries = employees.stream()
        .mapToLong(Employee::getSalary);
```

Conceptually:

```text
Stream<Employee>
       ↓
mapToLong()
       ↓
LongStream
```

---

# 13. `mapToDouble()`

For `double` values:

```java
DoubleStream salaries = employees.stream()
        .mapToDouble(Employee::getSalary);
```

Conceptually:

```text
Stream<Employee>
       ↓
mapToDouble()
       ↓
DoubleStream
```

---

# 14. Why `mapToInt()` Is Important

Consider:

```java
int totalAge = employees.stream()
        .mapToInt(Employee::getAge)
        .sum();
```

This is a natural primitive-stream pipeline:

```text
Employee
   ↓
extract int
   ↓
IntStream
   ↓
sum
   ↓
int
```

Instead of:

```java
int totalAge = employees.stream()
        .map(Employee::getAge)
        .reduce(0, Integer::sum);
```

Both can produce the same logical result, but `mapToInt()` expresses numeric processing directly.

---

# 15. Primitive Stream Terminal Operations

Primitive streams provide specialized numeric operations.

Common operations:

```text
sum()
average()
min()
max()
count()
summaryStatistics()
```

Example:

```java
IntStream stream = IntStream.of(10, 20, 30, 40, 50);

int sum = stream.sum();
```

---

# 16. `sum()`

`sum()` calculates the sum of primitive values.

Example:

```java
int sum = IntStream.of(1, 2, 3, 4, 5)
        .sum();
```

Result:

```text
15
```

For `LongStream`:

```java
long sum = LongStream.of(10L, 20L, 30L)
        .sum();
```

For `DoubleStream`:

```java
double sum = DoubleStream.of(10.5, 20.5)
        .sum();
```

---

# 17. `average()`

`average()` returns an `OptionalDouble`.

Example:

```java
OptionalDouble average =
        IntStream.of(10, 20, 30)
                .average();
```

Result:

```text
OptionalDouble[20.0]
```

Why `OptionalDouble`?

Because the stream might be empty.

```java
OptionalDouble average =
        IntStream.empty()
                .average();
```

Result:

```text
OptionalDouble.empty
```

---

# 18. Handling `OptionalDouble`

You can use:

```java
double average = IntStream.of(10, 20, 30)
        .average()
        .orElse(0.0);
```

Or:

```java
double average = IntStream.of(10, 20, 30)
        .average()
        .orElseThrow();
```

---

# 19. `min()`

`min()` returns:

```java
OptionalInt
```

for `IntStream`.

Example:

```java
OptionalInt minimum =
        IntStream.of(5, 2, 8, 1)
                .min();
```

Result:

```text
OptionalInt[1]
```

---

# 20. `max()`

Similarly:

```java
OptionalInt maximum =
        IntStream.of(5, 2, 8, 1)
                .max();
```

Result:

```text
OptionalInt[8]
```

---

# 21. Primitive Optional Types

Primitive streams use specialized Optional types:

```text
IntStream
    ↓
OptionalInt

LongStream
    ↓
OptionalLong

DoubleStream
    ↓
OptionalDouble
```

These avoid representing primitive results as wrapper objects in many cases.

---

# 22. `count()`

`count()` returns the number of elements.

```java
long count = IntStream.of(1, 2, 3, 4)
        .count();
```

Result:

```text
4
```

Notice that the return type is:

```java
long
```

not:

```java
int
```

---

# 23. `summaryStatistics()`

One of the most useful primitive-stream operations is:

```java
summaryStatistics()
```

For `IntStream`:

```java
IntSummaryStatistics stats =
        IntStream.of(10, 20, 30, 40)
                .summaryStatistics();
```

You can then access:

```java
stats.getCount();
stats.getSum();
stats.getMin();
stats.getMax();
stats.getAverage();
```

---

# 24. Why `summaryStatistics()` Is Useful

Suppose you need:

```text
count
sum
min
max
average
```

Instead of calculating each separately:

```java
long count = stream.count();
long sum = stream.sum();
...
```

you can calculate the statistics together:

```java
IntSummaryStatistics stats =
        IntStream.of(10, 20, 30, 40)
                .summaryStatistics();
```

This is particularly useful when multiple aggregate statistics are required from the same data.

---

# 25. `map()` on Primitive Streams

Primitive streams also have `map()`.

For `IntStream`:

```java
IntStream result = IntStream.of(1, 2, 3)
        .map(n -> n * 2);
```

Result:

```text
2 4 6
```

The operation remains an `IntStream`.

---

# 26. `mapToObj()`

Primitive streams can be converted back to object streams using:

```text
mapToObj()
```

Example:

```java
Stream<String> result =
        IntStream.of(1, 2, 3)
                .mapToObj(String::valueOf);
```

Conceptually:

```text
IntStream
    ↓
mapToObj()
    ↓
Stream<String>
```

---

# 27. `boxed()`

Another important operation is:

```java
boxed()
```

It converts a primitive stream into a stream of wrapper objects.

Example:

```java
Stream<Integer> result =
        IntStream.of(1, 2, 3)
                .boxed();
```

Conceptually:

```text
IntStream
    ↓
boxed()
    ↓
Stream<Integer>
```

---

# 28. `boxed()` vs `mapToInt()`

These operations move in opposite directions.

```text
Stream<Integer>
      ↓
mapToInt()
      ↓
IntStream
```

and:

```text
IntStream
      ↓
boxed()
      ↓
Stream<Integer>
```

Remember:

```text
Object → Primitive
    mapToInt()
    mapToLong()
    mapToDouble()

Primitive → Object
    boxed()
    mapToObj()
```

---

# 29. `mapToObj()` vs `boxed()`

`boxed()` is specifically used to convert:

```text
int → Integer
long → Long
double → Double
```

Example:

```java
Stream<Integer> result =
        IntStream.range(1, 5)
                .boxed();
```

`mapToObj()` allows an arbitrary object transformation:

```java
Stream<String> result =
        IntStream.range(1, 5)
                .mapToObj(n -> "Number-" + n);
```

So:

```text
boxed()
    → primitive wrapper

mapToObj()
    → arbitrary object
```

---

# 30. `filter()` on Primitive Streams

Primitive streams support filtering.

```java
IntStream evenNumbers =
        IntStream.rangeClosed(1, 10)
                .filter(n -> n % 2 == 0);
```

Result:

```text
2 4 6 8 10
```

---

# 31. `distinct()`

Primitive streams support:

```java
distinct()
```

Example:

```java
IntStream result =
        IntStream.of(1, 2, 2, 3, 3, 3)
                .distinct();
```

Result:

```text
1 2 3
```

---

# 32. `sorted()`

Primitive streams support sorting:

```java
IntStream result =
        IntStream.of(5, 2, 8, 1)
                .sorted();
```

Result:

```text
1 2 5 8
```

---

# 33. `limit()` and `skip()`

Example:

```java
IntStream result =
        IntStream.rangeClosed(1, 10)
                .skip(3)
                .limit(4);
```

Result:

```text
4 5 6 7
```

The same stream concepts apply to primitive streams as to object streams.

---

# 34. Match Operations

Primitive streams also support:

```java
anyMatch()
allMatch()
noneMatch()
```

Example:

```java
boolean hasEven =
        IntStream.of(1, 3, 5, 6)
                .anyMatch(n -> n % 2 == 0);
```

Result:

```text
true
```

---

# 35. Find Operations

Primitive streams provide specialized find operations.

Example:

```java
OptionalInt first =
        IntStream.of(10, 20, 30)
                .findFirst();
```

And:

```java
OptionalInt any =
        IntStream.of(10, 20, 30)
                .findAny();
```

This avoids returning:

```text
Optional<Integer>
```

and instead uses:

```text
OptionalInt
```

---

# 36. `forEach()`

Primitive streams support terminal iteration:

```java
IntStream.rangeClosed(1, 5)
        .forEach(System.out::println);
```

Output:

```text
1
2
3
4
5
```

As with object streams, avoid using `forEach()` as a way to mutate external shared state.

---

# 37. `forEachOrdered()`

For ordered streams:

```java
IntStream.rangeClosed(1, 5)
        .parallel()
        .forEachOrdered(System.out::println);
```

`forEachOrdered()` respects encounter order.

This can impose additional coordination in parallel execution.

---

# 38. Primitive Streams and Boxing

Consider:

```java
List<Integer> numbers = ...;
```

This contains:

```text
Integer objects
```

If you perform:

```java
numbers.stream()
        .map(n -> n * 2)
        .collect(Collectors.toList());
```

the pipeline remains:

```text
Stream<Integer>
```

For numerical aggregation, you can instead use:

```java
int sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

This transitions into:

```text
Stream<Integer>
      ↓
mapToInt()
      ↓
IntStream
      ↓
sum()
```

---

# 39. Boxing and Unboxing

### Boxing

Converting:

```text
int → Integer
```

### Unboxing

Converting:

```text
Integer → int
```

Example:

```java
Integer value = 10;

int number = value;
```

The second assignment involves unboxing.

Primitive streams can reduce unnecessary boxing/unboxing during numeric stream processing.

---

# 40. Performance Benefits

Consider a large collection:

```java
List<Integer> numbers;
```

Object stream:

```java
long sum = numbers.stream()
        .reduce(0, Integer::sum);
```

Primitive stream:

```java
long sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

The primitive approach can avoid some intermediate wrapper-object processing and uses specialized numeric operations.

However:

> Primitive streams are not automatically faster for every workload.

The performance difference depends on:

* Dataset size
* Number of operations
* Boxing frequency
* Memory pressure
* JIT optimizations
* Pipeline complexity

Always optimize based on measured behavior rather than assumptions.

---

# 41. Primitive Streams and Memory

Wrapper objects consume more memory than their primitive equivalents.

Conceptually:

```text
int
 ↓
primitive value

Integer
 ↓
object
 ├── object metadata
 └── stored value
```

A large number of wrapper objects can create additional memory pressure.

Primitive streams allow intermediate numeric processing without requiring every value to be represented as a wrapper object.

---

# 42. Primitive Streams and `mapToInt()`

A common production pattern is:

```java
int total =
        orders.stream()
                .mapToInt(Order::getQuantity)
                .sum();
```

Instead of:

```java
int total =
        orders.stream()
                .map(Order::getQuantity)
                .reduce(0, Integer::sum);
```

The first version clearly communicates:

> Extract primitive integer quantities and calculate their sum.

---

# 43. Primitive Streams and `BigDecimal`

Do not assume that `DoubleStream` is appropriate for financial calculations.

For example:

```java
DoubleStream
```

uses `double`, which has floating-point representation limitations.

For exact decimal financial calculations, prefer:

```java
BigDecimal
```

Example:

```java
BigDecimal total =
        transactions.stream()
                .map(Transaction::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
```

The choice depends on the domain requirements.

---

# 44. `IntStream` vs `Stream<Integer>`

| Feature               | `IntStream`                               | `Stream<Integer>`               |
| --------------------- | ----------------------------------------- | ------------------------------- |
| Element type          | `int`                                     | `Integer`                       |
| Boxing                | Avoided during primitive processing       | Values are objects              |
| Numeric operations    | Specialized                               | General object operations       |
| `sum()`               | Yes                                       | No direct `sum()`               |
| `average()`           | Yes                                       | No direct `average()`           |
| `summaryStatistics()` | Yes                                       | No direct primitive statistics  |
| Memory efficiency     | Generally better for primitive processing | Higher object overhead possible |
| Use case              | Numeric processing                        | General object processing       |

---

# 45. Converting Between Stream Types

### Object → Int

```java
IntStream intStream =
        users.stream()
                .mapToInt(User::getAge);
```

### Object → Long

```java
LongStream longStream =
        employees.stream()
                .mapToLong(Employee::getSalary);
```

### Object → Double

```java
DoubleStream doubleStream =
        products.stream()
                .mapToDouble(Product::getPrice);
```

### Int → Object

```java
Stream<Integer> stream =
        intStream.boxed();
```

### Int → arbitrary Object

```java
Stream<String> strings =
        IntStream.range(1, 5)
                .mapToObj(String::valueOf);
```

---

# 46. `flatMap()` on Primitive Streams

Primitive streams have specialized flat-map operations.

For `IntStream`:

```java
IntStream result =
        IntStream.of(1, 2, 3)
                .flatMap(n -> IntStream.range(0, n));
```

Conceptually:

```text
1 → [0]
2 → [0, 1]
3 → [0, 1, 2]
```

Flattened:

```text
0 0 1 0 1 2
```

There are corresponding methods for:

```text
LongStream
DoubleStream
```

---

# 47. Primitive Stream Reduction

Primitive streams support reduction operations.

Example:

```java
OptionalInt result =
        IntStream.of(1, 2, 3, 4)
                .reduce(Integer::sum);
```

Or with identity:

```java
int result =
        IntStream.of(1, 2, 3, 4)
                .reduce(0, Integer::sum);
```

For common numeric operations, however, specialized methods are often clearer:

```java
sum()
min()
max()
```

---

# 48. Primitive Stream `collect()`

Primitive streams also support mutable reduction.

Example:

```java
List<Integer> result =
        IntStream.rangeClosed(1, 5)
                .boxed()
                .collect(Collectors.toList());
```

Notice that we first convert:

```text
IntStream
    ↓
boxed()
    ↓
Stream<Integer>
    ↓
collect()
```

Primitive streams have specialized collection methods for some operations, but if you need an ordinary object collection, converting back to an object stream is often necessary.

---

# 49. `summaryStatistics()` vs Multiple Operations

Suppose you need:

```text
count
sum
min
max
average
```

Using:

```java
IntSummaryStatistics stats =
        numbers.stream()
                .mapToInt(Integer::intValue)
                .summaryStatistics();
```

is convenient.

The result:

```java
stats.getCount();
stats.getSum();
stats.getMin();
stats.getMax();
stats.getAverage();
```

This avoids expressing each statistic as a separate stream pipeline.

---

# 50. Primitive Streams and Parallel Processing

Primitive streams support parallel processing:

```java
long sum =
        IntStream.rangeClosed(1, 1_000_000)
                .parallel()
                .asLongStream()
                .sum();
```

However, parallel execution is not automatically faster.

Consider:

```text
Small workload
    ↓
Parallel overhead > computation
    ↓
Sequential may be faster
```

For CPU-intensive, sufficiently large, independent numerical workloads, parallel processing can sometimes be beneficial.

Benchmark before relying on it.

---

# 51. `asLongStream()`

`IntStream` provides:

```java
asLongStream()
```

Example:

```java
LongStream stream =
        IntStream.rangeClosed(1, 100)
                .asLongStream();
```

Conceptually:

```text
IntStream
    ↓
asLongStream()
    ↓
LongStream
```

This is useful when integer values need to be promoted to `long` for further processing.

---

# 52. `asDoubleStream()`

Primitive streams can also be converted to `DoubleStream`.

For example:

```java
DoubleStream stream =
        IntStream.rangeClosed(1, 5)
                .asDoubleStream();
```

And:

```java
DoubleStream stream =
        LongStream.of(10L, 20L, 30L)
                .asDoubleStream();
```

---

# 53. Numeric Conversion Overview

```text
IntStream
   ├── asLongStream()   → LongStream
   ├── asDoubleStream() → DoubleStream
   ├── boxed()          → Stream<Integer>
   └── mapToObj()       → Stream<R>
```

```text
LongStream
   ├── asDoubleStream() → DoubleStream
   ├── boxed()          → Stream<Long>
   └── mapToObj()       → Stream<R>
```

```text
DoubleStream
   ├── boxed()          → Stream<Double>
   └── mapToObj()       → Stream<R>
```

---

# 54. Common Mistakes

## Mistake 1: Using `Stream<Integer>` for heavy numeric processing unnecessarily

Instead of:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

consider:

```java
int sum = numbers.stream()
        .mapToInt(Integer::intValue)
        .sum();
```

when numeric primitive processing is the natural requirement.

---

## Mistake 2: Forgetting that `average()` returns Optional

```java
double average = stream.average();
```

This does not compile.

Use:

```java
double average =
        stream.average()
                .orElse(0.0);
```

---

## Mistake 3: Confusing `range()` and `rangeClosed()`

```java
IntStream.range(1, 5)
```

produces:

```text
1 2 3 4
```

while:

```java
IntStream.rangeClosed(1, 5)
```

produces:

```text
1 2 3 4 5
```

---

## Mistake 4: Assuming primitive streams exist for every primitive type

Java provides:

```text
IntStream
LongStream
DoubleStream
```

There is no `BooleanStream`.

---

## Mistake 5: Assuming primitive streams always improve performance

They can reduce boxing overhead, but actual performance depends on the complete workload.

---

## Mistake 6: Using `DoubleStream` for exact financial calculations

`double` is not an exact decimal representation.

Use an appropriate representation such as `BigDecimal` when exact decimal semantics are required.

---

# 55. Performance Considerations

Primitive streams can provide performance benefits through:

### Reduced Boxing

```text
int
 ↓
IntStream
```

instead of:

```text
Integer
 ↓
Stream<Integer>
```

### Specialized Operations

Primitive streams provide:

```text
sum()
average()
min()
max()
summaryStatistics()
```

### Reduced Object Allocation

Numeric values do not need to be represented as wrapper objects throughout primitive-stream operations.

However, performance depends on:

```text
Dataset size
+
Pipeline complexity
+
Boxing frequency
+
Memory pressure
+
JIT optimizations
+
Parallelism
```

---

# 56. When Should You Use Primitive Streams?

Primitive streams are a good choice when:

* Processing large numeric datasets
* Performing numeric aggregation
* Calculating sums/averages/statistics
* Working with primitive arrays
* Avoiding unnecessary boxing is valuable
* The pipeline is naturally numeric

Example:

```java
long total =
        transactions.stream()
                .mapToLong(Transaction::getAmount)
                .sum();
```

---

# 57. When Should You Use Object Streams?

Use normal object streams when:

* Working primarily with domain objects
* The pipeline is not primarily numerical
* You need arbitrary object transformations
* Boxing overhead is irrelevant
* Object-level operations dominate

Example:

```java
List<String> names =
        users.stream()
                .filter(User::isActive)
                .map(User::getName)
                .toList();
```

There is no reason to force this into a primitive stream.

---

# 58. Real-World Example: Transaction Amounts

Suppose:

```java
record Transaction(long amount) {}
```

Calculate total transaction amount:

```java
long total =
        transactions.stream()
                .mapToLong(Transaction::amount)
                .sum();
```

Calculate average:

```java
double average =
        transactions.stream()
                .mapToLong(Transaction::amount)
                .average()
                .orElse(0.0);
```

Find maximum:

```java
OptionalLong maximum =
        transactions.stream()
                .mapToLong(Transaction::amount)
                .max();
```

This is a natural use of `LongStream`.

---

# 59. Real-World Example: User Ages

```java
IntSummaryStatistics ageStats =
        users.stream()
                .mapToInt(User::getAge)
                .summaryStatistics();
```

Now:

```java
ageStats.getCount();
ageStats.getMin();
ageStats.getMax();
ageStats.getAverage();
```

This is cleaner than maintaining multiple counters manually.

---

# 60. Real-World Example: ID Generation

For a numeric range:

```java
IntStream.rangeClosed(1, 100)
        .forEach(id -> createUser(id));
```

For large ranges:

```java
LongStream.rangeClosed(1L, 1_000_000L)
        .forEach(this::process);
```

Be careful with side effects, especially when using parallel execution.

---

# 61. Interview Questions

## SDE-1

### Q1. What are primitive streams?

Specialized streams for primitive numeric values:

```text
IntStream
LongStream
DoubleStream
```

### Q2. Why do primitive streams exist?

To provide specialized numeric operations and reduce unnecessary boxing/unboxing.

### Q3. What is the difference between `range()` and `rangeClosed()`?

```text
range()
    → end exclusive

rangeClosed()
    → end inclusive
```

### Q4. How do you convert `Stream<Integer>` to `IntStream`?

```java
stream.mapToInt(Integer::intValue);
```

### Q5. How do you convert `IntStream` to `Stream<Integer>`?

```java
intStream.boxed();
```

### Q6. What does `IntStream.sum()` return?

An `int`.

### Q7. What does `IntStream.average()` return?

An `OptionalDouble`.

---

# 62. SDE-2 Interview Questions

### Q1. Why can `mapToInt().sum()` be preferable to `map().reduce()`?

It expresses numeric processing directly and can avoid unnecessary boxing during the numeric portion of the pipeline.

### Q2. What is the difference between `boxed()` and `mapToObj()`?

`boxed()` converts primitive values to their wrapper types, while `mapToObj()` can transform primitive values into arbitrary object types.

### Q3. Why does `average()` return `OptionalDouble`?

Because an empty stream has no average.

### Q4. What is `summaryStatistics()`?

It produces a statistics object containing count, sum, minimum, maximum, and average.

### Q5. When would you use `mapToLong()`?

When extracting primitive `long` values from objects for numeric processing.

Example:

```java
transactions.stream()
        .mapToLong(Transaction::getAmount)
        .sum();
```

### Q6. What is the advantage of primitive streams over `Stream<Integer>`?

They provide specialized numeric operations and can reduce boxing and object allocation overhead.

---

# 63. SDE-3 Interview Questions

### Q1. Why can primitive streams improve performance?

They can avoid repeated boxing/unboxing and reduce the number of wrapper objects involved in numeric processing. They also provide specialized primitive operations.

### Q2. Are primitive streams always faster?

No. The benefit depends on the workload, pipeline, dataset size, JIT optimizations, allocation behavior, and surrounding operations.

### Q3. Why are there only `IntStream`, `LongStream`, and `DoubleStream`?

The Stream API provides specialized streams primarily for numeric primitive processing. Other primitive types can generally be handled through object streams or numeric conversion where appropriate.

### Q4. Why is `DoubleStream` potentially problematic for financial calculations?

`double` uses binary floating-point representation and cannot exactly represent every decimal fraction. Financial calculations requiring exact decimal semantics commonly use `BigDecimal` or integer minor units.

### Q5. How does boxing affect memory?

Wrapper objects introduce object allocation and object metadata overhead compared with primitive values. Large collections of boxed numeric values can therefore increase memory consumption and GC pressure.

### Q6. When would you avoid primitive streams?

When the workload is primarily object-oriented, the pipeline frequently transitions between object and primitive representations, or the complexity introduced by conversions outweighs the benefit.

### Q7. What should you consider before using parallel primitive streams?

Consider:

```text
Dataset size
CPU cost per element
Independence of operations
Splitting cost
Combining cost
Memory locality
Ordering requirements
Thread-pool behavior
```

---

# 64. Common Interview Traps

### Trap 1

```java
IntStream.range(1, 5)
```

Answer:

```text
1 2 3 4
```

Not:

```text
1 2 3 4 5
```

---

### Trap 2

```java
IntStream.empty().average()
```

Answer:

```text
OptionalDouble.empty
```

---

### Trap 3

Question:

> Does `Stream<Integer>` automatically become `IntStream` when calling `sum()`?

No.

You need:

```java
mapToInt(...)
```

first.

---

### Trap 4

Question:

> Is `boxed()` the same as `mapToObj()`?

Not exactly.

```text
boxed()
    → Integer / Long / Double

mapToObj()
    → arbitrary object
```

---

### Trap 5

Question:

> Should financial applications use `DoubleStream` for monetary calculations?

Not when exact decimal semantics are required. Use `BigDecimal` or an appropriate integer-based representation.

---

# 65. Quick Revision

```text
Primitive Streams
       │
       ├── IntStream
       ├── LongStream
       └── DoubleStream
```

### Object → Primitive

```text
Stream<Integer>
      ↓
mapToInt()

Stream<Long>
      ↓
mapToLong()

Stream<Double>
      ↓
mapToDouble()
```

### Primitive → Object

```text
IntStream
   ↓
boxed()
   ↓
Stream<Integer>
```

```text
IntStream
   ↓
mapToObj()
   ↓
Stream<R>
```

### Numeric Operations

```text
sum()
average()
min()
max()
count()
summaryStatistics()
```

### Range

```text
range(start, end)
    → end exclusive

rangeClosed(start, end)
    → end inclusive
```

### Specialized Optional Types

```text
OptionalInt
OptionalLong
OptionalDouble
```

---

# 66. Key Takeaways

1. Java provides `IntStream`, `LongStream`, and `DoubleStream`.
2. Primitive streams are specialized for numeric processing.
3. They can reduce boxing and unboxing overhead.
4. `mapToInt()`, `mapToLong()`, and `mapToDouble()` convert object streams into primitive streams.
5. `boxed()` converts primitive streams back into wrapper-object streams.
6. `mapToObj()` converts primitive values into arbitrary objects.
7. `range()` uses an exclusive upper bound.
8. `rangeClosed()` uses an inclusive upper bound.
9. Primitive streams provide specialized operations such as `sum()`, `average()`, `min()`, and `max()`.
10. `average()` returns `OptionalDouble`.
11. `min()` and `max()` return specialized Optional types.
12. `summaryStatistics()` provides multiple numerical statistics conveniently.
13. Primitive streams can reduce memory and allocation overhead in numeric pipelines.
14. Primitive streams are not automatically faster in every situation.
15. `DoubleStream` should not be assumed to provide exact decimal arithmetic.
16. Use `BigDecimal` or integer minor units when exact monetary semantics are required.
17. Avoid unnecessary conversions between primitive and object streams.
18. Parallel primitive streams should be used only when their workload justifies the overhead.
19. Understanding primitive streams is important for SDE-2 performance discussions.
20. Understanding boxing, memory, JIT behavior, and parallel execution makes this an SDE-3-level topic.

---

# 67. Related Topics

* [Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [Stream Operations](18-Stream-Operations.md)
* [Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [Collect and Collectors](24-Collect-and-Collectors.md)
* [Grouping and Partitioning](25-Grouping-and-Partitioning.md)
* [Advanced Collectors](26-Advanced-Collectors.md)
* [Stream Laziness](28-Stream-Laziness.md)
* [Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [Short-Circuiting](30-Short-Circuiting.md)
* [Parallel Streams](31-Parallel-Streams.md)
* [Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

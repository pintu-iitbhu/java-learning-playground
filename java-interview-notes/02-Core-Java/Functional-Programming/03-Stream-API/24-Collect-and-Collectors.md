# Collect and Collectors

`collect()` is a **terminal stream operation** used to transform the elements of a stream into a mutable result container such as a `List`, `Set`, `Map`, `String`, or a custom data structure.

The `Collectors` utility class provides predefined implementations of the `Collector` interface for common reduction operations.

This topic is important because `collect()` and `Collectors` are heavily used in real-world Java applications and are common SDE-1, SDE-2, and SDE-3 interview topics.

---

## 1. Overview

A typical stream pipeline looks like:

```text
Source
  ↓
Intermediate Operations
  ↓
Terminal Operation
```

For collection-based results:

```text
List<User>
    ↓
stream()
    ↓
filter()
    ↓
map()
    ↓
collect()
    ↓
List<String>
```

Example:

```java
List<String> names = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .collect(Collectors.toList());
```

Modern Java also supports:

```java
List<String> names = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

However, `toList()` and `Collectors.toList()` are **not identical**, which is an important interview detail covered later.

---

# 2. Why Does `collect()` Exist?

Suppose we have:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);
```

We want to create a new list containing only even numbers.

Traditional approach:

```java
List<Integer> result = new ArrayList<>();

for (Integer number : numbers) {
    if (number % 2 == 0) {
        result.add(number);
    }
}
```

Using streams:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .collect(Collectors.toList());
```

The stream describes **what transformation should happen**, while the collector describes **how the resulting data should be accumulated**.

---

# 3. What Is `collect()`?

`collect()` is a terminal operation defined by `Stream`.

Conceptually:

```java
<R, A> R collect(Collector<? super T, A, R> collector);
```

The important idea is:

```text
Stream<T>
    ↓
collect(...)
    ↓
Result
```

For example:

```java
List<Integer> result = numbers.stream()
        .collect(Collectors.toList());
```

Here:

```text
Stream<Integer>
      ↓
Collectors.toList()
      ↓
List<Integer>
```

---

# 4. What Is `Collectors`?

`Collectors` is a utility class in:

```java
java.util.stream.Collectors
```

It provides many predefined collectors.

Common examples:

```java
Collectors.toList()
Collectors.toSet()
Collectors.toMap()
Collectors.joining()
Collectors.counting()
Collectors.summingInt()
Collectors.averagingInt()
Collectors.groupingBy()
Collectors.partitioningBy()
```

Example:

```java
Set<String> names = users.stream()
        .map(User::getName)
        .collect(Collectors.toSet());
```

---

# 5. `collect()` vs `Collector` vs `Collectors`

These three concepts are easy to confuse.

### `collect()`

A terminal operation on `Stream`.

```java
stream.collect(...)
```

### `Collector`

An interface describing a mutable reduction strategy.

```java
Collector<T, A, R>
```

### `Collectors`

A utility class that provides predefined `Collector` implementations.

```java
Collectors.toList()
Collectors.groupingBy(...)
```

Think of it as:

```text
Stream
  │
  │ collect(Collector)
  ↓
Collector
  │
  │ implementation provided by
  ↓
Collectors
```

---

# 6. Basic `Collectors.toList()`

The most common collector is:

```java
Collectors.toList()
```

Example:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .collect(Collectors.toList());
```

Result:

```text
[2, 4]
```

---

# 7. `Collectors.toSet()`

Use `toSet()` when the result should contain unique elements.

```java
Set<Integer> result = numbers.stream()
        .collect(Collectors.toSet());
```

Example:

```java
List<Integer> numbers = List.of(1, 2, 2, 3, 3, 4);

Set<Integer> uniqueNumbers = numbers.stream()
        .collect(Collectors.toSet());
```

Result:

```text
[1, 2, 3, 4]
```

The exact iteration order of the resulting set should not be assumed.

If ordering matters, use an appropriate collector such as:

```java
Collectors.toCollection(LinkedHashSet::new)
```

---

# 8. `Collectors.toCollection()`

`toCollection()` allows you to specify the collection implementation.

Example:

```java
LinkedHashSet<Integer> result = numbers.stream()
        .collect(Collectors.toCollection(LinkedHashSet::new));
```

This is useful when you need a specific collection type.

Examples:

```java
Collectors.toCollection(ArrayList::new)
Collectors.toCollection(LinkedHashSet::new)
Collectors.toCollection(TreeSet::new)
```

---

# 9. `Collectors.toMap()`

`toMap()` converts stream elements into a `Map`.

Example:

```java
Map<Integer, String> userMap = users.stream()
        .collect(Collectors.toMap(
                User::getId,
                User::getName
        ));
```

Conceptually:

```text
User
 ├── id
 └── name

      ↓

Map<Id, Name>
```

Example result:

```text
{
    101 = "Pintu",
    102 = "Rahul",
    103 = "Amit"
}
```

---

# 10. Duplicate Keys with `toMap()`

This is an important interview trap.

Consider:

```java
List<User> users = ...;

Map<String, User> usersByCity = users.stream()
        .collect(Collectors.toMap(
                User::getCity,
                user -> user
        ));
```

What happens if two users have the same city?

A duplicate key causes:

```text
IllegalStateException
```

To handle duplicates, provide a merge function.

```java
Map<String, User> usersByCity = users.stream()
        .collect(Collectors.toMap(
                User::getCity,
                user -> user,
                (existing, replacement) -> existing
        ));
```

The merge function determines what happens when the same key appears multiple times.

---

# 11. `toMap()` with Merge Function

Example:

```java
Map<String, Integer> scores = players.stream()
        .collect(Collectors.toMap(
                Player::getName,
                Player::getScore,
                Integer::max
        ));
```

If a player appears multiple times:

```text
Pintu → 80
Pintu → 90
```

the merge function:

```java
Integer::max
```

keeps:

```text
Pintu → 90
```

---

# 12. `toMap()` with Specific Map Implementation

You can also specify the map implementation.

```java
LinkedHashMap<Integer, String> result = users.stream()
        .collect(Collectors.toMap(
                User::getId,
                User::getName,
                (existing, replacement) -> existing,
                LinkedHashMap::new
        ));
```

This can be useful when encounter order needs to be preserved.

---

# 13. `Collectors.joining()`

`joining()` combines stream elements into a single `String`.

Example:

```java
String result = names.stream()
        .collect(Collectors.joining());
```

If:

```text
["Pintu", "Rahul", "Amit"]
```

the result is:

```text
PintuRahulAmit
```

---

# 14. `joining()` with Delimiter

```java
String result = names.stream()
        .collect(Collectors.joining(", "));
```

Result:

```text
Pintu, Rahul, Amit
```

---

# 15. `joining()` with Prefix and Suffix

```java
String result = names.stream()
        .collect(Collectors.joining(
                ", ",
                "[",
                "]"
        ));
```

Result:

```text
[Pintu, Rahul, Amit]
```

This is useful for generating formatted output.

---

# 16. `Collectors.counting()`

`counting()` counts the number of elements.

```java
Long count = users.stream()
        .collect(Collectors.counting());
```

However, when you simply need the number of elements:

```java
long count = users.stream().count();
```

is generally clearer.

`counting()` becomes more useful as a **downstream collector**, especially with `groupingBy()`.

Example:

```java
Map<String, Long> countByCity = users.stream()
        .collect(Collectors.groupingBy(
                User::getCity,
                Collectors.counting()
        ));
```

Result:

```text
{
    Bangalore = 10,
    Mumbai = 7,
    Delhi = 12
}
```

---

# 17. `Collectors.summingInt()`

Use `summingInt()` to calculate the sum of an integer property.

```java
int totalAge = users.stream()
        .collect(Collectors.summingInt(User::getAge));
```

Equivalent in many cases:

```java
int totalAge = users.stream()
        .mapToInt(User::getAge)
        .sum();
```

The primitive stream version can be preferable when you are simply calculating a numeric aggregate.

---

# 18. `summingLong()` and `summingDouble()`

Collectors also provide:

```java
Collectors.summingLong(...)
Collectors.summingDouble(...)
```

Example:

```java
long totalAmount = transactions.stream()
        .collect(Collectors.summingLong(Transaction::getAmount));
```

---

# 19. Averaging Collectors

Available collectors include:

```java
Collectors.averagingInt(...)
Collectors.averagingLong(...)
Collectors.averagingDouble(...)
```

Example:

```java
double averageAge = users.stream()
        .collect(Collectors.averagingInt(User::getAge));
```

---

# 20. Summarizing Collectors

Collectors can produce summary statistics.

For integers:

```java
IntSummaryStatistics stats = users.stream()
        .collect(Collectors.summarizingInt(User::getAge));
```

You can then access:

```java
stats.getCount();
stats.getSum();
stats.getMin();
stats.getMax();
stats.getAverage();
```

This is useful when multiple statistics are needed from the same data.

---

# 21. `groupingBy()`

`groupingBy()` is one of the most important collectors for interviews and real-world applications.

It groups elements based on a classification function.

Example:

```java
Map<String, List<User>> usersByCity = users.stream()
        .collect(Collectors.groupingBy(User::getCity));
```

Conceptually:

```text
Users
  ↓
Group by city
  ↓
Map<City, List<User>>
```

Example:

```text
{
    Bangalore = [User1, User2],
    Mumbai = [User3, User4],
    Delhi = [User5]
}
```

---

# 22. `groupingBy()` with Downstream Collector

You are not limited to:

```text
Map<K, List<T>>
```

You can specify what should happen inside each group.

Example:

```java
Map<String, Long> countByCity = users.stream()
        .collect(Collectors.groupingBy(
                User::getCity,
                Collectors.counting()
        ));
```

Result:

```text
Map<City, Count>
```

---

# 23. `groupingBy()` with Mapping

Suppose we want:

```text
City → List of user names
```

We can write:

```java
Map<String, List<String>> namesByCity = users.stream()
        .collect(Collectors.groupingBy(
                User::getCity,
                Collectors.mapping(
                        User::getName,
                        Collectors.toList()
                )
        ));
```

Result:

```text
{
    Bangalore = ["Pintu", "Rahul"],
    Mumbai = ["Amit", "Raj"]
}
```

---

# 24. `partitioningBy()`

`partitioningBy()` divides elements into exactly two groups:

```text
true
false
```

Example:

```java
Map<Boolean, List<User>> result = users.stream()
        .collect(Collectors.partitioningBy(User::isActive));
```

Result:

```text
{
    true  = [active users],
    false = [inactive users]
}
```

Use `partitioningBy()` when the classification is fundamentally binary.

---

# 25. `groupingBy()` vs `partitioningBy()`

| Feature          | `groupingBy()` | `partitioningBy()`  |
| ---------------- | -------------- | ------------------- |
| Number of groups | Multiple       | Two                 |
| Classifier       | Any key        | Boolean predicate   |
| Result           | `Map<K, ...>`  | `Map<Boolean, ...>` |
| Use case         | Categorization | Binary split        |

Example:

```java
groupingBy(User::getCity)
```

means:

```text
Bangalore
Mumbai
Delhi
...
```

While:

```java
partitioningBy(User::isActive)
```

means:

```text
true
false
```

---

# 26. Downstream Collectors

A collector can itself contain another collector.

Example:

```java
Collectors.groupingBy(
        User::getCity,
        Collectors.counting()
)
```

Here:

```text
groupingBy()
    ↓
classifier = User::getCity

counting()
    ↓
counts users inside each group
```

This is called a **downstream collector**.

Common combinations:

```java
groupingBy(..., counting())
groupingBy(..., mapping(...))
groupingBy(..., summingInt(...))
groupingBy(..., averagingInt(...))
groupingBy(..., collectingAndThen(...))
```

Understanding downstream collectors is particularly important for SDE-2 interviews.

---

# 27. `collectingAndThen()`

`collectingAndThen()` performs a final transformation after the downstream collector completes.

Example:

```java
List<String> result = users.stream()
        .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                Collections::unmodifiableList
        ));
```

Conceptually:

```text
Stream
  ↓
toList()
  ↓
List
  ↓
final transformation
  ↓
unmodifiable List
```

---

# 28. `mapping()` Collector

`mapping()` transforms elements before passing them to another collector.

Example:

```java
Map<String, List<String>> namesByCity = users.stream()
        .collect(Collectors.groupingBy(
                User::getCity,
                Collectors.mapping(
                        User::getName,
                        Collectors.toList()
                )
        ));
```

Pipeline:

```text
User
  ↓
group by city
  ↓
map User → Name
  ↓
collect names into List
```

---

# 29. `filtering()` Collector

Modern Java also provides a `filtering()` collector.

Example:

```java
Map<String, List<User>> activeUsersByCity = users.stream()
        .collect(Collectors.groupingBy(
                User::getCity,
                Collectors.filtering(
                        User::isActive,
                        Collectors.toList()
                )
        ));
```

This is particularly useful when filtering needs to happen **inside each group**.

---

# 30. `flatMapping()` Collector

`flatMapping()` is useful when each element produces multiple values.

For example:

```java
Map<String, Set<String>> skillsByDepartment = employees.stream()
        .collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.flatMapping(
                        employee -> employee.getSkills().stream(),
                        Collectors.toSet()
                )
        ));
```

Conceptually:

```text
Employee
   ↓
Department
   ↓
Skills
   ↓
Flatten
   ↓
Set<String>
```

---

# 31. `collect()` vs `reduce()`

This is a common interview question.

### `reduce()`

Generally used to combine stream elements into a single value.

Example:

```java
int sum = numbers.stream()
        .reduce(0, Integer::sum);
```

### `collect()`

Generally used for mutable reduction into a result container.

Example:

```java
List<Integer> result = numbers.stream()
        .collect(Collectors.toList());
```

Conceptually:

```text
reduce()
    elements → one value

collect()
    elements → result container
```

---

# 32. Why Not Use `reduce()` to Build a List?

Avoid patterns such as:

```java
List<Integer> result = numbers.stream()
        .reduce(
                new ArrayList<>(),
                (list, number) -> {
                    list.add(number);
                    return list;
                },
                (left, right) -> {
                    left.addAll(right);
                    return left;
                }
        );
```

This is possible in some contexts but is not the intended abstraction.

Prefer:

```java
List<Integer> result = numbers.stream()
        .collect(Collectors.toList());
```

`collect()` is designed specifically for mutable reduction.

---

# 33. `collect()` vs `toList()`

Modern Java provides:

```java
stream.toList()
```

Example:

```java
List<String> names = users.stream()
        .map(User::getName)
        .toList();
```

This is simpler than:

```java
List<String> names = users.stream()
        .map(User::getName)
        .collect(Collectors.toList());
```

However, they have an important difference.

`Collectors.toList()` does **not guarantee** a specific mutability or implementation.

`Stream.toList()` returns an **unmodifiable list**.

Therefore:

```java
List<String> names = users.stream()
        .map(User::getName)
        .toList();

names.add("New User");
```

should not be used when mutation is required.

If you need a mutable list:

```java
List<String> names = users.stream()
        .map(User::getName)
        .collect(Collectors.toCollection(ArrayList::new));
```

---

# 34. Collector Characteristics

A `Collector` can expose characteristics describing how it behaves.

Important characteristics include:

```java
Collector.Characteristics.CONCURRENT
Collector.Characteristics.UNORDERED
Collector.Characteristics.IDENTITY_FINISH
```

### `CONCURRENT`

The accumulation function can support concurrent calls under appropriate conditions.

### `UNORDERED`

The collector does not require encounter order to be preserved.

### `IDENTITY_FINISH`

The accumulation type and final result type are effectively the same, allowing the finisher step to be skipped.

These concepts become especially relevant when understanding parallel streams and custom collectors.

---

# 35. How a Collector Works

The `Collector` interface conceptually defines four important components:

```text
Supplier
Accumulator
Combiner
Finisher
```

For a collector:

```java
Collector<T, A, R>
```

where:

```text
T = input element type
A = mutable accumulation type
R = final result type
```

---

# 36. Collector Components

## Supplier

Creates a new accumulation container.

Conceptually:

```java
() -> new ArrayList<>()
```

---

## Accumulator

Adds an element to the accumulation container.

Conceptually:

```java
(list, element) -> list.add(element)
```

---

## Combiner

Combines two partial accumulation results.

Conceptually:

```java
(left, right) -> {
    left.addAll(right);
    return left;
}
```

This becomes particularly important in parallel streams.

---

## Finisher

Converts the intermediate accumulation type into the final result.

Conceptually:

```java
list -> Collections.unmodifiableList(list)
```

---

# 37. Collector Execution Model

For sequential execution:

```text
Elements
   ↓
Supplier
   ↓
Accumulator
   ↓
Accumulator
   ↓
Accumulator
   ↓
Finisher
   ↓
Result
```

For parallel execution:

```text
             Stream
                |
        ----------------
        |              |
     Partial A       Partial B
        |              |
    Accumulator    Accumulator
        |              |
        ------ Combiner ------
                 |
              Finisher
                 |
               Result
```

This is one of the most important concepts for understanding collectors internally.

---

# 38. Custom Collectors

Java allows developers to implement custom collectors.

Example structure:

```java
Collector<T, A, R>
```

A custom collector can define:

```java
supplier()
accumulator()
combiner()
finisher()
characteristics()
```

Example skeleton:

```java
Collector<Integer, List<Integer>, List<Integer>> collector =
        Collector.of(
                ArrayList::new,
                List::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                }
        );
```

Usage:

```java
List<Integer> result = numbers.stream()
        .collect(collector);
```

Custom collectors are generally more relevant to advanced SDE-2/SDE-3 discussions than everyday application code.

---

# 39. Common Mistakes

## Mistake 1: Assuming `toList()` returns a mutable list

```java
List<String> names = stream.toList();

names.add("Pintu");
```

Do not assume this is supported.

Use:

```java
.collect(Collectors.toCollection(ArrayList::new))
```

when mutability is required.

---

## Mistake 2: Ignoring duplicate keys with `toMap()`

This can throw:

```text
IllegalStateException
```

Use a merge function when duplicate keys are possible.

---

## Mistake 3: Using `groupingBy()` when only a binary split is needed

Prefer:

```java
partitioningBy(...)
```

when the classifier is boolean.

---

## Mistake 4: Using `reduce()` for collection building

Prefer:

```java
collect(...)
```

for mutable result accumulation.

---

## Mistake 5: Mutating external state inside a collector or stream

Avoid:

```java
List<User> result = new ArrayList<>();

users.parallelStream()
        .filter(User::isActive)
        .forEach(result::add);
```

This introduces shared mutable state.

Prefer:

```java
List<User> result = users.parallelStream()
        .filter(User::isActive)
        .toList();
```

---

# 40. Performance Considerations

Collectors can be very efficient when used appropriately, but performance depends on:

* Collector implementation
* Data size
* Stream source
* Sequential vs parallel execution
* Boxing
* Map implementation
* Hashing cost
* Ordering requirements
* Merge operations
* Downstream collectors

For example:

```java
Collectors.groupingBy(...)
```

typically involves map lookups and list accumulation.

If the dataset is large, the choice of:

```text
HashMap
LinkedHashMap
TreeMap
ConcurrentHashMap
```

can affect performance and semantics.

---

# 41. Parallel Collection

Collectors can participate in parallel stream processing.

Example:

```java
Map<String, List<User>> usersByCity =
        users.parallelStream()
                .collect(Collectors.groupingBy(User::getCity));
```

Conceptually:

```text
Users
 ↓
Partition
 ↓
Partial maps
 ↓
Combine maps
 ↓
Final map
```

The combiner becomes important because partial results must be merged.

Parallel execution is not automatically faster.

It may be counterproductive when:

* The dataset is small.
* Operations are cheap.
* Collection merging is expensive.
* Ordering matters.
* Thread-management overhead dominates.
* The workload is I/O-bound.

---

# 42. `groupingBy()` vs `groupingByConcurrent()`

For parallel processing, Java also provides:

```java
Collectors.groupingByConcurrent(...)
```

Example:

```java
ConcurrentMap<String, List<User>> usersByCity =
        users.parallelStream()
                .collect(Collectors.groupingByConcurrent(
                        User::getCity
                ));
```

The concurrent collector can provide a different execution strategy suitable for concurrent accumulation.

Use it based on actual requirements rather than assuming it is automatically faster.

---

# 43. Real-World Example

Suppose we have:

```java
class Transaction {
    private String type;
    private long amount;
    private boolean successful;

    public String getType() {
        return type;
    }

    public long getAmount() {
        return amount;
    }

    public boolean isSuccessful() {
        return successful;
    }
}
```

We want total transaction amount by type.

```java
Map<String, Long> amountByType = transactions.stream()
        .collect(Collectors.groupingBy(
                Transaction::getType,
                Collectors.summingLong(Transaction::getAmount)
        ));
```

Conceptually:

```text
Transactions
      ↓
Group by type
      ↓
Sum amount inside each group
      ↓
Map<Type, TotalAmount>
```

This is a very common production-style use of collectors.

---

# 44. Another Real-World Example

Find the number of successful transactions by type:

```java
Map<String, Long> successfulTransactionsByType =
        transactions.stream()
                .filter(Transaction::isSuccessful)
                .collect(Collectors.groupingBy(
                        Transaction::getType,
                        Collectors.counting()
                ));
```

Pipeline:

```text
Transactions
      ↓
filter successful
      ↓
group by type
      ↓
count
      ↓
Map<Type, Count>
```

---

# 45. Choosing the Right Collector

A useful decision guide:

```text
Need List?
    ↓
toList()

Need Set?
    ↓
toSet()

Need specific Collection?
    ↓
toCollection()

Need Map?
    ↓
toMap()

Need String?
    ↓
joining()

Need grouping?
    ↓
groupingBy()

Need true/false partition?
    ↓
partitioningBy()

Need count?
    ↓
counting()

Need sum?
    ↓
summingInt / summingLong / summingDouble

Need average?
    ↓
averagingInt / averagingLong / averagingDouble

Need multiple statistics?
    ↓
summarizingInt / summarizingLong / summarizingDouble
```

---

# 46. Interview Questions

## SDE-1

### Q1. What is `collect()`?

`collect()` is a terminal stream operation used to accumulate stream elements into a result.

### Q2. What is `Collectors`?

`Collectors` is a utility class that provides predefined implementations of `Collector`.

### Q3. What is `Collectors.toList()` used for?

It collects stream elements into a `List`.

### Q4. What does `Collectors.toSet()` do?

It collects stream elements into a `Set`, removing duplicate elements according to set semantics.

### Q5. What is `groupingBy()`?

It groups elements based on a classifier function and usually produces a `Map<K, List<T>>`.

### Q6. What is `partitioningBy()`?

It partitions elements into two groups based on a boolean predicate.

### Q7. What is the difference between `toList()` and `Collectors.toList()`?

`Stream.toList()` returns an unmodifiable list, while `Collectors.toList()` does not guarantee a particular mutability characteristic.

---

# 47. SDE-2 Interview Questions

### Q1. What is the difference between `collect()` and `reduce()`?

`reduce()` generally combines elements into a single value, while `collect()` is designed for mutable reduction into result containers.

### Q2. What happens when `Collectors.toMap()` encounters duplicate keys?

The two-argument `toMap()` collector throws `IllegalStateException`. A merge function should be supplied when duplicate keys are possible.

### Q3. What is a downstream collector?

A collector passed into another collector to perform additional accumulation within each group.

Example:

```java
Collectors.groupingBy(
        User::getCity,
        Collectors.counting()
)
```

### Q4. What is `collectingAndThen()`?

It applies a final transformation after another collector finishes.

### Q5. What is the difference between `groupingBy()` and `partitioningBy()`?

`groupingBy()` can create multiple groups using arbitrary keys, while `partitioningBy()` creates boolean partitions.

### Q6. Why is `collect()` preferred over `reduce()` for mutable collections?

Because `collect()` is specifically designed around mutable reduction and provides supplier, accumulator, combiner, and finisher semantics.

---

# 48. SDE-3 Interview Questions

### Q1. Explain the internal model of a Collector.

A collector conceptually defines:

```text
Supplier
Accumulator
Combiner
Finisher
Characteristics
```

The supplier creates accumulation containers, the accumulator adds elements, the combiner merges partial results, and the finisher transforms the accumulation result into the final result.

### Q2. Why is the combiner important in parallel streams?

Parallel execution can create multiple partial accumulation results. The combiner merges those partial results into a final accumulation state.

### Q3. What makes a collector suitable for parallel execution?

The collector's accumulation and combination semantics must correctly support the parallel reduction model. Characteristics such as `CONCURRENT` and `UNORDERED` can provide additional optimization opportunities where applicable.

### Q4. Why can `groupingBy()` be expensive for large datasets?

It may require hashing, map lookups, collection allocation, and merging of grouped results. In parallel execution, combining partial maps can add additional overhead.

### Q5. When might `groupingByConcurrent()` be useful?

When processing a suitable parallel workload where concurrent grouping semantics can reduce some of the overhead associated with combining independent maps.

### Q6. Why shouldn't parallel streams automatically be considered faster?

Parallelism introduces overhead for task splitting, scheduling, synchronization, coordination, and result combination. If the workload is too small or the operations are inexpensive, sequential execution can be faster.

---

# 49. Common Interview Traps

### Trap 1: `toMap()` with duplicate keys

```java
Collectors.toMap(User::getCity, User::getName)
```

If multiple users have the same city, this can throw:

```text
IllegalStateException
```

---

### Trap 2: `toList()` mutability

```java
List<String> result = stream.toList();
result.add("new");
```

Do not assume the resulting list is mutable.

---

### Trap 3: `reduce()` vs `collect()`

If the goal is:

```text
Stream → List
```

use:

```java
collect(...)
```

rather than forcing `reduce()` to behave like a mutable collection builder.

---

### Trap 4: Assuming `groupingBy()` preserves order

Do not assume the resulting map implementation or ordering unless you explicitly request the required map type.

---

### Trap 5: Assuming `parallelStream().collect(...)` is automatically faster

Parallel collection can involve significant combination and coordination overhead.

---

# 50. Quick Revision

```text
collect()
    ↓
Terminal operation
    ↓
Accumulates stream elements into a result
```

Common collectors:

```text
toList()
toSet()
toCollection()
toMap()
joining()
counting()
summingInt()
averagingInt()
summarizingInt()
groupingBy()
partitioningBy()
mapping()
filtering()
flatMapping()
collectingAndThen()
```

Collector model:

```text
Supplier
   ↓
Accumulator
   ↓
Combiner
   ↓
Finisher
```

Important distinctions:

```text
reduce()
    → combine values

collect()
    → accumulate into result container
```

```text
groupingBy()
    → multiple groups

partitioningBy()
    → true / false
```

```text
findFirst()
    → first element

findAny()
    → any element
```

---

# 51. Key Takeaways

1. `collect()` is a terminal stream operation.
2. `Collectors` provides reusable collector implementations.
3. `toList()`, `toSet()`, and `toMap()` are common basic collectors.
4. `toMap()` requires special attention to duplicate keys.
5. `groupingBy()` is one of the most powerful and commonly used collectors.
6. `partitioningBy()` is appropriate for binary classification.
7. Downstream collectors allow complex multi-stage aggregation.
8. `collect()` is generally the appropriate abstraction for mutable reduction.
9. `reduce()` and `collect()` solve different classes of problems.
10. A collector conceptually consists of a supplier, accumulator, combiner, and finisher.
11. The combiner becomes particularly important during parallel execution.
12. `Stream.toList()` and `Collectors.toList()` have different mutability guarantees.
13. Collector choice can affect ordering, performance, memory usage, and concurrency behavior.
14. Parallel collection is not automatically faster.
15. Understanding collectors deeply is important for SDE-2 and SDE-3 interviews.

---

## 52. Related Topics

* [Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [Stream Operations](18-Stream-Operations.md)
* [Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [Sorted, Distinct, Limit and Skip](22-Sorted-Distinct-Limit-Skip.md)
* [Match and Find Operations](23-Match-and-Find-Operations.md)
* [Grouping and Partitioning](25-Grouping-and-Partitioning.md)
* [Advanced Collectors](26-Advanced-Collectors.md)
* [Primitive Streams](27-Primitive-Streams.md)
* [Parallel Streams](31-Parallel-Streams.md)
* [Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

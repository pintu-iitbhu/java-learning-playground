# Sorted, Distinct, Limit and Skip

## 1. Overview

`sorted()`, `distinct()`, `limit()`, and `skip()` are important Stream API operations used for **ordering, deduplication, limiting, and offsetting elements**.

```text
sorted()   → Order elements
distinct() → Remove duplicates
limit()    → Keep at most N elements
skip()     → Ignore the first N elements
```

Example:

```java
List<Integer> result = numbers.stream()
        .distinct()
        .sorted()
        .skip(2)
        .limit(3)
        .toList();
```

Conceptually:

```text
Input
  ↓
distinct()
  ↓
sorted()
  ↓
skip(2)
  ↓
limit(3)
  ↓
Result
```

These operations are especially important when working with:

* Sorting
* Deduplication
* Top-N queries
* Pagination
* Ranking
* Data processing
* Large datasets

---

# 2. `sorted()`

## 2.1 Definition

`sorted()` is an intermediate Stream operation used to order elements.

There are two main forms:

```java
sorted()
```

and:

```java
sorted(Comparator<? super T> comparator)
```

---

## 2.2 Natural Ordering

Example:

```java
List<Integer> numbers = List.of(5, 2, 8, 1, 3);

List<Integer> result = numbers.stream()
        .sorted()
        .toList();
```

Result:

```text
[1, 2, 3, 5, 8]
```

The elements must have a compatible natural ordering.

For example, `Integer` implements `Comparable<Integer>`.

---

## 2.3 String Sorting

```java
List<String> names = List.of(
        "Charlie",
        "Alice",
        "Bob"
);

List<String> result = names.stream()
        .sorted()
        .toList();
```

Result:

```text
[Alice, Bob, Charlie]
```

---

# 3. Custom Sorting

Use the Comparator-based overload when a custom ordering is required.

Example:

```java
List<String> names = List.of(
        "Alice",
        "Bob",
        "Alexander"
);

List<String> result = names.stream()
        .sorted(Comparator.comparingInt(String::length))
        .toList();
```

Result:

```text
[Bob, Alice, Alexander]
```

---

## 3.1 Reverse Ordering

```java
List<Integer> result = numbers.stream()
        .sorted(Comparator.reverseOrder())
        .toList();
```

Result:

```text
[8, 5, 3, 2, 1]
```

---

## 3.2 Sorting Objects

Suppose:

```java
class Employee {
    String getName();
    BigDecimal getSalary();
}
```

Sort by salary:

```java
List<Employee> result = employees.stream()
        .sorted(Comparator.comparing(Employee::getSalary))
        .toList();
```

Descending salary:

```java
List<Employee> result = employees.stream()
        .sorted(
                Comparator.comparing(Employee::getSalary)
                        .reversed()
        )
        .toList();
```

---

# 4. Multi-Level Sorting

Comparators can be composed.

Example:

```java
List<Employee> result = employees.stream()
        .sorted(
                Comparator.comparing(Employee::getDepartment)
                        .thenComparing(Employee::getSalary)
        )
        .toList();
```

Conceptually:

```text
First: Department
        ↓
If equal:
        ↓
Salary
```

Another example:

```java
List<Employee> result = employees.stream()
        .sorted(
                Comparator.comparing(Employee::getDepartment)
                        .thenComparing(Employee::getSalary)
                        .reversed()
        )
        .toList();
```

Be careful with where `reversed()` is applied because it can reverse the complete comparator chain rather than only one field.

For field-specific ordering:

```java
Comparator<Employee> comparator =
        Comparator.comparing(Employee::getDepartment)
                .thenComparing(
                        Comparator.comparing(Employee::getSalary)
                                .reversed()
                );
```

---

# 5. `sorted()` Is a Stateful Operation

This is an important interview concept.

Consider:

```java
numbers.stream()
        .sorted()
        .toList();
```

To determine the correct order, the Stream generally needs information about multiple elements.

Conceptually:

```text
Input
 ↓
Retain elements
 ↓
Sort
 ↓
Produce ordered output
```

Therefore, `sorted()` is considered a **stateful intermediate operation**.

This can have implications for:

* Memory usage
* Execution cost
* Parallel processing
* Pipeline optimization

---

# 6. Complexity of Sorting

For typical comparison-based sorting:

```text
Time:  O(N log N)
Space: depends on implementation and execution mode
```

Therefore:

```java
numbers.stream()
        .sorted()
        .toList();
```

is not equivalent in cost to:

```java
numbers.stream()
        .map(...)
        .toList();
```

Sorting can be significantly more expensive for large datasets.

---

# 7. Sorting and Pipeline Ordering

Consider:

```java
numbers.stream()
        .map(this::expensiveTransformation)
        .sorted()
        .toList();
```

versus:

```java
numbers.stream()
        .sorted()
        .map(this::expensiveTransformation)
        .toList();
```

These are **not necessarily semantically equivalent**.

If the transformation changes the values, sorting before versus after transformation can produce different results.

Therefore, operation reordering must preserve correctness.

---

# 8. `distinct()`

## 8.1 Definition

`distinct()` removes duplicate elements from a Stream.

Example:

```java
List<Integer> numbers = List.of(
        1, 2, 2, 3, 3, 3, 4
);

List<Integer> result = numbers.stream()
        .distinct()
        .toList();
```

Result:

```text
[1, 2, 3, 4]
```

---

# 9. How `distinct()` Determines Duplicates

`distinct()` relies on equality semantics.

For common value types:

```java
Integer
String
Long
```

the existing `equals()` and `hashCode()` implementations are used.

For custom objects, those methods become important.

Example:

```java
class User {
    private Long id;
    private String name;

    // equals()
    // hashCode()
}
```

Then:

```java
users.stream()
        .distinct()
        .toList();
```

will consider objects equal according to their `equals()` implementation.

---

# 10. `distinct()` and `equals()` / `hashCode()`

Suppose:

```java
User user1 = new User(1L, "Alice");
User user2 = new User(1L, "Alice");
```

If `equals()` and `hashCode()` are based on the user ID:

```text
user1.equals(user2)
        ↓
true
```

Then:

```java
Stream.of(user1, user2)
        .distinct()
        .toList();
```

produces one element.

Without appropriate equality semantics, duplicate domain objects may not be recognized as duplicates.

---

# 11. `distinct()` Is Stateful

Like `sorted()`, `distinct()` is generally considered a stateful intermediate operation.

Why?

Because the Stream needs to remember which elements have already been encountered.

Conceptually:

```text
1 → unseen → keep
2 → unseen → keep
2 → seen   → discard
3 → unseen → keep
```

Therefore:

```text
distinct()
    ↓
maintains state about previously seen elements
```

This can require additional memory.

---

# 12. `distinct()` and Ordering

For an ordered Stream:

```java
List<Integer> result = numbers.stream()
        .distinct()
        .toList();
```

the encounter order of the retained elements is preserved.

Example:

```text
Input:
[3, 1, 3, 2, 1]

distinct:
[3, 1, 2]
```

It does not automatically sort the result.

If sorted unique values are required:

```java
List<Integer> result = numbers.stream()
        .distinct()
        .sorted()
        .toList();
```

Result:

```text
[1, 2, 3]
```

---

# 13. `distinct()` vs `Set`

A common question is:

> Why not simply put everything into a Set?

A Set is often appropriate when you explicitly need a set data structure.

For example:

```java
Set<Integer> unique = new HashSet<>(numbers);
```

But Stream pipelines can express additional transformations naturally:

```java
List<String> uniqueNames = users.stream()
        .map(User::getName)
        .distinct()
        .sorted()
        .toList();
```

Pipeline:

```text
Users
 ↓
Names
 ↓
Unique names
 ↓
Sorted names
 ↓
List
```

The right choice depends on the desired result and surrounding computation.

---

# 14. `limit()`

## 14.1 Definition

`limit()` restricts a Stream to at most the specified number of elements.

Example:

```java
List<Integer> result = numbers.stream()
        .limit(3)
        .toList();
```

Input:

```text
[1, 2, 3, 4, 5]
```

Result:

```text
[1, 2, 3]
```

---

# 15. `limit()` Is Short-Circuiting

`limit()` can prevent unnecessary processing.

Example:

```java
List<Integer> result = Stream.of(1, 2, 3, 4, 5)
        .limit(2)
        .toList();
```

Conceptually:

```text
1 → keep
2 → keep
   ↓
limit reached
   ↓
STOP
```

Elements `3`, `4`, and `5` do not need to be processed.

This makes `limit()` a **short-circuiting intermediate operation**.

---

# 16. `limit()` with Infinite Streams

One of the most useful applications of `limit()` is terminating an infinite Stream.

Example:

```java
List<Integer> numbers = Stream.iterate(
        1,
        n -> n + 1
)
.limit(10)
.toList();
```

Result:

```text
[1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
```

Without `limit()`:

```java
Stream.iterate(1, n -> n + 1)
```

would represent an unbounded Stream.

---

# 17. `skip()`

## 17.1 Definition

`skip()` discards the first `N` elements.

Example:

```java
List<Integer> result = numbers.stream()
        .skip(2)
        .toList();
```

Input:

```text
[1, 2, 3, 4, 5]
```

Result:

```text
[3, 4, 5]
```

Conceptually:

```text
1 → skip
2 → skip
3 → keep
4 → keep
5 → keep
```

---

# 18. `skip()` and Pagination

A common example is:

```java
List<User> page = users.stream()
        .skip(offset)
        .limit(pageSize)
        .toList();
```

For:

```text
offset   = 20
pageSize = 10
```

the pipeline represents:

```text
Skip first 20
      ↓
Take next 10
```

This resembles offset-based pagination.

However, for database-backed systems, this should **not** be confused with efficient database pagination.

For large datasets, it is generally better to let the database perform pagination using appropriate SQL queries and indexes.

---

# 19. `skip()` + `limit()`

These operations are commonly used together.

```java
List<Integer> page = numbers.stream()
        .skip(10)
        .limit(5)
        .toList();
```

Conceptually:

```text
Input
 ↓
Skip 10
 ↓
Take 5
 ↓
Result
```

If the input is:

```text
[1,2,3,...,20]
```

the result is:

```text
[11,12,13,14,15]
```

---

# 20. `limit()` + `skip()` Ordering

Order matters.

Consider:

```java
numbers.stream()
        .skip(5)
        .limit(10)
        .toList();
```

This means:

```text
Skip 5
 ↓
Take 10
```

But:

```java
numbers.stream()
        .limit(10)
        .skip(5)
        .toList();
```

means:

```text
Take first 10
 ↓
Skip first 5 of those
```

For:

```text
[1,2,3,4,5,6,7,8,9,10,11,12]
```

First pipeline:

```text
[6,7,8,9,10,11,12]
```

Second pipeline:

```text
[6,7,8,9,10]
```

Therefore:

> **Stream operation order matters.**

---

# 21. Top-N Queries

A common pattern is:

```java
List<Employee> topFive = employees.stream()
        .sorted(
                Comparator.comparing(Employee::getSalary)
                        .reversed()
        )
        .limit(5)
        .toList();
```

Pipeline:

```text
Employees
   ↓
Sort by salary descending
   ↓
Take first 5
   ↓
Top 5 employees
```

This pattern appears frequently in interview questions.

---

# 22. Bottom-N Queries

For the lowest salaries:

```java
List<Employee> bottomFive = employees.stream()
        .sorted(Comparator.comparing(Employee::getSalary))
        .limit(5)
        .toList();
```

Pipeline:

```text
Employees
   ↓
Sort ascending
   ↓
Limit 5
   ↓
Bottom 5
```

---

# 23. Top-N with Filtering

Suppose we need:

> Top five active employees by salary.

```java
List<Employee> result = employees.stream()
        .filter(Employee::isActive)
        .sorted(
                Comparator.comparing(Employee::getSalary)
                        .reversed()
        )
        .limit(5)
        .toList();
```

Pipeline:

```text
Employees
   ↓
Active employees
   ↓
Sort salary descending
   ↓
Top 5
```

Filtering before sorting can be important because it reduces the number of elements that need to be sorted.

---

# 24. `distinct()` + `sorted()`

Suppose:

```java
List<Integer> numbers = List.of(
        5, 2, 3, 2, 1, 5, 4
);
```

We want unique sorted values:

```java
List<Integer> result = numbers.stream()
        .distinct()
        .sorted()
        .toList();
```

Result:

```text
[1, 2, 3, 4, 5]
```

Pipeline:

```text
Input
 ↓
distinct
 ↓
sorted
 ↓
Result
```

---

# 25. `sorted()` + `distinct()`

You can also write:

```java
List<Integer> result = numbers.stream()
        .sorted()
        .distinct()
        .toList();
```

This can produce the same final result for this example:

```text
[1,2,3,4,5]
```

But the performance characteristics can differ.

If there are many duplicates, removing duplicates before sorting can reduce the number of elements that must be sorted:

```java
distinct()
    ↓
smaller dataset
    ↓
sorted()
```

Therefore, when semantics allow:

```text
Filter / deduplicate
        ↓
Expensive operation
```

can be a useful optimization.

---

# 26. `sorted()` + `limit()`

A common top-N pattern is:

```java
employees.stream()
        .sorted(Comparator.comparing(Employee::getSalary).reversed())
        .limit(10)
        .toList();
```

However, conceptually, a full sort may require processing all elements before the top 10 can be known.

For very large datasets, specialized top-N algorithms or database-level ordering and limiting may be more efficient.

This distinction becomes important in SDE-2/SDE-3 performance discussions.

---

# 27. Stream Pagination vs Database Pagination

Consider:

```java
users.stream()
        .skip(100000)
        .limit(20)
        .toList();
```

This does not mean the application magically avoids processing the first 100,000 elements.

For a large database-backed dataset, loading a huge dataset into memory and then calling `skip()` is usually a poor design.

Prefer database-side pagination such as:

```sql
SELECT ...
FROM users
ORDER BY id
LIMIT 20 OFFSET 100000;
```

or, for scalable pagination, keyset/cursor-based pagination.

The important architectural distinction is:

```text
Stream skip()
    ↓
Application-level processing

Database pagination
    ↓
Database-level filtering and retrieval
```

---

# 28. `limit()` and Infinite Streams

Consider:

```java
Stream<Integer> numbers =
        Stream.iterate(1, n -> n + 1);
```

This is potentially infinite.

This works:

```java
List<Integer> result = numbers
        .limit(5)
        .toList();
```

But this is dangerous:

```java
Stream.iterate(1, n -> n + 1)
        .toList();
```

There is no natural termination condition.

This can lead to non-termination and resource exhaustion.

---

# 29. `skip()` and Infinite Streams

`skip()` alone does not terminate an infinite Stream.

This:

```java
Stream.iterate(1, n -> n + 1)
        .skip(100)
        .toList();
```

still represents an infinite result.

Combine it with `limit()`:

```java
List<Integer> result = Stream.iterate(1, n -> n + 1)
        .skip(100)
        .limit(10)
        .toList();
```

Result:

```text
[101,102,103,104,105,106,107,108,109,110]
```

---

# 30. Operation Classification

| Operation    | Category     | Stateful? | Short-Circuiting? |
| ------------ | ------------ | --------: | ----------------: |
| `sorted()`   | Intermediate |       Yes |                No |
| `distinct()` | Intermediate |       Yes |                No |
| `limit()`    | Intermediate |      Yes* |               Yes |
| `skip()`     | Intermediate |      Yes* |                No |
| `filter()`   | Intermediate |        No |                No |
| `map()`      | Intermediate |        No |                No |

`limit()` and `skip()` have stateful characteristics because they depend on how many elements have already been encountered.

The important interview point is that `sorted()` and `distinct()` require substantially more global information than simple stateless operations such as `map()` and `filter()`.

---

# 31. Encounter Order

Encounter order is the order in which elements are encountered by the Stream.

For a List:

```java
List<Integer> numbers = List.of(3, 1, 2);
```

the encounter order is:

```text
3 → 1 → 2
```

Therefore:

```java
numbers.stream()
        .limit(2)
        .toList();
```

produces:

```text
[3, 1]
```

`limit()` works according to encounter order for an ordered Stream.

---

# 32. Ordered vs Unordered Streams

A Stream can have an encounter order.

Some sources naturally have order:

```text
List
Array
```

Others may not provide a meaningful encounter order:

```text
HashSet
```

You can explicitly indicate that ordering is not important:

```java
stream.unordered()
```

This can sometimes improve parallel processing.

However, removing ordering guarantees should only be done when the application does not depend on order.

---

# 33. Parallel Streams and `limit()`

Parallel streams make `limit()` more complicated because the implementation must respect the required number of elements and potentially encounter order.

Example:

```java
numbers.parallelStream()
        .limit(10)
        .toList();
```

For ordered streams, maintaining encounter order can introduce coordination overhead.

This is one reason why parallel operations involving ordering constraints may not scale as well as expected.

---

# 34. Parallel Streams and `distinct()`

`distinct()` in a parallel ordered Stream can also require coordination across partitions.

Each parallel task may encounter duplicates independently.

The implementation must ensure that duplicates are removed correctly across the complete Stream.

Therefore:

```text
parallel
+
ordered
+
distinct
```

can involve significant coordination.

---

# 35. Common Mistakes

## Mistake 1: Assuming `sorted()` is cheap

Sorting is generally:

```text
O(N log N)
```

and can require additional memory.

---

## Mistake 2: Forgetting `distinct()` uses equality

For custom objects, incorrect or missing `equals()` / `hashCode()` implementations can produce unexpected results.

---

## Mistake 3: Using `skip()` for large database pagination

Avoid loading hundreds of thousands or millions of records into application memory just to skip most of them.

---

## Mistake 4: Forgetting `limit()` with an infinite Stream

This can result in non-termination.

---

## Mistake 5: Assuming `limit()` and `skip()` are interchangeable

They have different semantics:

```text
limit(N) → keep first N

skip(N)  → discard first N
```

---

## Mistake 6: Ignoring operation order

These are not equivalent:

```java
stream.skip(10).limit(5)
```

and:

```java
stream.limit(10).skip(5)
```

---

## Mistake 7: Sorting before filtering unnecessarily

Potentially inefficient:

```java
employees.stream()
        .sorted(...)
        .filter(Employee::isActive)
        .toList();
```

Often better:

```java
employees.stream()
        .filter(Employee::isActive)
        .sorted(...)
        .toList();
```

when the filter does not depend on ordering.

---

# 36. Performance Considerations

## `sorted()`

Typical comparison-based sorting:

```text
Time: O(N log N)
```

Potentially expensive for large datasets.

---

## `distinct()`

Typically requires tracking previously encountered elements.

Approximate conceptual cost:

```text
Time: O(N)
Space: O(N)
```

depending on data and implementation characteristics.

---

## `limit()`

Can significantly reduce work when used with suitable pipelines.

Example:

```java
stream
        .filter(...)
        .limit(10)
        .toList();
```

may stop after finding enough matching elements.

---

## `skip()`

For sequential ordered streams, the implementation may still need to traverse skipped elements.

Therefore:

```java
stream.skip(1_000_000)
```

does not mean the first million elements are magically ignored at zero cost.

---

# 37. Choosing the Correct Operation

Ask what you are trying to accomplish.

### Need ordering?

```java
sorted()
```

### Need unique values?

```java
distinct()
```

### Need only the first N?

```java
limit(N)
```

### Need to ignore the first N?

```java
skip(N)
```

### Need a page?

```java
skip(offset)
.limit(size)
```

### Need top N?

```java
sorted(comparator)
.limit(N)
```

### Need unique sorted values?

```java
distinct()
.sorted()
```

---

# 38. Real-World Example: Top 10 Transactions

Requirement:

> Find the 10 largest completed transactions.

```java
List<Transaction> result = transactions.stream()
        .filter(Transaction::isCompleted)
        .sorted(
                Comparator.comparing(Transaction::getAmount)
                        .reversed()
        )
        .limit(10)
        .toList();
```

Pipeline:

```text
Transactions
     ↓
Completed transactions
     ↓
Sort amount descending
     ↓
Top 10
```

This is a very common interview-style Stream problem.

---

# 39. Real-World Example: Unique Categories

Requirement:

> Get unique product categories alphabetically.

```java
List<String> categories = products.stream()
        .map(Product::getCategory)
        .distinct()
        .sorted()
        .toList();
```

Pipeline:

```text
Products
   ↓
Categories
   ↓
Unique
   ↓
Sorted
   ↓
List
```

---

# 40. Real-World Example: Page of Results

Requirement:

> Return page 3 with page size 20.

```java
int page = 3;
int pageSize = 20;

List<User> result = users.stream()
        .skip((long) (page - 1) * pageSize)
        .limit(pageSize)
        .toList();
```

Conceptually:

```text
page 1 → elements 1–20
page 2 → elements 21–40
page 3 → elements 41–60
```

For large backend datasets, prefer database-level pagination rather than loading the complete dataset into memory.

---

# 41. Real-World Example: Unique Top Categories

Requirement:

> Find the first five unique categories alphabetically.

```java
List<String> categories = products.stream()
        .map(Product::getCategory)
        .distinct()
        .sorted()
        .limit(5)
        .toList();
```

Pipeline:

```text
Products
   ↓
Categories
   ↓
Distinct
   ↓
Sorted
   ↓
Limit 5
```

---

# 42. Interview Mental Model

Remember:

```text
sorted()
    ↓
"Put elements in an order."

distinct()
    ↓
"Have I already seen this element?"

limit()
    ↓
"Do I have enough elements?"

skip()
    ↓
"Should I ignore this element because it is within the offset?"
```

---

# 43. SDE-1 Mental Model

```text
sorted()   → Sorting
distinct() → Remove duplicates
limit(N)   → First N
skip(N)    → Ignore first N
```

Examples:

```java
numbers.stream().sorted();

numbers.stream().distinct();

numbers.stream().limit(5);

numbers.stream().skip(5);
```

---

# 44. SDE-2 Mental Model

At SDE-2 level, understand:

```text
sorted()
    ↓
Stateful
    ↓
O(N log N) typical sorting cost

distinct()
    ↓
Stateful
    ↓
Needs duplicate tracking

limit()
    ↓
Short-circuiting
    ↓
Can stop early

skip()
    ↓
Offset-based traversal
    ↓
May still require traversing skipped elements
```

Also understand operation ordering:

```text
filter
   ↓
distinct
   ↓
sort
   ↓
limit
```

can sometimes be substantially more efficient than doing expensive operations earlier.

---

# 45. SDE-3 Mental Model

At SDE-3 level, reason about:

```text
Operation
   ↓
Semantics
   ↓
Statefulness
   ↓
Ordering
   ↓
Memory
   ↓
CPU
   ↓
Sequential vs Parallel
   ↓
Dataset size
   ↓
Data source
```

Especially distinguish:

```text
In-memory Stream processing
        vs
Database query processing
```

For example:

```java
users.stream()
        .sorted(...)
        .skip(1_000_000)
        .limit(20);
```

may be perfectly valid code but can be a poor architectural choice if `users` represents a massive database-backed dataset.

---

# 46. Interview Questions

## SDE-1

1. What does `sorted()` do?
2. What is the difference between `sorted()` and `sorted(Comparator)`?
3. What does `distinct()` do?
4. How does `distinct()` identify duplicates?
5. What does `limit()` do?
6. What does `skip()` do?
7. What is the difference between `limit()` and `skip()`?
8. How do you get the top 5 values from a Stream?
9. How do you remove duplicate values?
10. How do you sort in descending order?
11. How do you get a specific page using `skip()` and `limit()`?
12. Can `limit()` work with infinite Streams?
13. Is `sorted()` an intermediate or terminal operation?
14. Is `distinct()` an intermediate or terminal operation?
15. Are `limit()` and `skip()` intermediate operations?

---

## SDE-2

1. Why is `sorted()` a stateful intermediate operation?
2. Why is `distinct()` stateful?
3. How does `distinct()` depend on `equals()` and `hashCode()`?
4. What is the typical complexity of sorting?
5. Why can `distinct()` require additional memory?
6. Why is `limit()` considered short-circuiting?
7. How does `limit()` work with infinite Streams?
8. Does `skip()` avoid processing skipped elements entirely?
9. Why can operation ordering affect performance?
10. Why can `filter()` before `sorted()` improve performance?
11. What is the difference between `skip().limit()` and `limit().skip()`?
12. How does encounter order affect `limit()`?
13. How do ordered and unordered Streams differ?
14. What are the performance implications of `distinct()` in a parallel Stream?
15. Why can sorting before limiting be expensive?
16. How would you implement top-N processing using Streams?
17. When would you avoid Stream-based pagination?

---

## SDE-3

1. Explain why `sorted()` requires state across elements.
2. How does `sorted()` affect parallel Stream execution?
3. How does `distinct()` coordinate duplicate detection in parallel processing?
4. Why can ordered parallel Streams reduce scalability?
5. How does `limit()` behave differently for ordered and unordered parallel Streams?
6. What are the memory implications of `distinct()` on a very large Stream?
7. How would you optimize a top-N query over millions of elements?
8. Why might a database `ORDER BY ... LIMIT` be preferable to Stream sorting?
9. Why is Stream `skip()` a poor substitute for database pagination at large offsets?
10. What is the difference between offset pagination and cursor/keyset pagination?
11. How would you reason about `distinct().sorted().limit(N)` performance?
12. When could `sorted().distinct()` be preferable to `distinct().sorted()`?
13. How does encounter order affect the correctness of `limit()` and `skip()`?
14. When can `unordered()` improve parallel Stream performance?
15. How would you benchmark different operation orderings?
16. How would you implement an efficient top-K algorithm without fully sorting the dataset?
17. What architectural boundary should exist between database filtering and application-level Stream processing?

---

# 47. Quick Revision

```text
SORTED / DISTINCT / LIMIT / SKIP
│
├── sorted()
│   ├── Intermediate
│   ├── Stateful
│   ├── Natural ordering or Comparator
│   └── Typical comparison sort: O(N log N)
│
├── distinct()
│   ├── Intermediate
│   ├── Stateful
│   ├── Uses equality semantics
│   └── Tracks previously seen elements
│
├── limit(N)
│   ├── Intermediate
│   ├── Short-circuiting
│   └── Keeps at most N elements
│
└── skip(N)
    ├── Intermediate
    └── Discards first N elements
```

Common pipelines:

```text
Top N
    sorted()
       ↓
    limit(N)

Unique values
    distinct()

Unique sorted values
    distinct()
       ↓
    sorted()

Pagination
    skip(offset)
       ↓
    limit(pageSize)
```

---

# 48. Key Takeaways

1. **`sorted()` orders Stream elements.**
2. **`sorted()` can use natural ordering or a custom Comparator.**
3. **`sorted()` is a stateful intermediate operation.**
4. **Typical comparison-based sorting costs O(N log N).**
5. **`distinct()` removes duplicate elements.**
6. **`distinct()` relies on equality semantics, including `equals()` and `hashCode()`.**
7. **`distinct()` is stateful because previously seen elements must be tracked.**
8. **`limit(N)` keeps at most N elements.**
9. **`limit()` is short-circuiting and can terminate processing early.**
10. **`skip(N)` discards the first N elements.**
11. **`skip()` and `limit()` are commonly combined for in-memory pagination.**
12. **Operation ordering can have significant performance implications.**
13. **Filtering or deduplicating before expensive operations can reduce work when semantics allow it.**
14. **Stream pagination should not be treated as a replacement for database pagination.**
15. **For very large datasets, database-side filtering, ordering, limiting, and keyset pagination are often architecturally superior.**
16. **Ordered parallel Streams can require additional coordination for operations such as `distinct()` and `limit()`.**

---

# 49. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [18 - Stream Operations](18-Stream-Operations.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [20 - Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [21 - FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [23 - Match and Find Operations](23-Match-and-Find-Operations.md)
* [24 - Collect and Collectors](24-Collect-and-Collectors.md)
* [27 - Primitive Streams](27-Primitive-Streams.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

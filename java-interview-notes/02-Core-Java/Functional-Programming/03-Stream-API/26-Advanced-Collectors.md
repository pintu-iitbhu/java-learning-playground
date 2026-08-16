# Advanced Collectors

Advanced collectors allow the Java Stream API to perform complex aggregation, transformation, grouping, partitioning, and result-processing operations.

They build on the basic `Collectors` covered earlier and become especially important when working with:

* Nested grouping
* Downstream collectors
* `mapping()`
* `filtering()`
* `flatMapping()`
* `collectingAndThen()`
* `maxBy()` and `minBy()`
* `reducing()`
* Custom result transformations
* Custom collectors
* Parallel stream collection
* Collector characteristics
* Concurrent collectors

Understanding these concepts is important for **SDE-2 and SDE-3 interviews**, especially when an interviewer asks you to design or optimize a non-trivial stream aggregation.

---

# 1. Overview

Basic collectors answer simple questions:

```java
Collectors.toList()
Collectors.toSet()
Collectors.toMap()
Collectors.counting()
```

Advanced collectors allow us to compose multiple operations:

```text
Stream
  ↓
Group
  ↓
Filter
  ↓
Transform
  ↓
Aggregate
  ↓
Transform final result
```

For example:

```java
Map<String, String> highestPaidEmployeeByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingLong(
                                                Employee::getSalary
                                        )
                                ),
                                Optional::orElseThrow
                        )
                ));
```

This combines:

```text
groupingBy()
    ↓
maxBy()
    ↓
collectingAndThen()
```

---

# 2. Why Advanced Collectors Exist

Without collectors, complex aggregation often requires multiple loops and temporary data structures.

For example:

```java
Map<String, List<Employee>> employeesByDepartment = new HashMap<>();

for (Employee employee : employees) {
    employeesByDepartment
            .computeIfAbsent(
                    employee.getDepartment(),
                    key -> new ArrayList<>()
            )
            .add(employee);
}
```

Then another loop might be required to find the highest-paid employee in every department.

With collectors:

```java
Map<String, Optional<Employee>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.maxBy(
                                Comparator.comparingLong(
                                        Employee::getSalary
                                )
                        )
                ));
```

The aggregation logic is expressed as a single declarative pipeline.

---

# 3. Downstream Collectors

A downstream collector is a collector passed to another collector.

Example:

```java
Collectors.groupingBy(
        Employee::getDepartment,
        Collectors.counting()
)
```

Here:

```text
groupingBy()
    ↓
creates groups

counting()
    ↓
aggregates elements inside each group
```

Conceptually:

```text
Employees
    ↓
Group by department
    ↓
Count employees in each department
    ↓
Map<Department, Long>
```

---

# 4. Common Downstream Collectors

Frequently used downstream collectors include:

```java
counting()
mapping()
filtering()
flatMapping()
summingInt()
summingLong()
summingDouble()
averagingInt()
averagingLong()
averagingDouble()
summarizingInt()
summarizingLong()
summarizingDouble()
maxBy()
minBy()
reducing()
collectingAndThen()
```

These can be composed with:

```java
groupingBy()
partitioningBy()
```

---

# 5. `mapping()`

`mapping()` transforms elements before passing them to another collector.

Syntax:

```java
Collectors.mapping(
        mapper,
        downstream
)
```

Example:

```java
Map<String, List<String>> namesByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.mapping(
                                Employee::getName,
                                Collectors.toList()
                        )
                ));
```

Conceptually:

```text
Employee
   ↓
group by department
   ↓
Employee → name
   ↓
collect names
```

---

# 6. `mapping()` vs Stream `map()`

These are related but operate at different levels.

### Stream `map()`

Transforms elements before collection:

```java
Map<String, List<String>> result =
        employees.stream()
                .map(Employee::getName)
                .collect(Collectors.groupingBy(
                        name -> name
                ));
```

### Collector `mapping()`

Transforms elements **inside each group**:

```java
Map<String, List<String>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.mapping(
                                Employee::getName,
                                Collectors.toList()
                        )
                ));
```

The second approach preserves the grouping classification while changing what is stored inside each group.

---

# 7. `filtering()`

`filtering()` allows filtering to happen inside a downstream collector.

Example:

```java
Map<String, List<Employee>> activeEmployeesByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.filtering(
                                Employee::isActive,
                                Collectors.toList()
                        )
                ));
```

Conceptually:

```text
Employees
    ↓
Group by department
    ↓
Filter active employees within each group
    ↓
Collect into List
```

---

# 8. `filter()` vs `filtering()`

This distinction is important.

### Stream filter

```java
employees.stream()
        .filter(Employee::isActive)
        .collect(Collectors.groupingBy(
                Employee::getDepartment
        ));
```

The filter happens **before grouping**.

### Collector filtering

```java
employees.stream()
        .collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.filtering(
                        Employee::isActive,
                        Collectors.toList()
                )
        ));
```

The filtering happens **inside each group**.

This can produce different results when some groups have no matching elements.

---

# 9. `flatMapping()`

`flatMapping()` is useful when every element can produce multiple values.

Example:

```java
class Employee {
    String department;
    List<String> skills;
}
```

Suppose we want:

```text
Department → all unique skills
```

Use:

```java
Map<String, Set<String>> skillsByDepartment =
        employees.stream()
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
List<Skill>
    ↓
Flatten
    ↓
Set<Skill>
```

---

# 10. `flatMapping()` vs `mapping()`

Suppose:

```text
Employee1 → [Java, AWS]
Employee2 → [Java, Kafka]
```

Using `mapping()`:

```text
[
    [Java, AWS],
    [Java, Kafka]
]
```

Using `flatMapping()`:

```text
[
    Java,
    AWS,
    Java,
    Kafka
]
```

Then `toSet()` can produce:

```text
[Java, AWS, Kafka]
```

So:

```text
mapping()
    → one output value per input

flatMapping()
    → zero or more output values per input
```

---

# 11. `collectingAndThen()`

`collectingAndThen()` applies a final transformation after another collector completes.

Syntax:

```java
Collectors.collectingAndThen(
        downstream,
        finisher
)
```

Example:

```java
List<String> names =
        employees.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.mapping(
                                Employee::getName,
                                Collectors.toList()
                        ),
                        Collections::unmodifiableList
                ));
```

Conceptually:

```text
Stream
  ↓
mapping()
  ↓
toList()
  ↓
finisher
  ↓
unmodifiable List
```

---

# 12. `collectingAndThen()` with `groupingBy()`

A common advanced pattern is:

```java
Map<String, Employee> highestPaidByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingLong(
                                                Employee::getSalary
                                        )
                                ),
                                Optional::orElseThrow
                        )
                ));
```

The pipeline is:

```text
Employees
    ↓
group by department
    ↓
find max salary
    ↓
Optional<Employee>
    ↓
unwrap Optional
    ↓
Employee
```

Final result:

```text
Map<Department, Employee>
```

---

# 13. `maxBy()`

`maxBy()` finds the maximum element according to a comparator.

Example:

```java
Optional<Employee> highestPaid =
        employees.stream()
                .collect(Collectors.maxBy(
                        Comparator.comparingLong(
                                Employee::getSalary
                        )
                ));
```

Result:

```text
Optional<Employee>
```

---

# 14. `minBy()`

Similarly:

```java
Optional<Employee> lowestPaid =
        employees.stream()
                .collect(Collectors.minBy(
                        Comparator.comparingLong(
                                Employee::getSalary
                        )
                ));
```

---

# 15. `maxBy()` with `groupingBy()`

Find the highest-paid employee in each department:

```java
Map<String, Optional<Employee>> highestPaidByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.maxBy(
                                Comparator.comparingLong(
                                        Employee::getSalary
                                )
                        )
                ));
```

Result:

```text
Engineering → Optional<Employee>
Finance     → Optional<Employee>
HR          → Optional<Employee>
```

---

# 16. Removing Optional with `collectingAndThen()`

If you know each group must contain at least one employee:

```java
Map<String, Employee> highestPaidByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingLong(
                                                Employee::getSalary
                                        )
                                ),
                                Optional::orElseThrow
                        )
                ));
```

This converts:

```text
Optional<Employee>
```

into:

```text
Employee
```

---

# 17. `reducing()`

`Collectors.reducing()` allows reduction to be used as a collector.

Basic form:

```java
Collectors.reducing(BinaryOperator<T>)
```

Example:

```java
Optional<Integer> result =
        numbers.stream()
                .collect(Collectors.reducing(
                        Integer::sum
                ));
```

---

# 18. `reducing()` with Identity

Another form accepts an identity:

```java
Collectors.reducing(
        identity,
        mapper,
        BinaryOperator
)
```

Example:

```java
int total =
        employees.stream()
                .collect(Collectors.reducing(
                        0,
                        Employee::getSalary,
                        Integer::sum
                ));
```

Conceptually:

```text
Employee
   ↓
salary
   ↓
sum
```

---

# 19. `reducing()` with `groupingBy()`

One of the more advanced patterns is:

```java
Map<String, Integer> salaryByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.reducing(
                                0,
                                Employee::getSalary,
                                Integer::sum
                        )
                ));
```

Result:

```text
Engineering → 5000000
Finance     → 2000000
HR          → 1000000
```

However, when a specialized collector exists, prefer it.

For example:

```java
Collectors.summingInt(...)
Collectors.summingLong(...)
```

are generally clearer for summation.

---

# 20. When Should `reducing()` Be Used?

Use `reducing()` when the aggregation cannot be expressed cleanly with a specialized collector.

For example:

```text
counting()
summingInt()
averagingDouble()
maxBy()
minBy()
```

are clearer when applicable.

Use:

```java
Collectors.reducing(...)
```

when you need a custom reduction operation that does not map naturally to those predefined collectors.

---

# 21. Advanced Grouping Example

Suppose:

```java
class Transaction {
    String type;
    long amount;
    boolean successful;
}
```

Requirement:

> For each transaction type, calculate the total successful transaction amount.

One approach:

```java
Map<String, Long> result =
        transactions.stream()
                .filter(Transaction::isSuccessful)
                .collect(Collectors.groupingBy(
                        Transaction::getType,
                        Collectors.summingLong(
                                Transaction::getAmount
                        )
                ));
```

This is generally preferable to manually implementing reduction logic.

---

# 22. Advanced Partitioning Example

Suppose we want:

```text
successful → total amount
failed     → total amount
```

Use:

```java
Map<Boolean, Long> result =
        transactions.stream()
                .collect(Collectors.partitioningBy(
                        Transaction::isSuccessful,
                        Collectors.summingLong(
                                Transaction::getAmount
                        )
                ));
```

Result:

```text
true  → successful amount
false → failed amount
```

---

# 23. Nested Downstream Collectors

Collectors can be nested multiple levels deep.

Example:

```java
Map<String, Map<String, Long>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.groupingBy(
                                Employee::getLocation,
                                Collectors.counting()
                        )
                ));
```

Pipeline:

```text
Employees
    ↓
Department
    ↓
Location
    ↓
Count
```

Result:

```text
Engineering
    Bangalore → 10
    Mumbai    → 5

Finance
    Delhi     → 7
```

---

# 24. Nested `groupingBy()` with `mapping()`

Suppose we want:

```text
Department
    ↓
Location
    ↓
Employee Names
```

Use:

```java
Map<String, Map<String, List<String>>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.groupingBy(
                                Employee::getLocation,
                                Collectors.mapping(
                                        Employee::getName,
                                        Collectors.toList()
                                )
                        )
                ));
```

This is an example of composing multiple downstream collectors.

---

# 25. `teeing()`

Modern Java provides `Collectors.teeing()` for combining the results of two collectors.

Conceptually:

```text
                Stream
                  ↓
             ┌────┴────┐
             ↓         ↓
        Collector A  Collector B
             ↓         ↓
          Result A   Result B
             └────┬────┘
                  ↓
             Merger Function
                  ↓
              Final Result
```

Example:

```java
record Statistics(long count, double average) {}
```

```java
Statistics stats =
        numbers.stream()
                .collect(Collectors.teeing(
                        Collectors.counting(),
                        Collectors.averagingInt(Integer::intValue),
                        Statistics::new
                ));
```

Result:

```text
count
average
```

in one collection operation.

---

# 26. Why `teeing()` Is Useful

Suppose you need:

```text
Minimum
Maximum
```

You could calculate them separately:

```java
Optional<Integer> min =
        numbers.stream().min(Integer::compareTo);

Optional<Integer> max =
        numbers.stream().max(Integer::compareTo);
```

Or combine two collectors:

```java
record Range(int min, int max) {}
```

```java
Range range =
        numbers.stream()
                .collect(Collectors.teeing(
                        Collectors.minBy(Integer::compareTo),
                        Collectors.maxBy(Integer::compareTo),
                        (min, max) -> new Range(
                                min.orElseThrow(),
                                max.orElseThrow()
                        )
                ));
```

This allows multiple aggregations to be performed within one collection pipeline.

---

# 27. `teeing()` vs Multiple Stream Traversals

Without `teeing()`:

```java
long count = numbers.stream().count();

double average = numbers.stream()
        .mapToInt(Integer::intValue)
        .average()
        .orElse(0);
```

This requires two traversals.

With `teeing()`:

```java
Statistics stats =
        numbers.stream()
                .collect(Collectors.teeing(
                        Collectors.counting(),
                        Collectors.averagingInt(
                                Integer::intValue
                        ),
                        Statistics::new
                ));
```

The conceptual model is a single collection operation producing multiple results.

---

# 28. `teeing()` with Grouping

Collectors can be composed even further.

Suppose we want:

```text
Department
    ↓
Count + Average Salary
```

Define:

```java
record DepartmentStats(
        long count,
        double averageSalary
) {}
```

Then:

```java
Map<String, DepartmentStats> statsByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.averagingLong(
                                        Employee::getSalary
                                ),
                                DepartmentStats::new
                        )
                ));
```

This produces:

```text
Engineering → DepartmentStats(...)
Finance     → DepartmentStats(...)
HR          → DepartmentStats(...)
```

This is a strong example of advanced collector composition.

---

# 29. `toUnmodifiableList()`

Java provides collectors for unmodifiable collections.

```java
List<String> names =
        users.stream()
                .map(User::getName)
                .collect(Collectors.toUnmodifiableList());
```

Similarly:

```java
Collectors.toUnmodifiableSet()
Collectors.toUnmodifiableMap()
```

These are useful when the resulting collection should not be modified.

---

# 30. `toUnmodifiableMap()`

Example:

```java
Map<Integer, String> usersById =
        users.stream()
                .collect(Collectors.toUnmodifiableMap(
                        User::getId,
                        User::getName
                ));
```

Duplicate keys still need to be handled appropriately.

For duplicate keys:

```java
Map<Integer, String> usersById =
        users.stream()
                .collect(Collectors.toUnmodifiableMap(
                        User::getId,
                        User::getName,
                        (existing, replacement) -> existing
                ));
```

---

# 31. `toConcurrentMap()`

For concurrent map collection:

```java
ConcurrentMap<Integer, User> usersById =
        users.stream()
                .collect(Collectors.toConcurrentMap(
                        User::getId,
                        user -> user
                ));
```

As with `toMap()`, duplicate keys must be handled when possible.

```java
Collectors.toConcurrentMap(
        keyMapper,
        valueMapper,
        mergeFunction
)
```

---

# 32. Custom Collector

When predefined collectors are insufficient, you can implement your own `Collector`.

The interface is:

```java
Collector<T, A, R>
```

where:

```text
T → input element
A → mutable accumulation type
R → final result
```

The collector provides:

```java
supplier()
accumulator()
combiner()
finisher()
characteristics()
```

---

# 33. Custom Collector Example

Suppose we want to collect integers into a sorted `TreeSet`.

```java
Collector<Integer, TreeSet<Integer>, TreeSet<Integer>> sortedSetCollector =
        Collector.of(
                TreeSet::new,
                TreeSet::add,
                (left, right) -> {
                    left.addAll(right);
                    return left;
                }
        );
```

Usage:

```java
TreeSet<Integer> result =
        numbers.stream()
                .collect(sortedSetCollector);
```

Result:

```text
[1, 2, 3, 4, 5]
```

---

# 34. `Collector.of()`

For custom collectors, `Collector.of()` can simplify creation.

Example:

```java
Collector<String, StringBuilder, String> collector =
        Collector.of(
                StringBuilder::new,
                StringBuilder::append,
                StringBuilder::append,
                StringBuilder::toString
        );
```

Usage:

```java
String result =
        names.stream()
                .collect(collector);
```

---

# 35. Collector Lifecycle

A collector can be understood through four stages:

```text
1. Supplier
       ↓
2. Accumulator
       ↓
3. Combiner
       ↓
4. Finisher
```

Example for a list collector:

```text
Supplier
    → new ArrayList<>()

Accumulator
    → list.add(element)

Combiner
    → left.addAll(right)

Finisher
    → return list
```

For a parallel stream:

```text
              Stream
                 ↓
        ┌────────┴────────┐
        ↓                 ↓
    Partial A          Partial B
        ↓                 ↓
    Accumulate         Accumulate
        └────────┬────────┘
                 ↓
              Combine
                 ↓
              Finish
```

---

# 36. Collector Characteristics

Collectors can declare characteristics.

Important characteristics:

```java
Collector.Characteristics.CONCURRENT
Collector.Characteristics.UNORDERED
Collector.Characteristics.IDENTITY_FINISH
```

---

## `CONCURRENT`

Indicates that the collector supports concurrent accumulation under the conditions defined by the collector.

This can be relevant for parallel streams.

---

## `UNORDERED`

Indicates that the collector does not require encounter order to be preserved.

---

## `IDENTITY_FINISH`

Indicates that the accumulation type can be directly treated as the final result type.

For example:

```text
A == R
```

conceptually.

---

# 37. Custom Collector and Parallel Streams

A custom collector must be designed carefully if it is expected to work correctly with parallel streams.

The combiner must correctly merge partial results.

For example:

```java
(left, right) -> {
    left.addAll(right);
    return left;
}
```

If the combiner is incorrect, the result can be:

* Incorrect
* Non-deterministic
* Order-dependent
* Unsafe under parallel execution

---

# 38. Associativity and Reduction

Parallel reduction requires the aggregation operation to behave correctly when partial results are combined.

For an operation `f`, we generally need associative behavior:

```text
f(f(a, b), c)
=
f(a, f(b, c))
```

Addition is associative:

```text
(1 + 2) + 3
=
1 + (2 + 3)
```

Subtraction is not:

```text
(10 - 5) - 2 = 3

10 - (5 - 2) = 7
```

This is why arbitrary reduction logic can become problematic in parallel streams.

---

# 39. Side Effects and Advanced Collectors

Avoid external mutable state:

```java
List<String> result = new ArrayList<>();

employees.stream()
        .collect(Collectors.groupingBy(
                Employee::getDepartment,
                Collectors.mapping(
                        employee -> {
                            result.add(employee.getName());
                            return employee.getName();
                        },
                        Collectors.toList()
                )
        ));
```

The collector itself should manage its accumulation state.

Prefer:

```java
Map<String, List<String>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.mapping(
                                Employee::getName,
                                Collectors.toList()
                        )
                ));
```

---

# 40. Collector Composition

One of the most important advanced concepts is that collectors can be composed.

For example:

```java
groupingBy(
    classifier,
    mapping(
        mapper,
        collectingAndThen(
            downstream,
            finisher
        )
    )
)
```

This may look complicated, but conceptually:

```text
Group
  ↓
Transform
  ↓
Collect
  ↓
Transform final result
```

When collector nesting becomes too difficult to read, consider whether a normal loop or dedicated method would be clearer.

---

# 41. Advanced Example: Top Employee per Department

Requirement:

> Find the highest-paid employee in each department and return only the employee object.

```java
Map<String, Employee> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingLong(
                                                Employee::getSalary
                                        )
                                ),
                                Optional::orElseThrow
                        )
                ));
```

Pipeline:

```text
Employee
   ↓
Group by department
   ↓
Find max salary
   ↓
Optional<Employee>
   ↓
Unwrap
   ↓
Employee
```

This is a classic advanced collector problem.

---

# 42. Advanced Example: Department Statistics

Requirement:

> For every department calculate count, total salary, and average salary.

Define:

```java
record DepartmentStats(
        long count,
        long totalSalary,
        double averageSalary
) {}
```

One possible implementation:

```java
Map<String, DepartmentStats> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    long count = list.size();

                                    long totalSalary = list.stream()
                                            .mapToLong(
                                                    Employee::getSalary
                                            )
                                            .sum();

                                    double averageSalary =
                                            list.stream()
                                                    .mapToLong(
                                                            Employee::getSalary
                                                    )
                                                    .average()
                                                    .orElse(0);

                                    return new DepartmentStats(
                                            count,
                                            totalSalary,
                                            averageSalary
                                    );
                                }
                        )
                ));
```

This works, but it performs additional processing over each collected list.

A more sophisticated collector design can accumulate all required statistics in one pass.

---

# 43. Prefer Purpose-Built Collectors Where Possible

Instead of manually calculating:

```text
count
sum
average
min
max
```

use:

```java
Collectors.summarizingLong(...)
```

Example:

```java
Map<String, LongSummaryStatistics> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.summarizingLong(
                                Employee::getSalary
                        )
                ));
```

This is simpler and avoids unnecessary complexity.

---

# 44. When Not to Use Advanced Collectors

Advanced collectors are powerful, but they can become difficult to understand.

Avoid extremely nested expressions such as:

```java
stream.collect(
    groupingBy(
        ...,
        mapping(
            ...,
            filtering(
                ...,
                collectingAndThen(
                    ...,
                    ...
                )
            )
        )
    )
);
```

when the code becomes harder to understand than an imperative implementation.

A good engineering principle is:

> Use streams and collectors when they improve clarity, not merely because they can express the operation.

---

# 45. Readability vs Cleverness

Compare:

```java
Map<String, Employee> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingLong(
                                                Employee::getSalary
                                        )
                                ),
                                Optional::orElseThrow
                        )
                ));
```

with an explicit method:

```java
Map<String, Employee> highestPaidByDepartment(
        List<Employee> employees
) {
    // clear imperative implementation
}
```

For simple aggregation, collectors are excellent.

For highly complex business rules, a dedicated method may be easier to maintain.

---

# 46. Performance Considerations

Advanced collector composition can introduce:

* Additional object allocation
* Intermediate containers
* Additional traversals
* Hash-map operations
* List creation
* Boxing
* Parallel merge overhead

For example:

```java
groupingBy(..., toList())
```

materializes all grouped objects.

Whereas:

```java
groupingBy(..., counting())
```

only stores aggregate counts.

Therefore:

> Choose the smallest result representation that satisfies the requirement.

---

# 47. Memory Optimization

Instead of:

```java
Map<String, List<Transaction>> transactionsByType =
        transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getType
                ));
```

if the requirement is only:

```text
total amount by type
```

use:

```java
Map<String, Long> amountByType =
        transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getType,
                        Collectors.summingLong(
                                Transaction::getAmount
                        )
                ));
```

This can dramatically reduce memory usage for large datasets.

---

# 48. Parallel Collector Considerations

Parallel streams introduce:

```text
Partitioning
    ↓
Partial accumulation
    ↓
Combining
    ↓
Finalization
```

Advanced collectors must therefore be designed with:

* Associativity
* Thread-safety requirements
* Combiner correctness
* Ordering requirements
* Collector characteristics
* Allocation overhead

in mind.

---

# 49. Common Mistakes

## Mistake 1: Overusing nested collectors

Deeply nested collectors can become unreadable.

---

## Mistake 2: Using `reducing()` when a specialized collector exists

Prefer:

```java
summingLong()
```

over manually implementing:

```java
reducing()
```

for simple sums.

---

## Mistake 3: Materializing unnecessary lists

Avoid:

```java
groupingBy(..., toList())
```

when only an aggregate is required.

---

## Mistake 4: Ignoring duplicate keys

Collectors such as:

```java
toMap()
toUnmodifiableMap()
toConcurrentMap()
```

require careful duplicate-key handling.

---

## Mistake 5: Incorrect custom combiner

A wrong combiner can produce incorrect results during parallel collection.

---

## Mistake 6: Using external mutable state

Avoid modifying external collections from inside collector functions.

---

## Mistake 7: Assuming parallel execution improves performance

Always consider:

```text
Work size
Operation cost
Splitting overhead
Combining cost
Contention
Ordering
```

---

# 50. Real-World Example: Payment Analytics

Suppose we have:

```java
record Transaction(
        String type,
        long amount,
        boolean successful
) {}
```

Requirement:

> Calculate successful transaction amount by transaction type.

```java
Map<String, Long> successfulAmountByType =
        transactions.stream()
                .filter(Transaction::successful)
                .collect(Collectors.groupingBy(
                        Transaction::type,
                        Collectors.summingLong(
                                Transaction::amount
                        )
                ));
```

For successful and failed totals:

```java
Map<Boolean, Long> amountByStatus =
        transactions.stream()
                .collect(Collectors.partitioningBy(
                        Transaction::successful,
                        Collectors.summingLong(
                                Transaction::amount
                        )
                ));
```

---

# 51. Real-World Example: Product Analytics

Suppose products contain:

```text
category
price
rating
```

We want:

```text
Category
    ↓
Count
Average Price
Average Rating
```

A `teeing()` collector can combine two or more aggregations.

For example:

```java
record CategoryStats(
        long count,
        double averagePrice
) {}
```

```java
Map<String, CategoryStats> result =
        products.stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.averagingDouble(
                                        Product::getPrice
                                ),
                                CategoryStats::new
                        )
                ));
```

This demonstrates collector composition in a real analytics scenario.

---

# 52. Interview Questions

## SDE-1

### Q1. What is a downstream collector?

A collector used inside another collector to perform additional processing on elements within each group.

### Q2. What does `mapping()` do?

It transforms elements before passing them to another collector.

### Q3. What does `collectingAndThen()` do?

It applies a final transformation after another collector finishes.

### Q4. What does `maxBy()` return?

An `Optional<T>` containing the maximum element according to the comparator.

### Q5. What is `partitioningBy()`?

It partitions elements into two groups based on a boolean predicate.

---

# 53. SDE-2 Interview Questions

### Q1. Explain this:

```java
Collectors.groupingBy(
    Employee::getDepartment,
    Collectors.counting()
)
```

It groups employees by department and counts the employees in each group.

### Q2. Difference between `mapping()` and `map()`?

`map()` is a Stream intermediate operation, while `mapping()` is a collector used to transform elements within a downstream collection operation.

### Q3. Difference between `flatMapping()` and `mapping()`?

`mapping()` produces one mapped result per input element, while `flatMapping()` can produce multiple values and flatten them into the downstream collector.

### Q4. Why use `collectingAndThen()`?

To transform the result produced by another collector.

### Q5. Why does `maxBy()` return Optional?

Because the collector may receive no elements.

### Q6. When should `reducing()` be used?

When a custom reduction is required and a more specialized collector does not express the operation clearly.

### Q7. What is `teeing()`?

It combines the results of two collectors using a merger function.

---

# 54. SDE-3 Interview Questions

### Q1. Explain how a custom Collector works.

A custom collector defines:

```text
Supplier
Accumulator
Combiner
Finisher
Characteristics
```

The supplier creates accumulation state, the accumulator processes elements, the combiner merges partial states, and the finisher produces the final result.

### Q2. Why is the combiner critical in parallel streams?

Parallel execution can create multiple independent accumulation containers. The combiner must merge those containers correctly.

### Q3. What properties should a reduction operation have for safe parallel execution?

The aggregation should generally have associative semantics, and the collector's accumulation/combination behavior must correctly support independent partial results.

### Q4. Why can deeply nested collectors be a code smell?

Because abstraction complexity can exceed the benefit of the Stream API, making the business logic harder to read, debug, test, and maintain.

### Q5. How would you optimize a collector pipeline for a large dataset?

Consider:

* Avoiding unnecessary materialization
* Using primitive streams where appropriate
* Choosing appropriate result structures
* Reducing intermediate allocations
* Using specialized collectors
* Avoiding unnecessary traversals
* Considering parallel execution only when justified
* Benchmarking realistic workloads

### Q6. When would you implement a custom Collector?

When the required accumulation behavior cannot be expressed cleanly using existing collectors and the custom collector provides a meaningful, reusable abstraction.

---

# 55. Common Interview Traps

### Trap 1

```java
Collectors.groupingBy(
    Employee::getDepartment,
    Collectors.maxBy(...)
)
```

Question:

> Does this return `Map<String, Employee>`?

No.

It returns:

```java
Map<String, Optional<Employee>>
```

unless `collectingAndThen()` is used to unwrap the `Optional`.

---

### Trap 2

Question:

> Is `flatMapping()` the same as `flatMap()`?

No.

```text
flatMap()
    → Stream intermediate operation

flatMapping()
    → Collector / downstream collector operation
```

---

### Trap 3

Question:

> Is `reducing()` always better than `summingLong()`?

No.

Prefer specialized collectors when they express the requirement directly.

---

### Trap 4

Question:

> Does `teeing()` automatically make the pipeline faster?

Not necessarily.

It provides a way to combine collector results, but actual performance depends on the collectors and workload.

---

### Trap 5

Question:

> Can any custom collector safely run in parallel?

No.

The collector must have correct accumulation and combination semantics for parallel execution.

---

# 56. Quick Revision

```text
Advanced Collectors
        │
        ├── mapping()
        │
        ├── filtering()
        │
        ├── flatMapping()
        │
        ├── collectingAndThen()
        │
        ├── maxBy()
        │
        ├── minBy()
        │
        ├── reducing()
        │
        ├── teeing()
        │
        ├── toUnmodifiableList()
        │
        ├── toUnmodifiableSet()
        │
        ├── toUnmodifiableMap()
        │
        ├── toConcurrentMap()
        │
        └── Custom Collector
```

---

## Collector Composition

```text
groupingBy()
    ↓
downstream collector
    ↓
aggregate
    ↓
optional final transformation
```

Example:

```java
Map<String, Employee> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingLong(
                                                Employee::getSalary
                                        )
                                ),
                                Optional::orElseThrow
                        )
                ));
```

---

## Collector Lifecycle

```text
Supplier
   ↓
Accumulator
   ↓
Combiner
   ↓
Finisher
```

Parallel execution:

```text
             Stream
                ↓
       ┌────────┴────────┐
       ↓                 ↓
   Partial A         Partial B
       ↓                 ↓
   Accumulate        Accumulate
       └────────┬────────┘
                ↓
             Combine
                ↓
             Finish
```

---

# 57. Key Takeaways

1. Advanced collectors are built by composing existing collectors.
2. Downstream collectors allow aggregation within groups.
3. `mapping()` transforms values inside a collector.
4. `filtering()` filters values inside a collector.
5. `flatMapping()` transforms and flattens nested values.
6. `collectingAndThen()` applies a final transformation.
7. `maxBy()` and `minBy()` perform grouped maximum/minimum operations.
8. `reducing()` provides flexible custom reduction.
9. `teeing()` combines the results of two collectors.
10. `toUnmodifiable*()` collectors are useful when immutable results are required.
11. `toConcurrentMap()` provides concurrent map collection semantics.
12. Custom collectors provide complete control over accumulation.
13. Custom collectors require careful design of supplier, accumulator, combiner, and finisher.
14. Parallel collection depends heavily on correct combination semantics.
15. Associativity is important for reductions that may execute in parallel.
16. Advanced collectors should improve clarity rather than create unnecessarily complex expressions.
17. Avoid materializing full lists when only aggregate information is required.
18. For SDE-2, understand collector composition and downstream collectors.
19. For SDE-3, understand collector internals, parallel reduction, memory, concurrency, and performance trade-offs.

---

# 58. Related Topics

* [Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [Stream Operations](18-Stream-Operations.md)
* [Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [Collect and Collectors](24-Collect-and-Collectors.md)
* [Grouping and Partitioning](25-Grouping-and-Partitioning.md)
* [Primitive Streams](27-Primitive-Streams.md)
* [Stream Laziness](28-Stream-Laziness.md)
* [Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [Parallel Streams](31-Parallel-Streams.md)
* [Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

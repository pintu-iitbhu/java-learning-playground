# Grouping and Partitioning

`groupingBy()` and `partitioningBy()` are powerful collectors provided by the Java Stream API for organizing stream elements into groups.

They are commonly used for:

* Categorizing objects by a property
* Counting elements per category
* Calculating sums or averages per category
* Building nested group structures
* Splitting data into two groups
* Performing multi-level aggregation

These operations are particularly important for **SDE-2 and SDE-3 interviews** because they combine Stream API, collectors, generics, functional interfaces, and data aggregation.

---

# 1. Overview

The two primary operations are:

```java
Collectors.groupingBy(...)
Collectors.partitioningBy(...)
```

Conceptually:

```text
groupingBy()
    ↓
Multiple groups based on a key

partitioningBy()
    ↓
Exactly two logical groups: true / false
```

Example:

```java
Map<String, List<User>> usersByCity =
        users.stream()
                .collect(Collectors.groupingBy(User::getCity));
```

And:

```java
Map<Boolean, List<User>> usersByStatus =
        users.stream()
                .collect(Collectors.partitioningBy(User::isActive));
```

---

# 2. Why Do Grouping and Partitioning Exist?

Suppose we have:

```java
List<User> users;
```

and want to answer:

> How many users belong to each city?

An imperative implementation might look like:

```java
Map<String, List<User>> usersByCity = new HashMap<>();

for (User user : users) {
    usersByCity
            .computeIfAbsent(user.getCity(), key -> new ArrayList<>())
            .add(user);
}
```

Using Stream API:

```java
Map<String, List<User>> usersByCity =
        users.stream()
                .collect(Collectors.groupingBy(User::getCity));
```

The Stream API expresses the intent directly:

```text
Users
  ↓
Group by city
  ↓
Map<City, List<User>>
```

---

# 3. `groupingBy()`

`groupingBy()` groups stream elements according to a classification function.

Basic form:

```java
Collectors.groupingBy(classifier)
```

Example:

```java
Map<String, List<User>> usersByCity =
        users.stream()
                .collect(Collectors.groupingBy(User::getCity));
```

Here:

```text
Input:
User

Classifier:
User → City

Result:
Map<City, List<User>>
```

---

# 4. Understanding the Classifier

The function passed to `groupingBy()` is called the **classifier**.

Example:

```java
User::getCity
```

The classifier determines which group an element belongs to.

For:

```text
User1 → Bangalore
User2 → Mumbai
User3 → Bangalore
User4 → Delhi
```

the grouping operation produces:

```text
Bangalore → [User1, User3]
Mumbai    → [User2]
Delhi     → [User4]
```

---

# 5. Basic Example

Consider:

```java
class Employee {
    private String name;
    private String department;

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }
}
```

Group employees by department:

```java
Map<String, List<Employee>> employeesByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment
                ));
```

Result:

```text
Engineering → [Employee1, Employee2]
Finance     → [Employee3]
HR          → [Employee4, Employee5]
```

---

# 6. `groupingBy()` Return Type

The basic form produces:

```java
Map<K, List<T>>
```

where:

```text
T = stream element type
K = classification key
```

For example:

```java
Map<String, List<Employee>>
```

means:

```text
Key:
String → department

Value:
List<Employee> → employees in that department
```

---

# 7. Grouping with Counting

Often we don't need the actual objects.

Suppose we want:

```text
Department → Number of employees
```

Use a downstream collector:

```java
Map<String, Long> employeeCountByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.counting()
                ));
```

Result:

```text
Engineering → 20
Finance     → 8
HR          → 5
```

Conceptually:

```text
Employees
    ↓
groupingBy(department)
    ↓
counting()
    ↓
Map<Department, Count>
```

---

# 8. Grouping with `mapping()`

Suppose we want:

```text
Department → Employee Names
```

instead of:

```text
Department → Employee Objects
```

Use:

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

Result:

```text
Engineering → ["Pintu", "Rahul"]
Finance     → ["Amit", "Raj"]
```

---

# 9. Grouping with `toSet()`

If duplicate values should be removed:

```java
Map<String, Set<String>> skillsByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.mapping(
                                Employee::getSkill,
                                Collectors.toSet()
                        )
                ));
```

Result:

```text
Engineering → [Java, Go, AWS]
Finance     → [Excel, SQL]
```

---

# 10. Grouping with Summation

Suppose each employee has a salary:

```java
class Employee {
    private String department;
    private long salary;

    public String getDepartment() {
        return department;
    }

    public long getSalary() {
        return salary;
    }
}
```

Calculate total salary by department:

```java
Map<String, Long> salaryByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.summingLong(Employee::getSalary)
                ));
```

Result:

```text
Engineering → 5000000
Finance     → 2000000
HR          → 1200000
```

---

# 11. Grouping with Average

Calculate average salary by department:

```java
Map<String, Double> averageSalaryByDepartment =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.averagingLong(Employee::getSalary)
                ));
```

Result:

```text
Engineering → 250000
Finance     → 250000
HR          → 240000
```

---

# 12. Grouping with Summary Statistics

Suppose we need:

* Count
* Sum
* Minimum
* Maximum
* Average

Use:

```java
Map<String, LongSummaryStatistics> salaryStatistics =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.summarizingLong(Employee::getSalary)
                ));
```

Now:

```java
LongSummaryStatistics stats =
        salaryStatistics.get("Engineering");
```

You can access:

```java
stats.getCount();
stats.getSum();
stats.getMin();
stats.getMax();
stats.getAverage();
```

This is useful when multiple statistics are required from the same grouped data.

---

# 13. Multi-Level Grouping

Grouping can be nested.

Suppose employees have:

```text
Department
Location
```

We want:

```text
Department
    ↓
Location
    ↓
Employees
```

Use:

```java
Map<String, Map<String, List<Employee>>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.groupingBy(Employee::getLocation)
                ));
```

Result:

```text
Engineering
    Bangalore → [Employee1, Employee2]
    Mumbai    → [Employee3]

Finance
    Bangalore → [Employee4]
    Delhi     → [Employee5]
```

This is called **multi-level grouping**.

---

# 14. Multi-Level Grouping with Counting

We can combine nested grouping with counting.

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

Result:

```text
Engineering
    Bangalore → 10
    Mumbai    → 5

Finance
    Bangalore → 4
    Delhi     → 7
```

---

# 15. Grouping and Filtering

Suppose we want only active employees grouped by department.

One approach:

```java
Map<String, List<Employee>> activeEmployeesByDepartment =
        employees.stream()
                .filter(Employee::isActive)
                .collect(Collectors.groupingBy(
                        Employee::getDepartment
                ));
```

This is straightforward when inactive employees should be completely excluded.

---

# 16. `filtering()` as a Downstream Collector

Sometimes we want every department represented, but only active employees inside each department.

Use:

```java
Map<String, List<Employee>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.filtering(
                                Employee::isActive,
                                Collectors.toList()
                        )
                ));
```

The difference is subtle but important.

### Upstream filter

```java
employees.stream()
        .filter(Employee::isActive)
        .collect(Collectors.groupingBy(Employee::getDepartment));
```

Only departments containing active employees appear.

### Downstream filtering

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

Departments can still be represented even when their filtered group is empty.

This distinction is useful in advanced Stream API questions.

---

# 17. `partitioningBy()`

`partitioningBy()` divides elements based on a boolean predicate.

Basic form:

```java
Collectors.partitioningBy(predicate)
```

Example:

```java
Map<Boolean, List<User>> result =
        users.stream()
                .collect(Collectors.partitioningBy(
                        User::isActive
                ));
```

The result contains:

```text
true  → active users
false → inactive users
```

---

# 18. Why Use `partitioningBy()`?

Suppose the requirement is:

> Separate users into active and inactive users.

You could technically use:

```java
groupingBy(User::isActive)
```

But:

```java
partitioningBy(User::isActive)
```

better expresses the intent.

The classification is inherently binary:

```text
Active?
  ├── true
  └── false
```

---

# 19. `partitioningBy()` Return Type

The basic form returns:

```java
Map<Boolean, List<T>>
```

Example:

```java
Map<Boolean, List<User>> result =
        users.stream()
                .collect(Collectors.partitioningBy(User::isActive));
```

Access the groups using:

```java
List<User> activeUsers = result.get(true);
List<User> inactiveUsers = result.get(false);
```

---

# 20. Partitioning with Counting

Instead of storing lists, count each partition:

```java
Map<Boolean, Long> counts =
        users.stream()
                .collect(Collectors.partitioningBy(
                        User::isActive,
                        Collectors.counting()
                ));
```

Result:

```text
true  → 100
false → 20
```

---

# 21. Partitioning with Mapping

Suppose we want names rather than users:

```java
Map<Boolean, List<String>> names =
        users.stream()
                .collect(Collectors.partitioningBy(
                        User::isActive,
                        Collectors.mapping(
                                User::getName,
                                Collectors.toList()
                        )
                ));
```

Result:

```text
true  → ["Pintu", "Rahul"]
false → ["Amit", "Raj"]
```

---

# 22. Partitioning with Summation

Suppose transactions have:

```java
long getAmount();
boolean isSuccessful();
```

Calculate successful vs failed transaction amounts:

```java
Map<Boolean, Long> amountByStatus =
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
true  → 500000
false → 25000
```

---

# 23. Grouping vs Partitioning

This is one of the most important comparisons.

| Feature        | `groupingBy()`           | `partitioningBy()`  |
| -------------- | ------------------------ | ------------------- |
| Classification | Arbitrary key            | Boolean predicate   |
| Groups         | Multiple possible groups | Two logical groups  |
| Result         | `Map<K, ...>`            | `Map<Boolean, ...>` |
| Typical use    | Categorization           | Binary split        |
| Example        | City → Users             | Active → Users      |

Example:

```java
groupingBy(User::getCity)
```

produces:

```text
Bangalore
Mumbai
Delhi
Pune
...
```

While:

```java
partitioningBy(User::isActive)
```

produces:

```text
true
false
```

---

# 24. `groupingBy()` vs `partitioningBy()` — Interview Perspective

If an interviewer asks:

> Why not always use `groupingBy()`?

A good answer is:

> `groupingBy()` is designed for general classification into arbitrary keys, whereas `partitioningBy()` specifically represents a boolean partition. Using `partitioningBy()` makes the binary nature of the business requirement explicit and provides a collector specialized for that use case.

---

# 25. Custom Map Implementation with `groupingBy()`

The basic `groupingBy()` collector typically uses a `HashMap`.

If another map implementation is required, use the three-argument form:

```java
Collectors.groupingBy(
        classifier,
        mapFactory,
        downstream
)
```

Example:

```java
Map<String, List<Employee>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
```

This allows the desired map implementation to be specified.

---

# 26. Why Map Implementation Matters

Different map implementations provide different characteristics.

```text
HashMap
    → general-purpose hashing

LinkedHashMap
    → maintains insertion order

TreeMap
    → sorted keys

ConcurrentHashMap
    → concurrent access
```

The choice can affect:

* Ordering
* Performance
* Memory usage
* Thread-safety
* API semantics

Do not assume that all `Map` implementations behave identically.

---

# 27. `groupingBy()` with `TreeMap`

If sorted keys are required:

```java
Map<String, List<Employee>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        TreeMap::new,
                        Collectors.toList()
                ));
```

Now the resulting map uses sorted keys.

---

# 28. `groupingByConcurrent()`

For suitable parallel workloads, Java provides:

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

This is useful when concurrent grouping semantics are appropriate.

However:

> `groupingByConcurrent()` should not be used simply because the data is large.

Parallelism and concurrency introduce overhead and should be justified by the workload.

---

# 29. `groupingBy()` vs `groupingByConcurrent()`

| Feature            | `groupingBy()`           | `groupingByConcurrent()`           |
| ------------------ | ------------------------ | ---------------------------------- |
| Primary result     | `Map`                    | `ConcurrentMap`                    |
| Intended for       | General grouping         | Concurrent grouping                |
| Parallel workloads | Supported                | Designed for concurrent collection |
| Thread-safe result | Not generally guaranteed | Concurrent map                     |
| Complexity         | Simpler                  | More concurrency-oriented          |

---

# 30. Null Classification Keys

An important detail is that the behavior around null classification keys differs depending on the collector and implementation.

For robust production code, avoid relying on null grouping keys.

Prefer normalizing the data before grouping:

```java
Map<String, List<User>> result =
        users.stream()
                .map(user -> {
                    if (user.getCity() == null) {
                        return user.withCity("UNKNOWN");
                    }
                    return user;
                })
                .collect(Collectors.groupingBy(User::getCity));
```

Better yet, establish appropriate domain invariants so that classification values are valid before entering the stream pipeline.

---

# 31. Grouping by Enum

Grouping by enums is common.

Suppose:

```java
enum Status {
    SUCCESS,
    FAILED,
    PENDING
}
```

Then:

```java
Map<Status, List<Transaction>> transactionsByStatus =
        transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getStatus
                ));
```

Result:

```text
SUCCESS → [...]
FAILED  → [...]
PENDING → [...]
```

---

# 32. Grouping by Multiple Properties

Suppose we want to group by:

```text
Department + Location
```

One approach is nested grouping:

```java
Map<String, Map<String, List<Employee>>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getDepartment,
                        Collectors.groupingBy(
                                Employee::getLocation
                        )
                ));
```

This is usually clearer than creating a composite key when hierarchical access is required.

---

# 33. Composite Keys

Another approach is to create a composite key.

For example:

```java
record DepartmentLocation(
        String department,
        String location
) {}
```

Then:

```java
Map<DepartmentLocation, List<Employee>> result =
        employees.stream()
                .collect(Collectors.groupingBy(
                        employee -> new DepartmentLocation(
                                employee.getDepartment(),
                                employee.getLocation()
                        )
                ));
```

This can be useful when the grouping dimensions should be treated as a single logical key.

---

# 34. Nested Grouping vs Composite Key

### Nested grouping

```text
Department
    ↓
Location
    ↓
Employees
```

Result:

```java
Map<String, Map<String, List<Employee>>>
```

### Composite key

```text
Department + Location
        ↓
Employees
```

Result:

```java
Map<DepartmentLocation, List<Employee>>
```

Use nested grouping when the hierarchy itself matters.

Use a composite key when the dimensions form one logical identity.

---

# 35. Grouping and `Optional`

Collectors can also be combined with operations such as `maxBy()` and `minBy()`.

Example:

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

This produces:

```text
Department → Optional<Employee>
```

If the grouped data is guaranteed to be non-empty, this can be transformed further using `collectingAndThen()`.

---

# 36. Grouping and `collectingAndThen()`

Example:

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

Result:

```text
Department → Highest Paid Employee
```

This demonstrates how collectors can be composed into sophisticated aggregation pipelines.

---

# 37. Common Mistakes

## Mistake 1: Using `groupingBy()` when `partitioningBy()` communicates the requirement better

Instead of:

```java
Collectors.groupingBy(User::isActive)
```

prefer:

```java
Collectors.partitioningBy(User::isActive)
```

when the requirement is explicitly a binary partition.

---

## Mistake 2: Forgetting duplicate keys in `toMap()`

This is more relevant to `toMap()` than grouping, but often appears in the same interview discussion.

```java
Collectors.toMap(...)
```

requires duplicate-key handling when duplicates are possible.

---

## Mistake 3: Creating huge nested structures unnecessarily

This:

```java
Map<String, Map<String, List<Employee>>>
```

can become expensive and difficult to work with.

Consider whether a composite key or a different aggregation result would better represent the business requirement.

---

## Mistake 4: Assuming grouping preserves order

Do not assume:

```java
groupingBy(...)
```

will provide a specific map ordering unless the map implementation is explicitly selected.

---

## Mistake 5: Using parallel grouping without measuring

```java
employees.parallelStream()
        .collect(Collectors.groupingByConcurrent(...));
```

is not automatically faster.

Benchmark realistic workloads before introducing parallel collection for performance reasons.

---

# 38. Performance Considerations

For basic grouping:

```java
Collectors.groupingBy(...)
```

the implementation generally involves:

```text
For each element:
    classify element
    lookup/create group
    accumulate element
```

For approximately `n` elements, basic grouping is generally around:

```text
O(n)
```

assuming expected constant-time map operations.

However, actual performance depends on:

* Hashing
* Key distribution
* Number of groups
* Allocation
* Downstream collector
* Data structure used
* Parallel execution
* Combining partial results

---

# 39. Memory Considerations

Grouping can consume significant memory.

Consider:

```java
Map<String, List<User>> usersByCity =
        users.stream()
                .collect(Collectors.groupingBy(User::getCity));
```

The collector retains references to all grouped users.

If there are millions of users, the resulting structure can be large.

If you only need counts:

```java
Map<String, Long> counts =
        users.stream()
                .collect(Collectors.groupingBy(
                        User::getCity,
                        Collectors.counting()
                ));
```

This can substantially reduce the amount of retained data.

---

# 40. Aggregation Instead of Materialization

Prefer aggregating when the complete objects are not required.

Instead of:

```java
Map<String, List<Transaction>> transactionsByType =
        transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getType
                ));
```

if you only need totals:

```java
Map<String, Long> totalByType =
        transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getType,
                        Collectors.summingLong(
                                Transaction::getAmount
                        )
                ));
```

This is an important production optimization:

> Do not materialize more data than the consumer needs.

---

# 41. Real-World Example: Payments

Consider transactions:

```text
Transaction
    ↓
type
amount
status
```

We want total amount by transaction type:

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

For successful vs failed transactions:

```java
Map<Boolean, Long> amountBySuccess =
        transactions.stream()
                .collect(Collectors.partitioningBy(
                        Transaction::isSuccessful,
                        Collectors.summingLong(
                                Transaction::getAmount
                        )
                ));
```

This demonstrates a practical use of both operations.

---

# 42. Real-World Example: Orders

Suppose:

```java
class Order {
    private String customerId;
    private String status;
    private long amount;
}
```

Count orders by status:

```java
Map<String, Long> orderCountByStatus =
        orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getStatus,
                        Collectors.counting()
                ));
```

Calculate total order value by status:

```java
Map<String, Long> amountByStatus =
        orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getStatus,
                        Collectors.summingLong(
                                Order::getAmount
                        )
                ));
```

---

# 43. Real-World Example: Feature Flags

Suppose users have a feature enabled or disabled.

```java
Map<Boolean, List<User>> usersByFeature =
        users.stream()
                .collect(Collectors.partitioningBy(
                        User::isFeatureEnabled
                ));
```

This gives:

```text
true
    → users with feature enabled

false
    → users with feature disabled
```

This is a natural use case for `partitioningBy()`.

---

# 44. Choosing Between Grouping and Partitioning

Use this mental model:

```text
Question:
"How many categories can exist?"

        ↓

Exactly two?
    YES → partitioningBy()

Multiple / dynamic?
    YES → groupingBy()
```

Examples:

```text
Active / Inactive
    → partitioningBy()

Success / Failure
    → partitioningBy()

Bangalore / Mumbai / Delhi / ...
    → groupingBy()

Engineering / Finance / HR / ...
    → groupingBy()

SUCCESS / FAILED / PENDING
    → groupingBy()
```

---

# 45. Interview Questions

## SDE-1

### Q1. What is `groupingBy()`?

It is a collector used to group stream elements based on a classifier function.

### Q2. What does basic `groupingBy()` return?

Typically:

```java
Map<K, List<T>>
```

### Q3. What is `partitioningBy()`?

A collector that partitions elements according to a boolean predicate.

### Q4. What is the difference between grouping and partitioning?

Grouping supports arbitrary classification keys, while partitioning creates two logical groups based on a boolean condition.

### Q5. Give an example of `groupingBy()`.

```java
Map<String, List<User>> usersByCity =
        users.stream()
                .collect(Collectors.groupingBy(User::getCity));
```

### Q6. Give an example of `partitioningBy()`.

```java
Map<Boolean, List<User>> usersByStatus =
        users.stream()
                .collect(Collectors.partitioningBy(User::isActive));
```

---

# 46. SDE-2 Interview Questions

### Q1. How do you count elements in each group?

```java
Map<String, Long> result =
        users.stream()
                .collect(Collectors.groupingBy(
                        User::getCity,
                        Collectors.counting()
                ));
```

### Q2. How do you calculate a sum for each group?

Use a downstream summing collector:

```java
Collectors.summingLong(...)
```

### Q3. What is a downstream collector?

A collector used inside another collector to perform additional processing within each group.

### Q4. How do you group by two properties?

Use nested grouping:

```java
Collectors.groupingBy(
        Employee::getDepartment,
        Collectors.groupingBy(Employee::getLocation)
)
```

### Q5. When would you use `partitioningBy()` instead of `groupingBy()`?

When the classification is inherently boolean.

### Q6. How do you preserve map ordering with `groupingBy()`?

Provide a map factory:

```java
Collectors.groupingBy(
        classifier,
        LinkedHashMap::new,
        downstream
)
```

### Q7. How do you group and only retain names?

Use `mapping()` as a downstream collector.

---

# 47. SDE-3 Interview Questions

### Q1. What happens internally during `groupingBy()`?

Conceptually:

```text
element
   ↓
classifier
   ↓
group key
   ↓
lookup/create accumulation container
   ↓
accumulate element
```

The exact implementation details depend on the collector and execution mode.

### Q2. Why can grouping consume significant memory?

Because basic grouping often retains collections of all elements belonging to each group. If only aggregate information is needed, a counting/summing collector can avoid materializing all objects.

### Q3. What changes when grouping is performed in parallel?

The stream may create multiple partial grouping results, which then need to be combined. The cost of combining those results can become significant.

### Q4. What is the difference between `groupingBy()` and `groupingByConcurrent()`?

`groupingBy()` generally produces a regular `Map`, while `groupingByConcurrent()` is designed for concurrent grouping and produces a `ConcurrentMap`.

### Q5. When might `groupingByConcurrent()` still not improve performance?

When the workload is small, classification is cheap, contention is high, the downstream operation is expensive, or the overhead of parallel execution outweighs the benefit.

### Q6. How would you optimize a grouping operation for a large dataset?

First determine what result is actually required.

If only an aggregate is required:

```text
groupingBy + counting/summing
```

instead of:

```text
groupingBy + toList
```

Also consider:

* Appropriate key design
* Map implementation
* Memory usage
* Parallelism
* Concurrent grouping where justified
* Benchmarking with realistic data

---

# 48. Common Interview Traps

### Trap 1

```java
Collectors.groupingBy(User::isActive)
```

Question:

> Is this wrong?

No. It can work conceptually, but if the requirement is explicitly a binary partition, `partitioningBy()` better communicates intent.

---

### Trap 2

```java
Collectors.groupingBy(User::getCity)
```

Question:

> Does this always return a `HashMap`?

Do not rely on implementation details for API behavior. If a particular map implementation is required, specify it explicitly.

---

### Trap 3

Question:

> Does `groupingBy()` always preserve input order?

No. Do not assume map ordering without explicitly choosing an appropriate map implementation.

---

### Trap 4

Question:

> Is `groupingByConcurrent()` always faster?

No.

Parallelism and concurrency have overhead and must be justified by the workload.

---

### Trap 5

Question:

> Should I always collect `List<T>` inside each group?

No.

If only counts, sums, averages, or other aggregates are required, use an appropriate downstream collector to avoid unnecessary materialization.

---

# 49. Quick Revision

```text
groupingBy()
    ↓
General categorization
    ↓
Map<K, Result>
```

Basic:

```java
Collectors.groupingBy(User::getCity)
```

Result:

```java
Map<String, List<User>>
```

Counting:

```java
Collectors.groupingBy(
    User::getCity,
    Collectors.counting()
)
```

Result:

```java
Map<String, Long>
```

---

```text
partitioningBy()
    ↓
Binary classification
    ↓
Map<Boolean, Result>
```

Example:

```java
Collectors.partitioningBy(User::isActive)
```

Result:

```java
Map<Boolean, List<User>>
```

---

### Common downstream collectors

```text
counting()
mapping()
filtering()
flatMapping()
summingInt()
summingLong()
averagingInt()
averagingDouble()
summarizingInt()
collectingAndThen()
groupingBy()
partitioningBy()
```

---

# 50. Key Takeaways

1. `groupingBy()` categorizes stream elements using a classifier.
2. Basic `groupingBy()` produces `Map<K, List<T>>`.
3. A downstream collector can change what is stored inside each group.
4. `counting()`, `mapping()`, `summingLong()`, and `averagingDouble()` are common downstream collectors.
5. Grouping can be nested for multi-dimensional aggregation.
6. Composite keys are an alternative to nested grouping.
7. `partitioningBy()` is designed for boolean classification.
8. `partitioningBy()` produces a `Map<Boolean, ...>`.
9. Use `groupingBy()` for multiple/dynamic categories.
10. Use `partitioningBy()` for binary classification.
11. `groupingBy()` can be configured with a specific map implementation.
12. `groupingByConcurrent()` is designed for concurrent grouping scenarios.
13. Grouping into `List`s can consume significant memory.
14. If only aggregate information is required, prefer downstream aggregation over materializing all elements.
15. Parallel grouping is not automatically faster.
16. Understanding downstream collectors is important for SDE-2.
17. Understanding collector internals, memory, concurrency, and parallel combination is important for SDE-3.

---

# 51. Related Topics

* [Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [Stream Operations](18-Stream-Operations.md)
* [Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [Sorted, Distinct, Limit and Skip](22-Sorted-Distinct-Limit-Skip.md)
* [Match and Find Operations](23-Match-and-Find-Operations.md)
* [Collect and Collectors](24-Collect-and-Collectors.md)
* [Advanced Collectors](26-Advanced-Collectors.md)
* [Primitive Streams](27-Primitive-Streams.md)
* [Stream Laziness](28-Stream-Laziness.md)
* [Parallel Streams](31-Parallel-Streams.md)
* [Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

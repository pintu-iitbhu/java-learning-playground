# FlatMap and Nested Data

## 1. Overview

`flatMap()` is a Stream operation used when each input element can produce **zero, one, or multiple output elements**, and those outputs need to be combined into a single Stream.

The key difference is:

```text
map()
    One element → One element

flatMap()
    One element → Zero or more elements → Flatten
```

A simple example:

```java
List<List<Integer>> numbers = List.of(
        List.of(1, 2),
        List.of(3, 4),
        List.of(5, 6)
);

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
Nested Data
    ↓
flatMap()
    ↓
Flattened Data
```

---

# 2. Why Does `flatMap()` Exist?

Consider nested data:

```java
List<List<Integer>> numbers = List.of(
        List.of(1, 2),
        List.of(3, 4),
        List.of(5, 6)
);
```

If we use `map()`:

```java
List<Stream<Integer>> result = numbers.stream()
        .map(List::stream)
        .toList();
```

The result is conceptually:

```text
[
    Stream(1, 2),
    Stream(3, 4),
    Stream(5, 6)
]
```

We still have nested structures.

Using `flatMap()`:

```java
List<Integer> result = numbers.stream()
        .flatMap(List::stream)
        .toList();
```

produces:

```text
[1, 2, 3, 4, 5, 6]
```

Therefore:

> **`flatMap()` performs a transformation followed by flattening.**

---

# 3. Map vs FlatMap

This is one of the most important Stream API interview questions.

### `map()`

```java
numbers.stream()
        .map(List::stream)
```

Conceptually:

```text
List<Integer>
      ↓
Stream<Integer>
      ↓
Stream<Stream<Integer>>
```

### `flatMap()`

```java
numbers.stream()
        .flatMap(List::stream)
```

Conceptually:

```text
List<Integer>
      ↓
Stream<Integer>
      ↓
Flatten
      ↓
Stream<Integer>
```

Comparison:

```text
map()
    T → R

flatMap()
    T → Stream<R>
    then flatten
```

---

# 4. Basic Example

Input:

```java
List<List<String>> names = List.of(
        List.of("Alice", "Bob"),
        List.of("Charlie", "David"),
        List.of("Eve")
);
```

Using `flatMap()`:

```java
List<String> result = names.stream()
        .flatMap(List::stream)
        .toList();
```

Result:

```text
[Alice, Bob, Charlie, David, Eve]
```

Pipeline:

```text
[
  [Alice, Bob],
  [Charlie, David],
  [Eve]
]
       ↓
    flatMap()
       ↓
[Alice, Bob, Charlie, David, Eve]
```

---

# 5. How `flatMap()` Works

Suppose:

```text
Input:
[
    [1, 2],
    [3, 4],
    [5, 6]
]
```

Each outer element is transformed into a Stream:

```text
[1, 2] → Stream(1, 2)

[3, 4] → Stream(3, 4)

[5, 6] → Stream(5, 6)
```

Then the Streams are flattened:

```text
Stream(1,2)
Stream(3,4)
Stream(5,6)
       ↓
Stream(1,2,3,4,5,6)
```

Final result:

```text
[1,2,3,4,5,6]
```

---

# 6. `flatMap()` Signature

For a regular Stream:

```java
<R> Stream<R> flatMap(
        Function<? super T, ? extends Stream<? extends R>> mapper
)
```

The important part is:

```text
T → Stream<R>
```

Compare this with `map()`:

```java
<R> Stream<R> map(
        Function<? super T, ? extends R> mapper
)
```

The conceptual difference is:

```text
map:
T → R

flatMap:
T → Stream<R> → flatten
```

---

# 7. `flatMap()` Is an Intermediate Operation

Like `map()`, `flatMap()` is an intermediate Stream operation.

Example:

```java
Stream<Integer> result = nestedNumbers.stream()
        .flatMap(List::stream);
```

It:

* Returns a Stream
* Is lazy
* Can be chained
* Does not produce the final collection

A terminal operation is required:

```java
List<Integer> result = nestedNumbers.stream()
        .flatMap(List::stream)
        .toList();
```

---

# 8. Nested Collections

Nested collections are the most common `flatMap()` use case.

Example:

```java
List<List<String>> departments = List.of(
        List.of("Alice", "Bob"),
        List.of("Charlie"),
        List.of("David", "Eve")
);
```

Flatten:

```java
List<String> employees = departments.stream()
        .flatMap(List::stream)
        .toList();
```

Result:

```text
[Alice, Bob, Charlie, David, Eve]
```

---

# 9. Three-Level Nested Data

Consider:

```java
List<List<List<Integer>>> numbers = List.of(
        List.of(
                List.of(1, 2),
                List.of(3)
        ),
        List.of(
                List.of(4, 5),
                List.of(6)
        )
);
```

One `flatMap()` removes one level:

```java
Stream<List<Integer>> levelOne = numbers.stream()
        .flatMap(List::stream);
```

Another `flatMap()` removes another level:

```java
List<Integer> result = numbers.stream()
        .flatMap(List::stream)
        .flatMap(List::stream)
        .toList();
```

Result:

```text
[1, 2, 3, 4, 5, 6]
```

Conceptually:

```text
List<List<List<Integer>>>
          ↓
flatMap()
          ↓
List<List<Integer>>
          ↓
flatMap()
          ↓
List<Integer>
```

---

# 10. `flatMap()` with Objects

Suppose:

```java
class Department {
    List<Employee> getEmployees();
}
```

And:

```java
List<Department> departments;
```

Each Department contains multiple Employees.

We want all employees:

```java
List<Employee> employees = departments.stream()
        .flatMap(department -> department.getEmployees().stream())
        .toList();
```

Pipeline:

```text
Department
    ↓
getEmployees()
    ↓
Stream<Employee>
    ↓
flatMap()
    ↓
Employee
```

This is a very common backend/domain-model use case.

---

# 11. Real-World Example: Orders and Items

Suppose:

```java
class Order {
    List<OrderItem> getItems();
}
```

We have:

```java
List<Order> orders;
```

Requirement:

> Get every OrderItem from every Order.

Using `flatMap()`:

```java
List<OrderItem> items = orders.stream()
        .flatMap(order -> order.getItems().stream())
        .toList();
```

Conceptually:

```text
Order 1 → [Item A, Item B]
Order 2 → [Item C]
Order 3 → [Item D, Item E]

              ↓ flatMap()

[Item A, Item B, Item C, Item D, Item E]
```

---

# 12. Real-World Example: Get All Product IDs

Suppose:

```java
class OrderItem {
    Long getProductId();
}
```

Then:

```java
List<Long> productIds = orders.stream()
        .flatMap(order -> order.getItems().stream())
        .map(OrderItem::getProductId)
        .toList();
```

Pipeline:

```text
Orders
  ↓
Order Items
  ↓
Product IDs
```

This is an important example of combining:

```text
flatMap()
+
map()
```

---

# 13. `filter()` + `flatMap()`

Suppose we want items only from completed orders:

```java
List<OrderItem> items = orders.stream()
        .filter(Order::isCompleted)
        .flatMap(order -> order.getItems().stream())
        .toList();
```

Pipeline:

```text
Orders
  ↓
filter completed
  ↓
flatMap items
  ↓
OrderItems
```

This is often better than flattening all orders first and filtering later because it can avoid unnecessary work.

---

# 14. `flatMap()` + `filter()`

We can also filter after flattening.

Example:

```java
List<OrderItem> expensiveItems = orders.stream()
        .flatMap(order -> order.getItems().stream())
        .filter(item -> item.getPrice().compareTo(BigDecimal.valueOf(1000)) > 0)
        .toList();
```

Pipeline:

```text
Orders
  ↓
flatMap()
  ↓
OrderItems
  ↓
filter()
  ↓
Expensive OrderItems
```

Which ordering is better depends on the domain and what can be filtered earlier.

---

# 15. `flatMap()` Can Produce Zero Elements

The mapping function does not have to return a Stream containing elements.

It can return:

```java
Stream.empty()
```

Example:

```java
List<Integer> result = numbers.stream()
        .flatMap(n -> n % 2 == 0
                ? Stream.of(n)
                : Stream.empty())
        .toList();
```

Result:

```text
[2, 4]
```

Conceptually:

```text
1 → empty
2 → [2]
3 → empty
4 → [4]
5 → empty
```

This makes `flatMap()` capable of representing:

```text
One input
    ↓
Zero or more outputs
```

---

# 16. `flatMap()` Can Produce Multiple Elements

Example:

```java
List<Integer> result = Stream.of(1, 2, 3)
        .flatMap(n -> Stream.of(n, n * 10))
        .toList();
```

Result:

```text
[1, 10, 2, 20, 3, 30]
```

Each input produces two elements:

```text
1 → [1,10]
2 → [2,20]
3 → [3,30]
```

Flattening produces:

```text
[1,10,2,20,3,30]
```

---

# 17. Cardinality: Map vs FlatMap

This is a useful interview mental model.

### `map()`

```text
N inputs → N outputs
```

Example:

```text
[1,2,3]
  ↓ map
[10,20,30]
```

### `filter()`

```text
N inputs → 0..N outputs
```

### `flatMap()`

```text
N inputs → 0..many outputs
```

Example:

```text
1 → [1,10]
2 → [2,20,200]
3 → []
```

Final result:

```text
[1,10,2,20,200]
```

---

# 18. `flatMap()` with Strings

A common example is splitting sentences into words.

```java
List<String> sentences = List.of(
        "Java is powerful",
        "Streams are useful"
);
```

We want all words:

```java
List<String> words = sentences.stream()
        .flatMap(sentence -> Arrays.stream(sentence.split(" ")))
        .toList();
```

Result:

```text
[Java, is, powerful, Streams, are, useful]
```

Pipeline:

```text
Sentence
   ↓
split()
   ↓
String[]
   ↓
Stream<String>
   ↓
flatMap()
   ↓
Words
```

---

# 19. `map()` vs `flatMap()` with Strings

Using `map()`:

```java
List<String[]> words = sentences.stream()
        .map(sentence -> sentence.split(" "))
        .toList();
```

Result:

```text
[
    ["Java", "is", "powerful"],
    ["Streams", "are", "useful"]
]
```

Using `flatMap()`:

```java
List<String> words = sentences.stream()
        .flatMap(sentence -> Arrays.stream(sentence.split(" ")))
        .toList();
```

Result:

```text
[Java, is, powerful, Streams, are, useful]
```

This is the core distinction.

---

# 20. `flatMap()` and Optional

`flatMap()` is also available on `Optional`.

Example:

```java
Optional<User> user = ...;
```

Suppose:

```java
User.getAddress()
```

returns:

```java
Optional<Address>
```

Using `map()`:

```java
Optional<Optional<Address>> result = user
        .map(User::getAddress);
```

This creates nested Optional:

```text
Optional<Optional<Address>>
```

Using `flatMap()`:

```java
Optional<Address> result = user
        .flatMap(User::getAddress);
```

The nested structure is flattened.

Conceptually:

```text
map()
    Optional<T>
        ↓
    Optional<Optional<R>>

flatMap()
    Optional<T>
        ↓
    Optional<R>
```

This is one of the most important reasons `Optional.flatMap()` exists.

---

# 21. `Stream.flatMap()` vs `Optional.flatMap()`

Both operations follow the same fundamental idea:

> **Transform and flatten one level of nesting.**

### Stream

```java
Stream<List<Integer>>
        ↓
flatMap()
        ↓
Stream<Integer>
```

### Optional

```java
Optional<Optional<User>>
        ↓
flatMap()
        ↓
Optional<User>
```

The exact implementation and semantics differ, but the conceptual pattern is similar.

---

# 22. Primitive `flatMap()`

Java also provides primitive Stream variants:

```java
flatMapToInt()
flatMapToLong()
flatMapToDouble()
```

Example:

```java
List<String> values = List.of(
        "1,2,3",
        "4,5",
        "6"
);

int sum = values.stream()
        .flatMapToInt(value ->
                Arrays.stream(value.split(","))
                        .mapToInt(Integer::parseInt)
        )
        .sum();
```

The result is an `IntStream`.

---

# 23. `flatMap()` and Null Values

A mapping function should generally return a non-null Stream.

Avoid:

```java
.flatMap(order -> {
    if (order.getItems() == null) {
        return null;
    }

    return order.getItems().stream();
})
```

Prefer:

```java
.flatMap(order ->
        order.getItems() == null
                ? Stream.empty()
                : order.getItems().stream()
)
```

Even better, if the domain model permits it, prefer returning an empty collection instead of `null`.

Then:

```java
.flatMap(order -> order.getItems().stream())
```

is safe.

---

# 24. `flatMap()` and Empty Collections

Empty collections naturally work with `flatMap()`.

```java
List<List<Integer>> numbers = List.of(
        List.of(1, 2),
        List.of(),
        List.of(3, 4)
);
```

Then:

```java
List<Integer> result = numbers.stream()
        .flatMap(List::stream)
        .toList();
```

Result:

```text
[1, 2, 3, 4]
```

The empty list contributes no elements.

This is one reason `flatMap()` is useful for optional or missing nested data.

---

# 25. Nested Data in Backend Systems

Backend systems commonly contain nested domain structures.

For example:

```text
Customer
   ↓
Accounts
   ↓
Transactions
   ↓
Transaction Items
```

Suppose:

```java
class Customer {
    List<Account> getAccounts();
}

class Account {
    List<Transaction> getTransactions();
}
```

To get all transactions:

```java
List<Transaction> transactions = customers.stream()
        .flatMap(customer -> customer.getAccounts().stream())
        .flatMap(account -> account.getTransactions().stream())
        .toList();
```

Pipeline:

```text
Customers
   ↓
Accounts
   ↓
Transactions
```

This is a practical example of repeated flattening.

---

# 26. Multi-Level Flattening

Suppose:

```text
Customer
    └── Accounts
          └── Transactions
```

Then:

```java
customers.stream()
        .flatMap(customer -> customer.getAccounts().stream())
        .flatMap(account -> account.getTransactions().stream())
        .toList();
```

Each `flatMap()` removes one level of nesting.

```text
Stream<Customer>
       ↓
flatMap()
       ↓
Stream<Account>
       ↓
flatMap()
       ↓
Stream<Transaction>
```

---

# 27. `flatMap()` and Ordering

For an ordered sequential Stream, the relative encounter order is generally preserved.

Example:

```java
List<List<Integer>> numbers = List.of(
        List.of(1, 2),
        List.of(3, 4)
);

List<Integer> result = numbers.stream()
        .flatMap(List::stream)
        .toList();
```

Result:

```text
[1, 2, 3, 4]
```

The nested streams are flattened according to the encounter order.

Parallel processing introduces additional considerations around ordering and performance.

---

# 28. `flatMap()` in Parallel Streams

Example:

```java
List<Integer> result = nestedNumbers.parallelStream()
        .flatMap(List::stream)
        .toList();
```

The outer Stream may be processed in parallel.

The implementation may split the source and process different portions concurrently.

However, using parallel streams is not automatically beneficial.

Consider:

* Number of elements
* Cost of processing each element
* Size of nested collections
* Ordering requirements
* Splitting overhead
* Downstream operations
* Thread contention

Parallel Stream behavior is covered in:

```text
31-Parallel-Streams.md
```

---

# 29. Performance Considerations

`flatMap()` can be very useful, but nested transformations may have overhead.

Potential considerations include:

### Nested Stream Creation

Each element may produce a Stream.

```java
.flatMap(order -> order.getItems().stream())
```

For large datasets, this can introduce object and pipeline overhead.

### Deep Nesting

Multiple `flatMap()` operations:

```java
.flatMap(...)
.flatMap(...)
.flatMap(...)
```

can make a pipeline harder to understand and potentially more expensive.

### Expensive Mapping

If the mapping function performs expensive work, consider filtering before flattening where possible.

Example:

```java
orders.stream()
        .filter(Order::isCompleted)
        .flatMap(order -> order.getItems().stream())
```

may avoid flattening items from irrelevant orders.

---

# 30. Common Mistakes

## Mistake 1: Using `map()` when flattening is required

Incorrect:

```java
List<Stream<Item>> items = orders.stream()
        .map(order -> order.getItems().stream())
        .toList();
```

This produces nested Streams.

Prefer:

```java
List<Item> items = orders.stream()
        .flatMap(order -> order.getItems().stream())
        .toList();
```

---

## Mistake 2: Thinking `flatMap()` only works with Lists

It works with any mapping function that produces a Stream.

Example:

```java
Stream.of(1, 2, 3)
        .flatMap(n -> Stream.of(n, n * 10));
```

---

## Mistake 3: Returning `null` from `flatMap()`

Avoid:

```java
.flatMap(x -> null)
```

Use:

```java
.flatMap(x -> Stream.empty())
```

when there are no results.

---

## Mistake 4: Using `flatMap()` when `map()` is sufficient

If every input produces exactly one output:

```java
users.stream()
        .map(User::getName)
```

is clearer than trying to construct a Stream and flatten it.

Use `flatMap()` when flattening is actually required.

---

## Mistake 5: Overusing nested `flatMap()`

This:

```java
a.stream()
        .flatMap(...)
        .flatMap(...)
        .flatMap(...)
        .flatMap(...)
```

may be technically correct but difficult to maintain.

If the domain is deeply nested, consider whether the data model or processing design can be simplified.

---

# 31. `flatMap()` vs Nested Loops

Consider:

```java
for (Order order : orders) {
    for (OrderItem item : order.getItems()) {
        process(item);
    }
}
```

Functional equivalent:

```java
orders.stream()
        .flatMap(order -> order.getItems().stream())
        .forEach(this::process);
```

The Stream version expresses:

```text
Orders
   ↓
Items
   ↓
Process
```

However, the loop may sometimes be easier to debug or optimize.

The goal is not to replace every nested loop with `flatMap()`.

---

# 32. `flatMap()` vs `forEach()`

Avoid using `forEach()` merely to flatten data manually:

```java
List<Item> result = new ArrayList<>();

orders.stream()
        .forEach(order ->
                result.addAll(order.getItems()));
```

Prefer:

```java
List<Item> result = orders.stream()
        .flatMap(order -> order.getItems().stream())
        .toList();
```

The second version directly expresses the transformation.

---

# 33. `flatMap()` and Functional Programming

`flatMap()` represents an important functional programming concept:

```text
Mapping
+
Flattening
```

Conceptually:

```text
T
 ↓
R*
 ↓
flatten
 ↓
R
```

where `R*` means zero or more `R` values.

This makes `flatMap()` useful for:

* Nested collections
* Optional values
* Hierarchical data
* One-to-many transformations
* Data normalization
* Flattening domain structures

---

# 34. Interview Mental Model

Remember:

```text
map()
    T → R

filter()
    T → T or nothing

flatMap()
    T → Stream<R>
       ↓
     flatten

reduce()
    many values → one value
```

A useful question to ask:

> **Can one input produce multiple outputs?**

If:

```text
One input → One output
```

consider:

```java
map()
```

If:

```text
One input → Zero or more outputs
```

consider:

```java
flatMap()
```

---

# 35. Real-World Example: Customer → Orders → Items

Suppose:

```java
class Customer {
    List<Order> getOrders();
}

class Order {
    List<OrderItem> getItems();
}
```

Requirement:

> Find all expensive items belonging to active customers.

Implementation:

```java
List<OrderItem> expensiveItems = customers.stream()
        .filter(Customer::isActive)
        .flatMap(customer -> customer.getOrders().stream())
        .flatMap(order -> order.getItems().stream())
        .filter(item -> item.getPrice()
                .compareTo(BigDecimal.valueOf(1000)) > 0)
        .toList();
```

Pipeline:

```text
Customers
    ↓
Active Customers
    ↓
Orders
    ↓
Order Items
    ↓
Expensive Items
```

This demonstrates:

```text
filter()
+
flatMap()
+
flatMap()
+
filter()
```

---

# 36. Real-World Example: Permissions

Suppose:

```java
class User {
    List<Role> getRoles();
}

class Role {
    List<Permission> getPermissions();
}
```

Get all permissions:

```java
List<Permission> permissions = users.stream()
        .flatMap(user -> user.getRoles().stream())
        .flatMap(role -> role.getPermissions().stream())
        .distinct()
        .toList();
```

Pipeline:

```text
Users
  ↓
Roles
  ↓
Permissions
  ↓
distinct()
  ↓
Permission List
```

This is a very common nested-data transformation.

---

# 37. Interview Questions

## SDE-1

1. What is `flatMap()`?
2. Why does `flatMap()` exist?
3. What is the difference between `map()` and `flatMap()`?
4. Can `flatMap()` flatten nested Lists?
5. Can one input produce multiple outputs using `flatMap()`?
6. Can one input produce zero outputs using `flatMap()`?
7. What does `List::stream` do in `flatMap(List::stream)`?
8. Is `flatMap()` an intermediate or terminal operation?
9. Does `flatMap()` return a Stream?
10. How would you flatten `List<List<Integer>>`?
11. How would you get all items from a List of Orders?
12. Can `flatMap()` be used multiple times in one pipeline?
13. What happens if the mapping function returns an empty Stream?
14. What happens if the mapping function returns `null`?
15. What is the difference between `flatMap()` and nested loops?

---

## SDE-2

1. Explain `map()` vs `flatMap()` using generic types.
2. Why does `map(List::stream)` produce nested Streams?
3. How does `flatMap()` remove one level of nesting?
4. How would you flatten three levels of nested collections?
5. How would you process `Customer → Orders → OrderItems`?
6. Why should filtering sometimes happen before `flatMap()`?
7. How does `flatMap()` interact with lazy Stream execution?
8. How does `flatMap()` behave with empty collections?
9. Why should a `flatMap()` mapper not return `null`?
10. How does `flatMap()` differ from `map()` in terms of cardinality?
11. What is the difference between Stream `flatMap()` and Optional `flatMap()`?
12. When would you use `flatMapToInt()`?
13. What are the performance considerations of nested `flatMap()` operations?
14. When would an imperative nested loop be preferable?
15. How does `flatMap()` interact with parallel Streams?

---

## SDE-3

1. Explain the generic type transformation performed by `flatMap()`.
2. What happens internally when multiple nested Streams are flattened?
3. How does lazy evaluation affect nested `flatMap()` pipelines?
4. How does `flatMap()` affect parallel Stream partitioning?
5. What are the performance implications of creating many small Streams?
6. How would you optimize a deeply nested `flatMap()` pipeline?
7. How can filtering before flattening reduce computational work?
8. How does encounter order behave when flattening ordered Streams?
9. What are the trade-offs between `flatMap()` and explicit nested iteration?
10. How would you flatten hierarchical domain data without creating excessive intermediate objects?
11. How does `flatMap()` relate conceptually to monadic composition?
12. Why is `flatMap()` useful for composing computations that produce multiple results?
13. How would you reason about memory consumption in a multi-level `flatMap()` pipeline?
14. How would you design a safe parallel pipeline involving nested collections?
15. When is `flatMap()` a code smell rather than an appropriate abstraction?

---

# 38. Quick Revision

```text
flatMap()
│
├── Intermediate Operation
│
├── Transform + Flatten
│
├── One input
│     ↓
│   Zero or more outputs
│
├── Common Uses
│   ├── Nested Lists
│   ├── Orders → Items
│   ├── Users → Roles → Permissions
│   ├── Customers → Accounts → Transactions
│   └── Optional → Optional
│
├── map()
│     T → R
│
└── flatMap()
      T → Stream<R>
           ↓
         flatten
```

Example:

```java
List<Integer> result = nestedNumbers.stream()
        .flatMap(List::stream)
        .toList();
```

---

# 39. Key Takeaways

1. **`flatMap()` transforms each element into a Stream and flattens the resulting Streams.**
2. **`map()` transforms one element into one result.**
3. **`flatMap()` supports one-to-zero, one-to-one, and one-to-many transformations.**
4. **`flatMap()` is especially useful for nested collections.**
5. **Each `flatMap()` generally removes one level of Stream nesting.**
6. **`map(List::stream)` creates nested Streams; `flatMap(List::stream)` flattens them.**
7. **Empty collections naturally contribute zero elements.**
8. **A `flatMap()` mapping function should not return `null`; use `Stream.empty()` when necessary.**
9. **Filtering before flattening can sometimes avoid unnecessary processing.**
10. **Multiple `flatMap()` operations can model hierarchical domain structures.**
11. **Stream `flatMap()` and Optional `flatMap()` share the conceptual idea of flattening nested results.**
12. **Primitive variants such as `flatMapToInt()` are useful for numeric processing.**
13. **`flatMap()` is powerful, but deeply nested pipelines can hurt readability and performance.**
14. **Do not use `flatMap()` merely to replace a simple `map()`.**
15. **The core mental model is: `map → transform`, `filter → select`, `flatMap → transform + flatten`.**

---

# 40. Related Topics

* [17 - Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [18 - Stream Operations](18-Stream-Operations.md)
* [19 - Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [20 - Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [22 - Sorted, Distinct, Limit and Skip](22-Sorted-Distinct-Limit-Skip.md)
* [23 - Match and Find Operations](23-Match-and-Find-Operations.md)
* [24 - Collect and Collectors](24-Collect-and-Collectors.md)
* [27 - Primitive Streams](27-Primitive-Streams.md)
* [28 - Stream Laziness](28-Stream-Laziness.md)
* [29 - Stream Pipeline Execution](29-Stream-Pipeline-Execution.md)
* [30 - Short-Circuiting](30-Short-Circuiting.md)
* [31 - Parallel Streams](31-Parallel-Streams.md)
* [32 - Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)
* [33 - Optional Fundamentals](33-Optional-Fundamentals.md)
* [34 - Optional Operations](34-Optional-Operations.md)

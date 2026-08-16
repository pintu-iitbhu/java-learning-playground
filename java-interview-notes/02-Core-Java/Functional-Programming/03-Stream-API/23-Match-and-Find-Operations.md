# Match and Find Operations

Match and find operations are **terminal stream operations** used to determine whether elements satisfy a condition or to retrieve one element from a stream.

They are useful when you do not need to process every element and want to perform operations such as:

* Check whether **any** element matches a condition.
* Check whether **all** elements match a condition.
* Check whether **no** elements match a condition.
* Find the **first** matching element.
* Find **any** matching element.

---

## 1. Overview

Java Stream API provides the following commonly used match and find operations:

| Operation     | Purpose                      | Return Type   | Short-Circuiting |
| ------------- | ---------------------------- | ------------- | ---------------- |
| `anyMatch()`  | At least one element matches | `boolean`     | Yes              |
| `allMatch()`  | Every element matches        | `boolean`     | Yes              |
| `noneMatch()` | No element matches           | `boolean`     | Yes              |
| `findFirst()` | Find first element           | `Optional<T>` | Yes              |
| `findAny()`   | Find any element             | `Optional<T>` | Yes              |

These operations are **terminal operations**, meaning they trigger stream pipeline execution.

---

## 2. Why Do Match and Find Operations Exist?

Consider the following requirement:

> Check whether there is at least one active user.

A traditional approach might be:

```java
boolean found = false;

for (User user : users) {
    if (user.isActive()) {
        found = true;
        break;
    }
}
```

Using streams:

```java
boolean found = users.stream()
        .anyMatch(User::isActive);
```

The stream version expresses the intent directly:

```text
Does any user satisfy this condition?
```

Similarly:

```java
users.stream().allMatch(User::isActive);
users.stream().noneMatch(User::isActive);
users.stream().findFirst();
users.stream().findAny();
```

---

# 3. Match Operations

Java provides three primary match operations:

```java
anyMatch()
allMatch()
noneMatch()
```

All three accept a `Predicate<T>`.

Conceptually:

```java
boolean result = stream.anyMatch(predicate);
```

The predicate evaluates each element:

```text
element -> true / false
```

---

# 4. anyMatch()

## 4.1 Definition

`anyMatch()` returns `true` if **at least one element** satisfies the given predicate.

```java
boolean anyMatch(Predicate<? super T> predicate)
```

Example:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

boolean result = numbers.stream()
        .anyMatch(n -> n > 3);

System.out.println(result);
```

Output:

```text
true
```

Because `4` and `5` satisfy the condition.

---

## 4.2 Execution

Consider:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

boolean result = numbers.stream()
        .anyMatch(n -> n > 3);
```

Conceptually:

```text
1 -> false
2 -> false
3 -> false
4 -> true
       ↓
    STOP
```

The stream does **not need to evaluate `5`**.

This is called **short-circuiting**.

---

## 4.3 When to Use

Use `anyMatch()` when the requirement is:

> "Does at least one element satisfy this condition?"

Examples:

```java
boolean hasAdmin = users.stream()
        .anyMatch(User::isAdmin);
```

```java
boolean hasNegativeNumber = numbers.stream()
        .anyMatch(n -> n < 0);
```

```java
boolean hasFailedTransaction = transactions.stream()
        .anyMatch(Transaction::isFailed);
```

---

# 5. allMatch()

## 5.1 Definition

`allMatch()` returns `true` only if **every element** satisfies the predicate.

```java
boolean allMatch(Predicate<? super T> predicate)
```

Example:

```java
List<Integer> numbers = List.of(2, 4, 6, 8);

boolean result = numbers.stream()
        .allMatch(n -> n % 2 == 0);

System.out.println(result);
```

Output:

```text
true
```

---

## 5.2 Short-Circuiting

Consider:

```java
List<Integer> numbers = List.of(2, 4, 5, 8);

boolean result = numbers.stream()
        .allMatch(n -> n % 2 == 0);
```

Execution:

```text
2 -> true
4 -> true
5 -> false
       ↓
    STOP
```

There is no need to evaluate `8`.

Therefore, `allMatch()` is also short-circuiting.

---

## 5.3 When to Use

Use `allMatch()` when the requirement is:

> "Do all elements satisfy this condition?"

Examples:

```java
boolean allActive = users.stream()
        .allMatch(User::isActive);
```

```java
boolean allPositive = numbers.stream()
        .allMatch(n -> n > 0);
```

```java
boolean allTransactionsSuccessful = transactions.stream()
        .allMatch(Transaction::isSuccessful);
```

---

# 6. noneMatch()

## 6.1 Definition

`noneMatch()` returns `true` if **no element** satisfies the predicate.

```java
boolean noneMatch(Predicate<? super T> predicate)
```

Example:

```java
List<Integer> numbers = List.of(1, 3, 5, 7);

boolean result = numbers.stream()
        .noneMatch(n -> n % 2 == 0);

System.out.println(result);
```

Output:

```text
true
```

There are no even numbers.

---

## 6.2 Short-Circuiting

Consider:

```java
List<Integer> numbers = List.of(1, 3, 5, 6, 7);

boolean result = numbers.stream()
        .noneMatch(n -> n % 2 == 0);
```

Execution:

```text
1 -> false
3 -> false
5 -> false
6 -> true
       ↓
    STOP
```

The operation returns:

```text
false
```

because an element satisfying the predicate was found.

---

## 6.3 When to Use

Use `noneMatch()` when the requirement is:

> "Does no element satisfy this condition?"

Examples:

```java
boolean noInactiveUsers = users.stream()
        .noneMatch(user -> !user.isActive());
```

```java
boolean noNegativeNumbers = numbers.stream()
        .noneMatch(n -> n < 0);
```

```java
boolean noFailedTransactions = transactions.stream()
        .noneMatch(Transaction::isFailed);
```

---

# 7. Match Operations Comparison

| Operation     | Returns `true` when          |
| ------------- | ---------------------------- |
| `anyMatch()`  | At least one element matches |
| `allMatch()`  | Every element matches        |
| `noneMatch()` | No element matches           |

A useful way to remember:

```text
anyMatch()
    "Does at least one exist?"

allMatch()
    "Do all satisfy?"

noneMatch()
    "Does none satisfy?"
```

---

# 8. Find Operations

Java provides two primary find operations:

```java
findFirst()
findAny()
```

Both return:

```java
Optional<T>
```

because the stream may not contain any element.

---

# 9. findFirst()

## 9.1 Definition

`findFirst()` returns the **first element according to the stream's encounter order**, if one exists.

```java
Optional<T> findFirst()
```

Example:

```java
List<Integer> numbers = List.of(10, 20, 30, 40);

Optional<Integer> result = numbers.stream()
        .findFirst();

System.out.println(result);
```

Output:

```text
Optional[10]
```

---

## 9.2 Encounter Order

For an ordered stream:

```java
List<Integer> numbers = List.of(10, 20, 30, 40);
```

the encounter order is:

```text
10 → 20 → 30 → 40
```

Therefore:

```java
numbers.stream()
        .findFirst();
```

returns:

```text
10
```

---

## 9.3 With filter()

`findFirst()` becomes particularly useful with filtering.

```java
Optional<Integer> result = numbers.stream()
        .filter(n -> n > 20)
        .findFirst();
```

Execution:

```text
10 -> filter false
20 -> filter false
30 -> filter true
          ↓
        STOP
```

Result:

```text
Optional[30]
```

---

# 10. findAny()

## 10.1 Definition

`findAny()` returns **some element** from the stream, if one exists.

```java
Optional<T> findAny()
```

Example:

```java
Optional<Integer> result = numbers.stream()
        .findAny();
```

For a sequential ordered stream, it will commonly return the first element, but **you should not rely on that behavior as the semantic guarantee**.

The contract only requires that an element be returned if one is available.

---

# 11. findFirst() vs findAny()

This is an important interview topic.

| Feature                     | `findFirst()`                | `findAny()`                |
| --------------------------- | ---------------------------- | -------------------------- |
| Return type                 | `Optional<T>`                | `Optional<T>`              |
| Guarantees first element    | Yes, for ordered streams     | No                         |
| Short-circuiting            | Yes                          | Yes                        |
| Useful for ordered result   | Yes                          | No                         |
| Useful for parallel streams | Potentially more constrained | Potentially more efficient |

Example:

```java
Optional<User> user = users.stream()
        .filter(User::isActive)
        .findFirst();
```

This means:

> Find the first active user according to encounter order.

Whereas:

```java
Optional<User> user = users.parallelStream()
        .filter(User::isActive)
        .findAny();
```

means:

> Find any active user; I don't care which one.

This distinction can matter significantly in parallel processing.

---

# 12. Match Operations vs Find Operations

These operations solve different problems.

### Match

You only care about a condition:

```java
boolean exists = users.stream()
        .anyMatch(User::isActive);
```

### Find

You need the actual object:

```java
Optional<User> user = users.stream()
        .filter(User::isActive)
        .findFirst();
```

Conceptually:

```text
anyMatch()
    └── "Does it exist?"

findFirst()
    └── "Give me the element."
```

---

# 13. Empty Streams

Match operations return boolean values even when the stream is empty.

This is important.

## anyMatch()

```java
List<Integer> numbers = List.of();

boolean result = numbers.stream()
        .anyMatch(n -> n > 0);
```

Result:

```text
false
```

There is no element satisfying the condition.

---

## allMatch()

```java
boolean result = numbers.stream()
        .allMatch(n -> n > 0);
```

Result:

```text
true
```

This can initially seem surprising.

This behavior follows the mathematical concept of **vacuous truth**:

> A condition is considered true for all elements when there are no counterexamples.

---

## noneMatch()

```java
boolean result = numbers.stream()
        .noneMatch(n -> n > 0);
```

Result:

```text
true
```

There is no element that violates the condition.

---

## findFirst() / findAny()

For an empty stream:

```java
Optional<Integer> result = numbers.stream()
        .findFirst();
```

Result:

```text
Optional.empty
```

This is why these methods return `Optional<T>` rather than `T`.

---

# 14. Short-Circuiting

Match and find operations are **short-circuiting terminal operations**.

Short-circuiting means:

> The operation can stop processing the stream as soon as the final result is known.

Examples:

```java
anyMatch()
allMatch()
noneMatch()
findFirst()
findAny()
```

Example:

```java
boolean result = numbers.stream()
        .anyMatch(n -> n == 5);
```

If the stream is:

```text
1 2 3 4 5 6 7 8 9
```

processing can stop at:

```text
1 → false
2 → false
3 → false
4 → false
5 → true
       ↓
      STOP
```

---

# 15. Match Operations with filter()

Avoid unnecessary operations when a direct match operation expresses the requirement.

Instead of:

```java
boolean exists = users.stream()
        .filter(User::isActive)
        .count() > 0;
```

prefer:

```java
boolean exists = users.stream()
        .anyMatch(User::isActive);
```

Why?

Because `count()` may require processing the entire stream, while `anyMatch()` can stop as soon as it finds a matching element.

---

# 16. Match Operations with Expensive Predicates

Consider:

```java
boolean result = users.stream()
        .anyMatch(user -> expensiveValidation(user));
```

If the first element matches:

```text
user1 → expensiveValidation() → true
                                      ↓
                                    STOP
```

The remaining elements are never evaluated.

This can provide significant performance benefits when:

* The stream is large.
* The matching element occurs early.
* The predicate is expensive.
* The operation is I/O-free and deterministic.

---

# 17. Combining Match Operations with filter()

You can combine conditions directly.

Instead of:

```java
boolean result = users.stream()
        .filter(User::isActive)
        .anyMatch(User::isAdmin);
```

you can write:

```java
boolean result = users.stream()
        .anyMatch(user -> user.isActive() && user.isAdmin());
```

Both can be correct, but the second version can be simpler when the filtering step has no independent meaning.

---

# 18. Combining Find Operations with filter()

A common pattern is:

```java
Optional<User> user = users.stream()
        .filter(User::isActive)
        .findFirst();
```

This can be read as:

```text
users
   ↓
keep active users
   ↓
find the first one
   ↓
Optional<User>
```

This is one of the most common Stream API patterns in Java applications.

---

# 19. Optional Handling

Because `findFirst()` and `findAny()` return `Optional<T>`, avoid directly calling:

```java
optional.get();
```

without checking whether a value exists.

Prefer:

```java
users.stream()
        .filter(User::isActive)
        .findFirst()
        .ifPresent(System.out::println);
```

Or:

```java
User user = users.stream()
        .filter(User::isActive)
        .findFirst()
        .orElse(defaultUser);
```

Or:

```java
User user = users.stream()
        .filter(User::isActive)
        .findFirst()
        .orElseThrow();
```

The appropriate choice depends on the business requirement.

---

# 20. Primitive Streams

Match operations are also available on primitive streams.

Example:

```java
boolean result = IntStream.of(1, 2, 3, 4, 5)
        .anyMatch(n -> n > 3);
```

Similarly:

```java
IntStream.of(2, 4, 6)
        .allMatch(n -> n % 2 == 0);
```

```java
IntStream.of(1, 3, 5)
        .noneMatch(n -> n % 2 == 0);
```

And:

```java
OptionalInt result = IntStream.of(10, 20, 30)
        .findFirst();
```

Primitive streams use specialized Optional types:

```text
OptionalInt
OptionalLong
OptionalDouble
```

This avoids unnecessary boxing in many cases.

---

# 21. Parallel Streams

Match and find operations behave differently when parallel streams are involved.

Example:

```java
Optional<User> user = users.parallelStream()
        .filter(User::isActive)
        .findAny();
```

Because `findAny()` does not require the first element, different parallel tasks can search independently and one matching result can be returned.

This makes `findAny()` a natural candidate when:

```text
Order does not matter
        +
Parallel execution is useful
```

---

# 22. findFirst() with Parallel Streams

Consider:

```java
Optional<User> user = users.parallelStream()
        .filter(User::isActive)
        .findFirst();
```

The operation still needs to respect the encounter-order semantics of an ordered stream.

Therefore, maintaining "first" can require additional coordination compared with simply finding any matching element.

This is one reason why:

```java
findAny()
```

can offer more freedom for parallel execution.

---

# 23. Side Effects in Match Predicates

Avoid side effects inside predicates.

Bad:

```java
List<User> matchedUsers = new ArrayList<>();

users.stream()
        .anyMatch(user -> {
            if (user.isActive()) {
                matchedUsers.add(user);
                return true;
            }
            return false;
        });
```

The predicate is now doing two things:

```text
1. Determining whether the condition is true
2. Mutating external state
```

This makes the code harder to reason about and can become dangerous with parallel streams.

Prefer separating the concerns:

```java
Optional<User> user = users.stream()
        .filter(User::isActive)
        .findFirst();
```

---

# 24. Common Mistakes

## Mistake 1: Using count() instead of anyMatch()

Avoid:

```java
boolean exists = users.stream()
        .filter(User::isActive)
        .count() > 0;
```

Prefer:

```java
boolean exists = users.stream()
        .anyMatch(User::isActive);
```

---

## Mistake 2: Assuming findAny() means first

Do not write code that depends on:

```java
findAny()
```

returning the first element.

If order matters:

```java
findFirst()
```

---

## Mistake 3: Calling get() blindly

Avoid:

```java
User user = users.stream()
        .findFirst()
        .get();
```

The stream may be empty.

Prefer:

```java
User user = users.stream()
        .findFirst()
        .orElseThrow();
```

when absence should be treated as an error.

---

## Mistake 4: Processing the entire stream unnecessarily

Avoid:

```java
List<User> activeUsers = users.stream()
        .filter(User::isActive)
        .toList();

boolean exists = !activeUsers.isEmpty();
```

If you only need to know whether an active user exists:

```java
boolean exists = users.stream()
        .anyMatch(User::isActive);
```

---

## Mistake 5: Using parallel streams without understanding ordering

Do not assume:

```java
parallelStream().findFirst()
```

and:

```java
parallelStream().findAny()
```

have equivalent semantics.

They have different guarantees.

---

# 25. Performance Considerations

Match and find operations can be efficient because they are short-circuiting.

For example:

```java
users.stream()
        .anyMatch(User::isActive);
```

can have best-case behavior close to:

```text
O(1)
```

if the first element matches.

Worst-case:

```text
O(n)
```

if no element matches or the matching element is near the end.

Similarly:

```text
anyMatch   → best case O(1), worst case O(n)
allMatch   → best case O(1), worst case O(n)
noneMatch  → best case O(1), worst case O(n)
findFirst  → potentially O(1), worst case O(n)
findAny    → potentially O(1), worst case O(n)
```

The actual performance depends on:

* Stream source
* Predicate complexity
* Encounter order
* Sequential vs parallel execution
* Cost of accessing elements
* Splitting behavior for parallel streams

---

# 26. Complexity Does Not Tell the Whole Story

Two operations can both be `O(n)` but have very different runtime characteristics.

For example:

```java
users.stream()
        .anyMatch(User::isActive);
```

may stop after one element.

Whereas:

```java
users.stream()
        .filter(User::isActive)
        .count();
```

generally needs to inspect the entire stream to determine the count.

Therefore:

> Algorithmic complexity alone is not enough. Understand the execution semantics and short-circuiting behavior.

---

# 27. Real-World Examples

## Check whether a user exists

```java
boolean exists = users.stream()
        .anyMatch(user -> user.getId().equals(userId));
```

---

## Check whether all transactions succeeded

```java
boolean successful = transactions.stream()
        .allMatch(Transaction::isSuccessful);
```

---

## Check whether there are no failed transactions

```java
boolean noFailures = transactions.stream()
        .noneMatch(Transaction::isFailed);
```

---

## Find the first active user

```java
Optional<User> user = users.stream()
        .filter(User::isActive)
        .findFirst();
```

---

## Find any available server

```java
Optional<Server> server = servers.stream()
        .filter(Server::isAvailable)
        .findAny();
```

`findAny()` is appropriate when the business requirement is:

> Any available server is acceptable.

---

# 28. anyMatch() vs findFirst()

Consider:

```java
users.stream()
        .filter(User::isActive)
        .findFirst();
```

versus:

```java
users.stream()
        .anyMatch(User::isActive);
```

The first answers:

```text
Which is the first active user?
```

The second answers:

```text
Does an active user exist?
```

Use the operation that matches the actual business requirement.

---

# 29. anyMatch() vs count()

### Bad abstraction

```java
boolean exists = users.stream()
        .filter(User::isActive)
        .count() > 0;
```

### Better abstraction

```java
boolean exists = users.stream()
        .anyMatch(User::isActive);
```

The second communicates intent more clearly and can short-circuit.

---

# 30. Match Operations and Logical Operators

The three match operations have useful logical interpretations.

For a predicate `P`:

```text
anyMatch(P)
    ≈ exists x such that P(x)

allMatch(P)
    ≈ for every x, P(x)

noneMatch(P)
    ≈ there does not exist x such that P(x)
```

There is also a useful relationship:

```text
noneMatch(P)
    ≈ allMatch(!P)
```

For example:

```java
numbers.stream()
        .noneMatch(n -> n < 0);
```

is logically equivalent to:

```java
numbers.stream()
        .allMatch(n -> n >= 0);
```

assuming the predicates are exact logical complements.

---

# 31. Important Behavioral Details

Match and find operations are:

* Terminal operations
* Short-circuiting
* Generally lazy until execution begins
* Capable of stopping before consuming the entire stream
* Sensitive to stream ordering for operations such as `findFirst()`
* Safe to use with immutable/stateless predicates
* Potentially affected by parallel execution

---

# 32. Interview Questions

## SDE-1

### Q1. What is `anyMatch()`?

`anyMatch()` checks whether at least one element satisfies a predicate and returns a boolean.

### Q2. What is the difference between `anyMatch()` and `allMatch()`?

```text
anyMatch() → at least one element matches
allMatch() → every element matches
```

### Q3. What does `noneMatch()` do?

It returns `true` when no element satisfies the predicate.

### Q4. What does `findFirst()` return?

It returns the first element according to encounter order wrapped in an `Optional`.

### Q5. Why does `findFirst()` return Optional?

Because the stream may contain no elements.

### Q6. Are match operations terminal operations?

Yes.

### Q7. Are match and find operations short-circuiting?

Yes.

---

# 33. SDE-2 Interview Questions

### Q1. Why is `anyMatch()` generally preferable to `filter().count() > 0`?

Because `anyMatch()` directly expresses the existence requirement and can stop as soon as a matching element is found.

### Q2. What is the difference between `findFirst()` and `findAny()`?

`findFirst()` respects encounter order for ordered streams, while `findAny()` can return any matching element.

### Q3. Why can `findAny()` be useful with parallel streams?

Because it does not require preserving the first matching element, giving the implementation more freedom to return a result from whichever parallel computation finds one.

### Q4. What happens when `allMatch()` is called on an empty stream?

It returns `true`.

### Q5. What happens when `anyMatch()` is called on an empty stream?

It returns `false`.

### Q6. What happens when `noneMatch()` is called on an empty stream?

It returns `true`.

### Q7. Why are match operations called short-circuiting?

Because they can stop processing once the final result is known.

### Q8. Can `findFirst()` return null?

No. It returns an `Optional<T>`. A non-null stream element is required for the result.

---

# 34. SDE-3 Interview Questions

### Q1. Why can `findAny()` be more suitable than `findFirst()` in parallel processing?

Because `findAny()` does not require maintaining encounter-order semantics for the selected result. This allows the parallel implementation greater freedom to return an available match.

### Q2. What is the performance advantage of short-circuiting operations?

They may avoid processing the remainder of a potentially large stream once the result is known.

### Q3. Why should predicates used in parallel streams generally avoid shared mutable state?

Because multiple threads may evaluate the predicate concurrently, creating race conditions and visibility issues when external mutable state is accessed.

### Q4. Why might `parallelStream().findFirst()` be less attractive than `parallelStream().findAny()`?

`findFirst()` must preserve the first-element semantics of an ordered stream, which can require additional coordination. `findAny()` has weaker ordering requirements.

### Q5. Does short-circuiting guarantee that every preceding operation is executed only once?

No. Stream execution semantics, especially with parallel pipelines, should not be treated as an imperative one-element-at-a-time algorithm. Intermediate operations form a pipeline whose execution is determined by the stream implementation and terminal operation.

### Q6. Should `anyMatch()` always be preferred over a loop?

No.

A traditional loop can sometimes be clearer, especially when:

* Multiple conditions are involved.
* Complex control flow is required.
* Early returns have complicated semantics.
* Debugging the logic is easier imperatively.
* Stream composition provides no meaningful benefit.

---

# 35. Common Interview Traps

### Trap 1

```java
List.of().stream().allMatch(x -> false);
```

Answer:

```text
true
```

because there is no element that violates the requirement.

---

### Trap 2

```java
numbers.stream()
       .findAny();
```

Question:

> Does this always return the first element?

Answer:

**No.**

The API does not guarantee the first element.

---

### Trap 3

```java
users.stream()
     .filter(User::isActive)
     .count() > 0;
```

Question:

> Is this equivalent to `anyMatch()`?

Logically, yes for checking existence, but `anyMatch()` is the more direct operation and can short-circuit.

---

### Trap 4

```java
users.parallelStream()
     .findFirst();
```

Question:

> Does parallel execution mean it can return any element?

No.

For an ordered stream, `findFirst()` still has first-element semantics.

---

# 36. Quick Revision

```text
anyMatch()
    → At least one matches
    → boolean
    → short-circuiting

allMatch()
    → Every element matches
    → boolean
    → short-circuiting

noneMatch()
    → No element matches
    → boolean
    → short-circuiting

findFirst()
    → First element according to encounter order
    → Optional<T>
    → short-circuiting

findAny()
    → Any element
    → Optional<T>
    → short-circuiting
```

### Empty Stream

```text
anyMatch()  → false
allMatch()  → true
noneMatch() → true
findFirst() → Optional.empty()
findAny()   → Optional.empty()
```

### Key Rule

```text
Need boolean?
    ↓
Use match operations

Need an element?
    ↓
Use find operations

Need the first element?
    ↓
findFirst()

Order does not matter?
    ↓
findAny()
```

---

# 37. Key Takeaways

1. `anyMatch()`, `allMatch()`, and `noneMatch()` answer boolean questions.
2. `findFirst()` and `findAny()` return elements through `Optional`.
3. All five are terminal operations.
4. All five are short-circuiting operations.
5. `anyMatch()` is preferable to `filter().count() > 0` when checking existence.
6. `findFirst()` respects encounter order for ordered streams.
7. `findAny()` does not guarantee the first element.
8. `findAny()` can provide more flexibility in parallel streams.
9. Empty-stream behavior is important, especially for `allMatch()` and `noneMatch()`.
10. Avoid side effects inside predicates.
11. Choose the operation based on the business requirement rather than simply replacing loops with streams.
12. Understanding short-circuiting is important for both correctness and performance.

---

## 38. Related Topics

* [Stream API Fundamentals](17-Stream-API-Fundamentals.md)
* [Stream Operations](18-Stream-Operations.md)
* [Intermediate vs Terminal Operations](19-Intermediate-vs-Terminal-Operations.md)
* [Map, Filter and Reduce](20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](21-FlatMap-and-Nested-Data.md)
* [Optional Fundamentals](../04-Optional/33-Optional-Fundamentals.md)
* [Parallel Streams](31-Parallel-Streams.md)
* [Stream Performance and Pitfalls](32-Stream-Performance-and-Pitfalls.md)

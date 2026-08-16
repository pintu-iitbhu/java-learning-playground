# Optional Operations

## 1. Overview

`Optional<T>` provides a set of operations for:

* Checking whether a value exists
* Consuming a value
* Transforming a value
* Filtering a value
* Providing fallback values
* Throwing exceptions when a value is absent
* Combining optional computations

The key idea is to work with the value **without manually performing repeated `null` checks**.

```text
Optional<T>
    │
    ├── Inspect
    │     ├── isPresent()
    │     └── isEmpty()
    │
    ├── Consume
    │     ├── ifPresent()
    │     └── ifPresentOrElse()
    │
    ├── Transform
    │     ├── map()
    │     ├── flatMap()
    │     └── filter()
    │
    ├── Retrieve
    │     ├── get()
    │     ├── orElse()
    │     ├── orElseGet()
    │     └── orElseThrow()
    │
    └── Combine
          └── or()
```

---

## 2. Optional Operation Categories

| Category             | Operations                                          |
| -------------------- | --------------------------------------------------- |
| Creation             | `of()`, `ofNullable()`, `empty()`                   |
| Inspection           | `isPresent()`, `isEmpty()`                          |
| Consumption          | `ifPresent()`, `ifPresentOrElse()`                  |
| Transformation       | `map()`, `flatMap()`                                |
| Filtering            | `filter()`                                          |
| Retrieval            | `get()`, `orElse()`, `orElseGet()`, `orElseThrow()` |
| Alternative Optional | `or()`                                              |
| Conversion           | `stream()`                                          |

---

## 3. `isPresent()`

`isPresent()` checks whether the Optional contains a value.

```java
Optional<String> name = Optional.of("Pintu");

if (name.isPresent()) {
    System.out.println("Value exists");
}
```

Output:

```text
Value exists
```

For an empty Optional:

```java
Optional<String> name = Optional.empty();

System.out.println(name.isPresent());
```

Output:

```text
false
```

### Important

Although `isPresent()` is useful, this pattern is usually discouraged:

```java
if (optional.isPresent()) {
    String value = optional.get();
    // ...
}
```

Prefer:

```java
optional.ifPresent(value -> {
    // ...
});
```

when you only need to perform an action when the value exists.

---

## 4. `isEmpty()`

`isEmpty()` returns `true` when the Optional contains no value.

```java
Optional<String> name = Optional.empty();

if (name.isEmpty()) {
    System.out.println("No name available");
}
```

Output:

```text
No name available
```

`isEmpty()` was introduced in **Java 11**.

It is logically equivalent to:

```java
!optional.isPresent()
```

but is more readable when expressing the empty case.

---

## 5. `ifPresent()`

`ifPresent()` executes a `Consumer` if a value exists.

```java
Optional<String> name = Optional.of("Pintu");

name.ifPresent(value ->
        System.out.println("Name: " + value)
);
```

Output:

```text
Name: Pintu
```

If the Optional is empty:

```java
Optional<String> name = Optional.empty();

name.ifPresent(value ->
        System.out.println(value)
);
```

Nothing is executed.

### Method Reference

```java
name.ifPresent(System.out::println);
```

This is equivalent to:

```java
name.ifPresent(value -> System.out.println(value));
```

---

## 6. `ifPresentOrElse()`

Java 9 introduced `ifPresentOrElse()`.

It allows both the present and empty cases to be handled.

```java
Optional<String> name = Optional.of("Pintu");

name.ifPresentOrElse(
        value -> System.out.println("Found: " + value),
        () -> System.out.println("Name not found")
);
```

Output:

```text
Found: Pintu
```

For an empty Optional:

```java
Optional<String> name = Optional.empty();

name.ifPresentOrElse(
        value -> System.out.println("Found: " + value),
        () -> System.out.println("Name not found")
);
```

Output:

```text
Name not found
```

### Functional Interfaces Used

Conceptually:

```java
void ifPresentOrElse(
        Consumer<? super T> action,
        Runnable emptyAction
);
```

Therefore:

```text
Value present
    ↓
Consumer<T>

Value absent
    ↓
Runnable
```

---

## 7. `map()`

`map()` transforms the value inside the Optional.

Suppose:

```java
Optional<String> name = Optional.of("pintu");
```

We can transform it:

```java
Optional<String> upperName =
        name.map(String::toUpperCase);
```

Result:

```text
Optional[PINTU]
```

Conceptually:

```text
Optional<T>
    │
    │ map()
    ↓
Optional<R>
```

For example:

```text
Optional["pintu"]
       ↓
String::toUpperCase
       ↓
Optional["PINTU"]
```

---

## 8. `map()` With Different Types

The input and output types don't have to be the same.

```java
Optional<String> name = Optional.of("Pintu");

Optional<Integer> length =
        name.map(String::length);
```

Result:

```text
Optional[5]
```

The transformation is:

```text
String → Integer
```

Therefore:

```java
Optional<T>
        ↓
Function<T, R>
        ↓
Optional<R>
```

---

## 9. `map()` With Empty Optional

If the Optional is empty, the mapping function is not executed.

```java
Optional<String> name = Optional.empty();

Optional<Integer> length =
        name.map(String::length);
```

Result:

```text
Optional.empty
```

Conceptually:

```text
Optional.empty
      ↓
     map()
      ↓
Optional.empty
```

The empty state propagates through the pipeline.

---

## 10. `map()` and Null Results

If the mapping function returns `null`, the result becomes an empty Optional.

```java
Optional<String> name = Optional.of("Pintu");

Optional<String> result =
        name.map(value -> null);
```

Result:

```text
Optional.empty
```

Conceptually:

```text
Optional["Pintu"]
       ↓
 mapper
       ↓
     null
       ↓
Optional.empty
```

This is one reason `map()` is convenient for null-producing transformations.

---

## 11. `filter()`

`filter()` keeps the value only when the supplied predicate returns `true`.

```java
Optional<String> name = Optional.of("Pintu");

Optional<String> result =
        name.filter(value -> value.length() > 3);
```

Result:

```text
Optional[Pintu]
```

If the predicate fails:

```java
Optional<String> result =
        name.filter(value -> value.length() > 10);
```

Result:

```text
Optional.empty
```

---

## 12. `filter()` Execution Model

The behavior can be visualized as:

```text
Optional<T>
     │
     ├── empty
     │     ↓
     │  Optional.empty
     │
     └── value
           ↓
        Predicate
           │
       ┌───┴───┐
       │       │
     true    false
       │       │
       ↓       ↓
    value    empty
```

Example:

```java
Optional<Integer> number = Optional.of(10);

Optional<Integer> result =
        number.filter(n -> n % 2 == 0);
```

Result:

```text
Optional[10]
```

---

## 13. `filter()` With Empty Optional

The predicate is not executed when the Optional is empty.

```java
Optional<Integer> number = Optional.empty();

Optional<Integer> result =
        number.filter(n -> n > 10);
```

Result:

```text
Optional.empty
```

This is another example of Optional's short-circuiting behavior.

---

## 14. `flatMap()`

`flatMap()` is used when the mapping function itself returns an Optional.

Suppose:

```java
Optional<User> user;
```

and:

```java
Optional<Address> findAddress(User user);
```

Using `map()`:

```java
Optional<Optional<Address>> result =
        user.map(this::findAddress);
```

This produces:

```text
Optional
    ↓
Optional
    ↓
Address
```

This nested structure is usually undesirable.

Instead:

```java
Optional<Address> result =
        user.flatMap(this::findAddress);
```

Now:

```text
Optional<User>
      ↓
flatMap()
      ↓
Optional<Address>
```

---

## 15. `map()` vs `flatMap()`

This is one of the most important Optional interview questions.

### `map()`

Use when:

```text
T → R
```

Example:

```java
Optional<String> name =
        user.map(User::getName);
```

Conceptually:

```text
Optional<T>
    ↓
Function<T, R>
    ↓
Optional<R>
```

### `flatMap()`

Use when:

```text
T → Optional<R>
```

Example:

```java
Optional<Address> address =
        user.flatMap(this::findAddress);
```

Conceptually:

```text
Optional<T>
    ↓
Function<T, Optional<R>>
    ↓
Optional<R>
```

### Quick Rule

```text
map:
T → R

flatMap:
T → Optional<R>
```

---

## 16. Chaining `map()`

Multiple transformations can be chained.

```java
Optional<String> result =
        Optional.of("pintu")
                .map(String::toUpperCase)
                .map(value -> value + "@gmail.com");
```

Result:

```text
Optional[PINTU@gmail.com]
```

Conceptually:

```text
"pintu"
   ↓
"PINTU"
   ↓
"PINTU@gmail.com"
```

---

## 17. Chaining `filter()` and `map()`

Operations can be combined.

```java
Optional<String> result =
        Optional.of("Pintu")
                .filter(name -> name.length() > 3)
                .map(String::toUpperCase);
```

Pipeline:

```text
Optional["Pintu"]
       ↓
filter(length > 3)
       ↓
Optional["Pintu"]
       ↓
map(toUpperCase)
       ↓
Optional["PINTU"]
```

If the filter fails:

```text
Optional.empty
```

The subsequent `map()` is skipped.

---

## 18. `orElse()`

`orElse()` returns the contained value if present, otherwise the supplied fallback.

```java
Optional<String> name = Optional.empty();

String result = name.orElse("Unknown");
```

Result:

```text
Unknown
```

If present:

```java
Optional<String> name = Optional.of("Pintu");

String result = name.orElse("Unknown");
```

Result:

```text
Pintu
```

---

## 19. `orElse()` Is Eager

This is a very important detail.

Consider:

```java
String result =
        optional.orElse(createDefaultValue());
```

The argument:

```java
createDefaultValue()
```

is evaluated before `orElse()` receives it.

Therefore, even if the Optional contains a value, the default expression is evaluated.

Example:

```java
private static String createDefaultValue() {
    System.out.println("Creating default");
    return "Unknown";
}
```

```java
Optional<String> name = Optional.of("Pintu");

String result = name.orElse(createDefaultValue());
```

Output:

```text
Creating default
```

Even though the result is:

```text
Pintu
```

---

## 20. `orElseGet()`

`orElseGet()` accepts a `Supplier` and evaluates it only when the Optional is empty.

```java
Optional<String> name = Optional.of("Pintu");

String result =
        name.orElseGet(() -> createDefaultValue());
```

`createDefaultValue()` is not called.

For an empty Optional:

```java
Optional<String> name = Optional.empty();

String result =
        name.orElseGet(() -> createDefaultValue());
```

Now the supplier is executed.

### Execution Model

```text
orElse()
    ↓
Evaluate fallback
    ↓
Return Optional value if present


orElseGet()
    ↓
Check Optional
    ↓
Present ─────→ return value
    │
    └─ Empty ─→ execute Supplier
```

---

## 21. `orElse()` vs `orElseGet()`

| Feature             | `orElse()`       | `orElseGet()`         |
| ------------------- | ---------------- | --------------------- |
| Fallback type       | Value            | Supplier              |
| Evaluation          | Eager            | Lazy                  |
| Default computation | Always evaluated | Only when empty       |
| Good for            | Cheap defaults   | Expensive computation |
| Lambda required     | No               | Usually yes           |

Example:

```java
optional.orElse("Unknown");
```

versus:

```java
optional.orElseGet(() -> loadDefaultUser());
```

---

## 22. `orElseThrow()`

`orElseThrow()` returns the value if present.

If empty, it throws an exception.

```java
Optional<String> name = Optional.empty();

String result = name.orElseThrow();
```

This throws:

```text
NoSuchElementException
```

---

## 23. `orElseThrow(Supplier)`

You can provide a custom exception.

```java
User user = userRepository.findById(id)
        .orElseThrow(() ->
                new UserNotFoundException(id)
        );
```

Conceptually:

```text
Optional<User>
      │
      ├── Present → User
      │
      └── Empty   → throw exception
```

This is often preferable to:

```java
if (optional.isEmpty()) {
    throw new UserNotFoundException(id);
}

return optional.get();
```

---

## 24. `or()`

Java 9 introduced `or()`.

It allows an alternative Optional to be supplied if the current Optional is empty.

Example:

```java
Optional<User> user =
        primaryRepository.findById(id)
                .or(() -> secondaryRepository.findById(id));
```

Behavior:

```text
Primary repository
       │
       ├── User found
       │      ↓
       │    return
       │
       └── Empty
              ↓
       Secondary repository
```

This is different from `orElse()`.

### `orElse()`

Returns a value:

```java
optional.orElse(defaultUser);
```

### `or()`

Returns another Optional:

```java
optional.or(() -> anotherOptional);
```

---

## 25. `or()` vs `orElse()`

```java
Optional<User> user =
        primary.findById(id)
                .or(() -> backup.findById(id));
```

The result is:

```text
Optional<User>
```

Whereas:

```java
User user =
        primary.findById(id)
                .orElse(defaultUser);
```

The result is:

```text
User
```

So:

```text
or()
    Optional<T> → Optional<T>

orElse()
    Optional<T> → T
```

---

## 26. `orElseThrow()` vs `orElse()`

Use:

```java
optional.orElse(defaultValue);
```

when absence should produce a fallback value.

Use:

```java
optional.orElseThrow(...);
```

when absence represents an invalid or exceptional condition.

Example:

```java
String displayName =
        user.map(User::getName)
            .orElse("Guest");
```

But:

```java
User user =
        repository.findById(id)
                  .orElseThrow(() ->
                          new UserNotFoundException(id));
```

---

## 27. `get()`

`get()` directly returns the contained value.

```java
Optional<String> name = Optional.of("Pintu");

String value = name.get();
```

However, if empty:

```java
Optional<String> name = Optional.empty();

name.get();
```

throws:

```text
NoSuchElementException
```

### Recommendation

Avoid:

```java
optional.get();
```

unless the code has a strong invariant guaranteeing presence.

Prefer:

```java
orElse()
orElseGet()
orElseThrow()
ifPresent()
map()
flatMap()
```

depending on the use case.

---

## 28. `stream()`

Java 9 introduced:

```java
Optional.stream()
```

It converts an Optional into a Stream.

If present:

```java
Optional<String> name = Optional.of("Pintu");

name.stream();
```

Conceptually:

```text
Optional["Pintu"]
       ↓ stream()
Stream["Pintu"]
```

If empty:

```text
Optional.empty
       ↓ stream()
Stream.empty
```

This becomes useful when combining Optional values with Stream pipelines.

---

## 29. Optional `stream()` With Collections

Consider:

```java
List<User> users = ...
```

Suppose:

```java
Optional<User> findUser(User user)
```

We can flatten Optional values:

```java
List<User> result =
        users.stream()
                .map(this::findUser)
                .flatMap(Optional::stream)
                .toList();
```

Pipeline:

```text
List<User>
    ↓
Stream<User>
    ↓ map()
Stream<Optional<User>>
    ↓
flatMap(Optional::stream)
    ↓
Stream<User>
    ↓
List<User>
```

This is a powerful combination of:

```text
Stream
+
Optional
+
flatMap
```

---

## 30. Combining Multiple Optional Operations

A realistic example:

```java
Optional<String> city =
        userRepository.findById(id)
                .map(User::getAddress)
                .map(Address::getCity)
                .filter(cityName -> !cityName.isBlank())
                .map(String::trim);
```

The pipeline means:

```text
Find User
    ↓
Get Address
    ↓
Get City
    ↓
Ensure City is not blank
    ↓
Trim City
    ↓
Optional<String>
```

If any stage produces absence:

```text
Optional.empty()
```

is propagated.

---

## 31. Short-Circuiting Behavior

Optional operations generally stop processing once the value becomes empty.

Example:

```java
Optional<String> result =
        Optional.of("Pintu")
                .filter(name -> name.length() > 10)
                .map(String::toUpperCase)
                .map(name -> name + "!");
```

The filter fails:

```text
"Pintu"
   ↓
length > 10
   ↓
false
   ↓
Optional.empty()
```

Therefore:

```text
map(toUpperCase)
```

and:

```text
map(add "!") 
```

are not executed.

This is one of the main benefits of Optional chaining.

---

## 32. Optional Operations and Functional Interfaces

Many Optional operations use functional interfaces.

| Optional Operation      | Functional Interface       |
| ----------------------- | -------------------------- |
| `ifPresent()`           | `Consumer<T>`              |
| `ifPresentOrElse()`     | `Consumer<T>`, `Runnable`  |
| `map()`                 | `Function<T, R>`           |
| `flatMap()`             | `Function<T, Optional<R>>` |
| `filter()`              | `Predicate<T>`             |
| `orElseGet()`           | `Supplier<T>`              |
| `orElseThrow(Supplier)` | `Supplier<X>`              |
| `or()`                  | `Supplier<Optional<T>>`    |

This is an important connection between:

```text
Optional
+
Lambda Expressions
+
Functional Interfaces
```

---

## 33. Optional Operation Pipeline

A common functional-style pipeline looks like:

```java
Optional<String> result =
        Optional.ofNullable(user)
                .map(User::getAddress)
                .map(Address::getCity)
                .filter(city -> !city.isBlank())
                .map(String::trim)
                .orElse("Unknown");
```

The pipeline can be understood as:

```text
Optional<User>
      │
      ▼
    map()
      │
      ▼
Optional<Address>
      │
      ▼
    map()
      │
      ▼
Optional<String>
      │
      ▼
   filter()
      │
      ▼
Optional<String>
      │
      ▼
    map()
      │
      ▼
Optional<String>
      │
      ▼
  orElse()
      │
      ▼
String
```

This is essentially a small functional pipeline.

---

## 34. Common Mistakes

### Mistake 1 — `isPresent()` + `get()`

Avoid:

```java
if (user.isPresent()) {
    return user.get();
}
```

Prefer:

```java
return user.orElseThrow();
```

when absence should be an error.

---

### Mistake 2 — Using `orElse()` for expensive operations

Avoid:

```java
optional.orElse(loadFromDatabase());
```

Prefer:

```java
optional.orElseGet(() -> loadFromDatabase());
```

when the database call should happen only when necessary.

---

### Mistake 3 — Using `map()` when mapper returns Optional

Avoid:

```java
Optional<Optional<Address>> address =
        user.map(this::findAddress);
```

Prefer:

```java
Optional<Address> address =
        user.flatMap(this::findAddress);
```

---

### Mistake 4 — Overly long Optional chains

This:

```java
optional
    .map(...)
    .filter(...)
    .map(...)
    .flatMap(...)
    .map(...)
    .filter(...)
    .map(...)
    .orElse(...);
```

may technically be valid but difficult to understand.

If the chain becomes complex, extract meaningful methods.

---

### Mistake 5 — Using `ifPresent()` when a value is needed

Avoid:

```java
AtomicReference<User> result = new AtomicReference<>();

optional.ifPresent(result::set);
```

This is usually a sign that the wrong Optional operation was chosen.

Prefer:

```java
User result = optional.orElseThrow();
```

or:

```java
User result = optional.orElse(defaultUser);
```

---

## 35. Best Practices

### 1. Choose operations based on intent

```text
Need to check?
    → isPresent / isEmpty

Need to perform an action?
    → ifPresent / ifPresentOrElse

Need to transform?
    → map

Mapper already returns Optional?
    → flatMap

Need conditional retention?
    → filter

Need a default?
    → orElse / orElseGet

Need an exception?
    → orElseThrow

Need another Optional fallback?
    → or
```

---

### 2. Prefer method references when readable

Instead of:

```java
optional.map(user -> user.getName());
```

use:

```java
optional.map(User::getName);
```

when the method reference improves readability.

---

### 3. Keep Optional pipelines readable

Good:

```java
String city =
        userRepository.findById(id)
                .map(User::getAddress)
                .map(Address::getCity)
                .orElse("Unknown");
```

Avoid turning every piece of business logic into a giant chain.

---

### 4. Understand evaluation semantics

Especially remember:

```text
orElse()
    → eager

orElseGet()
    → lazy
```

This can affect:

* performance
* database calls
* network calls
* logging
* side effects

---

## 36. Performance Considerations

Optional operations are generally inexpensive for normal application code, but their semantics still matter.

### Eager fallback

```java
optional.orElse(expensiveOperation());
```

The expensive operation executes regardless of presence.

### Lazy fallback

```java
optional.orElseGet(() -> expensiveOperation());
```

The expensive operation executes only when needed.

### Long chains

Very long Optional chains can introduce:

* additional allocations
* harder debugging
* harder stack traces
* reduced readability

The goal should be:

> Use Optional to make the code clearer, not merely more functional.

---

## 37. Real-World Example

Consider a payment system where a transaction may have an optional merchant.

```java
Optional<Transaction> transaction =
        transactionRepository.findById(transactionId);
```

We want the merchant name.

```java
String merchantName =
        transaction
                .map(Transaction::getMerchant)
                .map(Merchant::getName)
                .filter(name -> !name.isBlank())
                .orElse("Unknown Merchant");
```

Pipeline:

```text
Transaction
     ↓
Merchant
     ↓
Merchant Name
     ↓
Validate
     ↓
Default
```

This avoids multiple explicit null checks.

---

## 38. Interview Questions

### SDE-1

1. What operations are available on Optional?
2. What does `isPresent()` do?
3. What does `isEmpty()` do?
4. What is `ifPresent()`?
5. What is `ifPresentOrElse()`?
6. What does `map()` do?
7. What does `filter()` do?
8. What does `get()` do?
9. What is `orElse()`?
10. What is `orElseGet()`?
11. What is `orElseThrow()`?
12. What happens when `get()` is called on an empty Optional?
13. What is the difference between `map()` and `flatMap()`?

### SDE-2

1. Why is `orElse()` eager?
2. Why is `orElseGet()` lazy?
3. When should `flatMap()` be used?
4. What happens when `map()` returns `null`?
5. How does Optional propagate an empty state through a chain?
6. What is the difference between `or()` and `orElse()`?
7. How does `Optional.stream()` work?
8. How can Optional be combined with Stream API?
9. Why is `isPresent()` followed by `get()` often considered an anti-pattern?
10. How would you choose between `orElse()`, `orElseGet()`, and `orElseThrow()`?
11. What functional interfaces are used by Optional operations?
12. How does `filter()` behave when the Optional is empty?
13. Are Optional operations lazy?
14. Which Optional operations can short-circuit?
15. How would you refactor nested null checks using Optional?

### SDE-3

1. What are the readability trade-offs of long Optional chains?
2. How can eager evaluation in `orElse()` cause production performance issues?
3. How could an Optional pipeline accidentally trigger expensive database or network operations?
4. How would you decide between Optional composition and traditional imperative control flow?
5. When can `flatMap()` make a design easier to compose?
6. How does Optional interact with functional programming principles?
7. How would you design an API that combines Optional with domain-specific error handling?
8. What are the limitations of Optional for complex business workflows?
9. How would you debug a deeply chained Optional pipeline?
10. When would you deliberately avoid Optional even when a value can be absent?

---

## 39. Quick Revision

```text
INSPECT
    isPresent()
    isEmpty()

CONSUME
    ifPresent()
    ifPresentOrElse()

TRANSFORM
    map()
    flatMap()

FILTER
    filter()

RETRIEVE
    get()
    orElse()
    orElseGet()
    orElseThrow()

ALTERNATIVE
    or()

STREAM
    stream()
```

### Most Important Rules

```text
map:
T → R

flatMap:
T → Optional<R>

filter:
T → T or empty

orElse:
eager fallback

orElseGet:
lazy fallback

orElseThrow:
throw when empty

or:
fallback Optional
```

---

## 40. Related Topics

* [Optional Fundamentals](./33-Optional-Fundamentals.md)
* [Optional Best Practices](./35-Optional-Best-Practices.md)
* [Optional Pitfalls](./36-Optional-Pitfalls.md)
* [Lambda Expressions](../11-Lambda-Expressions.md)
* [Functional Interfaces](../12-Functional-Interfaces.md)
* [Built-in Functional Interfaces](../13-Built-in-Functional-Interfaces.md)
* [Stream API Fundamentals](../17-Stream-API-Fundamentals.md)
* [Map, Filter and Reduce](../20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](../21-FlatMap-and-Nested-Data.md)

---

## 41. Key Takeaway

The most important thing is not memorizing every Optional method.

Understand **which operation matches which intent**:

```text
                Optional<T>
                     │
        ┌────────────┼────────────┐
        │            │            │
     Inspect      Transform     Consume
        │            │            │
   isPresent()     map()       ifPresent()
   isEmpty()       flatMap()   ifPresentOrElse()
                   filter()
        │
        ▼
     Retrieve
        │
   ┌────┼──────────┐
   │    │          │
orElse()      orElseGet()   orElseThrow()

        │
        ▼
   Alternative
        │
       or()
```

A strong understanding of Optional means being able to explain **the semantics, evaluation behavior, composition model, and appropriate use case** of each operation—not just its syntax.

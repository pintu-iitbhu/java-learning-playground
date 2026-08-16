# Optional Fundamentals

## 1. Overview

`Optional<T>` is a container object introduced in **Java 8** that may or may not contain a non-null value.

It is primarily designed to represent the **presence or absence of a value** explicitly, especially as a method return type.

Instead of returning:

```java
null
```

a method can return:

```java
Optional<T>
```

This makes the possibility of "no result" explicit in the API.

### Basic Example

```java
Optional<String> name = Optional.of("Pintu");
```

An `Optional` can contain:

```text
Optional<String>
       │
       ├── value present → "Pintu"
       │
       └── value absent  → empty
```

---

## 2. Why Does Optional Exist?

Before Java 8, methods commonly represented a missing result using `null`.

```java
public User findUserById(Long id) {
    // ...
    return null;
}
```

The caller then had to remember to check for `null`:

```java
User user = findUserById(10L);

if (user != null) {
    System.out.println(user.getName());
}
```

If the caller forgot the check:

```java
System.out.println(user.getName());
```

the application could throw:

```text
NullPointerException
```

`Optional` makes the absence of a value explicit:

```java
public Optional<User> findUserById(Long id) {
    // ...
}
```

The caller is now encouraged to explicitly handle both cases.

---

## 3. Core Concept

`Optional<T>` represents one of two states:

```text
┌─────────────────────┐
│      Optional<T>    │
├─────────────────────┤
│                     │
│  Value Present      │
│       OR            │
│  Value Absent       │
│                     │
└─────────────────────┘
```

### Present Value

```java
Optional<String> name = Optional.of("Pintu");
```

Conceptually:

```text
Optional
   ↓
"Pintu"
```

### Empty Optional

```java
Optional<String> name = Optional.empty();
```

Conceptually:

```text
Optional
   ↓
empty
```

---

## 4. Creating Optional

### 4.1 `Optional.of()`

Use `of()` when the value is guaranteed to be non-null.

```java
Optional<String> name = Optional.of("Pintu");
```

If the value is `null`:

```java
String name = null;

Optional<String> optionalName = Optional.of(name);
```

this throws:

```text
NullPointerException
```

Therefore:

```java
Optional.of(value)
```

means:

> "I know this value must not be null."

---

### 4.2 `Optional.ofNullable()`

Use `ofNullable()` when the value may be `null`.

```java
String name = getName();

Optional<String> optionalName = Optional.ofNullable(name);
```

If `name` is non-null:

```text
Optional["Pintu"]
```

If `name` is null:

```text
Optional.empty
```

Example:

```java
String name = null;

Optional<String> optionalName = Optional.ofNullable(name);

System.out.println(optionalName);
```

Output:

```text
Optional.empty
```

---

### 4.3 `Optional.empty()`

Creates an empty `Optional`.

```java
Optional<String> name = Optional.empty();
```

This represents:

```text
No value is present
```

---

## 5. `of()` vs `ofNullable()` vs `empty()`

| Method                       | Null Allowed? | Result                             |
| ---------------------------- | ------------- | ---------------------------------- |
| `Optional.of(value)`         | No            | Optional containing value          |
| `Optional.ofNullable(value)` | Yes           | Optional containing value or empty |
| `Optional.empty()`           | N/A           | Empty Optional                     |

Example:

```java
Optional.of("Java");
```

```java
Optional.ofNullable("Java");
```

```java
Optional.ofNullable(null);
```

```java
Optional.empty();
```

The first two contain `"Java"`.

The last two are empty.

---

## 6. Checking Whether a Value Exists

### 6.1 `isPresent()`

Returns `true` if a value exists.

```java
Optional<String> name = Optional.of("Pintu");

if (name.isPresent()) {
    System.out.println("Name exists");
}
```

Output:

```text
Name exists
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

---

### 6.2 `isEmpty()`

`isEmpty()` returns `true` when no value is present.

```java
Optional<String> name = Optional.empty();

if (name.isEmpty()) {
    System.out.println("Name is missing");
}
```

`isEmpty()` was introduced in **Java 11**.

---

## 7. Retrieving the Value

### 7.1 `get()`

`get()` returns the contained value.

```java
Optional<String> name = Optional.of("Pintu");

String value = name.get();

System.out.println(value);
```

Output:

```text
Pintu
```

However, calling `get()` on an empty Optional throws:

```text
NoSuchElementException
```

Example:

```java
Optional<String> name = Optional.empty();

String value = name.get();
```

Therefore, blindly using `get()` is generally discouraged.

### Interview Point

`Optional` is not useful if you simply replace:

```java
String value = nullableValue;
```

with:

```java
String value = optionalValue.get();
```

without handling the empty case.

---

## 8. Providing a Default Value

### 8.1 `orElse()`

Returns the contained value if present; otherwise returns the supplied default.

```java
Optional<String> name = Optional.empty();

String result = name.orElse("Unknown");

System.out.println(result);
```

Output:

```text
Unknown
```

If a value exists:

```java
Optional<String> name = Optional.of("Pintu");

String result = name.orElse("Unknown");
```

Result:

```text
Pintu
```

---

### 8.2 `orElseGet()`

`orElseGet()` accepts a `Supplier` that produces the fallback value.

```java
Optional<String> name = Optional.empty();

String result = name.orElseGet(() -> "Unknown");
```

This is useful when creating the fallback value is expensive.

---

## 9. `orElse()` vs `orElseGet()`

This is an important interview question.

Consider:

```java
String result = optional.orElse(createDefaultValue());
```

The expression:

```java
createDefaultValue()
```

is evaluated even when the Optional already contains a value.

With:

```java
String result = optional.orElseGet(() -> createDefaultValue());
```

the supplier is evaluated only when the Optional is empty.

Conceptually:

```text
orElse()
    ↓
default expression evaluated eagerly

orElseGet()
    ↓
default supplier evaluated lazily
```

Example:

```java
private static String createDefaultValue() {
    System.out.println("Creating default");
    return "Unknown";
}
```

```java
Optional<String> name = Optional.of("Pintu");

name.orElse(createDefaultValue());
```

prints:

```text
Creating default
```

Whereas:

```java
name.orElseGet(() -> createDefaultValue());
```

does not invoke `createDefaultValue()` because the value is already present.

### Rule

Use:

```java
orElse()
```

for simple, cheap defaults.

Use:

```java
orElseGet()
```

when the fallback computation is expensive, has side effects, or requires method execution.

---

## 10. Executing Logic When a Value Is Present

### `ifPresent()`

`ifPresent()` executes a `Consumer` when a value exists.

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

Method reference:

```java
name.ifPresent(System.out::println);
```

---

## 11. `ifPresentOrElse()`

Java 9 introduced:

```java
ifPresentOrElse()
```

It allows handling both cases.

```java
Optional<String> name = Optional.of("Pintu");

name.ifPresentOrElse(
        value -> System.out.println("Name: " + value),
        () -> System.out.println("Name not found")
);
```

If empty:

```java
Optional<String> name = Optional.empty();

name.ifPresentOrElse(
        value -> System.out.println("Name: " + value),
        () -> System.out.println("Name not found")
);
```

Output:

```text
Name not found
```

---

## 12. Transforming Optional Values

One of the most useful features of `Optional` is that it supports functional-style transformations.

### `map()`

`map()` transforms the value if it exists.

```java
Optional<String> name = Optional.of("pintu");

Optional<String> upperName =
        name.map(String::toUpperCase);
```

Result:

```text
Optional[PINTU]
```

Conceptually:

```text
Optional["pintu"]
       ↓ map()
Optional["PINTU"]
```

If the Optional is empty:

```text
Optional.empty
       ↓ map()
Optional.empty
```

The transformation is not executed.

---

## 13. `filter()`

`filter()` keeps the value only if the supplied predicate matches.

```java
Optional<String> name = Optional.of("Pintu");

Optional<String> result =
        name.filter(value -> value.length() > 3);
```

Result:

```text
Optional[Pintu]
```

If the condition fails:

```java
Optional<String> result =
        name.filter(value -> value.length() > 10);
```

Result:

```text
Optional.empty
```

Conceptually:

```text
Optional<T>
    │
    ├── predicate true  → Optional<T>
    │
    └── predicate false → Optional.empty()
```

---

## 14. `flatMap()`

`flatMap()` is useful when the mapping function itself returns an `Optional`.

Consider:

```java
Optional<User> user;
```

and:

```java
Optional<Address> getAddress(User user);
```

Using `map()`:

```java
Optional<Optional<Address>> result =
        user.map(this::getAddress);
```

This creates nested Optional:

```text
Optional
   ↓
Optional
   ↓
Address
```

Using `flatMap()`:

```java
Optional<Address> result =
        user.flatMap(this::getAddress);
```

This removes the unnecessary nesting.

```text
Optional<User>
      ↓ flatMap()
Optional<Address>
```

### Rule

Use:

```java
map()
```

when:

```text
T → R
```

Use:

```java
flatMap()
```

when:

```text
T → Optional<R>
```

---

## 15. Chaining Optional Operations

Optional becomes especially useful when several potentially missing values need to be accessed.

Suppose:

```java
class User {
    Address getAddress();
}

class Address {
    String getCity();
}
```

Instead of:

```java
if (user != null) {
    Address address = user.getAddress();

    if (address != null) {
        String city = address.getCity();

        if (city != null) {
            System.out.println(city);
        }
    }
}
```

we can write:

```java
Optional.ofNullable(user)
        .map(User::getAddress)
        .map(Address::getCity)
        .ifPresent(System.out::println);
```

Conceptually:

```text
User
 ↓
Address
 ↓
City
 ↓
Print
```

Each transformation preserves the absence state.

---

## 16. Returning Optional from Methods

A common and useful pattern is:

```java
public Optional<User> findUserById(Long id) {
    User user = userRepository.findById(id);

    return Optional.ofNullable(user);
}
```

Caller:

```java
Optional<User> user = findUserById(10L);

user.ifPresent(u ->
        System.out.println(u.getName())
);
```

Or:

```java
User user = findUserById(10L)
        .orElseThrow(() ->
                new UserNotFoundException(10L)
        );
```

This communicates through the API:

> A user may or may not exist.

---

## 17. Optional and Null

Optional does **not** eliminate `null` from Java.

It provides an abstraction for explicitly representing absence.

This is still possible:

```java
Optional<String> value = null;
```

But this is usually incorrect.

The preferred representation is:

```java
Optional<String> value = Optional.empty();
```

Think of the difference as:

```text
null Optional
     ↓
The Optional object itself does not exist

Optional.empty()
     ↓
The Optional exists but contains no value
```

---

## 18. Important Rules

### Rule 1 — Don't call `get()` blindly

Avoid:

```java
optional.get();
```

unless you have a strong guarantee that the value exists.

Prefer:

```java
optional.orElse(...)
```

```java
optional.orElseGet(...)
```

```java
optional.orElseThrow(...)
```

or:

```java
optional.ifPresent(...)
```

---

### Rule 2 — Don't use Optional as a replacement for every nullable variable

Avoid unnecessarily writing:

```java
Optional<String> name;
```

for ordinary local variables.

`Optional` is primarily intended to communicate optionality through APIs, particularly return values.

---

### Rule 3 — Don't use Optional for fields by default

Avoid:

```java
class User {
    private Optional<String> middleName;
}
```

unless there is a specific design reason.

For persistence models, DTOs, serialization, and frameworks, `Optional` fields can introduce unnecessary complexity.

Prefer representing the domain field naturally:

```java
class User {
    private String middleName;
}
```

and use `Optional` at the appropriate API boundary.

---

### Rule 4 — Don't use Optional for method parameters by default

Avoid:

```java
public void findUser(Optional<Long> id) {
}
```

Instead, generally prefer:

```java
public void findUser(Long id) {
}
```

and define clear validation or null-handling rules.

---

## 19. Optional Is Not a Collection

An `Optional<T>` represents:

```text
0 or 1 value
```

A collection represents:

```text
0 to N values
```

Therefore:

```java
Optional<User>
```

is appropriate for:

```text
Maybe one User
```

while:

```java
List<User>
```

is appropriate for:

```text
Zero or more Users
```

Do not return:

```java
Optional<List<User>>
```

just because a list may be empty.

Usually:

```java
List<User>
```

is sufficient.

An empty list already represents:

```text
No users
```

---

## 20. Optional and Exceptions

Optional is useful when absence is an **expected outcome**.

Example:

```java
Optional<User> findUserById(Long id)
```

A user not existing may be normal.

Exceptions are more appropriate for exceptional failures:

```text
Database unavailable
Network failure
Invalid system state
Unexpected infrastructure failure
```

For example:

```java
public Optional<User> findUserById(Long id) {
    // User may legitimately not exist
}
```

versus:

```java
throw new DatabaseConnectionException();
```

The distinction is:

```text
Expected absence
       ↓
Optional

Exceptional failure
       ↓
Exception
```

---

## 21. Optional in Functional Programming

`Optional` fits naturally with functional-style programming because operations can be composed without manually checking for `null`.

Example:

```java
Optional.ofNullable(user)
        .map(User::getAddress)
        .map(Address::getCity)
        .filter(city -> !city.isBlank())
        .ifPresent(System.out::println);
```

The pipeline represents:

```text
User
 ↓
Address
 ↓
City
 ↓
Validate
 ↓
Consume
```

If any stage produces an absent value, the remaining transformations are skipped.

This is similar to a controlled form of:

```text
null propagation
```

without explicitly writing nested null checks.

---

## 22. Optional vs Traditional Null Checks

### Traditional

```java
if (user != null) {
    Address address = user.getAddress();

    if (address != null) {
        String city = address.getCity();

        if (city != null) {
            System.out.println(city);
        }
    }
}
```

### Optional

```java
Optional.ofNullable(user)
        .map(User::getAddress)
        .map(Address::getCity)
        .ifPresent(System.out::println);
```

The Optional version is not automatically better.

The important question is:

> Does the Optional pipeline make the intent clearer?

For simple logic, a normal `if` statement may sometimes be easier to read.

---

## 23. Internal Model

Conceptually, an `Optional<T>` contains either:

```text
Present
 └── value

or

Empty
 └── no value
```

A simplified conceptual model is:

```java
class Optional<T> {

    private final T value;

    // Conceptually:
    // value == null → empty
    // value != null → present
}
```

This is only a conceptual representation, not the actual implementation contract.

The important point is that `Optional` is a **value-based container abstraction**, not a replacement for all uses of `null`.

---

## 24. Performance Considerations

Optional introduces an abstraction and can involve additional object creation in some situations.

For normal application-level code, this is usually not the primary concern.

However, avoid blindly using Optional in:

* extremely hot loops
* performance-critical primitive-heavy code
* large object graphs
* APIs where a simpler representation is clearer

For primitive values, Java provides:

```java
OptionalInt
OptionalLong
OptionalDouble
```

These can avoid some boxing associated with:

```java
Optional<Integer>
Optional<Long>
Optional<Double>
```

---

## 25. Common Mistakes

### Mistake 1 — Calling `get()` everywhere

```java
optional.get();
```

This defeats much of the purpose of Optional.

---

### Mistake 2 — Using `orElse()` with expensive computation

```java
optional.orElse(expensiveOperation());
```

Prefer:

```java
optional.orElseGet(() -> expensiveOperation());
```

when lazy evaluation matters.

---

### Mistake 3 — Creating Optional unnecessarily

Avoid:

```java
Optional.of(value).get();
```

This adds no value.

Just use:

```java
value
```

if you already know the value exists.

---

### Mistake 4 — Returning `Optional` inside collections

Avoid:

```java
List<Optional<User>>
```

unless the domain genuinely requires distinguishing missing values at individual positions.

Often:

```java
List<User>
```

is a better representation.

---

### Mistake 5 — Nested Optional

Avoid:

```java
Optional<Optional<User>>
```

when possible.

Use:

```java
flatMap()
```

to flatten nested Optional values.

---

### Mistake 6 — Using Optional everywhere

Optional is a tool, not a requirement.

Bad design:

```java
Optional<User> user
Optional<Address> address
Optional<String> name
Optional<Integer> age
```

everywhere in the domain model.

Use it where it clearly communicates optionality.

---

## 26. Best Practices

### Prefer Optional as a return type

Good:

```java
Optional<User> findById(Long id)
```

---

### Use `of()` when null is a programming error

```java
Optional.of(user);
```

This makes an unexpected null fail immediately.

---

### Use `ofNullable()` when null is a legitimate possibility

```java
Optional.ofNullable(user);
```

---

### Prefer declarative operations

Instead of:

```java
if (optional.isPresent()) {
    User user = optional.get();
    // ...
}
```

consider:

```java
optional.ifPresent(user -> {
    // ...
});
```

or:

```java
optional.map(...)
        .filter(...)
        .orElse(...);
```

when it improves readability.

---

### Choose `orElse()` and `orElseGet()` intentionally

```java
optional.orElse(defaultValue);
```

for simple eager defaults.

```java
optional.orElseGet(() -> createDefault());
```

for lazy fallback computation.

---

### Don't confuse absence with failure

Use:

```java
Optional.empty()
```

when absence is a valid result.

Use exceptions for actual failures.

---

## 27. Real-World Usage

### Repository / DAO

```java
public Optional<User> findById(Long id) {
    return userRepository.findById(id);
}
```

### Service

```java
public User getUser(Long id) {
    return userRepository.findById(id)
            .orElseThrow(() ->
                    new UserNotFoundException(id)
            );
}
```

### Transformation

```java
public Optional<String> getUserCity(Long id) {
    return userRepository.findById(id)
            .map(User::getAddress)
            .map(Address::getCity);
}
```

### Default Value

```java
String displayName = userRepository.findById(id)
        .map(User::getName)
        .orElse("Guest");
```

These patterns are common in modern Java applications, particularly codebases using Spring and repository abstractions.

---

## 28. Interview Questions

### SDE-1

1. What is `Optional` in Java?
2. Why was `Optional` introduced?
3. What problem does Optional solve?
4. What is the difference between `Optional.empty()` and `null`?
5. What is the difference between `of()` and `ofNullable()`?
6. What happens when `Optional.of(null)` is called?
7. What does `isPresent()` do?
8. What does `get()` do?
9. What happens when `get()` is called on an empty Optional?
10. What is `orElse()`?
11. What is `orElseGet()`?
12. What is `ifPresent()`?
13. What is `map()` in Optional?
14. What is `filter()` in Optional?
15. What is `flatMap()`?

### SDE-2

1. Why is `orElseGet()` different from `orElse()`?
2. Why should `Optional.get()` generally be avoided?
3. When should a method return `Optional<T>`?
4. Should Optional be used as a method parameter?
5. Should Optional be used as a class field?
6. Why is `Optional<List<T>>` usually unnecessary?
7. What is the difference between `map()` and `flatMap()`?
8. How does Optional help eliminate nested null checks?
9. When should Optional be preferred over an exception?
10. What are the performance implications of Optional?
11. What are `OptionalInt`, `OptionalLong`, and `OptionalDouble`?
12. Can an Optional itself be `null`?
13. What happens when `map()` receives a mapper that returns `null`?
14. How does Optional behave when chained operations encounter an empty value?
15. How would you design a repository API using Optional?

### SDE-3

1. Why is Optional considered a value-based abstraction?
2. What are the API design trade-offs of returning Optional?
3. Why is Optional generally discouraged for fields and parameters?
4. When can Optional negatively affect readability?
5. When can Optional introduce unnecessary allocation overhead?
6. How would Optional interact with serialization frameworks?
7. How would you design an API that distinguishes "not found" from "operation failed"?
8. When would you choose `null`, Optional, an exception, or a domain-specific result type?
9. How can excessive Optional chaining make code harder to maintain?
10. How does Optional fit into functional programming?
11. What are the trade-offs between imperative null checks and Optional pipelines?
12. How would you use Optional safely in a concurrent application?
13. Should Optional be used across service boundaries or REST APIs?
14. What problems can arise from using Optional indiscriminately across a domain model?
15. How would you review an existing codebase that uses Optional everywhere?

---

## 29. Quick Revision

```text
Optional<T>
    ↓
Represents 0 or 1 value

Creation
    ├── Optional.of(value)
    ├── Optional.ofNullable(value)
    └── Optional.empty()

Inspection
    ├── isPresent()
    └── isEmpty()

Consumption
    ├── ifPresent()
    └── ifPresentOrElse()

Retrieval
    ├── get()
    ├── orElse()
    ├── orElseGet()
    └── orElseThrow()

Transformation
    ├── map()
    ├── flatMap()
    └── filter()

Important distinction
    ├── map:     T → R
    └── flatMap: T → Optional<R>

Primary use
    └── Explicitly represent an optional return value
```

### Golden Rules

```text
1. Prefer Optional for APIs where a result may be absent.

2. Don't blindly call get().

3. Know the difference between orElse() and orElseGet().

4. Use map() for normal transformations.

5. Use flatMap() when the mapper already returns Optional.

6. Don't use Optional as a universal replacement for null.

7. Don't automatically use Optional for fields or parameters.

8. Don't use Optional<List<T>> merely because a list can be empty.

9. Use exceptions for exceptional failures.

10. Optimize for clarity, not for eliminating every null check.
```

---

## 30. Related Topics

* [Functional Programming Fundamentals](../01-Functional-Programming-Fundamentals.md)
* [Pure Functions](../04-Pure-Functions.md)
* [Immutability](../06-Immutability.md)
* [Lambda Expressions](../11-Lambda-Expressions.md)
* [Functional Interfaces](../12-Functional-Interfaces.md)
* [Stream API Fundamentals](../17-Stream-API-Fundamentals.md)
* [Map, Filter and Reduce](../20-Map-Filter-Reduce.md)
* [FlatMap and Nested Data](../21-FlatMap-and-Nested-Data.md)
* [Functional Exception Handling](../37-Functional-Exception-Handling.md)

---

## 31. Key Takeaway

`Optional<T>` is primarily an **API-design tool for explicitly representing the possibility of an absent value**.

The most important concepts to remember are:

```text
Optional
   │
   ├── of()          → value must exist
   ├── ofNullable()  → value may be null
   ├── empty()       → no value
   │
   ├── map()         → transform T → R
   ├── flatMap()     → transform T → Optional<R>
   ├── filter()      → conditionally retain value
   │
   ├── orElse()      → eager fallback
   ├── orElseGet()   → lazy fallback
   └── orElseThrow() → fail when absent
```

The goal is **not to eliminate `null` from Java completely**. The goal is to make absence explicit where doing so improves API clarity, correctness, and composability.

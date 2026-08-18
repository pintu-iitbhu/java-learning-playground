# Java Generics — Focused Interview Practice

> A compact set of 12 interview-style coding problems designed to cover the major Java Generics concepts from SDE-1 through SDE-3 without overwhelming you with dozens of small exercises.

## Practice Philosophy

The goal is not to solve as many questions as possible.

Each problem is intentionally designed to combine multiple concepts. You should:

1. Read only the problem statement first.
2. Design the generic API yourself.
3. Implement it without looking at a solution.
4. Try valid and invalid usages.
5. Read and understand compiler errors.
6. Explain why your design is type-safe.
7. Answer the follow-up questions.
8. Mark the problem as complete only when you can solve it independently.

---

# Recommended Practice Order

| Order | Problem | Level | Main Concepts |
|---:|---|---|---|
| 01 | Generic Repository | SDE-1 | Generic classes, interfaces, multiple type parameters |
| 02 | Generic Collection Utilities | SDE-1 | Generic methods, type inference, functional interfaces |
| 03 | Generic Collection Copy | SDE-2 | Wildcards, PECS, invariance |
| 04 | Generic Sorting Utility | SDE-2 | Bounds, `Comparable`, `Comparator` |
| 05 | Generic Cache with Eviction | SDE-2 | Generic API design, strategy, wildcards |
| 06 | Generic Event Bus | SDE-2 | Generic interfaces, type safety, inheritance |
| 07 | Generic Pipeline | SDE-2 | Multiple type parameters, `Function`, variance |
| 08 | Generic Result with `map` / `flatMap` | SDE-2 | Generic methods, inference, functional programming |
| 09 | Generic Dynamic Array | SDE-2 | Generic arrays, type erasure, unchecked casts |
| 10 | Wildcard Capture / `swap()` | SDE-3 | Capture conversion, helper generic methods |
| 11 | Generic Serializer / Deserializer | SDE-3 | Type erasure, `Class<T>`, runtime type information |
| 12 | Decode Real Java Generic APIs | SDE-3 | PECS, variance, inference, API design |

---

# Phase 1 — Fundamentals

## 01. Generic Repository

### Interview Problem

Design a generic `Repository<ID, T>` that can store and retrieve entities by their ID.

The same repository abstraction should support different combinations such as:

```java
Repository<Long, User>
Repository<String, Product>
Repository<Long, Order>
```

The repository should support operations such as:

```text
save
findById
delete
findAll
```

The implementation should remain type-safe and should not require casts when used correctly.

### Things to Think About

- Where should the type parameters be declared?
- Why are both `ID` and `T` required?
- Should this be an interface or class?
- How would a concrete `UserRepository` implement it?
- What happens if a raw `Repository` is used?

### Interview Follow-ups

- What is a generic class?
- What is a generic interface?
- What is the difference between `<T>` and `<?>`?
- What is a raw type?
- Why are generics primarily a compile-time feature?
- Can primitive types be used as type arguments?

### Concepts Covered

- Generic classes
- Generic interfaces
- Multiple type parameters
- Type safety
- Raw types
- Generic collections
- Generic inheritance

---

# Phase 2 — Generic Methods

## 02. Generic Collection Utilities

### Interview Problem

Design a small generic collection utility that can work with collections of arbitrary types.

It should conceptually support:

```text
find
filter
map
```

For example:

```text
Find a User matching a condition
Filter Products based on a condition
Transform User → String
Transform Order → OrderDTO
```

The utility should not contain separate implementations for each domain type.

Design the API yourself.

### Things to Think About

You will likely need concepts similar to:

```java
<T>
<R>
Predicate<T>
Function<T, R>
```

But decide yourself where the type parameters belong.

### Interview Follow-ups

- Where should `<T>` be declared?
- Why does `map` need another type parameter?
- How does `User → String` work generically?
- When would you use `<T>` versus `<?>`?
- How does Java infer generic method types?
- What is target-type inference?

### Concepts Covered

- Generic methods
- Multiple type parameters
- Type inference
- `Predicate<T>`
- `Function<T, R>`
- Generic return types

---

# Phase 3 — Wildcards and PECS

## 03. Generic Collection Copy

### Interview Problem

Design a type-safe operation that copies elements from one list to another.

It should support compatible relationships such as:

```text
List<Integer> → List<Number>
List<Dog>     → List<Animal>
List<Integer> → List<Object>
```

but should reject unsafe combinations.

Do not look up `Collections.copy()` initially. Design the generic signature yourself.

### Key Question

How would you express the relationship between:

```text
source
destination
element type
```

while preserving type safety?

You should eventually understand a signature similar to:

```java
<T> void copy(
    List<? super T> destination,
    List<? extends T> source
)
```

### Interview Follow-ups

- Why does the source use `extends`?
- Why does the destination use `super`?
- Explain PECS.
- Why is `List<Integer>` not a subtype of `List<Number>`?
- What can you read from `List<? extends Number>`?
- What can you add to `List<? super Integer>`?
- Why would `List<T>` for both parameters be less flexible?

### Concepts Covered

- Wildcards
- Unbounded wildcards
- Upper-bounded wildcards
- Lower-bounded wildcards
- PECS
- Invariance
- Type safety

> **This is one of the highest-value Generics exercises.**

---

# Phase 4 — Bounds

## 04. Generic Sorting Utility

### Interview Problem

Design a generic sorting utility that can sort values according to their natural ordering.

It should work for types such as:

```text
Integer
String
Employee
```

where appropriate.

Then extend the design so that callers can provide an external `Comparator`.

You should be able to support both:

```text
natural ordering
custom ordering
```

### Things to Think About

You will encounter concepts such as:

```java
Comparable<T>
Comparator<T>
```

and potentially:

```java
Comparator<? super T>
```

### Interview Follow-ups

- Why does `Comparable` require a type parameter?
- Why do we need a bound?
- What does `<T extends Comparable<T>>` mean?
- What is a recursive type bound?
- Difference between `Comparable` and `Comparator`?
- Why can `Comparator<? super T>` be useful?
- Could you make the API accept subclasses safely?

### Concepts Covered

- Upper-bounded type parameters
- Recursive type bounds
- `Comparable<T>`
- `Comparator<T>`
- Wildcards
- Variance

---

# Phase 5 — Real-World Generic API

## 05. Generic Cache with Eviction Strategy

### Interview Problem

Design a type-safe in-memory cache:

```java
Cache<K, V>
```

It should support arbitrary key/value types such as:

```java
Cache<String, User>
Cache<Long, Order>
Cache<String, List<Product>>
```

The cache should support basic operations and allow the eviction behavior to be provided separately.

Possible eviction strategies include:

```text
LRU
FIFO
Random
```

The cache itself should not need to know the internal implementation of the eviction policy.

### Things to Think About

You will need to design relationships between:

```text
Cache
Key
Value
EvictionPolicy
```

### Interview Follow-ups

- Should `EvictionPolicy` itself be generic?
- Should it consume keys, values, or entries?
- Where could `? super K` be useful?
- Where could `? extends V` be useful?
- How would you introduce TTL?
- How would you make the cache thread-safe?
- How would you keep the API type-safe?

### Concepts Covered

- Generic classes
- Multiple type parameters
- Generic interfaces
- Wildcards
- Strategy pattern
- Generic API design
- Type safety

---

# Phase 6 — Generic Event Handling

## 06. Generic Event Bus

### Interview Problem

Design a type-safe event bus where different event types can have different handlers.

For example:

```text
UserCreatedEvent → UserCreatedHandler
PaymentEvent     → PaymentHandler
OrderEvent       → OrderHandler
```

The API should prevent a handler for one event type from accidentally being used as a handler for another event type.

### Things to Think About

Model relationships between:

```text
Event
EventHandler
EventBus
```

and decide where generic type parameters should exist.

### Interview Follow-ups

- How do you associate an event type with its handler?
- Can you define `EventHandler<T>`?
- Can event types have a common base type?
- How does inheritance affect handler registration?
- Can you avoid unchecked casts?
- Where does type erasure create difficulty?
- Would you need runtime type information?

### Concepts Covered

- Generic interfaces
- Generic methods
- Generic inheritance
- Type safety
- Bounds
- Runtime type information
- Type erasure

---

# Phase 7 — Generic Functional API

## 07. Generic Pipeline

### Interview Problem

Design a type-safe processing pipeline where the output type of one stage becomes the input type of the next stage.

Example:

```text
String
  ↓
parse
  ↓
User
  ↓
validate
  ↓
ValidatedUser
  ↓
transform
  ↓
UserDTO
```

The compiler should prevent incompatible stages from being connected.

For example, a stage producing `User` should not be connected directly to a stage requiring `Order`.

### Things to Think About

You will likely need something conceptually similar to:

```java
Pipeline<A, B>
```

and:

```java
Function<A, B>
```

### Interview Follow-ups

- How do you model input and output types?
- How can pipelines be composed?
- How does `Function<T, R>` help?
- Why is `Function<? super T, ? extends R>` more flexible?
- How does type inference work during composition?
- Can the compiler detect incompatible stages?

### Concepts Covered

- Multiple type parameters
- Generic methods
- `Function<T, R>`
- `? super T`
- `? extends R`
- Type inference
- Generic API design
- Function composition

---

# Phase 8 — Generic Result

## 08. Generic Result with `map()` and `flatMap()`

### Interview Problem

Design a `Result<T>` abstraction representing either a successful value or a failure.

It should allow successful values to be transformed without manually extracting them.

For example:

```java
Result<User>
    .map(User::getName)
```

should produce:

```java
Result<String>
```

It should also support a transformation where the mapping function itself returns a `Result`.

### Things to Think About

You need to distinguish between:

```text
T → R
```

and:

```text
T → Result<R>
```

### Interview Follow-ups

- Why does `map()` change the generic type?
- What is the difference between `map()` and `flatMap()`?
- How does Java infer `R`?
- Could the error type also be generic?
- Would `Result<T, E>` be a better design?
- How does this compare with `Optional<T>`?

### Concepts Covered

- Generic classes
- Generic methods
- Multiple type parameters
- Type inference
- Functional interfaces
- Generic transformations

---

# Phase 9 — Type Erasure

## 09. Generic Dynamic Array

### Interview Problem

Implement your own simplified dynamic array:

```java
GenericArrayList<T>
```

It should support:

```text
add
get
set
remove
size
```

It must work with:

```java
GenericArrayList<String>
GenericArrayList<Integer>
GenericArrayList<User>
```

During implementation you will encounter the fact that:

```java
new T[size]
```

is not allowed.

Figure out how to implement the data structure while maintaining type safety.

### Interview Follow-ups

- Why can't Java create `new T[]`?
- What does type erasure have to do with it?
- Why can an `Object[]` be used internally?
- Where would an unchecked cast be needed?
- What is heap pollution?
- Why does Java's `ArrayList<T>` use an erased backing array?

### Concepts Covered

- Type erasure
- Generic arrays
- Unchecked casts
- Heap pollution
- Generic classes
- Runtime limitations

---

# Phase 10 — Wildcard Capture

## 10. Wildcard Capture / Generic `swap()`

### Interview Problem

Implement:

```java
void swap(List<?> list, int i, int j)
```

The obvious implementation should expose a compiler problem.

Figure out why it fails and implement a type-safe solution without using an unsafe cast.

### Things to Think About

You will likely need a helper method similar in concept to:

```java
<T> void swapHelper(...)
```

but derive the exact solution yourself.

### Interview Follow-ups

- What does `?` represent?
- Why can't you simply treat the value as `Object`?
- What is wildcard capture?
- What is capture conversion?
- What does `CAP#1` mean in compiler errors?
- Why does a helper generic method solve the problem?

### Concepts Covered

- Wildcards
- Capture conversion
- Generic methods
- Type safety
- Compiler reasoning

---

# Phase 11 — Runtime Type Information

## 11. Generic Serializer / Deserializer

### Interview Problem

Design a generic deserialization API.

Start with the conceptual API:

```java
<T> T deserialize(String data)
```

Then investigate how the implementation can know what `T` actually is at runtime.

Improve the API using something similar to:

```java
Class<T>
```

Then investigate why that still isn't sufficient for:

```java
List<User>
Map<String, User>
List<List<User>>
```

Finally, design a way to preserve parameterized type information at runtime.

### Interview Follow-ups

- What does type erasure remove?
- Why does `Class<T>` help?
- Why doesn't `List<User>.class` exist?
- What is a type token?
- What is a parameterized type?
- Why do serialization frameworks need runtime type metadata?
- How would reflection be involved?

### Concepts Covered

- Type erasure
- Runtime type information
- `Class<T>`
- Reflection
- Parameterized types
- Type tokens
- Generic limitations

---

# Phase 12 — Decode Real Java APIs

## 12. Understand Real Generic Java API Signatures

This is the final exercise.

Instead of implementing another toy class, take real Java API signatures and explain every part of them.

Start with:

```java
<R> Stream<R> map(
    Function<? super T, ? extends R> mapper
)
```

Then:

```java
Stream<T> filter(
    Predicate<? super T> predicate
)
```

Then:

```java
<T> void copy(
    List<? super T> destination,
    List<? extends T> source
)
```

Then investigate signatures from:

```text
Comparator.comparing()
Optional.map()
Optional.flatMap()
Stream.flatMap()
Stream.collect()
Collections.sort()
```

### Your Task

For every signature, explain:

1. Where is the type parameter declared?
2. What does each generic parameter represent?
3. Why is `extends` used here?
4. Why is `super` used here?
5. What types are accepted?
6. What types are rejected?
7. How does Java infer the types?
8. Why was the API designed this way?

### Final Goal

You should eventually be able to see:

```java
Function<? super T, ? extends R>
```

and immediately reason:

```text
Input → consumer → super T
Output → producer → extends R
```

without memorizing the signature.

### Concepts Covered

- Generic methods
- Wildcards
- PECS
- Bounds
- Type inference
- Functional interfaces
- Variance
- Generic API design
- Real-world Java Generics

---

# Practice Milestones

## Milestone 1 — Fundamentals

Complete:

```text
01 → 02
```

You should be comfortable with:

```java
<T>
<K, V>
<R>
```

---

## Milestone 2 — Wildcards

Complete:

```text
03 → 04
```

You should be able to confidently explain:

```text
<T>
<?>
<? extends T>
<? super T>
```

and PECS.

---

## Milestone 3 — Generic API Design

Complete:

```text
05 → 06 → 07 → 08
```

You should now be able to design generic APIs instead of simply using generic syntax.

---

## Milestone 4 — Type System

Complete:

```text
09 → 10 → 11
```

Focus on:

```text
type erasure
generic arrays
heap pollution
wildcard capture
runtime type information
```

---

## Milestone 5 — Interview Mastery

Finish with:

```text
12
```

At this point, stop memorizing generic signatures and start reasoning about them.

---

# Minimum Set If You Are Short on Time

If even 12 problems feels too much, do these 8:

```text
01. Generic Repository
02. Generic Collection Utilities
03. Generic Collection Copy
04. Generic Sorting Utility
05. Generic Cache with Eviction
07. Generic Pipeline
09. Generic Dynamic Array
11. Generic Serializer / Deserializer
```

These provide the best coverage-to-effort ratio.

---

# Completion Criteria

Don't consider a problem complete just because the code runs.

Mark a problem **Interview Ready** only when you can:

- [ ] Solve it without looking at notes.
- [ ] Explain your generic type parameters.
- [ ] Explain why your API is type-safe.
- [ ] Predict at least one invalid usage.
- [ ] Explain the compiler error for the invalid usage.
- [ ] Handle two or three interviewer follow-ups.
- [ ] Modify the design when a requirement changes.

---

# Final Learning Path

```text
Generic Classes / Interfaces
          ↓
Generic Methods
          ↓
Multiple Type Parameters
          ↓
Bounds
          ↓
Wildcards
          ↓
PECS
          ↓
Invariance
          ↓
Generic API Design
          ↓
Functional Interfaces
          ↓
Type Inference
          ↓
Type Erasure
          ↓
Generic Arrays
          ↓
Heap Pollution
          ↓
Wildcard Capture
          ↓
Runtime Type Information
          ↓
Real Java Generic APIs
```

> **Target:** 12 meaningful problems, not 100+ small exercises.
>
> The objective is to become comfortable **designing, coding, debugging, and explaining generic APIs**, which is much closer to what you need for SDE-1/SDE-2/SDE-3 interviews.

# Java Generics --- Interview Coding Practice

> A focused coding practice set for Java Generics from SDE-1 through
> SDE-3.
>
> **Goal:** Build confidence by solving a small number of
> interview-style problems where each problem combines multiple Generics
> concepts. These are intentionally **not** tiny "implement this method"
> exercises.

------------------------------------------------------------------------

## How to Practice

For every problem:

1.  Read only the problem statement first.
2.  Design the API yourself.
3.  Implement it without looking at a solution.
4.  Try a few valid usages.
5.  Try at least one invalid usage and observe the compiler.
6.  Explain why your API is type-safe.
7.  Only then compare your solution with the concepts/follow-ups listed
    below.
8.  If you cannot solve a problem, mark it as `Needs Review` and move on
    rather than spending hours stuck.

### Recommended progression

``` text
Phase 1 — SDE-1 Foundations
        ↓
Phase 2 — SDE-2 Generics + Wildcards
        ↓
Phase 3 — SDE-2 API Design
        ↓
Phase 4 — SDE-3 Advanced Type System
        ↓
Phase 5 — Real Java API Signatures
```

------------------------------------------------------------------------

# Practice Order

  ----------------------------------------------------------------------------------
                  Order Problem                   Level            Main Concepts
  --------------------- ------------------------- ---------------- -----------------
                     01 Generic In-Memory Cache   SDE-1            Generic class,
                                                                   `<K,V>`, type
                                                                   safety

                     02 Generic Repository        SDE-1            Generic
                                                                   interface,
                                                                   multiple
                                                                   parameters

                     03 Generic Result API        SDE-1            Generic class,
                                                                   transformations

                     04 Generic Utility Library   SDE-1            Generic methods,
                                                                   type inference

                     05 Generic Collection Copy   SDE-2            Wildcards, PECS,
                                                                   invariance

                     06 Generic Sorting Utility   SDE-2            Bounds,
                                                                   Comparable,
                                                                   Comparator

                     07 Generic Event Bus         SDE-2            Generic
                                                                   interfaces,
                                                                   type-safe
                                                                   dispatch

                     08 Generic Cache with        SDE-2            Generic API
                        Eviction                                   design, strategy

                     09 Generic Pipeline          SDE-2            `<T,R>`,
                                                                   Function,
                                                                   composition

                     10 Generic Object Mapper     SDE-2            Generic methods,
                                                                   wildcards

                     11 Generic Repository with   SDE-2            Predicate,
                        Query                                      Function, PECS

                     12 Generic Result with       SDE-2            Generic methods,
                        map/flatMap                                inference

                     13 Type-Safe Builder         SDE-3            Recursive
                                                                   generics, staged
                                                                   APIs

                     14 Type-Safe State Machine   SDE-3            Type-state,
                                                                   recursive
                                                                   generics

                     15 Generic Query Builder     SDE-3            Fluent API,
                                                                   inference

                     16 Generic Object Pool       SDE-2/3          Supplier, generic
                                                                   lifecycle

                     17 Generic                   SDE-3            Type erasure,
                        Serializer/Deserializer                    `Class<T>`

                     18 Generic Dependency        SDE-3            `Class<T>`,
                        Registry                                   erasure, runtime
                                                                   types

                     19 Generic Tree              SDE-2            Recursive
                                                                   structures, map

                     20 Generic Graph             SDE-2            Multiple type
                                                                   parameters,
                                                                   transformations

                     21 Implement                 SDE-2            PECS, capture,
                        `Collections.copy()`                       invariance

                     22 Implement Generic `max()` SDE-2            Bounds,
                                                                   Comparable,
                                                                   wildcards

                     23 Implement Generic `map()` SDE-2            Function,
                                                                   `super`,
                                                                   `extends`

                     24 Wildcard Capture /        SDE-3            Capture
                        `swap()`                                   conversion

                     25 Generic Dynamic Array     SDE-2            Generic arrays,
                                                                   erasure

                     26 Generic Varargs           SDE-3            Heap pollution,
                                                                   `@SafeVarargs`

                     27 Bridge Methods            SDE-3            Erasure,
                        Investigation                              overriding,
                                                                   bytecode

                     28 Type Erasure              SDE-3            Runtime
                        Investigation                              limitations

                     29 Generic Serializer +      SDE-3            Type tokens,
                        Erasure                                    parameterized
                                                                   types

                     30 Decode Real Java Generic  SDE-3            API design,
                        APIs                                       variance,
                                                                   inference
  ----------------------------------------------------------------------------------

------------------------------------------------------------------------

# Phase 1 --- SDE-1 Foundations

## 01. Generic In-Memory Cache

### Interview Problem

Design and implement a type-safe in-memory cache that can store
arbitrary key-value types.

The same cache abstraction should support usages such as:

``` java
Cache<String, User>
Cache<Long, Order>
Cache<String, List<Product>>
```

The cache should support basic operations such as storing, retrieving,
removing, and checking values.

### What You Should Figure Out

-   Where should the type parameters be declared?
-   Why do you need two type parameters?
-   How does the compiler prevent storing the wrong value type?
-   What happens if someone uses the cache as a raw type?
-   Can primitive types be used directly as type arguments?

### Interview Follow-ups

-   Generic class vs generic method?
-   What is a raw type?
-   What is type safety?
-   What happens at runtime to `Cache<String, User>`?

------------------------------------------------------------------------

## 02. Generic Repository

### Interview Problem

Design a generic repository abstraction that can work with different
entity types and identifier types.

It should be possible to have:

``` java
Repository<Long, User>
Repository<String, Product>
```

The repository should support operations such as:

``` text
save
findById
delete
findAll
```

### Follow-ups

-   Why are both `ID` and `Entity` generic?
-   Could this be designed using only one type parameter?
-   How would a concrete `UserRepository` implement it?
-   How does generic inheritance work?
-   What happens when the generic type is specialized?

------------------------------------------------------------------------

## 03. Generic Result API

### Interview Problem

Design a reusable `Result<T>` abstraction representing either a
successful result or a failure.

It should support:

``` java
Result<User>
Result<Order>
Result<List<Product>>
```

The API should allow callers to retrieve or transform the successful
value without losing type information.

### Follow-ups

-   Why not use `Object`?
-   How would you represent the error?
-   Could the error type also be generic?
-   How would `Result<User>` become `Result<String>`?

------------------------------------------------------------------------

## 04. Generic Utility Library

### Interview Problem

Design a small collection utility API capable of searching, filtering,
and transforming collections of arbitrary types.

The API should conceptually support operations such as:

``` text
find
filter
map
```

It should work for different types without duplicating implementations.

### Follow-ups

-   Where should `<T>` be declared?
-   When should you use `<T>` vs `<?>`?
-   How can a transformation change `User` into `String`?
-   How does Java infer the generic type?

------------------------------------------------------------------------

# Phase 2 --- SDE-2 Generics + Wildcards

## 05. Generic Collection Copy

### Interview Problem

Implement a type-safe collection copy operation that can support:

``` text
List<Integer> → List<Number>
List<Dog>     → List<Animal>
```

while rejecting unsafe combinations.

Design the generic API yourself before looking at the standard library
equivalent.

### Target Concept

You should eventually understand why an API can look like:

``` java
<T> void copy(
    List<? super T> destination,
    List<? extends T> source
)
```

### Follow-ups

-   Why `extends` for source?
-   Why `super` for destination?
-   Explain PECS.
-   Why not `List<T>` for both?
-   What happens with `List<Integer>` → `List<Object>`?
-   What happens with `List<Number>` → `List<Integer>`?

------------------------------------------------------------------------

## 06. Generic Sorting Utility

### Interview Problem

Design a generic sorting utility that can sort values having a natural
ordering.

It should support:

``` java
List<Integer>
List<String>
List<Employee>
```

where custom domain types can define their natural ordering.

Then extend the design so callers can supply an external comparator.

### Follow-ups

-   Why is `Comparable<T>` involved?
-   Why use a bound?
-   Difference between `Comparable` and `Comparator`?
-   Why might `Comparator<? super T>` be useful?
-   What is a recursive type bound?

------------------------------------------------------------------------

## 07. Generic Event Bus

### Interview Problem

Design a type-safe event bus where different event types can have
different handlers.

For example:

``` text
UserCreatedEvent → UserCreatedHandler
PaymentEvent     → PaymentHandler
OrderEvent       → OrderHandler
```

Registering a handler for one event type should not accidentally allow
it to receive an unrelated event type.

### Follow-ups

-   How do you associate an event with its handler?
-   Where are generics used?
-   Can event types have a common base type?
-   Can you avoid unchecked casts?
-   Where could type erasure become a problem?

------------------------------------------------------------------------

## 08. Generic Cache with Pluggable Eviction

### Interview Problem

Extend a generic cache so that its eviction behavior is configurable.

The cache should support arbitrary:

``` java
Cache<K, V>
```

and allow different eviction policies such as:

``` text
LRU
FIFO
Random
```

Design the eviction policy as a reusable abstraction rather than
embedding the policy inside the cache.

### Follow-ups

-   Should the eviction policy be generic?
-   Does the policy consume keys, values, or entries?
-   Where could `? super K` or `? extends K` be useful?
-   How would you keep the API type-safe?

------------------------------------------------------------------------

## 09. Generic Pipeline

### Interview Problem

Design a reusable pipeline in which the output type of one stage becomes
the input type of the next stage.

Example:

``` text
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
DTO
```

The compiler should prevent connecting incompatible stages.

### Follow-ups

-   How do you model input and output types?
-   How can two pipelines be composed?
-   How would `Function<T, R>` help?
-   Why is `Function<? super T, ? extends R>` useful?
-   Can the pipeline remain type-safe after composition?

------------------------------------------------------------------------

## 10. Generic Object Mapper

### Interview Problem

Design a reusable mapper that converts one object type into another.

Examples:

``` text
User → UserDTO
Order → OrderDTO
String → Integer
```

The API should support different source and destination types without
duplicating the mapping infrastructure.

### Follow-ups

-   Where should `<S,T>` be declared?
-   How does type inference work?
-   How would you represent the mapping function?
-   Why might `Function<? super S, ? extends T>` be useful?
-   How would you support collection mapping?

------------------------------------------------------------------------

## 11. Generic Repository with Query Support

### Interview Problem

Extend the generic repository so callers can filter and transform
entities using reusable functions.

Conceptually:

``` java
repository.find(predicate);
repository.map(function);
```

The API should remain type-safe and support transforming an entity into
a different result type.

### Follow-ups

-   Why would a predicate consume `T`?
-   Why might `Predicate<? super T>` be preferable?
-   Why might mapping use `Function<? super T, ? extends R>`?
-   How is this related to the Java Stream API?
-   Can the API be made fluent?

------------------------------------------------------------------------

## 12. Generic Result with `map()` and `flatMap()`

### Interview Problem

Extend your `Result<T>` design so that callers can transform successful
values without manually extracting them.

For example:

``` java
Result<User>
    .map(User::getName)
```

should produce:

``` java
Result<String>
```

Then support a transformation where the mapping operation itself returns
a `Result`.

### Follow-ups

-   Why does `map()` change the generic type?
-   What is the difference between `map()` and `flatMap()`?
-   How does type inference work?
-   Could the error type also be generic?
-   How does this resemble `Optional<T>`?

------------------------------------------------------------------------

# Phase 3 --- Advanced API Design

## 13. Type-Safe Builder

### Interview Problem

Design a builder where required construction steps are enforced by the
compiler.

For example, an object might require:

``` text
name
age
```

before `build()` becomes available.

The goal is to prevent invalid construction through the type system
rather than relying only on runtime validation.

### Follow-ups

-   Can type parameters represent builder state?
-   How would staged builders work?
-   What is recursive generic inheritance?
-   What is F-bounded polymorphism?
-   What are the trade-offs of this design?

------------------------------------------------------------------------

## 14. Type-Safe State Machine

### Interview Problem

Design a state machine where only valid transitions are allowed.

For example:

``` text
Created → Paid → Shipped → Delivered
```

An invalid transition such as:

``` text
Created → Delivered
```

should ideally be impossible through the API.

### Follow-ups

-   Can state be represented using generic parameters?
-   What does `<S>` represent?
-   Can the compiler enforce transitions?
-   Would recursive generics help?
-   What are the limitations of compile-time state modeling?

------------------------------------------------------------------------

## 15. Generic Query Builder

### Interview Problem

Design a type-safe query builder that allows callers to construct
conditions based on property types.

Conceptually:

``` java
query(User.class)
    .where(User::getAge)
    .greaterThan(18)
    .where(User::getName)
    .equals("Pintu");
```

The API should prevent comparing a property with an incompatible value
type.

### Follow-ups

-   How do method references interact with generics?
-   How can `<T>` represent a property type?
-   How does type inference work across chained calls?
-   How do fluent APIs preserve changing generic types?

------------------------------------------------------------------------

## 16. Generic Object Pool

### Interview Problem

Design a reusable object pool that can manage objects of arbitrary
types.

It should support usages such as:

``` java
ObjectPool<Connection>
ObjectPool<Worker>
ObjectPool<Buffer>
```

Objects should be created using a type-safe factory.

### Follow-ups

-   Would `Supplier<T>` be useful?
-   How should creation and release be modeled?
-   How can the pool prevent incorrect object types?
-   What changes when concurrency is introduced?

------------------------------------------------------------------------

## 17. Generic Serializer / Deserializer

### Interview Problem

Design a generic serialization/deserialization API.

It should conceptually support:

``` java
Serializer<User>
Deserializer<User>

Serializer<Order>
Deserializer<Order>
```

Then design a generic deserialization operation that returns the
requested type.

### Follow-ups

-   How does the runtime know `T`?
-   What problem does type erasure create?
-   How can `Class<T>` help?
-   Why is `Class<T>` insufficient for `List<User>`?
-   What is a type token?

------------------------------------------------------------------------

## 18. Generic Dependency Registry

### Interview Problem

Design a type-safe dependency registry where dependencies can be
registered and retrieved by type.

Conceptually:

``` java
registry.register(UserRepository.class, repository);

UserRepository repo =
    registry.get(UserRepository.class);
```

Then consider dependencies involving parameterized types.

### Follow-ups

-   Why does `Class<T>` provide type safety?
-   What happens with `List<User>`?
-   Why can't `List<User>.class` exist?
-   How does type erasure affect the registry?
-   How could a runtime type token solve this?

------------------------------------------------------------------------

## 19. Generic Tree

### Interview Problem

Design a generic tree capable of storing arbitrary node types.

Examples:

``` java
Tree<Integer>
Tree<String>
Tree<Employee>
```

Then add an operation that transforms:

``` text
Tree<T> → Tree<R>
```

without changing the original tree.

### Follow-ups

-   How should the tree node be generic?
-   How does recursive structure interact with generics?
-   How would `map()` work?
-   How would filtering work?
-   Where could wildcards be useful?

------------------------------------------------------------------------

## 20. Generic Graph

### Interview Problem

Design a generic directed graph supporting arbitrary vertex and edge
types.

Examples:

``` java
Graph<String, Integer>
Graph<User, Relationship>
Graph<Node, Edge>
```

The graph should support basic graph operations and allow type-safe
transformations.

### Follow-ups

-   Why use two type parameters?
-   How do vertices and edges relate?
-   How would you map one graph type into another?
-   Where does variance become relevant?

------------------------------------------------------------------------

# Phase 4 --- Focused Generics Interview Problems

These are shorter problems but extremely high-value.

## 21. Implement `Collections.copy()`

### Interview Problem

Implement the behavior of Java's collection copy operation without
looking at its source code.

The operation must allow compatible source and destination types while
remaining type-safe.

After implementing it, explain the meaning of:

``` java
<T>
List<? super T>
List<? extends T>
```

### Must Be Able to Explain

-   PECS
-   Producer
-   Consumer
-   Invariance
-   Generic method type parameter
-   Why the compiler permits reads from source
-   Why the compiler permits writes to destination

------------------------------------------------------------------------

## 22. Implement Generic `max()`

### Interview Problem

Design a generic `max()` operation that works for values having a
natural ordering.

Then make the signature as flexible as possible while retaining type
safety.

Compare:

``` java
<T extends Comparable<T>>
```

with:

``` java
<T extends Comparable<? super T>>
```

### Must Be Able to Explain

-   Upper bounds
-   Recursive bounds
-   `Comparable`
-   Wildcards
-   Why `? super T` can make the API more flexible

------------------------------------------------------------------------

## 23. Implement Generic `map()`

### Interview Problem

Implement a simplified generic `map()` operation that converts a
collection of one type into a collection of another type.

Example:

``` text
List<User> → List<String>
List<Order> → List<OrderDTO>
```

The mapping function should be type-safe.

### Must Be Able to Explain

``` java
Function<? super T, ? extends R>
```

Specifically:

-   Why `super` on input?
-   Why `extends` on output?
-   Why does the return type become `R`?

------------------------------------------------------------------------

## 24. Wildcard Capture / `swap()`

### Interview Problem

Implement:

``` java
void swap(List<?> list, int i, int j)
```

The straightforward implementation should expose a compiler problem.

Solve it without using unsafe casts.

### Must Be Able to Explain

-   What `?` represents
-   Why the element cannot simply be treated as `Object`
-   Capture conversion
-   Helper generic methods
-   The captured type often shown as `CAP#1`

------------------------------------------------------------------------

## 25. Generic Dynamic Array

### Interview Problem

Implement your own dynamically growing array that supports:

``` text
add
get
set
remove
size
```

It must be generic:

``` java
GenericArrayList<String>
GenericArrayList<Integer>
```

During implementation, you will encounter the problem that:

``` java
new T[size]
```

is not allowed.

### Must Be Able to Explain

-   Generic arrays
-   Type erasure
-   `Object[]`
-   Unchecked casts
-   Why `ArrayList<T>` can use an erased backing array

------------------------------------------------------------------------

# Phase 5 --- SDE-3 Type-System Problems

## 26. Generic Varargs

### Interview Problem

Design a generic utility accepting a variable number of values.

Then investigate the compiler warnings associated with generic varargs.

### Must Be Able to Explain

-   Generic varargs
-   Heap pollution
-   Unchecked warnings
-   `@SafeVarargs`
-   When suppression is safe
-   How to redesign the API to avoid the problem

------------------------------------------------------------------------

## 27. Bridge Methods

### Interview Problem

Create a generic inheritance hierarchy where a generic method is
overridden using a more specific type.

Compile the code and inspect the generated bytecode.

Identify the synthetic bridge method and explain why the compiler
generated it.

### Must Be Able to Explain

-   Type erasure
-   Method overriding
-   Binary compatibility
-   Bridge methods
-   Synthetic methods

------------------------------------------------------------------------

## 28. Type Erasure Investigation

### Interview Problem

Create instances such as:

``` java
Box<String>
Box<Integer>
```

and investigate their runtime classes.

Then compare:

``` java
List<String>
List<Integer>
```

at runtime.

### Must Be Able to Explain

-   What gets erased?
-   Why `Box<String>.class` doesn't exist
-   Why generic type arguments are not normally available at runtime
-   How Java maintains compile-time type safety despite erasure

------------------------------------------------------------------------

## 29. Generic Serializer + Type Erasure

### Interview Problem

Start with a generic API conceptually similar to:

``` java
<T> T deserialize(String input)
```

Identify the type-erasure problem.

Improve the design using:

``` java
Class<T>
```

Then investigate why this still doesn't completely solve:

``` java
List<User>
Map<String, User>
```

Finally, design a way to preserve parameterized type information at
runtime.

### Must Be Able to Explain

-   Type erasure
-   `Class<T>`
-   Parameterized types
-   Type tokens
-   Runtime type information
-   Why frameworks need mechanisms such as `Type`

------------------------------------------------------------------------

## 30. Decode Real Java Generic APIs

### Interview Problem

Instead of implementing another toy class, take real Java API signatures
and explain every generic component.

Start with:

``` java
<R> Stream<R> map(
    Function<? super T, ? extends R> mapper
)
```

Then study:

``` java
Stream<T> filter(
    Predicate<? super T> predicate
)
```

and:

``` java
<T> void copy(
    List<? super T> destination,
    List<? extends T> source
)
```

Also inspect the generic signatures of APIs such as:

``` text
Comparator.comparing
Collections.sort
Optional.map
Optional.flatMap
Stream.flatMap
Stream.collect
```

### Goal

You should eventually be able to look at a complicated Java generic
signature and explain it **without memorizing it**.

------------------------------------------------------------------------

# Suggested Milestones

## Milestone 1 --- Basic Confidence

Complete:

``` text
01 → 02 → 03 → 04
```

You should be comfortable writing:

``` java
class Box<T>
interface Repository<T>
<T> T method(...)
```

------------------------------------------------------------------------

## Milestone 2 --- Wildcards

Complete:

``` text
05 → 06 → 21 → 22 → 23 → 24
```

At this point you should be able to confidently explain:

``` text
<T>
<?>
<? extends T>
<? super T>
```

and PECS.

------------------------------------------------------------------------

## Milestone 3 --- Real API Design

Complete:

``` text
07 → 08 → 09 → 10 → 11 → 12
```

You should now be able to design generic APIs rather than merely use
generic syntax.

------------------------------------------------------------------------

## Milestone 4 --- Advanced Generics

Complete:

``` text
13 → 14 → 15 → 16 → 19 → 20
```

Focus on type-safe API design.

------------------------------------------------------------------------

## Milestone 5 --- Type Erasure

Complete:

``` text
17 → 18 → 25 → 26 → 27 → 28 → 29
```

This is the important SDE-2/SDE-3 depth.

------------------------------------------------------------------------

## Milestone 6 --- Java API Mastery

Finish with:

``` text
30
```

At this point, take complicated signatures from the Java Collections,
Streams, and functional APIs and decode them yourself.

------------------------------------------------------------------------

# Recommended Minimum Set

If you eventually feel that even 30 is too much, **do not skip
randomly**.

These are the 15 I would consider the highest-value set:

``` text
01  Generic Cache
02  Generic Repository
03  Generic Result
05  Generic Collection Copy
06  Generic Sorting Utility
07  Generic Event Bus
09  Generic Pipeline
11  Generic Repository with Query
12  Generic Result with map/flatMap
21  Collections.copy()
22  Generic max()
23  Generic map()
24  Wildcard Capture
28  Type Erasure Investigation
30  Decode Real Java Generic APIs
```

These 15 give you substantially better coverage than dozens of tiny
exercises.

------------------------------------------------------------------------

# Progress Tracking

For each problem, track only four states:

``` text
Not Started
Attempted
Solved Independently
Interview Ready
```

A problem is **Interview Ready** only when you can:

-   solve it without notes,
-   explain your generic design,
-   explain why an invalid usage doesn't compile,
-   handle at least two follow-up questions,
-   modify the design when the interviewer changes a requirement.

------------------------------------------------------------------------

# Final Practice Philosophy

Do **not** measure your Generics preparation by:

> "How many questions did I solve?"

Measure it by:

> "Can I look at a new generic API and reason about why its type
> parameters, bounds, and wildcards are designed that way?"

The ideal progression is:

``` text
Syntax
  ↓
Generic Classes / Methods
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
Type Inference
  ↓
Type Erasure
  ↓
Capture Conversion
  ↓
Advanced Type-Safe APIs
  ↓
Real Java API Signatures
```

If you can reach the final stage, you won't just be able to answer "What
is PECS?" --- you'll be able to **design and defend a generic API during
an SDE-2/SDE-3 interview**.

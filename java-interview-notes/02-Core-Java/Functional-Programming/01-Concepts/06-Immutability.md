# 06. Immutability

## 1. Overview

**Immutability** means that once an object or value has been created, its state cannot be changed.

Instead of modifying an existing object, we create a new object representing the updated state.

```java
String name = "Pintu";

String updatedName = name.concat(" Kumar");

System.out.println(name);        // Pintu
System.out.println(updatedName); // Pintu Kumar
```

The original `String` object is not modified.

Immutability is one of the most important concepts in Functional Programming because it reduces **shared mutable state**, makes code easier to reason about, and can significantly simplify concurrent programming.

---

## 2. Why Does Immutability Matter?

Mutable state creates the possibility that the same data can be changed from multiple places.

```java
User user = new User("Pintu");

serviceA.update(user);
serviceB.update(user);
serviceC.update(user);
```

Now the correctness of the program may depend on:

* Who modifies `user`
* When the modification happens
* Whether another thread is using the object
* The order of operations
* Whether the object is shared
* Whether the object is properly synchronized

With immutable objects:

```java
User user = new User("Pintu");

User updatedUser = user.withName("Pintu Kumar");
```

The original `user` remains unchanged.

This makes state transitions explicit.

---

## 3. Mutable vs Immutable Objects

### Mutable Object

A mutable object's state can change after creation.

```java
class User {

    private String name;

    User(String name) {
        this.name = name;
    }

    void setName(String name) {
        this.name = name;
    }
}
```

Usage:

```java
User user = new User("Pintu");

user.setName("Rahul");
```

The same object has changed its state.

---

### Immutable Object

An immutable object's state cannot be changed after construction.

```java
final class User {

    private final String name;

    User(String name) {
        this.name = name;
    }

    String getName() {
        return name;
    }
}
```

There is no setter.

If a different state is required, create another object:

```java
User user = new User("Pintu");

User updatedUser = new User("Rahul");
```

---

## 4. Core Characteristics of an Immutable Object

A well-designed immutable class generally follows these rules:

1. Make the class `final` when subclassing could compromise immutability.
2. Make fields `private`.
3. Make fields `final`.
4. Initialize all state during construction.
5. Do not provide setters or mutating methods.
6. Do not expose mutable internal objects directly.
7. Make defensive copies when necessary.
8. Ensure referenced objects are also immutable or safely encapsulated.
9. Do not allow `this` to escape during construction.

Example:

```java
public final class User {

    private final long id;
    private final String name;

    public User(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
```

---

## 5. Immutability in Java

Java provides several commonly used immutable types.

Examples include:

```java
String
Integer
Long
Double
Boolean
BigInteger
BigDecimal
LocalDate
LocalTime
LocalDateTime
Instant
```

For example:

```java
String value = "Hello";

value.toUpperCase();

System.out.println(value);
```

The original string is still:

```text
Hello
```

`toUpperCase()` returns a new `String`.

```java
String updated = value.toUpperCase();

System.out.println(updated); // HELLO
```

---

## 6. `final` Does Not Mean Immutable

This is a very important distinction.

```java
final List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Rahul");
```

This is valid.

`final` prevents reassignment of the reference:

```java
names = new ArrayList<>(); // Compilation error
```

But it does not prevent modification of the object:

```java
names.add("Pintu"); // Valid
```

Therefore:

```text
final reference != immutable object
```

`final` protects the reference from reassignment, not the object's internal state.

---

## 7. Immutability and References

Consider:

```java
final class User {

    private final Address address;

    User(Address address) {
        this.address = address;
    }

    public Address getAddress() {
        return address;
    }
}
```

If `Address` is mutable:

```java
class Address {

    private String city;

    public void setCity(String city) {
        this.city = city;
    }
}
```

then `User` is not truly immutable.

For example:

```java
Address address = new Address("Bangalore");

User user = new User(address);

address.setCity("Patna");
```

The state observed through `user` has changed.

Therefore, immutability must consider the **entire reachable object graph**, not just the immediate fields.

---

## 8. Defensive Copying

When an immutable object contains mutable data, defensive copying can protect its internal state.

```java
public final class User {

    private final List<String> roles;

    public User(List<String> roles) {
        this.roles = new ArrayList<>(roles);
    }

    public List<String> getRoles() {
        return List.copyOf(roles);
    }
}
```

Now external code cannot directly mutate the internal list.

```java
List<String> roles = new ArrayList<>();
roles.add("ADMIN");

User user = new User(roles);

roles.add("USER");
```

The `User` object's internal state remains protected.

---

## 9. `List.copyOf()`

Modern Java provides convenient immutable collection factories.

```java
List<String> names = List.of("Pintu", "Rahul");

List<String> copy = List.copyOf(names);
```

Attempting to modify the resulting list:

```java
copy.add("Amit");
```

throws:

```text
UnsupportedOperationException
```

Important:

```java
List<String> original = new ArrayList<>();

List<String> unmodifiable = Collections.unmodifiableList(original);
```

and:

```java
List<String> immutable = List.copyOf(original);
```

are not conceptually identical.

`Collections.unmodifiableList()` creates an unmodifiable **view** over the underlying collection.

`List.copyOf()` creates an unmodifiable copy.

---

## 10. Immutability and Functional Programming

Functional Programming strongly prefers immutable data.

Consider a mutable approach:

```java
List<Integer> result = new ArrayList<>();

for (Integer number : numbers) {
    if (number % 2 == 0) {
        result.add(number * 2);
    }
}
```

The code mutates `result`.

A functional approach:

```java
List<Integer> result = numbers.stream()
        .filter(number -> number % 2 == 0)
        .map(number -> number * 2)
        .toList();
```

Conceptually:

```text
Input
  ↓
filter
  ↓
map
  ↓
new result
```

The original collection does not need to be modified.

---

## 11. Immutability and Pure Functions

Immutability makes pure functions easier to write.

A pure function:

```java
int add(int a, int b) {
    return a + b;
}
```

does not modify its inputs.

Compare that with:

```java
void addToList(List<Integer> list, int value) {
    list.add(value);
}
```

The second function mutates external state.

This creates a side effect.

A useful relationship is:

```text
Immutability
     ↓
Less Mutable State
     ↓
Fewer Side Effects
     ↓
Easier Reasoning
     ↓
More Predictable Functions
```

---

## 12. Immutability and Thread Safety

Immutable objects are naturally easier to share between threads.

Suppose:

```java
final class Configuration {

    private final String host;
    private final int port;

    Configuration(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
```

Once constructed:

```java
Configuration config = new Configuration("localhost", 8080);
```

multiple threads can safely read it without synchronization for mutation because there is no mutation.

```text
Thread A ──┐
Thread B ──┼──> same immutable object
Thread C ──┘
```

There is no race over the object's state because nobody can change it.

---

## 13. Immutability vs Synchronization

Immutability can eliminate the need for synchronization in many read-only scenarios.

Mutable shared state:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }
}
```

The shared mutable state requires synchronization.

With immutable state, updates can instead produce a new state:

```java
record Counter(int count) {

    Counter increment() {
        return new Counter(count + 1);
    }
}
```

Usage:

```java
Counter counter = new Counter(0);

Counter updated = counter.increment();
```

The original state remains unchanged.

However, immutability does **not** eliminate every concurrency problem. Coordination, atomicity across multiple operations, external resources, queues, databases, and other shared systems may still require synchronization or concurrency primitives.

---

## 14. Immutability Does Not Mean No New Objects

A common misconception is:

> Immutable programming means objects are never created again.

Incorrect.

For example:

```java
String name = "Pintu";

String updated = name.concat(" Kumar");
```

The operation creates a new object.

The idea is:

```text
Mutation:
Existing object
      ↓
changed state

Immutability:
Existing object
      ↓
unchanged

New object
      ↓
new state
```

---

## 15. Persistent Data Structures

Functional programming often uses **persistent data structures**.

A persistent data structure preserves previous versions when a new version is created.

Conceptually:

```text
Version 1
[A, B, C]
     │
     │ add D
     ↓
Version 2
[A, B, C, D]
```

Both versions can continue to exist.

Efficient persistent data structures often use **structural sharing**, where unchanged parts are reused rather than copied completely.

This is common in functional languages and immutable data-structure libraries.

---

## 16. Structural Sharing

Suppose:

```text
Original:
        A
       / \
      B   C

Updated:
        A'
       /  \
      B    D
```

Instead of copying everything, the implementation may reuse the unchanged `B` structure.

This can reduce:

* Memory allocation
* Copying
* Update cost

But the actual efficiency depends on the data structure and implementation.

---

## 17. Immutability in Java Records

Java `record` types are useful for modeling immutable-like data carriers.

```java
public record User(
        long id,
        String name
) {
}
```

Usage:

```java
User user = new User(1L, "Pintu");

System.out.println(user.name());
```

There are no setters generated.

However:

> A record is not automatically deeply immutable.

For example:

```java
record User(List<String> roles) {
}
```

The `List` itself can still be mutable unless the constructor makes a defensive copy.

A safer design:

```java
record User(List<String> roles) {

    public User {
        roles = List.copyOf(roles);
    }
}
```

---

## 18. Shallow vs Deep Immutability

### Shallow Immutability

The object's own fields cannot be reassigned, but referenced objects may still change.

```java
final class User {

    private final List<String> roles;

    User(List<String> roles) {
        this.roles = roles;
    }
}
```

`roles` cannot be reassigned, but the list can change.

---

### Deep Immutability

The object and the objects reachable through it are also immutable or safely encapsulated.

```java
final class User {

    private final List<String> roles;

    User(List<String> roles) {
        this.roles = List.copyOf(roles);
    }

    List<String> roles() {
        return roles;
    }
}
```

Now the internal list cannot be modified through the returned reference.

---

## 19. Immutability and Object Identity

Immutable objects can sometimes be safely shared.

For example:

```java
String a = "hello";
String b = "hello";
```

The JVM may reuse the same string object through string interning.

This is safe because `String` is immutable.

If strings were mutable, sharing the same instance would be dangerous.

This is one reason immutability enables safe object reuse and caching.

---

## 20. Benefits of Immutability

### 20.1 Easier Reasoning

The object's state cannot unexpectedly change.

### 20.2 Thread Safety

Immutable objects can generally be shared safely across threads.

### 20.3 Fewer Race Conditions

There is less shared mutable state to coordinate.

### 20.4 Easier Testing

Tests can reason about fixed input and output.

### 20.5 Better Caching

Immutable objects are safer to cache because their state cannot unexpectedly change.

### 20.6 Safer Hashing

Immutable objects used as keys in hash-based collections do not risk changing their hash-relevant state after insertion.

### 20.7 Better Composition

Immutable values work naturally with functional transformations.

---

## 21. Costs and Trade-offs

Immutability is not free.

Creating new objects may cause:

* Additional allocations
* More garbage collection
* Additional copying
* Increased memory usage in some workloads
* Potential performance overhead

For example:

```java
String result = "";

for (String value : values) {
    result = result + value;
}
```

Repeated immutable string concatenation can create many intermediate objects.

Prefer:

```java
StringBuilder result = new StringBuilder();

for (String value : values) {
    result.append(value);
}
```

This demonstrates an important engineering principle:

> Immutability is a powerful design tool, not an absolute rule that every object must follow regardless of cost.

---

## 22. Immutability vs Unmodifiable

These concepts are related but different.

### Immutable

The object's state itself cannot change.

### Unmodifiable

A particular reference does not allow modification through that reference.

Example:

```java
List<String> list = new ArrayList<>();

List<String> view = Collections.unmodifiableList(list);

list.add("Pintu");
```

`view` now reflects the change.

Therefore:

```text
Unmodifiable View
      ≠
Immutable Object
```

---

## 23. Common Mistakes

### Mistake 1: Thinking `final` makes an object immutable

```java
final List<String> names = new ArrayList<>();
```

The list is still mutable.

---

### Mistake 2: Returning internal mutable state

```java
public List<String> getRoles() {
    return roles;
}
```

If `roles` is mutable, callers can modify internal state.

---

### Mistake 3: Defensive copying only during construction

Protecting input is not enough.

You must also protect output:

```java
this.roles = new ArrayList<>(roles);
```

and:

```java
return List.copyOf(roles);
```

---

### Mistake 4: Assuming records are deeply immutable

```java
record User(List<String> roles) {}
```

The record component is final, but the list may still be mutable.

---

### Mistake 5: Assuming immutable means faster

Immutability may improve concurrency and reasoning but can introduce additional allocations.

Performance must be measured for the actual workload.

---

### Mistake 6: Using mutable state inside streams

Avoid patterns such as:

```java
List<Integer> result = new ArrayList<>();

numbers.stream()
        .filter(n -> n % 2 == 0)
        .forEach(result::add);
```

Prefer:

```java
List<Integer> result = numbers.stream()
        .filter(n -> n % 2 == 0)
        .toList();
```

---

## 24. Best Practices

### Prefer immutable values for domain data

```java
record Money(BigDecimal amount, String currency) {
}
```

### Avoid unnecessary setters

Instead of:

```java
user.setStatus(ACTIVE);
```

consider modeling a state transition:

```java
User activeUser = user.activate();
```

### Protect mutable collections

```java
this.roles = List.copyOf(roles);
```

### Do not expose internal mutable objects

Use immutable views or defensive copies.

### Prefer immutable DTOs where appropriate

This makes data flow easier to reason about.

### Minimize shared mutable state

Especially in concurrent systems.

### Use mutable local state when it improves performance or clarity

Immutability is a design principle, not a requirement to eliminate every local variable mutation.

---

## 25. Real-World Usage

Immutability is particularly useful for:

* Configuration objects
* Value objects
* DTOs
* Request/response models
* Money and currency values
* Date/time values
* Cache keys
* Messages/events
* Domain identifiers
* Shared read-only configuration
* Concurrent systems

For example, an event published through Kafka should generally represent a stable snapshot of information rather than an object whose state can unexpectedly change after publication.

Conceptually:

```text
Application
     │
     ↓
Create immutable event
     │
     ↓
Serialize
     │
     ↓
Kafka
     │
     ↓
Consumers
```

The event represents a fixed piece of information.

---

## 26. Immutability in Distributed Systems

Immutability becomes particularly useful when data crosses service boundaries.

Suppose a service creates:

```java
record PaymentCreated(
        String paymentId,
        BigDecimal amount,
        String currency
) {
}
```

Once created, the event represents a fixed fact:

```text
PaymentCreated
```

Consumers can process that event independently without worrying that another component will mutate the original event object.

This aligns naturally with:

* Event-driven architecture
* Message passing
* CQRS
* Event sourcing
* Distributed systems
* Concurrent processing

Immutability does not solve distributed consistency by itself, but it makes data ownership and state transitions easier to reason about.

---

## 27. Interview Questions

### SDE-1

1. What is immutability?
2. What is the difference between mutable and immutable objects?
3. Is `String` immutable in Java?
4. Why is `String` immutable?
5. Does `final` make an object immutable?
6. Give examples of immutable classes in Java.
7. How would you create an immutable class?
8. Why are immutable objects useful?
9. What is defensive copying?
10. What is the difference between immutable and unmodifiable?

### SDE-2

1. How would you design an immutable Java class?
2. Why should an immutable class often be `final`?
3. Why should fields be `private final`?
4. How do mutable fields break immutability?
5. What is shallow vs deep immutability?
6. How do you make a class containing a `List` immutable?
7. What is the difference between `Collections.unmodifiableList()` and `List.copyOf()`?
8. Are Java records immutable?
9. How does immutability help thread safety?
10. How does immutability reduce race conditions?
11. What are the performance costs of immutability?
12. Why can immutable objects be safely cached?
13. Why are immutable objects useful as `HashMap` keys?
14. How does immutability relate to functional programming?
15. Why should side effects be minimized in stream pipelines?

### SDE-3

1. How would you balance immutability against allocation and GC overhead?
2. How does immutability simplify concurrent system design?
3. Does immutability eliminate the need for synchronization?
4. How would you design an immutable object graph?
5. When would you deliberately use mutable state?
6. How do persistent data structures achieve efficient updates?
7. What is structural sharing?
8. How can immutability improve cache correctness?
9. How does immutability affect event-driven architectures?
10. How would you design immutable domain events?
11. What are the trade-offs of immutable data in high-throughput systems?
12. How does immutability interact with Java's memory model?
13. How would you design a high-performance immutable data structure?
14. When can defensive copying become a performance problem?
15. Can an immutable object contain mutable resources such as database connections or sockets?

---

## 28. Quick Revision

```text
Immutability
│
├── Object state cannot change after creation
│
├── final != immutable
│
├── Protect mutable fields
│   ├── Defensive copy
│   └── Immutable collection
│
├── Benefits
│   ├── Easier reasoning
│   ├── Thread safety
│   ├── Fewer race conditions
│   ├── Safer caching
│   └── Better functional composition
│
├── Costs
│   ├── More allocations
│   ├── Copying
│   └── Potential GC overhead
│
└── Key Principle
    Minimize shared mutable state
```

### One-line definition

> **Immutability means an object's state cannot be changed after the object is created; changes are represented by creating a new state/object instead.**

---

## 29. Key Takeaways

1. Immutable objects do not change after construction.
2. `final` prevents reference reassignment but does not make referenced objects immutable.
3. True immutability must protect mutable fields and the object's reachable state.
4. Defensive copying is important when mutable objects are involved.
5. Immutable objects are naturally easier to share between threads.
6. Immutability reduces shared mutable state and simplifies concurrent programming.
7. Records provide immutable-like data carriers but do not guarantee deep immutability.
8. Unmodifiable collections are not necessarily immutable collections.
9. Immutability has performance trade-offs.
10. Functional Programming strongly favors immutable data and minimizing side effects.
11. Immutability is especially valuable for value objects, events, configuration, and shared read-only state.
12. The goal is not "never mutate anything"; the goal is to **control and minimize mutable shared state**.

---

## 30. Related Topics

* [04-Pure-Functions](04-Pure-Functions.md)
* [05-Referential-Transparency](05-Referential-Transparency.md)
* [07-Side-Effects](07-Side-Effects.md)
* [08-First-Class-Functions](08-First-Class-Functions.md)
* [09-Higher-Order-Functions](09-Higher-Order-Functions.md)
* [10-Function-Composition](10-Function-Composition.md)
* [16-Closures-and-Variable-Capture](16-Closures-and-Variable-Capture.md)
* [31-Parallel-Streams](31-Parallel-Streams.md)
* [39-Functional-Programming-with-Concurrency](39-Functional-Programming-with-Concurrency.md)
* [40-Immutability-and-Concurrency](40-Immutability-and-Concurrency.md)

# Immutability and Concurrency

## 1. Overview

Immutability is one of the most important concepts connecting **functional programming** and **concurrent programming**.

An immutable object is an object whose state cannot be changed after it has been created.

This matters in concurrent systems because multiple threads can safely read immutable state without coordinating with each other.

The fundamental relationship is:

```text
Immutability
    ↓
No state mutation
    ↓
Less shared mutable state
    ↓
Less synchronization
    ↓
Simpler concurrency
```

However, immutability does **not** mean that an entire application becomes automatically thread-safe.

Concurrency still requires careful consideration of:

* Object construction
* Safe publication
* Mutable dependencies
* Shared collections
* Compound operations
* External state
* Thread coordination

---

# 2. Why Does Immutability Matter for Concurrency?

Consider a mutable object:

```java
class Account {

    private BigDecimal balance;

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
```

If multiple threads modify the same `Account`, coordination is required.

Conceptually:

```text
Thread 1 ──┐
Thread 2 ──┼──> Mutable Account
Thread 3 ──┘
```

Every mutation creates a potential concurrency problem.

With immutable state:

```text
Account
   |
   +── balance = 1000
```

the object cannot be modified.

A new object is created instead:

```text
Old Account
balance = 1000

        ↓ deposit(100)

New Account
balance = 1100
```

This eliminates mutation of the original object.

---

# 3. Core Concept

A useful distinction is:

```text
Mutable Object
----------------
Object state can change
after construction.


Immutable Object
----------------
Object state cannot change
after construction.
```

For example:

```java
record User(
        long id,
        String name
) {}
```

Once created:

```java
User user = new User(1, "Pintu");
```

there is no setter such as:

```java
user.setName("Another");
```

To represent a changed value, create a new object.

---

# 4. Immutability vs Final Fields

A common misconception is:

> "If all fields are final, the object is immutable."

Not necessarily.

Consider:

```java
class User {

    private final List<String> roles;

    User(List<String> roles) {
        this.roles = roles;
    }

    public List<String> getRoles() {
        return roles;
    }
}
```

The field reference is final:

```java
private final List<String> roles;
```

but the list itself is mutable.

A caller can do:

```java
user.getRoles().add("ADMIN");
```

Therefore:

```text
final reference
    ≠
immutable object
```

---

# 5. Requirements of an Immutable Class

A well-designed immutable class generally follows these principles:

1. State is initialized during construction.
2. Fields are private.
3. Fields are not reassigned.
4. No setters are exposed.
5. Mutable internal objects are not directly exposed.
6. Mutable input objects are defensively copied.
7. Methods do not mutate internal state.
8. The class cannot be modified through inheritance if subclassing could break immutability.

Example:

```java
public final class Money {

    private final BigDecimal amount;
    private final Currency currency;

    public Money(
            BigDecimal amount,
            Currency currency) {

        this.amount = amount;
        this.currency = currency;
    }

    public BigDecimal amount() {
        return amount;
    }

    public Currency currency() {
        return currency;
    }
}
```

---

# 6. Defensive Copying

Suppose an immutable class accepts a mutable list:

```java
class User {

    private final List<String> roles;

    User(List<String> roles) {
        this.roles = roles;
    }
}
```

The caller can modify the original list:

```java
List<String> roles = new ArrayList<>();
roles.add("USER");

User user = new User(roles);

roles.add("ADMIN");
```

Now the supposedly immutable `User` has changed indirectly.

This is called **representation exposure**.

Prefer:

```java
this.roles = List.copyOf(roles);
```

Now the internal state is protected from modifications to the original list.

---

# 7. Defensive Copying on Output

Defensive copying is required in both directions.

### Input

Protect against:

```text
caller → mutable object → internal state
```

### Output

Protect against:

```text
internal state → returned mutable object → caller modifies it
```

Bad:

```java
public List<String> getRoles() {
    return roles;
}
```

Better:

```java
public List<String> getRoles() {
    return List.copyOf(roles);
}
```

or expose an immutable collection from the beginning.

---

# 8. `Collections.unmodifiableList()` vs `List.copyOf()`

These are conceptually different.

### `Collections.unmodifiableList()`

```java
List<String> safe =
        Collections.unmodifiableList(roles);
```

creates an unmodifiable **view** over the existing list.

If another reference modifies the original list, the view can reflect those changes.

### `List.copyOf()`

```java
List<String> safe =
        List.copyOf(roles);
```

creates an immutable copy.

This distinction matters when designing immutable objects.

---

# 9. Shallow vs Deep Immutability

Consider:

```java
record User(
        String name,
        List<Address> addresses
) {}
```

Making the list immutable does not automatically make every `Address` immutable.

We need to distinguish:

```text
Shallow Immutability
    ↓
Container cannot be modified

Deep Immutability
    ↓
Container cannot be modified
+
Objects inside cannot be modified
```

For concurrency, deep immutability is often more valuable because the entire reachable object graph is stable.

---

# 10. Immutable Object Graphs

Suppose:

```text
User
 ├── Address
 │    └── City
 │
 └── List<Role>
```

Making only `User` immutable may not be sufficient.

A truly immutable design requires the reachable state to be immutable:

```text
User
 ├── immutable Address
 │    └── immutable City
 │
 └── immutable List
      └── immutable Role
```

This is why immutability is often described as a property of an **object graph**, not merely a single class.

---

# 11. Immutable Objects and Thread Safety

Suppose:

```java
record User(
        long id,
        String name
) {}
```

Multiple threads can safely read:

```java
User user = new User(1, "Pintu");
```

```text
Thread 1 ──┐
Thread 2 ──┼──> User
Thread 3 ──┘
```

There is no mutation to coordinate.

This provides a major concurrency advantage.

---

# 12. Why Immutability Reduces Synchronization

Mutable shared state:

```text
Thread A
   ↓
read
   ↓
write
   ↓
shared state
   ↑
write
   ↑
Thread B
```

requires coordination.

Immutable shared state:

```text
Thread A ──┐
Thread B ──┼──> immutable value
Thread C ──┘
```

can be read concurrently.

Therefore:

> The easiest shared state to synchronize is state that never changes.

---

# 13. Immutability and Race Conditions

Consider:

```java
class Counter {

    private int value;

    void increment() {
        value++;
    }
}
```

Multiple threads can race on:

```java
value++;
```

An immutable alternative is:

```java
record Counter(int value) {

    Counter increment() {
        return new Counter(value + 1);
    }
}
```

Usage:

```java
Counter counter = new Counter(0);

Counter next = counter.increment();
```

Instead of mutating:

```text
Counter(0)
    ↓
mutation
    ↓
Counter(1)
```

we create:

```text
Counter(0)
    ↓
new object
    ↓
Counter(1)
```

---

# 14. Immutable State Does Not Automatically Solve Shared Updates

Suppose two threads have:

```java
Counter counter = new Counter(0);
```

and both execute:

```java
counter = counter.increment();
```

If the reference itself is shared and mutable, the update operation can still race.

The immutable `Counter` is thread-safe, but:

```java
counter = ...
```

is a mutation of the variable holding the reference.

This distinction is critical:

```text
Immutable object
    ≠
Immutable variable
```

---

# 15. Immutable Object vs Atomic State Transition

Consider:

```java
AtomicReference<Counter> counter =
        new AtomicReference<>(new Counter(0));
```

Now a concurrent update can be performed atomically:

```java
counter.updateAndGet(
        current -> current.increment()
);
```

Conceptually:

```text
AtomicReference
      |
      v
Immutable Counter
      |
      v
Create new Counter
      |
      v
Atomic reference update
```

This combines:

* Immutable state
* Atomic state transition

and is a powerful concurrency pattern.

---

# 16. Compare Mutable and Immutable Counters

### Mutable

```java
class Counter {

    private int value;

    synchronized void increment() {
        value++;
    }
}
```

State is mutated under a lock.

### Immutable + AtomicReference

```java
record Counter(int value) {

    Counter increment() {
        return new Counter(value + 1);
    }
}
```

and:

```java
AtomicReference<Counter> counter =
        new AtomicReference<>(new Counter(0));

counter.updateAndGet(Counter::increment);
```

The second design separates:

```text
State representation
+
Concurrency control
```

This can make state transitions easier to reason about.

---

# 17. Immutability and the Java Memory Model

Immutability has an important relationship with the Java Memory Model.

Java provides special guarantees around `final` fields when an object is correctly constructed.

For example:

```java
final class User {

    private final String name;
    private final int age;

    User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

Once the constructor completes normally, the Java Memory Model provides strong initialization guarantees for the final fields.

This does **not** mean that arbitrary mutable state becomes safely published.

Safe construction and publication still matter.

---

# 18. Safe Publication

An immutable object is easiest to reason about when it is safely published to other threads.

Common safe-publication mechanisms include:

* Static initialization
* Final fields with proper construction
* Volatile references
* Synchronization
* Concurrent collections
* Atomic variables
* Thread-safe queues

For example:

```java
private volatile User currentUser;
```

If one thread assigns a fully constructed immutable `User`, other threads can safely observe the updated reference.

---

# 19. Unsafe Publication

Consider:

```java
class Holder {

    User user;

    void setUser(User user) {
        this.user = user;
    }
}
```

If `Holder` is shared without synchronization or another safe-publication mechanism, simply having an immutable `User` does not automatically solve every visibility concern around the reference.

The broader rule is:

> Immutable objects reduce mutation problems, but references to those objects still need to be safely communicated between threads.

---

# 20. Immutability and Visibility

Concurrency has at least two major concerns:

```text
Atomicity
Visibility
```

Immutability primarily helps by eliminating concurrent mutation.

For example:

```text
No mutation
    ↓
No concurrent write
    ↓
Less atomicity concern
```

But if one thread creates an object and another thread must observe it, the publication mechanism still matters.

Therefore:

```text
Immutability
+
Safe Publication
=
Strong concurrency design
```

---

# 21. Immutable Collections

Prefer immutable collections when shared state does not need modification.

Examples:

```java
List.copyOf(items);
Set.copyOf(items);
Map.copyOf(items);
```

These are useful for:

* Configuration
* Request objects
* Response objects
* Domain models
* Shared metadata
* Cached values

Example:

```java
record Configuration(
        List<String> allowedRegions,
        Map<String, String> properties
) {
    Configuration {
        allowedRegions = List.copyOf(allowedRegions);
        properties = Map.copyOf(properties);
    }
}
```

---

# 22. Immutable Collections vs Concurrent Collections

These solve different problems.

### Immutable collection

```java
List.copyOf(items)
```

means:

```text
Collection cannot be modified
```

### Concurrent collection

```java
ConcurrentHashMap<K, V>
```

means:

```text
Collection can be modified concurrently
with thread-safe operations
```

Choose based on the requirement.

```text
No mutation required
    → immutable collection

Concurrent mutation required
    → concurrent collection
```

---

# 23. Copy-on-Write as a Concurrency Strategy

Another useful strategy is:

```text
Readers
  ↓
Immutable snapshot

Writer
  ↓
Create new version
```

For example:

```java
AtomicReference<List<String>> users =
        new AtomicReference<>(List.of());
```

An update can create a new list:

```java
users.updateAndGet(
        current -> {
            List<String> updated =
                    new ArrayList<>(current);

            updated.add("Pintu");

            return List.copyOf(updated);
        }
);
```

Readers can safely work with immutable snapshots.

This pattern can be useful when:

* reads are frequent
* writes are relatively rare
* snapshots are valuable

---

# 24. Immutable Snapshots

Consider configuration data.

Instead of mutating a shared configuration:

```text
Thread 1 → read config
Thread 2 → update config
Thread 3 → read config
```

use immutable snapshots:

```text
Version 1
   ↓
immutable config

Version 2
   ↓
new immutable config
```

Readers can continue using the version they already obtained.

This avoids readers observing partially updated state.

---

# 25. Immutability and Caching

Immutable objects are excellent cache values.

Example:

```java
record Product(
        long id,
        String name,
        BigDecimal price
) {}
```

A cached `Product` can safely be shared across threads if its reachable state is immutable.

Conceptually:

```text
Cache
  |
  +---- Thread 1
  |
  +---- Thread 2
  |
  +---- Thread 3
        ↓
   same immutable Product
```

No synchronization is required for mutation because there is no mutation.

---

# 26. Immutability and Memoization

Memoization stores previously calculated results.

Example:

```text
input
  ↓
cache lookup
  ↓
existing result?
  ├── yes → return result
  └── no  → calculate → store result
```

Immutable results are safer to cache because callers cannot mutate the cached object and accidentally affect other callers.

However, the cache itself still requires concurrency-safe coordination.

---

# 27. Immutability and Singleton Objects

Immutable singleton objects are generally easier to share across threads.

Example:

```java
public final class Configuration {

    private static final Configuration INSTANCE =
            new Configuration();

    private Configuration() {}

    public static Configuration getInstance() {
        return INSTANCE;
    }
}
```

If the singleton is truly immutable, multiple threads can safely use the same instance.

The important condition is:

```text
Singleton
+
Immutable State
+
Safe Construction
```

---

# 28. Immutability and Records

Java records are useful for immutable-style data carriers:

```java
public record Payment(
        String paymentId,
        BigDecimal amount,
        String currency
) {}
```

Records provide:

* Final component fields
* Generated accessors
* Value-oriented semantics
* Constructor
* `equals()`
* `hashCode()`
* `toString()`

However:

> A record is not automatically deeply immutable.

For example:

```java
record Payment(List<String> tags) {}
```

can still expose a mutable list unless the constructor makes a defensive copy.

---

# 29. Immutability and `String`

`String` is one of Java's most important immutable classes.

Example:

```java
String value = "hello";

value.toUpperCase();
```

does not modify the original String.

Instead:

```text
"hello"
   ↓
toUpperCase()
   ↓
"HELLO"
```

creates another String value.

This makes String safe to share across threads.

---

# 30. Immutable Value Objects

Immutable value objects are especially useful in domain-driven backend systems.

Examples:

```text
Money
EmailAddress
PhoneNumber
UserId
PaymentId
Currency
DateRange
Coordinates
```

For example:

```java
public record Money(
        BigDecimal amount,
        Currency currency
) {

    public Money add(Money other) {
        // validation omitted
        return new Money(
                amount.add(other.amount()),
                currency
        );
    }
}
```

The operation:

```java
money.add(other)
```

returns a new value instead of changing `money`.

This makes the value easier to share across threads.

---

# 31. Functional Updates

Immutable objects commonly use functional-style updates.

Instead of:

```java
order.setStatus(COMPLETED);
```

use:

```java
Order completed =
        order.withStatus(COMPLETED);
```

For example:

```java
record Order(
        String id,
        Status status
) {

    Order withStatus(Status status) {
        return new Order(id, status);
    }
}
```

Conceptually:

```text
Order(PENDING)
      ↓
withStatus(COMPLETED)
      ↓
Order(COMPLETED)
```

The original value remains unchanged.

---

# 32. Persistent Data Structures

Functional programming often uses **persistent data structures**.

A persistent data structure preserves previous versions while efficiently creating modified versions.

Conceptually:

```text
Version 1
   |
   +── shared structure
           |
           +── Version 2
```

Instead of copying the entire structure, implementations can reuse unchanged parts.

This can provide:

* Immutability
* Versioning
* Safe sharing
* Efficient updates

Java's standard collections are not generally persistent data structures, so specialized libraries or custom structures may be required.

---

# 33. Structural Sharing

Consider:

```text
Original Tree
     A
    / \
   B   C
```

An updated immutable version might reuse:

```text
     A'
    /  \
   B   C
```

where `B` and `C` remain shared if unchanged.

Conceptually:

```text
Version 1 ──┐
            ├── shared nodes
Version 2 ──┘
```

This reduces copying costs while preserving immutability.

---

# 34. Immutability vs Defensive Copying

These concepts are related but different.

### Defensive copying

Protects an object from external mutation.

```java
this.items = List.copyOf(items);
```

### Immutability

Means the object's state cannot change after construction.

A robust immutable object often uses defensive copying to achieve that property.

---

# 35. Immutability and Synchronization

If an object is immutable:

```java
record User(long id, String name) {}
```

there is usually no need for:

```java
synchronized
```

around its getters.

This would be unnecessary:

```java
synchronized String name() {
    return name;
}
```

because the state cannot change.

However, synchronization may still be necessary around the mutable system that stores or updates references to immutable objects.

---

# 36. Immutable State with Mutable Coordination

A practical system may combine both.

For example:

```text
AtomicReference
       |
       v
Immutable Configuration
```

The configuration is immutable.

The reference is mutable atomically.

This creates a useful architecture:

```text
Immutable Data
      +
Atomic State Transition
```

This pattern is common in high-concurrency systems.

---

# 37. Immutability and Actor-Style Systems

Actor-like systems often encapsulate mutable state within an actor while communicating using immutable messages.

Conceptually:

```text
Actor A
  |
  | Immutable Message
  v
Actor B
  |
  | Immutable Message
  v
Actor C
```

Each actor owns its state.

This reduces direct shared-state access between actors.

The combination is:

```text
State ownership
+
Immutable messages
+
Message passing
```

---

# 38. Immutability and Event-Driven Systems

Immutable event objects are useful in event-driven architectures.

For example:

```java
record PaymentCompleted(
        String paymentId,
        BigDecimal amount,
        Instant completedAt
) {}
```

Once created, the event should not change.

This is useful because:

* Consumers can safely read it
* Events can be retried
* Events can be logged
* Events can be replayed
* Multiple consumers can process the same event

Conceptually:

```text
PaymentCompleted
       |
       +---- Consumer A
       |
       +---- Consumer B
       |
       +---- Consumer C
```

All consumers can work with the same immutable event.

---

# 39. Immutability and Kafka/Event Streaming

In event-driven systems:

```text
Producer
   ↓
Event
   ↓
Kafka
   ↓
Consumer A
Consumer B
Consumer C
```

An event should generally be treated as an immutable fact:

```text
PaymentCompleted
```

rather than:

```text
PaymentCompleted
      ↓
modify event
```

If a consumer needs additional information, it can create a new derived object or event.

This aligns well with functional programming.

---

# 40. Common Misconceptions

## 40.1 `final` Means Immutable

False.

```java
final List<String> list;
```

prevents reassignment of the reference, not modification of the list.

---

## 40.2 Records Are Always Immutable

False.

Records provide final component references but do not guarantee deep immutability.

---

## 40.3 Immutable Objects Never Need Synchronization

Not entirely true.

The object itself may not need synchronization for mutation, but safely publishing references and coordinating external mutable state may still require concurrency mechanisms.

---

## 40.4 Immutability Makes the Entire Application Thread-Safe

False.

A system may contain:

* mutable caches
* queues
* databases
* connection pools
* executors
* mutable service state

Immutability is one part of the concurrency strategy.

---

## 40.5 Creating New Objects Is Always Faster Than Locking

Not necessarily.

Immutable designs may create additional allocations and garbage-collection pressure.

Measure the actual workload.

---

# 41. Common Anti-Patterns

## 41.1 Mutable Collection Inside an Immutable Class

Bad:

```java
final class User {

    private final List<String> roles;

    User(List<String> roles) {
        this.roles = roles;
    }

    List<String> roles() {
        return roles;
    }
}
```

The internal state can be mutated externally.

---

## 41.2 Returning Mutable Internal State

Bad:

```java
return internalList;
```

Prefer an immutable copy or immutable representation.

---

## 41.3 Exposing Mutable Dependencies

Even if your class is immutable, this can break immutability:

```java
record Order(Customer customer) {}
```

if `Customer` itself is mutable and shared.

---

## 41.4 Publishing `this` During Construction

Avoid making a partially constructed object visible to another thread from its constructor.

For example:

```java
class Example {

    Example() {
        Registry.register(this);
    }
}
```

This can expose an incompletely initialized object.

---

## 41.5 Mutable Static State

Bad:

```java
private static final Map<String, Object> CACHE =
        new HashMap<>();
```

`final` only protects the reference.

The map itself remains mutable and potentially unsafe.

---

# 42. Best Practices

### 1. Prefer immutable domain objects

Especially for values shared across threads.

### 2. Use defensive copies

Protect mutable inputs and outputs.

### 3. Make fields private and final where appropriate

But remember that `final` alone is insufficient.

### 4. Prefer immutable collections

Use:

```java
List.copyOf()
Set.copyOf()
Map.copyOf()
```

when mutation is unnecessary.

### 5. Design immutable object graphs

Check nested objects and collections.

### 6. Prefer value-based updates

Return a new object instead of mutating an existing one.

### 7. Use atomic references for concurrent state transitions

For example:

```java
AtomicReference<State>
```

combined with immutable state.

### 8. Separate state from coordination

Use immutable data for state and explicit concurrency primitives for coordination.

### 9. Safely publish shared objects

Use appropriate Java Memory Model mechanisms.

### 10. Measure allocation costs

Immutability can increase object creation, especially in high-frequency code.

---

# 43. Performance Considerations

Immutability has both benefits and costs.

### Benefits

* Less synchronization
* Better cacheability
* Easier reasoning
* Safer sharing
* Easier testing
* Reduced race-condition risk

### Costs

* More object allocation
* More garbage collection
* Potential copying costs
* Potential memory overhead
* Persistent data structures may require specialized implementations

Example:

```java
Order updated =
        new Order(
                order.id(),
                COMPLETED
        );
```

creates a new object instead of modifying the existing one.

For most business applications, this trade-off is often worthwhile.

For high-performance systems, profiling is required.

---

# 44. Immutability and Garbage Collection

Immutable updates can create more short-lived objects:

```text
Object 1
   ↓
Object 2
   ↓
Object 3
   ↓
Object 4
```

Old objects may become unreachable and eventually be collected.

Modern JVM garbage collectors are optimized for large numbers of short-lived objects, but excessive allocation can still become expensive.

Therefore:

> Immutability is a design strategy, not a license to ignore allocation costs.

---

# 45. Immutability and CPU Cache

Immutability can also improve reasoning about CPU-level concurrency.

When data does not change:

```text
Thread 1 → read
Thread 2 → read
Thread 3 → read
```

there is no cache-coherence traffic caused by writes to that object.

Mutable shared state can cause cache-line contention and, in some designs, false sharing.

This is an advanced performance consideration.

---

# 46. False Sharing

False sharing can occur when independent mutable variables used by different threads occupy the same CPU cache line.

Conceptually:

```text
Cache Line
+-----------------------------+
| Thread A data | Thread B data|
+-----------------------------+
```

Thread A updates its value.

Thread B updates its value.

Even though logically independent, the cache line may bounce between CPU cores.

Immutable/read-mostly data can reduce some classes of this contention because it avoids frequent writes.

---

# 47. Immutable Configuration Pattern

A common backend pattern is immutable configuration.

```java
record ServiceConfig(
        String host,
        int port,
        Duration timeout,
        List<String> allowedRegions
) {
    ServiceConfig {
        allowedRegions = List.copyOf(allowedRegions);
    }
}
```

The configuration can be safely shared:

```text
Application
   |
   +---- Thread 1
   +---- Thread 2
   +---- Thread 3
   +---- Thread N
          ↓
   same immutable config
```

If configuration changes, create a new snapshot.

---

# 48. Immutable Request and Response Objects

Backend APIs can benefit from immutable DTOs.

Example:

```java
record CreatePaymentRequest(
        String customerId,
        BigDecimal amount,
        String currency
) {}
```

The request can safely move through multiple layers:

```text
Controller
   ↓
Service
   ↓
Validation
   ↓
Processing
```

without one layer unexpectedly modifying shared state.

Similarly, immutable response objects make output construction predictable.

---

# 49. Immutable Domain State + Mutable Infrastructure

A practical backend system does not need to be completely immutable.

A good architecture might look like:

```text
             ┌───────────────────────┐
             │ Immutable Domain Data │
             └───────────┬───────────┘
                         │
                         v
             ┌───────────────────────┐
             │ Pure Business Logic  │
             └───────────┬───────────┘
                         │
                         v
       ┌─────────────────┴─────────────────┐
       │                                   │
       v                                   v
 Database / Cache                    Message Broker
 Mutable Infrastructure             External State
```

This is often more practical than attempting to make every component purely functional.

---

# 50. Testing Immutable Objects

Immutable objects are generally easy to test.

For example:

```java
Money original =
        new Money(
                new BigDecimal("100"),
                USD
        );

Money updated =
        original.add(
                new Money(
                        new BigDecimal("50"),
                        USD
                )
        );
```

Verify:

```text
original = 100
updated  = 150
```

The original object should remain unchanged.

This makes state transitions easier to reason about in tests.

---

# 51. Testing Concurrent Immutable State

For immutable state, concurrency tests can focus more on:

* state transitions
* atomic reference updates
* visibility
* publication
* coordination mechanisms

rather than trying to detect arbitrary mutation races inside the object itself.

Example:

```java
AtomicReference<State> state;
```

can be tested for concurrent transitions.

---

# 52. Real-World Backend Example

Consider a payment status:

```java
enum PaymentStatus {
    CREATED,
    PROCESSING,
    COMPLETED,
    FAILED
}
```

Instead of mutating:

```java
payment.setStatus(COMPLETED);
```

an immutable domain object can use:

```java
record Payment(
        String id,
        PaymentStatus status,
        BigDecimal amount
) {

    Payment complete() {
        return new Payment(
                id,
                PaymentStatus.COMPLETED,
                amount
        );
    }
}
```

Now:

```java
Payment completed = payment.complete();
```

The state transition becomes explicit.

This is particularly useful when multiple asynchronous components process the same logical payment state.

---

# 53. Immutable State in Event-Driven Processing

Consider:

```text
PaymentCreated
      ↓
Validation
      ↓
PaymentValidated
      ↓
Processing
      ↓
PaymentCompleted
```

Instead of mutating one shared object:

```text
Payment
   ↓ mutation
   ↓ mutation
   ↓ mutation
```

each stage can produce a new immutable state/event:

```text
State 1
  ↓
State 2
  ↓
State 3
```

This provides clearer state transitions and can simplify retries and event replay.

---

# 54. Immutability and Replay

Immutable events are particularly useful for replay.

Suppose:

```text
PaymentCreated
PaymentValidated
PaymentProcessed
PaymentCompleted
```

The events represent facts that happened.

A system can replay them to reconstruct state.

If events were freely mutable after publication, replay and auditing would become unreliable.

Therefore:

> Immutable events are a natural fit for event sourcing and replay-based architectures.

---

# 55. Interview Questions

## SDE-1

### Q1. What is immutability?

Immutability means an object's state cannot be changed after it has been created.

### Q2. Why is immutability useful in multithreading?

Immutable objects can be safely shared between threads without synchronization for object mutation.

### Q3. Does `final` make an object immutable?

No.

`final` prevents reassignment of a reference but does not make the referenced object immutable.

### Q4. Are Java records immutable?

Records provide final component references, but they are not automatically deeply immutable.

### Q5. What is defensive copying?

Creating a copy of mutable input or output data so external code cannot modify an object's internal state.

---

## SDE-2

### Q6. How does immutability reduce race conditions?

There are no concurrent writes to immutable state, so many classes of race conditions disappear.

### Q7. What is the difference between immutable and unmodifiable?

An immutable object cannot change.

An unmodifiable view prevents modification through that particular reference but may still reflect changes made elsewhere to the underlying mutable object.

### Q8. How would you make a class containing a `List` immutable?

Use:

```java
this.items = List.copyOf(items);
```

and avoid exposing mutable internal references.

### Q9. What is safe publication?

Ensuring that another thread observes a fully initialized object and its state using appropriate Java Memory Model mechanisms.

### Q10. Does immutability eliminate the need for synchronization?

No.

It reduces synchronization requirements for the immutable state, but synchronization may still be needed for mutable references, state transitions, or external resources.

### Q11. What is the difference between an immutable object and an immutable reference?

An immutable object cannot change its internal state.

An immutable reference cannot be reassigned.

### Q12. Why is `AtomicReference<ImmutableState>` a useful pattern?

It combines immutable state representation with atomic state transitions.

---

## SDE-3

### Q13. How would you design a highly concurrent configuration system?

Use immutable configuration snapshots and publish new versions through a safe mechanism such as:

```java
volatile
AtomicReference
```

Readers access the current immutable snapshot without locking.

### Q14. What are the trade-offs of immutable state?

Benefits:

* simpler concurrency
* safer sharing
* easier testing
* fewer race conditions

Costs:

* more allocations
* copying overhead
* possible GC pressure
* more complex update patterns

### Q15. How does immutability interact with the Java Memory Model?

Properly constructed immutable objects, particularly those with final fields, receive strong initialization guarantees. However, references to those objects still need appropriate safe-publication mechanisms.

### Q16. How would you implement a concurrent counter using immutable state?

Represent the counter as an immutable value:

```java
record Counter(long value) {
    Counter increment() {
        return new Counter(value + 1);
    }
}
```

and store it in:

```java
AtomicReference<Counter>
```

with atomic update operations.

### Q17. When might immutability hurt performance?

When high-frequency updates cause excessive object allocation, copying, or garbage collection.

### Q18. How does immutability help distributed systems?

Immutable messages and events can be safely shared, retried, logged, replayed, and processed by multiple consumers.

### Q19. Does immutable state guarantee a transactionally consistent system?

No.

Immutability solves state mutation concerns but does not provide distributed transaction guarantees.

### Q20. How would you balance immutability and mutable infrastructure in a production backend?

Keep domain state and business transformations as immutable/stateless as practical while isolating mutable infrastructure such as:

* caches
* connection pools
* queues
* databases
* executors

behind well-defined concurrency-safe boundaries.

---

# 56. Quick Revision

```text
Immutability + Concurrency
│
├── Immutable Object
│   └── State cannot change after construction
│
├── Benefits
│   ├── Safe sharing
│   ├── Less synchronization
│   ├── Fewer race conditions
│   ├── Easier testing
│   └── Better reasoning
│
├── Important Distinctions
│   ├── final ≠ immutable
│   ├── Record ≠ deep immutable
│   ├── Immutable ≠ thread-safe application
│   └── Thread-safe ≠ pure
│
├── Techniques
│   ├── Defensive copying
│   ├── Immutable collections
│   ├── Immutable snapshots
│   ├── AtomicReference
│   └── Persistent data structures
│
├── Java Memory Model
│   ├── final fields
│   ├── Visibility
│   └── Safe publication
│
├── Architecture
│   ├── Immutable domain state
│   ├── Pure business logic
│   ├── Immutable messages
│   └── Mutable infrastructure boundaries
│
└── SDE-3
    ├── Allocation trade-offs
    ├── GC pressure
    ├── Atomic state transitions
    ├── Event-driven systems
    ├── Replay
    └── Distributed systems
```

---

# 57. Key Takeaways

1. **Immutability is one of the simplest ways to reduce concurrency complexity.**
2. Immutable objects can safely be shared between threads for reading.
3. `final` fields do not automatically make an object deeply immutable.
4. Records are useful for immutable-style data but require care with mutable components.
5. Defensive copying protects immutable classes from mutable inputs and outputs.
6. Deep immutability requires considering the entire reachable object graph.
7. Immutable objects still need to be safely published between threads.
8. `AtomicReference<ImmutableState>` is a powerful pattern for concurrent state transitions.
9. Immutable collections and concurrent collections solve different problems.
10. Immutable snapshots work particularly well for read-heavy shared state.
11. Immutable events are useful in event-driven and replay-based systems.
12. Immutability can increase allocation and GC pressure, so performance should be measured.
13. Immutability does not eliminate all concurrency mechanisms.
14. A strong production architecture often combines **immutable domain data + pure business logic + explicit concurrency-safe mutable infrastructure**.
15. At SDE-3 level, think beyond "immutable = thread-safe" and reason about **safe publication, atomic state transitions, memory visibility, allocation, event replay, and distributed-system boundaries**.

---

# 58. Related Topics

* [06-Immutability](../01-Functional-Programming-Fundamentals/06-Immutability.md)
* [07-Side-Effects](../01-Functional-Programming-Fundamentals/07-Side-Effects.md)
* [37-Functional-Exception-Handling](./37-Functional-Exception-Handling.md)
* [38-Function-Composition-Patterns](./38-Function-Composition-Patterns.md)
* [39-Functional-Programming-with-Concurrency](./39-Functional-Programming-with-Concurrency.md)
* [43-Performance-Considerations](./43-Performance-Considerations.md)
* [44-Common-Mistakes-and-Anti-Patterns](./44-Common-Mistakes-and-Anti-Patterns.md)
* [45-Functional-Programming-Interview-Questions](./45-Functional-Programming-Interview-Questions.md)

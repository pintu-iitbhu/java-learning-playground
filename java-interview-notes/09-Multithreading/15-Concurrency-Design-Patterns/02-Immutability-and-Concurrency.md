# Immutability and Concurrency

> Immutability is one of the safest and most powerful concurrency design techniques. An immutable object cannot change after construction, which dramatically reduces the need for synchronization when the object is shared between threads.

---

## 1. What Is Immutability?

An object is **immutable** when its observable state cannot be changed after the object has been created.

Example:

```java
public final class User {

    private final String name;
    private final int age;

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
```

Once constructed:

```java
User user = new User("Pintu", 30);
```

the state of `user` cannot be changed.

There are no methods such as:

```java
user.setName(...);
user.setAge(...);
```

---

# 2. Why Immutability Matters in Concurrency

The fundamental concurrency problem is:

```text
Multiple Threads
       ↓
Shared Mutable State
       ↓
Race Conditions
       ↓
Synchronization Required
```

Immutability removes the mutable part:

```text
Multiple Threads
       ↓
Shared Immutable State
       ↓
No state mutation
       ↓
Much less synchronization
```

Consider:

```java
User user = new User("Pintu", 30);
```

Multiple threads can safely read:

```java
user.getName();
user.getAge();
```

because no thread can modify the object's state.

---

# 3. Mutable vs Immutable Object

## Mutable

```java
public class User {

    private String name;

    public User(String name) {
        this.name = name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
```

State can change:

```text
User
 |
 └── name = "Pintu"

       ↓

name = "Rahul"
```

If the object is shared between threads, concurrent modification needs consideration.

---

## Immutable

```java
public final class User {

    private final String name;

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
```

State:

```text
User
 |
 └── name = "Pintu"
```

The state cannot change.

---

# 4. Core Principle

A very useful concurrency principle is:

> **If shared state cannot change, concurrent access becomes dramatically simpler.**

Instead of coordinating:

```text
Thread A ──┐
Thread B ──┼──> Shared Mutable Object
Thread C ──┘          ↓
                 Synchronization
```

you can have:

```text
Thread A ──┐
Thread B ──┼──> Shared Immutable Object
Thread C ──┘
```

No synchronization is required merely to read the object's immutable state.

---

# 5. Characteristics of an Immutable Class

A well-designed immutable class generally follows these principles:

1. Make the class `final`.
2. Make fields `private`.
3. Make fields `final`.
4. Initialize all state during construction.
5. Do not provide mutator methods.
6. Do not expose internal mutable objects directly.
7. Defensively copy mutable inputs.
8. Defensively copy mutable objects returned from methods.
9. Do not allow `this` to escape during construction.
10. Ensure the entire object graph is appropriately immutable or safely encapsulated.

Example:

```java
public final class Employee {

    private final long id;
    private final String name;

    public Employee(long id, String name) {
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

# 6. `final` Fields and Immutability

`final` is important, but:

> `final` alone does not make an object immutable.

Consider:

```java
public class User {

    private final List<String> roles;

    public User(List<String> roles) {
        this.roles = roles;
    }

    public List<String> getRoles() {
        return roles;
    }
}
```

The field reference cannot be reassigned:

```java
roles = anotherList;
```

but the list itself can still change:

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

# 7. Defensive Copying

When a class receives a mutable object, make a defensive copy.

Bad:

```java
public final class User {

    private final List<String> roles;

    public User(List<String> roles) {
        this.roles = roles;
    }
}
```

The caller can modify the original list:

```java
List<String> roles = new ArrayList<>();

User user = new User(roles);

roles.add("ADMIN");
```

The internal state of `User` has now changed indirectly.

---

## Correct Approach

```java
public final class User {

    private final List<String> roles;

    public User(List<String> roles) {
        this.roles = List.copyOf(roles);
    }

    public List<String> getRoles() {
        return roles;
    }
}
```

Now the object's state cannot be modified through the original collection.

---

# 8. Defensive Copying on Getters

This is also important.

Bad:

```java
public List<String> getRoles() {
    return roles;
}
```

If `roles` is mutable, callers can modify internal state.

For older Java code:

```java
public List<String> getRoles() {
    return Collections.unmodifiableList(roles);
}
```

For modern Java:

```java
public List<String> getRoles() {
    return List.copyOf(roles);
}
```

The exact choice depends on whether the underlying collection is already immutable and whether a snapshot or view is required.

---

# 9. Immutable Object with Mutable Internal State

Consider:

```java
public final class Account {

    private final List<String> transactions;

    public Account(List<String> transactions) {
        this.transactions = new ArrayList<>(transactions);
    }

    public List<String> getTransactions() {
        return transactions;
    }
}
```

This is **not immutable**.

Why?

Because:

```java
account.getTransactions().clear();
```

can still modify the object's state.

A better design:

```java
public final class Account {

    private final List<String> transactions;

    public Account(List<String> transactions) {
        this.transactions = List.copyOf(transactions);
    }

    public List<String> getTransactions() {
        return transactions;
    }
}
```

---

# 10. Deep Immutability

This distinction is important.

An object may have immutable fields but reference mutable objects.

Example:

```java
public final class Order {

    private final Customer customer;

    public Order(Customer customer) {
        this.customer = customer;
    }
}
```

If:

```java
Customer
```

is mutable, then:

```text
Order
  ↓
Customer
  ↓
Mutable State
```

The `Order` object is not deeply immutable.

### Deep immutability

The entire reachable object graph must be immutable or safely encapsulated.

```text
Immutable Order
      ↓
Immutable Customer
      ↓
Immutable Address
      ↓
Immutable Country
```

---

# 11. Java `String` as an Immutable Object

`String` is one of the most important immutable classes in Java.

```java
String name = "Pintu";
```

Operations such as:

```java
name.toUpperCase();
```

do not modify the existing `String`.

Instead, they return another `String`.

Conceptually:

```text
"Pintu"
   │
   └── toUpperCase()
          ↓
       "PINTU"
```

The original object remains unchanged.

This makes strings naturally safe to share between threads.

---

# 12. Benefits of Immutability in Concurrent Systems

## 12.1 No Race Conditions on Immutable State

If state cannot change:

```text
Thread A → read
Thread B → read
Thread C → read
```

there is no write-write or read-write race on that state.

---

## 12.2 Reduced Synchronization

Immutable objects usually don't require locks for concurrent reads.

This reduces:

```text
Lock acquisition
Lock contention
Blocking
Context switching
Complexity
```

---

## 12.3 Easier Reasoning

Mutable shared state requires reasoning about:

```text
Who changes it?
When?
Under which lock?
Which thread sees the change?
```

Immutable state simplifies this dramatically.

---

## 12.4 Easier Testing

Immutable objects are easier to test because their state cannot unexpectedly change after creation.

---

## 12.5 Safer Caching

Immutable objects are excellent candidates for caching.

```java
Map<String, UserProfile> cache;
```

If `UserProfile` is immutable, multiple threads can safely reuse the same instance.

---

## 12.6 Safe Sharing

An immutable object can often be safely shared among:

```text
Threads
Caches
Queues
Requests
Services
Components
```

without synchronization around its internal state.

---

# 13. Immutability and Thread Safety

Immutability and thread safety are closely related but not identical.

```text
Immutable
    ↓
Usually naturally thread-safe
```

But:

```text
Thread-safe
    ≠
Immutable
```

For example:

```java
public class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }
}
```

This class can be thread-safe while still being mutable.

So:

```text
Immutable → often thread-safe
Thread-safe → may still be mutable
```

---

# 14. Immutability vs Synchronization

### Mutable + Synchronization

```text
Shared Mutable State
        ↓
     Lock
        ↓
   Safe Access
```

### Immutable

```text
Shared Immutable State
        ↓
   Safe Sharing
```

Example:

```java
public final class Config {

    private final String host;
    private final int port;

    public Config(String host, int port) {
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

Many threads can safely read the same configuration.

---

# 15. Immutability and `volatile`

Immutability can also reduce the need for `volatile` in certain designs.

For example, instead of mutating a configuration object:

```java
config.setTimeout(5000);
config.setRetries(3);
```

create a new immutable configuration:

```java
Config newConfig =
        new Config(5000, 3);
```

Then publish the new object safely.

A common pattern is:

```java
private volatile Config config;
```

where the **reference** is volatile and each `Config` instance is immutable.

This gives:

```text
volatile reference
       +
immutable object
       ↓
safe replacement of configuration snapshots
```

Example:

```java
public final class Config {

    private final int timeout;
    private final int retries;

    public Config(int timeout, int retries) {
        this.timeout = timeout;
        this.retries = retries;
    }

    public int getTimeout() {
        return timeout;
    }

    public int getRetries() {
        return retries;
    }
}
```

Then:

```java
private volatile Config config;

public void updateConfig() {
    config = new Config(5000, 3);
}
```

Readers can obtain a consistent immutable snapshot.

---

# 16. Copy-on-Write and Immutability

A related concurrency technique is:

> Don't modify shared state; create a new version.

Conceptually:

```text
Old State
   ↓
Create New State
   ↓
Publish New State
   ↓
Readers use new snapshot
```

This is particularly useful when:

```text
Reads >> Writes
```

Examples include:

* configuration
* routing tables
* feature flags
* read-mostly metadata
* snapshots

Java's:

```java
CopyOnWriteArrayList
```

uses a related strategy.

---

# 17. Immutable State in Backend Services

A backend service often has state such as:

```text
Application Configuration
Feature Flags
Routing Configuration
Security Configuration
Static Metadata
Reference Data
```

Instead of frequently mutating shared objects:

```text
Shared Mutable Config
        ↓
Synchronization
        ↓
Concurrent Readers
```

use immutable snapshots:

```text
Config V1
   ↓
Config V2
   ↓
Config V3
```

Readers can continue using the snapshot they obtained.

---

# 18. Immutable DTOs

Immutable DTOs are useful when data is passed between threads.

Example:

```java
public record PaymentRequest(
        String transactionId,
        long amount,
        String currency
) {
}
```

Records are particularly convenient for immutable data carriers, although the immutability of a record is only **shallow** if its components reference mutable objects.

For example:

```java
record Request(List<String> items) {}
```

does not automatically make `items` immutable.

You still need appropriate defensive copying.

---

# 19. Immutable Collections

Modern Java provides convenient immutable collection factories:

```java
List.of(...)
Set.of(...)
Map.of(...)
List.copyOf(...)
Set.copyOf(...)
Map.copyOf(...)
```

Example:

```java
List<String> roles =
        List.of("USER", "ADMIN");
```

Attempting to modify it:

```java
roles.add("MANAGER");
```

throws:

```text
UnsupportedOperationException
```

This is useful for preventing accidental mutation.

---

# 20. Immutable vs Unmodifiable

These are not exactly the same concept.

### Unmodifiable View

```java
List<String> view =
        Collections.unmodifiableList(list);
```

The caller cannot modify through `view`, but the underlying `list` can still change.

```text
Original List
     ↓
Mutable
     ↑
Unmodifiable View
```

Changes to the original list may be visible through the view.

### Immutable Copy

```java
List<String> copy =
        List.copyOf(list);
```

The returned collection is an immutable snapshot.

Conceptually:

```text
Original List
     ↓
Create Copy
     ↓
Immutable List
```

This distinction matters in concurrent designs.

---

# 21. Immutability and Object References

Consider:

```java
final User user;
```

`final` means the reference cannot be reassigned:

```java
user = anotherUser; // Not allowed after initialization
```

It does **not** necessarily mean:

```java
user
```

cannot change internally.

Therefore:

```text
final reference
      ≠
immutable object
```

This is one of the most common Java interview traps.

---

# 22. Immutability and Final Fields

Java's `final` fields have important Java Memory Model semantics.

When an object is correctly constructed, final-field semantics provide stronger guarantees for visibility of final field values after construction.

Example:

```java
public final class User {

    private final String name;
    private final int age;

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

This contributes to safe sharing of immutable objects.

However:

> `final` fields do not replace correct publication for every concurrency scenario.

Safe publication still matters.

---

# 23. Constructor Requirements

For immutable classes:

```java
public final class User {

    private final String name;

    public User(String name) {
        this.name = name;
    }
}
```

All required state should be initialized before the object becomes visible to other threads.

Avoid allowing `this` to escape:

```java
public User() {
    Registry.register(this);
}
```

The object could become visible before construction has completed.

---

# 24. Builder Pattern with Immutable Objects

A builder is often used when an immutable object has many fields.

```java
public final class User {

    private final String name;
    private final int age;

    private User(Builder builder) {
        this.name = builder.name;
        this.age = builder.age;
    }

    public static class Builder {

        private String name;
        private int age;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }
}
```

Usage:

```java
User user = new User.Builder()
        .name("Pintu")
        .age(30)
        .build();
```

The builder itself is mutable, but the resulting `User` can be immutable.

---

# 25. Immutability and Functional Programming

Functional programming favors:

```text
Immutable Data
+
Pure Functions
+
No Shared Mutable State
```

Instead of:

```java
state.setValue(newValue);
```

use:

```java
State newState =
        state.withValue(newValue);
```

Conceptually:

```text
State V1
   ↓
Transformation
   ↓
State V2
```

This approach can make concurrent systems easier to reason about.

---

# 26. Common Mistakes

## Mistake 1 — Only Making Fields `final`

```java
private final List<String> users;
```

The list can still be mutable.

---

## Mistake 2 — Returning Mutable Collections

```java
return users;
```

This exposes internal state.

---

## Mistake 3 — Trusting Input References

```java
this.users = users;
```

The caller may mutate `users`.

Use:

```java
this.users = List.copyOf(users);
```

when appropriate.

---

## Mistake 4 — Shallow Immutability

```java
final Customer customer;
```

If `Customer` is mutable, the object graph isn't deeply immutable.

---

## Mistake 5 — Allowing `this` to Escape

Do not publish the object before construction is complete.

---

## Mistake 6 — Confusing Unmodifiable With Immutable

```java
Collections.unmodifiableList(...)
```

may only provide an unmodifiable view.

---

# 27. When Immutability Is Not Ideal

Immutability has trade-offs.

Suppose an object contains a huge data structure:

```text
Large Object
    ↓
Small update
    ↓
Create complete copy
```

Repeated copying may be expensive.

For example:

```text
10 million element collection
        ↓
one element changes
        ↓
copy entire collection
```

This can be inefficient.

Possible alternatives include:

* Controlled synchronization
* Copy-on-write
* Persistent data structures
* Structural sharing
* Partitioned mutable state
* Specialized concurrent data structures

The right choice depends on the workload.

---

# 28. Immutability vs Copy-on-Write

| Property       | Immutability        | Copy-on-Write              |
| -------------- | ------------------- | -------------------------- |
| State mutation | Not allowed         | Creates new version        |
| Readers        | Usually very cheap  | Usually very cheap         |
| Writes         | Create new object   | Create new copy            |
| Memory usage   | Can increase        | Can increase significantly |
| Best for       | Stable shared state | Read-heavy workloads       |
| Example        | Immutable config    | `CopyOnWriteArrayList`     |

---

# 29. Immutability vs Thread Safety

| Concept         | Meaning                                           |
| --------------- | ------------------------------------------------- |
| Immutable       | State cannot change                               |
| Thread-safe     | Correct under concurrent access                   |
| Lock-free       | Progress without traditional locks                |
| Stateless       | Behavior doesn't depend on mutable instance state |
| Thread-confined | State belongs to one thread                       |

Important relationship:

```text
Immutable
    ↓
Naturally easier to make thread-safe
```

But:

```text
Thread-safe
    ↓
Does not imply immutable
```

---

# 30. Production Design Example

Suppose a payment service needs configuration:

```java
public final class PaymentConfig {

    private final int timeoutMs;
    private final int retryCount;
    private final String endpoint;

    public PaymentConfig(
            int timeoutMs,
            int retryCount,
            String endpoint) {

        this.timeoutMs = timeoutMs;
        this.retryCount = retryCount;
        this.endpoint = endpoint;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public String getEndpoint() {
        return endpoint;
    }
}
```

Configuration can be shared by many request-processing threads:

```text
Request Thread 1 ──┐
Request Thread 2 ──┤
Request Thread 3 ──┼──> Immutable PaymentConfig
Request Thread 4 ──┤
Request Thread 5 ──┘
```

No lock is required merely to read:

```java
config.getTimeoutMs();
config.getRetryCount();
```

If configuration changes, create a new object:

```java
config = new PaymentConfig(
        5000,
        3,
        "https://payment-service"
);
```

rather than mutating the existing configuration.

---

# 31. Interview Questions

## Basic

### Q1. What is an immutable object?

An object whose observable state cannot be changed after construction.

### Q2. Why are immutable objects useful in multithreading?

Because multiple threads can safely share immutable state without synchronization for state mutation.

### Q3. Is `String` immutable?

Yes.

---

## Intermediate

### Q4. Does `final` make an object immutable?

No.

`final` prevents reassignment of a reference or modification of a primitive field, but the referenced object may still be mutable.

### Q5. How do you create an immutable class?

Typically:

```text
final class
private fields
final fields
constructor initialization
no setters
defensive copies
no mutable state exposure
safe publication
```

### Q6. What is defensive copying?

Creating a separate copy of mutable state so external code cannot modify the object's internal state.

---

## Advanced

### Q7. What is deep immutability?

The object's entire reachable state is immutable or safely encapsulated.

### Q8. Is `Collections.unmodifiableList()` immutable?

Not necessarily. It provides an unmodifiable view; the underlying collection can still change.

### Q9. Why are immutable objects useful for caching?

Because their state cannot unexpectedly change while multiple threads are using the cached instance.

---

## SDE2

### Q10. How would you safely update shared configuration?

A common design is:

```text
Immutable Configuration
          +
volatile reference
          ↓
Atomic snapshot replacement
```

Readers use the immutable snapshot while updates publish a new configuration object.

### Q11. Why is immutability preferred over synchronization when possible?

Because it removes shared mutation rather than merely protecting shared mutation.

---

## SDE3

### Q12. How would you design a high-throughput read-heavy system?

Consider:

```text
Immutable State
+
Snapshot Replacement
+
Safe Publication
+
Copy-on-Write
+
Structural Sharing
```

The exact solution depends on update frequency, memory constraints, object size, and consistency requirements.

---

# 32. Key Takeaways

```text
1. Immutability eliminates state mutation.

2. Immutable objects are naturally easier to share between threads.

3. Shared immutable state requires much less synchronization.

4. final does not automatically mean immutable.

5. Defensive copying is essential when mutable objects are involved.

6. Deep immutability matters when objects contain nested mutable state.

7. List.copyOf(), Set.copyOf(), and Map.copyOf() are useful for immutable collections.

8. Collections.unmodifiableX() provides an unmodifiable view, not necessarily an immutable snapshot.

9. Immutable objects are excellent candidates for caching.

10. Immutable configuration + volatile reference is a useful snapshot-update pattern.

11. Immutability does not mean zero memory cost.

12. Large immutable structures may require copying or structural-sharing techniques.

13. Thread-safe and immutable are different concepts.

14. Avoid letting this escape during construction.

15. Prefer eliminating shared mutable state over protecting it with locks whenever practical.
```

---

# 33. Mental Model

The most important mental model:

```text
                 CONCURRENCY
                     │
                     ↓
            Shared Mutable State
                     │
                     ↓
             Synchronization
                     │
            ┌────────┴────────┐
            ↓                 ↓
          Locks            Atomics
            │                 │
            └────────┬────────┘
                     │
                     ↓
              Complexity
                     │
                     ↓
              Can we remove
              the mutation?
                     │
                    YES
                     │
                     ↓
                IMMUTABILITY
                     │
                     ↓
             Safe Sharing
                     │
                     ↓
        Simpler Concurrent Design
```

> **The best concurrency bug is often the one you eliminate by making the state immutable.**

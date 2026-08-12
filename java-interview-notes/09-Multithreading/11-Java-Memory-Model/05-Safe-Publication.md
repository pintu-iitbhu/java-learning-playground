# Safe Publication

## 1. Overview

**Safe publication** is the process of making an object created by one thread safely visible to other threads.

Creating an object and sharing its reference with another thread are two different concerns.

Consider:

```java
class User {

    String name;
    int age;

    User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

One thread creates the object:

```java
User user = new User("Pintu", 25);
```

and another thread accesses it.

The important question is:

> **How does the second thread know that it sees the fully initialized state of the object?**

Without proper publication, another thread may not have the required visibility guarantees.

Safe publication establishes the necessary **happens-before relationship** between object construction and another thread's use of the object.

The core idea is:

```text
Object Construction
       ↓
Safe Publication
       ↓
Happens-Before
       ↓
Other Thread
       ↓
Safely Observes Object
```

---

# 2. Why Safe Publication Matters

A common misconception is:

> "If the constructor finished, every other thread automatically sees the complete object."

That is not a sufficient assumption for concurrent programming.

Suppose:

```java
class Configuration {

    int timeout;
    String endpoint;

    Configuration() {
        timeout = 5000;
        endpoint = "https://example.com";
    }
}
```

Thread A:

```java
configuration = new Configuration();
```

Thread B:

```java
Configuration config = configuration;

System.out.println(config.timeout);
System.out.println(config.endpoint);
```

The important question is:

```text
How was configuration published?
```

If the reference is shared without an appropriate synchronization mechanism, the program may not have the required memory-consistency guarantees.

---

# 3. Object Construction vs Object Publication

These are two separate operations conceptually.

```text
             Object Creation
                   │
                   ↓
             Constructor
                   │
                   ↓
          Fully Constructed Object
                   │
                   ↓
             Object Publication
                   │
                   ↓
             Other Thread
```

A correct constructor does not automatically mean safe publication.

You need both:

```text
Correct Construction
        +
Safe Publication
```

---

# 4. What Can Go Wrong?

Unsafe publication can lead to another thread observing:

* stale values
* default values instead of expected values
* incompletely visible state
* inconsistent object state
* visibility problems between related fields

The exact behavior depends on the object, publication mechanism, synchronization, and JMM rules.

The important principle is:

> **Do not rely on accidental visibility. Establish a valid synchronization relationship.**

---

# 5. Example of Unsafe Publication

Consider:

```java
class Config {

    int timeout;
    String endpoint;

    Config() {
        timeout = 5000;
        endpoint = "https://example.com";
    }
}
```

Shared reference:

```java
class Application {

    static Config config;

    static void initialize() {
        config = new Config();
    }
}
```

Thread A:

```java
Application.initialize();
```

Thread B:

```java
Config config = Application.config;

if (config != null) {
    System.out.println(config.timeout);
    System.out.println(config.endpoint);
}
```

The reference is shared, but no synchronization establishes how the fully initialized object becomes visible to Thread B.

This is an example of **unsafe publication**.

---

# 6. Safe Publication

A publication mechanism should establish a happens-before relationship between:

```text
Object Construction
        ↓
Publication
        ↓
Object Consumption
```

Conceptually:

```text
Thread A                         Thread B

construct object
     │
     ↓
publish object
     │
     │ happens-before
     ↓
                               acquire/read
                                    │
                                    ↓
                               use object
```

The Java platform provides several ways to achieve this.

---

# 7. Common Safe Publication Mechanisms

Important mechanisms include:

```text
1. synchronized
2. volatile
3. Lock / ReentrantLock
4. static initialization
5. final fields
6. Thread.start()
7. Thread.join()
8. Future
9. Executor / concurrent utilities
10. Concurrent collections
11. Atomic references
```

Each mechanism establishes memory-consistency guarantees in different ways.

---

# 8. Safe Publication Using synchronized

One of the simplest approaches is synchronization.

```java
class ConfigManager {

    private Config config;

    synchronized void initialize() {
        config = new Config();
    }

    synchronized Config getConfig() {
        return config;
    }
}
```

Thread A:

```java
manager.initialize();
```

Thread B:

```java
Config config = manager.getConfig();
```

Conceptually:

```text
Thread A

construct Config
      ↓
synchronized initialize()
      ↓
monitor unlock
      │
      │ happens-before
      ↓
monitor lock
      ↓
synchronized getConfig()
      ↓
read Config

Thread B
```

The monitor synchronization establishes the required visibility.

---

# 9. Safe Publication Using volatile

A common publication technique is a volatile reference.

```java
class ConfigManager {

    private volatile Config config;

    void initialize() {
        config = new Config();
    }

    Config getConfig() {
        return config;
    }
}
```

Thread A:

```java
config = new Config();
```

Thread B:

```java
Config c = config;
```

The volatile write and subsequent volatile read establish the required memory relationship.

Conceptually:

```text
Thread A                         Thread B

construct Config
     │
     ↓
volatile write reference
     │
     │ happens-before
     ↓
                              volatile read reference
                                      │
                                      ↓
                                  use object
```

This is a very important publication pattern.

---

# 10. Why Volatile Publication Works

Suppose:

```java
class Config {

    int timeout;
    String endpoint;
}
```

Thread A:

```java
Config c = new Config();

c.timeout = 5000;
c.endpoint = "https://example.com";

config = c; // volatile
```

Thread B:

```java
Config c = config; // volatile read

if (c != null) {
    System.out.println(c.timeout);
    System.out.println(c.endpoint);
}
```

The important ordering is:

```text
Initialize fields
       ↓
volatile reference write
       ↓
volatile reference read
       ↓
read initialized fields
```

The volatile publication provides the required visibility and ordering semantics.

---

# 11. Volatile Does Not Make the Object Immutable

This is a critical distinction.

Consider:

```java
volatile Config config;
```

The `volatile` modifier applies to the **reference**, not automatically to every field inside the object.

Therefore:

```text
volatile reference
       ≠
volatile object fields
```

For example:

```java
config.timeout = 10000;
```

is still a normal field write unless `timeout` itself has appropriate synchronization.

Safe publication guarantees visibility of the object's state at publication time, but it does not automatically make later mutations thread-safe.

---

# 12. Safe Publication vs Thread Safety

These concepts are different.

### Safe Publication

Answers:

> Can another thread safely see the object's initialized state?

### Thread Safety

Answers:

> Can multiple threads safely interact with the object concurrently?

For example:

```java
class Counter {

    int count;

    Counter() {
        count = 0;
    }
}
```

You may safely publish:

```java
volatile Counter counter;
```

but:

```java
counter.count++;
```

can still be unsafe when multiple threads modify it concurrently.

Therefore:

```text
Safe Publication
      ≠
Thread Safety
```

---

# 13. Safe Publication Using static Initialization

Class initialization is one of the simplest and strongest ways to safely publish immutable or effectively immutable shared objects.

Example:

```java
class Configuration {

    static final Config INSTANCE = new Config();

    private Configuration() {
    }
}
```

Access:

```java
Config config = Configuration.INSTANCE;
```

Class initialization is performed with JVM-defined synchronization semantics.

Therefore, static initialization provides a safe publication mechanism.

This is one reason the initialization-on-demand holder idiom works well.

---

# 14. Initialization-on-Demand Holder Idiom

Example:

```java
class Singleton {

    private Singleton() {
    }

    private static class Holder {
        static final Singleton INSTANCE = new Singleton();
    }

    static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

The JVM initializes the nested class when it is first actively used.

The static field is initialized as part of class initialization.

Conceptually:

```text
First getInstance()
       ↓
Holder class initialization
       ↓
Create Singleton
       ↓
Safely publish INSTANCE
       ↓
Return INSTANCE
```

This avoids explicit locking in the common access path.

---

# 15. Safe Publication Through Thread.start()

Actions performed before calling:

```java
thread.start();
```

happen-before actions performed by the started thread.

Example:

```java
class Config {
    int timeout;
}

Config config = new Config();
config.timeout = 5000;

Thread worker = new Thread(() -> {
    System.out.println(config.timeout);
});

worker.start();
```

The initialization performed before `start()` is properly ordered before actions in the new thread.

Conceptually:

```text
Main Thread

construct object
      ↓
initialize object
      ↓
start()
      │
      │ happens-before
      ↓
Worker Thread
      ↓
use object
```

This is a safe way to publish state to a newly created thread.

---

# 16. Safe Publication Through Thread.join()

`join()` provides the opposite style of coordination.

Suppose:

```java
Config config;

Thread worker = new Thread(() -> {
    config = new Config();
    config.timeout = 5000;
});

worker.start();
worker.join();

System.out.println(config.timeout);
```

The worker's actions happen-before the successful return from:

```java
worker.join();
```

Therefore, the main thread can safely observe the completed worker actions.

Conceptually:

```text
Worker Thread

construct object
      ↓
initialize object
      ↓
thread terminates
      │
      │ happens-before
      ↓
Main Thread
      ↓
join() returns
      ↓
use object
```

---

# 17. Safe Publication Through Future

A `Future` can also establish the required memory-consistency relationship.

Example:

```java
Future<Config> future =
        executor.submit(() -> {
            Config config = new Config();
            config.timeout = 5000;
            return config;
        });

Config config = future.get();
```

The asynchronous computation constructs the object.

Then:

```java
future.get();
```

retrieves the result after the computation completes.

The Future's memory-consistency guarantees ensure that the result is safely visible to the receiving thread.

Conceptually:

```text
Worker Thread

construct
   ↓
initialize
   ↓
complete Future
   │
   │ happens-before
   ↓
Main Thread
   ↓
future.get()
   ↓
use object
```

---

# 18. Safe Publication Through Executor Framework

The executor framework provides memory-consistency guarantees around task submission and execution.

Example:

```java
Config config = new Config();
config.timeout = 5000;

executor.submit(() -> {
    System.out.println(config.timeout);
});
```

The task execution mechanism establishes the necessary relationship between the submitting thread's actions and the task's execution.

This is one reason higher-level concurrency abstractions are preferable to manually managing shared thread state.

---

# 19. Safe Publication Through Concurrent Collections

Concurrent collections also provide defined memory-consistency behavior.

For example:

```java
ConcurrentHashMap<String, Config> configs =
        new ConcurrentHashMap<>();
```

Thread A:

```java
Config config = new Config();
config.timeout = 5000;

configs.put("default", config);
```

Thread B:

```java
Config config = configs.get("default");

if (config != null) {
    System.out.println(config.timeout);
}
```

The concurrent collection provides the synchronization semantics required for communication through the collection.

This is one reason you should use:

```text
ConcurrentHashMap
BlockingQueue
CopyOnWriteArrayList
```

instead of trying to implement equivalent synchronization manually.

---

# 20. Safe Publication Through AtomicReference

An atomic reference can also be used for safe publication.

Example:

```java
AtomicReference<Config> configRef =
        new AtomicReference<>();
```

Producer:

```java
Config config = new Config();
config.timeout = 5000;

configRef.set(config);
```

Consumer:

```java
Config config = configRef.get();

if (config != null) {
    System.out.println(config.timeout);
}
```

The atomic reference provides defined memory-consistency semantics.

For simple publication, a volatile reference is often sufficient.

Use an atomic reference when you also need atomic reference operations such as:

```java
compareAndSet()
getAndSet()
updateAndGet()
accumulateAndGet()
```

---

# 21. Safe Publication Through Lock

Explicit locks can safely publish an object.

```java
class ConfigManager {

    private final Lock lock = new ReentrantLock();

    private Config config;

    void initialize() {
        lock.lock();

        try {
            config = new Config();
            config.timeout = 5000;
        } finally {
            lock.unlock();
        }
    }

    Config getConfig() {
        lock.lock();

        try {
            return config;
        } finally {
            lock.unlock();
        }
    }
}
```

The lock establishes the required memory-consistency relationship.

Conceptually:

```text
unlock
  │
  │ happens-before
  ↓
subsequent lock
```

---

# 22. Safe Publication Through Immutable Objects

One of the best concurrency techniques is to avoid mutation altogether.

Example:

```java
final class Config {

    private final int timeout;
    private final String endpoint;

    Config(int timeout, String endpoint) {
        this.timeout = timeout;
        this.endpoint = endpoint;
    }

    int getTimeout() {
        return timeout;
    }

    String getEndpoint() {
        return endpoint;
    }
}
```

Once constructed:

```text
Config
 ↓
Immutable
 ↓
No shared mutation
 ↓
Much easier concurrency reasoning
```

Immutability does not eliminate the need for safe publication, but it dramatically simplifies what happens after publication.

---

# 23. final Fields and Safe Publication

The JMM provides special guarantees for `final` fields of properly constructed objects.

Example:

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

The final-field semantics provide stronger guarantees about seeing properly initialized final fields.

However, this does not mean the entire object is automatically thread-safe.

For example:

```java
class User {

    private final List<String> roles;

    User(List<String> roles) {
        this.roles = roles;
    }
}
```

The reference is final, but the list may still be mutable.

Therefore:

```text
final field
    ≠
immutable object
```

---

# 24. The `this` Escape Problem

One of the most important safe-publication hazards is **publishing `this` during construction**.

Bad example:

```java
class Worker {

    Worker(EventBus bus) {
        bus.register(this);
    }
}
```

The object is being published before its constructor has completed.

Another thread may receive the object while it is still being constructed.

Conceptually:

```text
Constructor starts
      ↓
Object partially initialized
      ↓
this escapes
      ↓
Other thread obtains reference
      ↓
Constructor still executing
```

This is dangerous.

---

# 25. Another `this` Escape Example

Consider:

```java
class Task {

    private int value;

    Task(Executor executor) {

        executor.submit(() -> {
            System.out.println(value);
        });

        value = 42;
    }
}
```

The object submits work involving `this` before construction finishes.

The asynchronous task can potentially run before:

```java
value = 42;
```

has completed.

The problem is not merely visibility.

It is also:

```text
Object lifecycle
+
Construction ordering
+
Safe publication
```

---

# 26. Avoid Publishing `this` from Constructors

A strong rule is:

> **Do not allow `this` to escape from a constructor.**

Avoid:

```java
register(this);
```

inside constructors.

Avoid:

```java
executor.submit(() -> use(this));
```

inside constructors.

Avoid starting a thread from a constructor that directly uses the partially constructed object.

Prefer:

```java
Task task = new Task();
task.start();
```

instead of starting asynchronous work from the constructor.

---

# 27. Safe Publication and Inheritance

Publishing partially initialized objects becomes even more dangerous with inheritance.

Example:

```java
class Parent {

    Parent() {
        register(this);
    }
}
```

A subclass:

```java
class Child extends Parent {

    private int value = 42;

    Child() {
        // subclass initialization
    }
}
```

The parent constructor can expose the object before subclass initialization has completed.

This can result in another thread observing a partially initialized subclass.

Therefore, avoid exposing `this` from constructors, especially in extensible classes.

---

# 28. Safe Publication of Mutable Objects

Suppose:

```java
class Config {

    int timeout;
}
```

You safely publish:

```java
volatile Config config;
```

and later:

```java
config.timeout = 10000;
```

The initial publication may be safe, but the later mutation is a separate concurrency concern.

If another thread reads:

```java
config.timeout
```

without synchronization, you need to analyze whether the later write is safely communicated.

Therefore:

```text
Safe initial publication
        ≠
Safe concurrent mutation
```

This distinction is extremely important.

---

# 29. Safe Publication and Immutability

A better design is often:

```java
final class Config {

    private final int timeout;

    Config(int timeout) {
        this.timeout = timeout;
    }

    int getTimeout() {
        return timeout;
    }
}
```

Instead of:

```java
Config config = new Config();
config.timeout = 5000;
```

prefer:

```java
Config config = new Config(5000);
```

The object becomes immutable after construction.

Then:

```text
Construction
    ↓
Safe Publication
    ↓
No mutation
    ↓
Simple concurrent access
```

This is one of the most effective concurrency design patterns.

---

# 30. Safe Publication and Singleton

Singleton implementations are a classic safe-publication problem.

Incorrect:

```java
class Singleton {

    private static Singleton instance;

    static Singleton getInstance() {

        if (instance == null) {
            instance = new Singleton();
        }

        return instance;
    }
}
```

Multiple threads can concurrently initialize the singleton, and publication semantics are not sufficient for a general thread-safe singleton.

---

# 31. Volatile Singleton

A valid double-checked locking implementation is:

```java
class Singleton {

    private static volatile Singleton instance;

    static Singleton getInstance() {

        if (instance == null) {
            synchronized (Singleton.class) {

                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

Here:

```text
volatile
+
synchronized
+
double check
```

work together.

The volatile reference ensures safe publication and prevents problematic reordering around initialization.

---

# 32. Static Singleton

An even simpler option is static initialization:

```java
class Singleton {

    private static final Singleton INSTANCE =
            new Singleton();

    static Singleton getInstance() {
        return INSTANCE;
    }
}
```

Class initialization provides safe publication.

For lazy initialization:

```java
class Singleton {

    private static class Holder {
        static final Singleton INSTANCE =
                new Singleton();
    }

    static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

This is commonly known as the **Initialization-on-Demand Holder Idiom**.

---

# 33. Safe Publication vs Lazy Initialization

These concepts are often combined but are different.

### Lazy Initialization

Create the object only when needed.

```text
Need object?
   ↓
Create object
```

### Safe Publication

Ensure another thread sees the object correctly.

```text
Create object
   ↓
Safely publish
   ↓
Other thread uses it
```

A solution must satisfy both requirements when lazy initialization is used concurrently.

---

# 34. Safe Publication Through Immutable Static State

Example:

```java
class Constants {

    static final Config CONFIG =
            new Config(5000, "https://example.com");
}
```

Because the object is initialized during class initialization and its state is immutable, it is easy to safely share across threads.

Conceptually:

```text
Class Initialization
       ↓
Object Construction
       ↓
Safe Publication
       ↓
Immutable Shared Object
```

This is one of the simplest concurrency designs.

---

# 35. Safe Publication Through Message Passing

A powerful alternative to sharing mutable state is to transfer ownership through a concurrency mechanism.

For example:

```java
BlockingQueue<Config> queue =
        new LinkedBlockingQueue<>();
```

Producer:

```java
Config config = new Config(5000);
queue.put(config);
```

Consumer:

```java
Config config = queue.take();
```

The queue provides the synchronization required for safe communication.

This is an example of:

```text
Shared memory
      ↓
Communication mechanism
      ↓
Ownership transfer
```

This design is often easier to reason about than unrestricted shared mutable state.

---

# 36. Safe Publication Through ConcurrentHashMap

Example:

```java
ConcurrentHashMap<String, Config> configs =
        new ConcurrentHashMap<>();
```

Producer:

```java
Config config = new Config(5000);
configs.put("default", config);
```

Consumer:

```java
Config config = configs.get("default");
```

The concurrent collection provides defined memory-consistency semantics.

This is preferable to:

```java
HashMap
```

with ad-hoc synchronization.

---

# 37. Safe Publication Through CompletableFuture

Asynchronous APIs can also safely transfer results.

Example:

```java
CompletableFuture<Config> future =
        CompletableFuture.supplyAsync(() -> {
            return new Config(5000);
        });
```

Consumer:

```java
future.thenAccept(config -> {
    use(config);
});
```

The completion of the asynchronous stage and execution of dependent actions have defined memory-consistency semantics.

This makes asynchronous pipelines useful for safely transferring results between threads.

---

# 38. Safe Publication and Dependency Injection

Frameworks such as Spring commonly create objects during application startup and manage their lifecycle.

For example:

```java
@Service
class PaymentService {
}
```

The framework controls object construction and publication.

However, developers should still avoid introducing unsafe shared mutable state.

For example:

```java
@Service
class PaymentService {

    private Map<String, Object> cache =
            new HashMap<>();
}
```

If multiple threads access and mutate the map, framework-managed construction alone does not make the map thread-safe.

Therefore:

```text
Framework-managed lifecycle
        ≠
Automatic thread safety
```

---

# 39. Safe Publication and Stateless Services

A particularly useful backend design is a stateless service.

Example:

```java
@Service
class PaymentService {

    public PaymentResponse process(PaymentRequest request) {
        // local variables
        // immutable dependencies
        // thread-safe collaborators
    }
}
```

If shared state is minimized:

```text
Request
   ↓
Local State
   ↓
Response
```

concurrency becomes much easier to reason about.

This is one reason stateless service design is common in scalable backend systems.

---

# 40. Safe Publication Checklist

When publishing an object, ask:

```text
□ Has construction completed?

□ Is the object fully initialized?

□ Is "this" escaping from the constructor?

□ How is the reference published?

□ Is the reference volatile?

□ Is publication protected by synchronized?

□ Is a Lock being used?

□ Is it published through a concurrent collection?

□ Is it returned through Future/CompletableFuture?

□ Is it created during static initialization?

□ Are fields final?

□ Is the object immutable?

□ Can the object be modified after publication?

□ If it can be modified, how are later writes synchronized?
```

---

# 41. Safe Publication Decision Guide

Use this mental model:

```text
Need to share an object?
          │
          ↓
Can it be immutable?
          │
      ┌───┴───┐
     Yes      No
      │        │
      ↓        ↓
Immutable   Need controlled mutation
      │        │
      ↓        ↓
Safe       synchronized / Lock /
publication volatile / concurrent structure
      │        │
      └────┬───┘
           ↓
     Establish HB
           ↓
     Other threads
     safely observe
```

---

# 42. Common Mistakes

## Mistake 1 — Assuming Constructor Completion Is Enough

Incorrect assumption:

```text
Constructor finished
      ↓
Everyone sees object correctly
```

Safe publication is still required when sharing across threads.

---

## Mistake 2 — Using a Normal Static Field

```java
static Config config;
```

A plain shared reference does not automatically provide safe cross-thread publication.

---

## Mistake 3 — Using volatile Without Understanding Mutation

```java
volatile Config config;
```

makes reference publication safe under the appropriate access pattern, but does not make future mutations of `Config` thread-safe.

---

## Mistake 4 — Publishing `this`

```java
register(this);
```

inside a constructor can expose a partially initialized object.

---

## Mistake 5 — Confusing final With Immutable

```java
final List<String> list;
```

does not make the list immutable.

---

## Mistake 6 — Assuming Spring Makes Objects Thread-Safe

A singleton bean may be accessed by many threads.

The framework-managed lifecycle does not make mutable fields thread-safe.

---

## Mistake 7 — Using sleep() to "Wait for Publication"

Bad:

```java
Thread.sleep(1000);
```

Use proper synchronization or coordination.

---

# 43. Safe Publication Patterns — Comparison

| Mechanism              |   Safe Publication |            Mutual Exclusion | Typical Use                 |
| ---------------------- | -----------------: | --------------------------: | --------------------------- |
| `volatile` reference   |                Yes |                          No | State/reference publication |
| `synchronized`         |                Yes |                         Yes | Shared mutable state        |
| `Lock`                 |                Yes |                         Yes | Advanced locking            |
| Static initialization  |                Yes |                 JVM-managed | Singleton/constants         |
| `final` fields         | Special guarantees |                          No | Immutable objects           |
| `Thread.start()`       |                Yes |                          No | Initial thread state        |
| `Thread.join()`        |                Yes |                          No | Completed thread state      |
| `Future.get()`         |                Yes |                          No | Task result                 |
| Concurrent collections |                Yes |          Internally managed | Shared collections          |
| `AtomicReference`      |                Yes | No general mutual exclusion | Atomic reference updates    |
| `BlockingQueue`        |                Yes |          Internally managed | Producer-consumer           |

---

# 44. Interview Questions

## Basic

### Q1. What is safe publication?

Safe publication is the process of making an object visible to another thread in a way that guarantees the other thread observes the object's properly initialized state according to the JMM.

### Q2. Why is safe publication necessary?

Because object construction and cross-thread visibility are separate concerns. Without safe publication, another thread may not have the required visibility and ordering guarantees.

### Q3. Is object construction alone enough?

No. When an object is shared between threads, an appropriate publication mechanism is required unless another JMM rule already provides the necessary guarantees.

---

## Intermediate

### Q4. How can an object be safely published?

Common mechanisms include:

```text
volatile
synchronized
Lock
static initialization
Thread.start()
Thread.join()
Future
Concurrent collections
AtomicReference
```

### Q5. Does volatile make the entire object thread-safe?

No. It makes the reference volatile. It does not automatically make mutable fields inside the referenced object thread-safe.

### Q6. Does final make an object thread-safe?

No. `final` fields receive special initialization guarantees, but the object may still contain mutable state.

### Q7. What is `this` escape?

It occurs when an object exposes its `this` reference before construction has completed.

---

## SDE2

### Q8. Why does volatile safely publish an object?

A volatile write to the reference happens-before a subsequent volatile read of that reference. Therefore, the writes that occurred before the publication become visible to the consuming thread according to the JMM.

### Q9. Is a volatile reference enough if the object is later mutated?

Not necessarily. Initial publication can be safe while later unsynchronized mutations remain unsafe.

### Q10. Why is static initialization safe for singleton publication?

Class initialization is performed with JVM-defined synchronization semantics, providing the necessary memory-consistency guarantees for safely publishing initialized static state.

### Q11. Why is double-checked locking related to safe publication?

Because the singleton reference must be safely published and initialization must not be observed in an incorrectly reordered state. `volatile` provides the required memory semantics.

---

## SDE3

### Q12. What is the difference between safe publication and thread safety?

Safe publication guarantees that another thread can correctly observe the object's initialized state. Thread safety additionally requires that concurrent operations on the object remain correct.

### Q13. Can a safely published mutable object still be unsafe?

Yes.

Example:

```java
volatile Config config;
```

may safely publish the initial `Config`, but:

```java
config.timeout++;
```

can still be unsafe if multiple threads modify it concurrently.

### Q14. Why is publishing `this` from a constructor dangerous?

Because another thread can obtain the reference before the constructor finishes, allowing it to observe an incompletely initialized object.

### Q15. Why is immutability useful for safe publication?

Once an immutable object is correctly constructed and safely published, no further state mutation needs to be coordinated between threads. This dramatically reduces concurrency complexity.

---

# 45. Real-World Backend Example

Consider a payment service configuration:

```java
final class PaymentConfig {

    private final int timeoutMs;
    private final String endpoint;

    PaymentConfig(int timeoutMs, String endpoint) {
        this.timeoutMs = timeoutMs;
        this.endpoint = endpoint;
    }

    int timeoutMs() {
        return timeoutMs;
    }

    String endpoint() {
        return endpoint;
    }
}
```

Suppose configuration is loaded once:

```java
class PaymentService {

    private volatile PaymentConfig config;

    void loadConfig() {
        PaymentConfig newConfig =
                new PaymentConfig(
                        3000,
                        "https://payments.example.com"
                );

        config = newConfig;
    }

    void process() {
        PaymentConfig current = config;

        if (current != null) {
            // use immutable configuration
        }
    }
}
```

The design combines:

```text
Immutable Object
        +
volatile Reference
        +
Safe Publication
```

This is much easier to reason about than sharing a mutable configuration object whose fields are independently modified.

---

# 46. Safe Publication Architecture

```text
                    Object Creation
                          │
                          ↓
                  Fully Initialize
                          │
                          ↓
                ┌───────────────────┐
                │ Safe Publication  │
                └───────────────────┘
                          │
       ┌──────────────────┼──────────────────┐
       ↓                  ↓                  ↓
   volatile           synchronized       static init
       │                  │                  │
       └──────────────────┼──────────────────┘
                          ↓
                   Happens-Before
                          │
                          ↓
                    Other Thread
                          │
                          ↓
                  Correctly Observes
                    Initialized State
```

---

# 47. Key Takeaways

```text
1. Object construction and object publication are
   separate concepts.

2. Safe publication ensures another thread can correctly
   observe the initialized state of an object.

3. Safe publication requires an appropriate JMM
   synchronization relationship.

4. Common safe publication mechanisms include:
   - volatile
   - synchronized
   - Lock
   - static initialization
   - Thread.start()
   - Thread.join()
   - Future
   - Executor framework
   - Concurrent collections
   - AtomicReference

5. A volatile reference can safely publish an object,
   but it does not make the object's mutable state
   thread-safe.

6. final fields receive special initialization guarantees,
   but final does not mean the entire object is immutable.

7. Never allow "this" to escape from a constructor.

8. Safe publication is not the same as thread safety.

9. Immutable objects are significantly easier to safely
   share between threads.

10. Static initialization is a simple and powerful
    safe-publication mechanism.

11. Concurrent collections and Future provide useful
    higher-level publication mechanisms.

12. Always ask:
    "What establishes the happens-before relationship
     between construction and consumption?"
```

---

# 48. Final Mental Model

Remember:

```text
            Construct Object
                  │
                  ↓
          Fully Initialize It
                  │
                  ↓
           Safely Publish It
                  │
        ┌─────────┴─────────┐
        ↓                   ↓
     volatile            synchronized
        │                   │
        └─────────┬─────────┘
                  ↓
             Happens-Before
                  │
                  ↓
           Consumer Thread
                  │
                  ↓
        Correctly Sees Object
```

The most important distinction to remember is:

> **Safe publication answers "Can another thread correctly see this object's initialized state?" Thread safety answers the broader question "Can multiple threads safely operate on this object concurrently?"**

A well-designed concurrent system often combines **safe publication + immutability + controlled mutation** rather than relying on synchronization everywhere.

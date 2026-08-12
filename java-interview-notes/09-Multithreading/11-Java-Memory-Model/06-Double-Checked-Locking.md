# Double-Checked Locking

## 1. Overview

**Double-Checked Locking (DCL)** is a concurrency pattern used to implement **lazy initialization** while avoiding synchronization on every access after an object has been initialized.

The basic idea is:

```text
First check
    ↓
Is object already initialized?
    ↓
No
    ↓
Acquire lock
    ↓
Second check
    ↓
Is object still not initialized?
    ↓
Yes
    ↓
Initialize object
```

The classic modern Java implementation is:

```java
class Singleton {

    private static volatile Singleton instance;

    private Singleton() {
    }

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

The critical detail is:

```java
private static volatile Singleton instance;
```

Without `volatile`, the implementation is not correctly synchronized under the Java Memory Model.

---

# 2. Why Double-Checked Locking Exists

Consider a simple synchronized singleton:

```java
class Singleton {

    private static Singleton instance;

    static synchronized Singleton getInstance() {

        if (instance == null) {
            instance = new Singleton();
        }

        return instance;
    }
}
```

This is thread-safe.

However, **every call** to `getInstance()` requires monitor acquisition and release.

Conceptually:

```text
getInstance()
      ↓
acquire lock
      ↓
check instance
      ↓
return instance
      ↓
release lock
```

For an object that is initialized only once, repeatedly acquiring the lock may be unnecessary.

DCL attempts to optimize the common case:

```text
Object already initialized
        ↓
Return directly
        ↓
No lock acquisition
```

---

# 3. The Goal of DCL

The desired execution is:

```text
First call:

instance == null
       ↓
acquire lock
       ↓
initialize
       ↓
return


Later calls:

instance != null
       ↓
return immediately
```

Therefore:

```text
DCL
 ↓
Lazy Initialization
+
Thread Safety
+
Avoid locking after initialization
```

---

# 4. The Basic DCL Structure

The pattern consists of two checks:

```java
if (instance == null) {

    synchronized (Singleton.class) {

        if (instance == null) {
            instance = new Singleton();
        }
    }
}
```

The first check is outside the lock.

The second check is inside the lock.

Hence:

```text
Double-Checked
      │
      ├── First check
      │
      └── Second check
```

---

# 5. Why Do We Need the First Check?

Suppose the singleton has already been initialized.

Without the first check:

```java
synchronized (Singleton.class) {
    if (instance == null) {
        instance = new Singleton();
    }
}
```

every caller enters the synchronized block.

With the first check:

```java
if (instance == null) {
    synchronized (Singleton.class) {
        ...
    }
}
```

most callers can return without acquiring the lock.

Common execution:

```text
instance != null
     ↓
skip synchronized
     ↓
return instance
```

This is the primary performance motivation behind DCL.

---

# 6. Why Do We Need the Second Check?

Consider two threads:

```text
Thread A
Thread B
```

Both initially see:

```text
instance == null
```

Both pass the first check.

Then:

```text
Thread A → acquires lock
Thread B → waits
```

Thread A creates the object:

```text
instance = new Singleton();
```

Thread A releases the lock.

Thread B eventually acquires the lock.

If Thread B did not perform the second check, it could create another object.

Therefore:

```text
First check
    ↓
avoid unnecessary locking

Second check
    ↓
prevent duplicate initialization
```

---

# 7. Why the Second Check Must Be Inside the Lock

Correct:

```java
if (instance == null) {

    synchronized (Singleton.class) {

        if (instance == null) {
            instance = new Singleton();
        }
    }
}
```

The second check is protected by the same lock.

This guarantees that only one thread can perform the initialization section at a time.

Conceptually:

```text
Thread A
    ↓
lock
    ↓
second check
    ↓
create
    ↓
unlock

Thread B
    ↓
lock
    ↓
second check
    ↓
already initialized
    ↓
unlock
```

---

# 8. The Historical Broken DCL

The historically problematic implementation looks like:

```java
class Singleton {

    private static Singleton instance;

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

At first glance, this looks correct.

The problem is:

```java
private static Singleton instance;
```

is not `volatile`.

The issue is not simply that two threads might execute the constructor simultaneously.

The deeper problem is **safe publication and instruction reordering**.

---

# 9. Why `new Singleton()` Is Not One Conceptual CPU Operation

Consider:

```java
instance = new Singleton();
```

A simplified conceptual model is:

```text
1. Allocate memory
       ↓
2. Initialize Singleton object
       ↓
3. Assign reference to instance
```

Conceptually:

```text
Allocate
   ↓
Initialize
   ↓
Publish reference
```

For a normal object reference, the JVM and CPU are allowed to perform transformations that are legal under the JMM.

Without the required memory semantics, another thread could observe the reference without having the required guarantees about the object's initialization.

---

# 10. The Dangerous Reordering

Conceptually, an execution might be viewed as:

```text
Allocate memory
       ↓
Publish reference
       ↓
Initialize object
```

instead of:

```text
Allocate memory
       ↓
Initialize object
       ↓
Publish reference
```

The second thread could then observe:

```text
instance != null
```

while the object does not yet have the required visibility guarantees for its initialized state.

This is the core reason the old DCL implementation was broken.

---

# 11. Example of the Problem

Suppose:

```java
class Singleton {

    private int value;

    Singleton() {
        value = 42;
    }
}
```

Thread A:

```text
Allocate object
     ↓
Publish reference
     ↓
Initialize value = 42
```

Thread B:

```text
instance != null
     ↓
read instance.value
```

Without proper memory semantics, Thread B cannot safely rely on observing the fully initialized object merely because it observed a non-null reference.

The important distinction is:

```text
Reference visible
      ≠
Entire object safely visible
```

---

# 12. The Correct DCL

Modern Java DCL uses `volatile`:

```java
class Singleton {

    private static volatile Singleton instance;

    private Singleton() {
    }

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

The key change is:

```java
volatile Singleton instance;
```

---

# 13. Why volatile Fixes DCL

The volatile reference provides memory-consistency semantics around accesses to `instance`.

The important conceptual chain becomes:

```text
Thread A

Construct object
      ↓
Initialize object
      ↓
volatile write instance
      │
      │ happens-before
      ↓
Thread B

volatile read instance
      ↓
Use object
```

The volatile semantics prevent the publication from being observed in an incorrectly ordered manner.

Therefore:

```text
volatile
   ↓
Visibility
+
Ordering
+
Safe Publication
```

for the singleton reference.

---

# 14. What volatile Does Not Do

`volatile` does not make:

```java
new Singleton()
```

an atomic operation.

It also does not make every field inside the singleton volatile.

The important role is:

```text
volatile instance
       ↓
Safe publication of the object reference
       +
Ordering of initialization before publication
```

---

# 15. Why synchronized Alone Is Not Enough for DCL

The synchronized block:

```java
synchronized (Singleton.class) {
    instance = new Singleton();
}
```

does establish synchronization for threads that acquire that monitor.

But the first check:

```java
if (instance == null)
```

occurs **outside the synchronized block**.

Therefore, the first read must have appropriate memory semantics.

Without `volatile`, the unsynchronized read does not have the required visibility/ordering guarantees.

This is why the combination is:

```text
volatile reference
        +
synchronized initialization
```

---

# 16. DCL Execution With Multiple Threads

Suppose:

```text
Thread A
Thread B
Thread C
```

all call:

```java
Singleton.getInstance();
```

Initially:

```text
instance == null
```

### Thread A

```text
First check → null
     ↓
Acquire lock
     ↓
Second check → null
     ↓
Create object
     ↓
volatile write
     ↓
Release lock
```

### Thread B

```text
First check → null
     ↓
Wait for lock
     ↓
Acquire lock
     ↓
Second check → NOT null
     ↓
Release lock
     ↓
Return
```

### Thread C

Depending on timing:

```text
First check → NOT null
     ↓
Return immediately
```

No lock is required for the common initialized path.

---

# 17. DCL State Machine

```text
                 instance == null
                        │
                        ↓
                 First null check
                        │
                 ┌──────┴──────┐
                 │             │
                No            Yes
                 │             │
                 ↓             ↓
              Return      Acquire lock
                               │
                               ↓
                         Second null check
                               │
                       ┌───────┴───────┐
                       │               │
                      No              Yes
                       │               │
                       ↓               ↓
                    Return        Create object
                                       │
                                       ↓
                                Publish reference
                                       │
                                       ↓
                                  Release lock
                                       │
                                       ↓
                                    Return
```

---

# 18. Why the First Check Is Not Synchronized

The whole purpose of DCL is to avoid locking after initialization.

Compare:

### Fully synchronized

```java
static synchronized Singleton getInstance() {
    if (instance == null) {
        instance = new Singleton();
    }

    return instance;
}
```

Every call:

```text
lock
 ↓
check
 ↓
unlock
```

### DCL

```java
if (instance == null) {
    synchronized (...) {
        if (instance == null) {
            instance = new Singleton();
        }
    }
}
return instance;
```

Most calls:

```text
volatile read
 ↓
return
```

This can reduce synchronization overhead in extremely hot access paths.

---

# 19. DCL and Happens-Before

The key happens-before relationships are:

```text
Thread A:

object initialization
        ↓
volatile write
        │
        │ happens-before
        ↓
Thread B:

volatile read
        ↓
object usage
```

And during initialization:

```text
Thread A:

lock
 ↓
initialize
 ↓
unlock
```

The monitor synchronization also establishes memory-ordering relationships for threads acquiring the same lock.

Therefore:

```text
volatile
+
synchronized
+
happens-before
=
correct DCL
```

---

# 20. DCL and Safe Publication

DCL is fundamentally a **safe-publication problem**.

The singleton must be:

```text
1. Constructed correctly
2. Published safely
3. Visible to all threads
4. Initialized only once
```

The pattern addresses these requirements through:

```text
volatile reference
        +
synchronized initialization
        +
double checks
```

---

# 21. DCL and Immutability

DCL is especially easy to reason about when the singleton is immutable.

Example:

```java
final class Configuration {

    private final int timeout;
    private final String endpoint;

    Configuration(int timeout, String endpoint) {
        this.timeout = timeout;
        this.endpoint = endpoint;
    }
}
```

Then:

```java
private static volatile Configuration instance;
```

Once safely published:

```text
Construct
   ↓
Publish
   ↓
Never mutate
   ↓
Safe concurrent reads
```

This is much easier than a mutable singleton.

---

# 22. Mutable Singleton

Suppose:

```java
class Singleton {

    private int counter;

    void increment() {
        counter++;
    }
}
```

Even if the singleton itself is safely published using DCL:

```java
private static volatile Singleton instance;
```

the following remains unsafe:

```java
instance.increment();
```

from multiple threads.

Why?

Because:

```text
Safe Publication
       ≠
Thread-Safe Operations
```

The mutable state still needs appropriate synchronization.

---

# 23. DCL Does Not Solve All Singleton Problems

DCL solves:

```text
Lazy initialization
+
Safe publication
+
Avoid unnecessary locking
+
Single initialization
```

It does not automatically solve:

```text
Mutable state
Race conditions
Deadlocks
External resource safety
Serialization
Reflection
Class loader issues
```

The singleton design itself may still have other concerns.

---

# 24. DCL vs Synchronized Singleton

### Synchronized Singleton

```java
static synchronized Singleton getInstance() {

    if (instance == null) {
        instance = new Singleton();
    }

    return instance;
}
```

Advantages:

* Simple
* Easy to understand
* Correct
* Easy to maintain

Disadvantage:

* Synchronization on every access

---

### Double-Checked Locking

```java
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
```

with:

```java
private static volatile Singleton instance;
```

Advantages:

* Lazy initialization
* Thread-safe
* Avoids lock acquisition after initialization

Disadvantages:

* More complex
* Easy to implement incorrectly
* Requires careful understanding of `volatile` and the JMM

---

# 25. DCL vs Initialization-on-Demand Holder

Often, the Holder idiom is simpler.

```java
class Singleton {

    private Singleton() {
    }

    private static class Holder {
        static final Singleton INSTANCE =
                new Singleton();
    }

    static Singleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

Comparison:

| Feature               | DCL         | Holder Idiom    |
| --------------------- | ----------- | --------------- |
| Lazy initialization   | Yes         | Yes             |
| Thread-safe           | Yes         | Yes             |
| Uses `volatile`       | Yes         | No              |
| Explicit lock         | Yes         | No              |
| Complexity            | Higher      | Lower           |
| Easy to get wrong     | Yes         | Much less       |
| Common recommendation | Situational | Often preferred |

For a simple singleton, the Holder idiom is usually easier to reason about.

---

# 26. DCL vs Enum Singleton

Java also provides an extremely simple singleton mechanism:

```java
enum Singleton {

    INSTANCE;

    void doSomething() {
    }
}
```

Advantages:

* Thread-safe initialization
* Serialization guarantees
* Resistant to many reflection-based construction issues
* Very simple

Disadvantages:

* Cannot extend another class
* Different API/design semantics than a normal class

For many singleton use cases, an enum is worth considering.

---

# 27. DCL and Class Initialization

Class initialization itself provides strong initialization guarantees.

For example:

```java
class Config {

    static final Config INSTANCE = new Config();
}
```

The JVM controls initialization of the class.

Therefore, for many cases:

```text
Class Initialization
       ↓
Safe Publication
```

is preferable to implementing DCL manually.

---

# 28. When DCL Makes Sense

DCL can make sense when:

```text
1. Initialization is expensive.

2. Initialization should be lazy.

3. The object is accessed frequently.

4. Avoiding lock acquisition after initialization
   is beneficial.

5. The implementation team understands JMM semantics.

6. A simpler initialization mechanism is not suitable.
```

However, don't use DCL simply because it looks more "advanced."

---

# 29. When DCL Should Be Avoided

Avoid DCL when:

```text
1. Simple eager initialization is acceptable.

2. Static initialization is sufficient.

3. Holder idiom is sufficient.

4. Enum singleton is appropriate.

5. Synchronization overhead is irrelevant.

6. The added complexity does not provide measurable benefit.
```

A good engineering principle is:

> Prefer the simplest correct concurrency mechanism.

---

# 30. DCL and Performance

DCL attempts to optimize the common path.

After initialization:

```java
if (instance == null) {
    ...
}
```

usually evaluates to:

```text
instance != null
     ↓
return instance
```

without acquiring the lock.

However, modern JVMs optimize synchronization aggressively.

Therefore, you should not automatically assume:

```text
DCL
>
synchronized
```

in every workload.

The correct approach is:

```text
Correctness
    ↓
Benchmark
    ↓
Profile
    ↓
Optimize if necessary
```

---

# 31. The Real Performance Trade-Off

DCL introduces:

```text
volatile read
```

on every access.

A synchronized implementation introduces:

```text
lock acquisition
+
lock release
```

on every access.

The relative cost depends on:

* JVM version
* CPU architecture
* contention
* JIT optimizations
* access frequency
* workload

Therefore, performance claims should be benchmarked rather than assumed.

---

# 32. DCL and volatile Read Cost

After initialization, the common path is approximately:

```text
volatile read
      ↓
instance != null
      ↓
return
```

The volatile read provides the necessary visibility semantics.

It is not equivalent to an ordinary field read from the perspective of the JMM.

Therefore, DCL trades:

```text
Repeated lock operations
```

for:

```text
Volatile reads
```

---

# 33. DCL and Constructor Design

DCL is safer when the constructor:

* fully initializes the object
* does not publish `this`
* does not start asynchronous work
* does not expose mutable internal state
* establishes valid invariants

Avoid:

```java
class Singleton {

    Singleton() {
        globalRegistry.register(this);
    }
}
```

The constructor should not allow the object to escape during construction.

---

# 34. DCL and Exception Handling

Consider:

```java
if (instance == null) {
    synchronized (Singleton.class) {
        if (instance == null) {
            instance = new Singleton();
        }
    }
}
```

If the constructor throws an exception:

```java
new Singleton()
```

does not complete normally.

The reference assignment does not successfully publish a completed object.

Callers should consider whether initialization failures should be retried, propagated, cached, or handled differently.

For many singleton implementations, class initialization naturally handles initialization failure semantics more cleanly.

---

# 35. DCL and Reflection

A private constructor:

```java
private Singleton() {
}
```

does not make a class absolutely impossible to instantiate through reflection.

Reflection can potentially bypass access restrictions.

Therefore, DCL solves concurrency and lazy initialization; it is not a complete security mechanism for singleton uniqueness.

Enum-based singletons have stronger guarantees against reflective construction.

---

# 36. DCL and Serialization

A singleton that implements `Serializable` can potentially produce another instance during deserialization unless appropriate safeguards are used.

For example:

```java
private Object readResolve() {
    return INSTANCE;
}
```

may be used where appropriate.

Again:

```text
DCL
 ↓
Concurrency correctness

Serialization
 ↓
Separate singleton concern
```

Do not mix these concerns.

---

# 37. Common Incorrect Variations

## Incorrect Variation 1

```java
private static Singleton instance;
```

with DCL.

Problem:

```text
Missing volatile
```

---

## Incorrect Variation 2

Only one check:

```java
if (instance == null) {

    synchronized (Singleton.class) {
        instance = new Singleton();
    }
}
```

Problem:

```text
Multiple threads can initialize multiple instances.
```

---

## Incorrect Variation 3

Second check outside the lock:

```java
if (instance == null) {

    synchronized (Singleton.class) {
        // lock
    }

    if (instance == null) {
        instance = new Singleton();
    }
}
```

Problem:

```text
Initialization is not properly protected.
```

---

## Incorrect Variation 4

Volatile local variable instead of field:

```java
Singleton local;
```

The shared singleton reference itself must have the appropriate memory semantics.

---

# 38. Correct DCL Template

Use this pattern when DCL is genuinely appropriate:

```java
public final class Singleton {

    private static volatile Singleton instance;

    private Singleton() {
    }

    public static Singleton getInstance() {

        Singleton result = instance;

        if (result == null) {

            synchronized (Singleton.class) {

                result = instance;

                if (result == null) {
                    result = new Singleton();
                    instance = result;
                }
            }
        }

        return result;
    }
}
```

A simpler equivalent form is:

```java
public static Singleton getInstance() {

    if (instance == null) {

        synchronized (Singleton.class) {

            if (instance == null) {
                instance = new Singleton();
            }
        }
    }

    return instance;
}
```

The first version can make the local-read optimization explicit, but it is more verbose.

For learning purposes, the second version is easier to understand.

---

# 39. DCL Execution Timeline

Initial state:

```text
instance = null
```

Thread A:

```text
T1: first check → null
T2: acquire lock
T3: second check → null
T4: construct object
T5: volatile publication
T6: release lock
```

Thread B:

```text
T1: first check → null
T2: waits for lock
T3: acquires lock
T4: second check → non-null
T5: release lock
T6: return
```

Thread C:

```text
T1: first check → non-null
T2: return
```

This is the intended execution model.

---

# 40. DCL Conceptual Diagram

```text
                 getInstance()
                       │
                       ↓
                First null check
                       │
              ┌────────┴────────┐
              ↓                 ↓
          non-null              null
              │                 │
              ↓                 ↓
           return          acquire lock
                                │
                                ↓
                         Second null check
                                │
                         ┌──────┴──────┐
                         ↓             ↓
                     non-null         null
                         │             │
                         ↓             ↓
                      return      create object
                                       │
                                       ↓
                                volatile publish
                                       │
                                       ↓
                                  release lock
                                       │
                                       ↓
                                    return
```

---

# 41. DCL and the Java Memory Model

The correctness of modern DCL depends on several JMM concepts:

```text
Java Memory Model
       │
       ├── Visibility
       │
       ├── Ordering
       │
       ├── Happens-Before
       │
       ├── volatile semantics
       │
       └── Monitor synchronization
```

This is why DCL should be studied **after**:

```text
01-Java-Memory-Model.md
02-Happens-Before.md
03-Memory-Visibility-and-Reordering.md
04-Memory-Barriers-and-Fences.md
05-Safe-Publication.md
```

The dependency is intentional.

---

# 42. Common Misconceptions

## Misconception 1

> DCL is broken in modern Java.

Not exactly.

The **old implementation without `volatile`** is broken.

Correct modern DCL using `volatile` is valid under the Java Memory Model.

---

## Misconception 2

> synchronized makes the first check safe.

The first check occurs outside the lock.

That is precisely why the shared reference requires appropriate memory semantics.

---

## Misconception 3

> volatile makes Singleton thread-safe.

`volatile` safely publishes the singleton reference.

It does not automatically make mutable methods inside the singleton thread-safe.

---

## Misconception 4

> The constructor runs atomically.

Object creation should not be treated as a single indivisible memory operation.

Construction involves allocation, initialization, and publication.

---

## Misconception 5

> DCL is always faster.

Not necessarily.

Modern JVMs optimize locking significantly.

Measure before choosing DCL for performance reasons.

---

## Misconception 6

> DCL is the best Singleton implementation.

Not necessarily.

Often:

```text
Holder Idiom
or
Enum
or
Static Initialization
```

is simpler and easier to maintain.

---

# 43. Interview Questions

## Basic

### Q1. What is Double-Checked Locking?

DCL is a lazy-initialization pattern that checks whether an object exists before acquiring a lock and checks again inside the lock before creating the object.

### Q2. Why are there two checks?

The first avoids unnecessary locking after initialization.

The second prevents multiple threads from creating the object concurrently.

### Q3. Why is the second check inside the lock?

Because multiple threads can pass the first check simultaneously. The lock serializes initialization.

---

## Intermediate

### Q4. Why must the Singleton instance be volatile?

Because the shared reference must have the required visibility and ordering semantics. `volatile` ensures that publication of the initialized object is safely observed by other threads.

### Q5. What was wrong with the old DCL implementation?

The reference was not volatile, so the implementation did not provide the required safe-publication and ordering guarantees under the JMM.

### Q6. Does volatile make `new Singleton()` atomic?

No.

It provides memory visibility and ordering semantics for the reference.

### Q7. Why can object initialization be problematic without volatile?

Object construction involves multiple conceptual steps. Without appropriate ordering and publication semantics, another thread could observe the reference without the required guarantees about the object's initialization.

---

## SDE2

### Q8. Explain DCL using happens-before.

The initialization thread performs object initialization and then performs a volatile write to the singleton reference. A subsequent volatile read by another thread establishes the required happens-before relationship, allowing the consuming thread to safely observe the initialized state.

### Q9. Why can't we remove the second check?

Because multiple threads may pass the first check before any thread initializes the object.

### Q10. Why doesn't synchronized alone solve DCL?

Because the first read occurs outside the synchronized block. That unsynchronized read requires appropriate visibility semantics, which are provided by the volatile reference.

### Q11. What happens after initialization?

The first check observes a non-null volatile reference, so the thread returns without acquiring the lock.

---

## SDE3

### Q12. Explain the relationship between DCL and instruction reordering.

Object creation involves multiple conceptual operations. Without appropriate memory-ordering semantics, publication of the reference could be observed in an order that does not provide the required initialization guarantees. `volatile` prevents such invalid publication behavior under the JMM.

### Q13. Is DCL lock-free?

No.

The initialization path uses a lock.

The common post-initialization path avoids lock acquisition.

### Q14. Is the read outside the lock safe?

Yes, when the shared reference is correctly declared `volatile`.

### Q15. Would DCL make a mutable singleton thread-safe?

No.

DCL protects singleton initialization and publication. The singleton's mutable operations still require their own concurrency controls.

### Q16. When would you choose Holder over DCL?

If simple lazy initialization is sufficient, the Holder idiom is often preferable because it relies on class initialization and avoids explicit locking and volatile state.

---

# 44. DCL Comparison Cheat Sheet

| Approach                 |        Lazy | Thread-Safe Initialization | Lock on Every Access | Complexity |
| ------------------------ | ----------: | -------------------------: | -------------------: | ---------: |
| Unsynchronized singleton |         Yes |                         No |                   No |        Low |
| Synchronized method      |         Yes |                        Yes |                  Yes |        Low |
| DCL + volatile           |         Yes |                        Yes |        No after init |     Medium |
| Holder idiom             |         Yes |                        Yes |                   No |        Low |
| Enum singleton           | JVM-managed |                        Yes |     No explicit lock |   Very Low |
| Eager static field       |          No |                        Yes |                   No |   Very Low |

---

# 45. Recommended Singleton Choice

A useful decision tree:

```text
Need singleton?
     │
     ↓
Can eager initialization work?
     │
   Yes
     ↓
static final instance
```

If lazy initialization is required:

```text
Need lazy initialization
        │
        ↓
Can Holder idiom work?
        │
      Yes
        ↓
Use Holder idiom
```

If there is a specific reason to use DCL:

```text
DCL required
    ↓
volatile reference
    +
synchronized initialization
    +
two checks
```

For special singleton semantics:

```text
enum singleton
```

may be appropriate.

---

# 46. Real-World Example

Suppose a backend service lazily creates an expensive client:

```java
public final class PaymentClientProvider {

    private static volatile PaymentClient client;

    private PaymentClientProvider() {
    }

    public static PaymentClient getClient() {

        if (client == null) {

            synchronized (PaymentClientProvider.class) {

                if (client == null) {
                    client = createClient();
                }
            }
        }

        return client;
    }

    private static PaymentClient createClient() {
        return new PaymentClient(
                "https://payments.example.com"
        );
    }
}
```

The design provides:

```text
Lazy initialization
       +
Single initialization
       +
Safe publication
       +
Fast access after initialization
```

However, the `PaymentClient` itself must still be thread-safe if multiple requests share it.

---

# 47. DCL Review Checklist

When reviewing a DCL implementation, verify:

```text
□ Is the shared reference volatile?

□ Is the first null check outside the lock?

□ Is the second null check inside the lock?

□ Is initialization performed only inside the lock?

□ Is the same lock used consistently?

□ Does the constructor avoid publishing this?

□ Is the initialized object safely published?

□ Is the object immutable or otherwise thread-safe?

□ Is lazy initialization actually required?

□ Could Holder idiom be simpler?

□ Could static initialization be simpler?

□ Has performance been measured before choosing DCL?
```

---

# 48. Final Mental Model

The entire pattern can be remembered as:

```text
                First Check
                    │
          ┌─────────┴─────────┐
          ↓                   ↓
       non-null              null
          │                   │
          ↓                   ↓
       Return             Acquire Lock
                              │
                              ↓
                         Second Check
                              │
                    ┌─────────┴─────────┐
                    ↓                   ↓
                 non-null              null
                    │                   │
                    ↓                   ↓
                 Return            Initialize
                                        │
                                        ↓
                                  volatile publish
                                        │
                                        ↓
                                  Release Lock
                                        │
                                        ↓
                                     Return
```

The essential formula is:

```text
DCL
=
First Check
+
Lock
+
Second Check
+
volatile
+
Safe Publication
```

And the most important rule is:

> **Never use Double-Checked Locking in modern Java without understanding why the shared reference must be `volatile`.**

Finally, remember the engineering principle:

```text
Simplest Correct Solution
        >
Clever Concurrency Optimization
```

If static initialization, the Holder idiom, or another simpler design solves the problem, prefer it over DCL unless there is a concrete reason to choose DCL.

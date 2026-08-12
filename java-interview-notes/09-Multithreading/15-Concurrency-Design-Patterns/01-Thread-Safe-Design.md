# Thread-Safe Design

> Thread-safe design is the practice of designing code so that it behaves correctly when accessed concurrently by multiple threads, without producing data corruption, race conditions, inconsistent state, or unexpected behavior.

---

## 1. What Is Thread Safety?

A component is **thread-safe** when multiple threads can use it concurrently without violating its correctness guarantees.

For example:

```java
public class Counter {

    private int count;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}
```

This class is **not thread-safe**.

Multiple threads executing:

```java
counter.increment();
```

can cause lost updates.

A thread-safe version could be:

```java
public class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

Now access to the shared state is synchronized.

---

# 2. Why Thread Safety Is Needed

Threads can execute concurrently and may access the same mutable state.

Consider:

```java
class Account {

    private int balance;

    public void withdraw(int amount) {
        if (balance >= amount) {
            balance -= amount;
        }
    }
}
```

Two threads can execute:

```text
Thread A                    Thread B

check balance               check balance
       ↓                          ↓
balance >= amount           balance >= amount
       ↓                          ↓
withdraw                    withdraw
```

Both threads may observe the same old balance.

This can result in an invalid final state.

---

# 3. Shared Mutable State

The biggest source of concurrency bugs is:

```text
Multiple Threads
      ↓
Shared State
      ↓
Mutable Data
      ↓
Concurrent Modification
      ↓
Race Condition
```

Example:

```java
class UserSession {

    private String username;

    public void setUsername(String username) {
        this.username = username;
    }
}
```

If multiple threads access and modify the same `UserSession`, synchronization or another concurrency strategy may be required.

### Important rule

> Shared mutable state should be treated as dangerous until its concurrent access strategy is explicitly defined.

---

# 4. Main Properties of Thread Safety

Thread safety is closely related to:

```text
Atomicity
Visibility
Ordering
Consistency
```

## 4.1 Atomicity

An operation is atomic when it appears to happen as one indivisible operation.

This:

```java
count++;
```

is not atomic.

Conceptually:

```text
read count
    ↓
increment
    ↓
write count
```

Another thread can interfere between these operations.

---

## 4.2 Visibility

A write performed by one thread must eventually become visible to another thread.

Example:

```java
class Worker {

    private boolean running = true;

    public void stop() {
        running = false;
    }

    public void execute() {
        while (running) {
            // work
        }
    }
}
```

Without an appropriate visibility guarantee, the worker thread may not observe the updated value.

Using:

```java
private volatile boolean running = true;
```

provides the required visibility semantics for this simple flag.

---

## 4.3 Ordering

The JVM, compiler, and CPU may reorder operations as long as single-threaded semantics are preserved.

Concurrency introduces additional requirements around ordering.

The Java Memory Model provides rules such as:

```text
Happens-Before
```

to establish ordering and visibility guarantees between threads.

---

# 5. Thread-Safety Strategies

There are several major approaches to designing thread-safe code.

```text
Thread-Safe Design
       │
       ├── Immutability
       ├── Thread Confinement
       ├── Synchronization
       ├── Explicit Locks
       ├── Atomic Operations
       ├── Concurrent Collections
       ├── Message Passing
       └── Stateless Design
```

---

# 6. Strategy 1 — Immutability

The safest shared object is often an object that cannot change.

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

After construction:

```text
User
 ├── name → cannot change
 └── age  → cannot change
```

Multiple threads can safely read the object without synchronization.

### Benefits

* No race conditions on object state
* Easy reasoning
* Easy sharing
* Reduced synchronization
* Easier testing

### Important

`final` fields alone do not automatically make every object immutable.

For example:

```java
private final List<String> users;
```

The reference cannot change, but the list itself may still be mutable.

---

# 7. Strategy 2 — Thread Confinement

Keep mutable state accessible to only one thread.

```text
Thread A
   │
   └── Mutable State A

Thread B
   │
   └── Mutable State B
```

Since no state is shared, synchronization may not be necessary.

Examples include:

* Local variables
* Stack-local state
* ThreadLocal
* Thread-confined objects

Example:

```java
public void process() {

    int total = 0;

    total++;
}
```

`total` is local to the executing thread.

---

# 8. Strategy 3 — Synchronization

Use synchronization when multiple threads must access shared mutable state.

```java
public synchronized void increment() {
    count++;
}
```

or:

```java
public void increment() {
    synchronized (this) {
        count++;
    }
}
```

Synchronization provides important guarantees around:

```text
Mutual Exclusion
+
Visibility
+
Ordering
```

---

# 9. Strategy 4 — Explicit Locks

Instead of `synchronized`, Java provides explicit locking APIs.

Example:

```java
private final Lock lock = new ReentrantLock();

public void increment() {
    lock.lock();

    try {
        count++;
    } finally {
        lock.unlock();
    }
}
```

Advantages can include:

* `tryLock()`
* Interruptible lock acquisition
* Fairness configuration
* Multiple conditions
* More flexible lock management

But explicit locks also introduce more responsibility.

Forgetting:

```java
unlock();
```

can cause serious problems.

Therefore:

```java
try {
    // critical section
} finally {
    lock.unlock();
}
```

is essential.

---

# 10. Strategy 5 — Atomic Variables

For simple shared state, atomic classes can avoid traditional locking.

Example:

```java
private final AtomicInteger counter = new AtomicInteger();

public void increment() {
    counter.incrementAndGet();
}
```

Common classes:

```text
AtomicInteger
AtomicLong
AtomicBoolean
AtomicReference
AtomicIntegerArray
AtomicLongArray
```

These commonly rely on atomic CPU operations such as:

```text
CAS
Compare-And-Swap
```

---

# 11. Strategy 6 — Concurrent Collections

Do not manually synchronize ordinary collections when Java already provides suitable concurrent alternatives.

Instead of:

```java
Map<String, Integer> map =
        Collections.synchronizedMap(new HashMap<>());
```

you may use:

```java
ConcurrentHashMap<String, Integer> map =
        new ConcurrentHashMap<>();
```

Common concurrent collections:

```text
ConcurrentHashMap
CopyOnWriteArrayList
ConcurrentLinkedQueue
BlockingQueue
ArrayBlockingQueue
LinkedBlockingQueue
PriorityBlockingQueue
SynchronousQueue
```

The correct collection depends on the workload and concurrency requirements.

---

# 12. Strategy 7 — Stateless Design

Stateless components are naturally easier to make thread-safe.

Example:

```java
public class PriceCalculator {

    public int calculate(int price, int discount) {
        return price - discount;
    }
}
```

The method does not depend on shared mutable instance state.

Multiple threads can safely execute:

```java
calculator.calculate(...);
```

without coordination.

This is one reason stateless service designs are common in backend systems.

---

# 13. Strategy 8 — Message Passing

Instead of allowing many threads to directly modify shared state, communicate through messages or queues.

```text
Producer
   │
   ↓
Queue
   │
   ↓
Consumer
   │
   ↓
State Owner
```

Example:

```java
BlockingQueue<Task> queue =
        new LinkedBlockingQueue<>();
```

Producer:

```java
queue.put(task);
```

Consumer:

```java
Task task = queue.take();
```

This can reduce direct shared-state access.

---

# 14. Critical Section

A **critical section** is a portion of code that accesses shared state and must be protected against unsafe concurrent execution.

Example:

```java
synchronized (lock) {
    balance -= amount;
}
```

The critical section should generally be:

> **As small as reasonably possible.**

Bad:

```java
synchronized (lock) {

    queryDatabase();

    callExternalService();

    performExpensiveCalculation();

    updateBalance();
}
```

This keeps the lock for too long.

Better:

```java
Data data = queryDatabase();

Result result = calculate(data);

synchronized (lock) {
    updateBalance(result);
}
```

However, shrinking a critical section must not compromise correctness.

---

# 15. Lock Granularity

Lock granularity determines how much state a lock protects.

### Coarse-Grained Lock

```java
synchronized (this) {
    updateA();
    updateB();
    updateC();
}
```

Advantages:

* Simple
* Easier to reason about

Disadvantages:

* More contention
* Less parallelism

### Fine-Grained Locking

```text
Lock A → Resource A
Lock B → Resource B
Lock C → Resource C
```

Advantages:

* Greater concurrency
* Lower contention in some workloads

Disadvantages:

* More complexity
* Increased deadlock risk
* More difficult reasoning

---

# 16. Thread Safety vs Atomicity

These concepts are related but not identical.

An individual operation can be atomic while a larger operation is not thread-safe.

Example:

```java
AtomicInteger counter;
```

Each:

```java
counter.incrementAndGet();
```

is atomic.

But:

```java
if (counter.get() < 10) {
    counter.incrementAndGet();
}
```

is not necessarily atomic as a whole.

Another thread can modify the counter between:

```text
get()
 ↓
condition check
 ↓
increment
```

### Key lesson

> Thread safety applies to the correctness of the overall operation, not merely to individual atomic instructions.

---

# 17. Check-Then-Act Race Condition

A common thread-safety bug is:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Even with a concurrent map, this sequence may be unsafe because another thread can execute between the two operations.

Prefer an atomic compound operation:

```java
map.putIfAbsent(key, value);
```

or:

```java
map.computeIfAbsent(key, k -> createValue(k));
```

This is a very important production and interview concept.

---

# 18. Read-Modify-Write Race

Example:

```java
count = count + 1;
```

Conceptually:

```text
Thread A                  Thread B

read count = 10           read count = 10
add 1                     add 1
write 11                  write 11
```

Expected:

```text
12
```

Actual:

```text
11
```

This is a classic **lost update**.

Solutions include:

```java
synchronized
```

or:

```java
AtomicInteger
```

or an appropriate concurrent data structure/design.

---

# 19. Safe Publication

An object can be correctly designed internally but still be incorrectly shared between threads.

Safe publication means making an object's state visible correctly to another thread.

Common mechanisms include:

```text
volatile
synchronized
Locks
final fields
Concurrent collections
Static initialization
Thread start/join happens-before relationships
```

Example:

```java
private volatile Config config;
```

The exact publication strategy depends on the object and lifecycle.

---

# 20. Thread Safety and Object Construction

A common mistake is publishing:

```java
this
```

from a constructor before construction is complete.

Avoid:

```java
public class Worker {

    public Worker() {
        registry.register(this);
    }
}
```

The object may become visible to another thread before its construction has fully completed.

General rule:

> Do not let `this` escape during construction.

---

# 21. Thread-Safe Singleton

A classic example is double-checked locking.

```java
public class Singleton {

    private static volatile Singleton instance;

    private Singleton() {
    }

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
}
```

The `volatile` is important because object construction and publication involve multiple memory operations.

However, in modern Java, simpler approaches are often preferable.

For example:

```java
public enum Singleton {
    INSTANCE
}
```

---

# 22. Thread-Safe Does Not Mean Lock-Free

These concepts should not be confused.

```text
Thread-Safe
    ≠
Lock-Free
```

A class can be thread-safe using:

```java
synchronized
```

while still using locks.

Lock-free algorithms typically rely on:

```text
CAS
Atomic Operations
Non-blocking Algorithms
```

---

# 23. Thread Safety Does Not Mean High Performance

A solution can be completely thread-safe but perform poorly.

Example:

```java
public synchronized void process() {
    // expensive operation
}
```

If hundreds of threads contend for the same lock:

```text
100 threads
     ↓
   1 lock
     ↓
  1 executes
     ↓
99 waiting
```

The code may be correct but have poor throughput.

Therefore, concurrency design must consider:

```text
Correctness
+
Contention
+
Throughput
+
Latency
+
Scalability
```

---

# 24. Common Thread-Safety Mistakes

## Mistake 1 — Assuming `++` Is Atomic

```java
count++;
```

It is not atomic for a normal `int`.

---

## Mistake 2 — Using `volatile` for Compound Operations

This:

```java
volatile int count;
```

does not make:

```java
count++;
```

atomic.

---

## Mistake 3 — Synchronizing Different Locks

Incorrect:

```java
synchronized (lockA) {
    // thread A
}

synchronized (lockB) {
    // thread B
}
```

If both threads access the same state, they are not mutually excluding each other.

---

## Mistake 4 — Holding Locks During I/O

Avoid:

```java
synchronized (lock) {
    callExternalService();
}
```

External I/O can take an unpredictable amount of time.

---

## Mistake 5 — Locking on Publicly Accessible Objects

Avoid:

```java
synchronized (somePublicObject) {
}
```

External code could acquire the same lock.

Prefer:

```java
private final Object lock = new Object();
```

---

## Mistake 6 — Forgetting to Unlock

Bad:

```java
lock.lock();

doWork();

lock.unlock();
```

If `doWork()` throws an exception, the lock may never be released.

Correct:

```java
lock.lock();

try {
    doWork();
} finally {
    lock.unlock();
}
```

---

## Mistake 7 — Assuming Concurrent Collection Makes Everything Atomic

This:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

is still a compound operation.

Use appropriate atomic collection APIs.

---

# 25. Thread-Safety Design Checklist

When designing a class, ask:

```text
1. Is any state shared between threads?

2. Is the shared state mutable?

3. Which threads can access it?

4. Which operations modify it?

5. Are those operations atomic?

6. Is visibility guaranteed?

7. Is ordering guaranteed?

8. What establishes happens-before?

9. Can two threads execute the operation simultaneously?

10. What happens if they do?

11. Do I need synchronization?

12. Would immutability eliminate the problem?

13. Would thread confinement eliminate the problem?

14. Would an atomic variable be sufficient?

15. Would a concurrent collection be better?

16. Is lock contention acceptable?

17. Could this create deadlock?

18. Could a thread block indefinitely?

19. Is a lock held during I/O?

20. Can the design scale with increasing threads?
```

---

# 26. Decision Guide

A useful mental model:

```text
Do I have shared mutable state?
            │
           NO
            │
            ↓
       No synchronization
        usually required


           YES
            │
            ↓
Can I make it immutable?
            │
       ┌────┴────┐
      YES       NO
       │         │
       ↓         ↓
   Immutable   Continue
                 │
                 ↓
Can I confine it to one thread?
                 │
            ┌────┴────┐
           YES       NO
            │         │
            ↓         ↓
       Thread-local  Continue
                       │
                       ↓
Is the operation simple and atomic?
                       │
                  ┌────┴────┐
                 YES       NO
                  │         │
                  ↓         ↓
              Atomic*    Synchronization/
                         Lock/Concurrent DS
```

`*` Only when the atomic primitive provides the required semantics for the complete operation.

---

# 27. Thread-Safe Design Principles

### Principle 1

> Prefer immutability over synchronization.

### Principle 2

> Minimize shared mutable state.

### Principle 3

> Prefer thread confinement when practical.

### Principle 4

> Keep critical sections small.

### Principle 5

> Do not hold locks during slow external operations unless absolutely necessary.

### Principle 6

> Prefer higher-level concurrency abstractions over manually managing threads.

### Principle 7

> Use concurrent collections instead of manually synchronizing ordinary collections when appropriate.

### Principle 8

> Understand the difference between atomicity, visibility, and ordering.

### Principle 9

> Make compound operations atomic when correctness depends on the entire sequence.

### Principle 10

> Optimize for correctness first, then measure and optimize contention.

---

# 28. Example — Unsafe Design

```java
public class Inventory {

    private int stock;

    public void purchase() {
        if (stock > 0) {
            stock--;
        }
    }

    public int getStock() {
        return stock;
    }
}
```

Potential problem:

```text
Thread A                  Thread B

stock > 0                 stock > 0
     ↓                         ↓
stock--                   stock--
```

Two purchases may succeed when only one item was available.

---

# 29. Example — Thread-Safe Design

```java
public class Inventory {

    private int stock;

    public synchronized boolean purchase() {

        if (stock <= 0) {
            return false;
        }

        stock--;

        return true;
    }

    public synchronized int getStock() {
        return stock;
    }
}
```

Now the check and update occur within the same critical section.

The important part is not merely:

```java
synchronized
```

but that the **check + modification constitute one protected operation**.

---

# 30. Production-Level Thinking

When designing a thread-safe backend component, don't stop at:

> "I'll add `synchronized`."

Instead ask:

```text
What state is shared?
        ↓
How frequently is it accessed?
        ↓
Read-heavy or write-heavy?
        ↓
How long is the critical section?
        ↓
How many concurrent threads?
        ↓
How much contention?
        ↓
Can state be partitioned?
        ↓
Can state be immutable?
        ↓
Can operations be atomic?
        ↓
Can I use ConcurrentHashMap / BlockingQueue?
        ↓
Do I need locking at all?
```

For example, instead of one global lock:

```text
                    Global Lock
                        │
             ┌──────────┼──────────┐
             ↓          ↓          ↓
           SKU-A      SKU-B      SKU-C
```

you might partition state:

```text
SKU-A → Lock-A
SKU-B → Lock-B
SKU-C → Lock-C
```

This can increase concurrency, but introduces additional complexity and must be justified by the workload.

---

# 31. Interview Perspective

### Basic

**Q: What is thread safety?**

A thread-safe component behaves correctly when accessed concurrently by multiple threads.

---

### Intermediate

**Q: Is `volatile` enough to make a class thread-safe?**

No.

`volatile` primarily provides visibility and ordering guarantees. It does not make arbitrary compound operations atomic.

---

### Advanced

**Q: Is `AtomicInteger` always better than `synchronized`?**

No.

The correct choice depends on the operation and workload.

`AtomicInteger` is useful for certain independent atomic state transitions, while locking may be simpler or necessary when multiple variables must change consistently as one transaction.

---

### SDE2

**Q: How would you design a thread-safe cache?**

Consider:

```text
ConcurrentHashMap
+
TTL handling
+
Eviction
+
Atomicity of get/update
+
Concurrent refresh
+
Lock granularity
+
Memory visibility
+
Contention
+
Expiration race conditions
```

---

### SDE3

**Q: How would you reduce contention in a highly concurrent component?**

Possible approaches:

```text
Reduce shared state
        ↓
Immutability
        ↓
Thread confinement
        ↓
Partition/shard state
        ↓
Fine-grained synchronization
        ↓
Lock-free/atomic operations
        ↓
Reduce critical-section duration
        ↓
Avoid blocking I/O under locks
        ↓
Measure contention and throughput
```

The correct answer depends on workload characteristics.

---

# 32. Key Mental Model

The most important mental model to retain:

```text
                  THREAD SAFETY
                       │
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
    Atomicity      Visibility      Ordering
        │              │              │
        └──────────────┼──────────────┘
                       ↓
               Correctness
                       │
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
   Immutability   Synchronization   Atomics
        │              │              │
        └──────────────┼──────────────┘
                       ↓
               Concurrent Design
                       │
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
   Performance     Scalability     Reliability
```

---

# 33. Key Takeaways

* Thread safety is about **correct behavior under concurrent access**.
* Shared mutable state is the primary source of concurrency bugs.
* Thread safety involves **atomicity, visibility, and ordering**.
* `volatile` provides visibility/ordering guarantees but does not make compound operations atomic.
* `synchronized` provides mutual exclusion and memory-visibility guarantees.
* Atomic classes are useful for specific lock-free state transitions.
* Concurrent collections provide specialized concurrency semantics.
* Immutability is one of the safest concurrency strategies.
* Thread confinement can eliminate synchronization requirements.
* Compound operations must be considered as a whole.
* Thread-safe does not mean lock-free.
* Thread-safe does not automatically mean scalable.
* Reducing contention is an important part of production concurrency design.
* Always design for **correctness first**, then measure performance.

---

## Related Topics

This topic should connect to:

```text
02-Concurrency-Fundamentals/
├── 02-Shared-State-and-Mutable-State.md
├── 03-Thread-Safety.md
├── 04-Race-Conditions-and-Critical-Sections.md
└── 05-Atomicity-Visibility-and-Ordering.md

03-Synchronization-and-Locks/
├── 01-synchronized-and-Monitors.md
└── 03-ReentrantLock.md

04-Atomic-and-Lock-Free-Concurrency/
├── 01-volatile.md
├── 02-Atomic-Variables.md
└── 03-CAS-and-Lock-Free-Programming.md

11-Java-Memory-Model/
├── 02-Happens-Before.md
├── 03-Memory-Visibility-and-Reordering.md
└── 05-Safe-Publication.md

12-Concurrency-Problems/
└── 01-Deadlock.md

16-Concurrency-Performance/
├── 02-Contention-and-Throughput.md
└── 03-Lock-Contention.md
```

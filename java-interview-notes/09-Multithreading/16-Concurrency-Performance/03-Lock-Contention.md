# Lock Contention

## 1. Overview

**Lock contention** occurs when multiple threads attempt to acquire the same lock at the same time and one or more threads must wait because another thread currently owns the lock.

A lock provides mutual exclusion:

```text
Multiple Threads
       │
       ↓
   Shared Lock
       │
       ↓
One Thread → Critical Section
Other Threads → Waiting
```

Locks are essential for protecting shared mutable state, but excessive lock contention can significantly reduce concurrency and system performance.

The fundamental trade-off is:

```text
Correctness
    ↓
Synchronization
    ↓
Locking
    ↓
Contention
    ↓
Waiting
    ↓
Reduced Parallelism
```

Therefore:

> **The goal is not to eliminate every lock. The goal is to use synchronization where necessary while minimizing unnecessary contention.**

---

# 2. What Is a Lock?

A lock is a synchronization mechanism that controls access to a shared resource.

Example:

```java
private final Object lock = new Object();

public void increment() {
    synchronized (lock) {
        counter++;
    }
}
```

Conceptually:

```text
Thread A
   |
   | acquire lock
   ↓
+----------------+
| Critical       |
| Section        |
+----------------+
   |
   | release lock
   ↓
Thread B can acquire
```

Only one thread can own an exclusive lock at a time.

---

# 3. What Is Lock Contention?

Lock contention happens when multiple threads compete for the same lock.

Example:

```java
private final Object lock = new Object();

void update() {
    synchronized (lock) {
        performWork();
    }
}
```

If five threads call `update()` simultaneously:

```text
Thread 1 ──> LOCK ──> performWork() ──> unlock
Thread 2 ──────────────── WAIT
Thread 3 ──────────────── WAIT
Thread 4 ──────────────── WAIT
Thread 5 ──────────────── WAIT
```

Threads 2–5 cannot enter the critical section until the lock becomes available.

That waiting is lock contention.

---

# 4. Contention vs No Contention

### No meaningful contention

```text
Thread 1 ──> Lock A ──> Work ──> Unlock

Thread 2 ──> Lock A ──> Work ──> Unlock
```

If the lock is almost always available, synchronization overhead may be relatively small.

### High contention

```text
Thread 1 ──> Lock A ───────────────> Unlock

Thread 2 ─────── WAIT ─────────────> Lock A
Thread 3 ─────── WAIT ─────────────> Lock A
Thread 4 ─────── WAIT ─────────────> Lock A
Thread 5 ─────── WAIT ─────────────> Lock A
```

The lock becomes a bottleneck.

---

# 5. Why Lock Contention Happens

Common causes include:

* Too many threads accessing the same resource
* Large critical sections
* Frequently accessed shared state
* Coarse-grained locking
* Slow operations inside locks
* High request volume
* Poor lock partitioning
* Unnecessary synchronization
* Lock held across I/O
* Hot data structures
* Global/shared counters

Example:

```java
synchronized (lock) {
    databaseCall();
}
```

This is particularly dangerous because the lock remains held while waiting for the database.

---

# 6. Critical Section

The **critical section** is the part of the program that requires exclusive access to shared state.

Example:

```java
synchronized (lock) {
    counter++;
}
```

Here:

```text
counter++
```

is the critical operation.

The general goal is:

> **Keep critical sections as small as correctness allows.**

---

# 7. Large Critical Section

Consider:

```java
synchronized (lock) {
    readData();
    validateData();
    calculateResult();
    callExternalService();
    updateDatabase();
    updateCache();
}
```

Suppose this takes:

```text
500 ms
```

and 100 threads need the lock.

Most threads spend their time waiting.

```text
Thread 1 → 500ms work
Thread 2 → waiting
Thread 3 → waiting
...
Thread 100 → waiting
```

This effectively serializes the workload.

---

# 8. Reducing Critical-Section Size

Instead of:

```java
synchronized (lock) {
    Data data = readData();
    Result result = calculate(data);
    updateSharedState(result);
}
```

consider:

```java
Data data = readData();

Result result = calculate(data);

synchronized (lock) {
    updateSharedState(result);
}
```

Now only the shared-state update requires synchronization.

Conceptually:

```text
Before:

LOCK
 ├── read
 ├── calculate
 └── update
UNLOCK


After:

read
calculate

LOCK
 └── update
UNLOCK
```

This can substantially reduce contention.

However, this transformation is safe only if moving the operations outside the lock does not violate correctness.

---

# 9. Never Hold Locks During Slow I/O Without a Strong Reason

Avoid:

```java
synchronized (lock) {
    database.query();
}
```

or:

```java
synchronized (lock) {
    httpClient.call();
}
```

or:

```java
synchronized (lock) {
    file.write();
}
```

Why?

I/O latency is unpredictable.

A database request might take:

```text
5 ms
```

or:

```text
500 ms
```

or even:

```text
5 seconds
```

During that time:

```text
Other Threads
      ↓
Waiting for lock
```

This can cause severe contention and tail latency.

---

# 10. Coarse-Grained Locking

Coarse-grained locking uses one lock to protect a large amount of state.

Example:

```java
synchronized void updateAccount(Account account) {
    // many operations
}
```

Advantages:

* Simple
* Easy to understand
* Easier correctness reasoning
* Lower risk of deadlocks

Disadvantages:

* High contention
* Lower parallelism
* Poor scalability

---

# 11. Fine-Grained Locking

Fine-grained locking divides the protected state into multiple independent locks.

Example:

```text
Account A → Lock A
Account B → Lock B
Account C → Lock C
```

Then:

```text
Thread 1 → Account A → Lock A
Thread 2 → Account B → Lock B
Thread 3 → Account C → Lock C
```

These operations can proceed concurrently.

Advantages:

* Less contention
* More parallelism
* Better scalability

Disadvantages:

* More complexity
* More locks to manage
* Higher deadlock risk
* More difficult correctness reasoning

---

# 12. Example: Account Locking

### Coarse-grained

```java
synchronized void transfer(Account from, Account to, long amount) {
    debit(from, amount);
    credit(to, amount);
}
```

Every transfer uses the same lock.

```text
Transfer A → Global Lock
Transfer B → WAIT
Transfer C → WAIT
```

### Fine-grained

Each account has its own lock:

```java
class Account {
    private final Object lock = new Object();
}
```

Then:

```text
Transfer A → Account 1 + Account 2
Transfer B → Account 3 + Account 4
```

These transfers can proceed concurrently.

But transfers involving overlapping accounts need careful lock ordering.

---

# 13. Deadlock Risk with Fine-Grained Locks

Suppose:

```text
Thread 1:
Lock A
Lock B

Thread 2:
Lock B
Lock A
```

Execution:

```text
Thread 1 → Lock A
Thread 2 → Lock B

Thread 1 → waits for B
Thread 2 → waits for A
```

Result:

```text
Deadlock
```

Therefore:

> **Reducing contention through multiple locks can introduce deadlock risks.**

A common mitigation is consistent lock ordering:

```text
Always acquire:
Lock A → Lock B
```

never:

```text
Lock B → Lock A
```

---

# 14. Lock Striping

Lock striping is a technique where multiple locks protect different portions of a larger data structure.

Example:

```text
                Data Structure
                       |
       +---------------+---------------+
       ↓               ↓               ↓
    Stripe 1        Stripe 2        Stripe 3
       |               |               |
    Lock 1          Lock 2          Lock 3
```

A key can determine the stripe:

```java
int stripe = hash(key) % numberOfStripes;
```

Then:

```text
Key A → Stripe 1 → Lock 1
Key B → Stripe 2 → Lock 2
Key C → Stripe 3 → Lock 3
```

Different keys can often be processed concurrently.

---

# 15. Why Lock Striping Helps

Without striping:

```text
100 threads
     ↓
One lock
     ↓
Serialization
```

With striping:

```text
100 threads
     ↓
+----+----+----+----+
| L1 | L2 | L3 | L4 |
+----+----+----+----+
```

Some operations can proceed simultaneously.

This reduces contention while avoiding the complexity of having one lock per object.

---

# 16. Lock Contention in ConcurrentHashMap

A useful example is `ConcurrentHashMap`.

A naive map protected by one global lock would look like:

```text
Thread 1 ─┐
Thread 2 ─┤
Thread 3 ─┼──> One Global Lock → Map
Thread 4 ─┘
```

This severely limits concurrency.

`ConcurrentHashMap` uses more sophisticated techniques to allow substantially more concurrent access.

Modern implementations combine techniques such as:

* CAS
* Fine-grained synchronization
* Per-bin coordination
* Volatile access
* Tree bins under high bucket collision

The important principle is:

> **Partitioning synchronization allows independent operations to proceed concurrently.**

---

# 17. Read Contention

Read-heavy workloads have different characteristics.

Example:

```text
100 readers
1 writer
```

If all operations use an exclusive lock:

```text
Reader 1 ──┐
Reader 2 ──┤
Reader 3 ──┼──> Exclusive Lock
...        │
Writer ────┘
```

Readers unnecessarily block each other.

A read-write lock can allow concurrent readers:

```text
Reader 1 ──┐
Reader 2 ──┤
Reader 3 ──┼──> Read Lock
Reader 4 ──┘

Writer ─────────> Write Lock
```

However, the overhead and semantics of `ReadWriteLock` mean it should be used based on workload characteristics rather than simply because reads are common.

---

# 18. Write Contention

Write-heavy workloads can remain highly contended even with a read-write lock.

Example:

```text
90% writes
10% reads
```

The write lock is frequently acquired:

```text
Writer 1 → WRITE
Writer 2 → WAIT
Writer 3 → WAIT
Writer 4 → WAIT
```

A read-write lock may provide little benefit here.

Possible alternatives include:

* Partitioning
* Sharding
* Atomic operations
* Lock-free structures
* Batching
* Per-thread state
* `LongAdder` for suitable counters

---

# 19. Hot Locks

A **hot lock** is a lock that is accessed very frequently and becomes a major contention point.

Example:

```java
synchronized (globalLock) {
    globalCounter++;
}
```

If millions of operations per second update the same counter:

```text
Millions of Threads/Operations
          ↓
       globalLock
          ↓
       Bottleneck
```

This is a classic scalability problem.

---

# 20. Hot Data

A hot data item is a piece of shared state accessed disproportionately often.

Examples:

```text
Global counter
Popular cache entry
Shared configuration
Popular account
Global statistics
```

Even if the overall system is distributed, one hot key can create a local contention bottleneck.

---

# 21. Reduce Hot-Lock Contention with Partitioning

Instead of:

```text
globalCounter
```

use:

```text
counter[0]
counter[1]
counter[2]
...
counter[N]
```

Operations can be distributed across partitions.

Later:

```text
Total = counter[0] + counter[1] + ... + counter[N]
```

This is the basic idea behind many scalable counters.

---

# 22. `AtomicInteger` vs `LongAdder`

Consider:

```java
AtomicInteger counter = new AtomicInteger();

counter.incrementAndGet();
```

`AtomicInteger` provides atomic operations using CAS.

Under heavy contention, many threads may compete for the same memory location.

Conceptually:

```text
Thread 1 → CAS → success
Thread 2 → CAS → retry
Thread 3 → CAS → retry
Thread 4 → CAS → retry
```

`LongAdder` can distribute updates across multiple internal cells.

Conceptually:

```text
Thread 1 → Cell A
Thread 2 → Cell B
Thread 3 → Cell C
Thread 4 → Cell D
```

This can provide better throughput for highly contended counters.

But `LongAdder` is not a universal replacement for `AtomicLong`; exact semantics and use cases differ.

---

# 23. Lock-Free Does Not Mean Contention-Free

A common misconception is:

> "If I remove locks, contention disappears."

Not necessarily.

Consider CAS:

```text
while (!compareAndSet(oldValue, newValue)) {
    retry();
}
```

Under heavy contention:

```text
Thread 1 → CAS success
Thread 2 → CAS failure
Thread 3 → CAS failure
Thread 4 → CAS failure
```

Threads may repeatedly retry.

This causes:

* CPU consumption
* Cache-coherence traffic
* Retry overhead
* Memory contention

Therefore:

> **Lock-free algorithms eliminate certain forms of blocking, but they do not eliminate competition for shared state.**

---

# 24. Spin Waiting vs Blocking

A thread waiting for a lock can conceptually behave in two ways.

### Blocking

```text
Thread
  ↓
Cannot acquire lock
  ↓
Park / block
  ↓
Scheduler can run another thread
```

### Spinning

```text
Thread
  ↓
Cannot acquire lock
  ↓
Retry
  ↓
Retry
  ↓
Retry
```

Spinning consumes CPU but can be beneficial if the lock is expected to become available very quickly.

Blocking avoids wasting CPU but introduces scheduling and wake-up overhead.

The correct strategy depends on:

```text
Expected wait duration
CPU availability
Workload
Contention
Scheduling overhead
```

---

# 25. Lock Contention and Context Switching

High lock contention can cause threads to block and wake repeatedly.

Conceptually:

```text
Thread A owns lock
       ↓
Thread B blocks
       ↓
Thread A releases
       ↓
Thread B wakes
       ↓
Thread B acquires
```

If this happens frequently, scheduling overhead can become significant.

Therefore:

```text
Lock contention
      ↓
Thread waiting
      ↓
Scheduling activity
      ↓
Context switching
      ↓
Performance overhead
```

---

# 26. Lock Contention and CPU Utilization

High CPU utilization does not always mean useful work.

Example:

```text
CPU = 95%
```

could mean:

```text
Useful computation
```

or:

```text
CAS retries
Spin waiting
Context switching
Lock-related overhead
```

Therefore CPU utilization must be interpreted together with:

* Throughput
* Latency
* Lock metrics
* Context switches
* CPU profiling

---

# 27. Contention and Tail Latency

Lock contention often affects tail latency more severely than average latency.

Example:

```text
Without contention:

P50 = 10 ms
P95 = 20 ms
P99 = 30 ms
```

With a heavily contended lock:

```text
P50 = 12 ms
P95 = 100 ms
P99 = 700 ms
P99.9 = 2 sec
```

A small percentage of requests can become extremely slow.

This is especially important in distributed systems because downstream services can inherit this latency.

---

# 28. Lock Convoy

A **lock convoy** occurs when many threads line up waiting for the same lock.

Example:

```text
             ┌── Thread 1
             ├── Thread 2
             ├── Thread 3
             ├── Thread 4
             └── Thread 5
                    ↓
                 LOCK
                    ↓
                Resource
```

If the lock holder performs expensive work or gets descheduled, all waiting threads remain blocked.

This can create:

```text
Queue of threads
      ↓
Waiting
      ↓
Latency
      ↓
Throughput degradation
```

---

# 29. Nested Locks

Nested locks increase contention and deadlock risk.

Example:

```java
synchronized (lockA) {
    synchronized (lockB) {
        operation();
    }
}
```

If another thread acquires them in reverse order:

```java
synchronized (lockB) {
    synchronized (lockA) {
        operation();
    }
}
```

deadlock becomes possible.

Best practice:

> Define and consistently follow a global lock acquisition order.

---

# 30. Lock Scope

Lock scope determines how much code is protected.

Bad:

```java
synchronized (this) {
    // 200 lines
}
```

Better:

```java
prepareData();

synchronized (this) {
    updateSharedState();
}

sendResponse();
```

But don't blindly minimize lock scope.

The critical question is:

> Which operations actually need the protected state to remain consistent?

---

# 31. Avoid Unnecessary Locking

Consider:

```java
synchronized (lock) {
    int x = 10;
    int y = 20;

    int result = x + y;
}
```

There is no shared mutable state here.

The synchronization is unnecessary.

A good concurrency design identifies exactly what requires coordination.

---

# 32. Immutable Data Reduces Contention

Immutable objects do not require synchronization for ordinary read-only access.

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

Multiple threads can safely read the immutable object's state without coordinating modifications.

Therefore:

```text
Immutability
     ↓
Less shared mutable state
     ↓
Less synchronization
     ↓
Less contention
```

---

# 33. Thread-Local State

Another way to reduce contention is to maintain state independently for each thread.

Conceptually:

```text
Thread 1 → Local State
Thread 2 → Local State
Thread 3 → Local State
```

instead of:

```text
Thread 1 ─┐
Thread 2 ─┤
Thread 3 ─┼──> Shared State + Lock
Thread 4 ─┘
```

The local state can later be aggregated.

This pattern is useful for:

* Temporary buffers
* Per-request state
* Statistics
* Intermediate computation
* Certain caching scenarios

---

# 34. Batching

Instead of locking once per item:

```java
for (Item item : items) {
    synchronized (lock) {
        process(item);
    }
}
```

you may sometimes batch operations:

```java
synchronized (lock) {
    for (Item item : items) {
        process(item);
    }
}
```

This reduces lock acquisition frequency.

However, it increases lock hold time.

Therefore batching introduces a trade-off:

```text
More batching
    ↓
Fewer lock acquisitions
    ↓
But
    ↓
Longer lock hold time
```

The correct choice depends on workload characteristics.

---

# 35. Lock Contention in Production

A production service may look like:

```text
HTTP Requests
      ↓
Thread Pool
      ↓
Business Logic
      ↓
Shared Cache
      ↓
Database
```

Suppose many requests update the same cache structure:

```text
1000 requests/sec
       ↓
Shared Cache
       ↓
Global Lock
```

Symptoms may include:

```text
CPU unexpectedly low
Thread count high
P99 latency high
Many blocked threads
Throughput not increasing
```

This pattern often suggests synchronization contention.

---

# 36. How to Detect Lock Contention

Useful indicators include:

### Application metrics

```text
Thread count
Blocked threads
Waiting threads
Request latency
Throughput
Queue depth
```

### JVM diagnostics

```text
Thread dumps
Java Flight Recorder
JFR lock events
JVM monitoring
```

### Profilers

Useful profiling tools can help identify:

```text
Lock owners
Lock wait time
Hot methods
CPU consumption
Thread states
```

The exact diagnostic tool depends on the JVM version and production environment.

---

# 37. Thread States and Lock Contention

A thread waiting to enter a `synchronized` block may appear in:

```text
BLOCKED
```

Example:

```text
Thread-1:
RUNNABLE

Thread-2:
BLOCKED
```

This distinction matters.

### `BLOCKED`

Usually means:

> Waiting to acquire a monitor lock.

### `WAITING`

Usually means:

> Waiting indefinitely for another thread or condition.

Examples include:

```java
Object.wait();
Thread.join();
LockSupport.park();
```

Understanding thread states is important when diagnosing contention from thread dumps.

---

# 38. Measuring Lock Contention

Useful metrics include:

```text
Lock acquisition count
Lock wait time
Lock hold time
Blocked thread count
Lock owner
Contention rate
```

Conceptually:

```text
Contention Rate =
Contended Acquisitions
----------------------
Total Acquisitions
```

And:

```text
Average Wait Time =
Total Lock Wait Time
--------------------
Number of Contended Acquisitions
```

These metrics can help determine whether a lock is actually a performance problem.

---

# 39. A Practical Optimization Process

When you suspect lock contention:

### Step 1 — Confirm it

Use profiling or thread diagnostics.

Don't immediately rewrite synchronization.

### Step 2 — Identify the hot lock

Find:

```text
Which lock?
Which code?
Which threads?
How frequently?
How long held?
```

### Step 3 — Measure hold time

Determine how long the lock remains acquired.

### Step 4 — Reduce unnecessary work

Move independent work outside the lock.

### Step 5 — Reduce shared state

Ask whether the data actually needs to be shared.

### Step 6 — Partition the state

Consider:

```text
Sharding
Striping
Per-key locking
Thread-local state
```

### Step 7 — Re-evaluate the synchronization primitive

Potential options include:

```text
synchronized
ReentrantLock
ReadWriteLock
StampedLock
Atomic variables
Concurrent collections
LongAdder
```

### Step 8 — Benchmark again

Verify:

```text
Throughput ↑
Latency ↓
Contention ↓
CPU efficiency ↑
```

---

# 40. Example: Global Lock vs Per-Key Lock

### Global lock

```java
synchronized (lock) {
    inventory.put(productId, quantity);
}
```

All products share the same lock.

```text
Product A ─┐
Product B ─┤
Product C ─┼──> Global Lock
Product D ─┘
```

### Per-key locking

Conceptually:

```text
Product A → Lock A
Product B → Lock B
Product C → Lock C
Product D → Lock D
```

Now:

```text
Thread 1 → Product A
Thread 2 → Product B
```

can execute concurrently.

This is particularly useful when operations on different keys are independent.

But the implementation must carefully handle:

* Lock lifecycle
* Memory usage
* Lock ordering
* Cleanup
* Hot keys
* Fairness

---

# 41. Contention Hierarchy

Lock contention can be understood at multiple levels:

```text
Application
     ↓
Shared Object
     ↓
Shared Data Structure
     ↓
Lock
     ↓
CPU Core
     ↓
Cache Line
     ↓
Memory System
```

A performance issue at one level can manifest at another.

For example:

```text
Shared counter
     ↓
Atomic update
     ↓
CAS retries
     ↓
Cache-line bouncing
     ↓
CPU overhead
     ↓
Lower throughput
```

This is why advanced concurrency performance requires understanding both Java synchronization and hardware behavior.

---

# 42. Common Misconceptions

## Misconception 1

> "More locks always mean less contention."

Not necessarily.

More locks can reduce contention if state is properly partitioned, but excessive fine-grained locking can increase complexity and synchronization overhead.

---

## Misconception 2

> "A lock-free algorithm has no contention."

False.

CAS-based algorithms can experience significant contention.

---

## Misconception 3

> "Making a lock fair always improves performance."

Usually not.

Fairness can reduce starvation but may introduce additional scheduling overhead and reduce throughput.

---

## Misconception 4

> "Making the critical section smaller is always better."

Usually desirable, but correctness comes first.

Moving operations outside the lock may introduce races or inconsistent state.

---

## Misconception 5

> "CPU utilization is low, so there cannot be a performance problem."

False.

A service may have:

```text
CPU = 20%
P99 = 2 seconds
```

because threads are waiting on:

```text
Locks
Database
Network
Queues
```

---

# 43. Interview Questions

## Basic

### Q1. What is lock contention?

Lock contention occurs when multiple threads compete to acquire the same lock and some threads must wait.

### Q2. What causes lock contention?

Common causes:

* Many threads
* Frequently accessed shared state
* Long critical sections
* Coarse-grained locks
* Slow operations inside locks

### Q3. How does lock contention affect performance?

It increases waiting and reduces effective parallelism, which can increase latency and reduce throughput.

---

# 44. Intermediate Interview Questions

### Q4. How can you reduce lock contention?

Possible approaches:

```text
Reduce critical-section size
Reduce shared state
Use finer-grained locking
Partition/shard data
Use lock striping
Use immutable data
Use thread-local state
Use concurrent data structures
Use atomic operations when appropriate
```

### Q5. What is the difference between coarse-grained and fine-grained locking?

Coarse-grained locking protects a larger portion of state with fewer locks.

Fine-grained locking divides state across multiple locks to increase parallelism.

### Q6. What is lock striping?

Lock striping divides a data structure into multiple independently locked regions.

---

# 45. SDE2/SDE3 Interview Questions

### Q7. Your service has 100 threads but only one shared lock. Is it really processing 100 operations concurrently?

Not necessarily.

The critical section protected by the lock is effectively serialized.

The other threads may be waiting.

---

### Q8. How would you optimize a highly contended global counter?

Depending on requirements:

```text
AtomicLong
LongAdder
Partitioned counters
Thread-local counters
Periodic aggregation
```

The choice depends on whether exact immediate reads are required and on the contention level.

---

### Q9. Why might replacing `synchronized` with `ReentrantLock` not improve performance?

Because changing the API does not eliminate the underlying contention.

If 1,000 threads still compete for one lock:

```text
1,000 threads
      ↓
One lock
      ↓
Contention
```

remains.

The real solution may require:

```text
Partitioning
Smaller critical sections
Reduced shared state
Different data structures
```

---

### Q10. How would you diagnose lock contention in production?

A reasonable approach:

```text
1. Observe latency and throughput.
2. Inspect thread states.
3. Capture thread dumps.
4. Profile lock contention.
5. Identify hot locks.
6. Measure lock wait and hold times.
7. Identify the owning code.
8. Reduce unnecessary synchronization.
9. Benchmark the change.
10. Verify production behavior.
```

---

# 46. Quick Revision

```text
Lock Contention
       │
       ↓
Multiple Threads
       │
       ↓
Same Lock
       │
       ↓
Some Threads Wait
       │
       ↓
Parallelism ↓
       │
       ├── Latency ↑
       │
       ├── Throughput ↓
       │
       └── CPU/Scheduling Overhead ↑
```

### Main optimization techniques

```text
Reduce shared state
        ↓
Reduce lock frequency
        ↓
Reduce critical-section size
        ↓
Avoid I/O inside locks
        ↓
Partition data
        ↓
Use lock striping
        ↓
Use appropriate concurrent structures
        ↓
Use atomic/lock-free techniques where appropriate
        ↓
Measure and benchmark
```

---

# 47. Key Takeaways

1. **Lock contention occurs when multiple threads compete for the same lock.**

2. **Contention reduces effective parallelism.**

3. **Large critical sections increase lock hold time and contention.**

4. **Avoid slow I/O while holding locks whenever possible.**

5. **Coarse-grained locking is simpler but can limit scalability.**

6. **Fine-grained locking can improve scalability but increases complexity and deadlock risk.**

7. **Lock striping partitions synchronization to reduce contention.**

8. **Lock-free algorithms can still experience contention through CAS retries and cache-coherence traffic.**

9. **Immutable and thread-local state can eliminate entire classes of synchronization.**

10. **The best synchronization primitive cannot compensate for fundamentally excessive shared-state contention.**

11. **Always optimize based on measured contention rather than assumptions.**

12. **Correctness comes before performance optimization.**

The most important mental model is:

```text
             SHARED STATE
                  │
                  ↓
               LOCK
                  │
        ┌─────────┴─────────┐
        ↓                   ↓
   Lock Holder         Waiting Threads
        │                   │
        ↓                   ↓
 Critical Work          Waiting Time
        │                   │
        └─────────┬─────────┘
                  ↓
             CONTENTION
                  │
        ┌─────────┴─────────┐
        ↓                   ↓
    Latency ↑          Throughput ↓
                  │
                  ↓
             Scalability ↓
```

> **A lock is a correctness mechanism first and a performance mechanism only indirectly. When lock contention becomes the bottleneck, the most powerful optimization is often to reduce the amount of shared state that requires synchronization rather than simply replacing one lock API with another.**

---

## Related Notes

* `01-Concurrency-Performance-Basics.md`
* `02-Contention-and-Throughput.md`
* `04-Backpressure.md`
* `05-Concurrency-Performance-Tuning.md`
* `../03-Synchronization-and-Locks/01-synchronized-and-Monitors.md`
* `../03-Synchronization-and-Locks/03-ReentrantLock.md`
* `../04-Atomic-and-Lock-Free-Concurrency/02-Atomic-Variables.md`
* `../04-Atomic-and-Lock-Free-Concurrency/03-CAS-and-Lock-Free-Programming.md`
* `../13-JVM-OS-and-CPU-Internals/05-CPU-Caches-and-Cache-Coherence.md`
* `../13-JVM-OS-and-CPU-Internals/06-Cache-Lines-and-False-Sharing.md`

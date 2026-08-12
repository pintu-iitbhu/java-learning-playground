# Contention and Throughput

## 1. Overview

**Contention** occurs when multiple threads compete for the same limited resource.

**Throughput** is the amount of useful work a system completes within a given period.

In concurrent systems, contention is one of the most important factors that determines scalability.

A system may support thousands of concurrent threads but still have poor throughput if those threads spend most of their time waiting for the same resource.

The fundamental relationship is:

```text
More concurrency
       ↓
More competition for shared resources
       ↓
More contention
       ↓
More waiting
       ↓
Potentially lower throughput
```

Therefore:

> **Increasing concurrency improves throughput only while the additional parallelism produces more useful work than the overhead and contention it introduces.**

---

# 2. What Is Contention?

Contention happens when multiple execution units compete for something that cannot be simultaneously used by all of them.

Common contention points include:

* Locks
* CPU cores
* Database connections
* Network connections
* Queues
* Shared memory
* Cache lines
* Files
* External APIs
* Rate limits
* Thread pools

Example:

```text
Thread 1 ──┐
Thread 2 ──┤
Thread 3 ──┼──> Shared Lock ──> Critical Section
Thread 4 ──┤
Thread 5 ──┘
```

Only one thread may enter the critical section.

The other threads wait.

---

# 3. Types of Contention

Contention can occur at different levels.

```text
Application
    │
    ├── Lock contention
    ├── Thread contention
    ├── Queue contention
    ├── Connection-pool contention
    ├── Database contention
    ├── CPU contention
    ├── Memory contention
    └── Cache-line contention
```

Understanding the level at which contention occurs is essential for diagnosing performance problems.

---

# 4. Lock Contention

The most obvious form is lock contention.

Example:

```java
synchronized (lock) {
    updateSharedState();
}
```

Suppose five threads arrive simultaneously:

```text
Thread 1 ──> LOCK ──> execute
Thread 2 ────────────> WAIT
Thread 3 ────────────> WAIT
Thread 4 ────────────> WAIT
Thread 5 ────────────> WAIT
```

The threads are concurrent, but the protected operation is effectively serialized.

As contention increases:

```text
Waiting time ↑
CPU efficiency ↓
Throughput ↓
Latency ↑
```

---

# 5. Contention Does Not Mean the System Is Broken

Some contention is normal.

For example:

```text
10 threads
8 CPU cores
```

There will naturally be some competition for CPU time.

Likewise, a shared lock can be perfectly reasonable when:

* The critical section is small.
* The lock is rarely held.
* Correctness requires mutual exclusion.
* Contention is low.

The problem is **excessive or unnecessary contention**.

---

# 6. Throughput

Throughput measures how much useful work is completed per unit of time.

Examples:

```text
10,000 requests/second
50,000 messages/second
5,000 transactions/second
```

A useful abstraction is:

```text
Throughput = Completed Work / Time
```

For an API:

```text
Throughput = Successful Requests / Second
```

For Kafka consumers:

```text
Throughput = Messages Processed / Second
```

For a payment service:

```text
Throughput = Transactions Processed / Second
```

---

# 7. Concurrency and Throughput

Concurrency can increase throughput because multiple tasks can make progress simultaneously.

Sequential execution:

```text
Task A ─────>
Task B           ─────>
Task C                   ─────>
```

Concurrent execution:

```text
Task A ─────────>
Task B ─────────>
Task C ─────────>
```

If the tasks are independent and sufficient CPU/I/O resources exist, throughput can increase significantly.

However, this improvement eventually reaches a limit.

---

# 8. Throughput Scaling

Imagine an application with one worker:

```text
1 Worker → 100 requests/sec
```

Adding workers:

```text
2 Workers → 190 requests/sec
4 Workers → 350 requests/sec
8 Workers → 500 requests/sec
16 Workers → 520 requests/sec
32 Workers → 510 requests/sec
```

Notice the pattern:

```text
Workers ↑
    ↓
Throughput ↑
    ↓
Throughput growth slows
    ↓
Saturation
    ↓
Throughput may decline
```

This is typical of real concurrent systems.

---

# 9. The Scalability Curve

A simplified scalability curve looks like:

```text
Throughput
   ^
   |                         ______
   |                    ____/
   |               ____/
   |          ____/
   |      ___/
   |   __/
   |__/
   +------------------------------> Concurrency
```

Initially:

```text
Concurrency ↑
Throughput ↑
```

Eventually:

```text
Concurrency ↑
Throughput ≈ constant
```

And under excessive contention:

```text
Concurrency ↑
Throughput ↓
```

The point where additional concurrency stops producing meaningful throughput improvement is often called the **saturation point**.

---

# 10. Saturation

A resource is saturated when it is operating near its practical capacity.

Examples:

```text
CPU = 100%
Database connections = exhausted
Network bandwidth = maxed
Thread pool = fully occupied
Disk = saturated
```

Suppose:

```text
Database capacity = 1,000 queries/sec
Application sends = 2,000 queries/sec
```

The database becomes a bottleneck.

Adding more application threads won't solve the underlying problem.

It may actually increase:

```text
Queueing
Latency
Connection contention
Timeouts
```

---

# 11. Bottlenecks

A bottleneck is the component limiting overall system performance.

Example:

```text
API Server
    ↓
Thread Pool
    ↓
Database
    ↓
External Payment Service
```

Suppose:

```text
API Server       → 20,000 req/s
Thread Pool      → 15,000 req/s
Database         → 8,000 req/s
Payment Service  → 3,000 req/s
```

The practical throughput is constrained by the slowest relevant component:

```text
≈ 3,000 req/s
```

Adding more API threads cannot make the external service process more requests.

---

# 12. Little's Law and Contention

Little's Law:

```text
L = λ × W
```

Where:

```text
L = average number of items in the system
λ = arrival rate
W = average time in the system
```

Example:

```text
Arrival rate = 1,000 requests/sec
Average latency = 100 ms
```

Then:

```text
L = 1,000 × 0.1
  = 100 concurrent requests
```

Now suppose contention increases latency to 500 ms:

```text
L = 1,000 × 0.5
  = 500 concurrent requests
```

The arrival rate hasn't changed.

But five times as many requests are now in the system.

This can create a dangerous feedback loop:

```text
Contention
    ↓
Latency ↑
    ↓
Requests remain in system longer
    ↓
Concurrent requests ↑
    ↓
Resource pressure ↑
    ↓
Contention ↑
```

This is one reason overloaded systems can deteriorate rapidly.

---

# 13. Lock Contention and Throughput

Consider:

```java
synchronized void increment() {
    counter++;
}
```

If 100 threads repeatedly call `increment()`:

```text
Thread 1 ──┐
Thread 2 ──┤
Thread 3 ──┤
...        ├──> synchronized counter
Thread 100 ┘
```

Only one thread can execute the critical section at a time.

Therefore, increasing thread count does not provide 100x parallelism.

The operation remains largely serialized.

---

# 14. Amdahl's Law

Amdahl's Law explains this limitation mathematically.

If a fraction `S` of a workload must remain sequential:

```text
Speedup(N) =
1
-----------------
S + (1-S)/N
```

Suppose:

```text
S = 20%
```

Then even with infinitely many processors:

```text
Maximum speedup = 1 / 0.20
                = 5x
```

Therefore:

> **A serial bottleneck limits the scalability of the entire system.**

Lock contention can effectively increase the serial portion of a workload.

---

# 15. Contention Increases the Serial Portion

Consider:

```text
Without contention:

Task A ────────────────
Task B ────────────────
Task C ────────────────
Task D ────────────────
```

With a heavily contended lock:

```text
Task A ── LOCK ──>
Task B ───── WAIT ─────> LOCK
Task C ───────── WAIT ─────────> LOCK
Task D ───────────── WAIT ─────────────> LOCK
```

The effective parallelism decreases.

Conceptually:

```text
Parallel work
     ↓
Shared synchronization
     ↓
Serialization
     ↓
Lower scalability
```

---

# 16. Critical Section Size

Consider:

```java
synchronized (lock) {
    expensiveOperation();
}
```

If:

```text
expensiveOperation() = 500 ms
```

the lock may be held for a long time.

If 100 threads need the same lock:

```text
Thread 1 → 500ms
Thread 2 → wait
Thread 3 → wait
...
```

The lock becomes a severe bottleneck.

A better design is often:

```java
Data data = expensiveOperation();

synchronized (lock) {
    updateSharedState(data);
}
```

Now the lock protects only the shared state.

---

# 17. Lock Granularity

Two common strategies are:

### Coarse-grained locking

```text
One large lock
      ↓
Many operations serialized
```

### Fine-grained locking

```text
Lock A → Resource A
Lock B → Resource B
Lock C → Resource C
```

Fine-grained locking can increase throughput because independent operations can execute concurrently.

However, it introduces complexity.

Potential problems include:

* Deadlocks
* Lock ordering issues
* More synchronization operations
* Harder reasoning
* Higher maintenance cost

Therefore:

> Optimize lock granularity based on measured contention, not intuition alone.

---

# 18. Lock Striping

Lock striping divides one heavily contended lock into multiple locks.

Instead of:

```text
Everything
    ↓
One Lock
```

use:

```text
Resource A → Lock 1
Resource B → Lock 2
Resource C → Lock 3
Resource D → Lock 4
```

For example:

```text
Hash(key)
   ↓
Select lock
```

Different keys can then be processed concurrently.

This technique is useful for certain concurrent data structures and caches.

---

# 19. Read vs Write Contention

Not all shared access is the same.

Suppose:

```text
90% reads
10% writes
```

A single exclusive lock can unnecessarily serialize readers.

A read-write lock may allow:

```text
Reader 1 ──┐
Reader 2 ──┤
Reader 3 ──┼──> Read concurrently
Reader 4 ──┘

Writer ───────────────> Exclusive
```

But read-write locks have their own overhead and are not automatically faster.

They are useful only when the workload benefits from concurrent reads.

---

# 20. CPU Contention

Contention also occurs at the CPU level.

Suppose:

```text
8 CPU cores
```

and:

```text
100 CPU-bound threads
```

Only approximately eight threads can execute simultaneously at the hardware level.

The remaining runnable threads compete for CPU time.

This creates:

```text
Scheduling
Context switching
Cache disruption
```

Therefore, for CPU-bound work:

> Excessive thread counts can reduce throughput.

---

# 21. I/O Contention

I/O-bound systems have different bottlenecks.

Example:

```text
100 application threads
       ↓
Database Connection Pool
       ↓
20 connections
```

Only 20 operations can access the database concurrently.

The other threads wait.

```text
100 Threads
    ↓
20 DB Connections
    ↓
80 Threads Waiting
```

The database connection pool becomes the concurrency bottleneck.

Increasing application thread count may not help.

---

# 22. Connection Pool Contention

Typical architecture:

```text
Application Threads
        |
        v
+-------------------+
| Connection Pool   |
| 20 connections    |
+-------------------+
        |
        v
     Database
```

If 200 threads compete for 20 connections:

```text
20 → executing DB operations
180 → waiting
```

Increasing the pool to 200 may also be wrong because the database itself may only safely support a much smaller number of concurrent operations.

The correct limit must be determined from the entire system.

---

# 23. Queue Contention

Queues can also become bottlenecks.

Example:

```text
Producer 1 ─┐
Producer 2 ─┤
Producer 3 ─┼──> Shared Queue ──> Consumer
Producer 4 ─┘
```

If many producers compete for the same queue:

```text
Queue operations ↑
Contention ↑
Synchronization overhead ↑
```

Modern concurrent queues reduce this overhead using specialized algorithms, but they cannot eliminate the cost of a fundamentally overloaded consumer.

---

# 24. Cache-Line Contention

At the hardware level, threads can contend indirectly through CPU caches.

Suppose two independent counters share a cache line:

```text
Cache Line
+---------------------------+
| counterA | counterB | ... |
+---------------------------+
```

Thread 1 updates `counterA`.

Thread 2 updates `counterB`.

Even though the variables are logically independent, the CPU cache coherence mechanism may cause the cache line to bounce between cores.

This is **false sharing**.

The result can be:

```text
Cache coherence traffic ↑
Memory-system overhead ↑
Throughput ↓
```

See:

```text
../13-JVM-OS-and-CPU-Internals/06-Cache-Lines-and-False-Sharing.md
```

---

# 25. Contention and Tail Latency

Contention doesn't only affect average latency.

It can dramatically affect tail latency.

Example:

```text
No contention:

P50  = 10 ms
P95  = 20 ms
P99  = 30 ms
```

After contention:

```text
P50  = 15 ms
P95  = 100 ms
P99  = 500 ms
P99.9 = 2 sec
```

Averages may still appear reasonable while some requests experience severe delays.

This is why production systems should monitor:

```text
P50
P90
P95
P99
P99.9
```

rather than only average latency.

---

# 26. Contention Amplification

A small bottleneck can create a large system-wide impact.

Consider:

```text
10,000 requests/sec
       ↓
Application
       ↓
Shared lock
       ↓
Database
```

If the shared lock increases request latency:

```text
Latency ↑
   ↓
More requests remain active
   ↓
More concurrent threads
   ↓
More resource usage
   ↓
More contention
```

The original bottleneck can therefore amplify itself.

---

# 27. Throughput vs Concurrency

A useful mental model:

```text
Throughput
   ^
   |                  __________
   |              ___/
   |           __/
   |        __/
   |     __/
   |  __/
   |_/____________________________> Concurrency
             ^
             |
        Saturation Point
```

Before saturation:

```text
Concurrency ↑
Throughput ↑
```

Near saturation:

```text
Concurrency ↑
Throughput grows slowly
```

After saturation:

```text
Concurrency ↑
Throughput ≈ constant or ↓
Latency ↑
```

The optimal operating point is usually **before severe saturation**.

---

# 28. Throughput vs Latency Trade-off

Increasing concurrency can sometimes increase throughput while simultaneously increasing latency.

Example:

```text
Concurrency = 10
Throughput  = 1,000 req/s
Latency     = 10 ms
```

Increase concurrency:

```text
Concurrency = 50
Throughput  = 4,000 req/s
Latency     = 25 ms
```

Further increase:

```text
Concurrency = 200
Throughput  = 4,100 req/s
Latency     = 200 ms
```

The last increase provides almost no throughput benefit but dramatically increases latency.

Therefore:

> **Maximum throughput is not always the desired operating point.**

---

# 29. Throughput Collapse

Under severe overload, throughput can actually decline.

```text
Concurrency ↑
     ↓
Contention ↑
     ↓
Latency ↑
     ↓
Timeouts ↑
     ↓
Retries ↑
     ↓
More load
     ↓
More contention
```

This can produce a **retry storm** or cascading failure.

Example:

```text
Service A
   ↓
Service B
   ↓
Service C
```

If C becomes slow:

```text
A retries B
B retries C
C is overloaded
```

The additional retries can make the original problem much worse.

---

# 30. Contention Reduction Techniques

Common techniques include:

### 1. Reduce shared state

Prefer:

```text
Independent state
```

over:

```text
Shared mutable state
```

when practical.

### 2. Reduce critical-section size

Keep locks around only the state that requires protection.

### 3. Reduce lock frequency

Avoid locking unnecessarily.

### 4. Partition data

Use:

```text
Per-key
Per-shard
Per-partition
```

state.

### 5. Use lock-free structures where appropriate

Examples:

```text
AtomicInteger
ConcurrentLinkedQueue
ConcurrentHashMap
```

But only when their semantics and workload make sense.

### 6. Use batching

Process multiple items together when it improves efficiency.

### 7. Use bounded concurrency

Prevent overload.

### 8. Apply backpressure

Slow producers when consumers cannot keep up.

---

# 31. Partitioning

Partitioning is one of the most powerful ways to reduce contention.

Instead of:

```text
100 Threads
      ↓
One Shared Counter
```

use:

```text
Thread 1 ──> Counter 1
Thread 2 ──> Counter 2
Thread 3 ──> Counter 3
...
```

Then aggregate:

```text
Counter 1 ─┐
Counter 2 ─┤
Counter 3 ─┼──> Total
...
```

This approach reduces shared writes.

The same principle appears in:

* Databases
* Kafka partitions
* Sharded caches
* Distributed counters
* Actor systems

---

# 32. LongAdder as a Practical Example

`LongAdder` is designed for scenarios involving frequent updates under contention.

Instead of forcing every thread to update the same memory location:

```text
Many Threads
     ↓
Single Counter
     ↓
Contention
```

it can maintain multiple internal cells:

```text
Thread 1 → Cell A
Thread 2 → Cell B
Thread 3 → Cell C
Thread 4 → Cell D
```

The result is aggregated when needed.

Conceptually:

```text
             LongAdder
                 |
       +---------+---------+
       ↓         ↓         ↓
     Cell A    Cell B    Cell C
       ↑         ↑         ↑
    Threads   Threads   Threads
```

This can provide better throughput under high update contention than a single atomic counter.

---

# 33. Measuring Contention

Don't assume contention exists. Measure it.

Useful signals include:

```text
Lock wait time
Lock acquisition count
Blocked threads
Thread states
CPU utilization
Context-switch rate
Queue depth
Connection-pool wait time
Database wait events
Latency percentiles
```

For Java applications, useful tools include:

```text
JFR
jstack
jcmd
JConsole
VisualVM
async-profiler
```

The exact tool depends on the problem being investigated.

---

# 34. A Practical Diagnosis Example

Suppose:

```text
API latency:
P99 = 2 seconds

CPU:
30%

Thread count:
500

Database:
80% utilization

Thread pool:
500 workers
```

A naive solution might be:

```text
Increase thread pool → 1000
```

That may make the system worse.

Instead investigate:

```text
500 threads
    ↓
Database connection pool
    ↓
Only 50 connections
    ↓
450 threads waiting
```

The real bottleneck may be database concurrency.

---

# 35. Another Example: CPU-Bound Service

Suppose:

```text
CPU cores = 16
CPU utilization = 99%
Thread pool = 200
```

Increasing the pool to:

```text
500 threads
```

is unlikely to improve throughput.

The service is already CPU-saturated.

The better options may involve:

* Reducing CPU work
* Improving algorithms
* Better batching
* Increasing available CPU
* Parallelizing genuinely independent work
* Reducing unnecessary context switching

---

# 36. Another Example: I/O-Bound Service

Suppose:

```text
CPU = 20%
Threads = 50
Average DB wait = 200 ms
```

Increasing concurrency may improve throughput if:

* The database can handle additional load.
* Connection capacity exists.
* Memory is sufficient.
* The application can safely support more in-flight requests.

The key question is:

> **What resource is actually limiting throughput?**

---

# 37. General Rules

```text
Rule 1:
More concurrency does not guarantee more throughput.

Rule 2:
Contention increases waiting.

Rule 3:
Waiting increases latency.

Rule 4:
A bottleneck limits overall throughput.

Rule 5:
Amdahl's Law limits speedup when serial work exists.

Rule 6:
Excessive concurrency can cause throughput collapse.

Rule 7:
Bound concurrency based on system resources.

Rule 8:
Reduce shared mutable state.

Rule 9:
Keep critical sections small.

Rule 10:
Measure before optimizing.
```

---

# 38. Interview Questions

## Basic

### Q1. What is contention?

Contention occurs when multiple threads compete for a shared or limited resource.

### Q2. What is throughput?

Throughput is the amount of useful work completed per unit of time.

### Q3. Does increasing thread count always increase throughput?

No. After a saturation point, additional threads can increase contention and overhead while providing little or no throughput improvement.

---

## Intermediate

### Q4. Why does lock contention reduce performance?

Because threads waiting for a lock cannot make progress on the protected operation. High contention increases waiting and reduces effective parallelism.

### Q5. What is the difference between concurrency and parallelism?

Concurrency means multiple tasks can make progress during overlapping periods. Parallelism means multiple tasks actually execute simultaneously on different execution resources.

### Q6. Why can throughput remain constant while thread count increases?

The system may have reached a bottleneck such as:

* CPU
* Database
* Network
* Lock
* Connection pool
* External service

Additional threads cannot increase the capacity of the bottleneck.

---

## SDE2/SDE3

### Q7. How would you find the optimal thread count?

Analyze:

```text
CPU vs I/O workload
CPU cores
Task execution time
Blocking time
Resource capacity
Queue depth
Latency requirements
Downstream limits
Contention
Throughput
```

Then benchmark and profile under realistic workloads.

There is no universal formula that works for every application.

### Q8. Why can throughput decrease when concurrency increases?

Possible causes include:

```text
Lock contention
CPU saturation
Context switching
Cache contention
Memory pressure
Queue contention
Database saturation
Connection-pool exhaustion
GC pressure
Retry storms
```

### Q9. How would you reduce contention in a highly concurrent system?

Potential strategies:

```text
Reduce shared state
Reduce critical-section size
Partition/shard state
Use finer-grained synchronization
Batch operations
Use lock-free structures where appropriate
Use thread-local state
Bound concurrency
Apply backpressure
```

Always verify the improvement through measurement.

---

# 39. Key Takeaways

```text
Contention
    ↓
Competition for shared resources

Throughput
    ↓
Useful work completed per unit time

Saturation
    ↓
Resource reaches practical capacity

Bottleneck
    ↓
Component limiting overall performance

High contention
    ↓
Waiting ↑
Latency ↑
Effective parallelism ↓
Throughput growth ↓
```

The most important mental model is:

```text
              CONCURRENCY
                   │
                   ↓
          ┌─────────────────┐
          │ Shared Resources│
          └────────┬────────┘
                   ↓
              CONTENTION
                   │
          ┌────────┴────────┐
          ↓                 ↓
       Waiting          Serialization
          │                 │
          └────────┬────────┘
                   ↓
                LATENCY
                   │
                   ↓
              THROUGHPUT
                   │
                   ↓
               SATURATION
                   │
                   ↓
          Additional concurrency
          may hurt performance
```

> **The goal of concurrency is not to maximize the number of threads. The goal is to maximize useful parallel work while keeping contention, coordination, and resource utilization within sustainable limits.**

---

## Related Notes

* `01-Concurrency-Performance-Basics.md`
* `03-Lock-Contention.md`
* `04-Backpressure.md`
* `05-Concurrency-Performance-Tuning.md`
* `../13-JVM-OS-and-CPU-Internals/04-Context-Switching.md`
* `../13-JVM-OS-and-CPU-Internals/05-CPU-Caches-and-Cache-Coherence.md`
* `../13-JVM-OS-and-CPU-Internals/06-Cache-Lines-and-False-Sharing.md`

# Concurrency Performance Basics

## 1. Overview

Concurrency improves the ability of a system to handle multiple tasks at the same time, but **concurrency does not automatically mean better performance**.

Poorly designed concurrent code can be slower than sequential code because of:

* Thread creation overhead
* Context switching
* Lock contention
* Synchronization overhead
* CPU cache effects
* Memory contention
* Excessive coordination
* Thread-pool saturation
* Queueing and backpressure
* Increased garbage-collection pressure

The goal of concurrency performance optimization is therefore not:

> "Use more threads."

The real goal is:

> **Maximize useful work while minimizing coordination, waiting, contention, and resource overhead.**

---

# 2. Concurrency vs Performance

Concurrency allows multiple tasks to make progress.

Performance describes how efficiently the system completes those tasks.

Consider:

```text
Sequential:

Task A ──────────────>
Task B                ──────────────>
Task C                              ──────────────>

Concurrent:

Task A ──────────────>
Task B ──────────────>
Task C ──────────────>
```

Concurrency can improve throughput when tasks can execute independently.

However, if all tasks compete for the same resource:

```text
Thread 1 ──┐
Thread 2 ──┤
Thread 3 ──┼──> Shared Lock ──> Database
Thread 4 ──┤
Thread 5 ──┘
```

adding more threads may actually make performance worse.

---

# 3. The Main Performance Metrics

Concurrency performance should be evaluated using measurable metrics.

## 3.1 Latency

Latency is the time required to complete one operation.

```text
Request
   |
   v
Start
   |
   |------ 120 ms ------|
                         |
                       End
```

Example:

```text
API latency = 120 ms
```

Common latency metrics:

* Average latency
* Median latency
* P90
* P95
* P99
* P99.9

Percentiles are usually more useful than averages for production systems.

For example:

```text
P50 = 50 ms
P95 = 100 ms
P99 = 250 ms
P99.9 = 900 ms
```

The average might look healthy while a significant tail of requests is extremely slow.

---

# 4. Throughput

Throughput measures how much work a system completes per unit of time.

Examples:

```text
Requests/second
Transactions/second
Messages/second
Tasks/second
```

Example:

```text
10,000 requests / second
```

is the system's throughput under the measured conditions.

Concurrency is often introduced to increase throughput.

---

# 5. CPU Utilization

CPU utilization indicates how much CPU capacity is being used.

Example:

```text
CPU utilization = 80%
```

High CPU utilization does not necessarily mean the system is performing well.

For example:

```text
100% CPU
+
heavy context switching
+
lock contention
=
possibly poor performance
```

CPU utilization must therefore be analyzed together with:

* Throughput
* Latency
* Context switches
* CPU time
* Lock contention
* I/O wait

---

# 6. CPU-Bound vs I/O-Bound Work

One of the most important concepts in concurrency performance is identifying whether work is CPU-bound or I/O-bound.

## 6.1 CPU-Bound Tasks

A CPU-bound task spends most of its time executing instructions on the CPU.

Examples:

* Compression
* Encryption
* Image processing
* Complex calculations
* Large-scale sorting
* Mathematical computation

Example:

```java
for (long i = 0; i < 1_000_000_000L; i++) {
    result += i;
}
```

Adding unlimited threads does not improve this workload.

If the machine has:

```text
8 CPU cores
```

running hundreds of CPU-heavy threads generally creates unnecessary scheduling overhead.

---

# 7. I/O-Bound Tasks

I/O-bound tasks spend significant time waiting for external resources.

Examples:

* Database queries
* HTTP calls
* File operations
* Network communication
* Message queues

Conceptually:

```text
Thread
  |
  |-- CPU work
  |
  |-- waiting for database
  |
  |-- CPU work
  |
  |-- waiting for network
  |
  |-- CPU work
```

While one task waits for I/O, another task can use the available execution capacity.

This is where concurrency can provide substantial benefits.

---

# 8. CPU-Bound vs I/O-Bound

| Characteristic   | CPU-Bound               | I/O-Bound                                  |
| ---------------- | ----------------------- | ------------------------------------------ |
| Main bottleneck  | CPU                     | External resource                          |
| Typical wait     | Low                     | High                                       |
| More threads     | Limited benefit         | Often beneficial                           |
| Main concern     | CPU saturation          | Blocking/waiting                           |
| Examples         | Encryption, compression | DB, HTTP, files                            |
| Typical strategy | Limited worker count    | More concurrency / async / virtual threads |

The classification is not absolute.

A real application can contain both:

```text
Request
   |
   +--> CPU processing
   |
   +--> Database
   |
   +--> HTTP service
   |
   +--> CPU processing
```

---

# 9. Amdahl's Law

Amdahl's Law explains why parallelism has limits.

Suppose:

```text
90% of a workload can be parallelized
10% must remain sequential
```

Even with infinitely many processors:

```text
Maximum speedup = 1 / 0.10
                = 10x
```

The sequential portion becomes the limiting factor.

General formula:

```text
Speedup(N) =
    1
    -------------------------
    S + (1 - S) / N
```

Where:

```text
S = sequential fraction
N = number of parallel workers
```

Example:

```text
S = 0.10
N = 4
```

```text
Speedup =
1 / (0.10 + 0.90 / 4)

= 1 / 0.325

≈ 3.08x
```

So adding four workers does not produce a 4x speedup.

---

# 10. Concurrency Overhead

Concurrency introduces overhead.

Important sources include:

```text
Thread creation
       ↓
Scheduling
       ↓
Context switching
       ↓
Synchronization
       ↓
Lock contention
       ↓
Cache invalidation
       ↓
Memory traffic
```

If the actual task is extremely small, the concurrency overhead may be larger than the useful work.

Example:

```java
executor.submit(() -> counter++);
```

Creating and scheduling a task may cost more than simply performing the operation directly.

Therefore:

> Parallelize sufficiently large units of work.

---

# 11. Context Switching

A CPU can execute only a limited number of threads simultaneously.

When the OS switches from one thread to another, it performs a context switch.

Conceptually:

```text
Thread A executing
       |
       v
Save A's execution state
       |
       v
Load B's execution state
       |
       v
Thread B executing
```

Context switching has overhead.

Too many runnable threads can therefore produce:

```text
More threads
     ↓
More scheduling
     ↓
More context switches
     ↓
Less useful CPU work
     ↓
Lower performance
```

This is one reason why:

```text
more threads != more performance
```

---

# 12. Thread Creation Cost

Traditional platform threads are relatively expensive resources.

Creating many threads can consume:

* Memory
* Stack space
* OS resources
* Scheduler capacity

Bad pattern:

```java
while (true) {
    new Thread(task).start();
}
```

This can lead to:

* Excessive thread count
* Memory exhaustion
* Scheduling overhead
* Poor latency
* System instability

Prefer managed execution mechanisms such as:

```java
ExecutorService
```

or, where appropriate in modern Java:

```java
Virtual Threads
```

---

# 13. Thread Pools and Performance

Thread pools reuse worker threads.

Instead of:

```text
Task 1 → create thread → execute → destroy
Task 2 → create thread → execute → destroy
Task 3 → create thread → execute → destroy
```

a pool uses:

```text
             ┌── Worker 1
Tasks ───────┼── Worker 2
             ├── Worker 3
             └── Worker 4
```

Benefits:

* Avoid repeated thread creation
* Control concurrency
* Bound resource consumption
* Queue tasks
* Apply rejection policies

But a thread pool can also become a bottleneck if incorrectly configured.

---

# 14. Thread Pool Saturation

Suppose:

```text
Pool size = 10
```

and:

```text
1000 tasks
```

arrive simultaneously.

The system may look like:

```text
1000 Tasks
    |
    v
+----------------+
| Task Queue     |
+----------------+
    |
    v
10 Worker Threads
```

If tasks arrive faster than workers can complete them:

```text
Queue size ↑
Latency ↑
Memory usage ↑
```

Eventually the queue may become full.

This is called **thread-pool saturation**.

---

# 15. Concurrency and Queueing

A thread pool typically behaves like:

```text
Producer
   |
   v
Task Queue
   |
   v
Worker Threads
   |
   v
Resource
```

If:

```text
Arrival rate > Processing rate
```

the queue grows.

If this continues indefinitely:

```text
Queue
 ↓
Memory usage
 ↓
Latency
 ↓
Timeouts
 ↓
Failures
```

This is why concurrency design must consider **backpressure**.

---

# 16. Lock Contention

Suppose many threads need the same lock:

```java
synchronized (lock) {
    updateSharedState();
}
```

Execution becomes:

```text
Thread 1 ──> LOCK ──> work ──> unlock

Thread 2 ─────────────── waiting
Thread 3 ─────────────── waiting
Thread 4 ─────────────── waiting
```

The lock serializes access.

Therefore:

```text
More threads
     ↓
More competition
     ↓
More waiting
     ↓
Potentially lower throughput
```

This is **lock contention**.

---

# 17. Reduce Critical Sections

Bad:

```java
synchronized (lock) {
    readFromDatabase();
    performComplexCalculation();
    updateCache();
    writeToFile();
}
```

The lock is held during expensive operations.

Better:

```java
Data data = readFromDatabase();

Result result = calculate(data);

synchronized (lock) {
    updateSharedState(result);
}
```

The critical section is smaller.

General principle:

> **Hold locks for the minimum amount of time necessary.**

However, don't sacrifice correctness merely to reduce lock duration.

---

# 18. Contention vs Parallelism

Consider:

```text
8 Threads
     |
     v
Shared Lock
     |
     v
Single Resource
```

Although eight threads exist, the protected section may execute essentially serially.

Compare with:

```text
8 Threads
     |
     +--> Resource A
     +--> Resource B
     +--> Resource C
     +--> Resource D
```

Independent work provides more opportunity for parallelism.

Therefore:

> **The amount of concurrency in the code is not the same as the amount of parallel work actually occurring.**

---

# 19. Synchronization Granularity

Synchronization can be:

### Coarse-grained

```java
synchronized void process() {
    operationA();
    operationB();
    operationC();
}
```

Advantages:

* Simple
* Easier to reason about
* Lower risk of synchronization bugs

Disadvantages:

* More contention
* Less parallelism

### Fine-grained

```java
operationA();

synchronized (lockA) {
    operationB();
}

synchronized (lockB) {
    operationC();
}
```

Advantages:

* More concurrency
* Less contention

Disadvantages:

* More complexity
* Higher deadlock risk
* More difficult reasoning

The goal is not always "maximum fine-grained locking."

The goal is:

> **Use the simplest synchronization strategy that provides sufficient parallelism and correctness.**

---

# 20. Lock-Free Does Not Mean Free

Lock-free algorithms avoid traditional blocking locks, often using CAS.

Example:

```java
AtomicInteger counter = new AtomicInteger();

counter.incrementAndGet();
```

This can reduce blocking, but it still has costs:

* CAS retries
* CPU contention
* Cache-coherence traffic
* Memory ordering
* Increased CPU consumption

Under heavy contention:

```text
Thread 1 ── CAS success
Thread 2 ── CAS failure → retry
Thread 3 ── CAS failure → retry
Thread 4 ── CAS failure → retry
```

Therefore:

> Lock-free does not mean zero overhead.

---

# 21. False Sharing

Modern CPUs operate on cache lines rather than individual variables.

If unrelated variables occupy the same cache line:

```text
Cache Line
+-----------------------------+
| counterA | counterB | ...   |
+-----------------------------+
```

and different threads repeatedly update them:

```text
Thread 1 → counterA
Thread 2 → counterB
```

the cache line may repeatedly move between CPU caches.

This can severely affect performance.

This problem is called:

> **False sharing**

It is particularly relevant in high-performance concurrent systems.

See:

```text
../13-JVM-OS-and-CPU-Internals/06-Cache-Lines-and-False-Sharing.md
```

---

# 22. CPU Cache Effects

Modern systems have multiple levels of cache:

```text
CPU Core
   |
   +--> L1
   |
   +--> L2
   |
   +--> L3
   |
   +--> Main Memory
```

Concurrent modifications to shared data can cause cache-coherence traffic.

Therefore:

```text
Shared mutable state
        ↓
Cache invalidation
        ↓
Memory traffic
        ↓
Potential performance degradation
```

This is one reason minimizing unnecessary shared mutable state is beneficial.

---

# 23. Shared State vs Scalability

Consider:

```java
class Counter {
    private int value;

    synchronized void increment() {
        value++;
    }
}
```

Correctness is achieved.

But if thousands of threads constantly update the same counter:

```text
Thread 1 ─┐
Thread 2 ─┤
Thread 3 ─┤
Thread 4 ─┼──> Single Counter
Thread 5 ─┤
Thread 6 ─┘
```

the counter becomes a scalability bottleneck.

Possible alternatives depending on requirements include:

```text
AtomicInteger
LongAdder
Partitioned counters
Thread-local state
Aggregation
```

The correct choice depends on the workload and consistency requirements.

---

# 24. Thread-Local State

Instead of sharing mutable state:

```text
Many Threads
      |
      v
Shared Object
      |
      v
Synchronization
```

use independent state when possible:

```text
Thread 1 → Local State
Thread 2 → Local State
Thread 3 → Local State
Thread 4 → Local State
```

Then aggregate results later.

This can reduce:

* Lock contention
* Cache contention
* Synchronization
* Shared-state complexity

This is an important concurrency design principle:

> **Prefer isolation over synchronization when practical.**

---

# 25. Throughput vs Latency

Optimizing throughput does not always optimize latency.

Example:

```text
Large batches
    ↓
Higher throughput
    ↓
But tasks may wait longer
    ↓
Higher latency
```

Conversely:

```text
Small tasks
    ↓
Lower latency
    ↓
More scheduling overhead
    ↓
Potentially lower throughput
```

Production systems often need to balance:

```text
Latency
Throughput
CPU utilization
Memory usage
Cost
Fairness
```

---

# 26. Little's Law

A useful relationship in queueing systems is:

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
Arrival rate = 100 requests/sec
Average latency = 200 ms = 0.2 sec
```

Then:

```text
L = 100 × 0.2
  = 20
```

On average, approximately 20 requests are in the system.

This relationship is useful when reasoning about:

* Thread pools
* Request concurrency
* Queues
* Connection pools
* Message consumers

---

# 27. Concurrency Limits

Unlimited concurrency is dangerous.

Suppose an API server accepts unlimited concurrent requests.

Each request performs:

```text
Request
   ↓
Database connection
   ↓
External API
   ↓
CPU processing
```

If 100,000 requests arrive concurrently, downstream resources may become exhausted.

Typical limits include:

```text
Maximum worker threads
Maximum queue size
Maximum DB connections
Maximum HTTP connections
Maximum concurrent requests
Maximum in-flight messages
```

This is an important production principle:

> **Concurrency should be bounded according to available resources.**

---

# 28. Backpressure

Backpressure prevents producers from overwhelming consumers.

Without backpressure:

```text
Producer
   |
   | 100,000 tasks/sec
   v
Queue
   |
   | 1,000 tasks/sec
   v
Consumer
```

The queue continuously grows.

With backpressure:

```text
Producer
   |
   v
Bounded Queue
   |
   +--> Slow down producer
   |
   +--> Reject
   |
   +--> Drop
   |
   +--> Apply fallback
   v
Consumer
```

Common mechanisms:

* Bounded queues
* Rate limiting
* Semaphores
* Rejection policies
* Flow control
* Reactive streams

---

# 29. Performance Bottleneck Hierarchy

When diagnosing concurrency performance, think in terms of bottlenecks:

```text
Application
    |
    +--> CPU
    |
    +--> Memory
    |
    +--> Locks
    |
    +--> Threads
    |
    +--> Queues
    |
    +--> Database
    |
    +--> Network
    |
    +--> External Services
```

Adding threads only helps if the current bottleneck can benefit from additional concurrency.

Example:

```text
Database max connections = 20
```

Creating:

```text
200 application threads
```

does not magically create 200 database connections.

Instead, it may increase:

```text
Waiting
Queueing
Context switching
Memory consumption
Latency
```

---

# 30. A Practical Performance Analysis Workflow

When a concurrent application is slow:

## Step 1 — Measure

Don't optimize based on assumptions.

Measure:

```text
Latency
Throughput
CPU
Memory
Thread count
Queue depth
Lock contention
GC
I/O
```

## Step 2 — Identify the Bottleneck

Ask:

```text
CPU-bound?
I/O-bound?
Lock-bound?
Queue-bound?
Database-bound?
Network-bound?
Memory-bound?
```

## Step 3 — Determine Whether More Concurrency Helps

For example:

```text
CPU already at 100%
```

Adding more CPU-heavy threads is unlikely to help.

But:

```text
CPU = 20%
Threads waiting on I/O
```

additional concurrency may improve throughput.

## Step 4 — Reduce Coordination

Look for:

```text
Unnecessary locks
Large critical sections
Shared mutable state
Excessive synchronization
Excessive task creation
```

## Step 5 — Re-measure

Optimization without measurement is speculation.

---

# 31. Common Performance Mistakes

## Mistake 1 — "More threads means more performance"

False.

```text
Threads ↑
→ Context switching ↑
→ Contention ↑
→ Overhead ↑
```

Performance may decrease.

---

## Mistake 2 — Using one huge synchronized block

```java
synchronized (lock) {
    doEverything();
}
```

This can unnecessarily serialize work.

---

## Mistake 3 — Creating a thread per tiny task

```java
new Thread(() -> tinyOperation()).start();
```

The scheduling overhead may exceed the useful work.

---

## Mistake 4 — Unbounded queues

Unbounded queues can hide overload until:

```text
Queue ↑
Memory ↑
Latency ↑
Timeouts ↑
Failures ↑
```

---

## Mistake 5 — Ignoring downstream limits

Increasing concurrency can overload:

```text
Database
Redis
Kafka
HTTP services
File system
Connection pools
```

---

## Mistake 6 — Optimizing without profiling

A developer may optimize locking while the real bottleneck is:

```text
Database latency
```

Always measure first.

---

# 32. Key Performance Principles

Remember these principles:

```text
1. More threads ≠ more performance.

2. Identify whether work is CPU-bound or I/O-bound.

3. Minimize shared mutable state.

4. Keep critical sections small.

5. Avoid unnecessary synchronization.

6. Avoid excessive thread creation.

7. Bound concurrency.

8. Use backpressure for overload protection.

9. Watch thread-pool saturation.

10. Consider downstream resource limits.

11. Measure latency and throughput separately.

12. Optimize based on profiling, not assumptions.

13. Understand CPU cache and contention effects for
   high-performance workloads.

14. Always preserve correctness before optimizing.

15. Re-measure after every significant optimization.
```

---

# 33. Interview Perspective

### Basic

**Q: Does multithreading always improve performance?**

No. Multithreading can improve throughput and resource utilization when work can execute concurrently, but synchronization, context switching, contention, and scheduling introduce overhead.

---

### Intermediate

**Q: How do you decide thread-pool size?**

Consider:

* CPU count
* CPU-bound vs I/O-bound workload
* Task execution time
* Blocking behavior
* Downstream resource capacity
* Desired latency
* Queue size
* Throughput requirements

There is no universally correct thread-pool size.

---

### Advanced

**Q: Why can increasing the number of threads decrease performance?**

Because excessive concurrency can cause:

```text
Context switching
+
Lock contention
+
CPU cache contention
+
Memory pressure
+
Queueing
+
Scheduling overhead
```

which can reduce useful work.

---

### SDE2/SDE3

**Q: An API service has 32 CPU cores. Should you create a 32,000-thread pool because the service receives 32,000 concurrent requests?**

No.

Request concurrency and worker-thread count are different concepts.

The correct design depends on:

```text
CPU work
I/O wait
blocking behavior
database capacity
external service limits
latency requirements
backpressure
connection pools
```

Modern Java virtual threads may allow very high numbers of concurrent blocking tasks, but downstream resources and workload characteristics still need to be bounded.

---

# 34. Mental Model

The most useful mental model for concurrency performance is:

```text
                 CONCURRENT SYSTEM
                        │
        ┌───────────────┼────────────────┐
        ↓               ↓                ↓
       CPU             I/O          Shared State
        │               │                │
        ↓               ↓                ↓
  CPU Saturation   Waiting Time      Contention
        │               │                │
        └───────────────┼────────────────┘
                        ↓
                   Thread Pool
                        │
                        ↓
                     Queue
                        │
                        ↓
                  Backpressure
                        │
                        ↓
                 System Resources
                        │
                        ↓
                Latency / Throughput
```

The core principle is:

> **Concurrency is a resource-management problem, not simply a thread-count problem.**

---

# 35. Related Topics

Continue deeper into:

* `02-Contention-and-Throughput.md`
* `03-Lock-Contention.md`
* `04-Backpressure.md`
* `05-Concurrency-Performance-Tuning.md`

For hardware-level behavior, see:

* `../13-JVM-OS-and-CPU-Internals/04-Context-Switching.md`
* `../13-JVM-OS-and-CPU-Internals/05-CPU-Caches-and-Cache-Coherence.md`
* `../13-JVM-OS-and-CPU-Internals/06-Cache-Lines-and-False-Sharing.md`
* `../13-JVM-OS-and-CPU-Internals/07-Locks-and-CPU-Level-Behavior.md`

---

# Quick Revision

```text
Concurrency Performance
        │
        ├── Latency
        ├── Throughput
        ├── CPU Utilization
        ├── CPU-bound vs I/O-bound
        ├── Context Switching
        ├── Thread Creation
        ├── Thread Pools
        ├── Lock Contention
        ├── Synchronization Granularity
        ├── Cache Effects
        ├── False Sharing
        ├── Queueing
        ├── Backpressure
        ├── Bounded Concurrency
        ├── Amdahl's Law
        └── Little's Law
```

**Key takeaway:**

```text
Good concurrency
        =
Maximum useful parallel work
        -
Minimum coordination overhead
        -
Minimum contention
        -
Minimum unnecessary resource consumption
```

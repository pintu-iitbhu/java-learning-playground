# Concurrency vs Parallelism

## 1. Overview

**Concurrency** and **parallelism** are closely related concepts, but they describe different properties of a system.

A simple mental model is:

```text
Concurrency
    ↓
Multiple tasks can make progress during overlapping periods.

Parallelism
    ↓
Multiple tasks actually execute at the same time.
```

The distinction becomes important when reasoning about:

* Threads
* CPU cores
* Scheduling
* Thread pools
* Async programming
* CPU-bound workloads
* I/O-bound workloads
* Performance
* Scalability
* Java's Executor Framework
* Fork/Join
* Virtual threads

---

# 2. Concurrency

Concurrency is the ability of a system to **manage multiple tasks whose execution overlaps in time**.

The tasks do not necessarily execute simultaneously.

For example:

```text
Time →

Task A: ████       ████
Task B:      ████       ████
Task C:           ████
```

The tasks are all making progress during the same overall period.

That is concurrency.

---

# 3. Simple Concurrency Example

Suppose a program needs to perform:

```text
Task A → Read from database
Task B → Call external API
Task C → Process data
```

On a single CPU core, the system may execute them through scheduling:

```text
Time →

CPU
│
├── A ── A ──
│
├──── B ── B ──
│
├──────── C ── C
```

The CPU switches between tasks.

There is no requirement that A, B, and C execute at exactly the same instant.

The system is still concurrent.

---

# 4. Parallelism

Parallelism means that multiple tasks **actually execute simultaneously** using multiple execution resources.

For example:

```text
CPU Core 1 → Task A
CPU Core 2 → Task B
CPU Core 3 → Task C
CPU Core 4 → Task D
```

At the same instant:

```text
A + B + C + D
```

can execute.

This is parallelism.

---

# 5. Parallelism Requires Multiple Execution Resources

Suppose a machine has:

```text
1 CPU core
```

It cannot execute two independent CPU instructions simultaneously on that single core.

It can rapidly switch between tasks:

```text
A → B → A → C → B → A
```

This gives concurrency but not true CPU parallelism.

With:

```text
4 CPU cores
```

the system can execute multiple threads simultaneously:

```text
Core 1 → A
Core 2 → B
Core 3 → C
Core 4 → D
```

This provides parallel execution.

---

# 6. The Core Difference

A useful interview definition:

> **Concurrency is about dealing with multiple tasks at once; parallelism is about doing multiple tasks at the same time.**

Another useful way to remember it:

```text
Concurrency
= Structure / organization of multiple tasks

Parallelism
= Simultaneous execution of multiple tasks
```

---

# 7. Visual Comparison

## Concurrency Without Parallelism

One CPU core:

```text
Time →

CPU Core 1

A A A
      B B B
            C C
                 A A
```

Only one task executes at a given instant, but multiple tasks are making progress during the overall execution period.

```text
Concurrency = Yes
Parallelism = No
```

---

## Concurrency With Parallelism

Multiple CPU cores:

```text
Time →

Core 1   A A A A A
Core 2   B B B B B
Core 3   C C C C C
Core 4   D D D D D
```

Tasks execute simultaneously.

```text
Concurrency = Yes
Parallelism = Yes
```

---

# 8. Concurrency Does Not Require Parallelism

This is one of the most important points.

You can have:

```text
Concurrency
    +
Single CPU core
```

because the scheduler can interleave tasks.

Therefore:

```text
Concurrency
≠
Parallelism
```

But parallel execution of multiple tasks generally represents concurrent execution as well.

A useful conceptual relationship is:

```text
              Concurrency
             /            \
            /              \
     Interleaved         Parallel
      execution         execution
        only              also
```

---

# 9. Why Do We Need Concurrency?

Concurrency is useful even when parallelism is impossible.

Consider an application performing network I/O:

```text
Thread A
   ↓
Database request
   ↓
Waiting...
```

While A is waiting:

```text
Thread B
   ↓
Process another request
```

A single CPU can therefore keep making useful progress.

The goal is not necessarily:

```text
"Execute everything simultaneously."
```

The goal may instead be:

```text
"Don't waste available execution time while one task is waiting."
```

---

# 10. I/O-Bound Work

I/O-bound workloads spend significant time waiting for external resources.

Examples:

* Database calls
* HTTP requests
* Network communication
* Disk I/O
* Message queues
* External APIs

Example:

```text
Request A
   ↓
Database
   ↓
WAITING  ────────────────┐
                         │
Request B                │
   ↓                     │
CPU processing           │
   ↓                     │
Request C                │
   ↓                     │
External API             │
   ↓                     │
WAITING ─────────────────┘
```

Concurrency allows the application to make progress on other work while one operation is waiting.

---

# 11. CPU-Bound Work

CPU-bound workloads spend most of their time performing computation.

Examples:

* Image processing
* Compression
* Encryption
* Large mathematical calculations
* Sorting
* Data transformation
* Simulation

For CPU-bound work, parallelism can provide significant performance improvements.

Suppose:

```text
Task A = 1 second CPU work
Task B = 1 second CPU work
Task C = 1 second CPU work
Task D = 1 second CPU work
```

Sequential execution:

```text
A → B → C → D

≈ 4 seconds
```

With four suitable CPU execution resources:

```text
Core 1 → A
Core 2 → B
Core 3 → C
Core 4 → D

≈ 1 second
```

The actual speedup will usually be less than the ideal due to overhead and other limitations.

---

# 12. Amdahl's Law

Parallelism does not automatically provide unlimited speedup.

A fundamental concept is **Amdahl's Law**.

If a fraction `P` of a program can be parallelized and the remaining `1 - P` must remain sequential, the theoretical speedup with `N` processors is:

```text
Speedup = 1 / ((1 - P) + P/N)
```

For example, suppose:

```text
P = 0.90
N = 4
```

Then:

```text
Speedup = 1 / (0.10 + 0.90/4)

        = 1 / 0.325

        ≈ 3.08x
```

Even though four processors are available, the application cannot achieve a theoretical 4x speedup because 10% of the workload remains sequential.

---

# 13. Amdahl's Law Intuition

Consider:

```text
Application
│
├── 20% Sequential
└── 80% Parallelizable
```

Even with infinitely many processors:

```text
Parallel portion → approaches 0 execution time
Sequential portion → remains
```

Therefore maximum theoretical speedup is:

```text
1 / 0.20
= 5x
```

This demonstrates:

> The sequential portion of a workload limits the maximum benefit of parallelism.

---

# 14. Concurrency vs Parallelism in Java

Java supports both concurrency and parallelism.

Examples include:

```text
Thread
ExecutorService
ThreadPoolExecutor
CompletableFuture
ForkJoinPool
Parallel Streams
Virtual Threads
```

These mechanisms can be used in different ways depending on the workload.

---

# 15. Java Threads and Concurrency

Consider:

```java
Thread thread1 = new Thread(() -> taskA());
Thread thread2 = new Thread(() -> taskB());

thread1.start();
thread2.start();
```

The two tasks are concurrent.

Whether they execute in parallel depends on:

* Number of CPU cores
* Scheduler decisions
* JVM/runtime
* Current system load
* Task behavior

Therefore:

```text
Creating multiple threads
        ↓
Concurrency
```

does not automatically guarantee:

```text
Parallel execution
```

---

# 16. ExecutorService

An executor separates task submission from thread management.

Example:

```java
ExecutorService executor =
    Executors.newFixedThreadPool(4);

executor.submit(() -> taskA());
executor.submit(() -> taskB());
executor.submit(() -> taskC());
executor.submit(() -> taskD());

executor.shutdown();
```

The tasks are submitted concurrently.

If the executor has multiple worker threads and the tasks are runnable, they may execute in parallel.

Conceptually:

```text
Tasks
│
├── A
├── B
├── C
└── D
      ↓
Executor
      ↓
┌─────┼─────┬─────┐
↓     ↓     ↓     ↓
T1    T2    T3    T4
↓     ↓     ↓     ↓
C1    C2    C3    C4
```

---

# 17. Thread Pool Size and Parallelism

Suppose:

```text
CPU cores = 8
Thread pool = 2 threads
```

For CPU-bound work, at most two worker threads can actively execute tasks at a time through that pool.

If:

```text
CPU cores = 8
Thread pool = 8 threads
```

the pool can potentially utilize all eight cores for suitable CPU-bound work.

If:

```text
CPU cores = 8
Thread pool = 100 threads
```

that does not mean 100 CPU-bound tasks execute simultaneously.

At most the available CPU execution resources can execute simultaneously, while the rest may remain runnable or waiting.

---

# 18. More Threads Does Not Mean More Parallelism

Consider:

```text
CPU cores = 4

Threads = 100
```

You still have approximately four cores capable of simultaneously executing CPU instructions.

Conceptually:

```text
100 runnable threads
        ↓
Operating System Scheduler
        ↓
4 CPU cores
```

The remaining threads must wait for execution time.

Too many runnable threads can cause:

```text
Context switching
Cache disruption
Scheduling overhead
Contention
Lower throughput
```

---

# 19. Concurrency for I/O-Bound Work

Suppose each request performs:

```text
CPU work = 10 ms
I/O wait = 90 ms
```

A thread processing one request spends much of its lifetime waiting.

With one thread:

```text
CPU → I/O wait → CPU → I/O wait
```

With multiple concurrent tasks:

```text
Thread A → CPU → I/O wait ──────────────→ CPU
Thread B → CPU → I/O wait ───────→ CPU
Thread C → CPU → I/O wait ─────────→ CPU
```

The system can use the CPU for other work while some tasks wait.

This is why concurrency is often highly beneficial for I/O-bound services.

---

# 20. Parallelism for CPU-Bound Work

Suppose:

```text
Task A → CPU-intensive
Task B → CPU-intensive
Task C → CPU-intensive
Task D → CPU-intensive
```

On four cores:

```text
Core 1 → A
Core 2 → B
Core 3 → C
Core 4 → D
```

This provides true parallelism.

The potential benefit depends on:

* Amount of parallelizable work
* CPU availability
* Synchronization overhead
* Memory bandwidth
* Cache behavior
* Task granularity
* Sequential portions

---

# 21. Concurrency and Parallelism Can Exist Together

Modern backend systems frequently use both.

For example:

```text
Incoming Requests
        ↓
Concurrent Request Handling
        ↓
Request A ──┐
Request B ──┤
Request C ──┤
Request D ──┘
        ↓
Parallel CPU Processing
        ↓
Multiple CPU Cores
```

A service can therefore be:

```text
Concurrent at application level
+
Parallel at CPU execution level
```

---

# 22. Concurrency Is About Program Structure

Consider a web server.

It needs to manage:

```text
Request A
Request B
Request C
Request D
```

Even if there is only one CPU core, the program needs a model for managing these independent tasks.

That is a concurrency problem.

The question is:

> How should multiple tasks be represented, coordinated, paused, resumed, and completed?

---

# 23. Parallelism Is About Execution Resources

Parallelism asks a different question:

> Can multiple pieces of work execute simultaneously?

This depends on:

```text
CPU cores
Hardware threads
CPU architecture
Runtime
Operating system
Workload
```

Therefore:

```text
Concurrency
→ software/task organization

Parallelism
→ simultaneous execution
```

This is not an absolute separation, but it is an excellent mental model.

---

# 24. Hardware Threads

Modern CPUs may expose:

```text
Physical cores
+
Hardware threads
```

For example:

```text
4 physical cores
8 logical processors
```

through technologies such as simultaneous multithreading.

This can increase available hardware execution contexts, but it does not mean eight independent full CPU cores.

The actual performance depends on the workload and CPU architecture.

---

# 25. Logical Processors vs Physical Cores

Suppose a CPU reports:

```text
8 logical processors
```

That does not necessarily mean:

```text
8 physical CPU cores
```

It could be:

```text
4 physical cores
×
2 hardware threads/core
=
8 logical processors
```

For concurrency design, you should distinguish:

```text
Physical CPU resources
Hardware execution contexts
Software threads
```

---

# 26. Concurrency vs Parallelism vs Multithreading

These three concepts are often mixed together.

### Concurrency

Multiple tasks can make progress during overlapping periods.

### Multithreading

Using multiple threads within a process.

### Parallelism

Multiple tasks actually execute simultaneously.

Therefore:

```text
Multithreading
      ↓
Can provide concurrency
      ↓
May provide parallelism
```

But:

```text
Multithreading ≠ guaranteed parallelism
```

---

# 27. Concurrency vs Parallelism vs Asynchronous Programming

These concepts should also be separated.

### Concurrency

Multiple tasks are in progress.

### Parallelism

Multiple tasks execute simultaneously.

### Asynchronous Programming

An operation can be initiated without requiring the caller to synchronously wait for completion.

For example:

```text
Caller
  |
  ├── Start async operation
  |
  ├── Continue other work
  |
  └── Handle result later
```

Async programming can be implemented using:

```text
Threads
Thread pools
Event loops
CompletableFuture
Virtual threads
```

Therefore:

```text
Async
≠
Parallel
```

An asynchronous operation does not necessarily execute in parallel.

---

# 28. Example: Single-Threaded Event Loop

Consider an event loop:

```text
Event Loop
   |
   ├── Request A
   ├── Request B
   ├── Request C
   └── Request D
```

The event loop may run on one thread.

Yet it can manage many concurrent I/O operations.

Conceptually:

```text
Thread
│
├── Start A → waiting for I/O
├── Start B → waiting for I/O
├── Start C → process result
├── Start D → waiting for I/O
└── Process A result
```

This demonstrates:

```text
Concurrency without traditional multithreading
```

and:

```text
Concurrency without CPU parallelism
```

---

# 29. Blocking vs Non-Blocking Concurrency

Consider blocking I/O:

```text
Thread A
   ↓
Database call
   ↓
BLOCKED / WAITING
```

The thread remains associated with that operation.

With asynchronous/non-blocking approaches:

```text
Thread
   ↓
Start I/O
   ↓
Return to event loop
   ↓
Process other work
   ↓
Handle I/O completion later
```

This can improve resource utilization for workloads with large amounts of waiting.

---

# 30. Concurrency Does Not Always Improve Performance

Concurrency introduces overhead.

Potential costs include:

```text
Thread creation
Thread scheduling
Context switching
Synchronization
Lock contention
Atomic operations
Memory barriers
Cache invalidation
Coordination
Queue management
```

Therefore:

```text
More concurrency
≠
Always better performance
```

The correct concurrency level depends on the workload.

---

# 31. Parallelism Does Not Always Improve Performance

Even if a workload can be parallelized, overhead may dominate.

Suppose:

```text
Task = 1 microsecond
```

and creating/coordinating parallel tasks costs more than the work itself.

Then:

```text
Parallelization overhead
>
Useful computation
```

Performance may become worse.

This is why task granularity matters.

---

# 32. Task Granularity

Task granularity describes how much work each independent task performs.

### Fine-grained tasks

```text
Task A → tiny
Task B → tiny
Task C → tiny
Task D → tiny
```

Advantages:

* More scheduling flexibility

Disadvantages:

* Higher coordination overhead

### Coarse-grained tasks

```text
Task A → large
Task B → large
Task C → large
```

Advantages:

* Lower scheduling overhead

Disadvantages:

* Potentially less load balancing

The goal is to choose a useful balance.

---

# 33. Synchronization Limits Parallelism

Suppose four threads perform:

```text
90% parallel work
10% synchronized work
```

Conceptually:

```text
Thread 1 ── parallel ──┐
Thread 2 ── parallel ──┤
Thread 3 ── parallel ──┼── synchronized
Thread 4 ── parallel ──┘
```

The synchronized section can become a bottleneck.

If all threads must wait for one lock:

```text
Thread A ──┐
Thread B ──┤
Thread C ──┼──> Lock
Thread D ──┘
```

parallelism is reduced.

This leads to the concept of:

```text
Lock contention
```

which we will study later.

---

# 34. Contention

Contention occurs when multiple threads compete for a limited resource.

Examples:

```text
Lock
CPU
Database connection
Queue
Memory bandwidth
Cache line
File
Network resource
```

Example:

```text
Thread A ──┐
Thread B ──┤
Thread C ──┼──> Shared Lock
Thread D ──┘
```

Only one may enter a mutually exclusive critical section at a time.

Therefore:

```text
More threads
      ↓
More contention
      ↓
Potentially less performance
```

---

# 35. Little's Law and Concurrency

A useful relationship for understanding concurrent systems is **Little's Law**:

```text
L = λ × W
```

Where:

```text
L = average number of items in the system
λ = throughput
W = average time spent in the system
```

For example:

```text
Throughput = 100 requests/sec
Average latency = 200 ms = 0.2 sec
```

Then:

```text
L = 100 × 0.2
  = 20
```

Approximately 20 requests are concurrently in the system on average.

This is useful when reasoning about:

* Request concurrency
* Thread pools
* Connection pools
* Queues
* Backend capacity

---

# 36. Concurrency Level

A system's concurrency level can be thought of as the number of tasks that are simultaneously in progress.

For example:

```text
100 requests/sec
Average latency = 500 ms
```

Approximate concurrency:

```text
100 × 0.5
= 50
```

So approximately 50 requests are in progress on average.

This does not mean exactly 50 threads are required; asynchronous architectures and virtual threads can change the relationship between task concurrency and platform-thread count.

---

# 37. Thread Count vs Concurrency

This distinction is especially important in modern Java.

Traditional model:

```text
Request
   ↓
Platform Thread
```

This can make:

```text
Thread count ≈ concurrent blocking tasks
```

for some architectures.

With virtual threads:

```text
Request
   ↓
Virtual Thread
   ↓
Carrier Platform Thread
```

many concurrent tasks can be represented by virtual threads while using a much smaller number of carrier/platform threads.

Therefore:

```text
Task concurrency
≠
Platform thread count
```

This becomes important when studying virtual threads.

---

# 38. Example: Web Server

Suppose:

```text
10,000 concurrent requests
```

Traditional platform-thread-per-request architecture might face significant resource pressure if every request requires a dedicated platform thread.

Virtual threads can represent large numbers of concurrent blocking tasks more efficiently.

However, virtual threads do not magically create additional CPU capacity.

For CPU-bound work:

```text
10,000 virtual threads
```

still compete for the available CPU resources.

This illustrates:

```text
Concurrency capacity
≠
CPU parallelism capacity
```

---

# 39. Concurrency and Backpressure

Suppose incoming tasks arrive faster than the system can process them:

```text
Incoming
████████████████████████>

Processing
██████>
```

The queue grows:

```text
Tasks
 ↓
████████████████
 ↓
Worker Pool
```

Eventually the system may experience:

```text
Memory pressure
Latency growth
Queue growth
Timeouts
Task rejection
```

Concurrency must therefore be controlled.

Common mechanisms include:

```text
Bounded queues
Semaphores
Rate limiting
Connection pools
Thread pool limits
Backpressure
```

---

# 40. Concurrency and Scalability

A scalable system needs to balance:

```text
Request rate
Concurrency
CPU capacity
Memory
I/O capacity
Database capacity
External dependencies
```

Increasing concurrency can improve throughput until some resource becomes saturated.

Conceptually:

```text
Concurrency
    ↓
Throughput increases
    ↓
Resource saturation
    ↓
Contention increases
    ↓
Throughput plateaus
    ↓
Latency increases
```

Therefore:

> The optimal concurrency level is usually finite.

---

# 41. Queueing Mental Model

A common architecture is:

```text
Producers
   |
   v
┌──────────────┐
│ Task Queue   │
└──────┬───────┘
       |
       v
Worker Pool
├── W1
├── W2
├── W3
└── W4
```

Concurrency is controlled by:

```text
Number of workers
+
Queue capacity
```

Parallelism is limited by:

```text
Available CPU resources
```

for CPU-bound work.

This distinction is fundamental when designing thread pools.

---

# 42. Concurrency and CPU Utilization

For CPU-bound workloads:

```text
Too few workers
    ↓
CPU underutilized
```

Appropriate number:

```text
Workers ≈ available CPU execution capacity
```

Too many:

```text
Workers >> CPU capacity
    ↓
Context switching
Contention
Cache disruption
```

The exact optimal configuration depends on workload and runtime behavior.

---

# 43. Concurrency and I/O Utilization

For I/O-bound workloads:

```text
CPU
████░░░░░░░░░░
```

may be underutilized because tasks spend time waiting.

Increasing concurrency can allow other tasks to use the CPU:

```text
Task A → I/O wait
Task B → CPU
Task C → I/O wait
Task D → CPU
```

This can improve overall throughput.

However, unlimited concurrency can overload downstream systems such as:

```text
Database
External API
Network
Connection pool
```

---

# 44. Parallel Streams

Java parallel streams are an example of a high-level parallelism mechanism.

Example:

```java
List<Integer> numbers = List.of(
    1, 2, 3, 4, 5, 6
);

numbers
    .parallelStream()
    .map(this::process)
    .toList();
```

The stream framework can divide work and execute parts concurrently, typically using the common `ForkJoinPool`.

Parallel streams can be useful for suitable CPU-bound operations.

They are not automatically faster.

---

# 45. Fork/Join and Parallelism

The Fork/Join framework is designed for tasks that can be recursively divided.

Conceptually:

```text
Task
 |
 +── Task A
 |    ├── A1
 |    └── A2
 |
 +── Task B
      ├── B1
      └── B2
```

The subtasks can then execute in parallel.

This is a classic example of:

```text
Divide
  ↓
Parallel execution
  ↓
Combine
```

We will study Fork/Join in detail later.

---

# 46. Concurrency and Thread Safety

Concurrency introduces the possibility of multiple threads accessing shared state.

Example:

```text
Thread A ──┐
Thread B ──┼──> Shared Object
Thread C ──┘
```

If the object is mutable:

```text
Shared Mutable State
        ↓
Potential Race Condition
```

Therefore concurrency often requires:

```text
Synchronization
Atomic operations
Immutable state
Concurrent collections
Message passing
```

Concurrency and thread safety are related but not identical concepts.

---

# 47. Concurrency vs Thread Safety

### Concurrency

Concerned with multiple tasks executing or progressing concurrently.

### Thread Safety

Concerned with whether code behaves correctly when accessed by multiple threads concurrently.

A program can be concurrent but thread-unsafe:

```text
Multiple threads
      ↓
Shared counter
      ↓
Race condition
```

Therefore:

```text
Concurrency
    ≠
Thread safety
```

Thread safety is one of the core topics in the next files.

---

# 48. Concurrency vs Parallelism Interview Model

When an interviewer asks:

> What is the difference between concurrency and parallelism?

A strong answer is:

> Concurrency means multiple tasks can make progress during overlapping periods, while parallelism means multiple tasks are actually executing simultaneously on multiple execution resources. A single CPU core can support concurrency through interleaving, while multiple cores can provide true parallel execution. In backend systems, concurrency is especially useful for I/O-bound workloads, while parallelism is particularly useful for CPU-bound workloads.

---

# 49. Common Interview Traps

## Trap 1: "Concurrency means parallel execution."

Incorrect.

Concurrency does not require simultaneous execution.

---

## Trap 2: "Multiple threads always mean parallelism."

Incorrect.

Multiple threads can exist on a single CPU core and be scheduled one at a time.

---

## Trap 3: "Four threads require four CPU cores."

Incorrect.

Four threads can execute concurrently on fewer cores through scheduling.

---

## Trap 4: "More threads always improve performance."

Incorrect.

More threads can increase:

```text
Context switching
Contention
Memory usage
Scheduling overhead
```

---

## Trap 5: "Async means parallel."

Incorrect.

Asynchronous execution can happen without parallel CPU execution.

---

## Trap 6: "Virtual threads increase CPU parallelism."

Incorrect.

Virtual threads increase the scalability of concurrent task execution; they do not create additional CPU cores.

---

## Trap 7: "Parallelism always makes programs faster."

Incorrect.

Parallelization introduces overhead and can be limited by:

```text
Sequential work
Synchronization
Memory bandwidth
Cache effects
Task granularity
Scheduling
```

---

# 50. Interview Questions

## Basic

### 1. What is concurrency?

### 2. What is parallelism?

### 3. What is the difference between concurrency and parallelism?

### 4. Can concurrency exist on a single CPU core?

Yes.

### 5. Can parallelism exist on a single CPU core?

Not for simultaneous execution of independent CPU instructions on that single core.

### 6. Does creating multiple Java threads guarantee parallel execution?

No.

---

# 51. Intermediate

### 1. Why is concurrency useful for I/O-bound workloads?

Because while one task waits for I/O, another task can make progress.

### 2. Why is parallelism useful for CPU-bound workloads?

Because independent computations can execute simultaneously on multiple CPU resources.

### 3. Why can too many threads hurt performance?

Because of scheduling overhead, context switching, memory consumption, contention, and cache effects.

### 4. What is the difference between concurrency and multithreading?

Concurrency is a broader concept; multithreading is one mechanism for implementing concurrent execution.

### 5. Can asynchronous programming be concurrent without multithreading?

Yes.

A single-threaded event loop can manage many concurrent I/O operations.

---

# 52. Advanced

### 1. Why doesn't increasing a CPU-bound thread pool from 8 to 100 necessarily improve performance on an 8-core machine?

Because the CPU provides limited simultaneous execution capacity. Additional runnable threads compete for those resources and can increase context switching and contention.

### 2. How does Amdahl's Law limit parallel speedup?

Any sequential portion of the workload limits the maximum possible speedup regardless of how many processors are available.

### 3. Why can virtual threads support high concurrency without increasing CPU parallelism?

Because many virtual threads can represent concurrent tasks while a smaller number of platform/carrier threads execute them on the available CPU resources.

### 4. What is task granularity?

The amount of useful work performed by an individual parallel task. Too-small tasks can suffer from scheduling and coordination overhead.

### 5. How does synchronization affect parallelism?

Synchronization can serialize portions of execution, causing threads to wait and reducing effective parallelism.

---

# 53. Practical Example

Suppose we have:

```text
CPU = 8 cores

1000 requests/sec

Average request:
    CPU work = 20 ms
    I/O wait  = 80 ms
```

The application needs to manage many concurrent requests.

Concurrency allows:

```text
Request A → I/O wait
Request B → CPU
Request C → I/O wait
Request D → CPU
...
```

When CPU work is available, multiple independent CPU tasks can execute in parallel across the cores.

Therefore the system can use:

```text
Concurrency
+
Parallelism
```

at the same time.

---

# 54. A Complete Mental Model

```text
                         MULTIPLE TASKS
                              |
                              ↓
                         CONCURRENCY
                              |
                 ┌────────────┴────────────┐
                 ↓                         ↓
          Interleaved Execution       Parallel Execution
                 ↓                         ↓
         One/fewer cores             Multiple resources
                 |                         |
                 ↓                         ↓
           Scheduling              CPU Parallelism
                 |                         |
                 └────────────┬────────────┘
                              ↓
                       System Performance
                              |
                ┌─────────────┼─────────────┐
                ↓             ↓             ↓
             CPU-bound      I/O-bound     Mixed
                |             |             |
                ↓             ↓             ↓
            Parallelism    Concurrency    Both
```

---

# 55. Key Takeaways

```text
1. Concurrency means multiple tasks can make progress during
   overlapping periods.

2. Parallelism means multiple tasks actually execute
   simultaneously.

3. Concurrency does not require multiple CPU cores.

4. Parallelism requires multiple execution resources for
   simultaneous execution.

5. A single CPU core can provide concurrency through
   task interleaving.

6. Multiple CPU cores can provide true parallelism.

7. I/O-bound workloads often benefit strongly from concurrency.

8. CPU-bound workloads can benefit from parallelism.

9. More threads do not automatically mean more parallelism.

10. More concurrency does not automatically mean better performance.

11. Thread scheduling, synchronization, contention and
    context switching introduce overhead.

12. Amdahl's Law limits the maximum speedup achievable
    through parallelism.

13. Task granularity strongly affects parallel performance.

14. Asynchronous programming does not necessarily mean
    parallel execution.

15. Multithreading is one mechanism for implementing concurrency.

16. Virtual threads can increase task concurrency without
    increasing CPU parallelism.

17. Concurrency and thread safety are different concepts.

18. Real production systems often combine concurrency and
    parallelism.
```

---

# 56. Related Topics

* [[01-Fundamentals/01-Introduction-to-Concurrency]]
* [[01-Fundamentals/02-Process-vs-Thread]]
* [[01-Fundamentals/03-Thread-Lifecycle-and-States]]
* [[01-Fundamentals/04-Creating-and-Managing-Threads]]
* [[01-Fundamentals/05-Thread-API-and-Thread-Operations]]
* [[02-Concurrency-Fundamentals/02-Shared-State-and-Mutable-State]]
* [[02-Concurrency-Fundamentals/03-Thread-Safety]]
* [[02-Concurrency-Fundamentals/04-Race-Conditions-and-Critical-Sections]]
* [[02-Concurrency-Fundamentals/05-Atomicity-Visibility-and-Ordering]]
* [[07-Executor-Framework/03-ThreadPoolExecutor]]
* [[10-Fork-Join-and-Parallelism/01-ForkJoin-Framework]]
* [[10-Fork-Join-and-Parallelism/04-Work-Stealing]]
* [[11-Java-Memory-Model/01-Java-Memory-Model]]
* [[14-Virtual-Threads/01-Virtual-Threads]]
* [[16-Concurrency-Performance/01-Concurrency-Performance-Basics]]
* [[16-Concurrency-Performance/02-Contention-and-Throughput]]

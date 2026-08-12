# Context Switching

> **Path:** `java-interview-notes/09-Multithreading/13-JVM-OS-and-CPU-Internals/04-Context-Switching.md`

## 1. Overview

A **context switch** occurs when the CPU stops executing one thread and starts executing another thread.

In a multithreaded operating system, many threads compete for a limited number of CPU cores.

For example:

```text
CPU Cores = 4
Runnable Threads = 20
```

Only a limited number of threads can execute simultaneously.

The operating system scheduler therefore switches execution between runnable threads.

Conceptually:

```text
Thread A
   ↓
Running on CPU
   ↓
Context Switch
   ↓
Thread B
   ↓
Running on CPU
```

Context switching is fundamental to concurrency, but it has a cost.

---

# 2. Why Context Switching Is Needed

Suppose a system has:

```text
2 CPU cores
10 runnable threads
```

The CPU cannot execute all 10 threads simultaneously.

Conceptually:

```text
Core 0 → Thread A
Core 1 → Thread B
```

The remaining threads wait for CPU time.

Later:

```text
Core 0 → Thread C
Core 1 → Thread D
```

Then:

```text
Core 0 → Thread E
Core 1 → Thread F
```

This creates the illusion that all threads are executing simultaneously.

```text
T1 ────────┐       ┌────────
           │       │
T2     ────┴───────┴────────

T3 ────┐       ┌────────────
       │       │
T4     ┴───────┴────────────
```

This is **concurrent execution through scheduling**.

---

# 3. Context

Before understanding context switching, understand what a thread's **execution context** contains.

A CPU thread's execution context can include information such as:

* instruction pointer
* stack pointer
* CPU registers
* processor state
* scheduling state
* memory-management context
* OS-specific thread information

Conceptually:

```text
Thread Context
│
├── Instruction Pointer
├── Stack Pointer
├── CPU Registers
├── Processor State
└── OS/JVM Thread Metadata
```

The operating system must preserve enough state to pause one thread and later resume it.

---

# 4. Simple Context-Switch Example

Suppose:

```text
Thread A → currently running
Thread B → ready
```

The scheduler decides that Thread B should run.

Conceptually:

```text
Thread A
    |
    | running
    v
 CPU Core
    |
    | save A's execution state
    v
 Scheduler
    |
    | load B's execution state
    v
 CPU Core
    |
    v
Thread B
```

Later:

```text
Thread B
    ↓
Context Switch
    ↓
Thread A
```

Thread A resumes from approximately where it stopped.

---

# 5. What Gets Saved?

The exact details depend on:

* CPU architecture
* operating system
* kernel implementation
* JVM/runtime

But conceptually, the processor state can include:

```text
+-------------------------+
| Instruction Pointer     |
+-------------------------+
| Stack Pointer           |
+-------------------------+
| General Registers      |
+-------------------------+
| Processor Flags        |
+-------------------------+
| Other CPU State        |
+-------------------------+
```

The OS maintains the state necessary to resume the thread correctly.

---

# 6. Instruction Pointer

The **instruction pointer** identifies the next instruction to execute.

Conceptually:

```text
Thread A:

Instruction 100
Instruction 101
Instruction 102  ← currently executing
Instruction 103
Instruction 104
```

After a context switch, the OS must ensure that Thread A can later continue from the appropriate execution location.

Conceptually:

```text
Thread A
    |
    +-- Instruction Pointer → 103
```

The exact terminology varies by architecture.

Examples include:

```text
x86-64 → RIP
ARM64  → PC
```

---

# 7. Stack Pointer

The stack pointer identifies the current location of the thread's active execution stack.

Conceptually:

```text
Thread A
   |
   +-- Stack Pointer
          |
          v
       Stack
          |
          +-- Current frame
```

When switching to Thread B:

```text
Thread A → save Stack Pointer
Thread B → restore Stack Pointer
```

This allows each thread to resume with its own execution stack.

---

# 8. CPU Registers

CPU registers contain temporary execution state.

For example:

```text
RAX
RBX
RCX
RDX
...
```

on x86-64.

When the CPU switches between threads, relevant register state must be preserved and restored according to the OS/architecture's rules.

Conceptually:

```text
Thread A
   |
   +-- Registers A

Context Switch

Thread B
   |
   +-- Registers B
```

Without preserving this state, Thread A could not correctly continue execution later.

---

# 9. Context Switching Is Not One Single Thing

In modern systems, it is useful to distinguish different kinds of switching.

### Thread context switch

The CPU stops executing one thread and starts another thread.

### Process context switch

Execution switches between threads belonging to different processes, potentially requiring changes to address-space-related state.

### User-level task switch

A runtime or scheduler may switch between logical tasks without switching the underlying OS thread.

This distinction becomes important with virtual threads and asynchronous runtimes.

---

# 10. Thread Context Switch

Consider:

```text
Process P

Thread A
Thread B
Thread C
```

The OS can switch:

```text
Thread A → Thread B
```

while remaining inside the same process.

Conceptually:

```text
Same Process
     |
     +-- Thread A
     |
     +-- Thread B
```

The address space remains associated with the same process, although thread-specific execution state changes.

---

# 11. Process Context Switch

Now consider:

```text
Process A
    |
    +-- Thread A

Process B
    |
    +-- Thread B
```

The OS switches:

```text
Thread A
    ↓
Process B's Thread B
```

This may involve changing address-space-related state in addition to normal thread execution state.

Conceptually:

```text
Process A Address Space
          ↓
      Context Switch
          ↓
Process B Address Space
```

This can have additional memory-management and cache consequences.

---

# 12. Same Process vs Different Process

A simplified comparison:

| Aspect                    | Same-process thread switch  | Different-process switch         |
| ------------------------- | --------------------------- | -------------------------------- |
| Thread execution state    | Changes                     | Changes                          |
| Address space             | Usually same                | Changes                          |
| Memory-management context | Less change                 | Potentially more change          |
| Cache effects             | Possible                    | Potentially greater              |
| Kernel involvement        | Scheduler/kernel mechanisms | Scheduler/kernel mechanisms      |
| Cost                      | Depends on system           | Often potentially more expensive |

The exact cost varies substantially by hardware and OS.

Avoid assuming a fixed performance number.

---

# 13. What Triggers a Context Switch?

Context switches can occur for many reasons.

### 1. Time slice expiration

A scheduler may preempt the currently running thread.

```text
Thread A
   ↓
Time slice expires
   ↓
Scheduler
   ↓
Thread B
```

### 2. Blocking

A thread may block on:

* I/O
* lock acquisition
* condition waiting
* sleep
* park
* other synchronization mechanisms

Example:

```text
Thread A
   ↓
wait for I/O
   ↓
cannot make progress
   ↓
another thread runs
```

### 3. Higher-priority runnable work

Depending on the scheduler, another runnable thread may become eligible to run.

### 4. Explicit scheduling/yield mechanisms

Applications can request scheduling behavior, although APIs such as `Thread.yield()` do not guarantee a context switch.

### 5. Interrupts and kernel activity

Hardware or software events can cause kernel execution and scheduling decisions.

---

# 14. Blocking and Context Switching

Consider:

```java
Thread.sleep(1000);
```

The thread cannot continue executing application code during the sleep interval.

Conceptually:

```text
Thread A
   ↓
sleep()
   ↓
not runnable for the sleep duration
   ↓
CPU can execute another runnable thread
```

The OS scheduler can use the CPU for other work.

This is one reason blocking threads do not necessarily consume CPU continuously.

---

# 15. Lock Contention and Context Switching

Consider:

```java
synchronized (lock) {
    process();
}
```

If Thread A owns the lock:

```text
Thread A → owns lock
```

and Thread B attempts to acquire it:

```text
Thread B → cannot proceed
```

Thread B may block.

Conceptually:

```text
Thread A
   ↓
owns lock
   ↓
RUNNING

Thread B
   ↓
tries lock
   ↓
BLOCKED
```

The scheduler can execute another runnable thread instead.

---

# 16. Context Switch Does Not Always Mean Lock Contention

A context switch can happen even when there are no locks.

For example:

```text
Thread A → CPU time slice expires
Thread B → scheduled
```

Therefore:

```text
Context Switch
    ≠
Lock Contention
```

They are related in concurrent systems but are not the same thing.

---

# 17. Context Switch Cost

A context switch has overhead.

Conceptually:

```text
Running Thread A
      ↓
Save execution state
      ↓
Scheduler decision
      ↓
Restore Thread B state
      ↓
Resume Thread B
```

During some portion of this process, the CPU is doing scheduling/runtime work rather than application work.

There can also be indirect costs due to:

* cache disruption
* branch prediction effects
* TLB effects
* pipeline effects
* synchronization
* scheduler overhead

Therefore:

> Excessive context switching can reduce application throughput.

---

# 18. Direct vs Indirect Costs

It is useful to separate:

### Direct cost

Work required to switch execution state.

```text
save state
+
scheduler work
+
restore state
```

### Indirect cost

Performance impact after switching.

For example:

```text
Thread A working set
       ↓
CPU cache

Switch to Thread B
       ↓
Different working set
       ↓
More cache misses
```

Therefore the total performance impact can be larger than the raw scheduler overhead.

---

# 19. CPU Cache Effects

Suppose Thread A repeatedly accesses:

```text
Data A
```

The CPU caches parts of that working set.

Then:

```text
Thread A
   ↓
Context Switch
   ↓
Thread B
   ↓
Data B
```

Thread B may need different data.

This can reduce cache locality.

Conceptually:

```text
Before switch:

CPU Cache
+----------------+
| Data A         |
| Data A         |
| Data A         |
+----------------+

After switch:

CPU needs Data B
        ↓
Cache misses may increase
```

A context switch does not necessarily flush every cache, but changing workloads can reduce effective cache locality.

---

# 20. Cache Is Not Completely Flushed

A common misconception is:

> Every context switch completely clears the CPU cache.

False.

Modern CPUs have sophisticated cache hierarchies.

A thread switch does not simply mean:

```text
Context switch
    ↓
Flush all CPU caches
```

Instead:

```text
Context switch
    ↓
Different execution context
    ↓
Potentially different working set
    ↓
Cache locality may decrease
```

Some cache data may remain useful.

---

# 21. TLB Effects

The CPU also uses a **Translation Lookaside Buffer (TLB)** to cache virtual-to-physical address translations.

When switching between processes, address-space changes can affect TLB behavior.

Modern processors use mechanisms such as address-space identifiers to reduce unnecessary invalidation in some situations.

The important mental model is:

```text
Process switch
    ↓
Potential address-space change
    ↓
Potential TLB impact
```

Thread switches within the same process generally have less address-space-related impact than process switches.

---

# 22. Context Switching and CPU Utilization

Suppose:

```text
Application work = 60%
Scheduling/context-switch overhead = 40%
```

The system may have many threads but poor throughput.

Conceptually:

```text
CPU Time

+-----------------------------+
| Application Work            |
+-----------------------------+
| Scheduling / Switching      |
+-----------------------------+
```

If context switching becomes excessive:

```text
More Threads
    ↓
More Scheduling
    ↓
More Context Switching
    ↓
Less Useful Work
    ↓
Lower Throughput
```

This is one reason concurrency must be controlled.

---

# 23. Too Many Threads

Suppose:

```text
CPU cores = 8
Runnable platform threads = 10,000
```

The OS must continuously manage a large set of runnable threads.

This can cause:

* scheduling overhead
* context switching
* cache disruption
* lock contention
* memory consumption
* queueing delays

More threads do not automatically produce more CPU throughput.

---

# 24. CPU-Bound Work

For CPU-bound workloads:

```text
Task
 ↓
CPU
 ↓
CPU
 ↓
CPU
```

The optimal number of active worker threads is often related to available CPU parallelism.

For example:

```text
8 CPU cores
```

does not imply that exactly 8 threads is always optimal, but creating thousands of CPU-bound threads is generally counterproductive.

A common mental model is:

```text
CPU-bound workload
        ↓
Keep runnable CPU work near available parallelism
        ↓
Avoid excessive thread competition
```

Actual sizing depends on workload, CPU architecture, JVM, and application behavior.

---

# 25. I/O-Bound Work

I/O-bound workloads behave differently.

Example:

```text
Thread
  ↓
Database request
  ↓
Waiting
```

While the thread waits, CPU capacity can be used by other work.

Therefore, traditional systems may use more threads than CPU cores for I/O-heavy workloads.

But too many platform threads can still cause:

* memory pressure
* scheduling overhead
* pool saturation
* downstream overload

So the goal is not:

> "Create as many threads as possible."

The goal is:

> **Choose a concurrency level appropriate for the workload and downstream capacity.**

---

# 26. Context Switching in Thread Pools

Suppose:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(8);
```

The executor has a bounded set of worker threads.

Conceptually:

```text
Tasks
  ↓
Queue
  ↓
+----+----+----+----+----+----+----+----+
| T1 | T2 | T3 | T4 | T5 | T6 | T7 | T8 |
+----+----+----+----+----+----+----+----+
```

The OS schedules these platform threads.

If a worker blocks:

```text
Worker 1 → waiting
Worker 2 → running
Worker 3 → running
...
```

The scheduler can run other runnable threads.

---

# 27. Thread Pool Sizing and Context Switching

Suppose you configure:

```text
CPU cores = 8
Thread pool = 1,000
```

and tasks are CPU-bound.

The application may have:

```text
1,000 runnable workers
        ↓
8 CPU cores
        ↓
heavy competition
        ↓
frequent scheduling
```

This may be worse than a smaller pool.

For I/O-bound work, a larger pool may be appropriate, but it still needs limits.

---

# 28. Preemptive Scheduling

Modern general-purpose operating systems generally use **preemptive scheduling**.

This means the OS can interrupt a running thread and schedule another runnable thread.

Conceptually:

```text
Thread A
   ↓
running
   ↓
OS preempts
   ↓
Thread B
   ↓
running
```

The running Java application does not need to explicitly agree to every scheduling decision.

---

# 29. Cooperative vs Preemptive Scheduling

### Cooperative

A task voluntarily gives up execution.

```text
Task A
   ↓
yield
   ↓
Task B
```

### Preemptive

The scheduler can interrupt execution.

```text
Task A
   ↓
scheduler preempts
   ↓
Task B
```

Traditional platform Java threads ultimately run under OS scheduling, which is generally preemptive.

---

# 30. `Thread.yield()`

Java provides:

```java
Thread.yield();
```

It is a scheduling hint.

It does **not** guarantee:

```text
yield()
    ↓
context switch
```

The JVM/OS may ignore the hint or choose to continue running the same thread.

Therefore:

> `Thread.yield()` should not be used for correctness or synchronization.

---

# 31. `sleep()` vs `yield()`

### `sleep()`

```java
Thread.sleep(100);
```

Requests that the current thread not be scheduled for at least the specified sleep duration, subject to OS/JVM scheduling and timing behavior.

### `yield()`

```java
Thread.yield();
```

Provides a hint that the current thread is willing to let another runnable thread execute.

Comparison:

| Feature                                      | `sleep()`                            | `yield()`       |
| -------------------------------------------- | ------------------------------------ | --------------- |
| Guaranteed context switch                    | No                                   | No              |
| Intended delay                               | Yes                                  | No              |
| Scheduling hint                              | Not primarily                        | Yes             |
| Thread becomes temporarily ineligible to run | Generally yes for requested duration | Not necessarily |
| Correctness mechanism                        | No                                   | No              |

---

# 32. `wait()` and Context Switching

Consider:

```java
synchronized (lock) {
    lock.wait();
}
```

The thread:

1. releases the monitor
2. enters a waiting state
3. stops executing application code
4. waits for notification/interruption/timeout as applicable
5. later competes to reacquire the monitor

Conceptually:

```text
RUNNING
   ↓
wait()
   ↓
WAITING
   ↓
notification
   ↓
monitor reacquisition
   ↓
RUNNABLE
```

The scheduler can execute other runnable threads while the thread waits.

---

# 33. `LockSupport.park()`

Low-level Java concurrency utilities use:

```java
LockSupport.park();
```

Conceptually:

```text
Running
   ↓
park()
   ↓
parked
   ↓
unpark()
   ↓
eligible to continue
```

Again, the exact scheduler behavior is controlled by the JVM/OS.

---

# 34. Context Switching and Synchronization

Consider two threads repeatedly acquiring the same lock:

```text
Thread A
   ↓
acquire
   ↓
work
   ↓
release

Thread B
   ↓
wait
   ↓
acquire
   ↓
work
```

Heavy lock contention can create:

```text
Lock contention
      ↓
Blocking / wakeups
      ↓
Scheduling activity
      ↓
Context switching
      ↓
Performance degradation
```

This is why minimizing unnecessary lock contention is important.

---

# 35. Lock Contention vs Context Switching

They are different concepts.

### Lock contention

Multiple threads compete for the same synchronization resource.

```text
T1 ──┐
T2 ──┼──→ Lock
T3 ──┘
```

### Context switching

The CPU changes the thread being executed.

```text
T1 → CPU
   ↓
T2 → CPU
```

One can cause the other, but they are not equivalent.

---

# 36. Voluntary vs Involuntary Context Switches

Operating systems often distinguish between:

### Voluntary context switch

A thread stops running because it waits for something.

Examples:

```text
I/O
lock
condition
sleep
wait
```

Conceptually:

```text
Thread A
   ↓
waits voluntarily
   ↓
Thread B runs
```

### Involuntary context switch

The scheduler preempts a running thread.

Example:

```text
Thread A
   ↓
time slice / scheduler decision
   ↓
preempted
   ↓
Thread B
```

The exact definitions and accounting behavior vary by OS.

---

# 37. Context Switch Metrics

Operating systems expose metrics related to context switching.

For example, on Linux you can inspect process/thread scheduling statistics through tools and interfaces such as:

```text
/proc
```

and utilities such as:

```text
vmstat
pidstat
perf
```

These can help identify excessive scheduling activity.

The exact commands and metrics depend on the environment.

---

# 38. Diagnosing Excessive Context Switching

If an application has poor performance, investigate:

```text
CPU utilization
      ↓
Thread count
      ↓
Runnable thread count
      ↓
Context-switch rate
      ↓
Lock contention
      ↓
CPU cache behavior
```

Useful evidence can come from:

* CPU profiling
* thread dumps
* JVM metrics
* OS metrics
* `perf`
* `pidstat`
* application metrics

A high context-switch rate is a signal, not automatically proof of a problem.

---

# 39. Context Switching and Latency

Context switching can affect latency.

Consider:

```text
Request
  ↓
Task becomes runnable
  ↓
Waiting for CPU
  ↓
Scheduler chooses another thread
  ↓
Eventually scheduled
  ↓
Task executes
```

If there are too many runnable tasks:

```text
Runnable Queue
+----+----+----+----+----+----+
| T1 | T2 | T3 | T4 | T5 | T6 |
+----+----+----+----+----+----+
```

a task may wait longer for CPU time.

This contributes to scheduling latency.

---

# 40. Context Switching and Throughput

Throughput measures how much useful work the system completes.

Excessive switching can produce:

```text
More runnable threads
        ↓
More scheduling
        ↓
More switching
        ↓
Less useful CPU time
        ↓
Lower throughput
```

Therefore:

```text
Concurrency ↑
```

does not imply:

```text
Throughput ↑
```

---

# 41. Context Switching and Tail Latency

In backend systems, average latency can look healthy while some requests experience high latency.

For example:

```text
P50 → 100 ms
P95 → 150 ms
P99 → 2 seconds
```

Excessive runnable work and scheduling contention can contribute to tail latency.

But tail latency can also come from:

* GC
* locks
* network
* database latency
* queueing
* downstream services

Therefore context switching should be considered as one possible contributor, not the only explanation.

---

# 42. False Sharing and Context Switching

Context switching and false sharing are different problems.

### Context switching

```text
CPU
 ↓
Thread A
 ↓
Thread B
```

### False sharing

```text
Core 0 → variable A
Core 1 → variable B

Both variables
     ↓
Same cache line
```

False sharing causes cache-coherence traffic.

Context switching can change which workload is active on a core, but it is not the cause of false sharing.

---

# 43. Context Switching and Cache Locality

Good concurrency design tries to preserve useful locality.

Example:

```text
Thread A
   ↓
frequently accesses Data A
   ↓
cache becomes warm
```

If scheduling constantly moves execution between unrelated workloads:

```text
A → B → C → D → A → B → C → D
```

cache locality may suffer.

This is one reason workload scheduling and CPU topology matter in high-performance systems.

---

# 44. Thread Affinity

Thread affinity means restricting a thread to specific CPU cores.

Some operating systems provide mechanisms for this.

Java's standard `Thread` API does not generally provide portable CPU-affinity control.

Affinity can sometimes improve:

* cache locality
* predictability
* latency

But it can also reduce scheduling flexibility.

It is therefore an advanced optimization, not a default strategy.

---

# 45. Context Switching in Virtual Threads

Virtual threads introduce an important distinction.

Suppose:

```text
Virtual Thread A
Virtual Thread B
Virtual Thread C
```

They may execute on:

```text
Carrier Thread 1
Carrier Thread 2
```

The JVM can switch which virtual thread runs on a carrier.

Conceptually:

```text
Carrier Thread 1

Virtual A
   ↓
suspends
   ↓
Virtual B
   ↓
suspends
   ↓
Virtual C
```

This is not the same thing as an OS-level context switch between three native threads.

---

# 46. JVM Scheduling vs OS Scheduling

For platform threads:

```text
Java Thread
    ↓
OS Thread
    ↓
OS Scheduler
    ↓
CPU
```

For virtual threads:

```text
Virtual Thread
    ↓
JVM Scheduler
    ↓
Carrier Thread
    ↓
OS Scheduler
    ↓
CPU
```

Therefore, a virtual-thread task switch can occur without requiring a native OS-thread switch.

This is one of the key reasons virtual threads can support high concurrency.

---

# 47. Not Every Task Switch Is an OS Context Switch

This is an important advanced distinction.

Suppose:

```text
Virtual Thread A
      ↓
suspends
      ↓
Virtual Thread B
      ↓
runs on same carrier
```

The JVM changed the logical task being executed.

The OS may still see:

```text
Same carrier OS thread
```

Therefore:

```text
Task switch
    ≠
OS thread context switch
```

This distinction is critical when analyzing virtual-thread performance.

---

# 48. Context Switching and Structured Concurrency

Structured concurrency can create many logical concurrent tasks while managing their lifecycle as a group.

Conceptually:

```text
Parent Task
   |
   +-- Child Task A
   +-- Child Task B
   +-- Child Task C
```

Those tasks may execute using:

* platform threads
* virtual threads
* executor-managed workers

The logical task structure does not necessarily correspond one-to-one with OS threads.

---

# 49. Practical Backend Example

Imagine an API service:

```text
HTTP Request
    ↓
Task
    ↓
Thread Pool
    ↓
Database
```

Suppose the pool contains 500 platform threads on an 8-core machine.

If most requests are CPU-bound:

```text
500 runnable workers
       ↓
8 cores
       ↓
heavy scheduling competition
       ↓
context-switch overhead
       ↓
poor throughput
```

If requests are heavily I/O-bound:

```text
500 workers
       ↓
many waiting for I/O
       ↓
smaller number actively using CPU
```

This may be reasonable, but only if the database and downstream systems can handle the concurrency.

---

# 50. Production Failure Pattern

A common overload pattern is:

```text
Traffic increases
       ↓
More tasks
       ↓
Thread pool queue grows
       ↓
More active threads
       ↓
CPU contention
       ↓
More context switching
       ↓
Latency increases
       ↓
Requests timeout
       ↓
Clients retry
       ↓
More traffic
       ↓
System becomes overloaded
```

This is why concurrency limits and backpressure are important.

---

# 51. Context Switching and Backpressure

Backpressure prevents unlimited work from entering the system.

Instead of:

```text
Unlimited Requests
       ↓
Unlimited Tasks
       ↓
Unlimited Threads
```

use:

```text
Requests
   ↓
Bounded Queue
   ↓
Bounded Worker Pool
   ↓
Controlled Concurrency
   ↓
Downstream
```

This reduces the probability of runaway scheduling and resource consumption.

---

# 52. Common Misconceptions

## Misconception 1

> Every thread switch completely flushes CPU caches.

False.

Caches generally remain populated, although changing workloads can reduce cache locality.

---

## Misconception 2

> Context switching always means switching between CPU cores.

False.

A thread can stop running and another thread can execute on the same core.

---

## Misconception 3

> `Thread.yield()` guarantees a context switch.

False.

It is only a scheduling hint.

---

## Misconception 4

> More threads always increase parallelism.

False.

Parallelism is constrained by available execution resources such as CPU cores.

---

## Misconception 5

> Context switching and lock contention are the same thing.

False.

Lock contention can contribute to scheduling activity, but context switching is a broader mechanism.

---

## Misconception 6

> A blocked thread is consuming a CPU core continuously.

Generally false.

A blocked thread is not actively executing application instructions while blocked.

---

## Misconception 7

> Every virtual-thread switch is an OS context switch.

False.

The JVM can switch virtual-thread execution without switching the underlying OS thread.

---

# 53. Interview Mental Model

Remember:

```text
                Runnable Threads
                       |
                       v
                OS Scheduler
                       |
          +------------+------------+
          |                         |
       CPU Core 0               CPU Core 1
          |                         |
        T1/T2/T3                  T4/T5
```

When the scheduler changes execution:

```text
T1
 ↓
Save execution state
 ↓
Scheduler
 ↓
Restore T2 state
 ↓
T2
```

The cost is:

```text
Context Switch
     +
Cache / Memory Effects
     +
Scheduling Overhead
```

---

# 54. Key Takeaways

1. A context switch occurs when CPU execution moves from one thread to another.
2. The OS scheduler controls platform-thread scheduling.
3. Thread context includes information such as instruction pointer, stack pointer, registers, and processor state.
4. The OS preserves enough state to suspend and resume threads.
5. Context switches have direct and indirect performance costs.
6. Cache locality can be affected when workloads change.
7. Process switches can have additional address-space-related effects.
8. Blocking operations can cause a thread to stop being runnable.
9. Lock contention can lead to blocking and scheduling activity.
10. `Thread.yield()` does not guarantee a context switch.
11. More threads can increase scheduling overhead without increasing throughput.
12. CPU-bound workloads generally require tighter concurrency control.
13. I/O-bound workloads may benefit from more concurrency, but downstream capacity still limits useful concurrency.
14. Thread pools help bound platform-thread concurrency.
15. Excessive context switching can contribute to poor throughput and tail latency.
16. A virtual-thread task switch does not necessarily imply an OS-level context switch.
17. Understanding context switching is important for thread-pool sizing and production performance analysis.

---

# 55. Interview Questions

## Basic

1. What is context switching?
2. Why is context switching necessary?
3. What happens during a context switch?
4. What is a thread context?
5. What is an instruction pointer?
6. What is a stack pointer?
7. Why does context switching have a cost?
8. What is the difference between concurrency and parallelism?
9. Can context switching happen on the same CPU core?
10. Does `Thread.yield()` guarantee a context switch?

## Intermediate

1. What information needs to be preserved during a context switch?
2. What is the difference between thread and process context switching?
3. Why can too many threads reduce performance?
4. How does context switching affect CPU caches?
5. How does lock contention contribute to context switching?
6. What is a voluntary context switch?
7. What is an involuntary context switch?
8. How does blocking I/O affect scheduling?
9. Why is thread-pool sizing related to context switching?
10. How can excessive context switching affect latency?

## SDE2 / Advanced

1. Explain the complete lifecycle of a context switch.
2. What CPU state must be preserved?
3. Why can context switching affect cache locality?
4. Why can CPU-bound workloads suffer from excessive thread counts?
5. Why can I/O-bound workloads use more threads than CPU-bound workloads?
6. How would you identify excessive context switching in production?
7. How does thread-pool saturation contribute to scheduling overhead?
8. Explain voluntary vs involuntary context switches.
9. How do context switching and lock contention interact?
10. How can excessive concurrency create a positive feedback loop?

## SDE3 / Deep Dive

1. Explain context switching from application code down to CPU execution.
2. What is the difference between a logical task switch and an OS thread context switch?
3. How do CPU registers, instruction pointers, and stack pointers participate in switching?
4. How can context switching interact with cache hierarchy and TLB behavior?
5. Why can a process context switch have different costs from a same-process thread switch?
6. How would you distinguish scheduler overhead from application CPU usage?
7. How would you diagnose excessive context switching in a production JVM?
8. Why does virtual-thread scheduling change the traditional context-switching model?
9. Can millions of virtual threads cause millions of OS context switches?
10. How would you design a high-concurrency backend to minimize unnecessary scheduling overhead?

---

# 56. Final Mental Model

```text
                    Application Tasks
                           |
                           v
                    Java Threads
                           |
                           v
                  Runnable / Waiting
                           |
                           v
                    OS Scheduler
                           |
            +--------------+--------------+
            |                             |
         CPU Core 0                    CPU Core 1
            |                             |
       Thread A/B/C                  Thread D/E/F
            |                             |
            +--------------+--------------+
                           |
                    Context Switch
                           |
              +------------+------------+
              |                         |
        Save Thread A              Restore Thread B
        execution state            execution state
              |                         |
              +------------+------------+
                           |
                           v
                     CPU executes B
```

> **Context switching is the mechanism that allows a limited number of CPU cores to execute work from many runnable threads by preserving one thread's execution state and restoring another's. It enables concurrency, but excessive switching introduces scheduling, cache, and memory-system overhead, making concurrency control essential for high-performance systems.**

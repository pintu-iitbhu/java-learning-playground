# Java Threads and OS Threads

## 1. Overview

A Java `Thread` is a unit of execution managed by the Java Virtual Machine (JVM).

At the operating-system level, execution is ultimately performed by CPU cores through OS scheduling of native threads.

For traditional Java **platform threads**, the relationship is approximately:

```text
Java Thread
     ↓
JVM
     ↓
Native OS Thread
     ↓
OS Scheduler
     ↓
CPU Core
```

Understanding this relationship is important because Java's concurrency abstractions eventually interact with the JVM, operating system, and hardware.

---

# 2. What Is a Java Thread?

A Java thread is an independent path of execution within a Java process.

Example:

```java
public class Main {

    public static void main(String[] args) {

        Thread thread = new Thread(() -> {
            System.out.println("Running in another thread");
        });

        thread.start();
    }
}
```

The JVM creates and manages the Java `Thread` abstraction.

A thread has its own:

* execution state
* program counter
* stack
* stack frames
* thread-local data
* scheduling characteristics

Threads within the same process generally share:

* heap
* class metadata
* loaded classes
* other process-level resources

---

# 3. What Is an OS Thread?

An OS thread is a schedulable execution unit managed by the operating system.

Examples:

* Linux kernel thread
* Windows thread
* macOS thread

The operating system is responsible for:

* scheduling threads
* assigning CPU time
* performing context switches
* managing thread states
* managing thread stacks
* handling blocking and waking
* interacting with CPU cores

The OS does not understand Java's `Thread` API directly.

It sees native execution threads and the native process containing them.

---

# 4. Java Thread vs OS Thread

| Aspect      | Java Thread                                                            | OS Thread                               |
| ----------- | ---------------------------------------------------------------------- | --------------------------------------- |
| Managed by  | JVM                                                                    | Operating System                        |
| API         | `java.lang.Thread`                                                     | OS-specific APIs                        |
| Scheduling  | JVM exposes limited controls; OS ultimately schedules platform threads | OS scheduler                            |
| Execution   | JVM-managed execution                                                  | Native execution context                |
| Stack       | Java thread has a JVM/native stack implementation                      | Native thread stack                     |
| Memory      | Shares Java heap with other Java threads                               | Shares process address space            |
| Priority    | Java priority abstraction                                              | Maps to OS behavior depending on JVM/OS |
| Lifecycle   | Java lifecycle states                                                  | OS/kernel thread states                 |
| Blocking    | Java APIs may cause underlying native thread to block                  | OS performs blocking                    |
| Portability | Cross-platform                                                         | OS-specific                             |

---

# 5. Relationship Between Java and OS Threads

For a traditional Java platform thread:

```text
+-----------------------------+
|       Java Application      |
|                             |
|  Thread A                   |
|  Thread B                   |
|  Thread C                   |
+-------------+---------------+
              |
              v
+-----------------------------+
|             JVM             |
|                             |
| Java Thread Abstraction     |
+-------------+---------------+
              |
              v
+-----------------------------+
|      Native OS Threads     |
|                             |
| OS Thread A                 |
| OS Thread B                 |
| OS Thread C                 |
+-------------+---------------+
              |
              v
+-----------------------------+
|       OS Scheduler          |
+-------------+---------------+
              |
              v
+-----------------------------+
|        CPU Cores            |
|                             |
| Core 0   Core 1   Core 2   |
+-----------------------------+
```

The important idea is:

> A Java platform thread is backed by a native OS thread, and the OS ultimately schedules that execution on CPU cores.

---

# 6. Platform Threads

A traditional Java thread is called a **platform thread**.

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});

thread.start();
```

The JVM creates a platform thread that is associated with a native OS thread.

Conceptually:

```text
Java Thread
     │
     │ 1 : 1
     ▼
OS Thread
```

This means creating a very large number of platform threads can become expensive.

---

# 7. Why Platform Threads Are Expensive

An OS thread requires resources.

Typical costs include:

* native stack memory
* thread metadata
* kernel resources
* scheduler bookkeeping
* context-switching overhead

Therefore:

```text
100 threads
    ↓
usually manageable

10,000 threads
    ↓
potentially expensive

1,000,000 platform threads
    ↓
generally impractical
```

The exact limits depend on:

* operating system
* JVM
* available memory
* stack size
* workload
* container limits
* native resources

There is no universal maximum thread count.

---

# 8. Thread Stack

Each platform thread has its own execution stack.

Example:

```text
Thread A
   |
   +-- Stack A
       |
       +-- main()
       +-- methodA()
       +-- methodB()


Thread B
   |
   +-- Stack B
       |
       +-- task()
       +-- methodX()
```

The stacks are independent.

This is why local variables are normally thread-confined.

Example:

```java
void process() {

    int value = 10;

    // value belongs to this invocation
}
```

If two threads execute `process()` simultaneously, each invocation has its own local `value`.

```text
Thread A Stack             Thread B Stack

value = 10                 value = 10
```

They are not sharing the same local variable.

---

# 9. Java Heap Is Shared

Threads within the same JVM process share the Java heap.

Example:

```java
class Counter {
    int value;
}
```

If:

```java
Counter counter = new Counter();
```

is accessible by multiple threads, they can access the same object.

Conceptually:

```text
Thread A Stack ─────┐
                    │
Thread B Stack ─────┼──→ Shared Heap Object
                    │
Thread C Stack ─────┘
```

This shared mutable state is one of the primary sources of concurrency problems.

For example:

```java
counter.value++;
```

can produce a race condition when executed concurrently without appropriate synchronization.

---

# 10. Stack vs Heap in Multithreading

```text
                JVM Process
                     |
          +----------+----------+
          |                     |
        Heap                  Threads
          |                     |
    Shared Objects       +------+------+ 
                         |      |      |
                       Stack  Stack  Stack
                       T1     T2     T3
```

### Stack

Generally thread-private:

* method parameters
* local variables
* operand stack
* stack frames

### Heap

Generally shared:

* objects
* arrays
* instance fields
* static data

This distinction is fundamental to understanding thread safety.

---

# 11. Thread Scheduling

The operating system scheduler decides which runnable native thread gets CPU time.

Suppose there are:

```text
8 runnable threads
2 CPU cores
```

Only approximately two threads can execute instructions simultaneously at a given instant.

The remaining threads wait for CPU time.

Conceptually:

```text
Runnable Threads

T1 ──┐
T2 ──┤
T3 ──┤
T4 ──┤
T5 ──┤──→ OS Scheduler
T6 ──┤
T7 ──┤
T8 ──┘
          |
          +──→ Core 0 → T3
          |
          +──→ Core 1 → T7
```

The scheduler periodically changes which threads execute.

---

# 12. Concurrency vs Parallelism

Suppose:

```text
CPU cores = 2
Threads   = 4
```

The application can have four concurrent tasks.

But only two can execute simultaneously at a given instant.

### Concurrency

Multiple tasks are in progress during overlapping periods.

```text
T1 ─────────────
     T2 ─────────────
          T3 ─────────────
```

### Parallelism

Multiple tasks execute simultaneously on different CPU cores.

```text
Core 0:  T1 ─────────
Core 1:  T2 ─────────
```

Therefore:

```text
Concurrency ≠ Parallelism
```

Concurrency is primarily about managing multiple tasks.

Parallelism is about executing multiple tasks simultaneously.

---

# 13. Context Switching

A CPU core can execute only one instruction stream at a time.

When the OS switches execution from one thread to another, it performs a **context switch**.

Conceptually:

```text
Thread A
   |
   | running
   v
CPU Core
   |
   | context switch
   v
Thread B
   |
   | running
   v
CPU Core
```

The system must preserve enough execution state of Thread A so that it can resume later.

The CPU/OS state may include information such as:

* instruction pointer
* registers
* stack pointer
* scheduling state

---

# 14. Why Context Switching Has a Cost

Context switching is not free.

The system may need to:

1. Save execution state.
2. Select another runnable thread.
3. Restore execution state.
4. Resume execution.

There can also be cache and memory-system effects.

For example:

```text
Thread A
   ↓
CPU caches contain A's working data
   ↓
Context switch
   ↓
Thread B
   ↓
B's working set may not be in the same cache state
```

Therefore, excessive thread creation and excessive scheduling can hurt performance.

---

# 15. CPU Core and Threads

A CPU core executes instructions.

Suppose:

```text
CPU = 4 cores
Runnable platform threads = 4
```

The OS can schedule four threads simultaneously:

```text
Core 0 → T1
Core 1 → T2
Core 2 → T3
Core 3 → T4
```

If:

```text
CPU = 4 cores
Runnable threads = 100
```

the OS must schedule the 100 threads across the available cores.

```text
100 Threads
     |
     v
OS Scheduler
     |
     +---- Core 0
     +---- Core 1
     +---- Core 2
     +---- Core 3
```

The threads compete for CPU time.

---

# 16. CPU-Bound vs I/O-Bound Work

Thread behavior depends heavily on the workload.

## CPU-Bound

Example:

```java
while (true) {
    calculate();
}
```

The thread spends most of its time using CPU.

Increasing the number of threads far beyond available CPU capacity can increase contention and context switching without improving throughput.

Conceptually:

```text
CPU-bound
    ↓
CPU capacity becomes bottleneck
```

## I/O-Bound

Example:

```java
database.query();
```

The thread may spend significant time waiting for:

* database
* network
* disk
* external service

A platform thread can become blocked while waiting.

Conceptually:

```text
Thread
  ↓
I/O request
  ↓
Waiting
  ↓
CPU can execute another thread
```

This distinction becomes particularly important when designing thread pools.

---

# 17. Java Thread States vs OS Thread States

Java exposes these thread states:

```java
Thread.State
```

The main states are:

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

These are **JVM-level abstractions**.

They should not be assumed to map one-to-one to exact kernel scheduler states.

For example:

```text
Java RUNNABLE
```

does not necessarily mean:

> The thread is currently executing on a CPU.

It can mean that the thread is eligible to run.

---

# 18. Important Difference: RUNNABLE Does Not Mean Running

Consider:

```java
Thread.State.RUNNABLE
```

A Java thread in `RUNNABLE` may be:

```text
Running on CPU
       OR
Ready to run but waiting for CPU
```

Conceptually:

```text
Java
RUNNABLE
   |
   +---- Running
   |
   +---- Ready/Runnable
```

The OS scheduler determines when a platform thread actually executes.

This is a common interview trap.

---

# 19. Blocking and OS Threads

Consider:

```java
Thread.sleep(5000);
```

The thread does not continue executing application instructions during the sleep period.

Similarly, operations such as blocking I/O or lock acquisition can cause the underlying platform thread to stop making application progress.

For platform threads, this can mean:

```text
Platform Thread
      ↓
Blocking operation
      ↓
Underlying OS thread cannot execute this task
      ↓
Another runnable thread may use the CPU
```

This is one reason traditional thread-per-request architectures can require large thread pools when handling many blocking operations.

---

# 20. Why Thread Pools Exist

Creating one platform thread for every task can be expensive.

Instead:

```text
Tasks
  ↓
Thread Pool
  ↓
Reusable Platform Threads
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);

executor.submit(task);
```

Conceptually:

```text
                 +----------------+
Tasks ---------->|   Work Queue   |
                 +--------+-------+
                          |
                  +-------+-------+
                  |       |       |
                 T1      T2      T3
                  |       |       |
                  +-------+-------+
                          |
                    OS Threads
```

The pool allows multiple tasks to reuse a bounded number of platform threads.

Benefits include:

* reduced thread creation overhead
* bounded concurrency
* better resource management
* easier task scheduling
* improved control over system load

---

# 21. Platform Threads and Thread Pools

A common architecture is:

```text
                 Application
                     |
                     v
                  Tasks
                     |
                     v
              Thread Pool
                     |
          +----------+----------+
          |          |          |
       Thread 1   Thread 2   Thread 3
          |          |          |
          v          v          v
       OS Thread  OS Thread  OS Thread
          |          |          |
          +----------+----------+
                     |
                     v
                 CPU / I/O
```

The application generally should not create unlimited platform threads.

---

# 22. Java Thread Priorities

Java provides:

```java
thread.setPriority(...);
```

with priorities:

```java
Thread.MIN_PRIORITY
Thread.NORM_PRIORITY
Thread.MAX_PRIORITY
```

Usually:

```text
MIN_PRIORITY  = 1
NORM_PRIORITY = 5
MAX_PRIORITY  = 10
```

However, thread priority should **not** be used as a correctness mechanism.

Do not design synchronization logic assuming:

```text
Higher Java priority
        ↓
Guaranteed earlier execution
```

Scheduling behavior is platform-dependent.

Use proper synchronization and coordination mechanisms instead.

---

# 23. Historical Note: JVM Thread Implementations

Java's threading implementation has evolved.

Historically, some JVM implementations used mechanisms where Java threads were not necessarily mapped directly to native OS threads.

Modern mainstream HotSpot implementations use native OS threads for **platform threads**.

Therefore, for modern Java:

```text
Platform Java Thread
        ↓
Native OS Thread
```

is the correct mental model.

However, this is different from **virtual threads**, which intentionally decouple Java threads from one dedicated OS thread.

---

# 24. Virtual Threads Change the Model

Modern Java also provides virtual threads.

A virtual thread is a JVM-managed thread that is not permanently tied to one OS thread.

Conceptually:

```text
                 Virtual Threads
              T1  T2  T3  T4  T5
                \  |  |  |  /
                 \ |  |  | /
                  \|  |  |/
                   JVM
                    |
              Carrier Threads
                C1  C2  C3
                 |   |   |
                 v   v   v
                OS Threads
                 |   |   |
                 v   v   v
               CPU / OS
```

A carrier thread is a platform thread that executes virtual-thread tasks.

This allows applications to support very large numbers of concurrent tasks without requiring one dedicated OS thread per task.

---

# 25. Platform Thread vs Virtual Thread

| Aspect                | Platform Thread                    | Virtual Thread                                             |
| --------------------- | ---------------------------------- | ---------------------------------------------------------- |
| Managed by            | JVM + OS                           | JVM                                                        |
| Dedicated OS thread   | Yes                                | No                                                         |
| Resource cost         | Relatively high                    | Much lower                                                 |
| Suitable for          | CPU work and traditional workloads | Large numbers of concurrent tasks, especially blocking I/O |
| Stack model           | Traditional thread stack           | JVM-managed continuation/stack model                       |
| Scheduling            | Primarily OS                       | JVM schedules onto carrier threads                         |
| Number created        | Usually limited                    | Can be very large                                          |
| Thread-per-task model | Expensive at large scale           | Much more practical                                        |

---

# 26. Carrier Threads

Virtual threads execute on carrier platform threads.

Conceptually:

```text
Virtual Thread A ──┐
Virtual Thread B ──┤
Virtual Thread C ──┼──→ Carrier Thread
Virtual Thread D ──┤
Virtual Thread E ──┘
```

A virtual thread can be mounted on a carrier thread to execute.

When it reaches an operation where it can suspend:

```text
Virtual Thread
      ↓
Blocking operation
      ↓
Virtual Thread suspends
      ↓
Carrier Thread becomes available
      ↓
Carrier executes another virtual thread
```

This is fundamentally different from the traditional model where a blocking operation can tie up a platform thread.

---

# 27. Important Mental Model

### Traditional Platform Thread

```text
Task
 ↓
Platform Thread
 ↓
OS Thread
 ↓
CPU
```

One platform thread is associated with one native OS thread.

### Virtual Thread

```text
Task
 ↓
Virtual Thread
 ↓
Carrier Platform Thread
 ↓
OS Thread
 ↓
CPU
```

Many virtual threads can share a much smaller number of carrier threads.

---

# 28. Why This Matters for Backend Systems

Consider a service handling:

```text
100,000 concurrent requests
```

Suppose each request spends significant time waiting for:

* database
* HTTP services
* Redis
* message brokers

With traditional platform threads:

```text
100,000 requests
       ↓
Potentially huge number of threads
       ↓
Large resource consumption
```

With virtual threads:

```text
100,000 concurrent tasks
       ↓
100,000 virtual threads
       ↓
Much smaller number of carrier threads
       ↓
OS threads
```

This makes thread-per-task programming much more scalable for suitable workloads.

---

# 29. What the OS Actually Schedules

For platform threads:

```text
OS Scheduler
      ↓
Native OS Threads
      ↓
CPU Cores
```

For virtual threads:

```text
JVM Scheduler
      ↓
Virtual Threads
      ↓
Carrier Platform Threads
      ↓
OS Scheduler
      ↓
CPU Cores
```

Therefore, with virtual threads there are effectively two scheduling layers:

```text
JVM scheduling
      ↓
OS scheduling
```

---

# 30. Thread Affinity

Thread affinity means associating execution with a particular CPU core.

Java applications normally do not directly control CPU-core affinity through the standard `Thread` API.

The OS controls scheduling.

Therefore, you should generally think:

```text
Java Application
       ↓
JVM
       ↓
OS Scheduler
       ↓
CPU Core
```

rather than:

```text
Java Thread → specific CPU core
```

unless explicit OS-level mechanisms are being used.

---

# 31. Thread Safety Implications

The fact that threads execute on different OS threads does not automatically make shared data safe.

Example:

```java
class Counter {

    private int count;

    public void increment() {
        count++;
    }
}
```

Multiple Java threads can execute:

```text
Thread A → count++
Thread B → count++
Thread C → count++
```

The shared object is still the same heap object.

Therefore:

```text
Multiple Threads
       ↓
Shared Mutable State
       ↓
Potential Race Condition
```

The JVM/OS does not automatically make application-level operations atomic.

---

# 32. Common Misconceptions

## Misconception 1

> Every Java thread is exactly the same as a CPU core.

False.

```text
Thread ≠ CPU Core
```

A CPU core executes instructions from threads.

---

## Misconception 2

> 100 Java threads means 100 threads execute simultaneously.

False.

If there are only 8 CPU cores:

```text
100 runnable threads
        ↓
8 can execute simultaneously
        ↓
others wait for CPU scheduling
```

---

## Misconception 3

> `RUNNABLE` means the thread is currently executing.

False.

It can mean the thread is eligible to execute but waiting for CPU time.

---

## Misconception 4

> Java controls exactly when a thread runs.

False.

For platform threads, the OS scheduler ultimately determines CPU scheduling.

---

## Misconception 5

> More threads always mean more performance.

False.

Too many threads can cause:

* context switching
* CPU contention
* memory overhead
* scheduling overhead
* lock contention
* cache disruption

---

## Misconception 6

> Thread-local variables are shared.

Normally false.

A thread's local variables belong to its individual stack frame.

---

## Misconception 7

> The Java heap belongs to one thread.

False.

The heap is shared by threads within the JVM.

---

# 33. Interview-Level Mental Model

Remember this hierarchy:

```text
Application
    ↓
Java Thread
    ↓
JVM
    ↓
Platform Thread
    ↓
Native OS Thread
    ↓
OS Scheduler
    ↓
CPU Core
```

For virtual threads:

```text
Application
    ↓
Virtual Thread
    ↓
JVM Scheduler
    ↓
Carrier Platform Thread
    ↓
Native OS Thread
    ↓
OS Scheduler
    ↓
CPU Core
```

---

# 34. Key Differences at a Glance

```text
                    PLATFORM THREAD
                           │
                           ▼
                    Native OS Thread
                           │
                           ▼
                     OS Scheduler
                           │
                           ▼
                       CPU Core
```

versus:

```text
                     VIRTUAL THREAD
                           │
                           ▼
                     JVM Scheduler
                           │
                           ▼
                  Carrier Platform Thread
                           │
                           ▼
                    Native OS Thread
                           │
                           ▼
                     OS Scheduler
                           │
                           ▼
                       CPU Core
```

---

# 35. Practical Example

Consider:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);

for (int i = 0; i < 100; i++) {
    executor.submit(() -> {
        performTask();
    });
}
```

The conceptual execution is:

```text
100 Tasks
    ↓
Work Queue
    ↓
4 Platform Threads
    ↓
4 Native OS Threads
    ↓
OS Scheduler
    ↓
CPU / I/O
```

Only four tasks can execute through those four worker threads at once.

The remaining tasks wait in the executor's queue.

This is why thread-pool configuration is a resource-management decision.

---

# 36. Production Perspective

When designing a backend service, think about the entire execution stack:

```text
Request
  ↓
Application Task
  ↓
Java Thread
  ↓
Executor / Thread Pool
  ↓
JVM
  ↓
OS Thread
  ↓
CPU / I/O
```

A performance problem can originate at any layer.

For example:

```text
Too many requests
      ↓
Too many tasks
      ↓
Thread pool saturation
      ↓
Queue growth
      ↓
Latency increase
      ↓
Timeouts
      ↓
Retries
      ↓
More tasks
      ↓
System overload
```

This is a common production failure pattern.

---

# 37. Important Takeaways

1. A Java thread is a JVM-level abstraction representing a unit of execution.
2. A platform Java thread is backed by a native OS thread in modern mainstream JVMs.
3. The OS ultimately schedules platform threads onto CPU cores.
4. Java thread states are JVM abstractions and do not map one-to-one to kernel states.
5. `RUNNABLE` does not necessarily mean the thread is currently executing.
6. Each thread has its own execution stack.
7. Threads within a JVM share the Java heap.
8. Shared mutable state creates concurrency risks.
9. Context switching has a performance cost.
10. More threads do not automatically mean better performance.
11. Thread pools control the number of concurrently executing platform threads.
12. CPU-bound and I/O-bound workloads require different concurrency strategies.
13. Virtual threads change the traditional one-Java-thread-to-one-OS-thread model.
14. Virtual threads are scheduled by the JVM onto carrier platform threads.
15. Understanding Java threads requires understanding the JVM, OS scheduler, and CPU.

---

# 38. Interview Questions

## Basic

1. What is a Java thread?
2. What is an OS thread?
3. What is the difference between a process and a thread?
4. Does every Java thread have its own stack?
5. Is the Java heap shared between threads?
6. Who schedules Java platform threads?
7. What is a CPU core?
8. What is context switching?
9. Why is creating too many threads expensive?
10. What does `RUNNABLE` mean in Java?

## Intermediate

1. How does a Java platform thread map to an OS thread?
2. What happens internally when `Thread.start()` is called?
3. What happens when a platform thread blocks on I/O?
4. Why does a thread pool improve resource management?
5. Why doesn't increasing the number of threads always improve performance?
6. What is the difference between concurrency and parallelism?
7. How do CPU-bound and I/O-bound workloads differ?
8. What is the relationship between a Java thread and a CPU core?
9. What happens during a context switch?
10. Why can excessive context switching reduce performance?

## Advanced / SDE2

1. Explain the execution path from `Thread.start()` to CPU execution.
2. How does the JVM interact with the operating system when creating a platform thread?
3. Why does `RUNNABLE` not necessarily mean "currently running"?
4. How does thread-pool saturation affect backend latency?
5. Why can blocking I/O cause platform-thread exhaustion?
6. How would you determine an appropriate thread-pool size?
7. What happens when the number of runnable threads greatly exceeds the number of CPU cores?
8. Explain the relationship between thread stacks, heap objects, and shared state.
9. How does context switching affect CPU cache behavior?
10. Why can a highly concurrent application still have poor throughput?

## Advanced / SDE3

1. Explain the complete Java Thread → JVM → OS → CPU execution model.
2. Compare platform-thread scheduling with virtual-thread scheduling.
3. Why do virtual threads make thread-per-request architectures more practical?
4. What is the role of carrier threads?
5. How can excessive concurrency cause a positive feedback loop leading to system overload?
6. How would you diagnose thread exhaustion in production?
7. How do CPU cores, context switching, lock contention, and cache behavior interact?
8. How would you design a concurrency model for a high-throughput backend service?
9. When would adding more threads decrease throughput?
10. Explain why concurrency is a resource-management problem, not merely a threading problem.

---

# 39. Related Topics

This topic should be studied together with:

```text
../01-Java-Memory-Model/01-Java-Memory-Model.md
../12-Concurrency-Problems/01-Deadlock.md
../07-Executor-Framework/03-ThreadPoolExecutor.md
../07-Executor-Framework/04-Thread-Pool-Internals.md
../14-Virtual-Threads/01-Virtual-Threads.md
../14-Virtual-Threads/02-Platform-vs-Virtual-Threads.md
../13-JVM-OS-and-CPU-Internals/02-JVM-Thread-Internals.md
../13-JVM-OS-and-CPU-Internals/04-Context-Switching.md
../13-JVM-OS-and-CPU-Internals/05-CPU-Caches-and-Cache-Coherence.md
```

---

# 40. One-Line Summary

> **A Java platform thread is a JVM abstraction backed by a native OS thread, which is ultimately scheduled by the operating system onto CPU cores; virtual threads introduce an additional JVM scheduling layer that allows many Java threads to share a smaller number of OS threads.**

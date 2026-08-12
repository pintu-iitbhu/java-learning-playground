# Virtual Threads

> **Java Version:** Java 21+
> **Category:** Modern Java Concurrency
> **Difficulty:** Intermediate → Advanced
> **Related Topics:** Thread Pools, Executors, JVM Threads, Java Memory Model, Structured Concurrency

---

## 1. What Are Virtual Threads?

**Virtual threads** are lightweight threads managed by the Java runtime rather than being directly tied one-to-one to operating-system threads.

They were introduced as a preview feature in Java 19 and became a permanent feature in **Java 21** through **JEP 444**.

The key idea is:

```text
Traditional Java
----------------

Java Thread
     │
     └── OS Thread
            │
            └── CPU


Virtual Threads
---------------

Virtual Thread
      │
      ├── JVM scheduler
      │
      └── Carrier / Platform Thread
                │
                └── OS Thread
                       │
                       └── CPU
```

A virtual thread is still a `java.lang.Thread`, but the JVM schedules it onto available platform threads instead of requiring one OS thread for the entire lifetime of the virtual thread.

---

# 2. Why Were Virtual Threads Introduced?

Before virtual threads, Java applications commonly used:

```text
Incoming Request
       ↓
Platform Thread
       ↓
Database Call
       ↓
Wait
       ↓
HTTP Call
       ↓
Wait
       ↓
Response
```

During blocking I/O, the platform thread can remain occupied while the operation is waiting.

If an application receives:

```text
10,000 concurrent requests
```

using a traditional thread-per-request model, it may require a very large number of platform threads.

Platform threads are relatively expensive because they are backed by operating-system threads.

Therefore, applications historically used bounded thread pools:

```text
10,000 requests
       ↓
Thread Pool
       ↓
100 Platform Threads
       ↓
Queue remaining requests
```

This limits resource usage, but introduces another constraint:

```text
Number of concurrent tasks
        ↓
limited by
        ↓
Number of available threads
```

Virtual threads change this model.

```text
10,000 requests
       ↓
10,000 Virtual Threads
       ↓
JVM schedules them
       ↓
small number of Platform / Carrier Threads
```

The goal is to make **thread-per-task programming practical at very high concurrency**, particularly for applications dominated by blocking I/O.

---

# 3. Platform Threads vs Virtual Threads

## Platform Thread

A platform thread is essentially a thin Java abstraction over an operating-system thread.

```text
Java Platform Thread
        │
        ↓
OS Thread
        │
        ↓
CPU
```

A platform thread captures its underlying OS thread for its lifetime.

## Virtual Thread

A virtual thread is scheduled by the JVM.

```text
Virtual Thread
      │
      ↓
JVM Scheduler
      │
      ↓
Carrier / Platform Thread
      │
      ↓
OS Thread
      │
      ↓
CPU
```

The virtual thread can be mounted onto a carrier thread when it is executing and can become unmounted when it performs certain blocking operations.

---

# 4. The Main Difference

The most important conceptual difference is:

```text
Platform Thread
----------------

1 Java Thread
      ↓
1 OS Thread


Virtual Thread
----------------

Many Virtual Threads
        ↓
fewer Platform Threads
        ↓
OS Threads
```

This allows an application to have a very large number of concurrent virtual threads without creating the same number of OS threads.

---

# 5. Virtual Threads Are Still Threads

A common misconception is:

> "Virtual threads are not real threads."

That is incorrect.

A virtual thread is still an instance of:

```java
java.lang.Thread
```

You can use many familiar thread operations:

```java
Thread.currentThread();
Thread.sleep(...);
thread.join();
thread.interrupt();
```

You can also check whether a thread is virtual:

```java
boolean virtual = Thread.currentThread().isVirtual();
```

`Thread.isVirtual()` has been available since Java 21.

---

# 6. Creating a Virtual Thread

## 6.1 `Thread.startVirtualThread()`

The simplest API is:

```java
Thread.startVirtualThread(() -> {
    System.out.println("Running in virtual thread");
});
```

Conceptually:

```text
startVirtualThread()
        ↓
Create Virtual Thread
        ↓
Schedule Virtual Thread
        ↓
JVM executes it
```

This API is available since Java 21.

---

# 7. Using `Thread.ofVirtual()`

A more configurable approach is:

```java
Thread thread = Thread.ofVirtual()
        .start(() -> {
            System.out.println("Hello from virtual thread");
        });
```

You can also create a factory:

```java
ThreadFactory factory = Thread.ofVirtual().factory();

Thread thread = factory.newThread(() -> {
    System.out.println("Running");
});

thread.start();
```

The `Thread.Builder` API supports configuration such as thread names and uncaught exception handlers.

---

# 8. Naming Virtual Threads

Naming threads is extremely useful for debugging.

```java
Thread thread = Thread.ofVirtual()
        .name("payment-worker")
        .start(() -> {
            System.out.println(
                    Thread.currentThread().getName()
            );
        });
```

You can also create a factory with a naming pattern:

```java
ThreadFactory factory =
        Thread.ofVirtual()
              .name("payment-", 0)
              .factory();
```

This produces names such as:

```text
payment-0
payment-1
payment-2
...
```

---

# 9. Virtual Threads with `ExecutorService`

One of the most useful APIs is:

```java
Executors.newVirtualThreadPerTaskExecutor()
```

Example:

```java
try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    for (int i = 0; i < 10_000; i++) {
        int taskId = i;

        executor.submit(() -> {
            System.out.println(
                    "Task: " + taskId +
                    " Thread: " +
                    Thread.currentThread()
            );
        });
    }
}
```

The important design is:

```text
Task 1  → Virtual Thread 1
Task 2  → Virtual Thread 2
Task 3  → Virtual Thread 3
...
Task N  → Virtual Thread N
```

rather than:

```text
Task 1 ─┐
Task 2 ─┤
Task 3 ─┤
        ├── Fixed Platform Thread Pool
Task N ─┘
```

---

# 10. Virtual Thread Per Task

This is one of the most important ideas.

With traditional thread pools:

```text
Task
 ↓
Acquire platform thread
 ↓
Execute
 ↓
Return thread to pool
```

With virtual threads:

```text
Task
 ↓
Create virtual thread
 ↓
Execute
 ↓
Virtual thread terminates
```

The programming model becomes closer to:

```java
request -> virtual thread -> blocking I/O -> response
```

rather than forcing the application to manually convert everything into asynchronous callbacks.

---

# 11. Blocking I/O and Virtual Threads

Virtual threads are especially useful for workloads containing many blocking operations.

For example:

```java
void processRequest() {
    User user = database.findUser();

    Payment payment = paymentService
            .fetchPayment(user.getId());

    sendResponse(payment);
}
```

Suppose:

```text
database.findUser()
       ↓
wait for database

fetchPayment()
       ↓
wait for network

sendResponse()
       ↓
network I/O
```

With platform threads, the thread may spend significant time waiting.

With virtual threads, the JVM can suspend the virtual thread during supported blocking operations and use the carrier thread to execute another virtual thread.

Conceptually:

```text
Virtual Thread A
      │
      ├── execute
      │
      ├── blocking I/O
      │
      └── unmount
             │
             ↓
Carrier Thread becomes available
             │
             ↓
Virtual Thread B executes
```

This is the fundamental scalability benefit.

---

# 12. Mounting and Unmounting

A useful mental model is:

```text
Virtual Thread
      │
      │ mounted
      ↓
Carrier Thread
      │
      ↓
CPU execution
```

When a virtual thread reaches a blocking operation that can suspend it:

```text
Virtual Thread
      │
      ↓
Blocking operation
      │
      ↓
Unmount
      │
      ↓
Carrier Thread available
```

Later:

```text
I/O completes
      │
      ↓
Virtual Thread becomes runnable
      │
      ↓
Mount onto available Carrier Thread
      │
      ↓
Continue execution
```

The virtual thread itself is not permanently tied to a particular carrier thread.

Code running inside the virtual thread generally does not need to know which carrier thread is being used.

---

# 13. Carrier Threads

A **carrier thread** is a platform thread used by the JVM to execute virtual threads.

Conceptually:

```text
                JVM
                 │
        ┌────────┴────────┐
        │                 │
   Carrier 1         Carrier 2
        │                 │
   ┌────┼────┐       ┌────┼────┐
   ↓    ↓    ↓       ↓    ↓    ↓
  VT1  VT2  VT3     VT4  VT5  VT6
```

The exact runtime scheduling implementation should not be treated as an application-level contract.

The important abstraction is:

```text
Many Virtual Threads
        ↓
JVM scheduling
        ↓
Platform / Carrier Threads
```

---

# 14. Virtual Thread Scheduling

Platform threads are primarily scheduled by the operating system.

Virtual threads are scheduled by the JVM.

```text
Platform Thread:

JVM
 ↓
OS Scheduler
 ↓
CPU


Virtual Thread:

JVM Scheduler
 ↓
Carrier / Platform Thread
 ↓
OS Scheduler
 ↓
CPU
```

The JVM schedules runnable virtual threads onto carrier threads.

This additional layer is what allows the JVM to multiplex many virtual threads over a smaller number of platform threads.

---

# 15. Virtual Threads Are Cheap, Not Free

A critical interview point:

> Virtual threads are lightweight, but they are not free.

Creating millions of virtual threads is significantly more practical than creating millions of platform threads, but each virtual thread still requires runtime resources.

For example:

```text
Virtual Thread
    ↓
Thread object
    ↓
Execution state
    ↓
Continuation / stack state
    ↓
Scheduling resources
```

Therefore:

```text
Virtual threads are cheap
        ≠
Virtual threads have zero cost
```

---

# 16. Virtual Threads and Thread Pools

One of the biggest conceptual changes is that you generally **do not use a traditional fixed-size thread pool to limit the number of virtual threads**.

Traditional model:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(100);
```

The pool limits concurrency:

```text
10,000 tasks
     ↓
100 platform threads
     ↓
remaining tasks wait
```

Virtual-thread model:

```java
ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor();
```

Conceptually:

```text
10,000 tasks
     ↓
10,000 virtual threads
     ↓
JVM schedules them over available carriers
```

The concurrency limit, if required, should generally be modeled separately from the mechanism used to execute tasks.

For example:

```java
Semaphore semaphore = new Semaphore(100);

try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    executor.submit(() -> {
        semaphore.acquire();

        try {
            process();
        } finally {
            semaphore.release();
        }
    });
}
```

Here:

```text
Virtual Threads
      ↓
Semaphore
      ↓
Limit access to scarce resource
```

This is different from limiting the number of worker threads.

---

# 17. Virtual Threads vs Asynchronous Programming

Before virtual threads, developers often used:

```text
Callbacks
Promises
Futures
CompletableFuture
Reactive Streams
Reactive frameworks
```

to avoid blocking platform threads.

For example:

```text
Request
  ↓
Async DB Call
  ↓
Callback
  ↓
Async HTTP Call
  ↓
Callback
  ↓
Response
```

This can become difficult to read.

Virtual threads allow code to look synchronous:

```java
User user = database.findUser();

Payment payment =
        paymentService.findPayment(user.id());

return payment;
```

while allowing the runtime to efficiently handle many blocking operations.

This is one of the major goals of virtual threads: **high-throughput concurrency with straightforward thread-per-task code**.

---

# 18. Virtual Threads Do Not Make CPU Work Faster

This is extremely important.

Suppose you have:

```java
void calculate() {
    for (long i = 0; i < 10_000_000_000L; i++) {
        // CPU-intensive work
    }
}
```

Virtual threads do not magically make this computation faster.

CPU capacity is still limited by:

```text
Number of CPU cores
```

If you have:

```text
8 CPU cores
```

you cannot get 10,000 cores worth of computation simply by creating:

```text
10,000 virtual threads
```

Instead:

```text
I/O-bound workload
        ↓
Virtual threads can provide huge concurrency benefits


CPU-bound workload
        ↓
CPU cores remain the limiting factor
```

---

# 19. I/O-Bound vs CPU-Bound

| Workload                    | Virtual Threads               |
| --------------------------- | ----------------------------- |
| Database I/O                | Excellent fit                 |
| HTTP calls                  | Excellent fit                 |
| File I/O                    | Often useful                  |
| Network I/O                 | Excellent fit                 |
| Blocking APIs               | Excellent fit                 |
| CPU-intensive computation   | Doesn't increase CPU capacity |
| Heavy cryptography          | Not inherently faster         |
| Large numerical computation | Not inherently faster         |

The key benefit is **concurrency**, not additional CPU power.

---

# 20. Virtual Threads and `Thread.sleep()`

With platform threads:

```java
Thread.sleep(1000);
```

blocks the current platform thread for the duration.

With virtual threads, sleeping a virtual thread does not require permanently occupying a carrier thread for the entire sleep duration.

Conceptually:

```text
Virtual Thread
      ↓
sleep()
      ↓
park / suspend
      ↓
Carrier available
      ↓
Other Virtual Thread executes
```

This makes blocking-style code much more scalable when used with virtual threads.

---

# 21. Virtual Threads and Synchronization

Virtual threads still participate in Java synchronization.

For example:

```java
synchronized void update() {
    // critical section
}
```

or:

```java
synchronized (lock) {
    // critical section
}
```

The existence of virtual threads does **not** eliminate:

* race conditions
* data races
* deadlocks
* starvation
* visibility problems
* atomicity problems

You still need to understand:

```text
Java Memory Model
synchronized
volatile
Lock
Atomic classes
CAS
Happens-before
```

Virtual threads are an execution model, not a replacement for thread safety.

---

# 22. Virtual Threads and Thread Safety

Consider:

```java
class Counter {

    private int count;

    void increment() {
        count++;
    }
}
```

Running this from virtual threads does not make it safe.

```text
Virtual Thread 1 ─┐
Virtual Thread 2 ─┼──> shared counter
Virtual Thread 3 ─┘
```

The same race conditions can occur.

You still need appropriate synchronization:

```java
class Counter {

    private int count;

    synchronized void increment() {
        count++;
    }
}
```

Therefore:

```text
Virtual Threads
      +
Thread Safety
```

are separate concepts.

---

# 23. Pinning

One of the most important advanced concepts is **pinning**.

A virtual thread is normally able to unmount from its carrier when it blocks in supported operations.

However, some situations can prevent this.

A virtual thread can become **pinned** to its carrier thread.

Conceptually:

```text
Normal:

Virtual Thread
      ↓
blocking operation
      ↓
unmount
      ↓
carrier available


Pinned:

Virtual Thread
      ↓
blocking operation
      ↓
cannot unmount
      ↓
carrier remains occupied
```

This can reduce scalability if many virtual threads become pinned.

Modern Java documentation specifically calls out pinned virtual threads as an important consideration when using them.

---

# 24. Common Cause of Pinning

A major historical cause was blocking while executing certain synchronized sections.

Conceptually:

```java
synchronized (lock) {
    blockingOperation();
}
```

The problem is not simply:

> "`synchronized` is bad with virtual threads."

That is an oversimplification.

The real issue is whether execution becomes pinned to the carrier during a blocking operation.

Modern JDK implementations have evolved, so you should always distinguish:

```text
Java language synchronization semantics
```

from:

```text
current JVM implementation behavior
```

when discussing pinning.

---

# 25. Detecting Pinning

For production troubleshooting, JVM observability tools can help identify problematic virtual-thread behavior.

You should investigate:

```text
Long-running virtual threads
        ↓
Carrier thread utilization
        ↓
Pinned virtual threads
        ↓
Blocking operations
```

JDK tooling and thread dumps have also evolved to provide better visibility into virtual threads.

The key debugging question is:

> Are virtual threads actually yielding their carriers when blocked, or are carriers being unnecessarily occupied?

---

# 26. Thread-Local Variables

Virtual threads support thread-local variables.

For example:

```java
ThreadLocal<String> requestId =
        new ThreadLocal<>();

Thread.startVirtualThread(() -> {

    requestId.set("REQ-123");

    System.out.println(requestId.get());

});
```

However, be careful.

If you create extremely large numbers of virtual threads:

```text
1,000,000 Virtual Threads
        ↓
ThreadLocal state
        ↓
Potentially significant memory usage
```

Therefore, ThreadLocal usage should be intentional.

Also distinguish:

```text
ThreadLocal
```

from:

```text
InheritableThreadLocal
```

and understand how context propagation works in your application.

---

# 27. Virtual Threads Are Usually Daemon Threads

Virtual threads are daemon threads.

Therefore, virtual threads do not by themselves prevent the JVM from terminating.

This matters when designing application shutdown behavior.

For example:

```text
Main thread terminates
        ↓
No non-daemon platform threads
        ↓
JVM may terminate
```

Do not assume that an outstanding virtual thread will keep the JVM alive indefinitely.

---

# 28. Virtual Thread Lifecycle

The lifecycle remains conceptually similar to Java threads:

```text
NEW
 │
 │ start()
 ↓
RUNNABLE
 │
 ├── executing
 │
 ├── waiting
 │
 ├── sleeping
 │
 └── blocked
 │
 ↓
TERMINATED
```

But the execution model differs.

For a virtual thread:

```text
RUNNABLE
   ↓
mounted on carrier
   ↓
execute
   ↓
blocking operation
   ↓
unmount
   ↓
waiting
   ↓
becomes runnable
   ↓
mount on carrier
   ↓
continue
```

---

# 29. Virtual Threads and `ThreadLocal`

A common misconception is:

> "Virtual threads should never use ThreadLocal."

That is too strong.

ThreadLocal can still be useful, but its cost model changes.

With platform threads:

```text
Small number of long-lived threads
        ↓
ThreadLocal state
```

With virtual threads:

```text
Potentially millions of short-lived threads
        ↓
ThreadLocal state
```

Therefore:

```text
Number of ThreadLocal instances
×
number of virtual threads
```

can become significant.

Prefer scoped/context-oriented designs where appropriate, especially for data that does not naturally belong to the lifetime of an individual thread.

---

# 30. Virtual Threads and Resource Limits

Virtual threads remove **thread scarcity**, not every resource bottleneck.

Consider:

```text
1,000,000 virtual threads
        ↓
1,000,000 database requests
        ↓
Database connection pool = 100
```

You still have:

```text
1,000,000 tasks
        ↓
100 database connections
        ↓
contention / waiting
```

Therefore, virtual threads do not eliminate:

* database connection limits
* API rate limits
* memory limits
* CPU limits
* file descriptor limits
* downstream service capacity
* network bandwidth
* connection pool limits

The architecture must still apply backpressure and resource limiting.

---

# 31. Virtual Threads and Backpressure

This is a very important production concept.

Bad design:

```text
Incoming requests
        ↓
Unlimited virtual threads
        ↓
Database
```

If the database can only handle:

```text
500 concurrent operations
```

then creating:

```text
100,000 concurrent database operations
```

does not magically improve performance.

Instead, use explicit concurrency limits:

```text
100,000 Virtual Threads
        ↓
Concurrency Limiter
        ↓
500 DB operations
        ↓
Database
```

Possible mechanisms include:

```java
Semaphore
```

or application-level rate/concurrency limiting.

---

# 32. Virtual Threads vs Fixed Thread Pool

## Traditional

```java
ExecutorService executor =
        Executors.newFixedThreadPool(100);
```

Architecture:

```text
Tasks
 ↓
100 Platform Threads
 ↓
OS Threads
```

Advantages:

* explicit worker limit
* useful for controlling concurrency
* familiar model

Disadvantages:

* blocked threads consume worker capacity
* large concurrency requires large pools
* pool sizing becomes important

---

## Virtual Threads

```java
ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor();
```

Architecture:

```text
Tasks
 ↓
Virtual Thread per task
 ↓
JVM scheduler
 ↓
Carrier Threads
```

Advantages:

* very high concurrency
* simple thread-per-task programming model
* excellent for blocking I/O
* reduces need for large platform thread pools

Disadvantages:

* does not increase CPU capacity
* does not remove resource bottlenecks
* pinning can reduce scalability
* careless unbounded concurrency can overload downstream systems

---

# 33. Virtual Threads vs `CompletableFuture`

These solve related but different problems.

### CompletableFuture

Encourages asynchronous composition:

```java
CompletableFuture
    .supplyAsync(...)
    .thenCompose(...)
    .thenApply(...)
```

### Virtual Threads

Allow straightforward blocking-style code:

```java
User user = findUser();

Payment payment = findPayment(user);

return payment;
```

A useful rule of thumb:

```text
Complex asynchronous composition
        ↓
CompletableFuture may be useful


Many concurrent blocking tasks
        ↓
Virtual threads are often a strong fit
```

They can also be combined.

---

# 34. Virtual Threads Do Not Replace Executors

Virtual threads do not mean:

> "Executors are obsolete."

Executors are still useful.

For example:

```java
try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    executor.submit(task1);
    executor.submit(task2);
}
```

The executor provides task lifecycle and resource-management semantics while virtual threads provide lightweight execution units.

---

# 35. When Should You Use Virtual Threads?

Virtual threads are particularly attractive when:

```text
✓ High concurrency
✓ Blocking I/O
✓ HTTP clients
✓ Database calls
✓ Network services
✓ Request-per-task architecture
✓ Simple synchronous programming model
✓ Many concurrent waiting tasks
```

Example:

```text
HTTP Request
      ↓
Virtual Thread
      ↓
Database
      ↓
Virtual Thread waits
      ↓
External API
      ↓
Response
```

---

# 36. When Should You Be Careful?

Be careful when:

```text
✗ CPU-bound workloads
✗ Unlimited task creation
✗ Heavy ThreadLocal usage
✗ Blocking inside problematic synchronized sections
✗ Scarce downstream resources
✗ Existing libraries with poor virtual-thread behavior
✗ Native/blocking operations that prevent efficient unmounting
```

The important principle is:

> Virtual threads improve the efficiency of concurrency; they do not remove the need for capacity planning.

---

# 37. Common Misconceptions

## Misconception 1

> Virtual threads are faster than platform threads.

Not necessarily.

They primarily improve **scalability and resource efficiency for high-concurrency workloads**.

---

## Misconception 2

> Virtual threads create one OS thread per virtual thread.

False.

Many virtual threads can execute over a smaller number of platform/carrier threads.

---

## Misconception 3

> Virtual threads solve race conditions.

False.

They are still threads accessing shared state.

---

## Misconception 4

> Virtual threads make CPU-bound applications faster.

False.

CPU capacity is still constrained by available CPU cores.

---

## Misconception 5

> You should create a huge virtual-thread pool.

Usually unnecessary.

Virtual threads are designed around a thread-per-task model rather than treating them like scarce platform worker threads.

---

## Misconception 6

> Virtual threads eliminate backpressure.

False.

They make thread capacity much less scarce, but downstream resources remain bounded.

---

## Misconception 7

> `synchronized` can never be used with virtual threads.

False.

`synchronized` remains valid. The concern is specific blocking/pinning behavior and the resulting impact on carrier utilization.

---

# 38. Production Mental Model

A good production mental model is:

```text
                    Incoming Requests
                           │
                           ↓
                  Virtual Thread / Task
                           │
             ┌─────────────┼─────────────┐
             ↓             ↓             ↓
          Database       HTTP          Cache
             │             │
             ↓             ↓
         Blocking       Blocking
             │             │
             └──────┬──────┘
                    ↓
            Virtual Thread waits
                    │
                    ↓
          Carrier can execute
          another virtual thread
                    │
                    ↓
                Response
```

But:

```text
Virtual Threads
      ↓
do NOT remove
      ↓
CPU limits
DB limits
API limits
Memory limits
Network limits
Connection pool limits
```

---

# 39. Important APIs

### Creating a virtual thread

```java
Thread.startVirtualThread(task);
```

### Using the builder

```java
Thread.ofVirtual()
        .name("worker")
        .start(task);
```

### Creating a factory

```java
ThreadFactory factory =
        Thread.ofVirtual().factory();
```

### Virtual-thread executor

```java
ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor();
```

### Checking whether current thread is virtual

```java
Thread.currentThread().isVirtual();
```

These APIs are part of the Java 21+ virtual-thread API.

---

# 40. Example: Traditional vs Virtual Thread

## Platform Thread

```java
ExecutorService executor =
        Executors.newFixedThreadPool(100);

try (executor) {

    for (int i = 0; i < 10_000; i++) {

        executor.submit(() -> {
            callExternalService();
        });
    }
}
```

Concurrency is constrained by the worker pool.

---

## Virtual Threads

```java
ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor();

try (executor) {

    for (int i = 0; i < 10_000; i++) {

        executor.submit(() -> {
            callExternalService();
        });
    }
}
```

The application can create a virtual thread per task without requiring 10,000 platform threads.

---

# 41. Virtual Threads and Structured Concurrency

Virtual threads work well with structured concurrency concepts.

For example:

```text
Request
  │
  ├── Task A
  │
  ├── Task B
  │
  └── Task C
```

Each task can execute concurrently and the application can coordinate their lifecycle.

Structured concurrency is covered separately in:

```text
14-Virtual-Threads/
└── 05-Structured-Concurrency.md
```

Do not treat structured concurrency as identical to virtual threads.

They solve different problems:

```text
Virtual Threads
    ↓
Efficient concurrency primitives


Structured Concurrency
    ↓
Structured task lifetime and coordination
```

---

# 42. Interview Questions

## Basic

### Q1. What are virtual threads?

Virtual threads are lightweight Java threads scheduled by the JVM rather than directly mapped one-to-one to OS threads.

### Q2. When were virtual threads introduced?

They became a permanent feature in Java 21 through JEP 444.

### Q3. What problem do they solve?

They make high-concurrency, thread-per-task programming practical, particularly for workloads dominated by blocking I/O.

### Q4. Are virtual threads OS threads?

No.

### Q5. Are virtual threads still instances of `Thread`?

Yes.

---

# 43. SDE2-Level Interview Questions

### Q1. How do virtual threads differ from platform threads?

Discuss:

```text
Platform Thread
→ OS-backed

Virtual Thread
→ JVM scheduled
→ runs on carrier/platform threads
→ lightweight
```

### Q2. Why are virtual threads good for I/O-bound workloads?

Because blocking a virtual thread can allow its carrier to execute other virtual threads, improving utilization.

### Q3. Why shouldn't we use a fixed thread pool with virtual threads?

Because platform threads are no longer the scarce execution resource that the pool was designed to limit. If concurrency must be limited, limit the actual scarce resource or use explicit concurrency controls.

### Q4. Do virtual threads improve CPU-bound workloads?

No. CPU capacity is still limited by available processor resources.

### Q5. What is pinning?

Pinning occurs when a virtual thread cannot efficiently unmount from its carrier during a blocking operation, causing the carrier to remain occupied.

### Q6. Can virtual threads have race conditions?

Yes.

### Q7. Can virtual threads use `synchronized`?

Yes.

---

# 44. SDE3-Level Questions

You should eventually be able to discuss:

```text
1. JVM scheduling of virtual threads
2. Carrier threads
3. Mount / unmount
4. Blocking I/O
5. Pinning
6. Scheduler behavior
7. ThreadLocal implications
8. Resource limiting
9. Backpressure
10. Connection pools
11. CPU-bound workloads
12. Virtual-thread observability
13. Migration from platform threads
14. Interaction with existing libraries
15. Virtual threads vs reactive programming
16. Virtual threads vs CompletableFuture
17. Virtual threads vs ForkJoinPool
18. Structured concurrency
19. Production adoption strategy
20. Failure modes
```

---

# 45. Key Takeaways

```text
1. Virtual threads became permanent in Java 21.

2. A virtual thread is still a java.lang.Thread.

3. Virtual threads are scheduled by the JVM.

4. They execute on carrier/platform threads.

5. Many virtual threads can share a much smaller number
   of platform threads.

6. Their biggest benefit is high concurrency,
   especially for blocking I/O.

7. They do not increase CPU capacity.

8. They do not eliminate race conditions or synchronization.

9. They do not eliminate database, network, memory,
   or downstream service limits.

10. Explicit backpressure and resource limiting are still
    required in production systems.

11. Pinning is an important advanced consideration.

12. Virtual threads generally favor a thread-per-task model.

13. CompletableFuture and virtual threads solve different
    problems and can coexist.

14. Virtual threads are a concurrency scalability mechanism,
    not a replacement for the Java Memory Model.
```

---

# 46. Mental Model to Remember

The most important diagram from this chapter:

```text
                         APPLICATION
                              │
                              ↓
                    Many Virtual Threads
                              │
             ┌────────────────┼────────────────┐
             ↓                ↓                ↓
          VT-001            VT-002           VT-003
             │                │                │
             └────────────────┼────────────────┘
                              ↓
                       JVM Scheduler
                              │
                    ┌─────────┴─────────┐
                    ↓                   ↓
              Carrier Thread 1    Carrier Thread 2
                    │                   │
                    ↓                   ↓
                OS Thread           OS Thread
                    │                   │
                    └─────────┬─────────┘
                              ↓
                             CPU
```

And during blocking I/O:

```text
Virtual Thread
      │
      ↓
Blocking I/O
      │
      ↓
Virtual Thread can become unmounted
      │
      ↓
Carrier Thread becomes available
      │
      ↓
Another Virtual Thread executes
      │
      ↓
I/O completes
      │
      ↓
Original Virtual Thread becomes runnable
      │
      ↓
Runs again on an available carrier
```

> **Core principle:** Virtual threads make **waiting cheap**, not **computation free**.

---

## Related Notes

```text
03-Multithreading/
│
├── 07-Executor-Framework/
│   ├── ThreadPoolExecutor.md
│   └── Thread-Pool-Internals.md
│
├── 11-Java-Memory-Model/
│   ├── Java-Memory-Model.md
│   └── Happens-Before.md
│
├── 13-JVM-OS-and-CPU-Internals/
│   ├── Java-Threads-and-OS-Threads.md
│   └── JVM-Thread-Internals.md
│
└── 14-Virtual-Threads/
    ├── 01-Virtual-Threads.md              ← This file
    ├── 02-Platform-vs-Virtual-Threads.md
    ├── 03-Virtual-Thread-Internals.md
    ├── 04-Virtual-Thread-Pitfalls.md
    └── 05-Structured-Concurrency.md
```

**Next logical file:** `02-Platform-vs-Virtual-Threads.md` — this should go significantly deeper into the architectural and JVM-level differences rather than repeating the introductory comparison above.

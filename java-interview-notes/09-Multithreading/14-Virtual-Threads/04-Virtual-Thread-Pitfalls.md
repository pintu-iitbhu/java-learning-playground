# Virtual Thread Pitfalls

> **Java Version:** Java 21+
> **Recommended Baseline:** Java 24+ for modern virtual-thread behavior
> **Difficulty:** Advanced
> **Purpose:** Production pitfalls, design mistakes, performance traps, debugging, and migration guidance
> **Related Topics:** Virtual Thread Internals, Thread Pools, Backpressure, ThreadLocal, JMM, Blocking I/O, Structured Concurrency

---

# 1. Introduction

Virtual threads make it possible to represent very large numbers of concurrent tasks as Java threads.

That does **not** mean:

```text
Virtual Threads
      ↓
Unlimited Concurrency
      ↓
Unlimited Performance
```

The correct model is:

```text
Virtual Threads
      ↓
Cheap concurrency
      ↓
Better utilization of platform threads
      ↓
Higher scalability for waiting workloads
```

But the application is still constrained by:

```text
CPU
Memory
Database connections
Network connections
Downstream services
Rate limits
File descriptors
Locks
Native code
Application resources
```

Oracle's current guidance emphasizes that virtual threads are designed primarily for high-throughput workloads with many tasks that spend substantial time waiting, especially on I/O. They improve **scale**, not the execution speed of individual operations.

---

# 2. The Biggest Mental Trap

The most dangerous misconception is:

> "Virtual threads are cheap, therefore I can create unlimited concurrency."

Incorrect.

Consider:

```text
1,000,000 Requests
        ↓
1,000,000 Virtual Threads
        ↓
Database
        ↓
Database overload
```

Virtual threads remove the scarcity of platform threads.

They do **not** remove the scarcity of:

```text
Database connections
CPU
Memory
Network bandwidth
Downstream capacity
```

Therefore:

```text
Cheap threads
    ≠
Cheap everything
```

---

# 3. Pitfall: Treating Virtual Threads Like Platform Threads

One of the most common mistakes is carrying platform-thread design patterns directly into virtual-thread applications.

Traditional model:

```text
Tasks
  ↓
Fixed Thread Pool
  ↓
Limited Platform Threads
```

Virtual-thread model:

```text
Tasks
  ↓
One Virtual Thread per Task
  ↓
JVM Scheduler
  ↓
Carrier Threads
```

The fundamental programming model changes.

Oracle explicitly recommends representing application tasks as virtual threads rather than pooling virtual threads.

---

# 4. Pitfall: Pooling Virtual Threads

Avoid:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(100);
```

and then creating virtual threads inside the pool merely to make a virtual-thread pool.

For example, this is conceptually wrong:

```java
ExecutorService pool =
        Executors.newFixedThreadPool(100);

pool.submit(() -> {
    Thread.startVirtualThread(task);
});
```

The platform pool becomes an unnecessary bottleneck.

Instead:

```java
try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    executor.submit(task);
}
```

The executor creates a new virtual thread for each submitted task.

---

# 5. Why Pooling Virtual Threads Is Usually Wrong

Platform threads are expensive:

```text
Platform Thread
      ↓
Scarce resource
      ↓
Pool and reuse
```

Virtual threads are designed to be plentiful:

```text
Virtual Thread
      ↓
Represents a task
      ↓
Task completes
      ↓
Thread terminates
```

Therefore:

```text
Platform Thread Pool
→ resource management

Virtual Thread
→ task representation
```

This is a major conceptual shift.

---

# 6. Pitfall: Using Thread Pools to Implement Backpressure

Suppose an external service supports only:

```text
10 concurrent requests
```

A traditional design might use:

```java
ExecutorService pool =
        Executors.newFixedThreadPool(10);
```

This works, but the thread pool is doing two jobs:

```text
1. Providing workers
2. Limiting concurrency
```

With virtual threads, separate these responsibilities.

Use:

```java
Semaphore semaphore =
        new Semaphore(10);
```

Then:

```java
semaphore.acquire();

try {
    callExternalService();
} finally {
    semaphore.release();
}
```

Now:

```text
Virtual Threads
      ↓
Semaphore
      ↓
10 concurrent operations
      ↓
External Service
```

Oracle specifically recommends semaphores when concurrency needs to be limited for a scarce resource.

---

# 7. Pitfall: Confusing Thread Limits with Resource Limits

This distinction is critical.

Suppose:

```text
CPU = 8 cores
DB pool = 100 connections
External API = 20 concurrent requests
```

You might have:

```text
100,000 Virtual Threads
```

That is not automatically a problem.

The real limits are:

```text
CPU → 8
Database → 100
External API → 20
```

Therefore:

```text
Thread concurrency
        ≠
Resource concurrency
```

Design resource-specific limits.

---

# 8. Pitfall: Overloading the Database

Consider:

```java
try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    for (int i = 0; i < 100_000; i++) {
        executor.submit(() -> {
            database.query();
        });
    }
}
```

This may create a huge number of concurrent database tasks.

If the database can only process:

```text
500 concurrent queries
```

then the application may create unnecessary pressure.

Potential consequences:

```text
Connection pool exhaustion
        ↓
Database queue growth
        ↓
Higher latency
        ↓
Timeouts
        ↓
Retries
        ↓
More load
        ↓
Cascading failure
```

Virtual threads can make this failure happen more easily because thread creation is no longer the bottleneck.

---

# 9. Pitfall: Ignoring Connection Pools

A database connection pool itself often provides a natural concurrency limit.

For example:

```text
10,000 Virtual Threads
        ↓
DB Connection Pool
        ↓
100 Connections
        ↓
Database
```

Only 100 operations can hold connections simultaneously.

Oracle notes that database connection pools themselves can act as the concurrency limiter, so an additional semaphore may be unnecessary if the pool already enforces the desired limit.

Do not blindly add:

```text
Connection Pool
+
Semaphore
+
Thread Pool
```

without understanding what each layer is limiting.

---

# 10. Pitfall: Accidental Unbounded Concurrency

Virtual threads make this code look harmless:

```java
for (Request request : requests) {
    Thread.startVirtualThread(() -> process(request));
}
```

But if:

```text
requests = 10,000,000
```

you may create an enormous amount of application state.

The problem isn't necessarily the threads themselves.

Each task may hold:

```text
Request object
Response object
Buffers
Database state
HTTP client state
ThreadLocal state
Stack state
Logging context
```

Therefore:

```text
10 million virtual threads
×
application state
=
potentially huge memory consumption
```

---

# 11. Pitfall: Virtual Threads Do Not Solve Memory Pressure

Virtual threads are lightweight, but not free.

Memory can be consumed by:

```text
Thread objects
Stack chunks
ThreadLocal values
Request objects
Buffers
Exceptions
Futures
Application objects
Database objects
```

Therefore:

```text
Virtual Threads
      ↓
Lower thread overhead
      ≠
Lower total application memory automatically
```

---

# 12. Pitfall: Holding Large Objects Across Blocking Calls

Consider:

```java
void process() {

    byte[] hugePayload =
            loadHugePayload();

    callExternalService();

    process(hugePayload);
}
```

If:

```text
callExternalService()
```

takes 30 seconds, the virtual thread may remain alive with:

```text
hugePayload
```

reachable.

If thousands of such tasks exist:

```text
10,000 tasks
×
10 MB payload
=
~100 GB logical payload retention
```

The exact memory behavior depends on object reachability and runtime details, but the design risk is real.

Virtual threads make concurrency cheap enough that **application-state retention becomes a more important bottleneck**.

---

# 13. Pitfall: Heavy ThreadLocal Usage

Virtual threads support:

```java
ThreadLocal<T>
```

but the scaling characteristics are different.

With platform threads:

```text
100 Platform Threads
×
ThreadLocal object
```

With virtual threads:

```text
100,000 Virtual Threads
×
ThreadLocal object
```

or potentially millions.

Oracle explicitly warns that thread-local usage deserves careful consideration because a JVM can support very large numbers of virtual threads.

---

# 14. Pitfall: Using ThreadLocal as an Expensive Object Cache

This is particularly dangerous.

Traditional pattern:

```java
static final ThreadLocal<SomeExpensiveObject> CACHE =
        ThreadLocal.withInitial(SomeExpensiveObject::new);
```

With a platform-thread pool:

```text
100 Platform Threads
        ↓
~100 cached objects
```

With virtual threads:

```text
100,000 Virtual Threads
        ↓
potentially 100,000 objects
```

The optimization can become a memory problem.

Oracle specifically warns against using thread-local variables to cache expensive reusable objects when switching to virtual threads.

---

# 15. Better Alternative: Shared Immutable Objects

Instead of:

```java
ThreadLocal<Formatter>
```

prefer an immutable shared object where possible.

For example:

```java
private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ISO_INSTANT;
```

Then:

```java
String result =
        FORMATTER.format(timestamp);
```

Because:

```text
Immutable
+
Thread-safe
=
Can be shared
```

Oracle specifically uses `DateTimeFormatter` as an example of replacing a thread-local cached formatter with a shared immutable formatter.

---

# 16. Pitfall: ThreadLocal Context Leakage

Thread-local state can contain:

```text
Request ID
User ID
Security context
Transaction information
Database state
```

With platform-thread pools, forgetting to clean ThreadLocal values can cause state to leak between unrelated tasks.

With virtual threads, each task typically gets its own virtual thread, so that particular pooled-thread reuse problem is reduced.

But ThreadLocal still has a cost:

```text
One ThreadLocal
×
Many Virtual Threads
=
Potentially large memory footprint
```

Also, ThreadLocal is mutable and has lifecycle considerations. Oracle recommends considering scoped values for suitable context-propagation use cases.

---

# 17. Pitfall: Assuming Virtual Threads Are Faster

Incorrect:

> "Virtual threads execute code faster."

Correct:

> Virtual threads are primarily a scalability mechanism, not a speed optimization.

For example:

```text
Database call = 100 ms
```

does not become:

```text
Database call = 10 ms
```

because you switched to virtual threads.

Instead:

```text
Before:
100 blocked platform threads

After:
many blocked virtual threads
+
small number of carriers
```

The benefit is improved concurrency and throughput.

Oracle explicitly describes virtual threads as providing scale rather than speed.

---

# 18. Pitfall: Using Virtual Threads for CPU-Bound Work

Example:

```java
Thread.startVirtualThread(() -> {

    while (true) {
        performExpensiveCalculation();
    }

});
```

This is not where virtual threads provide their primary advantage.

If:

```text
CPU = 8 cores
```

then:

```text
100,000 CPU-bound virtual threads
```

do not provide:

```text
100,000 CPUs
```

Instead, they compete for limited CPU capacity.

---

# 19. CPU-Bound Work Can Starve I/O Tasks

Consider:

```text
8 CPU cores
```

and many CPU-intensive virtual threads:

```text
VT1 → CPU
VT2 → CPU
VT3 → CPU
...
```

Now another virtual thread needs to process a request.

Even though virtual threads are cheap:

```text
CPU
 ↓
fully saturated
 ↓
higher scheduling latency
```

Therefore, CPU-bound work may need a separate bounded executor.

Example:

```java
ExecutorService cpuExecutor =
        Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );
```

The exact pool size should be benchmarked based on workload.

---

# 20. Pitfall: Mixing Async and Virtual-Thread Models Blindly

Suppose your code is already:

```text
CompletableFuture
+
Reactive API
+
Async callbacks
+
Virtual Threads
```

You may end up with multiple concurrency models layered together.

For example:

```text
Request
 ↓
Virtual Thread
 ↓
CompletableFuture
 ↓
Async Executor
 ↓
Reactive Pipeline
 ↓
Another Executor
```

This makes:

```text
Thread ownership
Context propagation
Exception handling
Cancellation
Observability
```

more complicated.

Oracle recommends straightforward synchronous code using blocking I/O when adopting virtual threads and warns that mixing synchronous blocking code with asynchronous frameworks may reduce the benefit.

---

# 21. Pitfall: Keeping an Unnecessary Async Abstraction

Suppose you have:

```java
CompletableFuture<User> user =
        findUserAsync();

return user.thenCompose(
        u -> findPaymentAsync(u.id())
);
```

If the entire application can naturally use virtual threads, the equivalent synchronous code may be simpler:

```java
User user = findUser();

Payment payment =
        findPayment(user.id());

return payment;
```

This can improve:

```text
Readability
Debugging
Stack traces
Observability
Exception handling
```

Virtual threads are particularly valuable when they let you return to straightforward synchronous code.

---

# 22. Pitfall: Assuming Every Blocking API Is Virtual-Thread Friendly

This is a subtle but important issue.

Do not assume:

```text
"Blocking API"
=
"Carrier is always released"
```

The JVM and JDK can integrate many blocking operations with virtual-thread scheduling, but native and foreign-function calls can still pin virtual threads. Oracle's current documentation identifies native methods and foreign functions as important pinning cases.

Therefore, evaluate:

```text
Database driver
HTTP client
Native library
JDBC implementation
JNI code
FFM calls
Third-party SDK
```

before migration.

---

# 23. Pitfall: Native Libraries

Suppose:

```java
native void process();
```

is called from a virtual thread.

The native call may require the carrier thread to remain attached.

Conceptually:

```text
Virtual Thread
      ↓
Native Function
      ↓
Carrier retained
      ↓
Potential pinning
```

If the native operation blocks for a long time:

```text
Long native blocking
        ↓
Carrier occupied
        ↓
Reduced scheduler capacity
```

Review native integrations carefully.

---

# 24. Pitfall: Ignoring Pinning

Pinning does not make the program incorrect.

The problem is:

```text
Frequent
+
Long-lived
+
Pinned
```

which can reduce scalability.

Current Oracle documentation identifies native and foreign-function execution as the primary pinning concern in modern Java.

---

# 25. Important Java Version Difference

Older Java 21-era documentation warned about:

```java
synchronized (...) {
    blockingOperation();
}
```

causing virtual-thread pinning.

That changed with **Java 24 / JEP 491**.

Modern Java changed monitor implementation so that blocking while inside `synchronized` no longer causes the old class of virtual-thread pinning.

Therefore:

```text
Java 21–23
    ↓
synchronized + blocking
    ↓
old pinning concern


Java 24+
    ↓
synchronized
    ↓
old pinning problem removed
```

But:

```text
native / foreign-function calls
```

can still pin.

This distinction should be remembered when reading older blog posts or interview material.

---

# 26. Pitfall: Replacing Every `synchronized` with `ReentrantLock`

This was a common recommendation in early virtual-thread discussions.

Do **not** blindly do:

```text
synchronized
    ↓
replace everything
    ↓
ReentrantLock
```

for modern Java.

Java 24's JEP 491 addressed the old `synchronized` pinning behavior.

Use:

```text
synchronized
```

when it is the clearest synchronization mechanism.

Use:

```text
ReentrantLock
```

when you actually need its additional semantics, such as:

```text
tryLock()
interruptible lock acquisition
fairness
multiple Conditions
```

---

# 27. Pitfall: Holding Locks During I/O

Even though modern `synchronized` no longer has the old pinning problem, this remains a poor concurrency pattern:

```java
synchronized (lock) {

    callDatabase();

}
```

Why?

Because the lock remains held during the entire database call.

Other threads may wait:

```text
Thread A
 ↓
Acquire lock
 ↓
Database call
 ↓
WAIT 500ms
 ↓
Release lock

Thread B
 ↓
waiting for lock
```

Better:

```java
Data data;

synchronized (lock) {
    data = prepareData();
}

callDatabase(data);
```

Keep critical sections small.

This is a general concurrency principle, not merely a virtual-thread rule.

---

# 28. Pitfall: Forgetting Backpressure

A virtual-thread application can easily become:

```text
Request
 ↓
Virtual Thread
 ↓
External API
 ↓
100,000 concurrent requests
```

If the API supports:

```text
500 concurrent requests
```

you can overload it.

Implement:

```text
Rate Limiting
+
Concurrency Limiting
+
Timeouts
+
Retries with Backoff
```

as appropriate.

---

# 29. Pitfall: Unlimited Fan-Out

Consider:

```java
for (Service service : services) {
    executor.submit(() -> service.call());
}
```

If:

```text
services = 100,000
```

you have huge fan-out.

Virtual threads make creating the tasks easy.

But:

```text
Fan-out
×
Downstream calls
×
Retries
```

can create an enormous load amplification effect.

---

# 30. Fan-Out Multiplication

Imagine:

```text
1,000 incoming requests
```

Each performs:

```text
20 downstream calls
```

Then:

```text
1,000 × 20
=
20,000 downstream operations
```

If each downstream operation retries three times:

```text
20,000 × 3
=
60,000 attempts
```

Virtual threads do not protect the system from this amplification.

---

# 31. Pitfall: Aggressive Retries

Virtual threads can make retries cheap from the perspective of thread creation.

That can be dangerous.

Bad:

```text
Request
 ↓
API fails
 ↓
Retry immediately
 ↓
Retry
 ↓
Retry
```

With many virtual threads:

```text
10,000 failures
 ↓
30,000 retries
 ↓
Downstream overload
```

Use:

```text
Exponential Backoff
+
Jitter
+
Maximum Attempts
+
Timeout
+
Circuit Breaking
```

when appropriate.

---

# 32. Pitfall: Missing Timeouts

A virtual thread can remain blocked for a very long time.

For example:

```java
callExternalService();
```

If the external system hangs:

```text
Virtual Thread
      ↓
Waiting
      ↓
10 minutes
```

Even though the carrier may be free, the virtual thread still retains:

```text
request state
ThreadLocal state
objects
stack state
```

Thousands of such tasks can consume significant memory.

Always configure appropriate:

```text
Connection timeout
Read timeout
Request timeout
Database timeout
Deadline
```

---

# 33. Pitfall: Treating Cheap Waiting as Free Waiting

This is subtle.

Suppose:

```text
1,000,000 virtual threads
```

are waiting for:

```text
a 10-minute timeout
```

They may not consume one million OS threads, but they still represent one million application tasks.

That means:

```text
Scheduler state
Thread objects
Stack state
Request objects
Timers
Context
```

still exist.

Therefore:

```text
Cheap waiting
≠
Free waiting
```

---

# 34. Pitfall: Poor Cancellation

Suppose a client disconnects:

```text
Client
 ↓
Request
 ↓
Virtual Thread
 ↓
Database
 ↓
External API
```

If the request is cancelled but downstream work continues:

```text
Client gone
    ↓
Virtual Thread still running
    ↓
Database work
    ↓
External API work
```

you waste resources.

Design cancellation propagation carefully.

---

# 35. Pitfall: Ignoring Interruption

Virtual threads still use:

```java
Thread.interrupt();
```

and:

```java
InterruptedException
```

Do not swallow interruption:

```java
catch (InterruptedException e) {
    // ignore
}
```

Prefer:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    throw new RuntimeException(e);
}
```

or propagate the interruption appropriately.

Virtual threads do not change the importance of correct interruption handling.

---

# 36. Pitfall: Assuming Virtual Threads Remove Deadlocks

They don't.

This remains dangerous:

```text
Thread A
    ↓
Lock A
    ↓
Lock B


Thread B
    ↓
Lock B
    ↓
Lock A
```

The same deadlock can occur with:

```text
Platform Threads
```

or:

```text
Virtual Threads
```

Virtual threads change the scheduling/resource model, not the Java Memory Model.

---

# 37. Pitfall: Assuming Virtual Threads Remove Race Conditions

This remains unsafe:

```java
counter++;
```

Multiple virtual threads can execute:

```text
read
 ↓
increment
 ↓
write
```

concurrently.

You still need:

```text
AtomicInteger
synchronized
Lock
CAS
immutable state
message passing
```

where appropriate.

---

# 38. Pitfall: Shared Mutable State

Virtual threads make it easier to run many tasks concurrently.

Therefore, shared mutable state can become even more heavily accessed.

Example:

```java
class Statistics {
    long count;
}
```

with:

```text
100,000 Virtual Threads
        ↓
statistics.count++
```

is still unsafe.

The correct synchronization strategy remains necessary.

---

# 39. Pitfall: Poor Lock Granularity

Bad:

```java
synchronized (globalLock) {

    performDatabaseCall();

    performHttpCall();

    performCalculation();

}
```

Everything is serialized.

Better:

```text
Lock only shared mutable state
        ↓
Release lock
        ↓
Perform independent I/O
```

Virtual threads increase concurrency potential, so unnecessarily broad locks can become a major bottleneck.

---

# 40. Pitfall: Blocking Inside Critical Sections

Even if pinning is no longer the old `synchronized` problem in Java 24+, holding a lock across blocking I/O can still destroy concurrency.

Example:

```text
100,000 Virtual Threads
        ↓
1 shared lock
        ↓
database call
```

Only one may progress through the critical section.

Therefore:

```text
Virtual Threads
+
Large critical section
=
poor scalability
```

---

# 41. Pitfall: Assuming Carrier Count Should Equal Virtual Thread Count

Incorrect.

Suppose:

```text
100,000 Virtual Threads
```

You do **not** need:

```text
100,000 Carrier Threads
```

The entire purpose is:

```text
Many virtual threads
        ↓
Small number of carriers
```

Carrier parallelism is primarily about runnable execution capacity.

---

# 42. Pitfall: Manually Increasing Scheduler Parallelism

You may discover JVM options such as:

```text
jdk.virtualThreadScheduler.parallelism
```

and:

```text
jdk.virtualThreadScheduler.maxPoolSize
```

Do not immediately increase them.

If:

```text
CPU = 8 cores
```

and you arbitrarily increase carrier parallelism to:

```text
500
```

you may create:

```text
Excessive CPU contention
+
context switching
+
scheduling overhead
```

The scheduler is not a magic performance knob.

Benchmark before changing advanced JVM settings.

---

# 43. Pitfall: CPU Oversubscription

Suppose:

```text
8 CPU cores
```

and:

```text
500 CPU-bound carrier threads
```

The OS must schedule many runnable threads over only eight cores.

Potential consequences:

```text
Context switching
Cache disruption
CPU contention
Higher latency
Lower efficiency
```

Virtual threads do not eliminate CPU scheduling costs.

---

# 44. Pitfall: Ignoring Cache and CPU Effects

Virtual threads operate at a higher abstraction level, but the CPU still has:

```text
L1 cache
L2 cache
L3 cache
Cache lines
Cache coherence
Memory barriers
```

Large numbers of concurrent tasks can still cause:

```text
Cache misses
Contention
False sharing
Memory traffic
```

Virtual threads do not make CPU architecture irrelevant.

---

# 45. Pitfall: Excessive Logging

With:

```text
1,000,000 concurrent virtual threads
```

logging from every task can create massive contention.

Example:

```java
logger.info("Starting task {}", taskId);
logger.info("Calling database");
logger.info("Calling API");
logger.info("Finished task");
```

At high concurrency:

```text
Virtual Threads
      ↓
Millions of log events
      ↓
Logging pipeline
      ↓
I/O bottleneck
```

Use appropriate log levels, sampling, structured logging, and correlation IDs.

---

# 46. Pitfall: Assuming Thread Dumps Look Exactly Like Platform-Thread Dumps

Virtual threads have dedicated observability support.

You can use:

```bash
jcmd <PID> Thread.dump_to_file -format=text <file>
```

or:

```bash
jcmd <PID> Thread.dump_to_file -format=json <file>
```

Oracle documents these formats for observing virtual threads.

The JSON format can be useful for tools that consume structured thread information.

---

# 47. Pitfall: Ignoring JFR

Java Flight Recorder provides useful virtual-thread events, including:

```text
jdk.VirtualThreadStart
jdk.VirtualThreadEnd
jdk.VirtualThreadPinned
jdk.VirtualThreadSubmitFailed
```

These can help identify:

```text
Thread creation
Thread termination
Pinning
Scheduling/resource failures
```

Oracle documents these events as part of virtual-thread observability.

---

# 48. Pitfall: Looking Only at CPU Utilization

Suppose:

```text
CPU = 20%
```

and:

```text
Request latency = 5 seconds
```

You might think:

> "The system has plenty of CPU."

But the real bottleneck may be:

```text
Database
External API
Connection pool
Network
Lock contention
```

Virtual-thread applications can spend much of their time waiting.

Therefore, monitor:

```text
CPU
Memory
Virtual-thread count
Carrier utilization
DB pool utilization
HTTP connection pools
Latency
Timeouts
Queue depth
Downstream errors
```

---

# 49. Pitfall: Measuring Only Latency

Virtual threads generally improve:

```text
Throughput
Concurrency
Resource utilization
```

not necessarily:

```text
Individual request latency
```

If an external API takes:

```text
500 ms
```

virtual threads do not make the API respond in:

```text
50 ms
```

They allow the application to handle more concurrent requests while those requests are waiting.

---

# 50. Pitfall: Bad Benchmarking

Do not compare:

```text
100 platform threads
```

against:

```text
100 virtual threads
```

and conclude virtual threads are better.

The advantage appears when you model the actual workload:

```text
Thousands / millions of concurrent tasks
+
Substantial blocking / waiting
```

A useful benchmark should measure:

```text
Throughput
Latency distribution
CPU
Memory
GC
Thread count
Carrier utilization
Database utilization
Network utilization
```

---

# 51. Pitfall: Benchmarking Only Synthetic Work

This:

```java
for (...) {
    Thread.sleep(10);
}
```

can demonstrate scalability.

But production systems also have:

```text
Database
Network
Serialization
TLS
Connection pools
Logging
Retries
Timeouts
GC
Locks
```

A realistic benchmark should reproduce the actual bottleneck.

---

# 52. Pitfall: Migrating Without Library Analysis

Before migrating:

```text
Platform Threads
      ↓
Virtual Threads
```

review:

```text
JDBC driver
HTTP client
RPC framework
Messaging client
Native libraries
Observability agents
Security libraries
ThreadLocal-based libraries
Third-party SDKs
```

Look for:

```text
Thread affinity
ThreadLocal caching
Native calls
Blocking behavior
Unbounded queues
Thread pools
```

---

# 53. Pitfall: Hidden Thread Pools

A library may internally create:

```text
ExecutorService
ThreadPoolExecutor
ForkJoinPool
ScheduledExecutorService
```

You may think:

```text
Application
 ↓
Virtual Threads
```

but actually have:

```text
Virtual Thread
 ↓
Library
 ↓
Platform Thread Pool
 ↓
Blocking
```

The hidden pool may become the real bottleneck.

Always understand the execution model of critical libraries.

---

# 54. Pitfall: Thread Pool Inside a Virtual Thread

Example:

```java
Thread.startVirtualThread(() -> {

    platformThreadPool.submit(() -> {
        blockingOperation();
    });

});
```

Now:

```text
Virtual Thread
      ↓
Platform Thread Pool
      ↓
Blocking operation
```

The application has reintroduced the scarce platform-thread resource.

This may be necessary in some cases, but should be intentional.

---

# 55. Pitfall: Using Virtual Threads Everywhere

Virtual threads are not a universal replacement.

Use platform threads where you have:

```text
CPU-heavy computation
Dedicated thread requirements
Native integrations
Specialized thread-affinity requirements
```

Use virtual threads for:

```text
High-concurrency
Blocking I/O
Thread-per-task workloads
```

A production application can use both.

---

# 56. Pitfall: Ignoring Structured Concurrency

Suppose one request creates:

```text
VT1
VT2
VT3
VT4
```

and they represent subtasks.

If their lifecycle is not properly structured:

```text
Request ends
    ↓
Some child task still running
    ↓
Resource leak
```

Structured concurrency provides a better way to model:

```text
Parent task
   ├── Child A
   ├── Child B
   └── Child C
```

with explicit lifecycle and cancellation relationships.

This topic is covered separately in:

```text
14-Virtual-Threads/
└── 05-Structured-Concurrency.md
```

---

# 57. Pitfall: Leaking Virtual Threads

A virtual thread is cheap enough that creating one is easy.

But a task that never terminates is still a problem.

Example:

```java
Thread.startVirtualThread(() -> {

    while (true) {
        doSomething();
    }

});
```

Potential result:

```text
Virtual Thread
      ↓
Never terminates
      ↓
State remains reachable
      ↓
Resource leak
```

Virtual threads reduce creation cost.

They do not eliminate lifecycle bugs.

---

# 58. Pitfall: Resource Leaks

A virtual thread can hold:

```text
Socket
Database Connection
File
Lock
Memory Buffer
Transaction
```

If the task fails to release the resource:

```text
Virtual Thread
      ↓
Resource acquired
      ↓
Exception
      ↓
Resource never released
```

Use:

```java
try-with-resources
```

and:

```java
finally
```

appropriately.

---

# 59. Pitfall: Holding Database Connections Too Long

Bad:

```java
Connection connection = dataSource.getConnection();

doLongComputation();

callDatabase(connection);
```

The connection is held during work that does not need it.

With high virtual-thread concurrency:

```text
Many tasks
 ↓
Each holds connection unnecessarily
 ↓
Connection pool exhausted
```

Acquire scarce resources as late as practical and release them as early as practical.

---

# 60. Pitfall: Holding HTTP Connections Too Long

Similar problem:

```text
Virtual Thread
 ↓
HTTP connection
 ↓
Long computation
 ↓
HTTP response
```

If the underlying client maintains scarce connection resources, unnecessarily extending their lifetime can reduce throughput.

Analyze:

```text
Connection pool size
Connection lease time
Response streaming
Timeouts
```

---

# 61. Pitfall: No Concurrency Budget

A production service should know:

```text
Maximum DB concurrency
Maximum HTTP concurrency
Maximum CPU concurrency
Maximum memory
Maximum request rate
```

Virtual threads make it easier to express:

```text
Task concurrency
```

but you still need explicit:

```text
Resource budgets
```

---

# 62. Concurrency Budget Example

Suppose:

```text
CPU = 8 cores
DB = 100 connections
Payment API = 50 concurrent requests
```

Design:

```text
Incoming Requests
       ↓
Virtual Thread per request
       │
       ├── DB
       │    ↓
       │  Connection Pool = 100
       │
       ├── Payment API
       │    ↓
       │  Semaphore = 50
       │
       └── CPU-heavy work
            ↓
         Bounded CPU Executor
```

This is a much better use of virtual threads than:

```text
Fixed thread pool of 100
```

for everything.

---

# 63. Pitfall: Retrying While Holding Scarce Resources

Bad:

```java
connection.acquire();

try {
    retryThreeTimes();
} finally {
    connection.release();
}
```

If each retry waits:

```text
500ms
```

the connection remains occupied for the entire retry sequence.

Sometimes it is better to release the scarce resource between attempts when the operation semantics allow it.

---

# 64. Pitfall: Ignoring Queue Growth

Virtual threads can replace an explicit task queue with:

```text
blocked virtual threads
```

For example:

```text
Semaphore(100)
      ↓
100 running
      ↓
90,000 waiting virtual threads
```

This is conceptually similar to:

```text
Thread Pool
      ↓
100 workers
      ↓
90,000 queued tasks
```

The queue did not disappear.

It changed representation.

Oracle explicitly explains this equivalence between queued tasks and virtual threads blocked on a semaphore.

---

# 65. Pitfall: Assuming Blocking Is Always Bad

With platform threads:

```text
Blocking
=
expensive
```

With virtual threads:

```text
Blocking supported I/O
=
often acceptable
```

This is one of the biggest changes in programming style.

Oracle explicitly recommends straightforward synchronous code with blocking I/O when using virtual threads.

The correct principle is:

> **Do not avoid blocking merely because it is blocking; ask whether it unnecessarily occupies a scarce carrier/platform thread or a scarce application resource.**

---

# 66. Pitfall: Confusing Blocking With Pinning

Remember:

```text
Blocking
   ↓
Virtual thread can often unmount
```

while:

```text
Pinning
   ↓
Virtual thread cannot unmount
   ↓
Carrier remains occupied
```

These are different failure modes.

---

# 67. Pitfall: Ignoring Carrier Starvation

Suppose:

```text
Carrier 1 → CPU-heavy VT
Carrier 2 → CPU-heavy VT
Carrier 3 → pinned native call
...
```

Then:

```text
Runnable I/O task
       ↓
waiting for carrier
```

Even though:

```text
Virtual threads = abundant
```

carrier capacity may be constrained.

Therefore, monitor the behavior of the carriers when diagnosing unexplained latency.

---

# 68. Pitfall: Assuming More Carriers Always Fix Performance

Increasing carrier parallelism may help some workloads.

But:

```text
More carriers
      ↓
More runnable platform threads
      ↓
More CPU contention
      ↓
More context switching
```

can make things worse.

Tune only after identifying the bottleneck.

---

# 69. Pitfall: Ignoring GC

Virtual threads use heap-managed state.

Large numbers of virtual threads can therefore increase heap activity.

For example:

```text
1 million virtual threads
      +
ThreadLocal objects
      +
Request state
      +
Stack chunks
      ↓
Large heap footprint
```

Potential symptoms:

```text
Higher allocation rate
More GC activity
Longer GC pauses depending on workload
Memory pressure
```

Virtual threads reduce native-thread overhead; they do not bypass the garbage collector.

---

# 70. Pitfall: Large ThreadLocal Values

Bad:

```java
ThreadLocal<byte[]> buffer;
```

where:

```text
buffer = 10 MB
```

and:

```text
100,000 virtual threads
```

Potential logical memory:

```text
100,000 × 10 MB
=
~1 TB
```

The exact retained memory depends on actual usage and reachability, but the example demonstrates the danger.

Avoid large per-thread state.

---

# 71. Pitfall: ThreadLocal Caches Hidden in Libraries

Your own code may have no ThreadLocal cache.

But a library may internally use:

```text
ThreadLocal<Buffer>
ThreadLocal<Formatter>
ThreadLocal<Connection>
ThreadLocal<Context>
```

With platform thread pools:

```text
few platform threads
 ↓
few cached objects
```

With virtual threads:

```text
many virtual threads
 ↓
potentially many cached objects
```

This is a key migration concern. Oracle specifically warns that asynchronous frameworks may contain ThreadLocal caching assumptions based on a small number of pooled threads.

---

# 72. Pitfall: Context Propagation

Applications often need:

```text
Request ID
Trace ID
User Context
Security Context
Transaction Context
```

Do not assume every context mechanism behaves identically under virtual threads.

Evaluate:

```text
ThreadLocal
InheritableThreadLocal
ScopedValue
Framework-specific context
```

For request-scoped immutable context, modern Java's scoped-value model can be a better fit in appropriate designs.

---

# 73. Pitfall: Assuming Thread Identity Is Stable

A virtual thread may execute:

```text
VT1 → Carrier A
```

and later:

```text
VT1 → Carrier B
```

Therefore, code should not assume:

```text
"same Java task"
=
"same OS thread"
```

This matters especially when interacting with native libraries.

---

# 74. Pitfall: Native Thread Affinity

Some native systems expect:

```text
Operation A
 ↓
same OS thread
 ↓
Operation B
```

Virtual threads do not guarantee this.

If a library requires OS-thread affinity:

```text
Virtual Thread
      ↓
potential mismatch
```

Use a suitable platform-thread architecture or library-specific mechanism.

---

# 75. Pitfall: Blocking Native Calls

Suppose:

```text
Virtual Thread
 ↓
Native function
 ↓
10 second blocking call
```

The carrier may remain occupied.

Repeated across many tasks:

```text
Many native calls
 ↓
Many carriers occupied
 ↓
Reduced virtual-thread scalability
```

This is one of the most important things to investigate during migration.

---

# 76. Pitfall: Forgetting Java Version

Virtual-thread behavior has evolved.

For example:

```text
Java 21
→ Virtual Threads finalized


Java 24
→ JEP 491
→ synchronized pinning behavior changed
```

Therefore, never quote:

> "Virtual threads always behave like this."

Instead specify:

```text
Java version
+
JDK implementation
+
Library version
```

when discussing internals.

---

# 77. Pitfall: Following Outdated Blog Posts

Older virtual-thread articles often contain advice such as:

```text
Avoid synchronized because it pins
```

That advice needs qualification for Java 24+.

Current Oracle documentation describes native methods and foreign functions as the primary pinning cases.

When reading old material:

```text
Article date
     ↓
Java version discussed
     ↓
JEPs since then
     ↓
Current JDK behavior
```

Always verify.

---

# 78. Pitfall: No Observability Plan

Before migration, ensure you can observe:

```text
Request latency
Virtual-thread count
Thread states
Carrier behavior
Pinning
CPU
Memory
GC
DB pool
HTTP pool
Downstream latency
Timeouts
Retries
```

Otherwise, production debugging becomes difficult.

---

# 79. JFR for Virtual Threads

Use Java Flight Recorder to investigate runtime behavior.

Important events include:

```text
jdk.VirtualThreadStart
jdk.VirtualThreadEnd
jdk.VirtualThreadPinned
jdk.VirtualThreadSubmitFailed
```

Oracle documents these events as part of virtual-thread diagnostics.

Example:

```bash
jfr print \
  --events jdk.VirtualThreadStart,jdk.VirtualThreadEnd,jdk.VirtualThreadPinned \
  recording.jfr
```

---

# 80. Thread Dumps

Use:

```bash
jcmd <PID> Thread.dump_to_file -format=text threads.txt
```

or:

```bash
jcmd <PID> Thread.dump_to_file -format=json threads.json
```

The JSON format can be particularly useful for tooling and automated analysis.

---

# 81. What to Look for in Production

When investigating virtual-thread issues:

```text
Question 1:
Are virtual threads blocked?

Question 2:
What are they blocked on?

Question 3:
Are carriers available?

Question 4:
Are native/foreign calls pinning carriers?

Question 5:
Is CPU saturated?

Question 6:
Is the DB pool exhausted?

Question 7:
Are downstream APIs overloaded?

Question 8:
Are ThreadLocal objects consuming memory?

Question 9:
Are retries amplifying load?

Question 10:
Are timeouts too long?
```

This checklist is much more useful than simply looking at:

```text
Thread count
```

---

# 82. Production Failure Pattern #1

```text
High Request Volume
        ↓
Virtual Thread per Request
        ↓
Database
        ↓
Connection Pool Exhaustion
        ↓
Virtual Threads Waiting
        ↓
Request Timeout
        ↓
Retry
        ↓
More Requests
        ↓
Database Overload
```

### Root cause

Missing resource-level backpressure.

### Fix

```text
Connection Pool
+
Timeout
+
Concurrency Limit
+
Retry Backoff
```

as appropriate.

---

# 83. Production Failure Pattern #2

```text
High Request Volume
        ↓
Virtual Threads
        ↓
Native Library
        ↓
Long Blocking Call
        ↓
Carrier Pinning
        ↓
Carrier Saturation
        ↓
Runnable Virtual Threads Wait
        ↓
Latency Increases
```

### Root cause

Carrier pinning.

### Fix

Investigate the native/foreign call and redesign or isolate the operation where appropriate.

---

# 84. Production Failure Pattern #3

```text
High Request Volume
        ↓
Virtual Threads
        ↓
ThreadLocal Expensive Object
        ↓
Many Object Instances
        ↓
Heap Growth
        ↓
GC Pressure
        ↓
Latency
```

### Root cause

ThreadLocal caching designed for a small platform-thread pool.

### Fix

Use:

```text
Immutable shared object
+
Scoped context
+
Explicit resource management
```

where appropriate.

---

# 85. Production Failure Pattern #4

```text
Virtual Threads
        ↓
CPU-heavy processing
        ↓
CPU saturation
        ↓
Runnable tasks accumulate
        ↓
Latency increases
```

### Root cause

Virtual threads were used for CPU-bound work without proper CPU concurrency control.

### Fix

Use a bounded CPU executor and optimize the computation.

---

# 86. Production Failure Pattern #5

```text
Virtual Threads
        ↓
Unlimited downstream fan-out
        ↓
External API overload
        ↓
Timeouts
        ↓
Retries
        ↓
More load
        ↓
Cascading failure
```

### Root cause

No concurrency budget.

### Fix

```text
Semaphore
+
Rate Limiter
+
Timeout
+
Retry with Backoff
+
Circuit Breaker
```

as appropriate.

---

# 87. Migration Checklist

Before migrating an existing service:

```text
- [ ] Identify blocking I/O operations
- [ ] Identify CPU-heavy operations
- [ ] Identify platform thread pools
- [ ] Identify hidden executor usage
- [ ] Identify ThreadLocal usage
- [ ] Identify InheritableThreadLocal usage
- [ ] Identify native/JNI/FFM calls
- [ ] Identify thread-affinity requirements
- [ ] Identify database connection limits
- [ ] Identify HTTP connection limits
- [ ] Identify downstream rate limits
- [ ] Identify timeout configuration
- [ ] Identify retry configuration
- [ ] Identify potential unbounded fan-out
- [ ] Identify shared mutable state
- [ ] Identify lock contention
- [ ] Add virtual-thread observability
- [ ] Add load tests
- [ ] Measure memory
- [ ] Measure throughput
- [ ] Measure latency
- [ ] Monitor GC
- [ ] Monitor connection pools
```

---

# 88. Design Checklist

When designing a new virtual-thread service:

```text
- [ ] One virtual thread per application task
- [ ] Prefer straightforward synchronous code
- [ ] Use blocking I/O APIs where appropriate
- [ ] Don't pool virtual threads
- [ ] Use semaphores for explicit concurrency limits
- [ ] Let resource pools enforce their own limits
- [ ] Keep critical sections small
- [ ] Avoid long native calls
- [ ] Review ThreadLocal usage
- [ ] Avoid expensive ThreadLocal caches
- [ ] Configure timeouts
- [ ] Propagate cancellation
- [ ] Control retries
- [ ] Control fan-out
- [ ] Separate CPU-bound work
- [ ] Monitor memory
- [ ] Monitor downstream resources
- [ ] Use JFR and thread dumps
```

---

# 89. Code Review Checklist

When reviewing virtual-thread code, ask:

### Thread Model

```text
Is this task represented by a virtual thread?
```

### Resource Limits

```text
What limits database concurrency?
What limits external API concurrency?
What limits CPU work?
```

### Blocking

```text
What does this operation block on?
```

### Native Code

```text
Does this call enter native/foreign code?
```

### Memory

```text
What state remains reachable while this thread waits?
```

### ThreadLocal

```text
Is ThreadLocal being used?
Is it caching an expensive object?
```

### Cancellation

```text
What happens if the request is cancelled?
```

### Timeout

```text
What happens if the downstream service never responds?
```

### Retry

```text
Can retries amplify load?
```

### Fan-Out

```text
How many concurrent downstream requests can this create?
```

---

# 90. Rules of Thumb

## Rule 1

> **Use virtual threads to represent tasks, not scarce workers.**

---

## Rule 2

> **Limit scarce resources, not virtual threads.**

---

## Rule 3

> **Blocking I/O is often fine; carrier pinning is the concern.**

---

## Rule 4

> **Virtual threads improve scale, not CPU speed.**

---

## Rule 5

> **Cheap threads do not mean cheap memory.**

---

## Rule 6

> **Don't use ThreadLocal as an expensive object cache.**

---

## Rule 7

> **Always understand your database and downstream limits.**

---

## Rule 8

> **Don't blindly migrate hidden executor/thread-pool architectures.**

---

## Rule 9

> **Keep critical sections small even with virtual threads.**

---

## Rule 10

> **Always consider the Java version when discussing virtual-thread internals.**

---

# 91. Interview Questions — Basic

### Q1. Are virtual threads free?

No.

They are lightweight compared with platform threads but still consume memory and runtime resources.

---

### Q2. Do virtual threads make CPU-bound code faster?

No.

They primarily improve concurrency for workloads with substantial waiting.

---

### Q3. Should virtual threads be pooled?

No. The recommended model is generally one virtual thread per task.

---

### Q4. How do you limit concurrency with virtual threads?

Use resource-specific mechanisms such as:

```java
Semaphore
```

or let an existing bounded resource pool, such as a database connection pool, enforce its limit.

---

### Q5. What is pinning?

Pinning occurs when a virtual thread cannot unmount from its carrier during a blocking operation, causing the carrier to remain occupied.

---

# 92. Interview Questions — SDE2

### Q1. Why shouldn't a fixed thread pool be used to limit virtual-thread concurrency?

Because the fixed pool limits worker threads rather than the scarce resource being protected.

Use:

```text
Virtual Threads
+
Resource-specific concurrency control
```

instead.

---

### Q2. What happens if 100,000 virtual threads access a DB with 100 connections?

Approximately:

```text
100 DB operations
+
remaining tasks waiting for connections
```

assuming the pool is the controlling resource.

The virtual threads themselves are not the database capacity.

---

### Q3. Can virtual threads cause memory problems?

Yes.

Large numbers of virtual threads can retain:

```text
ThreadLocal state
Request objects
Buffers
Stack state
Futures
```

---

### Q4. Why is ThreadLocal caching problematic?

Because virtual threads are not reused by unrelated tasks. A ThreadLocal cache that created only a few expensive objects with a small platform-thread pool may create many objects with virtual threads.

---

### Q5. Are virtual threads suitable for CPU-bound work?

They can execute CPU-bound work, but they don't provide additional CPU capacity and are not intended as the primary solution for long-running CPU-intensive tasks.

---

# 93. Interview Questions — SDE3

### Q1. How can virtual threads cause downstream overload?

Because thread creation is no longer the limiting factor:

```text
Large task concurrency
      ↓
Large downstream concurrency
      ↓
Resource exhaustion
```

Therefore explicit backpressure is required.

---

### Q2. Why can a virtual-thread application have high latency with low CPU?

Possible causes include:

```text
Database latency
Connection pool exhaustion
Network latency
External API latency
Lock contention
Carrier pinning
Timeouts
Queueing
```

---

### Q3. How would you diagnose virtual-thread scalability issues?

Use:

```text
JFR
jcmd thread dumps
CPU profiling
GC metrics
DB pool metrics
HTTP pool metrics
Latency metrics
Downstream service metrics
```

and specifically investigate:

```text
jdk.VirtualThreadPinned
```

where relevant.

---

### Q4. Why shouldn't you replace every thread pool with virtual threads?

Because different pools may represent different concerns.

For example:

```text
I/O work
→ Virtual Threads

CPU work
→ Bounded CPU executor

Scheduled work
→ ScheduledExecutorService

Limited external resource
→ Semaphore / resource pool
```

The correct abstraction depends on what the executor is actually controlling.

---

# 94. Final Mental Model

Remember this:

```text
                VIRTUAL THREADS
                       │
                       ↓
              Cheap task concurrency
                       │
             ┌─────────┼─────────┐
             ↓         ↓         ↓
            I/O      Waiting    Fan-out
             │         │         │
             └─────────┼─────────┘
                       ↓
              Excellent use case
```

But:

```text
                 RESOURCE LIMITS
                       │
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
       CPU             DB          External API
        │              │              │
      cores         connections     rate limit
        │              │              │
        └──────────────┼──────────────┘
                       ↓
               Still finite
```

And:

```text
              VIRTUAL THREAD PITFALLS
                       │
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
   Unbounded        ThreadLocal      Native
   concurrency        misuse          calls
        │              │              │
        ↓              ↓              ↓
   Backpressure       Memory        Pinning
        │              │              │
        └──────────────┼──────────────┘
                       ↓
                  Scalability
```

---

# 95. Golden Rules

```text
1. One task → one virtual thread.

2. Don't pool virtual threads.

3. Use blocking I/O where appropriate.

4. Don't confuse cheap threads with unlimited resources.

5. Limit scarce resources explicitly.

6. Use Semaphore when you need an explicit concurrency limit.

7. Let DB/HTTP connection pools enforce their own resource limits.

8. Don't use ThreadLocal as an expensive reusable-object cache.

9. Keep locks and critical sections small.

10. Investigate native and foreign-function calls for pinning.

11. Don't assume virtual threads improve CPU-bound workloads.

12. Configure timeouts.

13. Propagate cancellation.

14. Control retries and fan-out.

15. Monitor memory, GC, downstream resources, and latency.

16. Use JFR and jcmd for diagnostics.

17. Check the Java version before relying on old virtual-thread advice.

18. Virtual threads improve scalability, not individual operation speed.
```

---

# 96. One-Line Interview Answer

If an interviewer asks:

> **"What are the major pitfalls of virtual threads?"**

A strong SDE2/SDE3 answer is:

> **"The main pitfalls are treating virtual threads like pooled platform threads, creating unbounded downstream concurrency, misusing ThreadLocal for expensive per-thread caches, using them for CPU-bound work, ignoring native/foreign-function pinning, holding scarce resources or locks too long, and assuming that cheap threads eliminate backpressure, memory, CPU, database, or downstream-service limits. Virtual threads improve the scalability of waiting tasks, but they don't remove the underlying resource constraints of the system."**

---

## Related Notes

```text
14-Virtual-Threads/
│
├── 01-Virtual-Threads.md
├── 02-Platform-vs-Virtual-Threads.md
├── 03-Virtual-Thread-Internals.md
├── 04-Virtual-Thread-Pitfalls.md        ← This file
└── 05-Structured-Concurrency.md
```

### Key distinction for this chapter

```text
Platform Threads
      ↓
Thread scarcity
      ↓
Pool threads


Virtual Threads
      ↓
Thread abundance
      ↓
Limit actual scarce resources
      ↓
Semaphore / Connection Pool / Rate Limiter
```

That is the core production mindset you should carry into the next topic.

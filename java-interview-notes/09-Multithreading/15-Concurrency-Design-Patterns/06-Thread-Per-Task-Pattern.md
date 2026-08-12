# Thread-Per-Task Pattern

> The **Thread-Per-Task Pattern** assigns a dedicated thread to each independent task. It is one of the simplest concurrency models: a task arrives, a thread executes it, and the thread is no longer responsible for another task until that task completes.

The pattern is historically important for understanding Java concurrency and is particularly relevant again with **virtual threads**.

---

# 1. What Is the Thread-Per-Task Pattern?

The basic model is:

```text
Task 1 ──→ Thread 1
Task 2 ──→ Thread 2
Task 3 ──→ Thread 3
Task 4 ──→ Thread 4
```

Each task gets its own execution thread.

Example:

```java
Thread thread = new Thread(() -> {
    processTask(task);
});

thread.start();
```

Conceptually:

```text
Task
 ↓
Create Thread
 ↓
Start Thread
 ↓
Execute Task
 ↓
Thread Terminates
```

---

# 2. Basic Example

```java
public class ThreadPerTaskExample {

    public static void main(String[] args) {

        for (int i = 1; i <= 5; i++) {

            int taskId = i;

            Thread thread = new Thread(() -> {
                System.out.println(
                        "Processing task " + taskId
                                + " on "
                                + Thread.currentThread().getName()
                );
            });

            thread.start();
        }
    }
}
```

Possible execution:

```text
Task 1 → Thread-0
Task 2 → Thread-1
Task 3 → Thread-2
Task 4 → Thread-3
Task 5 → Thread-4
```

The tasks can execute concurrently.

---

# 3. Why Use Thread-Per-Task?

The main benefit is **isolation**.

Each task has its own thread of execution.

This makes the programming model intuitive:

```text
Task A
  ↓
Thread A
  ↓
Complete


Task B
  ↓
Thread B
  ↓
Complete
```

There is less explicit coordination between unrelated tasks.

---

# 4. Thread-Per-Task vs Sequential Execution

Without concurrency:

```text
Task 1
  ↓
Task 2
  ↓
Task 3
  ↓
Task 4
```

Total time is approximately:

```text
T = T1 + T2 + T3 + T4
```

With Thread-Per-Task:

```text
Task 1 ──→ Thread 1
Task 2 ──→ Thread 2
Task 3 ──→ Thread 3
Task 4 ──→ Thread 4
```

Independent tasks can overlap.

Idealized completion time approaches:

```text
T ≈ max(T1, T2, T3, T4)
```

assuming enough CPU/resources and no contention.

---

# 5. Thread-Per-Task vs Thread-Per-Request

These terms are related but not identical.

### Thread-Per-Task

A generic task receives a dedicated thread.

```text
Task → Thread
```

### Thread-Per-Request

Each incoming request receives a dedicated thread.

```text
HTTP Request → Thread
```

Thread-per-request is a specific application of the broader Thread-Per-Task pattern.

---

# 6. Traditional Platform Threads

Historically, the pattern used **platform threads**.

```java
Thread thread = new Thread(task);
thread.start();
```

A Java platform thread is backed by an operating-system thread.

Conceptually:

```text
Java Thread
     ↓
JVM
     ↓
OS Thread
     ↓
CPU
```

Creating a large number of platform threads is expensive.

---

# 7. The Main Problem: Thread Creation Cost

Platform threads have non-trivial costs.

Creating thousands of threads can consume:

```text
Memory
CPU
OS resources
Thread stacks
Scheduling resources
```

For example:

```text
10 tasks
   ↓
10 threads
```

may be reasonable.

But:

```text
100,000 tasks
   ↓
100,000 platform threads
```

is generally impractical.

This is one reason traditional systems use thread pools.

---

# 8. Thread-Per-Task with Platform Threads

Consider:

```java
for (Task task : tasks) {

    Thread thread = new Thread(() -> {
        process(task);
    });

    thread.start();
}
```

If:

```text
tasks = 10,000
```

the application may attempt to create:

```text
10,000 platform threads
```

This can cause:

```text
Memory pressure
Context-switching overhead
Scheduling overhead
Resource exhaustion
```

---

# 9. Thread-Per-Task vs Thread Pool

These are two different approaches.

## Thread-Per-Task

```text
Task 1 → Thread 1
Task 2 → Thread 2
Task 3 → Thread 3
Task 4 → Thread 4
```

Threads are created for tasks.

## Thread Pool

```text
Task 1 ─┐
Task 2 ─┤
Task 3 ─┤→ Queue → Worker Threads
Task 4 ─┘
```

Workers are reused.

---

# 10. Thread Pool Advantage

Suppose:

```text
1000 tasks
```

with a pool of:

```text
10 workers
```

then:

```text
1000 tasks
     ↓
   Queue
     ↓
10 reusable threads
```

Only a limited number of tasks execute concurrently.

This provides resource control.

---

# 11. Thread-Per-Task vs Thread Pool

| Characteristic      | Thread-Per-Task                       | Thread Pool               |
| ------------------- | ------------------------------------- | ------------------------- |
| Thread creation     | Per task                              | Limited/reused            |
| Thread reuse        | No                                    | Yes                       |
| Concurrency control | Poor with platform threads            | Strong                    |
| Resource control    | Difficult                             | Easier                    |
| Task isolation      | High                                  | Worker reused             |
| Simplicity          | Very simple                           | More configuration        |
| Large task count    | Poor with platform threads            | Better                    |
| Queueing            | Usually none                          | Usually present           |
| Best fit            | Lightweight threads / small workloads | Platform-thread workloads |

---

# 12. Why Thread Pools Became Popular

Traditional platform threads are relatively expensive.

Therefore, the common model became:

```text
Many Tasks
    ↓
Bounded Queue
    ↓
Limited Worker Threads
```

This is the **Executor Framework** model.

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);

executor.submit(task);
```

The application submits tasks instead of explicitly creating a thread for every task.

---

# 13. The Problem with Thread Pools

Thread pools solve thread-resource problems, but introduce another issue:

> Tasks must share a limited number of worker threads.

Suppose:

```text
Pool size = 10
```

and all 10 workers are blocked on slow I/O:

```text
Worker 1 → DB
Worker 2 → DB
Worker 3 → HTTP
Worker 4 → HTTP
Worker 5 → DB
Worker 6 → HTTP
Worker 7 → DB
Worker 8 → HTTP
Worker 9 → DB
Worker 10 → HTTP
```

A new task must wait.

```text
New Task
   ↓
Queue
   ↓
Waiting
```

This is particularly important for I/O-heavy workloads.

---

# 14. Thread-Per-Task and I/O

Thread-per-task can be attractive for blocking I/O because the task can simply block while waiting:

```text
Request
  ↓
Thread
  ↓
Database
  ↓
Wait
  ↓
Response
```

With platform threads, too many blocked tasks can exhaust the thread resources.

With virtual threads, this model becomes much more practical.

---

# 15. Virtual Threads Change the Economics

Modern Java provides **virtual threads**.

Conceptually:

```text
                    JVM
                     │
        ┌────────────┼────────────┐
        ↓            ↓            ↓
 Virtual Thread  Virtual Thread  Virtual Thread
        │            │            │
        └────────────┼────────────┘
                     ↓
              Carrier Threads
                     ↓
                OS Threads
```

Virtual threads are lightweight JVM-managed threads designed to make very high concurrency practical.

This makes:

```text
Thread-Per-Task
```

a much more viable model.

---

# 16. Thread-Per-Task with Virtual Threads

Modern Java can use:

```java
try (ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor()) {

    executor.submit(() -> process(task));
}
```

The important semantic model is:

```text
Task 1 → Virtual Thread 1
Task 2 → Virtual Thread 2
Task 3 → Virtual Thread 3
...
Task N → Virtual Thread N
```

You can therefore use a **thread-per-task programming model** without requiring one expensive platform thread per task.

---

# 17. Why Virtual Threads Fit This Pattern

Virtual threads are particularly useful when tasks spend significant time waiting for:

```text
Database
HTTP
Network
File I/O
Message broker
Other blocking operations
```

Instead of:

```text
100,000 Tasks
     ↓
100,000 Platform Threads
     ↓
Resource exhaustion
```

you can conceptually have:

```text
100,000 Tasks
     ↓
100,000 Virtual Threads
     ↓
A much smaller number of Carrier Threads
```

The exact achievable concurrency still depends on the application and external resources.

---

# 18. Virtual Threads Are Not "Faster Threads"

This is an important interview distinction.

Virtual threads primarily improve:

```text
Concurrency
Scalability for blocking workloads
Resource efficiency
Programming simplicity
```

They do not automatically make CPU-intensive computation faster.

For CPU-bound work:

```text
Task
 ↓
CPU
 ↓
CPU
 ↓
CPU
```

the physical CPU remains the bottleneck.

If a machine has:

```text
8 CPU cores
```

creating:

```text
100,000 CPU-intensive tasks
```

does not create 100,000 CPUs.

---

# 19. Thread-Per-Task for CPU-Bound Work

Suppose:

```text
Task
 ↓
Heavy computation
 ↓
CPU
```

Creating thousands of concurrent threads can increase:

```text
Context switching
Scheduling overhead
CPU contention
Cache pressure
```

For CPU-bound workloads, a bounded executor is usually more appropriate.

Conceptually:

```text
CPU Cores
    ↓
Limited Worker Threads
    ↓
CPU-Bound Tasks
```

---

# 20. Thread-Per-Task Is About Concurrency, Not Unlimited Parallelism

Suppose:

```text
1,000 tasks
```

and:

```text
8 CPU cores
```

You can have many tasks **concurrently alive**, but only a limited number can execute CPU instructions simultaneously.

Therefore:

```text
Concurrency
    ≠
Parallelism
```

Thread-per-task increases concurrency.

Actual parallel execution is limited by available resources.

---

# 21. Thread-Per-Task and Blocking Operations

This pattern is particularly natural for code such as:

```java
void process(Request request) {

    User user = database.findUser(request.userId());

    PaymentResponse response =
            paymentGateway.charge(user);

    saveResult(response);
}
```

With a thread-per-task model:

```text
Request A → Thread A
Request B → Thread B
Request C → Thread C
```

Each task can execute sequential-looking code even though many requests are concurrent.

This is one of the major advantages of virtual threads.

---

# 22. Thread-Per-Task and Asynchronous Programming

There are two common approaches.

### Thread-Per-Task

```text
Request
  ↓
Thread
  ↓
Blocking I/O
  ↓
Continue
  ↓
Response
```

### Async / Callback Model

```text
Request
  ↓
Start I/O
  ↓
Return
  ↓
Callback
  ↓
Continue
```

Async programming can avoid blocking a thread, but can make control flow more complex.

Virtual threads allow many applications to use simpler blocking code while still achieving high concurrency for suitable workloads.

---

# 23. Thread-Per-Task and Structured Concurrency

Thread-per-task works naturally with structured concurrency.

Conceptually:

```text
Parent Task
    │
    ├── Child Task A
    ├── Child Task B
    └── Child Task C
```

The parent can coordinate the lifecycle of its child tasks.

For example:

```text
Request
   │
   ├── Fetch User
   ├── Fetch Balance
   └── Fetch Rewards
```

These operations can potentially execute concurrently.

Structured concurrency gives the application a clearer relationship between:

```text
Task
Lifetime
Cancellation
Errors
Results
```

---

# 24. Thread-Per-Task and Fan-Out/Fan-In

A common pattern is:

```text
             Request
                │
        ┌───────┼───────┐
        ↓       ↓       ↓
      Task A  Task B  Task C
        │       │       │
        └───────┼───────┘
                ↓
              Merge
```

This is:

```text
Fan-Out
   ↓
Parallel Work
   ↓
Fan-In
```

Virtual threads make this model particularly attractive when the individual operations are mostly blocking I/O.

---

# 25. Resource Limits Still Matter

A major misconception is:

> "Virtual threads mean I can create unlimited tasks."

The number of threads may no longer be the primary bottleneck, but other resources remain bounded.

For example:

```text
100,000 Virtual Threads
        ↓
100 Database Connections
        ↓
Database bottleneck
```

Or:

```text
100,000 Virtual Threads
        ↓
External API
        ↓
Rate limit exceeded
```

Therefore, you still need limits around:

```text
Database connections
HTTP connections
External API rate
Memory
Queue depth
CPU
File descriptors
```

---

# 26. Virtual Threads Do Not Replace Resource Pooling

Consider:

```text
10,000 requests
```

using virtual threads:

```text
10,000 Virtual Threads
```

but the database allows:

```text
100 connections
```

You still need to respect the database connection limit.

Virtual threads eliminate the need to equate:

```text
Task count
=
Platform thread count
```

They do not eliminate external resource constraints.

---

# 27. Thread-Per-Task vs Connection Pool

These are different resource-management problems.

```text
Virtual Threads
      ↓
Concurrency of Tasks
```

while:

```text
Connection Pool
      ↓
Concurrency of Database Connections
```

You may have:

```text
100,000 virtual threads
+
100 DB connections
```

This is perfectly reasonable if tasks spend most of their time waiting.

---

# 28. Backpressure Still Matters

Thread-per-task does not eliminate the need for backpressure.

Suppose:

```text
Incoming requests
= 1,000,000
```

and the system creates a task for every request.

Even lightweight threads consume memory and application resources.

The system can still experience:

```text
Memory pressure
External service overload
Database overload
Latency explosion
```

Therefore, admission control and rate limiting may still be required.

---

# 29. Thread-Per-Task with Rate Limiting

A useful architecture:

```text
Requests
   ↓
Rate Limiter
   ↓
Thread-Per-Task
   ↓
External Resource
```

For example:

```text
100,000 virtual tasks
       ↓
Semaphore(100)
       ↓
Only 100 concurrent DB operations
```

The virtual-thread count and resource concurrency are separate concerns.

---

# 30. Thread-Per-Task with Semaphore

Example:

```java
Semaphore semaphore = new Semaphore(100);

void process(Task task) throws InterruptedException {

    semaphore.acquire();

    try {
        callExternalService(task);
    } finally {
        semaphore.release();
    }
}
```

This allows many tasks to exist concurrently while limiting access to a constrained resource.

Conceptually:

```text
100,000 Tasks
      ↓
 Semaphore(100)
      ↓
100 concurrent operations
```

This is a powerful production pattern.

---

# 31. Thread-Per-Task and Shared Mutable State

Thread-per-task does **not** automatically make code thread-safe.

Example:

```java
class Counter {

    private int count;

    void increment() {
        count++;
    }
}
```

If 1,000 tasks execute:

```java
counter.increment();
```

concurrently, the same race condition exists.

Thread-per-task changes:

```text
How tasks execute
```

It does not change:

```text
Whether shared state is safe
```

---

# 32. Thread Safety Still Applies

You still need:

```text
Immutability
Thread confinement
Synchronization
Atomic variables
Concurrent collections
Proper database transactions
Idempotency
```

depending on the design.

The mental model is:

```text
Thread-Per-Task
       +
Thread-Safe State Management
       +
Resource Control
```

---

# 33. Exception Handling

A task can fail independently.

Example:

```java
try (ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor()) {

    Future<Result> future =
            executor.submit(() -> process(task));

    try {
        Result result = future.get();
    } catch (ExecutionException e) {
        // Handle task failure
    }
}
```

When using structured concurrency or other higher-level abstractions, failure and cancellation can be managed more systematically.

The important point is:

> Every task needs a defined failure-handling strategy.

---

# 34. Cancellation

Suppose a parent request is cancelled:

```text
HTTP Request
    ↓
Parent Task
    ↓
Child Task
    ↓
Blocking Operation
```

The child task should not necessarily continue indefinitely.

A good concurrency design considers:

```text
Cancellation
Timeout
Interruption
Resource cleanup
```

Thread-per-task systems become much more robust when task lifetimes are explicit.

---

# 35. Thread-Per-Task and Timeouts

Blocking tasks should generally have sensible timeouts when interacting with external systems.

For example:

```text
Request Timeout = 2 seconds

Database Timeout = 1 second

External API Timeout = 1 second
```

Without timeouts:

```text
External Service
       ↓
Never responds
       ↓
Task remains blocked
       ↓
Resources remain occupied
```

Virtual threads make blocked tasks cheaper, but **indefinitely blocked tasks are still a correctness and resource-management problem**.

---

# 36. Thread-Per-Task and Thread Locals

Thread-local state deserves special attention.

Traditional code may use:

```java
ThreadLocal<RequestContext> context;
```

With platform-thread pools, thread-local state can persist between tasks because workers are reused.

With virtual threads, each virtual thread can have its own thread-local state, but large-scale use can still increase memory usage.

Therefore:

> ThreadLocal should be used deliberately, not as a substitute for proper state management.

---

# 37. Common Mistakes

## Mistake 1 — Creating Platform Threads Without Limits

```java
new Thread(task).start();
```

for an unbounded stream of tasks can exhaust resources.

---

## Mistake 2 — Assuming Virtual Threads Solve Everything

Virtual threads solve a particular resource problem.

They do not solve:

```text
Database overload
CPU saturation
External API rate limits
Race conditions
Deadlocks
Memory leaks
Bad algorithms
```

---

## Mistake 3 — Using Thread-Per-Task for CPU-Bound Work Without Limits

Thousands of CPU-heavy tasks can create excessive scheduling and contention.

---

## Mistake 4 — Ignoring Backpressure

Creating a lightweight task for every incoming request doesn't mean the system can process unlimited requests.

---

## Mistake 5 — Holding Locks During Blocking Operations

Even with virtual threads:

```java
synchronized (lock) {
    callExternalService();
}
```

can serialize unrelated tasks and create contention.

---

## Mistake 6 — Ignoring External Resource Limits

Virtual threads do not increase:

```text
Database connections
CPU cores
Network bandwidth
External API quotas
```

---

# 38. When to Use Thread-Per-Task

Thread-per-task is a good fit when:

* Tasks are independent.
* Tasks have clear lifetimes.
* Tasks are mostly I/O-bound.
* Blocking APIs are used.
* Simplicity is valuable.
* Virtual threads are available.
* External resources are properly bounded.
* Tasks do not require excessive shared mutable state.

---

# 39. When to Prefer a Thread Pool

Prefer a bounded platform-thread executor when:

* Work is CPU-intensive.
* You need strict concurrency limits.
* The task count is very high.
* You need controlled worker resources.
* The workload maps naturally to a fixed amount of CPU parallelism.

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );
```

The exact pool size should be based on workload characteristics rather than blindly using CPU count.

---

# 40. Decision Guide

```text
                    New Task
                       │
                       ↓
               Is work CPU-bound?
                  /           \
                YES            NO
                 │              │
                 ↓              ↓
          Bounded Executor   Mostly I/O?
                              /      \
                            NO        YES
                            │          │
                            ↓          ↓
                       Evaluate     Virtual
                       workload     Thread
                                      │
                                      ↓
                              Thread-Per-Task
                                      │
                                      ↓
                         Are external resources
                           bounded?
                              /      \
                            NO        YES
                            │          │
                            ↓          ↓
                       Add limits   Good fit
```

---

# 41. Thread-Per-Task and Virtual Thread Architecture

A modern Java backend can look like:

```text
                       Requests
                           │
                           ↓
                  Thread-Per-Task
                           │
                  Virtual Threads
                           │
             ┌─────────────┼─────────────┐
             ↓             ↓             ↓
          Database      HTTP API       Kafka
             │             │             │
             └─────────────┼─────────────┘
                           ↓
                      Response
```

With resource controls:

```text
Virtual Threads
      │
      ├── DB Semaphore / Connection Pool
      ├── HTTP Connection Limits
      ├── Rate Limiter
      └── Timeouts
```

This separates:

```text
Task Concurrency
```

from:

```text
Resource Concurrency
```

which is a very important production design principle.

---

# 42. Thread-Per-Task vs Async Programming

| Aspect            | Thread-Per-Task            | Async                         |
| ----------------- | -------------------------- | ----------------------------- |
| Programming style | Sequential-looking         | Callback/composition          |
| Blocking APIs     | Natural                    | Usually avoided               |
| Code complexity   | Often lower                | Can become complex            |
| Resource usage    | Depends on thread type     | Usually efficient             |
| Platform threads  | Expensive at scale         | Efficient                     |
| Virtual threads   | Excellent fit              | Still useful                  |
| Debugging         | Often easier               | Can be harder                 |
| Cancellation      | Explicitly designed        | Framework-dependent           |
| Best use          | Independent blocking tasks | Highly asynchronous workflows |

Virtual threads narrow the practical gap for many I/O-heavy applications.

---

# 43. Interview Questions

## Basic

### Q1. What is the Thread-Per-Task pattern?

Each independent task is assigned its own thread for execution.

### Q2. What is the main advantage?

Simple task isolation and a straightforward concurrency model.

### Q3. What is the main problem with platform threads?

Platform threads consume significant system resources, making one thread per task impractical for very large task counts.

---

## Intermediate

### Q4. Thread-per-task vs thread pool?

Thread-per-task creates or assigns a thread per task, while a thread pool reuses a bounded set of worker threads to execute many tasks.

### Q5. Why were thread pools traditionally preferred?

They control platform-thread count and prevent unlimited thread creation.

### Q6. When is thread-per-task particularly attractive?

For independent, mostly blocking I/O tasks, especially when using virtual threads.

---

## SDE2

### Q7. Why are virtual threads suitable for thread-per-task?

They are lightweight JVM-managed threads designed to support large numbers of concurrent tasks without requiring one expensive OS thread per task.

### Q8. Do virtual threads make thread pools unnecessary?

No.

You may still need executors and resource limits. The appropriate executor depends on the workload and resource being controlled.

### Q9. Does thread-per-task solve thread safety?

No.

Shared mutable state still requires appropriate concurrency control.

---

## SDE3

### Q10. You have 100,000 concurrent requests. Would you create 100,000 platform threads?

Generally no.

For I/O-heavy workloads, virtual threads may provide a suitable thread-per-task model. For CPU-heavy workloads, use bounded concurrency based on available CPU and workload characteristics.

### Q11. If virtual threads are cheap, why limit concurrency?

Because threads are not the only constrained resource.

You may need to limit:

```text
Database connections
External API requests
CPU
Memory
File descriptors
Network connections
```

### Q12. How would you prevent 100,000 virtual threads from overwhelming a database?

Separate task concurrency from database concurrency.

For example:

```text
100,000 Virtual Threads
          ↓
Connection Pool / Semaphore
          ↓
100 Database Operations
```

### Q13. What happens if a virtual thread blocks?

For supported blocking operations, the JVM can suspend the virtual thread and free the underlying carrier thread to execute other virtual threads.

The exact behavior depends on the operation and whether it cooperates with the JVM's virtual-thread implementation.

---

# 44. Key Takeaways

```text
1. Thread-Per-Task assigns a dedicated execution thread to each task.

2. It is one of the simplest concurrency programming models.

3. Traditional platform threads make unrestricted thread-per-task impractical.

4. Thread pools solve platform-thread resource constraints by reusing workers.

5. Virtual threads make thread-per-task practical for many high-concurrency I/O workloads.

6. Virtual threads do not make CPU-bound workloads faster.

7. Virtual threads do not increase CPU cores or external resource capacity.

8. Thread-per-task does not automatically make shared state thread-safe.

9. Resource limits must still be enforced.

10. Database connections and external API capacity are independent of virtual-thread count.

11. Backpressure and rate limiting remain important.

12. Timeouts and cancellation are essential for robust task management.

13. Thread-local state should be used carefully.

14. Thread-per-task works naturally with fan-out/fan-in and structured concurrency.

15. CPU-bound workloads generally benefit from bounded concurrency.

16. I/O-bound workloads are often a strong fit for virtual-thread-per-task designs.

17. Task concurrency and resource concurrency should be treated as separate design dimensions.
```

---

# 45. Mental Model

The traditional model:

```text
             TASKS
               │
               ↓
       ┌───────────────┐
       │ Thread Pool   │
       │               │
       │ T1 T2 T3 T4   │
       └───────────────┘
               │
               ↓
          Limited Workers
```

The modern virtual-thread model:

```text
                  TASKS
                    │
                    ↓
          Thread-Per-Task Model
                    │
                    ↓
        ┌───────────────────────┐
        │    Virtual Threads    │
        │                       │
        │ VT1 VT2 VT3 ... VTN   │
        └───────────────────────┘
                    │
                    ↓
             Carrier Threads
                    │
                    ↓
               OS / CPU
```

And the production model:

```text
                         Requests
                            │
                            ↓
                    Virtual Thread
                            │
              ┌─────────────┼─────────────┐
              ↓             ↓             ↓
           Database      HTTP API       Kafka
              │             │             │
              ↓             ↓             ↓
        Connection Pool  Rate Limit   Broker Limits
              │
              ↓
           Resources
```

> **The key idea is not "one thread can do one task." The deeper idea is to give each task an independent execution context while controlling the scarce resources that the task consumes. Virtual threads make this programming model practical at a scale that was historically difficult with platform threads.**

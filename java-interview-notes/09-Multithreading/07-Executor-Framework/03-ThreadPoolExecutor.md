# ThreadPoolExecutor

> **Package:** `java.util.concurrent`

## 1. Overview

`ThreadPoolExecutor` is the core and most configurable implementation of Java's `ExecutorService`.

It provides a mechanism for:

* managing a pool of worker threads
* accepting submitted tasks
* queuing tasks
* controlling concurrency
* creating and removing worker threads
* handling overload
* rejecting tasks
* managing executor lifecycle

The high-level model is:

```text
                  Task Submission
                         │
                         ▼
                ThreadPoolExecutor
                         │
             ┌───────────┼───────────┐
             │           │           │
             ▼           ▼           ▼
          Workers      Queue      Rejection
             │
             ▼
         Task Execution
```

Understanding `ThreadPoolExecutor` is essential for:

* Java concurrency
* production backend systems
* executor sizing
* performance tuning
* debugging thread-pool starvation
* SDE2/SDE3 interviews

---

# 2. Why ThreadPoolExecutor Exists

Creating a new thread for every task is usually not scalable.

```java
for (int i = 0; i < 10000; i++) {
    new Thread(() -> processTask()).start();
}
```

This can result in:

```text
10,000 tasks
     ↓
10,000 threads
     ↓
Large memory consumption
     ↓
Context switching
     ↓
CPU contention
     ↓
Poor throughput
```

A thread pool separates:

```text
Task creation
      from
Thread creation
```

Instead of:

```text
Task → New Thread
```

we use:

```text
Task
  ↓
Queue
  ↓
Reusable Worker Thread
  ↓
Task execution
```

---

# 3. Core Components

A `ThreadPoolExecutor` is built around several important components:

```text
ThreadPoolExecutor
│
├── corePoolSize
├── maximumPoolSize
├── keepAliveTime
├── workQueue
├── ThreadFactory
├── RejectedExecutionHandler
└── Worker threads
```

These parameters determine how the executor behaves under normal load and overload.

---

# 4. Constructor

The most important constructor is:

```java
ThreadPoolExecutor(
    int corePoolSize,
    int maximumPoolSize,
    long keepAliveTime,
    TimeUnit unit,
    BlockingQueue<Runnable> workQueue
)
```

A more complete constructor is:

```java
ThreadPoolExecutor(
    int corePoolSize,
    int maximumPoolSize,
    long keepAliveTime,
    TimeUnit unit,
    BlockingQueue<Runnable> workQueue,
    ThreadFactory threadFactory,
    RejectedExecutionHandler handler
)
```

Example:

```java
ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        4,
        8,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(100)
    );
```

This means:

```text
Core workers       = 4
Maximum workers    = 8
Idle timeout       = 60 seconds
Queue capacity     = 100
```

---

# 5. ThreadPoolExecutor Mental Model

The most important mental model is:

```text
                    submit(task)
                         │
                         ▼
                ┌─────────────────┐
                │ ThreadPoolExecutor│
                └────────┬────────┘
                         │
             ┌───────────┼────────────┐
             │           │            │
             ▼           ▼            ▼
       Create Worker   Queue Task   Reject Task
             │
             ▼
        Execute Task
```

But the actual decision process is more specific.

---

# 6. Task Submission Algorithm

When a task is submitted, `ThreadPoolExecutor` roughly follows this logic:

```text
Task submitted
      │
      ▼
workerCount < corePoolSize?
      │
   ┌──┴──┐
  Yes    No
   │      │
   ▼      ▼
Create   Try queue
worker      │
            ▼
        Queue accepts?
         ┌──┴──┐
        Yes    No
         │      │
         ▼      ▼
      Wait in  workerCount
       queue   < maximumPoolSize?
                    │
                 ┌──┴──┐
                Yes    No
                 │      │
                 ▼      ▼
            Create     Reject
            worker     task
```

This algorithm is one of the most important things to understand about `ThreadPoolExecutor`.

---

# 7. corePoolSize

`corePoolSize` defines the target number of core worker threads.

Example:

```java
ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        4,
        8,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(100)
    );
```

Here:

```text
corePoolSize = 4
```

The executor can maintain up to four core workers under normal operation.

---

# 8. maximumPoolSize

`maximumPoolSize` defines the maximum number of worker threads the executor can create.

Example:

```text
corePoolSize    = 4
maximumPoolSize = 8
```

The executor can therefore grow from:

```text
4 workers
   ↓
5
6
7
8 workers
```

But it generally does not immediately create all eight workers.

The queue and task arrival pattern determine when additional workers are created.

---

# 9. The Critical Relationship Between Core, Queue, and Maximum

Suppose:

```text
corePoolSize    = 2
maximumPoolSize = 5
queue capacity  = 3
```

Tasks arrive:

```text
Task 1
Task 2
Task 3
Task 4
Task 5
Task 6
...
```

A simplified progression:

```text
Task 1
   ↓
Worker 1 created

Task 2
   ↓
Worker 2 created

Task 3
   ↓
Queue

Task 4
   ↓
Queue

Task 5
   ↓
Queue

Task 6
   ↓
Queue full
   ↓
Worker 3 created

Task 7
   ↓
Worker 4 created

Task 8
   ↓
Worker 5 created

Task 9
   ↓
Queue full
+
Maximum workers reached
   ↓
Rejected
```

This behavior is fundamental to understanding executor capacity.

---

# 10. Work Queue

The work queue stores tasks waiting for worker threads.

`ThreadPoolExecutor` expects a `BlockingQueue<Runnable>`.

Example:

```java
BlockingQueue<Runnable> queue =
    new ArrayBlockingQueue<>(100);
```

Then:

```java
ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        4,
        8,
        60,
        TimeUnit.SECONDS,
        queue
    );
```

Conceptually:

```text
Submitted Tasks
      │
      ▼
┌──────────────┐
│ Work Queue   │
├──────────────┤
│ Task A       │
│ Task B       │
│ Task C       │
│ Task D       │
└──────────────┘
      │
      ▼
Worker Threads
```

---

# 11. Why Queue Choice Matters

The queue affects how the executor behaves.

Common choices include:

```text
ArrayBlockingQueue
LinkedBlockingQueue
SynchronousQueue
PriorityBlockingQueue
```

The choice affects:

* throughput
* latency
* memory usage
* worker creation
* backpressure
* rejection behavior

This is why thread-pool configuration cannot be separated from queue configuration.

---

# 12. Bounded vs Unbounded Queue

## Bounded Queue

Example:

```java
new ArrayBlockingQueue<>(100);
```

The queue has a fixed capacity.

```text
Queue capacity = 100
```

Advantages:

* predictable memory usage
* provides a form of backpressure
* allows rejection under overload

---

## Unbounded Queue

Example:

```java
new LinkedBlockingQueue<>();
```

The queue can grow very large.

Potential problem:

```text
Traffic increases
      ↓
Workers remain limited
      ↓
Tasks accumulate
      ↓
Queue grows
      ↓
Memory pressure
      ↓
Latency increases
```

An unbounded queue can therefore hide overload instead of exposing it.

---

# 13. KeepAliveTime

`keepAliveTime` determines how long excess idle worker threads wait before being terminated.

Example:

```java
new ThreadPoolExecutor(
    4,
    8,
    60,
    TimeUnit.SECONDS,
    queue
);
```

Here:

```text
corePoolSize    = 4
maximumPoolSize = 8
keepAlive       = 60 seconds
```

Suppose the pool grows to eight workers.

After the workload drops:

```text
8 workers
   ↓
Only 4 needed
   ↓
4 excess workers become idle
   ↓
Wait 60 seconds
   ↓
Terminate excess workers
```

By default, this mainly applies to workers beyond the core size.

---

# 14. Allowing Core Threads to Time Out

By default, core threads are generally kept alive even when idle.

You can change this:

```java
executor.allowCoreThreadTimeOut(true);
```

Then core workers can also terminate after being idle for the configured keep-alive period.

This can reduce idle resource usage but may increase thread creation overhead for intermittent workloads.

---

# 15. ThreadFactory

`ThreadFactory` controls how worker threads are created.

Example:

```java
ThreadFactory factory =
    runnable -> {
        Thread thread =
            new Thread(runnable);

        thread.setName(
            "payment-worker"
        );

        return thread;
    };
```

Use it:

```java
ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        4,
        8,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(100),
        factory,
        new ThreadPoolExecutor.AbortPolicy()
    );
```

ThreadFactory can be used to configure:

* thread names
* daemon status
* priority
* uncaught exception handling
* other thread properties

---

# 16. Why Thread Naming Matters

Production systems should use meaningful thread names.

Instead of:

```text
pool-1-thread-1
pool-1-thread-2
```

you might use:

```text
payment-worker-1
payment-worker-2
```

This makes:

* thread dumps easier to understand
* logs easier to trace
* production debugging easier
* monitoring easier

---

# 17. RejectedExecutionHandler

When the executor cannot accept another task, the task is rejected.

This happens when:

```text
Queue is full
+
Maximum worker count reached
```

The executor uses a `RejectedExecutionHandler`.

Built-in policies include:

```text
AbortPolicy
CallerRunsPolicy
DiscardPolicy
DiscardOldestPolicy
```

---

# 18. AbortPolicy

Default policy.

```java
new ThreadPoolExecutor.AbortPolicy()
```

It throws:

```java
RejectedExecutionException
```

Example:

```java
try {
    executor.execute(task);
} catch (RejectedExecutionException e) {
    // handle overload
}
```

This is useful when the caller should explicitly know that the executor is overloaded.

---

# 19. CallerRunsPolicy

```java
new ThreadPoolExecutor.CallerRunsPolicy()
```

The submitting thread executes the task itself when the executor is saturated.

Conceptually:

```text
Executor full
    ↓
Task rejected by pool
    ↓
Caller executes task
```

Example:

```text
Request Thread
      │
      │ submit task
      ▼
Thread Pool
      │
      │ saturated
      ▼
CallerRunsPolicy
      │
      ▼
Request Thread executes task
```

This can naturally slow down task submission.

Therefore it can provide a form of backpressure.

---

# 20. DiscardPolicy

```java
new ThreadPoolExecutor.DiscardPolicy()
```

Silently discards the rejected task.

No exception is thrown.

This can be appropriate only when dropping work is explicitly acceptable.

For critical business operations, silently losing tasks is usually dangerous.

---

# 21. DiscardOldestPolicy

```java
new ThreadPoolExecutor.DiscardOldestPolicy()
```

The oldest queued task is discarded and the new task is attempted again.

Conceptually:

```text
Queue:
A
B
C

New task D

Discard A

Queue:
B
C
D
```

This can be useful for certain freshness-oriented workloads but is inappropriate when every task must be processed.

---

# 22. Rejection Policy Comparison

| Policy                | Behavior                 |
| --------------------- | ------------------------ |
| `AbortPolicy`         | Throws exception         |
| `CallerRunsPolicy`    | Caller executes task     |
| `DiscardPolicy`       | Drops new task           |
| `DiscardOldestPolicy` | Drops oldest queued task |

---

# 23. Complete ThreadPoolExecutor Example

```java
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolExample {

    public static void main(String[] args) {

        ThreadPoolExecutor executor =
            new ThreadPoolExecutor(
                2,
                4,
                60,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(10),
                new ThreadPoolExecutor.CallerRunsPolicy()
            );

        for (int i = 0; i < 20; i++) {

            int taskId = i;

            executor.execute(() -> {

                System.out.println(
                    "Processing task " + taskId +
                    " on " +
                    Thread.currentThread().getName()
                );

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        executor.shutdown();
    }
}
```

---

# 24. What Happens When Tasks Arrive?

For:

```text
corePoolSize = 2
maximumPoolSize = 4
queue = 10
```

the simplified behavior is:

```text
Task 1
   ↓
Worker 1

Task 2
   ↓
Worker 2

Task 3
   ↓
Queue

Task 4
   ↓
Queue

...

Task 12
   ↓
Queue

Task 13
   ↓
Queue full
   ↓
Worker 3

Task 14
   ↓
Worker 4

Task 15
   ↓
Queue full
+
4 workers active
   ↓
Rejected
```

Notice something important:

> The executor does not immediately create workers up to `maximumPoolSize` when tasks arrive.

It prefers:

```text
core workers
   ↓
queue
   ↓
additional workers
   ↓
rejection
```

This is a very common interview question.

---

# 25. Why Doesn't It Create Maximum Threads Immediately?

Suppose:

```text
corePoolSize = 4
maximumPoolSize = 20
queue = 1000
```

The executor generally prefers putting tasks into the queue after the core workers are active rather than immediately creating 20 workers.

Therefore:

```text
4 workers
+
1000 queued tasks
```

can occur before additional workers are created.

This means:

> A large queue can prevent the pool from growing toward `maximumPoolSize`.

This is one of the most important practical characteristics of `ThreadPoolExecutor`.

---

# 26. ThreadPoolExecutor Execution Strategy

A simplified algorithm:

```text
if workerCount < corePoolSize:
    create worker

else if queue.offer(task):
    queue task

else if workerCount < maximumPoolSize:
    create worker with task

else:
    reject task
```

This is the mental model you should remember.

---

# 27. Important Race During Queueing

There is an important detail in the actual implementation.

After a task is successfully queued, the executor may check whether the pool is still running and whether a worker is available.

This is necessary because executor state can change concurrently.

The actual JDK implementation contains significantly more synchronization and state management than the simplified algorithm shown above.

For interviews, understand the conceptual algorithm first, then study the implementation internals separately.

---

# 28. Worker Threads

A `ThreadPoolExecutor` maintains worker threads internally.

Conceptually:

```text
ThreadPoolExecutor
       │
       ├── Worker
       │     └── Thread
       │
       ├── Worker
       │     └── Thread
       │
       └── Worker
             └── Thread
```

Workers repeatedly obtain tasks and execute them.

Simplified:

```text
while pool should continue:
    task = getTask()
    task.run()
```

The actual implementation is more sophisticated and handles:

* worker lifecycle
* interrupts
* shutdown
* queue access
* worker count
* abrupt task termination
* replacement workers

---

# 29. Worker Reuse

One of the major benefits of a thread pool is thread reuse.

Without a pool:

```text
Task 1 → Thread 1 → terminate
Task 2 → Thread 2 → terminate
Task 3 → Thread 3 → terminate
```

With a pool:

```text
             ┌→ Task 1
Worker 1 ────┼→ Task 2
             ├→ Task 3
             └→ Task 4
```

The same worker thread can execute many tasks.

This reduces repeated thread creation and destruction overhead.

---

# 30. Core Threads and Initial Thread Creation

An important detail:

Creating a `ThreadPoolExecutor` does not necessarily mean that all core worker threads are immediately created.

Workers are commonly created as tasks arrive.

You can explicitly start core workers using:

```java
executor.prestartCoreThread();
```

or:

```java
executor.prestartAllCoreThreads();
```

This can be useful when you want workers ready before the first task arrives.

---

# 31. ThreadPoolExecutor Lifecycle

The executor has several lifecycle states internally.

Conceptually:

```text
RUNNING
   ↓
SHUTDOWN
   ↓
STOP
   ↓
TIDYING
   ↓
TERMINATED
```

These are represented internally using a combined control state.

At the public API level, you usually interact with:

```java
shutdown();
shutdownNow();
isShutdown();
isTerminated();
awaitTermination();
```

---

# 32. Graceful Shutdown

A typical production pattern:

```java
executor.shutdown();

try {

    if (!executor.awaitTermination(
            30,
            TimeUnit.SECONDS)) {

        executor.shutdownNow();
    }

} catch (InterruptedException e) {

    executor.shutdownNow();

    Thread.currentThread().interrupt();
}
```

The sequence is:

```text
shutdown()
    ↓
Stop accepting new tasks
    ↓
Allow queued/running tasks to complete
    ↓
Wait
    ↓
Timeout?
    ↓
shutdownNow()
    ↓
Interrupt workers
```

---

# 33. Executor Metrics

`ThreadPoolExecutor` provides useful monitoring methods.

Examples:

```java
executor.getPoolSize();

executor.getActiveCount();

executor.getCorePoolSize();

executor.getMaximumPoolSize();

executor.getLargestPoolSize();

executor.getTaskCount();

executor.getCompletedTaskCount();

executor.getQueue().size();
```

These are extremely useful for production monitoring.

---

# 34. Important Metrics

### Active Count

```java
getActiveCount()
```

Approximate number of actively executing tasks.

### Pool Size

```java
getPoolSize()
```

Current number of worker threads.

### Largest Pool Size

```java
getLargestPoolSize()
```

Largest number of workers that have simultaneously existed.

### Task Count

```java
getTaskCount()
```

Approximate total number of tasks ever scheduled.

### Completed Task Count

```java
getCompletedTaskCount()
```

Approximate number of completed tasks.

---

# 35. Monitoring Example

```java
System.out.println(
    "Pool Size: " +
    executor.getPoolSize()
);

System.out.println(
    "Active: " +
    executor.getActiveCount()
);

System.out.println(
    "Queue Size: " +
    executor.getQueue().size()
);

System.out.println(
    "Completed: " +
    executor.getCompletedTaskCount()
);
```

A production monitoring system might expose these as metrics.

For example:

```text
executor_active_threads
executor_pool_size
executor_queue_size
executor_completed_tasks
executor_rejected_tasks
```

---

# 36. Queue Size as an Overload Signal

Suppose:

```text
Pool size = 8
Active threads = 8
Queue size = 5000
```

This is a strong signal that:

```text
Incoming work
     >
Processing capacity
```

If the queue continuously grows:

```text
Queue:
100
200
500
1000
2000
5000
...
```

the system is falling behind.

Simply increasing the queue may not solve the underlying problem.

---

# 37. ThreadPool Saturation

A thread pool is saturated when:

```text
Workers are busy
+
Queue has reached capacity
+
New tasks cannot be accepted
```

At this point:

```text
RejectedExecutionHandler
```

determines what happens.

This is an important production concept:

```text
Normal Load
     ↓
High Load
     ↓
Saturation
     ↓
Backpressure / Rejection
```

---

# 38. Thread Pool as a Resource Boundary

A thread pool is more than a convenience API.

It can act as a resource boundary.

For example, suppose a service calls:

```text
Database
External API
Payment Gateway
```

Instead of allowing unlimited concurrent calls:

```text
Incoming Requests
       ↓
DB Thread Pool
       ↓
Database
```

you can control concurrency.

This prevents one dependency from consuming all application threads.

---

# 39. Separate Pools for Different Workloads

Consider:

```text
Application
    │
    ├── CPU-bound tasks
    │      ↓
    │   CPU Pool
    │
    ├── Database tasks
    │      ↓
    │   DB Pool
    │
    └── External API tasks
           ↓
        I/O Pool
```

This provides isolation.

Without isolation:

```text
Slow external API
       ↓
All worker threads blocked
       ↓
Other tasks cannot execute
       ↓
Application-wide starvation
```

Separate executors can prevent this class of failure.

---

# 40. CPU-Bound vs I/O-Bound Work

Thread-pool sizing depends heavily on workload.

### CPU-bound

Examples:

* image processing
* compression
* cryptographic calculations
* CPU-heavy algorithms

Usually fewer threads are desirable.

Conceptually:

```text
Threads ≈ CPU capacity
```

### I/O-bound

Examples:

* database calls
* HTTP calls
* file operations
* network communication

Threads may spend significant time waiting.

Therefore a larger concurrency level may be appropriate, depending on the workload and resource limits.

Thread-pool sizing should be based on measurement rather than blindly applying a fixed formula.

---

# 41. Common ThreadPoolExecutor Mistakes

## Mistake 1 — Using an unbounded queue blindly

```java
new LinkedBlockingQueue<>()
```

can allow tasks to accumulate indefinitely.

---

## Mistake 2 — Setting maximumPoolSize and assuming it controls normal concurrency

With a large/unbounded queue:

```text
corePoolSize = 4
maximumPoolSize = 100
```

does not mean the executor will normally create 100 workers.

The queue is considered before additional workers are created.

---

## Mistake 3 — Using one global executor for everything

```text
DB
HTTP
CPU
Kafka
Scheduled work
   ↓
One pool
```

can cause unrelated workloads to interfere with each other.

---

## Mistake 4 — Ignoring rejection

Rejected tasks are an expected possibility in bounded systems.

They require an explicit business decision.

---

## Mistake 5 — Blocking inside a small pool

Example:

```java
executor.submit(() -> future.get());
```

If all workers wait on other work that requires the same pool, you can create starvation or deadlock-like behavior.

---

# 42. Thread Pool Starvation

Consider a pool with:

```text
2 workers
```

Task A:

```java
executor.submit(() -> {
    futureB.get();
});
```

Task B:

```java
executor.submit(() -> {
    futureA.get();
});
```

If workers block waiting for tasks that cannot execute because all workers are already occupied, the system can become stuck.

More generally:

```text
Worker threads
      ↓
Blocking
      ↓
No available workers
      ↓
Queued tasks cannot execute
      ↓
Starvation
```

This is why blocking operations inside limited executor pools require careful design.

---

# 43. ThreadPoolExecutor vs Executors Factory Methods

Convenience:

```java
Executors.newFixedThreadPool(10);
```

Explicit configuration:

```java
new ThreadPoolExecutor(
    10,
    10,
    0,
    TimeUnit.MILLISECONDS,
    new ArrayBlockingQueue<>(100),
    threadFactory,
    rejectionHandler
);
```

The explicit form gives you control over:

* queue capacity
* thread naming
* rejection policy
* maximum pool size
* keep-alive behavior

For production services, explicit configuration is often preferable when workload characteristics and overload behavior matter.

---

# 44. Production Configuration Example

Suppose we have an I/O-heavy payment service.

A possible configuration might look like:

```java
ThreadFactory threadFactory =
    runnable -> {
        Thread thread =
            new Thread(runnable);

        thread.setName(
            "payment-worker-" +
            thread.getId()
        );

        return thread;
    };

ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        20,
        50,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(500),
        threadFactory,
        new ThreadPoolExecutor.CallerRunsPolicy()
    );
```

The actual numbers should be derived from:

* traffic
* downstream latency
* CPU capacity
* memory limits
* dependency limits
* measured throughput
* acceptable latency

Do not treat these numbers as universal defaults.

---

# 45. ThreadPoolExecutor and Backpressure

A bounded pool can create a natural control mechanism:

```text
Incoming Work
      ↓
Bounded Queue
      ↓
Worker Capacity
      ↓
Limited Throughput
```

When capacity is exhausted:

```text
Reject
or
Caller Runs
or
Drop
or
Apply Custom Policy
```

This is preferable to allowing unlimited work to accumulate.

---

# 46. Custom Rejection Policy

You can implement your own policy:

```java
RejectedExecutionHandler handler =
    (task, executor) -> {

        System.out.println(
            "Task rejected"
        );

        // Custom handling
    };
```

For example, a system might:

* increment a metric
* log the rejection
* return an overload response
* enqueue elsewhere
* trigger fallback behavior

The correct strategy depends on whether the task is:

* critical
* retryable
* disposable
* latency-sensitive
* idempotent

---

# 47. ThreadPoolExecutor Internals

At a deeper level, `ThreadPoolExecutor` maintains:

```text
Worker count
+
Executor lifecycle state
```

in a combined internal control variable.

Conceptually:

```text
ctl
├── run state
└── worker count
```

The JDK uses atomic operations to update this state safely across multiple threads.

This is an important bridge between:

```text
ThreadPoolExecutor API
        ↓
Concurrent programming
        ↓
CAS / atomic operations
```

The implementation uses low-level concurrency techniques to coordinate worker creation, shutdown, and task execution.

---

# 48. Worker Lifecycle

A simplified worker lifecycle:

```text
Worker Created
      ↓
Get Task
      ↓
Execute Task
      ↓
Get Next Task
      ↓
Execute Task
      ↓
...
      ↓
No More Work
      ↓
Worker Terminates
```

Depending on configuration:

```text
Core Worker
    ↓
Usually retained


Non-Core Worker
    ↓
Idle for keepAliveTime
    ↓
Terminated
```

---

# 49. Key Design Trade-offs

Thread-pool configuration involves trade-offs.

### Larger Pool

Advantages:

```text
Higher concurrency
Potentially higher throughput
```

Disadvantages:

```text
More memory
More context switching
More contention
Possible downstream overload
```

### Smaller Pool

Advantages:

```text
Lower resource consumption
Better control
Less contention
```

Disadvantages:

```text
Lower concurrency
Potentially higher latency
```

### Larger Queue

Advantages:

```text
Fewer immediate rejections
Can absorb short traffic bursts
```

Disadvantages:

```text
Higher latency
Memory pressure
Can hide overload
```

### Smaller Queue

Advantages:

```text
Faster overload detection
Lower queue latency
Better backpressure
```

Disadvantages:

```text
More rejections
Less burst absorption
```

---

# 50. Important Interview Scenario

### Question

> You configure a pool with `corePoolSize = 10`, `maximumPoolSize = 100`, and an unbounded queue. Why might the pool never grow beyond 10 threads?

### Answer

Because after the core workers are active, incoming tasks are offered to the work queue.

With an unbounded queue, the queue can continue accepting tasks.

Therefore:

```text
workerCount >= corePoolSize
        ↓
queue accepts task
        ↓
no need to create additional workers
```

The pool therefore may remain at approximately 10 workers even though `maximumPoolSize` is 100.

This is one of the most important `ThreadPoolExecutor` interview concepts.

---

# 51. Another Interview Scenario

### Question

> Why can increasing the thread-pool size make performance worse?

Because more threads can result in:

```text
More context switching
+
More CPU contention
+
More lock contention
+
More cache misses
+
More downstream concurrency
```

Therefore:

```text
More Threads
    ≠
More Performance
```

The optimal configuration depends on workload and system constraints.

---

# 52. Common Interview Questions

## Basic

1. What is `ThreadPoolExecutor`?
2. Why use a thread pool?
3. What is `corePoolSize`?
4. What is `maximumPoolSize`?
5. What is `keepAliveTime`?
6. What is a `BlockingQueue` in a thread pool?
7. What is `ThreadFactory`?
8. What is `RejectedExecutionHandler`?
9. What happens when a task is submitted?
10. What happens when the queue is full?

## Intermediate

11. Explain the task submission algorithm of `ThreadPoolExecutor`.
12. Why doesn't the pool immediately create `maximumPoolSize` threads?
13. How does an unbounded queue affect `maximumPoolSize`?
14. Difference between bounded and unbounded queues?
15. What is `CallerRunsPolicy`?
16. What happens when a worker becomes idle?
17. What is `keepAliveTime`?
18. How do core threads differ from non-core threads?
19. What happens when all workers and the queue are full?
20. How do you gracefully shut down a thread pool?

## Advanced / SDE2

21. How would you size a thread pool for CPU-bound work?
22. How would you size one for I/O-bound work?
23. How would you choose queue capacity?
24. How would you design backpressure?
25. How would you prevent one workload from exhausting the executor?
26. Why should different workloads sometimes use different pools?
27. How would you monitor a production thread pool?
28. How would you debug executor starvation?
29. How would you handle rejected payment-processing tasks?
30. What happens if tasks block while waiting for tasks submitted to the same pool?

## SDE3

31. Design a production-grade executor architecture for a high-throughput backend.
32. How would you isolate CPU, database, and external API workloads?
33. How would you detect pool saturation?
34. How would you dynamically tune executor configuration?
35. How would you implement overload protection?
36. How would you decide between rejection and caller-runs backpressure?
37. How would you prevent queue growth from causing latency explosions?
38. How would you design executor metrics and alerts?
39. How would you debug a production incident caused by thread-pool exhaustion?
40. When would you choose virtual threads instead of a traditional `ThreadPoolExecutor`?

---

# 53. Key Takeaways

The most important mental model is:

```text
                 Task
                  │
                  ▼
          ThreadPoolExecutor
                  │
        ┌─────────┼─────────┐
        ▼         ▼         ▼
      Worker    Queue    Rejection
        │
        ▼
     Execute
```

Remember the submission order:

```text
1. Create core worker
        ↓
2. Queue task
        ↓
3. Create additional worker
        ↓
4. Reject task
```

More precisely:

```text
workerCount < corePoolSize
        ↓
Create worker

otherwise
        ↓
Try queue

queue full
        ↓
workerCount < maximumPoolSize?
        ↓
Create worker

otherwise
        ↓
Reject
```

And remember the key components:

```text
ThreadPoolExecutor
│
├── corePoolSize
├── maximumPoolSize
├── keepAliveTime
├── BlockingQueue
├── ThreadFactory
├── RejectedExecutionHandler
└── Worker Threads
```

Finally:

```text
Thread Pool Size
       +
Queue Capacity
       +
Rejection Policy
       +
Task Characteristics
       +
Downstream Capacity
       ↓
Overall Concurrency Behavior
```

A production thread pool is therefore not simply **"a group of threads."** It is a **concurrency-control and resource-management mechanism**.

---

## Next Topic

```text
07-Executor-Framework/
04-Thread-Pool-Internals.md
```

There we can go deeper into the actual `ThreadPoolExecutor` execution model: **workers, `ctl`, worker count, `Worker`/AQS, `getTask()`, `runWorker()`, queue interaction, interrupts, shutdown states, and how tasks actually move through the executor internally.**

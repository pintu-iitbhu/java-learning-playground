# ScheduledExecutor and CompletionService

## 1. Overview

`ScheduledExecutorService` and `CompletionService` are higher-level concurrency utilities provided by the Java Executor framework.

They solve two different problems:

| API                        | Primary Purpose                                                               |
| -------------------------- | ----------------------------------------------------------------------------- |
| `ScheduledExecutorService` | Execute tasks after a delay or periodically                                   |
| `CompletionService`        | Submit multiple asynchronous tasks and consume their results as they complete |

Both are built on top of the Executor framework and are useful when working with asynchronous, concurrent, and production-grade applications.

```text
Executor Framework
        │
        ├── Executor
        │
        ├── ExecutorService
        │
        ├── ScheduledExecutorService
        │
        └── CompletionService
```

---

# 2. ScheduledExecutorService

## 2.1 What is ScheduledExecutorService?

`ScheduledExecutorService` is an `ExecutorService` that can schedule commands to execute:

1. After a specified delay
2. Periodically at a fixed rate
3. Periodically with a fixed delay between executions

It is defined by:

```java
public interface ScheduledExecutorService extends ExecutorService
```

The most common implementation is:

```java
ScheduledThreadPoolExecutor
```

---

## 2.2 Why does it exist?

Before `ScheduledExecutorService`, developers commonly used:

```java
Thread.sleep()
```

or:

```java
java.util.Timer
```

These approaches have limitations.

For example:

```java
while (true) {
    doSomething();

    Thread.sleep(5000);
}
```

This manually manages timing and consumes a thread while sleeping.

`ScheduledExecutorService` separates:

```text
Task
 +
Scheduling
 +
Thread Management
```

and lets the executor manage worker threads.

---

# 3. Creating a ScheduledExecutorService

The recommended way is usually through `Executors`:

```java
ScheduledExecutorService scheduler =
        Executors.newScheduledThreadPool(2);
```

Example:

```java
ScheduledExecutorService scheduler =
        Executors.newScheduledThreadPool(2);

scheduler.schedule(
        () -> System.out.println("Executed"),
        5,
        TimeUnit.SECONDS
);
```

The task executes approximately 5 seconds after scheduling.

---

# 4. Scheduling a One-Time Task

Use:

```java
schedule()
```

Method:

```java
ScheduledFuture<?> schedule(
        Runnable command,
        long delay,
        TimeUnit unit
);
```

Example:

```java
ScheduledExecutorService scheduler =
        Executors.newScheduledThreadPool(1);

scheduler.schedule(
        () -> System.out.println("Hello"),
        5,
        TimeUnit.SECONDS
);
```

Execution:

```text
scheduler.schedule()
        │
        │ wait 5 seconds
        ↓
execute task
```

---

# 5. Scheduling a Callable

`ScheduledExecutorService` can also schedule a `Callable`.

```java
ScheduledFuture<String> future =
        scheduler.schedule(
                () -> "Hello",
                5,
                TimeUnit.SECONDS
        );

String result = future.get();
```

This allows delayed execution with a return value.

---

# 6. scheduleAtFixedRate()

`ScheduledExecutorService` provides:

```java
scheduleAtFixedRate()
```

Example:

```java
scheduler.scheduleAtFixedRate(
        () -> System.out.println("Running"),
        0,
        5,
        TimeUnit.SECONDS
);
```

The task attempts to execute every 5 seconds.

Conceptually:

```text
0s       5s       10s       15s
│         │         │         │
Task      Task      Task      Task
```

The period is measured from the **scheduled start time** of one execution to the scheduled start time of the next.

---

# 7. scheduleWithFixedDelay()

Another option is:

```java
scheduleWithFixedDelay()
```

Example:

```java
scheduler.scheduleWithFixedDelay(
        () -> {
            System.out.println("Running");
        },
        0,
        5,
        TimeUnit.SECONDS
);
```

Here, the next execution waits for the previous execution to finish and then waits for the configured delay.

Example:

```text
Task starts
    │
    ├──── Task execution: 3s ────┤
                                  │
                                  ├── Delay: 5s ──┤
                                                   │
                                                Next task
```

Therefore:

```text
Fixed Rate
    → based on scheduled execution times

Fixed Delay
    → based on completion of previous execution
```

---

# 8. Fixed Rate vs Fixed Delay

This is a common interview question.

| Feature           | Fixed Rate               | Fixed Delay                                  |
| ----------------- | ------------------------ | -------------------------------------------- |
| API               | `scheduleAtFixedRate()`  | `scheduleWithFixedDelay()`                   |
| Reference point   | Previous scheduled start | Previous completion                          |
| Long-running task | Can affect schedule      | Naturally waits                              |
| Good for          | Regular periodic tasks   | Tasks where spacing after completion matters |

Example:

```java
scheduleAtFixedRate(task, 0, 10, TimeUnit.SECONDS);
```

Conceptually:

```text
0s   10s   20s   30s
│     │     │     │
T     T     T     T
```

Whereas:

```java
scheduleWithFixedDelay(task, 0, 10, TimeUnit.SECONDS);
```

may behave like:

```text
Task: 0s → 4s
             │
          10s delay
             │
             ↓
Task: 14s → 18s
             │
          10s delay
             │
             ↓
Task: 28s → ...
```

---

# 9. What Happens When a Periodic Task Takes Too Long?

Suppose:

```java
scheduler.scheduleAtFixedRate(
        task,
        0,
        5,
        TimeUnit.SECONDS
);
```

but:

```text
Task execution = 8 seconds
Period = 5 seconds
```

The executor does not create overlapping executions of the same periodic task.

The next execution occurs after the previous execution completes, subject to the scheduling semantics.

Therefore, periodic scheduling does **not** automatically mean:

```text
Task A
Task A
Task A
```

running simultaneously.

If you require multiple concurrent executions of work, you generally need a different design.

---

# 10. Exceptions in Periodic Tasks

One important behavior:

If a periodic task throws an exception, subsequent executions of that periodic task are suppressed.

Example:

```java
scheduler.scheduleAtFixedRate(
        () -> {
            throw new RuntimeException("Failure");
        },
        0,
        5,
        TimeUnit.SECONDS
);
```

The task will not continue executing periodically after the uncaught exception.

Therefore, production periodic tasks should generally handle expected exceptions.

Example:

```java
scheduler.scheduleAtFixedRate(
        () -> {
            try {
                performTask();
            } catch (Exception e) {
                log.error("Scheduled task failed", e);
            }
        },
        0,
        5,
        TimeUnit.SECONDS
);
```

---

# 11. ScheduledFuture

Scheduling methods return a `ScheduledFuture`.

Example:

```java
ScheduledFuture<?> future =
        scheduler.schedule(
                () -> System.out.println("Hello"),
                10,
                TimeUnit.SECONDS
        );
```

`ScheduledFuture` allows us to:

* Check completion
* Cancel the task
* Retrieve the result for `Callable`
* Inspect cancellation status

Example:

```java
future.cancel(false);
```

---

# 12. Cancelling Scheduled Tasks

A scheduled task can be cancelled:

```java
future.cancel(false);
```

or:

```java
future.cancel(true);
```

The parameter controls whether interruption should be attempted.

```text
cancel(false)
    ↓
Do not interrupt running task

cancel(true)
    ↓
Attempt to interrupt running task
```

Important:

> `cancel(true)` does not forcibly kill a thread.

It only requests interruption.

The task must cooperate with interruption.

---

# 13. Shutting Down Scheduled Executors

Always shut down an executor when it is no longer required.

```java
scheduler.shutdown();
```

For immediate shutdown:

```java
scheduler.shutdownNow();
```

Graceful shutdown:

```text
shutdown()
    ↓
Stop accepting new tasks
    ↓
Existing tasks continue
    ↓
Executor terminates
```

Immediate shutdown:

```text
shutdownNow()
    ↓
Attempt to interrupt running tasks
    ↓
Return tasks that never started
```

---

# 14. ScheduledExecutorService vs Timer

`Timer` is an older scheduling mechanism.

Modern applications generally prefer:

```java
ScheduledExecutorService
```

because it integrates with the Executor framework and provides better concurrency capabilities.

| Feature              | Timer               | ScheduledExecutorService |
| -------------------- | ------------------- | ------------------------ |
| Thread model         | Single timer thread | Thread pool              |
| Executor integration | No                  | Yes                      |
| Concurrent tasks     | Limited             | Yes                      |
| Exception isolation  | Poorer              | Better                   |
| Modern Java choice   | Usually no          | Yes                      |

---

# 15. What is CompletionService?

`CompletionService` solves a different problem.

Suppose we submit:

```text
Task A → 10 seconds
Task B → 2 seconds
Task C → 5 seconds
```

If we retrieve results in submission order:

```text
A → wait 10 sec
B → already finished
C → already finished
```

We unnecessarily wait for A before processing B and C.

`CompletionService` allows us to consume tasks in **completion order**.

```text
Task A → 10 sec
Task B → 2 sec
Task C → 5 sec

Completion order:

B
C
A
```

---

# 16. Creating CompletionService

The standard implementation is:

```java
ExecutorCompletionService
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(3);

CompletionService<String> completionService =
        new ExecutorCompletionService<>(executor);
```

---

# 17. Submitting Tasks to CompletionService

```java
completionService.submit(
        () -> "Task A"
);

completionService.submit(
        () -> "Task B"
);

completionService.submit(
        () -> "Task C"
);
```

Each submission returns a `Future`.

```java
Future<String> future =
        completionService.submit(() -> "Result");
```

---

# 18. Taking Completed Results

The key method is:

```java
take()
```

Example:

```java
Future<String> future =
        completionService.take();

String result = future.get();
```

`take()` waits until a task has completed.

The important point is:

> `take()` returns the next completed task, not necessarily the next submitted task.

---

# 19. take() vs poll()

`CompletionService` provides:

```java
take()
poll()
poll(timeout, unit)
```

### `take()`

Blocks until a completed task is available.

```java
Future<Result> future =
        completionService.take();
```

### `poll()`

Returns immediately.

```java
Future<Result> future =
        completionService.poll();
```

If no task has completed:

```java
future == null
```

### Timed poll

```java
Future<Result> future =
        completionService.poll(
                5,
                TimeUnit.SECONDS
        );
```

This waits up to 5 seconds.

---

# 20. CompletionService Execution Model

Internally, the model is conceptually:

```text
                    Executor
                       │
       ┌───────────────┼───────────────┐
       ↓               ↓               ↓
    Task A           Task B           Task C
       │               │               │
       │             Done              │
       │               │               │
       │               ↓               │
       │        Completion Queue       │
       │               │               │
       │               ↓               │
       └──────────── take() ───────────┘
                       │
                       ↓
                 Completed Future
```

`ExecutorCompletionService` wraps submitted tasks so that when they complete, their corresponding `Future` is placed into a completion queue.

---

# 21. Why CompletionService is Useful

Consider:

```text
100 independent tasks
```

with different execution times.

Without `CompletionService`:

```text
Submit all
     ↓
Wait for Future 1
     ↓
Wait for Future 2
     ↓
Wait for Future 3
...
```

With `CompletionService`:

```text
Submit all
     ↓
Take completed result
     ↓
Process immediately
     ↓
Take next completed result
     ↓
Process immediately
```

This improves responsiveness when results are independently useful.

---

# 22. Example: CompletionService

```java
ExecutorService executor =
        Executors.newFixedThreadPool(3);

CompletionService<String> completionService =
        new ExecutorCompletionService<>(executor);

for (int i = 1; i <= 5; i++) {

    int taskId = i;

    completionService.submit(() -> {
        Thread.sleep(taskId * 1000L);
        return "Task " + taskId + " completed";
    });
}

for (int i = 0; i < 5; i++) {

    Future<String> future =
            completionService.take();

    System.out.println(future.get());
}

executor.shutdown();
```

The results are consumed according to completion order.

---

# 23. CompletionService vs Future List

Without `CompletionService`:

```java
List<Future<String>> futures = new ArrayList<>();

for (...) {
    futures.add(executor.submit(task));
}

for (Future<String> future : futures) {
    System.out.println(future.get());
}
```

Potential problem:

```text
Future 1 → slow
Future 2 → fast
Future 3 → fast
```

The application waits for Future 1 before processing 2 and 3.

With `CompletionService`:

```java
for (...) {
    completionService.submit(task);
}

for (...) {
    Future<String> future =
            completionService.take();

    System.out.println(future.get());
}
```

Results are processed as they become available.

---

# 24. CompletionService vs CompletableFuture

These APIs solve related but different problems.

| Feature                               | CompletionService | CompletableFuture          |
| ------------------------------------- | ----------------- | -------------------------- |
| Main abstraction                      | `Future`          | `CompletableFuture`        |
| Consume completed tasks               | Excellent         | Possible                   |
| Async composition                     | Limited           | Excellent                  |
| Chaining                              | No                | Yes                        |
| Combining operations                  | Limited           | Excellent                  |
| Callback style                        | Limited           | Excellent                  |
| Simple task fan-out                   | Excellent         | Excellent                  |
| Result processing by completion order | Excellent         | Requires additional design |

Use `CompletionService` when the primary requirement is:

> "Submit many independent tasks and process their results as they finish."

Use `CompletableFuture` when the requirement involves:

> "Compose, combine, transform, recover, and coordinate asynchronous operations."

---

# 25. ScheduledExecutorService vs CompletionService

These APIs should not be confused.

```text
ScheduledExecutorService
        ↓
"When should this task execute?"

CompletionService
        ↓
"Which submitted task has completed?"
```

| Concern             | ScheduledExecutorService | CompletionService         |
| ------------------- | ------------------------ | ------------------------- |
| Scheduling          | Yes                      | No                        |
| Delayed execution   | Yes                      | No                        |
| Periodic execution  | Yes                      | No                        |
| Completion ordering | No                       | Yes                       |
| Result collection   | Via Future               | Via completion queue      |
| Main use case       | Scheduling               | Consuming completed tasks |

---

# 26. Combining ScheduledExecutorService and CompletionService

They can be combined in real systems.

Example architecture:

```text
ScheduledExecutorService
          │
          │ periodically trigger
          ↓
     Task Producer
          │
          ↓
 CompletionService
          │
     ┌────┼────┐
     ↓    ↓    ↓
   Task  Task  Task
     │    │    │
     └────┼────┘
          ↓
   Completion Queue
          │
          ↓
    Result Processor
```

For example:

```text
Every 1 minute
      ↓
Fetch pending jobs
      ↓
Submit jobs to worker pool
      ↓
Process results as workers finish
```

---

# 27. Production Example

Imagine a payment system that needs to query multiple external services:

```text
Payment Request
       │
       ├── Bank API
       ├── Fraud Service
       ├── Rewards Service
       └── Customer Service
```

Each operation may have different latency.

```text
Bank API        → 800ms
Fraud Service   → 200ms
Rewards Service → 500ms
Customer API    → 300ms
```

With a completion-oriented design:

```text
Fraud Service
     ↓
completed first
     ↓
process result immediately

Customer Service
     ↓
completed
     ↓
process result

Rewards
     ↓
completed
```

You don't necessarily need to wait for tasks in submission order.

---

# 28. Important Thread-Safety Considerations

`ScheduledExecutorService` and `CompletionService` are designed for concurrent use, but the tasks themselves still need to be thread-safe.

For example:

```java
int counter = 0;

executor.submit(() -> counter++);
```

Multiple tasks accessing shared mutable state can still cause race conditions.

Using an executor does **not** automatically make your application thread-safe.

```text
Executor
    ≠
Thread Safety
```

Thread safety must still be designed explicitly.

---

# 29. Common Mistakes

## Mistake 1: Creating a new scheduler for every task

Bad:

```java
Executors.newScheduledThreadPool(1)
```

for every scheduled task.

Prefer sharing an appropriately sized scheduler.

---

## Mistake 2: Forgetting shutdown

Bad:

```java
ScheduledExecutorService scheduler =
        Executors.newScheduledThreadPool(2);

// use scheduler
```

without eventually shutting it down.

Prefer:

```java
scheduler.shutdown();
```

---

## Mistake 3: Assuming fixed-rate tasks overlap

Developers sometimes assume:

```java
scheduleAtFixedRate()
```

automatically creates a new thread for every invocation.

It does not.

Scheduling and concurrency are different concerns.

---

## Mistake 4: Ignoring exceptions

A periodic task that throws an exception can stop subsequent executions.

Always consider exception handling around recurring production work.

---

## Mistake 5: Calling `get()` on Futures in submission order

This defeats much of the benefit of `CompletionService`.

Bad:

```java
for (Future<?> future : futures) {
    future.get();
}
```

when results should be consumed as they complete.

Prefer:

```java
for (...) {
    Future<?> future =
            completionService.take();

    future.get();
}
```

---

## Mistake 6: Using ScheduledExecutorService as a distributed scheduler

`ScheduledExecutorService` is local to the JVM.

If your application has:

```text
10 application instances
```

and each instance schedules:

```text
Daily payment reconciliation
```

you may accidentally execute the task 10 times.

For distributed scheduling, additional coordination is required.

Examples include:

* Distributed locks
* Leader election
* Database-based scheduling
* Message queues
* External schedulers

---

# 30. Performance Considerations

## ScheduledExecutorService

Important factors:

```text
Number of scheduler threads
        ↓
Task execution time
        ↓
Queue growth
        ↓
Task latency
```

If scheduled tasks perform blocking I/O for long periods, a small scheduler pool can become saturated.

---

## CompletionService

Important factors:

```text
Worker pool size
        ↓
Task execution time
        ↓
Completion queue
        ↓
Result processing speed
```

If result processing is slower than task completion, the completion queue can accumulate completed tasks.

---

# 31. ScheduledThreadPoolExecutor

`ScheduledThreadPoolExecutor` is the primary implementation of `ScheduledExecutorService`.

```java
ScheduledThreadPoolExecutor executor =
        new ScheduledThreadPoolExecutor(4);
```

It combines:

```text
Thread Pool
+
Scheduling
```

with delayed and periodic task support.

---

# 32. Important ScheduledThreadPoolExecutor Detail

`ScheduledThreadPoolExecutor` uses a delay-based work queue.

Tasks become eligible for execution when their delay expires.

Conceptually:

```text
Delayed Task
     ↓
Delay Queue
     ↓
Delay expires
     ↓
Worker becomes eligible
     ↓
Task executes
```

This is different from a normal FIFO queue.

---

# 33. Periodic Task Semantics

There is an important distinction:

### Fixed rate

```text
scheduleAtFixedRate()
```

Attempts to maintain a regular schedule.

### Fixed delay

```text
scheduleWithFixedDelay()
```

maintains a delay after each completed execution.

Think:

```text
Fixed Rate:

|---T---|---T---|---T---|
    10s     10s     10s


Fixed Delay:

|---T---|----10s----|---T---|----10s----|
```

---

# 34. Interview Perspective

## Basic

### Q1. What is ScheduledExecutorService?

It is an ExecutorService that supports delayed and periodic task execution.

### Q2. What is CompletionService?

It allows submitted asynchronous tasks to be consumed in the order in which they complete.

### Q3. Difference between scheduleAtFixedRate and scheduleWithFixedDelay?

`FixedRate` is based on scheduled execution times, while `FixedDelay` waits for the previous execution to complete before applying the next delay.

---

## Intermediate

### Q4. What happens if a scheduled periodic task throws an exception?

Subsequent executions of that periodic task are suppressed unless the exception is handled.

### Q5. Why use CompletionService instead of a list of Futures?

Because `CompletionService` lets you consume completed results without waiting for earlier, slower tasks.

### Q6. What is the difference between `take()` and `poll()`?

`take()` blocks until a completed task is available. `poll()` returns immediately if none is available.

---

## Advanced

### Q7. How does ExecutorCompletionService work internally?

It wraps submitted tasks so that when they complete, their `Future` is placed into a completion queue. Consumers retrieve completed futures from that queue.

### Q8. Can ScheduledExecutorService execute multiple tasks concurrently?

Yes. Multiple worker threads can execute different scheduled tasks concurrently if the scheduler has sufficient pool capacity.

### Q9. Does scheduleAtFixedRate guarantee exact execution timing?

No. It attempts to maintain the specified schedule, but execution can be delayed because of thread availability, task execution time, JVM scheduling, OS scheduling, and resource contention.

---

## SDE2 / SDE3

### Q10. How would you design a production job scheduler using ScheduledExecutorService?

Consider:

```text
Task registration
Task persistence
Retries
Timeouts
Idempotency
Failure handling
Metrics
Logging
Graceful shutdown
Multiple application instances
Distributed locking
Misfire handling
Backpressure
```

### Q11. Why might ScheduledExecutorService be inappropriate for distributed scheduling?

Because scheduling is local to each JVM. Multiple application instances can execute the same scheduled task independently.

### Q12. How would you process 10,000 independent tasks and consume results as soon as possible?

A common approach:

```text
Bounded Thread Pool
        ↓
CompletionService
        ↓
Submit tasks
        ↓
take()
        ↓
Process completed results
```

The exact pool size and queue capacity depend on whether the workload is CPU-bound or I/O-bound.

---

# 35. Common Interview Traps

### Trap 1

> "Fixed rate means a new thread runs every period."

Incorrect.

Scheduling frequency and thread creation are separate concepts.

---

### Trap 2

> "CompletionService executes tasks concurrently."

Not by itself.

The underlying `Executor` determines how tasks are executed.

```text
CompletionService
        +
Executor
```

---

### Trap 3

> "`cancel(true)` kills the task."

Incorrect.

It requests interruption.

The task must respond appropriately.

---

### Trap 4

> "ScheduledExecutorService is a distributed scheduler."

Incorrect.

It schedules tasks within a JVM.

---

### Trap 5

> "CompletionService guarantees result order."

Incorrect.

It provides **completion order**, not submission order.

---

# 36. Real-World Use Cases

## ScheduledExecutorService

Common use cases:

* Periodic cache refresh
* Retry scheduling
* Background cleanup
* Metrics collection
* Health checks
* Token refresh
* Session cleanup
* Polling
* Delayed notifications
* Periodic reconciliation

---

## CompletionService

Common use cases:

* Parallel API calls
* Batch processing
* Parallel database operations
* Fan-out/fan-in workloads
* Parallel file processing
* Search across multiple sources
* Parallel validation
* Worker result aggregation

---

# 37. Key Design Principles

Remember these distinctions:

```text
ScheduledExecutorService
        ↓
"When should work execute?"

ExecutorService
        ↓
"How should work be executed?"

CompletionService
        ↓
"Which completed result should I consume next?"

CompletableFuture
        ↓
"How should asynchronous operations be composed?"
```

These are complementary abstractions rather than replacements for one another.

---

# 38. Quick Comparison

| API                        | Primary Responsibility         |
| -------------------------- | ------------------------------ |
| `Thread`                   | Direct thread management       |
| `Executor`                 | Task execution abstraction     |
| `ExecutorService`          | Task execution + lifecycle     |
| `ScheduledExecutorService` | Delayed/periodic execution     |
| `ThreadPoolExecutor`       | Configurable worker pool       |
| `CompletionService`        | Consume completed task results |
| `CompletableFuture`        | Async composition              |
| `ForkJoinPool`             | Parallel recursive workloads   |

---

# 39. Mental Model

The easiest way to remember the Executor ecosystem:

```text
                    Executor
                       │
                       ↓
                ExecutorService
                       │
             ┌─────────┴─────────┐
             ↓                   ↓
      ThreadPoolExecutor   ScheduledExecutor
             │                   │
             │                   ├── schedule()
             │                   ├── fixed rate
             │                   └── fixed delay
             │
             ↓
       Worker Threads
             │
             ↓
        Execute Tasks


CompletionService
       │
       ↓
   Executor
       │
       ↓
  Submit Tasks
       │
       ↓
 Completed Tasks
       │
       ↓
 Completion Queue
       │
       ↓
   take() / poll()
```

---

# 40. Key Takeaways

* `ScheduledExecutorService` is used for delayed and periodic execution.
* `schedule()` executes a task once after a delay.
* `scheduleAtFixedRate()` schedules recurring execution based on a fixed rate.
* `scheduleWithFixedDelay()` waits for task completion and then applies the delay.
* `ScheduledFuture` represents a scheduled task and supports cancellation.
* Exceptions in periodic tasks can suppress future executions.
* `CompletionService` allows results to be consumed in completion order.
* `ExecutorCompletionService` is the standard implementation.
* `take()` blocks until a completed task is available.
* `poll()` does not block.
* `CompletionService` is particularly useful for fan-out/fan-in workloads.
* `CompletionService` does not itself determine how tasks execute; the underlying executor does.
* `ScheduledExecutorService` is JVM-local and is not inherently a distributed scheduler.
* `CompletableFuture` is generally better when asynchronous operations need composition and chaining.
* Always consider shutdown, cancellation, exceptions, backpressure, and resource limits in production systems.

---

# 41. Further Topics to Study

This topic connects directly to:

```text
ThreadPoolExecutor
        ↓
Thread Pool Internals
        ↓
Thread Pool Sizing
        ↓
BlockingQueue
        ↓
CompletableFuture
        ↓
ForkJoinPool
        ↓
Virtual Threads
        ↓
Concurrency Design Patterns
        ↓
Distributed System Scheduling
```

Recommended next files:

```text
07-Executor-Framework/
├── 01-Executor-and-ExecutorService.md
├── 02-Runnable-Callable-and-Future.md
├── 03-ThreadPoolExecutor.md
├── 04-Thread-Pool-Internals.md
├── 05-Thread-Pool-Sizing-and-Configuration.md
└── 06-ScheduledExecutor-and-CompletionService.md
```

> **Core interview distinction:**
> `ScheduledExecutorService` answers **when work should run**, while `CompletionService` answers **which completed result should be processed next**.

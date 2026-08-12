# Executor and ExecutorService

> **Package:** `java.util.concurrent`

## 1. Overview

The **Executor Framework** provides a higher-level abstraction for executing tasks asynchronously without requiring application code to manually create, start, and manage individual threads.

Instead of:

```java
Thread thread = new Thread(task);
thread.start();
```

we can separate:

* **What should be executed?** → `Runnable` / `Callable`
* **Who executes it?** → `Executor`
* **How is execution managed?** → `ExecutorService`
* **How are threads reused?** → Thread Pool

The fundamental idea is:

```text
Task
  ↓
Executor
  ↓
Thread
  ↓
Execution
```

This separation is one of the most important foundations of modern Java concurrency.

---

# 2. Why Do We Need the Executor Framework?

Creating threads manually has several problems.

## Manual Thread Creation

```java
for (int i = 0; i < 1000; i++) {
    Thread thread = new Thread(() -> {
        processTask();
    });

    thread.start();
}
```

This approach gives the application direct responsibility for:

* creating threads
* starting threads
* managing thread lifetime
* controlling concurrency
* handling task submission
* preventing excessive thread creation
* shutting threads down

Creating one thread per task can become expensive.

### Problems

```text
Too many tasks
     ↓
Too many threads
     ↓
Memory consumption
     ↓
Context switching
     ↓
CPU contention
     ↓
Performance degradation
```

The Executor Framework separates **task submission** from **task execution**.

---

# 3. Core Idea

Instead of creating a thread for every task:

```text
Application
    |
    | submit task
    ↓
Executor
    |
    ↓
Worker Thread
    |
    ↓
Execute Task
```

With a thread pool:

```text
                    ┌── Worker Thread 1
                    │
Tasks → Executor →  ├── Worker Thread 2
                    │
                    ├── Worker Thread 3
                    │
                    └── Worker Thread 4
```

The threads can be reused for many tasks.

---

# 4. Executor

`Executor` is the most basic abstraction in the Executor Framework.

```java
public interface Executor {
    void execute(Runnable command);
}
```

Its primary responsibility is:

> Accept a task and arrange for it to execute.

Example:

```java
Executor executor = command -> {
    new Thread(command).start();
};

executor.execute(() -> {
    System.out.println("Task executed");
});
```

The important point is that `Executor` does not prescribe **how** the task must execute.

An implementation could:

* execute the task immediately
* create a new thread
* reuse an existing thread
* submit it to a queue
* execute it using a thread pool

---

# 5. Executor vs Thread

With a `Thread`, the programmer explicitly controls the thread:

```java
Thread thread = new Thread(task);
thread.start();
```

With an `Executor`, the programmer submits a task:

```java
executor.execute(task);
```

The Executor decides how that task is executed.

### Responsibility Comparison

| Concern              | `Thread`    | `Executor`              |
| -------------------- | ----------- | ----------------------- |
| Define task          | Yes         | Yes                     |
| Create thread        | Application | Executor                |
| Start thread         | Application | Executor                |
| Reuse threads        | Manual      | Executor implementation |
| Limit concurrency    | Manual      | Executor implementation |
| Task queue           | Manual      | Executor implementation |
| Lifecycle management | Manual      | Executor implementation |

The key abstraction is:

```text
Thread-oriented programming
        ↓
"Create a thread"

Executor-oriented programming
        ↓
"Submit a task"
```

---

# 6. ExecutorService

`ExecutorService` extends `Executor`.

Conceptually:

```text
Executor
   │
   └── ExecutorService
```

`Executor` mainly provides task submission:

```java
void execute(Runnable command);
```

`ExecutorService` adds lifecycle management and task submission APIs that provide results and cancellation.

Important methods include:

```java
void shutdown();

List<Runnable> shutdownNow();

boolean isShutdown();

boolean isTerminated();

boolean awaitTermination(
    long timeout,
    TimeUnit unit
);

<T> Future<T> submit(Callable<T> task);

Future<?> submit(Runnable task);

<T> Future<T> submit(
    Runnable task,
    T result
);
```

---

# 7. ExecutorService Responsibilities

An `ExecutorService` manages the lifecycle of asynchronous task execution.

Its responsibilities include:

1. accepting tasks
2. executing tasks
3. managing worker threads
4. returning task results through `Future`
5. supporting task cancellation
6. shutting down execution
7. waiting for termination

---

# 8. Creating an ExecutorService

The `Executors` utility class provides factory methods for common executor configurations.

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);
```

Now we can submit tasks:

```java
executor.submit(() -> {
    System.out.println("Task executed");
});
```

The application does not need to manually create four threads.

Conceptually:

```text
ExecutorService
      |
      +--- Worker Thread
      +--- Worker Thread
      +--- Worker Thread
      +--- Worker Thread
```

---

# 9. execute()

`execute()` comes from `Executor`.

```java
executor.execute(() -> {
    System.out.println("Processing task");
});
```

It accepts a `Runnable`.

```java
void execute(Runnable command);
```

There is no return value.

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(2);

executor.execute(() -> {
    System.out.println(
        Thread.currentThread().getName()
    );
});
```

---

# 10. submit()

`ExecutorService` provides `submit()`.

```java
Future<?> future = executor.submit(() -> {
    System.out.println("Processing task");
});
```

Unlike `execute()`, `submit()` returns a `Future`.

This allows the caller to:

* wait for completion
* retrieve a result
* detect exceptions
* cancel the task

---

# 11. execute() vs submit()

This is a common interview question.

| Feature            | `execute()`                  | `submit()`                   |
| ------------------ | ---------------------------- | ---------------------------- |
| Defined by         | `Executor`                   | `ExecutorService`            |
| Accepts            | `Runnable`                   | `Runnable` / `Callable`      |
| Return value       | None                         | `Future`                     |
| Result retrieval   | No                           | Yes                          |
| Cancellation       | No direct handle             | Yes through `Future`         |
| Exception handling | Uncaught exception mechanism | Exception stored in `Future` |

Example:

```java
executor.execute(() -> {
    throw new RuntimeException("Failure");
});
```

With `submit()`:

```java
Future<?> future = executor.submit(() -> {
    throw new RuntimeException("Failure");
});

try {
    future.get();
} catch (ExecutionException e) {
    System.out.println(
        "Task failed: " + e.getCause()
    );
}
```

A very important point:

> Calling `submit()` does not automatically throw the task's exception to the submitting thread.

The exception is captured by the `Future` and becomes observable when appropriate, such as through `get()`.

---

# 12. Runnable vs Callable

`Runnable` represents a task that does not return a result.

```java
Runnable task = () -> {
    System.out.println("Processing");
};
```

`Callable<T>` represents a task that returns a result and may throw checked exceptions.

```java
Callable<Integer> task = () -> {
    return 42;
};
```

Submitting a `Callable`:

```java
Future<Integer> future =
        executor.submit(task);
```

Retrieve the result:

```java
Integer result = future.get();
```

Conceptually:

```text
Runnable
   ↓
Task
   ↓
No result


Callable<T>
   ↓
Task
   ↓
Result<T>
```

---

# 13. Future

A `Future` represents the result of an asynchronous computation.

Example:

```java
Future<Integer> future =
        executor.submit(() -> {
            return 100;
        });
```

The task executes asynchronously.

Later:

```java
Integer result = future.get();
```

`get()` waits if the task has not completed.

---

# 14. Important Future Operations

### get()

```java
T result = future.get();
```

Waits indefinitely until the task completes.

---

### Timed get()

```java
T result = future.get(
    2,
    TimeUnit.SECONDS
);
```

Waits only for the specified duration.

Possible exception:

```java
TimeoutException
```

---

### isDone()

```java
if (future.isDone()) {
    System.out.println("Completed");
}
```

Returns whether the task completed.

---

### isCancelled()

```java
if (future.isCancelled()) {
    System.out.println("Cancelled");
}
```

---

### cancel()

```java
future.cancel(true);
```

Requests cancellation.

The boolean determines whether the executing thread should be interrupted if the task has already started.

Important:

> `cancel(true)` does not forcibly kill a thread.

The task must cooperate with interruption.

---

# 15. ExecutorService Lifecycle

An `ExecutorService` has a lifecycle.

```text
Created
   ↓
Running
   ↓
Shutdown Requested
   ↓
Tasks Complete
   ↓
Terminated
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);

executor.submit(task1);
executor.submit(task2);

executor.shutdown();
```

---

# 16. shutdown()

```java
executor.shutdown();
```

`shutdown()` performs an **orderly shutdown**.

It means:

* no new tasks are accepted
* previously submitted tasks are allowed to complete

Conceptually:

```text
Running
   ↓
shutdown()
   ↓
Reject new tasks
   ↓
Finish existing tasks
   ↓
Terminate
```

Example:

```java
executor.shutdown();

try {
    executor.awaitTermination(
        10,
        TimeUnit.SECONDS
    );
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

# 17. shutdownNow()

```java
List<Runnable> pending =
        executor.shutdownNow();
```

`shutdownNow()` attempts to stop currently executing tasks and returns tasks that were waiting in the queue.

Important:

> `shutdownNow()` is a best-effort operation, not a guaranteed forceful termination.

Typically it:

1. prevents new tasks
2. interrupts worker threads
3. returns tasks that never started

Tasks must cooperate with interruption for prompt termination.

---

# 18. shutdown() vs shutdownNow()

| Feature                 | `shutdown()`      | `shutdownNow()`       |
| ----------------------- | ----------------- | --------------------- |
| Accept new tasks        | No                | No                    |
| Existing tasks          | Allowed to finish | Attempts interruption |
| Queued tasks            | Executed          | Returned              |
| Interrupt running tasks | No                | Yes                   |
| Graceful                | Yes               | Best effort           |

Prefer:

```java
shutdown()
```

for graceful application shutdown.

Use:

```java
shutdownNow()
```

when an urgent cancellation policy is required.

---

# 19. isShutdown()

```java
executor.isShutdown();
```

Returns `true` after shutdown has been initiated.

Important distinction:

```text
isShutdown()
```

means:

> Shutdown has been requested.

It does **not** necessarily mean all tasks have finished.

---

# 20. isTerminated()

```java
executor.isTerminated();
```

Returns `true` when:

* shutdown has occurred
* all tasks have completed
* worker threads have terminated

Therefore:

```text
isShutdown()
        ≠
isTerminated()
```

Example:

```text
shutdown()
    ↓
isShutdown() == true
    ↓
Tasks still executing
    ↓
Tasks finish
    ↓
isTerminated() == true
```

---

# 21. awaitTermination()

```java
executor.awaitTermination(
    30,
    TimeUnit.SECONDS
);
```

This allows the calling thread to wait for executor termination.

Example:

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

This is a common graceful-shutdown pattern.

---

# 22. Complete Lifecycle Example

```java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ExecutorExample {

    public static void main(String[] args)
            throws InterruptedException {

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        for (int i = 0; i < 10; i++) {

            int taskId = i;

            executor.submit(() -> {
                System.out.println(
                    "Processing task " + taskId
                    + " on "
                    + Thread.currentThread().getName()
                );
            });
        }

        executor.shutdown();

        if (!executor.awaitTermination(
                30,
                TimeUnit.SECONDS)) {

            executor.shutdownNow();
        }
    }
}
```

---

# 23. What Happens Internally?

Consider:

```java
executor.submit(task);
```

A simplified flow is:

```text
Application
    |
    | submit(task)
    ↓
ExecutorService
    |
    ↓
Task Submission
    |
    ↓
Work Queue
    |
    ↓
Worker Thread
    |
    ↓
Execute Task
```

For a thread pool:

```text
                  ┌──────────────┐
                  │   Executor   │
                  └──────┬───────┘
                         │
                         ↓
                  ┌──────────────┐
                  │ Work Queue   │
                  └──────┬───────┘
                         │
             ┌───────────┼───────────┐
             ↓           ↓           ↓
          Worker 1    Worker 2    Worker 3
             │           │           │
             ↓           ↓           ↓
           Task        Task        Task
```

The exact behavior depends on the executor implementation.

This becomes particularly important when studying:

`ThreadPoolExecutor`.

---

# 24. Executors Factory Methods

The `Executors` class provides convenient factory methods.

Common examples include:

```java
Executors.newFixedThreadPool(4);

Executors.newSingleThreadExecutor();

Executors.newCachedThreadPool();

Executors.newScheduledThreadPool(4);

Executors.newSingleThreadScheduledExecutor();

Executors.newVirtualThreadPerTaskExecutor();
```

These should be understood conceptually, but production systems often benefit from explicitly configuring `ThreadPoolExecutor` rather than blindly relying on convenience factories.

---

# 25. Single-Thread Executor

```java
ExecutorService executor =
        Executors.newSingleThreadExecutor();
```

Conceptually:

```text
Task 1 ─┐
Task 2 ─┤
Task 3 ─┼──→ Single Worker Thread
Task 4 ─┤
Task 5 ─┘
```

Tasks execute sequentially.

Useful when:

* tasks must be processed one at a time
* ordering matters
* a single background worker is sufficient

It provides serialization of task execution, but it does **not** automatically make shared state safe in every design.

---

# 26. Fixed Thread Pool

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);
```

Conceptually:

```text
             ┌── Worker 1
Queue ───────┼── Worker 2
             ├── Worker 3
             └── Worker 4
```

The number of worker threads remains fixed.

Useful for controlled concurrency.

However, the appropriate pool size depends on workload characteristics.

---

# 27. Cached Thread Pool

```java
ExecutorService executor =
        Executors.newCachedThreadPool();
```

Designed for workloads with many short-lived asynchronous tasks.

It can create additional threads when necessary and reuse idle threads.

Because it can potentially create a large number of threads, it should not be selected blindly for production workloads.

---

# 28. Scheduled Executor

```java
ScheduledExecutorService executor =
        Executors.newScheduledThreadPool(2);
```

It supports delayed and periodic execution.

Example:

```java
executor.schedule(
    () -> System.out.println("Executed"),
    5,
    TimeUnit.SECONDS
);
```

Periodic execution:

```java
executor.scheduleAtFixedRate(
    () -> performHealthCheck(),
    0,
    10,
    TimeUnit.SECONDS
);
```

This topic is covered more deeply in:

```text
07-Executor-Framework/
06-ScheduledExecutor-and-CompletionService.md
```

---

# 29. Executor Does Not Mean Thread Pool

A very important conceptual distinction:

> `Executor` is an abstraction, not a thread pool.

For example:

```java
Executor executor =
        command -> new Thread(command).start();
```

This is an `Executor`, but it is not a thread pool.

A thread pool is simply one possible implementation strategy.

```text
Executor
   │
   ├── New Thread per Task
   │
   ├── Single Worker
   │
   ├── Fixed Thread Pool
   │
   ├── Cached Thread Pool
   │
   └── Custom Thread Pool
```

---

# 30. Executor vs ExecutorService

| Feature                | Executor      | ExecutorService |
| ---------------------- | ------------- | --------------- |
| Task execution         | Yes           | Yes             |
| `execute()`            | Yes           | Yes             |
| `submit()`             | No            | Yes             |
| `Future` support       | No            | Yes             |
| Shutdown               | No            | Yes             |
| Cancellation           | No direct API | Yes             |
| Lifecycle management   | No            | Yes             |
| Result-producing tasks | No            | Yes             |

Think of:

```text
Executor
    ↓
Basic task execution abstraction

ExecutorService
    ↓
Task execution
+
Lifecycle
+
Results
+
Cancellation
```

---

# 31. Important Design Principle

The Executor Framework separates:

```text
Task
```

from:

```text
Execution Policy
```

For example:

```java
Runnable task = () -> processPayment();
```

The task does not need to know whether it will run on:

```text
Thread
Fixed Thread Pool
Cached Thread Pool
ForkJoinPool
Virtual Thread
Custom Executor
```

The caller chooses the execution mechanism.

This separation improves:

* maintainability
* testability
* scalability
* resource management
* architectural flexibility

---

# 32. Production Considerations

When using an executor in a real backend service, consider:

### 1. Pool Size

Too few threads:

```text
Low concurrency
↓
Poor throughput
```

Too many:

```text
Context switching
+
Contention
+
Memory usage
↓
Poor performance
```

### 2. Queue Size

An unbounded queue can hide overload.

```text
Traffic spike
    ↓
Tasks accumulate
    ↓
Queue grows
    ↓
Memory pressure
```

### 3. Rejection Policy

What happens when the executor cannot accept more work?

This becomes important with `ThreadPoolExecutor`.

### 4. Shutdown

Executors must have a lifecycle strategy.

### 5. Exception Handling

Async task failures must not be silently ignored.

### 6. Backpressure

The system needs a strategy for handling work faster than it can process it.

---

# 33. Common Mistakes

## Mistake 1 — Creating a thread for every request

```java
new Thread(task).start();
```

For high-throughput systems, this can create uncontrolled resource usage.

---

## Mistake 2 — Never shutting down an ExecutorService

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);
```

and never:

```java
executor.shutdown();
```

This can keep worker threads alive and prevent clean application termination.

---

## Mistake 3 — Ignoring Future

```java
executor.submit(task);
```

If the task can fail and its result matters, ignoring the returned `Future` may hide failures.

---

## Mistake 4 — Calling get() immediately

```java
Future<Integer> future =
        executor.submit(task);

Integer result = future.get();
```

This may effectively turn asynchronous execution into synchronous waiting if done immediately.

---

## Mistake 5 — Assuming shutdownNow() kills threads

It does not forcibly terminate arbitrary Java code.

It primarily uses interruption.

---

# 34. Interview Questions

### Basic

1. What is the Executor Framework?
2. What is `Executor`?
3. What is `ExecutorService`?
4. Why use ExecutorService instead of creating threads manually?
5. What is the difference between `execute()` and `submit()`?
6. What is the difference between `Runnable` and `Callable`?
7. What is a `Future`?
8. What does `shutdown()` do?
9. What does `shutdownNow()` do?
10. What is the difference between `isShutdown()` and `isTerminated()`?

### Intermediate

11. Why are thread pools useful?
12. How does an ExecutorService manage threads?
13. What happens when a task is submitted to a thread pool?
14. What happens when all worker threads are busy?
15. What is the role of the task queue?
16. How does task cancellation work?
17. Does `shutdownNow()` guarantee task termination?
18. How are exceptions handled when using `submit()`?
19. When would you use a single-thread executor?
20. When would you use a scheduled executor?

### Advanced / SDE2

21. How would you size a thread pool?
22. CPU-bound vs I/O-bound thread pools?
23. What happens when an executor becomes overloaded?
24. What is backpressure?
25. How can an unbounded executor queue cause production problems?
26. How would you design graceful shutdown?
27. How would you prevent task starvation?
28. How would you monitor an executor in production?
29. How do you propagate cancellation across asynchronous tasks?
30. Why might `submit()` hide exceptions?

### SDE3

31. Design an executor architecture for a high-throughput backend.
32. How would you isolate CPU-bound and I/O-bound workloads?
33. How would you prevent one workload from exhausting all worker threads?
34. How would you design admission control?
35. How would you implement backpressure?
36. How would you dynamically tune executor capacity?
37. How would you debug thread-pool starvation?
38. How would you identify executor-related latency spikes?
39. How would you design graceful shutdown across multiple executors?
40. When would you choose virtual threads instead of a platform-thread pool?

---

# 35. Key Takeaways

```text
Executor
    ↓
Basic task execution abstraction

ExecutorService
    ↓
Executor
+
Lifecycle management
+
Future
+
Cancellation
+
Shutdown
```

Remember these distinctions:

```text
execute()
    → Runnable
    → no Future

submit()
    → Runnable / Callable
    → Future

shutdown()
    → graceful shutdown

shutdownNow()
    → best-effort interruption

isShutdown()
    → shutdown initiated

isTerminated()
    → everything terminated
```

The most important conceptual shift is:

```text
Manual Thread Management
        ↓
Task Management
        ↓
Executor Framework
        ↓
Thread Pools
        ↓
Controlled Concurrency
```

And the next natural topic is:

```text
07-Executor-Framework/
    02-Runnable-Callable-and-Future.md
```

because understanding `Runnable`, `Callable`, and `Future` is necessary before going deep into `ThreadPoolExecutor`.

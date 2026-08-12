# Thread Cooperation and Cancellation

## 1. Overview

Thread cooperation and cancellation are fundamental concepts in concurrent programming.

When multiple threads execute work concurrently, eventually the application needs a way to answer:

* How does one thread ask another thread to stop?
* How does a worker know that its work is no longer needed?
* How should a running task terminate safely?
* What happens to work that is already in progress?
* How should resources be cleaned up?
* How should cancellation propagate through multiple layers?
* What happens if the task is blocked?
* How should executors and application shutdown interact with cancellation?

Java does **not** provide a safe general-purpose API that forcibly terminates an arbitrary running thread.

Instead, Java primarily uses **cooperative cancellation**.

The core model is:

```text
Cancellation requested
        ↓
Thread receives cancellation signal
        ↓
Thread observes signal
        ↓
Thread stops accepting / performing work
        ↓
Cleanup
        ↓
Thread terminates
```

The most important principle is:

> **Cancellation is a request, not a command to forcibly kill a thread.**

---

# 2. What Is Thread Cooperation?

Thread cooperation means that multiple threads coordinate their execution according to shared rules rather than independently manipulating shared state.

For example:

```text
Producer
    ↓
creates work
    ↓
BlockingQueue
    ↓
Worker
    ↓
processes work
```

The worker and producer cooperate through the queue.

Another example:

```text
Main Thread
    ↓
starts workers
    ↓
waits for workers
    ↓
workers finish
    ↓
main continues
```

using:

```java
worker.join();
```

Cooperation can involve:

* synchronization
* communication
* waiting
* signaling
* interruption
* cancellation
* task completion
* shutdown
* resource cleanup

---

# 3. What Is Cancellation?

Cancellation means that a task or operation should no longer continue toward normal completion.

For example:

```text
Task:
Download a large file

User:
Cancel download
```

The application needs to communicate:

```text
"Stop this operation if you can do so safely."
```

The task may then:

```text
stop
cleanup
release resources
return
```

or propagate the cancellation to another layer.

---

# 4. Cancellation Is Not Thread Termination

This distinction is extremely important.

Incorrect mental model:

```text
cancel()
   ↓
kill thread
```

Correct mental model:

```text
cancel()
   ↓
request cancellation
   ↓
task observes request
   ↓
task cooperates
   ↓
task terminates safely
```

Java generally avoids forcibly terminating arbitrary application threads because doing so could leave:

* locks held
* shared state partially modified
* files open
* database transactions incomplete
* network connections inconsistent
* data structures corrupted
* application invariants broken

---

# 5. Why Forceful Thread Termination Is Dangerous

Imagine:

```java
synchronized (accountLock) {
    account.setBalance(account.getBalance() - amount);

    // Thread is forcibly terminated here

    transaction.setStatus("COMPLETED");
}
```

If the thread could be killed between those operations:

```text
balance updated
     ↓
thread terminated
     ↓
transaction status NOT updated
```

The system could become inconsistent.

This is one reason APIs such as:

```java
Thread.stop()
```

are unsafe and deprecated.

---

# 6. Cooperative Cancellation

Cooperative cancellation means:

```text
Cancellation request
       ↓
Task decides how to respond
```

A task might check:

```java
Thread.currentThread().isInterrupted()
```

or respond to:

```java
InterruptedException
```

or check an application-level cancellation flag.

Example:

```java
while (!Thread.currentThread().isInterrupted()) {
    processTask();
}
```

Another thread can request cancellation:

```java
worker.interrupt();
```

The worker eventually observes the request and exits.

---

# 7. The Main Cancellation Mechanisms in Java

There are several mechanisms.

```text
Cancellation
     |
     +-- Thread.interrupt()
     |
     +-- Future.cancel()
     |
     +-- ExecutorService shutdown
     |
     +-- Application cancellation flag
     |
     +-- CompletableFuture cancellation
     |
     +-- Structured task cancellation
```

These mechanisms operate at different abstraction levels.

---

# 8. Thread Interruption

The most fundamental mechanism is:

```java
thread.interrupt();
```

This requests interruption of the target thread.

Example:

```java
Thread worker = new Thread(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        processTask();
    }
});

worker.start();

// Later
worker.interrupt();
```

The worker observes the interruption:

```text
interrupt()
    ↓
interrupt status = true
    ↓
isInterrupted()
    ↓
loop exits
```

---

# 9. Interruption Is Cooperative

Calling:

```java
worker.interrupt();
```

does not guarantee immediate termination.

Consider:

```java
Thread worker = new Thread(() -> {
    while (true) {
        performWork();
    }
});
```

If `performWork()` never checks interruption and never performs an interruptible operation, the thread may continue running.

Therefore:

```text
interrupt()
    ≠
stop()
```

---

# 10. Cancellation Contract

A well-designed concurrent component should define a cancellation contract.

For example:

```text
Task supports cancellation.

Cancellation:
    ↓
interrupt worker
    ↓
worker exits blocking operation
    ↓
discard unfinished local work
    ↓
release resources
    ↓
return
```

A good cancellation contract answers:

```text
1. How is cancellation requested?

2. How frequently is cancellation checked?

3. Which blocking operations are interruptible?

4. What happens to partially completed work?

5. What resources are released?

6. Is cancellation propagated to child tasks?

7. Is cancellation idempotent?

8. What does the caller observe?
```

---

# 11. Cooperative Cancellation with a Loop

Simple CPU-bound worker:

```java
class Worker implements Runnable {

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            processTask();
        }

        cleanup();
    }

    private void processTask() {
        // Work
    }

    private void cleanup() {
        // Cleanup
    }
}
```

Cancellation:

```java
workerThread.interrupt();
```

This is the basic cooperative cancellation pattern.

---

# 12. Cancellation with Blocking Operations

Suppose the worker uses:

```java
queue.take();
```

A worker might be:

```java
class Worker implements Runnable {

    private final BlockingQueue<Task> queue;

    Worker(BlockingQueue<Task> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Task task = queue.take();
                process(task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            cleanup();
        }
    }

    private void process(Task task) {
        // Process task
    }

    private void cleanup() {
        // Cleanup
    }
}
```

If the queue is empty:

```text
queue.take()
    ↓
worker blocks
```

When cancellation occurs:

```java
workerThread.interrupt();
```

then:

```text
interrupt
   ↓
queue.take()
   ↓
InterruptedException
   ↓
restore interrupt status
   ↓
finally
   ↓
cleanup
   ↓
exit
```

This is a very common production pattern.

---

# 13. Cancellation with `Future`

When using an executor:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);

Future<?> future = executor.submit(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        processTask();
    }
});
```

Cancellation can be requested using:

```java
future.cancel(true);
```

The `true` parameter means:

> Attempt to interrupt the thread executing the task if it is running.

---

# 14. `Future.cancel(false)` vs `Future.cancel(true)`

```java
future.cancel(false);
```

does not request interruption of a currently running task.

```java
future.cancel(true);
```

attempts to interrupt a running task.

Conceptually:

```text
cancel(false)
     ↓
cancel task
     ↓
do not interrupt running task
```

versus:

```text
cancel(true)
     ↓
cancel task
     ↓
attempt interrupt
```

Neither means:

```text
guaranteed immediate thread termination
```

---

# 15. Future Cancellation Is Cooperative Too

Consider:

```java
Future<?> future = executor.submit(() -> {
    while (true) {
        performWork();
    }
});

future.cancel(true);
```

If:

```java
performWork();
```

never responds to interruption, the underlying thread may continue running.

Therefore:

```text
Future.cancel(true)
        ↓
interrupt request
        ↓
task must cooperate
```

This is one of the most important executor concepts.

---

# 16. Cancellation State of Future

A `Future` can represent several states:

```text
NEW
 ↓
RUNNING
 ↓
COMPLETED
```

or:

```text
NEW
 ↓
CANCELLED
```

or:

```text
RUNNING
 ↓
CANCELLED
```

Conceptually:

```text
             +---- COMPLETED
             |
RUNNING -----+
             |
             +---- CANCELLED
```

Once a `Future` is cancelled, callers cannot normally obtain its result.

---

# 17. `Future.isCancelled()`

You can check:

```java
future.isCancelled();
```

Example:

```java
if (future.isCancelled()) {
    System.out.println("Task was cancelled");
}
```

This tells you whether the `Future` was cancelled.

---

# 18. `Future.isDone()`

You can check:

```java
future.isDone();
```

A future is considered done if:

* completed normally
* completed exceptionally
* cancelled

Therefore:

```text
isDone() == true
```

does not necessarily mean:

```text
task completed successfully
```

---

# 19. `shutdown()` and Cancellation

Consider:

```java
executor.shutdown();
```

This initiates an orderly shutdown.

Existing submitted tasks are generally allowed to complete.

Conceptually:

```text
shutdown()
    ↓
stop accepting new tasks
    ↓
existing tasks continue
    ↓
workers finish
    ↓
executor terminates
```

This is usually preferred for graceful shutdown.

---

# 20. `shutdownNow()`

Now consider:

```java
executor.shutdownNow();
```

It attempts to:

```text
1. stop accepting new tasks
2. interrupt running worker tasks
3. return tasks that never started
```

Conceptually:

```text
shutdownNow()
      |
      +---- queued tasks → returned
      |
      +---- running tasks → interrupt request
```

But:

> `shutdownNow()` does not guarantee that running tasks stop.

Tasks must cooperate with interruption.

---

# 21. Graceful Executor Shutdown

A common pattern:

```java
executor.shutdown();

try {
    if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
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
allow running tasks to finish
    ↓
wait
    ↓
finished?
   / \
 yes  no
 |     |
 ↓     ↓
done  shutdownNow()
       ↓
 interrupt workers
```

If the shutdown-waiting thread itself is interrupted:

```java
Thread.currentThread().interrupt();
```

preserves the interruption.

---

# 22. Cancellation and `CompletableFuture`

`CompletableFuture` also supports cancellation:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> performOperation());

future.cancel(true);
```

The future becomes cancelled.

However, cancellation behavior of the underlying asynchronous computation depends on the execution mechanism and task implementation.

Do not assume:

```java
future.cancel(true)
```

means:

```text
underlying computation is definitely terminated immediately
```

Cancellation and interruption must still be designed correctly.

---

# 23. Application-Level Cancellation Flag

Sometimes interruption alone is not enough.

You may have an application-level cancellation state:

```java
class TaskRunner implements Runnable {

    private volatile boolean cancelled;

    public void cancel() {
        cancelled = true;
    }

    @Override
    public void run() {
        while (!cancelled) {
            processTask();
        }
    }
}
```

The `volatile` keyword is important here because multiple threads access:

```java
cancelled
```

and the worker must observe updates made by another thread.

---

# 24. Why `volatile` Matters for Cancellation Flags

Without proper visibility guarantees:

```java
boolean cancelled = false;
```

another thread may update:

```java
cancelled = true;
```

while the worker does not reliably observe the new value.

Using:

```java
volatile boolean cancelled;
```

provides the required visibility semantics for this simple flag.

Example:

```java
private volatile boolean cancelled;

public void cancel() {
    cancelled = true;
}
```

Worker:

```java
while (!cancelled) {
    process();
}
```

This is useful for application-level cancellation where interruption is not appropriate or sufficient.

---

# 25. Interruption vs Cancellation Flag

| Interruption                                      | Cancellation Flag                                  |
| ------------------------------------------------- | -------------------------------------------------- |
| Built into Java threads                           | Application-defined                                |
| Works with many blocking APIs                     | Does not automatically unblock blocking operations |
| Can interrupt `sleep()`, `wait()`, `join()`, etc. | Usually cannot                                     |
| Uses interrupt status                             | Uses shared state                                  |
| Standard cancellation signal                      | Application-specific signal                        |
| Can be propagated through thread APIs             | Must be explicitly propagated                      |

A common design uses both:

```text
Cancellation requested
        |
        +---- volatile cancellation state
        |
        +---- thread.interrupt()
```

This allows:

```text
CPU-bound code
    ↓
check cancellation flag

Blocking code
    ↓
respond to interrupt
```

---

# 26. Combined Cancellation Pattern

Example:

```java
class Worker implements Runnable {

    private volatile boolean cancelled;

    public void cancel() {
        cancelled = true;
    }

    @Override
    public void run() {
        try {
            while (!cancelled &&
                   !Thread.currentThread().isInterrupted()) {

                Task task = queue.take();

                if (cancelled) {
                    break;
                }

                process(task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            cleanup();
        }
    }

    private final BlockingQueue<Task> queue =
            new LinkedBlockingQueue<>();

    private void process(Task task) {
        // Process task
    }

    private void cleanup() {
        // Release resources
    }
}
```

Cancellation:

```java
worker.cancel();
workerThread.interrupt();
```

This supports both:

```text
state-based cancellation
+
blocking-operation cancellation
```

---

# 27. Cancellation Propagation

In real systems, cancellation often needs to propagate through multiple layers.

Consider:

```text
HTTP Request
     ↓
Service
     ↓
Business Operation
     ↓
Async Task
     ↓
Database / External API
```

If the request is cancelled:

```text
Request cancelled
      ↓
Service cancellation
      ↓
Async task cancellation
      ↓
External operation cancellation
```

The system should avoid continuing expensive work that nobody needs anymore.

---

# 28. Cancellation Propagation Example

Suppose:

```java
Future<Result> future = executor.submit(() -> {
    return expensiveOperation();
});
```

If the caller no longer needs the result:

```java
future.cancel(true);
```

The task should respond:

```java
if (Thread.currentThread().isInterrupted()) {
    cleanup();
    return;
}
```

or handle an interruptible blocking operation.

The important idea is:

> Cancellation should propagate toward the actual work being performed.

---

# 29. Cancellation and Resource Cleanup

Cancellation can occur at any point.

Therefore, resource cleanup is essential.

Bad:

```java
Connection connection = openConnection();

process();

if (Thread.currentThread().isInterrupted()) {
    return;
}

connection.close();
```

If cancellation occurs before `connection.close()`, the resource may leak.

Prefer:

```java
try (Connection connection = openConnection()) {
    process();
}
```

or:

```java
try {
    acquireResource();
    process();
} finally {
    releaseResource();
}
```

Cancellation should not bypass cleanup.

---

# 30. Cancellation and Partial Work

Suppose a task processes 100 records:

```text
Record 1
Record 2
Record 3
...
Record 100
```

Cancellation occurs after record 37.

The system must decide:

```text
What happens to records 1–37?
What happens to record 38?
What happens to records 39–100?
```

Possible strategies:

```text
1. Roll back all work
2. Commit completed work
3. Mark partial progress
4. Retry unfinished work
5. Make processing idempotent
```

This is where concurrency design connects with distributed systems.

---

# 31. Cancellation and Idempotency

Suppose:

```text
Task
 ↓
Debit account
 ↓
Send notification
```

Cancellation occurs after the debit but before the notification.

If the task is retried, the debit must not happen twice.

Therefore cancellation-aware systems often need:

```text
idempotency
+
transaction boundaries
+
state tracking
```

This is especially important in payment and financial systems.

---

# 32. Cancellation During Lock Acquisition

Suppose:

```java
lock.lockInterruptibly();

try {
    process();
} finally {
    lock.unlock();
}
```

If the thread is waiting for the lock and gets interrupted:

```text
WAITING FOR LOCK
       ↓
interrupt()
       ↓
InterruptedException
       ↓
task can cancel
```

This is often preferable to indefinitely waiting for a lock when cancellation must remain responsive.

---

# 33. Cancellation During Queue Operations

Blocking queues provide interruption-aware methods:

```java
queue.take();
queue.put(task);
```

These can respond to interruption.

This makes them useful for worker shutdown:

```text
Worker
   ↓
queue.take()
   ↓
blocked
   ↓
interrupt
   ↓
InterruptedException
   ↓
cleanup
   ↓
exit
```

---

# 34. Cancellation and Timeouts

Timeouts are another form of cancellation pressure.

For example:

```java
future.get(5, TimeUnit.SECONDS);
```

means:

```text
Wait at most 5 seconds for the result.
```

If the timeout expires:

```java
TimeoutException
```

may be thrown.

However:

> A timeout does not automatically mean that the underlying task has stopped.

You may need explicit cancellation:

```java
try {
    future.get(5, TimeUnit.SECONDS);
} catch (TimeoutException e) {
    future.cancel(true);
}
```

Again, the task must cooperate with interruption.

---

# 35. Deadline vs Timeout

A timeout says:

```text
Wait no more than N time units.
```

A deadline says:

```text
The entire operation must finish before this absolute time.
```

For multi-step operations, deadlines are often more reliable.

Example:

```text
Request deadline
     ↓
Service
     ↓
Database
     ↓
External API
```

Each layer receives the remaining time.

This prevents each layer from independently waiting for the full timeout.

---

# 36. Cancellation and `finally`

A cancellation-aware task should normally clean up using:

```java
try {
    doWork();
} finally {
    cleanup();
}
```

Example:

```java
try {
    while (!Thread.currentThread().isInterrupted()) {
        processTask();
    }
} finally {
    closeResources();
}
```

If interruption causes the loop to terminate, cleanup still occurs.

---

# 37. Cancellation Should Be Idempotent

A good cancellation API should tolerate multiple cancellation requests.

For example:

```java
worker.cancel();
worker.cancel();
worker.cancel();
```

should not corrupt state.

Conceptually:

```text
First cancel
    ↓
state = CANCELLED

Second cancel
    ↓
already cancelled
    ↓
no harmful effect
```

This is particularly important when multiple components may independently attempt shutdown.

---

# 38. Cancellation State Machine

A useful mental model:

```text
             +----------------+
             |     CREATED    |
             +-------+--------+
                     |
                     ↓
             +----------------+
             |     RUNNING    |
             +---+--------+---+
                 |        |
        cancel   |        | complete
                 ↓        ↓
          +-----------+  +-----------+
          | CANCELLING|  | COMPLETED |
          +-----+-----+  +-----------+
                |
                ↓
          +-----------+
          | CANCELLED |
          +-----------+
```

Real implementations may have more states, but this model is useful for designing cancellation.

---

# 39. Cooperative Cancellation in a Worker Pool

Consider:

```text
                ExecutorService
                     |
          +----------+----------+
          |          |          |
       Worker 1   Worker 2   Worker 3
          |          |          |
          +----------+----------+
                     |
                BlockingQueue
```

Shutdown:

```text
shutdownNow()
     |
     +---- interrupt Worker 1
     +---- interrupt Worker 2
     +---- interrupt Worker 3
     |
     +---- return queued tasks
```

Each worker must handle interruption correctly.

One worker that ignores interruption can prevent clean executor termination.

---

# 40. Graceful Shutdown Pattern

A robust application shutdown often looks like:

```java
executor.shutdown();

try {
    if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
        executor.shutdownNow();

        if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
            log.error("Executor did not terminate");
        }
    }
} catch (InterruptedException e) {
    executor.shutdownNow();
    Thread.currentThread().interrupt();
}
```

The pattern is:

```text
Graceful shutdown
      ↓
wait
      ↓
completed?
   /       \
 yes        no
 |           |
done      force cancellation request
             ↓
          wait again
             ↓
          report failure
```

---

# 41. Cancellation vs Interruption

These concepts should not be treated as identical.

```text
Cancellation
    ↓
Application-level intent
```

while:

```text
Interruption
    ↓
Thread-level mechanism for communicating that intent
```

For example:

```java
future.cancel(true);
```

represents cancellation.

The underlying mechanism may involve:

```java
thread.interrupt();
```

Therefore:

```text
Cancellation
    ≠
Interruption
```

but interruption is commonly used to implement cooperative cancellation.

---

# 42. Cancellation vs Shutdown

Another important distinction:

### Cancellation

Usually applies to:

```text
one task / operation
```

Example:

```java
future.cancel(true);
```

### Shutdown

Usually applies to:

```text
an executor / component / application
```

Example:

```java
executor.shutdown();
```

Conceptually:

```text
Cancellation
    ↓
Task-level

Shutdown
    ↓
Executor/component-level

Application termination
    ↓
System-level
```

---

# 43. Cancellation vs Interruption vs Shutdown

| Concept                    | Scope             | Typical API              |
| -------------------------- | ----------------- | ------------------------ |
| Interruption               | Thread            | `thread.interrupt()`     |
| Cancellation               | Task              | `future.cancel(true)`    |
| Graceful shutdown          | Executor          | `shutdown()`             |
| Immediate shutdown request | Executor          | `shutdownNow()`          |
| Application shutdown       | Whole application | Lifecycle/shutdown hooks |

These mechanisms often work together.

---

# 44. Thread Cooperation Example

A complete worker:

```java
class Worker implements Runnable {

    private final BlockingQueue<Task> queue;
    private volatile boolean running = true;

    Worker(BlockingQueue<Task> queue) {
        this.queue = queue;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running &&
                   !Thread.currentThread().isInterrupted()) {

                Task task = queue.take();

                if (!running) {
                    break;
                }

                process(task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            cleanup();
        }
    }

    private void process(Task task) {
        // Process task
    }

    private void cleanup() {
        // Release resources
    }
}
```

Shutdown:

```java
worker.stop();
workerThread.interrupt();
```

This is a cooperative shutdown design.

---

# 45. Why Both Flag and Interrupt?

Consider a worker blocked in:

```java
queue.take();
```

Changing:

```java
running = false;
```

does not wake it.

It remains blocked.

Therefore:

```text
running = false
```

handles the logical cancellation state, while:

```text
interrupt()
```

wakes an interruptible blocking operation.

This is why combined cancellation mechanisms can be useful.

---

# 46. Common Cancellation Anti-Patterns

## 46.1 Ignoring interruption

```java
catch (InterruptedException e) {
}
```

Problem:

```text
cancellation signal lost
```

---

## 46.2 Infinite loop without cancellation

```java
while (true) {
    process();
}
```

Problem:

```text
worker may never terminate
```

---

## 46.3 Using `sleep()` as synchronization

```java
worker.start();
Thread.sleep(1000);
```

Problem:

```text
timing ≠ coordination
```

Use `join()`, futures, latches, or another synchronization mechanism.

---

## 46.4 Forceful termination

```java
thread.stop();
```

Problem:

```text
unsafe state termination
```

---

## 46.5 Cancellation without cleanup

```java
if (cancelled) {
    return;
}
```

can be dangerous if resources have already been acquired.

Use:

```java
try {
    ...
} finally {
    cleanup();
}
```

---

# 47. Cancellation and Lock Ownership

Never design cancellation in a way that leaves locks permanently held.

Bad conceptual flow:

```text
acquire lock
   ↓
work
   ↓
cancellation
   ↓
return
   ↓
lock never released
```

Correct:

```java
lock.lock();

try {
    process();
} finally {
    lock.unlock();
}
```

The `finally` block ensures lock release even when cancellation or another exception occurs.

---

# 48. Cancellation and Transactions

Cancellation becomes more complex when a task performs transactional work.

Example:

```text
Begin transaction
      ↓
Update record A
      ↓
Update record B
      ↓
Cancellation
      ↓
What should happen?
```

The answer depends on transaction semantics.

Possible behavior:

```text
rollback
```

or:

```text
commit completed atomic unit
```

The key principle is:

> Cancellation boundaries should align with safe transactional boundaries.

Do not assume interruption automatically rolls back arbitrary application state.

---

# 49. Cancellation and Idempotent Tasks

For distributed or retryable systems, design tasks so they can safely handle:

```text
execute
cancel
retry
execute again
```

For example:

```text
Payment Request
    ↓
Idempotency Key
    ↓
Process Payment
    ↓
Cancellation
    ↓
Retry
```

The system should not accidentally process the payment twice.

This makes cancellation safer in production systems.

---

# 50. Cancellation Propagation Through `CompletableFuture`

Consider:

```java
CompletableFuture<Result> future =
        CompletableFuture.supplyAsync(() -> step1())
            .thenApply(this::step2)
            .thenApply(this::step3);
```

Cancellation semantics become more complicated because there may be:

```text
Future
  ↓
Stage 1
  ↓
Stage 2
  ↓
Stage 3
```

A production design should explicitly understand:

* which stage is running
* which stage can be cancelled
* whether cancellation propagates
* what happens to dependent stages
* whether underlying blocking operations respond to interruption

Do not assume cancellation automatically terminates every underlying operation.

---

# 51. Structured Concurrency Perspective

Modern Java concurrency introduces a stronger model around task ownership and cancellation.

Conceptually:

```text
Parent Task
    |
    +---- Child Task A
    |
    +---- Child Task B
    |
    +---- Child Task C
```

If the parent operation fails or is cancelled:

```text
Parent cancellation
        ↓
Child A cancelled
Child B cancelled
Child C cancelled
```

This creates clearer cancellation ownership.

Structured concurrency should be studied after understanding:

```text
Thread interruption
Future cancellation
Executor shutdown
CompletableFuture
```

because those concepts form the foundation.

---

# 52. Real-World Example: HTTP Request Cancellation

Imagine:

```text
Client
  ↓
HTTP Request
  ↓
Backend Service
  ↓
Expensive Database Query
```

The client disconnects.

A good architecture attempts:

```text
Client disconnect
      ↓
Request cancellation
      ↓
Backend task cancellation
      ↓
Interrupt / cancellation signal
      ↓
Stop unnecessary work
      ↓
Release DB / network resources
```

The exact behavior depends on the web framework and database client.

The important architectural principle is:

> Do not continue expensive work indefinitely when the result is no longer needed.

---

# 53. Real-World Example: Application Shutdown

Suppose an application has:

```text
Kafka Consumer
Background Worker
Scheduled Jobs
HTTP Server
Async Executors
```

During shutdown:

```text
SIGTERM
   ↓
Application shutdown initiated
   ↓
Stop accepting new work
   ↓
Stop consumers
   ↓
Finish/cancel active tasks
   ↓
Interrupt workers where appropriate
   ↓
Release resources
   ↓
Close connections
   ↓
Terminate
```

This is cooperative shutdown at the application level.

---

# 54. Interview Questions

## Basic

### Q1. What is cooperative cancellation?

A cancellation model where one component requests that a task stop, and the task voluntarily observes the request and terminates safely.

### Q2. Does `interrupt()` kill a thread?

No.

It sends an interruption request.

### Q3. What is the difference between interruption and cancellation?

Cancellation represents the application-level intent to stop work. Interruption is a thread-level mechanism commonly used to communicate that request.

### Q4. Why is `Thread.stop()` unsafe?

It can terminate a thread at an arbitrary point, potentially leaving shared state inconsistent and locks/resources improperly handled.

---

# 55. Intermediate Interview Questions

### Q5. What does `Future.cancel(true)` do?

It attempts to cancel the task and, if the task is running, attempts to interrupt the executing thread.

### Q6. Does `Future.cancel(true)` guarantee task termination?

No.

The task must cooperate with interruption.

### Q7. Difference between `shutdown()` and `shutdownNow()`?

```text
shutdown()
    → orderly shutdown
    → previously submitted tasks can complete

shutdownNow()
    → attempts immediate shutdown
    → interrupts running tasks
    → returns tasks that never started
```

### Q8. Why restore interrupt status?

Because interruptible blocking operations commonly clear the status when throwing `InterruptedException`. Restoring it allows higher-level code to observe the cancellation request.

---

# 56. Advanced Interview Questions

### Q9. How would you design a cancellable worker?

A good answer should mention:

```text
1. Define cancellation contract
2. Check interruption
3. Use interruptible blocking APIs
4. Preserve interrupt status
5. Stop accepting new work
6. Clean up resources
7. Make cancellation idempotent
8. Handle partial work safely
9. Consider retries/idempotency
10. Propagate cancellation when appropriate
```

### Q10. Why might you use both a cancellation flag and interruption?

A cancellation flag communicates application-level state, while interruption can wake a thread blocked in an interruptible operation.

### Q11. What happens if a task ignores interruption?

The task may continue running even after `Future.cancel(true)` or `shutdownNow()`.

### Q12. How do you make cancellation safe for a task holding resources?

Use structured cleanup:

```java
try {
    acquire();
    process();
} finally {
    release();
}
```

### Q13. What should happen to partially completed work?

It depends on the system, but possibilities include:

```text
rollback
commit completed atomic units
record progress
retry
idempotent re-execution
```

---

# 57. SDE2 Scenario

### Problem

Design a worker that:

* consumes tasks from a `BlockingQueue`
* can be cancelled
* can be interrupted while waiting
* cleans up resources
* does not swallow interruption

### Solution

```java
class Worker implements Runnable {

    private final BlockingQueue<Task> queue;

    Worker(BlockingQueue<Task> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {

                Task task = queue.take();

                process(task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            cleanup();
        }
    }

    private void process(Task task) {
        // Process task
    }

    private void cleanup() {
        // Cleanup resources
    }
}
```

Cancellation:

```java
workerThread.interrupt();
```

Why it works:

```text
Worker
  ↓
queue.take()
  ↓
blocked
  ↓
interrupt()
  ↓
InterruptedException
  ↓
restore status
  ↓
finally
  ↓
cleanup
  ↓
terminate
```

---

# 58. SDE3 Design Considerations

At SDE3 level, cancellation should be considered as part of system design rather than simply a Java API feature.

Consider:

```text
Cancellation Ownership
        ↓
Cancellation Propagation
        ↓
Task Boundaries
        ↓
Resource Ownership
        ↓
Transaction Boundaries
        ↓
Partial Work
        ↓
Retry / Idempotency
        ↓
Observability
        ↓
Graceful Shutdown
```

Questions to ask:

### Who owns the task?

```text
Request?
Executor?
Service?
Application?
```

### Who can cancel it?

```text
Caller?
Timeout?
Shutdown?
Failure?
Resource pressure?
```

### How does cancellation propagate?

```text
Parent
 ↓
Child
 ↓
External operation
```

### What happens to partial work?

```text
rollback?
commit?
retry?
resume?
```

### How do we know cancellation succeeded?

Use:

* metrics
* logs
* task state
* executor termination state
* tracing

---

# 59. Cancellation Design Checklist

When designing a concurrent component:

```text
[ ] Is cancellation supported?

[ ] Who owns cancellation?

[ ] How is cancellation requested?

[ ] Does the task check interruption?

[ ] Are blocking operations interruptible?

[ ] Is InterruptedException handled correctly?

[ ] Is interrupt status restored when necessary?

[ ] Are resources cleaned up?

[ ] Can cancellation happen multiple times safely?

[ ] What happens to partial work?

[ ] Is retry safe?

[ ] Is the operation idempotent?

[ ] Does cancellation propagate to child tasks?

[ ] What happens during executor shutdown?

[ ] What happens during application shutdown?

[ ] Are cancellation failures observable?
```

---

# 60. Key Takeaways

```text
1. Cancellation is a request, not forceful termination.

2. Java primarily uses cooperative cancellation.

3. Thread.interrupt() is a fundamental cancellation signal.

4. interrupt() does not guarantee thread termination.

5. Tasks must cooperate with interruption.

6. Future.cancel(true) attempts interruption of a running task.

7. shutdown() performs orderly executor shutdown.

8. shutdownNow() attempts to interrupt running tasks.

9. shutdownNow() does not guarantee task termination.

10. A cancellation flag can represent application-level cancellation state.

11. volatile can provide visibility for a simple cancellation flag.

12. A cancellation flag alone cannot wake a thread blocked in queue.take(), sleep(), etc.

13. Combining a cancellation state with interrupt can support both logical cancellation and interruption of blocking operations.

14. InterruptedException should not normally be swallowed.

15. Restore interrupt status when appropriate:
       Thread.currentThread().interrupt();

16. Always clean up resources during cancellation.

17. Cancellation must consider partial work and transaction boundaries.

18. Retryable operations should generally be designed for idempotency.

19. Cancellation should ideally propagate through task hierarchies.

20. Good concurrent systems define an explicit cancellation contract.

21. At system-design level, cancellation is closely related to timeouts, graceful shutdown, resource ownership, retries, and idempotency.
```

---

# 61. Final Mental Model

```text
                    CANCELLATION
                         |
                         ↓
                "Work is no longer needed"
                         |
                         ↓
                Cancellation Request
                         |
          +--------------+--------------+
          |                             |
          ↓                             ↓
   Thread interruption          Application state
          |                             |
          ↓                             ↓
   interrupt status             cancelled = true
          |                             |
          +--------------+--------------+
                         |
                         ↓
                  Task observes it
                         |
              +----------+----------+
              |                     |
              ↓                     ↓
        CPU-bound work       Blocking operation
              |                     |
              ↓                     ↓
     check status/flag       InterruptedException
              |                     |
              +----------+----------+
                         |
                         ↓
                     Stop work
                         |
                         ↓
                     Cleanup
                         |
                         ↓
                  Safe termination
```

### Golden Rule

> **A good concurrent system does not try to kill threads. It gives threads a clear cancellation signal, allows them to stop at safe boundaries, cleans up their resources, and propagates cancellation when necessary.**

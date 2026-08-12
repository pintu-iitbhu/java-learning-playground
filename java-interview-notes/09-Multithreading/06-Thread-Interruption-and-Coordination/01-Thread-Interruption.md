# Thread Interruption

## 1. Overview

Thread interruption is Java's cooperative mechanism for requesting that a thread stop what it is currently doing or reconsider its current operation.

An interruption is **not a forceful thread termination mechanism**.

When one thread interrupts another thread:

```java
thread.interrupt();
```

Java does not kill the target thread.

Instead, it communicates:

> "You have been asked to interrupt your current work. Decide how to respond."

The interrupted thread is responsible for handling that request appropriately.

---

## 2. Why Thread Interruption Exists

Threads often perform long-running or blocking operations:

```text
Thread
  |
  +-- processing
  |
  +-- waiting for I/O
  |
  +-- sleeping
  |
  +-- waiting for a queue
  |
  +-- waiting for another thread
```

Suppose a worker thread is processing a task:

```java
while (true) {
    processTask();
}
```

Another thread may need to request cancellation.

Without interruption, the worker might continue indefinitely.

Interruption provides a standard cooperative cancellation mechanism:

```text
Controller Thread
       |
       | interrupt()
       ↓
Worker Thread
       |
       ↓
Detect interruption
       |
       ↓
Stop / cleanup / propagate
```

---

# 3. Interruption Is Cooperative

The most important concept is:

> **Interrupting a thread does not force the thread to stop.**

Consider:

```java
Thread worker = new Thread(() -> {
    while (true) {
        // Do work
    }
});

worker.start();

worker.interrupt();
```

The call:

```java
worker.interrupt();
```

does not automatically terminate `worker`.

The worker must cooperate by checking or responding to its interruption status.

For example:

```java
Thread worker = new Thread(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        // Do work
    }

    // Cleanup
});

worker.start();

worker.interrupt();
```

The flow becomes:

```text
worker starts
    ↓
isInterrupted() == false
    ↓
do work
    ↓
interrupt() called
    ↓
interrupt status becomes true
    ↓
loop condition becomes false
    ↓
worker exits
```

---

# 4. The Interrupt Status

Every Java thread has an interruption status.

Conceptually:

```text
Thread
  |
  +-- interrupt status
          |
          +-- false
          |
          +-- true
```

Initially:

```text
interrupt status = false
```

When another thread calls:

```java
thread.interrupt();
```

the interruption status is generally set to:

```text
true
```

The interrupted thread can check it using:

```java
Thread.currentThread().isInterrupted()
```

---

# 5. `interrupt()`

The method:

```java
thread.interrupt();
```

requests interruption of the target thread.

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println("Worker started");

    while (!Thread.currentThread().isInterrupted()) {
        // Work
    }

    System.out.println("Worker stopped");
});

worker.start();

Thread.sleep(1000);

worker.interrupt();
```

The important point is that:

```java
interrupt()
```

does not mean:

```text
"kill this thread"
```

It means:

```text
"request this thread to interrupt its current activity"
```

---

# 6. `isInterrupted()`

The instance method:

```java
thread.isInterrupted()
```

checks the interruption status of the specified thread.

Example:

```java
Thread worker = Thread.currentThread();

System.out.println(worker.isInterrupted());
```

It returns:

```text
true
```

if the thread's interrupt status is currently set.

### Important property

`isInterrupted()` **does not clear** the interruption status.

Example:

```java
Thread.currentThread().interrupt();

System.out.println(Thread.currentThread().isInterrupted());
System.out.println(Thread.currentThread().isInterrupted());
```

Conceptually:

```text
true
true
```

The status remains set.

---

# 7. `Thread.interrupted()`

`Thread.interrupted()` is different.

It is a **static method** that:

1. checks the current thread's interrupt status
2. returns the status
3. clears the status

Example:

```java
Thread.currentThread().interrupt();

System.out.println(Thread.interrupted());
System.out.println(Thread.interrupted());
```

Output:

```text
true
false
```

Why?

```text
interrupt()
    ↓
status = true
    ↓
Thread.interrupted()
    ↓
returns true
    ↓
clears status
    ↓
status = false
```

---

# 8. `isInterrupted()` vs `Thread.interrupted()`

This is a common interview question.

| Method                 | Static? | Checks current thread?                        | Clears status?         |
| ---------------------- | ------- | --------------------------------------------- | ---------------------- |
| `isInterrupted()`      | No      | No, operates on specified thread              | No                     |
| `Thread.interrupted()` | Yes     | Yes                                           | Yes                    |
| `interrupt()`          | No      | No, requests interruption of specified thread | Sets/request interrupt |

Example:

```java
Thread thread = ...;

thread.isInterrupted();
```

means:

> Check this particular thread's interruption status.

Whereas:

```java
Thread.interrupted();
```

means:

> Check the current thread's interruption status and clear it.

---

# 9. Interrupting a Running Thread

If a thread is actively running Java code and does not enter an interruptible blocking operation, `interrupt()` generally just sets its interrupt status.

Example:

```java
Thread worker = new Thread(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        doWork();
    }
});

worker.start();

worker.interrupt();
```

The thread observes the status through:

```java
isInterrupted()
```

and exits.

---

# 10. Interrupting a Sleeping Thread

One of the most important cases occurs with:

```java
Thread.sleep(...)
```

Suppose:

```java
Thread worker = new Thread(() -> {
    try {
        Thread.sleep(10_000);
    } catch (InterruptedException e) {
        System.out.println("Interrupted while sleeping");
    }
});

worker.start();
```

Another thread executes:

```java
worker.interrupt();
```

The sleeping thread receives:

```java
InterruptedException
```

instead of continuing to sleep for the entire duration.

Conceptually:

```text
sleep(10 seconds)
       ↓
       ↓
interrupt()
       ↓
InterruptedException
       ↓
catch
       ↓
handle cancellation
```

---

# 11. InterruptedException

Some blocking methods respond to interruption by throwing:

```java
InterruptedException
```

Common examples include:

```java
Thread.sleep()
Object.wait()
Thread.join()
BlockingQueue.put()
BlockingQueue.take()
Lock.lockInterruptibly()
Condition.await()
```

The exact set depends on the API.

The key idea is:

```text
Thread is blocked
       ↓
interrupt()
       ↓
blocking operation reacts
       ↓
InterruptedException
```

---

# 12. What Happens to Interrupt Status After InterruptedException?

This is extremely important.

When an interruptible blocking method such as:

```java
Thread.sleep()
```

throws:

```java
InterruptedException
```

the interrupt status is generally **cleared** as part of that response.

Example:

```java
try {
    Thread.sleep(10_000);
} catch (InterruptedException e) {
    System.out.println(Thread.currentThread().isInterrupted());
}
```

The result will generally be:

```text
false
```

because the blocking operation detected the interrupt and cleared the interrupt status before throwing the exception.

This creates an important responsibility for code that catches `InterruptedException`.

---

# 13. Correctly Handling InterruptedException

A common mistake is:

```java
try {
    Thread.sleep(1000);
} catch (InterruptedException e) {
    // Ignore
}
```

This is usually bad practice.

By catching and ignoring the exception, the code may effectively lose the cancellation signal.

A common best practice is to restore the interrupt status:

```java
try {
    Thread.sleep(1000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

This is called:

> **Restoring the interrupt status.**

---

# 14. Why Restore the Interrupt Status?

Consider:

```java
void process() {
    try {
        Thread.sleep(1000);
    } catch (InterruptedException e) {
        // What now?
    }
}
```

The interruption may have originated far away:

```text
Application shutdown
       ↓
ExecutorService
       ↓
Worker
       ↓
process()
       ↓
sleep()
       ↓
InterruptedException
```

If `process()` catches the exception and does nothing, higher-level code may never know that cancellation was requested.

Instead:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

restores the signal so that higher-level code can observe it.

---

# 15. Two Correct Strategies for InterruptedException

When you catch `InterruptedException`, there are two common approaches.

## Strategy 1 — Handle Cancellation Locally

If the current method owns the cancellation decision:

```java
try {
    blockingOperation();
} catch (InterruptedException e) {
    cleanup();
    return;
}
```

The method handles the interruption and terminates its work.

---

## Strategy 2 — Restore and Propagate the Signal

If the method cannot meaningfully handle cancellation:

```java
try {
    blockingOperation();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    throw new RuntimeException(e);
}
```

Or, if the method can declare it:

```java
void process() throws InterruptedException {
    blockingOperation();
}
```

The second approach is often preferable for reusable library code because callers can decide how cancellation should be handled.

---

# 16. Bad Interruption Handling

Avoid:

```java
catch (InterruptedException e) {
    // ignore
}
```

Also avoid:

```java
catch (InterruptedException e) {
    e.printStackTrace();
}
```

without restoring or propagating the interruption.

Printing the exception does not preserve the cancellation signal.

Prefer:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    return;
}
```

or:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    throw new RuntimeException(e);
}
```

depending on the design.

---

# 17. Interruption Does Not Kill a Thread

This distinction is critical:

```text
interrupt()
     ≠
stop()
```

The deprecated:

```java
Thread.stop()
```

was designed as a forceful mechanism and is unsafe because it can terminate a thread while it holds locks or is modifying shared state.

Modern Java applications should use cooperative cancellation instead.

Preferred model:

```text
interrupt()
    ↓
request cancellation
    ↓
thread observes request
    ↓
cleanup
    ↓
terminate gracefully
```

---

# 18. Interruption and `while` Loops

A common pattern is:

```java
while (!Thread.currentThread().isInterrupted()) {
    processTask();
}
```

Example:

```java
Thread worker = new Thread(() -> {
    while (!Thread.currentThread().isInterrupted()) {
        processTask();
    }

    cleanup();
});
```

This is useful for long-running workers.

However, if `processTask()` performs a blocking operation, the implementation must also correctly handle `InterruptedException`.

---

# 19. Interruption with BlockingQueue

Consider a worker:

```java
BlockingQueue<String> queue = new LinkedBlockingQueue<>();

Thread worker = new Thread(() -> {
    try {
        while (!Thread.currentThread().isInterrupted()) {
            String task = queue.take();
            process(task);
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
});
```

If the queue is empty:

```text
queue.take()
    ↓
worker blocks
```

Another thread calls:

```java
worker.interrupt();
```

Then:

```text
take()
 ↓
InterruptedException
 ↓
catch
 ↓
restore interrupt status
 ↓
worker terminates
```

This is a common production pattern.

---

# 20. Interruption with `wait()`

Example:

```java
synchronized (lock) {
    try {
        lock.wait();
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
}
```

If another thread interrupts the waiting thread:

```text
WAITING
   ↓
interrupt()
   ↓
InterruptedException
   ↓
catch
```

The thread leaves the waiting state.

---

# 21. Interruption with `join()`

Suppose:

```java
Thread worker = new Thread(...);
worker.start();

try {
    worker.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

Here the **waiting thread** is interrupted.

Important distinction:

```text
Thread A
   |
   | join(Thread B)
   ↓
waiting for B

Thread A.interrupt()
   ↓
A receives InterruptedException
```

The interruption does **not** mean Thread B was interrupted.

---

# 22. Interruption and `ReentrantLock`

`ReentrantLock` provides:

```java
lockInterruptibly()
```

Example:

```java
Lock lock = new ReentrantLock();

try {
    lock.lockInterruptibly();

    // critical section
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

This differs from:

```java
lock.lock();
```

because `lockInterruptibly()` allows the waiting thread to respond to interruption while waiting to acquire the lock.

---

# 23. `lock()` vs `lockInterruptibly()`

```text
lock()
    ↓
wait for lock
    ↓
interruption does not cause InterruptedException
```

Whereas:

```text
lockInterruptibly()
    ↓
wait for lock
    ↓
interrupt()
    ↓
InterruptedException
```

This is useful when lock acquisition itself must participate in cancellation.

---

# 24. Interruption and `Condition`

For:

```java
Condition condition = lock.newCondition();
```

a thread may execute:

```java
condition.await();
```

Another thread can interrupt it.

The waiting thread receives:

```java
InterruptedException
```

Similarly:

```java
await()
```

is interruptible.

---

# 25. Interruption Is Not the Same as Cancellation

These concepts are related but different.

```text
Cancellation
    ↓
Application-level decision
```

while:

```text
Interruption
    ↓
Java thread-level cancellation signal
```

For example:

```java
Future<?> future = executor.submit(task);

future.cancel(true);
```

The `true` means the executor should attempt to interrupt the running task.

Conceptually:

```text
Future.cancel(true)
        ↓
request cancellation
        ↓
interrupt worker thread
```

But the task still needs to cooperate.

---

# 26. `Future.cancel(true)` vs `Future.cancel(false)`

```java
future.cancel(true);
```

means:

> Attempt to cancel the task and interrupt it if it is running.

Whereas:

```java
future.cancel(false);
```

does not request interruption of a currently running task.

Conceptually:

```text
cancel(false)
    ↓
do not interrupt running task
```

and:

```text
cancel(true)
    ↓
attempt interruption
```

Neither guarantees that arbitrary code will immediately stop.

---

# 27. ExecutorService Shutdown and Interruption

Consider:

```java
executor.shutdown();
```

This allows previously submitted tasks to complete.

It does not generally interrupt running tasks.

By contrast:

```java
executor.shutdownNow();
```

attempts to stop actively executing tasks, typically by interrupting their worker threads.

Conceptually:

```text
shutdown()
    ↓
finish submitted work
```

while:

```text
shutdownNow()
    ↓
interrupt running workers
+
return queued tasks
```

`shutdownNow()` is still a **best-effort** mechanism.

A task that ignores interruption may continue running.

---

# 28. Example: Graceful Worker Shutdown

```java
class Worker implements Runnable {

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                processTask();
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            cleanup();
        }
    }

    private void processTask() {
        // Process task
    }

    private void cleanup() {
        // Release resources
    }
}
```

Shutdown:

```java
Thread worker = new Thread(new Worker());

worker.start();

// Later
worker.interrupt();
```

This gives:

```text
interrupt
   ↓
worker wakes / observes interruption
   ↓
cleanup
   ↓
thread exits
```

---

# 29. The "Interrupt Flag" Pattern

A common pattern for CPU-bound work is:

```java
while (!Thread.currentThread().isInterrupted()) {
    doWork();
}
```

For blocking work:

```java
try {
    while (!Thread.currentThread().isInterrupted()) {
        doBlockingWork();
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

The two cases are different:

```text
CPU-bound
    ↓
check interrupt status explicitly
```

versus:

```text
Blocking
    ↓
blocking API throws InterruptedException
```

---

# 30. Interruption and `sleep()`

`Thread.sleep()` does not simply "pause the CPU."

The thread enters a timed waiting state.

Conceptually:

```text
RUNNABLE
   ↓
sleep()
   ↓
TIMED_WAITING
   ↓
timeout OR interrupt
   ↓
RUNNABLE
```

If interrupted:

```text
TIMED_WAITING
      ↓
interrupt()
      ↓
InterruptedException
```

---

# 31. Interruption and Thread State

Interruption can cause state transitions.

For example:

```text
RUNNABLE
   |
   | sleep()
   ↓
TIMED_WAITING
   |
   | interrupt()
   ↓
InterruptedException
   |
   ↓
RUNNABLE
```

Similarly:

```text
RUNNABLE
   |
   | wait()
   ↓
WAITING
   |
   | interrupt()
   ↓
InterruptedException
```

The exact observable state depends on timing and the code's subsequent behavior.

---

# 32. Interrupting a Thread That Has Already Terminated

Suppose:

```java
Thread worker = new Thread(() -> {
    System.out.println("Done");
});

worker.start();
worker.join();

worker.interrupt();
```

The thread has already terminated.

Calling `interrupt()` does not bring the thread back to life.

The thread lifecycle is:

```text
NEW
 ↓
RUNNABLE
 ↓
TERMINATED
```

Interruption cannot transition:

```text
TERMINATED → RUNNABLE
```

---

# 33. Interrupting Yourself

A thread can interrupt itself:

```java
Thread.currentThread().interrupt();
```

Example:

```java
public void process() {
    Thread.currentThread().interrupt();
}
```

This sets the current thread's interrupt status.

This is commonly used to restore the interrupt signal after catching `InterruptedException`.

---

# 34. A Subtle Example

Consider:

```java
try {
    Thread.sleep(1000);
} catch (InterruptedException e) {
    System.out.println(
        Thread.currentThread().isInterrupted()
    );
}
```

The result is generally:

```text
false
```

Now consider:

```java
try {
    Thread.sleep(1000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();

    System.out.println(
        Thread.currentThread().isInterrupted()
    );
}
```

Now:

```text
true
```

because the catch block explicitly restored the status.

---

# 35. Common Mistake: Checking the Wrong Thread

This:

```java
thread.isInterrupted();
```

checks the specified thread.

This:

```java
Thread.interrupted();
```

checks the current thread.

Don't confuse:

```java
Thread.interrupted()
```

with:

```java
thread.isInterrupted()
```

---

# 36. Common Mistake: Treating Interrupt as a Forceful Kill

Incorrect mental model:

```text
interrupt()
    ↓
thread immediately dies
```

Correct mental model:

```text
interrupt()
    ↓
cancellation request / signal
    ↓
thread must cooperate
```

---

# 37. Common Mistake: Swallowing InterruptedException

Bad:

```java
catch (InterruptedException e) {
}
```

Also problematic:

```java
catch (InterruptedException e) {
    log.error("Interrupted", e);
}
```

if nothing else is done.

Better:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    return;
}
```

or propagate it:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    throw new RuntimeException(e);
}
```

depending on the application's API and error-handling strategy.

---

# 38. Common Mistake: Using `Thread.stop()`

Avoid:

```java
thread.stop();
```

It is deprecated and unsafe.

Prefer:

```java
thread.interrupt();
```

combined with cooperative cancellation.

---

# 39. Common Mistake: Infinite Loop Ignoring Interruption

Bad:

```java
while (true) {
    processTask();
}
```

If this worker needs to support cancellation, there is no obvious interruption check.

Better:

```java
while (!Thread.currentThread().isInterrupted()) {
    processTask();
}
```

---

# 40. Interruption and Resource Cleanup

Interruption does not eliminate the need for cleanup.

Use:

```java
try {
    acquireResource();
    process();
} finally {
    releaseResource();
}
```

For interruption-aware code:

```java
try {
    process();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
} finally {
    cleanup();
}
```

The goal is:

```text
Cancellation
    ↓
Stop accepting new work
    ↓
Finish / abort current operation safely
    ↓
Release resources
    ↓
Exit
```

---

# 41. Interruption in Production Systems

Interruption is particularly useful for:

* application shutdown
* executor shutdown
* request cancellation
* task cancellation
* timeout handling
* worker shutdown
* background job cancellation
* graceful service termination
* bounded waiting
* resource cleanup

Typical architecture:

```text
Application
     |
     ↓
ExecutorService
     |
     ↓
Worker Threads
     |
     ↓
BlockingQueue
     |
     ↓
Tasks
```

During shutdown:

```text
Application Shutdown
       ↓
executor.shutdown()
       ↓
wait for graceful completion
       ↓
timeout
       ↓
shutdownNow()
       ↓
interrupt workers
       ↓
workers cooperate
       ↓
cleanup
       ↓
terminate
```

---

# 42. Best Practices

### 1. Treat interruption as a cancellation signal

```java
interrupt()
```

means:

> "Please stop what you're doing when it is safe to do so."

---

### 2. Do not ignore `InterruptedException`

Prefer:

```java
Thread.currentThread().interrupt();
```

or propagate the exception.

---

### 3. Preserve the interrupt status when appropriate

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

### 4. Make long-running tasks interruption-aware

```java
while (!Thread.currentThread().isInterrupted()) {
    doWork();
}
```

---

### 5. Use interruptible blocking APIs

Prefer APIs such as:

```java
BlockingQueue.take()
Condition.await()
Lock.lockInterruptibly()
Thread.sleep()
Thread.join()
```

when cancellation responsiveness matters.

---

### 6. Always clean up resources

Use:

```java
finally
```

or try-with-resources where appropriate.

---

### 7. Don't use interruption as a replacement for synchronization

Interruption communicates cancellation.

It does not provide general-purpose synchronization.

---

# 43. Interview Comparison

| Concept                | Purpose                                                    |
| ---------------------- | ---------------------------------------------------------- |
| `interrupt()`          | Request interruption                                       |
| `isInterrupted()`      | Check status without clearing                              |
| `Thread.interrupted()` | Check current thread and clear status                      |
| `InterruptedException` | Signal interruption from interruptible blocking operations |
| `Future.cancel(true)`  | Request cancellation with interruption                     |
| `shutdown()`           | Graceful executor shutdown                                 |
| `shutdownNow()`        | Attempt interruption of running executor tasks             |
| `Thread.stop()`        | Unsafe forceful termination; deprecated                    |

---

# 44. Interview Questions

## Basic

### Q1. What is thread interruption?

Thread interruption is Java's cooperative mechanism for requesting that a thread stop or reconsider its current operation.

### Q2. Does `interrupt()` kill a thread?

No.

It requests interruption and sets the thread's interrupt status or causes an interruptible blocking operation to respond with `InterruptedException`.

### Q3. What is the interrupt flag?

It is the thread's interruption status indicating that an interruption request has been made.

### Q4. How do you check whether a thread was interrupted?

```java
thread.isInterrupted();
```

or for the current thread:

```java
Thread.interrupted();
```

The latter clears the status.

---

# 45. Intermediate Interview Questions

### Q5. Difference between `isInterrupted()` and `Thread.interrupted()`?

```text
isInterrupted()
    ↓
does not clear status

Thread.interrupted()
    ↓
checks current thread
    ↓
clears status
```

### Q6. Why does `InterruptedException` often require restoring the interrupt status?

Because interruptible blocking methods generally clear the interrupt status when throwing `InterruptedException`. Restoring it allows higher-level code to observe the cancellation request.

### Q7. Can a thread ignore interruption?

Yes.

For example:

```java
while (true) {
    doWork();
}
```

If the code never checks the interrupt status and never enters an interruptible operation, interruption may have no practical effect.

### Q8. What happens when a sleeping thread is interrupted?

`Thread.sleep()` throws `InterruptedException`, and the interruption status is cleared as part of that response.

---

# 46. Advanced Interview Questions

### Q9. Why is interruption cooperative?

Because Java cannot safely determine how arbitrary application code should be terminated. The application code must decide how to stop, clean up resources, release state, and terminate.

### Q10. What happens if you catch `InterruptedException` and do nothing?

You may lose the interruption signal, potentially causing cancellation and shutdown mechanisms to malfunction.

### Q11. How does `shutdownNow()` work?

It attempts to interrupt actively executing tasks and returns tasks that were awaiting execution. It does not guarantee that currently running tasks terminate.

### Q12. What is the difference between `lock()` and `lockInterruptibly()`?

`lockInterruptibly()` allows a thread waiting for the lock to respond to interruption by throwing `InterruptedException`.

### Q13. Can interruption guarantee that a thread stops?

No.

It is a cooperative mechanism, not a forced termination mechanism.

---

# 47. SDE2-Level Scenario

### Problem

You have a worker consuming tasks from a queue:

```java
while (true) {
    Task task = queue.take();
    process(task);
}
```

How would you gracefully shut it down?

### Weak solution

```java
while (true) {
    Task task = queue.take();
    process(task);
}
```

There is no cancellation mechanism.

### Better solution

```java
while (!Thread.currentThread().isInterrupted()) {
    try {
        Task task = queue.take();
        process(task);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
    }
}
```

### Why?

Because:

```text
queue.take()
    ↓
worker blocks
    ↓
shutdown
    ↓
interrupt()
    ↓
InterruptedException
    ↓
restore interrupt status
    ↓
break
    ↓
cleanup
    ↓
exit
```

---

# 48. SDE3-Level Considerations

At a higher level, interruption should be considered part of the **cancellation contract** of a concurrent component.

A well-designed component should define:

```text
Can the operation be cancelled?
        ↓
How is cancellation requested?
        ↓
Does cancellation interrupt blocking operations?
        ↓
What happens to partially completed work?
        ↓
What resources must be cleaned up?
        ↓
Can cancellation safely propagate upward?
```

For production systems, consider:

* cancellation propagation
* graceful shutdown
* task ownership
* timeout handling
* resource cleanup
* idempotency
* partial work
* retry behavior
* executor shutdown
* interrupt preservation
* blocking vs non-blocking operations

---

# 49. Mental Model

Keep this model in mind:

```text
                 INTERRUPT
                     |
                     ↓
          +----------------------+
          | Cancellation Signal  |
          +----------------------+
                     |
          +----------+----------+
          |                     |
          ↓                     ↓
   CPU-bound work       Blocking operation
          |                     |
          ↓                     ↓
 isInterrupted()        InterruptedException
          |                     |
          +----------+----------+
                     |
                     ↓
              Handle / Propagate
                     |
                     ↓
                  Cleanup
                     |
                     ↓
               Graceful Exit
```

---

# 50. Key Takeaways

```text
1. interrupt() does NOT kill a thread.

2. Interruption is cooperative.

3. interrupt() requests interruption.

4. isInterrupted() checks status without clearing it.

5. Thread.interrupted() checks the current thread and clears the status.

6. Blocking operations may throw InterruptedException.

7. InterruptedException generally clears the interrupt status.

8. Restore the interrupt status when the interruption should remain visible:
       Thread.currentThread().interrupt();

9. Do not swallow InterruptedException.

10. Use interruption as part of graceful cancellation.

11. Future.cancel(true) attempts interruption.

12. ExecutorService.shutdownNow() attempts interruption of running tasks.

13. lockInterruptibly() supports interruption while waiting for a lock.

14. Interruption is different from synchronization.

15. Good concurrent components define a clear cancellation contract.
```

---

# 51. Quick Reference

```java
// Request interruption
thread.interrupt();

// Check another/specified thread's status
thread.isInterrupted();

// Check current thread's status and clear it
Thread.interrupted();

// Check current thread's status without clearing it
Thread.currentThread().isInterrupted();

// Restore interrupted status
Thread.currentThread().interrupt();
```

### Golden Rule

> **Never think of `interrupt()` as "stop this thread." Think of it as "request that this thread stop what it is doing and cooperate with cancellation."**

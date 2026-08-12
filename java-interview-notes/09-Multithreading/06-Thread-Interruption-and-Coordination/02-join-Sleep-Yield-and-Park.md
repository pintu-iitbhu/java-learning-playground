# `join()`, `sleep()`, `yield()`, and `park()`

## 1. Overview

Java provides several mechanisms that affect how a thread executes, waits, or cooperates with other threads:

```text
join()
sleep()
yield()
LockSupport.park()
LockSupport.unpark()
```

These APIs solve **different concurrency problems**.

A common mistake is treating them as interchangeable because all of them can make a thread stop executing temporarily.

They are fundamentally different:

| Mechanism  | Primary purpose                                                   |
| ---------- | ----------------------------------------------------------------- |
| `join()`   | Wait for another thread to terminate                              |
| `sleep()`  | Pause the current thread for a period of time                     |
| `yield()`  | Hint that the current thread is willing to let another thread run |
| `park()`   | Block the current thread using `LockSupport`                      |
| `unpark()` | Permit a parked thread to continue                                |

The most important mental model is:

```text
join()
    → "Wait for this other thread."

sleep()
    → "Pause myself for some time."

yield()
    → "I am willing to give other threads a chance."

park()
    → "Block me until I am permitted to continue."
```

---

# 2. `join()`

## 2.1 What Is `join()`?

`join()` allows one thread to wait until another thread completes.

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println("Worker started");

    doWork();

    System.out.println("Worker finished");
});

worker.start();

worker.join();

System.out.println("Main thread continues");
```

The execution is conceptually:

```text
Main Thread
    |
    | start()
    ↓
Worker Thread
    |
    | doWork()
    |
    ↓
Worker terminates
    |
    ↓
join() returns
    |
    ↓
Main continues
```

Without `join()`:

```text
Main
 |
 +---- starts Worker
 |
 +---- continues immediately
```

With `join()`:

```text
Main
 |
 +---- starts Worker
 |
 +---- waits
        |
        ↓
     Worker finishes
        |
        ↓
     Main continues
```

---

# 3. Why Do We Need `join()`?

Suppose a program needs a result produced by a worker:

```java
int[] result = new int[1];

Thread worker = new Thread(() -> {
    result[0] = calculate();
});

worker.start();

// Need result here
```

If the main thread immediately reads:

```java
System.out.println(result[0]);
```

the worker might not have completed.

Using:

```java
worker.join();
```

creates the required coordination:

```java
worker.start();
worker.join();

System.out.println(result[0]);
```

---

# 4. `join()` Is About Thread Completion

The purpose of `join()` is not:

```text
pause for N milliseconds
```

It is:

```text
wait until another thread terminates
```

This distinction is important.

```java
worker.join();
```

means:

> Wait for `worker` to finish.

Whereas:

```java
Thread.sleep(1000);
```

means:

> Pause the current thread for approximately one second.

---

# 5. `join(long millis)`

Java also provides:

```java
worker.join(1000);
```

This means:

> Wait for the worker to terminate, but wait no longer than approximately 1000 milliseconds.

Example:

```java
worker.start();

worker.join(1000);

System.out.println("Continue");
```

The main thread continues when either:

```text
Worker terminates
        OR
Timeout expires
```

So:

```text
join(timeout)
       |
       +---- Worker finishes → continue
       |
       +---- Timeout → continue
```

---

# 6. `join()` and `InterruptedException`

`join()` is interruptible.

Example:

```java
try {
    worker.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

Here the **thread waiting in `join()`** is interrupted.

Important:

```text
Thread A
    |
    | join(Thread B)
    ↓
WAITING

Thread A interrupted
    ↓
Thread A receives InterruptedException
```

It does **not** mean Thread B was interrupted.

To interrupt Thread B:

```java
worker.interrupt();
```

These are different operations.

---

# 7. `join()` and Memory Visibility

`join()` also has an important Java Memory Model implication.

Actions performed by a thread happen-before another thread successfully returns from `join()` on that thread.

Conceptually:

```text
Worker Thread
    |
    | writes data
    ↓
Worker terminates
    |
    | happens-before
    ↓
Main Thread
    |
    | join() returns
    ↓
reads data
```

Example:

```java
class Worker implements Runnable {

    int result;

    @Override
    public void run() {
        result = 42;
    }
}
```

Then:

```java
Worker workerTask = new Worker();
Thread worker = new Thread(workerTask);

worker.start();
worker.join();

System.out.println(workerTask.result);
```

After `join()` successfully returns, the actions performed by the worker before termination are visible to the joining thread according to the Java Memory Model.

This is much more important than simply thinking of `join()` as a waiting API.

---

# 8. `sleep()`

## 8.1 What Is `sleep()`?

`Thread.sleep()` causes the **currently executing thread** to pause for a specified duration.

Example:

```java
Thread.sleep(1000);
```

The current thread enters a timed waiting state for approximately one second.

Conceptually:

```text
RUNNABLE
   |
   | sleep(1000)
   ↓
TIMED_WAITING
   |
   | timeout
   ↓
RUNNABLE
```

---

# 9. `sleep()` Does Not Release Locks

This is one of the most important interview points.

Consider:

```java
synchronized (lock) {
    Thread.sleep(5000);
}
```

While sleeping, the thread still owns `lock`.

Conceptually:

```text
Thread
  |
  ↓
acquires lock
  |
  ↓
sleep()
  |
  ↓
TIMED_WAITING
  |
  | still owns lock
  ↓
wake up
  |
  ↓
release lock
```

Another thread trying to acquire the same lock may remain blocked.

Therefore:

> `sleep()` pauses a thread; it does not release the monitor it owns.

---

# 10. `sleep()` Is Static

The API is:

```java
Thread.sleep(1000);
```

It affects the **current thread**.

Calling:

```java
someThread.sleep(1000);
```

does not make `someThread` sleep.

The method is static, so it still causes the currently executing thread to sleep.

Bad mental model:

```java
worker.sleep(1000);
```

means:

> Make worker sleep.

Correct mental model:

```java
Thread.sleep(1000);
```

means:

> Make the currently executing thread sleep.

---

# 11. `sleep()` and `InterruptedException`

`Thread.sleep()` is interruptible.

Example:

```java
try {
    Thread.sleep(10_000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

If another thread executes:

```java
worker.interrupt();
```

while `worker` is sleeping:

```text
TIMED_WAITING
      |
      | interrupt()
      ↓
InterruptedException
      |
      ↓
catch
```

The interrupt status is generally cleared when `InterruptedException` is thrown, so restore it when appropriate:

```java
Thread.currentThread().interrupt();
```

---

# 12. `sleep()` Does Not Guarantee Exact Timing

This:

```java
Thread.sleep(1000);
```

does not guarantee:

> The thread will execute exactly one second later.

It means roughly:

> The thread will not become eligible to resume before the requested duration has elapsed, subject to JVM/OS scheduling and timing behavior.

After the sleep duration:

```text
sleep duration expires
        ↓
thread becomes eligible to run
        ↓
scheduler decides when it actually runs
```

Therefore:

```java
Thread.sleep(1000);
```

should not be used as an exact scheduling mechanism.

---

# 13. `sleep()` Should Not Be Used for Synchronization

Bad:

```java
worker.start();

Thread.sleep(1000);

System.out.println(result);
```

This assumes the worker will finish within one second.

That is unreliable.

The worker could take:

```text
100 ms
500 ms
1 second
2 seconds
10 seconds
```

depending on workload and scheduling.

Use:

```java
worker.join();
```

when the actual requirement is:

> Wait until the worker finishes.

---

# 14. `sleep()` vs `wait()`

A common interview comparison:

| `sleep()`                              | `wait()`                                 |
| -------------------------------------- | ---------------------------------------- |
| `Thread` method                        | `Object` method                          |
| Pauses current thread                  | Waits for notification/interrupt/timeout |
| Does not release monitor               | Releases the monitor                     |
| Can be called without owning a monitor | Must be called while owning the monitor  |
| Throws `InterruptedException`          | Throws `InterruptedException`            |
| Primarily timing-based                 | Primarily coordination-based             |

Example:

```java
synchronized (lock) {
    lock.wait();
}
```

releases `lock`.

But:

```java
synchronized (lock) {
    Thread.sleep(1000);
}
```

keeps `lock`.

---

# 15. `yield()`

## 15.1 What Is `yield()`?

`Thread.yield()` is a scheduling hint.

It tells the scheduler that the current thread is willing to yield its current execution opportunity.

Example:

```java
Thread.yield();
```

Conceptually:

```text
Current Thread
      |
      | yield()
      ↓
"I am willing to let another runnable thread execute."
```

But this is only a **hint**.

---

# 16. `yield()` Does Not Guarantee Anything

Calling:

```java
Thread.yield();
```

does not guarantee:

* another thread will execute
* the current thread will stop
* the current thread will remain paused
* a context switch will happen
* fairness will improve
* lower-priority threads will execute

The JVM and underlying OS scheduler are free to ignore the hint.

Therefore:

> Never use `yield()` for correctness.

---

# 17. Example of `yield()`

```java
Thread worker = new Thread(() -> {
    for (int i = 0; i < 1000; i++) {
        doWork();

        Thread.yield();
    }
});
```

This may influence scheduling, but the program must remain correct even if `yield()` does nothing.

---

# 18. `yield()` vs `sleep()`

| `yield()`                             | `sleep()`                                           |
| ------------------------------------- | --------------------------------------------------- |
| Scheduling hint                       | Explicit timed pause                                |
| No specified duration                 | Specified duration                                  |
| May be ignored                        | Thread won't resume before requested sleep duration |
| Does not throw `InterruptedException` | Throws `InterruptedException`                       |
| Not a synchronization mechanism       | Not a synchronization mechanism                     |
| Should not be used for correctness    | Should not be used for synchronization              |

Mental model:

```text
yield()
    →
"I am willing to let someone else run."

sleep()
    →
"Pause me for this duration."
```

---

# 19. `LockSupport`

`LockSupport` provides low-level primitives for blocking and unparking threads.

Package:

```java
import java.util.concurrent.locks.LockSupport;
```

Core methods:

```java
LockSupport.park();
LockSupport.unpark(thread);
```

There are also timed variants:

```java
LockSupport.parkNanos(...);
LockSupport.parkUntil(...);
```

`LockSupport` is a lower-level concurrency primitive used by higher-level Java concurrency utilities.

---

# 20. `park()`

`park()` blocks the current thread.

Example:

```java
LockSupport.park();
```

Conceptually:

```text
RUNNABLE
    |
    | park()
    ↓
PARKED
    |
    | permit
    ↓
RUNNABLE
```

Unlike `sleep()`, `park()` is not primarily a time-based mechanism.

It is a permit-based blocking mechanism.

---

# 21. `unpark()`

Another thread can allow a parked thread to continue:

```java
LockSupport.unpark(thread);
```

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println("Before park");

    LockSupport.park();

    System.out.println("After park");
});

worker.start();

Thread.sleep(1000);

LockSupport.unpark(worker);
```

Conceptually:

```text
Worker
   |
   | park()
   ↓
PARKED
   |
   | unpark(worker)
   ↓
RUNNABLE
   |
   ↓
continues
```

---

# 22. The Permit Model

The best way to understand `LockSupport` is through its **permit**.

A thread has at most one permit associated with `LockSupport`.

Conceptually:

```text
Permit
  |
  +-- available
  |
  +-- unavailable
```

`park()` consumes the permit if one is available.

If no permit is available, `park()` blocks.

`unpark(thread)` makes the permit available.

Conceptually:

```text
unpark(thread)
      ↓
permit available
      ↓
park()
      ↓
consume permit
      ↓
continue
```

---

# 23. `unpark()` Before `park()`

This is a very important difference from `wait()` / `notify()`.

Consider:

```java
LockSupport.unpark(worker);

worker.start();
```

If the worker later executes:

```java
LockSupport.park();
```

the permit may already be available, so the `park()` returns immediately.

Conceptually:

```text
unpark()
   ↓
permit = available
   ↓
park()
   ↓
consume permit
   ↓
continue
```

This avoids one of the common missed-signal problems associated with naïve `wait()` / `notify()` usage.

---

# 24. `park()` Can Return Spuriously

`park()` may return even when there was no corresponding `unpark()` call.

Therefore, just like condition waiting, code should generally use a condition loop:

```java
while (!condition) {
    LockSupport.park();
}
```

Example:

```java
while (!ready) {
    LockSupport.park();
}

process();
```

The logic should depend on the actual condition, not merely on `park()` returning.

---

# 25. `park()` and Interruption

`park()` responds to interruption.

Example:

```java
LockSupport.park();
```

If another thread executes:

```java
worker.interrupt();
```

the parked thread can return from `park()`.

Important difference:

`park()` does **not** throw `InterruptedException`.

Example:

```java
LockSupport.park();

if (Thread.currentThread().isInterrupted()) {
    // Interrupted
}
```

The interrupt status remains set.

This is different from:

```java
Thread.sleep();
```

which throws `InterruptedException` and generally clears the interrupt status.

---

# 26. `park()` vs `sleep()`

| `park()`                              | `sleep()`                          |
| ------------------------------------- | ---------------------------------- |
| `LockSupport` primitive               | `Thread` API                       |
| Permit-based                          | Time-based                         |
| Can be resumed with `unpark()`        | Resumes after timeout or interrupt |
| Does not throw `InterruptedException` | Throws `InterruptedException`      |
| Responds to interruption              | Responds to interruption           |
| Often used by concurrency utilities   | General-purpose delay              |
| Lower-level primitive                 | Higher-level API                   |

Mental model:

```text
sleep()
    →
timer-based waiting

park()
    →
permit-based blocking
```

---

# 27. `park()` vs `wait()`

| `park()`                             | `wait()`                      |
| ------------------------------------ | ----------------------------- |
| `LockSupport`                        | `Object`                      |
| Does not require synchronized block  | Must own monitor              |
| Uses permit                          | Uses monitor wait set         |
| `unpark(thread)`                     | `notify()/notifyAll()`        |
| Can be called without holding a lock | Requires monitor ownership    |
| No `InterruptedException`            | Throws `InterruptedException` |
| Can return spuriously                | Can return spuriously         |
| Low-level primitive                  | Monitor-based coordination    |

---

# 28. Why `LockSupport` Is Important

`LockSupport` forms an important foundation for Java concurrency implementations.

It is used by concurrency mechanisms such as:

```text
AbstractQueuedSynchronizer (AQS)
    ↓
ReentrantLock
Semaphore
CountDownLatch
FutureTask
many other concurrency utilities
```

AQS uses queuing and parking to efficiently block threads waiting for synchronization resources.

Therefore, understanding `LockSupport` helps you understand the internals of higher-level Java concurrency utilities.

---

# 29. `parkNanos()`

You can park for a bounded amount of time:

```java
LockSupport.parkNanos(1_000_000_000L);
```

This requests parking for approximately one second.

Like `sleep()`, actual execution timing depends on the JVM and OS scheduler.

---

# 30. `parkUntil()`

You can park until an absolute deadline:

```java
LockSupport.parkUntil(deadline);
```

where:

```java
long deadline = System.currentTimeMillis() + 5000;
```

This is useful when a concurrency algorithm is working with absolute deadlines.

---

# 31. Important Properties of `park()`

Remember:

```text
park()
```

does not mean:

> "Sleep for exactly N milliseconds."

It means:

> "Block this thread unless a permit is available, or another event causes parking to return."

Possible causes of return include:

```text
unpark()
interrupt()
spurious return
timeout
```

depending on which `park` variant is used.

---

# 32. `join()` Internally

At the API level:

```java
worker.join();
```

means:

> Wait for `worker` to terminate.

The implementation details are JVM/library dependent, but conceptually `join()` coordinates with the target thread's termination and waiting mechanisms.

For interviews, focus first on:

```text
join()
    ↓
wait for another thread to terminate
```

and then connect it to:

```text
JMM happens-before
```

rather than assuming `join()` is simply:

```java
while (worker.isAlive()) {
    // spin
}
```

It is not a busy-wait loop.

---

# 33. `join()` vs `sleep()` vs `yield()` vs `park()`

This is an important interview table:

| Property                       | `join()`                         | `sleep()`            | `yield()`       | `park()`                    |
| ------------------------------ | -------------------------------- | -------------------- | --------------- | --------------------------- |
| Main purpose                   | Wait for thread completion       | Delay current thread | Scheduling hint | Block current thread        |
| Waits for another thread?      | Yes                              | No                   | No              | Not directly                |
| Time-based?                    | Optional                         | Yes                  | No              | Optional                    |
| Interruptible?                 | Yes                              | Yes                  | No              | Yes                         |
| Throws `InterruptedException`? | Yes                              | Yes                  | No              | No                          |
| Releases monitor?              | Not applicable as a general rule | No                   | No              | No                          |
| Requires lock?                 | No                               | No                   | No              | No                          |
| Low-level primitive?           | No                               | No                   | No              | Yes                         |
| Typical use                    | Thread coordination              | Delay/backoff        | Scheduling hint | Synchronizer implementation |

---

# 34. Thread State Comparison

These APIs can produce different thread states:

```text
join()
    ↓
WAITING
```

or:

```text
join(timeout)
    ↓
TIMED_WAITING
```

`sleep()`:

```text
TIMED_WAITING
```

`park()`:

```text
WAITING
```

or timed waiting for timed variants.

`yield()` does not represent a persistent waiting state; it is simply a scheduling hint.

---

# 35. Common Interview Trap

### Question

What is the difference between:

```java
Thread.sleep(1000);
```

and:

```java
Object.wait(1000);
```

### Answer

`sleep()`:

```text
pause current thread
+
does NOT release monitor
```

`wait()`:

```text
wait for notification/timeout/interruption
+
releases the monitor
+
must be called while owning that monitor
```

---

# 36. Common Interview Trap

### Question

Does `yield()` guarantee that another thread will execute?

No.

It is only a scheduling hint.

The JVM/OS may ignore it.

Never build correctness logic around `yield()`.

---

# 37. Common Interview Trap

### Question

Does `sleep()` release a lock?

No.

Example:

```java
synchronized (lock) {
    Thread.sleep(5000);
}
```

The thread continues holding `lock` while sleeping.

---

# 38. Common Interview Trap

### Question

Can `unpark()` be called before `park()`?

Yes.

This is one of the important properties of `LockSupport`.

The permit can be made available before the thread calls `park()`.

---

# 39. Common Interview Trap

### Question

Does `park()` throw `InterruptedException`?

No.

It returns when interrupted, and the thread's interrupt status remains set.

For example:

```java
LockSupport.park();

if (Thread.currentThread().isInterrupted()) {
    // interruption detected
}
```

---

# 40. Common Interview Trap

### Question

Can `park()` return without `unpark()`?

Yes.

`park()` may return spuriously.

Therefore:

```java
while (!condition) {
    LockSupport.park();
}
```

is safer than:

```java
LockSupport.park();
process();
```

when implementing condition-based coordination.

---

# 41. Choosing the Right API

Use `join()` when:

```text
"I need to wait for this thread to finish."
```

Use `sleep()` when:

```text
"I need a timed delay."
```

Use `yield()` when:

```text
"I am giving the scheduler a hint."
```

but generally avoid relying on it.

Use `park()` when:

```text
"I am implementing or using low-level thread coordination."
```

Use higher-level concurrency utilities instead of directly using `park()` in most application code.

---

# 42. Real-World Example

Suppose a service starts several initialization workers:

```text
Main Thread
   |
   +---- Database Initialization
   |
   +---- Cache Initialization
   |
   +---- Configuration Initialization
```

If the application cannot start until all initialization tasks finish:

```java
databaseThread.start();
cacheThread.start();
configThread.start();

databaseThread.join();
cacheThread.join();
configThread.join();

startApplication();
```

Here `join()` is appropriate.

Do **not** do:

```java
Thread.sleep(5000);
startApplication();
```

because five seconds does not guarantee that initialization has completed.

---

# 43. Real-World Backoff Example

Suppose a worker needs to retry an operation:

```java
while (!Thread.currentThread().isInterrupted()) {
    if (tryOperation()) {
        break;
    }

    try {
        Thread.sleep(100);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
    }
}
```

Here `sleep()` is being used for **backoff**, not synchronization.

For production retry systems, prefer deadline-aware and interruption-aware designs rather than arbitrary sleeps.

---

# 44. Busy Waiting vs Parking

Consider:

```java
while (!ready) {
}
```

This is busy waiting.

The CPU continues executing the loop.

A better blocking approach may be:

```java
while (!ready) {
    LockSupport.park();
}
```

Now the thread can be blocked instead of continuously consuming CPU.

Conceptually:

```text
Busy Wait
    ↓
CPU continuously executes
    ↓
High CPU consumption
```

versus:

```text
park()
    ↓
Thread blocked
    ↓
CPU available for other work
```

---

# 45. Spin-Wait vs Park

Modern concurrency algorithms sometimes use a hybrid strategy:

```text
Short wait
    ↓
spin briefly
    ↓
still unavailable?
    ↓
park
```

Why?

A context switch or park/unpark operation has overhead.

If a resource is expected to become available extremely quickly, a short spin can sometimes be faster.

But spinning consumes CPU.

This is an advanced performance trade-off.

---

# 46. Higher-Level APIs Are Usually Preferable

Application code generally should not manually coordinate complex workflows with:

```java
LockSupport.park();
LockSupport.unpark();
```

Prefer higher-level abstractions where appropriate:

```text
ExecutorService
Future
CompletableFuture
BlockingQueue
CountDownLatch
Semaphore
CyclicBarrier
Phaser
ReentrantLock
Condition
```

`LockSupport` becomes especially valuable when:

* implementing custom synchronizers
* studying AQS
* understanding Java concurrency internals
* implementing specialized coordination mechanisms

---

# 47. Mental Model

Keep these four concepts separate:

```text
                    Thread Operations
                           |
        +------------------+------------------+
        |                  |                  |
        ↓                  ↓                  ↓
      join()            sleep()           yield()
        |                  |                  |
 "Wait for other"    "Pause myself"     "Scheduling hint"
        |
        |
        +----------------------+
                               ↓
                            park()
                               |
                        "Block myself"
                               |
                               ↓
                           unpark()
                               |
                        "Permit progress"
```

---

# 48. Quick Reference

```java
// Wait for another thread
thread.join();

// Wait with timeout
thread.join(1000);

// Sleep current thread
Thread.sleep(1000);

// Give scheduler a hint
Thread.yield();

// Park current thread
LockSupport.park();

// Park for approximately N nanoseconds
LockSupport.parkNanos(1_000_000);

// Unpark a specific thread
LockSupport.unpark(thread);

// Park until an absolute deadline
LockSupport.parkUntil(deadline);
```

---

# 49. Key Takeaways

```text
1. join() waits for another thread to terminate.

2. sleep() pauses the current thread for a duration.

3. yield() is only a scheduling hint.

4. park() blocks the current thread using LockSupport.

5. unpark() provides a permit that can allow a parked thread to continue.

6. sleep() does NOT release monitors.

7. wait() DOES release the monitor.

8. join() and sleep() throw InterruptedException.

9. park() does NOT throw InterruptedException.

10. park() responds to interruption by returning.

11. park() may return spuriously.

12. Always use a condition when building condition-based park loops.

13. join() is for thread-completion coordination.

14. sleep() is for delays/backoff, not synchronization.

15. yield() should never be relied upon for correctness.

16. LockSupport is a low-level primitive underlying important Java concurrency mechanisms.

17. Higher-level concurrency utilities should generally be preferred in application code.
```

---

# 50. Interview Cheat Sheet

```text
join()
→ Wait for another thread to finish.

sleep()
→ Pause current thread.
→ Does not release locks.
→ Throws InterruptedException.

yield()
→ Scheduling hint.
→ May be ignored.
→ Never use for correctness.

park()
→ Block current thread.
→ Permit-based.
→ Does not throw InterruptedException.
→ May return spuriously.
→ Can return because of unpark or interruption.

unpark(thread)
→ Makes a permit available for the target thread.
→ Can happen before park().

wait()
→ Monitor-based waiting.
→ Releases the monitor.
→ Requires monitor ownership.
```

### Golden Rule

> **Use `join()` for completion, `sleep()` for delay, `yield()` only as a scheduler hint, and `park()`/`unpark()` for low-level thread blocking and coordination.**

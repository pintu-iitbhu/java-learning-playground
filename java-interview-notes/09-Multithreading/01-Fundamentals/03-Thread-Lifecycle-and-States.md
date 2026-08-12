# Thread Lifecycle and States

## 1. Overview

A thread does not remain in the same state throughout its lifetime.

From the moment a thread object is created until it finishes execution, it moves through different states depending on whether it has started, is executing, is waiting for a resource, is sleeping, or has completed.

Java exposes six official thread states through:

```java
java.lang.Thread.State
```

The six states are:

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

A simplified lifecycle is:

```text
                  ┌──────────────┐
                  │     NEW      │
                  └──────┬───────┘
                         │ start()
                         ↓
                  ┌──────────────┐
                  │   RUNNABLE   │
                  └──────┬───────┘
                         │
             ┌───────────┼───────────┐
             ↓           ↓           ↓
         BLOCKED      WAITING   TIMED_WAITING
             │           │           │
             └───────────┼───────────┘
                         ↓
                     RUNNABLE
                         │
                         │ run() completes
                         ↓
                  ┌──────────────┐
                  │  TERMINATED  │
                  └──────────────┘
```

Important:

> Java's `Thread.State` represents the state of a thread from the JVM perspective. It should not be interpreted as a complete description of the underlying operating-system scheduler state.

---

# 2. The Six Java Thread States

Java defines exactly six states:

```java
public enum Thread.State {
    NEW,
    RUNNABLE,
    BLOCKED,
    WAITING,
    TIMED_WAITING,
    TERMINATED
}
```

They are defined by the Java platform in:

```java
Thread.State
```

There is no separate Java state called:

```text
RUNNING
```

This is one of the most common interview questions.

---

# 3. NEW

A thread is in the `NEW` state when:

> The thread object has been created but `start()` has not yet been called.

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});
```

At this point:

```text
Thread object created
        ↓
NEW
```

You can verify it:

```java
System.out.println(thread.getState());
```

Output:

```text
NEW
```

---

# 4. Starting a NEW Thread

Calling:

```java
thread.start();
```

causes the thread to become eligible for execution.

Conceptually:

```text
NEW
 ↓
start()
 ↓
RUNNABLE
```

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Running");
});

System.out.println(thread.getState()); // NEW

thread.start();

System.out.println(thread.getState()); // Usually RUNNABLE
```

The exact state observed immediately after `start()` can depend on scheduling.

---

# 5. `start()` vs `run()`

This distinction is extremely important.

### `start()`

```java
thread.start();
```

Requests that the JVM start a new thread of execution.

### `run()`

```java
thread.run();
```

is simply a normal method invocation when called directly.

For example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});

thread.run();
```

This does **not** create a new thread.

The current thread executes `run()`.

Correct:

```java
thread.start();
```

Mental model:

```text
run()
 ↓
Normal method call

start()
 ↓
Starts thread execution
```

---

# 6. RUNNABLE

`RUNNABLE` is the most misunderstood Java thread state.

A Java thread is in `RUNNABLE` when it is:

> Able to run, or potentially running, as defined by the JVM.

Java combines the concepts commonly described as:

```text
Ready
Running
```

into:

```text
RUNNABLE
```

Therefore Java does not expose:

```text
RUNNING
```

as a separate `Thread.State`.

---

# 7. Why Doesn't Java Have a RUNNING State?

Suppose we have:

```text
Core 1 → Thread A
Core 2 → Thread B
```

Both may actually be executing at the same time.

But at another instant:

```text
Core 1 → Thread A
Core 2 → Thread C
```

Thread B may be ready but not currently executing.

The JVM's `RUNNABLE` state encompasses the execution-ready/running condition.

Therefore:

```text
Java State
    RUNNABLE
       ↓
May correspond to
    ready to execute
    OR
    actually executing
```

This is an important distinction between Java's abstraction and the operating system's scheduler.

---

# 8. BLOCKED

A thread enters `BLOCKED` when it is waiting to acquire a monitor lock.

Example:

```java
synchronized (lock) {
    // critical section
}
```

Suppose:

```text
Thread A
    ↓
Acquires lock
    ↓
Executing synchronized block
```

At the same time:

```text
Thread B
    ↓
Attempts synchronized(lock)
    ↓
Lock already owned by Thread A
    ↓
BLOCKED
```

Conceptually:

```text
Thread A
    │
    ├── owns lock
    └── executing

Thread B
    │
    └── BLOCKED
          waiting for lock
```

When Thread A releases the monitor:

```text
Thread A
    ↓
Releases lock

Thread B
    ↓
May acquire lock
    ↓
RUNNABLE
```

---

# 9. BLOCKED Example

```java
public class BlockedExample {

    private static final Object lock = new Object();

    public static void main(String[] args) throws Exception {

        Thread thread1 = new Thread(() -> {
            synchronized (lock) {
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            synchronized (lock) {
                System.out.println("Thread 2 acquired lock");
            }
        });

        thread1.start();

        Thread.sleep(100);

        thread2.start();

        Thread.sleep(100);

        System.out.println(thread2.getState());
    }
}
```

Thread 1 holds the monitor.

Thread 2 attempts to acquire the same monitor.

Thread 2 can therefore enter:

```text
BLOCKED
```

---

# 10. BLOCKED vs WAITING

This distinction is very important.

### BLOCKED

The thread is waiting to acquire a monitor lock.

Example:

```java
synchronized (lock) {
}
```

### WAITING

The thread is waiting indefinitely for another thread to perform some action.

Examples:

```java
Object.wait()
Thread.join()
LockSupport.park()
```

Therefore:

```text
BLOCKED
    ↓
Waiting for monitor acquisition

WAITING
    ↓
Waiting for another thread/event
```

---

# 11. WAITING

A thread enters `WAITING` when it waits indefinitely for another thread to perform a particular action.

Java APIs that can cause `WAITING` include:

```java
Object.wait()
Thread.join()
LockSupport.park()
```

Example:

```java
Thread thread = new Thread(() -> {
    synchronized (lock) {
        try {
            lock.wait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
});
```

The thread waits until another thread performs:

```java
lock.notify();
```

or:

```java
lock.notifyAll();
```

or the thread is interrupted.

---

# 12. WAITING with `join()`

Consider:

```java
Thread worker = new Thread(() -> {
    // perform work
});

worker.start();

worker.join();
```

The thread executing:

```java
worker.join();
```

waits for `worker` to terminate.

Therefore it can enter:

```text
WAITING
```

The important point is:

> `join()` causes the calling thread to wait for another thread to complete.

---

# 13. TIMED_WAITING

`TIMED_WAITING` is similar to `WAITING`, except that the thread waits for a specified maximum amount of time.

Common operations include:

```java
Thread.sleep(...)
Object.wait(timeout)
Thread.join(timeout)
LockSupport.parkNanos(...)
LockSupport.parkUntil(...)
```

Example:

```java
Thread.sleep(5000);
```

The thread enters:

```text
TIMED_WAITING
```

for approximately the requested duration, subject to scheduling and other runtime conditions.

---

# 14. WAITING vs TIMED_WAITING

| State           | Meaning               | Examples                                                   |
| --------------- | --------------------- | ---------------------------------------------------------- |
| `WAITING`       | Wait indefinitely     | `wait()`, `join()`, `park()`                               |
| `TIMED_WAITING` | Wait for bounded time | `sleep()`, `wait(timeout)`, `join(timeout)`, `parkNanos()` |

Simple mental model:

```text
WAITING
    ↓
"Wake me when something happens."

TIMED_WAITING
    ↓
"Wake me when something happens OR when the timeout expires."
```

---

# 15. TERMINATED

A thread enters `TERMINATED` when its execution completes.

For example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});

thread.start();

thread.join();

System.out.println(thread.getState());
```

Output:

```text
TERMINATED
```

Once a thread reaches `TERMINATED`, it cannot be restarted.

---

# 16. Can a TERMINATED Thread Be Started Again?

No.

This is illegal:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});

thread.start();

thread.join();

thread.start(); // Illegal
```

The JVM throws:

```text
IllegalThreadStateException
```

A `Thread` instance can only be started once.

If you need another execution, create another `Thread` object.

---

# 17. Complete Lifecycle

A simplified lifecycle looks like:

```text
                   Thread object created
                           │
                           ↓
                        NEW
                           │
                         start()
                           │
                           ↓
                      RUNNABLE
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ↓                ↓                ↓
       BLOCKED          WAITING      TIMED_WAITING
          │                │                │
          │                │                │
          └────────────────┼────────────────┘
                           ↓
                       RUNNABLE
                           │
                     run() completes
                           ↓
                      TERMINATED
```

But this is not a strict one-way state sequence.

A thread can move repeatedly between states.

For example:

```text
RUNNABLE
   ↓
BLOCKED
   ↓
RUNNABLE
   ↓
WAITING
   ↓
RUNNABLE
   ↓
TIMED_WAITING
   ↓
RUNNABLE
   ↓
TERMINATED
```

---

# 18. Important State Transitions

## NEW → RUNNABLE

Triggered by:

```java
thread.start();
```

---

## RUNNABLE → BLOCKED

Occurs when a thread attempts to acquire a monitor that is currently owned by another thread.

Example:

```java
synchronized (lock) {
}
```

---

## BLOCKED → RUNNABLE

Occurs when the thread successfully becomes eligible to acquire the monitor after the lock becomes available.

---

## RUNNABLE → WAITING

Can happen through:

```java
wait()
join()
LockSupport.park()
```

---

## WAITING → RUNNABLE

Can happen when:

```text
notify()
notifyAll()
joined thread terminates
unpark()
interrupt()
```

depending on the operation that caused the waiting.

---

## RUNNABLE → TIMED_WAITING

Can happen through:

```java
sleep()
wait(timeout)
join(timeout)
parkNanos()
parkUntil()
```

---

## TIMED_WAITING → RUNNABLE

The thread can become runnable when:

```text
Timeout expires
OR
Relevant event occurs
OR
Thread is interrupted
```

depending on the API.

---

## RUNNABLE → TERMINATED

The thread terminates when its `run()` method completes.

```java
public void run() {
    // execution
}
```

After `run()` finishes:

```text
RUNNABLE
   ↓
TERMINATED
```

---

# 19. `sleep()` and Thread State

Consider:

```java
Thread.sleep(5000);
```

The calling thread enters:

```text
TIMED_WAITING
```

Important:

> `sleep()` does not release a monitor lock held by the thread.

For example:

```java
synchronized (lock) {

    Thread.sleep(5000);

}
```

The thread sleeps while still owning the monitor.

Conceptually:

```text
Thread
   ↓
Owns lock
   ↓
sleep()
   ↓
TIMED_WAITING
   ↓
Still owns lock
```

This is different from:

```java
lock.wait();
```

which releases the monitor associated with that object.

---

# 20. `wait()` and Thread State

Consider:

```java
synchronized (lock) {
    lock.wait();
}
```

The thread:

```text
RUNNABLE
    ↓
wait()
    ↓
WAITING
```

An important property is:

> `wait()` releases the monitor lock associated with the object.

Conceptually:

```text
Before wait():

Thread A
    ↓
Owns lock
    ↓
Calls wait()

After wait():

Thread A
    ↓
WAITING
    ↓
Lock released
```

This is one of the key differences between `sleep()` and `wait()`.

---

# 21. `wait()` vs `sleep()`

| Property                 | `wait()`                               | `sleep()`            |
| ------------------------ | -------------------------------------- | -------------------- |
| Defined by               | `Object`                               | `Thread`             |
| Releases monitor?        | Yes                                    | No                   |
| Typical state            | `WAITING` / `TIMED_WAITING`            | `TIMED_WAITING`      |
| Requires owning monitor? | Yes                                    | No                   |
| Woken by                 | `notify`, `notifyAll`, interrupt, etc. | Timeout or interrupt |
| Used for                 | Thread communication                   | Delayed execution    |

Example:

```java
synchronized (lock) {
    lock.wait();
}
```

versus:

```java
Thread.sleep(1000);
```

---

# 22. `join()` and Thread State

Suppose:

```java
Thread worker = new Thread(() -> {
    // long-running work
});

worker.start();

worker.join();
```

The thread that calls:

```java
worker.join();
```

waits for `worker` to terminate.

Therefore:

```text
Calling Thread
      ↓
WAITING

Worker Thread
      ↓
RUNNABLE
      ↓
TERMINATED

Calling Thread
      ↓
RUNNABLE
```

With:

```java
worker.join(1000);
```

the calling thread can enter:

```text
TIMED_WAITING
```

---

# 23. `interrupt()` and Thread States

`interrupt()` is frequently misunderstood.

Calling:

```java
thread.interrupt();
```

does not forcibly kill the thread.

Instead, it requests interruption.

The effect depends on what the target thread is doing.

For example, if a thread is sleeping:

```java
Thread.sleep(10000);
```

an interrupt causes:

```java
InterruptedException
```

to be thrown.

The thread can then decide how to respond.

---

# 24. `BLOCKED` vs `WAITING` vs `TIMED_WAITING`

This is one of the most important interview comparisons.

```text
BLOCKED
    ↓
Waiting to acquire a monitor

WAITING
    ↓
Waiting indefinitely for another action

TIMED_WAITING
    ↓
Waiting for an action or timeout
```

Example:

```java
synchronized (lock) { }
```

→ `BLOCKED` if another thread owns the monitor.

```java
lock.wait();
```

→ `WAITING`.

```java
Thread.sleep(5000);
```

→ `TIMED_WAITING`.

---

# 25. Java State vs OS Thread State

This distinction is important for deep understanding.

Java exposes:

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

The operating system scheduler has its own concepts and states.

For example, an OS may distinguish between:

```text
Running
Runnable
Sleeping
Blocked
Stopped
etc.
```

Java intentionally provides a higher-level abstraction.

Therefore:

> `Thread.State.RUNNABLE` does not mean "the thread is definitely executing on a CPU right now."

It can mean that the thread is eligible to execute or is actually executing.

---

# 26. Thread State Does Not Mean CPU State

Consider:

```text
Thread A → RUNNABLE
Thread B → RUNNABLE
Thread C → RUNNABLE
Thread D → RUNNABLE
```

On a machine with:

```text
2 CPU cores
```

only approximately two threads can be actively executing at a given instant on those cores.

The remaining runnable threads are waiting for CPU scheduling.

Yet Java can report all of them as:

```text
RUNNABLE
```

Therefore:

```text
Java RUNNABLE
       ≠
Currently executing on CPU
```

This is an important interview point.

---

# 27. `getState()`

Java provides:

```java
thread.getState();
```

Example:

```java
Thread thread = new Thread(() -> {
    try {
        Thread.sleep(2000);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
});

System.out.println(thread.getState());

thread.start();

Thread.sleep(100);

System.out.println(thread.getState());

thread.join();

System.out.println(thread.getState());
```

Possible output:

```text
NEW
TIMED_WAITING
TERMINATED
```

The exact observed state depends on timing and scheduling.

---

# 28. Why `getState()` Is Not a Synchronization Mechanism

This is an important practical point.

Do not write concurrency logic like:

```java
while (thread.getState() != Thread.State.TERMINATED) {
    // keep checking
}
```

This is poor synchronization design.

Thread state is primarily useful for:

* Debugging
* Monitoring
* Diagnostics
* Understanding execution

Instead, use proper coordination mechanisms such as:

```java
join()
Future
CountDownLatch
Semaphore
CompletableFuture
ExecutorService
```

depending on the problem.

---

# 29. Thread Lifecycle Example

Consider:

```java
public class ThreadLifecycleExample {

    public static void main(String[] args) throws Exception {

        Object lock = new Object();

        Thread thread = new Thread(() -> {

            synchronized (lock) {

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

            }

        });

        System.out.println(thread.getState());

        thread.start();

        Thread.sleep(100);

        System.out.println(thread.getState());

        thread.join();

        System.out.println(thread.getState());
    }
}
```

Possible lifecycle:

```text
NEW
 ↓
RUNNABLE
 ↓
TIMED_WAITING
 ↓
RUNNABLE
 ↓
TERMINATED
```

The exact observations can vary depending on timing.

---

# 30. Lifecycle Example with BLOCKED

Consider two threads:

```text
Thread A
    ↓
acquires lock
    ↓
sleeps

Thread B
    ↓
tries to acquire same lock
    ↓
BLOCKED
```

Conceptually:

```text
              lock
               │
        ┌──────┴──────┐
        ↓             ↓
    Thread A       Thread B
        │             │
    owns lock       BLOCKED
        │
    sleeping
        │
TIMED_WAITING
```

When Thread A wakes and releases the lock:

```text
Thread A
    ↓
releases lock

Thread B
    ↓
RUNNABLE
    ↓
acquires lock
```

---

# 31. Lifecycle Is Not a Simple Linear Pipeline

A common beginner diagram is:

```text
NEW → RUNNABLE → TERMINATED
```

This is technically incomplete.

A realistic lifecycle is:

```text
                       ┌─────────────┐
                       │     NEW     │
                       └──────┬──────┘
                              │
                           start()
                              │
                              ↓
                       ┌─────────────┐
                       │  RUNNABLE   │
                       └──────┬──────┘
                              │
               ┌──────────────┼──────────────┐
               ↓              ↓              ↓
          ┌─────────┐    ┌─────────┐    ┌───────────────┐
          │ BLOCKED │    │ WAITING │    │ TIMED_WAITING │
          └────┬────┘    └────┬────┘    └───────┬───────┘
               │              │                 │
               └──────────────┼─────────────────┘
                              ↓
                       ┌─────────────┐
                       │  RUNNABLE   │
                       └──────┬──────┘
                              │
                         run() ends
                              │
                              ↓
                       ┌─────────────┐
                       │ TERMINATED  │
                       └─────────────┘
```

---

# 32. Thread Lifecycle and Synchronization

Thread lifecycle states become particularly important when diagnosing concurrency problems.

For example:

```text
Thread A → BLOCKED
Thread B → BLOCKED
```

could indicate lock contention.

If:

```text
Thread A → WAITING
Thread B → WAITING
```

it may indicate that both threads are waiting for events that are never going to occur.

If:

```text
Thread A → RUNNABLE
Thread B → RUNNABLE
```

but CPU utilization is extremely high, the application could be CPU-bound or experiencing excessive runnable-thread contention.

Thread states therefore become useful diagnostic signals.

---

# 33. Thread State and Deadlocks

Suppose:

```text
Thread A
    owns Lock 1
    waits for Lock 2

Thread B
    owns Lock 2
    waits for Lock 1
```

Conceptually:

```text
Thread A → BLOCKED → Lock 2
Thread B → BLOCKED → Lock 1
```

Neither can make progress.

This is a classic deadlock.

Later, we will study:

```text
12-Concurrency-Problems/
└── 01-Deadlock.md
```

in detail.

---

# 34. State Transition Reference

| Current State   | Operation / Event                     | Possible Next State |
| --------------- | ------------------------------------- | ------------------- |
| `NEW`           | `start()`                             | `RUNNABLE`          |
| `RUNNABLE`      | Monitor unavailable                   | `BLOCKED`           |
| `BLOCKED`       | Monitor becomes available             | `RUNNABLE`          |
| `RUNNABLE`      | `wait()`                              | `WAITING`           |
| `RUNNABLE`      | `join()`                              | `WAITING`           |
| `RUNNABLE`      | `park()`                              | `WAITING`           |
| `RUNNABLE`      | `sleep()`                             | `TIMED_WAITING`     |
| `RUNNABLE`      | `wait(timeout)`                       | `TIMED_WAITING`     |
| `RUNNABLE`      | `join(timeout)`                       | `TIMED_WAITING`     |
| `WAITING`       | Notification / completion / interrupt | `RUNNABLE`          |
| `TIMED_WAITING` | Timeout / event / interrupt           | `RUNNABLE`          |
| `RUNNABLE`      | `run()` completes                     | `TERMINATED`        |

The exact transition depends on the operation and circumstances.

---

# 35. Interview Questions

## Basic

### 1. What are the states of a Java thread?

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

### 2. Does Java have a RUNNING state?

No.

Java combines ready-to-run and currently-running execution under:

```text
RUNNABLE
```

### 3. What happens when `start()` is called?

The thread is started and becomes eligible for execution.

### 4. What happens when `run()` is called directly?

It is a normal method call and does not create a new thread.

### 5. Can a terminated thread be restarted?

No.

A thread instance can be started only once.

---

# 36. Intermediate Interview Questions

### 1. Difference between BLOCKED and WAITING?

`BLOCKED` means waiting to acquire a monitor.

`WAITING` means waiting indefinitely for another thread/event.

---

### 2. Difference between WAITING and TIMED_WAITING?

`WAITING` has no specified timeout.

`TIMED_WAITING` has a maximum waiting duration.

---

### 3. Does `sleep()` release a lock?

No.

---

### 4. Does `wait()` release a lock?

Yes, it releases the monitor associated with the object on which `wait()` is invoked.

---

### 5. Why isn't RUNNING a Java thread state?

Java exposes a higher-level lifecycle abstraction where both ready-to-run and currently-executing conditions are represented by `RUNNABLE`.

---

# 37. Advanced Interview Questions

### 1. Can a Java thread be RUNNABLE while not executing on a CPU?

Yes.

`RUNNABLE` can mean that the thread is eligible to run or is currently executing.

---

### 2. Can `getState()` be used to coordinate threads?

It should not be used as a synchronization mechanism.

Use proper coordination primitives.

---

### 3. Why is thread state useful if it isn't precise CPU state?

It provides a useful JVM-level diagnostic abstraction for understanding whether a thread is new, runnable, waiting for a monitor, waiting for another event, sleeping, or terminated.

---

### 4. Can a thread move from WAITING directly to TERMINATED?

Conceptually, a thread must resume execution and complete its `run()` method. The exact sequence of externally observed states can depend on timing, but termination occurs only after execution finishes.

---

### 5. Does BLOCKED mean the thread is sleeping?

No.

`BLOCKED` specifically means that the thread is waiting to acquire a monitor lock.

---

# 38. Common Mistakes

### Mistake 1

```text
RUNNABLE = currently running
```

Not necessarily.

### Mistake 2

```text
sleep() releases lock
```

False.

### Mistake 3

```text
wait() is the same as sleep()
```

False.

### Mistake 4

```text
BLOCKED means waiting for any resource
```

Too broad.

Java's `BLOCKED` specifically represents waiting to acquire a monitor lock.

### Mistake 5

```text
Calling run() starts a new thread
```

False.

### Mistake 6

```text
A thread can be started multiple times
```

False.

---

# 39. Key Takeaways

```text
1. Java defines six thread states.

2. NEW
   → Thread object exists but execution has not started.

3. RUNNABLE
   → Thread is eligible to run or is executing.

4. BLOCKED
   → Waiting to acquire a monitor.

5. WAITING
   → Waiting indefinitely for another action.

6. TIMED_WAITING
   → Waiting with a time limit.

7. TERMINATED
   → Thread execution has completed.

8. Java does not expose a separate RUNNING state.

9. sleep() does not release a monitor.

10. wait() releases the associated monitor.

11. start() creates the thread execution; run() is a normal method call.

12. A Thread object cannot be started more than once.

13. Java Thread.State is a JVM-level abstraction, not a complete representation of OS scheduler state.

14. getState() is useful for diagnostics but should not be used as a synchronization mechanism.
```

---

# 40. Related Topics

* [[01-Fundamentals/01-Introduction-to-Concurrency]]
* [[01-Fundamentals/02-Process-vs-Thread]]
* [[01-Fundamentals/04-Creating-and-Managing-Threads]]
* [[01-Fundamentals/05-Thread-API-and-Thread-Operations]]
* [[02-Concurrency-Fundamentals/03-Thread-Safety]]
* [[03-Synchronization-and-Locks/01-synchronized-and-Monitors]]
* [[05-Thread-Communication/02-wait-notify-notifyAll]]
* [[06-Thread-Interruption-and-Coordination/01-Thread-Interruption]]
* [[07-Executor-Framework/03-ThreadPoolExecutor]]
* [[12-Concurrency-Problems/01-Deadlock]]
* [[13-JVM-OS-and-CPU-Internals/01-Java-Threads-and-OS-Threads]]

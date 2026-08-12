# `wait()`, `notify()`, and `notifyAll()`

## 1. Overview

Java provides three fundamental methods for low-level thread communication:

```java
wait()
notify()
notifyAll()
```

All three methods are defined in:

```java
java.lang.Object
```

They are tightly coupled with Java's **intrinsic locks and monitors**.

Their purpose is not to provide mutual exclusion by themselves. Instead, they allow threads that already coordinate through a monitor to communicate about changes in shared state.

The basic model is:

```text
              Shared State
                   │
          ┌────────┴────────┐
          │                 │
       Thread A           Thread B
          │                 │
       modifies          observes
        state              state
          │                 │
          ↓                 ↓
       notify()          wait()
```

The most important rule is:

> A thread should wait for a condition to become true, not merely wait for another thread to send a notification.

---

# 2. The Three Methods

| Method        | Purpose                                                    |
| ------------- | ---------------------------------------------------------- |
| `wait()`      | Causes the current thread to wait and releases the monitor |
| `notify()`    | Wakes one thread waiting on the same monitor               |
| `notifyAll()` | Wakes all threads waiting on the same monitor              |

All three are instance methods of `Object`:

```java
public final native void wait(long timeout)
public final native void notify()
public final native void notifyAll()
```

The no-argument `wait()` is effectively:

```java
wait(0);
```

where zero means wait indefinitely.

---

# 3. Why Are These Methods in `Object`?

Every Java object can act as an intrinsic lock.

For example:

```java
Object lock = new Object();
```

The object can be used for:

```java
synchronized (lock) {
    // critical section
}
```

and also:

```java
synchronized (lock) {
    lock.wait();
}
```

or:

```java
synchronized (lock) {
    lock.notify();
}
```

Therefore, `wait()`, `notify()`, and `notifyAll()` belong to `Object` rather than `Thread`.

The communication is associated with the **monitor/object being used for synchronization**, not with a particular thread.

---

# 4. The Monitor Rule

The most important rule is:

> The current thread must own the object's monitor before calling `wait()`, `notify()`, or `notifyAll()`.

Correct:

```java
synchronized (lock) {
    lock.wait();
}
```

Correct:

```java
synchronized (lock) {
    lock.notify();
}
```

Correct:

```java
synchronized (lock) {
    lock.notifyAll();
}
```

Incorrect:

```java
lock.wait();
```

This results in:

```text
java.lang.IllegalMonitorStateException
```

The same applies to:

```java
lock.notify();
```

and:

```java
lock.notifyAll();
```

---

# 5. What Exactly Happens During `wait()`?

Consider:

```java
synchronized (lock) {
    lock.wait();
}
```

The conceptual sequence is:

```text
Thread
  │
  │ owns monitor
  ↓
wait()
  │
  ├── release monitor
  │
  ├── enter waiting state
  │
  └── stop executing
```

While the thread is waiting:

```text
Monitor
   │
   └── available to another thread
```

This is the critical difference from `sleep()`.

---

# 6. `wait()` Releases the Monitor

Suppose:

```java
synchronized (lock) {
    lock.wait();
}
```

Thread A owns the monitor.

When A calls `wait()`:

```text
Before wait():

Thread A
   │
   └── owns lock


After wait():

Thread A
   │
   └── WAITING

lock
   │
   └── available
```

Thread B can now acquire the same monitor:

```java
synchronized (lock) {
    // execute
}
```

This behavior is essential for producer-consumer systems.

---

# 7. `wait()` Does Not Release All Locks

This is an important subtlety.

Suppose:

```java
synchronized (lockA) {
    synchronized (lockB) {
        lockB.wait();
    }
}
```

When the thread calls:

```java
lockB.wait();
```

it releases **the monitor of `lockB`**.

It does not automatically release `lockA`.

Conceptually:

```text
Thread
 │
 ├── owns lockA
 │
 ├── owns lockB
 │
 └── wait() on lockB
        │
        ├── releases lockB
        └── continues holding lockA
```

This can create unexpected blocking or even deadlock if locks are poorly designed.

---

# 8. What Happens After `wait()`?

A waiting thread can resume for several reasons:

```text
wait()
  │
  ├── notify()
  │
  ├── notifyAll()
  │
  ├── interrupt()
  │
  ├── timeout
  │
  └── spurious wakeup
```

But waking up does **not** mean the thread immediately continues execution.

It must first reacquire the monitor.

---

# 9. Complete `wait()` Lifecycle

Suppose:

```java
synchronized (lock) {
    while (!ready) {
        lock.wait();
    }

    process();
}
```

The conceptual lifecycle is:

```text
                 Thread A
                    │
                    ↓
             acquire monitor
                    │
                    ↓
             check condition
                    │
             ready == false
                    │
                    ↓
                 wait()
                    │
                    ↓
            release monitor
                    │
                    ↓
                 WAITING
                    │
        ┌───────────┼───────────┐
        │           │           │
     notify()    interrupt()   timeout
        │           │           │
        └───────────┴───────────┘
                    │
                    ↓
          eligible to continue
                    │
                    ↓
          acquire monitor again
                    │
                    ↓
             recheck condition
                    │
             ┌──────┴──────┐
             │             │
          false           true
             │             │
             ↓             ↓
           wait()        continue
```

This is one of the most important mental models for `wait()`.

---

# 10. `notify()`

`notify()` wakes one thread waiting on the object's monitor.

Example:

```java
synchronized (lock) {
    lock.notify();
}
```

Suppose:

```text
Waiting Threads

Thread A
Thread B
Thread C
```

After:

```java
lock.notify();
```

one waiting thread becomes eligible to compete for the monitor.

It is important not to think of `notify()` as:

```text
notify()
   ↓
Thread immediately runs
```

Instead:

```text
notify()
   ↓
one waiter becomes eligible
   ↓
notifying thread still owns monitor
   ↓
notifying thread exits synchronized block
   ↓
waiting thread competes for monitor
   ↓
waiting thread reacquires monitor
   ↓
waiting thread continues
```

---

# 11. `notifyAll()`

`notifyAll()` wakes all threads waiting on the monitor.

Example:

```java
synchronized (lock) {
    lock.notifyAll();
}
```

Suppose:

```text
Waiting Set

A
B
C
D
```

After:

```text
notifyAll()
```

all four become eligible to reacquire the monitor.

But only one can acquire the monitor at a time.

Therefore:

```text
notifyAll()
     │
     ├── A ──┐
     ├── B ──┤
     ├── C ──┼──→ compete for monitor
     └── D ──┘
```

---

# 12. `notify()` Does Not Transfer Ownership

Consider:

```java
synchronized (lock) {
    lock.notify();

    // more work
}
```

The notifying thread still owns the monitor after calling `notify()`.

Therefore:

```text
Thread A
   │
   ├── owns monitor
   │
   ├── notify()
   │
   ├── continues execution
   │
   └── exits synchronized block
             │
             ↓
      monitor becomes available
             │
             ↓
      Thread B can acquire it
```

This is a common interview trap.

---

# 13. Why `while` Instead of `if`?

Never assume that waking means the condition is true.

Incorrect:

```java
synchronized (lock) {
    if (!ready) {
        lock.wait();
    }

    process();
}
```

Preferred:

```java
synchronized (lock) {
    while (!ready) {
        lock.wait();
    }

    process();
}
```

Why?

Because after waking:

1. The condition may have changed.
2. Another thread may have consumed the resource.
3. Another thread may acquire the monitor first.
4. A spurious wakeup may have occurred.

Therefore:

```text
wake up
   ↓
reacquire monitor
   ↓
recheck condition
   ↓
condition true?
   │
   ├── no → wait again
   │
   └── yes → continue
```

---

# 14. Spurious Wakeups

A thread waiting using `wait()` is permitted to wake without receiving a corresponding notification.

This is called a **spurious wakeup**.

Therefore this is unsafe:

```java
if (!condition) {
    wait();
}
```

because the thread could wake while:

```java
condition == false
```

The correct pattern is:

```java
while (!condition) {
    wait();
}
```

This is not merely a style preference.

It is a fundamental concurrency rule.

---

# 15. Condition Predicate

A powerful way to think about `wait()` is:

```text
Predicate
```

For example:

```java
while (queue.isEmpty()) {
    queue.wait();
}
```

The predicate is:

```text
queue.isEmpty()
```

The thread waits while the predicate is true.

When it wakes:

```text
check predicate again
```

Another example:

```java
while (queue.size() == capacity) {
    wait();
}
```

The predicate is:

```text
queue.size() == capacity
```

This leads to the general pattern:

```java
synchronized (lock) {
    while (!condition) {
        lock.wait();
    }

    // operate on shared state
}
```

---

# 16. Producer-Consumer Using `wait()` and `notifyAll()`

Example:

```java
class BoundedBuffer {

    private final Queue<Integer> queue = new LinkedList<>();
    private final int capacity = 10;

    public synchronized void put(int value)
            throws InterruptedException {

        while (queue.size() == capacity) {
            wait();
        }

        queue.add(value);

        notifyAll();
    }

    public synchronized int take()
            throws InterruptedException {

        while (queue.isEmpty()) {
            wait();
        }

        int value = queue.remove();

        notifyAll();

        return value;
    }
}
```

The important logic is:

```text
Producer
   │
   ├── queue full?
   │       │
   │       └── yes → wait()
   │
   ├── add item
   └── notifyAll()
             │
             ↓
Consumer
   │
   ├── queue empty?
   │       │
   │       └── yes → wait()
   │
   ├── remove item
   └── notifyAll()
```

---

# 17. Why `notifyAll()` Is Often Used Here

Suppose multiple producers and consumers exist:

```text
P1
P2
P3

C1
C2
C3
```

If the buffer becomes non-empty, consumers may be able to proceed.

If the buffer becomes non-full, producers may be able to proceed.

Using `notify()` can wake a thread whose condition is still false.

For example:

```text
Buffer becomes non-empty
        ↓
notify()
        ↓
Producer wakes
        ↓
Producer condition:
"buffer is not full"
        ↓
Already true
```

But the desired consumer may remain asleep.

This is one reason `notifyAll()` is often safer in multi-producer/multi-consumer designs.

However, `notifyAll()` may wake many threads unnecessarily, creating a **thundering herd** effect.

---

# 18. Lost Notification

A common misconception is that `notify()` stores a notification for future waiters.

It does not.

Consider:

```text
Thread A:
notify()

Thread B:
wait()
```

If B starts waiting after the notification has already occurred, B does not automatically receive the old notification.

This is why communication should be based on shared state.

Bad conceptual model:

```text
"Wait for notification."
```

Better model:

```text
"Wait until the state satisfies my condition."
```

Example:

```java
synchronized (lock) {
    while (!ready) {
        lock.wait();
    }
}
```

The state:

```java
ready
```

records whether the event has happened.

---

# 19. Correct Signaling Pattern

A robust pattern is:

```java
synchronized (lock) {

    // 1. Modify shared state
    stateChanged = true;

    // 2. Signal waiting threads
    lock.notifyAll();
}
```

Waiting thread:

```java
synchronized (lock) {

    // 1. Check condition
    while (!stateChanged) {

        // 2. Wait
        lock.wait();
    }

    // 3. Use state
}
```

The order matters conceptually:

```text
modify state
     ↓
signal
```

not:

```text
signal
     ↓
modify state
```

---

# 20. `notify()` vs `notifyAll()`

| Aspect                           | `notify()`         | `notifyAll()`                  |
| -------------------------------- | ------------------ | ------------------------------ |
| Threads awakened                 | One                | All                            |
| Lock immediately transferred?    | No                 | No                             |
| Current thread continues?        | Yes                | Yes                            |
| Potential wakeups                | Lower              | Higher                         |
| Complexity                       | Higher             | Usually easier to reason about |
| Risk of waking unsuitable waiter | Higher             | Lower                          |
| Performance                      | Potentially better | Potentially worse              |

There is no universal rule that `notify()` is always better or `notifyAll()` is always better.

The correct choice depends on the waiting conditions and design.

---

# 21. Multiple Conditions Problem

Consider a bounded queue:

```text
Condition 1:
Queue is NOT empty

Condition 2:
Queue is NOT full
```

With intrinsic monitors:

```java
synchronized (lock) {
    wait();
}
```

all waiters share the same monitor wait set.

Conceptually:

```text
Monitor
   │
   └── Wait Set
        ├── Producer 1
        ├── Producer 2
        ├── Consumer 1
        └── Consumer 2
```

This makes precise signaling difficult.

With `ReentrantLock`:

```java
Condition notEmpty = lock.newCondition();
Condition notFull = lock.newCondition();
```

we can separate the wait sets:

```text
Lock
 │
 ├── notEmpty
 │      ├── Consumer 1
 │      └── Consumer 2
 │
 └── notFull
        ├── Producer 1
        └── Producer 2
```

This is one major reason `Condition` can be preferable for sophisticated coordination.

---

# 22. `wait(timeout)`

Java also provides:

```java
wait(long timeout)
```

Example:

```java
synchronized (lock) {
    lock.wait(5000);
}
```

The thread waits for up to approximately five seconds.

It can return earlier because of:

* `notify()`
* `notifyAll()`
* interruption
* spurious wakeup

Therefore, timeout-based waiting should still use a condition loop.

```java
synchronized (lock) {
    long deadline = System.nanoTime() + timeoutNanos;

    while (!condition) {
        long remaining = deadline - System.nanoTime();

        if (remaining <= 0) {
            break;
        }

        TimeUnit.NANOSECONDS.timedWait(lock, remaining);
    }
}
```

For production code, always think about the **remaining timeout**, rather than simply repeatedly waiting for the original timeout.

---

# 23. Interruption While Waiting

A thread waiting with:

```java
wait();
```

can be interrupted.

Example:

```java
try {
    synchronized (lock) {
        lock.wait();
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

A good practice is often to restore the interrupt status:

```java
Thread.currentThread().interrupt();
```

if the current method cannot meaningfully handle the interruption itself.

Important:

> Interruption is a cooperative cancellation mechanism, not a forced thread termination mechanism.

---

# 24. `wait()` and Thread States

A thread calling:

```java
wait();
```

enters:

```text
WAITING
```

A timed wait:

```java
wait(5000);
```

enters:

```text
TIMED_WAITING
```

But there is an important transition when the thread is notified.

Conceptually:

```text
RUNNABLE
   │
   ↓
wait()
   │
   ↓
WAITING
   │
   │ notify()
   ↓
BLOCKED / monitor acquisition
   │
   ↓
RUNNABLE
```

The exact JVM scheduling behavior should not be simplified to "notify makes it RUNNABLE immediately." The thread must reacquire the monitor first.

---

# 25. `WAITING` vs `BLOCKED`

This distinction is important.

### WAITING

A thread can be waiting because of:

```java
Object.wait()
Thread.join()
LockSupport.park()
```

Example:

```text
Thread
  ↓
wait()
  ↓
WAITING
```

### BLOCKED

A thread is blocked because it is attempting to acquire a monitor:

```java
synchronized (lock) {
}
```

when another thread owns it.

```text
Thread A
  ↓
owns lock

Thread B
  ↓
tries synchronized(lock)
  ↓
BLOCKED
```

After notification:

```text
WAITING
   ↓
eligible to reacquire monitor
   ↓
BLOCKED if monitor unavailable
   ↓
acquire monitor
   ↓
RUNNABLE
```

This distinction is extremely useful when reading thread dumps.

---

# 26. `wait()` vs `LockSupport.park()`

Both can suspend a thread, but their programming models differ.

### `wait()`

```java
synchronized (lock) {
    lock.wait();
}
```

Requires monitor ownership.

### `LockSupport.park()`

```java
LockSupport.park();
```

Does not require holding an intrinsic monitor.

`LockSupport` is a lower-level primitive used by higher-level concurrency utilities.

For example, many parts of Java's concurrency framework are built using mechanisms related to:

```text
LockSupport
```

rather than directly exposing `wait()`/`notify()` to application developers.

---

# 27. Why `wait()` Is Not a Replacement for `sleep()`

Bad:

```java
synchronized (lock) {
    lock.wait(1000);
}
```

if your actual requirement is simply:

> "Pause this thread for one second."

Use:

```java
Thread.sleep(1000);
```

Use `wait()` when:

> "Stop executing until some shared condition may have changed."

This distinction is fundamental.

---

# 28. Common Incorrect Pattern

```java
synchronized (lock) {
    while (!ready) {
        lock.wait();
    }

    lock.notifyAll();
}
```

There is usually no reason to notify after simply consuming the condition unless another waiting thread could now make progress.

The signal should correspond to a meaningful state transition.

Think:

```text
What changed?
       ↓
Who could now proceed?
       ↓
Signal those waiters
```

---

# 29. Common Deadlock Scenario

Consider:

```java
synchronized (lockA) {
    lockB.wait();
}
```

This is dangerous if the thread does not own `lockB`.

It immediately fails with:

```text
IllegalMonitorStateException
```

More subtle problems occur when multiple locks are held.

Example:

```java
synchronized (lockA) {
    synchronized (lockB) {
        lockB.wait();
    }
}
```

The thread releases `lockB` but keeps `lockA`.

Another thread may require `lockA` to perform the action that would allow the waiting thread to proceed.

This can produce deadlock-like dependency chains.

---

# 30. `wait()`/`notify()` Design Rules

Use these rules:

```text
Rule 1
Always call wait/notify/notifyAll while owning the monitor.

Rule 2
Wait for a condition, not a notification.

Rule 3
Use while, not if, around wait().

Rule 4
Change state before signaling.

Rule 5
Understand which threads are waiting.

Rule 6
Understand whether notify() is sufficient.

Rule 7
Consider notifyAll() when multiple conditions/waiters exist.

Rule 8
Handle InterruptedException correctly.

Rule 9
Avoid holding unrelated locks while waiting.

Rule 10
Prefer higher-level concurrency utilities when appropriate.
```

---

# 31. When to Use `wait()` / `notify()`

Use these APIs primarily when:

* Learning Java concurrency fundamentals
* Understanding monitor mechanics
* Working with legacy code
* Implementing a low-level synchronization primitive
* You specifically need intrinsic-monitor communication

For new production code, prefer higher-level constructs where they express the problem better:

```text
Producer/Consumer
       ↓
BlockingQueue

Multiple conditions
       ↓
ReentrantLock + Condition

One-time coordination
       ↓
CountDownLatch

Concurrency limiting
       ↓
Semaphore

Phased coordination
       ↓
CyclicBarrier / Phaser

Async workflows
       ↓
CompletableFuture

Task execution
       ↓
ExecutorService
```

---

# 32. Interview Traps

### Trap 1

**Does `wait()` release the lock?**

Yes, it releases the monitor on which `wait()` was called.

---

### Trap 2

**Does `sleep()` release the lock?**

No.

---

### Trap 3

**Does `notify()` release the lock?**

No.

The notifying thread continues to hold the monitor until it exits the synchronized region.

---

### Trap 4

**Does `notifyAll()` execute all waiting threads simultaneously?**

No.

They compete for the monitor.

---

### Trap 5

**Why `while` instead of `if`?**

Because of:

* Spurious wakeups
* Condition changes
* Competition among threads
* Correct condition revalidation

---

### Trap 6

**Can `wait()` be called without `synchronized`?**

Not safely. The current thread must own the monitor or `IllegalMonitorStateException` is thrown.

---

### Trap 7

**Does notification get stored?**

No.

The condition/state should represent the event.

---

### Trap 8

**Why are these methods in `Object`?**

Because the communication mechanism is associated with the object's monitor.

---

# 33. Deep Mental Model

The most useful mental model is:

```text
             SHARED STATE
                  │
                  ↓
             CONDITION
                  │
          ┌───────┴────────┐
          │                │
       WAITING           MODIFY
          │                │
          │                ↓
          │             STATE
          │                │
          │                ↓
          │             SIGNAL
          │                │
          └───────←────────┘
                  │
                  ↓
          REACQUIRE MONITOR
                  │
                  ↓
          RECHECK CONDITION
                  │
             ┌────┴────┐
             │         │
           false      true
             │         │
             ↓         ↓
           wait()    continue
```

This is the foundation behind much more advanced concurrency abstractions.

---

# 34. Key Takeaways

```text
wait()
    ↓
release monitor
    ↓
WAITING
    ↓
notification / interruption / timeout
    ↓
reacquire monitor
    ↓
recheck condition
```

Remember:

* `wait()`, `notify()`, and `notifyAll()` are methods of `Object`.
* They operate around intrinsic monitors.
* The calling thread must own the monitor.
* `wait()` releases the monitor.
* `notify()` wakes one waiting thread.
* `notifyAll()` wakes all waiting threads.
* Notification does not transfer the monitor immediately.
* A waiting thread must reacquire the monitor before continuing.
* Always use a condition loop with `while`.
* Spurious wakeups are possible.
* Notifications are not persistent events.
* Shared state should represent the actual condition.
* `notifyAll()` can be safer but may cause unnecessary wakeups.
* `Condition` provides multiple independent wait sets.
* `BlockingQueue` is usually preferable for producer-consumer scenarios.
* Correct communication requires both **coordination and memory visibility**.

---

# 35. Related Topics

```text
Current Topic
     │
     ├── 01-Thread-Communication.md
     │
     ├── 03-Condition-and-Lock-Communication.md
     │
     ├── 04-Producer-Consumer.md
     │
     ├── 03-Synchronization-and-Locks/
     │      ├── synchronized-and-Monitors
     │      └── Intrinsic-Locks-and-Reentrancy
     │
     └── 11-Java-Memory-Model/
            ├── Happens-Before
            └── Memory-Visibility-and-Reordering
```

The next file should be **`03-Condition-and-Lock-Communication.md`**, where we can go deep into `Condition`, `await()`, `signal()`, `signalAll()`, multiple condition queues, `ReentrantLock`, fairness, interruption, timed waits, and how `Condition` differs internally from monitor-based `wait()`/`notify()`.

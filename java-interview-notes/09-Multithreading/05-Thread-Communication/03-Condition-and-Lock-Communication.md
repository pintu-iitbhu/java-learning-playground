# Condition and Lock Communication

## 1. Overview

Java provides `Condition` as a higher-level thread communication mechanism that works together with explicit `Lock` implementations.

The most common combination is:

```java
Lock lock = new ReentrantLock();
Condition condition = lock.newCondition();
```

A `Condition` allows one or more threads to:

* Wait until a particular condition becomes true.
* Release the associated lock while waiting.
* Be signaled when another thread changes the shared state.
* Maintain multiple independent waiting sets for the same lock.

The basic mapping is:

```text
Object monitor                  Lock + Condition

wait()             ───────→     await()

notify()           ───────→     signal()

notifyAll()        ───────→     signalAll()
```

However, `Condition` is more flexible because one `Lock` can have multiple condition objects.

---

# 2. Why `Condition` Exists

With intrinsic synchronization:

```java
synchronized (lock) {
    lock.wait();
}
```

all threads waiting on the same monitor belong to the same conceptual wait set.

For example:

```text
Monitor
   │
   └── Wait Set
       ├── Producer 1
       ├── Producer 2
       ├── Consumer 1
       └── Consumer 2
```

This becomes difficult when there are multiple independent conditions.

For a bounded queue, we have at least two important conditions:

```text
notFull
notEmpty
```

With `Condition`:

```java
Condition notFull = lock.newCondition();
Condition notEmpty = lock.newCondition();
```

we can separate the waiting threads:

```text
Lock
 │
 ├── notFull
 │      ├── Producer 1
 │      └── Producer 2
 │
 └── notEmpty
        ├── Consumer 1
        └── Consumer 2
```

This provides more precise signaling.

---

# 3. Basic Components

A typical design contains:

```text
ReentrantLock
      │
      ├── Condition A
      │
      └── Condition B
```

Example:

```java
private final ReentrantLock lock = new ReentrantLock();

private final Condition notEmpty =
        lock.newCondition();

private final Condition notFull =
        lock.newCondition();
```

The lock protects the shared state.

The conditions provide communication about that shared state.

---

# 4. Basic `Condition` Example

```java
Lock lock = new ReentrantLock();

Condition condition = lock.newCondition();

lock.lock();

try {
    while (!ready) {
        condition.await();
    }

    // Continue execution

} finally {
    lock.unlock();
}
```

Another thread can signal:

```java
lock.lock();

try {
    ready = true;
    condition.signalAll();

} finally {
    lock.unlock();
}
```

The general pattern is:

```text
Thread A
   │
   ├── acquire lock
   ├── check condition
   ├── await()
   │
   └── release lock while waiting


Thread B
   │
   ├── acquire lock
   ├── change shared state
   ├── signal()
   └── release lock


Thread A
   │
   ├── reacquire lock
   ├── recheck condition
   └── continue
```

---

# 5. `Condition.await()`

`await()` causes the current thread to wait until it is signaled, interrupted, timed out, or otherwise awakened according to the `Condition` contract.

Example:

```java
lock.lock();

try {
    while (!conditionSatisfied) {
        condition.await();
    }

    process();

} finally {
    lock.unlock();
}
```

The critical behavior is:

> `await()` atomically releases the associated lock and suspends the current thread.

When the thread is awakened, it must reacquire the lock before `await()` returns.

---

# 6. Why `while` Is Required

The same fundamental rule from `wait()` applies:

```java
while (!conditionSatisfied) {
    condition.await();
}
```

Do not normally write:

```java
if (!conditionSatisfied) {
    condition.await();
}
```

A thread must revalidate the condition after waking.

Conceptually:

```text
await()
   ↓
thread waits
   ↓
signal
   ↓
thread becomes eligible
   ↓
reacquire lock
   ↓
check condition again
   ↓
true? ── yes → continue
   │
   no
   ↓
await() again
```

This protects against condition changes and wakeups where the predicate is no longer satisfied.

---

# 7. `Condition.signal()`

`signal()` wakes one thread waiting on that particular condition.

Example:

```java
lock.lock();

try {
    stateChanged = true;
    condition.signal();

} finally {
    lock.unlock();
}
```

Important:

> `signal()` does not immediately transfer the lock to the awakened thread.

The signaling thread continues holding the lock until it unlocks it.

Conceptually:

```text
Thread A
   │
   ├── owns lock
   ├── changes state
   ├── signal()
   │
   ├── continues
   │
   └── unlock()
          │
          ↓
Thread B can reacquire lock
```

---

# 8. `Condition.signalAll()`

`signalAll()` wakes all threads waiting on that particular condition.

```java
lock.lock();

try {
    stateChanged = true;
    condition.signalAll();

} finally {
    lock.unlock();
}
```

Suppose:

```text
notEmpty
   │
   ├── Consumer 1
   ├── Consumer 2
   └── Consumer 3
```

After:

```java
notEmpty.signalAll();
```

all three become eligible to reacquire the lock.

They still cannot execute the protected critical section simultaneously.

---

# 9. `signal()` vs `signalAll()`

| Feature                       | `signal()`         | `signalAll()`                         |
| ----------------------------- | ------------------ | ------------------------------------- |
| Wakes                         | One waiter         | All waiters                           |
| Lock transferred immediately? | No                 | No                                    |
| Potential wakeups             | Lower              | Higher                                |
| Efficiency                    | Potentially better | Potentially worse                     |
| Simplicity                    | More complex       | Easier to reason about                |
| Suitable for                  | Precise signaling  | Multiple potentially eligible waiters |

A correct design should choose based on the condition structure rather than blindly preferring one.

---

# 10. Multiple Conditions

This is the major advantage of `Condition`.

Suppose we implement a bounded queue.

We need:

```text
Condition 1:
queue is not full

Condition 2:
queue is not empty
```

Create:

```java
private final ReentrantLock lock = new ReentrantLock();

private final Condition notFull =
        lock.newCondition();

private final Condition notEmpty =
        lock.newCondition();
```

Now producers wait on:

```java
notFull.await();
```

Consumers wait on:

```java
notEmpty.await();
```

This gives:

```text
                    Lock
                     │
              ┌──────┴──────┐
              │             │
           notFull        notEmpty
              │             │
          Producers      Consumers
```

---

# 11. Complete Bounded Queue Example

```java
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBuffer<T> {

    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    private final ReentrantLock lock = new ReentrantLock();

    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero");
        }

        this.capacity = capacity;
    }

    public void put(T item) throws InterruptedException {
        lock.lockInterruptibly();

        try {
            while (queue.size() == capacity) {
                notFull.await();
            }

            queue.add(item);

            notEmpty.signal();

        } finally {
            lock.unlock();
        }
    }

    public T take() throws InterruptedException {
        lock.lockInterruptibly();

        try {
            while (queue.isEmpty()) {
                notEmpty.await();
            }

            T item = queue.remove();

            notFull.signal();

            return item;

        } finally {
            lock.unlock();
        }
    }
}
```

The state transitions are:

```text
PUT

queue full?
    │
    ├── yes → notFull.await()
    │
    └── no
         ↓
      add item
         ↓
    notEmpty.signal()


TAKE

queue empty?
    │
    ├── yes → notEmpty.await()
    │
    └── no
         ↓
     remove item
         ↓
     notFull.signal()
```

---

# 12. Why Two Conditions Are Better Than One

Imagine:

```text
5 Producers
5 Consumers
```

Using a single monitor wait set:

```text
Wait Set
├── P1
├── P2
├── P3
├── P4
├── P5
├── C1
├── C2
├── C3
├── C4
└── C5
```

A notification can wake an inappropriate thread.

With separate conditions:

```text
notFull
├── P1
├── P2
├── P3
├── P4
└── P5

notEmpty
├── C1
├── C2
├── C3
├── C4
└── C5
```

The producer can signal:

```java
notEmpty.signal();
```

and the consumer can signal:

```java
notFull.signal();
```

This is more targeted.

---

# 13. `await()` Releases the Lock

Consider:

```java
lock.lock();

try {
    while (!ready) {
        condition.await();
    }
} finally {
    lock.unlock();
}
```

When `await()` is called:

```text
Before await:

Thread A
   │
   └── owns Lock


During await:

Thread A
   │
   └── WAITING

Lock
   │
   └── available
```

Another thread can acquire the lock and modify the state.

This is essential for condition-based coordination.

---

# 14. `await()` Does Not Release Other Locks

Consider:

```java
lockA.lock();

try {
    lockB.lock();

    try {
        condition.await();
    } finally {
        lockB.unlock();
    }

} finally {
    lockA.unlock();
}
```

`await()` releases the lock associated with that `Condition`:

```text
lockB
```

It does not automatically release:

```text
lockA
```

Therefore:

> Avoid holding unrelated locks while waiting.

Otherwise, another thread may need the unrelated lock to make the condition true, producing deadlock or severe blocking.

---

# 15. `Condition` and Lock Ownership

A `Condition` is associated with a particular `Lock`.

For example:

```java
Condition condition = lock.newCondition();
```

The current thread must hold the associated lock before calling:

```java
condition.await();
```

or:

```java
condition.signal();
```

Calling these methods without owning the lock results in:

```text
IllegalMonitorStateException
```

Example of correct usage:

```java
lock.lock();

try {
    condition.signal();
} finally {
    lock.unlock();
}
```

---

# 16. `await()` vs `wait()`

| `Object.wait()`                      | `Condition.await()`               |
| ------------------------------------ | --------------------------------- |
| Intrinsic monitor                    | Explicit `Lock`                   |
| Associated with object               | Associated with `Lock`            |
| One wait set per monitor             | Multiple conditions per lock      |
| `notify()`                           | `signal()`                        |
| `notifyAll()`                        | `signalAll()`                     |
| Less flexible                        | More flexible                     |
| Requires `synchronized`              | Requires lock ownership           |
| Tightly coupled to intrinsic locking | Explicitly coupled to chosen lock |

Conceptual mapping:

```text
synchronized(lock)
      │
      └── lock.wait()

ReentrantLock
      │
      └── condition.await()
```

---

# 17. Condition Methods

The main methods are:

```java
await()
awaitUninterruptibly()
awaitNanos()
await(long, TimeUnit)
awaitUntil()
signal()
signalAll()
```

They support different waiting and interruption requirements.

---

# 18. `await()` and Interruption

`await()` is interruptible.

Example:

```java
try {
    condition.await();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

If a waiting thread is interrupted:

```text
WAITING
   │
   ↓
interrupt()
   │
   ↓
InterruptedException
```

This makes `Condition` useful for cooperative cancellation.

---

# 19. `awaitUninterruptibly()`

Java also provides:

```java
condition.awaitUninterruptibly();
```

The thread remains waiting even if interrupted.

The interrupt status is preserved according to the method's contract.

Use this carefully.

In most application-level code, being able to respond to interruption is desirable.

---

# 20. Timed Waiting

You can specify a timeout:

```java
condition.await(5, TimeUnit.SECONDS);
```

or:

```java
long remaining =
        condition.awaitNanos(timeoutNanos);
```

This is useful when waiting forever would be dangerous.

Example:

```java
lock.lock();

try {
    while (!ready) {

        if (!condition.await(5, TimeUnit.SECONDS)) {
            throw new TimeoutException();
        }
    }

} finally {
    lock.unlock();
}
```

However, timeout handling becomes more subtle when the condition may remain false after an early wakeup.

---

# 21. Correct Timeout Pattern

A robust approach is to track the remaining time.

Conceptually:

```text
deadline = current time + timeout

while condition is false:

    remaining = deadline - current time

    if remaining <= 0:
        timeout

    await(remaining)
```

Why?

Because a thread can wake before the requested timeout due to:

* signal
* interruption
* condition changes
* other wakeup behavior

You should not restart the full timeout after every wakeup.

---

# 22. `signal()` and State Changes

A common pattern is:

```java
lock.lock();

try {
    // Change shared state
    available = true;

    // Tell a waiter that state may now satisfy its condition
    condition.signal();

} finally {
    lock.unlock();
}
```

The important relationship is:

```text
Change shared state
        ↓
Signal
        ↓
Unlock
```

The signal itself is not the condition.

The shared state is the condition.

---

# 23. Why Signaling While Holding the Lock Matters

Correct:

```java
lock.lock();

try {
    available = true;
    condition.signal();

} finally {
    lock.unlock();
}
```

The state modification and signaling are protected by the same lock.

This provides a coherent synchronization protocol.

It prevents another thread from observing an inconsistent state while the transition is being performed.

---

# 24. Signal Does Not Mean Condition Is Guaranteed

Suppose:

```java
condition.signal();
```

A waiting thread wakes, but another thread could acquire the lock first and modify the state again.

Therefore:

```java
while (!conditionSatisfied) {
    condition.await();
}
```

remains essential.

Think:

```text
signal()
   ↓
"Something may have changed."
```

not:

```text
signal()
   ↓
"The condition is definitely true."
```

---

# 25. Fairness and Conditions

`ReentrantLock` can be created as fair:

```java
ReentrantLock lock =
        new ReentrantLock(true);
```

or non-fair:

```java
ReentrantLock lock =
        new ReentrantLock(false);
```

Fairness affects lock acquisition ordering.

However:

> Fairness does not mean that `signal()` guarantees a particular application-level ordering of awakened threads.

Do not design correctness around assumptions about exact thread scheduling order.

Correctness should come from:

```text
shared state
+
condition checking
+
proper synchronization
```

---

# 26. `signal()` vs `signalAll()` in Bounded Queue

Consider:

```text
Queue capacity = 10
```

A consumer removes one item.

The queue transitions:

```text
FULL
 ↓
one item removed
 ↓
NOT FULL
```

A producer may now proceed.

Therefore:

```java
notFull.signal();
```

can be enough when exactly one additional producer can make useful progress.

Similarly:

```java
notEmpty.signal();
```

can wake a consumer after a producer adds an item.

However, if one state transition can make multiple waiting threads eligible, or if the condition relationships are complex, `signalAll()` may be safer.

---

# 27. The Thundering Herd Problem

Using:

```java
condition.signalAll();
```

with many waiting threads can cause:

```text
signalAll()
    ↓
100 threads wake
    ↓
100 threads compete for lock
    ↓
99 lose
    ↓
99 check condition
    ↓
99 wait again
```

This causes unnecessary scheduling and lock contention.

This is sometimes called the **thundering herd** effect.

Therefore:

```text
signal()
```

can be more efficient when you can safely identify that one waiter is enough.

---

# 28. Lost Signals and Conditions

The same principle from `wait()` applies.

Do not think:

```text
signal()
```

means:

```text
"Store this signal until someone calls await()."
```

Instead, the shared state should represent the event.

Correct:

```java
lock.lock();

try {
    ready = true;
    condition.signalAll();

} finally {
    lock.unlock();
}
```

Waiting thread:

```java
lock.lock();

try {
    while (!ready) {
        condition.await();
    }

} finally {
    lock.unlock();
}
```

Even if the signal happens before the other thread reaches `await()`, the thread sees:

```text
ready == true
```

and does not wait.

---

# 29. Condition Predicate Pattern

The most reusable pattern is:

```java
lock.lock();

try {
    while (!predicate()) {
        condition.await();
    }

    // Work because predicate is true

} finally {
    lock.unlock();
}
```

The signaling side:

```java
lock.lock();

try {
    changeState();

    condition.signalAll();

} finally {
    lock.unlock();
}
```

This can be summarized as:

```text
Waiter:

while (!P)
    await()


Signaler:

change state
signal()
```

where `P` is the predicate that determines whether the thread can proceed.

---

# 30. Example: Thread Waiting for Initialization

Suppose a service must wait until initialization finishes.

```java
class Service {

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition initialized =
            lock.newCondition();

    private boolean ready;

    public void awaitInitialization()
            throws InterruptedException {

        lock.lock();

        try {
            while (!ready) {
                initialized.await();
            }
        } finally {
            lock.unlock();
        }
    }

    public void initialize() {

        lock.lock();

        try {
            // Initialization work
            ready = true;

            initialized.signalAll();

        } finally {
            lock.unlock();
        }
    }
}
```

The condition is:

```text
ready == true
```

The signal merely informs waiting threads that the condition may have changed.

---

# 31. Example: Multiple Conditions

Imagine a system with:

```text
Database connection pool
```

Possible conditions:

```text
connectionAvailable
shutdown
```

With separate conditions:

```java
Condition connectionAvailable =
        lock.newCondition();

Condition shutdown =
        lock.newCondition();
```

This allows different groups of waiting threads to be coordinated independently.

This pattern becomes useful in sophisticated resource managers and scheduling systems.

---

# 32. `Condition` and `ReentrantLock`

`Condition` does not replace `Lock`.

They work together:

```text
ReentrantLock
     │
     ├── protects shared state
     │
     └── Condition
          │
          └── coordinates waiting threads
```

Think of:

```text
Lock
    =
mutual exclusion

Condition
    =
communication around shared state
```

This is conceptually similar to:

```text
synchronized
    =
mutual exclusion

wait/notify
    =
communication
```

---

# 33. Why `Condition` Is More Powerful Than `wait()`

Consider:

```java
Condition notEmpty = lock.newCondition();
Condition notFull = lock.newCondition();
```

One lock:

```text
                    Lock
                     │
             ┌───────┴───────┐
             │               │
          notEmpty         notFull
             │               │
          Consumers       Producers
```

With intrinsic monitors, there is no direct equivalent to having multiple independent wait sets associated with the same monitor.

This is the primary conceptual advantage of `Condition`.

---

# 34. Condition vs BlockingQueue

If your problem is producer-consumer:

```text
Producer
   ↓
Queue
   ↓
Consumer
```

you usually should prefer:

```java
BlockingQueue<T>
```

instead of manually implementing:

```java
ReentrantLock
+
Condition
```

For example:

```java
BlockingQueue<Integer> queue =
        new ArrayBlockingQueue<>(100);

queue.put(10);

Integer value = queue.take();
```

The `BlockingQueue` implementation already handles:

* Blocking
* Signaling
* Capacity
* Thread safety
* Interruptibility
* Correct condition management

Use `Condition` when you are building a custom synchronization abstraction or need coordination that does not map cleanly to an existing higher-level utility.

---

# 35. Condition vs `wait()`/`notify()`

Use `wait()`/`notify()` when:

* Working with intrinsic monitors
* Learning monitor mechanics
* Maintaining legacy code
* The synchronization model is simple

Use `Condition` when:

* Using `ReentrantLock`
* Multiple independent conditions are required
* You need timed/interruptible lock coordination
* Explicit locking is otherwise justified
* Building custom concurrent data structures

Use higher-level utilities when possible.

---

# 36. Common Mistakes

## Mistake 1: Calling `await()` without holding the lock

Incorrect:

```java
condition.await();
```

Correct:

```java
lock.lock();

try {
    condition.await();
} finally {
    lock.unlock();
}
```

---

## Mistake 2: Calling `signal()` without holding the lock

Incorrect:

```java
condition.signal();
```

Correct:

```java
lock.lock();

try {
    condition.signal();
} finally {
    lock.unlock();
}
```

---

## Mistake 3: Using `if`

Incorrect:

```java
if (!ready) {
    condition.await();
}
```

Correct:

```java
while (!ready) {
    condition.await();
}
```

---

## Mistake 4: Signaling without changing state

Bad conceptual design:

```java
condition.signal();
```

without a meaningful state transition.

Better:

```java
stateChanged();

condition.signal();
```

---

## Mistake 5: Holding unrelated locks

Avoid:

```text
Lock A
  ↓
Lock B
  ↓
await on B
  ↓
keep holding A
```

if another thread needs `Lock A` to make the awaited condition true.

---

## Mistake 6: Reimplementing BlockingQueue unnecessarily

If your requirement is simply a bounded producer-consumer queue:

```java
BlockingQueue<T>
```

is generally preferable.

---

# 37. `Condition` in Thread Dumps

A thread waiting on:

```java
condition.await();
```

will typically appear as:

```text
WAITING
```

or:

```text
TIMED_WAITING
```

for timed waits.

The thread may be shown as waiting/parked through the underlying locking machinery.

This is important when debugging production systems.

A thread dump showing many threads waiting on the same condition may indicate:

* No producer is changing the state.
* A signal is missing.
* A condition predicate is incorrect.
* A thread holding the lock is stuck.
* A shutdown path failed.
* There is a resource exhaustion problem.

---

# 38. Internal Conceptual Model

At a conceptual level:

```text
              ReentrantLock
                    │
                    │
              synchronization
                    │
                    ↓
              Condition Object
                    │
            ┌───────┴────────┐
            │                │
        Wait Queue       Signal Operation
            │                │
            ↓                ↓
         await()          signal()
            │
            ↓
       release lock
            │
            ↓
        waiting
            │
            ↓
       signal/interrupt
            │
            ↓
       reacquire lock
            │
            ↓
       await() returns
```

The exact JVM and JDK implementation details are more complicated and involve mechanisms such as:

```text
AbstractQueuedSynchronizer
LockSupport
CAS
volatile state
queues
```

These should be studied separately when covering lock internals.

---

# 39. Connection to AQS

`ReentrantLock` and many other Java concurrency utilities are built around:

```text
AbstractQueuedSynchronizer
(AQS)
```

Conceptually:

```text
ReentrantLock
      │
      ↓
     AQS
      │
      ├── Synchronization queue
      │
      └── Condition queues
```

A `Condition` created from an AQS-based lock maintains waiting threads separately from the lock's main acquisition queue.

This gives the architecture:

```text
                    ReentrantLock
                         │
                         ↓
                        AQS
                    ┌────┴────┐
                    │         │
              Sync Queue   Condition Queue
                    │         │
              lock waiters  await() waiters
```

When a thread is signaled, it is moved toward the lock acquisition process and must reacquire the lock before continuing.

This is a key connection to Java's concurrency internals.

---

# 40. High-Level Execution Flow

Consider:

```java
condition.await();
```

Conceptually:

```text
Thread owns lock
      ↓
await()
      ↓
Thread enters condition waiting structure
      ↓
Thread releases associated lock
      ↓
Thread parks
      ↓
Another thread:
    change state
    signal()
      ↓
Waiting thread becomes eligible
      ↓
Thread competes to reacquire lock
      ↓
Lock acquired
      ↓
await() returns
      ↓
while loop checks predicate
      ↓
Continue
```

This explains why:

```java
while (!condition) {
    await();
}
```

is the fundamental pattern.

---

# 41. Interview Questions

## Basic

1. What is `Condition`?
2. Why is `Condition` used with `Lock`?
3. What is `await()`?
4. What is `signal()`?
5. What is `signalAll()`?
6. What is the difference between `Condition` and `Object.wait()`?
7. Why must `await()` be called while holding the lock?
8. Does `await()` release the lock?
9. Does `signal()` release the lock?
10. Why use `while` instead of `if`?

## Intermediate

1. Why can one `Lock` have multiple `Condition` objects?
2. How does `Condition` solve the multiple-condition problem?
3. Explain `notEmpty` and `notFull`.
4. `signal()` vs `signalAll()`?
5. What is a lost signal?
6. How do conditions avoid lost signals when implemented correctly?
7. What happens when a thread waiting in `await()` is interrupted?
8. What is `awaitUninterruptibly()`?
9. How do timed condition waits work?
10. How does `Condition` relate to `ReentrantLock`?

## Advanced / SDE2

1. Implement a bounded blocking queue using `ReentrantLock` and `Condition`.
2. Why are two conditions useful in a bounded queue?
3. What happens internally when `await()` is called?
4. What happens internally after `signal()`?
5. Why does a signaled thread not immediately execute?
6. What is the relationship between a condition queue and the lock queue?
7. How does `Condition` use AQS?
8. How would you diagnose threads stuck in `await()`?
9. When should you use `signal()` instead of `signalAll()`?
10. How can incorrect condition signaling cause starvation?

## Advanced / SDE3

1. Design a highly concurrent bounded buffer with multiple producers and consumers.
2. How would you minimize unnecessary wakeups?
3. How would you design multiple independent conditions?
4. How would you implement timed `put()` and `take()`?
5. How would you handle interruption correctly?
6. How would you prevent starvation?
7. How does AQS support `Condition`?
8. How does a thread move from a condition wait queue back toward lock acquisition?
9. Compare `Condition`, `BlockingQueue`, `Semaphore`, and `CompletableFuture`.
10. When would building a custom `Condition`-based abstraction be justified?

---

# 42. Key Takeaways

```text
ReentrantLock
      │
      ↓
Condition
      │
      ├── await()
      ├── signal()
      └── signalAll()
```

Remember:

1. `Condition` provides thread communication for explicit locks.
2. A `Condition` is created from a `Lock`.
3. `await()` releases the associated lock while waiting.
4. The waiting thread must reacquire the lock before `await()` returns.
5. `signal()` wakes one waiting thread.
6. `signalAll()` wakes all waiting threads on that condition.
7. Signaling does not immediately transfer the lock.
8. Always use a condition predicate with a `while` loop.
9. One lock can have multiple conditions.
10. Multiple conditions are the major advantage over intrinsic monitor wait sets.
11. State changes and signaling should be performed under the same lock.
12. Avoid holding unrelated locks while waiting.
13. Prefer `BlockingQueue` for standard producer-consumer requirements.
14. `Condition` is especially useful for custom concurrent data structures.
15. `ReentrantLock`/`Condition` ultimately connect to deeper mechanisms such as AQS and `LockSupport`.

---

# 43. Related Topics

```text
05-Thread-Communication/
│
├── 01-Thread-Communication.md
│       │
│       └── General communication concepts
│
├── 02-wait-notify-notifyAll.md
│       │
│       └── Intrinsic monitor communication
│
├── 03-Condition-and-Lock-Communication.md   ← CURRENT
│       │
│       └── Explicit lock communication
│
└── 04-Producer-Consumer.md
        │
        └── Practical communication pattern
```

The next file should be **`04-Producer-Consumer.md`**, where we can build the pattern from scratch, first with `wait()`/`notifyAll()`, then `ReentrantLock` + `Condition`, then `BlockingQueue`, and finally compare the approaches from an SDE2/SDE3 interview and production-design perspective.

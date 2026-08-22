# ReentrantLock

## 1. Overview

`ReentrantLock` is an explicit locking mechanism provided by the Java Concurrency API.

It provides functionality similar to:

```java
synchronized
```

but with additional capabilities such as:

* Explicit lock acquisition and release
* `tryLock()`
* Timed lock acquisition
* Interruptible lock acquisition
* Optional fairness
* Multiple `Condition` objects
* Lock state inspection

Basic usage:

```java
Lock lock = new ReentrantLock();

lock.lock();

try {
    // critical section
} finally {
    lock.unlock();
}
```

The central idea is:

```text
ReentrantLock
     │
     ├── Mutual exclusion
     ├── Reentrancy
     ├── Explicit lock management
     ├── Fairness option
     ├── tryLock()
     ├── Interruptible acquisition
     └── Condition support
```

---

## 2. Why Do We Need `ReentrantLock`?

Java's `synchronized` already provides mutual exclusion:

```java
synchronized (lock) {
    // critical section
}
```

So why would we need `ReentrantLock`?

Because some concurrency problems require more control over lock acquisition.

For example:

```java
if (lock.tryLock()) {
    try {
        // execute only if lock is available
    } finally {
        lock.unlock();
    }
}
```

With `synchronized`, you cannot directly express:

> "Try to acquire this lock, but don't wait indefinitely if it is unavailable."

`ReentrantLock` provides that capability.

---

## 3. Basic Usage

```java
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class Counter {

    private int count;

    private final Lock lock = new ReentrantLock();

    public void increment() {

        lock.lock();

        try {
            count++;
        } finally {
            lock.unlock();
        }
    }
}
```

The important pattern is:

```java
lock.lock();

try {
    // protected code
} finally {
    lock.unlock();
}
```

### Why `finally`?

Because the lock must be released even when the protected code throws an exception.

Without `finally`:

```java
lock.lock();

doSomething();

lock.unlock();
```

If `doSomething()` throws an exception:

```text
lock()
  ↓
doSomething()
  ↓
Exception
  ↓
unlock() never executes
  ↓
Lock remains held
```

This can cause other threads to wait indefinitely.

---

## 4. What Does "Reentrant" Mean?

A lock is **reentrant** when a thread that already owns the lock can acquire it again.

Example:

```java
class Example {

    private final ReentrantLock lock = new ReentrantLock();

    void methodA() {

        lock.lock();

        try {
            methodB();
        } finally {
            lock.unlock();
        }
    }

    void methodB() {

        lock.lock();

        try {
            // work
        } finally {
            lock.unlock();
        }
    }
}
```

Execution:

```text
Thread A
   │
   ├── methodA()
   │
   ├── lock.lock()
   │      hold count = 1
   │
   ├── methodB()
   │
   ├── lock.lock()
   │      hold count = 2
   │
   ├── unlock()
   │      hold count = 1
   │
   └── unlock()
          hold count = 0
```

The lock is released only after the thread has released all of its acquisitions.

---

## 5. Lock Ownership

`ReentrantLock` has an owner.

Conceptually:

```text
ReentrantLock
      │
      ├── Owner → Thread A
      │
      └── Hold Count → 2
```

If Thread A owns the lock:

```java
lock.lock();
```

Thread B attempting:

```java
lock.lock();
```

must wait.

```text
Thread A
   │
   ▼
owns lock
   │
   ▼
critical section


Thread B
   │
   ▼
lock.lock()
   │
   ▼
waits
```

---

## 6. `lock()` vs `unlock()`

### Acquire

```java
lock.lock();
```

The current thread attempts to acquire the lock.

If another thread owns it, the current thread may block until the lock becomes available.

### Release

```java
lock.unlock();
```

The current thread releases one hold on the lock.

Important:

> A thread should only unlock a `ReentrantLock` that it currently owns.

Otherwise:

```text
IllegalMonitorStateException
```

can occur.

---

## 7. `tryLock()`

One of the most useful features of `ReentrantLock` is:

```java
tryLock()
```

It attempts to acquire the lock without waiting indefinitely.

Example:

```java
if (lock.tryLock()) {

    try {
        // lock acquired
    } finally {
        lock.unlock();
    }

} else {
    // lock unavailable
}
```

Conceptually:

```text
tryLock()
    │
    ├── available → acquire
    │
    └── unavailable → return false
```

This can be useful when an application should perform an alternative action instead of blocking.

---

## 8. Timed `tryLock()`

You can also specify a maximum waiting time:

```java
if (lock.tryLock(100, TimeUnit.MILLISECONDS)) {

    try {
        // work
    } finally {
        lock.unlock();
    }
}
```

This means:

> Try to acquire the lock and wait for at most 100 milliseconds.

If the lock cannot be acquired:

```java
false
```

is returned.

The method can also throw:

```java
InterruptedException
```

so callers must handle interruption appropriately.

---

## 9. `lockInterruptibly()`

Another important feature is:

```java
lock.lockInterruptibly();
```

Normal:

```java
lock.lock();
```

does not allow the waiting acquisition to be interrupted in the same way.

With:

```java
lock.lockInterruptibly();
```

a thread waiting to acquire the lock can respond to interruption.

Example:

```java
try {
    lock.lockInterruptibly();

    try {
        // critical section
    } finally {
        lock.unlock();
    }

} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

This is useful when waiting for a lock should be cancellable.

---

## 10. Lock Acquisition Comparison

| Method                | Blocks | Timeout | Responds to Interrupt |
| --------------------- | -----: | ------: | --------------------: |
| `lock()`              |    Yes |      No |                    No |
| `tryLock()`           |     No |      No |                    No |
| `tryLock(timeout)`    |    Yes |     Yes |                   Yes |
| `lockInterruptibly()` |    Yes |      No |                   Yes |

Mental model:

```text
lock()
    ↓
wait until acquired

tryLock()
    ↓
try once

tryLock(timeout)
    ↓
wait up to timeout

lockInterruptibly()
    ↓
wait but allow interruption
```

---

## 11. Fairness

`ReentrantLock` can be created in either fair or non-fair mode.

Default:

```java
ReentrantLock lock = new ReentrantLock();
```

This creates a non-fair lock.

Fair:

```java
ReentrantLock lock = new ReentrantLock(true);
```

The constructor:

```java
ReentrantLock(boolean fair)
```

controls the fairness policy.

---

## 12. Fair vs Non-Fair Lock

### Non-Fair

```java
ReentrantLock lock = new ReentrantLock(false);
```

A thread requesting the lock may acquire it even if another thread has already been waiting.

This can provide better throughput.

Conceptually:

```text
Waiting:
A → B → C

New thread D arrives

D may acquire lock before A
```

### Fair

```java
ReentrantLock lock = new ReentrantLock(true);
```

The lock attempts to honor the order in which threads have been waiting.

Conceptually:

```text
Waiting:
A → B → C

Next acquisition:
A
```

Fairness can reduce starvation but may reduce throughput.

---

## 13. Fairness Trade-Off

```text
Non-Fair
    ↓
Less scheduling overhead
    ↓
Potentially higher throughput
    ↓
Possible starvation


Fair
    ↓
More predictable ordering
    ↓
Lower starvation risk
    ↓
Potentially lower throughput
```

Fairness should be selected based on application requirements rather than assumed to be better.

---

## 14. `ReentrantLock` vs `synchronized`

This is one of the most common Java interview questions.

| Feature                   | `synchronized`       | `ReentrantLock` |
| ------------------------- | -------------------- | --------------- |
| Mutual exclusion          | Yes                  | Yes             |
| Reentrant                 | Yes                  | Yes             |
| Explicit acquire/release  | No                   | Yes             |
| `tryLock()`               | No                   | Yes             |
| Timed acquisition         | No                   | Yes             |
| Interruptible acquisition | No direct equivalent | Yes             |
| Fairness option           | No                   | Yes             |
| `Condition`               | `wait/notify`        | `Condition`     |
| Automatic release         | Yes                  | No              |
| Lock API                  | No                   | Yes             |
| Simplicity                | Higher               | Lower           |
| Risk of forgotten unlock  | Low                  | Higher          |

### Simple rule

Use:

```java
synchronized
```

when you need straightforward mutual exclusion.

Use:

```java
ReentrantLock
```

when you need advanced lock-management features.

---

## 15. Why `ReentrantLock` Requires `finally`

With `synchronized`:

```java
synchronized (lock) {
    process();
}
```

the JVM automatically releases the monitor when the synchronized block exits.

With `ReentrantLock`:

```java
lock.lock();

try {
    process();
} finally {
    lock.unlock();
}
```

the programmer is responsible for releasing the lock.

This is one of the most important differences.

---

## 16. Conditions

`ReentrantLock` integrates with:

```java
Condition
```

Example:

```java
ReentrantLock lock = new ReentrantLock();

Condition condition = lock.newCondition();
```

A condition provides:

```java
await()
signal()
signalAll()
```

Example:

```java
lock.lock();

try {

    while (!ready) {
        condition.await();
    }

    process();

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

This is conceptually similar to:

```java
wait()
notify()
notifyAll()
```

but provides more flexible condition management.

---

## 17. Multiple Conditions

One advantage of `ReentrantLock` is that a single lock can have multiple conditions.

Example:

```java
ReentrantLock lock = new ReentrantLock();

Condition notEmpty = lock.newCondition();
Condition notFull = lock.newCondition();
```

This is useful in bounded-buffer implementations.

Conceptually:

```text
                ReentrantLock
                     │
          ┌──────────┴──────────┐
          ↓                     ↓
      notEmpty               notFull
          │                     │
       readers                writers
```

With intrinsic monitors, there is only one wait set per monitor.

---

## 18. Producer-Consumer Example

```java
class Buffer {

    private final Queue<Integer> queue =
            new ArrayDeque<>();

    private final int capacity = 10;

    private final ReentrantLock lock =
            new ReentrantLock();

    private final Condition notEmpty =
            lock.newCondition();

    private final Condition notFull =
            lock.newCondition();

    public void put(int value) throws InterruptedException {

        lock.lock();

        try {

            while (queue.size() == capacity) {
                notFull.await();
            }

            queue.add(value);

            notEmpty.signal();

        } finally {
            lock.unlock();
        }
    }

    public int take() throws InterruptedException {

        lock.lock();

        try {

            while (queue.isEmpty()) {
                notEmpty.await();
            }

            int value = queue.remove();

            notFull.signal();

            return value;

        } finally {
            lock.unlock();
        }
    }
}
```

The important design is:

```text
Producer
    │
    ▼
notFull
    │
    ▼
add item
    │
    ▼
signal notEmpty


Consumer
    │
    ▼
notEmpty
    │
    ▼
remove item
    │
    ▼
signal notFull
```

---

## 19. `Condition` vs `wait/notify`

| Feature             | `wait/notify`  | `Condition`       |
| ------------------- | -------------- | ----------------- |
| Associated with     | Object monitor | Lock              |
| Wait method         | `wait()`       | `await()`         |
| Signal              | `notify()`     | `signal()`        |
| Signal all          | `notifyAll()`  | `signalAll()`     |
| Multiple conditions | No             | Yes               |
| Requires lock       | Monitor        | Associated `Lock` |
| API flexibility     | Lower          | Higher            |

The conceptual relationship is:

```text
synchronized
    +
wait/notify
```

versus:

```text
ReentrantLock
    +
Condition
```

---

## 20. Lock Scope

Keep the critical section as small as practical.

Bad:

```java
lock.lock();

try {
    validate();

    databaseCall();

    networkCall();

    updateSharedState();

} finally {
    lock.unlock();
}
```

Better:

```java
validate();

databaseCall();

networkCall();

lock.lock();

try {
    updateSharedState();
} finally {
    lock.unlock();
}
```

Only the shared-state update needs protection.

### Important

Do not blindly minimize lock scope if doing so breaks correctness.

Correctness comes first.

---

## 21. Deadlock with `ReentrantLock`

`ReentrantLock` does not automatically prevent deadlocks.

Example:

```java
Thread A:

lockA.lock();

try {
    lockB.lock();

    try {
        // work
    } finally {
        lockB.unlock();
    }

} finally {
    lockA.unlock();
}
```

Thread B:

```java
lockB.lock();

try {
    lockA.lock();

    try {
        // work
    } finally {
        lockA.unlock();
    }

} finally {
    lockB.unlock();
}
```

Potential result:

```text
Thread A
    │
    ├── owns Lock A
    └── waits for Lock B

Thread B
    │
    ├── owns Lock B
    └── waits for Lock A
```

Deadlock.

---

## 22. Using `tryLock()` to Avoid Some Deadlocks

One strategy is to acquire multiple locks using `tryLock()`.

Conceptually:

```java
if (lockA.tryLock()) {

    try {

        if (lockB.tryLock()) {

            try {
                // work
            } finally {
                lockB.unlock();
            }

        } else {
            // could not acquire lockB
        }

    } finally {
        lockA.unlock();
    }
}
```

A more robust design can use:

```java
tryLock(timeout)
```

and retry/back off when acquisition fails.

However:

> `tryLock()` does not magically make a design deadlock-free.

The overall locking protocol must still be correct.

---

## 23. Lock Ordering

A common deadlock-prevention technique is to establish a global lock order.

For example:

```text
Always acquire:

Lock A
   ↓
Lock B
   ↓
Lock C
```

Never:

```text
Thread 1:
A → B

Thread 2:
B → A
```

Instead:

```text
Thread 1:
A → B

Thread 2:
A → B
```

This eliminates one major source of circular wait.

---

## 24. Lock State Inspection

`ReentrantLock` provides methods useful for diagnostics.

Examples:

```java
lock.isLocked();

lock.isHeldByCurrentThread();

lock.getHoldCount();

lock.hasQueuedThreads();

lock.getQueueLength();
```

These can help with debugging and monitoring.

Example:

```java
if (lock.isHeldByCurrentThread()) {
    lock.unlock();
}
```

However, avoid using state-inspection methods as a substitute for proper synchronization logic.

---

## 25. `getHoldCount()`

Because the lock is reentrant:

```java
lock.lock();
lock.lock();
```

the current thread's hold count becomes:

```text
2
```

You can inspect it:

```java
int count = lock.getHoldCount();
```

Then:

```java
lock.unlock();
```

reduces the hold count:

```text
2 → 1
```

and another:

```java
lock.unlock();
```

results in:

```text
1 → 0
```

---

## 26. `isHeldByCurrentThread()`

This method checks whether the current thread owns the lock.

```java
if (lock.isHeldByCurrentThread()) {
    // current thread owns lock
}
```

This can be useful for diagnostics and defensive code, but it should not normally be necessary for ordinary lock management.

The preferred structure remains:

```java
lock.lock();

try {
    // work
} finally {
    lock.unlock();
}
```

---

## 27. `isLocked()` vs `isHeldByCurrentThread()`

These are different.

```java
lock.isLocked();
```

means:

> Is the lock currently held by any thread?

Whereas:

```java
lock.isHeldByCurrentThread();
```

means:

> Does the current thread hold the lock?

Example:

```text
Thread A owns lock

Thread B:
isLocked()              → true
isHeldByCurrentThread() → false
```

---

## 28. Fairness and `tryLock()`

A subtle interview point:

Even when a `ReentrantLock` is configured as fair, untimed:

```java
tryLock()
```

can acquire the lock immediately if it is available without necessarily honoring the fairness queue in the same way as a blocking acquisition.

This is one reason fairness should be understood as a lock-acquisition policy rather than a guarantee that every acquisition strictly follows FIFO order.

---

## 29. `ReentrantLock` Internals

`ReentrantLock` is built using:

```java
AbstractQueuedSynchronizer
```

or **AQS**.

Conceptually:

```text
ReentrantLock
      │
      ▼
AbstractQueuedSynchronizer
      │
      ├── synchronization state
      ├── owner
      └── waiting queue
```

When a thread cannot immediately acquire the lock, AQS provides the infrastructure for managing waiting threads.

Conceptually:

```text
Thread A
   │
   ▼
Lock acquired
   │
   ▼
Critical section


Thread B
   │
   ▼
Acquire attempt
   │
   ▼
AQS queue
   │
   ▼
Wait
```

AQS is a major building block of Java's concurrency framework.

---

## 30. High-Level AQS Model

A simplified conceptual model is:

```text
                 ReentrantLock
                      │
                      ▼
                    AQS
                      │
             ┌────────┴────────┐
             ↓                 ↓
       Synchronization      Wait Queue
           State                │
             │                  ├── Thread B
             │                  ├── Thread C
             │                  └── Thread D
             ↓
       Lock Ownership
```

For a reentrant lock, the state must represent repeated acquisition by the same thread.

Conceptually:

```text
First acquisition
    ↓
state = 1

Same thread acquires again
    ↓
state = 2

unlock()
    ↓
state = 1

unlock()
    ↓
state = 0
```

---

## 31. `ReentrantLock` vs `ReentrantReadWriteLock`

| Feature          | ReentrantLock            | ReentrantReadWriteLock |
| ---------------- | ------------------------ | ---------------------- |
| Lock type        | Exclusive                | Read/write             |
| Multiple readers | No                       | Yes                    |
| Multiple writers | No                       | No                     |
| Reentrant        | Yes                      | Yes                    |
| `tryLock()`      | Yes                      | Yes                    |
| Fairness         | Yes                      | Yes                    |
| Conditions       | Yes                      | Yes, via write lock    |
| Best for         | General exclusive access | Read-heavy workloads   |

Mental model:

```text
ReentrantLock
     ↓
One thread at a time


ReentrantReadWriteLock
     ↓
Many readers
     +
One exclusive writer
```

---

## 32. When Should You Use `ReentrantLock`?

Use it when you need features such as:

### 1. Non-blocking acquisition

```java
tryLock()
```

### 2. Timed acquisition

```java
tryLock(timeout, unit)
```

### 3. Interruptible acquisition

```java
lockInterruptibly()
```

### 4. Fairness

```java
new ReentrantLock(true)
```

### 5. Multiple conditions

```java
lock.newCondition()
```

If none of these are required, `synchronized` is often simpler.

---

## 33. When Should You Prefer `synchronized`?

Prefer:

```java
synchronized
```

when:

* locking requirements are simple
* you don't need timed acquisition
* you don't need `tryLock()`
* you don't need custom fairness
* you don't need multiple conditions
* automatic lock release is desirable
* simpler code is preferred

A useful rule:

```text
Need simple mutual exclusion?
        ↓
synchronized

Need advanced lock control?
        ↓
ReentrantLock
```

---

## 34. Common Mistakes

### Mistake 1: Forgetting `unlock()`

Bad:

```java
lock.lock();

doSomething();

lock.unlock();
```

Better:

```java
lock.lock();

try {
    doSomething();
} finally {
    lock.unlock();
}
```

---

### Mistake 2: Unlocking from another thread

A lock should be released by its owning thread.

Do not design code where one thread acquires the lock and another thread arbitrarily releases it.

---

### Mistake 3: Calling `unlock()` without ownership

```java
lock.unlock();
```

without the current thread owning the lock can result in:

```text
IllegalMonitorStateException
```

---

### Mistake 4: Assuming `tryLock()` solves deadlocks

`tryLock()` is a tool for controlling acquisition behavior.

It does not automatically make a multi-lock design safe.

---

### Mistake 5: Ignoring interruption

If using:

```java
lock.lockInterruptibly();
```

or:

```java
lock.tryLock(timeout, unit);
```

handle `InterruptedException` correctly.

A common pattern is:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

### Mistake 6: Making every method lock manually

Don't introduce explicit locking everywhere.

First determine:

```text
Is state shared?
        ↓
Is mutation possible?
        ↓
Is synchronization actually required?
        ↓
What is the smallest correct critical section?
```

---

## 35. Performance Considerations

`ReentrantLock` is not automatically faster than `synchronized`.

The choice should be based on requirements and measurements.

Potential sources of overhead include:

* lock contention
* blocking
* context switching
* queue management
* cache effects
* critical-section size
* thread count

For high-performance systems, measure:

```text
Throughput
Latency
Lock contention
CPU utilization
Blocked time
Queue length
```

before changing the synchronization strategy.

---

## 36. Production Considerations

When using `ReentrantLock` in production code:

### Keep lock ownership obvious

```java
lock.lock();

try {
    updateState();
} finally {
    lock.unlock();
}
```

### Keep critical sections small

```java
prepareData();

lock.lock();

try {
    updateSharedState();
} finally {
    lock.unlock();
}

performSlowIO();
```

### Avoid inconsistent lock ordering

```text
Always:
A → B → C
```

### Be careful with cancellation

If lock acquisition can block for a long time, consider:

```java
lock.lockInterruptibly();
```

or:

```java
tryLock(timeout)
```

depending on the application.

---

## 37. Interview Questions

### Beginner

1. What is `ReentrantLock`?
2. Why is it called reentrant?
3. How do you use `ReentrantLock`?
4. Why should `unlock()` be inside `finally`?
5. What happens if a thread tries to acquire an already-held lock?
6. What is the difference between `lock()` and `unlock()`?
7. Can multiple threads hold a `ReentrantLock` simultaneously?

### Intermediate

1. What is the difference between `ReentrantLock` and `synchronized`?
2. What is `tryLock()`?
3. What is `lockInterruptibly()`?
4. What is the difference between `tryLock()` and `tryLock(timeout)`?
5. What is a fair `ReentrantLock`?
6. What is lock reentrancy?
7. What happens if `unlock()` is called by a thread that does not own the lock?
8. What is a `Condition`?
9. Why can `ReentrantLock` have multiple conditions?
10. When would you choose `ReentrantLock` over `synchronized`?

### SDE2

1. How does `ReentrantLock` work internally?
2. What is AQS?
3. How does AQS maintain waiting threads?
4. How does reentrancy work internally?
5. How would you avoid deadlock when multiple `ReentrantLock`s are involved?
6. How does fairness affect throughput?
7. How would you implement producer-consumer using `ReentrantLock` and `Condition`?
8. Why is `tryLock()` useful in multi-lock scenarios?
9. What is the difference between `Condition.await()` and `Object.wait()`?
10. When should you prefer `ReentrantLock` over `ReentrantReadWriteLock`?

### SDE3 / Advanced

1. Explain the relationship between `ReentrantLock` and AQS.
2. How does AQS represent exclusive synchronization state?
3. How are waiting threads queued?
4. How does a thread transition from waiting to owning the lock?
5. How does reentrant acquisition affect the synchronization state?
6. How does fair mode differ from non-fair mode internally?
7. Why doesn't `tryLock()` necessarily behave like a fair queued acquisition?
8. How would you diagnose high lock contention in production?
9. How would you redesign a heavily contended `ReentrantLock`?
10. When would lock-free or immutable designs be preferable?

---

## 38. Common Interview Traps

### Trap 1

> "`ReentrantLock` is always better than `synchronized`."

**Incorrect.**

It provides more features, but also introduces explicit lock management and additional complexity.

---

### Trap 2

> "`ReentrantLock` is always faster."

**Incorrect.**

Performance depends on workload, contention, JVM behavior, critical-section size, and application architecture.

---

### Trap 3

> "`tryLock()` blocks until the lock becomes available."

**Incorrect.**

The no-argument version:

```java
tryLock()
```

returns immediately.

---

### Trap 4

> "A fair lock guarantees strict FIFO ordering."

**Not necessarily.**

Fairness provides a stronger acquisition-order policy, but it is not equivalent to a universal strict FIFO guarantee for every interaction with the lock API.

---

### Trap 5

> "Any thread can call `unlock()`."

**Incorrect.**

The thread releasing a `ReentrantLock` must own it.

---

### Trap 6

> "`ReentrantLock` eliminates deadlocks."

**Incorrect.**

Poor lock ordering can still produce deadlocks.

---

## 39. Key Takeaways

```text
1. ReentrantLock provides explicit mutual exclusion.
2. It is reentrant.
3. The owning thread can acquire the same lock multiple times.
4. Every successful acquisition must have a corresponding unlock.
5. unlock() should normally be placed inside finally.
6. tryLock() allows non-blocking acquisition.
7. tryLock(timeout) provides bounded waiting.
8. lockInterruptibly() allows interruptible lock acquisition.
9. ReentrantLock supports fair and non-fair modes.
10. Condition provides flexible thread coordination.
11. A lock can have multiple Condition objects.
12. ReentrantLock does not automatically prevent deadlocks.
13. Lock ordering is important when multiple locks are involved.
14. ReentrantLock is built on AbstractQueuedSynchronizer.
15. synchronized is often preferable when advanced lock features are unnecessary.
```

---

## 40. Mental Model

The simplest way to remember `ReentrantLock`:

```text
                    ReentrantLock
                         │
          ┌──────────────┼──────────────┐
          ↓              ↓              ↓
      Reentrant       Explicit       Advanced
      Ownership       Control        Features
          │              │              │
          ↓              ↓              ├── tryLock()
     Same thread      lock()            ├── timeout
     can acquire     unlock()           ├── interrupt
     repeatedly                        ├── fairness
                                       └── Condition
```

Compare the two primary Java locking mechanisms:

```text
                 Locking
                    │
          ┌─────────┴─────────┐
          ↓                   ↓
     synchronized       ReentrantLock
          │                   │
    Simple / automatic   Flexible / explicit
          │                   │
    Monitor             Advanced APIs
          │                   │
    wait/notify          Condition
                              │
                       tryLock / timeout
                              │
                       interruptibility
                              │
                           fairness
```

---

## 41. Related Topics

This topic connects directly to:

```text
synchronized
      ↓
Intrinsic Locks
      ↓
ReentrantLock
      │
      ├── Condition
      │
      ├── tryLock
      │
      ├── Fairness
      │
      └── AQS
            │
            ├── ReentrantReadWriteLock
            │
            └── Other synchronizers
```

### Next Topic

```text
03-Synchronization-and-Locks/
└── 04-ReadWriteLock-and-ReentrantReadWriteLock.md
```

The next topic extends the exclusive locking model into **shared read access + exclusive write access**, which is the foundation for understanding `ReentrantReadWriteLock` and later `StampedLock`.

# Deadlock

> A **deadlock** is a concurrency condition in which two or more threads are permanently blocked because each thread is waiting for a resource or lock held by another thread in the same dependency cycle.

Deadlock is one of the most important concurrency problems to understand because it can cause a production system to become partially or completely unresponsive while consuming little or no CPU.

---

## 1. What Is Deadlock?

Consider two threads and two locks:

```text
Thread-1                         Thread-2

Lock A                           Lock B
  ↓                                ↓
needs Lock B                    needs Lock A
  ↓                                ↓
waits for B                     waits for A
```

Neither thread can continue:

```text
Thread-1 holds A → waits for B
Thread-2 holds B → waits for A
```

Therefore:

```text
Thread-1 → waiting for Thread-2
Thread-2 → waiting for Thread-1
```

This circular dependency causes a **deadlock**.

### Simple definition

> Deadlock occurs when a set of threads are permanently waiting for one another to release resources.

---

# 2. Simple Java Example

```java
public class DeadlockExample {

    private static final Object LOCK_A = new Object();
    private static final Object LOCK_B = new Object();

    public static void main(String[] args) {

        Thread thread1 = new Thread(() -> {
            synchronized (LOCK_A) {
                System.out.println("Thread-1 acquired LOCK_A");

                sleep();

                synchronized (LOCK_B) {
                    System.out.println("Thread-1 acquired LOCK_B");
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            synchronized (LOCK_B) {
                System.out.println("Thread-2 acquired LOCK_B");

                sleep();

                synchronized (LOCK_A) {
                    System.out.println("Thread-2 acquired LOCK_A");
                }
            }
        });

        thread1.start();
        thread2.start();
    }

    private static void sleep() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

Possible execution:

```text
Thread-1:
    acquire LOCK_A
    ↓
    wait for LOCK_B

Thread-2:
    acquire LOCK_B
    ↓
    wait for LOCK_A
```

Final state:

```text
LOCK_A → owned by Thread-1
LOCK_B → owned by Thread-2

Thread-1 → WAITING/BLOCKED for LOCK_B
Thread-2 → WAITING/BLOCKED for LOCK_A
```

Neither thread can make progress.

---

# 3. Why Does Deadlock Happen?

Deadlock is not simply "multiple threads waiting."

A deadlock requires a specific combination of conditions.

The classic four necessary conditions are called the **Coffman conditions**.

---

# 4. Four Necessary Conditions for Deadlock

All four conditions must exist simultaneously for a traditional deadlock to occur.

```text
1. Mutual Exclusion
2. Hold and Wait
3. No Preemption
4. Circular Wait
```

---

## 4.1 Mutual Exclusion

A resource can be owned by only one thread at a time.

For example:

```java
synchronized (lock) {
    // only one thread can execute here at a time
}
```

If Thread-A owns the lock:

```text
LOCK
  ↓
Thread-A
```

Thread-B cannot acquire it until Thread-A releases it.

---

## 4.2 Hold and Wait

A thread is holding one resource while waiting for another resource.

Example:

```text
Thread-1

holds Lock-A
      +
waits for Lock-B
```

This is the dangerous combination:

```text
hold resource
      +
wait for another resource
```

---

## 4.3 No Preemption

The resource cannot simply be forcibly taken away from the thread holding it.

For example, Java's intrinsic monitor locks cannot normally be forcibly removed from another thread.

If:

```text
Thread-1 owns Lock-A
```

Thread-2 cannot simply say:

```text
"Give me Lock-A."
```

The lock becomes available only when Thread-1 exits the synchronized region.

---

## 4.4 Circular Wait

A circular dependency exists between threads.

Example:

```text
Thread-1 → waits for Lock-B
             ↑
             │
Thread-2 → owns Lock-B
   │
   ↓
waits for Lock-A
   ↑
   │
Thread-1 owns Lock-A
```

Simplified:

```text
Thread-1
    ↓
 waits for
    ↓
Thread-2
    ↓
 waits for
    ↓
Thread-1
```

This is the defining cycle.

---

# 5. Deadlock Graph

Deadlocks can be represented using a **wait-for graph**.

Example:

```text
Thread-1 ─────waits for────→ Thread-2
    ↑                            │
    │                            │
    └───────waits for────────────┘
```

For multiple locks:

```text
Thread-1 → Lock-B → Thread-2
    ↑                    │
    │                    ↓
 Lock-A ← Thread-2
```

More generally:

```text
T1 → T2 → T3 → T1
```

A cycle in the dependency graph indicates a potential deadlock.

---

# 6. Deadlock vs Normal Blocking

Not every blocked thread indicates a deadlock.

### Normal blocking

```text
Thread-1
   ↓
waits for Lock-A
   ↓
Thread-2 owns Lock-A
   ↓
Thread-2 finishes
   ↓
Lock-A released
   ↓
Thread-1 continues
```

The dependency eventually disappears.

### Deadlock

```text
Thread-1
   ↓
waits for Thread-2

Thread-2
   ↓
waits for Thread-1
```

Neither can proceed.

### Key difference

> **Blocking is not necessarily a deadlock. Deadlock requires permanent circular waiting.**

---

# 7. Deadlock with `ReentrantLock`

Deadlocks are not limited to `synchronized`.

```java
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockDeadlock {

    private static final Lock LOCK_A = new ReentrantLock();
    private static final Lock LOCK_B = new ReentrantLock();

    public static void main(String[] args) {

        Thread thread1 = new Thread(() -> {
            LOCK_A.lock();

            try {
                System.out.println("Thread-1 acquired A");

                sleep();

                LOCK_B.lock();

                try {
                    System.out.println("Thread-1 acquired B");
                } finally {
                    LOCK_B.unlock();
                }

            } finally {
                LOCK_A.unlock();
            }
        });

        Thread thread2 = new Thread(() -> {
            LOCK_B.lock();

            try {
                System.out.println("Thread-2 acquired B");

                sleep();

                LOCK_A.lock();

                try {
                    System.out.println("Thread-2 acquired A");
                } finally {
                    LOCK_A.unlock();
                }

            } finally {
                LOCK_B.unlock();
            }
        });

        thread1.start();
        thread2.start();
    }

    private static void sleep() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

The problem remains:

```text
Thread-1:
    A → B

Thread-2:
    B → A
```

---

# 8. The Most Common Cause: Inconsistent Lock Ordering

One of the most common causes of deadlock is acquiring multiple locks in different orders.

Bad:

```java
Thread-1:
    lock(A)
    lock(B)
```

while another thread does:

```java
Thread-2:
    lock(B)
    lock(A)
```

This creates:

```text
T1 → A → B
T2 → B → A
```

Potential deadlock.

---

# 9. Preventing Deadlock with Lock Ordering

The simplest solution is to establish a **global lock ordering**.

For example:

```text
Lock-A < Lock-B < Lock-C
```

Every thread must acquire locks in that order.

Correct:

```java
lock(A);
lock(B);
```

and:

```java
lock(A);
lock(B);
```

Even if two threads need both locks, they follow the same ordering.

Therefore:

```text
T1 → A → B
T2 → A → B
```

No circular dependency is possible.

---

# 10. Lock Ordering Example

```java
public void transfer(Account from, Account to, int amount) {

    Account first;
    Account second;

    if (from.getId() < to.getId()) {
        first = from;
        second = to;
    } else {
        first = to;
        second = from;
    }

    synchronized (first) {
        synchronized (second) {
            from.withdraw(amount);
            to.deposit(amount);
        }
    }
}
```

The important idea is:

```text
Always acquire the lower-ordered lock first.
```

This pattern is particularly useful when transferring money between two accounts.

---

# 11. Deadlock Prevention Strategies

There are several approaches.

## 11.1 Consistent Lock Ordering

Prefer a global ordering:

```text
Lock-A
   ↓
Lock-B
   ↓
Lock-C
```

Never acquire:

```text
B → A
```

if the system defines:

```text
A → B
```

---

## 11.2 Avoid Holding Locks for Long Periods

Bad:

```java
synchronized (lock) {

    performDatabaseCall();

    callExternalService();

    performFileOperation();

    expensiveCalculation();
}
```

The lock is held while performing unrelated and potentially slow operations.

Prefer:

```text
Acquire lock
    ↓
Update shared state
    ↓
Release lock
    ↓
Perform expensive operation
```

Smaller critical sections reduce contention and reduce opportunities for deadlock.

---

# 12. Avoid Nested Locks When Possible

Nested locks increase the number of dependencies.

Risky:

```java
synchronized (lockA) {

    synchronized (lockB) {

        synchronized (lockC) {

            // work
        }
    }
}
```

The more locks involved, the more complex the dependency graph becomes.

Prefer designs that minimize simultaneous lock ownership.

---

# 13. Use `tryLock()`

`ReentrantLock` provides:

```java
tryLock()
```

which can avoid indefinite waiting.

Example:

```java
if (lockA.tryLock()) {
    try {
        if (lockB.tryLock()) {
            try {
                // critical section
            } finally {
                lockB.unlock();
            }
        }
    } finally {
        lockA.unlock();
    }
}
```

You can also use a timeout:

```java
if (lock.tryLock(1, TimeUnit.SECONDS)) {
    try {
        // critical section
    } finally {
        lock.unlock();
    }
}
```

Now a thread does not necessarily wait forever.

---

# 14. Timed Lock Acquisition

A more robust approach:

```java
try {
    if (lockA.tryLock(1, TimeUnit.SECONDS)) {
        try {
            if (lockB.tryLock(1, TimeUnit.SECONDS)) {
                try {
                    // work
                } finally {
                    lockB.unlock();
                }
            }
        } finally {
            lockA.unlock();
        }
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

If the second lock cannot be acquired:

```text
timeout
   ↓
release first lock
   ↓
retry / abort / fallback
```

This can prevent indefinite waiting.

---

# 15. Avoid Unnecessary Shared Mutable State

One of the strongest concurrency strategies is:

> Don't synchronize something that doesn't need to be shared.

Instead of:

```text
Many threads
     ↓
Shared mutable object
     ↓
Locks
```

prefer:

```text
Thread
  ↓
Local state
  ↓
Immutable result
```

Useful techniques include:

* immutability
* local variables
* thread confinement
* stateless services
* message passing
* concurrent collections
* atomic variables

---

# 16. Deadlock and Database Transactions

Deadlock is not only a Java threading problem.

Databases can also experience deadlocks.

Example:

```text
Transaction-1:
    locks Row-A
    waits for Row-B

Transaction-2:
    locks Row-B
    waits for Row-A
```

Same fundamental structure:

```text
T1 → Resource-B
T2 → Resource-A
```

This is why consistent resource ordering is useful beyond Java locks.

---

# 17. Deadlock Detection in Java

Java provides tools to inspect thread states.

### `jstack`

A thread dump can identify deadlocks.

Example:

```bash
jstack <pid>
```

A JVM thread dump can contain information similar to:

```text
Found one Java-level deadlock:

"Thread-1":
  waiting to lock monitor X
  which is held by "Thread-2"

"Thread-2":
  waiting to lock monitor Y
  which is held by "Thread-1"
```

This is one of the most useful production debugging techniques.

---

# 18. Using `ThreadMXBean`

Java also provides programmatic deadlock detection through:

```java
java.lang.management.ThreadMXBean
```

Example:

```java
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

public class DeadlockDetector {

    public static void main(String[] args) {

        ThreadMXBean threadMXBean =
                ManagementFactory.getThreadMXBean();

        long[] threadIds =
                threadMXBean.findDeadlockedThreads();

        if (threadIds != null) {

            ThreadInfo[] threadInfos =
                    threadMXBean.getThreadInfo(threadIds);

            for (ThreadInfo threadInfo : threadInfos) {
                System.out.println(threadInfo);
            }
        }
    }
}
```

The important API is:

```java
findDeadlockedThreads()
```

---

# 19. `findDeadlockedThreads()` vs `findMonitorDeadlockedThreads()`

`ThreadMXBean` provides:

```java
findDeadlockedThreads()
```

and:

```java
findMonitorDeadlockedThreads()
```

The broader:

```java
findDeadlockedThreads()
```

can detect deadlocks involving ownable synchronizers such as explicit locks, while `findMonitorDeadlockedThreads()` is specifically concerned with monitor-based deadlocks.

For modern Java diagnostics, `findDeadlockedThreads()` is generally the more comprehensive choice.

---

# 20. Thread States During Deadlock

A common misconception is:

> "Deadlocked threads will always be in `WAITING`."

Not necessarily.

For monitor acquisition using `synchronized`, a thread trying to acquire a monitor is generally:

```text
BLOCKED
```

Example:

```text
Thread-1 → BLOCKED waiting for Lock-B
Thread-2 → BLOCKED waiting for Lock-A
```

For other synchronization mechanisms, states and diagnostics can differ.

Therefore:

> Thread state alone is not enough to conclude that a deadlock exists.

You need to inspect the dependency relationship.

---

# 21. Deadlock vs Livelock

### Deadlock

Threads stop making progress:

```text
T1 → waits
T2 → waits
```

No useful work occurs.

### Livelock

Threads remain active but continuously react to each other without making progress.

Example:

```text
Thread-1:
    releases resource
    retries

Thread-2:
    releases resource
    retries

Thread-1:
    retries

Thread-2:
    retries
```

CPU may be consumed, but the desired operation never completes.

```text
Deadlock → blocked

Livelock → active but no progress
```

---

# 22. Deadlock vs Starvation

### Deadlock

A cycle exists:

```text
T1 → T2 → T1
```

### Starvation

A thread continually fails to obtain the resources or CPU time it needs because other threads keep getting them.

```text
T1 → repeatedly gets lock
T2 → repeatedly denied
```

There does not necessarily have to be a circular dependency.

---

# 23. Deadlock vs Race Condition

These are different problems.

### Race condition

Program output depends on timing/interleaving.

```text
T1 ──┐
     ├── shared state
T2 ──┘
```

### Deadlock

Threads are permanently waiting for one another.

```text
T1 → waits for T2
↑           ↓
└───────────┘
```

A system can have:

```text
Race conditions without deadlocks
Deadlocks without race conditions
Both
Neither
```

---

# 24. Deadlock Prevention vs Avoidance vs Detection

These terms are related but different.

## Prevention

Design the system so at least one Coffman condition cannot occur.

Example:

```text
Prevent circular wait
        ↓
Global lock ordering
```

## Avoidance

Before granting a resource, determine whether doing so could lead to an unsafe state.

Classic example:

```text
Banker's Algorithm
```

This is more common in operating-system theory than everyday Java application development.

## Detection

Allow the possibility of deadlock and periodically detect it.

Example:

```java
ThreadMXBean.findDeadlockedThreads()
```

Then:

```text
detect
  ↓
log
  ↓
alert
  ↓
recover
```

---

# 25. Deadlock Recovery

If a deadlock has already occurred, possible recovery strategies include:

### 1. Restart affected work

Cancel and retry operations where possible.

### 2. Release resources

If the system supports safe rollback or cancellation.

### 3. Terminate a worker

Sometimes a worker can be abandoned and recreated.

### 4. Restart the service

A crude but sometimes operationally practical recovery strategy.

However:

> Recovery is usually inferior to designing the system to prevent deadlocks.

---

# 26. Practical Design Rules

When designing concurrent Java code:

### Rule 1 — Minimize shared mutable state

```text
less shared state
        ↓
less synchronization
        ↓
less contention
        ↓
fewer deadlocks
```

### Rule 2 — Keep critical sections small

Don't hold locks while performing:

* network calls
* database calls
* file I/O
* external API calls
* expensive computation

### Rule 3 — Establish lock ordering

For example:

```text
Account → Transaction → Ledger
```

Always acquire them in that order.

### Rule 4 — Avoid nested locks

If possible:

```text
one operation
one lock
```

### Rule 5 — Prefer higher-level concurrency abstractions

Instead of manually coordinating dozens of threads, consider:

```text
ExecutorService
BlockingQueue
ConcurrentHashMap
CompletableFuture
Semaphore
CountDownLatch
Phaser
```

### Rule 6 — Use timeouts where appropriate

```java
tryLock(timeout)
```

can prevent indefinite waiting.

### Rule 7 — Make ownership explicit

Know:

```text
Who owns this resource?
Who can acquire it?
In what order?
How is it released?
```

---

# 27. Production Example: Money Transfer

Consider:

```java
transfer(accountA, accountB);
```

and:

```java
transfer(accountB, accountA);
```

Naive implementation:

```java
synchronized (from) {
    synchronized (to) {
        // transfer
    }
}
```

Possible execution:

```text
Transaction-1:
    lock A
    waits for B

Transaction-2:
    lock B
    waits for A
```

Deadlock.

A safe approach is deterministic ordering:

```java
Account first =
        from.getId() < to.getId() ? from : to;

Account second =
        from.getId() < to.getId() ? to : from;

synchronized (first) {
    synchronized (second) {
        // transfer
    }
}
```

Now:

```text
Transfer A → B:
    A → B

Transfer B → A:
    A → B
```

Both operations use the same ordering.

Therefore:

```text
No circular wait
       ↓
No deadlock through these locks
```

---

# 28. A More General Way to Think About Deadlocks

Whenever you see:

```java
lock(A);
lock(B);
```

ask:

> Can another execution path acquire `B` and then `A`?

If yes:

```text
Potential deadlock
```

Whenever you see:

```java
lock(A);

someExternalOperation();

lock(B);
```

ask:

> Can `someExternalOperation()` indirectly attempt to acquire another lock that leads back to `A`?

This is where real-world deadlocks can become much harder to identify.

---

# 29. Deadlock in Real Systems

Deadlocks can happen across multiple layers.

```text
Application Thread
       ↓
Java Lock
       ↓
Database Connection
       ↓
Database Transaction
       ↓
Database Row Lock
       ↓
External Resource
```

A production deadlock may therefore not look like:

```text
synchronized(A)
synchronized(B)
```

It can involve:

```text
Thread
  ↓
Lock
  ↓
DB
  ↓
Connection Pool
  ↓
Another Thread
```

This is why concurrency debugging requires understanding the entire resource dependency chain.

---

# 30. Common Mistakes

## Mistake 1: Assuming `synchronized` automatically prevents deadlock

It doesn't.

`synchronized` provides mutual exclusion but does not automatically prevent circular waiting.

---

## Mistake 2: Assuming `ReentrantLock` solves deadlock

It doesn't.

You can create deadlocks with:

```java
ReentrantLock
```

just as you can with:

```java
synchronized
```

---

## Mistake 3: Using `sleep()` as synchronization

This:

```java
Thread.sleep(100);
```

does not make synchronization correct.

It merely changes timing.

---

## Mistake 4: Releasing only one lock

Incorrect:

```java
lockA.lock();

try {
    lockB.lock();

    // work

} finally {
    lockA.unlock();
}
```

If `lockB` was acquired, it must also be released.

Correct:

```java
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

---

## Mistake 5: Ignoring exceptions

If lock release is not placed in `finally`, an exception can leave a lock held.

Always use:

```java
lock.lock();

try {
    // critical section
} finally {
    lock.unlock();
}
```

---

# 31. Interview Questions

## Basic

1. What is a deadlock?
2. What are the four Coffman conditions?
3. Give a Java example of deadlock.
4. How is deadlock different from blocking?
5. How is deadlock different from starvation?
6. How is deadlock different from livelock?
7. Can `synchronized` cause deadlock?
8. Can `ReentrantLock` cause deadlock?

---

## Intermediate

1. How can deadlocks be prevented?
2. What is lock ordering?
3. How does consistent lock ordering prevent deadlock?
4. What is `tryLock()`?
5. How can timeouts help with deadlocks?
6. How would you debug a deadlock in production?
7. What is a wait-for graph?
8. How can thread dumps help identify deadlocks?
9. What is `ThreadMXBean`?
10. What is the difference between `findDeadlockedThreads()` and `findMonitorDeadlockedThreads()`?

---

## SDE2

1. Design a thread-safe money transfer system without deadlocks.
2. How would you establish lock ordering?
3. How would you detect deadlocks in a production JVM?
4. How would you troubleshoot a service where requests occasionally hang?
5. How can database locks and Java locks combine to create deadlocks?
6. How would you redesign a system that requires nested locks?
7. When would you use `tryLock()` instead of `lock()`?
8. What trade-offs exist between deadlock prevention and throughput?
9. How can thread pools amplify the impact of blocking?
10. How would you design a deadlock monitoring mechanism?

---

## SDE3 / Advanced

1. How would you model resource dependencies to detect cycles?
2. How would you distinguish deadlock from thread-pool starvation?
3. Can a system deadlock without using Java locks?
4. How can connection pools participate in deadlock-like resource exhaustion?
5. How would you design a system that guarantees absence of lock cycles?
6. How do lock ordering and resource hierarchy work at scale?
7. How can distributed systems experience deadlock-like conditions?
8. How would you diagnose a production deadlock with only thread dumps and metrics?
9. What is the trade-off between lock granularity and deadlock risk?
10. How can asynchronous programming reduce or introduce deadlock risks?

---

# 32. Interview Cheat Sheet

```text
Deadlock
    ↓
Threads permanently wait for each other
```

### Four Coffman Conditions

```text
1. Mutual Exclusion
2. Hold and Wait
3. No Preemption
4. Circular Wait
```

### Most common prevention

```text
Consistent Lock Ordering
```

### Common tools

```text
jstack
Thread Dump
ThreadMXBean
findDeadlockedThreads()
```

### Common Java mechanisms

```text
synchronized
ReentrantLock
tryLock()
```

### Related problems

```text
Deadlock
    ≠
Race Condition

Deadlock
    ≠
Starvation

Deadlock
    ≠
Livelock
```

---

# 33. Key Takeaways

1. **Deadlock means permanent circular waiting between threads/resources.**
2. All four **Coffman conditions** are necessary for a traditional deadlock.
3. `synchronized` does **not** prevent deadlocks.
4. `ReentrantLock` does **not** automatically prevent deadlocks.
5. The most practical prevention technique is **consistent lock ordering**.
6. Avoid unnecessary nested locks.
7. Keep critical sections small.
8. Avoid holding locks during slow external operations.
9. `tryLock()` and timed acquisition can prevent indefinite waiting.
10. Thread dumps and `ThreadMXBean` are important debugging tools.
11. Deadlocks can involve resources beyond Java locks, including databases and connection pools.
12. The best concurrency design often reduces the amount of shared mutable state instead of adding more locks.

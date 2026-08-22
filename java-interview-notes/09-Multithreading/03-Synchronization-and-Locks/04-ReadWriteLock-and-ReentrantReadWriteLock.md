# ReadWriteLock and ReentrantReadWriteLock

## 1. Overview

`ReadWriteLock` is a locking abstraction designed for situations where a shared resource is:

* Read frequently.
* Written less frequently.
* Safe for multiple readers to access concurrently.
* Required to have exclusive access for writers.

Java provides the `ReadWriteLock` interface and its primary implementation:

```java
ReentrantReadWriteLock
```

The key idea is:

```text
                Shared Resource
                      │
            ┌─────────┴─────────┐
            ↓                   ↓
       Read Operation      Write Operation
            │                   │
            ↓                   ↓
      Read Lock            Write Lock
            │                   │
            ↓                   ↓
   Multiple readers       One writer
   can proceed             exclusively
```

Unlike a normal exclusive lock, a read-write lock separates access into two modes:

```text
Read Lock  → Shared
Write Lock → Exclusive
```

---

## 2. Why Do We Need Read-Write Locks?

Consider a shared configuration:

```java
class Configuration {

    private Map<String, String> values;

    String get(String key) {
        return values.get(key);
    }

    void update(String key, String value) {
        values.put(key, value);
    }
}
```

Suppose:

```text
1000 read operations
10 write operations
```

occur concurrently.

Using a normal exclusive lock:

```text
Reader A ──┐
Reader B ──┤
Reader C ──┤──► Exclusive Lock ──► One at a time
Reader D ──┘
```

Readers unnecessarily block each other.

A read-write lock allows:

```text
Reader A ──┐
Reader B ──┤
Reader C ──┤──► Read Lock ──► Concurrent Reads
Reader D ──┘

Writer ─────────► Write Lock ──► Exclusive Access
```

This can improve concurrency when reads significantly outnumber writes.

---

## 3. `ReadWriteLock` Interface

Java provides:

```java
public interface ReadWriteLock {

    Lock readLock();

    Lock writeLock();
}
```

The interface exposes two locks:

```java
ReadWriteLock lock = ...;

Lock readLock = lock.readLock();
Lock writeLock = lock.writeLock();
```

The important point is that the interface does not define the implementation strategy.

The standard implementation is:

```java
ReentrantReadWriteLock
```

---

## 4. Basic Usage

```java
class Cache {

    private final Map<String, String> data = new HashMap<>();

    private final ReadWriteLock lock =
            new ReentrantReadWriteLock();

    public String get(String key) {

        lock.readLock().lock();

        try {
            return data.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(String key, String value) {

        lock.writeLock().lock();

        try {
            data.put(key, value);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

The important pattern is:

```java
readLock.lock();

try {
    // read
} finally {
    readLock.unlock();
}
```

and:

```java
writeLock.lock();

try {
    // write
} finally {
    writeLock.unlock();
}
```

Always release the lock in `finally`.

---

## 5. Read Lock Semantics

The read lock is **shared**.

Multiple threads can hold the read lock simultaneously.

```text
Reader A ───────┐
Reader B ───────┤
Reader C ───────┼──► Read Lock
Reader D ───────┘
```

For example:

```java
readLock.lock();

try {
    return cache.get(key);
} finally {
    readLock.unlock();
}
```

If no writer owns or is appropriately blocking access to the lock, multiple readers can proceed concurrently.

---

## 6. Write Lock Semantics

The write lock is **exclusive**.

Only one thread can hold it.

More importantly, while a writer holds the write lock, readers cannot access the protected resource through the corresponding read lock.

```text
Writer
   │
   ▼
Write Lock
   │
   ├── Reader A → waits
   ├── Reader B → waits
   └── Reader C → waits
```

Similarly, another writer must wait.

Therefore:

```text
Write Lock
    ↓
No other reader
No other writer
```

---

## 7. Read Lock vs Write Lock

| Property          | Read Lock | Write Lock |
| ----------------- | --------- | ---------- |
| Multiple readers  | Yes       | No         |
| Multiple writers  | No        | No         |
| Reader + writer   | No        | No         |
| Writer + writer   | No        | No         |
| Shared            | Yes       | No         |
| Exclusive         | No        | Yes        |
| Typical operation | Read      | Modify     |

The fundamental relationship is:

```text
Read + Read     → Allowed
Read + Write    → Blocked
Write + Read    → Blocked
Write + Write   → Blocked
```

---

## 8. What Is `ReentrantReadWriteLock`?

`ReentrantReadWriteLock` is Java's standard implementation of `ReadWriteLock`.

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock();
```

It provides:

```java
lock.readLock();
lock.writeLock();
```

Both locks are reentrant.

That means a thread that already owns a lock can acquire it again.

---

## 9. Reentrancy

Consider:

```java
class Example {

    private final ReentrantReadWriteLock lock =
            new ReentrantReadWriteLock();

    void methodA() {

        lock.writeLock().lock();

        try {
            methodB();
        } finally {
            lock.writeLock().unlock();
        }
    }

    void methodB() {

        lock.writeLock().lock();

        try {
            // work
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

The same thread can acquire the write lock twice.

Conceptually:

```text
methodA()
    │
    ├── acquire write lock → count = 1
    │
    └── methodB()
            │
            └── acquire write lock → count = 2
```

Then:

```text
unlock → count = 1
unlock → count = 0
```

The lock becomes available to other threads only after the corresponding acquisitions have been released.

---

## 10. Read Lock Reentrancy

Read locks are also reentrant for the owning thread.

Example:

```java
readLock.lock();

try {
    readLock.lock();

    try {
        // nested read operation
    } finally {
        readLock.unlock();
    }

} finally {
    readLock.unlock();
}
```

The same thread can acquire the read lock multiple times.

---

## 11. Read-to-Write Lock Upgrade

One of the most important concepts is **lock upgrading**.

Suppose a thread holds the read lock:

```java
readLock.lock();
```

and then tries to acquire the write lock:

```java
writeLock.lock();
```

This is problematic.

Example:

```java
readLock.lock();

try {

    if (!exists()) {
        writeLock.lock();

        try {
            create();
        } finally {
            writeLock.unlock();
        }
    }

} finally {
    readLock.unlock();
}
```

This can lead to deadlock-like behavior.

Why?

Consider:

```text
Thread A
    holds Read Lock
    waits for Write Lock

Thread B
    holds Read Lock
    waits for Write Lock
```

Neither reader releases its read lock because each is waiting to become a writer.

```text
        Read Lock
       /         \
      ↓           ↓
 Thread A       Thread B
    │              │
    └── wants ─────┘
       Write Lock
```

Therefore:

> `ReentrantReadWriteLock` does not support straightforward read-to-write lock upgrading.

---

## 12. Write-to-Read Downgrading

The reverse operation is supported.

A thread holding the write lock can acquire the read lock before releasing the write lock.

Example:

```java
writeLock.lock();

try {

    updateData();

    readLock.lock();

    try {
        // safely read updated data
    } finally {
        readLock.unlock();
    }

} finally {
    writeLock.unlock();
}
```

Conceptually:

```text
Write Lock
    │
    │ acquire
    ▼
Read Lock
    │
    │ release write lock
    ▼
Read-only access
```

This is called **lock downgrading**.

---

## 13. Why Lock Downgrading Is Useful

Suppose a thread updates shared state and then wants to continue reading it while preventing another writer from changing it during the transition.

A common pattern is:

```java
writeLock.lock();

try {

    update();

    readLock.lock();

} finally {

    writeLock.unlock();
}

try {
    // continue reading under read lock
} finally {
    readLock.unlock();
}
```

This allows the thread to transition from:

```text
exclusive access
      ↓
shared read access
```

without exposing an intermediate state.

---

## 14. Fairness

`ReentrantReadWriteLock` can be created with fairness enabled:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock(true);
```

Or with the default non-fair behavior:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock();
```

Conceptually:

```text
Non-fair
    ↓
Higher throughput may be possible
    ↓
Ordering is not strictly fair


Fair
    ↓
Threads generally acquire locks
according to waiting order
    ↓
Can reduce starvation
    ↓
May reduce throughput
```

Fairness is a trade-off, not automatically an optimization.

---

## 15. Fair vs Non-Fair

| Property            | Non-Fair       | Fair         |
| ------------------- | -------------- | ------------ |
| Default             | Yes            | No           |
| Strict ordering     | No             | More ordered |
| Throughput          | Usually better | May be lower |
| Starvation risk     | Higher         | Lower        |
| Scheduling overhead | Lower          | Higher       |

Use fairness only when the application's requirements justify it.

---

## 16. Lock Acquisition Methods

Because both locks implement `Lock`, you get the standard operations:

```java
lock()
unlock()
tryLock()
lockInterruptibly()
tryLock(timeout, unit)
```

Example:

```java
if (readLock.tryLock()) {

    try {
        // read
    } finally {
        readLock.unlock();
    }
}
```

You can also use timeout-based acquisition:

```java
if (writeLock.tryLock(100, TimeUnit.MILLISECONDS)) {

    try {
        // write
    } finally {
        writeLock.unlock();
    }
}
```

This can be useful when indefinite blocking is undesirable.

---

## 17. `ReentrantReadWriteLock` State Model

Conceptually, the lock maintains two kinds of ownership:

```text
ReentrantReadWriteLock
        │
        ├── Read State
        │      ├── Reader count
        │      └── Per-thread read hold information
        │
        └── Write State
               ├── Writer owner
               └── Write hold count
```

The implementation uses internal synchronization machinery to coordinate these states.

At a high level:

```text
                Lock State
                    │
          ┌─────────┴─────────┐
          ↓                   ↓
      Readers              Writer
       shared              exclusive
```

---

## 18. Reader and Writer Interaction

Consider:

```text
Reader A acquires read lock
Reader B acquires read lock
Reader C acquires read lock
```

All can proceed concurrently.

```text
Readers
A ──┐
B ──┼──► READ LOCK
C ──┘
```

Now Writer A arrives:

```text
Readers
A ──┐
B ──┼──► READ LOCK
C ──┘
       │
       ▼
   Writer waits
```

Once readers release the lock:

```text
Reader A → unlock
Reader B → unlock
Reader C → unlock
       │
       ▼
Writer A → WRITE LOCK
```

During the write:

```text
Writer A → active

Reader B → waits
Writer C → waits
Reader D → waits
```

---

## 19. When Is `ReadWriteLock` Useful?

It is useful when:

* reads significantly outnumber writes
* reads can safely execute concurrently
* writes require exclusive access
* the protected operation is sufficiently expensive
* contention on a normal exclusive lock is measurable

Typical examples:

### Configuration

```text
Many reads
Few updates
```

### In-memory cache

```text
get() → frequent
put() → less frequent
```

### Metadata

```text
Read metadata → frequent
Update metadata → occasional
```

### Routing tables

```text
Lookup route → very frequent
Update routes → relatively rare
```

---

## 20. When `ReadWriteLock` May Be a Bad Choice

Do not automatically use it whenever there are reads and writes.

It may perform poorly when:

* writes are frequent
* the critical sections are tiny
* lock contention is low
* the workload is heavily mixed
* lock management overhead exceeds the benefit
* the underlying data structure already provides efficient concurrency

For example:

```text
90% writes
10% reads
```

may not benefit much from a read-write lock.

---

## 21. ReadWriteLock vs `synchronized`

| Feature                   | `synchronized`       | `ReadWriteLock` |
| ------------------------- | -------------------- | --------------- |
| Multiple readers          | No                   | Yes             |
| Exclusive writer          | Yes                  | Yes             |
| Reentrant                 | Yes                  | Yes             |
| Read/write distinction    | No                   | Yes             |
| `tryLock()`               | No                   | Yes             |
| Interruptible acquisition | No direct equivalent | Yes             |
| Fairness control          | No                   | Yes             |
| Complexity                | Low                  | Higher          |

Use:

```text
synchronized
```

when you simply need exclusive access.

Use:

```text
ReadWriteLock
```

when concurrent reads provide a meaningful performance benefit.

---

## 22. ReadWriteLock vs ReentrantLock

| Feature             | ReentrantLock | ReentrantReadWriteLock  |
| ------------------- | ------------- | ----------------------- |
| Read sharing        | No            | Yes                     |
| Write exclusivity   | Yes           | Yes                     |
| Reentrant           | Yes           | Yes                     |
| `tryLock()`         | Yes           | Yes                     |
| Fairness            | Yes           | Yes                     |
| Multiple conditions | Yes           | Yes, through write lock |
| Complexity          | Lower         | Higher                  |

The important distinction is:

```text
ReentrantLock
      ↓
One exclusive lock

ReentrantReadWriteLock
      ↓
Shared read lock
+
Exclusive write lock
```

---

## 23. Example: Thread-Safe Cache

A practical example:

```java
class Cache {

    private final Map<String, String> cache =
            new HashMap<>();

    private final ReentrantReadWriteLock lock =
            new ReentrantReadWriteLock();

    public String get(String key) {

        lock.readLock().lock();

        try {
            return cache.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(String key, String value) {

        lock.writeLock().lock();

        try {
            cache.put(key, value);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

This allows:

```text
Thread A → get("A") ──┐
Thread B → get("B") ──┼──► Concurrent reads
Thread C → get("C") ──┘
```

while:

```text
Thread D → put("D", "value")
```

requires exclusive access.

---

## 24. Example: Configuration Manager

```java
class ConfigurationManager {

    private final Map<String, String> configuration =
            new HashMap<>();

    private final ReentrantReadWriteLock lock =
            new ReentrantReadWriteLock();

    public String get(String key) {

        lock.readLock().lock();

        try {
            return configuration.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void update(String key, String value) {

        lock.writeLock().lock();

        try {
            configuration.put(key, value);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

This is appropriate when configuration reads are frequent but updates are rare.

---

## 25. Important Implementation Detail

`ReentrantReadWriteLock` is built around a shared synchronization state.

Conceptually:

```text
                 Synchronization State
                         │
              ┌──────────┴──────────┐
              ↓                     ↓
          Read Holds            Write Hold
              │                     │
       Multiple threads        One owner
```

The implementation uses mechanisms such as:

* atomic state updates
* queues for waiting threads
* exclusive ownership for writers
* shared acquisition for readers

You should understand the conceptual model first before studying implementation details.

---

## 26. Relationship with `AbstractQueuedSynchronizer`

`ReentrantReadWriteLock` is implemented using Java's concurrency synchronization infrastructure based on:

```java
AbstractQueuedSynchronizer
```

AQS provides mechanisms for:

```text
Acquire
Release
Queueing
Waiting
Signalling
Exclusive mode
Shared mode
```

This is important because many Java concurrency utilities are built around AQS.

A useful conceptual hierarchy is:

```text
AbstractQueuedSynchronizer
          │
     ┌────┴─────────────┐
     ↓                  ↓
ReentrantLock    ReentrantReadWriteLock
```

Learning AQS later will make the internals of these classes much easier to understand.

---

## 27. Common Mistakes

### Mistake 1: Using the read lock for writes

Incorrect:

```java
readLock.lock();

try {
    cache.put(key, value);
} finally {
    readLock.unlock();
}
```

The read lock is intended for operations that do not modify protected state.

---

### Mistake 2: Forgetting `finally`

Incorrect:

```java
writeLock.lock();

update();

writeLock.unlock();
```

If `update()` throws an exception, the lock may never be released.

Correct:

```java
writeLock.lock();

try {
    update();
} finally {
    writeLock.unlock();
}
```

---

### Mistake 3: Assuming read locks always improve performance

A read-write lock introduces additional coordination.

If the workload is:

```text
50% reads
50% writes
```

or the operations are extremely cheap, the additional complexity may not provide a benefit.

---

### Mistake 4: Attempting read-to-write upgrade

Avoid:

```java
readLock.lock();

try {
    if (condition) {
        writeLock.lock();
    }
} finally {
    readLock.unlock();
}
```

Design the operation differently, or release the read lock before acquiring the write lock while carefully handling the correctness implications.

---

### Mistake 5: Holding locks during slow I/O

Avoid:

```java
writeLock.lock();

try {
    database.call();
} finally {
    writeLock.unlock();
}
```

when the database operation does not need to occur under the lock.

---

## 28. Performance Considerations

The main advantage of a read-write lock is increased read concurrency.

Consider:

```text
100 concurrent readers
1 occasional writer
```

An exclusive lock forces readers through one-at-a-time access:

```text
R1 → R2 → R3 → R4 → ...
```

A read-write lock can allow:

```text
R1 ──┐
R2 ──┤
R3 ──┤
R4 ──┼──► concurrent
...  │
R100 ┘
```

However, writers still require exclusive access.

Therefore, performance depends heavily on:

```text
Read/Write Ratio
        +
Critical Section Size
        +
Contention
        +
Thread Count
        +
Work Per Operation
```

---

## 29. Read Lock Starvation and Writer Starvation

Concurrency policies matter when readers and writers compete.

A poorly designed synchronization strategy can cause:

```text
Many readers
     ↓
Writer continuously waits
     ↓
Writer starvation
```

Conversely:

```text
Continuous writers
     ↓
Readers continuously wait
     ↓
Reader starvation
```

Fairness settings can help control scheduling behavior, but they do not eliminate every possible application-level starvation problem.

---

## 30. Interview Questions

### Beginner

1. What is a `ReadWriteLock`?
2. Why do we need a read-write lock?
3. What is the difference between a read lock and a write lock?
4. Can multiple threads hold a read lock?
5. Can multiple threads hold a write lock?
6. Can a reader and writer execute simultaneously?
7. What is `ReentrantReadWriteLock`?
8. What does reentrant mean?

### Intermediate

1. When would you use `ReadWriteLock` instead of `synchronized`?
2. How does a read-write lock improve concurrency?
3. What happens when a writer requests the write lock while readers are active?
4. Can a thread upgrade a read lock to a write lock?
5. Can a thread downgrade a write lock to a read lock?
6. What is the difference between fair and non-fair `ReentrantReadWriteLock`?
7. Why should locks always be released in `finally`?
8. When can a read-write lock hurt performance?

### SDE2

1. Explain the reader/writer state model of `ReentrantReadWriteLock`.
2. Why is read-to-write lock upgrading problematic?
3. Explain write-to-read lock downgrading.
4. How would you design a highly concurrent in-memory cache using `ReentrantReadWriteLock`?
5. How would you determine whether `ReentrantReadWriteLock` is actually improving performance?
6. What causes writer starvation?
7. What is the difference between `ReentrantLock` and `ReentrantReadWriteLock`?
8. How does fairness affect throughput and starvation?
9. How does `ReentrantReadWriteLock` relate to AQS?
10. What happens when many threads contend for the write lock?

### SDE3 / Advanced

1. How is `ReentrantReadWriteLock` implemented using AQS?
2. How is shared acquisition different from exclusive acquisition in AQS?
3. How is the lock state represented internally?
4. How are reader and writer ownership tracked?
5. What are the performance trade-offs of shared locking?
6. How would you design a read-heavy system without using `ReadWriteLock`?
7. When would immutable snapshots be preferable to read-write locking?
8. When would `StampedLock` be preferable to `ReentrantReadWriteLock`?
9. How would you diagnose read/write lock contention in production?
10. How would you redesign a heavily contended read/write data structure?

---

## 31. Common Interview Traps

### Trap 1

> "Read locks allow everyone to read, even while a writer is writing."

**Incorrect.**

A writer requires exclusive access.

```text
Read + Read   → Allowed
Read + Write  → Not allowed
Write + Write → Not allowed
```

---

### Trap 2

> "A read lock can always be upgraded to a write lock."

**Incorrect.**

Read-to-write upgrade can deadlock when multiple readers attempt the same transition.

---

### Trap 3

> "Write-to-read downgrading is impossible."

**Incorrect.**

A writer can acquire the read lock before releasing the write lock.

---

### Trap 4

> "ReadWriteLock is always faster than ReentrantLock."

**Incorrect.**

It is beneficial primarily when concurrent reads provide meaningful parallelism and writes are relatively infrequent.

---

### Trap 5

> "ReadWriteLock is the same as two independent locks."

**Incorrect.**

The read and write locks are coordinated as part of one synchronization mechanism.

They enforce:

```text
Read ↔ Read     allowed
Read ↔ Write    exclusive
Write ↔ Write   exclusive
```

---

## 32. Key Takeaways

```text
1. ReadWriteLock separates read and write access.
2. Multiple readers can hold the read lock concurrently.
3. The write lock is exclusive.
4. Readers and writers cannot hold their respective locks simultaneously.
5. ReentrantReadWriteLock is Java's standard implementation.
6. Both read and write locks are reentrant.
7. Read-to-write upgrading is problematic and should generally be avoided.
8. Write-to-read downgrading is supported.
9. ReentrantReadWriteLock supports fair and non-fair modes.
10. Read-write locks are most useful for read-heavy workloads.
11. They are not automatically faster than exclusive locks.
12. Slow operations should generally not be performed while holding a lock.
13. Lock acquisition should normally be paired with finally-based release.
14. ReentrantReadWriteLock is built using AQS-based synchronization mechanisms.
15. Understanding read/write locking is important before learning StampedLock.
```

---

## 33. Mental Model

Remember the entire concept using this model:

```text
                ReentrantReadWriteLock
                         │
              ┌──────────┴──────────┐
              ↓                     ↓
         READ LOCK             WRITE LOCK
              │                     │
              ↓                     ↓
          Shared                  Exclusive
              │                     │
       ┌──────┼──────┐              │
       ↓      ↓      ↓              ↓
      R1     R2     R3             W1
       │      │      │              │
       └──────┴──────┘              │
              │                     │
        concurrent reads       exclusive access
```

The core rule is:

```text
R + R → YES
R + W → NO
W + R → NO
W + W → NO
```

---

## 34. Related Topics

This topic connects directly to:

```text
synchronized
     ↓
Intrinsic Locks
     ↓
ReentrantLock
     ↓
ReadWriteLock
     ↓
ReentrantReadWriteLock
     ↓
AQS
     ↓
StampedLock
     ↓
Lock-Free Concurrency
```

### Recommended Next Topic

```text
03-Synchronization-and-Locks/
└── 05-StampedLock.md
```

`StampedLock` builds directly on the read/write locking model and introduces **optimistic reads**, making it the natural next step after `ReentrantReadWriteLock`.

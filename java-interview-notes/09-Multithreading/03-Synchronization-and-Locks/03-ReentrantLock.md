# ReadWriteLock and ReentrantReadWriteLock

> `ReadWriteLock` is a locking abstraction that separates access into **read operations** and **write operations**. Multiple threads can hold the read lock concurrently when no writer holds the lock, while the write lock provides exclusive access. `ReentrantReadWriteLock` is Java's standard implementation and is useful when a shared resource is read frequently but modified relatively infrequently.

---

# 1. Why Do We Need Read/Write Locks?

Consider a shared in-memory configuration:

```java
class Configuration {

    private Map<String, String> values;
}
```

Suppose:

```text
95% → reads
5%  → writes
```

With a normal exclusive lock:

```java
synchronized (lock) {
    read();
}
```

only one thread can read at a time.

```text
Thread 1 ──┐
Thread 2 ──┤
Thread 3 ──┼──→ exclusive lock
Thread 4 ──┘
```

Even though the threads are only reading and cannot corrupt the data, they unnecessarily block one another.

A read/write lock allows:

```text
Reader 1 ──┐
Reader 2 ──┤
Reader 3 ──┼──→ READ LOCK
Reader 4 ──┘
```

to execute concurrently.

But a writer gets exclusive access:

```text
Writer
   ↓
WRITE LOCK
   ↓
No readers
No other writers
```

---

# 2. Core Idea

The fundamental rule is:

```text
                    ReadWriteLock
                         │
              ┌──────────┴──────────┐
              ↓                     ↓
          Read Lock             Write Lock
              │                     │
              ↓                     ↓
     Multiple readers          Exclusive
       simultaneously             access
```

Compatibility:

| Current lock | Another Read | Another Write |
| ------------ | -----------: | ------------: |
| Read         |    ✅ Allowed |     ❌ Blocked |
| Write        |    ❌ Blocked |     ❌ Blocked |

Therefore:

```text
Read + Read     → allowed
Read + Write    → blocked
Write + Read    → blocked
Write + Write   → blocked
```

---

# 3. `ReadWriteLock` Interface

Java provides:

```java
java.util.concurrent.locks.ReadWriteLock
```

The interface exposes two locks:

```java
ReadWriteLock readWriteLock = ...;

Lock readLock = readWriteLock.readLock();
Lock writeLock = readWriteLock.writeLock();
```

The interface itself does not implement the locking behavior.

The standard implementation is:

```java
ReentrantReadWriteLock
```

---

# 4. Basic Example

```java
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

class SharedData {

    private final ReadWriteLock lock =
            new ReentrantReadWriteLock();

    private String value;

    public String read() {

        lock.readLock().lock();

        try {
            return value;
        } finally {
            lock.readLock().unlock();
        }
    }

    public void write(String value) {

        lock.writeLock().lock();

        try {
            this.value = value;
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

The important pattern is:

```text
Read operation
    ↓
readLock()
    ↓
read
    ↓
unlock


Write operation
    ↓
writeLock()
    ↓
write
    ↓
unlock
```

---

# 5. Why Is It Called `ReentrantReadWriteLock`?

Java provides:

```java
ReentrantReadWriteLock
```

because both its read and write locks have reentrant behavior.

A thread holding the write lock can acquire it again.

A thread holding the read lock can also acquire the read lock again.

Conceptually:

```text
Thread A
   ↓
writeLock.lock()
   ↓
writeLock.lock()
   ↓
allowed
```

and:

```text
Thread A
   ↓
readLock.lock()
   ↓
readLock.lock()
   ↓
allowed
```

The exact interaction between read and write reentrancy has important subtleties, discussed below.

---

# 6. Creating `ReentrantReadWriteLock`

Basic:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock();
```

Fair:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock(true);
```

Non-fair:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock(false);
```

The default is:

```java
new ReentrantReadWriteLock();
```

which is non-fair.

---

# 7. Obtaining the Read Lock

```java
Lock readLock = lock.readLock();
```

Then:

```java
readLock.lock();

try {
    readData();
} finally {
    readLock.unlock();
}
```

Multiple threads can hold the read lock concurrently, provided no incompatible write lock is held.

---

# 8. Obtaining the Write Lock

```java
Lock writeLock = lock.writeLock();
```

Then:

```java
writeLock.lock();

try {
    updateData();
} finally {
    writeLock.unlock();
}
```

Only one writer can hold the write lock at a time.

Furthermore, while the writer holds the lock, new readers cannot acquire the read lock.

---

# 9. Lock Compatibility Matrix

The most important table to memorize:

| Holder     | Reader attempts | Writer attempts |
| ---------- | --------------: | --------------: |
| No lock    |               ✅ |               ✅ |
| Read lock  |               ✅ |               ❌ |
| Write lock |               ❌ |               ❌ |

This gives:

```text
Readers + Readers
      ↓
CONCURRENT

Readers + Writer
      ↓
MUTUALLY EXCLUSIVE

Writers + Writers
      ↓
MUTUALLY EXCLUSIVE
```

---

# 10. Multiple Readers

Suppose:

```java
readLock.lock();
```

is held by Thread A.

Thread B can also execute:

```java
readLock.lock();
```

Thread C can also execute:

```java
readLock.lock();
```

Conceptually:

```text
              Read Lock
                  │
       ┌──────────┼──────────┐
       ↓          ↓          ↓
   Thread A    Thread B    Thread C
      READ        READ        READ
```

All three can execute concurrently.

This is the primary advantage over an exclusive lock.

---

# 11. Writer Exclusion

Suppose:

```text
Thread A → Read Lock
Thread B → Read Lock
Thread C → Read Lock
```

Then:

```text
Thread D → Write Lock
```

must wait.

```text
Readers
   ├── A
   ├── B
   └── C
        ↓
     Write D
        ↓
      BLOCKED
```

The writer can acquire the lock only after the incompatible readers release it.

---

# 12. Writer Exclusivity

If Thread A owns the write lock:

```text
Thread A
   ↓
WRITE LOCK
```

then:

```text
Thread B → read → blocked
Thread C → read → blocked
Thread D → write → blocked
```

The write lock is fully exclusive.

---

# 13. Why This Can Improve Performance

Suppose:

```text
100 concurrent operations
```

and:

```text
95 are reads
5 are writes
```

With an exclusive lock:

```text
R → R → R → R → R → W → R → ...
```

Only one operation runs at a time.

With a read/write lock:

```text
R R R R R
 \ | | | /
  concurrent

        W
        ↓
exclusive
```

Reads can execute concurrently.

This can improve throughput when:

* reads significantly outnumber writes
* reads are reasonably long
* contention is significant
* the protected data structure supports safe concurrent reads

---

# 14. When ReadWriteLock Is a Good Fit

Typical examples:

### Configuration

```text
Many requests read configuration
Occasional configuration reload
```

### In-memory cache

```text
Many cache reads
Occasional updates
```

### Metadata

```text
Many readers
Rare administrative updates
```

### Routing tables

```text
Many lookups
Occasional route changes
```

### Reference data

```text
High read frequency
Low write frequency
```

---

# 15. When ReadWriteLock May Not Help

A read/write lock is not automatically faster.

It may perform poorly when:

```text
Writes are frequent
```

or:

```text
Critical sections are extremely short
```

or:

```text
There is little contention
```

or:

```text
The overhead of managing readers exceeds the benefit
```

or:

```text
The workload is mostly writes
```

In those cases, a normal `ReentrantLock` may be simpler and potentially faster.

---

# 16. `ReentrantReadWriteLock` and Reentrancy

Consider:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock();

Lock readLock = lock.readLock();

readLock.lock();

try {
    readLock.lock();

    try {
        // nested read lock
    } finally {
        readLock.unlock();
    }

} finally {
    readLock.unlock();
}
```

This is allowed.

Conceptually:

```text
Read hold count:

lock()   → 1
lock()   → 2
unlock() → 1
unlock() → 0
```

The read lock is fully released when the corresponding holds are released.

---

# 17. Write Lock Reentrancy

The write lock is also reentrant:

```java
writeLock.lock();

try {

    writeLock.lock();

    try {
        // nested write operation
    } finally {
        writeLock.unlock();
    }

} finally {
    writeLock.unlock();
}
```

Conceptually:

```text
Write hold count:

lock()   → 1
lock()   → 2
unlock() → 1
unlock() → 0
```

---

# 18. Write Lock → Read Lock Downgrading

One important capability is **lock downgrading**.

A thread holding the write lock can acquire the read lock before releasing the write lock.

Example:

```java
writeLock.lock();

try {

    updateData();

    readLock.lock();

    try {
        return readData();
    } finally {
        readLock.unlock();
    }

} finally {
    writeLock.unlock();
}
```

Conceptually:

```text
WRITE
  ↓
acquire READ
  ↓
release WRITE
  ↓
continue with READ
```

This is called **downgrading**.

---

# 19. Why Downgrade?

Suppose:

```text
Thread updates shared state
        ↓
Needs to inspect the updated state
        ↓
Would like to continue under read protection
```

Instead of:

```text
release write
acquire read
```

you can acquire the read lock first:

```text
write
  ↓
read
  ↓
release write
  ↓
read
```

This prevents another writer from changing the state between the write unlock and read acquisition.

---

# 20. Safe Downgrading Pattern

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
    read();
} finally {
    readLock.unlock();
}
```

However, be careful with exception handling and ensure the read lock is released correctly.

A cleaner structure is often:

```java
writeLock.lock();

try {

    update();

    readLock.lock();

    try {
        return read();
    } finally {
        readLock.unlock();
    }

} finally {
    writeLock.unlock();
}
```

---

# 21. Write Lock → Read Lock Is Allowed

The important rule:

```text
Write → Read
```

can be used for downgrading.

But the opposite direction is problematic.

---

# 22. Read Lock → Write Lock Upgrade

Consider:

```java
readLock.lock();

try {

    if (needsUpdate()) {
        writeLock.lock();

        try {
            update();
        } finally {
            writeLock.unlock();
        }
    }

} finally {
    readLock.unlock();
}
```

This can deadlock when multiple readers attempt the upgrade.

---

# 23. Why Read-to-Write Upgrade Is Dangerous

Suppose:

```text
Thread A → Read Lock
Thread B → Read Lock
```

Now both want to upgrade:

```text
Thread A → waiting for Write Lock
Thread B → waiting for Write Lock
```

But the write lock cannot be granted while readers still hold the read lock.

So:

```text
A holds READ → waits WRITE
B holds READ → waits WRITE

WRITE requires all READ holders to leave

A waits for B
B waits for A
```

Result:

```text
DEADLOCK
```

Therefore:

> Do not assume that `ReentrantReadWriteLock` supports safe read-to-write lock upgrading.

---

# 24. Important Interview Question

**Can you upgrade a read lock to a write lock?**

The safe interview answer:

> `ReentrantReadWriteLock` does not provide a general-purpose atomic read-to-write upgrade mechanism. Attempting to acquire the write lock while holding the read lock can deadlock, particularly when multiple readers attempt the same upgrade.

But:

> A thread holding the write lock can acquire the read lock and then release the write lock, which is lock downgrading.

---

# 25. Lock Downgrading vs Upgrading

Memorize this:

```text
WRITE → READ
      ↓
   Downgrade
      ↓
Supported


READ → WRITE
      ↓
   Upgrade
      ↓
Dangerous / not generally supported atomically
```

This is one of the most important concepts in this topic.

---

# 26. Example: Cache With ReadWriteLock

```java
class Cache {

    private final Map<String, String> cache = new HashMap<>();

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

Now:

```text
get()
 ↓
read lock
 ↓
multiple concurrent readers
```

while:

```text
put()
 ↓
write lock
 ↓
exclusive access
```

---

# 27. Why `HashMap` Alone Is Not Enough

This:

```java
Map<String, String> cache =
        new HashMap<>();
```

does not become thread-safe merely because you use a `ReadWriteLock` somewhere in the class.

All accesses that participate in the shared-state protocol must follow the same locking discipline.

For example:

```java
public String get(String key) {
    return cache.get(key);
}
```

if executed without the read lock while another thread modifies the map under the write lock, the overall design is not correctly synchronized.

Consistency of the locking policy matters.

---

# 28. `ReentrantReadWriteLock` and Conditions

`ReentrantReadWriteLock` exposes:

```java
writeLock().newCondition()
```

for the write lock.

The read lock does not support creating a `Condition`.

Conceptually:

```text
ReentrantReadWriteLock
       │
       ├── ReadLock
       │      └── no Condition
       │
       └── WriteLock
              └── Condition
```

Why?

Conditions are tied to exclusive lock ownership and state changes. The read lock is shared among multiple threads, making it unsuitable for the standard `Condition` mechanism.

---

# 29. Using `Condition`

Example:

```java
Condition condition =
        lock.writeLock().newCondition();
```

Then:

```java
lock.writeLock().lock();

try {

    while (!conditionMet) {
        condition.await();
    }

    update();

} finally {
    lock.writeLock().unlock();
}
```

The same fundamental rules as `Condition` with `ReentrantLock` apply.

---

# 30. Fairness

You can construct:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock(true);
```

for fair mode.

Or:

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock(false);
```

for non-fair mode.

Default:

```java
new ReentrantReadWriteLock();
```

is non-fair.

---

# 31. Why Fairness Matters More With Read/Write Locks

Read/write locks have more complex contention patterns.

Suppose:

```text
Readers continuously arrive
```

If readers are repeatedly allowed to acquire the lock while a writer waits, the writer could experience excessive delay.

This is one reason the lock's acquisition policy matters.

A fair implementation provides stronger ordering considerations for queued threads.

However, fairness can reduce throughput.

---

# 32. Reader Preference vs Writer Preference

Conceptually, a read/write lock can have different policies:

```text
Reader preference
    ↓
favor readers

Writer preference
    ↓
favor writers

Fairness
    ↓
consider waiting order
```

The Java implementation's actual scheduling behavior should not be reduced to a simplistic "reader preference" or "writer preference" label.

For interview discussions, focus on the documented fair/non-fair acquisition semantics and the possibility of writer starvation under inappropriate locking policies/workloads.

---

# 33. Writer Starvation

Consider:

```text
Reader A enters
Reader B enters
Reader C enters
Reader D enters
...
```

If readers continuously arrive and the implementation keeps admitting readers while a writer waits, the writer can potentially experience starvation.

A well-designed read/write locking strategy must consider:

```text
Reader arrival rate
Writer arrival rate
Lock fairness
Critical-section duration
```

This is one reason read/write locks should not be introduced merely because the workload has "more reads than writes."

---

# 34. Read Lock Starvation

The opposite problem can also occur conceptually.

If writers continuously acquire the lock:

```text
Writer
Writer
Writer
Writer
...
```

readers may experience excessive waiting.

Fairness and workload characteristics influence this behavior.

---

# 35. `getReadLockCount()`

`ReentrantReadWriteLock` provides:

```java
lock.getReadLockCount()
```

which returns the number of holds on the read lock.

This is primarily useful for monitoring and diagnostics.

It should not be used as a synchronization decision.

---

# 36. `isWriteLocked()`

You can check:

```java
lock.isWriteLocked()
```

to determine whether the write lock is currently held.

Again, this is diagnostic information rather than a replacement for proper synchronization.

---

# 37. `isWriteLockedByCurrentThread()`

You can check:

```java
lock.isWriteLockedByCurrentThread()
```

This determines whether the current thread owns the write lock.

This is useful when debugging complex locking code.

---

# 38. `getReadHoldCount()`

You can inspect the current thread's read-lock hold count:

```java
lock.getReadHoldCount()
```

For example:

```text
readLock.lock()
    ↓
count = 1

readLock.lock()
    ↓
count = 2

unlock()
    ↓
count = 1

unlock()
    ↓
count = 0
```

This is primarily diagnostic.

---

# 39. Lock Acquisition Methods

Both returned locks implement `Lock`.

Therefore you can use:

```java
readLock.lock();
readLock.unlock();
readLock.tryLock();
readLock.lockInterruptibly();
```

and:

```java
writeLock.lock();
writeLock.unlock();
writeLock.tryLock();
writeLock.lockInterruptibly();
```

The exact behavior differs because read and write locks have different compatibility rules.

---

# 40. Timed Read Lock

```java
if (readLock.tryLock(100, TimeUnit.MILLISECONDS)) {
    try {
        return read();
    } finally {
        readLock.unlock();
    }
}
```

If the lock cannot be acquired within the timeout, the operation can fail or take an alternative path.

---

# 41. Timed Write Lock

```java
if (writeLock.tryLock(100, TimeUnit.MILLISECONDS)) {
    try {
        update();
    } finally {
        writeLock.unlock();
    }
}
```

This can prevent a writer from waiting indefinitely.

---

# 42. Interruptible Read Lock

```java
try {
    readLock.lockInterruptibly();

    try {
        read();
    } finally {
        readLock.unlock();
    }

} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

# 43. Interruptible Write Lock

```java
try {
    writeLock.lockInterruptibly();

    try {
        update();
    } finally {
        writeLock.unlock();
    }

} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

This is useful for cancellable operations.

---

# 44. Read Lock Is Not Always "Free"

A common misconception:

> Readers never block each other.

Not exactly.

Readers can execute concurrently **with other readers**, but they can still be blocked by:

* a writer
* queued writers depending on acquisition policy
* lock state transitions
* contention
* implementation constraints

The read lock is shared, not universally non-blocking.

---

# 45. Read Lock Does Not Mean Immutable

Using:

```java
readLock.lock();
```

does not mean the underlying data is immutable.

It means:

> The operation participates in the read-side synchronization protocol.

The underlying object may still be mutable.

---

# 46. Read Lock and Thread Safety

A read lock is appropriate only if the operation is truly a read-only operation with respect to the protected state.

This is potentially dangerous:

```java
readLock.lock();

try {
    list.add(value);
} finally {
    readLock.unlock();
}
```

because the operation modifies shared state.

Such modifications normally belong under the write lock.

---

# 47. Atomicity of Compound Operations

Suppose:

```java
if (!cache.containsKey(key)) {
    cache.put(key, value);
}
```

Using the read lock for the first operation and write lock for the second does not automatically make the entire operation atomic.

Another thread can modify the state between them.

For example:

```text
Thread A:
READ → key absent

Thread B:
WRITE → key inserted

Thread A:
WRITE → key inserted again
```

If the entire operation requires atomicity, the synchronization strategy must protect the whole logical operation.

---

# 48. Read Lock and Check-Then-Act

This is a common interview trap.

```java
readLock.lock();

try {
    if (!map.containsKey(key)) {
        // need to write
    }
} finally {
    readLock.unlock();
}
```

You cannot safely assume that you can simply acquire the write lock while still holding the read lock.

Instead, redesign the operation.

Possible strategies:

* acquire write lock for the whole operation
* use another concurrency primitive
* use atomic map operations
* use a different data structure

---

# 49. ReadWriteLock vs ReentrantLock

| Feature             | `ReentrantLock`          | `ReentrantReadWriteLock` |
| ------------------- | ------------------------ | ------------------------ |
| Read concurrency    | No                       | Yes                      |
| Write concurrency   | No                       | No                       |
| Reentrant           | Yes                      | Yes                      |
| `tryLock()`         | Yes                      | Yes                      |
| Timed locking       | Yes                      | Yes                      |
| Interruptible       | Yes                      | Yes                      |
| Fairness            | Yes                      | Yes                      |
| Multiple conditions | Yes                      | Write lock               |
| Complexity          | Lower                    | Higher                   |
| Best for            | General exclusive access | Read-heavy shared state  |

---

# 50. ReadWriteLock vs `synchronized`

| Feature                   | `synchronized` | `ReentrantReadWriteLock` |
| ------------------------- | -------------- | ------------------------ |
| Exclusive synchronization | Yes            | Yes                      |
| Concurrent reads          | No             | Yes                      |
| Explicit control          | No             | Yes                      |
| Timed acquisition         | No             | Yes                      |
| Interruptible acquisition | Limited        | Yes                      |
| Fairness option           | No             | Yes                      |
| Conditions                | `wait/notify`  | Write-lock Condition     |
| Simplicity                | High           | Lower                    |

---

# 51. ReadWriteLock vs ConcurrentHashMap

A very important design question:

> If I need concurrent reads and writes, why not just use `ConcurrentHashMap`?

Because they solve different problems.

`ConcurrentHashMap` provides concurrency semantics for a specific data structure.

`ReentrantReadWriteLock` can protect an arbitrary collection of related state.

For example:

```text
cache
+
statistics
+
metadata
+
configuration
```

might need to change atomically as one logical unit.

A lock can protect that invariant.

Use `ConcurrentHashMap` when the problem is primarily concurrent map access.

Use `ReadWriteLock` when you need to coordinate a larger shared state/invariant.

---

# 52. Real-World Example: Configuration Service

Suppose:

```java
class ConfigService {

    private Map<String, String> config;
}
```

Operations:

```text
GET /config/key
```

are extremely frequent.

Occasionally:

```text
POST /config/reload
```

replaces configuration.

A read/write lock can model:

```text
GET
 ↓
read lock
 ↓
concurrent reads


RELOAD
 ↓
write lock
 ↓
exclusive replacement
```

This is a natural read-heavy workload.

---

# 53. Real-World Example: In-Memory Cache

Consider:

```text
10,000 reads/sec
100 writes/sec
```

A read/write lock may allow many cache reads to execute concurrently.

However, if the cache itself can use a purpose-built concurrent data structure, that may be preferable.

Always evaluate the actual workload.

---

# 54. ReadWriteLock and Immutable Snapshots

An alternative design can sometimes be even better than read/write locking.

Instead of modifying a shared structure in place:

```text
Current configuration
        ↓
mutate
```

build a new immutable snapshot:

```text
New configuration
        ↓
publish
        ↓
replace reference
```

Readers can then access the immutable snapshot concurrently.

This connects read/write locking to broader concurrency design techniques:

```text
locking
vs
immutability
vs
copy-on-write
vs
atomic publication
```

---

# 55. Internal Design — High Level

`ReentrantReadWriteLock` is implemented using the Java concurrency framework and `AbstractQueuedSynchronizer`.

Conceptually:

```text
ReentrantReadWriteLock
          │
          ↓
         AQS
          │
          ↓
 Shared synchronization state
          │
     ┌────┴────┐
     ↓         ↓
 Readers    Writer
```

The implementation needs to track:

```text
read holds
+
write ownership
+
reentrancy
+
waiting threads
```

This makes it considerably more complex than a simple exclusive lock.

---

# 56. Shared vs Exclusive Acquisition

A useful conceptual connection is:

```text
ReentrantLock
      ↓
Exclusive mode


ReentrantReadWriteLock
      ↓
Shared mode   → Read lock
Exclusive mode → Write lock
```

This is one reason AQS is useful as a general concurrency framework.

---

# 57. Conceptual Synchronization State

You can think of the lock state conceptually as:

```text
No writer
Read count = N
      ↓
N readers can coexist
```

or:

```text
Writer = Thread A
Write hold count = N
Read state must satisfy compatibility rules
```

The actual JDK implementation packs synchronization state efficiently rather than exposing a simple Java object containing these counters.

---

# 58. Why the Implementation Is More Complex

An exclusive lock only needs to answer:

```text
Is the lock free?
Who owns it?
```

A read/write lock must additionally reason about:

```text
How many readers exist?
Who owns the writer lock?
Is the current reader reentering?
Is the current writer reentering?
Who is waiting?
Should a new reader be admitted?
```

Therefore:

```text
ReentrantLock
    ↓
simpler state model

ReentrantReadWriteLock
    ↓
more complex state model
```

This complexity has a performance cost.

---

# 59. Performance Trade-Off

The fundamental trade-off is:

```text
ReadWriteLock
      ↓
more concurrency for reads
      ↓
more bookkeeping
      ↓
more complexity
```

It is beneficial only when the workload justifies that overhead.

A rough conceptual decision:

```text
Mostly writes
    ↓
ReentrantLock


Mostly reads
    ↓
Consider ReadWriteLock


Huge read concurrency
+
immutable data possible
    ↓
Consider immutable snapshots / copy-on-write


Map-specific problem
    ↓
Consider ConcurrentHashMap
```

This is a design decision, not a rule.

---

# 60. Common Mistakes

## Mistake 1 — Using the read lock for writes

```java
readLock.lock();

try {
    map.put(key, value);
} finally {
    readLock.unlock();
}
```

Incorrect.

Use the write lock for mutation.

---

## Mistake 2 — Attempting read-to-write upgrade

```java
readLock.lock();

try {
    writeLock.lock();
}
```

This can deadlock.

---

## Mistake 3 — Forgetting reentrant unlocks

If a thread acquires a lock twice:

```java
readLock.lock();
readLock.lock();
```

it needs two corresponding unlocks:

```java
readLock.unlock();
readLock.unlock();
```

---

## Mistake 4 — Assuming readers never block

Readers can be blocked by writers and the lock's acquisition policy.

---

## Mistake 5 — Assuming ReadWriteLock is always faster

It can be slower when:

* contention is low
* reads are extremely short
* writes are frequent
* lock overhead dominates

---

# 61. Common Interview Traps

### Trap 1

> "Read lock allows everyone to read regardless of writers."

False.

A write lock is incompatible with the read lock.

---

### Trap 2

> "You can safely upgrade read lock to write lock."

False as a general assumption.

Read-to-write upgrade is not an atomic operation provided by `ReentrantReadWriteLock` and can deadlock.

---

### Trap 3

> "Write lock allows the owning thread to acquire the read lock."

There are subtleties here, but lock downgrading is explicitly supported: a writer can acquire the read lock before releasing the write lock.

---

### Trap 4

> "Read lock means the underlying object cannot change."

False.

The lock only coordinates code that follows the locking protocol.

---

### Trap 5

> "ConcurrentHashMap makes every compound operation atomic."

False.

Only operations whose API explicitly provides atomicity have those guarantees.

---

# 62. Interview Questions — Basic

1. What is `ReadWriteLock`?
2. Why do we need read/write locks?
3. What is the difference between read and write locks?
4. Can multiple threads hold the read lock?
5. Can multiple threads hold the write lock?
6. Can a reader and writer hold their locks simultaneously?
7. What is `ReentrantReadWriteLock`?
8. Is `ReentrantReadWriteLock` reentrant?
9. Is it fair by default?
10. How do you obtain the read lock?

---

# 63. Interview Questions — Intermediate

11. What is the difference between `ReentrantLock` and `ReentrantReadWriteLock`?
12. When should you use a read/write lock?
13. When should you avoid it?
14. What is lock downgrading?
15. What is lock upgrading?
16. Can you upgrade a read lock to a write lock?
17. Why can read-to-write upgrading deadlock?
18. Why is write-to-read downgrading safe?
19. Can the read lock be reentrant?
20. Can the write lock be reentrant?
21. Can a read lock create a `Condition`?
22. Why can only the write lock create a `Condition`?
23. What is writer starvation?
24. How does fairness affect a read/write lock?

---

# 64. Interview Questions — SDE2

25. Explain the compatibility matrix of `ReentrantReadWriteLock`.
26. Explain lock downgrading with an example.
27. Explain why read-to-write upgrade can deadlock.
28. How would you implement a thread-safe read-heavy cache?
29. When would you choose `ConcurrentHashMap` instead?
30. How does `ReentrantReadWriteLock` provide memory visibility?
31. How does reentrancy work for the read lock?
32. How does reentrancy work for the write lock?
33. How would you diagnose read/write lock contention?
34. How would you reduce writer starvation?
35. Why might `ReentrantLock` outperform `ReentrantReadWriteLock` even for a read-heavy workload?

---

# 65. Interview Questions — SDE3

36. Explain how `ReentrantReadWriteLock` is implemented using AQS.
37. How is shared acquisition different from exclusive acquisition?
38. How does the implementation track read and write state?
39. How does reentrancy interact with synchronization state?
40. How does fair vs non-fair acquisition affect reader/writer behavior?
41. How would you design a high-throughput read-heavy data structure?
42. When would you choose immutable snapshots over a read/write lock?
43. When would you choose copy-on-write?
44. When would you choose `StampedLock` instead?
45. How would you benchmark `ReentrantLock` vs `ReentrantReadWriteLock`?
46. How would you prevent a high-frequency read workload from starving writes?
47. How would you redesign a read/write lock if writers are latency-sensitive?
48. What are the scalability limitations of read/write locking?

---

# 66. Decision Framework

Use this mental model:

```text
Need mutual exclusion?
        │
        ↓
ReentrantLock
        │
        │
        ├── Mostly reads?
        │       │
        │       ↓
        │   ReadWriteLock
        │
        ├── Map-specific concurrency?
        │       │
        │       ↓
        │   ConcurrentHashMap
        │
        └── Mostly immutable data?
                │
                ↓
        Immutable Snapshot /
        Copy-on-Write
```

And:

```text
Need optimistic reads?
        ↓
Consider StampedLock
```

That leads directly to the next topic.

---

# 67. Cheat Sheet

```java
ReentrantReadWriteLock lock =
        new ReentrantReadWriteLock();
```

### Read lock

```java
lock.readLock().lock();

try {
    read();
} finally {
    lock.readLock().unlock();
}
```

### Write lock

```java
lock.writeLock().lock();

try {
    write();
} finally {
    lock.writeLock().unlock();
}
```

### Fair lock

```java
new ReentrantReadWriteLock(true);
```

### Read lock

```java
lock.readLock();
```

### Write lock

```java
lock.writeLock();
```

### Read hold count

```java
lock.getReadHoldCount();
```

### Total read lock count

```java
lock.getReadLockCount();
```

### Write lock held?

```java
lock.isWriteLocked();
```

### Current thread owns write lock?

```java
lock.isWriteLockedByCurrentThread();
```

---

# 68. Key Takeaways

```text
1. ReadWriteLock separates reads from writes.

2. Multiple readers can execute concurrently.

3. A writer requires exclusive access.

4. Read + Read → allowed.

5. Read + Write → blocked.

6. Write + Read → blocked.

7. Write + Write → blocked.

8. ReentrantReadWriteLock supports reentrancy.

9. Write → Read downgrading is supported.

10. Read → Write upgrading is not generally supported atomically
    and can deadlock.

11. Read locks cannot create Conditions.

12. Write locks can create Conditions.

13. Fairness can improve waiting-time predictability but may reduce throughput.

14. ReadWriteLock is most useful for read-heavy workloads with meaningful contention.

15. It is not automatically faster than ReentrantLock.

16. ConcurrentHashMap may be preferable for map-specific concurrency.

17. Immutable snapshots can sometimes eliminate the need for read/write locking.

18. Read/write locks introduce more complexity than simple exclusive locks.

19. All accesses to protected shared state must follow a consistent locking protocol.

20. ReentrantReadWriteLock is built on Java's AQS-based concurrency infrastructure.
```

---

# 69. Position in Your Learning Path

You now have:

```text
01 synchronized and Monitors
          ↓
02 Intrinsic Locks and Reentrancy
          ↓
03 ReentrantLock
          ↓
04 ReadWriteLock and ReentrantReadWriteLock
          ↓
05 StampedLock
```

The next topic, **`05-StampedLock.md`**, should go deeper into the major idea that `ReentrantReadWriteLock` does not provide:

```text
                    StampedLock
                        │
          ┌─────────────┼─────────────┐
          ↓             ↓             ↓
      Write Lock    Read Lock    Optimistic Read
                                      │
                                      ↓
                              validate(stamp)
                                      │
                                      ↓
                          optimistic concurrency
```

That topic is particularly valuable for **SDE2/SDE3 interviews** because it forces you to understand the trade-off between traditional locking and optimistic concurrency.

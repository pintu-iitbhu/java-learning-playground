# StampedLock

> `StampedLock` is an advanced lock introduced in Java 8 that supports **exclusive write locking, shared read locking, and optimistic read access**. Its most important feature is optimistic reading, which allows a thread to read shared state without immediately acquiring a traditional read lock and then validate whether a write occurred during the read.

---

# 1. What Is `StampedLock`?

`StampedLock` is part of:

```java
java.util.concurrent.locks
```

It provides three primary modes:

```text
                    StampedLock
                        │
          ┌─────────────┼─────────────┐
          ↓             ↓             ↓
     Write Lock     Read Lock    Optimistic Read
          │             │             │
       Exclusive       Shared       No traditional
       access          access       lock acquisition
```

Basic creation:

```java
StampedLock lock = new StampedLock();
```

Unlike `ReentrantLock` and `ReentrantReadWriteLock`, `StampedLock` does **not** return a `Lock` object for normal usage.

Instead, lock acquisition returns a `long` called a **stamp**.

Example:

```java
long stamp = lock.writeLock();

try {
    // critical section
} finally {
    lock.unlockWrite(stamp);
}
```

---

# 2. Why Does `StampedLock` Exist?

Consider a workload with:

```text
99% reads
1% writes
```

A `ReentrantReadWriteLock` allows concurrent readers:

```text
Reader A ──┐
Reader B ──┤
Reader C ──┼──→ Read Lock
Reader D ──┘
```

But readers still participate in the read-lock mechanism.

`StampedLock` introduces another option:

```text
Optimistic Read
```

The reader can:

```text
read state
   ↓
validate
   ↓
if valid → use result
if invalid → retry using a real read lock
```

This can reduce synchronization overhead in suitable read-heavy workloads.

---

# 3. The Three Locking Modes

`StampedLock` supports:

### Write lock

```java
long stamp = lock.writeLock();
```

Exclusive access.

### Read lock

```java
long stamp = lock.readLock();
```

Shared access.

### Optimistic read

```java
long stamp = lock.tryOptimisticRead();
```

Does not acquire the traditional read lock.

---

# 4. Basic Write Lock

Example:

```java
StampedLock lock = new StampedLock();

long stamp = lock.writeLock();

try {
    updateSharedState();
} finally {
    lock.unlockWrite(stamp);
}
```

The writer has exclusive access.

While the write lock is held:

```text
Readers → blocked
Writers → blocked
Optimistic readers → can start, but validation will fail if the write occurs during their read
```

---

# 5. Basic Read Lock

```java
long stamp = lock.readLock();

try {
    readSharedState();
} finally {
    lock.unlockRead(stamp);
}
```

Multiple readers can hold the read lock concurrently.

```text
Read Thread A ──┐
Read Thread B ──┤
Read Thread C ──┼──→ shared read lock
Read Thread D ──┘
```

A writer is excluded while readers hold the read lock.

---

# 6. Optimistic Read

The most important feature is:

```java
long stamp = lock.tryOptimisticRead();
```

Example:

```java
long stamp = lock.tryOptimisticRead();

int x = this.x;
int y = this.y;

if (!lock.validate(stamp)) {
    stamp = lock.readLock();

    try {
        x = this.x;
        y = this.y;
    } finally {
        lock.unlockRead(stamp);
    }
}
```

The flow is:

```text
tryOptimisticRead()
        ↓
Read shared state
        ↓
validate(stamp)
        │
    ┌───┴───┐
    ↓       ↓
 valid   invalid
    ↓       ↓
 use     retry with
result   read lock
```

---

# 7. What Is a Stamp?

A stamp is a `long` value representing a particular lock state/version.

Example:

```java
long stamp = lock.writeLock();
```

The stamp must be supplied when unlocking:

```java
lock.unlockWrite(stamp);
```

Similarly:

```java
long stamp = lock.readLock();

try {
    // ...
} finally {
    lock.unlockRead(stamp);
}
```

The stamp identifies the lock acquisition.

---

# 8. Why Does `StampedLock` Need Stamps?

With:

```java
ReentrantLock
```

you typically write:

```java
lock.lock();

try {
    // ...
} finally {
    lock.unlock();
}
```

The lock tracks ownership.

With `StampedLock`, operations are associated with a stamp:

```text
acquire
  ↓
stamp
  ↓
operate
  ↓
unlock using stamp
```

The stamp also represents lock-state information needed for optimistic-read validation.

---

# 9. Important Difference: `StampedLock` Is Not Reentrant

This is one of the most important interview facts.

Unlike:

```text
ReentrantLock
ReentrantReadWriteLock
```

`StampedLock` is **not reentrant**.

For example:

```java
long stamp = lock.writeLock();

try {
    // Acquiring write lock again from the same thread
    // is not supported as reentrant locking.
} finally {
    lock.unlockWrite(stamp);
}
```

Do not assume:

```text
same thread
    ↓
same StampedLock
    ↓
can acquire again
```

That assumption is wrong.

---

# 10. Why Non-Reentrancy Matters

Consider a method:

```java
void outer() {

    long stamp = lock.writeLock();

    try {
        inner();
    } finally {
        lock.unlockWrite(stamp);
    }
}
```

If `inner()` tries to acquire the same write lock:

```java
void inner() {

    long stamp = lock.writeLock();

    try {
        // ...
    } finally {
        lock.unlockWrite(stamp);
    }
}
```

the code can block itself.

Therefore, when using `StampedLock`, you must design the locking structure carefully.

---

# 11. `StampedLock` vs `ReentrantReadWriteLock`

| Feature          | ReentrantReadWriteLock | StampedLock |
| ---------------- | ---------------------- | ----------- |
| Read lock        | Yes                    | Yes         |
| Write lock       | Yes                    | Yes         |
| Multiple readers | Yes                    | Yes         |
| Optimistic read  | No                     | Yes         |
| Reentrant        | Yes                    | No          |
| `Condition`      | Write lock             | No          |
| Lock object API  | Yes                    | No          |
| Stamp-based      | No                     | Yes         |
| More complex     | Moderate               | High        |

The most important distinction is:

```text
ReentrantReadWriteLock
        ↓
Traditional read/write locking

StampedLock
        ↓
Read/write locking
+
Optimistic reads
```

---

# 12. Optimistic Reading — The Core Idea

Suppose we have:

```java
class Point {

    private double x;
    private double y;
}
```

We want to calculate distance:

```java
double distance() {
    return Math.sqrt(x * x + y * y);
}
```

The values:

```text
x
y
```

must represent a consistent state.

With a traditional read lock:

```text
acquire read lock
     ↓
read x
read y
     ↓
release read lock
```

With optimistic reading:

```text
get optimistic stamp
        ↓
read x
read y
        ↓
validate stamp
```

If no writer interfered:

```text
valid → result is usable
```

If a writer interfered:

```text
invalid → retry safely
```

---

# 13. The Classic `StampedLock` Example

```java
class Point {

    private double x;
    private double y;

    private final StampedLock lock = new StampedLock();

    double distanceFromOrigin() {

        long stamp = lock.tryOptimisticRead();

        double currentX = x;
        double currentY = y;

        if (!lock.validate(stamp)) {

            stamp = lock.readLock();

            try {
                currentX = x;
                currentY = y;
            } finally {
                lock.unlockRead(stamp);
            }
        }

        return Math.sqrt(
                currentX * currentX +
                currentY * currentY
        );
    }
}
```

This is the canonical pattern to understand.

---

# 14. Why Read Before Validate?

The important sequence is:

```java
long stamp = lock.tryOptimisticRead();

double currentX = x;
double currentY = y;

if (!lock.validate(stamp)) {
    // retry
}
```

Do not validate before reading and assume that makes the subsequent reads protected.

The purpose is to determine whether the optimistic read overlapped with a conflicting write.

---

# 15. What `validate()` Means

```java
lock.validate(stamp)
```

returns whether the optimistic read stamp is still valid.

Conceptually:

```text
Optimistic read begins
        ↓
       stamp
        ↓
      read
        ↓
Was there a conflicting write?
     /          \
   No            Yes
   ↓              ↓
valid           invalid
   ↓              ↓
use result      retry
```

A `false` result means:

> You cannot rely on the state read optimistically; acquire a proper read lock and read again.

---

# 16. Optimistic Read Does Not Block Writers

This is the major distinction.

With a traditional read lock:

```text
Reader holds read lock
        ↓
Writer cannot acquire write lock
```

With an optimistic read:

```text
Reader
   ↓
tryOptimisticRead()
   ↓
reads data

Writer
   ↓
can acquire write lock
```

The reader doesn't prevent the writer.

Instead, the reader later validates whether the read was invalidated by a write.

---

# 17. Optimistic Read Is Not a Lock

This is a critical distinction.

```java
long stamp = lock.tryOptimisticRead();
```

does not mean:

```text
"I own the read lock."
```

It means:

```text
"I have a snapshot/version indication that I can validate later."
```

Therefore:

```text
Read Lock
    ↓
actual synchronization

Optimistic Read
    ↓
speculative read
+
validation
```

---

# 18. Optimistic Read and Consistency

Suppose:

```text
x = 10
y = 20
```

Reader:

```text
read x
```

Then writer changes:

```text
x = 100
y = 200
```

Reader then reads:

```text
read y
```

The reader may have observed an inconsistent combination depending on the access pattern.

That is why:

```java
lock.validate(stamp)
```

is essential.

If validation fails:

```text
discard optimistic result
        ↓
retry under read lock
```

---

# 19. Optimistic Read Must Be Validated

Incorrect:

```java
long stamp = lock.tryOptimisticRead();

double x = this.x;
double y = this.y;

return calculate(x, y);
```

This assumes the optimistic read was valid.

Correct:

```java
long stamp = lock.tryOptimisticRead();

double x = this.x;
double y = this.y;

if (!lock.validate(stamp)) {

    stamp = lock.readLock();

    try {
        x = this.x;
        y = this.y;
    } finally {
        lock.unlockRead(stamp);
    }
}

return calculate(x, y);
```

---

# 20. Optimistic Read and Object References

Be particularly careful with references.

Suppose:

```java
class Data {
    int x;
    int y;
}
```

and:

```java
Data data;
```

You might optimistically read:

```java
long stamp = lock.tryOptimisticRead();

Data local = data;
```

Then dereference:

```java
int x = local.x;
int y = local.y;
```

The validity of the reference and its contents must be considered carefully.

Optimistic locking is easiest to reason about when the protected state consists of simple fields copied into local variables and validated afterward.

---

# 21. Optimistic Read and Method Calls

Be careful with:

```java
long stamp = lock.tryOptimisticRead();

int result = expensiveMethod();

if (!lock.validate(stamp)) {
    // retry
}
```

The method may:

* modify shared state
* call code requiring the same lock
* block
* perform I/O
* have side effects

Optimistic reads should generally be short and designed around predictable state reads.

---

# 22. Optimistic Read and Long Operations

Avoid holding an optimistic-read stamp conceptually across a long operation:

```text
tryOptimisticRead()
      ↓
network request
      ↓
database query
      ↓
complex computation
      ↓
validate
```

The longer the interval, the greater the probability that a writer invalidates the read.

More importantly, optimistic reads are intended for short read sections where validation can cheaply determine whether the snapshot remains usable.

---

# 23. `readLock()`

Traditional shared read locking:

```java
long stamp = lock.readLock();

try {
    readData();
} finally {
    lock.unlockRead(stamp);
}
```

This behaves conceptually like a shared read lock:

```text
Reader A ──┐
Reader B ──┤
Reader C ──┼──→ Read lock
Reader D ──┘
```

while writers are excluded.

---

# 24. `writeLock()`

Exclusive locking:

```java
long stamp = lock.writeLock();

try {
    updateData();
} finally {
    lock.unlockWrite(stamp);
}
```

Conceptually:

```text
Writer
  ↓
exclusive access
  ↓
Readers blocked
Writers blocked
```

---

# 25. Non-Blocking Write Acquisition

You can use:

```java
long stamp = lock.tryWriteLock();
```

If successful:

```text
stamp != 0
```

If unsuccessful:

```text
stamp == 0
```

Example:

```java
long stamp = lock.tryWriteLock();

if (stamp != 0) {
    try {
        update();
    } finally {
        lock.unlockWrite(stamp);
    }
}
```

---

# 26. Non-Blocking Read Acquisition

Similarly:

```java
long stamp = lock.tryReadLock();
```

Example:

```java
long stamp = lock.tryReadLock();

if (stamp != 0) {
    try {
        read();
    } finally {
        lock.unlockRead(stamp);
    }
}
```

A stamp of `0` indicates that the lock was not acquired.

---

# 27. Timed Write Lock

`StampedLock` provides timed acquisition methods.

Example:

```java
long stamp = lock.tryWriteLock(
        100,
        TimeUnit.MILLISECONDS
);
```

Then:

```java
if (stamp != 0) {
    try {
        update();
    } finally {
        lock.unlockWrite(stamp);
    }
}
```

The method can throw `InterruptedException`.

---

# 28. Timed Read Lock

Similarly:

```java
long stamp = lock.tryReadLock(
        100,
        TimeUnit.MILLISECONDS
);
```

Example:

```java
if (stamp != 0) {
    try {
        read();
    } finally {
        lock.unlockRead(stamp);
    }
}
```

---

# 29. Lock Conversion

`StampedLock` provides conversion methods that are particularly interesting.

Examples:

```java
tryConvertToWriteLock(stamp)
tryConvertToReadLock(stamp)
tryConvertToOptimisticRead(stamp)
```

These allow certain state transitions without always releasing and reacquiring the lock.

---

# 30. `tryConvertToWriteLock()`

Suppose you have a read lock:

```java
long stamp = lock.readLock();
```

You may attempt:

```java
long writeStamp =
        lock.tryConvertToWriteLock(stamp);
```

If conversion succeeds:

```text
READ
 ↓
WRITE
```

without simply releasing the read lock first.

If conversion fails:

```text
result == 0
```

You need another strategy.

---

# 31. Why Conversion Exists

The problem with naive upgrade is:

```text
READ
 ↓
unlock
 ↓
WRITE
```

Between the unlock and write acquisition, another thread may modify the state.

`tryConvertToWriteLock()` gives you an opportunity to perform a safe conversion if the lock's current state permits it.

However:

> Conversion is opportunistic. It can fail.

You must always handle the failure case.

---

# 32. Example of Lock Conversion

```java
long stamp = lock.readLock();

try {

    if (needsUpdate()) {

        long writeStamp =
                lock.tryConvertToWriteLock(stamp);

        if (writeStamp != 0L) {
            stamp = writeStamp;

            update();
        } else {
            // conversion failed
            // redesign / release / reacquire
        }
    }

} finally {
    lock.unlock(stamp);
}
```

The important idea is that the stamp can change mode.

---

# 33. `tryConvertToReadLock()`

A write lock can potentially be converted to a read lock:

```java
long readStamp =
        lock.tryConvertToReadLock(writeStamp);
```

Conceptually:

```text
WRITE
  ↓
READ
```

This is similar to downgrading in `ReentrantReadWriteLock`.

---

# 34. `tryConvertToOptimisticRead()`

A held lock can also potentially be converted to optimistic read:

```java
long optimisticStamp =
        lock.tryConvertToOptimisticRead(stamp);
```

Conceptually:

```text
WRITE / READ
      ↓
OPTIMISTIC READ
```

This can allow a thread to release stronger synchronization while continuing with validation-based reading.

---

# 35. Lock Conversion Is Not Guaranteed

This is important:

```java
tryConvertToWriteLock()
tryConvertToReadLock()
tryConvertToOptimisticRead()
```

all represent **attempts**.

They can return:

```text
0
```

when conversion is not possible.

Therefore:

> Never assume a conversion succeeds.

Always check the returned stamp.

---

# 36. Correct Stamp Handling

A common pattern is:

```java
long stamp = lock.readLock();

try {

    long converted =
            lock.tryConvertToWriteLock(stamp);

    if (converted != 0L) {
        stamp = converted;

        update();
    }

} finally {
    lock.unlock(stamp);
}
```

Updating:

```java
stamp = converted;
```

is important because the stamp represents the current lock mode.

---

# 37. Unlocking

`StampedLock` has different unlock operations:

```java
unlockRead(stamp)
unlockWrite(stamp)
unlock(stamp)
```

For example:

```java
lock.unlockRead(stamp);
```

for a read lock.

Or:

```java
lock.unlockWrite(stamp);
```

for a write lock.

There is also:

```java
lock.unlock(stamp);
```

which can unlock a lock represented by the stamp.

When using lock conversion, `unlock(stamp)` can be convenient because the current stamp reflects the current mode.

---

# 38. Stamps Must Not Be Treated as Thread Ownership Tokens

Unlike `ReentrantLock`, `StampedLock` does not use reentrant ownership semantics.

A stamp represents a lock state/acquisition.

You should not design code around:

```text
Thread A owns stamp
Thread B can use it
```

as a normal synchronization mechanism.

The stamp should be kept with the operation that acquired it and used appropriately for the corresponding unlock/conversion.

---

# 39. `StampedLock` Is Not Reentrant

Again, this deserves emphasis.

Do not write nested methods that independently acquire the same `StampedLock` expecting reentrant behavior.

Example:

```java
void outer() {

    long stamp = lock.writeLock();

    try {
        inner();
    } finally {
        lock.unlockWrite(stamp);
    }
}

void inner() {

    long stamp = lock.writeLock();

    try {
        // Dangerous
    } finally {
        lock.unlockWrite(stamp);
    }
}
```

This can block because the lock is not reentrant.

A better design is to separate:

```text
public method
    ↓
acquires lock
    ↓
private method assumes lock held
```

when appropriate.

---

# 40. `StampedLock` and Conditions

Unlike `ReentrantLock`, `StampedLock` does **not** provide `Condition`.

There is no:

```java
lock.newCondition();
```

Therefore, if your design heavily depends on:

```text
await()
signal()
signalAll()
```

`ReentrantLock` may be a better choice.

---

# 41. `StampedLock` and Fairness

`StampedLock` does not provide the same configurable fair/non-fair API as `ReentrantLock` and `ReentrantReadWriteLock`.

Do not assume:

```java
new StampedLock(true)
```

exists.

It does not.

This is another important interview distinction.

---

# 42. `StampedLock` and Interruptibility

The timed acquisition methods can respond to interruption because they declare `InterruptedException`.

For example:

```java
long stamp = lock.writeLock(
        1,
        TimeUnit.SECONDS
);
```

However, the basic:

```java
writeLock()
readLock()
```

methods do not provide an interruptible acquisition variant analogous to:

```java
ReentrantLock.lockInterruptibly()
```

This can matter when designing cancellable operations.

---

# 43. Optimistic Read and Validation

The canonical pattern is:

```java
long stamp = lock.tryOptimisticRead();

int x = this.x;
int y = this.y;

if (!lock.validate(stamp)) {

    stamp = lock.readLock();

    try {
        x = this.x;
        y = this.y;
    } finally {
        lock.unlockRead(stamp);
    }
}

return calculate(x, y);
```

Memorize this pattern.

It is one of the most common `StampedLock` interview examples.

---

# 44. Why `validate()` Is Important

Imagine:

```text
T1: optimistic read begins
T1: reads x

T2: acquires write lock
T2: changes x/y
T2: releases write lock

T1: reads y
T1: validates stamp
```

Validation detects that a write occurred during the optimistic read.

Therefore:

```text
optimistic result
       ↓
invalid
       ↓
discard
       ↓
retry under read lock
```

---

# 45. Optimistic Read vs Snapshot

It is tempting to think:

> `tryOptimisticRead()` gives me a snapshot.

Not exactly.

It gives you an optimistic opportunity to read state and later verify that no conflicting write occurred.

Therefore:

```text
Optimistic Read ≠ Snapshot
```

A valid optimistic read can effectively provide a consistent observation of the protected fields, provided the documented usage and validation pattern are followed.

---

# 46. Optimistic Read vs `volatile`

Another common misconception:

> Optimistic read means the fields don't need proper memory semantics.

Incorrect.

The shared state still needs to be accessed under the synchronization protocol defined by the `StampedLock`.

Do not treat:

```java
tryOptimisticRead()
```

as a general replacement for:

```java
volatile
```

or other memory-visibility mechanisms.

---

# 47. Optimistic Read and Validation Failure

A validation failure is not necessarily an error.

It simply means:

```text
The optimistic assumption was invalid.
```

The normal response is:

```text
retry using read lock
```

This is why optimistic reads are most useful when:

```text
writes are rare
+
reads are frequent
+
read operation is short
+
retry is inexpensive
```

---

# 48. When `StampedLock` Is a Good Fit

Consider it when:

```text
Read-heavy workload
+
high concurrency
+
short read operations
+
writes are relatively rare
+
optimistic reads have a high probability of succeeding
```

Examples can include:

* frequently read geometric state
* routing metadata
* configuration snapshots
* read-heavy in-memory structures
* frequently queried state with relatively rare updates

But benchmark real workloads before choosing it.

---

# 49. When `StampedLock` Is a Poor Fit

Avoid it when:

```text
Writes are frequent
```

or:

```text
Reads are long-running
```

or:

```text
Locking logic is highly complex
```

or:

```text
You need reentrancy
```

or:

```text
You need Condition
```

or:

```text
Simple exclusive locking is sufficient
```

In such cases:

```text
synchronized
ReentrantLock
ReentrantReadWriteLock
```

may be better choices.

---

# 50. `StampedLock` vs `ReentrantReadWriteLock`

This is one of the most important comparisons.

| Feature                        | ReentrantReadWriteLock     | StampedLock                     |
| ------------------------------ | -------------------------- | ------------------------------- |
| Read lock                      | Yes                        | Yes                             |
| Write lock                     | Yes                        | Yes                             |
| Multiple readers               | Yes                        | Yes                             |
| Optimistic read                | No                         | Yes                             |
| Reentrant                      | Yes                        | No                              |
| Conditions                     | Write lock                 | No                              |
| Fairness configuration         | Yes                        | No                              |
| Lock acquisition returns stamp | No                         | Yes                             |
| Lock conversion                | Limited                    | Yes                             |
| API simplicity                 | Higher                     | Lower                           |
| Best use case                  | General read/write locking | Read-heavy optimistic workloads |

---

# 51. `StampedLock` vs `ReentrantLock`

| Feature                   | ReentrantLock | StampedLock            |
| ------------------------- | ------------- | ---------------------- |
| Exclusive lock            | Yes           | Yes                    |
| Shared read lock          | No            | Yes                    |
| Optimistic read           | No            | Yes                    |
| Reentrant                 | Yes           | No                     |
| `tryLock()`               | Yes           | Equivalent try methods |
| Timed acquisition         | Yes           | Yes                    |
| Interruptible acquisition | Yes           | Limited                |
| Conditions                | Yes           | No                     |
| Fairness                  | Yes           | No                     |
| Complexity                | Lower         | Higher                 |

---

# 52. `StampedLock` vs `synchronized`

| Feature                  | `synchronized`         | `StampedLock`                    |
| ------------------------ | ---------------------- | -------------------------------- |
| Simple exclusive locking | Excellent              | Yes                              |
| Shared read lock         | No                     | Yes                              |
| Optimistic read          | No                     | Yes                              |
| Reentrant                | Yes                    | No                               |
| Automatic release        | Yes                    | No                               |
| Conditions               | `wait/notify`          | No                               |
| Complexity               | Low                    | High                             |
| Best for                 | Simple synchronization | Specialized read-heavy workloads |

---

# 53. Common Mistake: Forgetting Validation

Incorrect:

```java
long stamp = lock.tryOptimisticRead();

return calculate(x, y);
```

Correct:

```java
long stamp = lock.tryOptimisticRead();

double x = this.x;
double y = this.y;

if (!lock.validate(stamp)) {
    stamp = lock.readLock();

    try {
        x = this.x;
        y = this.y;
    } finally {
        lock.unlockRead(stamp);
    }
}

return calculate(x, y);
```

---

# 54. Common Mistake: Assuming Optimistic Read Blocks Writers

It doesn't.

That is the entire point.

```text
Optimistic Reader
       │
       └──────────────┐
                      ↓
                    Writer
                      ↓
                  can proceed
```

The reader validates afterward.

---

# 55. Common Mistake: Assuming `StampedLock` Is Reentrant

It is not.

This is a major interview trap.

```text
ReentrantLock
    → reentrant

ReentrantReadWriteLock
    → reentrant

StampedLock
    → NOT reentrant
```

---

# 56. Common Mistake: Holding a Stamp Too Long

Don't treat an optimistic stamp like a normal lock that protects an arbitrarily long operation.

Bad design:

```text
tryOptimisticRead()
       ↓
long computation
       ↓
network call
       ↓
database call
       ↓
validate()
```

The longer the operation, the less useful optimistic validation becomes.

---

# 57. Common Mistake: Ignoring Conversion Failure

Incorrect:

```java
stamp = lock.tryConvertToWriteLock(stamp);

update();
```

because conversion may return:

```text
0
```

Correct:

```java
long writeStamp =
        lock.tryConvertToWriteLock(stamp);

if (writeStamp != 0L) {
    stamp = writeStamp;
    update();
} else {
    // conversion failed
}
```

---

# 58. Common Mistake: Using StampedLock Everywhere

`StampedLock` is powerful but complex.

Do not use it simply because:

> "It's more advanced."

A simple:

```java
synchronized
```

may be better than a complicated:

```java
StampedLock
```

if the problem does not require optimistic concurrency.

Good concurrency design minimizes unnecessary complexity.

---

# 59. Example: Thread-Safe Point

```java
import java.util.concurrent.locks.StampedLock;

class Point {

    private double x;
    private double y;

    private final StampedLock lock = new StampedLock();

    public void move(double deltaX, double deltaY) {

        long stamp = lock.writeLock();

        try {
            x += deltaX;
            y += deltaY;
        } finally {
            lock.unlockWrite(stamp);
        }
    }

    public double distanceFromOrigin() {

        long stamp = lock.tryOptimisticRead();

        double currentX = x;
        double currentY = y;

        if (!lock.validate(stamp)) {

            stamp = lock.readLock();

            try {
                currentX = x;
                currentY = y;
            } finally {
                lock.unlockRead(stamp);
            }
        }

        return Math.sqrt(
                currentX * currentX +
                currentY * currentY
        );
    }
}
```

This example demonstrates the intended design:

```text
move()
  ↓
write lock

distanceFromOrigin()
  ↓
optimistic read
  ↓
validate
  ↓
fallback to read lock
```

---

# 60. Example Execution

Suppose:

```text
x = 3
y = 4
```

Reader starts:

```text
T1:
tryOptimisticRead()
```

Then:

```text
T1:
read x = 3
read y = 4
```

No writer intervenes.

```text
validate()
    ↓
true
```

Result:

```text
distance = 5
```

No traditional read lock was required.

---

# 61. Example With Writer Interference

Reader:

```text
T1:
tryOptimisticRead()
```

Then:

```text
T1:
read x
```

Writer:

```text
T2:
writeLock()
update x/y
unlockWrite()
```

Reader:

```text
T1:
read y
validate()
```

Result:

```text
false
```

Reader falls back:

```text
readLock()
   ↓
read x/y again
   ↓
unlockRead()
```

This is the essence of optimistic concurrency.

---

# 62. Design Principle

The fundamental idea behind `StampedLock` is:

```text
Don't block readers unnecessarily.

Instead:

    read optimistically
          ↓
      validate
          ↓
   ┌──────┴──────┐
   ↓             ↓
 valid        invalid
   ↓             ↓
 use result    retry safely
```

This is useful when conflicts are rare.

---

# 63. Optimistic Concurrency General Principle

The idea extends beyond `StampedLock`.

Conceptually:

```text
Optimistic approach:

Assume conflict is unlikely
        ↓
Perform work
        ↓
Validate
        ↓
Retry if conflict occurred
```

This pattern appears in:

* lock-free algorithms
* CAS loops
* optimistic transactions
* MVCC
* versioned data structures
* database concurrency control

Understanding `StampedLock` therefore helps build broader concurrency intuition.

---

# 64. `StampedLock` and CAS

At a high level, `StampedLock` and CAS-based algorithms share an important philosophy:

```text
CAS:
    attempt
    ↓
    validate expected state
    ↓
    retry if changed

StampedLock:
    optimistic read
    ↓
    validate stamp
    ↓
    retry if changed
```

They are not the same mechanism, but the conceptual similarity is valuable.

---

# 65. Internal Architecture — High Level

Conceptually:

```text
                 StampedLock
                      │
                      ↓
              synchronization state
                      │
          ┌───────────┼───────────┐
          ↓           ↓           ↓
       Write        Read      Optimistic
       state        state        state
          │           │           │
          └───────────┼───────────┘
                      ↓
                  stamp/version
```

The implementation uses an internal state representation to encode:

* write ownership/state
* reader count
* version information
* lock mode

The exact representation is implementation-specific and should not be treated as an API contract.

---

# 66. StampedLock and AQS

A useful interview distinction:

```text
ReentrantLock
        ↓
AQS

ReentrantReadWriteLock
        ↓
AQS

StampedLock
        ↓
different internal implementation
```

`StampedLock` is not simply a thin wrapper around `ReentrantReadWriteLock`.

Its implementation is specialized around its stamp-based state and optimistic-read design.

Therefore, don't answer:

> "StampedLock is implemented using AQS just like ReentrantLock."

That is not the right conceptual model.

---

# 67. Why Optimistic Read Can Be Faster

Traditional read lock:

```text
acquire read lock
      ↓
read
      ↓
release
```

Optimistic read:

```text
get stamp
   ↓
read
   ↓
validate
```

The optimistic path can avoid:

* reader lock acquisition coordination
* reader hold bookkeeping
* some contention

when no writer interferes.

But the optimistic path is beneficial only when validation succeeds often enough and the read operation is suitable.

---

# 68. When Optimistic Reading Loses

Suppose writes happen frequently:

```text
R → W → R → W → R → W
```

Then:

```text
optimistic read
      ↓
validate
      ↓
failure
      ↓
retry
```

happens frequently.

The extra work can make optimistic reading worse than simply using a read lock.

Therefore:

```text
Optimistic read works best when:
    conflict probability is low
```

---

# 69. Benchmarking Considerations

When evaluating:

```text
ReentrantReadWriteLock
vs
StampedLock
```

measure:

* read throughput
* write throughput
* read latency
* write latency
* p95/p99 latency
* validation failure rate
* contention
* CPU usage
* allocation rate
* scalability as thread count increases

Do not conclude:

> "StampedLock is faster"

from a benchmark that doesn't resemble your workload.

---

# 70. Interview Decision Framework

```text
Need simple mutual exclusion?
        ↓
synchronized


Need explicit locking?
        ↓
ReentrantLock


Need concurrent readers?
        ↓
ReentrantReadWriteLock


Need concurrent readers
+
optimistic reads
+
rare writes?
        ↓
Consider StampedLock
```

And:

```text
Need reentrancy?
        ↓
Avoid StampedLock


Need Condition?
        ↓
Prefer ReentrantLock


Need simple code?
        ↓
Prefer synchronized / ReentrantLock
```

---

# 71. Interview Questions — Basic

1. What is `StampedLock`?
2. When was `StampedLock` introduced?
3. What are the three modes of `StampedLock`?
4. What is a stamp?
5. What is `tryOptimisticRead()`?
6. What does `validate()` do?
7. What is the difference between read and write locks?
8. Can multiple readers acquire the read lock?
9. Is `StampedLock` reentrant?
10. Does `StampedLock` support `Condition`?

---

# 72. Interview Questions — Intermediate

11. How does optimistic reading work?
12. Why is validation necessary?
13. What happens if optimistic validation fails?
14. Why can optimistic reads allow writers to proceed?
15. What is the difference between optimistic read and read lock?
16. What is lock conversion?
17. What is `tryConvertToWriteLock()`?
18. What is `tryConvertToReadLock()`?
19. What is `tryConvertToOptimisticRead()`?
20. What happens if lock conversion fails?
21. How do you unlock a `StampedLock`?
22. Why does `StampedLock` use a stamp instead of a normal `unlock()`?
23. What is the difference between `StampedLock` and `ReentrantReadWriteLock`?
24. When should you avoid `StampedLock`?

---

# 73. Interview Questions — SDE2

25. Explain `StampedLock` using the Point example.
26. Why can optimistic reads improve performance?
27. What happens when a writer modifies state during an optimistic read?
28. Why must the optimistic result be discarded after validation failure?
29. Explain write-to-read lock conversion.
30. Explain read-to-write lock conversion.
31. Why is `StampedLock` non-reentrant?
32. What problems can non-reentrancy cause?
33. How would you design nested methods using `StampedLock`?
34. When would you choose `StampedLock` over `ReentrantReadWriteLock`?
35. Why might `ReentrantReadWriteLock` still be preferable?
36. How would you benchmark the two?
37. What happens if optimistic reads fail frequently?

---

# 74. Interview Questions — SDE3

38. Explain the internal state model of `StampedLock`.
39. How does the stamp/version concept enable optimistic reads?
40. How does `StampedLock` differ architecturally from AQS-based locks?
41. Explain optimistic concurrency as a general design pattern.
42. Compare optimistic reads with CAS.
43. How does validation relate to consistency?
44. What kinds of workloads benefit most from optimistic reads?
45. What workloads can make `StampedLock` perform worse?
46. How would you design a high-throughput read-mostly data structure using `StampedLock`?
47. How would you prevent inconsistent multi-field reads?
48. What are the dangers of holding an optimistic stamp for too long?
49. How would you detect that optimistic reads are not providing value?
50. How would you choose between locking, optimistic concurrency, immutable snapshots, and CAS?

---

# 75. Common Interview Traps

### Trap 1

> "`StampedLock` is reentrant because it is a Java lock."

False.

`StampedLock` is **not reentrant**.

---

### Trap 2

> "Optimistic read acquires the read lock."

False.

It does not acquire the traditional read lock.

---

### Trap 3

> "Optimistic read blocks writers."

False.

A writer can proceed. The reader validates afterward.

---

### Trap 4

> "Validation tells you whether the data is correct."

More precisely, validation tells you whether the optimistic read stamp remained valid according to the lock's synchronization state.

---

### Trap 5

> "If validation fails, return the data anyway."

Incorrect.

The optimistic result should not be relied upon after validation failure. Retry using a proper read lock or another correct strategy.

---

### Trap 6

> "`tryConvertToWriteLock()` always upgrades the lock."

False.

Conversion is opportunistic and can return `0`.

---

### Trap 7

> "`StampedLock` supports `Condition`."

False.

It does not provide `Condition`.

---

### Trap 8

> "`StampedLock` is always faster than `ReentrantReadWriteLock`."

False.

It is workload-dependent.

---

# 76. Cheat Sheet

### Create

```java
StampedLock lock = new StampedLock();
```

### Write

```java
long stamp = lock.writeLock();

try {
    write();
} finally {
    lock.unlockWrite(stamp);
}
```

### Read

```java
long stamp = lock.readLock();

try {
    read();
} finally {
    lock.unlockRead(stamp);
}
```

### Optimistic read

```java
long stamp = lock.tryOptimisticRead();

read();

if (!lock.validate(stamp)) {
    // retry with read lock
}
```

### Try write

```java
long stamp = lock.tryWriteLock();
```

### Try read

```java
long stamp = lock.tryReadLock();
```

### Timed write

```java
long stamp =
        lock.tryWriteLock(1, TimeUnit.SECONDS);
```

### Timed read

```java
long stamp =
        lock.tryReadLock(1, TimeUnit.SECONDS);
```

### Convert to write

```java
long newStamp =
        lock.tryConvertToWriteLock(stamp);
```

### Convert to read

```java
long newStamp =
        lock.tryConvertToReadLock(stamp);
```

### Convert to optimistic read

```java
long newStamp =
        lock.tryConvertToOptimisticRead(stamp);
```

### Validate

```java
boolean valid =
        lock.validate(stamp);
```

---

# 77. Key Takeaways

```text
1. StampedLock was introduced in Java 8.

2. It provides:
   - write locking
   - read locking
   - optimistic reading

3. Optimistic reading is its defining feature.

4. tryOptimisticRead() does not acquire a traditional read lock.

5. The reader must call validate() before trusting the optimistic result.

6. If validation fails, retry using a proper read lock or another correct strategy.

7. StampedLock is NOT reentrant.

8. StampedLock does NOT provide Condition.

9. StampedLock uses stamps to represent lock state/acquisition.

10. Lock conversion can be attempted using:
    tryConvertToWriteLock()
    tryConvertToReadLock()
    tryConvertToOptimisticRead()

11. Conversion can fail and must be handled.

12. Multiple readers can hold the read lock concurrently.

13. The write lock is exclusive.

14. Optimistic readers do not prevent writers from proceeding.

15. Optimistic reads work best when writes are rare.

16. Frequent validation failures can eliminate the performance benefit.

17. StampedLock is more complex than ReentrantLock and ReentrantReadWriteLock.

18. Do not use it merely because it is more advanced.

19. Benchmark it against simpler alternatives for real workloads.

20. The central idea is:
    "Read optimistically, validate, and retry if necessary."
```

---

# 78. Synchronization Section — Progress

Your locking section now forms a clear progression:

```text
03-Synchronization-and-Locks/
│
├── 01-synchronized-and-Monitors.md
│
├── 02-Intrinsic-Locks-and-Reentrancy.md
│
├── 03-ReentrantLock.md
│
├── 04-ReadWriteLock-and-ReentrantReadWriteLock.md
│
└── 05-StampedLock.md
```

The conceptual progression is:

```text
synchronized
     ↓
Intrinsic Monitor
     ↓
ReentrantLock
     ↓
ReadWriteLock
     ↓
StampedLock
     ↓
Optimistic Concurrency
```

The next section in your roadmap should now move into **atomic and lock-free concurrency**, beginning with:

```text
04-Atomic-and-Lock-Free-Concurrency/
└── 01-volatile.md
```

Before studying `volatile`, the key question to keep in mind is:

> **What exactly does `volatile` guarantee that locks guarantee differently?**

That distinction leads directly into **visibility, ordering, atomicity, and the Java Memory Model**.

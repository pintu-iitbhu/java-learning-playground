# Atomic Variables in Java

## 1. Overview

Java provides atomic variable classes in the `java.util.concurrent.atomic` package for performing **thread-safe operations on shared variables without using traditional locks for those operations**.

The most commonly used classes are:

```java
AtomicBoolean
AtomicInteger
AtomicLong
AtomicReference
AtomicIntegerArray
AtomicLongArray
AtomicReferenceArray
LongAdder
LongAccumulator
```

The core idea is:

```text
Multiple Threads
       │
       ↓
 Shared Variable
       │
       ↓
 Atomic Operation
       │
       ↓
 Thread-Safe Update
```

Atomic classes are particularly useful when the shared state can be represented as a single variable and updates can be expressed using atomic operations such as:

```text
get
set
compare-and-set
increment
decrement
add
update
accumulate
```

---

# 2. Why Do Atomic Variables Exist?

Consider:

```java
int counter = 0;
```

Multiple threads executing:

```java
counter++;
```

can produce a race condition.

Conceptually:

```text
counter++;

        ↓

read
  ↓
increment
  ↓
write
```

Two threads can interleave these operations:

```text
Thread A              Thread B

read 0
                      read 0
increment
                      increment
write 1
                      write 1
```

Final result:

```text
1
```

Expected:

```text
2
```

Using `volatile` does not solve this:

```java
volatile int counter;
```

because `volatile` provides visibility and ordering, but does not make:

```java
counter++;
```

atomic.

Atomic classes solve this type of problem.

---

# 3. Basic Example — AtomicInteger

```java
import java.util.concurrent.atomic.AtomicInteger;

public class Counter {

    private final AtomicInteger count = new AtomicInteger(0);

    public void increment() {
        count.incrementAndGet();
    }

    public int get() {
        return count.get();
    }
}
```

Multiple threads can safely call:

```java
count.incrementAndGet();
```

without an external lock.

---

# 4. Atomicity vs Thread Safety

These concepts should not be confused.

### Atomicity

An operation appears to happen as one indivisible operation.

```text
increment
    ↓
either happens completely
or does not happen
```

### Thread safety

A component behaves correctly when accessed concurrently by multiple threads.

Atomic variables provide useful atomic operations, but **using an atomic variable does not automatically make an entire class thread-safe**.

Example:

```java
class Account {

    private final AtomicInteger balance = new AtomicInteger();

    public void withdraw(int amount) {
        // Multiple operations may still need coordination.
    }
}
```

The individual atomic operations may be safe while the overall business operation may still have race conditions.

---

# 5. The `AtomicInteger` API

The most commonly used methods are:

```java
get()
set()
lazySet()
getAndSet()
compareAndSet()
weakCompareAndSet()
incrementAndGet()
getAndIncrement()
decrementAndGet()
getAndDecrement()
addAndGet()
getAndAdd()
updateAndGet()
getAndUpdate()
accumulateAndGet()
getAndAccumulate()
```

---

# 6. `get()`

Reads the current value.

```java
AtomicInteger counter = new AtomicInteger(10);

int value = counter.get();

System.out.println(value);
```

Output:

```text
10
```

---

# 7. `set()`

Sets a new value.

```java
counter.set(20);
```

The atomic variable now contains:

```text
20
```

---

# 8. `getAndSet()`

Sets a new value and returns the previous value.

```java
AtomicInteger counter = new AtomicInteger(10);

int oldValue = counter.getAndSet(20);

System.out.println(oldValue); // 10
System.out.println(counter.get()); // 20
```

Conceptually:

```text
old = current
current = newValue
return old
```

The operation itself is atomic.

---

# 9. `incrementAndGet()`

Increments the value and returns the new value.

```java
AtomicInteger counter = new AtomicInteger(10);

int value = counter.incrementAndGet();

System.out.println(value);
```

Output:

```text
11
```

---

# 10. `getAndIncrement()`

Increments the value but returns the old value.

```java
AtomicInteger counter = new AtomicInteger(10);

int value = counter.getAndIncrement();

System.out.println(value);          // 10
System.out.println(counter.get());  // 11
```

Remember:

```text
incrementAndGet()
    → increment first → return new value

getAndIncrement()
    → return old value → increment
```

The same distinction applies to decrement operations.

---

# 11. `addAndGet()`

```java
AtomicInteger counter = new AtomicInteger(10);

int value = counter.addAndGet(5);

System.out.println(value);
```

Result:

```text
15
```

---

# 12. `getAndAdd()`

```java
AtomicInteger counter = new AtomicInteger(10);

int value = counter.getAndAdd(5);

System.out.println(value);         // 10
System.out.println(counter.get()); // 15
```

Again:

```text
addAndGet()
    → return new value

getAndAdd()
    → return old value
```

---

# 13. Compare-And-Set — CAS

One of the most important concepts behind atomic variables is **Compare-And-Swap (CAS)**.

Java exposes it through methods such as:

```java
compareAndSet(expected, update)
```

Example:

```java
AtomicInteger value = new AtomicInteger(10);

boolean success = value.compareAndSet(10, 20);

System.out.println(success); // true
System.out.println(value.get()); // 20
```

The operation means:

```text
if currentValue == expectedValue
        ↓
    currentValue = updateValue
        ↓
       true

otherwise
       false
```

Conceptually:

```text
compare
   ↓
if equal
   ↓
swap
```

The entire operation is atomic.

---

# 14. CAS Example

Suppose:

```java
AtomicInteger counter = new AtomicInteger(10);
```

Thread A:

```java
counter.compareAndSet(10, 20);
```

Thread B simultaneously tries:

```java
counter.compareAndSet(10, 30);
```

Only one can successfully change:

```text
10 → new value
```

Possible result:

```text
Thread A → true  → 10 becomes 20
Thread B → false → expected 10 is no longer current
```

This is the fundamental idea behind many lock-free algorithms.

---

# 15. CAS Loop

Atomic classes often allow more complex operations through CAS loops.

Example:

```java
AtomicInteger counter = new AtomicInteger(0);

while (true) {
    int current = counter.get();
    int next = current + 1;

    if (counter.compareAndSet(current, next)) {
        break;
    }
}
```

Conceptually:

```text
        Read current
             ↓
       Calculate next
             ↓
          CAS
        /     \
     success  failure
       ↓        ↓
      done   retry
```

This is called **optimistic concurrency**.

Instead of acquiring a lock:

```text
Lock
 ↓
modify
 ↓
unlock
```

we optimistically assume nobody changed the value and verify that assumption using CAS.

---

# 16. Why CAS Is Important

CAS is a fundamental building block for:

```text
Lock-free algorithms
Non-blocking algorithms
Atomic counters
Concurrent data structures
State machines
Concurrent stacks
Concurrent queues
```

The progression is:

```text
Atomic Variable
      ↓
CAS
      ↓
Lock-Free Algorithm
      ↓
Non-Blocking Data Structure
```

---

# 17. `updateAndGet()`

`updateAndGet()` applies a function atomically.

```java
AtomicInteger counter = new AtomicInteger(10);

int value = counter.updateAndGet(x -> x * 2);

System.out.println(value);
```

Result:

```text
20
```

Conceptually:

```text
current
   ↓
apply function
   ↓
CAS update
   ↓
retry if necessary
```

---

# 18. `getAndUpdate()`

The difference:

```java
AtomicInteger counter = new AtomicInteger(10);

int old = counter.getAndUpdate(x -> x * 2);

System.out.println(old);           // 10
System.out.println(counter.get()); // 20
```

Compare:

```text
updateAndGet()
    → return updated value

getAndUpdate()
    → return previous value
```

---

# 19. `accumulateAndGet()`

This allows an atomic update using another supplied value.

```java
AtomicInteger value = new AtomicInteger(10);

int result = value.accumulateAndGet(
        5,
        Integer::sum
);

System.out.println(result);
```

Result:

```text
15
```

Conceptually:

```text
current + suppliedValue
```

with the update performed atomically.

---

# 20. AtomicBoolean

`AtomicBoolean` is useful for atomic state transitions.

```java
import java.util.concurrent.atomic.AtomicBoolean;

AtomicBoolean started = new AtomicBoolean(false);
```

Example:

```java
if (started.compareAndSet(false, true)) {
    startService();
}
```

This guarantees that only one thread successfully changes:

```text
false → true
```

This is useful for one-time initialization or state transitions.

---

# 21. AtomicBoolean Example

```java
class Service {

    private final AtomicBoolean started = new AtomicBoolean(false);

    public void start() {
        if (started.compareAndSet(false, true)) {
            initialize();
        }
    }

    private void initialize() {
        System.out.println("Initializing...");
    }
}
```

If multiple threads call:

```java
start();
```

only one thread will successfully perform:

```text
false → true
```

and execute initialization.

---

# 22. AtomicLong

`AtomicLong` provides the same style of atomic operations for `long`.

```java
AtomicLong counter = new AtomicLong();

counter.incrementAndGet();
counter.addAndGet(100);
```

Common use cases:

```text
Request counters
Transaction IDs
Sequence numbers
Metrics
Statistics
```

Example:

```java
class RequestMetrics {

    private final AtomicLong requests = new AtomicLong();

    public void recordRequest() {
        requests.incrementAndGet();
    }

    public long getRequestCount() {
        return requests.get();
    }
}
```

---

# 23. AtomicReference

`AtomicReference<T>` allows atomic operations on object references.

```java
AtomicReference<String> state =
        new AtomicReference<>("NEW");
```

You can perform:

```java
state.compareAndSet("NEW", "RUNNING");
```

This is extremely useful for atomic state transitions.

---

# 24. AtomicReference State Machine

Consider:

```text
NEW
 ↓
RUNNING
 ↓
COMPLETED
```

Using:

```java
AtomicReference<State> state =
        new AtomicReference<>(State.NEW);
```

we can do:

```java
if (state.compareAndSet(State.NEW, State.RUNNING)) {
    execute();
}
```

Only one thread can successfully transition:

```text
NEW → RUNNING
```

---

# 25. AtomicReference and Immutable Objects

Atomic references work particularly well with immutable objects.

Example:

```java
record Config(String host, int port) {
}
```

Then:

```java
AtomicReference<Config> config =
        new AtomicReference<>(
                new Config("localhost", 8080)
        );
```

Replacing the configuration:

```java
config.set(new Config("server", 9090));
```

Or conditionally updating it:

```java
config.compareAndSet(
        oldConfig,
        newConfig
);
```

This is a powerful concurrency pattern:

```text
Immutable Object
       +
AtomicReference
       ↓
Safe State Replacement
```

---

# 26. Atomic Arrays

Java also provides:

```java
AtomicIntegerArray
AtomicLongArray
AtomicReferenceArray
```

Example:

```java
AtomicIntegerArray values =
        new AtomicIntegerArray(10);
```

Then:

```java
values.incrementAndGet(0);
values.compareAndSet(1, 0, 100);
```

This allows individual array elements to be updated atomically.

---

# 27. AtomicInteger vs synchronized

Consider a counter.

Using synchronization:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int get() {
        return count;
    }
}
```

Using `AtomicInteger`:

```java
class Counter {

    private final AtomicInteger count = new AtomicInteger();

    public void increment() {
        count.incrementAndGet();
    }

    public int get() {
        return count.get();
    }
}
```

Both can provide thread-safe counter operations.

The implementation and performance characteristics differ.

---

# 28. Atomic Operations Are Not Automatically Faster

A common misconception is:

> Atomic variables are always faster than locks.

Not necessarily.

Atomic operations can perform very well under low or moderate contention, but CAS-based algorithms can suffer under heavy contention because many threads repeatedly fail and retry.

Conceptually:

```text
Low contention
    ↓
CAS
    ↓
Often efficient

High contention
    ↓
CAS failures
    ↓
Repeated retries
    ↓
Potential performance degradation
```

This is one reason `LongAdder` exists.

---

# 29. AtomicInteger vs LongAdder

For a highly contended counter:

```java
AtomicLong counter;
```

may cause many threads to compete on the same memory location.

`LongAdder` distributes contention across multiple internal cells.

Conceptually:

```text
AtomicLong

Thread A ─┐
Thread B ─┼──→ one shared value
Thread C ─┤
Thread D ─┘
```

versus:

```text
LongAdder

Thread A ─→ Cell 1
Thread B ─→ Cell 2
Thread C ─→ Cell 3
Thread D ─→ Cell 4

              ↓
           sum()
```

For heavily contended statistics counters, `LongAdder` can provide better throughput.

See:

```text
04-LongAdder-and-LongAccumulator.md
```

for the detailed comparison.

---

# 30. CAS and the ABA Problem

CAS has an important subtlety called the **ABA problem**.

Suppose a thread reads:

```text
A
```

Before it performs CAS, another thread changes:

```text
A → B
```

and then:

```text
B → A
```

The first thread sees:

```text
A
```

again.

It may incorrectly assume:

```text
nothing changed
```

even though the value changed twice.

Conceptually:

```text
Thread A:

reads A
   │
   │
   └──────────────┐
                  ↓
Thread B:      A → B
                  ↓
                B → A
                  ↓
Thread A:
CAS(A → C)
```

Thread A sees `A`, but the value was not actually unchanged.

---

# 31. Solving ABA with AtomicStampedReference

Java provides:

```java
AtomicStampedReference<T>
```

which associates a stamp/version with the reference.

Conceptually:

```text
Reference + Version
```

Example:

```text
A + version 1
     ↓
B + version 2
     ↓
A + version 3
```

Now another thread can detect that although the reference is again `A`, the version changed.

This is useful when ABA matters.

---

# 32. AtomicMarkableReference

Java also provides:

```java
AtomicMarkableReference<T>
```

It associates a boolean mark with a reference.

Conceptually:

```text
Reference + Mark
```

It is useful in algorithms where you need to atomically associate a simple logical state with a reference.

---

# 33. Atomic Variables and Lock-Free Programming

Atomic variables are often used as building blocks for lock-free algorithms.

Example:

```java
AtomicReference<Node> head;
```

A concurrent stack can conceptually perform:

```text
read head
   ↓
create new node
   ↓
newNode.next = oldHead
   ↓
CAS(head, oldHead, newNode)
```

If CAS fails:

```text
another thread changed head
        ↓
read again
        ↓
retry
```

This avoids traditional locking.

---

# 34. Lock-Free Does Not Mean Wait-Free

These terms are important.

### Lock-based

A thread may block waiting for a lock.

```text
Thread
  ↓
waits for lock
```

### Lock-free

The system as a whole continues making progress.

One thread may repeatedly fail CAS, but some thread succeeds.

### Wait-free

Every individual operation completes within a bounded number of steps.

Conceptually:

```text
Lock-based
    ↓
blocking possible

Lock-free
    ↓
system-wide progress

Wait-free
    ↓
per-thread bounded progress
```

Atomic classes are important building blocks for lock-free algorithms, but using an atomic class does not automatically make an entire algorithm lock-free.

---

# 35. Memory Semantics of Atomic Variables

Atomic classes provide more than just atomic updates.

Their operations also have memory-visibility and ordering semantics defined by the Java Memory Model.

For example:

```java
AtomicInteger value = new AtomicInteger();
```

An operation such as:

```java
value.set(10);
```

is not merely:

```text
write integer
```

It also participates in the memory-ordering guarantees required by the atomic API.

This is why atomic classes are useful for concurrent state management.

---

# 36. `lazySet()`

Atomic classes provide:

```java
lazySet()
```

For example:

```java
AtomicInteger value = new AtomicInteger();

value.lazySet(10);
```

`lazySet()` allows a weaker form of publication than a normal `set()` and can be useful in specialized high-performance concurrent algorithms.

For everyday application code, prefer:

```java
set()
```

unless you understand the memory-ordering requirements of `lazySet()`.

---

# 37. `compareAndSet()` vs `weakCompareAndSet()`

`compareAndSet()` provides the normal strong CAS operation:

```java
compareAndSet(expected, update)
```

It returns:

```text
true
```

if the update succeeded.

A weak CAS operation historically allowed **spurious failures**, meaning it could fail even when the expected value matched.

This makes weak CAS useful primarily inside retry loops or specialized algorithms.

For normal application code:

```java
compareAndSet()
```

is usually the appropriate choice.

---

# 38. Common Mistake — Multiple Atomic Variables

Consider:

```java
AtomicInteger balance;
AtomicInteger transactionCount;
```

Each variable is individually atomic.

But suppose you need:

```text
balance -= amount
transactionCount++
```

to happen as one atomic business operation.

Two independent atomic variables do not automatically give you atomicity across both operations.

You may need:

```text
lock
transactional design
single immutable state object + AtomicReference
```

depending on the problem.

This is a crucial distinction:

```text
Atomic Variable
       ≠
Atomic Business Operation
```

---

# 39. AtomicReference for Multiple Related Fields

Suppose:

```java
record AccountState(
        int balance,
        int transactionCount
) {}
```

You can maintain the entire state as one immutable object:

```java
AtomicReference<AccountState> state =
        new AtomicReference<>(
                new AccountState(1000, 0)
        );
```

Then update it atomically:

```java
state.updateAndGet(current ->
        new AccountState(
                current.balance() - 100,
                current.transactionCount() + 1
        )
);
```

Now the state transition occurs through one atomic reference update.

This is an advanced but powerful concurrency pattern.

---

# 40. When to Use Atomic Variables

Use atomic variables when:

```text
✓ You have a small amount of shared state
✓ Operations can be expressed atomically
✓ You need counters
✓ You need flags
✓ You need atomic state transitions
✓ You need CAS
✓ You are building lock-free algorithms
✓ You need atomic reference replacement
```

Examples:

```text
Request counters
Sequence generators
State machines
Feature flags
Statistics
Reference swapping
One-time initialization
Concurrent data structures
```

---

# 41. When NOT to Use Atomic Variables

Avoid forcing atomics into problems involving complex invariants.

For example:

```text
withdraw money
update balance
update ledger
update transaction status
publish event
```

This is not simply an atomic integer problem.

Use an appropriate synchronization or transactional design.

Remember:

```text
Simple state
    ↓
Atomic variable

Complex invariant
    ↓
Synchronization / transaction / coordinated state management
```

---

# 42. Decision Guide

```text
Need shared boolean?
        │
        └──→ AtomicBoolean / volatile

Need simple counter?
        │
        └──→ AtomicInteger / AtomicLong

Need high-contention counter?
        │
        └──→ LongAdder

Need atomic object reference?
        │
        └──→ AtomicReference

Need atomic array elements?
        │
        └──→ AtomicIntegerArray / AtomicLongArray

Need versioned reference?
        │
        └──→ AtomicStampedReference

Need reference + boolean mark?
        │
        └──→ AtomicMarkableReference

Need multiple related operations atomically?
        │
        └──→ Lock / synchronized / transactional approach
```

---

# 43. Atomic Variables vs `volatile`

| Feature                     | `volatile` |     Atomic Variables |
| --------------------------- | ---------: | -------------------: |
| Visibility                  |        Yes |                  Yes |
| Ordering                    |        Yes |                  Yes |
| Atomic read/write           |        Yes |                  Yes |
| Atomic increment            |         No |                  Yes |
| CAS                         |         No |                  Yes |
| Atomic update function      |         No |                  Yes |
| Lock-free algorithms        |    Limited | Major building block |
| Mutual exclusion            |         No |                   No |
| Multiple-variable atomicity |         No |                   No |

A useful mental model:

```text
volatile
    ↓
visibility + ordering

atomic classes
    ↓
visibility + ordering
+
atomic read-modify-write
+
CAS
```

---

# 44. Common Interview Questions

## Basic

### Q1. What are atomic variables?

Thread-safe variables provided by `java.util.concurrent.atomic` that support atomic operations and appropriate memory-visibility semantics without requiring traditional locking for those operations.

### Q2. Why can't `volatile` replace `AtomicInteger`?

Because `volatile` does not make compound operations such as:

```java
counter++;
```

atomic.

### Q3. What is CAS?

Compare-And-Swap/Compare-And-Set atomically checks whether a value equals an expected value and, if so, replaces it with a new value.

---

## Intermediate

### Q4. How does `incrementAndGet()` work conceptually?

Conceptually:

```text
read current
    ↓
calculate current + 1
    ↓
CAS
    ↓
success → return
failure → retry
```

### Q5. What is the difference between `getAndIncrement()` and `incrementAndGet()`?

```text
getAndIncrement()
    → returns old value

incrementAndGet()
    → returns new value
```

### Q6. Is `AtomicInteger` lock-free?

Its operations are designed around atomic CPU/JVM primitives such as CAS where supported, but "using `AtomicInteger`" does not automatically make an entire program or algorithm lock-free.

---

## Advanced

### Q7. What is the ABA problem?

A value changes:

```text
A → B → A
```

between a thread's read and CAS. The thread may see `A` again and incorrectly assume nothing changed.

### Q8. How can ABA be detected?

Use a version/stamp, such as:

```java
AtomicStampedReference<T>
```

### Q9. Why can CAS perform poorly under contention?

Multiple threads can repeatedly fail CAS and retry:

```text
high contention
    ↓
CAS failures
    ↓
retries
    ↓
CPU consumption
    ↓
reduced throughput
```

### Q10. Why does `LongAdder` exist?

To reduce contention for highly concurrent counters by spreading updates across multiple internal cells rather than forcing all threads to update one shared value.

---

# 45. Interview Follow-Up Chain

A strong interviewer may take the discussion like this:

```text
What is AtomicInteger?
        ↓
How does it provide atomicity?
        ↓
What is CAS?
        ↓
How does CAS work?
        ↓
What happens when CAS fails?
        ↓
What is a CAS retry loop?
        ↓
What is lock-free programming?
        ↓
Lock-free vs wait-free?
        ↓
What is ABA?
        ↓
How do you solve ABA?
        ↓
Why LongAdder?
        ↓
AtomicInteger vs LongAdder?
        ↓
When would you still use a lock?
```

You should eventually be comfortable answering this entire chain.

---

# 46. Key Takeaways

```text
1. Atomic classes live in java.util.concurrent.atomic.

2. They provide atomic operations on shared state.

3. AtomicInteger is commonly used for counters.

4. AtomicBoolean is useful for atomic state transitions.

5. AtomicLong is useful for long counters and sequences.

6. AtomicReference allows atomic reference updates.

7. CAS is a fundamental mechanism behind many atomic operations.

8. CAS can be implemented conceptually as:
       compare → swap → retry

9. Atomic variables do not automatically make an entire class thread-safe.

10. Atomicity of one variable does not guarantee atomicity across
    multiple variables.

11. CAS-based algorithms can suffer under high contention.

12. ABA is an important CAS-related problem.

13. AtomicStampedReference can detect version changes.

14. LongAdder is useful for highly contended counters.

15. Lock-free does not mean wait-free.

16. Atomic variables are fundamental building blocks for
    non-blocking concurrent algorithms.
```

---

# 47. Quick Revision

```text
Atomic Variables
│
├── AtomicBoolean
│     └── Atomic state transitions
│
├── AtomicInteger
│     └── Atomic integer operations
│
├── AtomicLong
│     └── Atomic long operations
│
├── AtomicReference
│     └── Atomic object/reference updates
│
├── Atomic Arrays
│     └── Atomic element operations
│
├── AtomicStampedReference
│     └── ABA detection
│
├── AtomicMarkableReference
│     └── Reference + mark
│
└── CAS
      │
      ├── Compare
      ├── Swap
      └── Retry
```

### One-Line Interview Answer

> **Java atomic variables provide thread-safe atomic operations on shared state using mechanisms such as CAS, making them useful for lock-free and non-blocking algorithms, but atomicity of an individual variable does not automatically make a larger multi-step operation or entire class thread-safe.**

---

## Related Topics

```text
Previous:
03-Synchronization-and-Locks/
    ├── synchronized-and-Monitors
    └── Intrinsic-Locks-and-Reentrancy

Next:
03-CAS-and-Lock-Free-Programming.md

Related:
01-volatile.md
04-LongAdder-and-LongAccumulator.md

Later:
11-Java-Memory-Model/
12-Concurrency-Problems/
13-JVM-OS-and-CPU-Internals/
```

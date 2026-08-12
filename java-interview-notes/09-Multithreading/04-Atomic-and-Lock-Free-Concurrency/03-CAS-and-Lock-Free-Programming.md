# CAS and Lock-Free Programming

## 1. Overview

**CAS (Compare-And-Set / Compare-And-Swap)** is one of the fundamental building blocks of modern concurrent programming.

CAS allows a thread to atomically perform:

```text
Compare current value with expected value
                ↓
        If equal, update it
                ↓
        Otherwise, do nothing
```

In Java, CAS is exposed through APIs such as:

```java
AtomicInteger
AtomicLong
AtomicReference
VarHandle
```

CAS is important because it enables the implementation of **non-blocking concurrent algorithms**.

The progression is:

```text
Atomic Variables
       ↓
      CAS
       ↓
CAS Retry Loops
       ↓
Lock-Free Algorithms
       ↓
Non-Blocking Data Structures
```

---

# 2. Why CAS Is Needed

Consider a shared counter:

```java
int counter = 0;
```

Multiple threads execute:

```java
counter++;
```

This is not atomic.

Conceptually:

```text
read counter
      ↓
increment
      ↓
write counter
```

Two threads can interleave:

```text
Thread A                 Thread B

read 0
                         read 0
increment
                         increment
write 1
                         write 1
```

Final value:

```text
1
```

Expected:

```text
2
```

Traditional solution:

```java
synchronized void increment() {
    counter++;
}
```

CAS provides another approach.

---

# 3. What Is CAS?

CAS means:

```text
Compare-And-Set
```

The conceptual operation is:

```text
CAS(address, expectedValue, newValue)
```

It means:

```text
if currentValue == expectedValue
    currentValue = newValue
    return true
else
    return false
```

The comparison and update happen atomically.

Example:

```java
AtomicInteger value = new AtomicInteger(10);

boolean success =
        value.compareAndSet(10, 20);
```

Result:

```text
success = true
value = 20
```

If another thread had already changed the value:

```text
value = 30
```

then:

```java
value.compareAndSet(10, 20);
```

returns:

```text
false
```

and the value remains:

```text
30
```

---

# 4. CAS Is Atomic

The important property is that the following is one atomic operation:

```text
compare current value
        +
update value
```

It cannot be interleaved with another successful update between the comparison and the update.

Conceptually:

```text
        CAS
         │
   ┌─────┴─────┐
   │           │
Compare      Update
   │           │
   └─────┬─────┘
         │
     Atomic
```

---

# 5. CAS Example

```java
import java.util.concurrent.atomic.AtomicInteger;

public class Counter {

    private final AtomicInteger count =
            new AtomicInteger(0);

    public void increment() {
        count.incrementAndGet();
    }

    public int get() {
        return count.get();
    }
}
```

Internally, an operation such as:

```java
count.incrementAndGet();
```

can be understood conceptually as:

```text
current = count

loop:
    next = current + 1

    if CAS(current, next):
        return next

    current = read again
```

The exact JVM implementation is more sophisticated, but this is the correct conceptual model for understanding CAS-based updates.

---

# 6. CAS Retry Loop

A simple CAS loop:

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

Execution:

```text
             Read current
                  ↓
             Calculate next
                  ↓
                 CAS
              /       \
          Success     Failure
             ↓           ↓
           Done       Read again
                         │
                         └──────→ retry
```

This is the basic pattern behind many lock-free algorithms.

---

# 7. Optimistic Concurrency

CAS is an example of **optimistic concurrency**.

The algorithm assumes:

> Nobody changed the value since I read it.

Then it verifies the assumption using CAS.

```text
Read
 ↓
Assume unchanged
 ↓
Calculate
 ↓
CAS
 ↓
 ┌──────────────┐
 │              │
Success       Failure
 │              │
Done           Retry
```

Compare this with locking:

```text
Lock
 ↓
Modify
 ↓
Unlock
```

The difference is:

```text
Locking
    → pessimistic

CAS
    → optimistic
```

---

# 8. CAS vs Locks

| Feature                            |                 CAS |               Lock |
| ---------------------------------- | ------------------: | -----------------: |
| Blocking                           |                  No |        Potentially |
| Mutual exclusion                   |                  No |                Yes |
| Retry required                     |               Often |         Usually no |
| Lock ownership                     |                  No |                Yes |
| Deadlock possibility               |    No lock deadlock |           Possible |
| Starvation                         | Algorithm-dependent |           Possible |
| High contention                    |  Can perform poorly | Can perform poorly |
| Good for simple state transitions  |                 Yes |                Yes |
| Good for complex critical sections |          Usually no |                Yes |

CAS is not a universal replacement for locks.

---

# 9. Why CAS Can Be Faster

A lock may require:

```text
Thread
 ↓
attempt lock
 ↓
lock unavailable
 ↓
block / park
 ↓
scheduler involvement
```

A CAS algorithm can instead:

```text
Thread
 ↓
read
 ↓
CAS
 ↓
failure
 ↓
retry
```

For short operations under low or moderate contention, avoiding blocking can be advantageous.

However, CAS is not automatically faster.

---

# 10. CAS Under High Contention

Suppose 100 threads repeatedly update the same variable.

```text
             Shared Value
                  │
       ┌──────────┼──────────┐
       ↓          ↓          ↓
   Thread A    Thread B    Thread C
       ↓          ↓          ↓
      CAS        CAS        CAS
       ↓          ↓          ↓
   Success      Failure    Failure
                  ↓          ↓
                Retry      Retry
```

Many threads may repeatedly fail CAS.

This causes:

```text
CAS failures
    ↓
retries
    ↓
CPU consumption
    ↓
cache-line contention
    ↓
reduced scalability
```

This is one reason specialized structures such as `LongAdder` exist.

---

# 11. CAS and CPU Cache Coherence

CAS operates on shared memory, and modern CPUs maintain cache coherence.

Consider:

```text
CPU 1 Cache
     │
     └── counter

CPU 2 Cache
     │
     └── counter
```

When one CPU modifies the cache line containing the counter, other CPUs may need to invalidate or update their copies according to the CPU's cache-coherence protocol.

With heavy CAS contention:

```text
CAS
 ↓
cache-line ownership
 ↓
cache invalidation / coherence traffic
 ↓
more contention
```

Therefore, CAS performance is affected by hardware-level cache behavior.

---

# 12. CAS and Compare-And-Set in Java

The most common API:

```java
AtomicInteger value =
        new AtomicInteger(10);

boolean updated =
        value.compareAndSet(10, 20);
```

Semantics:

```text
current == expected
        ↓
       yes
        ↓
current = update
        ↓
      true
```

Otherwise:

```text
false
```

---

# 13. CAS With `AtomicReference`

CAS is not limited to primitive numbers.

Example:

```java
AtomicReference<String> state =
        new AtomicReference<>("NEW");
```

Transition:

```java
boolean changed =
        state.compareAndSet(
                "NEW",
                "RUNNING"
        );
```

Only one thread can successfully perform:

```text
NEW → RUNNING
```

This makes CAS particularly useful for state machines.

---

# 14. Atomic State Machine

Consider:

```text
NEW
 ↓
RUNNING
 ↓
COMPLETED
```

Implementation:

```java
enum State {
    NEW,
    RUNNING,
    COMPLETED
}
```

```java
AtomicReference<State> state =
        new AtomicReference<>(State.NEW);
```

Transition:

```java
if (state.compareAndSet(
        State.NEW,
        State.RUNNING)) {

    execute();
}
```

If ten threads attempt the transition:

```text
NEW → RUNNING
```

only one succeeds.

The others receive:

```text
false
```

---

# 15. CAS and Immutable Objects

CAS works especially well with immutable state.

Example:

```java
record AccountState(
        int balance,
        int transactions
) {}
```

Maintain:

```java
AtomicReference<AccountState> state =
        new AtomicReference<>(
                new AccountState(1000, 0)
        );
```

Update:

```java
while (true) {

    AccountState current = state.get();

    AccountState next =
            new AccountState(
                    current.balance() - 100,
                    current.transactions() + 1
            );

    if (state.compareAndSet(current, next)) {
        break;
    }
}
```

The entire immutable state object is replaced atomically.

Conceptually:

```text
Old State
    ↓
calculate new state
    ↓
CAS
    ↓
New State
```

---

# 16. Lock-Free Programming

A **lock-free algorithm** guarantees that the system as a whole continues to make progress.

If one thread is delayed, another thread can still complete an operation.

This is different from simply saying:

> "There is no `synchronized` keyword."

An algorithm is not lock-free merely because it does not visibly use a lock.

The algorithm must satisfy a progress guarantee.

---

# 17. Formal Intuition of Lock-Free

Suppose multiple threads are executing:

```text
T1 ──→ CAS ──→ failure
T2 ──→ CAS ──→ failure
T3 ──→ CAS ──→ success
```

Even though T1 and T2 failed:

```text
the system made progress
```

That is the key idea behind lock-freedom.

```text
At least one participating operation
continues making progress.
```

---

# 18. Lock-Free vs Blocking

### Blocking approach

```text
Thread A
   ↓
acquire lock
   ↓
critical section
   ↓
release lock
```

If Thread A pauses while holding the lock:

```text
Thread B
   ↓
waits

Thread C
   ↓
waits

Thread D
   ↓
waits
```

### Lock-free approach

```text
Thread A
   ↓
CAS failure

Thread B
   ↓
CAS success
```

Thread A's failure does not prevent Thread B from progressing.

---

# 19. Lock-Free vs Wait-Free

These terms are frequently asked in advanced interviews.

## Lock-Free

Guarantee:

> The system as a whole makes progress.

Individual threads may repeatedly fail.

```text
T1 → fail
T1 → fail
T1 → fail

T2 → success
```

System progress exists.

---

## Wait-Free

Guarantee:

> Every thread completes its operation within a bounded number of steps.

Example conceptual guarantee:

```text
Thread A → completes ≤ N steps
Thread B → completes ≤ N steps
Thread C → completes ≤ N steps
```

Wait-free is a stronger guarantee than lock-free.

```text
Wait-Free
    ↓
Lock-Free
    ↓
Obstruction-Free
```

---

# 20. Obstruction-Free

Another progress guarantee is **obstruction-freedom**.

An operation is guaranteed to complete if it executes in isolation without interference from other threads.

Conceptually:

```text
No contention
     ↓
Thread eventually completes
```

Comparison:

| Progress Guarantee | Meaning                                  |
| ------------------ | ---------------------------------------- |
| Blocking           | May wait indefinitely for another thread |
| Obstruction-free   | Progress if running alone                |
| Lock-free          | At least one thread makes progress       |
| Wait-free          | Every thread makes bounded progress      |

---

# 21. CAS and the ABA Problem

One of the most important problems with CAS is **ABA**.

Suppose:

```text
Initial value = A
```

Thread A reads:

```text
A
```

Thread B changes:

```text
A → B
```

Then changes it back:

```text
B → A
```

Thread A now performs:

```text
CAS(A, C)
```

The CAS succeeds because the current value is again:

```text
A
```

But something actually changed.

---

# 22. ABA Timeline

```text
Time
 │
 ├── T1 reads A
 │
 ├── T2 changes A → B
 │
 ├── T2 changes B → A
 │
 └── T1 CAS(A → C)
```

Thread T1 sees:

```text
A
```

both before and after.

But the actual history was:

```text
A → B → A
```

This can cause incorrect behavior in certain algorithms.

---

# 23. Solving ABA

One solution is to attach a version number.

Instead of:

```text
A
```

use:

```text
A + version
```

Example:

```text
A + 1
 ↓
B + 2
 ↓
A + 3
```

Java provides:

```java
AtomicStampedReference<T>
```

Example:

```java
AtomicStampedReference<String> ref =
        new AtomicStampedReference<>("A", 1);
```

Now CAS can consider both:

```text
reference
+
stamp
```

---

# 24. CAS and the ABA Problem in Data Structures

ABA is particularly important in lock-free:

```text
stacks
queues
linked lists
memory reclamation
free lists
```

For example:

```text
Head → A → B → C
```

A thread reads:

```text
Head = A
```

Another thread may remove and reinsert nodes:

```text
A → B → C
```

and eventually produce:

```text
Head = A
```

again.

A simple reference comparison may fail to detect the intermediate changes.

---

# 25. CAS and the Java Memory Model

CAS is not just a CPU-level update.

Java's atomic APIs define memory effects that allow threads to safely coordinate through these operations.

For example:

```java
AtomicReference<State> state;
```

and:

```java
state.compareAndSet(
        State.NEW,
        State.RUNNING
);
```

participates in Java's concurrency memory semantics.

This means CAS is important at two levels:

```text
Java Memory Model
       ↓
Atomic API
       ↓
CAS operation
       ↓
CPU / JVM implementation
```

---

# 26. How CAS Is Implemented

At a high level:

```text
Java
 ↓
AtomicInteger.compareAndSet()
 ↓
JVM intrinsic / VarHandle mechanism
 ↓
platform-specific atomic instruction
 ↓
CPU
```

The exact machine instruction depends on the processor architecture.

The Java programmer should reason primarily about the Java Memory Model and API guarantees rather than assuming one specific CPU instruction.

---

# 27. CAS and Hardware

Many modern CPUs provide hardware primitives capable of implementing atomic compare-and-update operations.

Conceptually:

```text
CPU
 │
 └── atomic compare + conditional update
```

The JVM uses platform-specific mechanisms to provide the Java-level atomic semantics.

This is why Java atomic operations can be implemented efficiently without a Java-level mutex around every operation.

---

# 28. CAS Retry and the Lost Update Problem

Consider:

```java
AtomicInteger value =
        new AtomicInteger(100);
```

Thread A:

```text
read 100
calculate 110
```

Thread B:

```text
read 100
calculate 120
```

Thread A:

```text
CAS(100, 110)
→ success
```

Thread B:

```text
CAS(100, 120)
→ failure
```

Thread B must retry:

```text
read 110
calculate 130
CAS(110, 130)
→ success
```

Final:

```text
130
```

The retry prevents Thread B from blindly overwriting Thread A's update.

---

# 29. CAS Loop Pattern

A generalized pattern:

```java
while (true) {

    T current = value.get();

    T updated = calculate(current);

    if (value.compareAndSet(current, updated)) {
        return updated;
    }
}
```

This pattern appears repeatedly in non-blocking algorithms.

Remember:

```text
Read
 ↓
Compute
 ↓
CAS
 ↓
Success → Done
Failure → Retry
```

---

# 30. `updateAndGet()` as a CAS Abstraction

Instead of writing:

```java
while (true) {

    int current = counter.get();
    int next = current + 1;

    if (counter.compareAndSet(current, next)) {
        return next;
    }
}
```

you can write:

```java
counter.updateAndGet(x -> x + 1);
```

The atomic class hides the retry logic.

This is why understanding CAS is important even if your production code rarely calls `compareAndSet()` directly.

---

# 31. Lock-Free Stack — Conceptual Example

A stack can be represented as:

```text
head
 ↓
A
 ↓
B
 ↓
C
```

To push `X`:

```text
Read head
   ↓
X.next = head
   ↓
CAS(head, oldHead, X)
```

If successful:

```text
head
 ↓
X
 ↓
A
 ↓
B
 ↓
C
```

If CAS fails:

```text
another thread modified head
        ↓
read head again
        ↓
recalculate X.next
        ↓
retry CAS
```

This is a classic lock-free algorithm pattern.

---

# 32. Conceptual Lock-Free Stack

```java
class Node {
    final int value;
    Node next;

    Node(int value) {
        this.value = value;
    }
}
```

Conceptually:

```java
AtomicReference<Node> head =
        new AtomicReference<>();
```

Push:

```java
void push(int value) {

    Node newNode = new Node(value);

    while (true) {

        Node currentHead = head.get();

        newNode.next = currentHead;

        if (head.compareAndSet(
                currentHead,
                newNode)) {
            return;
        }
    }
}
```

The important part is not memorizing this implementation.

Understand the pattern:

```text
Read
 ↓
Prepare
 ↓
CAS
 ↓
Retry on interference
```

---

# 33. Why Lock-Free Data Structures Are Difficult

Writing a correct lock-free data structure is significantly harder than writing a lock-based one.

You must reason about:

```text
Atomicity
Visibility
Ordering
CAS failures
ABA
Memory reclamation
Progress guarantees
Contention
Linearizability
```

Therefore, production systems should generally prefer well-tested JDK concurrent data structures instead of implementing custom lock-free structures unless there is a strong reason.

---

# 34. Linearizability

A concurrent operation is often expected to be **linearizable**.

Informally:

> Each operation should appear to take effect at one instantaneous point between its invocation and completion.

For CAS:

```text
CAS
 │
 └── linearization point
```

The successful CAS often serves as the point where the state transition logically takes effect.

This concept becomes important when designing lock-free data structures.

---

# 35. Lock-Free Does Not Mean Wait-Free

Do not confuse:

```text
No locks
```

with:

```text
Wait-free
```

Example:

```text
Thread A
CAS → fail
CAS → fail
CAS → fail
CAS → fail
...
```

Thread A may starve while other threads continue making progress.

That can still satisfy lock-freedom.

Wait-free requires bounded completion for each thread.

---

# 36. Lock-Free Does Not Mean No Contention

A lock-free algorithm can still have significant contention.

For example:

```text
100 threads
     ↓
same AtomicInteger
     ↓
CAS contention
     ↓
many failures
```

There is no lock, but there is still competition for the same memory location/cache line.

Therefore:

```text
Lock-free
    ≠
Contention-free
```

---

# 37. Lock-Free Does Not Mean Faster

Performance depends on:

```text
Contention
Operation duration
CPU architecture
Cache behavior
CAS failure rate
Memory access patterns
Thread count
Workload
```

A simple lock can sometimes outperform a poorly designed CAS loop under high contention.

Always benchmark realistic workloads.

---

# 38. CAS vs `synchronized`

### `synchronized`

```text
Lock
 ↓
critical section
 ↓
unlock
```

Advantages:

```text
Simple
Easy to reason about
Good for complex invariants
Automatic lock release
```

Disadvantages:

```text
Blocking
Potential contention
Potential deadlock when multiple locks are involved
```

### CAS

```text
Read
 ↓
Calculate
 ↓
CAS
 ↓
Retry
```

Advantages:

```text
Non-blocking
Useful for simple state transitions
Building block for lock-free algorithms
```

Disadvantages:

```text
Complex
CAS retries
ABA problems
Harder correctness reasoning
Poor behavior under high contention
```

---

# 39. When to Use CAS

CAS is a good fit when:

```text
✓ State is small
✓ Update can be expressed as one atomic transition
✓ Contention is manageable
✓ Lock-free progress is valuable
✓ You need atomic state transitions
✓ You are implementing a concurrent data structure
✓ Existing JDK atomic APIs provide the required operation
```

Examples:

```text
State machines
Counters
Flags
Atomic references
Lock-free stacks
Non-blocking queues
Concurrent algorithms
```

---

# 40. When to Prefer Locks

Prefer locks when:

```text
✓ Multiple variables must change together
✓ Complex invariants must be maintained
✓ Critical section is relatively complex
✓ CAS implementation would be difficult to reason about
✓ Existing lock-based design is sufficiently performant
```

For example:

```java
synchronized void transfer(
        Account from,
        Account to,
        int amount) {

    from.withdraw(amount);
    to.deposit(amount);
}
```

Trying to solve complex multi-object invariants purely with CAS can make the system much harder to maintain.

---

# 41. CAS and Memory Reclamation

Memory reclamation becomes particularly challenging in lock-free data structures.

Consider a lock-free linked structure:

```text
A → B → C
```

One thread may remove:

```text
B
```

while another thread still has a reference to `B`.

This creates problems around:

```text
Object lifetime
Safe reclamation
References held by other threads
ABA
```

Languages with manual memory management may use techniques such as:

```text
Hazard pointers
Epoch-based reclamation
Read-copy-update
```

Java's garbage collector changes the memory-reclamation problem substantially, but it does **not** eliminate ABA or logical correctness issues.

---

# 42. CAS and `VarHandle`

Modern Java also provides `VarHandle`, which exposes lower-level variable access and memory-ordering operations.

Conceptually:

```text
Atomic Classes
      ↓
High-level atomic operations

VarHandle
      ↓
Lower-level concurrency primitives
```

Example:

```java
VarHandle.compareAndSet(...)
```

`VarHandle` is especially relevant when implementing custom concurrent data structures or low-level libraries.

For normal application-level counters and state, `AtomicInteger`, `AtomicReference`, etc. are usually simpler.

---

# 43. Common Interview Questions

## Basic

### Q1. What is CAS?

CAS atomically compares a current value with an expected value and updates it only when they match.

### Q2. Why is CAS useful?

It allows atomic state transitions without requiring traditional locking.

### Q3. What happens when CAS fails?

The operation does not update the value. A typical algorithm reads the latest value and retries.

---

## Intermediate

### Q4. What is a CAS loop?

```text
read
 ↓
calculate
 ↓
CAS
 ↓
failure → retry
```

### Q5. What is optimistic concurrency?

Assume no conflicting update occurred, then use CAS to verify that assumption.

### Q6. Is CAS always faster than locks?

No. High contention can cause repeated CAS failures and excessive retries.

---

## Advanced

### Q7. What is lock-free programming?

A progress guarantee where system-wide progress continues even if individual threads are delayed.

### Q8. What is wait-free programming?

Every operation completes within a bounded number of steps.

### Q9. What is ABA?

A value changes:

```text
A → B → A
```

and a CAS-based algorithm incorrectly interprets the final `A` as unchanged.

### Q10. How can ABA be solved?

Use versioning/stamps, for example:

```java
AtomicStampedReference<T>
```

### Q11. What is linearizability?

The property that each concurrent operation appears to take effect atomically at a single point between invocation and completion.

### Q12. Why can lock-free algorithms still be slow?

Because lock-free does not eliminate:

```text
contention
cache coherence traffic
CAS failures
retries
memory barriers
```

---

# 44. Interview Follow-Up Chain

Be prepared for this progression:

```text
What is CAS?
    ↓
How does compareAndSet work?
    ↓
What happens when CAS fails?
    ↓
Why do we retry?
    ↓
What is optimistic concurrency?
    ↓
What is lock-free programming?
    ↓
Lock-free vs wait-free?
    ↓
What is ABA?
    ↓
How do you solve ABA?
    ↓
What is linearizability?
    ↓
Why can CAS suffer under contention?
    ↓
Why use LongAdder?
    ↓
When would you prefer a lock?
```

---

# 45. Common Mistakes

### Mistake 1 — "CAS means no synchronization"

Incorrect.

CAS itself is a synchronization primitive.

---

### Mistake 2 — "CAS never blocks"

A CAS instruction itself is not a traditional blocking lock acquisition, but an algorithm using CAS may still contain blocking operations.

---

### Mistake 3 — "CAS is always faster"

Incorrect.

High contention can make CAS loops expensive.

---

### Mistake 4 — "Lock-free means every thread progresses"

Incorrect.

Lock-free guarantees system-wide progress, not individual bounded progress.

---

### Mistake 5 — "AtomicInteger means the whole class is thread-safe"

Incorrect.

Only the operations provided by the atomic variable are atomic.

The surrounding logic may still have races.

---

### Mistake 6 — Ignoring ABA

Simple CAS algorithms involving references can be vulnerable to ABA.

---

# 46. Mental Model

The most useful mental model is:

```text
                    CAS
                     │
          ┌──────────┴──────────┐
          ↓                     ↓
       Compare               Update
          │                     │
          └──────────┬──────────┘
                     ↓
                  Atomic
                     │
                     ↓
             CAS Retry Loop
                     │
                     ↓
             Optimistic Update
                     │
                     ↓
            Lock-Free Algorithm
                     │
          ┌──────────┼──────────┐
          ↓          ↓          ↓
        ABA      Contention  Cache Traffic
          │          │          │
          ↓          ↓          ↓
     Versioning   LongAdder   Performance
```

---

# 47. Key Takeaways

1. **CAS = Compare-And-Set/Compare-And-Swap.**
2. CAS atomically compares and conditionally updates a value.
3. CAS is a fundamental building block of non-blocking algorithms.
4. CAS commonly appears inside retry loops.
5. CAS enables optimistic concurrency.
6. CAS failure usually means another thread modified the value.
7. Lock-free algorithms rely heavily on CAS-style primitives.
8. Lock-free means system-wide progress, not guaranteed per-thread progress.
9. Wait-free provides a stronger per-operation progress guarantee.
10. CAS can suffer under high contention.
11. Lock-free does not mean contention-free.
12. Lock-free does not automatically mean faster.
13. ABA is an important CAS problem.
14. `AtomicStampedReference` can help detect ABA.
15. `AtomicReference` is useful for atomic state transitions and immutable-state replacement.
16. Complex multi-variable invariants may still require locks or transactions.
17. Linearizability is an important correctness concept for concurrent algorithms.
18. Java's `Atomic*` classes provide high-level atomic operations.
19. `VarHandle` provides lower-level concurrency primitives.
20. Writing custom lock-free data structures requires significantly deeper reasoning than using standard atomic classes.

---

# 48. Quick Revision

```text
CAS
│
├── Compare current value
│
├── Expected value matches?
│       │
│       ├── YES → update atomically
│       │
│       └── NO  → fail
│
└── CAS Loop
        │
        ├── Read
        ├── Calculate
        ├── CAS
        └── Retry on failure
                │
                ↓
        Lock-Free Programming
                │
                ├── Non-blocking
                ├── System-wide progress
                ├── Possible contention
                ├── Possible starvation
                └── ABA considerations
```

### One-Line Interview Answer

> **CAS is an atomic compare-and-update primitive that allows a thread to change shared state only if it still contains an expected value; CAS retry loops form the foundation of many lock-free and non-blocking algorithms, but they introduce challenges such as contention, ABA, and complex correctness reasoning.**

---

## Related Topics

```text
Previous:
04-Atomic-and-Lock-Free-Concurrency/
    ├── 01-volatile.md
    └── 02-Atomic-Variables.md

Next:
04-LongAdder-and-LongAccumulator.md

Deep Dive Later:
11-Java-Memory-Model/
    ├── 01-Java-Memory-Model.md
    ├── 02-Happens-Before.md
    ├── 03-Memory-Visibility-and-Reordering.md
    └── 04-Memory-Barriers-and-Fences.md

Advanced:
13-JVM-OS-and-CPU-Internals/
    ├── 05-CPU-Caches-and-Cache-Coherence.md
    ├── 06-Cache-Lines-and-False-Sharing.md
    └── 07-Locks-and-CPU-Level-Behavior.md
```

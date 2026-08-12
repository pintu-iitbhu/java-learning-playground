# Race Conditions and Critical Sections

## 1. Overview

A **race condition** occurs when the correctness of a program depends on the timing or interleaving of concurrent operations.

A **critical section** is a section of code that accesses shared state and must be executed with appropriate coordination to preserve correctness.

These two concepts are fundamental to understanding why synchronization exists.

```text
Multiple Threads
       |
       v
 Shared Mutable State
       |
       v
 Concurrent Access
       |
       v
+----------------------+
| Race Condition       |
| if coordination is   |
| insufficient         |
+----------------------+
       |
       v
 Protect Critical Section
       |
       +------------------+
       |                  |
       v                  v
 Synchronization       Atomic Operation
```

The central question is:

> **Which operations must be treated as one indivisible logical action?**

---

# 2. What Is a Race Condition?

A race condition occurs when multiple threads access shared state concurrently and the program's correctness depends on which thread executes first or how their operations are interleaved.

Example:

```java
class Counter {

    private int count = 0;

    public void increment() {
        count++;
    }
}
```

Suppose:

```java
Counter counter = new Counter();
```

Two threads execute:

```java
counter.increment();
```

The expected result is:

```text
0 → 1 → 2
```

But the actual execution can be:

```text
Thread 1              Thread 2
--------              --------
READ count = 0
                      READ count = 0
WRITE count = 1
                      WRITE count = 1
```

Final value:

```text
1
```

Expected:

```text
2
```

The result depends on the timing of the threads.

That is a race condition.

---

# 3. Why Is It Called a "Race"?

The threads are effectively competing to perform operations on shared state.

For example:

```text
Thread 1 ────────────────┐
                         ├──> Shared State
Thread 2 ────────────────┘
```

Whichever operation happens first can influence what the other thread observes.

The program is therefore "racing" between different possible execution orders.

---

# 4. Race Condition vs Data Race

These terms are related but should not be treated as identical.

## Race Condition

A **race condition** is a broader concept where program correctness depends on timing or ordering of concurrent operations.

Example:

```java
if (!cache.containsKey(key)) {
    cache.put(key, value);
}
```

Even if individual operations are safe, the overall behavior can race.

---

## Data Race

A **data race** is a more specific concurrency situation involving conflicting accesses to the same memory location, typically where at least one access is a write and there is insufficient synchronization according to the language's memory model.

Conceptually:

```text
Thread 1: READ x
Thread 2: WRITE x
```

without the required synchronization/ordering relationship.

Therefore:

```text
Data Race ⊂ Race-Related Problems
```

A program can have a race condition even when the underlying accesses are individually synchronized, because the **logical sequence** may still be incorrectly coordinated.

---

# 5. The Simplest Race: Lost Update

Consider:

```java
class Counter {

    private int count = 0;

    public void increment() {
        count++;
    }
}
```

Assume:

```text
count = 10
```

Two threads execute `increment()`.

Conceptually:

```text
Thread 1              Thread 2
--------              --------
READ 10
                      READ 10
ADD 1
                      ADD 1
WRITE 11
                      WRITE 11
```

Final:

```text
11
```

Expected:

```text
12
```

Thread 2 overwrote Thread 1's update.

This is called a **lost update**.

---

# 6. Why `count++` Is Dangerous

This:

```java
count++;
```

looks like one operation.

Conceptually, it is:

```text
temp = count;
temp = temp + 1;
count = temp;
```

or:

```text
READ
  ↓
MODIFY
  ↓
WRITE
```

These steps can interleave with another thread.

Therefore:

```text
count++
```

is not automatically atomic.

---

# 7. Another Example: Check-Then-Act

Consider:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

The developer may think:

```text
1. Check whether key exists.
2. If it doesn't exist, insert it.
```

But two threads can execute:

```text
Thread 1                 Thread 2
--------                 --------
containsKey(key)
                         containsKey(key)
false
                         false
put(key, value)
                         put(key, value)
```

Both threads observed the same state.

The operation:

```text
check + action
```

was not atomic.

This is called a **check-then-act race**.

---

# 8. Common Race-Condition Patterns

Several patterns appear repeatedly in concurrent programs.

### 8.1 Read-Modify-Write

```java
count++;
```

Pattern:

```text
READ → MODIFY → WRITE
```

---

### 8.2 Check-Then-Act

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Pattern:

```text
CHECK → ACTION
```

---

### 8.3 Validate-Then-Update

```java
if (balance >= amount) {
    balance -= amount;
}
```

Pattern:

```text
VALIDATE → UPDATE
```

---

### 8.4 Get-Then-Modify

```java
User user = cache.get(id);

user.setStatus(ACTIVE);
```

If another thread modifies the same object concurrently, the operation may violate the intended consistency rules.

---

### 8.5 Iterate-Then-Modify

```java
if (!list.isEmpty()) {
    list.remove(0);
}
```

Another thread could modify the list between the check and the removal.

---

# 9. Critical Section

A **critical section** is a section of code that accesses shared state and must be protected from unsafe concurrent interference.

Example:

```java
public void increment() {
    count++;
}
```

The critical operation is:

```java
count++;
```

because it accesses shared mutable state.

Conceptually:

```text
Thread
   |
   v
+----------------------+
| Critical Section     |
|                      |
| count++              |
|                      |
+----------------------+
```

---

# 10. Critical Section Is About Logical State

A critical section is not necessarily a single line.

Consider:

```java
public void withdraw(int amount) {

    if (balance >= amount) {
        balance -= amount;
    }
}
```

The critical section is:

```text
check balance
     +
modify balance
```

Both operations must be coordinated.

Protecting only:

```java
balance -= amount;
```

would not necessarily be sufficient.

The correct boundary is determined by the **logical invariant**, not the number of lines.

---

# 11. Critical Section and Invariants

Suppose:

```text
balance >= 0
```

is an invariant.

Then:

```java
if (balance >= amount) {
    balance -= amount;
}
```

must be treated as one logical operation.

If another thread changes `balance` between the check and update, the invariant or business rule may be violated.

Therefore:

```text
Critical Section
      ↓
Protects
      ↓
Shared State + Invariant
```

This is a very important design principle.

---

# 12. Protecting a Critical Section with `synchronized`

One simple solution:

```java
class BankAccount {

    private int balance;

    public synchronized boolean withdraw(int amount) {

        if (balance >= amount) {
            balance -= amount;
            return true;
        }

        return false;
    }
}
```

The monitor ensures that only one thread at a time executes the synchronized method for the same object.

Conceptually:

```text
Thread 1
   |
   v
[ Acquire Lock ]
   |
   v
check balance
   |
   v
update balance
   |
   v
[ Release Lock ]

Thread 2
   |
   v
waits for lock
```

---

# 13. Critical Section Granularity

The size of the critical section matters.

Consider:

```java
public synchronized void process() {

    performNetworkCall();

    performExpensiveCalculation();

    updateSharedState();
}
```

The entire method is locked.

That means threads cannot concurrently execute the expensive operations.

A better design may be:

```java
public void process() {

    performNetworkCall();

    performExpensiveCalculation();

    synchronized (this) {
        updateSharedState();
    }
}
```

Now only the shared-state modification is protected.

Conceptually:

```text
Outside lock
-------------------------
Network I/O
Calculation
-------------------------

Inside lock
-------------------------
Shared-state update
-------------------------
```

However, this is only correct if the operations outside the lock do not depend on the protected invariant.

---

# 14. Smaller Critical Section ≠ Automatically Better

A smaller critical section often reduces contention, but blindly shrinking a critical section can introduce races.

Bad reasoning:

> "I removed the lock from most of the method, so performance is better."

The correct question is:

> "Does the remaining synchronization still protect the complete logical invariant?"

Correctness comes first.

Then optimize contention.

---

# 15. Critical Section and Lock Scope

Consider:

```java
synchronized (lock) {

    updateA();
    updateB();
    updateC();
}
```

The lock protects:

```text
A + B + C
```

If the invariant requires all three operations to be coordinated, the lock scope is correct.

But if only `updateB()` touches shared state:

```java
updateA();

synchronized (lock) {
    updateB();
}

updateC();
```

may reduce contention.

The right scope depends on the ownership and invariants of the shared state.

---

# 16. Multiple Critical Sections

A class can have multiple pieces of shared state.

Example:

```java
class AccountService {

    private int balance;

    private int transactionCount;
}
```

Suppose both fields must change together:

```java
balance -= amount;
transactionCount++;
```

They may need to belong to the same critical section.

If they are protected independently:

```text
Lock A → balance
Lock B → transactionCount
```

another thread could observe an inconsistent intermediate state.

This leads to an important principle:

> Lock boundaries should often follow invariant boundaries.

---

# 17. Lock Per Object

For:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }
}
```

the lock is associated with the object monitor.

If:

```java
Counter c1 = new Counter();
Counter c2 = new Counter();
```

then:

```text
c1 → Lock 1 → count
c2 → Lock 2 → count
```

Thread 1 operating on `c1` does not block Thread 2 operating on `c2`.

This is important when thinking about lock granularity.

---

# 18. Instance Lock vs Class Lock

Consider:

```java
public synchronized void method() {
}
```

This uses the instance's monitor:

```java
synchronized (this)
```

Conceptually:

```text
Object instance
     |
     └── instance monitor
```

Now consider:

```java
public static synchronized void method() {
}
```

This uses the class monitor:

```java
synchronized (MyClass.class)
```

Conceptually:

```text
MyClass.class
     |
     └── class monitor
```

These are different locks.

---

# 19. Race Condition Example: Inventory

Consider:

```java
class Inventory {

    private int stock = 10;

    public boolean purchase(int quantity) {

        if (stock >= quantity) {
            stock -= quantity;
            return true;
        }

        return false;
    }
}
```

Suppose:

```text
stock = 10
```

Two customers each attempt:

```text
purchase(8)
```

Possible execution:

```text
Thread 1                 Thread 2
--------                 --------
stock >= 8 → true
                         stock >= 8 → true
stock = 2
                         stock = -6
```

Now:

```text
stock = -6
```

The business invariant was violated.

This is a race condition caused by an unsafe critical section.

---

# 20. Correct Inventory Implementation

One simple implementation:

```java
class Inventory {

    private int stock = 10;

    public synchronized boolean purchase(int quantity) {

        if (stock >= quantity) {
            stock -= quantity;
            return true;
        }

        return false;
    }
}
```

Now:

```text
Thread 1
    |
    v
Acquire lock
    |
    v
Check stock
    |
    v
Update stock
    |
    v
Release lock

Thread 2
    |
    v
Wait
```

The check and update happen atomically with respect to other callers using the same lock.

---

# 21. Race Conditions Are Not Always Obvious

Consider:

```java
if (user != null) {
    user.process();
}
```

This looks harmless.

But if another thread can change or invalidate the relevant state between the check and use, there may be a race.

The important question is not:

> "Does this code look simple?"

Instead:

> "Can another thread change the relevant state between these operations?"

---

# 22. Timing-Dependent Bugs

Race conditions are often difficult to reproduce.

For example:

```java
counter++;
```

may work correctly during 100 executions.

Then fail during one heavily concurrent production workload.

Why?

Because the problematic interleaving may be rare.

Conceptually:

```text
Execution 1
T1 → T2 → T1 → T2
Works

Execution 2
T1 → T1 → T2 → T2
Works

Execution 3
T1 READ
T2 READ
T1 WRITE
T2 WRITE
Fails
```

The exact schedule is controlled by many factors:

* OS scheduling
* CPU load
* number of cores
* thread priorities
* synchronization
* cache behavior
* JVM behavior
* I/O timing

---

# 23. Why Race Conditions Are Hard to Debug

A debugger can change timing.

Adding:

```java
System.out.println(...)
```

can also change the scheduling behavior.

Therefore:

```text
Bug exists
    ↓
Add logging
    ↓
Timing changes
    ↓
Bug disappears
```

This is sometimes called a **Heisenbug** in informal engineering terminology.

Concurrency bugs often require specialized testing and diagnostics.

---

# 24. Race Condition Without a Data Race

A logical race can occur even when individual memory accesses are synchronized.

Example:

```java
if (cache.get(key) == null) {
    cache.put(key, value);
}
```

Suppose `get()` and `put()` are individually thread-safe.

The sequence:

```text
get → decision → put
```

may still be incorrect when performed concurrently.

Therefore:

```text
Thread-safe operations
       ≠
Thread-safe algorithm
```

This is one of the most important concurrency lessons.

---

# 25. Check-Then-Act Race

Classic example:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Better with a concurrent map:

```java
map.putIfAbsent(key, value);
```

Or:

```java
map.computeIfAbsent(key, k -> createValue(k));
```

The concurrent collection provides an atomic operation matching the logical requirement.

---

# 26. Read-Modify-Write Race

Example:

```java
count = count + 1;
```

Conceptually:

```text
READ
 ↓
MODIFY
 ↓
WRITE
```

If multiple threads execute this without coordination, updates can be lost.

Possible solutions:

```java
synchronized
```

or:

```java
AtomicInteger
```

depending on requirements.

---

# 27. Validate-Then-Update Race

Example:

```java
if (balance >= amount) {
    balance -= amount;
}
```

The validation and update must be coordinated.

This pattern occurs frequently in:

* banking
* inventory
* quotas
* rate limiting
* resource allocation
* seat booking
* order processing

---

# 28. Booking Example

Consider:

```java
if (availableSeats > 0) {
    availableSeats--;
    createBooking();
}
```

Two threads may both observe:

```text
availableSeats = 1
```

and both proceed.

Possible result:

```text
Thread 1 → sees 1
Thread 2 → sees 1

Thread 1 → reserves
Thread 2 → reserves
```

One seat was allocated twice.

The critical section is not merely:

```java
availableSeats--;
```

It includes the complete logical operation:

```text
check availability
      +
reserve seat
      +
update state
```

---

# 29. Critical Section and External Side Effects

Consider:

```java
synchronized void book() {

    reserveLocalState();

    paymentService.charge();

    updateBooking();
}
```

The critical section now contains an external operation.

This can be dangerous because:

* network calls may be slow
* services may timeout
* locks may be held for a long time
* downstream systems may fail

A production design may require a different architecture rather than simply holding a lock during the network call.

This is where application-level concurrency starts connecting with:

* transactions
* idempotency
* distributed locking
* optimistic concurrency
* database constraints
* event-driven systems

---

# 30. Critical Section vs Database Transaction

These concepts are related but different.

A Java critical section:

```java
synchronized (lock) {
    updateMemory();
}
```

protects access between threads within the relevant JVM/object scope.

A database transaction:

```sql
BEGIN;

UPDATE accounts
SET balance = balance - 100
WHERE id = 1;

COMMIT;
```

provides transactional guarantees at the database level.

They solve different problems.

```text
Java Lock
    ↓
Application concurrency

Database Transaction
    ↓
Database consistency
```

A distributed system may require both.

---

# 31. Locking Does Not Automatically Solve Distributed Races

Suppose:

```text
Application Instance A
       |
       v
    JVM Lock

Application Instance B
       |
       v
    JVM Lock
```

The locks are different.

Therefore a Java `synchronized` block does not coordinate threads running in another JVM.

For distributed coordination, you may need:

* database locking
* optimistic concurrency control
* distributed locks
* atomic database operations
* unique constraints
* idempotency
* transactional messaging

This distinction is critical for backend system design.

---

# 32. Race Conditions and Atomicity

A useful relationship:

```text
Race Condition
      |
      v
Incorrect interleaving
      |
      v
Need atomic logical operation
      |
      +----------------+
      |                |
      v                v
 synchronization    atomic primitive
```

Atomicity means an operation appears indivisible with respect to the relevant concurrent observers.

But remember:

> Making individual operations atomic does not automatically make an entire algorithm atomic.

---

# 33. Preventing Race Conditions

Common strategies:

## 33.1 Avoid shared mutable state

```text
Prefer local state
```

---

## 33.2 Use immutable objects

```text
Shared immutable state
```

---

## 33.3 Use thread confinement

```text
One owner → mutable state
```

---

## 33.4 Use synchronization

```java
synchronized (lock) {
    // critical section
}
```

---

## 33.5 Use explicit locks

```java
lock.lock();

try {
    // critical section
} finally {
    lock.unlock();
}
```

---

## 33.6 Use atomic variables

```java
AtomicInteger counter;
```

---

## 33.7 Use concurrent collections

```java
ConcurrentHashMap
BlockingQueue
CopyOnWriteArrayList
```

---

## 33.8 Use message passing

Instead of multiple threads modifying shared state:

```text
Thread A
   |
   v
Queue
   |
   v
Single Owner
   |
   v
Mutable State
```

Only one component owns the mutable state.

This can eliminate an entire class of races.

---

# 34. Lock-Free Alternative

Suppose the requirement is:

```java
counter++;
```

Instead of locking:

```java
synchronized
```

we can use:

```java
AtomicInteger counter = new AtomicInteger();

counter.incrementAndGet();
```

This can avoid traditional mutual-exclusion locking for that particular operation.

Internally, atomic classes commonly rely on CAS:

```text
Compare
   ↓
If expected value matches
   ↓
Update
```

CAS and lock-free programming will be covered in a later chapter.

---

# 35. Critical Section Design Rules

When designing a critical section:

### Rule 1

Protect the complete logical operation.

### Rule 2

Protect the state required to maintain the invariant.

### Rule 3

Keep the critical section as small as correctness allows.

### Rule 4

Avoid blocking I/O while holding locks when possible.

### Rule 5

Avoid calling unknown external code while holding locks.

### Rule 6

Use consistent lock ordering when multiple locks are required.

### Rule 7

Do not expose mutable state outside the synchronization boundary.

### Rule 8

Choose the synchronization mechanism based on the workload.

---

# 36. Multiple Locks and Race Conditions

Consider:

```java
synchronized (lockA) {
    updateA();
}

synchronized (lockB) {
    updateB();
}
```

If `A` and `B` form one invariant, separate locks may not be sufficient.

For example:

```text
balanceA + balanceB = totalBalance
```

If two threads modify A and B independently, another thread may observe:

```text
balanceA + balanceB != totalBalance
```

The lock design must reflect the invariant.

This is a common source of subtle concurrency bugs.

---

# 37. Lock Ordering

When multiple locks are required:

```java
synchronized (lockA) {
    synchronized (lockB) {
        // work
    }
}
```

Another thread must not acquire them in the opposite order:

```java
synchronized (lockB) {
    synchronized (lockA) {
        // work
    }
}
```

Otherwise:

```text
Thread 1:
Lock A
  ↓
wait for B

Thread 2:
Lock B
  ↓
wait for A
```

This produces a **deadlock**.

Therefore, a consistent global lock ordering is a common deadlock-prevention technique.

Deadlock will be covered in detail later.

---

# 38. Race Condition Detection Checklist

When reviewing concurrent code, ask:

```text
1. What state is shared?

2. Is that state mutable?

3. Which threads access it?

4. Which threads can modify it?

5. Can operations overlap?

6. Is there a read-modify-write operation?

7. Is there a check-then-act sequence?

8. Is there a validate-then-update sequence?

9. What invariant must remain true?

10. What defines the critical section?

11. Is the complete critical section protected?

12. Is the synchronization mechanism correct?

13. Can callers bypass the protection?

14. Are multiple locks involved?

15. Can lock ordering cause deadlock?

16. Does the code rely on visibility guarantees?

17. Does the operation cross JVM or service boundaries?
```

---

# 39. How to Identify a Race in an Interview

Given:

```java
class Inventory {

    private int stock = 10;

    public boolean purchase(int quantity) {

        if (stock >= quantity) {
            stock -= quantity;
            return true;
        }

        return false;
    }
}
```

Walk through it systematically.

### Step 1 — Identify shared state

```text
stock
```

### Step 2 — Is it mutable?

Yes.

### Step 3 — Can multiple threads access it?

Yes.

### Step 4 — Is there a compound operation?

Yes:

```text
check → update
```

### Step 5 — Can the operations interleave?

Yes.

### Step 6 — Identify invariant

```text
stock >= 0
```

### Step 7 — Protect the logical operation

For example:

```java
public synchronized boolean purchase(int quantity) {
    if (stock >= quantity) {
        stock -= quantity;
        return true;
    }

    return false;
}
```

This is a much stronger interview answer than simply saying:

> "There is a race condition."

---

# 40. Race Condition vs Deadlock

These are different problems.

### Race condition

```text
Concurrent execution
       ↓
Incorrect result
```

Example:

```text
lost update
```

### Deadlock

```text
Thread 1 waits for Thread 2
Thread 2 waits for Thread 1
       ↓
No progress
```

So:

```text
Race Condition → correctness problem

Deadlock → progress problem
```

A program can have either or both.

---

# 41. Race Condition vs Starvation

### Race condition

The result may be incorrect because of an unsafe interleaving.

### Starvation

A thread repeatedly fails to obtain the resources or execution opportunity it needs.

```text
Race Condition
    ↓
Wrong result

Starvation
    ↓
Thread cannot make progress
```

These should not be confused.

---

# 42. Race Condition vs Livelock

### Race condition

Concurrent operations interfere and produce incorrect behavior.

### Livelock

Threads continue executing but make no useful progress because they repeatedly respond to one another.

```text
Race:
Wrong result

Livelock:
Lots of activity
+
No useful progress
```

---

# 43. Performance Considerations

Race prevention often introduces coordination.

For example:

```java
synchronized (lock) {
    counter++;
}
```

may create contention when many threads compete for the same lock.

Conceptually:

```text
Thread 1 ──┐
Thread 2 ──┤
Thread 3 ──┼──> Same Lock
Thread 4 ──┘
```

As contention increases:

```text
More Threads
      ↓
More Lock Competition
      ↓
More Waiting
      ↓
Lower Throughput
```

This is why concurrency design must balance:

```text
Correctness
+
Contention
+
Throughput
+
Latency
```

---

# 44. The Critical Section Mental Model

Think of a critical section as a **boundary around an invariant**.

```text
              Shared State
                   |
                   v
              Invariant
                   |
                   v
        +---------------------+
        |   Critical Section  |
        |                     |
        | check               |
        | validate            |
        | modify              |
        | update              |
        +---------------------+
                   |
                   v
          Invariant preserved
```

The goal of synchronization is not to make arbitrary code execute sequentially.

The goal is:

> **Prevent concurrent interleavings that could violate the required correctness guarantees.**

---

# 45. Deep Mental Model

The full relationship is:

```text
Shared Mutable State
        |
        v
Concurrent Access
        |
        v
Possible Interleaving
        |
        v
Race Condition
        |
        v
Incorrect State / Behavior
        |
        v
Identify Invariant
        |
        v
Define Critical Section
        |
        v
Choose Coordination Mechanism
        |
   +----+----+----+----+
   |         |         |
   v         v         v
synchronized Lock    Atomic
   |         |         |
   +---------+---------+
             |
             v
      Correct Concurrent
          Behavior
```

This mental model is more important than memorizing individual APIs.

---

# 46. Interview Questions

## Basic

### Q1. What is a race condition?

A race condition occurs when concurrent operations access shared state and program correctness depends on their timing or ordering.

### Q2. What is a critical section?

A critical section is code that accesses shared state and must be appropriately coordinated to preserve correctness.

### Q3. Why is `count++` not thread-safe?

Because it is a read-modify-write operation rather than an indivisible atomic operation.

### Q4. What is a lost update?

A lost update occurs when one thread's modification is overwritten by another concurrent modification.

---

# 47. Intermediate Interview Questions

### Q5. What is a check-then-act race?

It occurs when a program checks some state and then acts based on that state, while another thread can change the state between the check and action.

Example:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

### Q6. How do you identify a critical section?

Identify shared mutable state, determine the invariant that must be preserved, and identify the complete sequence of operations that must be coordinated.

### Q7. Does protecting every individual statement eliminate race conditions?

No. The logical operation may span multiple statements.

### Q8. Why should critical sections generally be small?

To reduce lock contention and improve concurrency while still protecting the complete invariant.

---

# 48. Advanced Interview Questions

### Q9. Can a thread-safe data structure still participate in a race condition?

Yes.

Individual operations can be thread-safe while a sequence of operations is not atomic.

### Q10. Why is `containsKey()` followed by `put()` unsafe?

Because another thread can perform the same check before either thread performs the insertion.

Use an atomic compound operation such as:

```java
putIfAbsent()
```

when its semantics match the requirement.

### Q11. How do you decide the boundary of a critical section?

The boundary should encompass all operations that must execute atomically to preserve the relevant invariant.

### Q12. Why is locking around a network call often undesirable?

Because the network call can block for an unpredictable amount of time, causing other threads to wait unnecessarily and potentially creating severe contention or deadlocks.

### Q13. Can a smaller critical section introduce a race?

Yes. If state required to preserve the invariant is accessed outside the protected section, the design may become incorrect.

---

# 49. SDE2/SDE3 Interview Perspective

When given a concurrency problem, use this reasoning framework:

```text
1. Identify shared state.

2. Identify mutable state.

3. Identify concurrent actors.

4. Identify the invariant.

5. Identify compound operations.

6. Identify possible interleavings.

7. Demonstrate the failing interleaving.

8. Define the critical section.

9. Select synchronization strategy.

10. Analyze lock granularity.

11. Analyze contention.

12. Check for deadlock.

13. Consider JVM/process boundaries.

14. Consider database/distributed-system boundaries.

15. Consider scalability and failure modes.
```

This demonstrates system-level concurrency thinking.

---

# 50. Key Takeaways

```text
1. A race condition occurs when concurrent execution can produce
   incorrect behavior because of timing or ordering.

2. A data race is a more specific memory-access problem under the
   language memory model.

3. Race conditions are broader than simple unsynchronized reads/writes.

4. count++ is a read-modify-write operation.

5. Lost update is one of the most common race-condition patterns.

6. Check-then-act is another common race pattern.

7. Validate-then-update is another important race pattern.

8. A critical section protects shared state and the invariants
   associated with that state.

9. The critical section boundary should follow the logical operation,
   not simply the number of lines of code.

10. Thread-safe individual operations do not automatically make a
    compound operation thread-safe.

11. ConcurrentHashMap does not make arbitrary multi-step algorithms
    automatically atomic.

12. Synchronization is one way to protect critical sections.

13. Atomic variables are useful for specific atomic state transitions.

14. Smaller critical sections can reduce contention, but correctness
    must come first.

15. Holding locks during slow I/O is usually undesirable.

16. Multiple locks require careful ordering to avoid deadlocks.

17. JVM-level locks do not coordinate independent JVM processes.

18. Distributed concurrency requires mechanisms beyond Java monitors.

19. Race conditions are often timing-dependent and difficult to reproduce.

20. The most important question is:

    "What invariant must remain true, and which operations must be
    treated as one atomic logical action?"
```

---

# 51. Connection to the Next Topic

The current progression is:

```text
02-Concurrency-Fundamentals/
│
├── 01-Concurrency-vs-Parallelism.md
├── 02-Shared-State-and-Mutable-State.md
├── 03-Thread-Safety.md
├── 04-Race-Conditions-and-Critical-Sections.md  ← Current
└── 05-Atomicity-Visibility-and-Ordering.md     ← Next
```

The next file, **`05-Atomicity-Visibility-and-Ordering.md`**, should tie together the three fundamental dimensions of concurrent correctness:

```text
              Concurrent Correctness
                       |
          +------------+------------+
          |            |            |
          v            v            v
      Atomicity     Visibility    Ordering
          |            |            |
          +------------+------------+
                       |
                       v
               Java Memory Model
                       |
                       v
          synchronized / volatile /
          locks / atomics / happens-before
```

That file will be an important foundation before moving into `synchronized`, `volatile`, locks, and the Java Memory Model.

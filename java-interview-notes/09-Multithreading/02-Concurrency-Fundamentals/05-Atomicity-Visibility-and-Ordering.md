# Atomicity, Visibility, and Ordering

## 1. Overview

When multiple threads execute concurrently, correct results depend on more than simply preventing two threads from executing the same line at the same time.

Concurrent programs must reason about three fundamental properties:

```text
                    Concurrent Correctness
                            |
            +---------------+---------------+
            |               |               |
            v               v               v
        Atomicity       Visibility       Ordering
            |               |               |
            v               v               v
        "Indivisible"   "Can I see it?"  "In what order?"
```

### Atomicity

**Atomicity** asks:

> Can an operation be observed as partially completed?

### Visibility

**Visibility** asks:

> When one thread changes shared state, when and under what guarantees can another thread observe that change?

### Ordering

**Ordering** asks:

> What ordering guarantees exist between operations performed by different threads?

These three concepts are closely related but are **not interchangeable**.

---

# 2. Why These Concepts Matter

Consider:

```java
class Counter {

    private int count;

    public void increment() {
        count++;
    }
}
```

There are several different questions we can ask.

### Atomicity

Is:

```java
count++;
```

one indivisible operation?

No.

### Visibility

If Thread 1 changes `count`, is Thread 2 guaranteed to observe the updated value?

Not necessarily without appropriate synchronization or memory semantics.

### Ordering

If Thread 1 performs:

```java
data = 42;
ready = true;
```

is another thread guaranteed to observe:

```text
data = 42
```

before observing:

```text
ready = true
```

That depends on the synchronization and memory-ordering mechanisms used.

---

# 3. The Three Dimensions

A useful mental model:

```text
                    Shared State
                        |
             +----------+----------+
             |          |          |
             v          v          v
         Atomicity   Visibility  Ordering
             |          |          |
             v          v          v
          "One        "Other     "Before/
           action?"    thread      after?"
                      sees it?"
```

A concurrency mechanism may provide one, two, or all three types of guarantees.

For example:

| Mechanism       | Atomicity                           | Visibility                    | Ordering                               |
| --------------- | ----------------------------------- | ----------------------------- | -------------------------------------- |
| Plain variable  | Limited                             | Not guaranteed across threads | Not guaranteed                         |
| `volatile`      | For certain individual accesses     | Yes                           | Yes, under volatile semantics          |
| `synchronized`  | Yes for protected critical sections | Yes                           | Yes                                    |
| `Lock`          | Yes for protected critical sections | Yes                           | Yes                                    |
| Atomic classes  | Yes for supported atomic operations | Yes                           | Appropriate memory-ordering guarantees |
| Immutable state | No mutation to coordinate           | Safe when safely published    | Depends on publication                 |

The exact guarantees depend on the operation and Java Memory Model.

---

# 4. Atomicity

## 4.1 What Is Atomicity?

An operation is **atomic** when it appears to happen as one indivisible action with respect to the relevant concurrent observers.

Suppose:

```java
count++;
```

must logically be one operation.

Conceptually:

```text
READ count
    ↓
ADD 1
    ↓
WRITE count
```

Without appropriate coordination, another thread can interleave between these steps.

An atomic operation behaves conceptually like:

```text
+-------------------+
|     count++       |
|                   |
| indivisible       |
+-------------------+
```

Another thread cannot observe the operation as partially completed.

---

# 5. Atomicity Does Not Mean "Fast"

A common misunderstanding:

> Atomic means the operation executes quickly.

Incorrect.

Atomicity is about **indivisibility**, not execution speed.

An operation can be:

* atomic and fast
* atomic and relatively expensive
* non-atomic and fast
* non-atomic and expensive

The important property is whether another thread can observe or interfere with an operation in the middle of its logical execution.

---

# 6. Atomic Read/Write vs Atomic Compound Operation

Consider:

```java
private int count;
```

A read of an `int` and a write of an `int` have atomicity properties defined by the Java language and memory model.

But:

```java
count++;
```

is different.

It is a compound operation:

```text
read
+
modify
+
write
```

Therefore:

```text
Atomic read
    ≠
Atomic read-modify-write
```

This distinction is extremely important.

---

# 7. Example: Lost Update

Suppose:

```text
count = 0
```

Two threads execute:

```java
count++;
```

Possible execution:

```text
Thread 1              Thread 2
--------              --------
READ 0
                      READ 0
ADD 1
                      ADD 1
WRITE 1
                      WRITE 1
```

Final:

```text
1
```

Expected:

```text
2
```

The increment operation was not atomic.

---

# 8. AtomicInteger

Java provides atomic classes for common atomic state transitions.

```java
AtomicInteger counter = new AtomicInteger();

counter.incrementAndGet();
```

Conceptually:

```text
Thread 1 ──┐
Thread 2 ──┼──> AtomicInteger
Thread 3 ──┘
```

The implementation provides atomic operations such as:

```java
incrementAndGet()
getAndIncrement()
compareAndSet()
getAndSet()
addAndGet()
```

These operations are designed for concurrent use.

---

# 9. Atomicity of a Critical Section

Consider:

```java
synchronized (lock) {
    if (balance >= amount) {
        balance -= amount;
    }
}
```

The entire protected section is mutually exclusive with respect to other threads acquiring the same lock.

Therefore, the logical operation:

```text
check balance
+
update balance
```

can be treated as one atomic action relative to those threads.

This is a key reason synchronization is useful.

---

# 10. Visibility

## 10.1 What Is Visibility?

Visibility is about whether changes made by one thread become observable by another thread under the guarantees provided by the Java Memory Model.

Consider:

```java
class Worker {

    private boolean running = true;

    public void stop() {
        running = false;
    }

    public void run() {
        while (running) {
            // work
        }
    }
}
```

One thread may execute:

```java
stop();
```

while another executes:

```java
run();
```

The important question is:

> Is the worker thread guaranteed to observe `running = false`?

Without appropriate synchronization or memory semantics, the required cross-thread visibility is not guaranteed.

---

# 11. Why Visibility Is Needed

Modern systems have multiple layers between a Java variable and another thread's execution:

```text
Thread
   |
   v
CPU Registers
   |
   v
CPU Cache
   |
   v
Memory Subsystem
   |
   v
Main Memory
```

Modern CPUs and compilers optimize execution aggressively.

Therefore, concurrent programs require defined memory-ordering rules to establish what values a thread is guaranteed to observe.

The Java Memory Model provides these rules.

---

# 12. `volatile` and Visibility

Consider:

```java
private volatile boolean running = true;
```

Now:

```java
public void stop() {
    running = false;
}
```

and:

```java
while (running) {
    // work
}
```

have volatile memory semantics.

A write to a volatile variable establishes visibility guarantees for subsequent reads of that variable.

This makes `volatile` appropriate for many state flags.

Example:

```java
class Worker {

    private volatile boolean running = true;

    public void stop() {
        running = false;
    }

    public void run() {
        while (running) {
            doWork();
        }
    }
}
```

---

# 13. Visibility Does Not Mean Atomicity

This is one of the most important rules.

Consider:

```java
private volatile int count;

count++;
```

`volatile` gives visibility and ordering semantics for accesses to `count`.

But:

```java
count++;
```

is still:

```text
READ
+
MODIFY
+
WRITE
```

Another thread can interfere between those steps.

Therefore:

```text
volatile
   ↓
visibility + ordering
   ≠
general compound-operation atomicity
```

For atomic increments, use an appropriate mechanism such as:

```java
AtomicInteger
```

or synchronization.

---

# 14. Visibility Does Not Mean Immutability

Consider:

```java
private volatile int count;
```

The variable is still mutable.

`volatile` does not prevent:

```java
count = 10;
count = 20;
count = 30;
```

It simply changes the memory semantics of accesses to that variable.

---

# 15. Ordering

## 15.1 What Is Ordering?

Ordering concerns the order in which operations are observed across threads.

Suppose:

```java
data = 42;
ready = true;
```

We want another thread to reason:

```java
if (ready) {
    // data must be visible as 42
}
```

This requires an appropriate ordering relationship between:

```text
data = 42
```

and:

```text
ready = true
```

The Java Memory Model provides ordering guarantees through mechanisms such as:

* `synchronized`
* `volatile`
* locks
* thread start/join
* final-field semantics
* atomic variables
* other happens-before relationships

---

# 16. Compiler and CPU Reordering

Source code:

```java
data = 42;
ready = true;
```

does not mean every underlying execution mechanism must literally perform instructions in exactly that textual sequence at every hardware level.

Compilers and CPUs can reorder operations when doing so is legal under the language and memory model.

This is normally beneficial for performance.

However, concurrent programs need defined rules for what reorderings are observable.

The Java Memory Model establishes those rules.

---

# 17. Reordering Example

Consider:

```java
int data = 0;
boolean ready = false;
```

Thread 1:

```java
data = 42;
ready = true;
```

Thread 2:

```java
if (ready) {
    System.out.println(data);
}
```

Without an appropriate synchronization relationship, Thread 2 is not guaranteed to obtain the intended ordering and visibility semantics.

The desired guarantee is:

```text
Thread 1:

data = 42
    ↓
ready = true
    ↓
Thread 2 sees ready == true
    ↓
Thread 2 sees data == 42
```

This requires a happens-before relationship.

---

# 18. `volatile` for Ordering

Consider:

```java
volatile boolean ready;
int data;
```

Thread 1:

```java
data = 42;
ready = true;
```

Thread 2:

```java
if (ready) {
    System.out.println(data);
}
```

The volatile write:

```java
ready = true;
```

and subsequent volatile read:

```java
if (ready)
```

establish the required happens-before relationship.

Conceptually:

```text
Thread 1                         Thread 2

data = 42
   |
   v
ready = true
   |
   | happens-before
   v
                                read ready
                                    |
                                    v
                                read data
                                    |
                                    v
                                   42
```

The key is not merely that `ready` is visible.

The volatile synchronization establishes ordering for the preceding write to `data`.

---

# 19. Happens-Before

**Happens-before** is one of the central concepts of the Java Memory Model.

If action A happens-before action B:

```text
A → HB → B
```

then the effects of A are ordered before B, and B has the required visibility guarantees with respect to A.

Important:

> "Happens-before" does not necessarily mean "A physically executed earlier in wall-clock time."

It is a formal memory-model relationship.

---

# 20. Common Happens-Before Relationships

Important happens-before relationships include:

### Program order

Within a thread:

```java
a = 1;
b = 2;
```

the first action happens-before the second according to program order.

---

### Monitor unlock → subsequent lock

An unlock of a monitor happens-before a subsequent successful lock of the same monitor.

```java
synchronized (lock) {
    data = 42;
}
```

followed by another thread acquiring:

```java
synchronized (lock) {
    // can observe prior effects
}
```

---

### Volatile write → subsequent volatile read

A write to a volatile field happens-before every subsequent read of that field.

---

### Thread start

Actions before:

```java
thread.start();
```

happen-before actions performed by the started thread.

---

### Thread termination → join

Actions performed by a thread happen-before another thread successfully returns from:

```java
thread.join();
```

---

# 21. Atomicity, Visibility, and Ordering Are Different

Consider:

```java
volatile int count;
```

You get:

```text
Visibility     → Yes
Ordering       → Yes, according to volatile semantics
Atomic count++ → No
```

Now:

```java
synchronized (lock) {
    count++;
}
```

You get:

```text
Atomic critical section → Yes
Visibility               → Yes
Ordering                 → Yes
```

Now:

```java
AtomicInteger count;
```

For its supported operations:

```text
Atomicity    → Yes
Visibility   → Yes
Ordering     → Appropriate atomic/JMM semantics
```

This distinction is essential.

---

# 22. `synchronized` Provides Multiple Guarantees

Consider:

```java
synchronized (lock) {
    count++;
}
```

The monitor provides:

### Mutual exclusion

Only one thread at a time can hold the monitor.

### Visibility

An unlock establishes the necessary visibility relationship with a subsequent lock of the same monitor.

### Ordering

Synchronization establishes happens-before relationships.

Therefore:

```text
synchronized
     |
     +-- mutual exclusion
     |
     +-- visibility
     |
     +-- ordering
```

This is why `synchronized` is much more than "preventing two threads from entering at once."

---

# 23. Atomicity vs Visibility Example

Consider:

```java
volatile boolean running;
```

This solves:

```text
"Will another thread observe the update?"
```

But not:

```text
"Can two threads safely perform a multi-step update?"
```

For example:

```java
volatile int counter;

counter++;
```

Visibility:

```text
Yes
```

Atomic increment:

```text
No
```

This distinction appears frequently in interviews.

---

# 24. Atomicity vs Ordering Example

Suppose:

```java
AtomicInteger counter;
```

and:

```java
counter.incrementAndGet();
```

The increment operation is atomic.

But when designing a larger algorithm, you still need to reason about:

* what other state is modified
* ordering between operations
* visibility of related state
* invariants

Atomicity of one variable does not automatically make an entire algorithm correct.

---

# 25. Visibility vs Ordering Example

Suppose Thread 1 executes:

```java
data = 42;
ready = true;
```

and Thread 2 checks:

```java
if (ready) {
    use(data);
}
```

The requirement is not merely:

```text
"Thread 2 sees ready."
```

It is:

```text
If Thread 2 sees ready == true,
it must also observe the correctly ordered publication of data.
```

This is why ordering and visibility are closely related.

---

# 26. Memory Visibility and CPU Caches

A simplified mental model:

```text
               Main Memory
                    |
          +---------+---------+
          |                   |
       CPU Core 1          CPU Core 2
          |                   |
       Cache 1             Cache 2
          |                   |
       Thread 1            Thread 2
```

Suppose Thread 1 modifies:

```text
x = 10
```

Thread 2 may not automatically have a language-level guarantee to observe the new value unless an appropriate memory relationship exists.

Important:

> Do not think of Java's memory model simply as "each thread has its own cache."

That is an oversimplification.

The JMM is a formal specification of allowed visibility, ordering, and synchronization behavior across threads.

---

# 27. Memory Barriers

A memory barrier, or memory fence, is a low-level mechanism used to constrain memory operations and ordering.

Conceptually:

```text
Operation A
    |
    v
+-----------+
| Barrier   |
+-----------+
    |
    v
Operation B
```

Java language constructs such as:

```text
volatile
synchronized
locks
atomic operations
```

are implemented by the JVM and underlying hardware using appropriate mechanisms, which can include memory barriers/fences.

Developers normally reason in terms of the Java Memory Model rather than manually inserting CPU fences.

---

# 28. Why the JMM Exists

Different CPUs have different memory architectures.

Java aims to provide consistent concurrency semantics across platforms.

Without a memory model, developers would need to reason about every CPU architecture separately.

The Java Memory Model defines:

```text
What values can be observed?
What ordering is guaranteed?
What synchronization establishes visibility?
What reorderings are allowed?
```

This gives Java concurrency a defined semantic foundation.

---

# 29. Sequential Consistency

A useful conceptual model is **sequential consistency**.

Under a sequentially consistent model, all operations appear as if they occurred in a single global order that respects each thread's program order.

Example:

```text
Thread 1:
A
B

Thread 2:
C
D
```

A sequentially consistent execution could appear as:

```text
A → C → B → D
```

or:

```text
C → A → D → B
```

as long as:

```text
A < B
C < D
```

are preserved.

Java's memory model is more sophisticated than simply requiring sequential consistency for all ordinary operations.

Therefore, concurrent Java programs must use proper synchronization when stronger cross-thread guarantees are required.

---

# 30. Data-Race-Free Programs

A useful principle in Java concurrency is:

> Properly synchronized, data-race-free programs are easier to reason about because the synchronization establishes the required happens-before relationships.

If shared mutable state is accessed without the required synchronization:

```text
Thread 1 → write
Thread 2 → read
```

you may have a data race and the resulting behavior can be difficult to reason about.

This is one reason synchronization should be treated as part of the program's correctness design, not merely as a performance concern.

---

# 31. Atomicity Does Not Automatically Provide Higher-Level Correctness

Consider:

```java
AtomicInteger balance;
```

Suppose we perform:

```java
if (balance.get() >= amount) {
    balance.addAndGet(-amount);
}
```

Each atomic operation may individually be thread-safe.

But the sequence:

```text
get
+
decision
+
update
```

may still race.

Another thread could modify the balance between the two atomic operations.

A better design may require:

```java
compareAndSet(...)
```

or a lock around the complete logical operation.

This is a critical distinction:

```text
Atomic operations
      ≠
Atomic algorithm
```

---

# 32. Atomicity and CAS

Compare-And-Set (CAS) can combine:

```text
check current value
+
update if unchanged
```

into one atomic operation.

Conceptually:

```text
expected = 100
newValue = 50

CAS(
    current == expected,
    current = newValue
)
```

If another thread changed the value:

```text
CAS fails
```

The caller can retry or take another action.

CAS is the foundation of many lock-free algorithms.

---

# 33. Example: CAS Loop

Conceptually:

```java
int current;
int next;

do {
    current = value.get();
    next = current + 1;
} while (!value.compareAndSet(current, next));
```

The algorithm says:

```text
Read current value
      ↓
Calculate new value
      ↓
Attempt atomic replacement
      ↓
Did another thread change it?
      |
      +-- No → Success
      |
      +-- Yes → Retry
```

This avoids traditional locking for this operation.

CAS and lock-free programming will be studied in detail later.

---

# 34. Ordering Through `volatile`

Consider:

```java
class Message {

    private int data;
    private volatile boolean ready;

    public void publish() {
        data = 42;
        ready = true;
    }

    public void consume() {
        if (ready) {
            System.out.println(data);
        }
    }
}
```

The volatile write:

```java
ready = true;
```

establishes a happens-before relationship with a subsequent read of `ready`.

Therefore the write to:

```java
data = 42;
```

is ordered before the volatile write and becomes visible through that synchronization relationship.

This pattern is often called a **publication flag** pattern.

However, the exact correctness of a publication design must be evaluated carefully, especially when multiple mutable fields or object graphs are involved.

---

# 35. Ordering Through `synchronized`

Consider:

```java
class Message {

    private int data;
    private boolean ready;

    public synchronized void publish() {
        data = 42;
        ready = true;
    }

    public synchronized void consume() {
        if (ready) {
            System.out.println(data);
        }
    }
}
```

The monitor synchronization establishes the required happens-before relationship between unlock and subsequent lock of the same monitor.

Therefore the consumer can observe the state consistently according to the synchronization semantics.

---

# 36. Ordering Through `Thread.start()`

Consider:

```java
int data = 42;

Thread thread = new Thread(() -> {
    System.out.println(data);
});

thread.start();
```

Actions occurring before:

```java
thread.start();
```

happen-before actions executed by the started thread.

This provides an important publication relationship between the creating thread and the newly started thread.

---

# 37. Ordering Through `Thread.join()`

Consider:

```java
Thread thread = new Thread(() -> {
    result = calculate();
});

thread.start();
thread.join();

System.out.println(result);
```

The actions performed by the worker thread happen-before another thread successfully returns from:

```java
thread.join();
```

Therefore `join()` provides an important coordination and visibility relationship.

---

# 38. Atomicity, Visibility, and Ordering in `Lock`

Explicit locks such as:

```java
ReentrantLock
```

provide synchronization semantics similar in purpose to intrinsic locking.

Example:

```java
lock.lock();

try {
    count++;
} finally {
    lock.unlock();
}
```

The lock provides:

```text
mutual exclusion
+
visibility
+
ordering
```

according to the lock's memory semantics.

The major difference is that `Lock` provides additional capabilities such as:

```text
tryLock()
lockInterruptibly()
fairness options
multiple Conditions
```

These will be covered later.

---

# 39. The Most Important Distinction

Remember:

```text
Atomicity:
"Does this operation happen as one logical unit?"

Visibility:
"Can another thread observe the change?"

Ordering:
"Are operations observed according to the required order?"
```

Example:

```java
volatile int count;
```

gives:

```text
Visibility  → Yes
Ordering    → Yes, under volatile semantics
Atomic ++   → No
```

Example:

```java
synchronized (lock) {
    count++;
}
```

gives:

```text
Atomicity   → Yes, for the protected operation
Visibility  → Yes
Ordering    → Yes
```

---

# 40. Common Misconceptions

## Misconception 1

> `volatile` makes a variable thread-safe.

Not necessarily.

It provides specific visibility and ordering semantics but does not provide general mutual exclusion or compound-operation atomicity.

---

## Misconception 2

> `count++` is atomic because `int` is primitive.

Incorrect.

The increment is a compound operation.

---

## Misconception 3

> If Thread 1 writes a variable, Thread 2 will eventually see it.

That is not a sufficient correctness guarantee.

Concurrent code needs defined memory semantics, not assumptions about eventual visibility.

---

## Misconception 4

> `synchronized` only prevents two threads from entering at the same time.

Incomplete.

It also establishes important visibility and ordering guarantees.

---

## Misconception 5

> AtomicInteger makes every operation involving the integer atomic.

No.

Only the operations provided by the atomic class are atomic according to their semantics.

A sequence involving multiple operations may still require additional coordination.

---

## Misconception 6

> CPU cache is the entire explanation for visibility.

Oversimplified.

Visibility is governed by the Java Memory Model and the synchronization semantics implemented by the JVM and hardware.

---

## Misconception 7

> Source-code order is always the same as execution order.

Not necessarily.

Compilers, JIT optimizations, CPUs, and memory systems can reorder operations when allowed by the language and memory model.

---

# 41. Practical Example: Stop Flag

## Unsafe assumptions

```java
class Worker {

    private boolean running = true;

    public void stop() {
        running = false;
    }

    public void run() {
        while (running) {
            doWork();
        }
    }
}
```

The code does not establish the required cross-thread visibility guarantee.

---

## Using `volatile`

```java
class Worker {

    private volatile boolean running = true;

    public void stop() {
        running = false;
    }

    public void run() {
        while (running) {
            doWork();
        }
    }
}
```

Now the state transition has appropriate volatile visibility semantics.

The operation is simple because:

```text
read running
```

is all that is required.

No compound state transition is being performed.

---

# 42. Practical Example: Counter

## Wrong approach

```java
class Counter {

    private volatile int count;

    public void increment() {
        count++;
    }
}
```

Problem:

```text
volatile → visibility
count++  → compound operation
```

---

## AtomicInteger

```java
class Counter {

    private final AtomicInteger count =
            new AtomicInteger();

    public void increment() {
        count.incrementAndGet();
    }

    public int get() {
        return count.get();
    }
}
```

Now the increment operation has atomic semantics.

---

## Synchronized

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

Here the entire critical section is protected.

---

# 43. Practical Example: Safe Publication

Consider:

```java
class Config {

    final String environment;

    Config(String environment) {
        this.environment = environment;
    }
}
```

`final` fields have special initialization and visibility guarantees when the object is constructed correctly.

This is one reason immutable objects with properly initialized final fields are easier to safely share between threads.

However, safe publication of the object reference itself still matters.

For example:

```text
Thread 1
   |
   v
construct object
   |
   v
publish reference
   |
   v
Thread 2
```

The publication mechanism must provide the required memory relationship.

Safe publication will be covered in detail later.

---

# 44. Relationship to the Java Memory Model

These three concepts form the foundation for understanding the Java Memory Model:

```text
Atomicity
    |
Visibility
    |
Ordering
    |
Happens-Before
    |
Java Memory Model
```

The JMM defines the rules under which threads interact with shared memory.

Important mechanisms include:

```text
synchronized
volatile
Lock
Atomic*
Thread.start()
Thread.join()
final-field semantics
```

Understanding these mechanisms without understanding the JMM often leads to memorization instead of real understanding.

---

# 45. Relationship to Synchronization

The next section will introduce:

```text
synchronized
```

Now we can understand why it matters.

It provides more than:

```text
"only one thread at a time"
```

It provides a combination of:

```text
Mutual Exclusion
+
Visibility
+
Ordering
```

Therefore:

```text
synchronized
      |
      +---- Mutual exclusion
      |
      +---- Atomicity of protected critical sections
      |
      +---- Visibility
      |
      +---- Ordering
```

---

# 46. Relationship to `volatile`

Similarly:

```text
volatile
    |
    +---- Visibility
    |
    +---- Ordering
    |
    +---- No general mutual exclusion
    |
    +---- No general compound-operation atomicity
```

This mental model will prevent many common interview mistakes.

---

# 47. Relationship to Atomic Classes

Atomic classes:

```text
AtomicInteger
AtomicLong
AtomicBoolean
AtomicReference
```

are useful when you need atomic state transitions without necessarily protecting an entire critical section with a traditional lock.

Conceptually:

```text
Atomic variable
      |
      v
CAS / atomic operations
      |
      v
Atomic state transition
```

But larger invariants may still require locks or other coordination.

---

# 48. Relationship to Concurrent Collections

Consider:

```java
ConcurrentHashMap<String, User> users;
```

The map provides concurrency guarantees for its supported operations.

For example:

```java
users.putIfAbsent(id, user);
```

can provide the desired atomic "insert if absent" behavior.

But:

```java
if (!users.containsKey(id)) {
    users.put(id, user);
}
```

may not provide the same atomicity for the entire sequence.

Therefore:

```text
Concurrent Data Structure
        |
        v
Thread-safe operations
        |
        ≠
Automatically thread-safe algorithm
```

---

# 49. Interview Framework

When asked whether some code is thread-safe, analyze it in this order:

```text
1. What state is shared?

2. Is it mutable?

3. Which threads can access it?

4. What operations are performed?

5. Are any operations compound?

6. Is atomicity required?

7. Is visibility required?

8. Is ordering required?

9. What synchronization establishes those guarantees?

10. What invariant must remain true?

11. Does the synchronization cover the complete invariant?

12. Can the state escape?

13. Is the object safely published?
```

This framework is useful from basic interviews through SDE2/SDE3 system-design discussions.

---

# 50. SDE2/SDE3 Perspective

At senior levels, avoid saying:

> "Use volatile for visibility."

That is only the beginning.

A stronger explanation is:

> "`volatile` establishes visibility and ordering guarantees for accesses to that variable, but it does not provide mutual exclusion or make compound operations atomic. If the operation is a read-modify-write or must maintain an invariant across multiple fields, I would consider an atomic primitive, lock, or another coordination mechanism."

Similarly, avoid:

> "Use synchronized because it is thread-safe."

Instead:

> "`synchronized` provides mutual exclusion for the protected critical section and establishes the necessary happens-before relationship for visibility and ordering. I would choose the lock scope based on the invariant and then evaluate contention and scalability."

This demonstrates actual concurrency understanding.

---

# 51. Deep Mental Model

The complete picture is:

```text
                         CONCURRENT PROGRAM
                                |
                                v
                       Shared Mutable State
                                |
              +-----------------+-----------------+
              |                 |                 |
              v                 v                 v
          Atomicity         Visibility         Ordering
              |                 |                 |
              |                 |                 |
              +-----------------+-----------------+
                                |
                                v
                         Happens-Before
                                |
                                v
                     Java Memory Model
                                |
             +------------------+------------------+
             |                  |                  |
             v                  v                  v
        synchronized        volatile          Atomic*
             |                  |                  |
             v                  v                  v
       Mutual exclusion     Visibility       Atomic operations
       + visibility        + ordering        + memory semantics
             |                  |                  |
             +------------------+------------------+
                                |
                                v
                       Correct concurrency
```

The most important conceptual shift is:

> **Concurrency correctness is not only about "who executes first." It is also about what values threads are allowed to observe and what ordering guarantees exist between operations.**

---

# 52. Key Takeaways

```text
1. Atomicity, visibility, and ordering are three fundamental dimensions
   of concurrent correctness.

2. Atomicity asks whether an operation is indivisible.

3. Visibility asks whether one thread can correctly observe another
   thread's changes.

4. Ordering asks what execution/observation relationships are guaranteed
   between operations.

5. count++ is a compound operation and is not automatically atomic.

6. volatile provides visibility and ordering semantics but does not
   generally provide compound-operation atomicity.

7. synchronized provides mutual exclusion plus important visibility
   and ordering guarantees.

8. AtomicInteger provides atomic operations such as increment and CAS.

9. An atomic operation does not automatically make an entire algorithm
   atomic.

10. Thread-safe collections do not automatically make multi-step
    sequences atomic.

11. Happens-before is a formal relationship in the Java Memory Model.

12. Program order, monitor synchronization, volatile accesses,
    thread start, and thread join are important sources of
    happens-before relationships.

13. Compiler and CPU reordering are constrained by the Java Memory Model.

14. CPU caches are part of the hardware implementation, but visibility
    should be reasoned about using the Java Memory Model rather than
    simplistic cache assumptions.

15. Safe publication is necessary when sharing objects between threads.

16. Correct concurrent design requires reasoning about:
       - atomicity
       - visibility
       - ordering
       - invariants
       - ownership

17. The most important distinction to remember:

       Atomicity  → "Is this operation indivisible?"
       Visibility → "Can another thread see the change?"
       Ordering   → "What must happen before what?"

18. These concepts are the foundation for understanding:
       synchronized
       volatile
       locks
       atomic variables
       concurrent collections
       Java Memory Model
       happens-before
```

---

# 53. Current Learning Progress

```text
02-Concurrency-Fundamentals/
│
├── 01-Concurrency-vs-Parallelism.md
├── 02-Shared-State-and-Mutable-State.md
├── 03-Thread-Safety.md
├── 04-Race-Conditions-and-Critical-Sections.md
└── 05-Atomicity-Visibility-and-Ordering.md  ← Current
```

The **Concurrency Fundamentals** group is now complete.

The next logical group is:

```text
03-Synchronization-and-Locks/
│
├── 01-synchronized-and-Monitors.md          ← Next
├── 02-Intrinsic-Locks-and-Reentrancy.md
├── 03-ReentrantLock.md
├── 04-ReadWriteLock-and-ReentrantReadWriteLock.md
└── 05-StampedLock.md
```

The next file should go deep into **`synchronized`**, including synchronized methods vs blocks, instance vs class monitors, monitor ownership, reentrancy, lock acquisition/release, happens-before, limitations, and common interview traps.

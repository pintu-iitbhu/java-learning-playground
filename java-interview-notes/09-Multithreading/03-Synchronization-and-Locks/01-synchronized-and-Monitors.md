# `synchronized` and Monitors

## 1. Overview

Java provides `synchronized` as a built-in mechanism for controlling access to shared mutable state between multiple threads.

It provides two important guarantees:

1. **Mutual exclusion** — only one thread can execute a synchronized critical section protected by the same monitor at a time.
2. **Memory visibility** — changes made before releasing a monitor become visible to a thread that subsequently acquires the same monitor.

At the JVM level, `synchronized` is implemented using an object's **monitor**.

```text
Thread
   │
   │ acquire monitor
   ▼
┌─────────────────────┐
│ Critical Section    │
│                     │
│ shared state access │
└─────────────────────┘
   │
   │ release monitor
   ▼
Other waiting threads
```

---

## 2. Why Do We Need `synchronized`?

Consider a shared counter:

```java
class Counter {

    private int count;

    void increment() {
        count++;
    }

    int getCount() {
        return count;
    }
}
```

If multiple threads execute:

```java
counter.increment();
```

concurrently, the result may be incorrect.

The reason is that:

```java
count++;
```

is a read-modify-write operation.

Conceptually:

```text
1. Read count
2. Add 1
3. Write count
```

Two threads can interleave these operations:

```text
Thread A                Thread B

Read count = 10
                         Read count = 10
Add 1
                         Add 1
Write 11
                         Write 11
```

Expected:

```text
12
```

Actual:

```text
11
```

This is a **race condition**.

---

## 3. Basic Syntax

### 3.1 Synchronized Method

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

For an instance method, the lock is associated with the current object:

```java
this
```

Conceptually:

```java
public synchronized void increment() {
    count++;
}
```

is similar to:

```java
public void increment() {
    synchronized (this) {
        count++;
    }
}
```

The compiler/JVM handles the monitor acquisition and release.

---

### 3.2 Synchronized Block

Instead of synchronizing the entire method:

```java
public synchronized void process() {
    // large amount of work
}
```

we can synchronize only the critical section:

```java
public void process() {

    // non-critical work

    synchronized (this) {
        // critical section
    }

    // more non-critical work
}
```

This can reduce the amount of code that executes while holding the lock.

---

## 4. What Is a Monitor?

A **monitor** is a synchronization mechanism associated with an object.

Every Java object can be used as a monitor.

For example:

```java
Object lock = new Object();

synchronized (lock) {
    // protected code
}
```

Here:

```text
lock object
     │
     ▼
  Monitor
     │
     ├── Ownership
     ├── Mutual exclusion
     └── Waiting/notification mechanism
```

A thread must acquire the object's monitor before entering a synchronized region protected by that object.

---

## 5. Monitor Ownership

At any particular time, only one thread can own a monitor.

Example:

```java
synchronized (lock) {
    // Thread A owns lock
}
```

While Thread A owns the monitor:

```text
Thread A
   │
   ▼
[ MONITOR ]
   │
   ├── executes critical section
   │
   └── releases monitor
```

Another thread attempting to acquire the same monitor must wait.

```text
Thread A ───────► Monitor ───────► Critical Section
                                     
Thread B ───────► BLOCKED
Thread C ───────► BLOCKED
```

Once Thread A exits the synchronized block, the monitor is released.

---

## 6. Instance Method Synchronization

Consider:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }
}
```

The monitor is associated with:

```java
this
```

Therefore:

```java
counter.increment();
```

is effectively protected by:

```java
synchronized (counter) {
    // increment()
}
```

### Important

Two synchronized instance methods on the **same object** use the same monitor.

```java
class Example {

    synchronized void methodA() {
    }

    synchronized void methodB() {
    }
}
```

Conceptually:

```java
synchronized (this) {
    methodA();
}

synchronized (this) {
    methodB();
}
```

Therefore, two threads cannot execute `methodA()` and `methodB()` simultaneously on the same object.

---

## 7. Static Synchronized Methods

Consider:

```java
class Counter {

    private static int count;

    public static synchronized void increment() {
        count++;
    }
}
```

A static synchronized method does **not** lock `this`.

It locks the `Class` object.

Conceptually:

```java
synchronized (Counter.class) {
    count++;
}
```

Therefore:

```text
Instance synchronized method
        ↓
        this

Static synchronized method
        ↓
        ClassName.class
```

---

## 8. Instance Lock vs Class Lock

Consider:

```java
class Example {

    synchronized void instanceMethod() {
    }

    static synchronized void staticMethod() {
    }
}
```

They use different monitors:

```text
instanceMethod()
      ↓
this
      ↓
Instance Monitor


staticMethod()
      ↓
Example.class
      ↓
Class Monitor
```

Therefore, these two methods do not block each other merely because both are synchronized.

---

## 9. Synchronized Block with `this`

```java
class Counter {

    private int count;

    void increment() {
        synchronized (this) {
            count++;
        }
    }
}
```

This uses the same monitor as:

```java
synchronized void increment() {
    count++;
}
```

Both are locking:

```java
this
```

---

## 10. Synchronized Block with a Dedicated Lock

A better approach in many cases is to use a private lock object:

```java
class Counter {

    private int count;

    private final Object lock = new Object();

    void increment() {
        synchronized (lock) {
            count++;
        }
    }
}
```

This gives the class control over the lock.

### Why use a private lock?

Avoid exposing the synchronization object:

```java
synchronized (this)
```

because external code could also synchronize on the same object:

```java
synchronized (counter) {
    // external code
}
```

This can create unexpected lock contention.

With:

```java
private final Object lock = new Object();
```

external code cannot directly access the lock.

---

## 11. The Critical Section

A **critical section** is a section of code that accesses shared state and must not be executed concurrently by conflicting threads.

Example:

```java
synchronized (lock) {
    balance -= amount;
}
```

The synchronized block protects the critical operation.

Good:

```java
void withdraw(int amount) {

    validate(amount);

    synchronized (lock) {
        balance -= amount;
    }

    sendNotification();
}
```

Avoid unnecessarily large critical sections:

```java
synchronized (lock) {

    validate(amount);

    databaseCall();

    networkCall();

    sendNotification();

    balance -= amount;
}
```

The second approach keeps the monitor held while potentially slow operations execute.

---

## 12. Mutual Exclusion

The primary purpose of synchronization is **mutual exclusion**.

Suppose:

```java
synchronized (lock) {
    count++;
}
```

Only one thread can execute this critical section at a time for the same `lock`.

```text
              ┌───────────────┐
Thread A ────►│               │
              │    Monitor    │
Thread B ────►│               │
              │               │
Thread C ────►│               │
              └───────────────┘
                    │
                    ▼
             One owner at a time
```

---

## 13. Memory Visibility

`synchronized` provides more than mutual exclusion.

It also establishes a memory-ordering relationship.

When a thread releases a monitor:

```java
synchronized (lock) {
    value = 42;
}
```

and another thread subsequently acquires the same monitor:

```java
synchronized (lock) {
    System.out.println(value);
}
```

the second thread is guaranteed to observe the relevant changes made before the first thread released the monitor.

Conceptually:

```text
Thread A

write value = 42
       │
       ▼
release monitor
       │
       │ happens-before
       ▼
acquire monitor
       │
       ▼
Thread B

read value
```

This is one of the fundamental guarantees of the **Java Memory Model**.

---

## 14. Reentrancy

Java's intrinsic monitors are **reentrant**.

This means a thread that already owns a monitor can acquire the same monitor again.

Example:

```java
class Example {

    synchronized void methodA() {
        methodB();
    }

    synchronized void methodB() {
        System.out.println("Hello");
    }
}
```

When the thread calls:

```java
methodA();
```

it acquires the monitor.

Then:

```java
methodA()
    ↓
methodB()
```

`methodB()` attempts to acquire the same monitor.

Because the same thread already owns it, the acquisition succeeds.

Conceptually:

```text
Thread A
   │
   ├── acquire monitor
   │
   ├── methodA()
   │
   ├── acquire same monitor again
   │
   ├── methodB()
   │
   ├── release
   │
   └── release
```

The monitor maintains a reentrancy count conceptually:

```text
Acquire → count = 1
Acquire → count = 2
Release → count = 1
Release → count = 0
```

The monitor is fully released only when the corresponding acquisitions have been released.

---

## 15. What Happens When a Thread Cannot Acquire the Monitor?

Suppose:

```java
synchronized (lock) {
    // long-running operation
}
```

is currently executing by Thread A.

Thread B attempts:

```java
synchronized (lock) {
    // ...
}
```

Thread B cannot acquire the monitor.

It enters the:

```text
BLOCKED
```

state while waiting to acquire the monitor.

```text
Thread A
   │
   ▼
 owns monitor
   │
   ▼
 executes critical section


Thread B
   │
   ▼
 tries monitor
   │
   ▼
 BLOCKED
```

Once the monitor becomes available, a waiting thread may acquire it.

---

## 16. `synchronized` and `wait()`

Monitors are also connected to the `wait()` / `notify()` / `notifyAll()` mechanism.

Example:

```java
synchronized (lock) {

    while (!condition) {
        lock.wait();
    }

    // continue
}
```

When a thread calls:

```java
lock.wait();
```

it:

1. Must own the monitor.
2. Releases the monitor.
3. Enters the object's wait set.
4. Waits until it is notified/interrupted or otherwise awakened.
5. Reacquires the monitor before continuing.

Conceptually:

```text
Thread A
   │
   │ owns monitor
   ▼
 wait()
   │
   ├── release monitor
   │
   ▼
 WAITING
   │
   │ notification
   ▼
attempt to reacquire monitor
   │
   ▼
continue execution
```

This is why `wait()` is fundamentally different from `sleep()`.

---

## 17. `synchronized` vs `volatile`

These solve different problems.

| Feature                    | `synchronized` | `volatile`                 |
| -------------------------- | -------------- | -------------------------- |
| Mutual exclusion           | Yes            | No                         |
| Visibility                 | Yes            | Yes                        |
| Atomic compound operations | Yes            | No                         |
| Locking                    | Yes            | No                         |
| Suitable for `count++`     | Yes            | No                         |
| Blocking                   | Can block      | Does not acquire a monitor |
| Reentrancy                 | Yes            | Not applicable             |

Example:

```java
volatile boolean running;
```

is suitable for a visibility flag.

But:

```java
volatile int count;

count++;
```

is still not an atomic increment.

---

## 18. `synchronized` vs `ReentrantLock`

| Feature                        | `synchronized` | `ReentrantLock` |
| ------------------------------ | -------------- | --------------- |
| Built into language            | Yes            | No              |
| Explicit lock/unlock           | No             | Yes             |
| Reentrant                      | Yes            | Yes             |
| `tryLock()`                    | No             | Yes             |
| Interruptible lock acquisition | Limited        | Yes             |
| Fairness option                | No direct API  | Yes             |
| Condition variables            | `wait/notify`  | `Condition`     |
| Automatic release              | Yes            | No              |
| Ease of use                    | Simpler        | More flexible   |

Use `synchronized` when simple mutual exclusion is sufficient.

Use `ReentrantLock` when you need features such as:

```java
tryLock()
lockInterruptibly()
fairness
multiple Condition objects
```

---

## 19. Common Mistakes

### Mistake 1: Synchronizing different objects

This does not protect the same shared state:

```java
synchronized (new Object()) {
    count++;
}
```

Every invocation creates a different lock.

---

### Mistake 2: Locking different instances

```java
Counter c1 = new Counter();
Counter c2 = new Counter();
```

If instance methods synchronize on `this`, these are different monitors:

```text
c1 → Monitor A
c2 → Monitor B
```

Therefore, synchronization on `c1` does not protect operations synchronized on `c2`.

---

### Mistake 3: Synchronizing on public objects

Avoid:

```java
synchronized (somePublicObject) {
}
```

External code may also synchronize on that object.

Prefer:

```java
private final Object lock = new Object();
```

---

### Mistake 4: Holding locks during slow operations

Avoid:

```java
synchronized (lock) {
    databaseCall();
}
```

when possible.

Slow I/O while holding a lock can increase contention and reduce throughput.

---

### Mistake 5: Assuming `volatile` replaces synchronization

This is incorrect:

```java
volatile int count;

count++;
```

`volatile` provides visibility, but `count++` is still a compound operation.

---

### Mistake 6: Calling `wait()` without owning the monitor

Incorrect:

```java
lock.wait();
```

unless the thread owns the monitor associated with `lock`.

Correct:

```java
synchronized (lock) {
    lock.wait();
}
```

Otherwise:

```text
IllegalMonitorStateException
```

can occur.

---

## 20. Performance Considerations

Synchronization introduces coordination between threads.

Potential costs include:

* lock contention
* blocking
* context switching
* reduced parallelism
* cache effects
* increased latency
* thread scheduling overhead

However, do not assume that `synchronized` is inherently slow.

Modern JVMs have optimized synchronization significantly.

The correct approach is:

```text
Correctness
    ↓
Measure
    ↓
Identify contention
    ↓
Optimize if necessary
```

Do not replace synchronization with complicated lock-free code without evidence that synchronization is actually a bottleneck.

---

## 21. When Should You Use `synchronized`?

Use `synchronized` when:

* multiple threads access shared mutable state
* operations must be mutually exclusive
* a simple locking mechanism is sufficient
* you need both mutual exclusion and memory visibility
* you want automatic lock release

Example:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

---

## 22. When Should You Avoid `synchronized`?

Avoid unnecessary synchronization when:

* state is immutable
* state is thread-local
* the object is completely confined to one thread
* synchronization protects data that is not actually shared
* the critical section is unnecessarily large

Prefer designs that reduce shared mutable state.

For example:

```text
Immutable data
      ↓
Less shared state
      ↓
Less synchronization
      ↓
Simpler concurrency
```

---

## 23. Real-World Example

Consider an inventory system:

```java
class Inventory {

    private int stock;

    public synchronized boolean purchase(int quantity) {

        if (stock < quantity) {
            return false;
        }

        stock -= quantity;
        return true;
    }
}
```

Without synchronization:

```text
Initial stock = 10

Thread A → purchase(7)
Thread B → purchase(7)
```

Both threads could observe:

```text
stock = 10
```

and both may proceed.

Result:

```text
stock = -4
```

With synchronization:

```text
Thread A
   ↓
acquire monitor
   ↓
check stock
   ↓
stock = 3
   ↓
release monitor

Thread B
   ↓
acquire monitor
   ↓
check stock
   ↓
purchase rejected
```

The invariant is preserved:

```text
stock >= 0
```

---

## 24. Important Mental Model

Think of `synchronized` as:

```text
                    synchronized
                         │
            ┌────────────┴────────────┐
            ↓                         ↓
      Mutual Exclusion          Memory Visibility
            │                         │
            ↓                         ↓
      One thread at a time       Changes become
      in critical section        visible through
                                 monitor handoff
            └────────────┬────────────┘
                         ↓
                  Thread Safety
```

And at the object level:

```text
Java Object
     │
     └── Monitor
           │
           ├── Owner
           ├── Mutual exclusion
           ├── Reentrancy
           └── Wait Set
```

---

## 25. Interview Questions

### Beginner

1. What is `synchronized` in Java?
2. Why do we need synchronization?
3. What is a synchronized method?
4. What is a synchronized block?
5. What object does an instance synchronized method lock?
6. What object does a static synchronized method lock?
7. Can two threads execute a synchronized method simultaneously?
8. What happens when a thread tries to acquire an already-held monitor?

### Intermediate

1. What is a monitor?
2. What is the difference between a monitor and a lock?
3. Is `synchronized` reentrant?
4. Why is `count++` not thread-safe?
5. Does `synchronized` provide memory visibility?
6. What is the difference between `synchronized(this)` and a private lock object?
7. Why should you avoid synchronizing on public objects?
8. What is the difference between `synchronized` and `volatile`?
9. What happens to a thread that cannot acquire a monitor?
10. How does `wait()` interact with a monitor?

### Advanced / SDE2

1. Explain the memory guarantees provided by entering and exiting a monitor.
2. Why are intrinsic locks reentrant?
3. What is the relationship between `synchronized`, monitors, and the Java Memory Model?
4. How do synchronized instance and static methods differ internally?
5. Why might a synchronized block be preferable to a synchronized method?
6. What happens when multiple threads contend for the same monitor?
7. How would you reduce lock contention in a high-throughput service?
8. When would you choose `ReentrantLock` over `synchronized`?
9. Can `synchronized` cause deadlock?
10. How would you diagnose monitor contention in production?

### Advanced / SDE3

1. Explain monitor acquisition and release in terms of the Java Memory Model.
2. How does JVM synchronization interact with CPU memory ordering?
3. What are the performance implications of monitor contention?
4. How would you design a highly concurrent component while minimizing synchronization?
5. When is lock-free programming preferable to monitor-based synchronization?
6. How would you identify whether synchronization is actually the bottleneck?
7. How do object identity and lock identity affect correctness?
8. How does synchronization interact with safe publication?
9. How would you reason about nested synchronized blocks and deadlock?
10. How would you redesign a heavily contended synchronized data structure?

---

## 26. Common Interview Traps

### Trap 1

> "`synchronized` only provides mutual exclusion."

**Incorrect.**

It also provides important **memory visibility and ordering guarantees** through monitor acquire/release semantics.

---

### Trap 2

> "`volatile` makes operations atomic."

**Incorrect.**

It provides visibility and ordering guarantees for volatile accesses, but does not make arbitrary compound operations atomic.

---

### Trap 3

> "All synchronized methods on a class use the same lock."

**Incorrect.**

Instance synchronized methods use the instance monitor:

```java
this
```

Static synchronized methods use the class monitor:

```java
ClassName.class
```

---

### Trap 4

> "A synchronized block always locks the object containing the block."

**Incorrect.**

It locks the expression specified inside:

```java
synchronized (lock) {
}
```

The lock is `lock`.

---

### Trap 5

> "If a thread calls `wait()`, it keeps the lock."

**Incorrect.**

`wait()` releases the associated monitor while the thread waits and reacquires it before returning from `wait()`.

---

## 27. Key Takeaways

```text
1. synchronized provides mutual exclusion.
2. synchronized also provides memory visibility guarantees.
3. Every synchronized region is associated with a monitor.
4. Instance synchronized methods lock this.
5. Static synchronized methods lock ClassName.class.
6. synchronized blocks can use any object as a monitor.
7. Intrinsic monitors are reentrant.
8. Threads unable to acquire a monitor can enter BLOCKED state.
9. wait() releases the monitor while waiting.
10. volatile does not replace synchronized for compound operations.
11. Private lock objects can prevent accidental external locking.
12. Keep critical sections small when practical.
13. Avoid holding locks during slow I/O operations.
14. Synchronization is primarily about correctness; optimize contention based on measurement.
```

---

## 28. Related Topics

This topic connects directly to:

```text
Thread Safety
      ↓
Race Conditions
      ↓
synchronized
      ↓
Monitors
      ↓
wait / notify
      ↓
ReentrantLock
      ↓
Java Memory Model
      ↓
Happens-Before
      ↓
Deadlocks
      ↓
Lock Contention
```

Recommended next topic:

```text
03-Synchronization-and-Locks/
└── 02-Intrinsic-Locks-and-Reentrancy.md
```

This should go deeper into **what an intrinsic lock actually is, monitor ownership, reentrancy, lock identity, nested synchronization, and how it differs conceptually from `ReentrantLock`**.

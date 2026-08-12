# Intrinsic Locks and Reentrancy

> An **intrinsic lock** is the built-in locking mechanism associated with every Java object. The `synchronized` keyword uses these intrinsic locks to provide mutual exclusion and memory-visibility guarantees. Intrinsic locks are **reentrant**, meaning a thread that already owns a lock can acquire the same lock again.

---

# 1. What Is an Intrinsic Lock?

Every Java object can conceptually be associated with an intrinsic lock.

For example:

```java
Object lock = new Object();
```

The object can be used as a synchronization lock:

```java
synchronized (lock) {
    // critical section
}
```

The lock is called **intrinsic** because it is built into the Java object model and language-level synchronization mechanism.

You don't explicitly create or destroy the lock.

Java manages it as part of the object's synchronization semantics.

---

# 2. Intrinsic Lock and `synchronized`

The relationship is:

```text
Java Object
     │
     ↓
Intrinsic Lock
     │
     ↓
synchronized
     │
     ↓
Mutual Exclusion
+
Memory Visibility
```

For example:

```java
synchronized (lock) {
    updateSharedState();
}
```

means:

```text
Acquire lock
      ↓
Execute critical section
      ↓
Release lock
```

Only one thread can own that particular intrinsic lock at a time.

---

# 3. Every Object Can Act as a Lock

Consider:

```java
Object lock1 = new Object();
Object lock2 = new Object();
```

These are two different lock objects:

```text
lock1 → Intrinsic Lock #1

lock2 → Intrinsic Lock #2
```

Therefore:

```java
synchronized (lock1) {
    // protected by lock1
}
```

and:

```java
synchronized (lock2) {
    // protected by lock2
}
```

use different locks.

Threads can execute those sections concurrently.

---

# 4. Lock Identity Matters

Synchronization is based on **object identity**, not merely the object's contents.

Consider:

```java
String a = new String("lock");
String b = new String("lock");
```

Although:

```java
a.equals(b)
```

is `true`, they are different objects.

Therefore:

```java
synchronized (a) {
}
```

and:

```java
synchronized (b) {
}
```

use different intrinsic locks.

Conceptually:

```text
a ──→ Object A ──→ Lock A

b ──→ Object B ──→ Lock B
```

This is why choosing the correct lock object is critical.

---

# 5. Instance Synchronized Methods

Consider:

```java
class Counter {

    public synchronized void increment() {
        // ...
    }
}
```

An instance synchronized method uses the monitor associated with the current object.

Conceptually:

```java
public synchronized void increment() {
    // ...
}
```

is equivalent to:

```java
public void increment() {
    synchronized (this) {
        // ...
    }
}
```

So:

```java
Counter counter = new Counter();
```

means the synchronized method uses:

```text
counter
   ↓
intrinsic lock
```

---

# 6. Static Synchronized Methods

Consider:

```java
class Counter {

    public static synchronized void increment() {
        // ...
    }
}
```

A static synchronized method uses the monitor associated with the `Class` object.

Conceptually:

```java
public static synchronized void increment() {
}
```

is equivalent to:

```java
public static void increment() {

    synchronized (Counter.class) {
        // ...
    }
}
```

Therefore:

```text
Counter.class
      ↓
Intrinsic lock
      ↓
static synchronized methods
```

---

# 7. Instance Lock vs Class Lock

This distinction is extremely important.

```java
class Example {

    public synchronized void instanceMethod() {
    }

    public static synchronized void staticMethod() {
    }
}
```

The locks are:

```text
instanceMethod()
      ↓
this
      ↓
instance lock


staticMethod()
      ↓
Example.class
      ↓
class lock
```

Therefore, these two methods do not automatically block each other.

---

# 8. Multiple Objects Mean Multiple Locks

Consider:

```java
class Counter {

    public synchronized void increment() {
        // ...
    }
}
```

Then:

```java
Counter c1 = new Counter();
Counter c2 = new Counter();
```

There are two separate intrinsic locks:

```text
c1 → Lock 1

c2 → Lock 2
```

Therefore:

```java
Thread A:
c1.increment();

Thread B:
c2.increment();
```

can execute concurrently.

But:

```java
Thread A:
c1.increment();

Thread B:
c1.increment();
```

cannot execute the synchronized sections simultaneously.

---

# 9. Lock Ownership

An intrinsic lock has an owner.

Conceptually:

```text
                 Monitor
                    │
             ┌──────┴──────┐
             │             │
          Owner        Waiting Threads
          Thread A       Thread B
                         Thread C
```

When Thread A successfully enters:

```java
synchronized (lock) {
    // ...
}
```

Thread A becomes the owner of that monitor.

Another thread attempting to acquire the same monitor must wait until it becomes available.

---

# 10. Only the Owner Can Release the Lock

A fundamental property of monitor-based synchronization is that the thread that owns the monitor must be the one that exits the synchronized region and releases it.

For example:

```java
synchronized (lock) {
    // Thread A owns lock
}
```

When Thread A exits the synchronized block, the lock is released.

A different thread cannot simply release Thread A's intrinsic lock.

This ownership concept is important when comparing intrinsic locks with other synchronization mechanisms.

---

# 11. Reentrancy

Intrinsic locks are **reentrant**.

Reentrancy means:

> A thread that already owns a lock can acquire that same lock again without blocking itself.

Example:

```java
class Example {

    public synchronized void outer() {
        inner();
    }

    public synchronized void inner() {
        // ...
    }
}
```

Suppose Thread A calls:

```java
example.outer();
```

It acquires the object's intrinsic lock.

Then:

```text
Thread A
   ↓
outer()
   ↓
owns monitor
   ↓
inner()
   ↓
same monitor
```

Because Thread A already owns the monitor, it can enter `inner()`.

---

# 12. Why Reentrancy Is Necessary

Without reentrancy, the following would deadlock itself:

```java
class Example {

    public synchronized void outer() {
        inner();
    }

    public synchronized void inner() {
        // ...
    }
}
```

The execution would theoretically be:

```text
Thread A
   │
   ↓
Acquire lock
   │
   ↓
outer()
   │
   ↓
inner()
   │
   ↓
Try to acquire same lock
   │
   ↓
BLOCK
```

Thread A would be waiting for a lock that Thread A itself owns.

Java avoids this by making intrinsic monitors reentrant.

---

# 13. Reentrancy Count

Conceptually, a monitor can maintain a recursion/reentrancy count.

For example:

```java
public synchronized void outer() {
    inner();
}

public synchronized void inner() {
}
```

Execution can be thought of as:

```text
outer()
  ↓
acquire monitor
count = 1

inner()
  ↓
re-enter monitor
count = 2

return from inner()
  ↓
count = 1

return from outer()
  ↓
count = 0
  ↓
monitor released
```

This is a conceptual model rather than a promise about the exact JVM implementation details.

---

# 14. Reentrant Nested Synchronization

Reentrancy also applies to synchronized blocks.

```java
Object lock = new Object();

synchronized (lock) {

    synchronized (lock) {
        // allowed
    }
}
```

The same thread can acquire `lock` multiple times.

Conceptually:

```text
Thread A
   │
   ├── acquire lock → count 1
   │
   ├── acquire lock → count 2
   │
   ├── exit          → count 1
   │
   └── exit          → count 0
                       ↓
                    released
```

---

# 15. Reentrancy Is Per Thread

Suppose:

```java
synchronized (lock) {
    // Thread A owns lock
}
```

Thread A can re-enter it.

Thread B cannot.

```text
Thread A
    ↓
owns lock
    ↓
can re-enter

Thread B
    ↓
tries to acquire
    ↓
must wait
```

Therefore, reentrancy does not mean:

> Multiple threads can enter the lock.

It means:

> The **same owning thread** can enter the lock repeatedly.

---

# 16. Synchronized Method Calling Synchronized Method

Example:

```java
class BankAccount {

    public synchronized void transfer() {
        validate();
        updateBalance();
    }

    private synchronized void validate() {
        // ...
    }

    private synchronized void updateBalance() {
        // ...
    }
}
```

If `transfer()` is called:

```text
Thread A
   ↓
transfer()
   ↓
acquire account monitor
   ↓
validate()
   ↓
re-enter same monitor
   ↓
updateBalance()
   ↓
re-enter same monitor
```

This works because the monitor is reentrant.

---

# 17. Reentrancy and `this`

Consider:

```java
class Example {

    public synchronized void methodA() {
        methodB();
    }

    public synchronized void methodB() {
    }
}
```

Both methods use:

```java
this
```

as the monitor.

Therefore:

```text
methodA()
    ↓
this monitor

methodB()
    ↓
same this monitor
```

The same thread can re-enter it.

---

# 18. Reentrancy With Explicit `synchronized`

The same concept applies here:

```java
class Example {

    private final Object lock = new Object();

    void methodA() {

        synchronized (lock) {
            methodB();
        }
    }

    void methodB() {

        synchronized (lock) {
            // ...
        }
    }
}
```

`methodA()` and `methodB()` use the same lock.

Because the same thread owns `lock`, it can acquire it again.

---

# 19. Reentrancy Does Not Mean Lock-Free

A reentrant lock is still a lock.

For example:

```text
Thread A → owns lock

Thread B → waits
Thread C → waits
Thread D → waits
```

Reentrancy only affects the owner.

```text
Same owner:
    acquire again → allowed

Different thread:
    acquire → waits
```

---

# 20. Intrinsic Lock and Critical Section

Consider:

```java
synchronized (lock) {
    updateSharedState();
}
```

The relationship is:

```text
lock
 ↓
intrinsic monitor
 ↓
exclusive ownership
 ↓
critical section
```

The critical section is protected only for threads that use the same lock.

---

# 21. Same Data Does Not Automatically Mean Same Lock

This is incorrect:

```java
synchronized (lockA) {
    sharedState++;
}
```

and:

```java
synchronized (lockB) {
    sharedState++;
}
```

if:

```java
lockA != lockB
```

The shared state is not mutually protected.

Conceptually:

```text
Thread A → Lock A → sharedState

Thread B → Lock B → sharedState
```

Both threads can execute simultaneously.

The lock protects the **critical section**, not the variable by itself.

---

# 22. Lock-Based Ownership Model

A useful mental model is:

```text
                    OBJECT
                      │
                      ↓
               Intrinsic Lock
                      │
              ┌───────┴────────┐
              ↓                ↓
          Owner             Contenders
        Thread A          Thread B / C
              │
              ↓
        Critical Section
```

Only the owner enters the protected region.

---

# 23. Lock Contention

Suppose:

```java
synchronized (lock) {
    expensiveOperation();
}
```

and many threads execute it:

```text
Thread 1 ──┐
Thread 2 ──┤
Thread 3 ──┤
Thread 4 ──┼──→ same lock
Thread 5 ──┘
```

Only one thread can own the monitor.

The others contend for it.

High contention can result in:

* waiting
* reduced throughput
* increased latency
* reduced parallelism
* scheduling overhead

This becomes especially important when designing high-throughput systems.

---

# 24. Lock Granularity

Suppose a class has two independent pieces of state:

```java
class System {

    private int counterA;
    private int counterB;
}
```

Using one lock:

```java
synchronized (lock) {
    counterA++;
}
```

and:

```java
synchronized (lock) {
    counterB++;
}
```

means operations on A and B contend with each other.

Potentially, separate locks can increase concurrency:

```java
private final Object lockA = new Object();
private final Object lockB = new Object();
```

Then:

```text
counterA → lockA
counterB → lockB
```

But finer-grained locking increases complexity and can make deadlocks easier to introduce.

The correct goal is not:

> Use as many locks as possible.

It is:

> Choose lock granularity that provides correctness with acceptable contention and complexity.

---

# 25. Lock Scope

Compare:

```java
synchronized (lock) {
    performNetworkCall();
    updateState();
}
```

with:

```java
performNetworkCall();

synchronized (lock) {
    updateState();
}
```

The second version generally holds the lock for less time.

Holding a lock during:

* network calls
* database queries
* file I/O
* long computations
* external service calls

can unnecessarily increase contention.

However, moving operations outside the lock must not violate correctness.

---

# 26. Intrinsic Locks and `wait()`

Intrinsic monitors also support coordination through:

```java
wait()
notify()
notifyAll()
```

Example:

```java
synchronized (lock) {
    while (!condition) {
        lock.wait();
    }

    // continue
}
```

The thread must own the monitor before calling `wait()`.

Calling:

```java
lock.wait();
```

without owning the monitor results in:

```text
IllegalMonitorStateException
```

---

# 27. `wait()` Releases the Intrinsic Lock

This is critical.

Consider:

```java
synchronized (lock) {
    lock.wait();
}
```

The sequence is:

```text
Thread A
   ↓
acquire monitor
   ↓
wait()
   ↓
release monitor
   ↓
WAITING
```

This allows another thread to acquire the same monitor.

By contrast:

```java
Thread.sleep(...)
```

does not release monitors owned by the sleeping thread.

---

# 28. Monitor Entry and Wait Set

Conceptually, an object's monitor can be thought of as having:

```text
┌──────────────────────────────┐
│          Monitor             │
│                              │
│ Owner                        │
│   Thread A                   │
│                              │
│ Threads attempting entry     │
│   Thread B                   │
│   Thread C                   │
│                              │
│ Wait Set                     │
│   Thread D                   │
│   Thread E                   │
└──────────────────────────────┘
```

These are conceptually different groups.

### Entry contention

Threads trying to acquire the monitor.

### Wait set

Threads that called `wait()` and released the monitor.

---

# 29. `notify()` Does Not Release the Lock

Consider:

```java
synchronized (lock) {
    lock.notify();
    // more work
}
```

Calling `notify()` does not immediately release the monitor.

The current thread continues to own it until it exits the synchronized region.

Conceptually:

```text
Thread A
   │
   ├── owns monitor
   │
   ├── notify()
   │
   ├── continues execution
   │
   └── exits synchronized block
           ↓
       monitor released
```

Only then can another thread acquire it.

---

# 30. Intrinsic Locks and Deadlocks

Intrinsic locks can participate in deadlocks.

Example:

```java
Object lockA = new Object();
Object lockB = new Object();
```

Thread A:

```java
synchronized (lockA) {

    synchronized (lockB) {
        // ...
    }
}
```

Thread B:

```java
synchronized (lockB) {

    synchronized (lockA) {
        // ...
    }
}
```

Possible state:

```text
Thread A owns lockA
Thread B owns lockB

Thread A waits for lockB
Thread B waits for lockA
```

Result:

```text
DEADLOCK
```

---

# 31. Preventing Lock-Order Deadlocks

Use a consistent lock acquisition order.

For example:

```text
Always acquire:

lockA
  ↓
lockB
```

Then every thread follows:

```java
synchronized (lockA) {
    synchronized (lockB) {
        // ...
    }
}
```

Never allow another path to acquire:

```text
lockB
  ↓
lockA
```

A globally consistent lock ordering strategy greatly reduces this class of deadlock.

---

# 32. Lock Object Design

Good:

```java
private final Object lock = new Object();
```

Potentially problematic:

```java
public final Object lock = new Object();
```

because external code can synchronize on it.

Also avoid locking on objects whose identity may be controlled or exposed externally.

Examples requiring caution:

```java
synchronized (this)
synchronized (publicObject)
synchronized (internedString)
synchronized (classObject)
```

These aren't inherently wrong, but you should understand who else can acquire those monitors.

---

# 33. Why Synchronizing on Strings Can Be Dangerous

Consider:

```java
synchronized ("LOCK") {
    // ...
}
```

String literals can be interned and shared.

Another unrelated part of the application may synchronize on the same interned string.

That can create unexpected lock coupling.

Prefer:

```java
private final Object lock = new Object();
```

when you need a private lock.

---

# 34. Why Synchronizing on `this` Requires Care

This is valid:

```java
public synchronized void process() {
}
```

But the monitor is publicly reachable through the object.

External code can do:

```java
synchronized (object) {
    // ...
}
```

This means your class's synchronization policy can be affected by external code.

For encapsulated locking:

```java
private final Object lock = new Object();
```

is often preferable.

---

# 35. JVM Internals — Conceptual View

At the JVM level, synchronization is represented through JVM monitor mechanisms.

The `synchronized` keyword is not simply a library method call.

For a synchronized method, the method metadata indicates synchronization.

For a synchronized block, Java bytecode uses monitor operations conceptually equivalent to:

```text
monitorenter
monitorexit
```

Conceptually:

```java
synchronized (lock) {
    criticalSection();
}
```

corresponds roughly to:

```text
load lock
   ↓
monitorenter
   ↓
criticalSection
   ↓
monitorexit
```

The JVM must ensure that the monitor is released correctly even when an exception occurs.

---

# 36. Why `monitorexit` Must Be Guaranteed

Consider:

```java
synchronized (lock) {
    riskyOperation();
}
```

If:

```java
riskyOperation();
```

throws an exception, the monitor must still be released.

Otherwise:

```text
Thread A
   ↓
owns lock
   ↓
exception
   ↓
lock never released
   ↓
other threads blocked forever
```

The JVM's synchronization semantics ensure monitor exit on leaving the synchronized region, including exceptional control flow.

---

# 37. Object Header and Lock Implementation

The exact implementation of intrinsic locking is JVM-specific.

Historically, HotSpot used object-header mechanisms and different lock states/optimizations to make uncontended synchronization efficient.

Modern HotSpot implementations have evolved over time, so avoid treating older concepts such as:

```text
biased locking
thin lock
fat lock
```

as universal or current implementation guarantees.

For interview purposes, the important distinction is:

```text
Java language semantics
        ↓
JVM synchronization implementation
        ↓
Object / monitor machinery
```

The Java specification defines the behavior; the JVM is free to optimize how that behavior is implemented.

---

# 38. Uncontended vs Contended Locks

There is an important performance difference between:

```text
Uncontended lock
```

and:

```text
Contended lock
```

### Uncontended

One thread repeatedly acquires the lock.

```text
Thread A
   ↓
lock
   ↓
work
   ↓
unlock
```

No competition exists.

### Contended

Many threads compete:

```text
Thread A ──┐
Thread B ──┤
Thread C ──┼──→ same monitor
Thread D ──┘
```

Contention can become a significant scalability bottleneck.

---

# 39. Intrinsic Locks vs Atomic Variables

Suppose you need a simple counter.

Option 1:

```java
private int count;

public synchronized void increment() {
    count++;
}
```

Option 2:

```java
private final AtomicInteger count = new AtomicInteger();

public void increment() {
    count.incrementAndGet();
}
```

Neither is universally better.

The correct choice depends on the operation and surrounding state.

Use synchronization when you need to protect a larger invariant:

```text
balance
+
transaction state
+
account status
```

Atomic variables are often useful for isolated atomic state transitions.

---

# 40. Intrinsic Locks vs `ReentrantLock`

Intrinsic lock:

```java
synchronized (lock) {
    // ...
}
```

Advantages:

* simple
* automatic release
* less error-prone
* language-level support
* reentrant

`ReentrantLock`:

```java
lock.lock();

try {
    // ...
} finally {
    lock.unlock();
}
```

Advantages include:

* `tryLock()`
* interruptible acquisition
* optional fairness
* multiple `Condition` instances
* more explicit control

Use explicit locking when those additional capabilities solve a real requirement.

---

# 41. Key Mental Model

Remember:

```text
                 Java Object
                      │
                      ↓
              Intrinsic Lock
                      │
                      ↓
                  Monitor
                      │
            ┌─────────┴─────────┐
            ↓                   ↓
         Owner              Contenders
            │
            ↓
      Critical Section
```

And:

```text
Same thread
    ↓
Already owns monitor
    ↓
Can acquire again
    ↓
REENTRANCY
```

While:

```text
Different thread
    ↓
Attempts same monitor
    ↓
Must wait
```

---

# 42. Important Distinctions

| Concept          | Meaning                                                                |
| ---------------- | ---------------------------------------------------------------------- |
| Intrinsic lock   | Built-in lock associated with an object                                |
| Monitor          | JVM/language-level synchronization mechanism associated with an object |
| `synchronized`   | Java mechanism for entering monitor-protected regions                  |
| Lock ownership   | Thread currently owning a monitor                                      |
| Reentrancy       | Owner can acquire same monitor again                                   |
| Contention       | Multiple threads competing for a monitor                               |
| Critical section | Code protected by a synchronization mechanism                          |
| Class lock       | Monitor associated with a `Class` object                               |
| Instance lock    | Monitor associated with an object instance                             |

---

# 43. Interview Questions

## Basic

1. What is an intrinsic lock?
2. What is a monitor?
3. What object does an instance synchronized method lock?
4. What does a static synchronized method lock?
5. Can every Java object be used as a lock?
6. Are intrinsic locks reentrant?
7. What does reentrant mean?
8. Can two threads hold the same intrinsic lock simultaneously?
9. Can the same thread acquire the same intrinsic lock twice?
10. What happens when another thread tries to acquire an owned monitor?

## Intermediate

11. Why is `synchronized(this)` potentially problematic?
12. Why would you use a private lock object?
13. Why are different object instances associated with different locks?
14. What is the difference between an object lock and a class lock?
15. How does reentrancy prevent self-deadlock?
16. What happens when a synchronized method calls another synchronized method on the same object?
17. What is lock contention?
18. What is lock granularity?
19. Why can multiple locks improve concurrency?
20. Why can multiple locks introduce deadlocks?

## Advanced / SDE2

21. Explain intrinsic locks at the JVM level.
22. What are `monitorenter` and `monitorexit`?
23. How does the JVM ensure a monitor is released when an exception occurs?
24. Explain the relationship between intrinsic locks and the Java Memory Model.
25. How does monitor acquisition establish memory visibility?
26. What happens when a thread calls `wait()` while holding a monitor?
27. Does `notify()` release the monitor?
28. What is the difference between the monitor's entry set and wait set?
29. Why does `wait()` release the monitor but `sleep()` does not?
30. How would you diagnose monitor contention in production?

## Advanced / SDE3

31. How are intrinsic locks implemented inside HotSpot?
32. What JVM optimizations can make synchronization cheaper?
33. How does lock contention affect scalability?
34. How would you design a lock hierarchy for a large concurrent system?
35. How would you decide between one coarse-grained lock and multiple fine-grained locks?
36. How can lock ordering prevent deadlocks?
37. How do intrinsic locks interact with CPU memory ordering?
38. How would you redesign a highly contended synchronized data structure?
39. When would you replace `synchronized` with `ReentrantLock`?
40. When would you replace locking with atomic/CAS-based operations?

---

# 44. Common Interview Traps

### Trap 1

> "A synchronized method locks the class."

**Incorrect for instance methods.**

It locks `this`.

---

### Trap 2

> "Reentrant means multiple threads can acquire the lock."

Incorrect.

It means the **same owning thread** can acquire it again.

---

### Trap 3

> "`notify()` releases the lock."

Incorrect.

`notify()` signals a waiting thread, but the current thread retains the monitor until it exits the synchronized region.

---

### Trap 4

> "`wait()` and `sleep()` both release the lock."

Incorrect.

```text
wait()
 → releases monitor

sleep()
 → does not release monitor
```

---

### Trap 5

> "Using a synchronized block makes the variable thread-safe."

Not necessarily.

All relevant accesses to shared state must follow a consistent synchronization strategy.

---

# 45. Summary

Intrinsic locks are Java's built-in synchronization mechanism.

The key relationships are:

```text
Java Object
    ↓
Intrinsic Lock
    ↓
Monitor
    ↓
synchronized
    ↓
Mutual Exclusion
+
Memory Visibility
```

And:

```text
Monitor ownership
      ↓
One owner at a time
      ↓
Other threads contend
```

While:

```text
Owner thread
      ↓
acquires same monitor again
      ↓
allowed
      ↓
REENTRANCY
```

The most important points to remember are:

1. Every object can conceptually serve as an intrinsic lock.
2. Instance synchronized methods lock `this`.
3. Static synchronized methods lock the corresponding `Class` object.
4. Locking is based on object identity.
5. Intrinsic monitors are reentrant.
6. Reentrancy applies to the owning thread.
7. Different objects have different intrinsic locks.
8. The same monitor must protect shared state for mutual exclusion to work.
9. `wait()` releases the monitor.
10. `notify()` does not release the monitor.
11. Intrinsic locks can cause contention and deadlocks.
12. Lock granularity affects scalability.
13. The JVM implements synchronization using monitor machinery, but exact implementation details are JVM-version-specific.
14. `synchronized` provides both mutual exclusion and memory-visibility guarantees.

# Happens-Before Relationship

## 1. Overview

The **happens-before relationship** is one of the most important concepts in the **Java Memory Model (JMM)**.

It provides a formal way to reason about:

* **Visibility** — whether one thread can see another thread's writes.
* **Ordering** — whether one action is guaranteed to occur before another from the perspective of the Java memory model.
* **Synchronization** — how threads establish safe communication.
* **Thread safety** — whether shared state can be accessed correctly.

The core rule is:

> If action **A happens-before action B**, then the effects of A are guaranteed to be visible to B, and the JMM imposes the required ordering constraints between them.

Conceptually:

```text
Thread A

Action A
   │
   │ happens-before
   ↓
Action B

Thread B
```

A happens-before relationship is a **logical ordering guarantee**, not necessarily a statement that A physically finishes before B begins on the CPU.

---

# 2. Why Happens-Before Exists

Consider:

```java
class Counter {
    int value = 0;
}
```

Thread A:

```java
counter.value = 42;
```

Thread B:

```java
System.out.println(counter.value);
```

Without synchronization, there is no appropriate happens-before relationship connecting the write and read.

Therefore, reasoning that:

```text
Thread A writes 42
        ↓
Thread B must see 42
```

is unsafe.

The JMM needs a formal mechanism to determine when such visibility and ordering guarantees exist.

That mechanism is **happens-before**.

---

# 3. The Definition

The JMM defines happens-before as a **partial ordering of actions**.

If:

```text
A happens-before B
```

then:

```text
Effects of A
     ↓
are visible to
     ↓
B
```

and the execution must respect the ordering constraints imposed by the JMM.

Important:

```text
happens-before
      ≠
physical execution order
```

It is a **memory-model guarantee**.

---

# 4. Happens-Before Is Not the Same as "Happens Earlier"

Suppose:

```java
int x = 10;
```

is executed before:

```java
int y = 20;
```

in a single thread.

The first action happens-before the second according to program order.

But this does not necessarily mean the CPU physically executes every machine instruction in exactly that order.

The JVM and CPU may perform legal optimizations.

The important point is:

> The observable behavior must remain consistent with the guarantees of the JMM.

---

# 5. The Happens-Before Rules

The most important happens-before rules to remember are:

```text
1. Program Order Rule
2. Monitor Lock Rule
3. Volatile Variable Rule
4. Thread Start Rule
5. Thread Termination / Join Rule
6. Interrupt Rule
7. Finalizer Rule
8. Transitivity
```

For practical Java concurrency, the first six are the most important.

---

# 6. Program Order Rule

Within a single thread, each action happens-before every subsequent action in program order.

Example:

```java
int x = 10;
int y = 20;
int z = x + y;
```

Conceptually:

```text
x = 10
  │
  ↓
y = 20
  │
  ↓
z = x + y
```

Therefore:

```text
x = 10
    happens-before
y = 20

y = 20
    happens-before
z = x + y
```

This rule establishes ordering **within one thread**.

---

# 7. Program Order Does Not Automatically Synchronize Threads

Consider:

```java
int x = 0;
```

Thread A:

```java
x = 42;
```

Thread B:

```java
System.out.println(x);
```

There is program order inside each thread, but that does not create a cross-thread happens-before relationship.

Conceptually:

```text
Thread A                    Thread B

x = 42                      read x
  │                            │
  │                            │
  └────── no HB edge ─────────┘
```

This distinction is critical.

Program order establishes happens-before **within a thread**.

Synchronization mechanisms establish happens-before **between threads**.

---

# 8. Monitor Lock Rule

An unlock operation on a monitor happens-before every subsequent lock operation on that same monitor.

In simpler terms:

```text
unlock(lock)
     │
     │ happens-before
     ↓
lock(lock)
```

Example:

```java
Object lock = new Object();
int value = 0;
```

Thread A:

```java
synchronized (lock) {
    value = 42;
}
```

Thread B:

```java
synchronized (lock) {
    System.out.println(value);
}
```

The synchronization establishes the required visibility relationship.

Conceptually:

```text
Thread A                          Thread B

value = 42
    │
    ↓
monitor unlock
    │
    │ happens-before
    ↓
                               monitor lock
                                    │
                                    ↓
                               read value
```

Therefore Thread B can safely observe the effects protected by the synchronization.

---

# 9. Why synchronized Provides Visibility

A common misconception is:

> "`synchronized` is only used to prevent two threads from executing the same code simultaneously."

That is incomplete.

`synchronized` provides:

```text
Mutual Exclusion
       +
Visibility
       +
Ordering
```

When a thread exits a synchronized block:

```java
synchronized (lock) {
    value = 42;
}
```

the monitor is released.

When another thread later acquires that same monitor:

```java
synchronized (lock) {
    System.out.println(value);
}
```

the JMM provides the necessary happens-before relationship.

Therefore:

```text
Thread A
write
 ↓
unlock
 ↓
       happens-before
 ↓
lock
 ↓
read
Thread B
```

---

# 10. Same Lock Is Important

The synchronization relationship depends on the **same monitor**.

This is correct:

```java
synchronized (lock) {
    value = 42;
}
```

followed by:

```java
synchronized (lock) {
    System.out.println(value);
}
```

But synchronizing on unrelated locks does not establish the same monitor relationship:

```java
synchronized (lockA) {
    value = 42;
}
```

and:

```java
synchronized (lockB) {
    System.out.println(value);
}
```

where:

```java
lockA != lockB
```

does not provide the required synchronization relationship merely because both blocks use `synchronized`.

---

# 11. Volatile Variable Rule

A write to a `volatile` variable happens-before every subsequent read of that same variable.

Example:

```java
private volatile boolean ready;
```

Thread A:

```java
data = 42;
ready = true;
```

Thread B:

```java
if (ready) {
    System.out.println(data);
}
```

Conceptually:

```text
Thread A                          Thread B

data = 42
    │
    ↓
ready = true
    │
    │ volatile HB
    ↓
                               read ready
                                    │
                                    ↓
                               read data
```

The volatile write establishes the required visibility and ordering relationship for subsequent accesses.

---

# 12. The Volatile Flag Pattern

A very common use of `volatile` is a shutdown flag.

```java
class Worker {

    private volatile boolean running = true;

    void run() {
        while (running) {
            doWork();
        }
    }

    void stop() {
        running = false;
    }

    private void doWork() {
        // work
    }
}
```

One thread can execute:

```java
running = false;
```

while another continuously checks:

```java
while (running) {
    ...
}
```

The volatile variable provides the required cross-thread visibility.

---

# 13. Volatile Does Not Make Compound Operations Atomic

Consider:

```java
volatile int counter;

counter++;
```

`volatile` does not make this atomic.

Conceptually:

```text
read counter
      ↓
add 1
      ↓
write counter
```

Two threads can still interleave these operations.

Therefore:

```text
volatile
   ↓
Visibility + Ordering

volatile
   ≠
General Atomicity
```

For atomic increments, use mechanisms such as:

```java
AtomicInteger
LongAdder
synchronized
Lock
```

depending on the use case.

---

# 14. Thread Start Rule

A call to:

```java
thread.start();
```

happens-before any actions performed by the started thread.

Example:

```java
int value = 42;

Thread thread = new Thread(() -> {
    System.out.println(value);
});

thread.start();
```

Conceptually:

```text
Main Thread

value = 42
    │
    ↓
thread.start()
    │
    │ happens-before
    ↓
Thread B starts
    │
    ↓
read value
```

Therefore, actions performed before `start()` are properly ordered before actions in the newly started thread.

---

# 15. Why Thread Start Matters

Consider:

```java
class Task {
    int value;
}
```

Then:

```java
Task task = new Task();
task.value = 100;

Thread t = new Thread(() -> {
    System.out.println(task.value);
});

t.start();
```

The initialization before `start()` is ordered before the actions performed by the new thread.

This is one of the mechanisms that makes starting a thread a synchronization boundary.

---

# 16. Thread Join Rule

All actions performed by a thread happen-before another thread successfully returns from:

```java
thread.join();
```

Example:

```java
int result = 0;

Thread worker = new Thread(() -> {
    result = 100;
});

worker.start();
worker.join();

System.out.println(result);
```

Conceptually:

```text
Worker Thread

result = 100
     │
     ↓
thread terminates
     │
     │ happens-before
     ↓
Main Thread
     │
     ↓
join() returns
     │
     ↓
read result
```

Therefore, after a successful `join()`, the joining thread has the required visibility of the completed thread's actions.

---

# 17. join() Is More Than Waiting

A common misconception is:

> "`join()` only waits for another thread to finish."

It does wait, but it also establishes the required memory visibility relationship.

So:

```java
worker.join();
```

means both:

```text
Wait for completion
       +
Observe completed thread's actions
```

This makes `join()` useful for thread coordination.

---

# 18. Thread Termination Rule

All actions performed by a thread happen-before any other thread detects that the thread has terminated.

For example:

```java
Thread worker = new Thread(() -> {
    result = 100;
});
```

After the worker terminates, mechanisms that observe its termination can rely on the relevant happens-before guarantee.

`join()` is the most common practical manifestation of this rule.

---

# 19. Interrupt Rule

A call to:

```java
thread.interrupt();
```

happens-before the interrupted thread detects the interrupt.

For example:

```java
Thread worker = new Thread(() -> {

    while (!Thread.currentThread().isInterrupted()) {
        doWork();
    }

});
```

Another thread:

```java
worker.interrupt();
```

The interrupt action is ordered before the target thread detects the interrupt status according to the JMM's interrupt synchronization rule.

Important:

```text
interrupt()
   ≠
forcefully stop thread
```

It is a cooperative cancellation mechanism.

---

# 20. Transitivity

One of the most important properties of happens-before is **transitivity**.

If:

```text
A happens-before B

and

B happens-before C
```

then:

```text
A happens-before C
```

Conceptually:

```text
A
│
│ happens-before
↓
B
│
│ happens-before
↓
C
```

Therefore:

```text
A ───────────────→ C
```

This allows complex synchronization chains to establish visibility.

---

# 21. Example of Transitivity

Suppose:

```java
int data = 0;
volatile boolean ready = false;
```

Thread A:

```java
data = 42;
ready = true;
```

Thread B:

```java
if (ready) {
    process();
}
```

The volatile write/read provides:

```text
data = 42
     ↓
ready = true
     ↓
read ready
```

The program-order relationship inside Thread A combined with the volatile relationship creates a happens-before chain.

This is why the pattern works for publishing the associated data.

---

# 22. Happens-Before Is Transitive, Not Symmetric

If:

```text
A happens-before B
```

it does not mean:

```text
B happens-before A
```

For example:

```text
write
  ↓
read
```

does not imply:

```text
read
  ↓
write
```

Therefore happens-before is directional.

---

# 23. Happens-Before Is Not Total Ordering

Happens-before provides a **partial order**.

Not every pair of actions in a concurrent program must have a happens-before relationship.

Example:

```text
Thread A                 Thread B

A1                       B1
A2                       B2
A3                       B3
```

You may have:

```text
A1 → A2 → A3

B1 → B2 → B3
```

but there may be no relationship between:

```text
A1 and B1
A2 and B2
A3 and B3
```

unless synchronization establishes one.

This is why concurrent execution cannot always be represented as one simple global sequence.

---

# 24. Synchronization Creates Edges

A useful mental model is to represent threads as graphs.

Without synchronization:

```text
Thread A              Thread B

A1 → A2 → A3          B1 → B2 → B3

No cross-thread edge
```

With synchronization:

```text
Thread A              Thread B

A1 → A2 → unlock
             │
             │ HB
             ↓
           lock → B2 → B3
```

The synchronization operation creates a **happens-before edge**.

This graph-based mental model is extremely useful for debugging concurrent code.

---

# 25. Happens-Before and Data Races

Consider:

```java
class Counter {
    int count;

    void increment() {
        count++;
    }
}
```

Two threads execute:

```java
counter.increment();
```

There may be no happens-before relationship between their conflicting accesses to `count`.

Therefore, the accesses can race.

The solution is to introduce proper synchronization.

For example:

```java
class Counter {

    private int count;

    synchronized void increment() {
        count++;
    }
}
```

Now accesses through the synchronized method are ordered through the object's monitor.

---

# 26. Happens-Before and Thread Safety

A useful way to think about thread safety is:

```text
Shared State
     ↓
Concurrent Access
     ↓
Need Correct Ordering + Visibility
     ↓
Establish Happens-Before
     ↓
Thread-Safe Behavior
```

However, merely having *some* happens-before relationship does not automatically make an entire algorithm thread-safe.

You must establish the correct relationships for the invariants your program requires.

---

# 27. Happens-Before and Safe Publication

Consider:

```java
class Configuration {
    int timeout;
    String endpoint;
}
```

Suppose Thread A constructs and publishes it.

Thread B later consumes it.

The question is:

> What establishes the happens-before relationship between construction and consumption?

Possible mechanisms include:

```text
Thread start
volatile reference
synchronized block
Lock
Concurrent collection
static initialization
Future
CompletableFuture
```

For example:

```java
volatile Configuration configuration;
```

Thread A:

```java
Configuration c = new Configuration();

c.timeout = 5000;
c.endpoint = "https://example.com";

configuration = c;
```

Thread B:

```java
Configuration c = configuration;

if (c != null) {
    use(c);
}
```

The volatile publication provides the necessary ordering relationship.

---

# 28. Happens-Before and final Fields

The JMM gives special initialization guarantees for properly constructed objects containing `final` fields.

Example:

```java
class User {

    private final String name;

    User(String name) {
        this.name = name;
    }
}
```

The JMM provides special guarantees regarding visibility of the properly initialized `final` field.

However:

```java
final List<String> items;
```

does not make the list itself immutable.

It only prevents reassignment of the reference.

Therefore:

```text
final reference
      ≠
immutable object
```

---

# 29. Happens-Before and synchronized Methods

Consider:

```java
class Counter {

    private int count;

    synchronized void increment() {
        count++;
    }

    synchronized int get() {
        return count;
    }
}
```

A simplified happens-before model is:

```text
Thread A

increment()
    │
    ↓
unlock
    │
    │ HB
    ↓
lock
    │
    ↓
get()

Thread B
```

This provides the required visibility and mutual exclusion.

---

# 30. Happens-Before and ReentrantLock

The same conceptual model applies to explicit locks.

```java
Lock lock = new ReentrantLock();

lock.lock();

try {
    value = 42;
} finally {
    lock.unlock();
}
```

Another thread:

```java
lock.lock();

try {
    System.out.println(value);
} finally {
    lock.unlock();
}
```

The lock/unlock synchronization establishes the appropriate memory effects.

Therefore, happens-before is not limited to the `synchronized` keyword.

---

# 31. Happens-Before and Concurrent Collections

High-level concurrent utilities are designed around correct synchronization and memory semantics.

For example:

```java
ConcurrentHashMap<String, Integer> map =
        new ConcurrentHashMap<>();
```

Operations such as:

```java
map.put(key, value);
map.get(key);
```

provide defined concurrency semantics.

You should not assume that replacing:

```java
ConcurrentHashMap
```

with:

```java
HashMap
```

and adding random `volatile` variables produces equivalent behavior.

Concurrent collections encapsulate complex synchronization and visibility mechanisms.

---

# 32. Happens-Before and Executor Framework

Submitting work through an executor creates synchronization relationships around task submission and execution.

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);

data = 42;

executor.submit(() -> {
    System.out.println(data);
});
```

The executor framework provides defined memory-consistency effects between actions performed before task submission and actions performed by the task.

This is one reason higher-level concurrency abstractions are preferable to manually managing threads in many applications.

---

# 33. Happens-Before and Future

Consider:

```java
Future<Integer> future =
        executor.submit(() -> {
            return calculate();
        });

Integer result = future.get();
```

`Future.get()` establishes the required memory-consistency relationship so that actions performed by the asynchronous computation are visible after successful retrieval of its result.

Conceptually:

```text
Worker Thread

calculate()
    │
    ↓
complete Future
    │
    │ HB
    ↓
future.get()
    │
    ↓
Main Thread
```

---

# 34. Happens-Before and CompletableFuture

The same principle applies to asynchronous composition.

Example:

```java
CompletableFuture<Integer> future =
        CompletableFuture.supplyAsync(() -> 42);

future.thenAccept(value -> {
    System.out.println(value);
});
```

The completion of one stage and execution of dependent stages have defined memory-consistency semantics.

This allows developers to reason about asynchronous pipelines without manually creating synchronization around every stage.

---

# 35. Common Happens-Before Relationships — Cheat Sheet

| Rule               | Happens-Before Relationship                          |
| ------------------ | ---------------------------------------------------- |
| Program Order      | Earlier action in a thread → later action            |
| Monitor            | Unlock → subsequent lock on same monitor             |
| Volatile           | Volatile write → subsequent read of same variable    |
| Thread Start       | Actions before `start()` → actions in started thread |
| Thread Termination | Thread actions → detection of termination            |
| Join               | Thread actions → successful return from `join()`     |
| Interrupt          | `interrupt()` → detection of interrupt               |
| Transitivity       | A → B and B → C ⇒ A → C                              |

---

# 36. The Most Important Rules to Memorize

For interviews, remember these first:

```text
1. Program Order
      ↓
2. synchronized unlock → subsequent lock
      ↓
3. volatile write → subsequent read
      ↓
4. start() → actions in started thread
      ↓
5. thread actions → successful join()
      ↓
6. Transitivity
```

These rules explain a huge portion of practical Java concurrency behavior.

---

# 37. Common Misconceptions

## Misconception 1

> Happens-before means A physically executes before B.

Not necessarily.

It is a JMM ordering and visibility guarantee.

---

## Misconception 2

> If two threads access the same variable, there must be a happens-before relationship.

Incorrect.

Concurrent access alone does not establish happens-before.

---

## Misconception 3

> volatile makes every operation on the variable atomic.

Incorrect.

```java
volatile int count;

count++;
```

is still not generally atomic.

---

## Misconception 4

> synchronized only prevents simultaneous execution.

Incomplete.

It also establishes memory visibility and ordering.

---

## Misconception 5

> sleep() establishes happens-before.

Generally, no.

`Thread.sleep()` is primarily a scheduling/timing operation. It should not be used as a memory synchronization mechanism.

Use:

```text
synchronized
Lock
volatile
join
Future
CountDownLatch
CyclicBarrier
Phaser
Concurrent Collections
```

and other appropriate concurrency mechanisms.

---

## Misconception 6

> If code works on my machine, it must be thread-safe.

Incorrect.

Concurrency bugs can depend on:

* CPU architecture
* JVM implementation
* JIT optimization
* thread scheduling
* workload
* machine load

Correctness must come from JMM guarantees, not observed behavior in one environment.

---

# 38. Practical Code-Review Checklist

When reviewing concurrent Java code, ask:

```text
□ What shared state exists?

□ Which threads access it?

□ Which accesses are reads?

□ Which accesses are writes?

□ Is there a data race?

□ What establishes happens-before?

□ Is there a synchronized block/method?

□ Is there a lock?

□ Is the variable volatile?

□ Is there a thread start/join relationship?

□ Is a Future involved?

□ Is a concurrent collection being used?

□ Is safe publication guaranteed?

□ Are compound operations atomic?

□ Can operations be reordered?

□ Can the synchronization relationship be broken?

□ Can the code deadlock or starve?
```

---

# 39. Interview Questions

## Basic

### Q1. What is happens-before?

A happens-before relationship is a JMM rule that establishes ordering and visibility guarantees between two actions.

### Q2. Why is happens-before important?

It allows us to reason about whether writes performed by one thread are visible to another thread and what ordering guarantees exist.

### Q3. Is happens-before the same as execution order?

No. It is a logical memory-model relationship, not necessarily the physical order of CPU instructions.

---

## Intermediate

### Q4. Does program order create happens-before?

Yes, between actions within the same thread according to program order.

### Q5. Does program order alone synchronize two threads?

No. Cross-thread synchronization requires an appropriate synchronization relationship.

### Q6. Does volatile create happens-before?

Yes. A write to a volatile variable happens-before a subsequent read of that same variable.

### Q7. Does synchronized create happens-before?

Yes. Unlocking a monitor happens-before every subsequent acquisition of that same monitor.

---

## SDE2

### Q8. Why does `join()` provide visibility?

Because actions performed by the joined thread happen-before another thread successfully returns from `join()`.

### Q9. Why does `start()` provide visibility?

Actions performed before `start()` happen-before actions performed by the newly started thread.

### Q10. Is happens-before transitive?

Yes.

```text
A → B
B → C
------
A → C
```

### Q11. Why isn't `sleep()` a synchronization mechanism?

Because sleeping a thread does not establish the required memory synchronization relationship with another thread.

---

## SDE3

### Q12. What does happens-before guarantee?

It establishes both:

```text
Visibility
+
Ordering
```

between the relevant actions under the JMM.

### Q13. Is every pair of actions ordered by happens-before?

No. Happens-before is a partial order. Independent actions across threads may have no happens-before relationship.

### Q14. How do you identify a missing happens-before relationship?

Look for conflicting accesses to shared mutable state and determine whether they are connected through:

```text
synchronized
Lock
volatile
start()
join()
Future
concurrent utilities
```

or another JMM-defined synchronization mechanism.

---

# 40. Mental Model

The easiest way to reason about happens-before is:

```text
              ACTION A
                  │
                  │
        Synchronization Edge
                  │
                  ↓
              ACTION B
```

Ask:

> **What synchronization edge connects these two actions?**

If you cannot identify one, carefully investigate whether the required visibility and ordering guarantees actually exist.

A useful debugging question is:

```text
"Why is Thread B allowed to see
Thread A's write?"
```

The answer should ultimately be explainable using a JMM rule.

---

# 41. Final Summary

```text
Happens-Before
      │
      ├── Program Order
      │
      ├── synchronized
      │      └── unlock → subsequent lock
      │
      ├── volatile
      │      └── write → subsequent read
      │
      ├── Thread.start()
      │      └── before start → started thread
      │
      ├── Thread.join()
      │      └── completed thread → join returns
      │
      ├── interrupt()
      │      └── interrupt → detection
      │
      └── Transitivity
             └── A → B → C ⇒ A → C
```

The central idea is:

```text
Shared State
     ↓
Multiple Threads
     ↓
Need Visibility + Ordering
     ↓
Establish Happens-Before
     ↓
Correct Concurrent Behavior
```

### Key takeaway

> **Do not reason about concurrent Java code by asking only "which statement executes first?" Instead, ask "what happens-before relationship guarantees that Thread B sees the effects of Thread A?"**

That question is at the heart of understanding the Java Memory Model.

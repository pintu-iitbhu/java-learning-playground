# `volatile` in Java

## 1. Overview

`volatile` is a Java keyword used to provide **memory visibility** and certain **ordering guarantees** between threads.

When a field is declared `volatile`:

```java
private volatile boolean running;
```

Java guarantees that:

1. A write to the volatile variable is visible to other threads that subsequently read it.
2. A volatile write happens-before a subsequent volatile read of the same variable.
3. Certain instruction reorderings around volatile accesses are prohibited.

However, `volatile` **does not generally provide atomicity for compound operations**.

A useful mental model is:

```text
volatile
   │
   ├── Visibility
   ├── Ordering
   └── Happens-Before
       
   ✗ Not a general replacement for locking
   ✗ Does not make compound operations atomic
```

---

# 2. Why Does `volatile` Exist?

Modern computers have multiple layers between a Java variable and the physical CPU:

```text
Java Code
    ↓
JVM
    ↓
CPU Registers
    ↓
CPU Cache
    ↓
Main Memory
```

Multiple CPU cores may execute different threads concurrently.

Consider:

```java
class Task implements Runnable {

    private boolean running = true;

    @Override
    public void run() {
        while (running) {
            // do work
        }
    }

    public void stop() {
        running = false;
    }
}
```

Suppose:

```text
Thread A
    ↓
run()
    ↓
while (running)

Thread B
    ↓
stop()
    ↓
running = false
```

Thread B changes `running` to `false`.

Without appropriate synchronization, Java does **not** guarantee that Thread A will observe that update.

Thread A could continue observing an older value.

---

# 3. Basic Example

## Unsafe Version

```java
class Worker implements Runnable {

    private boolean running = true;

    @Override
    public void run() {
        while (running) {
            // work
        }
    }

    public void stop() {
        running = false;
    }
}
```

The problem is **memory visibility**.

The write:

```java
running = false;
```

performed by one thread is not guaranteed to become visible to another thread in the required manner.

---

## Using `volatile`

```java
class Worker implements Runnable {

    private volatile boolean running = true;

    @Override
    public void run() {
        while (running) {
            // work
        }
    }

    public void stop() {
        running = false;
    }
}
```

Now:

```text
Thread B
    ↓
running = false
    ↓
volatile write
    ↓
Thread A
    ↓
volatile read
    ↓
sees false
```

The volatile access establishes the required visibility relationship.

---

# 4. What Does `volatile` Guarantee?

There are three major concepts to remember.

## 4.1 Visibility

A write to a volatile variable becomes visible to other threads according to the Java Memory Model's volatile rules.

```java
private volatile boolean running;
```

If:

```java
Thread A:
running = false;
```

then another thread reading:

```java
if (!running) {
    ...
}
```

will observe the volatile value according to the happens-before guarantee.

---

# 5. Happens-Before Guarantee

The Java Memory Model defines:

> A write to a volatile field happens-before every subsequent read of that same field.

Conceptually:

```text
Thread A                         Thread B

volatile write
    │
    │
    ├──── happens-before ────────┐
    │                            ↓
    │                     volatile read
```

Example:

```java
private volatile boolean ready;

Thread A:
ready = true;

Thread B:
if (ready) {
    // ...
}
```

The volatile write to `ready` happens-before the subsequent volatile read of `ready`.

This is one of the most important reasons `volatile` is useful.

---

# 6. Ordering

`volatile` also provides ordering guarantees.

Consider:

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
    System.out.println(data);
}
```

Because `ready` is volatile:

```text
Thread A

data = 42
    ↓
ready = true
    ↓
volatile write
    ↓
------------------------
    ↓ happens-before
------------------------
    ↓
volatile read
    ↓
if (ready)
    ↓
read data
```

The write to `data` before the volatile write is ordered before the corresponding reads after the volatile read.

Therefore, Thread B can safely observe the initialization performed before publishing `ready`.

---

# 7. `volatile` Does NOT Provide General Atomicity

This is one of the most common interview traps.

Consider:

```java
private volatile int counter;
```

You might think:

```java
counter++;
```

is thread-safe.

It is not.

The operation:

```java
counter++;
```

is actually approximately:

```text
read counter
    ↓
increment
    ↓
write counter
```

Multiple threads can interleave these operations.

---

# 8. Race Condition with `volatile`

Suppose:

```java
private volatile int counter = 0;
```

Two threads execute:

```java
counter++;
```

Possible execution:

```text
Thread A                  Thread B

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

Expected result:

```text
2
```

The volatile variable ensures visibility of individual reads/writes, but it does not make the entire read-modify-write operation atomic.

Therefore:

```java
volatile int counter;
```

does NOT make this safe:

```java
counter++;
```

---

# 9. `volatile` vs Atomic Variables

If you need an atomic counter, use an atomic class:

```java
private final AtomicInteger counter = new AtomicInteger();
```

Then:

```java
counter.incrementAndGet();
```

provides an atomic increment.

Comparison:

| Requirement                |                  `volatile` |          `AtomicInteger` |
| -------------------------- | --------------------------: | -----------------------: |
| Visibility                 |                         Yes |                      Yes |
| Ordering                   |                         Yes |                      Yes |
| Atomic read/write          | Yes for the variable access |                      Yes |
| Atomic increment           |                          No |                      Yes |
| CAS operations             |                          No |                      Yes |
| Compound atomic operations |                          No | Yes, through atomic APIs |
| Lock-free operations       |                          No |     Yes, where supported |

---

# 10. When Should You Use `volatile`?

`volatile` is appropriate when:

### 10.1 One thread publishes a state change

Example:

```java
private volatile boolean shutdown;
```

One thread:

```java
shutdown = true;
```

Other threads:

```java
while (!shutdown) {
    process();
}
```

---

### 10.2 Configuration/state flags

```java
private volatile boolean enabled;
```

---

### 10.3 Stop/cancellation flags

```java
private volatile boolean running = true;

public void stop() {
    running = false;
}
```

This is a very common use case.

---

### 10.4 Safe publication with appropriate design

Example:

```java
private volatile Config config;
```

A thread can publish a newly constructed configuration:

```java
config = new Config(...);
```

Other threads reading the volatile reference can observe the published reference and the state established before the volatile write.

However, safe publication depends on the complete design. Making only one field volatile does not automatically make arbitrary mutable object graphs thread-safe.

---

# 11. When Should You NOT Use `volatile`?

Do not use `volatile` when you need compound atomic operations.

Bad:

```java
private volatile int count;

count++;
```

Bad:

```java
private volatile int balance;

balance = balance + amount;
```

Bad:

```java
private volatile boolean available;

if (available) {
    available = false;
}
```

The check and update are separate operations.

Use synchronization, locks, atomics, or another appropriate concurrency mechanism instead.

---

# 12. `volatile` Reference vs Mutable Object

This distinction is important.

Consider:

```java
private volatile List<String> names;
```

The reference itself is volatile.

It does **not** mean the `ArrayList` is thread-safe.

This:

```java
names = new ArrayList<>();
```

is a volatile reference write.

But this:

```java
names.add("Pintu");
```

is an operation on the underlying object.

`volatile` does not automatically make:

```java
ArrayList
HashMap
custom mutable object
```

thread-safe.

---

# 13. Volatile Reference Example

```java
class ConfigurationManager {

    private volatile Configuration configuration;

    public Configuration getConfiguration() {
        return configuration;
    }

    public void update(Configuration configuration) {
        this.configuration = configuration;
    }
}
```

The reference assignment:

```java
this.configuration = configuration;
```

is volatile.

This can be useful for replacing an immutable configuration object.

A stronger design is:

```java
final class Configuration {

    private final String host;
    private final int port;

    public Configuration(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
```

Combined with:

```java
private volatile Configuration configuration;
```

this can provide a simple configuration-publication mechanism.

---

# 14. `volatile` and Instruction Reordering

Compilers and CPUs can reorder operations as long as single-threaded program semantics are preserved.

For concurrent programs, however, reordering can affect what another thread observes.

Example:

```java
data = 42;
ready = true;
```

If `ready` is volatile:

```java
data = 42;
ready = true;    // volatile write
```

the Java Memory Model provides ordering guarantees around that volatile access.

Another thread:

```java
if (ready) {     // volatile read
    use(data);
}
```

can rely on the happens-before relationship.

Conceptually:

```text
Normal writes
     ↓
volatile write
     ↓
----------------
 happens-before
----------------
     ↓
volatile read
     ↓
Normal reads
```

This is why `volatile` is more than "always read from RAM."

---

# 15. Common Misconception: "Volatile Means Main Memory"

A common simplified explanation is:

> volatile forces the variable to be read from main memory every time.

This is **not a correct mental model** of the Java Memory Model.

The important guarantees are:

```text
Visibility
+
Ordering
+
Happens-Before
```

The JVM and hardware are free to implement these guarantees using mechanisms appropriate to the platform.

Do not define `volatile` as simply:

```text
"read/write directly from RAM"
```

---

# 16. `volatile` and Atomicity

There are two different questions:

### Is the variable access visible?

`volatile` helps.

### Is a compound operation atomic?

`volatile` does not generally help.

For example:

```java
volatile boolean running;
```

This is appropriate:

```java
running = false;
```

But:

```java
volatile int counter;
counter++;
```

is not atomic.

Remember:

```text
volatile
    ↓
visibility + ordering

AtomicInteger
    ↓
visibility + ordering + atomic operations
```

---

# 17. `volatile` vs `synchronized`

| Feature                         | `volatile` |      `synchronized` |
| ------------------------------- | ---------: | ------------------: |
| Visibility                      |        Yes |                 Yes |
| Ordering                        |        Yes |                 Yes |
| Mutual exclusion                |         No |                 Yes |
| Atomic compound operations      |         No |                 Yes |
| Lock acquisition                |         No |                 Yes |
| Lock release                    |         No |                 Yes |
| Suitable for simple state flags |        Yes | Usually unnecessary |
| Suitable for critical sections  |         No |                 Yes |

Example:

```java
volatile boolean running;
```

is suitable for a simple state flag.

But:

```java
synchronized void transfer(Account a, Account b) {
    // multiple operations that must be atomic together
}
```

requires mutual exclusion.

---

# 18. `volatile` vs `AtomicInteger`

```text
volatile int
    │
    ├── visibility
    ├── ordering
    └── individual read/write semantics

AtomicInteger
    │
    ├── visibility
    ├── ordering
    ├── CAS
    ├── atomic increment
    ├── atomic update
    └── lock-free algorithms
```

Example:

```java
private volatile int count;
```

Not safe:

```java
count++;
```

Better:

```java
private final AtomicInteger count = new AtomicInteger();

count.incrementAndGet();
```

---

# 19. Volatile and Long/Double

Older Java memory-model discussions sometimes mention that reads/writes of `long` and `double` could theoretically be non-atomic.

For modern Java implementations, this is generally not a practical concern.

Declaring them volatile still provides the important Java Memory Model visibility and ordering guarantees:

```java
private volatile long value;
```

```java
private volatile double value;
```

The key reason to use volatile remains **visibility and ordering**, not merely primitive-width atomicity.

---

# 20. Volatile Fields and Object Construction

Be careful with object construction and publication.

This is not automatically safe:

```java
class Service {

    private Config config;

    public Service() {
        config = new Config();
    }
}
```

If the `Service` object itself is improperly published to another thread, the other thread may not have the required visibility guarantees.

Safe publication can be achieved through mechanisms such as:

```text
final fields
synchronized
volatile
static initialization
concurrent collections
locks
```

The broader concept is:

> **Safe Publication**

and should be studied together with the Java Memory Model.

---

# 21. Double-Checked Locking and `volatile`

One famous use of volatile is correctly implementing double-checked locking.

Incorrect:

```java
class Singleton {

    private static Singleton instance;

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

The problem is that object construction and reference publication can involve multiple steps, and without the required memory semantics another thread could observe an improperly published object.

Correct:

```java
class Singleton {

    private static volatile Singleton instance;

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

The `volatile` reference provides the required visibility and ordering guarantees.

However, in modern Java, simpler approaches such as static initialization or the initialization-on-demand holder idiom are often preferable.

---

# 22. Volatile and the Java Memory Model

The relationship can be summarized as:

```text
Java Memory Model
       │
       ├── Atomicity
       │
       ├── Visibility
       │
       └── Ordering
              │
              ↓
           volatile
              │
              ├── Visibility
              ├── Ordering
              └── Happens-Before
```

`volatile` is therefore a **JMM mechanism**, not merely a Java syntax feature.

---

# 23. Practical Example — Worker Shutdown

A realistic example:

```java
class Worker implements Runnable {

    private volatile boolean running = true;

    @Override
    public void run() {
        while (running) {
            doWork();
        }
    }

    public void stop() {
        running = false;
    }

    private void doWork() {
        // process task
    }
}
```

Usage:

```java
Worker worker = new Worker();

Thread thread = new Thread(worker);
thread.start();

worker.stop();
```

The worker thread will observe the state change according to the volatile visibility guarantees.

In production code, interruption may often be preferable when the worker can block:

```java
thread.interrupt();
```

because a volatile flag alone does not necessarily wake a thread blocked in:

```java
BlockingQueue.take()
Object.wait()
Thread.sleep()
```

---

# 24. Volatile Does Not Solve Blocking Problems

Suppose:

```java
private volatile boolean running = true;
```

and:

```java
while (running) {
    queue.take();
}
```

If the queue is empty, the thread may be blocked inside:

```java
queue.take();
```

Changing:

```java
running = false;
```

does not necessarily wake it.

You may need:

```java
thread.interrupt();
```

or another appropriate cancellation mechanism.

This illustrates an important distinction:

```text
volatile
    ↓
memory visibility

interrupt()
    ↓
thread cancellation / wake-up cooperation
```

---

# 25. Common Interview Traps

## Trap 1

**Question:**

> Does volatile make `counter++` thread-safe?

**Answer:**

No.

```java
volatile int counter;
counter++;
```

is still a read-modify-write sequence.

---

## Trap 2

**Question:**

> Does volatile provide mutual exclusion?

**Answer:**

No.

Multiple threads can simultaneously execute code involving a volatile variable.

---

## Trap 3

**Question:**

> Is volatile only about visibility?

**Answer:**

No.

It also establishes ordering guarantees and participates in the happens-before relationship.

---

## Trap 4

**Question:**

> Is volatile equivalent to synchronized?

**Answer:**

No.

`synchronized` provides mutual exclusion in addition to visibility and ordering guarantees.

---

## Trap 5

**Question:**

> Does volatile make an object thread-safe?

**Answer:**

No.

A volatile reference does not make the referenced mutable object thread-safe.

---

## Trap 6

**Question:**

> Does volatile mean the variable is always read from main memory?

**Answer:**

That is an oversimplification.

The correct explanation should be based on the Java Memory Model's visibility, ordering, and happens-before guarantees.

---

# 26. When to Choose What?

A practical decision guide:

```text
Need simple shared state flag?
        │
        └──→ volatile

Need atomic counter?
        │
        └──→ AtomicInteger / AtomicLong / LongAdder

Need multiple operations to execute atomically?
        │
        └──→ synchronized / Lock

Need conditional atomic update?
        │
        └──→ Atomic classes / CAS / Lock

Need high-contention counter?
        │
        └──→ LongAdder

Need coordinated blocking communication?
        │
        └──→ BlockingQueue / Condition / locks

Need asynchronous task composition?
        │
        └──→ CompletableFuture
```

---

# 27. Key Takeaways

Remember these points:

1. `volatile` provides **visibility**.
2. `volatile` provides **ordering guarantees**.
3. A volatile write happens-before a subsequent volatile read of the same variable.
4. `volatile` does **not** provide mutual exclusion.
5. `volatile` does **not** make compound operations atomic.
6. `volatile int counter; counter++` is still unsafe.
7. `volatile` is useful for state flags and simple publication patterns.
8. A volatile reference does not make the referenced object thread-safe.
9. `volatile` is fundamentally connected to the **Java Memory Model**.
10. Do not think of `volatile` simply as "always read from main memory."
11. For atomic updates, consider `AtomicInteger`, `AtomicLong`, etc.
12. For critical sections involving multiple operations, use synchronization or locks.
13. For blocking/cancellation scenarios, `volatile` may need to be combined with interruption or another coordination mechanism.
14. `volatile` is one of the mechanisms used to establish **happens-before** relationships.

---

# 28. Quick Revision

```text
volatile
│
├── Visibility
│
├── Ordering
│
├── Happens-Before
│
├── No Mutual Exclusion
│
├── No Compound Atomicity
│
└── Useful for
      ├── State Flags
      ├── Cancellation Flags
      ├── Configuration Publication
      └── Safe Publication Patterns
```

### Interview One-Liner

> **`volatile` guarantees visibility and ordering for a shared variable and establishes happens-before between volatile writes and subsequent reads, but it does not provide mutual exclusion or make compound operations such as `i++` atomic.**

---

## Related Topics

Study these immediately before/after this file:

```text
02-Atomic-Variables.md
03-CAS-and-Lock-Free-Programming.md
11-Java-Memory-Model/
    ├── 01-Java-Memory-Model.md
    ├── 02-Happens-Before.md
    └── 03-Memory-Visibility-and-Reordering.md

03-Synchronization-and-Locks/
    ├── 01-synchronized-and-Monitors.md
    └── 03-ReentrantLock.md
```

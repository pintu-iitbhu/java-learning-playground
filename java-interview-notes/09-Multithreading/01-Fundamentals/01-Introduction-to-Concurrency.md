# Introduction to Concurrency

## 1. What is Concurrency?

Concurrency is the ability of a system to **make progress on multiple tasks during overlapping periods of time**.

It does not necessarily mean that tasks are executing at exactly the same instant.

For example, suppose a program has two tasks:

```text
Task A → Read data from database
Task B → Process a previous result
```

A single CPU core can switch between these tasks:

```text
Time →

Task A:  ████        ████
Task B:      ████        ████
```

Both tasks make progress during the same overall period.

This is concurrency.

---

## 2. Concurrency vs Parallelism

These terms are related but different.

### Concurrency

Concurrency means:

> Multiple tasks are in progress during overlapping periods.

It is primarily about **structuring and managing multiple tasks**.

### Parallelism

Parallelism means:

> Multiple tasks are executing at the same time on different execution resources.

For example, with multiple CPU cores:

```text
Core 1 → Task A
Core 2 → Task B
Core 3 → Task C
Core 4 → Task D
```

The tasks can genuinely execute simultaneously.

### Simple distinction

```text
Concurrency
    = dealing with multiple tasks

Parallelism
    = executing multiple tasks simultaneously
```

A system can therefore be:

```text
Concurrent but not parallel
```

or:

```text
Concurrent and parallel
```

---

## 3. Real-World Example

Consider an HTTP server handling three requests:

```text
Request A → Database query
Request B → CPU computation
Request C → External API call
```

A sequential implementation might process them one after another:

```text
A ──────────>
             B ──────────>
                          C ──────────>
```

A concurrent system can have all three requests in progress:

```text
A ─────────────────────────>
    B ─────────────>
        C ─────────────────>
```

While Request A is waiting for the database, the system can make progress on B or C.

This is one of the major reasons concurrency is useful in backend systems.

---

## 4. Why Do We Need Concurrency?

Modern software systems need to handle many activities simultaneously.

Examples include:

* Multiple HTTP requests
* Database operations
* File I/O
* Network calls
* Message processing
* Background jobs
* Scheduled tasks
* Event processing
* Cache operations
* Parallel computation

A backend service might receive:

```text
1000 requests/second
```

Processing every request completely sequentially would severely limit throughput.

Concurrency allows the system to keep multiple operations in progress.

---

## 5. Concurrency in Backend Systems

Consider a typical request:

```text
Client
   |
   v
API Server
   |
   +----> Database
   |
   +----> Redis
   |
   +----> External Service
   |
   v
Response
```

A large portion of the request's lifetime may be spent waiting for external resources.

For example:

```text
CPU computation     → 5 ms
Database wait       → 40 ms
External API wait   → 80 ms
Response processing → 5 ms
```

Total latency:

```text
130 ms
```

During the 40 ms database wait or 80 ms external-service wait, the CPU does not necessarily need to remain dedicated to that request.

Concurrency allows the system to work on other tasks.

---

# 6. Concurrency vs Sequential Execution

### Sequential execution

```text
Task A → Task B → Task C → Task D
```

If each task takes 100 ms:

```text
Total ≈ 400 ms
```

### Concurrent execution

If the tasks can safely overlap:

```text
Task A ──────────>
Task B ──────────>
Task C ──────────>
Task D ──────────>
```

The total completion time may approach the duration of the slowest task rather than the sum of all tasks.

However, concurrency does **not** automatically make every program faster.

There are costs associated with:

* Thread creation
* Context switching
* Synchronization
* Lock contention
* Memory usage
* Scheduling
* Coordination
* Cache effects

Therefore:

> Concurrency is a tool, not a guarantee of better performance.

---

# 7. Concurrency vs Parallelism: Example

Suppose we have four tasks:

```text
A
B
C
D
```

### Single CPU core

The operating system may switch between tasks:

```text
CPU

A A B B A C C B D D C A ...
```

This provides concurrency but not true simultaneous execution.

### Four CPU cores

```text
Core 1 → A
Core 2 → B
Core 3 → C
Core 4 → D
```

Now the tasks can execute in parallel.

Therefore:

```text
Concurrency
    ↓
Multiple tasks can make progress

Parallelism
    ↓
Multiple tasks execute simultaneously
```

---

# 8. CPU-Bound vs I/O-Bound Work

Understanding this distinction is essential for designing concurrent systems.

## CPU-Bound Task

A CPU-bound task spends most of its time performing computation.

Examples:

* Image processing
* Compression
* Encryption
* Complex calculations
* Sorting large datasets
* Machine-learning computation

Example:

```java
long result = 0;

for (long i = 0; i < 1_000_000_000L; i++) {
    result += i;
}
```

The CPU is the primary bottleneck.

Adding more threads beyond the available CPU execution capacity may not improve performance and can actually make it worse.

---

## I/O-Bound Task

An I/O-bound task spends significant time waiting for external resources.

Examples:

* Database calls
* HTTP requests
* File operations
* Network communication
* Message brokers

Example:

```text
Application
    |
    v
Database
    |
    | waiting...
    |
    v
Result
```

While one operation is waiting, another operation can potentially make progress.

This is where concurrency can provide significant benefits.

---

# 9. Thread-Level Concurrency

In Java, one common mechanism for concurrency is the **thread**.

A thread represents an independent path of execution within a process.

For example:

```text
Process
│
├── Thread 1
├── Thread 2
├── Thread 3
└── Thread 4
```

Multiple threads within the same process generally share:

* Heap memory
* Objects
* Class metadata
* Process resources

But each thread has its own:

* Stack
* Program execution state
* Stack frames
* Thread-local execution context

This shared-memory model makes communication between threads efficient, but it also introduces concurrency problems.

---

# 10. The Shared-State Problem

Consider:

```java
class Counter {

    private int count = 0;

    void increment() {
        count++;
    }

    int getCount() {
        return count;
    }
}
```

Suppose two threads execute:

```java
counter.increment();
```

at the same time.

At first glance:

```java
count++;
```

looks like one operation.

Conceptually, however, it involves:

```text
READ count
     ↓
ADD 1
     ↓
WRITE count
```

Two threads can interleave these operations.

For example:

```text
Initial count = 0

Thread A → READ 0
Thread B → READ 0
Thread A → WRITE 1
Thread B → WRITE 1
```

Final result:

```text
1
```

Expected result:

```text
2
```

This is a **race condition**.

We will study this in detail in:

```text
02-Concurrency-Fundamentals/
└── 04-Race-Conditions-and-Critical-Sections.md
```

---

# 11. The Three Fundamental Concurrency Properties

When reasoning about concurrent programs, three concepts repeatedly appear:

## Atomicity

An operation appears to happen as one indivisible operation.

```text
Either:
    operation happened

or:
    operation did not happen
```

There is no observable intermediate state.

---

## Visibility

One thread must be able to see changes made by another thread.

Example:

```text
Thread A
    |
    | modifies variable
    v
Shared Memory
    |
    v
Thread B
    |
    | observes value
```

Without appropriate concurrency mechanisms, another thread may not immediately observe the update.

---

## Ordering

Operations may need to be observed in a particular order.

For example:

```java
data = 42;
ready = true;
```

Another thread may depend on:

```text
data = 42
        ↓
ready = true
```

being observed in that logical order.

The Java Memory Model provides rules for reasoning about these relationships.

---

# 12. Concurrency and Shared Mutable State

The biggest source of concurrency complexity is usually:

```text
Multiple threads
      +
Shared mutable state
      =
Concurrency risk
```

For example:

```text
Thread A ──┐
           │
Thread B ──┼──> Shared Object
           │
Thread C ──┘
```

If all threads only read immutable data:

```text
Thread A ──┐
Thread B ──┼──> Immutable Object
Thread C ──┘
```

reasoning becomes significantly easier.

This leads to important concurrency design techniques:

* Immutability
* Thread confinement
* Stateless design
* Synchronization
* Atomic operations
* Message passing
* Concurrent data structures

---

# 13. Concurrency Is Not the Same as Multithreading

These terms should not be treated as synonyms.

### Concurrency

A broader concept involving multiple tasks making progress.

### Multithreading

One technique for implementing concurrency using multiple threads.

Other mechanisms can also provide concurrency, including:

* Asynchronous programming
* Event loops
* Processes
* Actors
* Message passing
* Coroutines
* Virtual threads

Therefore:

```text
Concurrency
├── Multithreading
├── Async programming
├── Event-driven execution
├── Message passing
└── Other execution models
```

Java provides several of these mechanisms.

---

# 14. Concurrency vs Parallelism vs Asynchronous Programming

These concepts are often confused.

### Concurrency

Multiple tasks are in progress.

### Parallelism

Multiple tasks execute simultaneously.

### Asynchronous Programming

A caller can initiate an operation without blocking until that operation completes.

For example:

```text
Main Thread
    |
    +---- Start operation
    |
    +---- Continue other work
    |
    +---- Receive result later
```

Asynchronous programming can use:

* Threads
* Thread pools
* CompletableFuture
* Event loops
* Virtual threads
* Other execution mechanisms

---

# 15. Important Concurrency Terminology

You should become comfortable with these terms before moving deeper:

| Term             | Meaning                                                   |
| ---------------- | --------------------------------------------------------- |
| Concurrency      | Multiple tasks making progress during overlapping periods |
| Parallelism      | Multiple tasks executing simultaneously                   |
| Thread           | Independent execution path                                |
| Process          | Running program with its own process resources            |
| Shared State     | Data accessible by multiple execution contexts            |
| Mutable State    | State that can change                                     |
| Thread Safety    | Correct behavior when accessed concurrently               |
| Race Condition   | Result depends on timing/interleaving                     |
| Critical Section | Code accessing shared state that requires coordination    |
| Atomicity        | Operation behaves indivisibly                             |
| Visibility       | Changes become observable across threads                  |
| Ordering         | Required ordering between operations                      |
| Synchronization  | Mechanisms used to coordinate concurrent execution        |
| Lock             | Mechanism that controls access to shared resources        |
| Contention       | Multiple threads competing for the same resource          |
| Deadlock         | Threads wait indefinitely for each other                  |
| Starvation       | A thread cannot obtain sufficient execution/resources     |
| Livelock         | Threads remain active but make no useful progress         |

These concepts will repeatedly appear throughout this repository.

---

# 16. Concurrency Mental Model

A useful mental model is:

```text
                    CONCURRENCY
                         |
          ┌──────────────┼──────────────┐
          ↓              ↓              ↓
       Threads       Async Tasks    Processes
          |
          ↓
    Shared State
          |
          ↓
   ┌──────┼──────┐
   ↓      ↓      ↓
Atomicity Visibility Ordering
   |      |      |
   └──────┼──────┘
          ↓
    Thread Safety
          |
     ┌────┴─────┐
     ↓          ↓
Synchronization  Lock-Free
     |              |
     ↓              ↓
   Locks           CAS
     |
     ↓
Executors / Thread Pools
     |
     ↓
Concurrent Collections
     |
     ↓
Async Programming
     |
     ↓
JMM / JVM / CPU
     |
     ↓
Production Concurrency
```

---

# 17. What We Will Learn Next

The next concepts should build directly on this foundation.

```text
Current
   ↓
Introduction to Concurrency
   ↓
Process vs Thread
   ↓
Thread Lifecycle
   ↓
Creating and Managing Threads
   ↓
Thread API
   ↓
Shared Mutable State
   ↓
Thread Safety
   ↓
Race Conditions
   ↓
Atomicity / Visibility / Ordering
```

After these fundamentals, we can move into:

```text
synchronized
      ↓
Monitors
      ↓
Locks
      ↓
volatile
      ↓
Atomic Variables
      ↓
CAS
      ↓
Executors
      ↓
Thread Pools
      ↓
Concurrent Collections
      ↓
CompletableFuture
      ↓
Java Memory Model
      ↓
JVM / OS / CPU Internals
```

---

# 18. Key Takeaways

1. **Concurrency** means multiple tasks can make progress during overlapping periods.
2. **Parallelism** means multiple tasks execute simultaneously.
3. Concurrency does not necessarily require multiple CPU cores.
4. Multithreading is one mechanism for implementing concurrency.
5. I/O-bound workloads often benefit significantly from concurrency.
6. CPU-bound workloads are constrained by available CPU execution capacity.
7. Shared mutable state is one of the primary sources of concurrency bugs.
8. Thread safety requires correct handling of shared state.
9. Atomicity, visibility, and ordering are fundamental concurrency concepts.
10. Concurrency introduces costs such as synchronization, contention, context switching, and memory overhead.
11. Understanding concurrency requires eventually going beyond Java APIs into the **Java Memory Model, JVM, operating system, and CPU**.

---

## Related Topics

* [[02-Process-vs-Thread]]
* [[03-Thread-Lifecycle-and-States]]
* [[04-Creating-and-Managing-Threads]]
* [[05-Thread-API-and-Thread-Operations]]
* [[02-Concurrency-Fundamentals/01-Concurrency-vs-Parallelism]]
* [[02-Concurrency-Fundamentals/02-Shared-State-and-Mutable-State]]
* [[02-Concurrency-Fundamentals/03-Thread-Safety]]
* [[02-Concurrency-Fundamentals/04-Race-Conditions-and-Critical-Sections]]
* [[02-Concurrency-Fundamentals/05-Atomicity-Visibility-and-Ordering]]

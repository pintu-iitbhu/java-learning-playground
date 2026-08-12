# JVM Thread Internals

> **Path:** `java-interview-notes/09-Multithreading/13-JVM-OS-and-CPU-Internals/02-JVM-Thread-Internals.md`

## 1. Overview

A Java `Thread` looks simple at the application level:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});

thread.start();
```

But internally, several layers participate in executing that thread:

```text
Java Application
       ↓
java.lang.Thread
       ↓
JVM Thread Representation
       ↓
Native / Platform Thread
       ↓
Operating System
       ↓
CPU
```

Understanding these layers helps explain:

* thread creation
* thread scheduling
* thread stacks
* thread states
* synchronization
* blocking
* thread-local data
* context switching
* thread dumps
* virtual threads
* JVM performance characteristics

---

# 2. What Does `java.lang.Thread` Represent?

`java.lang.Thread` is the Java-level representation of a thread of execution.

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Running");
});
```

The Java object itself is not the CPU execution context.

It is an object that represents and controls a thread.

Conceptually:

```text
+----------------------------+
| java.lang.Thread object    |
|                            |
| name                       |
| priority                   |
| daemon status              |
| thread state               |
| target / task              |
| JVM-managed metadata       |
+-------------+--------------+
              |
              ↓
       JVM Thread State
              |
              ↓
      Native Platform Thread
              |
              ↓
        OS Scheduler
              |
              ↓
           CPU Core
```

This distinction is important:

> A `Thread` object is a Java object; the actual execution requires JVM and native runtime machinery underneath it.

---

# 3. Creating a Thread Object vs Starting a Thread

Consider:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello");
});
```

At this point:

```text
Thread object created
        ↓
No execution yet
        ↓
Thread.State = NEW
```

The thread has not started executing.

Calling:

```java
thread.start();
```

requests the JVM to start execution.

Conceptually:

```text
new Thread()
     ↓
Java Thread object
     ↓
NEW
     ↓
start()
     ↓
JVM creates/activates execution context
     ↓
Platform/native thread
     ↓
RUNNABLE
```

---

# 4. `start()` vs `run()`

This is one of the most important concepts.

Calling:

```java
thread.run();
```

does **not** start a new thread.

It simply invokes the method like a normal method call.

```text
thread.run()
     ↓
Current thread executes run()
```

Whereas:

```java
thread.start();
```

requests actual concurrent execution.

```text
thread.start()
     ↓
JVM thread startup
     ↓
New execution context
     ↓
run()
```

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println(Thread.currentThread().getName());
});

thread.run();
```

Output executes on the calling thread.

But:

```java
thread.start();
```

executes the task on the newly started thread.

---

# 5. JVM Thread Lifecycle

Java exposes these states:

```java
Thread.State
```

The states are:

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

A typical lifecycle looks like:

```text
                +------+
                | NEW  |
                +--+---+
                   |
                 start()
                   |
                   v
             +-----------+
             | RUNNABLE  |
             +-----+-----+
                   |
       +-----------+-----------+
       |           |           |
       v           v           v
   BLOCKED      WAITING   TIMED_WAITING
       |           |           |
       +-----------+-----------+
                   |
                   v
             +-----------+
             | RUNNABLE  |
             +-----+-----+
                   |
                   v
             +-----------+
             |TERMINATED |
             +-----------+
```

These states are JVM-level abstractions.

They should not be treated as an exact representation of every OS scheduler state.

---

# 6. JVM Thread Metadata

The JVM maintains information associated with threads.

Depending on the JVM implementation and version, this can include information related to:

* Java thread identity
* thread name
* priority
* daemon status
* execution state
* stack information
* synchronization state
* native thread association
* thread-local storage
* interruption state
* monitoring information

Conceptually:

```text
JVM
 |
 +-- Thread A metadata
 |
 +-- Thread B metadata
 |
 +-- Thread C metadata
```

The exact internal structures are JVM implementation details and can change between Java versions.

Therefore, avoid treating a particular HotSpot internal class or field as a permanent Java specification guarantee.

---

# 7. Native Thread Association

For platform threads, modern HotSpot uses native OS threads underneath Java threads.

Conceptually:

```text
Java Thread
     |
     ↓
JVM Thread Representation
     |
     ↓
Native Thread
     |
     ↓
OS Scheduler
```

The JVM must maintain enough information to connect Java-level operations with the underlying native execution context.

For example:

```java
Thread.currentThread()
```

allows Java code to identify the currently executing Java thread.

---

# 8. Thread Identity

Each Java thread has an identity.

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println(Thread.currentThread().getId());
});
```

You can also assign a name:

```java
Thread thread = new Thread(
        () -> doWork(),
        "payment-worker"
);
```

Thread names are extremely useful in production debugging.

Example:

```text
payment-worker-1
payment-worker-2
payment-worker-3
```

A thread dump can then reveal which worker is blocked or consuming CPU.

---

# 9. `Thread.currentThread()`

The JVM provides:

```java
Thread.currentThread()
```

which returns the Java `Thread` associated with the currently executing code.

Example:

```java
public void process() {

    Thread current = Thread.currentThread();

    System.out.println(current.getName());
    System.out.println(current.getId());
}
```

Conceptually:

```text
CPU executing code
       ↓
JVM identifies current execution context
       ↓
currentThread()
       ↓
Thread object
```

This is commonly used for:

* logging
* diagnostics
* thread naming
* interruption checks
* debugging

---

# 10. Thread Stack

Every platform thread has an execution stack.

The stack stores information needed for method execution.

Conceptually:

```text
Thread
  |
  +-- Stack
       |
       +-- Frame: main()
       |
       +-- Frame: process()
       |
       +-- Frame: calculate()
```

Each method invocation creates a stack frame.

When the method returns, its frame is removed.

---

# 11. Stack Frames

Suppose:

```java
void methodA() {
    methodB();
}

void methodB() {
    methodC();
}

void methodC() {
    // work
}
```

The stack may conceptually look like:

```text
+------------------+
| methodC() frame  |
+------------------+
| methodB() frame  |
+------------------+
| methodA() frame  |
+------------------+
| caller frame     |
+------------------+
```

Each frame can contain information such as:

* local variables
* operand stack
* method invocation state
* references needed by the JVM

The exact representation is JVM implementation-specific.

---

# 12. Thread Stack Is Not the Java Heap

This distinction is fundamental.

```text
              JVM
               |
       +-------+-------+
       |               |
      Heap           Threads
       |               |
 Shared objects    +---+---+
                   |   |   |
                 T1    T2  T3
                  |    |   |
                Stack Stack Stack
```

### Stack

Primarily associated with individual thread execution.

### Heap

Shared among threads within the JVM.

Example:

```java
class Account {
    int balance;
}
```

The object lives on the heap.

Multiple threads can reference the same object.

---

# 13. Local Variables and Thread Isolation

Consider:

```java
void calculate() {

    int x = 10;

    // ...
}
```

If two threads execute `calculate()`:

```text
Thread A Stack
    x = 10

Thread B Stack
    x = 10
```

The local variable belongs to each invocation.

Therefore, local variables are normally naturally thread-confined.

However, the reference stored in a local variable may point to a shared heap object.

Example:

```java
void process(Account account) {

    account.balance++;
}
```

Here:

```text
account
   ↓
Shared Heap Object
```

The local reference is thread-local, but the object may be shared.

---

# 14. Thread-Local Storage

Java provides:

```java
ThreadLocal<T>
```

for associating data with individual threads.

Example:

```java
ThreadLocal<Integer> requestId =
        ThreadLocal.withInitial(() -> 0);
```

Conceptually:

```text
Thread A
   |
   +-- ThreadLocal → value A

Thread B
   |
   +-- ThreadLocal → value B

Thread C
   |
   +-- ThreadLocal → value C
```

The threads can access the same `ThreadLocal` object while receiving different associated values.

---

# 15. Thread Interruption State

A Java thread maintains interruption-related state.

Example:

```java
if (Thread.currentThread().isInterrupted()) {
    return;
}
```

Another API is:

```java
Thread.interrupted();
```

Important distinction:

```text
isInterrupted()
    ↓
checks interruption status

Thread.interrupted()
    ↓
checks and clears interruption status
```

Calling:

```java
thread.interrupt();
```

does not forcibly kill the thread.

Instead, it requests interruption.

---

# 16. Daemon Threads

A Java thread can be marked as a daemon:

```java
thread.setDaemon(true);
```

Daemon status is associated with the Java thread.

A JVM can terminate when no non-daemon Java threads remain.

Conceptually:

```text
JVM
 |
 +-- Non-daemon thread → keeps JVM alive
 |
 +-- Daemon thread     → does not prevent JVM shutdown
```

Daemon threads are commonly used for background activities, but application correctness should not depend on daemon-thread completion.

---

# 17. Thread Priority Internals

Java exposes:

```java
thread.setPriority(priority);
```

But priority behavior depends on the JVM and operating system.

Therefore:

```text
Java priority
      ↓
JVM mapping / handling
      ↓
OS scheduling behavior
```

Do not assume that:

```text
priority = 10
```

means:

> This thread always runs before priority 5.

Scheduling is not a correctness mechanism.

---

# 18. Blocking Inside the JVM

A thread may stop making application progress because it is:

* waiting for a monitor
* waiting on a condition
* sleeping
* waiting for another thread
* performing blocking I/O
* parking

Example:

```java
synchronized (lock) {
    // another thread may block trying to acquire lock
}
```

Conceptually:

```text
Thread A
   |
   +-- owns lock

Thread B
   |
   +-- tries lock
          |
          ↓
       BLOCKED
```

The JVM and underlying runtime cooperate with the OS to manage these execution states.

---

# 19. Monitor Interaction

When Java code uses:

```java
synchronized (lock) {
    // critical section
}
```

the JVM must coordinate access to the monitor associated with the lock object.

Conceptually:

```text
Java Object
     |
     +-- Monitor
           |
           +-- Owner Thread
           |
           +-- Waiting Threads
```

If Thread A owns the monitor and Thread B attempts to enter:

```text
Thread A → owns monitor

Thread B → waits to acquire monitor
```

Thread B can appear as:

```text
BLOCKED
```

in Java thread-state information.

---

# 20. JVM and `wait()`

Consider:

```java
synchronized (lock) {
    lock.wait();
}
```

The thread:

1. owns the monitor
2. calls `wait()`
3. releases the monitor
4. enters a waiting state
5. can later be notified
6. must reacquire the monitor before continuing

Conceptually:

```text
RUNNING
   ↓
wait()
   ↓
release monitor
   ↓
WAITING
   ↓
notify()
   ↓
attempt monitor reacquisition
   ↓
RUNNABLE
```

This is different from simply sleeping.

---

# 21. JVM Parking

Java provides low-level coordination through:

```java
LockSupport.park();
LockSupport.unpark(thread);
```

Conceptually:

```text
Thread
  ↓
park()
  ↓
parked
  ↓
unpark()
  ↓
eligible to continue
```

`LockSupport` is an important building block for higher-level concurrency utilities.

For example, parts of Java's locking and synchronization infrastructure use parking mechanisms.

---

# 22. Thread Startup at a High Level

When:

```java
thread.start();
```

is invoked, conceptually:

```text
1. Java Thread object exists
          ↓
2. JVM validates thread state
          ↓
3. JVM initializes thread execution state
          ↓
4. JVM/native runtime creates or starts platform execution
          ↓
5. Thread becomes runnable
          ↓
6. Scheduler eventually executes it
          ↓
7. JVM invokes run()
```

The exact internal sequence is JVM implementation-specific.

The key point is:

> `start()` establishes a new execution context; `run()` is the code executed within that context.

---

# 23. Thread Termination

Suppose:

```java
Thread thread = new Thread(() -> {
    process();
});
```

After `process()` returns:

```text
run()
  ↓
returns
  ↓
thread execution completes
  ↓
TERMINATED
```

A thread cannot normally be restarted.

Example:

```java
Thread thread = new Thread(task);

thread.start();
thread.start(); // IllegalThreadStateException
```

A `Thread` instance represents a single thread execution lifecycle.

---

# 24. What Happens to the Thread Stack?

When a platform thread terminates, its execution stack is no longer used for active execution.

Conceptually:

```text
Running Thread
      ↓
run() returns
      ↓
TERMINATED
      ↓
Execution stack no longer active
```

The JVM and native runtime reclaim resources according to their implementation and lifecycle rules.

---

# 25. Thread Creation Cost

Creating a platform thread involves more than allocating a Java object.

Conceptually:

```text
new Thread()
      ↓
Java object allocation
```

followed by:

```text
start()
      ↓
JVM/native thread initialization
      ↓
Native thread resources
      ↓
Stack setup
      ↓
OS scheduling participation
```

Therefore:

```text
Thread object creation
```

and:

```text
Thread execution startup
```

are different costs.

---

# 26. Why Thread Pools Matter

Because platform thread creation has non-trivial cost, applications often reuse threads.

```text
Without Pool:

Task 1 → create thread
Task 2 → create thread
Task 3 → create thread
Task 4 → create thread
```

With a pool:

```text
                    +---------+
Task 1 ────────────>|         |
Task 2 ────────────>|  Queue  |
Task 3 ────────────>|         |
                    +----+----+
                         |
                +--------+--------+
                |        |        |
               T1       T2       T3
```

The same platform threads execute many tasks.

---

# 27. Thread Pool Does Not Remove OS Threads

A common misconception is:

> "ExecutorService creates lightweight threads."

Not necessarily.

A traditional:

```java
Executors.newFixedThreadPool(10)
```

creates platform worker threads.

Conceptually:

```text
ExecutorService
      ↓
10 Java Platform Threads
      ↓
10 Native OS Threads
```

The executor primarily controls **how tasks are assigned to threads**.

It does not magically eliminate the cost of platform threads.

---

# 28. JVM Thread and CPU Execution

The JVM does not execute Java instructions independently of the hardware.

Depending on execution mode and compiled code, Java code is executed through mechanisms including:

* interpreter
* JIT-compiled native code
* runtime stubs
* native/JVM runtime code

Conceptually:

```text
Java Bytecode
     ↓
Interpreter / JIT
     ↓
Machine Code
     ↓
CPU
```

A Java thread provides the execution context in which these instructions execute.

---

# 29. JIT Compilation and Threads

The JIT compiler can optimize frequently executed Java code.

Example:

```java
for (int i = 0; i < 1_000_000; i++) {
    calculate(i);
}
```

The JVM may eventually compile hot code into optimized machine code.

Multiple threads can execute compiled code concurrently.

```text
Thread A ──→ Compiled Code ──→ CPU Core 0
Thread B ──→ Compiled Code ──→ CPU Core 1
```

Concurrency correctness still depends on the Java Memory Model and synchronization mechanisms.

---

# 30. Safepoints

The JVM periodically reaches points where certain VM operations can safely coordinate or inspect application threads.

These are commonly referred to as **safepoints**.

They can be relevant to operations such as:

* garbage collection
* deoptimization
* certain JVM maintenance operations
* thread inspection

Conceptually:

```text
Thread execution
      ↓
Safepoint
      ↓
JVM coordination
      ↓
Threads continue
```

Modern JVM implementations have evolved significantly in how they manage safepoints and thread handshakes, so exact behavior is JVM-version dependent.

---

# 31. Thread Handshakes

Modern JVMs can perform certain operations on individual threads without requiring every thread to stop for a global safepoint.

Conceptually:

```text
Thread A ──→ continues
Thread B ──→ handshake requested
Thread C ──→ continues
```

This allows some JVM operations to target specific threads.

This distinction becomes useful when studying modern HotSpot internals and JVM diagnostics.

---

# 32. Thread Dumps

A thread dump provides a snapshot of JVM thread activity.

It can show:

* thread names
* thread states
* stack traces
* locks
* monitors
* blocked threads
* waiting threads
* deadlocks

Example conceptual output:

```text
"payment-worker-1" WAITING
    at ...
    - waiting on <0x...>

"payment-worker-2" BLOCKED
    at ...
    - waiting to lock <0x...>
```

Thread dumps are extremely useful for production troubleshooting.

---

# 33. What Thread Dumps Reveal

Suppose:

```text
Thread A → BLOCKED
Thread B → owns lock
```

You can investigate:

```text
Who owns the lock?
Where was the lock acquired?
What is the owner doing?
Why is it holding the lock?
```

For deadlocks:

```text
Thread A → waiting for Lock B
Thread B → waiting for Lock A
```

A thread dump can often expose this dependency.

---

# 34. Thread State Is Not Enough

Knowing:

```text
BLOCKED
```

does not explain the entire problem.

You need:

```text
Thread state
+
stack trace
+
lock owner
+
application context
+
CPU utilization
+
request/transaction context
```

Production debugging should therefore combine thread dumps with:

* application logs
* metrics
* CPU profiles
* lock diagnostics
* tracing

---

# 35. Thread-Local Data Internals

A simplified conceptual model of `ThreadLocal` is:

```text
Thread
  |
  +-- ThreadLocalMap
        |
        +-- ThreadLocal A → Value A
        |
        +-- ThreadLocal B → Value B
```

The actual implementation has important details such as weak references to `ThreadLocal` keys.

This means careless use of `ThreadLocal`, especially with long-lived pool threads, can retain values longer than expected.

For example:

```text
Thread Pool
   ↓
Long-lived worker thread
   ↓
ThreadLocal value
   ↓
Value remains associated with worker
```

Always remove thread-local state when appropriate:

```java
try {
    threadLocal.set(value);
    process();
} finally {
    threadLocal.remove();
}
```

---

# 36. Thread Pools + ThreadLocal

This is especially important in server applications.

Suppose:

```text
Request A
   ↓
Worker Thread 1
   ↓
ThreadLocal = user-specific data
```

After Request A completes:

```text
Worker Thread 1
   ↓
reused for Request B
```

If the thread-local value is not cleared, Request B may observe stale state.

Therefore:

> Thread-local data belongs to the thread, not automatically to the logical request.

This is a major production consideration.

---

# 37. Thread Context and InheritableThreadLocal

Java also provides:

```java
InheritableThreadLocal
```

which can propagate values when a child platform thread is created.

However, it should not be casually assumed to work as request-context propagation across thread pools or asynchronous execution.

For modern asynchronous applications, explicit context propagation mechanisms are often more appropriate.

---

# 38. Platform Threads and Virtual Threads

The JVM has fundamentally different considerations for virtual threads.

### Platform thread

```text
Java Thread
     ↓
Native OS Thread
```

### Virtual thread

```text
Java Virtual Thread
        ↓
JVM-managed execution state
        ↓
Carrier Platform Thread
        ↓
OS Thread
```

A virtual thread is therefore not simply a platform thread with a smaller stack.

It is a different execution model.

---

# 39. Virtual Thread Mounting

Conceptually:

```text
Virtual Thread A
      ↓
   mounted
      ↓
Carrier Thread 1
      ↓
CPU
```

When the virtual thread reaches a point where it can suspend:

```text
Virtual Thread A
      ↓
unmount / suspend
      ↓
Carrier Thread 1 becomes available
      ↓
Virtual Thread B executes
```

This allows many virtual threads to share a relatively small carrier-thread pool.

---

# 40. JVM Thread Model Summary

### Platform Thread

```text
+-----------------------+
| java.lang.Thread      |
+-----------+-----------+
            |
            ↓
+-----------------------+
| JVM Thread State      |
+-----------+-----------+
            |
            ↓
+-----------------------+
| Native OS Thread      |
+-----------+-----------+
            |
            ↓
+-----------------------+
| OS Scheduler          |
+-----------+-----------+
            |
            ↓
+-----------------------+
| CPU Core              |
+-----------------------+
```

### Virtual Thread

```text
+-----------------------+
| java.lang.Thread      |
| Virtual Thread        |
+-----------+-----------+
            |
            ↓
+-----------------------+
| JVM-managed state     |
+-----------+-----------+
            |
            ↓
+-----------------------+
| Carrier Platform      |
| Thread                |
+-----------+-----------+
            |
            ↓
+-----------------------+
| Native OS Thread      |
+-----------+-----------+
            |
            ↓
+-----------------------+
| CPU Core              |
+-----------------------+
```

---

# 41. Important JVM Internals to Remember

```text
Thread object
     ↓
Thread lifecycle
     ↓
JVM thread representation
     ↓
Thread stack
     ↓
Stack frames
     ↓
Thread-local state
     ↓
Synchronization state
     ↓
Native thread
     ↓
OS scheduler
     ↓
CPU
```

Each layer solves a different problem.

---

# 42. Common Interview Traps

### Trap 1

**Question:** Does creating a `Thread` create an OS thread?

**Answer:** Merely constructing a `Thread` object does not start execution. For a platform thread, the native execution thread is associated with starting the thread.

---

### Trap 2

**Question:** Is `Thread` itself the OS thread?

**Answer:** No. `java.lang.Thread` is a Java-level abstraction representing a thread of execution.

---

### Trap 3

**Question:** Does `run()` create a new thread?

**Answer:** No.

```java
thread.run();
```

is an ordinary method invocation.

```java
thread.start();
```

starts the thread.

---

### Trap 4

**Question:** Does `RUNNABLE` mean the thread is running?

**Answer:** Not necessarily. It means the JVM considers the thread runnable; it may be executing or waiting for CPU time.

---

### Trap 5

**Question:** Does every thread have its own heap?

**Answer:** No. Threads in the same JVM share the heap.

---

### Trap 6

**Question:** Are local variables shared?

**Answer:** Local variables belong to individual stack frames. However, a local reference can point to a shared heap object.

---

### Trap 7

**Question:** Does `interrupt()` kill a thread?

**Answer:** No. It requests interruption and relies on the target thread or blocking operation to respond appropriately.

---

### Trap 8

**Question:** Does a thread pool eliminate OS-thread overhead?

**Answer:** No. Traditional executors use platform threads, which are backed by OS threads. The pool mainly reuses and limits them.

---

# 43. Interview Questions

## Basic

1. What is a Java `Thread` internally?
2. What happens when `Thread.start()` is called?
3. What is the difference between `start()` and `run()`?
4. Does every Java thread have its own stack?
5. Is the Java heap shared between threads?
6. What is a stack frame?
7. What does `Thread.currentThread()` return?
8. What is a daemon thread?
9. What is `ThreadLocal`?
10. What are Java thread states?

## Intermediate

1. How does a Java platform thread map to an OS thread?
2. What happens internally when a platform thread is started?
3. Why is `RUNNABLE` not equivalent to "currently executing"?
4. What happens to a thread's stack when the thread terminates?
5. How does `ThreadLocal` work conceptually?
6. Why can `ThreadLocal` be dangerous with thread pools?
7. How does `wait()` interact with a monitor?
8. What happens when a thread calls `LockSupport.park()`?
9. How does a thread become `BLOCKED`?
10. Why are thread names important in production debugging?

## SDE2 / Advanced

1. Explain the lifecycle of a Java platform thread from `new Thread()` to termination.
2. What JVM and native resources are involved in platform-thread creation?
3. Explain the relationship between Java thread state and OS thread state.
4. What is the difference between a Java stack and the Java heap?
5. How does `ThreadLocal` interact with executor thread reuse?
6. What information can a thread dump provide?
7. How does the JVM coordinate thread execution with JIT-compiled code?
8. What are safepoints?
9. What are JVM thread handshakes?
10. Explain platform-thread vs virtual-thread execution models.

## SDE3 / Deep Dive

1. Explain the complete JVM thread execution model.
2. How does `Thread.start()` eventually result in native thread execution?
3. What JVM responsibilities exist between a Java `Thread` object and an OS thread?
4. How do JVM thread stacks relate to native thread stacks?
5. How does JVM scheduling differ from OS scheduling for virtual threads?
6. What happens to a carrier thread when a virtual thread blocks?
7. How would you diagnose a production thread leak?
8. How would you diagnose thread-pool exhaustion using thread dumps?
9. How can `ThreadLocal` cause production memory/resource issues?
10. What is the relationship between JVM safepoints, thread states, and thread diagnostics?

---

# 44. Key Takeaways

```text
1. java.lang.Thread is a Java-level abstraction.

2. Creating a Thread object is different from starting it.

3. start() establishes actual thread execution; run() is just the task entry point.

4. Platform Java threads are backed by native OS threads in modern mainstream JVMs.

5. Each platform thread has its own execution stack.

6. Threads share the JVM heap.

7. Stack frames represent individual method invocations.

8. ThreadLocal associates data with individual threads.

9. Thread interruption is cooperative, not forced termination.

10. synchronized, wait(), LockSupport, and other concurrency primitives
    interact with JVM thread coordination mechanisms.

11. Thread dumps provide valuable information about JVM thread state,
    stacks, locks, and blocking.

12. Traditional executor thread pools reuse platform threads.

13. Virtual threads use a different JVM-managed execution model.

14. Understanding JVM threads requires understanding the interaction
    between Java, the JVM, the OS, and the CPU.
```

---

# 45. One-Line Mental Model

> **A Java `Thread` is a JVM-level execution abstraction; for platform threads it is backed by a native OS thread with its own execution stack, while the JVM manages Java-level state, synchronization, and execution semantics before the OS ultimately schedules the underlying execution on CPU cores.**

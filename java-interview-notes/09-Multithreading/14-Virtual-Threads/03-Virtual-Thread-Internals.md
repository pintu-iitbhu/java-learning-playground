# Virtual Thread Internals

> **Java Version:** Java 21+
> **Deep-Dive Level:** Advanced → JVM Internals
> **Primary JEP:** JEP 444 — Virtual Threads
> **Related JEP:** JEP 491 — Synchronize Virtual Threads without Pinning
> **Related Topics:** JVM Threads, OS Threads, Continuations, Stack Chunks, ForkJoinPool, Scheduler, Mounting, Unmounting, Pinning, Blocking I/O

---

# 1. Why Understand Virtual Thread Internals?

Knowing how to create a virtual thread is not enough for advanced Java concurrency.

For example:

```java
Thread.startVirtualThread(() -> {
    callDatabase();
});
```

looks simple.

But internally, several things happen:

```text
Application Code
      ↓
Virtual Thread
      ↓
JVM Scheduler
      ↓
Mount
      ↓
Carrier / Platform Thread
      ↓
OS Scheduler
      ↓
CPU
```

When the thread blocks:

```text
Virtual Thread
      ↓
Blocking I/O
      ↓
Unmount
      ↓
Carrier released
      ↓
Another Virtual Thread runs
```

Understanding this execution model explains why virtual threads can support very high concurrency.

Virtual threads were finalized in Java 21 through JEP 444.

---

# 2. The Core Architecture

The most important diagram is:

```text
                         Java Application
                                │
                                ↓
                     ┌─────────────────────┐
                     │   Virtual Threads   │
                     │                     │
                     │ VT1 VT2 VT3 ...    │
                     └──────────┬──────────┘
                                │
                                ↓
                     JVM Virtual Thread
                         Scheduler
                                │
                                ↓
                  ┌────────────────────────┐
                  │ Carrier / Platform     │
                  │ Threads                │
                  └───────────┬────────────┘
                              │
                              ↓
                       OS Scheduler
                              │
                              ↓
                         CPU Cores
```

There are therefore **three important scheduling layers**:

```text
Virtual Thread
      ↓
JVM Scheduler
      ↓
Platform / Carrier Thread
      ↓
OS Scheduler
      ↓
CPU
```

The application normally interacts only with the virtual thread.

---

# 3. Platform Threads vs Virtual Threads Internally

## Platform Thread

A platform thread captures its underlying OS thread for its entire lifetime.

```text
Java Thread
     │
     ↓
Platform Thread
     │
     ↓
OS Thread
     │
     ↓
CPU
```

The OS schedules it.

---

## Virtual Thread

A virtual thread does not capture a particular OS thread for its entire lifetime.

```text
Virtual Thread
      │
      ↓
JVM Scheduler
      │
      ↓
Carrier Thread A
      │
      ↓
OS Thread
```

Later:

```text
Virtual Thread
      │
      ↓
Unmount
      │
      ↓
Carrier A released
```

Later still:

```text
Virtual Thread
      │
      ↓
Mount
      │
      ↓
Carrier Thread B
```

Therefore:

> A virtual thread can execute on different carrier threads during its lifetime.

---

# 4. M:N Scheduling

Virtual threads use an **M:N scheduling model**.

Where:

```text
M = number of virtual threads

N = number of carrier/platform threads
```

Conceptually:

```text
M Virtual Threads
        │
        ↓
   JVM Scheduler
        │
        ↓
N Carrier Threads
        │
        ↓
N OS Threads
```

For example:

```text
100,000 Virtual Threads
          ↓
JVM Scheduler
          ↓
8–100 Carrier Threads
```

The exact number of carrier threads is runtime-dependent and configurable through JVM scheduler settings.

JEP 444 describes the virtual-thread scheduler as a work-stealing `ForkJoinPool` operating in FIFO mode. Its default parallelism is the number of available processors, with scheduler-related system properties available for tuning.

---

# 5. The Virtual Thread Scheduler

The JVM has a scheduler dedicated to virtual threads.

Conceptually:

```text
Runnable Virtual Threads
        │
        ↓
┌─────────────────────┐
│ Virtual Thread      │
│ Scheduler            │
└──────────┬──────────┘
           │
     ┌─────┼─────┐
     ↓     ↓     ↓
 Carrier Carrier Carrier
    1        2       3
```

The scheduler decides which runnable virtual thread should execute on an available carrier.

The scheduler is implemented using a work-stealing `ForkJoinPool` in FIFO mode. It is distinct from the common `ForkJoinPool` used by mechanisms such as parallel streams.

---

# 6. Scheduler Parallelism

The scheduler's parallelism represents how many platform threads are available to execute virtual threads.

Conceptually:

```text
Scheduler Parallelism
        ↓
Number of carrier/platform threads
        ↓
CPU execution capacity
```

By default, scheduler parallelism is based on the number of available processors.

The relevant system property is:

```text
jdk.virtualThreadScheduler.parallelism
```

The scheduler also has:

```text
jdk.virtualThreadScheduler.maxPoolSize
```

which controls the maximum number of platform threads available to the scheduler.

These are advanced JVM tuning options and should not be changed casually.

---

# 7. Important: Virtual Threads Are Not Directly Scheduled on CPU Cores

A common misconception is:

```text
Virtual Thread
      ↓
CPU Core
```

This is not the correct abstraction.

Instead:

```text
Virtual Thread
      ↓
JVM Scheduler
      ↓
Carrier / Platform Thread
      ↓
OS Scheduler
      ↓
CPU Core
```

The JVM schedules virtual threads onto platform threads.

The operating system schedules those platform threads onto CPU cores.

---

# 8. Mounting

When a virtual thread is ready to execute, the JVM scheduler **mounts** it onto a carrier thread.

Conceptually:

```text
Virtual Thread VT1
        │
        │ mount
        ↓
Carrier Thread C1
        │
        ↓
OS Thread
        │
        ↓
CPU
```

After mounting:

```java
Thread.currentThread()
```

still returns:

```text
VT1
```

not:

```text
C1
```

The carrier is intentionally hidden from normal Java application code.

JEP 444 explicitly states that the identity of the carrier is unavailable to the virtual thread; `Thread.currentThread()` returns the virtual thread itself.

---

# 9. Unmounting

When a virtual thread performs a blocking operation that supports virtual-thread suspension, it can **unmount** from its carrier.

Example:

```java
Thread.startVirtualThread(() -> {

    database.query();

});
```

Conceptually:

```text
VT1
 │
 ↓
database.query()
 │
 ↓
blocking
 │
 ↓
unmount
 │
 ↓
Carrier released
```

The carrier can now execute another virtual thread:

```text
Carrier C1
    │
    ├── VT1 blocks
    │
    └── VT2 runs
```

This is the core mechanism behind virtual-thread scalability.

---

# 10. Complete Mount / Unmount Cycle

Consider:

```java
void process() {

    calculate();

    database.query();

    calculateAgain();
}
```

Execution can look conceptually like:

```text
Step 1

VT1
 ↓
mount
 ↓
Carrier C1
 ↓
CPU
 ↓
calculate()
```

Then:

```text
Step 2

VT1
 ↓
database.query()
 ↓
blocking
```

Then:

```text
Step 3

VT1
 ↓
unmount
 ↓
Carrier C1 released
```

Then:

```text
Step 4

Carrier C1
 ↓
mount VT2
 ↓
execute VT2
```

Later:

```text
Step 5

Database ready
 ↓
VT1 becomes runnable
 ↓
Scheduler
 ↓
mount VT1
 ↓
Carrier C2
```

Notice:

```text
VT1 initially ran on C1
VT1 later ran on C2
```

There is no permanent carrier affinity.

---

# 11. Carrier Affinity

Virtual threads do not maintain permanent affinity with a carrier.

For example:

```text
Time T1:

VT1 → Carrier C1


Time T2:

VT1 → Carrier C2


Time T3:

VT1 → Carrier C3
```

This is an important abstraction.

Application code should not depend on:

```text
"this virtual thread always runs on this OS thread"
```

because that assumption is invalid.

---

# 12. `Thread.currentThread()`

Suppose:

```java
Thread.startVirtualThread(() -> {

    Thread current =
            Thread.currentThread();

    System.out.println(current.isVirtual());

});
```

The result is:

```text
true
```

Even though the code is executing on a carrier platform thread underneath.

The application sees:

```text
Virtual Thread
```

not:

```text
Carrier Thread
```

This separation is fundamental to the virtual-thread abstraction.

---

# 13. Carrier Thread Identity Is Hidden

Suppose:

```text
VT1 → Carrier C1
```

Then:

```java
Thread.currentThread()
```

returns:

```text
VT1
```

not:

```text
C1
```

Similarly, thread-local variables belonging to the carrier are not automatically exposed to the virtual thread.

JEP 444 explicitly defines this logical separation between virtual threads and their carriers.

---

# 14. Why Mounting and Unmounting Matter

Without unmounting:

```text
100,000 Virtual Threads
        ↓
100,000 blocked carriers
        ↓
No scalability
```

With unmounting:

```text
100,000 Virtual Threads
        ↓
Many waiting
        ↓
Small number runnable
        ↓
Small number of carriers
        ↓
High concurrency
```

Therefore:

> **The scalability of virtual threads comes primarily from being able to suspend virtual-thread execution without permanently occupying an OS thread.**

---

# 15. Blocking I/O

The classic example is network I/O.

```java
InputStream input =
        socket.getInputStream();

int value = input.read();
```

Conceptually:

```text
VT1
 ↓
read()
 ↓
No data available
 ↓
Virtual Thread blocks
 ↓
Unmount
 ↓
Carrier released
```

The underlying JDK I/O implementation can arrange for the virtual thread to be resumed when the operation is ready.

JEP 444 describes this as transparently using non-blocking OS mechanisms where appropriate and suspending the virtual thread until it can resume.

---

# 16. Blocking Does Not Always Mean Unmounting

This is an important nuance.

Do not assume:

```text
blocking operation
=
always unmount
```

Some blocking operations cannot unmount the virtual thread because of OS or JDK implementation limitations.

In those cases:

```text
Virtual Thread
      ↓
Blocking operation
      ↓
Carrier remains occupied
```

The JDK may compensate for some such operations by temporarily increasing scheduler parallelism.

---

# 17. Parking

A major building block behind virtual-thread suspension is:

```java
LockSupport.park();
```

and:

```java
LockSupport.unpark(thread);
```

Conceptually:

```text
Virtual Thread
      ↓
park()
      ↓
Suspend
      ↓
Unmount
      ↓
Carrier released
```

Later:

```text
unpark()
   ↓
Virtual Thread becomes runnable
   ↓
Scheduler
   ↓
Mount
   ↓
Continue
```

The virtual-thread implementation integrates with `LockSupport`, which allows many concurrency utilities to park virtual threads without unnecessarily blocking carrier threads.

---

# 18. Why `LockSupport` Matters

Many Java concurrency APIs ultimately depend on parking mechanisms.

Examples include:

```text
ReentrantLock
Semaphore
BlockingQueue
Condition
Future
```

Therefore:

```text
LockSupport
     ↓
Parking mechanism
     ↓
Concurrency utilities
     ↓
Virtual-thread friendly blocking
```

This is one reason existing Java concurrency APIs can work with virtual threads without requiring completely different APIs.

---

# 19. Continuations

One of the most important implementation concepts is the **continuation**.

A continuation represents the suspended execution state of a computation so that it can later resume from where it stopped.

Conceptually:

```text
Execution

A()
 ↓
B()
 ↓
C()
 ↓
BLOCK
```

The virtual thread needs to preserve:

```text
Where was I?
What methods were active?
What local state is needed?
Where should execution continue?
```

The continuation provides the mechanism for suspending and resuming that execution.

Conceptually:

```text
Running
   ↓
Freeze execution state
   ↓
Store continuation
   ↓
Unmount
   ↓
Later
   ↓
Restore continuation
   ↓
Continue
```

---

# 20. Continuation Mental Model

Imagine:

```java
void process() {
    stepA();
    stepB();
    stepC();
}
```

At a blocking point inside `stepB()`:

```text
process()
   │
   └── stepB()
         │
         └── BLOCK
```

The virtual thread needs to preserve enough execution state to resume:

```text
process()
   │
   └── stepB()
         │
         └── resume here
```

It does not restart the method from the beginning.

---

# 21. Continuation vs OS Context Switch

Do not confuse these.

### OS Thread Context Switch

```text
Thread A
   ↓
CPU registers
   ↓
OS saves state
   ↓
Thread B
```

### Virtual Thread Suspension

Conceptually:

```text
Virtual Thread A
       ↓
Freeze execution state
       ↓
Unmount from carrier
       ↓
Carrier executes Virtual Thread B
```

The JVM can move the virtual thread's execution between carriers without requiring the virtual thread to own a dedicated OS thread.

---

# 22. Virtual Thread Stack

Traditional platform threads have native stacks associated with their underlying OS threads.

Virtual threads use JVM-managed stack representation.

JEP 444 describes virtual-thread stacks as being stored in the Java heap using **stack chunk objects**. These chunks can grow and shrink as the virtual thread executes.

Conceptually:

```text
Virtual Thread
      │
      ↓
Stack
      │
      ├── Stack Chunk
      ├── Stack Chunk
      └── Stack Chunk
```

This is fundamentally different from reserving one large native stack per thread.

---

# 23. Stack Chunks

A virtual thread's stack is represented as chunks.

Conceptually:

```text
Virtual Thread
       │
       ↓
┌─────────────────┐
│ Stack Chunk #1  │
├─────────────────┤
│ Stack Chunk #2  │
├─────────────────┤
│ Stack Chunk #3  │
└─────────────────┘
```

As execution becomes deeper:

```text
More stack depth
      ↓
More chunks
```

As execution becomes shallower:

```text
Less stack depth
      ↓
Chunks can become unnecessary
```

This allows the runtime to manage memory more dynamically.

---

# 24. Why Heap-Based Stack Chunks Matter

Suppose an application has:

```text
1,000,000 Virtual Threads
```

If every thread required a large dedicated native stack reservation, this would be impractical.

Instead:

```text
Virtual Thread
      ↓
Small / dynamically managed stack representation
      ↓
Heap
```

This contributes significantly to the ability to support very large numbers of virtual threads.

---

# 25. Stack Growth

Suppose:

```java
void a() {
    b();
}

void b() {
    c();
}

void c() {
    d();
}
```

The call stack grows:

```text
a()
 ↓
b()
 ↓
c()
 ↓
d()
```

For a virtual thread, its stack representation can grow using additional stack chunks.

Conceptually:

```text
Before:

VT
└── Chunk 1


After deeper calls:

VT
├── Chunk 1
├── Chunk 2
└── Chunk 3
```

---

# 26. Stack Shrinking

When the execution becomes shallower:

```text
d()
 ↓
return
 ↓
c()
 ↓
return
```

some stack state is no longer needed.

The virtual-thread stack representation can shrink as execution evolves.

This dynamic representation is one of the reasons virtual threads can remain lightweight even when large numbers exist.

---

# 27. Virtual Thread Stacks and Garbage Collection

Virtual-thread stack chunks are Java heap objects.

Therefore:

```text
Virtual Thread Stack
        ↓
Heap
        ↓
Garbage Collector
```

This is an important difference from traditional native thread stacks.

JEP 444 also notes that virtual-thread stacks are not GC roots in the same way as platform-thread stacks.

---

# 28. Virtual Threads and Memory

Virtual threads are lightweight, but:

```text
Lightweight
≠
Zero memory
```

If you create:

```text
1,000,000 Virtual Threads
```

you still have:

```text
1,000,000 Thread objects
+
application state
+
stack chunks
+
ThreadLocal state
+
other referenced objects
```

Therefore:

```text
Virtual Threads
      ↓
High concurrency
      ≠
Unlimited memory
```

---

# 29. Local Variables Across Suspension

Consider:

```java
void process() {

    User user = loadUser();

    databaseCall();

    System.out.println(user);
}
```

If the virtual thread blocks during:

```java
databaseCall();
```

the execution must later resume with the required state, including the relevant local variables.

Conceptually:

```text
Virtual Thread
      │
      ├── user
      ├── current execution point
      └── stack state
```

This is one advantage of the thread-per-task model over callback-heavy asynchronous code: the state of the request can remain naturally represented by the thread's execution stack.

---

# 30. Mounting and Stack State

A useful advanced mental model:

```text
Virtual Thread
      │
      ↓
Stack Chunks
      │
      ↓
Continuation
      │
      ↓
Mount
      │
      ↓
Carrier Thread
```

When unmounted:

```text
Carrier
   ↑
released

Virtual Thread
   │
   ↓
continuation + stack state
   │
   ↓
waiting
```

When resumed:

```text
waiting
   ↓
scheduler
   ↓
mount
   ↓
carrier
   ↓
restore execution
   ↓
continue
```

---

# 31. Freezing and Thawing

A useful implementation-level vocabulary is:

### Freeze

Capture the virtual thread's current execution state so it can be suspended.

```text
Running
  ↓
Freeze
  ↓
Stack state preserved
```

### Thaw

Restore the suspended execution state so the virtual thread can continue.

```text
Suspended
  ↓
Thaw
  ↓
Continue execution
```

These concepts are closely related to the JVM's continuation implementation.

Do not interpret them as public Java APIs; they are implementation concepts.

---

# 32. Scheduler Does Not Require Cooperative Yielding

A common misconception is:

> "Virtual threads must explicitly yield."

No.

Application code does not need to call:

```java
Thread.yield();
```

to make virtual threads work.

Virtual threads are not designed around application-level cooperative scheduling.

The JVM handles mounting and unmounting transparently. JEP 444 explicitly states that application code does not need to explicitly hand control back to the scheduler.

---

# 33. Time Sharing

The virtual-thread scheduler does not currently implement the same kind of time-sharing preemption for virtual threads that one might associate with OS scheduling.

JEP 444 explains that the scheduler does not currently implement time sharing for virtual threads.

This means CPU-heavy virtual threads deserve special attention.

Example:

```text
VT1
 ↓
CPU-heavy loop
 ↓
Carrier remains busy
```

If there are too few carriers relative to runnable CPU-heavy work, other virtual threads can experience increased latency.

This is another reason virtual threads are primarily aimed at high-concurrency workloads with substantial blocking/waiting.

---

# 34. CPU-Bound Virtual Threads

Consider:

```java
Thread.startVirtualThread(() -> {

    while (true) {
        calculate();
    }

});
```

There is no blocking point.

Therefore:

```text
VT1
 ↓
Runnable
 ↓
CPU
 ↓
Carrier occupied
```

Creating:

```text
100,000 CPU-bound virtual threads
```

does not create:

```text
100,000 CPUs
```

The workload remains limited by:

```text
CPU cores
```

and scheduler behavior.

---

# 35. Virtual Threads Are Primarily About Waiting

A powerful mental model is:

```text
Platform Thread:

CPU work ─── waiting ─── CPU work
             │
             └── OS thread remains associated


Virtual Thread:

CPU work ─── waiting ─── CPU work
             │
             └── virtual thread can often unmount
```

Therefore:

> **Virtual threads make large numbers of waiting tasks practical.**

---

# 36. Pinning

Pinning occurs when a virtual thread cannot unmount from its carrier during certain blocking situations.

Current Java behavior is important here.

In **Java 21–23**, entering a `synchronized` block/method or executing native/foreign code could cause pinning during blocking operations.

Starting with **Java 24**, JEP 491 changed the implementation so that `synchronized` no longer causes the previous class of virtual-thread pinning in normal cases.

Current Oracle documentation describes the remaining primary pinning case as execution of native methods or foreign functions.

Therefore:

```text
Java 21–23
-----------
synchronized + blocking
        ↓
possible pinning

native / foreign function
        ↓
possible pinning
```

Whereas current Java:

```text
Java 24+
--------
synchronized
        ↓
virtual thread can generally unmount

native / foreign function
        ↓
remaining important pinning case
```

This version distinction is extremely important in interviews.

---

# 37. Why Did `synchronized` Originally Cause Pinning?

Before JEP 491, monitor ownership was associated with the carrier platform thread.

Suppose:

```text
VT1
 ↓
Carrier C1
 ↓
synchronized(lock)
```

If VT1 unmounted while holding the monitor:

```text
VT1 → unmounted
C1 → free
```

and C1 later ran VT2, the JVM's old monitor bookkeeping could incorrectly associate the monitor with the carrier.

JEP 491 changed the implementation so that virtual threads can acquire, hold, and release monitors independently of their carriers.

---

# 38. JEP 491

**JEP 491 — Synchronize Virtual Threads without Pinning** was delivered in Java 24.

Its goal was to allow virtual threads to block in:

```java
synchronized (...) {
    ...
}
```

without unnecessarily holding onto their carrier platform threads.

The implementation changed monitor bookkeeping so that virtual threads can safely unmount while holding or waiting for monitors.

This means older advice such as:

> "Always replace `synchronized` with `ReentrantLock` when using virtual threads"

is outdated for modern Java.

---

# 39. Current Pinning Model

For modern Java, think:

```text
Virtual Thread
      │
      ├── normal Java code
      │       ↓
      │   can mount/unmount
      │
      ├── blocking I/O
      │       ↓
      │   generally unmounts
      │
      ├── synchronized
      │       ↓
      │   no longer the old pinning problem
      │
      └── native / foreign function
              ↓
          may pin carrier
```

The exact behavior of a particular native/foreign interaction depends on how it interacts with the JVM and blocking.

---

# 40. Native Code and Pinning

Consider:

```java
native void nativeOperation();
```

If a virtual thread enters native code:

```text
Virtual Thread
      ↓
Native Method
      ↓
Carrier
      ↓
OS Thread
```

The JVM cannot freely move Java execution state across carriers while native code depends on the underlying native thread state.

Therefore, native/foreign execution is an important remaining source of pinning.

---

# 41. Why Pinning Matters

Suppose:

```text
100 Carrier Threads
```

and:

```text
100 Virtual Threads
```

become pinned for a long time.

Then:

```text
100 carriers
      ↓
100 pinned
      ↓
0 carriers available
```

Even if:

```text
100,000 other virtual threads
```

are waiting to execute, they cannot make progress until carrier capacity becomes available.

Therefore:

```text
Frequent + long-lived pinning
        ↓
Reduced scalability
```

---

# 42. Pinning vs Blocking

These are not the same.

### Normal blocking

```text
Virtual Thread
      ↓
Blocking I/O
      ↓
Unmount
      ↓
Carrier released
```

### Pinned blocking

```text
Virtual Thread
      ↓
Blocking operation
      ↓
Cannot unmount
      ↓
Carrier remains occupied
```

The difference is:

```text
Blocking
    ≠
Pinning
```

---

# 43. Scheduler Compensation

Some blocking operations that cannot unmount may cause the scheduler to temporarily expand its platform-thread parallelism.

JEP 444 describes this compensation for certain blocking operations caused by OS or JDK limitations.

However, this should not be treated as a universal solution.

For pinning, the scheduler does not simply compensate indefinitely.

The application should avoid pathological carrier capture.

---

# 44. Virtual Threads and `Object.wait()`

`Object.wait()` has historically had special implementation considerations.

Modern JDKs have evolved the implementation of synchronization and monitor waiting, so the behavior should be understood against the Java version being used.

For interview purposes:

```text
Don't memorize:

"Object.wait always pins."

Instead remember:

"Virtual-thread parking/blocking behavior depends on whether
the JVM can suspend the virtual thread without retaining
the carrier."
```

---

# 45. Virtual Thread State

A virtual thread can conceptually be in states such as:

```text
NEW
 ↓
RUNNABLE
 ↓
RUNNING ON CARRIER
 ↓
BLOCKED / WAITING / PARKED
 ↓
RUNNABLE
 ↓
RUNNING ON ANOTHER CARRIER
 ↓
TERMINATED
```

The important difference is:

```text
RUNNABLE
```

does not imply:

```text
permanently assigned to an OS thread
```

---

# 46. RUNNABLE Does Not Mean "Currently on CPU"

This is true for Java threads generally, but it is particularly useful with virtual threads.

A virtual thread can be:

```text
RUNNABLE
```

while waiting to be scheduled.

Conceptually:

```text
Runnable Virtual Threads
      │
      ↓
Scheduler queue
      │
      ↓
Carrier available
      │
      ↓
Execute
```

---

# 47. Thread State vs Carrier State

These are separate concepts.

```text
Virtual Thread State
--------------------
RUNNABLE
WAITING
TIMED_WAITING
BLOCKED
TERMINATED
```

Carrier state:

```text
Platform Thread
----------------
RUNNING
BLOCKED
WAITING
etc.
```

A virtual thread can be waiting while its carrier is completely free and executing another virtual thread.

---

# 48. Example

Suppose:

```text
Carrier C1
```

runs:

```text
VT1
```

and VT1 performs:

```java
Thread.sleep(Duration.ofSeconds(5));
```

Conceptually:

```text
Before:

C1 → VT1 → CPU
```

After parking:

```text
VT1 → WAITING
C1  → AVAILABLE
```

Then:

```text
C1 → VT2 → CPU
```

Later:

```text
sleep complete
      ↓
VT1 → RUNNABLE
      ↓
Scheduler
      ↓
C2 → VT1
```

---

# 49. Thread Sleep

Virtual threads make `Thread.sleep()` much more scalable than if each sleeping task permanently consumed a platform thread.

For example:

```java
for (int i = 0; i < 1_000_000; i++) {

    Thread.startVirtualThread(() -> {
        try {
            Thread.sleep(Duration.ofSeconds(10));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    });
}
```

The point is not that one million threads are free.

The point is that sleeping virtual threads do not require one million simultaneously occupied OS threads.

---

# 50. Virtual Threads and ThreadLocal

Virtual threads support thread-local variables.

For example:

```java
ThreadLocal<String> requestId =
        new ThreadLocal<>();

Thread.startVirtualThread(() -> {

    requestId.set("REQ-123");

    process();

});
```

The ThreadLocal belongs logically to the virtual thread.

It is not associated with whichever carrier happens to execute the virtual thread at a given moment.

This follows directly from the logical separation between virtual thread and carrier.

---

# 51. Why Carrier ThreadLocals Are Dangerous to Assume

Suppose:

```text
VT1 → Carrier C1
```

then:

```text
VT1 unmounts
```

later:

```text
VT1 → Carrier C2
```

If application logic depended on:

```text
Carrier C1 ThreadLocal
```

the assumption would be broken.

Therefore:

> **Application context must belong to the virtual thread or another explicit context mechanism, not to the carrier thread.**

---

# 52. Continuation and ThreadLocal

Conceptually:

```text
Virtual Thread
      │
      ├── execution state
      ├── stack
      └── ThreadLocal state
```

Carrier:

```text
Carrier Thread
      │
      └── carrier-specific state
```

When:

```text
VT1 → C1
```

changes to:

```text
VT1 → C2
```

VT1's logical state follows VT1.

Carrier C1's state does not become VT1's state.

---

# 53. Native Thread Identity

From Java code:

```java
Thread.currentThread()
```

returns the virtual thread.

But native code executing while a virtual thread is mounted runs on the underlying native OS thread.

Therefore, native code should not assume:

```text
same virtual thread
=
same OS thread across lifetime
```

A virtual thread can run on different carriers during its lifetime. JEP 444 explicitly calls out this distinction.

---

# 54. Thread Affinity

Thread affinity means:

```text
Task
 ↓
always execute on same OS thread
```

Virtual threads intentionally do not provide this model.

Therefore, code requiring strict OS-thread affinity may require special handling or platform threads.

Examples can include certain:

```text
Native libraries
GUI frameworks
Legacy thread-bound APIs
Specialized runtime integrations
```

Always inspect the library's requirements before migrating.

---

# 55. Why Virtual Threads Work with Existing Java APIs

One of the major goals of JEP 444 was compatibility with the existing Java threading model.

Existing code such as:

```java
try {
    result = future.get();
} catch (Exception e) {
    ...
}
```

can run in a virtual thread.

The application does not need to rewrite the entire call stack into callbacks.

This is one of the major benefits over traditional asynchronous programming styles.

---

# 56. Virtual Thread Execution Pipeline

A simplified internal pipeline:

```text
1. Create Virtual Thread
        ↓
2. Submit / Start
        ↓
3. Virtual Thread becomes runnable
        ↓
4. Scheduler selects it
        ↓
5. Mount on carrier
        ↓
6. Execute Java code
        ↓
7. Blocking / parking point
        ↓
8. Freeze / suspend execution state
        ↓
9. Unmount
        ↓
10. Carrier executes another task
        ↓
11. I/O becomes ready
        ↓
12. Virtual Thread becomes runnable
        ↓
13. Scheduler selects it
        ↓
14. Mount on carrier
        ↓
15. Restore execution state
        ↓
16. Continue execution
        ↓
17. Terminate
```

This is the mental model you should remember.

---

# 57. Complete Internal Diagram

```text
                         Virtual Thread
                              │
                              ↓
                       Runnable State
                              │
                              ↓
                      JVM Scheduler
                              │
                              ↓
                           Mount
                              │
                              ↓
                    Carrier Platform Thread
                              │
                              ↓
                        OS Scheduler
                              │
                              ↓
                           CPU Core
                              │
                              ↓
                     Execute Java Code
                              │
                   ┌──────────┴──────────┐
                   │                     │
              CPU computation       Blocking I/O
                   │                     │
                   ↓                     ↓
              Continue            Suspend / Park
                                         │
                                         ↓
                                      Unmount
                                         │
                                         ↓
                                Carrier Released
                                         │
                                         ↓
                                  Other VT Runs
                                         │
                                         ↓
                                  I/O Completed
                                         │
                                         ↓
                                  VT Runnable
                                         │
                                         ↓
                                    Scheduler
                                         │
                                         ↓
                                      Mount
                                         │
                                         ↓
                                  Carrier Thread
                                         │
                                         ↓
                                Restore Execution
                                         │
                                         ↓
                                   Continue
```

---

# 58. Scheduler vs Executor

Do not confuse:

```text
Virtual Thread Scheduler
```

with:

```java
Executors.newVirtualThreadPerTaskExecutor()
```

They are different layers.

### Virtual Thread Scheduler

JVM internal mechanism:

```text
Virtual Threads
      ↓
JVM Scheduler
      ↓
Carrier Threads
```

### `newVirtualThreadPerTaskExecutor()`

Application-facing API:

```java
ExecutorService executor =
    Executors.newVirtualThreadPerTaskExecutor();
```

It creates a new virtual thread for each submitted task.

Conceptually:

```text
Application
    ↓
Executor
    ↓
Virtual Thread
    ↓
JVM Scheduler
    ↓
Carrier
```

---

# 59. Why Virtual Threads Should Usually Not Be Pooled

Traditional platform threads are expensive:

```text
Create Thread
      ↓
Expensive
      ↓
Pool and reuse
```

Virtual threads are designed to be cheap:

```text
Task
 ↓
Create Virtual Thread
 ↓
Execute
 ↓
Terminate
```

JEP 444 explicitly recommends creating a new virtual thread for each application task rather than pooling virtual threads.

If you need to limit access to a scarce resource, use a resource-specific mechanism such as:

```java
Semaphore
```

rather than creating a small pool of virtual threads.

---

# 60. Why Pooling Virtual Threads Defeats the Model

Suppose:

```text
100 Virtual Threads
```

are placed into a pool.

Then:

```text
100 tasks
 ↓
100 virtual threads
```

This artificially recreates a scarcity model.

The intended model is:

```text
Task 1 → VT1
Task 2 → VT2
Task 3 → VT3
...
Task N → VTN
```

while separately limiting scarce resources.

---

# 61. Virtual Thread Memory Lifecycle

Conceptually:

```text
Create
  ↓
Thread object allocated
  ↓
Stack chunks created as needed
  ↓
Execute
  ↓
Stack grows/shrinks
  ↓
Task completes
  ↓
Virtual Thread terminates
  ↓
No longer referenced
  ↓
GC eventually reclaims memory
```

The actual GC lifecycle depends on reachability and runtime implementation.

---

# 62. Stack Chunks vs Native Stacks

### Platform Thread

```text
OS Thread
    ↓
Native Stack
    ↓
Native memory
```

### Virtual Thread

```text
Virtual Thread
    ↓
Stack Chunks
    ↓
Java Heap
    ↓
GC managed
```

This is a major architectural difference.

---

# 63. Why Stack Chunks Can Scale

Imagine:

```text
1,000,000 virtual threads
```

Most might be doing:

```text
HTTP call
```

with relatively shallow call stacks.

Their stack state can therefore remain relatively small.

JEP 444 specifically notes that virtual-thread stacks grow and shrink and are represented by heap-based stack chunks, enabling very large thread counts.

---

# 64. Important Memory Caveat

Do not conclude:

```text
Virtual threads
=
unlimited threads
```

Memory is still finite.

For example:

```text
1,000,000 Virtual Threads
        ×
ThreadLocal state
        ×
Request objects
        ×
Buffers
        ×
Application state
```

can consume enormous memory.

Virtual threads remove one major scalability bottleneck:

```text
OS thread scarcity
```

They do not remove:

```text
memory scarcity
```

---

# 65. Debugging Internals

Virtual threads have dedicated observability support.

Important tools include:

```text
JFR
Thread dumps
Debugger
JVM tooling
```

JEP 444 introduced support for observing virtual threads, including JFR events for virtual-thread lifecycle and pinning.

Current JDK documentation also provides guidance for debugging virtual threads.

---

# 66. JFR Events

Important virtual-thread-related events include:

```text
jdk.VirtualThreadStart
jdk.VirtualThreadEnd
jdk.VirtualThreadPinned
jdk.VirtualThreadSubmitFailed
```

These can help diagnose:

```text
Thread creation
Thread termination
Pinning
Resource/scheduling failures
```

JEP 444 documents these events as part of virtual-thread observability.

---

# 67. Pinning Diagnostics — Modern Java

For older Java versions, you may encounter:

```text
jdk.tracePinnedThreads
```

However, **JEP 491 removed the need for this diagnostic property for the old `synchronized`-pinning problem in Java 24**. The property is no longer needed and setting it has no effect in the newer implementation.

Therefore, when reading older articles:

```text
Java 21/22/23 advice
```

may not apply unchanged to:

```text
Java 24+
```

Always check the Java version.

---

# 68. Version Timeline

```text
Java 19
   ↓
Virtual Threads Preview
   ↓
Java 20
   ↓
Second Preview
   ↓
Java 21
   ↓
Virtual Threads Finalized
   ↓
Java 24
   ↓
JEP 491
   ↓
synchronized no longer causes the old
virtual-thread pinning behavior
```

Virtual threads were finalized in Java 21, while JEP 491 was delivered in Java 24.

---

# 69. Important Correction to Older Virtual-Thread Advice

You will often find articles saying:

> "Never use `synchronized` with virtual threads."

That advice was relevant to the Java 21-era implementation when blocking inside `synchronized` could pin a carrier.

For Java 24+:

```text
synchronized
      ↓
does NOT have the old pinning behavior
```

because of JEP 491.

However:

```text
Avoid long blocking operations while holding locks
```

is still a good concurrency design principle because lock contention can still harm throughput and latency.

---

# 70. Native / Foreign Functions

The remaining important pinning category is:

```text
Virtual Thread
      ↓
Native method
       OR
Foreign Function
      ↓
Potential carrier pinning
```

Therefore, applications using:

```text
JNI
Foreign Function & Memory API
Native libraries
```

should be reviewed carefully before large-scale virtual-thread adoption.

---

# 71. Why Native Calls Are Different

Java code is under JVM control.

Native code may:

```text
access native memory
depend on OS thread identity
hold native resources
block in OS calls
interact with thread-local native state
```

The JVM cannot always safely detach the Java execution state from the carrier while native execution is active.

Hence:

```text
Java execution
→ easy to suspend/resume

Native execution
→ may require carrier retention
```

---

# 72. Virtual Threads and CPU Scheduling

The full scheduling chain is:

```text
Virtual Thread
       │
       ↓
JVM Scheduler
       │
       ↓
Carrier Platform Thread
       │
       ↓
OS Scheduler
       │
       ↓
CPU Core
```

There are therefore two scheduling decisions:

```text
Decision 1:
Which virtual thread runs?

JVM Scheduler
```

and:

```text
Decision 2:
Which CPU executes the carrier?

OS Scheduler
```

This distinction is important for deep JVM interviews.

---

# 73. Virtual Thread Scheduler vs Common ForkJoinPool

Do not confuse:

```text
Virtual Thread Scheduler
```

with:

```java
ForkJoinPool.commonPool()
```

The virtual-thread scheduler is a dedicated scheduler used for virtual-thread execution.

JEP 444 specifies that it is a work-stealing `ForkJoinPool` configured in FIFO mode and distinct from the common pool.

---

# 74. Work Stealing

Work stealing means that worker threads can obtain work from other workers' queues when they have no local work.

Conceptually:

```text
Carrier 1 Queue
 ├── VT1
 ├── VT2
 └── VT3

Carrier 2 Queue
 ├── VT4
 └── VT5
```

If Carrier 2 becomes idle:

```text
Carrier 2
    ↓
steal work
    ↓
VT3
```

This helps distribute runnable virtual threads across carrier workers.

The exact internal scheduler behavior should be treated as an implementation detail, but its work-stealing architecture is documented by JEP 444.

---

# 75. FIFO Scheduler Mode

The virtual-thread scheduler uses FIFO mode.

This is different from the common ForkJoinPool's typical LIFO-oriented local scheduling behavior.

The choice is designed around the characteristics of virtual-thread scheduling rather than general-purpose fork/join computation.

This is another reason not to assume:

```text
Virtual Thread Scheduler
=
ForkJoinPool.commonPool()
```

---

# 76. Virtual Thread Scheduler Is Not an Application Executor

Do not build application logic around the internal scheduler.

Bad idea:

```text
Application
    ↓
Directly tune internal scheduler
    ↓
Try to implement business scheduling
```

Instead:

```text
Application
    ↓
Executor / Thread API
    ↓
Virtual Threads
```

The scheduler is a runtime implementation detail.

---

# 77. Internal Execution Example

Consider:

```java
try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    Future<String> future =
            executor.submit(() -> {

                User user = loadUser();

                return fetchProfile(user);

            });

    System.out.println(future.get());
}
```

A simplified internal flow:

```text
submit(task)
    ↓
create Virtual Thread
    ↓
VT becomes runnable
    ↓
scheduler queue
    ↓
scheduler selects VT
    ↓
mount VT onto carrier
    ↓
loadUser()
    ↓
blocking I/O
    ↓
unmount
    ↓
carrier released
    ↓
other VT runs
    ↓
database response arrives
    ↓
VT becomes runnable
    ↓
scheduler
    ↓
mount
    ↓
resume continuation
    ↓
fetchProfile()
    ↓
complete
    ↓
VT terminates
```

---

# 78. Why This Is Different from Reactive Programming

Reactive architecture:

```text
Request
 ↓
Async operation
 ↓
Callback
 ↓
Another async operation
 ↓
Callback
 ↓
Response
```

Virtual-thread architecture:

```text
Request
 ↓
Virtual Thread
 ↓
Blocking call
 ↓
Suspend
 ↓
Resume
 ↓
Another blocking call
 ↓
Response
```

Internally, the runtime achieves efficient waiting without forcing application code to express the entire workflow as callbacks.

---

# 79. Virtual Threads Preserve Stack-Based Reasoning

Consider:

```java
User user = loadUser();

Payment payment =
        loadPayment(user.id());

return payment;
```

The entire logical operation remains in one call stack.

With asynchronous callback chains:

```text
loadUser()
   ↓
callback
   ↓
loadPayment()
   ↓
callback
   ↓
return
```

the logical flow is distributed across callbacks.

Virtual threads preserve the traditional Java programming model while changing the underlying execution mechanism.

This was a central motivation of JEP 444.

---

# 80. Deep Mental Model

Think of a virtual thread as:

```text
A logical thread of execution
+
A JVM-managed continuation
+
A JVM-managed stack representation
+
Scheduling metadata
```

The carrier is:

```text
An actual platform/OS-backed thread
that temporarily executes the virtual thread
```

The scheduler is:

```text
The runtime component that maps
runnable virtual threads
onto available carriers
```

---

# 81. Full Internal Model

```text
                    APPLICATION
                         │
                         ↓
                  Virtual Thread
                         │
             ┌───────────┴───────────┐
             │                       │
             ↓                       ↓
       Thread State            Thread Stack
             │                       │
             │                  Stack Chunks
             │                       │
             │                  Continuation
             │                       │
             └───────────┬───────────┘
                         ↓
                 JVM Scheduler
                         │
                         ↓
                 Mount Virtual Thread
                         │
                         ↓
                 Carrier Thread
                         │
                         ↓
                   OS Scheduler
                         │
                         ↓
                     CPU Core
                         │
              ┌──────────┴──────────┐
              ↓                     ↓
          CPU work             Blocking I/O
              │                     │
              │                     ↓
              │                  Suspend
              │                     │
              │                  Unmount
              │                     │
              │                     ↓
              │             Carrier released
              │                     │
              └─────────────┬───────┘
                            ↓
                     Resume later
                            │
                            ↓
                       Mount again
                            │
                            ↓
                       Continue
```

---

# 82. What You Should Be Able to Explain After This Chapter

At SDE2 level:

* What is a carrier thread?
* Who schedules virtual threads?
* What is mounting?
* What is unmounting?
* Why does blocking I/O usually release carriers?
* What is M:N scheduling?
* Why are virtual threads cheap?
* Why don't they make CPU work faster?
* Why are virtual threads not pooled?
* What is pinning?

At SDE3 level:

* How does the virtual-thread scheduler work?
* Why is the scheduler based on a `ForkJoinPool`?
* What is the relationship between virtual-thread state and carrier state?
* How are virtual-thread stacks represented?
* What are stack chunks?
* How does a continuation allow suspension/resumption?
* What happens during mount/unmount?
* How does `LockSupport.park()` interact with virtual threads?
* Why can a virtual thread move between carriers?
* Why does carrier `ThreadLocal` state not follow the virtual thread?
* What causes native/foreign-function pinning?
* How did JEP 491 change `synchronized` behavior?
* How do you diagnose virtual-thread scalability problems?

---

# 83. Interview Questions

## Basic

### Q1. What is a carrier thread?

A carrier thread is a platform thread on which a virtual thread is temporarily mounted and executed.

### Q2. Can a virtual thread change its carrier?

Yes.

### Q3. Who schedules virtual threads?

The Java runtime/JVM scheduler.

### Q4. Who schedules carrier threads?

The operating system.

### Q5. What happens when a virtual thread blocks on supported I/O?

It can suspend/unmount, releasing its carrier so another virtual thread can execute.

---

# 84. SDE2 Interview Questions

### Q1. Explain M:N scheduling.

Many virtual threads (`M`) are scheduled over a smaller number of platform/carrier threads (`N`).

### Q2. What happens during mounting?

The JVM scheduler assigns a runnable virtual thread to a carrier platform thread so its Java code can execute.

### Q3. What happens during unmounting?

The virtual thread's execution state is suspended and the carrier is released for other work.

### Q4. Why are virtual threads more scalable?

Because waiting virtual threads do not necessarily occupy platform/OS threads.

### Q5. What is pinning?

A situation where a virtual thread cannot release its carrier during a blocking operation, causing the carrier to remain occupied.

### Q6. Does `Thread.currentThread()` return the carrier?

No. It returns the virtual thread itself.

### Q7. Can a virtual thread execute on multiple OS threads during its lifetime?

Yes, through different carrier threads.

---

# 85. SDE3 Interview Questions

### Q1. How are virtual-thread stacks implemented?

They are represented using JVM-managed stack chunks stored on the Java heap and can grow/shrink as execution proceeds.

### Q2. What is the role of continuations?

They enable the runtime to suspend and later resume a virtual thread's execution state.

### Q3. Why can a virtual thread unmount?

Because its execution state can be suspended independently of the carrier OS thread.

### Q4. Why can't native code always be unmounted?

Native execution may depend on the underlying OS thread, preventing the JVM from safely moving the execution to another carrier.

### Q5. How does Java 24 change virtual-thread pinning?

JEP 491 changed monitor implementation so `synchronized` no longer causes the old class of virtual-thread pinning. Remaining important pinning cases include native/foreign execution and some JVM-internal situations.

### Q6. Is the virtual-thread scheduler the same as the common ForkJoinPool?

No. The virtual-thread scheduler uses a dedicated work-stealing `ForkJoinPool` configuration and is distinct from the common pool.

---

# 86. Common Misconceptions

### ❌ "A virtual thread is just an OS thread with a smaller stack."

Incorrect.

It has a fundamentally different scheduling and stack-management model.

---

### ❌ "Every virtual thread has its own carrier."

Incorrect.

Many virtual threads share carriers.

---

### ❌ "A virtual thread always runs on the same OS thread."

Incorrect.

It can move between carriers.

---

### ❌ "Blocking always pins."

Incorrect.

Most supported blocking operations can suspend/unmount the virtual thread.

---

### ❌ "All `synchronized` blocks pin virtual threads."

Outdated for Java 24+.

JEP 491 removed the old `synchronized` pinning behavior.

---

### ❌ "Virtual threads don't use OS threads."

Incorrect.

They execute on carrier platform threads, which are backed by OS threads.

---

### ❌ "Virtual threads eliminate CPU limitations."

Incorrect.

CPU cores remain finite.

---

### ❌ "Virtual-thread stacks are native stacks."

Incorrect.

Their stacks are represented using heap-based stack chunks.

---

# 87. Key Takeaways

```text
1. Virtual threads are JVM-provided lightweight threads.

2. They use M:N scheduling.

3. Many virtual threads execute over fewer carrier/platform threads.

4. The JVM schedules virtual threads.

5. The OS schedules carrier/platform threads.

6. Mounting attaches a virtual thread to a carrier.

7. Unmounting releases the carrier.

8. Blocking I/O commonly causes unmounting.

9. A virtual thread can move between carriers.

10. Thread.currentThread() returns the virtual thread,
    not the carrier.

11. Virtual-thread execution state is represented using
    JVM-managed stack chunks.

12. Stack chunks are stored in the Java heap.

13. Continuations enable suspension and resumption
    of virtual-thread execution.

14. LockSupport provides important parking/unparking
    support for virtual threads.

15. Virtual threads are not intended to be pooled.

16. Virtual threads improve concurrency scalability,
    not raw CPU capacity.

17. Blocking and pinning are different concepts.

18. Java 24's JEP 491 removed the old synchronized-based
    virtual-thread pinning problem.

19. Native and foreign-function execution can still cause
    pinning.

20. Version-specific knowledge is critical when discussing
    virtual-thread internals.
```

---

# 88. One Diagram to Memorize

If an interviewer asks:

> **"Explain how a virtual thread works internally."**

Start with:

```text
                    Virtual Thread
                           │
                           ↓
                    JVM Scheduler
                           │
                           ↓
                     Mount
                           │
                           ↓
                 Carrier Thread
                           │
                           ↓
                    OS Scheduler
                           │
                           ↓
                       CPU Core
                           │
                           ↓
                    Execute Java
                           │
             ┌─────────────┴─────────────┐
             ↓                           ↓
        CPU computation              Blocking I/O
             │                           │
             ↓                           ↓
        Keep executing             Suspend / Park
                                         │
                                         ↓
                                     Unmount
                                         │
                                         ↓
                               Carrier becomes free
                                         │
                                         ↓
                               Another VT executes
                                         │
                                         ↓
                                  I/O completes
                                         │
                                         ↓
                                  VT Runnable
                                         │
                                         ↓
                                    Mount again
                                         │
                                         ↓
                                  Resume from
                                  continuation
```

The three words to remember are:

```text
MOUNT
  ↓
EXECUTE
  ↓
UNMOUNT
```

And the three internal concepts to connect with them are:

```text
Scheduler
Continuation
Stack Chunks
```

Together:

> **The JVM scheduler mounts a virtual thread onto a carrier, executes its continuation using its JVM-managed stack, and can unmount it when it blocks so the carrier can run another virtual thread.**

---

## Related Notes

```text
14-Virtual-Threads/
│
├── 01-Virtual-Threads.md
├── 02-Platform-vs-Virtual-Threads.md
├── 03-Virtual-Thread-Internals.md        ← This file
├── 04-Virtual-Thread-Pitfalls.md
└── 05-Structured-Concurrency.md
```

### Important version note for this repository

When this repository is used as a long-term reference, keep this distinction visible:

```text
Java 21–23
    ↓
Virtual Threads finalized
    ↓
synchronized could cause pinning


Java 24+
    ↓
JEP 491
    ↓
synchronized no longer causes the old pinning behavior
    ↓
native / foreign-function cases remain important
```

This prevents one of the most common sources of outdated virtual-thread interview answers.

**Next:** `04-Virtual-Thread-Pitfalls.md` should focus on **production mistakes and failure modes**—unbounded concurrency, downstream overload, connection pools, ThreadLocal misuse, pinning/native calls, CPU starvation, memory pressure, debugging, observability, and migration mistakes.

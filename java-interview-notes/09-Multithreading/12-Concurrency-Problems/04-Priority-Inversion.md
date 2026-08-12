# Priority Inversion

> **Priority inversion** is a concurrency and scheduling problem in which a **high-priority thread is forced to wait for a low-priority thread**, while one or more medium-priority threads prevent the low-priority thread from running and releasing the resource.

The surprising part is that the high-priority thread can effectively become dependent on a low-priority thread.

---

# 1. What Is Priority Inversion?

Consider three threads:

```text
H = High Priority
M = Medium Priority
L = Low Priority
```

Suppose:

```text
L acquires Lock-A
        ↓
H needs Lock-A
        ↓
H blocks
```

Now a medium-priority thread becomes runnable:

```text
M → CPU
```

Because `M` has higher priority than `L`, the scheduler may run `M` instead of `L`.

But `L` is the thread that must run to release `Lock-A`.

Therefore:

```text
H
 ↓
waiting for L
 ↓
L cannot run because M is running
 ↓
M continues executing
```

The effective dependency becomes:

```text
High Priority
      ↓
waiting for
      ↓
Low Priority
      ↑
prevented from running by
      ↑
Medium Priority
```

This is **priority inversion**.

---

# 2. Why Is It Called "Inversion"?

Normally, we expect:

```text
High Priority
      ↓
runs before
      ↓
Low Priority
```

But because of resource dependencies:

```text
High Priority
      ↓
blocked
      ↓
Low Priority
```

The lower-priority thread indirectly controls the progress of the higher-priority thread.

The priority relationship has effectively been **inverted**.

---

# 3. Classic Example

Assume:

```text
L = Low-priority thread
M = Medium-priority thread
H = High-priority thread
```

Initial state:

```text
L → acquires Lock-A
```

Then:

```text
H → needs Lock-A
```

So:

```text
H → BLOCKED
```

Now:

```text
M → becomes runnable
```

If the scheduler prefers `M` over `L`:

```text
M → CPU
L → cannot execute
H → waiting for L
```

The execution becomes:

```text
L owns lock
   ↓
H waits for L
   ↓
M preempts L
   ↓
L cannot release lock
   ↓
H remains blocked
```

---

# 4. Visual Representation

```text
Priority:

H ████████████████████
        ↓ waits for
L ███
    ↑
    │ cannot run
    │
M ████████████████████
```

Or as a dependency graph:

```text
H
│
│ waits for
↓
L
↑
│
│ prevented from running by
│
M
```

The critical dependency is:

```text
H → L
```

while:

```text
M → L
```

prevents `L` from progressing.

---

# 5. Priority Inversion vs Starvation

These concepts are related but different.

## Starvation

A thread repeatedly fails to get the resource or execution opportunity it needs.

```text
T1 → gets CPU
T2 → gets CPU
T3 → keeps waiting
```

## Priority Inversion

A higher-priority thread is blocked because a lower-priority thread owns a required resource.

```text
High
  ↓
waits for
  ↓
Low
  ↑
blocked by
  ↑
Medium
```

A useful distinction:

```text
Starvation:
    "I don't get enough resources."

Priority inversion:
    "I am high priority, but a low-priority thread
     is indirectly controlling my progress."
```

---

# 6. Priority Inversion vs Deadlock

They are also different.

### Deadlock

There is a circular dependency:

```text
T1 → T2
↑     ↓
└─────┘
```

Neither thread can proceed.

### Priority inversion

There does not have to be a cycle.

```text
H → waits for L
M → prevents L from running
```

Once `M` stops consuming the CPU, `L` can run and release the resource.

Therefore:

> **Priority inversion does not require a circular wait.**

---

# 7. Priority Inversion vs Livelock

### Livelock

Threads are actively responding/retrying but make no progress.

```text
T1 → retry
T2 → retry
T1 → retry
T2 → retry
```

### Priority inversion

A high-priority thread is blocked by a lower-priority thread.

```text
H → blocked
L → owns resource
M → prevents L from running
```

---

# 8. Why Priority Inversion Is Dangerous

Priority inversion can violate the assumptions behind priority scheduling.

For example, suppose:

```text
High-priority thread
```

handles:

```text
critical request
```

while:

```text
Low-priority thread
```

holds a required lock.

If a medium-priority workload consumes the CPU:

```text
H → blocked
M → running
L → unable to release lock
```

A supposedly high-priority operation can experience unexpectedly high latency.

This can be particularly dangerous in:

* real-time systems
* operating systems
* embedded systems
* latency-sensitive applications
* critical infrastructure
* high-priority request processing

---

# 9. Real-World Analogy

Imagine:

```text
VIP customer
    ↓
needs a resource
```

The resource is currently held by:

```text
Low-priority customer
```

A queue manager allows many ordinary customers to go ahead of the low-priority customer.

Therefore:

```text
VIP
 ↓
waits for
 ↓
Low-priority customer
```

Even though the VIP should normally be served first.

The solution is to temporarily give the low-priority customer enough priority to finish the operation and release the resource.

That idea leads to **priority inheritance**.

---

# 10. Priority Inheritance

**Priority inheritance** is a technique in which a low-priority thread holding a resource needed by a higher-priority thread temporarily inherits the higher priority.

Example:

```text
Before:

H → priority 10
M → priority 5
L → priority 1
```

Suppose:

```text
L owns Lock-A
H waits for Lock-A
```

The scheduler temporarily boosts `L`:

```text
L → priority 10
```

Now:

```text
H → waiting
L → high priority → runs
L → releases Lock-A
H → acquires Lock-A
L → returns to priority 1
```

Conceptually:

```text
H
│
│ needs Lock-A
↓
L
│
│ inherits H's priority
↓
runs
│
↓
releases Lock-A
```

---

# 11. Priority Inheritance Timeline

```text
Time ───────────────────────────────────────────────>

L:   acquire Lock-A ────────┐ release
                            │
H:                          └─ waits ────── acquire

M:                    runs
                      │
                      │

Priority of L:
      Low ─────────→ High ─────────→ Low
                    inheritance     restored
```

Without priority inheritance:

```text
L → low priority
M → medium priority
H → high priority but blocked
```

With priority inheritance:

```text
L → temporarily high priority
M → cannot prevent L from finishing
H → gets resource sooner
```

---

# 12. Priority Ceiling Protocol

Another technique is the **priority ceiling protocol**.

Each resource is assigned a priority ceiling based on the highest-priority thread that may use it.

Example:

```text
Lock-A
  ↓
Priority Ceiling = 10
```

When a lower-priority thread acquires `Lock-A`, the system can execute it under the ceiling priority.

Conceptually:

```text
L acquires Lock-A
       ↓
L temporarily executes at ceiling priority
       ↓
L completes critical section
       ↓
L releases Lock-A
       ↓
priority restored
```

This can prevent certain forms of priority inversion and can also help control deadlock in real-time systems.

---

# 13. Priority Inheritance vs Priority Ceiling

| Technique            | Main Idea                                                 |
| -------------------- | --------------------------------------------------------- |
| Priority Inheritance | Owner inherits priority of blocked higher-priority thread |
| Priority Ceiling     | Resource has predefined maximum priority                  |
| Purpose              | Reduce priority inversion                                 |
| Common Context       | Real-time scheduling                                      |

Conceptually:

```text
Priority Inheritance:

H waits for L
    ↓
L inherits H's priority
```

Whereas:

```text
Priority Ceiling:

Lock-A → ceiling priority = H
    ↓
owner executes at ceiling
```

---

# 14. Priority Inversion in Java

Java exposes thread priorities:

```java
thread.setPriority(...);
```

However, Java does **not provide a general application-level priority inheritance API** comparable to real-time operating-system synchronization primitives.

This is important.

You should not assume:

```java
thread.setPriority(Thread.MAX_PRIORITY);
```

automatically gives you priority-inheritance semantics for locks.

---

# 15. Java Thread Priorities

Java defines:

```java
Thread.MIN_PRIORITY
Thread.NORM_PRIORITY
Thread.MAX_PRIORITY
```

with values:

```text
MIN_PRIORITY  = 1
NORM_PRIORITY = 5
MAX_PRIORITY  = 10
```

Example:

```java
Thread highPriorityThread = new Thread(task);

highPriorityThread.setPriority(
        Thread.MAX_PRIORITY
);
```

But:

> Thread priority is a scheduling hint whose actual behavior depends on the JVM and underlying operating system.

Therefore, thread priority should not be treated as a deterministic real-time scheduling mechanism.

---

# 16. Important Interview Point

If asked:

> "Does Java's `synchronized` automatically solve priority inversion?"

The correct answer is:

**No.**

`synchronized` provides monitor-based mutual exclusion and memory synchronization semantics, but it does not give application developers a general guarantee of priority inheritance.

---

# 17. Priority Inversion with `synchronized`

Consider:

```java
synchronized (lock) {
    // critical section
}
```

Suppose:

```text
Low-priority thread → owns monitor
High-priority thread → wants monitor
Medium-priority thread → consumes CPU
```

The high-priority thread can still be blocked while the lower-priority owner waits for CPU time.

The JVM and OS scheduling behavior determine how the threads are actually scheduled.

Therefore, priority inversion is primarily a **scheduling + synchronization interaction**.

---

# 18. Priority Inversion with `ReentrantLock`

The same conceptual issue can occur with:

```java
ReentrantLock
```

Example:

```java
Lock lock = new ReentrantLock();
```

The lock controls ownership:

```text
L → owns lock
H → waits for lock
```

But the scheduler controls CPU execution:

```text
M → gets CPU
L → cannot run
```

Therefore:

```text
Synchronization
      +
Scheduling
      ↓
Priority inversion
```

---

# 19. Fair Locks and Priority Inversion

A common misconception is:

> "A fair lock solves priority inversion."

Not necessarily.

A fair lock primarily controls **lock acquisition ordering**.

Priority inversion is about:

```text
resource ownership
+
thread priorities
+
CPU scheduling
```

A fair lock can help reduce unfair acquisition behavior, but it does not automatically implement priority inheritance.

Therefore:

```text
Fairness
    ≠
Priority inheritance
```

---

# 20. Priority Inversion and Lock Ordering

Lock ordering primarily addresses:

```text
Deadlock
```

For example:

```text
A → B
```

for every thread.

Priority inheritance addresses:

```text
Priority inversion
```

For example:

```text
H waits for L
    ↓
L inherits H's priority
```

These are different problems and require different techniques.

---

# 21. Priority Inversion and Long Critical Sections

Long critical sections make priority inversion worse.

Suppose:

```text
L acquires Lock-A
```

and holds it for:

```text
5 seconds
```

Then:

```text
H → waits for Lock-A
```

Even without a medium-priority thread, H has to wait.

Now introduce:

```text
M → consumes CPU
```

and L may take even longer to finish.

Therefore:

```text
Long critical section
        +
Priority inversion
        ↓
Severe latency
```

---

# 22. Reduce Critical Section Size

A practical mitigation is to minimize the amount of work performed while holding a lock.

Bad:

```java
synchronized (lock) {

    updateSharedState();

    databaseCall();

    externalApiCall();

    expensiveCalculation();
}
```

Better:

```java
Data data;

synchronized (lock) {
    data = updateSharedState();
}

databaseCall(data);

externalApiCall(data);

performCalculation(data);
```

The goal is:

```text
short lock duration
      ↓
less waiting
      ↓
lower inversion impact
```

---

# 23. Priority Inversion in Thread Pools

Priority inversion can also occur at the executor level.

Suppose a system has:

```text
High-priority task
Low-priority task
Medium-priority tasks
```

If the executor does not understand application-level priority correctly, high-priority work can end up waiting behind lower-priority work.

For example:

```text
Queue:
    Low
    Low
    Low
    High
```

If the executor simply processes FIFO:

```text
Low → Low → Low → High
```

the high-priority task waits.

This is not necessarily classic lock-based priority inversion, but it is a related **priority scheduling problem**.

---

# 24. Priority Queues

A `PriorityBlockingQueue` can be used to prioritize tasks.

Conceptually:

```text
High Priority
     ↓
Medium Priority
     ↓
Low Priority
```

This can improve latency for high-priority work.

But there is a trade-off:

```text
High-priority tasks continuously arrive
        ↓
Low-priority tasks wait
        ↓
Starvation
```

Therefore:

```text
Priority scheduling
      ↓
can reduce high-priority latency
      +
can increase low-priority starvation
```

---

# 25. Combining Priority and Aging

A scheduler can combine:

```text
priority
+
waiting time
```

For example:

```text
effectivePriority =
    basePriority + agingFactor × waitingTime
```

Conceptually:

```text
Low-priority task
       ↓
waits longer
       ↓
effective priority increases
       ↓
eventually executes
```

This balances:

```text
priority
vs
fairness
```

---

# 26. Priority Inversion in Real-Time Systems

Priority inversion is particularly important in **real-time systems**.

Suppose:

```text
H = safety-critical task
L = background task
M = normal task
```

If:

```text
L holds required resource
```

and:

```text
M prevents L from running
```

then:

```text
H misses its deadline
```

This is more serious than merely experiencing lower throughput.

The concern becomes:

```text
Deadline guarantee
```

rather than:

```text
Average performance
```

---

# 27. Priority Inheritance Timeline

Without priority inheritance:

```text
T0:
L acquires Lock-A

T1:
H requests Lock-A
H blocks

T2:
M becomes runnable

T3:
M runs
L cannot run

T4:
H remains blocked

T5:
M continues

T6:
L eventually runs

T7:
L releases Lock-A

T8:
H runs
```

With priority inheritance:

```text
T0:
L acquires Lock-A

T1:
H requests Lock-A
H blocks

T2:
L inherits H's priority

T3:
L runs

T4:
L releases Lock-A

T5:
H acquires Lock-A
```

The delay is significantly reduced.

---

# 28. Transitive Priority Inheritance

Priority inversion can become more complicated with multiple locks.

Suppose:

```text
H → waits for L1
L1 owner → waits for resource held by L2
```

Then:

```text
H
 ↓
L1
 ↓
L2
```

Priority inheritance may need to propagate:

```text
H priority
    ↓
L1 inherits H
    ↓
L2 may inherit elevated priority
```

This is called **transitive priority inheritance**.

It becomes important in sophisticated real-time synchronization systems.

---

# 29. Priority Inversion Can Be Transient

Priority inversion does not necessarily mean the high-priority thread is blocked forever.

Usually:

```text
H → blocked
L → boosted
L → releases resource
H → continues
```

Therefore:

```text
Priority inversion
    ≠
Deadlock
```

The problem is generally **unexpected or excessive delay**, especially relative to the priority or deadline of the affected thread.

---

# 30. Priority Inversion and Tail Latency

In server-side systems, priority inversion can manifest as increased tail latency.

For example:

```text
p50 → 20 ms
p95 → 50 ms
p99 → 500 ms
p99.9 → 5 sec
```

The average may remain acceptable while high-priority operations occasionally experience severe delays.

Therefore, systems with differentiated request priorities should monitor:

```text
p95
p99
p99.9
```

rather than only average latency.

---

# 31. Production Design Strategies

If your application has explicit priority levels, consider:

### 1. Minimize shared locks

```text
less shared state
      ↓
less priority interaction
```

### 2. Keep critical sections short

```text
shorter lock duration
      ↓
shorter high-priority wait
```

### 3. Avoid blocking I/O while holding locks

Do not hold a lock while performing:

```text
database call
network call
file I/O
external service call
```

### 4. Isolate workloads

Use separate executors for:

```text
CPU tasks
I/O tasks
high-priority tasks
background tasks
```

when justified.

### 5. Use explicit admission control

Do not allow low-value background work to consume all capacity needed by latency-sensitive work.

### 6. Use bounded queues

Unbounded queues can hide resource exhaustion.

### 7. Monitor queue wait time

Execution time alone is insufficient.

---

# 32. High-Priority Workload Isolation

Suppose:

```text
Executor A
    ↓
Critical requests

Executor B
    ↓
Background jobs
```

Then:

```text
Background workload
       ↓
cannot consume
       ↓
all critical workers
```

This reduces a class of priority-related resource contention.

However, separate pools are not a universal solution.

Too many pools can cause:

```text
thread explosion
CPU contention
memory overhead
complexity
```

Use them based on actual workload isolation requirements.

---

# 33. Priority Inversion in Distributed Systems

The classical concept is local to a scheduler and shared resource, but related priority inversion can occur in distributed systems.

For example:

```text
High-priority request
       ↓
Service A
       ↓
waits for Service B
       ↓
Service B processing low-priority work
```

If Service B has limited capacity:

```text
Low-priority workload
       ↓
consumes capacity
       ↓
High-priority request waits
```

This is not necessarily classical OS priority inversion, but the architectural problem is similar:

> A high-value operation is blocked behind lower-priority work.

Solutions may include:

```text
priority-aware queues
capacity isolation
separate worker pools
admission control
rate limiting
resource quotas
```

---

# 34. Priority Inversion vs Resource Contention

Not all resource contention is priority inversion.

Example:

```text
H waits for lock
L owns lock
```

This alone is not necessarily a problematic inversion.

The defining issue is the interaction with scheduling priorities:

```text
H → blocked by L
M → prevents L from running
```

Therefore:

```text
Resource contention
    ≠
Priority inversion
```

---

# 35. Common Mistakes

## Mistake 1: Assuming high priority means immediate execution

It does not.

Thread scheduling is controlled by the JVM and operating system.

---

## Mistake 2: Assuming Java guarantees real-time scheduling

Standard Java thread priorities are not equivalent to a hard real-time scheduling system.

---

## Mistake 3: Assuming fair locks solve priority inversion

Fairness and priority inheritance are different concepts.

```text
Fairness
    ≠
Priority inheritance
```

---

## Mistake 4: Assuming priority inversion causes deadlock

Priority inversion can delay a high-priority thread without creating a circular dependency.

---

## Mistake 5: Holding locks during I/O

This unnecessarily increases the time during which other threads can be blocked.

---

## Mistake 6: Using thread priority as a correctness mechanism

Never rely on:

```java
thread.setPriority(...)
```

to guarantee correctness.

Synchronization correctness should come from:

```text
locks
atomics
concurrent data structures
proper coordination
```

not scheduler hints.

---

# 36. Debugging Priority Inversion

When investigating unexpected delays:

### Step 1 — Identify the high-priority operation

```text
Which operation is missing its latency/deadline?
```

### Step 2 — Identify what it is waiting for

```text
Lock?
Queue?
Thread?
Connection?
CPU?
External service?
```

### Step 3 — Identify resource owner

```text
Who owns the lock/resource?
```

### Step 4 — Check owner's priority

```text
Is the owner lower priority?
```

### Step 5 — Check competing work

```text
Are medium-priority tasks consuming CPU/capacity?
```

### Step 6 — Examine critical-section duration

```text
How long does the owner hold the resource?
```

### Step 7 — Examine multiple thread dumps

Look for:

```text
H → waiting
L → resource owner
M → running
```

over time.

---

# 37. Diagnostic Pattern

A suspicious pattern is:

```text
High-priority Thread
        ↓
BLOCKED / WAITING
        ↓
resource owned by
        ↓
Low-priority Thread
        ↓
Low-priority Thread is not getting CPU
        ↑
        │
Medium-priority workload
```

This is strong evidence of priority inversion.

However, always verify actual scheduling behavior before concluding that priority inversion is the root cause.

---

# 38. Prevention Hierarchy

A useful design hierarchy is:

```text
1. Avoid unnecessary shared state
            ↓
2. Reduce lock scope
            ↓
3. Reduce lock duration
            ↓
4. Isolate workloads
            ↓
5. Use appropriate fairness
            ↓
6. Use priority-aware scheduling if required
            ↓
7. Use priority inheritance / ceiling
   where the platform supports it
```

The best solution is often architectural rather than adding another synchronization primitive.

---

# 39. Interview Questions

## Basic

1. What is priority inversion?
2. Give an example of priority inversion.
3. Why is it called priority inversion?
4. How is priority inversion different from starvation?
5. How is priority inversion different from deadlock?
6. Can priority inversion happen without locks?
7. What role does the operating-system scheduler play?
8. What is priority inheritance?

---

## Intermediate

1. Explain the classic High/Medium/Low priority example.
2. How does priority inheritance solve priority inversion?
3. What is priority ceiling?
4. What is the difference between priority inheritance and priority ceiling?
5. Does `synchronized` prevent priority inversion?
6. Does `ReentrantLock` prevent priority inversion?
7. Does a fair lock solve priority inversion?
8. What are the trade-offs of fair locking?
9. How can long critical sections make priority inversion worse?
10. How can thread-pool design create priority-related resource problems?

---

## SDE2

1. How would you diagnose priority inversion in production?
2. How would you design a service with high-priority and background workloads?
3. How would you prevent background jobs from affecting critical requests?
4. How would you use separate executors to isolate workloads?
5. How can queue ordering create priority-related latency?
6. How would you design priority-aware task scheduling?
7. How would you distinguish priority inversion from normal contention?
8. How would you minimize the effect of priority inversion?
9. What metrics would you monitor?
10. How can priority inversion affect tail latency?

---

## SDE3 / Advanced

1. Explain priority inheritance and transitive priority inheritance.
2. Explain priority ceiling protocols.
3. Why is priority inversion especially important in real-time systems?
4. How would you design bounded latency for high-priority operations?
5. How can priority inversion interact with thread pools?
6. How can workload isolation prevent priority-related starvation?
7. How would you implement priority-aware scheduling?
8. How would you balance fairness, throughput, and priority?
9. Can distributed systems experience priority inversion-like behavior?
10. How would you architect a multi-tier system with strict priority isolation?

---

# 40. Interview Cheat Sheet

```text
PRIORITY INVERSION
        ↓
High-priority thread waits for
a lower-priority thread
        ↓
Medium-priority work prevents
the lower-priority thread from running
        ↓
High-priority work is delayed
```

### Classic Scenario

```text
L → owns Lock
H → waits for Lock
M → consumes CPU
L → cannot run
H → remains blocked
```

### Main Solutions

```text
Priority Inheritance
Priority Ceiling
Short Critical Sections
Workload Isolation
Priority-Aware Scheduling
Resource Partitioning
```

### Important Distinctions

```text
Fairness
    ≠
Priority Inheritance

Priority Inversion
    ≠
Deadlock

Priority Inversion
    ≠
Starvation
```

### Java Reality

```text
Thread Priority
      ↓
Scheduling Hint

NOT

Hard Real-Time Guarantee
```

---

# 41. Key Takeaways

1. **Priority inversion occurs when a high-priority thread is indirectly blocked by lower-priority work.**
2. The classic scenario involves **High (H), Medium (M), and Low (L)** priority threads.
3. `L` owns a resource required by `H`, while `M` prevents `L` from running.
4. Priority inversion does **not require circular waiting**, so it is different from deadlock.
5. Priority inversion can be a form of starvation, but the defining feature is the **priority relationship**.
6. **Priority inheritance** temporarily raises the resource owner's priority.
7. **Priority ceiling** assigns resources a predefined priority ceiling.
8. Fair locks can improve acquisition fairness but **do not automatically provide priority inheritance**.
9. Java thread priorities are scheduling hints and should not be treated as hard real-time guarantees.
10. Long critical sections and blocking I/O can significantly amplify priority inversion.
11. Workload isolation using separate executors can prevent background work from consuming capacity required by latency-sensitive operations.
12. Priority inversion is particularly important in **real-time and latency-sensitive systems**.
13. Monitor **tail latency, lock wait time, queue wait time, executor utilization, and thread states** when diagnosing priority-related delays.
14. The best mitigation is often to **reduce shared mutable state and minimize resource ownership duration**.
15. In system design, always consider not just **who gets a resource**, but also **what priority of work is waiting for that resource**.

# Starvation

> **Starvation** is a concurrency problem in which a thread is continuously denied the CPU time, lock, resource, or execution opportunity it needs to make progress.

Unlike deadlock, the entire system may continue making progress while a particular thread is effectively prevented from progressing.

---

# 1. What Is Starvation?

Consider three threads competing for a lock:

```text
             Shared Lock
                 │
        ┌────────┼────────┐
        ↓        ↓        ↓
      T1         T2       T3
```

Suppose `T1` and `T2` repeatedly acquire the lock while `T3` keeps losing the competition.

```text
T1 → acquire → release
T2 → acquire → release
T1 → acquire → release
T2 → acquire → release
T1 → acquire → release
T2 → acquire → release
T3 → waiting...
```

The system is active.

`T1` and `T2` are making progress.

But `T3` is continually denied access.

That is **starvation**.

---

# 2. Simple Definition

A useful mental model is:

```text
Deadlock:
    Nobody progresses.

Livelock:
    Everyone is active but nobody progresses.

Starvation:
    Some threads progress while another thread is repeatedly denied progress.
```

The important distinction is **who is unable to make progress**.

---

# 3. Simple Java Example

Consider a shared lock:

```java
public class StarvationExample {

    private static final Object LOCK = new Object();

    public static void main(String[] args) {

        Runnable task = () -> {

            String threadName =
                    Thread.currentThread().getName();

            while (true) {

                synchronized (LOCK) {
                    System.out.println(
                            threadName + " acquired lock"
                    );

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        };

        new Thread(task, "Thread-1").start();
        new Thread(task, "Thread-2").start();
        new Thread(task, "Thread-3").start();
    }
}
```

This code does not guarantee starvation, but under an unfair scheduling/locking pattern, one thread can repeatedly lose the competition.

For example:

```text
Thread-1 → lock
Thread-2 → lock
Thread-1 → lock
Thread-2 → lock
Thread-1 → lock
Thread-2 → lock

Thread-3 → waiting...
```

The important point is:

> **Java does not guarantee that every contending thread will receive equal access to an intrinsic monitor.**

---

# 4. Starvation Is Not the Same as Deadlock

This distinction is extremely important.

## Deadlock

```text
T1 → waits for T2
T2 → waits for T1
```

Neither can continue.

```text
Progress = 0
```

## Starvation

```text
T1 → continues
T2 → continues
T3 → repeatedly denied
```

The system continues making progress.

```text
System progress > 0
T3 progress ≈ 0
```

---

# 5. Starvation vs Livelock

## Livelock

Threads repeatedly perform actions but fail to accomplish useful work.

```text
T1 → retry → conflict → retry
T2 → retry → conflict → retry
```

## Starvation

A particular thread repeatedly fails to obtain the resource or opportunity it needs.

```text
T1 → gets resource
T2 → gets resource
T3 → denied
T1 → gets resource
T2 → gets resource
T3 → denied
```

Mental model:

```text
Livelock:
    "Everyone keeps moving, but nobody gets anywhere."

Starvation:
    "Everyone else keeps moving, but I don't get my turn."
```

---

# 6. Main Causes of Starvation

Starvation can occur for several reasons:

```text
1. Unfair lock acquisition
2. Thread priority
3. Long critical sections
4. Excessive lock contention
5. Poor thread-pool configuration
6. Unbounded queues
7. Resource monopolization
8. Scheduling behavior
9. Aggressive retry loops
10. Poorly designed synchronization
```

---

# 7. Starvation Caused by Unfair Locking

Consider:

```java
synchronized (lock) {
    // critical section
}
```

Intrinsic monitors do not provide an application-level fairness policy such as:

```text
FIFO lock acquisition
```

Therefore, under contention, there is no simple guarantee that the longest-waiting thread gets the lock next.

Conceptually:

```text
T1 ─┐
T2 ─┼──> Lock
T3 ─┘
```

A thread that repeatedly loses acquisition opportunities can experience starvation.

---

# 8. Fair vs Unfair `ReentrantLock`

`ReentrantLock` allows you to choose fairness.

### Unfair lock

```java
Lock lock = new ReentrantLock();
```

### Fair lock

```java
Lock lock = new ReentrantLock(true);
```

The `true` requests a **fair ordering policy**.

Example:

```java
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class FairLockExample {

    private static final Lock LOCK =
            new ReentrantLock(true);

    public static void main(String[] args) {

        Runnable task = () -> {

            String name =
                    Thread.currentThread().getName();

            for (int i = 0; i < 5; i++) {

                LOCK.lock();

                try {
                    System.out.println(
                            name + " acquired lock"
                    );
                } finally {
                    LOCK.unlock();
                }
            }
        };

        new Thread(task, "Thread-1").start();
        new Thread(task, "Thread-2").start();
        new Thread(task, "Thread-3").start();
    }
}
```

A fair lock generally gives waiting threads a more orderly opportunity to acquire the lock.

However:

> **Fairness reduces starvation risk but does not mean perfect fairness under every scheduling circumstance.**

---

# 9. Fairness vs Throughput

Fairness has a cost.

An unfair lock may allow a thread that is already running to reacquire a lock quickly.

This can improve throughput.

Conceptually:

```text
Unfair lock
    ↓
less coordination
    ↓
potentially higher throughput
    ↓
higher starvation risk
```

Fair lock:

```text
Fair lock
    ↓
more orderly acquisition
    ↓
potentially lower throughput
    ↓
better fairness
```

Therefore:

```text
Fairness ↔ Throughput
```

is often a design trade-off.

---

# 10. Fairness Does Not Mean "Fast"

A fair lock may reduce starvation, but it can increase latency or reduce throughput.

For example:

```text
Unfair:

T1 → lock
T1 → lock again
T1 → lock again
T2 → eventually gets lock
```

versus:

```text
Fair:

T1 → lock
T2 → lock
T3 → lock
T1 → lock
```

The second approach provides more predictable access but may involve more scheduling and coordination overhead.

---

# 11. Starvation Caused by Long Critical Sections

Consider:

```java
synchronized (lock) {

    performDatabaseOperation();

    callExternalService();

    processLargeDataset();

    performExpensiveCalculation();
}
```

If this takes several seconds:

```text
T1
 ↓
acquires lock
 ↓
holds lock for 5 seconds
```

Other threads:

```text
T2 → waiting
T3 → waiting
T4 → waiting
```

A long critical section can cause severe waiting and potentially starvation.

---

# 12. Keep Critical Sections Small

Prefer:

```java
Data data;

synchronized (lock) {
    data = updateSharedState();
}

performExpensiveOperation(data);
```

over:

```java
synchronized (lock) {
    updateSharedState();
    performExpensiveOperation();
}
```

The general principle:

```text
Acquire lock
    ↓
Minimal shared-state operation
    ↓
Release lock
    ↓
Expensive work
```

This reduces contention and improves opportunities for other threads.

---

# 13. Thread Priority and Starvation

Java threads have priorities:

```java
Thread.MIN_PRIORITY
Thread.NORM_PRIORITY
Thread.MAX_PRIORITY
```

where:

```text
MIN_PRIORITY = 1
NORM_PRIORITY = 5
MAX_PRIORITY = 10
```

Example:

```java
thread.setPriority(Thread.MAX_PRIORITY);
```

A high-priority thread may receive more scheduling opportunities depending on the JVM and underlying operating system.

However:

> **Java thread priority is only a scheduling hint and should not be used as a correctness mechanism.**

You should not design a system assuming:

```text
MAX_PRIORITY
    ↓
always runs first
```

The actual behavior depends on the JVM, operating system, and runtime environment.

---

# 14. Priority-Based Starvation

Suppose:

```text
High-priority threads:
    T1
    T2
    T3

Low-priority thread:
    T4
```

If high-priority work continuously consumes available CPU resources:

```text
T1 → CPU
T2 → CPU
T3 → CPU
T1 → CPU
T2 → CPU
T3 → CPU

T4 → rarely scheduled
```

`T4` can experience starvation.

This is called **priority starvation**.

---

# 15. CPU Starvation vs Lock Starvation

Starvation does not necessarily involve locks.

## CPU starvation

A thread does not receive enough CPU execution time.

```text
T1 → CPU
T2 → CPU
T3 → CPU
T4 → rarely scheduled
```

## Lock starvation

A thread gets CPU time but repeatedly fails to obtain a required lock.

```text
T3:
    attempts lock
    ↓
    denied
    ↓
    attempts again
    ↓
    denied
```

These are different resource-starvation scenarios.

---

# 16. Thread-Pool Starvation

Thread pools introduce another important form of starvation.

Suppose:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(2);
```

There are only two worker threads.

Now submit:

```text
Task-A → waits for Task-C
Task-B → waits for Task-D
Task-C → queued
Task-D → queued
```

Execution:

```text
Worker-1 → Task-A → waiting
Worker-2 → Task-B → waiting

Task-C → queue
Task-D → queue
```

The workers are occupied waiting for tasks that cannot execute because no workers are available.

This is often called **thread-pool starvation deadlock** or **thread starvation deadlock**.

---

# 17. Thread-Pool Starvation Example

```java
ExecutorService executor =
        Executors.newFixedThreadPool(2);

Future<Integer> future1 =
        executor.submit(() -> {

            Future<Integer> future2 =
                    executor.submit(() -> 42);

            return future2.get();
        });

Future<Integer> future3 =
        executor.submit(() -> {

            Future<Integer> future4 =
                    executor.submit(() -> 100);

            return future4.get();
        });
```

Potential execution:

```text
Worker-1 → Task-1 → waits for Task-2
Worker-2 → Task-3 → waits for Task-4

Task-2 → queued
Task-4 → queued
```

No worker is available to execute the queued tasks.

Therefore:

```text
Worker-1 → waiting
Worker-2 → waiting
Task-2   → waiting in queue
Task-4   → waiting in queue
```

This is not necessarily a traditional lock deadlock.

It is a **resource exhaustion / thread-pool starvation problem**.

---

# 18. Why Thread-Pool Starvation Is Dangerous

Thread pools are shared resources.

If tasks block worker threads:

```text
Worker capacity
     ↓
decreases
     ↓
queue grows
     ↓
latency increases
     ↓
more tasks wait
     ↓
system becomes unhealthy
```

This can produce cascading failures.

---

# 19. Preventing Thread-Pool Starvation

### Avoid blocking tasks in small pools

Instead of:

```text
Worker
  ↓
blocks waiting for another task
```

consider:

```text
CompletableFuture
Async composition
Separate executor
Non-blocking coordination
```

---

# 20. Separate Pools for Different Workloads

Consider:

```text
CPU Executor
    ↓
CPU-intensive tasks

I/O Executor
    ↓
Database / network tasks
```

This prevents I/O-heavy work from consuming every worker needed for CPU-bound work.

For example:

```java
ExecutorService cpuPool =
        Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );

ExecutorService ioPool =
        Executors.newFixedThreadPool(50);
```

The exact sizes should be based on workload characteristics rather than arbitrary numbers.

---

# 21. Starvation in `BlockingQueue`

Consider a consumer system:

```text
Producer
   ↓
BlockingQueue
   ↓
Consumers
```

If one consumer monopolizes processing or the system has poor scheduling, other consumers may receive fewer opportunities.

Fairness can matter for some concurrent coordination mechanisms.

For example, `ArrayBlockingQueue` supports a fairness option:

```java
BlockingQueue<Integer> queue =
        new ArrayBlockingQueue<>(100, true);
```

The fairness parameter requests fair access to the queue's internal synchronization.

Again:

> Fairness generally improves ordering guarantees at some potential performance cost.

---

# 22. Starvation and Semaphores

A semaphore controls access to a limited number of permits.

```java
Semaphore semaphore =
        new Semaphore(3);
```

Three threads can acquire permits simultaneously.

If access is unfair:

```text
T1 → repeatedly acquires
T2 → repeatedly acquires
T3 → repeatedly acquires
T4 → continuously waits
```

A fair semaphore can be created:

```java
Semaphore semaphore =
        new Semaphore(3, true);
```

The fairness setting helps prevent threads from repeatedly bypassing other waiting threads.

---

# 23. Starvation and `ReadWriteLock`

Read/write locks can have starvation problems depending on implementation and usage.

Consider:

```text
Many readers
    ↓
continuously acquire read lock

Writer
    ↓
waits
```

If new readers are continually allowed to enter, a writer may wait for a very long time.

Conceptually:

```text
Reader-1 → read
Reader-2 → read
Reader-3 → read
Reader-4 → read
...
Writer   → waiting
```

This is **writer starvation**.

---

# 24. Reader Starvation

The reverse can also happen depending on the locking strategy.

If writers continuously acquire the write lock:

```text
Writer-1 → write
Writer-2 → write
Writer-3 → write
Writer-4 → write

Reader → waiting
```

The reader may experience starvation.

Therefore, read/write systems must consider:

```text
Reader fairness
Writer fairness
Throughput
Latency
Workload distribution
```

---

# 25. Starvation in Priority Queues

A `PriorityBlockingQueue` processes elements based on priority.

Suppose high-priority tasks continuously arrive:

```text
High → High → High → High → High → ...
```

and a low-priority task is already waiting:

```text
Low
 ↓
waiting
```

If high-priority work continues indefinitely, the low-priority task can experience starvation.

This is a general property of strict priority scheduling.

---

# 26. Aging as a Starvation Prevention Technique

A common solution in scheduling systems is **aging**.

The longer a task waits, the more its effective priority increases.

Example:

```text
Initial priority:

Task-A → 10
Task-B → 5
Task-C → 1
```

After waiting:

```text
Task-C → priority increases
```

Eventually:

```text
Task-C → gets scheduled
```

Conceptually:

```text
Waiting time
     ↓
priority increases
     ↓
eventual execution
```

This technique is common in operating-system scheduling concepts.

---

# 27. Starvation Prevention Strategies

There is no single solution.

The correct strategy depends on what is being starved.

### For locks

Use:

```text
fair locks
consistent lock design
short critical sections
reduced contention
```

### For thread pools

Use:

```text
appropriate pool sizing
separate pools
non-blocking composition
bounded queues
backpressure
```

### For scheduling

Use:

```text
fair scheduling
aging
bounded priorities
```

### For retry systems

Use:

```text
backoff
jitter
retry limits
```

### For shared resources

Use:

```text
quotas
rate limits
resource partitioning
fair allocation
```

---

# 28. Fairness vs Starvation

A useful relationship is:

```text
More fairness
      ↓
less chance of starvation
```

But:

```text
More fairness
      ↓
more coordination
      ↓
potentially lower throughput
```

Therefore, fairness is a **trade-off**, not an absolute optimization.

---

# 29. Fairness Is Not Always Necessary

Consider a high-throughput cache.

If an unfair lock provides:

```text
higher throughput
lower overhead
```

and starvation cannot practically occur because critical sections are extremely short, an unfair strategy may be preferable.

But consider:

```text
financial transaction processing
user-facing requests
bounded-latency systems
```

where indefinite waiting is unacceptable.

Fairness may be more important.

The correct question is:

> **What fairness guarantee does this workload actually require?**

---

# 30. Starvation and Latency

Starvation often appears as a latency problem.

Suppose:

```text
Average latency = 20ms
```

but one thread occasionally waits:

```text
10 seconds
```

Average latency may look healthy while tail latency is terrible.

Therefore, monitor:

```text
p50
p95
p99
p99.9
```

rather than only average latency.

Starvation is often visible in the **tail of the latency distribution**.

---

# 31. Production Example

Imagine an API server with:

```text
100 worker threads
```

A large number of long-running requests consume all workers.

```text
100 workers
   ↓
long-running requests
   ↓
new requests wait
```

A health-check request may also be queued behind those tasks.

The service may appear alive:

```text
CPU → active
Threads → active
Requests → processing
```

but some important requests cannot get execution time.

This is a form of resource starvation.

---

# 32. Starvation Cascading Into Other Failures

Starvation can trigger other concurrency problems.

For example:

```text
Thread starvation
      ↓
request queue grows
      ↓
latency increases
      ↓
timeouts occur
      ↓
clients retry
      ↓
more work arrives
      ↓
resource exhaustion
```

This can become a **retry storm** and eventually a cascading failure.

Therefore, starvation should be treated as a system-level reliability concern.

---

# 33. How to Detect Starvation

Useful signals include:

### Thread-level metrics

```text
Thread waiting time
Thread blocked time
Runnable time
CPU time
```

### Lock metrics

```text
Lock contention
Lock acquisition latency
Queue length
```

### Executor metrics

```text
Active threads
Pool size
Queue size
Task wait time
Task execution time
Rejected tasks
```

### Application metrics

```text
Request latency
Timeouts
Success rate
Queue depth
Retry rate
```

---

# 34. Thread Dumps and Starvation

Thread dumps can help identify suspicious patterns.

Suppose many threads are:

```text
BLOCKED
```

and one thread repeatedly owns a particular monitor.

This may indicate:

```text
long critical section
lock contention
potential starvation
```

But a single thread dump is not always enough.

For starvation, take multiple thread dumps over time:

```text
T1 → owns lock
T2 → BLOCKED
T3 → BLOCKED
T4 → BLOCKED

wait 5 seconds

T1 → still owns lock
T2 → BLOCKED
T3 → BLOCKED
T4 → BLOCKED
```

The repeated observation provides much stronger evidence.

---

# 35. Starvation Debugging Workflow

```text
Production symptom
       ↓
High latency / missing progress
       ↓
Check thread-pool metrics
       ↓
Check queue depth
       ↓
Check lock contention
       ↓
Take thread dumps
       ↓
Compare multiple dumps
       ↓
Identify resource owner
       ↓
Identify repeatedly denied work
       ↓
Find root cause
       ↓
Reduce contention / improve fairness
```

---

# 36. Common Mistakes

## Mistake 1: Assuming blocked means deadlocked

A thread can be blocked because another thread is legitimately using a lock.

```text
BLOCKED
    ≠
DEADLOCK
```

You need to determine whether the blocked thread eventually gets the resource.

---

## Mistake 2: Assuming fairness is always better

Fairness can reduce throughput.

The correct design depends on workload requirements.

---

## Mistake 3: Holding locks during I/O

This can cause:

```text
long lock duration
      ↓
high contention
      ↓
starvation risk
```

---

## Mistake 4: Ignoring thread-pool starvation

A service can appear to have enough threads while all workers are blocked waiting for other work.

---

## Mistake 5: Using thread priority for correctness

Thread priority is not a reliable synchronization mechanism.

---

## Mistake 6: Looking only at average latency

Starvation often manifests as extreme tail latency.

---

# 37. Advanced Concept: Progress Guarantees

Concurrency algorithms can be classified by their progress guarantees.

A simplified hierarchy is:

```text
Blocking
    ↓
Obstruction-Free
    ↓
Lock-Free
    ↓
Wait-Free
```

These are not simply "performance levels"; they describe different guarantees about progress.

### Blocking

A thread may wait indefinitely for a lock.

```text
Thread
  ↓
lock
  ↓
wait
```

### Lock-Free

The system as a whole guarantees that some thread makes progress.

However, an individual thread can potentially starve.

```text
System → progresses
Thread X → may repeatedly lose
```

### Wait-Free

Every operation completes within a bounded number of its own steps.

This gives a stronger individual progress guarantee.

---

# 38. Lock-Free Does Not Mean Starvation-Free

This is an important interview concept.

Suppose:

```text
T1
T2
T3
```

all repeatedly perform CAS operations.

It is possible that:

```text
T1 → succeeds
T2 → succeeds
T3 → fails

T1 → succeeds
T2 → succeeds
T3 → fails

T1 → succeeds
T2 → succeeds
T3 → fails
```

The system continues making progress.

Therefore, the algorithm can be lock-free while `T3` experiences starvation.

Remember:

```text
Lock-free:
    System makes progress.

Wait-free:
    Every operation eventually makes progress
    within a bounded number of steps.
```

---

# 39. Starvation in Real-World Systems

Common examples include:

### Web servers

```text
Long-running requests
        ↓
Worker exhaustion
        ↓
Short requests wait
```

### Database systems

```text
Long transactions
        ↓
Lock contention
        ↓
Other transactions wait
```

### Message consumers

```text
One workload dominates workers
        ↓
Other messages wait
```

### Priority queues

```text
Continuous high-priority work
        ↓
Low-priority work waits indefinitely
```

### Thread pools

```text
Workers blocked
        ↓
Queued tasks cannot execute
```

---

# 40. Design Checklist

When designing a concurrent system, ask:

```text
1. Can one thread monopolize this resource?

2. Can a thread wait indefinitely?

3. Is lock acquisition fair?

4. Are critical sections small?

5. Can one workload consume the entire thread pool?

6. Are CPU and I/O workloads isolated?

7. Are queues bounded?

8. Is there backpressure?

9. Can low-priority work be permanently delayed?

10. Are retry attempts bounded?

11. Are tail latencies monitored?

12. Can we identify which resource a thread is waiting for?
```

---

# 41. Interview Questions

## Basic

1. What is starvation?
2. How is starvation different from deadlock?
3. How is starvation different from livelock?
4. What causes starvation?
5. Can starvation happen without locks?
6. Can `synchronized` cause starvation?
7. What is thread starvation?
8. What is resource starvation?

---

## Intermediate

1. How can unfair locks cause starvation?
2. What is a fair `ReentrantLock`?
3. What is the difference between fair and unfair locking?
4. Does a fair lock guarantee perfect fairness?
5. How can long critical sections cause starvation?
6. How can thread priorities cause starvation?
7. What is thread-pool starvation?
8. How can `BlockingQueue` contribute to starvation?
9. How can `ReadWriteLock` cause writer starvation?
10. How can a priority queue cause starvation?

---

## SDE2

1. How would you design a system to prevent starvation?
2. When would you choose a fair `ReentrantLock`?
3. What are the performance trade-offs of fair locks?
4. How would you identify thread-pool starvation in production?
5. How would you distinguish thread-pool starvation from deadlock?
6. How would you debug a service where some requests never execute?
7. How can a long-running task affect unrelated requests?
8. How would you isolate CPU-bound and I/O-bound workloads?
9. How would you design fair access to a shared resource?
10. How can starvation lead to cascading failures?

---

## SDE3 / Advanced

1. Can a lock-free algorithm experience starvation?
2. What is the difference between lock-free and wait-free?
3. How would you guarantee bounded progress for every operation?
4. How would you design a fair scheduler?
5. How does resource partitioning reduce starvation?
6. How can thread-pool starvation cause cascading failures?
7. How can starvation interact with retry storms?
8. How would you design a workload-isolated executor architecture?
9. How would you monitor starvation using distributed metrics?
10. How would you balance fairness, throughput, and latency?

---

# 42. Interview Cheat Sheet

```text
STARVATION
    ↓
A thread repeatedly fails to obtain
the resource or execution opportunity
required to make progress.
```

### Common Causes

```text
Unfair locks
Long critical sections
Thread priorities
Lock contention
Thread-pool exhaustion
Priority queues
Resource monopolization
Poor scheduling
```

### Prevention

```text
Fair locks
Short critical sections
Appropriate pool sizing
Workload isolation
Bounded queues
Backpressure
Fair scheduling
Aging
Resource partitioning
```

### Important Distinction

```text
Deadlock
    → Nobody progresses

Livelock
    → Everyone is active but no useful progress

Starvation
    → Some progress while another thread is repeatedly denied
```

### Advanced Progress Guarantees

```text
Blocking
    ↓
Lock-Free
    ↓
Wait-Free
```

But:

```text
Lock-Free
    ≠
Starvation-Free
```

---

# 43. Key Takeaways

1. **Starvation occurs when a thread is repeatedly denied the resource or execution opportunity it needs to make progress.**
2. Unlike deadlock, the overall system may continue making progress.
3. Starvation can involve **locks, CPU time, thread-pool workers, queues, database resources, or other shared resources**.
4. Unfair resource allocation is a major cause of starvation.
5. `ReentrantLock(true)` can provide a fairness policy, but fairness can reduce throughput.
6. Java thread priority should not be relied upon for correctness.
7. Long critical sections significantly increase starvation risk.
8. Thread-pool starvation can occur when workers block waiting for work that requires those same workers.
9. Read/write locking can produce **reader or writer starvation** depending on the workload and fairness policy.
10. Priority queues can starve low-priority work when high-priority work continuously arrives.
11. Fairness is a trade-off between **progress guarantees, throughput, latency, and scheduling overhead**.
12. Lock-free algorithms can still starve individual threads.
13. **Wait-free** algorithms provide a stronger per-operation progress guarantee than lock-free algorithms.
14. Production starvation is often visible through **tail latency, queue depth, lock contention, blocked time, and executor metrics**.
15. The best solution is usually to control **resource ownership, contention, workload isolation, and fairness**, rather than simply adding more threads.

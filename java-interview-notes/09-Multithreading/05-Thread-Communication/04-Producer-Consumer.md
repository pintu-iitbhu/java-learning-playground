# Producer-Consumer Pattern

## 1. Overview

The **Producer-Consumer pattern** is one of the most important concurrency patterns in multithreaded programming.

It separates:

* **Producers** — generate or submit work/data.
* **Consumers** — process or consume that work/data.
* **Buffer/Queue** — temporarily stores work between producers and consumers.

The basic architecture is:

```text
                 PRODUCERS
              ┌──────┼──────┐
              ↓      ↓      ↓
            P1       P2     P3
              \      |      /
               \     |     /
                ↓    ↓    ↓
             ┌───────────────┐
             │    BUFFER     │
             │    / QUEUE    │
             └───────────────┘
                ↓    ↓    ↓
              C1     C2     C3
              └──────┼──────┘
                     ↓
                 CONSUMERS
```

The producer does not need to know which consumer will process its work.

Likewise, consumers do not need to know which producer created the work.

This creates **decoupling between work generation and work processing**.

---

# 2. Why Producer-Consumer Exists

Consider an application receiving requests:

```text
Client
  ↓
API Server
  ↓
Process Request
```

If processing is expensive, the request-handling thread may become blocked for a long time.

Instead:

```text
Client
  ↓
API Server
  ↓
Work Queue
  ↓
Worker Threads
  ↓
Processing
```

The API layer produces work.

Worker threads consume work.

This allows the system to control:

* Concurrency
* Throughput
* Resource utilization
* Backpressure
* Work distribution
* Isolation between request arrival and processing

---

# 3. Core Problem

The producer and consumer operate at different speeds.

Suppose:

```text
Producer = 1,000 tasks/sec
Consumer = 500 tasks/sec
```

Then:

```text
Queue growth = 500 tasks/sec
```

Eventually the queue can become full.

Conversely:

```text
Producer = 100 tasks/sec
Consumer = 500 tasks/sec
```

The consumer may frequently have no work.

Therefore, the system needs to handle both:

```text
Producer faster
    ↓
Queue grows
    ↓
Backpressure


Consumer faster
    ↓
Queue becomes empty
    ↓
Consumer waits
```

---

# 4. Fundamental Conditions

A bounded producer-consumer queue has two primary conditions.

### Condition 1 — Not Full

Producer can proceed when:

```text
queue.size() < capacity
```

### Condition 2 — Not Empty

Consumer can proceed when:

```text
queue.size() > 0
```

Therefore:

```text
                 Queue
                  │
        ┌─────────┴─────────┐
        ↓                   ↓
   Producer             Consumer
        │                   │
   queue full?          queue empty?
        │                   │
      YES                 YES
        ↓                   ↓
      WAIT                 WAIT
```

---

# 5. Unbounded vs Bounded Queue

## Unbounded Queue

Conceptually:

```text
Producer
   ↓
Queue
   ↓
Consumer
```

The queue can continue growing.

Problem:

```text
Producer >> Consumer
       ↓
Queue grows indefinitely
       ↓
Memory exhaustion
```

Therefore, "unbounded" does not mean unlimited in a physical sense.

Memory is still finite.

---

## Bounded Queue

A bounded queue has a maximum capacity:

```text
Queue capacity = 100
```

If:

```text
queue.size() == 100
```

the producer must wait or reject work.

This creates **backpressure**.

---

# 6. Backpressure

Backpressure is the mechanism by which a downstream component communicates that it cannot accept additional work at the current rate.

Example:

```text
Producer
   │
   │ 1000 req/s
   ↓
Queue
   │
   │ 500 req/s
   ↓
Consumer
```

The queue fills.

Eventually:

```text
Queue FULL
   ↓
Producer must slow down
```

This prevents unlimited buffering.

A bounded queue is therefore both:

```text
Buffer
+
Concurrency control
```

---

# 7. Naive Implementation

A simple shared queue might look like:

```java
Queue<Integer> queue = new LinkedList<>();
```

But this is not thread-safe.

Multiple producers and consumers may concurrently modify it.

For example:

```text
Producer A ──┐
Producer B ──┼──→ LinkedList
Consumer A ──┤
Consumer B ──┘
```

Without synchronization, operations can race.

We need to protect:

```text
queue state
+
size
+
empty/full conditions
```

---

# 8. Producer-Consumer Using `synchronized`

A simple bounded buffer:

```java
import java.util.LinkedList;
import java.util.Queue;

public class BoundedBuffer<T> {

    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;
    }

    public synchronized void put(T item)
            throws InterruptedException {

        while (queue.size() == capacity) {
            wait();
        }

        queue.add(item);

        notifyAll();
    }

    public synchronized T take()
            throws InterruptedException {

        while (queue.isEmpty()) {
            wait();
        }

        T item = queue.remove();

        notifyAll();

        return item;
    }
}
```

The producer:

```text
queue full?
    ↓
  wait
    ↓
space available
    ↓
add item
    ↓
notifyAll
```

The consumer:

```text
queue empty?
    ↓
  wait
    ↓
item available
    ↓
remove item
    ↓
notifyAll
```

---

# 9. Why `while` Is Required

Never write:

```java
if (queue.isEmpty()) {
    wait();
}
```

Use:

```java
while (queue.isEmpty()) {
    wait();
}
```

Similarly:

```java
while (queue.size() == capacity) {
    wait();
}
```

Why?

Because after waking:

```text
Thread wakes
   ↓
reacquires monitor
   ↓
another thread may have changed queue
   ↓
condition must be checked again
```

This also protects against spurious wakeups.

---

# 10. Producer Flow

A producer follows:

```text
                Producer
                    │
                    ↓
              acquire lock
                    │
                    ↓
            queue full?
             /        \
           yes         no
            │           │
            ↓           ↓
          wait()      add item
            │           │
            └─────┐     ↓
                  │   signal
                  │     │
                  └─────┤
                        ↓
                   release lock
```

The actual code:

```java
synchronized void put(T item)
        throws InterruptedException {

    while (queue.size() == capacity) {
        wait();
    }

    queue.add(item);

    notifyAll();
}
```

---

# 11. Consumer Flow

A consumer follows:

```text
                Consumer
                    │
                    ↓
              acquire lock
                    │
                    ↓
            queue empty?
             /        \
           yes         no
            │           │
            ↓           ↓
          wait()     remove item
            │           │
            └─────┐     ↓
                  │   signal
                  │     │
                  └─────┤
                        ↓
                   release lock
```

Code:

```java
synchronized T take()
        throws InterruptedException {

    while (queue.isEmpty()) {
        wait();
    }

    T item = queue.remove();

    notifyAll();

    return item;
}
```

---

# 12. Why `notifyAll()` Is Often Used

Consider:

```text
5 Producers
5 Consumers
```

If the queue becomes non-empty:

```text
Consumer may proceed
```

If the queue becomes non-full:

```text
Producer may proceed
```

With a single monitor wait set, `notify()` can wake a thread whose condition is not satisfied.

Example:

```text
Queue becomes non-empty
       ↓
notify()
       ↓
Producer wakes
       ↓
Producer condition:
"queue is not full"
       ↓
Producer may already have been able to proceed
```

Another consumer might remain asleep.

`notifyAll()` avoids depending on which waiter is selected.

However, it can cause unnecessary wakeups.

---

# 13. Producer-Consumer with `ReentrantLock`

The same pattern can be implemented using explicit locking:

```java
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBuffer<T> {

    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    private final ReentrantLock lock =
            new ReentrantLock();

    private final Condition notFull =
            lock.newCondition();

    private final Condition notEmpty =
            lock.newCondition();

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;
    }

    public void put(T item)
            throws InterruptedException {

        lock.lockInterruptibly();

        try {
            while (queue.size() == capacity) {
                notFull.await();
            }

            queue.add(item);

            notEmpty.signal();

        } finally {
            lock.unlock();
        }
    }

    public T take()
            throws InterruptedException {

        lock.lockInterruptibly();

        try {
            while (queue.isEmpty()) {
                notEmpty.await();
            }

            T item = queue.remove();

            notFull.signal();

            return item;

        } finally {
            lock.unlock();
        }
    }
}
```

This design is more precise than the monitor-based version.

---

# 14. Why Two Conditions Matter

With `ReentrantLock`:

```text
                 Lock
                  │
          ┌───────┴────────┐
          │                │
       notFull          notEmpty
          │                │
      Producers         Consumers
```

When producer adds an item:

```java
notEmpty.signal();
```

It signals consumers.

When consumer removes an item:

```java
notFull.signal();
```

It signals producers.

This avoids waking unrelated threads.

---

# 15. Producer-Consumer Using `BlockingQueue`

Java already provides a production-ready abstraction:

```java
BlockingQueue<T>
```

Example:

```java
BlockingQueue<Integer> queue =
        new ArrayBlockingQueue<>(100);
```

Producer:

```java
queue.put(10);
```

Consumer:

```java
Integer value = queue.take();
```

The queue handles the synchronization internally.

Conceptually:

```text
Producer
   │
   │ put()
   ↓
┌──────────────┐
│ BlockingQueue│
└──────────────┘
   │
   │ take()
   ↓
Consumer
```

This is generally the preferred solution for ordinary producer-consumer problems.

---

# 16. Important `BlockingQueue` Methods

### `put()`

Blocks if the queue is full.

```java
queue.put(item);
```

---

### `take()`

Blocks if the queue is empty.

```java
T item = queue.take();
```

---

### `offer()`

Attempts insertion without waiting indefinitely.

```java
boolean added = queue.offer(item);
```

---

### Timed `offer()`

```java
boolean added =
        queue.offer(item, 2, TimeUnit.SECONDS);
```

---

### `poll()`

Returns immediately if no item exists.

```java
T item = queue.poll();
```

---

### Timed `poll()`

```java
T item =
        queue.poll(2, TimeUnit.SECONDS);
```

---

# 17. `put()` vs `offer()`

This is an important design distinction.

### `put()`

```java
queue.put(item);
```

If full:

```text
Producer
   ↓
WAIT
```

### `offer()`

```java
queue.offer(item);
```

If full:

```text
Producer
   ↓
false
```

This allows the caller to decide what to do:

```text
reject
retry
drop
fallback
return error
```

---

# 18. `take()` vs `poll()`

### `take()`

```java
queue.take();
```

If empty:

```text
Consumer
   ↓
WAIT
```

### `poll()`

```java
queue.poll();
```

If empty:

```text
null
```

This distinction matters when designing worker behavior.

---

# 19. Types of `BlockingQueue`

Java provides several implementations.

```text
BlockingQueue
│
├── ArrayBlockingQueue
├── LinkedBlockingQueue
├── PriorityBlockingQueue
├── DelayQueue
└── SynchronousQueue
```

### ArrayBlockingQueue

Bounded, array-backed queue.

```java
new ArrayBlockingQueue<>(100);
```

Useful when explicit capacity and predictable memory usage are important.

---

### LinkedBlockingQueue

Linked-node based queue.

Can be bounded or effectively unbounded depending on how it is constructed.

```java
new LinkedBlockingQueue<>(100);
```

---

### PriorityBlockingQueue

Elements are ordered by priority.

```java
BlockingQueue<Task> queue =
        new PriorityBlockingQueue<>();
```

It is not a naturally bounded queue.

---

### DelayQueue

Elements become available only after their delay expires.

Useful for delayed tasks and expiration-based workflows.

---

### SynchronousQueue

Has no internal capacity for storing elements.

A producer hands an item directly to a consumer.

Conceptually:

```text
Producer
   │
   │ handoff
   ↓
Consumer
```

This is useful in certain thread-pool and handoff designs.

---

# 20. Bounded Queue as Backpressure

Suppose:

```text
Producer rate = 10,000/sec
Consumer rate = 5,000/sec
Queue capacity = 1,000
```

Initially:

```text
Queue
0 → 500 → 1000
```

Then:

```text
Queue FULL
```

The producer must stop or slow down.

This is backpressure.

Without a bound:

```text
1000
5000
10000
50000
100000
...
```

Eventually:

```text
OutOfMemoryError
```

or severe GC pressure may occur.

---

# 21. Queue Capacity Is a Design Decision

Choosing queue capacity is not arbitrary.

A larger queue provides:

* More buffering
* Better tolerance of short traffic spikes

But it can also cause:

* Higher memory usage
* Higher latency
* More stale work
* Longer recovery time
* Delayed failure visibility

A smaller queue provides:

* Faster backpressure
* Lower memory usage
* Lower queued latency

But may reject/block producers more frequently.

Therefore:

> Queue capacity is part of system design, not merely a configuration value.

---

# 22. Producer-Consumer and Thread Pools

Thread pools commonly use producer-consumer internally.

Conceptually:

```text
Application Threads
        │
        │ submit tasks
        ↓
   Work Queue
        │
        ↓
   Worker Threads
   ┌────┼────┐
   ↓    ↓    ↓
  W1   W2   W3
```

For example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);
```

Conceptually:

```text
submit()
   ↓
task queue
   ↓
worker
   ↓
execute task
```

Understanding producer-consumer is therefore essential for understanding `ExecutorService` and `ThreadPoolExecutor`.

---

# 23. Producer-Consumer and Backpressure in APIs

Consider:

```text
HTTP Requests
      ↓
API Servers
      ↓
Internal Queue
      ↓
Workers
      ↓
Database
```

If the database can handle only:

```text
2,000 operations/sec
```

but the API receives:

```text
10,000 operations/sec
```

the queue will grow.

A bounded queue allows the system to say:

```text
"Downstream cannot accept more work."
```

The API layer can then:

* Reject requests
* Return a retryable response
* Apply rate limiting
* Degrade functionality
* Route work elsewhere

This is much safer than allowing unlimited queue growth.

---

# 24. Poison Pill Pattern

A common technique for stopping consumers is the **poison pill**.

A special message represents shutdown:

```java
static final Task POISON_PILL = ...;
```

Consumer:

```java
while (true) {

    Task task = queue.take();

    if (task == POISON_PILL) {
        break;
    }

    process(task);
}
```

Shutdown:

```java
queue.put(POISON_PILL);
```

For multiple consumers, you may need one poison pill per consumer or another coordinated shutdown mechanism.

---

# 25. Poison Pill Limitations

The poison-pill approach requires careful design.

Potential problems:

* Poison pill may be processed before earlier tasks if ordering is not guaranteed.
* Number of consumers must be considered.
* Producers may continue submitting work.
* Shutdown semantics can become complicated.
* A poison pill may be inappropriate when multiple independent producers exist.

Therefore, production systems often combine queue shutdown with:

```text
interrupt()
+
executor shutdown
+
draining
+
graceful termination
```

depending on the requirements.

---

# 26. Sentinel vs Poison Pill

The general idea is a **sentinel value**.

Example:

```text
NORMAL TASK
NORMAL TASK
NORMAL TASK
STOP
```

The consumer recognizes:

```text
STOP
```

as control information rather than normal business data.

This pattern is useful but should not be confused with an actual queue shutdown mechanism.

---

# 27. Multiple Producers and Consumers

A scalable design might have:

```text
P1 ──┐
P2 ──┤
P3 ──┤
P4 ──┤
     ↓
┌──────────────┐
│ BlockingQueue│
└──────────────┘
     ↓
C1 ──┤
C2 ──┤
C3 ──┤
C4 ──┘
```

The queue provides coordination.

Producers do not need to coordinate directly with consumers.

This reduces coupling.

---

# 28. Work Distribution

A queue naturally provides work distribution.

Suppose:

```text
Queue:
T1 T2 T3 T4 T5 T6
```

Workers:

```text
C1 → T1
C2 → T2
C3 → T3
```

After completion:

```text
C1 → T4
C2 → T5
C3 → T6
```

This provides a simple form of dynamic load balancing.

Faster consumers can naturally process more tasks.

---

# 29. Ordering Guarantees

A FIFO queue generally provides ordering such as:

```text
T1
T2
T3
T4
```

But with multiple consumers:

```text
C1 → T1
C2 → T2
```

completion order is not necessarily:

```text
T1 complete
T2 complete
```

It could be:

```text
T2 complete
T1 complete
```

Therefore:

> Queue ordering does not automatically imply processing or completion ordering.

This is an important distributed/concurrent systems distinction.

---

# 30. Exactly-Once Processing Is Not Automatic

Producer-consumer itself does not guarantee:

```text
exactly once
```

A consumer may:

1. Take a message.
2. Process it.
3. Crash before recording completion.

Or:

1. Process successfully.
2. Fail before acknowledging externally.

Therefore, production systems may require:

```text
idempotency
deduplication
acknowledgement
retry
transactional processing
```

These concerns go beyond the basic in-memory producer-consumer pattern.

---

# 31. Error Handling

Consumers should not silently terminate because one task failed.

Bad:

```java
while (true) {
    Task task = queue.take();
    process(task);
}
```

if `process()` can throw an unchecked exception that escapes the worker loop.

A more robust design might be:

```java
while (!Thread.currentThread().isInterrupted()) {

    Task task = queue.take();

    try {
        process(task);
    } catch (Exception e) {
        handleFailure(task, e);
    }
}
```

The exact strategy depends on whether failures should:

* Retry
* Dead-letter
* Skip
* Stop the worker
* Stop the entire application

---

# 32. Graceful Shutdown

A producer-consumer system should define:

```text
How do producers stop?
How do consumers stop?
What happens to queued tasks?
What happens to currently executing tasks?
```

Possible lifecycle:

```text
RUNNING
   ↓
STOP ACCEPTING NEW TASKS
   ↓
DRAIN QUEUE
   ↓
FINISH ACTIVE TASKS
   ↓
STOP WORKERS
   ↓
TERMINATED
```

This is the foundation of graceful shutdown.

---

# 33. Interrupt-Based Consumer Shutdown

A worker may use:

```java
while (!Thread.currentThread().isInterrupted()) {

    try {
        Task task = queue.take();
        process(task);

    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
    }
}
```

The important principle is:

> Treat interruption as a cooperative request to stop.

Do not simply swallow the interruption:

```java
catch (InterruptedException e) {
}
```

unless there is a very deliberate reason.

---

# 34. Producer-Consumer vs Thread Pool

They are related but not identical.

### Producer-Consumer

Focus:

```text
Work generation
     ↓
Queue
     ↓
Work consumption
```

### Thread Pool

Focus:

```text
Task submission
     ↓
Worker management
     ↓
Task execution
```

A thread pool commonly uses a producer-consumer architecture internally.

---

# 35. Producer-Consumer vs BlockingQueue

Producer-consumer is the **pattern**.

`BlockingQueue` is one **implementation mechanism**.

```text
Producer-Consumer
       │
       ├── wait/notify
       ├── Lock + Condition
       ├── BlockingQueue
       └── other queue/message mechanisms
```

Do not treat these as competing concepts.

---

# 36. Performance Considerations

Producer-consumer performance depends on:

```text
Producer throughput
Consumer throughput
Queue capacity
Number of consumers
Task execution time
Lock contention
CPU availability
Memory
Context switching
```

If tasks are CPU-bound:

```text
More consumers ≠ unlimited performance
```

Eventually CPU saturation occurs.

If tasks are I/O-bound:

```text
More concurrent consumers
may improve throughput
```

until another resource becomes the bottleneck.

---

# 37. CPU-Bound Example

Suppose:

```text
8 CPU cores
```

and tasks are computationally expensive.

Using:

```text
1000 consumer threads
```

is unlikely to produce 1000x throughput.

Instead, you may encounter:

```text
Context switching
Cache pressure
Scheduling overhead
CPU contention
```

A bounded worker pool is generally more appropriate.

---

# 38. I/O-Bound Example

Suppose consumers spend significant time waiting for:

```text
Database
Network
External API
Disk
```

More concurrent workers may improve utilization because many workers can wait while others perform useful work.

However, concurrency should still be bounded by downstream capacity.

For example:

```text
Database connection pool = 50
```

Having:

```text
500 database-consuming threads
```

does not mean the database can handle 500 concurrent queries effectively.

---

# 39. Producer-Consumer as a Decoupling Pattern

One of the most important architectural benefits is temporal decoupling.

Without queue:

```text
Producer
   ↓
Consumer
```

The producer depends directly on consumer availability.

With queue:

```text
Producer
   ↓
Queue
   ↓
Consumer
```

The producer and consumer can operate at different times and rates.

This provides:

```text
Temporal decoupling
+
Load smoothing
+
Backpressure
+
Work distribution
```

---

# 40. Real-World Examples

Producer-consumer appears in many systems:

### Web server

```text
Requests
   ↓
Request Queue
   ↓
Worker Threads
```

### Logging

```text
Application
   ↓
Log Queue
   ↓
Log Writer
```

### Image processing

```text
Upload
   ↓
Processing Queue
   ↓
Image Workers
```

### Email

```text
Application
   ↓
Email Queue
   ↓
Email Workers
```

### Payment processing

```text
Payment Events
   ↓
Queue
   ↓
Payment Processing Workers
```

### Kafka consumers

Conceptually:

```text
Kafka
   ↓
Consumer
   ↓
Internal Work Queue
   ↓
Worker Threads
```

The exact architecture depends on ordering and partitioning requirements.

---

# 41. Production Design Questions

When designing a producer-consumer system, ask:

```text
1. Is the queue bounded?

2. What is the expected producer rate?

3. What is the expected consumer rate?

4. What happens when the queue is full?

5. What happens when the queue is empty?

6. How many producers exist?

7. How many consumers exist?

8. Are tasks independent?

9. Is ordering required?

10. Is processing idempotent?

11. What happens when a consumer crashes?

12. What happens when processing fails?

13. What happens during shutdown?

14. How are retries handled?

15. Is there a dead-letter mechanism?

16. What metrics are needed?

17. What is the maximum acceptable queue latency?

18. What downstream resource limits concurrency?
```

---

# 42. Important Metrics

A production producer-consumer system should typically monitor:

```text
Queue depth
Queue utilization
Queue wait time
Task processing time
Producer rate
Consumer rate
Task failure rate
Retry rate
Rejected task count
Active workers
Worker utilization
Throughput
Latency
```

One especially useful metric is:

```text
Queue age / oldest task age
```

because queue size alone may not reveal latency problems.

---

# 43. Common Mistakes

### Mistake 1 — Unbounded queue without considering memory

```text
Producer > Consumer
      ↓
Queue grows forever
```

---

### Mistake 2 — Too many consumer threads

More threads can increase:

```text
contention
context switching
memory consumption
```

---

### Mistake 3 — Ignoring downstream limits

If the database supports 50 concurrent operations, blindly creating 500 consumers may make the system worse.

---

### Mistake 4 — Using sleep for coordination

Bad:

```java
Thread.sleep(1000);
```

to "wait for work."

Use blocking mechanisms.

---

### Mistake 5 — Incorrect shutdown

Workers can remain permanently blocked on:

```java
queue.take();
```

if no shutdown mechanism exists.

---

### Mistake 6 — Swallowing interruption

Bad:

```java
catch (InterruptedException e) {
}
```

---

### Mistake 7 — Assuming FIFO means completion order

Multiple consumers can complete tasks in a different order.

---

### Mistake 8 — Assuming queue guarantees exactly-once processing

It does not.

---

# 44. Comparison of Implementations

| Approach                      | Advantages                            | Disadvantages               |
| ----------------------------- | ------------------------------------- | --------------------------- |
| `wait()` / `notifyAll()`      | Fundamental, simple for learning      | Error-prone, low-level      |
| `ReentrantLock` + `Condition` | Flexible, multiple conditions         | More complex                |
| `BlockingQueue`               | High-level, safe, production-friendly | Less control over internals |
| Executor + work queue         | Task execution abstraction            | More complex lifecycle      |
| External message broker       | Durable, distributed                  | Operational complexity      |

---

# 45. Interview: Implementing a Blocking Queue

A classic SDE2 question is:

> Implement a thread-safe bounded blocking queue.

Minimum requirements:

```text
put()
take()
capacity
blocking when full
blocking when empty
thread safety
interruption
```

A strong solution using `ReentrantLock`:

```java
class BlockingQueue<T> {

    private final Queue<T> queue;
    private final int capacity;

    private final ReentrantLock lock =
            new ReentrantLock();

    private final Condition notEmpty =
            lock.newCondition();

    private final Condition notFull =
            lock.newCondition();

    public void put(T item)
            throws InterruptedException {

        lock.lockInterruptibly();

        try {
            while (queue.size() == capacity) {
                notFull.await();
            }

            queue.add(item);
            notEmpty.signal();

        } finally {
            lock.unlock();
        }
    }

    public T take()
            throws InterruptedException {

        lock.lockInterruptibly();

        try {
            while (queue.isEmpty()) {
                notEmpty.await();
            }

            T item = queue.remove();
            notFull.signal();

            return item;

        } finally {
            lock.unlock();
        }
    }
}
```

During an interview, don't immediately write code.

First explain:

```text
Shared state
    ↓
Queue + capacity

Conditions
    ↓
notEmpty
notFull

Producer
    ↓
wait if full

Consumer
    ↓
wait if empty

Producer adds
    ↓
signal notEmpty

Consumer removes
    ↓
signal notFull
```

That demonstrates understanding rather than memorization.

---

# 46. SDE2 Follow-Up Questions

Expect questions such as:

### Why `while`?

Because the condition must be rechecked after waking.

### Why two conditions?

To separate producers waiting for space from consumers waiting for data.

### Why `signal()` instead of `signalAll()`?

If one state transition can make only one waiter useful, `signal()` can reduce unnecessary wakeups.

### What if the consumer crashes?

The queue retains unconsumed items, but the overall system needs failure/retry semantics.

### What if the queue becomes full?

Apply backpressure:

```text
block
reject
drop
retry
fallback
```

depending on requirements.

### How would you add timeout?

Use:

```java
offer(item, timeout, unit)
poll(timeout, unit)
```

or timed `Condition.await()`.

---

# 47. SDE3-Level Design

At SDE3 level, the discussion should move beyond:

> "How do I implement a blocking queue?"

toward:

> "How do I design a reliable work-processing system?"

Think in terms of:

```text
                 Producers
                     │
                     ↓
              Admission Control
                     │
                     ↓
              Bounded Buffer
                     │
                     ↓
              Worker Pool
                     │
          ┌──────────┼──────────┐
          ↓          ↓          ↓
       Worker     Worker     Worker
          │          │          │
          └──────────┼──────────┘
                     ↓
                Downstream
                     │
                     ↓
                Success/Failure
                  │       │
                  ↓       ↓
               Commit   Retry
                          │
                          ↓
                     Dead Letter
```

Now the important questions become:

```text
How do we handle overload?

How do we guarantee bounded memory?

How do we prevent duplicate processing?

How do we recover from worker crashes?

How do we preserve ordering?

How do we retry failed tasks?

How do we prevent poison messages?

How do we gracefully shut down?

How do we observe queue latency?

How do we scale consumers?

How do we protect downstream services?
```

That is the transition from **multithreading knowledge** to **production concurrency/system design**.

---

# 48. Key Takeaways

```text
Producer
    ↓
Queue
    ↓
Consumer
```

The producer-consumer pattern provides:

* Decoupling
* Buffering
* Load smoothing
* Work distribution
* Backpressure
* Controlled concurrency

The most important Java implementations are:

```text
wait()/notifyAll()
       ↓
ReentrantLock + Condition
       ↓
BlockingQueue
       ↓
ExecutorService / ThreadPoolExecutor
```

Remember:

1. Producers generate work.
2. Consumers process work.
3. The queue decouples producers and consumers.
4. Bounded queues provide backpressure.
5. Empty queues cause consumers to wait.
6. Full queues cause producers to wait or reject work.
7. `while` must be used around condition waits.
8. `BlockingQueue` is usually preferable to manually implementing wait/notify.
9. Queue ordering does not guarantee completion ordering with multiple consumers.
10. Producer-consumer does not automatically provide exactly-once processing.
11. Shutdown and failure handling must be explicitly designed.
12. Consumer concurrency should respect downstream resource limits.
13. Queue capacity affects both memory and latency.
14. Queue depth and oldest-task age are valuable production metrics.
15. Producer-consumer is a fundamental building block of thread pools and asynchronous systems.

---

# 49. Related Topics

```text
05-Thread-Communication/
│
├── 01-Thread-Communication.md
│       ↓
│   General communication concepts
│
├── 02-wait-notify-notifyAll.md
│       ↓
│   Intrinsic monitor communication
│
├── 03-Condition-and-Lock-Communication.md
│       ↓
│   Explicit lock + condition communication
│
└── 04-Producer-Consumer.md   ← CURRENT
        ↓
    Practical concurrency pattern
```

The next logical section is:

```text
06-Thread-Interruption-and-Coordination/
├── 01-Thread-Interruption.md
├── 02-join-Sleep-Yield-and-Park.md
└── 03-Thread-Cooperation-and-Cancellation.md
```

Start with **`01-Thread-Interruption.md`**, because interruption is fundamental to understanding cancellation, executor shutdown, blocking operations, and graceful termination in Java concurrency.

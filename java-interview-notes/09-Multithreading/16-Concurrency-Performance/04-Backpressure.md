# Backpressure

## 1. Overview

**Backpressure** is a mechanism that prevents a producer from overwhelming a consumer when data, requests, or tasks are produced faster than they can be processed.

The fundamental problem is:

```text
Producer Rate > Consumer Processing Rate
```

Without backpressure:

```text
Producer
   │
   │ 10,000 items/sec
   ↓
Queue
   │
   │ 1,000 items/sec
   ↓
Consumer
```

The queue continuously grows.

Eventually:

```text
Queue grows
    ↓
Memory usage grows
    ↓
Latency grows
    ↓
Timeouts occur
    ↓
Requests fail
    ↓
Retries increase load
    ↓
System becomes unstable
```

Backpressure provides a way for the consumer or downstream resource to communicate:

> **"I cannot process work this quickly. Slow down, wait, reject, or otherwise control the incoming load."**

---

# 2. Why Backpressure Matters

Concurrency allows multiple tasks to execute concurrently, but concurrency without resource limits can overwhelm the system.

Consider:

```text
Client
  │
  │ 100,000 requests/sec
  ↓
API Server
  │
  │ 100,000 tasks/sec
  ↓
Database
  │
  │ Capacity = 5,000 queries/sec
  ↓
Database
```

The database cannot process the incoming rate.

If the application accepts everything:

```text
100,000 requests/sec
        ↓
Queue
        ↓
Queue grows continuously
```

A better system limits the amount of work allowed into the pipeline.

---

# 3. The Producer-Consumer Model

Backpressure is easiest to understand using the producer-consumer model.

```text
Producer
   │
   ↓
Queue / Buffer
   │
   ↓
Consumer
```

Example:

```text
Producer:
10,000 messages/sec

Consumer:
2,000 messages/sec
```

Therefore:

```text
Net queue growth =
10,000 - 2,000
=
8,000 messages/sec
```

Unless the producer slows down or messages are dropped/rejected, the queue will eventually become unsustainable.

---

# 4. Backpressure vs Buffering

Buffering temporarily absorbs bursts.

Backpressure controls sustained overload.

### Buffering

```text
Producer ──> Buffer ──> Consumer
```

Suppose:

```text
Producer = 10,000/sec
Consumer = 5,000/sec
```

A buffer can temporarily absorb the difference.

But if the difference continues:

```text
Buffer:
100
1000
10,000
100,000
1,000,000
...
```

Eventually the buffer fills.

Therefore:

> **A buffer delays overload; backpressure manages overload.**

---

# 5. Bounded vs Unbounded Queues

### Unbounded queue

```text
Producer
   ↓
+-------------------+
| Queue              |
|                    |
|  grows indefinitely|
+-------------------+
   ↓
Consumer
```

Potential problems:

* Memory exhaustion
* Increasing latency
* Hidden overload
* Large backlog
* Poor failure behavior

### Bounded queue

```text
Producer
   ↓
+-------------------+
| Queue              |
| Capacity = 1000    |
+-------------------+
   ↓
Consumer
```

Once full, the system must decide what to do.

Possible actions:

```text
Block
Reject
Drop
Run in caller
Retry later
Slow producer
```

A bounded queue is one of the simplest forms of backpressure.

---

# 6. Backpressure Strategies

Common strategies include:

```text
1. Blocking
2. Rejecting
3. Dropping
4. Throttling
5. Rate limiting
6. Queue bounding
7. Concurrency limiting
8. Load shedding
9. Batching
10. Flow control
```

Different workloads require different strategies.

---

# 7. Blocking

The producer can wait when the consumer cannot keep up.

Example:

```text
Producer
   ↓
Bounded Queue
   ↓
Queue Full
   ↓
Producer Blocks
```

Java example:

```java
BlockingQueue<Task> queue = new ArrayBlockingQueue<>(100);

queue.put(task);
```

If the queue is full, `put()` waits until capacity becomes available.

Conceptually:

```text
Producer
   │
   ↓
Queue full
   │
   ↓
WAIT
   │
   ↓
Consumer removes task
   │
   ↓
Producer continues
```

This naturally propagates pressure backward.

---

# 8. Rejecting Work

Instead of blocking, the producer can reject work when capacity is exhausted.

Example:

```java
BlockingQueue<Task> queue = new ArrayBlockingQueue<>(100);

if (!queue.offer(task)) {
    reject(task);
}
```

Possible responses:

```text
HTTP 429 Too Many Requests
HTTP 503 Service Unavailable
Application-specific error
Message rejection
```

This is useful when waiting indefinitely is worse than failing quickly.

---

# 9. Dropping Work

Some workloads can tolerate losing work.

Examples:

* Metrics
* Telemetry
* Debug events
* Non-critical notifications
* Real-time sensor data

Example:

```text
Queue full
   ↓
Drop newest item
```

or:

```text
Queue full
   ↓
Drop oldest item
```

The correct policy depends on business semantics.

For financial transactions, blindly dropping work would generally be unacceptable.

---

# 10. Throttling

Throttling deliberately limits processing or production rate.

Example:

```text
Producer:
100,000 requests/sec

Throttle:
5,000 requests/sec

Consumer:
5,000 requests/sec
```

The system remains within its sustainable capacity.

Common mechanisms:

```text
Rate limiter
Token bucket
Leaky bucket
Concurrency limiter
Semaphore
```

---

# 11. Rate Limiting

Rate limiting restricts how many operations may occur within a period.

Example:

```text
100 requests/sec per client
```

Conceptually:

```text
Requests
   ↓
Rate Limiter
   │
   ├── Allowed
   │
   └── Rejected / Delayed
```

Rate limiting is a form of load control and can provide backpressure at system boundaries.

---

# 12. Concurrency Limiting

Rate limiting controls:

```text
Requests / unit time
```

Concurrency limiting controls:

```text
Number of operations executing simultaneously
```

Example:

```text
Maximum concurrent DB operations = 50
```

Even if 10,000 requests arrive:

```text
10,000 Requests
       ↓
Concurrency Limiter
       ↓
50 Active Operations
       ↓
Remaining requests wait/reject
```

A semaphore is a common implementation technique:

```java
Semaphore semaphore = new Semaphore(50);

semaphore.acquire();

try {
    performDatabaseOperation();
} finally {
    semaphore.release();
}
```

---

# 13. Queue-Based Backpressure

A common architecture is:

```text
Producer
   ↓
Bounded Queue
   ↓
Worker Pool
   ↓
Consumer
```

Example:

```text
HTTP Request
    ↓
Task Queue
    ↓
10 Workers
    ↓
Database
```

If the queue fills:

```text
Queue Full
    ↓
Backpressure
    ↓
Producer slows / blocks / rejects
```

This protects the worker pool and downstream resource.

---

# 14. Thread Pool as a Backpressure Boundary

A properly configured `ThreadPoolExecutor` can provide bounded concurrency.

Example:

```java
ThreadPoolExecutor executor =
        new ThreadPoolExecutor(
                10,
                20,
                30,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(100)
        );
```

The system has explicit capacity:

```text
Core workers = 10
Maximum workers = 20
Queue capacity = 100
```

Once these limits are reached, the rejection policy determines what happens.

---

# 15. Rejection Policies

Java's `ThreadPoolExecutor` provides policies such as:

```text
AbortPolicy
CallerRunsPolicy
DiscardPolicy
DiscardOldestPolicy
```

### AbortPolicy

Rejects the task by throwing an exception.

```text
Queue full
   ↓
Reject
```

### CallerRunsPolicy

The submitting thread executes the task.

```text
Worker pool full
      ↓
Caller executes task
      ↓
Producer naturally slows down
```

This is an interesting form of backpressure.

### DiscardPolicy

Silently drops the task.

Suitable only when dropping work is acceptable.

### DiscardOldestPolicy

Drops the oldest queued task and attempts to submit the new one.

This is appropriate only for workloads where discarding older work makes semantic sense.

---

# 16. CallerRunsPolicy as Backpressure

Consider:

```text
Producer Thread
      |
      ↓
Thread Pool
      |
      X
    FULL
```

With `CallerRunsPolicy`:

```text
Producer Thread
      |
      ↓
Executes Task Itself
```

The producer becomes temporarily occupied.

Therefore:

```text
Producer speed ↓
Task submission rate ↓
Load on executor ↓
```

This is a powerful example of **feedback-based backpressure**.

---

# 17. Backpressure in HTTP APIs

Suppose:

```text
Incoming traffic = 20,000 req/sec
Service capacity = 5,000 req/sec
```

Accepting everything is dangerous.

Possible strategies:

```text
Rate limit
Queue
Reject
Load shed
Autoscale
Degrade functionality
```

For example:

```text
Client
  ↓
Load Balancer
  ↓
Rate Limiter
  ↓
Service
  ↓
Bounded Worker Pool
  ↓
Database
```

Each layer can protect the next one.

---

# 18. HTTP 429 and Backpressure

HTTP APIs often communicate overload using:

```text
429 Too Many Requests
```

This tells clients:

> You are sending requests faster than allowed.

The response may include retry guidance such as:

```text
Retry-After
```

Clients should avoid immediately retrying at full speed.

---

# 19. HTTP 503 and Capacity Exhaustion

`503 Service Unavailable` can be appropriate when a service temporarily cannot handle requests.

Conceptually:

```text
Service capacity exhausted
        ↓
Reject request
        ↓
Client may retry later
```

Whether `429`, `503`, or another response is appropriate depends on what caused the overload and the API contract.

---

# 20. Retry Storms

Retries can make backpressure problems much worse.

Consider:

```text
Service B overloaded
       ↓
Service A request fails
       ↓
A retries
       ↓
More requests sent to B
       ↓
B becomes more overloaded
       ↓
More failures
       ↓
More retries
```

This creates a positive feedback loop.

```text
Failure
  ↓
Retry
  ↓
More Load
  ↓
More Failure
  ↓
More Retry
```

This is a **retry storm**.

---

# 21. Exponential Backoff

A common retry strategy is exponential backoff.

Example:

```text
Attempt 1 → wait 100 ms
Attempt 2 → wait 200 ms
Attempt 3 → wait 400 ms
Attempt 4 → wait 800 ms
```

Instead of:

```text
Retry immediately
Retry immediately
Retry immediately
```

which can amplify overload.

---

# 22. Jitter

If thousands of clients use identical retry delays:

```text
100 ms
200 ms
400 ms
800 ms
```

they may retry simultaneously.

This creates synchronized bursts.

Jitter introduces randomness:

```text
Client A → 327 ms
Client B → 381 ms
Client C → 294 ms
Client D → 352 ms
```

This spreads retries over time.

Common pattern:

```text
Exponential Backoff + Jitter
```

---

# 23. Backpressure Across Distributed Services

Consider:

```text
Service A
   ↓
Service B
   ↓
Service C
   ↓
Database
```

Suppose C slows down.

Without backpressure:

```text
A → B → C
        ↓
      Slow
```

The slowdown propagates as:

```text
C latency ↑
     ↓
B requests accumulate
     ↓
B latency ↑
     ↓
A requests accumulate
     ↓
A latency ↑
```

This can become a cascading failure.

---

# 24. Queue Depth as a Backpressure Signal

Queue depth is an important operational metric.

Example:

```text
Queue capacity = 10,000

Current depth:
500
```

Healthy.

Later:

```text
Current depth:
8,000
```

Warning.

Eventually:

```text
Current depth:
10,000
```

The queue is full.

Useful metrics:

```text
Queue depth
Queue utilization %
Queue wait time
Task processing time
Task arrival rate
Task completion rate
```

---

# 25. Arrival Rate vs Service Rate

Let:

```text
λ = arrival rate
μ = service rate
```

Example:

```text
λ = 1,000 tasks/sec
μ = 2,000 tasks/sec
```

The consumer has sufficient capacity.

But if:

```text
λ = 2,000 tasks/sec
μ = 1,000 tasks/sec
```

the backlog grows.

The fundamental condition for sustainable operation is approximately:

```text
Arrival Rate < Sustainable Service Rate
```

for a stable system under sustained load.

---

# 26. Burst Traffic

Backpressure becomes especially important when traffic is bursty.

Example:

```text
Normal:
1,000 req/sec

Burst:
20,000 req/sec
```

A bounded queue can absorb a short burst:

```text
Burst
 ↓
Queue temporarily grows
 ↓
Consumer catches up
 ↓
Queue returns to normal
```

But if the high rate continues:

```text
Queue keeps growing
```

The system needs actual load control.

---

# 27. Buffering Capacity

Suppose:

```text
Producer = 10,000/sec
Consumer = 8,000/sec
```

Difference:

```text
2,000/sec
```

If the queue can hold:

```text
20,000 items
```

then approximately:

```text
20,000 / 2,000
= 10 seconds
```

of sustained imbalance can be absorbed before the queue fills.

This is useful for capacity planning.

---

# 28. Backpressure and Memory

Unbounded concurrency and queues can create memory pressure.

Example:

```text
1 million queued tasks
```

If each task consumes:

```text
10 KB
```

then the queued task memory alone is approximately:

```text
1,000,000 × 10 KB
≈ 10 GB
```

This is why queue capacity is also a memory-management decision.

---

# 29. Backpressure and Latency

Queueing increases latency.

Suppose:

```text
Processing time = 20 ms
```

But a request waits:

```text
500 ms
```

in a queue.

Total latency:

```text
Queue wait
+
Processing time
=
500 ms + 20 ms
=
520 ms
```

Therefore:

> **Backpressure can increase immediate rejection or waiting, but uncontrolled buffering can create much worse latency.**

---

# 30. Load Shedding

When a system is overloaded, it may intentionally discard lower-priority work.

Example:

```text
High priority:
Payment
Authentication
Settlement
```

versus:

```text
Low priority:
Analytics
Metrics
Recommendations
```

During overload:

```text
Keep:
Critical traffic

Drop/defer:
Non-critical traffic
```

This is called **load shedding**.

---

# 31. Priority-Based Backpressure

A queue may classify tasks:

```text
High Priority
Medium Priority
Low Priority
```

During normal operation:

```text
Process everything
```

During overload:

```text
High → process
Medium → process if capacity
Low → reject/defer
```

This protects critical business operations.

---

# 32. Bulkheads

The **bulkhead pattern** isolates resources so that one overloaded workload does not consume everything.

Example:

```text
                    Service
                       |
          +------------+------------+
          ↓                         ↓
      Payment Pool              Reporting Pool
       20 threads                10 threads
```

If reporting becomes overloaded:

```text
Reporting Pool → exhausted
```

payment processing can continue.

Without isolation:

```text
All Requests
     ↓
One Shared Pool
     ↓
Reporting overload
     ↓
Entire service affected
```

Bulkheads are a powerful form of resource-level backpressure.

---

# 33. Connection Pools as Backpressure

A database connection pool naturally limits concurrency.

Example:

```text
1000 requests
      ↓
DB Connection Pool
      ↓
50 connections
      ↓
Database
```

Only 50 database operations can execute concurrently through that pool.

The remaining requests must:

```text
Wait
Timeout
Reject
```

This is a form of bounded concurrency.

However, connection-pool waiting must be monitored because excessive waiting can create high latency.

---

# 34. Semaphore-Based Backpressure

A semaphore can limit concurrent access to an expensive resource.

Example:

```java
Semaphore semaphore = new Semaphore(20);

void callExternalService() throws InterruptedException {
    semaphore.acquire();

    try {
        externalCall();
    } finally {
        semaphore.release();
    }
}
```

Maximum concurrent calls:

```text
20
```

Even if 1,000 application threads exist.

This protects the external resource.

---

# 35. Backpressure with `BlockingQueue`

Example:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(100);

producer:

queue.put(task);

consumer:

while (true) {
    Task task = queue.take();
    process(task);
}
```

If the queue becomes full:

```text
producer → waits
```

If the queue becomes empty:

```text
consumer → waits
```

This creates natural coordination between producer and consumer.

---

# 36. Reactive Streams

Reactive programming explicitly models demand.

Conceptually:

```text
Producer
   ↓
Publisher
   ↓
Subscriber
```

The subscriber can communicate how much it is ready to consume.

The conceptual relationship is:

```text
Consumer Demand
      ↓
Producer Output
```

Java's Reactive Streams ecosystem uses concepts such as:

```text
Publisher
Subscriber
Subscription
Processor
```

The important idea is:

> **The consumer controls or influences how much data the producer sends.**

---

# 37. Demand-Based Flow Control

Instead of:

```text
Producer:
"Here are 1,000,000 items."
```

the consumer can effectively say:

```text
"I can handle 100 items."
```

Then:

```text
Consumer demand = 100
        ↓
Producer emits ≈ 100
```

This avoids uncontrolled buffering.

---

# 38. Backpressure in Messaging Systems

Messaging systems often use some combination of:

```text
Consumer groups
Partitions
Prefetch limits
Batch size
Polling limits
Acknowledgements
Visibility timeouts
Rate limits
```

Example:

```text
Message Broker
      ↓
Consumer
      ↓
Database
```

If the database slows down, the consumer should not necessarily continue pulling unlimited messages.

Possible strategies:

```text
Reduce polling
Reduce batch size
Pause consumption
Limit in-flight messages
Increase consumer capacity
```

---

# 39. Backpressure and Kafka-Style Consumers

A consumer processing messages may follow:

```text
Poll messages
      ↓
Process
      ↓
Commit
```

If processing becomes slow:

```text
Messages arrive
      ↓
Consumer lag ↑
```

Consumer lag is an important indicator of downstream pressure.

Potential responses include:

```text
Increase consumer parallelism
Increase partitions
Optimize processing
Batch operations
Reduce upstream production
Pause/defer processing
```

The correct solution depends on whether the bottleneck is:

```text
CPU
Database
Network
Consumer code
Partition count
```

---

# 40. Backpressure and Batch Processing

Batching can increase throughput.

Instead of:

```text
1 item → DB
1 item → DB
1 item → DB
```

process:

```text
100 items → DB batch
```

Benefits may include:

* Fewer network round trips
* Better database efficiency
* Fewer synchronization operations
* Better CPU utilization

But larger batches can increase:

* Memory usage
* Per-item latency
* Failure scope

Therefore batch size must be tuned.

---

# 41. Backpressure and Timeouts

Every blocking operation should have a reasonable timeout where appropriate.

Examples:

```text
Queue wait timeout
Connection acquisition timeout
Database timeout
HTTP timeout
Lock acquisition timeout
```

Without timeouts:

```text
Thread
  ↓
Wait forever
  ↓
Thread pool exhausted
```

Timeouts provide a way to fail fast when capacity is unavailable.

---

# 42. Backpressure and Cancellation

If work is no longer needed, cancellation can release resources.

Example:

```text
Client request
      ↓
Long-running task
      ↓
Client disconnects
```

If the server continues processing unnecessarily:

```text
CPU consumed
DB resources consumed
Threads occupied
```

Cancellation can prevent unnecessary work.

Backpressure and cancellation often work together.

---

# 43. Backpressure and Virtual Threads

Virtual threads make it inexpensive to represent many concurrent blocking tasks.

However:

> **Virtual threads do not eliminate the need for backpressure.**

Suppose:

```text
1 million virtual threads
       ↓
Database
       ↓
100 connections
```

The database remains limited.

Allowing one million concurrent database operations is not automatically safe.

You may still need:

```text
Semaphore
Connection pool
Rate limiter
Bounded concurrency
Queue
```

Virtual threads reduce thread-management overhead; they do not increase the capacity of downstream resources.

---

# 44. Backpressure and Thread Pools

A healthy thread-pool design often considers:

```text
Maximum workers
+
Bounded queue
+
Rejection policy
+
Task timeout
+
Monitoring
```

Example:

```text
Incoming Tasks
      ↓
Bounded Queue
      ↓
Worker Pool
      ↓
External Resource
```

Each layer has a finite capacity.

---

# 45. Backpressure vs Rate Limiting

They are related but not identical.

### Rate limiting

Controls the rate:

```text
Requests/sec
```

Example:

```text
100 req/sec
```

### Backpressure

Controls the flow based on downstream capacity or demand.

Example:

```text
Consumer is overloaded
      ↓
Producer slows down
```

Rate limiting can be one mechanism used to implement backpressure.

---

# 46. Backpressure vs Load Shedding

### Backpressure

Attempts to control incoming work.

```text
Slow down
Wait
Queue
Reject
```

### Load shedding

Intentionally discards work.

```text
Overloaded
   ↓
Drop non-critical requests
```

Load shedding is often used when waiting would cause worse system behavior.

---

# 47. Backpressure vs Circuit Breaker

These patterns solve different problems.

### Backpressure

Controls load:

```text
Too much work
    ↓
Reduce incoming work
```

### Circuit breaker

Protects against an unhealthy downstream dependency:

```text
Dependency failing
    ↓
Stop sending requests temporarily
```

They can be combined.

```text
Rate Limiter
     ↓
Concurrency Limiter
     ↓
Circuit Breaker
     ↓
Downstream Service
```

---

# 48. Cascading Failure

A system without proper backpressure can experience cascading failure.

Example:

```text
Service A
    ↓
Service B
    ↓
Database
```

Database becomes slow:

```text
Database latency ↑
        ↓
B requests take longer
        ↓
B threads become occupied
        ↓
B thread pool exhausted
        ↓
A requests timeout
        ↓
A retries
        ↓
B receives more traffic
        ↓
Database receives more traffic
```

This creates a feedback loop.

Backpressure helps break this chain.

---

# 49. Designing a Backpressure Strategy

For each stage ask:

### 1. What is the maximum sustainable throughput?

```text
requests/sec
messages/sec
tasks/sec
```

### 2. What resource limits capacity?

```text
CPU
Memory
Database
Network
Connections
External service
```

### 3. What should happen when capacity is reached?

Choose:

```text
Block
Queue
Reject
Drop
Throttle
Degrade
```

### 4. How much buffering is acceptable?

Define:

```text
Maximum queue size
Maximum wait time
Maximum in-flight operations
```

### 5. What happens during sustained overload?

Define:

```text
Load shedding
Rate limiting
Autoscaling
Fallback
Retry policy
```

---

# 50. Example: Production API

Suppose:

```text
Incoming:
10,000 req/sec

Application capacity:
5,000 req/sec

Database capacity:
3,000 queries/sec
```

A poor architecture:

```text
10,000 Requests
       ↓
Unlimited Thread Pool
       ↓
Unlimited Queue
       ↓
Database
```

Likely result:

```text
Queue ↑
Memory ↑
Latency ↑
Timeouts ↑
Retries ↑
```

A better design:

```text
                 10K req/s
                     ↓
               Rate Limiter
                     ↓
             Bounded Concurrency
                     ↓
              Worker Pool
                     ↓
             DB Connection Pool
                     ↓
               Database
```

And when overloaded:

```text
Reject / throttle / degrade
```

instead of allowing unlimited work into the system.

---

# 51. Backpressure Design Principles

## Principle 1 — Every system has a capacity limit

There is always some bottleneck:

```text
CPU
Memory
DB
Network
External Service
```

Design around it.

---

## Principle 2 — Make capacity explicit

Use:

```text
Bounded queues
Maximum workers
Maximum connections
Maximum in-flight requests
```

---

## Principle 3 — Don't hide overload

An unbounded queue can make the system appear healthy while latency silently grows.

Prefer visible overload.

---

## Principle 4 — Fail deliberately

When capacity is exhausted, define the behavior:

```text
Reject
Throttle
Drop
Degrade
Wait
```

Don't let the system fail accidentally.

---

## Principle 5 — Protect critical resources

Use:

```text
Bulkheads
Concurrency limits
Connection pools
Rate limits
```

---

## Principle 6 — Avoid retry amplification

Use:

```text
Exponential backoff
Jitter
Retry limits
Timeouts
Circuit breakers
```

---

# 52. Common Mistakes

### Mistake 1 — Using unbounded queues

```text
Producer faster than consumer
        ↓
Queue grows forever
```

---

### Mistake 2 — Unlimited concurrency

```text
100,000 requests
        ↓
100,000 threads/tasks
```

This can overwhelm downstream systems.

---

### Mistake 3 — Retrying immediately

```text
Failure
 ↓
Immediate retry
 ↓
Failure
 ↓
Immediate retry
```

This can create retry storms.

---

### Mistake 4 — Ignoring downstream capacity

Application capacity may be:

```text
10,000 req/s
```

while the database supports:

```text
2,000 req/s
```

The database determines the practical limit for database-dependent operations.

---

### Mistake 5 — Holding resources while waiting

Example:

```text
Thread
 ↓
DB Connection
 ↓
Wait for another resource
```

This can waste scarce resources.

---

### Mistake 6 — Treating virtual threads as unlimited resources

Virtual threads are lightweight, but:

```text
Database
CPU
Memory
Network
```

still have finite capacity.

---

# 53. Measuring Backpressure

Important metrics include:

```text
Request rate
Processing rate
Queue depth
Queue utilization
Queue wait time
Active workers
Rejected tasks
Dropped tasks
Timeouts
Retry count
Connection-pool wait time
Database latency
Consumer lag
P95/P99 latency
```

A particularly useful relationship is:

```text
Arrival Rate
     vs
Processing Rate
```

If:

```text
Arrival Rate > Processing Rate
```

for a sustained period, backlog will grow.

---

# 54. Interview Questions

## Basic

### Q1. What is backpressure?

Backpressure is a mechanism for controlling incoming work when a downstream component cannot process work at the incoming rate.

---

### Q2. Why is backpressure necessary?

Without backpressure, queues, memory usage, thread counts, or downstream load can grow without bound, eventually causing latency, failures, or system instability.

---

### Q3. What are common backpressure techniques?

```text
Bounded queues
Blocking
Rate limiting
Concurrency limiting
Throttling
Rejection
Load shedding
Batching
Flow control
```

---

# 55. Intermediate Interview Questions

### Q4. What is the difference between buffering and backpressure?

Buffering temporarily absorbs bursts.

Backpressure actively controls the flow when the consumer cannot keep up.

---

### Q5. Why are bounded queues generally safer than unbounded queues?

They place an explicit upper bound on memory and backlog.

When capacity is exhausted, the system must make an explicit overload decision.

---

### Q6. How does `CallerRunsPolicy` provide backpressure?

When the executor is saturated, the submitting thread executes the task itself.

This consumes the producer's execution time and naturally reduces the task submission rate.

---

### Q7. What happens if producer rate continuously exceeds consumer rate?

The backlog grows continuously.

Eventually:

```text
Queue full
   ↓
Memory/resource exhaustion
   ↓
Latency/timeouts/failures
```

unless the system applies backpressure, rejection, dropping, scaling, or another capacity-control strategy.

---

# 56. SDE2/SDE3 Interview Questions

### Q8. Design an API capable of handling traffic bursts without overwhelming the database.

A reasonable architecture:

```text
Client
  ↓
Load Balancer
  ↓
Rate Limiter
  ↓
Bounded Concurrency
  ↓
Worker Pool
  ↓
Bounded Queue
  ↓
DB Connection Pool
  ↓
Database
```

Additional mechanisms:

```text
Timeouts
Retries with exponential backoff + jitter
Circuit breaker
Load shedding
Autoscaling
Monitoring
```

---

### Q9. Your service receives 20K requests/sec but the database can process only 5K/sec. What would you do?

Do not simply create more threads.

Consider:

```text
Rate limiting
Bounded concurrency
Queueing where latency allows
Caching
Batching
Database optimization
Load shedding
Prioritization
Autoscaling where applicable
```

The correct architecture depends on whether requests can safely wait and whether all requests are equally important.

---

### Q10. Why can retries make overload worse?

Because retries create additional traffic against an already overloaded dependency.

```text
Overload
  ↓
Failures
  ↓
Retries
  ↓
More Load
  ↓
More Overload
```

Use:

```text
Exponential backoff
+
Jitter
+
Retry limits
+
Timeouts
```

---

### Q11. Do virtual threads eliminate backpressure?

No.

Virtual threads make blocking concurrency cheaper, but downstream resources remain bounded.

For example:

```text
1,000,000 Virtual Threads
          ↓
100 DB Connections
          ↓
Database
```

The database still determines the sustainable concurrency for database operations.

---

# 57. Quick Revision

```text
Producer Rate > Consumer Rate
              ↓
           Backlog
              ↓
      ┌───────┴────────┐
      ↓                ↓
   Buffering        Backpressure
      ↓                ↓
Temporary        Control incoming
absorption           work
      │                │
      └───────┬────────┘
              ↓
      Stable Resource Usage
```

### Main mechanisms

```text
Backpressure
│
├── Bounded Queue
├── Blocking
├── Rejection
├── Rate Limiting
├── Concurrency Limiting
├── Throttling
├── Load Shedding
├── Batching
├── Flow Control
├── Bulkheads
└── Retry Backoff
```

---

# 58. Key Takeaways

1. **Backpressure prevents producers from overwhelming consumers.**

2. **Buffering and backpressure are not the same.** Buffering absorbs temporary bursts; backpressure manages sustained imbalance.

3. **Unbounded queues can hide overload and eventually cause memory and latency problems.**

4. **Bounded queues make system capacity explicit.**

5. **Rate limiting controls request rate; concurrency limiting controls simultaneous work.**

6. **Thread pools can act as backpressure boundaries when properly bounded.**

7. **`CallerRunsPolicy` is an example of feedback-based backpressure.**

8. **Retries can amplify overload and cause retry storms.**

9. **Exponential backoff and jitter reduce retry amplification.**

10. **Bulkheads isolate overloaded resources and prevent cascading failures.**

11. **Backpressure must consider downstream capacity, not just application capacity.**

12. **Virtual threads do not eliminate the need for backpressure.**

13. **Queue depth, wait time, rejection rate, consumer lag, and P99 latency are important backpressure metrics.**

14. **A stable system must ensure that sustained arrival rate does not exceed sustainable processing capacity.**

The core mental model:

```text
                  PRODUCER
                     │
                     │
              Arrival Rate (λ)
                     │
                     ↓
             ┌───────────────┐
             │ Flow Control  │
             └───────┬───────┘
                     │
              Bounded Work
                     │
                     ↓
             ┌───────────────┐
             │ Queue / Pool  │
             └───────┬───────┘
                     │
              Processing Rate
                     │
                     ↓
                 CONSUMER
                     │
                     ↓
               DOWNSTREAM
                  RESOURCE
                     │
                     ↓
              Capacity Limit
                     │
                     └───────→ Feedback
```

> **Backpressure is fundamentally about making system capacity explicit and ensuring that incoming work is controlled before overload propagates through the system.**

---

## Related Notes

* `01-Concurrency-Performance-Basics.md`
* `02-Contention-and-Throughput.md`
* `03-Lock-Contention.md`
* `05-Concurrency-Performance-Tuning.md`
* `../07-Executor-Framework/03-ThreadPoolExecutor.md`
* `../07-Executor-Framework/05-Thread-Pool-Sizing-and-Configuration.md`
* `../08-Concurrent-Collections/02-BlockingQueue.md`
* `../14-Virtual-Threads/01-Virtual-Threads.md`
* `../15-Concurrency-Design-Patterns/07-Fan-Out-Fan-In-and-Pipeline.md`

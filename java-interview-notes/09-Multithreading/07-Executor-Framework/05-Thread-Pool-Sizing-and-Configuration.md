# Thread Pool Sizing and Configuration

> **Package:** `java.util.concurrent`
> **Primary class:** `ThreadPoolExecutor`
> **Level:** Intermediate → Advanced → SDE2/SDE3

---

## 1. Overview

Thread-pool sizing is the process of deciding:

* how many worker threads to maintain
* how many tasks can wait in the queue
* when to create additional workers
* what to do when the executor is saturated
* how to prevent resource exhaustion
* how to balance throughput and latency

A thread pool is not simply:

```text
number of threads = CPU cores
```

The correct configuration depends on:

```text
Workload
+
CPU capacity
+
I/O waiting time
+
Task latency
+
Memory
+
Queue capacity
+
Downstream limits
+
Traffic pattern
+
Latency requirements
```

A useful mental model is:

```text
                 Thread Pool Configuration
                          │
          ┌───────────────┼────────────────┐
          ↓               ↓                ↓
      Thread Count    Queue Capacity   Rejection
          │               │                │
          └───────────────┼────────────────┘
                          ↓
                    Concurrency
                          │
                          ↓
               Throughput + Latency
```

---

# 2. Why Thread Pool Sizing Matters

Consider a service with:

```text
8 CPU cores
```

A naive configuration might be:

```text
pool size = 8
```

But suppose every task spends:

```text
20 ms CPU
80 ms waiting for database
```

Then workers are idle from the CPU's perspective during much of their lifetime.

A larger pool may allow more concurrent tasks while some workers wait for I/O.

Conversely, for CPU-heavy work:

```text
100 ms CPU
0 ms I/O
```

creating hundreds of threads usually does not improve throughput.

Therefore:

```text
Optimal pool size
    ≠
One universal number
```

---

# 3. The Three Main Workload Categories

Before configuring a pool, classify the workload.

## CPU-Bound

Examples:

* encryption
* compression
* image processing
* complex calculations
* data transformation
* CPU-heavy algorithms

Characteristics:

```text
CPU utilization → high
I/O wait        → low
```

---

## I/O-Bound

Examples:

* HTTP requests
* database queries
* file I/O
* network calls
* remote service calls

Characteristics:

```text
CPU utilization → lower
Waiting time    → significant
```

---

## Mixed Workload

Example:

```text
Read from database
        ↓
Transform data
        ↓
Call external API
        ↓
Process result
        ↓
Write database
```

This workload contains both:

```text
I/O
+
CPU
```

Mixed workloads often benefit from separating different stages rather than putting everything into one executor.

---

# 4. CPU-Bound Thread Pool

For CPU-heavy workloads, the number of useful concurrent workers is usually close to the amount of CPU capacity available.

A commonly used starting point is:

```text
Threads ≈ Number of available processors
```

or sometimes:

```text
Threads ≈ CPU cores + small amount of overhead
```

But this is only a starting point.

The actual optimal value depends on:

* CPU architecture
* other processes
* garbage collection
* workload characteristics
* synchronization
* container CPU limits
* application behavior

---

# 5. Runtime.availableProcessors()

Java provides:

```java
int processors =
    Runtime.getRuntime().availableProcessors();
```

Example:

```java
int cpuCount =
    Runtime.getRuntime().availableProcessors();

ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        cpuCount,
        cpuCount,
        0,
        TimeUnit.MILLISECONDS,
        new ArrayBlockingQueue<>(100)
    );
```

For CPU-bound workloads, this can be a reasonable initial configuration.

However:

> `availableProcessors()` is a capacity signal, not a guarantee of optimal pool size.

---

# 6. Containerized Applications

In modern backend systems, especially Kubernetes environments, CPU availability may be constrained by container configuration.

For example:

```text
Physical machine
       ↓
64 CPUs

Container limit
       ↓
4 CPUs
```

The application should size CPU-bound concurrency around the CPU capacity actually available to the process/container, not blindly around the physical machine.

This is particularly important in:

* Docker
* Kubernetes
* cloud environments
* autoscaled services

---

# 7. Why Too Many CPU Threads Hurt

Suppose:

```text
CPU cores = 8
```

and:

```text
thread pool = 1000
```

for CPU-bound tasks.

Potential behavior:

```text
1000 runnable threads
        ↓
8 CPU cores
        ↓
Frequent scheduling
        ↓
Context switching
        ↓
Cache disruption
        ↓
CPU contention
        ↓
Lower efficiency
```

Therefore:

```text
More threads
    ≠
More CPU throughput
```

---

# 8. Context Switching

A context switch occurs when the CPU changes from executing one thread to another.

With too many runnable threads:

```text
Thread A
   ↓
Thread B
   ↓
Thread C
   ↓
Thread D
   ↓
...
```

The operating system spends increasing effort managing execution.

Context switching is not free.

It can involve:

* scheduler work
* register state changes
* cache effects
* branch prediction disruption
* memory locality loss

Therefore, excessive concurrency can reduce performance.

---

# 9. I/O-Bound Thread Pools

I/O-bound tasks behave differently.

Suppose:

```text
Task latency = 100 ms

CPU time = 10 ms
I/O wait = 90 ms
```

A worker spends most of its lifetime waiting.

Conceptually:

```text
100 ms task
├── 10 ms CPU
└── 90 ms waiting
```

If only eight workers exist:

```text
8 workers
   ↓
All waiting on I/O
   ↓
CPU may be underutilized
```

A larger number of workers can allow other tasks to execute while some workers are waiting.

---

# 10. Basic I/O Pool Formula

A commonly cited starting approximation is:

```text
N_threads ≈ N_CPU × (1 + W/C)
```

Where:

```text
N_CPU = available CPU processors

W = average waiting time

C = average CPU computation time
```

For example:

```text
CPU = 8
CPU time = 20 ms
Wait time = 80 ms
```

Then:

```text
N_threads
≈ 8 × (1 + 80/20)

≈ 8 × 5

≈ 40
```

This suggests around:

```text
40 threads
```

as a starting point.

It is **not a universal formula**.

Always validate with measurements.

---

# 11. Why the Formula Makes Sense

If:

```text
W/C = 4
```

then a task spends approximately:

```text
20% CPU
80% waiting
```

Therefore, while one worker waits:

```text
Other workers
      ↓
Can use CPU
```

The goal is to keep the CPU reasonably utilized without creating excessive contention.

---

# 12. Alternative Formula Using CPU Utilization

Another useful conceptual model is:

```text
N_threads ≈ N_CPU × Target_Utilization × (1 + W/C)
```

For example:

```text
CPU = 8
Target utilization = 0.8
W/C = 4
```

Then:

```text
N_threads
≈ 8 × 0.8 × 5
≈ 32
```

Again:

> Treat these formulas as starting points for experimentation, not exact answers.

---

# 13. Queue Capacity

Thread count is only one part of executor configuration.

You must also choose:

```java
BlockingQueue<Runnable>
```

Example:

```java
new ArrayBlockingQueue<>(100)
```

This determines how many tasks can wait.

Conceptually:

```text
Workers
   ↓
Queue
   ↓
Rejected Tasks
```

---

# 14. Why Queue Capacity Matters

Suppose:

```text
Workers = 10
Queue = 10,000
```

A traffic spike can cause:

```text
Workers busy
      ↓
Tasks enter queue
      ↓
Queue grows
      ↓
Latency grows
      ↓
Memory usage grows
```

The system may remain "healthy" according to CPU metrics while user-visible latency becomes terrible.

Therefore:

```text
Queue capacity
```

is also a latency and overload-control parameter.

---

# 15. Bounded Queue

Example:

```java
new ArrayBlockingQueue<>(500)
```

Advantages:

* predictable memory usage
* explicit capacity
* overload becomes visible
* enables rejection/backpressure

Conceptually:

```text
Task arrival
     ↓
Worker capacity
     ↓
Bounded queue
     ↓
Reject / backpressure
```

---

# 16. Unbounded Queue

Example:

```java
new LinkedBlockingQueue<>()
```

Advantages:

* fewer immediate rejections
* can absorb bursts

But:

```text
Traffic > Processing Capacity
        ↓
Queue keeps growing
        ↓
Latency keeps increasing
        ↓
Memory pressure
        ↓
Potential OOM
```

An unbounded queue does not remove overload.

It postpones its consequences.

---

# 17. Queueing Delay

Total request latency can be thought of as:

```text
Total Latency
=
Queue Wait
+
Execution
+
Downstream Wait
+
Other Processing
```

Suppose:

```text
Task execution = 50 ms
Queue wait = 500 ms
```

Then even though the worker executes the task quickly:

```text
User latency ≈ 550+ ms
```

Therefore:

> A fast worker pool can still produce slow APIs if the queue is too deep.

---

# 18. Queueing vs Rejection

There is a fundamental trade-off.

### Large queue

```text
More tasks accepted
       ↓
Less rejection
       ↓
More waiting
       ↓
Higher latency
```

### Small queue

```text
Fewer tasks accepted
       ↓
More rejection
       ↓
Lower queueing delay
       ↓
Better overload visibility
```

Therefore:

```text
Rejection
```

is not necessarily bad.

It can be a deliberate overload-protection mechanism.

---

# 19. Backpressure

Backpressure means slowing down or limiting incoming work when the system cannot process it fast enough.

Example:

```text
Producer
   ↓
Executor
   ↓
Worker Capacity
```

If workers are saturated:

```text
Executor
   ↓
Backpressure
   ↓
Producer slows down
```

One simple implementation is:

```java
new ThreadPoolExecutor.CallerRunsPolicy()
```

---

# 20. CallerRunsPolicy as Backpressure

Suppose the pool is full:

```text
Workers = busy
Queue = full
```

Then:

```java
CallerRunsPolicy
```

causes the submitting thread to execute the task.

Conceptually:

```text
Request Thread
      │
      ▼
Executor
      │
      │ saturated
      ▼
CallerRunsPolicy
      │
      ▼
Request Thread executes task
```

The caller becomes slower.

Therefore task submission naturally slows down.

---

# 21. When CallerRunsPolicy Can Be Dangerous

Suppose the caller is an HTTP request thread.

Under overload:

```text
HTTP Request Thread
       ↓
Executes expensive task
       ↓
Request becomes slow
```

If the task is long-running, this can:

* increase request latency
* consume request threads
* amplify overload

Therefore `CallerRunsPolicy` should be used deliberately.

---

# 22. Rejection Policy Must Match Business Semantics

Different workloads need different policies.

### Critical task

Example:

```text
Payment settlement
```

Dropping the task may be unacceptable.

Possible strategy:

```text
Reject
→ persist for retry
→ durable queue
→ alert
```

### Disposable task

Example:

```text
Metrics refresh
```

Dropping may be acceptable.

### Freshness-sensitive task

Example:

```text
Periodic cache refresh
```

Dropping older work may be preferable to processing stale work.

The correct rejection strategy is therefore a **business decision**, not just a technical setting.

---

# 23. Thread Pool Size and Downstream Capacity

One of the most commonly missed factors is downstream capacity.

Suppose:

```text
Application thread pool = 500
```

but:

```text
Database connection pool = 50
```

Then:

```text
500 application threads
        ↓
50 DB connections
        ↓
450 threads waiting
```

This can produce:

* thread contention
* connection contention
* memory pressure
* increased latency

Therefore:

> Thread-pool capacity must be compatible with downstream resource capacity.

---

# 24. Database Example

Suppose:

```text
DB connection pool = 50
```

and each task requires a database connection.

A thread pool of:

```text
500
```

does not provide 500 concurrent database operations.

It can instead create:

```text
50 active DB operations
+
many waiting threads
```

This is usually a poor use of resources.

---

# 25. External API Example

Suppose a service calls an external API that supports only:

```text
100 concurrent requests
```

Creating:

```text
1000 HTTP worker threads
```

could overload the dependency.

The thread pool therefore acts as a concurrency limit for the dependency.

A better design might use:

```text
External API concurrency
        ↓
100
```

rather than blindly matching the local CPU count.

---

# 26. Concurrency Limits vs Thread Count

These are not always the same thing.

For example:

```text
Thread pool = 100
```

does not necessarily mean:

```text
100 concurrent database requests
```

because tasks might:

* perform CPU work
* wait for connection
* call multiple dependencies
* perform multiple stages

Sometimes an explicit concurrency limiter is more appropriate.

---

# 27. Separate Pools for Isolation

Suppose one service performs:

```text
Database work
External HTTP calls
CPU-heavy calculations
```

Using one pool:

```text
                  One Pool
                    │
          ┌─────────┼─────────┐
          ↓         ↓         ↓
         DB        HTTP      CPU
```

can create interference.

A slow HTTP dependency might consume all workers.

Better:

```text
                    Application
                        │
            ┌───────────┼───────────┐
            ↓           ↓           ↓
         DB Pool     HTTP Pool    CPU Pool
```

Now a slow dependency has less ability to affect unrelated work.

This is called **resource isolation**.

---

# 28. Pool Sizing for Mixed Workloads

Suppose a task performs:

```text
10 ms CPU
40 ms DB wait
20 ms HTTP wait
10 ms CPU
```

Total:

```text
80 ms
```

CPU:

```text
20 ms
```

Waiting:

```text
60 ms
```

Such a task may benefit from concurrency above the CPU count.

But if the database or HTTP service has a strict concurrency limit, that limit may dominate the pool size.

Therefore:

```text
Optimal pool size
=
min / balance of multiple constraints
```

not simply a CPU-based formula.

---

# 29. Little's Law

A very useful queueing relationship is:

```text
L = λ × W
```

Where:

```text
L = average number of items in the system

λ = arrival rate

W = average time spent in the system
```

Example:

```text
Arrival rate = 100 requests/sec
Average latency = 200 ms
```

Then:

```text
L = 100 × 0.2
  = 20
```

Approximately:

```text
20 requests
```

are concurrently in the system on average.

---

# 30. Applying Little's Law to Thread Pools

Suppose:

```text
Throughput = 200 tasks/sec
Average execution time = 50 ms
```

Then:

```text
Concurrency ≈ 200 × 0.05
            ≈ 10
```

This gives an estimate of the concurrency required to sustain that throughput at that service time.

However, real systems have:

* queueing
* variance
* downstream limits
* CPU scheduling
* retries
* burst traffic

So this should be used as a modeling tool, not an exact configuration rule.

---

# 31. Queue Capacity from Traffic Bursts

Suppose:

```text
Normal arrival rate = 100 tasks/sec
Processing rate = 100 tasks/sec
```

No queue should grow significantly under steady-state load.

Now suppose a short burst arrives:

```text
200 tasks/sec
```

If processing capacity remains:

```text
100 tasks/sec
```

the temporary excess must be:

```text
queued
or
rejected
```

Queue capacity can absorb short bursts.

But:

> A queue can absorb a burst; it cannot permanently compensate for insufficient processing capacity.

---

# 32. Stable vs Unstable Queue

Suppose:

```text
Arrival rate = 100/sec
Processing rate = 120/sec
```

The system can generally drain bursts.

But:

```text
Arrival rate = 150/sec
Processing rate = 100/sec
```

then:

```text
Queue growth ≈ 50 tasks/sec
```

If sustained:

```text
Queue → grows indefinitely
```

This is an unstable system unless work is shed or processing capacity changes.

---

# 33. Queue Capacity Is Not Throughput

A common misconception:

> "If I increase the queue size, I increase throughput."

Usually false.

Suppose:

```text
Arrival = 200/sec
Processing = 100/sec
```

Changing queue capacity from:

```text
100 → 10,000
```

does not change processing capacity.

It simply changes how long the system can absorb excess work before rejecting or exhausting resources.

---

# 34. Queue Capacity Is Primarily a Latency / Burst Parameter

Think of a queue as:

```text
Buffer
```

It can smooth:

```text
short-term traffic variation
```

but cannot fix:

```text
long-term capacity mismatch
```

Therefore:

```text
Queue
≠
Extra CPU
```

---

# 35. Choosing CorePoolSize

`corePoolSize` should represent the concurrency level you want to maintain under normal workload.

Consider:

```text
Expected throughput
+
Task latency
+
CPU
+
I/O wait
+
Downstream limits
```

Example:

```text
Expected load = 500 tasks/sec
Average service time = 20 ms
```

Little's Law suggests:

```text
Concurrency ≈ 500 × 0.020
            = 10
```

A starting point might therefore be around:

```text
10–15 workers
```

Then benchmark and tune.

---

# 36. Choosing MaximumPoolSize

`maximumPoolSize` should represent the maximum concurrency the system can safely tolerate.

It should consider:

```text
CPU
Memory
Downstream connections
Downstream rate limits
Latency targets
Queue capacity
```

For example:

```text
core = 20
max  = 50
```

could allow temporary additional concurrency without allowing unbounded worker creation.

---

# 37. Choosing Queue Capacity

A useful way to think about queue capacity is:

```text
How much temporary backlog
can the system safely tolerate?
```

If:

```text
Queue = 1000
Average task latency = 100 ms
```

and the system becomes saturated, 1000 queued tasks may represent substantial additional latency.

Therefore queue capacity should often be derived from:

```text
acceptable backlog
+
acceptable queue latency
+
memory budget
```

rather than an arbitrary large number.

---

# 38. Queue Size and Memory

Every queued task consumes memory.

If:

```text
Queue = 100,000
```

and each task captures:

```text
large request objects
```

the memory impact can become significant.

Conceptually:

```text
Queued Tasks
     ×
Memory per Task
     =
Queue Memory
```

Therefore bounded queues also provide memory protection.

---

# 39. Thread Count and Memory

Every platform thread requires memory for:

* stack
* thread metadata
* JVM structures
* OS resources

Therefore:

```text
More Threads
    ↓
More Memory
```

Large thread pools can create memory pressure even if CPU utilization is low.

---

# 40. Queue + Thread Count = Concurrency Budget

A useful production mental model is:

```text
Concurrency Budget
=
Active Workers
+
Queued Work
```

For example:

```text
Maximum workers = 50
Queue capacity  = 500
```

means the executor can hold roughly:

```text
50 active
+
500 waiting
```

tasks at a time, subject to the exact executor state and task-submission behavior.

---

# 41. Burst Handling

Suppose traffic normally looks like:

```text
100/sec
100/sec
100/sec
```

but occasionally:

```text
500/sec
```

A bounded queue can absorb the temporary difference.

```text
Normal:
Workers → process directly

Burst:
Workers → process
Queue   → absorbs excess

After burst:
Workers → drain queue
```

This is a good use of queues.

---

# 42. Sustained Overload

Suppose:

```text
Incoming = 500/sec
Processing = 100/sec
```

for a long period.

Then:

```text
Queue:
0
400
800
1200
1600
...
```

Eventually:

```text
memory pressure
+
latency explosion
+
rejection
+
failure
```

The correct solution is not simply:

```text
increase queue size
```

Instead consider:

* load shedding
* rate limiting
* backpressure
* scaling out
* increasing processing capacity
* reducing work
* improving downstream latency

---

# 43. Thread Pool Sizing Workflow

A practical sizing process:

```text
1. Identify workload
        ↓
2. Measure CPU vs wait time
        ↓
3. Determine throughput target
        ↓
4. Identify downstream limits
        ↓
5. Choose initial worker count
        ↓
6. Choose bounded queue
        ↓
7. Define rejection strategy
        ↓
8. Load test
        ↓
9. Observe metrics
        ↓
10. Tune
```

This is better than blindly copying a thread-pool formula.

---

# 44. Metrics to Monitor

At minimum:

```text
Active threads
Pool size
Core pool size
Maximum pool size
Queue depth
Task completion rate
Task rejection count
Task execution latency
Queue wait latency
CPU utilization
Memory utilization
```

Also monitor downstream dependencies:

```text
DB connection pool usage
HTTP connection pool usage
External API latency
Kafka lag
```

---

# 45. Important Derived Metrics

### Queue utilization

Conceptually:

```text
queue utilization =
current queue size / queue capacity
```

Example:

```text
queue size = 80
capacity = 100

utilization = 80%
```

Sustained high utilization is an overload signal.

---

### Worker utilization

Conceptually:

```text
active workers / pool size
```

Example:

```text
active = 18
pool = 20

utilization = 90%
```

---

# 46. Alerting

Potential alerts:

```text
Queue utilization > 80% for sustained period

Rejected tasks > threshold

Active workers near maximum

Task latency above SLA

Queue wait time increasing

Executor utilization saturated

Downstream connection pool saturated
```

A good production alert should detect:

```text
capacity exhaustion
```

before it becomes:

```text
application outage
```

---

# 47. Thread Pool Configuration Example

```java
int processors =
    Runtime.getRuntime().availableProcessors();

ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        processors,
        processors * 2,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(500),
        runnable -> {
            Thread thread =
                new Thread(runnable);

            thread.setName(
                "backend-worker-" +
                thread.getId()
            );

            return thread;
        },
        new ThreadPoolExecutor.CallerRunsPolicy()
    );
```

This is an example of explicit configuration.

The numbers should still be validated against actual workload characteristics.

---

# 48. CPU-Bound Configuration Example

For CPU-heavy tasks:

```java
int cpu =
    Runtime.getRuntime().availableProcessors();

ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        cpu,
        cpu,
        0,
        TimeUnit.MILLISECONDS,
        new ArrayBlockingQueue<>(100)
    );
```

Conceptually:

```text
CPU capacity
     ↓
Controlled worker count
     ↓
Bounded queue
     ↓
Explicit overload behavior
```

---

# 49. I/O-Bound Configuration Example

For I/O-heavy workloads, an initial configuration may use a higher concurrency level:

```java
int cpu =
    Runtime.getRuntime().availableProcessors();

int workers =
    cpu * 4;

ThreadPoolExecutor executor =
    new ThreadPoolExecutor(
        workers,
        workers,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(500)
    );
```

The multiplier `4` is **only an example starting point**.

Actual sizing should be determined from:

```text
CPU utilization
I/O wait
downstream capacity
latency
throughput
```

---

# 50. Separate Executor Example

Suppose a backend service has:

```text
CPU processing
Database calls
External HTTP calls
```

A possible design:

```java
ExecutorService cpuExecutor =
    Executors.newFixedThreadPool(cpuCount);

ExecutorService dbExecutor =
    new ThreadPoolExecutor(
        20,
        30,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(100)
    );

ExecutorService httpExecutor =
    new ThreadPoolExecutor(
        50,
        100,
        60,
        TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(200)
    );
```

This isolates resource usage.

The actual values depend on:

* database connection limits
* HTTP service limits
* CPU capacity
* observed workload

---

# 51. Don't Use Pool Size as a Rate Limiter

A thread pool controls concurrency.

It does not necessarily control:

```text
requests per second
```

For example:

```text
100 worker threads
```

could potentially generate a very high request rate if tasks complete quickly.

If you need:

```text
100 requests/sec
```

you may need a dedicated:

```text
Rate Limiter
```

rather than simply configuring:

```text
100 threads
```

Concurrency and rate are different concepts.

---

# 52. Concurrency vs Throughput

### Concurrency

Number of tasks being processed simultaneously.

```text
10 active tasks
```

### Throughput

Number of tasks completed per unit time.

```text
1000 tasks/sec
```

Increasing concurrency can increase throughput until a bottleneck is reached.

After that:

```text
More concurrency
      ↓
Contention
      ↓
Latency
      ↓
Potentially lower throughput
```

This is why systems often have a **throughput knee**.

---

# 53. Throughput vs Latency

Imagine:

```text
Threads    Throughput    Latency
10         500/sec       20 ms
20         900/sec       25 ms
40         1000/sec      40 ms
80         1000/sec      100 ms
160        950/sec       250 ms
```

Increasing threads from:

```text
40 → 80
```

does not improve throughput much but significantly increases latency.

Increasing further:

```text
80 → 160
```

actually reduces throughput.

Therefore:

> The goal is not maximum thread count. The goal is the best operating point for the system's latency and throughput requirements.

---

# 54. Queueing Delay and Tail Latency

Queues can be particularly harmful to:

```text
p95
p99
```

latency.

Suppose average execution time is:

```text
50 ms
```

but queue wait becomes:

```text
500 ms
```

Then:

```text
p99 latency
```

can become very large even if the actual task execution remains fast.

This is why production systems often monitor:

```text
queue wait time
```

separately from:

```text
task execution time
```

---

# 55. Tail Latency Amplification

If a request depends on multiple concurrent downstream calls:

```text
Request
 ├── Service A
 ├── Service B
 ├── Service C
 └── Service D
```

the overall request may be affected by the slowest dependency.

Thread pools can amplify this if slow downstream calls occupy workers for long periods.

Therefore:

```text
Timeouts
+
Concurrency limits
+
Bulkheads
+
Bounded queues
```

are important in production systems.

---

# 56. Bulkhead Pattern

A thread pool can act as a **bulkhead**.

Example:

```text
                    Application
                         │
          ┌──────────────┼──────────────┐
          ↓              ↓              ↓
       DB Pool        HTTP Pool       CPU Pool
          │              │              │
          ↓              ↓              ↓
       Database       External API     CPU
```

If the external API becomes slow:

```text
HTTP Pool
    ↓
Saturates
```

but:

```text
DB Pool
CPU Pool
```

can continue operating.

This prevents one resource from taking down the whole service.

---

# 57. Configuration Checklist

For every executor, answer:

```text
1. What type of work does it execute?

2. Is it CPU-bound, I/O-bound, or mixed?

3. What is the expected throughput?

4. What is the average task latency?

5. What is the p95/p99 task latency?

6. How much CPU does a task consume?

7. What downstream resources does it use?

8. What are the downstream concurrency limits?

9. What should happen during overload?

10. What queue capacity is acceptable?

11. What is the maximum safe worker count?

12. What is the rejection policy?

13. How is the executor monitored?

14. How does it shut down?

15. What happens when tasks fail?

16. What happens when tasks are cancelled?
```

---

# 58. Common Mistakes

## Mistake 1 — Using CPU count for every workload

```text
CPU count = 8
↓
Every pool = 8
```

This ignores I/O waiting and downstream constraints.

---

## Mistake 2 — Making the queue huge

```text
Queue = 1,000,000
```

does not create additional processing capacity.

It can instead produce enormous latency and memory pressure.

---

## Mistake 3 — Unlimited concurrency

More concurrent requests can overload:

* database
* external APIs
* memory
* CPU
* connection pools

---

## Mistake 4 — One pool for everything

This allows unrelated workloads to interfere.

---

## Mistake 5 — Ignoring queue latency

A task can have:

```text
execution = 20 ms
```

but:

```text
queue wait = 2 seconds
```

The user experiences approximately:

```text
2.02 seconds
```

not 20 ms.

---

## Mistake 6 — Using formulas without measurement

Formulas provide starting estimates.

Production sizing requires:

```text
Load testing
+
Monitoring
+
Profiling
+
Iteration
```

---

# 59. Interview Questions

## Basic

1. What factors determine thread-pool size?
2. CPU-bound vs I/O-bound thread pools?
3. Why shouldn't we always use one thread per CPU core?
4. What is queue capacity?
5. Why use a bounded queue?
6. What is backpressure?
7. What happens when a thread pool becomes saturated?
8. What is a rejection policy?
9. Why is an unbounded queue dangerous?
10. What is the difference between concurrency and throughput?

---

## Intermediate

11. How would you size a pool for CPU-bound tasks?
12. How would you size a pool for I/O-bound tasks?
13. Explain the `N × (1 + W/C)` formula.
14. What is Little's Law?
15. How can Little's Law help estimate concurrency?
16. How does queue size affect latency?
17. How does queue size affect memory?
18. Why can more threads reduce performance?
19. How do downstream services affect pool sizing?
20. Why use separate thread pools?

---

## SDE2

21. Design a thread pool for a high-throughput REST service.
22. How would you configure a pool for database-heavy workloads?
23. How would you configure a pool for external API calls?
24. How would you prevent a slow dependency from exhausting all workers?
25. How would you implement backpressure?
26. How would you choose between `AbortPolicy` and `CallerRunsPolicy`?
27. How would you determine queue capacity?
28. How would you identify thread-pool saturation?
29. How would you debug increasing queue latency?
30. How would you tune a pool using production metrics?

---

## SDE3

31. Design a concurrency architecture for a service with CPU, DB, and HTTP workloads.
32. How would you prevent executor starvation?
33. How would you design workload isolation?
34. How would you determine the optimal operating point between throughput and latency?
35. How would you handle sustained overload?
36. How would you design adaptive concurrency control?
37. How would you protect a database from excessive application concurrency?
38. How would you correlate thread-pool saturation with downstream latency?
39. How would you distinguish CPU saturation from I/O saturation?
40. When would you replace a traditional thread pool with virtual threads?

---

# 60. Practical Sizing Strategy

A good real-world process is:

```text
                Identify Workload
                       │
                       ▼
             CPU-bound / I/O-bound
                       │
                       ▼
                Measure Task Time
                 ┌─────┴─────┐
                 ↓           ↓
              CPU Time    Wait Time
                 │           │
                 └─────┬─────┘
                       ↓
             Estimate Concurrency
                       │
                       ▼
             Check Downstream Limits
                       │
                       ▼
              Choose Bounded Queue
                       │
                       ▼
              Choose Rejection Policy
                       │
                       ▼
                   Load Test
                       │
                       ▼
                  Measure:
             ┌─────────┼─────────┐
             ↓         ↓         ↓
          CPU       Latency   Throughput
             │         │         │
             └─────────┼─────────┘
                       ↓
                     Tune
```

---

# 61. The Most Important Mental Model

Don't think:

```text
Thread Pool
=
Number of Threads
```

Think:

```text
Thread Pool
=
Concurrency Budget
+
Queue Capacity
+
Admission Control
+
Backpressure
+
Resource Isolation
```

And:

```text
Optimal Configuration
=
Workload
+
CPU
+
I/O
+
Memory
+
Downstream Capacity
+
Latency Target
+
Traffic Pattern
```

---

# 62. Final Takeaways

### CPU-bound

Start around:

```text
CPU capacity
```

and benchmark.

### I/O-bound

Potentially use more concurrency because workers spend time waiting.

A useful initial approximation:

```text
Threads ≈ CPUs × (1 + Wait / Compute)
```

but validate experimentally.

### Queue

Prefer a bounded queue when you need:

```text
predictable memory
+
explicit overload behavior
+
backpressure
```

### Maximum Pool Size

Represents the maximum concurrency the application is willing to allocate to that workload.

### Rejection

Is not automatically a failure.

It can be intentional overload protection.

### Downstream Dependencies

Always consider:

```text
DB connections
HTTP connection limits
Rate limits
External service capacity
```

### Monitoring

Track:

```text
Pool size
Active workers
Queue depth
Queue wait time
Task execution time
Rejected tasks
CPU
Memory
Downstream latency
```

### Most Important Principle

```text
More Threads
     ≠
More Throughput
```

The goal is:

```text
              Maximum Useful Throughput
                         │
                         │
                         ▼
              Acceptable Latency
                         │
                         │
                         ▼
              Safe Resource Usage
```

A well-designed executor should **protect the system under both normal load and overload**, not merely execute as many tasks as possible.

---

## Next Topic

```text
07-Executor-Framework/
06-ScheduledExecutor-and-CompletionService.md
```

This will cover `ScheduledExecutorService`, delayed execution, periodic scheduling, `scheduleAtFixedRate()` vs `scheduleWithFixedDelay()`, `CompletionService`, `ExecutorCompletionService`, and why CompletionService can solve the **multiple-Future / result-arrival-order** problem.

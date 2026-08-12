# Fan-Out, Fan-In and Pipeline

> **Fan-Out, Fan-In, and Pipeline** are concurrency design patterns used to divide work, execute independent operations concurrently, and combine or progressively transform results.

These patterns are especially important in backend systems, asynchronous programming, event-driven architectures, parallel processing, and high-throughput systems.

They are closely related, but solve different problems:

```text
Fan-Out
    ↓
Split work / increase parallelism

Fan-In
    ↓
Combine concurrent results

Pipeline
    ↓
Process data through multiple stages
```

---

# 1. Overview

A useful mental model is:

```text
                  Input
                    │
                    ↓
                 FAN-OUT
             ┌──────┼──────┐
             ↓      ↓      ↓
          Task A  Task B  Task C
             │      │      │
             └──────┼──────┘
                    ↓
                 FAN-IN
                    │
                    ↓
                  Output
```

A pipeline is different:

```text
Input
  ↓
Stage 1
  ↓
Stage 2
  ↓
Stage 3
  ↓
Output
```

They can also be combined:

```text
                 Request
                    │
                 FAN-OUT
          ┌─────────┼─────────┐
          ↓         ↓         ↓
       Service A Service B Service C
          │         │         │
          └─────────┼─────────┘
                    ↓
                 FAN-IN
                    │
                    ↓
              Transformation
                    │
                    ↓
                 Response
```

---

# 2. What Is Fan-Out?

**Fan-out** means taking one unit of work and dividing it into multiple independent tasks that can execute concurrently.

Example:

```text
Request
   │
   ↓
 ┌─┴───────────────┐
 ↓       ↓         ↓
User   Orders    Rewards
```

Instead of:

```text
Request
   ↓
Get User
   ↓
Get Orders
   ↓
Get Rewards
```

we can execute independent operations concurrently.

---

# 3. Why Use Fan-Out?

Suppose three independent services have these latencies:

```text
User Service      = 100 ms
Order Service     = 200 ms
Reward Service    = 150 ms
```

Sequential execution:

```text
100 + 200 + 150
= 450 ms
```

Parallel execution ideally approaches:

```text
max(100, 200, 150)
= 200 ms
```

Ignoring network, scheduling, and coordination overhead.

This is the main benefit of fan-out:

> **Convert independent sequential work into concurrent work.**

---

# 4. Basic Fan-Out Example

Using `CompletableFuture`:

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(
                () -> userService.getUser(userId)
        );

CompletableFuture<List<Order>> ordersFuture =
        CompletableFuture.supplyAsync(
                () -> orderService.getOrders(userId)
        );

CompletableFuture<Rewards> rewardsFuture =
        CompletableFuture.supplyAsync(
                () -> rewardService.getRewards(userId)
        );
```

The three operations can execute concurrently.

Conceptually:

```text
                  Request
                     │
          ┌──────────┼──────────┐
          ↓          ↓          ↓
       UserTask   OrderTask  RewardTask
          │          │          │
          ↓          ↓          ↓
       Result A   Result B   Result C
```

---

# 5. What Is Fan-In?

**Fan-in** means collecting or combining results from multiple concurrent tasks into a single result.

```text
Task A ──┐
Task B ──┼──→ FAN-IN → Result
Task C ──┘
```

For example:

```text
User
Orders
Rewards
   ↓
Combine
   ↓
DashboardResponse
```

Fan-in usually occurs after fan-out.

---

# 6. Fan-Out + Fan-In

The most common pattern is:

```text
                 Request
                    │
                    ↓
                 Fan-Out
          ┌─────────┼─────────┐
          ↓         ↓         ↓
        Task A    Task B    Task C
          │         │         │
          ↓         ↓         ↓
       Result A  Result B  Result C
          └─────────┼─────────┘
                    ↓
                 Fan-In
                    │
                    ↓
                Final Result
```

This is one of the most common patterns in backend services.

---

# 7. Fan-In with `CompletableFuture.allOf()`

Example:

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(
                () -> userService.getUser(userId)
        );

CompletableFuture<List<Order>> ordersFuture =
        CompletableFuture.supplyAsync(
                () -> orderService.getOrders(userId)
        );

CompletableFuture<Rewards> rewardsFuture =
        CompletableFuture.supplyAsync(
                () -> rewardService.getRewards(userId)
        );

CompletableFuture.allOf(
        userFuture,
        ordersFuture,
        rewardsFuture
).join();
```

After all tasks complete:

```java
User user = userFuture.join();
List<Order> orders = ordersFuture.join();
Rewards rewards = rewardsFuture.join();
```

Then combine:

```java
DashboardResponse response =
        new DashboardResponse(
                user,
                orders,
                rewards
        );
```

---

# 8. Fan-Out Does Not Always Mean Parallelism

Fan-out creates multiple tasks.

Whether they actually execute in parallel depends on:

```text
Executor
CPU
Available threads
Blocking behavior
Task dependencies
Resource limits
```

For example:

```text
Fan-Out
   ↓
10,000 tasks
   ↓
4 worker threads
```

Only a limited number execute simultaneously.

Therefore:

```text
Fan-Out
    ≠
Unlimited Parallelism
```

---

# 9. Fan-Out and Thread Pools

A common implementation is:

```text
Request
   ↓
Fan-Out
   ↓
Executor
   ↓
Worker Threads
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);
```

Tasks:

```java
Future<User> user =
        executor.submit(
                () -> userService.getUser(id)
        );

Future<List<Order>> orders =
        executor.submit(
                () -> orderService.getOrders(id)
        );
```

The executor controls actual concurrency.

---

# 10. Fan-Out with Virtual Threads

Virtual threads make fan-out particularly attractive for blocking I/O.

Example:

```java
try (ExecutorService executor =
        Executors.newVirtualThreadPerTaskExecutor()) {

    Future<User> user =
            executor.submit(
                    () -> userService.getUser(id)
            );

    Future<List<Order>> orders =
            executor.submit(
                    () -> orderService.getOrders(id)
            );

    Future<Rewards> rewards =
            executor.submit(
                    () -> rewardService.getRewards(id)
            );
}
```

Conceptually:

```text
Request
  │
  ├── Virtual Thread → User Service
  ├── Virtual Thread → Order Service
  └── Virtual Thread → Reward Service
```

This can provide a simple programming model for concurrent blocking operations.

---

# 11. What Is a Pipeline?

A **pipeline** divides processing into sequential stages.

```text
Input
  ↓
Stage 1
  ↓
Stage 2
  ↓
Stage 3
  ↓
Output
```

Each stage performs a specific transformation or processing step.

Example:

```text
Raw Event
   ↓
Validate
   ↓
Transform
   ↓
Enrich
   ↓
Persist
```

---

# 12. Why Use Pipelines?

Pipelines provide:

* Separation of responsibilities
* Modularity
* Independent scaling
* Easier testing
* Potential parallelism
* Better throughput
* Clear processing stages

Instead of one large function:

```java
processEverything();
```

you can define:

```text
Validate
Transform
Enrich
Persist
```

as independent stages.

---

# 13. Simple Pipeline Example

```java
public Result process(Request request) {

    ValidatedRequest validated =
            validate(request);

    EnrichedRequest enriched =
            enrich(validated);

    TransformedRequest transformed =
            transform(enriched);

    return persist(transformed);
}
```

Conceptually:

```text
Request
  ↓
Validate
  ↓
Enrich
  ↓
Transform
  ↓
Persist
```

This is a sequential pipeline.

---

# 14. Concurrent Pipeline

A pipeline can also process multiple items concurrently.

Suppose:

```text
Stage 1 → Stage 2 → Stage 3
```

and multiple items arrive:

```text
Item 1 → S1 → S2 → S3
Item 2 → S1 → S2 → S3
Item 3 → S1 → S2 → S3
```

The stages can overlap:

```text
Time →

Item 1: S1 ── S2 ── S3
Item 2:      S1 ── S2 ── S3
Item 3:           S1 ── S2 ── S3
```

This is pipeline parallelism.

---

# 15. Pipeline Parallelism

Without pipelining:

```text
Item 1:
S1 → S2 → S3

Item 2:
         S1 → S2 → S3

Item 3:
                  S1 → S2 → S3
```

With pipelining:

```text
Time →

Item 1: S1 → S2 → S3
Item 2:      S1 → S2 → S3
Item 3:           S1 → S2 → S3
Item 4:                S1 → S2 → S3
```

Different stages work on different items simultaneously.

---

# 16. Pipeline Using Queues

A classic concurrent pipeline uses a queue between stages.

```text
Producer
   ↓
Queue 1
   ↓
Stage 1
   ↓
Queue 2
   ↓
Stage 2
   ↓
Queue 3
   ↓
Stage 3
```

Example:

```text
┌────────┐    ┌────────┐    ┌────────┐
│ Stage 1│ →  │ Stage 2│ →  │ Stage 3│
└────────┘    └────────┘    └────────┘
     │             │             │
  Queue 1       Queue 2       Queue 3
```

This is a powerful pattern for high-throughput systems.

---

# 17. Pipeline with `BlockingQueue`

Example:

```java
BlockingQueue<Request> input =
        new ArrayBlockingQueue<>(1000);

BlockingQueue<ValidatedRequest> validated =
        new ArrayBlockingQueue<>(1000);

BlockingQueue<EnrichedRequest> enriched =
        new ArrayBlockingQueue<>(1000);
```

Stage 1:

```java
while (!Thread.currentThread().isInterrupted()) {

    Request request = input.take();

    ValidatedRequest result =
            validate(request);

    validated.put(result);
}
```

Stage 2:

```java
while (!Thread.currentThread().isInterrupted()) {

    ValidatedRequest request =
            validated.take();

    EnrichedRequest result =
            enrich(request);

    enriched.put(result);
}
```

Stage 3:

```java
while (!Thread.currentThread().isInterrupted()) {

    EnrichedRequest request =
            enriched.take();

    persist(request);
}
```

Now each stage can have independent workers.

---

# 18. Pipeline Stage Parallelism

Suppose:

```text
Stage 1 → Stage 2 → Stage 3
```

Stage 2 is slow.

You could scale:

```text
Stage 1 → 2 workers
Stage 2 → 10 workers
Stage 3 → 3 workers
```

Conceptually:

```text
             Stage 1
          ┌─────┴─────┐
          ↓           ↓
        Worker      Worker
          │           │
          └─────┬─────┘
                ↓
              Queue
                ↓
      ┌─────────┼─────────┐
      ↓    ↓    ↓    ↓    ↓
     W1   W2   W3   W4   W5
             Stage 2
                ↓
              Queue
                ↓
          Stage 3
```

This allows resources to be allocated according to workload.

---

# 19. Pipeline Bottleneck

Every pipeline has a bottleneck.

Suppose:

```text
Stage 1 = 1000 items/sec
Stage 2 = 200 items/sec
Stage 3 = 1000 items/sec
```

Overall throughput is approximately:

```text
200 items/sec
```

because Stage 2 is the bottleneck.

```text
Stage 1
1000/s
   ↓
Queue ↑↑↑
   ↓
Stage 2
200/s
   ↓
Queue
   ↓
Stage 3
1000/s
```

The queue before Stage 2 will grow.

---

# 20. Bottleneck Optimization

Possible solutions:

```text
Identify slow stage
      ↓
Profile
      ↓
Optimize processing
      ↓
Increase workers
      ↓
Partition workload
      ↓
Batch operations
      ↓
Improve downstream dependency
```

But increasing workers only helps if the stage is parallelizable and the downstream resources can handle the additional load.

---

# 21. Fan-Out vs Pipeline

These patterns solve different problems.

| Aspect       | Fan-Out                      | Pipeline                       |
| ------------ | ---------------------------- | ------------------------------ |
| Main goal    | Parallelize independent work | Break processing into stages   |
| Structure    | One → Many                   | Stage → Stage                  |
| Dependencies | Usually independent tasks    | Sequential stage dependencies  |
| Typical use  | Aggregating services         | Data processing                |
| Scaling      | Task-level                   | Stage-level                    |
| Example      | User + Orders + Rewards      | Validate → Transform → Persist |

---

# 22. Fan-In vs Pipeline

Fan-in:

```text
A ──┐
B ──┼──→ Combine
C ──┘
```

Pipeline:

```text
A → B → C → D
```

Fan-in combines parallel branches.

Pipeline transforms work through stages.

---

# 23. Combining All Three

Real systems often combine all patterns.

Example:

```text
                     Request
                        │
                     Fan-Out
             ┌──────────┼──────────┐
             ↓          ↓          ↓
          Service A  Service B  Service C
             │          │          │
             └──────────┼──────────┘
                        ↓
                     Fan-In
                        │
                        ↓
                    Pipeline
                        │
                ┌───────┼───────┐
                ↓       ↓       ↓
             Validate Transform Persist
```

This is common in complex backend systems.

---

# 24. Fan-Out/Fan-In Example — API Aggregator

Suppose a dashboard needs:

```text
User Profile
Order History
Wallet Balance
Reward Points
Notifications
```

Sequential:

```text
Profile
   ↓
Orders
   ↓
Wallet
   ↓
Rewards
   ↓
Notifications
```

If each takes:

```text
100 ms
200 ms
100 ms
150 ms
100 ms
```

Total:

```text
650 ms
```

Fan-out:

```text
                Request
                   │
      ┌────────────┼────────────┐
      ↓            ↓            ↓
   Profile       Orders       Wallet
      ↓            ↓            ↓
   Rewards    Notifications
      │            │
      └────────────┼────────────┘
                   ↓
                 Fan-In
                   ↓
               Dashboard
```

Ideal latency approaches:

```text
max(100, 200, 100, 150, 100)
= 200 ms
```

plus coordination overhead.

---

# 25. Dependency-Aware Fan-Out

Not every operation can run immediately.

Suppose:

```text
Get User
   ↓
Get User's Orders
```

Orders depend on User.

But:

```text
Get Rewards
```

does not.

Then:

```text
                 Request
                    │
             ┌──────┴──────┐
             ↓             ↓
         Get User       Get Rewards
             │             │
             ↓             │
         Get Orders        │
             │             │
             └──────┬──────┘
                    ↓
                  Fan-In
```

This is better than blindly executing everything concurrently.

---

# 26. Critical Path

For concurrent workflows, latency is determined by the **critical path**.

Example:

```text
A = 100ms
B = 200ms
C = 150ms
```

If all are independent:

```text
Critical path = 200ms
```

But:

```text
A
↓
B
↓
C
```

gives:

```text
Critical path = 450ms
```

Therefore:

> Good concurrency design attempts to shorten the critical path without violating dependencies.

---

# 27. Fan-Out Failure Handling

Suppose:

```text
Task A → success
Task B → success
Task C → failure
```

The system must decide:

```text
Fail entire request?
Return partial result?
Retry C?
Use fallback?
Ignore C?
```

This is a business decision as much as a technical one.

---

# 28. Fail-Fast vs Best-Effort Fan-In

## Fail-Fast

```text
A ✓
B ✓
C ✗
 ↓
Entire operation fails
```

Useful when every result is mandatory.

---

## Best-Effort

```text
A ✓
B ✓
C ✗
 ↓
Return A + B
```

Useful when some data is optional.

For example:

```text
User Profile → mandatory
Wallet → mandatory
Recommendations → optional
```

The dashboard may still be returned if recommendations fail.

---

# 29. Timeouts in Fan-Out

Without timeouts:

```text
Request
  ↓
Fan-Out
  ↓
Service A → 100ms
Service B → 200ms
Service C → hangs forever
```

Fan-in waits indefinitely.

Therefore:

```text
Fan-Out
   ↓
Per-task timeout
   ↓
Fan-In
```

is usually important.

---

# 30. Hedged Requests

For latency-sensitive systems, a request may sometimes be sent to multiple equivalent replicas.

```text
Request
   │
   ├── Replica A
   ├── Replica B
   └── Replica C
```

Return the fastest successful response.

This is another form of fan-out, but it should be used carefully because it increases load.

---

# 31. Fan-Out and Resource Explosion

A dangerous pattern:

```text
1 request
   ↓
100 downstream calls
```

Now:

```text
10,000 requests
   ↓
1,000,000 downstream calls
```

This is the **fan-out amplification problem**.

It can overload downstream services.

Therefore, fan-out must consider:

```text
Concurrency limit
Rate limit
Connection pool
Timeout
Circuit breaker
Bulkhead
```

---

# 32. Bulkhead Pattern

A useful protection mechanism is to isolate resources.

Example:

```text
Service
 ├── User Calls → Pool A
 ├── Payment Calls → Pool B
 └── Recommendation Calls → Pool C
```

If recommendation service becomes slow:

```text
Recommendation Pool
       ↓
Saturated
```

it should not consume every worker needed for payments.

This is especially important in fan-out systems.

---

# 33. Fan-Out with `CompletableFuture`

A more complete example:

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(
                () -> userService.getUser(id),
                executor
        );

CompletableFuture<List<Order>> orderFuture =
        CompletableFuture.supplyAsync(
                () -> orderService.getOrders(id),
                executor
        );

CompletableFuture<Rewards> rewardFuture =
        CompletableFuture.supplyAsync(
                () -> rewardService.getRewards(id),
                executor
        );

CompletableFuture<Dashboard> dashboardFuture =
        CompletableFuture.allOf(
                userFuture,
                orderFuture,
                rewardFuture
        ).thenApply(ignored ->
                new Dashboard(
                        userFuture.join(),
                        orderFuture.join(),
                        rewardFuture.join()
                )
        );
```

Important:

> Use an explicitly configured executor when you need predictable concurrency characteristics rather than blindly relying on a default executor.

---

# 34. Fan-In with `thenCombine()`

For combining two independent results:

```java
CompletableFuture<ResultA> a =
        CompletableFuture.supplyAsync(this::taskA);

CompletableFuture<ResultB> b =
        CompletableFuture.supplyAsync(this::taskB);

CompletableFuture<CombinedResult> combined =
        a.thenCombine(
                b,
                CombinedResult::new
        );
```

Conceptually:

```text
A ──┐
    ├──→ Combine
B ──┘
```

---

# 35. `allOf()` vs `thenCombine()`

### `thenCombine()`

Good when explicitly combining two futures:

```text
A + B → C
```

### `allOf()`

Good when waiting for many independent futures:

```text
A
B
C
D
 ↓
All complete
```

Important:

`CompletableFuture.allOf()` returns:

```java
CompletableFuture<Void>
```

It does not directly return a list of results.

You still need to retrieve the individual results.

---

# 36. Pipeline with `CompletableFuture`

A simple asynchronous pipeline:

```java
CompletableFuture
        .supplyAsync(() -> loadRequest())
        .thenApply(this::validate)
        .thenApply(this::transform)
        .thenCompose(this::persistAsync)
        .thenApply(this::buildResponse);
```

Conceptually:

```text
Load
 ↓
Validate
 ↓
Transform
 ↓
Persist
 ↓
Response
```

This is a sequential logical pipeline implemented asynchronously.

---

# 37. Pipeline vs `CompletableFuture` Composition

A pipeline can be:

```text
Synchronous
Asynchronous
Thread-based
Queue-based
Event-driven
Distributed
```

`CompletableFuture` is only one implementation mechanism.

The design pattern is the processing structure:

```text
Stage A → Stage B → Stage C
```

---

# 38. Distributed Pipeline

A production event-driven pipeline might look like:

```text
                    Kafka
                      │
                      ↓
               Validation Service
                      │
                      ↓
                  Kafka Topic
                      │
                      ↓
               Enrichment Service
                      │
                      ↓
                  Kafka Topic
                      │
                      ↓
                Payment Service
                      │
                      ↓
                   Database
```

Each stage can scale independently.

---

# 39. Pipeline and Backpressure

Each queue provides a boundary:

```text
Stage A
   ↓
Queue A
   ↓
Stage B
   ↓
Queue B
   ↓
Stage C
```

If Stage B slows:

```text
Queue A
   ↑
Growing
```

Backpressure can then propagate toward Stage A.

This prevents the entire system from processing unlimited work.

---

# 40. Pipeline and Ordering

Ordering may be required:

```text
Event 1
Event 2
Event 3
```

If events affect the same entity:

```text
Account A:
Deposit
Withdraw
Freeze
```

processing them out of order can be incorrect.

Therefore, pipeline designs must explicitly define:

```text
Global ordering?
Per-key ordering?
No ordering?
```

Per-key ordering is often a practical compromise.

---

# 41. Pipeline and Idempotency

Because stages can retry:

```text
Stage 1
   ↓
Stage 2
   ↓
Failure
   ↓
Retry
```

Stage 2 may see the same input multiple times.

Therefore, stages should often be:

```text
Idempotent
```

or have a carefully designed deduplication mechanism.

---

# 42. Common Mistakes

## Mistake 1 — Parallelizing Dependent Work

Bad:

```text
A ──┐
B ──┼── parallel
```

when:

```text
B depends on A
```

Dependencies must be respected.

---

## Mistake 2 — Unbounded Fan-Out

One request creating hundreds or thousands of downstream operations can amplify load.

---

## Mistake 3 — No Timeout

One hanging dependency can hold the entire fan-in operation open.

---

## Mistake 4 — No Failure Strategy

Always decide:

```text
What happens when one branch fails?
```

---

## Mistake 5 — Unlimited Pipeline Workers

More workers can overload:

```text
Database
External API
CPU
Memory
Network
```

---

## Mistake 6 — Ignoring the Bottleneck

A pipeline's throughput is limited by its slowest effective stage.

---

## Mistake 7 — Assuming Parallelism Is Free

Parallelism introduces:

```text
Scheduling
Coordination
Memory
Network
Contention
Failure handling
```

overhead.

---

# 43. Design Checklist

When designing Fan-Out/Fan-In:

```text
1. Which operations are independent?

2. Which operations have dependencies?

3. What is the critical path?

4. What is the maximum fan-out?

5. Can downstream systems handle the concurrency?

6. Is there a concurrency limit?

7. Is there a timeout per branch?

8. What happens if one branch fails?

9. Is partial success allowed?

10. Are results combined safely?

11. Are operations idempotent?

12. What happens during retries?

13. Is ordering required?

14. Is cancellation propagated?
```

When designing a Pipeline:

```text
1. What are the processing stages?

2. What is the responsibility of each stage?

3. Can stages run independently?

4. What is the bottleneck?

5. How many workers should each stage have?

6. What is the queue capacity?

7. How is backpressure handled?

8. What happens when a stage fails?

9. Are messages durable?

10. Is ordering required?

11. Are stages idempotent?

12. How does shutdown work?

13. How is each stage monitored?
```

---

# 44. Performance Model

For Fan-Out/Fan-In:

```text
Sequential latency:

T = T1 + T2 + T3 + ... + Tn
```

For independent parallel tasks:

```text
T ≈ max(T1, T2, T3, ..., Tn)
  + coordination overhead
```

For a pipeline:

```text
Throughput ≈ throughput of bottleneck stage
```

After sufficient pipeline warm-up, latency and throughput should be considered separately.

---

# 45. Real-World Example — Payment Platform

Consider a payment API:

```text
                Payment Request
                       │
                    Fan-Out
           ┌───────────┼───────────┐
           ↓           ↓           ↓
       Fraud Check  User Check  Limit Check
           │           │           │
           └───────────┼───────────┘
                       ↓
                    Fan-In
                       │
                       ↓
                Payment Decision
                       │
                       ↓
                    Pipeline
                       │
            ┌──────────┼──────────┐
            ↓          ↓          ↓
         Persist    Publish     Notify
```

Potential concurrency controls:

```text
Fraud Service → timeout
User Service → timeout
Limit Service → timeout

Payment DB → connection pool

Kafka → producer limits

Notification → asynchronous processing
```

This combines:

```text
Fan-Out
+
Fan-In
+
Pipeline
+
Backpressure
+
Timeouts
+
Idempotency
```

---

# 46. Interview Questions

## Basic

### Q1. What is fan-out?

Splitting one operation into multiple independent concurrent operations.

### Q2. What is fan-in?

Combining results from multiple concurrent operations.

### Q3. What is a pipeline?

A sequence of processing stages where output from one stage becomes input to the next.

---

## Intermediate

### Q4. Why use fan-out/fan-in?

To execute independent operations concurrently and reduce the critical-path latency.

### Q5. What determines the latency of parallel fan-out?

Approximately the slowest branch plus coordination overhead.

### Q6. What is pipeline parallelism?

Different pipeline stages process different items concurrently.

---

## SDE2

### Q7. What happens if one fan-out operation fails?

Depends on business requirements:

```text
Fail fast
Retry
Fallback
Return partial result
Ignore optional branch
```

### Q8. How would you prevent fan-out from overwhelming downstream services?

Use:

```text
Concurrency limits
Rate limiting
Bulkheads
Timeouts
Circuit breakers
Connection pools
Backpressure
```

### Q9. How do you identify a pipeline bottleneck?

Measure:

```text
Stage latency
Stage throughput
Queue depth
Queue wait time
CPU
I/O
Downstream latency
```

---

## SDE3

### Q10. How would you design an API aggregator with 20 downstream services?

Start with dependency analysis:

```text
Independent calls
      ↓
Fan-Out
      ↓
Concurrency limits
      ↓
Per-call timeouts
      ↓
Failure policies
      ↓
Fan-In
      ↓
Response
```

Then consider:

```text
Critical path
Bulkheads
Circuit breakers
Caching
Retries
Rate limits
Observability
```

### Q11. What is fan-out amplification?

One incoming request generates many downstream requests.

For example:

```text
10,000 incoming requests
×
20 downstream calls
=
200,000 downstream calls
```

This can overload dependencies.

### Q12. How do you preserve ordering in a concurrent pipeline?

Usually partition work by a key whose events must remain ordered:

```text
Account A → Partition A
Account B → Partition B
```

Then process each partition sequentially while processing partitions concurrently.

### Q13. How would you scale a pipeline?

Scale individual stages according to their bottlenecks:

```text
Stage 1 → 2 workers
Stage 2 → 10 workers
Stage 3 → 3 workers
```

while ensuring downstream dependencies can handle the resulting load.

---

# 47. Key Takeaways

```text
1. Fan-Out splits independent work into multiple tasks.

2. Fan-In combines the results of parallel tasks.

3. Fan-Out/Fan-In is useful for reducing critical-path latency.

4. Fan-Out does not automatically mean unlimited parallelism.

5. A pipeline divides processing into distinct stages.

6. Pipeline stages can process different items concurrently.

7. The slowest effective pipeline stage usually determines throughput.

8. Queues between stages provide buffering and backpressure boundaries.

9. Fan-Out must be bounded to avoid downstream overload.

10. Per-branch timeouts are important for fan-out systems.

11. Failure handling must be explicitly designed.

12. Partial success may be appropriate for some fan-in operations.

13. Ordering requirements can limit parallelism.

14. Idempotency is important when stages or branches can be retried.

15. Fan-out amplification can dramatically increase downstream traffic.

16. Bulkheads help isolate independent downstream dependencies.

17. Resource limits remain important even with virtual threads.

18. CompletableFuture is one implementation mechanism, not the pattern itself.

19. Fan-Out, Fan-In, and Pipeline can be combined into larger concurrency architectures.

20. Good concurrency design reduces the critical path while respecting dependencies and resource constraints.
```

---

# 48. Mental Model

```text
                       INPUT
                         │
                         ↓
                      FAN-OUT
               ┌─────────┼─────────┐
               ↓         ↓         ↓
             Task A    Task B    Task C
               │         │         │
               ↓         ↓         ↓
             Result A  Result B  Result C
               └─────────┼─────────┘
                         ↓
                      FAN-IN
                         │
                         ↓
                      Stage 1
                         │
                         ↓
                       Queue
                         │
                         ↓
                      Stage 2
                         │
                         ↓
                       Queue
                         │
                         ↓
                      Stage 3
                         │
                         ↓
                       OUTPUT
```

The deeper production model is:

```text
                        REQUEST
                           │
                        FAN-OUT
                           │
              ┌────────────┼────────────┐
              ↓            ↓            ↓
           Service A    Service B    Service C
              │            │            │
          Timeout       Timeout       Timeout
              │            │            │
              └────────────┼────────────┘
                           ↓
                        FAN-IN
                           │
                    Failure Policy
                           │
                           ↓
                       PIPELINE
                           │
                  ┌────────┼────────┐
                  ↓        ↓        ↓
                Stage A  Stage B  Stage C
                  │        │        │
                Queue    Queue    Queue
                  │        │        │
                  └────────┼────────┘
                           ↓
                         OUTPUT
```

> **The core idea is to parallelize what is independent, preserve ordering where it matters, isolate failures, and control concurrency so that increased parallelism improves throughput instead of overwhelming the system.**

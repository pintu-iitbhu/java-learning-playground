# Async Programming Patterns

## 1. Overview

Asynchronous programming is not just about using `CompletableFuture`.

The real value comes from using asynchronous operations to build **predictable, scalable, and resilient workflows**.

In backend systems, asynchronous operations commonly appear in patterns such as:

```text
Sequential Pipeline
Fan-Out / Fan-In
Parallel Service Calls
Async Aggregation
Primary / Fallback
Race / First Response
Timeout + Fallback
Retry + Backoff
Async Batch Processing
Bounded Concurrency
Rate-Limited Execution
Async Pipeline
Error Boundary
Cancellation Propagation
```

These patterns are especially important when building:

* Microservices
* API aggregators
* Payment systems
* Distributed workflows
* Notification systems
* Data-processing pipelines
* High-throughput backend services

The key principle is:

> Asynchronous programming should be used to model concurrency explicitly while controlling resource usage, latency, failure, and cancellation.

---

# 2. Async Programming Mental Model

A synchronous workflow often looks like:

```text
Request
   ↓
Call A
   ↓
Call B
   ↓
Call C
   ↓
Response
```

An asynchronous workflow can look like:

```text
Request
   ↓
Start A
   ↓
Start B
   ↓
Start C
   ↓
Wait / compose
   ↓
Response
```

The important difference is that independent operations do not necessarily need to wait for one another.

---

# 3. Pattern 1 — Sequential Async Pipeline

Use a sequential pipeline when each operation depends on the result of the previous operation.

Example:

```text
Request
   ↓
Authenticate
   ↓
Load User
   ↓
Load Account
   ↓
Validate
   ↓
Process
```

Using `CompletableFuture`:

```java
CompletableFuture<Response> response =
        authenticateAsync(request)
                .thenCompose(this::loadUserAsync)
                .thenCompose(this::loadAccountAsync)
                .thenCompose(this::validateAsync)
                .thenCompose(this::processAsync);
```

Each stage starts after the previous stage produces its result.

---

# 4. Why `thenCompose()` Fits Sequential Pipelines

Each operation returns another asynchronous result:

```java
CompletableFuture<User>
CompletableFuture<Account>
CompletableFuture<ValidationResult>
CompletableFuture<Response>
```

Therefore:

```java
thenCompose()
```

is the natural composition mechanism.

Conceptually:

```text
Future<A>
   ↓
A → Future<B>
   ↓
Future<B>
   ↓
B → Future<C>
   ↓
Future<C>
```

The nested future is flattened at every stage.

---

# 5. Sequential Pipeline Example

```java
CompletableFuture<PaymentResult> payment =
        validateRequestAsync(request)
                .thenCompose(this::loadCustomerAsync)
                .thenCompose(this::loadWalletAsync)
                .thenCompose(this::validateBalanceAsync)
                .thenCompose(this::processPaymentAsync);
```

Flow:

```text
Validate Request
       ↓
Customer
       ↓
Wallet
       ↓
Balance Validation
       ↓
Payment
       ↓
Result
```

This is useful when every step depends on the previous one.

---

# 6. Pattern 2 — Fan-Out / Fan-In

Fan-out/fan-in is one of the most important asynchronous backend patterns.

```text
                 ┌── Service A
                 │
Request ─────────┼── Service B
                 │
                 └── Service C
                         ↓
                      Fan-In
                         ↓
                      Response
```

The system starts multiple independent operations and later combines their results.

---

# 7. Why Fan-Out / Fan-In?

Suppose an API response requires:

```text
User
Orders
Recommendations
```

If these operations are independent:

```text
Sequential:

User → Orders → Recommendations
```

latency approximately becomes:

```text
T = Tuser + Torders + Trecommendations
```

Instead:

```text
User      ────────┐
Orders    ────────┼── Fan-In
Recommendations ──┘
```

latency can approach:

```text
T ≈ max(Tuser, Torders, Trecommendations)
```

assuming sufficient resources.

---

# 8. Fan-Out Example

```java
CompletableFuture<User> userFuture =
        getUserAsync(userId);

CompletableFuture<List<Order>> ordersFuture =
        getOrdersAsync(userId);

CompletableFuture<List<Recommendation>> recommendationsFuture =
        getRecommendationsAsync(userId);
```

The calls are initiated independently.

Then:

```java
CompletableFuture<Void> all =
        CompletableFuture.allOf(
                userFuture,
                ordersFuture,
                recommendationsFuture
        );
```

Finally:

```java
CompletableFuture<Response> response =
        all.thenApply(ignored ->
                buildResponse(
                        userFuture.join(),
                        ordersFuture.join(),
                        recommendationsFuture.join()
                )
        );
```

---

# 9. Fan-Out / Fan-In with `thenCombine()`

For a small number of futures:

```java
CompletableFuture<Response> response =
        userFuture.thenCombine(
                ordersFuture,
                (user, orders) ->
                        new PartialResponse(user, orders)
        );
```

Then:

```java
CompletableFuture<Response> finalResponse =
        partial.thenCombine(
                recommendationsFuture,
                (partialResponse, recommendations) ->
                        buildResponse(
                                partialResponse,
                                recommendations
                        )
        );
```

For many futures, `allOf()` is often easier to manage.

---

# 10. Pattern 3 — Parallel Independent Service Calls

A common microservice use case:

```text
API Gateway
     │
 ┌───┼────┐
 ↓   ↓    ↓
A    B    C
```

Example:

```java
CompletableFuture<A> a =
        serviceA.callAsync();

CompletableFuture<B> b =
        serviceB.callAsync();

CompletableFuture<C> c =
        serviceC.callAsync();
```

Do not accidentally serialize them:

```java
serviceA.callAsync()
        .thenCompose(a ->
                serviceB.callAsync()
        )
        .thenCompose(b ->
                serviceC.callAsync()
        );
```

unless B and C actually depend on the previous results.

---

# 11. Parallelism Requires Resource Capacity

Starting operations concurrently does not automatically make the system faster.

Suppose:

```text
1000 requests
   ×
10 downstream calls
   =
10,000 concurrent calls
```

This can overwhelm:

* Connection pools
* Thread pools
* Databases
* Downstream services
* Network bandwidth

Therefore:

```text
Concurrency
    +
Resource limits
    +
Backpressure
```

must be considered together.

---

# 12. Pattern 4 — Async Aggregation

Async aggregation combines results from multiple asynchronous sources.

Example:

```text
User Service
     │
Order Service
     │
Reward Service
     │
     ↓
Aggregator
     ↓
API Response
```

Implementation:

```java
CompletableFuture<User> user =
        userService.getAsync(userId);

CompletableFuture<Orders> orders =
        orderService.getAsync(userId);

CompletableFuture<Rewards> rewards =
        rewardService.getAsync(userId);

CompletableFuture<Void> all =
        CompletableFuture.allOf(
                user,
                orders,
                rewards
        );
```

Then:

```java
CompletableFuture<Response> response =
        all.thenApply(ignored ->
                new Response(
                        user.join(),
                        orders.join(),
                        rewards.join()
                )
        );
```

---

# 13. Aggregation with Partial Failure

Sometimes all data is not equally important.

Example:

```text
User        → Critical
Orders      → Critical
Recommendations → Optional
```

Instead of failing the entire request:

```text
Recommendation failure
        ↓
Entire API fails
```

we can use:

```text
Recommendation failure
        ↓
Empty recommendations
        ↓
Response succeeds
```

Example:

```java
CompletableFuture<List<Recommendation>> recommendations =
        recommendationService.getAsync(userId)
                .exceptionally(ex ->
                        List.of()
                );
```

Then aggregate normally.

---

# 14. Critical vs Non-Critical Dependencies

Before adding a fallback, classify dependencies:

```text
Critical
   ↓
Failure should fail request

Optional
   ↓
Fallback / omit data

Best effort
   ↓
Ignore failure
```

Example:

```text
Payment authorization → Critical
User identity          → Critical
Recommendations        → Optional
Analytics              → Best effort
```

This classification should drive the async error-handling strategy.

---

# 15. Pattern 5 — Primary / Fallback

A common resilience pattern:

```text
Primary Service
      ↓
   Success?
    /   \
  Yes    No
   ↓      ↓
Result  Fallback
```

Example:

```java
CompletableFuture<User> user =
        primaryService.getUserAsync(userId)
                .exceptionallyCompose(ex ->
                        cacheService.getUserAsync(userId)
                );
```

Flow:

```text
Primary
  │
  ├── success → result
  │
  └── failure → cache
                  ↓
                result
```

---

# 16. Timeout + Fallback

A fallback may be triggered by timeout rather than any failure.

```java
CompletableFuture<Response> response =
        primaryService.callAsync()
                .orTimeout(
                        500,
                        TimeUnit.MILLISECONDS
                )
                .exceptionallyCompose(
                        ex -> backupService.callAsync()
                );
```

Flow:

```text
Primary
   ↓
500 ms
   ↓
Timeout
   ↓
Backup
```

This pattern should be used carefully because the primary operation may continue running after the timeout.

---

# 17. Pattern 6 — Race / First Response

Sometimes several equivalent services can answer the same request.

```text
          ┌── Replica A
          │
Request ──┼── Replica B
          │
          └── Replica C
                ↓
          First response
```

Use:

```java
CompletableFuture<Object> result =
        CompletableFuture.anyOf(
                replicaA,
                replicaB,
                replicaC
        );
```

This can reduce latency but increases load.

---

# 18. First-Response with `applyToEither()`

For two futures:

```java
CompletableFuture<Response> result =
        primary.applyToEither(
                backup,
                response -> transform(response)
        );
```

Conceptually:

```text
Primary ────────┐
                ├── first completion
Backup ─────────┘
                     ↓
                  transform
```

---

# 19. Race Pattern Trade-Off

Advantages:

```text
Lower latency
Higher availability
Replica tolerance
```

Costs:

```text
More requests
Higher downstream load
Potential duplicate work
Cancellation complexity
```

A race pattern should therefore be used when the latency/availability benefit justifies the additional resource consumption.

---

# 20. Pattern 7 — Timeout + Fallback Value

For non-critical information:

```java
CompletableFuture<Recommendations> result =
        recommendationService.getAsync()
                .completeOnTimeout(
                        Recommendations.empty(),
                        300,
                        TimeUnit.MILLISECONDS
                );
```

Flow:

```text
Recommendation Service
        ↓
     300 ms
      /    \
 success   timeout
   ↓         ↓
data       empty
```

This is useful for:

* Recommendations
* Ads
* Personalization
* Optional metadata
* Non-critical enrichment

---

# 21. Pattern 8 — Retry with Backoff

A transient failure may be retryable.

Conceptually:

```text
Attempt 1
   ↓
Failure
   ↓
Backoff
   ↓
Attempt 2
   ↓
Failure
   ↓
Backoff
   ↓
Attempt 3
   ↓
Success / Failure
```

Backoff avoids immediately hammering the dependency.

A conceptual schedule:

```text
Attempt 1 → immediate
Attempt 2 → 100 ms
Attempt 3 → 200 ms
Attempt 4 → 400 ms
```

Real systems should also use jitter.

---

# 22. Why Jitter Matters

Without jitter:

```text
1000 clients
    ↓
all timeout at same time
    ↓
all retry at same time
```

This creates a synchronized retry storm.

With jitter:

```text
Client A → 105 ms
Client B → 127 ms
Client C → 148 ms
Client D → 171 ms
```

Retry traffic becomes more distributed.

---

# 23. Retry Only Retryable Failures

Do not retry every exception.

For example:

```text
HTTP 400
   → don't retry

Authentication failure
   → don't retry

Validation error
   → don't retry

Timeout
   → potentially retry

Connection failure
   → potentially retry

HTTP 503
   → potentially retry
```

The exact policy depends on the service and operation.

---

# 24. Retry + Idempotency

Retries can duplicate operations.

Example:

```text
Payment request
      ↓
Bank processes payment
      ↓
Response lost
      ↓
Client sees timeout
      ↓
Retry
```

The bank may process the payment twice.

Therefore:

```text
Retry
  +
Idempotency key
```

is essential for many side-effecting operations.

---

# 25. Pattern 9 — Async Batch Processing

Suppose we have:

```text
1000 items
```

and each item can be processed independently.

Naively:

```java
for (Item item : items) {
    process(item);
}
```

is sequential.

Async version:

```java
List<CompletableFuture<Result>> futures =
        items.stream()
                .map(this::processAsync)
                .toList();
```

Then:

```java
CompletableFuture<Void> all =
        CompletableFuture.allOf(
                futures.toArray(
                        new CompletableFuture[0]
                )
        );
```

---

# 26. Why Unbounded Async Batch Processing Is Dangerous

This:

```java
items.stream()
        .map(this::processAsync)
```

can create enormous concurrency.

For:

```text
1,000,000 items
```

you could potentially create a huge number of asynchronous operations.

Problems:

```text
Memory pressure
Executor saturation
Connection exhaustion
Downstream overload
Queue growth
Latency spikes
```

Therefore:

```text
Async
    +
Bounded Concurrency
```

is usually the safer pattern.

---

# 27. Pattern 10 — Bounded Concurrency

Bounded concurrency means:

> Only allow a fixed number of operations to execute concurrently.

Example:

```text
1000 tasks
   ↓
Concurrency limit = 20
   ↓
20 running
   ↓
20 complete
   ↓
next 20
```

Conceptually:

```text
Task Queue
    ↓
┌───┬───┬───┬───┐
│ 1 │ 2 │...│20 │
└───┴───┴───┴───┘
    ↓
next batch
```

This protects both your service and downstream systems.

---

# 28. Bounded Executor

One way to enforce bounded concurrency is to use a bounded executor.

```java
ExecutorService executor =
        Executors.newFixedThreadPool(20);
```

Then:

```java
CompletableFuture<Result> future =
        CompletableFuture.supplyAsync(
                () -> process(item),
                executor
        );
```

However, executor size alone does not necessarily provide all the backpressure semantics required by a large asynchronous workflow.

Queue capacity, rejection behavior, and task production rate also matter.

---

# 29. Pattern 11 — Rate-Limited Async Execution

Concurrency limiting and rate limiting are different.

### Concurrency limit

```text
Maximum operations executing simultaneously
```

Example:

```text
20 concurrent requests
```

### Rate limit

```text
Maximum operations started per unit time
```

Example:

```text
100 requests/sec
```

A system may require both:

```text
100 requests/sec
+
20 concurrent operations
```

---

# 30. Pattern 12 — Async Pipeline

A pipeline processes work through multiple stages:

```text
Input
  ↓
Fetch
  ↓
Transform
  ↓
Validate
  ↓
Persist
```

Each stage may be asynchronous.

Example:

```java
CompletableFuture<Result> result =
        fetchAsync()
                .thenCompose(this::transformAsync)
                .thenCompose(this::validateAsync)
                .thenCompose(this::persistAsync);
```

This is a dependent pipeline.

---

# 31. Pipeline Parallelism

Some pipelines can process multiple items simultaneously.

```text
Item 1:
Fetch → Transform → Persist

Item 2:
        Fetch → Transform → Persist

Item 3:
                Fetch → Transform → Persist
```

This is different from running all stages of one item simultaneously.

The system can achieve concurrency across different items while preserving stage ordering per item.

---

# 32. Pattern 13 — Error Boundary

Large asynchronous workflows should have clear error boundaries.

Example:

```text
Service A
   ↓
Service B
   ↓
Service C
   ↓
Error Boundary
   ↓
Fallback / Error Response
```

Implementation:

```java
CompletableFuture<Response> response =
        executeWorkflow()
                .exceptionally(
                        this::createFallbackResponse
                );
```

The boundary defines where internal asynchronous failures become external application behavior.

---

# 33. Per-Stage vs Global Error Boundaries

Per-stage:

```text
A → fallback A
B → fallback B
C → fallback C
```

Global:

```text
A
 ↓
B
 ↓
C
 ↓
one final fallback
```

Use per-stage recovery when partial degradation is acceptable.

Use global recovery when the workflow is atomic from the caller's perspective.

---

# 34. Pattern 14 — Cancellation Propagation

Suppose:

```text
Client
  ↓
API
  ↓
Service A
  ↓
Service B
  ↓
Service C
```

The client disconnects.

Ideally:

```text
Client cancellation
       ↓
API cancellation
       ↓
A cancellation
       ↓
B cancellation
       ↓
C cancellation
```

This prevents unnecessary work.

However, Java `CompletableFuture` cancellation alone does not automatically cancel arbitrary external operations.

The underlying clients and services need appropriate cancellation mechanisms.

---

# 35. Why Cancellation Propagation Matters

Without cancellation propagation:

```text
Client disconnected
       ↓
API returns nothing
       ↓
Underlying tasks continue
       ↓
Database work continues
       ↓
Downstream calls continue
```

This is wasted work.

At high scale, wasted work becomes expensive.

---

# 36. Pattern 15 — Async Request Hedging

Hedging is a more advanced form of racing.

Instead of immediately calling multiple replicas:

```text
Request
 ├── Replica A
 ├── Replica B
 └── Replica C
```

we can initially call one:

```text
Request
   ↓
Replica A
```

If it becomes unusually slow:

```text
Request
   ↓
Replica A
   ↓
slow...
   ↓
Replica B
```

The first successful result wins.

This can reduce tail latency.

But it also increases load when hedging occurs.

---

# 37. Hedging Trade-Off

Advantages:

```text
Lower tail latency
Improved availability
Protection against slow replicas
```

Costs:

```text
Additional traffic
Duplicate work
More downstream load
Cancellation complexity
```

Hedging should be based on measured tail latency rather than used blindly.

---

# 38. Pattern 16 — Bulkhead Isolation

Suppose one downstream service becomes slow:

```text
Service A
Service B ← slow
Service C
```

If all calls share the same executor:

```text
Service B
   ↓
occupies all threads
   ↓
Service A/C also affected
```

A bulkhead approach isolates resources:

```text
Executor A → Service A
Executor B → Service B
Executor C → Service C
```

This prevents one workload from consuming all available concurrency.

---

# 39. Bulkhead + CompletableFuture

Example:

```java
ExecutorService paymentExecutor =
        Executors.newFixedThreadPool(20);

ExecutorService notificationExecutor =
        Executors.newFixedThreadPool(5);
```

Then:

```java
CompletableFuture<Payment> payment =
        CompletableFuture.supplyAsync(
                () -> processPayment(),
                paymentExecutor
        );
```

and:

```java
CompletableFuture<Void> notification =
        CompletableFuture.runAsync(
                () -> sendNotification(),
                notificationExecutor
        );
```

Now the workloads have independent execution capacity.

---

# 40. Pattern 17 — Async Cache-Aside

A common backend pattern:

```text
Request
   ↓
Cache
  / \
Hit  Miss
 |     |
 ↓     ↓
Data  Database
       ↓
      Cache
       ↓
      Data
```

Asynchronously:

```java
CompletableFuture<Value> result =
        cache.getAsync(key)
                .thenCompose(cached -> {

                    if (cached != null) {
                        return CompletableFuture
                                .completedFuture(cached);
                    }

                    return database.getAsync(key)
                            .thenCompose(value ->
                                    cache.putAsync(key, value)
                                            .thenApply(
                                                    ignored ->
                                                            value
                                            )
                            );
                });
```

This combines:

```text
thenCompose()
+
conditional async execution
```

---

# 41. Pattern 18 — Async Deduplication

Suppose 100 requests simultaneously request the same missing key.

Without deduplication:

```text
100 requests
    ↓
100 database calls
```

With in-flight request deduplication:

```text
100 requests
    ↓
1 database call
    ↓
100 consumers
```

Conceptually:

```text
key → CompletableFuture<Value>
```

The first request creates the future.

Other requests reuse it.

This is sometimes called:

```text
Request Coalescing
Single-Flight
In-Flight Deduplication
```

---

# 42. Pattern 19 — Async Semaphore

Another way to limit concurrency is a semaphore.

Conceptually:

```java
Semaphore semaphore =
        new Semaphore(20);
```

Each operation acquires a permit:

```text
Acquire
   ↓
Async operation
   ↓
Release
```

However, simply calling:

```java
semaphore.acquire();
```

inside an asynchronous pipeline can introduce blocking.

Prefer non-blocking designs where possible, or use an executor/queue architecture that naturally bounds concurrency.

---

# 43. Pattern 20 — Async Completion Processing

Suppose:

```text
Task A → 500 ms
Task B → 100 ms
Task C → 300 ms
```

You may want to process results as they complete:

```text
B completes
   ↓
process B

C completes
   ↓
process C

A completes
   ↓
process A
```

This is different from:

```text
wait A
wait B
wait C
```

`CompletionService` is often a better fit for this pattern than trying to build everything manually with `CompletableFuture`.

This connects `CompletableFuture` concepts with the Executor Framework studied earlier.

---

# 44. Pattern Selection Guide

```text
Do operations depend on each other?
        │
        ├── Yes
        │    ↓
        │ thenCompose()
        │
        └── No
             ↓
        Can they run concurrently?
             │
             ├── Yes
             │    ↓
             │ Fan-Out
             │
             └── No
                  ↓
               Sequential
```

For multiple operations:

```text
Need ALL?
   ↓
allOf()

Need FIRST?
   ↓
anyOf()

Need two combined results?
   ↓
thenCombine()

Need first of two transformed?
   ↓
applyToEither()
```

For failures:

```text
Need fallback?
   ↓
exceptionally()

Need async fallback?
   ↓
exceptionallyCompose()

Need observe only?
   ↓
whenComplete()

Need success + failure transformation?
   ↓
handle()
```

For resilience:

```text
Too slow?
   ↓
Timeout

No longer needed?
   ↓
Cancellation

Transient failure?
   ↓
Retry

Dependency overloaded?
   ↓
Backpressure / Bulkhead

Repeated dependency failure?
   ↓
Circuit Breaker
```

---

# 45. Async Pattern: Complete Backend Example

Consider an API that returns:

```text
User
Orders
Recommendations
```

Requirements:

```text
User → required
Orders → required
Recommendations → optional
```

Implementation:

```java
ExecutorService ioExecutor =
        Executors.newFixedThreadPool(30);

CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(
                () -> userService.getUser(userId),
                ioExecutor
        ).orTimeout(
                500,
                TimeUnit.MILLISECONDS
        );

CompletableFuture<List<Order>> ordersFuture =
        CompletableFuture.supplyAsync(
                () -> orderService.getOrders(userId),
                ioExecutor
        ).orTimeout(
                700,
                TimeUnit.MILLISECONDS
        );

CompletableFuture<List<Recommendation>> recommendationsFuture =
        CompletableFuture.supplyAsync(
                () -> recommendationService.get(userId),
                ioExecutor
        )
        .completeOnTimeout(
                List.of(),
                300,
                TimeUnit.MILLISECONDS
        );

CompletableFuture<Response> response =
        userFuture.thenCombine(
                ordersFuture,
                (user, orders) ->
                        new PartialResponse(user, orders)
        ).thenCombine(
                recommendationsFuture,
                (partial, recommendations) ->
                        new Response(
                                partial.user(),
                                partial.orders(),
                                recommendations
                        )
        );
```

Architecture:

```text
                         Request
                            │
              ┌─────────────┼─────────────┐
              ↓             ↓             ↓
            User          Orders      Recommendations
          required       required        optional
              │             │             │
           timeout        timeout       fallback
              │             │             │
              └─────────────┼─────────────┘
                            ↓
                         Fan-In
                            ↓
                         Response
```

This demonstrates several patterns simultaneously.

---

# 46. Async Design Principles

When designing asynchronous code, ask:

### 1. Is the operation independent?

If yes:

```text
Start concurrently
```

### 2. Does the operation depend on another result?

If yes:

```text
thenCompose()
```

### 3. What is the timeout?

Every remote operation should have a meaningful deadline.

### 4. What happens on failure?

Define:

```text
Fail
Fallback
Retry
Ignore
```

### 5. Is retry safe?

Consider idempotency.

### 6. What happens when the caller disconnects?

Consider cancellation.

### 7. How much concurrency is allowed?

Define a bound.

### 8. Can downstream services handle the traffic?

Consider rate limits and capacity.

### 9. How is the workflow observed?

Use:

```text
Logs
Metrics
Tracing
```

### 10. What happens under overload?

Define:

```text
Backpressure
Queue limits
Rejection
Load shedding
```

---

# 47. Async Programming Anti-Patterns

## Anti-Pattern 1 — Blocking Inside Async Code

Bad:

```java
CompletableFuture
        .supplyAsync(...)
        .thenApply(value ->
                anotherFuture.join()
        );
```

This introduces blocking.

Prefer:

```java
.thenCompose(value ->
        anotherFuture
);
```

---

# 48. Anti-Pattern 2 — Unbounded Concurrency

Bad:

```java
items.stream()
        .map(this::processAsync)
        .toList();
```

for millions of items without concurrency control.

Potential problems:

```text
Memory
Threads
Connections
Queues
Downstream overload
```

Prefer bounded concurrency.

---

# 49. Anti-Pattern 3 — Retry Storm

Bad:

```text
failure
 ↓
immediate retry
 ↓
failure
 ↓
immediate retry
 ↓
...
```

Prefer:

```text
limited attempts
+
backoff
+
jitter
+
deadline
+
idempotency
```

---

# 50. Anti-Pattern 4 — Ignoring Cancellation

Bad:

```text
Client disconnected
      ↓
all backend work continues
```

This wastes resources.

Where supported, propagate cancellation/deadlines to underlying operations.

---

# 51. Anti-Pattern 5 — Using Fallbacks Everywhere

A fallback is not automatically good.

Bad:

```text
Payment service fails
    ↓
Return "success" fallback
```

Good:

```text
Recommendations fail
    ↓
Return empty recommendations
```

Fallbacks should preserve business correctness.

---

# 52. Anti-Pattern 6 — Shared Common Pool for Everything

Bad:

```text
Database I/O
Network I/O
CPU work
File operations
Background tasks
        ↓
same executor
```

One workload can interfere with another.

Consider workload isolation.

---

# 53. Anti-Pattern 7 — Excessive Async Complexity

Asynchronous code can become difficult to understand:

```java
future
    .thenCompose(...)
    .thenApply(...)
    .exceptionally(...)
    .thenCompose(...)
    .thenCombine(...)
    .handle(...)
    .thenApplyAsync(...)
    .exceptionallyCompose(...);
```

Async is not automatically better.

Use it when it provides:

```text
Latency improvement
Concurrency
Resource efficiency
Better throughput
```

while keeping the workflow understandable.

---

# 54. Async vs Synchronous Decision

Do not ask:

> "Can I make this asynchronous?"

Ask:

> "Does asynchronous execution provide a meaningful benefit here?"

Async is often useful for:

```text
Network I/O
Database I/O
Independent service calls
Large concurrent workloads
Event-driven processing
```

It may add unnecessary complexity for:

```text
Simple CPU computation
Small local operations
Simple sequential business logic
Operations with no meaningful concurrency
```

---

# 55. Async vs Parallel vs Concurrent

These terms must not be confused.

### Asynchronous

The caller does not have to synchronously wait for completion.

### Concurrent

Multiple tasks can make progress during overlapping periods.

### Parallel

Multiple tasks execute simultaneously, typically on multiple CPU cores.

Conceptually:

```text
Asynchronous
    ≠
Concurrent
    ≠
Parallel
```

They can overlap, but they describe different properties.

---

# 56. Async Programming and Backpressure

Suppose:

```text
Producer
   ↓
10,000 tasks/sec
   ↓
Consumer
   ↓
1,000 tasks/sec
```

Without backpressure:

```text
Queue
 ↓
grows continuously
 ↓
memory pressure
 ↓
latency
 ↓
failure
```

Backpressure controls the rate at which work is accepted.

Possible mechanisms:

```text
Bounded queues
Semaphores
Rate limiters
Reactive Streams
Load shedding
Rejection policies
```

---

# 57. Async Programming and Circuit Breakers

If a downstream service repeatedly fails:

```text
Service A
   ↓
Service B
   ↓
failure
```

Retrying every request may make things worse.

A circuit breaker can move through:

```text
CLOSED
   ↓
failures
   ↓
OPEN
   ↓
reject calls
   ↓
HALF_OPEN
   ↓
test recovery
   ↓
CLOSED
```

`CompletableFuture` can participate in such architectures, but a circuit breaker is a separate resilience pattern.

---

# 58. Async Programming and Observability

Every production asynchronous workflow should be observable.

Track:

```text
Request count
Success count
Failure count
Timeout count
Cancellation count
Latency
Queue depth
Active tasks
Executor utilization
Downstream latency
Retry count
Fallback count
```

For distributed systems, tracing should preserve the relationship between:

```text
Parent request
   ↓
Async stage
   ↓
Downstream request
```

---

# 59. Async Programming Checklist

Before deploying an asynchronous workflow, ask:

```text
- [ ] Are independent operations executed concurrently?
- [ ] Are dependent operations composed correctly?
- [ ] Is concurrency bounded?
- [ ] Are remote calls protected by timeouts?
- [ ] Is there an overall deadline?
- [ ] Are retries limited?
- [ ] Is exponential backoff used?
- [ ] Is jitter used where appropriate?
- [ ] Are retried operations idempotent?
- [ ] Are fallbacks business-safe?
- [ ] Is cancellation handled?
- [ ] Is downstream load controlled?
- [ ] Is executor capacity appropriate?
- [ ] Are queues bounded?
- [ ] Are failures observable?
- [ ] Are timeouts observable?
- [ ] Are retries observable?
- [ ] Are fallback paths observable?
- [ ] Can the workflow be understood and debugged?
```

---

# 60. Pattern Summary

| Pattern             | Primary Goal              | Common APIs                          |
| ------------------- | ------------------------- | ------------------------------------ |
| Sequential Pipeline | Dependent operations      | `thenCompose()`                      |
| Fan-Out / Fan-In    | Parallel independent work | `allOf()`, `thenCombine()`           |
| Async Aggregation   | Combine multiple results  | `allOf()`                            |
| Primary / Fallback  | Resilience                | `exceptionallyCompose()`             |
| First Response      | Lower latency             | `anyOf()`, `applyToEither()`         |
| Timeout + Fallback  | Bounded latency           | `orTimeout()`, `completeOnTimeout()` |
| Retry + Backoff     | Transient failures        | Composition + retry logic            |
| Async Batch         | Process many tasks        | `CompletableFuture`                  |
| Bounded Concurrency | Resource protection       | Executors / semaphores               |
| Rate Limiting       | Control request rate      | Rate limiter                         |
| Async Pipeline      | Stage-based processing    | `thenCompose()`                      |
| Error Boundary      | Failure isolation         | `exceptionally()`, `handle()`        |
| Cancellation        | Stop unwanted work        | `cancel()` + cooperation             |
| Bulkhead            | Workload isolation        | Dedicated executors                  |
| Request Coalescing  | Avoid duplicate work      | In-flight futures                    |
| Hedging             | Reduce tail latency       | Racing futures                       |

---

# 61. Interview Questions

## Basic

### 1. What is fan-out/fan-in?

Fan-out starts multiple independent operations concurrently, while fan-in combines their results into one response.

### 2. When should you use `thenCompose()`?

When the next asynchronous operation depends on the result of the previous stage.

### 3. When should you use `thenCombine()`?

When two independent asynchronous operations need to produce one combined result.

### 4. What is the difference between `allOf()` and `anyOf()`?

```text
allOf()
    → wait for all

anyOf()
    → first completion
```

### 5. Why do we need bounded concurrency?

To prevent excessive resource consumption and protect downstream systems.

---

# 62. Intermediate Interview Questions

### 1. How would you call three independent microservices concurrently?

Create three independent `CompletableFuture` operations and combine them using `allOf()` or `thenCombine()`.

### 2. How would you implement a fallback service?

Use:

```java
primary()
    .exceptionallyCompose(ex ->
        fallback()
    );
```

### 3. How would you implement a timeout?

Use:

```java
future.orTimeout(
    timeout,
    TimeUnit.MILLISECONDS
);
```

or:

```java
future.completeOnTimeout(
    fallback,
    timeout,
    TimeUnit.MILLISECONDS
);
```

### 4. Why is unbounded async batch processing dangerous?

It can overwhelm memory, executors, connection pools, and downstream services.

### 5. What is the difference between concurrency limiting and rate limiting?

```text
Concurrency limit
    → how many operations run simultaneously

Rate limit
    → how many operations start per unit time
```

---

# 63. Advanced / SDE2 Questions

### 1. Design an API aggregator using CompletableFuture.

A strong design should include:

```text
Fan-out
Parallel calls
Per-service timeout
Overall deadline
allOf()/thenCombine()
Partial failure handling
Fallbacks
Bounded concurrency
Observability
Cancellation
```

### 2. How do you prevent one slow dependency from exhausting all resources?

Use:

```text
Timeouts
Bulkheads
Dedicated executors
Bounded queues
Concurrency limits
Circuit breakers
```

### 3. How do you prevent retry storms?

Use:

```text
Exponential backoff
Jitter
Maximum attempts
Overall deadline
Retryable-error classification
Circuit breakers
```

### 4. How do you safely retry a payment operation?

Use an idempotency key and ensure the downstream payment operation supports idempotent processing.

### 5. What happens if a request times out but the underlying operation continues?

The caller may stop waiting while resources remain occupied. This can create resource leakage and overload under high traffic.

---

# 64. Advanced / SDE3 Questions

### 1. How would you design deadline propagation?

Maintain an absolute request deadline and calculate the remaining time before every downstream operation.

```text
Request deadline
       ↓
Service A
remaining budget
       ↓
Service B
remaining budget
       ↓
Service C
```

### 2. How would you isolate workloads?

Use bulkheads:

```text
Payment Executor
Notification Executor
Reporting Executor
```

with independent resource limits.

### 3. How would you implement request coalescing?

Maintain an in-flight map:

```text
Key
 ↓
CompletableFuture<Result>
```

Multiple requests for the same key share the same in-flight computation.

### 4. How would you reduce tail latency?

Potential approaches:

```text
Parallel calls
Hedged requests
Caching
Connection pooling
Load balancing
Timeouts
Workload isolation
```

while carefully considering additional load.

### 5. How would you handle cancellation across a distributed workflow?

Propagate cancellation/deadline information to downstream calls and ensure each underlying client supports cooperative cancellation or bounded execution.

---

# 65. Real-World Architecture

A production asynchronous backend can combine many of these patterns:

```text
                              Client
                                │
                         Request Deadline
                                │
                                ↓
                           API Service
                                │
                    ┌───────────┼───────────┐
                    │           │           │
                    ↓           ↓           ↓
                User        Account      Rewards
              required      required     optional
                    │           │           │
                 timeout      timeout     timeout
                    │           │           │
                    │           │        fallback
                    │           │           │
                    └───────────┼───────────┘
                                ↓
                             Fan-In
                                │
                         Build Response
                                │
                    ┌───────────┴───────────┐
                    ↓                       ↓
                Metrics                 Tracing
                    │                       │
                    └───────────┬───────────┘
                                ↓
                             Client
```

Behind this architecture:

```text
Timeouts
+
Bounded concurrency
+
Bulkheads
+
Retries
+
Backoff
+
Jitter
+
Idempotency
+
Cancellation
+
Observability
```

work together.

---

# 66. Key Takeaways

```text
1. Async programming is about composing and coordinating work,
   not simply creating threads.

2. Use thenCompose() for dependent asynchronous operations.

3. Use fan-out/fan-in for independent operations.

4. Use thenCombine() when two independent results must be combined.

5. Use allOf() when multiple operations must complete.

6. Use anyOf() when the first completion is useful.

7. Fallbacks should be based on business criticality.

8. Timeouts should protect resources, not just callers.

9. A CompletableFuture timeout does not necessarily stop
   the underlying operation.

10. Retries require backoff, jitter, limits, and idempotency.

11. Never allow unbounded concurrency without understanding
    the resource impact.

12. Concurrency limits and rate limits solve different problems.

13. Cancellation should ideally propagate to underlying operations.

14. Bulkheads prevent one workload from consuming all resources.

15. Request coalescing prevents duplicate concurrent work.

16. Hedging can reduce tail latency but increases load.

17. Async pipelines should have clear error boundaries.

18. Observability is essential for debugging asynchronous systems.

19. Async, concurrency, and parallelism are different concepts.

20. Good asynchronous design balances latency, throughput,
    correctness, resource usage, and failure handling.
```

---

# 67. Section Completion

With this file, the `09-Asynchronous-Programming` section is now complete:

```text
09-Asynchronous-Programming/
│
├── 01-CompletableFuture-Basics.md
│
├── 02-CompletableFuture-Composition.md
│
├── 03-CompletableFuture-Exception-Handling.md
│
├── 04-CompletableFuture-Timeouts-and-Cancellation.md
│
└── 05-Async-Programming-Patterns.md
```

The next major section in your roadmap is:

```text
10-Fork-Join-and-Parallelism/
│
├── 01-ForkJoin-Framework.md
├── 02-ForkJoinPool.md
├── 03-RecursiveTask-and-RecursiveAction.md
└── 04-Work-Stealing.md
```

This is a good transition from `CompletableFuture`-based asynchronous composition into **Fork/Join, work stealing, parallel computation, and the internals of `ForkJoinPool`**.

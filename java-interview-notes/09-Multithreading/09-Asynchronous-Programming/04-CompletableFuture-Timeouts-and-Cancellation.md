# CompletableFuture Timeouts and Cancellation

## 1. Overview

Asynchronous operations in production systems must not wait indefinitely.

A remote service can become slow because of:

* Network latency
* Database overload
* Service degradation
* Connection pool exhaustion
* Thread starvation
* Dependency failures
* Infrastructure problems

Without a timeout:

```text
Request
   ↓
Async operation
   ↓
Waiting...
   ↓
Waiting...
   ↓
Waiting...
   ↓
Resource remains occupied
```

A timeout establishes a maximum amount of time an operation is allowed to take.

`CompletableFuture` provides built-in timeout mechanisms:

```java
orTimeout()
completeOnTimeout()
```

It also supports cancellation:

```java
cancel()
isCancelled()
```

The important distinction is:

```text
Timeout
    → operation did not complete within a deadline

Cancellation
    → caller requests that the computation be cancelled
```

These concepts are related but not identical.

---

# 2. Why Timeouts Matter

Suppose a service calls another service:

```text
Service A
   ↓
Service B
```

If Service B becomes slow:

```text
Request
   ↓
Service A
   ↓
Service B
   ↓
waiting...
```

Without a timeout, Service A may continue consuming:

* Request threads
* Connection pool resources
* Memory
* Executor threads
* Network resources

Eventually:

```text
Slow dependency
      ↓
More waiting requests
      ↓
Thread/connection exhaustion
      ↓
Service degradation
      ↓
Cascading failure
```

Timeouts are therefore a **resilience mechanism**, not merely a convenience API.

---

# 3. CompletableFuture Timeout APIs

The two most important timeout methods are:

```java
orTimeout()
completeOnTimeout()
```

Their difference is:

```text
orTimeout()
    → timeout causes exceptional completion

completeOnTimeout()
    → timeout provides a fallback value
```

---

# 4. `orTimeout()`

`orTimeout()` causes the `CompletableFuture` to complete exceptionally if it does not complete within the specified time.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> callService())
                .orTimeout(
                        2,
                        TimeUnit.SECONDS
                );
```

If the operation completes within two seconds:

```text
Operation
   ↓
Success
```

If it does not:

```text
Operation
   ↓
2 seconds
   ↓
Timeout
   ↓
Exceptional completion
```

---

# 5. Exception Produced by `orTimeout()`

A timeout using:

```java
orTimeout()
```

results in exceptional completion, typically with:

```java
TimeoutException
```

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> slowOperation())
                .orTimeout(2, TimeUnit.SECONDS);

try {
    String result = future.join();
} catch (CompletionException ex) {
    Throwable cause = ex.getCause();

    if (cause instanceof TimeoutException) {
        System.out.println("Operation timed out");
    }
}
```

Conceptually:

```text
Slow operation
      ↓
2 seconds
      ↓
TimeoutException
      ↓
CompletionException
```

when observed through `join()`.

---

# 6. `orTimeout()` Does Not Return a New Independent Future

Consider:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(
                () -> slowOperation()
        );

future.orTimeout(
        2,
        TimeUnit.SECONDS
);
```

The timeout operation affects the same `CompletableFuture` instance.

Conceptually:

```text
future
  │
  └── orTimeout()
         ↓
    same future with timeout behavior
```

This is different from APIs that create a separate wrapper future.

---

# 7. `completeOnTimeout()`

`completeOnTimeout()` provides a fallback value if the future does not complete within the specified duration.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> slowOperation())
                .completeOnTimeout(
                        "DEFAULT",
                        2,
                        TimeUnit.SECONDS
                );
```

If the operation completes normally:

```text
Operation
   ↓
Actual result
```

If it times out:

```text
Operation
   ↓
2 seconds
   ↓
"DEFAULT"
```

The future completes **normally** with the fallback value.

---

# 8. `orTimeout()` vs `completeOnTimeout()`

| API                   | On timeout         | Future state |
| --------------------- | ------------------ | ------------ |
| `orTimeout()`         | `TimeoutException` | Exceptional  |
| `completeOnTimeout()` | Fallback value     | Normal       |

Mental model:

```text
orTimeout():

Too slow
   ↓
FAIL
```

```text
completeOnTimeout():

Too slow
   ↓
FALLBACK
```

---

# 9. Example: Service Call

Suppose:

```java
CompletableFuture<User> user =
        userService.getUserAsync(userId);
```

With failure semantics:

```java
user.orTimeout(
        500,
        TimeUnit.MILLISECONDS
);
```

Meaning:

> The caller cannot wait indefinitely for the user service.

With fallback semantics:

```java
user.completeOnTimeout(
        cachedUser,
        500,
        TimeUnit.MILLISECONDS
);
```

Meaning:

> If the service is too slow, use the fallback user.

The second approach should only be used when stale/default data is semantically safe.

---

# 10. Handling `orTimeout()` with `exceptionally()`

Timeouts can be handled like other exceptional completions.

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> slowOperation())
                .orTimeout(2, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    return "Fallback";
                });
```

Flow:

```text
slowOperation()
      ↓
timeout
      ↓
TimeoutException
      ↓
exceptionally()
      ↓
"Fallback"
```

---

# 11. Detecting Timeout Specifically

Avoid treating every exception as a timeout.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> callService())
                .orTimeout(2, TimeUnit.SECONDS)
                .exceptionally(ex -> {

                    Throwable cause = ex;

                    if (cause instanceof CompletionException
                            && cause.getCause() != null) {
                        cause = cause.getCause();
                    }

                    if (cause instanceof TimeoutException) {
                        return "TIMEOUT";
                    }

                    return "ERROR";
                });
```

In production code, it is often better to centralize exception unwrapping rather than repeat this logic throughout the codebase.

---

# 12. `completeOnTimeout()` and Fallback Values

Example:

```java
CompletableFuture<String> response =
        CompletableFuture
                .supplyAsync(() ->
                        recommendationService.get()
                )
                .completeOnTimeout(
                        "DEFAULT_RECOMMENDATIONS",
                        500,
                        TimeUnit.MILLISECONDS
                );
```

Flow:

```text
Recommendation Service
          ↓
       500 ms
       /     \
   success   timeout
      ↓         ↓
 actual      default
 result      result
```

This can be useful for non-critical data.

Examples:

```text
Recommendations
Ads
Optional analytics
Non-critical personalization
Cached metadata
```

It may be inappropriate for:

```text
Payment authorization
Money transfer
Inventory confirmation
Security decisions
Financial settlement
```

where silently substituting a fallback could produce incorrect behavior.

---

# 13. Timeout vs Failure

A timeout is one type of failure, but it is often useful to distinguish it from other failures.

```text
Dependency call
      │
      ├── Success
      │
      ├── Timeout
      │
      ├── Connection failure
      │
      ├── HTTP 5xx
      │
      ├── HTTP 4xx
      │
      └── Application exception
```

Different failures can require different policies.

For example:

```text
Timeout
   → retry carefully

HTTP 400
   → don't retry

HTTP 500
   → potentially retry

Authentication failure
   → don't retry

Connection failure
   → potentially retry
```

---

# 14. Cancellation

Cancellation means requesting that an asynchronous computation be cancelled.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(
                () -> longRunningTask()
        );

boolean cancelled =
        future.cancel(true);
```

You can inspect the state:

```java
future.isCancelled();
```

---

# 15. `cancel()` Method

The method is:

```java
boolean cancel(boolean mayInterruptIfRunning)
```

Example:

```java
future.cancel(true);
```

The argument indicates whether interruption may be attempted for an underlying task where applicable.

However, an important `CompletableFuture` detail is:

> Cancelling a `CompletableFuture` does not necessarily interrupt the underlying computation that is already running.

This is a common interview trap.

---

# 16. CompletableFuture Cancellation Semantics

Consider:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(
                () -> longRunningTask()
        );

future.cancel(true);
```

The future can become:

```text
CANCELLED
```

But the underlying task may still be executing depending on how it was submitted and what execution mechanism is involved.

Therefore:

```text
Future cancellation
      ≠
Guaranteed task termination
```

Cancellation is often best understood as a **cancellation signal/state change**, not a guaranteed thread kill.

---

# 17. Why Java Does Not Safely Kill Threads

Java does not provide a safe general-purpose operation like:

```text
kill this thread immediately
```

because the thread could be:

* Holding a lock
* Updating shared state
* Writing to a database
* Modifying a data structure
* Performing cleanup
* Executing a critical section

Abrupt termination could leave the system inconsistent.

Therefore Java generally uses **cooperative cancellation**.

---

# 18. Cooperative Cancellation

The worker must cooperate with cancellation.

Conceptually:

```text
Cancellation requested
        ↓
Worker checks cancellation
        ↓
Worker stops safely
```

For example:

```java
while (!Thread.currentThread().isInterrupted()) {
    processNextItem();
}
```

The worker periodically checks the interruption status.

---

# 19. `Future.cancel()` vs `CompletableFuture.cancel()`

This distinction is important.

With a traditional `Future` created by an executor:

```java
Future<String> future =
        executor.submit(() -> longTask());

future.cancel(true);
```

the executor may attempt to interrupt the worker thread running the task.

With:

```java
CompletableFuture.supplyAsync(...)
```

cancelling the `CompletableFuture` does not guarantee interruption of the underlying computation.

Therefore, don't assume:

```java
future.cancel(true)
```

means:

```text
Underlying task immediately stopped
```

---

# 20. Checking Cancellation

Useful methods:

```java
future.isCancelled();
future.isDone();
future.isCompletedExceptionally();
```

Example:

```java
if (future.isCancelled()) {
    System.out.println("Cancelled");
}
```

---

# 21. Cancellation and `isDone()`

A cancelled future is also done.

Therefore:

```java
future.isCancelled()
```

can be:

```text
true
```

and:

```java
future.isDone()
```

can also be:

```text
true
```

Conceptually:

```text
                  Future
                    │
              terminal state
                    │
       ┌────────────┼────────────┐
       ↓            ↓            ↓
    Success      Failure     Cancellation
       │            │            │
       └────────────┴────────────┘
                    ↓
                 isDone()
                   true
```

---

# 22. `isCompletedExceptionally()` and Cancellation

A cancelled `CompletableFuture` is also considered exceptionally completed for the purpose of the API's exceptional-completion state.

Therefore it is possible for:

```java
future.isCancelled()
```

and:

```java
future.isCompletedExceptionally()
```

to both be `true`.

Do not use `isCompletedExceptionally()` alone when you need to distinguish ordinary failure from cancellation.

---

# 23. Cancellation Propagation

Suppose:

```java
CompletableFuture<String> first =
        CompletableFuture.supplyAsync(
                () -> "Hello"
        );

CompletableFuture<String> second =
        first.thenApply(
                String::toUpperCase
        );
```

If the upstream future is cancelled, dependent stages can observe exceptional completion.

However, cancellation propagation in a `CompletableFuture` pipeline should not be confused with guaranteed interruption or cancellation of arbitrary underlying work.

There are multiple layers:

```text
Future state
      ↓
Dependent future state
      ↓
Underlying computation
      ↓
External operation
```

These layers are not automatically identical.

---

# 24. Timeout vs Cancellation

This distinction is critical.

### Timeout

```text
Deadline exceeded
        ↓
Future completes according to timeout policy
```

### Cancellation

```text
Caller no longer wants the result
        ↓
Cancellation requested
```

Example:

```text
Timeout:

"Service took too long."


Cancellation:

"I no longer need this result."
```

---

# 25. Timeout Does Not Necessarily Stop the Underlying Work

This is one of the most important production considerations.

Consider:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() ->
                        slowDatabaseCall()
                )
                .orTimeout(
                        500,
                        TimeUnit.MILLISECONDS
                );
```

At 500 ms:

```text
CompletableFuture
      ↓
Timeout
```

But the database operation may still be running.

Therefore:

```text
Timeout
   ≠
Underlying operation stopped
```

This matters enormously in high-load systems.

---

# 26. The Resource Leak Problem

Imagine:

```text
100 requests/sec
      ↓
Each has 5 second timeout
      ↓
Underlying operation continues
```

If the underlying operation is not actually stopped:

```text
Timed-out requests
        ↓
Still-running tasks
        ↓
More resource consumption
        ↓
Pool exhaustion
```

Therefore a timeout must be considered together with:

```text
Connection timeout
Socket timeout
Database timeout
Executor timeout
Request timeout
```

not only the `CompletableFuture` timeout.

---

# 27. End-to-End Timeout

Suppose:

```text
Client
  ↓
API Service
  ↓
Payment Service
  ↓
Bank
```

A good timeout design considers the complete deadline.

For example:

```text
Client deadline = 2 seconds

API Service
    ↓
    1.8 seconds available

Payment Service
    ↓
    1.5 seconds available

Bank
    ↓
    1.2 seconds available
```

The exact allocation depends on the architecture.

The important principle is:

> A downstream service should not continue working long after the upstream caller has already abandoned the request.

---

# 28. Deadline Propagation

A better distributed-system design is to propagate a deadline.

Conceptually:

```text
Request
deadline = T
   ↓
Service A
   ↓
remaining deadline
   ↓
Service B
   ↓
remaining deadline
   ↓
Service C
```

Instead of each service independently choosing:

```text
5 seconds
```

you propagate the remaining time.

For example:

```text
Overall deadline = 2 seconds

Service A:
remaining = 1.7s

Service B:
remaining = 1.3s

Service C:
remaining = 0.8s
```

This helps prevent wasted work and cascading delays.

---

# 29. Timeout Placement

Timeouts can exist at multiple layers:

```text
Client timeout
      ↓
HTTP request timeout
      ↓
CompletableFuture timeout
      ↓
Connection timeout
      ↓
Read/socket timeout
      ↓
Database query timeout
```

These are not interchangeable.

For example:

```java
future.orTimeout(2, TimeUnit.SECONDS);
```

does not necessarily configure:

```text
HTTP socket timeout
```

or:

```text
database query timeout
```

It controls the completion behavior of the `CompletableFuture`.

---

# 30. `orTimeout()` with `whenComplete()`

Useful for observability:

```java
CompletableFuture<String> future =
        callServiceAsync()
                .orTimeout(
                        1,
                        TimeUnit.SECONDS
                )
                .whenComplete((result, ex) -> {

                    if (ex != null) {
                        metrics.increment(
                                "service.failure"
                        );
                    }
                });
```

For production systems, distinguish timeout metrics from other failures.

For example:

```text
service.success
service.timeout
service.error
```

---

# 31. `orTimeout()` with `exceptionally()`

Example:

```java
CompletableFuture<String> future =
        callServiceAsync()
                .orTimeout(
                        1,
                        TimeUnit.SECONDS
                )
                .exceptionally(ex -> {
                    return fallback();
                });
```

Flow:

```text
Service
   ↓
Timeout
   ↓
exceptionally()
   ↓
Fallback
```

This is useful when a fallback is safe.

---

# 32. `completeOnTimeout()` vs `exceptionally()`

These may look similar but represent different semantics.

### `completeOnTimeout()`

```java
future.completeOnTimeout(
        fallback,
        1,
        TimeUnit.SECONDS
);
```

Means:

> If this future does not complete in time, treat the timeout as a normal completion with this value.

### `exceptionally()`

```java
future.orTimeout(1, TimeUnit.SECONDS)
      .exceptionally(ex -> fallback);
```

Means:

> Treat timeout as an exception, then explicitly recover from it.

The second approach allows you to distinguish timeout from other exceptions:

```java
.exceptionally(ex -> {
    if (isTimeout(ex)) {
        return timeoutFallback();
    }

    return errorFallback();
});
```

---

# 33. Asynchronous Fallback After Timeout

If the fallback itself is asynchronous:

```text
Primary Service
      ↓
   timeout
      ↓
Backup Service
      ↓
   result
```

Use:

```java
CompletableFuture<Response> result =
        primaryService.callAsync()
                .orTimeout(
                        500,
                        TimeUnit.MILLISECONDS
                )
                .exceptionallyCompose(
                        ex -> backupService.callAsync()
                );
```

This avoids:

```java
.exceptionally(ex ->
        backupService.callAsync().join()
)
```

which introduces blocking.

---

# 34. Timeout + Retry

A common but dangerous pattern is:

```text
Call
 ↓
Timeout
 ↓
Retry
 ↓
Timeout
 ↓
Retry
 ↓
...
```

This can create a retry storm.

Example:

```text
100 requests
    ↓
timeout
    ↓
100 retries
    ↓
dependency receives 200 requests
    ↓
dependency becomes slower
    ↓
more timeouts
    ↓
more retries
```

This is a classic cascading failure scenario.

---

# 35. Safe Retry Principles

If timeout triggers retry, consider:

```text
Maximum attempts
Exponential backoff
Jitter
Idempotency
Retryable error classification
Overall deadline
Downstream capacity
Circuit breaker
```

Example:

```text
Attempt 1
   ↓
100 ms
   ↓
Attempt 2
   ↓
200 ms
   ↓
Attempt 3
   ↓
Stop
```

The actual values should be based on the system's latency and reliability requirements.

---

# 36. Timeout + Idempotency

Timeouts become especially important for financial operations.

Suppose:

```text
Payment request
      ↓
Bank
      ↓
Payment succeeds
      ↓
Response lost
```

Your service experiences:

```text
Timeout
```

It cannot safely assume:

```text
Payment failed
```

The payment may have succeeded.

Blindly retrying can cause:

```text
Duplicate payment
```

Therefore:

```text
Timeout
+
Retry
+
Idempotency key
```

must be designed together.

---

# 37. Cancellation in a Pipeline

Suppose:

```java
CompletableFuture<String> future =
        first()
                .thenCompose(this::second)
                .thenCompose(this::third);
```

If the caller no longer needs the result:

```java
future.cancel(true);
```

the future may become cancelled.

However, this should not be interpreted as:

```text
All underlying operations are definitely interrupted.
```

For robust cancellation, the underlying operations themselves need cancellation/cooperation mechanisms.

---

# 38. Cancellation of Blocking I/O

Consider:

```java
CompletableFuture.supplyAsync(() ->
        blockingDatabaseCall()
);
```

Calling:

```java
future.cancel(true);
```

does not guarantee that:

```text
blockingDatabaseCall()
```

immediately stops.

For real cancellation, the underlying client/library should support:

```text
query cancellation
socket cancellation
request cancellation
connection cancellation
```

where appropriate.

---

# 39. Cooperative Cancellation with Application Code

For CPU-bound loops, explicit checks can help:

```java
CompletableFuture<Result> future =
        CompletableFuture.supplyAsync(() -> {

            for (int i = 0; i < 1_000_000; i++) {

                if (Thread.currentThread().isInterrupted()) {
                    throw new CancellationException();
                }

                process(i);
            }

            return result;
        });
```

However, remember that cancellation of a `CompletableFuture` itself does not guarantee that the worker receives an interrupt.

The task must have an appropriate cancellation mechanism.

---

# 40. Explicit Cancellation Token Pattern

For complex workflows, an application-level cancellation signal can be useful.

Conceptually:

```text
Cancellation Token
       ↓
 ┌─────┼─────┐
 ↓     ↓     ↓
Task A Task B Task C
 ↓     ↓     ↓
check cancellation
```

Example:

```java
AtomicBoolean cancelled =
        new AtomicBoolean(false);

CompletableFuture<Void> future =
        CompletableFuture.runAsync(() -> {

            while (!cancelled.get()) {
                processNext();
            }
        });
```

Then:

```java
cancelled.set(true);
```

This is an application-level cooperative cancellation mechanism.

The exact implementation should be chosen based on the task and concurrency model.

---

# 41. Timeout and Cancellation State Model

A useful mental model is:

```text
                    CompletableFuture
                           │
                 ┌─────────┴─────────┐
                 │                   │
             completed            incomplete
                 │                   │
       ┌─────────┼─────────┐         │
       ↓         ↓         ↓         │
    success   failure  cancelled    │
                                     │
                              timeout policy
                                     │
                         ┌───────────┴───────────┐
                         ↓                       ↓
                    exceptional             fallback
```

---

# 42. `isDone()`, `isCancelled()`, `isCompletedExceptionally()`

Example:

```java
CompletableFuture<String> future =
        CompletableFuture.completedFuture("OK");
```

Then:

```text
isDone()                    → true
isCancelled()               → false
isCompletedExceptionally()  → false
```

For exceptional completion:

```text
isDone()                    → true
isCancelled()               → false
isCompletedExceptionally()  → true
```

For cancellation:

```text
isDone()                    → true
isCancelled()               → true
isCompletedExceptionally()  → true
```

This distinction is useful when debugging asynchronous workflows.

---

# 43. Timeout and Cancellation Comparison

| Concept                     | Timeout                 | Cancellation            |
| --------------------------- | ----------------------- | ----------------------- |
| Trigger                     | Deadline exceeded       | Explicit request        |
| Initiated by                | Time policy             | Caller/system           |
| Typical reason              | Too slow                | Result no longer needed |
| Future state                | Exceptional or fallback | Cancelled               |
| Stops underlying task?      | Not necessarily         | Not necessarily         |
| Requires cooperation?       | Often                   | Often                   |
| Can prevent resource waste? | Yes, if propagated      | Yes, if propagated      |
| Common API                  | `orTimeout()`           | `cancel()`              |

---

# 44. Common Mistake: Thinking Timeout Kills the Task

Incorrect:

```text
orTimeout()
    ↓
Thread killed
```

Correct mental model:

```text
orTimeout()
    ↓
CompletableFuture completion changes
```

The underlying operation may continue unless the lower-level operation supports cancellation/timeout.

---

# 45. Common Mistake: Using Huge Timeouts

Bad:

```java
.orTimeout(
        5,
        TimeUnit.MINUTES
);
```

for a request that should complete within:

```text
500 ms
```

Large timeouts allow slow work to occupy resources for too long.

Timeouts should be based on:

```text
SLO
Latency budget
Downstream behavior
Business requirements
Resource limits
```

---

# 46. Common Mistake: No Timeout at All

Bad:

```java
CompletableFuture<Response> response =
        callExternalServiceAsync();
```

if the underlying operation can wait indefinitely.

For production services, external calls should generally have explicit timeout behavior at the appropriate layers.

---

# 47. Common Mistake: Retrying Every Timeout

Bad:

```text
Timeout
 ↓
Retry
 ↓
Timeout
 ↓
Retry
 ↓
Retry forever
```

This can amplify failures.

Always define:

```text
maximum attempts
overall deadline
backoff
jitter
```

and ensure the operation is safe to retry.

---

# 48. Common Mistake: Using `completeOnTimeout()` for Critical Data

Example:

```java
payment.completeOnTimeout(
        SUCCESS,
        2,
        TimeUnit.SECONDS
);
```

This would be extremely dangerous if timeout means:

```text
"we don't know whether payment succeeded"
```

A timeout should not be converted into a successful business result unless that fallback is semantically correct.

---

# 49. Common Mistake: Ignoring Underlying Resource Timeouts

This:

```java
future.orTimeout(
        1,
        TimeUnit.SECONDS
);
```

does not automatically configure:

```text
HTTP connection timeout
HTTP read timeout
Database query timeout
Socket timeout
```

Each resource layer may need its own timeout configuration.

---

# 50. Production Timeout Hierarchy

A robust backend system often has multiple timeout boundaries:

```text
                Overall Request Deadline
                         │
                         ↓
                  API Service
                         │
              ┌──────────┴──────────┐
              ↓                     ↓
        Database Call          HTTP Call
              │                     │
        DB timeout             HTTP timeout
                                    │
                              ┌─────┴─────┐
                              ↓           ↓
                         Connect      Read timeout
                         timeout
```

`CompletableFuture` timeout is one layer in this hierarchy.

---

# 51. Example: Resilient Service Call

```java
CompletableFuture<Response> response =
        primaryService.callAsync()
                .orTimeout(
                        500,
                        TimeUnit.MILLISECONDS
                )
                .exceptionallyCompose(ex -> {

                    if (isTimeout(ex)) {
                        return backupService.callAsync()
                                .orTimeout(
                                        300,
                                        TimeUnit.MILLISECONDS
                                );
                    }

                    return CompletableFuture
                            .failedFuture(ex);
                });
```

Conceptually:

```text
Primary
  │
  ├── success ───────────────→ result
  │
  └── timeout
         ↓
      Backup
         │
         ├── success → result
         │
         └── timeout → failure
```

This pattern must be combined with:

```text
overall deadline
retry policy
idempotency
resource limits
observability
```

in a production system.

---

# 52. `failedFuture()`

Java also provides:

```java
CompletableFuture.failedFuture(
        exception
);
```

This is useful when you need to return an already exceptionally completed future.

Example:

```java
return CompletableFuture.failedFuture(
        new ServiceUnavailableException()
);
```

This is preferable to manually creating:

```java
CompletableFuture<T> future =
        new CompletableFuture<>();

future.completeExceptionally(ex);
```

when all you need is an already failed future.

---

# 53. Timeout and Exception Classification

A useful production helper might conceptually classify:

```text
TimeoutException
CancellationException
BusinessException
RetryableException
NonRetryableException
```

Example:

```java
if (isTimeout(ex)) {
    metrics.increment("timeout");
} else if (isCancellation(ex)) {
    metrics.increment("cancelled");
} else {
    metrics.increment("failure");
}
```

This makes observability and recovery decisions much clearer.

---

# 54. Interview Questions

## Basic

### 1. How do you add a timeout to a CompletableFuture?

Use:

```java
orTimeout()
```

or:

```java
completeOnTimeout()
```

depending on whether timeout should produce an exception or fallback value.

### 2. What does `orTimeout()` do?

It causes the future to complete exceptionally if it does not complete within the specified duration.

### 3. What does `completeOnTimeout()` do?

It completes the future normally with a specified fallback value when the timeout expires.

### 4. What is the difference between timeout and cancellation?

A timeout occurs because a deadline was exceeded. Cancellation is an explicit request that the result is no longer needed.

### 5. Does `cancel(true)` guarantee that the underlying task stops?

No.

---

# 55. Intermediate Interview Questions

### 1. What exception does `orTimeout()` produce?

It completes exceptionally with a `TimeoutException`.

### 2. Does `orTimeout()` interrupt the worker thread?

Not necessarily. The `CompletableFuture` timeout changes the future's completion state; it does not guarantee interruption of the underlying computation.

### 3. What happens to the underlying task after `completeOnTimeout()`?

The future can complete with the fallback value while the original computation may still be running.

### 4. Why can timeout without task cancellation be dangerous?

The caller may abandon the result while the underlying task continues consuming resources.

### 5. How would you handle an asynchronous fallback after timeout?

Use:

```java
exceptionallyCompose()
```

rather than blocking inside `exceptionally()`.

---

# 56. Advanced Interview Questions

### 1. Why is `CompletableFuture` timeout insufficient for distributed systems?

Because it controls the completion behavior of the future but does not automatically cancel every underlying resource operation.

A production timeout strategy must cover:

```text
Request
HTTP client
Connection
Socket/read
Database
Executor
Downstream service
```

### 2. How would you prevent cascading failures caused by slow dependencies?

Use combinations of:

```text
timeouts
deadlines
bounded concurrency
bulkheads
circuit breakers
limited retries
exponential backoff
jitter
fallbacks
load shedding
```

### 3. What is deadline propagation?

Passing the remaining time budget from one service to downstream services so that work stops when the original request's deadline expires.

### 4. Why is retrying a timed-out payment dangerous?

Because the original operation may have succeeded even though its response timed out. Retrying without idempotency can create duplicate transactions.

### 5. How would you design cancellation for a long-running CPU task?

Use cooperative cancellation, such as interruption checks or an application-level cancellation signal, and ensure the task exits safely.

### 6. What is the difference between future cancellation and task cancellation?

Future cancellation changes the state of the future. Task cancellation requires the underlying computation/executor/resource to actually stop or cooperate with the cancellation request.

---

# 57. SDE2/SDE3 Scenario

### Question

> Your service calls three downstream services in parallel. Each has a 500 ms timeout. What problems do you need to consider?

A strong answer should discuss:

```text
1. Independent asynchronous execution

2. Fan-out / fan-in

3. Per-dependency timeout

4. Overall request deadline

5. What happens when one dependency times out?

6. Partial response vs complete failure

7. Fallback strategy

8. Retry policy

9. Retry amplification

10. Idempotency

11. Connection pool exhaustion

12. Executor saturation

13. Cancellation of abandoned work

14. Observability

15. Downstream load

16. Deadline propagation
```

A good architecture might look like:

```text
                       Request
                          │
                  Overall Deadline
                          │
              ┌───────────┼───────────┐
              ↓           ↓           ↓
          Service A   Service B   Service C
          400 ms       300 ms       400 ms
              │           │           │
              └───────────┼───────────┘
                          ↓
                       Fan-In
                          ↓
                 Partial/Complete
                      Response
```

The important insight is:

> A timeout is not merely a timer on a `CompletableFuture`; it is part of the system's resource and failure-management strategy.

---

# 58. Key Takeaways

```text
1. orTimeout() converts an overdue operation into exceptional completion.

2. completeOnTimeout() provides a fallback value on timeout.

3. Timeout does not necessarily stop the underlying computation.

4. cancel() changes the CompletableFuture's cancellation state.

5. cancel(true) does not guarantee interruption of the underlying
   CompletableFuture task.

6. Java concurrency generally relies on cooperative cancellation.

7. isDone(), isCancelled(), and isCompletedExceptionally()
   represent different aspects of completion state.

8. A cancelled future is also done and exceptionally completed.

9. CompletableFuture timeout is only one layer of timeout handling.

10. HTTP, database, socket, connection, and executor timeouts may
    need independent configuration.

11. Timeout + retry can create retry storms.

12. Retry policies should include backoff, jitter, maximum attempts,
    and an overall deadline.

13. Retrying financial operations requires idempotency.

14. Asynchronous fallback should use exceptionallyCompose()
    instead of blocking with join().

15. Deadline propagation is important in distributed systems.

16. A timeout means "too slow", not necessarily "operation failed".

17. Cancellation means "the result is no longer wanted", not
    necessarily "the underlying computation has stopped".

18. Production timeout design must consider resource cleanup,
    downstream behavior, observability, and failure propagation.
```

---

# 59. Next Topic

The next file is:

```text
09-Asynchronous-Programming/
└── 05-Async-Programming-Patterns.md
```

It should bring the previous `CompletableFuture` concepts together and cover:

```text
Sequential Async Pipeline
Fan-Out / Fan-In
Parallel Service Calls
Async Aggregation
Primary / Fallback
Race / First-Response
Timeout + Fallback
Retry + Backoff
Async Batch Processing
Rate-Limited Async Execution
Bounded Concurrency
Async Pipeline
Error Boundaries
Cancellation Propagation
Production Async Service Design
```

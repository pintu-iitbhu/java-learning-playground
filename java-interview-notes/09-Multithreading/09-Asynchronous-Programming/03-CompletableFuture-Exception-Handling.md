# CompletableFuture Exception Handling

## 1. Overview

Asynchronous programming changes how exceptions are propagated and handled.

With normal synchronous code:

```java
try {
    String result = process();
} catch (Exception e) {
    handleError(e);
}
```

The exception travels through the current call stack.

With `CompletableFuture`, the computation may execute on another thread and the exception becomes part of the future's **completion state**.

Conceptually:

```text
CompletableFuture
       │
       ├── Successful completion
       │
       └── Exceptional completion
                 ↓
              Exception
```

The primary exception-handling APIs are:

```text
exceptionally()
handle()
whenComplete()
```

Understanding the difference between these three is essential for Java concurrency interviews.

---

# 2. Exceptional Completion

A `CompletableFuture` can complete in one of two broad ways:

```text
                 CompletableFuture
                        │
              ┌─────────┴─────────┐
              ↓                   ↓
         Normal result        Exception
              │                   │
          completed           exceptional
```

Example:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> {
            throw new RuntimeException("Database unavailable");
        });
```

The future does not contain a normal `String` result.

Instead:

```text
CompletableFuture<String>
        ↓
Exceptional Completion
        ↓
RuntimeException
```

You can check this using:

```java
future.isCompletedExceptionally();
```

---

# 3. Exception Inside a CompletableFuture Stage

Consider:

```java
CompletableFuture<Integer> future =
        CompletableFuture.supplyAsync(() -> 10)
                .thenApply(value -> {
                    throw new RuntimeException("Processing failed");
                });
```

Flow:

```text
supplyAsync()
      ↓
    10
      ↓
thenApply()
      ↓
  Exception
      ↓
Exceptional completion
```

The exception becomes part of the `CompletableFuture`.

---

# 4. Exceptions Are Propagated Through the Pipeline

Consider:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> "hello")
                .thenApply(value -> {
                    throw new RuntimeException("Failed");
                })
                .thenApply(String::toUpperCase)
                .thenApply(value -> value + "!");
```

Execution:

```text
supplyAsync()
      ↓
   "hello"
      ↓
thenApply()
      ↓
 EXCEPTION
      ↓
thenApply()
      X
thenApply()
      X
```

Once a stage completes exceptionally, normal dependent transformations are skipped until an exception-handling stage handles the failure.

---

# 5. `exceptionally()`

`exceptionally()` is used to **recover from an exception by providing a fallback result**.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> {
                    throw new RuntimeException("Failed");
                })
                .exceptionally(ex -> {
                    return "Fallback";
                });
```

Result:

```text
Original computation
       ↓
   Exception
       ↓
exceptionally()
       ↓
  "Fallback"
```

The resulting future completes normally with:

```text
"Fallback"
```

---

# 6. `exceptionally()` Mental Model

Think of:

```java
exceptionally()
```

as:

```text
If previous stage fails:
    return alternative value
```

Conceptually:

```text
Future<T>
   │
   ├── success ──→ continue normally
   │
   └── failure ──→ exceptionally()
                       ↓
                   fallback T
```

It is useful when the failure can be safely converted into an alternative result.

---

# 7. Example: Default Value

```java
CompletableFuture<String> userName =
        CompletableFuture
                .supplyAsync(() -> userService.getName())
                .exceptionally(ex -> "Unknown User");
```

If the service succeeds:

```text
"Pintu"
```

If it fails:

```text
"Unknown User"
```

This is appropriate only when the fallback is semantically valid.

---

# 8. `exceptionally()` Does Not Receive the Normal Result

The callback receives the exception:

```java
.exceptionally(ex -> {
    logError(ex);
    return "Fallback";
});
```

It is invoked for exceptional completion.

It does not receive the successful result.

Therefore:

```text
Success
   ↓
exceptionally()
   X

Failure
   ↓
exceptionally()
   ↓
fallback
```

---

# 9. `handle()`

`handle()` is more general than `exceptionally()`.

It receives:

```text
result
+
exception
```

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> "Hello")
                .handle((result, ex) -> {
                    if (ex != null) {
                        return "Fallback";
                    }

                    return result.toUpperCase();
                });
```

Conceptually:

```text
              Previous stage
                    │
             ┌──────┴──────┐
             ↓             ↓
          Success        Failure
             │             │
             ↓             ↓
          result          ex
             └──────┬──────┘
                    ↓
                 handle()
                    ↓
               new result
```

---

# 10. `handle()` Is Called for Both Success and Failure

This is the most important difference:

```text
exceptionally()
    → only handles failure

handle()
    → handles success AND failure
```

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> "hello")
                .handle((result, ex) -> {

                    if (ex != null) {
                        return "ERROR";
                    }

                    return result.toUpperCase();
                });
```

Successful path:

```text
"hello"
   ↓
handle()
   ↓
"HELLO"
```

Failure path:

```text
Exception
   ↓
handle()
   ↓
"ERROR"
```

---

# 11. `handle()` Parameters

The callback has the form:

```java
(result, exception) -> ...
```

Example:

```java
.handle((result, ex) -> {
    if (ex != null) {
        // failure
    }

    // success
});
```

Important:

```text
Success:
result != null
ex == null

Failure:
ex != null
result == null
```

However, do not rely blindly on `result == null` to determine failure because a successful computation can legitimately return `null`.

Use:

```java
ex != null
```

to identify exceptional completion.

---

# 12. `whenComplete()`

`whenComplete()` is used when you want to **observe the completion** of a stage without normally transforming its result.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> "Hello")
                .whenComplete((result, ex) -> {

                    if (ex != null) {
                        System.out.println(
                                "Failed: " + ex
                        );
                    } else {
                        System.out.println(
                                "Result: " + result
                        );
                    }
                });
```

It receives:

```text
result
exception
```

just like `handle()`.

But its primary purpose is observation rather than recovery/transformation.

---

# 13. `handle()` vs `whenComplete()`

This is another important interview question.

### `handle()`

```text
Observe
   +
Transform
   +
Recover
```

### `whenComplete()`

```text
Observe
   +
Side effect
```

Example:

```java
.handle((result, ex) -> {
    if (ex != null) {
        return "Fallback";
    }

    return result;
});
```

The `handle()` stage can produce a new result.

Whereas:

```java
.whenComplete((result, ex) -> {
    log(result, ex);
});
```

is primarily for observing completion.

---

# 14. Comparison: exceptionally vs handle vs whenComplete

| API               | Success        | Failure  | Can transform/recover? | Typical purpose         |
| ----------------- | -------------- | -------- | ---------------------- | ----------------------- |
| `exceptionally()` | Passes through | Handles  | Yes                    | Fallback                |
| `handle()`        | Handles        | Handles  | Yes                    | Transform/recover       |
| `whenComplete()`  | Observes       | Observes | No*                    | Logging/metrics/cleanup |

`whenComplete()` returns a new `CompletableFuture`, but the callback itself does not provide a replacement result. If the callback throws, the resulting stage can become exceptional.

---

# 15. Simple Decision Rule

Use:

```text
Need fallback only?
    ↓
exceptionally()
```

Use:

```text
Need to process both success and failure
and produce a new result?
    ↓
handle()
```

Use:

```text
Need logging, metrics, tracing, cleanup,
or observation?
    ↓
whenComplete()
```

---

# 16. `exceptionally()` Example

```java
CompletableFuture<Integer> future =
        CompletableFuture
                .supplyAsync(() -> 100)
                .thenApply(value -> {
                    if (value > 50) {
                        throw new RuntimeException(
                                "Value too high"
                        );
                    }

                    return value * 2;
                })
                .exceptionally(ex -> {
                    System.out.println(
                            "Error: " + ex.getMessage()
                    );

                    return 0;
                });
```

Flow:

```text
100
 ↓
validation
 ↓
Exception
 ↓
exceptionally()
 ↓
0
```

---

# 17. `handle()` Example

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> fetchUser())
                .handle((user, ex) -> {

                    if (ex != null) {
                        return "Guest";
                    }

                    return user.toUpperCase();
                });
```

Both paths are handled:

```text
Success
   ↓
uppercase
   ↓
result


Failure
   ↓
Guest
```

---

# 18. `whenComplete()` Example

Use `whenComplete()` for observability:

```java
CompletableFuture<User> future =
        getUserAsync()
                .whenComplete((user, ex) -> {

                    if (ex != null) {
                        metrics.increment(
                                "user.fetch.failure"
                        );

                        logger.error(
                                "Failed to fetch user",
                                ex
                        );
                    } else {
                        metrics.increment(
                                "user.fetch.success"
                        );
                    }
                });
```

The business result is not replaced by the logging callback.

This makes `whenComplete()` useful for:

* Logging
* Metrics
* Tracing
* Auditing
* Cleanup
* Observability

---

# 19. Exception Propagation

Consider:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> {
                    throw new RuntimeException("A");
                })
                .thenApply(value -> "B")
                .thenApply(value -> "C");
```

Flow:

```text
A
↓
Exception
↓
B skipped
↓
C skipped
```

The final future is exceptionally completed.

---

# 20. Recovery in the Middle of a Pipeline

Exception handling can recover the pipeline.

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> {
                    throw new RuntimeException("Failed");
                })
                .exceptionally(ex -> "Fallback")
                .thenApply(String::toUpperCase);
```

Flow:

```text
Exception
    ↓
exceptionally()
    ↓
"Fallback"
    ↓
thenApply()
    ↓
"FALLBACK"
```

Once `exceptionally()` successfully recovers the computation, downstream stages can continue normally.

---

# 21. Recovery Does Not Mean the Original Operation Succeeded

Consider:

```java
.exceptionally(ex -> "DEFAULT")
```

The final future may complete normally.

But that does not mean the original operation succeeded.

There are two different concepts:

```text
Original operation
        ↓
      FAILED
        ↓
    Recovery
        ↓
Final future
        ↓
   SUCCESSFUL
```

This distinction is important for monitoring and business logic.

---

# 22. Rethrowing an Exception

Sometimes you want to log an exception but keep the pipeline failed.

Do not return a normal fallback:

```java
.exceptionally(ex -> {
    log.error("Failure", ex);
    return null;
});
```

That converts failure into successful completion with `null`.

Instead, rethrow:

```java
.exceptionally(ex -> {
    log.error("Failure", ex);

    throw new CompletionException(ex);
});
```

Now:

```text
Failure
   ↓
log
   ↓
Failure remains
```

---

# 23. `CompletionException`

When asynchronous computation fails, exceptions may be wrapped in:

```java
CompletionException
```

For example:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> {
            throw new IllegalStateException(
                    "Database failed"
            );
        });

try {
    future.join();
} catch (CompletionException ex) {
    Throwable cause = ex.getCause();

    System.out.println(cause);
}
```

Conceptually:

```text
CompletionException
        ↓
IllegalStateException
```

The exact wrapper behavior depends on how the future is observed and completed, so always inspect the cause when appropriate.

---

# 24. `get()` vs `join()` Exception Behavior

Suppose:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> {
            throw new RuntimeException("Failed");
        });
```

Using:

```java
future.get();
```

typically results in:

```text
ExecutionException
      ↓
cause
```

Using:

```java
future.join();
```

typically results in:

```text
CompletionException
      ↓
cause
```

Comparison:

| API      | Exceptional wrapper   |
| -------- | --------------------- |
| `get()`  | `ExecutionException`  |
| `join()` | `CompletionException` |

Both preserve the underlying cause.

---

# 25. Exception Propagation Through `thenCompose()`

Suppose:

```java
CompletableFuture<User> future =
        getUserAsync()
                .thenCompose(user ->
                        getAccountAsync(user)
                );
```

If `getUserAsync()` fails:

```text
getUserAsync()
      ↓
Exception
      ↓
thenCompose()
      X
```

If `getUserAsync()` succeeds but `getAccountAsync()` fails:

```text
getUserAsync()
      ↓
User
      ↓
getAccountAsync()
      ↓
Exception
```

The resulting `CompletableFuture` is exceptionally completed.

---

# 26. Exception Propagation Through `thenCombine()`

Suppose:

```java
CompletableFuture<User> user =
        getUserAsync();

CompletableFuture<Account> account =
        getAccountAsync();

CompletableFuture<Response> result =
        user.thenCombine(
                account,
                (u, a) -> buildResponse(u, a)
        );
```

If either participating future fails, the combined computation cannot normally produce the combined result.

Conceptually:

```text
User ────────┐
             ├── thenCombine()
Account ─────┘
       │
       └── if required stage fails
                ↓
          exceptional result
```

The exact completion timing and behavior can matter when multiple operations fail, so production code should avoid assuming that the combined future exposes every underlying failure automatically.

---

# 27. Exception Handling with `allOf()`

Consider:

```java
CompletableFuture<Void> all =
        CompletableFuture.allOf(
                future1,
                future2,
                future3
        );
```

If one or more futures fail, the `all` future can complete exceptionally.

You can handle it:

```java
all.exceptionally(ex -> {
    logger.error(
            "One or more operations failed",
            ex
    );

    return null;
});
```

Important:

```text
allOf()
```

does not automatically give you a complete list of every exception from every child future.

If you need detailed per-task results, inspect the individual futures or design an explicit result model.

---

# 28. Per-Future Error Handling with `allOf()`

Suppose:

```java
CompletableFuture<Result> a =
        callA()
                .exceptionally(ex ->
                        fallbackA()
                );

CompletableFuture<Result> b =
        callB()
                .exceptionally(ex ->
                        fallbackB()
                );

CompletableFuture<Result> c =
        callC()
                .exceptionally(ex ->
                        fallbackC()
                );

CompletableFuture<Void> all =
        CompletableFuture.allOf(a, b, c);
```

Now each operation has its own recovery strategy.

Flow:

```text
A ──→ success/fallback ──┐
B ──→ success/fallback ──┼── allOf()
C ──→ success/fallback ──┘
```

This is often more useful than applying one generic fallback to the entire aggregation.

---

# 29. Per-Stage vs Global Error Handling

There are two common strategies.

## Per-stage handling

```java
callUser()
    .exceptionally(ex -> fallbackUser());

callAccount()
    .exceptionally(ex -> fallbackAccount());
```

Use when each dependency has a different recovery strategy.

---

## Global handling

```java
callUser()
    .thenCompose(...)
    .thenApply(...)
    .exceptionally(ex -> fallbackResponse());
```

Use when the entire workflow has one final fallback.

Conceptually:

```text
Per-stage:

A ──→ recovery
B ──→ recovery
C ──→ recovery


Global:

A
 ↓
B
 ↓
C
 ↓
one recovery
```

---

# 30. Where Should Exception Handling Be Placed?

Consider:

```java
getUserAsync()
        .thenCompose(user ->
                getAccountAsync(user)
        )
        .thenApply(account ->
                transform(account)
        )
        .exceptionally(ex ->
                fallback()
        );
```

The final `exceptionally()` can handle failures propagated from the preceding pipeline.

This creates a boundary:

```text
User
 ↓
Account
 ↓
Transform
 ↓
Error Boundary
 ↓
Fallback
```

A useful architectural approach is to define clear **error boundaries** rather than attaching `exceptionally()` to every single stage without a reason.

---

# 31. `whenComplete()` Does Not Normally Recover

Consider:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> {
                    throw new RuntimeException("Failed");
                })
                .whenComplete((result, ex) -> {
                    System.out.println(
                            "Logging failure"
                    );
                });
```

The logging callback executes.

But the resulting future remains exceptionally completed.

Conceptually:

```text
Exception
   ↓
whenComplete()
   ↓
log
   ↓
Exception remains
```

This makes it suitable for observation rather than recovery.

---

# 32. `whenComplete()` Can Still Affect Completion If Its Callback Throws

Consider:

```java
.whenComplete((result, ex) -> {
    throw new RuntimeException("Logging failed");
});
```

The callback itself throws.

The resulting stage can therefore complete exceptionally.

This is one reason observability callbacks should be carefully written.

For example:

```java
.whenComplete((result, ex) -> {
    try {
        metrics.record(result, ex);
    } catch (Exception metricsError) {
        logger.error(
                "Metrics recording failed",
                metricsError
        );
    }
});
```

The exact error-isolation strategy should depend on the criticality of the callback.

---

# 33. `handle()` Can Accidentally Hide Failures

Consider:

```java
.handle((result, ex) -> {
    if (ex != null) {
        return null;
    }

    return result;
});
```

The original failure has now been converted into a normal completion with `null`.

This may be dangerous.

The downstream code can no longer distinguish:

```text
Successful null
```

from:

```text
Recovered failure
```

unless additional information is retained.

Better:

```java
.handle((result, ex) -> {
    if (ex != null) {
        return Response.failure(ex);
    }

    return Response.success(result);
});
```

Explicit result types are often safer for business workflows.

---

# 34. Business Exception vs Technical Exception

In production systems, not every exception should be treated identically.

For example:

```text
Business failure:
InsufficientBalanceException

Technical failure:
DatabaseTimeoutException

Infrastructure failure:
ServiceUnavailableException

Programming error:
NullPointerException
```

A useful design is:

```text
Business exception
    ↓
Convert to business response

Transient technical failure
    ↓
Retry / fallback / timeout

Permanent technical failure
    ↓
Fail request

Programming bug
    ↓
Log + investigate
```

`CompletableFuture` provides the mechanics, but the recovery policy is a business/system-design decision.

---

# 35. Exception Handling with Retries

A simple retry pattern can be built around asynchronous operations.

Conceptually:

```text
Call
 ↓
Failure
 ↓
Retry?
 ├── Yes → Call again
 └── No  → Fail
```

Avoid blindly retrying:

```java
.exceptionally(ex ->
        callAgain()
);
```

because this can create:

* Retry storms
* Duplicate operations
* Increased downstream load
* Cascading failures

Retries should consider:

```text
Timeout
Backoff
Jitter
Idempotency
Maximum attempts
Exception type
Downstream capacity
```

Retry design should be treated as a separate resilience concern.

---

# 36. Exception Handling and Idempotency

This is especially important for backend systems.

Suppose:

```text
Payment request
     ↓
Payment service
     ↓
Database update
     ↓
Network timeout
```

The client may not know whether the operation succeeded.

Blindly retrying:

```text
Payment
 ↓
Retry
```

could create a duplicate transaction.

Therefore:

```text
Async exception handling
        +
Timeout handling
        +
Retry policy
        +
Idempotency
```

must be considered together.

---

# 37. Exception Handling with Timeouts

Timeouts can be treated as another form of exceptional completion.

For example:

```java
future.orTimeout(
        2,
        TimeUnit.SECONDS
);
```

If the operation does not complete within the specified time, the future is completed exceptionally.

Another option:

```java
future.completeOnTimeout(
        "Fallback",
        2,
        TimeUnit.SECONDS
);
```

This provides a fallback value instead of propagating a timeout failure.

Detailed timeout behavior belongs in:

```text
04-CompletableFuture-Timeouts-and-Cancellation.md
```

---

# 38. Exception Handling with Cancellation

Cancellation is different from ordinary application failure.

Conceptually:

```text
Future
  │
  ├── Success
  ├── Failure
  └── Cancellation
```

You can inspect:

```java
future.isCancelled();
```

and:

```java
future.isCompletedExceptionally();
```

Cancellation may also appear as exceptional completion from the perspective of dependent stages.

Therefore, production code should distinguish:

```text
Business failure
Technical failure
Timeout
Cancellation
```

when the distinction matters.

---

# 39. `exceptionally()` vs `handle()`

Consider:

```java
future.exceptionally(ex -> fallback());
```

This says:

> "Only do something if the previous stage failed."

Whereas:

```java
future.handle((result, ex) -> {
    if (ex != null) {
        return fallback();
    }

    return transform(result);
});
```

says:

> "Regardless of success or failure, produce the next result."

---

# 40. `handle()` vs `whenComplete()`

Both receive:

```java
(result, ex)
```

But their intent differs.

### `handle()`

```java
.handle((result, ex) -> {
    // produce next result
    return ...
});
```

### `whenComplete()`

```java
.whenComplete((result, ex) -> {
    // observe
});
```

Mental model:

```text
handle()
    → "What should the next stage receive?"

whenComplete()
    → "I want to know what happened."
```

---

# 41. A Complete Example

Consider a user profile service:

```java
CompletableFuture<UserProfile> future =
        userService.getUserAsync(userId)
                .thenCompose(
                        user -> profileService
                                .getProfileAsync(user)
                )
                .thenApply(
                        profile -> enrichProfile(profile)
                )
                .whenComplete(
                        (profile, ex) -> {

                            if (ex != null) {
                                logger.error(
                                        "Profile pipeline failed",
                                        ex
                                );
                            } else {
                                metrics.increment(
                                        "profile.success"
                                );
                            }
                        }
                )
                .exceptionally(
                        ex -> createFallbackProfile()
                );
```

Pipeline:

```text
getUserAsync()
      ↓
getProfileAsync()
      ↓
enrichProfile()
      ↓
whenComplete()
      ↓
exceptionally()
      ↓
fallback if necessary
```

This demonstrates:

```text
Composition
+
Observation
+
Recovery
```

---

# 42. A Better Production Pattern

A common pattern is:

```java
CompletableFuture<Response> future =
        executeWorkflow()
                .whenComplete((result, ex) -> {
                    recordMetrics(result, ex);
                })
                .exceptionally(ex -> {
                    return createFallbackResponse(ex);
                });
```

Conceptually:

```text
Workflow
   ↓
Observation
   ↓
Failure?
   ↓
Fallback
```

Keep business recovery separate from observability where possible.

---

# 43. Avoid Swallowing Exceptions

Bad:

```java
.exceptionally(ex -> {
    logger.error("Something failed", ex);
    return null;
});
```

Potential problem:

```text
Original failure
      ↓
swallowed
      ↓
null
      ↓
downstream NPE / incorrect behavior
```

Better:

```java
.exceptionally(ex -> {
    logger.error("Something failed", ex);
    return createExplicitFallback();
});
```

or rethrow:

```java
.exceptionally(ex -> {
    logger.error("Something failed", ex);
    throw new CompletionException(ex);
});
```

---

# 44. Avoid Logging the Same Exception Everywhere

Consider:

```java
stage1
    .whenComplete(logError)
    .thenCompose(...)
    .whenComplete(logError)
    .thenApply(...)
    .whenComplete(logError);
```

A single failure may be logged multiple times.

This can create noisy logs.

Prefer clear ownership:

```text
Low-level service
    → add technical context

Workflow boundary
    → log final failure

Global request boundary
    → generate response
```

The exact strategy depends on the application's logging architecture.

---

# 45. Exception Handling Decision Tree

```text
Previous CompletableFuture
          │
          ↓
       Failure?
       /      \
     No        Yes
     │          │
     │          ├── Need fallback?
     │          │       ↓
     │          │  exceptionally()
     │          │
     │          ├── Need success + failure
     │          │   transformed?
     │          │       ↓
     │          │     handle()
     │          │
     │          └── Only observe/log/metrics?
     │                  ↓
     │             whenComplete()
     │
     ↓
continue
```

---

# 46. Exception Handling Cheat Sheet

```text
exceptionally()
    Failure → fallback value

handle()
    Success + Failure → new result

whenComplete()
    Success + Failure → observe completion

get()
    Blocking
    Failure → ExecutionException

join()
    Blocking
    Failure → CompletionException

completeExceptionally()
    Manually complete with failure

isCompletedExceptionally()
    Check exceptional completion

isCancelled()
    Check cancellation
```

---

# 47. Comparison Table

| Feature                        | `exceptionally()` | `handle()`         | `whenComplete()` |
| ------------------------------ | ----------------- | ------------------ | ---------------- |
| Receives result                | No                | Yes                | Yes              |
| Receives exception             | Yes               | Yes                | Yes              |
| Runs on success                | No                | Yes                | Yes              |
| Runs on failure                | Yes               | Yes                | Yes              |
| Can produce replacement result | Yes               | Yes                | No               |
| Typical use                    | Recovery          | Transform/recovery | Observation      |
| Logging                        | Possible          | Possible           | Ideal            |
| Metrics                        | Possible          | Possible           | Ideal            |
| Fallback                       | Ideal             | Yes                | Not its purpose  |

---

# 48. Common Mistakes

## Mistake 1: Treating `whenComplete()` as recovery

Incorrect assumption:

```java
.whenComplete((result, ex) -> {
    if (ex != null) {
        return fallback;
    }
});
```

`whenComplete()` is not the API for returning a fallback value.

Use:

```java
.exceptionally(...)
```

or:

```java
.handle(...)
```

---

## Mistake 2: Using `handle()` when only failure handling is required

If you don't care about successful completion:

```java
exceptionally()
```

is usually clearer than:

```java
handle()
```

---

## Mistake 3: Returning `null` as a generic fallback

This can hide failures and create downstream bugs.

Prefer an explicit fallback or rethrow.

---

## Mistake 4: Assuming `exceptionally()` catches exceptions thrown after it

Consider:

```java
future
    .exceptionally(ex -> fallback())
    .thenApply(value -> {
        throw new RuntimeException("New failure");
    });
```

The first `exceptionally()` cannot handle an exception created by a later stage.

Exception handlers only observe failures from the stages on which they depend and earlier stages in that chain.

---

## Mistake 5: Blocking inside an exception handler

Avoid:

```java
.exceptionally(ex -> {
    return anotherFuture.join();
});
```

This can introduce blocking into an asynchronous pipeline.

Prefer composing asynchronous recovery:

```java
.exceptionallyCompose(ex ->
        getFallbackAsync()
);
```

---

# 49. `exceptionallyCompose()`

For asynchronous recovery, Java provides:

```java
exceptionallyCompose()
```

Example:

```java
CompletableFuture<User> future =
        getUserAsync()
                .exceptionallyCompose(ex ->
                        getCachedUserAsync()
                );
```

Flow:

```text
getUserAsync()
      ↓
   failure
      ↓
exceptionallyCompose()
      ↓
getCachedUserAsync()
      ↓
User
```

This is analogous to:

```text
exceptionally()
      → synchronous fallback value

exceptionallyCompose()
      → asynchronous fallback operation
```

This is particularly useful when recovery itself requires an asynchronous operation.

---

# 50. `exceptionallyCompose()` vs `exceptionally()`

| API                      | Fallback returns     |
| ------------------------ | -------------------- |
| `exceptionally()`        | `T`                  |
| `exceptionallyCompose()` | `CompletionStage<T>` |

Example:

```java
.exceptionally(ex ->
        cachedValue
)
```

versus:

```java
.exceptionallyCompose(ex ->
        fetchFromBackupAsync()
)
```

The second one keeps the recovery path asynchronous.

---

# 51. Asynchronous Recovery Pattern

Consider a primary service and cache fallback:

```text
Primary Service
      ↓
    Failure
      ↓
   Cache
      ↓
   Result
```

Implementation:

```java
CompletableFuture<User> user =
        primaryService.getUserAsync(userId)
                .exceptionallyCompose(
                        ex -> cacheService
                                .getUserAsync(userId)
                );
```

This is preferable to:

```java
.exceptionally(ex ->
        cacheService.getUserAsync(userId).join()
)
```

because the latter introduces blocking.

---

# 52. Production Error-Handling Strategy

A robust asynchronous workflow should explicitly define:

```text
1. Which failures are expected?

2. Which failures are retryable?

3. Which failures are permanent?

4. What is the fallback?

5. Is the fallback synchronous or asynchronous?

6. Should the failure be logged?

7. Should metrics be emitted?

8. Should tracing capture the exception?

9. Should the request fail?

10. Is the operation idempotent?

11. Is there a timeout?

12. What happens when cancellation occurs?
```

`CompletableFuture` provides APIs for implementing these behaviors, but it does not automatically choose the correct business policy.

---

# 53. Interview Questions

## Basic

### 1. How does CompletableFuture handle exceptions?

Exceptions are represented as exceptional completion of the future.

### 2. What does `exceptionally()` do?

It handles exceptional completion and can provide a fallback result.

### 3. What does `handle()` do?

It receives both the result and exception and can produce a new result for either success or failure.

### 4. What does `whenComplete()` do?

It observes successful or exceptional completion and is commonly used for logging, metrics, tracing, and cleanup.

### 5. What is the difference between `get()` and `join()`?

Both block, but `get()` typically throws checked `ExecutionException`, while `join()` throws unchecked `CompletionException` for exceptional completion.

---

# 54. Intermediate Interview Questions

### 1. `exceptionally()` vs `handle()`?

```text
exceptionally()
    → failure handling

handle()
    → success + failure handling
```

### 2. `handle()` vs `whenComplete()`?

```text
handle()
    → transforms/replaces result

whenComplete()
    → observes completion
```

### 3. Does `whenComplete()` recover from an exception?

No. Its callback observes the completion; the original exceptional state normally remains.

### 4. How can you keep a CompletableFuture exceptionally completed after logging?

Rethrow from the handler:

```java
.exceptionally(ex -> {
    log.error("Failure", ex);
    throw new CompletionException(ex);
});
```

### 5. How do you perform asynchronous fallback?

Use:

```java
exceptionallyCompose()
```

rather than blocking inside `exceptionally()`.

---

# 55. Advanced Interview Questions

### 1. How are exceptions propagated through a CompletableFuture chain?

An exceptional completion propagates to dependent stages. Normal transformations generally do not execute until the failure is handled or recovered.

### 2. What happens if `thenApply()` throws an exception?

The resulting `CompletableFuture` completes exceptionally.

### 3. Can an exception handler itself fail?

Yes.

For example:

```java
.exceptionally(ex -> {
    throw new RuntimeException("Recovery failed");
});
```

The resulting stage remains exceptionally completed.

### 4. What happens if `whenComplete()` throws?

The resulting stage can become exceptionally completed with the failure from the callback, depending on the prior completion state and exception involved.

### 5. How do you handle errors from multiple futures?

Use per-future recovery when each operation has its own fallback, or handle the aggregated workflow when the entire operation shares one failure policy.

### 6. Why is returning `null` from `exceptionally()` dangerous?

It converts an exceptional completion into a successful completion with `null`, potentially hiding the original failure.

### 7. How would you implement a primary-service + cache fallback?

Use asynchronous composition:

```java
primaryCall()
    .exceptionallyCompose(ex ->
        cacheCall()
    );
```

---

# 56. Real-World Backend Pattern

A production-style workflow might look like:

```java
CompletableFuture<Response> response =
        serviceA.callAsync()
                .thenCompose(resultA ->
                        serviceB.callAsync(resultA)
                )
                .thenCombine(
                        serviceC.callAsync(),
                        (resultB, resultC) ->
                                buildResponse(
                                        resultB,
                                        resultC
                                )
                )
                .whenComplete(
                        (result, ex) -> {
                            recordMetrics(result, ex);
                        }
                )
                .exceptionally(
                        ex -> createFallbackResponse(ex)
                );
```

Conceptually:

```text
                Service A
                    ↓
                Service B
                    │
                    ├──────────────┐
                    │              │
                    │          Service C
                    │              │
                    └──────┬───────┘
                           ↓
                       Combine
                           ↓
                     Build Response
                           ↓
                      Observability
                           ↓
                        Recovery
```

This pattern combines:

```text
thenCompose()
thenCombine()
whenComplete()
exceptionally()
```

into a single asynchronous workflow.

---

# 57. Key Takeaways

```text
1. CompletableFuture represents exceptions as exceptional completion.

2. An exception in one stage can propagate through dependent stages.

3. exceptionally() is primarily for fallback/recovery.

4. handle() receives both result and exception.

5. handle() can transform success or recover from failure.

6. whenComplete() is primarily for observation.

7. whenComplete() is useful for logging, metrics, tracing,
   auditing, and cleanup.

8. get() typically wraps failures in ExecutionException.

9. join() typically wraps failures in CompletionException.

10. Returning null from an exception handler can hide failures.

11. Rethrow with CompletionException when the pipeline should
    remain failed.

12. exceptionallyCompose() is useful when fallback itself
    is asynchronous.

13. allOf() does not automatically aggregate every underlying
    exception into one collection.

14. Per-stage recovery and global recovery serve different purposes.

15. Timeout, cancellation, retry, and idempotency should be considered
    together with asynchronous exception handling.

16. Error handling is not just an API problem; it is a
    business and distributed-system design problem.
```

---

# 58. Next Topic

The next file in this section is:

```text
09-Asynchronous-Programming/
└── 04-CompletableFuture-Timeouts-and-Cancellation.md
```

It should cover:

```text
orTimeout()
completeOnTimeout()
TimeoutException
Cancellation
cancel()
isCancelled()
isDone()
Cancellation propagation
Timeout vs cancellation
Cooperative cancellation
Interrupt behavior
Fallback after timeout
Retry + timeout interaction
Deadline propagation
Production timeout patterns
```

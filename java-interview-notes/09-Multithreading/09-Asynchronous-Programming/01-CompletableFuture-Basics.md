# CompletableFuture Basics

## 1. Overview

`CompletableFuture` is a Java API for writing **asynchronous, non-blocking, and composable computations**.

It was introduced in **Java 8** as part of `java.util.concurrent`.

Unlike a traditional `Future`, `CompletableFuture` allows us to:

* Execute tasks asynchronously
* Represent the result of an asynchronous computation
* Chain multiple asynchronous operations
* Combine independent asynchronous operations
* Handle exceptions
* Transform results
* React when a computation completes
* Explicitly complete a computation
* Compose complex asynchronous workflows

The key idea is:

```text
Traditional Future:

submit task
    ↓
Future
    ↓
get()
    ↓
BLOCKING
```

Whereas:

```text
CompletableFuture:

start task
    ↓
CompletableFuture
    ↓
continuation
    ↓
continuation
    ↓
result
```

The caller does not necessarily need to block while waiting for the result.

---

# 2. Why CompletableFuture?

Consider a normal synchronous program:

```java
String user = getUser();
Account account = getAccount(user);
Balance balance = getBalance(account);

System.out.println(balance);
```

Execution is sequential:

```text
getUser()
   ↓
getAccount()
   ↓
getBalance()
   ↓
print
```

If each operation performs I/O, the calling thread may spend significant time waiting.

With asynchronous programming:

```text
getUser()
   ↓
getAccount()
   ↓
getBalance()
   ↓
process result
```

the operations can be represented as asynchronous stages.

For independent operations:

```text
          ┌── getUser()
          │
Request ──┤
          ├── getAccount()
          │
          └── getOffers()
                   ↓
              combine results
```

This can improve resource utilization and make complex asynchronous workflows easier to express.

---

# 3. CompletableFuture Package

The main class is:

```java
java.util.concurrent.CompletableFuture
```

It implements:

```java
Future<T>
CompletionStage<T>
```

Conceptually:

```text
Future
  │
  └── CompletableFuture
          │
          └── CompletionStage
```

`Future` provides basic asynchronous result handling.

`CompletionStage` provides asynchronous composition.

`CompletableFuture` provides both.

---

# 4. Future vs CompletableFuture

## Future

A traditional `Future` represents the result of an asynchronous computation.

Example:

```java
ExecutorService executor = Executors.newFixedThreadPool(4);

Future<String> future =
        executor.submit(() -> "Hello");

String result = future.get();
```

The problem is that:

```java
future.get();
```

is blocking.

The caller has to wait until the computation finishes.

---

## CompletableFuture

With `CompletableFuture`:

```java
CompletableFuture
        .supplyAsync(() -> "Hello")
        .thenApply(String::toUpperCase)
        .thenAccept(System.out::println);
```

The operations can be composed without explicitly blocking between every stage.

---

# 5. Creating a CompletableFuture

There are several important ways to create one.

---

## 5.1 `completedFuture()`

Creates an already completed future.

```java
CompletableFuture<String> future =
        CompletableFuture.completedFuture("Hello");
```

State:

```text
CompletableFuture
       ↓
   COMPLETED
       ↓
   "Hello"
```

Useful when a method needs to return a `CompletableFuture` but the result is already available.

Example:

```java
public CompletableFuture<String> getCachedValue() {
    String value = cache.get("key");

    return CompletableFuture.completedFuture(value);
}
```

---

# 6. `runAsync()`

`runAsync()` is used when an asynchronous task **does not return a result**.

```java
CompletableFuture<Void> future =
        CompletableFuture.runAsync(() -> {
            System.out.println("Running asynchronously");
        });
```

The task returns:

```text
Void
```

because there is no result.

Conceptually:

```text
runAsync()
    ↓
Runnable
    ↓
CompletableFuture<Void>
```

---

## Example

```java
CompletableFuture<Void> future =
        CompletableFuture.runAsync(() -> {
            System.out.println("Processing payment");
        });
```

---

# 7. `supplyAsync()`

`supplyAsync()` is used when an asynchronous task **returns a result**.

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> {
            return "Hello";
        });
```

Conceptually:

```text
supplyAsync()
     ↓
Supplier<T>
     ↓
CompletableFuture<T>
```

Example:

```java
CompletableFuture<Integer> future =
        CompletableFuture.supplyAsync(() -> 10 + 20);
```

The future eventually contains:

```text
30
```

---

# 8. `runAsync()` vs `supplyAsync()`

| Method          | Functional Interface | Result |
| --------------- | -------------------- | ------ |
| `runAsync()`    | `Runnable`           | `Void` |
| `supplyAsync()` | `Supplier<T>`        | `T`    |

Example:

```java
CompletableFuture<Void> f1 =
        CompletableFuture.runAsync(() -> {
            System.out.println("Task");
        });
```

```java
CompletableFuture<String> f2 =
        CompletableFuture.supplyAsync(() -> {
            return "Result";
        });
```

Remember:

```text
No result
    → runAsync()

Has result
    → supplyAsync()
```

---

# 9. Default Executor

When using:

```java
CompletableFuture.supplyAsync(() -> {
    return "Hello";
});
```

without specifying an executor, Java uses the default asynchronous execution facility.

For ordinary `CompletableFuture` asynchronous methods, this is generally the:

```java
ForkJoinPool.commonPool()
```

Conceptually:

```text
supplyAsync()
     ↓
default executor
     ↓
ForkJoinPool.commonPool()
     ↓
worker thread
```

This is important in production systems because blindly using the common pool for blocking I/O can create performance problems.

---

# 10. Providing a Custom Executor

You can explicitly provide an executor.

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);

CompletableFuture<String> future =
        CompletableFuture.supplyAsync(
                () -> fetchData(),
                executor
        );
```

Now:

```text
supplyAsync()
      ↓
custom executor
      ↓
your thread pool
```

This gives better control over:

* Thread count
* Thread naming
* Isolation
* Resource usage
* Blocking workloads
* Production behavior

Example:

```java
ExecutorService paymentExecutor =
        Executors.newFixedThreadPool(20);

CompletableFuture<Payment> future =
        CompletableFuture.supplyAsync(
                () -> paymentService.process(),
                paymentExecutor
        );
```

---

# 11. CompletableFuture State

A `CompletableFuture` represents an asynchronous computation.

Conceptually it can be:

```text
NOT COMPLETED
      │
      ├───────────────┐
      ↓               ↓
 COMPLETED         FAILED
      │               │
      ↓               ↓
  Result           Exception
```

It can also be explicitly cancelled.

The important states are:

```text
Incomplete
    ↓
Success
    or
Exception
    or
Cancellation
```

---

# 12. Getting the Result

Although `CompletableFuture` encourages asynchronous composition, it still supports blocking retrieval.

## `get()`

```java
String result = future.get();
```

`get()` blocks until the computation completes.

It throws checked exceptions such as:

```text
InterruptedException
ExecutionException
```

---

# 13. `join()`

`join()` also waits for completion.

```java
String result = future.join();
```

Unlike `get()`, it does not require checked exception handling.

Instead, failures are generally represented through:

```java
CompletionException
```

Comparison:

| Method   | Blocking | Checked Exceptions |
| -------- | -------- | ------------------ |
| `get()`  | Yes      | Yes                |
| `join()` | Yes      | No                 |

Example:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> "Hello");

String result = future.join();
```

---

# 14. Why `get()` and `join()` Should Not Be Overused

This:

```java
String user = userFuture.get();
```

introduces blocking.

If you have:

```text
Future A
   ↓
get()
   ↓
Future B
   ↓
get()
   ↓
Future C
```

you lose many of the benefits of asynchronous composition.

Prefer:

```java
userFuture
        .thenCompose(user -> getAccountAsync(user))
        .thenCompose(account -> getBalanceAsync(account))
        .thenAccept(balance -> {
            System.out.println(balance);
        });
```

Conceptually:

```text
Avoid:

async
 ↓
BLOCK
 ↓
async
 ↓
BLOCK

Prefer:

async
 ↓
async continuation
 ↓
async continuation
 ↓
result
```

---

# 15. Transforming a Result with `thenApply()`

`thenApply()` transforms the result of a completed stage.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> "hello")
                .thenApply(String::toUpperCase);
```

Flow:

```text
"hello"
   ↓
thenApply()
   ↓
"HELLO"
```

It is conceptually similar to:

```java
map()
```

in functional programming.

---

# 16. `thenApply()` Example

```java
CompletableFuture<Integer> future =
        CompletableFuture
                .supplyAsync(() -> 10)
                .thenApply(value -> value * 2);
```

Result:

```text
10
 ↓
20
```

Another example:

```java
CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> getUserId())
                .thenApply(id -> "USER-" + id);
```

---

# 17. Consuming a Result with `thenAccept()`

`thenAccept()` consumes the result but does not produce another result.

```java
CompletableFuture
        .supplyAsync(() -> "Hello")
        .thenAccept(System.out::println);
```

Flow:

```text
"Hello"
   ↓
thenAccept()
   ↓
side effect
```

The resulting future is:

```java
CompletableFuture<Void>
```

---

# 18. `thenRun()`

`thenRun()` executes an action after the previous stage completes.

It does not receive the previous result.

```java
CompletableFuture
        .supplyAsync(() -> "Hello")
        .thenRun(() -> {
            System.out.println("Completed");
        });
```

Difference:

```text
thenApply()
    → receives result
    → produces result

thenAccept()
    → receives result
    → produces Void

thenRun()
    → receives no result
    → produces Void
```

---

# 19. Basic Completion Pipeline

Consider:

```java
CompletableFuture
        .supplyAsync(() -> "hello")
        .thenApply(String::toUpperCase)
        .thenApply(value -> value + " WORLD")
        .thenAccept(System.out::println);
```

Execution:

```text
supplyAsync()
     ↓
"hello"
     ↓
thenApply()
     ↓
"HELLO"
     ↓
thenApply()
     ↓
"HELLO WORLD"
     ↓
thenAccept()
     ↓
print
```

This is called a **completion pipeline** or **asynchronous pipeline**.

---

# 20. CompletionStage

`CompletableFuture` implements `CompletionStage`.

A completion stage represents one step in an asynchronous computation.

Example:

```java
CompletableFuture
        .supplyAsync(() -> fetchUser())
        .thenApply(user -> user.getId())
        .thenApply(id -> loadAccount(id))
        .thenAccept(account -> process(account));
```

Each operation represents a stage:

```text
Stage 1
fetchUser()
    ↓
Stage 2
getId()
    ↓
Stage 3
loadAccount()
    ↓
Stage 4
process()
```

This is the foundation of `CompletableFuture` composition.

---

# 21. Synchronous vs Asynchronous Continuations

There are two common families of continuation methods.

### Synchronous-style

```java
thenApply()
thenAccept()
thenRun()
```

### Explicit asynchronous

```java
thenApplyAsync()
thenAcceptAsync()
thenRunAsync()
```

Example:

```java
future.thenApply(value -> transform(value));
```

versus:

```java
future.thenApplyAsync(value -> transform(value));
```

The `Async` variants arrange for the action to be executed asynchronously using the default asynchronous execution facility unless an executor is supplied.

---

# 22. Providing an Executor to Async Operations

You can provide a custom executor:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);

CompletableFuture<String> future =
        CompletableFuture
                .supplyAsync(() -> fetchData(), executor)
                .thenApplyAsync(
                        data -> process(data),
                        executor
                );
```

This gives explicit control over execution.

---

# 23. `thenApply()` vs `thenApplyAsync()`

A common interview question:

> What is the difference between `thenApply()` and `thenApplyAsync()`?

The key distinction is **where/how the continuation is scheduled and executed**.

```java
thenApply()
```

is a non-`Async` continuation.

```java
thenApplyAsync()
```

requests asynchronous execution using the default async facility or supplied executor.

Do not reduce the explanation to:

> "`thenApply()` runs on the current thread and `thenApplyAsync()` always creates a new thread."

That is incorrect.

Java does **not** guarantee that every `Async` operation creates a brand-new thread.

Executors and thread pools determine actual execution.

---

# 24. Combining CompletableFuture Stages

Multiple asynchronous operations can be composed.

Example:

```java
CompletableFuture<String> userFuture =
        CompletableFuture.supplyAsync(() -> "Pintu");

CompletableFuture<String> accountFuture =
        CompletableFuture.supplyAsync(() -> "Account-123");
```

These can be combined using APIs such as:

```java
thenCombine()
```

Example:

```java
CompletableFuture<String> result =
        userFuture.thenCombine(
                accountFuture,
                (user, account) ->
                        user + " - " + account
        );
```

Conceptually:

```text
userFuture ────────┐
                   ├── thenCombine()
accountFuture ─────┘
                   ↓
                result
```

Detailed combination patterns should be covered in:

```text
09-Asynchronous-Programming/
    02-CompletableFuture-Composition.md
```

---

# 25. Handling Exceptions

Asynchronous operations can fail.

Example:

```java
CompletableFuture<Integer> future =
        CompletableFuture.supplyAsync(() -> {
            throw new RuntimeException("Something failed");
        });
```

The failure becomes part of the future's completion state.

Conceptually:

```text
Task
 ↓
Exception
 ↓
CompletableFuture
 ↓
Exceptional completion
```

Exception handling APIs include:

```java
exceptionally()
handle()
whenComplete()
```

These will be covered in detail in:

```text
03-CompletableFuture-Exception-Handling.md
```

---

# 26. Explicitly Completing a CompletableFuture

Unlike a traditional `Future`, a `CompletableFuture` can be manually completed.

```java
CompletableFuture<String> future =
        new CompletableFuture<>();

future.complete("Hello");
```

Before completion:

```text
CompletableFuture
      ↓
 INCOMPLETE
```

After:

```text
CompletableFuture
      ↓
 COMPLETED
      ↓
 "Hello"
```

This is useful when adapting callback-based or event-based APIs to `CompletableFuture`.

---

# 27. `completeExceptionally()`

A future can also be completed exceptionally.

```java
CompletableFuture<String> future =
        new CompletableFuture<>();

future.completeExceptionally(
        new RuntimeException("Failed")
);
```

State:

```text
CompletableFuture
      ↓
EXCEPTIONALLY COMPLETED
      ↓
Exception
```

---

# 28. `complete()` Returns a Boolean

Consider:

```java
boolean completed =
        future.complete("Hello");
```

If the future was not already completed:

```text
complete()
   ↓
true
```

If it was already completed:

```text
complete()
   ↓
false
```

Only the first successful completion wins.

Example:

```java
CompletableFuture<String> future =
        new CompletableFuture<>();

future.complete("A");
future.complete("B");

System.out.println(future.join());
```

Output:

```text
A
```

The second completion does not replace the first.

---

# 29. Cancellation

`CompletableFuture` also supports cancellation.

```java
future.cancel(true);
```

Cancellation causes the future to complete exceptionally with cancellation semantics.

You can check:

```java
future.isCancelled();
```

and:

```java
future.isDone();
```

Important:

```text
isDone()
```

means the future reached a terminal completion state.

It does not necessarily mean successful completion.

A future can be:

```text
Successful
Exceptional
Cancelled
```

and still be `isDone() == true`.

---

# 30. Useful Status Methods

Important methods include:

```java
isDone()
isCancelled()
isCompletedExceptionally()
```

Example:

```java
if (future.isDone()) {
    System.out.println("Completed");
}
```

For debugging and monitoring, understanding these states is important.

---

# 31. Basic End-to-End Example

```java
import java.util.concurrent.CompletableFuture;

public class CompletableFutureExample {

    public static void main(String[] args) {

        CompletableFuture<String> future =
                CompletableFuture
                        .supplyAsync(() -> {
                            System.out.println(
                                    "Fetching user..."
                            );

                            return "Pintu";
                        })
                        .thenApply(String::toUpperCase)
                        .thenApply(name ->
                                "Hello, " + name
                        );

        future.thenAccept(System.out::println);

        future.join();
    }
}
```

Flow:

```text
supplyAsync()
      ↓
"Pintu"
      ↓
toUpperCase()
      ↓
"PINTU"
      ↓
"Hello, PINTU"
      ↓
thenAccept()
      ↓
print
```

---

# 32. Real-World Example

Suppose a payment service needs to retrieve:

```text
User
Account
Rewards
```

The initial user lookup may be required before other operations:

```text
                 getUser()
                    │
          ┌─────────┼─────────┐
          ↓         ↓         ↓
     getAccount() getCards() getRewards()
          │         │         │
          └─────────┼─────────┘
                    ↓
                combine
                    ↓
              Payment Context
```

This type of workflow can be represented using `CompletableFuture`.

Example:

```java
CompletableFuture<User> userFuture =
        CompletableFuture.supplyAsync(
                () -> userService.getUser(userId)
        );

CompletableFuture<Account> accountFuture =
        userFuture.thenCompose(
                user -> accountService.getAccount(user.getId())
        );

CompletableFuture<Rewards> rewardsFuture =
        userFuture.thenCompose(
                user -> rewardService.getRewards(user.getId())
        );
```

The important concept is that asynchronous stages can depend on previous stages without manually blocking the calling thread.

---

# 33. Common Mistake: Calling `get()` Everywhere

Bad design:

```java
User user = userFuture.get();

Account account = accountFuture.get();

Rewards rewards = rewardsFuture.get();
```

This turns asynchronous code into blocking code.

Better:

```java
userFuture
        .thenCompose(user ->
                accountService.getAccountAsync(user.getId())
        )
        .thenAccept(account ->
                process(account)
        );
```

Use blocking retrieval only when there is a genuine boundary where synchronous code needs the final result.

---

# 34. Common Mistake: Using the Common Pool for Blocking I/O

Avoid blindly doing:

```java
CompletableFuture.supplyAsync(() ->
        database.call()
);
```

when `database.call()` is a blocking operation and the workload is significant.

The default executor may not be appropriate for every production workload.

A dedicated executor can provide isolation:

```java
ExecutorService ioExecutor =
        Executors.newFixedThreadPool(20);

CompletableFuture.supplyAsync(
        () -> database.call(),
        ioExecutor
);
```

The correct executor depends on the workload, concurrency requirements, latency targets, and resource constraints.

---

# 35. Common Mistake: Assuming Async Means Parallel

This:

```java
CompletableFuture.supplyAsync(...)
```

means the computation is scheduled asynchronously.

It does **not** automatically mean:

```text
multiple CPU cores
parallel execution
```

These are different concepts.

```text
Asynchronous
    ≠
Parallel
```

Concurrency and parallelism should be understood separately.

---

# 36. Common Mistake: Creating Too Many Threads

Do not solve every asynchronous problem by creating:

```java
new Thread(...)
```

for every request.

Instead, use managed execution mechanisms:

```text
ExecutorService
ThreadPoolExecutor
CompletableFuture
Virtual Threads
```

depending on the workload and Java version.

---

# 37. CompletableFuture Mental Model

The most useful mental model is:

```text
CompletableFuture<T>
        │
        ├── represents a future result
        │
        ├── may be incomplete
        │
        ├── may complete successfully
        │
        ├── may complete exceptionally
        │
        └── may be cancelled
```

Then:

```text
                  CompletableFuture
                         │
             ┌───────────┴───────────┐
             ↓                       ↓
        Computation              Completion
             │                       │
       supplyAsync()          thenApply()
       runAsync()             thenAccept()
                              thenRun()
                              thenCompose()
                              thenCombine()
```

This is the foundation for understanding the entire API.

---

# 38. Important API Summary

| API                          | Purpose                                              |
| ---------------------------- | ---------------------------------------------------- |
| `completedFuture()`          | Create already completed future                      |
| `runAsync()`                 | Run asynchronous task without result                 |
| `supplyAsync()`              | Run asynchronous task with result                    |
| `get()`                      | Blocking result retrieval                            |
| `join()`                     | Blocking result retrieval without checked exceptions |
| `thenApply()`                | Transform result                                     |
| `thenAccept()`               | Consume result                                       |
| `thenRun()`                  | Run action after completion                          |
| `thenApplyAsync()`           | Asynchronous transformation                          |
| `complete()`                 | Manually complete future                             |
| `completeExceptionally()`    | Complete with exception                              |
| `cancel()`                   | Cancel future                                        |
| `isDone()`                   | Check terminal completion                            |
| `isCancelled()`              | Check cancellation                                   |
| `isCompletedExceptionally()` | Check exceptional completion                         |

---

# 39. CompletableFuture vs Future

| Feature                   | `Future` | `CompletableFuture` |
| ------------------------- | -------- | ------------------- |
| Async execution           | Yes      | Yes                 |
| Retrieve result           | Yes      | Yes                 |
| Blocking `get()`          | Yes      | Yes                 |
| Non-blocking composition  | No       | Yes                 |
| Chain operations          | No       | Yes                 |
| Combine futures           | Limited  | Yes                 |
| Exception composition     | Limited  | Yes                 |
| Manual completion         | No       | Yes                 |
| Callback-style processing | Limited  | Yes                 |
| Functional composition    | No       | Yes                 |
| Explicit executor support | Yes      | Yes                 |

---

# 40. Interview Questions

## Basic

### 1. What is CompletableFuture?

`CompletableFuture` is a Java class that represents the result of an asynchronous computation and supports asynchronous composition, transformation, combination, and exception handling.

### 2. What is the difference between Future and CompletableFuture?

`Future` primarily provides a handle to an asynchronous result, while `CompletableFuture` additionally provides rich APIs for composing and reacting to asynchronous computations.

### 3. What is the difference between `runAsync()` and `supplyAsync()`?

```text
runAsync()
    → no result

supplyAsync()
    → returns a result
```

### 4. What is `thenApply()`?

It transforms the result of a completed stage and produces another stage.

### 5. What is `thenAccept()`?

It consumes the result without producing another meaningful result.

### 6. What is `thenRun()`?

It executes an action after completion without receiving the previous result.

---

# 41. Intermediate Interview Questions

### 1. What is the difference between `thenApply()` and `thenApplyAsync()`?

The `Async` variant requests asynchronous execution using the default asynchronous execution facility or a supplied executor. The non-`Async` form does not make that same asynchronous execution request.

### 2. What executor does `CompletableFuture.supplyAsync()` use by default?

The default asynchronous execution facility, typically the `ForkJoinPool.commonPool()` for these APIs.

### 3. Can CompletableFuture be manually completed?

Yes.

```java
future.complete(value);
```

### 4. What happens if a CompletableFuture is completed twice?

The first successful completion wins. Later completion attempts do not replace the existing result.

### 5. Is CompletableFuture completely non-blocking?

No.

It supports non-blocking composition, but methods such as:

```java
get()
join()
```

are blocking.

---

# 42. Advanced Interview Questions

### 1. Why can using the common ForkJoinPool for blocking I/O be problematic?

Blocking tasks can occupy common-pool workers for extended periods and interfere with other tasks using the same shared execution facility.

### 2. Does `thenApplyAsync()` always create a new thread?

No.

It schedules execution asynchronously through an executor. A thread pool may reuse existing worker threads.

### 3. Is asynchronous execution the same as parallel execution?

No.

Asynchronous programming concerns how work is scheduled and coordinated. Parallelism concerns simultaneous execution.

### 4. When should a custom executor be used?

When workload isolation, resource control, thread configuration, blocking I/O separation, or predictable operational behavior is required.

### 5. Why should `get()` and `join()` be minimized in an asynchronous pipeline?

Because they introduce blocking and can reduce concurrency, increase thread utilization, and potentially contribute to thread starvation.

---

# 43. Key Takeaways

```text
1. CompletableFuture represents an asynchronous computation.

2. runAsync() is used when there is no result.

3. supplyAsync() is used when there is a result.

4. thenApply() transforms a result.

5. thenAccept() consumes a result.

6. thenRun() executes an action without receiving the result.

7. get() and join() are blocking.

8. CompletableFuture supports asynchronous composition.

9. CompletableFuture can be manually completed.

10. CompletableFuture can complete successfully,
   exceptionally, or through cancellation.

11. Async does not automatically mean parallel.

12. The default executor is not always appropriate
   for production workloads, especially blocking I/O.

13. Custom executors provide workload isolation
   and resource control.

14. CompletableFuture is built around CompletionStage
   composition.
```

---

# 44. What to Study Next

After understanding the basics, continue with:

```text
09-Asynchronous-Programming/
│
├── 01-CompletableFuture-Basics.md          ← Current
│
├── 02-CompletableFuture-Composition.md
│   ├── thenApply
│   ├── thenCompose
│   ├── thenCombine
│   ├── allOf
│   └── anyOf
│
├── 03-CompletableFuture-Exception-Handling.md
│   ├── exceptionally
│   ├── handle
│   └── whenComplete
│
├── 04-CompletableFuture-Timeouts-and-Cancellation.md
│
└── 05-Async-Programming-Patterns.md
```

The next important concept is **`thenCompose()` vs `thenApply()`**, because that distinction is fundamental to composing dependent asynchronous operations.

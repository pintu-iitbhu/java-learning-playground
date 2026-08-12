# CompletableFuture Composition

## 1. Overview

`CompletableFuture` becomes significantly more powerful when multiple asynchronous operations need to be **chained, combined, or coordinated**.

Composition allows us to build an asynchronous workflow such as:

```text
Request
   ↓
Fetch User
   ↓
Fetch Account
   ↓
Fetch Transactions
   ↓
Build Response
```

without manually blocking between every operation.

The most important composition APIs are:

```text
thenApply()
thenCompose()
thenCombine()
thenAcceptBoth()
runAfterBoth()
applyToEither()
acceptEither()
runAfterEither()
allOf()
anyOf()
```

The key distinction is:

```text
Transform one result
    → thenApply()

Chain dependent async operations
    → thenCompose()

Combine independent async operations
    → thenCombine()

Wait for multiple futures
    → allOf()

Continue when the first future completes
    → anyOf()
```

---

# 2. Why Composition Is Necessary

Consider a workflow:

```java
User user = getUser();

Account account = getAccount(user);

Balance balance = getBalance(account);
```

Each operation depends on the previous one.

With asynchronous APIs:

```java
CompletableFuture<User> userFuture =
        getUserAsync();

CompletableFuture<Account> accountFuture =
        getAccountAsync(userFuture);

CompletableFuture<Balance> balanceFuture =
        getBalanceAsync(accountFuture);
```

We need a mechanism to connect these asynchronous stages.

That is the purpose of:

```java
thenApply()
thenCompose()
```

---

# 3. Three Fundamental Composition Patterns

Most `CompletableFuture` composition can initially be understood using three patterns:

```text
Pattern 1:
One future → transform result
              ↓
          thenApply()

Pattern 2:
One future → another future
              ↓
          thenCompose()

Pattern 3:
Two independent futures → one result
              ↓
          thenCombine()
```

This mental model is extremely important.

---

# 4. `thenApply()`

`thenApply()` transforms the result of a previous stage.

Example:

```java
CompletableFuture<String> future =
        CompletableFuture.supplyAsync(() -> "pintu");

CompletableFuture<String> result =
        future.thenApply(String::toUpperCase);
```

Flow:

```text
CompletableFuture<String>
        ↓
     "pintu"
        ↓
   thenApply()
        ↓
     "PINTU"
```

The function receives:

```text
String
```

and returns:

```text
String
```

Therefore:

```text
CompletableFuture<String>
        ↓
thenApply(Function<String, String>)
        ↓
CompletableFuture<String>
```

---

# 5. `thenApply()` as `map`

A useful mental model is:

```text
thenApply()
      ≈
map()
```

It takes:

```text
T
```

and transforms it into:

```text
R
```

Conceptually:

```text
CompletableFuture<T>
        ↓
   Function<T, R>
        ↓
CompletableFuture<R>
```

Example:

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

---

# 6. The Problem with `thenApply()`

Suppose we already have:

```java
CompletableFuture<User> userFuture =
        getUserAsync();
```

And:

```java
CompletableFuture<Account> getAccountAsync(User user)
```

returns:

```java
CompletableFuture<Account>
```

We might try:

```java
CompletableFuture<CompletableFuture<Account>> result =
        userFuture.thenApply(user ->
                getAccountAsync(user)
        );
```

Notice the type:

```text
CompletableFuture<CompletableFuture<Account>>
```

This is usually not what we want.

We want:

```text
CompletableFuture<Account>
```

This is where `thenCompose()` becomes important.

---

# 7. `thenCompose()`

`thenCompose()` is used when the next operation itself returns a `CompletableFuture`.

Example:

```java
CompletableFuture<Account> accountFuture =
        userFuture.thenCompose(user ->
                getAccountAsync(user)
        );
```

Flow:

```text
CompletableFuture<User>
        ↓
      User
        ↓
 getAccountAsync()
        ↓
CompletableFuture<Account>
```

The nested future is flattened.

Conceptually:

```text
thenApply():

Future<T>
   ↓
Function<T, Future<R>>
   ↓
Future<Future<R>>
```

Whereas:

```text
thenCompose():

Future<T>
   ↓
Function<T, Future<R>>
   ↓
Future<R>
```

---

# 8. `thenApply()` vs `thenCompose()`

This is one of the most important `CompletableFuture` interview questions.

| API             | Function returns       | Result                 |
| --------------- | ---------------------- | ---------------------- |
| `thenApply()`   | `R`                    | `CompletableFuture<R>` |
| `thenCompose()` | `CompletableFuture<R>` | `CompletableFuture<R>` |

Example:

```java
thenApply(user ->
        user.getName()
)
```

The function returns:

```text
String
```

Therefore:

```text
CompletableFuture<User>
        ↓
CompletableFuture<String>
```

But:

```java
thenCompose(user ->
        getAccountAsync(user)
)
```

The function returns:

```text
CompletableFuture<Account>
```

Therefore:

```text
CompletableFuture<User>
        ↓
CompletableFuture<Account>
```

---

# 9. Simple `thenCompose()` Example

```java
CompletableFuture<String> userFuture =
        CompletableFuture.supplyAsync(() -> "Pintu");

CompletableFuture<String> result =
        userFuture.thenCompose(
                user -> CompletableFuture.supplyAsync(
                        () -> "Account for " + user
                )
        );
```

Flow:

```text
"userFuture"
      ↓
    "Pintu"
      ↓
second asynchronous operation
      ↓
"Account for Pintu"
```

There is no nested:

```text
CompletableFuture<CompletableFuture<String>>
```

The result remains:

```text
CompletableFuture<String>
```

---

# 10. Sequential Asynchronous Pipeline

Consider:

```java
CompletableFuture<User> userFuture =
        getUserAsync();

CompletableFuture<Account> accountFuture =
        userFuture.thenCompose(
                user -> getAccountAsync(user)
        );

CompletableFuture<Balance> balanceFuture =
        accountFuture.thenCompose(
                account -> getBalanceAsync(account)
        );
```

Flow:

```text
getUserAsync()
      ↓
     User
      ↓
getAccountAsync()
      ↓
   Account
      ↓
getBalanceAsync()
      ↓
   Balance
```

This is a **dependent asynchronous pipeline**.

---

# 11. Real-World Example: Payment System

Suppose a payment service needs to:

```text
1. Fetch customer
2. Fetch wallet
3. Fetch wallet balance
4. Validate balance
5. Process payment
```

Each step depends on the previous one.

```java
CompletableFuture<PaymentResult> result =
        getCustomerAsync(customerId)
                .thenCompose(customer ->
                        getWalletAsync(customer)
                )
                .thenCompose(wallet ->
                        getBalanceAsync(wallet)
                )
                .thenCompose(balance ->
                        validateAndProcessPaymentAsync(balance)
                );
```

Conceptually:

```text
Customer
   ↓
Wallet
   ↓
Balance
   ↓
Validation
   ↓
Payment
   ↓
Result
```

This is one of the strongest use cases for `thenCompose()`.

---

# 12. `thenCombine()`

`thenCombine()` is used when **two independent asynchronous operations** need to be combined.

Example:

```java
CompletableFuture<String> userFuture =
        CompletableFuture.supplyAsync(() -> "Pintu");

CompletableFuture<String> accountFuture =
        CompletableFuture.supplyAsync(() -> "Account-123");

CompletableFuture<String> result =
        userFuture.thenCombine(
                accountFuture,
                (user, account) ->
                        user + " - " + account
        );
```

Flow:

```text
userFuture ────────────┐
                       │
                       ↓
                  thenCombine()
                       ↓
accountFuture ─────────┘
                       ↓
                combined result
```

---

# 13. Why `thenCombine()` Is Different from `thenCompose()`

Consider:

```text
Operation B depends on A
```

Use:

```text
thenCompose()
```

Example:

```text
User
 ↓
Account
```

But:

```text
Operation A and B are independent
```

Use:

```text
thenCombine()
```

Example:

```text
          ┌── User
Request ──┤
          └── Offers
               ↓
             Combine
```

Therefore:

```text
Dependent
    → thenCompose()

Independent
    → thenCombine()
```

---

# 14. Parallel Independent Operations

Suppose we need:

```text
User details
Account details
Rewards details
```

and they are independent.

Start them together:

```java
CompletableFuture<User> userFuture =
        getUserAsync();

CompletableFuture<Account> accountFuture =
        getAccountAsync();

CompletableFuture<Rewards> rewardsFuture =
        getRewardsAsync();
```

Conceptually:

```text
          ┌── getUser()
          │
Request ──┼── getAccount()
          │
          └── getRewards()
```

Then combine the results.

This can reduce total latency compared with sequential execution.

---

# 15. Sequential vs Parallel Composition

### Sequential

```java
getUserAsync()
        .thenCompose(user ->
                getAccountAsync(user)
        )
        .thenCompose(account ->
                getRewardsAsync(account)
        );
```

Execution:

```text
User
 ↓
Account
 ↓
Rewards
```

Approximate latency:

```text
T = T1 + T2 + T3
```

### Independent

```java
CompletableFuture<User> user =
        getUserAsync();

CompletableFuture<Account> account =
        getAccountAsync();

CompletableFuture<Rewards> rewards =
        getRewardsAsync();
```

Conceptually:

```text
User      ────────┐
Account   ────────┼── parallel
Rewards   ────────┘
```

Approximate latency:

```text
T ≈ max(T1, T2, T3)
```

assuming sufficient resources and genuinely independent operations.

---

# 16. `thenAcceptBoth()`

`thenAcceptBoth()` is useful when two futures need to be consumed together but no meaningful result needs to be produced.

Example:

```java
CompletableFuture<String> userFuture =
        CompletableFuture.supplyAsync(() -> "Pintu");

CompletableFuture<String> accountFuture =
        CompletableFuture.supplyAsync(() -> "Account-123");

userFuture.thenAcceptBoth(
        accountFuture,
        (user, account) -> {
            System.out.println(user);
            System.out.println(account);
        }
);
```

Conceptually:

```text
User ─────────────┐
                  ↓
             consume both
                  ↓
Account ──────────┘
```

Result:

```text
CompletableFuture<Void>
```

---

# 17. `runAfterBoth()`

`runAfterBoth()` executes an action after two stages have completed.

It does not receive their results.

```java
userFuture.runAfterBoth(
        accountFuture,
        () -> {
            System.out.println(
                    "Both operations completed"
            );
        }
);
```

Difference:

```text
thenCombine()
    → receives both results
    → produces a result

thenAcceptBoth()
    → receives both results
    → produces Void

runAfterBoth()
    → receives neither result
    → produces Void
```

---

# 18. Combining APIs

A useful summary:

```text
Two futures
     │
     ├── Need combined result
     │       ↓
     │   thenCombine()
     │
     ├── Need both results for side effect
     │       ↓
     │   thenAcceptBoth()
     │
     └── Only need completion notification
             ↓
         runAfterBoth()
```

---

# 19. `allOf()`

`allOf()` waits for multiple `CompletableFuture` instances to complete.

Example:

```java
CompletableFuture<Void> all =
        CompletableFuture.allOf(
                userFuture,
                accountFuture,
                rewardsFuture
        );
```

Conceptually:

```text
User ──────────┐
Account ───────┼── allOf()
Rewards ───────┘
                  ↓
              completed
```

The result type is:

```java
CompletableFuture<Void>
```

This is important.

`allOf()` does **not** directly return a:

```java
CompletableFuture<List<T>>
```

---

# 20. Using `allOf()`

Example:

```java
CompletableFuture<String> user =
        CompletableFuture.supplyAsync(() -> "Pintu");

CompletableFuture<String> account =
        CompletableFuture.supplyAsync(() -> "Account-123");

CompletableFuture<String> rewards =
        CompletableFuture.supplyAsync(() -> "100 points");

CompletableFuture<Void> all =
        CompletableFuture.allOf(
                user,
                account,
                rewards
        );

all.thenRun(() -> {
    System.out.println("All completed");
});
```

Flow:

```text
user ────────┐
account ─────┼── allOf()
rewards ─────┘
               ↓
        all completed
```

---

# 21. Getting Results After `allOf()`

Because `allOf()` returns:

```java
CompletableFuture<Void>
```

you still need to retrieve the individual results.

Example:

```java
CompletableFuture<Void> all =
        CompletableFuture.allOf(
                user,
                account,
                rewards
        );

CompletableFuture<List<String>> result =
        all.thenApply(v ->
                List.of(
                        user.join(),
                        account.join(),
                        rewards.join()
                )
        );
```

Here the `join()` calls are safe from a waiting perspective because `all` has already completed successfully.

However, if one future completed exceptionally, the overall pipeline must account for that failure.

---

# 22. Generic Helper for `allOf()`

A useful reusable pattern is:

```java
public static <T> CompletableFuture<List<T>> sequence(
        List<CompletableFuture<T>> futures
) {
    CompletableFuture<Void> all =
            CompletableFuture.allOf(
                    futures.toArray(
                            new CompletableFuture[0]
                    )
            );

    return all.thenApply(v ->
            futures.stream()
                    .map(CompletableFuture::join)
                    .toList()
    );
}
```

Usage:

```java
List<CompletableFuture<String>> futures =
        List.of(
                CompletableFuture.supplyAsync(() -> "A"),
                CompletableFuture.supplyAsync(() -> "B"),
                CompletableFuture.supplyAsync(() -> "C")
        );

CompletableFuture<List<String>> result =
        sequence(futures);
```

Result:

```text
[A, B, C]
```

This pattern is frequently useful when converting:

```text
List<CompletableFuture<T>>
```

into:

```text
CompletableFuture<List<T>>
```

---

# 23. `anyOf()`

`anyOf()` completes when **any one of the supplied futures completes**.

Example:

```java
CompletableFuture<Object> first =
        CompletableFuture.anyOf(
                server1Future,
                server2Future,
                server3Future
        );
```

Conceptually:

```text
Server 1 ────────┐
                 │
Server 2 ────────┼── anyOf()
                 │
Server 3 ────────┘
                 ↓
           first completion
```

---

# 24. `anyOf()` Example

```java
CompletableFuture<String> server1 =
        CompletableFuture.supplyAsync(
                () -> fetchFromServer1()
        );

CompletableFuture<String> server2 =
        CompletableFuture.supplyAsync(
                () -> fetchFromServer2()
        );

CompletableFuture<Object> result =
        CompletableFuture.anyOf(
                server1,
                server2
        );
```

The result completes when the first supplied future completes.

---

# 25. `allOf()` vs `anyOf()`

| API       | Completion condition     |
| --------- | ------------------------ |
| `allOf()` | All futures complete     |
| `anyOf()` | Any one future completes |

Conceptually:

```text
allOf():

A ────────┐
B ────────┼── wait for ALL
C ────────┘


anyOf():

A ────────┐
B ────────┼── first one wins
C ────────┘
```

Typical use cases:

### `allOf()`

```text
Fetch multiple independent resources
       ↓
Wait for everything
       ↓
Build response
```

### `anyOf()`

```text
Call multiple equivalent services
       ↓
Use fastest response
```

---

# 26. Race Pattern with `anyOf()`

Suppose three replicas provide the same data:

```text
Replica A
Replica B
Replica C
```

We can send requests concurrently:

```text
          ┌── Replica A
          │
Request ──┼── Replica B
          │
          └── Replica C
                  ↓
             anyOf()
                  ↓
             first result
```

This can reduce tail latency in certain architectures.

However, it also means:

* More requests may be generated
* The slower requests may continue running
* Cancellation may need to be handled
* Downstream systems may experience additional load

So `anyOf()` should not automatically be interpreted as a free performance optimization.

---

# 27. `applyToEither()`

`applyToEither()` is used when two stages race to produce a transformed result.

Example:

```java
CompletableFuture<String> result =
        server1Future.applyToEither(
                server2Future,
                response -> process(response)
        );
```

Conceptually:

```text
Server 1 ────────┐
                 ├── applyToEither()
Server 2 ────────┘
                     ↓
                  process
                     ↓
                   result
```

---

# 28. `acceptEither()`

`acceptEither()` is similar but consumes the first result.

```java
server1Future.acceptEither(
        server2Future,
        response -> {
            System.out.println(response);
        }
);
```

Result:

```java
CompletableFuture<Void>
```

---

# 29. `runAfterEither()`

`runAfterEither()` executes an action after either of two stages completes.

```java
server1Future.runAfterEither(
        server2Future,
        () -> {
            System.out.println(
                    "One operation completed"
            );
        }
);
```

Comparison:

```text
applyToEither()
    → result from first completion
    → transform it

acceptEither()
    → result from first completion
    → consume it

runAfterEither()
    → don't need result
    → execute action
```

---

# 30. Composition Decision Tree

When deciding which API to use, ask:

```text
Do I have ONE future?
        │
        ├── Yes
        │    │
        │    ├── Transform result?
        │    │      → thenApply()
        │    │
        │    ├── Start another async operation?
        │    │      → thenCompose()
        │    │
        │    └── Just perform side effect?
        │           → thenAccept()
        │
        └── No, I have MULTIPLE futures
             │
             ├── Independent and need combined result?
             │      → thenCombine()
             │
             ├── Need all to complete?
             │      → allOf()
             │
             ├── Need first completion?
             │      → anyOf()
             │
             └── Two futures racing?
                    → applyToEither()
```

---

# 31. `thenCompose()` vs `thenCombine()`

This distinction is extremely important.

### `thenCompose()`

Used for dependency:

```text
A
↓
B
↓
C
```

Example:

```java
getUserAsync()
        .thenCompose(user ->
                getAccountAsync(user)
        );
```

### `thenCombine()`

Used for independent operations:

```text
A ────────┐
          ├── C
B ────────┘
```

Example:

```java
userFuture.thenCombine(
        rewardsFuture,
        (user, rewards) ->
                createResponse(user, rewards)
);
```

Remember:

```text
Dependency
    → thenCompose()

Independence
    → thenCombine()
```

---

# 32. `thenApply()` vs `thenCompose()` vs `thenCombine()`

| API             | Input       | Function        | Output      | Use                        |
| --------------- | ----------- | --------------- | ----------- | -------------------------- |
| `thenApply()`   | One future  | `T → R`         | `Future<R>` | Transform                  |
| `thenCompose()` | One future  | `T → Future<R>` | `Future<R>` | Chain dependent async work |
| `thenCombine()` | Two futures | `(T,U) → R`     | `Future<R>` | Combine independent work   |

Mental model:

```text
thenApply():

Future<T>
   ↓
 T → R
   ↓
Future<R>
```

```text
thenCompose():

Future<T>
   ↓
 T → Future<R>
   ↓
Future<R>
```

```text
thenCombine():

Future<T> ───┐
             ├── (T,U) → R
Future<U> ───┘
             ↓
          Future<R>
```

---

# 33. Execution Timeline

Suppose:

```text
A = 100ms
B = 200ms
C = 300ms
```

Sequential composition:

```text
A: |----100ms----|
B:                |------200ms------|
C:                                     |---------300ms---------|

Total ≈ 600ms
```

Independent execution:

```text
A: |----100ms----|
B: |------200ms------|
C: |---------300ms---------|

Total ≈ 300ms
```

Therefore, one of the most important performance benefits of composition is the ability to express **independent work concurrently**.

But actual latency depends on:

* Executor capacity
* CPU availability
* Network latency
* Database capacity
* Connection pools
* Queueing
* Contention
* Downstream limits

---

# 34. Composition Does Not Automatically Mean Parallelism

This is a critical distinction.

Consider:

```java
future.thenApply(...)
      .thenApply(...)
      .thenApply(...);
```

These stages are chained.

They represent:

```text
A
 ↓
B
 ↓
C
```

They are not independent.

If:

```text
B depends on A
C depends on B
```

there is no reason to execute them simultaneously.

For parallel work, create independent futures:

```java
CompletableFuture<A> a = ...
CompletableFuture<B> b = ...
CompletableFuture<C> c = ...
```

and then combine them.

---

# 35. Exception Propagation During Composition

Suppose:

```java
CompletableFuture
        .supplyAsync(() -> fetchUser())
        .thenApply(user -> process(user))
        .thenApply(result -> save(result));
```

If `fetchUser()` fails:

```text
fetchUser()
    ↓
EXCEPTION
    ↓
thenApply()
    ↓
skipped
    ↓
thenApply()
    ↓
skipped
```

The exceptional completion propagates through dependent stages until handled.

Detailed exception handling belongs in:

```text
03-CompletableFuture-Exception-Handling.md
```

---

# 36. Composition with Custom Executors

Composition can use custom executors:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);

CompletableFuture<String> result =
        CompletableFuture
                .supplyAsync(
                        () -> fetchData(),
                        executor
                )
                .thenApplyAsync(
                        data -> process(data),
                        executor
                );
```

This is useful when different stages have different workload characteristics.

For example:

```text
I/O Executor
    ↓
database/network operations

CPU Executor
    ↓
CPU-heavy transformations
```

Avoid using one unbounded or poorly sized executor for every type of work.

---

# 37. Real-World Fan-Out / Fan-In

A very common distributed-system pattern is:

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

Implementation:

```java
CompletableFuture<A> a =
        callServiceA();

CompletableFuture<B> b =
        callServiceB();

CompletableFuture<C> c =
        callServiceC();

CompletableFuture<Void> all =
        CompletableFuture.allOf(a, b, c);

CompletableFuture<Response> response =
        all.thenApply(v ->
                buildResponse(
                        a.join(),
                        b.join(),
                        c.join()
                )
        );
```

This pattern is extremely common in backend services.

---

# 38. Real-World Dependent Workflow

Another common pattern:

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

Implementation:

```java
authenticateAsync(request)
        .thenCompose(this::loadUserAsync)
        .thenCompose(this::loadAccountAsync)
        .thenCompose(this::validateAsync)
        .thenCompose(this::processAsync);
```

This is a classic:

```text
thenCompose()
```

pipeline.

---

# 39. Fan-Out / Fan-In vs Sequential Pipeline

### Sequential pipeline

Use when operations depend on each other:

```text
A
 ↓
B
 ↓
C
```

Primary API:

```java
thenCompose()
```

### Fan-Out / Fan-In

Use when operations are independent:

```text
      ┌── A ──┐
      ├── B ──┤
      └── C ──┘
           ↓
        combine
```

Primary APIs:

```java
thenCombine()
allOf()
```

---

# 40. Common Mistakes

## Mistake 1: Using `thenApply()` for async-returning functions

```java
thenApply(user ->
        getAccountAsync(user)
);
```

This creates:

```text
CompletableFuture<CompletableFuture<Account>>
```

Prefer:

```java
thenCompose(user ->
        getAccountAsync(user)
);
```

---

## Mistake 2: Sequentializing independent operations

Bad:

```java
getUserAsync()
        .thenCompose(user ->
                getAccountAsync()
        )
        .thenCompose(account ->
                getRewardsAsync()
        );
```

if account and rewards do not depend on each other.

Better:

```java
CompletableFuture<Account> account =
        getAccountAsync();

CompletableFuture<Rewards> rewards =
        getRewardsAsync();

account.thenCombine(
        rewards,
        (a, r) -> buildResponse(a, r)
);
```

---

## Mistake 3: Assuming `allOf()` returns results

It returns:

```java
CompletableFuture<Void>
```

not:

```java
CompletableFuture<List<T>>
```

You must collect individual results separately.

---

## Mistake 4: Assuming `anyOf()` cancels the losers

It does not automatically mean that all remaining operations are cancelled.

If cancellation of slower operations matters, design cancellation explicitly.

---

## Mistake 5: Excessive nesting

Avoid designs that produce:

```text
Future<Future<Future<T>>>
```

Prefer composition:

```text
Future<T>
```

---

# 41. API Cheat Sheet

```text
thenApply()
    Transform one result.

thenCompose()
    Chain dependent asynchronous operations.

thenAccept()
    Consume one result.

thenRun()
    Execute action after completion.

thenCombine()
    Combine two independent results.

thenAcceptBoth()
    Consume two independent results.

runAfterBoth()
    Run after two futures complete.

applyToEither()
    Transform whichever of two futures completes first.

acceptEither()
    Consume whichever completes first.

runAfterEither()
    Run after either future completes.

allOf()
    Wait for all futures.

anyOf()
    Complete when any future completes.
```

---

# 42. Composition Cheat Sheet

```text
ONE FUTURE
    │
    ├── T → R
    │      └── thenApply()
    │
    ├── T → Future<R>
    │      └── thenCompose()
    │
    └── T → Void
           └── thenAccept()


TWO FUTURES
    │
    ├── (T,U) → R
    │      └── thenCombine()
    │
    ├── (T,U) → Void
    │      └── thenAcceptBoth()
    │
    └── no results
           └── runAfterBoth()


MULTIPLE FUTURES
    │
    ├── wait for all
    │      └── allOf()
    │
    └── first completion
           └── anyOf()
```

---

# 43. Interview Questions

## Basic

### 1. What is CompletableFuture composition?

Composition is the process of connecting asynchronous stages to create a larger asynchronous workflow.

### 2. What does `thenApply()` do?

It transforms the result of a completed stage.

### 3. What does `thenCompose()` do?

It chains an asynchronous operation that itself returns a future while flattening the resulting nested future.

### 4. What does `thenCombine()` do?

It combines the results of two independently executing stages.

### 5. What does `allOf()` do?

It creates a future that completes when all supplied futures complete.

### 6. What does `anyOf()` do?

It creates a future that completes when any supplied future completes.

---

# 44. Intermediate Interview Questions

### 1. Explain `thenApply()` vs `thenCompose()`.

```text
thenApply:
T → R
Future<T> → Future<R>

thenCompose:
T → Future<R>
Future<T> → Future<R>
```

`thenCompose()` is used for dependent asynchronous operations.

### 2. When would you use `thenCombine()`?

When two asynchronous operations are independent but their results are needed together.

### 3. Why does `allOf()` return `CompletableFuture<Void>`?

Because its primary purpose is to represent completion of all supplied stages rather than aggregate their values.

### 4. How do you obtain all results from `allOf()`?

Wait for the `allOf()` future and then retrieve the results from the individual futures.

### 5. Does `anyOf()` cancel other futures?

No. Completion of the `anyOf()` future does not inherently cancel all remaining operations.

---

# 45. Advanced Interview Questions

### 1. How would you implement fan-out/fan-in using CompletableFuture?

Start independent futures concurrently, then use `allOf()`, `thenCombine()`, or another aggregation mechanism to build the final result.

### 2. How would you reduce latency when calling three independent services?

Start the three asynchronous calls concurrently rather than chaining them sequentially.

```text
Sequential:

A → B → C

Parallel:

A ──┐
B ──┼── combine
C ──┘
```

### 3. What happens if one future in `allOf()` fails?

The combined future completes exceptionally once the relevant completion conditions are reached, and the individual futures retain their own completion states.

### 4. What is the difference between `anyOf()` and `applyToEither()`?

`anyOf()` accepts multiple futures and returns a future representing the first completion, while `applyToEither()` operates on two stages and transforms the result of whichever completes first.

### 5. Why is `thenCompose()` important in microservice architectures?

Because service calls frequently return asynchronous results themselves:

```text
Future<User>
     ↓
Future<Account>
     ↓
Future<Payment>
```

`thenCompose()` allows these dependent asynchronous calls to be chained without producing nested futures.

---

# 46. Key Takeaways

```text
1. thenApply() transforms a result.

2. thenCompose() chains dependent asynchronous operations.

3. thenCombine() combines independent asynchronous operations.

4. thenAccept() consumes a result.

5. thenAcceptBoth() consumes two results.

6. runAfterBoth() executes after two stages complete.

7. applyToEither() works with the first of two completed stages.

8. allOf() waits for all supplied futures.

9. anyOf() completes when any supplied future completes.

10. thenCompose() prevents nested CompletableFuture objects.

11. Independent operations should generally be started independently
    when parallel execution is beneficial.

12. Dependent operations should be composed sequentially.

13. allOf() does not automatically aggregate results into a List.

14. anyOf() does not automatically cancel slower operations.

15. CompletableFuture composition is a foundation for
    asynchronous backend and distributed-system workflows.
```

---

# 47. Next Topic

The next file should be:

```text
09-Asynchronous-Programming/
└── 03-CompletableFuture-Exception-Handling.md
```

It should cover:

```text
exceptionally()
handle()
whenComplete()
exception propagation
exception recovery
exception transformation
checked vs unchecked exceptions
exceptions inside async stages
allOf() failure handling
timeouts + exceptions
cancellation + exceptions
production error-handling patterns
```

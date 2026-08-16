# Functional Exception Handling

## 1. Overview

Functional programming encourages functions that are predictable, composable, and have minimal side effects.

Exception handling can make functional pipelines harder to compose because Java exceptions are primarily based on **control flow**:

```java
try {
    return parse(input);
} catch (Exception e) {
    return fallback();
}
```

When exceptions are introduced inside lambdas and Stream pipelines, the code can become difficult to compose:

```java
users.stream()
        .map(user -> {
            try {
                return loadProfile(user);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        })
        .toList();
```

Functional exception handling attempts to make failures explicit and composable while preserving readable functional pipelines.

Java does not provide a built-in general-purpose `Either` or `Try` type, so functional exception handling in Java is usually implemented using:

* `Optional` for absence
* Result-like custom types for success/failure
* Functional interfaces that allow checked exceptions
* Exception wrapping
* `CompletableFuture` for asynchronous failures
* Third-party functional libraries when appropriate

---

## 2. Why Does Functional Exception Handling Matter?

Traditional exception handling works well for imperative code:

```java
try {
    String result = service.process();
} catch (ServiceException e) {
    log.error("Processing failed", e);
}
```

However, functional pipelines often expect functions with simple signatures:

```java
Function<T, R>
```

For example:

```java
Function<String, Integer> parser =
        Integer::parseInt;
```

But `Integer.parseInt()` can throw `NumberFormatException`, which is unchecked.

The problem becomes more obvious with checked exceptions:

```java
Function<Path, String> reader =
        Files::readString;
```

This does not compile because:

```java
Files.readString(Path)
```

declares a checked `IOException`, while:

```java
Function<T, R>
```

does not allow checked exceptions.

Therefore, functional exception handling must address both:

1. **How to represent failure**
2. **How to compose functions that can fail**

---

# 3. Core Concept

The main idea is:

> Treat failure as part of the computation instead of allowing exceptions to unexpectedly break the functional pipeline.

Instead of:

```java
Function<String, Integer>
```

we may conceptually have:

```text
String
  |
  v
Success(Integer)
     OR
Failure(Exception)
```

Conceptually:

```text
Input
  |
  v
+------------------+
| Function<T, R>    |
+------------------+
       |
       +------ Success(R)
       |
       +------ Failure(E)
```

This makes failure an explicit part of the data flow.

---

# 4. Traditional Exception Handling

Consider:

```java
public int parse(String value) {
    try {
        return Integer.parseInt(value);
    } catch (NumberFormatException e) {
        return 0;
    }
}
```

This works, but the exception handling is mixed with the business logic.

An imperative pipeline might look like:

```java
for (String value : values) {
    try {
        int number = Integer.parseInt(value);
        process(number);
    } catch (NumberFormatException e) {
        log.warn("Invalid number: {}", value);
    }
}
```

This is often perfectly reasonable.

Functional programming does **not** mean that `try/catch` should never be used.

The goal is to avoid unnecessary exception-handling complexity inside composable functions.

---

# 5. Exceptions Inside Stream Pipelines

Consider:

```java
List<String> values = List.of("10", "20", "abc", "40");

List<Integer> numbers = values.stream()
        .map(Integer::parseInt)
        .toList();
```

`parseInt()` throws for `"abc"`.

The entire stream operation terminates with an exception.

Conceptually:

```text
10  -> 10
20  -> 20
abc -> Exception
40  -> never processed
```

This is important:

> A Stream pipeline does not automatically isolate exceptions for individual elements.

One exception can terminate the entire pipeline.

---

# 6. Handling Exceptions Inside a Lambda

One approach is to use `try/catch` inside the lambda:

```java
List<Integer> numbers = values.stream()
        .map(value -> {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return 0;
            }
        })
        .toList();
```

This works.

However, the exception-handling logic becomes embedded inside the transformation.

This can become repetitive:

```java
.map(value -> {
    try {
        return operation(value);
    } catch (Exception e) {
        return fallback;
    }
})
```

A reusable abstraction is usually cleaner.

---

# 7. Wrapper Functional Interface for Checked Exceptions

A common technique is to define a functional interface that permits checked exceptions.

```java
@FunctionalInterface
interface ThrowingFunction<T, R> {

    R apply(T value) throws Exception;
}
```

Now we can write:

```java
ThrowingFunction<Path, String> reader =
        Files::readString;
```

This is valid because the functional interface explicitly allows:

```java
throws Exception
```

---

# 8. Converting a Throwing Function to a Normal Function

We can create an adapter:

```java
static <T, R> Function<T, R> unchecked(
        ThrowingFunction<T, R> function) {

    return value -> {
        try {
            return function.apply(value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    };
}
```

Usage:

```java
List<Path> files = List.of(
        Path.of("a.txt"),
        Path.of("b.txt")
);

List<String> contents = files.stream()
        .map(unchecked(Files::readString))
        .toList();
```

The adapter converts:

```text
ThrowingFunction<T, R>
        |
        v
Function<T, R>
```

while wrapping checked exceptions.

---

# 9. Exception Wrapping

A checked exception can be wrapped:

```java
try {
    return Files.readString(path);
} catch (IOException e) {
    throw new UncheckedIOException(e);
}
```

Java provides specialized unchecked wrappers such as:

```java
UncheckedIOException
```

This is preferable to blindly wrapping every `IOException` in a generic `RuntimeException`.

Example:

```java
Function<Path, String> reader = path -> {
    try {
        return Files.readString(path);
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
};
```

---

# 10. Why Blind Exception Wrapping Can Be Dangerous

Consider:

```java
.map(value -> {
    try {
        return process(value);
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
})
```

Problems include:

* Original exception type becomes less obvious
* Recovery becomes harder
* Stack traces become less meaningful
* Callers cannot easily distinguish expected failures
* Business failures and programming bugs may be treated identically

Exception wrapping should therefore be deliberate.

---

# 11. Exception Handling with Optional

`Optional` can represent the absence of a successful result.

For example:

```java
static Optional<Integer> parseInteger(String value) {
    try {
        return Optional.of(Integer.parseInt(value));
    } catch (NumberFormatException e) {
        return Optional.empty();
    }
}
```

Usage:

```java
Optional<Integer> result = parseInteger("123");
```

Success:

```java
Optional[123]
```

Failure:

```java
Optional.empty()
```

This works well when the only information needed about failure is:

```text
Success
OR
No result
```

---

# 12. Optional Is Not a General Error Type

Avoid using `Optional` when callers need to know **why** the operation failed.

For example:

```text
Optional.empty()
```

cannot distinguish:

```text
Invalid input
Database unavailable
Permission denied
Resource not found
Timeout
```

If failure information matters, a Result-like abstraction is more appropriate.

---

# 13. Result-Type Pattern

A common functional pattern is:

```text
Result<T>
    |
    +---- Success<T>
    |
    +---- Failure<Exception>
```

For example:

```java
sealed interface Result<T>
        permits Success, Failure {
}
```

Success:

```java
record Success<T>(T value) implements Result<T> {
}
```

Failure:

```java
record Failure<T>(Exception error) implements Result<T> {
}
```

Now a function can explicitly return:

```java
Result<Integer>
```

instead of:

```java
Integer
```

with an implicit possibility of throwing an exception.

---

# 14. Example Result-Based Parsing

```java
static Result<Integer> parse(String value) {
    try {
        return new Success<>(Integer.parseInt(value));
    } catch (NumberFormatException e) {
        return new Failure<>(e);
    }
}
```

Usage:

```java
Result<Integer> result = parse("123");
```

The caller can explicitly handle:

```java
if (result instanceof Success<Integer> success) {
    System.out.println(success.value());
} else if (result instanceof Failure<Integer> failure) {
    System.out.println(failure.error());
}
```

The important conceptual difference is:

```text
Exception-based
----------------
Function returns T
Failure escapes through exception


Result-based
----------------
Function returns Result<T>
Failure becomes part of the returned value
```

---

# 15. Composing Result-Based Operations

The real advantage of a Result type appears when multiple operations can fail.

Suppose:

```text
String
  |
  v
parse
  |
  v
validate
  |
  v
transform
  |
  v
save
```

Every operation may fail.

A Result abstraction can represent:

```text
Result<A>
   |
   v
Result<B>
   |
   v
Result<C>
```

Conceptually:

```text
Success
   |
   +--> next operation
            |
            +--> Success
            |
            +--> Failure

Failure
   |
   +--> propagate failure
```

This allows failures to propagate without repeated `try/catch`.

---

# 16. Result `map()` and `flatMap()`

A Result-like type can provide:

```java
<R> Result<R> map(Function<T, R> mapper);
```

and:

```java
<R> Result<R> flatMap(Function<T, Result<R>> mapper);
```

Conceptually:

```text
map
--------------------
Result<T>
   |
   v
Function<T, R>
   |
   v
Result<R>
```

while:

```text
flatMap
--------------------
Result<T>
   |
   v
Function<T, Result<R>>
   |
   v
Result<R>
```

This is similar to how `Optional.map()` and `Optional.flatMap()` work.

---

# 17. Functional Error Propagation

Consider:

```java
Result<User> user = findUser(id);
```

Then:

```java
Result<Account> account =
        user.flatMap(this::findAccount);
```

Then:

```java
Result<Balance> balance =
        account.flatMap(this::loadBalance);
```

Conceptually:

```text
findUser
   |
   v
Result<User>
   |
   v
findAccount
   |
   v
Result<Account>
   |
   v
loadBalance
   |
   v
Result<Balance>
```

If any operation fails:

```text
Failure
  |
  v
propagate
  |
  v
propagate
```

without executing subsequent operations.

---

# 18. Stream Processing with Recoverable Failures

Suppose we have:

```java
List<String> values =
        List.of("10", "20", "invalid", "30");
```

Instead of terminating the entire stream, we can convert each element into a Result:

```java
List<Result<Integer>> results = values.stream()
        .map(MyParser::parse)
        .toList();
```

The result may conceptually be:

```text
Success(10)
Success(20)
Failure(NumberFormatException)
Success(30)
```

This allows the application to decide what to do with failures later.

For example:

```java
List<Integer> successfulValues = results.stream()
        .filter(result -> result instanceof Success<Integer>)
        .map(result -> ((Success<Integer>) result).value())
        .toList();
```

---

# 19. Fail-Fast vs Collecting Errors

There are two common strategies.

### Fail-fast

Stop processing when the first failure occurs.

```text
10 -> success
20 -> success
X  -> failure
     STOP
30 -> not processed
```

Useful when:

* later operations depend on earlier success
* continuing is unsafe
* transaction consistency matters

### Collect errors

Process every independent item and collect failures.

```text
10 -> success
20 -> success
X  -> failure
30 -> success
```

Useful for:

* batch validation
* CSV imports
* data processing
* bulk API requests
* reporting invalid records

The correct strategy depends on the business requirement.

---

# 20. Exception Handling in `map()`

A common anti-pattern is:

```java
stream.map(value -> {
    try {
        return process(value);
    } catch (Exception e) {
        log.error("Failed", e);
        return null;
    }
});
```

This introduces `null` into the pipeline.

Later:

```java
.filter(Objects::nonNull)
```

may hide the fact that failures occurred.

A Result-like approach preserves the information:

```java
.map(MyService::processSafely)
```

where:

```java
Result<T>
```

contains either success or failure.

---

# 21. `peek()` Is Not an Exception-Handling Mechanism

Avoid:

```java
stream
        .map(this::process)
        .peek(value -> {
            try {
                ...
            } catch (Exception e) {
                ...
            }
        });
```

`peek()` is primarily intended for debugging/observation and should not become a place for business error handling.

Prefer explicit transformations:

```java
.map(this::processSafely)
```

---

# 22. Checked Exceptions and Functional Interfaces

Java's standard functional interfaces do not declare checked exceptions.

For example:

```java
Function<T, R>
```

is:

```java
R apply(T t);
```

not:

```java
R apply(T t) throws Exception;
```

Similarly:

```java
Consumer<T>
Predicate<T>
Supplier<T>
```

do not support checked exceptions directly.

This is one reason developers create interfaces such as:

```java
@FunctionalInterface
interface ThrowingFunction<T, R> {
    R apply(T value) throws Exception;
}
```

Other possible abstractions include:

```java
ThrowingConsumer<T>
ThrowingSupplier<T>
ThrowingPredicate<T>
ThrowingRunnable
```

---

# 23. Designing a Throwing Functional Interface

A practical implementation might be:

```java
@FunctionalInterface
interface ThrowingFunction<T, R> {

    R apply(T value) throws Exception;

    static <T, R> Function<T, R> unchecked(
            ThrowingFunction<T, R> function) {

        return value -> {
            try {
                return function.apply(value);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
    }
}
```

Usage:

```java
List<String> contents = paths.stream()
        .map(ThrowingFunction.unchecked(Files::readString))
        .toList();
```

The important design principle is:

> Convert checked exceptions at a well-defined boundary rather than scattering `try/catch` throughout the pipeline.

---

# 24. Recovering from Exceptions

Sometimes an exception should be converted into a fallback value.

Example:

```java
static int parseOrDefault(String value, int defaultValue) {
    try {
        return Integer.parseInt(value);
    } catch (NumberFormatException e) {
        return defaultValue;
    }
}
```

Functional usage:

```java
List<Integer> numbers = values.stream()
        .map(value -> parseOrDefault(value, 0))
        .toList();
```

However, be careful with fallback values.

For example:

```java
"invalid" -> 0
```

may incorrectly imply that the input actually represented zero.

If failure has business significance, a Result-like representation is safer.

---

# 25. Recoverable vs Non-Recoverable Exceptions

Not every exception should be converted into a value.

### Often recoverable

```text
Invalid user input
Resource not found
Validation failure
Expected parsing failure
Business rule violation
```

### Often non-recoverable at the current layer

```text
OutOfMemoryError
StackOverflowError
JVM-level failures
Programming bugs
Invariant violations
```

Do not create a generic:

```java
catch (Throwable e)
```

just to make a functional pipeline "safe".

---

# 26. Functional Exception Handling and Side Effects

Logging is a side effect:

```java
log.error("Processing failed", exception);
```

Metrics are also side effects:

```java
metrics.increment("processing.failure");
```

Database writes are side effects:

```java
repository.save(entity);
```

Functional programming does not prohibit side effects.

Instead, a good design attempts to:

```text
Pure transformation
        |
        v
Business decision
        |
        v
Side-effect boundary
```

rather than mixing side effects into every transformation.

---

# 27. Exception Handling and Immutability

Functional error handling works especially well with immutable values.

For example:

```java
Result<User> user
```

is easier to reason about than:

```java
User user;
Exception error;
boolean successful;
String errorMessage;
```

The latter represents state spread across multiple mutable variables.

A Result-like value encapsulates the state:

```text
Result
 ├── Success(value)
 └── Failure(error)
```

---

# 28. Functional Exception Handling with `CompletableFuture`

`CompletableFuture` already provides functional-style error handling.

Example:

```java
CompletableFuture
        .supplyAsync(this::loadUser)
        .thenApply(this::loadAccount)
        .thenApply(this::calculateBalance)
        .exceptionally(error -> {
            log.error("Operation failed", error);
            return fallbackBalance();
        });
```

Important methods include:

```java
exceptionally()
handle()
whenComplete()
```

---

# 29. `exceptionally()` vs `handle()` vs `whenComplete()`

### `exceptionally()`

Used primarily for recovery:

```java
future.exceptionally(error -> fallback());
```

It executes when the previous stage fails.

---

### `handle()`

Handles both success and failure:

```java
future.handle((result, error) -> {
    if (error != null) {
        return fallback();
    }

    return transform(result);
});
```

Conceptually:

```text
Success -> result available
Failure -> exception available
```

---

### `whenComplete()`

Primarily for observing completion:

```java
future.whenComplete((result, error) -> {
    log.info("Operation completed");
});
```

It is commonly used for:

* logging
* metrics
* tracing
* cleanup

It does not primarily represent recovery.

---

# 30. Functional Exception Handling in Parallel Streams

Parallel streams require additional care.

Avoid:

```java
List<Result> results = new ArrayList<>();

values.parallelStream()
        .map(this::process)
        .forEach(results::add);
```

This introduces shared mutable state.

Prefer:

```java
List<Result> results = values.parallelStream()
        .map(this::process)
        .toList();
```

The Stream API handles collection of the resulting values.

However, the function itself should also be safe for concurrent execution.

---

# 31. Exception Handling and Parallel Streams

Parallel stream exceptions can be harder to reason about because multiple tasks may execute concurrently.

Important considerations:

* Exceptions may originate from worker threads
* Some work may already have executed before failure is observed
* Side effects may already have happened
* Recovery logic must be thread-safe
* Ordering may not be guaranteed
* Debugging can be harder

Therefore:

> Do not assume that parallel streams provide transactional failure semantics.

If processing has external side effects, carefully evaluate whether parallel streams are appropriate.

---

# 32. Functional Exception Handling in Batch Processing

Consider processing 1 million records.

A fail-fast approach:

```text
Record 1 -> success
Record 2 -> success
Record 3 -> failure
             |
             +--> stop entire batch
```

may be undesirable.

A Result-based approach:

```text
Record 1 -> Success
Record 2 -> Success
Record 3 -> Failure
Record 4 -> Success
...
Record N -> Success
```

allows the system to produce:

```text
Successful records
+
Failed records
+
Failure reasons
```

This is especially useful for:

* ETL pipelines
* payment reconciliation
* bulk imports
* data migration
* file processing
* validation systems

---

# 33. Error Classification

A production system should distinguish between error categories.

For example:

```java
sealed interface ProcessingResult
        permits Success, ValidationFailure, SystemFailure {
}
```

Conceptually:

```text
ProcessingResult
      |
      +---- Success
      |
      +---- ValidationFailure
      |
      +---- SystemFailure
```

This is more useful than:

```java
Result<T, Exception>
```

when the business logic needs to react differently to different failure classes.

---

# 34. Error Handling Should Match the Boundary

A useful design principle is:

> Handle an error at the layer that has enough information to make the correct decision.

For example:

```text
Repository
    |
    | DatabaseException
    v
Service
    |
    | Business decision
    v
Controller
    |
    | HTTP response
    v
Client
```

The repository should not necessarily decide that:

```text
DatabaseException -> HTTP 500
```

because HTTP is a higher-level concern.

Likewise, a low-level utility should not blindly swallow an exception.

---

# 35. Avoid Swallowing Exceptions

Bad:

```java
try {
    process();
} catch (Exception e) {
    // Ignore
}
```

This destroys important information.

Also dangerous:

```java
try {
    process();
} catch (Exception e) {
    return Optional.empty();
}
```

if the caller cannot distinguish:

```text
No value exists
```

from:

```text
Something went wrong
```

Failure information should be preserved when it matters.

---

# 36. Common Anti-Patterns

## 36.1 Catching `Exception` Everywhere

```java
catch (Exception e) {
    ...
}
```

Problem:

* hides the actual failure type
* makes recovery ambiguous
* can hide programming errors

---

## 36.2 Returning `null` on Failure

```java
.map(value -> {
    try {
        return process(value);
    } catch (Exception e) {
        return null;
    }
})
```

Problem:

* introduces nullability
* loses failure information
* may create later `NullPointerException`

---

## 36.3 Using Optional for Every Failure

```java
Optional.empty()
```

is not a replacement for every exception.

Use it when:

```text
absence is expected
```

not when:

```text
failure reason matters
```

---

## 36.4 Overusing `try/catch` Inside Lambdas

```java
.map(x -> {
    try {
        ...
    } catch (...) {
        ...
    }
})
```

Repeated patterns indicate that an abstraction may be missing.

---

## 36.5 Swallowing Exceptions

```java
catch (Exception ignored) {
}
```

This can make production failures extremely difficult to diagnose.

---

## 36.6 Side Effects During Recovery

Avoid recovery logic that silently changes unrelated state:

```java
.exceptionally(error -> {
    database.delete(...);
    metrics.reset();
    return fallback();
});
```

Recovery should have clearly defined semantics.

---

# 37. Best Practices

### 1. Don't eliminate exceptions just for the sake of functional programming

Traditional `try/catch` is often the clearest solution.

### 2. Make expected failures explicit

Use:

```text
Optional
Result
domain-specific error types
```

when appropriate.

### 3. Preserve failure information

Avoid converting every failure into:

```java
null
```

or:

```java
Optional.empty()
```

### 4. Keep transformation functions simple

Prefer:

```java
.map(this::parse)
```

over large blocks containing business logic and exception handling.

### 5. Handle errors at the correct architectural boundary

The layer that understands the error should decide how to handle it.

### 6. Don't swallow exceptions

Always have a deliberate reason for suppressing an exception.

### 7. Be careful with side effects

Especially when using:

```text
parallelStream()
CompletableFuture
```

### 8. Use domain-specific error types

When business logic needs to distinguish failures.

### 9. Prefer composition when the pipeline is naturally compositional

Result-like abstractions can be valuable when many operations can fail.

### 10. Optimize for readability

Functional code is useful only when it makes the system easier to understand and maintain.

---

# 38. Performance Considerations

Functional exception handling can introduce additional objects and abstraction layers.

Potential costs include:

* Result object allocation
* wrapper object allocation
* exception object creation
* lambda invocation
* boxing
* stream pipeline overhead
* stack trace generation

However, correctness and clarity are usually more important than eliminating small abstraction costs.

The biggest performance concern is often **exception frequency**.

Exceptions are generally expensive compared with ordinary control flow, particularly when stack traces are created.

Therefore:

```java
try {
    Integer.parseInt(value);
} catch (NumberFormatException e) {
    // expected for a large percentage of inputs
}
```

may be inappropriate if invalid input is extremely common.

If failure is expected and frequent, explicit validation may be better:

```java
if (isValidInteger(value)) {
    ...
}
```

The right choice depends on workload and profiling.

---

# 39. Exception Handling vs Result Types

| Aspect                     | Exceptions              | Result Type                     |
| -------------------------- | ----------------------- | ------------------------------- |
| Failure representation     | Control flow            | Data                            |
| Composition                | Moderate                | Strong                          |
| Checked failure visibility | Depends on API          | Explicit                        |
| Stack trace                | Available               | Not automatic                   |
| Boilerplate                | Low for imperative code | Higher initially                |
| Stream integration         | Can be awkward          | Natural                         |
| Recovery                   | `catch`                 | Transform/recover               |
| Business error modeling    | Possible                | Often clearer                   |
| Java standard support      | Strong                  | No general built-in type        |
| Best fit                   | Exceptional conditions  | Expected/representable failures |

---

# 40. When Should You Use Which?

### Use exceptions when:

```text
Failure is exceptional
Failure should propagate through layers
The caller cannot reasonably recover
Existing Java APIs naturally use exceptions
```

### Use Optional when:

```text
A value may legitimately be absent
The reason for absence is not important
```

### Use Result-like types when:

```text
Failure is an expected outcome
The caller needs failure information
Multiple fallible operations need composition
Batch processing should continue after individual failures
```

### Use traditional imperative handling when:

```text
try/catch is substantially clearer
The operation has complex recovery logic
The functional abstraction would obscure the business logic
```

---

# 41. Real-World Example

Consider payment processing:

```text
Validate Payment
       |
       v
Reserve Funds
       |
       v
Process Payment
       |
       v
Update Ledger
       |
       v
Publish Event
```

Each step may fail.

A naive implementation might use:

```java
try {
    validate(payment);
    reserveFunds(payment);
    process(payment);
    updateLedger(payment);
    publishEvent(payment);
} catch (Exception e) {
    ...
}
```

A functional/result-oriented design can model each operation explicitly:

```text
Result<ValidatedPayment>
        |
        v
Result<ReservedPayment>
        |
        v
Result<ProcessedPayment>
        |
        v
Result<LedgerEntry>
        |
        v
Result<Event>
```

This can make business failure states explicit.

However, payment systems also involve:

* transactions
* idempotency
* retries
* distributed failures
* compensation
* external services

Therefore, a Result type alone does **not** solve distributed transaction problems.

This distinction is important at SDE-2/SDE-3 level.

---

# 42. Functional Exception Handling vs Retry

Exception handling and retry are different concerns.

Exception:

```text
Operation failed
```

Retry:

```text
Should we execute the operation again?
```

For example:

```text
Timeout
   |
   +--> retry may be appropriate

Invalid request
   |
   +--> retry usually makes no sense
```

A robust system should classify errors before deciding whether to retry.

---

# 43. Functional Exception Handling and Idempotency

Retries become dangerous when operations are not idempotent.

For example:

```text
Charge customer
    |
    +--> timeout
    |
    +--> retry
```

The first request may have succeeded even though the client received a timeout.

Therefore:

```text
Exception
   ↓
Retry
   ↓
Potential duplicate side effect
```

Functional exception handling must therefore be considered together with:

* idempotency
* retry policies
* transaction boundaries
* distributed systems semantics

This is especially important for backend SDE-2/SDE-3 interviews.

---

# 44. Debugging Functional Error Pipelines

Functional pipelines can sometimes make stack traces less obvious.

For example:

```java
users.stream()
        .map(this::validate)
        .map(this::transform)
        .map(this::persist)
        .toList();
```

If an exception occurs, debugging may require identifying which stage failed.

Good practices include:

```java
.map(this::validate)
.map(this::transform)
.map(this::persist)
```

with meaningful method names rather than large inline lambdas.

Logging should also include:

```text
entity ID
operation
error type
correlation/request ID
relevant context
```

without exposing sensitive information.

---

# 45. Interview Questions

## SDE-1

### Q1. Can checked exceptions be thrown directly from `Function<T, R>`?

No.

`Function<T, R>.apply()` does not declare checked exceptions.

---

### Q2. How can you use a method that throws a checked exception inside a Stream?

Common approaches include:

* `try/catch` inside the lambda
* wrapping the exception
* using a custom `ThrowingFunction`
* converting the operation into a Result-like abstraction

---

### Q3. Can exceptions occur inside Stream operations?

Yes.

An exception can occur during an intermediate or terminal operation and can terminate stream processing.

---

### Q4. Can Optional replace exceptions?

No.

`Optional` represents presence/absence, not arbitrary failure information.

---

### Q5. What happens when one element throws an exception during stream processing?

The stream operation normally terminates exceptionally, and later elements are not guaranteed to be processed.

---

## SDE-2

### Q6. Why are checked exceptions awkward with Java functional interfaces?

Because standard functional interfaces such as `Function`, `Predicate`, and `Consumer` do not declare checked exceptions.

---

### Q7. How would you design a functional interface supporting checked exceptions?

Example:

```java
@FunctionalInterface
interface ThrowingFunction<T, R> {
    R apply(T value) throws Exception;
}
```

Then provide an adapter to convert it into a standard functional interface.

---

### Q8. When would you use Optional versus a Result-like type?

Use `Optional` when only presence/absence matters.

Use a Result-like abstraction when callers need to distinguish successful results from different failure conditions.

---

### Q9. Why is returning `null` from a failed Stream transformation problematic?

Because it loses the reason for failure and introduces nullability into the pipeline.

---

### Q10. How would you process a batch where some records can fail but processing should continue?

Convert each record into an explicit result:

```text
Record -> Result<Record>
```

and separate successes from failures after processing.

---

### Q11. What is the difference between fail-fast and error accumulation?

Fail-fast stops processing after a failure.

Error accumulation continues processing independent items and collects failures.

---

### Q12. Why shouldn't `peek()` be used for exception handling?

`peek()` is primarily an observation/debugging operation, not a business transformation or error-handling abstraction.

---

## SDE-3

### Q13. When would you prefer exceptions over Result types?

When failure is truly exceptional, should propagate through the call stack, or when the surrounding Java API and architecture already use exceptions naturally.

---

### Q14. How would you model domain-specific failures?

Use explicit domain error types rather than exposing low-level infrastructure exceptions directly.

For example:

```text
PaymentResult
 ├── Success
 ├── InsufficientFunds
 ├── PaymentRejected
 ├── ProviderTimeout
 └── ProviderUnavailable
```

---

### Q15. What are the trade-offs of Result-based error handling?

Advantages:

* explicit failure
* composability
* predictable control flow
* easier batch processing
* better domain modeling

Disadvantages:

* additional types
* more object allocation
* potentially more boilerplate
* not part of Java's standard general-purpose API
* may be unnecessary for simple code

---

### Q16. How does functional exception handling interact with parallel streams?

Failures may occur concurrently, side effects may already have happened, and debugging/recovery can become more complicated.

Parallel streams do not provide transactional semantics.

---

### Q17. How would you handle exceptions in a `CompletableFuture` pipeline?

Use:

```java
exceptionally()
handle()
whenComplete()
```

depending on whether the requirement is:

```text
recover
inspect both success/failure
observe completion
```

---

### Q18. How does exception handling relate to retries?

An exception indicates failure; it does not automatically mean retry is safe.

Retry decisions should consider:

* exception type
* transient vs permanent failure
* idempotency
* retry count
* backoff
* system load

---

### Q19. Why can blindly wrapping checked exceptions be an architectural smell?

Because it can hide meaningful failure semantics and push poorly modeled errors through the system.

---

### Q20. How would you design a functional payment-processing pipeline where individual operations can fail?

Model each expected business failure explicitly, preserve failure information, define clear recovery boundaries, and combine the design with:

* idempotency
* retry policies
* transaction boundaries
* compensation
* observability
* distributed-system failure semantics

---

# 46. Quick Revision

```text
Functional Exception Handling
│
├── Exceptions
│   ├── Control flow
│   └── Can terminate stream pipelines
│
├── Optional
│   ├── Represents absence
│   └── Not a general error container
│
├── Result Pattern
│   ├── Success<T>
│   └── Failure<E>
│
├── Checked Exceptions
│   ├── Not supported directly by Function<T,R>
│   └── Can use ThrowingFunction
│
├── Stream Pipelines
│   ├── Exception can terminate pipeline
│   └── Result can preserve per-element failures
│
├── CompletableFuture
│   ├── exceptionally()
│   ├── handle()
│   └── whenComplete()
│
├── Important Principles
│   ├── Don't swallow exceptions
│   ├── Don't return null for failures
│   ├── Don't use Optional for every error
│   ├── Preserve failure information
│   └── Handle errors at the correct boundary
│
└── SDE-3
    ├── Domain error modeling
    ├── Retry semantics
    ├── Idempotency
    ├── Concurrency
    ├── Distributed failures
    └── Production observability
```

---

# 47. Key Takeaways

1. **Functional programming does not eliminate exceptions.**
2. Java's standard functional interfaces do not directly support checked exceptions.
3. `try/catch` inside lambdas is valid but can become repetitive.
4. `ThrowingFunction`-style adapters can isolate checked-exception handling.
5. `Optional` represents absence, not arbitrary failure.
6. Result-like types make expected failures explicit and composable.
7. A Stream pipeline normally terminates when an exception escapes.
8. Result-based processing can isolate failures for independent batch items.
9. `CompletableFuture` provides functional-style asynchronous error handling.
10. Functional error handling should be designed together with **retries, idempotency, transactions, and distributed-system semantics**.
11. Avoid swallowing exceptions or converting meaningful failures into `null`.
12. Functional abstractions should improve clarity rather than make simple imperative code unnecessarily complicated.

---

# 48. Related Topics

* [36-Optional-Pitfalls](../04-Optional/36-Optional-Pitfalls.md)
* [38-Function-Composition-Patterns](./38-Function-Composition-Patterns.md)
* [39-Functional-Programming-with-Concurrency](./39-Functional-Programming-with-Concurrency.md)
* [40-Immutability-and-Concurrency](./40-Immutability-and-Concurrency.md)
* [43-Performance-Considerations](./43-Performance-Considerations.md)
* [44-Common-Mistakes-and-Anti-Patterns](./44-Common-Mistakes-and-Anti-Patterns.md)
* [45-Functional-Programming-Interview-Questions](./45-Functional-Programming-Interview-Questions.md)

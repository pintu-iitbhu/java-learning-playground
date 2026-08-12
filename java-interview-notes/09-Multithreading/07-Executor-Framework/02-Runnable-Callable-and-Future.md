# Runnable, Callable and Future

> **Package:** `java.lang` / `java.util.concurrent`

## 1. Overview

`Runnable`, `Callable`, and `Future` are fundamental abstractions in Java's Executor Framework.

They solve three different problems:

```text
Runnable
   ↓
Represents a task

Callable<T>
   ↓
Represents a task that returns a result

Future<T>
   ↓
Represents the result of an asynchronous computation
```

Together:

```text
Task Definition
      ↓
Runnable / Callable
      ↓
ExecutorService
      ↓
Asynchronous Execution
      ↓
Future
      ↓
Result / Completion / Cancellation
```

Understanding these three interfaces is essential before studying:

* `ThreadPoolExecutor`
* `CompletableFuture`
* asynchronous programming
* task cancellation
* executor internals

---

# 2. Runnable

`Runnable` is the simplest task abstraction.

```java
@FunctionalInterface
public interface Runnable {
    void run();
}
```

It represents an operation that:

* takes no argument
* returns no result
* does not declare checked exceptions

Example:

```java
Runnable task = () -> {
    System.out.println("Processing task");
};
```

Execute directly:

```java
task.run();
```

However, calling `run()` directly does **not** create a new thread.

---

# 3. run() vs start()

This is one of the most important beginner interview questions.

```java
Thread thread = new Thread(() -> {
    System.out.println(
        Thread.currentThread().getName()
    );
});

thread.run();
```

This executes synchronously on the current thread.

Whereas:

```java
thread.start();
```

requests execution on a new thread.

Conceptually:

```text
run()
 ↓
Normal method call
 ↓
Current thread


start()
 ↓
JVM/OS thread execution
 ↓
New thread
```

The Executor Framework normally handles the execution mechanism for you.

---

# 4. Runnable with ExecutorService

Instead of manually creating a thread:

```java
Thread thread = new Thread(task);
thread.start();
```

we can submit the task:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(4);

executor.execute(task);
```

The Executor decides how the task will be executed.

---

# 5. Runnable with execute()

```java
executor.execute(() -> {
    System.out.println("Processing");
});
```

`execute()` accepts:

```java
Runnable
```

and returns:

```text
void
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(2);

executor.execute(() -> {
    System.out.println(
        "Task running on " +
        Thread.currentThread().getName()
    );
});

executor.shutdown();
```

---

# 6. Runnable with submit()

A `Runnable` can also be submitted using:

```java
Future<?> future = executor.submit(task);
```

Although `Runnable` itself doesn't return a result, `submit()` returns a `Future`.

```java
Runnable task = () -> {
    System.out.println("Processing");
};

Future<?> future = executor.submit(task);
```

The returned `Future<?>` can be used to:

* wait for completion
* check completion
* cancel the task
* observe task failure through `get()`

---

# 7. Callable

`Callable` is designed for tasks that produce a result.

Conceptually:

```java
@FunctionalInterface
public interface Callable<V> {
    V call() throws Exception;
}
```

Example:

```java
Callable<Integer> task = () -> {
    return 100;
};
```

Unlike `Runnable`, `Callable`:

* returns a value
* can throw checked exceptions

---

# 8. Runnable vs Callable

| Feature                      | Runnable       | Callable    |
| ---------------------------- | -------------- | ----------- |
| Method                       | `run()`        | `call()`    |
| Return value                 | No             | Yes         |
| Return type                  | `void`         | `V`         |
| Checked exceptions           | Cannot declare | Can declare |
| Used with ExecutorService    | Yes            | Yes         |
| Usually combined with Future | Optional       | Usually     |

Example:

```java
Runnable runnable = () -> {
    System.out.println("Done");
};
```

vs:

```java
Callable<Integer> callable = () -> {
    return 42;
};
```

---

# 9. Callable with ExecutorService

A `Callable` is normally submitted using:

```java
Future<Integer> future =
        executor.submit(callable);
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(2);

Callable<Integer> task = () -> {
    return 42;
};

Future<Integer> future =
        executor.submit(task);

Integer result = future.get();

System.out.println(result);

executor.shutdown();
```

Output:

```text
42
```

---

# 10. Why Future Is Needed

Consider:

```java
Callable<Integer> task = () -> {
    return calculateValue();
};
```

The task may execute asynchronously.

The calling thread needs some representation of the eventual result.

That representation is:

```text
Future<T>
```

Conceptually:

```text
Caller
   |
   | submit(Callable)
   ↓
ExecutorService
   |
   ↓
Task executes asynchronously
   |
   ↓
Future<T>
   |
   ↓
Result available later
```

---

# 11. Future

`Future<V>` represents the result of an asynchronous computation.

It allows the caller to interact with a computation that may still be running.

Important operations include:

```java
V get();

V get(long timeout, TimeUnit unit);

boolean cancel(boolean mayInterruptIfRunning);

boolean isCancelled();

boolean isDone();
```

---

# 12. Basic Future Example

```java
ExecutorService executor =
        Executors.newFixedThreadPool(2);

Future<Integer> future =
        executor.submit(() -> {

            Thread.sleep(1000);

            return 100;

        });

System.out.println("Task submitted");

Integer result = future.get();

System.out.println("Result: " + result);

executor.shutdown();
```

Execution conceptually looks like:

```text
Main Thread
    |
    | submit()
    ↓
Executor
    |
    ├──────────────→ Worker Thread
    |                    |
    |                    ↓
    |                 calculate
    |
    ↓
Future
    |
    | get()
    ↓
wait
    |
    ↓
Result
```

---

# 13. Future.get()

The most commonly used operation is:

```java
future.get();
```

It waits until the asynchronous computation completes.

Example:

```java
Future<Integer> future =
        executor.submit(() -> {
            Thread.sleep(3000);
            return 100;
        });

Integer result = future.get();
```

If the computation takes three seconds, the calling thread may block for approximately three seconds.

This is important:

> `Future` enables asynchronous task submission, but `get()` itself is a blocking operation.

---

# 14. Timed get()

Instead of waiting indefinitely:

```java
future.get();
```

you can specify a timeout:

```java
future.get(
    2,
    TimeUnit.SECONDS
);
```

Example:

```java
try {
    Integer result =
            future.get(
                2,
                TimeUnit.SECONDS
            );
} catch (TimeoutException e) {
    System.out.println(
        "Task did not complete in time"
    );
}
```

Possible exceptions include:

```java
InterruptedException
ExecutionException
TimeoutException
```

---

# 15. InterruptedException

`get()` can throw:

```java
InterruptedException
```

This means the thread waiting for the result was interrupted.

Example:

```java
try {
    Integer result = future.get();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

A common best practice is to restore the interrupted status:

```java
Thread.currentThread().interrupt();
```

rather than silently swallowing the interruption.

---

# 16. ExecutionException

Suppose the task fails:

```java
Callable<Integer> task = () -> {
    throw new IllegalStateException(
        "Something went wrong"
    );
};
```

Submit:

```java
Future<Integer> future =
        executor.submit(task);
```

The exception is associated with the asynchronous computation.

When the caller invokes:

```java
future.get();
```

it receives:

```java
ExecutionException
```

The original exception can be retrieved using:

```java
e.getCause();
```

Example:

```java
try {
    future.get();
} catch (ExecutionException e) {

    Throwable cause = e.getCause();

    System.out.println(
        "Task failed: " + cause
    );
}
```

Conceptually:

```text
Worker Thread
     |
     ↓
Exception
     |
     ↓
Future
     |
     ↓
get()
     |
     ↓
ExecutionException
     |
     ↓
getCause()
     |
     ↓
Original Exception
```

---

# 17. isDone()

```java
future.isDone();
```

Returns `true` when the computation has completed.

Completion includes:

* normal completion
* exceptional completion
* cancellation

Example:

```java
if (future.isDone()) {
    System.out.println(
        "Task completed"
    );
}
```

Important:

```text
isDone() == true
```

does not necessarily mean:

```text
Task succeeded
```

It only means the computation has reached a terminal state.

---

# 18. isCancelled()

```java
future.isCancelled();
```

Returns `true` if the task was cancelled before it completed.

Example:

```java
if (future.isCancelled()) {
    System.out.println(
        "Task was cancelled"
    );
}
```

---

# 19. cancel()

A Future can be cancelled:

```java
future.cancel(true);
```

The parameter indicates whether the executor should attempt to interrupt the executing thread if the task has already started.

There are two important cases.

### Task has not started

```text
Queue
  ↓
Task
  ↓
cancel()
```

The task may be prevented from executing.

### Task is already running

```text
Worker Thread
      ↓
Running Task
      ↓
cancel(true)
      ↓
interrupt()
```

The task receives an interruption request.

---

# 20. Cancellation Does Not Mean Forceful Termination

This is a critical concept.

```java
future.cancel(true);
```

does **not** forcibly kill the worker thread.

Instead, it may interrupt the executing thread.

For example:

```java
Future<?> future = executor.submit(() -> {

    while (!Thread.currentThread().isInterrupted()) {
        doWork();
    }

});
```

The task cooperates with interruption.

A task that ignores interruption may continue running.

---

# 21. Cancellation and InterruptedException

Blocking operations such as:

```java
Thread.sleep()
```

can respond to interruption.

Example:

```java
Future<?> future = executor.submit(() -> {

    try {
        while (true) {
            doWork();

            Thread.sleep(1000);
        }

    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();

        cleanup();
    }
});
```

Cancellation:

```java
future.cancel(true);
```

can cause the sleeping thread to receive `InterruptedException`.

---

# 22. Future State Model

A simplified Future lifecycle:

```text
             submit()
                |
                ↓
             PENDING
             /     \
            /       \
           ↓         ↓
       RUNNING    cancel()
          |           |
          ↓           ↓
      COMPLETED    CANCELLED
       /     \
      ↓       ↓
 SUCCESS    FAILURE
```

A Future can therefore represent:

```text
Successful completion
Exceptional completion
Cancellation
```

---

# 23. Runnable + Future

A `Runnable` does not produce a meaningful result:

```java
Runnable task = () -> {
    System.out.println("Done");
};
```

But:

```java
Future<?> future =
        executor.submit(task);
```

still gives us a completion handle.

```java
future.get();
```

For a successful Runnable, the result is generally:

```text
null
```

Example:

```java
Runnable task = () -> {
    System.out.println("Processing");
};

Future<?> future =
        executor.submit(task);

future.get();
```

Here, `get()` is useful for waiting for completion and observing failure.

---

# 24. submit(Runnable, result)

`ExecutorService` also provides:

```java
<T> Future<T> submit(
    Runnable task,
    T result
);
```

Example:

```java
Runnable task = () -> {
    System.out.println(
        "Processing"
    );
};

Future<String> future =
        executor.submit(
            task,
            "SUCCESS"
        );

String result = future.get();
```

The task itself doesn't return the value.

The supplied value becomes the Future's result after successful completion.

---

# 25. Callable Can Throw Checked Exceptions

This is one of the main differences between `Runnable` and `Callable`.

```java
Callable<String> task = () -> {

    if (someCondition()) {
        throw new IOException(
            "Unable to read file"
        );
    }

    return "SUCCESS";
};
```

`Callable.call()` allows:

```java
throws Exception
```

This makes it convenient for operations involving:

* file I/O
* database access
* network calls
* other checked-exception APIs

---

# 26. Runnable Cannot Declare Checked Exceptions

This is not valid:

```java
Runnable task = () -> {
    throw new IOException();
};
```

because `Runnable.run()` does not declare checked exceptions.

You must handle the checked exception:

```java
Runnable task = () -> {
    try {
        readFile();
    } catch (IOException e) {
        // handle exception
    }
};
```

Or use `Callable`:

```java
Callable<String> task = () -> {
    return readFile();
};
```

---

# 27. Runnable vs Callable vs Future

Think of them as different abstractions:

```text
Runnable
    ↓
"What work should be done?"

Callable<T>
    ↓
"What work should be done
 and what result should it produce?"

Future<T>
    ↓
"What is the state/result of
 that asynchronous computation?"
```

---

# 28. Complete Example

```java
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Example {

    public static void main(String[] args)
            throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        Runnable runnable = () -> {
            System.out.println(
                "Runnable executed by " +
                Thread.currentThread().getName()
            );
        };

        executor.execute(runnable);

        Callable<Integer> callable = () -> {

            System.out.println(
                "Callable executed by " +
                Thread.currentThread().getName()
            );

            return 42;
        };

        Future<Integer> future =
                executor.submit(callable);

        Integer result = future.get();

        System.out.println(
            "Result = " + result
        );

        executor.shutdown();
    }
}
```

---

# 29. Multiple Callable Tasks

Suppose we need to perform multiple independent operations:

```java
Callable<Integer> task1 = () -> calculateA();

Callable<Integer> task2 = () -> calculateB();

Callable<Integer> task3 = () -> calculateC();
```

Submit them:

```java
Future<Integer> future1 =
        executor.submit(task1);

Future<Integer> future2 =
        executor.submit(task2);

Future<Integer> future3 =
        executor.submit(task3);
```

Retrieve:

```java
Integer result1 = future1.get();
Integer result2 = future2.get();
Integer result3 = future3.get();
```

Conceptually:

```text
             Executor
                |
       ┌────────┼────────┐
       ↓        ↓        ↓
    Task 1   Task 2   Task 3
       ↓        ↓        ↓
    Future   Future   Future
       ↓        ↓        ↓
   Result 1 Result 2 Result 3
```

---

# 30. A Common Problem with Multiple Futures

Consider:

```java
Future<A> futureA = executor.submit(taskA);
Future<B> futureB = executor.submit(taskB);
Future<C> futureC = executor.submit(taskC);

A a = futureA.get();
B b = futureB.get();
C c = futureC.get();
```

Suppose:

```text
Task A = 10 seconds
Task B = 1 second
Task C = 1 second
```

If `futureA.get()` is called first:

```text
get(A)
 ↓
wait 10 seconds
 ↓
get(B)
 ↓
already completed
 ↓
get(C)
 ↓
already completed
```

The tasks may have executed concurrently, but result consumption is sequential.

This limitation is one reason Java provides higher-level abstractions such as:

```text
CompletionService
CompletableFuture
```

which are covered later.

---

# 31. Future Is a Blocking Abstraction

A common misconception is:

> "Future means non-blocking."

Not necessarily.

Submitting a task is asynchronous:

```java
Future<Integer> future =
        executor.submit(task);
```

But:

```java
future.get();
```

is potentially blocking.

Therefore:

```text
submit()
    ↓
asynchronous task submission

get()
    ↓
potentially blocking result retrieval
```

---

# 32. Future and Thread Safety

A `Future` is designed to coordinate with an asynchronous computation.

The Future abstraction handles synchronization between:

```text
Producer
   ↓
Task execution
   ↓
Result
   ↓
Consumer
```

The caller does not need to manually synchronize access to the Future's completion state.

However, the actual objects produced by the task may themselves require thread-safe handling depending on how they are shared.

---

# 33. Future vs CompletableFuture

`Future` provides relatively basic asynchronous coordination.

```text
Future
    |
    +── get()
    +── cancel()
    +── isDone()
    +── isCancelled()
```

`CompletableFuture` provides a much richer composition model:

```text
CompletableFuture
    |
    +── thenApply()
    +── thenCompose()
    +── thenCombine()
    +── allOf()
    +── anyOf()
    +── exceptionally()
    +── handle()
    +── whenComplete()
```

Conceptually:

```text
Future
  ↓
Wait for result


CompletableFuture
  ↓
Compose asynchronous computations
```

This distinction becomes important when studying asynchronous programming.

---

# 34. Exception Handling Summary

### `Runnable` + `execute()`

An exception escaping the task is handled by the executor/thread's uncaught-exception mechanism.

### `Runnable` + `submit()`

The exception is captured by the Future and is observable through `get()` as an `ExecutionException`.

### `Callable` + `submit()`

An exception from `call()` is captured and is observable through `get()` as an `ExecutionException`.

Conceptually:

```text
execute()
    ↓
Exception
    ↓
Uncaught exception handling


submit()
    ↓
Exception
    ↓
Future
    ↓
get()
    ↓
ExecutionException
```

---

# 35. Common Mistakes

## Mistake 1 — Calling run() instead of start()

```java
thread.run();
```

does not create a new thread.

---

## Mistake 2 — Assuming submit() is non-blocking forever

Submitting is asynchronous, but:

```java
future.get();
```

can block.

---

## Mistake 3 — Ignoring Future failures

```java
executor.submit(task);
```

without ever checking the Future can make task failures less visible to the caller.

---

## Mistake 4 — Assuming cancel(true) kills the task

It requests interruption.

The task must cooperate.

---

## Mistake 5 — Swallowing InterruptedException

Avoid:

```java
catch (InterruptedException e) {
    // do nothing
}
```

Usually restore the interrupt status:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

# 36. Interview Questions

## Basic

1. What is `Runnable`?
2. What is `Callable`?
3. What is `Future`?
4. Difference between `Runnable` and `Callable`?
5. Why does Callable have a generic return type?
6. What does `Future.get()` do?
7. What does `Future.isDone()` mean?
8. What does `Future.cancel()` do?
9. Difference between `execute()` and `submit()`?
10. Why does `submit()` return a Future?

## Intermediate

11. Why can `Callable` throw checked exceptions?
12. How are exceptions handled with `submit()`?
13. What happens when `Future.get()` is called before task completion?
14. What is the difference between `isDone()` and `isCancelled()`?
15. Does `cancel(true)` guarantee task termination?
16. What happens if a task ignores interruption?
17. Why might `Future.get()` cause thread starvation?
18. What happens when multiple Futures are consumed sequentially?
19. How would you implement a timeout for a Future?
20. Why would you prefer `CompletableFuture` over `Future`?

## SDE2 / SDE3

21. Design asynchronous execution for multiple downstream services.
22. How would you avoid blocking on multiple Futures?
23. How would you propagate cancellation across dependent tasks?
24. How would you handle partial failures?
25. How would you implement a timeout for each asynchronous operation?
26. How would you prevent executor starvation caused by blocking `Future.get()` calls?
27. How would you aggregate results from multiple asynchronous tasks?
28. When should you use `Future`, `CompletionService`, or `CompletableFuture`?
29. How would you handle graceful cancellation of a long-running Callable?
30. How would you design asynchronous workflows with dependencies between tasks?

---

# 37. Key Takeaways

```text
Runnable
    ↓
No result
No checked exception declaration

Callable<T>
    ↓
Returns T
Can throw checked exceptions

Future<T>
    ↓
Represents asynchronous computation
    |
    +── get()
    +── get(timeout)
    +── isDone()
    +── isCancelled()
    +── cancel()
```

The core relationship is:

```text
                 Task
                  |
          ┌───────┴────────┐
          ↓                ↓
      Runnable          Callable<T>
          |                |
          └───────┬────────┘
                  ↓
           ExecutorService
                  |
                  ↓
              Future<T>
                  |
       ┌──────────┼──────────┐
       ↓          ↓          ↓
     Result     Failure   Cancellation
```

### Remember

```text
execute()
    → fire task
    → no result handle

submit(Runnable)
    → execute task
    → Future<?> for completion/failure/cancellation

submit(Callable<T>)
    → execute task
    → Future<T> for result/failure/cancellation

Future.get()
    → wait for result
    → potentially blocks

Future.cancel(true)
    → request cancellation/interruption
    → does not forcibly kill the task
```

The next topic should be:

```text
07-Executor-Framework/
03-ThreadPoolExecutor.md
```

That is where we move from **"how do I submit tasks?"** to **"how does Java actually manage worker threads, queues, pool sizes, and rejected tasks?"**

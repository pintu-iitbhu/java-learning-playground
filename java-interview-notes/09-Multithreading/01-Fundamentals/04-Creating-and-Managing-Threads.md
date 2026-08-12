# Creating and Managing Threads

## 1. Overview

A thread represents an independent path of execution within a process.

In Java, there are several ways to create and manage concurrent execution:

```text
Thread API
    ↓
Runnable
    ↓
Callable
    ↓
Executor / ExecutorService
    ↓
ThreadPoolExecutor
    ↓
CompletableFuture
    ↓
Virtual Threads
```

For learning multithreading from fundamentals to advanced concepts, it is important to understand the lower-level `Thread` API first before moving to executors and higher-level concurrency abstractions.

This chapter covers:

* Creating threads
* `Thread`
* `Runnable`
* `Callable`
* `start()` vs `run()`
* Thread naming
* Thread lifecycle management
* Waiting for threads
* Daemon threads
* Thread priority
* Uncaught exceptions
* Basic thread management
* Common mistakes
* When to use `Thread` directly vs higher-level APIs

---

# 2. Creating a Thread

There are two classic approaches to creating a thread directly.

### Approach 1: Extend `Thread`

```java
class WorkerThread extends Thread {

    @Override
    public void run() {
        System.out.println("Worker thread is running");
    }
}
```

Then:

```java
public class Main {

    public static void main(String[] args) {

        WorkerThread thread = new WorkerThread();

        thread.start();
    }
}
```

Execution model:

```text
main()
  |
  ├── create WorkerThread
  |
  └── start()
          |
          ↓
      New Thread
          |
          ↓
        run()
```

---

# 3. Implementing `Runnable`

A more flexible approach is to separate the task from the thread that executes it.

```java
class Worker implements Runnable {

    @Override
    public void run() {
        System.out.println("Worker is running");
    }
}
```

Then:

```java
public class Main {

    public static void main(String[] args) {

        Runnable task = new Worker();

        Thread thread = new Thread(task);

        thread.start();
    }
}
```

The conceptual separation is:

```text
Runnable
   ↓
What work should be performed?

Thread
   ↓
How should the work be executed?
```

This separation becomes extremely important when learning the Executor Framework.

---

# 4. Lambda with Runnable

Because `Runnable` is a functional interface, it can be written using a lambda.

```java
Thread thread = new Thread(() -> {
    System.out.println("Worker is running");
});

thread.start();
```

Or:

```java
Runnable task = () -> {
    System.out.println("Worker is running");
};

Thread thread = new Thread(task);

thread.start();
```

This is commonly used for simple tasks.

---

# 5. Why Prefer Runnable Over Extending Thread?

Suppose:

```java
class WorkerThread extends Thread {
}
```

The class has already used its single class inheritance relationship.

Java does not support multiple class inheritance.

For example, you cannot do:

```java
class Worker extends SomeBusinessClass, Thread {
}
```

Using `Runnable` avoids this limitation:

```java
class Worker extends SomeBusinessClass implements Runnable {
}
```

More importantly, `Runnable` separates:

```text
Task
```

from:

```text
Execution mechanism
```

This design becomes even more important with:

```text
ExecutorService
ThreadPoolExecutor
CompletableFuture
```

---

# 6. `Runnable` vs `Thread`

### Extending Thread

```java
class Worker extends Thread {

    @Override
    public void run() {
        // task
    }
}
```

### Implementing Runnable

```java
class Worker implements Runnable {

    @Override
    public void run() {
        // task
    }
}
```

Preferred in most application code:

```java
Runnable
```

because the task and execution mechanism are separated.

---

# 7. Starting a Thread

The most important method is:

```java
thread.start();
```

Calling `start()` requests that the JVM start execution of the thread.

Example:

```java
Thread thread = new Thread(() -> {
    System.out.println("Hello from worker");
});

thread.start();
```

The JVM/underlying runtime handles the creation and scheduling of the execution context.

---

# 8. `start()` vs `run()`

This is one of the most frequently asked Java multithreading questions.

Consider:

```java
Thread thread = new Thread(() -> {
    System.out.println(Thread.currentThread().getName());
});
```

### Using `start()`

```java
thread.start();
```

The task executes on the newly started thread.

Conceptually:

```text
main thread
    |
    └── start()
          |
          ↓
      worker thread
          |
          ↓
         run()
```

### Using `run()`

```java
thread.run();
```

This is just a normal method invocation.

No new thread is started.

```text
main thread
    |
    └── run()
          |
          ↓
     executes directly
```

---

# 9. Example: `start()` vs `run()`

```java
public class Main {

    public static void main(String[] args) {

        Thread thread = new Thread(() -> {
            System.out.println(
                "Running on: " +
                Thread.currentThread().getName()
            );
        });

        thread.run();

        thread = new Thread(() -> {
            System.out.println(
                "Running on: " +
                Thread.currentThread().getName()
            );
        });

        thread.start();
    }
}
```

Conceptually:

```text
run()
→ main thread executes task

start()
→ separate thread executes task
```

---

# 10. Thread Constructor

Java provides several constructors for `Thread`.

Common forms include:

```java
new Thread();

new Thread(Runnable task);

new Thread(Runnable task, String name);

new Thread(String name);
```

Example:

```java
Runnable task = () -> {
    System.out.println("Processing");
};

Thread thread = new Thread(task, "payment-worker");

thread.start();
```

Naming threads is extremely useful in production debugging.

---

# 11. Thread Naming

You can assign a name when creating a thread:

```java
Thread thread = new Thread(
    () -> System.out.println("Processing"),
    "payment-worker"
);
```

Or:

```java
thread.setName("payment-worker");
```

Retrieve the name:

```java
String name = thread.getName();
```

Inside the thread:

```java
System.out.println(
    Thread.currentThread().getName()
);
```

Example output:

```text
payment-worker
```

---

# 12. Why Thread Names Matter

Suppose a production service has:

```text
Thread-1
Thread-2
Thread-3
Thread-4
```

A thread dump containing these names is difficult to understand.

Compare:

```text
Thread-17
```

with:

```text
payment-settlement-worker-3
```

The second immediately gives context.

Useful naming conventions include:

```text
payment-worker-1
payment-worker-2

kafka-consumer-1

settlement-worker-3

notification-worker-5
```

Good thread naming significantly improves observability and debugging.

---

# 13. `Thread.currentThread()`

Inside any thread, you can retrieve the currently executing thread:

```java
Thread current = Thread.currentThread();
```

Example:

```java
Thread thread = new Thread(() -> {

    Thread current = Thread.currentThread();

    System.out.println(current.getName());
    System.out.println(current.getId());
});
```

Useful methods include:

```java
Thread.currentThread();

getName();

getId();

getState();

isAlive();

isDaemon();

getPriority();
```

---

# 14. Checking Whether a Thread Is Alive

Java provides:

```java
thread.isAlive();
```

It returns `true` if the thread has been started and has not yet terminated.

Example:

```java
Thread thread = new Thread(() -> {
    try {
        Thread.sleep(1000);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
});

System.out.println(thread.isAlive()); // false

thread.start();

System.out.println(thread.isAlive()); // true

thread.join();

System.out.println(thread.isAlive()); // false
```

Conceptually:

```text
NEW
 ↓ start()
RUNNING / RUNNABLE
 ↓
TERMINATED
```

Therefore:

```text
isAlive()
false → NEW
true  → started but not terminated
false → TERMINATED
```

---

# 15. Waiting for a Thread with `join()`

Suppose:

```java
Thread worker = new Thread(() -> {
    performTask();
});

worker.start();
```

If the main thread needs to wait until the worker completes:

```java
worker.join();
```

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println("Worker started");

    try {
        Thread.sleep(2000);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }

    System.out.println("Worker completed");
});

worker.start();

worker.join();

System.out.println("Main continues");
```

Execution:

```text
Worker started
      |
      | 2 seconds
      ↓
Worker completed
      |
      ↓
Main continues
```

---

# 16. `join()` Does Not Stop the Thread

This is important.

Calling:

```java
worker.join();
```

does not stop `worker`.

Instead:

> The thread calling `join()` waits for `worker` to finish.

For example:

```text
Main Thread
    |
    ├── worker.start()
    |
    ├── worker.join()
    |       ↓
    |    WAITING
    |
    └── continues after worker terminates
```

The worker itself continues executing.

---

# 17. Timed `join()`

You can specify a maximum waiting time:

```java
worker.join(1000);
```

The calling thread waits for up to approximately one second.

If the worker finishes earlier:

```text
worker terminates
      ↓
join() returns
```

If the timeout expires:

```text
timeout
   ↓
join() returns
```

The worker is not stopped.

---

# 18. Handling `InterruptedException`

Several thread operations can throw:

```java
InterruptedException
```

Examples:

```java
Thread.sleep(...)
Thread.join(...)
Object.wait(...)
```

Example:

```java
try {
    worker.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

A common best practice is to restore the interrupt status:

```java
Thread.currentThread().interrupt();
```

unless the application intentionally handles the interruption differently.

Thread interruption is covered in detail in:

```text
06-Thread-Interruption-and-Coordination/
01-Thread-Interruption.md
```

---

# 19. Sleeping a Thread

Java provides:

```java
Thread.sleep(...)
```

Example:

```java
Thread.sleep(1000);
```

This causes the current thread to enter `TIMED_WAITING` for approximately the requested duration, subject to scheduling and runtime behavior.

Important:

```text
sleep()
    ↓
Pauses current thread
```

It does not pause another thread.

---

# 20. `sleep()` Does Not Release Locks

Consider:

```java
synchronized (lock) {

    Thread.sleep(5000);

}
```

The thread remains the owner of the monitor while sleeping.

Therefore:

```text
Thread A
   ↓
owns lock
   ↓
sleep()
   ↓
TIMED_WAITING
   ↓
still owns lock
```

Another thread attempting:

```java
synchronized (lock)
```

may become:

```text
BLOCKED
```

This is an important source of lock contention.

---

# 21. Thread Interruption

A thread can request interruption of another thread:

```java
worker.interrupt();
```

Important:

> `interrupt()` does not forcibly kill the thread.

It is a cooperative cancellation mechanism.

If the thread is sleeping:

```java
Thread.sleep(10000);
```

the sleep can be interrupted and:

```java
InterruptedException
```

is thrown.

A common pattern is:

```java
try {
    Thread.sleep(10000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    return;
}
```

---

# 22. Daemon Threads

Java threads can be either:

```text
User Thread
Daemon Thread
```

A daemon thread is a background thread that does not prevent the JVM from shutting down once no non-daemon threads remain.

Example:

```java
Thread worker = new Thread(() -> {

    while (true) {
        System.out.println("Background work");
    }

});

worker.setDaemon(true);

worker.start();
```

The important rule is:

> The JVM can terminate when all started non-daemon threads have terminated.

Daemon threads do not keep the JVM alive.

---

# 23. Setting Daemon Status

Daemon status must be configured before the thread is started.

Correct:

```java
Thread thread = new Thread(task);

thread.setDaemon(true);

thread.start();
```

Incorrect:

```java
thread.start();

thread.setDaemon(true);
```

The latter throws:

```text
IllegalThreadStateException
```

because the thread has already started.

---

# 24. When Should Daemon Threads Be Used?

Daemon threads can be useful for background work such as:

* Non-critical monitoring
* Background housekeeping
* Internal maintenance tasks

But you should be careful with important work.

For example, don't rely on a daemon thread for:

```text
Payment settlement
Financial transaction processing
Critical data persistence
```

because the JVM is allowed to terminate without waiting for daemon threads.

---

# 25. Thread Priority

Java provides thread priorities:

```java
Thread.MIN_PRIORITY
Thread.NORM_PRIORITY
Thread.MAX_PRIORITY
```

Values are:

```text
MIN_PRIORITY  = 1
NORM_PRIORITY = 5
MAX_PRIORITY  = 10
```

Example:

```java
thread.setPriority(Thread.MAX_PRIORITY);
```

Retrieve it:

```java
int priority = thread.getPriority();
```

However:

> Thread priority should not be used as a correctness or synchronization mechanism.

The actual scheduling behavior depends on the JVM and operating system.

---

# 26. Thread Priority Is Not a Guarantee

This is an important interview point.

Do not assume:

```text
MAX_PRIORITY
```

means:

```text
"this thread will always execute first"
```

It does not provide a strict execution-order guarantee.

Use explicit coordination mechanisms when correctness depends on ordering.

---

# 27. Uncaught Exceptions

Suppose a thread throws an exception that escapes its `run()` method:

```java
Thread thread = new Thread(() -> {
    throw new RuntimeException("Something went wrong");
});

thread.start();
```

The exception is handled by the thread's uncaught-exception mechanism.

You can install an `UncaughtExceptionHandler`:

```java
thread.setUncaughtExceptionHandler(
    (t, e) -> {
        System.out.println(
            "Thread " + t.getName() +
            " failed: " + e.getMessage()
        );
    }
);
```

This is useful for logging and diagnostics.

---

# 28. Default Uncaught Exception Handler

You can also configure a default handler:

```java
Thread.setDefaultUncaughtExceptionHandler(
    (thread, exception) -> {
        System.out.println(
            "Unhandled exception in " +
            thread.getName()
        );
    }
);
```

This is useful for centralized handling of uncaught exceptions.

However, it should not be treated as a substitute for proper error handling.

---

# 29. Thread Group

Java also has the concept of:

```java
ThreadGroup
```

Historically, it was used to group threads and perform certain operations collectively.

For modern application design, explicit concurrency abstractions such as:

```text
ExecutorService
ThreadPoolExecutor
Structured concurrency
```

are generally more useful.

Thread groups are therefore less important for modern Java development but are still worth recognizing when reading older code.

---

# 30. Thread Factory

A `ThreadFactory` is an abstraction used to create threads with consistent configuration.

Example:

```java
ThreadFactory factory = task -> {

    Thread thread = new Thread(task);

    thread.setName("worker-thread");

    return thread;
};
```

Thread factories become particularly useful with executors:

```java
ExecutorService executor =
    Executors.newFixedThreadPool(
        4,
        factory
    );
```

This allows centralized configuration of:

* Thread names
* Daemon status
* Uncaught exception handlers
* Thread priorities

Thread factories become much more important when we study the Executor Framework.

---

# 31. Creating Threads with a Thread Factory

Example:

```java
ThreadFactory factory = runnable -> {

    Thread thread = new Thread(runnable);

    thread.setName("payment-worker");

    thread.setDaemon(false);

    return thread;
};

Thread thread = factory.newThread(() -> {
    System.out.println("Processing payment");
});

thread.start();
```

This separates thread creation policy from task logic.

---

# 32. Thread Naming with a Factory

For multiple worker threads, unique names are preferable.

Example:

```java
AtomicInteger counter = new AtomicInteger();

ThreadFactory factory = runnable -> {

    Thread thread = new Thread(runnable);

    thread.setName(
        "payment-worker-" +
        counter.incrementAndGet()
    );

    return thread;
};
```

Threads will be named:

```text
payment-worker-1
payment-worker-2
payment-worker-3
```

This becomes extremely useful in production thread dumps.

---

# 33. Direct Thread Creation vs ExecutorService

Direct thread creation:

```java
Thread thread = new Thread(task);

thread.start();
```

is useful for learning and for specialized low-level cases.

But application code should generally prefer:

```java
ExecutorService
```

for managing multiple tasks.

Instead of:

```text
Task 1 → new Thread()
Task 2 → new Thread()
Task 3 → new Thread()
Task 4 → new Thread()
```

use:

```text
Tasks
  ↓
ExecutorService
  ↓
Thread Pool
  ├── Worker 1
  ├── Worker 2
  └── Worker 3
```

Benefits include:

* Thread reuse
* Bounded concurrency
* Task queuing
* Lifecycle management
* Rejection policies
* Better resource management

---

# 34. Why Thread Management Matters

Creating threads is easy:

```java
new Thread(task).start();
```

Managing large numbers of threads safely is much harder.

A production system needs to answer:

```text
How many threads?

Who creates them?

Who owns them?

Who shuts them down?

What happens when all threads are busy?

Where do tasks wait?

What happens when a task fails?

How are threads named?

How are tasks cancelled?

What happens during application shutdown?
```

These questions lead directly to the Executor Framework.

---

# 35. Thread Lifecycle Management

A basic lifecycle management pattern is:

```text
Create
   ↓
Configure
   ↓
Start
   ↓
Execute
   ↓
Coordinate
   ↓
Interrupt / Cancel if needed
   ↓
Wait for completion
   ↓
Terminate
```

Example:

```java
Thread worker = new Thread(task, "worker");

worker.start();

try {
    worker.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

# 36. Graceful Thread Shutdown

A thread should generally stop cooperatively.

Bad approach:

```text
Forcefully kill thread
```

Better approach:

```text
Request shutdown
      ↓
Interrupt thread
      ↓
Thread detects interruption
      ↓
Cleanup
      ↓
Exit
```

Example:

```java
class Worker implements Runnable {

    @Override
    public void run() {

        while (!Thread.currentThread().isInterrupted()) {

            doWork();
        }

        cleanup();
    }

    private void doWork() {
        // work
    }

    private void cleanup() {
        // cleanup resources
    }
}
```

This pattern is particularly important for long-running background workers.

---

# 37. `isInterrupted()` vs `Thread.interrupted()`

There are two commonly confused methods.

### `isInterrupted()`

```java
thread.isInterrupted();
```

Checks the interruption status of a specific thread.

It does not clear the status.

### `Thread.interrupted()`

```java
Thread.interrupted();
```

Checks the current thread's interrupt status and clears it.

This difference is important.

```text
isInterrupted()
    ↓
Check only

Thread.interrupted()
    ↓
Check + clear
```

Detailed interruption behavior belongs in:

```text
06-Thread-Interruption-and-Coordination/
01-Thread-Interruption.md
```

---

# 38. Example: Graceful Worker

```java
public class Worker implements Runnable {

    @Override
    public void run() {

        try {

            while (!Thread.currentThread().isInterrupted()) {

                System.out.println("Processing...");

                Thread.sleep(1000);
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } finally {

            cleanup();
        }
    }

    private void cleanup() {
        System.out.println("Cleaning up...");
    }
}
```

Start:

```java
Thread worker = new Thread(
    new Worker(),
    "background-worker"
);

worker.start();
```

Request shutdown:

```java
worker.interrupt();
```

The worker can then terminate gracefully.

---

# 39. Common Mistake: Using `stop()`

Older Java APIs included:

```java
thread.stop();
```

It is deprecated and unsafe.

Do not use it for modern concurrency.

Forcefully stopping a thread can leave shared state in an inconsistent state.

Prefer cooperative cancellation using:

```text
interrupt()
```

or higher-level cancellation mechanisms such as:

```text
Future.cancel()
CompletableFuture cancellation
ExecutorService shutdown
```

---

# 40. Common Mistake: Starting the Same Thread Twice

This is invalid:

```java
Thread thread = new Thread(task);

thread.start();
thread.start();
```

It results in:

```text
IllegalThreadStateException
```

A `Thread` object has a one-time lifecycle:

```text
NEW
 ↓
start()
 ↓
execution
 ↓
TERMINATED
```

It cannot return to `NEW`.

---

# 41. Common Mistake: Calling `run()` Instead of `start()`

Incorrect when you intend concurrency:

```java
thread.run();
```

Correct:

```java
thread.start();
```

Remember:

```text
run()
→ method invocation

start()
→ starts thread execution
```

---

# 42. Common Mistake: Creating Too Many Threads

Avoid:

```java
for (int i = 0; i < 100_000; i++) {
    new Thread(task).start();
}
```

This can cause:

```text
Memory pressure
Context-switching overhead
Scheduling overhead
CPU contention
Poor throughput
```

Use an executor or another appropriate concurrency abstraction.

---

# 43. Common Mistake: Using Sleep for Synchronization

Bad:

```java
Thread.sleep(5000);

// assume worker finished
```

This is unreliable.

The worker may:

```text
finish earlier
```

or:

```text
take longer
```

Use proper coordination:

```java
worker.join();
```

or:

```text
Future
CountDownLatch
CompletableFuture
ExecutorService
```

depending on the use case.

---

# 44. Thread Creation Decision Tree

A useful decision model:

```text
Need concurrent execution?
        |
        v
   One simple task?
      /      \
    Yes       No
     |         |
     ↓         ↓
  Thread    ExecutorService
              |
              ↓
        Multiple tasks?
              |
              ↓
        Thread Pool
```

For modern Java applications, higher-level abstractions should generally be preferred over manually creating threads for every task.

---

# 45. Thread Creation Options

| Approach              | Best For                        | Recommendation                  |
| --------------------- | ------------------------------- | ------------------------------- |
| `extends Thread`      | Learning / specialized cases    | Usually avoid                   |
| `Runnable` + `Thread` | Simple direct thread execution  | Useful                          |
| `Callable` + `Future` | Result-producing task           | Prefer executor-based usage     |
| `ExecutorService`     | Managing multiple tasks         | Recommended                     |
| `ThreadPoolExecutor`  | Fine-grained pool control       | Advanced / production           |
| `CompletableFuture`   | Async composition               | Recommended for async workflows |
| Virtual threads       | Large numbers of blocking tasks | Modern Java option              |

---

# 46. Thread Management Mental Model

The complete mental model is:

```text
                    TASK
                     |
          ┌──────────┴──────────┐
          ↓                     ↓
      Runnable              Callable
          |                     |
          └──────────┬──────────┘
                     ↓
             Execution Mechanism
                     |
          ┌──────────┼───────────┐
          ↓          ↓           ↓
       Thread    Executor     Virtual Thread
                     |
                     ↓
                Thread Pool
                     |
                     ↓
             Task Scheduling
                     |
                     ↓
             Lifecycle Management
                     |
       ┌─────────────┼──────────────┐
       ↓             ↓              ↓
   Cancellation   Coordination   Shutdown
```

---

# 47. Interview Questions

## Basic

### 1. How do you create a thread in Java?

Common approaches include:

```java
extends Thread
```

or:

```java
implements Runnable
```

Modern application code generally uses higher-level abstractions such as `ExecutorService` for managing tasks.

---

### 2. What is the difference between `start()` and `run()`?

```text
start()
→ starts thread execution

run()
→ normal method invocation
```

---

### 3. Can you start a thread twice?

No.

It throws:

```text
IllegalThreadStateException
```

---

### 4. What is `Runnable`?

`Runnable` represents a task that does not return a result.

```java
Runnable task = () -> {
    // work
};
```

---

### 5. What is `Thread.currentThread()`?

It returns the thread currently executing the code.

---

# 48. Intermediate Interview Questions

### 1. Why is implementing Runnable generally preferred over extending Thread?

Because it:

* Separates task from execution mechanism
* Preserves class inheritance
* Works naturally with executors
* Improves design flexibility

---

### 2. What does `join()` do?

It causes the calling thread to wait until the target thread terminates or until a specified timeout expires.

---

### 3. Does `join()` stop the target thread?

No.

It only makes the calling thread wait.

---

### 4. Does `sleep()` release locks?

No.

---

### 5. What is a daemon thread?

A background thread that does not prevent the JVM from shutting down after all non-daemon threads have terminated.

---

### 6. Can daemon status be changed after `start()`?

No.

Attempting to do so results in:

```text
IllegalThreadStateException
```

---

# 49. Advanced Interview Questions

### 1. Why shouldn't you create one thread per request?

Because thread creation and scheduling have costs, and excessive threads can lead to:

```text
Memory pressure
Context switching
Contention
Scheduling overhead
Reduced throughput
```

---

### 2. How would you gracefully stop a worker thread?

Use cooperative cancellation, commonly through interruption:

```java
worker.interrupt();
```

The worker should detect the interruption and perform cleanup before terminating.

---

### 3. What is the difference between `isInterrupted()` and `Thread.interrupted()`?

```text
isInterrupted()
→ checks a thread's interrupt status without clearing it

Thread.interrupted()
→ checks the current thread's status and clears it
```

---

### 4. Why are thread names important in production?

They make:

* Thread dumps easier to understand
* Logs easier to correlate
* Production debugging easier
* Monitoring more useful

---

### 5. Why shouldn't thread priority be used for correctness?

Because priority does not provide deterministic scheduling or ordering guarantees.

Correctness should be established using synchronization and coordination mechanisms.

---

# 50. Key Takeaways

```text
1. A Thread represents an execution path.

2. Runnable represents a task.

3. Prefer separating the task from the execution mechanism.

4. start() starts thread execution.

5. run() is just a method call when invoked directly.

6. A Thread instance can be started only once.

7. join() waits for another thread to terminate.

8. sleep() pauses the current thread and does not release monitors.

9. interrupt() requests cooperative cancellation; it does not forcibly kill a thread.

10. Daemon threads do not keep the JVM alive.

11. Daemon status must be configured before start().

12. Thread priority is not a correctness mechanism.

13. Thread names are valuable for production diagnostics.

14. ThreadFactory centralizes thread creation and configuration.

15. Creating a new Thread for every task does not scale well.

16. ExecutorService and thread pools are generally preferred for managing many tasks.

17. Graceful shutdown should be cooperative.

18. Thread lifecycle management includes creation, configuration,
    execution, coordination, cancellation, and termination.
```

---

# 51. What Comes Next?

The next file is:

```text
01-Fundamentals/
└── 05-Thread-API-and-Thread-Operations.md
```

That file will go deeper into the Java `Thread` API itself, including:

```text
start()
run()
sleep()
join()
interrupt()
isInterrupted()
Thread.interrupted()
yield()
currentThread()
getState()
isAlive()
getName()
setName()
getId()
getPriority()
setPriority()
isDaemon()
setDaemon()
getThreadGroup()
UncaughtExceptionHandler
```

It will also distinguish **what each method actually guarantees** from common misconceptions.

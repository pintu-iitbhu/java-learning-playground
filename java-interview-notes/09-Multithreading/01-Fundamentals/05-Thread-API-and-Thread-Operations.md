# Thread API and Thread Operations

## 1. Overview

`java.lang.Thread` is the fundamental Java API for representing and controlling a thread of execution.

Although modern Java applications should generally use higher-level concurrency abstractions such as:

```text
ExecutorService
CompletableFuture
ForkJoinPool
Virtual Threads
```

understanding `Thread` is essential because higher-level concurrency mechanisms are built on top of thread execution concepts.

This chapter covers the important `Thread` APIs:

```text
Thread creation
Thread lifecycle
Thread execution
Thread coordination
Thread interruption
Thread state
Thread identity
Thread configuration
Thread debugging
Exception handling
```

---

# 2. Thread API Overview

The most important methods and concepts are:

```text
Creation
├── Thread()
├── Thread(Runnable)
├── Thread(Runnable, String)
└── Thread(String)

Execution
├── start()
└── run()

Coordination
├── join()
├── join(timeout)
└── sleep()

Interruption
├── interrupt()
├── isInterrupted()
└── Thread.interrupted()

State
├── getState()
└── isAlive()

Identity
├── currentThread()
├── getName()
├── setName()
└── threadId()

Configuration
├── getPriority()
├── setPriority()
├── isDaemon()
└── setDaemon()

Diagnostics
└── UncaughtExceptionHandler
```

---

# 3. Creating a Thread

A thread can be created using:

```java
Thread thread = new Thread();
```

or with a task:

```java
Thread thread = new Thread(() -> {
    System.out.println("Working...");
});
```

or with a name:

```java
Thread thread = new Thread(
    () -> System.out.println("Working..."),
    "payment-worker"
);
```

At creation time:

```text
Thread object
     ↓
NEW
```

The thread does not begin execution until:

```java
thread.start();
```

is called.

---

# 4. `start()`

Signature:

```java
public synchronized void start()
```

Purpose:

> Starts execution of the thread.

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println("Worker running");
});

worker.start();
```

Conceptually:

```text
NEW
 ↓
start()
 ↓
RUNNABLE
 ↓
execution
```

The JVM and operating system determine when the thread actually gets CPU time.

---

# 5. `start()` Does Not Mean Immediate Execution

Consider:

```java
worker.start();

System.out.println("Main");
```

You cannot assume:

```text
Worker running
Main
```

or:

```text
Main
Worker running
```

Both may be possible depending on scheduling.

Calling `start()` means:

> Make the thread eligible for execution.

It does not mean:

> Execute this thread immediately before the next line.

---

# 6. Calling `start()` Twice

This is invalid:

```java
Thread worker = new Thread(task);

worker.start();
worker.start();
```

The second call throws:

```text
IllegalThreadStateException
```

A `Thread` instance has a one-time lifecycle:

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

# 7. `run()`

The `run()` method contains the work performed by the thread.

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println("Worker");
});
```

Internally, the task ultimately executes as part of the thread's `run()` method.

However:

```java
worker.run();
```

does not start a new thread.

It is simply a normal method invocation.

---

# 8. `start()` vs `run()`

```text
thread.start()
        ↓
new thread execution
        ↓
run()
```

Whereas:

```text
thread.run()
        ↓
normal method call
        ↓
current thread executes it
```

Example:

```java
Thread worker = new Thread(() -> {
    System.out.println(
        Thread.currentThread().getName()
    );
});
```

Calling:

```java
worker.run();
```

prints the name of the calling thread.

Calling:

```java
worker.start();
```

allows the task to execute on the newly started thread.

---

# 9. `sleep()`

Signature:

```java
public static native void sleep(long millis)
    throws InterruptedException
```

`Thread.sleep()` pauses the **currently executing thread** for at least approximately the requested duration, subject to scheduling and system behavior.

Example:

```java
Thread.sleep(1000);
```

The current thread enters:

```text
TIMED_WAITING
```

for approximately the requested duration.

---

# 10. `sleep()` Is Static

This is an important detail.

Although you may see:

```java
worker.sleep(1000);
```

you should understand that `sleep()` affects the **current thread**, not `worker`.

For example:

```java
Thread worker = new Thread(...);

worker.sleep(1000);
```

is misleading code.

It effectively means:

```java
Thread.sleep(1000);
```

for whichever thread is currently executing that statement.

Use:

```java
Thread.sleep(1000);
```

instead.

---

# 11. `sleep()` Does Not Release Locks

Consider:

```java
synchronized (lock) {

    Thread.sleep(5000);

}
```

The thread remains the owner of the monitor during the sleep.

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

Another thread attempting to acquire the same monitor can become:

```text
BLOCKED
```

This is different from `wait()`.

---

# 12. `join()`

`join()` allows one thread to wait for another thread to terminate.

Example:

```java
Thread worker = new Thread(() -> {
    doWork();
});

worker.start();

worker.join();

System.out.println("Worker finished");
```

Conceptually:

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

---

# 13. `join(long millis)`

You can specify a maximum waiting duration:

```java
worker.join(1000);
```

The calling thread waits for up to approximately one second.

Important:

```text
join(timeout)
```

does **not** stop the target thread when the timeout expires.

It only stops waiting.

For example:

```text
Main
  |
  ├── join(1000)
  |
  ├── timeout
  |
  └── continues

Worker
  |
  └── may still be running
```

---

# 14. `join()` and Interruptions

`join()` throws:

```java
InterruptedException
```

Example:

```java
try {
    worker.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

If the calling thread is interrupted while waiting in `join()`, the wait ends with `InterruptedException`.

The interruption applies to the **calling thread**, not automatically to the worker being joined.

---

# 15. `interrupt()`

Signature:

```java
public void interrupt()
```

`interrupt()` requests that a thread stop what it is doing or respond to cancellation.

It does not forcibly terminate the target thread.

Example:

```java
worker.interrupt();
```

Think of it as:

```text
"Please stop / respond to cancellation."
```

not:

```text
"Kill this thread immediately."
```

---

# 16. Interrupting a Sleeping Thread

Suppose:

```java
Thread worker = new Thread(() -> {

    try {
        Thread.sleep(10_000);
    } catch (InterruptedException e) {
        System.out.println("Interrupted");
    }

});

worker.start();
```

Another thread calls:

```java
worker.interrupt();
```

The sleeping thread can receive:

```text
InterruptedException
```

and wake from the sleep.

---

# 17. Interrupting a Waiting Thread

Suppose:

```java
synchronized (lock) {
    lock.wait();
}
```

If another thread calls:

```java
worker.interrupt();
```

the waiting thread can wake by receiving:

```text
InterruptedException
```

This is one of the mechanisms for cooperative cancellation.

---

# 18. Interrupt Status

Every thread has an interruption status.

You can inspect it with:

```java
thread.isInterrupted();
```

Example:

```java
if (Thread.currentThread().isInterrupted()) {
    return;
}
```

Important:

```text
isInterrupted()
```

does not clear the interruption status.

---

# 19. `Thread.interrupted()`

`Thread.interrupted()` is different.

It:

1. Checks the current thread's interruption status.
2. Clears the interruption status.

Example:

```java
if (Thread.interrupted()) {
    // interruption detected
}
```

After the call, the status is cleared.

Mental model:

```text
isInterrupted()
    ↓
check only

Thread.interrupted()
    ↓
check + clear
```

---

# 20. Example: Difference Between `isInterrupted()` and `Thread.interrupted()`

```java
Thread.currentThread().interrupt();

System.out.println(
    Thread.currentThread().isInterrupted()
);

System.out.println(
    Thread.interrupted()
);

System.out.println(
    Thread.currentThread().isInterrupted()
);
```

Conceptually:

```text
First check
→ true

Thread.interrupted()
→ true
→ clears status

Second check
→ false
```

---

# 21. Important Interrupt Behavior

If a thread is interrupted while blocked in certain interruptible operations such as:

```text
sleep()
wait()
join()
```

the operation can throw:

```java
InterruptedException
```

The interruption status is cleared when `InterruptedException` is thrown.

Therefore, code often restores the status:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

This preserves the cancellation signal for higher-level code.

---

# 22. Cooperative Cancellation

A good worker should periodically check for interruption.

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
        // cleanup
    }
}
```

Another thread can request cancellation:

```java
worker.interrupt();
```

The worker notices the request and exits.

---

# 23. `currentThread()`

Signature:

```java
public static native Thread currentThread()
```

Returns the currently executing thread.

Example:

```java
Thread current = Thread.currentThread();

System.out.println(current.getName());
```

This is commonly used for:

* Logging
* Diagnostics
* Checking interruption
* Thread-local operations
* Debugging

---

# 24. `getName()` and `setName()`

Get the name:

```java
String name = thread.getName();
```

Set the name:

```java
thread.setName("payment-worker");
```

Example:

```java
Thread worker = new Thread(
    () -> {
        System.out.println(
            Thread.currentThread().getName()
        );
    }
);

worker.setName("payment-worker");

worker.start();
```

Thread names are extremely useful when analyzing logs and thread dumps.

---

# 25. Thread ID

Modern Java provides:

```java
long id = thread.threadId();
```

A thread ID identifies the thread.

The ID should not be confused with the thread name.

```text
Thread ID
→ identifier

Thread Name
→ human-readable diagnostic label
```

For production systems, names are often more useful for humans.

---

# 26. `getId()` vs `threadId()`

Older Java versions exposed:

```java
thread.getId();
```

Modern Java provides:

```java
thread.threadId();
```

For new code targeting modern Java versions, prefer the modern API.

The important point is that the identifier is not a substitute for a meaningful thread name.

---

# 27. `getState()`

Returns the Java-level state of the thread.

Example:

```java
Thread.State state = thread.getState();
```

Possible values:

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

Example:

```java
System.out.println(thread.getState());
```

Important:

> `RUNNABLE` does not necessarily mean the thread is currently executing on a CPU.

---

# 28. `isAlive()`

Example:

```java
boolean alive = thread.isAlive();
```

A thread is considered alive after it has been started and before it terminates.

Conceptually:

```text
NEW
 ↓
isAlive() = false

start()
 ↓
RUNNABLE
 ↓
isAlive() = true

TERMINATED
 ↓
isAlive() = false
```

---

# 29. `isDaemon()`

Checks whether a thread is a daemon thread.

```java
boolean daemon = thread.isDaemon();
```

Example:

```java
Thread worker = new Thread(task);

worker.setDaemon(true);

System.out.println(worker.isDaemon());
```

Output:

```text
true
```

---

# 30. `setDaemon()`

Sets the daemon status.

```java
thread.setDaemon(true);
```

It must be called before:

```java
thread.start();
```

Otherwise:

```text
IllegalThreadStateException
```

may be thrown.

Correct:

```java
Thread worker = new Thread(task);

worker.setDaemon(true);
worker.start();
```

---

# 31. JVM Shutdown and Daemon Threads

Suppose:

```text
Main Thread → TERMINATED
Worker Thread → TERMINATED
Daemon Thread → still running
```

The JVM is allowed to terminate.

Daemon threads do not keep the JVM alive once all non-daemon threads have terminated.

Therefore, daemon threads should not be used for work that must complete reliably before shutdown.

---

# 32. Thread Priority

Java defines:

```java
Thread.MIN_PRIORITY
Thread.NORM_PRIORITY
Thread.MAX_PRIORITY
```

Values:

```text
MIN_PRIORITY  = 1
NORM_PRIORITY = 5
MAX_PRIORITY  = 10
```

Example:

```java
thread.setPriority(Thread.MAX_PRIORITY);
```

Retrieve:

```java
int priority = thread.getPriority();
```

---

# 33. Priority Is Not Scheduling Control

Do not assume:

```java
thread.setPriority(Thread.MAX_PRIORITY);
```

guarantees that this thread executes first.

Scheduling depends on:

* JVM
* Operating system
* CPU
* Scheduler
* System load

Therefore:

> Thread priority is not a synchronization or ordering mechanism.

---

# 34. `yield()`

Java provides:

```java
Thread.yield();
```

It is a hint to the scheduler that the current thread is willing to yield the processor.

Example:

```java
while (true) {

    doSomeWork();

    Thread.yield();
}
```

However, `yield()` does not provide a correctness guarantee.

The scheduler may:

* Ignore the hint
* Continue running the current thread
* Schedule another thread

Therefore, do not use `yield()` for synchronization.

---

# 35. `yield()` Is Not `sleep()`

### `yield()`

```text
"I am willing to let another runnable thread run."
```

### `sleep()`

```text
"Do not run me for approximately this duration."
```

`yield()` does not put the thread into `TIMED_WAITING`.

---

# 36. Thread State Inspection

You can inspect a thread:

```java
System.out.println(thread.getState());
System.out.println(thread.isAlive());
System.out.println(thread.isDaemon());
System.out.println(thread.getName());
System.out.println(thread.threadId());
System.out.println(thread.getPriority());
```

This is useful for diagnostics.

However, state inspection should not be treated as a synchronization mechanism.

---

# 37. `UncaughtExceptionHandler`

A thread can have an uncaught exception handler:

```java
thread.setUncaughtExceptionHandler(
    (t, e) -> {
        System.err.println(
            "Thread failed: " +
            t.getName()
        );

        e.printStackTrace();
    }
);
```

If an exception escapes the thread's execution method, the handler can process it.

---

# 38. Default Uncaught Exception Handler

A default handler can be configured:

```java
Thread.setDefaultUncaughtExceptionHandler(
    (thread, exception) -> {

        System.err.println(
            "Unhandled exception in " +
            thread.getName()
        );

        exception.printStackTrace();
    }
);
```

The default handler is used when a thread does not have its own uncaught-exception handler.

---

# 39. Thread Exception Does Not Automatically Throw Into Another Thread

Suppose:

```text
Thread A
   |
   └── throws RuntimeException
```

The exception does not automatically propagate into:

```text
Thread B
```

Each thread has its own execution context.

This is different from ordinary sequential method calls where exceptions can propagate up the caller stack.

For task-based concurrency, higher-level mechanisms such as `Future` and `CompletableFuture` provide more explicit ways of representing task failures.

---

# 40. `Thread.getAllStackTraces()`

Java provides:

```java
Map<Thread, StackTraceElement[]> traces =
    Thread.getAllStackTraces();
```

This can be useful for diagnostics.

Conceptually:

```text
JVM
 |
 ├── Thread A → Stack Trace
 ├── Thread B → Stack Trace
 ├── Thread C → Stack Trace
 └── Thread D → Stack Trace
```

This is useful for understanding what threads are doing.

In production environments, proper JVM diagnostic tooling and thread dumps are usually preferred for comprehensive analysis.

---

# 41. `Thread.activeCount()`

Java also provides:

```java
Thread.activeCount();
```

It returns an estimate of the number of active threads in the current thread's thread group.

Because it is an estimate and tied to `ThreadGroup`, it should not be treated as a precise production thread-counting mechanism.

For production systems, executor metrics and JVM monitoring are generally more useful.

---

# 42. `dumpStack()`

Java provides:

```java
Thread.dumpStack();
```

It prints the current thread's stack trace.

Conceptually:

```text
Current Thread
      ↓
Current Stack
      ↓
Stack Trace
```

It is mainly useful for debugging.

---

# 43. `onSpinWait()`

Modern Java provides:

```java
Thread.onSpinWait();
```

It can be used inside spin loops to communicate to the runtime/processor that the thread is intentionally spinning while waiting.

Example:

```java
while (!ready) {
    Thread.onSpinWait();
}
```

This is an advanced optimization hint.

It should not be treated as a replacement for proper synchronization or blocking mechanisms.

---

# 44. Busy Waiting vs Blocking

Bad example:

```java
while (!ready) {
    // keep checking
}
```

This can consume CPU continuously.

This is called:

```text
Busy Waiting / Spinning
```

Blocking mechanisms can allow the thread to stop consuming CPU while waiting.

Examples:

```text
wait()
LockSupport.park()
BlockingQueue.take()
CountDownLatch.await()
Future.get()
```

However, controlled spinning can sometimes be useful in specialized low-latency systems.

---

# 45. `Thread` and Memory Visibility

Thread operations participate in Java Memory Model synchronization rules.

For example, successful completion of:

```java
thread.start();
```

establishes ordering guarantees between actions before `start()` and actions performed by the started thread.

Similarly, actions performed by a thread happen-before another thread successfully returns from:

```java
thread.join();
```

This becomes extremely important when studying:

```text
Java Memory Model
Happens-Before
Visibility
```

Later in:

```text
11-Java-Memory-Model/
```

---

# 46. `start()` and Happens-Before

Consider:

```java
int value = 42;

Thread worker = new Thread(() -> {
    System.out.println(value);
});

worker.start();
```

Conceptually, actions performed before:

```java
worker.start();
```

are ordered before actions performed by the started thread.

This is one of the Java Memory Model's happens-before relationships.

Therefore:

```text
Thread A
    |
    | write
    | value = 42
    |
    | start()
    ↓
Thread B
    |
    | read
    ↓
value
```

The formal happens-before rules will be covered separately.

---

# 47. `join()` and Happens-Before

Consider:

```java
int[] result = new int[1];

Thread worker = new Thread(() -> {
    result[0] = 42;
});

worker.start();

worker.join();

System.out.println(result[0]);
```

The actions performed by the worker thread happen-before another thread successfully returns from `join()`.

Conceptually:

```text
Worker
   |
   | result[0] = 42
   |
   | terminates
   ↓
join()
   |
   ↓
Main
   |
   | read result[0]
   ↓
42
```

This is an important example of thread coordination and memory visibility.

---

# 48. Thread API Categories

A useful way to remember the API is:

```text
                    Thread API
                        |
       ┌────────────────┼────────────────┐
       ↓                ↓                ↓
    Execution       Coordination      Inspection
       |                |                |
    start()           join()          getState()
    run()             sleep()         isAlive()
                     interrupt()      getName()
                                       threadId()

       ┌────────────────┼────────────────┐
       ↓                ↓                ↓
  Configuration    Diagnostics       Cancellation
       |                |                |
  setName()        Stack traces       interrupt()
  setDaemon()      Exception handler
  setPriority()
```

---

# 49. Important Method Comparison

| Method            | Static? | Affects                  | Main Purpose                     |
| ----------------- | ------: | ------------------------ | -------------------------------- |
| `start()`         |      No | Target thread            | Start execution                  |
| `run()`           |      No | Target/current execution | Execute task body                |
| `sleep()`         |     Yes | Current thread           | Timed pause                      |
| `join()`          |      No | Calling thread           | Wait for target                  |
| `interrupt()`     |      No | Target thread            | Request interruption             |
| `isInterrupted()` |      No | Target thread            | Check interrupt status           |
| `interrupted()`   |     Yes | Current thread           | Check and clear interrupt status |
| `currentThread()` |     Yes | Current thread           | Get current thread               |
| `yield()`         |     Yes | Current thread           | Scheduler hint                   |
| `getState()`      |      No | Target thread            | Inspect Java state               |
| `isAlive()`       |      No | Target thread            | Check lifecycle                  |
| `getName()`       |      No | Target thread            | Get name                         |
| `setName()`       |      No | Target thread            | Set name                         |
| `threadId()`      |      No | Target thread            | Get thread identifier            |
| `isDaemon()`      |      No | Target thread            | Check daemon status              |
| `setDaemon()`     |      No | Target thread            | Configure daemon status          |
| `getPriority()`   |      No | Target thread            | Get priority                     |
| `setPriority()`   |      No | Target thread            | Set priority                     |

---

# 50. Most Important Static Methods

Static methods operate conceptually on the **currently executing thread**.

Important examples:

```java
Thread.currentThread();

Thread.sleep(1000);

Thread.yield();

Thread.interrupted();

Thread.dumpStack();

Thread.onSpinWait();
```

This is why:

```java
Thread.sleep(...)
```

means:

```text
Sleep the current thread
```

not:

```text
Sleep some Thread object
```

---

# 51. Most Important Instance Methods

Instance methods operate on a particular thread object.

Examples:

```java
thread.start();

thread.join();

thread.interrupt();

thread.isInterrupted();

thread.getState();

thread.isAlive();

thread.getName();

thread.setName();

thread.isDaemon();

thread.setDaemon(true);
```

---

# 52. Practical Example

The following example combines several APIs:

```java
public class ThreadApiExample {

    public static void main(String[] args) {

        Thread worker = new Thread(() -> {

            Thread current = Thread.currentThread();

            System.out.println(
                "Started: " + current.getName()
            );

            try {

                while (!current.isInterrupted()) {

                    System.out.println("Working...");

                    Thread.sleep(500);
                }

            } catch (InterruptedException e) {

                current.interrupt();

            } finally {

                System.out.println("Cleaning up...");
            }

        }, "payment-worker");

        worker.setUncaughtExceptionHandler(
            (thread, exception) -> {
                System.err.println(
                    "Unhandled exception in " +
                    thread.getName()
                );
            }
        );

        System.out.println(
            "Initial state: " +
            worker.getState()
        );

        worker.start();

        try {

            Thread.sleep(2000);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        }

        worker.interrupt();

        try {

            worker.join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        }

        System.out.println(
            "Final state: " +
            worker.getState()
        );
    }
}
```

Possible lifecycle:

```text
NEW
 ↓
start()
 ↓
RUNNABLE
 ↓
TIMED_WAITING
 ↓
interrupt()
 ↓
RUNNABLE
 ↓
TERMINATED
```

---

# 53. Thread API Best Practices

## Prefer meaningful names

```java
new Thread(task, "payment-worker");
```

instead of:

```java
new Thread(task);
```

when diagnosing production systems.

---

## Prefer cooperative cancellation

Use:

```java
thread.interrupt();
```

rather than unsafe forceful termination mechanisms.

---

## Restore interruption status when appropriate

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

## Don't use `sleep()` for synchronization

Avoid:

```java
Thread.sleep(5000);
// assume another thread finished
```

Prefer:

```java
thread.join();
```

or higher-level synchronization mechanisms.

---

## Don't depend on thread priority

Never design correctness around:

```java
thread.setPriority(...);
```

---

## Avoid manual thread creation for large workloads

Prefer:

```text
ExecutorService
ThreadPoolExecutor
CompletableFuture
Virtual Threads
```

depending on the problem.

---

# 54. Common Interview Traps

## Trap 1: `run()` creates a new thread

False.

```java
thread.run();
```

is a normal method call.

---

## Trap 2: `start()` executes immediately

Not necessarily.

It makes the thread eligible for execution.

---

## Trap 3: `sleep()` releases the lock

False.

---

## Trap 4: `join()` interrupts the target thread

False.

`join()` makes the calling thread wait.

---

## Trap 5: `interrupt()` kills the thread

False.

It requests interruption/cancellation.

---

## Trap 6: `Thread.interrupted()` only checks status

Incomplete.

It checks the current thread's interruption status **and clears it**.

---

## Trap 7: `isInterrupted()` clears the status

False.

It does not clear the status.

---

## Trap 8: `yield()` guarantees another thread will run

False.

It is only a scheduling hint.

---

## Trap 9: `MAX_PRIORITY` guarantees priority execution

False.

Scheduling is platform/runtime dependent.

---

## Trap 10: `getState()` gives the exact OS scheduler state

False.

It provides the Java-level `Thread.State` abstraction.

---

# 55. Interview Questions

## Basic

### 1. What is the difference between `start()` and `run()`?

### 2. What does `Thread.sleep()` do?

### 3. What does `join()` do?

### 4. What does `interrupt()` do?

### 5. What are the Java thread states?

### 6. What is `Thread.currentThread()`?

### 7. What is a daemon thread?

### 8. Can a thread be started twice?

### 9. What is `isAlive()`?

### 10. How do you name a thread?

---

# 56. Intermediate

### 1. Why is `sleep()` static?

Because it operates on the currently executing thread.

### 2. Does `sleep()` release a monitor?

No.

### 3. Does `join()` stop a thread?

No.

### 4. What happens when a thread is interrupted during `sleep()`?

`InterruptedException` can be thrown.

### 5. Difference between `isInterrupted()` and `Thread.interrupted()`?

```text
isInterrupted()
→ check without clearing

Thread.interrupted()
→ check and clear
```

### 6. Can daemon status be changed after starting?

No.

### 7. Does `yield()` guarantee a context switch?

No.

---

# 57. Advanced

### 1. What happens-before relationship does `start()` provide?

Actions before a successful `start()` happen-before actions performed by the started thread.

### 2. What happens-before relationship does `join()` provide?

Actions performed by a thread happen-before another thread successfully returns from `join()`.

### 3. Why should interruption status sometimes be restored after catching `InterruptedException`?

Because catching `InterruptedException` clears the interrupt status, and restoring it allows higher-level code to observe the cancellation request.

### 4. Why shouldn't `Thread.State` be used for synchronization?

Because thread state is an observation/diagnostic abstraction and can change immediately after it is observed.

### 5. Why is `Thread` usually not the preferred abstraction for large-scale task execution?

Because manually managing threads does not provide efficient task queuing, pooling, rejection policies, lifecycle management, and scalable resource control.

---

# 58. Thread API Cheat Sheet

```text
Create
────────────────────────
new Thread(task)

Start
────────────────────────
thread.start()

Execute directly
────────────────────────
thread.run()

Current thread
────────────────────────
Thread.currentThread()

Sleep
────────────────────────
Thread.sleep(ms)

Wait for another thread
────────────────────────
thread.join()

Interrupt
────────────────────────
thread.interrupt()

Check target interrupt status
────────────────────────
thread.isInterrupted()

Check + clear current interrupt status
────────────────────────
Thread.interrupted()

Thread state
────────────────────────
thread.getState()

Alive?
────────────────────────
thread.isAlive()

Name
────────────────────────
thread.getName()
thread.setName(name)

ID
────────────────────────
thread.threadId()

Daemon
────────────────────────
thread.isDaemon()
thread.setDaemon(true)

Priority
────────────────────────
thread.getPriority()
thread.setPriority(priority)

Scheduler hint
────────────────────────
Thread.yield()

Spin hint
────────────────────────
Thread.onSpinWait()

Exception handling
────────────────────────
thread.setUncaughtExceptionHandler(...)
```

---

# 59. Key Takeaways

```text
1. Thread is the fundamental Java abstraction for an execution path.

2. start() starts a new thread of execution.

3. run() is the task execution method and calling it directly
   does not create a new thread.

4. sleep() pauses the current thread and does not release monitors.

5. join() makes the calling thread wait for another thread.

6. interrupt() requests cooperative cancellation.

7. interrupt() does not forcibly kill a thread.

8. isInterrupted() checks interruption status without clearing it.

9. Thread.interrupted() checks and clears the current thread's status.

10. currentThread() returns the currently executing thread.

11. getState() exposes the Java-level thread state.

12. isAlive() tells whether a thread has started and not yet terminated.

13. Daemon status must be configured before start().

14. Thread priority is not a correctness or synchronization mechanism.

15. yield() is only a scheduler hint.

16. Thread names are extremely useful for production diagnostics.

17. start() and join() participate in Java Memory Model
    happens-before relationships.

18. Manual Thread management is useful for understanding
    concurrency fundamentals, but production applications
    generally use higher-level concurrency abstractions.
```

---

# 60. Related Topics

* [[01-Fundamentals/01-Introduction-to-Concurrency]]
* [[01-Fundamentals/02-Process-vs-Thread]]
* [[01-Fundamentals/03-Thread-Lifecycle-and-States]]
* [[02-Concurrency-Fundamentals/02-Shared-State-and-Mutable-State]]
* [[02-Concurrency-Fundamentals/03-Thread-Safety]]
* [[03-Synchronization-and-Locks/01-synchronized-and-Monitors]]
* [[05-Thread-Communication/02-wait-notify-notifyAll]]
* [[06-Thread-Interruption-and-Coordination/01-Thread-Interruption]]
* [[07-Executor-Framework/01-Executor-and-ExecutorService]]
* [[11-Java-Memory-Model/02-Happens-Before]]
* [[13-JVM-OS-and-CPU-Internals/01-Java-Threads-and-OS-Threads]]
* [[14-Virtual-Threads/01-Virtual-Threads]]

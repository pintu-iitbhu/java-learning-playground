# Thread Leaks and Resource Leaks

> A **thread leak** occurs when threads are created or retained without being properly terminated or returned to the intended lifecycle, causing the number of live threads to grow unnecessarily over time.
>
> A **resource leak** occurs when a system acquires a resource but fails to release it properly, causing resources such as connections, file descriptors, sockets, memory, or permits to remain unavailable.

Thread leaks and resource leaks are important concurrency and reliability problems because they can gradually consume finite system resources and eventually cause **performance degradation, request failures, or complete service failure**.

---

# 1. Why These Problems Matter

Threads and system resources are finite.

A typical backend service may use:

```text
Application
    │
    ├── Threads
    ├── Thread pools
    ├── Database connections
    ├── HTTP connections
    ├── File descriptors
    ├── Sockets
    ├── Memory
    ├── Queue capacity
    └── Semaphore permits
```

If these resources are not released correctly:

```text
Resource acquired
       ↓
Resource not released
       ↓
Available capacity decreases
       ↓
More requests compete for remaining capacity
       ↓
Latency increases
       ↓
Timeouts / failures
       ↓
Resource exhaustion
```

This is why leaks are often **gradual failures rather than immediate failures**.

---

# 2. Thread Leak

A thread leak occurs when threads remain alive longer than intended.

Example:

```java
public void processRequest() {

    Thread thread = new Thread(() -> {
        while (true) {
            doWork();
        }
    });

    thread.start();
}
```

Every call creates another thread:

```text
Request 1 → Thread-1
Request 2 → Thread-2
Request 3 → Thread-3
Request 4 → Thread-4
...
```

If those threads never terminate:

```text
Thread count:
10
20
50
100
500
1000
...
```

Eventually the JVM or operating system may no longer be able to create additional threads.

---

# 3. Thread Leak vs Thread Pool Growth

These are different problems.

### Thread leak

Threads that should have terminated remain alive.

```text
Created
  ↓
Never terminates
  ↓
Remains alive
```

### Unbounded thread creation

The application continuously creates new threads.

```text
Request
  ↓
new Thread()
  ↓
new Thread()
  ↓
new Thread()
  ↓
...
```

Both can result in thread exhaustion.

---

# 4. Common Causes of Thread Leaks

Typical causes include:

```text
1. Threads with infinite loops
2. Missing shutdown
3. Executors never shut down
4. Tasks blocked forever
5. Threads waiting indefinitely
6. Application-created background threads
7. Failed cancellation
8. Incorrect lifecycle management
9. ThreadLocal misuse
10. ClassLoader-related thread retention
```

---

# 5. Infinite Background Thread

A simple example:

```java
Thread worker = new Thread(() -> {

    while (true) {
        process();
    }

});

worker.start();
```

The thread has no termination condition.

If this is created repeatedly:

```text
Worker-1 → alive forever
Worker-2 → alive forever
Worker-3 → alive forever
...
```

This is a classic thread leak pattern.

---

# 6. Use an Explicit Shutdown Condition

Instead of:

```java
while (true) {
    process();
}
```

use a controlled lifecycle:

```java
volatile boolean running = true;

while (running) {
    process();
}
```

Then:

```java
running = false;
```

However, this approach alone may not be enough if `process()` blocks indefinitely.

A better modern design often uses interruption or structured lifecycle management.

---

# 7. Thread Interruption

A thread waiting or sleeping can often be asked to stop using interruption.

```java
Thread worker = new Thread(() -> {

    while (!Thread.currentThread().isInterrupted()) {

        try {
            process();
        } catch (Exception e) {
            // handle appropriately
        }
    }
});

worker.start();
```

Shutdown:

```java
worker.interrupt();
```

The important concept is:

> `interrupt()` is a cancellation signal, not a forced thread termination mechanism.

The target code must cooperate with interruption.

---

# 8. Swallowing `InterruptedException`

One common cause of threads refusing to terminate is incorrectly handling interruption.

Bad:

```java
try {
    Thread.sleep(1000);
} catch (InterruptedException e) {
    // ignore
}
```

The interruption signal has effectively been consumed.

Better:

```java
try {
    Thread.sleep(1000);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    return;
}
```

Restoring the interrupt status allows higher-level code to observe the cancellation request.

---

# 9. Executor Thread Leaks

Consider:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);
```

If the executor is created repeatedly:

```text
Request 1 → Executor A → 10 threads
Request 2 → Executor B → 10 threads
Request 3 → Executor C → 10 threads
```

and never shut down:

```text
Executor A → alive
Executor B → alive
Executor C → alive
...
```

This can create a serious thread leak.

---

# 10. Executor Lifecycle

Executors are resources.

They should have a clear lifecycle:

```text
Create
  ↓
Submit tasks
  ↓
Use
  ↓
Stop accepting work
  ↓
Shutdown
  ↓
Await termination
```

Example:

```java
ExecutorService executor =
        Executors.newFixedThreadPool(10);

try {
    executor.submit(this::process);
} finally {
    executor.shutdown();
}
```

For long-lived application-wide executors, shutdown should usually be tied to the application's lifecycle rather than every request.

---

# 11. `shutdown()` vs `shutdownNow()`

### `shutdown()`

```java
executor.shutdown();
```

Means:

```text
Stop accepting new tasks
+
finish already submitted tasks
```

### `shutdownNow()`

```java
executor.shutdownNow();
```

Attempts to:

```text
stop accepting tasks
+
interrupt running tasks
+
return tasks that never started
```

It does **not guarantee that running tasks immediately terminate**.

Therefore:

```text
shutdownNow()
    ≠
forcefully kill threads
```

---

# 12. Awaiting Executor Termination

A robust shutdown sequence may look like:

```java
executor.shutdown();

try {
    if (!executor.awaitTermination(
            30,
            TimeUnit.SECONDS)) {

        executor.shutdownNow();

        if (!executor.awaitTermination(
                30,
                TimeUnit.SECONDS)) {

            System.err.println(
                    "Executor did not terminate"
            );
        }
    }
} catch (InterruptedException e) {

    executor.shutdownNow();
    Thread.currentThread().interrupt();
}
```

The important lifecycle is:

```text
shutdown
   ↓
wait
   ↓
timeout?
   ↓
shutdownNow
   ↓
wait again
```

---

# 13. Thread Pool Is Usually Better Than Creating Threads

Instead of:

```java
new Thread(task).start();
```

for every request:

```text
Request
  ↓
new Thread
  ↓
new Thread
  ↓
new Thread
```

prefer:

```text
Requests
   ↓
ExecutorService
   ↓
Bounded worker pool
   ↓
Workers
```

Benefits include:

* bounded concurrency
* thread reuse
* controlled resource consumption
* centralized lifecycle
* queueing
* rejection policies
* easier monitoring

---

# 14. Thread Leak Through Blocking

A thread does not have to run an infinite loop to leak.

Consider:

```java
Thread worker = new Thread(() -> {

    try {
        socket.read();
    } catch (IOException e) {
        // handle
    }

});
```

If `socket.read()` blocks forever and there is no timeout or cancellation mechanism:

```text
Thread
  ↓
blocked on socket
  ↓
never returns
  ↓
thread remains alive
```

Repeated creation can eventually exhaust threads.

---

# 15. Always Consider Blocking Operations

Potentially blocking operations include:

```text
Database calls
Network calls
Socket reads
Queue operations
Future.get()
CountDownLatch.await()
Lock.lock()
Condition.await()
Thread.join()
File I/O
```

For each blocking operation, ask:

```text
Can it block forever?
Can it be cancelled?
Does it have a timeout?
Who owns its lifecycle?
```

---

# 16. Resource Leak

A resource leak happens when a resource is acquired but not properly released.

Examples:

```text
Database Connection
File
InputStream
OutputStream
Socket
HTTP Response Body
Lock
Semaphore Permit
JDBC Statement
JDBC ResultSet
Thread
ExecutorService
```

The general pattern is:

```text
Acquire
   ↓
Use
   ↓
Forget to release
   ↓
Resource remains occupied
```

---

# 17. Classic Resource Leak

Bad:

```java
Connection connection =
        dataSource.getConnection();

PreparedStatement statement =
        connection.prepareStatement(sql);

ResultSet resultSet =
        statement.executeQuery();

return resultSet;
```

Potentially leaked:

```text
Connection
Statement
ResultSet
```

If this occurs repeatedly:

```text
Connections:
10
20
50
100
...
```

Eventually:

```text
Connection pool exhausted
```

---

# 18. Try-With-Resources

Java provides try-with-resources:

```java
try (Connection connection =
             dataSource.getConnection();
     PreparedStatement statement =
             connection.prepareStatement(sql);
     ResultSet resultSet =
             statement.executeQuery()) {

    // process result

}
```

Resources implementing `AutoCloseable` are automatically closed.

Conceptually:

```text
Acquire
  ↓
Use
  ↓
Close automatically
```

Even when an exception occurs.

---

# 19. Why `finally` Matters

Before try-with-resources, resource cleanup was often written as:

```java
Connection connection = null;

try {
    connection = dataSource.getConnection();

    // work

} finally {

    if (connection != null) {
        connection.close();
    }
}
```

The important property is:

```text
cleanup happens even when work fails
```

---

# 20. Resource Leaks Through Exceptions

Consider:

```java
Connection connection =
        dataSource.getConnection();

doStep1();
doStep2();
doStep3();
```

If:

```java
doStep2();
```

throws an exception:

```text
Connection acquired
      ↓
doStep1
      ↓
exception
      ↓
method exits
      ↓
connection never returned
```

Repeated failures can exhaust the pool.

This is why resource cleanup must be tied to lifecycle boundaries rather than successful execution.

---

# 21. Database Connection Leak

Connection pools commonly have a finite number of connections.

Example:

```text
Maximum pool size = 20
```

Suppose 20 requests acquire connections:

```text
Request-1  → Connection-1
Request-2  → Connection-2
...
Request-20 → Connection-20
```

If none are returned:

```text
Available connections = 0
```

Request 21:

```text
Request-21
    ↓
waits for connection
```

Eventually:

```text
Connection timeout
```

This can look like a database problem even though the actual root cause is an application-side connection leak.

---

# 22. Resource Leak Cascading Failure

A resource leak can cause a chain reaction:

```text
Connection leak
      ↓
Pool exhaustion
      ↓
Requests wait
      ↓
Request latency increases
      ↓
Requests timeout
      ↓
Clients retry
      ↓
More requests arrive
      ↓
More resource pressure
      ↓
Service failure
```

This is why leaks are reliability problems, not just cleanup problems.

---

# 23. File Descriptor Leaks

Operating systems assign file descriptors/handles to resources such as:

```text
Files
Sockets
Pipes
Network connections
```

If descriptors are not released:

```text
Open descriptors
10
50
100
500
1000
...
```

Eventually the process may reach its operating-system limit.

Typical symptoms can include:

```text
Too many open files
Socket creation failures
Connection failures
File open failures
```

---

# 24. Socket Leaks

Consider:

```java
Socket socket = new Socket(host, port);
```

If the socket is never closed:

```text
Socket
   ↓
remains open
   ↓
file descriptor remains allocated
   ↓
network resources remain occupied
```

Use:

```java
try (Socket socket =
             new Socket(host, port)) {

    // communication
}
```

when appropriate.

---

# 25. Lock Leaks

Locks can also be effectively leaked.

With `ReentrantLock`:

```java
lock.lock();

doWork();

lock.unlock();
```

If `doWork()` throws an exception:

```text
lock.lock()
   ↓
exception
   ↓
lock.unlock() never executes
   ↓
lock remains held
```

This can block other threads indefinitely.

Correct:

```java
lock.lock();

try {
    doWork();
} finally {
    lock.unlock();
}
```

This is a concurrency-specific form of resource-leak prevention.

---

# 26. Semaphore Permit Leaks

A semaphore permit is also a finite resource.

Bad:

```java
semaphore.acquire();

doWork();

semaphore.release();
```

If:

```java
doWork();
```

throws an exception:

```text
permit acquired
   ↓
exception
   ↓
permit not released
```

Repeated occurrences can eventually consume all permits.

Correct:

```java
semaphore.acquire();

try {
    doWork();
} finally {
    semaphore.release();
}
```

---

# 27. Permit Exhaustion

Suppose:

```text
Semaphore permits = 10
```

Ten threads acquire permits:

```text
T1 → permit
T2 → permit
...
T10 → permit
```

If permits are leaked:

```text
Available permits = 0
```

New threads:

```text
T11 → waits
T12 → waits
T13 → waits
```

This can resemble thread starvation or deadlock.

The root cause may actually be a **permit leak**.

---

# 28. Lock Leak vs Deadlock

These can look similar.

### Lock leak

A thread acquires a lock and never releases it.

```text
T1 → owns Lock-A forever
T2 → waits
T3 → waits
T4 → waits
```

### Deadlock

Multiple threads form a circular dependency:

```text
T1 → waits for B
T2 → waits for A
```

A lock leak can cause widespread blocking without a circular dependency.

Therefore:

```text
Permanent lock ownership
    ≠
necessarily deadlock
```

---

# 29. `ThreadLocal` and Resource Retention

`ThreadLocal` deserves special attention in thread-pool environments.

Example:

```java
private static final ThreadLocal<Context>
        CONTEXT = new ThreadLocal<>();
```

Then:

```java
CONTEXT.set(context);
```

If the value is never removed:

```java
CONTEXT.remove();
```

the value may remain associated with the worker thread for the lifetime of that thread.

This is particularly important with long-lived thread pools.

---

# 30. Why `ThreadLocal` Can Be Dangerous in Thread Pools

Consider:

```text
Request A
   ↓
Worker-1
   ↓
ThreadLocal = UserContext-A
```

Request completes.

Worker remains alive:

```text
Worker-1
   ↓
still contains UserContext-A
```

Next request:

```text
Request B
   ↓
Worker-1
```

If code does not correctly overwrite/remove the value, stale state can remain.

Potential consequences include:

```text
Memory retention
Incorrect state
Data leakage between tasks
Unexpected behavior
```

---

# 31. Correct `ThreadLocal` Lifecycle

Use:

```java
try {
    CONTEXT.set(context);

    process();

} finally {
    CONTEXT.remove();
}
```

The lifecycle becomes:

```text
set
 ↓
use
 ↓
remove
```

This is particularly important for thread-pool workers.

---

# 32. Thread Leak vs ThreadLocal Leak

These are different.

### Thread leak

The thread itself remains alive unnecessarily.

```text
Thread → never terminates
```

### ThreadLocal leak

The thread is legitimate, but it retains data longer than necessary.

```text
Thread → legitimate
    ↓
ThreadLocal value → unnecessarily retained
```

A thread pool can therefore have:

```text
No thread leak
+
ThreadLocal memory retention
```

---

# 33. Executor Task Retention

A task can also retain large objects.

Example:

```java
byte[] largeData = loadLargeData();

executor.submit(() -> process(largeData));
```

If the task waits in a queue:

```text
largeData
   ↓
captured by Runnable
   ↓
Runnable in queue
   ↓
largeData remains reachable
```

If thousands of such tasks accumulate:

```text
Queue
 ↓
many tasks
 ↓
large object graphs
 ↓
heap pressure
```

This is a **retention/resource problem**, even if there is no traditional leak in the garbage-collector sense.

---

# 34. Queue Retention

An unbounded executor queue can create:

```text
Producer rate > Consumer rate
```

Then:

```text
Queue size:
100
1000
10000
100000
...
```

Tasks remain strongly reachable through the queue.

Therefore:

```text
Unbounded queue
    ↓
unbounded task retention
    ↓
memory pressure
```

This is why queue capacity and backpressure matter.

---

# 35. Resource Leak vs Memory Leak

A memory leak in Java generally means:

> Objects remain reachable even though the application no longer logically needs them.

A resource leak means:

> An external or finite resource remains allocated or unavailable because cleanup did not happen.

Examples:

```text
Memory leak:
    unused object remains reachable

Resource leak:
    database connection never returned
```

They can overlap.

For example:

```text
ThreadLocal
   ↓
retains large object
   ↓
heap memory retained
```

This can become both:

```text
memory retention
+
resource lifecycle problem
```

---

# 36. Common Resource Types

In a backend Java application, think of these as resources that require lifecycle management:

```text
Threads
Executors
Database Connections
PreparedStatements
ResultSets
Files
InputStreams
OutputStreams
Sockets
HTTP Connections
Locks
Semaphore Permits
ThreadLocal Values
Queue Capacity
Native Resources
```

For every resource ask:

```text
Who creates it?
Who owns it?
Who uses it?
Who releases it?
What happens on failure?
What happens on cancellation?
What happens during shutdown?
```

---

# 37. Ownership Is the Key Concept

A strong concurrency design defines ownership.

For example:

```text
Component A
    owns
ExecutorService
```

Then:

```text
Component A
    starts executor
    ↓
uses executor
    ↓
shuts executor down
```

Avoid ambiguous designs like:

```text
Component A → creates executor
Component B → uses executor
Component C → maybe shuts it down
```

This makes lifecycle bugs much more likely.

---

# 38. Resource Acquisition Is Initialization

A useful design principle is:

> Tie resource acquisition and release to a well-defined scope.

For Java resources, try-with-resources provides this naturally:

```java
try (Resource resource = acquire()) {
    use(resource);
}
```

Conceptually:

```text
scope begins
    ↓
resource acquired
    ↓
resource used
    ↓
scope ends
    ↓
resource released
```

This greatly reduces cleanup bugs.

---

# 39. Lock Lifecycle

For locks, use:

```java
lock.lock();

try {
    // protected operation
} finally {
    lock.unlock();
}
```

This creates a clear ownership boundary:

```text
lock acquired
     ↓
critical section
     ↓
lock released
```

Never rely on:

```text
"unlock will happen later"
```

---

# 40. Semaphore Lifecycle

For permits:

```java
semaphore.acquire();

try {
    // limited resource usage
} finally {
    semaphore.release();
}
```

Again:

```text
Acquire
  ↓
Use
  ↓
Release
```

---

# 41. Executor Lifecycle

For a component-owned executor:

```text
Create
  ↓
Use
  ↓
Stop accepting work
  ↓
Wait for termination
  ↓
Force interruption if required
  ↓
Terminate
```

A production system should have a defined shutdown strategy.

---

# 42. Application Shutdown

Applications often create long-lived resources:

```text
Executors
Connection pools
HTTP clients
Schedulers
Message consumers
Background workers
```

These must be closed during application shutdown.

Conceptually:

```text
Application START
       ↓
initialize resources
       ↓
serve requests
       ↓
Application STOP
       ↓
stop accepting work
       ↓
finish/cancel tasks
       ↓
close resources
       ↓
terminate
```

---

# 43. Graceful Shutdown

A good shutdown sequence is:

```text
1. Stop accepting new requests
2. Stop accepting new background work
3. Signal workers to stop
4. Allow in-flight work to finish
5. Cancel work that exceeds deadline
6. Close connections/resources
7. Terminate executors
8. Exit process
```

The exact order depends on the architecture.

---

# 44. Cancellation and Resource Cleanup

Cancellation must also release resources.

Example:

```text
Task
 ↓
acquires connection
 ↓
starts processing
 ↓
cancellation requested
```

The task must still execute cleanup:

```text
cancel
 ↓
finally
 ↓
release connection
```

Therefore:

> **Cancellation is not an alternative to cleanup. Cancellation must trigger cleanup.**

---

# 45. Resource Leaks and Timeouts

Timeouts are important because they put an upper bound on resource ownership.

Examples:

```text
Connection timeout
Lock acquisition timeout
Network timeout
Task timeout
Future timeout
Request timeout
```

Instead of:

```text
resource held forever
```

you get:

```text
resource held
   ↓
deadline
   ↓
cancel / release / fail
```

However, a timeout does not automatically release every resource. The application must still correctly handle cleanup.

---

# 46. Resource Leaks and Backpressure

Suppose incoming work arrives faster than resources can process it.

```text
Incoming:
1000 tasks/sec

Processing:
100 tasks/sec
```

Without backpressure:

```text
Queue
 ↓
100
1000
10000
100000
...
```

Eventually:

```text
Memory exhaustion
Thread starvation
Connection exhaustion
Latency explosion
```

Therefore:

> **Resource lifecycle and capacity management must be designed together.**

---

# 47. Detecting Thread Leaks

Useful JVM metrics include:

```text
Live thread count
Peak thread count
Daemon thread count
Started thread count
Executor active count
Executor queue size
```

A suspicious pattern:

```text
Live threads:

100
110
130
160
200
250
300
...
```

without a corresponding increase in legitimate workload can indicate a leak.

---

# 48. Using JMX for Thread Monitoring

Java exposes thread information through:

```java
java.lang.management.ThreadMXBean
```

Example:

```java
ThreadMXBean threadMXBean =
        ManagementFactory.getThreadMXBean();

int liveThreads =
        threadMXBean.getThreadCount();

int peakThreads =
        threadMXBean.getPeakThreadCount();

long startedThreads =
        threadMXBean.getTotalStartedThreadCount();
```

Useful signals:

```text
Thread count
Peak thread count
Total threads created
```

---

# 49. Thread Dumps

A thread dump can show:

```text
Thread name
Thread state
Stack trace
Locks held
Locks waiting for
```

For example:

```text
"worker-17" BLOCKED
    waiting to lock <...>
```

or:

```text
"background-worker" WAITING
    at ...
```

Repeated thread dumps can help identify threads that remain alive unexpectedly.

---

# 50. Detecting Resource Leaks

Different resources require different monitoring.

### Database connections

Monitor:

```text
Active connections
Idle connections
Pool utilization
Connection wait time
Connection acquisition timeout
```

### Files / descriptors

Monitor:

```text
Open file descriptors
Socket count
Process descriptor limits
```

### Executors

Monitor:

```text
Pool size
Active threads
Queue size
Completed tasks
Rejected tasks
```

### Locks

Monitor:

```text
Lock contention
Wait time
Owner
Blocked threads
```

### Semaphores

Monitor:

```text
Available permits
Acquisition latency
Waiters
```

---

# 51. Resource Leak Detection Through Ratios

Absolute numbers are useful, but ratios can be more informative.

For a connection pool:

```text
Pool utilization =
active connections / maximum connections
```

For a thread pool:

```text
Worker utilization =
active workers / maximum workers
```

For a queue:

```text
Queue utilization =
current size / maximum capacity
```

Increasing utilization without returning to normal can indicate resource retention or overload.

---

# 52. Common Symptoms

Thread/resource leaks can manifest as:

```text
1. Increasing thread count
2. Increasing memory usage
3. Increasing connection usage
4. Increasing file descriptor count
5. Increasing request latency
6. More blocked threads
7. Connection pool exhaustion
8. "Too many open files"
9. OutOfMemoryError
10. Unable to create native thread
11. Executor queue growth
12. Increased timeout rate
13. Cascading failures
```

---

# 53. `OutOfMemoryError: unable to create native thread`

One possible consequence of excessive thread creation is:

```text
java.lang.OutOfMemoryError:
unable to create native thread
```

This does not necessarily mean the Java heap is full.

The process may be unable to create another native/OS thread because of:

```text
OS thread limits
Process limits
Memory consumed by thread stacks
Container limits
System-wide resource limits
```

Therefore:

> Thread exhaustion is not simply a Java heap problem.

---

# 54. Thread Stack Memory

Every platform thread requires stack resources.

Conceptually:

```text
Thread
   ↓
Thread Stack
   ↓
Stack frames
   ↓
Memory
```

Creating thousands of threads can consume substantial native memory even if Java heap usage appears acceptable.

This is another reason to prefer bounded executors or appropriate virtual-thread designs.

---

# 55. Thread Leak in Web Applications

A dangerous pattern is:

```java
public void handleRequest() {

    Thread thread = new Thread(() -> {
        processRequest();
    });

    thread.start();
}
```

If requests arrive at:

```text
1000 requests/sec
```

you can potentially create enormous numbers of threads.

Better:

```text
Requests
   ↓
Managed executor
   ↓
Bounded worker capacity
```

or, for suitable I/O-heavy workloads on modern Java:

```text
Requests
   ↓
Virtual-thread-per-task model
```

with appropriate resource controls.

---

# 56. Virtual Threads and Thread Leaks

Virtual threads dramatically reduce the cost of creating threads compared with platform threads, but they do **not eliminate lifecycle problems**.

You can still create too many tasks:

```text
Millions of virtual threads
        ↓
Millions of tasks
        ↓
memory / downstream resource pressure
```

Virtual threads make thread creation cheaper.

They do not make:

```text
Database connections
File descriptors
CPU
Memory
External API capacity
```

unlimited.

Therefore:

> **Virtual threads reduce platform-thread scarcity; they do not eliminate resource management.**

---

# 57. Virtual Threads and Resource Leaks

Consider:

```text
1,000,000 virtual threads
        ↓
each attempts database connection
        ↓
database pool = 100 connections
```

The virtual threads can all exist, but only a limited number can obtain connections.

Without proper concurrency control:

```text
Virtual threads
      ↓
wait for connections
      ↓
large number of waiting tasks
```

Therefore, downstream resources still require:

```text
pooling
limits
backpressure
timeouts
cancellation
```

---

# 58. Structured Concurrency and Lifecycle

Structured concurrency aims to make concurrent task lifetimes easier to manage.

The conceptual model is:

```text
Parent task
    │
    ├── Child task A
    ├── Child task B
    └── Child task C
```

The child tasks have a bounded relationship with the parent.

This makes lifecycle management more explicit:

```text
Parent starts
    ↓
Children start
    ↓
Children complete/cancel
    ↓
Parent completes
```

The general principle is:

> **Concurrent work should have a clear owner and bounded lifetime.**

---

# 59. Resource Leak Prevention Pattern

For every resource:

```text
Acquire
   ↓
Try
   ↓
Finally / Automatic Cleanup
   ↓
Release
```

Java examples:

### `AutoCloseable`

```java
try (Resource resource = acquire()) {
    use(resource);
}
```

### `Lock`

```java
lock.lock();

try {
    use();
} finally {
    lock.unlock();
}
```

### `Semaphore`

```java
semaphore.acquire();

try {
    use();
} finally {
    semaphore.release();
}
```

### Executor

```text
create
 ↓
use
 ↓
shutdown
 ↓
await termination
```

---

# 60. General Resource Ownership Model

A strong design should answer:

```text
Who creates the resource?
        ↓
Who owns the resource?
        ↓
Who can use it?
        ↓
Who closes/releases it?
        ↓
What happens if operation fails?
        ↓
What happens if operation is cancelled?
        ↓
What happens during application shutdown?
```

If these questions do not have clear answers, resource leaks become much more likely.

---

# 61. Thread Leak Prevention Checklist

Before creating a thread, ask:

```text
- Does this task need its own thread?
- Can a thread pool be used?
- Can the task block indefinitely?
- How does the task terminate?
- How is cancellation handled?
- Who owns the thread?
- Who shuts it down?
- Is the number of threads bounded?
```

---

# 62. Resource Leak Prevention Checklist

For every resource:

```text
- Where is it acquired?
- Where is it released?
- Is cleanup guaranteed on exception?
- Is cleanup guaranteed on cancellation?
- Is there a timeout?
- Is ownership clear?
- Is the resource count bounded?
- Is utilization monitored?
- What happens during shutdown?
```

---

# 63. Common Mistakes

## Mistake 1: Creating threads inside request handlers

```java
new Thread(task).start();
```

Repeatedly doing this can cause uncontrolled thread growth.

---

## Mistake 2: Creating an executor repeatedly

Bad:

```java
public void process() {

    ExecutorService executor =
            Executors.newFixedThreadPool(10);

    executor.submit(this::task);
}
```

The executor lifecycle is not managed.

---

## Mistake 3: Forgetting `shutdown()`

A long-lived executor should have an explicit lifecycle.

---

## Mistake 4: Swallowing interrupts

Bad:

```java
catch (InterruptedException e) {
}
```

This can prevent cooperative cancellation.

---

## Mistake 5: Forgetting `finally` around locks

Bad:

```java
lock.lock();

doWork();

lock.unlock();
```

Exceptions can leave the lock held.

---

## Mistake 6: Forgetting semaphore release

Bad:

```java
semaphore.acquire();

doWork();

semaphore.release();
```

Exceptions can leak permits.

---

## Mistake 7: Forgetting `ThreadLocal.remove()`

Especially dangerous with long-lived worker threads.

---

## Mistake 8: Assuming garbage collection closes everything

Garbage collection manages Java object memory.

It does not replace explicit lifecycle management for every external resource.

---

## Mistake 9: Using unbounded queues without understanding capacity

A queue can retain enormous numbers of tasks and their referenced objects.

---

## Mistake 10: Assuming virtual threads eliminate resource limits

They don't.

Downstream systems remain bounded.

---

# 64. Thread Leak vs Resource Leak vs Deadlock vs Starvation

| Problem            | Main Issue                                          | Typical Symptom                     |
| ------------------ | --------------------------------------------------- | ----------------------------------- |
| Thread Leak        | Threads remain alive unnecessarily                  | Growing thread count                |
| Resource Leak      | Resources are not released                          | Pool/resource exhaustion            |
| Deadlock           | Threads wait cyclically                             | Permanent blocking                  |
| Starvation         | Thread repeatedly denied progress                   | One workload waits indefinitely     |
| Livelock           | Threads remain active but make no progress          | High activity, little useful work   |
| Priority Inversion | High-priority work waits behind lower-priority work | Unexpected priority-related latency |

These problems can also interact.

---

# 65. How Problems Can Cascade

A real production failure might look like:

```text
Thread Leak
    ↓
Too many threads
    ↓
CPU / memory pressure
    ↓
Requests become slower
    ↓
Timeouts
    ↓
Clients retry
    ↓
More threads/tasks
    ↓
Resource exhaustion
```

Or:

```text
Connection Leak
    ↓
Pool exhaustion
    ↓
Worker threads block
    ↓
Thread-pool starvation
    ↓
Request timeout
    ↓
Retry storm
    ↓
System overload
```

Or:

```text
Lock Leak
    ↓
Threads blocked
    ↓
Thread-pool capacity reduced
    ↓
Starvation
    ↓
Request timeout
```

This is why concurrency bugs should be viewed as **system-level resource-management problems**.

---

# 66. Production Debugging Workflow

When a service becomes progressively unhealthy:

```text
1. Check thread count
        ↓
2. Check heap/native memory
        ↓
3. Check executor metrics
        ↓
4. Check connection pools
        ↓
5. Check file descriptors
        ↓
6. Check blocked/waiting threads
        ↓
7. Take thread dumps
        ↓
8. Check queue growth
        ↓
9. Check resource acquisition/release metrics
        ↓
10. Identify resource ownership
        ↓
11. Check cancellation/shutdown behavior
        ↓
12. Find the lifecycle violation
```

---

# 67. Metrics Worth Monitoring

For production Java services, useful concurrency/resource metrics include:

### Threads

```text
live threads
peak threads
thread creation rate
blocked threads
waiting threads
```

### Executors

```text
active workers
pool size
queue size
completed tasks
rejected tasks
task wait time
task execution time
```

### Database

```text
active connections
idle connections
pool utilization
connection acquisition latency
connection timeout count
```

### Locks

```text
lock contention
lock acquisition latency
blocked thread count
lock hold duration
```

### System

```text
CPU
memory
file descriptors
socket count
load average
```

---

# 68. Alerting Strategy

Do not alert only on absolute thread count.

For example:

```text
Thread count > 500
```

may be normal for one application and dangerous for another.

Better signals include:

```text
Thread count continuously increasing
+
Queue depth continuously increasing
+
Request latency increasing
```

or:

```text
Connection pool utilization near 100%
+
Connection wait time increasing
```

The combination of metrics is often more useful than a single threshold.

---

# 69. Design Principle: Bounded Everything

A robust concurrent system should avoid unbounded resource consumption.

Prefer bounded:

```text
Thread pools
Queues
Connections
Retries
Timeouts
Memory buffers
Concurrency
```

Conceptually:

```text
Unbounded work
      ↓
resource exhaustion

Bounded work
      ↓
controlled degradation
```

This is one of the most important principles in production concurrency design.

---

# 70. Design Principle: Cleanup Must Be Exception-Safe

A resource must be released regardless of how the operation exits.

Possible exits include:

```text
Success
Exception
Timeout
Cancellation
Interrupt
Shutdown
```

Therefore:

```text
Acquire
   ↓
   ├── Success ──────┐
   ├── Exception ────┤
   ├── Cancellation ─┤
   ├── Timeout ──────┤
   └── Interrupt ────┘
                     ↓
                  Cleanup
```

This is the core principle behind:

```java
try-with-resources
```

and:

```java
try/finally
```

---

# 71. Interview Questions

## Basic

1. What is a thread leak?
2. What is a resource leak?
3. What causes thread leaks?
4. How can an executor cause a thread leak?
5. What is a connection leak?
6. Why should locks be released in `finally`?
7. What is try-with-resources?
8. What happens if a thread is never terminated?
9. What happens when a connection pool is exhausted?
10. Can a lock itself be considered a resource?

---

## Intermediate

1. How would you detect a thread leak?
2. How would you detect a database connection leak?
3. What is the difference between `shutdown()` and `shutdownNow()`?
4. Why is swallowing `InterruptedException` dangerous?
5. How can `ThreadLocal` cause resource or memory retention?
6. How can unbounded executor queues cause resource exhaustion?
7. How can a semaphore permit leak happen?
8. How can a lock leak resemble deadlock?
9. How can resource leaks cause thread starvation?
10. Why are timeouts important for resource management?

---

## SDE2

1. How would you design executor lifecycle management in a Spring Boot service?
2. How would you diagnose increasing thread count in production?
3. How would you investigate database connection pool exhaustion?
4. How would you distinguish a connection leak from a slow database?
5. How would you detect tasks stuck indefinitely?
6. How would you design graceful shutdown for background workers?
7. How would you prevent thread creation from becoming unbounded?
8. How would you design a bounded worker system?
9. How can resource leaks cause cascading failures?
10. How would you instrument resource acquisition and release?

---

## SDE3 / Advanced

1. How would you design resource ownership across multiple services?
2. How would you prevent thread leaks in a plugin or dynamic-module architecture?
3. How can ClassLoaders and background threads cause application redeployment leaks?
4. How would you design bounded concurrency for millions of concurrent tasks?
5. How do virtual threads change thread-management strategies?
6. Why don't virtual threads eliminate resource exhaustion?
7. How would you design a resource pool with leak detection?
8. How would you distinguish resource exhaustion from deadlock and starvation?
9. How would you design graceful degradation when a resource pool is exhausted?
10. How would you build observability around resource lifecycle violations?

---

# 72. Interview Cheat Sheet

```text
THREAD LEAK
    ↓
Thread remains alive longer than intended
    ↓
Thread count grows
    ↓
CPU / memory / OS resources exhausted
```

```text
RESOURCE LEAK
    ↓
Resource acquired
    ↓
Not released
    ↓
Available capacity decreases
    ↓
Resource exhaustion
```

### Common Thread Leak Causes

```text
Infinite loops
Missing shutdown
Unmanaged executors
Indefinite blocking
Failed cancellation
Unbounded thread creation
```

### Common Resource Leak Causes

```text
Missing close()
Missing unlock()
Missing release()
Missing ThreadLocal.remove()
Exception before cleanup
Missing shutdown
```

### Core Java Patterns

```java
try (Resource resource = acquire()) {
    use(resource);
}
```

```java
lock.lock();

try {
    use();
} finally {
    lock.unlock();
}
```

```java
semaphore.acquire();

try {
    use();
} finally {
    semaphore.release();
}
```

```text
executor
   ↓
shutdown()
   ↓
awaitTermination()
   ↓
shutdownNow() if necessary
```

---

# 73. Key Takeaways

1. **A thread leak occurs when threads remain alive beyond their intended lifecycle.**
2. **A resource leak occurs when acquired resources are not properly released.**
3. Thread leaks can exhaust **CPU, memory, native thread capacity, and operating-system resources**.
4. Resource leaks can exhaust **connections, file descriptors, sockets, locks, permits, and memory**.
5. Every resource should have a clearly defined **owner and lifecycle**.
6. Use **try-with-resources** for `AutoCloseable` resources.
7. Use **`try/finally`** for locks, semaphore permits, and other manually managed resources.
8. Executors require explicit lifecycle management.
9. `shutdown()` allows submitted tasks to complete; `shutdownNow()` attempts cancellation through interruption.
10. `interrupt()` is a **cooperative cancellation mechanism**, not forced thread termination.
11. Never silently swallow `InterruptedException` when interruption is part of the cancellation protocol.
12. `ThreadLocal` values should generally be removed when using long-lived worker threads and request-scoped state.
13. Unbounded queues can create memory/resource retention even when there is no traditional leak.
14. Virtual threads reduce the cost of platform-thread management but **do not remove downstream resource limits**.
15. Timeouts, cancellation, backpressure, and bounded concurrency are essential for robust resource management.
16. Thread/resource leaks can cascade into **starvation, timeouts, retry storms, and service-wide failures**.
17. Production diagnosis should combine **thread counts, executor metrics, pool utilization, queue depth, resource wait time, thread dumps, and system metrics**.
18. The strongest design principle is:

```text
Every acquired resource
must have a clear owner,
bounded lifetime,
and guaranteed cleanup.
```

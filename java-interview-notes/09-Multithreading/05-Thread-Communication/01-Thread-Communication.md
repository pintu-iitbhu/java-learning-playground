# Thread Communication

## 1. Overview

Thread communication is the mechanism through which multiple threads coordinate their work when they need to:

* Share data or state
* Wait for another thread to complete some work
* Signal that a condition has changed
* Coordinate production and consumption of data
* Avoid busy-waiting
* Build higher-level concurrency patterns

In Java, thread communication can be implemented using several mechanisms:

```text
Thread Communication
│
├── Shared State
│   ├── synchronized
│   ├── Locks
│   └── Atomic variables
│
├── Monitor-based Communication
│   ├── wait()
│   ├── notify()
│   └── notifyAll()
│
├── Lock-based Communication
│   └── Condition
│       ├── await()
│       ├── signal()
│       └── signalAll()
│
├── Blocking Data Structures
│   └── BlockingQueue
│
└── Higher-Level Coordination
    ├── CountDownLatch
    ├── CyclicBarrier
    ├── Semaphore
    ├── Phaser
    └── CompletableFuture
```

The key idea is:

> Threads should coordinate through well-defined synchronization and communication mechanisms rather than continuously checking shared state.

---

# 2. Why Thread Communication Is Needed

Consider a producer thread and a consumer thread.

The producer creates data:

```java
data = produceData();
```

The consumer needs to wait until the data is available:

```java
consume(data);
```

A naive implementation might continuously check:

```java
while (!dataAvailable) {
    // keep checking
}
```

This is called **busy waiting** or **spinning**.

It wastes CPU resources because the thread remains runnable while there is no useful work to perform.

A better approach is:

```text
Consumer
   │
   │ data unavailable
   ↓
WAIT
   │
   │ Producer creates data
   ↓
SIGNAL
   │
   ↓
Consumer wakes up
   │
   ↓
Consume data
```

Thread communication allows a thread to **stop consuming CPU while waiting for a condition**.

---

# 3. Communication vs Synchronization

These concepts are related but different.

## Synchronization

Synchronization primarily controls access to shared resources.

Example:

```java
synchronized void increment() {
    counter++;
}
```

The purpose is:

```text
Who can access this resource?
```

## Communication

Communication coordinates the execution of threads.

Example:

```java
wait();
notify();
```

The purpose is:

```text
When should this thread continue?
```

A useful distinction is:

```text
Synchronization
    ↓
Protect shared state

Communication
    ↓
Coordinate thread execution
```

In real systems, both are often required together.

---

# 4. Condition-Based Communication

Good thread communication should generally be based on a **condition**.

Example:

```text
Queue is empty
    ↓
Consumer must wait

Queue contains data
    ↓
Consumer can continue
```

Another example:

```text
Buffer is full
    ↓
Producer must wait

Buffer has free space
    ↓
Producer can continue
```

The condition is the important concept.

The thread should not merely wait for another thread to "tell it something happened."

Instead:

> A thread waits until the shared state satisfies a condition that allows it to proceed.

---

# 5. Monitor-Based Communication

Java provides three fundamental methods for monitor-based communication:

```java
wait()
notify()
notifyAll()
```

These methods are defined by `java.lang.Object`.

Therefore, every Java object can potentially act as a monitor and provide these communication operations.

---

# 6. `wait()`

`wait()` causes the current thread to:

1. Release the monitor it owns.
2. Enter the waiting state.
3. Wait until another thread signals the monitor.
4. Reacquire the monitor before continuing.

Example:

```java
synchronized (lock) {
    while (!condition) {
        lock.wait();
    }

    // Continue after condition becomes true
}
```

The important point is:

> `wait()` releases the monitor while the thread is waiting.

This is different from simply calling `sleep()`.

---

# 7. `wait()` vs `sleep()`

This is a very common interview question.

| Feature                      | `wait()`     | `sleep()`   |
| ---------------------------- | ------------ | ----------- |
| Defined by                   | `Object`     | `Thread`    |
| Releases monitor?            | Yes          | No          |
| Used for communication?      | Yes          | No          |
| Requires monitor ownership?  | Yes          | No          |
| Can wake because of timeout? | Yes          | Yes         |
| Can be interrupted?          | Yes          | Yes         |
| Typical purpose              | Coordination | Delay/pause |

Example:

```java
synchronized (lock) {
    lock.wait();
}
```

The lock is released.

But:

```java
synchronized (lock) {
    Thread.sleep(1000);
}
```

The thread sleeps while continuing to hold the monitor.

This can block other threads unnecessarily.

---

# 8. Why `wait()` Must Be Called Inside `synchronized`

This is illegal:

```java
lock.wait();
```

unless the current thread owns `lock`.

Correct:

```java
synchronized (lock) {
    lock.wait();
}
```

Otherwise Java throws:

```text
IllegalMonitorStateException
```

The reason is fundamental.

For `wait()` to work correctly, the JVM must know:

```text
Current Thread
      ↓
owns monitor
      ↓
wait()
      ↓
release monitor
      ↓
enter waiting state
```

Without monitor ownership, the JVM cannot safely perform this operation.

---

# 9. `notify()`

`notify()` wakes **one thread** waiting on the same object's monitor.

Example:

```java
synchronized (lock) {
    lock.notify();
}
```

Important:

`notify()` does not immediately transfer the lock to the awakened thread.

Instead:

```text
Thread A owns lock
       │
       ├── notify()
       │
       ↓
Waiting Thread B becomes eligible
       │
       ↓
Thread A still owns lock
       │
       ↓
Thread A exits synchronized block
       │
       ↓
Thread B competes to acquire lock
```

---

# 10. `notifyAll()`

`notifyAll()` wakes all threads waiting on the object's monitor.

```java
synchronized (lock) {
    lock.notifyAll();
}
```

However, waking all threads does **not** mean all threads execute simultaneously.

Only one thread can acquire a particular monitor at a time.

Therefore:

```text
notifyAll()
    ↓
All waiting threads become eligible
    ↓
They compete for the monitor
    ↓
One acquires it
    ↓
Others wait for the monitor
```

---

# 11. Why `while` Should Be Used Instead of `if`

This is one of the most important rules of `wait()`.

Incorrect:

```java
synchronized (lock) {
    if (!condition) {
        lock.wait();
    }

    useResource();
}
```

Correct:

```java
synchronized (lock) {
    while (!condition) {
        lock.wait();
    }

    useResource();
}
```

Why?

Because a thread that wakes up cannot assume that the condition is still true.

Possible sequence:

```text
Thread A
    ↓
wait()

Thread B
    ↓
changes condition
    ↓
notifyAll()

Thread A wakes

Another thread acquires lock first
    ↓
consumes the resource

Thread A finally gets lock
    ↓
condition is false again
```

The `while` loop checks the condition again.

---

# 12. Spurious Wakeups

Java permits a waiting thread to wake up even without an explicit notification.

This is called a **spurious wakeup**.

Therefore:

```java
while (!condition) {
    lock.wait();
}
```

is required instead of:

```java
if (!condition) {
    lock.wait();
}
```

The general rule is:

> Always wait in a loop that rechecks the condition.

---

# 13. Basic Producer-Consumer Example

```java
class SharedBuffer {

    private int value;
    private boolean available;

    public synchronized void produce(int value)
            throws InterruptedException {

        while (available) {
            wait();
        }

        this.value = value;
        available = true;

        notifyAll();
    }

    public synchronized int consume()
            throws InterruptedException {

        while (!available) {
            wait();
        }

        int result = value;
        available = false;

        notifyAll();

        return result;
    }
}
```

The sequence is:

```text
Producer
   │
   ├── buffer full?
   │       │
   │       └── yes → wait()
   │
   ├── write data
   ├── mark available
   └── notifyAll()
            │
            ↓
Consumer
   │
   ├── buffer empty?
   │       │
   │       └── yes → wait()
   │
   ├── read data
   ├── mark unavailable
   └── notifyAll()
```

---

# 14. The Problem With `wait()` / `notify()`

Although these APIs are fundamental, they are relatively low-level.

Common problems include:

* Forgetting synchronization
* Calling `wait()` on the wrong monitor
* Calling `notify()` on the wrong monitor
* Using `if` instead of `while`
* Lost notifications
* Difficult reasoning with multiple conditions
* Difficult maintenance
* Difficult debugging

For this reason, modern Java applications generally prefer higher-level concurrency abstractions when possible.

---

# 15. Lost Notification Problem

Consider:

```text
Producer
    │
    └── notify()

Consumer
    │
    └── wait()
```

If the notification happens before the consumer starts waiting, the consumer can wait indefinitely.

This is one reason why communication should be based on **state/conditions**, not simply on signals.

Correct design:

```java
while (!dataAvailable) {
    wait();
}
```

The state itself records that the event has happened.

---

# 16. Monitor Communication Model

The overall model is:

```text
                  Shared State
                      │
             ┌────────┴────────┐
             │                 │
         Producer           Consumer
             │                 │
             │                 │
             ↓                 ↓
       change state        check state
             │                 │
             ↓                 │
          notify()             │
                               ↓
                            wait()
```

More precisely:

```text
wait()
  ↓
Release monitor
  ↓
Waiting
  ↓
Notification / interruption / timeout
  ↓
Attempt to reacquire monitor
  ↓
Acquire monitor
  ↓
Recheck condition
  ↓
Continue
```

---

# 17. `notify()` vs `notifyAll()`

### `notify()`

Wakes one waiting thread.

Advantages:

* Potentially less unnecessary wakeup
* Can be efficient when exactly one waiter can make progress

Risks:

* Harder to reason about
* May wake a thread whose condition is still false
* Can cause poor coordination in complex systems

### `notifyAll()`

Wakes all waiting threads.

Advantages:

* Safer for many coordination scenarios
* Reduces risk of waking only an unsuitable waiter

Disadvantages:

* Can cause many threads to wake unnecessarily
* Threads may compete for the same monitor
* Can create performance overhead

A safe default for many simple designs is:

```java
notifyAll();
```

but it should not be used blindly.

---

# 18. Thread Communication Using `Condition`

`Condition` provides a more flexible communication mechanism associated with a `Lock`.

Example:

```java
Lock lock = new ReentrantLock();

Condition condition = lock.newCondition();
```

A thread can wait:

```java
lock.lock();

try {
    while (!conditionSatisfied) {
        condition.await();
    }

    // Continue
} finally {
    lock.unlock();
}
```

Another thread can signal:

```java
lock.lock();

try {
    conditionSatisfied = true;
    condition.signalAll();
} finally {
    lock.unlock();
}
```

---

# 19. Why `Condition` Is More Flexible

With `Object.wait()`:

```text
One monitor
    ↓
One implicit waiting set
```

With `Condition`:

```text
One Lock
   │
   ├── Condition A
   │
   ├── Condition B
   │
   └── Condition C
```

Example:

```java
Condition notEmpty = lock.newCondition();
Condition notFull = lock.newCondition();
```

This is extremely useful for bounded queues.

Conceptually:

```text
Producer
   ↓
notFull.await()

Consumer
   ↓
notEmpty.await()
```

The producer can signal consumers:

```java
notEmpty.signal();
```

The consumer can signal producers:

```java
notFull.signal();
```

This is more precise than having all threads wait on the same monitor condition.

---

# 20. `wait()` vs `Condition.await()`

| `wait()`                     | `Condition.await()`                   |
| ---------------------------- | ------------------------------------- |
| `Object` API                 | `Condition` API                       |
| Works with intrinsic monitor | Works with `Lock`                     |
| One wait set per object      | Multiple conditions per lock          |
| `notify()`                   | `signal()`                            |
| `notifyAll()`                | `signalAll()`                         |
| Less flexible                | More flexible                         |
| Usually simpler              | Better for complex lock-based designs |

Mapping:

```text
wait()       → await()
notify()     → signal()
notifyAll()  → signalAll()
```

---

# 21. BlockingQueue: Higher-Level Communication

For producer-consumer systems, Java provides:

```java
BlockingQueue
```

This is generally preferable to implementing producer-consumer communication manually with `wait()` and `notify()`.

Example:

```java
BlockingQueue<Integer> queue =
        new ArrayBlockingQueue<>(10);
```

Producer:

```java
queue.put(100);
```

Consumer:

```java
Integer value = queue.take();
```

The queue handles the coordination.

Conceptually:

```text
Producer
   │
   │ put()
   ↓
BlockingQueue
   │
   │ take()
   ↓
Consumer
```

If the queue is full:

```text
Producer
    ↓
put()
    ↓
WAIT
```

If the queue is empty:

```text
Consumer
    ↓
take()
    ↓
WAIT
```

This is a much safer abstraction than manually implementing the same behavior.

---

# 22. Thread Communication Abstraction Levels

Java provides multiple levels of concurrency abstraction:

```text
Low Level
   │
   ├── wait()
   ├── notify()
   └── notifyAll()
   │
   ↓
   ├── Lock
   ├── Condition
   │
   ↓
   ├── BlockingQueue
   ├── Semaphore
   ├── CountDownLatch
   ├── CyclicBarrier
   └── Phaser
   │
   ↓
   ├── ExecutorService
   ├── Future
   └── CompletableFuture
   │
   ↓
High Level
```

As a general engineering principle:

> Prefer the highest-level abstraction that correctly expresses the coordination you need.

---

# 23. Common Thread Communication Patterns

## 23.1 Producer-Consumer

```text
Producer
   ↓
Queue
   ↓
Consumer
```

Common Java implementation:

```java
BlockingQueue<T>
```

---

## 23.2 One-Time Coordination

Use:

```java
CountDownLatch
```

Example:

```text
Service A ──┐
Service B ──┼──→ Main Thread
Service C ──┘
```

Main thread waits until all required tasks complete.

---

## 23.3 Resource Limiting

Use:

```java
Semaphore
```

Example:

```text
100 requests
      ↓
Semaphore permits = 10
      ↓
Only 10 concurrent operations
```

---

## 23.4 Repeated Phase Coordination

Use:

```java
CyclicBarrier
```

Example:

```text
Thread A ──┐
Thread B ──┼──→ Phase 1 complete
Thread C ──┘
                 ↓
              Phase 2
```

---

## 23.5 Dynamic Phase Coordination

Use:

```java
Phaser
```

when the number of participating threads/tasks can change between phases.

---

# 24. Thread Communication and Memory Visibility

Thread communication is not only about waking threads.

It also requires correct **memory visibility**.

Suppose:

```java
boolean ready = false;
```

Thread A:

```java
ready = true;
```

Thread B:

```java
while (!ready) {
}
```

Without proper synchronization, Thread B is not guaranteed to observe the update.

Synchronization mechanisms establish memory-ordering guarantees.

For example:

```java
synchronized (lock) {
    ready = true;
}
```

and:

```java
synchronized (lock) {
    while (!ready) {
        lock.wait();
    }
}
```

provides the necessary synchronization relationship.

This connects thread communication directly to the **Java Memory Model**.

---

# 25. Important Mental Model

When designing thread communication, always ask:

```text
1. What shared state exists?

2. What condition must be true?

3. Which thread changes that condition?

4. Which thread waits for that condition?

5. How is the waiting thread notified?

6. How is memory visibility guaranteed?

7. Can the condition become false again?

8. Can multiple threads be waiting?

9. Should one or all threads be signaled?

10. What happens if a thread is interrupted?

11. What happens if a thread times out?

12. Can the system deadlock?
```

This thought process is much more valuable than memorizing `wait()` and `notify()`.

---

# 26. Common Mistakes

### Mistake 1 — Calling `wait()` outside synchronization

```java
lock.wait();
```

Incorrect.

---

### Mistake 2 — Using `if`

```java
if (!condition) {
    wait();
}
```

Prefer:

```java
while (!condition) {
    wait();
}
```

---

### Mistake 3 — Using `sleep()` for coordination

Bad:

```java
Thread.sleep(1000);
```

and assuming another thread has completed.

---

### Mistake 4 — Holding a lock while sleeping

```java
synchronized (lock) {
    Thread.sleep(5000);
}
```

This unnecessarily prevents other threads from acquiring the monitor.

---

### Mistake 5 — Assuming `notify()` transfers the lock

It does not.

The notifying thread continues to own the monitor until it exits the synchronized region.

---

### Mistake 6 — Assuming `notifyAll()` means simultaneous execution

All waiting threads become eligible, but they still compete for the lock.

---

### Mistake 7 — Using low-level primitives unnecessarily

If a `BlockingQueue` solves the problem, manually implementing:

```text
wait()
notify()
```

may add unnecessary complexity.

---

# 27. Interview Questions

## Basic

1. What is thread communication?
2. Why do threads need to communicate?
3. What is `wait()`?
4. What is `notify()`?
5. What is `notifyAll()`?
6. Why are these methods defined in `Object`?
7. Why must `wait()` be called inside synchronized code?
8. What happens when a thread calls `wait()`?
9. Does `notify()` release the lock immediately?
10. What is the difference between `wait()` and `sleep()`?

## Intermediate

1. Why should `wait()` be called inside a `while` loop?
2. What is a spurious wakeup?
3. What is a lost notification?
4. `notify()` vs `notifyAll()`?
5. Why can `notify()` be dangerous?
6. What is the difference between `wait()` and `Condition.await()`?
7. Why use `BlockingQueue` instead of `wait()`/`notify()`?
8. How does producer-consumer work?
9. How does synchronization provide memory visibility?
10. What happens when a waiting thread is interrupted?

## Advanced / SDE2

1. Design a bounded blocking queue.
2. Implement producer-consumer using `wait()`/`notifyAll()`.
3. Implement the same system using `ReentrantLock` and `Condition`.
4. Explain the difference between intrinsic monitors and `Condition`.
5. When would you use `signal()` vs `signalAll()`?
6. How can incorrect signaling cause starvation?
7. How can thread communication lead to deadlock?
8. How does `BlockingQueue` simplify concurrency?
9. Explain the memory visibility guarantees around `wait()` and monitor acquisition.
10. How would you debug a production system where consumer threads are permanently waiting?

## Advanced / SDE3

1. Design a highly concurrent bounded buffer.
2. How would you minimize unnecessary thread wakeups?
3. How would you design multiple independent conditions?
4. How would you handle backpressure?
5. How would you design cancellation and interruption?
6. How would you choose between `BlockingQueue`, `Semaphore`, `Condition`, and `CompletableFuture`?
7. How would you diagnose a system where threads are frequently blocked?
8. How would you prevent starvation in a highly concurrent system?

---

# 28. Key Takeaways

```text
Thread Communication
        │
        ├── Shared State
        │
        ├── Conditions
        │
        ├── Waiting
        │
        └── Signaling
```

Remember these rules:

1. `wait()`, `notify()`, and `notifyAll()` belong to `Object`.
2. `wait()` releases the monitor while waiting.
3. `sleep()` does not release the monitor.
4. `wait()` requires ownership of the object's monitor.
5. `notify()` wakes one waiting thread.
6. `notifyAll()` wakes all waiting threads.
7. `notify()` does not immediately transfer the lock.
8. Always recheck the condition after waking.
9. Prefer `while` over `if` around `wait()`.
10. Use higher-level abstractions such as `BlockingQueue` when appropriate.
11. Thread communication requires both **coordination and memory visibility**.
12. Good concurrency design is **condition-based**, not timing-based.

---

# 29. Next Topics

This topic naturally leads to:

```text
01-Thread-Communication.md
        │
        ├──→ 02-wait-notify-notifyAll.md
        │
        ├──→ 03-Condition-and-Lock-Communication.md
        │
        └──→ 04-Producer-Consumer.md
```

The next important deep-dive is:

**`02-wait-notify-notifyAll.md`**

where the monitor protocol, wait sets, spurious wakeups, lost notifications, interruption, and JVM-level behavior should be examined in much greater detail.

# BlockingQueue

## 1. Introduction

`BlockingQueue` is a thread-safe queue from the `java.util.concurrent` package designed primarily for **producer-consumer** scenarios.

Unlike a normal queue, a `BlockingQueue` provides operations that can **wait automatically** when the queue cannot currently satisfy the requested operation.

There are two important blocking situations:

```text
Producer
   │
   │ put()
   ↓
Queue
   │
   │ take()
   ↓
Consumer
```

### Producer waits when the queue is full

```text
Queue capacity = 100
        ↓
Queue is full
        ↓
Producer calls put()
        ↓
Producer blocks
        ↓
Consumer removes an element
        ↓
Producer continues
```

### Consumer waits when the queue is empty

```text
Queue is empty
        ↓
Consumer calls take()
        ↓
Consumer blocks
        ↓
Producer adds an element
        ↓
Consumer continues
```

This allows threads to coordinate without manually implementing:

```text
wait()
notify()
notifyAll()
```

---

# 2. Package

```java
java.util.concurrent.BlockingQueue
```

It is an interface:

```java
public interface BlockingQueue<E> extends Queue<E>
```

Common implementations include:

```text
BlockingQueue
│
├── ArrayBlockingQueue
├── LinkedBlockingQueue
├── PriorityBlockingQueue
├── DelayQueue
└── SynchronousQueue
```

---

# 3. Why BlockingQueue Exists

Without `BlockingQueue`, a producer-consumer implementation might require explicit synchronization:

```java
synchronized (queue) {
    while (queue.isFull()) {
        queue.wait();
    }

    queue.add(task);
    queue.notifyAll();
}
```

The consumer would need similar logic:

```java
synchronized (queue) {
    while (queue.isEmpty()) {
        queue.wait();
    }

    Task task = queue.remove();
    queue.notifyAll();
}
```

This is easy to get wrong.

`BlockingQueue` encapsulates this coordination.

Instead:

```java
queue.put(task);
```

and:

```java
Task task = queue.take();
```

The queue handles the waiting and signaling internally.

---

# 4. Core Characteristics

A `BlockingQueue` generally provides:

* Thread-safe operations
* Blocking insertion
* Blocking removal
* Optional bounded capacity
* Producer-consumer coordination
* Memory visibility guarantees
* Specialized implementations for different workloads

The interface itself does not mandate one particular locking algorithm.

Each implementation can use different internal synchronization mechanisms.

---

# 5. The Four Groups of Queue Operations

One of the most important things to remember is that `BlockingQueue` provides four behavioral categories.

| Operation           | Success         | Failure / Empty / Full Behavior |
| ------------------- | --------------- | ------------------------------- |
| `add()`             | Adds element    | Throws exception                |
| `offer()`           | Adds element    | Returns `false`                 |
| `put()`             | Adds element    | Blocks                          |
| `offer(e, timeout)` | Adds element    | Waits up to timeout             |
| `remove()`          | Removes element | Throws exception                |
| `poll()`            | Removes element | Returns `null`                  |
| `take()`            | Removes element | Blocks                          |
| `poll(timeout)`     | Removes element | Waits up to timeout             |
| `element()`         | Reads head      | Throws exception                |
| `peek()`            | Reads head      | Returns `null`                  |

This can be remembered as:

```text
                 INSERT
                   │
       ┌───────────┼───────────┐
       ↓           ↓           ↓
      add()     offer()      put()
   exception     false       block
                              │
                        timed offer()
```

And:

```text
                 REMOVE
                   │
       ┌───────────┼───────────┐
       ↓           ↓           ↓
    remove()      poll()      take()
   exception      null        block
                              │
                         timed poll()
```

---

# 6. `add()`

```java
queue.add(task);
```

`add()` attempts to insert the element.

If the queue cannot accept the element because of capacity restrictions, it throws an exception.

For a bounded queue:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(10);
```

If the queue is full:

```java
queue.add(task);
```

can throw:

```text
IllegalStateException
```

Use `add()` when failure through an exception is appropriate.

---

# 7. `offer()`

```java
boolean accepted = queue.offer(task);
```

`offer()` does not block.

If the element can be inserted:

```text
true
```

If the queue is full:

```text
false
```

Example:

```java
if (queue.offer(task)) {
    System.out.println("Task accepted");
} else {
    System.out.println("Queue is full");
}
```

This is useful when the producer should not wait.

---

# 8. `put()`

```java
queue.put(task);
```

`put()` blocks when the queue is full.

Example:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(100);

queue.put(task);
```

If the queue has capacity:

```text
put()
 ↓
insert immediately
```

If full:

```text
put()
 ↓
WAIT
 ↓
consumer removes element
 ↓
producer wakes
 ↓
insert
```

This makes `put()` useful when producers should naturally apply backpressure.

---

# 9. Timed `offer()`

You can specify a maximum waiting time:

```java
boolean accepted =
        queue.offer(
                task,
                2,
                TimeUnit.SECONDS
        );
```

Behavior:

```text
Queue has space
    ↓
insert immediately

Queue is full
    ↓
wait up to 2 seconds
    ↓
space available?
    ├── yes → insert
    └── no  → false
```

The method can throw `InterruptedException`.

---

# 10. `remove()`

```java
Task task = queue.remove();
```

Removes and returns the head element.

If the queue is empty:

```text
No element
    ↓
remove()
    ↓
NoSuchElementException
```

---

# 11. `poll()`

```java
Task task = queue.poll();
```

`poll()` does not block.

If an element exists:

```text
element
```

If the queue is empty:

```text
null
```

Example:

```java
Task task = queue.poll();

if (task != null) {
    process(task);
}
```

---

# 12. `take()`

```java
Task task = queue.take();
```

This is one of the most important methods.

If the queue contains an element:

```text
take()
 ↓
return immediately
```

If empty:

```text
take()
 ↓
BLOCK
 ↓
producer inserts task
 ↓
consumer wakes
 ↓
take() returns task
```

Example:

```java
while (!Thread.currentThread().isInterrupted()) {
    Task task = queue.take();
    process(task);
}
```

---

# 13. Timed `poll()`

A consumer can wait for a limited amount of time:

```java
Task task =
        queue.poll(
                5,
                TimeUnit.SECONDS
        );
```

Behavior:

```text
Element available
    ↓
return immediately

Queue empty
    ↓
wait up to 5 seconds
    ↓
element arrives?
    ├── yes → return element
    └── no  → return null
```

---

# 14. `peek()`

```java
Task task = queue.peek();
```

Returns the head element without removing it.

If the queue is empty:

```text
null
```

It does not block.

---

# 15. `element()`

```java
Task task = queue.element();
```

Returns the head element without removing it.

If the queue is empty:

```text
NoSuchElementException
```

In most concurrent code, `peek()` is often preferable when an empty queue is an expected condition.

---

# 16. Producer-Consumer Pattern

One of the most common uses of `BlockingQueue` is producer-consumer.

```text
                Producer
                   │
                   │ put()
                   ↓
          ┌─────────────────┐
          │  BlockingQueue  │
          └─────────────────┘
                   │
                   │ take()
                   ↓
                Consumer
```

Example:

```java
BlockingQueue<String> queue =
        new ArrayBlockingQueue<>(10);
```

Producer:

```java
Runnable producer = () -> {
    try {
        for (int i = 1; i <= 100; i++) {
            queue.put("Task-" + i);
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
};
```

Consumer:

```java
Runnable consumer = () -> {
    try {
        while (!Thread.currentThread().isInterrupted()) {
            String task = queue.take();
            process(task);
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
};
```

---

# 17. Why `BlockingQueue` Simplifies Producer-Consumer

Without `BlockingQueue`:

```text
Producer
    ↓
check full?
    ↓
wait()
    ↓
notify()
```

Consumer:

```text
Consumer
    ↓
check empty?
    ↓
wait()
    ↓
notify()
```

With `BlockingQueue`:

```text
Producer
    ↓
put()
    ↓
BlockingQueue
    ↓
take()
    ↓
Consumer
```

The queue manages the coordination.

---

# 18. Bounded vs Unbounded Queue

This is an important production concept.

## Bounded Queue

Example:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(1000);
```

Capacity:

```text
1000
```

Once full:

```text
Producer
    ↓
put()
    ↓
BLOCK
```

This provides a form of **backpressure**.

---

## Unbounded Queue

Example:

```java
BlockingQueue<Task> queue =
        new LinkedBlockingQueue<>();
```

The queue has a very large theoretical maximum capacity.

If producers continuously generate work faster than consumers process it:

```text
Producer rate > Consumer rate
        ↓
Queue grows
        ↓
Memory usage grows
        ↓
Latency grows
        ↓
Possible OutOfMemoryError
```

Therefore:

> "Unbounded" does not mean "safe."

---

# 19. Backpressure

Backpressure means slowing down or limiting producers when consumers cannot keep up.

Example:

```text
Producer
  │
  │ 10,000 tasks/sec
  ↓
┌─────────────────┐
│ Queue capacity  │
│     = 1,000     │
└─────────────────┘
  │
  │ 500 tasks/sec
  ↓
Consumer
```

If the queue becomes full:

```text
Producer
    ↓
put()
    ↓
BLOCK
```

This prevents unlimited buffering.

This is one reason bounded `BlockingQueue` implementations are useful in production systems.

---

# 20. BlockingQueue and Thread Safety

`BlockingQueue` implementations are designed for concurrent access.

Multiple producers can operate concurrently:

```text
Producer 1 ──┐
Producer 2 ──┼──> BlockingQueue
Producer 3 ──┘
```

Multiple consumers can also operate concurrently:

```text
                 ┌──> Consumer 1
BlockingQueue ───┼──> Consumer 2
                 └──> Consumer 3
```

The implementation handles the required synchronization.

You should not normally wrap a `BlockingQueue` in another global lock just to make it thread-safe.

---

# 21. Memory Visibility

`BlockingQueue` operations also provide useful memory-visibility guarantees.

Consider:

```java
Task task = new Task();
task.setData("important");

queue.put(task);
```

Another thread:

```java
Task task = queue.take();

System.out.println(task.getData());
```

The queue's synchronization mechanisms establish the necessary happens-before relationship for the handoff.

Conceptually:

```text
Producer Thread

initialize Task
      ↓
queue.put(task)
      │
      │ happens-before
      ↓
queue.take()
      ↓
Consumer Thread
      ↓
observe Task state
```

This is an important connection between concurrent collections and the Java Memory Model.

---

# 22. InterruptedException

Blocking operations commonly declare:

```java
throws InterruptedException
```

For example:

```java
queue.put(task);
```

and:

```java
queue.take();
```

A thread blocked inside these operations can be interrupted.

Correct handling is generally:

```java
try {
    Task task = queue.take();
    process(task);
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

Restoring the interrupt flag is important because catching `InterruptedException` clears the interrupted status.

---

# 23. `BlockingQueue` Does Not Mean Every Method Blocks

This is a common misconception.

These methods can block:

```java
put()
take()
offer(timeout)
poll(timeout)
```

These methods do not normally block waiting for capacity/data:

```java
add()
offer()
remove()
poll()
peek()
element()
```

The name `BlockingQueue` refers to the availability of blocking operations, not that every operation blocks.

---

# 24. Choosing the Correct Implementation

## ArrayBlockingQueue

Use when:

```text
Bounded queue
+
FIFO
+
Fixed capacity
```

Example:

```java
new ArrayBlockingQueue<>(1000);
```

---

## LinkedBlockingQueue

Use when:

```text
Linked structure
+
FIFO
+
Optionally bounded
```

Example:

```java
new LinkedBlockingQueue<>(1000);
```

---

## PriorityBlockingQueue

Use when:

```text
Priority-based processing
```

Example:

```text
Critical
High
Normal
Low
```

---

## DelayQueue

Use when:

```text
Items should become available after a delay
```

---

## SynchronousQueue

Use when:

```text
Direct handoff
+
No buffering
```

---

# 25. BlockingQueue vs ConcurrentLinkedQueue

| Feature             | `BlockingQueue` | `ConcurrentLinkedQueue`             |
| ------------------- | --------------- | ----------------------------------- |
| Thread-safe         | Yes             | Yes                                 |
| Blocking operations | Yes             | No                                  |
| `put()`             | Yes             | No                                  |
| `take()`            | Yes             | No                                  |
| Backpressure        | Can provide     | No built-in capacity                |
| Producer-consumer   | Excellent       | Possible, but requires coordination |
| Typical use         | Worker queues   | Non-blocking concurrent queues      |

Mental model:

```text
Need waiting?
    ↓
BlockingQueue

Need non-blocking queue?
    ↓
ConcurrentLinkedQueue
```

---

# 26. BlockingQueue vs synchronized Queue

You could build:

```java
Queue<Task> queue =
        Collections.synchronizedList(...);
```

or synchronize manually.

But this does not automatically provide the rich producer-consumer semantics of `BlockingQueue`.

With `BlockingQueue`:

```java
queue.put(task);
queue.take();
```

you get queue-specific blocking semantics designed for concurrent workflows.

---

# 27. BlockingQueue and ExecutorService

`BlockingQueue` is also fundamental to Java's executor framework.

Conceptually:

```text
                    ExecutorService
                          │
                          ↓
                  ThreadPoolExecutor
                          │
                          ↓
                    Work Queue
                          │
                    BlockingQueue
                          │
              ┌───────────┼───────────┐
              ↓           ↓           ↓
           Worker 1    Worker 2    Worker 3
```

For example, `ThreadPoolExecutor` can use:

```java
BlockingQueue<Runnable> workQueue;
```

Common choices include:

```java
LinkedBlockingQueue
ArrayBlockingQueue
SynchronousQueue
```

Therefore, understanding `BlockingQueue` is essential before studying `ThreadPoolExecutor` internals.

---

# 28. Important Production Considerations

When choosing a blocking queue, consider:

### 1. Capacity

Should the queue be:

```text
bounded
```

or:

```text
unbounded
```

?

---

### 2. Producer Rate

How quickly are tasks generated?

```text
tasks/sec
```

---

### 3. Consumer Rate

How quickly can workers process tasks?

```text
tasks/sec
```

---

### 4. Burst Traffic

Can traffic temporarily spike?

```text
Normal:
500 tasks/sec

Burst:
5000 tasks/sec
```

---

### 5. Backpressure

What happens when the queue becomes full?

Possible strategies:

```text
Block producer
Reject task
Drop task
Run task in caller
Retry
Send to another system
```

---

### 6. Memory

Large queues consume memory.

A queue is not free storage.

---

### 7. Latency

A task waiting in a queue contributes directly to end-to-end latency.

```text
Request
  ↓
Queue wait
  ↓
Processing
  ↓
Response
```

---

# 29. Common Mistakes

## Mistake 1 — Using an unbounded queue blindly

```java
new LinkedBlockingQueue<>();
```

can hide overload.

---

## Mistake 2 — Using `offer()` when tasks must never be dropped

```java
if (!queue.offer(task)) {
    // task rejected
}
```

`offer()` can return `false`.

---

## Mistake 3 — Using `add()` when queue-full conditions are normal

`add()` throws an exception when insertion fails.

If rejection is expected, `offer()` may be more appropriate.

---

## Mistake 4 — Ignoring interruption

Bad:

```java
catch (InterruptedException e) {
    e.printStackTrace();
}
```

Better:

```java
catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

---

## Mistake 5 — Using `sleep()` to coordinate producer and consumer

Avoid:

```java
while (queue.isEmpty()) {
    Thread.sleep(100);
}
```

Prefer:

```java
queue.take();
```

The queue already provides the required blocking mechanism.

---

# 30. Interview Questions

## Basic

### Q1. What is a `BlockingQueue`?

A thread-safe queue that supports operations which can block until insertion or removal becomes possible.

### Q2. Why is it useful?

It simplifies producer-consumer coordination and provides built-in waiting and signaling.

### Q3. What is the difference between `put()` and `offer()`?

```text
put()
    → blocks if full

offer()
    → immediately returns false if full
```

### Q4. What is the difference between `take()` and `poll()`?

```text
take()
    → blocks if empty

poll()
    → immediately returns null if empty
```

---

# 31. Intermediate Interview Questions

### Q1. What are the major `BlockingQueue` implementations?

```text
ArrayBlockingQueue
LinkedBlockingQueue
PriorityBlockingQueue
DelayQueue
SynchronousQueue
```

### Q2. Why would you use a bounded queue?

To limit memory usage and provide backpressure.

### Q3. Why can an unbounded queue be dangerous?

Because producers can continuously add work faster than consumers process it, causing queue growth and potentially exhausting memory.

### Q4. When would you use `SynchronousQueue`?

When tasks should be handed directly from producers to consumers without intermediate buffering.

### Q5. How does `BlockingQueue` help with producer-consumer?

Producers can block when the queue is full and consumers can block when it is empty.

---

# 32. Advanced Interview Questions

### Q1. How does `BlockingQueue` internally implement blocking?

The exact mechanism depends on the implementation. Implementations commonly use synchronization primitives such as locks and conditions to coordinate producers and consumers.

For example, a bounded queue can conceptually maintain conditions such as:

```text
notEmpty
notFull
```

Producer:

```text
queue full
    ↓
await(notFull)
```

Consumer:

```text
queue empty
    ↓
await(notEmpty)
```

When state changes, the appropriate waiting threads are signaled.

---

### Q2. Why is `ArrayBlockingQueue` bounded by design?

Because it uses a fixed-size array. Its capacity is determined when the queue is constructed.

---

### Q3. Is `LinkedBlockingQueue` always unbounded?

No.

It can be explicitly bounded:

```java
new LinkedBlockingQueue<>(1000);
```

If no capacity is specified, it uses a very large maximum capacity.

---

### Q4. Does `BlockingQueue` guarantee fairness?

Not universally.

Fairness characteristics depend on the implementation and configuration.

For example, `ArrayBlockingQueue` provides an optional fairness setting:

```java
new ArrayBlockingQueue<>(100, true);
```

Fairness can reduce starvation but may reduce throughput.

---

### Q5. Can `BlockingQueue` contain `null`?

No.

`null` is generally prohibited because:

```java
poll()
```

uses `null` to indicate that no element is available.

---

# 33. Mental Model

Remember `BlockingQueue` as:

```text
                    BlockingQueue
                         │
          ┌──────────────┴──────────────┐
          ↓                             ↓
      Producer                       Consumer
          │                             │
        put()                         take()
          │                             │
          ↓                             ↓
     Queue Full?                  Queue Empty?
          │                             │
         YES                           YES
          ↓                             ↓
       BLOCK                          BLOCK
          │                             │
          └──────────────┬──────────────┘
                         ↓
                    Coordination
```

And the core API:

```text
INSERT
────────────────────────────
add()          → exception
offer()        → false
put()          → block
offer(timeout) → wait


REMOVE
────────────────────────────
remove()       → exception
poll()         → null
take()         → block
poll(timeout)  → wait
```

---

# 34. Key Takeaways

* `BlockingQueue` is a thread-safe queue designed for concurrent producer-consumer workflows.
* `put()` blocks when the queue is full.
* `take()` blocks when the queue is empty.
* `offer()` and `poll()` are non-blocking.
* Timed `offer()` and `poll()` provide bounded waiting.
* Bounded queues provide an important form of backpressure.
* Unbounded queues can hide overload and create memory-pressure problems.
* `ArrayBlockingQueue` is fixed-size and array-backed.
* `LinkedBlockingQueue` is linked-node based and can be bounded or effectively unbounded.
* `PriorityBlockingQueue` processes elements according to priority.
* `DelayQueue` exposes elements after their delay expires.
* `SynchronousQueue` provides direct producer-consumer handoff without buffering.
* `BlockingQueue` is heavily used inside executor and thread-pool implementations.
* Blocking operations respond to thread interruption.
* Understanding `BlockingQueue` requires understanding **thread coordination, interruption, locks, conditions, backpressure, and producer-consumer design**.

---

## Related Topics

```text
05-Thread-Communication/
├── 02-wait-notify-notifyAll.md
├── 03-Condition-and-Lock-Communication.md
└── 04-Producer-Consumer.md

07-Executor-Framework/
├── 03-ThreadPoolExecutor.md
├── 04-Thread-Pool-Internals.md
└── 05-Thread-Pool-Sizing-and-Configuration.md

08-Concurrent-Collections/
├── 03-ConcurrentHashMap.md
├── 04-Concurrent-Queues-and-Sets.md
└── 06-Synchronized-vs-Concurrent-Collections.md
```

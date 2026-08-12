# Concurrent Collections Overview

## 1. Introduction

Concurrent collections are data structures provided by the Java Collections Framework that are designed to be safely accessed and modified by multiple threads concurrently.

Traditional collections such as:

```java
ArrayList
HashMap
HashSet
LinkedList
```

are **not thread-safe** when multiple threads perform concurrent modifications.

Java provides specialized concurrent collections in the `java.util.concurrent` package:

```text
java.util.concurrent
├── ConcurrentHashMap
├── ConcurrentLinkedQueue
├── ConcurrentLinkedDeque
├── CopyOnWriteArrayList
├── CopyOnWriteArraySet
├── BlockingQueue
│   ├── ArrayBlockingQueue
│   ├── LinkedBlockingQueue
│   ├── PriorityBlockingQueue
│   ├── DelayQueue
│   └── SynchronousQueue
├── ConcurrentSkipListMap
└── ConcurrentSkipListSet
```

These collections provide different concurrency guarantees and performance characteristics depending on the workload.

---

# 2. Why Do We Need Concurrent Collections?

Consider a normal `HashMap`:

```java
Map<String, Integer> map = new HashMap<>();

map.put("A", 100);
```

If multiple threads modify the same map concurrently:

```text
Thread 1 ──┐
           ├──> HashMap
Thread 2 ──┤
           │
Thread 3 ──┘
```

the collection can experience:

* Race conditions
* Lost updates
* Visibility problems
* Structural corruption
* Unexpected exceptions
* Inconsistent results

A simple solution would be:

```java
Map<String, Integer> map =
        Collections.synchronizedMap(new HashMap<>());
```

This makes individual operations synchronized, but it can introduce significant contention.

Concurrent collections are designed to provide better concurrency than simply putting one large lock around the entire collection.

---

# 3. Concurrent Collections vs Synchronized Collections

There are two fundamentally different approaches.

## 3.1 Synchronized Collection

Example:

```java
Map<String, Integer> map =
        Collections.synchronizedMap(new HashMap<>());
```

Conceptually:

```text
Thread 1 ──> LOCK ──> HashMap operation ──> UNLOCK
Thread 2 ──> WAIT
Thread 3 ──> WAIT
```

Only one thread can generally execute a synchronized operation at a time.

---

## 3.2 Concurrent Collection

Example:

```java
Map<String, Integer> map =
        new ConcurrentHashMap<>();
```

The implementation is designed to allow multiple threads to make progress concurrently where possible.

Conceptually:

```text
Thread 1 ──> bucket/operation A
Thread 2 ──> bucket/operation B
Thread 3 ──> bucket/operation C
```

The actual implementation differs by collection, but the key idea is:

> Minimize unnecessary contention while maintaining thread safety.

---

# 4. Main Categories

Concurrent collections can be broadly divided into four categories.

```text
Concurrent Collections
│
├── Concurrent Maps
│   ├── ConcurrentHashMap
│   └── ConcurrentSkipListMap
│
├── Concurrent Queues
│   ├── ConcurrentLinkedQueue
│   ├── ConcurrentLinkedDeque
│   └── BlockingQueue implementations
│
├── Copy-on-Write Collections
│   ├── CopyOnWriteArrayList
│   └── CopyOnWriteArraySet
│
└── Concurrent Sorted Collections
    ├── ConcurrentSkipListMap
    └── ConcurrentSkipListSet
```

---

# 5. ConcurrentHashMap

`ConcurrentHashMap` is one of the most important concurrent collections in Java.

```java
Map<String, Integer> map =
        new ConcurrentHashMap<>();
```

It provides a thread-safe map implementation optimized for concurrent access.

Example:

```java
ConcurrentHashMap<String, Integer> counts =
        new ConcurrentHashMap<>();

counts.put("Java", 1);
counts.put("Go", 2);

Integer value = counts.get("Java");
```

It supports concurrent reads and updates without requiring the entire map to be locked.

---

## 5.1 Important Operations

```java
put()
get()
remove()

putIfAbsent()
compute()
computeIfAbsent()
computeIfPresent()

merge()
replace()
replaceAll()
```

These compound operations are especially important in concurrent programming.

Example:

```java
counts.merge("Java", 1, Integer::sum);
```

This is preferable to:

```java
if (!counts.containsKey("Java")) {
    counts.put("Java", 1);
} else {
    counts.put("Java", counts.get("Java") + 1);
}
```

The second version contains a race condition because the operations are not atomic as a group.

---

# 6. Why HashMap + synchronized Is Different

Consider:

```java
Map<String, Integer> map =
        Collections.synchronizedMap(new HashMap<>());
```

versus:

```java
ConcurrentHashMap<String, Integer> map =
        new ConcurrentHashMap<>();
```

The important distinction is not simply:

```text
thread-safe
vs
not thread-safe
```

Both can provide thread-safe individual operations.

The important distinction is:

```text
synchronizedMap
    ↓
coarse-grained synchronization

ConcurrentHashMap
    ↓
concurrency-oriented implementation
    ↓
lower unnecessary contention
```

`ConcurrentHashMap` should generally be preferred when the application requires a highly concurrent map.

---

# 7. BlockingQueue

A `BlockingQueue` is a queue designed for producer-consumer scenarios.

Important implementations include:

```text
BlockingQueue
│
├── ArrayBlockingQueue
├── LinkedBlockingQueue
├── PriorityBlockingQueue
├── DelayQueue
└── SynchronousQueue
```

Example:

```java
BlockingQueue<String> queue =
        new LinkedBlockingQueue<>();
```

Producer:

```java
queue.put("Task-1");
```

Consumer:

```java
String task = queue.take();
```

The important behavior is:

```text
Producer
   │
   ↓
put()
   │
   ↓
BlockingQueue
   │
   ↓
take()
   │
   ↓
Consumer
```

If the queue is empty:

```java
take()
```

can block until an element becomes available.

If the queue is full:

```java
put()
```

can block until capacity becomes available.

This makes `BlockingQueue` extremely useful for implementing producer-consumer systems.

---

# 8. ArrayBlockingQueue

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(100);
```

Characteristics:

* Array-backed
* Bounded
* Fixed capacity
* FIFO ordering
* Useful for explicit backpressure
* Supports blocking operations

Example:

```java
queue.put(task);
Task task = queue.take();
```

Because capacity is fixed, it can prevent unlimited task accumulation.

---

# 9. LinkedBlockingQueue

```java
BlockingQueue<Task> queue =
        new LinkedBlockingQueue<>();
```

Characteristics:

* Linked-node based
* Optionally bounded
* FIFO
* Blocking
* Commonly used with executor-based systems

A capacity can be explicitly specified:

```java
new LinkedBlockingQueue<>(1000);
```

Without an explicit capacity, the maximum capacity is very large.

Therefore:

> An unbounded queue does not provide meaningful backpressure against task producers.

---

# 10. PriorityBlockingQueue

```java
BlockingQueue<Task> queue =
        new PriorityBlockingQueue<>();
```

Unlike FIFO queues, elements are ordered according to their priority.

Example:

```text
Priority 1 → Critical
Priority 2 → High
Priority 3 → Normal
```

A consumer receives the highest-priority available element first.

Important:

> `PriorityBlockingQueue` is not FIFO for elements with different priorities.

---

# 11. DelayQueue

`DelayQueue` contains elements that become available only after their delay expires.

Typical use cases:

* Scheduled tasks
* Expiring objects
* Retry queues
* Delayed notifications
* TTL-like processing

Conceptually:

```text
Task
  │
  ├── delay = 5 seconds
  │
  ↓
DelayQueue
  │
  │ wait
  ↓
available after 5 seconds
```

Elements must implement `Delayed`.

---

# 12. SynchronousQueue

`SynchronousQueue` has effectively **zero capacity**.

```java
BlockingQueue<Task> queue =
        new SynchronousQueue<>();
```

A producer cannot place an element into the queue unless a consumer is ready to receive it.

Conceptually:

```text
Producer
    │
    │ handoff
    ↓
Consumer
```

There is no intermediate storage.

This makes it useful for direct handoff scenarios and is important for understanding some executor configurations.

---

# 13. ConcurrentLinkedQueue

```java
Queue<Task> queue =
        new ConcurrentLinkedQueue<>();
```

It is:

* Thread-safe
* Non-blocking
* Lock-free in its core algorithmic approach
* Unbounded
* Suitable for high-concurrency queue access

Example:

```java
queue.offer(task);

Task task = queue.poll();
```

Unlike `BlockingQueue`, operations do not wait for elements or capacity.

If no element exists:

```java
queue.poll();
```

returns:

```java
null
```

---

# 14. CopyOnWriteArrayList

```java
List<String> list =
        new CopyOnWriteArrayList<>();
```

The basic idea is:

> Reads operate on an immutable snapshot while writes create a new underlying array.

Conceptually:

```text
Original Array
[A, B, C]
     │
     │ write
     ↓
New Array
[A, B, C, D]
```

This makes it particularly useful when:

```text
Reads >>> Writes
```

Typical use cases:

* Listener lists
* Configuration snapshots
* Event subscriber lists
* Read-heavy data

It is generally a poor choice when writes are frequent because every modification may require copying the underlying array.

---

# 15. CopyOnWriteArraySet

`CopyOnWriteArraySet` is based on copy-on-write semantics while maintaining set semantics.

```java
Set<String> set =
        new CopyOnWriteArraySet<>();
```

Useful when:

```text
Many readers
Few writers
```

and the collection is relatively small.

---

# 16. ConcurrentSkipListMap

```java
ConcurrentSkipListMap<Integer, String> map =
        new ConcurrentSkipListMap<>();
```

It provides:

* Thread-safe access
* Sorted keys
* Concurrent operations
* Expected logarithmic-time operations

Unlike `ConcurrentHashMap`, it maintains ordering.

Conceptually:

```text
ConcurrentHashMap
    ↓
Fast concurrent map
    ↓
No ordering guarantee

ConcurrentSkipListMap
    ↓
Concurrent sorted map
    ↓
Sorted keys
```

---

# 17. ConcurrentSkipListSet

`ConcurrentSkipListSet` provides a concurrent sorted set.

```java
Set<Integer> set =
        new ConcurrentSkipListSet<>();
```

Example:

```java
set.add(50);
set.add(10);
set.add(30);
```

Iteration follows sorted order:

```text
10
30
50
```

---

# 18. Atomicity of Collection Operations

One of the most important concepts is:

> Thread-safe collection does not automatically make a sequence of operations atomic.

For example:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Even with `ConcurrentHashMap`, this sequence is problematic.

Two threads can execute:

```text
Thread 1:
containsKey() → false

Thread 2:
containsKey() → false

Thread 1:
put()

Thread 2:
put()
```

Use an atomic compound operation instead:

```java
map.putIfAbsent(key, value);
```

or:

```java
map.computeIfAbsent(key, k -> createValue());
```

This distinction is extremely important for interviews.

---

# 19. Weakly Consistent Iterators

Many concurrent collections provide iterators that are **weakly consistent**.

For example:

```java
ConcurrentHashMap<String, Integer> map =
        new ConcurrentHashMap<>();
```

One thread may iterate:

```java
for (String key : map.keySet()) {
    // ...
}
```

while another thread modifies the map.

The iterator does not generally behave like an ordinary collection iterator that immediately throws `ConcurrentModificationException`.

Instead, concurrent collections are designed to allow iteration while updates occur, with semantics specific to the collection.

Important:

> Weakly consistent does not mean the iterator represents a perfectly frozen snapshot.

---

# 20. Fail-Fast vs Weakly Consistent

Traditional collections often have fail-fast iterators.

Example:

```java
List<Integer> list =
        new ArrayList<>();
```

Concurrent structural modification during iteration can result in:

```text
ConcurrentModificationException
```

Concurrent collections typically use different iteration semantics.

```text
Traditional Collection
        ↓
Fail-fast iterator
        ↓
Concurrent modification
        ↓
Possible ConcurrentModificationException


Concurrent Collection
        ↓
Weakly consistent / snapshot-style semantics
        ↓
Concurrent modification allowed
```

The exact semantics depend on the collection.

---

# 21. Concurrent Collection Selection Guide

A useful decision tree:

```text
Need a concurrent Map?
        │
        ├── No ordering required
        │       ↓
        │   ConcurrentHashMap
        │
        └── Sorted keys required
                ↓
        ConcurrentSkipListMap
```

For queues:

```text
Need blocking behavior?
        │
        ├── Yes
        │    ↓
        │ BlockingQueue
        │
        └── No
             ↓
        ConcurrentLinkedQueue
```

For read-heavy lists:

```text
Reads >> Writes?
        │
        ├── Yes
        │    ↓
        │ CopyOnWriteArrayList
        │
        └── No
             ↓
        Consider other designs
```

---

# 22. Important Comparison

| Collection              | Thread-Safe | Blocking | Ordering      | Typical Use                      |
| ----------------------- | ----------- | -------- | ------------- | -------------------------------- |
| `ConcurrentHashMap`     | Yes         | No       | No            | Concurrent key-value access      |
| `ConcurrentSkipListMap` | Yes         | No       | Sorted        | Concurrent sorted map            |
| `ConcurrentLinkedQueue` | Yes         | No       | FIFO          | Non-blocking queue               |
| `ArrayBlockingQueue`    | Yes         | Yes      | FIFO          | Bounded producer-consumer        |
| `LinkedBlockingQueue`   | Yes         | Yes      | FIFO          | Producer-consumer                |
| `PriorityBlockingQueue` | Yes         | Yes      | Priority      | Priority-based processing        |
| `DelayQueue`            | Yes         | Yes      | Delay         | Delayed tasks                    |
| `SynchronousQueue`      | Yes         | Yes      | Handoff       | Direct producer-consumer handoff |
| `CopyOnWriteArrayList`  | Yes         | No       | List order    | Read-heavy lists                 |
| `CopyOnWriteArraySet`   | Yes         | No       | Set semantics | Read-heavy sets                  |
| `ConcurrentSkipListSet` | Yes         | No       | Sorted        | Concurrent sorted set            |

---

# 23. Concurrent Collections and the Java Memory Model

Concurrent collections are not just about locking.

Their implementations rely on Java Memory Model guarantees involving concepts such as:

```text
Atomicity
Visibility
Ordering
CAS
Volatile reads/writes
Synchronization
Happens-before
```

For example, when one thread publishes an object through an appropriate concurrent data structure and another thread retrieves it, the collection's concurrency mechanisms establish the necessary visibility guarantees.

Therefore, concurrent collections should be understood together with:

```text
04-Atomic-and-Lock-Free-Concurrency/
        ↓
11-Java-Memory-Model/
```

---

# 24. Concurrent Collections vs External Locking

Avoid unnecessarily doing:

```java
synchronized (map) {
    map.put(key, value);
}
```

when the map itself is designed for concurrent access:

```java
ConcurrentHashMap<K, V> map =
        new ConcurrentHashMap<>();
```

However, external synchronization may still be required when **multiple operations must form one atomic transaction**.

Example:

```java
synchronized (lock) {
    // multiple operations that must happen together
}
```

The important question is not:

> "Is the collection thread-safe?"

The better question is:

> "Is the entire operation I am performing atomic?"

---

# 25. Common Mistakes

## Mistake 1: Assuming `HashMap` is thread-safe

```java
HashMap<K, V>
```

is not designed for concurrent modification.

---

## Mistake 2: Assuming `ConcurrentHashMap` makes everything atomic

This is unsafe:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Prefer:

```java
map.putIfAbsent(key, value);
```

---

## Mistake 3: Using `CopyOnWriteArrayList` for write-heavy workloads

Every mutation can require copying the backing array.

---

## Mistake 4: Assuming all concurrent queues block

They do not.

```text
ConcurrentLinkedQueue
    ↓
Non-blocking

BlockingQueue
    ↓
Blocking operations available
```

---

## Mistake 5: Using an unbounded queue without understanding backpressure

An unbounded queue can allow work to accumulate indefinitely.

This can result in:

```text
Queue growth
    ↓
Memory pressure
    ↓
High latency
    ↓
OutOfMemoryError
```

---

## Mistake 6: Synchronizing a concurrent collection unnecessarily

Adding a global lock around a highly concurrent data structure can eliminate much of its concurrency advantage.

---

# 26. Interview Perspective

You should be able to answer the following after completing this section.

### Basic

1. What are concurrent collections?
2. Why is `HashMap` not thread-safe?
3. What is `ConcurrentHashMap`?
4. What is `BlockingQueue`?
5. What is `CopyOnWriteArrayList`?

### Intermediate

1. `ConcurrentHashMap` vs `synchronizedMap`
2. `ArrayBlockingQueue` vs `LinkedBlockingQueue`
3. `ConcurrentLinkedQueue` vs `BlockingQueue`
4. Why use `CopyOnWriteArrayList`?
5. What is weakly consistent iteration?
6. What is `putIfAbsent()`?
7. Why is `containsKey()` + `put()` unsafe?

### Advanced

1. How does `ConcurrentHashMap` work internally?
2. How does CAS contribute to concurrent collections?
3. Why doesn't `ConcurrentHashMap` allow `null` keys/values?
4. How does `computeIfAbsent()` provide atomicity?
5. How does `SynchronousQueue` work?
6. When would you choose `ConcurrentSkipListMap`?
7. How does `CopyOnWriteArrayList` trade write performance for read performance?
8. How do concurrent collections interact with the Java Memory Model?
9. What guarantees do weakly consistent iterators provide?
10. How would you choose a concurrent collection for a production system?

---

# 27. Real-World Selection Examples

### Example 1 — User/session lookup

```java
ConcurrentHashMap<String, Session> sessions;
```

Reason:

```text
High concurrent reads
+
Concurrent updates
+
Key-value lookup
```

---

### Example 2 — Background task queue

```java
BlockingQueue<Task> queue =
        new LinkedBlockingQueue<>(1000);
```

Reason:

```text
Producer
    ↓
Queue
    ↓
Consumer
```

with natural blocking and backpressure.

---

### Example 3 — Event listeners

```java
CopyOnWriteArrayList<Listener> listeners;
```

Reason:

```text
Many reads
Few modifications
```

---

### Example 4 — Non-blocking work queue

```java
ConcurrentLinkedQueue<Task> queue;
```

Reason:

```text
Non-blocking offer/poll
+
High concurrent access
```

---

# 28. Mental Model

The most important mental model is:

```text
                 Concurrent Collections
                         │
        ┌────────────────┼────────────────┐
        │                │                │
        ↓                ↓                ↓
     Map              Queue             List/Set
        │                │                │
        ↓                ↓                ↓
ConcurrentHashMap   BlockingQueue    CopyOnWrite
        │                │
        │                ├── ArrayBlockingQueue
        │                ├── LinkedBlockingQueue
        │                ├── PriorityBlockingQueue
        │                ├── DelayQueue
        │                └── SynchronousQueue
        │
        └── ConcurrentSkipListMap
```

And underneath all of them:

```text
                Java Memory Model
                       │
             ┌─────────┼─────────┐
             ↓         ↓         ↓
          Atomicity Visibility Ordering
             │         │         │
             └─────────┼─────────┘
                       ↓
                 Thread Safety
                       ↓
              Concurrent Collections
```

---

# 29. Key Takeaways

* Concurrent collections are designed specifically for multi-threaded access.
* Thread-safe does **not** mean every sequence of operations is atomic.
* `ConcurrentHashMap` is the primary concurrent map for unordered key-value access.
* `ConcurrentSkipListMap` provides concurrent sorted-map semantics.
* `BlockingQueue` is fundamental for producer-consumer systems.
* `ConcurrentLinkedQueue` provides non-blocking concurrent queue operations.
* `CopyOnWriteArrayList` is optimized for read-heavy workloads.
* `SynchronousQueue` provides direct producer-consumer handoff without storage.
* Concurrent collections use techniques such as CAS, volatile operations, synchronization, and specialized algorithms.
* Weakly consistent iteration allows concurrent modification without requiring a global lock.
* Choosing the right concurrent collection depends on **access pattern, ordering requirements, blocking behavior, read/write ratio, contention, and backpressure requirements**.
* Understanding concurrent collections requires understanding **atomicity, visibility, ordering, and the Java Memory Model**.

---

## Related Topics

```text
04-Atomic-and-Lock-Free-Concurrency/
├── 01-volatile.md
├── 02-Atomic-Variables.md
└── 03-CAS-and-Lock-Free-Programming.md

05-Thread-Communication/
├── 01-Thread-Communication.md
└── 04-Producer-Consumer.md

07-Executor-Framework/
├── 03-ThreadPoolExecutor.md
└── 04-Thread-Pool-Internals.md

11-Java-Memory-Model/
├── 01-Java-Memory-Model.md
└── 02-Happens-Before.md
```

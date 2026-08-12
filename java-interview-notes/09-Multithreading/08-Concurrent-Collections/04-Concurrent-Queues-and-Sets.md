# Concurrent Queues and Sets

## 1. Introduction

Java provides several concurrent queue and set implementations in the `java.util.concurrent` package.

These data structures are designed for scenarios where multiple threads need to access, insert, remove, or iterate over shared collections concurrently.

The major concurrent queue and set implementations are:

```text
Concurrent Queues
│
├── ConcurrentLinkedQueue
├── ConcurrentLinkedDeque
├── BlockingQueue implementations
│   ├── ArrayBlockingQueue
│   ├── LinkedBlockingQueue
│   ├── PriorityBlockingQueue
│   ├── DelayQueue
│   └── SynchronousQueue
│
└── ConcurrentSkipListMap / Set
    └── ConcurrentSkipListSet
```

This file focuses primarily on:

```text
ConcurrentLinkedQueue
ConcurrentLinkedDeque
ConcurrentSkipListSet
ConcurrentSkipListMap
```

`BlockingQueue` is covered separately in:

```text
08-Concurrent-Collections/
└── 02-BlockingQueue.md
```

---

# 2. Why Concurrent Queues and Sets?

A normal collection such as:

```java
Queue<Task> queue = new LinkedList<>();
```

is not designed for concurrent access.

If multiple threads modify it simultaneously:

```text
Producer 1 ──┐
Producer 2 ──┼──> Shared Queue
Consumer 1 ──┤
Consumer 2 ──┘
```

we need guarantees around:

* Atomicity
* Visibility
* Ordering
* Thread safety
* Concurrent modification
* Memory consistency

A concurrent collection provides these guarantees without requiring the application to place one large external lock around every operation.

---

# 3. Concurrent Queue Categories

Concurrent queues can be broadly divided into:

```text
                    Concurrent Queues
                          │
          ┌───────────────┴───────────────┐
          ↓                               ↓
    Non-Blocking                      Blocking
          │                               │
          ↓                               ↓
ConcurrentLinkedQueue             BlockingQueue
ConcurrentLinkedDeque             │
                                  ├── ArrayBlockingQueue
                                  ├── LinkedBlockingQueue
                                  ├── PriorityBlockingQueue
                                  ├── DelayQueue
                                  └── SynchronousQueue
```

The most important distinction is:

```text
ConcurrentLinkedQueue
    ↓
non-blocking

BlockingQueue
    ↓
can block
```

---

# 4. ConcurrentLinkedQueue

`ConcurrentLinkedQueue` is a thread-safe, non-blocking FIFO queue.

```java
ConcurrentLinkedQueue<Task> queue =
        new ConcurrentLinkedQueue<>();
```

It is located in:

```java
java.util.concurrent.ConcurrentLinkedQueue
```

It is designed for scenarios where multiple threads need to enqueue and dequeue elements without using blocking waits.

---

# 5. Basic Usage

Producer:

```java
queue.offer(task);
```

Consumer:

```java
Task task = queue.poll();
```

Example:

```java
ConcurrentLinkedQueue<String> queue =
        new ConcurrentLinkedQueue<>();

queue.offer("Task-1");
queue.offer("Task-2");

System.out.println(queue.poll());
```

Output:

```text
Task-1
```

The queue follows FIFO ordering.

---

# 6. Important Methods

The commonly used operations are:

```java
offer()
add()
poll()
remove()
peek()
element()
```

For concurrent queue code, these are particularly useful:

```java
offer()
poll()
peek()
```

because they provide non-blocking behavior.

---

# 7. `offer()`

```java
queue.offer(task);
```

Adds an element to the queue.

For `ConcurrentLinkedQueue`, the queue is unbounded, so insertion normally succeeds unless resource limitations such as memory exhaustion occur.

---

# 8. `poll()`

```java
Task task = queue.poll();
```

Removes and returns the head element.

If the queue is empty:

```text
null
```

is returned.

It does not block.

Example:

```java
Task task = queue.poll();

if (task != null) {
    process(task);
}
```

---

# 9. `peek()`

```java
Task task = queue.peek();
```

Returns the head element without removing it.

If the queue is empty:

```text
null
```

is returned.

---

# 10. Non-Blocking Behavior

Consider:

```java
Task task = queue.poll();
```

If no task is available:

```text
Queue empty
    ↓
poll()
    ↓
null
```

The thread continues executing.

Compare this with:

```java
Task task = blockingQueue.take();
```

which can result in:

```text
Queue empty
    ↓
take()
    ↓
BLOCK
```

Therefore:

```text
ConcurrentLinkedQueue
        ↓
try and continue

BlockingQueue
        ↓
wait for availability
```

---

# 11. ConcurrentLinkedQueue and CAS

`ConcurrentLinkedQueue` is designed around **non-blocking algorithms** and uses atomic operations such as CAS internally.

Conceptually:

```text
Thread 1 ──┐
Thread 2 ──┼──> CAS-based queue update
Thread 3 ──┘
```

Suppose two threads try to add elements:

```text
Current tail
     │
     ↓
   Node A

Thread 1:
CAS(tail.next, null, Node B)
       ↓
     success

Thread 2:
CAS(tail.next, null, Node C)
       ↓
     failure
       ↓
     retry
```

The actual implementation contains additional details and optimizations, but the important concept is:

> Multiple threads can make progress without acquiring a traditional lock around the entire queue.

---

# 12. Lock-Free vs Blocking

A lock-based queue may behave like:

```text
Thread
  ↓
acquire lock
  ↓
modify queue
  ↓
release lock
```

A non-blocking queue instead uses atomic operations:

```text
Thread
  ↓
read state
  ↓
CAS
  ↓
success?
 ├── yes → continue
 └── no  → retry
```

This can reduce lock contention in highly concurrent workloads.

---

# 13. What Does Lock-Free Mean?

Lock-free does **not** mean:

> Every operation always completes immediately.

A thread may repeatedly fail CAS:

```text
CAS → fail
CAS → fail
CAS → success
```

The important guarantee is system-level progress:

> Some thread can continue making progress even if another thread is delayed.

This is different from a blocking algorithm where one thread holding a lock can prevent other threads from proceeding.

---

# 14. ConcurrentLinkedQueue and Ordering

`ConcurrentLinkedQueue` provides FIFO semantics.

Example:

```java
queue.offer("A");
queue.offer("B");
queue.offer("C");
```

Removal:

```text
A
B
C
```

However, when multiple producers operate concurrently, the ordering reflects the queue's concurrent insertion semantics rather than a globally timestamped ordering of when threads called `offer()`.

Do not assume:

> "Thread A called `offer()` first in wall-clock time, therefore A must always appear before Thread B."

Concurrent execution does not provide that kind of global ordering guarantee.

---

# 15. ConcurrentLinkedDeque

`ConcurrentLinkedDeque` is a thread-safe, non-blocking **double-ended queue**.

```java
ConcurrentLinkedDeque<Task> deque =
        new ConcurrentLinkedDeque<>();
```

Unlike a normal FIFO queue, elements can be added or removed from both ends.

Conceptually:

```text
HEAD                         TAIL
 ↓                             ↓
[A] ↔ [B] ↔ [C] ↔ [D]
 ↑                             ↑
addFirst()                 addLast()
removeFirst()              removeLast()
```

---

# 16. Important ConcurrentLinkedDeque Methods

Common methods include:

```java
addFirst()
addLast()

offerFirst()
offerLast()

pollFirst()
pollLast()

peekFirst()
peekLast()

removeFirst()
removeLast()
```

Example:

```java
deque.offerFirst("A");
deque.offerLast("B");

System.out.println(deque.pollFirst());
```

Output:

```text
A
```

---

# 17. Use Cases for ConcurrentLinkedDeque

Useful scenarios include:

* Work queues
* Task scheduling
* Double-ended work processing
* Work-stealing-like algorithms
* Concurrent task management
* Algorithms that need access from both ends

Conceptually:

```text
Worker
  │
  ├── take from front
  │
  └── add/remove from back
```

---

# 18. ConcurrentLinkedQueue vs ConcurrentLinkedDeque

| Feature               | `ConcurrentLinkedQueue` | `ConcurrentLinkedDeque` |
| --------------------- | ----------------------- | ----------------------- |
| Thread-safe           | Yes                     | Yes                     |
| Non-blocking          | Yes                     | Yes                     |
| FIFO queue            | Yes                     | Can support FIFO        |
| Double-ended          | No                      | Yes                     |
| Add from both ends    | No                      | Yes                     |
| Remove from both ends | No                      | Yes                     |
| Blocking              | No                      | No                      |

Mental model:

```text
Need normal FIFO?
    ↓
ConcurrentLinkedQueue

Need both ends?
    ↓
ConcurrentLinkedDeque
```

---

# 19. Concurrent Sorted Collections

Java also provides concurrent sorted data structures.

The main implementations are:

```text
ConcurrentSkipListMap
ConcurrentSkipListSet
```

They are based on the **skip-list** data structure.

---

# 20. ConcurrentSkipListMap

```java
ConcurrentSkipListMap<Integer, String> map =
        new ConcurrentSkipListMap<>();
```

It provides:

* Thread-safe map operations
* Sorted keys
* Concurrent access
* Navigable-map operations

Example:

```java
map.put(30, "Thirty");
map.put(10, "Ten");
map.put(20, "Twenty");
```

Iteration:

```text
10 → Ten
20 → Twenty
30 → Thirty
```

Unlike `ConcurrentHashMap`, the keys remain sorted.

---

# 21. Why Skip Lists?

A skip list is a probabilistic data structure that maintains multiple levels of linked lists.

Simplified:

```text
Level 3:       10 ─────────────── 40
               │                  │
Level 2:       10 ───── 25 ───── 40
               │        │         │
Level 1:       10 ─ 15 ─ 25 ─ 30 ─ 40
```

Higher levels allow the algorithm to skip over many nodes.

Conceptually:

```text
Linked List
    ↓
O(n) search

Skip List
    ↓
Expected O(log n) search
```

---

# 22. Why Use ConcurrentSkipListMap?

Use it when you need:

```text
Concurrent access
        +
Sorted keys
```

Example:

```text
Timestamp → Event
```

where you need to efficiently find:

```text
events before timestamp
events after timestamp
events within a range
```

This is something `ConcurrentHashMap` does not provide.

---

# 23. Navigable Operations

`ConcurrentSkipListMap` supports useful operations such as:

```java
firstKey()
lastKey()

lowerKey()
floorKey()

ceilingKey()
higherKey()

headMap()
tailMap()
subMap()
```

Example:

```java
Integer key =
        map.ceilingKey(25);
```

This finds the smallest key greater than or equal to `25`.

---

# 24. ConcurrentSkipListSet

`ConcurrentSkipListSet` is the set counterpart.

```java
ConcurrentSkipListSet<Integer> set =
        new ConcurrentSkipListSet<>();
```

Example:

```java
set.add(50);
set.add(10);
set.add(30);
set.add(20);
```

Iteration:

```text
10
20
30
50
```

It maintains sorted order while supporting concurrent access.

---

# 25. ConcurrentSkipListSet vs ConcurrentHashMap KeySet

Both can provide concurrent sets, but their semantics differ.

```text
ConcurrentHashMap-backed set
        ↓
Fast concurrent set
        ↓
No sorted ordering

ConcurrentSkipListSet
        ↓
Concurrent sorted set
        ↓
Navigable operations
```

Choose based on whether ordering is required.

---

# 26. ConcurrentSkipListSet Complexity

Typical expected complexity:

```text
add()       → O(log n)
remove()    → O(log n)
contains()  → O(log n)
```

This is based on the skip-list structure and expected behavior.

By comparison, hash-based collections generally provide expected constant-time lookup.

Therefore:

```text
Need fastest hash lookup?
    ↓
ConcurrentHashMap / concurrent set based on hash map

Need sorted access?
    ↓
ConcurrentSkipListMap / ConcurrentSkipListSet
```

---

# 27. Concurrent Queue vs BlockingQueue

This distinction is extremely important.

### ConcurrentLinkedQueue

```text
Non-blocking
Unbounded
FIFO
CAS-based
```

### BlockingQueue

```text
Blocking operations
Often bounded or optionally bounded
Producer-consumer oriented
Lock/condition-based implementations vary
```

Example:

```java
ConcurrentLinkedQueue<Task> queue =
        new ConcurrentLinkedQueue<>();
```

versus:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(1000);
```

---

# 28. Queue Selection Guide

Use this decision tree:

```text
Need a concurrent queue?
          │
          ├── Need blocking?
          │       │
          │       ├── Yes
          │       │    ↓
          │       │ BlockingQueue
          │       │
          │       └── No
          │            ↓
          │     ConcurrentLinkedQueue
          │
          └── Need both ends?
                  ↓
          ConcurrentLinkedDeque
```

For blocking queues:

```text
Need fixed capacity?
        ↓
ArrayBlockingQueue

Need linked queue?
        ↓
LinkedBlockingQueue

Need priority ordering?
        ↓
PriorityBlockingQueue

Need delayed availability?
        ↓
DelayQueue

Need direct handoff?
        ↓
SynchronousQueue
```

---

# 29. Set Selection Guide

```text
Need concurrent Set?
       │
       ├── Need sorted order?
       │       ↓
       │ ConcurrentSkipListSet
       │
       └── No sorted order
               ↓
       ConcurrentHashMap-backed Set
```

For example:

```java
Set<String> set =
        ConcurrentHashMap.newKeySet();
```

This is useful when you want a high-performance concurrent set without sorted ordering.

---

# 30. ConcurrentHashMap.newKeySet()

Java provides:

```java
Set<String> set =
        ConcurrentHashMap.newKeySet();
```

This creates a concurrent set backed by `ConcurrentHashMap`.

Example:

```java
Set<String> users =
        ConcurrentHashMap.newKeySet();

users.add("user-1");
users.add("user-2");
```

Multiple threads can safely access the set.

---

# 31. Concurrent Set Comparison

| Set                             | Thread-Safe | Sorted | Typical Performance |
| ------------------------------- | ----------- | ------ | ------------------- |
| `HashSet`                       | No          | No     | Expected O(1)       |
| `Collections.synchronizedSet()` | Yes         | No     | Lock-based          |
| `ConcurrentHashMap.newKeySet()` | Yes         | No     | Expected O(1)       |
| `ConcurrentSkipListSet`         | Yes         | Yes    | Expected O(log n)   |

Mental model:

```text
Need concurrency + fast lookup?
    ↓
ConcurrentHashMap.newKeySet()

Need concurrency + sorted order?
    ↓
ConcurrentSkipListSet
```

---

# 32. Weakly Consistent Iterators

Concurrent queues and sets generally avoid fail-fast iteration behavior.

For example:

```java
ConcurrentLinkedQueue<Integer> queue =
        new ConcurrentLinkedQueue<>();

for (Integer value : queue) {
    // process
}
```

Another thread can modify the queue during iteration.

The iterator is designed for concurrent use and does not generally throw `ConcurrentModificationException` merely because another thread modifies the collection.

However:

> Do not interpret this as a snapshot.

The iterator may reflect some modifications and not others.

---

# 33. `size()` Caveat

In highly concurrent collections, operations such as:

```java
queue.size();
```

can be expensive or have semantics that are not suitable for coordination logic.

For example:

```java
if (queue.size() > 0) {
    process(queue.poll());
}
```

is unnecessary and introduces a race window.

Prefer:

```java
Task task = queue.poll();

if (task != null) {
    process(task);
}
```

This performs the actual operation directly.

---

# 34. Avoid Check-Then-Act

This is a common concurrency mistake:

```java
if (!queue.isEmpty()) {
    Task task = queue.poll();
}
```

Another thread can remove the last element after `isEmpty()` but before `poll()`.

Instead:

```java
Task task = queue.poll();

if (task != null) {
    process(task);
}
```

The operation itself determines whether an element is available.

This principle applies broadly:

> Prefer atomic operations over separate check-and-act operations.

---

# 35. Example: Concurrent Work Queue

```java
ConcurrentLinkedQueue<Task> queue =
        new ConcurrentLinkedQueue<>();
```

Producer:

```java
queue.offer(task);
```

Consumer:

```java
Task task;

while ((task = queue.poll()) != null) {
    process(task);
}
```

Multiple producers and consumers can operate on the queue concurrently.

However, unlike `BlockingQueue`, consumers do not wait when the queue is empty.

---

# 36. Example: Concurrent Deduplication

Suppose multiple threads process events and you need to keep track of IDs already seen.

```java
Set<String> processedIds =
        ConcurrentHashMap.newKeySet();
```

Then:

```java
if (processedIds.add(eventId)) {
    process(event);
}
```

This pattern is powerful because `Set.add()` returns whether the element was actually inserted.

Conceptually:

```text
ID absent
   ↓
add()
   ↓
true
   ↓
process

ID already present
   ↓
add()
   ↓
false
   ↓
skip
```

This is much better than:

```java
if (!processedIds.contains(eventId)) {
    processedIds.add(eventId);
    process(event);
}
```

because the check and insertion are separate operations.

---

# 37. Example: Sorted Concurrent Events

Suppose events need to remain sorted by timestamp.

```java
ConcurrentSkipListMap<Long, Event> events =
        new ConcurrentSkipListMap<>();
```

Then:

```java
events.put(event.timestamp(), event);
```

You can efficiently find:

```java
events.firstKey();
events.lastKey();

events.headMap(timestamp);
events.tailMap(timestamp);
events.subMap(start, end);
```

This is useful when both concurrency and sorted/range access are required.

---

# 38. Important Performance Considerations

Choosing between concurrent collections should be based on workload.

Consider:

```text
Read frequency
Write frequency
Contention
Ordering requirements
Blocking requirements
Memory usage
Latency requirements
Expected collection size
```

For example:

```text
High concurrency
+
No ordering
+
Fast lookup
        ↓
ConcurrentHashMap
```

while:

```text
High concurrency
+
Sorted access
        ↓
ConcurrentSkipListMap
```

and:

```text
High concurrency
+
Non-blocking FIFO
        ↓
ConcurrentLinkedQueue
```

---

# 39. Common Mistakes

## Mistake 1 — Using `ConcurrentLinkedQueue` when consumers should wait

Bad design:

```java
while (true) {
    Task task = queue.poll();

    if (task == null) {
        Thread.sleep(100);
    }
}
```

This creates polling delays and wastes time.

Prefer:

```java
queue.take();
```

with a `BlockingQueue`.

---

## Mistake 2 — Using `BlockingQueue` when non-blocking behavior is required

If a consumer should immediately continue when no work exists:

```java
queue.poll();
```

may be more appropriate.

---

## Mistake 3 — Assuming concurrent means ordered

Concurrent collections have different ordering guarantees.

For example:

```text
ConcurrentHashMap
    → no ordering

ConcurrentSkipListMap
    → sorted ordering

ConcurrentLinkedQueue
    → FIFO queue semantics
```

---

## Mistake 4 — Check-then-act

Avoid:

```java
if (!set.contains(id)) {
    set.add(id);
}
```

Prefer:

```java
if (set.add(id)) {
    process();
}
```

when the set's atomic `add()` semantics match the requirement.

---

## Mistake 5 — Assuming weak consistency means snapshot consistency

Concurrent iteration does not mean you get an immutable view of the collection.

---

# 40. Comparison Table

| Collection                      | Thread-Safe | Blocking |     Ordering | Sorted | Typical Use                        |
| ------------------------------- | ----------: | -------: | -----------: | -----: | ---------------------------------- |
| `ConcurrentLinkedQueue`         |         Yes |       No |         FIFO |     No | Non-blocking work queue            |
| `ConcurrentLinkedDeque`         |         Yes |       No |        Deque |     No | Double-ended concurrent processing |
| `ArrayBlockingQueue`            |         Yes |      Yes |         FIFO |     No | Bounded producer-consumer          |
| `LinkedBlockingQueue`           |         Yes |      Yes |         FIFO |     No | Producer-consumer                  |
| `PriorityBlockingQueue`         |         Yes |      Yes |     Priority |     No | Priority processing                |
| `DelayQueue`                    |         Yes |      Yes |        Delay |     No | Delayed tasks                      |
| `SynchronousQueue`              |         Yes |      Yes |      Handoff |     No | Direct handoff                     |
| `ConcurrentSkipListSet`         |         Yes |       No |       Sorted |    Yes | Concurrent sorted set              |
| `ConcurrentHashMap.newKeySet()` |         Yes |       No | No guarantee |     No | Fast concurrent set                |

---

# 41. Interview Questions

## Basic

### Q1. What is `ConcurrentLinkedQueue`?

A thread-safe, non-blocking FIFO queue designed for concurrent access.

### Q2. Is `ConcurrentLinkedQueue` blocking?

No.

### Q3. What happens when `poll()` is called on an empty `ConcurrentLinkedQueue`?

It returns `null`.

### Q4. What is `ConcurrentLinkedDeque`?

A thread-safe, non-blocking double-ended queue.

### Q5. What is `ConcurrentSkipListSet`?

A thread-safe sorted set based on a skip-list data structure.

---

# 42. Intermediate Questions

### Q1. `ConcurrentLinkedQueue` vs `BlockingQueue`?

```text
ConcurrentLinkedQueue
    → non-blocking

BlockingQueue
    → supports blocking operations
```

### Q2. When would you use `ConcurrentLinkedDeque`?

When multiple threads need concurrent access to both ends of a queue.

### Q3. Why use `ConcurrentSkipListSet` instead of a concurrent hash-based set?

When sorted ordering and navigable operations are required.

### Q4. How do you create a concurrent set backed by `ConcurrentHashMap`?

```java
Set<String> set =
        ConcurrentHashMap.newKeySet();
```

### Q5. Why is this unsafe?

```java
if (!set.contains(id)) {
    set.add(id);
}
```

Because another thread can insert the same ID between the two operations.

---

# 43. Advanced Questions

### Q1. Is `ConcurrentLinkedQueue` lock-free?

Its core algorithm is designed as a non-blocking, lock-free algorithm using atomic operations such as CAS.

### Q2. What does lock-free mean?

System-wide progress is guaranteed: even if individual threads repeatedly fail an operation, some thread can continue making progress.

### Q3. How does a skip list provide efficient lookup?

Multiple linked-list levels allow searches to skip over many nodes, producing expected logarithmic-time operations.

### Q4. When should you use `ConcurrentSkipListMap` instead of `ConcurrentHashMap`?

When you need concurrent access **and sorted/navigable key operations**.

### Q5. Why shouldn't you use `size()` to coordinate concurrent queue consumers?

Because the result can become stale immediately under concurrent modification.

Instead, attempt the actual operation:

```java
Task task = queue.poll();
```

---

# 44. Deep Mental Model

Keep these four structures separate in your mind:

```text
                 Concurrent Collections
                         │
        ┌────────────────┼────────────────┐
        ↓                ↓                ↓
      Queue             Deque             Set
        │                │                │
        ↓                ↓                ↓
ConcurrentLinkedQueue  ConcurrentLinkedDeque
                                         │
                                         ↓
                              ┌─────────────────────┐
                              │                     │
                              ↓                     ↓
                 ConcurrentHashMap.newKeySet()  ConcurrentSkipListSet
                                                    │
                                                    ↓
                                               Sorted Set
```

And for queues:

```text
                     Queue
                       │
             ┌─────────┴─────────┐
             ↓                   ↓
       Non-blocking            Blocking
             │                   │
             ↓                   ↓
 ConcurrentLinkedQueue      BlockingQueue
             │
             ↓
       ConcurrentLinkedDeque
       when both ends matter
```

---

# 45. Key Takeaways

* `ConcurrentLinkedQueue` is a thread-safe, non-blocking FIFO queue.
* `ConcurrentLinkedDeque` provides non-blocking access from both ends.
* These queues use non-blocking concurrency techniques such as CAS internally.
* Lock-free does not mean every individual operation always completes immediately.
* `BlockingQueue` should be preferred when consumers/producers need to wait for availability.
* `ConcurrentHashMap.newKeySet()` provides a high-concurrency unordered set.
* `ConcurrentSkipListSet` provides a concurrent sorted set.
* `ConcurrentSkipListMap` provides a concurrent sorted map.
* Skip lists provide expected logarithmic-time operations while supporting ordered access.
* Avoid check-then-act patterns such as `contains()` followed by `add()`.
* Prefer atomic collection operations such as `set.add()` when its return value can express the required state transition.
* Do not use `size()` or `isEmpty()` as a synchronization mechanism in concurrent code.
* Concurrent iterators generally provide weakly consistent rather than snapshot semantics.
* Choose between concurrent collections based on **blocking behavior, ordering, contention, access pattern, and performance requirements**.

---

## Related Topics

```text
08-Concurrent-Collections/
├── 01-Concurrent-Collections-Overview.md
├── 02-BlockingQueue.md
├── 03-ConcurrentHashMap.md
├── 05-CopyOnWriteArrayList.md
└── 06-Synchronized-vs-Concurrent-Collections.md

04-Atomic-and-Lock-Free-Concurrency/
├── 02-Atomic-Variables.md
└── 03-CAS-and-Lock-Free-Programming.md

05-Thread-Communication/
└── 04-Producer-Consumer.md

10-Fork-Join-and-Parallelism/
└── 04-Work-Stealing.md
```

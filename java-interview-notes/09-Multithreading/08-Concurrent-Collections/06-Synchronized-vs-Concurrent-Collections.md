# Synchronized Collections vs Concurrent Collections

## 1. Introduction

Java provides multiple ways to make collections safe for concurrent access.

The two broad approaches are:

```text
Synchronized Collections
        vs
Concurrent Collections
```

Examples of synchronized collections:

```java
Collections.synchronizedList(...)
Collections.synchronizedSet(...)
Collections.synchronizedMap(...)
```

Examples of concurrent collections:

```java
ConcurrentHashMap
CopyOnWriteArrayList
ConcurrentLinkedQueue
ConcurrentLinkedDeque
BlockingQueue
ConcurrentSkipListMap
ConcurrentSkipListSet
```

Both approaches can provide thread safety, but they have fundamentally different concurrency characteristics.

The key difference is:

> **Synchronized collections generally protect a collection using a shared lock, while concurrent collections are specifically designed to allow greater concurrency using specialized algorithms and synchronization mechanisms.**

---

# 2. Why Does This Distinction Matter?

Consider:

```java
Map<String, User> users =
        new HashMap<>();
```

If multiple threads access and modify this map concurrently, it is unsafe.

One option is:

```java
Map<String, User> users =
        Collections.synchronizedMap(
                new HashMap<>()
        );
```

Another option is:

```java
ConcurrentHashMap<String, User> users =
        new ConcurrentHashMap<>();
```

Both provide thread-safe individual collection operations.

But their concurrency models are different.

Conceptually:

```text
synchronizedMap

Thread 1 ──┐
Thread 2 ──┼──> ONE shared lock ──> Map
Thread 3 ──┘
```

versus:

```text
ConcurrentHashMap

Thread 1 ──> operation
Thread 2 ──> operation
Thread 3 ──> operation

     ↓
specialized concurrent implementation
```

The second design can allow substantially more concurrency.

---

# 3. Synchronized Collections

Java provides wrappers through:

```java
java.util.Collections
```

Examples:

```java
List<String> list =
        Collections.synchronizedList(
                new ArrayList<>()
        );
```

```java
Set<String> set =
        Collections.synchronizedSet(
                new HashSet<>()
        );
```

```java
Map<String, Integer> map =
        Collections.synchronizedMap(
                new HashMap<>()
        );
```

The wrapper synchronizes collection operations.

---

# 4. How Synchronized Collections Work

Conceptually:

```text
                 synchronizedMap
                       │
                       ↓
                   HashMap
                       │
              ┌────────┴────────┐
              ↓                 ↓
           Thread 1          Thread 2
              │                 │
              ↓                 ↓
          acquire lock       wait
              │
              ↓
          map operation
              │
              ↓
         release lock
              │
              ↓
         Thread 2 proceeds
```

The synchronization is centered around the wrapper's mutex.

Therefore, multiple operations cannot simply proceed independently as though they were unrelated structures.

---

# 5. Example

```java
Map<String, Integer> map =
        Collections.synchronizedMap(
                new HashMap<>()
        );

map.put("Java", 100);
map.put("Go", 200);

Integer value = map.get("Java");
```

Individual method calls are synchronized.

However, this does not automatically make arbitrary multi-operation logic atomic.

---

# 6. Synchronized Does Not Mean Entire Application Logic Is Atomic

Consider:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Even if `map` is a synchronized collection, the two calls:

```text
containsKey()
     ↓
put()
```

are separate synchronized operations.

Another thread can execute between them.

Conceptually:

```text
Thread 1                    Thread 2
   │                           │
containsKey()                 │
   │                           │
false                         │
                               │
                         containsKey()
                               │
                              false
   │                           │
put()                          │
                               │
                         put()
```

Therefore, external synchronization may still be required when multiple operations must form one atomic transaction.

---

# 7. Concurrent Collections

Concurrent collections are specifically designed for multi-threaded access.

Examples:

```text
ConcurrentHashMap
ConcurrentLinkedQueue
ConcurrentLinkedDeque
CopyOnWriteArrayList
BlockingQueue
ConcurrentSkipListMap
ConcurrentSkipListSet
```

They don't all use the same implementation technique.

Depending on the collection, they may use combinations of:

```text
CAS
volatile operations
fine-grained synchronization
locks
conditions
copy-on-write
specialized concurrent algorithms
```

---

# 8. The Main Design Difference

The simplest mental model is:

```text
Synchronized Collection
        ↓
General collection
        +
Synchronization wrapper
```

while:

```text
Concurrent Collection
        ↓
Collection designed
specifically for concurrency
```

This distinction is more important than simply saying:

> "Both are thread-safe."

---

# 9. Performance Under Contention

Suppose 100 threads access a shared collection.

With a synchronized wrapper:

```text
100 threads
     │
     ↓
one synchronization boundary
     │
     ↓
high contention
```

With a concurrent collection:

```text
100 threads
     │
     ↓
specialized concurrent algorithm
     │
     ├── concurrent reads
     ├── fine-grained updates
     └── atomic operations
```

The actual behavior depends on the collection, but concurrent collections are generally designed to reduce unnecessary contention.

---

# 10. `synchronizedMap` vs `ConcurrentHashMap`

This is one of the most important comparisons.

### Synchronized Map

```java
Map<K, V> map =
        Collections.synchronizedMap(
                new HashMap<>()
        );
```

### Concurrent Map

```java
ConcurrentHashMap<K, V> map =
        new ConcurrentHashMap<>();
```

Comparison:

| Feature              | `synchronizedMap`                   | `ConcurrentHashMap`             |
| -------------------- | ----------------------------------- | ------------------------------- |
| Thread-safe          | Yes                                 | Yes                             |
| Underlying structure | `HashMap`                           | Specialized concurrent hash map |
| Concurrency          | Coarser                             | Higher                          |
| Read concurrency     | Synchronization wrapper             | Highly concurrent               |
| Compound operations  | Usually need external coordination  | Atomic APIs available           |
| `null` keys/values   | Depends on underlying map           | Not allowed                     |
| Iterator             | Requires synchronization discipline | Weakly consistent               |
| High contention      | Can become bottleneck               | Designed for high concurrency   |

---

# 11. `synchronizedList` vs `CopyOnWriteArrayList`

Synchronized list:

```java
List<String> list =
        Collections.synchronizedList(
                new ArrayList<>()
        );
```

Concurrent list:

```java
CopyOnWriteArrayList<String> list =
        new CopyOnWriteArrayList<>();
```

Comparison:

| Feature              | `synchronizedList`                                      | `CopyOnWriteArrayList` |
| -------------------- | ------------------------------------------------------- | ---------------------- |
| Thread-safe          | Yes                                                     | Yes                    |
| Reads                | Synchronization                                         | Snapshot/current array |
| Writes               | Lock-based                                              | Lock + array copy      |
| Iterator             | Requires synchronization for safe coordinated iteration | Snapshot iterator      |
| Read-heavy workload  | Good                                                    | Excellent              |
| Write-heavy workload | Usually better                                          | Poor                   |
| Memory overhead      | Lower                                                   | Higher                 |

The choice depends heavily on the read/write ratio.

---

# 12. `synchronizedList` vs `CopyOnWriteArrayList` Example

Suppose:

```text
Reads = 1,000,000/sec
Writes = 1/sec
```

`CopyOnWriteArrayList` may be an excellent choice.

Why?

```text
Rare write
   ↓
expensive copy
   ↓
Millions of cheap reads
```

But if:

```text
Reads = 1,000/sec
Writes = 100,000/sec
```

the copy-on-write approach becomes expensive.

A synchronized list may be more appropriate, or another data structure may be better depending on the access pattern.

---

# 13. `synchronizedCollection` and Iteration

One of the most important traps with synchronized wrappers is iteration.

Consider:

```java
List<String> list =
        Collections.synchronizedList(
                new ArrayList<>()
        );
```

This is not sufficient:

```java
for (String item : list) {
    process(item);
}
```

The iteration itself should generally be protected by synchronizing on the returned collection:

```java
synchronized (list) {
    for (String item : list) {
        process(item);
    }
}
```

Why?

Because iteration involves multiple operations:

```text
iterator()
    ↓
hasNext()
    ↓
next()
    ↓
hasNext()
    ↓
next()
```

The wrapper does not automatically hold one lock across the entire iteration.

---

# 14. Why CopyOnWriteArrayList Does Not Need the Same Iteration Lock

`CopyOnWriteArrayList` uses snapshot semantics.

Conceptually:

```text
Iterator created
       ↓
snapshot captured
       ↓
other thread modifies list
       ↓
iterator continues using snapshot
```

Therefore, readers do not need to coordinate with writers using an external lock for ordinary iteration semantics.

This is one of its biggest advantages.

---

# 15. ConcurrentHashMap Iteration

`ConcurrentHashMap` uses weakly consistent iterators.

For example:

```java
for (Map.Entry<String, Integer> entry :
        map.entrySet()) {
    // ...
}
```

Another thread can update the map during iteration.

The iterator:

* Does not normally throw `ConcurrentModificationException`
* Can continue while modifications occur
* May reflect some concurrent changes
* Does not provide a frozen snapshot

This is different from both:

```text
synchronized collection
```

and:

```text
CopyOnWriteArrayList
```

---

# 16. Fail-Fast vs Snapshot vs Weakly Consistent

This is an important interview comparison.

```text
                    Iterator Semantics
                           │
        ┌──────────────────┼──────────────────┐
        ↓                  ↓                  ↓
     Fail-Fast          Snapshot       Weakly Consistent
        │                  │                  │
     ArrayList       CopyOnWriteArrayList  ConcurrentHashMap
        │                  │                  │
        ↓                  ↓                  ↓
Possible CME        Fixed view          Concurrent changes
```

### Fail-fast

The iterator may throw:

```text
ConcurrentModificationException
```

when structural modification is detected.

### Snapshot

The iterator sees a stable snapshot.

### Weakly consistent

The iterator can proceed concurrently and may reflect some changes.

---

# 17. Synchronized Collections vs ConcurrentHashMap Internals

A synchronized wrapper conceptually looks like:

```text
Thread
  ↓
lock
  ↓
HashMap
  ↓
unlock
```

`ConcurrentHashMap` uses a more sophisticated concurrency-oriented design involving:

```text
CAS
volatile access
fine-grained synchronization
tree bins
cooperative resizing
```

The exact internals are version-specific.

For modern Java implementations, it is important to avoid outdated explanations such as:

> "ConcurrentHashMap always locks segments."

That describes the older Java 7 design, not the Java 8+ implementation.

---

# 18. Synchronized Collection vs BlockingQueue

These solve different problems.

A synchronized queue:

```java
Queue<Task> queue =
        Collections.synchronizedList(
                new LinkedList<>()
        );
```

can provide thread-safe collection access.

But it does not automatically provide:

```text
put()
take()
blocking
backpressure
producer-consumer coordination
```

A `BlockingQueue` does:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(1000);
```

and provides:

```java
queue.put(task);
queue.take();
```

Therefore:

> Thread safety alone does not provide the concurrency semantics your application may need.

---

# 19. Synchronized Collections vs Copy-on-Write

The fundamental difference is:

```text
Synchronized List

Reader
   ↓
lock
   ↓
read
   ↓
unlock
```

versus:

```text
CopyOnWriteArrayList

Reader
   ↓
read current snapshot
```

Writes:

```text
Synchronized List
    ↓
lock
    ↓
modify
    ↓
unlock
```

Copy-on-write:

```text
CopyOnWriteArrayList
    ↓
lock
    ↓
copy
    ↓
modify copy
    ↓
publish
    ↓
unlock
```

---

# 20. Why Concurrent Collections Are Usually Preferred for High Concurrency

A synchronized wrapper is a generic solution:

```text
Existing collection
       +
mutex
```

Concurrent collections are specialized solutions:

```text
ConcurrentHashMap
       ↓
concurrent hash-map algorithm

ConcurrentLinkedQueue
       ↓
non-blocking queue algorithm

CopyOnWriteArrayList
       ↓
copy-on-write algorithm

BlockingQueue
       ↓
producer-consumer coordination

ConcurrentSkipListMap
       ↓
concurrent sorted-map algorithm
```

This allows each implementation to optimize for its intended access pattern.

---

# 21. Important Principle: Thread-Safe ≠ Scalable

Two collections can both be thread-safe:

```text
synchronizedMap
ConcurrentHashMap
```

but have very different scalability under contention.

Think in terms of:

```text
Correctness
    +
Concurrency
    +
Contention
    +
Throughput
    +
Latency
```

Thread safety answers:

> "Can concurrent access happen safely?"

It does not answer:

> "How efficiently can thousands of threads access it?"

---

# 22. Coarse-Grained vs Fine-Grained Concurrency

A synchronized wrapper is generally a coarse-grained approach.

```text
                 Collection
                     │
                  ONE LOCK
                     │
       ┌─────────────┼─────────────┐
       ↓             ↓             ↓
    Thread 1      Thread 2      Thread 3
```

Only one thread can cross the synchronization boundary at a time.

Concurrent collections often use finer-grained approaches.

```text
                 Collection
                     │
        ┌────────────┼────────────┐
        ↓            ↓            ↓
     Region A      Region B     Region C
        │            │            │
     Thread 1     Thread 2     Thread 3
```

The exact model depends on the collection.

---

# 23. Atomic Compound Operations

Concurrent collections often provide operations specifically designed for concurrent state transitions.

For example:

```java
map.putIfAbsent(key, value);
```

instead of:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Similarly:

```java
set.add(value);
```

can often replace:

```java
if (!set.contains(value)) {
    set.add(value);
}
```

The general principle is:

> Prefer an atomic operation supplied by the concurrent data structure over manually composing multiple operations.

---

# 24. Choosing the Right Collection

Use this decision tree.

```text
Need a thread-safe collection?
          │
          ├── Map?
          │     │
          │     ├── High concurrency
          │     │       ↓
          │     │ ConcurrentHashMap
          │     │
          │     └── Sorted keys
          │             ↓
          │       ConcurrentSkipListMap
          │
          ├── Queue?
          │     │
          │     ├── Need blocking?
          │     │       ↓
          │     │ BlockingQueue
          │     │
          │     └── Non-blocking?
          │             ↓
          │       ConcurrentLinkedQueue
          │
          ├── List?
          │     │
          │     ├── Reads >> Writes
          │     │       ↓
          │     │ CopyOnWriteArrayList
          │     │
          │     └── General synchronized access
          │             ↓
          │       synchronizedList
          │
          └── Set?
                │
                ├── Fast unordered
                │       ↓
                │ ConcurrentHashMap.newKeySet()
                │
                └── Sorted
                        ↓
                ConcurrentSkipListSet
```

---

# 25. Comparison: Major Collection Choices

| Requirement                   | Recommended Collection           |
| ----------------------------- | -------------------------------- |
| Simple single-threaded list   | `ArrayList`                      |
| Simple synchronized list      | `Collections.synchronizedList()` |
| Read-heavy concurrent list    | `CopyOnWriteArrayList`           |
| High-concurrency map          | `ConcurrentHashMap`              |
| Concurrent sorted map         | `ConcurrentSkipListMap`          |
| Non-blocking FIFO queue       | `ConcurrentLinkedQueue`          |
| Non-blocking deque            | `ConcurrentLinkedDeque`          |
| Bounded producer-consumer     | `ArrayBlockingQueue`             |
| Linked producer-consumer      | `LinkedBlockingQueue`            |
| Priority-based queue          | `PriorityBlockingQueue`          |
| Delayed tasks                 | `DelayQueue`                     |
| Direct handoff                | `SynchronousQueue`               |
| Fast unordered concurrent set | `ConcurrentHashMap.newKeySet()`  |
| Sorted concurrent set         | `ConcurrentSkipListSet`          |

---

# 26. When Synchronized Collections Are Still Appropriate

Concurrent collections are not always automatically better.

A synchronized wrapper can be perfectly reasonable when:

* The collection is small.
* Contention is low.
* The application already uses external synchronization.
* Simplicity is more important than maximum concurrency.
* The collection is rarely accessed concurrently.
* You need behavior of a standard collection with minimal changes.

For example:

```java
List<String> configuration =
        Collections.synchronizedList(
                new ArrayList<>()
        );
```

may be perfectly sufficient for a small configuration list.

---

# 27. When Concurrent Collections Are Preferable

Use specialized concurrent collections when:

* Many threads access the collection.
* Contention is significant.
* Reads and writes happen concurrently.
* You need atomic concurrent operations.
* You need blocking producer-consumer semantics.
* You need weakly consistent iteration.
* You need non-blocking algorithms.
* You need specialized sorted concurrent structures.
* You need read-heavy copy-on-write behavior.

---

# 28. External Synchronization Is Sometimes Still Necessary

Even a concurrent collection cannot automatically make a complex business operation atomic.

Example:

```java
if (inventory.containsKey(productId)) {
    int stock = inventory.get(productId);
    inventory.put(productId, stock - quantity);
}
```

Even if:

```java
ConcurrentHashMap<ProductId, Integer>
```

is used, the overall operation is not necessarily atomic.

Prefer an atomic map operation where possible:

```java
inventory.computeIfPresent(
    productId,
    (id, stock) -> stock - quantity
);
```

But even that may not fully model a business transaction if multiple independent data structures or external systems must be updated together.

This is an important boundary:

```text
Collection-level atomicity
        ≠
Business-level transaction atomicity
```

---

# 29. Concurrent Collections Do Not Replace Transactions

Suppose a payment operation needs:

```text
Account A balance
        ↓
Account B balance
        ↓
Transaction record
        ↓
Audit event
```

Putting the account balances in:

```java
ConcurrentHashMap
```

does not make the entire operation transactional.

Concurrent collections solve:

```text
shared-memory concurrency
```

They do not automatically solve:

```text
multi-object transactions
database transactions
distributed transactions
failure recovery
```

This distinction becomes especially important in backend system design.

---

# 30. Performance Dimensions

When comparing synchronized and concurrent collections, evaluate:

```text
                    Performance
                        │
        ┌───────────────┼───────────────┐
        ↓               ↓               ↓
     Throughput       Latency        Contention
        │               │               │
        └───────────────┼───────────────┘
                        ↓
                   Scalability
```

Also consider:

* CPU overhead
* Memory allocation
* Garbage collection
* Lock contention
* CAS retries
* Cache locality
* Queue growth
* Backpressure
* Read/write ratio

---

# 31. A Practical Example

Suppose you are building a backend service.

Requirements:

```text
10,000 requests/sec
90% reads
10% writes
Shared user cache
Multiple worker threads
```

A good candidate:

```java
ConcurrentHashMap<UserId, User>
```

Why?

```text
Concurrent access
+
High read frequency
+
Fast key lookup
+
Atomic map operations
```

---

# 32. Another Example

Suppose you have:

```text
Event listeners:
100 reads/sec
1 registration/month
```

A good candidate:

```java
CopyOnWriteArrayList<Listener>
```

Because:

```text
Writes are extremely rare
Reads are frequent
```

---

# 33. Another Example

Suppose you have:

```text
10 producer threads
20 consumer threads
Queue capacity = 1000
```

A good candidate:

```java
BlockingQueue<Task> queue =
        new ArrayBlockingQueue<>(1000);
```

Why?

```text
Thread safety
+
Blocking
+
Bounded capacity
+
Backpressure
```

---

# 34. Another Example

Suppose you need:

```text
Concurrent
+
Sorted
+
Range queries
```

A good candidate:

```java
ConcurrentSkipListMap
```

rather than:

```java
ConcurrentHashMap
```

because ordering is part of the requirement.

---

# 35. Common Interview Traps

### Trap 1

> "Synchronized collections and concurrent collections are both thread-safe, so they are equivalent."

False.

They have very different concurrency and performance characteristics.

---

### Trap 2

> "`ConcurrentHashMap` uses one lock."

Incorrect for modern Java implementations.

Its design uses more sophisticated techniques and is not equivalent to putting one global lock around a `HashMap`.

---

### Trap 3

> "`CopyOnWriteArrayList` is always faster."

False.

It is optimized for read-heavy workloads.

---

### Trap 4

> "Concurrent collection means every operation is atomic."

False.

Individual operations may be atomic, but arbitrary sequences may not be.

---

### Trap 5

> "`ConcurrentHashMap` makes values thread-safe."

False.

Only the map's own operations are protected.

---

### Trap 6

> "Weakly consistent iterator means snapshot."

False.

Snapshot semantics and weak consistency are different.

---

### Trap 7

> "BlockingQueue is just a synchronized queue."

Too simplistic.

It provides specialized producer-consumer semantics including blocking and timed operations.

---

# 36. Interview Comparison Matrix

| Concept           | Synchronized Collection | `ConcurrentHashMap`        | `CopyOnWriteArrayList`   | `ConcurrentLinkedQueue` | `BlockingQueue`                  |
| ----------------- | ----------------------- | -------------------------- | ------------------------ | ----------------------- | -------------------------------- |
| Thread-safe       | Yes                     | Yes                        | Yes                      | Yes                     | Yes                              |
| Blocking          | No                      | No                         | No                       | No                      | Yes                              |
| Main strategy     | Synchronization wrapper | Specialized concurrent map | Copy-on-write            | Non-blocking            | Blocking coordination            |
| Read-heavy        | Good                    | Excellent                  | Excellent                | Good                    | Good                             |
| Write-heavy       | Often reasonable        | Good                       | Poor                     | Good                    | Good                             |
| Snapshot iterator | No                      | No                         | Yes                      | No                      | Depends                          |
| Sorted            | Depends                 | No                         | List order               | FIFO                    | Depends                          |
| Backpressure      | No                      | No                         | No                       | No                      | Yes with bounded implementations |
| Atomic APIs       | Limited                 | Rich                       | Some specialized methods | Queue operations        | Queue operations                 |

---

# 37. Mental Model

Remember the entire topic using this hierarchy:

```text
                    Thread-Safe Collections
                            │
             ┌──────────────┴──────────────┐
             ↓                             ↓
      Synchronized                     Concurrent
       Collections                    Collections
             │                             │
             ↓                             ↓
      Wrapper + Lock             Specialized Algorithms
             │                             │
             │                ┌────────────┼────────────┐
             │                ↓            ↓            ↓
             │             Concurrent   Copy-On-     Blocking
             │             HashMap       Write       Queue
             │                │            │            │
             │                ↓            ↓            ↓
             │              CAS +       Copy +       Lock +
             │             volatile     snapshot     condition
             │
             ↓
      Simple + General
      Coarse-grained
      Synchronization
```

---

# 38. Decision Rule

A useful practical rule:

```text
Need thread safety only
+
Low contention
        ↓
Synchronized collection may be enough
```

```text
Need high concurrent map access
        ↓
ConcurrentHashMap
```

```text
Reads >> Writes
        ↓
CopyOnWriteArrayList
```

```text
Non-blocking concurrent queue
        ↓
ConcurrentLinkedQueue
```

```text
Producer-consumer + waiting
        ↓
BlockingQueue
```

```text
Concurrent + sorted
        ↓
ConcurrentSkipListMap / Set
```

---

# 39. Key Takeaways

* `Collections.synchronizedXxx()` creates thread-safe wrappers around ordinary collections.
* Synchronized collections generally rely on a shared synchronization boundary.
* Concurrent collections are specifically designed for concurrent workloads.
* Thread-safe does not mean scalable.
* `ConcurrentHashMap` is designed for high-concurrency map access.
* `CopyOnWriteArrayList` is optimized for read-heavy workloads.
* `ConcurrentLinkedQueue` provides non-blocking concurrent FIFO operations.
* `BlockingQueue` provides producer-consumer coordination and blocking operations.
* `ConcurrentSkipListMap` and `ConcurrentSkipListSet` provide sorted concurrent collections.
* Synchronized collection iteration generally requires external synchronization across the iteration.
* `CopyOnWriteArrayList` provides snapshot-style iterators.
* Concurrent collection iterators such as those of `ConcurrentHashMap` are generally weakly consistent.
* Concurrent collections provide atomic operations, but arbitrary sequences of operations are not automatically atomic.
* Concurrent collections do not make contained objects thread-safe.
* Concurrent collections do not replace database transactions or distributed transactions.
* The right choice depends on **contention, read/write ratio, ordering, blocking requirements, memory usage, latency, and throughput**.

---

## Related Topics

```text
08-Concurrent-Collections/
├── 01-Concurrent-Collections-Overview.md
├── 02-BlockingQueue.md
├── 03-ConcurrentHashMap.md
├── 04-Concurrent-Queues-and-Sets.md
├── 05-CopyOnWriteArrayList.md
└── 06-Synchronized-vs-Concurrent-Collections.md

03-Synchronization-and-Locks/
├── 01-synchronized-and-Monitors.md
├── 02-Intrinsic-Locks-and-Reentrancy.md
├── 03-ReentrantLock.md
└── 04-ReadWriteLock-and-ReentrantReadWriteLock.md

04-Atomic-and-Lock-Free-Concurrency/
├── 02-Atomic-Variables.md
├── 03-CAS-and-Lock-Free-Programming.md
└── 04-LongAdder-and-LongAccumulator.md

11-Java-Memory-Model/
├── 01-Java-Memory-Model.md
├── 02-Happens-Before.md
└── 03-Memory-Visibility-and-Reordering.md
```

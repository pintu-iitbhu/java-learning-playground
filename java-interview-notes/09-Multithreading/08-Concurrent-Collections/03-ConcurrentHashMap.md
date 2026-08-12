# ConcurrentHashMap

## 1. Introduction

`ConcurrentHashMap` is a thread-safe implementation of the `Map` interface designed for **high-concurrency access**.

It belongs to:

```java
java.util.concurrent.ConcurrentHashMap
```

and is one of the most important classes in Java's concurrency toolkit.

```java
Map<String, Integer> map =
        new ConcurrentHashMap<>();
```

It is designed to allow multiple threads to read and update the map concurrently without requiring a single global lock around the entire data structure.

A simplified mental model is:

```text
                    ConcurrentHashMap
                           │
            ┌──────────────┼──────────────┐
            ↓              ↓              ↓
        Thread 1        Thread 2        Thread 3
            │              │              │
            ↓              ↓              ↓
         Bucket A       Bucket B       Bucket C
```

The actual implementation is more sophisticated and depends on the Java version, but the key design goal is:

> **High concurrency with thread-safe map operations and minimal unnecessary contention.**

---

# 2. Why Do We Need ConcurrentHashMap?

Consider a normal `HashMap`:

```java
Map<String, Integer> map =
        new HashMap<>();
```

It is not designed for concurrent structural modification.

If multiple threads execute:

```java
map.put(key, value);
```

concurrently, the application can experience race conditions and unsafe behavior.

A simple solution is:

```java
Map<String, Integer> map =
        Collections.synchronizedMap(new HashMap<>());
```

This provides synchronized access, but effectively introduces a shared synchronization boundary around map operations.

For highly concurrent workloads, this can create unnecessary contention.

`ConcurrentHashMap` is designed specifically for this type of workload.

---

# 3. Basic Usage

```java
ConcurrentHashMap<String, Integer> map =
        new ConcurrentHashMap<>();

map.put("Java", 10);
map.put("Go", 20);

System.out.println(map.get("Java"));
```

Multiple threads can safely access it:

```java
Runnable task = () -> {
    map.put(
        Thread.currentThread().getName(),
        1
    );
};
```

No external synchronization is required merely to make individual map operations thread-safe.

---

# 4. Important Characteristics

`ConcurrentHashMap` provides:

* Thread-safe access
* High concurrency
* Atomic individual map operations
* Non-blocking reads in common cases
* Concurrent updates
* Weakly consistent iterators
* No `null` keys
* No `null` values
* Atomic compound operations such as `putIfAbsent()` and `compute()`

It does **not** provide:

* A globally locked map
* Snapshot-style iteration
* Atomicity for arbitrary sequences of operations
* `null` keys or values

---

# 5. Why Does ConcurrentHashMap Not Allow `null`?

Unlike `HashMap`:

```java
HashMap<String, Integer> map =
        new HashMap<>();

map.put(null, 100);
map.put("Java", null);
```

`ConcurrentHashMap` does not permit:

```java
map.put(null, value);
map.put(key, null);
```

Both are invalid.

Why?

One important reason is that `null` is used to represent the absence of a value in operations such as:

```java
map.get(key)
```

For a concurrent map, distinguishing between:

```text
key does not exist
```

and:

```text
key exists with value null
```

would complicate the semantics of concurrent operations.

For example:

```java
V value = map.get(key);
```

can safely use:

```text
null → key is absent
```

without ambiguity.

---

# 6. Core Operations

The most important operations are:

```java
put()
get()
remove()

putIfAbsent()
replace()
replaceAll()

compute()
computeIfAbsent()
computeIfPresent()

merge()
```

These operations have different concurrency semantics.

---

# 7. `put()`

```java
map.put("Java", 100);
```

Associates the key with the given value.

If the key already exists:

```text
old value
    ↓
replaced
    ↓
new value
```

The operation is thread-safe.

---

# 8. `get()`

```java
Integer value = map.get("Java");
```

Returns the value associated with the key.

If the key does not exist:

```java
null
```

Concurrent reads can happen without requiring a global lock around the map.

This is one of the major advantages of `ConcurrentHashMap`.

---

# 9. `remove()`

```java
map.remove("Java");
```

Removes the mapping for the specified key.

It is thread-safe as an individual operation.

---

# 10. `putIfAbsent()`

This is one of the most important methods for concurrent programming.

Consider:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

This looks reasonable but is **not atomic**.

Two threads can execute:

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

Both threads observe that the key is absent.

Instead:

```java
map.putIfAbsent(key, value);
```

performs the check-and-insert atomically.

Conceptually:

```text
if absent
    ↓
insert
```

as one concurrent map operation.

---

# 11. `computeIfAbsent()`

Another extremely important operation:

```java
map.computeIfAbsent(
    key,
    k -> createValue(k)
);
```

It means:

> If the key is absent, compute the value and associate it with the key.

Example:

```java
ConcurrentHashMap<String, List<String>> map =
        new ConcurrentHashMap<>();

map.computeIfAbsent(
    "Java",
    k -> new ArrayList<>()
).add("Concurrency");
```

This is commonly used for grouping and caching.

Instead of:

```java
if (!map.containsKey(key)) {
    map.put(key, new ArrayList<>());
}

map.get(key).add(value);
```

you can use:

```java
map.computeIfAbsent(
    key,
    k -> new ArrayList<>()
).add(value);
```

However, an important subtlety is that the **concurrent map operation** is atomic; that does not automatically make arbitrary mutation of the returned value thread-safe.

For example:

```java
ConcurrentHashMap<String, List<String>> map;
```

does not make:

```java
ArrayList<String>
```

thread-safe.

---

# 12. `computeIfPresent()`

```java
map.computeIfPresent(
    key,
    (k, v) -> v + 1
);
```

The computation occurs only when the key is already present.

Conceptually:

```text
key exists?
    │
    ├── no  → nothing
    │
    └── yes
          ↓
      compute new value
```

---

# 13. `compute()`

```java
map.compute(
    key,
    (k, v) -> v == null ? 1 : v + 1
);
```

The remapping function is invoked to compute a new value.

This can be useful when the computation depends on the previous value.

---

# 14. `merge()`

`merge()` is particularly useful for counters.

Instead of:

```java
Integer current = map.get(key);

if (current == null) {
    map.put(key, 1);
} else {
    map.put(key, current + 1);
}
```

use:

```java
map.merge(
    key,
    1,
    Integer::sum
);
```

Conceptually:

```text
key absent
    ↓
value = 1

key exists
    ↓
oldValue + 1
```

The map performs the operation atomically according to its concurrent semantics.

---

# 15. Compound Operations

This distinction is critical.

A concurrent collection guarantees safety for its supported operations, but this:

```java
if (map.get(key) == null) {
    map.put(key, value);
}
```

is not equivalent to:

```java
map.putIfAbsent(key, value);
```

The first is a sequence of operations:

```text
get()
  ↓
decision
  ↓
put()
```

Another thread can intervene between them.

The second is a dedicated atomic map operation.

Therefore:

> Prefer the atomic compound operations provided by `ConcurrentHashMap` when expressing concurrent state transitions.

---

# 16. Internal Structure

Understanding the internal structure is important for SDE2/SDE3 interviews.

At a high level:

```text
ConcurrentHashMap
        │
        ↓
    table[]
        │
   ┌────┼────┐
   ↓    ↓    ↓
Bucket Bucket Bucket
```

Each bucket can contain:

```text
Node
  ↓
Node
  ↓
Node
```

When collisions become sufficiently high, a bucket can be transformed into a tree structure.

Conceptually:

```text
Bucket
  │
  ├── linked nodes
  │
  └── tree bin when appropriate
```

The implementation details differ across Java versions, so when discussing internals, always specify the Java version being discussed.

---

# 17. Java 7 vs Java 8+

One of the most common interview questions is:

> How did `ConcurrentHashMap` change between Java 7 and Java 8?

### Java 7

The implementation used **segments**.

Conceptually:

```text
ConcurrentHashMap
       │
 ┌─────┼─────┐
 ↓     ↓     ↓
Segment Segment Segment
 │       │      │
 ↓       ↓      ↓
Buckets Buckets Buckets
```

Each segment acted as a smaller independently locked region.

This reduced contention compared with one global lock.

---

### Java 8+

Java 8 removed the segment-based architecture.

The implementation uses techniques including:

```text
CAS
+
volatile operations
+
synchronized on individual bins when needed
+
tree bins
```

Conceptually:

```text
ConcurrentHashMap
       │
       ↓
    table[]
       │
       ├── CAS / volatile access
       │
       └── synchronized bin operations
```

This allows much finer-grained concurrency.

---

# 18. Why CAS Is Important

CAS means:

```text
Compare-And-Swap
```

Conceptually:

```text
expected value
      ↓
compare
      ↓
if unchanged
      ↓
update atomically
```

For example:

```text
Current = null

Thread 1:
CAS(null → Node A)
      ↓
success

Thread 2:
CAS(null → Node B)
      ↓
failure
```

Thread 2 can then retry or follow the appropriate algorithmic path.

This reduces the need for traditional locking for some operations.

---

# 19. Volatile and Visibility

ConcurrentHashMap also relies on Java Memory Model guarantees.

Conceptually:

```text
Thread 1
   │
   │ update
   ↓
ConcurrentHashMap
   │
   │ visibility guarantees
   ↓
Thread 2
   │
   │ read
   ↓
observes appropriate state
```

The implementation uses volatile fields and synchronization where required to ensure correct visibility and ordering.

---

# 20. Why Reads Are Highly Concurrent

A major design goal is efficient concurrent reads.

Conceptually:

```text
Thread 1 ──> get(A)
Thread 2 ──> get(B)
Thread 3 ──> get(C)
Thread 4 ──> get(D)
```

These reads do not require one global map lock.

This is especially beneficial for workloads such as:

```text
90% reads
10% writes
```

or:

```text
99% reads
1% writes
```

where many threads need to access shared map state.

---

# 21. Collision Handling

Hash collisions can result in multiple keys mapping to the same bucket.

Conceptually:

```text
hash(key1) ─┐
hash(key2) ─┼──> Bucket 5
hash(key3) ─┘
```

The bucket may initially use a linked-node structure:

```text
Bucket 5
   │
   ↓
Node1 → Node2 → Node3
```

When the number of nodes becomes sufficiently large and table conditions allow it, Java can transform the bin into a tree structure.

Conceptually:

```text
          Root
         /    \
      Node    Node
      /  \
   Node  Node
```

This helps reduce lookup cost in heavily-collided bins.

---

# 22. Tree Bins

The tree structure is based on a balanced tree implementation.

The goal is to improve lookup behavior when many keys collide into the same bucket.

Conceptually:

```text
Linked List
    ↓
O(n) traversal

Tree Bin
    ↓
approximately O(log n)
```

The actual implementation has additional conditions and details, so this should not be reduced to simply:

> "Every bucket becomes a tree after N elements."

The conversion depends on thresholds and table capacity conditions.

---

# 23. Resizing

Like `HashMap`, `ConcurrentHashMap` can resize when the table becomes sufficiently populated.

However, resizing must be coordinated among multiple threads.

Conceptually:

```text
Old table
    ↓
Resize required
    ↓
Multiple threads may help
    ↓
Transfer buckets
    ↓
New table
```

This is an important difference from a simple single-threaded map implementation.

Java's implementation is designed so that concurrent operations can continue while resizing work is coordinated.

---

# 24. Concurrency During Resize

One important internal concept is **cooperative resizing**.

A thread detecting that resizing is underway may participate in transferring entries.

Conceptually:

```text
Thread 1 ──┐
Thread 2 ──┼──> help transfer buckets
Thread 3 ──┘
```

This distributes resize work rather than forcing one thread to perform the entire transfer alone.

The exact implementation details are version-specific.

---

# 25. `size()` and Concurrent Updates

When updates occur concurrently, some aggregate operations have different semantics from simple reads.

For example:

```java
map.size();
```

returns a value representing the map's state at some point during concurrent activity, but it should not be interpreted as a globally synchronized snapshot of all concurrent operations.

If the application requires a coordinated global state transition based on the size, additional synchronization or a different design may be necessary.

---

# 26. Weakly Consistent Iterators

Consider:

```java
for (String key : map.keySet()) {
    // process
}
```

while another thread modifies the map.

`ConcurrentHashMap` iterators are **weakly consistent**.

They:

* Do not normally throw `ConcurrentModificationException`
* Can proceed while updates occur
* Reflect some state of the map during traversal
* Do not provide a frozen snapshot

Conceptually:

```text
Thread 1
   ↓
iterate ────────────────>
          sees some map state

Thread 2
   ↓
modify ────────────────>
```

The exact visibility of concurrent modifications should not be assumed beyond the iterator's documented guarantees.

---

# 27. Bulk Operations

`ConcurrentHashMap` also provides bulk operations such as:

```java
forEach()
search()
reduce()
```

and parallelism-aware variants.

For example:

```java
map.forEach(
    4,
    (key, value) ->
        System.out.println(key + "=" + value)
);
```

The first argument can act as a parallelism threshold.

These operations are useful when processing large concurrent maps.

However:

> Parallel bulk operations are not automatically faster for small collections.

There is overhead associated with parallel execution.

---

# 28. ConcurrentHashMap and Atomic Counters

A common mistake is:

```java
ConcurrentHashMap<String, Integer> counts;
```

followed by repeated updates like:

```java
counts.merge(
    key,
    1,
    Integer::sum
);
```

This is correct for many use cases, but if extremely high-frequency counting is required, alternatives such as:

```java
LongAdder
```

may scale better under heavy contention.

For example:

```java
ConcurrentHashMap<String, LongAdder> counters =
        new ConcurrentHashMap<>();

counters
    .computeIfAbsent(
        key,
        k -> new LongAdder()
    )
    .increment();
```

This combines:

```text
ConcurrentHashMap
+
LongAdder
```

for highly concurrent counters.

---

# 29. ConcurrentHashMap Does Not Make Values Thread-Safe

This is a very important interview trap.

Consider:

```java
ConcurrentHashMap<String, ArrayList<Integer>> map;
```

The map itself is thread-safe.

But:

```java
ArrayList<Integer>
```

is not.

Two threads doing:

```java
map.get(key).add(value);
```

may concurrently modify the same `ArrayList`.

Therefore:

```text
ConcurrentHashMap
        ↓
protects map operations

NOT

objects stored inside the map
```

The thread safety of the value is a separate concern.

---

# 30. Example: Thread-Safe Cache

A common use case is a concurrent cache.

```java
ConcurrentHashMap<String, User> cache =
        new ConcurrentHashMap<>();
```

Read:

```java
User user = cache.get(userId);
```

Insert if absent:

```java
cache.putIfAbsent(userId, user);
```

Or compute lazily:

```java
User user =
        cache.computeIfAbsent(
            userId,
            id -> loadUser(id)
        );
```

This is a common production pattern.

However, cache-specific concerns such as:

* TTL
* eviction
* maximum size
* cache stampede
* stale values
* refresh

require additional design.

`ConcurrentHashMap` by itself is not a complete cache implementation.

---

# 31. Example: Frequency Counter

```java
ConcurrentHashMap<String, Long> counts =
        new ConcurrentHashMap<>();
```

Using `merge()`:

```java
counts.merge(
    word,
    1L,
    Long::sum
);
```

Multiple threads can safely update the same key.

For high contention:

```java
ConcurrentHashMap<String, LongAdder> counts =
        new ConcurrentHashMap<>();

counts
    .computeIfAbsent(
        word,
        k -> new LongAdder()
    )
    .increment();
```

---

# 32. Example: Grouping Values

Suppose multiple threads are processing events:

```text
Java → event1
Java → event2
Go   → event3
Java → event4
```

You can use:

```java
ConcurrentHashMap<String, List<Event>> events =
        new ConcurrentHashMap<>();
```

and:

```java
events.computeIfAbsent(
    type,
    k -> new ArrayList<>()
).add(event);
```

But remember:

```text
ConcurrentHashMap
        ↓
thread-safe map

ArrayList
        ↓
NOT thread-safe
```

If multiple threads may modify the same list concurrently, use an appropriate concurrent collection or synchronize the value-level operation.

For example:

```java
ConcurrentHashMap<String, List<Event>> events =
        new ConcurrentHashMap<>();

events.computeIfAbsent(
    type,
    k -> new CopyOnWriteArrayList<>()
).add(event);
```

Whether this is appropriate depends on the read/write workload.

---

# 33. `ConcurrentHashMap` vs `HashMap`

| Feature                    | `HashMap`                                 | `ConcurrentHashMap`     |
| -------------------------- | ----------------------------------------- | ----------------------- |
| Thread-safe                | No                                        | Yes                     |
| Concurrent reads           | Not safely for concurrent mutation        | Yes                     |
| Concurrent updates         | No                                        | Yes                     |
| Allows `null` key          | Yes                                       | No                      |
| Allows `null` value        | Yes                                       | No                      |
| Compound atomic operations | Limited                                   | Yes                     |
| Iterator                   | Fail-fast behavior                        | Weakly consistent       |
| Intended use               | Single-threaded / externally synchronized | Concurrent applications |

---

# 34. `ConcurrentHashMap` vs `synchronizedMap`

```java
Map<K,V> map =
    Collections.synchronizedMap(
        new HashMap<>()
    );
```

versus:

```java
ConcurrentHashMap<K,V> map =
    new ConcurrentHashMap<>();
```

| Feature             | `synchronizedMap`             | `ConcurrentHashMap`        |
| ------------------- | ----------------------------- | -------------------------- |
| Thread-safe         | Yes                           | Yes                        |
| Concurrency         | Coarser-grained               | Higher concurrency         |
| Read concurrency    | More restricted               | Highly concurrent          |
| Compound operations | Need external coordination    | Atomic APIs available      |
| Nulls               | Depends on underlying map     | Not allowed                |
| Iterator semantics  | Requires care/synchronization | Weakly consistent          |
| Typical use         | Simple synchronization        | High-concurrency workloads |

---

# 35. `ConcurrentHashMap` vs `Hashtable`

`Hashtable` is an older synchronized map implementation.

```java
Hashtable<K,V>
```

is generally considered legacy compared with modern concurrent collections.

Conceptually:

```text
Hashtable
    ↓
legacy synchronized map

ConcurrentHashMap
    ↓
modern concurrent map
    ↓
better concurrency model
```

For modern concurrent applications, `ConcurrentHashMap` is generally the preferred choice when its semantics fit the problem.

---

# 36. Common Mistakes

## Mistake 1 — `containsKey()` + `put()`

Bad:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Better:

```java
map.putIfAbsent(key, value);
```

---

## Mistake 2 — Assuming compound operations are automatically safe

Bad:

```java
if (map.get(key) != null) {
    map.remove(key);
}
```

The state can change between the two operations.

Prefer an atomic conditional operation when the requirement demands it.

---

## Mistake 3 — Assuming values are thread-safe

```java
ConcurrentHashMap<K, ArrayList<V>>
```

does not make `ArrayList` thread-safe.

---

## Mistake 4 — Assuming iteration is a snapshot

`ConcurrentHashMap` iterators are weakly consistent, not immutable snapshots.

---

## Mistake 5 — Assuming `ConcurrentHashMap` eliminates all contention

ConcurrentHashMap reduces unnecessary contention, but highly contended updates to the same key or bucket can still create contention.

---

## Mistake 6 — Using `ConcurrentHashMap` for every problem

A concurrent map is appropriate when you need concurrent map semantics.

It is not automatically the best solution for:

```text
simple local state
ordered data
blocking queues
high-frequency counters
read-only configuration
```

Choose the data structure based on the workload.

---

# 37. Interview Perspective

## Basic Questions

### Q1. What is ConcurrentHashMap?

A thread-safe, high-concurrency implementation of `Map` designed for concurrent access.

### Q2. Why is it preferred over HashMap for concurrent access?

Because `HashMap` does not provide safe concurrent mutation, while `ConcurrentHashMap` is specifically designed for concurrent reads and updates.

### Q3. Can ConcurrentHashMap contain null?

No.

Neither keys nor values may be `null`.

### Q4. Is ConcurrentHashMap fully lock-free?

No.

It uses a combination of techniques including CAS, volatile operations, and synchronized sections where appropriate.

---

# 38. Intermediate Interview Questions

### Q1. `ConcurrentHashMap` vs `synchronizedMap`?

`ConcurrentHashMap` is designed for higher concurrency and provides atomic compound operations.

### Q2. Why is this unsafe?

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Because another thread can modify the map between the two operations.

### Q3. What should you use instead?

```java
map.putIfAbsent(key, value);
```

### Q4. What is weakly consistent iteration?

Iteration that can proceed while concurrent modifications happen without requiring a globally synchronized snapshot.

### Q5. Why does ConcurrentHashMap reject null?

Because `null` is used to represent absence in retrieval semantics, and allowing null would make concurrent absence/value semantics ambiguous.

---

# 39. Advanced Interview Questions

### Q1. How does ConcurrentHashMap work internally in Java 8+?

At a high level it uses:

```text
CAS
+
volatile reads/writes
+
synchronized bin-level operations
+
linked nodes
+
tree bins
+
cooperative resizing
```

rather than Java 7's segment-based locking architecture.

---

### Q2. What changed from Java 7 to Java 8?

```text
Java 7
    ↓
Segments
    ↓
Segment-level locking

Java 8+
    ↓
CAS + volatile + synchronized bins
    ↓
Finer-grained concurrency
```

---

### Q3. Why are reads highly concurrent?

The implementation is designed so that ordinary reads can proceed without acquiring a single global lock.

---

### Q4. What is a tree bin?

A heavily collided bucket can be transformed into a balanced tree structure to improve lookup behavior.

---

### Q5. How does resizing work?

The map can coordinate multiple threads to help transfer entries from the old table to the new table.

---

### Q6. Is `computeIfAbsent()` atomic?

The map provides atomic semantics for establishing the mapping associated with the key according to the method's contract.

However, the value returned by the mapping function must still be designed appropriately for concurrent use.

---

# 40. Deep Internal Mental Model

For interview-level understanding, remember:

```text
                 ConcurrentHashMap
                         │
                         ↓
                      table[]
                         │
          ┌──────────────┼──────────────┐
          ↓              ↓              ↓
       Bucket 0       Bucket 1       Bucket 2
          │              │              │
          ↓              ↓              ↓
       Node chain     Node chain      Tree bin
          │
          ↓
      Concurrent access
          │
     ┌────┼─────────┐
     ↓    ↓         ↓
    CAS volatile synchronized
     │    │         │
     └────┼─────────┘
          ↓
     Thread safety
          │
          ↓
     High concurrency
```

And for compound operations:

```text
get() + put()
     ↓
NOT necessarily atomic

putIfAbsent()
     ↓
atomic map operation
```

This distinction is one of the most important concepts to retain.

---

# 41. Key Takeaways

* `ConcurrentHashMap` is the primary high-concurrency map implementation in Java.
* It is designed for concurrent reads and updates.
* It does not allow `null` keys or values.
* Individual map operations are thread-safe.
* Arbitrary sequences of operations are not automatically atomic.
* Use `putIfAbsent()`, `computeIfAbsent()`, `compute()`, and `merge()` for common atomic compound operations.
* Java 7 used segment-based architecture.
* Java 8+ uses a more fine-grained combination of CAS, volatile operations, and synchronized bin operations.
* Heavy hash collisions can result in tree bins.
* Resizing can be performed cooperatively by multiple threads.
* Iterators are weakly consistent.
* `ConcurrentHashMap` does not make objects stored as values thread-safe.
* It provides useful Java Memory Model visibility guarantees.
* `ConcurrentHashMap` is excellent for concurrent caches, counters, registries, indexes, and shared lookup structures.
* For high-contention counters, combining `ConcurrentHashMap` with `LongAdder` can be more scalable than repeatedly updating `AtomicLong` values.
* The correct choice depends on the workload, not merely on whether the application is multi-threaded.

---

## Related Topics

```text
04-Atomic-and-Lock-Free-Concurrency/
├── 02-Atomic-Variables.md
├── 03-CAS-and-Lock-Free-Programming.md
└── 04-LongAdder-and-LongAccumulator.md

08-Concurrent-Collections/
├── 01-Concurrent-Collections-Overview.md
├── 02-BlockingQueue.md
├── 04-Concurrent-Queues-and-Sets.md
└── 06-Synchronized-vs-Concurrent-Collections.md

11-Java-Memory-Model/
├── 01-Java-Memory-Model.md
├── 02-Happens-Before.md
└── 03-Memory-Visibility-and-Reordering.md

18-Real-World-Concurrency/
├── 02-Thread-Safe-Cache.md
└── 01-Concurrent-Counter.md
```

# LongAdder and LongAccumulator

## 1. Overview

`LongAdder` and `LongAccumulator` are classes from:

```java
java.util.concurrent.atomic
```

They are designed for **high-concurrency scenarios where many threads frequently update a shared numeric value**.

The primary reason they exist is **contention reduction**.

The basic progression is:

```text
AtomicLong
    ↓
One shared value
    ↓
Many threads compete
    ↓
CAS contention
    ↓
Reduced scalability
```

`LongAdder` takes a different approach:

```text
Many threads
     ↓
Multiple internal cells
     ↓
Updates distributed across cells
     ↓
Reduced contention
     ↓
sum() when the value is needed
```

`LongAccumulator` generalizes this idea by allowing a custom associative accumulation function.

---

# 2. Why `LongAdder` Exists

Consider:

```java
AtomicLong counter = new AtomicLong();
```

Multiple threads execute:

```java
counter.incrementAndGet();
```

The operation is atomic, but all threads are updating the **same logical value**.

Conceptually:

```text
Thread A ─┐
Thread B ─┤
Thread C ─┼──→ AtomicLong
Thread D ─┤
Thread E ─┘
```

Under high contention:

```text
Many threads
     ↓
same memory location
     ↓
CAS contention
     ↓
CAS failures / retries
     ↓
cache-coherence traffic
     ↓
reduced throughput
```

`LongAdder` addresses this by spreading updates across multiple internal cells.

---

# 3. Basic `LongAdder` Example

```java
import java.util.concurrent.atomic.LongAdder;

public class RequestCounter {

    private final LongAdder counter = new LongAdder();

    public void recordRequest() {
        counter.increment();
    }

    public long getRequestCount() {
        return counter.sum();
    }
}
```

Multiple threads can call:

```java
counter.increment();
```

and the current accumulated value can be obtained with:

```java
counter.sum();
```

---

# 4. LongAdder Mental Model

Think of `AtomicLong` as:

```text
                 AtomicLong
                     │
                     ↓
                [ value ]
                ↑ ↑ ↑ ↑ ↑
                │ │ │ │ │
              threads
```

All threads compete for one shared location.

`LongAdder` conceptually behaves more like:

```text
                 LongAdder
                     │
          ┌──────────┼──────────┐
          ↓          ↓          ↓
       Cell 1      Cell 2     Cell 3
          ↑          ↑          ↑
       Thread A   Thread B   Thread C
```

When you call:

```java
counter.sum();
```

the implementation combines the relevant values.

Conceptually:

```text
sum =
    base
    + cell1
    + cell2
    + cell3
    + ...
```

The actual implementation has additional details around initialization, contention detection, and cell management.

---

# 5. LongAdder vs AtomicLong

This is one of the most important comparisons.

| Feature                           |       `AtomicLong` |                              `LongAdder` |
| --------------------------------- | -----------------: | ---------------------------------------: |
| Single shared value               |                Yes |                                       No |
| Atomic increment                  |                Yes |                                      Yes |
| CAS-based updates                 |                Yes |                          Used internally |
| Reduces contention                |                 No |                                      Yes |
| `get()`                           |                Yes |                                       No |
| `sum()`                           |                 No |                                      Yes |
| Exact instantaneous read          |                Yes | Not guaranteed during concurrent updates |
| Best for                          | Atomic state/value |                 High-contention counters |
| Can replace AtomicLong everywhere |                 No |                                       No |

The key distinction:

```text
AtomicLong
    ↓
Exact single atomic value

LongAdder
    ↓
Distributed updates
    ↓
Aggregate when reading
```

---

# 6. Why `LongAdder` Can Scale Better

Suppose 32 threads repeatedly increment a counter.

With `AtomicLong`:

```text
T1 ─┐
T2 ─┤
T3 ─┤
...  ├──→ one AtomicLong
T32 ─┘
```

With `LongAdder`:

```text
T1  ─→ Cell A
T2  ─→ Cell B
T3  ─→ Cell C
...
T32 ─→ Cell N
```

The implementation dynamically manages cells to reduce contention.

The important idea is:

```text
AtomicLong
    → contention on one location

LongAdder
    → contention distributed across locations
```

---

# 7. `LongAdder` API

Important methods include:

```java
increment()
decrement()
add(long x)
sum()
sumThenReset()
reset()
```

Example:

```java
LongAdder counter = new LongAdder();

counter.increment();
counter.increment();

counter.add(10);

long result = counter.sum();
```

---

# 8. `increment()`

Increments the accumulated value by one.

```java
LongAdder counter = new LongAdder();

counter.increment();
counter.increment();

System.out.println(counter.sum());
```

Output:

```text
2
```

---

# 9. `decrement()`

Decrements the accumulated value by one.

```java
LongAdder counter = new LongAdder();

counter.add(10);
counter.decrement();

System.out.println(counter.sum());
```

Output:

```text
9
```

---

# 10. `add(long)`

Adds an arbitrary value.

```java
LongAdder counter = new LongAdder();

counter.add(100);
counter.add(50);

System.out.println(counter.sum());
```

Result:

```text
150
```

This is useful for metrics such as:

```text
bytes processed
requests
transactions
events
items
```

---

# 11. `sum()`

Returns the current accumulated value.

```java
LongAdder counter = new LongAdder();

counter.increment();
counter.increment();

long current = counter.sum();
```

Important:

> `sum()` is not a snapshot operation with the same atomic semantics as reading a single `AtomicLong`.

If updates are happening concurrently, the value can change while `sum()` is calculating the result.

Therefore, do not use `LongAdder` when you require a strongly consistent instantaneous value.

---

# 12. Why `sum()` Is Different From `AtomicLong.get()`

Consider:

```java
AtomicLong counter;
```

Reading:

```java
counter.get();
```

returns the value of one atomic variable.

With:

```java
LongAdder counter;
```

reading:

```java
counter.sum();
```

conceptually requires aggregating multiple internal values.

During concurrent updates:

```text
Cell 1 → 100
Cell 2 → 200
Cell 3 → 300
```

while another thread updates one of the cells.

Therefore:

```text
LongAdder.sum()
```

should be viewed as an accumulated observation, not a linearizable snapshot suitable for strict state decisions.

---

# 13. LongAdder Is Best for Metrics

Typical use cases:

```text
Request count
Error count
Number of events
Bytes processed
Cache hits
Cache misses
Messages processed
Statistics
Monitoring counters
```

Example:

```java
class Metrics {

    private final LongAdder requests =
            new LongAdder();

    private final LongAdder errors =
            new LongAdder();

    public void requestReceived() {
        requests.increment();
    }

    public void errorOccurred() {
        errors.increment();
    }

    public long requests() {
        return requests.sum();
    }

    public long errors() {
        return errors.sum();
    }
}
```

This is an excellent use case.

---

# 14. When NOT to Use LongAdder

Do not use `LongAdder` when the value itself represents critical shared state requiring a precise atomic read-modify-write decision.

For example:

```text
Bank account balance
Inventory remaining
Available seats
Quota remaining
Sequence number
Unique ID allocation
```

Suppose:

```java
LongAdder inventory;
```

and you want:

```text
if inventory > 0
    decrement inventory
```

This is not a good fit.

You need a precise atomic state transition:

```text
check
+
decrement
```

`LongAdder` is designed primarily for **statistics and counters**, not arbitrary transactional state.

---

# 15. AtomicLong vs LongAdder Example

### `AtomicLong`

```java
class Counter {

    private final AtomicLong count =
            new AtomicLong();

    public void increment() {
        count.incrementAndGet();
    }

    public long get() {
        return count.get();
    }
}
```

### `LongAdder`

```java
class Counter {

    private final LongAdder count =
            new LongAdder();

    public void increment() {
        count.increment();
    }

    public long get() {
        return count.sum();
    }
}
```

The APIs look similar, but their semantics and performance characteristics are different.

---

# 16. The Core Trade-Off

The fundamental trade-off is:

```text
AtomicLong
    ↓
One exact atomic value
    ↓
Better for state

LongAdder
    ↓
Distributed updates
    ↓
Better for high-contention accumulation
    ↓
Weaker read semantics
```

Remember:

> **LongAdder sacrifices some read semantics to improve update scalability.**

---

# 17. Internal Structure of LongAdder

`LongAdder` is built on top of a striped accumulation mechanism.

Conceptually:

```text
LongAdder
│
├── base
│
└── cells[]
      │
      ├── Cell
      ├── Cell
      ├── Cell
      └── Cell
```

Under low contention, the implementation may update the base value.

Under contention, it can use cells.

Conceptually:

```text
Low contention
      ↓
    base
```

and:

```text
High contention
      ↓
cells[]
      ↓
distributed updates
```

The exact implementation details are JVM/JDK-version specific, so use this as a conceptual model rather than relying on a particular internal layout.

---

# 18. Why Multiple Cells Help

Suppose all threads update:

```text
base
```

then:

```text
T1 ─┐
T2 ─┤
T3 ─┤
T4 ─┤
T5 ─┘
     ↓
   base
```

With cells:

```text
T1 → Cell 1
T2 → Cell 2
T3 → Cell 3
T4 → Cell 4
T5 → Cell 2
```

Contention can be distributed.

The exact cell selection and resizing behavior are implementation details, but the core optimization is **striping**.

---

# 19. LongAdder and False Sharing

Because multiple cells may be updated concurrently, the implementation also needs to consider CPU cache behavior.

If frequently updated values share the same cache line, threads can cause unnecessary cache-coherence traffic.

This is called:

```text
False Sharing
```

The JDK's implementation takes measures to reduce such effects around its internal cells.

This connects `LongAdder` directly to:

```text
CPU caches
Cache lines
Cache coherence
False sharing
```

These topics are covered later in:

```text
13-JVM-OS-and-CPU-Internals/
```

---

# 20. `sumThenReset()`

`LongAdder` provides:

```java
sumThenReset()
```

Conceptually:

```text
read accumulated value
        ↓
reset accumulator
        ↓
return previous accumulated value
```

Example:

```java
LongAdder requests = new LongAdder();

requests.add(100);

long batch = requests.sumThenReset();

System.out.println(batch);
```

Output:

```text
100
```

Afterward, the accumulator is reset.

---

# 21. Important Caveat About `sumThenReset()`

Do not interpret:

```java
sumThenReset()
```

as a globally synchronized transaction boundary.

If other threads are updating the accumulator concurrently, updates can race with the reset operation.

Therefore, it is useful for certain statistics and periodic aggregation scenarios, but it should not be treated as a transactional "read everything exactly once and reset everything atomically" operation.

---

# 22. `reset()`

Resets the accumulator.

```java
LongAdder counter = new LongAdder();

counter.add(100);

counter.reset();

System.out.println(counter.sum());
```

Result:

```text
0
```

Use `reset()` only when your application's concurrency semantics allow the current accumulated state to be discarded.

---

# 23. Serialization

`LongAdder` implements:

```java
Serializable
```

but serialization is generally not the reason you would choose it.

For application design, focus on:

```text
concurrency
contention
aggregation semantics
```

rather than treating it as a general-purpose persistent counter.

---

# 24. LongAccumulator

`LongAccumulator` generalizes the accumulation concept.

Instead of only performing:

```text
addition
```

you can provide an associative accumulation function.

Example:

```java
LongAccumulator max =
        new LongAccumulator(
                Math::max,
                Long.MIN_VALUE
        );
```

Then:

```java
max.accumulate(10);
max.accumulate(50);
max.accumulate(20);

System.out.println(max.get());
```

Result:

```text
50
```

Conceptually:

```text
10
 ↓
max
 ↓
50
 ↓
max
 ↓
20
 ↓
50
```

---

# 25. LongAccumulator API

Important methods include:

```java
accumulate(long x)
get()
reset()
getThenReset()
```

Example:

```java
LongAccumulator max =
        new LongAccumulator(
                Math::max,
                Long.MIN_VALUE
        );

max.accumulate(10);
max.accumulate(100);
max.accumulate(50);

long result = max.get();
```

Result:

```text
100
```

---

# 26. Why Is It Called an Accumulator?

An accumulator combines incoming values using a function.

For addition:

```text
result = result + value
```

For maximum:

```text
result = max(result, value)
```

For minimum:

```text
result = min(result, value)
```

Conceptually:

```text
current
   +
input
   ↓
accumulation function
   ↓
new current
```

---

# 27. LongAdder Is a Specialized Accumulator

You can think of:

```text
LongAdder
```

as a specialized high-contention accumulator for addition.

Conceptually:

```text
LongAdder
    ↓
operation = addition
```

Whereas:

```text
LongAccumulator
    ↓
operation = user-provided associative function
```

---

# 28. LongAccumulator Example — Maximum

```java
LongAccumulator max =
        new LongAccumulator(
                Math::max,
                Long.MIN_VALUE
        );

max.accumulate(100);
max.accumulate(500);
max.accumulate(200);

System.out.println(max.get());
```

Result:

```text
500
```

This can be useful for:

```text
Maximum observed latency
Maximum batch size
Maximum value
Peak measurement
```

---

# 29. LongAccumulator Example — Minimum

```java
LongAccumulator min =
        new LongAccumulator(
                Math::min,
                Long.MAX_VALUE
        );

min.accumulate(100);
min.accumulate(50);
min.accumulate(200);

System.out.println(min.get());
```

Result:

```text
50
```

---

# 30. The Accumulation Function Must Be Associative

This is a very important requirement.

An operation is associative if:

```text
(a op b) op c
=
a op (b op c)
```

Addition:

```text
(1 + 2) + 3
=
1 + (2 + 3)
=
6
```

Maximum:

```text
max(max(10, 20), 30)
=
max(10, max(20, 30))
=
30
```

This property allows the implementation to distribute accumulation across multiple cells and combine results.

---

# 31. Why Associativity Matters

Suppose values are:

```text
10, 20, 30, 40
```

The implementation may conceptually distribute them:

```text
Cell A → 10, 30
Cell B → 20, 40
```

Then combine:

```text
Cell A result = 40
Cell B result = 60
```

For addition:

```text
40 + 60 = 100
```

The order/grouping does not matter because addition is associative.

---

# 32. Non-Associative Functions

Be careful with operations such as subtraction:

```text
(a - b) - c
```

is not generally equal to:

```text
a - (b - c)
```

Therefore, arbitrary non-associative operations are not appropriate for distributed accumulation semantics.

The accumulator function should also be chosen with the intended concurrency semantics in mind.

---

# 33. LongAccumulator vs AtomicLong

Consider maximum value.

With `AtomicLong`, you may write:

```java
AtomicLong max = new AtomicLong();

while (true) {
    long current = max.get();

    if (value <= current) {
        break;
    }

    if (max.compareAndSet(current, value)) {
        break;
    }
}
```

With `LongAccumulator`:

```java
LongAccumulator max =
        new LongAccumulator(
                Math::max,
                Long.MIN_VALUE
        );

max.accumulate(value);
```

The accumulator hides the CAS/retry machinery.

---

# 34. LongAccumulator vs LongAdder

| Feature                 |  `LongAdder` |    `LongAccumulator` |
| ----------------------- | -----------: | -------------------: |
| Primary purpose         |     Addition | General accumulation |
| Custom operation        |           No |                  Yes |
| High-contention updates |          Yes |                  Yes |
| `increment()`           |          Yes |                   No |
| `add()`                 |          Yes |       `accumulate()` |
| `sum()`                 |          Yes |              `get()` |
| Maximum/minimum         | Not directly |                  Yes |
| Associative function    |     Addition |   Required by design |

Mental model:

```text
LongAdder
    ↓
high-contention addition

LongAccumulator
    ↓
high-contention custom accumulation
```

---

# 35. LongAccumulator Example — Maximum Latency

A practical backend example:

```java
class Metrics {

    private final LongAccumulator maxLatency =
            new LongAccumulator(
                    Math::max,
                    Long.MIN_VALUE
            );

    public void recordLatency(long latencyMs) {
        maxLatency.accumulate(latencyMs);
    }

    public long getMaxLatency() {
        return maxLatency.get();
    }
}
```

Usage:

```java
metrics.recordLatency(120);
metrics.recordLatency(350);
metrics.recordLatency(210);

System.out.println(
        metrics.getMaxLatency()
);
```

Result:

```text
350
```

This is a realistic use case for high-concurrency metrics.

---

# 36. LongAdder Example — Request Metrics

```java
class ApiMetrics {

    private final LongAdder requests =
            new LongAdder();

    private final LongAdder failures =
            new LongAdder();

    public void recordRequest() {
        requests.increment();
    }

    public void recordFailure() {
        failures.increment();
    }

    public long requests() {
        return requests.sum();
    }

    public long failures() {
        return failures.sum();
    }
}
```

This is a good production-style use case.

---

# 37. LongAdder for Concurrent HashMap Metrics

A very common pattern is:

```java
ConcurrentHashMap<String, LongAdder>
```

Example:

```java
ConcurrentHashMap<String, LongAdder> counters =
        new ConcurrentHashMap<>();
```

Update:

```java
counters
    .computeIfAbsent(
        "PAYMENT_SUCCESS",
        key -> new LongAdder()
    )
    .increment();
```

Now multiple threads can update counters for different event types.

Conceptually:

```text
ConcurrentHashMap
        ↓
event type
        ↓
LongAdder
        ↓
high-concurrency counter
```

This is a very useful real-world Java concurrency pattern.

---

# 38. Why Not `ConcurrentHashMap<String, AtomicLong>`?

You can use:

```java
ConcurrentHashMap<String, AtomicLong>
```

but for extremely high-frequency metrics, a `LongAdder` can reduce contention around updates.

Example:

```java
ConcurrentHashMap<String, LongAdder> metrics =
        new ConcurrentHashMap<>();
```

Then:

```java
metrics
    .computeIfAbsent(
        "success",
        k -> new LongAdder()
    )
    .increment();
```

The choice depends on the required read semantics and workload.

---

# 39. LongAdder and Metrics Systems

`LongAdder` is particularly suitable for:

```text
Request count
Error count
Throughput
Cache hits
Cache misses
Event count
Message count
Processed bytes
```

Because these values usually have the property:

```text
individual exact read at every nanosecond
        ↓
not required
```

Instead, you care about:

```text
high update throughput
        ↓
periodic aggregation
```

---

# 40. Important Semantic Difference

Ask:

> Do I need an exact atomic value that participates in decisions?

If yes:

```text
AtomicLong
```

may be appropriate.

Ask:

> Do I need a highly scalable counter for statistics?

If yes:

```text
LongAdder
```

may be better.

Ask:

> Do I need a highly scalable custom accumulation operation?

If yes:

```text
LongAccumulator
```

may be appropriate.

---

# 41. Decision Tree

```text
Need a shared numeric value?
          │
          ↓
Need exact atomic state?
          │
      ┌───┴────┐
     YES       NO
      │         │
      ↓         ↓
 AtomicLong   Is it a counter?
                  │
             ┌────┴────┐
            YES       NO
             │         │
             ↓         ↓
         LongAdder   Custom
                     accumulation?
                         │
                         ↓
                  LongAccumulator
```

---

# 42. LongAdder vs `synchronized`

A synchronized counter:

```java
class Counter {

    private long value;

    public synchronized void increment() {
        value++;
    }

    public synchronized long get() {
        return value;
    }
}
```

Under high contention:

```text
Thread A ─┐
Thread B ─┤
Thread C ─┼──→ one lock
Thread D ─┤
Thread E ─┘
```

Threads may block.

`LongAdder` instead allows distributed updates:

```text
Thread A → Cell 1
Thread B → Cell 2
Thread C → Cell 3
Thread D → Cell 4
```

This can significantly improve throughput for suitable workloads.

---

# 43. LongAdder vs `volatile long`

This is another common interview comparison.

```java
volatile long counter;
```

does not make:

```java
counter++;
```

atomic.

`LongAdder` provides atomic accumulation semantics designed for concurrent updates.

Therefore:

```text
volatile long
    ↓
visibility + ordering

LongAdder
    ↓
concurrent accumulation
+
contention reduction
```

---

# 44. LongAdder Is Not a Replacement for AtomicLong

This is critical.

Do not blindly replace:

```java
AtomicLong
```

with:

```java
LongAdder
```

Consider:

```java
AtomicLong sequence = new AtomicLong();

long id = sequence.incrementAndGet();
```

This provides a unique increasing value.

A `LongAdder` is not appropriate for generating such sequence numbers because its distributed accumulation model does not provide the same single-value semantics.

Use:

```text
AtomicLong
```

when the identity of the exact current value matters.

---

# 45. LongAdder and Linearizability

`AtomicLong` operations such as:

```java
incrementAndGet()
get()
compareAndSet()
```

have strong atomic semantics around the single value.

`LongAdder` intentionally does not provide the same type of instantaneous linearizable read semantics for `sum()` under concurrent updates.

Therefore:

```text
AtomicLong
    → stronger single-value semantics

LongAdder
    → better update scalability
```

This is one of the most important trade-offs to understand for interviews.

---

# 46. Performance Considerations

Do not assume:

```text
LongAdder > AtomicLong
```

for every workload.

The advantage of `LongAdder` becomes most relevant when:

```text
many threads
+
frequent updates
+
same counter
+
contention
```

For a single-threaded application:

```text
LongAdder
```

may provide no useful advantage over a simpler structure.

For low contention:

```text
AtomicLong
```

may be perfectly adequate.

Always consider workload characteristics.

---

# 47. High-Level Internal Flow

### AtomicLong

```text
Thread
   ↓
AtomicLong
   ↓
CAS
   ↓
same memory location
```

### LongAdder

```text
Thread
   ↓
select/update cell
   ↓
distributed accumulation
   ↓
sum() when required
```

### LongAccumulator

```text
Thread
   ↓
accumulate(value)
   ↓
distributed accumulation
   ↓
custom associative function
   ↓
get()
```

---

# 48. Common Interview Questions

## Basic

### Q1. What is `LongAdder`?

A high-concurrency counter designed to reduce contention by distributing updates across internal cells and aggregating them when `sum()` is called.

### Q2. Why was `LongAdder` introduced?

To improve scalability for highly contended counters where many threads repeatedly update the same logical value.

### Q3. What is the difference between `sum()` and `get()`?

`LongAdder` uses:

```java
sum()
```

whereas `AtomicLong` uses:

```java
get()
```

`sum()` aggregates internal values and does not provide the same instantaneous single-value semantics as `AtomicLong.get()` during concurrent updates.

---

# 49. Intermediate Interview Questions

### Q4. Why can LongAdder outperform AtomicLong?

Because it distributes updates across multiple internal cells, reducing contention on a single shared memory location.

### Q5. When should you use LongAdder?

For high-frequency counters and statistics where exact linearizable reads are not required.

### Q6. When should you not use LongAdder?

When the exact current value is part of a correctness-critical state transition.

Examples:

```text
inventory
balance
quota
sequence number
available seats
```

---

# 50. Advanced Interview Questions

### Q7. How does LongAdder reduce contention?

Conceptually, it uses striped internal accumulation cells so that concurrent updates can be distributed rather than all targeting one location.

### Q8. Why doesn't LongAdder provide the same read semantics as AtomicLong?

Because the logical value is distributed across multiple cells and `sum()` aggregates those cells while concurrent updates may still occur.

### Q9. Why does LongAccumulator require an associative function?

Because accumulation may be distributed across multiple internal cells and later combined. Associativity allows different grouping/orderings of the accumulation to produce the same logical result.

### Q10. Can LongAdder be used to generate unique IDs?

No. It is not designed to provide sequential unique ID allocation semantics.

Use `AtomicLong` or an appropriate ID-generation mechanism.

---

# 51. SDE2/SDE3 Scenario Question

### Question

> Your service receives 100,000 requests per second. You need to maintain request and error counters across many application threads. Would you use `AtomicLong` or `LongAdder`?

Good answer:

> I would consider `LongAdder` because request/error counters are typically metrics rather than correctness-critical state. Under high write contention, `LongAdder` can distribute updates across internal cells and reduce contention. If I needed a precise linearizable current value for a correctness decision, I would prefer `AtomicLong`.

---

# 52. Another Scenario

### Question

> You need to maintain the number of available seats in a flight. Would you use LongAdder?

No.

Because the operation is not simply:

```text
increment
```

or:

```text
decrement
```

It involves a correctness condition:

```text
if seats > 0
    decrement
```

The check and update must be atomic.

An appropriate solution could involve:

```text
AtomicInteger
CAS loop
database transaction
distributed locking
```

depending on the system architecture.

---

# 53. Another Scenario

### Question

> You need to track the maximum API latency observed by thousands of concurrent requests.

`LongAccumulator` can be a good fit:

```java
LongAccumulator maxLatency =
        new LongAccumulator(
                Math::max,
                Long.MIN_VALUE
        );
```

Each request:

```java
maxLatency.accumulate(latency);
```

Read:

```java
maxLatency.get();
```

This is a good example of where the generalized accumulation model is useful.

---

# 54. Common Mistakes

### Mistake 1

> `LongAdder` is just a faster AtomicLong.

Not exactly.

It has different semantics and is optimized for a specific workload.

---

### Mistake 2

> LongAdder always performs better.

False.

Its main advantage appears under high contention.

---

### Mistake 3

> `LongAdder.sum()` is an exact atomic snapshot.

False during concurrent updates.

---

### Mistake 4

> LongAdder can replace AtomicLong.

False.

Use `AtomicLong` when precise single-value semantics matter.

---

### Mistake 5

> LongAccumulator can use any function.

The accumulation function needs to be appropriate for distributed accumulation; associativity is a key requirement.

---

### Mistake 6

> LongAdder is suitable for inventory.

Usually no.

Inventory requires correctness around conditional updates, not merely high-throughput accumulation.

---

# 55. Comparison of Java Atomic Numeric Classes

| Class             | Main Use                            |
| ----------------- | ----------------------------------- |
| `AtomicInteger`   | Atomic integer state/counter        |
| `AtomicLong`      | Atomic long state/counter           |
| `AtomicBoolean`   | Atomic boolean state                |
| `AtomicReference` | Atomic object reference/state       |
| `LongAdder`       | High-contention addition            |
| `LongAccumulator` | High-contention custom accumulation |

---

# 56. Mental Model

```text
                 Concurrent Numeric State
                          │
          ┌───────────────┼────────────────┐
          ↓               ↓                ↓
     AtomicLong       LongAdder     LongAccumulator
          │               │                │
          ↓               ↓                ↓
   Exact single      Distributed      Distributed
      value            updates          updates
          │               │                │
          ↓               ↓                ↓
      CAS-based       Cells/striping    Custom function
          │               │                │
          ↓               ↓                ↓
    Stronger read    High throughput    High throughput
     semantics       under contention   accumulation
```

---

# 57. Key Takeaways

1. `LongAdder` is designed for highly concurrent counters.
2. It reduces contention by distributing updates across internal cells.
3. `sum()` aggregates the current accumulated state.
4. `sum()` does not provide the same instantaneous single-value semantics as `AtomicLong.get()`.
5. `LongAdder` is excellent for metrics and statistics.
6. `LongAdder` is not suitable for correctness-critical state such as balances or inventory.
7. `AtomicLong` is better when the exact value matters for atomic decisions.
8. `LongAccumulator` generalizes the accumulation approach.
9. `LongAccumulator` accepts a custom accumulation function.
10. The accumulation function should be associative.
11. `Math::max` and `Math::min` are common examples.
12. `LongAdder` can be thought of as a specialized addition accumulator.
13. High contention is where `LongAdder` can provide significant benefits.
14. Lock-free does not mean contention-free.
15. `LongAdder` is closely related to CPU cache behavior and false sharing.
16. `ConcurrentHashMap<String, LongAdder>` is a common high-throughput metrics pattern.
17. `LongAdder` should not be used for sequential ID generation.
18. `LongAccumulator` is useful for metrics such as maximum/minimum observed values.

---

# 58. Quick Revision

```text
LongAdder
│
├── High-contention counter
│
├── Distributed updates
│
├── Internal cells
│
├── increment()
├── decrement()
├── add()
│
├── sum()
│
└── Best for
      ├── Metrics
      ├── Request counts
      ├── Error counts
      ├── Throughput
      └── Statistics


LongAccumulator
│
├── High-contention accumulation
│
├── Custom associative function
│
├── accumulate()
├── get()
│
└── Examples
      ├── Maximum
      ├── Minimum
      └── Custom associative aggregation
```

### One-Line Interview Answer

> **`LongAdder` is optimized for highly contended counters by distributing updates across internal cells and aggregating them on reads, while `LongAccumulator` generalizes this approach to custom associative accumulation functions; both trade the strong single-value read semantics of `AtomicLong` for better scalability in suitable workloads.**

---

## Related Topics

```text
Previous:
01-volatile.md
02-Atomic-Variables.md
03-CAS-and-Lock-Free-Programming.md

Next Major Section:
05-Thread-Communication/

Deep Connections:
11-Java-Memory-Model/
13-JVM-OS-and-CPU-Internals/
16-Concurrency-Performance/
```

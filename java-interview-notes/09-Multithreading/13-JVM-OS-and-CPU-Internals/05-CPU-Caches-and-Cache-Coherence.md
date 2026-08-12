# CPU Caches and Cache Coherence

> **Path:** `java-interview-notes/09-Multithreading/13-JVM-OS-and-CPU-Internals/05-CPU-Caches-and-Cache-Coherence.md`

## 1. Overview

Modern CPUs are significantly faster than main memory.

If the CPU had to access RAM for every read and write, processors would spend a large amount of time waiting for memory.

To reduce this gap, modern CPUs use multiple levels of **cache memory**.

A simplified memory hierarchy is:

```text
CPU Core
   ↓
Registers
   ↓
L1 Cache
   ↓
L2 Cache
   ↓
L3 Cache
   ↓
Main Memory (RAM)
   ↓
Storage
```

Caches are usually:

* smaller than RAM
* much faster than RAM
* closer to the CPU
* organized in cache lines

In multithreaded systems, multiple CPU cores may have their own caches.

This creates an important problem:

> If multiple cores cache the same memory location, how do they keep their cached copies consistent?

This is the **cache-coherence problem**.

---

# 2. Why CPU Caches Exist

Consider:

```text
CPU → RAM
```

The CPU executes instructions extremely quickly compared with main-memory access.

Therefore:

```text
CPU speed
   ↓
very fast

RAM
   ↓
relatively slower
```

Without caching:

```text
CPU
 ↓
RAM
 ↓
wait
 ↓
CPU
```

With caching:

```text
CPU
 ↓
L1 Cache
 ↓
data found quickly
 ↓
continue execution
```

The goal is to exploit **locality of reference**.

---

# 3. Locality of Reference

Programs tend to access data in predictable patterns.

Two important types are:

### Temporal locality

Recently accessed data is likely to be accessed again.

Example:

```java
for (int i = 0; i < 1_000_000; i++) {
    total += value;
}
```

`value` is accessed repeatedly.

### Spatial locality

Data near recently accessed data is likely to be accessed soon.

Example:

```java
int[] values = new int[1000];

for (int i = 0; i < values.length; i++) {
    sum += values[i];
}
```

Nearby array elements are accessed sequentially.

CPU caches exploit both forms of locality.

---

# 4. Cache Hierarchy

Modern CPUs typically have multiple cache levels.

A simplified model:

```text
                CPU Core
                   |
                L1 Cache
                   |
                L2 Cache
                   |
             Shared L3 Cache
                   |
                  RAM
```

Typical characteristics:

| Level     | Size       | Latency       | Usually        |
| --------- | ---------- | ------------- | -------------- |
| Registers | Very small | Extremely low | Per core       |
| L1        | Small      | Very low      | Per core       |
| L2        | Larger     | Low           | Often per core |
| L3        | Larger     | Higher        | Often shared   |
| RAM       | Very large | Much higher   | Shared         |

Exact sizes and organization depend on the processor.

Do not memorize fixed latency numbers as universal truths.

---

# 5. Registers

CPU registers are the closest storage to the execution units.

Example:

```text
CPU Core
   |
   +-- Registers
```

Registers are extremely fast but limited in number.

The compiler/JIT can keep frequently used values in registers.

For example:

```java
int a = 10;
int b = 20;
int c = a + b;
```

The generated machine code may use registers rather than memory for some or all of these values.

This is one reason the simplistic model:

```text
local variable → stack
```

is not always physically accurate.

---

# 6. L1 Cache

L1 is typically the smallest and fastest CPU cache.

It is usually located very close to the execution core.

Many processors have separate:

```text
L1 Instruction Cache
L1 Data Cache
```

Conceptually:

```text
Core
 |
 +-- L1 Instruction Cache
 |
 +-- L1 Data Cache
```

This allows frequently accessed instructions and data to remain close to the CPU.

---

# 7. L2 Cache

L2 is generally larger than L1 but slower.

A simplified model:

```text
Core
 |
 +-- L1
      |
      ↓
     L2
      |
      ↓
     L3
```

L2 may be private to a core or organized differently depending on CPU architecture.

---

# 8. L3 Cache

L3 is generally larger and slower than L1/L2.

On many modern processors, L3 is shared across multiple cores.

Conceptually:

```text
Core 0 ── L1 ── L2 ──┐
                      │
Core 1 ── L1 ── L2 ──┼──→ L3
                      │
Core 2 ── L1 ── L2 ──┤
                      │
Core 3 ── L1 ── L2 ──┘
```

The exact topology varies by processor.

---

# 9. Main Memory

When required data is not found in the relevant caches, the CPU may need to obtain it from main memory.

Conceptually:

```text
CPU
 ↓
L1
 ↓ miss
L2
 ↓ miss
L3
 ↓ miss
RAM
```

Each level can introduce additional latency.

Therefore cache locality has a major impact on performance.

---

# 10. Cache Hit and Cache Miss

### Cache hit

The required data is already available in the cache.

```text
CPU
 ↓
L1
 ↓
Data found
```

### Cache miss

The data is not available at that cache level.

```text
CPU
 ↓
L1 → miss
 ↓
L2 → miss
 ↓
L3 → miss
 ↓
RAM
```

A cache miss is generally more expensive than a cache hit.

---

# 11. Cache Lines

CPUs do not normally move individual Java variables into and out of cache.

They operate on chunks of memory called **cache lines**.

A cache line is typically a fixed-size block of memory.

A common size is:

```text
64 bytes
```

on many modern processors, but the exact size is architecture-dependent.

Conceptually:

```text
Memory
+------------------------------------------------+
| Cache Line                                     |
|                                                |
| 64 bytes (example)                             |
+------------------------------------------------+
```

When the CPU needs one piece of data, it may bring the surrounding cache line into cache.

This is why spatial locality matters.

---

# 12. Example of Cache-Line Loading

Suppose:

```java
int[] values = new int[16];
```

Each `int` is typically 4 bytes.

So 16 integers occupy:

```text
16 × 4 = 64 bytes
```

Ignoring object/header details, they can fit into one 64-byte cache line.

Conceptually:

```text
+----+----+----+----+----+----+----+----+
| v0 | v1 | v2 | v3 | v4 | v5 | v6 | v7 |
+----+----+----+----+----+----+----+----+
| v8 | v9 |...                       |v15|
+----+----+----+----+----+----+----+----+
```

Sequential access can therefore benefit significantly from cache locality.

---

# 13. Cache Locality

Consider:

```java
for (int i = 0; i < array.length; i++) {
    sum += array[i];
}
```

The CPU accesses nearby memory locations.

This generally provides good spatial locality.

Compare with a workload that repeatedly jumps across unrelated memory locations.

```text
Access:
A → Z → M → Q → B → X → ...
```

Such access patterns can cause more cache misses.

---

# 14. Multicore CPUs Create a New Problem

Suppose:

```text
Core 0
  ↓
L1 Cache
  ↓
variable x = 10
```

and:

```text
Core 1
  ↓
L1 Cache
  ↓
variable x = 10
```

Both cores may have cached copies of the same memory location.

Now Core 0 changes it:

```text
Core 0:
x = 20
```

What should Core 1 see?

If Core 1 continues using:

```text
x = 10
```

the system has inconsistent cached copies.

This is why CPUs require **cache-coherence mechanisms**.

---

# 15. Cache Coherence

Cache coherence is the mechanism by which multiple CPU cores maintain a consistent view of individual memory locations across their caches.

Conceptually:

```text
Core 0 Cache
     |
     | x = 10
     |
     +----------------+
                      |
                      v
                  Memory x
                      ^
                      |
     +----------------+
     |
     | x = 10
     |
Core 1 Cache
```

If Core 0 writes:

```text
x = 20
```

the coherence protocol must ensure that Core 1's cached copy is no longer incorrectly treated as current.

---

# 16. Important Distinction: Cache Coherence vs Memory Consistency

These concepts are related but different.

### Cache coherence

Concerned with consistency of a particular memory location across caches.

```text
What value should different cores observe for x?
```

### Memory consistency / memory ordering

Concerned with the ordering and visibility of memory operations.

```text
In what order can operations become visible?
```

Therefore:

```text
Cache Coherence
      ≠
Memory Ordering
```

Java's **Java Memory Model (JMM)** defines the language-level rules that Java programs rely on.

---

# 17. Cache-Coherence Protocols

Modern CPUs use cache-coherence protocols.

A commonly discussed family is:

```text
MESI
```

MESI stands for:

```text
M = Modified
E = Exclusive
S = Shared
I = Invalid
```

Other protocols and extensions exist, and actual implementations vary.

MESI is useful as a conceptual model.

---

# 18. MESI: Modified

A cache line in the **Modified** state has been changed by the current cache and differs from the corresponding memory value.

Conceptually:

```text
Core 0 Cache

Cache Line
State = M
Value = 20
```

Other caches should not treat their copies as current.

---

# 19. MESI: Exclusive

A cache line in the **Exclusive** state means the cache has the only cached copy and it matches memory.

```text
Core 0 Cache
    |
    +-- State = E
    +-- Value = 10
```

No other cache has the same line in a valid shared state.

---

# 20. MESI: Shared

A cache line in the **Shared** state may exist in multiple caches.

Example:

```text
Core 0 → x = 10 → Shared
Core 1 → x = 10 → Shared
```

Both cores can read the value.

---

# 21. MESI: Invalid

A cache line in the **Invalid** state cannot be used as a valid cached copy.

Example:

```text
Core 1
  |
  +-- Cache line x
  |
  +-- State = I
```

Core 1 must obtain a valid copy before using the cache line as current data.

---

# 22. MESI Example

Suppose:

```text
x = 10
```

Initially:

```text
Core 0 → Shared x = 10
Core 1 → Shared x = 10
```

Now Core 0 wants to write:

```java
x = 20;
```

Conceptually:

```text
Core 0
  |
  +-- obtains exclusive ownership
  |
  +-- x = 20

Core 1
  |
  +-- old cache line becomes invalid
```

The exact coherence transaction details depend on the CPU implementation.

---

# 23. Why Cache Coherence Matters for Java

Consider:

```java
class Counter {

    int value = 0;
}
```

Two threads execute on different cores:

```text
Thread A → Core 0
Thread B → Core 1
```

Both may interact with:

```text
counter.value
```

The hardware cache system must maintain coherence.

But cache coherence alone does **not** make:

```java
counter.value++;
```

thread-safe.

That is a critical distinction.

---

# 24. Cache Coherence Does Not Make `count++` Atomic

Consider:

```java
count++;
```

Conceptually:

```text
read count
    ↓
add 1
    ↓
write count
```

Two threads can interleave:

```text
Thread A: read 0
Thread B: read 0
Thread A: write 1
Thread B: write 1
```

Final result:

```text
1
```

instead of:

```text
2
```

Cache coherence does not prevent this race.

You need appropriate synchronization or atomic operations.

---

# 25. `volatile` and CPU Caches

Java's `volatile` provides specific visibility and ordering guarantees under the Java Memory Model.

Example:

```java
private volatile boolean running = true;
```

When one thread writes:

```java
running = false;
```

another thread performing a volatile read is guaranteed the appropriate visibility/order semantics defined by the JMM.

A common oversimplification is:

> `volatile` means the variable is always read directly from RAM.

That is not the correct mental model.

Modern CPUs still use caches.

The JVM and hardware cooperate to provide the required memory-ordering and visibility semantics.

---

# 26. `synchronized` and CPU Memory Ordering

Synchronization mechanisms such as:

```java
synchronized
```

also establish Java Memory Model guarantees.

Conceptually:

```text
Thread A
   ↓
writes shared data
   ↓
unlock
   ↓
Thread B
   ↓
lock
   ↓
reads shared data
```

The Java Memory Model defines the happens-before relationship associated with monitor unlock/lock operations.

The JVM and CPU use appropriate mechanisms to ensure those semantics.

---

# 27. Memory Barriers

To enforce memory-ordering constraints, CPUs and compilers use mechanisms often described as **memory barriers**, **fences**, or ordering instructions.

The exact implementation varies by CPU architecture.

Conceptually:

```text
Thread A

write X
   ↓
memory ordering constraint
   ↓
unlock


Thread B

lock
   ↓
memory ordering constraint
   ↓
read X
```

Java synchronization constructs provide language-level semantics without requiring developers to manually issue CPU-specific instructions.

---

# 28. Cache Coherence Traffic

Suppose two cores repeatedly modify the same memory location:

```text
Core 0 → x++
Core 1 → x++
Core 0 → x++
Core 1 → x++
```

The cache line containing `x` may repeatedly move between ownership states.

Conceptually:

```text
Core 0 owns line
      ↓
Core 1 requests ownership
      ↓
Core 1 owns line
      ↓
Core 0 requests ownership
      ↓
Core 0 owns line
```

This creates coherence traffic.

The result can be significant performance degradation.

---

# 29. Cache-Line Ping-Pong

When multiple cores repeatedly modify data located on the same cache line, the line can effectively "ping-pong" between cores.

Example:

```text
Core 0
   |
   | modifies cache line
   v
Cache Line
   ^
   |
   | Core 1 requests ownership
   |
Core 1
```

Repeated:

```text
Core 0
   ↕
Core 1
   ↕
Core 0
   ↕
Core 1
```

This is often called **cache-line ping-pong**.

It can create substantial coherence traffic.

---

# 30. False Sharing

False sharing occurs when different threads modify different variables that happen to reside on the same cache line.

Example:

```java
class Counters {

    long counterA;
    long counterB;
}
```

Suppose:

```text
Core 0 → counterA
Core 1 → counterB
```

Even though the variables are logically independent, they may occupy the same cache line.

Conceptually:

```text
Cache Line
+-------------------------------+
| counterA | counterB | ...    |
+-------------------------------+
      ↑           ↑
   Core 0       Core 1
```

Both cores modify the same cache line.

This causes coherence traffic.

---

# 31. False Sharing vs True Sharing

### True sharing

Threads actually share the same variable.

```text
T1 ──┐
     ├──→ counter
T2 ──┘
```

### False sharing

Threads use different variables located on the same cache line.

```text
T1 ──→ variable A
T2 ──→ variable B

A and B
   ↓
same cache line
```

Comparison:

```text
True Sharing
    ↓
Same data

False Sharing
    ↓
Different data
    ↓
Same cache line
```

---

# 32. Why False Sharing Hurts Performance

Suppose:

```text
Core 0 → counterA++
Core 1 → counterB++
```

If both counters occupy the same cache line:

```text
Core 0 modifies line
        ↓
Core 1's copy becomes invalid / requires coherence action
        ↓
Core 1 modifies line
        ↓
Core 0's copy becomes invalid / requires coherence action
```

Repeated modifications can cause heavy cache-line traffic.

The application may therefore experience poor scalability even though the logical data is independent.

---

# 33. Preventing False Sharing

Possible strategies include:

* padding
* separating frequently modified fields
* using appropriate data structures
* reducing shared mutable state
* using per-thread/per-core accumulation
* using APIs designed for high-contention counters

Java provides some facilities that can help with contention patterns.

For example:

```java
LongAdder
```

can reduce contention for certain highly concurrent counter workloads.

But `LongAdder` and false-sharing avoidance solve different aspects of the problem and should not be treated as interchangeable.

---

# 34. Why `LongAdder` Scales Better Under Contention

Consider:

```java
AtomicLong counter = new AtomicLong();
```

Many threads repeatedly update one memory location.

```text
T1 ──┐
T2 ──┤
T3 ──┼──→ one shared counter
T4 ──┤
T5 ──┘
```

This can create contention.

`LongAdder` can maintain multiple internal cells:

```text
T1 → Cell A
T2 → Cell B
T3 → Cell C
T4 → Cell D
```

and aggregate them when needed.

Conceptually:

```text
                LongAdder
                    |
        +-----------+-----------+
        |           |           |
      Cell A      Cell B      Cell C
        |           |           |
       T1          T2          T3
```

This can reduce contention under high update concurrency.

---

# 35. Cache Coherence and Atomic Variables

Consider:

```java
AtomicInteger counter =
        new AtomicInteger();
```

Operations such as:

```java
counter.incrementAndGet();
```

use atomic read-modify-write mechanisms.

At the hardware level, these operations may involve:

* atomic CPU instructions
* cache-coherence mechanisms
* memory-ordering semantics

The exact instructions vary by architecture.

For example, some architectures use different atomic primitives than others.

The Java API abstracts these differences.

---

# 36. CAS and Cache Coherence

Compare-and-set can be conceptually represented as:

```text
if (value == expected) {
    value = newValue;
    return true;
}
return false;
```

Multiple threads may compete:

```text
T1 ──→ CAS
T2 ──→ CAS
T3 ──→ CAS
```

The hardware must ensure the operation is atomic with respect to other cores.

Cache coherence and atomic memory instructions work together to provide this behavior.

---

# 37. Cache Coherence vs `volatile`

A useful hierarchy is:

```text
CPU Cache Coherence
        ↓
Hardware-level property
        ↓
JVM / JMM
        ↓
volatile / synchronized / locks / atomics
        ↓
Java application
```

The application should reason primarily in terms of the **Java Memory Model**, not raw cache behavior.

CPU caches help implement the required semantics but are not the Java programmer's direct correctness model.

---

# 38. Java Memory Model

The Java Memory Model defines rules around:

* visibility
* ordering
* synchronization
* happens-before
* volatile variables
* monitor operations
* atomic operations

Conceptually:

```text
Java Program
      ↓
Java Memory Model
      ↓
JVM
      ↓
CPU / Memory System
```

The JMM is the correct abstraction for reasoning about Java concurrency.

---

# 39. Why the JMM Is Necessary

Suppose:

```java
boolean ready = false;
int value = 0;
```

Thread A:

```java
value = 42;
ready = true;
```

Thread B:

```java
if (ready) {
    System.out.println(value);
}
```

Without proper synchronization, you cannot simply assume Thread B will observe:

```text
ready = true
value = 42
```

in the intended way.

Compiler, JVM, CPU, and cache behavior all matter.

The JMM defines what the Java program is allowed to observe.

---

# 40. Cache Coherence Does Not Solve Ordering

Suppose Core 0 performs:

```text
write A
write B
```

Cache coherence alone does not define all the ordering guarantees required by a Java program.

The JMM and hardware memory-ordering mechanisms determine what other threads can observe.

Therefore:

```text
Coherence
    ↓
same memory location consistency

Ordering
    ↓
ordering/visibility of operations
```

These are separate concepts.

---

# 41. Shared Cache vs Private Cache

A common architecture is:

```text
Core 0
 ├── L1
 └── L2

Core 1
 ├── L1
 └── L2

Core 2
 ├── L1
 └── L2

        ↓

       L3
    Shared Cache
        ↓
       RAM
```

This means multiple cores can have private cached copies while also sharing a higher-level cache.

Exact cache topology varies by CPU.

---

# 42. NUMA and Cache Locality

Large multi-socket systems may use **NUMA** (Non-Uniform Memory Access).

Conceptually:

```text
CPU Socket 0
   |
   +-- Cores
   +-- Local Memory

CPU Socket 1
   |
   +-- Cores
   +-- Local Memory
```

Memory access latency can depend on which CPU socket accesses which memory.

Therefore:

```text
CPU-local memory
    ↓
lower latency

Remote memory
    ↓
potentially higher latency
```

Cache locality becomes even more important in NUMA systems.

---

# 43. Cache Coherence in NUMA

NUMA systems still need mechanisms to maintain coherent memory views.

Conceptually:

```text
Socket 0
  |
  +-- Cache
  |
  +-- Local RAM
  |
  +------ Coherence ------+
                          |
Socket 1                  |
  |                       |
  +-- Cache               |
  |                       |
  +-- Local RAM <---------+
```

Large systems may use sophisticated coherence interconnects.

The exact implementation is hardware-specific.

---

# 44. Cache Coherence and Scalability

As the number of CPU cores increases:

```text
2 cores
   ↓
8 cores
   ↓
32 cores
   ↓
64+ cores
```

the amount of coordination required for shared mutable data can become significant.

This is why scalable concurrent systems often try to reduce:

* shared writes
* lock contention
* cache-line bouncing
* centralized counters
* unnecessary synchronization

A common strategy is:

```text
Shared mutable state
        ↓
Reduce
        ↓
Per-thread / partitioned state
        ↓
Aggregate when necessary
```

---

# 45. Example: Centralized Counter

Suppose:

```java
AtomicLong totalRequests =
        new AtomicLong();
```

Every request executes:

```java
totalRequests.incrementAndGet();
```

With many cores:

```text
Core 0 ──┐
Core 1 ──┤
Core 2 ──┼──→ same cache line
Core 3 ──┤
Core 4 ──┘
```

The counter becomes a contention point.

Possible approaches include:

```text
AtomicLong
      ↓
LongAdder
      ↓
Per-thread counters
      ↓
Periodic aggregation
```

The appropriate solution depends on whether exact immediate values are required.

---

# 46. Why Immutability Helps

Immutable data reduces shared writes.

Suppose:

```java
final User user;
```

and the object never changes after construction.

Multiple threads can safely read it without repeatedly transferring ownership of modified cache lines.

Conceptually:

```text
Thread A ──┐
Thread B ──┼──→ Immutable Data
Thread C ──┘
```

This is one reason immutable designs often scale well.

---

# 47. Thread Confinement

Another strategy is thread confinement.

```text
Thread A → owns Data A
Thread B → owns Data B
Thread C → owns Data C
```

Instead of:

```text
T1 ──┐
T2 ──┼──→ Shared Data
T3 ──┘
```

we use:

```text
T1 → Private Data
T2 → Private Data
T3 → Private Data
```

This reduces:

* synchronization
* cache coherence traffic
* contention
* race conditions

Thread confinement is a powerful concurrency design technique.

---

# 48. Message Passing

Another strategy is message passing.

Instead of sharing mutable state:

```text
T1 ──┐
T2 ──┼──→ Shared State
T3 ──┘
```

use:

```text
T1 → Message Queue → T2
```

For example:

```java
BlockingQueue<Task> queue;
```

Conceptually:

```text
Producer
   ↓
Queue
   ↓
Consumer
```

This can reduce direct shared-memory contention.

---

# 49. Cache Coherence and Producer-Consumer

A producer-consumer system may look like:

```text
Producer Thread
      |
      v
BlockingQueue
      |
      v
Consumer Thread
```

The queue itself is concurrent and uses synchronization/atomic mechanisms internally.

The programmer should reason about the queue's documented thread-safety and memory semantics rather than manually reasoning about individual CPU cache lines.

---

# 50. Performance Rule of Thumb

A useful principle is:

> **The more frequently multiple cores modify the same cache lines, the more coherence traffic and contention can occur.**

Therefore prefer, when appropriate:

```text
Immutable Data
Thread Confinement
Partitioned State
Local Aggregation
Message Passing
```

over heavily shared mutable state.

---

# 51. Common Misconceptions

## Misconception 1

> CPU caches make Java variables unsafe.

Not directly.

Thread safety is governed by Java concurrency semantics and the JMM.

---

## Misconception 2

> Cache coherence means all Java operations are atomic.

False.

Coherence does not make:

```java
count++;
```

atomic.

---

## Misconception 3

> `volatile` means the value always comes directly from RAM.

False.

The JMM defines visibility and ordering guarantees; the JVM and CPU implement those semantics using appropriate mechanisms.

---

## Misconception 4

> Every CPU has one shared cache.

False.

Modern CPUs commonly have multiple cache levels with different sharing characteristics.

---

## Misconception 5

> L3 is always shared by every core.

Not necessarily.

Cache topology depends on the processor.

---

## Misconception 6

> False sharing means two threads access the same variable.

False.

That is true sharing.

False sharing occurs when independent variables occupy the same cache line.

---

## Misconception 7

> Cache coherence solves the Java Memory Model.

False.

The JMM is a language-level concurrency model.

---

# 52. Interview Mental Model

Remember the hierarchy:

```text
                CPU Core
                   |
               Registers
                   |
                  L1
                   |
                  L2
                   |
             Shared/Local L3
                   |
                  RAM
```

For multiple cores:

```text
Core 0 ── Cache ──┐
                  |
Core 1 ── Cache ──┼──→ Coherence Protocol
                  |
Core 2 ── Cache ──┘
```

And at the Java level:

```text
Java Code
    ↓
Java Memory Model
    ↓
JVM
    ↓
CPU Memory Ordering
    ↓
CPU Cache / Coherence
    ↓
Main Memory
```

---

# 53. Key Takeaways

1. CPU caches reduce the latency gap between CPU and main memory.
2. Modern CPUs typically have multiple cache levels.
3. L1 is generally smaller and faster than L2/L3.
4. L3 is often shared, but cache topology is CPU-dependent.
5. CPUs operate on cache lines rather than individual Java variables.
6. Cache lines are commonly 64 bytes, but this is architecture-dependent.
7. Cache hits are generally much cheaper than cache misses.
8. Temporal and spatial locality are important for performance.
9. Multiple cores can cache copies of the same memory location.
10. Cache coherence keeps cached copies of memory locations consistent according to the hardware protocol.
11. MESI is a useful conceptual cache-coherence protocol.
12. Cache coherence does not make compound operations atomic.
13. Cache coherence and memory ordering are different concepts.
14. The Java Memory Model defines the correctness model for Java concurrency.
15. `volatile`, locks, synchronization, and atomic variables provide Java-level concurrency semantics.
16. Repeated writes to shared cache lines can create cache-line ping-pong.
17. False sharing occurs when independent variables share the same cache line.
18. Thread confinement and immutable data can reduce cache-coherence traffic.
19. High contention on shared state can limit multicore scalability.
20. Virtual threads change task scheduling but do not eliminate CPU-cache and shared-memory concerns.

---

# 54. Interview Questions

## Basic

1. Why do CPUs have caches?
2. What is L1, L2, and L3 cache?
3. What is a cache hit?
4. What is a cache miss?
5. What is a cache line?
6. What is cache coherence?
7. Why is cache coherence needed in multicore CPUs?
8. What is the difference between stack and cache?
9. What is false sharing?
10. What is cache locality?

## Intermediate

1. Explain CPU cache hierarchy.
2. Why are cache lines important?
3. What is temporal locality?
4. What is spatial locality?
5. What happens when two cores modify the same variable?
6. What is MESI?
7. Explain Modified, Exclusive, Shared, and Invalid states.
8. What is cache-line ping-pong?
9. Why doesn't cache coherence make `count++` atomic?
10. What is the difference between cache coherence and memory consistency?

## SDE2 / Advanced

1. How does CPU cache behavior affect Java concurrency?
2. Why can highly shared counters become scalability bottlenecks?
3. Explain true sharing vs false sharing.
4. How does `AtomicLong` interact with cache coherence?
5. Why can `LongAdder` scale better under high contention?
6. How does `volatile` relate to CPU caches?
7. Why is "volatile reads directly from RAM" an incorrect explanation?
8. How does cache locality affect multithreaded performance?
9. How can thread confinement improve scalability?
10. How can excessive cache-line bouncing affect throughput?

## SDE3 / Deep Dive

1. Explain cache coherence from CPU core to main memory.
2. Explain the MESI protocol using a two-core example.
3. How does a write to a shared cache line propagate through the coherence system?
4. Why does false sharing cause performance degradation?
5. How would you identify false sharing in production?
6. How do CPU memory-ordering guarantees interact with the Java Memory Model?
7. Why is cache coherence insufficient to guarantee Java thread safety?
8. How can NUMA affect concurrent application performance?
9. How would you design a highly scalable counter for a 64-core machine?
10. How would you reduce cache-coherence traffic in a high-throughput backend service?

---

# 55. Final Mental Model

```text
                         CPU
                          |
             +------------+------------+
             |                         |
          Core 0                    Core 1
             |                         |
         Registers                 Registers
             |                         |
            L1                        L1
             |                         |
            L2                        L2
             |                         |
             +------------+------------+
                          |
                     L3 / LLC
                          |
                         RAM
```

For shared data:

```text
Thread A
   |
Core 0
   |
Cache Line
   |
   +--------- Coherence ---------+
                                 |
                              Core 1
                                 |
                              Thread B
```

At the Java level:

```text
Java Application
       ↓
Java Memory Model
       ↓
JVM
       ↓
CPU Memory Ordering
       ↓
Cache Coherence
       ↓
CPU Caches
       ↓
Main Memory
```

> **CPU caches make memory access fast by exploiting locality, while cache-coherence mechanisms allow multiple CPU cores to maintain a coherent view of shared memory. However, cache coherence does not provide Java-level atomicity or synchronization; Java programs must rely on the Java Memory Model, `volatile`, locks, atomic operations, and other concurrency mechanisms for correctness.**

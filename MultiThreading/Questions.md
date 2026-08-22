# Multithreading — Comprehensive Practice Questions

> A structured practice set covering Java concurrency from fundamentals to SDE3-level design and JVM internals.

---

## How to Use This Question Bank

Do not merely read the answers.

For every question, try to:

1. Explain the concept without notes.
2. Write Java code where applicable.
3. Explain the failure mode / edge cases.
4. Explain the performance implications.
5. Identify the appropriate concurrency primitive.
6. Explain how you would test or debug it in production.

### Difficulty

* 🟢 Basic — SDE1 fundamentals
* 🟡 Intermediate — Strong SDE1 / SDE2
* 🔴 Advanced — SDE2
* 🟣 Expert — SDE3 / senior-level reasoning

---

# 01. Fundamentals

### 🟢 1. What is a process and what is a thread?

Explain:

* Process
* Thread
* Address space
* Heap
* Stack
* OS resources
* Thread creation cost

### 🟢 2. What are the advantages of using multiple threads?

### 🟢 3. What are the disadvantages of multithreading?

Discuss:

* Context switching
* Synchronization overhead
* Race conditions
* Deadlocks
* Complexity

### 🟢 4. Explain the Java `Thread` lifecycle and all `Thread.State` values.

### 🟢 5. What are the different ways to create and execute a thread in Java?

Compare:

* Extending `Thread`
* Implementing `Runnable`
* `Callable`
* `ExecutorService`
* `CompletableFuture`
* Virtual threads

### 🟢 6. What is the difference between `start()` and `run()`?

### 🟢 7. What happens internally when `Thread.start()` is called?

### 🟢 8. What happens if `start()` is called twice on the same thread?

### 🟡 9. Explain `sleep()`, `yield()`, `join()`, and `park()`.

When would you use each?

### 🟡 10. What is a daemon thread?

What happens when all non-daemon threads terminate?

---

# 02. Concurrency Fundamentals

### 🟢 11. What is concurrency?

### 🟢 12. What is parallelism?

### 🟡 13. Explain concurrency vs parallelism with a real-world and CPU example.

### 🟢 14. What is shared mutable state?

Why is it dangerous?

### 🟢 15. What does thread-safe mean?

Give examples of:

* Thread-safe code
* Non-thread-safe code
* Conditionally thread-safe code

### 🟡 16. What is a race condition?

Write a Java example that demonstrates one.

### 🟡 17. What is a critical section?

How do you identify one in code?

### 🟡 18. Explain:

* Atomicity
* Visibility
* Ordering

Why are all three important?

### 🔴 19. Why is `count++` not thread-safe?

Explain what actually happens at the CPU/JVM level.

### 🔴 20. Can a race condition occur even when each individual operation is atomic?

Explain with an example.

---

# 03. Synchronization and Locks

### 🟢 21. What does the `synchronized` keyword do?

### 🟢 22. What is an intrinsic lock / monitor?

### 🟡 23. What is the difference between:

```java
synchronized void method()
```

and

```java
synchronized (lock) {
}
```

### 🟡 24. What object is locked when an instance method is synchronized?

What about a static synchronized method?

### 🟡 25. What does reentrancy mean?

Why is Java's intrinsic lock reentrant?

### 🟡 26. Can a synchronized method call another synchronized method on the same object?

Why doesn't it deadlock?

### 🟡 27. What is `ReentrantLock`?

Why would you choose it over `synchronized`?

### 🟡 28. Explain:

* `lock()`
* `unlock()`
* `tryLock()`
* `lockInterruptibly()`

### 🟡 29. Why must `unlock()` usually be placed inside `finally`?

### 🔴 30. Compare:

```text
synchronized
ReentrantLock
ReadWriteLock
StampedLock
```

When should each be used?

### 🔴 31. When can `ReadWriteLock` hurt performance instead of improving it?

### 🔴 32. What problem does `StampedLock` solve?

Explain optimistic reading.

### 🔴 33. Why is `StampedLock` not reentrant?

---

# 04. Atomic and Lock-Free Concurrency

### 🟢 34. What does `volatile` guarantee?

### 🟢 35. What does `volatile` NOT guarantee?

### 🟡 36. Why does `volatile int count` not make `count++` thread-safe?

### 🟡 37. When should you use `volatile`?

Give at least three examples.

### 🟢 38. What are Java atomic classes?

Explain:

* `AtomicInteger`
* `AtomicLong`
* `AtomicBoolean`
* `AtomicReference`

### 🟡 39. How does `AtomicInteger.incrementAndGet()` work conceptually?

### 🔴 40. What is CAS?

Explain:

```text
Compare-And-Swap
```

### 🔴 41. What is the ABA problem?

How can it affect CAS-based algorithms?

### 🔴 42. What does lock-free mean?

How is it different from:

* Blocking
* Wait-free
* Obstruction-free

### 🔴 43. When would you choose `AtomicLong` over `LongAdder`?

### 🔴 44. How does `LongAdder` improve performance under contention?

### 🔴 45. Why can `LongAdder.sum()` be unsuitable when you need an exact instantaneous value?

---

# 05. Thread Communication

### 🟢 46. Why do threads need communication mechanisms?

### 🟢 47. Explain:

```text
wait()
notify()
notifyAll()
```

### 🟡 48. Why must `wait()` / `notify()` be called while holding the object's monitor?

### 🟡 49. Why should `wait()` normally be used inside a `while` loop instead of an `if`?

### 🟡 50. What is a spurious wakeup?

### 🟡 51. What happens to the lock when a thread calls `wait()`?

### 🟡 52. What is the difference between:

```text
wait()
sleep()
park()
```

### 🟡 53. How does `Condition` improve upon `wait()/notify()`?

### 🟡 54. Implement a bounded Producer-Consumer system using:

1. `wait/notify`
2. `ReentrantLock + Condition`
3. `BlockingQueue`

Compare the three implementations.

### 🔴 55. Why is `BlockingQueue` generally preferred over manually implementing Producer-Consumer?

---

# 06. Interruption and Coordination

### 🟢 56. What is thread interruption?

### 🟡 57. Is `interrupt()` the same as killing a thread?

### 🟡 58. What happens when `interrupt()` is called on a thread blocked in:

* `sleep()`
* `wait()`
* `join()`

### 🟡 59. What should you do when catching `InterruptedException`?

Why is restoring the interrupt flag important?

### 🟡 60. Compare:

```text
interrupt()
join()
sleep()
yield()
park()
```

### 🔴 61. How would you implement cooperative cancellation of a long-running task?

### 🔴 62. How would you safely shut down a multithreaded application?

---

# 07. Executor Framework

### 🟢 63. Why should applications generally avoid manually creating threads for every task?

### 🟢 64. What is `Executor`?

### 🟢 65. What is `ExecutorService`?

### 🟡 66. Compare:

```text
execute()
submit()
```

### 🟡 67. What is the difference between `Runnable`, `Callable`, and `Future`?

### 🟡 68. Explain the lifecycle of an `ExecutorService`.

### 🟡 69. What is the difference between:

```text
shutdown()
shutdownNow()
awaitTermination()
```

### 🔴 70. Explain `ThreadPoolExecutor` internals.

You should know:

```text
corePoolSize
maximumPoolSize
keepAliveTime
workQueue
ThreadFactory
RejectedExecutionHandler
```

### 🔴 71. Explain how `ThreadPoolExecutor` decides whether to:

1. Create a new thread
2. Queue a task
3. Create another thread
4. Reject a task

### 🔴 72. What happens if an unbounded queue is used with a thread pool?

### 🔴 73. What is thread-pool starvation?

Give an example.

### 🔴 74. How do you size a thread pool for:

* CPU-bound tasks
* I/O-bound tasks
* Mixed workloads

### 🔴 75. What is `RejectedExecutionHandler`?

Explain the standard rejection policies.

### 🟡 76. What is `ScheduledExecutorService`?

### 🟡 77. What is `CompletionService`?

When is it better than collecting `Future`s manually?

---

# 08. Concurrent Collections

### 🟢 78. Why can't normal collections such as `HashMap` and `ArrayList` safely handle concurrent modifications?

### 🟡 79. Compare:

```text
Collections.synchronizedMap()
ConcurrentHashMap
```

### 🟡 80. Explain the important concurrency characteristics of `ConcurrentHashMap`.

### 🔴 81. How does `ConcurrentHashMap` achieve concurrency internally?

Explain at a high level rather than memorizing implementation details.

### 🔴 82. Why does `ConcurrentHashMap` not allow `null` keys and values?

### 🟡 83. Explain atomic compound operations such as:

```java
putIfAbsent()
computeIfAbsent()
compute()
merge()
replace()
```

### 🟡 84. When should you use `CopyOnWriteArrayList`?

### 🔴 85. Why is `CopyOnWriteArrayList` good for read-heavy workloads but bad for write-heavy workloads?

### 🟡 86. Compare:

```text
BlockingQueue
ConcurrentLinkedQueue
CopyOnWriteArrayList
ConcurrentHashMap
```

---

# 09. CompletableFuture and Async Programming

### 🟢 87. What problem does `CompletableFuture` solve?

### 🟡 88. Explain:

```java
runAsync()
supplyAsync()
```

### 🟡 89. Explain:

```text
thenApply()
thenAccept()
thenRun()
```

### 🟡 90. Explain:

```text
thenCompose()
thenCombine()
allOf()
anyOf()
```

### 🔴 91. What is the difference between `thenCompose()` and `thenCombine()`?

Give a real-world example.

### 🔴 92. How does `CompletableFuture` handle exceptions?

Explain:

```text
exceptionally()
handle()
whenComplete()
```

### 🔴 93. How would you implement timeout handling using `CompletableFuture`?

### 🔴 94. What happens if the default `ForkJoinPool` is used for blocking I/O operations?

### 🔴 95. Design an asynchronous API aggregation system using `CompletableFuture`.

Example:

```text
User Service
    ↓
 ┌──┼────┐
 ↓  ↓    ↓
Profile Orders Payments
 └──┼────┘
    ↓
 Response
```

Discuss timeout, failure, partial response, and cancellation.

---

# 10. Fork/Join and Parallelism

### 🟡 96. What problem does the Fork/Join framework solve?

### 🟡 97. What is `ForkJoinPool`?

### 🟡 98. Explain:

```text
RecursiveTask
RecursiveAction
```

### 🔴 99. What is work stealing?

Why does it improve parallel computation?

### 🔴 100. When should Fork/Join be used?

When should it NOT be used?

### 🔴 101. Explain the relationship between:

```text
CompletableFuture
ForkJoinPool
parallelStream()
```

---

# 11. Java Memory Model

### 🟡 102. What is the Java Memory Model?

Why do we need it?

### 🟡 103. What are:

```text
Heap
Thread Stack
CPU Registers
CPU Cache
Main Memory
```

from a concurrency perspective?

### 🔴 104. What is a happens-before relationship?

### 🔴 105. Explain the important happens-before rules involving:

* Program order
* Monitor unlock/lock
* `volatile`
* Thread start
* Thread termination
* `join()`

### 🔴 106. What is memory visibility?

Give an example where one thread cannot immediately observe another thread's update.

### 🔴 107. What is instruction reordering?

Why can it break seemingly correct concurrent code?

### 🔴 108. What are memory barriers/fences?

What problem do they solve?

### 🔴 109. What is safe publication?

List different ways to safely publish an object.

### 🔴 110. Explain why immutable objects are naturally easier to use safely across threads.

### 🟣 111. Explain Double-Checked Locking.

Why does the correct implementation require `volatile`?

---

# 12. Concurrency Problems

### 🟢 112. What is a deadlock?

### 🟡 113. Explain the four Coffman conditions for deadlock.

### 🟡 114. Write a Java program that produces a deadlock.

### 🟡 115. How can deadlocks be prevented?

### 🔴 116. How would you debug a deadlock in production?

### 🟡 117. What is livelock?

How is it different from deadlock?

### 🟡 118. What is starvation?

### 🔴 119. How can lock fairness help reduce starvation?

### 🟣 120. What is priority inversion?

How can it occur?

### 🔴 121. What is a thread leak?

How can thread leaks happen in a production application?

### 🔴 122. How would you diagnose a growing number of threads in production?

---

# 13. JVM, OS and CPU Internals

### 🟡 123. How are Java threads mapped to operating-system threads?

### 🟡 124. What happens when a Java thread is blocked on I/O?

### 🔴 125. What is a context switch?

Why is it expensive?

### 🔴 126. What information must be saved/restored during a context switch?

### 🔴 127. Explain CPU caches and cache coherence.

### 🔴 128. What is a cache line?

### 🔴 129. What is false sharing?

Give a Java example.

### 🟣 130. How can false sharing hurt the performance of atomic counters?

### 🟣 131. Explain what happens at a high level when two CPU cores concurrently update the same memory location.

### 🟣 132. Why can excessive locking hurt scalability even when the application is thread-safe?

---

# 14. Virtual Threads

### 🟡 133. What are virtual threads?

### 🟡 134. Compare platform threads and virtual threads.

### 🟡 135. What problem are virtual threads designed to solve?

### 🟡 136. Why can millions of virtual threads exist where millions of platform threads cannot?

### 🔴 137. Explain the relationship between:

```text
Virtual Thread
Carrier Thread
Scheduler
```

### 🔴 138. What happens when a virtual thread blocks on I/O?

### 🔴 139. What is pinning?

Why can pinning hurt virtual-thread scalability?

### 🔴 140. When should you NOT use virtual threads?

### 🔴 141. Do virtual threads make CPU-bound workloads faster?

Explain.

### 🟣 142. Compare virtual threads with traditional thread pools for a high-throughput REST API.

### 🟣 143. What is Structured Concurrency?

What problem is it trying to solve?

---

# 15. Concurrency Design Patterns

### 🟢 144. What makes a class thread-safe?

### 🟡 145. How does immutability simplify concurrent programming?

### 🟡 146. Why is stateless service design concurrency-friendly?

### 🟡 147. Explain the Producer-Consumer pattern.

### 🟡 148. Explain the Reader-Writer pattern.

### 🟡 149. Explain Thread-Per-Task architecture.

### 🔴 150. Explain Fan-Out / Fan-In.

Give a practical backend example.

### 🔴 151. Explain the Pipeline concurrency pattern.

### 🔴 152. Design a thread-safe singleton.

Compare different implementations.

---

# 16. Concurrency Performance

### 🟡 153. What is contention?

### 🟡 154. How does lock contention affect throughput?

### 🟡 155. What is the relationship between:

```text
Concurrency
Throughput
Latency
CPU utilization
```

### 🔴 156. Why does increasing the number of threads eventually reduce performance?

### 🔴 157. How would you identify the optimal thread-pool size?

### 🔴 158. What is backpressure?

Why is it important in concurrent systems?

### 🔴 159. What happens when producers are faster than consumers?

### 🔴 160. How would you design a system to prevent unbounded task accumulation?

### 🟣 161. How would you diagnose a concurrency-related performance regression in production?

Discuss:

* Metrics
* Thread dumps
* CPU
* GC
* Lock contention
* Queue size
* Latency

---

# 17. Testing and Debugging

### 🟡 162. Why is testing concurrent code difficult?

### 🟡 163. How can you reproduce a race condition reliably?

### 🟡 164. How would you test a thread-safe counter?

### 🟡 165. How would you test a Producer-Consumer implementation?

### 🔴 166. How would you test a concurrent cache?

Test:

* Concurrent reads
* Concurrent writes
* Expiration
* Eviction
* Duplicate computation

### 🔴 167. How do you detect a deadlock using a thread dump?

### 🔴 168. What information can you obtain from a Java thread dump?

### 🔴 169. How would you diagnose:

```text
CPU = 100%
Thread count = high
Latency = high
```

### 🔴 170. How would you diagnose:

```text
CPU = low
Thread count = high
Latency = high
```

### 🟣 171. How would you investigate intermittent race-condition bugs that cannot be reproduced locally?

---

# 18. Real-World Concurrency Problems

## Concurrent Counter

### 🟢 172. Implement a thread-safe counter using:

1. `synchronized`
2. `AtomicInteger`
3. `LongAdder`
4. `ReentrantLock`

Compare them.

---

## Thread-Safe Cache

### 🔴 173. Design a thread-safe in-memory cache supporting:

```text
get()
put()
remove()
TTL
LRU
maximum capacity
```

Discuss concurrency and eviction.

### 🟣 174. How would you prevent multiple threads from simultaneously loading the same missing cache entry?

---

## Rate Limiter

### 🔴 175. Implement a thread-safe rate limiter.

Compare:

```text
Fixed Window
Sliding Window
Token Bucket
Leaky Bucket
```

### 🟣 176. How would you make the rate limiter highly concurrent without using a single global lock?

---

## Inventory

### 🔴 177. Design a concurrent inventory system.

Requirements:

```text
addStock()
removeStock()
reserveStock()
releaseStock()
```

Prevent overselling.

### 🟣 178. How would you handle concurrent purchases of the same SKU?

---

## Task Scheduler

### 🔴 179. Design a concurrent task scheduler supporting:

```text
schedule()
cancel()
execute()
retry()
delay
```

### 🟣 180. How would you guarantee that the same task is not executed concurrently?

---

## Producer-Consumer System

### 🔴 181. Design a high-throughput Producer-Consumer system.

Discuss:

* Queue
* Worker threads
* Backpressure
* Retry
* Failure handling
* Shutdown
* Metrics

---

## Distributed Concurrency

### 🟣 182. Explain the difference between concurrency control inside one JVM and across multiple JVM instances.

### 🟣 183. How would you prevent two application instances from processing the same job?

### 🟣 184. Compare:

```text
Local Lock
Database Lock
Redis Distributed Lock
Kafka Partitioning
Optimistic Locking
```

### 🟣 185. How would you implement idempotency for concurrently processed payment requests?

### 🟣 186. How would you guarantee that two concurrent requests cannot modify the same financial record incorrectly?

---

# 19. SDE2 / SDE3 Scenario Questions

### 🔴 187. Your API latency suddenly increases after increasing the thread-pool size. Why?

### 🔴 188. Your service has 500 threads but CPU utilization is only 20%. What could be happening?

### 🔴 189. CPU is 100%, thread count is 2,000, and request latency is increasing. How would you investigate?

### 🔴 190. A service occasionally hangs for several minutes and then recovers. How would you investigate?

### 🔴 191. A production service has thousands of blocked threads waiting for database connections. What is happening?

### 🔴 192. Your application has a fixed thread pool of 100 threads and suddenly receives 100,000 requests. What happens?

### 🔴 193. A `CompletableFuture` pipeline becomes extremely slow under production load. What would you investigate?

### 🟣 194. Your application uses `parallelStream()` and production performance becomes worse. Why?

### 🟣 195. A `ConcurrentHashMap` is thread-safe, but your business logic is still producing incorrect results. How is that possible?

### 🟣 196. Your service uses `AtomicInteger`, but throughput is poor under heavy contention. What alternatives could you consider?

### 🟣 197. A virtual-thread-based service performs worse than the platform-thread implementation. What could be wrong?

### 🟣 198. Design a highly concurrent payment-processing service.

Discuss:

```text
Request concurrency
Idempotency
Thread safety
Database concurrency
Kafka
Retries
Ordering
Locks
Timeouts
Backpressure
Failure handling
Observability
```

### 🟣 199. Design a concurrent order-processing system capable of handling millions of requests.

Discuss:

```text
API
Thread model
Queue
Workers
Database
Partitioning
Idempotency
Concurrency control
Backpressure
Scaling
Failure recovery
```

### 🟣 200. Design a concurrency model for a high-throughput distributed backend service.

You should be able to justify:

```text
Platform vs Virtual Threads
Thread Pool Size
Queue Type
Locking Strategy
Atomic Variables
Concurrent Collections
Async Programming
Backpressure
Timeouts
Cancellation
Observability
```

---

# 20. Must-Code Problems

These are the coding exercises you should actually implement rather than only explain.

### 🟢 201. Thread-safe Counter

Implement using:

* `synchronized`
* `AtomicInteger`
* `LongAdder`

### 🟢 202. Print Odd and Even Numbers Using Two Threads

### 🟡 203. Producer-Consumer Using `wait/notify`

### 🟡 204. Producer-Consumer Using `BlockingQueue`

### 🟡 205. Thread-Safe Singleton

Implement two different approaches.

### 🟡 206. Concurrent Task Executor

Build a simplified thread pool.

### 🔴 207. Thread-Safe LRU Cache

Support:

```text
get()
put()
remove()
```

### 🔴 208. TTL Cache

Support expiration and concurrent access.

### 🔴 209. Concurrent Rate Limiter

Implement Token Bucket.

### 🔴 210. Concurrent Inventory

Prevent overselling under concurrent requests.

### 🔴 211. Deadlock Demonstration and Prevention

Create a deadlock and then fix it.

### 🔴 212. CompletableFuture API Aggregator

Fan out to multiple services and combine results.

### 🔴 213. Concurrent Task Scheduler

Support delayed execution and cancellation.

### 🟣 214. Concurrent Job Queue

Support:

```text
submit
retry
cancel
worker scaling
backpressure
graceful shutdown
```

### 🟣 215. Distributed Idempotent Payment Processor

Design the concurrency model and implement the critical sections.

---

# 21. Final Interview Drill

Before considering Java concurrency "interview ready", you should be able to answer these without preparation:

### Round 1 — Fundamentals

* What is concurrency?
* What is parallelism?
* What is a race condition?
* What is thread safety?
* What is atomicity?
* What is visibility?
* What is ordering?

### Round 2 — Java Concurrency

* `synchronized` vs `ReentrantLock`
* `volatile` vs `AtomicInteger`
* `wait()` vs `sleep()`
* `notify()` vs `notifyAll()`
* `Runnable` vs `Callable`
* `execute()` vs `submit()`
* `Future` vs `CompletableFuture`
* `ConcurrentHashMap` vs synchronized map
* `BlockingQueue` vs normal queue
* `AtomicLong` vs `LongAdder`

### Round 3 — JVM

* Java Memory Model
* Happens-before
* Memory visibility
* Instruction reordering
* Safe publication
* Double-Checked Locking
* CPU cache
* Cache coherence
* False sharing
* Context switching

### Round 4 — Advanced

* CAS
* ABA problem
* Lock-free programming
* Deadlock
* Livelock
* Starvation
* Priority inversion
* Backpressure
* Work stealing
* Virtual threads
* Structured concurrency

### Round 5 — SDE2/SDE3

Be able to design:

1. Thread-safe cache
2. Concurrent counter
3. Rate limiter
4. Producer-consumer system
5. Task scheduler
6. Concurrent inventory system
7. API aggregation system
8. Concurrent payment processor
9. Distributed job processor
10. High-throughput backend concurrency architecture

---

# Coverage Checklist

Use this as the final validation that your practice actually covers the roadmap.

| Area                         | Covered By |
| ---------------------------- | ---------- |
| Processes & Threads          | Q1–10      |
| Concurrency & Parallelism    | Q11–20     |
| Synchronization              | Q21–33     |
| `volatile` & Atomic          | Q34–45     |
| Thread Communication         | Q46–55     |
| Interruption & Coordination  | Q56–62     |
| Executor Framework           | Q63–77     |
| Concurrent Collections       | Q78–86     |
| CompletableFuture            | Q87–95     |
| Fork/Join                    | Q96–101    |
| Java Memory Model            | Q102–111   |
| Deadlock/Livelock/Starvation | Q112–122   |
| JVM/OS/CPU                   | Q123–132   |
| Virtual Threads              | Q133–143   |
| Design Patterns              | Q144–152   |
| Performance                  | Q153–161   |
| Testing & Debugging          | Q162–171   |
| Real-World Concurrency       | Q172–186   |
| SDE2/SDE3 Scenarios          | Q187–200   |
| Coding Problems              | Q201–215   |

---

# Recommended Practice Order

Do **not** attempt all 215 questions sequentially.

Use three passes.

## Pass 1 — Foundation

Complete:

```text
1–20
21–45
46–62
63–86
```

Goal: understand Java's concurrency primitives.

---

## Pass 2 — Advanced Java Concurrency

Complete:

```text
87–111
112–143
144–171
```

Goal: understand JMM, JVM behavior, async programming, virtual threads and performance.

---

## Pass 3 — Interview / Engineering

Complete:

```text
172–215
```

Goal: convert knowledge into implementation and system-design ability.

---

# Final Mastery Test

You are ready for an SDE2-level concurrency interview when you can take an unfamiliar concurrency problem and systematically answer:

```text
1. What state is shared?
2. Who can modify it?
3. What race condition can occur?
4. What must be atomic?
5. What must be visible?
6. What ordering guarantees are required?
7. Do we need a lock?
8. Can we use an atomic variable?
9. Can we make the object immutable?
10. What is the contention level?
11. What happens under high load?
12. What happens when workers are slower than producers?
13. Where is backpressure applied?
14. What happens when a thread fails?
15. How is cancellation handled?
16. How is shutdown handled?
17. Can this deadlock?
18. Can this starve?
19. Can this leak threads/resources?
20. How do we test it?
21. How do we debug it in production?
22. How does it behave across multiple JVM instances?
```

If you can consistently reason through those **22 questions**, you are no longer just memorizing Java multithreading APIs—you are thinking about concurrency at the **SDE2/SDE3 engineering level**.

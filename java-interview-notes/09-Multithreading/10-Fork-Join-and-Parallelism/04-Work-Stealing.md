# Work-Stealing

## 1. Overview

**Work-stealing** is a scheduling technique used by the Java `ForkJoinPool` to efficiently distribute tasks among worker threads.

The basic idea is simple:

> When a worker thread runs out of work, it tries to take ("steal") work from another worker's task queue.

Instead of maintaining only one shared queue:

```text
                 Shared Queue
                     |
          ┌──────────┼──────────┐
          ↓          ↓          ↓
       Worker 1   Worker 2   Worker 3
```

Fork/Join uses a model based primarily on **worker-local queues**:

```text
Worker 1              Worker 2              Worker 3
┌────────────┐        ┌────────────┐        ┌────────────┐
│ Task │ Task│        │ Task │ Task│        │ Task │ Task│
└────────────┘        └────────────┘        └────────────┘
```

If Worker 1 finishes its own work:

```text
Worker 1
   ↓
No local work
   ↓
Steal work
   ↓
Worker 2's queue
```

This helps keep workers busy and improves CPU utilization.

---

# 2. Why Work-Stealing Is Needed

Consider four worker threads:

```text
Worker 1 → 10 tasks
Worker 2 → 10 tasks
Worker 3 → 2 tasks
Worker 4 → 2 tasks
```

Eventually:

```text
Worker 3 → idle
Worker 4 → idle
```

while:

```text
Worker 1 → still busy
Worker 2 → still busy
```

Without work-stealing:

```text
CPU cores
├── Core 1 → busy
├── Core 2 → busy
├── Core 3 → idle
└── Core 4 → idle
```

With work-stealing:

```text
Worker 3 → steal from Worker 1
Worker 4 → steal from Worker 2
```

Now:

```text
CPU cores
├── Core 1 → busy
├── Core 2 → busy
├── Core 3 → useful work
└── Core 4 → useful work
```

The goal is better **load balancing**.

---

# 3. Work-Stealing Mental Model

Remember:

```text
Each worker has its own work
             ↓
Worker finishes local work
             ↓
Worker becomes idle
             ↓
Worker looks for another worker
             ↓
Steals available work
             ↓
Executes stolen task
```

The important point is:

> Workers don't wait unnecessarily when useful work exists elsewhere.

---

# 4. ForkJoinPool and Work-Stealing

`ForkJoinPool` is designed around work-stealing.

Conceptually:

```text
                    ForkJoinPool
                         |
        ┌────────────────┼────────────────┐
        ↓                ↓                ↓
     Worker 1         Worker 2         Worker 3
        |                |                |
    Local Queue      Local Queue      Local Queue
```

A worker primarily processes tasks from its own queue.

When it has no useful local work:

```text
Worker 1
    |
    ↓
Local queue empty
    |
    ↓
Find another worker
    |
    ↓
Steal task
    |
    ↓
Execute task
```

---

# 5. Worker-Local Queues

A key feature of Fork/Join is that workers maintain task queues rather than putting every task into one central queue.

Conceptually:

```text
Worker 1
┌─────────────────────┐
│ A │ B │ C │ D │ E   │
└─────────────────────┘

Worker 2
┌─────────────────────┐
│ F │ G │ H           │
└─────────────────────┘

Worker 3
┌─────────────────────┐
│ I │ J │ K │ L       │
└─────────────────────┘
```

This reduces contention around a single global work queue.

---

# 6. Why Local Queues Help

Imagine hundreds of worker threads constantly accessing one shared queue:

```text
                Shared Queue
                     |
       ┌─────────────┼─────────────┐
       ↓             ↓             ↓
    Worker 1      Worker 2      Worker 3
       ↓             ↓             ↓
    Worker 4      Worker 5      Worker 6
```

Every worker may need synchronization when accessing the queue.

This can create:

```text
Contention
   ↓
Locking / coordination
   ↓
Less scalability
```

Worker-local queues reduce the need for all workers to coordinate through one central queue.

---

# 7. What Does a Worker Do?

A simplified worker lifecycle looks like:

```text
             Worker starts
                  |
                  ↓
          Check local queue
                  |
             ┌────┴────┐
             ↓         ↓
          Has work   No work
             |         |
             ↓         ↓
          Execute    Attempt steal
                       |
                 ┌─────┴─────┐
                 ↓           ↓
              Success      Failure
                 |           |
                 ↓           ↓
             Execute      Continue
                            searching /
                            wait
```

This process repeats throughout the worker's lifetime.

---

# 8. Where Do Tasks Come From?

Tasks can be created recursively.

For example:

```java
left.fork();
```

A worker processing a parent task can create another task.

Conceptually:

```text
Worker 1
   |
   ↓
Parent Task
   |
   ├── Left Task
   |
   └── Right Task
```

The new tasks become available to the Fork/Join scheduling system.

Other workers may eventually steal tasks that they did not create themselves.

---

# 9. Work-Stealing With RecursiveTask

Consider:

```java
class SumTask extends RecursiveTask<Long> {

    @Override
    protected Long compute() {

        if (smallEnough()) {
            return calculate();
        }

        SumTask left = createLeftTask();
        SumTask right = createRightTask();

        left.fork();

        long rightResult = right.compute();

        long leftResult = left.join();

        return leftResult + rightResult;
    }
}
```

Suppose Worker 1 executes the parent.

```text
Worker 1
    |
    ↓
Parent Task
    |
    ├── Left Task
    └── Right Task
```

Worker 1 forks the left task:

```text
Worker 1
    |
    ├── Left Task → available for execution
    |
    └── Right Task → current worker
```

Worker 1 computes the right task.

Another worker can potentially steal the left task:

```text
Worker 1
    ↓
Compute Right

Worker 2
    ↓
Steal Left
```

This is the core interaction between recursive task decomposition and work-stealing.

---

# 10. Why Work-Stealing Works Well With Recursive Tasks

Recursive algorithms naturally create many smaller tasks.

For example:

```text
                    Root
                     |
              ┌──────┴──────┐
              ↓             ↓
             A              B
           /   \          /   \
          C     D        E     F
         / \   / \      / \   / \
        ...   ...      ...   ...
```

Some branches may finish faster than others.

Without dynamic load balancing:

```text
Worker 1 → branch A → busy
Worker 2 → branch B → idle
```

With work-stealing:

```text
Worker 2 → branch B → finished
Worker 2 → steal task from Worker 1
```

This is particularly valuable for irregular workloads.

---

# 11. Load Balancing

One of the major goals of work-stealing is **dynamic load balancing**.

Suppose:

```text
Task A = expensive
Task B = cheap
Task C = cheap
Task D = expensive
```

Static assignment could result in:

```text
Worker 1 → A + B
Worker 2 → C + D
```

and one worker may finish much earlier.

Work-stealing can dynamically redistribute available tasks.

Conceptually:

```text
Before:

Worker 1 → A B C D
Worker 2 → -

After stealing:

Worker 1 → A B
Worker 2 → C D
```

The exact scheduling behavior is implementation-dependent, but the principle is dynamic redistribution of available work.

---

# 12. Work-Stealing vs Work-Sharing

These concepts are worth distinguishing.

## Work-Sharing

A worker actively pushes work to other workers.

```text
Worker 1
   |
   ├── Task A
   ├── Task B
   └── Task C
        ↓
   distribute
        ↓
Worker 2 / Worker 3
```

## Work-Stealing

Workers primarily manage their own work.

An idle worker looks for work elsewhere:

```text
Worker 2
   |
   ↓
No local work
   |
   ↓
Steal from Worker 1
```

The distinction is:

```text
Work-sharing
    ↓
"Give work away"

Work-stealing
    ↓
"I need work, so I'll take some"
```

---

# 13. Why Work-Stealing Can Scale Better

A centralized queue can become a coordination bottleneck:

```text
              Global Queue
             /     |      \
            /      |       \
         Worker Worker   Worker
```

With worker-local queues:

```text
Worker 1 → Local Queue
Worker 2 → Local Queue
Worker 3 → Local Queue
Worker 4 → Local Queue
```

Workers mostly operate independently.

Only idle workers need to search for additional work.

This reduces unnecessary global coordination.

---

# 14. Deque Concept

Fork/Join worker queues can be thought of as **double-ended queues (deques)**.

Conceptually:

```text
             Worker Queue

     Local end                 Steal end
        ↓                         ↓
   ┌─────────────────────────────────┐
   │ A │ B │ C │ D │ E │ F │ G │ H │
   └─────────────────────────────────┘
```

A worker primarily works with tasks near one end of its deque.

A stealing worker accesses work from the opposite side.

The exact implementation details are more sophisticated, but this model is useful for understanding why concurrent access can be efficient.

---

# 15. Why Two Ends?

Using opposite ends helps reduce interference between:

```text
Owner worker
```

and:

```text
Stealing worker
```

Conceptually:

```text
Owner
  ↓
[A][B][C][D][E][F]
                   ↑
                Stealer
```

The owner and thief can operate on different ends of the deque.

This design helps reduce contention compared with multiple workers fighting over the exact same queue position.

---

# 16. Work-Stealing Is Not Free

Work-stealing has overhead.

A worker needs to:

```text
Become idle
    ↓
Search for work
    ↓
Select another worker
    ↓
Attempt to steal
    ↓
Synchronize appropriately
    ↓
Obtain task
    ↓
Execute task
```

If tasks are extremely small:

```text
Task execution
      <
Stealing + scheduling overhead
```

then work-stealing may not provide a performance benefit.

This is another reason why task granularity matters.

---

# 17. Task Granularity

Suppose:

```text
Task execution = 1 microsecond
```

and scheduling/stealing overhead is significant relative to that.

Creating and stealing huge numbers of tiny tasks can be inefficient.

Instead:

```text
Large workload
     ↓
reasonable subdivision
     ↓
sufficiently large tasks
     ↓
parallel execution
```

The goal is to balance:

```text
Parallelism
     vs
Task overhead
```

---

# 18. Load Imbalance

Consider:

```text
Worker 1 → 100 tasks
Worker 2 → 10 tasks
Worker 3 → 10 tasks
Worker 4 → 10 tasks
```

Without work-stealing:

```text
Worker 2 → finishes early
Worker 3 → finishes early
Worker 4 → finishes early
Worker 1 → still busy
```

With work-stealing:

```text
Worker 2 → steals
Worker 3 → steals
Worker 4 → steals
```

This can reduce the time spent with idle workers.

---

# 19. Uneven Recursive Workloads

Work-stealing is especially valuable when tasks don't all take the same amount of time.

Example:

```text
Task A → 100 ms
Task B → 5 ms
Task C → 20 ms
Task D → 80 ms
```

Static partitioning may create poor load balance.

Dynamic stealing allows workers that finish early to help process remaining work.

---

# 20. Fork/Join Pool Parallelism

`ForkJoinPool` has a **parallelism level** representing the target number of worker threads used for parallel execution.

You can create a pool explicitly:

```java
ForkJoinPool pool =
        new ForkJoinPool(4);
```

Conceptually:

```text
ForkJoinPool
     |
 ┌───┼───┬───┐
 ↓   ↓   ↓   ↓
 W1  W2  W3  W4
```

This does not mean exactly four threads will necessarily exist at every moment under every circumstance; the pool manages worker threads according to its scheduling and workload behavior.

---

# 21. Parallelism vs Number of Tasks

Suppose:

```text
Parallelism = 4
```

and:

```text
Tasks = 10,000
```

You do **not** get 10,000 simultaneously running threads.

Instead:

```text
10,000 tasks
      ↓
ForkJoinPool
      ↓
~4-way worker parallelism
      ↓
tasks executed over time
```

Work-stealing determines how workers obtain available tasks.

---

# 22. Work-Stealing and CPU Utilization

For CPU-bound workloads, the goal is approximately:

```text
CPU cores
    ≈
useful worker parallelism
```

For example:

```text
8 CPU cores
    ↓
reasonable parallel workload
    ↓
workers continuously have useful work
    ↓
high CPU utilization
```

But CPU utilization alone does not guarantee good performance.

You also need to consider:

* cache behavior
* memory bandwidth
* synchronization
* task overhead
* contention
* algorithmic efficiency

---

# 23. Work-Stealing and Cache Locality

A worker processing its own tasks may benefit from locality.

For example:

```text
Worker
  ↓
Local tasks
  ↓
Related data
  ↓
Better cache locality
```

Stealing can sometimes reduce locality because the stolen task may operate on data that was previously associated with another worker.

Therefore, work-stealing is a trade-off:

```text
Load balancing
      vs
Data locality
```

Good task decomposition can help minimize this cost.

---

# 24. Work-Stealing and False Sharing

Concurrent worker queues and scheduling structures must be carefully implemented to avoid unnecessary cache contention.

At the CPU level:

```text
Core 1 cache
      ↕
Cache coherence
      ↕
Core 2 cache
```

If frequently modified data shares cache lines unnecessarily, performance can suffer.

This topic becomes important when studying:

```text
CPU caches
Cache lines
Cache coherence
False sharing
```

These concepts are covered later in the **JVM/OS/CPU Internals** section.

---

# 25. Work-Stealing and Blocking

Work-stealing is designed to keep workers busy with tasks.

But consider:

```java
compute() {
    databaseCall();
}
```

If many workers block:

```text
Worker 1 → blocked
Worker 2 → blocked
Worker 3 → blocked
Worker 4 → blocked
```

there may be insufficient workers available to execute other tasks.

Work-stealing cannot magically make a blocked worker execute useful CPU work.

Therefore:

> Fork/Join is primarily intended for workloads where workers can make useful progress rather than spending significant time blocked.

---

# 26. Work-Stealing vs Traditional Thread Pool

### Traditional ThreadPoolExecutor

Conceptually:

```text
                  Shared Queue
                       |
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
      Worker 1       Worker 2       Worker 3
```

### ForkJoinPool

Conceptually:

```text
Worker 1 → Local Queue
Worker 2 → Local Queue
Worker 3 → Local Queue
      \       |       /
       \      |      /
        Work Stealing
```

Neither model is universally better.

The right choice depends on workload characteristics.

---

# 27. Work-Stealing vs ExecutorService

| Characteristic               | General Executor      | Fork/Join      |
| ---------------------------- | --------------------- | -------------- |
| General task execution       | Excellent             | Good           |
| Recursive decomposition      | Manual                | Excellent      |
| Work-stealing                | Not the primary model | Core mechanism |
| CPU-bound divide-and-conquer | Good                  | Excellent      |
| Dynamic load balancing       | Queue-based           | Work-stealing  |
| Fine-grained recursive tasks | Less specialized      | Excellent      |
| Blocking application tasks   | Often suitable        | Requires care  |
| Typical abstraction          | `ExecutorService`     | `ForkJoinPool` |

---

# 28. Work-Stealing and `CompletableFuture`

`CompletableFuture` can use a Fork/Join-based common pool when an async operation does not explicitly specify an executor.

For example:

```java
CompletableFuture
        .supplyAsync(() -> performTask());
```

The exact executor behavior depends on the API being used and whether a custom executor is supplied.

You can explicitly provide an executor:

```java
CompletableFuture
        .supplyAsync(
                () -> performTask(),
                customExecutor
        );
```

This distinction is important in production systems because you generally want to understand **which executor is actually running your asynchronous work**.

---

# 29. Work-Stealing and Parallel Streams

Java parallel streams commonly rely on Fork/Join infrastructure.

For example:

```java
numbers
    .parallelStream()
    .map(this::process)
    .toList();
```

Conceptually:

```text
Parallel Stream
      ↓
Task decomposition
      ↓
Fork/Join infrastructure
      ↓
Worker-local tasks
      ↓
Work stealing
      ↓
Parallel execution
```

This is why understanding work-stealing helps you understand what can happen underneath `parallelStream()`.

---

# 30. Common Misconception

### Misconception

> "Work-stealing means every thread constantly steals tasks."

Incorrect.

Workers primarily execute their own available work.

Stealing becomes relevant when a worker has insufficient local work.

Conceptually:

```text
Worker has local work?
        |
   ┌────┴────┐
   ↓         ↓
  YES        NO
   |         |
Execute    Try steal
```

---

# 31. Common Misconception

### Misconception

> "Work-stealing guarantees perfect load balancing."

It does not.

It is a dynamic load-balancing strategy, but real workloads can still experience:

* uneven task costs
* poor task granularity
* contention
* blocking
* cache effects
* insufficient parallelism

Work-stealing attempts to improve utilization; it does not guarantee perfect distribution.

---

# 32. Common Misconception

### Misconception

> "More stealing always improves performance."

Incorrect.

Stealing itself has a cost.

If workers frequently steal tiny tasks:

```text
Too much stealing
      ↓
Scheduling overhead
      ↓
Lower efficiency
```

The objective is not maximum stealing.

The objective is:

> **Efficiently keep workers supplied with useful work.**

---

# 33. Example: Uneven Work

Suppose:

```text
Task A → 100 units
Task B → 100 units
Task C → 5 units
Task D → 5 units
```

Initial distribution:

```text
Worker 1 → A
Worker 2 → B
Worker 3 → C
Worker 4 → D
```

Workers 3 and 4 finish quickly.

With work-stealing:

```text
Worker 3 → steal additional work
Worker 4 → steal additional work
```

The remaining workload can be processed sooner.

---

# 34. Example: Recursive Tree

Consider:

```text
                    Root
                  /      \
                 A        B
               /  \      /  \
              C    D    E    F
             / \  / \  / \  / \
            ... ... ... ... ...
```

Multiple workers can process different branches.

For example:

```text
Worker 1 → A
Worker 2 → B
Worker 3 → C
Worker 4 → D
```

When Worker 3 completes:

```text
Worker 3
    ↓
No local work
    ↓
Steal E
    ↓
Process E
```

This dynamic redistribution is one of the major strengths of Fork/Join.

---

# 35. Work-Stealing Algorithm — High-Level

A simplified algorithm looks like:

```text
workerLoop():

    while poolIsRunning():

        task = getLocalTask()

        if task != null:
            execute(task)
            continue

        victim = chooseAnotherWorker()

        task = stealFrom(victim)

        if task != null:
            execute(task)
        else:
            continue searching / waiting
```

This is a **conceptual model**, not the exact JDK implementation.

The real `ForkJoinPool` implementation contains sophisticated scheduling, synchronization, worker-management, and queue-management logic.

---

# 36. Important JDK Implementation Concepts

For deeper study, you should eventually understand these concepts:

```text
ForkJoinPool
     |
     ├── Worker threads
     ├── Work queues
     ├── Task scheduling
     ├── Work stealing
     ├── Pool parallelism
     ├── Worker lifecycle
     └── Compensation for blocking scenarios
```

The exact implementation details vary across JDK releases, so implementation-level notes should always be tied to the specific Java version being studied.

---

# 37. Work-Stealing and `asyncMode`

`ForkJoinPool` has an optional asynchronous mode:

```java
new ForkJoinPool(
        parallelism,
        factory,
        handler,
        true
);
```

The final boolean controls `asyncMode`.

At a high level, this affects the scheduling order of locally submitted tasks.

The default Fork/Join scheduling behavior is optimized for the typical recursive fork/join workload, while asynchronous mode can be useful for event-style tasks where strict LIFO-style processing is not desirable.

This is an advanced topic and should not be enabled without understanding the workload.

---

# 38. Performance Trade-offs

Work-stealing provides several benefits:

```text
Benefits
--------
Dynamic load balancing
Good CPU utilization
Reduced centralized queue contention
Works well with recursive tasks
Handles irregular workloads well
```

But there are costs:

```text
Costs
-----
Stealing overhead
Queue management overhead
Synchronization
Cache effects
Task scheduling overhead
Potentially poor behavior with blocking tasks
```

Therefore:

```text
Performance =
Algorithm
+ Task Granularity
+ Scheduling
+ CPU
+ Cache
+ Memory
+ Contention
```

---

# 39. When Work-Stealing Is a Good Fit

Work-stealing is especially useful when:

* tasks are CPU-bound
* tasks can be recursively decomposed
* task execution times vary
* there are many independent subtasks
* work can be processed concurrently
* the workload is large enough to justify task scheduling

Examples:

```text
Parallel sorting
Parallel searching
Array processing
Recursive calculations
Tree algorithms
Graph algorithms
Numerical computation
```

---

# 40. When It Is a Poor Fit

Be cautious when:

* tasks are primarily blocking
* tasks are extremely small
* tasks require heavy synchronization
* workload cannot be decomposed
* shared state dominates the computation
* strong ordering requirements exist
* the workload has poor parallelism

---

# 41. Work-Stealing Mental Model for Interviews

Remember this:

```text
                  ForkJoinPool
                       |
        ┌──────────────┼──────────────┐
        ↓              ↓              ↓
     Worker 1       Worker 2       Worker 3
        |              |              |
     Local Q        Local Q        Local Q
        |              |              |
        ↓              ↓              ↓
      Tasks           Tasks           Tasks
                       ↑
                       |
                Worker becomes idle
                       |
                       ↓
                Steal available work
                       |
                       ↓
                   Execute
```

The most important sentence:

> **A worker that runs out of local work can steal tasks from another worker's queue, allowing Fork/Join to dynamically balance work across workers.**

---

# 42. Relationship With Fork/Join Concepts

The concepts you have studied so far connect like this:

```text
Fork/Join Framework
        |
        ↓
RecursiveTask / RecursiveAction
        |
        ↓
Recursive Task Decomposition
        |
        ↓
fork()
        |
        ↓
ForkJoinPool
        |
        ↓
Worker-local Queues
        |
        ↓
Work-Stealing
        |
        ↓
Dynamic Load Balancing
```

This is the complete mental model.

---

# 43. Key Takeaways

1. Work-stealing is a dynamic task scheduling technique.

2. `ForkJoinPool` is built around work-stealing.

3. Workers maintain local task queues.

4. Workers primarily process their own tasks.

5. An idle worker can steal work from another worker.

6. Work-stealing improves dynamic load balancing.

7. It is especially effective for recursive divide-and-conquer workloads.

8. Worker-local queues reduce dependence on a single global queue.

9. Work-stealing is not free; stealing has overhead.

10. Very small tasks can make work-stealing inefficient.

11. Work-stealing does not guarantee perfect load balancing.

12. Blocking tasks can reduce the effectiveness of a Fork/Join pool.

13. Cache locality can be affected when work is stolen.

14. Task granularity is critical to performance.

15. Fork/Join and work-stealing are primarily optimized for CPU-oriented parallel workloads.

---

# 44. Interview Questions

## Basic

1. What is work-stealing?
2. Why is work-stealing used in Fork/Join?
3. What is a worker-local queue?
4. What happens when a worker runs out of work?
5. What is a thief worker?
6. What is a victim worker?
7. How does work-stealing improve load balancing?
8. What is the relationship between `ForkJoinPool` and work-stealing?

## Intermediate

1. How does work-stealing differ from a shared global queue?
2. Why does Fork/Join use worker-local queues?
3. Why is work-stealing useful for recursive tasks?
4. What happens when task execution times are highly uneven?
5. Why can excessive stealing hurt performance?
6. How does task granularity affect work-stealing?
7. Why can blocking tasks be problematic in Fork/Join?
8. How does work-stealing relate to parallel streams?
9. How does `CompletableFuture` potentially interact with Fork/Join?
10. What is the difference between work-sharing and work-stealing?

## SDE2 / Advanced

1. Explain the execution lifecycle of a Fork/Join worker.
2. Explain how a `RecursiveTask` can create work that another worker steals.
3. Why are deques useful for work-stealing?
4. Why do owner and thief workers access different ends of the deque?
5. How does work-stealing handle uneven task execution times?
6. What factors determine whether work-stealing improves performance?
7. How would you diagnose poor CPU utilization in a Fork/Join application?
8. How would you choose task granularity?
9. How can blocking operations affect Fork/Join workers?
10. When would you choose `ThreadPoolExecutor` instead of `ForkJoinPool`?

## SDE3 / Deep Understanding

1. Explain work-stealing from the application level down to worker scheduling.
2. Why does Fork/Join prefer worker-local queues over a centralized queue?
3. How does work-stealing reduce load imbalance?
4. What are the trade-offs between load balancing and cache locality?
5. How can false sharing affect concurrent worker structures?
6. Why does excessive task decomposition reduce performance?
7. How would you design a work-stealing-based execution model?
8. How would you benchmark stealing overhead?
9. How would you investigate a Fork/Join workload where CPU utilization is low despite many tasks?
10. How do task granularity, worker parallelism, cache locality, and memory bandwidth interact?

---

# 45. One-Line Interview Summary

> **Work-stealing is a dynamic scheduling strategy used by `ForkJoinPool` in which workers primarily execute tasks from their own queues and idle workers steal available tasks from other workers, improving load balancing and CPU utilization for fine-grained parallel workloads.**

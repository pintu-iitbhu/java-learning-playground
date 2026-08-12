# Fork/Join Framework

## 1. Overview

The **Fork/Join Framework** is a Java concurrency framework designed for executing tasks that can be recursively divided into smaller subtasks and then combined to produce a final result.

It is primarily useful for **CPU-bound, divide-and-conquer algorithms**.

The core idea is:

```text
                    Large Task
                        |
                  ┌─────┴─────┐
                  ↓           ↓
               Task A       Task B
                / \          / \
               ↓   ↓        ↓   ↓
              A1   A2      B1   B2
               \   /        \   /
                \ /          \ /
                 ↓            ↓
              Result A      Result B
                  \          /
                   \        /
                    ↓      ↓
                    Final Result
```

The framework is built around:

* `ForkJoinPool`
* `ForkJoinTask`
* `RecursiveTask`
* `RecursiveAction`
* Work-stealing

---

# 2. Why Fork/Join Exists

Traditional thread creation has significant overhead.

For example:

```java
new Thread(() -> {
    // task
}).start();
```

Creating large numbers of threads can lead to:

* excessive memory usage
* context switching
* scheduling overhead
* poor CPU utilization
* difficult thread management

A thread pool improves this:

```text
Application
     |
     ↓
Thread Pool
     |
 ┌───┼───┐
 ↓   ↓   ↓
T1  T2  T3
```

However, some workloads have a special characteristic:

> A large task can be recursively broken into smaller independent tasks.

Fork/Join is designed specifically for this pattern.

---

# 3. Divide-and-Conquer Model

Consider calculating the sum of an array:

```java
int[] numbers = {
    1, 2, 3, 4, 5, 6, 7, 8
};
```

Instead of processing the entire array sequentially:

```text
1 + 2 + 3 + 4 + 5 + 6 + 7 + 8
```

we can divide it:

```text
                    [1..8]
                   /     \
               [1..4]   [5..8]
                /  \      /  \
             [1..2][3..4][5..6][7..8]
```

Then process the smaller pieces in parallel.

Finally:

```text
Result =
    Result(1..4)
    +
    Result(5..8)
```

This is the fundamental **fork/join** pattern.

---

# 4. Fork and Join

The two fundamental operations are:

## Fork

`fork()` schedules a subtask for asynchronous execution.

```java
task.fork();
```

Conceptually:

```text
Current Task
     |
     +---- fork ----> Subtask
```

The current task does not necessarily wait immediately for the subtask.

---

## Join

`join()` waits for a previously forked task to complete and returns its result.

```java
int result = task.join();
```

Conceptually:

```text
Subtask
   |
   ↓
Completed
   |
   ↓
join()
   |
   ↓
Result
```

Together:

```text
fork()
  ↓
execute asynchronously
  ↓
join()
  ↓
collect result
```

---

# 5. Core Classes

The main classes are:

```text
ForkJoinPool
      |
      ↓
ForkJoinTask
      |
 ┌────┴───────────┐
 ↓                ↓
RecursiveTask   RecursiveAction
```

---

# 6. ForkJoinPool

`ForkJoinPool` is the executor responsible for executing Fork/Join tasks.

Example:

```java
ForkJoinPool pool = new ForkJoinPool();

pool.invoke(task);
```

The pool manages worker threads and schedules tasks among them.

---

# 7. ForkJoinTask

`ForkJoinTask` is the base abstraction for tasks executed by a `ForkJoinPool`.

Important subclasses include:

```text
ForkJoinTask
     |
     ├── RecursiveTask<V>
     |
     └── RecursiveAction
```

There are also other specialized task types, but `RecursiveTask` and `RecursiveAction` are the most commonly used.

---

# 8. RecursiveTask

Use `RecursiveTask<V>` when the task produces a result.

Example:

```java
class SumTask extends RecursiveTask<Integer> {

    private final int[] numbers;
    private final int start;
    private final int end;

    SumTask(int[] numbers, int start, int end) {
        this.numbers = numbers;
        this.start = start;
        this.end = end;
    }

    @Override
    protected Integer compute() {

        if (end - start <= 10) {
            int sum = 0;

            for (int i = start; i < end; i++) {
                sum += numbers[i];
            }

            return sum;
        }

        int middle = (start + end) / 2;

        SumTask left =
                new SumTask(numbers, start, middle);

        SumTask right =
                new SumTask(numbers, middle, end);

        left.fork();

        int rightResult = right.compute();

        int leftResult = left.join();

        return leftResult + rightResult;
    }
}
```

The important structure is:

```java
if (smallEnough()) {
    return directlyCalculate();
}

Task left = divideLeft();
Task right = divideRight();

left.fork();

Result rightResult = right.compute();
Result leftResult = left.join();

return combine(leftResult, rightResult);
```

---

# 9. RecursiveAction

Use `RecursiveAction` when the task does not return a result.

Example:

```java
class PrintTask extends RecursiveAction {

    private final int[] numbers;
    private final int start;
    private final int end;

    PrintTask(int[] numbers, int start, int end) {
        this.numbers = numbers;
        this.start = start;
        this.end = end;
    }

    @Override
    protected void compute() {

        if (end - start <= 10) {

            for (int i = start; i < end; i++) {
                System.out.println(numbers[i]);
            }

            return;
        }

        int middle = (start + end) / 2;

        PrintTask left =
                new PrintTask(numbers, start, middle);

        PrintTask right =
                new PrintTask(numbers, middle, end);

        invokeAll(left, right);
    }
}
```

The difference is:

```text
RecursiveTask<V>
        ↓
returns V

RecursiveAction
        ↓
returns nothing
```

---

# 10. The Compute Method

The central method in both classes is:

```java
protected V compute()
```

or:

```java
protected void compute()
```

The `compute()` method normally follows this structure:

```text
              compute()
                  |
          Is task small enough?
             /          \
           YES           NO
            |             |
        Calculate      Divide task
        directly           |
                           ↓
                    Create subtasks
                           |
                           ↓
                         fork
                           |
                           ↓
                         compute
                           |
                           ↓
                         join
                           |
                           ↓
                        combine
```

---

# 11. Threshold

Fork/Join should **not recursively split tasks forever**.

Eventually the task should be processed sequentially.

This boundary is called a **threshold** or cutoff.

Example:

```java
if (end - start <= THRESHOLD) {
    return sequentialCalculation();
}
```

For example:

```java
private static final int THRESHOLD = 1_000;
```

Conceptually:

```text
Large Task
    |
    ↓
Split
    |
    ↓
Split
    |
    ↓
Split
    |
    ↓
Small enough?
    |
    YES
    ↓
Sequential computation
```

The threshold is important because creating too many tiny tasks introduces overhead.

---

# 12. Why Threshold Matters

Suppose processing one element costs:

```text
1 unit
```

But creating and scheduling a Fork/Join task costs:

```text
10 units
```

Splitting a task containing only a few elements is counterproductive.

Instead:

```text
Large task
    ↓
parallelize
    ↓
medium tasks
    ↓
sequential processing
```

is usually better.

The optimal threshold depends on:

* task complexity
* CPU count
* memory behavior
* workload size
* task creation overhead
* contention
* benchmark results

There is no universal threshold.

---

# 13. `invoke()`

A task can be submitted using:

```java
pool.invoke(task);
```

Example:

```java
ForkJoinPool pool =
        new ForkJoinPool();

SumTask task =
        new SumTask(numbers, 0, numbers.length);

int result = pool.invoke(task);
```

`invoke()` submits the task and waits for its completion.

---

# 14. `fork()`

```java
task.fork();
```

Schedules the task asynchronously.

Example:

```java
left.fork();
```

The current worker can continue doing useful work rather than immediately waiting.

---

# 15. `join()`

```java
int result = task.join();
```

Waits for completion and obtains the result.

Example:

```java
left.fork();

int rightResult = right.compute();
int leftResult = left.join();
```

This pattern is generally preferable to:

```java
left.fork();
right.fork();

int leftResult = left.join();
int rightResult = right.join();
```

when the current worker can execute `right` directly.

---

# 16. `invokeAll()`

For multiple subtasks:

```java
invokeAll(left, right);
```

is often cleaner.

Example:

```java
@Override
protected void compute() {

    if (smallEnough()) {
        process();
        return;
    }

    Task left = createLeftTask();
    Task right = createRightTask();

    invokeAll(left, right);
}
```

For `RecursiveTask`, you can then call:

```java
int leftResult = left.join();
int rightResult = right.join();
```

---

# 17. Why `compute()` Instead of Forking Everything?

Consider:

```java
left.fork();
right.fork();

left.join();
right.join();
```

This creates two asynchronously scheduled tasks.

A common pattern is:

```java
left.fork();

right.compute();

left.join();
```

Why?

Because the current worker can immediately process one task while the other task is available for another worker.

Conceptually:

```text
Worker 1
   |
   +---- fork Left --------> Worker 2
   |
   +---- compute Right
   |
   +---- join Left
```

This can reduce unnecessary scheduling overhead.

---

# 18. Work-Stealing

Work-stealing is one of the most important ideas behind Fork/Join.

Each worker thread maintains a deque of tasks.

Conceptually:

```text
Worker 1
┌──────────────────┐
│ Task │ Task │ Task│
└──────────────────┘

Worker 2
┌──────────────────┐
│ Task │ Task      │
└──────────────────┘

Worker 3
┌──────────────────┐
│ Task │ Task │ Task│
└──────────────────┘
```

If Worker 1 finishes its tasks:

```text
Worker 1
    ↓
No work
    ↓
Steal task
    ↓
Worker 2's queue
```

This keeps worker threads busy.

A major goal is:

> Keep available CPU cores doing useful work.

---

# 19. Why Work-Stealing Helps

Without work-stealing:

```text
Worker 1 → busy
Worker 2 → idle
Worker 3 → busy
Worker 4 → idle
```

CPU resources can be wasted.

With work-stealing:

```text
Worker 1 → busy
Worker 2 → steal
Worker 3 → busy
Worker 4 → steal
```

Work can be dynamically redistributed.

---

# 20. Fork/Join Execution Model

A simplified execution model:

```text
                   ForkJoinPool
                        |
        ┌───────────────┼───────────────┐
        ↓               ↓               ↓
    Worker-1        Worker-2        Worker-3
        |               |               |
      Queue           Queue           Queue
        |               |               |
      Tasks            Tasks           Tasks
        \               |              /
         \              |             /
          └──── Work Stealing ────────┘
```

Workers execute their own tasks and may steal work from other workers when they become idle.

---

# 21. Fork/Join vs Traditional Thread Pool

### Traditional ThreadPoolExecutor

```text
                    Queue
                      |
          ┌───────────┼───────────┐
          ↓           ↓           ↓
       Worker 1    Worker 2    Worker 3
```

Tasks generally enter a shared work queue.

### ForkJoinPool

```text
Worker 1 → Local Deque
Worker 2 → Local Deque
Worker 3 → Local Deque
      \        |        /
       \       |       /
        Work Stealing
```

ForkJoinPool is optimized for tasks that recursively create additional tasks.

---

# 22. Fork/Join vs ExecutorService

| Feature                        | ExecutorService          | Fork/Join       |
| ------------------------------ | ------------------------ | --------------- |
| General-purpose task execution | Excellent                | Good            |
| Recursive tasks                | Not specialized          | Excellent       |
| Divide-and-conquer             | Possible                 | Excellent       |
| Work-stealing                  | Not the primary model    | Core feature    |
| CPU-bound parallelism          | Good                     | Excellent       |
| Independent long-running tasks | Excellent                | Possible        |
| Recursive decomposition        | Manual                   | Natural         |
| Fine-grained tasks             | Depends on configuration | Designed for it |

Use `ExecutorService` when you have independent tasks.

Use Fork/Join when a task naturally breaks into smaller subtasks.

---

# 23. Fork/Join Is Not Automatically Faster

A common misconception is:

> Fork/Join means faster execution.

Not necessarily.

Fork/Join introduces:

* task creation overhead
* scheduling overhead
* synchronization
* joining overhead
* memory overhead

If the sequential algorithm is already cheap, parallelization can make it slower.

Therefore:

```text
Parallel execution is useful when:

parallelization benefit
        >
task management overhead
```

---

# 24. Suitable Workloads

Fork/Join is particularly suitable for:

### Array processing

```text
Large Array
    ↓
Split
    ↓
Process partitions
```

### Merge sort

```text
Array
  ↓
Split
  ↓
Sort left + right
  ↓
Merge
```

### Quick sort

```text
Partition
  ↓
Left + Right
  ↓
Sort recursively
```

### Recursive search

```text
Search space
      ↓
Split
  ↓       ↓
Part A   Part B
```

### Numerical computation

Examples:

* matrix operations
* numerical simulations
* aggregate calculations
* CPU-heavy transformations

---

# 25. Poor Fork/Join Workloads

Fork/Join is generally not the first choice for tasks dominated by blocking I/O.

Examples:

```text
HTTP request
Database query
File I/O
Remote API call
```

Traditional thread pools or, depending on the architecture, virtual threads may be more appropriate.

The important distinction is:

```text
CPU-bound
    ↓
Fork/Join can be excellent

I/O-bound
    ↓
Consider other concurrency models
```

---

# 26. Common Mistake: Excessive Splitting

Bad:

```java
if (size <= 1) {
    ...
}
```

For a million elements, this can generate an enormous number of tasks.

Better:

```java
if (size <= THRESHOLD) {
    sequentialCalculation();
}
```

The threshold should be chosen based on actual workload characteristics.

---

# 27. Common Mistake: Blocking Inside Fork/Join

Fork/Join workers are intended to execute tasks efficiently.

Blocking operations can reduce available parallelism.

For example:

```java
compute() {
    databaseCall();
}
```

or:

```java
compute() {
    lock.lock();
    ...
}
```

can cause problems if many workers become blocked.

When blocking is unavoidable, the design needs careful consideration.

---

# 28. Common Mistake: Treating Fork/Join as a Replacement for Every Executor

Don't use Fork/Join simply because it exists.

Choose based on workload:

```text
Independent application tasks
        ↓
ExecutorService

Recursive CPU-bound computation
        ↓
ForkJoinPool

Large number of blocking I/O tasks
        ↓
Consider virtual threads / appropriate I/O executor

Scheduled tasks
        ↓
ScheduledExecutorService
```

---

# 29. Common Mistake: Forgetting the Combine Step

Fork/Join requires more than splitting.

The general algorithm is:

```text
Divide
  ↓
Fork
  ↓
Compute
  ↓
Join
  ↓
Combine
```

For example:

```java
int leftResult = left.join();
int rightResult = right.join();

return leftResult + rightResult;
```

The combination operation must correctly merge the results.

---

# 30. Complete Example

```java
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class ForkJoinExample {

    static class SumTask extends RecursiveTask<Long> {

        private static final int THRESHOLD = 1_000;

        private final int[] numbers;
        private final int start;
        private final int end;

        SumTask(int[] numbers, int start, int end) {
            this.numbers = numbers;
            this.start = start;
            this.end = end;
        }

        @Override
        protected Long compute() {

            int size = end - start;

            if (size <= THRESHOLD) {

                long sum = 0;

                for (int i = start; i < end; i++) {
                    sum += numbers[i];
                }

                return sum;
            }

            int middle = start + size / 2;

            SumTask left =
                    new SumTask(numbers, start, middle);

            SumTask right =
                    new SumTask(numbers, middle, end);

            left.fork();

            long rightResult = right.compute();

            long leftResult = left.join();

            return leftResult + rightResult;
        }
    }

    public static void main(String[] args) {

        int[] numbers = new int[10_000];

        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = i + 1;
        }

        ForkJoinPool pool =
                new ForkJoinPool();

        SumTask task =
                new SumTask(
                        numbers,
                        0,
                        numbers.length
                );

        long result = pool.invoke(task);

        System.out.println("Sum = " + result);

        pool.shutdown();
    }
}
```

---

# 31. Execution Flow of the Example

Suppose:

```text
numbers = 10,000 elements
threshold = 1,000
```

The initial task:

```text
[0..10000]
```

splits:

```text
             [0..10000]
               /    \
              /      \
       [0..5000]   [5000..10000]
```

Then:

```text
[0..5000]
    /   \
[0..2500] [2500..5000]
```

Eventually:

```text
[0..1000]
[1000..2000]
[2000..3000]
...
```

Each sufficiently small range is processed sequentially.

Then results propagate upward:

```text
Small Results
      ↓
Intermediate Results
      ↓
Larger Results
      ↓
Final Result
```

---

# 32. Important APIs

### ForkJoinPool

```java
ForkJoinPool pool = new ForkJoinPool();

pool.invoke(task);
pool.submit(task);
pool.execute(task);

pool.shutdown();
```

### ForkJoinTask

```java
task.fork();
task.join();
task.invoke();
task.cancel(...);
task.isDone();
```

### RecursiveTask

```java
protected V compute()
```

### RecursiveAction

```java
protected void compute()
```

---

# 33. Default ForkJoinPool

Java also provides a common ForkJoinPool.

For example:

```java
ForkJoinPool.commonPool()
```

Some Java APIs use the common pool internally.

Examples can include asynchronous operations that do not explicitly specify an executor.

Conceptually:

```text
Application
     |
     ↓
Common ForkJoinPool
     |
 ┌───┼───┐
 ↓   ↓   ↓
W1  W2  W3
```

However, relying on the common pool without understanding its workload implications can be problematic in server applications.

---

# 34. Parallel Streams and Fork/Join

Java parallel streams commonly use Fork/Join infrastructure.

Example:

```java
numbers
    .parallelStream()
    .map(...)
    .filter(...)
    .toList();
```

Conceptually:

```text
Parallel Stream
       ↓
Fork/Join infrastructure
       ↓
Parallel execution
```

This is one reason understanding Fork/Join is important before using `parallelStream()` in production.

---

# 35. Fork/Join and CPU Cores

Fork/Join is primarily designed to exploit available CPU parallelism.

For example:

```text
CPU
├── Core 1 → Worker
├── Core 2 → Worker
├── Core 3 → Worker
└── Core 4 → Worker
```

The goal is to keep workers busy with independent computation.

But more workers do not necessarily mean more performance.

```text
More threads
      ↓
More contention
      ↓
More context switching
      ↓
Potentially worse performance
```

---

# 36. Mental Model

Remember Fork/Join using this model:

```text
             BIG TASK
                 |
                 ↓
              DIVIDE
                 |
        ┌────────┴────────┐
        ↓                 ↓
     SUBTASK            SUBTASK
        |                 |
      FORK              COMPUTE
        |                 |
        └────────┬────────┘
                 ↓
                JOIN
                 ↓
              COMBINE
                 ↓
             RESULT
```

And underneath:

```text
             ForkJoinPool
                   |
             Worker Threads
                   |
             Local Deques
                   |
             Work Stealing
```

---

# 37. Fork/Join vs CompletableFuture

These solve different problems.

### Fork/Join

Best mental model:

```text
One large CPU task
        ↓
Break into subtasks
        ↓
Process in parallel
        ↓
Combine results
```

### CompletableFuture

Best mental model:

```text
Async operation
      ↓
      A
      ↓
   transform
      ↓
      B
      ↓
   combine
      ↓
      C
```

Fork/Join is primarily about **parallel decomposition**.

CompletableFuture is primarily about **asynchronous composition**.

They can, however, use common executor infrastructure depending on how they are configured.

---

# 38. When Should You Use Fork/Join?

Use Fork/Join when:

* the workload is CPU-bound
* the task can be recursively divided
* subtasks are relatively independent
* subtasks can execute concurrently
* results can be combined
* the workload is large enough to justify parallelization
* work-stealing can improve utilization

Typical pattern:

```text
Divide → Compute in parallel → Combine
```

---

# 39. When Should You Avoid It?

Avoid or carefully evaluate Fork/Join when:

* tasks are primarily blocking
* tasks perform long synchronous I/O
* tasks require heavy shared locking
* tasks are too small
* the workload cannot be effectively divided
* ordering is critical
* parallelization overhead exceeds computation cost

---

# 40. Key Takeaways

```text
1. Fork/Join is designed for divide-and-conquer workloads.

2. ForkJoinPool executes Fork/Join tasks.

3. RecursiveTask is used when a result is required.

4. RecursiveAction is used when no result is required.

5. fork() schedules a task for asynchronous execution.

6. join() waits for and retrieves the result.

7. compute() contains the task's actual logic.

8. A threshold should stop recursive splitting.

9. Work-stealing allows idle workers to steal tasks.

10. Fork/Join is primarily suited to CPU-bound workloads.

11. More parallelism does not automatically mean better performance.

12. Blocking inside Fork/Join tasks can reduce parallelism.

13. Parallel streams commonly rely on Fork/Join infrastructure.

14. Fork/Join is different from CompletableFuture:
    Fork/Join → parallel decomposition
    CompletableFuture → asynchronous composition.
```

---

# 41. Interview Questions

## Basic

1. What is the Fork/Join Framework?
2. Why was Fork/Join introduced?
3. What is `ForkJoinPool`?
4. What is `RecursiveTask`?
5. What is `RecursiveAction`?
6. What does `fork()` do?
7. What does `join()` do?
8. What is the purpose of `compute()`?
9. What is a threshold?
10. What is work-stealing?

## Intermediate

1. How does Fork/Join differ from `ExecutorService`?
2. Why should you avoid creating too many subtasks?
3. Why is `left.fork(); right.compute(); left.join();` a common pattern?
4. How does work-stealing improve CPU utilization?
5. When should you use `RecursiveTask` vs `RecursiveAction`?
6. How does `ForkJoinPool.commonPool()` work?
7. Can Fork/Join be used for I/O-bound workloads?
8. What happens if Fork/Join workers become blocked?
9. How does parallel stream relate to Fork/Join?
10. Why doesn't Fork/Join automatically guarantee better performance?

## Advanced / SDE2

1. Explain the internal execution model of `ForkJoinPool`.
2. How does work-stealing work?
3. Why are worker-local task queues useful?
4. Why can excessive task splitting hurt performance?
5. How would you choose a Fork/Join threshold?
6. What happens when there is insufficient parallelism?
7. What problems can blocking operations cause inside Fork/Join?
8. When would you choose `ThreadPoolExecutor` over `ForkJoinPool`?
9. How would you benchmark Fork/Join vs sequential execution?
10. How does CPU core count affect Fork/Join performance?

## Advanced / SDE3

1. Explain Fork/Join from the task decomposition level down to worker scheduling.
2. Explain work-stealing and its performance characteristics.
3. How would you diagnose poor Fork/Join utilization?
4. How can contention affect a Fork/Join workload?
5. How can false sharing affect parallel computation?
6. How would you design a CPU-intensive service using Fork/Join?
7. How would you prevent blocking operations from destroying pool throughput?
8. How does Fork/Join interact with the Java Memory Model?
9. What are the trade-offs between task granularity and scheduling overhead?
10. When would parallel decomposition be worse than a well-optimized sequential algorithm?

---

# 42. One-Line Interview Summary

> **Fork/Join is Java's divide-and-conquer concurrency framework, built around `ForkJoinPool`, recursive task decomposition, and work-stealing to efficiently execute CPU-bound workloads in parallel.**

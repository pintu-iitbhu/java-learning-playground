# RecursiveTask and RecursiveAction

## 1. Overview

`RecursiveTask` and `RecursiveAction` are the two most important task abstractions used with Java's **Fork/Join Framework**.

Both are subclasses of `ForkJoinTask` and are designed for **recursive divide-and-conquer computation**.

The key difference is:

```text
RecursiveTask<V>
        ↓
Produces a result

RecursiveAction
        ↓
Does not produce a result
```

Conceptually:

```text
                    ForkJoinTask
                         |
              ┌──────────┴──────────┐
              ↓                     ↓
       RecursiveTask<V>      RecursiveAction
              |                     |
          returns V             returns void
```

---

# 2. Why These Classes Exist

Many problems can be expressed as:

```text
Large Problem
      ↓
Split
      ↓
Smaller Problems
      ↓
Solve independently
      ↓
Combine results
```

For example, calculating the sum of a large array:

```text
                  [1........10000]
                    /          \
                   /            \
          [1.....5000]       [5001.....10000]
             /     \             /       \
            /       \           /         \
        [1..2500] [2501..5000] ...
```

Each smaller problem can potentially execute in parallel.

`RecursiveTask` and `RecursiveAction` provide the structure needed to implement this pattern.

---

# 3. RecursiveTask

`RecursiveTask<V>` is used when the computation produces a value.

Its definition is conceptually:

```java
abstract class RecursiveTask<V>
        extends ForkJoinTask<V>
```

You implement:

```java
protected abstract V compute();
```

The generic type `V` represents the result.

Example:

```java
class SumTask extends RecursiveTask<Long> {

    @Override
    protected Long compute() {
        return 100L;
    }
}
```

Here:

```text
RecursiveTask<Long>
        ↓
compute()
        ↓
Long result
```

---

# 4. Basic RecursiveTask Structure

A typical `RecursiveTask` looks like this:

```java
class MyTask extends RecursiveTask<Result> {

    @Override
    protected Result compute() {

        if (isSmallEnough()) {
            return computeDirectly();
        }

        MyTask left = createLeftTask();
        MyTask right = createRightTask();

        left.fork();

        Result rightResult = right.compute();

        Result leftResult = left.join();

        return combine(leftResult, rightResult);
    }
}
```

The pattern is:

```text
             compute()
                 |
        ┌────────┴────────┐
        ↓                 ↓
   Small enough?       Too large?
        |                 |
       YES                NO
        |                 |
  Direct computation    Split
                          |
                    ┌─────┴─────┐
                    ↓           ↓
                  Left        Right
                    |           |
                  fork()      compute()
                    |           |
                    └─────┬─────┘
                          ↓
                        join()
                          ↓
                       combine()
```

---

# 5. RecursiveAction

`RecursiveAction` is used when the computation does not return a result.

Its structure is:

```java
abstract class RecursiveAction
        extends ForkJoinTask<Void>
```

You implement:

```java
protected abstract void compute();
```

Example:

```java
class PrintTask extends RecursiveAction {

    @Override
    protected void compute() {
        System.out.println("Processing...");
    }
}
```

There is no return value.

Conceptually:

```text
RecursiveAction
      ↓
compute()
      ↓
side effects / processing
      ↓
no result
```

---

# 6. RecursiveTask vs RecursiveAction

| Feature            | `RecursiveTask<V>` | `RecursiveAction`    |
| ------------------ | ------------------ | -------------------- |
| Returns result     | Yes                | No                   |
| Generic type       | Yes                | No                   |
| `compute()`        | Returns `V`        | Returns `void`       |
| Extends            | `ForkJoinTask<V>`  | `ForkJoinTask<Void>` |
| Typical use        | Calculations       | Processing           |
| Example            | Sum array          | Modify array         |
| Result combination | Required           | Usually unnecessary  |

The simplest rule:

```text
Need a result?
    ↓
RecursiveTask

No result?
    ↓
RecursiveAction
```

---

# 7. RecursiveTask Example — Sum of an Array

Consider:

```java
int[] numbers = {
    1, 2, 3, 4, 5, 6, 7, 8
};
```

We want:

```text
1 + 2 + 3 + 4 + 5 + 6 + 7 + 8
```

A recursive task can divide the array.

```java
import java.util.concurrent.RecursiveTask;

class SumTask extends RecursiveTask<Long> {

    private static final int THRESHOLD = 2;

    private final int[] numbers;
    private final int start;
    private final int end;

    SumTask(
            int[] numbers,
            int start,
            int end) {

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
```

---

# 8. Understanding the Example

Initially:

```text
[1,2,3,4,5,6,7,8]
```

The task splits:

```text
             [1..8]
             /    \
            /      \
        [1..4]    [5..8]
```

Then:

```text
       [1..4]              [5..8]
       /    \              /    \
   [1..2] [3..4]       [5..6] [7..8]
```

At this point:

```text
size <= THRESHOLD
```

so each task performs direct sequential computation.

Results:

```text
[1,2] → 3
[3,4] → 7
[5,6] → 11
[7,8] → 15
```

Then:

```text
3 + 7 = 10
11 + 15 = 26

10 + 26 = 36
```

Final result:

```text
36
```

---

# 9. Why `compute()` Is Called Recursively

The recursive nature comes from creating more `RecursiveTask` instances.

For example:

```java
SumTask left =
        new SumTask(numbers, start, middle);

SumTask right =
        new SumTask(numbers, middle, end);
```

Then:

```java
left.fork();
```

and:

```java
right.compute();
```

Each task executes its own `compute()` method.

Therefore:

```text
compute()
   ↓
split
   ↓
compute()
   ↓
split
   ↓
compute()
   ↓
base case
```

---

# 10. The Base Case

Every recursive Fork/Join task needs a **base case**.

Example:

```java
if (size <= THRESHOLD) {
    return sequentialCalculation();
}
```

Without a base case:

```text
Task
 ↓
Split
 ↓
Split
 ↓
Split
 ↓
Split
 ↓
...
```

The application could generate an enormous number of tasks.

The base case tells the algorithm:

> Stop creating subtasks and perform the computation directly.

---

# 11. Choosing the Threshold

The threshold determines when recursion stops.

Example:

```java
private static final int THRESHOLD = 1_000;
```

If:

```text
size <= 1000
```

perform sequential computation.

Otherwise:

```text
split into subtasks
```

There is no universally correct threshold.

It depends on:

* CPU
* workload
* task complexity
* memory access pattern
* task creation overhead
* number of available cores
* JVM behavior

The correct threshold should ideally be determined through benchmarking.

---

# 12. `fork()`

`fork()` schedules a task for asynchronous execution.

Example:

```java
left.fork();
```

This means:

```text
Current task
     |
     +---- left task → scheduled
```

The current worker can continue working instead of immediately waiting.

---

# 13. `join()`

`join()` waits for a task to complete and retrieves its result.

Example:

```java
long leftResult = left.join();
```

For `RecursiveTask<Long>`:

```text
left.join()
    ↓
Long result
```

For `RecursiveAction`:

```text
task.join()
    ↓
wait for completion
    ↓
no result
```

---

# 14. Why `fork()` + `compute()` + `join()` Is Common

A common pattern is:

```java
left.fork();

Result rightResult = right.compute();

Result leftResult = left.join();
```

rather than:

```java
left.fork();
right.fork();

Result leftResult = left.join();
Result rightResult = right.join();
```

Why?

Because after forking `left`, the current worker can immediately process `right`.

Conceptually:

```text
Worker 1
   |
   +---- fork Left ----→ available to Worker 2
   |
   +---- compute Right
   |
   +---- join Left
```

This makes better use of the current worker.

---

# 15. `invokeAll()`

When you have multiple subtasks, `invokeAll()` can make the code cleaner.

Example:

```java
invokeAll(left, right);
```

For a `RecursiveAction`:

```java
@Override
protected void compute() {

    if (smallEnough()) {
        process();
        return;
    }

    MyTask left = createLeftTask();
    MyTask right = createRightTask();

    invokeAll(left, right);
}
```

For result-producing tasks:

```java
invokeAll(left, right);

long leftResult = left.join();
long rightResult = right.join();

return leftResult + rightResult;
```

---

# 16. RecursiveAction Example — Array Processing

Suppose we want to square every element:

```text
[1, 2, 3, 4]
```

becomes:

```text
[1, 4, 9, 16]
```

We don't need a return value.

Therefore, `RecursiveAction` is appropriate.

```java
import java.util.concurrent.RecursiveAction;

class SquareTask extends RecursiveAction {

    private static final int THRESHOLD = 2;

    private final int[] numbers;
    private final int start;
    private final int end;

    SquareTask(
            int[] numbers,
            int start,
            int end) {

        this.numbers = numbers;
        this.start = start;
        this.end = end;
    }

    @Override
    protected void compute() {

        int size = end - start;

        if (size <= THRESHOLD) {

            for (int i = start; i < end; i++) {
                numbers[i] =
                        numbers[i] * numbers[i];
            }

            return;
        }

        int middle =
                start + size / 2;

        SquareTask left =
                new SquareTask(
                        numbers,
                        start,
                        middle);

        SquareTask right =
                new SquareTask(
                        numbers,
                        middle,
                        end);

        invokeAll(left, right);
    }
}
```

The task changes the existing array rather than returning a result.

---

# 17. RecursiveTask for Search

`RecursiveTask` is also useful for searching.

For example:

```java
class SearchTask extends RecursiveTask<Integer> {

    private final int[] numbers;
    private final int start;
    private final int end;
    private final int target;

    SearchTask(
            int[] numbers,
            int start,
            int end,
            int target) {

        this.numbers = numbers;
        this.start = start;
        this.end = end;
        this.target = target;
    }

    @Override
    protected Integer compute() {

        if (end - start <= 10) {

            for (int i = start; i < end; i++) {
                if (numbers[i] == target) {
                    return i;
                }
            }

            return -1;
        }

        int middle =
                start + (end - start) / 2;

        SearchTask left =
                new SearchTask(
                        numbers,
                        start,
                        middle,
                        target);

        SearchTask right =
                new SearchTask(
                        numbers,
                        middle,
                        end,
                        target);

        left.fork();

        int rightResult = right.compute();

        int leftResult = left.join();

        return leftResult != -1
                ? leftResult
                : rightResult;
    }
}
```

This illustrates an important point:

> The result-combination logic is application-specific.

For a sum:

```java
return leftResult + rightResult;
```

For a maximum:

```java
return Math.max(leftResult, rightResult);
```

For a search:

```java
return leftResult != -1
        ? leftResult
        : rightResult;
```

---

# 18. RecursiveTask and Associative Operations

Fork/Join works particularly well when results can be combined efficiently.

Examples:

```text
sum
maximum
minimum
count
merge
aggregate
```

For example:

```text
Sum:
A + B

Maximum:
max(A, B)

Count:
A + B
```

The combination operation should be correct regardless of how the task tree is divided.

This property is especially important for parallel computation.

---

# 19. RecursiveAction for Side Effects

`RecursiveAction` is appropriate when subtasks modify shared or external state.

Examples:

```text
Modify array
Process files
Transform objects
Apply calculations
Update independent records
```

Example:

```java
class NormalizeTask extends RecursiveAction {

    @Override
    protected void compute() {
        // modify assigned portion
    }
}
```

However, shared mutable state must still be handled carefully.

Fork/Join does **not** automatically make your data thread-safe.

---

# 20. Shared Mutable State

This can be dangerous:

```java
class Task extends RecursiveAction {

    private final List<Integer> sharedList;

    @Override
    protected void compute() {
        sharedList.add(10);
    }
}
```

If multiple subtasks modify the same non-thread-safe collection concurrently, you can get race conditions.

Fork/Join provides task scheduling.

It does not automatically provide synchronization for your application data.

Prefer:

```text
Independent data partitions
        ↓
Parallel processing
        ↓
Combine safely
```

over unnecessary shared mutable state.

---

# 21. RecursiveTask Result Flow

Consider:

```text
                    Task
                     |
             ┌───────┴───────┐
             ↓               ↓
           Left            Right
             |               |
          Result A        Result B
             \               /
              \             /
               ↓           ↓
                 Combine
                    |
                    ↓
              Final Result
```

For example:

```java
return leftResult + rightResult;
```

The result flows upward through the recursive task tree.

---

# 22. RecursiveAction Execution Flow

For `RecursiveAction`:

```text
                    Task
                     |
             ┌───────┴───────┐
             ↓               ↓
           Left            Right
             |               |
           Work             Work
             \               /
              \             /
               Completion
```

There is no result to combine.

The parent mainly needs to ensure that its child tasks complete.

---

# 23. When to Use RecursiveTask

Use `RecursiveTask<V>` when:

* the task produces a value
* subtasks produce partial results
* partial results must be combined
* computation is naturally recursive
* workload is CPU-bound

Examples:

```text
Array sum
Array maximum
Parallel search
Merge sort
Matrix calculation
Recursive numerical computation
```

---

# 24. When to Use RecursiveAction

Use `RecursiveAction` when:

* no result is required
* subtasks perform actions
* data is modified directly
* work can be divided into independent regions

Examples:

```text
Array transformation
Parallel data processing
Recursive file processing
Bulk object transformation
```

---

# 25. RecursiveTask vs RecursiveAction — Decision Tree

```text
                    Do you need a result?
                           |
                 ┌─────────┴─────────┐
                 ↓                   ↓
                YES                  NO
                 |                   |
                 ↓                   ↓
         RecursiveTask        RecursiveAction
                 |
                 ↓
       What type is the result?
                 |
                 ↓
             Task<V>
```

Simple rule:

```text
Result → RecursiveTask<V>
No Result → RecursiveAction
```

---

# 26. Complete RecursiveTask Example

```java
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class RecursiveTaskExample {

    static class SumTask
            extends RecursiveTask<Long> {

        private static final int THRESHOLD = 1_000;

        private final int[] numbers;
        private final int start;
        private final int end;

        SumTask(
                int[] numbers,
                int start,
                int end) {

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

            int middle =
                    start + size / 2;

            SumTask left =
                    new SumTask(
                            numbers,
                            start,
                            middle);

            SumTask right =
                    new SumTask(
                            numbers,
                            middle,
                            end);

            left.fork();

            long rightResult =
                    right.compute();

            long leftResult =
                    left.join();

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
                        numbers.length);

        long result =
                pool.invoke(task);

        System.out.println(result);

        pool.shutdown();
    }
}
```

---

# 27. Complete RecursiveAction Example

```java
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class RecursiveActionExample {

    static class SquareTask
            extends RecursiveAction {

        private static final int THRESHOLD = 1_000;

        private final int[] numbers;
        private final int start;
        private final int end;

        SquareTask(
                int[] numbers,
                int start,
                int end) {

            this.numbers = numbers;
            this.start = start;
            this.end = end;
        }

        @Override
        protected void compute() {

            int size = end - start;

            if (size <= THRESHOLD) {

                for (int i = start; i < end; i++) {
                    numbers[i] =
                            numbers[i] * numbers[i];
                }

                return;
            }

            int middle =
                    start + size / 2;

            SquareTask left =
                    new SquareTask(
                            numbers,
                            start,
                            middle);

            SquareTask right =
                    new SquareTask(
                            numbers,
                            middle,
                            end);

            invokeAll(left, right);
        }
    }

    public static void main(String[] args) {

        int[] numbers =
                {1, 2, 3, 4, 5, 6};

        ForkJoinPool pool =
                new ForkJoinPool();

        SquareTask task =
                new SquareTask(
                        numbers,
                        0,
                        numbers.length);

        pool.invoke(task);

        for (int number : numbers) {
            System.out.println(number);
        }

        pool.shutdown();
    }
}
```

---

# 28. Important Design Principle

The most important design principle is:

> **Split only when the work is large enough to justify parallel task management.**

Bad design:

```text
1 element
 ↓
Create task
 ↓
Create another task
 ↓
Schedule task
```

Better:

```text
Large range
    ↓
Split recursively
    ↓
Medium ranges
    ↓
Stop splitting
    ↓
Sequential processing
```

---

# 29. Performance Considerations

Fork/Join performance depends on the relationship between:

```text
Computation Cost
        vs
Task Management Cost
```

If:

```text
Computation Cost >> Task Overhead
```

parallelization may help.

If:

```text
Computation Cost << Task Overhead
```

parallelization may hurt.

Other factors include:

* number of CPU cores
* task granularity
* memory bandwidth
* cache locality
* contention
* synchronization
* workload balance
* work-stealing overhead

---

# 30. Common Mistakes

### Mistake 1 — No Base Case

```java
@Override
protected Long compute() {

    // Always split
}
```

This can generate excessive tasks.

---

### Mistake 2 — Threshold Too Small

```java
THRESHOLD = 1;
```

Potential result:

```text
Too many tasks
     ↓
High scheduling overhead
     ↓
Poor performance
```

---

### Mistake 3 — Threshold Too Large

```java
THRESHOLD = 1_000_000;
```

Potential result:

```text
Too little parallelism
     ↓
CPU underutilization
```

---

### Mistake 4 — Blocking Operations

Avoid turning Fork/Join tasks into long-running blocking operations.

---

### Mistake 5 — Shared Mutable State

Parallel tasks modifying the same non-thread-safe data structure can create race conditions.

---

### Mistake 6 — Assuming More Tasks Means More Parallelism

Creating thousands of tasks does not mean thousands of tasks execute simultaneously.

The number of active workers is limited by the pool's parallelism.

---

# 31. Mental Model

Remember the two classes like this:

```text
                Fork/Join
                    |
          ┌─────────┴─────────┐
          ↓                   ↓
   RecursiveTask       RecursiveAction
          |                   |
       "Give me            "Do this
        a result"            work"
          |                   |
          ↓                   ↓
      compute()           compute()
          |                   |
          ↓                   ↓
       Result              No Result
```

And the execution pattern:

```text
                 Large Task
                     |
                   Split
                     |
              ┌──────┴──────┐
              ↓             ↓
            Left          Right
              |             |
            fork()       compute()
              |             |
              └──────┬──────┘
                     ↓
                   join()
                     |
                     ↓
                  Combine
```

---

# 32. Key Takeaways

1. `RecursiveTask<V>` is used when a task returns a result.

2. `RecursiveAction` is used when a task does not return a result.

3. Both are built on top of `ForkJoinTask`.

4. Both are designed for recursive divide-and-conquer computation.

5. `compute()` contains the task's execution logic.

6. A base case is required to stop recursive decomposition.

7. A threshold determines when sequential processing should begin.

8. `fork()` schedules a subtask for asynchronous execution.

9. `join()` waits for a task and retrieves its result when applicable.

10. `invokeAll()` is useful for executing multiple subtasks.

11. `RecursiveTask` generally follows:

```text
split → fork → compute → join → combine
```

12. `RecursiveAction` generally follows:

```text
split → execute subtasks → complete
```

13. Fork/Join does not automatically make shared data thread-safe.

14. Fork/Join is primarily useful for CPU-bound divide-and-conquer workloads.

15. Task granularity has a major impact on performance.

---

# 33. Interview Questions

## Basic

1. What is `RecursiveTask`?
2. What is `RecursiveAction`?
3. What is the difference between them?
4. What does `compute()` do?
5. What is `ForkJoinTask`?
6. When would you use `RecursiveTask<Integer>`?
7. When would you use `RecursiveAction`?
8. Why do recursive tasks need a threshold?

## Intermediate

1. Explain the typical structure of a `RecursiveTask`.
2. Why is `fork()` followed by `compute()` commonly used?
3. What does `join()` do internally at a high level?
4. When would you use `invokeAll()`?
5. How do you determine the threshold?
6. What happens if the threshold is too small?
7. What happens if the threshold is too large?
8. Why is shared mutable state dangerous in `RecursiveAction`?
9. Can `RecursiveTask` be used for searching?
10. What types of algorithms are suitable for `RecursiveTask`?

## SDE2 / Advanced

1. Design a parallel array-sum algorithm using `RecursiveTask`.
2. Design a parallel array transformation using `RecursiveAction`.
3. Explain why `left.fork(); right.compute(); left.join();` is preferred in many cases.
4. How does task granularity affect Fork/Join performance?
5. How does work-stealing interact with `RecursiveTask`?
6. What happens when one branch of the recursive task tree is much larger than another?
7. How would you benchmark a `RecursiveTask` implementation?
8. When would you choose `RecursiveTask` over `CompletableFuture`?
9. When would you choose `ThreadPoolExecutor` over `ForkJoinPool`?
10. How would you handle blocking operations inside a recursive task?

## SDE3 / Deep Understanding

1. Explain `RecursiveTask` execution from task creation to worker execution and result propagation.
2. Explain the relationship between `RecursiveTask`, `ForkJoinTask`, and `ForkJoinPool`.
3. How does work-stealing help recursive task workloads?
4. How would you optimize task granularity?
5. How can cache locality affect a recursive parallel algorithm?
6. How can false sharing affect a `RecursiveAction` implementation?
7. How would you design a Fork/Join algorithm that avoids excessive task creation?
8. How would you diagnose a Fork/Join workload that performs worse than sequential execution?
9. What characteristics make an algorithm suitable for recursive parallel decomposition?
10. What are the major trade-offs between parallelism and task-management overhead?

---

# 34. One-Line Interview Summary

> **`RecursiveTask<V>` and `RecursiveAction` are Fork/Join task abstractions used to recursively divide large computations into smaller subtasks, with `RecursiveTask` returning a result and `RecursiveAction` performing work without returning one.**

# Livelock

> A **livelock** is a concurrency problem in which threads remain active and continue responding to each other, but no useful progress is made.

Unlike a deadlock, where threads are typically blocked and waiting, threads involved in a livelock are **actively running, changing state, retrying, or yielding**, yet the system never reaches a successful outcome.

---

# 1. What Is Livelock?

Consider two threads trying to acquire two resources.

Instead of waiting indefinitely, both threads are designed to be "polite":

```text
Thread-1:
    detects conflict
    releases resource
    retries

Thread-2:
    detects conflict
    releases resource
    retries
```

They continue doing this:

```text
T1 → acquire → conflict → release → retry
T2 → acquire → conflict → release → retry
      ↑                         ↓
      └─────────────────────────┘
```

Both threads are active.

But neither makes progress.

That is **livelock**.

---

# 2. Deadlock vs Livelock

This is one of the most important distinctions.

### Deadlock

```text
Thread-1 → waiting
Thread-2 → waiting

No progress
No meaningful CPU activity
```

### Livelock

```text
Thread-1 → active → retry → active → retry
Thread-2 → active → retry → active → retry

No progress
Potentially high CPU activity
```

Conceptually:

```text
Deadlock:
    "I cannot proceed."

Livelock:
    "I keep trying to proceed, but my actions prevent progress."
```

---

# 3. Simple Real-World Analogy

Imagine two people walking toward each other in a narrow corridor.

Person A moves left.

Person B also moves left.

They block each other.

Then:

```text
A → right
B → right
```

Again blocked.

Then:

```text
A → left
B → left
```

Again blocked.

They are continuously moving, but neither gets past the other.

That is livelock.

---

# 4. Simple Java Example

Consider two threads that try to acquire two locks using `tryLock()`.

```java
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LivelockExample {

    private static final Lock LOCK_A = new ReentrantLock();
    private static final Lock LOCK_B = new ReentrantLock();

    public static void main(String[] args) {

        Thread thread1 = new Thread(() -> {
            while (true) {

                if (LOCK_A.tryLock()) {
                    try {

                        if (LOCK_B.tryLock()) {
                            try {
                                System.out.println("Thread-1 completed");
                                break;
                            } finally {
                                LOCK_B.unlock();
                            }
                        }

                    } finally {
                        LOCK_A.unlock();
                    }
                }
            }
        });

        Thread thread2 = new Thread(() -> {
            while (true) {

                if (LOCK_B.tryLock()) {
                    try {

                        if (LOCK_A.tryLock()) {
                            try {
                                System.out.println("Thread-2 completed");
                                break;
                            } finally {
                                LOCK_A.unlock();
                            }
                        }

                    } finally {
                        LOCK_B.unlock();
                    }
                }
            }
        });

        thread1.start();
        thread2.start();
    }
}
```

Depending on scheduling, both threads can repeatedly acquire one lock, fail to acquire the other, release the first lock, and retry.

Conceptually:

```text
Thread-1:
    A acquired
    B unavailable
    release A
    retry

Thread-2:
    B acquired
    A unavailable
    release B
    retry
```

If their behavior remains synchronized:

```text
T1 → A → fail B → release A
T2 → B → fail A → release B

T1 → A → fail B → release A
T2 → B → fail A → release B

T1 → A → fail B → release A
T2 → B → fail A → release B
```

No deadlock occurs because neither thread permanently holds a lock.

But no progress occurs either.

That is livelock.

---

# 5. Why Does Livelock Happen?

Livelock usually occurs when concurrent components are designed to:

```text
detect conflict
      ↓
back off
      ↓
retry
```

but they make the same decisions repeatedly.

Typical pattern:

```text
Attempt
  ↓
Conflict
  ↓
Rollback
  ↓
Retry
  ↓
Same conflict
  ↓
Rollback
  ↓
Retry
  ↓
...
```

The system is doing work but not accomplishing useful work.

---

# 6. Livelock Characteristics

Typical characteristics include:

* Threads remain runnable.
* Threads repeatedly change state.
* Locks may repeatedly be acquired and released.
* Operations repeatedly fail and retry.
* CPU usage may be high.
* The system appears active.
* Requests may never complete.
* Logs may show repeated retries.
* No useful forward progress occurs.

A useful definition is:

> **Livelock is failure to make progress despite continued activity.**

---

# 7. Livelock vs Deadlock

| Property         | Deadlock         | Livelock                     |
| ---------------- | ---------------- | ---------------------------- |
| Threads active?  | Usually no       | Yes                          |
| Threads waiting? | Typically yes    | Usually no                   |
| CPU usage        | Often low        | Can be high                  |
| State changes    | Minimal          | Continuous                   |
| Progress         | None             | None                         |
| Typical cause    | Circular waiting | Repeated conflict resolution |
| Common solution  | Break lock cycle | Break retry symmetry         |

The key distinction:

```text
Deadlock
    ↓
Blocked forever

Livelock
    ↓
Active forever
```

---

# 8. Livelock vs Starvation

These are also different.

### Livelock

Multiple threads repeatedly interfere with one another.

```text
T1 ↔ T2
```

Both remain active but don't progress.

### Starvation

One thread continually fails to receive the resource or execution opportunity it needs.

```text
T1 → repeatedly gets resource

T2 → repeatedly denied
```

The important distinction is:

```text
Livelock:
    system repeatedly reacts but makes no progress

Starvation:
    one or more threads are continuously denied progress
```

---

# 9. Livelock vs Race Condition

A race condition means the result depends on timing or thread interleaving.

```text
T1 ──┐
     ├── shared state
T2 ──┘
```

A livelock means the system repeatedly performs actions without progressing.

They can coexist.

For example:

```text
Race condition
      ↓
incorrect state
      ↓
retry
      ↓
another race
      ↓
retry
      ↓
livelock
```

---

# 10. Common Causes of Livelock

## 10.1 Aggressive Retry Loops

Example:

```java
while (!success) {
    success = tryOperation();
}
```

If the operation repeatedly encounters the same conflict, this can result in livelock.

---

## 10.2 Symmetric Retry Logic

This is one of the most important causes.

Suppose:

```text
Thread-1:
    conflict → retry immediately

Thread-2:
    conflict → retry immediately
```

Both retry at almost exactly the same time.

Therefore:

```text
T1 → retry
T2 → retry

T1 → conflict
T2 → conflict

T1 → retry
T2 → retry
```

The symmetry keeps the problem alive.

---

# 11. How Randomized Backoff Helps

Instead of:

```java
retry();
```

use:

```text
retry
 ↓
random delay
 ↓
retry
```

For example:

```java
long delay = ThreadLocalRandom.current()
        .nextLong(10, 100);

Thread.sleep(delay);
```

Now:

```text
T1 → conflict → wait 17ms → retry
T2 → conflict → wait 64ms → retry
```

Their execution becomes desynchronized.

This increases the probability that one thread succeeds.

---

# 12. Exponential Backoff

A common retry strategy is exponential backoff.

Example:

```text
Attempt 1 → 10 ms
Attempt 2 → 20 ms
Attempt 3 → 40 ms
Attempt 4 → 80 ms
Attempt 5 → 160 ms
```

Usually a maximum delay is applied:

```text
delay = min(base × 2^attempt, maxDelay)
```

In practice, randomized jitter is often added.

Conceptually:

```text
Exponential Backoff
        +
Random Jitter
        ↓
Reduced retry synchronization
```

---

# 13. Why Jitter Matters

Suppose two threads use exactly the same backoff:

```text
T1 → wait 100ms
T2 → wait 100ms

T1 → retry
T2 → retry
```

They may remain synchronized.

Instead:

```text
T1 → wait 83ms
T2 → wait 127ms
```

Now their retry timing differs.

This technique is widely useful in distributed systems as well.

---

# 14. Add a Maximum Retry Count

Never assume an operation should retry forever.

Bad:

```java
while (!success) {
    success = performOperation();
}
```

Better:

```java
int maxAttempts = 5;

for (int attempt = 1; attempt <= maxAttempts; attempt++) {

    if (performOperation()) {
        return;
    }

    backoff(attempt);
}

throw new RuntimeException("Operation failed");
```

Now:

```text
retry
  ↓
retry
  ↓
retry
  ↓
retry
  ↓
retry
  ↓
fail gracefully
```

This prevents infinite retry loops.

---

# 15. Use Timeouts

Timeouts provide a boundary for waiting.

For example:

```java
if (lock.tryLock(500, TimeUnit.MILLISECONDS)) {
    try {
        // operation
    } finally {
        lock.unlock();
    }
} else {
    // timeout / fallback
}
```

Instead of:

```text
wait forever
```

you get:

```text
attempt
  ↓
timeout
  ↓
fallback / retry / failure
```

---

# 16. Avoid Immediate Retries

This is dangerous:

```java
while (!success) {
    success = tryOperation();
}
```

A better strategy is:

```text
attempt
  ↓
failure
  ↓
backoff
  ↓
retry
```

Even better:

```text
attempt
  ↓
failure
  ↓
randomized exponential backoff
  ↓
maximum retry count
  ↓
retry
```

---

# 17. Livelock in Distributed Systems

Livelock is not limited to threads.

It can occur between distributed services.

Consider:

```text
Service A → request Service B
Service B → request Service A
```

Both detect a conflict and decide:

```text
"Let's retry."
```

If both retry simultaneously:

```text
A → retry
B → retry

A → retry
B → retry

A → retry
B → retry
```

The services remain active but cannot make progress.

This is a distributed form of livelock.

---

# 18. Livelock in Retry-Based Systems

Consider:

```text
Client
  ↓
Service
  ↓
Database
```

Suppose two requests update the same record.

```text
Request A → conflict → rollback → retry
Request B → conflict → rollback → retry
```

If both retry immediately:

```text
A → conflict
B → conflict
A → retry
B → retry
A → conflict
B → conflict
```

This can continue indefinitely.

Adding:

```text
backoff
+
jitter
+
retry limit
```

can break the cycle.

---

# 19. Livelock and CAS Loops

Lock-free algorithms commonly use CAS:

```java
while (!compareAndSet(oldValue, newValue)) {
    // retry
}
```

A CAS loop is not automatically a livelock.

Normally:

```text
CAS fails
   ↓
another thread changed state
   ↓
reload state
   ↓
retry
   ↓
eventually succeed
```

But if contention is extremely high or the algorithm continually invalidates one another's updates, excessive retries can lead to **livelock-like behavior** or starvation.

Therefore:

> Lock-free does not automatically mean progress is guaranteed for every thread.

---

# 20. Lock-Free vs Livelock

This is an important advanced distinction.

A lock-free algorithm guarantees a system-level progress property:

> Some thread will make progress within a finite number of steps.

It does **not necessarily guarantee** that every individual thread will make progress.

Therefore:

```text
Lock-free
    ≠
Every thread always progresses
```

A poorly designed retry loop can still suffer from excessive contention or starvation.

---

# 21. Livelock Prevention Strategies

## Strategy 1 — Randomized Backoff

```text
conflict
   ↓
random delay
   ↓
retry
```

---

## Strategy 2 — Exponential Backoff

```text
10ms
 ↓
20ms
 ↓
40ms
 ↓
80ms
 ↓
160ms
```

with an upper bound.

---

## Strategy 3 — Add Jitter

Instead of deterministic delays:

```text
100ms
```

use:

```text
random(50ms, 150ms)
```

---

## Strategy 4 — Limit Retries

```text
maxAttempts = N
```

After the limit:

```text
fail
fallback
queue
dead-letter
return error
```

depending on the application.

---

## Strategy 5 — Reduce Symmetry

If two actors always behave identically:

```text
T1 → action A
T2 → action A
```

introduce different priorities, randomized delays, or deterministic ownership.

---

## Strategy 6 — Use Ownership

Instead of allowing every thread to retry the same operation:

```text
Many threads
     ↓
shared ownership decision
     ↓
one responsible worker
```

This can eliminate unnecessary contention.

---

# 22. Livelock Prevention Example

### Bad

```java
while (!lockA.tryLock()) {
    // retry immediately
}
```

### Better

```java
while (!lockA.tryLock()) {

    long delay = ThreadLocalRandom.current()
            .nextLong(10, 100);

    try {
        Thread.sleep(delay);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
    }
}
```

Production code should additionally consider:

* maximum retry count
* overall timeout
* cancellation
* observability
* backoff limits

---

# 23. Observability for Livelock

Livelock can be difficult to identify because the application may appear "healthy" at first glance.

Useful metrics include:

```text
Retry count
Retry rate
Failed attempts
Operation success rate
CPU utilization
Lock contention
Request latency
Thread activity
Queue depth
Timeout rate
```

For example:

```text
CPU:             95%
Requests/sec:     low
Retry rate:      very high
Success rate:    very low
```

This can be a strong indication of excessive retry behavior.

---

# 24. Logging for Livelock

Avoid logging every retry at `INFO` in a high-throughput loop.

Bad:

```java
while (!success) {
    log.info("Retrying...");
}
```

This can itself create a performance problem.

Better approaches include:

```text
counter metrics
rate-limited logs
sampling
aggregated retry statistics
```

For example:

```text
retry_count = 1,250,000
success_count = 12
```

is often more useful than millions of individual log lines.

---

# 25. Production Debugging Approach

If a production service appears stuck but CPU usage is high:

### Step 1 — Check CPU

```text
High CPU?
    ↓
possible retry/livelock
```

### Step 2 — Check thread dumps

Look for threads repeatedly executing the same code path.

### Step 3 — Check retry metrics

```text
retry_count
failure_count
success_count
```

### Step 4 — Check lock contention

Determine whether threads are repeatedly competing for the same resources.

### Step 5 — Check logs

Look for repeated patterns:

```text
conflict
retry
conflict
retry
conflict
retry
```

### Step 6 — Check backoff

Determine whether retries are:

```text
immediate
fixed delay
exponential
randomized
```

### Step 7 — Check retry limits

Verify that operations cannot retry indefinitely.

---

# 26. Example: Payment Processing

Suppose two payment operations repeatedly attempt to update the same account.

```text
Payment A
    ↓
Update balance
    ↓
conflict
    ↓
rollback
    ↓
retry
```

At the same time:

```text
Payment B
    ↓
Update balance
    ↓
conflict
    ↓
rollback
    ↓
retry
```

If both retry immediately:

```text
A → conflict → retry
B → conflict → retry

A → conflict → retry
B → conflict → retry

A → conflict → retry
B → conflict → retry
```

The system may consume significant resources while completing very few transactions.

A better design may use:

```text
bounded retries
+
exponential backoff
+
jitter
+
idempotency
+
queueing
+
partitioning
```

depending on the architecture.

---

# 27. Livelock in Message Processing

Consider consumers processing the same conflicting event.

```text
Consumer-1 → process → conflict → retry
Consumer-2 → process → conflict → retry
```

If the same message is repeatedly retried:

```text
message
  ↓
failure
  ↓
retry
  ↓
failure
  ↓
retry
  ↓
failure
```

A robust system may use:

```text
retry limit
    ↓
dead-letter queue
```

This prevents one problematic message from consuming infinite processing capacity.

---

# 28. Livelock and Backpressure

Retry loops can amplify load.

Suppose:

```text
100 requests
```

fail simultaneously.

Each request immediately retries:

```text
100 original requests
+
100 retries
=
200 requests
```

Those retries fail again:

```text
200 retries
```

Then:

```text
400
800
1600
...
```

This is one way retry storms can occur.

Therefore:

> Retry logic must be designed together with backpressure and capacity management.

---

# 29. Retry Storm vs Livelock

They are related but not identical.

### Retry storm

A large number of requests repeatedly retry and overload the system.

### Livelock

The system remains active but fails to make meaningful progress because actors continuously interfere or retry.

A retry storm can **cause or amplify livelock-like behavior**.

---

# 30. Important Design Principle

A retry mechanism should answer all of these questions:

```text
Why retry?
When retry?
How often retry?
How many times retry?
How long wait?
How much randomness?
What happens after retries fail?
```

A robust retry policy typically looks like:

```text
Operation
   ↓
Failure?
   │
   ├── No → Success
   │
   └── Yes
        ↓
   Retryable?
        │
        ├── No → Fail
        │
        └── Yes
             ↓
       Retry limit reached?
             │
             ├── Yes → Fail/Fallback
             │
             └── No
                  ↓
           Exponential backoff
                  ↓
              Add jitter
                  ↓
                Retry
```

---

# 31. Common Mistakes

## Mistake 1 — Assuming high CPU means progress

A livelocked system can consume substantial CPU while completing almost no useful work.

---

## Mistake 2 — Retrying immediately

```java
while (!success) {
    retry();
}
```

This can create synchronized retry behavior.

---

## Mistake 3 — Using identical backoff

```text
Thread-1 → wait 100ms
Thread-2 → wait 100ms
```

They may continue retrying together.

---

## Mistake 4 — Unlimited retries

Infinite retry loops can turn a temporary failure into a permanent resource-consumption problem.

---

## Mistake 5 — No jitter

Deterministic retry schedules can synchronize large numbers of clients.

---

## Mistake 6 — Treating lock-free as problem-free

Lock-free algorithms avoid traditional blocking locks but can still experience excessive contention, starvation, or poor progress.

---

# 32. Deadlock, Livelock, and Starvation — Quick Comparison

```text
                  DEADLOCK       LIVELOCK       STARVATION
                  --------       -------        ---------
Progress              ❌             ❌              ❌
Threads active        ❌             ✅              ✅
Waiting               ✅             Usually ❌      Maybe
CPU usage             Low            High           Variable
Circular wait         Often          Not required   Not required
Repeated retries      No             Common         Possible
Affected threads      Multiple       Multiple       Often one
```

The easiest mental model:

```text
Deadlock:
    "Everyone is waiting."

Livelock:
    "Everyone is moving, but nobody gets anywhere."

Starvation:
    "Someone keeps getting denied."
```

---

# 33. Interview Questions

## Basic

1. What is livelock?
2. How is livelock different from deadlock?
3. Can livelock consume CPU?
4. Can livelock happen with `synchronized`?
5. Can livelock happen with `tryLock()`?
6. What causes livelock?
7. What is starvation?
8. What is the difference between livelock and starvation?

---

## Intermediate

1. How would you prevent livelock?
2. Why is randomized backoff useful?
3. What is exponential backoff?
4. Why is jitter added to retry mechanisms?
5. Why are infinite retry loops dangerous?
6. How would you detect livelock in production?
7. How would you debug a high-CPU application that is making little progress?
8. Can `tryLock()` prevent deadlock but introduce livelock?
9. How can retry logic create livelock?
10. What is the relationship between retry storms and livelock?

---

## SDE2

1. Design a retry mechanism that avoids livelock.
2. How would you implement exponential backoff with jitter?
3. How would you distinguish livelock from a CPU-intensive legitimate workload?
4. How would you monitor retry behavior in production?
5. How would you prevent two competing workers from continuously retrying the same operation?
6. How can database conflicts lead to livelock-like behavior?
7. How can a message-processing system enter a retry loop?
8. How would you combine retries with backpressure?
9. When should a retry be converted into a permanent failure?
10. How would you design a dead-letter strategy?

---

## SDE3 / Advanced

1. Explain system-level progress guarantees: obstruction-free, lock-free, and wait-free.
2. Can a lock-free algorithm still starve a thread?
3. How can CAS contention produce excessive retries?
4. How can retry synchronization occur across thousands of distributed clients?
5. How does jitter prevent synchronized retries?
6. How would you design a globally resilient retry strategy?
7. How can livelock emerge across microservices?
8. How would you distinguish livelock, retry storm, and cascading failure?
9. How would you design observability for retry-driven systems?
10. How would you guarantee bounded work under repeated conflicts?

---

# 34. Interview Cheat Sheet

```text
LIVELOCK
   ↓
Threads remain active
   ↓
Repeatedly respond/retry
   ↓
No useful progress
```

### Typical Pattern

```text
Conflict
   ↓
Release / rollback
   ↓
Retry
   ↓
Same conflict
   ↓
Retry
   ↓
...
```

### Main Causes

```text
Immediate retries
Symmetric behavior
No backoff
No jitter
Infinite retries
High contention
```

### Main Solutions

```text
Randomized backoff
Exponential backoff
Jitter
Retry limits
Timeouts
Better ownership
Reduce contention
Queueing
Backpressure
```

### Key Distinction

```text
Deadlock
    → blocked + no progress

Livelock
    → active + no progress

Starvation
    → repeatedly denied progress
```

---

# 35. Key Takeaways

1. **Livelock means threads are active but the system makes no useful progress.**
2. Unlike deadlock, livelocked threads are typically **not permanently blocked**.
3. Immediate and symmetric retries are common causes.
4. `tryLock()` can help prevent indefinite blocking but can also contribute to livelock if used with aggressive retry loops.
5. **Randomized exponential backoff with jitter** is a powerful technique for breaking retry synchronization.
6. Always put a **limit on retries** or define an overall timeout.
7. Lock-free algorithms can still experience excessive contention and starvation.
8. Retry logic must be designed together with **backpressure and capacity management**.
9. Production detection should look at **CPU, retry rate, success rate, latency, thread activity, and contention** together.
10. In distributed systems, livelock can occur between services even when no Java lock exists.
11. A good retry mechanism must define **when to retry, how long to wait, how many times to retry, and what happens when retries are exhausted**.
12. The ultimate goal of concurrency is not merely to keep threads active—it is to guarantee **useful forward progress**.

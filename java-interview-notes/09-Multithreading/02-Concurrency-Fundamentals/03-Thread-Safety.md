# Thread Safety

## 1. Overview

**Thread safety** is the property of a piece of code, object, component, or system behaving correctly when accessed by multiple threads concurrently.

A thread-safe component maintains its correctness even when operations from different threads execute concurrently.

For example:

```java
class Counter {

    private int count = 0;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}
```

If multiple threads call `increment()` concurrently, the implementation may produce an incorrect result.

Therefore, this implementation is **not thread-safe**.

A thread-safe implementation could be:

```java
class Counter {

    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

Now access to the shared mutable state is coordinated.

---

# 2. What Does Thread Safety Actually Mean?

A common but incomplete definition is:

> Thread-safe code can be used by multiple threads.

A better definition is:

> A component is thread-safe if its observable behavior remains correct when its methods or operations are invoked concurrently according to its documented contract.

The important word is **correct**.

Thread safety is not simply about:

```text
"No exception occurred."
```

It is about maintaining the required invariants and guarantees.

For example, if a counter starts at `0` and ten threads each increment it `1000` times:

```text
Expected:
10 × 1000 = 10000
```

A thread-safe implementation must produce:

```text
10000
```

regardless of the valid interleaving of those operations.

---

# 3. Thread Safety Is About Concurrent Interleavings

Suppose:

```java
counter.increment();
```

internally performs:

```text
READ count
ADD 1
WRITE count
```

Two threads can interleave:

```text
Thread 1              Thread 2
--------              --------
READ 0
                      READ 0
ADD 1
                      ADD 1
WRITE 1
                      WRITE 1
```

Final result:

```text
1
```

Expected:

```text
2
```

The implementation is therefore not thread-safe.

Thread safety means designing the operation so that **all allowed concurrent interleavings preserve correctness**.

---

# 4. Thread Safety and Shared Mutable State

The concepts from the previous chapter connect directly:

```text
Shared State
     +
Mutable State
     +
Concurrent Access
     ↓
Potential Thread-Safety Problem
```

Not every shared state requires synchronization.

For example:

```java
final String name = "Pintu";
```

A shared immutable object is generally safe to read concurrently.

The difficult case is:

```java
private int count;
```

when multiple threads can modify it.

---

# 5. Thread-Safe vs Non-Thread-Safe

Consider:

```java
class Counter {

    private int count;

    public void increment() {
        count++;
    }
}
```

Multiple threads can execute:

```java
counter.increment();
```

concurrently.

The operation is not protected.

Therefore:

```text
Counter
   |
   └── increment()
           |
           └── shared mutable state
                    |
                    └── unsafe concurrent access
```

A synchronized implementation:

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }
}
```

provides mutual exclusion around the operation.

---

# 6. Thread Safety Is a Property of Behavior

Thread safety is not determined simply by looking at a single keyword.

For example:

```java
private int count;
```

does not tell us whether the class is thread-safe.

We need to understand:

* who accesses `count`
* who modifies it
* whether the object is shared
* whether methods synchronize access
* whether atomic operations are used
* whether the object is immutable
* whether callers can access internal state
* what invariants must remain true

Thread safety is therefore a **behavioral property of the complete component**.

---

# 7. Thread Safety and Invariants

An **invariant** is a condition that must remain true throughout the lifetime of an object or system.

Consider:

```java
class BankAccount {

    private int balance;
}
```

Suppose the business rule is:

```text
balance >= 0
```

Now imagine:

```java
withdraw(100);
deposit(50);
```

being executed concurrently.

The implementation must preserve the required account invariants.

Thread-safe design is therefore not just:

```text
"Prevent data races."
```

It is:

```text
Prevent invalid states
+
preserve invariants
+
provide the promised behavior
```

---

# 8. Thread Safety Levels

Thread safety is not always simply:

```text
Thread-safe
vs
Not thread-safe
```

There are different guarantees.

Common categories include:

1. Immutable
2. Thread-confined
3. Unconditionally thread-safe
4. Conditionally thread-safe
5. Not thread-safe

---

# 9. Immutable Objects

An immutable object cannot change after construction.

Example:

```java
public final class User {

    private final String name;
    private final int age;

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
```

Once constructed:

```text
name → cannot change
age  → cannot change
```

The object can safely be shared between threads because there is no concurrent mutation.

```text
Thread 1 ──┐
Thread 2 ──┼──> Immutable User
Thread 3 ──┘
```

Immutability is one of the strongest tools for simplifying concurrency.

---

# 10. Thread Confinement

An object can also be thread-safe because it is never shared.

Example:

```java
public void process() {

    List<String> users = new ArrayList<>();

    // use users
}
```

If the list exists only within the method invocation:

```text
Thread 1 → its own users
Thread 2 → its own users
Thread 3 → its own users
```

there is no shared mutable state.

This is called **thread confinement**.

The state is safe because ownership is restricted.

---

# 11. Stack Confinement

Local variables generally live within a thread's execution context.

Example:

```java
public int calculate(int value) {

    int result = value * 2;

    return result;
}
```

If each thread invokes the method:

```text
Thread 1
  result = 20

Thread 2
  result = 40

Thread 3
  result = 60
```

Each invocation has independent state.

Therefore local mutable variables are generally easier to reason about than shared instance fields.

Important:

> "Local variable" does not automatically mean "safe" if the variable refers to an object that escapes and becomes shared.

---

# 12. Thread-Safe Classes

A class is thread-safe when its public operations maintain the required correctness guarantees under concurrent use.

Example:

```java
class SafeCounter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

The internal mutable state is protected.

The caller does not need to perform synchronization around every individual operation.

---

# 13. Thread Safety Through Synchronization

One way to create a thread-safe class is to synchronize access to shared state.

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }
}
```

Conceptually:

```text
Thread 1 ──┐
           │
           v
       [ LOCK ]
           |
           v
       count++
           |
           v
       [ UNLOCK ]

Thread 2
   |
   └── waits for lock
```

Only one thread can enter the synchronized section at a time for the same monitor.

---

# 14. Thread Safety Through Atomic Operations

Synchronization is not the only mechanism.

For simple counters:

```java
AtomicInteger count = new AtomicInteger();

count.incrementAndGet();
```

The operation is performed using atomic concurrency primitives.

Conceptually:

```text
Thread 1 ──┐
Thread 2 ──┼──> AtomicInteger
Thread 3 ──┘
```

The implementation uses mechanisms such as **compare-and-set (CAS)** to provide atomic updates.

Atomic classes are especially useful when the state transition is simple and does not require protecting multiple independent variables as one unit.

---

# 15. Thread Safety Through Concurrent Collections

Java provides specialized concurrent collections.

Examples:

```java
ConcurrentHashMap
ConcurrentLinkedQueue
CopyOnWriteArrayList
BlockingQueue
```

For example:

```java
ConcurrentHashMap<String, Integer> counts =
        new ConcurrentHashMap<>();

counts.put("java", 1);
```

These classes are designed for concurrent access.

However:

> A thread-safe collection does not automatically make a sequence of operations thread-safe.

This distinction is extremely important.

---

# 16. Atomic Operation vs Atomic Sequence

Consider:

```java
if (!map.containsKey(key)) {
    map.put(key, value);
}
```

Even if `map` is a `ConcurrentHashMap`, the **sequence**:

```text
containsKey()
     ↓
put()
```

may not be atomic as a whole.

Two threads could execute:

```text
Thread 1                 Thread 2
--------                 --------
containsKey()
                         containsKey()
returns false
                         returns false
put()
                         put()
```

The individual methods may be thread-safe, but the compound operation may not provide the required atomic behavior.

Use an operation designed for the compound requirement, such as:

```java
map.putIfAbsent(key, value);
```

or:

```java
map.computeIfAbsent(key, k -> createValue(k));
```

This leads to a critical principle:

> Thread-safe individual operations do not automatically make a sequence of operations thread-safe.

---

# 17. Thread Safety and Compound Actions

A **compound action** is an operation that consists of multiple steps that must be treated as one logical unit.

Examples:

```text
check-then-act
read-modify-write
iterate-then-modify
validate-then-update
```

Example:

```java
if (balance >= amount) {
    balance -= amount;
}
```

The entire sequence must be protected if another thread can modify `balance`.

This is why thread safety often requires protecting **invariants and logical operations**, not merely individual variables.

---

# 18. Thread-Safe Composition

Suppose we have two thread-safe objects:

```java
ThreadSafeCounter counter;
ThreadSafeCache cache;
```

It does not automatically follow that a class using both is thread-safe.

Example:

```java
if (counter.get() > 0) {
    cache.remove(key);
    counter.decrement();
}
```

The individual components may be thread-safe, but the overall sequence may still have race conditions.

Thread safety must therefore be considered at the **composition level**.

---

# 19. Encapsulation and Thread Safety

Encapsulation is extremely important.

Consider:

```java
class UserRegistry {

    private final List<String> users =
            new ArrayList<>();

    public synchronized void addUser(String user) {
        users.add(user);
    }

    public List<String> getUsers() {
        return users;
    }
}
```

The internal list is exposed.

A caller can now do:

```java
registry.getUsers().add("another-user");
```

This bypasses the synchronization.

The class therefore cannot fully control access to its mutable state.

A safer implementation:

```java
public synchronized List<String> getUsers() {
    return new ArrayList<>(users);
}
```

or:

```java
public synchronized List<String> getUsers() {
    return List.copyOf(users);
}
```

The general principle:

> A class cannot reliably guarantee thread safety if callers can bypass its synchronization and directly modify its internal mutable state.

---

# 20. Safe Publication

Even if an object is correctly synchronized internally, another concern is:

> How does another thread obtain the object?

This is called **publication**.

Example:

```java
class Config {

    int timeout;

    Config(int timeout) {
        this.timeout = timeout;
    }
}
```

If an object is improperly published between threads, the receiving thread may not have the required visibility guarantees.

Safe publication can be achieved using mechanisms such as:

* synchronization
* volatile references
* static initialization
* final fields used correctly
* concurrent collections
* executor/concurrency mechanisms with appropriate happens-before relationships

This topic will be explored deeply in the Java Memory Model section.

---

# 21. `final` and Thread Safety

Consider:

```java
class User {

    private final String name;
}
```

`final` provides useful guarantees for object construction and visibility.

But:

```java
class User {

    private final List<String> roles =
            new ArrayList<>();
}
```

does not make `roles` immutable.

This is still possible:

```java
roles.add("ADMIN");
```

Therefore:

```text
final reference
      ≠
immutable object
      ≠
automatically thread-safe class
```

---

# 22. `volatile` and Thread Safety

Consider:

```java
private volatile boolean running;
```

`volatile` provides visibility guarantees for accesses to the variable.

For example:

```java
while (running) {
    // work
}
```

If another thread executes:

```java
running = false;
```

the reading thread can observe the updated value according to the Java Memory Model's volatile semantics.

But:

```java
private volatile int count;

count++;
```

is still not generally thread-safe.

Why?

Because:

```text
count++
```

is a compound read-modify-write operation.

Therefore:

```text
volatile
   ↓
visibility + ordering guarantees
   ≠
general mutual exclusion
   ≠
general atomicity
```

---

# 23. Thread Safety and Atomicity

Thread safety often requires atomicity.

Suppose:

```java
count++;
```

needs to appear as one indivisible logical operation.

Then we need something such as:

```java
synchronized
```

or:

```java
AtomicInteger
```

depending on the requirements.

However, thread safety is broader than atomicity.

A class may need:

```text
Atomicity
+
Visibility
+
Ordering
+
Invariant preservation
```

---

# 24. Thread Safety and Visibility

Consider:

```java
class Worker {

    private boolean running = true;

    public void stop() {
        running = false;
    }

    public void run() {
        while (running) {
            // work
        }
    }
}
```

If `running` is not properly synchronized or volatile, there can be visibility problems.

The worker thread may not observe the update as expected under the Java Memory Model.

A common solution:

```java
private volatile boolean running = true;
```

Now the variable has volatile visibility semantics.

---

# 25. Thread Safety and Ordering

Concurrent programs also require correct ordering.

For example:

```java
data = 42;
ready = true;
```

Another thread might need to guarantee:

```text
If ready == true
       ↓
data must be visible as 42
```

Simply having two ordinary variables does not automatically establish the required cross-thread ordering.

Mechanisms such as:

```text
synchronized
volatile
Lock
Atomic variables
```

can establish the necessary happens-before relationships.

---

# 26. Thread Safety Is Not the Same as Synchronization

This distinction is important.

Synchronization is a **mechanism**.

Thread safety is a **property/guarantee**.

```text
Synchronization
     |
     +---- mechanism

Thread Safety
     |
     +---- correctness property
```

A class can be thread-safe without using explicit `synchronized` methods.

For example:

```java
AtomicInteger
ConcurrentHashMap
immutable objects
```

may provide thread-safe behavior through other mechanisms.

---

# 27. Thread Safety Is Not the Same as Performance

A heavily synchronized implementation might be correct but slow.

Example:

```java
public synchronized void process() {

    // expensive operation
}
```

This may force all threads to execute the expensive operation serially.

A better design might reduce the critical section:

```java
public void process() {

    // expensive work outside lock

    synchronized (this) {
        // only shared-state update
    }
}
```

However, reducing locking is not automatically better. The first priority is correctness.

The correct order is:

```text
Correctness
    ↓
Measure
    ↓
Identify contention
    ↓
Optimize
```

---

# 28. Thread Safety and Stateless Classes

Stateless classes are often easier to make thread-safe.

Example:

```java
class TaxCalculator {

    public double calculate(double amount) {
        return amount * 0.18;
    }
}
```

There is no request-specific mutable state.

Multiple threads can safely call:

```java
calculate(...)
```

concurrently.

This is one reason stateless service design is common in backend applications.

---

# 29. Thread-Safe Singleton

Singletons deserve special attention because one instance can be shared by many threads.

Bad:

```java
class Singleton {

    private static Singleton instance;

    private int count;
}
```

If `count` is mutable and accessed concurrently, it requires appropriate synchronization.

A singleton does not automatically mean thread-safe.

```text
Singleton
   ↓
One object
   ↓
Potentially many threads
   ↓
Shared state
```

Therefore singleton design and thread safety must be considered separately.

---

# 30. Thread Safety in Spring Services

A common backend scenario:

```java
@Service
public class PaymentService {

    private int counter;

    public void process() {
        counter++;
    }
}
```

Spring commonly manages service beans as singleton-scoped objects.

Therefore:

```text
Request 1 ──┐
Request 2 ──┤
Request 3 ──┼──> same PaymentService instance
Request 4 ──┘
```

If the service contains mutable instance fields, those fields may be shared across requests.

A preferred design is generally:

```java
@Service
public class PaymentService {

    public PaymentResult process(Payment payment) {

        // request-specific state remains local

        return result;
    }
}
```

Shared state should be introduced only when it is actually required.

---

# 31. Thread Safety in Caches

A cache is a common example of legitimate shared mutable state.

```java
class Cache {

    private final Map<String, Object> data =
            new HashMap<>();
}
```

Multiple threads may need to:

```text
read
write
remove
compute
expire
```

cache entries concurrently.

Using:

```java
ConcurrentHashMap
```

can solve many low-level concurrency concerns.

But cache-level correctness may still require compound atomic operations.

For example:

```java
if (!cache.containsKey(key)) {
    cache.put(key, load(key));
}
```

should generally be replaced by an atomic cache operation where appropriate.

---

# 32. Thread Safety in Counters

Different requirements lead to different implementations.

### Simple synchronized counter

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }
}
```

### Atomic counter

```java
AtomicInteger count = new AtomicInteger();

count.incrementAndGet();
```

### High-contention counter

```java
LongAdder counter = new LongAdder();

counter.increment();
```

These are not interchangeable in every situation.

The choice depends on:

* contention
* required semantics
* read frequency
* update frequency
* performance requirements
* whether exact atomic reads are required

---

# 33. Thread Safety and Collections

A normal collection such as:

```java
ArrayList
HashMap
HashSet
```

should not be assumed to be safe for concurrent modification.

Possible solutions include:

```java
Collections.synchronizedList(...)
```

or:

```java
CopyOnWriteArrayList
```

or:

```java
ConcurrentHashMap
```

or:

```java
BlockingQueue
```

The correct choice depends on the access pattern.

---

# 34. Thread Safety and Iteration

Even when a collection supports concurrent access, iteration semantics matter.

For example:

```java
ConcurrentHashMap<String, User> map;
```

provides weakly consistent iterators.

That is different from a simple collection protected by a global lock.

Therefore, when evaluating a concurrent data structure, ask:

```text
Can I read concurrently?
Can I write concurrently?
What happens during iteration?
Are updates immediately visible?
Can elements be skipped?
Can elements appear more than once?
Is a consistent snapshot guaranteed?
```

Thread safety includes understanding these documented semantics.

---

# 35. Thread Safety and API Contracts

A thread-safe API should clearly communicate its concurrency guarantees.

For example, documentation may specify:

```text
Thread-safe
```

or:

```text
Methods are individually thread-safe, but compound actions
must be externally synchronized.
```

This distinction is critical.

A class may guarantee thread safety for:

```java
put()
get()
remove()
```

but not guarantee that:

```text
get() + modify() + put()
```

is atomic.

---

# 36. Levels of Thread Safety

A useful mental model is:

```text
Level 1
Immutable
    ↓
No mutation

Level 2
Thread Confined
    ↓
One thread owns state

Level 3
Thread Safe Operations
    ↓
Individual operations are safe

Level 4
Thread Safe Component
    ↓
Class invariants remain correct

Level 5
Thread Safe Composition
    ↓
Multiple components cooperate safely

Level 6
Concurrent System
    ↓
Correctness across threads/processes/services
```

As systems become larger, thread safety becomes increasingly about **coordination and invariants**, not merely locks.

---

# 37. Common Thread-Safety Mistakes

## Mistake 1 — "The method is small, so it is thread-safe"

Method size has nothing to do with thread safety.

```java
count++;
```

is one line and still unsafe under concurrent access.

---

## Mistake 2 — "The field is private, so it is safe"

Incorrect.

```java
private int count;
```

does not provide synchronization.

---

## Mistake 3 — "The collection is concurrent, so everything is atomic"

Incorrect.

A concurrent collection may make individual operations safe while compound operations still require coordination.

---

## Mistake 4 — "volatile makes everything thread-safe"

Incorrect.

`volatile` provides specific visibility and ordering guarantees.

It does not provide general mutual exclusion or compound-operation atomicity.

---

## Mistake 5 — "final makes the object immutable"

Incorrect.

```java
final List<String> list = new ArrayList<>();
```

The reference is final, but the list is mutable.

---

## Mistake 6 — "Using synchronized everywhere is the safest design"

Not necessarily.

Excessive synchronization can create:

* contention
* deadlocks
* poor scalability
* unnecessary serialization
* increased latency

---

## Mistake 7 — Ignoring object publication

A class may have correct synchronization internally but still be incorrectly published or used.

Safe publication is an important part of concurrent design.

---

# 38. How to Design a Thread-Safe Class

A practical process:

### Step 1 — Identify mutable state

```text
What can change?
```

### Step 2 — Identify ownership

```text
Who can access it?
Who can modify it?
```

### Step 3 — Identify invariants

```text
What must always remain true?
```

### Step 4 — Identify compound operations

Look for:

```text
check-then-act
read-modify-write
validate-then-update
```

### Step 5 — Choose the simplest mechanism

Possible choices:

```text
immutability
thread confinement
synchronized
Lock
Atomic*
Concurrent Collections
message passing
```

### Step 6 — Encapsulate state

Do not expose mutable internals unnecessarily.

### Step 7 — Consider publication

Ensure other threads obtain the object safely.

### Step 8 — Test concurrent behavior

Test:

```text
race conditions
contention
deadlocks
visibility
invariants
```

---

# 39. Example: Designing a Thread-Safe Counter

## Unsafe

```java
class Counter {

    private int count;

    public void increment() {
        count++;
    }

    public int get() {
        return count;
    }
}
```

## Synchronized

```java
class Counter {

    private int count;

    public synchronized void increment() {
        count++;
    }

    public synchronized int get() {
        return count;
    }
}
```

## Atomic

```java
class Counter {

    private final AtomicInteger count =
            new AtomicInteger();

    public void increment() {
        count.incrementAndGet();
    }

    public int get() {
        return count.get();
    }
}
```

The correct implementation depends on the requirements and workload.

---

# 40. Example: Thread-Safe Bank Account

Unsafe:

```java
class BankAccount {

    private int balance;

    public void withdraw(int amount) {

        if (balance >= amount) {
            balance -= amount;
        }
    }
}
```

The check and update must be treated as one logical operation.

One simple solution:

```java
class BankAccount {

    private int balance;

    public synchronized boolean withdraw(int amount) {

        if (balance >= amount) {
            balance -= amount;
            return true;
        }

        return false;
    }

    public synchronized void deposit(int amount) {
        balance += amount;
    }

    public synchronized int getBalance() {
        return balance;
    }
}
```

The important point is not the `synchronized` keyword itself.

The important point is that:

```text
check balance
      +
modify balance
```

must preserve the account invariant as one coordinated operation.

---

# 41. Thread Safety vs Reentrancy

These concepts are related but different.

**Thread safety** asks:

> Can multiple threads use this component concurrently without violating correctness?

**Reentrancy** asks:

> Can the same thread safely enter an operation again while it is already executing it?

For example:

```java
synchronized
```

uses reentrant monitors.

A thread holding an intrinsic lock can acquire the same lock again.

```text
Thread
  |
  v
lock
  |
  v
method A
  |
  v
method B
  |
  v
same lock again
```

Reentrancy will become important when studying `synchronized` and `ReentrantLock`.

---

# 42. Thread Safety vs Lock-Free

Thread-safe code does not necessarily mean lock-free.

These are separate properties.

```text
Thread Safe
    |
    +-- synchronized
    |
    +-- locks
    |
    +-- atomics
    |
    +-- immutable
    |
    +-- concurrent collections
```

Some thread-safe implementations use locks.

Others use lock-free or non-blocking algorithms.

The goal is correctness first.

---

# 43. Thread Safety vs Scalability

A class can be thread-safe but poorly scalable.

Example:

```java
public synchronized void process() {
    // expensive operation
}
```

This is potentially thread-safe but forces all callers through one lock.

A highly concurrent system may instead use:

```text
partitioning
sharding
lock striping
atomic operations
concurrent collections
message passing
thread confinement
```

Therefore:

```text
Thread Safety
     ≠
High Performance
     ≠
High Scalability
```

They are related but distinct properties.

---

# 44. Deep Mental Model

Think about thread safety as an **ownership + coordination problem**.

```text
             Mutable State
                   |
              Who owns it?
                   |
        +----------+----------+
        |                     |
     One thread           Many threads
        |                     |
        v                     v
   Confinement          Need coordination
                              |
             +----------------+----------------+
             |                |                |
             v                v                v
        Immutability     Synchronization    Atomicity
             |                |                |
             +----------------+----------------+
                              |
                              v
                       Thread Safety
```

The deeper question is:

> What guarantees must exist between concurrent operations so that the object's invariants remain valid?

That question leads directly into the Java Memory Model.

---

# 45. Relationship With Other Concepts

```text
Shared Mutable State
        |
        v
   Thread Safety
        |
        +-------------------+
        |                   |
        v                   v
    Atomicity           Visibility
        |                   |
        +---------+---------+
                  |
                  v
               Ordering
                  |
                  v
          Happens-Before
                  |
                  v
       Java Memory Model
```

Synchronization mechanisms such as:

```text
synchronized
Lock
volatile
Atomic*
Concurrent Collections
```

provide different guarantees within this model.

---

# 46. Interview Questions

## Basic

### Q1. What is thread safety?

Thread safety is the property of code behaving correctly when accessed concurrently by multiple threads according to its contract.

### Q2. Is shared state always unsafe?

No. Immutable or correctly coordinated shared state can be safely accessed by multiple threads.

### Q3. What makes shared mutable state dangerous?

Concurrent operations can interfere with one another and cause race conditions, lost updates, visibility problems, and invalid object states.

### Q4. Is `private` enough to make a variable thread-safe?

No. `private` controls access from other classes; it does not coordinate threads.

### Q5. Does `final` make an object immutable?

No. `final` prevents reassignment of the reference. The referenced object can still be mutable.

---

# 47. Intermediate Interview Questions

### Q6. What are common ways to achieve thread safety?

* Immutability
* Thread confinement
* Synchronization
* Explicit locks
* Atomic variables
* Concurrent collections
* Message passing

### Q7. Can a thread-safe collection still be used incorrectly?

Yes. Individual operations may be thread-safe while a compound sequence of operations is not atomic.

### Q8. What is a compound action?

An operation consisting of multiple steps that must be treated as one logical unit.

Examples:

```text
check-then-act
read-modify-write
validate-then-update
```

### Q9. Why is stateless design useful for concurrency?

Because it minimizes shared mutable state and allows independent requests to execute concurrently without coordinating request-specific state.

---

# 48. Advanced Interview Questions

### Q10. Can you have a thread-safe class without using `synchronized`?

Yes.

Examples include:

```text
immutable classes
AtomicInteger
ConcurrentHashMap
CopyOnWriteArrayList
```

### Q11. Is thread safety compositional?

Not automatically.

Two thread-safe components do not necessarily make the composition thread-safe if operations across them must be coordinated.

### Q12. Why doesn't `volatile` make `count++` thread-safe?

Because `count++` is a compound read-modify-write operation. `volatile` provides visibility and ordering guarantees but not mutual exclusion or general compound-operation atomicity.

### Q13. What is safe publication?

Safe publication is the process of making an object visible to other threads in a way that guarantees those threads observe the object's properly constructed state according to the Java Memory Model.

### Q14. How would you design a thread-safe class?

Identify mutable state, define ownership and invariants, identify compound actions, choose an appropriate concurrency mechanism, encapsulate state, ensure safe publication, and test concurrent behavior.

---

# 49. SDE2/SDE3 Discussion Points

At higher-level interviews, avoid stopping at:

> "I will use `synchronized`."

Instead discuss:

```text
1. What state is shared?

2. What invariant must be maintained?

3. Can sharing be eliminated?

4. Can the state be made immutable?

5. Can ownership be confined?

6. What operations need atomicity?

7. What visibility guarantees are required?

8. What synchronization granularity is appropriate?

9. What is the contention profile?

10. What happens under high concurrency?

11. Could lock contention become a bottleneck?

12. Could a concurrent data structure be more appropriate?

13. How will the design behave under failure?

14. How will the implementation be tested?
```

This demonstrates actual concurrency design knowledge rather than API memorization.

---

# 50. Key Takeaways

```text
1. Thread safety means preserving correctness under concurrent execution.

2. Thread safety is a behavioral property, not simply the presence
   of synchronized.

3. Shared mutable state is one of the primary sources of concurrency bugs.

4. Immutability is one of the simplest ways to achieve safe sharing.

5. Thread confinement eliminates sharing rather than synchronizing it.

6. Stateless design significantly reduces concurrency complexity.

7. Synchronization is a mechanism for achieving certain thread-safety
   guarantees, not the definition of thread safety.

8. Atomic operations are useful for simple state transitions.

9. Concurrent collections provide thread-safe operations but do not
   automatically make compound operations atomic.

10. Individual thread-safe operations do not necessarily make a
    sequence of operations thread-safe.

11. Encapsulation is essential for protecting mutable state.

12. private does not mean thread-safe.

13. final does not mean immutable.

14. volatile does not make compound operations atomic.

15. Thread safety involves atomicity, visibility, ordering, and
    preservation of invariants.

16. A thread-safe component can still be poorly scalable.

17. Correctness should come before concurrency optimization.

18. The fundamental question is:
    "Who owns this mutable state, and how is access coordinated?"

19. At higher levels, thread safety becomes an ownership,
    coordination, and invariant-preservation problem.
```

---

# 51. Next Topic

The next file should be:

```text
02-Concurrency-Fundamentals/
├── 01-Concurrency-vs-Parallelism.md
├── 02-Shared-State-and-Mutable-State.md
├── 03-Thread-Safety.md                    ← Current
├── 04-Race-Conditions-and-Critical-Sections.md  ← Next
└── 05-Atomicity-Visibility-and-Ordering.md
```

The next topic, **Race Conditions and Critical Sections**, should build directly on shared mutable state and thread safety and go deeper into **lost updates, check-then-act races, read-modify-write races, critical-section boundaries, interleavings, and how to identify races from code**.

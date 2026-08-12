# Shared State and Mutable State

## 1. Overview

Multithreading becomes difficult when multiple threads can access and modify the same data.

Two concepts are fundamental to understanding these problems:

* **Shared State** — data that can be accessed by multiple threads.
* **Mutable State** — data whose value can change after it is created.

The combination of **shared + mutable state** is one of the primary sources of concurrency bugs.

```text
Multiple Threads
       |
       v
 Shared Data
       |
       v
 Mutable State
       |
       +----------------------+
       |                      |
       v                      v
   Safe Access            Unsafe Access
       |                      |
       v                      v
Synchronization        Race Conditions
Atomic Operations      Visibility Problems
Immutability           Lost Updates
                         Data Corruption
```

A key principle:

> The hardest concurrency problems usually arise when mutable state is shared between threads.

---

# 2. What Is State?

**State** is the data that represents the current condition or information of an object, application, or system.

For example:

```java
class BankAccount {

    private double balance;

    public BankAccount(double balance) {
        this.balance = balance;
    }
}
```

Here:

```text
balance
   |
   +-- represents the state of BankAccount
```

If the balance is `1000`, the object is in one state.

If the balance becomes `1500`, the object is in another state.

---

# 3. Mutable State

Mutable state is state that can change after an object has been created.

Example:

```java
class Counter {

    private int count = 0;

    public void increment() {
        count++;
    }
}
```

`count` is mutable because its value can change:

```text
0
↓
1
↓
2
↓
3
```

Other examples of mutable state:

```java
List<String> users = new ArrayList<>();

Map<String, Integer> balances = new HashMap<>();

int counter = 0;

boolean running = true;
```

All of these can change during program execution.

---

# 4. Immutable State

Immutable state cannot be changed after the object has been created.

For example:

```java
String name = "Pintu";
```

The `String` object itself is immutable.

Operations that appear to modify a string actually create another object:

```java
String name = "Pintu";

name = name + " Kumar";
```

Conceptually:

```text
"Pintu"
   |
   | create new String
   v
"Pintu Kumar"
```

The original `"Pintu"` object was not modified.

---

# 5. Mutable vs Immutable

| Property                    | Mutable          | Immutable                     |
| --------------------------- | ---------------- | ----------------------------- |
| Can state change?           | Yes              | No                            |
| Can be shared safely?       | Requires care    | Generally much easier         |
| Synchronization requirement | Often required   | Usually unnecessary for state |
| Example                     | `ArrayList`      | `String`                      |
| Concurrency risk            | Higher           | Lower                         |
| Thread safety               | Must be designed | Often naturally safer         |

Important:

> Immutability does not automatically make an entire system thread-safe, but immutable objects greatly reduce the amount of synchronization required.

---

# 6. What Is Shared State?

State becomes **shared state** when multiple threads can access the same data.

Consider:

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

Now:

```java
Counter counter = new Counter();

Thread thread1 = new Thread(counter::increment);
Thread thread2 = new Thread(counter::increment);
```

Both threads access the same `Counter` object.

Therefore:

```text
Thread 1
   |
   v
 Counter
   ^
   |
Thread 2
```

The `count` variable is shared state.

---

# 7. Local State vs Shared State

Consider:

```java
public void process() {

    int result = 10;

    // use result
}
```

If each thread executes this method independently, each invocation gets its own local `result`.

Conceptually:

```text
Thread 1 Stack
-------------
result = 10

Thread 2 Stack
-------------
result = 10
```

The variables are independent.

Now consider:

```java
class Service {

    private int result;

    public void process() {
        result++;
    }
}
```

If multiple threads use the same `Service` instance:

```text
             Service
          +-----------+
          | result    |
          +-----------+
             ^     ^
             |     |
        Thread 1 Thread 2
```

`result` is shared.

This distinction is extremely important.

---

# 8. Where Does Shared State Usually Live?

Shared state commonly exists in:

### 8.1 Instance fields

```java
class Counter {

    private int count;
}
```

If multiple threads share the same object, `count` is shared.

---

### 8.2 Static fields

```java
class Metrics {

    private static long requestCount;
}
```

A static field belongs to the class rather than a particular object.

Therefore it can easily become shared across threads.

---

### 8.3 Shared collections

```java
List<String> users = new ArrayList<>();
```

If multiple threads access the same list:

```text
Thread 1 ──┐
           ├──> users
Thread 2 ──┘
```

the collection becomes shared mutable state.

---

### 8.4 Caches

```java
Map<String, User> cache;
```

A shared cache is a common source of concurrency concerns.

---

### 8.5 Singleton objects

```java
class UserService {

    private static final UserService INSTANCE = new UserService();
}
```

If the singleton contains mutable fields, those fields may be accessed by many threads.

---

### 8.6 Shared resources

Examples:

* database connections
* files
* sockets
* queues
* in-memory caches
* connection pools
* counters
* metrics
* configuration objects

---

# 9. Why Shared Mutable State Is Dangerous

Suppose:

```java
class Counter {

    private int count = 0;

    public void increment() {
        count++;
    }
}
```

Two threads execute:

```java
counter.increment();
```

A developer might think:

```text
count = count + 1
```

is one operation.

At the machine/concurrency level, it can be viewed as:

```text
READ count
     ↓
ADD 1
     ↓
WRITE count
```

Suppose:

```text
Initial count = 0
```

Execution:

```text
Thread 1                 Thread 2
--------                 --------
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

Expected result:

```text
2
```

This is a classic **lost update** caused by concurrent access to shared mutable state.

---

# 10. Shared State Is Not Automatically Unsafe

This distinction is important.

Sharing state is not inherently bad.

For example:

```java
class Configuration {

    private final String environment;

    public Configuration(String environment) {
        this.environment = environment;
    }

    public String getEnvironment() {
        return environment;
    }
}
```

If the object is immutable:

```text
Thread 1 ──┐
Thread 2 ──┼──> Immutable Configuration
Thread 3 ──┘
```

multiple threads can safely read it without coordinating modifications.

Therefore:

```text
Shared State
     |
     +-- Immutable
     |      |
     |      +-- Usually easy to share
     |
     +-- Mutable
            |
            +-- Requires careful concurrency design
```

---

# 11. Shared Read-Only State

Shared state that never changes is generally much easier to handle.

Example:

```java
class AppConfig {

    private final String applicationName = "PaymentService";

    public String getApplicationName() {
        return applicationName;
    }
}
```

Multiple threads can read it:

```text
Thread 1 ──┐
Thread 2 ──┼──> applicationName
Thread 3 ──┘
```

No thread needs to modify the value.

This is one reason immutable configuration is preferred in concurrent systems.

---

# 12. Shared Mutable State

Consider:

```java
class Account {

    private double balance;

    public void deposit(double amount) {
        balance += amount;
    }
}
```

If two threads call:

```java
deposit(100);
deposit(200);
```

concurrently, both operations modify the same state.

The operation requires coordination.

One solution is synchronization:

```java
public synchronized void deposit(double amount) {
    balance += amount;
}
```

Now only one thread can execute the critical section at a time for the same object monitor.

---

# 13. Shared State and Thread Safety

Thread safety means that an object or operation behaves correctly when accessed concurrently according to its contract.

Consider:

```java
class Counter {

    private int count = 0;

    public void increment() {
        count++;
    }
}
```

This implementation is not thread-safe if multiple threads call `increment()` concurrently.

One possible solution:

```java
class Counter {

    private int count = 0;

    public synchronized void increment() {
        count++;
    }
}
```

Now the modification is protected by the object's monitor.

Other solutions include:

```java
AtomicInteger
ReentrantLock
LongAdder
```

depending on the workload and requirements.

---

# 14. Three Fundamental Questions

Whenever you encounter a variable in concurrent code, ask:

### Question 1 — Is it shared?

Can multiple threads access the same variable/object?

### Question 2 — Is it mutable?

Can its state change?

### Question 3 — Can accesses happen concurrently?

Can multiple threads read/write it at overlapping times?

This gives a useful mental model:

```text
Shared?
   |
   +-- No --> Usually no shared-state concurrency problem
   |
   +-- Yes
        |
        v
     Mutable?
        |
        +-- No --> Usually much easier
        |
        +-- Yes
             |
             v
       Concurrent Access?
             |
             +-- No --> Usually safe
             |
             +-- Yes --> Concurrency control required
```

---

# 15. Four Common Strategies for Shared Mutable State

There are several ways to deal with shared mutable state.

## 15.1 Avoid Sharing

Prefer local state when possible.

Instead of:

```java
class Service {

    private int result;
}
```

prefer:

```java
public int calculate() {

    int result = 0;

    // calculate

    return result;
}
```

Each invocation gets its own local state.

---

## 15.2 Immutability

Make the state immutable.

```java
final class User {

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

The object can safely be shared because its state cannot be modified after construction.

---

## 15.3 Synchronization

Protect access to mutable state.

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

---

## 15.4 Atomic / Concurrent Data Structures

Use specialized concurrency primitives.

```java
AtomicInteger counter = new AtomicInteger();

counter.incrementAndGet();
```

Or:

```java
ConcurrentHashMap<String, Integer> cache =
        new ConcurrentHashMap<>();
```

These are designed for concurrent access.

---

# 16. Encapsulation of Shared Mutable State

A particularly important design principle is:

> Do not expose shared mutable state unnecessarily.

Bad:

```java
class UserService {

    public List<String> users = new ArrayList<>();
}
```

Any thread can directly modify the collection.

Better:

```java
class UserService {

    private final List<String> users = new ArrayList<>();

    public synchronized void addUser(String user) {
        users.add(user);
    }

    public synchronized List<String> getUsers() {
        return new ArrayList<>(users);
    }
}
```

The mutable state remains encapsulated.

---

# 17. Defensive Copies

Returning a mutable internal object can accidentally expose shared state.

Bad:

```java
public List<String> getUsers() {
    return users;
}
```

The caller now has direct access to the internal mutable collection.

Better:

```java
public List<String> getUsers() {
    return new ArrayList<>(users);
}
```

Or, depending on the API contract:

```java
public List<String> getUsers() {
    return List.copyOf(users);
}
```

The second approach provides an unmodifiable snapshot.

---

# 18. Thread Confinement

Another powerful technique is **thread confinement**.

The idea:

> Keep mutable state accessible to only one thread.

Conceptually:

```text
Thread 1
   |
   v
Mutable State A

Thread 2
   |
   v
Mutable State B
```

There is no shared mutable state between the threads.

Examples include:

* local variables
* stack-confined state
* thread-local state
* actor-style ownership models

---

# 19. ThreadLocal

Java provides `ThreadLocal` for associating a value with a particular thread.

Example:

```java
ThreadLocal<Integer> value =
        ThreadLocal.withInitial(() -> 0);

value.set(100);

System.out.println(value.get());
```

Conceptually:

```text
Thread 1 ---> value = 100
Thread 2 ---> value = 200
Thread 3 ---> value = 300
```

Each thread gets its own value.

However, `ThreadLocal` should not be used as a general solution for concurrency. It changes the ownership model rather than making shared state safe.

Thread-local state is especially relevant when dealing with:

* request context
* tracing context
* per-thread state
* framework internals

With thread pools and virtual threads, lifecycle and cleanup considerations become particularly important.

---

# 20. Shared Mutable State in Web Applications

Consider a Spring service:

```java
@Service
public class PaymentService {

    private int requestCount;

    public void processPayment() {
        requestCount++;
    }
}
```

A typical Spring singleton bean is shared across requests.

Therefore:

```text
Request 1 ──┐
Request 2 ──┤
Request 3 ──┼──> PaymentService
Request 4 ──┘
                 |
                 v
             requestCount
```

Multiple requests may execute concurrently.

Therefore, mutable instance fields in singleton services require careful design.

A safer approach is often:

```java
@Service
public class PaymentService {

    public void processPayment() {

        int requestCount = 0;

        // local state
    }
}
```

or, when shared state is genuinely required, use an appropriate concurrency primitive.

---

# 21. Stateless Design

One of the most useful techniques for concurrent backend systems is **stateless design**.

Instead of:

```java
class PaymentService {

    private Payment currentPayment;
}
```

prefer:

```java
class PaymentService {

    public PaymentResult process(Payment payment) {
        // process payment
        return result;
    }
}
```

The service does not maintain request-specific mutable state.

Conceptually:

```text
Request 1 ──> Stateless Service
Request 2 ──> Stateless Service
Request 3 ──> Stateless Service
```

This dramatically reduces concurrency problems.

---

# 22. Shared Mutable State and Databases

Concurrency does not stop at application memory.

Consider:

```text
Thread 1
   |
   v
Application
   |
   v
Database

Thread 2
   |
   v
Application
   |
   v
Database
```

Both threads may modify the same database record.

For example:

```sql
UPDATE accounts
SET balance = balance - 100
WHERE id = 1;
```

Concurrency control may need to exist at multiple layers:

```text
Application
    ↓
Java synchronization
    ↓
Connection pool
    ↓
Database
    ↓
Transactions
    ↓
Database locking / isolation
```

This is why concurrency in distributed backend systems is broader than Java threads alone.

---

# 23. Shared Mutable State in Caches

Consider:

```java
Map<String, User> cache = new HashMap<>();
```

If multiple threads modify it concurrently:

```text
Thread 1 ──┐
Thread 2 ──┼──> HashMap
Thread 3 ──┘
```

a normal `HashMap` should not be treated as a concurrent data structure.

Depending on the requirements, use:

```java
ConcurrentHashMap
```

or external synchronization.

For example:

```java
ConcurrentHashMap<String, User> cache =
        new ConcurrentHashMap<>();

cache.put("user-1", user);
```

---

# 24. Shared Mutable State and Collections

These are dangerous patterns:

```java
ArrayList
HashMap
HashSet
LinkedList
```

when the same mutable collection is concurrently modified without proper coordination.

For example:

```java
List<Integer> numbers = new ArrayList<>();

Thread t1 = new Thread(() -> numbers.add(1));
Thread t2 = new Thread(() -> numbers.add(2));
```

The collection itself is shared mutable state.

Possible solutions include:

```java
Collections.synchronizedList(...)
```

or a purpose-built concurrent collection such as:

```java
CopyOnWriteArrayList
ConcurrentLinkedQueue
ConcurrentHashMap
```

depending on the access pattern.

---

# 25. Shared State Does Not Mean Shared Variable Only

Shared state can exist at several levels:

```text
Variable
   ↓
Object
   ↓
Collection
   ↓
Cache
   ↓
Database Record
   ↓
Distributed Resource
```

For example:

```text
Multiple Threads
       ↓
Shared Java Object
       ↓
Shared Database Row
       ↓
Shared Distributed Resource
```

Concurrency problems can therefore cross process and machine boundaries.

---

# 26. Local State vs Shared State Example

### Local state

```java
public int calculate(int value) {

    int result = value * 2;

    return result;
}
```

Each invocation owns its `result`.

### Shared state

```java
class Calculator {

    private int result;

    public void calculate(int value) {
        result = value * 2;
    }
}
```

If the same `Calculator` object is used by multiple threads, `result` is shared.

---

# 27. A Practical Rule

When designing concurrent code, prefer this order:

```text
1. Avoid shared state
       ↓
2. Prefer immutable state
       ↓
3. Confine mutable state
       ↓
4. Use thread-safe data structures
       ↓
5. Use atomic operations where appropriate
       ↓
6. Use locks/synchronization when necessary
```

This is not an absolute law, but it is an excellent design heuristic.

---

# 28. Common Mistakes

## Mistake 1 — Assuming instance variables are thread-local

```java
class Service {

    private int count;
}
```

Instance variables belong to the object, not to the thread.

If multiple threads share the object, they share the field.

---

## Mistake 2 — Assuming `private` makes state thread-safe

```java
private int count;
```

`private` provides encapsulation, not thread safety.

---

## Mistake 3 — Assuming `final` makes everything thread-safe

```java
private final List<String> users = new ArrayList<>();
```

The reference cannot be reassigned:

```java
users = anotherList; // not allowed
```

but the list itself remains mutable:

```java
users.add("Pintu"); // allowed
```

Therefore:

```text
final reference
      ≠
immutable object
```

---

## Mistake 4 — Assuming `volatile` makes compound operations atomic

```java
private volatile int count;

count++;
```

`volatile` provides visibility and ordering guarantees, but it does not turn `count++` into an atomic read-modify-write operation.

Use an appropriate atomic primitive or synchronization when atomicity is required.

---

## Mistake 5 — Using synchronization everywhere

Synchronization can solve correctness problems, but unnecessary locking can introduce:

* contention
* reduced throughput
* latency
* deadlocks
* complexity

The goal is not:

> "Use as many locks as possible."

The goal is:

> "Protect the state that requires protection with the simplest correct concurrency mechanism."

---

# 29. Deep Mental Model

A useful way to think about shared mutable state is:

```text
                 SHARED STATE
                      |
              Is it mutable?
                 /          \
               No            Yes
               |              |
          Usually safe     Who owns it?
                              |
                   +----------+----------+
                   |          |          |
                   v          v          v
               One thread   Many       External
               owns it      threads     system
                   |          |          |
                   |          v          v
                   |      Synchronize   Transactions /
                   |      or atomics    distributed coordination
                   |
                   v
              Thread confinement
```

The fundamental problem is **ownership**.

Ask:

> Which thread is allowed to change this state, and what guarantees exist when another thread accesses it?

---

# 30. Relationship With Other Concurrency Concepts

Shared mutable state is the foundation for understanding many later topics.

```text
Shared Mutable State
        |
        +----> Race Conditions
        |
        +----> Critical Sections
        |
        +----> Thread Safety
        |
        +----> Atomicity
        |
        +----> Visibility
        |
        +----> Ordering
        |
        +----> synchronized
        |
        +----> Locks
        |
        +----> Atomic Variables
        |
        +----> Concurrent Collections
        |
        +----> Java Memory Model
        |
        +----> Deadlocks
```

This is why this concept should be understood before learning synchronization mechanisms.

---

# 31. Interview Perspective

### Basic

**Q: What is shared state?**

Shared state is data that can be accessed by multiple threads.

**Q: What is mutable state?**

Mutable state is state whose value can change after creation.

**Q: Why is shared mutable state dangerous?**

Because multiple threads may concurrently read and modify the same state, causing race conditions, lost updates, visibility problems, or inconsistent state.

---

### Intermediate

**Q: Is shared state always unsafe?**

No. Immutable or properly synchronized shared state can be safely accessed concurrently.

**Q: Does `private` make a field thread-safe?**

No. `private` only controls accessibility.

**Q: Does `final` make an object immutable?**

No. `final` prevents reassignment of the reference; the referenced object may still be mutable.

**Q: How can shared mutable state be controlled?**

Common approaches include:

* immutability
* thread confinement
* synchronization
* locks
* atomic variables
* concurrent collections
* message passing

---

### Advanced

**Q: Why is `count++` unsafe even when `count` is an integer?**

Because it is a read-modify-write operation rather than a single indivisible operation.

```text
READ
 ↓
MODIFY
 ↓
WRITE
```

Another thread can interleave between these operations.

---

**Q: Can `volatile` solve shared mutable state problems?**

Not generally.

`volatile` can solve certain visibility and ordering problems, but it does not provide general mutual exclusion or make compound operations atomic.

---

**Q: What is the best way to eliminate concurrency bugs?**

Often, the best solution is to reduce or eliminate shared mutable state rather than attempting to synchronize every access.

---

# 32. Key Takeaways

```text
1. State = data representing the current condition of an object/system.

2. Mutable state = state that can change.

3. Shared state = state accessible by multiple threads.

4. Shared mutable state is a major source of concurrency bugs.

5. Shared state itself is not inherently unsafe.

6. Immutable shared state is significantly easier to reason about.

7. Local variables are generally thread-confined.

8. Instance fields can become shared when objects are shared.

9. static fields are commonly shared across threads.

10. private does not mean thread-safe.

11. final reference does not mean immutable object.

12. volatile does not make compound operations atomic.

13. Thread confinement can eliminate the need for synchronization.

14. Stateless design reduces concurrency complexity.

15. When sharing mutable state is necessary, use the appropriate
    synchronization, atomic, or concurrent data structure.

16. Always think about ownership:
    "Who can modify this state, and how do other threads observe it?"
```

---

# 33. Next Topic

The next concept should be:

```text
02-Concurrency-Fundamentals/
    ├── 01-Concurrency-vs-Parallelism.md
    ├── 02-Shared-State-and-Mutable-State.md  ← Current
    ├── 03-Thread-Safety.md                    ← Next
    ├── 04-Race-Conditions-and-Critical-Sections.md
    └── 05-Atomicity-Visibility-and-Ordering.md
```

`Thread-Safety.md` should build directly on this file and explain **what it actually means for an object to be thread-safe, different levels of thread safety, thread-safe classes, safety guarantees, and how to design thread-safe Java classes**.

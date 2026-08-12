# Java Memory Model (JMM)

## 1. Overview

The **Java Memory Model (JMM)** defines the rules for how multiple threads interact with memory in a Java program.

It answers fundamental concurrency questions such as:

* When does one thread's write become visible to another thread?
* Can operations be reordered?
* What does `volatile` guarantee?
* What does `synchronized` guarantee?
* What does locking mean from a memory perspective?
* When is an object safely published?
* What is the **happens-before** relationship?
* Why can apparently correct multithreaded code fail?

Understanding the JMM is essential for understanding:

```text
Thread Safety
        ↓
Atomicity
        ↓
Visibility
        ↓
Ordering
        ↓
volatile
        ↓
synchronized
        ↓
Locks
        ↓
Atomic Variables
        ↓
Concurrent Collections
```

The JMM is therefore the theoretical foundation behind much of Java concurrency.

---

# 2. Why Do We Need a Memory Model?

A simple mental model of Java execution is:

```text
Thread
   ↓
Read variable
   ↓
Modify variable
   ↓
Write variable
```

But modern computers do not execute programs using only one shared memory location.

A simplified architecture looks like:

```text
                Main Memory
                    │
        ┌───────────┴───────────┐
        │                       │
     CPU Core 1              CPU Core 2
        │                       │
     Cache 1                  Cache 2
        │                       │
     Thread A                Thread B
```

Each CPU core may have caches and buffers, and the compiler/JIT/CPU may reorder operations when doing so does not violate the rules visible to a single thread.

Therefore:

```java
int value = 0;
```

does not mean that every thread will necessarily observe every update immediately.

The JMM establishes the rules that determine which observations are legal.

---

# 3. The Three Fundamental Properties

Concurrency correctness is commonly discussed in terms of:

```text
                Thread Safety
                     │
        ┌────────────┼────────────┐
        ↓            ↓            ↓
    Atomicity     Visibility    Ordering
```

## 3.1 Atomicity

An operation is atomic when it appears to happen as one indivisible operation.

For example:

```java
counter++;
```

looks like one operation but conceptually consists of:

```text
read counter
     ↓
add 1
     ↓
write counter
```

Therefore:

```java
counter++;
```

is **not generally atomic** when multiple threads access the same mutable variable.

---

## 3.2 Visibility

Visibility means that when one thread changes a value, another thread can eventually observe the change according to the JMM rules.

Example:

```java
class Task {
    boolean running = true;

    void stop() {
        running = false;
    }

    void work() {
        while (running) {
            // work
        }
    }
}
```

One thread may execute:

```java
running = false;
```

while another executes:

```java
while (running) {
}
```

Without an appropriate synchronization mechanism, there is no valid guarantee that the second thread will observe the update in the required way.

---

## 3.3 Ordering

Ordering describes the constraints on the order in which operations become observable.

Consider:

```java
int x = 0;
boolean ready = false;
```

Thread A:

```java
x = 42;
ready = true;
```

Thread B:

```java
if (ready) {
    System.out.println(x);
}
```

Without proper synchronization, simply seeing:

```text
ready == true
```

does not by itself provide the required cross-thread ordering guarantee for observing:

```text
x == 42
```

The JMM defines which orderings are guaranteed.

---

# 4. The Java Memory Model Is Not the Same as Main Memory

A common misconception is:

> "The JMM defines where variables physically live."

It does not.

The JMM is primarily a **behavioral specification**.

It defines what executions and observations are legal.

It does not require a specific physical implementation such as:

```text
Thread → L1 Cache → L2 Cache → RAM
```

A JVM may use many implementation techniques while still satisfying the JMM.

Therefore:

```text
JMM
 ↓
Defines correctness guarantees
```

rather than:

```text
JMM
 ↓
Defines exact hardware implementation
```

---

# 5. Java Memory Areas vs Java Memory Model

These concepts are related but different.

## Java Runtime Memory Areas

The JVM specification defines runtime data areas such as:

```text
Heap
Method Area
JVM Stacks
PC Registers
Native Method Stacks
```

These describe JVM runtime structures.

## Java Memory Model

The JMM describes:

```text
Thread interactions
Memory visibility
Ordering
Synchronization
Happens-before relationships
```

Therefore:

```text
JVM Memory Areas
        ≠
Java Memory Model
```

This distinction is important in interviews.

---

# 6. Shared Memory and Threads

Threads in the same Java process can access shared objects.

For example:

```java
class Counter {
    int value;
}
```

If multiple threads access the same `Counter` instance:

```text
             Counter Object
                  │
          ┌───────┴───────┐
          │               │
       Thread A        Thread B
          │               │
        read/write      read/write
```

The shared mutable state creates the possibility of:

* Race conditions
* Visibility problems
* Lost updates
* Incorrect ordering
* Data corruption

Therefore, shared mutable state must be carefully coordinated.

---

# 7. The JMM and Compiler Optimizations

Java source code is not necessarily executed exactly in source-code order.

The execution pipeline is roughly:

```text
Java Source
     ↓
Java Compiler
     ↓
Bytecode
     ↓
JVM
     ↓
JIT Compiler
     ↓
Machine Code
     ↓
CPU
```

Optimizations may include:

* Instruction reordering
* Dead-code elimination
* Common subexpression elimination
* Register allocation
* Loop optimizations

The JVM and CPU are allowed to perform optimizations as long as the resulting behavior remains valid under the Java memory model.

This becomes complicated when multiple threads are involved.

---

# 8. Instruction Reordering

Consider:

```java
a = 1;
b = 2;
```

A compiler or CPU may be able to execute these operations in a different physical order if there is no dependency requiring the original order.

For a single-threaded program, this can be perfectly safe.

The problem appears when another thread observes these operations.

For example:

```java
int x = 0;
int y = 0;
```

Thread A:

```java
x = 1;
int r1 = y;
```

Thread B:

```java
y = 1;
int r2 = x;
```

Without appropriate synchronization, surprising outcomes may be possible under the JMM.

This is one reason why reasoning about concurrent programs purely from source-code order is dangerous.

---

# 9. Happens-Before

The most important concept in the JMM is:

> **Happens-before**

A happens-before relationship establishes ordering and visibility guarantees between actions.

If:

```text
Action A happens-before Action B
```

then the effects of A are guaranteed to be visible to B according to the JMM.

It also constrains the allowed reordering between those actions.

Conceptually:

```text
A
│
│ happens-before
↓
B
```

This does **not** necessarily mean that A and B execute immediately one after another.

It means that the Java memory model establishes the required ordering relationship.

A detailed treatment belongs in:

```text
11-Java-Memory-Model/
└── 02-Happens-Before.md
```

---

# 10. Important Happens-Before Relationships

The JMM defines several important happens-before rules.

## 10.1 Program Order

Within a single thread:

```java
int x = 10;
int y = 20;
```

The first action happens-before the second action in program order.

Conceptually:

```text
Thread A

x = 10
  │
  ↓
y = 20
```

---

## 10.2 Monitor Unlock → Subsequent Lock

An unlock of a monitor happens-before every subsequent lock of that same monitor.

For example:

```java
synchronized (lock) {
    value = 42;
}
```

Another thread:

```java
synchronized (lock) {
    System.out.println(value);
}
```

The monitor synchronization establishes the required visibility relationship.

---

## 10.3 Volatile Write → Subsequent Volatile Read

A write to a particular `volatile` variable happens-before every subsequent read of that same variable.

Example:

```java
volatile boolean ready;
```

Thread A:

```java
data = 42;
ready = true;
```

Thread B:

```java
if (ready) {
    System.out.println(data);
}
```

The volatile write/read establishes the required ordering relationship.

---

## 10.4 Thread Start

A call to:

```java
thread.start();
```

happens-before any actions performed by the started thread.

Example:

```java
int value = 42;

Thread t = new Thread(() -> {
    System.out.println(value);
});

t.start();
```

The actions before `start()` are ordered before the actions performed by the started thread.

---

## 10.5 Thread Join

All actions performed by a thread happen-before another thread successfully returns from:

```java
thread.join();
```

Example:

```java
Thread t = new Thread(() -> {
    result = 100;
});

t.start();
t.join();

System.out.println(result);
```

After successful `join()`, the joining thread has the required visibility of the completed thread's actions.

---

## 10.6 Transitivity

Happens-before is transitive.

If:

```text
A happens-before B
B happens-before C
```

then:

```text
A happens-before C
```

This is extremely important when reasoning about complex concurrent programs.

---

# 11. Synchronization and the JMM

Synchronization is not merely about preventing two threads from entering a section simultaneously.

It also establishes **memory visibility and ordering**.

For example:

```java
synchronized (lock) {
    value = 42;
}
```

When another thread later acquires the same monitor:

```java
synchronized (lock) {
    System.out.println(value);
}
```

the lock/unlock relationship provides memory semantics.

Therefore:

```text
synchronized
     │
     ├── Mutual exclusion
     ├── Visibility
     └── Ordering
```

This is one of the most important points to remember.

---

# 12. volatile and the JMM

A `volatile` variable provides special memory semantics.

Example:

```java
private volatile boolean running;
```

A write:

```java
running = false;
```

and a subsequent read:

```java
if (!running) {
    ...
}
```

have a happens-before relationship when they access the same volatile variable under the JMM rules.

Conceptually:

```text
Thread A                    Thread B

write volatile              read volatile
      │                           │
      └──────────────┬────────────┘
                     ↓
              Visibility + Ordering
```

However:

```java
volatile int counter;
counter++;
```

is still not a safe atomic increment.

Why?

Because:

```text
read
 ↓
increment
 ↓
write
```

is still a compound operation.

Therefore:

```text
volatile
   ≠
atomic compound operation
```

---

# 13. synchronized vs volatile

| Property                       | `synchronized`               | `volatile` |
| ------------------------------ | ---------------------------- | ---------- |
| Visibility                     | Yes                          | Yes        |
| Ordering                       | Yes                          | Yes        |
| Mutual exclusion               | Yes                          | No         |
| Atomic compound operations     | Yes, within critical section | No         |
| Lock acquisition               | Yes                          | No         |
| Suitable for simple state flag | Yes                          | Yes        |
| Suitable for `counter++`       | Yes                          | No         |

Example of a good volatile use case:

```java
private volatile boolean shutdown;
```

Example where volatile alone is insufficient:

```java
private volatile int counter;

counter++;
```

---

# 14. Atomicity Does Not Mean Visibility

These concepts should not be confused.

Suppose an operation is atomic.

That does not automatically mean every other thread sees the latest value according to the desired synchronization semantics.

Similarly, visibility does not automatically make compound operations atomic.

Think:

```text
Atomicity
    ↓
Can this operation be interrupted/interleaved?

Visibility
    ↓
Can another thread reliably observe the update?

Ordering
    ↓
What ordering relationships are guaranteed?
```

A correct concurrent design often needs all three.

---

# 15. Data Race

A data race can occur when:

1. Multiple threads access the same variable.
2. At least one access is a write.
3. The accesses are not properly ordered by the synchronization rules.

Example:

```java
class Counter {
    int count = 0;

    void increment() {
        count++;
    }
}
```

Multiple threads calling:

```java
increment();
```

can race with one another.

Possible result:

```text
Initial count = 0

Thread A reads 0
Thread B reads 0

Thread A writes 1
Thread B writes 1

Final count = 1
```

Expected:

```text
Final count = 2
```

This is a lost update.

---

# 16. Safe Publication

An object is safely published when another thread is guaranteed to observe its properly constructed state.

Unsafe publication can occur when an object is made visible to another thread without proper synchronization.

Example:

```java
class Config {
    int timeout = 5000;
}

class Service {
    static Config config;

    static void initialize() {
        config = new Config();
    }
}
```

If one thread initializes `config` and another thread accesses it without appropriate synchronization, visibility and initialization guarantees need careful consideration.

Safe publication can be achieved using mechanisms such as:

```text
synchronized
volatile
final fields (under JMM final-field semantics)
static initialization
concurrent collections
proper thread start
```

Safe publication deserves its own detailed note:

```text
11-Java-Memory-Model/
└── 05-Safe-Publication.md
```

---

# 17. Final Fields and the JMM

The JMM provides special guarantees for properly constructed objects containing `final` fields.

Example:

```java
class User {
    private final String name;

    User(String name) {
        this.name = name;
    }
}
```

Once the constructor finishes normally and the object is properly constructed, the JMM provides stronger guarantees for observing the initialized `final` field than it does for ordinary mutable fields.

This does **not** mean:

```text
final
=
complete thread safety
```

For example:

```java
final List<String> items;
```

means the reference cannot be reassigned, but the referenced list may still be mutable.

---

# 18. Double-Checked Locking

A classic concurrency problem involves lazy initialization.

Incorrect historical form:

```java
class Singleton {

    private static Singleton instance;

    static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

The modern correct pattern uses `volatile`:

```java
class Singleton {

    private static volatile Singleton instance;

    static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

Why is `volatile` required?

Because object construction and reference publication involve multiple conceptual steps:

```text
Allocate object
      ↓
Initialize object
      ↓
Publish reference
```

Without the required memory semantics, another thread could observe an improperly published object.

This topic deserves detailed treatment in:

```text
11-Java-Memory-Model/
└── 06-Double-Checked-Locking.md
```

---

# 19. Memory Barriers

The JVM/JIT may use memory barriers or equivalent mechanisms to enforce required memory-ordering semantics.

Conceptually:

```text
Normal operations

A
B
C
```

may be reordered when legal.

Synchronization semantics can impose constraints:

```text
A
B
│
├── Memory-ordering constraint
│
C
D
```

The exact implementation depends on:

* JVM
* CPU architecture
* compiler
* runtime optimization

Therefore, application developers should reason in terms of **JMM guarantees**, not assume a specific CPU instruction.

---

# 20. JMM vs CPU Memory Model

The JMM is a language-level specification.

CPU architectures have their own memory-ordering models.

For example:

```text
Java Program
     ↓
Java Memory Model
     ↓
JVM/JIT
     ↓
CPU Memory Model
     ↓
Hardware
```

The JVM must translate Java's concurrency guarantees into appropriate operations for the underlying platform.

Therefore, Java developers normally should not write concurrency code based on assumptions such as:

> "My CPU is x86, so this must always be safe."

Correct Java concurrency should be based on JMM guarantees.

---

# 21. Common Misconceptions

## Misconception 1

> `volatile` makes operations atomic.

Incorrect.

```java
volatile int counter;

counter++;
```

is still a compound operation.

---

## Misconception 2

> synchronized is only for mutual exclusion.

Incorrect.

It also establishes:

* Visibility
* Ordering
* Happens-before relationships

---

## Misconception 3

> If one thread writes a variable, another thread will eventually see it.

Not a sufficient correctness assumption.

Use appropriate synchronization mechanisms.

---

## Misconception 4

> Source-code order is always execution order.

Incorrect.

Compiler, JIT, and CPU optimizations can reorder operations when permitted by the JMM.

---

## Misconception 5

> JMM means Java variables are stored in RAM.

Incorrect.

The JMM defines concurrency semantics, not a literal physical memory layout.

---

## Misconception 6

> Atomic classes eliminate every concurrency problem.

Incorrect.

They provide atomic operations for particular operations, but application-level invariants may still require stronger synchronization.

---

# 22. Practical Mental Model

When analyzing concurrent Java code, ask these questions in order:

```text
1. What state is shared?
        ↓
2. Is the state mutable?
        ↓
3. Which threads access it?
        ↓
4. Which accesses are reads?
        ↓
5. Which accesses are writes?
        ↓
6. Are the operations atomic?
        ↓
7. How is visibility established?
        ↓
8. What establishes ordering?
        ↓
9. Is there a happens-before relationship?
        ↓
10. Can operations be reordered?
        ↓
11. Is the object safely published?
        ↓
12. Can the design deadlock/starve?
```

This mental model is extremely useful during code reviews and interviews.

---

# 23. JMM Concept Map

```text
                    Java Memory Model
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ↓                ↓                ↓
      Atomicity        Visibility        Ordering
          │                │                │
          └────────────────┼────────────────┘
                           ↓
                    Happens-Before
                           │
          ┌────────────────┼────────────────┐
          ↓                ↓                ↓
      synchronized      volatile          Lock
          │                │                │
          └────────────────┼────────────────┘
                           ↓
                   Thread Safety
                           │
          ┌────────────────┼────────────────┐
          ↓                ↓                ↓
     Safe Publication   No Data Race    Correct State
```

---

# 24. Interview Perspective

### Basic

**Q: What is the Java Memory Model?**

The JMM defines the rules governing how threads interact through memory, particularly the guarantees around visibility, ordering, synchronization, and happens-before relationships.

---

### Intermediate

**Q: Why is `volatile` needed?**

`volatile` provides visibility and ordering guarantees for accesses to the same volatile variable, but it does not make compound operations such as `counter++` atomic.

---

### Advanced

**Q: What is happens-before?**

Happens-before is a JMM ordering relationship. If action A happens-before action B, the effects of A are guaranteed to be visible to B, and the JMM constrains the ordering of those actions.

---

### Advanced

**Q: Can the compiler reorder instructions?**

Yes. The compiler/JIT and CPU can perform legal reorderings as long as the resulting execution remains consistent with the Java Memory Model.

---

### SDE2

**Q: Why does `synchronized` provide visibility?**

Monitor unlock and a subsequent acquisition of the same monitor establish a happens-before relationship. Therefore, writes performed before the unlock become visible to the thread that subsequently acquires that monitor.

---

### SDE2/SDE3

**Q: Why is double-checked locking broken without volatile?**

Without the required volatile semantics, publication of the constructed object does not provide the necessary visibility and ordering guarantees. Another thread could potentially observe the reference without having the required guarantees about the object's initialization.

---

# 25. Key Takeaways

```text
1. JMM defines Java's concurrency semantics.

2. The three core concerns are:
   - Atomicity
   - Visibility
   - Ordering

3. Source-code order is not enough to reason about
   multithreaded execution.

4. Happens-before is the central concept for reasoning
   about visibility and ordering.

5. synchronized provides:
   - Mutual exclusion
   - Visibility
   - Ordering

6. volatile provides:
   - Visibility
   - Ordering
   - But NOT general atomicity

7. Atomic variables provide specific atomic operations,
   but do not automatically make an entire algorithm thread-safe.

8. Safe publication is essential when sharing objects
   between threads.

9. Compiler, JIT, and CPU optimizations make naive
   reasoning about memory dangerous.

10. Correct concurrent code should be designed according
    to JMM guarantees rather than hardware assumptions.
```

---

# 26. Related Topics

Continue the JMM section in this order:

```text
01-Java-Memory-Model.md
        ↓
02-Happens-Before.md
        ↓
03-Memory-Visibility-and-Reordering.md
        ↓
04-Memory-Barriers-and-Fences.md
        ↓
05-Safe-Publication.md
        ↓
06-Double-Checked-Locking.md
```

The most important progression is:

```text
JMM
 ↓
Happens-Before
 ↓
Visibility
 ↓
Ordering
 ↓
Memory Barriers
 ↓
Safe Publication
 ↓
Double-Checked Locking
```

Once these concepts are clear, `volatile`, `synchronized`, locks, atomic variables, concurrent collections, and many JVM concurrency behaviors become much easier to reason about.

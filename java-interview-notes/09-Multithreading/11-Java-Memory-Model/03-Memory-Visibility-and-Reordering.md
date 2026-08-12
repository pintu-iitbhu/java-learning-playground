# Memory Visibility and Reordering

## 1. Overview

**Memory visibility** and **instruction reordering** are two fundamental concepts of the Java Memory Model (JMM).

They explain why apparently simple multithreaded code can behave unexpectedly.

Consider:

```java
class Worker {

    private boolean running = true;

    void run() {
        while (running) {
            // do work
        }
    }

    void stop() {
        running = false;
    }
}
```

One thread executes:

```java
worker.run();
```

Another thread executes:

```java
worker.stop();
```

A common assumption is:

```text
Thread B writes:

running = false

        ↓

Thread A reads:

running == false
```

But without proper synchronization, the JMM does not provide the required cross-thread visibility guarantee.

Similarly, the following:

```java
data = 42;
ready = true;
```

does not automatically mean that another thread can reason about these operations exactly according to source-code order.

The key concepts are:

```text
Memory Visibility
       ↓
Can another thread observe my write?

Instruction Reordering
       ↓
Can operations be observed in a different order?

Happens-Before
       ↓
What ordering + visibility does Java guarantee?
```

---

# 2. What Is Memory Visibility?

**Memory visibility** means that when one thread modifies shared state, another thread can observe that modification according to the guarantees provided by the Java Memory Model.

Example:

```java
class Counter {

    int value = 0;

    void increment() {
        value++;
    }
}
```

Suppose:

```text
Thread A → writes value
Thread B → reads value
```

The important question is:

> Is Thread B guaranteed to observe Thread A's latest write?

The answer depends on whether an appropriate synchronization mechanism establishes the required memory relationship.

---

# 3. Why Visibility Is a Problem

A simplified mental model of a modern system is:

```text
                    Main Memory
                         │
          ┌──────────────┴──────────────┐
          │                             │
       CPU Core 1                    CPU Core 2
          │                             │
       Cache(s)                       Cache(s)
          │                             │
       Thread A                      Thread B
```

Thread A may perform:

```java
value = 42;
```

while Thread B reads:

```java
System.out.println(value);
```

The actual hardware and JVM implementation may involve:

* CPU caches
* Store buffers
* Load buffers
* Registers
* Compiler optimizations
* JIT optimizations
* CPU memory-ordering rules

Therefore, Java cannot simply depend on a naive:

```text
Thread → RAM
```

model.

The JMM defines the guarantees that Java programs can rely upon.

---

# 4. Visibility Is a JMM Concept

It is tempting to explain visibility as:

> "The value is sitting in CPU cache instead of RAM."

That explanation is useful as an intuition, but it is incomplete.

The JMM does not say:

```text
"Every Java variable is stored in RAM."
```

Nor does it require a particular cache architecture.

Instead, the JMM defines **which observations are legal**.

Therefore:

```text
Physical implementation
        ↓
CPU / Cache / Memory hierarchy
        ↓
JVM / JIT
        ↓
Java Memory Model
        ↓
Program-visible guarantees
```

When writing Java concurrency code, reason primarily from the JMM guarantees rather than assuming a specific hardware implementation.

---

# 5. The Visibility Problem

Consider:

```java
class Worker {

    private boolean running = true;

    void run() {
        while (running) {
            // work
        }
    }

    void stop() {
        running = false;
    }
}
```

Suppose:

```text
Thread A:
run()

Thread B:
stop()
```

Thread B executes:

```java
running = false;
```

Thread A repeatedly reads:

```java
running
```

Without synchronization, the program does not establish the required happens-before relationship between the write and the read.

Therefore, Thread A is not guaranteed to observe the update in the way the program requires.

---

# 6. Fixing Visibility with volatile

The simplest fix for this particular flag is:

```java
class Worker {

    private volatile boolean running = true;

    void run() {
        while (running) {
            // work
        }
    }

    void stop() {
        running = false;
    }
}
```

Now:

```text
Thread B
   │
   │ volatile write
   ↓
running = false
   │
   │ happens-before
   ↓
Thread A
   │
   │ volatile read
   ↓
running == false
```

The volatile access provides the required visibility and ordering semantics.

---

# 7. volatile and Visibility

For a particular volatile variable:

```java
volatile boolean running;
```

a write:

```java
running = false;
```

happens-before a subsequent read of that same volatile variable.

This provides an important visibility guarantee.

Therefore:

```text
volatile
   ↓
Visibility
+
Ordering
```

But remember:

```text
volatile
   ≠
general atomicity
```

---

# 8. Visibility vs Atomicity

These concepts must be kept separate.

Consider:

```java
volatile int counter = 0;
```

The variable is volatile, so reads and writes have volatile memory semantics.

But:

```java
counter++;
```

is still a compound operation.

Conceptually:

```text
read counter
     ↓
add 1
     ↓
write counter
```

Two threads can interleave:

```text
Initial value = 0

Thread A: read 0
Thread B: read 0

Thread A: write 1
Thread B: write 1

Final value = 1
```

Therefore:

```text
volatile
   ↓
Visibility + Ordering

volatile
   ≠
Atomic compound operations
```

---

# 9. Visibility vs Ordering

Visibility answers:

> Can another thread observe my write?

Ordering answers:

> What ordering relationships between operations are guaranteed?

These are closely related but conceptually different.

Example:

```java
data = 42;
ready = true;
```

You may want another thread to observe:

```text
data = 42
before
ready = true
```

The JMM needs to establish the appropriate ordering relationship.

A synchronization mechanism can provide both:

```text
Visibility
+
Ordering
```

---

# 10. What Is Instruction Reordering?

**Instruction reordering** means that operations may be executed or observed in an order different from their original source-code order, as long as the behavior remains valid under the relevant memory model.

Consider:

```java
int a = 1;
int b = 2;
```

There is no dependency between these assignments.

A compiler or CPU may be able to reorder their physical execution.

Conceptually:

```text
Source order:

a = 1
b = 2
```

could become internally:

```text
b = 2
a = 1
```

if doing so does not change the legal behavior of the program.

---

# 11. Why Reordering Is Allowed

Reordering exists because modern systems perform aggressive optimization.

Possible optimization layers include:

```text
Java Compiler
      ↓
JVM JIT Compiler
      ↓
CPU Execution Engine
      ↓
CPU Memory System
```

Optimizations can improve:

* Instruction-level parallelism
* CPU utilization
* Register usage
* Pipeline efficiency
* Memory access performance
* Overall throughput

The JMM allows these optimizations as long as the observable behavior remains consistent with its rules.

---

# 12. Single-Threaded Reordering

Consider:

```java
int x = 10;
int y = 20;
int z = x + y;
```

The JVM/CPU may internally reorder independent operations.

However, the program must still behave as if the required program-order semantics were respected from the perspective of that thread.

Therefore:

```text
Optimization
    ↓
Allowed

if

Program-visible behavior
remains valid
```

This is sometimes described using the concept of **as-if-serial semantics** for single-threaded execution.

---

# 13. Multithreading Makes Reordering Difficult

Reordering becomes much more interesting when multiple threads are involved.

Consider:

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

A programmer might intuitively think:

```text
Thread A writes x
Thread B writes y

Therefore at least one thread
must see the other's write.
```

But without appropriate synchronization, the JMM does not provide the strong ordering assumptions that this reasoning requires.

On weakly ordered systems, outcomes that seem surprising from source-code order can be legal.

The exact behavior depends on the synchronization and memory-ordering guarantees established by the program.

---

# 14. Reordering Does Not Mean Java Randomly Executes Code

A common misunderstanding is:

> "The compiler can execute anything in any order."

Incorrect.

Reordering is constrained by:

* Java language semantics
* JMM rules
* Data dependencies
* Synchronization
* Happens-before relationships
* Observable behavior

The compiler and CPU cannot simply violate Java's specified guarantees.

The correct mental model is:

```text
Possible optimization
        ↓
Must remain legal under JMM
```

---

# 15. Compiler Reordering

The Java compiler and JIT compiler can transform code.

For example:

```java
int a = 10;
int b = 20;
```

may be optimized internally if the transformation preserves the required semantics.

The JIT can perform sophisticated optimizations based on assumptions about the program.

This is why source code should not be treated as a literal representation of CPU instructions.

---

# 16. CPU Reordering

Even if the compiler emits instructions in a particular order, modern CPUs may execute operations internally using techniques such as:

* Out-of-order execution
* Speculative execution
* Instruction pipelining
* Store buffering
* Load buffering

The CPU can execute independent instructions in ways that improve performance.

However, synchronization mechanisms and memory-ordering instructions constrain what other processors can observe.

---

# 17. Compiler Reordering vs CPU Reordering

There are two different layers to keep in mind.

```text
Java Source
     ↓
Compiler / JIT Reordering
     ↓
Machine Instructions
     ↓
CPU Reordering
     ↓
Observed Behavior
```

Therefore, unexpected concurrency behavior can potentially involve:

```text
Compiler
+
JIT
+
CPU
+
Memory System
```

The JMM provides the abstraction that Java programmers use to reason about the resulting behavior.

---

# 18. Happens-Before Prevents Dangerous Reordering

Happens-before relationships impose ordering constraints.

Suppose:

```text
A happens-before B
```

Then the JMM does not permit an execution that violates the required semantics of that relationship.

For example:

```java
synchronized (lock) {
    data = 42;
}
```

followed by another thread:

```java
synchronized (lock) {
    System.out.println(data);
}
```

The monitor synchronization creates a happens-before relationship.

Conceptually:

```text
Thread A

data = 42
    │
    ↓
unlock
    │
    │ happens-before
    ↓
lock
    │
    ↓
Thread B

read data
```

This prevents the program from being reasoned about as though the write could simply disappear behind the synchronization boundary.

---

# 19. volatile Prevents Certain Reordering

Consider:

```java
private int data;
private volatile boolean ready;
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

The volatile access establishes the required ordering relationship.

Conceptually:

```text
Thread A

data = 42
    │
    ↓
ready = true
    │
    │ volatile synchronization
    ↓
Thread B

read ready
    │
    ↓
read data
```

Therefore, once Thread B observes the volatile publication through the corresponding volatile read, the JMM provides the required visibility of the preceding write.

---

# 20. Store-Store Reordering

A simplified way to think about one category of ordering is:

```text
Write A
Write B
```

Without synchronization, the system may allow observations that do not correspond to the naive source order.

For example:

```java
data = 42;
ready = true;
```

The desired relationship is:

```text
data write
    ↓
ready write
```

A suitable synchronization mechanism ensures that the publication of `ready` cannot be used to incorrectly observe the preceding state.

Do not treat this as a literal statement about one specific CPU instruction sequence. It is a conceptual model for understanding memory ordering.

---

# 21. Load-Load Reordering

Similarly, two reads:

```text
Read A
Read B
```

can have ordering constraints that depend on the memory model and synchronization.

For example:

```java
int a = x;
int b = y;
```

Without synchronization, cross-thread observations must not be inferred solely from source-code order.

Again, the important point is not memorizing hardware-specific reorderings, but understanding:

```text
Without synchronization
        ↓
Limited ordering guarantees

With synchronization
        ↓
Defined ordering guarantees
```

---

# 22. Store-Load Ordering

Store-load ordering is particularly important in concurrent algorithms because a write followed by a read can have subtle interactions with other threads.

For example:

```java
x = 1;
int r = y;
```

Another thread may execute:

```java
y = 1;
int s = x;
```

Without suitable synchronization, you cannot reason about these operations as though there were a single globally ordered sequence.

This is one reason lock-free algorithms require a strong understanding of:

```text
CAS
volatile
memory ordering
atomic variables
```

---

# 23. The Visibility + Ordering Relationship

A useful mental model is:

```text
                  Synchronization
                        │
             ┌──────────┴──────────┐
             ↓                     ↓
        Visibility             Ordering
             │                     │
             └──────────┬──────────┘
                        ↓
                  Happens-Before
                        │
                        ↓
                Correct Observation
```

This is why synchronization is more than mutual exclusion.

---

# 24. synchronized and Memory Visibility

Consider:

```java
class Example {

    private int value;

    synchronized void write() {
        value = 42;
    }

    synchronized int read() {
        return value;
    }
}
```

Thread A:

```java
example.write();
```

Thread B:

```java
int result = example.read();
```

The synchronization provides:

```text
Thread A
   │
   ↓
write value
   │
   ↓
unlock monitor
   │
   │ happens-before
   ↓
lock monitor
   │
   ↓
read value
Thread B
```

Therefore, synchronization establishes both visibility and ordering.

---

# 25. Lock and ReentrantLock

The same principle applies to explicit locks.

```java
lock.lock();

try {
    value = 42;
} finally {
    lock.unlock();
}
```

Another thread:

```java
lock.lock();

try {
    System.out.println(value);
} finally {
    lock.unlock();
}
```

The lock's synchronization semantics establish the appropriate memory relationship.

Therefore:

```text
synchronized
    and
Lock
```

both provide memory-ordering guarantees, although their APIs and capabilities differ.

---

# 26. Atomic Variables and Visibility

Atomic classes such as:

```java
AtomicInteger
AtomicLong
AtomicReference
AtomicBoolean
```

provide atomic operations with appropriate memory-consistency semantics.

Example:

```java
AtomicInteger counter = new AtomicInteger();

counter.incrementAndGet();
```

Compared with:

```java
volatile int counter;

counter++;
```

the atomic class provides an atomic read-modify-write operation.

Conceptually:

```text
volatile int
    ↓
Visibility + Ordering

AtomicInteger
    ↓
Atomic operation
+
Memory-consistency guarantees
```

---

# 27. Why synchronized Is Still Important

It is tempting to replace every synchronized section with `volatile` or atomic variables.

That is often incorrect.

Suppose an operation maintains an invariant:

```java
balance -= amount;
transactionCount++;
```

Multiple variables may need to change together.

You may need:

```text
Atomicity across multiple operations
+
Visibility
+
Ordering
```

A lock can protect the entire critical section:

```java
synchronized (lock) {
    balance -= amount;
    transactionCount++;
}
```

A single volatile variable cannot generally provide atomicity across this compound state transition.

---

# 28. Memory Visibility and Safe Publication

Visibility is especially important when publishing objects between threads.

Example:

```java
class Config {

    int timeout;
    String endpoint;
}
```

Thread A:

```java
Config config = new Config();

config.timeout = 5000;
config.endpoint = "https://example.com";

sharedConfig = config;
```

Thread B:

```java
Config config = sharedConfig;
```

The question is:

> What guarantees that Thread B sees the properly initialized state?

The answer must involve an appropriate publication mechanism.

Possible mechanisms include:

```text
volatile reference
synchronized
Lock
static initialization
thread start
Future
Concurrent Collections
```

This is why memory visibility and safe publication are closely related.

---

# 29. Visibility and Object Publication

Consider:

```java
class Service {

    private Config config;

    void initialize() {
        config = new Config();
    }

    void process() {
        config.use();
    }
}
```

If one thread initializes the object and another thread uses it without proper synchronization, the program must be analyzed for safe publication.

The important question is:

```text
How did the reference become visible
to the other thread?
```

Not merely:

```text
Was the object constructed?
```

---

# 30. final Fields and Visibility

The JMM gives special initialization guarantees to `final` fields of properly constructed objects.

Example:

```java
class User {

    private final String name;
    private final int age;

    User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

This provides stronger initialization guarantees for those final fields.

However:

```java
class User {

    private final List<String> roles;
}
```

does not make the list immutable.

The reference is final, but the object may still be mutable.

Therefore:

```text
final reference
      ≠
immutable object
```

---

# 31. Double-Checked Locking

Memory visibility and reordering are particularly important in double-checked locking.

Incorrect:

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

The correct modern form uses `volatile`:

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

Why?

Because:

```java
instance = new Singleton();
```

should not be treated as one indivisible machine-level action.

Conceptually:

```text
Allocate memory
      ↓
Initialize object
      ↓
Publish reference
```

Without the appropriate memory semantics, another thread could observe the reference without having the required guarantees about initialization.

`volatile` establishes the necessary ordering and visibility semantics.

---

# 32. Memory Barriers

The JVM may use memory barriers/fences or equivalent mechanisms to implement the required memory-ordering semantics.

A simplified conceptual model:

```text
Normal execution:

A
B
C
```

may permit some reordering:

```text
B
A
C
```

when legal.

A memory-ordering constraint can impose:

```text
A
│
│ ordering constraint
│
B
```

preventing an invalid observation.

The exact machine-level implementation depends on:

* JVM
* CPU architecture
* compiler
* optimization
* runtime environment

Therefore, Java programmers should reason about the **JMM guarantees**, rather than assume a specific barrier instruction.

---

# 33. Memory Barriers Are Not Java Keywords

Java developers generally do not directly write:

```text
MEMORY_BARRIER
```

Instead, language and library constructs provide memory semantics.

Examples:

```text
synchronized
volatile
Lock
Atomic classes
Concurrent collections
Thread.start()
Thread.join()
Future
Executor framework
```

These abstractions allow the JVM to implement the required memory behavior appropriately.

---

# 34. The Relationship Between volatile and Memory Barriers

Conceptually:

```text
volatile write
      ↓
required ordering constraints
      ↓
volatile read
      ↓
visibility guarantee
```

The JVM may use appropriate machine-level mechanisms to implement these semantics.

Do not assume:

```text
volatile = one specific CPU instruction
```

because the actual implementation depends on the target architecture and JVM.

---

# 35. Happens-Before as the Bridge

The most useful abstraction is:

```text
Synchronization Mechanism
          ↓
Happens-Before Relationship
          ↓
Visibility + Ordering
```

For example:

```text
synchronized
      ↓
monitor unlock → subsequent monitor lock
      ↓
happens-before
      ↓
visibility + ordering
```

Similarly:

```text
volatile write
      ↓
volatile read
      ↓
happens-before
      ↓
visibility + ordering
```

---

# 36. What Happens Without Happens-Before?

Suppose:

```java
int data = 0;
boolean ready = false;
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

Without appropriate synchronization:

```text
Thread A                    Thread B

data = 42                   read ready
ready = true                read data
```

there is no suitable synchronization edge connecting the two threads.

Therefore, the program cannot safely rely on the desired visibility and ordering.

---

# 37. Correct Publication Using volatile

A common publication pattern is:

```java
class Example {

    private int data;
    private volatile boolean ready;

    void publish() {
        data = 42;
        ready = true;
    }

    void consume() {
        if (ready) {
            System.out.println(data);
        }
    }
}
```

The critical relationship is:

```text
data write
    ↓
ready volatile write
    ↓
ready volatile read
    ↓
data read
```

The volatile publication creates the necessary happens-before chain.

---

# 38. Correct Publication Using synchronized

The same idea can be implemented using a monitor:

```java
class Example {

    private int data;
    private boolean ready;

    synchronized void publish() {
        data = 42;
        ready = true;
    }

    synchronized void consume() {
        if (ready) {
            System.out.println(data);
        }
    }
}
```

Now the monitor operations provide the required synchronization relationship.

---

# 39. Visibility Through Thread Start

Consider:

```java
int value = 42;

Thread thread = new Thread(() -> {
    System.out.println(value);
});

thread.start();
```

The actions before:

```java
thread.start();
```

happen-before actions performed by the started thread.

Therefore, thread creation/start is also a memory-visibility boundary.

---

# 40. Visibility Through Thread Join

Consider:

```java
int result;

Thread worker = new Thread(() -> {
    result = calculate();
});

worker.start();
worker.join();

System.out.println(result);
```

The worker's actions happen-before the successful return from:

```java
worker.join();
```

Therefore, the main thread can safely observe the worker's completed actions.

---

# 41. Common Mistake: Using sleep() for Visibility

Bad pattern:

```java
worker.start();

Thread.sleep(1000);

System.out.println(result);
```

The sleep does not establish the required synchronization relationship.

The fact that:

```text
1 second passed
```

does not mean:

```text
Thread A's writes
      ↓
are guaranteed visible to
Thread B
```

Use proper synchronization:

```java
worker.join();
```

or an appropriate higher-level coordination mechanism.

---

# 42. Common Mistake: Assuming volatile Solves Everything

Consider:

```java
volatile boolean ready;
int count;
```

Making `ready` volatile can safely publish preceding writes to `count` under the appropriate publication pattern.

But this does not mean every access to `count` in every situation becomes thread-safe.

For example:

```java
count++;
```

still requires appropriate synchronization if multiple threads perform the operation concurrently.

Always analyze the complete access pattern.

---

# 43. Common Mistake: Relying on Hardware

Incorrect reasoning:

> "My machine has a strong CPU memory model, so this code is safe."

Java concurrency correctness should not depend on accidental behavior of one architecture.

The correct reasoning is:

```text
Does the JMM guarantee this?
```

not:

```text
Did this happen to work on my machine?
```

---

# 44. Visibility and Performance

Memory synchronization is necessary for correctness, but it can have performance costs.

Synchronization can involve:

* Memory-ordering constraints
* Cache-coherence traffic
* Lock contention
* CPU pipeline effects
* Thread scheduling
* Context switching

This does not mean:

```text
volatile = slow
synchronized = slow
```

in every situation.

Modern JVMs are highly optimized.

The correct approach is:

```text
First → establish correctness
Then  → measure performance
Then  → optimize
```

---

# 45. Visibility vs Cache Coherence

Do not confuse:

```text
CPU cache coherence
```

with:

```text
Java memory visibility
```

Hardware cache coherence is a hardware mechanism.

Java visibility is a language/runtime-level correctness guarantee.

Conceptually:

```text
CPU Hardware
     ↓
Cache Coherence
     ↓
JVM/JIT
     ↓
Java Memory Model
     ↓
Java Visibility Guarantees
```

The JMM abstracts away many hardware-specific details.

---

# 46. Practical Mental Model

When analyzing visibility, ask:

```text
1. What variable is shared?
        ↓
2. Which thread writes it?
        ↓
3. Which thread reads it?
        ↓
4. Is the variable volatile?
        ↓
5. Is there a lock?
        ↓
6. Is there synchronized?
        ↓
7. Is there a start/join relationship?
        ↓
8. Is there a Future or concurrent utility?
        ↓
9. Is there a happens-before relationship?
        ↓
10. If not, how is visibility guaranteed?
```

When analyzing ordering, ask:

```text
1. What operations need to be ordered?
        ↓
2. Could they be reordered?
        ↓
3. What synchronization constrains them?
        ↓
4. Is there a happens-before relationship?
        ↓
5. Can another thread observe an unexpected order?
```

---

# 47. Conceptual Diagram

```text
                    Java Memory Model
                           │
             ┌─────────────┴─────────────┐
             ↓                           ↓
       Memory Visibility           Instruction Ordering
             │                           │
             │                           │
             └─────────────┬─────────────┘
                           ↓
                    Happens-Before
                           │
          ┌────────────────┼────────────────┐
          ↓                ↓                ↓
     synchronized       volatile           Lock
          │                │                │
          └────────────────┼────────────────┘
                           ↓
                  Correct Thread Communication
```

---

# 48. Visibility and Reordering — Cheat Sheet

| Concept         | Meaning                                                                    |
| --------------- | -------------------------------------------------------------------------- |
| Visibility      | One thread can observe another thread's writes according to JMM guarantees |
| Ordering        | Defines which operations are guaranteed to be ordered                      |
| Reordering      | Compiler/JIT/CPU may change physical execution order when legal            |
| Happens-Before  | Establishes visibility and ordering between actions                        |
| `volatile`      | Provides visibility and ordering, not general compound-operation atomicity |
| `synchronized`  | Provides mutual exclusion, visibility, and ordering                        |
| `Lock`          | Provides mutual exclusion and memory-consistency guarantees                |
| `AtomicInteger` | Provides atomic operations with memory-consistency guarantees              |
| `sleep()`       | Does not establish general synchronization                                 |
| `join()`        | Provides completion and visibility guarantees                              |

---

# 49. Interview Questions

## Basic

### Q1. What is memory visibility?

Memory visibility is the guarantee that a thread can observe another thread's writes according to the Java Memory Model.

### Q2. Why can one thread fail to observe another thread's update?

Because without an appropriate synchronization mechanism, the JMM does not establish the required happens-before relationship between the write and read.

### Q3. What is instruction reordering?

Instruction reordering is the transformation or execution of operations in an order different from their source-code order when such behavior remains legal under the relevant memory model.

---

## Intermediate

### Q4. Why is volatile useful?

`volatile` provides visibility and ordering guarantees for accesses to the same volatile variable.

### Q5. Does volatile make `counter++` thread-safe?

No.

```java
volatile int counter;
counter++;
```

is still a compound read-modify-write operation.

### Q6. Does synchronized provide visibility?

Yes. Monitor synchronization establishes happens-before relationships that provide visibility and ordering guarantees.

### Q7. Does Thread.sleep() guarantee visibility?

No. `sleep()` is not a general memory synchronization mechanism.

---

## SDE2

### Q8. What is the difference between visibility and atomicity?

Visibility concerns whether another thread can observe a write.

Atomicity concerns whether an operation can be observed as indivisible.

They are separate properties.

### Q9. How does volatile prevent problematic reordering?

Volatile accesses have special JMM ordering semantics that constrain the compiler/JIT/CPU from performing reorderings that would violate the required volatile happens-before relationship.

### Q10. Why does `join()` provide visibility?

Actions performed by a thread happen-before another thread successfully returns from `join()`.

### Q11. Why is double-checked locking related to memory reordering?

Object construction involves multiple conceptual steps, and without appropriate publication semantics another thread could observe the reference without the required initialization guarantees. `volatile` provides the required visibility and ordering semantics.

---

## SDE3

### Q12. Can compiler reordering cause a concurrency bug?

Yes, if the program relies on ordering that is not guaranteed by the JMM.

### Q13. Can CPU reordering cause a concurrency bug?

Yes, if the program lacks the required synchronization and relies on stronger ordering than the platform/JMM guarantees.

### Q14. How does the JMM protect programmers from hardware differences?

The JMM defines the required memory-consistency semantics. The JVM and JIT translate those semantics appropriately for the underlying platform.

### Q15. Why should developers reason in terms of happens-before instead of CPU caches?

Because happens-before is the Java-level correctness abstraction. CPU cache behavior is implementation-specific and should not be used as the primary basis for proving Java concurrency correctness.

---

# 50. Key Takeaways

```text
1. Memory visibility determines whether one thread can
   observe another thread's writes.

2. Source-code order is not enough to reason about
   concurrent execution.

3. Compilers, JITs, and CPUs may reorder operations
   when allowed by the memory model.

4. The JMM defines the guarantees that Java programs
   can rely upon.

5. Happens-before is the central mechanism for reasoning
   about visibility and ordering.

6. synchronized provides:
   - Mutual exclusion
   - Visibility
   - Ordering

7. volatile provides:
   - Visibility
   - Ordering
   - But not general atomicity

8. Atomic classes provide specific atomic operations
   and memory-consistency guarantees.

9. Thread.start() and Thread.join() establish important
   cross-thread visibility relationships.

10. Thread.sleep() should never be used as a substitute
    for synchronization.

11. Safe publication is essential when sharing objects
    between threads.

12. Correct concurrent code should be based on JMM
    guarantees, not accidental hardware behavior.
```

---

# 51. Final Mental Model

The most important chain to remember is:

```text
                    Shared State
                         │
                         ↓
                 Multiple Threads
                         │
                         ↓
             Visibility + Ordering
                         │
                         ↓
                Synchronization
                         │
                         ↓
                 Happens-Before
                         │
             ┌───────────┴───────────┐
             ↓                       ↓
        Visibility                Ordering
             │                       │
             └───────────┬───────────┘
                         ↓
                  Correct Behavior
```

And when debugging a concurrency problem, always ask:

> **"What guarantees that Thread B sees Thread A's write, and what guarantees the required ordering between their operations?"**

If the answer cannot be expressed through a JMM rule or a synchronization mechanism, the code deserves further investigation.

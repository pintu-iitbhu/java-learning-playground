# Process vs Thread

## 1. Overview

A **process** is a running instance of a program, while a **thread** is an independent execution path within a process.

The simplest mental model is:

```text
Program
   ↓
Process
   ↓
One or more Threads
```

For example, when a Java application starts:

```text
Java Application
      ↓
    JVM Process
      ↓
 ┌────┼────┬────┐
 ↓    ↓    ↓    ↓
 T1   T2   T3   T4
```

The process provides the overall execution environment and resources, while threads perform the actual execution.

---

# 2. What Is a Program?

A **program** is a passive set of instructions stored somewhere, usually on disk.

For example:

```text
MyApplication.java
        ↓
Compilation
        ↓
MyApplication.class
        ↓
Stored on disk
```

A program by itself is not executing.

Once the operating system loads it and starts execution, it becomes a **process**.

```text
Program
   ↓
OS loads program
   ↓
Process
```

---

# 3. What Is a Process?

A **process** is a running instance of a program managed by the operating system.

For example:

```text
Chrome
IntelliJ IDEA
PostgreSQL
Java Application
```

Each running application is typically represented by one or more processes.

A process has its own execution environment and operating-system-managed resources.

Conceptually:

```text
Process
│
├── Virtual Address Space
├── Code
├── Heap
├── Global/Data Sections
├── Open File Descriptors
├── Network Resources
├── Security Context
├── Process Metadata
└── One or More Threads
```

A process can contain:

```text
1 thread
```

or:

```text
100+ threads
```

depending on the application.

---

# 4. What Is a Thread?

A **thread** is an execution path within a process.

A process can contain multiple threads:

```text
Process
│
├── Thread 1
├── Thread 2
├── Thread 3
└── Thread 4
```

All threads belonging to the same process share many process-level resources.

However, each thread maintains its own execution state.

A simplified model:

```text
Process
│
├── Shared
│   ├── Heap
│   ├── Code
│   ├── Static Data
│   └── Process Resources
│
└── Per Thread
    ├── Stack
    ├── Program Counter
    └── Execution State
```

---

# 5. Process vs Thread

The most important distinction is:

```text
Process
    = Resource / Isolation Unit

Thread
    = Execution Unit
```

This is a useful mental model, although the exact implementation depends on the operating system.

---

# 6. Process Architecture

Consider an application with two processes:

```text
Process A
│
├── Code
├── Heap
├── Stack(s)
└── Resources

Process B
│
├── Code
├── Heap
├── Stack(s)
└── Resources
```

The operating system generally gives each process its own virtual address space.

Conceptually:

```text
Process A Address Space
┌─────────────────────┐
│ Code                │
│ Data                │
│ Heap                │
│ Stack               │
└─────────────────────┘


Process B Address Space
┌─────────────────────┐
│ Code                │
│ Data                │
│ Heap                │
│ Stack               │
└─────────────────────┘
```

Process A normally cannot directly access Process B's memory.

The operating system and hardware memory-management mechanisms enforce this isolation.

---

# 7. Thread Memory Model

Threads within the same process share the process's address space.

Conceptually:

```text
                 Process
                    │
       ┌────────────┼────────────┐
       ↓            ↓            ↓
    Thread 1     Thread 2     Thread 3
       │            │            │
       ↓            ↓            ↓
   Stack 1       Stack 2       Stack 3

             Shared Memory
                  │
        ┌─────────┼─────────┐
        ↓         ↓         ↓
      Heap      Code      Static Data
```

This shared-memory model makes communication between threads efficient.

However, it also introduces concurrency problems.

For example:

```java
counter++;
```

can become unsafe if multiple threads access the same mutable object without proper synchronization.

---

# 8. What Does a Thread Have Its Own?

Although threads share many resources, each thread needs its own execution context.

Important per-thread resources include:

### 8.1 Thread Stack

Each thread has its own stack.

Example:

```text
Thread A
└── Stack A
    ├── main()
    ├── methodA()
    └── methodB()


Thread B
└── Stack B
    ├── run()
    └── methodC()
```

Local variables and method invocation frames belong to the executing thread's stack.

---

### 8.2 Program Counter

A thread has an execution position indicating which instruction it is currently executing or is expected to execute next.

Conceptually:

```text
Thread A → executing instruction X
Thread B → executing instruction Y
```

Each thread therefore needs its own execution state.

---

### 8.3 Thread Execution State

A thread can be:

```text
NEW
RUNNABLE
BLOCKED
WAITING
TIMED_WAITING
TERMINATED
```

These Java-level states describe the thread's state from the perspective of the JVM.

They are covered in detail in:

```text
03-Thread-Lifecycle-and-States.md
```

---

# 9. What Do Threads Share?

Threads belonging to the same process commonly share:

```text
Heap
Code
Static Variables
Class Metadata
Open Resources
Address Space
```

For a Java process, multiple Java threads can access the same objects:

```java
class Counter {
    int count;
}
```

If:

```text
Thread A ──┐
Thread B ──┼──> Counter object
Thread C ──┘
```

all threads can potentially access the same object.

This is why synchronization and thread safety are important.

---

# 10. Process Isolation

Processes generally provide stronger isolation than threads.

Consider:

```text
Process A
    ↓
Memory A

Process B
    ↓
Memory B
```

If Process A crashes:

```text
Process A → Crash
```

Process B may continue running.

This isolation is extremely useful for:

* Security
* Fault isolation
* Service isolation
* Resource isolation
* Running independent applications

However, process isolation also makes communication more expensive compared with ordinary shared-memory communication between threads.

---

# 11. Thread Failure and Process Failure

Threads are part of a process.

Therefore, the relationship between a thread failure and process failure depends on the runtime and failure type.

Conceptually:

```text
Process
│
├── Thread A
├── Thread B
└── Thread C
```

If Thread A terminates normally:

```text
Thread A → Terminated

Thread B → Running
Thread C → Running
```

The process can continue.

However, certain failures, such as an uncaught exception on a thread, can have application-specific consequences. Some failures can terminate the entire process.

At the operating-system level, a fatal process failure terminates the process and therefore all of its threads.

---

# 12. Process Creation vs Thread Creation

Creating a new process generally requires more operating-system resources than creating another thread inside an existing process.

Conceptually:

```text
Create Process
    ↓
Create Address Space
    ↓
Initialize Process Resources
    ↓
Create Initial Thread
```

Whereas creating another thread inside an existing process can reuse much of the existing process infrastructure:

```text
Existing Process
      ↓
Create Thread
      ↓
Allocate Thread Stack
      ↓
Initialize Thread State
```

The exact costs depend on the operating system and runtime.

---

# 13. Context Switching

The CPU can execute only a limited number of instructions simultaneously.

When the operating system switches execution from one execution context to another, it performs a **context switch**.

For example:

```text
Thread A
   ↓
Running
   ↓
Context Switch
   ↓
Thread B
   ↓
Running
```

The system must preserve enough state of Thread A so that it can resume later.

Conceptually:

```text
Thread A State
    ↓
Save State
    ↓
Load Thread B State
    ↓
Thread B Executes
```

Context switching has overhead.

This becomes important when an application creates excessive numbers of threads.

---

# 14. Process Context Switching

A process switch can involve changing the active address-space context in addition to changing execution state.

Conceptually:

```text
Process A
    ↓
Context Switch
    ↓
Process B
```

The exact cost depends heavily on the operating system and CPU architecture.

Process switching can involve more memory-management-related work than switching between threads of the same process.

---

# 15. Thread Context Switching

For threads belonging to the same process:

```text
Thread A
    ↓
Context Switch
    ↓
Thread B
```

The threads share the process's address space, so the transition can avoid some process-level changes.

However, thread context switching is still not free.

Potential costs include:

* Saving/restoring CPU state
* Scheduler activity
* Cache disruption
* Pipeline effects
* Memory-access effects

Therefore:

> Threads are generally cheaper than processes, but threads are not free.

---

# 16. Communication Between Processes

Processes usually require an explicit communication mechanism.

Common mechanisms include:

```text
IPC
│
├── Pipes
├── Sockets
├── Shared Memory
├── Message Queues
├── Signals
└── Other OS-specific mechanisms
```

This is called **Inter-Process Communication (IPC)**.

For example:

```text
Process A
    |
    | Socket / Pipe / Shared Memory
    |
    v
Process B
```

---

# 17. Communication Between Threads

Threads in the same process can communicate through shared memory.

Example:

```text
Thread A
    |
    v
Shared Object
    ^
    |
Thread B
```

Java provides many mechanisms for safely coordinating this access:

```text
synchronized
Lock
volatile
Atomic classes
Concurrent collections
wait/notify
Condition
Executor framework
CompletableFuture
```

This is one of the major advantages of threads.

But shared memory creates the possibility of:

```text
Race Conditions
Deadlocks
Visibility Problems
Data Corruption
Lost Updates
```

---

# 18. Process vs Thread: Comparison

| Property          | Process                          | Thread                                  |
| ----------------- | -------------------------------- | --------------------------------------- |
| Definition        | Running instance of a program    | Execution path within a process         |
| Address Space     | Generally isolated               | Shared with threads in same process     |
| Memory            | Own virtual address space        | Shares process memory                   |
| Heap              | Process-specific                 | Shared within process                   |
| Stack             | Each process has thread stack(s) | Each thread has its own stack           |
| Code              | Process has its executable/code  | Threads execute shared code             |
| Communication     | Usually requires IPC             | Shared memory can be used               |
| Isolation         | Strong                           | Weak compared with processes            |
| Creation Cost     | Generally higher                 | Generally lower                         |
| Context Switching | Generally more expensive         | Generally cheaper                       |
| Resource Sharing  | Less direct                      | Extensive sharing                       |
| Failure Isolation | Stronger                         | Weaker                                  |
| Synchronization   | IPC / shared memory mechanisms   | Locks, atomics, monitors, etc.          |
| Typical Use       | Application/service isolation    | Concurrent execution within application |

The words "generally" and "typically" matter here because exact behavior depends on the operating system and runtime implementation.

---

# 19. Example: Browser Architecture

Modern browsers provide a useful real-world example of processes and threads.

A browser may use multiple processes for different responsibilities.

Conceptually:

```text
Browser
│
├── Browser Process
│   ├── Thread
│   ├── Thread
│   └── Thread
│
├── Renderer Process
│   ├── Thread
│   ├── Thread
│   └── Thread
│
├── GPU Process
│   └── Threads
│
└── Other Processes
    └── Threads
```

The exact architecture differs between browser implementations and versions.

The important idea is:

```text
Processes → Isolation
Threads   → Concurrent execution
```

---

# 20. Example: Java Backend Service

Consider a Spring Boot service:

```text
Java Application
│
└── JVM Process
    │
    ├── Main Thread
    ├── HTTP Worker Threads
    ├── Database Pool Threads
    ├── Scheduler Threads
    ├── Kafka Consumer Threads
    └── Other JVM/Application Threads
```

All these threads generally belong to the same JVM process.

They can access shared application state.

For example:

```text
HTTP Thread 1 ──┐
HTTP Thread 2 ──┤
HTTP Thread 3 ──┼──> Shared Cache
Kafka Thread  ──┤
Scheduler      ──┘
```

If that cache is mutable, thread safety becomes important.

---

# 21. Why Multiple Threads Can Be Useful

Threads are particularly useful when work contains waiting.

Example:

```text
Thread 1 → Database I/O ────────────────┐
                                        │
Thread 2 → Process request ────────┐    │
                                   ↓    ↓
Thread 3 → External API I/O ───────────────
```

While one thread is blocked or waiting, other threads may use available execution resources.

This can improve:

* Throughput
* Resource utilization
* Responsiveness
* Concurrent request handling

But excessive threads can hurt performance.

---

# 22. Why Not Create One Thread Per Task?

Suppose a server receives:

```text
10,000 requests
```

and creates:

```text
10,000 threads
```

This can cause problems:

```text
Too many threads
      ↓
Large memory usage
      ↓
Scheduling overhead
      ↓
Context switching
      ↓
CPU contention
      ↓
Lower throughput
```

This is one reason thread pools exist.

Instead of:

```text
Request → Create Thread → Execute → Destroy
```

we can use:

```text
Requests
   ↓
Task Queue
   ↓
Thread Pool
   ├── Worker 1
   ├── Worker 2
   ├── Worker 3
   └── Worker 4
```

Thread pools are covered later in:

```text
07-Executor-Framework/
03-ThreadPoolExecutor.md
```

---

# 23. Process vs Thread: Mental Model

A useful analogy is a company.

```text
Process = Company
Thread  = Employee
```

The company owns:

```text
Office
Equipment
Resources
Documents
```

Employees share many company resources.

But each employee has their own:

```text
Workspace
Current task
Execution state
```

Multiple employees can work concurrently.

However, if they modify the same shared document without coordination, problems can occur.

Similarly:

```text
Process
    ↓
Shared Resources
    ↓
Multiple Threads
    ↓
Shared Mutable State
    ↓
Need Synchronization
```

---

# 24. Process → Thread → CPU

A complete simplified execution model is:

```text
Application
    ↓
Process
    ↓
Threads
    ↓
Operating System Scheduler
    ↓
CPU Core
    ↓
CPU Executes Instructions
```

For multiple cores:

```text
                 Process
                    |
        ┌───────────┼───────────┐
        ↓           ↓           ↓
     Thread A    Thread B    Thread C
        ↓           ↓           ↓
     Scheduler   Scheduler   Scheduler
        ↓           ↓           ↓
      Core 1      Core 2      Core 3
```

This model becomes increasingly important when we study:

* Thread scheduling
* Context switching
* CPU caches
* Cache coherence
* False sharing
* Java Memory Model
* Virtual threads

---

# 25. Important Interview Distinctions

### Process vs Thread

> A process is an isolated execution environment managed by the operating system, while a thread is an execution path within a process that shares many process resources.

### Why are threads cheaper than processes?

Because threads within the same process can share the existing process address space and resources, avoiding some of the overhead associated with creating and managing a separate process.

### Why are threads faster at communication?

Threads within the same process can communicate through shared memory, whereas processes generally require explicit IPC mechanisms.

### Why are processes safer?

Processes generally provide stronger memory and resource isolation.

### Why can threads be dangerous?

Because shared memory can introduce:

* Race conditions
* Data races
* Visibility problems
* Deadlocks
* Contention

### Does one process always have one thread?

No.

A process can contain one or many threads.

### Can multiple processes share memory?

Yes, but this generally requires an explicit shared-memory mechanism provided by the operating system.

---

# 26. Common Interview Traps

### Trap 1: "A process is just a program."

Not exactly.

A program is a passive collection of instructions.

A process is a running instance of a program with an execution environment and resources.

---

### Trap 2: "Threads have no memory of their own."

Incorrect.

Threads have their own execution-related state, including their own stack and execution context.

They share many resources with other threads in the same process.

---

### Trap 3: "Threads always run in parallel."

Incorrect.

Threads can execute concurrently without executing simultaneously.

True parallel execution requires multiple available execution resources, such as CPU cores.

---

### Trap 4: "Threads are free because they are lightweight."

Incorrect.

Threads consume resources and create scheduling and context-switching overhead.

---

### Trap 5: "More threads always mean better performance."

Incorrect.

Too many threads can cause:

```text
Contention
Context switching
Memory pressure
Scheduling overhead
Lower throughput
```

---

# 27. Connection to Java

In Java, the basic model is:

```text
Java Application
      ↓
JVM Process
      ↓
Java Threads
      ↓
Operating System Threads
      ↓
CPU
```

For traditional Java platform threads, Java threads are backed by operating-system threads.

Modern Java also provides **virtual threads**, which change the relationship between Java threads and OS threads.

Virtual threads will be studied later in:

```text
14-Virtual-Threads/
```

---

# 28. What You Should Remember

```text
Program
    ↓
Passive instructions

Process
    ↓
Running program
    ↓
Owns resources / provides isolation

Thread
    ↓
Execution path inside process
    ↓
Shares process resources
    ↓
Own stack and execution state
```

The core distinction:

```text
PROCESS
= Isolation + Resources

THREAD
= Execution + Concurrency
```

And the major trade-off:

```text
Processes
    → Strong isolation
    → Higher overhead
    → IPC required for communication

Threads
    → Shared memory
    → Lower overhead
    → Easier communication
    → More synchronization complexity
```

---

# 29. Topics To Explore Next

The next file is:

```text
03-Thread-Lifecycle-and-States.md
```

It will cover:

```text
NEW
 ↓
RUNNABLE
 ↓
BLOCKED
 ↓
WAITING
 ↓
TIMED_WAITING
 ↓
TERMINATED
```

and, more importantly, the difference between:

```text
Java Thread State
        vs
Actual OS Scheduling State
```

That distinction is important for deeper JVM-level understanding.

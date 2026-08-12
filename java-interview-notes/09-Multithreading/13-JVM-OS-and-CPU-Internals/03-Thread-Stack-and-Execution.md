# Thread Stack and Execution

> **Path:** `java-interview-notes/09-Multithreading/13-JVM-OS-and-CPU-Internals/03-Thread-Stack-and-Execution.md`

## 1. Overview

Every executing Java thread needs an execution context that allows the JVM to keep track of:

* method calls
* local variables
* method parameters
* intermediate computation
* return addresses
* operand-stack operations
* exception handling
* execution state

A key part of this execution context is the **thread stack**.

The basic mental model is:

```text
Java Thread
     |
     +-- Stack
           |
           +-- Stack Frame
           +-- Stack Frame
           +-- Stack Frame
```

Each active method invocation gets its own stack frame.

Understanding thread stacks is essential for understanding:

* method execution
* recursion
* local variables
* stack overflow
* thread isolation
* concurrency
* context switching
* JVM execution
* thread dumps

---

# 2. What Is a Thread Stack?

A thread stack is a region of memory associated with a thread's execution.

It stores information required to execute method calls.

Conceptually:

```text
Thread A
   |
   +------------------+
   | Thread Stack     |
   +------------------+
   | methodC() frame  |
   +------------------+
   | methodB() frame  |
   +------------------+
   | methodA() frame  |
   +------------------+
   | main() frame     |
   +------------------+
```

Each thread has its own execution stack.

Therefore:

```text
Thread A → Stack A
Thread B → Stack B
Thread C → Stack C
```

The stacks are not shared between threads.

---

# 3. Stack vs Heap

One of the most important distinctions in Java is:

```text
                 JVM
                  |
        +---------+---------+
        |                   |
       Heap               Threads
        |                   |
 Shared Objects       +-----+-----+
                      |     |     |
                    T1     T2     T3
                     |     |     |
                   Stack Stack Stack
```

### Stack

Primarily associated with an individual thread's execution.

Contains information associated with method invocations.

### Heap

Shared by threads within the JVM.

Contains objects and arrays.

Example:

```java
class User {
    String name;
}
```

If:

```java
User user = new User();
```

then conceptually:

```text
Stack
  |
  +-- user reference
          |
          v
        Heap
          |
          +-- User object
```

The reference can be thread-local while the object it points to can be shared.

---

# 4. Why Does Every Thread Need Its Own Stack?

Consider:

```java
void process() {
    int value = 10;
    calculate(value);
}
```

Suppose two threads execute `process()` simultaneously.

Each invocation needs its own:

* `value`
* method execution state
* call chain
* return information

Therefore:

```text
Thread A Stack

process()
value = 10
    |
    v
calculate()


Thread B Stack

process()
value = 10
    |
    v
calculate()
```

The local variables belong to separate method invocations.

This provides natural isolation for local execution state.

---

# 5. Stack Frames

The stack is composed conceptually of **stack frames**.

Whenever a method is invoked:

```java
methodA();
```

the JVM creates an execution frame for that invocation.

Suppose:

```java
void methodA() {
    methodB();
}

void methodB() {
    methodC();
}

void methodC() {
    // work
}
```

The stack can be visualized as:

```text
+----------------------+
| methodC() frame      |
+----------------------+
| methodB() frame      |
+----------------------+
| methodA() frame      |
+----------------------+
| caller frame         |
+----------------------+
```

When `methodC()` returns:

```text
+----------------------+
| methodB() frame      |
+----------------------+
| methodA() frame      |
+----------------------+
| caller frame         |
+----------------------+
```

The top frame represents the currently executing method.

---

# 6. Stack Frame Lifecycle

A simplified lifecycle is:

```text
Method Call
    |
    v
Create / enter frame
    |
    v
Execute method
    |
    +---- local variables
    |
    +---- operand operations
    |
    +---- nested method calls
    |
    v
Method returns
    |
    v
Frame removed / becomes inactive
```

For nested calls:

```text
main()
  |
  +--> process()
          |
          +--> calculate()
                  |
                  +--> validate()
```

The stack grows with each active call.

---

# 7. What Does a Stack Frame Contain?

The JVM specification describes a frame in terms of concepts such as:

* local variable array
* operand stack
* reference to the runtime constant pool
* execution information

A simplified model:

```text
+----------------------------+
| Stack Frame                |
+----------------------------+
| Local Variables            |
+----------------------------+
| Operand Stack              |
+----------------------------+
| Constant Pool Reference   |
+----------------------------+
| Return / Execution Info   |
+----------------------------+
```

The exact physical representation is JVM implementation-specific.

This distinction is important:

> The JVM specification defines the execution model, but it does not require a particular physical memory layout for frames.

---

# 8. Local Variables

A stack frame contains storage for method parameters and local variables.

Example:

```java
void calculate(int x, int y) {

    int result = x + y;

    System.out.println(result);
}
```

Conceptually:

```text
calculate() frame

+------------------+
| x                |
+------------------+
| y                |
+------------------+
| result           |
+------------------+
```

These values belong to this particular method invocation.

If another thread invokes the same method:

```text
Thread A                     Thread B

calculate()                 calculate()
x = 10                      x = 20
y = 20                      y = 30
result = 30                 result = 50
```

Each invocation has its own execution state.

---

# 9. Local Variables Are Not Always Primitive Values

Consider:

```java
void process() {

    User user = new User();

    user.name = "Pintu";
}
```

The local variable:

```text
user
```

is a reference.

Conceptually:

```text
Thread Stack
     |
     +-- user reference
             |
             v
           Heap
             |
             +-- User object
```

Therefore:

> A local reference is thread-local, but the object referenced by it may be shared.

This distinction is extremely important for thread safety.

---

# 10. Operand Stack

Java bytecode is stack-oriented.

Each frame has an operand stack used for intermediate computation.

Consider:

```java
int result = a + b;
```

Conceptually, bytecode execution may behave like:

```text
Load a
   ↓
Operand Stack
   ↓
Load b
   ↓
Operand Stack
   ↓
Add
   ↓
Result
```

Simplified:

```text
Before:

[]

Load a:

[a]

Load b:

[a, b]

Add:

[a + b]

Store result:

[]
```

The operand stack is part of the JVM's abstract execution model.

---

# 11. Example of Operand Stack Execution

Consider:

```java
int add(int a, int b) {
    return a + b;
}
```

Conceptually:

```text
Local Variables

+-----+
| a   |
+-----+
| b   |
+-----+

Operand Stack

[]

      ↓

load a

[a]

      ↓

load b

[a, b]

      ↓

iadd

[a + b]

      ↓

return

result
```

The actual machine-level execution after JIT compilation can be very different.

The operand-stack model is primarily part of the JVM bytecode execution model.

---

# 12. JVM Bytecode and Stack Frames

Suppose:

```java
int add(int a, int b) {
    return a + b;
}
```

The compiler generates bytecode representing operations such as:

```text
load local variable
load local variable
add
return
```

The JVM's execution model uses:

```text
Local Variable Array
+
Operand Stack
```

The JIT compiler can later translate hot bytecode into optimized native machine code.

Therefore:

```text
Java Source
     ↓
Bytecode
     ↓
JVM Execution
     ↓
Interpreter / JIT
     ↓
Machine Code
     ↓
CPU
```

---

# 13. Interpreter vs JIT

The JVM can execute bytecode through interpretation and can compile frequently executed code using the JIT compiler.

Conceptually:

```text
Bytecode
   |
   +------> Interpreter
   |
   +------> JIT Compiler
                |
                v
           Native Machine Code
```

The JIT may optimize code based on runtime information.

Examples include:

* method inlining
* dead-code elimination
* loop optimizations
* escape analysis
* lock optimizations

Therefore, the physical execution of a method does not necessarily correspond one-to-one with a literal stack-frame structure described by the bytecode model.

---

# 14. Java Stack Is an Abstract Concept

When learning JVM internals, distinguish between:

### JVM specification model

Defines concepts such as:

```text
Frame
Local Variables
Operand Stack
```

### JVM implementation

May represent execution state differently internally.

For example:

```text
Java bytecode model
       ↓
Interpreter frame
       ↓
JIT compiled code
       ↓
Native stack / registers / optimized representation
```

Therefore, avoid saying:

> Every Java local variable always physically lives on the stack.

That is an oversimplification.

---

# 15. Where Do Local Variables Actually Live?

The common interview explanation is:

```text
Local variables → Stack
Objects → Heap
```

This is useful as a basic mental model, but it is not universally true at the physical machine level.

The JIT compiler can optimize execution.

For example:

```java
int calculate() {
    int x = 10;
    int y = 20;
    return x + y;
}
```

The JIT may optimize this computation so aggressively that the variables do not correspond to persistent stack-memory locations.

They may exist in:

* CPU registers
* optimized machine instructions
* eliminated entirely

This is a crucial JVM-internals distinction.

---

# 16. Escape Analysis

The JIT compiler can determine whether an object escapes a method or thread.

Example:

```java
Point createPoint() {
    Point p = new Point(10, 20);
    return p;
}
```

If an object does not escape the method, the JIT may sometimes optimize its allocation.

Conceptually:

```text
Normal assumption:

new Point()
    ↓
Heap allocation


After optimization:

Object does not escape
    ↓
Potential scalar replacement / allocation elimination
```

This is called **escape analysis** and can significantly affect the simple "objects always live on the heap" mental model.

---

# 17. Thread Stack Size

Each platform thread requires stack resources.

The JVM allows stack size configuration through options such as:

```text
-Xss
```

Example:

```bash
java -Xss1m Application
```

This is JVM implementation/configuration behavior and should be treated accordingly.

A larger stack can allow deeper call chains but consumes more memory per platform thread.

A smaller stack saves memory but can increase the possibility of `StackOverflowError`.

---

# 18. Stack Overflow

Consider infinite recursion:

```java
void recurse() {
    recurse();
}
```

The call stack continually grows:

```text
recurse()
recurse()
recurse()
recurse()
recurse()
...
```

Eventually the thread cannot continue allocating execution frames.

The JVM may throw:

```text
StackOverflowError
```

Typical flow:

```text
Method call
    ↓
New frame
    ↓
New frame
    ↓
New frame
    ↓
...
    ↓
Stack exhausted
    ↓
StackOverflowError
```

---

# 19. Stack Overflow vs OutOfMemoryError

These are different problems.

### StackOverflowError

Usually associated with excessive call-stack depth.

Example:

```java
void recurse() {
    recurse();
}
```

### OutOfMemoryError

Generally indicates the JVM cannot satisfy a memory allocation request.

Examples may involve:

* Java heap
* native memory
* metaspace
* thread creation resources
* other JVM-managed areas

Conceptually:

```text
Stack problem
    ↓
StackOverflowError

General memory exhaustion
    ↓
OutOfMemoryError
```

---

# 20. Too Many Threads

Creating many platform threads can cause memory/resource exhaustion.

For example:

```text
10 threads
100 threads
1,000 threads
10,000 threads
...
```

Each platform thread consumes resources, including stack-related resources.

Eventually the process or operating system may be unable to create more threads.

This can result in errors such as:

```text
OutOfMemoryError: unable to create native thread
```

The exact error and circumstances depend on the JVM, OS, and resource limits.

---

# 21. Why Stack Size Matters in Thread Pools

Suppose:

```text
10,000 platform threads
```

and each thread has significant stack allocation/reservation requirements.

The memory impact can become substantial.

Conceptually:

```text
Thread 1 → Stack
Thread 2 → Stack
Thread 3 → Stack
...
Thread 10,000 → Stack
```

This is one reason uncontrolled platform-thread creation is dangerous.

Thread pools help by limiting the number of simultaneously existing worker threads.

---

# 22. Stack and Recursion

Recursion creates additional frames.

Example:

```java
int factorial(int n) {

    if (n == 0) {
        return 1;
    }

    return n * factorial(n - 1);
}
```

For:

```text
factorial(4)
```

the conceptual stack is:

```text
factorial(4)
    ↓
factorial(3)
    ↓
factorial(2)
    ↓
factorial(1)
    ↓
factorial(0)
```

The deepest point contains multiple active frames.

After the base case returns, frames unwind:

```text
factorial(0)
    ↑
factorial(1)
    ↑
factorial(2)
    ↑
factorial(3)
    ↑
factorial(4)
```

---

# 23. Stack Unwinding

When a method returns:

```text
Top frame
    ↓
returns
    ↓
removed from active call chain
    ↓
caller resumes
```

Example:

```text
A()
 ↓
B()
 ↓
C()
```

When `C()` returns:

```text
A()
 ↓
B()
```

Then when `B()` returns:

```text
A()
```

This is called stack unwinding in the normal return path.

Exception propagation also causes stack unwinding.

---

# 24. Exception Stack Unwinding

Consider:

```java
void methodA() {
    methodB();
}

void methodB() {
    methodC();
}

void methodC() {
    throw new RuntimeException();
}
```

Conceptually:

```text
methodA()
    ↓
methodB()
    ↓
methodC()
    ↓
exception
    ↓
search for handler
    ↓
unwind methodC
    ↓
unwind methodB
    ↓
unwind methodA
```

If no handler is found, the thread terminates after the exception reaches the top of the execution path.

---

# 25. Stack Trace

When an exception occurs, Java can produce a stack trace.

Example:

```text
java.lang.RuntimeException
    at Service.methodC(Service.java:20)
    at Service.methodB(Service.java:15)
    at Service.methodA(Service.java:10)
    at Main.main(Main.java:5)
```

This represents the active call chain at the point where the exception was observed.

Thread dumps similarly expose stack traces for currently executing/waiting threads.

---

# 26. Thread Stack and Debugging

Suppose production shows:

```text
"payment-worker-3" BLOCKED
    at PaymentService.process(...)
    at PaymentWorker.run(...)
```

The stack tells you:

```text
Which thread?
     ↓
What state?
     ↓
What code path?
     ↓
Where is it blocked?
```

This is why thread dumps are extremely valuable for concurrency debugging.

---

# 27. Stack and Context Switching

When the OS switches execution between platform threads, the CPU/runtime must preserve enough execution state for each thread to resume correctly.

Conceptually:

```text
Thread A
   |
   +-- execution state
   |
   ↓
Context Switch
   |
   ↓
Thread B
   |
   +-- execution state
```

The exact mechanics involve CPU registers, stack pointers, instruction pointers, OS scheduling structures, and JVM/native runtime behavior.

The important concept is:

> Each thread must be able to suspend and later resume its execution from the correct point.

---

# 28. Stack Pointer and Instruction Pointer

At the machine level, thread execution involves processor state such as:

* stack pointer
* instruction pointer / program counter
* general-purpose registers
* architecture-specific state

Conceptually:

```text
Thread Execution State

+-----------------------+
| Instruction Pointer   |
+-----------------------+
| Stack Pointer         |
+-----------------------+
| CPU Registers         |
+-----------------------+
| Other CPU State       |
+-----------------------+
```

When execution resumes, the CPU needs the appropriate state to continue.

The exact register names and mechanisms are CPU/OS dependent.

---

# 29. Java Program Counter

The JVM specification describes a **program counter register** associated with each JVM thread.

For a normal Java method, it indicates the JVM instruction currently being executed.

For native methods, the JVM specification does not require a specific value for this register.

Conceptually:

```text
Thread
  |
  +-- Program Counter
          |
          +-- current bytecode execution position
```

This is different from saying that it is literally one CPU register.

The physical implementation depends on the JVM.

---

# 30. Thread Stack and Native Stack

For platform threads, there can be a distinction between:

```text
Java/JVM execution stack model
```

and:

```text
Native machine stack
```

A simplified model:

```text
Java Thread
     |
     +-- JVM execution state
     |
     +-- Native thread
             |
             +-- Native stack
```

When code is interpreted, JVM runtime structures are involved.

When code is JIT-compiled, execution can involve native machine code, registers, and native stack structures.

The exact implementation differs across JVMs and execution modes.

---

# 31. Native Methods

Java can call native code through mechanisms such as JNI.

Example:

```java
native void nativeMethod();
```

Conceptually:

```text
Java Method
    ↓
Native Method
    ↓
Native Code
    ↓
OS / CPU
```

Thread execution can therefore cross the Java/native boundary.

This becomes important when debugging:

* native libraries
* JVM internals
* system calls
* I/O
* JNI
* native memory issues

---

# 32. Thread Execution Model

A simplified execution path is:

```text
Java Source
    ↓
Java Compiler
    ↓
Bytecode
    ↓
JVM
    ↓
Interpreter / JIT
    ↓
Machine Code
    ↓
CPU
```

At runtime:

```text
Thread
   ↓
Stack / Execution Context
   ↓
Method Invocation
   ↓
Bytecode / Compiled Code
   ↓
CPU Instructions
```

---

# 33. A Complete Example

Consider:

```java
public class Demo {

    static int add(int a, int b) {
        int result = a + b;
        return result;
    }

    static void process() {
        int value = add(10, 20);
        System.out.println(value);
    }

    public static void main(String[] args) {
        process();
    }
}
```

Conceptually, execution begins with:

```text
main()
```

Then:

```text
main()
  ↓
process()
  ↓
add()
```

The stack can be represented as:

```text
+----------------------+
| add()                |
| a = 10               |
| b = 20               |
| result = 30          |
+----------------------+
| process()            |
| value = ?            |
+----------------------+
| main()               |
+----------------------+
```

After `add()` returns:

```text
+----------------------+
| process()            |
| value = 30           |
+----------------------+
| main()               |
+----------------------+
```

After `process()` returns:

```text
+----------------------+
| main()               |
+----------------------+
```

After `main()` finishes:

```text
Thread
  ↓
TERMINATED
```

---

# 34. Multiple Threads and Independent Stacks

Suppose:

```java
Thread t1 = new Thread(() -> process());
Thread t2 = new Thread(() -> process());

t1.start();
t2.start();
```

Conceptually:

```text
Thread T1                    Thread T2

+----------------+           +----------------+
| process()      |           | process()      |
| local state    |           | local state    |
+----------------+           +----------------+
| run()          |           | run()          |
+----------------+           +----------------+
```

The stacks are independent.

However, both threads can access the same heap:

```text
Thread T1 Stack ─────┐
                     │
Thread T2 Stack ─────┼──→ Shared Heap
                     │
Thread T3 Stack ─────┘
```

This leads directly to the distinction:

```text
Private execution state
        vs
Shared application state
```

---

# 35. Why Thread Stacks Help Thread Safety

Consider:

```java
int calculate(int x) {
    int result = x * 2;
    return result;
}
```

If multiple threads invoke this method:

```text
Thread A → x = 10 → result = 20
Thread B → x = 50 → result = 100
```

The local variables are isolated because each invocation has its own execution frame.

This is one reason stateless methods are generally easier to make thread-safe.

However:

```java
int calculate(Account account) {
    account.balance++;
    return account.balance;
}
```

is different because:

```text
account
   ↓
Shared object
```

The stack does not protect the shared heap object.

---

# 36. Stack Does Not Automatically Make Code Thread-Safe

This is a common misconception.

Suppose:

```java
class Counter {

    int count;

    void increment() {
        count++;
    }
}
```

The local execution state of `increment()` is thread-specific, but:

```text
count
```

belongs to the shared object.

Therefore:

```text
Thread A Stack ──┐
                 ├──→ Counter.count
Thread B Stack ──┘
```

Multiple threads can race on the same field.

The stack provides execution isolation, not synchronization.

---

# 37. Stack Overflow in Multithreaded Applications

Each thread has its own stack.

Therefore one thread can experience:

```text
StackOverflowError
```

without every thread necessarily having the same problem.

Example:

```text
Thread A
  ↓
deep recursion
  ↓
StackOverflowError

Thread B
  ↓
normal execution
```

The application may still continue depending on the circumstances and whether other non-daemon threads remain alive.

---

# 38. Platform Thread Count and Memory

Suppose an application creates many platform threads:

```text
T1 → Stack
T2 → Stack
T3 → Stack
...
T10000 → Stack
```

Even before considering application heap usage, thread-related native resources can become significant.

This is one reason backend systems often use:

* bounded thread pools
* asynchronous I/O
* non-blocking APIs
* virtual threads where appropriate

---

# 39. Virtual Threads and Stack Storage

Virtual threads change the traditional stack model.

A virtual thread still needs to preserve its execution state, but its stack is managed differently from a platform thread's traditional native stack.

Conceptually:

```text
Platform Thread

Thread
  ↓
Dedicated OS thread
  ↓
Native stack


Virtual Thread

Virtual Thread
  ↓
JVM-managed continuation/stack state
  ↓
Carrier Thread
  ↓
OS Thread
```

Virtual-thread stack state can grow and shrink as needed rather than requiring a dedicated traditional OS-thread stack for every virtual thread.

This is one reason virtual threads can scale to very large numbers.

---

# 40. Continuations and Virtual Threads

A virtual thread's execution can be suspended and later resumed.

Conceptually:

```text
Virtual Thread A
       |
       ↓
   Execute
       |
       ↓
   Suspend
       |
       ↓
Stack / execution state preserved
       |
       ↓
   Resume later
       |
       ↓
Continue execution
```

This behavior is fundamental to virtual-thread scheduling.

The detailed implementation involves JVM mechanisms such as continuations and carrier threads.

---

# 41. Stack and Blocking Operations

For platform threads:

```text
Thread
  ↓
Blocking I/O
  ↓
Platform thread may remain tied to underlying OS thread
```

For virtual threads:

```text
Virtual Thread
  ↓
Suitable blocking operation
  ↓
Virtual thread can suspend
  ↓
Carrier thread can execute another virtual thread
```

This difference is central to why virtual threads are useful for high-concurrency blocking workloads.

---

# 42. Stack Memory Is Different From Heap Memory

A simplified memory model:

```text
JVM Process
│
├── Java Heap
│     ├── Objects
│     └── Arrays
│
├── Thread Stacks
│     ├── Thread 1
│     ├── Thread 2
│     └── Thread 3
│
├── Metaspace
│
└── Other JVM / Native Memory
```

This is a conceptual model, not an exact complete JVM memory map.

A production JVM has many additional memory regions and native allocations.

---

# 43. Common Misconceptions

## Misconception 1

> Every local variable physically lives on the stack.

Not necessarily.

The JVM/JIT can optimize variables into registers or eliminate them.

The stack model is primarily an execution abstraction.

---

## Misconception 2

> Every object lives on the heap.

As a conceptual model this is useful, but JIT optimizations such as escape analysis can eliminate or transform allocations.

---

## Misconception 3

> Stack memory is shared by all threads.

False.

Each platform thread has its own execution stack.

---

## Misconception 4

> Heap objects are automatically thread-safe because the JVM manages memory.

False.

Memory management and thread safety are different concerns.

---

## Misconception 5

> Increasing `-Xss` always improves application performance.

False.

A larger stack can support deeper call chains but increases per-thread memory requirements.

---

## Misconception 6

> Stack overflow means the Java heap is full.

False.

`StackOverflowError` generally indicates excessive call-stack depth or stack exhaustion.

---

## Misconception 7

> The JVM stack is literally an array of Java method objects.

False.

A stack frame is an execution abstraction containing information needed for a method invocation.

---

# 44. Interview Mental Model

Remember:

```text
                 Java Thread
                      |
                      v
               Thread Execution
                      |
                      v
                  Stack
                      |
          +-----------+-----------+
          |           |           |
          v           v           v
      Frame A      Frame B      Frame C
          |
          +-- Local Variables
          |
          +-- Operand Stack
          |
          +-- Execution Information
                      |
                      v
               Bytecode / JIT
                      |
                      v
                Machine Code
                      |
                      v
                    CPU
```

And:

```text
Thread Stack = thread-specific execution state

Java Heap = shared object memory
```

---

# 45. Key Takeaways

1. Every platform thread has its own execution stack.
2. The stack stores information required for method execution.
3. Each active method invocation has an associated stack frame.
4. Stack frames conceptually contain local variables and an operand stack.
5. The JVM specification defines an abstract execution model; physical implementation is JVM-specific.
6. Local variables are associated with individual method invocations.
7. A local reference can point to a shared heap object.
8. The Java heap is shared among threads within a JVM.
9. Thread stacks provide execution isolation but do not guarantee thread safety.
10. Recursive calls increase stack depth.
11. Excessive recursion can result in `StackOverflowError`.
12. Platform threads require significant thread-related resources.
13. Excessive platform-thread creation can lead to native resource exhaustion.
14. JIT compilation can optimize away the simple physical distinction between stack variables and registers.
15. Thread dumps expose useful stack information for concurrency debugging.
16. Virtual threads use a different JVM-managed execution model.
17. Understanding stack vs heap is essential for understanding Java concurrency.

---

# 46. Interview Questions

## Basic

1. What is a thread stack?
2. Why does every thread have its own stack?
3. What is a stack frame?
4. What is stored in a stack frame?
5. What is the difference between stack and heap?
6. Are local variables shared between threads?
7. What happens when a method returns?
8. What causes `StackOverflowError`?
9. What is recursion's relationship with the stack?
10. Why are thread stacks important?

## Intermediate

1. What is the relationship between a stack frame and a method invocation?
2. What is the JVM operand stack?
3. What is the local variable array?
4. Where does a local object reference live?
5. Where does the object referenced by a local variable live?
6. Why doesn't a thread's private stack guarantee thread safety?
7. What happens to a thread's stack when it terminates?
8. Why can too many threads cause memory problems?
9. What does `-Xss` control?
10. How can a thread dump help diagnose a problem?

## SDE2 / Advanced

1. Explain the complete lifecycle of a stack frame.
2. What is the difference between JVM stack concepts and physical native stack memory?
3. Why is "local variables live on the stack" an oversimplification?
4. How can JIT compilation change the physical representation of local variables?
5. What is escape analysis?
6. How can escape analysis affect object allocation?
7. Explain stack overflow vs heap out-of-memory.
8. How does stack usage affect thread-pool sizing?
9. How can stack traces help debug production concurrency problems?
10. Explain stack behavior for multiple concurrent threads.

## SDE3 / Deep Dive

1. Explain the relationship between JVM frames, native frames, JIT-compiled code, and CPU registers.
2. How does execution differ between interpreted and JIT-compiled code?
3. How does the JVM preserve thread execution state?
4. How does context switching interact with thread execution state?
5. How do platform-thread stacks differ conceptually from virtual-thread stacks?
6. Why can virtual threads support many more concurrent tasks than platform threads?
7. Explain how stack state can be suspended and resumed for virtual threads.
8. How can thread count, stack size, and native memory limits interact?
9. How would you diagnose a production `StackOverflowError`?
10. How would you diagnose native thread exhaustion?

---

# 47. Final Mental Model

```text
                         JVM
                          |
              +-----------+-----------+
              |                       |
          Java Heap              Thread Execution
              |                       |
       Shared Objects            Thread Stack
                                      |
                              +-------+-------+
                              |               |
                         Stack Frames     Execution State
                              |
                    +---------+---------+
                    |         |         |
                 Locals    Operand   Method
                           Stack     Context
                              |
                              v
                       Bytecode / JIT
                              |
                              v
                       Machine Code
                              |
                              v
                            CPU
```

> **A thread stack is the thread-specific execution structure used to maintain active method invocations and their execution state. The JVM exposes this through an abstract frame model, while the actual physical representation can vary with the JVM, interpreter, JIT compiler, CPU architecture, and runtime optimizations.**

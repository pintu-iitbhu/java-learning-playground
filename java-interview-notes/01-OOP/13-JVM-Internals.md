# Chapter 5 – JVM Internals

> "The Java Virtual Machine (JVM) is responsible for loading classes, managing memory, executing bytecode, optimizing execution using the JIT compiler, and reclaiming memory through garbage collection. Understanding the JVM is essential for writing efficient Java applications and succeeding in SDE-2/SDE-3 interviews."

---

# Learning Objectives

After completing this chapter, you should be able to answer:

- What is the JVM?
- What are the different runtime memory areas?
- Where are objects stored?
- What is the difference between Stack and Heap?
- What is Metaspace?
- What is Object Header?
- What is Mark Word?
- What is Klass Pointer?
- What is Object Alignment?
- What are Compressed OOPs?
- What is TLAB?
- How are objects allocated in Eden?
- Why is object allocation fast?
- What interview questions are commonly asked?

---

# JVM Runtime Memory

```text
                    JVM

        +-------------------------+
        |      Method Area        |
        |      (Metaspace)        |
        +-------------------------+

        +-------------------------+
        |        Heap             |
        |  Eden | S0 | S1 | Old   |
        +-------------------------+

        +-------------------------+
        |       Thread 1          |
        |      Java Stack         |
        +-------------------------+

        +-------------------------+
        |       Thread 2          |
        |      Java Stack         |
        +-------------------------+

        +-------------------------+
        |    PC Register          |
        +-------------------------+

        +-------------------------+
        |   Native Method Stack   |
        +-------------------------+
```

---

# 5.1 Java Stack

## Definition

Each Java thread owns its own stack.

The stack stores:

- Local variables
- Primitive values
- Object references
- Method frames
- Return addresses

Every method invocation creates a new **stack frame**.

---

## Example

```java
class Demo {

    static void m2() {

    }

    static void m1() {

        m2();

    }

    public static void main(String[] args) {

        m1();

    }

}
```

Execution:

```text
main()

↓

m1()

↓

m2()
```

Stack:

```text
+-------------+
| m2 Frame    |
+-------------+
| m1 Frame    |
+-------------+
| main Frame  |
+-------------+
```

---

## Characteristics

- Thread-local
- LIFO
- Automatically managed
- Fast allocation
- Stores references, not objects

---

## Common Interview Questions

Q. Do objects live on the stack?

Answer:

No.

Only references are stored on the stack.

Objects live on the heap (conceptually, subject to JVM optimizations).

---

# 5.2 Heap

## Definition

The Heap is the runtime memory area used for storing objects.

All threads share the heap.

Example:

```java
Student s = new Student();
```

```text
Stack

s

↓

Heap

Student Object
```

---

## Heap Layout

```text
Heap

+---------------------+

Young Generation

| Eden |

| Survivor 0 |

| Survivor 1 |

+---------------------+

Old Generation

+---------------------+
```

---

## Why Heap?

Objects generally outlive method execution.

The heap enables sharing and managed lifetime.

---

## Interview Points

- Shared by all threads
- GC-managed
- Objects allocated here
- Larger than stack
- Allocation usually happens in Eden

---

# 5.3 Metaspace

Metaspace stores **class metadata**.

It does **not** store ordinary Java objects.

Contains:

- Class metadata
- Method metadata
- Field metadata
- Runtime constant pool

Introduced in Java 8 to replace PermGen.

---

# 5.4 Object Header

Every Java object begins with an object header.

Conceptually:

```text
+---------------------+
| Mark Word           |
+---------------------+
| Klass Pointer       |
+---------------------+
| Instance Data       |
+---------------------+
| Padding             |
+---------------------+
```

The exact layout depends on the JVM implementation and configuration.

---

# 5.5 Mark Word

The Mark Word stores runtime information associated with the object.

Conceptually, it can hold information related to:

- Lock state
- Identity hash code
- GC age
- Synchronization metadata

The exact bit layout varies between JVM implementations and versions.

---

# 5.6 Klass Pointer

The Klass Pointer links the object to its class metadata.

Conceptually:

```text
Student Object

↓

Klass Pointer

↓

Student Class Metadata

↓

Methods

Fields

Constructors
```

This allows the JVM to determine the runtime type and associated metadata.

---

# 5.7 Object Alignment

Objects are aligned to improve memory access efficiency.

Example:

```text
Header

+

Fields

+

Padding

↓

8-byte aligned
```

Padding may be added so the total object size satisfies the JVM's alignment requirements.

---

# 5.8 Compressed OOPs

Compressed Ordinary Object Pointers (Compressed OOPs) reduce the size of object references on supported JVM configurations.

Benefits:

- Smaller object size
- Better cache utilization
- Lower memory consumption

The JVM enables or disables this optimization based on configuration and heap size.

---

# 5.9 TLAB

TLAB = Thread Local Allocation Buffer.

Each thread can receive a small allocation region.

```text
Thread

↓

TLAB

↓

Object Allocation
```

Advantages:

- Less synchronization
- Fast allocation
- Better scalability

---

# 5.10 Eden Allocation

New objects are typically allocated in Eden.

```text
Heap

Young Generation

+----------------+

Eden

↓

Survivor

↓

Old

+----------------+
```

Lifecycle:

```text
new Student()

↓

Eden

↓

Minor GC

↓

Survivor

↓

Old Generation
```

Objects that remain reachable across collections may eventually be promoted.

---

# Stack vs Heap

| Stack | Heap |
|--------|------|
| Thread-local | Shared |
| Stores frames | Stores objects |
| Fast | Larger |
| Auto cleanup | GC-managed |
| LIFO | Managed by JVM |

---

# Common Interview Questions

- Why are objects allocated on the heap?
- What is stored on the stack?
- Difference between Stack and Heap?
- What is Metaspace?
- What is Object Header?
- What is Mark Word?
- Why is object allocation fast?
- What is TLAB?
- What is Eden?
- What are Compressed OOPs?
- Why is alignment required?
- Why is Metaspace outside the heap?
- What happens when Eden becomes full?

---

# Common Mistakes

- Thinking stack stores objects.
- Confusing Metaspace with Heap.
- Believing Mark Word contains object data.
- Assuming object size is only the sum of its fields.
- Ignoring alignment and header overhead.

---

# SDE-2 Discussion

Interviewers expect you to explain:

- Heap vs Stack
- Eden allocation
- TLAB
- Metaspace
- Object Header
- Mark Word
- Compressed OOPs

---

# SDE-3 Discussion

Senior-level discussions often extend to:

- JOL (Java Object Layout) for inspecting object layouts
- Cache locality and memory footprint
- Pointer compression trade-offs
- Allocation paths (TLAB vs shared allocation)
- Escape Analysis and Scalar Replacement
- GC implications of object allocation patterns
- How synchronization state is represented in the object header (implementation-dependent)

---

# Quick Revision

```text
Stack
↓

References

↓

Heap

↓

Objects

↓

Object Header

↓

Mark Word

↓

Klass Pointer

↓

Alignment

↓

TLAB

↓

Eden
```

---

# Summary

- Every thread owns its own Java Stack.
- Objects are generally allocated on the Heap.
- Metaspace stores class metadata.
- Every object starts with an Object Header.
- The Object Header includes a Mark Word and a reference to class metadata.
- Object alignment improves memory efficiency and access performance.
- Compressed OOPs reduce reference size on supported JVM configurations.
- TLABs make allocation fast by reducing contention.
- Most new objects are initially allocated in Eden.
# Chapter 4 – Object Creation Internals

> "Creating an object in Java looks like a single operation, but `new` can trigger class loading, linking, initialization, memory allocation, object initialization, constructor execution, and reference assignment."

---

# Learning Objectives

After completing this chapter, you should be able to answer:

* What exactly happens when `new` is used?
* What happens internally when `new Student()` executes?
* When is a class loaded?
* What are Loading, Linking, and Initialization?
* What happens during the Linking phase?
* What is the difference between Preparation and Initialization?
* When is heap memory allocated?
* When does the constructor execute?
* What does `new` return?
* Where is the returned reference stored?
* Can object creation trigger class initialization?
* What happens when a class has already been initialized?
* What happens when object creation fails?
* How does bytecode represent object creation?
* What does the JVM do with `new`, `dup`, and `invokespecial`?

---

# 4.1 `new` Keyword

## Definition

The `new` operator is used to create a new object of a class.

Example:

```java
Student student = new Student();
```

At source-code level, this looks like one operation.

Conceptually, several operations are involved:

```text
new Student()
      │
      ▼
Check Class
      │
      ▼
Class Loading if required
      │
      ▼
Linking if required
      │
      ▼
Initialization if required
      │
      ▼
Allocate Object
      │
      ▼
Default Initialization
      │
      ▼
Constructor Invocation
      │
      ▼
Return Reference
```

---

## Important Distinction

The following are different things:

```java
Student student;
```

```java
Student student = null;
```

```java
new Student();
```

```java
Student student = new Student();
```

### 1. Declaration

```java
Student student;
```

A reference variable is declared.

No `Student` object is created.

---

### 2. Null Assignment

```java
Student student = null;
```

A reference variable exists and contains `null`.

No object is created.

---

### 3. Object Creation

```java
new Student();
```

A new object is created.

---

### 4. Object Creation + Reference Assignment

```java
Student student = new Student();
```

A new object is created and its reference is assigned to `student`.

---

# What Does `new` Actually Do?

Conceptually:

```text
new
│
├── Ensure class is usable
├── Allocate memory
├── Initialize object fields
├── Execute constructor
└── Produce object reference
```

The exact JVM execution is represented by bytecode instructions.

---

# Important Interview Point

`new` does **not simply mean "allocate memory."**

Object creation involves:

1. Ensuring the class is loaded.
2. Linking the class if necessary.
3. Initializing the class if required.
4. Allocating object memory.
5. Initializing instance fields.
6. Invoking the constructor.
7. Returning the reference.

---

# Example

```java
class Student {

    String name;
    int age;

    Student() {
        name = "Unknown";
        age = 0;
    }
}
```

Creating the object:

```java
Student student = new Student();
```

Conceptually:

```text
Student Class
      │
      ▼
Class Metadata
      │
      ▼
Allocate Student Object
      │
      ├── name = null
      └── age = 0
      │
      ▼
Constructor Executes
      │
      ├── name = "Unknown"
      └── age = 0
```

---

# 4.2 Bytecode

Understanding bytecode is extremely useful for SDE-2/SDE-3 Java interviews.

Consider:

```java
class Student {

    Student() {
    }
}

public class Main {

    public static void main(String[] args) {

        Student student = new Student();
    }
}
```

Compile:

```bash
javac Main.java
```

Inspect bytecode:

```bash
javap -c Main
```

Conceptually, the relevant bytecode looks like:

```text
new           # Student
dup
invokespecial # Student.<init>
astore_1
```

These instructions are important.

---

# `new`

The `new` bytecode instruction:

* Creates an uninitialized object.
* Allocates memory for the object.
* Produces a reference to the object.

Conceptually:

```text
new Student
     │
     ▼
Heap Object
```

However, the object is not yet fully initialized.

---

# `dup`

Why does the JVM need `dup`?

Because the reference produced by `new` is needed for constructor invocation and eventually for assignment.

Conceptually:

```text
new Student
      │
      ▼
Reference
      │
     dup
    /   \
   /     \
constructor
   \
    local variable
```

The JVM operand stack requires this duplicated reference.

---

# `invokespecial`

The constructor is represented as:

```text
<init>
```

Example:

```java
Student()
```

becomes conceptually:

```text
Student.<init>()
```

The JVM uses:

```text
invokespecial
```

to invoke the constructor.

---

# `astore`

The resulting reference is stored into a local variable.

Conceptually:

```text
Heap
  │
  ▼
Student Object

Reference
  │
  ▼
Local Variable
student
```

---

# Complete Bytecode Flow

```text
new
 │
 ▼
Uninitialized Object Reference
 │
 ▼
dup
 │
 ├───────────────┐
 ▼               ▼
invokespecial    astore
 │               │
 ▼               ▼
<init>()         local variable
 │
 ▼
Initialized Object
```

---

# Important Point

The Java constructor is **not an ordinary method**.

Constructors have the special JVM name:

```text
<init>
```

A constructor:

* Initializes a newly created object.
* Cannot be called like a normal method.
* Is invoked through JVM constructor invocation semantics.

---

# Bytecode Example

Source:

```java
Student student = new Student();
```

Conceptually:

```text
new Student
dup
invokespecial Student.<init>
astore_1
```

This is one of the most important bytecode patterns to remember.

---

# 4.3 Class Loading

Before the JVM can create an object of a class, the class must be available to the JVM.

Consider:

```java
Student student = new Student();
```

The JVM needs the runtime representation of `Student`.

If `Student` has not been loaded yet, class loading occurs.

---

# Class Loading Pipeline

```text
Student.class
      │
      ▼
Class Loader
      │
      ▼
Loading
      │
      ▼
Linking
      │
      ├── Verification
      ├── Preparation
      └── Resolution
      │
      ▼
Initialization
```

---

# Class Loader

Java uses ClassLoaders to load classes.

The commonly discussed built-in hierarchy is:

```text
Bootstrap ClassLoader
        │
        ▼
Platform ClassLoader
        │
        ▼
Application ClassLoader
```

The Application ClassLoader generally loads application classes from the classpath/module path.

---

# Does `new` Always Load the Class?

No.

This is an important distinction.

If the class is already loaded and initialized:

```java
new Student();
```

does not load it again.

The class loading process happens only when required.

---

# Class Loading vs Object Creation

These are separate concepts.

```text
Class Loading
     │
     ▼
Class Metadata
     │
     │
     ├───────────────┐
     ▼               ▼
Object 1          Object 2
```

One loaded class can create many objects.

For example:

```java
Student s1 = new Student();
Student s2 = new Student();
Student s3 = new Student();
```

The class is not loaded separately for each object.

---

# Class Identity

A JVM class is identified not simply by its class name.

Conceptually:

```text
Class Identity ≈
ClassLoader + Fully Qualified Class Name
```

Therefore, the same class name loaded by different class loaders can represent different runtime types.

This is particularly important in:

* Application servers
* Plugin systems
* Containers
* Hot deployment
* Modular applications

---

# 4.4 Linking

After Loading comes Linking.

```text
Loading
   │
   ▼
Linking
   │
   ├── Verification
   ├── Preparation
   └── Resolution
```

---

# 4.4.1 Verification

Verification checks whether the loaded class file is structurally and semantically valid for the JVM.

The verifier helps ensure:

* Bytecode follows JVM rules.
* Operand stack usage is valid.
* Types are used correctly.
* Illegal bytecode patterns are rejected.
* Control flow is structurally valid.

Conceptually:

```text
.class file
     │
     ▼
Verifier
     │
 ┌───┴────┐
 │        │
Valid    Invalid
 │        │
 ▼        ▼
Continue  Error
```

---

# Why Verification Exists

Java bytecode may come from:

* Java compiler
* Another JVM language
* Generated bytecode
* Dynamically generated classes

The JVM cannot blindly trust bytecode.

Verification provides an important safety boundary.

---

# 4.4.2 Preparation

During Preparation, the JVM prepares memory required for class-level/static data and assigns default values as defined by the JVM initialization process.

Example:

```java
class Counter {

    static int count = 100;
}
```

Conceptually:

During Preparation:

```text
count = 0
```

During Initialization:

```text
count = 100
```

This distinction is a common interview question.

---

# Important Exception: Constant Variables

Consider:

```java
class Demo {

    static final int VALUE = 100;
}
```

A compile-time constant can be treated specially by the JVM and may be initialized as part of class preparation rather than requiring ordinary class initialization.

Therefore, do not memorize:

> "Every static field becomes zero during preparation."

The precise behavior depends on whether the field is a compile-time constant.

---

# 4.4.3 Resolution

Resolution connects symbolic references in the class's runtime constant pool to actual runtime entities.

For example:

```java
student.study();
```

The bytecode may initially contain a symbolic reference to a method.

Resolution allows the JVM to associate that symbolic reference with the appropriate runtime method/field/class.

Resolution can occur lazily in JVM implementations.

Therefore:

> Linking is conceptually described as Verification + Preparation + Resolution, but resolution does not necessarily happen eagerly for every symbolic reference.

---

# 4.5 Initialization

Initialization is different from object initialization.

This distinction is extremely important.

## Class Initialization

Initializes static state.

Example:

```java
class Student {

    static String college = "IIT";

    static {
        System.out.println("Class initialized");
    }
}
```

---

## Object Initialization

Initializes an individual object.

Example:

```java
Student student = new Student();
```

The constructor initializes the newly created object.

---

# Class Initialization Flow

```text
Loading
   ↓
Linking
   ↓
Initialization
   ↓
Class Ready
```

---

# Static Initialization

Example:

```java
class Demo {

    static int x = 10;

    static {
        System.out.println("Static block");
    }
}
```

During class initialization:

```text
x = 10

↓

static block executes
```

---

# When Does Class Initialization Happen?

Common triggers include:

* Creating an instance of the class.
* Invoking a static method.
* Accessing a non-constant static field.
* Certain reflective operations.
* JVM startup initialization of the class containing `main`.

Example:

```java
class Demo {

    static {
        System.out.println("Initialized");
    }
}

public class Main {

    public static void main(String[] args) {

        new Demo();
    }
}
```

Output:

```text
Initialized
```

before the constructor executes.

---

# Important Distinction

```java
new Student();
```

may involve:

```text
Class Initialization
        ↓
Object Allocation
        ↓
Object Initialization
        ↓
Constructor
```

But class initialization happens only once per class initialization context, while each object gets initialized separately.

---

# 4.6 Heap Allocation

Once the class is ready and an object needs to be created, the JVM allocates memory for the object.

Example:

```java
Student student = new Student();
```

The object is conceptually allocated on the heap.

---

# Heap Structure

A simplified generational heap:

```text
Heap
│
├── Young Generation
│    │
│    ├── Eden
│    ├── Survivor
│    └── Survivor
│
└── Old Generation
```

New objects are typically allocated in the young generation, commonly in Eden.

The exact allocation behavior depends on the JVM and garbage collector.

---

# TLAB

HotSpot JVMs commonly use:

**Thread-Local Allocation Buffers (TLABs)**.

Each thread can have a small allocation region:

```text
Thread 1
   │
   ▼
TLAB
+------------------+
| Object allocation |
+------------------+

Thread 2
   │
   ▼
TLAB
+------------------+
| Object allocation |
+------------------+
```

This reduces contention during object allocation.

---

# Why Object Allocation Can Be Fast

Modern JVMs can make ordinary object allocation very cheap because:

* Allocation can be a simple pointer bump.
* TLABs reduce synchronization.
* The object layout is known.
* The JVM performs aggressive runtime optimization.

Simplified:

```text
Current Free Address
        │
        ▼
+-------------------+
| New Object        |
+-------------------+
        │
        ▼
Move Allocation Pointer
```

This is one reason why:

> "Object creation is always expensive."

is an incorrect generalization.

---

# Object Memory Layout

A simplified object layout:

```text
+---------------------------+
| Object Header             |
+---------------------------+
| Instance Field 1          |
+---------------------------+
| Instance Field 2          |
+---------------------------+
| Instance Field 3          |
+---------------------------+
| Alignment Padding         |
+---------------------------+
```

The exact layout depends on:

* JVM implementation
* Architecture
* Field types
* Object alignment
* JVM options

---

# Object Header

The object header can contain information associated with:

* Object identity/hash information
* Lock state
* Garbage collection state
* Class metadata association

A simplified conceptual representation:

```text
Object Header
+----------------------+
| Mark Word            |
+----------------------+
| Class Pointer        |
+----------------------+
```

The exact HotSpot representation varies by JVM version and configuration.

---

# Default Initialization

Before the constructor body executes, instance fields receive default values.

Example:

```java
class Student {

    int age;
    boolean active;
    String name;
}
```

Initially:

```text
age    = 0
active = false
name   = null
```

Then object initialization and constructor execution continue.

---

# Important Rule

Instance fields always receive default values before the constructor body runs.

Primitive defaults:

| Type      | Default    |
| --------- | ---------- |
| byte      | 0          |
| short     | 0          |
| int       | 0          |
| long      | 0L         |
| float     | 0.0f       |
| double    | 0.0d       |
| char      | `'\u0000'` |
| boolean   | false      |
| reference | null       |

---

# 4.7 Constructor Invocation

After memory allocation and initial object setup, the constructor executes.

Example:

```java
class Student {

    String name;

    Student(String name) {
        this.name = name;
    }
}
```

Creating:

```java
Student student = new Student("Pintu");
```

Conceptually:

```text
Allocate Object
      ↓
Fields get default values
      ↓
Constructor invoked
      ↓
this.name = "Pintu"
```

Final state:

```text
Student Object

name = "Pintu"
```

---

# Constructor Is Special

A constructor:

* Has the same name as the class.
* Has no return type.
* Is represented as `<init>` in bytecode.
* Initializes a newly created object.
* Cannot be inherited.
* Cannot be overridden.

---

# Constructor Chaining

Example:

```java
class Student {

    String name;
    int age;

    Student() {
        this("Unknown", 0);
    }

    Student(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

Execution:

```text
Student()
   ↓
this("Unknown", 0)
   ↓
Student(String, int)
   ↓
Object initialized
```

---

# `super()` and Constructor Invocation

Every constructor must ultimately invoke a superclass constructor.

Example:

```java
class Student extends Person {

    Student() {
        super();
    }
}
```

If `super()` is not explicitly written, Java may insert an implicit call to the accessible no-argument superclass constructor.

At JVM level, constructor invocation uses:

```text
invokespecial
```

---

# Object Initialization Order

For:

```java
class Child extends Parent {

    int x = 10;

    {
        System.out.println("Child initializer");
    }

    Child() {
        System.out.println("Child constructor");
    }
}
```

The broad initialization order is:

```text
Superclass initialization
        ↓
Superclass instance initialization
        ↓
Superclass constructor
        ↓
Subclass instance field initialization
        ↓
Subclass instance initializer
        ↓
Subclass constructor
```

Static initialization happens separately during class initialization.

---

# 4.8 Returning Reference

After successful constructor execution, the expression:

```java
new Student();
```

produces a reference to the newly initialized object.

Example:

```java
Student student = new Student();
```

Conceptually:

```text
Heap

+----------------------+
| Student Object       |
|----------------------|
| name                 |
| age                  |
+----------------------+
          ▲
          │
          │ reference
          │
Stack     │
+---------┴------------+
| student              |
+----------------------+
```

---

# Reference Assignment

The reference produced by:

```java
new Student()
```

is assigned to:

```java
student
```

The variable does not contain the object itself.

It contains a reference to the object.

---

# Complete Object Creation Flow

Consider:

```java
Student student = new Student();
```

A useful mental model is:

```text
Source Code
     │
     ▼
Compiler
     │
     ▼
Bytecode
     │
     ▼
Class available?
     │
 ┌───┴────┐
 │        │
 No       Yes
 │        │
 ▼        │
Loading   │
 │        │
 ▼        │
Linking   │
 │        │
 ▼        │
Initialization
 │
 └────────┐
          ▼
      Heap Allocation
          │
          ▼
    Default Field Values
          │
          ▼
   Constructor Invocation
          │
          ▼
    Initialized Object
          │
          ▼
    Return Reference
          │
          ▼
     Local Variable
```

---

# Important Correction

Do not memorize the above as:

```text
Every new
→ Loading
→ Linking
→ Initialization
→ Allocation
```

This does **not happen every time**.

A class may already be loaded, linked, and initialized.

For:

```java
Student s1 = new Student();
Student s2 = new Student();
```

the class initialization happens once, while object allocation and constructor invocation happen twice.

```text
Class Initialization
        │
        │ once
        ▼
Student Class Ready
        │
   ┌────┴────┐
   ▼         ▼
Object 1   Object 2
```

---

# Object Creation vs Class Initialization

| Class Initialization                                     | Object Initialization          |
| -------------------------------------------------------- | ------------------------------ |
| Happens for class state                                  | Happens for each object        |
| Static fields                                            | Instance fields                |
| Static blocks                                            | Instance initializers          |
| Class-level operation                                    | Object-level operation         |
| Generally once per class initialization context          | Every object                   |
| Happens before first active use requiring initialization | Happens during object creation |

---

# What If Constructor Throws an Exception?

Example:

```java
class Student {

    Student() {
        throw new RuntimeException();
    }
}
```

Then:

```java
Student student = new Student();
```

fails.

The constructor does not successfully complete.

The reference is not assigned to `student`.

Conceptually:

```text
Allocate Object
      ↓
Constructor
      ↓
Exception
      ↓
No successful reference assignment
```

The allocated object does not become normally reachable through the failed assignment and may eventually be reclaimed by GC.

---

# Can Constructor Return an Object?

No.

A constructor does not return a value.

```java
Student() {
}
```

is not equivalent to:

```java
Student createStudent() {
    return ...;
}
```

The object reference is produced by the object creation expression itself.

---

# Can We Create an Object Without `new`?

Yes.

Java provides multiple mechanisms that can result in object creation.

Examples include:

## 1. Reflection

```java
Student student =
        Student.class.getDeclaredConstructor().newInstance();
```

## 2. Cloning

```java
Student copy = original.clone();
```

assuming cloning is correctly implemented.

## 3. Deserialization

A deserialization mechanism can reconstruct an object from serialized state without invoking the normal constructor of the deserialized class in the usual way.

## 4. Factory Methods

```java
Student student = StudentFactory.create();
```

Internally the factory may use `new`, reflection, caching, or another mechanism.

---

# Common Interview Questions

## Basic

### Q1. What does `new` do?

It creates a new object and produces a reference to it.

---

### Q2. Does `new` always trigger class loading?

No.

Only if the class has not already been loaded.

---

### Q3. Does `new` always trigger class initialization?

Not necessarily.

Class initialization occurs only if required and only once for the relevant class initialization context.

---

### Q4. Where is the object allocated?

Conceptually on the heap.

The JVM may optimize the physical allocation through techniques such as escape analysis.

---

### Q5. Where is the reference stored?

For a local variable, the reference is typically represented in the current thread's stack frame.

An instance field reference is stored as part of the containing object.

A static field reference belongs to class-level state.

---

## Intermediate

### Q6. What happens first: constructor or memory allocation?

Memory must be allocated before the constructor can initialize that object.

---

### Q7. What happens before constructor execution?

The object is allocated and its instance fields receive default values; superclass/object initialization rules are then followed before the constructor body completes initialization.

---

### Q8. Why does bytecode contain `new`, `dup`, and `invokespecial`?

Because:

* `new` creates the uninitialized object.
* `dup` preserves the reference for constructor invocation and later use.
* `invokespecial` invokes `<init>`.

---

### Q9. Is a constructor a method?

At the Java language level, a constructor is a distinct language construct, not a method.

At JVM level, it is represented by a special method named:

```text
<init>
```

---

### Q10. Is object creation expensive?

Not necessarily.

Modern JVMs make ordinary allocation very efficient using techniques such as TLABs and pointer bumping.

The total cost of an object, however, can include:

* Allocation
* Initialization
* Constructor work
* Memory footprint
* GC pressure
* Cache effects

---

# Advanced Interview Questions

### Q11. What happens if a class is already initialized?

The JVM does not repeat class initialization.

Each subsequent object creation only performs the necessary object allocation and initialization.

---

### Q12. What is the difference between class initialization and object initialization?

Class initialization initializes static state.

Object initialization initializes an individual instance.

---

### Q13. What happens during Preparation?

The JVM prepares class-level storage and establishes default values for static fields, while compile-time constants may be treated specially.

---

### Q14. Can class loading happen without object creation?

Yes.

Example:

```java
Class.forName("com.example.Student");
```

can load and initialize a class without creating a `Student` instance.

---

### Q15. Can object creation happen without class initialization?

For ordinary Java class instances, active use through `new` requires the class to be initialized first if it has not already been initialized.

---

### Q16. Why is `invokespecial` used for constructors?

Constructors require special invocation semantics because `<init>` initializes a newly created object and is not a virtual method invocation.

---

### Q17. Why is `dup` used after `new`?

Because the reference produced by `new` is needed by the constructor invocation and also needs to remain available for storing into the local variable or another consumer.

---

### Q18. Can JVM eliminate object allocation?

Yes.

Through optimizations such as:

* Escape Analysis
* Scalar Replacement
* Lock Elimination

The JVM may determine that an object does not need to exist as a conventional heap object.

---

# Tricky Questions

## Question

```java
Student s1 = new Student();
Student s2 = new Student();
```

How many class initializations?

```text
One
```

How many objects?

```text
Two
```

How many references?

```text
Two
```

---

## Question

```java
Student s;

s = new Student();
```

How many objects?

```text
One
```

---

## Question

```java
new Student();
```

How many objects?

```text
One
```

The reference is simply not retained by a variable.

---

## Question

```java
Student s = null;
```

How many objects?

```text
Zero
```

---

# Common Mistakes

## Mistake 1

> `Student s;` creates an object.

Wrong.

It only declares a reference variable.

---

## Mistake 2

> `new` only allocates memory.

Incomplete.

It participates in object creation, including obtaining an initialized object through constructor invocation.

---

## Mistake 3

> Class loading happens every time `new` is used.

Wrong.

A loaded class can be reused for many objects.

---

## Mistake 4

> Constructor creates the object.

Not exactly.

The object is allocated before constructor execution.

The constructor initializes the already-created object.

---

## Mistake 5

> Constructor returns the object.

Wrong.

The object creation expression produces the reference.

---

## Mistake 6

> Every Java object must physically remain on the heap.

Too absolute.

The Java programming model treats objects as heap objects, but the JVM may optimize allocations away or replace object state through escape analysis and scalar replacement.

---

# Production Considerations

Object creation affects:

* Memory consumption
* Garbage collection pressure
* CPU usage
* CPU cache behavior
* Latency
* Throughput

Avoid blindly creating unnecessary temporary objects in hot paths.

Example:

```java
for (int i = 0; i < 1_000_000; i++) {
    String value = new String("Java");
}
```

This creates unnecessary objects.

Prefer appropriate reuse or simpler representations when profiling shows allocation pressure.

However:

> Do not optimize object allocation prematurely.

Modern JVM allocation is often extremely efficient.

Measure first.

---

# SDE-2 Discussion Points

An SDE-2 candidate should understand:

* `new` vs object reference.
* Class loading.
* Linking.
* Class initialization.
* Heap allocation.
* Constructors.
* Bytecode instructions.
* TLAB.
* Generational allocation.
* GC pressure.
* Escape analysis.
* Object lifecycle.

A strong explanation of:

```java
Student s = new Student();
```

should be possible without confusing class loading, class initialization, object allocation, and constructor execution.

---

# SDE-3 Discussion Points

At SDE-3 level, interviewers may explore:

## 1. Allocation Performance

Why is allocation often cheap?

```text
TLAB
  ↓
Bump Pointer
  ↓
Object
```

---

## 2. Escape Analysis

Can the JVM prove that an object does not escape a method?

If yes, it may eliminate the allocation or replace the object with scalar fields.

---

## 3. Allocation Pressure

Large allocation rates can cause:

```text
More allocations
      ↓
More young-generation occupancy
      ↓
More GC work
      ↓
Potential latency impact
```

---

## 4. Object Size

Object size depends on:

* Header
* Fields
* References
* Alignment
* JVM architecture
* Compressed references
* Padding

---

## 5. Class Loader Identity

Two classes with the same fully qualified name loaded by different class loaders can be different runtime types.

This matters in:

* Application servers
* Plugin architectures
* Containers
* Hot reload systems

---

# Quick Revision

```text
new Student()
```

Remember:

```text
1. Class must be available
        ↓
2. Class must be linked
        ↓
3. Class initialization if required
        ↓
4. Allocate object
        ↓
5. Default initialize fields
        ↓
6. Run initialization chain
        ↓
7. Execute constructor
        ↓
8. Produce object reference
        ↓
9. Assign reference
```

### Bytecode Pattern

```text
new
dup
invokespecial <init>
astore
```

### Class Lifecycle

```text
Loading
   ↓
Linking
   ├── Verification
   ├── Preparation
   └── Resolution
   ↓
Initialization
```

### Object Lifecycle

```text
Allocation
   ↓
Initialization
   ↓
Use
   ↓
Unreachable
   ↓
GC Eligible
   ↓
Memory Reclaimed
```

---

# Key Takeaways

* `new` is an object-creation expression, not merely a memory-allocation keyword.
* A class must be loaded before its objects can be created.
* Class loading, linking, and initialization are different phases.
* Linking consists conceptually of verification, preparation, and resolution.
* Class initialization initializes static state.
* Object initialization initializes instance state.
* Heap allocation happens before constructor execution.
* Instance fields receive default values before explicit initialization.
* Constructors are represented as `<init>` at JVM level.
* `new`, `dup`, and `invokespecial` are important bytecode instructions for ordinary object creation.
* A class is initialized once per relevant class-loader/class initialization context, while every object is initialized independently.
* Modern JVMs use TLABs and efficient allocation techniques.
* Escape analysis can eliminate or transform some allocations.
* Object creation should be optimized based on profiling rather than assumptions.

---

# Related Topics

For deeper study, continue with:

* [Classes](./02-Class.md)
* [Object Lifecycle](./03-Object-Lifecycle.md)
* [Constructors](./05-Constructors.md)
* [JVM Class Loading](../05-JVM/01-Class-Loading.md)
* [JVM Memory](../05-JVM/02-JVM-Memory.md)
* [Garbage Collection](../05-JVM/03-Garbage-Collection.md)
* [JVM Bytecode](../05-JVM/04-Bytecode.md)
* [Escape Analysis](../05-JVM/05-Escape-Analysis.md)

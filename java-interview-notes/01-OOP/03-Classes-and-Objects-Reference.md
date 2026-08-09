# Classes and Objects

**Module:** Java OOP
**Difficulty:** 🟢 SDE-1 → 🟡 SDE-2 → 🔴 SDE-3
**Interview Frequency:** ⭐⭐⭐ Must Know
**Prerequisites:** Java syntax, variables, methods, basic Java execution
**Related Chapters:** Constructors, `this` / `super`, Inheritance, Polymorphism, Encapsulation, JVM Memory, Garbage Collection

---

## 1. Definition

### What is a Class?

A **class** is a user-defined reference type that defines the structure and behavior of objects.

A class can contain:

* Instance fields
* Static fields
* Methods
* Constructors
* Initializer blocks
* Nested classes/interfaces/enums
* Access modifiers
* Type parameters

```java
class Employee {

    String name;
    int age;

    void work() {
        System.out.println(name + " is working");
    }
}
```

`Employee` is a class.

It describes what an `Employee` object **has** and **does**, but the class itself is not an individual employee.

---

### What is an Object?

An **object** is a runtime instance of a class.

```java
Employee employee = new Employee();
```

Here:

* `Employee` → reference type
* `employee` → reference variable
* `new Employee()` → object creation expression
* The object → runtime entity allocated by the JVM

---

### Class vs Object

| Class                                    | Object                                |
| ---------------------------------------- | ------------------------------------- |
| Type definition                          | Runtime instance                      |
| Describes structure and behavior         | Contains runtime state                |
| Exists as a loaded class definition      | Exists as an allocated runtime object |
| Can have static members                  | Has instance state                    |
| Used to create objects                   | Created from a class                  |
| Does not represent one particular entity | Represents a particular entity        |

---

### Important Terminology

```java
Employee employee = new Employee();
```

| Element      | Meaning                  |
| ------------ | ------------------------ |
| `Employee`   | Class/reference type     |
| `employee`   | Reference variable       |
| `new`        | Object creation operator |
| `Employee()` | Constructor invocation   |
| Object       | Runtime instance         |

The following distinction is critical:

```text
Class
  ↓
Defines a type

Reference variable
  ↓
Stores a reference to an object

Object
  ↓
Runtime entity containing instance state
```

---

## 2. Why Do We Need Classes and Objects?

Without classes and objects, large programs tend to become collections of unrelated data and functions.

Classes provide:

* Encapsulation of state and behavior
* A reusable type definition
* Abstraction of implementation details
* A natural boundary for ownership
* Better maintainability
* Better extensibility
* Support for inheritance and polymorphism

Objects provide:

* Runtime state
* Identity
* Behavior
* Interaction with other objects

### Example

Instead of:

```java
String userName;
int userAge;
double userBalance;
```

we can model:

```java
class User {

    String name;
    int age;
    double balance;

    void deposit(double amount) {
        balance += amount;
    }
}
```

Now state and behavior related to a user are grouped together.

---

## 3. Real-World Analogy

Consider a bank.

### Class

```text
BankAccount
-------------------------
accountNumber
balance
deposit()
withdraw()
```

This is the definition.

### Objects

```text
Account A
-------------------------
accountNumber = 1001
balance = 5000


Account B
-------------------------
accountNumber = 1002
balance = 12000
```

Both objects have the same structure and behavior but maintain different state.

```text
                  BankAccount Class
                         |
             +-----------+-----------+
             |                       |
             ▼                       ▼
        Account Object          Account Object
        balance = 5000          balance = 12000
```

---

# 4. Internal Working

Consider:

```java
class Employee {

    String name;
    int age;

    void work() {
        System.out.println(name + " is working");
    }
}

public class Main {

    public static void main(String[] args) {

        Employee employee = new Employee();

        employee.name = "Pintu";
        employee.age = 28;

        employee.work();
    }
}
```

Conceptually, the execution involves several stages.

### Step 1: Compilation

Java source code is compiled into bytecode.

```text
Employee.java
     |
     ▼
javac
     |
     ▼
Employee.class
```

---

### Step 2: Class Loading

When the JVM needs `Employee`, its class definition is loaded by the Class Loader subsystem.

High-level flow:

```text
Class Loader
     |
     ├── Loading
     ├── Linking
     │    ├── Verification
     │    ├── Preparation
     │    └── Resolution
     |
     └── Initialization
```

Detailed Class Loading belongs to the JVM/Class Loading chapter.

---

### Step 3: Object Creation

When:

```java
new Employee();
```

is executed, the JVM creates a new object instance.

Conceptually:

```text
Heap

+--------------------------+
| Employee Object          |
|--------------------------|
| name                     |
| age                      |
| object metadata          |
+--------------------------+
```

The exact object layout is JVM implementation dependent.

---

### Step 4: Reference Assignment

```java
Employee employee = new Employee();
```

Conceptually:

```text
Stack                         Heap

employee  ----------------->  Employee Object
                              name = null
                              age  = 0
```

The local variable `employee` contains a reference to the object.

It does **not** contain the complete object itself.

---

### Step 5: State Modification

```java
employee.name = "Pintu";
employee.age = 28;
```

The object's instance state changes:

```text
Heap

+--------------------------+
| Employee Object          |
|--------------------------|
| name = "Pintu"           |
| age  = 28                |
+--------------------------+
```

---

### Step 6: Method Invocation

```java
employee.work();
```

The method executes using the object's state.

Conceptually:

```text
employee.work()
      |
      ▼
Employee.work()
      |
      ▼
this.name
```

Inside an instance method, `this` represents the current object.

The `this` keyword is covered in detail in the **`this` and `super`** chapter.

---

# 5. Memory Representation

Consider:

```java
Employee employee = new Employee();
```

A simplified conceptual model is:

```text
Thread Stack
────────────────────────────

employee
   |
   |
   ▼

Heap
────────────────────────────

+---------------------------+
| Employee Object           |
|---------------------------|
| Object metadata           |
| name                      |
| age                       |
+---------------------------+
```

### Important

Do not memorize the oversimplified statement:

> "Objects are always in Heap and references are always on Stack."

The precise answer is:

* Java objects are normally allocated in heap-managed memory.
* Local variables may reside in stack frames conceptually.
* JVM optimizations such as Escape Analysis and Scalar Replacement can change the physical implementation.
* JVM specification does not mandate a specific physical memory layout.

For interviews, distinguish between:

```text
Java/JVM conceptual model
```

and:

```text
Actual JVM implementation
```

---

## Instance Fields

For:

```java
class Employee {

    String name;
    int age;
}
```

each object has its own instance state.

```java
Employee e1 = new Employee();
Employee e2 = new Employee();

e1.name = "Alice";
e2.name = "Bob";
```

Conceptually:

```text
Heap

e1 ───────► Employee Object
            name = "Alice"
            age  = 0


e2 ───────► Employee Object
            name = "Bob"
            age  = 0
```

The fields belong to individual object instances.

---

## Static Fields

Static fields belong to the class rather than each object.

```java
class Employee {

    static String company;
    String name;
}
```

Conceptually:

```text
Class-level state
-----------------
Employee.company


Object 1
--------
name


Object 2
--------
name
```

Static member details belong to the **Static and Class Initialization** chapter.

---

# 6. JVM Internals

This section covers only JVM internals directly relevant to objects.

## Object Header

A JVM object generally contains implementation-specific metadata in addition to its instance fields.

A simplified HotSpot-oriented conceptual representation:

```text
Object
────────────────────
Object Header
────────────────────
Mark Word
Klass Pointer
────────────────────
Instance Fields
────────────────────
Padding / Alignment
────────────────────
```

The exact layout depends on:

* JVM implementation
* JVM version
* Architecture
* Compressed references configuration
* Object fields
* Alignment requirements

Do not treat this diagram as a Java specification.

---

## Mark Word

In HotSpot, the Mark Word stores JVM runtime metadata whose contents depend on object state and JVM configuration.

It can be associated with information such as:

* Object identity hash code
* Locking state
* GC-related information

Locking internals are covered in the **Concurrency** chapter.

---

## Klass Pointer

A HotSpot object contains metadata allowing the JVM to identify its class.

Conceptually:

```text
Object
   |
   +---- Mark Word
   |
   +---- Klass Pointer
   |
   +---- Instance Data
```

This allows the JVM to associate an object with its runtime class metadata.

---

## Object Alignment

Objects may require alignment in memory.

Padding can therefore exist:

```text
+-------------------+
| Object Header     |
+-------------------+
| Instance Fields   |
+-------------------+
| Padding           |
+-------------------+
```

Alignment can affect object size and therefore memory usage.

---

## TLAB

HotSpot commonly uses **Thread Local Allocation Buffers (TLABs)** to make allocation of small objects efficient.

Conceptually:

```text
Heap
──────────────────────────────
Thread A → TLAB A
Thread B → TLAB B
Thread C → TLAB C
──────────────────────────────
```

A thread can often allocate an object from its TLAB without synchronizing with other threads for every allocation.

Detailed allocation and GC behavior belongs to the **JVM Memory and Garbage Collection** chapters.

---

## Escape Analysis

The JVM's JIT compiler can determine whether an object escapes a method or thread.

Example:

```java
static int calculate() {

    Point point = new Point(10, 20);

    return point.x + point.y;
}
```

If the JVM determines that `point` does not escape, JIT optimizations may eliminate the actual object allocation through techniques such as scalar replacement.

Therefore:

```text
Source code
    |
    ▼
new Point(...)
    |
    ▼
JIT analysis
    |
    ▼
Possible allocation elimination
```

This is an optimization detail, not something application code should rely on.

---

# 7. Code Examples

## 7.1 Basic Class and Object

```java
class Employee {

    String name;
    int age;

    void work() {
        System.out.println(name + " is working");
    }
}

public class Main {

    public static void main(String[] args) {

        Employee employee = new Employee();

        employee.name = "Alice";
        employee.age = 30;

        employee.work();
    }
}
```

### Key Point

One class can create many independent objects.

---

## 7.2 Multiple Objects

```java
class Employee {

    String name;
    int age;
}

public class Main {

    public static void main(String[] args) {

        Employee e1 = new Employee();
        Employee e2 = new Employee();

        e1.name = "Alice";
        e2.name = "Bob";

        System.out.println(e1.name);
        System.out.println(e2.name);
    }
}
```

Each object maintains independent instance state.

---

## 7.3 Reference Aliasing

```java
class Employee {

    String name;
}

public class Main {

    public static void main(String[] args) {

        Employee e1 = new Employee();
        Employee e2 = e1;

        e1.name = "Alice";

        System.out.println(e2.name);
    }
}
```

Output:

```text
Alice
```

Why?

```text
e1 ─────┐
        │
        ▼
     Employee
     name=Alice
        ▲
        │
e2 ─────┘
```

There is only **one object** and two references to it.

---

## 7.4 Two Objects

```java
class Employee {

    String name;
}

public class Main {

    public static void main(String[] args) {

        Employee e1 = new Employee();
        Employee e2 = new Employee();

        e1.name = "Alice";
        e2.name = "Bob";

        System.out.println(e1.name);
        System.out.println(e2.name);
    }
}
```

There are two independent objects.

```text
e1 ───► Object 1
        name = Alice

e2 ───► Object 2
        name = Bob
```

---

## 7.5 Null Reference

```java
class Employee {

    void work() {
        System.out.println("Working");
    }
}

public class Main {

    public static void main(String[] args) {

        Employee employee = null;

        employee.work();
    }
}
```

This results in:

```text
NullPointerException
```

The reference does not point to an object.

---

## 7.6 Reassigning a Reference

```java
class Employee {

    String name;
}

public class Main {

    public static void main(String[] args) {

        Employee e1 = new Employee();
        e1.name = "Alice";

        e1 = new Employee();
        e1.name = "Bob";
    }
}
```

Conceptually:

```text
Before reassignment:

e1 ───► Object 1
        name = Alice


After reassignment:

e1 ───► Object 2
        name = Bob
```

If no other reachable reference points to Object 1, it becomes **eligible for garbage collection**.

Eligible does not mean immediately collected.

---

## 7.7 Object as a Method Argument

```java
class Employee {

    String name;
}

public class Main {

    static void updateName(Employee employee) {
        employee.name = "Bob";
    }

    public static void main(String[] args) {

        Employee employee = new Employee();
        employee.name = "Alice";

        updateName(employee);

        System.out.println(employee.name);
    }
}
```

Output:

```text
Bob
```

The method receives a **copy of the reference value**.

Java is always pass-by-value.

The object itself is not copied.

---

## 7.8 Reassigning a Parameter

```java
class Employee {

    String name;
}

public class Main {

    static void change(Employee employee) {

        employee = new Employee();
        employee.name = "Bob";
    }

    public static void main(String[] args) {

        Employee employee = new Employee();
        employee.name = "Alice";

        change(employee);

        System.out.println(employee.name);
    }
}
```

Output:

```text
Alice
```

Why?

```text
Caller reference
      |
      ▼
 Object A


Method parameter
      |
      ▼
copy of reference
      |
      ▼
 Object A
```

Reassigning the parameter does not change the caller's reference.

---

## 7.9 Object Identity

```java
class Employee {
}

public class Main {

    public static void main(String[] args) {

        Employee e1 = new Employee();
        Employee e2 = new Employee();

        System.out.println(e1 == e2);
        System.out.println(e1.equals(e2));
    }
}
```

Output:

```text
false
false
```

With no overridden `equals()`, `Object.equals()` effectively compares object identity.

The distinction between identity and logical equality is covered in the **`equals()` and `hashCode()`** chapter.

---

## 7.10 Object Without a Persistent Reference

```java
class Employee {

    void work() {
        System.out.println("Working");
    }
}

public class Main {

    public static void main(String[] args) {

        new Employee().work();
    }
}
```

The object is created and used immediately.

If no reachable reference remains afterward, it may eventually become eligible for GC.

---

# 8. Interview Questions

## Basic

### ⭐⭐⭐ What is a class?

A class is a user-defined reference type that defines the structure and behavior of objects.

---

### ⭐⭐⭐ What is an object?

An object is a runtime instance of a class with identity and instance state.

---

### ⭐⭐⭐ Difference between class and object?

```text
Class  → Definition / Type
Object → Runtime Instance
```

---

### ⭐⭐⭐ How do you create an object?

Commonly:

```java
Employee employee = new Employee();
```

Objects can also be produced through mechanisms such as reflection, cloning, and deserialization.

---

### ⭐⭐⭐ What is a reference variable?

A reference variable stores a reference to an object.

```java
Employee employee = new Employee();
```

`employee` is not the object itself.

---

### ⭐⭐⭐ How many objects can be created from one class?

Any number, subject to available resources and runtime constraints.

---

## Intermediate

### ⭐⭐⭐ What happens when `new Employee()` executes?

At a high level:

1. The JVM ensures the class is available.
2. Memory is obtained for the object.
3. Object state is initialized.
4. The constructor executes.
5. A reference to the resulting object is produced.

The exact allocation mechanism is JVM implementation dependent.

---

### ⭐⭐⭐ Where are objects stored?

Conceptually, objects are allocated in heap-managed memory.

However, modern JVM JIT optimizations can eliminate or transform allocations in some cases.

---

### ⭐⭐⭐ Where is the reference stored?

For a local variable, the reference is conceptually part of the current thread's stack frame.

However, avoid claiming that every reference in Java is physically stored on the stack. JVM implementation details and optimizations matter.

---

### ⭐⭐⭐ What is the difference between object and reference?

```text
Reference
    ↓
identifies/points to an object

Object
    ↓
runtime entity containing state
```

---

### ⭐⭐⭐ Can multiple references point to the same object?

Yes.

```java
Employee e1 = new Employee();
Employee e2 = e1;
```

Both references point to the same object.

---

### ⭐⭐⭐ Can an object have multiple references?

Yes.

This is called aliasing.

---

## Advanced

### ⭐⭐⭐ Explain object creation at JVM level.

A high-level flow is:

```text
Java Source
    ↓
Bytecode
    ↓
Class Loading
    ↓
Object allocation
    ↓
Default initialization
    ↓
Instance initialization
    ↓
Constructor
    ↓
Reference returned
```

The exact memory allocation mechanism depends on JVM implementation and runtime optimizations.

---

### ⭐⭐⭐ Does `new` always allocate an object on the heap?

Do not give an unconditional answer.

Conceptually, Java objects are heap-managed, but JIT optimizations such as Escape Analysis and Scalar Replacement can eliminate an allocation when the object does not need to exist as an independently observable heap object.

---

### ⭐⭐⭐ Is Java pass-by-reference?

No.

Java is **always pass-by-value**.

For objects, the value being passed is a copy of the reference.

```text
Caller reference
      |
      | copy value
      ▼
Method parameter
```

Both can refer to the same object, but the references themselves are passed by value.

---

### ⭐⭐⭐ Why can a method modify an object but not replace the caller's reference?

Because the method receives a copy of the reference.

```java
static void update(Employee employee) {
    employee.name = "Bob";
}
```

Both references can point to the same object.

But:

```java
static void update(Employee employee) {
    employee = new Employee();
}
```

only changes the local parameter.

---

### ⭐⭐⭐ What happens when an object becomes unreachable?

It becomes **eligible for garbage collection**.

The JVM decides when and how GC actually occurs.

Do not say:

> "The object is immediately deleted."

---

### ⭐⭐⭐ Can a class exist without creating an object?

Yes.

For example:

```java
class Utility {

    static void print() {
        System.out.println("Hello");
    }
}
```

The class can be loaded and its static members used without creating an instance.

---

### ⭐⭐⭐ Can you create an object without `new`?

Yes.

Examples include:

* Reflection
* Cloning
* Deserialization
* Factory methods that internally create objects

However, some of these mechanisms may still use `new` internally or have different construction semantics.

---

## Scenario-Based Questions

### ⭐⭐⭐ How many objects are created?

```java
Employee e1 = new Employee();
Employee e2 = e1;
Employee e3 = new Employee();
```

Answer:

```text
2 objects
3 references
```

---

### ⭐⭐⭐ What happens here?

```java
Employee e1 = new Employee();
Employee e2 = e1;

e1 = null;
```

`e2` still references the object.

Therefore the object is not eligible for GC merely because `e1` became `null`.

---

### ⭐⭐⭐ What happens here?

```java
Employee e1 = new Employee();
Employee e2 = e1;

e1 = null;
e2 = null;
```

If there are no other reachable references, the object becomes eligible for GC.

---

### ⭐⭐⭐ What happens here?

```java
Employee e1 = new Employee();
Employee e2 = new Employee();

System.out.println(e1 == e2);
```

Output:

```text
false
```

They are two different objects.

---

## Tricky Questions

### ⭐⭐⭐ Is a reference an object?

No.

A reference is a value used to identify/access an object.

---

### ⭐⭐⭐ Does `null` represent an object?

No.

`null` represents the absence of an object reference.

---

### ⭐⭐⭐ Does creating a reference create an object?

No.

```java
Employee employee;
```

This declares a reference variable.

No `Employee` object has been created by this statement.

---

### ⭐⭐⭐ Does assigning one reference to another create an object?

No.

```java
Employee e2 = e1;
```

This copies the reference value.

---

### ⭐⭐⭐ Can one object belong to multiple classes?

An object has one runtime class, but through inheritance/interface polymorphism it can be referenced using multiple compatible types.

Example:

```java
Object object = new Employee();
Employee employee = (Employee) object;
```

The runtime object is still an `Employee`.

Inheritance and polymorphism are covered separately.

---

### ⭐⭐⭐ Is a class itself an object?

In Java's runtime model, class metadata is represented by `java.lang.Class` objects.

For example:

```java
Class<?> type = Employee.class;
```

However, this should not be confused with an ordinary `Employee` instance.

---

# 9. Common Mistakes

## Mistake 1: Saying "Reference = Object"

Incorrect:

```text
employee is the object
```

More precise:

```text
employee is a reference variable
employee → Employee object
```

---

## Mistake 2: Saying "All references are stored on Stack"

This is an oversimplification.

For interview purposes:

* Local variables are conceptually associated with stack frames.
* Fields are part of objects or class-level state.
* JVM implementation and JIT optimizations can change physical representation.

---

## Mistake 3: Saying "new always means heap allocation"

This ignores JIT optimizations such as:

* Escape Analysis
* Scalar Replacement
* Allocation Elimination

---

## Mistake 4: Saying "Java passes objects by reference"

Incorrect.

Java passes values.

For an object:

```text
value = reference value
```

A copy of that reference is passed.

---

## Mistake 5: Assuming `null` means object deletion

```java
employee = null;
```

does not immediately destroy the object.

It only removes that reference's association with the object.

---

## Mistake 6: Assuming unreachable means immediately collected

GC is not guaranteed to run immediately after an object becomes unreachable.

---

## Mistake 7: Confusing identity with equality

```java
e1 == e2
```

checks reference identity for objects.

```java
e1.equals(e2)
```

checks logical equality according to the implementation of `equals()`.

---

## Mistake 8: Treating JVM implementation details as Java language rules

Examples:

```text
Object header layout
Klass pointer
TLAB
Compressed OOPs
Exact heap layout
```

These are JVM implementation details, not guarantees of the Java Language Specification.

---

# 10. Best Practices

## 10.1 Keep State Encapsulated

Prefer:

```java
class BankAccount {

    private double balance;

    public void deposit(double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        balance += amount;
    }

    public double getBalance() {
        return balance;
    }
}
```

over exposing mutable state directly.

Encapsulation details belong to the **Encapsulation** chapter.

---

## 10.2 Give Classes a Clear Responsibility

Prefer:

```text
PaymentService
OrderRepository
UserService
TransactionValidator
```

over a single class responsible for everything.

This is closely related to the Single Responsibility Principle.

---

## 10.3 Avoid Unnecessary Object Creation

In high-throughput systems, excessive allocations can increase:

* Allocation rate
* GC pressure
* Memory usage
* CPU consumption

But do not prematurely optimize object creation.

Measure first.

---

## 10.4 Prefer Immutability Where Appropriate

Immutable objects are easier to:

* Reason about
* Share
* Cache
* Use safely across threads

Immutable classes are covered separately.

---

## 10.5 Avoid `null` When a Better Model Exists

Depending on the API design, consider:

```java
Optional<T>
```

or explicit domain states.

Do not use `Optional` indiscriminately for every field or parameter.

---

# 11. SDE-2 / SDE-3 Discussion

At SDE-2/SDE-3 level, interviewers generally expect more than:

> "A class is a blueprint and an object is an instance."

You should be able to discuss the following.

---

## Object Allocation Cost

Object creation is generally fast in modern JVMs, but allocation rate matters at scale.

For example:

```text
1,000 objects/request
×
100,000 requests/sec
=
100M allocations/sec
```

Even if each allocation is cheap, the resulting allocation rate can create significant GC pressure.

---

## Object Lifetime

Objects with different lifetimes affect GC differently.

```text
Short-lived objects
        ↓
Young Generation

Long-lived objects
        ↓
Potential promotion
```

GC details belong to the Garbage Collection chapter.

---

## Object Graphs

Real backend systems contain object graphs.

```text
Order
 |
 +---- Customer
 |
 +---- Payment
 |
 +---- Address
 |
 +---- Items
       |
       +---- Product
```

Large object graphs can increase:

* Memory footprint
* Traversal cost
* Serialization cost
* GC scanning cost

---

## Memory Footprint

A large number of small objects can have significant overhead because an object may contain:

```text
Object Header
+
Fields
+
Alignment Padding
```

Therefore, data representation matters in memory-sensitive systems.

---

## Object Allocation and Throughput

For high-throughput services:

```text
Request
   ↓
Business Logic
   ↓
Temporary Objects
   ↓
Allocation Rate
   ↓
GC Pressure
   ↓
Potential Latency
```

Excessive allocation can contribute to latency spikes.

However, object pooling is **not automatically a solution**. Modern JVM allocation is highly optimized, and pooling can introduce complexity, contention, stale state, and memory retention.

---

## Production Example

Consider a payment service processing millions of transactions.

A transaction may involve:

```text
Transaction
    |
    +-- Customer
    +-- PaymentRequest
    +-- PaymentResponse
    +-- ValidationResult
    +-- Event
    +-- Metadata
```

If every request creates many temporary objects, the service's allocation rate can become an important performance metric.

At SDE-2/SDE-3 level, you should investigate:

* Allocation rate
* Heap usage
* GC pause behavior
* Object lifetime
* Allocation hot spots
* Request throughput
* Latency percentiles

before deciding whether optimization is necessary.

---

# 12. Related Topics

Study these next:

```text
Classes & Objects
       |
       +---- Constructors
       |
       +---- this / super
       |
       +---- Encapsulation
       |
       +---- Inheritance
       |
       +---- Polymorphism
       |
       +---- Abstraction
       |
       +---- Object class
       |
       +---- equals / hashCode
       |
       +---- Immutability
       |
       +---- JVM Memory
       |
       +---- Garbage Collection
```

Recommended order:

1. Constructors
2. `this` and `super`
3. Encapsulation
4. Inheritance
5. Polymorphism
6. Abstraction
7. `Object` class
8. `equals()` / `hashCode()`
9. Immutability
10. JVM Memory
11. Garbage Collection

---

# 13. Summary

* A **class** defines a reference type.
* An **object** is a runtime instance of a class.
* A **reference variable** refers to an object.
* Multiple references can point to the same object.
* Assigning one reference to another does not create a new object.
* `new` commonly creates objects, but object creation can also happen through other mechanisms.
* Instance fields belong to individual objects.
* Static fields belong to the class.
* Java is always **pass-by-value**.
* For objects, the passed value is a copy of the reference.
* `null` means the reference does not refer to an object.
* An unreachable object becomes eligible for GC.
* GC does not necessarily happen immediately.
* Object memory layout is JVM implementation dependent.
* HotSpot objects generally contain metadata plus instance data and alignment.
* TLABs can make object allocation efficient.
* Escape Analysis can allow the JIT to eliminate some allocations.
* Excessive allocation can increase GC pressure.
* Do not confuse Java language guarantees with JVM implementation details.

---

# 14. Quick Revision

* **Class** → Reference type definition.
* **Object** → Runtime instance.
* **Reference** → Value used to refer to an object.
* `new` → Common object creation mechanism.
* `Employee e;` → Reference declaration only.
* `new Employee()` → Object creation expression.
* `Employee e = new Employee();` → Reference + object.
* Multiple references → Can point to same object.
* Multiple `new` → Creates separate objects.
* `e1 = e2` → Copies reference value.
* `e = null` → Removes that reference's association.
* Unreachable object → Eligible for GC.
* Eligible for GC ≠ immediately collected.
* Java → Pass-by-value.
* Object argument → Copy of reference passed.
* `==` → Reference identity for objects.
* `equals()` → Logical equality according to implementation.
* Instance fields → Per-object state.
* Static fields → Class-level state.
* Objects → Conceptually heap-managed.
* Local references → Conceptually associated with stack frames.
* Physical JVM layout → Implementation dependent.
* Object header → JVM implementation detail.
* Mark Word → HotSpot object metadata.
* Klass Pointer → Runtime class metadata association.
* Alignment → May introduce padding.
* TLAB → Thread-local allocation area for efficient allocation.
* Escape Analysis → JIT optimization.
* Scalar Replacement → May eliminate object allocation.
* High allocation rate → Potential GC pressure.
* Object pooling → Not automatically beneficial.
* Production focus → Allocation rate, memory footprint, GC, latency, throughput.
* SDE-2/SDE-3 → Explain **what + why + how + JVM impact + production trade-offs**.

---

# Self-Assessment

* [ ] I can clearly differentiate a class, object, and reference.
* [ ] I can explain what happens during `new Employee()`.
* [ ] I can explain object creation at a high level inside the JVM.
* [ ] I understand reference aliasing.
* [ ] I understand Java's pass-by-value behavior for objects.
* [ ] I can explain when an object becomes eligible for GC.
* [ ] I understand why `null` does not mean object deletion.
* [ ] I understand identity vs logical equality.
* [ ] I understand the conceptual object memory layout.
* [ ] I know which JVM details are implementation dependent.
* [ ] I can discuss allocation rate and GC pressure at SDE-2 level.
* [ ] I can answer common Classes and Objects follow-up questions without notes.
* [ ] I can explain the topic using both code and memory diagrams.

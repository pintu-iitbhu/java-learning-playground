# Chapter 2 - Class

> "A class is much more than a blueprint. It is a user-defined type that describes the structure and behavior of objects. At runtime, the JVM loads class metadata, allocates memory for static members, and uses the class definition to create objects."

---

# Learning Objectives

After completing this chapter, you should be able to answer:

✔ What is a class?

✔ Why do we need classes?

✔ What actually happens when a class is compiled?

✔ Where is a class stored in JVM?

✔ How does JVM load a class?

✔ Can a class exist without objects?

✔ Can objects exist without classes?

✔ Difference between a class and an object.

✔ Why interviewers ask about classes so frequently?

---

# 2.1 What is a Class?

## Definition

A **Class** is a user-defined blueprint or template that defines the **state** (data) and **behavior** (methods) of objects.

In Java, a class is also a **user-defined data type**.

A class itself does not occupy heap memory for object data. Instead, it defines **how objects should look and behave**.

---

## Official Definition

> A class is a user-defined reference type that encapsulates data members and member functions into a single logical unit.

---

## Simple Definition

Think of a class as an architectural blueprint.

A blueprint describes:

- Number of rooms
- Doors
- Windows
- Kitchen

But no actual house exists yet.

Similarly,

A Java class describes

- Variables
- Methods
- Constructors

but no object exists until one is created.

---

# Real World Analogy

Blueprint

↓

House

One blueprint

↓

Thousands of houses

Similarly

Student Class

↓

Student Object

Student Object

Student Object

Student Object

One class can create millions of objects.

---

# Example

```java
class Student {

    String name;
    int age;

    void study() {
        System.out.println(name + " is studying.");
    }
}
```

This class defines

State

- name
- age

Behavior

- study()

No memory for `Student` objects has been allocated yet.

---

# Important Point

Declaring a class **does not create an object**.

Many beginners think

```java
class Student {

}
```

creates a Student.

It does not.

The class merely tells JVM

"If someone wants a Student object, here is its structure."

---

# Why Do We Need Classes?

Imagine writing software without classes.

Suppose you need to store

Student Name

Student Age

Student Roll Number

Student Department

Without classes

```java
String student1Name;
int student1Age;

String student2Name;
int student2Age;

String student3Name;
int student3Age;
```

Now imagine

100,000 students.

You'll end up with thousands of variables.

Maintenance becomes impossible.

Instead

```java
class Student {

    String name;
    int age;
    int rollNumber;
}
```

Now

```java
Student s1 = new Student();
Student s2 = new Student();
Student s3 = new Student();
```

The class gives us a reusable template.

---

# Benefits of Classes

## 1. Reusability

Write once.

Create millions of objects.

---

## 2. Maintainability

Changes happen only once.

If you add

```java
String email;
```

every Student object automatically gets it.

---

## 3. Encapsulation

Data and behavior stay together.

Student

├── name

├── age

├── study()

├── attendClass()

Everything related to Student remains inside Student.

---

## 4. Scalability

Large applications contain thousands of classes.

Examples

Amazon, Customer, Order, Product, Cart, Payment, Shipment, Invoice

Every feature becomes easier to manage.

---

# Class is a User-Defined Data Type

People often think only these are data types.

```java
int
double
boolean
char
```

Wrong.

A class is also a data type.

Example

```java
Student student;
```

Here

Student is a type.

Just like

```java
int age;
```

age stores an int.

Similarly

```java
Student student;
```

stores a reference to a Student object.

---

# Class vs Primitive Type

Primitive

```java
int age;
```

Stores actual value.

Reference

```java
Student s;
```

Stores an address (reference).

This distinction is fundamental to understanding Java memory management.

---

# Internal Structure of a Class

A class can contain

```text
Class

├── Fields (Variables)

├── Constructors

├── Methods

├── Static Members

├── Nested Classes

├── Initialization Blocks

└── Constants
```

Example

```java
class Student {

    static String college;

    String name;

    int age;

    Student() {

    }

    void study() {

    }

    static void printCollege() {

    }

}
```

---

# Components of a Class

## Instance Variables

Belong to objects.

Every object gets its own copy.

Example

```java
class Student {

    String name;

}
```

Every student has a different name.

---

## Static Variables

Belong to the class.

Only one copy exists.

```java
static String college;
```

Every student shares the same college.

---

## Constructors

Responsible for initializing objects.

```java
Student() {

}
```

---

## Methods

Represent behavior.

```java
void study() {

}
```

---

# Class Memory Representation

Before object creation

```text
Student.class

+----------------------+
| Metadata             |
|----------------------|
| Fields               |
| Methods              |
| Constructors         |
| Static Variables     |
+----------------------+
```

No Student object exists yet.

Only metadata exists.

---

# Where Does the Class Live?

This is a favorite SDE-2 interview question.

After class loading

The JVM stores class metadata inside **Metaspace** (Java 8+) or **Permanent Generation (PermGen)** in older JVMs.

Stored information includes:

- Class name
- Field definitions
- Method signatures
- Bytecode
- Constant pool
- Static field metadata

Objects themselves are **not** stored here.

Objects are allocated on the **Heap**.

---

# Can a Class Exist Without Objects?

Yes.

Example

```java
class Student {

}
```

No object has been created.

The class exists.

---

# Can an Object Exist Without a Class?

In Java

No.

Every object must be an instance of some class.

Even arrays are objects created from JVM-generated array classes.

---

# Common Interview Questions

### Q1. Is a class an object?

Answer:

No.

A class is a template.

Objects are created from it.

---

### Q2. Is a class stored in Heap?

No.

Metadata resides in Metaspace.

Objects reside in Heap.

---

### Q3. Does declaring a class allocate Heap memory?

No.

Heap memory is allocated only when an object is created using `new`.

---

### Q4. Can one class create multiple objects?

Yes.

One class can create any number of objects, limited only by available memory.

---

### Q5. Is a class a data type?

Yes.

It is a user-defined reference data type.

---

# Common Mistakes

❌ Thinking a class creates an object automatically.

❌ Believing a class is stored on the Heap.

❌ Confusing a reference variable with an object.

❌ Assuming static variables belong to each object.

❌ Believing methods consume memory for each object.

---

# SDE-2 Discussion Points

At the SDE-2 level, interviewers often move beyond definitions and ask about runtime behavior.

Typical questions include:

- How does the JVM load a class?
- What information is stored in the `.class` file?
- How does the Class Loader work?
- What is Metaspace?
- Where are static variables stored?
- What happens if the same class is loaded by two different class loaders?
- What is the relationship between `Class<?>` objects and user-defined classes?
- How does reflection use class metadata?

Being able to answer these questions demonstrates a strong understanding of Java internals.

---

# Summary

- A class is a user-defined reference type.
- It defines the state and behavior of objects.
- Declaring a class does not create objects.
- Objects are created using the `new` operator.
- Class metadata is loaded into Metaspace.
- Objects are allocated on the Heap.
- A class promotes reusability, maintainability, encapsulation, and scalability.
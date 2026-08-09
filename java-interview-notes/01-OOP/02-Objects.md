# Chapter 3 – Object

> "An object is not just an instance of a class. It is a runtime entity occupying memory on the heap, containing state, behavior metadata references, and identity managed by the JVM."

---

# Learning Objectives

After completing this chapter, you should be able to answer:

✔ What is an object?

✔ Why do we need objects?

✔ What does an object contain?

✔ How is an object stored in memory?

✔ What happens when an object is created?

✔ What is object identity?

✔ What is object state?

✔ What is object behavior?

✔ How does JVM represent an object?

✔ Why interviewers love asking about objects?

---

# 3.1 What is an Object?

## Definition

An **Object** is a runtime instance of a class.

It occupies memory, stores data, and provides behavior defined by its class.

A class is only a blueprint.

An object is the actual implementation of that blueprint.

---

## Official Definition

> An object is an instance of a class that contains state, behavior, and identity.

---

## Simple Definition

Think about a blueprint of a house.

Blueprint

↓

House

The blueprint cannot be lived in.

The house can.

Similarly,

Student Class

↓

Student Object

The class defines.

The object exists.

---

# Example

```java
class Student {

    String name;

    int age;

}
```

Creating an object

```java
Student s = new Student();
```

Now the JVM allocates memory for

name

age

Object Header

Identity

Default values

---

# Important Point

Objects are created **only at runtime**.

Classes exist after compilation.

Objects exist only while the program executes.

---

# Why Do We Need Objects?

Imagine we only had classes.

```java
class Student {

    String name;

}
```

Where would we store

Rahul

Amit

Neha

Priya

Each student has different data.

Objects solve this problem.

```java
Student s1 = new Student();
Student s2 = new Student();
Student s3 = new Student();
```

Every object gets its own data.

---

# One Class

```
Student
```

↓

Creates

```
Student Object

Student Object

Student Object

Student Object
```

Same blueprint.

Different data.

---

# Characteristics of an Object

Every object has three characteristics.

---

## 1. Identity

Every object has a unique identity.

Example

```java
Student s1 = new Student();

Student s2 = new Student();
```

Although both are Student objects, they are different objects.

```
s1 != s2
```

Internally JVM assigns every object its own identity.

---

## 2. State

State means

"What data does this object currently hold?"

Example

```java
Student s = new Student();

s.name = "Rahul";

s.age = 22;
```

State

```
name = Rahul

age = 22
```

If values change

state changes.

---

## 3. Behavior

Behavior means

"What operations can this object perform?"

Example

```java
class Student {

    void study() {

    }

    void sleep() {

    }

}
```

Behavior

study()

sleep()

---

# Real World Example

Object

Car

Identity

Registration Number

State

Color

Speed

Fuel

Behavior

Start()

Stop()

Accelerate()

Brake()

Exactly the same concept applies in Java.

---

# Object Creation

```java
Student s = new Student();
```

Looks simple.

Internally many things happen.

```
Load Class

↓

Check Constructor

↓

Allocate Heap Memory

↓

Initialize Variables

↓

Execute Constructor

↓

Return Reference

↓

Store Reference

Done
```

We'll study every step in detail later.

---

# Object Memory Representation

Suppose

```java
class Student {

    String name;

    int age;

}
```

```
Heap

+----------------------+
| Object Header        |
|----------------------|
| name = null          |
| age = 0              |
+----------------------+
```

Reference

```
Stack

s

↓

Heap Object
```

---

# Object Header

Every Java object begins with an Object Header.

Interview favorite.

Contains

- Mark Word
- Class Pointer
- Lock Information
- Hash Code
- GC Information

We'll study Object Header deeply in JVM chapter.

---

# Object Identity

Question

How does JVM know

this Student

and

that Student

are different?

Answer

Every object has a unique identity.

This identity is represented internally.

Methods like

```java
hashCode()
```

are related to object identity.

---

# Object State

Example

```java
Student s = new Student();

s.name = "Rahul";

s.age = 22;
```

Current State

```
name = Rahul

age = 22
```

After

```java
s.age = 23;
```

State changes.

Objects are mutable unless designed otherwise.

---

# Object Behavior

Methods define behavior.

Example

```java
class Student {

    void study() {

        System.out.println("Studying");

    }

}
```

Calling

```java
s.study();
```

changes behavior.

---

# One Class

```
Student
```

↓

Many Objects

```
Heap

+-----------+

Student 1

+-----------+

Student 2

+-----------+

Student 3

+-----------+

Student 4

+-----------+
```

Every object has separate memory.

---

# Reference vs Object

Interview favorite.

```
Student s = new Student();
```

People think

s

is the object.

Wrong.

s

is only a reference.

The object lives in Heap.

Reference lives in Stack.

Diagram

```
Stack

s

↓

Heap

Student Object
```

---

# Can Two References Point to Same Object?

Yes.

```java
Student s1 = new Student();

Student s2 = s1;
```

Diagram

```
Stack

s1

↓

Student Object

↑

s2
```

One object.

Two references.

---

# What Happens if

```java
s1 = null;
```

Object still exists.

Because

s2

still points to it.

---

# What Happens if

```java
s2 = null;
```

Now

No references.

Object becomes

Garbage Collection Eligible.

Not immediately deleted.

Only eligible.

---

# Common Interview Questions

Q1.

Can an object exist without a class?

No.

Every object belongs to some class.

---

Q2.

Can one object belong to two classes?

No.

One object has exactly one runtime class.

---

Q3.

Can multiple references point to one object?

Yes.

---

Q4.

Can one reference point to multiple objects simultaneously?

No.

A reference variable stores only one reference at a time.

---

Q5.

Does

```java
new Student();
```

without assignment create an object?

Yes.

Example

```java
new Student();
```

Object is created.

Immediately becomes eligible for GC because no reference points to it.

---

Q6.

Where are objects stored?

Heap.

---

Q7.

Where are references stored?

Local references → Stack.

Instance references → Inside Heap as fields of another object.

Static references → Class metadata (associated with the class).

---

# Common Mistakes

❌ Thinking reference variables are objects.

❌ Thinking objects live on Stack.

❌ Believing objects are deleted immediately after becoming unreachable.

❌ Assuming two references mean two objects.

❌ Thinking classes contain object data.

---

# SDE-2 Discussion Points

Interviewers may ask beyond definitions:

- Why are objects allocated on the Heap?
- Why are local primitives typically on the Stack?
- How does the JVM locate an object's class at runtime?
- What information is stored in the object header?
- What is object alignment and why does it matter?
- Why is the `new` operator relatively inexpensive in modern JVMs?
- How does escape analysis affect object allocation?
- What happens to objects during Young GC and Full GC?
- Why are immutable objects beneficial in concurrent systems?

Being able to connect object creation with JVM memory management and performance demonstrates a deeper understanding expected at the SDE-2 level.

---

# Summary

- An object is a runtime instance of a class.
- Every object has identity, state, and behavior.
- Objects are allocated on the Heap.
- References point to objects; they are not the objects themselves.
- Multiple references can point to one object.
- An object becomes eligible for garbage collection only when no live references remain.
- Every Java object starts with an object header managed by the JVM.
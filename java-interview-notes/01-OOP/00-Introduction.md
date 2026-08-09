# Chapter 1 - Introduction

> "Before learning Classes and Objects, we first need to understand why Object-Oriented Programming (OOP) exists. A class is not just a Java keyword—it is a solution to real-world software engineering problems."

---

# 1.1 Why Should You Learn Classes and Objects?

Classes and Objects are the foundation of Java.

Almost every feature in Java is built around these two concepts.

If you understand them deeply, the following topics become much easier:

- Constructors
- Inheritance
- Polymorphism
- Abstraction
- Encapsulation
- Interfaces
- Design Patterns
- Spring Framework
- Hibernate
- Collections
- Concurrency
- JVM Internals

Without understanding Classes and Objects, learning advanced Java is like trying to build the second floor of a house without constructing the ground floor.

---

# Learning Objective

After completing this chapter, you should be able to answer:

✔ What is a Class?

✔ What is an Object?

✔ Why do we need them?

✔ How are objects created?

✔ What happens inside JVM?

✔ How is memory allocated?

✔ What interviewers actually ask?

---

# 1.2 Before OOP: How Software Was Written

Before Object-Oriented Programming became popular, most software was written using Procedural Programming.

The main focus was writing functions.

Example:

Start Car

↓

Accelerate

↓

Brake

↓

Stop

Every function was independent.

The data and functions were usually separated.

As applications grew larger, managing code became difficult.

Problems started appearing.

---

# Problems with Procedural Programming

Imagine writing software for a hospital.

Initially, there are only two patients.

Everything works.

Now imagine:

• 5 lakh patients

• 2 crore medical records

• 10,000 doctors

• Multiple hospitals

Now the software becomes difficult to manage because:

- Data is shared everywhere.
- One function accidentally changes another function's data.
- Code duplication increases.
- Maintenance becomes difficult.
- Bugs become harder to find.
- Adding new features becomes risky.

Large companies like Amazon, Google, Microsoft, Uber, and Netflix build systems containing millions of lines of code.

Managing such software procedurally is extremely difficult.

This problem led to the evolution of Object-Oriented Programming.

---

# 1.3 Why OOP Was Introduced

Object-Oriented Programming groups:

Data

+

Behaviour

into one logical unit.

That logical unit is called an Object.

Instead of thinking about functions, we think about real-world entities.

Example:

Bank Account

Instead of:

deposit()

withdraw()

balance

being scattered across the application, they become part of one object.

BankAccount

├── accountNumber

├── balance

├── deposit()

├── withdraw()

└── transfer()

Everything related to the Bank Account stays together.

This improves:

- Readability
- Reusability
- Maintainability
- Scalability
- Security

---

# 1.4 Real-World Analogy

Imagine a blueprint of a house.

The blueprint contains:

- Number of rooms
- Kitchen
- Bathroom
- Dimensions

But nobody can live inside a blueprint.

Actual houses are built from the blueprint.

Blueprint = Class

Actual House = Object

Similarly,

Class

↓

Object

A single blueprint can create thousands of houses.

Likewise,

one Java class can create millions of objects.

---

# Another Example

Vehicle (Blueprint)

↓

Car, Bike, Bus, Truck

Each individual car you see on the road is an object.

Every car has:

State

- Color
- Speed
- Fuel

Behaviour

- Start
- Stop
- Accelerate
- Brake

The Class defines these characteristics.

The Object actually stores the values.

---

# 1.5 Object-Oriented Thinking

Instead of asking:

"What functions should I write?"

An OOP developer asks:

"What objects exist in my system?"

Example:

E-Commerce

Objects:

Customer, Product, Order, Cart, Payment, Invoice, Shipment

Every object owns:

State

Behaviour

Identity

This thinking naturally leads to cleaner software.

---

# 1.6 Everything in Java is (Almost) an Object

Java is called an Object-Oriented language because almost everything is represented using objects.

Examples:

String, Scanner, Integer, Thread, ArrayList, HashMap, File, Socket, Exception, Date

Even the GUI components in desktop applications are objects.

However, Java also has primitive data types:

int, long, double, boolean, char

These are not objects.

Their wrapper classes are objects:

Integer, Long, Double, Boolean, Character

---

# 1.7 Roadmap for This Chapter

In the upcoming sections we will learn:

1. Class
2. Object
3. Object Creation
4. Constructors
5. References
6. Memory
7. JVM Internals
8. Garbage Collection
9. Object Lifecycle
10. Interview Questions

By the end of this chapter, you will not only know how to create an object but also understand what happens internally from source code to JVM memory allocation.

---

# Key Takeaways

✔ Classes are blueprints.

✔ Objects are real instances.

✔ OOP groups data and behaviour together.

✔ OOP solves scalability and maintainability problems.

✔ Java is designed around objects.

✔ Understanding Classes and Objects is the foundation for mastering Java.

---

# What's Next?

In Chapter 2, we will study the Class in depth, including:

- Internal structure of a class
- Memory representation
- JVM loading process
- Access modifiers
- Instance vs Static members
- Interview questions
- JVM internals
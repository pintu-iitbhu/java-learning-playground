# Part 2 - Types of Inheritance

Inheritance allows classes to be organized into different relationships. Java supports some inheritance types directly, while others are intentionally restricted to avoid ambiguity and complexity.

---

# 9. Single Inheritance

## Definition

Single inheritance means **one child class inherits from exactly one parent class**.

```
Parent
   │
   ▼
 Child
```

Java fully supports single inheritance.

---

## Example

```java
class Animal {

    void eat() {
        System.out.println("Animal is eating");
    }
}

class Dog extends Animal {

    void bark() {
        System.out.println("Dog is barking");
    }
}

public class Main {

    public static void main(String[] args) {

        Dog dog = new Dog();

        dog.eat();
        dog.bark();
    }
}
```

Output

```
Animal is eating
Dog is barking
```

---

## Memory Representation

```
Heap

+--------------------------------+
Dog Object

Animal Fields

Dog Fields
+--------------------------------+
```

There is only **one object**.

The child object contains the parent portion.

---

## Constructor Execution

```java
class Animal {

    Animal() {
        System.out.println("Animal Constructor");
    }
}

class Dog extends Animal {

    Dog() {
        System.out.println("Dog Constructor");
    }
}
```

Output

```
Animal Constructor
Dog Constructor
```

Parent constructor always executes first.

---

## Advantages

- Easy to understand
- Promotes code reuse
- Less duplication
- Supports runtime polymorphism

---

## Real World Examples

```
Vehicle
    │
    ▼
 Car
```

```
Person
    │
    ▼
 Student
```

```
Employee
    │
    ▼
 Developer
```

---

# 10. Multilevel Inheritance

## Definition

A class inherits from another child class, creating a chain.

```
GrandParent
      │
      ▼
 Parent
      │
      ▼
 Child
```

---

## Example

```java
class Animal {

    void eat() {
        System.out.println("Eating");
    }
}

class Dog extends Animal {

    void bark() {
        System.out.println("Barking");
    }
}

class Puppy extends Dog {

    void weep() {
        System.out.println("Weeping");
    }
}
```

Usage

```java
Puppy puppy = new Puppy();

puppy.eat();
puppy.bark();
puppy.weep();
```

Output

```
Eating
Barking
Weeping
```

---

## Constructor Execution

```java
class Animal {

    Animal() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    Dog() {
        System.out.println("Dog");
    }
}

class Puppy extends Dog {

    Puppy() {
        System.out.println("Puppy");
    }
}
```

Output

```
Animal
Dog
Puppy
```

---

## JVM View

```
Object

↓

Animal

↓

Dog

↓

Puppy
```

The JVM walks the inheritance chain during

- Method lookup
- Constructor execution
- Field layout

---

## Advantages

- Gradual specialization
- Maximum code reuse
- Clear hierarchy

---

## Drawbacks

Very deep inheritance trees become difficult to maintain.

Example

```
Object

↓

Animal

↓

Dog

↓

GermanShepherd

↓

PoliceDog

↓

SpecialForcesDog
```

Prefer shallow hierarchies.

---

# 11. Hierarchical Inheritance

## Definition

Multiple child classes inherit from the same parent.

```
          Animal
        /    |    \
      Dog   Cat   Horse
```

---

## Example

```java
class Animal {

    void eat() {
        System.out.println("Eating");
    }
}

class Dog extends Animal {

    void bark() {}
}

class Cat extends Animal {

    void meow() {}
}

class Horse extends Animal {

    void run() {}
}
```

---

## Usage

```java
Dog dog = new Dog();
Cat cat = new Cat();

dog.eat();
cat.eat();
```

Both inherit `eat()`.

---

## Advantages

- Maximum reuse
- Easy maintenance
- Clean hierarchy

---

## Real World Example

```
Employee

↓

Developer

↓

Tester

↓

Manager

↓

HR
```

---

## Memory

Each child object contains

```
Parent Fields

+

Own Fields
```

There is **no sharing between child objects**.

Each object contains its own copy of inherited instance fields.

---

# 12. Multiple Inheritance

## Definition

One child inherits from multiple parent classes.

```
Parent A

      \

       Child

      /

Parent B
```

---

## Example (Not Allowed)

```java
class A {

}

class B {

}

class C extends A, B {

}
```

Compilation Error

```
Java does not support multiple inheritance using classes.
```

---

## Why?

Because of ambiguity.

Suppose

```java
class A {

    void print() {
        System.out.println("A");
    }
}

class B {

    void print() {
        System.out.println("B");
    }
}
```

Now

```java
class C extends A, B {

}
```

Question

```
C.print()
```

Which method should execute?

```
A.print()

OR

B.print()
```

Compiler cannot decide.

This ambiguity is called the **Diamond Problem**.

---

## Another Example

```java
class Camera {

    void capture() {}
}

class Phone {

    void capture() {}
}

class SmartPhone extends Camera, Phone {

}
```

Which `capture()` should be inherited?

Impossible to decide automatically.

---

## Why C++ Allows It

C++ supports multiple inheritance.

It solves ambiguity using

- Scope resolution
- Virtual inheritance

But the rules are complex.

Java designers intentionally avoided this complexity.

---

# 13. Hybrid Inheritance

## Definition

Hybrid inheritance is a combination of two or more inheritance types.

Example

```
            Animal
          /        \
      Dog          Cat
         \
        Puppy
```

This combines

- Hierarchical
- Multilevel

---

## Java Support

Using classes

❌ Not supported

Using interfaces

✔ Supported

Example

```java
interface Runner {

}

interface Swimmer {

}

class Athlete implements Runner, Swimmer {

}
```

---

## Real World Example

```
Vehicle

↓

Car

↓

ElectricCar

+

implements GPS

implements Bluetooth
```

---

# 14. Diamond Problem

One of the most frequently asked interview questions.

---

## Problem Diagram

```
          Animal

         /      \

     Mammal     Pet

         \      /

           Dog
```

Suppose

```
Animal
```

contains

```java
void eat()
```

Both

```
Mammal

and

Pet
```

inherit it.

Now

```
Dog
```

inherits both.

Question

```
Dog.eat()
```

Which implementation?

Compiler cannot determine.

---

## Another Example

```
        A

      /   \

     B     C

      \   /

        D
```

Both B and C override

```java
display()
```

Which version should D inherit?

Ambiguous.

---

## Why Is It Dangerous?

Imagine

```java
class A {

    int balance;
}
```

Both subclasses modify balance differently.

Now child inherits both.

Which balance is correct?

Unexpected bugs.

---

## JVM Perspective

Method lookup becomes ambiguous.

Java keeps lookup simple.

```
Single Parent

↓

Unique Method Lookup

↓

No Ambiguity
```

---

# 15. Why Interfaces Solve Diamond Problem

Java supports multiple inheritance of **type**, not multiple inheritance of **implementation**.

---

## Before Java 8

Interfaces had only

- abstract methods

No implementation existed.

Therefore

No ambiguity.

---

## Java 8 Default Methods

Interfaces can now contain

```java
default void print() {

}
```

What if two interfaces contain the same default method?

Example

```java
interface A {

    default void display() {
        System.out.println("A");
    }
}

interface B {

    default void display() {
        System.out.println("B");
    }
}

class C implements A, B {

}
```

Compilation Error

```
Duplicate default methods.
```

---

## How Java Solves It

The child class **must override** the conflicting method.

```java
class C implements A, B {

    @Override
    public void display() {

        A.super.display();

    }
}
```

or

```java
class C implements A, B {

    @Override
    public void display() {

        B.super.display();

    }
}
```

Now ambiguity disappears.

---

## Interface Resolution Rules

### Rule 1

Class methods always win over interface default methods.

```
Class

>

Interface
```

---

### Rule 2

More specific interface wins.

---

### Rule 3

If ambiguity still exists

Child must override.

---

## Example

```java
interface Animal {

    default void sound() {
        System.out.println("Animal");
    }
}

interface Pet {

    default void sound() {
        System.out.println("Pet");
    }
}

class Dog implements Animal, Pet {

    @Override
    public void sound() {

        Animal.super.sound();

    }
}
```

Output

```
Animal
```

---

# Summary of Inheritance Types

| Type | Supported in Java Classes | Supported Using Interfaces |
|------|---------------------------|----------------------------|
| Single | ✅ Yes | ✅ Yes |
| Multilevel | ✅ Yes | ✅ Yes |
| Hierarchical | ✅ Yes | ✅ Yes |
| Multiple | ❌ No | ✅ Yes (`implements`) |
| Hybrid | ❌ No | ✅ Yes |

---

# Interview Questions

## Basic

- What are the different types of inheritance?
- Which types are supported in Java?
- Why doesn't Java support multiple inheritance?

---

## Intermediate

- Explain the Diamond Problem.
- Difference between hierarchical and multilevel inheritance.
- Why is multiple inheritance allowed with interfaces?

---

## Advanced

- How does JVM perform method lookup in inheritance?
- Why is method resolution deterministic in Java?
- How does `InterfaceName.super.method()` work?
- Explain Java's default method conflict resolution rules.
- Why is composition often preferred over inheritance?

---

# Key Takeaways

- Java supports **Single**, **Multilevel**, and **Hierarchical** inheritance using classes.
- Java **does not support Multiple or Hybrid inheritance with classes** to avoid ambiguity.
- The **Diamond Problem** occurs when a class can inherit the same method implementation through multiple paths.
- Java solves the Diamond Problem by allowing **multiple interface inheritance** and requiring the implementing class to resolve conflicting default methods explicitly.
- Prefer **composition over inheritance** unless there is a true **IS-A** relationship.
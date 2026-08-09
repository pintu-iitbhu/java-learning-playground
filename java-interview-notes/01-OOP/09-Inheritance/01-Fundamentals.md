# Part 1 - Fundamentals of Inheritance

---

# 1. Introduction to Inheritance

> **Inheritance is one of the four fundamental pillars of Object-Oriented Programming (OOP). It allows a class (child/subclass) to acquire the properties and behaviors of another class (parent/superclass).**

In Java, inheritance enables **code reuse**, **hierarchical classification**, and **runtime polymorphism**. Rather than rewriting common functionality in multiple classes, we place it in a parent class and let child classes inherit it.

Java supports inheritance using the `extends` keyword.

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
```

Usage:

```java
public class Main {

    public static void main(String[] args) {

        Dog dog = new Dog();

        dog.eat();   // inherited
        dog.bark();  // own method
    }
}
```

Output

```
Animal is eating
Dog is barking
```

---

## Understanding the Relationship

```
Animal
   ↑
extends
   ↑
 Dog
```

The `Dog` class automatically receives every accessible member of `Animal`.

---

## What Gets Inherited?

Suppose

```java
class Animal {

    int age;

    protected String name;

    public void eat() {}

    protected void sleep() {}
}
```

Child class

```java
class Dog extends Animal {

}
```

Dog automatically inherits

- Instance variables (except private accessibility restrictions)
- Methods
- Protected members
- Public members

---

## What Does NOT Get Inherited?

Java does **not** inherit

- Constructors
- Private members
- Static initialization blocks
- Nested private members

Example

```java
class Parent {

    private int id;

    private void print() {

    }
}

class Child extends Parent {

}
```

Compilation succeeds, but

```java
Child c = new Child();

c.id;
```

Compilation Error

because private members belong only to Parent.

---

# 2. Why Inheritance Exists

Before inheritance, duplicate code quickly becomes a maintenance nightmare.

Consider

```java
class Dog {

    void eat() {}
}

class Cat {

    void eat() {}
}

class Horse {

    void eat() {}
}
```

Every class repeats identical code.

Problems

- Duplicate implementation
- Difficult maintenance
- Bug fixes repeated everywhere
- Large codebase

Inheritance solves this.

```java
class Animal {

    void eat() {
        System.out.println("Eating...");
    }
}

class Dog extends Animal {}

class Cat extends Animal {}

class Horse extends Animal {}
```

Now only one implementation exists.

---

## Real Benefit

Suppose tomorrow the implementation changes.

Without inheritance

```
Modify Dog

Modify Cat

Modify Horse

Modify Cow

Modify Lion

...
```

With inheritance

```
Modify Animal

Done.
```

---

## Why Java Was Designed This Way

Inheritance provides

- Code reuse
- Extensibility
- Better maintainability
- Runtime polymorphism
- Hierarchical modeling

---

# 3. Real World Examples

Inheritance models **generalization**.

Example 1

```
Vehicle

↓

Car

Bike

Truck
```

Vehicle contains

- start()
- stop()
- fuel()

Car contains

- openSunroof()

Bike contains

- wheelie()

---

Example 2

```
Employee

↓

Developer

Tester

Manager
```

Employee

```java
class Employee {

    String name;

    double salary;

    void work() {

    }
}
```

Developer

```java
class Developer extends Employee {

    void writeCode() {

    }
}
```

Tester

```java
class Tester extends Employee {

    void testSoftware() {

    }
}
```

---

Example 3

```
Animal

↓

Dog

Cat

Tiger
```

All animals

- breathe
- eat
- sleep

Specific animals

Dog

```
bark()
```

Cat

```
meow()
```

Tiger

```
hunt()
```

---

Example 4

GUI Components

```
Component

↓

Button

TextBox

Label

CheckBox
```

Every component

```
draw()

hide()

show()
```

Specific component adds unique behavior.

---

# 4. Terminology

Inheritance introduces several important terms.

---

## Superclass

Also called

- Parent
- Base Class

Example

```java
class Animal {

}
```

Animal is superclass.

---

## Subclass

Also called

- Child
- Derived Class

```java
class Dog extends Animal {

}
```

Dog is subclass.

---

## extends

Keyword used for inheritance.

```java
class Dog extends Animal {

}
```

---

## Reusability

Using already-written code.

---

## Specialization

Child class adds more specific behavior.

Animal

↓

Dog

↓

GermanShepherd

Each level becomes more specialized.

---

## Generalization

Moving common behavior upward.

Instead of

```
Dog.eat()

Cat.eat()

Horse.eat()
```

Move

```
eat()
```

to Animal.

---

## Hierarchy

Inheritance forms a tree.

```
Object

↓

Animal

↓

Dog

↓

GermanShepherd
```

---

## Ancestor

Any parent in inheritance chain.

```
Object

↓

Animal

↓

Dog
```

For Dog

Ancestors

- Animal
- Object

---

# 5. IS-A Relationship

Inheritance should always represent an **IS-A** relationship.

Example

```
Dog IS-A Animal

Cat IS-A Animal

Car IS-A Vehicle
```

Good

```java
class Animal {}

class Dog extends Animal {}
```

Read naturally

```
Dog IS-A Animal
```

---

Another example

```
Manager IS-A Employee
```

Correct.

---

Bad Example

```java
class Engine {}

class Car extends Engine {}
```

Read

```
Car IS-A Engine
```

Wrong.

Car has an engine.

---

## Test Yourself

```
Dog IS-A Animal ✔

Circle IS-A Shape ✔

Student IS-A Person ✔

Engine IS-A Car ✘

Keyboard IS-A Computer ✘
```

---

# 6. HAS-A vs IS-A

One of the most important interview topics.

---

## IS-A

Inheritance

```
Dog

↓

Animal
```

Dog IS-A Animal.

```java
class Dog extends Animal {

}
```

---

## HAS-A

Composition

```
Car

↓

Engine
```

Car HAS-A Engine.

```java
class Engine {

}
```

```java
class Car {

    private Engine engine = new Engine();
}
```

---

### Memory Representation

Inheritance

```
Dog Object

----------------

Animal Fields

Dog Fields

----------------
```

Composition

```
Car Object

↓

Engine Object
```

Separate objects.

---

## Which One Should You Use?

If

```
IS-A
```

Use inheritance.

If

```
HAS-A
```

Use composition.

---

## Why Composition Is Preferred

Composition provides

- Loose coupling
- Easy replacement
- Better testing
- Better maintainability

Google's Effective Java recommendation

> **Favor Composition Over Inheritance**

---

# 7. Benefits of Inheritance

## 1. Code Reusability

Common code exists only once.

---

## 2. Less Duplication

Avoid copy-paste implementation.

---

## 3. Better Organization

Hierarchy becomes logical.

```
Animal

↓

Dog

↓

German Shepherd
```

---

## 4. Runtime Polymorphism

```java
Animal animal = new Dog();

animal.eat();
```

Method chosen at runtime.

---

## 5. Easy Maintenance

Modify parent.

Every child benefits.

---

## 6. Extensibility

New classes require minimal code.

```java
class Lion extends Animal {

}
```

---

## 7. Cleaner Design

Common logic stays centralized.

---

## 8. Better Abstraction

General behavior

↓

Specific implementation

---

# 8. Drawbacks of Inheritance

Inheritance is powerful but can be misused.

---

## 1. Tight Coupling

Child depends heavily on parent.

Changing parent may break child.

---

## 2. Fragile Base Class Problem

Changing superclass implementation can unexpectedly affect subclasses.

Example

```java
class Parent {

    void calculate() {

    }
}
```

Hundreds of subclasses depend on it.

Small change

↓

Unexpected bugs.

---

## 3. Reduced Flexibility

Once hierarchy grows

```
Object

↓

Animal

↓

Dog

↓

German Shepherd

↓

WorkingDog

↓

PoliceDog
```

Changing hierarchy becomes difficult.

---

## 4. Deep Hierarchies Are Hard to Understand

Large inheritance chains reduce readability.

Prefer

```
3–4 levels maximum.
```

---

## 5. Breaks Encapsulation

Protected members expose parent implementation.

Children become dependent on internal details.

---

## 6. Multiple Inheritance Problems

Languages supporting multiple inheritance face the **Diamond Problem**.

Java avoids this by allowing only **single inheritance** for classes.

---

## 7. Wrong Modeling

Bad

```java
class Car extends Engine {

}
```

Correct

```java
class Car {

    private Engine engine;
}
```

---

## When NOT to Use Inheritance

Avoid inheritance when

- Relationship is **HAS-A**, not **IS-A**
- Code reuse is the only motivation
- Parent and child evolve independently
- Deep hierarchies are required
- You need flexible object composition

Prefer **composition** in these cases.

---

# Key Takeaways

- Inheritance enables one class to reuse the accessible members of another class.
- Java supports inheritance through the `extends` keyword.
- Inheritance models an **IS-A** relationship, not a **HAS-A** relationship.
- Constructors and private members are **not inherited**.
- Inheritance promotes code reuse, extensibility, and runtime polymorphism.
- Overusing inheritance can lead to tight coupling and fragile designs.
- **Favor composition over inheritance** unless there is a genuine IS-A relationship.
- A well-designed inheritance hierarchy should be shallow, cohesive, and easy to understand.
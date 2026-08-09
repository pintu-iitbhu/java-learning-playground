# Part 6 - Variable Inheritance

Variable inheritance is often confused with **method overriding**. Unlike methods, **variables are never overridden** in Java.

Variables follow **compile-time binding (static binding)**, whereas methods follow **runtime binding (dynamic dispatch)**.

This difference is one of the most frequently asked interview topics.

---

# 40. Variable Hiding

## Definition

Variable hiding occurs when a child class declares a variable with the **same name** as a variable in its parent class.

The child variable **does not override** the parent variable.

Instead, it **hides** it.

---

## Example

```java
class Animal {

    String type = "Animal";
}

class Dog extends Animal {

    String type = "Dog";
}
```

Usage

```java
Dog dog = new Dog();

System.out.println(dog.type);
```

Output

```
Dog
```

The child's variable hides the parent's variable.

---

## Accessing Parent Variable

```java
class Animal {

    String type = "Animal";
}

class Dog extends Animal {

    String type = "Dog";

    void print() {

        System.out.println(super.type);

        System.out.println(this.type);
    }
}
```

Output

```
Animal
Dog
```

---

## Memory Representation

```
Dog Object

+---------------------------+

Animal.type = "Animal"

Dog.type = "Dog"

+---------------------------+
```

Notice

Both variables exist.

Nothing is replaced.

---

## Important Point

Variable hiding is different from method overriding.

Variables

```
Compile Time
```

Methods

```
Runtime
```

---

## Reference Type Determines Variable

```java
Animal animal = new Dog();

System.out.println(animal.type);
```

Output

```
Animal
```

Although object is Dog,

variable access depends upon

```
Reference Type

NOT

Object Type
```

---

## Comparison

```java
class Animal {

    String name = "Animal";

    void sound() {

        System.out.println("Animal");
    }
}

class Dog extends Animal {

    String name = "Dog";

    @Override
    void sound() {

        System.out.println("Dog");
    }
}
```

Usage

```java
Animal animal = new Dog();

System.out.println(animal.name);

animal.sound();
```

Output

```
Animal

Dog
```

Variables use

```
Reference Type
```

Methods use

```
Runtime Object
```

---

# Why Variable Hiding Exists

Suppose variables were overridden.

Memory layout would become inconsistent.

Current layout

```
Dog Object

Parent Variable

Child Variable
```

Both coexist.

Method overriding simply changes which implementation is executed.

Variables cannot work this way because they occupy memory.

---

# 41. Static Variable Hiding

Static variables belong to the class.

When a child declares another static variable with the same name,

the child hides the parent's variable.

---

## Example

```java
class Animal {

    static String category = "Animal";
}

class Dog extends Animal {

    static String category = "Dog";
}
```

Usage

```java
System.out.println(Animal.category);

System.out.println(Dog.category);
```

Output

```
Animal

Dog
```

---

## Reference Example

```java
Animal animal = new Dog();

System.out.println(animal.category);
```

Output

```
Animal
```

Again

Reference Type

wins.

---

## Accessing Parent Variable

```java
class Animal {

    static int x = 10;
}

class Dog extends Animal {

    static int x = 20;

    void print() {

        System.out.println(super.x);

        System.out.println(x);
    }
}
```

Output

```
10

20
```

Although

```
super.x
```

works,

remember

Static variables belong to classes,

not objects.

Compiler resolves them using class metadata.

---

## Bytecode

```java
Animal.count
```

becomes

```
getstatic
```

Unlike instance variables,

which use

```
getfield
```

---

# Static Variable vs Static Method

Static Variables

```
Hidden
```

Static Methods

```
Hidden
```

Instance Methods

```
Overridden
```

---

# 42. Instance Variables

Every object gets its own copy of instance variables.

Example

```java
class Animal {

    int age = 5;
}

class Dog extends Animal {

    int age = 10;
}
```

Create object

```java
Dog dog = new Dog();
```

Memory

```
Dog Object

-------------------

Animal.age = 5

Dog.age = 10

-------------------
```

Both variables exist independently.

---

## Access

```java
System.out.println(dog.age);
```

Output

```
10
```

---

## Parent Access

```java
class Dog extends Animal {

    int age = 10;

    void print() {

        System.out.println(super.age);

        System.out.println(this.age);
    }
}
```

Output

```
5

10
```

---

## Multiple Levels

```java
class A {

    int x = 1;
}

class B extends A {

    int x = 2;
}

class C extends B {

    int x = 3;
}
```

Usage

```java
C c = new C();

System.out.println(c.x);
```

Output

```
3
```

Inside C

```java
System.out.println(super.x);
```

Output

```
2
```

A's variable is still present,

but only immediate parent is accessible through

```
super
```

---

## JVM Object Layout

```
Object Header

↓

A Fields

↓

B Fields

↓

C Fields
```

The JVM stores inherited instance fields sequentially.

---

# Instance Variables Are Never Polymorphic

```java
class Parent {

    int value = 100;
}

class Child extends Parent {

    int value = 200;
}
```

```java
Parent p = new Child();

System.out.println(p.value);
```

Output

```
100
```

No runtime lookup occurs.

---

# 43. Shadowing

Variable shadowing is different from variable hiding.

---

## Definition

Shadowing occurs when

a local variable,

method parameter,

or inner scope variable

has the same name as an instance variable.

---

## Example 1

```java
class Student {

    int age = 20;

    Student(int age) {

        age = age;

    }
}
```

Output

Nothing changes.

Both

```
age
```

refer to constructor parameter.

---

## Correct Version

```java
class Student {

    int age;

    Student(int age) {

        this.age = age;

    }
}
```

Now

```
this.age
```

refers to instance variable.

---

## Local Variable Shadowing

```java
class Student {

    int age = 20;

    void print() {

        int age = 30;

        System.out.println(age);

        System.out.println(this.age);

    }
}
```

Output

```
30

20
```

---

## Nested Scope Shadowing

```java
class Test {

    int x = 10;

    void display() {

        int x = 20;

        {

            int y = 30;

            System.out.println(x);

        }

        System.out.println(this.x);

    }
}
```

Output

```
20

10
```

---

# Variable Hiding vs Shadowing

| Feature | Variable Hiding | Variable Shadowing |
|----------|----------------|--------------------|
| Occurs Between | Parent & Child Classes | Local Scope & Instance Variable |
| Uses Inheritance | ✔ Yes | ❌ No |
| Resolved By | Reference Type | Scope Rules |
| Uses `super` | ✔ Yes | ❌ No |
| Uses `this` | Optional | Usually Required |

---

# Variable Hiding vs Method Overriding

| Variable | Method |
|-----------|--------|
| Compile-time binding | Runtime binding |
| Hidden | Overridden |
| Uses Reference Type | Uses Runtime Object |
| No Dynamic Dispatch | Dynamic Dispatch |
| Memory Exists for Both | Only One Method Executes |

---

# JVM Perspective

Variable Access

```java
Parent p = new Child();

System.out.println(p.x);
```

Compiler generates

```
getfield Parent.x
```

There is

NO

runtime lookup.

---

Method Access

```java
p.display();
```

Compiler generates

```
invokevirtual
```

JVM searches

```
Child

↓

Parent

↓

Object
```

Runtime lookup occurs.

---

# Common Mistakes

### Mistake 1

Thinking variables override.

```java
Parent p = new Child();

System.out.println(p.x);
```

Output

```
Parent.x
```

---

### Mistake 2

Forgetting `this`

```java
Student(int age) {

    age = age;
}
```

Does nothing.

---

### Mistake 3

Confusing hiding with shadowing.

Hiding

```
Parent

↓

Child
```

Shadowing

```
Local Variable

↓

Instance Variable
```

---

### Mistake 4

Assuming static variables are polymorphic.

They are not.

---

# Best Practices

✔ Avoid declaring child variables with the same name as parent variables.

✔ Use `this` to distinguish instance variables from local variables.

✔ Use `super` only when intentionally accessing hidden parent fields.

✔ Prefer encapsulation (`private` fields + getters/setters) over exposing inherited fields.

✔ Do not rely on variable hiding in production code—it reduces readability.

✔ Remember that fields are resolved at compile time, while methods are resolved at runtime.

---

# Interview Questions

## Basic

- What is variable hiding?
- What is variable shadowing?
- Difference between hiding and overriding?
- Can variables be overridden?

---

## Intermediate

- Why are fields resolved at compile time?
- Difference between instance variable hiding and static variable hiding?
- How does `this` solve shadowing?
- Difference between `this.x` and `super.x`?

---

## Advanced

- How does the JVM access inherited fields?
- Why don't fields participate in dynamic dispatch?
- Difference between `getfield` and `getstatic` bytecode instructions?
- Explain object memory layout when parent and child declare the same field.
- Why does Java allow variable hiding but discourage its use?

---

# Key Takeaways

- Variables are **never overridden** in Java; they can only be **hidden**.
- Variable access is determined by the **reference type at compile time**, not the runtime object type.
- When a child declares a field with the same name as its parent, **both fields exist** in memory.
- Static variables can also be hidden, following the same compile-time resolution rules.
- Shadowing occurs within the same class or scope, typically between local variables or parameters and instance fields.
- Use `this` to access the current object's field and `super` to access a hidden parent field.
- Methods participate in runtime polymorphism; fields do not.
- Avoid variable hiding in real-world designs because it reduces clarity and increases maintenance complexity.
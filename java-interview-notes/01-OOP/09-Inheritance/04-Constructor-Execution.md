# Part 4 - Constructor Execution

One of the most misunderstood topics in Java inheritance is **how constructors are executed**.

A constructor is **not inherited**, but it **always participates** in object creation.

When an object of a child class is created, the JVM ensures that **every superclass constructor executes first**, starting from `Object` and moving down the inheritance hierarchy.

Understanding constructor execution is essential for interviews because it explains:

- Object initialization
- `super()`
- `this()`
- Constructor chaining
- Initialization order
- JVM object creation process

---

# 26. Constructor Call Order

## Rule

Whenever a child object is created, constructors execute **from the top-most parent to the current class**.

Example hierarchy

```
Object
   │
   ▼
Animal
   │
   ▼
Dog
   │
   ▼
GermanShepherd
```

Creating

```java
new GermanShepherd();
```

Execution order

```
Object()

↓

Animal()

↓

Dog()

↓

GermanShepherd()
```

---

## Example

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

class GermanShepherd extends Dog {

    GermanShepherd() {
        System.out.println("German Shepherd Constructor");
    }
}

public class Main {

    public static void main(String[] args) {

        new GermanShepherd();

    }
}
```

Output

```
Animal Constructor
Dog Constructor
German Shepherd Constructor
```

---

## Why?

A child object contains the parent portion.

Before the child can initialize itself,

its parent must already be initialized.

---

## Memory Representation

```
GermanShepherd Object

+--------------------------------------+

Object Fields

Animal Fields

Dog Fields

GermanShepherd Fields

+--------------------------------------+
```

The JVM initializes memory **from top to bottom**.

---

# 27. `super()`

## Definition

`super()` invokes the constructor of the immediate parent class.

Example

```java
class Animal {

    Animal() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    Dog() {

        super();

        System.out.println("Dog");

    }
}
```

Output

```
Animal
Dog
```

---

## Important Rules

### Rule 1

`super()` must be the **first statement**.

✔ Correct

```java
Dog() {

    super();

}
```

❌ Wrong

```java
Dog() {

    System.out.println("Hello");

    super();

}
```

Compilation Error

```
Constructor call must be first statement.
```

---

### Rule 2

Can call parameterized constructors.

```java
class Animal {

    Animal(String name) {

        System.out.println(name);

    }
}

class Dog extends Animal {

    Dog() {

        super("Dog");

    }
}
```

Output

```
Dog
```

---

### Rule 3

Only one constructor can be called directly.

Allowed

```java
super();
```

Allowed

```java
this();
```

Not allowed

```java
this();

super();
```

Compilation Error

---

# 28. Implicit `super()`

Suppose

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
```

Compiler automatically inserts

```java
Dog() {

    super();

    System.out.println("Dog");

}
```

Output

```
Animal
Dog
```

---

## When Does Compiler Insert `super()`?

Only if

- No constructor call exists
- Parent has a no-argument constructor

---

## Example

```java
class Parent {

    Parent() {

    }
}
```

Compiler inserts

```
super();
```

automatically.

---

## When It Fails

```java
class Parent {

    Parent(int x) {

    }
}
```

```java
class Child extends Parent {

    Child() {

    }
}
```

Compilation Error

```
Constructor Parent() is undefined
```

Reason

Compiler inserts

```java
super();
```

But Parent has no no-argument constructor.

---

# 29. Explicit `super()`

Used when parent constructor requires parameters.

Example

```java
class Employee {

    Employee(String name) {

        System.out.println(name);

    }
}

class Developer extends Employee {

    Developer() {

        super("Rahul");

    }
}
```

Output

```
Rahul
```

---

## Multiple Parent Constructors

```java
class Animal {

    Animal() {
        System.out.println("Default");
    }

    Animal(String name) {
        System.out.println(name);
    }
}
```

Child chooses

```java
super();

OR

super("Dog");
```

---

# 30. Constructor Chaining

Constructor chaining means one constructor invokes another constructor.

There are two types

1. Within same class → `this()`
2. Parent constructor → `super()`

---

## Same Class Chaining

```java
class Student {

    Student() {

        this(100);

    }

    Student(int id) {

        System.out.println(id);

    }
}
```

Output

```
100
```

---

## Parent Chaining

```java
class Animal {

    Animal() {

        System.out.println("Animal");

    }
}

class Dog extends Animal {

    Dog() {

        super();

    }
}
```

---

## Constructor Chain

```
this()

↓

this()

↓

super()

↓

Parent

↓

Object
```

Eventually every constructor chain reaches `Object`.

---

## Real Example

```java
class Person {

    Person(String name) {

        System.out.println(name);

    }
}

class Employee extends Person {

    Employee() {

        this("John");

    }

    Employee(String name) {

        super(name);

    }
}
```

Execution

```
Employee()

↓

this("John")

↓

super("John")

↓

Person()
```

---

# 31. Parent Constructor Execution

Whenever

```java
new Child();
```

is executed,

JVM guarantees

```
Parent Constructor

↓

Child Constructor
```

Never

```
Child

↓

Parent
```

---

## Example

```java
class Parent {

    Parent() {

        System.out.println("Parent");

    }
}

class Child extends Parent {

    Child() {

        System.out.println("Child");

    }
}
```

Output

```
Parent
Child
```

---

## Why?

The child object contains parent fields.

Parent fields must be initialized first.

---

## Multiple Levels

```java
class A {

    A() {

        System.out.println("A");

    }
}

class B extends A {

    B() {

        System.out.println("B");

    }
}

class C extends B {

    C() {

        System.out.println("C");

    }
}
```

Output

```
A
B
C
```

---

# 32. Object Initialization Flow

One of the most important interview topics.

Suppose

```java
class Parent {

    static int a = initializeStatic();

    int x = initializeInstance();

    static {

        System.out.println("Parent Static Block");

    }

    {

        System.out.println("Parent Instance Block");

    }

    Parent() {

        System.out.println("Parent Constructor");

    }

    static int initializeStatic() {

        System.out.println("Parent Static Variable");

        return 1;

    }

    int initializeInstance() {

        System.out.println("Parent Instance Variable");

        return 10;

    }
}

class Child extends Parent {

    static int b = initializeChildStatic();

    int y = initializeChildInstance();

    static {

        System.out.println("Child Static Block");

    }

    {

        System.out.println("Child Instance Block");

    }

    Child() {

        System.out.println("Child Constructor");

    }

    static int initializeChildStatic() {

        System.out.println("Child Static Variable");

        return 2;

    }

    int initializeChildInstance() {

        System.out.println("Child Instance Variable");

        return 20;

    }
}
```

Creating

```java
new Child();
```

Execution order

```
Parent Static Variable

↓

Parent Static Block

↓

Child Static Variable

↓

Child Static Block

↓

Parent Instance Variable

↓

Parent Instance Block

↓

Parent Constructor

↓

Child Instance Variable

↓

Child Instance Block

↓

Child Constructor
```

---

## Complete JVM Flow

Creating

```java
new Child();
```

JVM performs

```
Load Parent Class

↓

Initialize Parent Static Members

↓

Load Child Class

↓

Initialize Child Static Members

↓

Allocate Heap Memory

↓

Default Initialization

↓

Parent Instance Variables

↓

Parent Instance Blocks

↓

Parent Constructor

↓

Child Instance Variables

↓

Child Instance Blocks

↓

Child Constructor

↓

Return Object Reference
```

---

## Bytecode View

Source

```java
super();
```

Bytecode

```
aload_0

invokespecial
```

The `invokespecial` instruction is used for:

- Constructors
- Private methods
- `super` method calls

---

# Common Mistakes

### Forgetting Parent Constructor

```java
class Parent {

    Parent(int x) {

    }
}

class Child extends Parent {

    Child() {

    }
}
```

Compilation Error

---

### Calling `super()` Twice

```java
super();

super();
```

Compilation Error

---

### Calling `super()` After Statement

```java
System.out.println("Hello");

super();
```

Compilation Error

---

### Calling Both `this()` and `super()`

```java
this();

super();
```

Compilation Error

---

### Assuming Constructors Are Inherited

Constructors are **never inherited**.

They are **invoked** during object creation.

---

# Interview Questions

## Basic

- Are constructors inherited?
- Why is `super()` required?
- What is constructor chaining?
- Why must `super()` be the first statement?

---

## Intermediate

- Difference between `this()` and `super()`.
- Constructor execution order.
- Implicit vs explicit `super()`.
- Parent constructor invocation.

---

## Advanced

- Complete object initialization order.
- JVM bytecode for constructors.
- Why does `invokespecial` exist?
- What happens if the parent has no default constructor?
- Explain constructor execution in multilevel inheritance.
- How does the JVM initialize parent fields before child fields?

---

# Best Practices

✔ Always initialize parent state through constructors.

✔ Keep constructors lightweight.

✔ Use constructor chaining (`this()`) to avoid code duplication.

✔ Use `super(...)` explicitly when the parent has parameterized constructors.

✔ Never perform complex business logic inside constructors.

✔ Prefer immutable initialization through constructors.

---

# Key Takeaways

- Constructors are **not inherited**, but they are **always executed** during object creation.
- The JVM initializes objects **from the top-most superclass down to the child class**.
- `super()` invokes the immediate parent's constructor and must be the **first statement** in a constructor.
- If no constructor call is written, the compiler inserts an **implicit `super()`**, provided the parent has a no-argument constructor.
- Constructor chaining can occur within the same class using `this()` or across classes using `super()`.
- Object initialization follows a strict order: **static initialization → instance initialization → constructors**.
- Every constructor chain ultimately ends at `java.lang.Object`, the root of the Java class hierarchy.
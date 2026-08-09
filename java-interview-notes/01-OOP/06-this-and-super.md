# this and super in Java

> "`this` refers to the current object. `super` refers to the immediate parent object."

---

# Table of Contents

1. Introduction
2. Why `this` and `super` Exist
3. What is `this`?
4. What is `super`?
5. Memory Representation
6. How JVM Handles `this`
7. How JVM Handles `super`
8. `this` vs `super`
9. Using `this` to Access Instance Variables
10. Variable Shadowing
11. Using `this` to Invoke Instance Methods
12. Calling Another Constructor using `this()`
13. Constructor Chaining
14. Returning Current Object using `this`
15. Passing Current Object as Method Argument
16. Passing Current Object to Constructor
17. Using `this` in Inner Classes
18. `this` in Anonymous Classes
19. Qualified `OuterClass.this`
20. `this` in Lambda Expressions
21. Why `this` Cannot Be Used in Static Context
22. What Happens if You Omit `this`
23. Common Uses of `this`
24. `super` Keyword
25. Accessing Parent Variables
26. Accessing Parent Methods
27. Calling Parent Constructor using `super()`
28. Constructor Call Order
29. Implicit `super()`
30. Explicit `super()`
31. Rules of `super()`
32. `super` and Method Overriding
33. `super` with Abstract Classes
34. `super` with Multiple Levels of Inheritance
35. `super` in Interfaces (Java 8+)
36. `InterfaceName.super`
37. Initialization Order
38. JVM Bytecode
39. Interview Questions
40. Common Mistakes
41. Best Practices
42. Summary

---

# 1. Introduction

Java provides two special references:

- `this`
- `super`

They are not variables.
They are special keywords whose values are provided by the JVM.

---

# 2. Why `this` and `super` Exist

Suppose two variables have the same name.

```java
class Employee {

    int id;

    Employee(int id) {
        id = id;
    }
}
```

Nothing happens.

The parameter hides the instance variable.

We solve this using

```java
this.id = id;
```

---

# 3. What is `this`?

`this` is a reference to the current object.

Example

```java
class Employee {

    int id;

    void print() {
        System.out.println(this.id);
    }
}
```

Whenever an instance method executes, JVM secretly passes

```
this
```

to that method.

---

# 4. What is `super`?

`super` is a reference to the immediate parent object.

```java
class Animal {

    void eat() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    void eat() {
        super.eat();
    }
}
```

---

# 5. Memory Representation

Heap

```
Dog Object

+----------------------+
Animal fields
Dog fields
+----------------------+
```

There are NOT two separate objects.

There is only ONE object.

`super`

simply refers to the parent portion of that object.

---

# 6. JVM Representation of `this`

Instance method

```java
void print() {}
```

Bytecode

```
aload_0
```

`aload_0`

loads

```
this
```

onto operand stack.

---

# 7. JVM Representation of `super`

Method invocation

```java
super.display();
```

becomes

```
invokespecial
```

instead of

```
invokevirtual
```

This skips dynamic dispatch.

---

# 8. `this` vs `super`

| Feature | `this` | `super` |
|----------|---------|----------|
| Refers to | Current object | Parent part of current object |
| Used for | Current class | Parent class |
| Constructor call | `this()` | `super()` |
| Method call | Current method | Parent method |
| Variable access | Current variables | Parent variables |

---

# 9. Accessing Instance Variables

```java
class Student {

    int age = 20;

    void print() {
        System.out.println(this.age);
    }
}
```

---

# 10. Variable Shadowing

```java
class Student {

    int age;

    Student(int age) {
        this.age = age;
    }
}
```

Without

```
this
```

both variables refer to constructor parameter.

---

# 11. Calling Instance Methods

```java
class Student {

    void display() {}

    void print() {
        this.display();
    }
}
```

Compiler allows

```java
display();
```

because

```
this.
```

is added automatically.

---

# 12. Constructor Chaining using `this()`

```java
class Employee {

    Employee() {
        this(10);
    }

    Employee(int id) {

    }
}
```

Must be first statement.

---

# 13. Returning Current Object

Method chaining

```java
class Builder {

    Builder setName() {
        return this;
    }
}
```

Example

```java
builder
    .setName()
    .setAge()
    .build();
```

---

# 14. Passing Current Object

```java
class Employee {

    void register() {
        Company.add(this);
    }
}
```

---

# 15. Passing Current Object to Constructor

```java
new Thread(this);
```

Very common in Swing.

---

# 16. Qualified `OuterClass.this`

```java
class Outer {

    int x = 10;

    class Inner {

        void print() {
            System.out.println(Outer.this.x);
        }
    }
}
```

Useful when both classes have same variable names.

---

# 17. `this` in Anonymous Class

```java
Runnable r = new Runnable() {

    @Override
    public void run() {
        System.out.println(this);
    }
};
```

Here

```
this
```

refers to anonymous object.

---

# 18. `this` in Lambda

```java
Runnable r = () -> {
    System.out.println(this);
};
```

Here

```
this
```

refers to enclosing class.

Not lambda object.

---

# 19. Why `this` Cannot Be Used in Static Context

```java
static void print() {

    System.out.println(this);
}
```

Compilation error.

Reason

No object exists.

---

# 20. Accessing Parent Variables

```java
class Animal {

    String name = "Animal";
}

class Dog extends Animal {

    String name = "Dog";

    void print() {

        System.out.println(super.name);

        System.out.println(this.name);
    }
}
```

Output

```
Animal
Dog
```

---

# 21. Accessing Parent Methods

```java
class Animal {

    void sound() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    void sound() {

        super.sound();

        System.out.println("Dog");
    }
}
```

---

# 22. Calling Parent Constructor

```java
class Animal {

    Animal() {

    }
}

class Dog extends Animal {

    Dog() {

        super();

    }
}
```

Compiler inserts

```
super();
```

if omitted.

---

# 23. Constructor Call Order

```
GrandParent()

↓

Parent()

↓

Child()
```

Always parent first.

---

# 24. Rules of `super()`

Must be first statement.

Cannot use

```java
System.out.println();

super();
```

Compilation error.

---

# 25. `this()` vs `super()`

Only one allowed.

```java
this();
super();
```

Compilation error.

Reason

Both must be first statement.

---

# 26. Implicit `super()`

Compiler inserts

```java
super();
```

only if

- not written
- parent has no-arg constructor

Otherwise compilation fails.

---

# 27. Explicit `super()`

```java
super(name);
```

Used when parent has parameterized constructor.

---

# 28. Multiple Levels

```java
A

↓

B

↓

C
```

Creating

```
new C()
```

calls

```
A()

↓

B()

↓

C()
```

---

# 29. `super` and Overriding

```java
class Parent {

    void display() {}
}

class Child extends Parent {

    @Override
    void display() {

        super.display();

    }
}
```

---

# 30. `super` in Interfaces

Java 8 introduced default methods.

```java
interface Vehicle {

    default void start() {

    }
}

class Car implements Vehicle {

    public void start() {

        Vehicle.super.start();

    }
}
```

---

# 31. Initialization Order

```
Static variables

↓

Static blocks

↓

Parent fields

↓

Parent initializer

↓

Parent constructor

↓

Child fields

↓

Child initializer

↓

Child constructor
```

---

# 32. Bytecode

```java
this.print();
```

```
aload_0

invokevirtual
```

---

```java
super.print();
```

```
aload_0

invokespecial
```

---

# 33. Common Interview Questions

### Basic

- What is `this`?
- What is `super`?
- Difference between them?
- Why can't `this` be used in static methods?
- Why can't both `this()` and `super()` be used together?

### Intermediate

- What is variable shadowing?
- Constructor chaining?
- Parent constructor execution?
- Implicit `super()`?

### Advanced

- How JVM passes `this`?
- Why `super` uses `invokespecial`?
- Why lambdas behave differently?
- `OuterClass.this`?
- InterfaceName.super?
- Bytecode instructions?

---

# 34. Common Mistakes

❌ Forgetting `this` in constructors

```java
age = age;
```

---

❌ Using `this` in static method

---

❌ Calling `super()` after another statement

---

❌ Calling both `this()` and `super()`

---

❌ Assuming `super` is another object

---

# 35. Best Practices

✔ Use `this` only when needed for clarity.

✔ Prefer constructor chaining using `this()` to reduce duplication.

✔ Use `super()` explicitly when the parent has parameterized constructors.

✔ Call `super.method()` when extending behavior rather than replacing it.

✔ Avoid unnecessary use of `this` if there is no ambiguity.

✔ Understand that `super` refers to the parent portion of the same object, not a separate object.

---

# 36. Summary

- `this` refers to the current object.
- `super` refers to the immediate parent portion of the current object.
- `this()` invokes another constructor in the same class.
- `super()` invokes the parent class constructor.
- Only one of `this()` or `super()` can appear, and it must be the first statement in a constructor.
- `this` is implicitly passed to every instance method by the JVM.
- `super` method calls use `invokespecial`, bypassing dynamic dispatch.
- Understanding `this` and `super` is essential for mastering inheritance, object initialization, and JVM internals.
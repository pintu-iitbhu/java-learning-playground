# Static in Java

> **"The `static` keyword belongs to the class rather than an object."**

`static` is one of the most important keywords in Java. It controls **memory allocation**, **lifecycle**, **class loading**, and **how the JVM manages members**.

Understanding `static` is essential for writing efficient Java applications and is frequently tested in SDE interviews.

---

# Table of Contents

1. Introduction
2. Why Static Exists
3. What is Static?
4. Static Memory Layout
5. Class Loading Process
6. JVM and Static Members
7. Static Variables
8. Instance Variables vs Static Variables
9. Static Methods
10. Static Method Rules
11. Static Methods vs Instance Methods
12. Static Initialization Blocks
13. Static Nested Classes
14. Static Imports
15. Static Final Variables
16. Compile-Time Constants
17. Runtime Constants
18. Static Factory Methods
19. Static Utility Classes
20. Static Singleton Pattern
21. Static Variables in Multithreading
22. Synchronization and Static
23. Static Method Hiding
24. Static and Inheritance
25. Static and Polymorphism
26. Static in Interfaces
27. Static in Enums
28. Static in Records
29. Static Initialization Order
30. Class Initialization (`<clinit>`)
31. Bytecode Representation
32. Static and Memory Leaks
33. Static and ClassLoaders
34. Reflection and Static Members
35. Best Practices
36. Common Mistakes
37. Interview Questions
38. Summary

---

# 1. Introduction

The `static` keyword makes a member belong to the **class itself**, rather than any individual object.

Instead of creating one copy per object, Java creates **one shared copy per class**.

```java
class Employee {

    static String company = "Google";
}
```

Every object shares the same value.

---

# 2. Why Static Exists

Suppose every employee works for the same company.

Without static

```java
class Employee {

    String company = "Google";
}
```

Every object stores another copy.

```
Employee1 -> Google
Employee2 -> Google
Employee3 -> Google
```

Waste of memory.

Using static

```java
static String company = "Google";
```

Only one copy exists.

---

# 3. What is Static?

Static members belong to

```
Class

NOT

Object
```

Types of static members

- Static Variables
- Static Methods
- Static Blocks
- Static Nested Classes

---

# 4. Static Memory Layout

```
Method Area (Metaspace)

Employee.class

---------------------
company = Google
counter = 5
display()
---------------------

Heap

Employee1
Employee2
Employee3
```

Objects do NOT contain static fields.

---

# 5. Class Loading Process

Before using a class

JVM

```
Load Class

↓

Verify

↓

Prepare

↓

Resolve

↓

Initialize

↓

Ready
```

Static variables are initialized during class initialization.

---

# 6. JVM and Static Members

Static fields are stored as part of class metadata.

Only one copy exists regardless of object count.

```java
class Employee {

    static int count;
}
```

Even if

```java
new Employee();

new Employee();

new Employee();
```

Only one

```
count
```

exists.

---

# 7. Static Variables

```java
class Employee {

    static int count = 0;

    Employee() {
        count++;
    }
}
```

Usage

```java
Employee e1 = new Employee();
Employee e2 = new Employee();

System.out.println(Employee.count);
```

Output

```
2
```

---

# 8. Instance vs Static Variables

| Feature | Instance | Static |
|----------|----------|---------|
| Belongs to | Object | Class |
| Memory | Heap | Metaspace |
| Copies | One per object | One per class |
| Access | Object | Class |
| Lifetime | Until object dies | Until class unloads |

---

# 9. Static Methods

```java
class MathUtil {

    static int square(int n) {
        return n * n;
    }
}
```

Call

```java
MathUtil.square(10);
```

No object required.

---

# 10. Rules of Static Methods

Allowed

```java
static int x;

static void test() {

}
```

Not allowed

```java
static void test() {

    System.out.println(age);
}
```

Compilation error

because

```
age

belongs to object

not class
```

---

# 11. Static Method vs Instance Method

| Static | Instance |
|---------|----------|
| Belongs to class | Belongs to object |
| Cannot use `this` | Can use `this` |
| Cannot use `super` | Can use `super` |
| Cannot access instance members directly | Can access both |

---

# 12. Static Initialization Block

```java
class Test {

    static {

        System.out.println("Loaded");

    }
}
```

Runs only once.

---

# 13. Static Nested Class

```java
class Outer {

    static class Inner {

        void print() {

        }

    }
}
```

Create

```java
Outer.Inner obj = new Outer.Inner();
```

No outer object required.

---

# 14. Static Import

Without

```java
Math.sqrt(25);
```

With

```java
import static java.lang.Math.*;

sqrt(25);
```

---

# 15. Static Final Variables

```java
class Constants {

    static final double PI = 3.14159;
}
```

Shared

Immutable

---

# 16. Compile-Time Constants

```java
static final int MAX = 100;
```

Compiler replaces

```
MAX
```

with

```
100
```

during compilation.

---

# 17. Runtime Constants

```java
static final Integer VALUE =
        Integer.valueOf(100);
```

Created during runtime.

---

# 18. Static Factory Methods

Instead of constructor

```java
LocalDate.now();
```

```java
Integer.valueOf(10);
```

```java
List.of();
```

Advantages

- Better names
- Caching
- Reuse
- Flexible return types

---

# 19. Utility Classes

```java
class MathUtil {

    private MathUtil() {}

    static int add(int a, int b) {

        return a + b;

    }
}
```

---

# 20. Singleton Using Static

```java
class Singleton {

    private static final Singleton INSTANCE =
            new Singleton();

    private Singleton() {}

    static Singleton getInstance() {

        return INSTANCE;

    }
}
```

---

# 21. Static Variables and Multithreading

```java
static int counter;
```

Multiple threads updating

```
counter++
```

is NOT thread-safe.

Need

```java
AtomicInteger
```

or

```java
synchronized
```

---

# 22. Static Synchronization

```java
static synchronized void increment() {

}
```

Locks

```
Employee.class
```

NOT object.

---

# 23. Static Method Hiding

```java
class Parent {

    static void show() {

        System.out.println("Parent");

    }
}

class Child extends Parent {

    static void show() {

        System.out.println("Child");

    }
}
```

```java
Parent p = new Child();

p.show();
```

Output

```
Parent
```

Reason

Static methods are hidden, not overridden.

---

# 24. Static and Inheritance

Static members are inherited but belong to the parent class.

```java
Child.company
```

actually accesses

```
Parent.company
```

---

# 25. Static and Polymorphism

Static methods

❌ Not polymorphic

Instance methods

✔ Polymorphic

---

# 26. Static in Interfaces

Java 8

```java
interface MathUtil {

    static void print() {

    }
}
```

Usage

```java
MathUtil.print();
```

Cannot call through implementing class.

---

# 27. Static in Enums

```java
enum Status {

    OPEN,
    CLOSED;

    static void print() {

    }
}
```

Allowed.

---

# 28. Static in Records

```java
record Employee(int id) {

    static int count;

}
```

Allowed

Instance fields remain final.

---

# 29. Initialization Order

```
Static Variables

↓

Static Block

↓

main()

↓

Object Creation

↓

Instance Variables

↓

Instance Block

↓

Constructor
```

---

# 30. Class Initialization (`<clinit>`)

Compiler combines

```java
static int x = 10;

static {

    System.out.println("Hello");

}
```

into

```
<clinit>()
```

JVM executes it once.

---

# 31. Bytecode

Static field access

```java
Employee.count
```

becomes

```
getstatic
```

Assignment

```
putstatic
```

Static method

```
invokestatic
```

---

# 32. Static and Memory Leaks

Static collections

```java
static List<Object> cache =
        new ArrayList<>();
```

Never cleared

↓

Objects remain reachable

↓

Memory leak

---

# 33. Static and ClassLoaders

Static members belong to a **class loader**.

Different class loaders

↓

Different copies of static variables.

Important in

- Tomcat
- Spring Boot DevTools
- OSGi
- Plugin architectures

---

# 34. Reflection

```java
Field field =
Employee.class.getDeclaredField("count");

field.set(null, 100);
```

Pass

```
null
```

because static fields belong to class.

---

# 35. Best Practices

✔ Use static for shared data.

✔ Prefer static utility methods for stateless operations.

✔ Use `static final` for constants.

✔ Keep static state minimal.

✔ Make utility class constructors private.

✔ Prefer immutable static objects.

✔ Avoid mutable public static fields.

---

# 36. Common Mistakes

### Accessing Instance Members

```java
static void test() {

    System.out.println(age);
}
```

Compilation error.

---

### Using `this`

```java
static void test() {

    System.out.println(this);
}
```

Compilation error.

---

### Assuming Static Methods Are Overridden

```java
Parent p = new Child();

p.show();
```

Calls

```
Parent.show()
```

---

### Mutable Public Static Fields

```java
public static List<String> names =
        new ArrayList<>();
```

Anyone can modify it.

---

### Large Static Collections

Can cause memory leaks if never released.

---

# 37. Interview Questions

## Basic

- What is static?
- Why static methods cannot access instance variables?
- Where are static variables stored?
- Difference between static and instance variables?
- Why is `main()` static?

## Intermediate

- Static block execution order?
- Static nested class?
- Static imports?
- Static synchronization?
- Static final variables?

## Advanced

- What is `<clinit>`?
- Difference between `getstatic` and `putstatic`?
- Static method hiding vs overriding?
- Static variables and ClassLoader?
- Can static cause memory leaks?
- How does JVM initialize static members?
- Compile-time constants vs runtime constants?
- Why are static methods not polymorphic?

---

# 38. Summary

- `static` belongs to the class, not the object.
- Only one copy of a static member exists per class loader.
- Static variables are stored with class metadata, not inside objects.
- Static methods cannot directly access instance members because they have no `this` reference.
- Static blocks execute once during class initialization.
- The compiler generates a `<clinit>()` method for static initialization.
- Static methods are **hidden**, not overridden.
- Excessive mutable static state can introduce memory leaks and concurrency issues.
- Use `static` for shared data, utility methods, constants, and factory methods—not for object-specific state.
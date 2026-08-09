# Constructors in Java

> "A constructor is not a method. It is a special member responsible for object initialization."

---

# Table of Contents

1. Introduction to Constructors
2. Why Constructors Exist
3. Constructor vs Method
4. Constructor Syntax
5. Constructor Execution Flow
6. Default Constructor
7. No-Argument Constructor
8. Parameterized Constructor
9. Multiple Constructors
10. Constructor Overloading
11. Constructor Chaining
12. this() Constructor Call
13. super() Constructor Call
14. Constructor Call Order
15. Object Creation Process (new + constructor)
16. Constructor and Memory Allocation
17. Constructor and JVM Internals
18. Constructor and Object Initialization
19. Instance Initializer Blocks
20. Static Initialization vs Constructor
21. Field Initialization Order
22. Initialization Order Examples
23. Constructor Inheritance Rules
24. Can Constructors be Inherited?
25. Constructor Visibility
26. Private Constructors
27. Singleton using Private Constructor
28. Utility Classes and Private Constructors
29. Protected Constructors
30. Package-Private Constructors
31. Constructor in Abstract Classes
32. Constructors in Final Classes
33. Constructors in Inner Classes
34. Constructors in Anonymous Classes
35. Constructors in Nested Static Classes
36. Constructors in Enum
37. Constructors in Records (Java 16+)
38. Canonical Constructors
39. Compact Constructors
40. Constructor and Reflection API
41. Invoking Constructors via Reflection
42. Constructor Accessibility
43. Constructor and Serialization
44. Constructor during Deserialization
45. Constructor and Cloning
46. Constructor and Object Copying
47. Constructor and Immutable Classes
48. Constructor Validation
49. Defensive Copying in Constructors
50. Constructor Injection (Dependency Injection)
51. Spring Boot Constructor Injection
52. Lombok Constructors
53. Builder Pattern vs Constructors
54. Telescoping Constructor Problem
55. Copy Constructor
56. Copy Constructor vs clone()
57. Deep Copy vs Shallow Copy
58. Factory Method vs Constructor
59. Static Factory Methods
60. Constructor Performance
61. JVM Optimization
62. Constructor and Escape Analysis
63. Common Interview Questions
64. Common Mistakes
65. Best Practices
66. Coding Guidelines
67. Interview Cheat Sheet
68. Frequently Asked Questions
69. Summary

---

# 1. Introduction to Constructors

## Definition

A constructor is a special member of a class that is automatically invoked whenever an object is created.

Its primary responsibility is to initialize the newly created object's state.

Unlike ordinary methods, constructors have no return type and must have exactly the same name as the class.

```java
class Employee {

    Employee() {
        System.out.println("Constructor called");
    }
}
```

```java
Employee e = new Employee();
```

Output

```
Constructor called
```

---

# 2. Why Constructors Exist

Without constructors, every object would need manual initialization after creation.

Bad

```java
Employee e = new Employee();
e.id = 101;
e.name = "John";
```

Good

```java
Employee e = new Employee(101, "John");
```

Benefits

- Ensures objects are never partially initialized.
- Improves readability.
- Maintains class invariants.
- Prevents invalid state.

---

# 3. Constructor vs Method

| Feature | Constructor | Method |
|----------|------------|---------|
| Name | Same as class | Any name |
| Return Type | None | Required |
| Called Automatically | Yes | No |
| Purpose | Initialize object | Perform operation |
| Can be inherited | No | Yes |
| Can be overridden | No | Yes |
| Can be overloaded | Yes | Yes |

---

# 4. Constructor Syntax

```java
class Student {

    Student() {

    }
}
```

Parameterized

```java
class Student {

    Student(int id, String name) {

    }
}
```

---

# 5. Constructor Execution Flow

```text
new Student()

↓

Memory allocated in Heap

↓

Fields initialized to default values

↓

Explicit field initializers executed

↓

Superclass constructor executes

↓

Instance initializer blocks execute

↓

Current constructor body executes

↓

Object reference returned
```

---

# 6. Default Constructor

If no constructor is written by the programmer, the compiler generates one.

```java
class Student {

}
```

Compiler generates

```java
Student() {
    super();
}
```

If any constructor exists, the compiler does NOT generate the default constructor.

---

# 7. No-Argument Constructor

```java
class Student {

    Student() {
        System.out.println("Created");
    }
}
```

---

# 8. Parameterized Constructor

```java
class Student {

    int id;
    String name;

    Student(int id, String name) {
        this.id = id;
        this.name = name;
    }
}
```

---

# 9. Constructor Overloading

```java
class Employee {

    Employee() {}

    Employee(int id) {}

    Employee(int id, String name) {}
}
```

Compiler selects constructor based on arguments.

---

# 10. Constructor Chaining

One constructor calling another constructor.

```java
class Student {

    Student() {
        this(100);
    }

    Student(int id) {

    }
}
```

---

# 11. this()

Calls another constructor of same class.

Must be first statement.

```java
this();
```

```java
this(10);
```

Cannot use

```java
System.out.println();
this();
```

Compilation error.

---

# 12. super()

Calls parent constructor.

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

# 13. Constructor Call Order

```text
GrandParent()

↓

Parent()

↓

Child()
```

---

# 14. Object Creation Process

```java
Student s = new Student();
```

JVM Steps

1. Class loading
2. Class initialization
3. Heap allocation
4. Zero initialization
5. Field initialization
6. Parent constructor
7. Child constructor
8. Return reference

---

# 15. Constructor and JVM

The constructor itself is compiled into

```
<init>()
```

Example

```java
Student()
```

becomes

```
<init>()
```

Static blocks become

```
<clinit>()
```

---

# 16. Constructor and Memory

During construction

Heap

```
Student Object
+----------------+
id = 0
name = null
+----------------+
```

Constructor changes

```
id = 100
name = John
```

---

# 17. Constructor Initialization Order

Example

```java
class Test {

    int a = init();

    {
        System.out.println("Instance Block");
    }

    Test() {
        System.out.println("Constructor");
    }

    int init() {
        System.out.println("Field");
        return 10;
    }
}
```

Output

```
Field
Instance Block
Constructor
```

---

# 18. Private Constructor

Used in

- Singleton
- Utility classes
- Factory Pattern

Example

```java
class Utility {

    private Utility() {

    }
}
```

---

# 19. Singleton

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

# 20. Constructor in Abstract Class

Abstract classes can have constructors.

```java
abstract class Animal {

    Animal() {
        System.out.println("Animal");
    }
}
```

---

# 21. Constructor in Enum

Enums always have private constructors.

```java
enum Day {

    MONDAY,
    TUESDAY;

    Day() {

    }
}
```

---

# 22. Constructors in Records

```java
record Employee(int id, String name) {

}
```

Canonical constructor

```java
record Employee(int id, String name) {

    Employee {
        if (id < 0)
            throw new IllegalArgumentException();
    }
}
```

---

# 23. Reflection

```java
Constructor<Student> c =
Student.class.getDeclaredConstructor();

Student s = c.newInstance();
```

---

# 24. Constructor and Serialization

Normal object creation

Constructor executes.

Deserialization

Constructor DOES NOT execute.

---

# 25. Constructor Injection (Spring)

```java
@Service
class EmployeeService {

    private final EmployeeRepository repo;

    EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }
}
```

Benefits

- Immutable
- Testable
- Recommended by Spring

---

# 26. Copy Constructor

```java
class Employee {

    int id;

    Employee(Employee e) {
        this.id = e.id;
    }
}
```

---

# 27. Builder vs Constructor

Large constructors become unreadable.

Instead

```java
Employee.builder()
        .id(1)
        .name("John")
        .salary(1000)
        .build();
```

---

# 28. Best Practices

✔ Prefer immutable initialization

✔ Validate constructor arguments

✔ Keep constructors lightweight

✔ Avoid heavy business logic

✔ Use constructor injection

✔ Prefer Builder for many parameters

✔ Avoid calling overridable methods inside constructors

✔ Use defensive copies for mutable objects

---

# 29. Common Interview Questions

### Easy

- What is a constructor?
- Can constructor return value?
- Can constructor be final?
- Can constructor be static?
- Can constructor be private?
- Difference between constructor and method?
- Why constructor name equals class name?

### Medium

- Constructor chaining?
- Difference between this() and super()?
- Initialization order?
- Why constructor isn't inherited?
- Why constructor cannot be overridden?
- What happens if parent has no default constructor?

### Advanced

- Explain `<init>` and `<clinit>`.
- How does JVM execute constructors?
- Constructor during serialization?
- Constructor during cloning?
- Reflection constructor invocation?
- Escape analysis and constructor optimization?
- Singleton constructor issues?
- Constructor injection vs field injection?
- Canonical constructor in records?
- Why calling overridable methods in constructors is dangerous?

---

# 30. Summary

- Constructors initialize objects.
- They are not methods.
- JVM compiles them into `<init>()`.
- Every object creation eventually invokes a constructor.
- Constructors support overloading but not overriding.
- Constructors participate in inheritance through `super()`.
- They are central to object-oriented programming and immutable object design.
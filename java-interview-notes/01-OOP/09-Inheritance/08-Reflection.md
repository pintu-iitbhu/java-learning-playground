# Part 11 - Reflection

Reflection is one of Java's most powerful features. It allows a program to inspect and manipulate classes, objects, methods, fields, constructors, annotations, and inheritance information **at runtime**.

Reflection is heavily used by:

- Spring Framework
- Spring Boot
- Hibernate
- JUnit
- Jackson
- Mockito
- CDI
- Dependency Injection Containers
- Serialization Libraries
- ORM Frameworks

Understanding Reflection is essential for senior Java interviews because it explains **how frameworks work internally**.

---

# 76. Class.getSuperclass()

## Definition

`getSuperclass()` returns the immediate superclass of a class.

Signature

```java
public Class<?> getSuperclass()
```

Returns

- Immediate parent class
- `null` if superclass doesn't exist

---

## Example

```java
class Animal {

}

class Dog extends Animal {

}
```

```java
public class Main {

    public static void main(String[] args) {

        Class<?> clazz = Dog.class;

        System.out.println(clazz.getSuperclass());

    }
}
```

Output

```
class Animal
```

---

## Multi-Level Example

```java
class A {

}

class B extends A {

}

class C extends B {

}
```

```java
System.out.println(C.class.getSuperclass());

System.out.println(B.class.getSuperclass());

System.out.println(A.class.getSuperclass());
```

Output

```
class B

class A

class java.lang.Object
```

---

## Object Example

```java
System.out.println(Object.class.getSuperclass());
```

Output

```
null
```

Because Object is the root class.

---

## Traversing Entire Hierarchy

```java
Class<?> clazz = ArrayList.class;

while (clazz != null) {

    System.out.println(clazz.getName());

    clazz = clazz.getSuperclass();
}
```

Output

```
java.util.ArrayList

java.util.AbstractList

java.util.AbstractCollection

java.lang.Object
```

---

## JVM Perspective

Every loaded class stores metadata.

```
Class Metadata

↓

Superclass Pointer

↓

Object
```

`getSuperclass()` simply returns the metadata pointer.

---

# 77. Reflection API

## Definition

Reflection allows inspection and manipulation of program structure during runtime.

Reflection package

```java
java.lang.reflect
```

Contains

- Constructor
- Method
- Field
- Modifier
- Parameter
- RecordComponent
- Proxy
- Array

---

## Getting Class Object

Method 1

```java
Class<?> clazz = String.class;
```

Method 2

```java
String str = "Hello";

Class<?> clazz = str.getClass();
```

Method 3

```java
Class<?> clazz =
        Class.forName("java.lang.String");
```

---

## Inspecting Fields

```java
class Employee {

    private int id;

    String name;
}
```

```java
Field[] fields =
        Employee.class.getDeclaredFields();

for (Field field : fields) {

    System.out.println(field.getName());

}
```

Output

```
id

name
```

---

## Inspecting Methods

```java
Method[] methods =
Employee.class.getDeclaredMethods();

for (Method method : methods) {

    System.out.println(method.getName());

}
```

---

## Inspecting Constructors

```java
Constructor<?>[] constructors =
Employee.class.getDeclaredConstructors();
```

---

## Creating Object Dynamically

```java
Constructor<Employee> constructor =
Employee.class.getDeclaredConstructor();

Employee employee =
constructor.newInstance();
```

---

## Accessing Private Fields

```java
class Employee {

    private int id = 10;
}
```

```java
Employee employee = new Employee();

Field field =
Employee.class.getDeclaredField("id");

field.setAccessible(true);

System.out.println(field.get(employee));
```

Output

```
10
```

---

## Modifying Private Field

```java
field.set(employee, 100);
```

Now

```java
System.out.println(field.get(employee));
```

Output

```
100
```

---

## Invoking Method

```java
Method method =
Employee.class.getDeclaredMethod("print");

method.invoke(employee);
```

---

## Reflection Uses

Reflection is used by

- Spring Dependency Injection
- Hibernate ORM
- Jackson Serialization
- JPA
- Mockito
- JUnit
- Bean Validation

---

## Advantages

- Runtime inspection
- Dynamic object creation
- Framework development
- Plugin systems
- Annotation processing

---

## Disadvantages

- Slower than direct invocation
- Breaks encapsulation
- More difficult to maintain
- Security concerns
- Harder for compiler optimization

---

# 78. instanceof

## Definition

`instanceof` checks whether an object is an instance of a specific class or interface.

Syntax

```java
object instanceof Type
```

Returns

```
true

or

false
```

---

## Basic Example

```java
Animal animal = new Dog();

System.out.println(animal instanceof Dog);

System.out.println(animal instanceof Animal);
```

Output

```
true

true
```

---

## Interface Example

```java
interface Flyable {

}

class Bird implements Flyable {

}
```

```java
Bird bird = new Bird();

System.out.println(
bird instanceof Flyable
);
```

Output

```
true
```

---

## Null Example

```java
Dog dog = null;

System.out.println(dog instanceof Dog);
```

Output

```
false
```

Unlike

```java
dog.getClass();
```

which throws

```
NullPointerException
```

---

## Multiple Levels

```java
class A {

}

class B extends A {

}

class C extends B {

}
```

```java
C c = new C();

System.out.println(c instanceof A);

System.out.println(c instanceof B);

System.out.println(c instanceof C);
```

Output

```
true

true

true
```

---

## Compile-Time Restriction

```java
String s = "Hello";

System.out.println(
s instanceof Integer
);
```

Compilation Error

because

```
String

and

Integer
```

have no inheritance relationship.

---

## Pattern Matching (Java 16+)

```java
Object obj = "Hello";

if (obj instanceof String str) {

    System.out.println(str.length());

}
```

No explicit cast required.

---

## JVM Bytecode

Compiler generates

```
instanceof
```

instruction.

JVM checks

```
Runtime Type

↓

Inheritance Chain

↓

Result
```

---

# 79. getClass()

## Definition

Returns the runtime class of an object.

Signature

```java
public final Class<?> getClass()
```

Defined in

```
java.lang.Object
```

---

## Example

```java
Dog dog = new Dog();

System.out.println(dog.getClass());
```

Output

```
class Dog
```

---

## Runtime Type

```java
Animal animal = new Dog();

System.out.println(animal.getClass());
```

Output

```
class Dog
```

Unlike variables,

`getClass()` uses

```
Runtime Object
```

---

## Class Name

```java
System.out.println(
dog.getClass().getName()
);
```

Output

```
Dog
```

---

## Package Name

```java
dog.getClass().getPackageName();
```

---

## Superclass

```java
dog.getClass().getSuperclass();
```

---

## Methods

```java
dog.getClass().getDeclaredMethods();
```

---

## Fields

```java
dog.getClass().getDeclaredFields();
```

---

## Constructors

```java
dog.getClass().getDeclaredConstructors();
```

---

## Comparing Classes

```java
dog.getClass() == Dog.class
```

Output

```
true
```

---

## getClass() vs instanceof

```java
Animal animal = new Dog();
```

```
animal instanceof Animal
```

↓

```
true
```

```
animal.getClass() == Animal.class
```

↓

```
false
```

Because

```
getClass()

↓

Exact Runtime Class

instanceof

↓

Inheritance Chain
```

---

# 80. isAssignableFrom()

One of the most misunderstood reflection methods.

---

## Definition

Checks whether objects of one type can be assigned to variables of another type.

Signature

```java
boolean isAssignableFrom(Class<?> cls)
```

---

## Basic Example

```java
Animal.class.isAssignableFrom(Dog.class)
```

Result

```
true
```

Meaning

```
Dog

can be assigned to

Animal
```

---

## Reverse

```java
Dog.class.isAssignableFrom(Animal.class)
```

Output

```
false
```

---

## Example

```java
class Animal {

}

class Dog extends Animal {

}
```

```java
System.out.println(

Animal.class.isAssignableFrom(Dog.class)

);

System.out.println(

Dog.class.isAssignableFrom(Animal.class)

);
```

Output

```
true

false
```

---

## Interface Example

```java
interface Flyable {

}

class Bird implements Flyable {

}
```

```java
System.out.println(

Flyable.class.isAssignableFrom(Bird.class)

);
```

Output

```
true
```

---

## Same Class

```java
String.class.isAssignableFrom(String.class)
```

Output

```
true
```

---

## Relationship Diagram

```
Animal

↓

Dog
```

```
Animal.class.isAssignableFrom(Dog.class)

↓

true
```

Because

```
Animal a = new Dog();
```

is valid.

---

## Difference from instanceof

instanceof

```java
animal instanceof Dog
```

Works on

```
Objects
```

---

isAssignableFrom

```java
Animal.class.isAssignableFrom(Dog.class)
```

Works on

```
Class Objects
```

---

## Common Framework Usage

Spring

```java
if (Service.class
    .isAssignableFrom(clazz)) {

}
```

Meaning

```
Is this class a Service?
```

without creating an object.

---

## JVM Perspective

Every Class object stores

```
Superclass

Interfaces

Metadata
```

`isAssignableFrom()`

walks the inheritance graph.

```
Dog

↓

Animal

↓

Object
```

until match is found.

---

# Reflection Comparison

| Method | Works On | Checks | Uses Runtime Object |
|----------|----------|---------|----------------------|
| getClass() | Object | Exact Runtime Type | ✔ |
| instanceof | Object | Inheritance Relationship | ✔ |
| getSuperclass() | Class | Immediate Parent | ❌ |
| isAssignableFrom() | Class | Assignability | ❌ |

---

# getClass() vs instanceof

| Feature | getClass() | instanceof |
|----------|------------|------------|
| Exact Type | ✔ | ❌ |
| Parent Match | ❌ | ✔ |
| Child Match | ❌ | ✔ |
| Null Safe | ❌ | ✔ |
| Runtime | ✔ | ✔ |

---

# instanceof vs isAssignableFrom()

| instanceof | isAssignableFrom() |
|-------------|--------------------|
| Object | Class |
| Runtime Object | Metadata |
| JVM Instruction | Reflection |
| Fast | Slightly Slower |
| Used in Business Logic | Used by Frameworks |

---

# Reflection API Hierarchy

```
Object

↓

Class

↓

Reflection API

↓

Field

Method

Constructor

Parameter

RecordComponent
```

---

# JVM View

```
Heap

↓

Object

↓

Class Pointer

↓

Class Metadata

↓

Reflection API
```

Reflection operates using class metadata stored by the JVM.

---

# Common Mistakes

### Mistake 1

```java
dog.getClass() == Animal.class
```

Returns

```
false
```

Use

```java
instanceof
```

instead.

---

### Mistake 2

```java
null.getClass();
```

Throws

```
NullPointerException
```

---

### Mistake 3

```java
Dog.class.isAssignableFrom(
Animal.class
);
```

Returns

```
false
```

Remember

```
Parent

↓

isAssignableFrom

↓

Child
```

---

### Mistake 4

Using reflection when normal method calls are sufficient.

Reflection should be used only when dynamic behavior is required.

---

# Best Practices

✔ Prefer normal method calls over reflection for application logic.

✔ Use reflection primarily in frameworks, libraries, testing, and tooling.

✔ Cache reflective lookups (`Method`, `Field`, `Constructor`) if invoked repeatedly.

✔ Avoid unnecessary use of `setAccessible(true)`; it bypasses encapsulation and may be restricted in modern Java.

✔ Use `instanceof` for runtime object checks and `isAssignableFrom()` when working with `Class` metadata.

✔ Remember that `getClass()` returns the exact runtime type, while `instanceof` checks compatibility through the inheritance hierarchy.

---

# Interview Questions

## Basic

- What is Reflection?
- What is `Class`?
- Difference between `getClass()` and `Class.forName()`?
- What does `instanceof` do?
- What does `getSuperclass()` return?

---

## Intermediate

- Difference between `instanceof` and `getClass()`?
- Difference between `instanceof` and `isAssignableFrom()`?
- How do you create an object using reflection?
- How do you access private fields?
- How do you invoke methods dynamically?

---

## Advanced

- How does Spring use reflection?
- Why is reflection slower than direct method invocation?
- How does the JVM store class metadata?
- How does `Class.forName()` trigger class loading?
- What is the difference between `getMethods()` and `getDeclaredMethods()`?
- How do modules (Java 9+) affect reflective access?
- How does `Method.invoke()` work internally?
- What are the security implications of reflection?

---

# Key Takeaways

- Reflection enables runtime inspection and manipulation of classes, objects, fields, methods, and constructors.
- `getSuperclass()` returns the **immediate superclass** of a `Class` object.
- `getClass()` returns the **exact runtime class** of an object.
- `instanceof` checks whether an object is compatible with a given class or interface through the inheritance hierarchy.
- `isAssignableFrom()` performs a similar compatibility check using `Class` objects rather than instances.
- Reflection is the foundation of frameworks like Spring, Hibernate, Jackson, JUnit, and Mockito.
- Reflection is powerful but should be used judiciously due to performance, encapsulation, and maintainability considerations.
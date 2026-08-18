# Generic Constructors

## 1. Definition

A **generic constructor** is a constructor that declares its own type parameter(s), independent of whether the class itself is generic.

A constructor can be generic in:

* A generic class
* A non-generic class
* A generic class with constructor-specific type parameters

The important point is:

> **A constructor's type parameter belongs to the constructor, not to the class.**

Example:

```java
class Box<T> {

    private T value;

    public <U> Box(U value) {
        System.out.println("Received: " + value);
    }
}
```

Here:

* `T` belongs to the class `Box<T>`
* `U` belongs only to the constructor `<U> Box(U value)`

---

## 2. Why Does It Exist?

Generic constructors are useful when the constructor needs to accept a type that is **different from the class's type parameter**.

They allow constructors to:

1. Accept different types of input.
2. Perform type-safe conversions or initialization.
3. Work independently from the class's generic type.
4. Support flexible APIs.
5. Introduce type parameters only where they are needed.

For example:

```java
class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }
}
```

The constructor uses the class's `T`.

But sometimes we need:

```java
class Box<T> {

    private T value;

    public <U> Box(U value) {
        // U is independent of T
    }
}
```

Now the constructor can work with a completely different type.

---

## 3. Syntax

### Generic Constructor in a Generic Class

```java
class ClassName<T> {

    public <U> ClassName(U value) {
        // constructor logic
    }
}
```

Example:

```java
class Box<T> {

    private T value;

    public <U> Box(U value) {
        System.out.println(value);
    }
}
```

The syntax is:

```text
class ClassName<T> {
        ↓
    class type parameter

    <U> ClassName(U value)
     ↓
 constructor type parameter
}
```

### Generic Constructor in a Non-Generic Class

A class does not need to be generic for its constructor to be generic.

```java
class Printer {

    public <T> Printer(T value) {
        System.out.println(value);
    }
}
```

Here:

```text
Printer
```

is not generic.

But:

```text
<T> Printer(T value)
```

is a generic constructor.

---

## 4. Basic Example

### Example 1: Generic Constructor in a Non-Generic Class

```java
class Printer {

    public <T> Printer(T value) {
        System.out.println("Value: " + value);
    }
}

public class Main {

    public static void main(String[] args) {

        Printer p1 = new Printer("Hello");
        Printer p2 = new Printer(100);
        Printer p3 = new Printer(10.5);
    }
}
```

Output:

```text
Value: Hello
Value: 100
Value: 10.5
```

The constructor's `T` is inferred independently for each constructor invocation.

---

### Example 2: Generic Constructor in a Generic Class

```java
class Box<T> {

    private T value;

    public <U> Box(U input) {
        System.out.println("Input: " + input);
    }
}

public class Main {

    public static void main(String[] args) {

        Box<String> box = new Box<>(100);
    }
}
```

Here:

```text
T = String
U = Integer
```

These are completely independent type parameters.

Conceptually:

```text
Box<String>
   ↑
   T

new Box<>(100)
          ↑
          U = Integer
```

---

## 5. How It Works

A generic constructor has its own type parameter declaration.

Consider:

```java
class Container<T> {

    public <U> Container(U value) {
        System.out.println(value);
    }
}
```

There are two different type parameters:

```text
Container<T>
          ↑
       class-level

<U> Container(U value)
 ↑
constructor-level
```

They have different scopes.

### Class Type Parameter

```java
T
```

can be used throughout the class:

```java
class Container<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }
}
```

### Constructor Type Parameter

```java
U
```

exists only within the constructor:

```java
class Container<T> {

    public <U> Container(U value) {
        U local = value;
    }
}
```

`U` cannot be directly used by another method:

```java
class Container<T> {

    public <U> Container(U value) {
    }

    public void test(U value) { // ❌
    }
}
```

because `U` is not a class-level type parameter.

---

## 6. Generic Constructor vs Generic Class

These concepts are different.

### Generic Class

```java
class Box<T> {

    private T value;

    Box(T value) {
        this.value = value;
    }
}
```

The class declares:

```java
<T>
```

Therefore every instance is parameterized:

```java
Box<String>
Box<Integer>
Box<Double>
```

---

### Generic Constructor

```java
class Box {

    public <T> Box(T value) {
        System.out.println(value);
    }
}
```

The class itself is not generic.

Only the constructor is generic.

---

### Both Generic Class and Generic Constructor

```java
class Box<T> {

    public <U> Box(U value) {
        System.out.println(value);
    }
}
```

Now there are two independent type parameters:

```text
T → class
U → constructor
```

---

## 7. Generic Constructor Using the Class Type Parameter

A constructor does not need to declare a new type parameter if it only needs the class's type parameter.

```java
class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }
}
```

This is **not a generic constructor**.

The class is generic, but the constructor is not.

The constructor simply uses the class-level `T`.

---

## 8. Generic Constructor with a Different Type

A constructor becomes generic when it declares its own type parameter.

```java
class Box<T> {

    private T value;

    public <U> Box(U input) {
        System.out.println("Input type: " + input.getClass().getSimpleName());
    }
}
```

Usage:

```java
Box<String> box = new Box<>(100);
```

Here:

```text
T = String
U = Integer
```

Notice that the constructor receives an `Integer` while the class is parameterized with `String`.

---

## 9. Generic Constructor with Bounds

Generic constructors can have bounded type parameters.

```java
class Calculator {

    public <T extends Number> Calculator(T value) {
        System.out.println(value.doubleValue());
    }
}
```

Usage:

```java
Calculator c1 = new Calculator(10);
Calculator c2 = new Calculator(10.5);
Calculator c3 = new Calculator(100L);
```

The constructor accepts types that extend `Number`.

Conceptually:

```text
T extends Number
```

means:

```text
Integer
Double
Long
Float
...
```

are valid.

---

## 10. Generic Constructor with Multiple Bounds

A constructor can use multiple bounds.

```java
class Processor {

    public <T extends Number & Comparable<T>> Processor(T value) {
        System.out.println(value);
    }
}
```

The type must:

1. Extend `Number`
2. Implement `Comparable<T>`

For example, numeric wrapper classes such as `Integer` satisfy these requirements.

---

## 11. Generic Constructor and Type Inference

Java can often infer the constructor's type parameter.

```java
class Printer {

    public <T> Printer(T value) {
        System.out.println(value);
    }
}
```

Usage:

```java
new Printer("Hello");
```

The compiler infers:

```text
T = String
```

For:

```java
new Printer(100);
```

the compiler infers:

```text
T = Integer
```

For:

```java
new Printer(10.5);
```

it infers:

```text
T = Double
```

---

## 12. Explicit Constructor Type Arguments

Java also allows explicit type arguments in certain constructor invocations.

Example:

```java
class Box<T> {

    public <U> Box(U value) {
        System.out.println(value);
    }
}
```

You can explicitly specify the constructor type argument using the diamond expression:

```java
Box<String> box = new <Integer>Box<String>(100);
```

Conceptually:

```text
Box<String>
    ↑
class type parameter

<Integer>
    ↑
constructor type parameter
```

This syntax is uncommon in everyday code because Java's type inference usually makes it unnecessary.

Prefer inference unless explicit type arguments improve clarity.

---

## 13. Generic Constructor with Class Generic Type

A generic constructor can use both class-level and constructor-level type parameters.

```java
class Pair<T> {

    private T first;

    public <U> Pair(T first, U second) {
        this.first = first;

        System.out.println("First: " + first);
        System.out.println("Second: " + second);
    }
}
```

Usage:

```java
Pair<String> pair = new Pair<>("Hello", 100);
```

Here:

```text
T = String
U = Integer
```

The constructor works with two different types.

---

## 14. Generic Constructor with Type Conversion

A useful real-world example is converting one representation into another.

```java
class Response<T> {

    private final T data;

    public <U extends T> Response(U data) {
        this.data = data;
    }

    public T getData() {
        return data;
    }
}
```

Example:

```java
Response<Number> response = new Response<>(100);
```

Here:

```text
T = Number
U = Integer
```

Since:

```text
Integer extends Number
```

the constructor is valid.

---

## 15. Generic Constructor vs Generic Method

These are often confused.

### Generic Constructor

```java
class Example {

    public <T> Example(T value) {
    }
}
```

The generic parameter belongs to the constructor.

---

### Generic Method

```java
class Example {

    public <T> void process(T value) {
    }
}
```

The generic parameter belongs to the method.

---

### Both

```java
class Example {

    public <T> Example(T value) {
    }

    public <U> void process(U value) {
    }
}
```

The `T` and `U` are independent.

---

## 16. Generic Constructor in Inheritance

Generic constructors participate normally in inheritance.

```java
class Parent<T> {

    public <U> Parent(U value) {
        System.out.println(value);
    }
}

class Child<T> extends Parent<T> {

    public Child(T value) {
        super(value);
    }
}
```

The parent constructor can have its own generic type parameter.

However, constructors themselves are **not inherited**.

This is an important distinction:

```text
Methods → can be inherited/overridden
Constructors → are not inherited
```

---

## 17. Generic Constructor and Type Erasure

Generic constructors are also subject to Java's **type erasure**.

For example:

```java
class Printer {

    public <T> Printer(T value) {
        System.out.println(value);
    }
}
```

At runtime, generic type information is erased.

Conceptually, the constructor behaves approximately like:

```java
Printer(Object value) {
    System.out.println(value);
}
```

For bounded type parameters:

```java
class Printer {

    public <T extends Number> Printer(T value) {
        System.out.println(value);
    }
}
```

the erased parameter is approximately:

```java
Printer(Number value) {
    System.out.println(value);
}
```

The actual compiler-generated representation can involve additional details, but the important interview concept is:

> Generic type parameters are primarily a compile-time mechanism in Java and are subject to type erasure.

---

## 18. Common Mistakes

### Mistake 1: Thinking a generic class automatically has generic constructors

```java
class Box<T> {

    public Box(T value) {
    }
}
```

This constructor is **not generic**.

Only the class is generic.

---

### Mistake 2: Confusing class-level and constructor-level type parameters

```java
class Box<T> {

    public <U> Box(U value) {
    }
}
```

`T` and `U` are different type parameters.

---

### Mistake 3: Assuming constructor type parameters are available everywhere

```java
class Box<T> {

    public <U> Box(U value) {
    }

    public void print(U value) { // ❌
    }
}
```

`U` only exists within the constructor declaration.

---

### Mistake 4: Using a generic constructor when it is unnecessary

Instead of:

```java
class Box<T> {

    public <U> Box(U value) {
        // ...
    }
}
```

if the constructor only needs `T`, use:

```java
class Box<T> {

    public Box(T value) {
        // ...
    }
}
```

Do not introduce additional type parameters without a reason.

---

## 19. Real-World Usage

Generic constructors are useful when building reusable libraries and APIs.

### Generic Result Object

```java
class Result<T> {

    private final T data;

    public <U extends T> Result(U data) {
        this.data = data;
    }

    public T getData() {
        return data;
    }
}
```

### Generic Container

```java
class Container<T> {

    private T value;

    public <U extends T> Container(U value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}
```

### Builder / Configuration Objects

Generic constructors can also be useful when a configuration object needs to accept different input representations while maintaining a strongly typed API.

---

## 20. Interview Questions

### SDE-1

#### Q1. What is a generic constructor?

A constructor that declares its own type parameter(s).

```java
class Printer {

    public <T> Printer(T value) {
    }
}
```

---

#### Q2. Can a non-generic class have a generic constructor?

Yes.

```java
class Printer {

    public <T> Printer(T value) {
    }
}
```

The class is non-generic, but the constructor is generic.

---

#### Q3. Can a generic class have a non-generic constructor?

Yes.

```java
class Box<T> {

    public Box(T value) {
    }
}
```

The constructor uses the class-level `T`, but does not declare its own type parameter.

---

#### Q4. What is the difference between `T` in a generic class and `<T>` in a constructor?

```java
class Box<T> {

    public <U> Box(U value) {
    }
}
```

`T` belongs to the class, while `U` belongs to the constructor.

---

### SDE-2

#### Q5. Can a generic constructor have a different type parameter from the class?

Yes.

```java
class Box<T> {

    public <U> Box(U value) {
    }
}
```

`T` and `U` are independent.

---

#### Q6. Can a generic constructor have bounded type parameters?

Yes.

```java
class Calculator {

    public <T extends Number> Calculator(T value) {
    }
}
```

---

#### Q7. What is the scope of a constructor's type parameter?

The type parameter is scoped to the constructor declaration.

```java
class Example {

    public <T> Example(T value) {
        T local = value; // valid
    }

    // T cannot be used here
}
```

---

#### Q8. Are constructors inherited?

No.

Constructors are not inherited by subclasses.

---

#### Q9. Are generic constructors affected by type erasure?

Yes. Generic type parameters are erased at compile time according to Java's type-erasure rules.

---

#### Q10. Can a generic constructor use both class-level and constructor-level type parameters?

Yes.

```java
class Pair<T> {

    public <U> Pair(T first, U second) {
    }
}
```

---

### SDE-3

#### Q11. Why would you use a constructor-level type parameter instead of the class-level type parameter?

When the constructor needs to accept a type independent of the type parameter used by the class.

```java
class Box<T> {

    public <U> Box(U value) {
    }
}
```

Here `U` allows constructor-specific type safety without changing the class's `T`.

---

#### Q12. Explain the difference between these two declarations.

```java
class Box<T> {
    Box(T value) {}
}
```

and:

```java
class Box<T> {
    <U> Box(U value) {}
}
```

The first constructor uses the class's type parameter.

The second constructor introduces a completely independent constructor-level type parameter.

---

#### Q13. How does type erasure affect a generic constructor?

Consider:

```java
class Example {

    public <T> Example(T value) {
    }
}
```

The generic parameter `T` is erased, so the runtime representation is conceptually based on `Object`.

For:

```java
<T extends Number>
```

the erased type is approximately `Number`.

---

#### Q14. Can generic constructors participate in method overloading?

Yes, but type erasure can create signature conflicts.

For example, declarations whose parameter types erase to the same signature cannot coexist.

This is an important consequence of Java's generic implementation.

---

#### Q15. Why are constructor-level generics useful in library design?

They allow an API to introduce type parameters only where needed, providing:

* Strong compile-time type checking
* Reusable APIs
* Reduced unnecessary class-level type parameters
* Flexible input types
* Better separation of type responsibilities

---

## 21. Mental Model

Think of a generic class and generic constructor as having **different type-variable scopes**.

```text
class Box<T>
      │
      └── T belongs to the class

public <U> Box(U value)
       │
       └── U belongs to the constructor
```

Therefore:

```text
T → available throughout the class

U → available only inside the constructor
```

A useful mental model is:

```text
Class
  └── Class Type Parameters

Constructor
  └── Constructor Type Parameters
```

The constructor can use both:

```text
Class T
   +
Constructor U
```

but the constructor's `U` does not become a property of the class.

---

## 22. Common Interview Trap

Consider:

```java
class Box<T> {

    public <T> Box(T value) {
        System.out.println(value);
    }
}
```

This is legal.

The constructor's `T` **shadows** the class's `T`.

The two `T`s are different type variables.

Conceptually:

```text
class Box<T>
          ↑
       class T

<U> Box(U value)
 ↑
constructor T if named T
```

Although legal, using the same name is confusing.

Prefer:

```java
class Box<T> {

    public <U> Box(U value) {
    }
}
```

This makes the scopes obvious.

---

## 23. Key Takeaways

1. A generic constructor declares its own type parameter.
2. A class does not need to be generic to have a generic constructor.
3. A generic class can have a non-generic constructor.
4. Class-level and constructor-level type parameters are independent.
5. Constructor type parameters are scoped only to the constructor.
6. Generic constructors can use bounded type parameters.
7. Generic constructors can use multiple type parameters.
8. Generic constructors are subject to type erasure.
9. Constructors are not inherited.
10. Use constructor-level generics when the constructor needs a type independent of the class's type parameter.
11. Avoid unnecessary generic type parameters.
12. Avoid reusing the same type-variable name at different scopes because it can be confusing.

---

## 24. Related Topics

* [Generic Classes](04-Generic-Classes.md)
* [Generic Interfaces](05-Generic-Interfaces.md)
* [Generic Methods](06-Generic-Methods.md)
* [Type Parameters](03-Type-Parameters.md)
* [Bounded Type Parameters](../02-Bounds/01-Upper-Bounded-Type-Parameters.md)
* [Wildcards](../03-Wildcards/01-What-Are-Wildcards.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)
* [Generic Inheritance](../04-Generics-and-Inheritance/05-Generic-Inheritance.md)

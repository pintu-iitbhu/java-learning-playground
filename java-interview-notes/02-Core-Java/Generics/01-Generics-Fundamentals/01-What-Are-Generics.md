# What Are Generics in Java?

## 1. Overview

**Generics** are a feature of Java that allows us to define classes, interfaces, and methods using **type parameters**.

They enable us to write code that:

* Works with different data types.
* Provides compile-time type safety.
* Reduces explicit type casting.
* Makes APIs more reusable.
* Makes the intended type of data explicit in the code.

A simple example:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Rahul");
```

Here:

```text
List<String>
     ↑
  Type argument
```

`String` specifies the type of elements that the `List` is allowed to contain.

---

## 2. The Problem Generics Solve

Before Generics were introduced, Java collections commonly stored objects using the `Object` type.

For example:

```java
List names = new ArrayList();

names.add("Pintu");
names.add("Rahul");
names.add(100);
```

The compiler allows different types to be inserted into the collection.

When retrieving an element, we need to cast it:

```java
String name = (String) names.get(0);
```

This creates several problems.

### Problem 1: Explicit Casting

We have to manually cast objects:

```java
String name = (String) names.get(0);
```

### Problem 2: Runtime Type Errors

Consider:

```java
List names = new ArrayList();

names.add("Pintu");
names.add(100);

String name = (String) names.get(1);
```

The code compiles, but fails at runtime with:

```text
ClassCastException
```

The problem is that the compiler doesn't know what type the collection is supposed to contain.

### Problem 3: Lack of Type Safety

The following code is technically allowed with a raw collection:

```java
List values = new ArrayList();

values.add("Java");
values.add(100);
values.add(10.5);
values.add(true);
```

The collection provides no compile-time guarantee about the types it contains.

---

# 3. The Generic Solution

Generics allow us to explicitly specify the type.

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Rahul");
```

Now this is rejected by the compiler:

```java
names.add(100);
```

The compiler reports a type mismatch because:

```text
List<String>
```

can only accept `String` values.

Retrieval also becomes simpler:

```java
String name = names.get(0);
```

No explicit cast is required.

---

# 4. Generic Type Syntax

The general syntax is:

```java
ClassName<Type>
```

Example:

```java
List<String>
List<Integer>
List<Double>
List<Employee>
```

The type inside `< >` is called a **type argument**.

For example:

```java
List<String>
```

has:

```text
List   → Generic type
String → Type argument
```

---

# 5. Type Parameter vs Type Argument

These two terms are important and are often confused.

Consider:

```java
class Box<T> {
    private T value;
}
```

Here:

```text
T
```

is a **type parameter**.

It represents a type that will be supplied later.

When we create:

```java
Box<String> box;
```

`String` is the **type argument**.

Therefore:

```text
T       → Type parameter
String  → Type argument
```

### Another example

```java
class Pair<K, V> {
    private K key;
    private V value;
}
```

`K` and `V` are type parameters.

```java
Pair<String, Integer>
```

Here:

```text
String  → Type argument for K
Integer → Type argument for V
```

---

# 6. Simple Generic Example

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

We can now create different versions of the same class:

```java
Box<String> stringBox = new Box<>();

stringBox.set("Java");

String value = stringBox.get();
```

And:

```java
Box<Integer> integerBox = new Box<>();

integerBox.set(100);

Integer value = integerBox.get();
```

The same `Box` class works with different types.

Conceptually:

```text
             Box<T>
               |
       +-------+-------+
       |               |
 Box<String>      Box<Integer>
       |               |
   String data      Integer data
```

---

# 7. Generics Provide Compile-Time Type Safety

One of the biggest advantages of Generics is **compile-time type checking**.

Example:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Rahul");
```

This is valid.

But:

```java
names.add(100);
```

is rejected during compilation.

The compiler catches the problem before the program runs.

This is fundamentally different from relying on runtime casts.

---

# 8. Generics Reduce Casting

Without Generics:

```java
List names = new ArrayList();

names.add("Pintu");

String name = (String) names.get(0);
```

With Generics:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");

String name = names.get(0);
```

Generics allow the compiler to know that:

```java
names.get(0)
```

returns a `String`.

Therefore, the explicit cast is unnecessary.

---

# 9. Generics Improve API Design

Compare these two APIs.

### Without Generics

```java
class Repository {

    Object findById(long id) {
        // ...
        return null;
    }
}
```

The caller needs to cast:

```java
User user = (User) repository.findById(10);
```

### With Generics

```java
class Repository<T> {

    T findById(long id) {
        // ...
        return null;
    }
}
```

Usage:

```java
Repository<User> repository = new Repository<>();

User user = repository.findById(10);
```

The generic API communicates its intended type directly.

---

# 10. Generics Enable Code Reuse

Without Generics, we might need separate classes:

```java
class StringBox {
    private String value;
}

class IntegerBox {
    private Integer value;
}

class EmployeeBox {
    private Employee value;
}
```

Generics allow us to create one reusable abstraction:

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Then:

```java
Box<String>
Box<Integer>
Box<Employee>
```

The implementation is reused while maintaining type safety.

---

# 11. Generics Are Not Limited to Collections

A common misconception is:

> "Generics are only for Collections."

They are not.

Generics can be used with:

### Classes

```java
class Box<T> {
}
```

### Interfaces

```java
interface Repository<T> {
}
```

### Methods

```java
static <T> T identity(T value) {
    return value;
}
```

### Constructors

```java
class Box<T> {

    Box(T value) {
    }
}
```

### Collections

```java
List<String>
Map<String, Integer>
Set<Employee>
```

---

# 12. Generic Programming Mental Model

A useful way to think about Generics is:

> **Write the logic once, but allow the caller to specify the type.**

For example:

```java
class Box<T> {
    T value;
}
```

`Box` doesn't need to know whether `T` is:

```text
String
Integer
Employee
Order
Payment
User
```

The caller decides.

```java
Box<String>
Box<Integer>
Box<Employee>
```

The generic type parameter acts as a **placeholder for a type**.

---

# 13. Generics vs Object

A common interview question is:

> Why not simply use `Object` instead of Generics?

Consider:

```java
class Box {

    private Object value;

    public void set(Object value) {
        this.value = value;
    }

    public Object get() {
        return value;
    }
}
```

Usage:

```java
Box box = new Box();

box.set("Java");

String value = (String) box.get();
```

The problem is that the compiler doesn't know that the `Box` is intended to contain a `String`.

Someone could do:

```java
box.set(100);
```

and the compiler would allow it.

With Generics:

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Usage:

```java
Box<String> box = new Box<>();

box.set("Java");

// box.set(100); // Compile-time error
```

Generics therefore provide **stronger compile-time guarantees** than using `Object`.

---

# 14. Generics vs Casting

### Using Object

```java
Object value = "Java";

String text = (String) value;
```

The programmer is responsible for ensuring the cast is correct.

### Using Generics

```java
Box<String> box = new Box<>();

String text = box.get();
```

The compiler already knows the expected type.

This shifts type checking from:

```text
Runtime
```

to:

```text
Compile time
```

---

# 15. Generic Type Does Not Mean Runtime Type

This distinction becomes important when studying advanced Generics.

Consider:

```java
List<String> names = new ArrayList<>();
```

It is tempting to think that Java creates a completely different runtime class called:

```text
List<String>
```

But Java's Generics are implemented primarily through **type erasure**.

At runtime, generic type arguments such as `String` are generally not available in the same way they are at compile time.

For example:

```java
List<String>
List<Integer>
```

are both represented by the same underlying `List` implementation at runtime.

We will study this in detail later in:

```text
05-Type-Erasure/
```

Do not try to memorize the internals yet.

The important distinction is:

```text
Compile time
    ↓
Generic type information is used heavily

Runtime
    ↓
Type erasure limits what generic type information remains
```

---

# 16. Generics and Primitive Types

Generics work with reference types, not primitive types.

This is invalid:

```java
List<int> numbers;
```

Use the wrapper type:

```java
List<Integer> numbers;
```

Similarly:

```java
List<double>   // ❌
List<Double>   // ✅

List<boolean>  // ❌
List<Boolean>  // ✅

List<char>     // ❌
List<Character> // ✅
```

Java's autoboxing/unboxing makes these convenient to use:

```java
List<Integer> numbers = new ArrayList<>();

numbers.add(10);

int value = numbers.get(0);
```

The conversion between:

```text
int ↔ Integer
```

is handled through autoboxing/unboxing.

We will cover the interaction between Generics and primitive types in more detail later.

---

# 17. Naming Conventions

Java has conventional names for type parameters.

Common conventions include:

```text
T → Type
E → Element
K → Key
V → Value
N → Number
R → Result
S → State
U → Another type
```

Examples:

```java
class Box<T> {
}
```

```java
interface List<E> {
}
```

```java
interface Map<K, V> {
}
```

```java
interface Function<T, R> {
}
```

These names are conventions, not language requirements.

This is technically valid:

```java
class Box<Something> {
}
```

However, conventional names make generic APIs easier to understand.

---

# 18. Common Mistakes

### Mistake 1: Thinking Generics are only for Collections

Generics can be used with:

```text
Classes
Interfaces
Methods
Constructors
Collections
APIs
Functional interfaces
```

---

### Mistake 2: Confusing Type Parameters and Type Arguments

```java
class Box<T> {
}
```

`T` is a type parameter.

```java
Box<String>
```

`String` is a type argument.

---

### Mistake 3: Assuming Generics Are Runtime Polymorphism

Generics primarily provide **compile-time type abstraction and safety**.

They are not a replacement for inheritance or runtime polymorphism.

---

### Mistake 4: Thinking `Object` and Generics Are Equivalent

They are not.

Generics provide stronger compile-time type checking:

```java
Box<String>
```

is more type-safe than:

```java
Box
```

where values are stored as `Object`.

---

# 19. Real-World Backend Examples

Generics are heavily used in backend Java development.

### Repository

```java
interface Repository<T, ID> {

    T findById(ID id);

    void save(T entity);

    void delete(ID id);
}
```

Possible implementations:

```java
Repository<User, Long>
Repository<Order, Long>
Repository<Payment, UUID>
```

---

### API Response

```java
class ApiResponse<T> {

    private T data;
    private String message;

    public T getData() {
        return data;
    }
}
```

Usage:

```java
ApiResponse<User> response;
ApiResponse<List<User>> response;
ApiResponse<Payment> response;
```

---

### Cache

```java
class Cache<K, V> {

    private final Map<K, V> data = new HashMap<>();

    public void put(K key, V value) {
        data.put(key, value);
    }

    public V get(K key) {
        return data.get(key);
    }
}
```

Usage:

```java
Cache<String, User> userCache;
Cache<Long, Payment> paymentCache;
```

This is particularly useful when designing reusable backend libraries.

---

# 20. SDE-1 Interview Questions

### Q1. What are Generics in Java?

Generics allow classes, interfaces, and methods to operate on parameterized types while providing compile-time type safety.

---

### Q2. Why were Generics introduced?

Primarily to:

* Provide compile-time type safety.
* Reduce explicit casting.
* Improve code reuse.
* Make APIs more expressive.
* Reduce runtime `ClassCastException` caused by incorrect casts.

---

### Q3. What is a type parameter?

A type parameter is a placeholder for a type.

Example:

```java
class Box<T> {
}
```

Here `T` is the type parameter.

---

### Q4. What is a type argument?

The actual type supplied to a generic type.

```java
Box<String>
```

Here `String` is the type argument.

---

### Q5. Can Generics use primitive types?

No.

```java
List<int> // ❌
```

Wrapper types must be used:

```java
List<Integer> // ✅
```

---

# 21. SDE-2 Interview Questions

### Q1. Why are Generics better than using Object?

Because Generics provide compile-time type checking and eliminate many explicit casts.

---

### Q2. Are Generics implemented at runtime?

Java uses type erasure for Generics, meaning much of the generic type information is removed during compilation.

---

### Q3. What is the relationship between Generics and type safety?

Generics allow the compiler to verify that operations are performed with compatible types before the program executes.

---

### Q4. Are `List<String>` and `List<Object>` related through inheritance?

No.

Java Generics are invariant.

```java
List<String> strings = new ArrayList<>();

// List<Object> objects = strings; // ❌
```

Variance will be covered separately.

---

# 22. SDE-3 Interview Questions

At SDE-3 level, you should be able to discuss:

1. Why did Java choose type erasure?
2. What are the consequences of type erasure?
3. How do Generics maintain backward compatibility?
4. What is heap pollution?
5. What are bridge methods?
6. Why are Java Generics invariant?
7. How do wildcards provide controlled variance?
8. What are the limitations of Java's generic type system?
9. How would you design a reusable type-safe Java API?
10. How do the generic signatures of Java's standard APIs leverage variance?

These topics will be covered in the later sections of this module.

---

# 23. Key Takeaways

Remember these points:

```text
1. Generics provide parameterized types.

2. They provide compile-time type safety.

3. They reduce explicit casting.

4. They improve code reuse.

5. T is a type parameter.

6. String in Box<String> is a type argument.

7. Generics are not limited to Collections.

8. Generics work with reference types, not primitives.

9. Generics are different from using Object.

10. Java implements Generics primarily through type erasure.

11. Java Generics are invariant.

12. Wildcards provide a mechanism for expressing variance.
```

---

# 24. Mental Model

The simplest mental model to remember is:

```text
                    GENERICS
                       │
             "What type are we
              working with?"
                       │
              Type Parameter
                   <T>
                       │
          ┌────────────┼────────────┐
          ↓            ↓            ↓
       Class        Method       Interface
          │            │            │
       Box<T>       <T> T        Repo<T>
                       │
                       ↓
              Type Argument
                   String
                       │
                       ↓
              Compile-time
               type safety
```

The core idea is:

> **Generics let us parameterize code by type.**

Instead of writing separate implementations for different types, we write one implementation and allow the type to be supplied by the caller.

---

# 25. Related Topics

Continue with:

```text
02-Why-Generics.md
03-Type-Parameters.md
04-Generic-Classes.md
05-Generic-Interfaces.md
06-Generic-Methods.md
07-Generic-Constructors.md
08-Multiple-Type-Parameters.md
09-Type-Safety.md
```

The next important distinction to understand is **why Java needed Generics in the first place and what problems existed before Java 5**, which we will cover in `02-Why-Generics.md`.

# Type Parameters in Java

## 1. Overview

A **type parameter** is a placeholder for a type that is supplied when a generic class, interface, method, or constructor is used.

The simplest example is:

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

Here:

```text
T
```

is a **type parameter**.

It represents an unknown type that will be specified later.

For example:

```java
Box<String> stringBox = new Box<>();
Box<Integer> integerBox = new Box<>();
```

Conceptually:

```text
Box<T>
  |
  +---- Box<String>
  |
  +---- Box<Integer>
  |
  +---- Box<User>
```

The same generic definition can therefore be used with different types.

---

# 2. Type Parameter vs Type Argument

This distinction is fundamental.

Consider:

```java
class Box<T> {
}
```

`T` is the **type parameter**.

Now:

```java
Box<String> box;
```

`String` is the **type argument**.

Therefore:

```text
Generic declaration:

Box<T>
    ↑
Type parameter


Generic usage:

Box<String>
     ↑
Type argument
```

### Another example

```java
class Pair<K, V> {
}
```

`K` and `V` are type parameters.

When we write:

```java
Pair<String, Integer>
```

then:

```text
K → String
V → Integer
```

`String` and `Integer` are type arguments.

### Interview Rule

> **Parameters are declared; arguments are supplied.**

The same terminology is used outside Generics:

```text
Method parameter → declared in method
Method argument  → supplied when method is called

Type parameter   → declared in generic definition
Type argument    → supplied when generic type is used
```

---

# 3. Basic Syntax

A generic type parameter is declared inside angle brackets:

```java
<T>
```

Example:

```java
class Box<T> {
}
```

For multiple parameters:

```java
class Pair<K, V> {
}
```

For a generic method:

```java
static <T> T identity(T value) {
    return value;
}
```

For a generic interface:

```java
interface Repository<T> {
}
```

The declaration determines where the type parameter can be used.

---

# 4. Type Parameters Are Placeholders

Think of a type parameter as a variable, but for a **type**.

For example:

```java
class Box<T> {

    private T value;
}
```

You can think of:

```text
T
```

as:

```text
"Some type chosen by the caller"
```

If the caller chooses:

```java
Box<String>
```

then `T` represents `String`.

If the caller chooses:

```java
Box<Integer>
```

then `T` represents `Integer`.

Conceptually:

```text
Box<T>

T = String
    ↓
Box<String>

T = Integer
    ↓
Box<Integer>
```

This is not textual substitution. Java's compiler uses Generic type information according to the Java type system.

---

# 5. Type Parameters in Generic Classes

A class can declare one or more type parameters.

Example:

```java
class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}
```

Usage:

```java
Box<String> stringBox = new Box<>("Java");

Box<Integer> integerBox = new Box<>(100);
```

The type parameter `T` is available throughout the instance portion of the class.

It can be used for:

```text
Fields
Method parameters
Method return types
Constructor parameters
Local declarations
```

Example:

```java
class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}
```

---

# 6. Type Parameters in Generic Interfaces

Interfaces can also declare type parameters.

```java
interface Repository<T> {

    T findById(long id);

    void save(T entity);
}
```

A concrete implementation can specify the type:

```java
class UserRepository implements Repository<User> {

    @Override
    public User findById(long id) {
        return null;
    }

    @Override
    public void save(User user) {
        // ...
    }
}
```

Here:

```text
Repository<T>
      ↓
Repository<User>
      ↓
T = User
```

The type parameter creates a relationship between the methods of the interface.

---

# 7. Type Parameters in Generic Methods

A method can declare its own type parameter.

Example:

```java
public static <T> T identity(T value) {
    return value;
}
```

The `<T>` before the return type declares the type parameter.

```text
public static <T> T identity(T value)
             ↑
      Type parameter declaration
```

Here `T` appears in two places:

```java
<T> T identity(T value)
 ↑  ↑          ↑
 |  |          |
 |  return     parameter
 |
 declaration
```

Usage:

```java
String value = identity("Java");

Integer number = identity(100);
```

The compiler can infer the appropriate type.

---

# 8. Type Parameters in Constructors

A generic class can use its class-level type parameter in a constructor.

```java
class Box<T> {

    private T value;

    Box(T value) {
        this.value = value;
    }
}
```

Usage:

```java
Box<String> box = new Box<>("Java");
```

Here `T` is the class's type parameter.

A constructor can also declare its **own** type parameter. That is a different concept and will be covered in the Generic Constructors section.

---

# 9. Common Type Parameter Names

Java developers generally follow conventional names for type parameters.

| Name | Common Meaning |
| ---- | -------------- |
| `T`  | Type           |
| `E`  | Element        |
| `K`  | Key            |
| `V`  | Value          |
| `N`  | Number         |
| `R`  | Result         |
| `S`  | State          |
| `U`  | Another type   |
| `P`  | Parameter      |

Examples from the Java ecosystem include:

```java
class Box<T>
```

```java
interface List<E>
```

```java
interface Map<K, V>
```

```java
interface Function<T, R>
```

The names themselves have **no special meaning to the compiler**.

This:

```java
class Box<T> {
}
```

and:

```java
class Box<Value> {
}
```

are both legal.

The conventional names simply improve readability.

---

# 10. `T` Does Not Mean "Type" to the Compiler

This is an important clarification.

Java does not treat `T` specially.

These are equivalent from the language's perspective:

```java
class Box<T> {
}
```

and:

```java
class Box<MyType> {
}
```

and:

```java
class Box<Something> {
}
```

`T` is simply an identifier chosen by the programmer.

The convention:

```text
T = Type
```

is for human readability.

---

# 11. Multiple Type Parameters

A generic class can declare multiple type parameters.

Example:

```java
class Pair<K, V> {

    private K key;
    private V value;

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }
}
```

Usage:

```java
Pair<String, Integer> pair =
        new Pair<>("Age", 25);
```

The mapping is:

```text
K → String
V → Integer
```

Therefore:

```text
getKey()   → String
getValue() → Integer
```

---

# 12. Type Parameters Can Represent Different Types

There is no requirement that different type parameters represent different types.

For example:

```java
Pair<String, Integer>
```

means:

```text
K → String
V → Integer
```

But this is also valid:

```java
Pair<String, String>
```

meaning:

```text
K → String
V → String
```

And:

```java
Pair<Integer, Integer>
```

means:

```text
K → Integer
V → Integer
```

Each type parameter represents an independent type position.

---

# 13. Type Parameter Scope

A type parameter has a specific **scope** based on where it is declared.

For a generic class:

```java
class Box<T> {

    T value;

    T getValue() {
        return value;
    }
}
```

`T` belongs to the class declaration and can be used throughout the class's relevant declaration scope.

For a generic method:

```java
static <T> T identity(T value) {
    return value;
}
```

`T` belongs to that method.

It cannot automatically be used elsewhere:

```java
class Example {

    static <T> T identity(T value) {
        return value;
    }

    // T value; // ❌ T is not declared here
}
```

The important rule is:

> A type parameter is only available within the scope where it is declared.

---

# 14. Class-Level Type Parameter

Consider:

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

Here `T` belongs to the class.

Every instance of the parameterized type uses a particular type argument.

```java
Box<String> stringBox;
Box<Integer> integerBox;
```

Conceptually:

```text
Box<String>
    T → String

Box<Integer>
    T → Integer
```

---

# 15. Method-Level Type Parameter

A method can introduce its own type parameter.

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }
}
```

The class itself is not generic.

Only the method is generic.

This is valid:

```java
String text = Utility.identity("Java");

Integer number = Utility.identity(100);
```

The type parameter `T` exists for the method invocation.

---

# 16. Class Type Parameter vs Method Type Parameter

This is an important interview distinction.

Consider:

```java
class Box<T> {

    public T get() {
        return null;
    }

    public <U> U convert(U value) {
        return value;
    }
}
```

There are two different type parameters:

```text
T → class-level type parameter
U → method-level type parameter
```

They have independent scopes.

For:

```java
Box<String> box;
```

the class-level mapping is:

```text
T → String
```

But when calling:

```java
Integer value = box.convert(100);
```

the method-level mapping is:

```text
U → Integer
```

---

# 17. Shadowing Type Parameter Names

A method can declare a type parameter with the same name as a class-level type parameter.

For example:

```java
class Example<T> {

    private T value;

    public <T> T process(T value) {
        return value;
    }
}
```

This is legal.

However, the method's `T` **shadows** the class's `T` within the method.

That means these two `T`s are not the same type parameter.

Conceptually:

```text
class T
   ↓
class Example<T>

method T
   ↓
<T> T process(T value)
```

This is legal but generally poor naming because it creates unnecessary confusion.

Prefer:

```java
class Example<T> {

    public <U> U process(U value) {
        return value;
    }
}
```

This makes the distinction clear.

---

# 18. Type Parameters Can Have Bounds

A type parameter can be restricted using a bound.

Example:

```java
class Box<T extends Number> {

    private T value;
}
```

Now `T` cannot be an arbitrary type.

It must be a subtype of `Number`.

Valid:

```java
Box<Integer>
Box<Double>
Box<Long>
```

Invalid:

```java
// Box<String> // ❌
```

The syntax:

```java
<T extends Number>
```

is called an **upper bound**.

Bounds will be covered in depth in the later `Bounds` section.

---

# 19. Type Parameters and Interfaces

A type parameter can also have an interface bound.

```java
class SortedBox<T extends Comparable<T>> {

    private T value;
}
```

Now `T` must implement:

```java
Comparable<T>
```

For example:

```java
SortedBox<String>
SortedBox<Integer>
```

because both types implement `Comparable`.

This allows the generic class to safely use operations guaranteed by the bound.

---

# 20. Multiple Bounds

A type parameter can have multiple bounds.

Example:

```java
<T extends Number & Comparable<T>>
```

This means:

```text
T must:
    ↓
extend Number
AND
implement Comparable<T>
```

Example:

```java
class NumericValue<T extends Number & Comparable<T>> {

    private T value;
}
```

The class can now rely on both:

```text
Number behavior
+
Comparable behavior
```

The exact rules for multiple bounds will be covered separately.

---

# 21. Type Parameters Are Compile-Time Constructs

Type parameters primarily exist to provide information to the Java compiler.

Example:

```java
List<String> names = new ArrayList<>();
```

The compiler knows:

```text
names contains String
```

Therefore:

```java
String name = names.get(0);
```

does not require an explicit cast.

However, because Java uses type erasure, the generic type argument does not behave as a fully reified runtime type.

This becomes important when studying:

```text
Type Erasure
Generic Arrays
instanceof
Reflection
Bridge Methods
Heap Pollution
```

---

# 22. Type Parameter Naming Does Not Affect Type Identity

Consider:

```java
class Box<T> {
}
```

and:

```java
class AnotherBox<E> {
}
```

`T` and `E` do not have any predefined relationship.

Similarly:

```java
class Box<T> {
}
```

does not mean:

```text
T must be a class named Type
```

It means:

```text
T is a placeholder for a type.
```

The compiler uses the declared type parameter and its bounds to enforce type relationships.

---

# 23. Type Parameters vs `Object`

A type parameter is not simply another spelling for `Object`.

Compare:

```java
class Box<T> {

    T get() {
        return null;
    }
}
```

with:

```java
class ObjectBox {

    Object get() {
        return null;
    }
}
```

With:

```java
Box<String>
```

the compiler knows that:

```java
get()
```

returns `String`.

With:

```java
ObjectBox
```

the return type is only:

```java
Object
```

and the caller must cast:

```java
String value = (String) box.get();
```

The type parameter preserves the relationship between the input and output types.

---

# 24. Generic Type Parameters Preserve Relationships

Consider:

```java
static <T> T identity(T value) {
    return value;
}
```

The important thing isn't simply that `T` represents some type.

The method establishes a relationship:

```text
input type
    ↓
    T
    ↓
output type
    ↓
    T
```

Therefore:

```java
String result = identity("Java");
```

means:

```text
T = String
```

and:

```java
Integer result = identity(100);
```

means:

```text
T = Integer
```

This relationship is one of the most powerful aspects of Generic type parameters.

---

# 25. Generic Parameters vs Wildcards

These concepts are related but different.

A type parameter:

```java
<T>
```

introduces a named type that can be referenced within a declaration.

A wildcard:

```java
<?>
```

represents an unknown type.

For example:

```java
<T> void process(List<T> list)
```

and:

```java
void process(List<?> list)
```

are not identical.

With `<T>`, we have a named type that can be referenced:

```java
<T> void copy(List<T> source, List<T> target)
```

The same `T` establishes a relationship between the two lists.

With:

```java
void process(List<?> list)
```

we only care that the list contains some unknown type.

This distinction becomes extremely important when learning wildcards.

---

# 26. Example: Named Type Relationship

Consider:

```java
static <T> void copy(
        List<T> source,
        List<T> target
) {
    target.addAll(source);
}
```

The same type parameter `T` appears in both arguments.

This creates a relationship:

```text
source → List<T>
target → List<T>
```

For example:

```java
List<String> source = new ArrayList<>();
List<String> target = new ArrayList<>();

copy(source, target);
```

The compiler can infer:

```text
T = String
```

---

# 27. Generic Method with Multiple Type Parameters

A method can declare multiple type parameters.

```java
static <K, V> Pair<K, V> createPair(
        K key,
        V value
) {
    return new Pair<>(key, value);
}
```

Usage:

```java
Pair<String, Integer> pair =
        createPair("Age", 25);
```

The compiler infers:

```text
K → String
V → Integer
```

The type parameters establish relationships between:

```text
method arguments
+
return type
```

---

# 28. Type Inference

Java can often determine type arguments automatically.

Example:

```java
static <T> T identity(T value) {
    return value;
}
```

Instead of:

```java
String value = Utility.<String>identity("Java");
```

we normally write:

```java
String value = Utility.identity("Java");
```

The compiler infers:

```text
T = String
```

Similarly:

```java
Integer value = Utility.identity(100);
```

results in:

```text
T = Integer
```

Type inference is a major part of modern Java Generics.

---

# 29. Diamond Operator and Type Parameters

The diamond operator:

```java
<>
```

allows Java to infer type arguments on the right-hand side.

Instead of:

```java
List<String> names =
        new ArrayList<String>();
```

we normally write:

```java
List<String> names =
        new ArrayList<>();
```

The compiler infers:

```text
ArrayList<String>
```

from the target type.

The diamond operator is therefore closely related to Generic type inference.

---

# 30. Generic Type Parameter Hierarchy

A useful mental model is:

```text
Generic Declaration
       |
       +------------------+
       |                  |
       ↓                  ↓
Type Parameter        Type Parameter
    <T>                   <K,V>
       |                     |
       ↓                     ↓
 Type Argument           Type Arguments
  <String>             <String,Integer>
```

For methods:

```text
Generic Method
      |
      ↓
<T> T method(T value)
      |
      ↓
Type inference
      |
      ↓
T = String
```

---

# 31. Common Mistakes

## Mistake 1: Calling `T` a Type Argument

Incorrect:

```java
class Box<T> {
}
```

`T` is a **type parameter**.

Correct:

```java
Box<String>
```

`String` is the **type argument**.

---

## Mistake 2: Thinking `T` Is a Special Keyword

`T` is not a Java keyword.

This is legal:

```java
class Box<MyType> {
}
```

But conventional names are preferred.

---

## Mistake 3: Assuming Two `T`s Are Always the Same

Consider:

```java
class Example<T> {

    <T> T method(T value) {
        return value;
    }
}
```

The class `T` and method `T` are different type parameters.

---

## Mistake 4: Confusing Type Parameters with Variables

This:

```java
<T>
```

is a type parameter.

This:

```java
T value;
```

is a variable declaration using that type parameter.

The first introduces the type; the second uses it.

---

# 32. Interview Questions — SDE-1

### Q1. What is a type parameter?

A type parameter is a placeholder representing a type in a generic class, interface, method, or constructor.

Example:

```java
class Box<T> {
}
```

Here `T` is the type parameter.

---

### Q2. What is the difference between a type parameter and a type argument?

A type parameter is declared in the generic definition:

```java
class Box<T>
```

A type argument is supplied when using it:

```java
Box<String>
```

---

### Q3. What are common Generic type parameter names?

Common conventions include:

```text
T → Type
E → Element
K → Key
V → Value
N → Number
R → Result
```

---

### Q4. Is `T` a Java keyword?

No.

It is simply a conventional identifier used for a type parameter.

---

# 33. Interview Questions — SDE-2

### Q1. Can a class and method have separate type parameters?

Yes.

```java
class Box<T> {

    public <U> U convert(U value) {
        return value;
    }
}
```

`T` belongs to the class and `U` belongs to the method.

---

### Q2. Can a generic method exist inside a non-generic class?

Yes.

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }
}
```

The class does not need to be generic.

---

### Q3. Can a generic method have multiple type parameters?

Yes.

```java
static <K, V> Pair<K, V> create(K key, V value) {
    return new Pair<>(key, value);
}
```

---

### Q4. Why use `<T>` instead of `Object`?

Because a type parameter can preserve relationships between input, output, fields, and method parameters while providing compile-time type safety.

---

# 34. Interview Questions — SDE-3

At SDE-3 level, be prepared to discuss:

1. What is the scope of a type parameter?
2. How does a class-level type parameter differ from a method-level type parameter?
3. What happens when a method shadows a class-level type parameter?
4. How does type inference determine Generic type arguments?
5. How do type parameter bounds affect the available operations?
6. How are multiple bounds represented?
7. What is the difference between a named type parameter and a wildcard?
8. Why does `List<T>` establish a stronger relationship than `List<?>`?
9. How does type erasure affect type parameters?
10. How does Generic type inference interact with target typing?

---

# 35. Practical Backend Example

Consider designing a generic cache:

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
Cache<Long, User> userCache = new Cache<>();

userCache.put(101L, new User());

User user = userCache.get(101L);
```

The type parameters establish these relationships:

```text
K → Long
V → User

put(Long, User)
get(Long) → User
```

Another cache can use:

```java
Cache<String, Payment>
```

without changing the implementation.

This demonstrates why Generic type parameters are so useful for reusable backend components.

---

# 36. Mental Model

Think of a type parameter as a **type-level placeholder**.

```text
              Generic Definition
                     │
                     ↓
                  Box<T>
                     │
                     │
            "T is some type"
                     │
          ┌──────────┼──────────┐
          ↓          ↓          ↓
      String      Integer      User
          │          │          │
          ↓          ↓          ↓
    Box<String> Box<Integer> Box<User>
```

For multiple parameters:

```text
Pair<K, V>
    │   │
    │   └──── Value type
    └──────── Key type

Pair<String, Integer>
        │          │
        ↓          ↓
        K          V
     String      Integer
```

---

# 37. Key Takeaways

```text
1. A type parameter is a placeholder for a type.

2. Type parameters are declared using < >.

3. T is a convention, not a keyword.

4. Type parameters can be declared by classes, interfaces,
   methods, and constructors.

5. Type parameters can have bounds.

6. A generic declaration contains type parameters.

7. A generic usage provides type arguments.

8. Type parameters can establish relationships between
   multiple parameters and return types.

9. Class-level and method-level type parameters can be independent.

10. Type parameters have a defined scope.

11. Multiple type parameters are supported.

12. Java can often infer type arguments automatically.

13. Type parameters are different from wildcards.

14. Generics provide compile-time type relationships.

15. Type erasure affects how Generic information behaves at runtime.
```

---

# 38. Quick Revision

### Type Parameter

```java
class Box<T> {
}
```

`T` → type parameter.

### Type Argument

```java
Box<String>
```

`String` → type argument.

### Multiple Type Parameters

```java
class Pair<K, V> {
}
```

### Generic Method

```java
static <T> T identity(T value) {
    return value;
}
```

### Bounded Type Parameter

```java
<T extends Number>
```

### Multiple Bounds

```java
<T extends Number & Comparable<T>>
```

### Conventional Names

```text
T → Type
E → Element
K → Key
V → Value
N → Number
R → Result
```

### Most Important Rule

> **A type parameter is declared; a type argument is supplied.**

---

# 39. Next Topic

```text
01-Generics-Fundamentals/
├── 01-What-Are-Generics.md
├── 02-Why-Generics.md
├── 03-Type-Parameters.md
└── 04-Generic-Classes.md
```

The next topic, **Generic Classes**, will build directly on type parameters and cover how classes become parameterized, how instances behave with different type arguments, generic fields/methods, diamond syntax, inheritance, and common design patterns.

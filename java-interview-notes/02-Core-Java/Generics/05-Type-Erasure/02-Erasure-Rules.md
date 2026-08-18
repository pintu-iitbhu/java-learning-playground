# Erasure Rules

## 1. Definition

**Erasure Rules** define how Java's compiler transforms generic types into non-generic types during compilation.

The compiler uses generic type information to perform **compile-time type checking**. During type erasure, type parameters are replaced according to specific rules.

The most important rule is:

> **An unbounded type parameter is erased to `Object`, while a bounded type parameter is erased to its leftmost bound.**

For example:

```java
<T>
```

is erased to:

```java
Object
```

while:

```java
<T extends Number>
```

is erased to:

```java
Number
```

---

## 2. Why Do Erasure Rules Exist?

Java needs a predictable way to translate generic source code into bytecode that works with the existing JVM type system.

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

The JVM does not create a separate runtime class for:

```text
Box<String>
Box<Integer>
Box<Double>
```

Instead, the compiler applies erasure rules to produce a form that can work with the existing runtime model.

---

## 3. Basic Erasure Rules

Java's most important erasure rules can be summarized as follows:

| Generic Construct                      | Erased Form                                                                            |
| -------------------------------------- | -------------------------------------------------------------------------------------- |
| `<T>`                                  | `Object`                                                                               |
| `<T extends Number>`                   | `Number`                                                                               |
| `<T extends SomeClass>`                | `SomeClass`                                                                            |
| `List<String>`                         | `List`                                                                                 |
| `Map<String, Integer>`                 | `Map`                                                                                  |
| `T[]`                                  | Erasure of `T` followed by `[]` conceptually, but creation has additional restrictions |
| Generic method `<T> T method(T value)` | `Object method(Object value)` conceptually                                             |

The exact bytecode representation can include additional compiler-generated details, but these rules provide the correct conceptual model.

---

## 4. Rule 1 — Unbounded Type Parameters Erase to `Object`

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

Here:

```java
T
```

has no bound.

Therefore:

```text
T → Object
```

Conceptually, the erased class becomes:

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

### Mental Model

```text
<T>
  ↓
No explicit bound
  ↓
Object
```

---

## 5. Rule 2 — Bounded Type Parameters Erase to Their Leftmost Bound

Consider:

```java
class Box<T extends Number> {

    private T value;
}
```

The bound is:

```java
T extends Number
```

Therefore:

```text
T → Number
```

Conceptually:

```java
class Box {

    private Number value;
}
```

This rule becomes especially important when multiple bounds are used.

---

## 6. Rule 3 — Multiple Bounds Use the Leftmost Bound

Consider:

```java
class Box<T extends Number & Comparable<T>> {

    private T value;
}
```

There are two bounds:

```text
Number
Comparable<T>
```

The first bound is:

```text
Number
```

Therefore the erasure of `T` is:

```text
Number
```

Conceptually:

```java
class Box {

    private Number value;
}
```

### Important Rule

With:

```java
<T extends A & B & C>
```

the erasure of `T` is:

```text
A
```

where `A` is the **leftmost bound**.

---

## 7. Why Must the Class Bound Come First?

Java allows at most one class in a type bound, and if a class bound exists, it must appear before interface bounds.

Valid:

```java
<T extends Number & Comparable<T>>
```

Valid:

```java
<T extends Object & Serializable>
```

Invalid:

```java
<T extends Comparable<T> & Number>
```

because `Number` is a class and appears after an interface.

The general form is:

```text
<T extends ClassBound & InterfaceBound1 & InterfaceBound2>
```

or:

```text
<T extends InterfaceBound1 & InterfaceBound2>
```

---

## 8. Rule 4 — Parameterized Types Erase to Their Raw Type

Consider:

```java
List<String> names;
```

The parameterized type is:

```text
List<String>
```

Its raw type is:

```text
List
```

Therefore, after erasure:

```text
List<String> → List
```

Similarly:

```java
Map<String, Integer> scores;
```

becomes conceptually:

```text
Map
```

And:

```java
Set<Long> ids;
```

becomes:

```text
Set
```

### Examples

```text
List<String>          → List
List<Integer>         → List
Map<String, Integer>  → Map
Set<Long>             → Set
Optional<User>        → Optional
```

The generic arguments themselves are not used as runtime type parameters.

---

## 9. Rule 5 — Nested Parameterized Types Are Also Erased

Consider:

```java
List<List<String>> data;
```

The outer type:

```text
List<List<String>>
```

is erased to:

```text
List
```

The inner parameterized type is also erased conceptually:

```text
List<String> → List
```

Therefore:

```text
List<List<String>>
        ↓
      List
```

This demonstrates that erasure applies recursively to parameterized type expressions.

---

## 10. Rule 6 — Generic Method Type Parameters Are Erased

Consider:

```java
public static <T> T identity(T value) {
    return value;
}
```

The method contains an unbounded type parameter:

```text
T
```

Therefore:

```text
T → Object
```

Conceptually:

```java
public static Object identity(Object value) {
    return value;
}
```

When used as:

```java
String value = identity("Hello");
```

the compiler can insert the necessary cast:

```java
String value = (String) identity("Hello");
```

---

## 11. Rule 7 — Bounded Generic Methods Use the Bound

Consider:

```java
public static <T extends Number> T identity(T value) {
    return value;
}
```

The type parameter has:

```text
T extends Number
```

Therefore:

```text
T → Number
```

Conceptually:

```java
public static Number identity(Number value) {
    return value;
}
```

This is the same erasure principle applied to a generic method.

---

## 12. Rule 8 — Type Variables in Fields Are Erased

Consider:

```java
class Container<T> {

    private T value;
}
```

Because `T` is unbounded:

```text
T → Object
```

Conceptually:

```java
class Container {

    private Object value;
}
```

With a bound:

```java
class Container<T extends Number> {

    private T value;
}
```

the field is conceptually:

```java
class Container {

    private Number value;
}
```

---

## 13. Rule 9 — Type Variables in Method Parameters Are Erased

Consider:

```java
class Printer<T> {

    public void print(T value) {
        System.out.println(value);
    }
}
```

Since:

```text
T → Object
```

the parameter is conceptually:

```java
public void print(Object value)
```

With a bound:

```java
class Printer<T extends Number> {

    public void print(T value) {
        System.out.println(value);
    }
}
```

the parameter is conceptually:

```java
public void print(Number value)
```

---

## 14. Rule 10 — Type Variables in Return Types Are Erased

Consider:

```java
class Box<T> {

    public T get() {
        return null;
    }
}
```

After erasure:

```java
public Object get()
```

For:

```java
class Box<T extends Number> {

    public T get() {
        return null;
    }
}
```

the erased return type is conceptually:

```java
public Number get()
```

The compiler may then insert casts at the call site when the generic type is known.

---

## 15. Rule 11 — Type Variables in Local Variables Are Erased

Consider:

```java
public <T> void process(T value) {

    T localValue = value;
}
```

Conceptually:

```java
public void process(Object value) {

    Object localValue = value;
}
```

The local variable does not create a runtime representation of the generic type parameter.

---

## 16. Rule 12 — Type Arguments Do Not Create Separate Runtime Classes

Consider:

```java
List<String> strings = new ArrayList<>();
List<Integer> integers = new ArrayList<>();
```

At compile time:

```text
List<String>
List<Integer>
```

are different parameterized types.

At runtime, both objects are instances of:

```text
ArrayList
```

Therefore:

```java
System.out.println(
    strings.getClass() == integers.getClass()
);
```

prints:

```text
true
```

### Mental Model

```text
Compile Time:

List<String>     ≠     List<Integer>


Runtime:

        ArrayList
        /       \
   strings    integers
```

---

## 17. Rule 13 — Generic Type Arguments Cannot Be Used for Normal Runtime Type Checks

This is illegal:

```java
if (value instanceof List<String>) {
}
```

because the runtime cannot distinguish:

```text
List<String>
```

from:

```text
List<Integer>
```

after erasure.

This is valid:

```java
if (value instanceof List<?>) {
}
```

The wildcard represents an unknown element type without requiring the runtime to verify a specific generic argument.

---

## 18. Rule 14 — The Compiler Inserts Casts When Necessary

Consider:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");

String name = names.get(0);
```

From the programmer's perspective:

```java
String name = names.get(0);
```

From the erased perspective, `List#get()` returns `Object`.

Conceptually, the compiler generates:

```java
String name = (String) names.get(0);
```

Therefore:

```text
Generic Source
      ↓
Compile-time type checking
      ↓
Erasure
      ↓
Compiler-generated casts where required
      ↓
Bytecode
```

This is a critical part of understanding Java Generics.

---

## 19. Rule 15 — Erasure Applies to Generic Interfaces

Consider:

```java
interface Repository<T> {

    T findById(long id);

    void save(T value);
}
```

For an unbounded `T`, the methods are conceptually erased to:

```java
interface Repository {

    Object findById(long id);

    void save(Object value);
}
```

However, inheritance and overriding can require the compiler to generate **bridge methods** to preserve polymorphism.

Bridge methods are covered separately in:

```text
04-Bridge-Methods.md
```

---

## 20. Rule 16 — Erasure Applies to Generic Superclasses

Consider:

```java
class Repository<T> {

    public T find() {
        return null;
    }
}

class StringRepository extends Repository<String> {
}
```

The generic superclass:

```text
Repository<String>
```

is erased according to the same rules.

However, when a subclass specializes a generic superclass, the compiler may need to generate a **bridge method** to preserve the expected method signature.

This is one of the reasons bridge methods are an important consequence of type erasure.

---

## 21. Rule 17 — Recursive Bounds Erase to the Leftmost Bound

Consider:

```java
<T extends Comparable<T>>
```

The bound is:

```text
Comparable<T>
```

Therefore the erasure is conceptually:

```text
Comparable
```

For example:

```java
public static <T extends Comparable<T>> T max(
        T a,
        T b
) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

Conceptually becomes:

```java
public static Comparable max(
        Comparable a,
        Comparable b
) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

The generic self-reference does not prevent erasure.

---

## 22. Rule 18 — Type Erasure Applies to Nested Generic Methods

Consider:

```java
class Utility {

    public <T> List<T> convert(T value) {
        return new ArrayList<>();
    }
}
```

The components are erased independently:

```text
T       → Object
List<T> → List
```

Conceptually:

```java
class Utility {

    public List convert(Object value) {
        return new ArrayList();
    }
}
```

---

## 23. Rule 19 — Erasure Can Cause Signature Clashes

Consider:

```java
class Example {

    void process(List<String> values) {
    }

    void process(List<Integer> values) {
    }
}
```

This does **not** compile.

Why?

Because after erasure both methods become conceptually:

```java
void process(List values)
```

The JVM cannot have two methods with the same erased signature.

This is called a **name clash** or **signature clash caused by erasure**.

### Interview Point

The following are different to the Java type system:

```text
process(List<String>)
process(List<Integer>)
```

but they have the same erased signature:

```text
process(List)
```

Therefore they cannot be overloaded this way.

---

## 24. Rule 20 — Generic Arrays Have Special Restrictions

Consider:

```java
class Box<T> {

    T[] values;
}
```

A type variable array has runtime limitations because the actual component type of `T` is not known in the required way after erasure.

Therefore:

```java
T[] values = new T[10];
```

is illegal.

You cannot directly create an array of a type parameter:

```java
new T[10]; // ❌
```

This topic is covered in more detail in:

```text
06-Restrictions/03-No-Generic-Arrays.md
```

---

## 25. Rule 21 — Raw Types Represent the Erased Form

Consider:

```java
List<String> names = new ArrayList<>();
```

The parameterized type is:

```text
List<String>
```

Its erased/raw form is:

```text
List
```

Therefore:

```java
List rawList = names;
```

is allowed, although it produces an unchecked/raw-type situation.

Example:

```java
List rawList = new ArrayList();

rawList.add("Pintu");
rawList.add(100);
```

The compiler cannot provide the same generic type guarantees for the raw collection.

This can eventually result in:

```java
ClassCastException
```

when the value is retrieved through a parameterized reference.

---

## 26. Erasure Rules Example

Consider:

```java
class Example<T extends Number & Comparable<T>> {

    private T value;

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public <R> R convert(R value) {
        return value;
    }
}
```

Let's apply the rules.

### Type parameter

```text
T extends Number & Comparable<T>
```

Erases to:

```text
Number
```

### Field

```text
T value
```

becomes conceptually:

```text
Number value
```

### Getter

```text
T getValue()
```

becomes conceptually:

```text
Number getValue()
```

### Setter

```text
void setValue(T value)
```

becomes conceptually:

```text
void setValue(Number value)
```

### Generic method

```text
<R> R convert(R value)
```

has an unbounded `R`.

Therefore:

```text
R → Object
```

Conceptually:

```java
Object convert(Object value)
```

---

## 27. Erasure Process

A useful way to visualize the process is:

```text
Source Code
    |
    v
Generic Type Checking
    |
    +--------------------------+
    |                          |
    | Type Parameters          |
    | Parameterized Types      |
    | Bounds                   |
    | Wildcards                |
    |                          |
    +--------------------------+
                |
                v
          Type Erasure
                |
       +--------+--------+
       |                 |
       v                 v
   T → Object      T → Leftmost Bound
       |                 |
       +--------+--------+
                |
                v
      Generic Type Arguments
          → Raw Types
                |
                v
      Compiler Inserts Casts
       Where Necessary
                |
                v
             Bytecode
```

---

## 28. Common Mistakes

### Mistake 1: "Every generic type becomes `Object`."

Incorrect.

```java
<T>
```

generally becomes:

```text
Object
```

but:

```java
<T extends Number>
```

becomes:

```text
Number
```

---

### Mistake 2: "Multiple bounds are all preserved at runtime."

Incorrect.

For:

```java
<T extends Number & Comparable<T>>
```

the primary erasure is:

```text
Number
```

The first/leftmost bound determines the erased type.

---

### Mistake 3: "Different generic arguments create different classes."

Incorrect.

```text
ArrayList<String>
ArrayList<Integer>
```

are not separate runtime classes.

Both use:

```text
ArrayList
```

---

### Mistake 4: "Generic method overloads are always possible."

Incorrect.

These clash:

```java
void process(List<String> list)
void process(List<Integer> list)
```

because both erase to:

```java
void process(List list)
```

---

### Mistake 5: "Erasure means casts are unnecessary."

Incorrect.

The compiler may insert casts at points where generic type information was used to provide a stronger compile-time type.

---

## 29. Real-World Usage

Erasure rules explain several design decisions in Java's standard APIs.

For example:

```java
public interface List<E> extends Collection<E>
```

uses a type parameter `E` to provide compile-time type safety.

You can write:

```java
List<String> names = new ArrayList<>();
```

and:

```java
List<Integer> numbers = new ArrayList<>();
```

without requiring separate runtime implementations such as:

```text
StringList
IntegerList
```

The same collection implementation can support many parameterizations while the compiler enforces the appropriate type constraints.

Erasure therefore allows Java to combine:

```text
Reusable Runtime Implementation
            +
Compile-Time Type Safety
```

---

## 30. Interview Questions

### SDE-1

**Q1. What does an unbounded generic type parameter erase to?**

```text
T → Object
```

**Q2. What does `List<String>` erase to?**

```text
List
```

**Q3. What happens to `Map<String, Integer>` after erasure?**

It is represented conceptually as:

```text
Map
```

**Q4. Why can't `List<String>` and `List<Integer>` have different runtime classes?**

Because Java uses type erasure rather than creating a separate runtime class for every generic parameterization.

---

### SDE-2

**Q5. What happens to `<T extends Number>`?**

```text
T → Number
```

**Q6. What happens to `<T extends Number & Comparable<T>>`?**

```text
T → Number
```

because `Number` is the leftmost bound.

**Q7. Why can't these methods coexist?**

```java
void process(List<String> list)
void process(List<Integer> list)
```

Because both erase to:

```java
void process(List list)
```

**Q8. Why does Java insert casts after type erasure?**

Because the compiler uses generic information to know the expected type and can insert casts when the erased runtime representation returns a broader type such as `Object`.

---

### SDE-3

**Q9. What is the relationship between type erasure and bridge methods?**

When erasure causes an overriding method's signature to differ from the generic source-level signature expected by the superclass or interface, the compiler can generate a bridge method to preserve polymorphism.

**Q10. How does the leftmost bound affect bytecode?**

The leftmost bound determines the erased type used in the method or field signature. Additional interface bounds can still influence compile-time type checking.

**Q11. Why does type erasure prevent certain overloads?**

Because different parameterized types can have identical erased signatures.

For example:

```java
process(List<String>)
process(List<Integer>)
```

both erase to:

```java
process(List)
```

**Q12. Does type erasure mean generic metadata completely disappears from `.class` files?**

No. Generic signature metadata can remain in the class file for reflection and tooling, even though generic type arguments are not normally part of runtime type identity.

---

## 31. Mental Model

Remember these four rules first:

```text
1. T
   ↓
   Object

2. T extends X
   ↓
   X

3. List<T>
   ↓
   List

4. List<String> and List<Integer>
   ↓
   Same runtime List type
```

For multiple bounds:

```text
<T extends A & B & C>
            ↓
            A
```

The **leftmost bound** determines the erasure.

---

## 32. Key Takeaways

* Type erasure is governed by well-defined compiler rules.
* An unbounded type variable generally erases to `Object`.
* A bounded type variable erases to its leftmost bound.
* Multiple bounds use the first/leftmost bound for erasure.
* Parameterized types erase to their raw types.
* Nested parameterized types are also erased.
* Generic method type parameters follow the same rules.
* Generic fields, parameters, and return types are subject to erasure.
* Different parameterizations do not create different runtime classes.
* The compiler may insert casts after erasure.
* Erasure can cause method signature clashes.
* Erasure explains several restrictions of Java Generics.
* Understanding these rules is essential before studying **bridge methods, heap pollution, generic arrays, and wildcard capture**.

---

## 33. Related Topics

* [What Is Type Erasure?](./01-What-is-Type-Erasure.md)
* [Bounded Type Parameters](../02-Bounds/01-Upper-Bounded-Type-Parameters.md)
* [Multiple Bounds](../02-Bounds/03-Multiple-Bounds.md)
* [Generic Inheritance](../04-Generics-and-Inheritance/05-Generic-Inheritance.md)
* [Generic Arrays](../06-Restrictions/03-No-Generic-Arrays.md)
* [Parameterized `instanceof`](../06-Restrictions/04-No-Parameterized-Instanceof.md)
* [Bridge Methods](./04-Bridge-Methods.md)
* [Heap Pollution](./05-Heap-Pollution.md)

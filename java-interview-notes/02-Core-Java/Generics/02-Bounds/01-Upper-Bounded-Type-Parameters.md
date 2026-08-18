# Upper-Bounded Type Parameters

## 1. Overview

An **upper-bounded type parameter** restricts a generic type parameter so that it must be a specific type or a subtype of that type.

The syntax is:

```java
<T extends Type>
```

This allows generic code to work with a known family of types while still preserving type safety.

For example:

```java
class Calculator<T extends Number> {

    private final T value;

    public Calculator(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}
```

Here:

```java
<T extends Number>
```

means that `T` can be:

```text
Number
Integer
Long
Double
Float
Short
Byte
BigDecimal
BigInteger
...
```

as long as the type satisfies the bound.

---

## 2. Why Do We Need Upper Bounds?

Without a bound, Java only guarantees that `T` is an `Object`.

Consider:

```java
class Calculator<T> {

    public void calculate(T value) {
        // What operations are guaranteed to be available on T?
    }
}
```

The compiler cannot assume that `T` has methods such as:

```java
doubleValue()
intValue()
longValue()
```

because `T` could represent any object.

By adding an upper bound:

```java
class Calculator<T extends Number> {

    public double toDouble(T value) {
        return value.doubleValue();
    }
}
```

the compiler knows that every valid `T` is a `Number` and therefore provides access to `Number`'s methods.

### Core idea

```text
<T>
  ↓
T is at least Object

<T extends Number>
  ↓
T is Number or a subtype of Number
  ↓
Number's methods can be safely used
```

---

## 3. Syntax

The basic syntax is:

```java
<T extends UpperBound>
```

Example:

```java
<T extends Number>
```

A generic class:

```java
class Box<T extends Number> {
    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T getValue() {
        return value;
    }
}
```

A generic method:

```java
public static <T extends Number> double convertToDouble(T value) {
    return value.doubleValue();
}
```

---

## 4. Basic Example

```java
class NumberBox<T extends Number> {

    private final T value;

    public NumberBox(T value) {
        this.value = value;
    }

    public double getAsDouble() {
        return value.doubleValue();
    }
}
```

Usage:

```java
NumberBox<Integer> integerBox = new NumberBox<>(100);
NumberBox<Double> doubleBox = new NumberBox<>(10.5);
NumberBox<Long> longBox = new NumberBox<>(1000L);

System.out.println(integerBox.getAsDouble());
System.out.println(doubleBox.getAsDouble());
System.out.println(longBox.getAsDouble());
```

The following is invalid:

```java
// NumberBox<String> stringBox = new NumberBox<>("Hello");
```

because:

```text
String is not a subtype of Number
```

---

## 5. How It Works

Consider:

```java
class Processor<T extends Number> {

    public double process(T value) {
        return value.doubleValue();
    }
}
```

The compiler knows:

```text
T extends Number
```

Therefore:

```text
T
↓
Number
↓
doubleValue()
```

is guaranteed to be available.

Conceptually:

```text
             Number
            /      \
       Integer     Double
          |
        Short
```

Any type used as `T` must belong to this hierarchy.

---

## 6. Upper Bounds with Generic Methods

Upper bounds can also be applied to individual methods.

```java
public class MathUtils {

    public static <T extends Number> double square(T value) {
        double number = value.doubleValue();
        return number * number;
    }
}
```

Usage:

```java
double result1 = MathUtils.square(10);
double result2 = MathUtils.square(5.5);
double result3 = MathUtils.square(100L);
```

The compiler infers:

```text
T = Integer
T = Double
T = Long
```

respectively.

---

## 7. Upper Bounds with Interfaces

An upper bound does not have to be a class.

It can also be an interface.

For example:

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

Here:

```java
T extends Comparable<T>
```

means:

> `T` must implement `Comparable<T>`.

Therefore the compiler knows that:

```java
a.compareTo(b)
```

is valid.

Example:

```java
Integer max = max(10, 20);

String result = max("Java", "Generics");
```

Both `Integer` and `String` implement `Comparable`.

---

## 8. Class Bound vs Interface Bound

### Class bound

```java
<T extends Number>
```

The type must extend `Number`.

### Interface bound

```java
<T extends Comparable<T>>
```

The type must implement `Comparable<T>`.

The keyword is still:

```java
extends
```

even when the bound is an interface.

This is an important Java Generics rule.

---

## 9. Multiple Upper Bounds

Java allows multiple bounds.

The syntax is:

```java
<T extends ClassName & Interface1 & Interface2>
```

Example:

```java
class DataProcessor<T extends Number & Comparable<T>> {

    public int compare(T first, T second) {
        return first.compareTo(second);
    }
}
```

Here `T` must satisfy both:

```text
T extends Number
        AND
T implements Comparable<T>
```

Therefore the compiler can use methods from both types.

---

## 10. Rules for Multiple Bounds

There are important rules.

### Rule 1: Only one class can be specified

Valid:

```java
<T extends Number & Comparable<T>>
```

Invalid:

```java
// <T extends Number & Integer>
```

because both are classes.

### Rule 2: The class must come first

Valid:

```java
<T extends Number & Comparable<T> & Serializable>
```

Invalid:

```java
// <T extends Comparable<T> & Number>
```

The class bound must appear before interface bounds.

### Rule 3: Multiple interfaces are allowed

Valid:

```java
<T extends Comparable<T> & Serializable>
```

If there is no class bound, multiple interfaces can be used.

---

## 11. Upper Bounds with Generic Interfaces

Consider:

```java
interface Repository<T> {
    void save(T value);
}
```

We can restrict the implementation:

```java
class NumberRepository<T extends Number>
        implements Repository<T> {

    @Override
    public void save(T value) {
        System.out.println(value.doubleValue());
    }
}
```

Usage:

```java
NumberRepository<Integer> repository = new NumberRepository<>();
NumberRepository<Double> repository2 = new NumberRepository<>();
```

But:

```java
// NumberRepository<String> repository = new NumberRepository<>();
```

is invalid.

---

## 12. Upper Bounds and Type Safety

Upper bounds provide compile-time type safety.

Consider:

```java
class NumericProcessor<T extends Number> {

    public double process(T value) {
        return value.doubleValue();
    }
}
```

This guarantees that:

```java
value.doubleValue()
```

is safe.

Without the bound:

```java
class UnsafeProcessor<T> {

    public double process(T value) {
        // value.doubleValue(); // Compile-time error
        return 0;
    }
}
```

The compiler cannot assume that arbitrary `T` has numeric behavior.

---

## 13. Upper-Bounded Type Parameters vs Upper-Bounded Wildcards

These concepts look similar but solve different problems.

### Upper-bounded type parameter

```java
<T extends Number>
```

This **declares a type parameter** and gives it a bound.

Example:

```java
public static <T extends Number> double convert(T value) {
    return value.doubleValue();
}
```

### Upper-bounded wildcard

```java
<? extends Number>
```

This represents an **unknown type** that is `Number` or a subtype of `Number`.

Example:

```java
List<? extends Number> numbers;
```

### Key difference

```text
<T extends Number>
```

means:

> Introduce a named type T constrained to Number.

```text
<? extends Number>
```

means:

> There exists some unknown type that extends Number.

This distinction becomes very important when learning wildcards.

---

## 14. Named Type vs Unknown Type

Consider:

```java
<T extends Number>
```

The type has a name:

```text
T
```

We can use that same type consistently:

```java
public static <T extends Number> T identity(T value) {
    return value;
}
```

The input and output have the same type `T`.

With:

```java
<? extends Number>
```

we do not know the exact type.

```java
List<? extends Number> numbers;
```

The actual type could be:

```text
List<Integer>
List<Double>
List<Long>
```

but the code does not know which one.

---

## 15. Practical Example — Finding Maximum

A common use of upper bounds is creating generic algorithms.

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

Usage:

```java
System.out.println(max(10, 20));
System.out.println(max("Java", "Generics"));
```

The bound guarantees:

```java
a.compareTo(b)
```

is available.

Without the bound:

```java
public static <T> T max(T a, T b) {
    // a.compareTo(b); // Compile-time error
    return a;
}
```

because arbitrary `T` does not necessarily implement `Comparable`.

---

## 16. Recursive Upper Bounds

A powerful pattern is:

```java
<T extends Comparable<T>>
```

This is called a **recursive type bound**.

It means:

```text
T must be comparable with another T
```

Example:

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) > 0 ? a : b;
}
```

This pattern appears frequently in the Java standard library.

It is also an important SDE-2/SDE-3 interview topic.

---

## 17. Real-World Use Cases

Upper bounds are useful when a generic algorithm requires specific capabilities.

### Numeric processing

```java
<T extends Number>
```

Useful when working with:

* numeric values
* statistics
* calculations
* aggregation

### Comparable objects

```java
<T extends Comparable<T>>
```

Useful for:

* sorting
* finding minimum/maximum
* ordering
* ranking

### Multiple capabilities

```java
<T extends Number & Comparable<T>>
```

Useful when the algorithm needs both:

```text
Number behavior
+
comparison behavior
```

---

## 18. Common Mistakes

### Mistake 1: Thinking `extends` only means class inheritance

This is incorrect:

```text
extends = only classes
```

In generic bounds:

```java
<T extends Comparable<T>>
```

can refer to an interface.

---

### Mistake 2: Using `implements`

This is invalid:

```java
// <T implements Comparable<T>>
```

Generic bounds always use:

```java
extends
```

even for interfaces.

Correct:

```java
<T extends Comparable<T>>
```

---

### Mistake 3: Multiple classes in bounds

Invalid:

```java
// <T extends Number & Integer>
```

Only one class can be used as a bound.

---

### Mistake 4: Putting the class after interfaces

Invalid:

```java
// <T extends Comparable<T> & Number>
```

Correct:

```java
<T extends Number & Comparable<T>>
```

---

### Mistake 5: Confusing `T extends Number` with `? extends Number`

They are related but not identical.

```java
<T extends Number>
```

declares a type parameter.

```java
<? extends Number>
```

represents an unknown subtype.

---

## 19. Interview Questions

### SDE-1

#### Q1. What is an upper-bounded type parameter?

An upper-bounded type parameter restricts a generic type to a specific type or one of its subtypes.

Example:

```java
<T extends Number>
```

---

#### Q2. Why do we use upper bounds?

To restrict the types accepted by generic code and allow the compiler to safely access methods defined by the bound.

---

#### Q3. Can an interface be used as an upper bound?

Yes.

```java
<T extends Comparable<T>>
```

---

#### Q4. Can a generic type have multiple bounds?

Yes.

```java
<T extends Number & Comparable<T>>
```

---

#### Q5. Can multiple classes be used as bounds?

No. At most one class can be used.

---

### SDE-2

#### Q6. What is the difference between `<T extends Number>` and `<? extends Number>`?

`<T extends Number>` introduces a named type parameter.

`<? extends Number>` represents an unknown type whose upper bound is `Number`.

---

#### Q7. Why does Java use `extends` for interface bounds?

Java's generic-bound syntax uses `extends` to express an upper bound regardless of whether the bound is a class or interface.

---

#### Q8. Explain this:

```java
<T extends Comparable<T>>
```

It means that `T` must implement `Comparable<T>`, allowing instances of `T` to be compared with other instances of the same type.

---

#### Q9. Why is this useful?

```java
public static <T extends Comparable<T>> T max(T a, T b)
```

Because the bound guarantees that `compareTo()` is available.

---

#### Q10. What is the order of multiple bounds?

The class, if present, must come first, followed by interfaces.

```java
<T extends SomeClass & InterfaceA & InterfaceB>
```

---

### SDE-3

#### Q11. Explain recursive type bounds.

A recursive type bound references the type parameter within its own bound.

Example:

```java
<T extends Comparable<T>>
```

It expresses that `T` can be compared with another `T`.

---

#### Q12. Why not simply use `Comparable`?

Using raw `Comparable` loses generic type information:

```java
<T extends Comparable>
```

whereas:

```java
<T extends Comparable<T>>
```

preserves the relationship between the compared values.

---

#### Q13. How does type erasure interact with upper bounds?

Generic type parameters are erased at compile time. For a bounded type parameter such as:

```java
<T extends Number>
```

the erased type is effectively the leftmost bound:

```java
Number
```

This allows the compiler-generated bytecode to operate against the bound while maintaining compile-time generic type safety.

---

#### Q14. Why is the first bound significant?

For a type variable with multiple bounds:

```java
<T extends Number & Comparable<T>>
```

the first bound determines the erasure:

```text
T → Number
```

This is one reason Java requires the class bound, when present, to appear first.

---

## 20. Interview Traps

### Trap 1

```java
<T extends Number>
```

Does this mean `T` must be exactly `Number`?

**No.**

It can be `Number` or any valid subtype.

---

### Trap 2

```java
<T extends Comparable<T>>
```

Does `extends` mean `T` must inherit from a class?

**No.**

`Comparable<T>` is an interface.

---

### Trap 3

```java
<T extends Number & Comparable<T>>
```

Can we change the order?

```java
<T extends Comparable<T> & Number>
```

**No.**

The class bound must come first.

---

### Trap 4

```java
<T extends Number>
```

Can `T` be `int`?

**No.**

Generics work with reference types, not primitive types.

```java
// Calculator<int> // ❌
Calculator<Integer> // ✅
```

---

## 21. Mental Model

Think of:

```java
<T extends Number>
```

as a contract:

```text
T
│
├── Must be Number
│
└── Or a subtype of Number
```

Therefore Java guarantees:

```java
T value;

value.doubleValue();
value.intValue();
value.longValue();
```

because these operations are available through `Number`.

But Java cannot assume methods specific to a particular subtype:

```java
T value;

// Integer-specific behavior
// value.someIntegerSpecificMethod();
```

The compiler only knows the capabilities guaranteed by the bound.

---

## 22. Key Takeaways

1. Upper-bounded type parameters use:

```java
<T extends Type>
```

2. The bound restricts which types can be supplied as `T`.

3. `extends` is used for both classes and interfaces in generic bounds.

4. Only one class can appear in a multiple-bound declaration.

5. The class bound must appear before interface bounds.

6. Upper bounds allow generic code to safely use methods guaranteed by the bound.

7. Common examples include:

```java
<T extends Number>
```

and:

```java
<T extends Comparable<T>>
```

8. Multiple bounds are possible:

```java
<T extends Number & Comparable<T>>
```

9. Do not confuse:

```java
<T extends Number>
```

with:

```java
<? extends Number>
```

10. Upper bounds are heavily used in generic algorithms, collections, sorting, and type-safe API design.

---

## 23. Related Topics

* [Generic Classes](../01-Generics-Fundamentals/04-Generic-Classes.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Multiple Type Parameters](../01-Generics-Fundamentals/08-Multiple-Type-Parameters.md)
* [Lower Bounds](02-Lower-Bounds.md)
* [Multiple Bounds](03-Multiple-Bounds.md)
* [Recursive Type Bounds](04-Recursive-Type-Bounds.md)
* [F-Bounded Polymorphism](05-F-Bounded-Polymorphism.md)
* [Upper-Bounded Wildcards](../03-Wildcards/03-Upper-Bounded-Wildcards.md)
* [PECS](../03-Wildcards/05-PECS.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)

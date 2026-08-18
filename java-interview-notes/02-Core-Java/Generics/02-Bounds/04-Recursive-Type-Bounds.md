# Recursive Type Bounds

## 1. Overview

A **recursive type bound** is a generic type constraint where a type parameter appears inside its own bound.

The most common form is:

```java
<T extends Comparable<T>>
```

This means:

> `T` must implement `Comparable<T>`.

The type parameter `T` is used inside the declaration of its own bound:

```text
T
 ↓
Comparable<T>
 ↓
T appears inside its own constraint
```

Recursive type bounds are commonly used to express relationships between a type and itself.

They are especially important in:

* Generic algorithms
* Sorting
* Comparison
* Fluent APIs
* Builder patterns
* Framework design
* F-bounded polymorphism
* SDE-2/SDE-3 interview questions

---

## 2. Why Do We Need Recursive Type Bounds?

Consider a generic method that needs to compare two values.

Without a bound:

```java
public static <T> T max(T a, T b) {
    // a.compareTo(b); // ❌
    return a;
}
```

The compiler does not know whether `T` has a `compareTo()` method.

We could use:

```java
<T extends Comparable>
```

but this uses the raw `Comparable` type and loses generic type information.

A better solution is:

```java
<T extends Comparable<T>>
```

Now the compiler knows:

```text
T
 ↓
Comparable<T>
 ↓
T can be compared with another T
```

Therefore:

```java
a.compareTo(b)
```

is type-safe.

---

## 3. Basic Syntax

The most common syntax is:

```java
<T extends Comparable<T>>
```

Example:

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

The important part is:

```java
Comparable<T>
```

rather than:

```java
Comparable
```

The generic parameter establishes a relationship between:

```text
the type being compared
        ↓
       T
        ↓
and the type it compares against
        ↓
       T
```

---

## 4. Basic Example

```java
public class Main {

    public static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    public static void main(String[] args) {

        Integer maxInteger = max(10, 20);

        String maxString = max("Java", "Generics");

        System.out.println(maxInteger);
        System.out.println(maxString);
    }
}
```

For:

```java
max(10, 20)
```

the compiler infers:

```text
T = Integer
```

For:

```java
max("Java", "Generics")
```

the compiler infers:

```text
T = String
```

Both types satisfy:

```java
Comparable<T>
```

---

## 5. How It Works

Consider:

```java
<T extends Comparable<T>>
```

Break it down:

### Step 1

```text
T
```

is the generic type parameter.

### Step 2

```text
T extends Comparable<T>
```

restricts `T`.

### Step 3

`Comparable<T>` means that `T` implements:

```java
int compareTo(T other);
```

Therefore the compiler can guarantee:

```java
T first;
T second;

first.compareTo(second);
```

is valid.

The complete relationship is:

```text
T
│
└── implements Comparable<T>
                      │
                      └── compareTo(T)
```

---

## 6. The Key Relationship

The most important thing to understand is that:

```java
<T extends Comparable<T>>
```

does **not** merely say:

> T is comparable.

It says:

> T is comparable to another object of type T.

This distinction is important.

Conceptually:

```text
T ────────────────→ T
     comparable
```

For example:

```java
Integer implements Comparable<Integer>
```

and:

```java
String implements Comparable<String>
```

Therefore both can satisfy:

```java
<T extends Comparable<T>>
```

---

## 7. Why Not Use Raw Comparable?

We could write:

```java
<T extends Comparable>
```

but this loses generic type information.

Consider:

```java
public static <T extends Comparable> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

The `compareTo()` method from raw `Comparable` accepts:

```java
Object
```

which weakens type safety.

With:

```java
<T extends Comparable<T>>
```

the compiler knows:

```java
compareTo(T)
```

rather than:

```java
compareTo(Object)
```

This gives us stronger compile-time guarantees.

---

## 8. Custom Comparable Type

Consider:

```java
class Employee implements Comparable<Employee> {

    private final int salary;

    public Employee(int salary) {
        this.salary = salary;
    }

    @Override
    public int compareTo(Employee other) {
        return Integer.compare(this.salary, other.salary);
    }
}
```

Now:

```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

can work with:

```java
Employee employee1 = new Employee(100_000);
Employee employee2 = new Employee(150_000);

Employee result = max(employee1, employee2);
```

The compiler verifies:

```text
Employee
   ↓
Comparable<Employee>
```

so:

```java
employee1.compareTo(employee2)
```

is valid.

---

## 9. Recursive Bounds Are Not Infinite Recursion

The word "recursive" can be misleading.

Consider:

```java
<T extends Comparable<T>>
```

This does **not** mean:

```text
T → T → T → T → ...
```

It simply means that the type parameter is referenced inside its own bound.

The compiler is expressing a relationship:

```text
T must implement Comparable<T>
```

There is no runtime recursion involved.

There is also no recursive method invocation.

This is a **type-system relationship**, not runtime recursion.

---

## 10. Recursive Type Bounds with Multiple Bounds

Recursive bounds can be combined with other bounds.

Example:

```java
<T extends Number & Comparable<T>>
```

This means:

```text
T must:
    1. Be a Number or subtype
    2. Implement Comparable<T>
```

Example:

```java
public static <T extends Number & Comparable<T>> T max(
        T a,
        T b
) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

Now the algorithm knows both:

```java
a.doubleValue();
```

and:

```java
a.compareTo(b);
```

are available.

---

## 11. Recursive Bounds with Custom Interfaces

Consider:

```java
interface SelfComparable<T> {
    int compareTo(T other);
}
```

Now:

```java
class Product implements SelfComparable<Product> {

    private final int price;

    public Product(int price) {
        this.price = price;
    }

    @Override
    public int compareTo(Product other) {
        return Integer.compare(this.price, other.price);
    }
}
```

We can write:

```java
public static <T extends SelfComparable<T>> T max(
        T first,
        T second
) {
    return first.compareTo(second) >= 0
            ? first
            : second;
}
```

The recursive relationship is:

```text
T
 ↓
SelfComparable<T>
 ↓
compareTo(T)
```

This demonstrates that recursive bounds are not limited to `Comparable`.

---

## 12. Recursive Bounds and Generic Algorithms

Recursive bounds are particularly useful when an algorithm requires two values of the same type to interact.

Example:

```java
public static <T extends Comparable<T>> T min(
        T first,
        T second
) {
    return first.compareTo(second) <= 0
            ? first
            : second;
}
```

The important guarantee is:

```text
first : T
second: T
```

Therefore:

```java
first.compareTo(second)
```

expects exactly the appropriate type.

---

## 13. Recursive Bounds vs Simple Bounds

Compare:

```java
<T extends Number>
```

with:

```java
<T extends Comparable<T>>
```

### Simple bound

```java
<T extends Number>
```

means:

```text
T must be a Number
```

The bound provides capabilities from `Number`.

### Recursive bound

```java
<T extends Comparable<T>>
```

means:

```text
T must implement Comparable<T>
```

The bound establishes a relationship between:

```text
T
and
Comparable<T>
```

The second form is therefore more expressive.

---

## 14. Recursive Bounds vs Multiple Bounds

These concepts are related but different.

### Recursive bound

```java
<T extends Comparable<T>>
```

`T` appears inside its own bound.

### Multiple bounds

```java
<T extends Number & Serializable>
```

`T` has multiple constraints.

### Both together

```java
<T extends Number & Comparable<T> & Serializable>
```

Now we have:

```text
Multiple bounds
       +
Recursive bound
```

This is a powerful combination.

---

## 15. Recursive Type Bounds and Inheritance

Consider:

```java
class Animal {
}

class Dog extends Animal {
}
```

Suppose we define:

```java
class Node<T extends Comparable<T>> {
}
```

Then `T` must implement:

```java
Comparable<T>
```

Simply extending another class is not enough.

For example:

```java
class Dog extends Animal {
}
```

cannot automatically be used as:

```java
Node<Dog>
```

unless `Dog` satisfies the bound.

It would need:

```java
class Dog extends Animal implements Comparable<Dog> {
    @Override
    public int compareTo(Dog other) {
        // comparison logic
        return 0;
    }
}
```

Now:

```java
Node<Dog> node = new Node<>();
```

is valid.

---

## 16. Recursive Bounds and Fluent APIs

Recursive generic bounds are also used in fluent APIs.

Consider:

```java
class Builder<T extends Builder<T>> {

    @SuppressWarnings("unchecked")
    public T self() {
        return (T) this;
    }

    public T buildStep() {
        return self();
    }
}
```

The idea is:

```text
T extends Builder<T>
```

which creates a relationship between:

```text
T
and
Builder<T>
```

This pattern allows subclasses to preserve their own type in fluent method chains.

This leads directly to **F-bounded polymorphism**.

---

## 17. Recursive Bounds and F-Bounded Polymorphism

A classic form of F-bounded polymorphism is:

```java
<T extends Base<T>>
```

For example:

```java
abstract class Builder<T extends Builder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T commonOperation() {
        return self();
    }
}
```

A subclass can then specify itself:

```java
class UserBuilder extends Builder<UserBuilder> {

    public UserBuilder name(String name) {
        return this;
    }
}
```

The relationship becomes:

```text
UserBuilder
     ↓
Builder<UserBuilder>
     ↓
T = UserBuilder
```

This allows fluent APIs to preserve the concrete subclass type.

F-bounded polymorphism deserves its own dedicated topic because it is an advanced SDE-2/SDE-3 concept.

---

## 18. Recursive Bounds in Java's Standard Library

One of the most recognizable examples is:

```java
<T extends Comparable<T>>
```

used in generic algorithms involving natural ordering.

Another important example is:

```java
Enum<E extends Enum<E>>
```

The declaration of Java's `Enum` follows this recursive pattern.

Conceptually:

```text
E extends Enum<E>
```

This expresses:

> Every enum type is an `Enum` parameterized by that same enum type.

For example, conceptually:

```java
enum Color extends Enum<Color>
```

Java source syntax hides the actual inheritance relationship, but the generic relationship follows this pattern.

---

## 19. Why `Enum<E extends Enum<E>>` Is Interesting

Consider:

```java
Enum<E extends Enum<E>>
```

The type parameter:

```text
E
```

must itself be an `Enum<E>`.

Conceptually:

```text
E
 ↓
Enum<E>
 ↓
E appears again
```

This allows Java to express relationships such as:

```java
Class<E>
```

and enum-specific APIs while preserving the concrete enum type.

This is a classic interview example of recursive generic bounds.

---

## 20. Recursive Bounds and Type Safety

Consider:

```java
<T extends Comparable<T>>
```

The compiler can guarantee:

```java
T first;
T second;

first.compareTo(second);
```

The relationship is known at compile time.

Without the recursive bound:

```java
<T>
```

the compiler cannot guarantee that:

```java
first.compareTo(second);
```

is valid.

Therefore recursive bounds provide a way to encode relationships directly into the type system.

---

## 21. Common Mistakes

### Mistake 1: Thinking it means runtime recursion

This:

```java
<T extends Comparable<T>>
```

does not involve recursive method calls.

It is a type constraint.

---

### Mistake 2: Thinking `T` must extend `Comparable`

More precisely:

```java
<T extends Comparable<T>>
```

means:

```text
T must implement Comparable<T>
```

because `Comparable` is an interface.

---

### Mistake 3: Using raw Comparable

Avoid:

```java
<T extends Comparable>
```

when the generic relationship can be expressed as:

```java
<T extends Comparable<T>>
```

The latter preserves type information.

---

### Mistake 4: Confusing recursive bounds with multiple bounds

These are different:

```java
<T extends Comparable<T>>
```

Recursive bound.

```java
<T extends Number & Serializable>
```

Multiple bounds.

And:

```java
<T extends Number & Comparable<T> & Serializable>
```

combines both.

---

### Mistake 5: Assuming every Comparable type is automatically valid

For:

```java
<T extends Comparable<T>>
```

the type must implement `Comparable` with the appropriate type parameter.

For example:

```java
class Product implements Comparable<Product>
```

fits naturally.

---

## 22. Interview Questions

### SDE-1

#### Q1. What is a recursive type bound?

A recursive type bound is a generic constraint where a type parameter appears inside its own bound.

Example:

```java
<T extends Comparable<T>>
```

---

#### Q2. Why is `Comparable<T>` used instead of raw `Comparable`?

Because it preserves the type relationship and provides stronger compile-time type safety.

---

#### Q3. Does a recursive type bound involve runtime recursion?

No.

It is a compile-time type-system construct.

---

#### Q4. What does this mean?

```java
<T extends Comparable<T>>
```

It means `T` must implement `Comparable<T>`, so values of type `T` can be compared with other values of type `T`.

---

#### Q5. Give a common example of a recursive type bound.

```java
<T extends Comparable<T>>
```

is the most common example.

---

### SDE-2

#### Q6. Why is this useful?

It allows generic algorithms to express relationships between values of the same type while retaining compile-time type safety.

---

#### Q7. Explain this method:

```java
public static <T extends Comparable<T>> T max(T a, T b)
```

The method introduces a type `T` that must implement `Comparable<T>`. Therefore `a.compareTo(b)` is guaranteed to be type-safe.

---

#### Q8. What is the difference between:

```java
<T extends Comparable<T>>
```

and:

```java
<T extends Comparable>
```

The first preserves the concrete comparison type.

The second uses raw `Comparable`, losing generic type information and weakening type safety.

---

#### Q9. Can recursive bounds be combined with multiple bounds?

Yes.

Example:

```java
<T extends Number & Comparable<T>>
```

---

#### Q10. Where are recursive bounds used in Java?

Common examples include:

* `Comparable<T>`
* `Enum<E extends Enum<E>>`
* Fluent APIs
* Builder patterns
* Generic algorithms
* F-bounded polymorphism

---

### SDE-3

#### Q11. What is the conceptual purpose of recursive type bounds?

They encode a relationship between a type parameter and the type itself.

For:

```java
<T extends Comparable<T>>
```

the type system expresses:

```text
T → Comparable<T>
```

meaning `T` can be compared with another `T`.

---

#### Q12. Explain F-bounded polymorphism.

F-bounded polymorphism is a pattern where a type parameter is bounded by a generic type that takes that same type parameter.

Example:

```java
<T extends Base<T>>
```

It is useful for expressing self-referential type relationships, particularly in fluent APIs and frameworks.

---

#### Q13. Why is `Enum<E extends Enum<E>>` considered a recursive bound?

Because `E` appears inside the parameterization of its own upper bound:

```text
E
 ↓
Enum<E>
```

The type system therefore establishes a self-referential relationship.

---

#### Q14. How does recursive typing improve API design?

It allows an API to express relationships that would otherwise require weaker types such as `Object` or raw types.

This moves correctness constraints into compile-time type checking.

---

#### Q15. Is recursive type bounding the same as recursive inheritance?

No.

A recursive type bound is a generic constraint.

It does not mean that the class hierarchy recursively inherits from itself.

---

## 23. Interview Traps

### Trap 1

What does this mean?

```java
<T extends Comparable<T>>
```

Not:

```text
"T extends Comparable"
```

only.

More precisely:

```text
"T implements Comparable<T>"
```

---

### Trap 2

Does this compile?

```java
public static <T extends Comparable<T>> void compare(
        T a,
        T b
) {
    a.compareTo(b);
}
```

**Yes.**

The bound guarantees `compareTo(T)`.

---

### Trap 3

Does this compile?

```java
public static <T> void compare(T a, T b) {
    a.compareTo(b);
}
```

**No.**

`T` has no `compareTo()` guarantee.

---

### Trap 4

Are these equivalent?

```java
<T extends Comparable<T>>
```

and:

```java
<T extends Comparable>
```

**No.**

The first is parameterized and type-safe.

The second uses a raw type.

---

### Trap 5

Is:

```java
<T extends Number & Comparable<T>>
```

recursive?

**Yes**, because `T` occurs inside `Comparable<T>`.

It is also a multiple-bound declaration.

---

## 24. Mental Model

The easiest way to understand:

```java
<T extends Comparable<T>>
```

is:

```text
              T
              │
              │ must implement
              ↓
        Comparable<T>
              │
              ↓
       compareTo(T)
```

In plain English:

> "Give me a type `T` that knows how to compare itself with another `T`."

For example:

```text
Integer
   ↓
Comparable<Integer>

String
   ↓
Comparable<String>

Employee
   ↓
Comparable<Employee>
```

Therefore:

```java
<T extends Comparable<T>>
```

can work with all of them.

---

## 25. Key Takeaways

1. A recursive type bound occurs when a type parameter appears inside its own bound.

2. The most common example is:

```java
<T extends Comparable<T>>
```

3. It means `T` must implement `Comparable<T>`.

4. It establishes a relationship between `T` and another `T`.

5. It is a compile-time type-system feature, not runtime recursion.

6. It enables type-safe generic algorithms such as:

```java
max(T a, T b)
min(T a, T b)
```

7. Recursive bounds can be combined with multiple bounds:

```java
<T extends Number & Comparable<T>>
```

8. F-bounded polymorphism is a more advanced form of recursive generic typing:

```java
<T extends Base<T>>
```

9. Java's `Enum` hierarchy provides a famous example:

```text
E extends Enum<E>
```

10. Recursive bounds are especially important for SDE-2/SDE-3 interviews because they demonstrate a deeper understanding of Java's type system.

---

## 26. Related Topics

* [Upper-Bounded Type Parameters](01-Upper-Bounded-Type-Parameters.md)
* [Lower Bounds](02-Lower-Bounds.md)
* [Multiple Bounds](03-Multiple-Bounds.md)
* [F-Bounded Polymorphism](05-F-Bounded-Polymorphism.md)
* [Generic Classes](../01-Generics-Fundamentals/04-Generic-Classes.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Type Parameters](../01-Generics-Fundamentals/03-Type-Parameters.md)
* [Comparable and Comparator](../08-Collections-and-Generics/06-Comparable-and-Comparator.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)

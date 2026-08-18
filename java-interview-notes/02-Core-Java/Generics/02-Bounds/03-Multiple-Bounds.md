# Multiple Bounds

## 1. Overview

**Multiple bounds** allow a generic type parameter to be restricted by more than one type.

The syntax is:

```java
<T extends ClassType & Interface1 & Interface2>
```

For example:

```java
<T extends Number & Comparable<T>>
```

This means that `T` must:

1. Be `Number` or a subtype of `Number`
2. Implement `Comparable<T>`

Multiple bounds are useful when generic code needs to rely on **multiple capabilities** while maintaining compile-time type safety.

---

## 2. Why Do We Need Multiple Bounds?

Consider a generic method:

```java
public static <T> T process(T value) {
    return value;
}
```

The compiler only knows that `T` is an `Object`.

If we need:

* numeric operations from `Number`
* comparison from `Comparable`

we can express both requirements:

```java
public static <T extends Number & Comparable<T>> T process(T value) {
    return value;
}
```

Now the compiler knows that `T` provides both:

```text
Number
  ↓
numeric operations

Comparable<T>
  ↓
comparison operations
```

This allows generic code to use both sets of capabilities safely.

---

## 3. Syntax

The general syntax is:

```java
<T extends ClassType & Interface1 & Interface2>
```

Example:

```java
<T extends Number & Comparable<T>>
```

Multiple interfaces:

```java
<T extends Comparable<T> & Serializable>
```

Class plus multiple interfaces:

```java
<T extends Number & Comparable<T> & Serializable>
```

The important rule is:

> **At most one class can appear in the bounds, and if a class is present, it must appear first.**

---

## 4. Basic Example

```java
class DataProcessor<T extends Number & Comparable<T>> {

    public T max(T first, T second) {
        return first.compareTo(second) >= 0
                ? first
                : second;
    }

    public double toDouble(T value) {
        return value.doubleValue();
    }
}
```

Here:

```java
<T extends Number & Comparable<T>>
```

requires `T` to satisfy both bounds.

Therefore the class can use:

```java
value.doubleValue();
```

from `Number`, and:

```java
first.compareTo(second);
```

from `Comparable<T>`.

---

## 5. How It Works

Consider:

```java
<T extends Number & Comparable<T>>
```

Conceptually:

```text
                 T
                 │
        ┌────────┴────────┐
        │                 │
      Number         Comparable<T>
        │
        │
   numeric behavior
                          │
                          │
                    comparison behavior
```

The generic type must satisfy the complete contract:

```text
T
 ├── Number
 └── Comparable<T>
```

The compiler can therefore safely access members guaranteed by both bounds.

---

## 6. Multiple Interface Bounds

A type parameter can have multiple interface bounds.

Example:

```java
<T extends Comparable<T> & Serializable>
```

Here `T` must implement both:

```text
Comparable<T>
Serializable
```

Example:

```java
class DataHolder<T extends Comparable<T> & java.io.Serializable> {

    private final T value;

    public DataHolder(T value) {
        this.value = value;
    }

    public int compare(T other) {
        return value.compareTo(other);
    }
}
```

The compiler knows that `T` supports both interfaces.

---

## 7. Class + Interface Bounds

The most common form is:

```java
<T extends SomeClass & Interface>
```

Example:

```java
<T extends Number & Comparable<T>>
```

Here:

```text
Number
```

is the class bound.

And:

```text
Comparable<T>
```

is the interface bound.

The class must come first.

---

## 8. Why Must the Class Come First?

This is valid:

```java
<T extends Number & Comparable<T> & Serializable>
```

This is invalid:

```java
<T extends Comparable<T> & Number>
```

The reason is a Java language rule:

> If a class is used as a bound, it must be the first bound.

The compiler therefore expects:

```text
Class
  ↓
Interface
  ↓
Interface
  ↓
...
```

not:

```text
Interface
  ↓
Class
```

---

## 9. Only One Class Bound Is Allowed

This is invalid:

```java
<T extends Number & Integer>
```

because both:

```text
Number
Integer
```

are classes.

Java allows:

```text
At most one class bound
+
Zero or more interface bounds
```

Valid:

```java
<T extends Number & Comparable<T>>
```

Valid:

```java
<T extends Number & Comparable<T> & Serializable>
```

Invalid:

```java
<T extends Number & Integer>
```

---

## 10. Multiple Bounds with Generic Methods

Multiple bounds are frequently useful with generic methods.

Example:

```java
public static <T extends Number & Comparable<T>> T max(
        T first,
        T second
) {
    return first.compareTo(second) >= 0
            ? first
            : second;
}
```

Usage:

```java
Integer result = max(10, 20);
```

The compiler infers:

```text
T = Integer
```

and verifies that `Integer` satisfies:

```text
Number
Comparable<Integer>
```

---

## 11. Another Example with a Custom Class

Suppose:

```java
class BaseEntity {
    private final long id;

    public BaseEntity(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
```

And:

```java
interface Identifiable {
    String getIdentifier();
}
```

Then:

```java
interface Auditable {
    void audit();
}
```

We can define:

```java
class EntityProcessor<
        T extends BaseEntity & Identifiable & Auditable> {

    public void process(T entity) {
        System.out.println(entity.getId());
        System.out.println(entity.getIdentifier());
        entity.audit();
    }
}
```

Now `T` must satisfy all three contracts:

```text
BaseEntity
Identifiable
Auditable
```

The generic implementation can safely use methods from all of them.

---

## 12. Multiple Bounds as a Contract

Think of multiple bounds as a set of requirements.

For:

```java
<T extends BaseEntity & Identifiable & Auditable>
```

the contract is:

```text
T MUST:
    ↓
    extend BaseEntity
    AND
    implement Identifiable
    AND
    implement Auditable
```

This is effectively an intersection of capabilities.

Conceptually:

```text
T ∈ BaseEntity ∩ Identifiable ∩ Auditable
```

This mental model is useful for understanding advanced Java type systems.

---

## 13. Multiple Bounds vs Multiple Type Parameters

These are different concepts.

### Multiple bounds

```java
<T extends Number & Comparable<T>>
```

There is **one type parameter**:

```text
T
```

with multiple constraints.

### Multiple type parameters

```java
<K, V>
```

There are **two independent type parameters**.

Example:

```java
class Pair<K, V> {
    private K key;
    private V value;
}
```

So:

```text
<K, V>
```

means:

```text
two types
```

while:

```text
<T extends A & B>
```

means:

```text
one type
+
multiple constraints
```

---

## 14. Multiple Bounds and Type Safety

Without multiple bounds:

```java
public static <T> void process(T value) {
    // value.doubleValue(); // ❌
    // value.compareTo(value); // ❌
}
```

The compiler cannot guarantee those methods exist.

With:

```java
public static <T extends Number & Comparable<T>> void process(T value) {

    double numericValue = value.doubleValue();

    int comparison = value.compareTo(value);
}
```

both operations are type-safe.

The compiler knows:

```text
T extends Number
```

and:

```text
T implements Comparable<T>
```

---

## 15. Multiple Bounds with Interfaces Only

You do not need a class bound.

For example:

```java
<T extends Comparable<T> & java.io.Serializable>
```

Here all bounds are interfaces.

Example:

```java
class SortedValue<
        T extends Comparable<T> & java.io.Serializable> {

    private final T value;

    public SortedValue(T value) {
        this.value = value;
    }

    public int compareTo(T other) {
        return value.compareTo(other);
    }
}
```

This is valid because multiple interface bounds are allowed.

---

## 16. Multiple Bounds and Inheritance

Suppose:

```java
class Animal {
}

interface RunnableAnimal {
    void run();
}

interface Swimmable {
    void swim();
}
```

We can write:

```java
class AnimalProcessor<
        T extends Animal & RunnableAnimal & Swimmable> {

    public void process(T animal) {
        animal.run();
        animal.swim();
    }
}
```

The actual type must satisfy all requirements.

For example:

```java
class Duck extends Animal
        implements RunnableAnimal, Swimmable {

    @Override
    public void run() {
        System.out.println("Running");
    }

    @Override
    public void swim() {
        System.out.println("Swimming");
    }
}
```

Then:

```java
AnimalProcessor<Duck> processor =
        new AnimalProcessor<>();
```

is valid.

---

## 17. Multiple Bounds and Generic APIs

Multiple bounds are especially useful when designing reusable APIs.

For example:

```java
interface Entity {
    long getId();
}

interface Validatable {
    boolean isValid();
}

interface Persistable {
    void persist();
}
```

A generic processor can require all capabilities:

```java
class Service<
        T extends Entity & Validatable & Persistable> {

    public void process(T entity) {

        if (entity.isValid()) {
            System.out.println(entity.getId());
            entity.persist();
        }
    }
}
```

The API communicates its requirements directly through the type system.

This is preferable to accepting an unrestricted `Object` and performing runtime checks.

---

## 18. Multiple Bounds and Recursive Generics

A common advanced pattern is:

```java
<T extends Number & Comparable<T>>
```

Here the bound itself uses the type parameter:

```text
Comparable<T>
```

This is a form of **recursive type bound**.

A simpler example is:

```java
<T extends Comparable<T>>
```

This means:

```text
T must be comparable to another T
```

Combining it with a class bound:

```java
<T extends Number & Comparable<T>>
```

means:

```text
T must:
    1. Be a Number
    2. Be comparable to another T
```

This pattern is particularly important for SDE-2 and SDE-3 interviews.

---

## 19. Multiple Bounds and Erasure

Java implements Generics using **type erasure**.

For:

```java
<T extends Number & Comparable<T>>
```

the erasure of `T` is based on the **leftmost bound**:

```text
T → Number
```

Therefore:

```java
<T extends Number & Comparable<T>>
```

has an effective erased type of:

```java
Number
```

The compiler can insert casts where necessary to preserve generic behavior.

This is an important connection between:

```text
Multiple Bounds
       ↓
Type Erasure
       ↓
Leftmost Bound
```

---

## 20. Why the First Bound Matters

Consider:

```java
<T extends Number & Comparable<T>>
```

The first bound is:

```text
Number
```

Therefore the erased representation of `T` is effectively:

```text
Number
```

This is another reason Java requires:

```text
Class → Interfaces
```

instead of allowing arbitrary ordering.

For example:

```java
<T extends Comparable<T> & Number>
```

is not legal.

---

## 21. Multiple Bounds vs Interfaces

There is an important distinction between:

```java
<T extends SomeClass & Interface>
```

and:

```java
<T extends Interface1 & Interface2>
```

### Class + interfaces

The type must:

```text
extend the class
+
implement all interfaces
```

### Interfaces only

The type must:

```text
implement all interfaces
```

Both are valid forms of multiple bounds.

---

## 22. Common Mistakes

### Mistake 1: Using multiple classes

Invalid:

```java
<T extends Number & Integer>
```

Only one class bound is allowed.

---

### Mistake 2: Putting the class after interfaces

Invalid:

```java
<T extends Comparable<T> & Number>
```

Correct:

```java
<T extends Number & Comparable<T>>
```

---

### Mistake 3: Confusing bounds with multiple type parameters

This:

```java
<T extends A & B>
```

has one type parameter with two constraints.

This:

```java
<A, B>
```

has two independent type parameters.

---

### Mistake 4: Using `implements`

Invalid:

```java
<T implements Comparable<T>>
```

Correct:

```java
<T extends Comparable<T>>
```

---

### Mistake 5: Assuming any type satisfying one bound is valid

For:

```java
<T extends Number & Comparable<T>>
```

`T` must satisfy **both** constraints.

It is an intersection:

```text
Number AND Comparable<T>
```

not:

```text
Number OR Comparable<T>
```

---

## 23. Interview Questions

### SDE-1

#### Q1. What are multiple bounds in Java Generics?

Multiple bounds allow a generic type parameter to be restricted by multiple classes/interfaces.

Example:

```java
<T extends Number & Comparable<T>>
```

---

#### Q2. How many classes can appear in a multiple-bound declaration?

At most one.

---

#### Q3. How many interfaces can appear?

Multiple interfaces can be specified.

---

#### Q4. Where must the class bound appear?

Before all interface bounds.

---

#### Q5. Can we use `implements` in generic bounds?

No.

Use:

```java
extends
```

for both class and interface bounds.

---

### SDE-2

#### Q6. Explain:

```java
<T extends Number & Comparable<T>>
```

`T` must be a subtype of `Number` and must implement `Comparable<T>`.

This allows the generic code to use methods from both contracts.

---

#### Q7. Why is this invalid?

```java
<T extends Comparable<T> & Number>
```

Because the class bound, `Number`, must appear before interface bounds.

---

#### Q8. What is the difference between `<T extends A & B>` and `<A, B>`?

`<T extends A & B>` declares one type parameter with multiple constraints.

`<A, B>` declares two independent type parameters.

---

#### Q9. What happens if a type satisfies only one bound?

It cannot be used as the type argument.

All bounds must be satisfied.

---

#### Q10. Why are multiple bounds useful?

They allow generic code to depend on multiple capabilities while preserving compile-time type safety.

---

### SDE-3

#### Q11. What is the conceptual meaning of multiple bounds?

Multiple bounds can be viewed as an intersection of types.

For:

```java
<T extends A & B & C>
```

the type `T` must satisfy:

```text
A ∩ B ∩ C
```

---

#### Q12. How does type erasure work with multiple bounds?

The type variable is erased to its leftmost bound.

For:

```java
<T extends Number & Comparable<T>>
```

the effective erasure is:

```text
Number
```

---

#### Q13. Why must the first bound be a class if a class is present?

Because Java's type-erasure model uses the first bound as the erased type of the type variable.

The language therefore requires the class bound to appear first.

---

#### Q14. Can multiple bounds contain generic interfaces?

Yes.

Example:

```java
<T extends Comparable<T> & java.io.Serializable>
```

---

#### Q15. Can a type parameter have only interface bounds?

Yes.

Example:

```java
<T extends Comparable<T> & java.io.Serializable>
```

---

## 24. Interview Traps

### Trap 1

Is this valid?

```java
<T extends Number & Integer>
```

**No.**

Both are classes.

---

### Trap 2

Is this valid?

```java
<T extends Comparable<T> & Serializable>
```

**Yes.**

Both are interfaces.

---

### Trap 3

Is this valid?

```java
<T extends Number & Comparable<T> & Serializable>
```

**Yes.**

One class followed by multiple interfaces.

---

### Trap 4

Is this valid?

```java
<T extends Comparable<T> & Number>
```

**No.**

The class must appear first.

---

### Trap 5

Does:

```java
<T extends A & B>
```

mean `T` can be either `A` or `B`?

**No.**

It must satisfy **both** bounds.

---

### Trap 6

Does:

```java
<T extends Number & Comparable<T>>
```

mean `T` is exactly `Number`?

**No.**

`T` can be a subtype of `Number` that also implements `Comparable<T>`.

---

## 25. Mental Model

Think of multiple bounds as a **capability contract**.

For:

```java
<T extends Number & Comparable<T> & Serializable>
```

the compiler is saying:

```text
                T
                │
       ┌────────┼─────────┐
       ↓        ↓         ↓
    Number  Comparable  Serializable
       │        │         │
       ↓        ↓         ↓
   numeric   compare   serialize
   behavior   behavior   behavior
```

`T` must satisfy **all three** requirements.

The simplest mental model is:

```text
<T extends A & B & C>

        means

T must satisfy:
    A
    AND
    B
    AND
    C
```

---

## 26. Key Takeaways

1. Multiple bounds allow one type parameter to have multiple constraints.

2. The syntax is:

```java
<T extends Class & Interface1 & Interface2>
```

3. At most one class can be used.

4. Multiple interfaces are allowed.

5. If a class is present, it must be the first bound.

6. `extends` is used even for interface bounds.

7. All bounds must be satisfied.

8. Multiple bounds represent an intersection of capabilities.

9. Example:

```java
<T extends Number & Comparable<T>>
```

means:

```text
T is a Number
AND
T is Comparable<T>
```

10. The leftmost bound is important because it determines the effective erasure of the type variable.

11. Multiple bounds are useful for designing strongly typed generic APIs.

12. They are closely related to recursive generic bounds, type erasure, and advanced Java type-system concepts.

---

## 27. Related Topics

* [Upper-Bounded Type Parameters](01-Upper-Bounded-Type-Parameters.md)
* [Lower Bounds](02-Lower-Bounds.md)
* [Recursive Type Bounds](04-Recursive-Type-Bounds.md)
* [F-Bounded Polymorphism](05-F-Bounded-Polymorphism.md)
* [Generic Classes](../01-Generics-Fundamentals/04-Generic-Classes.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Multiple Type Parameters](../01-Generics-Fundamentals/08-Multiple-Type-Parameters.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)
* [Bridge Methods](../05-Type-Erasure/04-Bridge-Methods.md)

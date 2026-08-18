# Lower-Bounded Wildcards in Java

## 1. Definition

A **lower-bounded wildcard** restricts an unknown generic type to a specific type or one of its **supertypes**.

The syntax is:

```java
? super T
```

For example:

```java
List<? super Integer>
```

means:

> A `List` whose element type is `Integer` or a superclass of `Integer`.

Possible types include:

```text
List<Integer>
List<Number>
List<Object>
```

The exact type is unknown, but we know its lower bound:

```text
Object
  ↑
Number
  ↑
Integer
```

Lower-bounded wildcards are primarily useful when a generic structure is a **consumer** of values.

---

## 2. Why Does It Exist?

Java Generics are invariant.

Even though:

```text
Integer extends Number
```

this is not valid:

```java
List<Integer> integers = new ArrayList<>();

// List<Number> numbers = integers; // ❌
```

Similarly:

```java
List<Number> numbers = new ArrayList<>();

// List<Object> objects = numbers; // ❌
```

Lower-bounded wildcards allow us to express:

> "This collection can consume values of type `T`, regardless of whether its actual type is `T`, a superclass of `T`, or `Object`."

For example:

```java
List<? super Integer> numbers;
```

can refer to:

```text
List<Integer>
List<Number>
List<Object>
```

This is useful when we want to **write values into a generic structure safely**.

---

## 3. Syntax

The general syntax is:

```java
? super T
```

Examples:

```java
List<? super Integer>
List<? super Number>
Collection<? super Employee>
Set<? super Dog>
```

The key rule is:

```text
? super T
```

means:

> Unknown type that is `T` or a superclass of `T`.

For:

```java
List<? super Integer>
```

the possible element types include:

```text
Integer
Number
Object
```

---

## 4. Basic Example

Consider:

```java
public static void addNumbers(
        List<? super Integer> numbers
) {
    numbers.add(10);
    numbers.add(20);
    numbers.add(30);
}
```

This method can accept:

```java
List<Integer>
List<Number>
List<Object>
```

For example:

```java
List<Integer> integers = new ArrayList<>();

addNumbers(integers);
```

or:

```java
List<Number> numbers = new ArrayList<>();

addNumbers(numbers);
```

or:

```java
List<Object> objects = new ArrayList<>();

addNumbers(objects);
```

All are valid because each list can safely store an `Integer`.

---

## 5. How It Works

Consider:

```java
List<Number> numbers = new ArrayList<>();

List<? super Integer> values = numbers;
```

The actual list is:

```text
ArrayList<Number>
```

but the reference type says:

```text
List<? super Integer>
```

The compiler knows:

```text
The actual element type is Integer or a superclass of Integer.
```

Conceptually:

```text
List<? super Integer>
        |
        +-- List<Integer>
        +-- List<Number>
        +-- List<Object>
```

Because all of these can safely store an `Integer`, this is valid:

```java
values.add(10);
```

---

## 6. Adding to `List<? super T>`

This is the primary use case.

Consider:

```java
List<? super Integer> values = new ArrayList<Number>();

values.add(10);
values.add(20);
```

This is safe.

Why?

Because the actual list must be one of:

```text
List<Integer>
List<Number>
List<Object>
```

Every one of these can store an `Integer`.

Therefore:

```java
values.add(10);
```

is always type-safe.

---

## 7. What Can You Add?

For:

```java
List<? super Integer> values;
```

you can safely add:

```java
Integer
```

and subclasses of `Integer`, if there were any.

Since `Integer` is `final`, practically this means:

```java
values.add(Integer.valueOf(10));
```

is safe.

For a non-final type:

```java
List<? super Dog> animals;
```

you can add:

```text
Dog
Dog subclasses
```

because any `Dog` is guaranteed to be accepted by a collection whose element type is:

```text
Dog
Animal
Object
```

---

## 8. Reading from `List<? super T>`

This is where lower-bounded wildcards become less intuitive.

Consider:

```java
List<? super Integer> values;
```

You cannot safely assume that the returned value is an `Integer`.

For example, the actual list might be:

```java
List<Object>
```

and could contain:

```text
String
Integer
Double
Employee
```

Therefore:

```java
Object value = values.get(0);
```

is safe.

But:

```java
// Integer value = values.get(0); // ❌
```

is not safe.

The only generally safe type for reading is:

```java
Object
```

---

## 9. Why Can't We Read as `Integer`?

Suppose:

```java
List<Object> objects = new ArrayList<>();

objects.add("Java");
objects.add(100);

List<? super Integer> values = objects;
```

Now:

```java
Object value = values.get(0);
```

returns:

```text
"Java"
```

It would be unsafe to assume:

```java
Integer value = values.get(0);
```

because the underlying collection could contain any `Object`.

Therefore:

```text
Lower-bounded wildcard:

Write → Safe for T
Read  → Only safely as Object
```

---

## 10. `? super T` and the Consumer Concept

A lower-bounded wildcard is commonly associated with a **consumer**.

Consider:

```java
List<? super Integer> values;
```

The list can **consume** `Integer` values:

```java
values.add(10);
values.add(20);
```

Therefore:

```text
Consumer → ? super T
```

This forms the second half of the PECS rule:

> **Producer Extends, Consumer Super**

So:

```text
Producer → ? extends T
Consumer → ? super T
```

---

## 11. Upper Bound vs Lower Bound

This is one of the most important comparisons.

### Upper-Bounded

```java
List<? extends Number>
```

Possible types:

```text
List<Integer>
List<Double>
List<Float>
List<Number>
```

Primary operation:

```text
Read
```

Safe read:

```java
Number number = list.get(0);
```

---

### Lower-Bounded

```java
List<? super Integer>
```

Possible types:

```text
List<Integer>
List<Number>
List<Object>
```

Primary operation:

```text
Write
```

Safe write:

```java
list.add(10);
```

Safe read:

```java
Object value = list.get(0);
```

---

## 12. Side-by-Side Comparison

```text
┌──────────────────────────────┬──────────────────────────────┐
│ Upper Bound                  │ Lower Bound                  │
├──────────────────────────────┼──────────────────────────────┤
│ ? extends T                  │ ? super T                   │
│                              │                              │
│ Unknown subtype of T         │ Unknown supertype of T       │
│                              │                              │
│ Producer                     │ Consumer                     │
│                              │                              │
│ Read as T                    │ Write T                      │
│                              │                              │
│ Writing restricted           │ Reading as Object             │
└──────────────────────────────┴──────────────────────────────┘
```

The core memory rule:

```text
extends → read
super    → write
```

---

## 13. Example with Custom Classes

Consider:

```java
class Animal {
    public void eat() {
        System.out.println("Eating");
    }
}

class Dog extends Animal {
    public void bark() {
        System.out.println("Barking");
    }
}

class Puppy extends Dog {
    public void play() {
        System.out.println("Playing");
    }
}
```

Now:

```java
List<? super Dog> animals;
```

can refer to:

```text
List<Dog>
List<Animal>
List<Object>
```

We can safely add:

```java
animals.add(new Dog());
animals.add(new Puppy());
```

because both are safely assignable to `Dog`.

But:

```java
// Dog dog = animals.get(0); // ❌
```

is not safe because the actual list could be:

```java
List<Object>
```

Therefore:

```java
Object value = animals.get(0);
```

is the safe read.

---

## 14. Why `List<Object>` Is Different

Consider:

```java
List<Object> objects = new ArrayList<>();
```

This is a concrete list whose element type is exactly `Object`.

But:

```java
List<? super Integer> values = objects;
```

means:

> Some list whose element type is `Integer` or a superclass of `Integer`.

Therefore:

```text
List<Object>
```

is one possible implementation of:

```text
List<? super Integer>
```

but the wildcard is more general.

For example:

```java
List<Integer> integers = new ArrayList<>();

List<? super Integer> values = integers;
```

is also valid.

---

## 15. Generic Method Example

A classic use case is a method that copies values from one collection to another.

Conceptually:

```java
public static <T> void copy(
        List<? super T> destination,
        List<? extends T> source
) {
    for (T value : source) {
        destination.add(value);
    }
}
```

This is an extremely important Generic API pattern.

The source:

```java
List<? extends T>
```

is a **producer**.

The destination:

```java
List<? super T>
```

is a **consumer**.

Example:

```java
List<Integer> source = List.of(1, 2, 3);

List<Number> destination = new ArrayList<>();

copy(destination, source);
```

This works because:

```text
Integer extends Number
```

and therefore:

```text
source can produce Integer
destination can consume Integer
```

---

## 16. Real-World Java Example: `Collections.copy`

The Java Collections API uses this exact idea.

Conceptually, the signature is:

```java
public static <T> void copy(
        List<? super T> dest,
        List<? extends T> src
)
```

This allows the destination and source to have compatible but different generic types.

For example:

```java
List<Integer> source = List.of(1, 2, 3);

List<Number> destination =
        new ArrayList<>(Arrays.asList(0, 0, 0));

Collections.copy(destination, source);
```

Here:

```text
Source:
List<Integer>
     ↓
? extends T
     ↓
Produces Integer

Destination:
List<Number>
     ↓
? super T
     ↓
Consumes Integer
```

This is one of the best real-world examples of why lower-bounded wildcards exist.

---

## 17. `Comparator<? super T>`

Another important real-world use is:

```java
Comparator<? super T>
```

Suppose:

```java
class Animal {
    String name;
}

class Dog extends Animal {
}
```

We can have:

```java
Comparator<Animal> comparator = ...;
```

and use it where a:

```java
Comparator<Dog>
```

would otherwise be expected.

Why?

A comparator capable of comparing `Animal` objects can also compare `Dog` objects because:

```text
Dog IS-A Animal
```

This is why Java APIs commonly use:

```java
Comparator<? super T>
```

It makes APIs more flexible while maintaining type safety.

---

## 18. Lower-Bounded Wildcards and PECS

PECS stands for:

> **Producer Extends, Consumer Super**

For a collection:

### Producer

If we are taking values **out**:

```java
List<? extends T>
```

Example:

```java
T value = source.get(0);
```

The collection produces values.

---

### Consumer

If we are putting values **into**:

```java
List<? super T>
```

Example:

```java
destination.add(value);
```

The collection consumes values.

Therefore:

```text
                 PECS

        ┌────────────────────┐
        │                    │
        ▼                    ▼
   Producer              Consumer
        │                    │
        ▼                    ▼
 ? extends T            ? super T
        │                    │
        ▼                    ▼
      READ                WRITE
```

---

## 19. Common Mistakes

### Mistake 1: Thinking `super` Means Only the Parent Class

For:

```java
List<? super Integer>
```

the possible types include:

```text
Integer
Number
Object
```

It does not mean "only the immediate parent."

---

### Mistake 2: Assuming You Can Read `Integer`

Incorrect:

```java
List<? super Integer> values;

// Integer value = values.get(0); // ❌
```

The actual list could be:

```java
List<Object>
```

Therefore the safe type is:

```java
Object value = values.get(0);
```

---

### Mistake 3: Thinking `super` Means You Cannot Add

The opposite is true.

Lower-bounded wildcards are specifically useful for safely adding values of the lower-bound type.

```java
List<? super Integer> values;

values.add(10); // ✅
```

---

### Mistake 4: Confusing `List<? super Integer>` with `List<Object>`

They are not the same.

```text
List<Object>
    ↓
One exact type: Object

List<? super Integer>
    ↓
Possible types:
Integer
Number
Object
```

---

### Mistake 5: Memorizing PECS Without Understanding It

Don't just memorize:

```text
extends = read
super = write
```

Understand why.

For:

```java
? extends T
```

the exact subtype is unknown, so writing is unsafe.

For:

```java
? super T
```

the exact supertype is unknown, but every possible type can safely accept a `T`.

---

## 20. Interview Questions

### SDE-1

#### Q1. What is a lower-bounded wildcard?

A lower-bounded wildcard uses:

```java
? super T
```

and represents an unknown type that is `T` or a superclass of `T`.

---

#### Q2. What does `List<? super Integer>` mean?

It can represent:

```text
List<Integer>
List<Number>
List<Object>
```

because all of these can safely consume an `Integer`.

---

#### Q3. Can you add an Integer to `List<? super Integer>`?

Yes.

```java
List<? super Integer> values = new ArrayList<Number>();

values.add(10); // ✅
```

---

#### Q4. What type can you safely read from `List<? super Integer>`?

Only `Object` is generally safe:

```java
Object value = values.get(0);
```

---

### SDE-2

#### Q5. Why is `? super T` useful?

It allows a method to accept collections whose element type is `T` or any superclass of `T`, while safely adding `T` values.

---

#### Q6. Explain PECS.

PECS means:

```text
Producer Extends
Consumer Super
```

Use:

```java
? extends T
```

when reading/producing values.

Use:

```java
? super T
```

when writing/consuming values.

---

#### Q7. Why can we add `Integer` to `List<? super Integer>`?

Because every possible actual type can store an `Integer`:

```text
List<Integer>
List<Number>
List<Object>
```

Therefore the operation is type-safe.

---

#### Q8. Why can't we read an `Integer` from `List<? super Integer>`?

Because the actual list may be:

```java
List<Object>
```

and the object at a particular position may not be an `Integer`.

Therefore only `Object` is guaranteed.

---

### SDE-3

#### Q9. Explain the type-safety guarantee of `? super T`.

For:

```java
List<? super T>
```

the captured type `CAP` satisfies:

```text
T <: CAP <: Object
```

Any `T` is therefore assignable to `CAP`.

This makes:

```java
list.add(T)
```

safe.

However, retrieving a value gives only `CAP`, whose exact type is unknown, so the value can safely be treated only as `Object`.

---

#### Q10. Explain why `Collections.copy()` uses both `extends` and `super`.

Its conceptual signature is:

```java
<T> void copy(
    List<? super T> destination,
    List<? extends T> source
)
```

The source is a producer:

```text
? extends T
```

and the destination is a consumer:

```text
? super T
```

This allows compatible type hierarchies such as:

```text
List<Integer> → source
List<Number>  → destination
```

while preserving compile-time type safety.

---

#### Q11. Why does `Comparator` commonly use `Comparator<? super T>`?

A comparator that can compare values of a superclass can also compare values of a subclass.

For example:

```text
Animal
  ↑
 Dog
```

A:

```java
Comparator<Animal>
```

can safely compare `Dog` instances.

Using:

```java
Comparator<? super Dog>
```

therefore makes APIs more flexible than requiring exactly:

```java
Comparator<Dog>
```

---

#### Q12. What is the biggest difference between `? extends T` and `? super T`?

```text
? extends T
    ↓
Unknown subtype of T
    ↓
Safe to READ as T
    ↓
Producer

? super T
    ↓
Unknown supertype of T
    ↓
Safe to WRITE T
    ↓
Consumer
```

This is the foundation of PECS.

---

## 21. Mental Model

Think of:

```java
List<? super Integer>
```

as a **container that promises it can accept an `Integer`**.

The container could actually be:

```text
List<Integer>
List<Number>
List<Object>
```

No matter which one it is:

```java
list.add(10);
```

is safe.

But when taking something out:

```java
Object value = list.get(0);
```

is all you can safely assume.

The complete mental model is:

```text
             ? super Integer
                    │
       ┌────────────┼────────────┐
       ↓            ↓            ↓
 List<Integer>  List<Number>  List<Object>
       │            │            │
       └────────────┼────────────┘
                    │
                    ▼
            All can accept Integer
```

Compare this with the upper bound:

```text
             ? extends Number
                    │
       ┌────────────┼────────────┐
       ↓            ↓            ↓
 List<Integer>  List<Double>  List<Float>
       │            │            │
       └────────────┼────────────┘
                    │
                    ▼
            All produce Number
```

So remember:

```text
? extends T
    → "Give me T values"
    → Producer
    → Read

? super T
    → "Give me a place to put T values"
    → Consumer
    → Write
```

---

## 22. Key Takeaways

* `? super T` is a **lower-bounded wildcard**.
* It represents an unknown type that is `T` or a superclass of `T`.
* `List<? super Integer>` can represent `List<Integer>`, `List<Number>`, or `List<Object>`.
* You can safely add `Integer` values.
* You can safely add subclasses of `T`.
* Values read from `List<? super T>` can generally only be treated as `Object`.
* Lower-bounded wildcards are primarily used for **consumers**.
* `? extends T` is associated with producers.
* `? super T` is associated with consumers.
* This relationship forms **PECS: Producer Extends, Consumer Super**.
* `Collections.copy()` is an important real-world example.
* `Comparator<? super T>` is another important real-world use.
* Understanding why writing is safe and reading is restricted is more important than memorizing the syntax.

---

## 23. Related Topics

* [What Are Wildcards?](./01-What-Are-Wildcards.md)
* [Unbounded Wildcards](./02-Unbounded-Wildcards.md)
* [Upper-Bounded Wildcards](./03-Upper-Bounded-Wildcards.md)
* [PECS](./05-PECS.md)
* [Extends vs Super](./06-Extends-vs-Super.md)
* [Wildcard Capture](./07-Wildcard-Capture.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Upper-Bounded Type Parameters](../02-Bounds/01-Upper-Bounded-Type-Parameters.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)

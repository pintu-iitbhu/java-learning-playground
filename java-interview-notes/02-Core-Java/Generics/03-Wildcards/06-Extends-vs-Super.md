# Extends vs Super in Java Generics

## 1. Definition

`? extends T` and `? super T` are **bounded wildcards** used to control which generic types can be passed to an API.

They solve different problems:

```text
? extends T
    ↓
Unknown subtype of T
    ↓
Producer
    ↓
Primarily read values

? super T
    ↓
Unknown supertype of T
    ↓
Consumer
    ↓
Primarily write values
```

The core rule is:

> **Producer Extends, Consumer Super (PECS).**

---

## 2. Why Does It Exist?

Java Generics are **invariant**.

Even though:

```text
Integer extends Number
```

this is not valid:

```java
List<Integer> integers = new ArrayList<>();

// List<Number> numbers = integers; // ❌
```

Likewise:

```java
List<Number> numbers = new ArrayList<>();

// List<Object> objects = numbers; // ❌
```

Wildcards allow us to express safe relationships between these types.

For example:

```java
List<? extends Number> numbers = integers;
```

and:

```java
List<? super Integer> values = numbers;
```

These provide controlled variance while preserving type safety.

---

## 3. Syntax

### Upper-Bounded Wildcard

```java
? extends T
```

Example:

```java
List<? extends Number>
```

Meaning:

> A list of some unknown type that is `Number` or a subtype of `Number`.

Possible types:

```text
List<Integer>
List<Double>
List<Float>
List<Number>
```

---

### Lower-Bounded Wildcard

```java
? super T
```

Example:

```java
List<? super Integer>
```

Meaning:

> A list of some unknown type that is `Integer` or a superclass of `Integer`.

Possible types:

```text
List<Integer>
List<Number>
List<Object>
```

---

## 4. Basic Example

### `extends`

```java
List<Integer> integers = new ArrayList<>();

List<? extends Number> numbers = integers;

Number value = numbers.get(0);
```

Reading is safe because every possible element is a `Number`.

But:

```java
// numbers.add(10); // ❌
```

is not safe.

---

### `super`

```java
List<Number> numbers = new ArrayList<>();

List<? super Integer> values = numbers;

values.add(10);
```

Writing an `Integer` is safe.

But:

```java
// Integer value = values.get(0); // ❌
```

is not safe.

The safe read is:

```java
Object value = values.get(0);
```

---

## 5. How It Works

The difference becomes clearer if we think about the **unknown captured type**.

### `? extends T`

Conceptually:

```text
? extends T
     ↓
CAP extends T
```

The exact type `CAP` is unknown.

For example:

```text
CAP = Integer
CAP = Double
CAP = Float
```

Since:

```text
CAP extends T
```

we know:

```text
CAP → T
```

Therefore values of `CAP` can safely be read as `T`.

But we cannot safely put an arbitrary `T` into the collection because:

```text
T may be broader than CAP
```

---

### `? super T`

Conceptually:

```text
? super T
     ↓
T extends CAP
```

The exact type `CAP` is unknown.

For example:

```text
CAP = Integer
CAP = Number
CAP = Object
```

Since:

```text
T extends CAP
```

every `T` can safely be stored in `CAP`.

Therefore writing `T` is safe.

But reading `CAP` does not guarantee `T`.

---

## 6. Reading vs Writing

This is the most important comparison.

| Wildcard      | Read       | Write       |
| ------------- | ---------- | ----------- |
| `? extends T` | `T` ✅      | `T` ❌       |
| `? super T`   | `Object` ✅ | `T` ✅       |
| `?`           | `Object` ✅ | `null` only |
| `<T>`         | `T` ✅      | `T` ✅       |

For example:

```java
List<? extends Number> producer;
```

You can:

```java
Number number = producer.get(0);
```

But not:

```java
// producer.add(10); // ❌
```

For:

```java
List<? super Integer> consumer;
```

you can:

```java
consumer.add(10);
```

But:

```java
Object value = consumer.get(0);
```

is the safe read.

---

## 7. Possible Types

### `? extends Number`

```java
List<? extends Number>
```

can represent:

```text
List<Integer>
List<Double>
List<Float>
List<Long>
List<Number>
```

Conceptually:

```text
             Number
                ↑
     ┌──────────┼──────────┐
     │          │          │
 Integer     Double      Float
```

The actual type must be somewhere **below `Number`**.

---

### `? super Integer`

```java
List<? super Integer>
```

can represent:

```text
List<Integer>
List<Number>
List<Object>
```

Conceptually:

```text
Object
   ↑
Number
   ↑
Integer
```

The actual type must be somewhere **above `Integer`**.

---

## 8. Why `extends` Is Read-Oriented

Consider:

```java
List<? extends Number> numbers;
```

The actual type could be:

```text
List<Integer>
```

or:

```text
List<Double>
```

Suppose Java allowed:

```java
numbers.add(10);
```

If the actual list were:

```text
List<Double>
```

we would be inserting an `Integer` into a `List<Double>`.

That violates type safety.

Therefore writes are prohibited.

But reading:

```java
Number number = numbers.get(0);
```

is always safe because the actual element type is guaranteed to extend `Number`.

---

## 9. Why `super` Is Write-Oriented

Consider:

```java
List<? super Integer> values;
```

The actual type could be:

```text
List<Integer>
List<Number>
List<Object>
```

All of these can safely store:

```text
Integer
```

Therefore:

```java
values.add(10);
```

is always safe.

But consider reading.

The actual list might be:

```java
List<Object>
```

and contain:

```text
"Java"
10
10.5
```

Therefore:

```java
Object value = values.get(0);
```

is safe.

But:

```java
Integer value = values.get(0);
```

is not guaranteed to be safe.

---

## 10. The Most Important Comparison

Consider:

```java
List<? extends Number> producer;
List<? super Integer> consumer;
```

### Producer

```java
Number number = producer.get(0);
```

The collection gives us a value.

```text
Collection
    ↓
Number
```

Therefore:

```text
extends
```

---

### Consumer

```java
consumer.add(10);
```

We give a value to the collection.

```text
Integer
    ↓
Collection
```

Therefore:

```text
super
```

---

## 11. `extends` vs `super` with Custom Classes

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

### Upper Bound

```java
List<? extends Animal> animals;
```

Possible types:

```text
List<Animal>
List<Dog>
List<Puppy>
```

We can safely read:

```java
Animal animal = animals.get(0);
```

But:

```java
// animals.add(new Dog()); // ❌
```

---

### Lower Bound

```java
List<? super Dog> animals;
```

Possible types:

```text
List<Dog>
List<Animal>
List<Object>
```

We can safely write:

```java
animals.add(new Dog());
animals.add(new Puppy());
```

But:

```java
// Dog dog = animals.get(0); // ❌
```

The safe read is:

```java
Object value = animals.get(0);
```

---

## 12. `extends` vs `super` and PECS

PECS gives us the shortcut:

```text
Producer → Extends
Consumer → Super
```

### Producer

```java
List<? extends Animal>
```

The list produces `Animal` values:

```java
Animal animal = list.get(0);
```

### Consumer

```java
List<? super Dog>
```

The list consumes `Dog` values:

```java
list.add(new Dog());
```

Therefore:

```text
         PECS

Producer ──────────→ ? extends T
                          │
                          ▼
                        READ

Consumer ──────────→ ? super T
                          │
                          ▼
                        WRITE
```

---

## 13. `extends` vs `super` vs Unbounded `?`

There are three important wildcard forms:

### Unbounded

```java
List<?>
```

Meaning:

> List of some unknown type.

Safe operations:

```java
Object value = list.get(0);
list.add(null);
```

---

### Upper Bound

```java
List<? extends Number>
```

Meaning:

> List of some unknown subtype of `Number`.

Safe operation:

```java
Number value = list.get(0);
```

---

### Lower Bound

```java
List<? super Integer>
```

Meaning:

> List of some unknown supertype of `Integer`.

Safe operation:

```java
list.add(10);
```

---

## 14. `extends` vs `super` vs `<T>`

This comparison is especially important for interviews.

### Wildcard — Producer

```java
void process(List<? extends Number> list)
```

Use when:

```text
I only need to read Number values.
```

---

### Wildcard — Consumer

```java
void process(List<? super Integer> list)
```

Use when:

```text
I need to put Integer values into the list.
```

---

### Type Parameter

```java
<T> void process(List<T> list)
```

Use when:

```text
I need to know and preserve the exact type.
```

For example:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

---

## 15. Real-World Example: Copying Collections

Consider:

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

This signature demonstrates both forms.

### Source

```java
List<? extends T>
```

The source produces `T`.

### Destination

```java
List<? super T>
```

The destination consumes `T`.

Example:

```java
List<Integer> source = List.of(1, 2, 3);

List<Number> destination =
        new ArrayList<>(Arrays.asList(0, 0, 0));

copy(destination, source);
```

The type relationship is:

```text
Integer
   ↓
T
   ↓
Number
```

The source can produce `Integer`.

The destination can consume `Integer`.

---

## 16. Real-World Example: `Comparator<? super T>`

Java commonly uses:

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

A:

```java
Comparator<Animal>
```

can compare `Dog` objects because:

```text
Dog extends Animal
```

Therefore:

```java
Comparator<? super Dog>
```

can accept a comparator of:

```text
Dog
Animal
Object
```

where type compatibility permits.

This is why APIs such as sorting methods use lower-bounded comparators.

---

## 17. Real-World Example: Streams

Consider:

```java
<R> Stream<R> map(
    Function<? super T, ? extends R> mapper
)
```

This signature contains both wildcard forms.

The function:

```text
T → R
```

has two roles.

### Input

The function consumes `T`.

Therefore:

```java
? super T
```

### Output

The function produces `R`.

Therefore:

```java
? extends R
```

So:

```text
Function<? super T, ? extends R>
        │                 │
        ▼                 ▼
    Consumer          Producer
        │                 │
        ▼                 ▼
    ? super T          ? extends R
```

This is PECS applied to a functional interface.

---

## 18. Common Mistakes

### Mistake 1: Thinking `extends` Means "Can Add Subclasses"

This is incorrect.

```java
List<? extends Number>
```

does not mean:

```text
"I can add any subclass of Number."
```

It means:

```text
"The list contains some unknown subtype of Number."
```

---

### Mistake 2: Thinking `super` Means "Only Parent"

For:

```java
List<? super Integer>
```

the possibilities include:

```text
Integer
Number
Object
```

not just `Number`.

---

### Mistake 3: Reading `? super T` as `T`

Incorrect:

```java
List<? super Integer> list;

// Integer value = list.get(0); // ❌
```

Only `Object` is guaranteed.

---

### Mistake 4: Writing to `? extends T`

Incorrect:

```java
List<? extends Number> list;

// list.add(10); // ❌
```

The actual subtype is unknown.

---

### Mistake 5: Thinking `List<? extends Number>` Is `List<Number>`

These are different:

```text
List<Number>
    → exact type = Number
    → can add Number

List<? extends Number>
    → unknown subtype of Number
    → cannot safely add Number
```

---

### Mistake 6: Using PECS Without Considering the Operation

PECS is based on **data flow**.

Ask:

> Does this generic object produce values, consume values, or need to do both?

Do not simply look at whether the parameter is a method input.

---

## 19. Interview Questions

### SDE-1

#### Q1. What is the difference between `? extends T` and `? super T`?

```text
? extends T
    → T or subtype
    → Producer
    → Read as T

? super T
    → T or supertype
    → Consumer
    → Write T
```

---

#### Q2. Can you add values to `List<? extends Number>`?

No.

The exact subtype is unknown.

```java
// list.add(10); // ❌
```

---

#### Q3. Can you add an Integer to `List<? super Integer>`?

Yes.

```java
list.add(10); // ✅
```

All possible actual types can safely store an `Integer`.

---

#### Q4. What can you read from `List<? super Integer>`?

Only `Object` is generally guaranteed:

```java
Object value = list.get(0);
```

---

### SDE-2

#### Q5. Explain PECS.

PECS means:

```text
Producer Extends
Consumer Super
```

Use:

```java
? extends T
```

when the object produces values.

Use:

```java
? super T
```

when the object consumes values.

---

#### Q6. Why can't we add an Integer to `List<? extends Number>`?

Because the actual list could be:

```text
List<Double>
```

Adding an `Integer` would violate the actual list's type.

---

#### Q7. Why can we add an Integer to `List<? super Integer>`?

Because the actual list must be one of:

```text
List<Integer>
List<Number>
List<Object>
```

and all can store an `Integer`.

---

#### Q8. When should you use `<T>` instead of `? extends T`?

Use `<T>` when you need to name or preserve the exact type.

For example:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

---

#### Q9. Why does `Collections.copy()` use both `extends` and `super`?

Because:

```text
Source      → Producer → ? extends T
Destination → Consumer → ? super T
```

The source produces values and the destination consumes them.

---

### SDE-3

#### Q10. Explain `? extends T` using capture conversion.

Conceptually:

```text
List<? extends T>
```

becomes:

```text
List<CAP>
```

where:

```text
CAP extends T
```

Therefore:

```text
CAP → T
```

so values of `CAP` can safely be read as `T`.

However, an arbitrary `T` cannot safely be written because:

```text
T may be broader than CAP.
```

---

#### Q11. Explain `? super T` using capture conversion.

Conceptually:

```text
List<? super T>
```

becomes:

```text
List<CAP>
```

where:

```text
T extends CAP
```

Therefore any `T` can safely be assigned to `CAP`, making writes safe.

However, reading `CAP` does not guarantee `T`, so the result can safely be treated only as `Object`.

---

#### Q12. Why is `Function<? super T, ? extends R>` a perfect example of PECS?

Because a function:

```text
T → R
```

has two directions.

Input:

```text
T enters the function
    ↓
Consumer
    ↓
? super T
```

Output:

```text
R leaves the function
    ↓
Producer
    ↓
? extends R
```

Therefore:

```java
Function<? super T, ? extends R>
```

maximizes flexibility while maintaining type safety.

---

#### Q13. What happens when a generic object both produces and consumes values?

If both operations must work with the same exact type, a named type parameter is often more appropriate:

```java
<T> void process(List<T> list)
```

This preserves the type relationship.

---

#### Q14. Explain `extends` vs `super` in terms of type hierarchy.

For:

```java
? extends T
```

the captured type satisfies:

```text
CAP <: T
```

For:

```java
? super T
```

the captured type satisfies:

```text
T <: CAP
```

Therefore:

```text
? extends T
    ↓
CAP is narrower than T
    ↓
Safe read as T

? super T
    ↓
CAP is broader than T
    ↓
Safe write of T
```

---

## 20. Mental Model

Don't memorize the syntax first.

Visualize the hierarchy.

### `? extends Number`

```text
             Number
                ↑
       ┌────────┼────────┐
       │        │        │
    Integer   Double   Float
       │        │        │
       └────────┼────────┘
                │
                ▼
       List<? extends Number>

       "I don't know which
        subtype this is."

       READ → Number
       WRITE → ❌
```

---

### `? super Integer`

```text
             Object
                ↑
             Number
                ↑
             Integer
                │
                ▼
       List<? super Integer>

       "I don't know which
        supertype this is."

       WRITE → Integer
       READ → Object
```

---

### The Data-Flow Model

```text
             PRODUCER
                 │
                 │ produces T
                 ▼
              Your Code
                 │
                 │ gives T
                 ▼
             CONSUMER


Producer:
    ? extends T

Consumer:
    ? super T
```

---

### The Golden Rule

```text
┌─────────────────────────────────────────┐
│                                         │
│   Producer → ? extends T                │
│                                         │
│   Consumer → ? super T                  │
│                                         │
│   Both → consider <T>                   │
│                                         │
└─────────────────────────────────────────┘
```

If you remember only one thing from this chapter, remember:

> **Look at the direction of data flow, not the inheritance hierarchy alone.**

---

## 21. Key Takeaways

* `? extends T` represents an unknown subtype of `T`.
* `? super T` represents an unknown supertype of `T`.
* `extends` is primarily used for **producers**.
* `super` is primarily used for **consumers**.
* `? extends T` allows safe reads as `T`.
* `? extends T` generally prevents writes.
* `? super T` allows safe writes of `T`.
* `? super T` generally allows reads only as `Object`.
* Java Generics are invariant; wildcards provide controlled variance.
* `List<? extends Number>` is not the same as `List<Number>`.
* `List<? super Integer>` is not the same as `List<Object>`.
* `Collections.copy()` demonstrates both forms together.
* `Comparator<? super T>` is an important lower-bound example.
* `Function<? super T, ? extends R>` demonstrates PECS in functional programming.
* If the exact type must be preserved for both reading and writing, a named type parameter `<T>` is often better.
* **PECS = Producer Extends, Consumer Super.**

---

## 22. Related Topics

* [What Are Wildcards?](./01-What-Are-Wildcards.md)
* [Unbounded Wildcards](./02-Unbounded-Wildcards.md)
* [Upper-Bounded Wildcards](./03-Upper-Bounded-Wildcards.md)
* [Lower-Bounded Wildcards](./04-Lower-Bounded-Wildcards.md)
* [PECS](./05-PECS.md)
* [Wildcard Capture](./07-Wildcard-Capture.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Covariance](../04-Generics-and-Inheritance/02-Covariance.md)
* [Contravariance](../04-Generics-and-Inheritance/03-Contravariance.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)

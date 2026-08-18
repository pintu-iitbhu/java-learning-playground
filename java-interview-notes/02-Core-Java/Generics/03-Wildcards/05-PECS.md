# PECS — Producer Extends, Consumer Super

## 1. Definition

**PECS** stands for:

> **Producer Extends, Consumer Super**

It is a practical rule for deciding whether to use:

```java
? extends T
```

or:

```java
? super T
```

when designing or using generic APIs.

### The Rule

```text
Producer → ? extends T
Consumer → ? super T
```

Where:

* **Producer** → provides values to you → use `extends`
* **Consumer** → receives values from you → use `super`

Example:

```java
List<? extends Number> source;
```

The list is a **producer** of `Number` values.

```java
List<? super Integer> destination;
```

The list is a **consumer** of `Integer` values.

PECS is one of the most important concepts in Java Generics for **SDE-2 and SDE-3 interviews** because it explains many signatures in the Java Collections and Stream APIs.

---

## 2. Why Does PECS Exist?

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

Wildcards allow us to express controlled relationships between generic types.

For example:

```java
List<? extends Number> numbers = integers;
```

Now we can safely read:

```java
Number number = numbers.get(0);
```

Similarly:

```java
List<Number> numbers = new ArrayList<>();

List<? super Integer> values = numbers;
```

allows:

```java
values.add(10);
```

PECS gives us a simple way to remember **which wildcard to choose and why**.

---

## 3. Syntax

The two important forms are:

### Producer

```java
? extends T
```

Example:

```java
List<? extends Number>
```

Meaning:

> A list that produces values of type `Number` or a subtype.

---

### Consumer

```java
? super T
```

Example:

```java
List<? super Integer>
```

Meaning:

> A list that can consume values of type `Integer`.

---

## 4. Basic Example

Consider a producer:

```java
List<Integer> integers = List.of(10, 20, 30);

List<? extends Number> producer = integers;
```

We can read:

```java
Number number = producer.get(0);
```

But we cannot safely add:

```java
// producer.add(40); // ❌
```

Now consider a consumer:

```java
List<Number> numbers = new ArrayList<>();

List<? super Integer> consumer = numbers;
```

We can write:

```java
consumer.add(10);
consumer.add(20);
```

But we cannot safely assume what we get back:

```java
Object value = consumer.get(0);
```

Therefore:

```text
Producer
    ↓
? extends T
    ↓
Read as T

Consumer
    ↓
? super T
    ↓
Write T
```

---

## 5. How It Works

The easiest way to understand PECS is to think about the **direction of data flow**.

### Data flowing OUT of the collection

```text
Collection
     │
     │ produces
     ▼
   Your code
```

Use:

```java
? extends T
```

Example:

```java
List<? extends Number> source;
```

---

### Data flowing INTO the collection

```text
Your code
     │
     │ produces
     ▼
Collection
```

Use:

```java
? super T
```

Example:

```java
List<? super Number> destination;
```

The key question is:

> **Which direction is the data flowing?**

Not:

> "Does this collection contain a subclass?"

---

## 6. Producer — `? extends T`

A producer provides values.

Example:

```java
List<Integer> source = List.of(1, 2, 3);

List<? extends Number> producer = source;
```

The collection produces values:

```java
Number number = producer.get(0);
```

This is safe because the actual type is guaranteed to be some subtype of `Number`.

Possible actual types:

```text
Integer
Double
Float
Long
Number
```

All can be read as:

```text
Number
```

---

## 7. Why Can't a Producer Accept Values?

Consider:

```java
List<? extends Number> producer;
```

The actual type might be:

```text
List<Integer>
```

or:

```text
List<Double>
```

If Java allowed:

```java
producer.add(10.5);
```

the actual list could be:

```text
List<Integer>
```

and we would be inserting a `Double`.

Therefore:

```text
? extends T

Read  → Safe
Write → Not generally safe
```

This is why an `extends` wildcard represents a producer.

---

## 8. Consumer — `? super T`

A consumer receives values.

Consider:

```java
List<Number> destination = new ArrayList<>();

List<? super Integer> consumer = destination;
```

We can safely write:

```java
consumer.add(10);
consumer.add(20);
```

The actual collection could be:

```text
List<Integer>
List<Number>
List<Object>
```

All can store an `Integer`.

Therefore:

```text
? super T

Write → Safe
Read  → Only safely as Object
```

---

## 9. Why Can't a Consumer Return `T`?

Consider:

```java
List<? super Integer> consumer;
```

The actual list might be:

```java
List<Object>
```

It could contain:

```text
String
Integer
Double
Employee
```

Therefore:

```java
Object value = consumer.get(0);
```

is safe.

But:

```java
// Integer value = consumer.get(0); // ❌
```

is not safe.

So:

```text
Producer:
    ? extends T
    → read as T

Consumer:
    ? super T
    → write T
    → read as Object
```

---

## 10. The Classic PECS Example

Suppose we want to copy elements from one list to another.

We have:

```java
List<Integer> source;
List<Number> destination;
```

We want:

```text
source → destination
```

The source produces values.

Therefore:

```java
List<? extends T>
```

The destination consumes values.

Therefore:

```java
List<? super T>
```

The method becomes:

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

This is PECS in action.

---

## 11. Step-by-Step `copy()` Example

Consider:

```java
List<Integer> source = List.of(1, 2, 3);

List<Number> destination =
        new ArrayList<>(Arrays.asList(0, 0, 0));
```

Call:

```java
copy(destination, source);
```

Type relationships:

```text
T = Integer
```

Source:

```text
List<Integer>
       ↓
List<? extends Integer>
```

Destination:

```text
List<Number>
       ↓
List<? super Integer>
```

Data flow:

```text
List<Integer>
     │
     │ produces Integer
     ▼
     T
     │
     │ consumes Integer
     ▼
List<Number>
```

Everything is type-safe.

---

## 12. Real-World Example: `Collections.copy()`

Java's Collections API follows this pattern.

The conceptual signature is:

```java
public static <T> void copy(
        List<? super T> dest,
        List<? extends T> src
)
```

The source:

```java
List<? extends T>
```

is the producer.

The destination:

```java
List<? super T>
```

is the consumer.

Example:

```java
List<Integer> source = List.of(1, 2, 3);

List<Number> destination =
        new ArrayList<>(Arrays.asList(0, 0, 0));

Collections.copy(destination, source);
```

This works because:

```text
Integer → Number
```

and:

```text
source produces Integer
destination consumes Integer
```

---

## 13. Real-World Example: `Comparator<? super T>`

PECS is not limited to collections.

Java frequently uses:

```java
Comparator<? super T>
```

Consider:

```java
class Animal {
    String name;
}

class Dog extends Animal {
}
```

Suppose we have:

```java
Comparator<Animal> animalComparator = ...;
```

A comparator that can compare `Animal` objects can also compare `Dog` objects.

Therefore, an API expecting:

```java
Comparator<? super Dog>
```

can accept:

```java
Comparator<Dog>
Comparator<Animal>
Comparator<Object>
```

where appropriate.

This is a lower-bounded wildcard because the comparator is effectively a **consumer of `Dog` values**.

---

## 14. PECS with Generic Methods

Consider:

```java
public static <T> void addAll(
        Collection<? super T> destination,
        Collection<? extends T> source
) {
    for (T value : source) {
        destination.add(value);
    }
}
```

Here:

```text
source
    ↓
Collection<? extends T>
    ↓
Producer

destination
    ↓
Collection<? super T>
    ↓
Consumer
```

This pattern appears frequently in generic library design.

---

## 15. PECS and Collections

Consider the following:

```java
List<? extends Number> numbers;
```

The list is a producer.

We can:

```java
Number n = numbers.get(0);
```

But cannot:

```java
// numbers.add(10); // ❌
```

Now:

```java
List<? super Integer> numbers;
```

The list is a consumer.

We can:

```java
numbers.add(10);
```

But cannot safely do:

```java
// Integer n = numbers.get(0); // ❌
```

The two forms are intentionally asymmetric.

---

## 16. PECS Decision Process

When you encounter a generic parameter, ask:

### Step 1: Does the object produce values for me?

If yes:

```java
? extends T
```

Example:

```java
void process(List<? extends Number> source)
```

---

### Step 2: Does the object consume values from me?

If yes:

```java
? super T
```

Example:

```java
void process(List<? super Integer> destination)
```

---

### Step 3: Does it both produce and consume?

This is important.

If you need to both read and write the **same exact type**, a wildcard may not be the best choice.

Use a type parameter:

```java
<T>
```

Example:

```java
public static <T> void process(List<T> list) {
    T value = list.get(0);
    list.add(value);
}
```

Here the type is named and preserved.

---

## 17. When `T` Is Better Than a Wildcard

Consider:

```java
public static <T> void swap(
        List<T> list,
        int i,
        int j
) {
    T temp = list.get(i);

    list.set(i, list.get(j));
    list.set(j, temp);
}
```

We need to:

```text
Read T
Write T
Read T
Write T
```

Using:

```java
List<T>
```

makes the relationship explicit.

Trying to use:

```java
List<?> 
```

makes the operation more complicated because the type is unknown.

The rule is:

```text
Only produce → ? extends T
Only consume → ? super T
Both → often <T>
```

---

## 18. PECS and Method API Design

Suppose you are designing:

```java
void process(List<Number> numbers)
```

This is restrictive.

It only accepts:

```text
List<Number>
```

If the method only reads values:

```java
void process(List<? extends Number> numbers)
```

is usually more flexible.

It can accept:

```text
List<Integer>
List<Double>
List<Float>
List<Number>
```

If the method only needs to add `Integer` values:

```java
void process(List<? super Integer> numbers)
```

is more flexible.

It can accept:

```text
List<Integer>
List<Number>
List<Object>
```

This is one of the biggest practical benefits of PECS:

> It helps you design generic APIs that are flexible without sacrificing type safety.

---

## 19. Common Mistakes

### Mistake 1: Memorizing Only "Extends = Read"

This is a useful shortcut, but not the complete explanation.

The real reason is:

```text
? extends T
```

represents an unknown subtype of `T`.

Since the exact subtype is unknown, writing a specific value is unsafe.

---

### Mistake 2: Memorizing "Super = Write" Without Understanding Why

For:

```java
? super T
```

the actual type is `T` or a superclass.

Every possible actual type can safely accept a `T`.

Therefore writing is safe.

---

### Mistake 3: Assuming `? extends T` Means Covariant Generic Types

Java's generic types remain invariant.

```java
List<Integer>
```

is not a subtype of:

```java
List<Number>
```

Instead:

```java
List<Integer>
```

can be viewed as:

```java
List<? extends Number>
```

This is controlled variance through a wildcard.

---

### Mistake 4: Using `? super Object`

Consider:

```java
List<? super Object>
```

Since `Object` is already the root of Java's reference-type hierarchy, the practical type is essentially:

```text
List<Object>
```

This is rarely useful.

---

### Mistake 5: Using Wildcards When a Type Parameter Is Required

If you need to preserve the exact type:

```java
<T>
```

may be more appropriate.

Example:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

A wildcard version would lose the specific return type:

```java
public static Object first(List<?> list) {
    return list.get(0);
}
```

---

### Mistake 6: Assuming Every Method Must Use PECS

PECS is a guideline for choosing wildcard bounds.

It does not mean every generic method must contain:

```java
? extends
```

or:

```java
? super
```

Sometimes the correct solution is simply:

```java
<T>
```

or:

```java
<T, R>
```

---

## 20. Interview Questions

### SDE-1

#### Q1. What does PECS stand for?

PECS stands for:

> **Producer Extends, Consumer Super**

```text
Producer → ? extends T
Consumer → ? super T
```

---

#### Q2. When should you use `? extends T`?

Use it when the generic structure is primarily a **producer** of values.

Example:

```java
List<? extends Number>
```

You can safely read values as `Number`.

---

#### Q3. When should you use `? super T`?

Use it when the generic structure is primarily a **consumer** of values.

Example:

```java
List<? super Integer>
```

You can safely add `Integer` values.

---

#### Q4. What can you do with `List<? extends Number>`?

You can safely:

```java
Number n = list.get(0);
```

but cannot safely add arbitrary `Number` values.

---

#### Q5. What can you do with `List<? super Integer>`?

You can safely:

```java
list.add(10);
```

but values read from it can generally only be treated as `Object`.

---

### SDE-2

#### Q6. Explain PECS with an example.

Given:

```java
List<Integer> source;
List<Number> destination;
```

the source produces `Integer` values:

```java
List<? extends Integer>
```

and the destination consumes `Integer` values:

```java
List<? super Integer>
```

Therefore:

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

---

#### Q7. Why does `Collections.copy()` use both `extends` and `super`?

Because:

```text
Source → Producer → ? extends T
Destination → Consumer → ? super T
```

This allows the source and destination to have compatible but different generic types.

---

#### Q8. What happens if a collection is both a producer and consumer?

If you need to both read and write the same exact type, a type parameter is often more appropriate:

```java
<T> void process(List<T> list)
```

because `T` preserves the exact type relationship.

---

#### Q9. Why is `Comparator<? super T>` useful?

A comparator of a superclass can compare instances of its subclasses.

For example:

```text
Comparator<Animal>
```

can compare:

```text
Dog
```

objects because:

```text
Dog extends Animal
```

Therefore `Comparator<? super Dog>` provides greater flexibility than requiring exactly `Comparator<Dog>`.

---

### SDE-3

#### Q10. Explain PECS from a type-system perspective.

For:

```java
? extends T
```

the captured type can be represented as:

```text
CAP extends T
```

Therefore values of `CAP` can safely be read as `T`, but a `T` cannot safely be written because `T` may be a supertype of `CAP`.

For:

```java
? super T
```

the captured type satisfies:

```text
T extends CAP
```

Therefore every `T` is assignable to `CAP`, making writes safe.

However, reading only guarantees `Object`.

---

#### Q11. Why is PECS particularly important for library/API design?

Because it allows APIs to accept the broadest type-safe set of callers.

Compare:

```java
List<Number>
```

with:

```java
List<? extends Number>
```

The latter can accept lists containing different `Number` subtypes.

Likewise:

```java
List<? super Integer>
```

can accept:

```text
List<Integer>
List<Number>
List<Object>
```

This improves API flexibility while maintaining compile-time type safety.

---

#### Q12. Why doesn't PECS always mean `extends` for every input and `super` for every output?

PECS describes the **data-flow role of the generic parameter**, not whether the parameter itself is an input or output parameter.

A method parameter can be an input to the method while still being a producer of values.

For example:

```java
void process(List<? extends Number> numbers)
```

The `List` is passed into the method, but the method reads values from it.

Therefore it is a **producer** and `extends` is appropriate.

---

#### Q13. Explain `Function<? super T, ? extends R>` using PECS.

Consider:

```java
Function<? super T, ? extends R>
```

A `Function`:

```text
T → R
```

consumes an input and produces an output.

Therefore:

```text
? super T
    ↓
Input / Consumer

? extends R
    ↓
Output / Producer
```

This is PECS applied to a functional interface.

---

#### Q14. How does PECS relate to Java Stream APIs?

Consider:

```java
<R> Stream<R> map(
    Function<? super T, ? extends R> mapper
)
```

The mapper:

```text
consumes T
```

so the input uses:

```java
? super T
```

The mapper:

```text
produces R
```

so the output uses:

```java
? extends R
```

This is a real-world example of PECS being applied beyond collections.

---

## 21. Mental Model

Think about **data movement** rather than memorizing syntax.

### Producer

```text
┌──────────────┐
│   Collection │
└──────┬───────┘
       │
       │ produces T
       ▼
┌──────────────┐
│     Code     │
└──────────────┘
```

Use:

```java
? extends T
```

---

### Consumer

```text
┌──────────────┐
│     Code     │
└──────┬───────┘
       │
       │ produces T
       ▼
┌──────────────┐
│   Collection │
└──────────────┘
```

Use:

```java
? super T
```

---

### Both

If the same generic structure needs to both produce and consume the exact type:

```text
┌──────────────┐
│     Code     │
└──────┬───────┘
       │  T
       ↕
┌──────────────┐
│   Collection │
└──────────────┘
```

Consider:

```java
<T>
```

instead of a wildcard.

### Final Mental Model

```text
                    PECS
                     │
          ┌──────────┴──────────┐
          │                     │
          ▼                     ▼
      Producer              Consumer
          │                     │
          ▼                     ▼
    ? extends T             ? super T
          │                     │
          ▼                     ▼
        READ                  WRITE
          │                     │
          ▼                     ▼
        T                     T
```

The most useful question to ask in an interview is:

> **"Is this generic type producing values for me or consuming values from me?"**

If it produces:

```text
→ extends
```

If it consumes:

```text
→ super
```

---

## 22. Key Takeaways

* **PECS = Producer Extends, Consumer Super.**
* Use `? extends T` for producers.
* Use `? super T` for consumers.
* `? extends T` allows safe reads as `T`.
* `? extends T` generally prevents writes.
* `? super T` allows safe writes of `T`.
* `? super T` generally allows reads only as `Object`.
* PECS is a consequence of Java Generics' invariance and type-safety rules.
* `Collections.copy()` is a classic real-world example.
* `Comparator<? super T>` is another important example.
* `Function<? super T, ? extends R>` demonstrates PECS in functional APIs.
* If a type must both produce and consume the same exact type, `<T>` may be more appropriate.
* PECS is primarily an **API design principle**, not merely a memorization trick.
* Always reason about **data flow** before choosing `extends` or `super`.

---

## 23. Related Topics

* [What Are Wildcards?](./01-What-Are-Wildcards.md)
* [Unbounded Wildcards](./02-Unbounded-Wildcards.md)
* [Upper-Bounded Wildcards](./03-Upper-Bounded-Wildcards.md)
* [Lower-Bounded Wildcards](./04-Lower-Bounded-Wildcards.md)
* [Extends vs Super](./06-Extends-vs-Super.md)
* [Wildcard Capture](./07-Wildcard-Capture.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Generic Interfaces](../01-Generics-Fundamentals/05-Generic-Interfaces.md)

# Lower Bounds

## 1. Overview

A **lower-bounded wildcard** restricts an unknown generic type to a specific type or one of its supertypes.

The syntax is:

```java
<? super T>
```

For example:

```java
List<? super Integer> numbers;
```

This means:

> `numbers` is a `List` of some unknown type that is `Integer` or a supertype of `Integer`.

Possible types include:

```text
List<Integer>
List<Number>
List<Object>
```

But not:

```text
List<Double>
List<String>
```

because `Double` and `String` are not supertypes of `Integer`.

---

## 2. Why Do We Need Lower Bounds?

Consider:

```java
List<Integer> integers = new ArrayList<>();
```

Suppose we want a method that can accept:

```text
List<Integer>
List<Number>
List<Object>
```

and safely add an `Integer` to it.

We can write:

```java
public static void addInteger(List<? super Integer> list) {
    list.add(100);
}
```

This works because every valid list type is guaranteed to be capable of storing an `Integer`.

```text
Integer
   ↓
Number
   ↓
Object
```

A `List<Integer>` can store an `Integer`.

A `List<Number>` can store an `Integer`.

A `List<Object>` can store an `Integer`.

Therefore:

```java
List<? super Integer>
```

is the appropriate abstraction.

---

## 3. Syntax

The basic syntax is:

```java
<? super T>
```

Examples:

```java
List<? super Integer>
List<? super Number>
List<? super String>
```

For example:

```java
public static void addNumbers(List<? super Integer> list) {
    list.add(10);
    list.add(20);
}
```

---

## 4. Basic Example

```java
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void addInteger(List<? super Integer> list) {
        list.add(100);
    }

    public static void main(String[] args) {

        List<Integer> integers = new ArrayList<>();
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();

        addInteger(integers);
        addInteger(numbers);
        addInteger(objects);
    }
}
```

All three calls are valid.

```text
List<Integer> → valid
List<Number>  → valid
List<Object>  → valid
```

---

## 5. How It Works

Consider:

```java
List<? super Integer>
```

The compiler knows:

```text
Unknown type
      │
      ├── Integer
      ├── Number
      └── Object
```

More precisely, the actual type is some type `X` such that:

```text
Integer <: X
```

where `<:` means:

> "is a subtype of"

Therefore:

```text
Integer <: Integer
Integer <: Number
Integer <: Object
```

So all of these satisfy:

```java
<? super Integer>
```

---

## 6. What Can Be Added?

This is the most important practical property of lower bounds.

Given:

```java
List<? super Integer> list;
```

we can safely add:

```java
list.add(10);
```

```java
list.add(Integer.valueOf(20));
```

because `Integer` is guaranteed to be acceptable to every possible type represented by the wildcard.

We can also add:

```java
list.add(null);
```

because `null` is compatible with all reference types.

---

## 7. What Cannot Be Added?

Consider:

```java
List<? super Integer> list;
```

We cannot safely add arbitrary subtypes or unrelated types.

For example:

```java
// list.add(10.5); // ❌ Double
// list.add("Java"); // ❌ String
```

Why?

Because the actual list could be:

```java
List<Integer>
```

A `Double` or `String` cannot be added to a `List<Integer>`.

---

## 8. What Can Be Read?

This is where lower bounds become less intuitive.

Consider:

```java
List<? super Integer> list;
```

When reading from the list:

```java
Object value = list.get(0);
```

is valid.

But:

```java
// Integer value = list.get(0); // ❌
```

is not guaranteed to be safe.

Why?

Because the actual list could be:

```java
List<Object>
```

and the element could be something other than `Integer`.

Therefore, the only generally safe type to read is:

```java
Object
```

Example:

```java
Object value = list.get(0);
```

---

## 9. The Core Mental Model

For:

```java
List<? super Integer>
```

remember:

```text
                 Object
                   ↑
                 Number
                   ↑
                Integer

List<? super Integer>
        ↓
Can be:
        List<Integer>
        List<Number>
        List<Object>
```

Therefore:

```text
                 WRITE
                   ↓
               Integer
                   ↓
           ┌───────┴───────┐
           │               │
      List<Integer>   List<Number>
           │               │
           └───────┬───────┘
                   ↓
               List<Object>
```

You can safely **put an Integer in**.

You can safely **get only an Object out**.

---

## 10. Lower Bound vs Exact Type

Compare:

```java
List<Integer>
```

with:

```java
List<? super Integer>
```

### `List<Integer>`

The exact type is known:

```text
List<Integer>
```

You can:

```java
Integer value = list.get(0);
list.add(10);
```

### `List<? super Integer>`

The exact type is unknown:

```text
List<Integer>
List<Number>
List<Object>
```

You can:

```java
list.add(10);
```

But:

```java
Object value = list.get(0);
```

is the safe read operation.

---

## 11. Lower Bounds and Invariance

Java Generics are invariant.

This is invalid:

```java
List<Integer> integers = new ArrayList<>();

// List<Number> numbers = integers; // ❌
```

Even though:

```text
Integer extends Number
```

we do not have:

```text
List<Integer> extends List<Number>
```

Lower-bounded wildcards provide a controlled way to work with these related generic types.

```java
List<? super Integer>
```

can represent:

```text
List<Integer>
List<Number>
List<Object>
```

without breaking type safety.

---

## 12. Lower Bounds with Generic Methods

A common use is writing methods that consume values.

```java
public static void copyIntegerValues(
        List<? super Integer> destination
) {
    destination.add(10);
    destination.add(20);
    destination.add(30);
}
```

Usage:

```java
List<Integer> integers = new ArrayList<>();
List<Number> numbers = new ArrayList<>();
List<Object> objects = new ArrayList<>();

copyIntegerValues(integers);
copyIntegerValues(numbers);
copyIntegerValues(objects);
```

This makes the method flexible while remaining type-safe.

---

## 13. Practical Example — Copying Data

Consider a source of `Integer` values and a destination list.

```java
public static void copy(
        List<Integer> source,
        List<? super Integer> destination
) {
    for (Integer value : source) {
        destination.add(value);
    }
}
```

Usage:

```java
List<Integer> source = List.of(10, 20, 30);

List<Integer> integers = new ArrayList<>();
List<Number> numbers = new ArrayList<>();
List<Object> objects = new ArrayList<>();

copy(source, integers);
copy(source, numbers);
copy(source, objects);
```

This is a simplified example of the same idea used by Java's collection APIs.

---

## 14. Lower Bounds in the Java Collections API

A famous example is:

```java
Collections.copy(
    List<? super T> dest,
    List<? extends T> src
)
```

Conceptually:

```text
Source
  ↓
<? extends T>
  ↓
Produces T

Destination
  ↓
<? super T>
  ↓
Consumes T
```

This is a fundamental example of **PECS**:

> Producer Extends, Consumer Super.

The source produces values.

The destination consumes values.

---

## 15. Lower Bounds and PECS

PECS stands for:

```text
Producer Extends
Consumer Super
```

If a generic structure **produces** values for your code:

```java
<? extends T>
```

If a generic structure **consumes** values from your code:

```java
<? super T>
```

Example:

```java
public static <T> void transfer(
        List<? extends T> source,
        List<? super T> destination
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
producer
  ↓
? extends T

destination
  ↓
consumer
  ↓
? super T
```

This is one of the most important applications of lower-bounded wildcards.

---

## 16. Why `? super T` Is a Consumer

Consider:

```java
List<? super Integer>
```

The list can consume:

```java
Integer
```

because every possible list represented by the wildcard can accept an `Integer`.

For example:

```text
List<Integer>  ← accepts Integer
List<Number>   ← accepts Integer
List<Object>   ← accepts Integer
```

Therefore:

```java
list.add(Integer.valueOf(10));
```

is always safe.

---

## 17. Why Reading Is Restricted

Suppose:

```java
List<? super Integer> list;
```

The actual type could be:

```java
List<Object>
```

Imagine:

```java
List<Object> objects = new ArrayList<>();

objects.add("Hello");
objects.add(100);
```

If we pass it as:

```java
List<? super Integer> list = objects;
```

then:

```java
list.get(0);
```

could return:

```text
String
```

or:

```text
Integer
```

or any other `Object`.

Therefore Java can only safely expose:

```java
Object
```

when reading.

---

## 18. Lower-Bounded Wildcard vs Upper-Bounded Wildcard

This comparison is critical.

### Upper bounded

```java
List<? extends Number>
```

Safe operation:

```text
READ → Number
WRITE → generally no specific Number
```

### Lower bounded

```java
List<? super Integer>
```

Safe operation:

```text
WRITE → Integer
READ → Object
```

Mental model:

```text
? extends T
    ↓
Producer
    ↓
Read T

? super T
    ↓
Consumer
    ↓
Write T
```

---

## 19. Lower Bounds vs Type Parameters

Another important distinction:

```java
<T super Integer>
```

is **not valid Java syntax**.

Java does not support lower-bounded type parameters.

This is invalid:

```java
// <T super Integer> // ❌
```

Lower bounds are available through wildcards:

```java
<? super Integer>
```

Upper bounds can be used with both:

```java
<T extends Number>
```

and:

```java
<? extends Number>
```

This difference is frequently asked in interviews.

---

## 20. Why Doesn't Java Support `<T super X>`?

A type parameter represents a named type that the generic declaration works with.

Java's generic type parameter system provides upper bounds:

```java
<T extends X>
```

For lower-bound flexibility, Java uses wildcards:

```java
<? super X>
```

The two mechanisms have different purposes:

```text
Type parameter
    ↓
<T extends X>
    ↓
Names a type

Wildcard
    ↓
<? super X>
    ↓
Represents an unknown type
```

---

## 21. Real-World Example — Event Consumers

Imagine an event hierarchy:

```java
class Event {
}

class PaymentEvent extends Event {
}

class RefundEvent extends Event {
}
```

Suppose we have:

```java
List<? super PaymentEvent> consumers;
```

This could represent:

```text
List<PaymentEvent>
List<Event>
List<Object>
```

We can safely add:

```java
consumers.add(new PaymentEvent());
```

because every possible destination can accept a `PaymentEvent`.

This pattern is useful when designing APIs that consume a specific type while allowing broader containers.

---

## 22. Lower Bounds with Comparators

A very important real-world example is `Comparator`.

A common signature is:

```java
Comparator<? super T>
```

For example:

```java
List<String> names = new ArrayList<>();

names.sort(Comparator.naturalOrder());
```

Conceptually, a comparator capable of comparing `Object` values can also be used where a comparator for `String` values is required.

For example:

```java
Comparator<Object> comparator = (a, b) ->
        a.toString().compareTo(b.toString());
```

A broader consumer can often be used where a narrower consumer is expected.

This is one reason Java APIs frequently use:

```java
? super T
```

for consumer-like parameters.

---

## 23. Common Mistakes

### Mistake 1: Thinking `super` means only the immediate parent

This is incorrect.

```java
List<? super Integer>
```

can represent:

```text
List<Integer>
List<Number>
List<Object>
```

It includes the entire valid supertype range.

---

### Mistake 2: Thinking you can read `Integer`

This is unsafe:

```java
// Integer value = list.get(0); // ❌
```

The safe type is:

```java
Object value = list.get(0);
```

---

### Mistake 3: Thinking you cannot add anything

You can safely add:

```java
Integer
```

to:

```java
List<? super Integer>
```

Example:

```java
list.add(10);
```

---

### Mistake 4: Using `super` for a type parameter

Invalid:

```java
// <T super Integer> // ❌
```

Correct:

```java
List<? super Integer>
```

---

### Mistake 5: Confusing `List<Number>` with `List<? super Integer>`

These are different.

```java
List<Number>
```

accepts exactly `Number` as its generic type argument.

```java
List<? super Integer>
```

can represent:

```text
List<Integer>
List<Number>
List<Object>
```

---

## 24. Interview Questions

### SDE-1

#### Q1. What is a lower-bounded wildcard?

A lower-bounded wildcard represents an unknown type that is a specific type or one of its supertypes.

Example:

```java
<? super Integer>
```

---

#### Q2. What does `List<? super Integer>` mean?

It means the list is parameterized by some unknown type that is `Integer` or a supertype of `Integer`.

Possible types:

```text
List<Integer>
List<Number>
List<Object>
```

---

#### Q3. Can you add an Integer to `List<? super Integer>`?

Yes.

```java
list.add(10);
```

---

#### Q4. What type can safely be read from `List<? super Integer>`?

`Object`.

```java
Object value = list.get(0);
```

---

#### Q5. Does Java support `<T super Integer>`?

No.

Lower bounds are expressed using wildcards:

```java
<? super Integer>
```

---

### SDE-2

#### Q6. Why is `List<? super Integer>` useful?

It allows a method to accept lists of `Integer`, `Number`, or `Object` while safely adding `Integer` values.

---

#### Q7. Explain PECS.

PECS means:

```text
Producer Extends
Consumer Super
```

Use:

```java
? extends T
```

when consuming values from a producer.

Use:

```java
? super T
```

when supplying values to a consumer.

---

#### Q8. Why can we write an Integer but only read an Object?

Because the actual type could be `List<Object>`, so the runtime element may be any `Object`. However, every possible destination type represented by `? super Integer` can safely accept an `Integer`.

---

#### Q9. What is the difference between these?

```java
List<Integer>
List<? super Integer>
```

`List<Integer>` has an exact type argument.

`List<? super Integer>` represents an unknown type that can be `Integer`, `Number`, or `Object`.

---

#### Q10. Why does `Comparator<? super T>` appear frequently in Java APIs?

Because a comparator that can consume a broader type can safely compare instances of `T`. The lower bound provides flexibility while preserving type safety.

---

### SDE-3

#### Q11. Explain the type-theoretic meaning of `? super T`.

It represents an existentially unknown type `X` such that:

```text
T <: X
```

The caller knows that `X` is some supertype of `T`, but the exact type is hidden.

---

#### Q12. Why is `? super T` generally associated with consumers?

Because values of type `T` can safely be passed into every possible type represented by the wildcard.

For:

```java
List<? super T>
```

the API can safely accept `T` values.

---

#### Q13. Why is `Object` the safe read type?

Because the actual generic type may be any supertype of `T`, including `Object`, and the actual element could therefore be any `Object`.

---

#### Q14. Explain this method:

```java
public static <T> void copy(
        List<? extends T> source,
        List<? super T> destination
)
```

The method establishes a type `T`.

The source is allowed to contain some subtype of `T`, so it acts as a producer.

The destination can accept `T` or a subtype of its required generic type, so it acts as a consumer.

This allows flexible and type-safe copying between compatible collections.

---

## 25. Interview Traps

### Trap 1

Given:

```java
List<? super Integer> list;
```

Is this valid?

```java
list.add(10);
```

**Yes.**

---

### Trap 2

Is this valid?

```java
Integer value = list.get(0);
```

**No.**

The safe type is:

```java
Object value = list.get(0);
```

---

### Trap 3

Can this be passed?

```java
List<Number> numbers = new ArrayList<>();
addInteger(numbers);
```

where:

```java
void addInteger(List<? super Integer> list)
```

**Yes.**

---

### Trap 4

Can this be passed?

```java
List<Double> doubles = new ArrayList<>();
```

to:

```java
List<? super Integer>
```

**No.**

`Double` is not a supertype of `Integer`.

---

### Trap 5

Is this valid?

```java
<T super Integer>
```

**No.**

Java supports lower bounds on wildcards, not type parameters.

---

## 26. Mental Model

The simplest way to remember lower bounds:

```text
<? super T>
     ↓
"I don't know the exact type,
 but I know it can accept T."
```

For:

```java
List<? super Integer>
```

think:

```text
             Object
               ↑
             Number
               ↑
            Integer

          ┌───────────────┐
          │ ? super Integer│
          └───────────────┘
             /     |     \
            /      |      \
     Integer     Number   Object
```

Therefore:

```text
WRITE
  ↓
Integer
  ↓
Safe

READ
  ↓
Object
  ↓
Safe
```

The core rule:

> **`? super T` is useful when your code needs to put `T` values into something.**

---

## 27. Key Takeaways

1. Lower bounds use:

```java
<? super T>
```

2. A lower-bounded wildcard represents an unknown type that is `T` or a supertype of `T`.

3. Example:

```java
List<? super Integer>
```

can represent:

```text
List<Integer>
List<Number>
List<Object>
```

4. You can safely add `Integer` values.

5. You generally read values as `Object`.

6. Lower bounds are implemented using wildcards, not type parameters.

7. Java does not support:

```java
<T super Integer>
```

8. Lower bounds are strongly associated with the **Consumer** side of PECS.

9. `Comparator<? super T>` is an important real-world example.

10. The most useful mental model is:

```text
? super T
    ↓
Consumer
    ↓
Can safely accept T
```

11. Contrast this with:

```text
? extends T
    ↓
Producer
    ↓
Can safely provide T
```

---

## 28. Related Topics

* [Upper-Bounded Type Parameters](01-Upper-Bounded-Type-Parameters.md)
* [Multiple Bounds](03-Multiple-Bounds.md)
* [Recursive Type Bounds](04-Recursive-Type-Bounds.md)
* [F-Bounded Polymorphism](05-F-Bounded-Polymorphism.md)
* [Unbounded Wildcards](../03-Wildcards/02-Unbounded-Wildcards.md)
* [Upper-Bounded Wildcards](../03-Wildcards/03-Upper-Bounded-Wildcards.md)
* [Lower-Bounded Wildcards](../03-Wildcards/04-Lower-Bounded-Wildcards.md)
* [PECS](../03-Wildcards/05-PECS.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Collections and Generics](../08-Collections-and-Generics/README.md)

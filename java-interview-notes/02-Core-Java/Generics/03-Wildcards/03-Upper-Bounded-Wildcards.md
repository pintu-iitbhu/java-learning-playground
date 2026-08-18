# Upper-Bounded Wildcards in Java

## 1. Definition

An **upper-bounded wildcard** restricts an unknown generic type to a specific type or one of its subtypes.

The syntax is:

```java
? extends T
```

For example:

```java
List<? extends Number>
```

means:

> A `List` containing some unknown type that is `Number` or a subtype of `Number`.

The actual type could be:

```text
List<Number>
List<Integer>
List<Double>
List<Float>
```

The exact type is unknown, but its upper bound is known:

```text
Unknown Type
     ↓
extends Number
```

Upper-bounded wildcards are primarily useful when a method needs to **read/produce values** from a generic structure.

---

## 2. Why Does It Exist?

Java Generics are invariant.

Even though:

```text
Integer extends Number
```

this does not mean:

```text
List<Integer> extends List<Number>
```

Therefore, this does not compile:

```java
List<Integer> integers = new ArrayList<>();

// List<Number> numbers = integers; // ❌
```

An upper-bounded wildcard solves this problem:

```java
List<? extends Number> numbers = integers;
```

Now the variable can represent:

```text
List<Integer>
List<Double>
List<Float>
List<Number>
```

This gives us **controlled covariance** for reading values.

---

## 3. Syntax

The general syntax is:

```java
? extends T
```

Examples:

```java
List<? extends Number>
List<? extends Animal>
Collection<? extends Employee>
Set<? extends Shape>
```

For a generic method:

```java
public static double sum(List<? extends Number> numbers) {
    // ...
}
```

The important rule is:

```text
? extends T
```

means:

> Unknown type that is `T` or a subtype of `T`.

---

## 4. Basic Example

Consider:

```java
public static void printNumbers(List<? extends Number> numbers) {
    for (Number number : numbers) {
        System.out.println(number);
    }
}
```

This method can accept:

```java
List<Integer> integers = List.of(1, 2, 3);
List<Double> doubles = List.of(1.5, 2.5);
List<Float> floats = List.of(1.0f, 2.0f);
List<Number> numbers = List.of(1, 2.5, 3.5f);
```

All of these are valid:

```java
printNumbers(integers);
printNumbers(doubles);
printNumbers(floats);
printNumbers(numbers);
```

because:

```text
Integer extends Number
Double extends Number
Float extends Number
Number extends Number
```

---

## 5. How It Works

Consider:

```java
List<Integer> integers = new ArrayList<>();

List<? extends Number> numbers = integers;
```

The actual object is:

```text
ArrayList<Integer>
```

but the reference type is:

```text
List<? extends Number>
```

The compiler knows:

```text
The actual element type is some subtype of Number.
```

It does **not** know the exact type.

Conceptually:

```text
List<? extends Number>
        |
        +-- List<Integer>
        +-- List<Double>
        +-- List<Float>
        +-- List<Number>
```

Therefore, reading as `Number` is safe.

```java
Number number = numbers.get(0);
```

But writing is restricted because the exact subtype is unknown.

---

## 6. Reading from `List<? extends T>`

Reading is the primary use case.

```java
List<Integer> integers = List.of(10, 20, 30);

List<? extends Number> numbers = integers;

Number first = numbers.get(0);
```

This is safe.

Why?

Because whatever the actual type is, it is guaranteed to extend `Number`.

It could be:

```text
Integer
Double
Float
Number
```

All of them can safely be assigned to:

```java
Number
```

Therefore:

```java
Number value = numbers.get(0);
```

is valid.

---

## 7. Adding to `List<? extends T>`

This is the most important rule:

> You generally cannot add values to an upper-bounded wildcard collection.

For example:

```java
List<? extends Number> numbers = new ArrayList<Integer>();

// numbers.add(10);       // ❌
// numbers.add(10.5);     // ❌
// numbers.add(10.5f);    // ❌
```

Why?

Because the actual list might be:

```java
List<Integer>
```

If Java allowed:

```java
numbers.add(10.5);
```

we would be adding a `Double` to:

```text
List<Integer>
```

which would violate type safety.

The compiler therefore prevents it.

---

## 8. Why Can't We Add Even a `Number`?

This is a common interview trap.

Consider:

```java
List<? extends Number> numbers;
```

You might think:

```java
numbers.add(new Integer(10));
```

should be safe because `Integer extends Number`.

But the actual list could be:

```java
List<Double>
```

or:

```java
List<Float>
```

For example:

```java
List<Double> doubles = new ArrayList<>();

List<? extends Number> numbers = doubles;
```

Now this would be unsafe:

```java
// numbers.add(10); // ❌
```

because `10` is an `Integer`.

The compiler cannot determine which subtype the wildcard represents.

Therefore:

```text
Read → Safe
Write → Not safe
```

---

## 9. Why Is `null` Allowed?

This is still valid:

```java
numbers.add(null);
```

`null` is compatible with every reference type.

Therefore it cannot violate the generic type constraint.

So:

```java
List<? extends Number> numbers;

numbers.add(null); // ✅
```

is allowed.

---

## 10. Upper-Bounded Wildcard with Custom Classes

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

class Cat extends Animal {
    public void meow() {
        System.out.println("Meowing");
    }
}
```

Now:

```java
List<Dog> dogs = new ArrayList<>();
List<Cat> cats = new ArrayList<>();
```

We can create:

```java
List<? extends Animal> animals = dogs;
```

and:

```java
List<? extends Animal> animals = cats;
```

We can safely read:

```java
Animal animal = animals.get(0);

animal.eat();
```

But we cannot assume:

```java
// Dog dog = animals.get(0); // ❌
```

because the actual list could contain `Cat`.

---

## 11. Upper Bound Means "At Most This Type"

A useful mental model is:

```java
? extends Number
```

means:

> "I don't know the exact type, but I know it is no broader than `Number`."

For example:

```text
Number
├── Integer
├── Double
├── Float
└── Long
```

The wildcard could represent any of these.

Therefore:

```java
Number n = list.get(0);
```

is safe.

But:

```java
Integer n = list.get(0);
```

is not necessarily safe.

---

## 12. Upper-Bounded Wildcard and Method Parameters

Consider a method for calculating a sum:

```java
public static double sum(List<? extends Number> numbers) {
    double result = 0;

    for (Number number : numbers) {
        result += number.doubleValue();
    }

    return result;
}
```

Now:

```java
sum(List.of(1, 2, 3));
sum(List.of(1.5, 2.5, 3.5));
sum(List.of(10L, 20L, 30L));
```

All are valid.

Without the wildcard, we would need separate methods:

```java
sumIntegers(...)
sumDoubles(...)
sumLongs(...)
```

The wildcard provides a single flexible API.

---

## 13. Upper-Bounded Wildcard vs Generic Type Parameter

Compare:

```java
public static void print(List<? extends Number> numbers) {
    for (Number number : numbers) {
        System.out.println(number);
    }
}
```

with:

```java
public static <T extends Number> void print(List<T> numbers) {
    for (T number : numbers) {
        System.out.println(number);
    }
}
```

Both can accept:

```text
List<Integer>
List<Double>
List<Float>
```

But their intent differs.

### Wildcard

```java
List<? extends Number>
```

means:

> Some unknown subtype of `Number`.

The exact type does not need to be named.

### Type Parameter

```java
<T extends Number>
```

means:

> Introduce a type `T` whose upper bound is `Number`.

`T` can then be used elsewhere.

For example:

```java
public static <T extends Number> T first(List<T> numbers) {
    return numbers.get(0);
}
```

Here `T` connects the input and output types.

---

## 14. Upper-Bounded Wildcard vs `List<Number>`

These are not equivalent:

```java
List<Number>
```

and:

```java
List<? extends Number>
```

### `List<Number>`

Means:

> The exact element type is `Number`.

Therefore:

```java
List<Number> numbers = new ArrayList<>();

numbers.add(10);
numbers.add(10.5);
numbers.add(10.5f);
```

is valid.

---

### `List<? extends Number>`

Means:

> The exact element type is some unknown subtype of `Number`.

Therefore:

```java
List<Integer> integers = new ArrayList<>();

List<? extends Number> numbers = integers;
```

is valid.

But:

```java
// numbers.add(10); // ❌
```

is not allowed.

### Key Difference

```text
List<Number>
    ↓
Exact type = Number
    ↓
Can add Number values

List<? extends Number>
    ↓
Unknown subtype of Number
    ↓
Cannot safely add Number values
```

---

## 15. Upper-Bounded Wildcard and Arrays

Java arrays are covariant:

```java
Integer[] integers = new Integer[10];

Number[] numbers = integers;
```

This is allowed.

Generics are invariant:

```java
List<Integer> integers = new ArrayList<>();

// List<Number> numbers = integers; // ❌
```

But upper-bounded wildcards provide a safe alternative:

```java
List<? extends Number> numbers = integers;
```

This is one of the important differences between:

```text
Array covariance
```

and:

```text
Generic invariance + wildcard variance
```

---

## 16. Producer Concept

An upper-bounded wildcard is commonly associated with a **producer**.

Consider:

```java
List<? extends Number> numbers;
```

The list **produces** `Number` values for us:

```java
Number number = numbers.get(0);
```

We consume values from the list.

The list itself is therefore acting as a:

```text
Producer
```

This leads to the famous rule:

> **PECS — Producer Extends, Consumer Super**

For now:

```text
Producer → ? extends T
```

The complete PECS rule will be covered separately.

---

## 17. Real-World Usage

Upper-bounded wildcards are common in APIs where a method consumes data from a hierarchy.

For example:

```java
public static double sum(
        List<? extends Number> numbers
) {
    double sum = 0;

    for (Number number : numbers) {
        sum += number.doubleValue();
    }

    return sum;
}
```

Another practical example:

```java
public static void processAnimals(
        List<? extends Animal> animals
) {
    for (Animal animal : animals) {
        animal.eat();
    }
}
```

This allows:

```java
List<Dog> dogs = new ArrayList<>();
List<Cat> cats = new ArrayList<>();

processAnimals(dogs);
processAnimals(cats);
```

The method depends only on the `Animal` contract.

---

## 18. Common Mistakes

### Mistake 1: Thinking `? extends Number` Means `List<Number>`

Incorrect:

```text
List<? extends Number> == List<Number>
```

Correct:

```text
List<? extends Number>
    ↓
List<Number>
List<Integer>
List<Double>
List<Float>
...
```

---

### Mistake 2: Trying to Add a `Number`

Incorrect:

```java
List<? extends Number> numbers;

// numbers.add(10); // ❌
```

The actual type could be `Double`, `Float`, or another subtype.

---

### Mistake 3: Assuming the Returned Value Is `Integer`

Incorrect:

```java
// Integer value = numbers.get(0); // ❌
```

The actual type could be:

```text
Double
Float
Long
Number
```

The safe common type is:

```java
Number value = numbers.get(0);
```

---

### Mistake 4: Confusing `extends` in Wildcards with Class Inheritance Syntax

These are related but serve different roles:

```java
class Dog extends Animal
```

means inheritance.

Whereas:

```java
List<? extends Animal>
```

means the list contains an unknown subtype of `Animal`.

---

### Mistake 5: Thinking Upper-Bounded Wildcards Are Always Better Than `<T>`

They solve different problems.

Use:

```java
List<? extends Number>
```

when you only need to consume values as `Number`.

Use:

```java
<T extends Number>
```

when you need to name or preserve the exact subtype.

---

## 19. Interview Questions

### SDE-1

#### Q1. What is an upper-bounded wildcard?

An upper-bounded wildcard restricts an unknown type to a type or one of its subtypes.

```java
List<? extends Number>
```

means a list of some unknown subtype of `Number`.

---

#### Q2. What does `<? extends Number>` mean?

It means:

```text
Unknown type
    ↓
Number or subclass of Number
```

Examples include:

```text
Integer
Double
Float
Long
Number
```

---

#### Q3. Can you read from `List<? extends Number>`?

Yes.

You can safely read values as `Number`:

```java
Number number = numbers.get(0);
```

---

#### Q4. Can you add values to `List<? extends Number>`?

No arbitrary value can be added because the exact subtype is unknown.

```java
// numbers.add(10); // ❌
```

Only `null` can safely be added.

---

### SDE-2

#### Q5. Why is `List<? extends Number>` useful?

It allows a method to accept lists of different `Number` subtypes while maintaining type safety.

```java
List<Integer>
List<Double>
List<Float>
```

can all be passed to:

```java
List<? extends Number>
```

---

#### Q6. Why can't we add an `Integer` to `List<? extends Number>`?

Because the actual list might be:

```java
List<Double>
```

Adding an `Integer` would violate the list's actual type.

The compiler therefore rejects the operation.

---

#### Q7. What is the difference between `List<Number>` and `List<? extends Number>`?

```text
List<Number>
    → exact type is Number
    → can add Number values

List<? extends Number>
    → exact type is unknown subtype of Number
    → cannot safely add values
    → can safely read as Number
```

---

#### Q8. What is the relationship between upper-bounded wildcards and PECS?

Upper-bounded wildcards are used for **producers**.

```text
Producer → extends
Consumer → super
```

Therefore:

```java
List<? extends Number>
```

is appropriate when values are being produced from the collection.

---

### SDE-3

#### Q9. Why is `List<? extends Number>` read-only from the caller's perspective?

Because the exact captured type is unknown.

Conceptually:

```text
List<? extends Number>
        ↓
List<CAP>
```

where:

```text
CAP extends Number
```

The compiler cannot safely accept a `Number`, because `Number` may not be the same as `CAP`.

For example:

```text
CAP = Integer
```

would make adding a `Double` unsafe.

---

#### Q10. What is the difference between `<T extends Number>` and `<? extends Number>`?

`<T extends Number>` introduces a named type parameter:

```java
<T extends Number>
```

while:

```java
<? extends Number>
```

represents an unnamed unknown type bounded by `Number`.

Use `<T>` when the type needs to be referenced elsewhere.

Use the wildcard when the exact type does not need to be named.

---

#### Q11. Why are upper-bounded wildcards considered a form of use-site covariance?

Java's generic types are invariant:

```java
List<Integer>
```

is not a subtype of:

```java
List<Number>
```

But:

```java
List<Integer>
```

can be viewed through:

```java
List<? extends Number>
```

This allows the API user to treat different subtype-specific collections as collections of an unknown `Number` subtype.

Thus, the wildcard provides controlled covariance at the **use site** without making `List<T>` itself covariant.

---

#### Q12. Explain the type-safety problem if Java allowed writes to `List<? extends Number>`.

Suppose:

```java
List<Double> doubles = new ArrayList<>();

List<? extends Number> numbers = doubles;
```

If this were allowed:

```java
numbers.add(10);
```

then an `Integer` would be inserted into:

```text
List<Double>
```

which violates its generic contract.

Therefore Java prevents writes to an upper-bounded wildcard collection.

---

## 20. Mental Model

Think of:

```java
List<? extends Number>
```

as:

> **"Give me a list of some specific kind of Number, but don't tell me which kind."**

For example:

```text
List<Integer>
       ↓
List<? extends Number>

List<Double>
       ↓
List<? extends Number>

List<Float>
       ↓
List<? extends Number>
```

Once you receive:

```java
List<? extends Number>
```

you know:

```text
Every element is a Number.
```

But you don't know:

```text
Whether every element is an Integer.
Whether every element is a Double.
Whether every element is a Float.
```

Therefore:

```text
                    ? extends Number
                          │
              ┌───────────┼───────────┐
              ↓           ↓           ↓
          Integer       Double       Float
              │           │           │
              └───────────┼───────────┘
                          ↓
                    Read as Number
```

The core rule is:

```text
? extends T

        READ  → T or Object
        WRITE → generally not allowed
```

Remember:

> **Producer → `extends`**

---

## 21. Key Takeaways

* `? extends T` is an **upper-bounded wildcard**.
* It represents an unknown type that is `T` or a subtype of `T`.
* `List<? extends Number>` can reference `List<Integer>`, `List<Double>`, etc.
* Upper-bounded wildcards provide controlled covariance at the use site.
* Values can safely be read as the upper-bound type.
* Arbitrary values cannot safely be added.
* `null` can still be added.
* `List<? extends Number>` is not the same as `List<Number>`.
* Use upper-bounded wildcards when the collection is a **producer** of values.
* `<T extends Number>` and `<? extends Number>` solve different problems.
* Use `<T>` when the exact type needs to be named or preserved.
* Upper-bounded wildcards are fundamental to understanding **PECS**.
* Understanding why writes are unsafe is more important than memorizing "extends means read."

---

## 22. Related Topics

* [What Are Wildcards?](./01-What-Are-Wildcards.md)
* [Unbounded Wildcards](./02-Unbounded-Wildcards.md)
* [Lower-Bounded Wildcards](./04-Lower-Bounded-Wildcards.md)
* [PECS](./05-PECS.md)
* [Extends vs Super](./06-Extends-vs-Super.md)
* [Wildcard Capture](./07-Wildcard-Capture.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Upper-Bounded Type Parameters](../02-Bounds/01-Upper-Bounded-Type-Parameters.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)

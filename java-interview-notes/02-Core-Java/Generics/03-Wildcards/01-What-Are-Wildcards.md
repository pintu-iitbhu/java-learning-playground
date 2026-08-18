# What Are Wildcards in Java?

## 1. Definition

A **wildcard** in Java Generics is represented by `?` and is used when we want to represent an **unknown type**.

```java
List<?> list;
```

Here, `?` means:

> "A `List` of some unknown type."

The exact type is not known at the point where the variable is declared.

Wildcards are mainly used when working with **generic types as method parameters**, especially when we want to make an API more flexible.

---

## 2. Why Do Wildcards Exist?

Java Generics are **invariant**.

For example:

```java
List<Integer> integers = new ArrayList<>();

// Does not compile
// List<Number> numbers = integers;
```

Even though:

```text
Integer IS-A Number
```

it does **not** mean:

```text
List<Integer> IS-A List<Number>
```

Wildcards provide a controlled way to express relationships between parameterized types.

For example:

```java
List<? extends Number> numbers = new ArrayList<Integer>();
```

This means:

> A `List` containing some unknown type that is `Number` or a subclass of `Number`.

Wildcards therefore allow us to write **flexible and type-safe generic APIs**.

---

## 3. Syntax

The basic wildcard syntax is:

```java
?
```

### Unbounded Wildcard

```java
List<?> list;
```

Means:

```text
List of some unknown type
```

### Upper-Bounded Wildcard

```java
List<? extends Number> list;
```

Means:

```text
List of some unknown type that extends Number
```

### Lower-Bounded Wildcard

```java
List<? super Integer> list;
```

Means:

```text
List of some unknown type that is Integer or a superclass of Integer
```

The three forms are:

```text
<?>                  Unbounded wildcard
<? extends T>        Upper-bounded wildcard
<? super T>          Lower-bounded wildcard
```

---

## 4. Basic Example

Consider a method that only needs to inspect elements in a list:

```java
public static void printList(List<?> list) {
    for (Object value : list) {
        System.out.println(value);
    }
}
```

It can accept lists of different types:

```java
List<String> names = List.of("Pintu", "Rahul");
List<Integer> numbers = List.of(10, 20, 30);
List<Double> prices = List.of(10.5, 20.5);

printList(names);
printList(numbers);
printList(prices);
```

The method does not care about the exact element type.

It only needs to know:

```text
This is a List containing some type of object.
```

Therefore:

```java
List<?>
```

is appropriate.

---

## 5. How It Works

Consider:

```java
List<?> list = new ArrayList<String>();
```

The actual list is:

```text
ArrayList<String>
```

but through the wildcard reference, the compiler treats the element type as:

```text
unknown
```

We can safely read elements as `Object`:

```java
Object value = list.get(0);
```

because every reference type ultimately extends `Object`.

However, we cannot safely add an arbitrary value:

```java
list.add("Hello"); // ❌
list.add(10);      // ❌
```

Why?

Because the compiler does not know the actual type represented by `?`.

For example, the actual list could be:

```java
List<Integer>
```

Adding a `String` would be unsafe.

The compiler therefore allows:

```java
list.add(null); // ✅
```

because `null` is compatible with every reference type.

---

## 6. Important Rules

### Rule 1: `?` Represents an Unknown Type

```java
List<?> list;
```

does not mean:

```text
List<Object>
```

These are different.

```java
List<?> unknownList;
List<Object> objectList;
```

`List<?>` means:

```text
List of some unknown type
```

while `List<Object>` means:

```text
List whose element type is exactly Object
```

---

### Rule 2: You Can Read as `Object`

```java
List<?> list = List.of("Java", "Generics");

Object value = list.get(0);
```

This is safe because the actual element must be an object/reference type.

---

### Rule 3: You Cannot Add Arbitrary Values

```java
List<?> list = new ArrayList<String>();

// list.add("Java"); // ❌
```

The compiler cannot prove that the unknown type is `String`.

The only generally safe value to add is:

```java
list.add(null); // ✅
```

---

### Rule 4: Wildcards Are Different from Type Parameters

Compare:

```java
public static <T> void process(List<T> list) {
}
```

with:

```java
public static void process(List<?> list) {
}
```

`List<T>` introduces a named type parameter.

`List<?>` represents an unknown type without giving that type a name.

---

### Rule 5: Wildcards Are Commonly Used for API Flexibility

For example:

```java
public static void printNumbers(List<? extends Number> numbers) {
    for (Number number : numbers) {
        System.out.println(number);
    }
}
```

This can accept:

```java
List<Integer>
List<Double>
List<Float>
List<Number>
```

without creating separate methods for each type.

---

## 7. Unbounded Wildcard

The unbounded wildcard is:

```java
?
```

Example:

```java
List<?> list;
```

It is useful when the exact generic type does not matter.

Example:

```java
public static void printSize(List<?> list) {
    System.out.println(list.size());
}
```

It can accept:

```java
printSize(List.of("A", "B"));
printSize(List.of(1, 2, 3));
printSize(List.of(1.5, 2.5));
```

Use an unbounded wildcard when:

> The operation does not depend on the specific type.

---

## 8. Wildcard vs `Object`

A very common interview question is:

> Is `List<?>` the same as `List<Object>`?

No.

Consider:

```java
List<String> strings = new ArrayList<>();

List<?> wildcardList = strings;

// List<Object> objectList = strings; // ❌
```

`List<?>` can reference:

```text
List<String>
List<Integer>
List<Double>
List<CustomObject>
```

But:

```java
List<Object>
```

can only reference:

```text
List<Object>
```

The important distinction is:

```text
List<?>      → List of unknown type
List<Object> → List of Object
```

---

## 9. Wildcard vs Type Parameter

Consider:

```java
public static <T> void process(List<T> list) {
}
```

and:

```java
public static void process(List<?> list) {
}
```

The first introduces a named type:

```text
T
```

which can be used elsewhere in the method.

For example:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

Here, `T` connects the input and return type.

With a wildcard:

```java
public static Object first(List<?> list) {
    return list.get(0);
}
```

the exact type remains unknown.

### Mental Model

Use:

```java
<T>
```

when:

> I need to refer to the type.

Use:

```java
?
```

when:

> I only care that there is some type, but I don't need to name it.

---

## 10. Wildcards and Type Safety

Wildcards preserve compile-time type safety.

Consider:

```java
List<?> list = new ArrayList<Integer>();

// list.add("Java"); // ❌
```

If Java allowed this, the underlying:

```java
List<Integer>
```

could contain a `String`.

That would violate the generic type contract.

Therefore, the compiler prevents the operation.

This is one of the main purposes of wildcards:

> Allow flexibility without sacrificing type safety.

---

## 11. Real-World Usage

Wildcards are heavily used throughout the Java standard library.

For example, the following common API uses wildcards:

```java
public static <T> void sort(
        List<T> list,
        Comparator<? super T> c
)
```

Another important example is:

```java
public static <T> boolean addAll(
        Collection<? super T> c,
        T... elements
)
```

Streams also use wildcards extensively.

For example:

```java
<R> Stream<R> map(
    Function<? super T, ? extends R> mapper
)
```

Understanding wildcards is therefore essential for understanding modern Java APIs.

---

## 12. Common Mistakes

### Mistake 1: Thinking `List<?>` Means `List<Object>`

Incorrect:

```text
List<?> == List<Object>
```

Correct:

```text
List<?> = List of unknown type
```

---

### Mistake 2: Adding Values to `List<?>`

Incorrect:

```java
List<?> list = new ArrayList<String>();

// list.add("Java"); // ❌
```

The exact type is unknown.

---

### Mistake 3: Assuming `?` Means "Any Type Can Be Added"

`?` means:

```text
Unknown type
```

not:

```text
Any type can be inserted
```

This distinction is extremely important.

---

### Mistake 4: Using Wildcards Everywhere

Not every generic method needs a wildcard.

For example:

```java
public static <T> T getFirst(List<T> list) {
    return list.get(0);
}
```

is better than:

```java
public static Object getFirst(List<?> list) {
    return list.get(0);
}
```

when the caller needs to preserve the exact type.

---

### Mistake 5: Confusing Wildcards with Bounds

These are different concepts:

```java
List<?>                 // unknown type
List<? extends Number>  // unknown subtype of Number
List<? super Integer>   // unknown supertype of Integer
```

The bounded forms are covered in detail in the subsequent wildcard notes.

---

## 13. Interview Questions

### SDE-1

#### Q1. What is a wildcard in Java Generics?

A wildcard `?` represents an unknown type in a parameterized type.

Example:

```java
List<?> list;
```

---

#### Q2. What does `List<?>` mean?

It means:

> A list containing elements of some unknown type.

---

#### Q3. Can you add an element to `List<?>`?

Generally no.

```java
list.add("Java"); // ❌
```

Only `null` can safely be added:

```java
list.add(null); // ✅
```

---

#### Q4. Can you read from `List<?>`?

Yes.

The value can safely be assigned to `Object`:

```java
Object value = list.get(0);
```

---

### SDE-2

#### Q5. What is the difference between `List<?>` and `List<Object>`?

```text
List<?>      → List of unknown type
List<Object> → List of Object
```

`List<?>` can reference `List<String>`, `List<Integer>`, etc.

`List<Object>` cannot reference `List<String>`.

---

#### Q6. Why can't we add arbitrary elements to `List<?>`?

Because the actual type represented by `?` is unknown.

For example:

```java
List<?> list = new ArrayList<Integer>();
```

Allowing:

```java
list.add("Java");
```

would violate the `List<Integer>` type contract.

---

#### Q7. What is the difference between `<?>` and `<T>`?

```java
<?> 
```

represents an unknown type.

```java
<T>
```

introduces a named type parameter that can be referenced elsewhere.

---

### SDE-3

#### Q8. Why did Java introduce wildcards if generic type parameters already exist?

Wildcards provide **use-site variance** and allow APIs to accept a broader range of parameterized types while maintaining type safety.

For example:

```java
List<? extends Number>
```

can accept:

```text
List<Integer>
List<Double>
List<Float>
```

without requiring the method to know the exact element type.

---

#### Q9. What is the relationship between wildcards and Java's generic invariance?

Generics are invariant:

```java
List<Integer> ≠ List<Number>
```

Wildcards allow controlled relationships:

```java
List<? extends Number>
```

can represent both:

```text
List<Integer>
List<Double>
```

This provides flexibility without making generic types generally covariant.

---

#### Q10. When should you use a wildcard instead of a type parameter?

Use a wildcard when the exact type does not need to be named or related to another type.

Use a type parameter when the type needs to be referenced or preserved across multiple parts of an API.

Example:

```java
public static void print(List<?> list) {
}
```

versus:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

---

## 14. Mental Model

Think of:

```java
List<?>
```

as a **sealed box whose exact contents type is unknown**.

You know:

```text
It is a List.
It contains objects.
```

But you do not know:

```text
Whether it contains Strings.
Whether it contains Integers.
Whether it contains Customers.
```

Therefore:

```java
Object value = list.get(0);
```

is safe.

But:

```java
list.add("Java");
```

is unsafe because the list might actually be:

```java
List<Integer>
```

### Mental Model

```text
List<T>
   ↓
I know the type and can name it.

List<?>
   ↓
I know there is a type, but I don't know which one.

List<? extends T>
   ↓
I know the type is T or a subtype of T.

List<? super T>
   ↓
I know the type is T or a supertype of T.
```

---

## 15. Key Takeaways

* `?` represents an **unknown type**.
* `List<?>` is different from `List<Object>`.
* `List<?>` can reference lists of different element types.
* Values can safely be read as `Object`.
* Arbitrary values cannot be added to `List<?>`.
* `null` can be added to `List<?>`.
* Wildcards provide flexibility while preserving type safety.
* `<T>` and `<?>` serve different purposes.
* Use `<T>` when the type needs to be named or connected across an API.
* Use `<?>` when the exact type is irrelevant.
* Wildcards are fundamental to understanding Java Collections and modern Java APIs.
* `<?>`, `<? extends T>`, and `<? super T>` form the foundation of Java's wildcard system.

---

## 16. Related Topics

* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Type Parameters](../01-Generics-Fundamentals/03-Type-Parameters.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Unbounded Wildcards](./02-Unbounded-Wildcards.md)
* [Upper-Bounded Wildcards](./03-Upper-Bounded-Wildcards.md)
* [Lower-Bounded Wildcards](./04-Lower-Bounded-Wildcards.md)
* [PECS](./05-PECS.md)
* [Extends vs Super](./06-Extends-vs-Super.md)
* [Wildcard Capture](./07-Wildcard-Capture.md)

# Unbounded Wildcards in Java

## 1. Definition

An **unbounded wildcard** is represented by:

```java
?
```

and is used when the exact generic type is **unknown and does not need to be known**.

The most common form is:

```java
List<?> list;
```

This means:

> `list` is a `List` of some unknown type.

The actual type could be:

```java
List<String>
List<Integer>
List<Double>
List<Employee>
```

The important point is that `?` does **not** mean `Object`. It means **some unknown type**.

---

## 2. Why Does It Exist?

Suppose we want to write a method that only needs to know that an object is a `List`.

Without an unbounded wildcard, we might be tempted to use:

```java
public static void printList(List<Object> list) {
    // ...
}
```

But this does not accept:

```java
List<String>
List<Integer>
List<Double>
```

because Java Generics are invariant.

Instead, we can write:

```java
public static void printList(List<?> list) {
    // ...
}
```

Now the method can accept a list of any reference type.

```java
printList(List.of("Java", "Go"));
printList(List.of(10, 20, 30));
printList(List.of(10.5, 20.5));
```

Therefore, an unbounded wildcard is useful when:

> The operation does not depend on the actual generic type.

---

## 3. Syntax

The basic syntax is:

```java
?
```

It is normally used inside a parameterized type:

```java
List<?>
Set<?>
Collection<?>
Map<?, ?>
```

Examples:

```java
List<?> list;

Set<?> set;

Collection<?> collection;

Map<?, ?> map;
```

For a generic class:

```java
Box<?> box;
```

For a generic interface:

```java
Repository<?> repository;
```

---

## 4. Basic Example

Consider:

```java
public static void printList(List<?> list) {
    for (Object value : list) {
        System.out.println(value);
    }
}
```

We can pass different types:

```java
List<String> names = List.of("Pintu", "Rahul");

List<Integer> numbers = List.of(10, 20, 30);

List<Double> prices = List.of(10.5, 20.5);

printList(names);
printList(numbers);
printList(prices);
```

The method does not need to know whether the list contains:

```text
String
Integer
Double
Employee
Customer
```

It only needs to read the values as `Object`.

---

## 5. How It Works

Consider:

```java
List<String> names = new ArrayList<>();

List<?> list = names;
```

The underlying object is still:

```text
ArrayList<String>
```

but the reference:

```java
List<?> list
```

intentionally hides the exact type.

Conceptually:

```text
Actual object
    ↓
ArrayList<String>

Reference
    ↓
List<?>

Known information:
    It is a List.

Unknown information:
    Exact element type.
```

Because the compiler does not know the exact type, it prevents operations that could violate type safety.

---

## 6. Reading from `List<?>`

Reading is allowed.

```java
List<String> names = List.of("Pintu", "Rahul");

List<?> list = names;

Object value = list.get(0);
```

This works because every reference type can be treated as an `Object`.

You can also iterate:

```java
for (Object value : list) {
    System.out.println(value);
}
```

You cannot directly assume a more specific type:

```java
// String value = list.get(0); // ❌
```

Why?

Because the compiler only knows that the element type is some unknown type.

It could be:

```text
String
Integer
Double
Employee
```

---

## 7. Adding to `List<?>`

This is the most important rule.

Given:

```java
List<?> list = new ArrayList<String>();
```

we cannot add an arbitrary value:

```java
// list.add("Java"); // ❌
// list.add(10);     // ❌
// list.add(10.5);   // ❌
```

The compiler rejects these operations.

### Why?

Because the actual type is unknown.

The list might actually be:

```java
List<Integer>
```

If Java allowed:

```java
list.add("Java");
```

the underlying `List<Integer>` would contain a `String`.

That would violate type safety.

---

## 8. Why Is `null` Allowed?

This is valid:

```java
list.add(null);
```

The reason is that `null` is compatible with every reference type.

For example:

```java
List<String>
List<Integer>
List<Double>
```

can all contain `null`.

Therefore:

```java
List<?> list = ...;

list.add(null); // ✅
```

is safe.

---

## 9. `List<?>` vs `List<Object>`

This is one of the most common interview questions.

### `List<Object>`

```java
List<Object> list;
```

means:

> A list whose element type is `Object`.

It can contain:

```java
List<Object> list = new ArrayList<>();

list.add("Java");
list.add(10);
list.add(10.5);
```

But:

```java
List<String> strings = new ArrayList<>();

// List<Object> objects = strings; // ❌
```

does not compile.

---

### `List<?>`

```java
List<?> list;
```

means:

> A list whose exact element type is unknown.

Therefore:

```java
List<String> strings = new ArrayList<>();

List<?> list = strings; // ✅
```

Also:

```java
List<Integer> integers = new ArrayList<>();

List<?> list = integers; // ✅
```

### Comparison

```text
List<Object>
    ↓
Exact element type is Object.

List<?>
    ↓
Element type is unknown.
```

---

## 10. `List<?>` vs Raw `List`

These are also different.

### Raw Type

```java
List list;
```

This disables generic type checking for the parameterized type.

For example:

```java
List list = new ArrayList();

list.add("Java");
list.add(10);
list.add(10.5);
```

The compiler allows mixed types, although it may produce warnings.

---

### Unbounded Wildcard

```java
List<?> list;
```

preserves generic type safety.

```java
List<String> strings = new ArrayList<>();

List<?> list = strings;

// list.add(10); // ❌
```

Therefore:

```text
Raw List
    ↓
Generic type information is ignored.

List<?>
    ↓
Generic type information exists,
but the exact type is intentionally unknown.
```

Prefer `List<?>` over raw `List` when you need to accept an arbitrary parameterized list.

---

## 11. Unbounded Wildcards with Generic Classes

Suppose we have:

```java
class Box<T> {

    private T value;

    public Box(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

We can create:

```java
Box<String> stringBox = new Box<>("Java");

Box<Integer> integerBox = new Box<>(100);
```

Now we can use:

```java
Box<?> box = stringBox;
```

The exact type is unknown.

We can safely retrieve the value as:

```java
Object value = box.get();
```

But we cannot assume:

```java
// String value = box.get(); // ❌
```

---

## 12. Unbounded Wildcards with Maps

Unbounded wildcards can be used independently for keys and values.

```java
Map<?, ?> map;
```

This means:

> A map with an unknown key type and an unknown value type.

It can reference:

```java
Map<String, Integer>
Map<Integer, String>
Map<Long, Employee>
```

Example:

```java
Map<String, Integer> scores = new HashMap<>();

Map<?, ?> map = scores;
```

Reading is possible:

```java
Object key = map.keySet().iterator().next();

Object value = map.values().iterator().next();
```

But arbitrary insertion is not allowed:

```java
// map.put("Java", 100); // ❌
```

because both key and value types are unknown.

---

## 13. Multiple Unbounded Wildcards

A generic type can contain multiple independent wildcards.

For example:

```java
Map<?, ?> map;
```

The two `?` symbols represent potentially different unknown types.

They do **not** mean that key and value have the same type.

For example, this is valid:

```java
Map<String, Integer> scores = new HashMap<>();

Map<?, ?> map = scores;
```

Conceptually:

```text
Map<K, V>

K → unknown
V → unknown
```

The unknown types are independent.

---

## 14. Unbounded Wildcard in Method Parameters

This is the most common practical use.

```java
public static void printCollection(Collection<?> collection) {
    for (Object value : collection) {
        System.out.println(value);
    }
}
```

It accepts:

```java
printCollection(List.of("Java", "Generics"));

printCollection(Set.of(1, 2, 3));

printCollection(List.of(10.5, 20.5));
```

This is preferable to:

```java
public static void printCollection(Collection<Object> collection)
```

because `Collection<Object>` cannot accept a `Collection<String>`.

---

## 15. When Should You Use `<?>`?

Use an unbounded wildcard when:

### Case 1: You only need to inspect elements

```java
public static void print(List<?> list) {
    for (Object value : list) {
        System.out.println(value);
    }
}
```

### Case 2: You only need metadata

```java
public static int size(List<?> list) {
    return list.size();
}
```

### Case 3: You do not care about the element type

```java
public static boolean isEmpty(Collection<?> collection) {
    return collection.isEmpty();
}
```

### Case 4: You want to accept any parameterized type

```java
public static void process(Collection<?> collection) {
    // ...
}
```

The general rule is:

> If the operation does not depend on the actual type, use an unbounded wildcard.

---

## 16. When Should You NOT Use `<?>`?

Do not use `<?>` when you need to preserve or relate the actual type.

Consider:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

Here, the exact type matters.

If:

```java
List<String> names;
```

then:

```java
String first = first(names);
```

works.

If we instead write:

```java
public static Object first(List<?> list) {
    return list.get(0);
}
```

the type information is lost from the method's return type.

The caller gets:

```java
Object
```

instead of:

```java
String
```

### Mental Rule

```text
Need to know/relate the type?
        ↓
Use <T>

Don't care about the type?
        ↓
Use ?
```

---

## 17. Unbounded Wildcard vs Generic Type Parameter

Consider these two methods:

```java
public static void print(List<?> list) {
    for (Object value : list) {
        System.out.println(value);
    }
}
```

and:

```java
public static <T> void print(List<T> list) {
    for (T value : list) {
        System.out.println(value);
    }
}
```

For this particular operation, both can work.

But their intent is different.

### `List<?>`

```text
The exact type is irrelevant.
```

### `List<T>`

```text
There is a specific type,
and I want to name/use that type.
```

This distinction becomes much more important when the type appears multiple times in the method signature.

---

## 18. Unbounded Wildcard and Type Capture

Consider:

```java
public static void swapFirstTwo(List<?> list) {
    // ...
}
```

At first, it might seem impossible to swap elements because we cannot add arbitrary values to `List<?>`.

However, Java can internally perform **capture conversion**.

A conceptual transformation is:

```text
List<?> 
   ↓
List<CAP>
```

where:

```text
CAP = some unknown captured type
```

The exact type remains unknown, but Java knows that both elements belong to the same captured type.

This concept becomes important when studying:

* Wildcard capture
* Capture conversion
* Generic helper methods

These topics will be covered later in the Advanced Wildcards section.

---

## 19. Real-World Usage

Unbounded wildcards are common in Java's standard APIs.

For example, methods that only need to operate on the structure of a collection often use:

```java
Collection<?>
List<?>
Set<?>
Map<?, ?>
```

A typical API might look like:

```java
public static boolean isEmpty(Collection<?> collection) {
    return collection.isEmpty();
}
```

This API is flexible because callers do not need to convert their collections into a particular generic type.

---

## 20. Common Mistakes

### Mistake 1: Thinking `?` Means `Object`

Incorrect:

```text
List<?> == List<Object>
```

Correct:

```text
List<?> = List of unknown type
```

---

### Mistake 2: Trying to Add Arbitrary Values

Incorrect:

```java
List<?> list = new ArrayList<String>();

// list.add("Java"); // ❌
```

The exact element type is unknown.

---

### Mistake 3: Confusing Raw Types with Wildcards

These are not equivalent:

```java
List list;
List<?> list;
```

Raw types weaken generic type checking.

Unbounded wildcards preserve type safety.

---

### Mistake 4: Using `<?>` When Type Preservation Is Required

If the method needs to return the same type it receives, consider:

```java
<T> T
```

rather than:

```java
Object
```

For example:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

---

### Mistake 5: Assuming Multiple `?` Have the Same Type

In:

```java
Map<?, ?> map;
```

the two wildcards represent independent unknown types.

They do not imply:

```text
K == V
```

---

## 21. Interview Questions

### SDE-1

#### Q1. What is an unbounded wildcard?

An unbounded wildcard is `?` and represents an unknown generic type.

Example:

```java
List<?> list;
```

---

#### Q2. What does `List<?>` mean?

It means a `List` whose exact element type is unknown.

It can reference:

```java
List<String>
List<Integer>
List<Double>
```

and other parameterized list types.

---

#### Q3. Can you add elements to `List<?>`?

No arbitrary element can be added.

```java
// list.add("Java"); // ❌
```

Only `null` can safely be added.

```java
list.add(null); // ✅
```

---

#### Q4. Can you read elements from `List<?>`?

Yes.

They can safely be read as `Object`.

```java
Object value = list.get(0);
```

---

### SDE-2

#### Q5. Why use `List<?>` instead of `List<Object>`?

Because `List<?>` can reference lists of any element type.

```java
List<String> strings = new ArrayList<>();

List<?> list = strings; // ✅
```

But:

```java
// List<Object> objects = strings; // ❌
```

---

#### Q6. What is the difference between `List<?>` and raw `List`?

`List<?>` preserves generic type safety while hiding the exact type.

A raw `List` discards the generic type information and may produce unchecked warnings.

---

#### Q7. When should you use an unbounded wildcard?

Use it when the operation does not depend on the actual generic type.

Example:

```java
public static int size(Collection<?> collection) {
    return collection.size();
}
```

---

#### Q8. Why can't we add a `String` to `List<?>`?

Because the actual list might be:

```java
List<Integer>
```

The compiler cannot prove that `String` is compatible with the unknown type.

---

### SDE-3

#### Q9. What is the conceptual difference between `List<?>` and `List<Object>`?

`List<Object>` has a known type argument:

```text
T = Object
```

while `List<?>` represents:

```text
T = unknown captured type
```

The wildcard therefore provides abstraction over the type argument without changing the underlying generic type.

---

#### Q10. What is capture conversion?

When Java encounters:

```java
List<?> 
```

it can conceptually capture the unknown wildcard as a fresh type:

```text
List<CAP>
```

where `CAP` represents the unknown type.

This allows the compiler to reason about the unknown type while preserving type safety.

---

#### Q11. Why is `<?>` useful for API design?

It allows an API to accept a broad range of parameterized types without resorting to raw types.

For example:

```java
public static void process(Collection<?> collection)
```

can accept:

```text
Collection<String>
Collection<Integer>
Collection<Employee>
```

while retaining compile-time generic safety.

---

#### Q12. When would `<T>` be preferred over `<?>`?

Use `<T>` when the actual type needs to be named, preserved, or related to another parameter/return type.

For example:

```java
public static <T> T first(List<T> list) {
    return list.get(0);
}
```

Here `T` connects the list's element type with the return type.

---

## 22. Mental Model

Think of:

```java
List<?>
```

as:

> **"A list exists, but I don't know what type it contains."**

For example:

```text
List<String>
     ↓
   List<?>

List<Integer>
     ↓
   List<?>

List<Employee>
     ↓
   List<?>
```

Once viewed as `List<?>`:

```text
I know:
    ✓ It is a List
    ✓ It contains reference-type values
    ✓ I can read values as Object
    ✓ I can query size, iterate, check emptiness, etc.

I don't know:
    ✗ The exact element type
    ✗ Whether it is String
    ✗ Whether it is Integer
    ✗ Whether it is Employee
```

Therefore:

```text
Reading → Safe as Object
Writing → Not generally safe
```

This is the core mental model for unbounded wildcards.

---

## 23. Key Takeaways

* `?` represents an **unknown type**.
* `List<?>` is an **unbounded wildcard**.
* `List<?>` can reference `List<String>`, `List<Integer>`, `List<Double>`, etc.
* `List<?>` is not the same as `List<Object>`.
* `List<?>` is not the same as a raw `List`.
* Values can be read safely as `Object`.
* Arbitrary values cannot be added to `List<?>`.
* `null` can be added because it is compatible with every reference type.
* `<?>` is ideal when the exact type does not matter.
* `<T>` is preferable when the type must be named, preserved, or related across an API.
* `Map<?, ?>` represents a map with independent unknown key and value types.
* Unbounded wildcards are a fundamental building block for understanding bounded wildcards and PECS.
* Wildcard capture and capture conversion explain some of the more advanced behavior of `<?>`.

---

## 24. Related Topics

* [What Are Wildcards?](./01-What-Are-Wildcards.md)
* [Upper-Bounded Wildcards](./03-Upper-Bounded-Wildcards.md)
* [Lower-Bounded Wildcards](./04-Lower-Bounded-Wildcards.md)
* [PECS](./05-PECS.md)
* [Extends vs Super](./06-Extends-vs-Super.md)
* [Wildcard Capture](./07-Wildcard-Capture.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)

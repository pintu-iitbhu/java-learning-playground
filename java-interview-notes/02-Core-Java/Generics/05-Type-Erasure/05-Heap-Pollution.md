# Heap Pollution

## 1. Definition

**Heap Pollution** occurs when a variable of a parameterized type refers to an object that is not actually of the expected parameterized type.

In simpler terms:

> **Heap pollution happens when the compile-time generic type information and the actual runtime object state disagree.**

This is possible because Java Generics use **type erasure**.

For example:

```java
List<String> names = new ArrayList<>();

List rawList = names;
rawList.add(100);
```

The compiler can issue an unchecked warning for the raw operation, but the runtime collection can now contain an `Integer` even though the parameterized reference says:

```text
List<String>
```

Later:

```java
String name = names.get(0);
```

may fail with:

```text
ClassCastException
```

---

## 2. Why Does Heap Pollution Exist?

Java Generics provide strong **compile-time type safety**, but generic type arguments are mostly erased at runtime.

Consider:

```java
List<String> names = new ArrayList<>();
```

At compile time:

```text
names → List<String>
```

The compiler knows that only `String` values should be inserted.

But after erasure, the runtime representation is essentially:

```text
List
```

The JVM does not normally distinguish:

```text
List<String>
List<Integer>
```

as separate runtime types.

Unsafe operations can therefore introduce a value that violates the parameterized type's compile-time contract.

---

## 3. Basic Example

Consider:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Java");
```

This is type-safe.

The compiler prevents:

```java
names.add(100); // ❌
```

Now introduce a raw type:

```java
List rawList = names;

rawList.add(100);
```

The compiler produces an unchecked warning, but the operation is allowed because `rawList` is a raw `List`.

Now:

```java
String name = names.get(2);
```

can fail:

```text
ClassCastException
```

because the actual object at index `2` is an `Integer`.

---

## 4. Step-by-Step Heap Pollution

Let's examine the previous example carefully.

### Step 1 — Create a parameterized collection

```java
List<String> names = new ArrayList<>();
```

The compiler sees:

```text
List<String>
```

---

### Step 2 — Assign it to a raw reference

```java
List rawList = names;
```

This removes the generic type information from the reference.

Conceptually:

```text
List<String>
    ↓
List
```

The compiler warns about the raw type, but this is allowed for backward compatibility.

---

### Step 3 — Insert an incompatible value

```java
rawList.add(100);
```

The raw `List` does not enforce `String` at compile time.

The runtime collection now contains:

```text
["Pintu", "Java", 100]
```

---

### Step 4 — Access through the parameterized reference

```java
String name = names.get(2);
```

The compiler believes:

```text
names.get(2) → String
```

But the actual object is:

```text
Integer
```

The generated cast fails:

```text
(Integer object) → String
```

Result:

```text
ClassCastException
```

---

## 5. Mental Model

Think of heap pollution as a **broken promise**.

The generic reference promises:

```text
List<String>
```

which means:

```text
"Every element I retrieve should be a String."
```

But an unsafe operation introduces:

```text
Integer
```

into the same underlying collection.

So:

```text
Compile-time view
        ↓
List<String>

Actual runtime contents
        ↓
String
String
Integer
```

The two views no longer agree.

---

## 6. Common Causes of Heap Pollution

Heap pollution can occur through several unsafe mechanisms.

The most important ones are:

1. Raw types
2. Unchecked casts
3. Unchecked method calls
4. Generic varargs
5. Non-reifiable types
6. Legacy APIs
7. Unsafe reflection
8. Mixing generic and non-generic code

For interviews, focus especially on:

```text
Raw Types
     +
Unchecked Operations
     +
Generic Varargs
```

---

## 7. Heap Pollution Through Raw Types

Raw types are one of the simplest ways to cause heap pollution.

Consider:

```java
List<String> strings = new ArrayList<>();

List raw = strings;

raw.add(100);
```

The raw reference bypasses the generic type check.

The underlying object is still the same:

```text
ArrayList
```

but the compiler no longer knows that `raw` is intended to contain only `String`.

---

## 8. Raw Type Example

Complete example:

```java
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<String> strings = new ArrayList<>();

        strings.add("Hello");

        List raw = strings;

        raw.add(100);

        String value = strings.get(1);

        System.out.println(value);
    }
}
```

The problematic line is:

```java
raw.add(100);
```

The compiler typically reports an unchecked warning.

At runtime, this can result in:

```text
ClassCastException
```

---

## 9. Heap Pollution Through Unchecked Cast

Another common source is an unchecked cast.

Example:

```java
List<Integer> integers = new ArrayList<>();

List raw = integers;

raw.add(100);

List<String> strings = (List<String>) raw;
```

The cast:

```java
(List<String>) raw
```

cannot be fully verified at runtime because the generic type argument `String` has been erased.

Therefore the compiler issues an unchecked warning.

Now:

```java
String value = strings.get(0);
```

can cause:

```text
ClassCastException
```

---

## 10. Why the Cast Cannot Be Fully Checked

Consider:

```java
List<String> strings = (List<String>) value;
```

At runtime, Java can check:

```text
value instanceof List
```

but it cannot normally verify:

```text
value instanceof List<String>
```

because `String` is not part of the normal runtime type identity of the `List`.

So the runtime can verify:

```text
List
```

but not:

```text
List<String>
```

This is why the cast is unchecked.

---

## 11. Heap Pollution Through Unchecked Methods

Consider:

```java
static void addUnsafe(List list) {
    list.add(100);
}
```

Now:

```java
List<String> strings = new ArrayList<>();

addUnsafe(strings);
```

The method accepts a raw `List`.

The caller thinks:

```text
List<String>
```

but the method can insert:

```text
Integer
```

This creates heap pollution.

A properly parameterized API would instead be:

```java
static void addSafe(List<String> list) {
    list.add("Hello");
}
```

The compiler then prevents:

```java
list.add(100); // ❌
```

---

## 12. Generic Varargs

One of the most important advanced causes of heap pollution is **generic varargs**.

Consider:

```java
@SafeVarargs
static <T> void process(List<T>... lists) {
}
```

The parameter:

```java
List<T>...
```

is a varargs parameter involving a parameterized type.

This is problematic because arrays are reified at runtime while generic type arguments are erased.

This creates a potential type-safety gap.

---

## 13. Why Generic Varargs Are Dangerous

Consider:

```java
static <T> void process(List<T>... lists) {
}
```

The compiler must implement varargs using an array.

Conceptually:

```text
List<T>...
    ↓
List<T>[]
```

But Java cannot normally create a true runtime array whose component type is:

```text
List<T>
```

because `T` is erased.

The runtime representation is closer to:

```text
List[]
```

This mismatch can lead to heap pollution.

---

## 14. Generic Varargs Example

Consider:

```java
static <T> void printLists(List<T>... lists) {

    for (List<T> list : lists) {
        System.out.println(list);
    }
}
```

Calling:

```java
List<String> names = List.of("Pintu");
List<Integer> numbers = List.of(10, 20);

printLists(names, numbers);
```

does not work as expected because the method's type inference requires a single `T` compatible with both arguments.

The more important issue is understanding what happens when generic arrays and varargs interact.

---

## 15. A Classic Heap Pollution Example

Consider:

```java
import java.util.List;

public class Example {

    static void dangerous(List<String>... lists) {

        Object[] array = lists;

        array[0] = List.of(100);

        String value = lists[0].get(0);
    }
}
```

The compiler may produce warnings because:

```text
List<String>[]
```

is a non-reifiable type.

At runtime, the actual array can behave like:

```text
List[]
```

The assignment:

```java
array[0] = List.of(100);
```

can therefore bypass the intended generic type relationship.

Later:

```java
String value = lists[0].get(0);
```

can cause:

```text
ClassCastException
```

This is a classic demonstration of heap pollution caused by generic varargs.

---

## 16. What Is a Reifiable Type?

A **reifiable type** is a type whose complete type information is available at runtime.

Examples include:

```text
String
Integer
Object
List
String[]
int[]
```

Non-reifiable types include:

```text
List<String>
List<Integer>
Map<String, Integer>
T
List<T>
```

The generic type arguments of these types are not fully available to normal runtime type checks.

This distinction is extremely important for understanding heap pollution and `@SafeVarargs`.

---

## 17. Why Generic Varargs Produce Warnings

Consider:

```java
static void process(List<String>... lists) {
}
```

The compiler may issue:

```text
warning: Possible heap pollution from parameterized vararg type
```

The reason is that the parameterized component type:

```text
List<String>
```

is non-reifiable.

The JVM ultimately deals with an array representation that cannot preserve the complete generic argument:

```text
List<String>[]
        ↓
List[]
```

This creates the possibility of an unsafe assignment.

---

## 18. `@SafeVarargs`

Java provides:

```java
@SafeVarargs
```

to suppress certain unchecked warnings for methods or constructors where the developer can guarantee that the varargs operation is safe.

Example:

```java
@SafeVarargs
static <T> void printAll(List<T>... lists) {

    for (List<T> list : lists) {
        System.out.println(list);
    }
}
```

However:

> **`@SafeVarargs` does not make unsafe code safe.**

It is a declaration that the implementation does not perform operations that could cause heap pollution through the varargs parameter.

You should use it only when the method is actually safe.

---

## 19. Unsafe Use of `@SafeVarargs`

This is dangerous:

```java
@SafeVarargs
static <T> void dangerous(List<T>... lists) {

    Object[] array = lists;

    array[0] = List.of(100);
}
```

Adding:

```java
@SafeVarargs
```

does not magically make the code safe.

It only suppresses compiler warnings under the conditions allowed by the Java language.

Therefore:

```text
@SafeVarargs
      ≠
"Make this method safe"
```

Instead:

```text
@SafeVarargs
      =
"I, the developer, guarantee this varargs usage is safe."
```

---

## 20. Heap Pollution and Type Erasure

Heap pollution exists partly because of the interaction between:

```text
Generics
+
Type Erasure
+
Raw/Unchecked Operations
```

The generic type:

```text
List<String>
```

provides compile-time guarantees.

But runtime representation is essentially:

```text
List
```

If unsafe code bypasses the compiler's checks, the runtime cannot always detect the violation immediately.

The problem becomes visible later when a compiler-generated cast is performed.

---

## 21. Why the Error Happens During Retrieval

Consider:

```java
List<String> names = new ArrayList<>();

List raw = names;

raw.add(100);
```

There is no immediate runtime error because the underlying collection can store an `Object`.

The failure happens here:

```java
String name = names.get(0);
```

Conceptually:

```java
String name = (String) names.get(0);
```

The runtime sees:

```text
actual object → Integer
expected type → String
```

Therefore:

```text
ClassCastException
```

This is a key interview point.

> **Heap pollution can occur at one location and fail much later at another location.**

---

## 22. Heap Pollution vs `ClassCastException`

These concepts are related but not identical.

### Heap Pollution

Describes the **invalid state**:

```text
Parameterized reference
        ↓
Object does not match expected type argument
```

### ClassCastException

Describes the **runtime failure** that may occur when an invalid value is cast to the expected type.

Therefore:

```text
Heap Pollution
      ↓
Potentially
      ↓
ClassCastException
```

Heap pollution does not necessarily mean an exception occurs immediately.

---

## 23. Heap Pollution vs Heap Memory Corruption

Do not confuse Java heap pollution with low-level memory corruption.

### Heap Pollution

A Java type-safety problem:

```text
List<String>
     ↓
contains Integer
```

### Memory Corruption

A low-level memory-safety problem involving invalid memory access.

Java's heap pollution does **not** mean the JVM's memory has been physically corrupted.

The term "heap" refers to Java heap objects, not memory corruption in languages such as C or C++.

---

## 24. Common Sources

| Source                      | Heap Pollution Risk |
| --------------------------- | ------------------- |
| Raw types                   | High                |
| Unchecked casts             | High                |
| Unchecked method calls      | High                |
| Generic varargs             | High                |
| Legacy APIs                 | Medium/High         |
| Unsafe reflection           | Possible            |
| Properly parameterized code | Very low            |
| Immutable generic APIs      | Lower               |

The most important sources for interviews are:

```text
Raw Types
Unchecked Casts
Generic Varargs
```

---

## 25. Preventing Heap Pollution

### 1. Avoid raw types

Prefer:

```java
List<String> names;
```

instead of:

```java
List names;
```

---

### 2. Avoid unchecked casts

Prefer:

```java
List<String> names;
```

instead of:

```java
List<String> names = (List<String>) value;
```

unless the cast is genuinely necessary and safely validated.

---

### 3. Use parameterized APIs

Prefer:

```java
static void process(List<String> values)
```

instead of:

```java
static void process(List values)
```

---

### 4. Be careful with generic varargs

If possible, prefer:

```java
List<List<String>> lists
```

over:

```java
List<String>... lists
```

when designing APIs.

---

### 5. Use `@SafeVarargs` only when justified

Do not use it simply to hide warnings.

---

### 6. Do not ignore compiler warnings

Warnings such as:

```text
unchecked cast
unchecked call
unchecked conversion
possible heap pollution
```

often indicate a genuine type-safety problem.

---

## 26. Compiler Warnings

You can ask the compiler to show detailed warnings:

```bash
javac -Xlint:unchecked Example.java
```

This can reveal problems such as:

```text
unchecked conversion
unchecked method invocation
unchecked cast
possible heap pollution
```

Treat these warnings seriously when working with generic APIs.

---

## 27. Common Mistakes

### Mistake 1: "Heap pollution means Java heap memory is corrupted."

Incorrect.

Heap pollution is a **generic type-safety problem**, not physical memory corruption.

---

### Mistake 2: "Heap pollution always immediately throws `ClassCastException`."

Incorrect.

The invalid value may remain inside a collection for some time.

The exception often occurs later when the value is retrieved through a parameterized reference.

---

### Mistake 3: "Using raw types is harmless."

Incorrect.

Raw types bypass generic compile-time checks and can introduce heap pollution.

---

### Mistake 4: "`@SafeVarargs` makes a method safe."

Incorrect.

`@SafeVarargs` suppresses certain warnings when the method implementation is actually safe.

---

### Mistake 5: "Every unchecked warning means heap pollution definitely happened."

Not necessarily.

Unchecked operations indicate that the compiler cannot fully verify type safety.

They represent a **risk** that must be evaluated.

---

### Mistake 6: "Type erasure itself causes heap pollution."

Not exactly.

Type erasure creates runtime limitations, but heap pollution typically requires an **unsafe operation** that violates the compile-time generic contract.

A useful model is:

```text
Type Erasure
     +
Unsafe Generic Operation
     ↓
Potential Heap Pollution
```

---

## 28. Real-World Usage

Heap pollution is particularly relevant when interacting with:

* Legacy Java APIs
* Raw collections
* Reflection
* Generic varargs
* Framework APIs using unchecked casts
* Serialization/deserialization
* Generic utility libraries
* Java code migrated from pre-Java-5 APIs

For example, legacy code may expose:

```java
List getValues();
```

while modern code expects:

```java
List<String> getValues();
```

Bridging these APIs can require unchecked conversions.

Such boundaries should be isolated and validated carefully.

---

## 29. Interview Questions

### SDE-1

**Q1. What is heap pollution?**

Heap pollution occurs when a parameterized type reference refers to an object whose actual contents do not satisfy the expected generic type.

---

**Q2. What commonly causes heap pollution?**

The major causes are:

* Raw types
* Unchecked casts
* Unchecked operations
* Generic varargs

---

**Q3. Can heap pollution cause `ClassCastException`?**

Yes.

A polluted collection can cause a `ClassCastException` when a value is retrieved through a parameterized reference and the compiler-generated cast fails.

---

### SDE-2

**Q4. Explain this code.**

```java
List<String> strings = new ArrayList<>();

List raw = strings;

raw.add(100);

String value = strings.get(0);
```

The raw reference bypasses generic type checking and inserts an `Integer` into a collection viewed as `List<String>`.

The final retrieval conceptually performs:

```java
(String) strings.get(0)
```

which can throw `ClassCastException`.

---

**Q5. Why are generic varargs dangerous?**

Because varargs use arrays at runtime, while parameterized generic types are not fully reified.

For example:

```text
List<String>...
      ↓
List<String>[]
      ↓
runtime representation approximately List[]
```

This mismatch can allow unsafe assignments and heap pollution.

---

**Q6. What is a reifiable type?**

A reifiable type is a type whose runtime representation retains enough information for runtime type checks.

Examples:

```text
String
Integer
List
String[]
```

Non-reifiable examples include:

```text
List<String>
List<Integer>
T
List<T>
```

---

**Q7. What does `@SafeVarargs` do?**

It tells the compiler that the developer guarantees the generic varargs implementation does not perform unsafe operations that could cause heap pollution, allowing certain unchecked warnings to be suppressed.

---

### SDE-3

**Q8. Explain the relationship between heap pollution and type erasure.**

Generics provide compile-time type safety, while type erasure removes generic type arguments from normal runtime type identity.

Unsafe operations such as raw types or unchecked casts can bypass the compile-time guarantees.

This can result in a runtime object whose actual type does not match the parameterized type expected by a reference.

That state is heap pollution.

---

**Q9. Why does heap pollution often fail far away from where it was introduced?**

Because the unsafe operation may only insert an incompatible object into a collection.

The runtime does not necessarily perform a type-specific check at insertion time.

The failure occurs later when the object is retrieved and a compiler-generated cast attempts to convert it to the expected generic type.

---

**Q10. Why is `List<String>[]` considered problematic?**

Because arrays are reified while generic type arguments are erased.

The JVM can know that an object is:

```text
List[]
```

but cannot normally enforce:

```text
List<String>[]
```

as a distinct runtime array type.

---

**Q11. Is heap pollution possible without raw types?**

Yes.

It can occur through other unsafe mechanisms such as:

* Unchecked casts
* Generic varargs
* Unsafe reflection
* Poorly designed legacy APIs

Raw types are simply one of the most common causes.

---

**Q12. How would you review an API for heap-pollution risks?**

Look for:

```text
Raw types
Unchecked casts
Unchecked conversions
Generic varargs
@SuppressWarnings
@SafeVarargs
Reflection-based type manipulation
```

Then isolate unsafe operations, validate runtime types where necessary, and expose a properly parameterized API to the rest of the application.

---

## 30. Mental Model

Use this model to remember the entire concept:

```text
             GENERIC TYPE
                  |
                  v
            List<String>
                  |
                  v
        Compile-time safety
                  |
                  v
            Type Erasure
                  |
                  v
               List
                  |
        +---------+---------+
        |                   |
        v                   v
   Safe operation      Unsafe operation
        |                   |
        |             Raw type / cast /
        |             generic varargs
        |                   |
        |                   v
        |            Heap Pollution
        |                   |
        |                   v
        |          Later retrieval
        |                   |
        |                   v
        |          Compiler-generated cast
        |                   |
        |                   v
        |         ClassCastException
```

The most important relationship is:

```text
Unsafe Generic Operation
          ↓
Potential Heap Pollution
          ↓
Runtime Type Mismatch
          ↓
Possible ClassCastException
```

---

## 31. Step-by-Step Example

Consider:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");

List rawList = names;

rawList.add(100);

String name = names.get(1);
```

### Step 1 — Generic declaration

```text
List<String>
```

The compiler expects:

```text
String
```

elements.

---

### Step 2 — Raw reference

```java
List rawList = names;
```

Generic information is no longer enforced through the raw reference.

---

### Step 3 — Unsafe insertion

```java
rawList.add(100);
```

The underlying collection becomes conceptually:

```text
["Pintu", 100]
```

---

### Step 4 — Parameterized retrieval

```java
String name = names.get(1);
```

The compiler expects:

```text
String
```

---

### Step 5 — Generated cast

Conceptually:

```java
String name = (String) names.get(1);
```

---

### Step 6 — Runtime failure

The actual object is:

```text
Integer
```

but the cast requires:

```text
String
```

Therefore:

```text
ClassCastException
```

---

## 32. Safe vs Unsafe Example

### Unsafe

```java
List<String> names = new ArrayList<>();

List raw = names;

raw.add(100);
```

Potential heap pollution.

---

### Safe

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Java");
```

The compiler prevents incompatible insertion:

```java
names.add(100); // ❌
```

---

### Better API Design

Instead of:

```java
void process(List values)
```

prefer:

```java
void process(List<String> values)
```

or, when appropriate:

```java
void process(List<? extends CharSequence> values)
```

This allows the compiler to enforce the intended type relationship.

---

## 33. Key Takeaways

* **Heap pollution is a type-safety problem**, not physical memory corruption.
* It occurs when a parameterized reference and the actual runtime object contents disagree.
* Type erasure contributes to the runtime limitations that make heap pollution possible.
* Raw types are a major source of heap pollution.
* Unchecked casts can cause heap pollution.
* Generic varargs are another important source.
* Heap pollution may not fail immediately.
* `ClassCastException` often occurs later during retrieval.
* `@SafeVarargs` does not magically make unsafe code safe.
* Reifiable vs non-reifiable types are important for understanding generic varargs.
* Avoid raw types whenever possible.
* Avoid unnecessary unchecked casts.
* Treat unchecked compiler warnings seriously.
* Isolate unavoidable unsafe operations behind a type-safe API.
* The key relationship is:

```text
Unsafe operation
      ↓
Heap pollution
      ↓
Later type mismatch
      ↓
Possible ClassCastException
```

---

## 34. Related Topics

* [What Is Type Erasure?](./01-What-is-Type-Erasure.md)
* [Erasure Rules](./02-Erasure-Rules.md)
* [Bounded Type Erasure](./03-Bounded-Type-Erasure.md)
* [Bridge Methods](./04-Bridge-Methods.md)
* [Raw Types](../01-Generics-Fundamentals/09-Type-Safety.md)
* [Generic Arrays](../06-Restrictions/03-No-Generic-Arrays.md)
* [Generic Varargs](../06-Restrictions/05-Generic-Varargs.md)
* [Wildcard Capture](../03-Wildcards/07-Wildcard-Capture.md)

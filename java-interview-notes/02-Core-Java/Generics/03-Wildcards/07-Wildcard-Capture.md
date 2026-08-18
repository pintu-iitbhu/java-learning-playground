# Wildcard Capture in Java

## 1. Definition

**Wildcard capture** is the mechanism Java uses to give a wildcard a temporary, compiler-generated type so that it can reason about that unknown type safely.

Consider:

```java
List<?> list;
```

The `?` represents an unknown type.

Conceptually, Java can treat it as:

```text
List<CAP>
```

where `CAP` is a fresh, compiler-generated **capture type**.

The important idea is:

```text
List<?>
    ↓
List<CAP>
    ↓
CAP = some unknown specific type
```

`CAP` is not a type that you write in normal Java source code. It is a conceptual type used by the compiler's type system.

Wildcard capture becomes particularly important when a wildcard type is involved in an operation that requires the compiler to understand that multiple references refer to the **same unknown type**.

---

## 2. Why Does It Exist?

Consider:

```java
List<?> list;
```

We know:

```text
It is a List.
Its element type exists.
Its exact element type is unknown.
```

Suppose we want to swap two elements.

At first glance, this seems impossible because:

```java
list.add(...);
```

does not generally allow arbitrary values to be added to `List<?>`.

However, consider this operation:

```java
list.set(0, list.get(1));
```

The value returned by:

```java
list.get(1)
```

belongs to the same unknown type as the list's element type.

Java can conceptually capture the wildcard:

```text
List<?> 
   ↓
List<CAP>
```

Then:

```text
list.get(1) → CAP
list.set(0, CAP) → safe
```

The exact type is still unknown, but the compiler knows the two operations involve the **same captured type**.

This is the essence of wildcard capture.

---

## 3. Syntax

There is no special Java syntax for declaring a capture type.

You write:

```java
List<?> list;
```

and the compiler conceptually treats it as:

```text
List<CAP>
```

For example:

```java
List<? extends Number>
```

can conceptually become:

```text
List<CAP>
```

with:

```text
CAP extends Number
```

Similarly:

```java
List<? super Integer>
```

can conceptually become:

```text
List<CAP>
```

with:

```text
Integer extends CAP
```

The capture type is created by the compiler during type checking.

---

## 4. Basic Example

Consider:

```java
public static void swap(List<?> list, int i, int j) {
    Object temp = list.get(i);

    // list.set(i, list.get(j)); // different problem if using Object
}
```

The following would not work:

```java
public static void swap(List<?> list, int i, int j) {
    Object temp = list.get(i);

    list.set(i, temp); // ❌
}
```

Why?

Because:

```java
list.get(i)
```

is safely returned as `Object`, but the list does not accept arbitrary `Object` values.

The actual type might be:

```text
String
Integer
Employee
```

So `Object` is too broad.

A better implementation uses a helper method:

```java
public static void swap(List<?> list, int i, int j) {
    swapHelper(list, i, j);
}

private static <T> void swapHelper(
        List<T> list,
        int i,
        int j
) {
    T temp = list.get(i);

    list.set(i, list.get(j));
    list.set(j, temp);
}
```

The helper captures the wildcard as a type parameter.

Conceptually:

```text
List<?>
   ↓
capture
   ↓
List<T>
```

Now the compiler knows:

```text
get() → T
set() ← T
```

and the operations are type-safe.

---

## 5. How It Works

Consider:

```java
List<?> list;
```

The compiler sees:

```text
?
```

and captures it as a fresh type:

```text
CAP
```

So conceptually:

```text
List<?>
    ↓
List<CAP>
```

Now:

```java
CAP value = list.get(0);
```

is conceptually valid inside the compiler's type reasoning.

The type is unknown, but it is consistent.

For example, if the actual list is:

```java
List<String>
```

then:

```text
CAP = String
```

If the actual list is:

```java
List<Integer>
```

then:

```text
CAP = Integer
```

The caller does not need to know the captured type.

The compiler only needs to know that the same `CAP` is used consistently.

---

## 6. Capture Is Not `Object`

This distinction is extremely important.

Consider:

```java
List<?> list;
```

It is tempting to think:

```text
? = Object
```

But this is incorrect.

Conceptually:

```text
List<?> 
    ↓
List<CAP>
```

where:

```text
CAP extends Object
```

`CAP` is an unknown specific type.

For example:

```text
List<String>
```

could be viewed as:

```text
List<CAP>
```

where:

```text
CAP = String
```

The compiler cannot replace `CAP` with `Object`, because that would lose the relationship between operations involving the same unknown type.

---

## 7. Why `Object` Is Sometimes Too Broad

Consider:

```java
public static void copyFirst(List<?> source, List<?> destination) {
    // ...
}
```

Suppose we write:

```java
Object value = source.get(0);

// destination.set(0, value); // ❌
```

The problem is that the two wildcards represent potentially different types.

Conceptually:

```text
List<?> source
    ↓
List<CAP1>

List<?> destination
    ↓
List<CAP2>
```

There is no guarantee that:

```text
CAP1 == CAP2
```

Therefore:

```text
CAP1 → Object → CAP2
```

is not type-safe.

This is an important distinction:

```text
One wildcard
    ↓
one captured unknown type

Two independent wildcards
    ↓
potentially two different captured types
```

---

## 8. Capture with a Single Wildcard

Consider:

```java
public static void process(List<?> list) {
    helper(list);
}
```

The helper:

```java
private static <T> void helper(List<T> list) {
    // ...
}
```

allows the compiler to capture the unknown type.

Conceptually:

```text
List<?>
   ↓
capture
   ↓
List<T>
```

Now `T` represents the specific unknown type for that particular invocation.

For example:

```text
List<String>
   ↓
T = String
```

or:

```text
List<Integer>
   ↓
T = Integer
```

The method itself does not need to know which one.

---

## 9. Helper Methods and Wildcard Capture

This is the classic technique for working with wildcard capture.

Consider:

```java
public static void reverse(List<?> list) {
    reverseHelper(list);
}

private static <T> void reverseHelper(List<T> list) {
    int left = 0;
    int right = list.size() - 1;

    while (left < right) {
        T temp = list.get(left);

        list.set(left, list.get(right));
        list.set(right, temp);

        left++;
        right--;
    }
}
```

The public API is flexible:

```java
List<?> 
```

while the helper method works with the captured type:

```java
List<T>
```

This pattern is useful when:

> The caller should not need to know the type, but the implementation needs to preserve that unknown type internally.

---

## 10. Upper-Bounded Wildcard Capture

Consider:

```java
List<? extends Number> numbers;
```

Conceptually:

```text
List<CAP>
```

where:

```text
CAP extends Number
```

Therefore:

```java
Number number = numbers.get(0);
```

is safe because:

```text
CAP → Number
```

But:

```java
// numbers.add(10); // ❌
```

is unsafe because the compiler does not know whether:

```text
CAP = Integer
CAP = Double
CAP = Float
```

The captured type preserves the same reasoning we saw earlier.

---

## 11. Lower-Bounded Wildcard Capture

Consider:

```java
List<? super Integer> values;
```

Conceptually:

```text
List<CAP>
```

where:

```text
Integer extends CAP
```

Therefore:

```java
values.add(10);
```

is safe because:

```text
Integer → CAP
```

But:

```java
// Integer value = values.get(0); // ❌
```

is unsafe because `CAP` could be:

```text
Integer
Number
Object
```

The safe common type is:

```java
Object value = values.get(0);
```

---

## 12. Capture Conversion

**Capture conversion** is the formal type-system mechanism through which Java converts wildcard types into fresh capture types.

For example:

```java
List<?>
```

is conceptually transformed into:

```text
List<CAP>
```

where `CAP` is a fresh type variable with the appropriate bounds.

### Unbounded Wildcard

```text
List<?>
    ↓
List<CAP>

CAP extends Object
```

### Upper-Bounded Wildcard

```text
List<? extends Number>
    ↓
List<CAP>

CAP extends Number
```

### Lower-Bounded Wildcard

```text
List<? super Integer>
    ↓
List<CAP>

Integer extends CAP
```

Capture conversion allows the compiler to reason about the unknown type without exposing it to the programmer.

---

## 13. Capture vs Type Parameter

These concepts are related but different.

### Explicit Type Parameter

You write:

```java
<T>
```

Example:

```java
public static <T> void process(List<T> list) {
}
```

`T` is explicitly introduced by the programmer.

---

### Captured Type

You write:

```java
?
```

Example:

```java
public static void process(List<?> list) {
}
```

The compiler conceptually introduces:

```text
CAP
```

The programmer does not explicitly declare it.

Therefore:

```text
Type Parameter
    ↓
Programmer introduces T

Capture Type
    ↓
Compiler introduces CAP
```

---

## 14. Wildcard Capture and `List<?>`

Consider:

```java
public static void process(List<?> list) {
    processInternal(list);
}

private static <T> void processInternal(List<T> list) {
    T value = list.get(0);

    list.set(0, value);
}
```

The public method says:

```text
"I accept a list of any unknown type."
```

The helper says:

```text
"For this particular invocation,
let me name that unknown type T."
```

Conceptually:

```text
List<?> 
   ↓
CAP
   ↓
T
```

This is one of the most useful practical applications of wildcard capture.

---

## 15. Why Two Wildcards Are Independent

Consider:

```java
List<?> first;
List<?> second;
```

It is tempting to think:

```text
first and second have the same unknown type
```

But this is not guaranteed.

Conceptually:

```text
List<?> first
    ↓
List<CAP1>

List<?> second
    ↓
List<CAP2>
```

and:

```text
CAP1 ≠ CAP2
```

may be true.

For example:

```java
List<String> first = new ArrayList<>();
List<Integer> second = new ArrayList<>();
```

Both can be assigned to:

```java
List<?> 
```

but clearly their element types are different.

Therefore this is not generally safe:

```java
// second.set(0, first.get(0)); // ❌
```

because:

```text
CAP1 → CAP2
```

cannot be guaranteed.

---

## 16. Capture and Generic Helper Methods

Suppose we want to safely move an element within the same list.

A wildcard-based API might be:

```java
public static void moveFirstToSecond(List<?> list) {
    moveFirstToSecondHelper(list);
}
```

The helper:

```java
private static <T> void moveFirstToSecondHelper(
        List<T> list
) {
    T value = list.get(0);

    list.set(1, value);
}
```

The helper establishes:

```text
get(0) → T
set(1) ← T
```

The same captured type is used in both operations.

This is exactly the kind of relationship that a plain `Object` variable would lose.

---

## 17. Capture and Method Invocation

Consider:

```java
List<?> list = List.of("Java", "Generics");
```

When passing it to:

```java
static <T> void process(List<T> list)
```

the compiler can infer a type for `T`.

Conceptually:

```text
List<?>
   ↓
capture
   ↓
List<CAP>
   ↓
T = CAP
```

The exact type remains hidden from the caller.

This allows generic helper methods to recover the relationship represented by the wildcard.

---

## 18. Common Mistakes

### Mistake 1: Thinking Wildcard Capture Means Runtime Type Discovery

Capture is primarily a **compile-time type-system concept**.

It does not mean Java dynamically discovers:

```text
CAP = String
```

at runtime.

The compiler uses capture types during type checking.

---

### Mistake 2: Thinking `CAP` Is a Java Keyword

It is not.

You cannot write:

```java
List<CAP> list;
```

in normal Java code.

`CAP` is a conceptual name used to explain the compiler's captured type.

---

### Mistake 3: Thinking `?` Means `Object`

Incorrect:

```text
? = Object
```

Correct:

```text
? = unknown type
```

Conceptually:

```text
? → CAP
```

with the appropriate bound.

---

### Mistake 4: Assuming Two `?` Have the Same Type

These:

```java
List<?> first;
List<?> second;
```

may represent different captured types:

```text
CAP1
CAP2
```

There is no automatic relationship between them.

---

### Mistake 5: Using `Object` When Type Preservation Is Required

This loses information:

```java
Object value = list.get(0);
```

If the value must be put back into the same generic structure, a captured type or helper type parameter is often required.

For example:

```java
<T> void process(List<T> list)
```

preserves the relationship.

---

## 19. Interview Questions

### SDE-1

#### Q1. What is wildcard capture?

Wildcard capture is the process by which Java conceptually treats an unknown wildcard type as a fresh type variable.

For example:

```java
List<?> 
```

can conceptually become:

```text
List<CAP>
```

where `CAP` represents the unknown type.

---

#### Q2. Is `CAP` a Java keyword?

No.

`CAP` is only a conceptual name used to describe the compiler-generated capture type.

---

#### Q3. Is wildcard capture a runtime operation?

No.

It is primarily a compile-time type-system mechanism.

---

### SDE-2

#### Q4. Why is wildcard capture useful?

It allows Java to preserve the relationship between values and the unknown type represented by a wildcard.

For example:

```java
private static <T> void swapHelper(List<T> list) {
    T temp = list.get(0);
    list.set(0, list.get(1));
    list.set(1, temp);
}
```

The helper captures the unknown wildcard type and names it as `T`.

---

#### Q5. Why can we not simply use `Object`?

Because `Object` is broader than the actual unknown type.

For:

```java
List<String>
```

the element type is `String`, not `Object`.

Using:

```java
Object value
```

loses the relationship required for operations such as:

```java
list.set(0, value);
```

---

#### Q6. Why are two `List<?>` parameters not necessarily compatible?

Because each wildcard can represent a different captured type.

Conceptually:

```text
List<?> first  → List<CAP1>
List<?> second → List<CAP2>
```

There is no guarantee that:

```text
CAP1 == CAP2
```

---

#### Q7. How does a helper method capture a wildcard?

Given:

```java
public static void process(List<?> list) {
    processHelper(list);
}
```

the helper can be:

```java
private static <T> void processHelper(List<T> list) {
}
```

The compiler infers `T` as the captured wildcard type.

Conceptually:

```text
List<?>
   ↓
List<CAP>
   ↓
T = CAP
```

---

### SDE-3

#### Q8. Explain capture conversion formally.

For a parameterized type containing wildcards, Java performs capture conversion by replacing each wildcard with a fresh type variable having appropriate bounds.

For example:

```text
List<?> 
```

becomes conceptually:

```text
List<CAP>
```

where:

```text
CAP extends Object
```

For:

```text
List<? extends Number>
```

the captured type satisfies:

```text
CAP extends Number
```

For:

```text
List<? super Integer>
```

the captured type satisfies:

```text
Integer extends CAP
```

---

#### Q9. Why does capture preserve type safety?

Because the compiler treats the captured type as a distinct, consistent type.

For:

```text
List<?> → List<CAP>
```

the compiler knows that:

```text
get() → CAP
set(..., CAP) ← CAP
```

Therefore a value obtained from the same list can safely be used where `CAP` is required.

It does not need to know the concrete runtime type.

---

#### Q10. Explain the difference between capture and type inference.

**Capture** handles an existing wildcard:

```java
List<?> 
```

and conceptually creates:

```text
CAP
```

**Type inference** determines a type argument for an explicitly generic method or expression.

For example:

```java
<T> void process(List<T> list)
```

may infer:

```text
T = String
```

when called with:

```java
List<String>
```

A helper method can combine both:

```text
List<?>
   ↓
capture
   ↓
CAP
   ↓
infer T = CAP
```

---

#### Q11. Why can a helper method solve wildcard-capture problems?

Because the helper introduces a named type parameter that represents the captured wildcard.

Example:

```java
public static void swap(List<?> list) {
    swapHelper(list);
}

private static <T> void swapHelper(List<T> list) {
    T temp = list.get(0);
    list.set(0, list.get(1));
    list.set(1, temp);
}
```

The public API remains flexible while the implementation can work with the exact captured type.

---

#### Q12. Why is `List<?>` assignable to `List<T>` inside a helper method?

It is not because `?` and `T` are generally interchangeable.

The compiler performs capture conversion and treats the particular wildcard occurrence as a fresh type.

Conceptually:

```text
List<?> 
    ↓ capture
List<CAP>
```

Then the helper invocation can infer:

```text
T = CAP
```

so:

```text
List<CAP>
```

matches:

```text
List<T>
```

for that invocation.

---

#### Q13. What happens with `List<? extends Number>` during capture?

Conceptually:

```text
List<? extends Number>
        ↓
List<CAP>
```

with:

```text
CAP extends Number
```

Therefore:

```java
Number value = list.get(0);
```

is safe.

But inserting an arbitrary `Number` is unsafe because the actual `CAP` might be a narrower subtype such as `Integer`.

---

#### Q14. What happens with `List<? super Integer>` during capture?

Conceptually:

```text
List<? super Integer>
        ↓
List<CAP>
```

with:

```text
Integer extends CAP
```

Therefore:

```java
list.add(Integer.valueOf(10));
```

is safe.

But reading only guarantees:

```java
Object value = list.get(0);
```

because `CAP` might be `Integer`, `Number`, or `Object`.

---

## 20. Mental Model

Think of a wildcard as a **sealed type variable whose name you don't know**.

For:

```java
List<?> list;
```

imagine:

```text
List<CAP>
```

where:

```text
CAP = some specific but unknown type
```

### One Wildcard

```text
List<?>
   ↓
List<CAP>
   ↓
same CAP throughout this captured list
```

This means:

```text
get() → CAP
set() ← CAP
```

The compiler can preserve that relationship.

---

### Upper-Bounded Wildcard

```text
List<? extends Number>
        ↓
    List<CAP>
        ↓
CAP extends Number
```

Therefore:

```text
CAP → Number
```

so:

```text
READ → Number
```

---

### Lower-Bounded Wildcard

```text
List<? super Integer>
        ↓
    List<CAP>
        ↓
Integer extends CAP
```

Therefore:

```text
Integer → CAP
```

so:

```text
WRITE → Integer
```

---

### Two Wildcards

```text
List<?> first
    ↓
CAP1

List<?> second
    ↓
CAP2
```

Do not assume:

```text
CAP1 == CAP2
```

This is why a value from one independently wildcarded collection cannot automatically be inserted into another.

---

### Helper Method

```text
                 List<?>
                    │
                    ▼
              Capture
                    │
                    ▼
                List<CAP>
                    │
                    ▼
             Generic Helper
                    │
                    ▼
                List<T>
                    │
                    ▼
                T = CAP
```

The key mental model is:

> **A wildcard hides a type; wildcard capture gives that hidden type a temporary identity so the compiler can reason about it.**

---

## 21. Key Takeaways

* Wildcard capture is a **compile-time type-system mechanism**.
* `?` represents an unknown type.
* The compiler can conceptually capture `?` as a fresh type such as `CAP`.
* `List<?>` can therefore be reasoned about as `List<CAP>`.
* `CAP` is not a Java keyword.
* Capture is not runtime type discovery.
* Capture preserves the relationship between operations involving the same unknown type.
* Two separate wildcards may represent different captured types.
* `List<?>` and `List<Object>` are fundamentally different.
* Helper methods with `<T>` are a common way to work with captured wildcards.
* `? extends T` captures a type satisfying `CAP extends T`.
* `? super T` captures a type satisfying `T extends CAP`.
* Wildcard capture explains why some operations on `List<?>` are possible even though arbitrary values cannot be added.
* Understanding capture conversion is important for advanced Java Generics and SDE-3 interviews.
* The most useful mental model is:

```text
? → unknown type
CAP → captured unknown type
<T> → explicitly named type parameter
```

---

## 22. Related Topics

* [What Are Wildcards?](./01-What-Are-Wildcards.md)
* [Unbounded Wildcards](./02-Unbounded-Wildcards.md)
* [Upper-Bounded Wildcards](./03-Upper-Bounded-Wildcards.md)
* [Lower-Bounded Wildcards](./04-Lower-Bounded-Wildcards.md)
* [PECS](./05-PECS.md)
* [Extends vs Super](./06-Extends-vs-Super.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Type Parameters](../01-Generics-Fundamentals/03-Type-Parameters.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)

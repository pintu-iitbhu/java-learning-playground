# Generic Methods in Java

## 1. Overview

A **Generic Method** is a method that declares one or more type parameters independently of the class or interface containing it.

The basic syntax is:

```java
<T> returnType methodName(T value)
```

Example:

```java
public static <T> T identity(T value) {
    return value;
}
```

Here:

```text
<T>
```

is the method's **type parameter declaration**.

The method can be used with different types:

```java
String text = identity("Java");

Integer number = identity(100);
```

The same method works with both types without requiring separate implementations.

---

# 2. Why Generic Methods?

Without Generic Methods, we may need to use `Object`:

```java
public static Object identity(Object value) {
    return value;
}
```

Usage:

```java
String value = (String) identity("Java");
```

Problems:

* Explicit casting is required.
* Incorrect casts can fail at runtime.
* The relationship between input and output types is not expressed.
* The API is less type-safe.

With a Generic Method:

```java
public static <T> T identity(T value) {
    return value;
}
```

Usage:

```java
String value = identity("Java");
```

No explicit cast is required.

The compiler understands:

```text
input  → T
output → T
```

---

# 3. Generic Method Syntax

The most important syntax rule is:

> **The type parameter declaration appears before the method's return type.**

Example:

```java
public static <T> T identity(T value) {
    return value;
}
```

Break it down:

```text
public static
      ↓
   <T>
      ↓
     T
      ↓
identity(T value)
```

Specifically:

```java
<T>
```

declares the type parameter.

The second:

```java
T
```

is the return type.

The third:

```java
T value
```

uses `T` as the parameter type.

---

# 4. Generic Method Example

```java
public static <T> T identity(T value) {
    return value;
}
```

Calling:

```java
String result = identity("Java");
```

The compiler infers:

```text
T = String
```

Calling:

```java
Integer result = identity(100);
```

The compiler infers:

```text
T = Integer
```

The implementation remains unchanged.

---

# 5. Generic Method Does Not Require a Generic Class

A Generic Method can exist inside a normal class.

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }
}
```

The class itself is not generic.

Usage:

```java
String text = Utility.identity("Java");

Integer number = Utility.identity(100);
```

This is an important distinction.

```text
Utility
   ↓
Non-generic class

identity<T>()
   ↓
Generic method
```

---

# 6. Generic Method Inside a Generic Class

A Generic Method can also exist inside a Generic Class.

```java
class Box<T> {

    private T value;

    public T get() {
        return value;
    }

    public <U> U identity(U value) {
        return value;
    }
}
```

There are two independent type parameters:

```text
T → class-level type parameter
U → method-level type parameter
```

Example:

```java
Box<String> box = new Box<>();

String text = box.get();

Integer number = box.identity(100);
```

Here:

```text
T = String
U = Integer
```

They are independent.

---

# 7. Class-Level vs Method-Level Type Parameters

This is a very common interview topic.

Consider:

```java
class Example<T> {

    private T value;

    public <U> U process(U input) {
        return input;
    }
}
```

There are two type parameters:

```text
T
↓
belongs to the class

U
↓
belongs to the method
```

Usage:

```java
Example<String> example = new Example<>();

String value = example.getValue();

Integer result = example.process(100);
```

Conceptually:

```text
Example<String>
     T = String

process(100)
     U = Integer
```

---

# 8. Generic Method Type Parameters Have Their Own Scope

Consider:

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }
}
```

`T` exists only within the method declaration.

It cannot automatically be used elsewhere:

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }

    // T value; // ❌
}
```

The type parameter must be declared where it is used.

---

# 9. Generic Method with Different Input and Output Types

A Generic Method does not have to use the same type for input and output.

Example:

```java
public static <S, T> T convert(
        S source,
        Function<S, T> converter
) {
    return converter.apply(source);
}
```

Usage:

```java
Integer result =
        convert(
                "123",
                Integer::parseInt
        );
```

The compiler can infer:

```text
S = String
T = Integer
```

The method establishes:

```text
String → Integer
```

This pattern is very common in real-world APIs.

---

# 10. Multiple Type Parameters

A Generic Method can declare multiple type parameters.

```java
public static <K, V> Pair<K, V> createPair(
        K key,
        V value
) {
    return new Pair<>(key, value);
}
```

Usage:

```java
Pair<String, Integer> pair =
        createPair("Age", 25);
```

The compiler infers:

```text
K = String
V = Integer
```

---

# 11. Generic Method Returning a Different Type

Consider:

```java
public static <T, R> R transform(
        T value,
        Function<T, R> function
) {
    return function.apply(value);
}
```

Usage:

```java
String text = "Java";

Integer length =
        transform(text, String::length);
```

The compiler determines:

```text
T = String
R = Integer
```

This pattern is foundational to functional programming in Java.

---

# 12. Generic Method with Collections

Generic Methods are frequently used with collections.

Example:

```java
public static <T> T first(List<T> values) {
    return values.get(0);
}
```

Usage:

```java
List<String> names =
        List.of("Pintu", "Rahul");

String first = first(names);
```

The compiler infers:

```text
T = String
```

For:

```java
List<Integer> numbers =
        List.of(10, 20, 30);

Integer first = first(numbers);
```

we get:

```text
T = Integer
```

---

# 13. Generic Method with Two Collections

Consider:

```java
public static <T> void copy(
        List<T> source,
        List<T> destination
) {
    destination.addAll(source);
}
```

Both parameters use the same `T`.

This establishes a relationship:

```text
source      → List<T>
destination → List<T>
```

Example:

```java
List<String> source =
        new ArrayList<>();

List<String> destination =
        new ArrayList<>();

copy(source, destination);
```

The compiler infers:

```text
T = String
```

---

# 14. Why `<T>` Is More Powerful Than `Object`

Compare:

```java
public static Object identity(Object value) {
    return value;
}
```

with:

```java
public static <T> T identity(T value) {
    return value;
}
```

The first says:

```text
Object → Object
```

The second says:

```text
T → T
```

The second establishes a relationship between input and output.

For example:

```java
String result = identity("Java");
```

The compiler knows:

```text
T = String
```

No cast is necessary.

---

# 15. Generic Methods and Type Inference

Java can often infer the type parameter automatically.

Consider:

```java
public static <T> T identity(T value) {
    return value;
}
```

Calling:

```java
String text = identity("Java");
```

The compiler determines:

```text
T = String
```

Calling:

```java
Integer number = identity(100);
```

The compiler determines:

```text
T = Integer
```

This is called **type inference**.

---

# 16. Explicit Type Arguments

You can explicitly specify the type argument for a Generic Method.

Example:

```java
public static <T> T identity(T value) {
    return value;
}
```

Normally:

```java
String value =
        identity("Java");
```

Explicitly:

```java
String value =
        Utility.<String>identity("Java");
```

The syntax:

```text
Utility.<String>identity(...)
        ↑
Explicit type argument
```

is sometimes called a **type witness**.

It is useful when type inference cannot determine the intended type or when you want to make the type explicit.

---

# 17. Type Witness Example

Consider:

```java
public static <T> List<T> emptyList() {
    return new ArrayList<>();
}
```

Usually:

```java
List<String> names =
        emptyList();
```

The compiler can infer:

```text
T = String
```

You can also explicitly write:

```java
List<String> names =
        Utility.<String>emptyList();
```

The explicit type argument tells the compiler:

```text
T = String
```

---

# 18. Generic Method with Bounds

A Generic Method can restrict its type parameter.

Example:

```java
public static <T extends Number>
double doubleValue(T value) {
    return value.doubleValue();
}
```

Usage:

```java
double a = doubleValue(10);
double b = doubleValue(10.5);
```

The bound:

```java
<T extends Number>
```

guarantees that `T` is a subtype of `Number`.

Therefore:

```java
value.doubleValue()
```

is valid.

---

# 19. Generic Method with `Comparable`

A very common interview example:

```java
public static <T extends Comparable<T>>
T max(T first, T second) {

    return first.compareTo(second) >= 0
            ? first
            : second;
}
```

Usage:

```java
Integer max =
        max(10, 20);

String result =
        max("Java", "Generics");
```

The bound guarantees:

```text
T implements Comparable<T>
```

Therefore the compiler allows:

```java
first.compareTo(second)
```

---

# 20. Generic Method with Multiple Bounds

A Generic Method can have multiple bounds.

```java
public static <
        T extends Number & Comparable<T>
        >
T max(T first, T second) {

    return first.compareTo(second) >= 0
            ? first
            : second;
}
```

The type `T` must satisfy both:

```text
Number
AND
Comparable<T>
```

Remember:

> If a class appears in multiple bounds, the class bound must come first.

Valid:

```java
<T extends Number & Comparable<T>>
```

Invalid:

```java
<T extends Comparable<T> & Number>
```

---

# 21. Generic Method vs Generic Class

These concepts are frequently confused.

### Generic Class

```java
class Box<T> {

    private T value;
}
```

`T` belongs to the class.

### Generic Method

```java
class Utility {

    static <T> T identity(T value) {
        return value;
    }
}
```

`T` belongs to the method.

A class can be non-generic while containing Generic Methods:

```text
Utility
   |
   +── <T> identity(T)
   +── <T> first(List<T>)
```

A Generic Class can also contain non-generic methods:

```java
class Box<T> {

    private T value;

    public T get() {
        return value;
    }

    public int size() {
        return 1;
    }
}
```

`size()` does not need its own type parameter.

---

# 22. Generic Method vs Generic Class Type Parameter

Consider:

```java
class Box<T> {

    private T value;

    public T getValue() {
        return value;
    }

    public <U> U identity(U value) {
        return value;
    }
}
```

There are two separate type parameters:

```text
T
→ class-level

U
→ method-level
```

For:

```java
Box<String> box = new Box<>();
```

we have:

```text
T = String
```

For:

```java
Integer result = box.identity(100);
```

we have:

```text
U = Integer
```

The method's `U` is completely independent of the class's `T`.

---

# 23. Type Parameter Shadowing

Consider:

```java
class Example<T> {

    public <T> T process(T value) {
        return value;
    }
}
```

This is legal, but the method-level `T` shadows the class-level `T`.

The two `T`s are different type parameters.

Prefer:

```java
class Example<T> {

    public <U> U process(U value) {
        return value;
    }
}
```

This makes the relationship easier to understand.

### Interview Point

If an interviewer asks:

> Are these two `T`s the same?

Answer:

> No. The method-level `T` shadows the class-level `T`; they are separate type parameters with different scopes.

---

# 24. Generic Method in a Static Context

Static methods cannot use a class's type parameter directly.

Invalid:

```java
class Box<T> {

    // public static T getValue() { // ❌
    //     return null;
    // }
}
```

But the static method can declare its own type parameter:

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }
}
```

This works because:

```text
T
↓
belongs to the method
```

not to the class.

---

# 25. Generic Methods and `var`

Generic Method inference also works with local variable type inference.

Example:

```java
public static <T> T identity(T value) {
    return value;
}
```

Usage:

```java
var result = identity("Java");
```

The compiler determines the inferred type of `result` based on the Generic Method invocation.

Conceptually:

```text
identity("Java")
       ↓
T = String
       ↓
result → String
```

`var` does not remove type safety; it simply allows the compiler to infer the local variable's static type.

---

# 26. Generic Methods and Lambda Expressions

Generic Methods work closely with functional interfaces.

Example:

```java
public static <T, R> R transform(
        T value,
        Function<T, R> function
) {
    return function.apply(value);
}
```

Usage:

```java
Integer length =
        transform(
                "Java",
                text -> text.length()
        );
```

The compiler determines:

```text
T = String
R = Integer
```

This becomes particularly important when working with Streams and Java functional APIs.

---

# 27. Generic Methods and Method References

The same method can use a method reference:

```java
Integer length =
        transform(
                "Java",
                String::length
        );
```

The compiler infers:

```text
String → Integer
```

through the Generic Method and `Function<T, R>` relationship.

---

# 28. Generic Method with Upper-Bounded Wildcards

A Generic Method can also combine type parameters and wildcards.

Example:

```java
public static <T> void printAll(
        List<? extends T> values
) {
    for (T value : values) {
        System.out.println(value);
    }
}
```

Usage:

```java
List<Integer> numbers =
        List.of(1, 2, 3);

printAll(numbers);
```

The method can operate on a list of a subtype of `T`.

This is an important bridge between:

```text
Generic Type Parameters
+
Wildcards
```

which becomes crucial in the next advanced sections.

---

# 29. Generic Method with Lower-Bounded Wildcards

Example:

```java
public static <T> void addValue(
        List<? super T> list,
        T value
) {
    list.add(value);
}
```

Usage:

```java
List<Number> numbers =
        new ArrayList<>();

addValue(numbers, 10);
```

Here:

```text
T = Integer
```

and:

```text
List<? super Integer>
```

can accept the `Integer`.

This is an example of the PECS principle:

```text
Consumer → super
Producer → extends
```

PECS will be covered in detail in the Wildcards section.

---

# 30. Generic Method with Arrays

A simple Generic Method can operate on arrays:

```java
public static <T> T first(T[] values) {
    return values[0];
}
```

Usage:

```java
String[] names = {
    "Pintu",
    "Rahul"
};

String first = first(names);
```

and:

```java
Integer[] numbers = {
    10,
    20
};

Integer first = first(numbers);
```

The compiler infers the type parameter from the array.

---

# 31. Generic Method with Varargs

A Generic Method can also use varargs:

```java
@SafeVarargs
public static <T> List<T> asList(T... values) {
    return Arrays.asList(values);
}
```

Usage:

```java
List<String> names =
        asList("Pintu", "Rahul");

List<Integer> numbers =
        asList(10, 20, 30);
```

Generic varargs have special considerations because of type erasure and potential heap pollution.

The `@SafeVarargs` annotation is related to this issue and will be discussed in the advanced sections.

---

# 32. Generic Method Returning a Collection

Example:

```java
public static <T> List<T> singleton(T value) {

    List<T> result = new ArrayList<>();

    result.add(value);

    return result;
}
```

Usage:

```java
List<String> names =
        singleton("Java");
```

The compiler infers:

```text
T = String
```

Another call:

```java
List<Integer> numbers =
        singleton(100);
```

gives:

```text
T = Integer
```

---

# 33. Generic Method and Type Relationships

Consider:

```java
public static <T> T choose(
        T first,
        T second
) {
    return first;
}
```

Calling:

```java
String result =
        choose("Java", "Generics");
```

allows:

```text
T = String
```

But:

```java
var result = choose(
        "Java",
        new StringBuilder()
);
```

can result in a type inferred from the common compatible type determined by Java's inference rules.

The important point is:

> Generic Method type inference is based on the constraints created by method arguments, target types, bounds, and other contextual information.

The compiler does considerably more than simply look at one argument.

---

# 34. Generic Method and Return Type Inference

Consider:

```java
public static <T> T create() {
    return null;
}
```

There is no method argument from which to infer `T`.

Therefore, the target type can become important:

```java
String value = Utility.create();
```

The compiler can infer:

```text
T = String
```

You can also explicitly specify:

```java
String value =
        Utility.<String>create();
```

This is a useful example of **target typing**.

---

# 35. Type Inference Can Depend on the Target Type

Consider:

```java
public static <T> T create() {
    return null;
}
```

Then:

```java
String value = create();
```

provides target information:

```text
Expected type = String
```

Therefore:

```text
T = String
```

But without enough context:

```java
create();
```

there may be no useful target type for the compiler to infer.

This distinction becomes important in advanced Generic type inference.

---

# 36. Generic Method and Explicit Type Witness

When inference is ambiguous or you want to make the type explicit:

```java
Utility.<String>create();
```

The syntax is:

```text
ClassName.<TypeArgument>methodName(...)
```

For an instance method:

```java
object.<String>method(...)
```

The `<String>` before the method name is the explicit type argument.

---

# 37. Generic Methods and Exceptions

Generic Methods can declare type parameters related to exceptions.

A classic advanced example is:

```java
public static <T extends Throwable>
void throwException(T exception) throws T {
    throw exception;
}
```

The type parameter is bounded by `Throwable`.

This pattern demonstrates that Generic type parameters can participate in exception declarations.

Advanced exception-related Generic patterns are not usually SDE-1 material, but understanding them is useful for deep Java knowledge.

---

# 38. Generic Methods and `throws`

Consider:

```java
public static <T extends Exception>
void execute(T exception) throws T {
    throw exception;
}
```

The same `T` appears in:

```text
parameter type
+
throws clause
```

This demonstrates that a type parameter can participate in multiple parts of a method declaration.

---

# 39. Generic Methods in Standard Java APIs

Generic Methods are everywhere in the Java standard library.

Examples include:

```java
Collections.sort(...)
Collections.max(...)
Collections.min(...)
Collections.copy(...)
Collections.emptyList(...)
Collections.singleton(...)
```

For example, conceptually:

```java
public static <T extends Comparable<? super T>>
T max(Collection<? extends T> collection)
```

This signature combines several advanced concepts:

```text
Generic Method
+
Type Bounds
+
Wildcards
+
Variance
+
Comparable
```

Understanding signatures like this is an excellent SDE-2/SDE-3 skill.

---

# 40. Generic Method Signature Analysis

Consider:

```java
static <T> T identity(T value)
```

Read it from left to right:

```text
<T>
    ↓
Declares type parameter T

T
    ↓
Return type

identity
    ↓
Method name

T value
    ↓
Parameter uses T
```

Therefore:

```text
T → input type
T → output type
```

The method guarantees:

```text
input type = output type
```

subject to Java's type inference and type system.

---

# 41. Generic Method with Two Type Relationships

Consider:

```java
static <S, T> T convert(
        S source,
        Function<S, T> converter
)
```

Breakdown:

```text
<S, T>
    ↓
Two type parameters

S source
    ↓
Input type

Function<S, T>
    ↓
Conversion from S to T

T
    ↓
Return type
```

So:

```text
S → T
```

For:

```java
convert(
    "123",
    Integer::parseInt
)
```

we get:

```text
S = String
T = Integer
```

Therefore:

```text
String → Integer
```

This is the type-system thinking expected at stronger SDE-2/SDE-3 levels.

---

# 42. Common Mistakes

## Mistake 1 — Putting `<T>` After the Return Type

Incorrect:

```java
public T <T> identity(T value) {
    return value;
}
```

Correct:

```java
public <T> T identity(T value) {
    return value;
}
```

The type parameter declaration comes before the return type.

---

## Mistake 2 — Thinking the Class Must Be Generic

This is valid:

```java
class Utility {

    static <T> T identity(T value) {
        return value;
    }
}
```

The class doesn't need `<T>`.

---

## Mistake 3 — Confusing Class `T` and Method `T`

```java
class Example<T> {

    public <U> U process(U value) {
        return value;
    }
}
```

`T` and `U` are independent.

---

## Mistake 4 — Using a Class Type Parameter in a Static Method

Invalid:

```java
class Box<T> {

    // static T create(); // ❌
}
```

Instead:

```java
class Utility {

    static <T> T create() {
        return null;
    }
}
```

---

## Mistake 5 — Assuming Generic Methods Always Infer From Arguments

Not necessarily.

Consider:

```java
static <T> T create() {
    return null;
}
```

There are no arguments.

The compiler may rely on target typing or explicit type arguments.

---

# 43. SDE-1 Interview Questions

### Q1. What is a Generic Method?

A method that declares one or more type parameters independently of the class containing it.

Example:

```java
public static <T> T identity(T value) {
    return value;
}
```

---

### Q2. Where is the type parameter declared?

Before the return type:

```java
<T> T method(T value)
```

---

### Q3. Can a non-generic class contain a Generic Method?

Yes.

```java
class Utility {

    static <T> T identity(T value) {
        return value;
    }
}
```

---

### Q4. Can a Generic Class contain a Generic Method?

Yes.

```java
class Box<T> {

    public <U> U identity(U value) {
        return value;
    }
}
```

---

### Q5. Can a Generic Method have multiple type parameters?

Yes.

```java
static <K, V> Pair<K, V> create(K key, V value) {
    return new Pair<>(key, value);
}
```

---

# 44. SDE-2 Interview Questions

### Q1. What is the difference between a Generic Class and Generic Method?

A Generic Class declares type parameters at the class level:

```java
class Box<T>
```

A Generic Method declares type parameters at the method level:

```java
<T> T method(T value)
```

---

### Q2. Why does `<T>` appear before the return type?

Because Java needs to distinguish the type parameter declaration from the return type.

```java
<T> T identity(T value)
```

The first `T` is the declaration; the second is the return type.

---

### Q3. Can a Generic Method use the class's type parameter?

Yes, if the class is Generic:

```java
class Box<T> {

    public T get() {
        return null;
    }
}
```

But a method can also declare its own independent type parameter:

```java
public <U> U convert(U value)
```

---

### Q4. What is a type witness?

An explicit type argument supplied to a Generic Method:

```java
Utility.<String>identity("Java");
```

---

### Q5. Can Generic Methods have bounds?

Yes:

```java
<T extends Number>
```

or:

```java
<T extends Comparable<T>>
```

---

# 45. SDE-3 Interview Questions

At SDE-3 level, you should be able to reason about:

1. Generic Method type inference.
2. Target typing.
3. Explicit type witnesses.
4. Multiple type parameters.
5. Generic Methods combined with wildcards.
6. Generic Methods combined with bounds.
7. Recursive Generic bounds.
8. Generic methods in functional APIs.
9. Generic methods in standard Java Collections.
10. Type erasure implications.
11. Generic varargs and heap pollution.
12. Generic exception patterns.
13. Method overload resolution involving Generic Methods.
14. Type inference constraints.
15. Designing Generic utility APIs.
16. Understanding complex signatures such as:
    `Function<? super T, ? extends R>`.

---

# 46. Practical Backend Examples

## Generic Mapper

```java
interface Mapper<S, T> {

    T map(S source);
}
```

Generic utility:

```java
class MappingUtils {

    public static <S, T> T map(
            S source,
            Mapper<S, T> mapper
    ) {
        return mapper.map(source);
    }
}
```

Usage:

```java
UserDto dto =
        MappingUtils.map(
                user,
                userMapper
        );
```

The relationship is:

```text
User → UserDto
```

---

## Generic Cache Utility

```java
static <K, V> V getOrDefault(
        Map<K, V> map,
        K key,
        V defaultValue
) {
    V value = map.get(key);

    return value != null
            ? value
            : defaultValue;
}
```

Usage:

```java
String name =
        getOrDefault(
                userNames,
                101L,
                "Unknown"
        );
```

The Generic Method preserves:

```text
Map<K,V>
K → key
V → value
```

---

## Generic Retry Utility

A reusable backend utility can also use a Generic Method:

```java
static <T> T execute(
        Supplier<T> operation
) {
    return operation.get();
}
```

Usage:

```java
Payment payment =
        execute(() -> paymentService.fetch(id));
```

The method can work with:

```text
User
Payment
Order
Transaction
```

without changing the implementation.

---

# 47. Mental Model

Think of a Generic Method as a **type-parameterized operation**.

```text
                  Generic Method
                       │
                       ↓
             <T> T identity(T)
                       │
             ┌─────────┴─────────┐
             ↓                   ↓
        identity(String)   identity(Integer)
             ↓                   ↓
          T = String          T = Integer
             ↓                   ↓
          String              Integer
```

For transformations:

```text
              <S, T> T convert(S)
                       │
                       ↓
                 S → T
                       │
            ┌──────────┴──────────┐
            ↓                     ↓
      String → Integer        User → UserDto
```

The key idea is:

> **A Generic Method lets the type relationship be determined per method invocation rather than being fixed for the entire class.**

---

# 48. Generic Method Design Checklist

When designing a Generic Method, ask:

```text
1. What type relationship does the method need to express?

2. Should the method preserve the same type?
   <T> T

3. Should it transform one type into another?
   <S, T> T

4. Should the type have a bound?

5. Can the compiler infer the type?

6. Would an explicit type witness improve clarity?

7. Should a wildcard be used instead of a named type parameter?

8. Does the method need to relate multiple parameters?

9. Does the return type depend on an input type?

10. Does the Generic Method make the API safer than Object?
```

---

# 49. Key Takeaways

```text
1. A Generic Method declares its own type parameters.

2. Type parameters are declared before the return type.

3. Generic Methods can exist in non-generic classes.

4. Generic Methods can also exist inside Generic Classes.

5. Method-level type parameters have their own scope.

6. Method-level and class-level type parameters are independent.

7. Generic Methods can have multiple type parameters.

8. Generic Methods can establish relationships between inputs
   and outputs.

9. Java can often infer Generic Method type arguments automatically.

10. Explicit type arguments can be supplied using type witnesses.

11. Generic Methods can use bounded type parameters.

12. Generic Methods can combine type parameters and wildcards.

13. Generic Methods are heavily used in Java Collections and
    functional programming APIs.

14. Generic Methods are useful for reusable backend utilities.

15. Generic Methods can express transformations such as S → T.

16. Generic Methods provide stronger type safety than Object-based APIs.

17. Understanding Generic Method signatures is essential for
    advanced Java and SDE-2/SDE-3 interviews.
```

---

# 50. Quick Revision

### Basic Generic Method

```java
static <T> T identity(T value) {
    return value;
}
```

### Multiple Type Parameters

```java
static <K, V> Pair<K, V> create(
        K key,
        V value
) {
    return new Pair<>(key, value);
}
```

### Bounded Type Parameter

```java
static <T extends Number>
double value(T number) {
    return number.doubleValue();
}
```

### Comparable Bound

```java
static <T extends Comparable<T>>
T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
```

### Type Witness

```java
Utility.<String>identity("Java");
```

### Generic Transformation

```java
static <S, T> T convert(
        S source,
        Function<S, T> converter
) {
    return converter.apply(source);
}
```

### Class + Method Generics

```java
class Box<T> {

    public <U> U identity(U value) {
        return value;
    }
}
```

```text
T → class-level
U → method-level
```

### Most Important Rule

> **A Generic Class parameterizes the class; a Generic Method parameterizes an individual method invocation.**

---

# 51. Next Topic

```text
01-Generics-Fundamentals/
├── 01-What-Are-Generics.md
├── 02-Why-Generics.md
├── 03-Type-Parameters.md
├── 04-Generic-Classes.md
├── 05-Generic-Interfaces.md
├── 06-Generic-Methods.md
└── 07-Generic-Constructors.md
```

The next topic is **Generic Constructors**. We will cover both kinds of constructors that commonly get confused: constructors using a **class-level type parameter** and constructors that declare their **own independent type parameter**, including the important distinction between a generic class and a generic constructor.

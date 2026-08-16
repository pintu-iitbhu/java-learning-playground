# Method References

## 1. Overview

A **method reference** is a shorthand syntax for a lambda expression that simply calls an existing method.

Method references allow us to refer to a method without invoking it immediately.

The syntax uses:

```java
::
```

Example:

```java
Function<String, Integer> length =
        String::length;
```

This is equivalent to:

```java
Function<String, Integer> length =
        value -> value.length();
```

Method references make functional code more concise and readable when an existing method already provides the required behavior.

---

## 2. Why Do Method References Exist?

Consider:

```java
users.forEach(user -> System.out.println(user));
```

The lambda only forwards the argument to an existing method.

A method reference expresses the same intent more directly:

```java
users.forEach(System.out::println);
```

The idea is:

```text
Lambda
    ↓
value -> existingMethod(value)

Method Reference
    ↓
existingType::existingMethod
```

Therefore:

> Use a method reference when an existing method already matches the functional interface's required method signature.

---

## 3. Basic Syntax

General syntax:

```java
ClassName::methodName
```

or:

```java
object::methodName
```

There are four major forms:

```text
1. Static method reference
2. Instance method reference of a particular object
3. Instance method reference of an arbitrary object of a particular type
4. Constructor reference
```

Constructor references are closely related but are covered separately in:

```text
15-Constructor-References.md
```

---

# 4. Static Method Reference

A static method reference has the form:

```java
ClassName::staticMethod
```

Example:

```java
Function<Integer, Integer> absoluteValue =
        Math::abs;
```

Equivalent lambda:

```java
Function<Integer, Integer> absoluteValue =
        value -> Math.abs(value);
```

The method is not executed when the reference is created.

It is executed when the functional interface method is invoked:

```java
absoluteValue.apply(-10);
```

---

## 4.1 Another Example

```java
BinaryOperator<Integer> add =
        Integer::sum;
```

Equivalent:

```java
BinaryOperator<Integer> add =
        (a, b) -> Integer.sum(a, b);
```

Usage:

```java
int result = add.apply(10, 20);
```

Result:

```text
30
```

---

# 5. Instance Method Reference of a Particular Object

Syntax:

```java
object::instanceMethod
```

Example:

```java
String prefix = "Hello ";

Function<String, String> greeting =
        prefix::concat;
```

Equivalent lambda:

```java
Function<String, String> greeting =
        value -> prefix.concat(value);
```

Usage:

```java
System.out.println(greeting.apply("Pintu"));
```

Output:

```text
Hello Pintu
```

The reference is tied to a **specific object**.

---

## 5.1 Example with `System.out`

```java
Consumer<String> printer =
        System.out::println;
```

Equivalent:

```java
Consumer<String> printer =
        message -> System.out.println(message);
```

Here:

```text
System.out
    ↓
specific PrintStream object
    ↓
println()
```

---

# 6. Instance Method Reference of an Arbitrary Object

This is the form that initially causes the most confusion.

Syntax:

```java
ClassName::instanceMethod
```

Example:

```java
Function<String, Integer> length =
        String::length;
```

Equivalent lambda:

```java
Function<String, Integer> length =
        value -> value.length();
```

The input object becomes the receiver of the method call.

Conceptually:

```text
String::length

       ↓

value -> value.length()
```

---

## 6.1 Another Example

```java
Function<String, String> upper =
        String::toUpperCase;
```

Equivalent:

```java
Function<String, String> upper =
        value -> value.toUpperCase();
```

Usage:

```java
System.out.println(upper.apply("java"));
```

Output:

```text
JAVA
```

---

# 7. The Four Forms

| Form                     | Example               | Equivalent Lambda            |
| ------------------------ | --------------------- | ---------------------------- |
| Static method            | `Math::abs`           | `x -> Math.abs(x)`           |
| Particular object        | `System.out::println` | `x -> System.out.println(x)` |
| Arbitrary object of type | `String::length`      | `x -> x.length()`            |
| Constructor              | `User::new`           | `() -> new User()`           |

The fourth form is a constructor reference and will be covered separately.

---

# 8. Method Reference vs Lambda

Consider:

```java
users.forEach(user -> System.out.println(user));
```

The lambda performs exactly one method invocation.

We can simplify it:

```java
users.forEach(System.out::println);
```

### Rule of thumb

If the lambda looks like:

```java
x -> object.method(x)
```

consider:

```java
object::method
```

If it looks like:

```java
x -> Type.method(x)
```

consider:

```java
Type::method
```

But the signatures must actually match.

---

# 9. Method References Are Not Method Calls

This is important.

Consider:

```java
String::toUpperCase
```

This does **not** call `toUpperCase()` immediately.

It creates a method reference that can be used where a compatible functional interface is expected.

For example:

```java
Function<String, String> upper =
        String::toUpperCase;
```

The method executes when:

```java
upper.apply("java");
```

is called.

Therefore:

```text
Method reference
    ≠
Method invocation
```

---

# 10. Method Reference and Target Typing

A method reference does not contain enough information by itself to determine its functional-interface type.

For example:

```java
String::length
```

needs a target type.

This works:

```java
Function<String, Integer> length =
        String::length;
```

because the compiler knows:

```text
Input  → String
Output → Integer
```

The method:

```java
int length()
```

matches:

```text
String → int
```

with boxing to `Integer` for the generic `Function`.

---

# 11. Method Reference to Static Methods

Example:

```java
Function<String, Integer> parser =
        Integer::parseInt;
```

Equivalent:

```java
Function<String, Integer> parser =
        value -> Integer.parseInt(value);
```

Usage:

```java
int number = parser.apply("123");
```

---

## 11.1 Static Method with Multiple Arguments

```java
BiFunction<Integer, Integer, Integer> max =
        Math::max;
```

Equivalent:

```java
BiFunction<Integer, Integer, Integer> max =
        (a, b) -> Math.max(a, b);
```

---

# 12. Method Reference to Instance Method of a Particular Object

Example:

```java
String prefix = "Hello ";

Function<String, String> addPrefix =
        prefix::concat;
```

Equivalent:

```java
Function<String, String> addPrefix =
        value -> prefix.concat(value);
```

The receiver is already known:

```text
prefix
  ↓
prefix.concat(value)
```

---

# 13. Method Reference to Instance Method of an Arbitrary Object

Consider:

```java
Function<String, Integer> length =
        String::length;
```

Here the receiver is not known when the reference is created.

The input supplied later becomes the receiver.

Conceptually:

```text
length.apply("Java")

        ↓

"Java".length()
```

This is different from:

```java
String text = "Java";

Supplier<Integer> length =
        text::length;
```

Here `text` is already the specific receiver.

---

# 14. Important Difference: Particular vs Arbitrary Object

### Particular object

```java
String text = "Java";

Supplier<Integer> length =
        text::length;
```

Equivalent:

```java
Supplier<Integer> length =
        () -> text.length();
```

The object is already known.

---

### Arbitrary object

```java
Function<String, Integer> length =
        String::length;
```

Equivalent:

```java
Function<String, Integer> length =
        text -> text.length();
```

The object comes from the functional-interface argument.

---

# 15. Method References with `Comparator`

Method references are frequently used with `Comparator`.

Example:

```java
users.sort(
        Comparator.comparing(User::getName)
);
```

Equivalent conceptually:

```java
users.sort(
        Comparator.comparing(
                user -> user.getName()
        )
);
```

This is one of the most common real-world uses of method references.

---

# 16. Method References with Streams

Consider:

```java
List<String> names =
        users.stream()
                .map(User::getName)
                .toList();
```

Equivalent:

```java
List<String> names =
        users.stream()
                .map(user -> user.getName())
                .toList();
```

Another example:

```java
List<String> normalized =
        names.stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .toList();
```

This creates a clean transformation pipeline.

---

# 17. Method References with `forEach`

Example:

```java
names.forEach(System.out::println);
```

Equivalent:

```java
names.forEach(name -> System.out.println(name));
```

This is generally more readable because the lambda adds no additional logic.

---

# 18. Method References with `Optional`

Example:

```java
Optional<User> user = findUser();

user.map(User::getName)
        .ifPresent(System.out::println);
```

Conceptually:

```text
map()
    ↓
Function<User, String>

ifPresent()
    ↓
Consumer<String>
```

Method references make the pipeline concise.

---

# 19. Method References with `CompletableFuture`

Example:

```java
CompletableFuture
        .supplyAsync(this::loadUser)
        .thenApply(this::transformUser)
        .thenAccept(this::sendResponse);
```

Here method references represent:

```text
this::loadUser
    → Supplier

this::transformUser
    → Function

this::sendResponse
    → Consumer
```

This demonstrates how method references integrate with functional APIs.

---

# 20. Bound and Unbound Method References

A useful advanced terminology is:

### Bound method reference

The receiver object is already known.

```java
String text = "Java";

Supplier<Integer> length =
        text::length;
```

The reference is **bound** to `text`.

---

### Unbound method reference

The receiver is supplied as an argument.

```java
Function<String, Integer> length =
        String::length;
```

Conceptually:

```java
text -> text.length()
```

The receiver is not bound when the reference is created.

---

# 21. Method Reference with Overloaded Methods

Method references can refer to overloaded methods.

For example:

```java
System.out::println
```

`println()` has multiple overloads.

The compiler uses the target functional-interface type to determine which method is appropriate.

For example:

```java
Consumer<String> printer =
        System.out::println;
```

selects the appropriate `println(String)` signature.

This is another example of **target typing**.

---

# 22. Method Reference with Generic Methods

Method references can also work with generic methods when the compiler can infer the required types.

For example:

```java
Function<String, String> identity =
        Function.identity();
```

Note that `Function.identity()` returns a `Function`, rather than being itself a method reference.

The important point is that Java's type inference works heavily with functional APIs.

---

# 23. Method Reference with Constructors

Constructor references use:

```java
ClassName::new
```

Example:

```java
Supplier<User> factory =
        User::new;
```

Equivalent:

```java
Supplier<User> factory =
        () -> new User();
```

With parameters:

```java
Function<String, User> factory =
        User::new;
```

Equivalent:

```java
Function<String, User> factory =
        name -> new User(name);
```

Constructor references will be covered in detail in:

```text
15-Constructor-References.md
```

---

# 24. Method Reference and Return Types

A method reference must be compatible with the target functional interface.

Example:

```java
Function<String, Integer> length =
        String::length;
```

`String.length()` returns `int`.

Java can box the `int` into `Integer` to satisfy:

```java
Function<String, Integer>
```

Similarly, primitive-specialized interfaces can avoid boxing:

```java
ToIntFunction<String> length =
        String::length;
```

This directly represents:

```text
String → int
```

---

# 25. Method Reference and Parameter Matching

Consider:

```java
BiFunction<String, String, String> concat =
        String::concat;
```

Equivalent:

```java
BiFunction<String, String, String> concat =
        (a, b) -> a.concat(b);
```

The first input becomes the receiver:

```text
(a, b)
 ↓
a.concat(b)
```

This is the key idea behind unbound instance-method references.

---

# 26. When Method References Improve Readability

Good:

```java
users.stream()
        .map(User::getName)
        .toList();
```

The operation is obvious.

Good:

```java
names.forEach(System.out::println);
```

The operation is obvious.

Good:

```java
users.sort(Comparator.comparing(User::getName));
```

The intent is clear.

---

# 27. When a Lambda Is Better

A method reference is not always more readable.

Consider:

```java
users.stream()
        .map(user -> normalizeUserName(user, configuration))
        .toList();
```

Trying to force a method reference may not improve the code.

Prefer the lambda when:

* Additional logic is required.
* Multiple operations are performed.
* Arguments need to be reordered.
* The method reference is difficult to understand.
* The lambda communicates intent better.

For example:

```java
x -> x * 2 + 10
```

cannot simply become a method reference unless a suitable existing method already expresses that operation.

---

# 28. Common Mistakes

## Mistake 1: Calling the method instead of referencing it

Wrong:

```java
names.forEach(System.out.println());
```

Correct:

```java
names.forEach(System.out::println);
```

The first attempts to invoke the method immediately.

The second passes a method reference.

---

## Mistake 2: Assuming every lambda can become a method reference

Not every lambda has a corresponding existing method.

For example:

```java
x -> x * 2 + 1
```

cannot become a method reference unless such behavior is already encapsulated in a method.

---

## Mistake 3: Confusing bound and unbound references

These are different:

```java
text::length
```

and:

```java
String::length
```

The first is bound to a particular object.

The second uses its input as the receiver.

---

## Mistake 4: Ignoring target type

This:

```java
String::length
```

needs contextual information to determine how it should be used.

For example:

```java
Function<String, Integer> f =
        String::length;
```

---

## Mistake 5: Forcing method references for shorter code

This:

```java
.map(User::getName)
```

is good.

But shorter does not always mean clearer.

Choose based on readability, not character count.

---

# 29. Method Reference vs Lambda: Comparison

| Lambda                       | Method Reference      |
| ---------------------------- | --------------------- |
| `x -> x.length()`            | `String::length`      |
| `x -> System.out.println(x)` | `System.out::println` |
| `x -> Math.abs(x)`           | `Math::abs`           |
| `(a,b) -> Integer.sum(a,b)`  | `Integer::sum`        |
| `x -> x.toUpperCase()`       | `String::toUpperCase` |
| `() -> new User()`           | `User::new`           |

The method reference is primarily a readability feature when an existing method already matches the required behavior.

---

# 30. Internal Details

A method reference is not a special runtime object representing "a method pointer" in the traditional C/C++ sense.

It is an expression that is converted to a compatible functional-interface target.

For example:

```java
Function<String, Integer> length =
        String::length;
```

Conceptually, the compiler/runtime creates behavior compatible with:

```java
value -> value.length();
```

The actual JVM implementation is tied to the lambda/method-reference machinery, including `invokedynamic`.

The important distinction is:

```text
Source code
    ↓
Method reference expression
    ↓
Target functional interface
    ↓
JVM lambda/metafactory machinery
```

---

# 31. Performance Considerations

Method references generally should not be treated as a performance optimization over equivalent lambdas.

For example:

```java
String::length
```

and:

```java
x -> x.length()
```

should primarily be viewed as two ways of expressing the same behavior.

Choose method references for:

* Readability
* Conciseness
* Clear intent

Choose lambdas when they better express the required logic.

For performance-sensitive code, consider the surrounding operation:

* Stream overhead
* Boxing
* Allocation
* Method dispatch
* Data size
* Pipeline complexity

rather than assuming method references are inherently faster.

---

# 32. Thread-Safety Considerations

A method reference does not automatically make an operation thread-safe.

For example:

```java
List<String> names = new ArrayList<>();

Consumer<String> add =
        names::add;
```

The method reference points to a mutable object's method.

If the reference is used concurrently, the thread-safety characteristics of `ArrayList` still apply.

Therefore:

> Method references change syntax, not the thread-safety semantics of the referenced object or method.

---

# 33. Real-World Usage

### Stream transformation

```java
users.stream()
        .map(User::getEmail)
        .toList();
```

### Filtering

```java
users.stream()
        .filter(User::isActive)
        .toList();
```

### Sorting

```java
users.sort(
        Comparator.comparing(User::getName)
);
```

### Logging

```java
users.forEach(System.out::println);
```

### Optional

```java
userOptional
        .map(User::getName)
        .ifPresent(System.out::println);
```

### Asynchronous programming

```java
future
        .thenApply(this::transform)
        .thenAccept(this::send);
```

---

# 34. Interview Questions

## SDE-1

### Q1. What is a method reference?

A method reference is shorthand for a lambda expression that refers to an existing method.

Example:

```java
String::length
```

is equivalent to:

```java
x -> x.length()
```

---

### Q2. What operator is used for method references?

```text
::
```

---

### Q3. What are the main types of method references?

1. Static method reference
2. Instance method reference of a particular object
3. Instance method reference of an arbitrary object of a particular type
4. Constructor reference

---

### Q4. Give an example of a static method reference.

```java
Function<Integer, Integer> abs =
        Math::abs;
```

---

### Q5. Give an example of an instance method reference.

```java
Consumer<String> printer =
        System.out::println;
```

---

### Q6. What is the difference between `String::length` and `text::length`?

`String::length` is an unbound reference where the input becomes the receiver.

```java
x -> x.length()
```

`text::length` is bound to a particular `text` object.

```java
() -> text.length()
```

---

### Q7. Does a method reference invoke the method immediately?

No.

It represents behavior that is invoked when the functional interface method is called.

---

# 35. SDE-2 Interview Questions

### Q1. How does Java determine which overloaded method a method reference refers to?

The compiler uses the target functional-interface type and method signature compatibility to resolve the appropriate overload.

---

### Q2. Why does `String::length` require a target type?

Because the method reference itself does not completely specify the functional-interface signature.

For example:

```java
Function<String, Integer> length =
        String::length;
```

provides the necessary target type.

---

### Q3. Can every lambda be replaced with a method reference?

No.

A method reference requires an existing method whose signature and behavior match the required lambda.

---

### Q4. What is the difference between:

```java
System.out::println
```

and:

```java
x -> System.out.println(x)
```

They represent equivalent behavior when the target type is compatible.

The first is more concise.

---

### Q5. Why is `String::length` compatible with `Function<String, Integer>` even though `length()` returns `int`?

Because Java can perform boxing from `int` to `Integer`.

For direct primitive output, a specialized interface can be used:

```java
ToIntFunction<String> length =
        String::length;
```

---

### Q6. Are method references always more readable than lambdas?

No.

Method references are best when they clearly communicate the operation. A lambda can be clearer when it contains additional logic or when the referenced method makes the behavior harder to understand.

---

# 36. SDE-3 Interview Questions

### Q1. Explain bound and unbound method references.

Bound:

```java
String text = "Java";

Supplier<Integer> length =
        text::length;
```

The receiver is already bound to `text`.

Unbound:

```java
Function<String, Integer> length =
        String::length;
```

The receiver is provided by the first functional-interface argument.

Conceptually:

```text
Bound:
() → text.length()

Unbound:
text → text.length()
```

---

### Q2. How do method references relate to `invokedynamic`?

Method references participate in the same JVM lambda/metafactory machinery used for lambda expressions. The compiler can represent the method-reference expression using `invokedynamic`, allowing the JVM to link the behavior dynamically.

---

### Q3. Does using a method reference improve performance over a lambda?

Not inherently.

A method reference should primarily be considered a readability and expressiveness feature.

Performance should be evaluated based on the complete execution context.

---

### Q4. Can a method reference capture object state?

Yes.

A bound method reference references a particular object:

```java
Consumer<String> printer =
        logger::log;
```

The reference is associated with that receiver object.

Therefore, the lifetime and thread-safety characteristics of the captured object can matter.

---

### Q5. What happens if the referenced object is mutable?

The method reference does not create immutability.

For example:

```java
Consumer<String> add =
        list::add;
```

still mutates `list`.

The method reference only changes how the behavior is expressed.

---

### Q6. When would you deliberately choose a lambda over a method reference?

Use a lambda when:

* You need additional logic.
* You need to reorder arguments.
* You need conditional behavior.
* You need to transform parameters.
* The method reference is less readable.
* You want the behavior to be explicit.

Example:

```java
(a, b) -> normalize(a) + transform(b)
```

is clearer than trying to force a method reference.

---

# 37. Quick Revision

```text
Method Reference
        ↓
Existing method as behavior
        ↓
::
```

### Four forms

```text
1. Static

ClassName::staticMethod


2. Bound instance

object::instanceMethod


3. Unbound instance

ClassName::instanceMethod


4. Constructor

ClassName::new
```

### Examples

```java
Math::abs

System.out::println

String::length

User::new
```

### Equivalent lambdas

```java
Math::abs
→ x -> Math.abs(x)

System.out::println
→ x -> System.out.println(x)

String::length
→ x -> x.length()

User::new
→ () -> new User()
```

---

# 38. One-Minute Interview Cheat Sheet

Remember:

```text
ClassName::staticMethod
    → static method

object::instanceMethod
    → specific object

ClassName::instanceMethod
    → input becomes receiver

ClassName::new
    → constructor
```

Most important distinction:

```text
text::length
    → bound

String::length
    → unbound
```

And:

```text
Method Reference
    ≈
Concise Lambda
```

but only when the existing method already matches the required functional behavior.

---

# 39. Key Takeaways

1. Method references use the `::` operator.
2. They provide a concise way to reference existing methods.
3. They are commonly used with functional interfaces.
4. A method reference does not invoke the method immediately.
5. Static methods use `ClassName::method`.
6. Bound instance methods use `object::method`.
7. Unbound instance methods use `ClassName::instanceMethod`.
8. Constructor references use `ClassName::new`.
9. Target typing helps Java determine the intended functional interface.
10. `String::length` is an example of an unbound instance-method reference.
11. `System.out::println` is an example of a bound instance-method reference.
12. Method references are heavily used with Streams, Optional, Comparator, and CompletableFuture.
13. Method references do not automatically improve performance over equivalent lambdas.
14. They do not provide thread safety or immutability.
15. Prefer method references when they make intent clearer; otherwise use a lambda.

---

## 40. Related Topics

* [11 - Lambda Expressions](./11-Lambda-Expressions.md)
* [12 - Functional Interfaces](./12-Functional-Interfaces.md)
* [13 - Built-in Functional Interfaces](./13-Built-in-Functional-Interfaces.md)
* [15 - Constructor References](./15-Constructor-References.md)
* [16 - Closures and Variable Capture](./16-Closures-and-Variable-Capture.md)
* [17 - Stream API Fundamentals](./17-Stream-API-Fundamentals.md)
* [20 - Map, Filter, Reduce](./20-Map-Filter-Reduce.md)
* [33 - Optional Fundamentals](./33-Optional-Fundamentals.md)

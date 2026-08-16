# Constructor References

## 1. Overview

A **constructor reference** is a special type of method reference used to refer to a class constructor without explicitly invoking it.

Constructor references use:

```java
::
```

with the `new` keyword:

```java
ClassName::new
```

Example:

```java
Supplier<User> factory = User::new;
```

This is equivalent to:

```java
Supplier<User> factory = () -> new User();
```

Constructor references are useful when working with:

* Lambda expressions
* Functional interfaces
* Streams
* Collections
* Factories
* Dependency injection
* Object creation strategies

---

# 2. Why Do Constructor References Exist?

Suppose we need to provide an object-creation strategy.

Without a constructor reference:

```java
Supplier<User> factory =
        () -> new User();
```

With a constructor reference:

```java
Supplier<User> factory =
        User::new;
```

The second version communicates the intent directly:

> Use the `User` constructor to create an object.

The important distinction is:

```text
User::new
    ↓
Reference to constructor

factory.get()
    ↓
Actually creates the object
```

---

# 3. Basic Syntax

The general syntax is:

```java
ClassName::new
```

Example:

```java
Supplier<User> factory =
        User::new;
```

For constructors with parameters:

```java
Function<String, User> factory =
        User::new;
```

The **target functional interface determines which constructor signature is selected**.

---

# 4. Constructor Reference Is Not Constructor Invocation

This is one of the most important concepts.

Consider:

```java
User::new
```

This does **not** immediately create a `User`.

It represents constructor behavior.

The constructor executes when the functional interface method is invoked.

```java
Supplier<User> factory = User::new;

User user = factory.get();
```

Conceptually:

```text
User::new
    ↓
Constructor reference
    ↓
Supplier<User>
    ↓
factory.get()
    ↓
new User()
    ↓
User object
```

Therefore:

```text
Constructor reference ≠ object creation
```

The reference represents the creation operation.

---

# 5. No-Argument Constructor

Consider:

```java
class User {

    User() {
    }
}
```

A constructor reference can be assigned to:

```java
Supplier<User> factory =
        User::new;
```

Equivalent lambda:

```java
Supplier<User> factory =
        () -> new User();
```

Usage:

```java
User user = factory.get();
```

---

# 6. Constructor with One Parameter

Consider:

```java
class User {

    private final String name;

    User(String name) {
        this.name = name;
    }
}
```

We can use:

```java
Function<String, User> factory =
        User::new;
```

Equivalent:

```java
Function<String, User> factory =
        name -> new User(name);
```

Usage:

```java
User user = factory.apply("Pintu");
```

The mapping is:

```text
Function<String, User>
        ↓
String → User

User::new
        ↓
User(String)
```

---

# 7. Constructor with Two Parameters

Consider:

```java
class User {

    private final String name;
    private final int age;

    User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

We can use:

```java
BiFunction<String, Integer, User> factory =
        User::new;
```

Equivalent:

```java
BiFunction<String, Integer, User> factory =
        (name, age) -> new User(name, age);
```

Usage:

```java
User user =
        factory.apply("Pintu", 28);
```

---

# 8. Constructor Parameters and Functional Interfaces

There is no special functional interface called `Constructor`.

Instead, Java matches the constructor to the target functional interface.

For example:

```java
Supplier<User>
```

means:

```text
() → User
```

Therefore Java looks for:

```java
User()
```

---

Similarly:

```java
Function<String, User>
```

means:

```text
String → User
```

Therefore Java looks for:

```java
User(String)
```

And:

```java
BiFunction<String, Integer, User>
```

means:

```text
(String, Integer) → User
```

Therefore Java looks for:

```java
User(String, Integer)
```

---

# 9. Constructor Reference with Custom Functional Interface

Constructor references are not limited to built-in functional interfaces.

Example:

```java
@FunctionalInterface
interface UserFactory {
    User create(String name);
}
```

Now:

```java
UserFactory factory =
        User::new;
```

Equivalent:

```java
UserFactory factory =
        name -> new User(name);
```

This can be useful when the object-creation operation has domain-specific meaning.

---

# 10. Constructor Reference with Generic Types

Constructor references work naturally with generic classes.

Example:

```java
class Box<T> {

    private final T value;

    Box(T value) {
        this.value = value;
    }
}
```

We can use:

```java
Function<String, Box<String>> factory =
        Box::new;
```

Usage:

```java
Box<String> box =
        factory.apply("Java");
```

The target type helps Java determine the appropriate generic type.

---

# 11. Constructor Reference with Collections

Constructor references are commonly useful when creating objects from input data.

Example:

```java
List<String> names =
        List.of("Alice", "Bob", "Charlie");

List<User> users =
        names.stream()
                .map(User::new)
                .toList();
```

Equivalent lambda:

```java
List<User> users =
        names.stream()
                .map(name -> new User(name))
                .toList();
```

This is one of the most practical uses of constructor references.

---

# 12. Constructor Reference with Streams

Consider:

```java
List<String> names =
        List.of("Alice", "Bob", "Charlie");

List<User> users =
        names.stream()
                .map(User::new)
                .toList();
```

The `map()` operation expects a:

```text
Function<String, User>
```

Conceptually:

```text
String
   ↓
User::new
   ↓
User
```

Therefore:

```java
.map(User::new)
```

is valid.

---

# 13. Constructor Reference with `Optional`

Constructor references can also be used with APIs that accept functional interfaces.

For example:

```java
Optional<String> value =
        Optional.of("Java");

User user =
        value.map(User::new)
                .orElseGet(User::new);
```

Here:

```text
map()
    → Function<String, User>

orElseGet()
    → Supplier<User>
```

The constructors must match the expected functional-interface signatures.

---

# 14. Constructor Reference with `CompletableFuture`

A constructor reference can also be used with asynchronous APIs.

Example:

```java
CompletableFuture<User> future =
        CompletableFuture
                .supplyAsync(User::new);
```

Here:

```text
supplyAsync()
    ↓
Supplier<User>
    ↓
User::new
```

The constructor is invoked asynchronously when the supplier executes.

---

# 15. Constructor Overloading

Consider:

```java
class User {

    User() {
    }

    User(String name) {
    }

    User(String name, int age) {
    }
}
```

Different target types select different constructors.

### No arguments

```java
Supplier<User> factory =
        User::new;
```

Selects:

```java
User()
```

---

### One argument

```java
Function<String, User> factory =
        User::new;
```

Selects:

```java
User(String)
```

---

### Two arguments

```java
BiFunction<String, Integer, User> factory =
        User::new;
```

Selects:

```java
User(String, int)
```

The target functional interface provides the context required to resolve the constructor.

---

# 16. Target Typing

Constructor references rely heavily on **target typing**.

Consider:

```java
User::new
```

By itself, Java does not know which constructor you intend.

But:

```java
Supplier<User> factory =
        User::new;
```

provides:

```text
() → User
```

Therefore Java searches for:

```java
User()
```

Similarly:

```java
Function<String, User> factory =
        User::new;
```

provides:

```text
String → User
```

Therefore Java searches for:

```java
User(String)
```

---

# 17. Constructor Reference vs Lambda

| Constructor Reference | Lambda                               |
| --------------------- | ------------------------------------ |
| `User::new`           | `() -> new User()`                   |
| `User::new`           | `name -> new User(name)`             |
| `User::new`           | `(name, age) -> new User(name, age)` |

Constructor references are generally preferable when the lambda only performs object construction.

---

# 18. When Constructor References Improve Readability

Good:

```java
List<User> users =
        names.stream()
                .map(User::new)
                .toList();
```

This clearly communicates:

```text
name → User
```

Instead of:

```java
.map(name -> new User(name))
```

Both are valid.

The constructor reference is simply more concise when no additional logic is required.

---

# 19. When a Lambda Is Better

Constructor references are not always the best choice.

Consider:

```java
.map(name -> new User(normalizeName(name)))
```

A constructor reference cannot express the transformation:

```text
name
 ↓
normalize
 ↓
constructor
```

A lambda is clearer:

```java
.map(name -> new User(normalizeName(name)))
```

Another example:

```java
.map(name -> {
    String normalized = normalizeName(name);

    validateName(normalized);

    return new User(normalized);
})
```

A constructor reference cannot replace this logic.

### Rule

> Use a constructor reference when construction itself is the complete operation. Use a lambda when additional logic is required.

---

# 20. Constructor Reference with Arrays

Java also supports constructor references for arrays.

Example:

```java
IntFunction<String[]> arrayFactory =
        String[]::new;
```

Usage:

```java
String[] names =
        arrayFactory.apply(5);
```

This is equivalent to:

```java
IntFunction<String[]> arrayFactory =
        size -> new String[size];
```

The constructor-reference syntax is:

```java
String[]::new
```

The array size is supplied when the functional interface is invoked.

---

# 21. Array Constructor References

For an array constructor reference:

```java
String[]::new
```

the target functional interface might be:

```java
IntFunction<String[]>
```

because:

```text
int → String[]
```

Example:

```java
IntFunction<int[]> arrayFactory =
        int[]::new;

int[] numbers =
        arrayFactory.apply(10);
```

This creates an array of length `10`.

---

# 22. Constructor Reference vs Factory Method

Constructor reference:

```java
User::new
```

directly refers to a constructor.

Factory method:

```java
User::create
```

refers to a static or instance method that creates an object.

Example:

```java
Function<String, User> factory =
        User::create;
```

The difference is:

```text
Constructor reference
    ↓
constructor

Method reference
    ↓
existing method
```

A factory method can contain additional creation logic:

```java
static User create(String name) {
    String normalized = normalize(name);
    validate(normalized);

    return new User(normalized);
}
```

In such cases, a factory method may be more appropriate than directly exposing the constructor.

---

# 23. Constructor References and Encapsulation

A constructor reference does not bypass Java access control.

If a constructor is inaccessible:

```java
class User {

    private User() {
    }
}
```

you cannot simply do:

```java
Supplier<User> factory =
        User::new;
```

from an unrelated context where the constructor is not accessible.

The same access rules that apply to normal constructor invocation apply to constructor references.

---

# 24. Constructor References and Exceptions

Suppose a constructor throws a checked exception:

```java
class User {

    User(String name) throws IOException {
    }
}
```

A standard:

```java
Function<String, User>
```

does not allow its abstract method to declare checked exceptions.

Therefore this may not compile:

```java
Function<String, User> factory =
        User::new;
```

because the constructor can throw `IOException`.

A custom functional interface can model the checked exception:

```java
@FunctionalInterface
interface UserFactory {
    User create(String name) throws IOException;
}
```

Then:

```java
UserFactory factory =
        User::new;
```

This is an important real-world consideration when designing functional APIs.

---

# 25. Constructor Reference and Generic Type Inference

Constructor references can participate in generic type inference.

Example:

```java
class Box<T> {

    Box(T value) {
    }
}
```

With:

```java
Function<String, Box<String>> factory =
        Box::new;
```

the target type helps determine:

```text
T = String
```

The compiler uses the surrounding context to infer the generic constructor invocation.

---

# 26. Constructor References and Dependency Injection

Constructor references can be useful for simple dependency-creation strategies.

For example:

```java
@FunctionalInterface
interface ServiceFactory<T> {
    T create();
}
```

Then:

```java
ServiceFactory<UserService> factory =
        UserService::new;
```

This allows object creation behavior to be passed as a dependency.

However, in a real dependency-injection framework, constructor references are usually only one small part of the overall object lifecycle and dependency-management system.

---

# 27. Constructor References as Strategy

Constructor references can represent an object-creation strategy.

Example:

```java
Function<String, Payment> paymentFactory =
        Payment::new;
```

A method can accept that strategy:

```java
static Payment createPayment(
        String id,
        Function<String, Payment> factory) {

    return factory.apply(id);
}
```

Usage:

```java
Payment payment =
        createPayment("PAY-123", Payment::new);
```

This is a simple form of dependency injection and strategy passing.

---

# 28. Common Mistakes

## Mistake 1: Thinking `User::new` creates an object immediately

It does not.

```java
Supplier<User> factory =
        User::new;
```

The object is created when:

```java
factory.get();
```

executes.

---

## Mistake 2: Forgetting the target type

This:

```java
User::new
```

may be ambiguous if multiple constructors exist and there is no sufficient target context.

The target type helps resolve the constructor.

---

## Mistake 3: Using the wrong functional interface

If the constructor is:

```java
User(String name)
```

this is appropriate:

```java
Function<String, User> factory =
        User::new;
```

But:

```java
Supplier<User> factory =
        User::new;
```

would require a no-argument constructor.

---

## Mistake 4: Trying to replace complex construction logic

This:

```java
name -> new User(normalize(name))
```

should remain a lambda unless the normalization logic belongs in a factory method.

---

## Mistake 5: Ignoring checked exceptions

A constructor that throws checked exceptions may not fit standard functional interfaces such as `Function` or `Supplier`.

---

# 29. Best Practices

### 1. Use constructor references for direct construction

Prefer:

```java
.map(User::new)
```

over:

```java
.map(name -> new User(name))
```

when they are behaviorally equivalent and the method reference is clear.

---

### 2. Let the target type communicate constructor parameters

For example:

```java
Function<String, User> factory =
        User::new;
```

is self-documenting.

---

### 3. Use a lambda when additional logic exists

Prefer:

```java
.map(name -> new User(normalize(name)))
```

when transformation is required.

---

### 4. Use a factory method when construction is complex

Instead of exposing complicated creation logic through lambdas, consider:

```java
User::create
```

where `create()` owns validation and initialization logic.

---

### 5. Don't force constructor references

The goal is readable code, not minimum characters.

---

# 30. Performance Considerations

Constructor references should not automatically be considered faster than equivalent lambdas.

These:

```java
User::new
```

and:

```java
() -> new User()
```

primarily represent the same object-creation behavior.

Performance depends more on:

* Number of objects created
* Object size
* Allocation rate
* Garbage collection
* Escape analysis
* Surrounding Stream pipeline
* Boxing
* Concurrency
* Overall application architecture

For performance-sensitive code, measure rather than assuming.

---

# 31. Thread-Safety Considerations

A constructor reference does not automatically make the created object thread-safe.

For example:

```java
Supplier<User> factory =
        User::new;
```

Each invocation may create a separate object:

```java
User a = factory.get();
User b = factory.get();
```

But whether `User` itself is thread-safe depends on the implementation.

Important distinction:

```text
Constructor reference
    ↓
Object creation mechanism

Thread safety
    ↓
Depends on created object's state and usage
```

---

# 32. Real-World Usage

### Stream mapping

```java
List<User> users =
        names.stream()
                .map(User::new)
                .toList();
```

### Object factory

```java
Supplier<User> factory =
        User::new;
```

### Parameterized factory

```java
Function<String, User> factory =
        User::new;
```

### Async creation

```java
CompletableFuture<User> future =
        CompletableFuture.supplyAsync(User::new);
```

### Custom factory strategy

```java
UserFactory factory =
        User::new;
```

### Array creation

```java
IntFunction<String[]> factory =
        String[]::new;
```

---

# 33. Interview Questions

## SDE-1

### Q1. What is a constructor reference?

A constructor reference is a special method-reference syntax used to refer to a constructor without immediately invoking it.

Example:

```java
Supplier<User> factory =
        User::new;
```

---

### Q2. What syntax is used for constructor references?

```java
ClassName::new
```

---

### Q3. Is `User::new` the same as `new User()`?

No.

`User::new` is a reference to the construction operation.

`new User()` immediately creates an object.

---

### Q4. What functional interface can represent a no-argument constructor?

```java
Supplier<T>
```

Example:

```java
Supplier<User> factory =
        User::new;
```

---

### Q5. What functional interface can represent a one-argument constructor?

It depends on the parameter and return types.

For example:

```java
Function<String, User>
```

for:

```java
User(String name)
```

---

### Q6. Can constructor references be used with Streams?

Yes.

```java
names.stream()
        .map(User::new)
        .toList();
```

---

## SDE-2

### Q1. How does Java determine which overloaded constructor `User::new` refers to?

The target functional-interface type provides the expected parameter and return types.

For example:

```java
Function<String, User> factory =
        User::new;
```

selects a compatible constructor accepting a `String`.

---

### Q2. What is the difference between:

```java
Supplier<User>
```

and:

```java
Function<String, User>
```

when used with constructor references?

`Supplier<User>` represents:

```text
() → User
```

so it requires a no-argument constructor.

`Function<String, User>` represents:

```text
String → User
```

so it requires a compatible one-argument constructor.

---

### Q3. Can constructor references be used with generic classes?

Yes.

```java
Function<String, Box<String>> factory =
        Box::new;
```

Target typing helps determine the generic type.

---

### Q4. Can a constructor reference handle checked exceptions?

Only if the target functional interface's abstract method allows those checked exceptions.

A standard `Function` does not declare checked exceptions, so a constructor that throws a checked exception may require a custom functional interface.

---

### Q5. When is a lambda preferable to a constructor reference?

When construction requires additional logic.

```java
name -> new User(normalize(name))
```

is clearer than trying to force `User::new`.

---

### Q6. Are constructor references faster than constructor calls?

No.

A constructor reference represents deferred behavior. The actual constructor executes when the functional interface method is invoked.

---

## SDE-3

### Q1. Explain how target typing resolves overloaded constructors.

Suppose:

```java
class User {
    User() {}
    User(String name) {}
    User(String name, int age) {}
}
```

Then:

```java
Supplier<User> f =
        User::new;
```

provides:

```text
() → User
```

so the no-argument constructor is selected.

While:

```java
Function<String, User> f =
        User::new;
```

provides:

```text
String → User
```

and therefore selects the compatible `User(String)` constructor.

The constructor reference itself does not encode the complete functional-interface signature; the surrounding target type supplies that context.

---

### Q2. How would you use constructor references in a strategy-based design?

Define a factory abstraction:

```java
@FunctionalInterface
interface EntityFactory<T> {
    T create(String id);
}
```

Then:

```java
EntityFactory<User> factory =
        User::new;
```

The factory can be passed into another component:

```java
static <T> T createEntity(
        String id,
        EntityFactory<T> factory) {

    return factory.create(id);
}
```

This allows construction behavior to be injected without creating a separate factory class for every simple case.

---

### Q3. When would you prefer a factory method over a constructor reference?

Prefer a factory method when construction requires:

* Validation
* Normalization
* Multiple creation paths
* Caching
* Object reuse
* Conditional construction
* Complex initialization
* Domain-specific naming

For example:

```java
User::create
```

can express domain intent better than:

```java
User::new
```

when `create()` encapsulates meaningful creation rules.

---

### Q4. Does a constructor reference guarantee a new object every time?

It represents constructor invocation, so each invocation of the functional-interface method invokes the referenced constructor.

For example:

```java
Supplier<User> factory =
        User::new;

User a = factory.get();
User b = factory.get();
```

Normally:

```text
a != b
```

because each `get()` invokes the constructor and creates a new instance, subject to the normal semantics of the referenced constructor.

---

### Q5. How can constructor references be useful in generic APIs?

A generic API can accept an object-creation strategy:

```java
static <T> T create(Supplier<T> factory) {
    return factory.get();
}
```

Then:

```java
User user =
        create(User::new);
```

This allows generic code to work with different object types without knowing their concrete constructors.

---

### Q6. What are the trade-offs of using constructor references heavily?

Advantages:

* Concise
* Composable
* Easy to pass construction behavior
* Integrates naturally with Streams and functional APIs
* Reduces boilerplate

Trade-offs:

* Overloaded constructors can make APIs ambiguous
* Complex construction becomes less readable
* Checked exceptions don't fit standard functional interfaces naturally
* Constructor semantics may be less expressive than domain-specific factories
* Excessive abstraction can make simple object creation harder to trace

---

# 34. Quick Revision

```text
Constructor Reference
        ↓
ClassName::new
```

### No-argument constructor

```java
Supplier<User> factory =
        User::new;
```

Equivalent:

```java
() -> new User()
```

### One-argument constructor

```java
Function<String, User> factory =
        User::new;
```

Equivalent:

```java
name -> new User(name)
```

### Two-argument constructor

```java
BiFunction<String, Integer, User> factory =
        User::new;
```

Equivalent:

```java
(name, age) -> new User(name, age)
```

### Array constructor

```java
IntFunction<String[]> factory =
        String[]::new;
```

Equivalent:

```java
size -> new String[size]
```

---

# 35. One-Minute Interview Cheat Sheet

Remember:

```text
ClassName::new
       ↓
Constructor reference
```

Target type determines the constructor:

```text
Supplier<T>
    ↓
()

Function<A,T>
    ↓
(A)

BiFunction<A,B,T>
    ↓
(A,B)
```

Most important distinction:

```text
User::new
    → reference

factory.get()
    → constructor invocation
```

Constructor reference vs lambda:

```text
User::new
    ≈
() -> new User()
```

Use constructor references for **direct construction**.

Use lambdas or factory methods when **additional creation logic** is required.

---

# 36. Key Takeaways

1. Constructor references use `ClassName::new`.
2. They are a special form of method reference.
3. A constructor reference does not immediately create an object.
4. The constructor executes when the functional interface method is invoked.
5. `Supplier<T>` naturally represents a no-argument constructor.
6. `Function<A,T>` can represent a one-argument constructor.
7. `BiFunction<A,B,T>` can represent a two-argument constructor.
8. Target typing helps Java select the appropriate overloaded constructor.
9. Constructor references work naturally with Streams.
10. Constructor references can represent object-creation strategies.
11. Array creation also supports constructor-reference syntax.
12. Access-control rules still apply to constructor references.
13. Checked exceptions may require custom functional interfaces.
14. Constructor references are not inherently faster than equivalent lambdas.
15. Use a lambda when construction requires additional logic.
16. Use a factory method when object creation has meaningful domain or lifecycle rules.

---

## 37. Related Topics

* [11 - Lambda Expressions](./11-Lambda-Expressions.md)
* [12 - Functional Interfaces](./12-Functional-Interfaces.md)
* [13 - Built-in Functional Interfaces](./13-Built-in-Functional-Interfaces.md)
* [14 - Method References](./14-Method-References.md)
* [16 - Closures and Variable Capture](./16-Closures-and-Variable-Capture.md)
* [17 - Stream API Fundamentals](./17-Stream-API-Fundamentals.md)
* [20 - Map, Filter, Reduce](./20-Map-Filter-Reduce.md)
* [39 - Functional Programming with Concurrency](./39-Functional-Programming-with-Concurrency.md)

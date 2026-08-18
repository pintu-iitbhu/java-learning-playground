# F-Bounded Polymorphism

## 1. Overview

**F-Bounded Polymorphism** is an advanced generic type-system pattern where a type parameter is bounded by a generic type that takes the same type parameter.

The common form is:

```java
<T extends Base<T>>
```

For example:

```java
abstract class Builder<T extends Builder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T reset() {
        return self();
    }
}
```

The key relationship is:

```text
T
 ↓
Base<T>
 ↓
T appears inside its own bound
```

F-Bounded Polymorphism is used to express **self-referential type relationships**.

It is particularly useful for:

* Fluent APIs
* Builder patterns
* Generic frameworks
* Type-safe method chaining
* Recursive generic hierarchies
* Extensible APIs
* SDE-2/SDE-3 interview questions

---

## 2. Why Do We Need F-Bounded Polymorphism?

Consider a simple builder hierarchy:

```java
class Builder {

    public Builder setName(String name) {
        return this;
    }
}
```

Now suppose we extend it:

```java
class UserBuilder extends Builder {

    public UserBuilder setAge(int age) {
        return this;
    }
}
```

Consider:

```java
UserBuilder builder = new UserBuilder();

builder
    .setName("Pintu")
    .setAge(30);
```

This does **not** compile.

Why?

Because:

```java
setName()
```

returns:

```java
Builder
```

not:

```java
UserBuilder
```

So after:

```java
builder.setName("Pintu")
```

the static type becomes:

```text
Builder
```

and `Builder` does not have:

```java
setAge()
```

We need a way for the base class to say:

> "Return the concrete subtype that is extending me."

F-Bounded Polymorphism provides a way to express that relationship.

---

## 3. Basic Syntax

The common syntax is:

```java
<T extends Base<T>>
```

Example:

```java
class Builder<T extends Builder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T reset() {
        return self();
    }
}
```

Here:

```text
T
 ↓
extends Builder<T>
```

The type parameter `T` is constrained to be a subtype of:

```java
Builder<T>
```

---

## 4. Basic Example

Consider:

```java
abstract class Builder<T extends Builder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T reset() {
        return self();
    }
}
```

Now create a concrete builder:

```java
class UserBuilder extends Builder<UserBuilder> {

    public UserBuilder setName(String name) {
        return this;
    }

    public UserBuilder setAge(int age) {
        return this;
    }
}
```

Usage:

```java
UserBuilder builder = new UserBuilder();

builder
        .setName("Pintu")
        .setAge(30)
        .reset()
        .setName("Rahul");
```

The important relationship is:

```text
UserBuilder
      ↓
Builder<UserBuilder>
      ↓
T = UserBuilder
```

Therefore methods returning `T` return:

```text
UserBuilder
```

rather than:

```text
Builder
```

---

## 5. How It Works

Consider:

```java
class Builder<T extends Builder<T>>
```

There are two pieces:

### Type parameter

```java
T
```

### Recursive bound

```java
T extends Builder<T>
```

This means:

> `T` must be a subtype of `Builder<T>`.

When we write:

```java
class UserBuilder extends Builder<UserBuilder>
```

we substitute:

```text
T = UserBuilder
```

into:

```java
T extends Builder<T>
```

giving:

```text
UserBuilder extends Builder<UserBuilder>
```

The recursive relationship is now concrete.

---

## 6. The Type Substitution Mental Model

Start with:

```java
<T extends Builder<T>>
```

Suppose:

```java
class UserBuilder extends Builder<UserBuilder>
```

Substitute:

```text
T = UserBuilder
```

Then:

```text
T extends Builder<T>
```

becomes:

```text
UserBuilder extends Builder<UserBuilder>
```

Therefore:

```java
public T reset()
```

becomes conceptually:

```java
public UserBuilder reset()
```

This is the key mechanism behind the pattern.

---

## 7. Why Normal Inheritance Is Not Enough

Without F-Bounded Polymorphism:

```java
class Builder {

    public Builder reset() {
        return this;
    }
}

class UserBuilder extends Builder {

    public UserBuilder setName(String name) {
        return this;
    }
}
```

Consider:

```java
UserBuilder builder = new UserBuilder();

builder
    .reset()
    .setName("Pintu");
```

The result of:

```java
reset()
```

has static type:

```text
Builder
```

Therefore:

```java
.setName()
```

is unavailable.

With F-Bounded Polymorphism:

```java
class Builder<T extends Builder<T>> {

    public T reset() {
        return self();
    }
}
```

the return type becomes the concrete subtype.

---

## 8. Self-Type Concept

F-Bounded Polymorphism is often described as providing a form of **self type**.

Consider:

```java
class Builder<T extends Builder<T>>
```

The generic parameter represents:

```text
"This concrete subtype"
```

For:

```java
class UserBuilder extends Builder<UserBuilder>
```

we have:

```text
T = UserBuilder
```

Therefore:

```java
T reset()
```

effectively means:

```java
UserBuilder reset()
```

The generic parameter acts as a representation of the concrete self type.

---

## 9. A More Complete Builder Example

```java
abstract class QueryBuilder<T extends QueryBuilder<T>> {

    protected String table;
    protected String condition;

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T from(String table) {
        this.table = table;
        return self();
    }

    public T where(String condition) {
        this.condition = condition;
        return self();
    }

    public String build() {
        return "SELECT * FROM "
                + table
                + " WHERE "
                + condition;
    }
}
```

Concrete implementation:

```java
class UserQueryBuilder extends QueryBuilder<UserQueryBuilder> {

    public UserQueryBuilder orderBy(String field) {
        // implementation
        return this;
    }
}
```

Usage:

```java
String query = new UserQueryBuilder()
        .from("users")
        .where("age > 18")
        .orderBy("name")
        .build();
```

Every method returns:

```text
UserQueryBuilder
```

which preserves fluent chaining.

---

## 10. F-Bounded Polymorphism with Multiple Levels

Consider:

```java
abstract class BaseBuilder<T extends BaseBuilder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T commonMethod() {
        return self();
    }
}
```

Then:

```java
class UserBuilder extends BaseBuilder<UserBuilder> {

    public UserBuilder userMethod() {
        return this;
    }
}
```

Now:

```java
new UserBuilder()
        .commonMethod()
        .userMethod();
```

works because:

```text
commonMethod()
      ↓
T
      ↓
UserBuilder
      ↓
userMethod()
```

---

## 11. F-Bounded Polymorphism vs Ordinary Generics

Compare:

```java
class Box<T> {
    T value;
}
```

with:

```java
class Builder<T extends Builder<T>> {
}
```

### Ordinary generic

```text
Box<T>
```

means:

> Box can work with some type `T`.

### F-Bounded generic

```text
Builder<T extends Builder<T>>
```

means:

> `T` is constrained to be a subtype of this generic hierarchy using `T` itself.

The second expresses a relationship between the generic type and its inheritance hierarchy.

---

## 12. F-Bounded Polymorphism vs Recursive Type Bounds

These concepts are closely related.

### Recursive type bound

```java
<T extends Comparable<T>>
```

The type parameter appears inside its own bound.

### F-Bounded polymorphism

```java
<T extends Base<T>>
```

The same recursive structure is used to constrain an inheritance relationship.

Therefore:

```text
Recursive type bounds
        ↓
<T extends Something<T>>

F-Bounded polymorphism
        ↓
<T extends Base<T>>
```

F-Bounded Polymorphism is generally discussed as a specific and more advanced application of recursive generic bounds.

---

## 13. F-Bounded Polymorphism with Interfaces

It does not require a class.

Consider:

```java
interface Fluent<T extends Fluent<T>> {

    @SuppressWarnings("unchecked")
    default T self() {
        return (T) this;
    }

    default T reset() {
        return self();
    }
}
```

Implementation:

```java
class UserBuilder implements Fluent<UserBuilder> {

    public UserBuilder name(String name) {
        return this;
    }
}
```

Now:

```java
new UserBuilder()
        .name("Pintu")
        .reset()
        .name("Rahul");
```

The same self-type relationship works through an interface.

---

## 14. F-Bounded Polymorphism with Multiple Bounds

The pattern can be combined with other bounds.

For example:

```java
<T extends Base<T> & Serializable>
```

This means:

```text
T must:
    1. Be a subtype of Base<T>
    2. Implement Serializable
```

Example:

```java
abstract class EntityBuilder<T extends EntityBuilder<T>
        & java.io.Serializable> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }
}
```

This combines:

```text
F-Bounded Polymorphism
+
Multiple Bounds
```

---

## 15. F-Bounded Polymorphism and Fluent APIs

Fluent APIs are one of the most practical uses.

A fluent API typically wants:

```java
builder
    .methodA()
    .methodB()
    .methodC();
```

For inheritance hierarchies, the base class needs to preserve the concrete subtype.

F-Bounded Polymorphism provides that relationship.

Example:

```java
abstract class BaseBuilder<T extends BaseBuilder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T enabled(boolean enabled) {
        return self();
    }
}
```

Then:

```java
class UserBuilder extends BaseBuilder<UserBuilder> {

    public UserBuilder name(String name) {
        return this;
    }
}
```

Usage:

```java
new UserBuilder()
        .enabled(true)
        .name("Pintu");
```

---

## 16. F-Bounded Polymorphism in Framework Design

Consider a framework with different specialized builders:

```text
BaseBuilder
    │
    ├── UserBuilder
    │
    ├── OrderBuilder
    │
    └── PaymentBuilder
```

Each subclass may have its own methods.

Without a self-type pattern, methods inherited from `BaseBuilder` may return the base type.

With:

```java
<T extends BaseBuilder<T>>
```

the base class can return the concrete subtype.

This makes the API easier to extend without losing type safety.

---

## 17. A Production-Style Example

Imagine a request builder:

```java
abstract class RequestBuilder<T extends RequestBuilder<T>> {

    protected String url;
    protected String authorization;

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T url(String url) {
        this.url = url;
        return self();
    }

    public T authorization(String token) {
        this.authorization = token;
        return self();
    }
}
```

A specialized builder:

```java
class HttpRequestBuilder
        extends RequestBuilder<HttpRequestBuilder> {

    private String method;

    public HttpRequestBuilder method(String method) {
        this.method = method;
        return this;
    }

    public String build() {
        return method + " " + url;
    }
}
```

Usage:

```java
String request = new HttpRequestBuilder()
        .url("/users")
        .authorization("token")
        .method("GET")
        .build();
```

The inherited methods continue returning:

```text
HttpRequestBuilder
```

instead of:

```text
RequestBuilder
```

---

## 18. F-Bounded Polymorphism and Method Return Types

This is the most important practical benefit.

Without F-Bounded Polymorphism:

```java
class Base {
    public Base common() {
        return this;
    }
}
```

Subclass:

```java
class Child extends Base {

    public Child specific() {
        return this;
    }
}
```

Then:

```java
Child child = new Child();

child
    .common()
    .specific(); // ❌
```

because:

```text
common() → Base
```

With F-Bounded Polymorphism:

```java
abstract class Base<T extends Base<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T common() {
        return self();
    }
}
```

Subclass:

```java
class Child extends Base<Child> {

    public Child specific() {
        return this;
    }
}
```

Now:

```java
new Child()
        .common()
        .specific();
```

works because:

```text
common() → Child
```

---

## 19. The `self()` Method

A common implementation is:

```java
@SuppressWarnings("unchecked")
protected T self() {
    return (T) this;
}
```

Why is the cast needed?

At the base-class level, `this` has a type related to:

```text
Base<T>
```

but the method promises:

```text
T
```

The pattern relies on the subclass contract:

```java
class Child extends Base<Child>
```

which establishes:

```text
T = Child
```

Therefore the cast is used to expose the concrete self type.

### Important

The cast is not automatically safe for every possible misuse of the base class.

The design relies on the generic inheritance contract being respected.

This is one reason F-Bounded designs should be used deliberately.

---

## 20. Potential Unsafe Usage

Consider:

```java
class Base<T extends Base<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }
}
```

A malicious or incorrect hierarchy could potentially violate the intended relationship.

For example, poorly designed APIs can create confusing type relationships.

Therefore:

> F-Bounded Polymorphism is powerful, but it should be used when the self-type relationship provides real API value.

It is not something that should be added merely because Generics can express it.

---

## 21. F-Bounded Polymorphism and Type Safety

F-Bounded Polymorphism moves the relationship into the type system.

Instead of:

```java
Base base = ...
```

and relying on casts later:

```java
(Child) base
```

we can encode the relationship:

```java
Base<Child>
```

This lets the compiler preserve the concrete type through generic method return types.

The goal is:

```text
runtime casting
       ↓
compile-time type relationship
```

---

## 22. F-Bounded Polymorphism vs Covariant Return Types

Java already supports covariant return types.

Example:

```java
class Base {
    Base copy() {
        return new Base();
    }
}

class Child extends Base {
    @Override
    Child copy() {
        return new Child();
    }
}
```

So why use F-Bounded Polymorphism?

Because covariant return types require each subclass to override methods.

With F-Bounded Polymorphism, a base generic API can preserve the subtype across inherited methods.

Example:

```java
abstract class Builder<T extends Builder<T>> {

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    public T reset() {
        return self();
    }
}
```

Every subclass automatically gets the appropriately parameterized return type.

---

## 23. F-Bounded Polymorphism vs `this`

Java does not have a general-purpose explicit `Self` type like some languages.

F-Bounded Polymorphism can approximate this behavior:

```java
<T extends Base<T>>
```

The type parameter represents:

```text
the concrete subtype
```

This is why it is often described as a **self-type pattern**.

---

## 24. Common Mistakes

### Mistake 1: Thinking it is ordinary recursion

```java
<T extends Base<T>>
```

is not recursive execution.

It is a recursive relationship in the type system.

---

### Mistake 2: Thinking `T` can be any type

The bound:

```java
<T extends Base<T>>
```

restricts `T`.

It must satisfy:

```text
T <: Base<T>
```

---

### Mistake 3: Forgetting the concrete type argument

This:

```java
class UserBuilder extends BaseBuilder
```

does not establish the intended self-type relationship.

The usual pattern is:

```java
class UserBuilder extends BaseBuilder<UserBuilder>
```

---

### Mistake 4: Assuming `self()` is automatically safe

This:

```java
(T) this
```

is a cast.

The pattern depends on the subclass honoring the generic contract.

---

### Mistake 5: Using F-Bounded Polymorphism everywhere

Not every inheritance hierarchy needs:

```java
<T extends Base<T>>
```

Use it when preserving the concrete subtype in generic APIs provides meaningful value.

---

## 25. Interview Questions

### SDE-1

#### Q1. What is F-Bounded Polymorphism?

It is a generic pattern where a type parameter is bounded by a generic type that uses that same type parameter.

Example:

```java
<T extends Base<T>>
```

---

#### Q2. Give a common example.

```java
<T extends Comparable<T>>
```

is a recursive generic bound and a common example of the same family of self-referential typing patterns.

---

#### Q3. Why is it useful?

It can preserve the concrete subtype in inherited generic methods, especially in fluent APIs and builders.

---

### SDE-2

#### Q4. Explain:

```java
class Builder<T extends Builder<T>>
```

`T` represents the concrete builder subtype.

A subclass can declare:

```java
class UserBuilder extends Builder<UserBuilder>
```

which establishes:

```text
T = UserBuilder
```

---

#### Q5. Why does this help fluent APIs?

Because methods returning `T` return the concrete subtype rather than the base class.

This allows subclass-specific methods to continue in the method chain.

---

#### Q6. What does this mean?

```java
<T extends Base<T>>
```

Conceptually:

```text
T must be a subtype of Base<T>
```

This creates a self-referential relationship between `T` and `Base<T>`.

---

#### Q7. Why is `self()` commonly used?

Because:

```java
return (T) this;
```

allows the base class to return the concrete subtype represented by `T`.

---

#### Q8. What is the relationship between recursive bounds and F-Bounded Polymorphism?

F-Bounded Polymorphism is a specific application of recursive generic bounds used to model relationships between a type and its generic base/interface.

---

### SDE-3

#### Q9. Explain F-Bounded Polymorphism mathematically.

For:

```java
<T extends Base<T>>
```

the constraint can be viewed as:

```text
T <: Base<T>
```

The type `T` is constrained to be a subtype of `Base<T>`.

---

#### Q10. Why is this useful in API design?

It allows the API to encode a self-type relationship at compile time.

This can preserve subtype-specific return types across inherited methods without requiring callers to repeatedly cast.

---

#### Q11. What is the potential weakness of the `self()` pattern?

A method such as:

```java
@SuppressWarnings("unchecked")
protected T self() {
    return (T) this;
}
```

uses an unchecked cast.

The design relies on subclasses correctly maintaining the intended relationship:

```java
class Child extends Base<Child>
```

---

#### Q12. How is F-Bounded Polymorphism different from ordinary polymorphism?

Ordinary polymorphism primarily models substitutability through inheritance/interfaces.

F-Bounded Polymorphism additionally constrains a type parameter based on the generic type relationship involving the type parameter itself.

---

#### Q13. How is it different from covariant return types?

Covariant return types require overriding methods to narrow return types.

F-Bounded Polymorphism can let inherited generic methods return the concrete subtype through the type parameter.

---

#### Q14. Where might you encounter F-Bounded designs in real systems?

Common areas include:

* Fluent builders
* Query builders
* HTTP request builders
* DSLs
* Framework base classes
* Type-safe APIs
* Recursive generic hierarchies
* Java standard library patterns such as `Enum`

---

## 26. Interview Traps

### Trap 1

What does:

```java
<T extends Base<T>>
```

mean?

Not:

```text
T extends Base
```

only.

It means:

```text
T is constrained to be a subtype of Base<T>
```

---

### Trap 2

Is this valid?

```java
class UserBuilder extends Builder<UserBuilder>
```

**Yes.**

This is the intended pattern.

---

### Trap 3

Does F-Bounded Polymorphism require runtime recursion?

**No.**

It is primarily a compile-time type relationship.

---

### Trap 4

Is this:

```java
<T extends Base<T>>
```

the same as:

```java
<T extends Base>
```

**No.**

The first establishes a relationship between `T` and `Base<T>`.

The second only establishes that `T` is a subtype of the raw `Base` type.

---

### Trap 5

Why doesn't this work without the generic self type?

```java
class Base {
    Base common() {
        return this;
    }
}
```

Because inherited methods return `Base`, so subclass-specific methods are no longer visible after chaining.

---

## 27. Mental Model

The easiest way to remember F-Bounded Polymorphism is:

```text
<T extends Base<T>>
```

means:

```text
"I am defining a type T
 that must be a Base<T>."
```

Then:

```java
class UserBuilder extends Builder<UserBuilder>
```

means:

```text
T = UserBuilder
```

So:

```java
T method()
```

becomes conceptually:

```java
UserBuilder method()
```

The relationship looks like:

```text
                  Base<T>
                    ↑
                    │
                    │ T extends Base<T>
                    │
                    T
                    │
                    │
             UserBuilder
                    │
                    └── T = UserBuilder
```

A simpler mental model:

```text
Base<T>
  ↓
"return T"

Subclass
  ↓
T = subclass

Therefore
  ↓
inherited methods return subclass
```

---

## 28. Key Takeaways

1. F-Bounded Polymorphism is an advanced generic type-system pattern.

2. The common syntax is:

```java
<T extends Base<T>>
```

3. It creates a self-referential relationship between `T` and `Base<T>`.

4. A typical subclass looks like:

```java
class UserBuilder extends Builder<UserBuilder>
```

5. It is particularly useful for fluent APIs and builder hierarchies.

6. It allows inherited methods to preserve the concrete subtype.

7. The common implementation uses:

```java
@SuppressWarnings("unchecked")
protected T self() {
    return (T) this;
}
```

8. The cast must be used carefully because the pattern relies on the subclass maintaining the intended type relationship.

9. F-Bounded Polymorphism is closely related to recursive type bounds.

10. A common mathematical representation is:

```text
T <: Base<T>
```

11. It can be combined with multiple bounds:

```java
<T extends Base<T> & Serializable>
```

12. It is an important SDE-2/SDE-3 topic because it demonstrates deeper understanding of Java's generic type system and type-safe API design.

---

## 29. Related Topics

* [Upper-Bounded Type Parameters](01-Upper-Bounded-Type-Parameters.md)
* [Lower Bounds](02-Lower-Bounds.md)
* [Multiple Bounds](03-Multiple-Bounds.md)
* [Recursive Type Bounds](04-Recursive-Type-Bounds.md)
* [Generic Classes](../01-Generics-Fundamentals/04-Generic-Classes.md)
* [Generic Methods](../01-Generics-Fundamentals/06-Generic-Methods.md)
* [Type Parameters](../01-Generics-Fundamentals/03-Type-Parameters.md)
* [Generic Interfaces](../01-Generics-Fundamentals/05-Generic-Interfaces.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)
* [Comparable and Comparator](../08-Collections-and-Generics/06-Comparable-and-Comparator.md)

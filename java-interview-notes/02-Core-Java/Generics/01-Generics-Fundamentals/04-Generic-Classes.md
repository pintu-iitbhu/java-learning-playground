# Generic Classes in Java

## 1. Overview

A **generic class** is a class that is parameterized by one or more types.

Instead of defining a class for one specific type, we define the class using a **type parameter** and allow the caller to specify the actual type when creating or using the object.

Basic syntax:

```java
class ClassName<T> {
    // use T inside the class
}
```

Example:

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Usage:

```java
Box<String> stringBox = new Box<>();
Box<Integer> integerBox = new Box<>();
```

The same class can therefore work with different types while maintaining compile-time type safety.

---

# 2. Why Generic Classes?

Without Generics, we might need separate classes for different types.

```java
class StringBox {

    private String value;

    public void set(String value) {
        this.value = value;
    }

    public String get() {
        return value;
    }
}
```

```java
class IntegerBox {

    private Integer value;

    public void set(Integer value) {
        this.value = value;
    }

    public Integer get() {
        return value;
    }
}
```

The implementation is almost identical.

The only difference is the type.

Generics allow us to write:

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Now:

```java
Box<String>
Box<Integer>
Box<User>
Box<Payment>
```

can all reuse the same implementation.

---

# 3. Basic Generic Class Syntax

The syntax is:

```java
class ClassName<T> {
}
```

Example:

```java
class Container<T> {

    private T value;
}
```

Here:

```text
Container
    ↓
Generic class

T
    ↓
Type parameter
```

`T` can be used wherever a type is expected inside the class.

For example:

```java
class Container<T> {

    private T value;

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }
}
```

---

# 4. Creating an Object of a Generic Class

When using a generic class, we provide a type argument.

```java
Box<String> box = new Box<>();
```

Here:

```text
Box<T>
   ↓
Box<String>

T = String
```

Another example:

```java
Box<Integer> box = new Box<>();
```

Now:

```text
T = Integer
```

The same class definition works with both.

---

# 5. Generic Class with String

Example:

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

Usage:

```java
Box<String> box = new Box<>("Java");

String value = box.get();

System.out.println(value);
```

The compiler knows that:

```java
box.get()
```

returns:

```text
String
```

No explicit cast is required.

---

# 6. Generic Class with Integer

The same class can be used with `Integer`.

```java
Box<Integer> box = new Box<>(100);

Integer value = box.get();
```

The class has not changed.

Only the type argument has changed:

```text
Box<String>
    ↓
T = String

Box<Integer>
    ↓
T = Integer
```

---

# 7. Generic Class with Custom Types

Generics are especially useful with application-specific types.

Suppose:

```java
class User {

    private final long id;
    private final String name;

    public User(long id, String name) {
        this.id = id;
        this.name = name;
    }
}
```

We can use:

```java
Box<User> userBox = new Box<>(
        new User(101, "Pintu")
);
```

Now `T` represents `User`.

The same generic class can also be used with:

```java
Box<Order>
Box<Payment>
Box<Transaction>
Box<Employee>
```

This is one of the main practical benefits of Generic Classes.

---

# 8. Generic Fields

A type parameter can be used as a field type.

```java
class Box<T> {

    private T value;
}
```

Here:

```text
T
↓
Field type
```

The actual type depends on the parameterized type.

For:

```java
Box<String>
```

conceptually:

```text
value → String
```

For:

```java
Box<Integer>
```

conceptually:

```text
value → Integer
```

---

# 9. Generic Method Parameters Inside a Generic Class

A class-level type parameter can be used as a method parameter.

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }
}
```

Usage:

```java
Box<String> box = new Box<>();

box.set("Java");
```

The compiler knows:

```text
set(String)
```

for this parameterized type.

For:

```java
Box<Integer>
```

the same method effectively works with:

```text
set(Integer)
```

from the generic type system's perspective.

---

# 10. Generic Return Types Inside a Generic Class

A class-level type parameter can also be used as a return type.

```java
class Box<T> {

    private T value;

    public T get() {
        return value;
    }
}
```

Usage:

```java
Box<String> box = new Box<>("Java");

String value = box.get();
```

The return type is determined by the type argument supplied to the class.

---

# 11. Generic Class with Multiple Type Parameters

A class can have multiple type parameters.

```java
class Pair<K, V> {

    private final K key;
    private final V value;

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }
}
```

Usage:

```java
Pair<String, Integer> pair =
        new Pair<>("Age", 25);
```

Mapping:

```text
K → String
V → Integer
```

Therefore:

```java
pair.getKey();   // String
pair.getValue(); // Integer
```

---

# 12. Different Type Arguments

The type parameters don't have to represent different types.

This is valid:

```java
Pair<String, Integer>
```

But this is also valid:

```java
Pair<String, String>
```

And:

```java
Pair<Integer, Integer>
```

The parameters are independent type positions.

---

# 13. Diamond Operator

Java allows the compiler to infer type arguments on the right-hand side.

Without the diamond operator:

```java
Box<String> box =
        new Box<String>("Java");
```

With the diamond operator:

```java
Box<String> box =
        new Box<>("Java");
```

The compiler infers:

```text
Box<String>
```

from the target type.

The diamond operator is:

```java
<>
```

It was introduced in Java 7.

---

# 14. Explicit Type Arguments vs Diamond Operator

Both are valid:

```java
Box<String> box =
        new Box<String>("Java");
```

and:

```java
Box<String> box =
        new Box<>("Java");
```

The second form is usually preferred because it is shorter and avoids repeating the type.

However, understanding the explicit form is useful for understanding Generic type inference.

---

# 15. Generic Class Without Specifying a Type

Consider:

```java
Box box = new Box();
```

This is a **raw type**.

The Generic type argument has been omitted.

Raw types exist mainly for backward compatibility.

Avoid them in new code.

Prefer:

```java
Box<String> box = new Box<>();
```

instead.

---

# 16. Raw Type and Type Safety

Consider:

```java
Box box = new Box();

box.set("Java");
box.set(100);
```

Because the type information is missing, the compiler cannot enforce the intended type in the same way.

Compare:

```java
Box<String> box = new Box<>();

box.set("Java");

// box.set(100); // Compile-time error
```

Parameterized types therefore provide stronger type safety.

---

# 17. Generic Class and Type Safety

Consider:

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Then:

```java
Box<String> box = new Box<>();

box.set("Java");
```

This is valid.

But:

```java
box.set(100);
```

is rejected at compile time.

This is one of the primary benefits of Generic Classes.

---

# 18. Generic Classes Are Invariant

This is one of the most important concepts in Java Generics.

Suppose:

```java
class Animal {
}
```

and:

```java
class Dog extends Animal {
}
```

We might expect:

```text
Dog IS-A Animal
```

Therefore, some developers incorrectly assume:

```text
Box<Dog> IS-A Box<Animal>
```

But this is **not true**.

```java
Box<Dog> dogs = new Box<>();

// Box<Animal> animals = dogs; // ❌
```

Java Generic types are generally **invariant**.

The reason becomes clearer when we consider type safety.

---

# 19. Why Generic Invariance Exists

Suppose Java allowed:

```java
Box<Dog> dogs = new Box<>();

Box<Animal> animals = dogs;
```

Then:

```java
animals.set(new Cat());
```

would be allowed because `Cat` is an `Animal`.

But the underlying object is actually:

```text
Box<Dog>
```

Now the box contains a `Cat`, violating the original expectation that it contains only `Dog`.

Therefore Java prevents this assignment.

```text
Dog → Animal
```

does not imply:

```text
Box<Dog> → Box<Animal>
```

This topic will be covered more deeply in the variance and wildcard sections.

---

# 20. Generic Class with a Bounded Type Parameter

A Generic Class can restrict its type parameter.

```java
class NumberBox<T extends Number> {

    private T value;

    public NumberBox(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Valid:

```java
NumberBox<Integer> integers =
        new NumberBox<>(100);

NumberBox<Double> doubles =
        new NumberBox<>(10.5);
```

Invalid:

```java
// NumberBox<String> strings =
//         new NumberBox<>("Java"); // ❌
```

The bound:

```java
T extends Number
```

restricts the allowed type arguments.

---

# 21. Using Operations Available Through the Bound

Bounds aren't only about restricting input types.

They also tell the compiler what operations are safe.

Example:

```java
class NumberBox<T extends Number> {

    private T value;

    public NumberBox(T value) {
        this.value = value;
    }

    public double doubleValue() {
        return value.doubleValue();
    }
}
```

Because:

```java
T extends Number
```

the compiler knows that `T` has the methods provided by `Number`.

Therefore:

```java
value.doubleValue()
```

is valid.

Without the bound:

```java
class Box<T> {

    public double value() {
        // value.doubleValue(); // ❌
        return 0;
    }
}
```

The compiler cannot assume that arbitrary `T` has `doubleValue()`.

---

# 22. Generic Class with Interface Bounds

A type parameter can be bounded by an interface.

```java
class SortedBox<T extends Comparable<T>> {

    private final T value;

    public SortedBox(T value) {
        this.value = value;
    }

    public boolean isGreaterThan(T other) {
        return value.compareTo(other) > 0;
    }
}
```

Now `T` must support:

```java
compareTo()
```

because the bound guarantees the `Comparable<T>` contract.

Usage:

```java
SortedBox<Integer> box =
        new SortedBox<>(100);

boolean result = box.isGreaterThan(50);
```

---

# 23. Multiple Bounds in Generic Classes

Java allows multiple bounds.

Example:

```java
class NumericBox<T extends Number & Comparable<T>> {

    private final T value;

    public NumericBox(T value) {
        this.value = value;
    }
}
```

Here:

```text
T must be:
    ↓
a Number
AND
Comparable<T>
```

The class can therefore use members guaranteed by both bounds.

Important syntax rule:

```text
Class bound must come first.

<T extends ClassName & Interface1 & Interface2>
```

For example:

```java
<T extends Number & Comparable<T>>
```

is valid.

But:

```java
<T extends Comparable<T> & Number>
```

is invalid because the class bound must appear first.

---

# 24. Generic Class and Inheritance

A generic class can extend a normal class.

```java
class Animal {
}

class AnimalBox<T> extends Object {
}
```

It can also extend another generic class.

```java
class Box<T> {
}

class StringBox extends Box<String> {
}
```

Here:

```text
StringBox
    ↓
Box<String>
```

`StringBox` fixes the type parameter to `String`.

---

# 25. Generic Class Extending a Generic Class

A subclass can preserve the type parameter.

```java
class Box<T> {

    protected T value;

    public T getValue() {
        return value;
    }
}

class SpecialBox<T> extends Box<T> {
}
```

Here both classes use the same type parameter conceptually:

```text
SpecialBox<T>
     ↓
Box<T>
```

Usage:

```java
SpecialBox<String> box =
        new SpecialBox<>();
```

Then:

```text
T → String
```

throughout the inheritance relationship.

---

# 26. Generic Class Fixing the Parent Type

A subclass can also fix the parent type.

```java
class Box<T> {
}

class StringBox extends Box<String> {
}
```

Now:

```text
StringBox
    ↓
Box<String>
```

`StringBox` is no longer generic.

It has chosen:

```text
T = String
```

This is useful when creating domain-specific abstractions.

---

# 27. Generic Subclass with Additional Type Parameters

A subclass can add additional type parameters.

```java
class Box<T> {
}

class PairBox<T, U> extends Box<T> {
}
```

Here:

```text
PairBox<T, U>
       ↓
   Box<T>
```

`T` is used by the parent and `U` belongs only to the subclass.

For example:

```java
PairBox<String, Integer> box;
```

means:

```text
PairBox:
    T → String
    U → Integer

Parent Box:
    T → String
```

---

# 28. Generic Class and Static Members

A class-level type parameter belongs to an **instance parameterization**, not to the class as a single runtime-wide type.

Therefore, a static field cannot use the class's type parameter.

This is invalid:

```java
class Box<T> {

    // static T value; // ❌
}
```

Why?

Because:

```java
Box<String>
```

and:

```java
Box<Integer>
```

could require different meanings for `T`, while static members belong to the class rather than an individual parameterized instance.

However, a static method can declare its **own** type parameter:

```java
class Utility {

    public static <T> T identity(T value) {
        return value;
    }
}
```

The method's `T` belongs to the method, not the class.

---

# 29. Generic Class and Static Methods

Consider:

```java
class Box<T> {

    public static <U> U identity(U value) {
        return value;
    }
}
```

This is valid.

The `U` belongs to the static method.

Usage:

```java
String value = Box.identity("Java");

Integer number = Box.identity(100);
```

The class's `T` is not involved.

This distinction is important:

```text
T → class-level type parameter
U → method-level type parameter
```

---

# 30. Generic Class and `instanceof`

Due to type erasure, you cannot generally use a parameterized type with `instanceof`.

This is invalid:

```java
if (obj instanceof Box<String>) {
    // ❌
}
```

You can test the raw/generic class:

```java
if (obj instanceof Box<?>) {
    // ✅
}
```

The wildcard form means:

> `obj` is a `Box` of some unknown type.

This restriction becomes much clearer when studying type erasure.

---

# 31. Generic Class and Arrays

Creating arrays of parameterized types has restrictions.

This is problematic:

```java
// Box<String>[] boxes = new Box<String>[10]; // ❌
```

Java does not allow direct creation of arrays of parameterized types.

However, you can have:

```java
Box<String>[] boxes;
```

as a declaration in some contexts, although creating such arrays safely is restricted.

The reason is related to the interaction between:

```text
Arrays
+
Runtime type information
+
Type erasure
```

This will be covered separately in the Type Erasure and Generic Arrays sections.

---

# 32. Generic Class as a Reusable Component

A good Generic Class should encapsulate logic that is independent of the concrete type.

For example:

```java
class Cache<K, V> {

    private final Map<K, V> cache = new HashMap<>();

    public void put(K key, V value) {
        cache.put(key, value);
    }

    public V get(K key) {
        return cache.get(key);
    }

    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }
}
```

Usage:

```java
Cache<Long, User> userCache =
        new Cache<>();

Cache<String, Payment> paymentCache =
        new Cache<>();
```

The cache implementation does not need to know what a `User` or `Payment` is.

That is a strong use case for Generics.

---

# 33. Generic Repository Example

A common backend abstraction:

```java
interface Repository<T, ID> {

    T findById(ID id);

    void save(T entity);

    void delete(ID id);
}
```

A generic implementation could be:

```java
class InMemoryRepository<T, ID>
        implements Repository<T, ID> {

    private final Map<ID, T> data = new HashMap<>();

    @Override
    public T findById(ID id) {
        return data.get(id);
    }

    @Override
    public void save(T entity) {
        // Implementation depends on how ID is obtained.
    }

    @Override
    public void delete(ID id) {
        data.remove(id);
    }
}
```

The important design idea is:

```text
Repository<T, ID>
       ↓
Domain-independent abstraction
       ↓
User
Order
Payment
Transaction
...
```

Generic Classes are therefore useful for designing reusable infrastructure.

---

# 34. Generic Result Wrapper

Another common backend pattern is a generic result wrapper.

```java
class Result<T> {

    private final T data;
    private final String error;

    public Result(T data, String error) {
        this.data = data;
        this.error = error;
    }

    public T getData() {
        return data;
    }

    public String getError() {
        return error;
    }
}
```

Usage:

```java
Result<User> userResult;

Result<Payment> paymentResult;

Result<List<Order>> orderResult;
```

This allows the wrapper to remain independent of the actual result type.

---

# 35. Generic Event Wrapper

Generic Classes are also useful in event-driven systems.

```java
class Event<T> {

    private final String type;
    private final T payload;

    public Event(String type, T payload) {
        this.type = type;
        this.payload = payload;
    }

    public String getType() {
        return type;
    }

    public T getPayload() {
        return payload;
    }
}
```

Usage:

```java
Event<UserCreated> userEvent;

Event<PaymentCompleted> paymentEvent;

Event<OrderCreated> orderEvent;
```

The common infrastructure can operate on:

```text
Event<T>
```

while the payload remains strongly typed.

---

# 36. Generic Classes vs Generic Methods

These are related but different.

### Generic Class

```java
class Box<T> {

    private T value;
}
```

The type parameter belongs to the class.

### Generic Method

```java
class Utility {

    static <T> T identity(T value) {
        return value;
    }
}
```

The type parameter belongs to the method.

A class can have both:

```java
class Box<T> {

    private T value;

    public <U> U transform(U input) {
        return input;
    }
}
```

Here:

```text
T → class type parameter
U → method type parameter
```

---

# 37. Generic Class vs Non-Generic Class

### Non-Generic

```java
class Box {

    private Object value;

    public void set(Object value) {
        this.value = value;
    }

    public Object get() {
        return value;
    }
}
```

Usage:

```java
Box box = new Box();

box.set("Java");

String value = (String) box.get();
```

### Generic

```java
class Box<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Usage:

```java
Box<String> box = new Box<>();

box.set("Java");

String value = box.get();
```

The Generic version is safer and communicates the intended type.

---

# 38. Generic Class Design Principle

A useful design principle is:

> **Parameterize the part of the abstraction that genuinely varies by type.**

For example:

```java
class Cache<K, V>
```

has two independent type dimensions:

```text
K → key type
V → value type
```

This is better than using:

```java
class Cache {

    Map<Object, Object> data;
}
```

because the Generic version preserves the relationship:

```text
put(K, V)
get(K) → V
```

That relationship is enforced by the compiler.

---

# 39. Common Mistakes

## Mistake 1 — Using Raw Types

Avoid:

```java
Box box = new Box();
```

Prefer:

```java
Box<String> box = new Box<>();
```

---

## Mistake 2 — Assuming Generic Types Are Covariant

This is invalid:

```java
Box<Dog> dogs = new Box<>();

// Box<Animal> animals = dogs; // ❌
```

Generic types are invariant.

---

## Mistake 3 — Using `Object` Instead of a Type Parameter

Avoid:

```java
class Cache {

    Map<Object, Object> cache;
}
```

when the abstraction genuinely has key/value types.

Prefer:

```java
class Cache<K, V> {

    Map<K, V> cache;
}
```

---

## Mistake 4 — Trying to Use Class Type Parameters in Static Fields

Invalid:

```java
class Box<T> {

    // static T value; // ❌
}
```

The class's type parameter belongs to instances of the parameterized type.

---

## Mistake 5 — Confusing Generic Class with Generic Object

The class definition:

```java
class Box<T>
```

declares a Generic Class.

The object:

```java
Box<String> box;
```

is an instance of a parameterized type.

---

# 40. SDE-1 Interview Questions

### Q1. What is a Generic Class?

A Generic Class is a class declared with one or more type parameters.

```java
class Box<T> {
}
```

---

### Q2. Why use Generic Classes?

To:

* Reuse code across different types.
* Provide compile-time type safety.
* Reduce casting.
* Improve API readability.
* Express relationships between types.

---

### Q3. Can a Generic Class have multiple type parameters?

Yes.

```java
class Pair<K, V> {
}
```

---

### Q4. Can Generic Classes use primitive types?

No.

```java
// Box<int> box; // ❌
```

Use wrapper types:

```java
Box<Integer> box;
```

---

### Q5. What is the diamond operator?

The diamond operator `<>` allows Java to infer Generic type arguments.

```java
List<String> names = new ArrayList<>();
```

---

# 41. SDE-2 Interview Questions

### Q1. Are Generic Classes invariant?

Yes, Java Generics are generally invariant.

```java
List<Dog> dogs = new ArrayList<>();

// List<Animal> animals = dogs; // ❌
```

---

### Q2. Why can't a static field use a class's type parameter?

Because the class type parameter belongs to parameterized instances, while static members belong to the class itself.

```java
class Box<T> {

    // static T value; // ❌
}
```

---

### Q3. Can a Generic Class extend another Generic Class?

Yes.

```java
class Box<T> {
}

class SpecialBox<T> extends Box<T> {
}
```

---

### Q4. Can a subclass fix a Generic type parameter?

Yes.

```java
class StringBox extends Box<String> {
}
```

---

### Q5. Can a Generic Class have a generic method?

Yes.

```java
class Box<T> {

    public <U> U convert(U value) {
        return value;
    }
}
```

---

# 42. SDE-3 Interview Questions

At SDE-3 level, be prepared to explain:

1. Why Java Generic Classes are invariant.
2. How Generic Classes interact with inheritance.
3. How type erasure affects Generic Classes.
4. Why generic arrays are restricted.
5. Why `instanceof` cannot normally test parameterized types.
6. Why static members cannot depend on class-level type parameters.
7. How to design a reusable Generic API.
8. When a Generic Class is preferable to a Generic Method.
9. When a Generic Class should use bounded type parameters.
10. How Generic Classes interact with wildcards.
11. How Generic Classes are represented after type erasure.
12. How to preserve type relationships across inheritance hierarchies.

---

# 43. Mental Model

Think about a Generic Class as a reusable **type template**.

```text
                         Box<T>
                           │
                ┌──────────┼──────────┐
                │          │          │
                ↓          ↓          ↓
           Box<String> Box<Integer> Box<User>
                │          │          │
                ↓          ↓          ↓
             T=String   T=Integer   T=User
```

For multiple parameters:

```text
                         Cache<K,V>
                             │
                    ┌────────┴────────┐
                    ↓                 ↓
                  K=Long           V=User
                    │                 │
                    └────────┬────────┘
                             ↓
                       Cache<Long,User>
```

The key idea:

> **The class defines reusable logic; the type arguments define what types that logic operates on.**

---

# 44. Key Takeaways

```text
1. A Generic Class is declared with one or more type parameters.

2. Type parameters are declared using angle brackets.

3. Generic Classes improve code reuse and type safety.

4. T is a conventional name for a type parameter.

5. A Generic Class can have multiple type parameters.

6. Generic fields, parameters, and return values can use type parameters.

7. The diamond operator allows type inference.

8. Raw types should generally be avoided.

9. Java Generic Classes are invariant.

10. Generic Classes can extend or implement other Generic types.

11. A subclass can preserve or fix a parent's type parameter.

12. Class-level type parameters cannot be used in static fields.

13. Static methods can declare their own type parameters.

14. Generic Classes can use bounded type parameters.

15. Generic Classes are useful for reusable infrastructure such as
    caches, repositories, event wrappers, result wrappers, and utilities.

16. Generic Classes establish compile-time relationships between types.

17. Type erasure affects the runtime behavior of Generic Classes.
```

---

# 45. Quick Revision

### Generic Class

```java
class Box<T> {
    private T value;
}
```

### Single Type Parameter

```java
Box<String>
```

### Multiple Type Parameters

```java
class Pair<K, V> {
}
```

```java
Pair<String, Integer>
```

### Bounded Type Parameter

```java
class NumberBox<T extends Number> {
}
```

### Generic Inheritance

```java
class SpecialBox<T> extends Box<T> {
}
```

### Fixed Generic Type

```java
class StringBox extends Box<String> {
}
```

### Generic Method Inside Generic Class

```java
class Box<T> {

    public <U> U convert(U value) {
        return value;
    }
}
```

### Static Restriction

```java
class Box<T> {

    // static T value; // ❌
}
```

### Backend Example

```java
class Cache<K, V> {

    private final Map<K, V> cache = new HashMap<>();

    public void put(K key, V value) {
        cache.put(key, value);
    }

    public V get(K key) {
        return cache.get(key);
    }
}
```

---

# 46. Next Topic

```text
01-Generics-Fundamentals/
├── 01-What-Are-Generics.md
├── 02-Why-Generics.md
├── 03-Type-Parameters.md
├── 04-Generic-Classes.md
└── 05-Generic-Interfaces.md
```

The next topic is **Generic Interfaces**, where we will cover generic interface declarations, implementations, fixing vs preserving type parameters, generic inheritance, multiple type parameters, functional interfaces, and real-world backend interfaces such as `Repository<T, ID>`.

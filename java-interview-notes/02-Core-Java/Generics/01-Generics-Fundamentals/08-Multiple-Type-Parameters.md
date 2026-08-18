# Multiple Type Parameters

## 1. Definition

Java Generics allows a class, interface, method, or constructor to declare **multiple type parameters**.

Instead of working with a single generic type:

```java
class Box<T> {
}
```

we can define multiple independent type parameters:

```java
class Pair<K, V> {
}
```

Here:

* `K` represents one type.
* `V` represents another type.
* Both are independently specified.

Example:

```java
Pair<String, Integer>
```

means:

```text
K = String
V = Integer
```

Multiple type parameters are commonly used in:

* `Map<K, V>`
* Key-value structures
* Generic repositories
* Tuples/pairs
* Generic caches
* Generic utility methods
* Result/error wrappers
* Generic APIs

---

## 2. Why Does It Exist?

A single type parameter is insufficient when an abstraction needs to work with **multiple independent types**.

For example, consider a key-value cache:

```java
class Cache<T> {
}
```

What does `T` represent?

We need two different types:

```text
Key → String
Value → User
```

Multiple type parameters allow us to model this relationship:

```java
class Cache<K, V> {
}
```

Now:

```java
Cache<String, User>
```

means:

```text
K = String
V = User
```

The main benefits are:

1. Model relationships between different types.
2. Preserve compile-time type safety.
3. Avoid unnecessary casts.
4. Create reusable APIs.
5. Clearly express the role of each type.
6. Allow different parts of an abstraction to have different types.

---

## 3. Syntax

### Generic Class

```java
class ClassName<T1, T2> {
}
```

Example:

```java
class Pair<K, V> {

    private K key;
    private V value;
}
```

---

### Generic Interface

```java
interface InterfaceName<T1, T2> {
}
```

Example:

```java
interface Repository<T, ID> {

    T findById(ID id);
}
```

---

### Generic Method

```java
public <T1, T2> ReturnType method(T1 first, T2 second) {
}
```

Example:

```java
public static <K, V> void printPair(K key, V value) {
    System.out.println(key);
    System.out.println(value);
}
```

---

### Generic Constructor

```java
public <T1, T2> ClassName(T1 first, T2 second) {
}
```

Example:

```java
class Pair {

    public <K, V> Pair(K key, V value) {
        System.out.println(key);
        System.out.println(value);
    }
}
```

---

## 4. Basic Example

Consider a generic `Pair` class:

```java
class Pair<K, V> {

    private K key;
    private V value;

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
Pair<String, Integer> pair = new Pair<>("Age", 30);
```

The compiler knows:

```text
K = String
V = Integer
```

Therefore:

```java
String key = pair.getKey();
Integer value = pair.getValue();
```

No explicit casting is required.

---

## 5. How It Works

Consider:

```java
class Pair<K, V> {

    private K key;
    private V value;
}
```

There are two independent type variables:

```text
K ────────> first type
V ────────> second type
```

When we create:

```java
Pair<String, Integer>
```

Java substitutes:

```text
K → String
V → Integer
```

Conceptually:

```java
class Pair<String, Integer> {

    private String key;
    private Integer value;
}
```

This is a mental model only; Java does not literally generate a separate class for every parameterization.

For:

```java
Pair<Long, User>
```

we have:

```text
K → Long
V → User
```

The same generic class can therefore represent many combinations.

---

## 6. Multiple Type Parameters in a Generic Class

A class can have two or more type parameters.

```java
class Triple<A, B, C> {

    private A first;
    private B second;
    private C third;

    public Triple(A first, B second, C third) {
        this.first = first;
        this.second = second;
        this.third = third;
    }

    public A getFirst() {
        return first;
    }

    public B getSecond() {
        return second;
    }

    public C getThird() {
        return third;
    }
}
```

Usage:

```java
Triple<String, Integer, Boolean> data =
        new Triple<>("Pintu", 30, true);
```

Type mapping:

```text
A = String
B = Integer
C = Boolean
```

There is no fixed limit conceptually on the number of type parameters, although using too many usually makes an API harder to understand.

---

## 7. Multiple Type Parameters in Interfaces

A common real-world example is a repository.

```java
interface Repository<T, ID> {

    T findById(ID id);

    void save(T entity);

    void delete(ID id);
}
```

A concrete implementation might be:

```java
class UserRepository implements Repository<User, Long> {

    @Override
    public User findById(Long id) {
        return null;
    }

    @Override
    public void save(User user) {
    }

    @Override
    public void delete(Long id) {
    }
}
```

Here:

```text
T  = User
ID = Long
```

This allows the interface to express:

```text
Entity type → User
Identifier type → Long
```

---

## 8. Multiple Type Parameters in Methods

Generic methods can also declare multiple type parameters.

```java
public static <K, V> void printPair(K key, V value) {

    System.out.println("Key: " + key);
    System.out.println("Value: " + value);
}
```

Usage:

```java
printPair("age", 30);
```

Java infers:

```text
K = String
V = Integer
```

Another invocation:

```java
printPair(100, "Pintu");
```

produces:

```text
K = Integer
V = String
```

The type parameters are independent for each method invocation.

---

## 9. Multiple Type Parameters with Different Types

The types do not have to be related.

```java
public static <A, B> void process(A first, B second) {
    System.out.println(first);
    System.out.println(second);
}
```

Valid calls include:

```java
process("Hello", 100);

process(10, 20.5);

process(true, "Java");

process(new User(), new Order());
```

Each invocation can infer a different pair of types.

---

## 10. Multiple Type Parameters with the Same Type

Multiple type parameters can also resolve to the same type.

```java
public static <A, B> void compare(A first, B second) {
}
```

This is valid:

```java
compare("Hello", "World");
```

Both could be inferred as:

```text
A = String
B = String
```

The fact that the type parameters are independent does not require them to resolve to different types.

---

## 11. Multiple Type Parameters with Bounds

Each type parameter can have its own bound.

```java
class Example<T extends Number, U extends CharSequence> {

    private T number;
    private U text;
}
```

Usage:

```java
Example<Integer, String> example;
```

Here:

```text
T = Integer
U = String
```

because:

```text
Integer extends Number
String implements CharSequence
```

---

## 12. Multiple Type Parameters with Different Bounds

We can apply different constraints to each parameter.

```java
class Processor<T extends Number, U extends Comparable<U>> {

    private T number;
    private U value;
}
```

Here:

```text
T → must extend Number

U → must implement Comparable<U>
```

This provides stronger compile-time guarantees.

---

## 13. Multiple Bounds on Multiple Type Parameters

Each type parameter can have multiple bounds.

```java
class Example<
        T extends Number & Comparable<T>,
        U extends CharSequence & Comparable<U>> {

}
```

Conceptually:

```text
T
├── extends Number
└── implements Comparable<T>

U
├── extends CharSequence
└── implements Comparable<U>
```

This is a powerful feature but should be used carefully because excessive bounds can make APIs difficult to understand.

---

## 14. Multiple Type Parameters in Generic Constructors

A constructor can declare multiple type parameters.

```java
class Processor {

    public <K, V> Processor(K key, V value) {

        System.out.println("Key: " + key);
        System.out.println("Value: " + value);
    }
}
```

Usage:

```java
new Processor("userId", 100);
```

The compiler infers:

```text
K = String
V = Integer
```

---

## 15. Class-Level and Method-Level Type Parameters

A generic class and a generic method can have different type parameters.

```java
class Box<T> {

    private T value;

    public <U> void process(U input) {

        System.out.println(value);
        System.out.println(input);
    }
}
```

Usage:

```java
Box<String> box = new Box<>();

box.process(100);
```

Here:

```text
T = String
U = Integer
```

Important:

```text
T → belongs to class
U → belongs to method
```

They are independent.

---

## 16. Shadowing Type Parameters

Java allows a method to declare a type parameter with the same name as a class-level parameter.

```java
class Box<T> {

    public <T> void process(T value) {
    }
}
```

This is legal but confusing.

The method's `T` shadows the class's `T`.

Prefer:

```java
class Box<T> {

    public <U> void process(U value) {
    }
}
```

This makes the scopes clear.

### Rule

Avoid reusing type parameter names in nested scopes unless there is a strong reason.

---

## 17. Multiple Type Parameters and Type Safety

Consider a non-generic pair:

```java
class Pair {

    private Object key;
    private Object value;

    public Pair(Object key, Object value) {
        this.key = key;
        this.value = value;
    }

    public Object getKey() {
        return key;
    }

    public Object getValue() {
        return value;
    }
}
```

Usage requires casts:

```java
Pair pair = new Pair("age", 30);

String key = (String) pair.getKey();
Integer value = (Integer) pair.getValue();
```

With Generics:

```java
class Pair<K, V> {

    private K key;
    private V value;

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
        new Pair<>("age", 30);

String key = pair.getKey();
Integer value = pair.getValue();
```

Generics eliminate the need for explicit casts in normal usage and provide compile-time type checking.

---

## 18. Multiple Type Parameters in `Map`

One of the most important real-world examples is Java's `Map`.

```java
public interface Map<K, V> {
}
```

For example:

```java
Map<String, Integer> ages = new HashMap<>();
```

Here:

```text
K = String
V = Integer
```

Therefore:

```java
ages.put("Pintu", 30);
```

is valid.

But:

```java
ages.put(100, "Pintu");
```

does not compile.

The generic parameters communicate the relationship:

```text
Map<K, V>

K → key type
V → value type
```

---

## 19. Multiple Type Parameters in `Comparator`

Consider:

```java
Comparator<T>
```

A comparator is generic over the type it compares.

```java
Comparator<String> comparator =
        (a, b) -> a.length() - b.length();
```

Here:

```text
T = String
```

A comparator for users could be:

```java
Comparator<User> comparator =
        Comparator.comparing(User::getAge);
```

This is another example of using Generics to make an API type-safe.

---

## 20. Multiple Type Parameters and Relationships

Multiple type parameters are especially valuable when there is a relationship between two types.

Consider:

```java
interface Converter<S, T> {

    T convert(S source);
}
```

Here:

```text
S → source type
T → target type
```

Implementation:

```java
class StringToIntegerConverter
        implements Converter<String, Integer> {

    @Override
    public Integer convert(String source) {
        return Integer.parseInt(source);
    }
}
```

This expresses:

```text
String → Integer
```

without losing compile-time type information.

---

## 21. Generic Key-Value Cache

A common backend example:

```java
class Cache<K, V> {

    private final Map<K, V> storage = new HashMap<>();

    public void put(K key, V value) {
        storage.put(key, value);
    }

    public V get(K key) {
        return storage.get(key);
    }

    public void remove(K key) {
        storage.remove(key);
    }
}
```

Usage:

```java
Cache<String, User> userCache = new Cache<>();

userCache.put("user-1", new User());

User user = userCache.get("user-1");
```

The compiler knows:

```text
K = String
V = User
```

This is a practical example of Generics in backend system design.

---

## 22. Generic Result with Multiple Type Parameters

A useful API design is:

```java
class Result<T, E> {

    private final T data;
    private final E error;

    public Result(T data, E error) {
        this.data = data;
        this.error = error;
    }

    public T getData() {
        return data;
    }

    public E getError() {
        return error;
    }
}
```

Usage:

```java
Result<User, String> result =
        new Result<>(user, null);
```

Here:

```text
T = User
E = String
```

Another service could use:

```java
Result<Order, ErrorResponse>
```

without creating another result class.

---

## 23. Generic Repository with Multiple Parameters

A production-style example:

```java
interface Repository<T, ID> {

    T findById(ID id);

    List<T> findAll();

    void save(T entity);

    void deleteById(ID id);
}
```

Implementation:

```java
class UserRepository
        implements Repository<User, Long> {

    @Override
    public User findById(Long id) {
        return null;
    }

    @Override
    public List<User> findAll() {
        return List.of();
    }

    @Override
    public void save(User user) {
    }

    @Override
    public void deleteById(Long id) {
    }
}
```

This pattern appears frequently in application frameworks and backend architectures.

---

## 24. Multiple Type Parameters and Wildcards

Multiple type parameters can be combined with wildcards.

```java
Map<? extends Number, ? super String> map;
```

This means:

```text
Key   → some subtype of Number
Value → some supertype of String
```

For example:

```java
Map<Integer, Object> map;
```

could satisfy those constraints because:

```text
Integer extends Number
Object is a supertype of String
```

These combinations become especially important when designing flexible APIs.

---

## 25. Generic Method Returning Multiple Type Information

A generic method can use multiple parameters and return one of them.

```java
public static <K, V> K getKey(
        K key,
        V value) {

    return key;
}
```

Usage:

```java
String key = getKey("user", 100);
```

The compiler infers:

```text
K = String
V = Integer
```

The return type is therefore:

```text
String
```

---

## 26. Generic Method with Relationship Between Parameters

A stronger example:

```java
public static <T> T choose(
        T first,
        T second) {

    return first;
}
```

Both arguments must be compatible with the inferred `T`.

For example:

```java
String result = choose("A", "B");
```

works naturally.

But when arguments have different types, Java may infer a common compatible type.

This becomes particularly important when studying **type inference and least-upper-bound calculations**.

---

## 27. Multiple Type Parameters vs One Common Type

Consider:

```java
public static <T> void process(T first, T second) {
}
```

versus:

```java
public static <A, B> void process(A first, B second) {
}
```

They express different constraints.

### One Type Parameter

```java
<T>
```

Both arguments participate in the same type relationship.

### Two Type Parameters

```java
<A, B>
```

The arguments can have completely independent types.

Example:

```java
process("Hello", 100);
```

The second version can infer:

```text
A = String
B = Integer
```

---

## 28. Common Mistakes

### Mistake 1: Assuming multiple type parameters must be different

They do not.

```java
Pair<String, String>
```

is perfectly valid.

Both parameters can resolve to the same type.

---

### Mistake 2: Confusing `<T, U>` with inheritance

```java
class Pair<T, U> {
}
```

does not mean:

```text
U extends T
```

The two types are completely independent unless a bound explicitly establishes a relationship.

---

### Mistake 3: Using too many type parameters

This:

```java
class Something<A, B, C, D, E, F> {
}
```

may be technically valid but difficult to understand and maintain.

Use multiple type parameters when they represent meaningful independent concepts.

---

### Mistake 4: Reusing type-variable names

Avoid:

```java
class Example<T> {

    public <T, U> void process(T value, U other) {
    }
}
```

Prefer:

```java
class Example<T> {

    public <U, V> void process(U value, V other) {
    }
}
```

---

### Mistake 5: Using `Object` instead of multiple type parameters

Avoid:

```java
class Pair {

    Object first;
    Object second;
}
```

when the relationship can be expressed as:

```java
class Pair<A, B> {

    A first;
    B second;
}
```

The generic version preserves type information.

---

## 29. Real-World Usage

Multiple type parameters are widely used in Java APIs and backend systems.

### Common Examples

```java
Map<K, V>
```

Represents:

```text
Key → Value
```

```java
Repository<T, ID>
```

Represents:

```text
Entity → Identifier
```

```java
Converter<S, T>
```

Represents:

```text
Source → Target
```

```java
Result<T, E>
```

Represents:

```text
Success value → Error value
```

```java
Cache<K, V>
```

Represents:

```text
Cache key → Cached value
```

These abstractions are particularly useful in reusable backend libraries.

---

## 30. Interview Questions

### SDE-1

#### Q1. Can a generic class have multiple type parameters?

Yes.

```java
class Pair<K, V> {
}
```

---

#### Q2. How many type parameters can a generic class have?

Java does not impose a practical small fixed limit on the number of type parameters. However, excessive type parameters make APIs harder to understand and maintain.

---

#### Q3. What does `Map<K, V>` mean?

`K` represents the key type and `V` represents the value type.

Example:

```java
Map<String, Integer>
```

means:

```text
K = String
V = Integer
```

---

#### Q4. Can multiple type parameters have the same type?

Yes.

```java
Pair<String, String>
```

is valid.

---

#### Q5. Can a generic method have multiple type parameters?

Yes.

```java
public static <K, V> void process(K key, V value) {
}
```

---

### SDE-2

#### Q6. What is the difference between `<T>` and `<T, U>`?

`<T>` represents one type parameter.

```java
class Box<T>
```

`<T, U>` represents two independent type parameters.

```java
class Pair<T, U>
```

---

#### Q7. Can multiple type parameters have different bounds?

Yes.

```java
class Example<
        T extends Number,
        U extends CharSequence> {
}
```

---

#### Q8. What is the difference between these methods?

```java
<T> void process(T a, T b)
```

and:

```java
<T, U> void process(T a, U b)
```

The first uses a common type parameter for both arguments.

The second allows the arguments to have independent types.

---

#### Q9. Why is `Map<K, V>` a good example of multiple type parameters?

Because keys and values are logically different concepts and may have unrelated types.

```java
Map<String, User>
```

expresses:

```text
String → User
```

while preserving compile-time type safety.

---

#### Q10. Can type parameters have relationships with each other?

Yes, using bounds.

```java
class Example<T, U extends T> {
}
```

Here `U` must be a subtype of `T`.

---

### SDE-3

#### Q11. Explain the difference between independent type parameters and related type parameters.

Independent:

```java
class Pair<A, B> {
}
```

There is no relationship between `A` and `B`.

Related:

```java
class Pair<A, B extends A> {
}
```

Now `B` must be a subtype of `A`.

---

#### Q12. How does type inference work with multiple generic method parameters?

Consider:

```java
public static <K, V> V convert(K key, V value) {
    return value;
}
```

For:

```java
Integer result = convert("age", 30);
```

the compiler can infer:

```text
K = String
V = Integer
```

The inferred types are determined from the method arguments and the target context where applicable.

---

#### Q13. When should you use multiple type parameters instead of a single common type?

Use multiple type parameters when the inputs represent **independent type roles**.

For example:

```java
interface Converter<S, T> {
    T convert(S source);
}
```

`S` and `T` represent different concepts:

```text
Source → Target
```

Using a single `T` would incorrectly imply that both have the same type relationship.

---

#### Q14. How would you design a type-safe generic cache?

```java
class Cache<K, V> {

    private final Map<K, V> storage = new HashMap<>();

    public void put(K key, V value) {
        storage.put(key, value);
    }

    public V get(K key) {
        return storage.get(key);
    }
}
```

The two type parameters independently represent the key and value types.

---

#### Q15. What happens to multiple type parameters after type erasure?

Each type parameter is erased according to its bound.

For:

```java
class Pair<K, V> {
}
```

both unbounded parameters are approximately erased to `Object`.

Conceptually:

```java
class Pair {
    Object key;
    Object value;
}
```

For bounded parameters:

```java
class Example<T extends Number, U extends CharSequence> {
}
```

the erased types are approximately:

```text
T → Number
U → CharSequence
```

---

## 31. Mental Model

Think of multiple type parameters as **named type slots**.

```text
Pair<K, V>

K ──────────┐
             ├── independent type slots
V ──────────┘
```

When you write:

```java
Pair<String, Integer>
```

you fill those slots:

```text
K → String
V → Integer
```

For:

```java
Map<String, User>
```

think:

```text
┌─────────────────────────┐
│         Map<K, V>       │
├─────────────────────────┤
│ K → String              │
│ V → User                │
└─────────────────────────┘
```

For a generic method:

```java
<K, V> void process(K key, V value)
```

think:

```text
argument 1 ──→ K
argument 2 ──→ V
```

The key idea is:

> **Each type parameter represents a distinct type role unless a bound explicitly connects them.**

---

## 32. Compiler Perspective

Consider:

```java
class Pair<K, V> {

    K key;
    V value;
}
```

When used as:

```java
Pair<String, Integer> pair;
```

the compiler checks operations according to:

```text
K → String
V → Integer
```

Therefore:

```java
String key = pair.key;
Integer value = pair.value;
```

are type-safe.

Conceptually, the compiler treats the parameterized type as if the corresponding types had been substituted, while Java's runtime implementation uses type erasure rather than creating a separate runtime class for every combination.

This distinction is important:

```text
Compile time
    ↓
Generic type information is used for type checking

Runtime
    ↓
Type erasure removes most generic type information
```

---

## 33. Common Interview Trap

Consider:

```java
class Pair<A, B> {
}
```

A common misconception is:

```text
A and B must be different
```

False.

All of these are valid:

```java
Pair<String, Integer>
Pair<String, String>
Pair<Integer, Integer>
Pair<User, Order>
```

Another common misconception is:

```text
A and B are automatically related
```

Also false.

There is no relationship unless you explicitly define one:

```java
class Pair<A, B extends A> {
}
```

Now:

```text
B → subtype of A
```

---

## 34. Key Takeaways

1. Java supports multiple generic type parameters.
2. Type parameters can be declared on classes, interfaces, methods, and constructors.
3. Each type parameter represents an independent type role unless explicitly constrained.
4. `Map<K, V>` is the most common real-world example.
5. Multiple parameters improve type safety and API expressiveness.
6. Multiple parameters do not have to represent different concrete types.
7. Bounds can establish relationships between type parameters.
8. Each type parameter can have its own bound.
9. Multiple type parameters can be combined with wildcards.
10. Generic methods can infer multiple type parameters independently.
11. Avoid excessive numbers of type parameters because they reduce API readability.
12. Type parameters are subject to type erasure at runtime.
13. Multiple type parameters are especially useful for reusable backend abstractions such as caches, repositories, converters, and result types.

---

## 35. Quick Revision

```text
Generic class:

class Pair<K, V> {
}

Generic interface:

interface Repository<T, ID> {
}

Generic method:

static <K, V> void process(K key, V value) {
}

Generic constructor:

<K, V> ClassName(K key, V value) {
}
```

### Common Patterns

```text
Map<K, V>
Repository<T, ID>
Converter<S, T>
Result<T, E>
Cache<K, V>
Pair<A, B>
```

### Remember

```text
<T>
    ↓
One type role

<T, U>
    ↓
Two independent type roles

<U extends T>
    ↓
U is related to T

<T extends Number, U extends CharSequence>
    ↓
Each parameter has its own constraint
```

## 36. Related Topics

* [Type Parameters](03-Type-Parameters.md)
* [Generic Classes](04-Generic-Classes.md)
* [Generic Interfaces](05-Generic-Interfaces.md)
* [Generic Methods](06-Generic-Methods.md)
* [Generic Constructors](07-Generic-Constructors.md)
* [Upper-Bounded Type Parameters](../02-Bounds/01-Upper-Bounded-Type-Parameters.md)
* [Recursive Type Bounds](../02-Bounds/04-Recursive-Type-Bounds.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)

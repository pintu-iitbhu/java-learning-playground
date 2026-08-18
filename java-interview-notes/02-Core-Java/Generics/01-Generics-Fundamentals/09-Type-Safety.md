# Type Safety

## 1. Definition

**Type safety** means that a program operates on values according to their declared and expected types, preventing invalid type operations.

In Java, Generics provide **compile-time type safety** by allowing the compiler to verify that values are used with compatible types before the program runs.

For example:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add("Java");
```

The compiler knows that this list is intended to contain `String` values.

Therefore:

```java
names.add(100); // ❌ Compile-time error
```

The compiler prevents the invalid operation before the program executes.

### Core idea

> **Generics allow Java to detect many type-related errors at compile time instead of waiting until runtime.**

---

## 2. Why Does It Exist?

Without Generics, Java collections commonly used `Object`.

Consider:

```java
List names = new ArrayList();

names.add("Pintu");
names.add(100);
names.add(true);
```

This is allowed because a raw `List` can store arbitrary objects.

When retrieving values:

```java
String name = (String) names.get(0);
```

we need an explicit cast.

Worse:

```java
String name = (String) names.get(1);
```

compiles but fails at runtime because the actual value is an `Integer`.

The failure is:

```text
ClassCastException
```

Generics solve this by moving the type check to compile time:

```java
List<String> names = new ArrayList<>();

names.add("Pintu");
names.add(100); // ❌ Compile-time error
```

This provides:

* Earlier error detection
* Fewer runtime type errors
* Fewer explicit casts
* Better IDE support
* Better API contracts
* More maintainable code

---

## 3. Syntax

The basic syntax is:

```java
Collection<Type> variable = new Collection<>();
```

Example:

```java
List<String> names = new ArrayList<>();
```

Here:

```text
List<T>
    ↓
T = String
```

Therefore, the compiler knows:

```text
add()    → accepts String
get()    → returns String
```

For multiple type parameters:

```java
Map<String, Integer> scores = new HashMap<>();
```

The compiler knows:

```text
K = String
V = Integer
```

Therefore:

```java
scores.put("Pintu", 100);
```

is valid.

But:

```java
scores.put(100, "Pintu"); // ❌
```

is rejected.

---

## 4. Basic Example

Consider a generic `Box`:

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

box.set("Hello");

String value = box.get();
```

The compiler guarantees that:

```text
Box<String>
     ↓
T = String
```

Therefore:

```java
box.set(100); // ❌
```

is rejected at compile time.

Without Generics:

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

we would need:

```java
String value = (String) box.get();
```

Generics eliminate this unnecessary casting in normal type-safe usage.

---

## 5. How It Works

Consider:

```java
List<String> names = new ArrayList<>();
```

The compiler treats `names` as a collection whose element type is `String`.

Therefore:

```java
names.add("Pintu");
```

is valid.

But:

```java
names.add(100);
```

is rejected.

When retrieving:

```java
String name = names.get(0);
```

the compiler knows that `get()` returns `String`.

Conceptually:

```text
List<String>

add(String)
    ↓
Only String values accepted

get()
    ↓
Returns String
```

This type information is primarily used during compilation.

At runtime, Java implements Generics using **type erasure**.

This means:

```text
Compile time
    ↓
Generic type information used for type checking

Runtime
    ↓
Generic type information mostly erased
```

Type safety is therefore primarily enforced by the compiler.

---

## 6. Compile-Time Type Safety

Consider:

```java
List<Integer> numbers = new ArrayList<>();

numbers.add(10);
numbers.add(20);
```

This is valid.

But:

```java
numbers.add("30");
```

produces a compilation error.

The important distinction is:

```text
Compile-time error
    ↓
Program does not compile

Runtime error
    ↓
Program compiles but fails during execution
```

Generics aim to move type errors from the second category toward the first.

---

## 7. Type Safety Without Generics

Before Generics, code commonly looked like:

```java
List list = new ArrayList();

list.add("Java");
list.add("Generics");

String first = (String) list.get(0);
```

The programmer has to manually guarantee that every element is a `String`.

This is dangerous:

```java
list.add(100);

String value = (String) list.get(2);
```

The compiler allows it because `get()` returns `Object`.

The program fails at runtime:

```text
ClassCastException
```

---

## 8. Type Safety With Generics

With Generics:

```java
List<String> list = new ArrayList<>();

list.add("Java");
list.add("Generics");
```

Now:

```java
String value = list.get(0);
```

requires no explicit cast.

And:

```java
list.add(100); // ❌
```

is rejected during compilation.

The compiler effectively enforces the collection's contract.

---

## 9. Generic API Contracts

Generics make API expectations explicit.

Consider:

```java
interface Repository<T> {

    T findById(long id);

    void save(T entity);
}
```

A `UserRepository` can be:

```java
class UserRepository implements Repository<User> {

    @Override
    public User findById(long id) {
        return null;
    }

    @Override
    public void save(User user) {
    }
}
```

The interface now communicates:

```text
Repository<User>

findById() → User
save()     → User
```

This is much stronger than:

```java
interface Repository {

    Object findById(long id);

    void save(Object entity);
}
```

The generic version provides a compile-time contract between the API and its consumers.

---

## 10. Type Safety and Collections

Generics are particularly important with Java Collections.

### List

```java
List<String> names = new ArrayList<>();
```

### Set

```java
Set<Long> ids = new HashSet<>();
```

### Map

```java
Map<String, User> users = new HashMap<>();
```

### Queue

```java
Queue<Task> tasks = new LinkedList<>();
```

### Deque

```java
Deque<Integer> numbers = new ArrayDeque<>();
```

Each collection communicates exactly what type it is intended to contain.

---

## 11. Type Safety and Multiple Type Parameters

Multiple type parameters allow Java to enforce relationships between different types.

Consider:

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
        new Pair<>("Age", 30);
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

are type-safe.

---

## 12. Type Safety and Generic Methods

Generic methods also provide compile-time type safety.

```java
public static <T> T identity(T value) {
    return value;
}
```

Usage:

```java
String name = identity("Pintu");
Integer number = identity(100);
```

The compiler infers the appropriate type.

Conceptually:

```text
identity("Pintu")
        ↓
T = String

identity(100)
        ↓
T = Integer
```

The return type remains connected to the input type.

---

## 13. Type Safety and Bounds

Generics can enforce more specific constraints using bounds.

Example:

```java
public static <T extends Number> double square(T value) {
    double number = value.doubleValue();
    return number * number;
}
```

Valid:

```java
square(10);
square(10.5);
square(100L);
```

Invalid:

```java
square("100"); // ❌
```

The compiler knows:

```text
T must extend Number
```

This is stronger than accepting `Object`.

---

## 14. Type Safety and Wildcards

Wildcards allow controlled flexibility while maintaining type safety.

For example:

```java
public static double sum(
        List<? extends Number> numbers) {

    double result = 0;

    for (Number number : numbers) {
        result += number.doubleValue();
    }

    return result;
}
```

Now both are valid:

```java
List<Integer> integers = List.of(1, 2, 3);
List<Double> doubles = List.of(1.5, 2.5, 3.5);

sum(integers);
sum(doubles);
```

The wildcard provides flexibility without giving up the type constraints.

---

## 15. Type Safety and Invariance

Java Generics are invariant.

Suppose:

```java
Integer integer = 10;
Number number = integer;
```

This is valid because:

```text
Integer IS-A Number
```

But:

```java
List<Integer> integers = new ArrayList<>();

List<Number> numbers = integers; // ❌
```

This is not allowed.

Why?

If it were allowed:

```java
numbers.add(10.5);
```

would be legal because `10.5` is a `Double`, and `Double` is a `Number`.

Then the original:

```java
List<Integer>
```

would contain a `Double`.

That would violate type safety.

Therefore:

```text
Integer → Number

but

List<Integer> ↛ List<Number>
```

This is one of the most important concepts in Java Generics.

---

## 16. Type Safety and Raw Types

Raw types bypass Generic type checking.

Example:

```java
List<String> names = new ArrayList<>();

List raw = names;
```

Now:

```java
raw.add(100);
```

may compile with an unchecked warning.

The underlying collection can now contain an unexpected type.

Later:

```java
String name = names.get(0);
```

may cause:

```text
ClassCastException
```

Therefore:

> Raw types weaken the type-safety guarantees provided by Generics.

Prefer:

```java
List<String>
```

instead of:

```java
List
```

---

## 17. Unchecked Warnings

Java warns when an operation may violate Generic type safety.

Example:

```java
List<String> names = new ArrayList<>();

List raw = names;

raw.add(100);
```

The compiler may issue an unchecked warning.

Warnings such as:

```text
unchecked conversion
unchecked call
unchecked cast
```

should not be ignored blindly.

They often indicate that the compiler cannot prove that the code is type-safe.

---

## 18. Heap Pollution

**Heap pollution** occurs when a variable of a parameterized type refers to an object that is not of the expected parameterized type.

Example:

```java
List<String> names = new ArrayList<>();

List raw = names;

raw.add(100);
```

Now:

```text
names
↓
expected: String
actual: Integer
```

The generic type information has effectively been violated.

Later:

```java
String name = names.get(0);
```

can cause a runtime failure.

Heap pollution is commonly associated with:

* Raw types
* Unchecked casts
* Unsafe generic code
* Certain uses of varargs with generic types
* Legacy APIs

This is an important SDE-2/SDE-3 topic.

---

## 19. Type Safety and Casting

Consider:

```java
Object value = "Java";

String text = (String) value;
```

The compiler allows this because `Object` may contain a `String`.

But:

```java
Object value = 100;

String text = (String) value;
```

compiles but fails at runtime.

Generics reduce the need for such casts.

Instead of:

```java
List list = new ArrayList();
String value = (String) list.get(0);
```

use:

```java
List<String> list = new ArrayList<>();
String value = list.get(0);
```

This makes the type relationship explicit and compiler-checked.

---

## 20. Type Safety Is Not Absolute

Generics significantly improve type safety, but they do not make every Java program completely type-safe.

Unsafe mechanisms still exist.

Examples include:

```java
@SuppressWarnings("unchecked")
```

raw types:

```java
List list;
```

unchecked casts:

```java
(List<String>) object;
```

reflection:

```java
Class.forName(...);
```

and certain interactions with legacy APIs.

Therefore:

> Generics provide strong compile-time type guarantees, but developers can bypass those guarantees using unsafe operations.

---

## 21. Type Safety and `Object`

A common misconception is that using `Object` is equivalent to using Generics.

Compare:

```java
class Box {

    private Object value;

    public Object get() {
        return value;
    }
}
```

with:

```java
class Box<T> {

    private T value;

    public T get() {
        return value;
    }
}
```

With `Object`:

```java
String value = (String) box.get();
```

With Generics:

```java
Box<String> box = new Box<>();

String value = box.get();
```

Generics preserve the relationship between the input and output types.

---

## 22. Generic Type Safety in Real-World APIs

Consider a service API:

```java
interface Service<Request, Response> {

    Response execute(Request request);
}
```

Implementation:

```java
class PaymentService
        implements Service<PaymentRequest, PaymentResponse> {

    @Override
    public PaymentResponse execute(PaymentRequest request) {
        return new PaymentResponse();
    }
}
```

The type relationship is explicit:

```text
PaymentRequest
       ↓
PaymentService
       ↓
PaymentResponse
```

An invalid call such as:

```java
paymentService.execute(new UserRequest());
```

will be rejected by the compiler.

This is a practical example of Generics enforcing API contracts in backend systems.

---

## 23. Generic Type Safety in a Cache

Consider:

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

Usage:

```java
Cache<String, User> cache = new Cache<>();

cache.put("user-1", new User());

User user = cache.get("user-1");
```

The compiler guarantees:

```text
Key   → String
Value → User
```

This prevents accidental insertion of incompatible values:

```java
cache.put("user-1", "Pintu"); // ❌
```

---

## 24. Generic Type Safety in a Repository

Consider:

```java
interface Repository<T, ID> {

    T findById(ID id);

    void save(T entity);
}
```

For:

```java
class UserRepository
        implements Repository<User, Long> {
}
```

the compiler enforces:

```text
findById() → User
ID         → Long
save()     → User
```

This is much safer than:

```java
interface Repository {

    Object findById(Object id);

    void save(Object entity);
}
```

The Generic version makes invalid interactions impossible at compile time.

---

## 25. Generic Type Safety and `Optional`

Java's `Optional<T>` is another example.

```java
Optional<User> user = findUser();
```

The compiler knows:

```text
T = User
```

Therefore:

```java
User value = user.orElse(null);
```

returns a `User`.

Similarly:

```java
Optional<String>
```

returns a `String`.

Generics maintain the type relationship throughout the API.

---

## 26. Generic Type Safety and Streams

Streams heavily depend on Generics.

Consider:

```java
List<String> names = List.of(
        "Pintu",
        "Rahul",
        "Amit"
);
```

Then:

```java
List<Integer> lengths = names.stream()
        .map(String::length)
        .toList();
```

The compiler understands:

```text
Stream<String>
      ↓
map(Function<String, Integer>)
      ↓
Stream<Integer>
      ↓
List<Integer>
```

The type changes are tracked through the generic API.

This is an important example of Generics enabling type-safe functional programming.

---

## 27. Generic Type Safety and Method References

Consider:

```java
List<User> users = getUsers();

List<String> names = users.stream()
        .map(User::getName)
        .toList();
```

The compiler tracks:

```text
User
 ↓
getName()
 ↓
String
```

Therefore:

```text
Stream<User>
     ↓ map()
Stream<String>
     ↓ toList()
List<String>
```

This is one reason modern Java APIs rely heavily on Generics.

---

## 28. Common Mistakes

### Mistake 1: Using Raw Collections

Avoid:

```java
List list = new ArrayList();
```

Prefer:

```java
List<String> list = new ArrayList<>();
```

---

### Mistake 2: Assuming Generic Types Are Covariant

This is invalid:

```java
List<Integer> integers = new ArrayList<>();

List<Number> numbers = integers; // ❌
```

Use an appropriate wildcard when the API requires covariance:

```java
List<? extends Number> numbers = integers;
```

---

### Mistake 3: Ignoring Unchecked Warnings

Do not automatically suppress:

```java
@SuppressWarnings("unchecked")
```

First understand why the compiler is warning you.

---

### Mistake 4: Excessive Casting

If you repeatedly write:

```java
(String) value
```

consider whether a generic API could preserve the type instead.

---

### Mistake 5: Using `Object` Everywhere

This:

```java
Object process(Object value)
```

usually provides less compile-time information than:

```java
<T> T process(T value)
```

when the operation is genuinely generic.

---

## 29. Interview Questions

### SDE-1

#### Q1. What is type safety?

Type safety means that values are used according to their expected types, preventing invalid type operations.

In Java, Generics provide compile-time type safety for many common scenarios.

---

#### Q2. How do Generics improve type safety?

Generics allow the compiler to know the expected type.

```java
List<String> names = new ArrayList<>();

names.add(100); // ❌
```

The invalid operation is detected during compilation.

---

#### Q3. Why don't we need casts when retrieving from a generic collection?

Because the compiler already knows the collection's element type.

```java
List<String> names = new ArrayList<>();

String name = names.get(0);
```

The return type of `get()` is known to be `String`.

---

#### Q4. What happens when you use a raw type?

You lose many of the compile-time type-safety guarantees of Generics and may receive unchecked warnings.

---

#### Q5. What exception commonly results from incorrect casting?

```text
ClassCastException
```

---

### SDE-2

#### Q6. Why is `List<Integer>` not a subtype of `List<Number>`?

Because Java Generics are invariant.

Allowing this assignment could allow a `Double` to be inserted into a `List<Integer>` through a `List<Number>` reference.

---

#### Q7. How do wildcards preserve type safety?

Wildcards restrict what operations are allowed.

For example:

```java
List<? extends Number>
```

allows reading values as `Number`, while preventing arbitrary insertion of specific numeric types.

---

#### Q8. What is heap pollution?

Heap pollution occurs when a parameterized variable refers to an object that is not actually of the expected parameterized type.

It can occur through raw types and unchecked operations.

---

#### Q9. Why are raw types dangerous?

Example:

```java
List<String> strings = new ArrayList<>();

List raw = strings;
raw.add(100);
```

The raw reference bypasses the generic type check and can introduce an incompatible value.

---

#### Q10. Why are Generics generally safer than `Object`?

Generics preserve type information across APIs.

Instead of:

```java
Object get();
```

we can use:

```java
T get();
```

The compiler then tracks the actual type.

---

#### Q11. Does Java Generics guarantee complete runtime type safety?

No.

Raw types, unchecked casts, reflection, legacy APIs, and other mechanisms can bypass compile-time guarantees.

---

### SDE-3

#### Q12. Is Java Generics type-safe despite type erasure?

Yes, to a large extent.

Type erasure happens at runtime, but generic type checking occurs at compile time.

The compiler verifies compatible types before generating bytecode.

However, unsafe operations can bypass these guarantees.

---

#### Q13. Explain how Generics prevent `ClassCastException`.

Without Generics:

```java
List list = new ArrayList();
list.add(100);

String value = (String) list.get(0);
```

The compiler cannot determine that the value is incorrect.

With Generics:

```java
List<String> list = new ArrayList<>();

list.add(100); // ❌
```

The compiler rejects the invalid operation before runtime.

---

#### Q14. Why does type erasure not completely destroy type safety?

Because Generic type checking happens during compilation.

For:

```java
List<String>
```

the compiler checks that only compatible operations are performed.

After successful compilation, the runtime representation can use erased types while preserving the correctness established by compile-time checks.

---

#### Q15. What is the relationship between Generics, type erasure, and casts?

Conceptually, the compiler can insert casts where necessary after erasure.

For:

```java
String value = list.get(0);
```

the runtime representation may involve an implicit cast to `String`.

The compiler knows that the cast is valid because the Generic type information was checked earlier.

Unsafe raw-type operations can break this assumption and lead to runtime `ClassCastException`.

---

## 30. Mental Model

Think of Generics as a **compile-time contract**.

Without Generics:

```text
Collection
    ↓
Object
    ↓
Cast
    ↓
Possible runtime failure
```

With Generics:

```text
Collection<T>
    ↓
Compiler knows T
    ↓
Invalid values rejected
    ↓
Less casting
    ↓
Safer code
```

Example:

```text
List<String>
     │
     ├── add(String)     ✅
     ├── add(Integer)    ❌
     │
     └── get() → String
```

The compiler becomes an active participant in maintaining the type contract.

---

## 31. Compiler Perspective

Consider:

```java
List<String> names = new ArrayList<>();
```

When compiling:

```java
names.add("Pintu");
```

the compiler knows that the `add()` operation requires a `String`.

Therefore:

```java
names.add(100);
```

is rejected.

For:

```java
String name = names.get(0);
```

the compiler knows the expression has type `String`.

Conceptually, after type erasure, collection operations work with erased types such as `Object`, with compiler-generated casts inserted where required.

The important sequence is:

```text
Source Code
    ↓
Generic Type Checking
    ↓
Type Inference
    ↓
Compile-Time Validation
    ↓
Type Erasure
    ↓
Bytecode
    ↓
Runtime
```

This explains why Generics provide compile-time safety even though Java does not have fully reified generic types.

---

## 32. Common Interview Trap

Consider:

```java
List<String> strings = new ArrayList<>();

List<?> unknown = strings;
```

This is valid.

But:

```java
unknown.add("Hello"); // ❌
```

Why?

Because `?` means:

```text
Some unknown type
```

The compiler does not know whether that type is:

```text
String
Integer
User
...
```

Therefore, it cannot safely allow arbitrary values to be inserted.

However:

```java
Object value = unknown.get(0);
```

is safe because every Java reference type is an `Object`.

This illustrates an important principle:

> **Type safety often comes from restricting what the compiler allows you to do.**

---

## 33. Key Takeaways

1. Type safety means values are used according to their expected types.
2. Java Generics provide strong compile-time type safety.
3. Generics catch many invalid operations before runtime.
4. Generic collections eliminate many explicit casts.
5. Raw types weaken type safety.
6. Unchecked casts can bypass compile-time guarantees.
7. Heap pollution can result from unsafe Generic usage.
8. Java Generics are invariant.
9. Wildcards provide controlled flexibility while preserving type constraints.
10. Bounds allow APIs to enforce additional type requirements.
11. `Object` is less type-safe than an appropriately designed generic API.
12. Type erasure removes most generic type information at runtime.
13. Type checking happens before erasure.
14. Generic APIs make contracts explicit and easier to maintain.
15. Generics significantly reduce the likelihood of runtime `ClassCastException`.
16. Type safety is a major reason Java Collections rely heavily on Generics.
17. Streams, Optional, Maps, Repositories, Caches, and other APIs use Generics to preserve type relationships.

---

## 34. Quick Revision

### Without Generics

```java
List list = new ArrayList();

list.add("Java");

String value = (String) list.get(0);
```

Problems:

```text
❌ Explicit casts
❌ Runtime ClassCastException possible
❌ Weak API contract
❌ Compiler has less type information
```

### With Generics

```java
List<String> list = new ArrayList<>();

list.add("Java");

String value = list.get(0);
```

Benefits:

```text
✅ Compile-time checking
✅ No explicit cast
✅ Stronger API contract
✅ Better IDE support
✅ Fewer runtime type errors
```

### Core Relationship

```text
Generics
   ↓
Compile-time type information
   ↓
Type checking
   ↓
Fewer invalid operations
   ↓
Better type safety
```

### Important Terms

```text
Type Safety
Compile-Time Checking
Raw Types
Unchecked Operations
Heap Pollution
ClassCastException
Invariance
Wildcards
Type Erasure
Generic API
```

## 35. Related Topics

* [What Are Generics](01-What-Are-Generics.md)
* [Why Generics](02-Why-Generics.md)
* [Type Parameters](03-Type-Parameters.md)
* [Generic Classes](04-Generic-Classes.md)
* [Generic Interfaces](05-Generic-Interfaces.md)
* [Generic Methods](06-Generic-Methods.md)
* [Generic Constructors](07-Generic-Constructors.md)
* [Multiple Type Parameters](08-Multiple-Type-Parameters.md)
* [Upper-Bounded Type Parameters](../02-Bounds/01-Upper-Bounded-Type-Parameters.md)
* [Unbounded Wildcards](../03-Wildcards/02-Unbounded-Wildcards.md)
* [Invariance](../04-Generics-and-Inheritance/01-Invariance.md)
* [Type Erasure](../05-Type-Erasure/01-What-is-Type-Erasure.md)
* [Heap Pollution](../05-Type-Erasure/05-Heap-Pollution.md)

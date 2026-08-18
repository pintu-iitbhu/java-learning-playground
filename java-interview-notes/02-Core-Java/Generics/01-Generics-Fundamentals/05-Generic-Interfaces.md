# Generic Interfaces in Java

## 1. Overview

A **Generic Interface** is an interface that declares one or more type parameters.

It allows the interface to define a reusable contract while leaving one or more types unspecified until the interface is implemented or used.

Basic syntax:

```java
interface InterfaceName<T> {

    T get();

    void set(T value);
}
```

Example:

```java
interface Repository<T> {

    T findById(long id);

    void save(T entity);
}
```

The same interface can represent repositories for different domain types:

```java
Repository<User>
Repository<Order>
Repository<Payment>
```

The core idea is:

> **A Generic Interface defines a type-safe contract that can work with different types.**

---

# 2. Why Use Generic Interfaces?

Without Generics, an interface may have to use `Object`.

```java
interface Repository {

    Object findById(long id);

    void save(Object entity);
}
```

This loses type information.

A caller may need to cast:

```java
User user = (User) repository.findById(10);
```

And the interface allows unrelated objects:

```java
repository.save(new User());
repository.save("Invalid");
repository.save(100);
```

With Generics:

```java
interface Repository<T> {

    T findById(long id);

    void save(T entity);
}
```

Now:

```java
Repository<User> repository;
```

means:

```text
findById() → User
save()     → User
```

The compiler can enforce the relationship.

---

# 3. Basic Generic Interface Syntax

The syntax is:

```java
interface InterfaceName<T> {
}
```

Example:

```java
interface Container<T> {

    T get();

    void set(T value);
}
```

Here:

```text
Container
    ↓
Generic Interface

T
    ↓
Type Parameter
```

The type parameter can be used in:

* Method parameters
* Method return types
* Fields declared in the interface
* Nested types
* Other type declarations inside the interface

---

# 4. Implementing a Generic Interface

A class can implement a Generic Interface by specifying the type argument.

```java
interface Repository<T> {

    T findById(long id);

    void save(T entity);
}
```

Implementation:

```java
class UserRepository implements Repository<User> {

    @Override
    public User findById(long id) {
        return null;
    }

    @Override
    public void save(User user) {
        // ...
    }
}
```

The mapping is:

```text
Repository<T>
      ↓
Repository<User>
      ↓
T = User
```

Therefore the implementation must satisfy:

```text
findById() → User
save()     → User
```

---

# 5. Generic Interface with `String`

Consider:

```java
interface Processor<T> {

    T process(T input);
}
```

Implementation:

```java
class StringProcessor implements Processor<String> {

    @Override
    public String process(String input) {
        return input.toUpperCase();
    }
}
```

Usage:

```java
Processor<String> processor =
        new StringProcessor();

String result = processor.process("java");
```

The interface contract guarantees:

```text
input  → String
output → String
```

---

# 6. Generic Interface with `Integer`

The same interface can be implemented for another type:

```java
class IntegerProcessor implements Processor<Integer> {

    @Override
    public Integer process(Integer input) {
        return input * 2;
    }
}
```

Now:

```java
Processor<Integer> processor =
        new IntegerProcessor();

Integer result = processor.process(10);
```

The interface itself did not change.

Only the type argument changed.

---

# 7. Fixing the Type Parameter

When a non-generic class implements a Generic Interface, it can **fix** the type parameter.

```java
interface Repository<T> {
    T findById(long id);
}

class UserRepository
        implements Repository<User> {
}
```

Here:

```text
Repository<T>
      ↓
Repository<User>
      ↓
T = User
```

The implementing class is no longer generic.

It has committed to `User`.

This is useful when the implementation is specifically designed for one domain type.

---

# 8. Preserving the Type Parameter

A class can remain generic instead of fixing the type.

```java
interface Repository<T> {

    T findById(long id);

    void save(T entity);
}
```

Generic implementation:

```java
class InMemoryRepository<T>
        implements Repository<T> {

    @Override
    public T findById(long id) {
        return null;
    }

    @Override
    public void save(T entity) {
        // ...
    }
}
```

Now:

```java
Repository<User> users =
        new InMemoryRepository<>();

Repository<Order> orders =
        new InMemoryRepository<>();
```

The mapping is:

```text
InMemoryRepository<T>
        ↓
Repository<T>
```

The actual type is supplied later.

---

# 9. Fixed vs Preserved Type Parameter

Compare these two designs.

### Fixed

```java
class UserRepository
        implements Repository<User> {
}
```

Meaning:

```text
UserRepository
      ↓
Repository<User>
```

Only `User` is supported.

### Preserved

```java
class InMemoryRepository<T>
        implements Repository<T> {
}
```

Meaning:

```text
InMemoryRepository<T>
      ↓
Repository<T>
```

It can support different types.

For example:

```java
InMemoryRepository<User>
InMemoryRepository<Order>
InMemoryRepository<Payment>
```

---

# 10. Generic Interface with Multiple Type Parameters

An interface can declare multiple type parameters.

```java
interface Repository<T, ID> {

    T findById(ID id);

    void save(T entity);

    void delete(ID id);
}
```

For:

```java
Repository<User, Long>
```

the mapping is:

```text
T  → User
ID → Long
```

Therefore:

```text
findById(Long) → User
save(User)
delete(Long)
```

This is a common pattern in real-world backend APIs.

---

# 11. Generic Repository Example

A more complete example:

```java
interface Repository<T, ID> {

    T findById(ID id);

    void save(T entity);

    void update(T entity);

    void deleteById(ID id);

    boolean existsById(ID id);
}
```

A User implementation:

```java
class UserRepository
        implements Repository<User, Long> {

    @Override
    public User findById(Long id) {
        return null;
    }

    @Override
    public void save(User user) {
        // ...
    }

    @Override
    public void update(User user) {
        // ...
    }

    @Override
    public void deleteById(Long id) {
        // ...
    }

    @Override
    public boolean existsById(Long id) {
        return false;
    }
}
```

The Generic Interface has allowed us to define a reusable repository contract.

---

# 12. Generic Interface Inheritance

A Generic Interface can extend another Generic Interface.

```java
interface Repository<T> {

    T findById(long id);
}
```

Then:

```java
interface UserRepository
        extends Repository<User> {

    List<User> findActiveUsers();
}
```

Here:

```text
Repository<T>
      ↓
Repository<User>
      ↓
UserRepository
```

The type parameter is fixed at the child interface level.

---

# 13. Preserving Type Parameters During Interface Inheritance

A child interface can preserve the type parameter.

```java
interface Repository<T> {

    T findById(long id);
}
```

Then:

```java
interface ReadRepository<T>
        extends Repository<T> {

    List<T> findAll();
}
```

The relationship is:

```text
ReadRepository<T>
       ↓
Repository<T>
```

Usage:

```java
ReadRepository<User> repository;
```

means:

```text
T = User
```

in both interfaces.

---

# 14. Multiple Type Parameters in Inheritance

Consider:

```java
interface Repository<T, ID> {

    T findById(ID id);
}
```

A child interface can preserve both:

```java
interface ReadRepository<T, ID>
        extends Repository<T, ID> {

    List<T> findAll();
}
```

Usage:

```java
ReadRepository<User, Long> repository;
```

The mappings are:

```text
T  → User
ID → Long
```

---

# 15. Fixing One Parameter and Preserving Another

A child interface can partially specialize a Generic Interface.

```java
interface Repository<T, ID> {

    T findById(ID id);
}
```

Then:

```java
interface UserRepository<ID>
        extends Repository<User, ID> {
}
```

Here:

```text
Repository<T, ID>
        ↓
T  = User
ID = ID
```

Therefore:

```java
UserRepository<Long>
```

means:

```text
T  → User
ID → Long
```

This is a powerful Generic design technique.

---

# 16. Implementing a Generic Interface Through a Generic Class

Example:

```java
interface Repository<T> {

    T findById(long id);
}
```

Generic implementation:

```java
class DatabaseRepository<T>
        implements Repository<T> {

    @Override
    public T findById(long id) {
        return null;
    }
}
```

Usage:

```java
Repository<User> users =
        new DatabaseRepository<>();

Repository<Order> orders =
        new DatabaseRepository<>();
```

The implementation remains reusable.

---

# 17. Generic Interface and Type Safety

Consider:

```java
interface Processor<T> {

    T process(T input);
}
```

Then:

```java
Processor<String> processor =
        new StringProcessor();
```

The compiler knows:

```text
process(String) → String
```

Therefore:

```java
processor.process("Java");
```

is valid.

But:

```java
processor.process(100);
```

is rejected at compile time.

This is the main advantage of Generic Interfaces over interfaces using `Object`.

---

# 18. Generic Interface vs Interface Using Object

### Non-Generic

```java
interface Processor {

    Object process(Object input);
}
```

Implementation:

```java
class StringProcessor
        implements Processor {

    @Override
    public Object process(Object input) {
        return input.toString();
    }
}
```

Caller:

```java
String result =
        (String) processor.process("Java");
```

The API does not communicate the relationship clearly.

### Generic

```java
interface Processor<T> {

    T process(T input);
}
```

Implementation:

```java
class StringProcessor
        implements Processor<String> {

    @Override
    public String process(String input) {
        return input.toUpperCase();
    }
}
```

Caller:

```java
String result =
        processor.process("Java");
```

No explicit cast is needed.

---

# 19. Generic Functional Interfaces

Many functional interfaces in Java are Generic Interfaces.

For example:

```java
@FunctionalInterface
interface Function<T, R> {

    R apply(T t);
}
```

Here:

```text
T → input type
R → result type
```

Usage:

```java
Function<String, Integer> lengthFunction =
        text -> text.length();
```

The mapping is:

```text
T → String
R → Integer
```

Therefore:

```text
String → Integer
```

This is a real-world example of multiple type parameters creating a type relationship.

---

# 20. Generic Comparator

Another important Java interface:

```java
interface Comparator<T> {

    int compare(T first, T second);
}
```

Usage:

```java
Comparator<User> comparator =
        (first, second) ->
                Long.compare(first.getId(), second.getId());
```

The Generic Interface tells us:

```text
compare(User, User) → int
```

No casts are required.

---

# 21. Generic Comparable

`Comparable` is another important Generic Interface.

Conceptually:

```java
interface Comparable<T> {

    int compareTo(T other);
}
```

A class can implement:

```java
class User implements Comparable<User> {

    @Override
    public int compareTo(User other) {
        return Long.compare(
                this.id,
                other.id
        );
    }
}
```

The Generic parameter establishes the relationship:

```text
User
  ↓
compareTo(User)
```

---

# 22. Generic Interface and Default Methods

A Generic Interface can contain default methods that use its type parameter.

```java
interface Repository<T> {

    T findById(long id);

    default void log(T entity) {
        System.out.println(entity);
    }
}
```

Implementation:

```java
class UserRepository
        implements Repository<User> {

    @Override
    public User findById(long id) {
        return null;
    }
}
```

For `UserRepository`, the default method effectively works with:

```text
log(User)
```

---

# 23. Generic Interface and Static Methods

A static method in a Generic Interface cannot directly use the interface's type parameter.

For example:

```java
interface Repository<T> {

    // static T create(); // ❌
}
```

The reason is similar to static members in Generic Classes.

The interface's type parameter belongs to the parameterized type context, while static members belong to the interface itself.

However, a static method can declare its own type parameter:

```java
interface Utility {

    static <T> T identity(T value) {
        return value;
    }
}
```

Usage:

```java
String text = Utility.identity("Java");

Integer number = Utility.identity(100);
```

---

# 24. Generic Interface with Bounded Type Parameters

A Generic Interface can restrict its type parameter.

```java
interface NumericProcessor<T extends Number> {

    double process(T value);
}
```

Implementation:

```java
class IntegerProcessor
        implements NumericProcessor<Integer> {

    @Override
    public double process(Integer value) {
        return value.doubleValue();
    }
}
```

The bound guarantees that `T` is a `Number`.

---

# 25. Multiple Bounds in Generic Interfaces

An interface can declare multiple bounds.

```java
interface Processor<T extends Number & Comparable<T>> {

    T process(T value);
}
```

Here:

```text
T must:
    ↓
extend Number
AND
implement Comparable<T>
```

This allows the interface contract to rely on capabilities provided by both bounds.

---

# 26. Generic Interface with Recursive Type Relationships

Consider:

```java
interface Comparable<T> {

    int compareTo(T other);
}
```

A class can implement:

```java
class User implements Comparable<User> {

    @Override
    public int compareTo(User other) {
        return 0;
    }
}
```

The type parameter creates a relationship between the implementing type and the parameter of `compareTo()`.

This pattern becomes more important in advanced concepts such as:

```text
Recursive Generics
F-Bounded Polymorphism
Self-referential Types
```

---

# 27. Generic Interface as an Abstraction Boundary

Generic Interfaces are especially useful when separating:

```text
Implementation
      from
Type-specific behavior
```

For example:

```java
interface Serializer<T> {

    byte[] serialize(T value);

    T deserialize(byte[] data);
}
```

Implementations:

```java
class UserSerializer
        implements Serializer<User> {
}
```

and:

```java
class PaymentSerializer
        implements Serializer<Payment> {
}
```

The interface defines the common contract.

The type parameter defines the data type.

---

# 28. Generic Handler Pattern

A useful backend pattern:

```java
interface Handler<T> {

    void handle(T event);
}
```

Implementations:

```java
class PaymentHandler
        implements Handler<PaymentCompleted> {

    @Override
    public void handle(PaymentCompleted event) {
        // ...
    }
}
```

Another:

```java
class UserHandler
        implements Handler<UserCreated> {

    @Override
    public void handle(UserCreated event) {
        // ...
    }
}
```

The Generic Interface provides a common abstraction for different event handlers.

---

# 29. Generic Factory Interface

Example:

```java
interface Factory<T> {

    T create();
}
```

Implementation:

```java
class UserFactory
        implements Factory<User> {

    @Override
    public User create() {
        return new User();
    }
}
```

Another:

```java
class PaymentFactory
        implements Factory<Payment> {

    @Override
    public Payment create() {
        return new Payment();
    }
}
```

This demonstrates how Generics can make design patterns type-safe.

---

# 30. Generic Interface with Two Different Type Roles

Consider:

```java
interface Converter<S, T> {

    T convert(S source);
}
```

Here:

```text
S → source/input type
T → target/output type
```

Example:

```java
Converter<String, Integer> converter =
        text -> Integer.parseInt(text);
```

The relationship is:

```text
String → Integer
```

Another implementation:

```java
Converter<User, UserDto>
```

means:

```text
User → UserDto
```

This pattern appears frequently in backend systems.

---

# 31. Generic Interface and Dependency Injection

Generic interfaces work well with dependency injection.

For example:

```java
interface Repository<T, ID> {

    T findById(ID id);
}
```

Then:

```java
class UserService {

    private final Repository<User, Long> repository;

    public UserService(
            Repository<User, Long> repository
    ) {
        this.repository = repository;
    }
}
```

The service now depends on a strongly typed abstraction:

```text
Repository<User, Long>
```

rather than:

```text
Repository
```

or:

```text
Repository<Object, Object>
```

This improves compile-time safety and makes the dependency contract explicit.

---

# 32. Generic Interfaces and Microservice Code

Generic abstractions are useful for common infrastructure in backend systems.

Examples:

```text
Serializer<T>
Deserializer<T>
Repository<T, ID>
Cache<K, V>
Handler<T>
Validator<T>
Mapper<S, T>
Converter<S, T>
Factory<T>
Processor<T>
```

For example:

```java
interface Mapper<S, T> {

    T map(S source);
}
```

Then:

```java
Mapper<User, UserDto>
```

represents:

```text
User → UserDto
```

while:

```java
Mapper<Payment, PaymentDto>
```

represents:

```text
Payment → PaymentDto
```

The infrastructure is reusable while preserving the type relationship.

---

# 33. Generic Interface and Inheritance

Generic interfaces can participate in complex inheritance hierarchies.

Example:

```java
interface Entity {
}

interface Repository<T extends Entity> {

    T findById(long id);
}
```

Then:

```java
interface UserRepository
        extends Repository<User> {
}
```

The bound ensures:

```text
T must be an Entity
```

and the child interface specializes it to:

```text
T = User
```

This technique is common in strongly typed framework APIs.

---

# 34. Generic Interface and Raw Types

You can technically use a Generic Interface as a raw type:

```java
Repository repository;
```

but this loses Generic type information.

For example:

```java
Repository repository = new UserRepository();
```

The compiler can no longer provide the same level of type checking.

Prefer:

```java
Repository<User, Long> repository =
        new UserRepository();
```

Raw Generic Interfaces should generally only appear when dealing with legacy code.

---

# 35. Generic Interface and Wildcards

A Generic Interface can be referenced using wildcards.

For example:

```java
Repository<?>
```

means:

> A Repository of some unknown type.

An upper bounded wildcard:

```java
Repository<? extends Entity>
```

means:

> A Repository whose type is some subtype of `Entity`.

A lower bounded wildcard:

```java
Repository<? super User>
```

means:

> A Repository whose type is `User` or a supertype of `User`.

Wildcards will be covered in detail later.

---

# 36. Generic Interface vs Generic Class

Both can parameterize types, but they serve different design purposes.

### Generic Class

Usually represents:

```text
State + behavior
```

Example:

```java
class Cache<K, V> {
}
```

### Generic Interface

Usually represents:

```text
Contract / capability
```

Example:

```java
interface Repository<T, ID> {
}
```

A common design is:

```text
Generic Interface
        ↓
defines contract
        ↓
Generic Class
        ↓
provides implementation
```

For example:

```java
interface Repository<T, ID> {
    T findById(ID id);
}
```

```java
class InMemoryRepository<T, ID>
        implements Repository<T, ID> {
}
```

---

# 37. Generic Interface Design Principle

A useful rule:

> **Use a Generic Interface when the type relationship is part of the contract.**

For example:

```java
interface Converter<S, T> {

    T convert(S source);
}
```

The contract explicitly states:

```text
Input  → S
Output → T
```

This is stronger than:

```java
interface Converter {

    Object convert(Object source);
}
```

because the Generic version allows the compiler to verify the relationship.

---

# 38. SDE-1 Interview Questions

### Q1. What is a Generic Interface?

An interface that declares one or more type parameters.

```java
interface Repository<T> {
}
```

---

### Q2. Why use Generic Interfaces?

To:

* Provide type-safe contracts.
* Avoid explicit casts.
* Improve API readability.
* Reuse interfaces for different types.
* Establish relationships between input and output types.

---

### Q3. How do you implement a Generic Interface?

```java
interface Repository<T> {
}

class UserRepository
        implements Repository<User> {
}
```

---

### Q4. Can an interface have multiple type parameters?

Yes.

```java
interface Repository<T, ID> {
}
```

---

### Q5. Can a class remain generic when implementing a Generic Interface?

Yes.

```java
class RepositoryImpl<T>
        implements Repository<T> {
}
```

---

# 39. SDE-2 Interview Questions

### Q1. What is the difference between fixing and preserving a type parameter?

Fixing:

```java
class UserRepository
        implements Repository<User> {
}
```

The type is fixed to `User`.

Preserving:

```java
class RepositoryImpl<T>
        implements Repository<T> {
}
```

The type remains generic.

---

### Q2. Can a child interface partially specialize a Generic Interface?

Yes.

```java
interface Repository<T, ID> {
}

interface UserRepository<ID>
        extends Repository<User, ID> {
}
```

`T` is fixed to `User`, while `ID` remains generic.

---

### Q3. Can Generic Interfaces have static methods using their type parameter?

No.

The interface's class-level type parameter cannot be directly used by static members.

A static method can declare its own type parameter.

---

### Q4. How does `Function<T, R>` use Generics?

It establishes:

```text
T → input type
R → output type
```

Example:

```java
Function<String, Integer>
```

means:

```text
String → Integer
```

---

### Q5. Why is `Repository<T, ID>` better than `Repository` returning `Object`?

Because the Generic version preserves the relationships between:

```text
entity type
+
identifier type
+
method parameters
+
return types
```

and allows compile-time verification.

---

# 40. SDE-3 Interview Questions

At SDE-3 level, you should be comfortable discussing:

1. Generic interface inheritance.
2. Partial specialization of type parameters.
3. Generic interfaces with recursive bounds.
4. Generic interfaces and type erasure.
5. Generic interfaces and bridge methods.
6. Generic interfaces and wildcard variance.
7. Generic interfaces and API evolution.
8. Generic interfaces in dependency injection.
9. Designing reusable type-safe infrastructure.
10. Generic interfaces in functional programming.
11. Generic interfaces with multiple type relationships.
12. F-bounded Generic interface designs.
13. How Generic interfaces interact with raw types and heap pollution.
14. Why `Function<? super T, ? extends R>` uses variance.
15. How to design a Generic API that is flexible without sacrificing type safety.

---

# 41. Practical Backend Design Example

A useful abstraction for backend services is:

```java
interface Handler<T> {

    void handle(T event);
}
```

Then:

```java
class PaymentHandler
        implements Handler<PaymentCompleted> {

    @Override
    public void handle(PaymentCompleted event) {
        // process payment event
    }
}
```

And:

```java
class UserHandler
        implements Handler<UserCreated> {

    @Override
    public void handle(UserCreated event) {
        // process user event
    }
}
```

The infrastructure can work with:

```text
Handler<T>
```

without knowing every possible event type.

This is a good example of **Generics + Interface-based design + Event-driven architecture**.

---

# 42. Mental Model

Think of a Generic Interface as a **type-safe contract template**.

```text
                 Repository<T, ID>
                        │
             ┌──────────┴──────────┐
             ↓                     ↓
          T = User              T = Order
          ID = Long             ID = UUID
             │                     │
             ↓                     ↓
    Repository<User,Long>   Repository<Order,UUID>
```

Or:

```text
                 Converter<S, T>
                        │
                        ↓
                 S → source
                 T → target
                        │
              ┌─────────┴─────────┐
              ↓                   ↓
       String → Integer      User → UserDto
```

The key idea is:

> **A Generic Interface expresses a reusable contract while preserving the relationship between types.**

---

# 43. Generic Interface Checklist

When designing a Generic Interface, ask:

```text
1. What type varies?

2. Does that type belong in the interface contract?

3. Is there more than one independent type?

4. Should the type be fixed by implementations?

5. Should implementations remain generic?

6. Can the type relationship be expressed with T, K, V, S, R, etc.?

7. Should the type have a bound?

8. Would a wildcard provide better flexibility?

9. Does the interface need to establish an input/output relationship?

10. Will the interface be used as a dependency abstraction?
```

---

# 44. Key Takeaways

```text
1. A Generic Interface declares one or more type parameters.

2. Generic Interfaces provide reusable, type-safe contracts.

3. An implementation can fix a type parameter.

4. An implementation can preserve the type parameter.

5. Generic Interfaces can have multiple type parameters.

6. Generic Interfaces can extend other Generic Interfaces.

7. Child interfaces can preserve or specialize type parameters.

8. Type parameters can be partially specialized.

9. Generic Interfaces can use bounded type parameters.

10. Functional interfaces such as Function and Comparator
    are Generic Interfaces.

11. Generic Interfaces are useful for repositories, handlers,
    serializers, converters, factories, and processors.

12. Generic Interfaces are especially useful at abstraction boundaries.

13. Generic Interfaces can establish relationships between
    input and output types.

14. Static members cannot directly use an interface's type parameter.

15. Raw Generic Interfaces lose compile-time type information.

16. Generic Interfaces can be combined with inheritance and wildcards.

17. Good Generic Interface design expresses meaningful type relationships
    without unnecessarily complicating the API.
```

---

# 45. Quick Revision

### Generic Interface

```java
interface Repository<T> {
    T findById(long id);
}
```

### Fixed Type

```java
class UserRepository
        implements Repository<User> {
}
```

### Preserved Type

```java
class RepositoryImpl<T>
        implements Repository<T> {
}
```

### Multiple Parameters

```java
interface Repository<T, ID> {
    T findById(ID id);
}
```

### Partial Specialization

```java
interface UserRepository<ID>
        extends Repository<User, ID> {
}
```

### Input → Output Relationship

```java
interface Converter<S, T> {
    T convert(S source);
}
```

### Functional Interface

```java
Function<String, Integer>
```

means:

```text
String → Integer
```

### Backend Pattern

```java
interface Handler<T> {
    void handle(T event);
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
├── 05-Generic-Interfaces.md
└── 06-Generic-Methods.md
```

The next topic is **Generic Methods**. This is especially important for interviews because it introduces method-level type parameters, type inference, explicit type witnesses, multiple type parameters, bounded generic methods, generic methods inside generic/non-generic classes, and the difference between `<T>` and `<?>`.

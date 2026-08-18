# Runtime Limitations of Generics

## 1. Definition

Java Generics provide **compile-time type safety**, but they have several important limitations at runtime because Java implements Generics primarily through **type erasure**.

At runtime, the JVM generally does not know the concrete generic type arguments used by a parameterized type.

For example:

```java
List<String> names = new ArrayList<>();
List<Integer> numbers = new ArrayList<>();
```

At compile time:

```text
List<String> ≠ List<Integer>
```

But at runtime, both are instances of:

```text
ArrayList
```

This leads to several limitations involving:

* Runtime type checks
* `instanceof`
* Generic arrays
* `new T()`
* Static members
* Generic exceptions
* Method overloading
* Reflection
* Runtime type information

> **Key idea:** Java Generics are primarily a compile-time feature. Type erasure means many generic type arguments are not available as normal runtime type information.

---

## 2. Why Do Runtime Limitations Exist?

Consider:

```java
List<String> names = new ArrayList<>();
```

The compiler knows:

```text
names → List<String>
```

But after erasure, the runtime fundamentally works with:

```text
List
```

The JVM does not create separate runtime classes such as:

```text
ListOfString
ListOfInteger
ListOfUser
```

Instead:

```text
List<String>
List<Integer>
List<User>
        ↓
      List
```

This design provides compatibility with Java's existing runtime and binary ecosystem, but it limits what can be known about generic types at runtime.

---

## 3. Runtime Type Information

A normal runtime type check can identify the class:

```java
List<String> names = new ArrayList<>();

System.out.println(names instanceof ArrayList);
```

This is valid.

The runtime knows the object is an:

```text
ArrayList
```

However, the runtime generally cannot determine that the object is specifically:

```text
ArrayList<String>
```

instead of:

```text
ArrayList<Integer>
```

because the type argument is erased from normal runtime type identity.

---

## 4. Limitation 1 — Cannot Use `instanceof` With Parameterized Types

This is illegal:

```java
if (value instanceof List<String>) {
    // ...
}
```

The compiler rejects it because `List<String>` is not reifiable.

The following is valid:

```java
if (value instanceof List<?>) {
    // ...
}
```

Why?

Because:

```text
List<String>
```

requires knowledge of the element type, while:

```text
List<?>
```

only asks whether the object is a `List` of some unknown type.

### Mental Model

```text
instanceof List<String>
        ↓
Need runtime knowledge of String
        ↓
Not available normally
        ↓
❌

instanceof List<?>
        ↓
Only need to know "is this a List?"
        ↓
Available
        ↓
✅
```

---

## 5. Limitation 2 — Cannot Create `new T()`

Consider:

```java
class Factory<T> {

    public T create() {
        return new T();
    }
}
```

This is illegal.

The compiler does not know what concrete class `T` represents at runtime.

For example:

```text
T = String
T = User
T = Order
T = Integer
```

The JVM cannot simply execute:

```text
new T()
```

because `T` is not a concrete runtime class.

---

## 6. How to Work Around `new T()`

A common solution is to provide a `Class<T>`:

```java
class Factory<T> {

    private final Class<T> type;

    Factory(Class<T> type) {
        this.type = type;
    }

    public T create() throws Exception {
        return type.getDeclaredConstructor().newInstance();
    }
}
```

Usage:

```java
Factory<User> factory = new Factory<>(User.class);

User user = factory.create();
```

Now the runtime has explicit type information:

```text
User.class
    ↓
Runtime Class object
    ↓
Create User
```

This pattern is commonly called **passing a type token** or using a **class token**.

---

## 7. Limitation 3 — Cannot Create Generic Arrays Directly

This is illegal:

```java
class Box<T> {

    T[] values = new T[10];
}
```

The problem is that the runtime component type of `T` is not available in the required form.

Compare:

```java
String[] strings = new String[10];
```

The runtime knows:

```text
String[]
```

But:

```java
new T[10]
```

does not provide a concrete runtime component type.

### Example

```text
T = String
```

would require:

```text
String[]
```

while:

```text
T = Integer
```

would require:

```text
Integer[]
```

The compiler cannot generate one runtime array creation expression that dynamically changes its component type based only on erased `T`.

---

## 8. Limitation 4 — Generic Arrays Are Problematic

This is also illegal:

```java
List<String>[] lists = new List<String>[10];
```

Why?

Because arrays are **reified**, while generic type arguments are generally **erased**.

At runtime:

```text
List<String>[]
```

would effectively need to behave like:

```text
List[]
```

This mismatch can lead to heap pollution.

Java therefore prevents direct creation of arrays whose component type is a non-reifiable parameterized type.

---

## 9. Limitation 5 — Cannot Determine Generic Type Arguments With `getClass()`

Consider:

```java
List<String> strings = new ArrayList<>();
List<Integer> integers = new ArrayList<>();
```

Now:

```java
System.out.println(
    strings.getClass() == integers.getClass()
);
```

prints:

```text
true
```

Both objects are instances of:

```text
ArrayList
```

The runtime class does not distinguish:

```text
ArrayList<String>
```

from:

```text
ArrayList<Integer>
```

### Important

The following are compile-time types:

```text
List<String>
List<Integer>
```

The runtime class is:

```text
ArrayList
```

---

## 10. Limitation 6 — Cannot Overload Methods Solely by Generic Type Arguments

Consider:

```java
class Processor {

    void process(List<String> values) {
    }

    void process(List<Integer> values) {
    }
}
```

This does not compile.

Why?

After erasure:

```text
process(List<String>)
        ↓
process(List)

process(List<Integer>)
        ↓
process(List)
```

Both methods have the same erased signature.

Therefore, Java cannot distinguish them as overloads.

### Important Rule

Generic type arguments do not participate in the JVM method signature after erasure.

---

## 11. Limitation 7 — Cannot Use Primitive Types as Generic Type Arguments

This is illegal:

```java
List<int> numbers;
```

Generics work with reference types, not primitive types.

Therefore:

```java
List<Integer> numbers;
```

must be used instead.

Java provides wrapper classes:

```text
int     → Integer
long    → Long
double  → Double
boolean → Boolean
char    → Character
byte    → Byte
short   → Short
float   → Float
```

Autoboxing and unboxing make this more convenient:

```java
List<Integer> numbers = new ArrayList<>();

numbers.add(10);      // int → Integer
int value = numbers.get(0); // Integer → int
```

---

## 12. Limitation 8 — Cannot Use Type Parameter in Static Context

Consider:

```java
class Box<T> {

    static T value;
}
```

This is illegal.

Why?

A static member belongs to the class itself, not to a particular parameterization.

Imagine:

```text
Box<String>
Box<Integer>
```

What would:

```java
Box.value
```

mean?

Should it be:

```text
String
```

or:

```text
Integer
```

There is only one static field associated with the `Box` class.

Therefore:

```java
class Box<T> {

    static T value; // ❌
}
```

is not allowed.

---

## 13. Static Methods Can Have Their Own Type Parameters

Although a static member cannot use the class's type parameter, a static method can declare its own type parameter.

Valid:

```java
class Utility<T> {

    public static <R> R identity(R value) {
        return value;
    }
}
```

Here:

```text
T
```

belongs to the class.

But:

```text
R
```

belongs to the static method.

The method can therefore use:

```text
<R>
```

independently of the class's `T`.

---

## 14. Limitation 9 — Cannot Catch Generic Exception Types

This is not allowed:

```java
class MyException<T> extends Exception {
}
```

A generic class cannot directly or indirectly extend `Throwable`.

Therefore:

```java
class MyException<T> extends Exception {
}
```

is illegal.

The reason is related to Java's runtime exception handling and type erasure.

If parameterized exception types were allowed, the runtime would not be able to distinguish:

```text
MyException<String>
```

from:

```text
MyException<Integer>
```

as distinct exception types.

---

## 15. Limitation 10 — Cannot Throw a Type Parameter as a Generic Exception

Consider:

```java
class Utility<T extends Exception> {

    void execute() throws T {
        // ...
    }
}
```

This can be legal in certain generic designs because `T` is used in a `throws` clause.

However, you cannot directly create a generic exception type such as:

```java
class MyException<T> extends Exception {
}
```

The important distinction is:

```text
Generic type parameter used as a bounded exception
        ↓
Possible

Generic class extending Throwable
        ↓
Not allowed
```

---

## 16. Limitation 11 — Cannot Use Generic Type Parameters in Certain Static Contexts

Consider:

```java
class Repository<T> {

    private T value;

    static void print(T value) {
        System.out.println(value);
    }
}
```

This is invalid because `T` belongs to an instance-level class parameterization, while the static method belongs to the class itself.

The correct approach is:

```java
class Repository<T> {

    static <R> void print(R value) {
        System.out.println(value);
    }
}
```

Here `R` belongs to the static method.

---

## 17. Limitation 12 — Generic Type Information Is Not Fully Available Through Normal Reflection

Consider:

```java
List<String> names = new ArrayList<>();
```

At runtime:

```java
names.getClass()
```

returns:

```text
ArrayList.class
```

It does not return something equivalent to:

```text
ArrayList<String>.class
```

There is no such class literal syntax:

```java
ArrayList<String>.class // ❌
```

However, generic metadata can sometimes be inspected through reflection when it is present in class or method declarations.

For example:

```java
class Repository<T> {
}
```

and:

```java
class UserRepository extends Repository<User> {
}
```

Reflection can inspect the generic superclass signature of `UserRepository`.

This is an important distinction:

> **Generic information is erased from normal runtime type identity, but some generic signature metadata can still exist in class files.**

---

## 18. Limitation 13 — Cannot Reliably Recover Generic Type From an Object

Consider:

```java
Object value = new ArrayList<String>();
```

At runtime:

```java
value.getClass()
```

returns:

```text
ArrayList.class
```

You cannot generally ask the object:

```text
"What was your generic type argument?"
```

and expect:

```text
String
```

to be available.

This information is normally not preserved as part of the object's runtime class.

---

## 19. Limitation 14 — Generic Type Parameters Are Not Reified

A **reified type** retains its type information at runtime.

For example:

```text
String
Integer
String[]
```

have runtime type information that can be inspected.

A generic parameterized type such as:

```text
List<String>
```

is not fully reified.

Therefore:

```text
List<String>
```

and:

```text
List<Integer>
```

have the same runtime raw type:

```text
List
```

### Reified vs Non-Reified

| Type                   | Reifiable at Runtime? |
| ---------------------- | --------------------- |
| `String`               | Yes                   |
| `Integer`              | Yes                   |
| `String[]`             | Yes                   |
| `List`                 | Yes                   |
| `List<String>`         | No                    |
| `List<Integer>`        | No                    |
| `Map<String, Integer>` | No                    |
| `T`                    | Generally no          |
| `List<T>`              | No                    |

---

## 20. Limitation 15 — Generic Casts Cannot Always Be Fully Checked

Consider:

```java
Object value = new ArrayList<String>();

List<String> strings = (List<String>) value;
```

The compiler issues an unchecked warning.

At runtime, Java can check:

```text
Is value a List?
```

but cannot normally verify:

```text
Is value specifically a List<String>?
```

because the `String` type argument is erased.

This is why the cast is unchecked.

---

## 21. Limitation 16 — Generic Type Arguments Cannot Be Used in Array Runtime Checks

Consider:

```java
Object[] values = new List<?>[10];
```

This can be created because `List<?>` is reifiable.

But:

```java
Object[] values = new List<String>[10];
```

is illegal.

Similarly:

```java
if (values instanceof List<String>[]) {
}
```

is not generally allowed.

The problem again comes from the mismatch:

```text
Arrays
    ↓
Reified

Generic type arguments
    ↓
Erased
```

---

## 22. Limitation 17 — Type Parameters Cannot Be Used With `class` Literals

This is illegal:

```java
Class<T> clazz = T.class;
```

There is no runtime class literal for a type variable.

Instead, receive the class explicitly:

```java
Class<T> clazz
```

For example:

```java
class Factory<T> {

    private final Class<T> type;

    Factory(Class<T> type) {
        this.type = type;
    }
}
```

Usage:

```java
Factory<String> factory = new Factory<>(String.class);
```

This is another example of using a **type token** to recover runtime type information.

---

## 23. Limitation 18 — Cannot Instantiate Parameterized Types With `new`

This is invalid:

```java
T value = new T();
```

But this is valid:

```java
List<String> names = new ArrayList<>();
```

Why?

Because:

```text
ArrayList
```

is a concrete runtime class.

The generic argument:

```text
String
```

is used for compile-time type checking.

The JVM does not need to instantiate a distinct:

```text
ArrayList<String>
```

class.

---

## 24. Limitation 19 — Generic Varargs Can Cause Heap Pollution

Consider:

```java
static void process(List<String>... values) {
}
```

The parameterized varargs type is non-reifiable.

The compiler can therefore warn:

```text
Possible heap pollution from parameterized vararg type
```

The underlying runtime array cannot preserve the full:

```text
List<String>
```

component type.

This is why:

```java
@SafeVarargs
```

exists for genuinely safe implementations.

---

## 25. Limitation 20 — Runtime Cannot Distinguish Parameterized Instances

Consider:

```java
List<String> strings = new ArrayList<>();
List<Integer> integers = new ArrayList<>();
```

You cannot perform:

```java
strings.getClass() == integers.getClass()
```

and get:

```text
false
```

Instead:

```text
true
```

because both are:

```text
ArrayList
```

This is one of the easiest ways to demonstrate type erasure in an interview.

---

## 26. Workarounds for Runtime Type Information

When an application genuinely needs runtime generic type information, several patterns can be used.

### 1. Pass `Class<T>`

```java
class Factory<T> {

    private final Class<T> type;

    Factory(Class<T> type) {
        this.type = type;
    }
}
```

Usage:

```java
Factory<User> factory = new Factory<>(User.class);
```

---

### 2. Use a Type Token

For simple types:

```java
Class<String>
Class<User>
```

can be enough.

For complex parameterized types, a more expressive type representation is required.

---

### 3. Use Reflection Metadata

When generic types are declared in class signatures, reflection can sometimes recover the generic signature.

Example:

```java
class UserRepository
        extends Repository<User> {
}
```

Reflection can inspect the generic superclass declaration.

---

### 4. Use a Runtime Type Representation

Libraries and frameworks often use abstractions that represent complete generic types at runtime.

A common pattern is:

```text
Type
ParameterizedType
```

from:

```java
java.lang.reflect
```

This allows frameworks to represent information such as:

```text
List<String>
Map<String, User>
```

even though the JVM does not treat them as distinct runtime classes.

---

## 27. Example: Recovering Generic Superclass Information

Consider:

```java
class Repository<T> {
}

class UserRepository extends Repository<User> {
}
```

Reflection can inspect:

```java
Type type =
        UserRepository.class.getGenericSuperclass();
```

The returned type can represent:

```text
Repository<User>
```

This demonstrates an important distinction:

```text
Runtime class identity
        ↓
Repository

Generic declaration metadata
        ↓
Repository<User>
```

The generic information is not part of the runtime class identity, but it can exist in metadata associated with declarations.

---

## 28. Common Mistakes

### Mistake 1: "Generics don't exist at runtime at all."

Oversimplified.

Generic type arguments are generally erased from runtime type identity, but generic signature metadata can remain in class files and can be inspected through reflection.

---

### Mistake 2: "`List<String>` and `List<Integer>` are different runtime types."

Incorrect.

Both are instances of the same runtime class when backed by the same implementation:

```text
ArrayList
```

---

### Mistake 3: "You can use `instanceof List<String>`."

Incorrect.

Use:

```java
value instanceof List<?>
```

when checking for a list without requiring a specific element type.

---

### Mistake 4: "You can instantiate `T` if `T extends Object`."

Incorrect.

```java
new T(); // ❌
```

A bound does not automatically provide a runtime constructor.

---

### Mistake 5: "Reflection can always recover the generic type."

Incorrect.

Reflection can recover generic signature metadata in certain declarations, but it cannot generally recover the type argument from an arbitrary object instance.

---

### Mistake 6: "Arrays and Generics behave the same way."

They do not.

Arrays are reified and covariant:

```java
String[] strings = new String[10];

Object[] objects = strings;
```

Generics are erased and invariant:

```java
List<String> strings = new ArrayList<>();

// List<Object> objects = strings; // ❌
```

Understanding this difference is essential.

---

## 29. Real-World Usage

Runtime limitations influence the design of many Java frameworks and libraries.

### Serialization

A framework may need to know:

```text
List<User>
```

rather than merely:

```text
List
```

because deserialization needs to know what objects to construct.

---

### Dependency Injection

Frameworks may need generic type information to distinguish:

```text
Repository<User>
Repository<Order>
```

even though both have the same raw runtime class.

---

### ORM Frameworks

Generic repositories often use:

```java
Repository<User>
Repository<Order>
```

and may require additional runtime metadata to determine the entity type.

---

### JSON Deserialization

A method like:

```java
<T> T parse(String json)
```

cannot determine `T` solely from the erased type parameter.

The caller may need to provide:

```java
Class<T>
```

or a richer type representation.

---

## 30. Interview Questions

### SDE-1

**Q1. Why can't we use `instanceof List<String>`?**

Because `List<String>` is not reifiable and the runtime does not normally retain `String` as part of the `List` object's runtime type.

---

**Q2. Can we create `new T()`?**

No.

The runtime type represented by `T` is not known in the required form after erasure.

---

**Q3. Can we create `new T[10]`?**

No.

The runtime component type of `T` is not available for array creation.

---

**Q4. Can Generics use primitive types?**

No.

Use wrapper types:

```java
List<Integer>
```

instead of:

```java
List<int>
```

---

### SDE-2

**Q5. Why can't we overload these methods?**

```java
void process(List<String> values)
void process(List<Integer> values)
```

Because both erase to:

```text
process(List)
```

---

**Q6. Why can't a static field use the class type parameter?**

Because static members belong to the class itself, while the type parameter belongs to an instance-level parameterization.

```java
class Box<T> {

    static T value; // ❌
}
```

---

**Q7. How can you instantiate a generic type?**

Pass runtime type information explicitly:

```java
Class<T>
```

Example:

```java
class Factory<T> {

    private final Class<T> type;

    Factory(Class<T> type) {
        this.type = type;
    }
}
```

---

**Q8. What is a reifiable type?**

A type whose runtime representation retains enough information for runtime type checks.

For example:

```text
String
Integer
List
String[]
```

are reifiable.

---

### SDE-3

**Q9. Why did Java choose erased Generics instead of reified Generics?**

A major reason was compatibility with existing Java source, binaries, libraries, and the JVM ecosystem when Generics were introduced.

---

**Q10. How do frameworks recover generic type information if Generics are erased?**

Depending on the use case, frameworks can use:

* Generic signature metadata
* Reflection
* `Class<T>`
* `Type`
* `ParameterizedType`
* Explicit type tokens
* Framework-specific type representations

---

**Q11. Why can reflection sometimes see `List<User>` even though Generics are erased?**

Because generic declarations can retain their generic signature information in class-file metadata.

For example:

```java
class UserRepository
        extends Repository<User> {
}
```

can expose its generic superclass through reflection.

This does not mean the runtime object itself has a distinct `Repository<User>` class.

---

**Q12. Explain the difference between reifiable and non-reifiable types.**

A reifiable type has runtime-representable type information sufficient for normal runtime checks.

A non-reifiable type contains generic information that is erased and therefore cannot be fully checked at runtime.

Example:

```text
Reifiable:
String
List
String[]

Non-reifiable:
List<String>
Map<String, User>
T
List<T>
```

---

**Q13. Why are arrays reified but Generics erased?**

Arrays were part of Java's original runtime type system and retain their component type at runtime.

Generics were added later using type erasure to preserve compatibility with existing Java and JVM code.

This creates important differences:

```text
Arrays
    → Reified
    → Covariant

Generics
    → Erased
    → Invariant
```

---

## 31. Mental Model

The most useful mental model is:

```text
                    JAVA GENERICS
                         |
                         v
                Compile-Time Type
                     Checking
                         |
                         v
                   Type Erasure
                         |
              +----------+----------+
              |                     |
              v                     v
        Type Arguments        Raw Runtime Type
        mostly erased              |
              |                    |
              v                    v
       List<String> ───────────→ List
       List<Integer> ──────────→ List
       List<User> ─────────────→ List
```

Therefore:

```text
Compile time:
List<String> ≠ List<Integer>

Runtime:
List<String> → List
List<Integer> → List
```

---

## 32. Step-by-Step Example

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

And:

```java
Box<String> box = new Box<>();

box.set("Hello");

String value = box.get();
```

### Step 1 — Compile-time type information

The compiler knows:

```text
T = String
```

Therefore:

```text
set(String)
get() → String
```

from the caller's perspective.

---

### Step 2 — Erasure

The class has:

```text
T
```

with no bound.

Therefore:

```text
T → Object
```

Conceptually:

```text
set(Object)
get() → Object
```

---

### Step 3 — Compiler-generated cast

The caller expects:

```text
String
```

so the compiler can conceptually generate:

```java
String value = (String) box.get();
```

---

### Step 4 — Runtime

The JVM executes the erased representation.

There is no separate:

```text
Box<String>
```

runtime class.

The object is simply:

```text
Box
```

---

## 33. Runtime Limitations Summary

| Operation                                          |  Allowed? | Reason                                     |
| -------------------------------------------------- | --------: | ------------------------------------------ |
| `new T()`                                          |         ❌ | Runtime type unavailable                   |
| `new T[10]`                                        |         ❌ | Runtime component type unavailable         |
| `instanceof List<String>`                          |         ❌ | Non-reifiable type                         |
| `instanceof List<?>`                               |         ✅ | Reifiable wildcard type                    |
| `List<int>`                                        |         ❌ | Generics require reference types           |
| `static T value`                                   |         ❌ | Static context has no class type parameter |
| `process(List<String>)` + `process(List<Integer>)` |         ❌ | Same erased signature                      |
| `Class<T>`                                         |         ✅ | Explicit runtime type token                |
| `T.class`                                          |         ❌ | Type variable has no class literal         |
| `List<String>.class`                               |         ❌ | Parameterized class literals do not exist  |
| `List<String>` at compile time                     |         ✅ | Generic type checking                      |
| Reflection on generic declarations                 | Sometimes | Generic metadata can be retained           |

---

## 34. Key Takeaways

* Java Generics primarily provide **compile-time type safety**.
* Type erasure creates important runtime limitations.
* The JVM generally does not distinguish `List<String>` from `List<Integer>` as different runtime classes.
* You cannot normally use:

    * `instanceof List<String>`
    * `new T()`
    * `new T[10]`
    * `T.class`
    * `List<String>.class`
* You cannot create generic classes that extend `Throwable`.
* Generic type parameters cannot be used in static fields.
* Generic type arguments cannot be used to create overloads.
* Generics do not directly support primitive type arguments.
* Arrays are reified, while generic type arguments are generally erased.
* `Class<T>` and type tokens can provide explicit runtime type information.
* Reflection can recover generic metadata from certain declarations.
* Heap pollution and unchecked casts are consequences of crossing the boundary between compile-time generic guarantees and runtime erased types.

The core mental model is:

```text
Generics
   ↓
Compile-Time Type Safety
   ↓
Type Erasure
   ↓
Limited Runtime Type Information
   ↓
Runtime Restrictions
```

---

## 35. Related Topics

* [What Is Type Erasure?](./01-What-is-Type-Erasure.md)
* [Erasure Rules](./02-Erasure-Rules.md)
* [Bounded Type Erasure](./03-Bounded-Type-Erasure.md)
* [Bridge Methods](./04-Bridge-Methods.md)
* [Heap Pollution](./05-Heap-Pollution.md)
* [Generic Arrays](../06-Restrictions/03-No-Generic-Arrays.md)
* [Parameterized `instanceof`](../06-Restrictions/04-No-Parameterized-Instanceof.md)
* [Static Context](../06-Restrictions/05-Static-Context.md)
* [Generic Exceptions](../06-Restrictions/06-Generic-Exceptions.md)
* [Generic Varargs](../06-Restrictions/07-Generic-Varargs.md)

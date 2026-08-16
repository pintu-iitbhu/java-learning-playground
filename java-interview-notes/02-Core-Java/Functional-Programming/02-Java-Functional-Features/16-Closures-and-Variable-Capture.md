# Closures and Variable Capture

## 1. Overview

A **closure** is a function that can access variables from the surrounding scope even after that scope has finished executing.

In Java, lambda expressions can capture variables from their enclosing scope.

Example:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

The lambda accesses `multiplier`, even though `multiplier` is not a parameter of the lambda.

This is called **variable capture**.

The key relationship is:

```text
Lambda
   ↓
Captures variable from enclosing scope
   ↓
Closure-like behavior
```

Java does not provide closures in exactly the same model as languages such as JavaScript or Python, but lambda expressions provide closure-like capabilities through variable capture.

---

# 2. Why Do Closures Exist?

Consider a function that needs some configuration from its surrounding environment.

Without capturing:

```java
Function<Integer, Integer> multiply =
        value -> value * 10;
```

The value `10` is hardcoded.

With variable capture:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

Now the behavior depends on the surrounding variable.

This allows us to create reusable behavior based on context.

```text
Environment
    │
    ├── multiplier = 10
    │
    ↓
Lambda
    │
    └── value -> value * multiplier
```

---

# 3. What Is Variable Capture?

**Variable capture** occurs when a lambda accesses a variable from its enclosing scope.

Example:

```java
String prefix = "Hello";

Function<String, String> greeting =
        name -> prefix + " " + name;
```

The lambda captures:

```text
prefix
```

The lambda has its own parameter:

```text
name
```

So:

```text
Captured variable → prefix
Lambda parameter  → name
```

---

# 4. Types of Variables a Lambda Can Access

A lambda can access:

* Its own parameters
* Local variables from the enclosing method
* Method parameters from the enclosing method
* Instance fields
* Static fields

However, local variables and method parameters have special rules.

Example:

```java
class UserService {

    private String prefix = "User";

    static String application = "App";

    void process(String name) {

        String suffix = "Service";

        Function<String, String> formatter =
                value -> prefix + "-" + suffix + "-" + value;
    }
}
```

The lambda can access:

```text
prefix       → instance field
application  → static field
suffix       → local variable
name         → method parameter
value        → lambda parameter
```

But the rules governing them are not identical.

---

# 5. Effectively Final Variables

The most important Java rule for local-variable capture is:

> A local variable captured by a lambda must be final or effectively final.

Example:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

This is valid because `multiplier` is **effectively final**.

We did not explicitly write:

```java
final int multiplier = 10;
```

but we also never changed its value.

---

# 6. Explicit `final`

This is also valid:

```java
final int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

Both are valid:

```java
final int multiplier = 10;
```

and:

```java
int multiplier = 10;
```

as long as the second variable is never reassigned.

---

# 7. What Does "Effectively Final" Mean?

A variable is **effectively final** if:

* It is initialized once.
* It is not reassigned afterward.

Example:

```java
int x = 10;

Function<Integer, Integer> f =
        value -> value + x;
```

`x` is effectively final.

But:

```java
int x = 10;

x = 20;

Function<Integer, Integer> f =
        value -> value + x;
```

`x` is not effectively final.

The lambda cannot capture it.

---

# 8. Why Can't Java Capture Mutable Local Variables?

Consider:

```java
int counter = 0;

Runnable task =
        () -> counter++;
```

This does not compile.

The local variable `counter` is not final or effectively final.

Java intentionally prevents this style of local-variable capture.

The important reason is that local variables normally have **stack-based lifetime and semantics**, while a lambda may outlive the method invocation that created it.

Java therefore captures a stable value rather than providing direct mutable access to the original local variable.

---

# 9. Lambda Capture Is Not the Same as Reference Sharing

This distinction is extremely important.

Consider:

```java
int x = 10;

Runnable task =
        () -> System.out.println(x);
```

Conceptually, the lambda captures the value needed for `x`.

It does not maintain a mutable reference to the local variable that can later be reassigned.

This is why:

```java
x = 20;
```

after creating the lambda is not allowed when `x` is captured.

---

# 10. Mutable Objects Can Still Be Captured

This often surprises developers.

The **reference variable** must be effectively final, but the object it refers to does not necessarily have to be immutable.

Example:

```java
List<String> names =
        new ArrayList<>();

Consumer<String> add =
        name -> names.add(name);
```

This is valid.

Why?

Because:

```text
names
```

is never reassigned.

But the object referenced by `names` is mutable.

We can still do:

```java
add.accept("Pintu");
```

and the list changes.

So:

```text
Effectively final reference
        ≠
Immutable object
```

This distinction is extremely important for SDE-2/SDE-3 interviews.

---

# 11. Example: Reassignment vs Mutation

### Reassignment

Invalid:

```java
List<String> names =
        new ArrayList<>();

Consumer<String> add =
        name -> names.add(name);

names = new ArrayList<>();
```

The reference `names` was reassigned.

---

### Mutation

Valid:

```java
List<String> names =
        new ArrayList<>();

Consumer<String> add =
        name -> names.add(name);

names.add("Alice");
```

The reference remains the same.

The object changes.

---

# 12. Lambda Parameters vs Captured Variables

Consider:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

There are two different categories:

```text
value
  ↓
Lambda parameter

multiplier
  ↓
Captured variable
```

This distinction matters when reasoning about scope and lifetime.

---

# 13. Scope of Lambda Parameters

Lambda parameters behave similarly to method parameters.

Example:

```java
Function<Integer, Integer> square =
        value -> value * value;
```

`value` exists only within the lambda body.

You cannot access it outside:

```java
System.out.println(value); // invalid
```

---

# 14. Capturing Method Parameters

A lambda can capture a method parameter.

Example:

```java
static Function<Integer, Integer> createMultiplier(
        int multiplier) {

    return value -> value * multiplier;
}
```

Usage:

```java
Function<Integer, Integer> multiplyBy10 =
        createMultiplier(10);

System.out.println(
        multiplyBy10.apply(5)
);
```

Output:

```text
50
```

The returned lambda retains access to the captured value.

This is one of the clearest examples of closure-like behavior in Java.

---

# 15. Understanding the Lifetime

Consider:

```java
static Function<Integer, Integer> createMultiplier(
        int multiplier) {

    return value -> value * multiplier;
}
```

When:

```java
Function<Integer, Integer> multiplyBy10 =
        createMultiplier(10);
```

returns, the `createMultiplier()` method has finished executing.

But:

```java
multiplyBy10.apply(5);
```

still works.

Conceptually:

```text
createMultiplier(10)
        ↓
multiplier = 10
        ↓
lambda captures required value
        ↓
method returns
        ↓
lambda remains usable
        ↓
multiplyBy10.apply(5)
        ↓
50
```

This is the key closure concept.

---

# 16. Closure-Like Behavior in Java

Java does not expose a general-purpose closure object model in the same way some dynamic languages do.

However, lambdas provide closure-like behavior by capturing variables from their lexical environment.

Example:

```java
static Supplier<String> createGreeting(
        String name) {

    return () -> "Hello " + name;
}
```

Usage:

```java
Supplier<String> greeting =
        createGreeting("Pintu");

System.out.println(greeting.get());
```

Output:

```text
Hello Pintu
```

The lambda retains the captured `name`.

---

# 17. Instance Fields Are Different

Instance fields do not have the same effectively-final restriction.

Example:

```java
class Counter {

    private int count = 0;

    Runnable increment =
            () -> count++;
}
```

This is valid.

Why?

Because `count` is an **instance field**, not a local variable.

The lambda can access the object instance.

Conceptually:

```text
Lambda
   ↓
this
   ↓
count field
```

The field itself may be mutable.

---

# 18. Static Fields

Static fields can also be accessed:

```java
class Config {

    static int timeout = 1000;

    static Supplier<Integer> getTimeout =
            () -> timeout;
}
```

Changing the static field is allowed:

```java
Config.timeout = 2000;
```

because `timeout` is not a captured local variable.

---

# 19. `this` Inside a Lambda

A very important difference exists between lambdas and anonymous inner classes.

Consider:

```java
class UserService {

    private String name = "Pintu";

    void printName() {

        Runnable task =
                () -> System.out.println(this.name);

        task.run();
    }
}
```

Inside the lambda:

```java
this
```

refers to the enclosing `UserService` instance.

The lambda does not introduce a new `this`.

---

# 20. Lambda vs Anonymous Inner Class: `this`

### Lambda

```java
Runnable task =
        () -> System.out.println(this);
```

`this` refers to the enclosing object.

### Anonymous class

```java
Runnable task = new Runnable() {

    @Override
    public void run() {
        System.out.println(this);
    }
};
```

Here `this` refers to the anonymous-class instance.

Therefore:

```text
Lambda
    → this = enclosing object

Anonymous class
    → this = anonymous-class instance
```

This is a common interview question.

---

# 21. Variable Capture and `this`

Consider:

```java
class UserService {

    private String prefix = "USER";

    Function<String, String> formatter =
            name -> prefix + ":" + name;
}
```

The lambda accesses:

```text
prefix
```

which is effectively equivalent to accessing:

```java
this.prefix
```

Conceptually:

```java
name -> this.prefix + ":" + name
```

---

# 22. Local Variable Shadowing

Lambda parameters cannot have the same name as a local variable in the enclosing scope.

For example:

```java
int value = 10;

Function<Integer, Integer> f =
        value -> value * 2;
```

This causes a compilation error because the lambda parameter `value` conflicts with the local variable `value` in the enclosing scope.

Use a different name:

```java
int value = 10;

Function<Integer, Integer> f =
        input -> input * 2;
```

---

# 23. Capturing Multiple Variables

A lambda can capture multiple effectively-final variables.

```java
String prefix = "USER";
String suffix = "-ACTIVE";

Function<String, String> formatter =
        name -> prefix + "-" + name + suffix;
```

The lambda captures:

```text
prefix
suffix
```

Both are effectively final.

---

# 24. Capturing Variables Inside Loops

This is an important area for interviews.

Consider:

```java
List<Runnable> tasks =
        new ArrayList<>();

for (int i = 0; i < 5; i++) {

    int index = i;

    tasks.add(
            () -> System.out.println(index)
    );
}
```

This works because each iteration creates a new local variable:

```java
int index = i;
```

and that variable is effectively final.

---

# 25. Why the Loop Variable Cannot Simply Be Reassigned

Consider:

```java
for (int i = 0; i < 5; i++) {

    tasks.add(
            () -> System.out.println(i)
    );
}
```

This does not compile because `i` is modified by the loop update expression:

```java
i++
```

Therefore `i` is not effectively final.

The common solution is:

```java
for (int i = 0; i < 5; i++) {

    int index = i;

    tasks.add(
            () -> System.out.println(index)
    );
}
```

---

# 26. Enhanced `for` Loop

An enhanced `for` loop often behaves more naturally for capture.

Example:

```java
for (String name : names) {

    tasks.add(
            () -> System.out.println(name)
    );
}
```

The loop variable is effectively final within each iteration because it is not explicitly reassigned inside the loop body.

This can be captured.

Still, when writing concurrent code, always reason carefully about what state is being captured and when the task executes.

---

# 27. Capturing Mutable State

Consider:

```java
AtomicInteger counter =
        new AtomicInteger();

Runnable task =
        () -> counter.incrementAndGet();
```

This is valid.

The reference:

```text
counter
```

is effectively final.

But the object is mutable.

Using `AtomicInteger` provides thread-safe atomic updates.

This demonstrates:

```text
Final reference
       +
Mutable object
       =
Possible
```

but:

```text
Final reference
       ≠
Thread safety
```

---

# 28. Capturing a Mutable Collection

Example:

```java
List<Integer> numbers =
        new ArrayList<>();

Consumer<Integer> add =
        numbers::add;
```

The lambda captures the reference to `numbers`.

This does not make the collection thread-safe.

For example, concurrent calls to:

```java
add.accept(10);
```

may still be unsafe because `ArrayList` is not thread-safe.

---

# 29. Closures and Concurrency

Captured state becomes particularly important in concurrent systems.

Consider:

```java
int[] counter = {0};

Runnable task =
        () -> counter[0]++;
```

The array reference is effectively final, so the lambda compiles.

But:

```java
counter[0]++;
```

is not atomic.

If multiple threads execute it, updates can be lost.

Therefore:

> Java's effectively-final rule prevents reassignment of the captured reference, but it does not prevent mutation of the referenced object.

This is a critical SDE-2/SDE-3 concept.

---

# 30. Closures and Immutability

Closures work particularly well with immutable data.

Example:

```java
final int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

There is no mutable shared state.

This makes the behavior easier to reason about.

Compare with:

```java
List<Integer> results =
        new ArrayList<>();

Consumer<Integer> add =
        results::add;
```

The second example captures mutable state.

This can complicate:

* Concurrency
* Testing
* Reasoning
* Reuse

---

# 31. Closures and Side Effects

A closure can introduce side effects.

Example:

```java
AtomicInteger counter =
        new AtomicInteger();

Consumer<String> logger =
        value -> counter.incrementAndGet();
```

The lambda is no longer simply transforming its input.

It modifies external state.

This connects directly to the earlier Functional Programming concepts:

```text
Closures
   ↓
Variable Capture
   ↓
Captured State
   ↓
Potential Side Effects
   ↓
Concurrency / Testability concerns
```

---

# 32. Closure vs Pure Function

Consider:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

Assuming `multiplier` remains stable, this behavior is deterministic.

But:

```java
AtomicInteger counter =
        new AtomicInteger();

Function<Integer, Integer> operation =
        value -> value + counter.incrementAndGet();
```

depends on external mutable state.

It is no longer a pure transformation of its input.

Therefore:

> Capturing a variable is not inherently bad; capturing mutable state and depending on changing external state can make reasoning more difficult.

---

# 33. Closure and Dependency Injection

Closures can be used to create behavior with configuration already attached.

Example:

```java
static Function<String, String> createFormatter(
        String prefix) {

    return value ->
            prefix + ": " + value;
}
```

Usage:

```java
Function<String, String> errorFormatter =
        createFormatter("ERROR");

Function<String, String> infoFormatter =
        createFormatter("INFO");
```

Now:

```java
errorFormatter.apply("Database unavailable");
```

produces:

```text
ERROR: Database unavailable
```

The returned function carries the configuration it captured.

---

# 34. Closure as a Lightweight Strategy

Example:

```java
static List<Integer> transform(
        List<Integer> values,
        Function<Integer, Integer> transformer) {

    return values.stream()
            .map(transformer)
            .toList();
}
```

Now create behavior:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        value -> value * multiplier;
```

Then:

```java
transform(numbers, multiply);
```

The lambda carries the configuration:

```text
multiplier = 10
```

This is a lightweight strategy pattern.

---

# 35. Closure Lifetime

A captured local variable may need to remain available after the method that created the lambda has returned.

Example:

```java
static Supplier<Integer> createSupplier() {

    int value = 10;

    return () -> value;
}
```

Then:

```java
Supplier<Integer> supplier =
        createSupplier();

System.out.println(supplier.get());
```

The method has already returned, but the lambda still works.

Conceptually:

```text
createSupplier()
      ↓
local value = 10
      ↓
lambda captures value
      ↓
method returns
      ↓
lambda remains reachable
      ↓
supplier.get()
      ↓
10
```

The JVM manages the lifetime of the captured state as needed.

---

# 36. What Does Java Actually Capture?

A useful conceptual model is:

```java
int multiplier = 10;

Function<Integer, Integer> f =
        x -> x * multiplier;
```

Think of the lambda as carrying the information it needs to perform:

```text
x * multiplier
```

Java's implementation details should not be reduced to "the lambda copies the variable" in every case.

The exact runtime representation is an implementation detail.

For interviews, the important semantic rule is:

> Local variables captured by lambdas must be final or effectively final, and the lambda retains access to the captured value.

---

# 37. Capturing References vs Objects

This distinction is essential.

Consider:

```java
User user = new User();

Consumer<String> update =
        name -> user.setName(name);
```

The lambda captures the reference:

```text
user
```

It can use that reference to mutate the object:

```java
user.setName(name);
```

But it cannot reassign the captured local variable:

```java
user = new User();
```

after capture.

So:

```text
Reference cannot be reassigned
        ↓
Object may still be mutable
```

---

# 38. Common Mistakes

## Mistake 1: Thinking effectively final means immutable

It does not.

```java
List<String> list =
        new ArrayList<>();
```

The reference can be effectively final while the list remains mutable.

---

## Mistake 2: Thinking lambdas automatically make code thread-safe

They do not.

Captured mutable state can still have race conditions.

---

## Mistake 3: Capturing unnecessary state

Avoid capturing large objects or unnecessary dependencies when they are not required.

For example, if only a simple value is needed, don't unnecessarily capture an entire service object.

---

## Mistake 4: Mutating captured collections inside parallel streams

Avoid patterns like:

```java
List<Integer> result =
        new ArrayList<>();

numbers.parallelStream()
        .forEach(result::add);
```

This introduces shared mutable state.

Prefer functional collection operations:

```java
List<Integer> result =
        numbers.parallelStream()
                .map(...)
                .toList();
```

when parallel execution is actually appropriate.

---

## Mistake 5: Ignoring object lifetime

A captured object may remain reachable as long as the lambda remains reachable.

This can matter when capturing large objects or long-lived resources.

---

# 39. Memory and Lifetime Considerations

Captured state can affect object lifetime.

Consider:

```java
class LargeService {

    private byte[] largeData =
            new byte[100_000_000];

    Supplier<byte[]> supplier =
            () -> largeData;
}
```

If the `supplier` remains reachable, the referenced state may remain reachable as well.

Therefore closures can unintentionally retain objects longer than expected.

Be careful when capturing:

* Large collections
* Large buffers
* Request contexts
* Database resources
* Network resources
* Long-lived service objects

---

# 40. Best Practices

### 1. Capture only what you need

Prefer:

```java
String prefix = "ERROR";

Function<String, String> format =
        value -> prefix + value;
```

over unnecessarily capturing a large object graph.

---

### 2. Prefer immutable captured state

Immutable captured values are easier to reason about.

---

### 3. Avoid shared mutable state

Especially inside:

* Parallel streams
* Asynchronous callbacks
* Concurrent tasks

---

### 4. Keep closures small

If a lambda captures many variables and contains complex logic, consider extracting the logic into a class or method.

---

### 5. Be careful with long-lived closures

A long-lived lambda can retain references to captured objects.

---

# 41. Performance Considerations

Variable capture can affect implementation details and allocation behavior.

For example:

```java
Function<Integer, Integer> f =
        x -> x * 2;
```

does not capture external state.

But:

```java
int multiplier = 10;

Function<Integer, Integer> f =
        x -> x * multiplier;
```

captures external state.

In general, avoid making performance assumptions based only on whether a lambda captures a variable.

Performance can depend on:

* JVM implementation
* Escape analysis
* Lambda allocation
* Object lifetime
* JIT optimization
* Boxing
* Hot-path frequency

For performance-sensitive systems, benchmark realistic workloads rather than relying on assumptions.

---

# 42. Thread-Safety Considerations

Captured immutable state:

```java
final int multiplier = 10;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

is easy to share across threads.

Captured mutable state:

```java
List<String> names =
        new ArrayList<>();

Consumer<String> add =
        names::add;
```

requires synchronization or another thread-safe design if accessed concurrently.

Possible alternatives include:

```java
ConcurrentLinkedQueue
CopyOnWriteArrayList
ConcurrentHashMap
AtomicInteger
```

depending on the specific requirement.

But the best solution is often to avoid shared mutable state altogether.

---

# 43. Real-World Usage

## Configurable transformation

```java
static Function<String, String> createFormatter(
        String prefix) {

    return value ->
            prefix + ": " + value;
}
```

---

## Callback with captured context

```java
String requestId = "REQ-123";

Runnable callback =
        () -> log(requestId);
```

---

## Retry configuration

```java
int maxRetries = 3;

Predicate<Integer> shouldRetry =
        attempts -> attempts < maxRetries;
```

---

## Stream processing

```java
String prefix = "USER-";

List<String> ids =
        names.stream()
                .map(name -> prefix + name)
                .toList();
```

---

## Asynchronous processing

```java
String requestId = "REQ-123";

CompletableFuture
        .supplyAsync(this::loadData)
        .thenAccept(data ->
                saveResult(requestId, data));
```

The callback captures `requestId`.

---

# 44. Interview Questions

## SDE-1

### Q1. What is a closure?

A closure is behavior that retains access to variables from its surrounding lexical scope.

In Java, lambda expressions provide closure-like behavior through variable capture.

---

### Q2. What is variable capture?

Variable capture occurs when a lambda accesses a variable from its enclosing scope.

```java
int multiplier = 10;

Function<Integer, Integer> f =
        x -> x * multiplier;
```

Here `multiplier` is captured.

---

### Q3. What is an effectively final variable?

A variable that is not explicitly declared `final` but is never reassigned after initialization.

---

### Q4. Can a lambda modify a local variable?

Not directly.

This is invalid:

```java
int count = 0;

Runnable r =
        () -> count++;
```

because `count` is not effectively final.

---

### Q5. Can a lambda modify an object referenced by a local variable?

Yes.

```java
List<String> names =
        new ArrayList<>();

Consumer<String> add =
        names::add;
```

The reference is effectively final, but the object is mutable.

---

### Q6. What does `this` mean inside a lambda?

`this` refers to the enclosing object, not a separate lambda object.

---

# 45. SDE-2 Interview Questions

### Q1. Why must captured local variables be final or effectively final?

Java's lambda model does not provide direct mutable access to a changing local-variable slot. The effectively-final restriction ensures that the captured local state has stable semantics when the lambda outlives the enclosing method invocation.

---

### Q2. Does effectively final mean immutable?

No.

```java
List<String> list =
        new ArrayList<>();
```

The reference can be effectively final while the object remains mutable.

---

### Q3. Explain the difference between:

```java
int x = 10;
```

and:

```java
List<Integer> x =
        new ArrayList<>();
```

when captured.

In both cases, the local reference must not be reassigned.

But the list's contents can still be mutated.

---

### Q4. Why can a lambda returned from a method still access a local variable?

The lambda captures the necessary state from its enclosing environment.

Example:

```java
static Supplier<Integer> create() {

    int value = 10;

    return () -> value;
}
```

The lambda retains access to the captured value after the method returns.

---

### Q5. Is capturing mutable state dangerous?

Not inherently, but it can introduce:

* Race conditions
* Side effects
* Difficult testing
* Unexpected object lifetimes
* Reduced composability

The risk increases significantly when the lambda is executed concurrently.

---

### Q6. Why is this valid?

```java
List<String> list =
        new ArrayList<>();

list.forEach(x -> System.out.println(x));
```

Because the lambda only reads the list reference.

The captured local variable remains effectively final.

---

# 46. SDE-3 Interview Questions

### Q1. Explain the relationship between closures, immutability, and concurrency.

A closure can capture external state.

If that state is immutable:

```text
Closure
   ↓
Immutable captured state
   ↓
No shared mutation
   ↓
Easier concurrent reasoning
```

If the closure captures mutable shared state:

```text
Closure
   ↓
Mutable state
   ↓
Shared access
   ↓
Synchronization / race-condition concerns
```

Therefore closures are not inherently thread-safe or unsafe; the important factor is the state they capture and how that state is used.

---

### Q2. Why can closures affect memory lifetime?

A lambda may retain references to captured objects.

If the lambda remains reachable, those objects may remain reachable as well.

Therefore a long-lived callback can accidentally retain:

* Large data structures
* Request objects
* Service objects
* Resources

This can contribute to unnecessary memory retention.

---

### Q3. Why does Java restrict captured local variables instead of allowing mutable capture?

The restriction provides simpler and more predictable semantics.

A local variable normally belongs to the execution of a method. A lambda can escape that method.

Rather than exposing a mutable stack-local variable to an escaping function, Java captures stable values under the effectively-final rule.

---

### Q4. How would you avoid shared mutable state in asynchronous code?

Prefer passing immutable values into callbacks:

```java
final String requestId = request.getId();

future.thenAccept(
        result -> saveResult(requestId, result)
);
```

instead of allowing callbacks to mutate shared collections or counters.

When mutable shared state is genuinely required, use appropriate concurrency primitives or concurrent data structures.

---

### Q5. What is the difference between capturing a reference and capturing an object?

The lambda's captured state can conceptually provide access to a reference.

The reference itself must obey Java's local-variable capture rules.

The object referenced by it may still be mutable.

Therefore:

```text
effectively-final reference
        ≠
immutable object
```

---

### Q6. What is the difference between a lambda and an anonymous inner class regarding `this`?

Lambda:

```java
() -> this.method()
```

uses the enclosing instance's `this`.

Anonymous class:

```java
new Runnable() {
    public void run() {
        this.method();
    }
}
```

uses the anonymous-class instance's `this`.

This distinction can affect behavior when accessing fields and methods.

---

# 47. Quick Revision

```text
Closure
   ↓
Function retains access to enclosing scope
```

Java:

```text
Lambda
   ↓
Variable Capture
   ↓
Closure-like behavior
```

### Local variable rule

```text
Captured local variable
        ↓
final OR effectively final
```

### Important distinction

```text
Effectively final reference
        ≠
Immutable object
```

### Example

```java
int multiplier = 10;

Function<Integer, Integer> f =
        x -> x * multiplier;
```

`multiplier` is captured.

### Mutable object

```java
List<String> list =
        new ArrayList<>();

Consumer<String> add =
        list::add;
```

The reference is effectively final, but the list is mutable.

### `this`

```text
Inside lambda:
this → enclosing object
```

### Concurrency

```text
Captured immutable state
    → easier to reason about

Captured mutable state
    → synchronization / race-condition concerns
```

---

# 48. One-Minute Interview Cheat Sheet

Remember these five points:

```text
1. Lambda can capture enclosing variables.

2. Captured local variables must be final/effectively final.

3. Effectively final does NOT mean immutable.

4. Lambda `this` refers to the enclosing object.

5. Captured mutable state can create concurrency problems.
```

The most important example:

```java
int multiplier = 10;

Function<Integer, Integer> multiply =
        x -> x * multiplier;
```

versus:

```java
List<Integer> results =
        new ArrayList<>();

Consumer<Integer> add =
        results::add;
```

First:

```text
captured immutable value
```

Second:

```text
captured reference → mutable object
```

---

# 49. Key Takeaways

1. A closure retains access to variables from its surrounding scope.
2. Java provides closure-like behavior primarily through lambda variable capture.
3. Captured local variables must be final or effectively final.
4. Effectively final means the variable is not reassigned after initialization.
5. Effectively final does not mean the referenced object is immutable.
6. A lambda can mutate a captured mutable object.
7. Instance fields do not have the same effectively-final restriction.
8. `this` inside a lambda refers to the enclosing object.
9. A lambda can outlive the method that created it.
10. Captured state can affect object lifetime and memory retention.
11. Captured mutable state can introduce side effects and concurrency problems.
12. Closures are useful for configuration, callbacks, strategies, and asynchronous operations.
13. Immutable captured state is generally easier to reason about.
14. Avoid unnecessary state capture.
15. Be particularly careful with captured mutable state in parallel and asynchronous code.

---

## 50. Related Topics

* [07 - Side Effects](./07-Side-Effects.md)
* [06 - Immutability](./06-Immutability.md)
* [04 - Pure Functions](./04-Pure-Functions.md)
* [08 - First-Class Functions](./08-First-Class-Functions.md)
* [09 - Higher-Order Functions](./09-Higher-Order-Functions.md)
* [10 - Function Composition](./10-Function-Composition.md)
* [11 - Lambda Expressions](./11-Lambda-Expressions.md)
* [12 - Functional Interfaces](./12-Functional-Interfaces.md)
* [13 - Built-in Functional Interfaces](./13-Built-in-Functional-Interfaces.md)
* [14 - Method References](./14-Method-References.md)
* [39 - Functional Programming with Concurrency](./39-Functional-Programming-with-Concurrency.md)
* [40 - Immutability and Concurrency](./40-Immutability-and-Concurrency.md)

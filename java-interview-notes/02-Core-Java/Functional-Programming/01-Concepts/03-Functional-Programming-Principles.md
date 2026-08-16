# Functional Programming Principles

Functional Programming (FP) is a programming paradigm that treats computation primarily as the evaluation and composition of functions.

The goal is not simply to write code using lambdas or streams. The deeper idea is to make programs easier to reason about by minimizing mutable state, controlling side effects, and expressing transformations through composable functions.

Java is **not a purely functional language**. It is a multi-paradigm language that provides strong support for functional programming through features such as lambda expressions, functional interfaces, method references, streams, and `Optional`.

---

## 1. Overview

Functional programming is based on a set of principles that influence how we design and reason about software.

The major principles are:

1. **Pure Functions**
2. **Referential Transparency**
3. **Immutability**
4. **Minimizing Side Effects**
5. **Functions as First-Class Values**
6. **Higher-Order Functions**
7. **Function Composition**
8. **Declarative Programming**
9. **Expression-Oriented Thinking**
10. **Separation of Computation from State and Effects**

These principles are related.

A simplified relationship is:

```text
Pure Functions
      ↓
Referential Transparency
      ↓
Predictable Computation
      ↓
Easier Testing
      ↓
Less Shared Mutable State
      ↓
Better Composability
      ↓
Easier Concurrency and Parallelization
```

---

# 2. Why Do These Principles Matter?

Traditional imperative code often combines:

* computation
* mutable state
* control flow
* I/O
* database operations
* logging
* external system calls

inside the same function.

For example:

```java
public void processOrders(List<Order> orders) {
    int total = 0;

    for (Order order : orders) {
        if (order.isActive()) {
            total += order.getAmount();
            saveToDatabase(order);
            log.info("Processed order {}", order.getId());
        }
    }

    sendNotification(total);
}
```

This method performs several different responsibilities:

```text
Filtering
   +
Calculation
   +
Database I/O
   +
Logging
   +
Notification
```

Functional programming encourages us to separate **pure computation** from **side effects**.

For example:

```java
public int calculateTotal(List<Order> orders) {
    return orders.stream()
            .filter(Order::isActive)
            .mapToInt(Order::getAmount)
            .sum();
}
```

The calculation can now be reasoned about independently from:

* database operations
* logging
* network calls
* notifications

This separation is one of the most valuable ideas behind functional programming.

---

# 3. Principle #1 — Pure Functions

A pure function has two important properties:

1. It always produces the same output for the same input.
2. It does not produce observable side effects.

Example:

```java
public int add(int a, int b) {
    return a + b;
}
```

For:

```java
add(10, 20)
```

the result is always:

```text
30
```

The function does not:

* modify global state
* modify its arguments
* access a database
* write to a file
* make a network request
* print to the console

Therefore it is pure.

---

## 3.1 Impure Function

Consider:

```java
private int counter = 0;

public int increment() {
    return ++counter;
}
```

Calling:

```java
increment();
increment();
```

may produce:

```text
1
2
```

The result depends on external mutable state.

Therefore:

```text
increment()
```

is not a pure function.

---

## 3.2 Pure Function Example

```java
public int square(int number) {
    return number * number;
}
```

Properties:

```text
square(5) → 25
square(5) → 25
square(5) → 25
```

The output depends only on the input.

---

## 3.3 Pure Functions and Object Mutation

Consider:

```java
public void activate(User user) {
    user.setActive(true);
}
```

This function modifies the supplied object.

It therefore has an observable side effect.

A more functional approach is:

```java
public User activate(User user) {
    return new User(
            user.getId(),
            user.getName(),
            true
    );
}
```

Instead of modifying the existing object, we create a new value.

---

# 4. Principle #2 — Referential Transparency

An expression is **referentially transparent** if it can be replaced by its resulting value without changing the behavior of the program.

Consider:

```java
int result = square(5);
```

Since:

```java
square(5)
```

always evaluates to:

```text
25
```

we can replace:

```java
int result = square(5);
```

with:

```java
int result = 25;
```

without changing program behavior.

Therefore:

```java
square(5)
```

is referentially transparent.

---

## 4.1 Example

```java
public int multiply(int a, int b) {
    return a * b;
}
```

Then:

```java
int result = multiply(10, 5);
```

can be replaced with:

```java
int result = 50;
```

because:

```text
multiply(10, 5) → 50
```

and there are no side effects.

---

## 4.2 Non-Referentially-Transparent Example

```java
private int taxRate = 10;

public int calculateTax(int amount) {
    return amount * taxRate / 100;
}
```

The expression:

```java
calculateTax(1000)
```

does not necessarily always produce the same result because `taxRate` can change.

Therefore it is not referentially transparent.

---

# 5. Principle #3 — Immutability

Immutability means that once an object or value has been created, its state cannot be changed.

Instead of modifying an existing value, we create a new value.

### Mutable approach

```java
List<String> names = new ArrayList<>();

names.add("Alice");
names.add("Bob");
```

The same collection changes over time.

### Immutable-style approach

```java
List<String> names = List.of("Alice", "Bob");
```

The collection cannot be modified.

---

## 5.1 Mutable Object

```java
class User {

    private String name;

    public void setName(String name) {
        this.name = name;
    }
}
```

The object's state can change:

```java
user.setName("Alice");
user.setName("Bob");
```

---

## 5.2 Immutable Object

```java
public final class User {

    private final String name;

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
```

Once created:

```java
User user = new User("Alice");
```

the name cannot be changed.

To represent another state, create another object:

```java
User updatedUser = new User("Bob");
```

---

## 5.3 Why Immutability Matters

Immutability provides several advantages:

* easier reasoning
* easier testing
* safer sharing
* fewer synchronization requirements
* reduced accidental state changes
* easier concurrency
* better thread safety
* simpler caching
* easier debugging

A useful mental model is:

```text
Mutable State

Thread A ──┐
           ├──> Shared Object <── Thread B
           │
           └──> synchronization required
```

Compared with:

```text
Immutable State

Thread A ──> Immutable Object
Thread B ──> Immutable Object
```

Neither thread can modify the shared value.

---

# 6. Principle #4 — Minimize Side Effects

A side effect occurs when a function does something observable outside of producing its return value.

Common side effects include:

* modifying an object
* modifying global variables
* writing to a database
* writing to a file
* making a network request
* sending a message
* printing to the console
* logging
* modifying shared state
* reading mutable external state
* interacting with external systems

Example:

```java
public int calculateTotal(List<Integer> numbers) {
    System.out.println("Calculating...");
    return numbers.stream()
            .mapToInt(Integer::intValue)
            .sum();
}
```

The calculation itself may be deterministic, but the `println` is a side effect.

---

## 6.1 Pure Core + Imperative Shell

A very useful production design is:

```text
                Application
                    │
             External Effects
          ┌─────────┼─────────┐
          ↓         ↓         ↓
       Database   Kafka     HTTP
                    │
                    ↓
             Pure Business Logic
                    │
                    ↓
               Result / Value
```

For example:

```java
public PaymentResult calculatePayment(Payment payment) {
    // Pure business calculation
}
```

Then outside:

```java
PaymentResult result = calculatePayment(payment);

paymentRepository.save(result);
kafkaProducer.send(result);
```

The business logic remains easier to test because it does not depend directly on infrastructure.

---

# 7. Principle #5 — Functions as First-Class Values

In languages with first-class functions, functions can be treated like values.

They can conceptually be:

* assigned to variables
* passed as arguments
* returned from functions
* stored in data structures

Java does not treat methods as completely independent first-class values in the same way as languages such as JavaScript or Python.

However, Java provides similar capabilities through **functional interfaces and lambda expressions**.

Example:

```java
Function<Integer, Integer> square =
        number -> number * number;
```

Now:

```java
int result = square.apply(5);
```

produces:

```text
25
```

The function can be passed to another method:

```java
public int calculate(
        int value,
        Function<Integer, Integer> operation) {

    return operation.apply(value);
}
```

Usage:

```java
int result = calculate(
        5,
        number -> number * number
);
```

---

# 8. Principle #6 — Higher-Order Functions

A higher-order function is a function that:

1. accepts another function as an argument, or
2. returns another function.

Java supports this concept through functional interfaces.

Example:

```java
public List<Integer> transform(
        List<Integer> numbers,
        Function<Integer, Integer> operation) {

    return numbers.stream()
            .map(operation)
            .toList();
}
```

Usage:

```java
List<Integer> squares =
        transform(
                List.of(1, 2, 3),
                number -> number * number
        );
```

Result:

```text
[1, 4, 9]
```

The method doesn't need to know what transformation will happen.

The behavior is supplied by the caller.

---

# 9. Principle #7 — Function Composition

Function composition means combining smaller functions to create a larger function.

Suppose:

```text
f(x) = x + 10

g(x) = x × 2
```

We can compose them:

```text
g(f(x))
```

For:

```text
x = 5

f(5) = 15
g(15) = 30
```

Therefore:

```text
g(f(5)) = 30
```

Java supports composition through functional interfaces.

```java
Function<Integer, Integer> addTen =
        number -> number + 10;

Function<Integer, Integer> multiplyByTwo =
        number -> number * 2;

Function<Integer, Integer> composed =
        addTen.andThen(multiplyByTwo);
```

Then:

```java
composed.apply(5);
```

produces:

```text
30
```

---

## 9.1 Why Composition Matters

Instead of creating one large function:

```java
public Result process(Input input) {
    // validation
    // transformation
    // enrichment
    // calculation
    // formatting
}
```

we can think in terms of:

```text
Input
  ↓
validate
  ↓
transform
  ↓
enrich
  ↓
calculate
  ↓
format
  ↓
Output
```

Each step can be independently tested and composed.

---

# 10. Principle #8 — Declarative Programming

Imperative programming generally describes **how** something should happen.

Declarative programming focuses more on **what** should happen.

### Imperative

```java
List<String> activeNames = new ArrayList<>();

for (User user : users) {
    if (user.isActive()) {
        activeNames.add(user.getName());
    }
}
```

We explicitly describe:

1. create a list
2. iterate
3. check condition
4. extract name
5. add to list

### Declarative / Functional Style

```java
List<String> activeNames = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .toList();
```

The intent is expressed directly:

```text
users
 → active users
 → names
 → list
```

---

# 11. Principle #9 — Expression-Oriented Thinking

Functional programming encourages thinking in terms of expressions and transformations.

Instead of:

```java
int result;

if (value > 0) {
    result = value * 2;
} else {
    result = 0;
}
```

we can express the transformation as:

```java
int result = value > 0
        ? value * 2
        : 0;
```

Modern Java also provides expression-oriented constructs such as switch expressions:

```java
String result = switch (status) {
    case ACTIVE -> "Process";
    case INACTIVE -> "Skip";
    default -> "Unknown";
};
```

The important idea is that an expression produces a value.

---

# 12. Principle #10 — Separate Computation from Effects

One of the most useful functional programming principles in backend development is separating:

```text
What should be calculated?
```

from:

```text
What should happen in the external world?
```

For example, consider payment processing.

Bad design:

```java
public void processPayment(Payment payment) {

    // validate
    // calculate fees
    // update database
    // publish Kafka event
    // send notification
    // log everything
}
```

A better design can separate business computation:

```java
public PaymentResult calculatePayment(Payment payment) {

    // deterministic business rules
    // calculate fee
    // calculate final amount
    // determine status

    return result;
}
```

from effects:

```java
PaymentResult result = calculatePayment(payment);

paymentRepository.save(result);

eventPublisher.publish(result);

notificationService.notify(result);
```

This creates a clearer architecture:

```text
             Input
               │
               ↓
      ┌─────────────────┐
      │ Pure Computation│
      └─────────────────┘
               │
               ↓
             Result
          ┌────┼─────┐
          ↓    ↓     ↓
       DB     Kafka  API
```

---

# 13. Functional Programming Does NOT Mean "No State"

A common misconception is:

> Functional programming means a program cannot have state.

That is not correct.

Real applications need state.

For example:

* database state
* cache state
* request state
* authentication state
* transaction state

The goal is to **control and isolate mutable state**, rather than allowing it to spread throughout the system.

Prefer:

```text
Pure business logic
        ↓
Controlled state boundary
        ↓
External system
```

over:

```text
Every function
    ↓
shared mutable state
    ↓
database
    ↓
global variables
    ↓
side effects
```

---

# 14. Functional Programming and Concurrency

Functional programming can make concurrent programs easier to reason about because immutable values and pure functions reduce shared mutable state.

Consider:

```java
List<Integer> numbers = List.of(1, 2, 3, 4, 5);

List<Integer> result = numbers.parallelStream()
        .map(number -> number * 2)
        .toList();
```

The transformation:

```java
number -> number * 2
```

is:

* deterministic
* stateless
* independent for each element

This makes it naturally suitable for parallel execution.

---

## 14.1 Dangerous Shared Mutable State

Avoid:

```java
List<Integer> result = new ArrayList<>();

numbers.parallelStream()
        .map(number -> number * 2)
        .forEach(result::add);
```

The shared `ArrayList` is being mutated by multiple threads.

This can lead to incorrect behavior or concurrency issues.

Prefer:

```java
List<Integer> result = numbers.parallelStream()
        .map(number -> number * 2)
        .toList();
```

The stream framework manages the result collection.

---

# 15. Functional Programming and Testing

Pure functions are extremely easy to unit test.

Consider:

```java
public int calculateDiscount(
        int amount,
        int discountPercentage) {

    return amount * discountPercentage / 100;
}
```

A test can simply assert:

```java
assertEquals(
        100,
        calculateDiscount(1000, 10)
);
```

There is no need to:

* start a database
* mock Kafka
* configure HTTP clients
* configure external services

Pure business logic therefore encourages smaller and more reliable unit tests.

---

# 16. Functional Programming and Caching

Pure functions can also be easier to cache.

Suppose:

```java
public int square(int number) {
    return number * number;
}
```

Because:

```text
square(10) → 100
```

always produces the same result, the result can safely be cached for the same input.

Conceptually:

```text
Input
  │
  ↓
Cache
  │
  ├── hit  → return cached result
  │
  └── miss → calculate → cache → return
```

This is one reason referential transparency is valuable in performance-oriented systems.

---

# 17. Functional Programming in Java

Java provides several features that enable functional programming.

### Lambda Expressions

```java
x -> x * 2
```

### Functional Interfaces

```java
Function<Integer, Integer>
```

### Method References

```java
User::getName
```

### Streams

```java
users.stream()
```

### Optional

```java
Optional<User>
```

### Immutable Collections

```java
List.of(...)
Set.of(...)
Map.of(...)
```

These are tools.

The principles are more fundamental than the tools.

---

# 18. Principles vs Java Features

It is important to distinguish the two.

| Functional Principle        | Java Feature                            |
| --------------------------- | --------------------------------------- |
| Functions as values         | Lambda expressions                      |
| Higher-order functions      | Functional interfaces                   |
| Function composition        | `Function.compose()` / `andThen()`      |
| Declarative transformations | Stream API                              |
| Avoiding null               | `Optional`                              |
| Immutability                | `final`, immutable classes, `List.of()` |
| Pure computation            | Application design                      |
| Controlled side effects     | Architecture/design                     |
| Referential transparency    | Pure functions                          |
| Data transformation         | Streams                                 |

A developer can use:

```java
stream()
```

without actually understanding functional programming.

Understanding the principles is therefore more important than memorizing APIs.

---

# 19. Common Misconceptions

## Misconception 1

> Functional programming means using lambdas everywhere.

Incorrect.

Lambdas are merely a language feature that helps implement functional-style code.

---

## Misconception 2

> Streams are functional programming.

Incorrect.

Streams are one Java abstraction for processing sequences of data.

Functional programming is much broader.

---

## Misconception 3

> Functional programming means there can be no side effects.

Not necessarily.

Real applications need side effects.

The goal is to **isolate and control them**.

---

## Misconception 4

> Functional code is always faster.

Incorrect.

Functional abstractions can sometimes introduce:

* allocation
* boxing
* additional abstraction
* pipeline overhead
* difficult-to-predict performance characteristics

A simple loop can sometimes be faster and clearer.

---

## Misconception 5

> Parallel streams automatically improve performance.

Incorrect.

Parallelism can introduce:

* thread scheduling overhead
* synchronization
* task splitting overhead
* contention
* increased memory usage
* ordering costs

Parallel execution should be justified by the workload.

---

# 20. Functional Programming Trade-offs

Functional programming provides benefits, but it is not universally superior.

### Advantages

* easier reasoning
* easier testing
* better composability
* reduced shared mutable state
* better separation of concerns
* easier parallelization for suitable workloads
* clearer data transformations
* improved predictability

### Disadvantages

* can be harder for beginners
* excessive chaining can reduce readability
* debugging pipelines can be harder
* abstractions can introduce overhead
* inappropriate use can make simple code unnecessarily complex
* mutable external systems still require careful handling

The goal is not:

```text
Functional Programming Everywhere
```

The goal is:

```text
Choose the appropriate programming model for the problem.
```

---

# 21. Production Design Principle

A practical backend architecture can follow:

```text
                Request
                   │
                   ↓
          ┌─────────────────┐
          │ Input Validation │
          └─────────────────┘
                   │
                   ↓
          ┌─────────────────┐
          │ Pure Business   │
          │   Computation   │
          └─────────────────┘
                   │
                   ↓
                Result
                   │
          ┌────────┼────────┐
          ↓        ↓        ↓
         DB      Kafka     API
```

The closer the business logic is to pure computation, the easier it generally becomes to:

* test
* reason about
* reuse
* refactor
* parallelize
* benchmark
* verify

---

# 22. SDE-1 Interview Questions

### Basic

1. What is Functional Programming?
2. What are the main principles of Functional Programming?
3. Is Java a functional programming language?
4. What is a pure function?
5. What is immutability?
6. What is a side effect?
7. What is referential transparency?
8. What is a higher-order function?
9. What is function composition?
10. How is functional programming different from imperative programming?

### Java

11. How does Java support functional programming?
12. What is a functional interface?
13. What is a lambda expression?
14. What is the relationship between lambdas and functional interfaces?
15. What is the Stream API?
16. Why is `Optional` useful?

---

# 23. SDE-2 Interview Questions

1. Why are pure functions easier to test?
2. How does immutability help concurrency?
3. Why does functional programming reduce problems with shared mutable state?
4. What is referential transparency and why is it useful?
5. What is the difference between declarative and imperative programming?
6. How does function composition improve software design?
7. How does Java implement higher-order functions?
8. What are the advantages and disadvantages of Stream API?
9. Why should side effects generally be avoided inside stream operations?
10. Why can parallel streams be dangerous?
11. How would you separate business logic from side effects?
12. When would you choose a loop instead of a stream?
13. Can immutable objects still contain mutable fields?
14. How does immutability affect thread safety?
15. How can pure functions help caching?

---

# 24. SDE-3 Interview Questions

1. How would you design a backend service using functional principles?
2. How would you isolate side effects in a distributed system?
3. How does functional programming influence concurrent system design?
4. How can immutability reduce synchronization requirements?
5. What are the trade-offs between functional and imperative implementations?
6. How would you determine whether a stream pipeline should be parallelized?
7. What performance costs can functional abstractions introduce in Java?
8. How does shared mutable state affect parallel stream execution?
9. How would you design a pure domain layer around an impure infrastructure layer?
10. How would you apply functional principles to event-driven architecture?
11. How can functional programming improve deterministic testing?
12. How would you design retry logic while keeping business logic pure?
13. How would you handle database transactions while maintaining functional boundaries?
14. How would you distinguish pure domain logic from infrastructure effects?
15. When does functional abstraction become over-engineering?

---

# 25. Quick Revision

```text
Functional Programming
│
├── Pure Functions
│   ├── Same input → Same output
│   └── No observable side effects
│
├── Referential Transparency
│   └── Expression can be replaced by its value
│
├── Immutability
│   └── State does not change after creation
│
├── Side Effects
│   └── External observable changes
│
├── First-Class Functions
│   └── Functions can be treated as values
│
├── Higher-Order Functions
│   └── Functions accept/return functions
│
├── Function Composition
│   └── Build complex behavior from smaller functions
│
├── Declarative Programming
│   └── Express what should happen
│
└── Controlled Effects
    └── Separate computation from external interactions
```

The most important mental model:

```text
              Functional Programming
                       │
          ┌────────────┴────────────┐
          ↓                         ↓
     Computation                  Effects
          │                         │
     Pure Functions          DB / Network / I/O
          │                         │
     Immutable Data          Controlled Boundaries
          │                         │
          └────────────┬────────────┘
                       ↓
                Reliable Software
```

---

# 26. Key Takeaways

* Functional programming is a **programming paradigm**, not a collection of Java APIs.
* Java is a **multi-paradigm language**, not a purely functional language.
* Pure functions produce predictable results and avoid observable side effects.
* Referential transparency allows expressions to be replaced by their values.
* Immutability reduces accidental state changes and simplifies concurrent reasoning.
* Higher-order functions allow behavior to be passed around as data.
* Function composition allows small functions to be combined into larger transformations.
* Declarative programming focuses on **what** should happen rather than every step of **how** it should happen.
* Side effects are not inherently bad; they should be **isolated and controlled**.
* Streams, lambdas, and `Optional` are Java tools for expressing functional-style code.
* Functional programming can improve testability, composability, and concurrency safety.
* Functional programming is not automatically faster or better.
* Good software engineering requires choosing the right abstraction for the problem.

---

# 27. Related Topics

* [01-Functional-Programming-Fundamentals](01-Functional-Programming-Fundamentals.md)
* [02-Imperative-vs-Functional-Programming](02-Imperative-vs-Functional-Programming.md)
* [04-Pure-Functions](04-Pure-Functions.md)
* [05-Referential-Transparency](05-Referential-Transparency.md)
* [06-Immutability](06-Immutability.md)
* [07-Side-Effects](07-Side-Effects.md)
* [08-First-Class-Functions](08-First-Class-Functions.md)
* [09-Higher-Order-Functions](09-Higher-Order-Functions.md)
* [10-Function-Composition](10-Function-Composition.md)
* [11-Lambda-Expressions](11-Lambda-Expressions.md)
* [12-Functional-Interfaces](12-Functional-Interfaces.md)
* [17-Stream-API-Fundamentals](17-Stream-API-Fundamentals.md)
* [33-Optional-Fundamentals](33-Optional-Fundamentals.md)
* [39-Functional-Programming-with-Concurrency](39-Functional-Programming-with-Concurrency.md)

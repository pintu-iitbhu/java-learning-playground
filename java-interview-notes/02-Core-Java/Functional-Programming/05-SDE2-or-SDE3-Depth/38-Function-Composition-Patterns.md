# Function Composition Patterns

## 1. Overview

Function composition is the process of combining multiple functions to create a new function.

Instead of writing one large function:

```java
Result process(Input input) {
    // validate
    // transform
    // enrich
    // calculate
    // format
}
```

we can break the logic into smaller functions:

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

and compose them into a pipeline.

Function composition is one of the most important ideas behind functional programming because it encourages:

* Small functions
* Reusability
* Separation of concerns
* Composability
* Testability
* Declarative data transformation

Java provides composition support through methods such as:

```java
Function.andThen()
Function.compose()
Consumer.andThen()
Predicate.and()
Predicate.or()
Predicate.negate()
```

---

# 2. Why Does Function Composition Matter?

Without composition, related transformations often become tightly coupled:

```java
String process(String input) {
    String trimmed = input.trim();
    String normalized = trimmed.toLowerCase();
    String validated = validate(normalized);
    return format(validated);
}
```

Composition allows the individual operations to remain independent:

```java
Function<String, String> trim = String::trim;
Function<String, String> normalize = String::toLowerCase;
Function<String, String> validate = this::validate;
Function<String, String> format = this::format;
```

Then:

```java
Function<String, String> pipeline =
        trim
            .andThen(normalize)
            .andThen(validate)
            .andThen(format);
```

The result is a reusable function.

---

# 3. Core Concept

Suppose we have:

```text
f: A → B
g: B → C
```

We can compose them:

```text
A → B → C
```

The composed function becomes:

```text
A → C
```

Conceptually:

```text
Input
  |
  v
+---------+
|    f    |
+---------+
  |
  v
Intermediate
  |
  v
+---------+
|    g    |
+---------+
  |
  v
Output
```

Mathematically:

```text
(g ∘ f)(x) = g(f(x))
```

The important point is:

> The output type of one function must be compatible with the input type of the next function.

---

# 4. Function Composition in Java

Java's `Function<T, R>` provides:

```java
Function<T, R>
```

with two important composition methods:

```java
andThen()
compose()
```

Example:

```java
Function<Integer, Integer> doubleValue =
        x -> x * 2;

Function<Integer, Integer> addTen =
        x -> x + 10;
```

Using `andThen()`:

```java
Function<Integer, Integer> pipeline =
        doubleValue.andThen(addTen);
```

Execution:

```text
5
 ↓
doubleValue
 ↓
10
 ↓
addTen
 ↓
20
```

---

# 5. `andThen()`

`andThen()` executes the current function first and the supplied function second.

Example:

```java
Function<Integer, Integer> multiplyByTwo =
        x -> x * 2;

Function<Integer, Integer> addFive =
        x -> x + 5;

Function<Integer, Integer> pipeline =
        multiplyByTwo.andThen(addFive);
```

For:

```java
pipeline.apply(10);
```

execution is:

```text
10
 ↓
multiplyByTwo
 ↓
20
 ↓
addFive
 ↓
25
```

So:

```java
multiplyByTwo.andThen(addFive)
```

means:

```text
addFive(multiplyByTwo(x))
```

---

# 6. `compose()`

`compose()` executes the supplied function first and the current function second.

Example:

```java
Function<Integer, Integer> multiplyByTwo =
        x -> x * 2;

Function<Integer, Integer> addFive =
        x -> x + 5;

Function<Integer, Integer> pipeline =
        multiplyByTwo.compose(addFive);
```

For:

```java
pipeline.apply(10);
```

execution is:

```text
10
 ↓
addFive
 ↓
15
 ↓
multiplyByTwo
 ↓
30
```

So:

```java
multiplyByTwo.compose(addFive)
```

means:

```text
multiplyByTwo(addFive(x))
```

---

# 7. `andThen()` vs `compose()`

This distinction is extremely important for interviews.

| Method       | Execution Order        |
| ------------ | ---------------------- |
| `andThen(g)` | Current function → `g` |
| `compose(g)` | `g` → Current function |

Example:

```java
f.andThen(g)
```

means:

```text
g(f(x))
```

while:

```java
f.compose(g)
```

means:

```text
f(g(x))
```

### Memory Trick

Think:

```text
andThen = do this, AND THEN do that
compose = compose supplied function BEFORE this one
```

---

# 8. Type Compatibility

Function composition requires compatible types.

Consider:

```java
Function<String, Integer> parse =
        Integer::parseInt;

Function<Integer, Double> squareRoot =
        Math::sqrt;
```

These can be composed because:

```text
parse:
String → Integer

squareRoot:
Integer → Double
```

Therefore:

```java
Function<String, Double> pipeline =
        parse.andThen(squareRoot);
```

Execution:

```text
"25"
 ↓
parse
 ↓
25
 ↓
squareRoot
 ↓
5.0
```

The composed function becomes:

```text
String → Double
```

---

# 9. Invalid Composition

Suppose:

```java
Function<String, Integer> parse =
        Integer::parseInt;

Function<Double, String> format =
        Object::toString;
```

These cannot naturally compose in this direction:

```text
String → Integer
Double → String
```

because:

```text
Integer ≠ Double
```

Function composition requires:

```text
output type of first function
        =
input type of next function
```

or a compatible type relationship supported by Java's generic method signatures.

---

# 10. Function Composition as a Pipeline

Consider:

```java
Function<String, String> trim =
        String::trim;

Function<String, String> lowercase =
        String::toLowerCase;

Function<String, String> normalize =
        trim.andThen(lowercase);
```

Then:

```java
normalize.apply("  HELLO  ");
```

produces:

```text
"  HELLO  "
      ↓
trim
      ↓
"HELLO"
      ↓
lowercase
      ↓
"hello"
```

This is a functional pipeline.

---

# 11. Building a Larger Pipeline

We can compose multiple functions:

```java
Function<String, String> pipeline =
        trim
            .andThen(String::toLowerCase)
            .andThen(this::removeSpecialCharacters)
            .andThen(this::normalizeSpaces)
            .andThen(this::format);
```

This gives a clear transformation chain:

```text
Input
 ↓
Trim
 ↓
Lowercase
 ↓
Remove special characters
 ↓
Normalize spaces
 ↓
Format
 ↓
Output
```

Each function can be independently tested.

---

# 12. Composition vs Calling Functions Directly

These two approaches can produce the same result.

### Direct calls

```java
String result =
        format(
            normalize(
                lowercase(
                    trim(input)
                )
            )
        );
```

### Composition

```java
Function<String, String> pipeline =
        trim
            .andThen(lowercase)
            .andThen(normalize)
            .andThen(format);

String result = pipeline.apply(input);
```

Composition often becomes easier to extend and reuse when the pipeline is built dynamically.

---

# 13. Higher-Order Functions and Composition

Function composition is closely related to higher-order functions.

A higher-order function can:

* accept a function as an argument
* return a function
* or both

Example:

```java
static Function<Integer, Integer> multiplier(int factor) {
    return value -> value * factor;
}
```

Usage:

```java
Function<Integer, Integer> doubleValue =
        multiplier(2);

Function<Integer, Integer> tripleValue =
        multiplier(3);
```

Now these returned functions can themselves be composed:

```java
Function<Integer, Integer> pipeline =
        multiplier(2)
                .andThen(x -> x + 10);
```

---

# 14. Predicate Composition

Composition is not limited to `Function`.

`Predicate<T>` supports:

```java
and()
or()
negate()
```

Example:

```java
Predicate<User> active =
        User::isActive;

Predicate<User> adult =
        user -> user.getAge() >= 18;
```

Compose them:

```java
Predicate<User> activeAdult =
        active.and(adult);
```

The predicate means:

```text
isActive(user)
AND
age >= 18
```

---

# 15. Predicate `and()`

```java
Predicate<Integer> positive =
        x -> x > 0;

Predicate<Integer> even =
        x -> x % 2 == 0;

Predicate<Integer> positiveEven =
        positive.and(even);
```

Examples:

```text
4  → true
-4 → false
3  → false
```

Conceptually:

```text
positive(x) && even(x)
```

---

# 16. Predicate `or()`

```java
Predicate<Integer> negative =
        x -> x < 0;

Predicate<Integer> zero =
        x -> x == 0;

Predicate<Integer> nonPositive =
        negative.or(zero);
```

This represents:

```text
negative(x) || zero(x)
```

---

# 17. Predicate `negate()`

```java
Predicate<Integer> positive =
        x -> x > 0;

Predicate<Integer> nonPositive =
        positive.negate();
```

Conceptually:

```text
!positive(x)
```

This is useful for expressing business rules declaratively.

---

# 18. Consumer Composition

`Consumer<T>` supports:

```java
andThen()
```

Example:

```java
Consumer<String> print =
        System.out::println;

Consumer<String> log =
        value -> logger.info(value);
```

Compose:

```java
Consumer<String> process =
        print.andThen(log);
```

Execution:

```text
input
 ↓
print
 ↓
log
```

Unlike `Function`, a `Consumer` does not return a value.

---

# 19. Supplier Composition

`Supplier<T>` does not provide `andThen()` directly because it produces a value but does not accept an input.

Example:

```java
Supplier<String> username =
        () -> "pintu";
```

To transform a Supplier's output, use a `Function`:

```java
Function<String, String> uppercase =
        String::toUpperCase;
```

Then:

```java
String result =
        uppercase.apply(username.get());
```

Conceptually:

```text
Supplier<T>
   ↓
T
   ↓
Function<T,R>
   ↓
R
```

---

# 20. Consumer → Function → Consumer Pipeline

Different functional interfaces can be combined manually.

Example:

```java
Supplier<String> input =
        () -> "hello";

Function<String, String> uppercase =
        String::toUpperCase;

Consumer<String> output =
        System.out::println;
```

Pipeline:

```java
String value = input.get();
String transformed = uppercase.apply(value);
output.accept(transformed);
```

Conceptually:

```text
Supplier
   ↓
Function
   ↓
Consumer
```

This pattern appears frequently in application pipelines.

---

# 21. Function Composition with Method References

Method references make composed functions highly readable.

Example:

```java
Function<String, String> normalize =
        String::trim;

Function<String, Integer> parse =
        Integer::parseInt;

Function<Integer, Double> calculate =
        Math::sqrt;
```

Compose:

```java
Function<String, Double> pipeline =
        normalize
                .andThen(parse)
                .andThen(calculate);
```

This expresses the transformation clearly:

```text
String
 ↓
trim
 ↓
Integer
 ↓
sqrt
 ↓
Double
```

---

# 22. Function Composition with Streams

Streams are essentially a common application of function composition.

Example:

```java
List<String> result = users.stream()
        .filter(User::isActive)
        .map(User::getName)
        .map(String::toUpperCase)
        .toList();
```

Conceptually:

```text
Collection
   ↓
Predicate
   ↓
Function
   ↓
Function
   ↓
Collector
```

The Stream API provides a higher-level pipeline abstraction around these transformations.

---

# 23. Function Composition vs Stream Pipelines

They are related but not identical.

### Function composition

Produces a function:

```java
Function<A, D> pipeline =
        f.andThen(g).andThen(h);
```

You can invoke it later:

```java
D result = pipeline.apply(input);
```

### Stream pipeline

Processes a stream of elements:

```java
stream
    .map(f)
    .map(g)
    .map(h)
    .toList();
```

Conceptually:

```text
Function Composition
A → B → C → D

Stream Pipeline
A₁ → B₁ → C₁ → D₁
A₂ → B₂ → C₂ → D₂
A₃ → B₃ → C₃ → D₃
```

---

# 24. Function Composition for Validation

Suppose we have:

```java
Predicate<String> notEmpty =
        value -> !value.isBlank();

Predicate<String> validLength =
        value -> value.length() <= 100;

Predicate<String> validInput =
        notEmpty.and(validLength);
```

Now validation becomes reusable:

```java
if (validInput.test(input)) {
    process(input);
}
```

More rules can be composed:

```java
Predicate<String> validInput =
        notEmpty
                .and(validLength)
                .and(this::containsAllowedCharacters);
```

This is particularly useful when business rules are independent.

---

# 25. Function Composition for Business Rules

Suppose a payment is eligible when:

```text
Customer is active
AND
Account is not blocked
AND
Amount is within limit
```

Represent each rule:

```java
Predicate<Payment> customerActive =
        payment -> payment.customer().isActive();

Predicate<Payment> accountAllowed =
        payment -> !payment.account().isBlocked();

Predicate<Payment> amountAllowed =
        payment -> payment.amount() <= 100_000;
```

Compose:

```java
Predicate<Payment> eligible =
        customerActive
                .and(accountAllowed)
                .and(amountAllowed);
```

Now:

```java
if (eligible.test(payment)) {
    process(payment);
}
```

The individual rules remain independently testable.

---

# 26. Conditional Function Composition

Sometimes the next function depends on a condition.

Example:

```java
Function<User, String> getDisplayName =
        user -> user.isPremium()
                ? getPremiumName(user)
                : getStandardName(user);
```

Another approach is to select a function first:

```java
Function<User, String> nameFunction =
        user.isPremium()
                ? this::getPremiumName
                : this::getStandardName;
```

The selected function can then participate in a larger pipeline.

---

# 27. Dynamic Function Pipelines

One powerful use of composition is building pipelines dynamically.

Example:

```java
Function<String, String> pipeline =
        Function.identity();

if (trimEnabled) {
    pipeline = pipeline.andThen(String::trim);
}

if (lowercaseEnabled) {
    pipeline = pipeline.andThen(String::toLowerCase);
}

if (normalizationEnabled) {
    pipeline = pipeline.andThen(this::normalize);
}
```

Now the pipeline is assembled based on configuration.

This is useful for:

* configurable transformations
* data processing
* rules engines
* request processing
* ETL pipelines

---

# 28. `Function.identity()`

`Function.identity()` returns a function that returns its input unchanged.

```java
Function<String, String> identity =
        Function.identity();
```

Conceptually:

```text
x → x
```

It is useful as a starting point for dynamic composition:

```java
Function<String, String> pipeline =
        Function.identity();
```

Then:

```java
pipeline = pipeline.andThen(normalize);
pipeline = pipeline.andThen(validate);
pipeline = pipeline.andThen(format);
```

---

# 29. Composition and Immutability

A composed function can be treated as a value.

```java
Function<String, String> pipeline =
        trim.andThen(lowercase);
```

Instead of changing the functions:

```text
trim
lowercase
```

we create a new function:

```text
pipeline
```

This works well with immutable design.

Functional composition therefore naturally complements:

* immutable state
* stateless functions
* thread-safe design
* reusable transformations

---

# 30. Composition and Referential Transparency

If functions are pure:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

then composition remains predictable.

```java
Function<Integer, Integer> pipeline =
        square.andThen(x -> x + 1);
```

For the same input:

```text
pipeline(5) → 26
```

every time.

But if a function contains side effects:

```java
Function<Integer, Integer> function =
        x -> {
            logger.info("called");
            counter++;
            return x * 2;
        };
```

composition becomes harder to reason about.

---

# 31. Function Composition and Side Effects

Consider:

```java
Function<String, String> log =
        value -> {
            logger.info(value);
            return value;
        };
```

Then:

```java
Function<String, String> pipeline =
        log.andThen(String::toUpperCase);
```

The function technically works, but it is no longer purely transformational because it has a logging side effect.

Side effects are sometimes necessary.

The important principle is:

> Keep side effects controlled and preferably at clear boundaries.

---

# 32. Exception-Aware Function Composition

Normal `Function` composition assumes the functions can produce their results normally.

For fallible operations:

```java
Function<String, Integer> parse =
        Integer::parseInt;
```

an exception can interrupt the pipeline.

A Result-like abstraction can make the failure explicit:

```text
Result<String>
      ↓
parse
      ↓
Result<Integer>
      ↓
transform
      ↓
Result<Output>
```

This connects function composition directly with functional exception handling.

See:

```text
37-Functional-Exception-Handling.md
```

for a deeper discussion.

---

# 33. Composition with `Optional`

`Optional` provides composition-oriented operations:

```java
map()
flatMap()
filter()
```

Example:

```java
Optional<String> result =
        Optional.of("hello")
                .map(String::trim)
                .map(String::toUpperCase)
                .filter(value -> value.length() > 3);
```

Conceptually:

```text
Optional<String>
       ↓
map
       ↓
Optional<String>
       ↓
map
       ↓
Optional<String>
       ↓
filter
       ↓
Optional<String>
```

This is another example of composing transformations while carrying contextual information.

---

# 34. Composition with `flatMap()`

Suppose a function already returns an Optional:

```java
Function<User, Optional<Address>> findAddress;
```

Using `map()` would produce:

```java
Optional<Optional<Address>>
```

Instead:

```java
optionalUser.flatMap(findAddress);
```

produces:

```java
Optional<Address>
```

The general principle is:

```text
map
T → R

flatMap
T → Container<R>
```

and flattening avoids nested containers.

---

# 35. Composition Patterns

Several patterns appear repeatedly in production systems.

### Pattern 1 — Linear Transformation

```text
A → B → C → D
```

Example:

```java
trim
    .andThen(normalize)
    .andThen(format);
```

---

### Pattern 2 — Validation Composition

```text
Predicate A
    AND
Predicate B
    AND
Predicate C
```

Example:

```java
validAge
    .and(validStatus)
    .and(validAccount);
```

---

### Pattern 3 — Conditional Pipeline

```text
Input
  ↓
Condition
  ↓
Function A OR Function B
```

---

### Pattern 4 — Error-Aware Pipeline

```text
Result<A>
    ↓
Result<B>
    ↓
Result<C>
```

---

### Pattern 5 — Collection Pipeline

```text
Collection
    ↓
filter
    ↓
map
    ↓
collect
```

---

### Pattern 6 — Side-Effect Boundary

```text
Pure transformations
       ↓
Business decision
       ↓
Side effect
```

---

# 36. Composition vs Inheritance

Function composition often provides a more flexible alternative to creating many subclasses.

Instead of:

```text
BaseProcessor
    |
    +-- ValidationProcessor
    |
    +-- NormalizationProcessor
    |
    +-- FormattingProcessor
```

we can compose behaviors:

```text
validate
   ↓
normalize
   ↓
format
```

This is related to the broader software design principle:

> Prefer composition over inheritance when behavior can be assembled independently.

---

# 37. Composition and the Strategy Pattern

Suppose we need different pricing strategies:

```java
Function<Order, BigDecimal> standardPrice =
        this::calculateStandardPrice;

Function<Order, BigDecimal> premiumPrice =
        this::calculatePremiumPrice;
```

The function itself can act as the strategy:

```java
Function<Order, BigDecimal> pricingStrategy;
```

Then:

```java
BigDecimal price =
        pricingStrategy.apply(order);
```

This can eliminate simple strategy classes when the behavior is small and stateless.

---

# 38. Composition and Decorator-Style Behavior

Functions can also decorate behavior.

Example:

```java
Function<Order, Order> validate =
        this::validate;

Function<Order, Order> log =
        order -> {
            logger.info("Processing {}", order.id());
            return order;
        };
```

Compose:

```java
Function<Order, Order> pipeline =
        log.andThen(validate);
```

Additional behavior can be inserted without modifying the original function.

---

# 39. Avoid Over-Composition

Composition is powerful, but excessive composition can hurt readability.

Avoid turning simple logic into:

```java
Function<A, Z> pipeline =
        f1
        .andThen(f2)
        .andThen(f3)
        .andThen(f4)
        .andThen(f5)
        .andThen(f6)
        .andThen(f7)
        .andThen(f8);
```

if the resulting pipeline is difficult to understand.

Prefer meaningful stages:

```java
Function<Input, ValidatedInput> validationPipeline =
        validate
                .andThen(normalize)
                .andThen(enrich);
```

Then:

```java
Function<Input, Output> processingPipeline =
        validationPipeline
                .andThen(calculate)
                .andThen(format);
```

Good composition should improve readability, not reduce it.

---

# 40. Common Mistakes

## 40.1 Confusing `compose()` and `andThen()`

Wrong mental model:

```java
f.compose(g)
```

means:

```text
f → g
```

Correct:

```text
g → f
```

---

## 40.2 Ignoring Type Compatibility

Composition requires compatible function boundaries.

```text
A → B
B → C
```

works naturally.

```text
A → B
D → C
```

does not.

---

## 40.3 Creating Huge Pipelines

A pipeline with too many stages can become harder to understand than ordinary code.

---

## 40.4 Hiding Side Effects

A function that looks like a transformation but performs:

* database writes
* network calls
* mutable state updates

can surprise callers.

---

## 40.5 Using Composition Where Imperative Code Is Clearer

Functional composition is a tool, not a rule.

---

# 41. Best Practices

### 1. Keep functions small

Prefer:

```java
validate
normalize
transform
format
```

over one giant function.

### 2. Make function boundaries meaningful

A function should represent a meaningful operation.

### 3. Prefer pure functions where practical

Pure functions are easier to compose and test.

### 4. Keep types clear

Good types make composition easier to understand.

### 5. Use method references when they improve readability

```java
.map(User::getName)
```

can be clearer than:

```java
.map(user -> user.getName())
```

### 6. Use `andThen()` when reading the pipeline left-to-right

```java
f.andThen(g).andThen(h)
```

### 7. Use `compose()` when building a function around an existing function

```java
f.compose(g)
```

### 8. Separate side effects

Keep external effects at clear boundaries.

### 9. Avoid accidental shared mutable state

Especially when composed functions are reused concurrently.

### 10. Don't over-engineer

Use composition when it provides a real benefit.

---

# 42. Performance Considerations

Function composition usually has very small overhead for ordinary application code.

Potential overhead can come from:

* lambda invocation
* additional function objects
* boxing
* deep chains
* stream abstraction
* object allocation

For example:

```java
Function<Integer, Integer> pipeline =
        f.andThen(g).andThen(h);
```

may involve several function objects.

In most business applications, this is negligible.

However, for:

* extremely hot loops
* low-latency systems
* high-frequency numerical processing
* allocation-sensitive code

measure before introducing large abstraction chains.

The key principle is:

> Prefer clear composition first; optimize only when profiling demonstrates a real bottleneck.

---

# 43. Concurrency Considerations

Composed functions are naturally easier to reuse concurrently when they are:

* stateless
* immutable
* pure

For example:

```java
Function<Integer, Integer> square =
        x -> x * x;
```

is naturally safe to reuse across threads.

But:

```java
AtomicInteger counter = new AtomicInteger();

Function<Integer, Integer> function =
        x -> {
            counter.incrementAndGet();
            return x * 2;
        };
```

contains shared state.

Although `AtomicInteger` makes the increment thread-safe, the function is no longer pure.

At SDE-3 level, distinguish:

```text
Thread-safe
```

from:

```text
Pure
```

They are not the same concept.

---

# 44. Real-World Backend Example

Consider request processing:

```text
HTTP Request
    ↓
Parse
    ↓
Validate
    ↓
Normalize
    ↓
Authorize
    ↓
Business Logic
    ↓
Response
```

Individual operations can be modeled as functions:

```java
Function<Request, ParsedRequest> parse =
        this::parse;

Function<ParsedRequest, ValidatedRequest> validate =
        this::validate;

Function<ValidatedRequest, AuthorizedRequest> authorize =
        this::authorize;
```

Then:

```java
Function<Request, AuthorizedRequest> pipeline =
        parse
                .andThen(validate)
                .andThen(authorize);
```

This makes the flow explicit and gives each stage an independent responsibility.

In a production system, however, stages involving network/database calls will usually need richer abstractions than plain `Function`, such as:

* `CompletableFuture`
* Result types
* reactive types
* domain-specific service abstractions

---

# 45. Real-World Data Processing Example

Suppose an application processes customer records:

```text
Raw Record
    ↓
Trim Fields
    ↓
Normalize
    ↓
Validate
    ↓
Transform
    ↓
Persist
```

A transformation pipeline might be:

```java
Function<CustomerRecord, CustomerRecord> normalize =
        this::normalize;

Function<CustomerRecord, ValidatedCustomer> validate =
        this::validate;

Function<ValidatedCustomer, Customer> transform =
        this::transform;
```

Then:

```java
Function<CustomerRecord, Customer> pipeline =
        normalize
                .andThen(validate)
                .andThen(transform);
```

This provides a clear boundary between:

```text
raw data
```

and:

```text
domain model
```

---

# 46. Composition and Testing

One of the biggest benefits of composition is testability.

Instead of testing one giant method:

```java
processEverything()
```

we can test:

```java
validate()
normalize()
transform()
format()
```

individually.

Then test the composition:

```java
pipeline.apply(input);
```

This gives two levels of confidence:

```text
Unit Tests
   ↓
Individual Functions

Integration/Composition Tests
   ↓
Combined Pipeline
```

---

# 47. Interview Questions

## SDE-1

### Q1. What is function composition?

Combining multiple functions so that the output of one becomes the input of another.

---

### Q2. What is the difference between `andThen()` and `compose()`?

```java
f.andThen(g)
```

executes:

```text
f → g
```

while:

```java
f.compose(g)
```

executes:

```text
g → f
```

---

### Q3. What does `Function.identity()` do?

It returns a function that returns its input unchanged.

```java
Function.identity()
```

is conceptually:

```text
x → x
```

---

### Q4. Can Predicates be composed?

Yes.

Using:

```java
and()
or()
negate()
```

---

### Q5. Can Consumers be composed?

Yes.

`Consumer` supports:

```java
andThen()
```

---

## SDE-2

### Q6. Why is function composition useful?

It allows complex behavior to be constructed from small, reusable, independently testable functions.

---

### Q7. How does function composition relate to Stream API?

Stream pipelines apply a sequence of functional transformations such as:

```text
filter → map → reduce
```

which is conceptually similar to composing functions over a collection of elements.

---

### Q8. When would you use `compose()` instead of `andThen()`?

Use `compose()` when the supplied function should execute before the current function.

---

### Q9. How does function composition work with different input/output types?

The output of one function must be compatible with the input of the next:

```text
A → B
B → C
```

can compose into:

```text
A → C
```

---

### Q10. How would you dynamically construct a processing pipeline?

Start with:

```java
Function.identity()
```

and conditionally add transformations using:

```java
andThen()
```

---

### Q11. How can Predicate composition represent business rules?

Individual rules can be combined with:

```java
and()
or()
negate()
```

creating a reusable business-rule predicate.

---

## SDE-3

### Q12. What makes a function easy to compose?

Good composable functions are generally:

* small
* focused
* predictable
* stateless
* type-compatible
* preferably pure

---

### Q13. What problems can excessive function composition create?

It can lead to:

* difficult debugging
* unclear control flow
* deeply nested abstractions
* hidden side effects
* difficult stack traces
* unnecessary allocations

---

### Q14. How does function composition relate to immutability?

Composed functions can be represented as immutable values, and stateless functions can safely be reused without coordinating mutable shared state.

---

### Q15. Is a composed function automatically thread-safe?

No.

Thread safety depends on the behavior and state accessed by the composed functions.

---

### Q16. Is a thread-safe function necessarily pure?

No.

A function can safely modify synchronized or atomic shared state while still having side effects.

---

### Q17. How would you compose operations that can fail?

Use an abstraction such as:

```text
Result<T>
Optional<T>
CompletableFuture<T>
```

depending on the semantics of the operation.

---

### Q18. How would you design a configurable processing pipeline?

Represent each transformation as a function and dynamically compose the required functions:

```java
Function<Input, Output> pipeline =
        Function.identity();
```

Then add stages based on configuration.

---

### Q19. When should function composition not be used?

Avoid it when:

* imperative code is significantly clearer
* the pipeline hides important side effects
* the abstraction adds unnecessary complexity
* debugging becomes harder
* performance profiling demonstrates meaningful overhead

---

### Q20. How does composition support the "composition over inheritance" principle?

Behavior can be assembled from independent functions rather than creating a large inheritance hierarchy for every combination of behavior.

---

# 48. Quick Revision

```text
Function Composition
│
├── Core Idea
│   └── Combine functions into larger functions
│
├── Function
│   ├── andThen()
│   └── compose()
│
├── andThen()
│   └── f → g
│
├── compose()
│   └── g → f
│
├── Predicate
│   ├── and()
│   ├── or()
│   └── negate()
│
├── Consumer
│   └── andThen()
│
├── Function.identity()
│   └── x → x
│
├── Common Patterns
│   ├── Transformation Pipeline
│   ├── Validation Composition
│   ├── Conditional Pipeline
│   ├── Error-Aware Pipeline
│   └── Dynamic Pipeline
│
├── Benefits
│   ├── Reusability
│   ├── Testability
│   ├── Separation of Concerns
│   └── Declarative Design
│
└── SDE-3
    ├── Immutability
    ├── Concurrency
    ├── Side Effects
    ├── Error Modeling
    ├── Performance
    └── Composition vs Inheritance
```

---

# 49. Key Takeaways

1. **Function composition combines small functions into larger reusable functions.**
2. `andThen()` executes the current function first.
3. `compose()` executes the supplied function first.
4. Composition requires compatible function types.
5. `Predicate` supports logical composition through `and()`, `or()`, and `negate()`.
6. `Consumer` supports sequential composition through `andThen()`.
7. `Function.identity()` is useful when dynamically building pipelines.
8. Stream pipelines are closely related to functional composition.
9. Pure and stateless functions are easier to compose and safely reuse.
10. Composition works particularly well with immutable designs.
11. Error-aware composition can use `Optional`, Result-like types, or `CompletableFuture`.
12. Function composition is a tool—not a requirement to eliminate imperative code.
13. Excessive composition can hurt readability and debuggability.
14. At SDE-3 level, composition should be evaluated alongside **side effects, concurrency, error semantics, performance, and maintainability**.

---

# 50. Related Topics

* [08-First-Class-Functions](../01-Functional-Programming-Fundamentals/08-First-Class-Functions.md)
* [09-Higher-Order-Functions](../01-Functional-Programming-Fundamentals/09-Higher-Order-Functions.md)
* [10-Function-Composition](../01-Functional-Programming-Fundamentals/10-Function-Composition.md)
* [11-Lambda-Expressions](../02-Java-Functional-Features/11-Lambda-Expressions.md)
* [14-Method-References](../02-Java-Functional-Features/14-Method-References.md)
* [17-Stream-API-Fundamentals](../03-Stream-API/17-Stream-API-Fundamentals.md)
* [37-Functional-Exception-Handling](./37-Functional-Exception-Handling.md)
* [39-Functional-Programming-with-Concurrency](./39-Functional-Programming-with-Concurrency.md)
* [40-Immutability-and-Concurrency](./40-Immutability-and-Concurrency.md)
* [43-Performance-Considerations](./43-Performance-Considerations.md)
* [44-Common-Mistakes-and-Anti-Patterns](./44-Common-Mistakes-and-Anti-Patterns.md)

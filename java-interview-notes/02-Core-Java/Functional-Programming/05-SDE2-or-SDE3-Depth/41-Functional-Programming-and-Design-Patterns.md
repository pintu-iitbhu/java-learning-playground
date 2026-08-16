# Functional Programming and Design Patterns

## 1. Overview

Functional programming changes how we approach software design.

Traditional object-oriented design often models behavior using:

* Classes
* Interfaces
* Inheritance
* Encapsulation
* Polymorphism
* Design patterns

Functional programming often models behavior using:

* Functions
* Function composition
* Higher-order functions
* Immutable data
* Declarative transformations
* Pipelines

This does **not** mean that functional programming replaces object-oriented design patterns.

Instead:

> **Functional programming can simplify, replace, or complement several traditional design patterns.**

For example:

```text
Strategy Pattern
        ↓
Function<T, R>

Decorator Pattern
        ↓
Function composition

Command Pattern
        ↓
Consumer<T> / Runnable

Factory Pattern
        ↓
Supplier<T> / Function<T, R>

Template Method
        ↓
Higher-order functions
```

Understanding these relationships is valuable for SDE-2/SDE-3 interviews because it helps you choose the simplest abstraction for a given problem.

---

# 2. Why Does This Matter?

Design patterns are not goals by themselves.

A common mistake is:

```text
Problem
  ↓
Search for design pattern
  ↓
Create interfaces/classes
  ↓
Add abstraction
```

A better approach is:

```text
Problem
  ↓
Identify variation
  ↓
Identify behavior
  ↓
Choose simplest abstraction
  ↓
Function / Composition / Class / Pattern
```

Sometimes the correct solution is a full design pattern.

Sometimes a function is enough.

---

# 3. Functional Programming vs Object-Oriented Programming

### Object-oriented approach

Behavior is typically associated with objects:

```java
interface PricingStrategy {
    BigDecimal calculate(Order order);
}
```

Implementations:

```java
class StandardPricing implements PricingStrategy {
    ...
}

class PremiumPricing implements PricingStrategy {
    ...
}
```

### Functional approach

The behavior can be represented directly as:

```java
Function<Order, BigDecimal> pricingStrategy;
```

Implementations:

```java
Function<Order, BigDecimal> standardPricing =
        this::calculateStandardPrice;

Function<Order, BigDecimal> premiumPricing =
        this::calculatePremiumPrice;
```

The underlying design idea is similar:

```text
Strategy
```

but the implementation is different.

---

# 4. Functional Programming Does Not Eliminate Design Patterns

Patterns still exist.

Functional programming simply gives us additional ways to implement them.

For example:

```text
Design Pattern
      |
      +── Object-oriented implementation
      |
      +── Functional implementation
```

The important skill is understanding the **problem solved by the pattern**, not memorizing a particular class diagram.

---

# 5. Strategy Pattern

The Strategy Pattern encapsulates interchangeable algorithms behind a common interface.

Traditional implementation:

```java
interface DiscountStrategy {
    BigDecimal calculate(Order order);
}
```

Implementations:

```java
class RegularDiscount implements DiscountStrategy {

    @Override
    public BigDecimal calculate(Order order) {
        return calculateRegular(order);
    }
}
```

```java
class PremiumDiscount implements DiscountStrategy {

    @Override
    public BigDecimal calculate(Order order) {
        return calculatePremium(order);
    }
}
```

---

# 6. Strategy Pattern with Functions

If the strategy is simply a function:

```java
Function<Order, BigDecimal> discountStrategy;
```

We can define:

```java
Function<Order, BigDecimal> regularDiscount =
        this::calculateRegular;

Function<Order, BigDecimal> premiumDiscount =
        this::calculatePremium;
```

Then select one:

```java
Function<Order, BigDecimal> strategy =
        customer.isPremium()
                ? premiumDiscount
                : regularDiscount;
```

Apply:

```java
BigDecimal discount =
        strategy.apply(order);
```

This can remove several classes when the behavior is simple.

---

# 7. When Function-Based Strategy Is Better

Use a function when:

* behavior is small
* behavior is stateless
* there are few implementations
* no additional metadata is required
* the strategy does not need a complex lifecycle

Example:

```java
Function<Order, BigDecimal> calculatePrice =
        order -> order.amount().multiply(rate);
```

A full Strategy class may be unnecessary.

---

# 8. When a Strategy Class Is Better

Use a class/interface when the strategy has:

* Multiple related operations
* Configuration
* Dependencies
* Lifecycle requirements
* Complex state
* Significant domain behavior

For example:

```java
interface PaymentStrategy {

    PaymentResult authorize(Payment payment);

    PaymentResult capture(Payment payment);

    void refund(Payment payment);
}
```

This is more than a simple function.

A functional interface would likely be too restrictive.

---

# 9. Strategy Pattern: Interview Insight

A good interview answer is not:

> "Use a lambda because functional programming is better."

Instead:

> "If the variation is a single stateless operation, I can represent the Strategy as a `Function`. If the strategy contains multiple operations, dependencies, or lifecycle/state, I would use an interface/class."

This demonstrates design judgment.

---

# 10. Factory Pattern

The Factory Pattern encapsulates object creation.

Traditional:

```java
interface PaymentProcessor {
    void process(Payment payment);
}
```

Factory:

```java
class PaymentProcessorFactory {

    PaymentProcessor create(PaymentType type) {
        ...
    }
}
```

Functional programming can simplify simple factories.

---

# 11. Factory Using `Supplier`

Suppose constructors require no arguments:

```java
Map<PaymentType, Supplier<PaymentProcessor>> processors =
        Map.of(
                PaymentType.CARD,
                CardPaymentProcessor::new,

                PaymentType.UPI,
                UpiPaymentProcessor::new
        );
```

Creation becomes:

```java
PaymentProcessor processor =
        processors.get(type).get();
```

Conceptually:

```text
PaymentType
    ↓
Supplier
    ↓
Object
```

---

# 12. Factory Using `Function`

If construction requires an argument:

```java
Map<PaymentType, Function<Config, PaymentProcessor>> factories =
        Map.of(
                PaymentType.CARD,
                CardPaymentProcessor::new,

                PaymentType.UPI,
                UpiPaymentProcessor::new
        );
```

Then:

```java
PaymentProcessor processor =
        factories.get(type).apply(config);
```

This turns object creation into data-driven configuration.

---

# 13. Factory Pattern vs Dependency Injection

A function-based factory is useful for local object selection.

But in a production Spring application, complex object creation may be better handled through:

* Dependency Injection
* Bean configuration
* Factory components
* Registry patterns

Functional programming does not automatically replace dependency injection.

---

# 14. Decorator Pattern

The Decorator Pattern adds behavior around an existing component without modifying it.

Traditional:

```text
Service
  ↓
LoggingDecorator
  ↓
MetricsDecorator
  ↓
CachingDecorator
```

Functional composition provides a natural equivalent.

---

# 15. Decorator with Functions

Suppose:

```java
Function<Request, Response> service =
        this::process;
```

Logging decorator:

```java
Function<Request, Response> withLogging =
        request -> {
            log.info("Processing {}", request);
            return service.apply(request);
        };
```

Metrics decorator:

```java
Function<Request, Response> withMetrics =
        request -> {
            long start = System.nanoTime();

            try {
                return withLogging.apply(request);
            } finally {
                recordLatency(System.nanoTime() - start);
            }
        };
```

Now:

```text
Request
   ↓
Metrics
   ↓
Logging
   ↓
Service
   ↓
Response
```

This is function-based decoration.

---

# 16. Generic Function Decorator

We can create reusable decorators.

```java
static <T, R> Function<T, R> withLogging(
        Function<T, R> function) {

    return input -> {
        System.out.println("Input: " + input);

        R result = function.apply(input);

        System.out.println("Output: " + result);

        return result;
    };
}
```

Usage:

```java
Function<Request, Response> decorated =
        withLogging(this::process);
```

This demonstrates a powerful functional pattern:

```text
Function
   ↓
Decorator Function
   ↓
New Function
```

---

# 17. Decorator Composition

Multiple decorators can be combined:

```text
Request
   ↓
Authentication
   ↓
Logging
   ↓
Metrics
   ↓
Caching
   ↓
Business Logic
```

This is essentially function composition around a core function.

---

# 18. Command Pattern

The Command Pattern encapsulates an operation as an object.

Traditional:

```java
interface Command {
    void execute();
}
```

Functional equivalent:

```java
Runnable command;
```

Example:

```java
Runnable command =
        () -> paymentService.process(payment);
```

Execute:

```java
command.run();
```

If an input is required:

```java
Consumer<Payment> command =
        paymentService::process;
```

Conceptually:

```text
Command
    ↓
Runnable / Consumer
```

---

# 19. Command Pattern with Deferred Execution

Functional values can represent operations that will execute later.

```java
Runnable command =
        () -> sendEmail(user);
```

Creating the lambda does not execute it.

Execution occurs when:

```java
command.run();
```

This is useful for:

* Queues
* Task scheduling
* Executors
* Event handlers
* Callback mechanisms

---

# 20. Template Method Pattern

The Template Method Pattern defines an algorithm skeleton while allowing subclasses to customize certain steps.

Traditional:

```java
abstract class DataProcessor {

    final void process() {
        load();
        transform();
        save();
    }

    abstract void load();

    abstract void transform();

    abstract void save();
}
```

Functional programming can represent the customizable steps as functions.

---

# 21. Functional Template Method

Instead of subclassing:

```java
static <T, R> R process(
        Supplier<T> load,
        Function<T, R> transform,
        Consumer<R> save) {

    T data = load.get();

    R result = transform.apply(data);

    save.accept(result);

    return result;
}
```

Usage:

```java
process(
        this::loadData,
        this::transformData,
        this::saveData
);
```

The algorithm remains fixed:

```text
load
 ↓
transform
 ↓
save
```

while behavior is injected as functions.

---

# 22. Template Method: OO vs Functional

### Object-oriented

```text
Base Class
   ↓
Subclass overrides steps
```

### Functional

```text
Template Function
   ↓
Functions supplied as parameters
```

The functional version can be more flexible when the customization is simple behavior rather than a full object hierarchy.

---

# 23. Chain of Responsibility

The Chain of Responsibility Pattern passes a request through a sequence of handlers.

Traditional:

```text
Handler A
   ↓
Handler B
   ↓
Handler C
   ↓
Handler D
```

Functional programming can model handlers as functions.

For example:

```java
Function<Request, Request> validate =
        this::validate;

Function<Request, Request> normalize =
        this::normalize;

Function<Request, Request> authorize =
        this::authorize;
```

Compose:

```java
Function<Request, Request> pipeline =
        validate
                .andThen(normalize)
                .andThen(authorize);
```

---

# 24. Chain of Responsibility with Conditional Handling

Some chains should stop when a handler handles the request.

This can be modeled using a Result-like type:

```text
HandlerResult
   |
   +── Handled
   |
   +── Continue
   |
   +── Failure
```

Then each handler can explicitly communicate what should happen next.

This is often more expressive than simply composing `Function<T, T>` when control flow is complex.

---

# 25. Observer Pattern

The Observer Pattern allows objects to subscribe to events.

Traditional:

```java
interface Observer {
    void update(Event event);
}
```

Functional equivalent:

```java
Consumer<Event> observer;
```

Register:

```java
observers.add(event ->
        notificationService.send(event));
```

Publish:

```java
observers.forEach(observer ->
        observer.accept(event));
```

Conceptually:

```text
Event
  ↓
Consumer 1
Consumer 2
Consumer 3
```

---

# 26. Functional Observer Example

```java
List<Consumer<Order>> listeners =
        new ArrayList<>();

listeners.add(this::sendNotification);
listeners.add(this::updateMetrics);
listeners.add(this::audit);

listeners.forEach(listener ->
        listener.accept(order));
```

This is a lightweight implementation of observer-style behavior.

However, production event systems may require more infrastructure:

* asynchronous delivery
* retries
* persistence
* ordering
* backpressure
* dead-letter handling

A list of Consumers is not a replacement for Kafka or another event broker.

---

# 27. Null Object Pattern and Optional

The Null Object Pattern provides a harmless object instead of `null`.

Functional programming often uses:

```java
Optional<T>
```

to represent absence explicitly.

Instead of:

```java
User user = findUser(id);

if (user != null) {
    process(user);
}
```

we can use:

```java
findUser(id)
        .ifPresent(this::process);
```

This does not exactly implement Null Object, but it addresses a similar problem:

```text
absence
```

without using `null`.

---

# 28. Adapter Pattern

The Adapter Pattern converts one interface into another.

Functional interfaces can act as lightweight adapters.

Suppose:

```java
interface LegacyProcessor {
    String process(String input);
}
```

and we have:

```java
Function<String, String> processor =
        this::process;
```

Adapter:

```java
LegacyProcessor adapter =
        processor::apply;
```

Conceptually:

```text
Function<T,R>
     ↓
Adapter
     ↓
Existing Interface
```

This is particularly useful when integrating functional code with older APIs.

---

# 29. Command + Strategy + Factory

Functional programming allows multiple patterns to combine naturally.

Suppose:

```text
PaymentType
    ↓
Factory
    ↓
Strategy
    ↓
Function
    ↓
Execution
```

Example:

```java
Map<PaymentType, Function<Payment, PaymentResult>> processors =
        Map.of(
                PaymentType.CARD,
                this::processCard,

                PaymentType.UPI,
                this::processUpi
        );
```

Then:

```java
PaymentResult result =
        processors.get(payment.type())
                .apply(payment);
```

This single map can effectively provide:

* Factory-like selection
* Strategy-like behavior
* Command-like execution

without requiring a large class hierarchy.

---

# 30. Functional Registry Pattern

A registry maps keys to behavior.

Example:

```java
Map<String, Function<Request, Response>> handlers =
        new HashMap<>();
```

Register:

```java
handlers.put("CREATE", this::create);
handlers.put("UPDATE", this::update);
handlers.put("DELETE", this::delete);
```

Dispatch:

```java
Function<Request, Response> handler =
        handlers.get(request.type());

Response response =
        handler.apply(request);
```

This pattern is extremely useful for:

* command dispatch
* message processing
* HTTP routing
* event handling
* payment-type processing

---

# 31. Replacing Large `if-else` Chains

Instead of:

```java
if (type == CARD) {
    processCard();
} else if (type == UPI) {
    processUpi();
} else if (type == BANK_TRANSFER) {
    processBankTransfer();
}
```

use:

```java
Map<PaymentType, Consumer<Payment>> handlers =
        Map.of(
                CARD, this::processCard,
                UPI, this::processUpi,
                BANK_TRANSFER, this::processBankTransfer
        );
```

Then:

```java
handlers.get(payment.type())
        .accept(payment);
```

This can make behavior more declarative.

However, the map should not be used blindly when each branch has substantially different business workflows.

---

# 32. State Pattern

The State Pattern changes behavior based on the current state.

Traditional:

```text
Payment
  |
  +── CreatedState
  +── ProcessingState
  +── CompletedState
  +── FailedState
```

A functional approach can represent transitions explicitly.

```java
Function<Payment, Payment> process =
        payment -> switch (payment.status()) {
            case CREATED -> startProcessing(payment);
            case PROCESSING -> continueProcessing(payment);
            case COMPLETED -> payment;
            case FAILED -> retry(payment);
        };
```

For complex state machines, however, explicit state objects or a state-machine abstraction may be clearer.

---

# 33. State Machines and Function Composition

A state transition can be modeled as:

```text
State + Event
      ↓
Transition Function
      ↓
New State
```

For example:

```java
Function<PaymentEvent, PaymentState> transition;
```

Conceptually:

```text
Current State
      +
Event
      ↓
Transition
      ↓
New State
```

This model is particularly useful for:

* workflows
* order processing
* payment lifecycles
* distributed state machines

---

# 34. Specification Pattern

The Specification Pattern represents business rules as composable predicates.

Example:

```java
Predicate<Order> highValue =
        order -> order.amount().compareTo(
                new BigDecimal("10000")) > 0;

Predicate<Order> premiumCustomer =
        order -> order.customer().isPremium();
```

Compose:

```java
Predicate<Order> eligible =
        highValue.and(premiumCustomer);
```

This is one of the strongest natural relationships between functional programming and design patterns.

---

# 35. Functional Specification Pattern

A reusable specification abstraction can be:

```java
@FunctionalInterface
interface Specification<T> extends Predicate<T> {

    default Specification<T> and(
            Specification<T> other) {

        return value ->
                this.test(value) &&
                other.test(value);
    }
}
```

Now:

```java
Specification<Order> eligible =
        highValue
                .and(premiumCustomer)
                .and(validAccount);
```

Business rules become composable values.

---

# 36. Functional Programming and SOLID

Functional programming also relates to SOLID principles.

### Single Responsibility Principle

Small functions naturally encourage focused responsibilities.

```text
validate()
normalize()
calculate()
format()
```

### Open/Closed Principle

Behavior can sometimes be extended by composing new functions instead of modifying existing ones.

### Liskov Substitution

Less relevant when replacing inheritance with functions.

### Interface Segregation

Small functional interfaces naturally encourage narrow contracts.

### Dependency Inversion

Functions can be passed as dependencies:

```java
Function<Order, BigDecimal> pricingStrategy
```

rather than hardcoding a concrete implementation.

---

# 37. Dependency Injection with Functions

Suppose:

```java
class OrderService {

    private final Function<Order, BigDecimal> pricing;

    OrderService(Function<Order, BigDecimal> pricing) {
        this.pricing = pricing;
    }

    BigDecimal calculate(Order order) {
        return pricing.apply(order);
    }
}
```

Now the dependency is explicit.

Testing:

```java
Function<Order, BigDecimal> fakePricing =
        order -> BigDecimal.TEN;
```

Production:

```java
Function<Order, BigDecimal> realPricing =
        this::calculateRealPrice;
```

This can simplify dependency injection for small behavior units.

---

# 38. Functional Programming and Dependency Inversion

Traditional:

```text
Service
   ↓
Interface
   ↓
Implementation
```

Functional:

```text
Service
   ↓
Function<T,R>
```

The service depends on an abstraction of behavior rather than a concrete implementation.

This is useful when the dependency is genuinely a single operation.

---

# 39. Functional Programming and Composition Over Inheritance

A class hierarchy can grow quickly:

```text
BaseProcessor
   |
   +-- LoggedProcessor
   |     |
   |     +-- CachedLoggedProcessor
   |
   +-- ValidatedProcessor
```

This can become difficult to maintain.

Functional composition can instead build behavior:

```text
validate
   ↓
log
   ↓
cache
   ↓
process
```

The behavior is assembled at runtime.

This is one reason composition can be preferable to inheritance for cross-cutting behavior.

---

# 40. Functional Design and Clean Architecture

Functional principles can help separate:

```text
Pure business logic
```

from:

```text
Infrastructure effects
```

For example:

```text
Controller
   ↓
Application Service
   ↓
Pure Domain Logic
   ↓
Decision
   ↓
Repository / Kafka / External API
```

Pure domain logic can be easier to test because it does not depend directly on:

* Database
* Network
* Clock
* Filesystem
* Global mutable state

---

# 41. Functional Core, Imperative Shell

A powerful architecture pattern is:

> **Functional Core, Imperative Shell**

### Functional Core

Contains:

* Pure functions
* Immutable data
* Business rules
* Deterministic transformations

### Imperative Shell

Contains:

* Database access
* HTTP calls
* Kafka
* Logging
* Metrics
* Configuration
* Time
* Randomness

Conceptually:

```text
        Imperative Shell
               ↓
      ┌─────────────────┐
      │ Functional Core │
      │                 │
      │ Pure Business   │
      │ Logic           │
      └─────────────────┘
               ↓
        Imperative Shell
```

This is highly relevant to production backend design.

---

# 42. Functional Core Example

Instead of:

```java
public void processOrder(Order order) {

    repository.save(order);

    BigDecimal discount =
            pricingService.calculate(order);

    emailService.send(...);

    metrics.increment(...);
}
```

separate the pure calculation:

```java
OrderResult calculateOrder(Order order) {
    // pure business logic
}
```

Then infrastructure code handles effects:

```java
OrderResult result =
        calculateOrder(order);

repository.save(result);
emailService.send(result);
metrics.record(result);
```

This separation improves:

* Testability
* Reasoning
* Concurrency
* Maintainability

---

# 43. Functional Programming and Event Sourcing

Event sourcing represents changes as events:

```text
Event 1
Event 2
Event 3
...
```

A pure reducer can transform events into state:

```java
State apply(State state, Event event)
```

Conceptually:

```text
State + Event
      ↓
Pure Reducer
      ↓
New State
```

Example:

```text
Initial State
     ↓
PaymentCreated
     ↓
PaymentValidated
     ↓
PaymentCompleted
     ↓
Final State
```

This is a functional programming pattern applied to system architecture.

---

# 44. Reducer Pattern

A reducer is a function:

```text
(State, Event) → State
```

Example:

```java
static PaymentState reduce(
        PaymentState state,
        PaymentEvent event) {

    return switch (event) {
        case PaymentCreated e ->
                state.created();

        case PaymentCompleted e ->
                state.completed();

        case PaymentFailed e ->
                state.failed();
    };
}
```

The reducer can be pure.

That means:

```text
same state + same event
        ↓
same next state
```

This provides excellent testability.

---

# 45. Functional Programming and CQRS

Functional techniques can complement CQRS.

For example:

```text
Command
   ↓
Command Handler
   ↓
Events
   ↓
Reducer / Projection
   ↓
Read Model
```

Pure functions can be used for:

* Validation
* State transitions
* Projections
* Transformations
* Business rules

Infrastructure remains responsible for:

* Persistence
* Messaging
* Transactions
* Delivery

---

# 46. Pattern Selection Guidelines

A useful decision framework:

```text
Is behavior a single operation?
        |
       Yes
        ↓
Use Function / Predicate / Consumer

       No
        |
        v
Does behavior have multiple operations,
state, dependencies, or lifecycle?
        |
       Yes
        ↓
Use Interface / Class / Strategy

Need to combine behavior?
        |
        v
Use Composition / Decorator

Need object creation?
        |
        v
Use Factory / Supplier / Function

Need a sequence of handlers?
        |
        v
Use Composition / Chain

Need business rules?
        |
        v
Use Predicate / Specification

Need complex state transitions?
        |
        v
Use State Machine / State Pattern
```

---

# 47. When Functional Abstractions Become Too Small

A common mistake is forcing everything into:

```java
Function<T, R>
```

For example:

```java
Function<Payment, PaymentResult>
```

may not adequately represent:

```text
authorize
capture
refund
cancel
reconcile
retry
```

If the abstraction naturally has multiple related operations, a domain interface is clearer:

```java
interface PaymentProcessor {

    PaymentResult authorize(Payment payment);

    PaymentResult capture(Payment payment);

    PaymentResult refund(Payment payment);

    PaymentResult cancel(Payment payment);
}
```

Functional programming should simplify the design, not flatten meaningful domain concepts.

---

# 48. Common Anti-Patterns

## 48.1 Pattern Overuse

Do not introduce:

```text
Factory
Strategy
Builder
Decorator
Adapter
Observer
```

for a problem that can be solved with a simple function.

---

## 48.2 Function Everything

Not every domain concept should become:

```java
Function<A, B>
```

Meaningful domain objects and interfaces still matter.

---

## 48.3 Huge Lambda Expressions

Avoid:

```java
Function<Order, Result> process =
        order -> {
            // 100 lines
        };
```

Extract meaningful operations into methods/classes.

---

## 48.4 Hidden Side Effects

A function that looks pure but:

```text
writes database
sends message
updates cache
changes global state
```

can make the design difficult to reason about.

---

## 48.5 Overusing Composition

A 15-stage function pipeline can be harder to understand than a well-structured class.

---

## 48.6 Using Functional Programming as a Style Rule

The goal is not:

> "Everything must be functional."

The goal is:

> "Use the simplest abstraction that makes the design correct, maintainable, and understandable."

---

# 49. Best Practices

### 1. Understand the problem before selecting a pattern

Do not start with the pattern name.

### 2. Use functions for simple behavior

Especially for stateless single-operation strategies.

### 3. Use classes/interfaces for rich domain concepts

Especially when state, dependencies, or multiple operations exist.

### 4. Prefer composition when behavior can be assembled

This often reduces inheritance complexity.

### 5. Keep business rules pure where practical

Pure business logic is easier to test.

### 6. Isolate infrastructure side effects

Keep database/network/message interactions at explicit boundaries.

### 7. Use domain terminology

Prefer:

```java
PaymentProcessor
```

over:

```java
Function<Payment, Result>
```

when the domain concept matters to readers.

### 8. Avoid abstraction for abstraction's sake

Simple code is often the best code.

### 9. Test functions independently

Small functions are naturally easy to unit test.

### 10. Evaluate production concerns

Consider:

* Concurrency
* Performance
* Error handling
* Observability
* Maintainability
* Operational complexity

---

# 50. Performance Considerations

Functional implementations can introduce:

* Lambda objects
* Function composition layers
* Additional allocations
* Boxing
* Indirection

However, modern JVMs can optimize many lambda-based constructs effectively.

Do not assume:

```text
Functional = Slow
```

or:

```text
Functional = Fast
```

Instead:

> Measure the actual workload.

For most business logic, clarity and correctness dominate the tiny overhead of function composition.

---

# 51. SDE-2 Design Perspective

At SDE-2 level, you should be able to identify:

```text
Single behavior
    ↓
Functional interface

Multiple behaviors
    ↓
Domain interface/class

Interchangeable algorithm
    ↓
Strategy

Behavior wrapping
    ↓
Decorator / composition

Business rule
    ↓
Predicate / Specification

Object creation
    ↓
Factory / Supplier / Function

Sequential processing
    ↓
Pipeline / Chain
```

The important part is knowing **why** you chose the abstraction.

---

# 52. SDE-3 Design Perspective

At SDE-3 level, go beyond the pattern.

Ask:

```text
What is the domain model?
What are the invariants?
Where is state?
Who owns the state?
What are the side effects?
What happens under concurrency?
What happens during retries?
What is the failure model?
How does this scale?
How do we observe it?
```

For example, replacing a Strategy class with:

```java
Function<Payment, Result>
```

may reduce code.

But if the system later needs:

```text
metrics
configuration
circuit breaker
rate limiting
health state
retry policy
provider metadata
```

a richer abstraction may be justified.

---

# 53. Interview Questions

## SDE-1

### Q1. Can a Strategy Pattern be implemented using a lambda?

Yes, when the strategy represents a single operation compatible with a functional interface.

### Q2. How can a Consumer represent the Command Pattern?

A `Consumer<T>` encapsulates an operation that accepts an input and returns no result.

### Q3. How can `Function.andThen()` be used as a Decorator?

It can wrap and compose behavior so that one transformation executes after another.

### Q4. How can `Predicate` represent business rules?

Predicates can be composed using:

```java
and()
or()
negate()
```

### Q5. Can a Factory use `Supplier`?

Yes.

For example:

```java
Supplier<Service> factory = Service::new;
```

---

## SDE-2

### Q6. When would you use a lambda instead of the Strategy Pattern?

When the behavior is a small, stateless, single operation and does not require additional state or lifecycle.

### Q7. When is a Strategy class better than a `Function`?

When the strategy has:

* Multiple related operations
* Dependencies
* State
* Configuration
* Lifecycle
* Complex domain behavior

### Q8. How does functional programming implement Decorator?

By wrapping a function with another function and composing the two.

### Q9. How can Chain of Responsibility be implemented functionally?

Represent handlers as functions and compose them, or use an explicit result type when handlers need to communicate `handled`, `continue`, or `failure`.

### Q10. What is the relationship between Specification Pattern and Predicate?

A Specification is essentially a domain-oriented composable predicate.

### Q11. How does functional programming support dependency inversion?

Behavior can be passed as a function:

```java
Function<Order, Price> pricing;
```

instead of depending directly on a concrete implementation.

---

## SDE-3

### Q12. When does replacing a Strategy class with a Function become a bad design?

When the strategy is a meaningful domain concept or requires multiple operations, dependencies, lifecycle, configuration, metrics, state, or complex behavior.

### Q13. How would you combine functional programming with Clean Architecture?

Keep business rules and transformations as pure as practical while isolating infrastructure effects behind explicit boundaries.

### Q14. What is Functional Core, Imperative Shell?

A design where pure deterministic business logic forms the core while I/O and other side effects are handled at the surrounding boundaries.

### Q15. How can a reducer be used in event-driven systems?

A reducer can transform:

```text
State + Event → New State
```

and can be used to reconstruct or project domain state from immutable events.

### Q16. How would you decide between inheritance, composition, and function composition?

Consider:

* Is-a relationship?
* Shared state?
* Number of operations?
* Behavior variation?
* Lifecycle?
* Runtime composition?
* Domain semantics?

Prefer the simplest abstraction that preserves domain clarity.

### Q17. Can functional composition replace all design patterns?

No.

Many patterns solve problems involving:

* object lifecycle
* state
* relationships
* resource management
* architectural boundaries

Functional composition is another design tool, not a universal replacement.

### Q18. How does functional programming affect extensibility?

New behavior can often be added by composing or supplying new functions without modifying existing transformations.

However, explicit domain abstractions may provide better extensibility when the behavior becomes complex.

### Q19. How would you design a payment processor supporting multiple providers?

For simple provider selection:

```java
Map<Provider, Function<Payment, Result>>
```

may be sufficient.

For richer provider integrations:

```java
interface PaymentProvider {
    authorize(...);
    capture(...);
    refund(...);
}
```

with a registry/factory is likely more appropriate.

### Q20. What is the most important lesson when applying functional programming to design patterns?

> **Use functional abstractions when they make the design simpler; do not force functional abstractions where domain concepts, state, or lifecycle require richer object-oriented models.**

---

# 54. Quick Revision

```text
Functional Programming + Design Patterns
│
├── Strategy
│   └── Function<T, R>
│
├── Factory
│   ├── Supplier<T>
│   └── Function<T, R>
│
├── Decorator
│   └── Function Composition
│
├── Command
│   ├── Runnable
│   └── Consumer<T>
│
├── Template Method
│   └── Higher-Order Functions
│
├── Chain of Responsibility
│   └── Function Composition / Pipeline
│
├── Observer
│   └── Consumer<T>
│
├── Specification
│   └── Predicate<T>
│
├── Adapter
│   └── Functional Interface Adapter
│
├── State
│   └── Functions / State Machine
│
├── Registry
│   └── Map<Key, Function>
│
├── Architecture
│   ├── Functional Core
│   └── Imperative Shell
│
└── SDE-3
    ├── Domain Modeling
    ├── Composition vs Inheritance
    ├── Side Effects
    ├── Concurrency
    ├── Scalability
    └── Maintainability
```

---

# 55. Key Takeaways

1. **Functional programming does not replace design patterns; it provides alternative implementations and abstractions.**
2. Strategy can often be represented by `Function<T, R>`.
3. Factory behavior can often be represented using `Supplier<T>` or `Function<T, R>`.
4. Decorator maps naturally to function composition.
5. Command maps naturally to `Runnable` or `Consumer<T>`.
6. Template Method can often be expressed using higher-order functions.
7. Chain of Responsibility can be modeled as a functional pipeline.
8. Observer can often use `Consumer<T>`.
9. Specification maps naturally to `Predicate<T>`.
10. A function registry can replace large `if-else` or `switch` dispatch structures when appropriate.
11. Functional Core, Imperative Shell is a powerful architectural pattern for separating pure business logic from side effects.
12. Function composition should not replace meaningful domain abstractions.
13. At SDE-2 level, focus on **choosing the right abstraction**.
14. At SDE-3 level, consider **domain semantics, lifecycle, concurrency, failure handling, scalability, observability, and long-term maintainability**.
15. The goal is not "more functional code"; the goal is **simpler, more composable, testable, and maintainable software**.

---

# 56. Related Topics

* [08-First-Class-Functions](../01-Functional-Programming-Fundamentals/08-First-Class-Functions.md)
* [09-Higher-Order-Functions](../01-Functional-Programming-Fundamentals/09-Higher-Order-Functions.md)
* [10-Function-Composition](../01-Functional-Programming-Fundamentals/10-Function-Composition.md)
* [38-Function-Composition-Patterns](./38-Function-Composition-Patterns.md)
* [39-Functional-Programming-with-Concurrency](./39-Functional-Programming-with-Concurrency.md)
* [40-Immutability-and-Concurrency](./40-Immutability-and-Concurrency.md)
* [42-Functional-Programming-in-Production](./42-Functional-Programming-in-Production.md)
* [43-Performance-Considerations](./43-Performance-Considerations.md)
* [44-Common-Mistakes-and-Anti-Patterns](./44-Common-Mistakes-and-Anti-Patterns.md)
* [45-Functional-Programming-Interview-Questions](./45-Functional-Programming-Interview-Questions.md)

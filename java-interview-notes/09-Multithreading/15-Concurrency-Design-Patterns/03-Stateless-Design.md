# Stateless Design

> **Stateless design** is a software design approach where a component does not maintain mutable, request-specific state between operations. In concurrent systems, stateless components are easier to make thread-safe because requests do not compete to modify shared instance state.

---

## 1. What Is Stateless Design?

A component is **stateless** when its behavior does not depend on mutable state stored inside the component between requests or method invocations.

A simple example:

```java
public class PriceCalculator {

    public double calculate(double price, double discount) {
        return price - discount;
    }
}
```

The result depends only on:

```text
price
discount
```

There is no request-specific state stored in the object.

Multiple threads can safely use the same instance:

```text
Thread A ──┐
Thread B ──┼──> PriceCalculator
Thread C ──┘
```

because the object does not maintain mutable shared state.

---

# 2. Stateful vs Stateless

## Stateful Component

```java
public class CounterService {

    private int count;

    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }
}
```

The object stores mutable state:

```text
CounterService
      │
      └── count
```

Multiple threads modifying `count` create concurrency concerns.

---

## Stateless Component

```java
public class CounterService {

    public int increment(int count) {
        return count + 1;
    }
}
```

The state is supplied by the caller.

```text
Thread A → increment(10) → 11
Thread B → increment(20) → 21
Thread C → increment(30) → 31
```

The service itself does not own mutable state.

---

# 3. Why Stateless Design Matters in Concurrency

A major source of concurrency problems is:

```text
Multiple Threads
       ↓
Shared Object
       ↓
Shared Mutable State
       ↓
Synchronization
       ↓
Contention / Complexity
```

Stateless design changes this:

```text
Multiple Threads
       ↓
Shared Stateless Component
       ↓
No shared request-specific mutable state
       ↓
Less synchronization
       ↓
Better concurrency
```

This does **not** mean that a stateless service has no state anywhere in the system.

It means the component does not maintain the mutable state required to coordinate individual operations.

---

# 4. Stateless Does Not Mean "No Data"

A stateless service can still:

* Read from a database
* Write to a database
* Call another service
* Use a cache
* Use configuration
* Produce events
* Consume events
* Use immutable constants

For example:

```java
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public Payment getPayment(String paymentId) {
        return repository.findById(paymentId);
    }
}
```

The service itself does not maintain payment state.

The persistent state belongs to the database.

---

# 5. Statelessness vs Immutability

These concepts are related but different.

## Immutable

An object has state, but that state cannot change.

```java
public final class Payment {

    private final String id;
    private final long amount;

    public Payment(String id, long amount) {
        this.id = id;
        this.amount = amount;
    }
}
```

The object is stateful but immutable.

---

## Stateless

The component does not maintain request-specific state between calls.

```java
public class PaymentValidator {

    public boolean validate(Payment payment) {
        return payment != null && payment.getAmount() > 0;
    }
}
```

The validator itself is stateless.

Therefore:

```text
Immutable
    ≠
Stateless
```

But both can help simplify concurrency.

---

# 6. Stateless vs Thread-Safe

These concepts are also different.

```text
Stateless
    ≠
Thread-Safe
```

A stateless component is generally easier to make thread-safe, but its dependencies can still introduce concurrency problems.

Example:

```java
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User findUser(String id) {
        return repository.findById(id);
    }
}
```

`UserService` may be stateless.

But if `UserRepository` maintains unsafe shared mutable state, the overall system can still have concurrency problems.

---

# 7. Stateless Service in a Web Application

Consider an HTTP service:

```text
Client
  │
  ↓
HTTP Request
  │
  ↓
Controller
  │
  ↓
Service
  │
  ↓
Repository
  │
  ↓
Database
```

A stateless controller should not store request-specific data in instance fields.

Good:

```java
@RestController
public class UserController {

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable String id) {
        return userService.findById(id);
    }
}
```

The request-specific `id` exists as method-local/request-local state.

---

# 8. Dangerous Stateful Controller

Bad design:

```java
@RestController
public class UserController {

    private String currentUser;

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable String id) {

        currentUser = id;

        return userService.findById(currentUser);
    }
}
```

Why is this dangerous?

The controller instance may be shared across many request threads.

Conceptually:

```text
Thread A                     Thread B

currentUser = "A"            currentUser = "B"
       ↓                            ↓
find("A") / find("B")       shared state changed
```

The two requests can interfere with each other.

---

# 9. Request-Local State

Instead of storing request-specific information as an instance field:

```java
private String userId;
```

keep it local to the invocation:

```java
public User getUser(String userId) {
    return userService.findById(userId);
}
```

Conceptually:

```text
Thread A
   │
   └── userId = A

Thread B
   │
   └── userId = B
```

Each thread/request has its own execution context.

---

# 10. Local Variables and Thread Safety

Local variables are normally associated with the executing method invocation.

Example:

```java
public PaymentResult process(PaymentRequest request) {

    Payment payment = validate(request);

    PaymentResult result = execute(payment);

    return result;
}
```

The variables:

```text
request
payment
result
```

belong to that invocation.

If two threads execute the method concurrently:

```text
Thread A → its request/payment/result
Thread B → its request/payment/result
```

they don't automatically share those local variables.

This is one of the reasons stateless methods are easier to reason about.

---

# 11. Shared Instance Fields Are the Main Risk

Compare:

### Safer

```java
public class PaymentService {

    public PaymentResult process(PaymentRequest request) {

        Payment payment = validate(request);

        return execute(payment);
    }
}
```

### Dangerous

```java
public class PaymentService {

    private PaymentRequest request;
    private Payment payment;

    public PaymentResult process(PaymentRequest request) {

        this.request = request;

        this.payment = validate(this.request);

        return execute(this.payment);
    }
}
```

If the same service instance is shared by multiple threads:

```text
Thread A
   ↓
this.request = A

Thread B
   ↓
this.request = B
```

Thread A's state can be overwritten by Thread B.

---

# 12. Stateless Services and Singleton Scope

In dependency-injection frameworks, services are often singleton-scoped.

That means one service instance may handle many concurrent requests:

```text
             PaymentService
                  │
       ┌──────────┼──────────┐
       ↓          ↓          ↓
   Thread A    Thread B    Thread C
```

Therefore, singleton services should generally avoid mutable request-specific fields.

Good:

```java
@Service
public class PaymentService {

    public PaymentResult process(PaymentRequest request) {
        // request-specific state is local
        return processPayment(request);
    }
}
```

Bad:

```java
@Service
public class PaymentService {

    private PaymentRequest currentRequest;

    public PaymentResult process(PaymentRequest request) {
        this.currentRequest = request;
        return processPayment(this.currentRequest);
    }
}
```

---

# 13. Stateless Design and Dependency Injection

Dependency injection works particularly well with stateless services.

Example:

```java
@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentValidator validator;

    public PaymentService(
            PaymentRepository repository,
            PaymentValidator validator) {

        this.repository = repository;
        this.validator = validator;
    }
}
```

The dependencies are typically initialized once.

The request-specific state remains inside method calls.

This makes the service easier to reuse concurrently.

---

# 14. Stateless Design and Immutability

A common production design combines:

```text
Stateless Services
       +
Immutable Configuration
       +
Immutable DTOs
       +
Thread-Safe Dependencies
```

For example:

```text
                     Application
                         │
              ┌──────────┴──────────┐
              ↓                     ↓
       Stateless Service      Immutable Config
              │
       ┌──────┴──────┐
       ↓             ↓
 Repository      External Client
```

This greatly reduces accidental shared mutable state.

---

# 15. Stateless Design and Databases

Stateless services do not mean databases must be stateless.

A common architecture is:

```text
Client
   │
   ↓
Load Balancer
   │
   ├───────────────┐
   ↓               ↓
Service A       Service B
   │               │
   └───────┬───────┘
           ↓
       Database
```

Any service instance can process a request because request state is not tied to a particular application instance.

This enables horizontal scaling.

---

# 16. Horizontal Scalability

Stateless services are particularly useful when scaling horizontally.

Suppose:

```text
1 service instance
```

becomes insufficient.

You can deploy:

```text
              Load Balancer
                   │
       ┌───────────┼───────────┐
       ↓           ↓           ↓
   Service A   Service B   Service C
```

If each service instance is stateless, requests can generally be routed to any instance.

This is one of the major architectural benefits of statelessness.

---

# 17. Stateful Architecture Problem

Suppose a user logs into:

```text
Service A
```

and the session is stored only in Service A's memory:

```text
User
 ↓
Service A
 ↓
Session State
```

If the next request goes to Service B:

```text
User
 ↓
Service B
 ↓
Session missing
```

This creates a scaling problem.

Common solutions include:

* External session store
* Database
* Distributed cache
* Token-based authentication
* Sticky sessions, when appropriate

Stateless architecture generally prefers externalizing shared state rather than tying it to one application instance.

---

# 18. Stateless Authentication

JWT-style authentication is often used to reduce server-side session state.

Conceptually:

```text
Login
  ↓
Token
  ↓
Client
  ↓
Request + Token
  ↓
Any Service Instance
```

The application does not need to maintain the complete user session in each instance's local memory.

However, stateless authentication has its own trade-offs around:

* Revocation
* Token lifetime
* Token size
* Key rotation
* Security
* Authorization state

Statelessness is a design choice, not an automatic improvement in every scenario.

---

# 19. Statelessness and Caching

Caching can introduce state.

Example:

```java
public class UserService {

    private final Map<String, User> cache =
            new HashMap<>();
}
```

Now the service has mutable shared state.

If multiple threads access the same instance:

```text
Thread A ──┐
Thread B ──┼──> Shared HashMap
Thread C ──┘
```

the cache needs a concurrency strategy.

A better implementation might use:

```java
private final ConcurrentHashMap<String, User> cache =
        new ConcurrentHashMap<>();
```

But the service is still technically **stateful** because it maintains cache state.

This illustrates an important distinction:

> Statelessness is about avoiding application-level request/session state, not necessarily avoiding every byte of in-memory state.

---

# 20. Stateless Service with a Concurrent Cache

Sometimes a local cache is worth the trade-off:

```java
public class UserService {

    private final ConcurrentHashMap<String, User> cache =
            new ConcurrentHashMap<>();

    public User getUser(String id) {

        return cache.computeIfAbsent(
                id,
                this::loadUser
        );
    }

    private User loadUser(String id) {
        // Load from database
        return repository.findById(id);
    }
}
```

This service is no longer purely stateless, but it can still be thread-safe.

The design question becomes:

```text
Does local state provide enough benefit
to justify the additional concurrency complexity?
```

---

# 21. Stateless Design and Thread Pools

Stateless services work particularly well with thread pools.

Suppose:

```text
ThreadPool
    │
    ├── Worker 1
    ├── Worker 2
    ├── Worker 3
    └── Worker 4
         │
         ↓
   Stateless Service
```

Any worker can process any request.

The service does not need to know which thread processed the previous request.

This improves flexibility and simplifies request scheduling.

---

# 22. Statelessness and Asynchronous Processing

Stateless components are also useful with:

```text
CompletableFuture
ExecutorService
Kafka Consumers
Message Queues
Event-driven systems
```

For example:

```java
public CompletableFuture<PaymentResult> process(
        PaymentRequest request) {

    return CompletableFuture.supplyAsync(
            () -> paymentGateway.process(request)
    );
}
```

The method does not depend on mutable instance state associated with a previous request.

---

# 23. Stateless Design and Event-Driven Systems

Consider:

```text
Kafka Topic
    │
    ↓
Consumer
    │
    ↓
Stateless Processor
    │
    ↓
Database
```

Each event contains the information required to process itself.

For example:

```json
{
  "paymentId": "PAY-123",
  "amount": 1000,
  "currency": "INR"
}
```

The processor should avoid relying on:

```text
"what the previous message did"
```

stored in a local instance field.

Instead, required state should come from:

* Event data
* Database
* Distributed state store
* Properly managed cache

---

# 24. Stateless Does Not Eliminate Concurrency Problems

Stateless design reduces one major category of problems, but concurrency issues can still exist.

For example:

```java
public void process(PaymentRequest request) {

    database.updateBalance(...);

    paymentGateway.charge(...);
}
```

Even if the service is stateless, concurrency problems can exist at the database or external-system level.

Examples:

```text
Lost update
Duplicate processing
Race condition
Transaction isolation issue
Duplicate payment
Concurrent writes
```

Therefore:

```text
Stateless Service
       ≠
Concurrency automatically solved
```

---

# 25. Statelessness and Idempotency

In distributed systems, stateless processing is often combined with idempotency.

Example:

```text
Payment Request
     │
     ↓
Idempotency Key
     │
     ↓
Check persistent state
     │
     ↓
Process only once
```

The service itself does not rely on local memory to remember:

```text
"Have I already processed this request?"
```

Instead, that information can be persisted in a durable store.

This becomes especially important when requests can be retried.

---

# 26. Statelessness and Distributed Systems

A useful architecture is:

```text
                 Load Balancer
                      │
        ┌─────────────┼─────────────┐
        ↓             ↓             ↓
    Instance A    Instance B    Instance C
        │             │             │
        └─────────────┼─────────────┘
                      ↓
              Shared Data Layer
               ┌──────┴──────┐
               ↓             ↓
           Database        Cache
```

The application instances remain largely stateless.

This allows:

* Horizontal scaling
* Easier failover
* Easier replacement
* Better elasticity
* Simpler deployment
* Better load distribution

---

# 27. Stateless vs Stateful Architecture

| Aspect               | Stateless                   | Stateful                  |
| -------------------- | --------------------------- | ------------------------- |
| Request state        | External/request-local      | Stored in instance        |
| Horizontal scaling   | Easier                      | More complex              |
| Failover             | Easier                      | More difficult            |
| Instance replacement | Easy                        | May lose state            |
| Concurrency          | Usually simpler             | More synchronization      |
| Memory usage         | Lower local state           | Higher local state        |
| Session handling     | Externalized/tokenized      | Local session             |
| Cache                | Usually external/shared     | May be local              |
| Complexity           | Often lower                 | Can be higher             |
| Performance          | May require external lookup | Local state can be faster |

Neither is universally better.

---

# 28. When Stateful Design Can Be Useful

Stateful design can be appropriate when:

* Local state provides significant performance benefits
* The workload is naturally stateful
* State synchronization cost is acceptable
* Session affinity is acceptable
* The system uses specialized stateful processing
* Distributed state would be more expensive than local state

Examples include:

```text
Connection-oriented systems
In-memory caches
Game servers
Stream processors
Stateful actors
Long-running workflows
```

The important point is to make the state and concurrency model explicit.

---

# 29. Stateless Design Principles

### Principle 1

> Avoid request-specific mutable instance fields.

### Principle 2

> Prefer method-local variables for request-specific state.

### Principle 3

> Keep services independent of previous requests.

### Principle 4

> Externalize durable shared state when appropriate.

### Principle 5

> Use immutable objects for shared configuration and reference data.

### Principle 6

> Use thread-safe collections when local shared state is genuinely required.

### Principle 7

> Don't confuse statelessness with thread safety.

### Principle 8

> Don't introduce distributed state merely to achieve theoretical statelessness.

### Principle 9

> Consider caching, consistency, and latency trade-offs.

### Principle 10

> Design services so any healthy instance can process any compatible request whenever practical.

---

# 30. Common Mistakes

## Mistake 1 — Request State in Instance Fields

```java
private PaymentRequest currentRequest;
```

Avoid this in shared service instances.

---

## Mistake 2 — Assuming Singleton Means Thread-Safe

A singleton object can be accessed by many threads.

```text
Singleton
    ↓
Shared Instance
    ↓
Potential Shared Mutable State
```

Singleton and thread-safe are completely different concepts.

---

## Mistake 3 — Using `ThreadLocal` to Hide Bad State Management

`ThreadLocal` can provide thread confinement, but it should not automatically be used to solve every state-management problem.

It can introduce:

* Memory leaks
* Lifecycle issues
* Unexpected state retention
* Problems with thread pools

Use it deliberately.

---

## Mistake 4 — Making Everything Stateless

Sometimes local state is useful.

Forcing every state into an external database or distributed cache can cause:

```text
Extra network calls
Higher latency
Higher infrastructure cost
More failure modes
```

Good architecture balances statelessness with performance and consistency requirements.

---

# 31. Design Checklist

When designing a concurrent service, ask:

```text
1. Does this component maintain mutable instance state?

2. Is that state request-specific?

3. Can the state be moved to method-local variables?

4. Can the state be made immutable?

5. Does the state actually need to live inside this component?

6. Can it be persisted externally?

7. Can it be cached safely?

8. If cached locally, is the cache thread-safe?

9. Can multiple threads access the same instance?

10. Can any request be processed by any instance?

11. What happens if the instance crashes?

12. What happens if a request is retried?

13. Do I need idempotency?

14. Does the database provide the required concurrency guarantees?

15. Am I introducing distributed state unnecessarily?
```

---

# 32. Production Example — Payment Service

A good backend design might look like:

```text
                    API Request
                         │
                         ↓
                Stateless Controller
                         │
                         ↓
                 Stateless Service
                         │
             ┌───────────┼───────────┐
             ↓           ↓           ↓
          Database     Cache       Kafka
```

Request-specific data:

```text
PaymentRequest
Payment
PaymentResult
```

remains local to the request execution.

Configuration:

```text
PaymentConfig
```

is immutable.

Persistent state:

```text
Payment Status
Transaction
Account Balance
```

lives in the database.

Asynchronous state:

```text
Events
```

lives in Kafka or another messaging system.

This separation makes the concurrency model much easier to reason about.

---

# 33. Interview Perspective

## Basic

### Q1. What is a stateless service?

A service that does not maintain request-specific mutable state between requests.

### Q2. Why are stateless services easier to scale?

Because any instance can generally process any request without depending on state stored in another application instance.

---

## Intermediate

### Q3. Is a stateless service automatically thread-safe?

No.

Its dependencies, database operations, caches, and external systems can still have concurrency issues.

### Q4. Why shouldn't request-specific data be stored in service instance fields?

Because the same service instance may process multiple requests concurrently.

---

## SDE2

### Q5. How would you convert a stateful service into a stateless service?

Identify:

```text
Instance State
     ↓
Is it request-specific?
     ↓
Move to local/request scope

Is it durable?
     ↓
Move to database

Is it shared/cacheable?
     ↓
Use appropriate shared cache

Is it immutable?
     ↓
Share safely
```

### Q6. How does stateless architecture help horizontal scaling?

Any healthy service instance can process a request, allowing a load balancer to distribute traffic across instances.

---

## SDE3

### Q7. Should every service be completely stateless?

No.

Statelessness is a useful architectural property, but forcing all state into external systems can increase latency, cost, complexity, and failure modes.

The correct design depends on:

```text
Latency
Consistency
Throughput
Failure model
State size
Access pattern
Scaling requirements
Operational complexity
```

---

# 34. Key Takeaways

```text
1. Stateless design avoids request-specific mutable instance state.

2. Stateless components are easier to reason about under concurrency.

3. Method-local state is generally safer than shared instance state.

4. Stateless does not mean the entire system has no state.

5. Persistent state can live in databases.

6. Shared state can live in distributed caches or other external systems.

7. Immutable configuration works well with stateless services.

8. Stateless does not automatically mean thread-safe.

9. Stateless services are easier to horizontally scale.

10. Singleton services must avoid unsafe mutable instance state.

11. Local caches make a component stateful but can still be thread-safe.

12. Statelessness should not be pursued at the expense of unnecessary network calls and latency.

13. Stateless processing works especially well with executor-based and event-driven architectures.

14. Statelessness is particularly valuable in distributed systems because instances can be replaced or scaled independently.

15. The goal is not "zero state"; the goal is to place state where it can be managed safely and appropriately.
```

---

# 35. Mental Model

```text
                 CONCURRENT SERVICE
                        │
                        ↓
              Does it store state?
                        │
                 ┌──────┴──────┐
                NO             YES
                 │              │
                 ↓              ↓
             STATELESS      What kind?
                                │
                    ┌───────────┼───────────┐
                    ↓           ↓           ↓
                Request      Durable      Cache
                  State        State       State
                    │           │           │
                    ↓           ↓           ↓
                Local Scope   Database   Cache/Store
                    │
                    ↓
             No shared request
                state
                    │
                    ↓
           Easier Concurrency
                    │
                    ↓
          Easier Horizontal Scaling
```

> **The core idea: don't make threads coordinate over state that doesn't need to be shared in the first place.**

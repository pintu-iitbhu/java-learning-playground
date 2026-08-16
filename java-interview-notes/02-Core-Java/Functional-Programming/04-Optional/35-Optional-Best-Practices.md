# Optional Best Practices

## 1. Overview

`Optional<T>` is most useful when it makes the **absence of a value explicit** and improves the clarity of an API or data-processing pipeline.

However, `Optional` should not be treated as a universal replacement for `null`.

Good Optional usage focuses on:

* Clear API contracts
* Safe value handling
* Readable transformations
* Avoiding unnecessary `null` checks
* Appropriate use of `map()` and `flatMap()`
* Correct fallback semantics
* Avoiding unnecessary allocations and complexity

The goal is:

> **Use Optional where it communicates intent and improves correctness, not merely because it is available.**

---

## 2. Core Principles

A good mental model is:

```text
Optional
   │
   ├── Express absence explicitly
   ├── Compose transformations
   ├── Avoid accidental null dereferences
   ├── Make API contracts clearer
   └── Keep absence handling close to the operation
```

But:

```text
Optional ≠ replacement for null everywhere
Optional ≠ error-handling framework
Optional ≠ collection
Optional ≠ mandatory wrapper for every value
```

---

## 3. Prefer Optional for Return Types

One of the strongest use cases for Optional is a method whose result may legitimately be absent.

Instead of:

```java
public User findUserById(Long id) {
    // ...
    return null;
}
```

prefer:

```java
public Optional<User> findUserById(Long id) {
    // ...
}
```

The API now explicitly communicates:

```text
findUserById()
        ↓
User may or may not exist
```

Caller:

```java
User user = findUserById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
```

This is significantly clearer than requiring every caller to remember an undocumented `null` contract.

---

## 4. Use Optional When Absence Is a Valid Result

Optional is appropriate when the absence of a value is part of normal application behavior.

Example:

```java
public Optional<Discount> findDiscount(String couponCode) {
    // Discount may not exist
}
```

Possible outcomes:

```text
Coupon exists
    ↓
Optional<Discount>

Coupon does not exist
    ↓
Optional.empty()
```

This is different from an exceptional failure.

For example:

```text
User not found
    → Optional.empty()

Database connection failed
    → Exception
```

---

## 5. Don't Use Optional as a Universal Replacement for Null

This is a common mistake.

Bad:

```java
Optional<String> name = Optional.ofNullable(user.getName());
```

when the Optional is immediately unwrapped:

```java
String name = Optional.ofNullable(user.getName())
        .orElse(null);
```

This adds complexity without providing meaningful safety.

If the surrounding API naturally works with nullable values, simply handling the value appropriately may be clearer.

### Rule

Don't write:

```text
null
 → Optional
 → unwrap
 → null
```

unless the intermediate Optional actually provides meaningful behavior.

---

## 6. Avoid Optional as Method Parameters

Generally avoid:

```java
public void processUser(Optional<Long> userId) {
}
```

Instead:

```java
public void processUser(Long userId) {
}
```

and define the method's null/validation contract clearly.

Why?

Because callers can naturally write:

```java
processUser(null);
```

or:

```java
processUser(Optional.empty());
```

The API now has multiple representations of absence.

This often increases complexity instead of reducing it.

---

## 7. Avoid Optional as Fields

Generally avoid:

```java
public class User {

    private Optional<String> middleName;
}
```

Prefer:

```java
public class User {

    private String middleName;
}
```

and use Optional when exposing the value through an API if that improves the contract:

```java
public Optional<String> getMiddleName() {
    return Optional.ofNullable(middleName);
}
```

### Why?

Optional fields can complicate:

* Serialization
* Persistence
* ORM mapping
* Framework integration
* Object construction
* Equality semantics
* Domain modeling

Optional is primarily an API abstraction, not a general-purpose field type.

---

## 8. Avoid Optional in Constructors

Avoid:

```java
public User(
        String name,
        Optional<String> middleName) {
}
```

Prefer:

```java
public User(
        String name,
        String middleName) {
}
```

If the field is optional, the domain object can represent that naturally.

For APIs where multiple optional parameters exist, consider a builder or a dedicated request object rather than using Optional parameters everywhere.

---

## 9. Don't Return `null` From an Optional-Returning Method

If a method declares:

```java
public Optional<User> findUser(Long id)
```

it should return:

```java
Optional.empty()
```

when the value is absent.

Never:

```java
return null;
```

That defeats the API contract.

Bad:

```java
public Optional<User> findUser(Long id) {

    if (!exists(id)) {
        return null;
    }

    return Optional.of(find(id));
}
```

Good:

```java
public Optional<User> findUser(Long id) {

    if (!exists(id)) {
        return Optional.empty();
    }

    return Optional.of(find(id));
}
```

---

## 10. Prefer `of()` When Null Indicates a Bug

If a value must not be null:

```java
User user = getRequiredUser();

return Optional.of(user);
```

Using:

```java
Optional.of(user)
```

makes an invalid null state fail immediately.

Compare:

```java
Optional.ofNullable(user)
```

which silently converts null into absence.

### Guideline

Use:

```java
Optional.of(value)
```

when:

```text
null = programming error
```

Use:

```java
Optional.ofNullable(value)
```

when:

```text
null = legitimate absence
```

---

## 11. Use `ofNullable()` at Null Boundaries

When integrating with legacy APIs that may return `null`:

```java
String name = legacyService.getName();

Optional<String> optionalName =
        Optional.ofNullable(name);
```

This creates a clean boundary:

```text
Legacy API
     │
     │ may return null
     ▼
ofNullable()
     │
     ▼
Optional
     │
     ▼
Modern application code
```

This is a good way to isolate nullable legacy behavior.

---

## 12. Avoid `isPresent()` + `get()`

This pattern is usually a code smell:

```java
if (user.isPresent()) {
    User value = user.get();
    process(value);
}
```

Prefer:

```java
user.ifPresent(this::process);
```

The second version directly expresses the intent:

> Process the user if one exists.

### Exception

`isPresent()` can still be appropriate when the presence itself is what you need to inspect.

For example:

```java
if (user.isPresent()) {
    metrics.increment("user_found");
}
```

But don't use `isPresent()` merely as a safety check before `get()` when another Optional operation communicates the intent better.

---

## 13. Prefer `map()` for Simple Transformations

If the transformation returns a normal value:

```java
Optional<String> name =
        user.map(User::getName);
```

Use:

```java
map()
```

when the relationship is:

```text
T → R
```

Example:

```java
Optional<Integer> age =
        user.map(User::getAge);
```

Conceptually:

```text
Optional<User>
      ↓ map()
Optional<Integer>
```

---

## 14. Prefer `flatMap()` for Optional-Producing Functions

If the transformation already returns Optional:

```java
Optional<Address> findAddress(User user)
```

use:

```java
Optional<Address> address =
        user.flatMap(this::findAddress);
```

Instead of:

```java
Optional<Optional<Address>> address =
        user.map(this::findAddress);
```

### Rule

```text
map:
T → R

flatMap:
T → Optional<R>
```

This distinction is fundamental to writing clean Optional pipelines.

---

## 15. Use `filter()` for Conditional Presence

Instead of:

```java
Optional<String> name = ...;

if (name.isPresent()) {
    if (name.get().length() > 3) {
        // ...
    }
}
```

prefer:

```java
name.filter(value -> value.length() > 3)
    .ifPresent(this::process);
```

The pipeline expresses:

```text
Value exists
    ↓
Condition satisfied?
    ↓
Process
```

---

## 16. Choose `orElse()` vs `orElseGet()` Carefully

This is one of the most important Optional best practices.

### Cheap fallback

```java
String name = optional.orElse("Unknown");
```

Good.

### Expensive fallback

Avoid:

```java
User user = optional.orElse(loadDefaultUser());
```

Prefer:

```java
User user = optional.orElseGet(this::loadDefaultUser);
```

Because:

```text
orElse()
    → fallback expression evaluated eagerly

orElseGet()
    → fallback evaluated only when needed
```

---

## 17. Be Careful With Side Effects in `orElse()`

Consider:

```java
User user = findUser()
        .orElse(createAuditRecord());
```

Even if the user exists, `createAuditRecord()` executes.

This can lead to unexpected:

* Database calls
* Network calls
* Logging
* Metrics
* Object creation
* External side effects

Use:

```java
.orElseGet(() -> createAuditRecord());
```

if the operation should happen only when the value is absent.

---

## 18. Use `orElseThrow()` for Required Values

If the application cannot continue without the value:

```java
User user = userRepository.findById(id)
        .orElseThrow(() ->
                new UserNotFoundException(id));
```

This is usually better than:

```java
Optional<User> user = userRepository.findById(id);

if (user.isEmpty()) {
    throw new UserNotFoundException(id);
}

return user.get();
```

The Optional pipeline directly expresses the business rule:

```text
User required
    ↓
Present → continue
Absent  → throw
```

---

## 19. Use `or()` for Alternative Sources

If there are multiple possible sources:

```java
Optional<User> user =
        primaryRepository.findById(id)
                .or(() -> secondaryRepository.findById(id));
```

This is better than manually checking:

```java
Optional<User> user = primaryRepository.findById(id);

if (user.isEmpty()) {
    user = secondaryRepository.findById(id);
}
```

`or()` keeps the alternative computation lazy.

Conceptually:

```text
Primary
   │
   ├── present → return
   │
   └── empty
        ↓
     Secondary
```

---

## 20. Don't Use `Optional` for Collections

Avoid:

```java
Optional<List<User>> users;
```

when the meaning is simply:

```text
Zero or more users
```

Use:

```java
List<User> users;
```

An empty list already represents absence of elements:

```java
List<User> users = Collections.emptyList();
```

Similarly:

```java
Optional<Set<User>>
```

is often unnecessary.

### Better Model

```text
Single optional value
    → Optional<T>

Multiple values
    → Collection<T>
```

---

## 21. Avoid `Optional<Optional<T>>`

Avoid:

```java
Optional<Optional<User>>
```

when possible.

This usually indicates that `map()` was used where `flatMap()` was intended.

Bad:

```java
Optional<Optional<Address>> address =
        user.map(this::findAddress);
```

Good:

```java
Optional<Address> address =
        user.flatMap(this::findAddress);
```

---

## 22. Don't Overuse Optional Chaining

This looks functional:

```java
String result =
        user.map(User::getAddress)
            .map(Address::getCity)
            .filter(...)
            .map(...)
            .filter(...)
            .map(...)
            .flatMap(...)
            .map(...)
            .orElse(...);
```

But functional syntax does not automatically mean good code.

If the chain contains complex business rules, extract meaningful operations.

For example:

```java
Optional<String> city =
        getValidUserCity(user);
```

Then:

```java
String result =
        city.orElse("Unknown");
```

### Rule

> Optimize for readability, not maximum chaining.

---

## 23. Don't Use Optional to Hide Complex Business Logic

Avoid:

```java
return Optional.ofNullable(order)
        .filter(Order::isActive)
        .map(Order::getCustomer)
        .filter(Customer::isEligible)
        .map(Customer::getAccount)
        .filter(Account::isValid)
        .map(Account::getBalance)
        .filter(balance -> balance > 0)
        .map(...)
        .flatMap(...)
        .orElse(...);
```

if the business logic becomes difficult to understand.

Instead, extract domain concepts:

```java
Optional<Account> account =
        findEligibleCustomerAccount(order);
```

Then process the result.

---

## 24. Avoid Optional for Primitive Fields

Avoid:

```java
Optional<Integer> age;
Optional<Long> amount;
Optional<Double> balance;
```

as ordinary object fields.

If a primitive value can legitimately be absent and you need Optional semantics at an API boundary, consider:

```java
OptionalInt
OptionalLong
OptionalDouble
```

where appropriate.

For ordinary domain models, however, a nullable wrapper or domain-specific representation may be more appropriate depending on the framework and requirements.

---

## 25. Use Primitive Optional Types When Appropriate

Java provides:

```java
OptionalInt
OptionalLong
OptionalDouble
```

Example:

```java
OptionalInt age = OptionalInt.of(30);
```

Instead of:

```java
Optional<Integer> age = Optional.of(30);
```

Primitive Optional types can avoid boxing.

However, don't automatically use them everywhere.

Use them when:

* Primitive performance matters
* The API naturally deals with primitive values
* Avoiding boxing is useful

---

## 26. Don't Use Optional for Serialization Boundaries by Default

Avoid automatically exposing:

```java
Optional<String> name;
```

as a REST/JSON DTO field.

For example:

```java
public class UserResponse {
    private Optional<String> middleName;
}
```

can create unnecessary framework and serialization complexity.

Instead:

```java
public class UserResponse {
    private String middleName;
}
```

and let the API's serialization contract define how an absent field is represented.

Optional is primarily useful within Java API contracts and internal composition, not as a universal data-transfer representation.

---

## 27. Keep Optional Out of Domain Models Unless Justified

A domain model should represent business concepts naturally.

Instead of:

```java
class Payment {

    private Optional<String> reference;
    private Optional<String> remarks;
}
```

consider:

```java
class Payment {

    private String reference;
    private String remarks;
}
```

Then expose Optional selectively:

```java
public Optional<String> getReference() {
    return Optional.ofNullable(reference);
}
```

The exact approach depends on the domain and framework, but Optional should not automatically become part of every model field.

---

## 28. Use Optional at API Boundaries

Optional is particularly useful at boundaries where the contract needs to communicate:

```text
"There may be no result."
```

Examples:

```java
Optional<User> findUserById(Long id);

Optional<Configuration> findConfiguration(String key);

Optional<Discount> findApplicableDiscount(Order order);
```

The caller is forced to acknowledge the possibility of absence.

This is especially valuable for repository and lookup APIs.

---

## 29. Distinguish Absence From Failure

This distinction is critical in production systems.

### Expected absence

```java
Optional<User> findUserById(Long id);
```

No user:

```java
Optional.empty()
```

### Exceptional failure

```text
Database unavailable
Network timeout
Corrupt response
Authentication failure
Unexpected infrastructure error
```

These should generally be represented through exceptions or a more expressive result type.

Don't use:

```java
Optional.empty()
```

to hide an infrastructure failure.

Bad:

```java
try {
    return Optional.ofNullable(repository.find(id));
} catch (Exception e) {
    return Optional.empty();
}
```

This destroys important failure information.

---

## 30. Don't Swallow Exceptions With Optional

This is a serious anti-pattern:

```java
public Optional<User> findUser(Long id) {
    try {
        return Optional.ofNullable(repository.find(id));
    } catch (Exception e) {
        return Optional.empty();
    }
}
```

Now these two states become indistinguishable:

```text
User does not exist
        ↓
Optional.empty()

Database crashed
        ↓
Optional.empty()
```

This makes production debugging extremely difficult.

Instead, allow the actual infrastructure exception to propagate or translate it into an appropriate domain/application exception.

---

## 31. Avoid Optional for Validation Errors

Optional is not a replacement for validation frameworks or domain error types.

Avoid:

```java
Optional<User> createUser(UserRequest request)
```

when creation can fail for many reasons:

```text
Invalid email
Duplicate user
Weak password
Unsupported country
Database failure
```

Optional only communicates:

```text
value exists / doesn't exist
```

For multiple failure modes, consider:

```text
Result<T, E>
Either<T, E>
Domain-specific error type
Exception hierarchy
```

depending on the architecture.

---

## 32. Use Optional for Lookup, Not Workflow State

Good:

```java
Optional<User> findUserByEmail(String email);
```

Less appropriate:

```java
Optional<PaymentProcessingState> paymentState;
```

if the application is actually modeling a complex workflow.

Workflow states usually deserve explicit domain modeling:

```java
enum PaymentStatus {
    CREATED,
    PROCESSING,
    SUCCESS,
    FAILED
}
```

Optional should not replace meaningful domain states.

---

## 33. Don't Automatically Convert Every Null Check

Not every null check needs Optional.

This:

```java
if (config == null) {
    return DEFAULT_TIMEOUT;
}

return config.getTimeout();
```

may be clearer than:

```java
return Optional.ofNullable(config)
        .map(Config::getTimeout)
        .orElse(DEFAULT_TIMEOUT);
```

Both are valid.

Choose based on:

* Readability
* Complexity
* Frequency
* API design
* Business meaning

---

## 34. Prefer Imperative Code When It Is Clearer

Functional style is not automatically superior.

For example:

```java
if (user == null) {
    return;
}

if (!user.isActive()) {
    return;
}

process(user);
```

may be clearer than forcing everything into:

```java
Optional.ofNullable(user)
        .filter(User::isActive)
        .ifPresent(this::process);
```

Both are valid.

The right choice is the one that communicates intent most clearly.

---

## 35. Avoid Side Effects Inside Optional Transformations

Avoid:

```java
optional.map(user -> {
    audit(user);
    return user.getName();
});
```

Now `map()` is performing both:

```text
Transformation
+
Side effect
```

Prefer separating concerns:

```java
optional.ifPresent(this::audit);

Optional<String> name =
        optional.map(User::getName);
```

This makes the pipeline easier to reason about.

---

## 36. Keep Mapping Functions Pure When Possible

Prefer:

```java
optional.map(User::getName);
```

over:

```java
optional.map(user -> {
    database.update(user);
    return user.getName();
});
```

A mapping operation should ideally describe:

```text
Input → Output
```

rather than:

```text
Input → Side effects + Output
```

This aligns Optional usage with functional programming principles.

---

## 37. Be Careful With `orElseGet()` Side Effects

`orElseGet()` is lazy, but the supplier can still contain side effects.

Example:

```java
optional.orElseGet(() -> {
    auditMissingValue();
    return loadDefault();
});
```

This is technically valid, but ask whether the fallback computation should really own the side effect.

Prefer keeping business side effects explicit when possible.

---

## 38. Use `Optional.stream()` When Integrating With Streams

Suppose:

```java
List<Optional<User>> users = ...;
```

You can flatten present values:

```java
List<User> result =
        users.stream()
                .flatMap(Optional::stream)
                .toList();
```

This is cleaner than:

```java
List<User> result =
        users.stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
```

The second approach works, but the first directly expresses:

> Convert each Optional into zero or one stream element.

---

## 39. Use Method References When They Improve Readability

Prefer:

```java
optional.map(User::getName);
```

over:

```java
optional.map(user -> user.getName());
```

when the method reference is straightforward.

Similarly:

```java
optional.ifPresent(System.out::println);
```

is concise and readable.

However, don't force method references when a lambda is clearer.

---

## 40. Don't Optimize Optional Prematurely

A common concern is:

> "Optional creates objects, therefore I should never use it."

This is usually too simplistic.

For normal application code:

```java
Optional<User> findUserById(Long id)
```

is often perfectly reasonable.

Performance optimization should be driven by:

* Profiling
* Allocation measurements
* Throughput requirements
* Latency requirements
* Hot-path analysis

Don't sacrifice a clear API merely because an allocation might theoretically exist.

---

## 41. Performance-Sensitive Code

In extremely hot paths, consider whether Optional adds unnecessary overhead.

For example:

```java
Optional<Integer>
```

may involve boxing.

For primitive-heavy processing:

```java
OptionalInt
```

or a direct primitive representation may be preferable.

Similarly, in tight loops, a traditional approach may sometimes outperform abstraction-heavy code.

But this should be based on measurements rather than assumptions.

---

## 42. Optional and Concurrency

Optional itself does not make mutable data thread-safe.

This:

```java
Optional<User> user;
```

does not automatically make:

```java
User
```

thread-safe.

Optional only represents:

```text
value present
or
value absent
```

It provides no synchronization.

If the contained object is mutable and shared between threads, normal concurrency rules still apply.

---

## 43. Optional and Immutability

Optional itself is designed as a value-based abstraction.

This makes it useful for functional-style transformations:

```java
Optional<String> result =
        optional
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(String::toUpperCase);
```

Each operation produces another Optional rather than modifying the existing one.

Conceptually:

```text
Optional<A>
    ↓
Optional<B>
    ↓
Optional<C>
```

This compositional model works well with immutable programming styles.

---

## 44. Optional and API Design

Consider:

```java
User findById(Long id);
```

The caller cannot determine from the method signature whether:

```text
null
```

is a valid result.

Compare:

```java
Optional<User> findById(Long id);
```

Now the contract communicates:

```text
Result may be absent.
```

This is valuable because APIs should communicate important domain semantics through their types whenever practical.

---

## 45. Optional at Service Boundaries

Suppose:

```java
public Optional<User> findUser(Long id)
```

The service can communicate:

```text
User may not exist.
```

But don't necessarily expose Optional directly over a REST boundary.

Instead:

```text
Service Layer
      ↓
Optional<User>
      ↓
Controller
      ↓
HTTP response
```

For example:

```text
Optional.empty()
      ↓
HTTP 404 Not Found
```

The REST API should communicate absence using HTTP semantics rather than Java's Optional abstraction.

---

## 46. Optional and Repository APIs

Optional is particularly natural for repository lookups:

```java
Optional<User> findById(Long id);
```

because the semantic model is:

```text
Search
   ↓
Found
   → Optional<User>

Not Found
   → Optional.empty()
```

This is one of the most common legitimate uses of Optional in enterprise Java applications.

---

## 47. Code Review Checklist

When reviewing Optional usage, ask:

```text
[ ] Is absence a legitimate outcome?

[ ] Does Optional make the API contract clearer?

[ ] Is Optional being used as a return type appropriately?

[ ] Is Optional being used unnecessarily as a field?

[ ] Is Optional being used unnecessarily as a parameter?

[ ] Is isPresent() + get() avoidable?

[ ] Is map() being used correctly?

[ ] Should map() actually be flatMap()?

[ ] Is orElse() accidentally triggering expensive work?

[ ] Should orElseGet() be used?

[ ] Is orElseThrow() more appropriate?

[ ] Is an exception being incorrectly converted to Optional.empty()?

[ ] Is the Optional chain still readable?

[ ] Are side effects hidden inside transformations?

[ ] Is performance actually relevant, or is optimization premature?
```

---

## 48. Common Anti-Patterns

### Anti-Pattern 1 — Optional + `get()`

```java
if (optional.isPresent()) {
    return optional.get();
}
```

Prefer:

```java
return optional.orElseThrow();
```

---

### Anti-Pattern 2 — Optional as a Field

```java
private Optional<String> name;
```

Avoid by default.

---

### Anti-Pattern 3 — Optional as a Parameter

```java
void process(Optional<User> user)
```

Avoid by default.

---

### Anti-Pattern 4 — Optional Returning `null`

```java
Optional<User> findUser() {
    return null;
}
```

Always return:

```java
Optional.empty();
```

when absent.

---

### Anti-Pattern 5 — Optional for Collections

```java
Optional<List<User>>
```

Usually prefer:

```java
List<User>
```

---

### Anti-Pattern 6 — Hiding Exceptions

```java
catch (Exception e) {
    return Optional.empty();
}
```

This can hide serious production failures.

---

### Anti-Pattern 7 — Giant Optional Chains

Long chains can become harder to understand than straightforward imperative code.

---

### Anti-Pattern 8 — Eager Expensive Fallback

```java
optional.orElse(loadFromDatabase());
```

Prefer:

```java
optional.orElseGet(this::loadFromDatabase);
```

when appropriate.

---

## 49. Best-Practice Decision Guide

```text
                     Do you have a possibly absent value?
                                  │
                                 Yes
                                  │
                         Is this an API result?
                          │                │
                         Yes               No
                          │                │
                  Optional<T>       Can normal null/
                                    imperative logic
                                      be clearer?
                                      │       │
                                     Yes      No
                                      │       │
                                  Use it    Consider
                                           Optional
```

For an Optional already in hand:

```text
Need to transform?
    │
    ├── T → R
    │     └── map()
    │
    └── T → Optional<R>
          └── flatMap()

Need a condition?
    └── filter()

Need an action?
    └── ifPresent()

Need a default?
    ├── cheap → orElse()
    └── expensive/lazy → orElseGet()

Need failure when absent?
    └── orElseThrow()

Need another Optional source?
    └── or()
```

---

## 50. SDE-1 Interview Questions

1. What are the best practices for using Optional?
2. Why shouldn't `Optional.get()` be used blindly?
3. What is the difference between `orElse()` and `orElseGet()`?
4. When should a method return Optional?
5. What is the difference between `map()` and `flatMap()`?
6. Should Optional be used for fields?
7. Should Optional be used for method parameters?
8. Why is `Optional<List<T>>` usually unnecessary?
9. What should an Optional-returning method return when no value exists?
10. What is the purpose of `orElseThrow()`?

---

## 51. SDE-2 Interview Questions

1. Why is Optional better suited for return types than method parameters?
2. Why can `orElse()` cause unnecessary computation?
3. When would you choose `orElseGet()` over `orElse()`?
4. Why shouldn't infrastructure exceptions be converted to `Optional.empty()`?
5. When is `isPresent()` + `get()` acceptable?
6. Why can excessive Optional chaining hurt readability?
7. How would you refactor nested null checks using Optional?
8. How would you combine Optional with Stream API?
9. When should you use `flatMap()`?
10. What are the API-design benefits of Optional?
11. What are the limitations of Optional?
12. When would you deliberately choose imperative code instead of Optional?
13. Why shouldn't Optional generally be used for DTO fields?
14. What is the difference between absence and failure?
15. How would you review Optional usage in a production Java codebase?

---

## 52. SDE-3 Interview Questions

1. When does Optional improve API design, and when does it make the API worse?
2. How would you design a lookup API that distinguishes "not found" from infrastructure failure?
3. Why is Optional not a general-purpose error-handling mechanism?
4. How can Optional affect allocation and performance?
5. When should primitive Optional types be considered?
6. How can excessive Optional usage affect domain-model design?
7. How would Optional interact with persistence and serialization frameworks?
8. Would you expose Optional through a REST API? Why or why not?
9. How would you migrate a legacy `null`-returning API to Optional safely?
10. How would you prevent Optional from hiding production failures?
11. How do Optional pipelines relate to functional programming?
12. When does an Optional pipeline become less readable than imperative code?
13. How would you design Optional-based APIs for a high-throughput service?
14. How does Optional interact with immutability and concurrency?
15. What would you look for during a code review of heavy Optional usage?

---

## 53. Quick Revision

```text
OPTIONAL BEST PRACTICES

Prefer:
    Optional<T> as return type
    of() when null is invalid
    ofNullable() at nullable boundaries
    map() for T → R
    flatMap() for T → Optional<R>
    filter() for conditions
    ifPresent() for actions
    orElse() for cheap defaults
    orElseGet() for lazy/expensive defaults
    orElseThrow() for required values
    or() for alternative Optional sources

Avoid:
    Optional fields by default
    Optional method parameters
    Optional<List<T>>
    Optional<Optional<T>>
    Optional + get()
    Returning null from Optional methods
    Swallowing exceptions as Optional.empty()
    Giant Optional chains
    Side effects hidden inside map()
    Optional everywhere
```

---

## 54. Golden Rules

```text
1. Optional is primarily an API-design tool.

2. Use it when absence is a legitimate part of the contract.

3. Don't use Optional as a universal replacement for null.

4. Prefer Optional return types for lookup-style operations.

5. Avoid Optional fields and parameters by default.

6. Never return null from an Optional-returning method.

7. Don't blindly use isPresent() + get().

8. Use map() for normal transformations.

9. Use flatMap() when the mapper returns Optional.

10. Understand that orElse() is eager.

11. Use orElseGet() for lazy fallback computation.

12. Use orElseThrow() when absence is an error.

13. Don't convert exceptions into Optional.empty().

14. Don't use Optional when ordinary imperative code is clearer.

15. Optimize for clarity first and performance based on measurement.
```

---

## 55. Related Topics

* [Optional Fundamentals](./33-Optional-Fundamentals.md)
* [Optional Operations](./34-Optional-Operations.md)
* [Optional Pitfalls](./36-Optional-Pitfalls.md)
* [Functional Programming Principles](../03-Functional-Programming-Principles.md)
* [Pure Functions](../04-Pure-Functions.md)
* [Immutability](../06-Immutability.md)
* [Lambda Expressions](../11-Lambda-Expressions.md)
* [Functional Interfaces](../12-Functional-Interfaces.md)
* [Stream API Fundamentals](../17-Stream-API-Fundamentals.md)
* [FlatMap and Nested Data](../21-FlatMap-and-Nested-Data.md)

---

## 56. Key Takeaway

The best use of Optional can be summarized as:

```text
                Optional
                   │
          ┌────────┴────────┐
          │                 │
       Good Use          Bad Use
          │                 │
   Explicit absence    Everywhere
   API return values   Fields by default
   Lookup operations   Parameters by default
   Safe composition   Error swallowing
   Functional flow    Giant chains
```

The most important principle is:

> **Optional should make the absence of a value explicit and the resulting code easier to reason about. If it makes the code more complicated without improving the contract or safety, don't use it.**

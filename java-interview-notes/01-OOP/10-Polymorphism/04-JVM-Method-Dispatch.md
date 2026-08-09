# Part 4 — JVM Polymorphism & Method Dispatch

> **Continuation of `06-Polymorphism.md`**
>
> This part covers:
>
> * JVM method invocation model
> * Method resolution vs method selection
> * Method descriptors
> * Symbolic references
> * Constant pool
> * `invokevirtual`
> * `invokeinterface`
> * `invokespecial`
> * `invokestatic`
> * `invokedynamic`
> * Virtual method dispatch
> * vtables
> * Interface dispatch
> * itables
> * Class Hierarchy Analysis
> * Devirtualization
> * Inline caches
> * Monomorphic / bimorphic / megamorphic call sites
> * JIT compilation
> * Method inlining
> * Polymorphism and performance
> * Bytecode inspection
> * JVM interview questions

---

# 63. JVM View of Polymorphism

At the Java source level, runtime polymorphism looks simple:

```java
Animal animal = new Dog();

animal.sound();
```

We know:

```text
Reference Type = Animal
Runtime Type   = Dog
```

and therefore:

```text
Dog.sound()
```

should execute.

But the JVM does not execute Java source code directly.

The source code goes through several stages:

```text
Java Source
     ↓
javac
     ↓
Bytecode
     ↓
.class file
     ↓
JVM
     ↓
Class Loading
     ↓
Linking
     ↓
Bytecode Execution
     ↓
JIT Compilation
     ↓
Machine Code
```

Understanding polymorphism at the JVM level requires understanding what happens between:

```text
animal.sound();
```

and:

```text
Dog.sound()
```

---

# 64. Method Invocation in the JVM

The JVM specification defines several method invocation instructions.

The major ones are:

```text
invokevirtual
invokeinterface
invokespecial
invokestatic
invokedynamic
```

They serve different purposes.

---

# 64.1 Quick Comparison

| Instruction       | Typical Use                                              |
| ----------------- | -------------------------------------------------------- |
| `invokevirtual`   | Virtual instance method invocation                       |
| `invokeinterface` | Interface method invocation                              |
| `invokespecial`   | Constructors, private methods, explicit superclass calls |
| `invokestatic`    | Static methods                                           |
| `invokedynamic`   | Dynamically linked call sites, lambdas, method handles   |

A common interview mistake is to assume:

```text
method call
    ↓
invokevirtual
```

for every Java method.

That is not correct.

The bytecode instruction depends on the kind of invocation.

---

# 65. Method Descriptor

At the JVM level, methods are identified using descriptors.

A JVM method descriptor contains:

```text
parameter types + return type
```

Example:

```java
int add(int a, int b)
```

has the descriptor:

```text
(II)I
```

Meaning:

```text
(
  int
  int
)
int
```

---

# 65.1 Common JVM Descriptors

| Java Type  | JVM Descriptor        |
| ---------- | --------------------- |
| `byte`     | `B`                   |
| `char`     | `C`                   |
| `double`   | `D`                   |
| `float`    | `F`                   |
| `int`      | `I`                   |
| `long`     | `J`                   |
| `short`    | `S`                   |
| `boolean`  | `Z`                   |
| `void`     | `V`                   |
| `Object`   | `Ljava/lang/Object;`  |
| `String`   | `Ljava/lang/String;`  |
| `int[]`    | `[I`                  |
| `Object[]` | `[Ljava/lang/Object;` |

---

# 65.2 Example

Java:

```java
String getName(int id)
```

JVM descriptor:

```text
(I)Ljava/lang/String;
```

Java:

```java
void process(String value)
```

Descriptor:

```text
(Ljava/lang/String;)V
```

---

# 66. Method Signature vs JVM Method Descriptor

This distinction is important.

At the Java language level:

```text
Method signature
=
name + parameter types
```

Return type is not part of the Java method signature for overload resolution.

At the JVM level, a method descriptor includes:

```text
parameter types + return type
```

For example:

```java
String getValue()
```

has:

```text
()Ljava/lang/String;
```

while:

```java
Object getValue()
```

has:

```text
()Ljava/lang/Object;
```

This difference becomes important when understanding:

* Covariant returns
* Bridge methods
* Bytecode
* JVM dispatch

---

# 67. Constant Pool and Method References

A `.class` file contains a constant pool.

The constant pool contains symbolic information used by bytecode instructions.

For method invocation, bytecode can contain references to methods using structures such as:

```text
CONSTANT_Methodref
CONSTANT_InterfaceMethodref
```

Conceptually:

```text
invokevirtual
      ↓
Constant Pool Entry
      ↓
Symbolic Method Reference
      ↓
Class + Method Name + Descriptor
```

The JVM resolves symbolic references as required according to the JVM linking process.

---

# 68. Method Resolution vs Method Selection

This distinction is extremely important.

## Method Resolution

Resolution determines the symbolic method being referred to.

Conceptually:

```text
Which method declaration does this symbolic reference identify?
```

## Method Selection

Selection determines the actual implementation to execute for a polymorphic invocation.

Conceptually:

```text
Given the runtime object,
which overriding implementation should execute?
```

Therefore:

```text
Resolution
    ↓
Identify method reference

Selection / Dispatch
    ↓
Choose runtime implementation
```

Do not treat these as exactly the same operation.

---

# 69. `invokevirtual`

`invokevirtual` is the classic JVM instruction associated with virtual instance method invocation.

Consider:

```java
class Animal {

    void sound() {
        System.out.println("Animal");
    }
}
```

```java
class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog");
    }
}
```

Usage:

```java
Animal animal = new Dog();

animal.sound();
```

The call commonly compiles to an instruction involving:

```text
invokevirtual
```

---

# 69.1 Conceptual Bytecode

You may see something conceptually similar to:

```text
aload_1
invokevirtual #X
```

Meaning:

```text
aload_1
    ↓
Load object reference

invokevirtual
    ↓
Invoke virtual instance method
```

The `#X` is an index into the constant pool.

---

# 69.2 `invokevirtual` Does Not Mean "Always Call Parent"

A common misconception is:

```text
invokevirtual
    ↓
call method declared in reference type
```

That is incomplete.

The symbolic reference identifies a method, but virtual dispatch can select an overriding implementation based on the runtime object.

Example:

```java
Animal animal = new Dog();

animal.sound();
```

The runtime implementation can be:

```text
Dog.sound()
```

---

# 69.3 Conceptual Dispatch

```text
                  invokevirtual
                       │
                       ▼
              Method reference
                       │
                       ▼
                Runtime object
                       │
                       ▼
             Runtime method lookup
                       │
                       ▼
                  Dog.sound()
```

The exact implementation strategy is JVM implementation-specific.

The JVM specification defines the required behavior, not necessarily a particular internal data structure such as a vtable.

---

# 70. `invokeinterface`

When invoking an interface method, bytecode can use:

```text
invokeinterface
```

Example:

```java
interface Payment {

    void pay();
}
```

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Card");
    }
}
```

Usage:

```java
Payment payment = new CardPayment();

payment.pay();
```

The call can compile to:

```text
invokeinterface
```

---

# 70.1 Conceptual Flow

```text
Payment reference
       ↓
invokeinterface
       ↓
Runtime object
       ↓
CardPayment
       ↓
CardPayment.pay()
```

---

# 70.2 Why Is `invokeinterface` Different?

An interface does not provide a single conventional class inheritance chain in the same way a class hierarchy does.

A class can implement multiple interfaces.

For example:

```java
class Printer
        implements Printable, Scannable, Closeable {
}
```

Therefore interface dispatch can require different implementation strategies.

---

# 71. `invokespecial`

`invokespecial` is used for special invocation semantics.

Important examples include:

* Constructors
* Private methods
* Explicit superclass method invocation

---

# 71.1 Constructor Invocation

Consider:

```java
class Parent {

    Parent() {
    }
}
```

```java
class Child extends Parent {

    Child() {
        super();
    }
}
```

The superclass constructor invocation uses:

```text
invokespecial
```

conceptually.

---

# 71.2 `super.method()`

Consider:

```java
class Parent {

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    @Override
    void show() {
        System.out.println("Child");
    }

    void test() {
        super.show();
    }
}
```

The explicit superclass invocation uses special invocation semantics rather than ordinary virtual dispatch.

Conceptually:

```text
super.show()
    ↓
invokespecial
    ↓
Parent.show()
```

---

# 71.3 Private Methods

Private methods also use special invocation semantics in relevant cases.

Example:

```java
class Parent {

    private void test() {
        System.out.println("Parent");
    }
}
```

A call to the private method is not a virtual override lookup.

This is consistent with the fact that private methods cannot participate in subclass overriding.

---

# 72. `invokestatic`

Static methods use:

```text
invokestatic
```

Example:

```java
class Utility {

    static void print() {
        System.out.println("Hello");
    }
}
```

Usage:

```java
Utility.print();
```

Conceptually:

```text
invokestatic
      ↓
Utility.print()
```

There is no runtime receiver object for normal static invocation.

---

# 72.1 Why Static Methods Are Not Polymorphic

Compare:

```java
parent.show();
```

for an instance method with:

```java
Parent.show();
```

for a static method.

The first can involve runtime dispatch.

The second identifies a class-level method.

Therefore:

```text
Instance method
    ↓
Potential runtime dispatch

Static method
    ↓
No virtual receiver dispatch
```

---

# 73. `invokedynamic`

`invokedynamic` is different from the traditional method invocation instructions.

It provides a JVM mechanism for dynamically linked call sites.

It is heavily used by Java language features such as:

* Lambdas
* Method references
* String concatenation in modern Java
* Dynamic language implementations
* Method handles

---

# 73.1 Lambda Example

```java
Runnable task = () -> {
    System.out.println("Hello");
};
```

The lambda does not require the JVM to create an ordinary anonymous class in the traditional source-level sense.

Modern Java commonly uses:

```text
invokedynamic
```

to bootstrap the lambda call site.

---

# 73.2 Why `invokedynamic` Matters

It separates the bytecode instruction from a fixed compile-time implementation strategy.

Conceptually:

```text
invokedynamic
      ↓
Bootstrap method
      ↓
Call site
      ↓
Target method handle
```

This provides flexibility for runtime linkage.

---

# 74. Invocation Instruction Summary

```text
                  JVM Invocation
                        │
        ┌───────────────┼────────────────┐
        │               │                │
        ▼               ▼                ▼
 invokevirtual    invokeinterface    invokespecial
        │               │                │
 virtual class      interface        constructor /
 instance method    dispatch          private /
                                      super
        │
        └──────────────┬───────────────┐
                       │               │
                       ▼               ▼
                 invokestatic    invokedynamic
                       │               │
                   static          dynamic
                   methods         call sites
```

---

# 75. Virtual Method Dispatch

Suppose:

```java
class Animal {

    void sound() {
        System.out.println("Animal");
    }
}
```

```java
class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog");
    }
}
```

Then:

```java
Animal animal = new Dog();

animal.sound();
```

The important property is:

```text
The runtime object determines the overriding implementation.
```

Conceptually:

```text
Reference
   ↓
Animal
   ↓
invokevirtual
   ↓
Runtime object = Dog
   ↓
Dog.sound()
```

---

# 76. Virtual Method Table — vtable

Many JVM implementations use a data structure conceptually similar to a **virtual method table**, commonly called a vtable, to speed up virtual method dispatch.

Important:

> The JVM specification does not require a vtable.

A vtable is an implementation technique.

---

# 76.1 Conceptual Structure

Suppose:

```java
class Animal {

    void sound() {
    }

    void eat() {
    }
}
```

Conceptually:

```text
Animal vtable
-----------------------
slot 0 → Animal.sound
slot 1 → Animal.eat
```

Now:

```java
class Dog extends Animal {

    @Override
    void sound() {
    }
}
```

Conceptually:

```text
Dog vtable
-----------------------
slot 0 → Dog.sound
slot 1 → Animal.eat
```

---

# 76.2 Why Same Slots?

The purpose is to allow efficient dispatch.

Suppose:

```java
animal.sound();
```

The runtime can conceptually:

```text
1. Identify runtime class
2. Locate vtable
3. Find method slot
4. Jump to implementation
```

Instead of searching the entire class hierarchy every time.

---

# 76.3 Conceptual Dispatch

```text
Animal reference
      ↓
Runtime object
      ↓
Dog class metadata
      ↓
Dog vtable
      ↓
sound() slot
      ↓
Dog.sound()
```

Again, this is a conceptual model, not a requirement imposed by the JVM specification.

---

# 77. Interface Dispatch and itables

Interface dispatch can be implemented using structures conceptually similar to **itable** structures.

An itable can be thought of as helping map interface methods to concrete implementations.

Again:

> **The JVM specification does not require an itable.**

It is an implementation technique.

---

# 77.1 Example

```java
interface Payment {

    void pay();
}
```

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
    }
}
```

Conceptually:

```text
Payment
   │
   │ pay()
   ▼
CardPayment.pay()
```

An implementation may maintain metadata that helps resolve this interface dispatch efficiently.

---

# 78. vtable vs itable

| Feature                       | vtable                | itable                          |
| ----------------------------- | --------------------- | ------------------------------- |
| Common purpose                | Dispatch optimization | Interface dispatch optimization |
| Typical association           | Class hierarchy       | Interface implementation        |
| JVM specification requirement | No                    | No                              |
| Main problem                  | Virtual method lookup | Interface method lookup         |
| Implementation detail         | Yes                   | Yes                             |

Do not state in an interview:

> "The JVM specification says Java uses vtables."

A better answer is:

> "A JVM implementation may use structures such as vtables and itables to optimize method dispatch. The JVM specification defines the observable behavior, not these specific data structures."

---

# 79. Class Hierarchy Analysis — CHA

The JIT compiler can analyze the class hierarchy to make optimization decisions.

This is called:

> **Class Hierarchy Analysis (CHA)**

Suppose:

```java
class Animal {

    void sound() {
    }
}
```

and currently only:

```java
class Dog extends Animal {

    @Override
    void sound() {
    }
}
```

exists.

The JIT may determine that the call site has only one possible implementation under current assumptions.

---

# 79.1 Why CHA Helps

Suppose:

```java
Animal animal = new Dog();

animal.sound();
```

A generic virtual call may require dispatch.

But if the JIT can prove that:

```text
Only Dog overrides sound()
```

it may optimize the call.

Potential optimization:

```text
virtual dispatch
      ↓
direct call
```

This is related to:

> **Devirtualization**

---

# 80. Devirtualization

Devirtualization means replacing an indirect/virtual method dispatch with a more direct call when the compiler can safely determine the target.

Conceptually:

```text
Before:

animal.sound()
      ↓
virtual dispatch
      ↓
Dog.sound()

After optimization:

animal.sound()
      ↓
direct Dog.sound()
```

This can reduce dispatch overhead and enable further optimizations such as method inlining.

---

# 80.1 Important Caveat

Devirtualization is an optimization.

It does not change Java's semantics.

If later class loading or runtime assumptions invalidate the optimization, the JVM can use mechanisms such as guards and deoptimization to preserve correctness.

---

# 81. JIT Compilation

The JVM does not necessarily interpret every method forever.

Frequently executed code can become "hot".

The JIT compiler can compile hot bytecode into native machine code.

Conceptually:

```text
Bytecode
   ↓
Execution
   ↓
Profiling
   ↓
Hot method detected
   ↓
JIT compilation
   ↓
Native machine code
```

---

# 81.1 Why This Matters for Polymorphism

The JIT can collect runtime information about call sites.

For example:

```java
void process(Animal animal) {
    animal.sound();
}
```

The JIT can observe:

```text
process()
   ↓
sound() call site
   ↓
Mostly Dog
```

That runtime profile can be used for optimization.

---

# 82. Inline Caches

An inline cache is a technique used to optimize dynamic dispatch.

A call site can remember information about previously observed receiver types.

---

# 82.1 Monomorphic Call Site

Suppose:

```java
void process(Animal animal) {
    animal.sound();
}
```

and every invocation receives:

```text
Dog
```

The call site is effectively:

```text
Monomorphic
```

because one receiver type dominates the observed profile.

Conceptually:

```text
sound() call site
       ↓
     Dog only
       ↓
Dog.sound()
```

This is highly optimizable.

---

# 82.2 Bimorphic Call Site

Suppose the same call site sees:

```text
Dog
Cat
```

Then it may be considered:

```text
Bimorphic
```

Conceptually:

```text
sound()
  │
  ├── Dog → Dog.sound()
  │
  └── Cat → Cat.sound()
```

The JVM can potentially optimize this using type checks and specialized paths.

---

# 82.3 Megamorphic Call Site

Suppose a call site observes many receiver types:

```text
Dog
Cat
Horse
Cow
Lion
Tiger
...
```

The call site may become:

```text
Megamorphic
```

A highly polymorphic call site can make aggressive direct-call specialization less effective.

---

# 82.4 Why Polymorphism Can Affect Performance

A simplified progression is:

```text
Monomorphic
     ↓
Easy to specialize

Bimorphic
     ↓
Can often specialize with a small number of checks

Megamorphic
     ↓
More difficult to specialize directly
```

This does **not** mean:

> "Polymorphism is slow."

Modern JVMs optimize many polymorphic call sites extremely well.

---

# 83. Method Inlining

Inlining means replacing a method call with the method body.

Suppose:

```java
int square(int x) {
    return x * x;
}
```

and:

```java
int result = square(10);
```

The JIT may conceptually transform it into:

```java
int result = 10 * 10;
```

The actual optimization is more sophisticated, but the conceptual idea is:

```text
method call
    ↓
method body inserted
```

---

# 83.1 Why Inlining Helps Polymorphism

Consider:

```java
animal.sound();
```

If the JIT can determine the likely target:

```text
Dog.sound()
```

it may:

```text
devirtualize
     ↓
inline
     ↓
optimize surrounding code
```

This can eliminate both dispatch and call overhead.

---

# 83.2 Inlining Enables Other Optimizations

Inlining can expose code to further optimizations such as:

* Constant propagation
* Dead-code elimination
* Common-subexpression elimination
* Escape analysis
* Scalar replacement
* Loop optimizations

Therefore the value of inlining is often much greater than simply removing method-call overhead.

---

# 84. Deoptimization

JIT optimizations are based on runtime assumptions.

Suppose the JVM observes:

```text
Only Dog implementations
```

and optimizes:

```java
animal.sound();
```

Later another class is loaded:

```java
class Cat extends Animal {

    @Override
    void sound() {
    }
}
```

The previous assumption may no longer hold.

The JVM can invalidate or adjust the optimized code.

This process is generally called:

> **Deoptimization**

The JVM returns to a correct execution strategy and may later recompile using updated profiling information.

---

# 85. Polymorphic Call-Site Lifecycle

A useful conceptual model:

```text
                 Method Call
                     │
                     ▼
              Initial execution
                     │
                     ▼
                Profiling
                     │
          ┌──────────┼──────────┐
          │          │          │
          ▼          ▼          ▼
     Monomorphic  Bimorphic  Megamorphic
          │          │          │
          ▼          ▼          ▼
      Specialize  Type checks  Generic dispatch
          │
          ▼
      Devirtualize
          │
          ▼
       Inline
          │
          ▼
      Optimize
```

This is a conceptual model rather than a guarantee of one exact implementation path.

---

# 86. `final` and JVM Optimization

A `final` method cannot be overridden.

This can provide stronger static information to the compiler/JIT.

Example:

```java
class Payment {

    final void validate() {
        // ...
    }
}
```

Because subclasses cannot override `validate()`, there is no subclass implementation to dispatch to.

However:

> Do not claim that every `final` method is automatically inlined.

Inlining is a JIT optimization decision.

The JIT considers many factors.

---

# 87. `private` and Dispatch

Private methods are not dynamically overridden.

Example:

```java
class Parent {

    private void validate() {
    }

    void process() {
        validate();
    }
}
```

A subclass cannot replace the parent's private implementation.

This gives the compiler/JVM stronger knowledge than a normal overridable virtual method.

---

# 88. Static Methods and JVM Dispatch

Static method calls do not use normal receiver-based virtual dispatch.

Example:

```java
class Utility {

    static void process() {
    }
}
```

Bytecode uses:

```text
invokestatic
```

rather than:

```text
invokevirtual
```

This is why:

```java
Parent p = new Child();

p.staticMethod();
```

does not dynamically select `Child.staticMethod()`.

---

# 89. `super` and JVM Dispatch

Consider:

```java
class Parent {

    void show() {
        System.out.println("Parent");
    }
}
```

```java
class Child extends Parent {

    @Override
    void show() {
        System.out.println("Child");
    }

    void test() {
        super.show();
    }
}
```

Conceptually:

```text
super.show()
     ↓
special invocation
     ↓
Parent.show()
```

There is no normal virtual selection of `Child.show()`.

---

# 90. `invokevirtual` vs `invokeinterface`

This is a common interview question.

## `invokevirtual`

Typically used for virtual instance method calls on classes.

```java
Animal animal = new Dog();

animal.sound();
```

## `invokeinterface`

Used for interface method invocation.

```java
Payment payment = new CardPayment();

payment.pay();
```

Conceptually:

```text
Class reference
    ↓
invokevirtual

Interface reference
    ↓
invokeinterface
```

---

# 91. `invokevirtual` vs `invokespecial`

| `invokevirtual`                    | `invokespecial`                             |
| ---------------------------------- | ------------------------------------------- |
| Virtual instance dispatch          | Special invocation                          |
| Can select overridden method       | Does not perform ordinary virtual selection |
| Used for normal instance calls     | Constructors                                |
| Normal inherited instance behavior | `super` calls                               |
| Runtime dispatch possible          | Private/special semantics                   |

---

# 92. `invokeinterface` vs `invokespecial`

An interface call:

```java
payment.pay();
```

can use:

```text
invokeinterface
```

while an explicit special invocation such as:

```java
SomeInterface.super.defaultMethod();
```

has special invocation semantics.

---

# 93. Bytecode Inspection with `javap`

If you want to understand JVM polymorphism deeply, learn:

```bash
javap
```

Compile:

```bash
javac Main.java
```

Then:

```bash
javap -c Main
```

For more information:

```bash
javap -c -v Main
```

---

# 93.1 Example

Java:

```java
class Animal {

    void sound() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    @Override
    void sound() {
        System.out.println("Dog");
    }

    public static void main(String[] args) {

        Animal animal = new Dog();

        animal.sound();
    }
}
```

Compile:

```bash
javac Dog.java
```

Inspect:

```bash
javap -c -v Dog
```

Look for:

```text
invokevirtual
```

associated with the virtual method call.

---

# 94. Inspecting Interface Dispatch

Example:

```java
interface Payment {

    void pay();
}
```

```java
class CardPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Card");
    }

    public static void main(String[] args) {

        Payment payment = new CardPayment();

        payment.pay();
    }
}
```

Compile and inspect:

```bash
javac CardPayment.java
javap -c -v CardPayment
```

The interface invocation can appear as:

```text
invokeinterface
```

---

# 95. Inspecting Constructors

Example:

```java
class Parent {

    Parent() {
    }
}

class Child extends Parent {

    Child() {
        super();
    }
}
```

Inspect:

```bash
javap -c Child
```

You can observe constructor invocation using:

```text
invokespecial
```

---

# 96. Inspecting Static Methods

Example:

```java
class Utility {

    static void test() {
        System.out.println("Hello");
    }

    public static void main(String[] args) {
        Utility.test();
    }
}
```

Inspect:

```bash
javap -c Utility
```

The invocation uses:

```text
invokestatic
```

---

# 97. Bytecode Is Not the Same as Machine Code

This distinction is important.

Java source:

```text
.java
```

becomes:

```text
.class
```

which contains:

```text
JVM bytecode
```

The JVM may interpret bytecode or compile hot code into:

```text
native machine code
```

Therefore:

```text
Java Source
     ↓
Bytecode
     ↓
JVM execution
     ↓
JIT
     ↓
Native code
```

---

# 98. JVM Specification vs JVM Implementation

This distinction is essential for senior-level interviews.

The JVM specification defines behavior such as:

* Method invocation semantics
* Class loading
* Verification
* Resolution
* Bytecode instructions
* Runtime behavior

But it does not require a particular implementation strategy such as:

```text
vtable
itable
inline cache
specific JIT algorithm
specific object layout
```

Therefore say:

> "A JVM implementation may use vtables and itables to optimize dispatch."

Not:

> "The JVM specification mandates vtables."

---

# 99. Polymorphism Performance

A common beginner statement is:

> "Polymorphism is slow because every method call requires searching the class hierarchy."

This is not an accurate description of modern JVM behavior.

Modern JVMs use:

* Profiling
* Inline caches
* Devirtualization
* Method inlining
* Class hierarchy analysis
* Speculative optimization
* Deoptimization

to make many polymorphic calls highly efficient.

---

# 99.1 Conceptual Performance

Naive conceptual model:

```text
method call
    ↓
lookup
    ↓
implementation
```

Optimized JIT model may become:

```text
method call
    ↓
known receiver type
    ↓
direct call
    ↓
inlining
    ↓
machine-level optimized code
```

---

# 100. When Polymorphism Can Become Difficult to Optimize

Highly polymorphic call sites can be harder to optimize.

Example:

```java
void process(Animal animal) {
    animal.sound();
}
```

If this call site receives:

```text
Dog
Cat
Horse
Cow
Lion
Tiger
Elephant
...
```

the JVM may not be able to specialize the call to a single implementation.

This is one reason the terms:

```text
monomorphic
bimorphic
megamorphic
```

are useful.

---

# 101. Monomorphic Example

```java
Animal animal = new Dog();

for (int i = 0; i < 1_000_000; i++) {
    animal.sound();
}
```

If the runtime profile shows only:

```text
Dog
```

the call site can be highly predictable.

Potential optimization:

```text
animal.sound()
      ↓
Dog.sound()
      ↓
inline
```

---

# 102. Bimorphic Example

Suppose:

```java
void process(Animal animal) {
    animal.sound();
}
```

receives:

```text
70% Dog
30% Cat
```

The call site is effectively bimorphic.

The JIT may use a guarded strategy:

```text
if runtimeClass == Dog
    Dog.sound()
else if runtimeClass == Cat
    Cat.sound()
else
    fallback dispatch
```

This is conceptual.

The exact generated code is JVM- and version-dependent.

---

# 103. Megamorphic Example

If a call site sees many types:

```text
Dog
Cat
Horse
Cow
Bird
Lion
Tiger
...
```

the JIT may use a more generic dispatch mechanism rather than a long sequence of type checks.

The exact strategy is implementation-specific.

---

# 104. Escape Analysis and Polymorphism

Escape analysis is another JIT optimization that can interact with object-oriented code.

Suppose:

```java
void process() {

    Dog dog = new Dog();

    dog.sound();
}
```

If the JIT can prove that the object does not escape the method or thread, it may optimize allocation-related operations.

Possible optimizations include:

* Scalar replacement
* Stack allocation-like elimination of heap allocation in generated code
* Lock elimination in appropriate cases

Be careful:

> Java objects are conceptually allocated according to the Java memory model and JVM semantics; saying "Java puts this object on the stack" simply because escape analysis exists is usually an oversimplification.

---

# 105. Polymorphism and Object Allocation

Do not confuse:

```text
Object allocation
```

with:

```text
Method dispatch
```

For:

```java
Animal animal = new Dog();
```

there are separate concerns:

```text
new Dog()
    ↓
Object creation / initialization

animal.sound()
    ↓
Method invocation / dispatch
```

The runtime optimization of one does not automatically imply the same optimization for the other.

---

# 106. Full JVM-Level Flow

Consider:

```java
Animal animal = new Dog();

animal.sound();
```

A useful conceptual flow is:

```text
                    Java Source
                        │
                        ▼
                Compile with javac
                        │
                        ▼
                     Bytecode
                        │
                        ▼
             Class Loading / Linking
                        │
                        ▼
                 Execute bytecode
                        │
                        ▼
                 invokevirtual
                        │
                        ▼
             Runtime receiver = Dog
                        │
                        ▼
              Method dispatch logic
                        │
              ┌─────────┴─────────┐
              │                   │
              ▼                   ▼
         Implementation       JVM optimization
              │                   │
              ▼                   ▼
         Dog.sound()       JIT / profiling
                                  │
                                  ▼
                           Devirtualization
                                  │
                                  ▼
                              Inlining
                                  │
                                  ▼
                           Native machine code
```

This is the complete conceptual journey.

---

# 107. Important JVM Terminology

You should be comfortable with these terms:

### Method Resolution

Identifying the method referenced by a symbolic reference.

### Method Selection

Choosing the implementation appropriate for the runtime receiver under the invocation semantics.

### Dynamic Dispatch

Selecting an overridden implementation based on runtime type.

### Virtual Invocation

Invocation where overriding can affect the selected implementation.

### Interface Dispatch

Runtime selection of an implementation through an interface reference.

### vtable

A possible implementation structure for efficient virtual dispatch.

### itable

A possible implementation structure for interface dispatch.

### CHA

Class Hierarchy Analysis.

### Devirtualization

Replacing dynamic dispatch with a more direct call when safe.

### Inline Cache

Call-site optimization based on observed receiver types.

### Monomorphic

One observed receiver type.

### Bimorphic

Two important receiver types.

### Megamorphic

Many receiver types.

### JIT

Just-In-Time compiler.

### Inlining

Replacing a method call with its body in optimized code.

### Deoptimization

Discarding or invalidating an optimized assumption when it no longer holds.

---

# 108. Interview Question — What Happens During `animal.sound()`?

Given:

```java
Animal animal = new Dog();

animal.sound();
```

A strong answer:

> At compile time, the compiler verifies that the reference type `Animal` has an applicable instance method named `sound`. The bytecode contains an appropriate invocation instruction, commonly `invokevirtual` for a class virtual method. At runtime, the JVM uses the actual receiver object, which is a `Dog`, to select the overriding implementation. A JVM implementation may use structures such as vtables or other dispatch mechanisms to make this efficient. The JIT may later optimize the call through profiling, devirtualization, and inlining.

That is a much stronger SDE-2/SDE-3 answer than simply:

> "The JVM calls Dog's method."

---

# 109. Interview Question — Does JVM Always Use vtables?

Correct answer:

> No. The JVM specification does not mandate vtables. A particular JVM implementation may use vtables, itables, inline caches, or other mechanisms to implement efficient dispatch.

---

# 110. Interview Question — Why Does `invokevirtual` Not Directly Identify the Final Implementation?

Because the bytecode instruction operates according to virtual invocation semantics.

The symbolic reference identifies a method declaration/reference.

The runtime receiver can determine the overridden implementation.

Conceptually:

```text
Symbolic reference
       ↓
Resolved method
       ↓
Runtime receiver
       ↓
Override selection
       ↓
Actual implementation
```

---

# 111. Interview Question — Why Does `invokeinterface` Exist?

Because interface method invocation has different dispatch semantics from ordinary class virtual invocation.

An object can implement multiple interfaces:

```java
class MyClass
    implements A, B, C
```

Therefore interface dispatch needs to identify the appropriate implementation for the interface method.

---

# 112. Interview Question — Why Is `super.method()` Different?

Because it explicitly requests superclass behavior.

Instead of:

```text
normal virtual dispatch
```

it uses special invocation semantics.

Conceptually:

```text
this.method()
    ↓
virtual dispatch

super.method()
    ↓
special superclass invocation
```

---

# 113. Interview Question — Why Can JIT Make Polymorphism Fast?

Because the JIT has runtime information unavailable to the static compiler.

It can observe:

```text
Call site → mostly Dog
```

and potentially optimize:

```text
virtual call
    ↓
guard / direct target
    ↓
inline
```

The JIT can also deoptimize if its assumptions stop being valid.

---

# 114. Interview Question — Is `final` Required for Inlining?

No.

A method does not need to be declared `final` to be inlined.

The JIT can inline non-final methods when it can safely establish or speculate on the target.

`final` simply removes the possibility of subclass overriding the method, which can simplify some reasoning.

---

# 115. Interview Question — Is Polymorphism Expensive?

The correct answer is nuanced.

Polymorphic dispatch can introduce indirection, but modern JVMs aggressively optimize method calls.

Possible optimizations include:

```text
Profiling
CHA
Devirtualization
Inline caches
Inlining
Speculative optimization
```

Therefore you should not make blanket claims that polymorphism is slow.

---

# 116. Interview Question — What Is a Megamorphic Call Site?

A call site that has observed many different receiver types and therefore has high polymorphism.

For example:

```java
animal.sound();
```

being invoked with many unrelated subclasses.

This can make direct specialization more difficult.

---

# 117. Interview Question — What Is Deoptimization?

Deoptimization is the process by which the JVM abandons or invalidates optimized compiled code when runtime assumptions used to create that optimization are no longer valid.

For example:

```text
Assumption:
Only Dog reaches call site

Optimization:
Direct Dog.sound()

Later:
Cat appears

Action:
Invalidate/recompile or use fallback
```

The JVM preserves Java semantics.

---

# 118. Interview Question — What Is the Difference Between Bytecode and Native Code?

Bytecode is JVM instruction code stored in `.class` files.

Native code is machine code executed directly by the processor.

Conceptually:

```text
Java
 ↓
Bytecode
 ↓
JVM
 ↓
JIT
 ↓
Native code
```

---

# 119. Interview Question — Where Does vtable Live?

There is no universal JVM-specification answer.

A JVM implementation may store dispatch-related metadata in structures associated with class metadata.

The exact memory layout depends on the JVM implementation.

Do not claim a universal Java/JVM memory layout unless discussing a specific JVM implementation.

---

# 120. Interview Question — Does Every Method Call Have Dynamic Dispatch?

No.

Examples:

```text
static method
    ↓
invokestatic

constructor
    ↓
invokespecial

private method
    ↓
special invocation semantics

normal virtual instance method
    ↓
invokevirtual

interface method
    ↓
invokeinterface

dynamic call site
    ↓
invokedynamic
```

---

# 121. Advanced Mental Model

At the highest level:

```text
                     Java Polymorphism
                            │
             ┌──────────────┴──────────────┐
             │                             │
       Source Level                   JVM Level
             │                             │
      Overloading                    Bytecode
      Overriding                         │
      Interfaces                         ▼
      Generics                     Invocation
             │                       Instructions
             │                             │
             │               ┌─────────────┼─────────────┐
             │               │             │             │
             │               ▼             ▼             ▼
             │        invokevirtual   invokeinterface invokespecial
             │               │             │             │
             │               └─────────────┼─────────────┘
             │                             │
             │                             ▼
             │                     Runtime Dispatch
             │                             │
             │                             ▼
             │                    JVM Implementation
             │                             │
             │               ┌─────────────┼─────────────┐
             │               │             │             │
             │               ▼             ▼             ▼
             │             vtable        itable       caches
             │
             ▼
        Generic Types
             │
             ▼
       Type Erasure
             │
             ▼
       Bridge Methods
             │
             └──────────────────────┐
                                    ▼
                               JIT Compiler
                                    │
                         ┌──────────┼──────────┐
                         ▼          ▼          ▼
                       CHA   Devirtualization Inlining
                                    │
                                    ▼
                              Native Code
```

---

# 122. Part 4 Cheat Sheet

```text
JVM Method Invocation
│
├── invokevirtual
│   └── Virtual instance method
│
├── invokeinterface
│   └── Interface method
│
├── invokespecial
│   ├── Constructor
│   ├── Private/special invocation
│   └── super calls
│
├── invokestatic
│   └── Static method
│
└── invokedynamic
    └── Dynamically linked call sites


Runtime Dispatch
│
├── Runtime receiver type
├── Method selection
├── Override
└── Actual implementation


Possible JVM Implementation Techniques
│
├── vtable
├── itable
├── Inline Cache
└── Other dispatch structures


JIT Optimizations
│
├── Profiling
├── CHA
├── Devirtualization
├── Inlining
├── Speculative Optimization
└── Deoptimization


Call Site Shapes
│
├── Monomorphic
│   └── One receiver type
│
├── Bimorphic
│   └── Two receiver types
│
└── Megamorphic
    └── Many receiver types
```

---

# 123. Final Takeaways

The most important JVM-level insight is:

> **The Java language defines polymorphic behavior, while the JVM implements that behavior using bytecode invocation semantics and JVM-specific runtime mechanisms.**

For:

```java
Animal animal = new Dog();

animal.sound();
```

think:

```text
1. Compiler checks Animal API
             ↓
2. Bytecode represents virtual invocation
             ↓
3. JVM resolves required symbolic references
             ↓
4. Runtime receiver is Dog
             ↓
5. Dynamic dispatch selects Dog.sound()
             ↓
6. JVM may profile the call site
             ↓
7. JIT may devirtualize it
             ↓
8. JIT may inline it
             ↓
9. Native code executes
```

Do not oversimplify this into:

```text
Animal reference
      ↓
vtable
      ↓
Dog method
```

That is useful as a conceptual model, but real JVM implementations can use more sophisticated mechanisms.

The most important interview distinction is:

```text
JVM specification
       ≠
specific JVM implementation
```

The specification defines the required semantics.

The implementation decides how to make those semantics efficient.

That distinction becomes particularly important when discussing:

* vtables
* itables
* inline caches
* JIT compilation
* devirtualization
* method inlining
* object layout
* class metadata

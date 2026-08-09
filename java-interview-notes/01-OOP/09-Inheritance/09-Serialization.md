# Part 12 - Serialization

Serialization is one of the most important topics related to inheritance because it changes the normal object creation process.

Normally, object creation follows:

```
new Object()

↓

Constructor

↓

Initialized Object
```

During deserialization, however, the JVM creates objects **without invoking most constructors**.

Understanding this behavior is frequently tested in senior Java interviews and is fundamental to frameworks like RMI, HTTP session replication, distributed caching, messaging systems, and persistence frameworks.

---

# 81. Constructor During Serialization

## 81.1 What is Serialization?

Serialization is the process of converting an object's state into a sequence of bytes.

```
Object

↓

Byte Stream

↓

File / Network / Database / Cache
```

Deserialization performs the reverse operation.

```
Byte Stream

↓

Object
```

---

## 81.2 Serializable Interface

A class becomes serializable by implementing

```java
java.io.Serializable
```

Example

```java
import java.io.Serializable;

class Employee implements Serializable {

    private int id;
    private String name;

    Employee(int id, String name) {
        this.id = id;
        this.name = name;
    }
}
```

`Serializable` is a **marker interface**.

It contains **no methods**.

---

# 81.3 Normal Object Creation

Normally

```java
Employee employee =
        new Employee(1, "John");
```

Execution

```
Memory Allocation

↓

Constructor

↓

Field Initialization

↓

Reference Returned
```

---

# 81.4 Object Creation During Deserialization

Suppose

```java
Employee employee = deserialize();
```

Execution

```
Memory Allocation

↓

Constructor ?

↓

Restore Fields

↓

Return Object
```

Question

Does constructor execute?

Answer

```
NO
```

for serializable classes.

---

# 81.5 Demonstration

```java
class Employee implements Serializable {

    Employee() {

        System.out.println("Constructor");

    }
}
```

Serialization

```java
Employee employee =
        new Employee();
```

Output

```
Constructor
```

Deserialization

```java
Employee employee =
deserialize();
```

Output

```
(no constructor)
```

Constructor is skipped.

---

# 81.6 Why?

Because serialized data already contains the object's state.

Running the constructor again could

- overwrite restored values
- perform duplicate initialization
- produce inconsistent objects

Instead, the JVM restores the saved field values directly.

---

# 81.7 JVM View

Normal object creation

```
new

↓

<init>()

↓

Initialized Object
```

Deserialization

```
Byte Stream

↓

Allocate Memory

↓

Restore Fields

↓

Return Object
```

Notice

```
<init>()
```

is not called for the serializable class.

---

# 81.8 Example

```java
class Employee implements Serializable {

    int id = 10;

    Employee() {

        id = 100;

    }
}
```

Suppose object serialized with

```
id = 500
```

After deserialization

```
id = 500
```

NOT

```
100
```

because constructor never executed.

---

# 81.9 Transient Fields

Fields marked

```java
transient
```

are not serialized.

Example

```java
class Employee implements Serializable {

    int id;

    transient String password;
}
```

After deserialization

```
password == null
```

Constructor does not restore it.

---

# 81.10 Static Fields

Static variables belong to the class.

They are **never serialized**.

```java
class Employee implements Serializable {

    static int count = 100;
}
```

After deserialization

```
count
```

comes from the current JVM,

not from serialized data.

---

# 81.11 Final Fields

Final fields are serialized normally.

Example

```java
final int id = 10;
```

The value is restored from the serialized stream.

---

# 81.12 serialVersionUID

Every serializable class has a version identifier.

```java
private static final long serialVersionUID = 1L;
```

Purpose

Detect incompatible class changes.

Without matching version

```
InvalidClassException
```

may occur.

---

# 81.13 Serialization Flow

```
Object

↓

ObjectOutputStream

↓

Byte Stream

↓

ObjectInputStream

↓

Restored Object
```

---

# 82. Inheritance During Serialization

Inheritance introduces additional rules.

---

# 82.1 Serializable Parent

```java
class Animal implements Serializable {

    int age = 5;
}

class Dog extends Animal {

    int legs = 4;
}
```

Serialize

```java
Dog dog = new Dog();
```

Both

```
age

and

legs
```

are serialized.

---

# 82.2 Parent Not Serializable

```java
class Animal {

    Animal() {

        System.out.println("Animal Constructor");

    }

    int age = 5;
}
```

```java
class Dog extends Animal
        implements Serializable {

    int legs = 4;
}
```

Serialization works.

Deserialization

```
Animal Constructor
```

executes.

---

## Why?

Parent state was **not serialized**.

Therefore JVM must recreate it using the parent constructor.

---

# 82.3 Constructor Execution Rule

Case 1

Parent Serializable

```
Parent Constructor

NO
```

Child Serializable

```
Child Constructor

NO
```

---

Case 2

Parent NOT Serializable

```
Parent Constructor

YES
```

Child Serializable

```
Child Constructor

NO
```

This is a very common interview question.

---

# 82.4 Example

```java
class Animal {

    Animal() {

        System.out.println("Animal");

    }
}
```

```java
class Dog extends Animal
        implements Serializable {

    Dog() {

        System.out.println("Dog");

    }
}
```

Normal creation

```
Animal

Dog
```

Deserialization

```
Animal
```

Only parent constructor executes.

---

# 82.5 Why Child Constructor Doesn't Execute

Child state is restored from serialized bytes.

Executing constructor again would overwrite restored values.

---

# 82.6 Non-Serializable Parent Fields

```java
class Parent {

    int x = 10;
}
```

```java
class Child extends Parent
        implements Serializable {

    int y = 20;
}
```

Suppose

```
x = 50

y = 100
```

serialized.

Deserialization

```
Parent Constructor

↓

x initialized normally

↓

y restored from stream
```

Parent fields are **not restored from serialization** because the parent is not serializable.

---

# 82.7 Multiple Levels

```
Object

↓

A

↓

B

↓

C
```

Suppose

```
A
```

Not Serializable

```
B
```

Serializable

```
C
```

Serializable

Deserialization

```
A Constructor

↓

Restore B

↓

Restore C
```

---

# 82.8 Serializable Hierarchy

```
Object

↓

Person (Serializable)

↓

Employee (Serializable)

↓

Developer (Serializable)
```

No constructors execute.

Entire object state restored.

---

# 82.9 JVM Flow

Serializable hierarchy

```
Allocate Memory

↓

Restore Fields

↓

Done
```

Non-Serializable parent

```
Allocate Memory

↓

Parent Constructor

↓

Restore Serializable Fields

↓

Done
```

---

# 83. Externalizable

`Externalizable` provides complete control over serialization.

Unlike `Serializable`, where the JVM automatically serializes fields, `Externalizable` requires the programmer to explicitly write and read object state.

---

# 83.1 Externalizable Interface

```java
public interface Externalizable
        extends Serializable
```

Methods

```java
writeExternal()

readExternal()
```

must be implemented.

---

# 83.2 Example

```java
class Employee
        implements Externalizable {

    private int id;
    private String name;

    public Employee() {

    }

    @Override
    public void writeExternal(
            ObjectOutput out)
            throws IOException {

        out.writeInt(id);

        out.writeUTF(name);

    }

    @Override
    public void readExternal(
            ObjectInput in)
            throws IOException {

        id = in.readInt();

        name = in.readUTF();

    }
}
```

---

# 83.3 Why Public No-Arg Constructor?

During deserialization

JVM creates object using

```
public no-arg constructor
```

Unlike Serializable.

---

# 83.4 Constructor Execution

Serializable

```
Constructor

NO
```

Externalizable

```
Constructor

YES
```

Very important interview point.

---

# 83.5 Serialization Flow

```
writeExternal()

↓

Byte Stream

↓

readExternal()

↓

Object
```

Programmer controls everything.

---

# 83.6 Advantages

- Complete control
- Better performance
- Smaller serialized data
- Version flexibility
- Skip unnecessary fields

---

# 83.7 Disadvantages

- More code
- Manual maintenance
- Easy to introduce bugs
- Programmer responsible for compatibility

---

# 83.8 Example

```java
@Override
public void writeExternal(
ObjectOutput out)
throws IOException {

    out.writeInt(id);

}
```

Only

```
id
```

serialized.

Everything else ignored.

---

# 83.9 Serializable vs Externalizable

| Feature | Serializable | Externalizable |
|----------|--------------|----------------|
| Interface Type | Marker | Extends Serializable |
| Automatic Serialization | ✔ | ❌ |
| Constructor During Deserialization | ❌ | ✔ Public No-Arg Constructor |
| Programmer Control | Low | Complete |
| writeObject/readObject | Optional | Not Used |
| writeExternal/readExternal | ❌ | ✔ Required |
| Performance | Good | Potentially Better |
| Ease of Use | Easy | Complex |

---

# 83.10 JVM Comparison

Serializable

```
Allocate Memory

↓

Restore Fields

↓

Done
```

Externalizable

```
Allocate Memory

↓

Public No-Arg Constructor

↓

readExternal()

↓

Done
```

---

# Serializable Hierarchy Summary

```
Parent Serializable

↓

Child Serializable

↓

No Constructors
```

---

```
Parent NOT Serializable

↓

Child Serializable

↓

Parent Constructor Only
```

---

```
Externalizable

↓

Public Constructor

↓

readExternal()
```

---

# Reflection vs Serialization

Reflection

```
Uses Constructors
```

Serialization

```
Skips Constructors
```

Externalizable

```
Uses Public Constructor
```

---

# Common Mistakes

### Mistake 1

Thinking constructors execute during deserialization.

Wrong.

---

### Mistake 2

Forgetting

```java
serialVersionUID
```

May cause

```
InvalidClassException
```

---

### Mistake 3

Assuming static fields are serialized.

They are not.

---

### Mistake 4

Assuming transient fields are restored.

They are not.

---

### Mistake 5

Forgetting public no-arg constructor in Externalizable.

Results in deserialization failure.

---

# Best Practices

✔ Always define an explicit `serialVersionUID` for serializable classes.

✔ Mark sensitive information (passwords, secrets, tokens) as `transient` unless you have a secure serialization strategy.

✔ Prefer `Serializable` for simple object persistence and `Externalizable` only when you need complete control over the serialized form.

✔ Ensure non-serializable parent classes provide an accessible no-argument constructor.

✔ Avoid serializing large object graphs unless necessary; it can impact performance and version compatibility.

✔ Be cautious when deserializing data from untrusted sources, as it can introduce serious security vulnerabilities.

✔ Consider modern alternatives (JSON, Protocol Buffers, Avro, etc.) for distributed systems and public APIs instead of Java native serialization.

---

# Interview Questions

## Basic

- What is serialization?
- What is deserialization?
- What is `Serializable`?
- What is `Externalizable`?
- What is `serialVersionUID`?

---

## Intermediate

- Does a constructor execute during deserialization?
- What happens to transient fields?
- Are static fields serialized?
- What if the parent class is not serializable?
- Why does `Externalizable` require a public no-argument constructor?

---

## Advanced

- Explain object creation during deserialization.
- Difference between `Serializable` and `Externalizable`.
- How does JVM restore object state without invoking constructors?
- What happens in a mixed serializable/non-serializable inheritance hierarchy?
- How does `ObjectInputStream` reconstruct an object?
- What are the security risks of Java serialization?
- When would you choose a custom serialization format over Java native serialization?

---

# Key Takeaways

- **Serialization** converts an object's state into a byte stream; **deserialization** reconstructs the object from that stream.
- For classes implementing **`Serializable`**, constructors of serializable classes are **not executed** during deserialization.
- If a superclass is **not serializable**, its no-argument constructor **does execute** during deserialization to initialize the non-serializable portion of the object.
- `transient` fields are **not serialized**, and `static` fields are never part of the serialized object state.
- `serialVersionUID` is used to verify version compatibility between serialized data and the current class definition.
- **`Externalizable`** gives complete control over serialization through `writeExternal()` and `readExternal()`, but requires a **public no-argument constructor**.
- Java native serialization is convenient for Java-to-Java object persistence but is often avoided in distributed systems in favor of portable formats such as JSON or Protocol Buffers.
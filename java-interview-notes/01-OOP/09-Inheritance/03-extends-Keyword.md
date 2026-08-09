# Part 3 - `extends` Keyword

The `extends` keyword is used to establish an inheritance relationship between two classes.

When one class extends another class, it automatically inherits all **accessible** members of the parent class.

> **A child class inherits behavior, not the identity of the parent.**

---

# 16. Syntax

## Basic Syntax

```java
class Parent {

}
```

```java
class Child extends Parent {

}
```

Here,

- `Parent` → Superclass
- `Child` → Subclass

---

## Example

```java
class Animal {

    void eat() {
        System.out.println("Animal is eating");
    }
}

class Dog extends Animal {

    void bark() {
        System.out.println("Dog is barking");
    }
}
```

Usage

```java
public class Main {

    public static void main(String[] args) {

        Dog dog = new Dog();

        dog.eat();
        dog.bark();
    }
}
```

Output

```
Animal is eating
Dog is barking
```

---

## Inheritance Hierarchy

```
Object
   │
   ▼
Animal
   │
   ▼
Dog
```

Every class in Java ultimately extends **Object**.

Even if you don't explicitly write it,

```java
class Animal {

}
```

the compiler treats it as

```java
class Animal extends Object {

}
```

---

# 17. Rules of `extends`

Java defines several important rules for inheritance.

---

## Rule 1 — A Class Can Extend Only One Class

✔ Valid

```java
class Animal {

}

class Dog extends Animal {

}
```

❌ Invalid

```java
class Dog extends Animal, Pet {

}
```

Compilation Error

```
Multiple inheritance is not supported.
```

---

## Rule 2 — Every Class Has Only One Direct Parent

```
Object
   │
   ▼
Animal
   │
   ▼
Dog
```

Although a class has many ancestors, it has only **one direct superclass**.

---

## Rule 3 — Parent Class Must Be Accessible

```java
package a;

class Animal {

}
```

```java
package b;

class Dog extends Animal {

}
```

Compilation Error

Package-private classes cannot be inherited outside their package.

---

## Rule 4 — Cannot Extend Final Class

```java
final class Animal {

}
```

```java
class Dog extends Animal {

}
```

Compilation Error

```
Cannot inherit from final class.
```

---

## Rule 5 — Constructors Are Not Inherited

```java
class Animal {

    Animal() {

    }
}

class Dog extends Animal {

}
```

`Dog` does **not** inherit `Animal()`.

Instead,

```
Dog()

↓

calls

↓

Animal()
```

---

## Rule 6 — Circular Inheritance Is Not Allowed

```java
class A extends B {

}

class B extends A {

}
```

Compilation Error

---

## Rule 7 — Object Is the Root of All Classes

```
Object

↓

Parent

↓

Child
```

Every Java class inherits methods like

```
toString()

equals()

hashCode()

wait()

notify()
```

---

# 18. Constructor Inheritance

## Constructors Are Not Inherited

This is one of the most common interview questions.

Example

```java
class Animal {

    Animal() {
        System.out.println("Animal Constructor");
    }
}

class Dog extends Animal {

}
```

`Dog` does **not** inherit

```java
Animal()
```

Instead,

when

```java
new Dog();
```

executes

JVM performs

```
Dog()

↓

super()

↓

Animal()
```

---

## Why Aren't Constructors Inherited?

A constructor is responsible for initializing **its own class**.

If constructors were inherited,

```java
Dog d = new Dog();
```

would attempt to initialize an `Animal` object directly, which is incorrect.

Constructors initialize the object **from parent to child**, but they are **never inherited**.

---

## Constructor Call Order

```
Object()

↓

Animal()

↓

Dog()
```

Always executes from top to bottom.

---

## Example

```java
class Animal {

    Animal() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    Dog() {
        System.out.println("Dog");
    }
}

class Puppy extends Dog {

    Puppy() {
        System.out.println("Puppy");
    }
}
```

Output

```
Animal
Dog
Puppy
```

---

# 19. Member Inheritance

A child class inherits all **accessible members** of its parent.

Members include

- Fields
- Methods
- Nested classes
- Interfaces

---

## Example

```java
class Animal {

    int age = 5;

    void eat() {
        System.out.println("Eating");
    }
}

class Dog extends Animal {

}
```

Usage

```java
Dog dog = new Dog();

System.out.println(dog.age);

dog.eat();
```

Output

```
5
Eating
```

---

## JVM Memory Layout

```
Dog Object

+-------------------------+
Object Fields
Animal Fields
Dog Fields
+-------------------------+
```

Only **one object** exists.

---

# 20. Static Members

Static members belong to the **class**, not the object.

They are inherited but **not overridden**.

---

## Example

```java
class Animal {

    static void print() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

}
```

Usage

```java
Dog.print();
```

Output

```
Animal
```

---

## Static Variable

```java
class Animal {

    static int count = 100;
}

class Dog extends Animal {

}
```

Usage

```java
System.out.println(Dog.count);
```

Output

```
100
```

---

## Static Method Hiding

```java
class Animal {

    static void print() {
        System.out.println("Animal");
    }
}

class Dog extends Animal {

    static void print() {
        System.out.println("Dog");
    }
}
```

```java
Animal animal = new Dog();

animal.print();
```

Output

```
Animal
```

Static methods are **hidden**, not overridden.

---

# 21. Final Members

The `final` keyword behaves differently for variables, methods, and classes.

---

## Final Variables

Inherited

```java
class Animal {

    final int LEGS = 4;
}

class Dog extends Animal {

}
```

Accessible

```java
Dog dog = new Dog();

System.out.println(dog.LEGS);
```

Cannot modify

```java
dog.LEGS = 5;
```

Compilation Error

---

## Final Methods

Inherited

Cannot override.

```java
class Animal {

    final void eat() {

    }
}
```

```java
class Dog extends Animal {

    @Override
    void eat() {

    }
}
```

Compilation Error

---

## Final Classes

Cannot be inherited.

```java
final class Animal {

}
```

---

# 22. Private Members

Private members belong only to their own class.

They are **not accessible** in subclasses.

---

## Example

```java
class Animal {

    private int age = 5;

    private void sleep() {

    }
}

class Dog extends Animal {

}
```

```java
Dog dog = new Dog();

dog.age;
```

Compilation Error

---

## Important Interview Point

Private members **exist** inside the object because the parent part of the object is present.

However,

they are **not visible** to the child class.

---

## Access Through Public Method

```java
class Animal {

    private int age = 5;

    public int getAge() {
        return age;
    }
}
```

```java
class Dog extends Animal {

}
```

Usage

```java
Dog dog = new Dog();

System.out.println(dog.getAge());
```

Output

```
5
```

---

# 23. Protected Members

Protected members are accessible

- Within the same package
- In subclasses (even across packages)

---

## Example

```java
class Animal {

    protected int age = 5;
}

class Dog extends Animal {

    void print() {
        System.out.println(age);
    }
}
```

Output

```
5
```

---

## Real World Usage

Frameworks often expose extension points using `protected`.

Example

```java
protected void beforeSave() {

}
```

Child classes override this behavior.

---

# 24. Package-Private Members

Default access modifier.

No keyword.

```java
class Animal {

    int age = 5;
}
```

Accessible only

```
Inside Same Package
```

---

## Example

Package A

```java
class Animal {

    int age = 5;
}
```

Package A

```java
class Dog extends Animal {

    void print() {

        System.out.println(age);

    }
}
```

Works.

Package B

```java
class Dog extends Animal {

}
```

Compilation Error

---

# 25. Public Members

Public members are inherited everywhere.

---

## Example

```java
class Animal {

    public void eat() {
        System.out.println("Eating");
    }
}

class Dog extends Animal {

}
```

Usage

```java
Dog dog = new Dog();

dog.eat();
```

Output

```
Eating
```

---

# Access Modifier Summary

| Modifier | Inherited | Accessible in Child | Outside Package |
|-----------|-----------|---------------------|-----------------|
| private | ❌ No (not accessible) | ❌ No | ❌ No |
| package-private | ✅ Yes (same package) | ✅ Same Package | ❌ No |
| protected | ✅ Yes | ✅ Yes | ✅ Yes (through inheritance) |
| public | ✅ Yes | ✅ Yes | ✅ Yes |

> **Note:** Private members are part of the parent object but cannot be accessed directly by subclasses.

---

# What Actually Gets Inherited?

| Member | Inherited | Can Child Access Directly? |
|---------|-----------|----------------------------|
| Public Fields | ✅ | ✅ |
| Protected Fields | ✅ | ✅ |
| Package-private Fields | ✅ (same package only) | ✅ |
| Private Fields | Present in object but inaccessible | ❌ |
| Public Methods | ✅ | ✅ |
| Protected Methods | ✅ | ✅ |
| Package-private Methods | ✅ (same package only) | ✅ |
| Private Methods | Not accessible | ❌ |
| Constructors | ❌ | ❌ |
| Static Methods | ✅ (hidden, not overridden) | ✅ |
| Static Variables | ✅ | ✅ |
| Final Methods | ✅ | ✅ (cannot override) |
| Final Variables | ✅ | ✅ (cannot modify) |

---

# JVM Perspective

When a child class extends a parent:

1. JVM loads the parent class first.
2. JVM verifies inheritance rules.
3. Parent metadata is linked.
4. Child metadata is created.
5. Parent fields become part of the child object's layout.
6. Method lookup follows the inheritance chain.
7. During object creation, parent constructors execute before child constructors.

---

# Common Interview Questions

## Basic

- What does the `extends` keyword do?
- Can a class extend multiple classes?
- Are constructors inherited?
- Can private members be inherited?
- Are static methods inherited?

---

## Intermediate

- Difference between inherited and accessible members.
- Why are constructors not inherited?
- Can final methods be overridden?
- What is static method hiding?

---

## Advanced

- How does JVM lay out inherited fields in memory?
- How are inherited methods resolved at runtime?
- Why are private methods not polymorphic?
- How does the JVM verify inheritance during class loading?
- Explain the difference between inheritance, accessibility, and visibility.

---

# Best Practices

✔ Use inheritance only for a true **IS-A** relationship.

✔ Keep parent classes focused and cohesive.

✔ Avoid exposing internal state with `protected` fields.

✔ Prefer `private` fields with controlled access through methods.

✔ Use `final` to prevent unsafe inheritance where appropriate.

✔ Remember that **constructors initialize the inheritance chain but are never inherited**.

✔ Be cautious with static members—remember they belong to the class, not the object.

---

# Key Takeaways

- `extends` establishes a parent–child relationship between classes.
- A class can extend **only one** direct superclass.
- Constructors are **not inherited**; they are invoked during object creation.
- Public and protected members are inherited and accessible according to Java's access rules.
- Private members remain part of the parent object but are **not directly accessible** in subclasses.
- Static members are inherited but **participate in method hiding**, not overriding.
- Final methods can be inherited but **cannot be overridden**.
- Every Java class ultimately extends `java.lang.Object`.
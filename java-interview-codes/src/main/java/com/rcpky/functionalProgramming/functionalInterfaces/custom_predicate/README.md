# Custom Predicate

## Problem

Create a custom functional interface that represents:

User -> boolean

## Concepts

- Functional Interface
- Lambda Expression
- Predicate
- Method Reference
- Higher-Order Function
- Function Composition
- Stream filter

## Key Learning

A functional interface allows behavior to be represented as a value
and passed as an argument.

> Why would you use UserPredicate instead of simply writing isAdult(User)?

UserPredicate allows the behavior to be passed as data. Instead of hardcoding a particular condition inside filterUsers, the caller can provide different validation or filtering strategies. This makes the method reusable and follows the higher-order-function approach.


## Important Observation

UserPredicate is conceptually equivalent to:

> Predicate<User>
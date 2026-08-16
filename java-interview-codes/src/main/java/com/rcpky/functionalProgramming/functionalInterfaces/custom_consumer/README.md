# 08 — Custom Consumer

## Problem

Create a Consumer that accepts a User and performs an action.

## Concepts

- Functional Interface
- Consumer<T>
- Lambda
- Consumer.andThen()
- Side Effects
- Functional Composition

## Functional Shape

Consumer<T>

T -> void

## Implementation

...

## Execution Flow

User
↓
printUser
↓
logUser

## Key Learning

Consumer represents an operation that accepts a value
and performs an action without returning a result.

## Interview Questions

1. What is Consumer<T>?
2. Difference between Consumer and Function?
3. What does andThen() do?
4. Are Consumers pure functions?
5. What happens if the first Consumer throws an exception?
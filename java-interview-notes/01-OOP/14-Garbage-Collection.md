# Chapter 6 – Garbage Collection Internals

> "Garbage Collection (GC) is the JVM's automatic memory management mechanism. It identifies objects that are no longer reachable, reclaims their memory, and helps prevent memory leaks. Understanding how GC works is essential for writing high-performance Java applications and succeeding in JVM-focused interviews."

---

# Learning Objectives

After completing this chapter, you should be able to answer:

- What is Garbage Collection?
- Why do we need Garbage Collection?
- How does the JVM determine whether an object is garbage?
- What is Reachability Analysis?
- What are GC Roots?
- What makes an object eligible for GC?
- What are Strong, Soft, Weak, and Phantom References?
- What is the Generational Garbage Collection model?
- What are Young GC and Full GC?
- What are Minor GC, Major GC, and Mixed GC?
- How do G1, ZGC, Shenandoah, Parallel GC, and Serial GC work?
- What are Stop-The-World pauses?
- What are Write Barriers and Remembered Sets?
- What are SATB and Card Tables?
- What are Memory Leaks in Java?
- How can GC be monitored and tuned?
- Which GC interview questions are frequently asked?

---

# 6.1 Why Garbage Collection Exists

## Definition

## Manual Memory Management vs Automatic Memory Management

## Problems Without GC

## Benefits of GC

## Real-World Analogy

---

# 6.2 Object Lifecycle

## Creation

## Reachability

## Eligible for GC

## Reclamation

## Memory Reuse

Memory Diagram

---

# 6.3 Garbage Collection Eligibility

## Unreachable Objects

## Null References

## Reassigning References

## Anonymous Objects

## Island of Isolation

## Circular References

## Finalization

ASCII Memory Diagrams

---

# 6.4 Reachability Analysis

## What is Reachability?

## Graph Traversal

## Live Objects

## Dead Objects

## Reachability Algorithm

Diagram

```text
GC Root

↓

Object A

↓

Object B

↓

Object C
```

---

# 6.5 GC Roots

Stack References

Static Variables

JNI References

Active Threads

System Classes

Class Loaders

Diagram

---

# 6.6 Types of References

## Strong Reference

## Soft Reference

## Weak Reference

## Phantom Reference

Comparison Table

Memory Diagrams

Real-world Use Cases

---

# 6.7 Heap Layout

Young Generation

Old Generation

Metaspace

Diagram

---

# 6.8 Young Generation

Eden

Survivor Space

Promotion

Object Aging

Minor GC

Diagram

---

# 6.9 Old Generation

Promotion

Long-lived Objects

Major GC

Full GC

Diagram

---

# 6.10 Garbage Collection Process

Allocation

↓

Eden

↓

Minor GC

↓

Survivor

↓

Old Generation

↓

Major GC

↓

Memory Reclaimed

Step-by-step Explanation

---

# 6.11 Minor GC

Definition

Trigger

Algorithm

Pause Time

Performance

Example

---

# 6.12 Major GC

Definition

Trigger

When It Happens

Performance

Example

---

# 6.13 Full GC

Definition

Difference from Major GC

When It Happens

Performance Impact

Avoiding Full GC

---

# 6.14 Stop-The-World

Definition

Why It Happens

Pause Times

Reducing STW

Real-world Examples

---

# 6.15 Garbage Collectors

## Serial GC

Architecture

Advantages

Disadvantages

Use Cases

---

## Parallel GC

Architecture

Advantages

Disadvantages

---

## CMS (Historical)

Architecture

Advantages

Problems

Why Deprecated

---

## G1 GC

Heap Regions

Concurrent Marking

Mixed GC

Humongous Objects

Remembered Sets

SATB

Advantages

Interview Questions

---

## ZGC

Colored Pointers

Load Barriers

Concurrent Relocation

Advantages

Low Latency

---

## Shenandoah

Concurrent Evacuation

Brooks Pointer

Advantages

Comparison with ZGC

---

# 6.16 GC Algorithms

Mark

Sweep

Compact

Copying

Generational Collection

Comparison Table

---

# 6.17 Write Barrier

Definition

How It Works

Why Needed

---

# 6.18 Remembered Sets

Definition

Cross-region References

G1 GC

Diagram

---

# 6.19 Card Table

Definition

Dirty Cards

Remembered Set Update

Diagram

---

# 6.20 SATB (Snapshot At The Beginning)

Definition

Concurrent Marking

G1 GC

Diagram

---

# 6.21 Memory Leaks in Java

Definition

Common Causes

Static Collections

Listeners

ThreadLocal

Caches

Inner Classes

Examples

How to Prevent

---

# 6.22 OutOfMemoryError

Heap Space

GC Overhead Limit

Metaspace

Direct Buffer Memory

Examples

---

# 6.23 GC Logging

Java 8

Java 11+

Useful JVM Options

Reading GC Logs

---

# 6.24 Monitoring GC

VisualVM

JConsole

Java Mission Control

JFR

jstat

jcmd

jmap

MAT

---

# 6.25 JVM Tuning

-Xms

-Xmx

NewRatio

SurvivorRatio

MaxTenuringThreshold

G1 Options

ZGC Options

---

# 6.26 Production Best Practices

Object Reuse

Avoid Excessive Allocation

Pooling

Immutable Objects

Escape Analysis

Caching

---

# 6.27 Common Interview Questions

Basic

Intermediate

Advanced

Scenario Based

Tricky Questions

Expected Answers

---

# 6.28 Common Mistakes

Thinking GC deletes objects immediately

Calling System.gc()

Memory Leak misconceptions

Finalize misconceptions

---

# 6.29 SDE-2 Discussion

Allocation Rate

GC Pressure

Latency

Throughput

Heap Sizing

GC Selection

---

# 6.30 SDE-3 Discussion

Low Latency Systems

GC Tuning

Production Incidents

Memory Profiling

Heap Dumps

Leak Detection

Large Heap Design

---

# 6.31 Quick Revision

One-page Summary

ASCII Diagrams

Important JVM Flags

Collector Comparison Table

Interview Cheat Sheet

---

# Summary

Bullet Points

Key Takeaways

Important Interview Notes

Related Chapters
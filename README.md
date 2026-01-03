# Predicta

**Predicta** is a lightweight, concurrency-aware **access-level caching engine for Java**.

It focuses on **correctness under load**, solving problems that traditional caches and ORM-level solutions consistently ignore.

Predicta is not Redis, not a framework replacement, and not magic.
It operates at the exact point where data is accessed and loaded.

---

## Why Predicta exists

In real-world systems:

* The same expensive query is executed many times in parallel
* Cache hits do not prevent duplicate in-flight executions
* Invalidation logic is coarse, implicit, or incorrect
* JPA / Hibernate caches are opaque and hard to reason about

Predicta was designed to solve these problems explicitly, with a small and predictable core.

---

## Core Concepts

### AccessKey

An `AccessKey` represents **what is being accessed**, not how.

```java
public sealed interface AccessKey permits EntityKey, QueryKey {
    Class<?> entityType();
}
```

Properties:

* Immutable
* Strongly hashed
* Shared identity across cache, concurrency control, and invalidation

---

### LoadPlan

A `LoadPlan` defines **how data is loaded** and **what it depends on**.

```java
public interface LoadPlan<T> {

    T load();

    default Set<Class<?>> dependsOn() {
        return Set.of();
    }
}
```

Dependencies allow Predicta to:

* Invalidate derived or aggregated data correctly
* Track relationships between entities and queries
* Avoid name-based or heuristic invalidation

---

### PredictaPolicy

Policies define caching behavior **per access**.

```java
public record PredictaPolicy(
        long ttlMillis,
        boolean singleFlight
) {

    public static PredictaPolicy safe() {
        return new PredictaPolicy(5_000, true);
    }

    public static PredictaPolicy aggressive() {
        return new PredictaPolicy(30_000, false);
    }

    public static PredictaPolicy disabled() {
        return new PredictaPolicy(0, false);
    }

    public boolean isCacheEnabled() {
        return ttlMillis > 0;
    }
}
```

TTL is applied at the access level, not globally per entity or region.

---

## Single Flight Execution

Single Flight guarantees that **for a given AccessKey, only one load is executed at a time**.

All concurrent callers:

* wait for the same computation
* receive the same result
* avoid duplicated work

This is critical under load and traffic spikes.

### Conceptual flow

```
Thread A ──┐
Thread B ──┼──> same AccessKey ──> single load() execution
Thread C ──┘
```

### Single Flight Coordinator (essential code)

```java
final class AccessCoordinator {

    private final ConcurrentHashMap<AccessKey, CompletableFuture<Object>> inFlight =
            new ConcurrentHashMap<>();

    <T> T access(AccessKey key, PredictaPolicy policy, Supplier<T> loader) {
        if (!policy.singleFlight()) {
            return loader.get();
        }

        CompletableFuture<Object> future = inFlight.computeIfAbsent(
                key,
                k -> CompletableFuture.supplyAsync(() -> {
                    try {
                        return loader.get();
                    } finally {
                        inFlight.remove(k);
                    }
                })
        );

        return (T) future.join();
    }
}
```

This ensures:

* no locks
* no synchronized blocks
* no duplicated database hits

---

## Engine Access Flow

```java
final class EngineRuntime {

    private final AccessCoordinator coordinator;

    <T> T access(AccessKey key, LoadPlan<T> plan, PredictaPolicy policy) {
        return coordinator.access(key, policy, plan::load);
    }
}
```

Predicta composes cache lookup, single-flight coordination, load execution and dependency registration without leaking complexity to user code.

---

## Invalidation

### Invalidate by entity type

```java
engine.invalidateAll(Invoice.class);
```

This removes:

* direct entity cache entries
* dependent queries
* cached projections

No manual key management is required.

---

## Engine Structure

```text
predicta-core
 ├── api
 │    ├── PredictaEngine
 │    ├── LoadPlan
 │    └── PredictaPolicy
 │
 ├── key
 │    ├── AccessKey
 │    ├── EntityKey
 │    └── QueryKey
 │
 ├── engine
 │    ├── coordinator     // single flight
 │    ├── store           // cache storage
 │    └── invalidation    // dependency tracking
```

The core engine is framework-agnostic, thread-safe, fully testable, and free of reflection or bytecode manipulation.

---

## Spring Integration

Predicta integrates with Spring using AOP, without polluting the core.

```java
@PredictaCached(
    ttlMillis = 15_000,
    singleFlight = true,
    dependsOn = { User.class }
)
public User getUser(Long id) {
    return repository.findById(id);
}
```

Predicta handles cache lookup, single-flight coordination, TTL expiration and dependency registration.

---

## Comparison

| Feature                 | Spring Cache | Hibernate L2 | Predicta |
| ----------------------- | ------------ | ------------ | -------- |
| Single flight           | No           | No           | Yes      |
| Dependency invalidation | No           | No           | Yes      |
| Per-access TTL          | No           | No           | Yes      |
| Query identity          | Limited      | Limited      | Strong   |
| Framework-agnostic core | No           | No           | Yes      |

---

## Project Status

**Version:** `0.1.0-alpha`

### Implemented

* Core engine
* TTL-based caching
* Single-flight coordinator
* Dependency-aware invalidation
* Spring AOP integration

### Planned

* Metrics (hit, miss, flight)
* Distributed backends
* Async / reactive support
* Event-driven invalidation
* Cache warmup strategies

---

## Vision

Predicta aims to become a reliable replacement for query-level caching, a concurrency-safe access engine, and a foundation for predictable cache behavior in large systems.

Less guessing. More guarantees.

---

## Design Principles

* Explicit over implicit
* Correctness over convenience
* Concurrency as a first-class concern
* Small, understandable core

---

## Disclaimer

Predicta is in alpha.

APIs may change and production usage is not recommended yet.

---

## Contributing

Feedback, discussions, and contributions are welcome.

If you are interested in cache correctness, concurrency patterns, and data access design, Predicta is built for you.

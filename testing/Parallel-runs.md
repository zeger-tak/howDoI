# Parallel test runs

## What shared state do I need to look for before running tests in parallel?
Tests that are fine one after another can disturb each other in these places:

| Shared state | Solution with [JUnit](https://docs.junit.org/current/writing-tests/parallel-execution.html) |
|---|---|
| Counts over shared data (some tests write, others count) | `@ResourceLock` with the same name, mode `READ_WRITE` on writers and `READ` on readers |
| Assertions on an audit table or on log output | `@Isolated` on the class |
| Global static configuration, such as `RestAssured.config` | set it once before all tests; pass what differs per request |
| A test that deletes all records of a type | delete only what it created |
| Test doubles with fields (see [Test data](Test-data.md)) | keep state per test or per thread |

A safe first step is to run classes concurrently and the methods within a class on one thread, in `src/test/resources/junit-platform.properties`:
```properties
junit.jupiter.execution.parallel.enabled=true
junit.jupiter.execution.parallel.mode.default=same_thread
junit.jupiter.execution.parallel.mode.classes.default=concurrent
```
Measure before and after. Some test extensions do not run their classes in parallel at all, for example
[`@QuarkusTest`](../java-quarkus/Quarkus-testing.md#can-quarkustest-classes-run-in-parallel).

## How do I prove that a thread-safety fix works?
A race does not show up in a single run. Write a test that forces it, and see it fail without the fix.

- Use two threads with *different* input (two tenants, two users), so that leaking state is visible.
- Start them at the same moment with a `CountDownLatch`.
- Repeat many times (thousands) and compare every result with what belongs to its own input.
- Share the same object between the threads as production does, for example one singleton.

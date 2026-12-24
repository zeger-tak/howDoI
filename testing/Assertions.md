# Assertions

## Can this test fail at all?
A green test proves nothing until you have seen it fail. Break the code once and see it go red
(see [Mutation checks](Mutation-checks.md)). Common ways a test passes without asserting the behaviour:

- **Only the HTTP status is checked.** Also assert the number of results and their content; a wrong filter still answers 200.
- **`try`/`catch` without a failure path.** This passes when nothing is thrown:
  ```java
  try {
      service.delete(unknownId);
  } catch (NotFoundException e) {
      assertEquals("unknown", e.getMessage());
  }
  ```
  Use [AssertJ](https://docs.assertj.dev/) (or JUnit's `assertThrows`):
  ```java
  assertThatThrownBy(() -> service.delete(unknownId))
      .isInstanceOf(NotFoundException.class)
      .hasMessage("unknown");
  ```
- **Empty against empty.** `assertEquals(expected.size(), actual.size())` passes for 0 and 0, and a loop over an empty list asserts nothing. Assert that the collection is not empty first.
- **A date that happens to be "now".** If the expected value and a default are both today, the test cannot tell them apart. Use a fixed date that is not today.
- **Test data setup fails silently.** Let a failed seeding step fail the test, and put no `if` around the assertions.
- **"This is never logged" on an empty or rotated log.** See [Testing on log output](../observability/Testing-on-log-output.md).

## Why does comparing two objects with lists fail only sometimes?
The order of the list comes from a database query or a set, and is not guaranteed.
`assertEquals` uses `equals`, which cares about the order of a list. Compare
[field by field](https://docs.assertj.dev/assertj-core/3.27/assertions-guide/recursive-comparison/) and ignore the order:
```java
assertThat(actual)
    .usingRecursiveComparison()
    .ignoringCollectionOrder()
    .isEqualTo(expected);
```
This ignores the order of every collection in the object. If the order is part of the behaviour, assert it separately.

## Why does a date boundary test fail only at certain hours?
Setting a fixed hour on a relative date puts the value on either side of the boundary, depending on when the test runs.
```java
OffsetDateTime.now().minusDays(7).withHour(12)   // flaky: inside "the last 7 days" in the morning, outside in the afternoon
OffsetDateTime.now().minusDays(7).plusHours(1)   // always 1 hour inside "the last 7 days"
```

## Why does my rollback test not see a rollback?
The test opened a transaction itself, for example with `@Transactional` on the test method. The code under test joins that
transaction, so nothing is rolled back yet when the assertions read the data.

Let the code under test own its transaction, and put no `@Transactional` on the test:

```java
long before = repository.count();
doThrow(new IllegalStateException()).when(importer).importOne(second); // importer is a spy: the first item is really stored

assertThatThrownBy(() -> seeder.seed()).isInstanceOf(IllegalStateException.class);
assertThat(repository.count()).isEqualTo(before);
```

With a plain mock nothing is stored at all, and the test passes without a rollback. In Quarkus, use `@InjectSpy`.

_The snippet was not run as written._

## Why does my ArchUnit rule miss subclasses of an annotated class?
`JavaClass.isAnnotatedWith` in [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) only sees annotations on the
class itself. If the annotation is marked `@Inherited`, Java reflection also finds it on subclasses, so the rule can disagree
with the code that reads the annotation at runtime. Ask the reflected class instead (it must be on the test classpath):

```java
boolean marked = javaClass.reflect().isAnnotationPresent(Secured.class);
```

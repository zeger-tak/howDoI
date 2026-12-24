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
  Use [AssertJ](https://assertj.github.io/doc/) (or JUnit's `assertThrows`):
  ```java
  assertThatThrownBy(() -> service.delete(unknownId))
      .isInstanceOf(NotFoundException.class)
      .hasMessage("unknown");
  ```
- **Empty against empty.** `assertEquals(expected.size(), actual.size())` passes for 0 and 0, and a loop over an empty list asserts nothing. Assert that the collection is not empty first.
- **A date that happens to be "now".** If the expected value and a default are both today, the test cannot tell them apart. Use a fixed date that is not today.
- **Test data setup fails silently.** Let a failed seeding step fail the test.

## Why does comparing two objects with lists fail only sometimes?
The order of the list comes from a database query or a set, and is not guaranteed.
`assertEquals` uses `equals`, which cares about the order of a list. Compare
[field by field](https://assertj.github.io/doc/) and ignore the order:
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
OffsetDateTime.now().minusDays(7).withHour(23)   // flaky: before or after the boundary, depending on the current time
OffsetDateTime.now().minusDays(7).plusHours(1)   // always 1 hour inside "the last 7 days"
```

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

## How do I treat null and an empty collection as equal?
One side of a comparison may have null where the other has an empty list, for example after mapping. Change how the
recursive comparison reads such a field, with an [introspection strategy](https://docs.assertj.dev/assertj-core/3.27/assertions-guide/recursive-comparison/#recursive-comparison-introspection-strategy):

```java
class AbsentIsEmpty extends DefaultRecursiveComparisonIntrospectionStrategy {

    private static final Map<Class<?>, Object> EMPTY_VALUES = Map.of(
            List.class, List.of(),
            Set.class, Set.of(),
            Map.class, Map.of(),
            String[].class, new String[0]);

    @Override
    public Object getChildNodeValue(String name, Object parent) {
        Object value = super.getChildNodeValue(name, parent);
        return value == null ? EMPTY_VALUES.get(typeOf(name, parent)) : value;
    }
}
```
`typeOf` looks up the declared type of the field, see the
[whole class](example/src/test/java/example/library/helper/AbsentIsEmpty.java). It does not look at inherited fields, and
only knows the types in the map: add the ones that you use.

A custom equals for lists (`withEqualsForType`) looks simpler, but then your method decides about the whole list, and the
recursive comparison never gets to its elements.

Put the comparison in one [helper](example/src/test/java/example/library/helper/DataAssert.java), here `assertSameData`, so that every test compares in the same way:
```java
assertThat(actual)
        .usingRecursiveComparison()
        .withIntrospectionStrategy(new AbsentIsEmpty())
        .isEqualTo(expected);
```
Such a helper can hide differences in every test at once. [Test the helper itself](example/src/test/java/example/library/helper/DataAssertTest.java),
also that it fails when an element of a list differs.
If null and empty mean something different in your API, do not use it.

## Why does my comparison pass although a field differs?
The class has its own `equals` that looks at only some of the fields, often just the id. `isEqualTo` uses it:
```java
ApiLibrary wonderland = new ApiLibrary(ID, "Wonderland");
ApiLibrary lookingGlass = new ApiLibrary(ID, "Looking-Glass");

assertThat(lookingGlass).isEqualTo(wonderland);   // passes: same id
```
A recursive comparison ignores an own `equals` and compares the fields, unless you add `usingOverriddenEquals()`.
Classes of the JDK, such as `LocalDate`, are still compared with their `equals`.

An array has the opposite problem: `equals` only accepts the same instance. A recursive comparison compares its elements.

## Why does a date boundary test fail only at certain hours?
Setting a fixed hour on a relative date puts the value on either side of the boundary, depending on when the test runs.
```java
OffsetDateTime.now().minusDays(7).withHour(12)   // flaky: inside "the last 7 days" in the morning, outside in the afternoon
OffsetDateTime.now().minusDays(7).plusHours(1)   // always 1 hour inside "the last 7 days"
```

# Mapper round trips

## How do I test a mapper without listing every field?
Map an object to the other type and back, and compare the result with the original. A field that gets lost on the way shows up, without an assertion per field:

```java
@ParameterizedTest
@EnumSource
void roundTripFromApi(Variant variant) {
    A api = apiBuilder().build(variant);

    assertSameData(api, mapper().toApi(mapper().toDto(api)), fieldsOnlyInApi());
}
```

[`assertSameData`](Assertions.md#how-do-i-treat-null-and-an-empty-collection-as-equal) compares field by field. `Variant` is [minimal or full](Test-builders.md): the minimal object finds the mapper that throws on a missing optional field.

Let every mapper implement the [same interface](example/src/main/java/example/library/mapper/Mapper.java), which also states once that the argument and the result are never null (their fields can be):

```java
public interface Mapper<A, D> {

    @Nonnull
    D toDto(@Nonnull A api);

    @Nonnull
    A toApi(@Nonnull D dto);
}
```

The test then goes in one [abstract class](example/src/test/java/example/library/mapper/AbstractRoundTripTest.java), and a [test per mapper](example/src/test/java/example/library/mapper/MemberMapperTest.java) only supplies the mapper and the [builders](Test-builders.md).

## What if the mapper only goes one way?
Do not invent a way back for the test. Compare the result with a complete expected object, once full and once minimal. Leave such a mapper out of the interface above, so that it needs no method that only throws.

## What if one of the two types has more fields?
A round trip only checks the type it starts from. Starting from the API model, a field that only the DTO has is never noticed: the API object comes back complete.

| The two types | Test |
|---|---|
| Must have the same fields | Start from each side once |
| One has extra fields on purpose | Start from each side once. Ignore the extra fields when you start from the type that has them |
| Both have extra fields on purpose | The same, with the extra fields of each side |

The second trip is the same test the other way around:

```java
D dto = dtoBuilder().build(variant);

assertSameData(dto, mapper().toDto(mapper().toApi(dto)), fieldsOnlyInDto());
```

A mapper test names those fields, and asserts what the mapper puts in them. `fieldsOnlyInApi()` does the same for the other side:

```java
@Override
protected String[] fieldsOnlyInDto() {
    return new String[] {"note"};
}

@Test
void noteIsNotKnownToTheApi() {
    assertThat(mapper().toDto(apiBuilder().full()).note()).isNull();
}
```

An ignored field gets lost when you map to the API and back. Code that saves the result must keep the old value itself.

You can also compare the [names of the fields](example/src/test/java/example/library/mapper/BookMapperTest.java) of the two types, without those in `fieldsOnlyInApi()` and `fieldsOnlyInDto()`. It finds a new field that nobody handles, also a primitive one. It does not run the mapper, so do it next to the round trips and not instead of them. It does not fit types with another structure, such as an [identifier of several parts](../java-quarkus/Java-records.md#how-do-i-model-an-identifier-that-has-several-parts).

## What does a round trip not notice?
**A field that nobody fills.** A new API field that is in neither the builder nor the mapper compares null with null. Check that the [full object is really full](Test-builders.md#how-do-i-check-that-minimal-is-minimal-and-full-is-full).

**Two fields that are swapped in both directions.** The second swap undoes the first. Assert fields of the same type directly:

```java
ApiBook api = apiBuilder().full();

Book book = mapper().toDto(api);

assertThat(book.id()).isEqualTo(api.getId());
assertThat(book.libraryId()).isEqualTo(api.getLibraryId());
assertThat(book.title()).isEqualTo(api.getTitle());
assertThat(book.author()).isEqualTo(api.getAuthor());
```

The builder must give these fields different values, or the test cannot see the swap.

**The other constants of an enum.** The builder uses one of them. Run the trip for each:

```java
@ParameterizedTest
@EnumSource
void everyFormatSurvivesTheRoundTrip(ApiFormat format) {
    ApiBook api = new ApiBookBuilder().format(format).minimal();

    assertSameData(api, mapper().toApi(mapper().toDto(api)));
}
```

**A conversion that is wrong in both directions**, such as a time zone that is added and subtracted again. This also needs a direct assertion.

To see which of these your tests catch, [break the mapper on purpose](Mutation-checks.md).

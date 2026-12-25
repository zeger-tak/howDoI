# Test builders

## How do I make test objects without repeating every field?
Write one builder per type. It fills in what the test does not care about, so the test shows only what matters:

```java
Member member = new MemberBuilder().name("Alice").minimal();
```

The other gain comes later. When the class gets a new field, only the builder changes, and not the hundreds of tests that call its constructor.

Why not a factory with a static method per variation? See [Fluent classes or overloaded methods](../java-quarkus/Fluent-or-overloaded.md).

Every builder can make two versions of the object:

| Method | Fills | Shows that |
|---|---|---|
| `minimal()` | the required fields | the code copes with every optional field missing |
| `full()` | every field that can be filled together | no field gets lost |

Both call the same [`build(Variant variant)`](example/src/test/java/example/library/builder/TestDataBuilder.java), so there is one place that knows the fields.

## How does the builder choose between a value and a default?
A field of the builder starts as null, and a list as empty. Both mean "not set by the test".
For a required field, Java has what you need: `Objects.requireNonNullElse`, and `requireNonNullElseGet` for a default that must be made each time, such as a random id. For an optional field the [variant](example/src/test/java/example/library/builder/Variant.java) decides:

```java
public enum Variant {
    MINIMAL,
    FULL;

    /** Null when the test has set nothing, except in a full object. */
    @Nullable
    public <T> T optional(@Nullable T fromTest, Supplier<T> example) {
        if (fromTest == null && this == FULL) {
            return example.get();
        }
        return fromTest;
    }
}
```

`list` does the same for a list, with empty instead of null. The [builder](example/src/test/java/example/library/builder/MemberBuilder.java) then reads as a list of what is required and what is not:

```java
@Override
public Member build(Variant variant) {
    return new Member(
            requireNonNullElseGet(id, () -> new MemberId(UUID.randomUUID(), "card-" + UUID.randomUUID())),
            requireNonNullElse(name, "Dormouse"),
            variant.optional(email, () -> "dormouse@example.com"),
            variant.optional(null, () -> "Falls asleep in the reading room"),
            variant.list(loans, () -> new LoanBuilder().build(variant)));
}
```

- Give identifiers a random default, so that two objects [never collide](Test-data.md#why-does-a-test-fail-now-and-then-with-someone-elses-data).
- Only make a value random when it must be unique. A random status or type tests something else in every run.
- Pass the variant on to nested builders. Otherwise the full object contains minimal children.
- Add a setter only when a test needs it. Until then the first argument is null, as for the note above.

### Which fields need something else?

| Field | In the builder |
|---|---|
| optional nested object | `variant.optional(null, () -> new AddressBuilder().build(variant))` |
| primitive | `variant == FULL ? 3 : 0`. `optional` can return null, and Java cannot put that in an `int` |
| list with at least one element | `FULL.list(bookIds, UUID::randomUUID)`, so that a minimal object has one too. Name it as an [exception in the check](#how-do-i-check-that-minimal-is-minimal-and-full-is-full) |

### What is different for an API model?
Leave an optional list null in `minimal()`, because that is what a client may send. So use `optional`, and keep `list` for DTOs:

```java
member.setLoans(variant.optional(null,
        () -> List.of(new ApiLoanBuilder().full(), new ApiLoanBuilder().full())));
```

With an empty list, no test notices a mapper that throws when the list is missing.

## How do I fill fields that depend on each other?
Decide on the first value once, and derive the other from it:

```java
LocalDate borrowed = requireNonNullElse(borrowedOn, LocalDate.of(2024, 5, 4));
return new Loan(
        requireNonNullElseGet(bookId, UUID::randomUUID),
        borrowed,
        variant.optional(dueOn, () -> borrowed.plusWeeks(3)));
```

A test that only sets `borrowedOn` still gets a loan that is due after it was borrowed.

Other fields depend on a condition, such as the status of the object. Give such a field a variant of its own:

```java
ReservationStatus actualStatus = requireNonNullElse(status, variant == FULL ? READY : WAITING);
Variant pickupVariant = actualStatus == READY ? FULL : MINIMAL;
return new Reservation(actualStatus, pickupVariant.optional(pickup, () -> new PickupBuilder().build(variant)));
```

In a full object, the default status is the one that allows the most fields. Otherwise `full()` has no pickup.

| The field is | It is `FULL` when |
|---|---|
| required in some cases, allowed in all | `variant == FULL \|\| <the condition>` |
| required in some cases, forbidden in the others | `<the condition>` |
| optional in some cases, forbidden in the others | `variant == FULL && <the condition>` |

When fields exclude each other, no valid object has them all. Make one full object per combination.

## How do I check that minimal is minimal and full is full?
An optional field that `minimal()` fills by accident hides a bug: no test covers the object without it. A field that `full()` leaves out is never tested at all. The [shared mapper test](example/src/test/java/example/library/mapper/AbstractRoundTripTest.java) checks both, for the two builders of every mapper:

```java
@Test
void minimalObjectsHaveOnlyRequiredFields() {
    assertThat(apiBuilder().minimal()).extracting(optionalFieldsInApi()).allMatch(Objects::isNull);
    assertEveryFieldIsFilled(apiBuilder().minimal(), optionalFieldsInApi());
    assertOnlyRequiredFieldsAreFilled(dtoBuilder().minimal(), optionalFieldsFilledInMinimal());
    assertOnlyRequiredFieldsAreFilled(mapper().toDto(apiBuilder().minimal()), optionalFieldsFilledInMinimal());
}

@Test
void fullObjectsHaveNoEmptyFields() {
    assertEveryFieldIsFilled(apiBuilder().full(), fieldsEmptyInFull());
    assertEveryFieldIsFilled(dtoBuilder().full(), fieldsEmptyInFull());
}
```

Both checks are in [`DataAssert`](example/src/test/java/example/library/helper/DataAssert.java):

- **Minimal** needs a DTO that [declares what can be null](../java-quarkus/Java-records.md). It expects null for every `@Nullable` component, an empty list, set or map, and a value for all others. It reads `jakarta.annotation.Nullable`. The annotation of [JSpecify](https://jspecify.dev/) belongs to the type, so look for that one with `component.getAnnotatedType()`.
- **Full** looks at any depth, also inside lists. AssertJ's own `hasNoNullFieldsOrProperties()` does not reject an empty list. It cannot see a forgotten primitive or a field with an initial value, because those are never null. [Compare the names of the fields](Mapper-round-trips.md#what-if-one-of-the-two-types-has-more-fields) to find those.

The API classes do not say which fields are optional, so each mapper test names them in `optionalFieldsInApi()`. These must be null in the minimal object, and all others filled. An empty list instead of null fails too: the mapper hides that difference.

A builder without a mapper test is not checked. If you have those, let a test find all subclasses of `TestDataBuilder`, for example with [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html), so that a new one cannot be forgotten.

Some rules are not in the type, such as "an email address or a phone number". A valid minimal object then has a value in an optional field. Leave that field out of the check, with the rule as the reason:

```java
/** A library needs at least one language. The type only says that the set is not null. */
@Override
protected String[] optionalFieldsFilledInMinimal() {
    return new String[] {"languages"};
}
```

The check then skips that field completely, also a full object inside a list. `fieldsEmptyInFull()` does the same for a full object with fields that exclude each other.

## Where does a builder mislead me?
- **`full()` is not full.** Someone adds a field to a class with setters and forgets the builder. Every test that relies on `full()` stays green. (With a record the builder no longer compiles.) The check above finds it.
- **Null cannot be set.** `new MemberBuilder().email(null).full()` still has an email address, because null means "not set". Start from `minimal()` to leave something out.
- **A test relies on a default.** A test that expects "Dormouse" without setting it breaks when the default changes. Set every value that you assert.

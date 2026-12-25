# Java records

## How do I use records as data transfer objects?
A [record](https://docs.oracle.com/en/java/javase/21/language/records.html) has no setters, and gets `equals`, `hashCode` and `toString` for free.
Say for every component whether it can be null:

```java
public record Loan(@Nonnull UUID bookId, @Nonnull LocalDate borrowedOn, @Nullable LocalDate dueOn) {
}
```

The annotations inform the reader and the IDE. By themselves [they check nothing at runtime](Java-JSON-and-validation.md#why-does-nonnull-not-validate-anything), but your own code can read them, as the [check of the test builders](../testing/Test-builders.md#how-do-i-check-that-minimal-is-minimal-and-full-is-full) does.

## Is a record immutable?
Only its references are. Whoever passed in a list can still change it afterwards. Copy it in the compact constructor:

```java
public Member {
    loans = List.copyOf(loans);
}
```

- [`List.copyOf`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html#copyOf(java.util.Collection)) throws a `NullPointerException` for a null list and for a null element. Use an empty list for "nothing", so that callers need no null check.
- It makes no copy of a list that already came from `List.of` or `List.copyOf`.
- `Set.copyOf` and `Map.copyOf` do the same. They do not keep the order: iterating can give a different order in every run.
- The elements must be immutable as well.
- No other test notices when the copy is missing, so [test it](../testing/example/src/test/java/example/library/dto/RecordsTest.java) for every record, with a list that you change afterwards.

An array is a poor fit for a record. It can always be changed, and the `equals` of the record compares it by reference, so two records with the same content differ. Use a list, and convert in the [mapper](../testing/example/src/main/java/example/library/mapper/LibraryMapper.java):

```java
List.of(api.getPhoneNumbers())               // array to list
dto.phoneNumbers().toArray(String[]::new)    // list to array
```

Only immutable objects are safe as shared constants in tests.

## How do I model an identifier that has several parts?
Give it its own record, instead of joining the parts into one string:

```java
/** A card number is only unique within one library. */
public record MemberId(@Nonnull UUID libraryId, @Nonnull String cardNumber) {
}
```

It works as a key in a `Map`, needs no separator or parsing, and a method that takes a `MemberId` cannot be called with only the card number.

Equality only works when every part is required. If an identifier has optional or alternative parts, two records for the same thing can differ: one has only the card number, the other also an email address. Match on the parts instead. Only use the record as a key when both sides got it from the same source.

The code is in the [example project](../testing/example/README.md).

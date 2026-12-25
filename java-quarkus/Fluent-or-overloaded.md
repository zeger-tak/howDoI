# Fluent classes or overloaded methods

## Why do overloaded factory methods get out of hand?
A factory with static methods starts small. Then each test needs its own variation:

```java
MemberFactory.member();
MemberFactory.member("Alice");
MemberFactory.member("Alice", "alice@example.com");
MemberFactory.member("Alice", List.of(loan));
MemberFactory.member("Alice", null, List.of(loan), true);
```

- Every combination of optional fields needs its own method: with 5 of them there are up to 32.
- Only an email address is not possible: `member(String email)` has the same signature as `member(String name)`.
- The call does not say what `null` and `true` mean, and two swapped strings still compile.
- A new field means more overloads, or a changed signature and a change in every call.

A builder has one method per field, and the caller combines them:

```java
new MemberBuilder().name("Alice").addLoan(loan).minimal();
```

A new field is one new method. Existing calls do not change.

## Where else does this pattern fit?
Everywhere the caller picks some out of many options:

| Kind | Instead of | Fluent |
|---|---|---|
| Builder: make an object | `member("Alice", null, List.of(loan))` | [`new MemberBuilder().name("Alice").addLoan(loan)`](../testing/Test-builders.md) |
| Selector: choose what to find | `find(libraryId, null, true, date)` | [`new MemberSelector().libraryId(id).withoutEmail()`](../testing/example/src/main/java/example/library/service/MemberSelector.java) |
| Mutator: change some fields | `update(member, "Queen Alice", null)` | [`new MemberMutator().name("Queen Alice")`](../testing/example/src/main/java/example/library/service/MemberMutator.java) |

A mutator also solves a problem that a list of parameters has: does null mean "leave it" or "remove it"? Here only the methods that were called change something:

```java
new MemberMutator().name("Queen Alice").applyTo(member);  // keeps the email address
new MemberMutator().email(null).applyTo(member);          // removes it
```

## What can go wrong with a fluent class?
- **A selector that skips null.** If `libraryId(null)` adds no condition, a missing id returns the members of every library. Skipping null is fine for a search field that the user may leave empty, but not for a value that limits what somebody may see. Reject it there, and use a separate method for "without":
  ```java
  public MemberSelector libraryId(@Nonnull UUID libraryId) {
      Objects.requireNonNull(libraryId, "libraryId");
      return and(member -> member.id().libraryId().equals(libraryId));
  }
  ```
- **A selector without any condition.** `new MemberSelector()` would match everyone, for example because a call was forgotten. Let it throw, and add a method such as `all()` for the caller who does want everything.
- **A required value is forgotten.** A constructor gives a compile error, a builder does not. A test builder fills in a default. In production code, put the required values in the constructor of the builder, or let the constructor of the object reject null.
- **A shared instance.** These classes change themselves on every call. Make a new one per use, and never keep one in a constant.

## When is an overload or a constructor better?
- All values are required, and there are only a few.
- There are one or two variants, and their number does not grow with the number of fields. For example `print(String)` and `print(String, Locale)`.
- A new required field *should* break every call, because each caller has to decide on its value. This is common in production code, and rarely what you want in tests.

For a situation that many tests need, combine the two: a static method with a clear name that returns a builder. The test can still change the rest:

```java
static MemberBuilder memberWithOverdueLoan() {
    return new MemberBuilder().addLoan(new LoanBuilder().dueOn(LocalDate.of(2024, 6, 1)).minimal());
}
```

_The factory methods and this last snippet are not in the [example project](../testing/example/README.md); the other classes are._

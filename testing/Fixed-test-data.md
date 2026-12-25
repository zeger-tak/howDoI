# Fixed test data

## When do I use fixed data instead of random data?
| | Random, from a [builder](Test-builders.md) | Fixed, shared by many tests |
|---|---|---|
| Use it for | a test that adds or changes something | tests that only read: filters, lists, exports |
| A failure shows | `card-7f3a…` | "expected the White Rabbit, got Humpty Dumpty" |
| Main risk | every test has to make its own situation | one change to the data breaks many tests |

With fixed data everybody in the team knows who Alice is. You see at once whether a result is right, without looking up an id.

The rule that keeps it working: **no test changes the fixed data.** A test that writes makes its own object with a builder.

## How do I set it up?
One class per owner of the data, here a library, with a constant for every object:

```java
/** The large library, with a member for every situation. */
public final class Wonderland {

    /** Only the required fields. */
    public static final Member ALICE = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-1"))
            .name("Alice")
            .minimal();

    /** Is late. */
    public static final Member WHITE_RABBIT = new MemberBuilder()
            .id(new MemberId(LIBRARY.id(), "card-3"))
            .name("White Rabbit")
            .addLoan(new LoanBuilder()
                    .bookId(THE_HUNTING_OF_THE_SNARK.id())
                    .borrowedOn(Dates.LAST_MONTH)
                    .dueOn(Dates.YESTERDAY)
                    .full())
            .minimal();
```

See the [whole class](example/src/test/java/example/library/data/Wonderland.java).

- **Give every object one reason to exist**, and write it above the constant. Take names from a story that everybody knows, and let the name help: the White Rabbit is late.
- **Include an object with only the required fields, and one with every field.**
- **Set every id yourself.** The builders make random ones, and those differ in each run.
- **Use only immutable objects**, such as [records that copy their lists](../java-quarkus/Java-records.md#is-a-record-immutable). Otherwise one test changes a constant for all others.
- **Keep it valid.** Data that the real system would refuse gives results that never happen in production.
- **Set all dates that belong together.** `full()` fills in the default of the builder for the rest, and a pickup on 4 May 2024 does not fit a reservation of last month.

## Why do I need a second library?
Without one, a filter that does not work returns the right answer.
[`LookingGlass`](example/src/test/java/example/library/data/LookingGlass.java) is small, and looks as much like Wonderland as possible: Humpty Dumpty is late too, and has the same card number as Alice.

Always load both. One [class](example/src/test/java/example/library/data/FixedData.java) that fills every store makes sure of that:

```java
private static final MemberStore FILLED_STORE = FixedData.load().members();
```

For a new kind of object, add constants to both libraries, a store to this class, and a line to the [test of the data](#how-do-i-keep-the-data-right). The tests that load the data do not change.

## What do I expect in the assertion?
Name the objects, or use the list of the data class:

```java
assertThat(FILLED_STORE.select(late)).containsExactly(WHITE_RABBIT);
assertThat(FILLED_STORE.select(allOfWonderland)).containsExactlyInAnyOrderElementsOf(Wonderland.MEMBERS);
```

- Do not write down a number. `hasSize(4)` breaks when someone adds a member, and does not say who is missing.
- Do not compute the expected result with the code that you test. If the test selects the late members with the same `MemberSelector`, both sides have the same bug.

## Which dates do I use?
A loan that is late today must still be late next year.

- **You control the clock:** use fixed dates, and pass a date or a [`Clock`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html) to the code. This is the simplest.
- **You do not**, for example because the test calls a running server: let the [dates](example/src/test/java/example/library/data/Dates.java) move along with today.

```java
public static final LocalDate TODAY = LocalDate.now();
public static final LocalDate YESTERDAY = TODAY.minusDays(1);
```

Read the clock in one place only, and in the time zone that the application uses: `LocalDate.now(ZONE)`. Without a zone you get the one of the computer, and a build server often has another one than your laptop. The example can do without, because its server runs in the same JVM as the test. See [Java dates and time](../java-quarkus/Java-dates-and-time.md), also for [timestamps that differ after saving](../java-quarkus/Java-dates-and-time.md#why-does-a-timestamp-differ-after-i-save-it).

The test can then still fail around midnight.
Stay away from the boundary where it is not the subject: a loan that is due next week, not today.

## How do I load it into a database?
- **Once per run**, before the first test. The tests only read it, so there is no need to load it again.
- **In one transaction.** If loading fails halfway, the next run must not find half of the data.
- **In an empty database, or after deleting your own fixed data** in that same transaction. The ids are fixed, so otherwise a second run fails on the first insert. Do not skip loading because the data is already there: it can be an old version.
- **Let a failure stop the tests.** Otherwise you get hundreds of failures that say "not found".

Tests that write to the same database add rows that a list then also returns. Give them [data of their own](Test-data.md), under another library.

## How do I keep the data right?
Somebody adds a field that the Mad Hatter does not have, or gives Alice an email address. The tests that need "a member with every field" stay green, and check less. [Test the data itself](example/src/test/java/example/library/data/FixedDataTest.java):

```java
@Test
void aliceHasOnlyRequiredFieldsAndTheHatterHasAll() {
    assertOnlyRequiredFieldsAreFilled(Wonderland.ALICE);
    assertEveryFieldIsFilled(Wonderland.MAD_HATTER);
}
```

For an object that needs a value in an optional field, such as a list with at least one element, pass the name of that field: `assertOnlyRequiredFieldsAreFilled(RESERVATION, "bookIds")`.

The same class has three other checks. Add them for every store you add:

- **Everything belongs to its own library,** such as the book of every loan. A reference to the other library is a mistake that no other test notices.
- **Both libraries are loaded.** When the second one is missing, all tests stay green, also without a filter.
- **The second library still looks like the first:** both have a member who is late. Otherwise a missing filter gives the right answer again.

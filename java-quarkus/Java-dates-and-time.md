# Java dates and time

## Why is "today" yesterday just after midnight?
When the JVM and the database sessions run in UTC, a calendar date is the date in UTC. In a zone ahead of UTC, such as
`Europe/Amsterdam`, that is still yesterday between local midnight and 01:00 (02:00 in summer).

`OffsetDateTime.toLocalDate()` has the same trap: it gives the date in the value's own offset, which for a `timestamptz` read in
UTC is the UTC date. Convert to the business zone first:

```java
LocalDate day = createdAt.atZoneSameInstant(ZoneId.of("Europe/Amsterdam")).toLocalDate();
```

For "today", inject a `Clock` in the business zone and use `LocalDate.now(clock)`. A test can then supply a fixed clock.

## How do I stop new code from using the default zone?
Ban the calls with an [ArchUnit](https://www.archunit.org/userguide/html/000_Index.html) rule:

```java
noClasses()
    .should().callMethod(LocalDate.class, "now")
    .orShould().callMethod(OffsetDateTime.class, "toLocalDate");
```

The first condition only matches `now()` without arguments, so `LocalDate.now(clock)` stays allowed. Add the other calls you want to ban, such as `LocalDateTime.now()` and `ZoneId.systemDefault()`. A method reference (`LocalDate::now`) is not caught.

## Why does a timestamp differ after I save it?
The clock of Java can give more digits than the database keeps, and how many depends on the operating system. PostgreSQL [keeps microseconds](https://www.postgresql.org/docs/current/datatype-datetime.html). A test that compares what it saved with what it reads back then passes on one computer and fails on another. Cut the value when you make it:

```java
OffsetDateTime now = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
```

Do this in one place, in the code that supplies the time.

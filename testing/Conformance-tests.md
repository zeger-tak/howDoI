# Conformance tests

A conformance test shows that your API does what an external specification says. The reader is often somebody outside the team, so the result has to be clear without the code.

## How do I set up the tests?
One test per case, with the number that the specification gives it. In the [example](example/src/test/java/example/library/conformance/MembersConformanceTest.java):

```java
@Case(value = "CASE-002", expected = "Only the members with a loan that is past its due date")
void membersWhoAreLate(CaseRun run) {
    List<String> names = run.given().queryParam("late", true).get(MEMBERS, Wonderland.LIBRARY.id())
            .then().statusCode(HTTP_OK).extract().path("name");

    assertThat(names).containsExactly(WHITE_RABBIT.name());
}
```

[`@Case`](example/src/test/java/example/library/conformance/Case.java) is an own annotation that contains `@Test`, a tag and a [JUnit extension](https://docs.junit.org/6.1.3/extensions/overview.html). The [extension](example/src/test/java/example/library/conformance/CaseExtension.java) starts the server, gives the test its `CaseRun` and writes the evidence.

- **Send real HTTP requests.** Status, headers and the names in the JSON are part of the specification. A test that calls the service directly does not see them.
- **Use [fixed test data](Fixed-test-data.md).** A case needs data in which a wrong answer looks different from the right one, such as a second library with the same card number.
- **Test what must be refused too:** no token, an unknown id, a parameter that does not exist. A filter that is ignored without an error returns too much data.
- **Take the expected result from the specification,** not from what the API returns today.

## How do I know that no case is missing?
Keep the [list of cases](example/src/test/resources/conformance/cases.txt) in the project, and let a [test](example/src/test/java/example/library/conformance/AllCasesTest.java) compare it with the annotations. It fails for a case without a test, and for a number that is used twice. Two tests with the same number would write the same evidence file.

A new case needs a line in that list, and a test with its number in a class whose name ends in `Test`.

Let the check find the test classes itself, here with the [JUnit launcher](https://docs.junit.org/6.1.3/advanced-topics/launcher-api.html). A list of classes that you keep by hand misses the new class that nobody added.

Some cases do not apply, or are tested somewhere else. Put those in a [second list](example/src/test/resources/conformance/not-tested.txt) with the reason, instead of an empty test or one with `@Disabled`:

```
CASE-008 The proxy in front of the server does this, and has its own test
```

The check does not notice a test with `@Disabled`, because that still has its annotation. Look at the number of skipped tests as well.

## What if one case needs several tests?
Give each part its own suffix, in the list and in the annotation: `CASE-001a` for all fields and `CASE-001b` for only the required ones. Each part then has its own result and evidence file.

## What if a case must pass in several variants?
For example with two databases, or for two versions of the API. Do not add `@ParameterizedTest` to a method with `@Case`: that already contains `@Test`, so JUnit [registers it twice](../java-quarkus/Java-testing.md#how-do-i-run-one-test-in-several-variants).

Put the cases in an abstract class, with a subclass per variant. Two things then have to know the variant:

- **The evidence.** Give each variant a folder of its own, or the last one overwrites the others.
- **The check that no case is missing.** Every number is there once per variant, so compare the list per variant.

The example has one variant.

## What goes into the evidence?
One file per case, with what was expected, the result, and every request with its response:

````markdown
# CASE-005

Expected: Status 400, and not a list that is not filtered

Result: passed

## GET /libraries/a11ce000-0000-4000-8000-000000000001/members?overdue=true

    Accept: application/json

Response: 400

    content-type: application/json

```json
{"error":"Unknown parameter"}
```
````

- **Write it for a failed case too,** with the reason. That is when you need the request and response most. A case that was skipped while it ran gets "not run".
- **List the headers that may be in it,** instead of the ones that may not. A new header with a secret is then left out by itself. A [test](example/src/test/java/example/library/conformance/EvidenceTest.java) checks that the token is not in the file.
- **Write the request before you send it.** A request that gets no response is then in the file too.
- **Bodies, URLs and the reason of a failure are written as they are.** Use made-up data only, and leave out a request that returns a token.
- **Use a new folder for every run,** with the time in its name. Otherwise the file of a removed or skipped case is still there from an earlier run.
- **Say which version it is about,** in each file or in one file next to them. For a deployed server that is the version of the server, not of the tests. The example leaves this out.

The files go to `target/evidence/<time of the run>` and not into Git: they belong to one run of one version.

## How do I start the server only once?
Keep it in the root store of JUnit, which all test classes share. An object in the store that is `AutoCloseable` is closed after the last test.

The store does not remember a **failure**. If adding the test data fails, `computeIfAbsent` tries it again for every case. With a real database that takes long, and the later errors can hide the first one, for example because half of the data is already there. So store the failure too, and let every case fail with it:

```java
static StartedServer start(Supplier<LibraryServer> server) {
    try {
        return new StartedServer(server.get(), null);
    } catch (RuntimeException | Error e) {
        return new StartedServer(null, e);
    }
}
```

Catch `Error` as well: a mistake in a constant with fixed data gives an `ExceptionInInitializerError`.

All cases use the same data, so they must not change it. A case that adds or removes something needs data of its own, see [Test data and isolation](Test-data.md).

## How do I run only these tests?
By their tag:

```shell
mvn test -Dgroups=conformance
```

Give the checks around the cases the same tag: the one that no case is missing, and the one that no token is in the evidence. Otherwise this command skips them.

See [Selecting tests by tag](../maven/Test-selection.md) for a profile, and for what an IDE does with tags.

## What do I do when a case fails after a change?
First find out who is right: the code, the test or the specification. Change the expected result only when the specification changed or the test had read it wrong, and write that reason in the commit message. Otherwise the test follows the code, and no longer proves anything.

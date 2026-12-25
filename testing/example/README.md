# Example: test setup

A small lending library with members, loans and books, and the tests around it. It needs a JDK (21 or newer) and Maven, nothing else:

```bash
mvn test
```

To see the evidence of the conformance tests, run only those and open the newest folder in `target/evidence`. It has one Markdown file per case, with the requests and responses:

```bash
mvn test "-Dgroups=conformance"
```

| Look at | For | Page |
|---|---|---|
| [`dto`](src/main/java/example/library/dto) | Immutable records | [Java records](../../java-quarkus/Java-records.md) |
| [`service`](src/main/java/example/library/service) | A selector, a mutator and two stores | [Fluent classes or overloaded methods](../../java-quarkus/Fluent-or-overloaded.md) |
| [`builder`](src/test/java/example/library/builder) | Minimal and full test objects | [Test builders](../Test-builders.md) |
| [`AbstractRoundTripTest`](src/test/java/example/library/mapper/AbstractRoundTripTest.java) | Testing mappers | [Mapper round trips](../Mapper-round-trips.md) |
| [`DataAssert`](src/test/java/example/library/helper/DataAssert.java) | Comparing objects field by field | [Assertions](../Assertions.md#how-do-i-treat-null-and-an-empty-collection-as-equal) |
| [`data`](src/test/java/example/library/data) | Fixed data of two libraries | [Test data and isolation](../Test-data.md), [Fixed test data](../Fixed-test-data.md) |
| [`JsonReference`](src/test/java/example/library/helper/JsonReference.java) | Comparing JSON with a file | [Reference files](../Reference-files.md) |
| [`AbstractStoreTest`](src/test/java/example/library/service/AbstractStoreTest.java) | One set of tests for several services | [Shared test base](../Shared-test-base.md) |
| [`conformance`](src/test/java/example/library/conformance) | One test and one evidence file per case of a specification | [Conformance tests](../Conformance-tests.md) |
| [`ApiError`](src/main/java/example/library/http/ApiError.java), [`ApiResponses`](src/test/java/example/library/helper/ApiResponses.java) | Errors with a name instead of a number | [Magic numbers](../../java-quarkus/Magic-numbers.md) |

To see what these tests catch, break the code on purpose: see [Mutation checks](../Mutation-checks.md). The pages on [parallel runs](../Parallel-runs.md) and [HTTP tests](../Http-tests.md) have no code here.

[`LibraryServer`](src/main/java/example/library/http/LibraryServer.java) is only there to have something to send requests to. It is not an example of how to build an API.

The classes in [`api`](src/main/java/example/library/api) stand in for classes that are generated from an API description. They differ on purpose: `ApiLibrary` has a constructor with the required fields, its own `equals`, and a set, a map and an array. `ApiBook` has an enum with other names than the DTO, and `ApiMember` lacks the note that `Member` has.

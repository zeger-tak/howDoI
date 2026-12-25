# Test data and isolation

## Why does a test fail now and then with someone else's data?
Random values from a small pool collide, and so do hard-coded ids. With "get or create" logic in the code under test
a collision does not even give an error: you silently get the record another test made.
Generate unique values:
```java
String name = "order-" + UUID.randomUUID();
```
Tests that only read can share [fixed test data](Fixed-test-data.md).

## Why does a test fail after another test or module ran?
Tests that share a database leave rows behind. Typical symptoms:

- a count assertion (`17 expected, 28 found`) fails only when another module ran first;
- a test with a fixed unique id passes on a fresh database and fails on the second run.

It can look like a problem of parallel runs, but it reproduces sequentially: run the suspect first, then the failing test.
Guidelines:

- assert on the records the test created, not on absolute totals;
- remove only what the test created;
- restore changed shared settings in `try`/`finally`.

## Why does state from one test show up in a later one?
A test double that is one instance for the whole run (a singleton, or an `@ApplicationScoped` bean that replaces
a real one) keeps its fields between tests. A flag set by one test then makes a later request fail, for example with a 403.
Reset every field of the double before each test. Such a shared field is also not safe with concurrent requests.

An `@ApplicationScoped` mock that replaces a `@RequestScoped` bean has a second effect: code that uses the bean without an
active request context keeps working in the test, so a missing context goes unnoticed. If the mock has to be application-scoped,
for example because seeding reads it outside a request, reset it before and after each test.

## The tests fail because my local database has drifted
Another branch may have applied migrations that this branch does not have (a dropped table, an extra column).
Leave that database as it is and run against a throwaway one:
```bash
docker run -d --rm --name test-db -e POSTGRES_PASSWORD=test -p 55433:5432 postgres
```
Point the tests to `jdbc:postgresql://localhost:55433/postgres` (user `postgres`, password `test`) and stop it afterwards
with `docker stop test-db`. Use the same major version as the real database, for example `postgres:17`.
See the [postgres image](https://hub.docker.com/_/postgres).

With Quarkus, pass it as `-Dquarkus.datasource.jdbc.url=...`. Dev Services then [start no database of their own](https://quarkus.io/guides/databases-dev-services).

# Testing on log output

## Why does my "this is never logged" test pass when it should fail?
A test that searches a log file for a bad line also passes when the file is empty, or when the line it looks for has been rotated away.

Quarkus rotates its log file at `10M` by default. A full test run can easily write more than that, so the startup lines are gone by the time a test looks for a configuration warning.

Raise the size for tests:
```properties
%test.quarkus.log.file.enabled=true
%test.quarkus.log.file.rotation.max-file-size=1G
```
Before Quarkus 3.26 the first property is called `quarkus.log.file.enable`.

And make the test prove it is reading the right thing, by first asserting a line that must be there:
```java
List<String> lines = Files.readAllLines(Path.of("target/quarkus.log")); // default location in tests with Maven
assertTrue(lines.stream().anyMatch(line -> line.contains("Installed features")), "startup lines missing from log");
assertTrue(lines.stream().noneMatch(line -> line.contains("Unrecognized configuration")));
```
Check the test once by causing the bad line on purpose, for example with an unknown configuration key. Do that again after an upgrade: the wording of a log message can change, and then the test passes without checking anything.

[Quarkus: logging configuration](https://quarkus.io/guides/logging)

_The examples on this page were not run as written._

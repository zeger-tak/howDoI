# Selecting tests by tag with Surefire

## Why does a module without a test framework fail after I set `groups`?

```
groups/excludedGroups require TestNG, JUnit48+ or JUnit 5
```

Surefire reads the Maven properties `groups` and `excludedGroups` directly. If the parent sets one, even to an empty value, a module that has test classes but no JUnit or TestNG fails. `-Dgroups=...` on the command line does the same. I saw this with Surefire 3.5.4 to 3.6.1, not with 3.7.0.

Upgrade Surefire, or set the properties only in the modules that have tagged tests.

## How do I skip slow tests by default and run them with a profile?

The profile has to do two things: select its own tag and clear the default exclusion. Otherwise it runs everything, or nothing.

```xml
<!-- Surefire reads these two properties itself -->
<properties>
    <excludedGroups>slow,e2e</excludedGroups>
</properties>

<profiles>
    <profile>
        <id>slow</id>
        <properties>
            <groups>slow</groups>
            <excludedGroups></excludedGroups>
        </properties>
    </profile>
</profiles>
```

```shell
mvn test -Pslow
```

Two profiles that both set `groups` do not add up: the last one in the POM wins. To run both sets, pass the list yourself (the command line wins from a profile):

```shell
mvn test "-Dgroups=slow,e2e" "-DexcludedGroups="
```

If a test uses `@EnabledIfSystemProperty`, set that property in the profile and pass it on with `<systemPropertyVariables>`.

See [Filtering by tags](https://maven.apache.org/surefire/maven-surefire-plugin/examples/junit-platform.html).

## Why do excluded tests still run from my IDE?
`<excludedGroups>` is Surefire configuration. An IDE that runs tests itself, instead of delegating to Maven, does not apply it.
Gate such tests with a [JUnit condition](https://docs.junit.org/current/writing-tests/conditional-test-execution.html) as well:

```java
@Tag("manual")
@EnabledIfSystemProperty(named = "manual", matches = "true")
class SmokeTest {}
```

The profile that includes the group must then also set that system property, as described above. Otherwise the test is skipped
there too.

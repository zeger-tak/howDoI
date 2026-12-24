# Selecting tests by tag with Surefire

## Why do modules without tests fail after I configure `<groups>`?

`<groups>` and `<excludedGroups>` need a test framework that supports them (JUnit or TestNG). Declaring `<groups>`, even empty, in the parent's `<pluginManagement>` can break modules that have no test engine on the classpath. Configure `<groups>` only in the modules that have tagged tests.

## How do I skip slow tests by default and run them with a profile?

The profile has to do two things: select its own tag and clear the default exclusion. Otherwise it runs everything, or nothing.

```xml
<properties>
    <groups></groups>
    <excludedGroups>slow,e2e</excludedGroups>
</properties>

<build>
    <plugins>
        <plugin>
            <artifactId>maven-surefire-plugin</artifactId>
            <configuration>
                <groups>${groups}</groups>
                <excludedGroups>${excludedGroups}</excludedGroups>
            </configuration>
        </plugin>
    </plugins>
</build>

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

Two profiles that both set `groups` do not add up: one value wins. To run both sets, pass the list yourself:

```shell
mvn test "-Dgroups=slow,e2e" "-DexcludedGroups="
```

If a test uses `@EnabledIfSystemProperty`, set that property in the profile and pass it on with `<systemPropertyVariables>`.

See [Filtering by tags](https://maven.apache.org/surefire/maven-surefire-plugin/examples/junit-platform.html).

## Why do excluded tests still run from my IDE?
`<excludedGroups>` is Surefire configuration. An IDE that runs tests itself, instead of delegating to Maven, does not apply it.
Gate such tests with a [JUnit condition](https://docs.junit.org/current/user-guide/#writing-tests-conditional-execution) as well:

```java
@Tag("manual")
@EnabledIfSystemProperty(named = "manual", matches = "true")
class SmokeTest {}
```

The profile that includes the group must then also set that system property, as described above. Otherwise the test is skipped
there too.

_The example was not run as written._

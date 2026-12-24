# Quarkus testing

## Can `@QuarkusTest` classes run in parallel?

No, it is [not supported](https://github.com/quarkusio/quarkus/discussions/29218). With JUnit set to run [classes concurrently](../testing/Parallel-runs.md), plain JUnit classes do overlap. What happens to the `@QuarkusTest` classes differs, both seen with Quarkus 3.40:

- In a large suite they still ran one after the other, so a suite of mostly Quarkus tests got hardly any faster.
- In a small project they started at the same moment and failed with `Failed to start quarkus`.

## Why does my test suite start Quarkus so often?

Switching to another test profile (`@TestProfile(SomeProfile.class)`) restarts Quarkus. Reuse profiles instead of writing one per test class. See [testing different profiles](https://quarkus.io/guides/getting-started-testing#testing_different_profiles).

A test resource that is limited to one class, or different resources per group of tests, [also restarts it](https://quarkus.io/guides/getting-started-testing#usage-of-withtestresource).

## How do I get coverage of `@QuarkusTest` tests with JaCoCo?

Quarkus loads classes with its own classloader, so `jacoco-maven-plugin` on its own misses them. Add the extension:

```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jacoco</artifactId>
    <scope>test</scope>
</dependency>
```

Keep the Maven plugin for the plain tests and the report, and let both write one data file:

```xml
<!-- jacoco-maven-plugin, prepare-agent execution -->
<configuration>
    <exclClassLoaders>*QuarkusClassLoader</exclClassLoaders>
    <append>true</append>
</configuration>

<!-- maven-surefire-plugin -->
<configuration>
    <systemPropertyVariables>
        <quarkus.jacoco.data-file>${project.build.directory}/jacoco.exec</quarkus.jacoco.data-file>
        <quarkus.jacoco.reuse-data-file>true</quarkus.jacoco.reuse-data-file>
        <quarkus.jacoco.report>false</quarkus.jacoco.report>
    </systemPropertyVariables>
</configuration>
```

In a multi-module build, declare this once in the parent. Keep the list of excluded (generated) classes in one property, and have CI read the same one.

Docs: [tests with coverage](https://quarkus.io/guides/tests-with-coverage)

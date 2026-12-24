# Quarkus testing

## Can `@QuarkusTest` classes run in parallel?

No. With JUnit parallel execution switched on (`junit.jupiter.execution.parallel.enabled=true`), plain JUnit classes overlap but `@QuarkusTest` classes do not, so a suite of mostly Quarkus tests gets hardly any faster. Maintainers say it is [not supported](https://github.com/quarkusio/quarkus/discussions/29218).

## Why does my test suite start Quarkus so often?

Switching to another test profile (`@TestProfile(SomeProfile.class)`) restarts Quarkus. Reuse profiles instead of writing one per test class. See [testing different profiles](https://quarkus.io/guides/getting-started-testing#testing_different_profiles).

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

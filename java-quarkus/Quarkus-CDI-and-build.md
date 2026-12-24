# Quarkus CDI and build

## How do I share test code, including beans, through a test-jar?

Build the jar with the `test-jar` goal of `maven-jar-plugin` and depend on it with `<type>test-jar</type>`, `<classifier>tests</classifier>` and `<scope>test</scope>`. Test-scoped dependencies of that module are not passed on, so the consumer has to declare them itself.

Quarkus only looks for beans in dependencies that it indexes. The same goes for its bytecode transformations, which `io.quarkus.logging.Log` needs. A dependency is indexed when it contains a Jandex index or a `beans.xml`.

The simplest way is an empty `src/test/resources/META-INF/beans.xml`. Or create the index during the build, with a second Jandex execution:

```xml
<plugin>
    <groupId>io.smallrye</groupId>
    <artifactId>jandex-maven-plugin</artifactId>
    <executions>
        <execution>
            <id>make-test-index</id>
            <phase>process-test-classes</phase>
            <goals><goal>jandex</goal></goals>
            <configuration>
                <classesDir>${project.build.testOutputDirectory}</classesDir>
                <indexDir>${project.build.testOutputDirectory}/META-INF</indexDir>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Prefer either one over `quarkus.index-dependency.*` for a filtered test-jar. In a multi-module build that setting can index the module's whole `target/test-classes`: beans are then generated for test classes that are not in the jar, which ends in a `ClassNotFoundException` and failing `@QuarkusTest` classes.

Docs: [bean discovery](https://quarkus.io/guides/cdi-reference#bean_discovery)

## How do I fix `AmbiguousResolutionException` in a shared library?

A library that injects one `T` assumes every application has exactly one implementation. That breaks as soon as two modules that each provide one end up in the same application. Inject all of them and merge:

```java
@Inject
@Any
Instance<Contribution> contributions;
```

## How do I fix `ContextNotActiveException`?

A `@RequestScoped` bean only works inside a request. Message listener callbacks, importers and test setup such as `@BeforeAll` run outside one. Either activate the context on the entry point:

```java
@ActivateRequestContext
void onMessage(Message message) { ... }
```

or keep the value in an `@ApplicationScoped` holder that you set and clear explicitly.

`@ActivateRequestContext` works through an interceptor, so it has to be on a method of a CDI bean.

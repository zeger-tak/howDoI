# Dependencies

## How do I pin a vulnerable transitive dependency?

Manage every artifact of that family with one property. If you pin only one, a later upgrade of another library can bring in a second version of the rest.

```xml
<properties>
    <bouncycastle.version><!-- the fixed version --></bouncycastle.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.bouncycastle</groupId>
            <artifactId>bcprov-jdk18on</artifactId>
            <version>${bouncycastle.version}</version>
        </dependency>
        <dependency>
            <groupId>org.bouncycastle</groupId>
            <artifactId>bcpkix-jdk18on</artifactId>
            <version>${bouncycastle.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Then check all modules and compile the tests:

```shell
mvn dependency:tree "-Dincludes=org.bouncycastle"
mvn test-compile
```

See [Introduction to the dependency mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html).

## Can I use `mvn -o` when the repository is unreachable?

Only if everything the build needs was downloaded before. After a pull or rebase that added or upgraded a plugin or dependency, offline mode fails on that artifact. Get the connection back instead of relying on `-o`.

_The pinning example and the offline behaviour were not re-tried for this page._

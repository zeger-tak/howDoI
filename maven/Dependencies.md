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

## How do I fix a vulnerable dependency of a Maven plugin?
Managing the version in `<dependencyManagement>` covers the project's dependencies, not what a plugin uses itself. For example,
`maven-clean-plugin` and `maven-resources-plugin` pulled in a vulnerable `plexus-utils`
([CVE-2025-67030](https://nvd.nist.gov/vuln/detail/CVE-2025-67030)).

Override it in the `<dependencies>` of each affected plugin, under `<pluginManagement>`:

```xml
<plugin>
    <artifactId>maven-clean-plugin</artifactId>
    <version><!-- the plugin version you use --></version>
    <!-- remove when the plugin ships the fix -->
    <dependencies>
        <dependency>
            <groupId>org.codehaus.plexus</groupId>
            <artifactId>plexus-utils</artifactId>
            <version><!-- the fixed version on the major line of this plugin --></version>
        </dependency>
    </dependencies>
</plugin>
```

- Stay on the major line that the plugin already uses. Plugins differ: one can be on 3.x and another on 4.x.
- Also pin the version of plugins that you otherwise get at Maven's default version.

_The snippet was not run as written._

## Can I use `mvn -o` when the repository is unreachable?

Only if everything the build needs was downloaded before. After a pull or rebase that added or upgraded a plugin or dependency, offline mode fails on that artifact. Get the connection back instead of relying on `-o`.

_The pinning example and the offline behaviour were not re-tried for this page._

# Dependencies

## How do I pin a vulnerable transitive dependency?

Manage every artifact of that family with one version. If you pin only some, the rest can end up on another version. Many families publish a BOM that lists them all:

```xml
<properties>
    <bouncycastle.version><!-- the fixed version --></bouncycastle.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.bouncycastle</groupId>
            <artifactId>bc-jdk18on-bom</artifactId>
            <version>${bouncycastle.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

Without a BOM, list every artifact of the family yourself, all with the same property.

Then check all modules and compile the tests:

```shell
mvn dependency:tree "-Dincludes=org.bouncycastle"
mvn test-compile
```

See [Introduction to the dependency mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html).

## How do I fix a vulnerable dependency of a Maven plugin?
Managing the version in `<dependencyManagement>` covers the project's dependencies, not what a plugin uses itself. For example,
`maven-clean-plugin` 3.5.0 uses `plexus-utils` 4.0.2 and `maven-resources-plugin` 3.3.1 uses 3.5.1. Both are vulnerable to
[CVE-2025-67030](https://github.com/advisories/GHSA-6fmv-xxpf-w3cw), which is fixed in 4.0.3 and 3.6.1.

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

- Stay on the major line that the plugin already uses; `mvn -X` shows it. It differs per plugin and even per release: `maven-resources-plugin` 3.4.0 is on 4.x, 3.5.0 is on 3.x.
- Also pin the version of plugins that you otherwise get at Maven's default version.

## Can I use `mvn -o` when the repository is unreachable?

Only if everything the build needs was downloaded before. After a pull or rebase that added or upgraded a plugin or dependency, offline mode fails on that artifact. Get the connection back instead of relying on `-o`.

_The offline behaviour was not re-tried for this page._

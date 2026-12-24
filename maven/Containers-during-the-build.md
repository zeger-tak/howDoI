# Containers started during the build

This is about containers that a plugin such as [docker-maven-plugin](https://dmp.fabric8.io/) starts, for example a database for code generation or integration tests.

## Why do parallel builds fail on container names or ports?

Builds that run at the same time on one Docker host share names and ports. Make both different per run, with a property that CI fills in:

```xml
<properties>
    <db.suffix></db.suffix>
    <db.port>5432</db.port>
</properties>
```

```xml
<image>
    <name>postgres:17</name>
    <alias>db${db.suffix}</alias>
    <run>
        <!-- use the alias as container name; the default is <image name>-<number> -->
        <containerNamePattern>%a</containerNamePattern>
        <ports>
            <port>${db.port}:5432</port>
        </ports>
    </run>
</image>
```

```shell
mvn verify "-Ddb.suffix=-42" "-Ddb.port=15432"
```

See [container names](https://dmp.fabric8.io/#container-name).

On Windows, a parallel build (`-T`) with this plugin failed with "All pipe instances are busy". Building without `-T` avoided it.

## Why is a container still running after my build?

The `stop` goal is bound to a later phase. A build that fails, or a command that ends before that phase, never reaches it. Find the leftover and remove only the containers that your own build started:

```shell
docker ps --filter "name=^db-42$"
docker rm -f db-42
```

The filter matches on a part of the name, so anchor it with `^` and `$`. Without a `containerNamePattern` the plugin uses the image name and a number: `"name=^postgres-[0-9]+$"`. That also finds the containers of other builds.

According to its documentation, the plugin can also stop the containers when Maven ends, failed or not: `-Ddocker.executeStopOnVMShutdown=true` (not tried).

_The plugin configuration was not run as written._

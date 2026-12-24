# Stale build output

## Why does the application fail at runtime after I swapped a dependency?

`target` can still hold classes generated for the old dependency. Frameworks that generate code at build time, such as Quarkus, can then fail on a bean or class of a library you already removed. Check that the dependency is really gone, then build clean:

```shell
mvn dependency:tree
mvn clean test
```

The same helps after two builds ran in the same folder at once, which can give `ClassNotFoundException` or CRC errors.

## Why is a restored file not recompiled?

The incremental build looks at timestamps. If you move a backup copy back over a changed source file (`mv File.java.bak File.java`), the source is older than the compiled class, so the changed class stays.

Copy the content instead, or update the timestamp:

```shell
touch src/main/java/demo/Price.java
```

```powershell
(Get-Item src/main/java/demo/Price.java).LastWriteTime = Get-Date
```

This matters when you break code on purpose to see a test fail, and then put it back.

_The examples on this page were not run as written._

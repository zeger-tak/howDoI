# Multi-module builds

## How do I build one module without stale or missing siblings?

Add `-am` (`--also-make`) to `-pl`:

```shell
mvn -pl service -am test
```

With `-pl` alone, Maven takes the other modules of your project from `~/.m2`. If they were never installed the build fails to resolve them. If an old snapshot is there, you get "cannot find symbol" or odd behaviour, because you compile against old code.

`-am` also applies to plugin goals run from the root. A goal that starts an application (such as a dev mode) then runs for the upstream modules too, so check that it does not start the wrong one.

## How do I run a single test with `-am`?

`-Dtest` applies to every module in the reactor, so an upstream module without a matching test fails with "No tests matching pattern". Allow that:

```shell
mvn -pl service -am test "-Dtest=PriceTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

A typo in the test name now passes too, so check that the number of tests run is not 0.

## Why does my build use code from another checkout?

All checkouts, git worktrees included, share one `~/.m2/repository`. A `mvn install` in one checkout replaces the snapshots the others use.

- In a temporary worktree, use `mvn verify` or `mvn test`, not `install`.
- Or give the checkout its own repository (it downloads everything again):

```shell
mvn verify "-Dmaven.repo.local=../m2-feature"
```

- If it already happened, rebuild from the right checkout with `-am`.

## Where do versions and plugin configuration go?

- Plugin versions, configuration and plugin `<dependencies>` go in `<pluginManagement>` of the parent, so modules only name the plugin.
- Modules with nearly the same `pom.xml` can move the shared dependencies and plugins to a common parent POM. That parent cannot depend on one of its own child modules: it gives a cycle.

See [Guide to working with multiple modules](https://maven.apache.org/guides/mini/guide-multiple-modules.html).

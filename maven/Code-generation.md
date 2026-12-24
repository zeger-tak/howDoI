# Code generation

## Why do custom openapi-generator templates only work in some modules?

The [openapi-generator-maven-plugin](https://github.com/OpenAPITools/openapi-generator/tree/master/modules/openapi-generator-maven-plugin) uses your templates only in the executions that point to them. An execution or module without that setting silently uses the built-in templates, so warnings you fixed come back there.

Set the template folder once in the parent's `<pluginManagement>`, so every execution inherits it:

```xml
<plugin>
    <groupId>org.openapitools</groupId>
    <artifactId>openapi-generator-maven-plugin</artifactId>
    <configuration>
        <templateDirectory>${maven.multiModuleProjectDirectory}/openapi-templates</templateDirectory>
    </configuration>
</plugin>
```

`maven.multiModuleProjectDirectory` is the nearest folder upwards with a `.mvn` folder in it. Without one it is the folder you start Maven in, and a build started inside a module fails with "Template directory ... does not exist". So create a `.mvn` folder in the root. Git does not track an empty folder; put a file in it, such as `maven.config`.

For templates on the classpath use `templateResourcePath`, which overrides `templateDirectory`.

Put only the templates you changed in the folder. Custom templates are useful to remove deprecation warnings, or to move `@Valid` onto the type argument (`List<@Valid Item>`) when Hibernate Validator warns with `HV000271`.

## Why does a shared plugin setting not reach one module?
A module that puts `combine.self="override"` on the plugin's `<configuration>` replaces the parent's configuration instead of
merging with it. Settings that are added to the parent later, such as custom templates, never reach that module.

When the override is deliberate, repeat the setting in that module:

```xml
<configuration combine.self="override">
    <templateDirectory>${maven.multiModuleProjectDirectory}/openapi-templates</templateDirectory>
    <!-- the module's own settings -->
</configuration>
```

See [plugin configuration inheritance](https://maven.apache.org/pom.html#Advanced_configuration_inheritance.3A_combine.children_and_combine.self).

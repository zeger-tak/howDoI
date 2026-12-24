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

For templates on the classpath use `templateResourcePath`, which overrides `templateDirectory`.

Put only the templates you changed in the folder. Custom templates are useful to remove deprecation warnings, or to move `@Valid` onto the type argument (`List<@Valid Item>`) when Hibernate Validator warns with `HV000271`.

_The examples on this page were not run as written._

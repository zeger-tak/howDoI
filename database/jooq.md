The examples use made-up names. The tenant and condition examples were run with jOOQ 3.21, the transaction example was not.

# Use one schema per tenant without leaking between tenants
jOOQ can rename the schema in the generated SQL with a [render mapping](https://www.jooq.org/doc/latest/manual/sql-building/dsl-context/custom-settings/settings-render-mapping/).
The `Settings` object holding that mapping is mutable and shared by everything that uses the same `DSLContext`
(see [thread safety](https://www.jooq.org/doc/latest/manual/sql-building/dsl-context/thread-safety/)). Setting the tenant on the
application-wide one makes queries read or write the wrong tenant without any error. That does not even need two requests at
the same time: jOOQ remembers a mapping it has used, so later tenants can keep getting the schema of the first one (seen in 3.21).

Copy the settings first, and keep one `DSLContext` per tenant:
```java
private final ConcurrentMap<String, DSLContext> byTenant = new ConcurrentHashMap<>();

DSLContext forTenant(String tenant) {
    return byTenant.computeIfAbsent(tenant, name -> {
        Settings settings = SettingsTools.clone(shared.settings())
            .withRenderSchema(true)
            .withRenderMapping(new RenderMapping().withSchemata(
                new MappedSchema().withInput("public").withOutput(name)));
        return shared.configuration().derive(settings).dsl();
    });
}
```

- Only pass in tenant names from configuration, never from user input, as each one stays in the map.
- A query on the shared `DSLContext` still goes to `public`. Make the method above the only way to get a context.
- Plain SQL strings are not mapped: a schema name written in them stays as it is.
- Check test code too: tests that build their own tenant context tend to copy the unsafe version.
- To test it, render queries for two tenants from two threads in a loop and assert the schema in the SQL.

# Prevent a half-written change
Without a surrounding transaction, every statement is committed on its own. When a parent and its children are written
in separate statements and one fails, the earlier ones stay. Put a
[transaction](https://www.jooq.org/doc/latest/manual/sql-execution/transaction-management/) around the whole unit of work,
either the one of your framework (`@Transactional`) or jOOQ's own:
```java
dsl.transaction(configuration -> {
    configuration.dsl().insertInto(AUTHOR).set(author).execute();
    configuration.dsl().insertInto(BOOK).set(book).execute();
});
```

# A filter added to a condition has no effect
`and(...)` and `or(...)` do not change the condition, they return a new one.
```java
condition.and(BOOK.ARCHIVED.isFalse());             // Does nothing
condition = condition.and(BOOK.ARCHIVED.isFalse()); // Filters
```
Watch for this when the filter limits what someone is allowed to see: the query still works, it just returns too much.

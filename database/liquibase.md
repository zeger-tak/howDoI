The examples use made-up names and were run with Liquibase 5.0 on PostgreSQL 17.

# Migrate one PostgreSQL schema per tenant
Run Liquibase once per schema. Without the settings below, objects or the `DATABASECHANGELOG` tables can end up in `public`.
```java
try (Statement statement = connection.createStatement()) {
    statement.execute("CREATE SCHEMA IF NOT EXISTS \"" + tenant + "\""); // Tenant names from configuration only
    statement.execute("SET search_path TO \"" + tenant + "\"");          // For raw SQL in changesets and preconditions
}
Database database = DatabaseFactory.getInstance()
    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
database.setDefaultSchemaName(tenant);   // Changes such as createTable
database.setLiquibaseSchemaName(tenant); // DATABASECHANGELOG and DATABASECHANGELOGLOCK
```

# Run a changeset only for some environments or tenants
Use a [context](https://docs.liquibase.com/concepts/changelogs/attributes/contexts.html), not a precondition.
```xml
<changeSet id="seed-demo-books" author="me" context="nonprod and tenant-a">
```
- A changeset skipped because of its context still runs later, once the context matches (for example for a new tenant).
- A [precondition](https://docs.liquibase.com/concepts/changelogs/preconditions.html) with `onFail="MARK_RAN"` records the
  changeset as executed, so it never runs, even when the condition becomes true later.
- A changeset without a context runs everywhere.
- When you pass no context at all, **every** changeset runs, also the ones that have a context.
- So let the application refuse to start on a missing or unknown environment name. `!prod` also matches a typo such as `prdo`.

# Change something in an already applied changeset
Don't. Add a new changeset. Editing an applied one gives a
[checksum](https://docs.liquibase.com/concepts/changelogs/changeset-checksums.html) error, or the change never reaches the
databases that already ran it. Editing is only safe when no database you care about has run it.

- The `context` and XML comments are not part of the checksum, so those can still be changed.
- Deleting a seed changeset does not delete the rows it inserted. Remove those with a new changeset.
- Check that a new changelog file is actually `include`d, otherwise it silently never runs.

# Add a NOT NULL constraint to a table with data
Fill the empty values in one changeset and add the constraint in a later one. Check that the source of the backfill
cannot itself be empty for old rows.
```xml
<changeSet id="backfill-book-title" author="me">
    <sql>UPDATE book SET title = isbn WHERE title IS NULL</sql>
</changeSet>
<changeSet id="book-title-not-null" author="me">
    <addNotNullConstraint tableName="book" columnName="title" columnDataType="varchar(200)"/>
</changeSet>
```

# Rewrite values that must stay unique
Normalising values (casing, format, version numbers) can turn two different rows into the same one. Stop with a clear message
before this changeset changes anything. Changesets that ran before it stay applied.
```xml
<changeSet id="lowercase-book-codes" author="me">
    <preConditions onFail="HALT" onFailMessage="Book codes collide when lowercased">
        <sqlCheck expectedResult="0">
            SELECT count(*) FROM (SELECT 1 FROM book GROUP BY lower(code) HAVING count(*) > 1) duplicates
        </sqlCheck>
    </preConditions>
    <sql>UPDATE book SET code = lower(code)</sql>
</changeSet>
```

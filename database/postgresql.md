The SQL was run on PostgreSQL 17 with made-up tables. The Java and Quarkus lines have not been run as written.

# Run the same count in every schema
[`query_to_xml`](https://www.postgresql.org/docs/current/functions-xml.html#FUNCTIONS-XML-MAPPING) runs a query built per
row, and `xpath` reads the result back. No function or `DO` block is needed, so this also works with read-only access.
```sql
SELECT t.table_schema,
       (xpath('/row/c/text()', query_to_xml(
           format('SELECT count(*) AS c FROM %I.book WHERE title IS NULL', t.table_schema),
           false, true, '')))[1]::text::bigint AS matches
FROM information_schema.tables t
WHERE t.table_name = 'book'
ORDER BY t.table_schema;
```

# Find what references a row before deleting it
Lists every foreign key to a table, its on-delete rule and the number of rows pointing at one row (here id 42).
It covers foreign keys of a single column.
```sql
SELECT c.conrelid::regclass AS referencing_table,
       a.attname            AS referencing_column,
       c.confdeltype        AS on_delete, -- a = no action, r = restrict, c = cascade, n = set null, d = set default
       (xpath('/row/c/text()', query_to_xml(
           format('SELECT count(*) AS c FROM %s WHERE %I = %L', c.conrelid::regclass, a.attname, 42),
           false, true, '')))[1]::text::bigint AS referencing_rows
FROM pg_constraint c
JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
WHERE c.contype = 'f'
  AND c.confrelid = 'library.author'::regclass;
```

# Insert a row only when it does not exist yet
"Select, then insert when absent" lets two concurrent requests (a double click, a redelivered message) both pass the check.
Let the database decide with [`ON CONFLICT`](https://www.postgresql.org/docs/current/sql-insert.html#SQL-ON-CONFLICT):
```sql
INSERT INTO loan (book_id, member_id)
VALUES (1, 2)
ON CONFLICT (book_id, member_id) DO NOTHING
RETURNING id; -- No row returned: it already existed
```
- The columns in `ON CONFLICT (...)` need a unique constraint or index on exactly those columns. Otherwise it fails only
  when executed, so test every such statement against a real database.
- The same applies to seed data: with `DO NOTHING`, a value changed by hand survives.

# Upsert without touching unchanged rows
`DO UPDATE` updates the row even when every value stays the same, which fires "last modified" triggers.
```sql
INSERT INTO author (code, name)
VALUES ('abc', 'New name')
ON CONFLICT (code) DO UPDATE
    SET name = excluded.name
    WHERE author.name IS DISTINCT FROM excluded.name;
```
- Do not set the conflict column or the creation date in the update part.
- When there is nothing to update besides those, use `DO NOTHING`.

# Use advisory locks
[Advisory locks](https://www.postgresql.org/docs/current/explicit-locking.html#ADVISORY-LOCKS) lock a number you choose.
```sql
BEGIN;
SELECT pg_advisory_xact_lock(hashtextextended('tenant_a.loan|42', 0));
-- Read and write
COMMIT; -- Releases the lock
```
- `hashtextextended` is not in the manual. Any function that gives the same `bigint` for the same key works.
- `pg_advisory_xact_lock` outside a transaction is released right after the statement, so it protects nothing and gives no
  error. Make the calling code require a transaction.
- Locks are shared by the whole database, not per schema. Put the schema in the key when each tenant has its own schema.

# A saved timestamp does not equal the original
PostgreSQL stores [microseconds](https://www.postgresql.org/docs/current/datatype-datetime.html), while a Java `Instant` can
have nanoseconds. The value is rounded to the nearest microsecond when stored, so the stored one can look slightly older or
newer than the original. Truncate when the value is created, before both storing and comparing it:
```java
Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
```

# Set the time zone when using a connection pool
Running `SET TIME ZONE` once at startup only changes the one connection that ran it. Configure it for every new connection,
for example in Quarkus:
```properties
quarkus.datasource.jdbc.new-connection-sql=SET TIME ZONE 'UTC'
```
With several datasources, set it for each of them (`quarkus.datasource."name".jdbc.new-connection-sql`). Do the same in the
test configuration if that defines its own datasources.

# A generated constraint or index name cannot be found
Names longer than 63 bytes are [truncated](https://www.postgresql.org/docs/current/sql-syntax-lexical.html#SQL-SYNTAX-IDENTIFIERS)
with only a notice. Naming conventions that join table and column names pass this limit easily, after which code that looks
for the full name (error handling, generated code, a later migration) does not match. Shorten the name yourself.

# Filter on two child rows with EXISTS
Conditions in `WHERE` on a joined table are all checked against the same joined row. Looking for authors with a novel and with
a Dutch book then misses an author who has an English novel and Dutch poetry, so the result is empty or too small:
```sql
SELECT a.id
FROM author a
LEFT JOIN book b ON b.author_id = a.id
WHERE b.genre = 'novel' AND b.language = 'nl'; -- One book must match both
```
Use one `EXISTS` subquery per filter:
```sql
SELECT a.id
FROM author a
WHERE EXISTS (SELECT 1 FROM book b WHERE b.author_id = a.id AND b.genre = 'novel')
  AND EXISTS (SELECT 1 FROM book b WHERE b.author_id = a.id AND b.language = 'nl');
```

# Index a list that is sorted on several columns
Give the composite index the same columns in the same order as the `ORDER BY`, and make sure the query really sorts like that
(see [indexes and ORDER BY](https://www.postgresql.org/docs/current/indexes-ordering.html)):
```sql
CREATE INDEX ON member (city, family_name, given_name);
-- ... ORDER BY city, family_name, given_name
```
While adding indexes, look for redundant ones. A unique constraint on `(library, member)` already has an index that serves lookups
on `library`, so a separate index on `library` is usually not worth it. One on `member` can be.

Check with [`EXPLAIN (ANALYZE)`](https://www.postgresql.org/docs/current/using-explain.html) on realistic data that the index is
used and helps.

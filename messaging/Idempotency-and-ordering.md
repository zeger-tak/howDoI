# Idempotency and ordering
Assume every message can arrive twice and in the wrong order.

The snippets illustrate the point and were not run as written.

## How do I keep redeliveries from repeating side effects?
Count unique ids instead of incrementing.

```java
processed.add(order.id());      // not: count++
int count = processed.size();
```

Write things that belong to the message and not to the attempt, such as a raw message log, only once:

```java
if (msg.metaData().deliveredCount() == 1) {
    rawMessageLog.store(msg);
}
```

This skips the record when the first delivery died before writing it. If that matters, use a unique key in the database instead.

## Why does old data overwrite newer data?
A message that is retried with a delay is delivered after later messages, unless the consumer has `MaxAckPending` 1 ([Acknowledgment](https://docs.nats.io/learn/jetstream/acknowledgment)). A retried update can overwrite a newer one, and a retried create can bring back something that was deleted.

- Store a version or "last modified" value from the sender with each record, and ignore messages that are older.
- Keep a marker for deleted records, so a late create does not restore them.
- Do not compare two different clocks. If the sender's timestamp is sometimes empty and you fall back to the time the broker received it, an old message that is sent again looks newer than it is.
- When you process a stored message again, "last one wins" is wrong for equal or missing timestamps. Break the tie with something stored at arrival, such as the stream sequence.

## Why is a timestamp different after storing and reading it back?
PostgreSQL stores [microseconds](https://www.postgresql.org/docs/current/datatype-datetime.html). A Java `Instant` can hold nanoseconds, so a value in memory can seem newer than the same value from the database. Truncate where you create it:

```java
Instant receivedAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
```

## A child arrived before its parent and now waits forever. Why?
The usual design stores the child as "waiting" and lets the parent wake up its waiting children after it commits. This loses the wake-up:

1. The child's transaction sees no parent and inserts a waiting row, not yet committed.
2. The parent commits and looks for waiting children. It does not see the row.
3. The child commits. Nobody will look again.

Fix:
- After its own commit, the child checks once more whether the parent is there.
- A scheduled job retries waiting rows whose parent exists. This also covers restarts and lost notifications.

Test it with two transactions that overlap on a real database.

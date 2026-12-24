# Keeping errors diagnosable

## Why is there no stack trace for this error?
Because only a message was logged. A catch-all that writes `Something went wrong` without the exception leaves nothing to work with.

```java
Log.error("Could not process the order", e);   // message and stack trace
Log.error("Could not process the order");      // message only
```
Do leave the stack trace out when the message of the exception can quote sensitive input, see [Logging sensitive data](Logging-sensitive-data.md).

## What do I lose when I shorten the logging of client errors?
A full `ERROR` stack trace for every bad request reads like a crash and hides real failures. Replacing it with a one-line `WARN` is fine, but the trace also held information the message does not. Keep this in the line:

- The type of the **cause**. A Jackson parse error wrapped in a `WebApplicationException` otherwise shows up as only `HTTP 400 Bad Request`.
- **All** constraint violations, not only the first. Cap the number.
- **Where it was thrown**, so you can tell apart several checks that reject with the same message, and can still place an exception whose message is `null`.

Log field names and types, not the rejected values.

Also check your alerts: one that counts `ERROR` lines no longer sees these.

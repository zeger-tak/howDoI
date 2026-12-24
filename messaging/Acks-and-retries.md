# Acks and retries with JetStream
The Java snippets use the [jnats](https://github.com/nats-io/nats.java) client. They illustrate the point and were not run as written.

[Acknowledgment](https://docs.nats.io/learn/jetstream/acknowledgment)

## When do I ack a message?
After the work is committed. A message that was acked is not delivered again, so acking first loses it when processing fails.

Keep everything after the commit outside the error handling of the processing. A failure there must not count the stored message as failed, or send it to the dead-letter queue on its last attempt.

```java
try {
    processInTransaction(msg);          // commits before it returns
} catch (Exception e) {
    retryOrDeadLetter(msg, e);
    return;
}
try {
    msg.ack();
} catch (Exception e) {
    log.warn("Ack failed, the message will be redelivered", e);
}
```

This only works when processing the same message twice is harmless, see [Idempotency and ordering](Idempotency-and-ordering.md).

## Do I retry or dead-letter a failed message?
- **Fails the same way every time** (unreadable body, failed validation, unknown reference data that will never appear): dead-letter at once. Retries only burn attempts. Watch the order of your `catch` blocks, so a general one does not swallow these.
- **Can succeed later** (database down, parent not there yet): `msg.nakWithDelay(delay)`, then dead-letter after the last attempt.
- **Publishing to the dead-letter queue fails**: nak, do not ack. This only helps while the server still redelivers: once `MaxDeliver` is reached, a nak does nothing. Leave `MaxDeliver` unlimited or set it higher than your own last attempt.

A timeout on an outgoing call is only proof that the call happened when the request was actually sent. In Java, `HttpConnectTimeoutException` is a subclass of `HttpTimeoutException` and never left the machine:

```java
try {
    client.send(request, BodyHandlers.discarding());
} catch (HttpConnectTimeoutException e) {
    throw e;                            // never sent: retry
} catch (HttpTimeoutException e) {
    log.info("Sent, no answer in time"); // accept only if the receiver finishes on its own
}
```

A gateway status such as 502 or 504 does not prove that the request arrived either. When in doubt, retry, provided the receiver can handle the same request twice.

## What may I put in the dead-letter message?
Keep the body unchanged, so the message can be processed again. Keep the body out of the failure reason: headers and exception messages end up in logs, dashboards and alerts. Parser exceptions [often quote the input](../observability/Logging-sensitive-data.md#why-does-a-failed-parse-put-user-data-in-my-log), so write your own reason text.

## Why does my consumer never start after a NATS hiccup?
Check the retry loop around the subscription. If `subscribe()` catches and logs its own exception, the caller sees success and stops retrying. Let the failure reach whoever retries.

```java
void subscribe() {
    try {
        startConsumer();
    } catch (Exception e) {
        throw new IllegalStateException("Subscribing failed", e); // do not only log
    }
}
```

## Should a listener failure fail the readiness check?
Usually not. When the same application also serves other traffic, one broken stream then takes every instance out of service. Report it with a metric or an alert instead.

## Why do all consumers stall when publishing is slow?
The publish happens while holding a lock, for example inside a `synchronized` block that also records progress. Every consumer
that reports progress then waits for the broker.

Decide under the lock, and publish after releasing it:

```java
List<Request> toSend;
synchronized (state) {
    toSend = state.takePending();
}
toSend.forEach(this::publishOrMarkPending);
```

- Keep a failed send pending, and let a scheduler retry it.
- If a "busy" flag says that someone is still working, clear it in the same locked block as the decision to stop.

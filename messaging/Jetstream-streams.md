# JetStream streams
The commands and snippets on this page illustrate the point and were not run as written.

## Why is my dead-letter stream rejected with error 10065?
`10065: subjects overlap with an existing stream`. Two streams may not capture the same subject.

A common cause: the main stream uses the `>` wildcard, and the dead-letter subject is the main subject plus a suffix.

```
Stream orders:      orders.>
Stream orders-dlq:  orders.>.dlq     <- not possible
                    orders.new.dlq   <- still captured by orders.>
                    dlq.orders       <- fine, outside the wildcard
```

Without `>`, `<subject>.dlq` is fine (`*` matches exactly one part, so `orders.*` does not capture `orders.new.dlq`). With `>`, pick a literal subject outside its root and keep the original subject in a message header.

A unit test that only compares strings does not find this. Create every stream, dead-letter streams included, against a real NATS server in an integration test.

## Can I change the retention policy of an existing stream?
Only between `Limits` and `Interest`. The documentation warns that going to `Interest` can also remove messages that are already stored. Changing to or from `WorkQueue` is refused:

```
stream configuration update can not change retention policy to/from workqueue
```

The alternative is to delete and recreate the stream. That drops the messages in it, so let the consumers finish first.

[Retention policies](https://docs.nats.io/learn/jetstream/retention-policies)

## What happens to my deduplication when a stream is recreated?
A new stream starts its sequence at 1. If you identify stored messages by `stream:sequence`, the new messages get ids you already have and are skipped as duplicates, without an error.

Before you delete a stream, remove the stored ids that belong to it, or add something to the id that changes on recreation. You can also create the new stream with a first sequence above the old last one (`firstSequence` in jnats).

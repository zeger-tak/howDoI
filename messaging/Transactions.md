# Transactions around messages
The snippets use Quarkus and Jakarta. They illustrate the point and were not run as written.

[Quarkus transaction guide](https://quarkus.io/guides/transaction)

## Why is nothing saved although I caught the exception?
A `RuntimeException` that leaves a `@Transactional` method marks the transaction for rollback, also when that method joined your transaction. Catching it afterwards does not undo the mark.

In Quarkus, an outer `@Transactional` method then rolls back and returns normally, without an exception. If you ack after it, the message is lost. `QuarkusTransaction.requiringNew()` does throw, because its commit fails.

```java
@Transactional
void handle(Order order) {
    try {
        stockService.reserve(order);    // @Transactional, throws
    } catch (IllegalStateException e) {
        // too late: nothing in this transaction can be committed anymore
    }
}
```

Let the exception through, return a result instead of throwing, or run the part that may fail in its own transaction.

## How do I publish a message only after the commit?
Fire a CDI event inside the transaction and observe it after success.

```java
void onStored(@Observes(during = TransactionPhase.AFTER_SUCCESS) OrderStored event) {
    publisher.publish(event.orderId());
}
```

The container catches and logs exceptions from a transactional observer ([CDI specification, 9.5](https://jakarta.ee/specifications/cdi/4.1/jakarta-cdi-spec-4.1.html)). The caller does not notice a failed publish, and the incoming message is still acked. When the publish may not get lost, you need a retry of your own, for example a stored "to be sent" record.

## How do I keep a record that must survive a rollback?
For example the raw message, for auditing. Write and commit it **before** you open the message transaction.

Starting a second transaction inside the first also survives a rollback, but holds two database connections per consumer thread. With many threads they can wait on each other for a connection.

```java
rawMessageLog.store(msg);                       // own transaction
QuarkusTransaction.requiringNew().run(() -> process(msg));
log.info("Processed");                          // after the commit, not inside the lambda
```

## Why is half of a failed message stored?
Without a transaction around the whole message, each write commits on its own, so the writes before the failure stay (see also [Prevent a half-written change](../database/jooq.md#prevent-a-half-written-change)). It can
also log "processed" before the data is committed.

Put all processing of one message in one transaction, and ack and log only after the commit, as in the example above. A record
that must survive a rollback is written before that transaction. See also [When do I ack a message?](Acks-and-retries.md#when-do-i-ack-a-message)

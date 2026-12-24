# Rebuilding data from stored events
These points come from a proof of concept with tests. They have not been used in production.

## What do I replay?
The event that currently determines each record, not the one that arrived last. With out-of-order delivery those differ.

Replaying only that event is enough when every event carries the whole state. When an event adds to earlier ones, replay them all.

Check dependencies too: a parent that was deleted after its child was stored can leave the child waiting during a rebuild.

## How do I make a rebuild survive an interruption?
A rebuild that first deletes and then replays can stop halfway. Record that it started before it deletes anything, and record the last replayed event. The next run continues from there without deleting again.

## What must not happen during a rebuild?
Nothing may leave the database: no published messages, no calls to other systems. After-commit observers fire during a replay as well, so they need to know that a rebuild is running.

## What makes a replay give the same result?
- Date the rows with the event time, not with `now()`.
- Use upserts, and make deletes safe to repeat.
- Do not call services while mapping an event.

A test that replays everything twice and compares the rows finds mistakes here.

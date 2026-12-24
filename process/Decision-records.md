# Decision records

## What do I do with old decision records?
An [Architecture Decision Record](https://adr.github.io/) describes a decision at a date. Readers, people and tools alike, easily take it as a description of how things are now, also when the code has moved on.

One way to deal with that is to retire them:

1. Move every rule that still holds to the living documentation of the part it is about.
2. Keep the reason, or the rejected alternative, only if someone could plausibly undo the choice or try the alternative again.
3. Put the rest of the history in the pull request that removes the record.

Check each statement against the code while doing so (see [planning a change](Planning-a-change.md)).

This is a trade-off. The usual ADR practice keeps every record and marks old ones as superseded, which preserves the history where it is easy to find. That works as long as the records are kept up to date and readers check the status.

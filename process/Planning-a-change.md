# Planning a change

## How do I avoid building something that gets rejected as a whole?
Agree on the direction before you build. For a change that takes several pull requests, or that builds on someone else's unfinished work, first share a short note or a draft pull request with:

* the problem,
* the chosen approach and the one you rejected,
* the slices you expect (see [slicing pull requests](Slicing-pull-requests.md)).

An objection to the approach costs a minute on a note, and a rewrite on finished code. The effect of this was not measured.

## How do I plan a rewrite or removal of documentation?
Do not rewrite from memory or from the old text alone.

1. List every statement in the old documents.
2. Check each one against the code on `main`.
3. Give each an outcome: kept, moved (where to) or dropped (why).
4. Put that table in the pull request.

This finds outdated version numbers and half-true claims, and the reviewer can see that nothing got lost by accident.

| Statement | Checked against | Outcome |
|-----------|-----------------|---------|
| "Orders expire after 30 days" | expiry job: 14 days | corrected and kept |
| "We chose library X for speed" | library is no longer used | dropped |
| "Never call the payment service inside a transaction" | still true | moved to the payment module's docs |

# Keeping track of plans

For written plans of larger pieces of work, such as the ones an AI coding assistant saves.

## How do I know which plans are still open?
If you have to open each file to know whether it is finished, give every plan a status that is visible from outside. Use folders:

| Folder | Means |
|---|---|
| `active/` | being worked on |
| `waiting/` | parked; the plan says on what |
| `done/` | finished |
| `dropped/` | abandoned or replaced; the plan says by what |

A script can then generate one index with the title, progress and next step of every plan.

Moving a file breaks links to it. Let the script report links that no longer exist.

## How do I see how far a plan is?
Put a progress block right under the title, and leave the text of the plan as it was approved:
```markdown
# Move the settings to the new format

## Progress
_Updated 2026-01-15_
**Next:** convert the test settings
- [x] 1. Read both formats (commit 1a2b3c4)
- [ ] 2. Convert the test settings
- [ ] 3. Remove the old format
```
Tick a step only when you can point at evidence: a commit, a pull request or a date.

## How do I keep that up to date?
Two things, because either one alone misses changes:
- Update the block at the moment a step is finished or a decision changes the plan, not at the end of the day.
- Now and then, check the open plans against the branches and pull requests. Work done by someone else, or in another session, does not tick itself.

If the assistant maintains the plans, put these rules in its instructions, so that you do not have to ask every time.

## How does a new session find out that there is already a plan?
It does not by itself: you ask about a ticket, and the assistant does not know a plan exists for it. A hook that runs on every prompt can tell it. In Claude Code that is a [`UserPromptSubmit` hook](https://code.claude.com/docs/en/hooks#userpromptsubmit).

- Match ticket numbers or plan file names in the prompt against the generated index.
- Add the status, progress and next step of each match.
- For a match on a ticket number, show open plans only.

For what such a hook should skip, see [Give Claude context only when it is relevant](../claude-code/hooks.md#give-claude-context-only-when-it-is-relevant).

The limit: a plan with stale text still comes up, so this does not replace keeping the plans up to date.

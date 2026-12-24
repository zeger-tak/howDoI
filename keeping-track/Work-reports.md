# Writing a report of your own work

## How do I write a weekly report without reconstructing the week from memory?
Let a script collect the facts and only judge them yourself:
- pull requests you authored and reviewed
- your commits
- meetings
- what was still open last week

```bash
gh search prs --author=@me --updated=">=2026-01-12" --limit 200 --json repository,number,title,state
gh search prs --reviewed-by=@me --updated=">=2026-01-12" --limit 200 --json repository,number,title,state
git log --exclude=refs/stash --all --since="1 week ago" --author="$(git config user.email)" --oneline    # Per repository
```
Without `--limit`, `gh` returns at most 30 results.

Keep your judgement (labels, notes, what is still open) in a data file next to the report, so that the script can run again without losing it. If an AI assistant makes the report, let it run a fixed script, instead of writing a new one every week.

## How do I make it readable a week later?
A report full of pull request numbers is hard to follow, also for yourself. What is being tried now, not proven yet, is a short part on top that can be read on its own:

- **In one line:** what kind of week it was and the main result
- **Done:** what is different now, and for whom
- **In progress:** where it stands
- **Needs attention:** what waits on whom

Say what changed, not what was merged. The details stay below it as evidence.

## How do I ask (or answer) "what happened to this?"
A title or a date is not enough to remember a mail or a chat. Give with each question:
- who and when
- what was asked, in one line
- what you did afterwards

Close the obvious ones, such as a plain "thanks", without asking, and list them so that the choice can be undone.

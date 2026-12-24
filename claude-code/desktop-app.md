# Desktop app

Documentation: [Desktop](https://code.claude.com/docs/en/desktop). This page describes the app as it was in December 2026.

## When can I archive a session?
When no work is left in it. If it waits on something, first write down what, in the plan or the to-do list: an archived session is easy to forget.

The conversation stays, and you can bring the session back from the archived list. The worktree may not stay:

- Commit first. The branch and its commits stay when the worktree is removed.
- Copy ignored files that you still need, such as `.env`, out of the worktree. They do not count as changes and [can be deleted with it](https://code.claude.com/docs/en/desktop#keep-uncommitted-changes-when-a-session-is-archived).
- A worktree that was left behind had a detached HEAD. Check out the branch before you work there again:

```bash
git worktree list          # shows (detached HEAD)
git switch my-feature      # inside that worktree
```

Archiving a session can also archive the sessions it started, when those are finished or share its worktree. Detach one first if it has to stay. This comes from the app's own description of the action, not from a test.

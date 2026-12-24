# Parking work and picking it up again

## How do I stop halfway and continue later?
Write a hand-off for someone who knows the code, but not what you did today. Put it with the plan, and replace the previous one.

```markdown
### Hand-off
_2026-01-15_
**State:** branch, last commit, pushed or not, pull request, uncommitted files
**Decisions:** what was decided and why
**Open:** unanswered questions, and who you are waiting for
**Gotchas:** what failed and what fixed it
**Next:** the first concrete step
**Check:** how to tell that the step worked
```
Decisions and gotchas cost the most to rediscover. Leave out what you can read from git.

When picking up, first verify that the state still holds (branch, commits, pull request). Someone may have moved on in the meantime.

With an AI assistant this is also a reason to start a fresh session instead of returning to a long one: the hand-off is what it needs to know.

## How do I know whether anything is left?
Go through these before you close something:
1. What did I set out to do, or what was asked? Per item: done, partly, not done or waiting on someone.
2. Is there uncommitted or unpushed work? See [Leftover-work.md](Leftover-work.md).
3. Is a pull request still open?
4. Did I promise a follow-up?
5. Is something still running, such as a server or a container?

End with one of three answers: nothing left, waiting on someone (name who and what), or work left.

## When can I work on parts of a plan at the same time?
Only when the parts do not need each other's result and do not touch the same files. Then:
- Give each part its own [worktree](https://git-scm.com/docs/git-worktree) and branch.
- Commit with explicit paths.
- Be careful with `git stash`: all worktrees share one stash.
- Write one hand-off per part.

How much time this saves was not measured.

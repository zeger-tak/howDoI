# How do I delete a merged branch that other pull requests are stacked on?
Deleting the branch with `git push origin --delete`, for example from a cleanup script, can close the open pull requests that use it as base, and reopening them can fail.
Check first, and change the base of those pull requests before deleting:
```bash
gh pr list --state open --base my-base-branch
gh pr edit <number> --base main
```

# How do I rebase a whole stack after its base was squash merged or rewritten?
Git does not recognise the old commits, so tell it where your own commits start: `<old-base>` is the last commit that is already merged.
```bash
git checkout top-branch
git tag old-tip                                            # Keep a way back
git rebase --onto origin/main <old-base> --update-refs     # Also moves the branches in between
git range-diff <old-base>..old-tip origin/main..top-branch # Check that the commits did not change
```
`--update-refs` skips branches that are checked out in another worktree. Run `git checkout --detach` in those worktrees first.

If the same conflicts keep coming back, `git config rerere.enabled true` replays your earlier resolutions.

See [git rebase](https://git-scm.com/docs/git-rebase).

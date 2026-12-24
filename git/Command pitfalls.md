# Why does `git grep` say `must come before non-option arguments` or `unable to resolve revision`?
Options go before the pattern:
```bash
git grep -i -A4 "pattern"
```

# Why does `git rev-parse --short A B` say `Needed a single revision`?
`--short` implies `--verify`, which accepts one revision. Run it once per revision.

# How do I see the code as it was before a merged pull request?
`git merge-base <base> <head>` only helps while the pull request is open. After a merge commit, it returns the head of the pull request itself.

| Merged with | State before the merge |
|---|---|
| Merge commit or squash | `<merge-commit>^1` |
| Rebase | The parent of the first commit of the pull request on the base branch |

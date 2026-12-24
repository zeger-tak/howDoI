# Git with Claude Code

## Claude committed files I had staged myself
`git commit` takes everything in the index, including what you staged earlier. Ask in your `CLAUDE.md` to commit with an explicit list of files:

```bash
git commit -m "Fix rounding of totals" -- src/Total.java src/TotalTest.java
```

New files need a `git add` first. Note that this commits the whole current content of the listed files, also the parts you had not staged.

## Stop Claude from doing risky things with git
See the [permission rules](permissions.md).

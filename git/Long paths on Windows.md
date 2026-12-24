# How do I fix `Filename too long` on Windows?
A clone, checkout or `git worktree add` fails halfway with:
```
error: unable to create file ...: Filename too long
fatal: Could not reset index file to revision 'HEAD'.
```
Allow Git to use long paths:
```bash
git config --global core.longpaths true
```
Or for a single command: `git -c core.longpaths=true worktree add ../my-feature`.

A short root folder for your repositories and worktrees also helps.

# How do I delete the leftovers?
`git worktree remove` can fail for the same reason. Use `git -c core.longpaths=true worktree remove ../my-feature`. If an earlier attempt already failed, Git no longer knows the worktree. Then use PowerShell, and prefix the full path with `\\?\`:
```powershell
Remove-Item -Recurse -Force -LiteralPath '\\?\C:\path\to\leftover'
git worktree prune
```

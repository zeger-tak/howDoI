# Why does my project not build or start in a new worktree?
A new worktree only contains tracked files. Ignored files, such as `.env` files, keystores and local configuration, have to be copied from the main checkout.

Also think about what worktrees share:
- Docker Compose takes its project name from the folder, but fixed container names and ports still collide.
- Caches outside the repository, such as `~/.m2`, are shared. See [Why does my build use code from another checkout?](../maven/Multi-module-builds.md#why-does-my-build-use-code-from-another-checkout)

# Why can I not check out a branch?
```
fatal: 'my-branch' is already used by worktree at '...'
```
A branch can only be checked out in one worktree. Find it with `git worktree list`, then work in that folder or run `git checkout --detach` there.
Note that `git branch` marks such a branch with `+`, which can break scripts that read its output.

# Why can a worktree not be removed on Windows?
An IDE, terminal or Docker mount that still uses the folder gives `Permission denied`.
Git may already have unregistered the worktree, so a second attempt says `is not a working tree`.
Close whatever uses the folder, delete the folder, and clean up:
```bash
git worktree prune
```
`git worktree remove --force` is needed when the worktree has modified or untracked files. Check first that you do not need them.

See [git worktree](https://git-scm.com/docs/git-worktree).

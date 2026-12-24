# Why does my new branch track `main`?
A branch created from a remote branch gets that branch as its upstream. All of these set the upstream to `origin/main`:
```bash
git switch -c my-feature origin/main
git checkout -b my-feature origin/main
git worktree add -b my-feature ../my-feature origin/main
```
Depending on `push.default` and the tool used, a push can then end up on `main`.

# How do I prevent it?
```bash
git config --global branch.autoSetupMerge simple   # Only set an upstream if the branch names are equal
git config --global push.default simple
git config --global push.autoSetupRemote true      # The first push creates and links the remote branch
```

# How do I check and repair an existing branch?
```bash
git rev-parse --abbrev-ref "@{u}"    # origin/main is wrong; "no upstream configured" is fine for a new branch
git branch --unset-upstream          # Only when it is wrong
```

See [git config](https://git-scm.com/docs/git-config).

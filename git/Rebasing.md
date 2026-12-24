# How do I squash fixup commits without moving to a newer `main`?
`git rebase -i --autosquash origin/main` also moves your branch onto the latest `main`.
To only squash, keep the current base:
```bash
git rebase --keep-base --autosquash origin/main
```
Without `-i` this needs Git 2.44 or newer.

See [git rebase](https://git-scm.com/docs/git-rebase).

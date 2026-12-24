# Finding forgotten work

## Which work only exists on my machine?
Using Git Bash or on Linux, from the folder that holds your repositories:
```bash
for repo in */; do
  [ -e "$repo.git" ] || continue
  echo "== $repo"
  git -C "$repo" log --branches --not --remotes --oneline    # Commits that are on no remote
  git -C "$repo" stash list
  git -C "$repo" worktree list --porcelain | sed -n 's/^worktree //p' |
    while read -r tree; do
      echo "-- $tree"
      git -C "$tree" status --short                          # Uncommitted and untracked files
      git -C "$tree" log HEAD --not --branches --remotes --oneline    # Commits on no branch (detached HEAD)
    done
done
```
The script compares with your last fetch. Run `git fetch --all --prune` in a repository first if that was a while ago.

A branch that was squash merged or rebased still shows its old commits here. Check its pull request before you push or delete it.

## Which local branches lost their remote branch?
```bash
git fetch --prune
git branch -vv | grep ': gone]'
```
To delete merged branches, see [Cleanup](../git/Cleanup.md).

## Which of my pull requests are still open?
Across all repositories, with the [GitHub CLI](https://cli.github.com/manual/gh_search_prs):
```bash
gh search prs --author=@me --state=open
gh search prs --review-requested=@me --state=open    # Waiting for my review
```

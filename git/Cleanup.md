# Remove local branches that have been merged into main
Using git bash or on linux:
```bash
git checkout main
git pull
git branch --merged main --format='%(refname:short)' | grep -vx main | xargs git branch -d   # Remove local branches that have been merged into main
```

# Remove remote branches that have been merged into main
This can close open pull requests that are stacked on one of these branches. Check first, see [Stacked branches](Stacked%20branches.md).

Using git bash or on linux:
```bash
git checkout main
git pull
git fetch --prune                 # Prune deleted remote branches
git branch -r --merged main | grep -v "main" | sed 's/origin\///' | xargs -I {} git push origin --delete {} # Delete merged remote branches except main
```

# Branch is accidentally linked to a remote branch
```bash
git branch --unset-upstream # Unlink the branch from the remote branch
```

# Find branches that have not been pushed to the remote
```bash
git branch -vv
```

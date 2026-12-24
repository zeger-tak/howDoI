# How do I commit an executable script from Windows?
On Windows `core.filemode` is `false`, so a new script is committed as not executable (`100644`).
Set the bit when adding the file:
```bash
git add --chmod=+x script.sh
# For a file that is already tracked
git update-index --chmod=+x script.sh
```
Verify that the mode is `100755`:
```bash
git ls-files -s script.sh
```

See [git add](https://git-scm.com/docs/git-add).

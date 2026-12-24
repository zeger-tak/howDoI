# Why does my scripted edit not match, or change the whole file?
With `core.autocrlf=true` (the usual Windows setup) the files in your working tree can have CRLF line endings.
- A multi-line regex that expects `\n` can silently match nothing. Use `\r?\n`.
- `sed -i` in Git Bash can write the file back with LF endings. If the file was committed with CRLF, the whole file then shows as changed.

After a scripted edit, check that only the intended lines changed:
```bash
git diff --stat
```
The warning `LF will be replaced by CRLF` is harmless.

# How do I keep shell scripts runnable when they are checked out on Windows?
Force LF in `.gitattributes`, because Linux, and so a container, can not run scripts with CRLF line endings. Git Bash can, so testing there does not show the problem:
```
*.sh text eol=lf
```
For files that are already committed, run `git add --renormalize .` and commit. That does not change the files in your working tree, so check each script out again:
```bash
rm script.sh
git checkout -- script.sh
```

See [gitattributes](https://git-scm.com/docs/gitattributes).

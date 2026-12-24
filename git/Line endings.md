# Why does my scripted edit not match, or change the whole file?
With `core.autocrlf=true` (the usual Windows setup) the files in your working tree can have CRLF line endings.
- A multi-line regex that expects `\n` can silently match nothing. Use `\r?\n`.
- `sed -i` in Git Bash can write the file back with LF endings.

After a scripted edit, check that only the intended lines changed:
```bash
git diff --stat
```
The warning `LF will be replaced by CRLF` is harmless.

# How do I keep shell scripts runnable when they are checked out on Windows?
Force LF in `.gitattributes`, because bash and containers can not run scripts with CRLF line endings:
```
*.sh text eol=lf
```
For files that are already committed, run `git add --renormalize .`

See [gitattributes](https://git-scm.com/docs/gitattributes).

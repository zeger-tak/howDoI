# Why does `git show origin/main:.some-file` fail in Git Bash?
```
fatal: ambiguous argument 'origin\main;.some-file': unknown revision or path not in the working tree.
```
Git Bash mistakes the argument for a list of Unix paths and converts it to Windows paths.
Switch the conversion off for that command:
```bash
MSYS_NO_PATHCONV=1 git show origin/main:.some-file
```

# Where else does this happen?
Any argument that looks like a path to Git Bash, for example:
- `gh api /repos/...` fails with `invalid API endpoint: "C:/Program Files/Git/repos/..."`. Leave out the leading slash.
- Paths inside a container passed to `docker`.

See [MSYS2 path conversion](https://www.msys2.org/docs/filesystem-paths/). `MSYS_NO_PATHCONV` is the variable of Git for Windows, MSYS2 itself uses `MSYS2_ARG_CONV_EXCL`.

# Local development on Windows: Git Bash

Traps that mostly hit Claude Code sessions, because they write many one-off shell commands.

## `python` opens the Microsoft Store
`Python was not found; run without arguments to install from the Microsoft Store` means `python` resolves to a Windows alias, not to Python. Inside a pipe or before `|| echo` this is easy to miss.

```bash
which python       # .../AppData/Local/Microsoft/WindowsApps/python is an alias
python --version   # prints the message above when no Python is behind it
```
Install Python, or put an installed one earlier on `PATH`. The aliases are in Settings > Apps > Advanced app settings > App execution aliases; keep them on when you use the Python install manager. See [Python on Windows](https://docs.python.org/3/using/windows.html).

## A file written to `/tmp` is not found by another program
`/tmp` and `/c/...` are Git Bash paths. They are translated in arguments and environment variables, but not inside a script, a heredoc or PowerShell, and only sometimes in `node -e` code. Untranslated, `/tmp/x.json` becomes `C:\tmp\x.json`.

```bash
out="$(cygpath -m /tmp/x.json)"   # C:/Users/<you>/AppData/Local/Temp/x.json
```
Use that, or a `C:/...` path, inside code. See [cygpath](https://cygwin.com/cygwin-ug-net/cygpath.html).

## An argument starting with `/` turns into `C:/Program Files/Git/...`
Git Bash rewrites arguments that look like Unix paths. This breaks container paths in `docker` commands, API routes and values such as `/opt/key.p12`.

```bash
MSYS_NO_PATHCONV=1 docker run --rm -v C:/work:/data alpine ls /data
```
Set it per command: other programs may rely on the conversion. For `git show` and `gh api`, see [Git Bash path conversion](../../git/Git%20Bash%20path%20conversion.md).

## Backslashes disappear from a path
Unquoted, `cd C:\work\project` becomes `C:workproject`. Use forward slashes or single quotes.

```bash
cd C:/work/project
cd 'C:\work\project'
```

## Stopping a background process
`$!` is the Git Bash process id, not the Windows one.

```bash
winpid=$(cat /proc/$!/winpid)
taskkill //F //T //PID "$winpid"   # //T also stops child processes
```
The double slash keeps Git Bash from reading `/F` as a path.

A server started through a wrapper (Vite, Quarkus dev mode) can keep listening after the parent is stopped. Find it by its port:
```bash
netstat -ano | grep LISTENING | grep ':5173 '   # the last column is the process id
```
See [taskkill](https://learn.microsoft.com/en-us/windows-server/administration/windows-commands/taskkill).

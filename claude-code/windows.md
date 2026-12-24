# Claude Code on Windows

## A long command fails before it starts
Commands of several thousand characters, mostly heredocs, fail on Windows: `unexpected EOF while looking for matching`, or a message that the command is too long to hand to the shell. Ask Claude to write the text to a file and run a short command. See the [error reference](https://code.claude.com/docs/en/errors).

## "Python was not found ... Microsoft Store"
`python` resolves to a Windows alias. Turn it off in Settings > Apps > Advanced app settings > App execution aliases, or put a real Python earlier on `PATH`.

## A command succeeds but reports an error in PowerShell 5.1
`2>&1` on a program turns each stderr line into a `NativeCommandError`. Leave the redirect out.

## Git Bash changes paths
An argument that starts with `/` is turned into `C:/Program Files/Git/...`, which breaks container paths in `docker` commands. Set this for that one command, not globally, because other programs may need the conversion:

```bash
MSYS_NO_PATHCONV=1 docker run --rm alpine ls /etc
```

Inside inline scripts, write `C:/...` instead of `/c/...`.

## `git worktree add` fails with "Filename too long"
The target folder is too deep, for example a temporary folder. Use a short path. Git's `core.longpaths` setting may also help, I have not tried it.

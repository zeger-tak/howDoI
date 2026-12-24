# Claude Code on Windows

## A long command fails before it starts
Commands of several thousand characters, mostly heredocs, fail on Windows: `unexpected EOF while looking for matching`, or a message that the command is too long to hand to the shell. Ask Claude to write the text to a file and run a short command. The [error reference](https://code.claude.com/docs/en/errors) lists the PowerShell message; the Git Bash one is my own experience.

## Problems with the shell itself
See [Git Bash](local-development-windows/Git-Bash.md) and [PowerShell 5.1](local-development-windows/PowerShell-5.1.md).

## `git worktree add` fails with "Filename too long"
See [Long paths on Windows](../git/Long%20paths%20on%20Windows.md).

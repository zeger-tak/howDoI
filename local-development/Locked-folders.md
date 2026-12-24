# A folder cannot be deleted on Windows

`The process cannot access the file because it is being used by another process` or `Device or resource busy`: some process still holds the folder, and no other delete command will help.

- Leave the folder in your own shells (`cd` elsewhere).
- Close the IDE that has the project open.
- Stop servers or builds that were started from it.
- Stop containers that mount it.

For a git worktree, see also [Worktrees](../git/Worktrees.md).

To find which process holds it, run Sysinternals [Handle](https://learn.microsoft.com/en-us/sysinternals/downloads/handle) in a terminal opened as administrator (not tried):
```powershell
handle.exe C:\work\project
```

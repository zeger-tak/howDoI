# Skills

Documentation: [Skills](https://code.claude.com/docs/en/skills)

## The skills of another repository are not available
Claude Code loads project skills from `.claude/skills` in the folder you start in and its parents, up to the root of the repository. Skills in a subfolder only appear once Claude reads or edits a file there.

When you start sessions in a folder that holds several repositories, link their skills into its `.claude/skills`. On Windows a directory junction needs no administrator rights:

```powershell
New-Item -ItemType Junction -Path .claude\skills\release -Target .\api\.claude\skills\release
```

A `SessionStart` [hook](hooks.md) can run a script that keeps the links up to date. A skill added that way was available from the next session. To have it in the same session, the script can print `{"hookSpecificOutput": {"hookEventName": "SessionStart", "reloadSkills": true}}` ([documented](https://code.claude.com/docs/en/hooks#reload-skills-that-a-hook-installs), not tried).

- The documentation mentions symlinks, not junctions. Junctions worked for me.
- Relative paths in a linked skill still refer to its own repository. Say so in the `CLAUDE.md` of the start folder.

## A skill that only I can start
```yaml
---
name: cleanup-comments
description: Check comments against the code and clean them up after approval.
disable-model-invocation: true
---
```

The description then stays out of the context, and the skill only runs when you type `/cleanup-comments`.

The other side: Claude cannot start it either, so another skill or a review cannot use it. Do not expect a large saving: in my case, hiding a set of report skills would have saved about 2k of 80k tokens.

## A skill needs a token
Do not let the token appear in a command line or in the chat: both end up in the transcript. Keep it in the credential store of your OS, set it with a script that asks for it with hidden input, and pass it to programs on stdin.

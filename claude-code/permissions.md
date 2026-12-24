# Permissions

Documentation: [Permissions](https://code.claude.com/docs/en/permissions)

## Claude still runs a command I thought I had blocked
Rules match the text of the command, per tool. Two gaps to close:

- `Bash` and `PowerShell` are separate tools. A rule for one does not cover the other.
- `git -C <folder> reset --hard` is not matched by a rule for `git reset --hard`.

```json
{
  "permissions": {
    "deny": [
      "Bash(gh pr merge*)",
      "PowerShell(gh pr merge*)"
    ],
    "ask": [
      "Bash(git reset --hard*)",
      "Bash(git -C * reset --hard*)",
      "PowerShell(git reset --hard*)",
      "PowerShell(git -C * reset --hard*)"
    ]
  }
}
```

- `deny` wins over `ask`, and `ask` wins over `allow`. A more specific rule does not change that order.
- Compound commands (`a && b`) are checked per part.
- This is not a security boundary: the same program can be started with other words, for example from a script. Use it to prevent mistakes.

## Auto mode blocks a step that I want
Say in the chat which action you allow, with its target: "force-push my feature branch `fix/rounding`" counts, "clean up the repository" does not. A retry without that stays blocked. You can also approve it in `/permissions` under "Recently blocked". A `deny` rule is not lifted this way.

See [permission modes](https://code.claude.com/docs/en/permission-modes).

## Can I approve every change Claude makes to its memory?
Yes, with an `ask` rule on the [memory](https://code.claude.com/docs/en/memory) folders:

```json
{
  "permissions": {
    "ask": ["Edit(~/.claude/projects/**/memory/**)"]
  }
}
```

I used this rule, together with a `PreToolUse` hook that also matched shell commands. It worked, but it interrupted too much.
After about two months I removed both, and now check the memory by hand now and then.

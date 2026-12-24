# Hooks

Documentation: [Hooks](https://code.claude.com/docs/en/hooks)

A hook is a command that Claude Code runs at a fixed moment. It gets JSON on stdin, and can add text to Claude's context by printing `hookSpecificOutput.additionalContext`.

## Run my own check after a built-in skill
In my experience, a built-in skill such as `code-review` does not consult your other skills. A hook can tell Claude to do so: `PostToolUse` on the `Skill` tool covers a review that Claude starts, `UserPromptExpansion` one that you type.

In `settings.json`:

```json
{
  "hooks": {
    "PostToolUse": [
      {
        "matcher": "Skill",
        "hooks": [
          { "type": "command", "command": "powershell -NoProfile -ExecutionPolicy Bypass -File C:/tools/after-review.ps1" }
        ]
      }
    ],
    "UserPromptExpansion": [
      {
        "matcher": "code-review|review",
        "hooks": [
          { "type": "command", "command": "powershell -NoProfile -ExecutionPolicy Bypass -File C:/tools/after-review.ps1" }
        ]
      }
    ]
  }
}
```

`after-review.ps1`:

```powershell
try { $payload = [Console]::In.ReadToEnd() | ConvertFrom-Json } catch { exit 0 }
$name = if ($payload.hook_event_name -eq 'UserPromptExpansion') { $payload.command_name } else { $payload.tool_input.skill }
if ([string]$name -notmatch '(^|:)(code-review|review)$') { exit 0 }
@{ hookSpecificOutput = @{
    hookEventName     = $payload.hook_event_name
    additionalContext = 'When the findings of this review are in, also run the checklist skill on the same change.'
} } | ConvertTo-Json -Depth 4 -Compress
```

The `tool_input.skill` field is not documented. It worked for me; if it stops working, log the stdin of the hook to see what arrives. The `UserPromptExpansion` part follows the documentation; I only ran the script with sample input.

## Give Claude context only when it is relevant
Instead of a long section in `CLAUDE.md`, use a `UserPromptSubmit` hook that looks at the prompt (`prompt` in the JSON) and prints only when something matches, such as a ticket number or a file name.

- Exit silently when nothing matches, and also when the script itself fails.
- This event also fires for messages that are not yours, such as reports from subagents. Skip those if they would match by accident.

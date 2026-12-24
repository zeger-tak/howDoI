# Settings

Documentation: [Settings reference](https://code.claude.com/docs/en/settings-reference)

## My old sessions are gone
Claude Code removes transcripts after `cleanupPeriodDays`, by default 30. Sessions from the desktop app are normally kept (since v2.1.248). To keep the others longer, in `~/.claude/settings.json`:

```json
{
  "cleanupPeriodDays": 365
}
```

The minimum is 1. The setting also covers other session files, such as plans, so copy what you want to keep for good to a place of your own. See [what is cleaned up](https://code.claude.com/docs/en/claude-directory#cleaned-up-automatically).

## Related
- [Archiving sessions in the desktop app](desktop-app.md)
- [Auto-compact comes later than expected](context-and-cost.md)
- [Permission rules](permissions.md)

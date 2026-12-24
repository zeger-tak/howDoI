# Instructions: CLAUDE.md and friends

Documentation: [Memory](https://code.claude.com/docs/en/memory), [Best practices](https://code.claude.com/docs/en/best-practices)

## Claude ignores a line in my CLAUDE.md
`CLAUDE.md` is context, not enforced configuration. Adding "IMPORTANT" probably will not fix it.

| You want | Use |
|---|---|
| Guidance Claude should weigh | `CLAUDE.md`, short and concrete (aim below 200 lines) |
| Something that must happen at a fixed moment | a [hook](hooks.md) |
| Something that must never happen | a [deny rule](permissions.md) |

Leave out what Claude can find by reading the code.

## The same correction keeps coming back
Check where the rule lives. Auto memory stays on your machine: reviews in CI, other tools and your teammates never see it. A convention that others must follow belongs in the repository, in `CLAUDE.md` or its contributing docs.

## The rule is written down, and Claude still copies the old style
Example: the instructions say not to write comments that repeat the code, but the code base is full of them.

Existing code pulls a model's output towards itself. When completing code with a known bug, models often [reproduce the bug](https://arxiv.org/abs/2503.11082). That this also beats a written instruction is my own experience: I found no study that tests it, and coding agents [generally do follow their context files](https://www.infoq.com/news/2026/03/agents-context-file-value-review/).

So clean up the examples too, not only the instruction. An agent can do that:
1. Pick one module or folder.
2. Let it check every comment against the code and report: repeats the code, out of date, wrong, or explains a decision.
3. Approve the list before it changes anything.
4. Let it change comment text only, then build and test.

## Claude does not follow my Copilot instructions
Claude Code does not read `.github/copilot-instructions.md` or `.github/instructions/` by itself. Import them in `CLAUDE.md`:

```markdown
@.github/copilot-instructions.md
```

Use forward slashes, and do not put the line in backticks or a code block. `AGENTS.md` is only read by itself when there is no `CLAUDE.md`, so import that one too if you have both. See [memory](https://code.claude.com/docs/en/memory).

## My instructions keep growing
Every rule costs context on every task. Add one only for something that keeps coming back, for example a recurring review finding. A rule that only matters for some files can load on demand, as `.claude/rules/java-comments.md`:

```markdown
---
paths:
  - "src/**/*.java"
---
Do not write comments that repeat the code.
```

It loads when Claude reads or edits a matching file, see [path-specific rules](https://code.claude.com/docs/en/memory#path-specific-rules). I have not tried this myself.

## Claude treats an old decision as how things are now
Dated decision records are easily read as a description of the current system. Keep the reason for a choice in a comment next to the code, keep living documentation about how it works now, and retire records that no longer hold. This is an observation, not something I measured.

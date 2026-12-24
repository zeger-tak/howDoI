# Instructions: CLAUDE.md and friends

Documentation: [Memory](https://code.claude.com/docs/en/memory), [Best practices](https://code.claude.com/docs/en/best-practices)

## Claude ignores a line in my CLAUDE.md
`CLAUDE.md` is context, not enforced configuration. Adding "IMPORTANT" probably will not fix it.

| You want | Use |
|---|---|
| Guidance Claude should weigh | `CLAUDE.md`, short and concrete (aim below 200 lines) |
| Something that must happen at a fixed moment | a [hook](hooks.md) |
| Something Claude must not do | a [deny rule](permissions.md), which stops the usual form of a command |

Leave out what Claude can find by reading the code.

## The same correction keeps coming back
Check where the rule lives. Auto memory stays on your machine: reviews in CI, other tools and your teammates never see it. A convention that others must follow belongs in the repository, in `CLAUDE.md` or its contributing docs.

## The rule is written down, and Claude still copies the old style
Example: the instructions say not to write comments that repeat the code, but the code base is full of them.

Agents copy the code around them: in [one study](https://arxiv.org/abs/2610.38244) they followed the existing code instead of their own preference in 359 of 360 runs. A written rule usually still wins: a rule in the instruction file raised the success in open-source repositories from 0 to 117 of 120 runs. In [another study](https://arxiv.org/abs/2610.30571), agents also mostly followed the instruction file where the code did something else. Neither is about comments, where in my own experience the old style does come back.

So say it in the rule: "This goes before what the existing code does." And clean up the examples too. An agent can do that:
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
Every rule costs context on every task. In [one study](https://arxiv.org/abs/2602.11988), instruction files raised the cost by over 20% on average, without generally solving more tasks. Add one only for something that keeps coming back, for example a recurring review finding. A rule that only matters for some files can load on demand, as `.claude/rules/java-comments.md`:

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

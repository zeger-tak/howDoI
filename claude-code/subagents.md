# Subagents

Documentation: [Create custom subagents](https://code.claude.com/docs/en/sub-agents)

## When does a subagent save usage?
When its work would otherwise fill your context, and you only need the conclusion:
- searching or reading many files;
- commands with long or noisy output;
- mechanical changes of which the design is settled, on a cheaper model.

It does not help much when the output is already short, for example a build wrapped in a script that prints a summary. A subagent starts without your conversation, so for a few tool calls, writing the brief costs more than doing it yourself.

## How do I write my own agent?
A markdown file in `~/.claude/agents/`:

```markdown
---
name: test-runner
description: Runs tests and other noisy commands and reports only the failures. Use proactively for test runs.
tools: Bash, Read, Grep, Glob
model: haiku
---

You run the commands you are given. Your caller only sees your final report.
Report pass or fail per command, the first error with file and line, and the path of the log.
```

- Set `model`. Without it, and without another setting, the agent uses the model of your session.
- A subagent does not see your conversation. It gets the brief, your `CLAUDE.md` files and the git status (the built-in `Explore` and `Plan` only the brief). Name the folder, the exact task and what to report.
- An agent of your own named `Explore` replaces the built-in one.
- Check what an agent that changes code did, before you build on it.

## What does starting a subagent cost?
Each one has its own set-up: system prompt and tool definitions. In one run of mine this was about 54k tokens per turn, mostly read from the cache. Your number depends on the tools and connectors that are loaded. It is one more reason to delegate large or noisy work, and not small lookups.

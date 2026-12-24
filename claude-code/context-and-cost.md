# Context and cost

Claude Code sends the whole conversation again on every call. What you use therefore depends mostly on how large the context is and how many calls you make, not on how much text comes back.

## Where does my usage go?
In long sessions, usually to re-reading the context. The [prompt cache](https://code.claude.com/docs/en/prompt-caching) makes that cheaper, until the cache has to be written again:

- You come back after the cache has expired. On a subscription it lasts 1 hour for the main conversation, or 5 minutes once you pay with usage credits. With an API key it is 5 minutes.
- You switch model. On older models, changing the effort level does this too.
- You connect or remove an MCP server whose tools are loaded up front, toggle fast mode, or compact.

What helps:
- Start a fresh session when the next piece of work is separate from the last one.
- Coming back to a large session after a break? Write down where you are, and continue in a new session.
- Choose the model when you start a session, not halfway through a large one.
- Ask in your instructions for independent reads to go in one call.

## Why does auto-compact come much later after switching to a new model?
A limit under `modelSettings` only applies to the model it names, so a new model falls back to the default. Set the top-level key instead:

```json
{
  "autoCompactWindow": 250000
}
```

The value is a number of tokens (100000 or more) or `"auto"`. A `modelSettings` entry still [takes precedence](https://code.claude.com/docs/en/settings-reference#modelsettings), so remove the ones you no longer want.

`/autocompact` without a value shows the limit that is in use. `/autocompact 250k` saves it for the current model only, which brings the problem back at the next model.

## Claude writes the same long command again and again
Every time costs output tokens, and then stays in the context. Put the command in a script that takes the few things that change as arguments, and prints only a summary: exit code, totals, the first failures and the path of the full log. Then name the script in `CLAUDE.md`, so that it gets used.

```bash
./scripts/check.sh --module api --test OrderTest
```

How much this saves was not measured.

## Fork or a fresh session?
- A [fork](https://code.claude.com/docs/en/sub-agents) inherits the whole conversation. Use it when the task leans on that and the conversation is still short.
- A fresh session or subagent knows nothing of it. Cheaper for a long conversation, but the brief or plan must stand on its own: write the decisions out, do not refer to them by a number that the reader cannot look up.

# Living documentation

## How do I keep documentation from rotting?
* Describe the present. No ticket numbers, status ("in progress", "new"), history, lists of callers or counts: they become wrong without anyone noticing.
* State each fact once and link to it from elsewhere.
* Change the documentation in the same commit that makes it wrong.

## How do I test documentation in the build?
Let the build fail when the documentation names something that does not exist: a file, a class, a member, a configuration property or a link target. A normal unit test or a small script is enough.

This script checks relative links in Markdown files. It exits with code 1 when one is broken.

```python
import pathlib
import re
import sys

broken = []
for doc in pathlib.Path(".").rglob("*.md"):
    text = doc.read_text(encoding="utf-8")
    text = re.sub(r"```.*?```|`[^`\n]+`", "", text, flags=re.S)  # skip code examples
    for target in re.findall(r"\]\((<[^>]+>|[^)\s]+)", text):
        path = target.strip("<>").split("#")[0].replace("%20", " ")
        if not path or "://" in path or path.startswith("mailto:"):
            continue
        if not (doc.parent / path).exists():
            broken.append(f"{doc}: {target}")

print("\n".join(broken))
sys.exit(1 if broken else 0)
```

The same idea works for the other checks: collect the names in backticks and look them up in the source code.

## What belongs in a code comment?
The **why**: a constraint, a workaround, the reason the obvious solution is wrong. A comment that repeats the code only has to be kept up to date.

```java
// bad: increments the retry counter
// good: the gateway drops the first call after an idle period, so one retry is expected
retries++;
```

When you clean up comments, review that cleanup separately. It is easy to delete the one comment that held a real reason.

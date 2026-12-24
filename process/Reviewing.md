# Reviewing

See also [Google: code review practices](https://google.github.io/eng-practices/review/).

## How do I know a review finding is real?
Reproduce it before you report it or act on it. Write a throwaway test, run the command or look up the specification.

Check the proposed fix the same way. A plausible fix can leave the problem in place, for example a test fix that still compares two empty lists.

## How do I do a second review round?
Read the whole diff again. Do not only check that the earlier comments were answered: fixes introduce new defects, and a second full read finds things the first one missed.

## How do I review my own change before opening the pull request?
Go through a written checklist and read your own diff as if someone else wrote it. If you have not done that yet, open the pull request as a draft.

Keep the checklist short: add a line only when a review finding comes back, and let it point to the document that explains the rule.

```markdown
- [ ] Every new test fails when the code it covers is broken
- [ ] New configuration has a value in every environment
- [ ] Docs that this change makes wrong are updated
```

## How do I review generated code?
As strictly as handwritten code, plus one pass that actively tries to break it. In my experience, a first read mostly confirms that it does what was asked. In the second pass, look for:

* two requests at the same time,
* more than one instance of the application,
* a failure halfway (the database write succeeds, the message is not sent),
* malformed or missing input,
* a new class that duplicates one that already exists.

## How do I prevent questions about deliberate choices?
Answer them in the pull request description, not only in a chat or in your own plan (not tried for long yet):

* Why it is stricter than expected: quote the requirement or specification.
* What is left out: say where the postponed work is tracked.

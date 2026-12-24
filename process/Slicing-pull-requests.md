# Slicing pull requests

## How do I turn a big branch into reviewable pull requests?
Do not open it as one pull request. Push it, keep it unmerged as a **reference** for where you are heading, and cut small pull requests from it on fresh branches.

```bash
git switch -c slice-1-schema origin/main
git checkout big-reference-branch -- db/migrations    # take only these paths from the reference
git diff --staged                                     # trim what does not belong to this slice
```

`git checkout <ref> -- <paths>` takes the whole file as it is on the reference branch. If `main` changed that file since the reference branch started, it silently reverts that change, so read the diff.

Files that the reference branch deleted or renamed stay behind, and the diff does not show them. Add `--no-overlay` to remove them too. That also removes files that only `main` has in those paths, so check the diff for deletions.

Every slice should build, pass its tests and be mergeable on its own.

* [git checkout with paths](https://git-scm.com/docs/git-checkout)
* [Google: small changes](https://google.github.io/eng-practices/review/developer/small-cls.html)

## In which order do I slice a risky switch?
When you replace how something works and must be able to go back:

1. Hardening of what exists (validation, tests, logging).
2. Schema changes that only add, so the old code keeps working.
3. Pure refactoring, without any behaviour change.
4. The new path behind a toggle that is **off** by default.
5. Rollout: switch the toggle on, per environment. Switching it off is the rollback, as long as the old path can still work with the data that the new path wrote.
6. Removal of the old path, the toggle and the schema parts that nobody uses any more.

* [Parallel change (expand and contract)](https://martinfowler.com/bliki/ParallelChange.html)
* [Feature toggles](https://martinfowler.com/articles/feature-toggles.html)

## What do I do before building the next slice?
* Plan it again against the current `main`. Check what the plan claims about `main`: other people merged in the meantime.
* Decide what to do with the reference branch. Review fixes on merged slices are not in it, so a later slice copied from it undoes them. Either port each fix back, or stop copying from it.

## How do I continue on work I took over?
Repair what is already there in separate pull requests, and only then add new behaviour. A reviewer can then judge "is this a correct fix?" and "do we want this?" one at a time. Google gives similar advice for [refactorings](https://google.github.io/eng-practices/review/developer/small-cls.html).

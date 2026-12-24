# How do I know the new version really runs?
During a rolling update the old pod keeps answering. A health check or a call to the public URL can succeed while the new pod is restarting over and over.

- Check the age, status and restart count of the new pod.
- Look in its log for a line that only the new version or the new configuration writes.

```bash
kubectl rollout status deployment/my-app
kubectl get pods
```

# How do I release so that I can still roll back?
1. Add the new configuration next to the old one, with the new behaviour switched off.
2. Deploy the new image.
3. Switch the new behaviour on.
4. Something wrong? Switch it off again and restart.
5. Only after it has proven itself: remove the old code and the old configuration.

Keep database changes additive as long as you want to be able to go back. After step 5, the only way back is the previous image together with the previous configuration.

# What do I have to take along to the next environment?
More than the image tag. The versions you skipped may have needed a changed path, a renamed variable or a one-time migration setting.

Go through all configuration changes of the previous environment since the version that runs on the target. For example, with a branch per environment, where production runs `1.4.2`:
```bash
git fetch
git log --oneline -S'1.4.2' origin/acceptance -- my-app/values.yaml
```
The last line is the commit that put that version on acceptance. Use it as the start:
```bash
git log -p 1a2b3c4..origin/acceptance -- my-app/values.yaml
git diff origin/production origin/acceptance -- my-app/values.yaml
```
With only a date, use `git log -p --since=2026-01-31 origin/acceptance -- my-app/values.yaml`. That looks at the commit date, not at the moment of deployment.

Read `origin/<branch>`, a local environment branch can be far behind. And what is in git is not necessarily what has been synced.

# One change per release
Do not let an upgrade of the platform or the base image go out together with an unrelated change, such as a new setting. An upgrade that was merged long ago but never deployed goes out with the next small release, and then several startup failures and a database migration arrive at once.

- Before the release, list what changed since the version that runs now.
- Start the image locally with the configuration of the target.
- Name database migrations and the way back in the pull request.
- Review a rollout pull request like code: check variable names and copy image tags from the build.

_The `git` commands were run in a small test repository, the `kubectl` commands were not run for this page._

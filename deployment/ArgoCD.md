# `Manifest generation error (cached)` or `ComparisonError`
Argo CD caches a failure to generate the manifests, for example when the Helm repository could not be reached for a moment. The old pods keep running.

Do a hard refresh: in the UI, open the menu of the Refresh button and choose Hard Refresh. From the command line:
```bash
argocd app get my-app --hard-refresh
```
If the error comes back, the cause is not temporary. Search the log of the Argo CD repo-server for the name of the application.

A rollback is not the way out: it is not possible while automated sync is enabled.

[FAQ: Manifest generation error (cached)](https://argo-cd.readthedocs.io/en/stable/faq/#how-do-i-fix-manifest-generation-error-cached), [argocd app get](https://argo-cd.readthedocs.io/en/stable/user-guide/commands/argocd_app_get/), [automated sync](https://argo-cd.readthedocs.io/en/stable/user-guide/auto_sync/)

_The command was not run for this page._

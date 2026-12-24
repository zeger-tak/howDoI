# My application receives `$(MY_VAR)` as literal text
Kubernetes replaces `$(VAR_NAME)` in only some places, such as `env[].value`, `command` and `args`. In `env[].value`, a variable from the same `env` list must be defined earlier in that list. A reference it cannot resolve stays as it is, without an error.

A `$(VAR_NAME)` inside a value in a ConfigMap is never replaced. Let the shell in the start command do the expansion:
```bash
: "${TRUSTSTORE_PASSWORD:?TRUSTSTORE_PASSWORD is not set}"
export JAVA_OPTS="$JAVA_OPTS -Djavax.net.ssl.trustStorePassword=$TRUSTSTORE_PASSWORD"
```
The first line stops the start with a clear message when the variable is missing.

Check the result inside the running pod, not only in the YAML.

[Dependent environment variables](https://kubernetes.io/docs/tasks/inject-data-application/define-interdependent-environment-variables/)

# I changed a ConfigMap, but nothing happens
Environment variables from a ConfigMap are read when the pod starts. Mounted files do change after a while (not with `subPath`), but the application may only read them at startup. Changing the ConfigMap does not restart the pod, even when your deployment tool reports that everything is in sync.

Restart by hand:
```bash
kubectl rollout restart deployment/my-app
```
When you only deploy through git, change an annotation on the pod template (`spec.template.metadata.annotations`):
```yaml
annotations:
  example.com/restarted-at: "2026-01-01T12:00"
```
Many Helm charts have a value for this, often `podAnnotations`. In your own chart, Helm can do it whenever the ConfigMap changes (only tried with a local render):
```yaml
annotations:
  checksum/config: {{ include (print $.Template.BasePath "/configmap.yaml") . | sha256sum }}
```

[ConfigMaps](https://kubernetes.io/docs/concepts/configuration/configmap/), [Helm: automatically roll deployments](https://helm.sh/docs/howto/charts_tips_and_tricks/#automatically-roll-deployments)

_The `kubectl` command and the YAML on this page were not run as written._

# My application receives `$(MY_VAR)` as literal text
Kubernetes replaces `$(VAR_NAME)` in only some places, such as `env[].value`, `command` and `args`. In `env[].value` the variable must be defined earlier in the list. A reference it cannot resolve stays as it is, without an error.

Do not rely on it for values that come from a ConfigMap. Let the shell in the start command do the expansion:
```bash
: "${TRUSTSTORE_PASSWORD:?TRUSTSTORE_PASSWORD is not set}"
export JAVA_OPTS="$JAVA_OPTS -Djavax.net.ssl.trustStorePassword=$TRUSTSTORE_PASSWORD"
```
The first line stops the start with a clear message when the variable is missing.

Check the result inside the running pod, not only in the YAML.

[Dependent environment variables](https://kubernetes.io/docs/tasks/inject-data-application/define-interdependent-environment-variables/)

# I changed a ConfigMap, but nothing happens
Environment variables from a ConfigMap are read when the pod starts. Changing the ConfigMap does not restart the pod, even when your deployment tool reports that everything is in sync.

Restart by hand:
```bash
kubectl rollout restart deployment/my-app
```
When you only deploy through git, change an annotation on the pod template:
```yaml
podAnnotations:
  example.com/restarted-at: "2026-01-01T12:00"
```
Or let Helm do it whenever the ConfigMap changes (only tried with a local render):
```yaml
annotations:
  checksum/config: {{ include (print $.Template.BasePath "/configmap.yaml") . | sha256sum }}
```

[ConfigMaps](https://kubernetes.io/docs/concepts/configuration/configmap/), [Helm: automatically roll deployments](https://helm.sh/docs/howto/charts_tips_and_tricks/#automatically-roll-deployments)

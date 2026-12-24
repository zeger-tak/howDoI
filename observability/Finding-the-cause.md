# Finding the cause of a problem

## The error line only says something generic. Where is the real cause?
Security and audit events often report a summary such as "invalid credentials", while the actual reason (certificate chain, key lookup, scope) is logged separately, on the same thread, just before it. That line usually lacks the client or user id, so your filter hides it.

1. Find the event by the client or user id.
2. Remove that filter.
3. Search on the thread name around the timestamp.

## The deployment is "Synced" and "Healthy". Why do I see the old behaviour?
Neither says that the running process has your change.

- Changing only a ConfigMap restarts no pod. Values read as environment variables stay as they were until a restart. Mounted files do change, but the application may only read them at startup.
- During a rollout, a new pod can fail while the old one keeps answering.

Check the age of the pod and look for the startup line of your new version:
```bash
kubectl get pods
kubectl logs deployment/my-service | grep "started in"
```
Force a restart when needed:
```bash
kubectl rollout restart deployment/my-service
```
With GitOps or Helm, a pod annotation holding a checksum of the configuration makes this automatic.

[Kubernetes: ConfigMaps](https://kubernetes.io/docs/concepts/configuration/configmap/) ·
[Helm: roll deployments on configuration changes](https://helm.sh/docs/howto/charts_tips_and_tricks/#automatically-roll-deployments)

## Why does a call succeed every 30 seconds and fail in between?
A regular rhythm of success and failure points to something that is cached for that period, including a failure.

One example is certificate revocation checking in Java. The JDK looks for a new revocation list (CRL) from a URL at most once every 30 seconds. When a download fails, it does not try again within that window, and the calls in between only report that there is no list, without the network error that caused it.

So code that looks for an `IOException` in the cause chain only recognises the first failure. A test that uses a new URL every time does not show this: call the same URL twice.

[OpenJDK: URICertStore](https://github.com/openjdk/jdk/blob/master/src/java.base/share/classes/sun/security/provider/certpath/URICertStore.java)

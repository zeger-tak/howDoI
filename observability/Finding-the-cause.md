# Finding the cause of a problem

## The error line only says something generic. Where is the real cause?
Security and audit events often report a summary such as "invalid credentials", while the actual reason (certificate chain, key lookup, scope) is logged separately, on the same thread, just before it. That line usually lacks the client or user id, so your filter hides it.

1. Find the event by the client or user id. Note the pod, the thread name and the time.
2. Remove that filter.
3. Search on that thread name in the same pod, in the seconds before the event. Threads are reused, so keep the time range short.

## The deployment is "Synced" and "Healthy". Why do I see the old behaviour?
Neither says that the running process has your change. A pod that started before a ConfigMap changed stays healthy with the old values. See [I changed a ConfigMap, but nothing happens](../deployment/Kubernetes.md#i-changed-a-configmap-but-nothing-happens).

Check the age of the pods and look for the startup line of your new version. Read all pods, because `kubectl logs deployment/...` picks only one:
```bash
kubectl get pods
kubectl logs deployment/my-service --all-pods=true | grep "started in"
```
See also [How do I know the new version really runs?](../deployment/Releases.md#how-do-i-know-the-new-version-really-runs)

## Why does the result of a call change every 30 seconds?
A regular rhythm in success and failure, or in the error you get, points to something that is cached for that period. A failure can be cached too, and the calls in between then report it without the original cause. Look for the first failure of each period.

One example is [certificate revocation checking in Java](../security/Certificate-revocation-in-Java.md#why-do-i-get-could-not-determine-revocation-status-without-the-real-cause).

_The commands on this page were not run as written._

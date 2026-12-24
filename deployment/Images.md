# Which image tag did my build produce?
Copy it from the `docker push` line in the build log. Do not put it together from the build number or the start time: a timestamp in the tag can differ a minute from the start of the build, and then the pull fails.

# I rebuilt an image, but the cluster runs the old one
With `imagePullPolicy: IfNotPresent`, the default for tags other than `latest`, a node that already has the tag does not pull it again.

- Best: give every build its own tag, for example with the commit or build number in it.
- When you have to reuse a tag: set `imagePullPolicy: Always` and restart the pods.

A tag that is only the project version is easily overwritten by a build of a feature branch.

[Kubernetes: images](https://kubernetes.io/docs/concepts/containers/images/)

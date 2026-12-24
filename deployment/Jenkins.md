# Clean up only my own containers on a shared Docker host
`docker ps --filter name=` matches on a part of the name. A filter like `name=-main` also matches the containers of other jobs and teams that build a `main` branch. Filtering on a randomly chosen port is no safer.

Give your containers a name you can recognise as a whole, and anchor the expression:
```bash
docker ps -aq --filter "name=^/?myapp-(db|broker)-${SUFFIX}-[0-9a-f]{8}$" | xargs -r docker rm -f
```
- Escape dots in the suffix (`[.]`), branch names like `release-1.2` contain them.
- Inside a Groovy `sh """..."""` block, write the final `$` as `\$`.
- Jobs that can run at the same time for one branch need a different suffix each.

[Docker: filtering containers](https://docs.docker.com/reference/cli/docker/container/ps/#filter)

# I disabled a job, but it still does damage
Disabling a multibranch job does not stop builds that are already running or queued. Their `finally` blocks still run.

Every branch also has its own `Jenkinsfile`, so a fix on `main` does not reach older branches until they are updated.

1. Cancel the running and queued builds.
2. Check the orphaned item strategy ("Discard old items"). Branches that you exclude in the next step count as orphaned, and a branch scan can then delete them with their history.
3. Limit which branches the job builds, for example with a branch name filter. Only then enable it again.

# My job runs at midnight, or lost its settings
- A helper in a shared library can add a timer trigger by default. Read what it sets before you use it.
- A second `properties` call first removes everything the previous call set.

Put all job settings in one call, with an empty trigger list if nothing should run on a timer:
```groovy
properties([
    pipelineTriggers([]),
    disableConcurrentBuilds(),
    buildDiscarder(logRotator(numToKeepStr: '10')),
    parameters([choice(name: 'TEST_SET', choices: ['none', 'smoke', 'full'])])
])
```
The settings only change when the branch is built again, so an old timer stays until then.

[Pipeline syntax](https://www.jenkins.io/doc/book/pipeline/syntax/#options). The overwriting is not in the documentation, but it is in the [source of the `properties` step](https://github.com/jenkinsci/workflow-multibranch-plugin/blob/master/src/main/java/org/jenkinsci/plugins/workflow/multibranch/JobPropertyStep.java).

# A job with parameters that only starts by hand
Jenkins learns the parameters from the `Jenkinsfile` during a build. The first build of a new branch therefore runs without them.

Make the default choice do nothing, and stop before a build agent is claimed:
```groovy
if (!params.TEST_SET || params.TEST_SET == 'none') {
    currentBuild.description = 'Use "Build with Parameters"'
    return
}
node {
    // the real work
}
```
An empty `pipelineTriggers` does not stop builds on a push, pull request or branch scan. For a multibranch job, also add the branch property "Suppress automatic SCM triggering".

# `repository name (...) must be lowercase` in `docker run`
The job name contains a space. `BUILD_TAG` contains the job name, so in an unquoted `docker run --name ${BUILD_TAG}-db` the part after the space is read as the image name.

Use job names without spaces. Quoting alone is not enough, because a container name cannot contain a space either.

# `OutOfMemoryError: Metaspace` in a large Maven build
The JVM has no limit by default, so something sets one. Look for `MaxMetaspaceSize` in `MAVEN_OPTS`, `.mvn/jvm.config` and your pipeline library, and raise it for the JVM that runs Maven:
```bash
export MAVEN_OPTS="-XX:MaxMetaspaceSize=512m"
```
If your pipeline library has its own setting for JVM options, check whether your value is added to the default or replaces it. If it replaces the default, copy the other options too.

_The pipeline examples on this page were not run as written._

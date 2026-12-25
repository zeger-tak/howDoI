# Contents
This repository is set up to be a personal knowledge base for stuff I only want to figure out once.
In some cases, the documentation was added because I did have to figure it out more than once.

## Process
- [Planning a change](process/Planning-a-change.md)
- [Slicing pull requests](process/Slicing-pull-requests.md)
- [Reviewing](process/Reviewing.md)
- [Living documentation](process/Living-documentation.md)
- [Decision records](process/Decision-records.md)

## Keeping track
- [Keeping a to-do list](keeping-track/To-do-list.md)
- [Keeping track of plans](keeping-track/Plans.md)
- [Parking work](keeping-track/Parking-work.md)
- [Finding forgotten work](keeping-track/Leftover-work.md)
- [Work reports](keeping-track/Work-reports.md)
- [Keeping notes](keeping-track/Notes.md)

## Git
- [Configure identity](git/Configure%20identity.md)
- [Two identities on one machine](git/Two%20identities%20on%20one%20machine.md)
- [Configure an SSH key on Windows via Git Bash](git/Configure%20SSH%20key%20on%20windows%20via%20git%20bash.md)
- [Debugging authentication](git/Debugging%20git%20authentication.md)
- [A new branch tracks `main`](git/New%20branch%20tracks%20main.md)
- [Stacked branches](git/Stacked%20branches.md)
- [Rebasing](git/Rebasing.md)
- [Worktrees](git/Worktrees.md)
- [Cleaning up branches](git/Cleanup.md)
- [Command pitfalls](git/Command%20pitfalls.md)
- [Debugging commits](git/Debugging%20commits.md)
- [Line endings](git/Line%20endings.md)
- [Executable bit on Windows](git/Executable%20bit%20on%20Windows.md)
- [Long paths on Windows](git/Long%20paths%20on%20Windows.md)
- [Git Bash path conversion](git/Git%20Bash%20path%20conversion.md)

## Local development
- [JDK on Windows](local-development/JDK-on-Windows.md)
- [Docker Desktop](local-development/Docker-Desktop.md)
- [Docker Compose](local-development/Compose.md)
- [A folder cannot be deleted on Windows](local-development/Locked-folders.md)
- [Git Bash traps](claude-code/local-development-windows/Git-Bash.md)
- [PowerShell 5.1 traps](claude-code/local-development-windows/PowerShell-5.1.md)

## Maven
- [Multi-module builds](maven/Multi-module-builds.md)
- [Dependencies](maven/Dependencies.md)
- [Selecting tests by tag](maven/Test-selection.md)
- [Stale build output](maven/Stale-build-output.md)
- [Code generation](maven/Code-generation.md)
- [Containers started during the build](maven/Containers-during-the-build.md)
- [Command line arguments](maven/Command-line-arguments.md)
- [Handy plugins](maven/Handy-plugins.md)
- [Setting up a parent project](maven/Setup-if-maven-is-already-configured.md)

## Deployment
- [Jenkins](deployment/Jenkins.md)
- [Images](deployment/Images.md)
- [Kubernetes](deployment/Kubernetes.md)
- [Argo CD](deployment/ArgoCD.md)
- [Releases](deployment/Releases.md)
- [Upgrading Keycloak](deployment/Keycloak.md)

## Security
- [Keycloak truststores and keystore files](security/Keycloak-truststore.md)
- [Keycloak signing keys and realm import](security/Keycloak-keys-and-realm-import.md)
- [Keycloak client authentication](security/Keycloak-client-authentication.md)
- [Certificate revocation checking in Java](security/Certificate-revocation-in-Java.md)
- [Secrets and field permissions](security/Secrets-and-field-permissions.md)

## Observability
- [Finding the cause of a problem](observability/Finding-the-cause.md)
- [Searching logs with LogQL](observability/Searching-logs-with-LogQL.md)
- [Keeping errors diagnosable](observability/Keeping-errors-diagnosable.md)
- [Logging sensitive data](observability/Logging-sensitive-data.md)
- [Testing on log output](observability/Testing-on-log-output.md)

## Database
- [PostgreSQL](database/postgresql.md)
- [Liquibase](database/liquibase.md)
- [jOOQ](database/jooq.md)

## Messaging
- [Acks and retries with JetStream](messaging/Acks-and-retries.md)
- [JetStream streams](messaging/Jetstream-streams.md)
- [Idempotency and ordering](messaging/Idempotency-and-ordering.md)
- [Transactions around messages](messaging/Transactions.md)
- [Rebuilding data from stored events](messaging/Event-replay.md)

## Testing
Start with the [example project](testing/example/README.md): it lists the pages in a good order, each with its code.

- [Assertions](testing/Assertions.md)
- [Test data and isolation](testing/Test-data.md)
- [Test builders](testing/Test-builders.md)
- [Mapper round trips](testing/Mapper-round-trips.md)
- [Fixed test data](testing/Fixed-test-data.md)
- [Reference files](testing/Reference-files.md)
- [Shared test base](testing/Shared-test-base.md)
- [Conformance tests](testing/Conformance-tests.md)
- [Mutation checks](testing/Mutation-checks.md)
- [Parallel test runs](testing/Parallel-runs.md)
- [HTTP tests](testing/Http-tests.md)

## Java and Quarkus
- [Java dates and time](java-quarkus/Java-dates-and-time.md)
- [Java records](java-quarkus/Java-records.md)
- [Fluent classes or overloaded methods](java-quarkus/Fluent-or-overloaded.md)
- [Magic numbers](java-quarkus/Magic-numbers.md)
- [Java: JSON and validation](java-quarkus/Java-JSON-and-validation.md)
- [Java testing](java-quarkus/Java-testing.md)
- [Quarkus configuration](java-quarkus/Quarkus-configuration.md)
- [Quarkus CDI and build](java-quarkus/Quarkus-CDI-and-build.md)
- [Quarkus JSON and REST](java-quarkus/Quarkus-JSON-and-REST.md)
- [Quarkus testing](java-quarkus/Quarkus-testing.md)

## Claude Code
- [Instructions: CLAUDE.md and friends](claude-code/instructions.md)
- [Context and cost](claude-code/context-and-cost.md)
- [Permissions](claude-code/permissions.md)
- [Settings](claude-code/settings.md)
- [Hooks](claude-code/hooks.md)
- [Skills](claude-code/skills.md)
- [Subagents](claude-code/subagents.md)
- [Editing files](claude-code/editing.md)
- [Git with Claude Code](claude-code/git-with-claude.md)
- [Desktop app](claude-code/desktop-app.md)
- [Claude Code on Windows](claude-code/windows.md)

## License
This repository is licensed under the BSD 3-Clause License.
- Free to use by anyone, no payment needed.
- If you use any content or code from this repository in production, you must provide attribution by referencing this repository in your code base or documentation.
- You may not use my name or the names of contributors to endorse or promote derived products without explicit written permission.

See the LICENSE file for full terms.

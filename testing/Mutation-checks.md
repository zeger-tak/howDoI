# Mutation checks
Break the code on purpose and see that a test fails. If everything stays green, no test guards that line.
[PIT](https://pitest.org/) automates this for the JVM; the notes below are about doing it by hand or with a script.

## Did the mutation really run?
Four things give a wrong verdict:

| What happens | Looks like | Guard |
|---|---|---|
| The search-and-replace matches nothing (regex or line number is off) | the mutation survived | compare the file with the backup before running |
| The original is restored with `mv`, and [is not recompiled](../maven/Stale-build-output.md#why-is-a-restored-file-not-recompiled) | later runs use the mutated class | restore with `cp` in Git Bash, or `touch` the file |
| The mutated code does not compile, or a format check rejects it | a test noticed it | require a test failure in the log, not just a failed build |
| The test was already failing | a test noticed it | run the test once before the mutation |

A Git Bash / Linux script with all four guards. Exit code 0: noticed, 1: not noticed, 2: the check did not work.
```bash
#!/usr/bin/env bash
# usage: mutate.sh <file> <sed expression> <test command...>
file=$1; expr=$2; shift 2
backup=$(mktemp); log=$(mktemp)
cp "$file" "$backup" || exit 2
trap 'cp "$backup" "$file"' EXIT   # cp and not mv

"$@" > "$log" 2>&1 || { echo "the test already fails, see $log"; exit 2; }
sed -b -i -e "$expr" "$file" || exit 2   # -b keeps CRLF line endings; without it every CRLF file looks changed
cmp -s "$backup" "$file" && { echo "nothing changed"; exit 2; }

"$@" > "$log" 2>&1 && { echo "NOT noticed"; exit 1; }
grep -qE '(Failures|Errors): [1-9]' "$log" && { echo "noticed"; exit 0; }
echo "no test failure, see $log"; exit 2
```
```bash
./mutate.sh src/main/java/Order.java 's/total > 100/total >= 100/' mvn test -Dtest=OrderTest
```
The `grep` matches the summary line of Maven Surefire; change it for another test runner.
If the build checks formatting or unused imports, skip those checks for the mutated run.

## Which mutations to try for a condition with several clauses
Remove each clause in turn. A clause survives when the negative test data differs in more than one way.

Say the query is `name = 'orders' AND version = '2'`, and the only "other" row has name `invoices` and version `1`.
Dropping either clause changes nothing. Use one negative row per clause:

| name | version | expected |
|---|---|---|
| orders | 2 | found |
| orders | 1 | not found |
| invoices | 2 | not found |

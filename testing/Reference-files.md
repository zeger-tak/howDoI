# Reference files

## How do I test a large JSON result?
Keep the expected result in a file in `src/test/resources/reference`, and compare the whole result with it:

```java
@Test
void membersOfWonderland() {
    String json = new MemberExport().toJson(Wonderland.MEMBERS.reversed());

    assertMatchesReference("wonderland-members.json", json, Dates.TOKENS);
}
```

The [file](example/src/test/resources/reference/wonderland-members.json) shows what a client gets, and a change to it is visible in the code review. It also finds what a [mapper round trip](Mapper-round-trips.md) cannot: a property that gets another name in the JSON.

It needs [fixed test data](Fixed-test-data.md) with fixed ids. This technique is also called snapshot, golden master or approval testing. Libraries such as [ApprovalTests](https://github.com/approvals/approvaltests.java) do it for you.

## How do I compare the two?
Not as text. The order of the fields and the layout then matter, and the failure shows two large blocks. [`JsonReference`](example/src/test/java/example/library/helper/JsonReference.java) turns both into a map with one entry per value, and reports the paths that differ:

```
/1/name: reference has "Mat Hatter", actual has "Mad Hatter"
/3/loans/0/dueOn: reference has null, actual has nothing
```

It treats a field that is null and a field that is not there as different, because a client can see the difference. The order of an array counts too. If your code promises no order, sort the result first. Otherwise the test fails now and then.

## What about values that change every day?
Put a token in the reference, and fill it in before you compare:

```json
"borrowedOn" : "{LAST_MONTH}",
"dueOn" : "{YESTERDAY}"
```

```java
for (Map.Entry<String, String> token : tokens.entrySet()) {
    reference = reference.replace(token.getKey(), token.getValue());
}
```

`Dates.TOKENS` has the tokens of the example. Add a new one there.

Fill in the reference, and do not replace values in the result. With the second way, any value that happens to look like yesterday becomes a token, also where it is wrong.

If you can give the code a fixed clock and fixed ids, you need no tokens.

## What if there is no reference yet?
Let the test fail. A test that writes a missing file and passes accepts any result, also in the build pipeline.

The helper always leaves the actual result in `target/reference`. Check every value in it before you copy it to `src/test/resources/reference`: from then on the file says what is correct. Then put the tokens in.

## Why is there no option to update all files?
It turns every failure into a new expectation, and nobody reads 40 changed files. Change a reference by hand, together with the code that is the reason for it.

## When is it a bad idea?
- **The test is about one rule.** "The White Rabbit is late" is one assertion. In a file with 200 values nobody sees which one matters.
- **Every small change breaks many files.** Use a few references for complete results, not one per test.

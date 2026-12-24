# Searching logs with LogQL
For logs in Grafana Loki.

## How do I filter on the log level?
It depends on the format the application writes.

JSON logs:
```logql
{app="my-service"} | json | level="ERROR"
```
Cheaper on large ranges, because no line has to be parsed (it matches the exact spacing of your log format):
```logql
{app="my-service"} |= `"level":"ERROR"`
```
Plain text logs, where `| json` does not work, so filter on the text. This also finds lines that only mention the word:
```logql
{app="my-service"} |= "ERROR"
```
Matching is case-sensitive. Use `` |~ `(?i)error` `` to ignore case.

Coloured console output contains ANSI codes, which get in the way of matching and copying. `| decolorize` removes them.

`|=` matches literal text. For a pattern such as `order .* failed`, use `|~`, which takes a regular expression.

## How do I find one identifier or message id?
Use a plain line filter on the right application.
```logql
{app="my-service"} |= "3f2b9c1e-0000-0000-0000-000000000000"
```
Don't search for `"orderId":"3f2b..."`: the value can sit in an escaped string inside the line, or be printed in a different shape, such as in a database error message.

A value only shows up where a line happens to include it. Once you find one hit, take an internal id or thread name from it and search on that as well:
```logql
{app="my-service"} |~ "3f2b9c1e|internal-id-4711"
```

## How do I count matches?
Use a metric query, with query type **Instant**, to get one number for the selected time range:
```logql
sum(count_over_time({app="my-service"} |= "Order rejected" [$__range]))
```
- Don't count the lines of a log query yourself: it stops at the line limit, 1000 by default.
- It counts lines, not requests or messages.
- Check the time picker: "last 2 days" is not "since 13:00 today".
- Counting or narrowing first also helps when a large result is too slow to show in the browser.

[LogQL: log queries](https://grafana.com/docs/loki/latest/query/log_queries/) ·
[LogQL: metric queries](https://grafana.com/docs/loki/latest/query/metric_queries/)

_The queries were checked against the documentation, not run as written._

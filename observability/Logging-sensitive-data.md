# Logging sensitive data
How personal data and secrets end up in logs without anybody logging them on purpose.

## Why does a failed parse put user data in my log?
Many exception messages quote the input that caused them. `UUID.fromString` and Jackson both put the bad value in their message.

On code that handles input from outside, don't log `e.getMessage()` and don't pass the exception to the logger. Log the exception type and where it went wrong.

```java
try {
    return UUID.fromString(rawId);
} catch (IllegalArgumentException e) {
    Log.warnf("Invalid id in field 'customerId': %s", e.getClass().getSimpleName()); // not e, not e.getMessage()
    throw new InvalidInputException("customerId");
}
```
The same applies to every other place the message travels to, such as an error response or a header on a dead-lettered message. A cause you attach to your own exception is printed with it too.

## Mask first, or truncate first?
Mask first. Truncating can cut a secret or identifier in half, after which the masking pattern no longer matches and the first half is logged.

```java
String safe = truncate(mask(responseBody), 500);
```
- Put this in one shared helper, so every caller gets the same order and the same patterns.
- Check `toString()` of configuration objects. A record prints all its components, secrets included.

```java
record ClientConfig(String clientId, String clientSecret) {
    @Override
    public String toString() {
        return "ClientConfig[clientId=" + clientId + ", clientSecret=***]";
    }
}
```

## Why are query strings in my access log?
In the Quarkus access log pattern, `%r` is the first line of the request, `%U` and `%R` are the path, and `%q` is the query string. The default pattern, `common`, contains `%r`, and so do `combined` and `long`.

If paths or query parameters can hold sensitive values, leave all of these out. Put a masked version of the request line in the MDC (the per-request logging context) from a pre-matching JAX-RS request filter (`@ServerRequestFilter(preMatching = true)`) and print that instead:

```java
MDC.put("safe-request-line", context.getMethod() + " " + mask(context.getUriInfo().getRequestUri().getPath()));
```
```properties
quarkus.http.access-log.enabled=true
quarkus.http.access-log.pattern=request %{X,safe-request-line} returned %s in %D ms
# without this, %D prints "-"
quarkus.http.record-request-start-time=true
```
A normal filter only runs once an endpoint is found, so a 404 would show `-`. A request that is rejected before it reaches JAX-RS, such as one with an invalid token under proactive authentication, shows `-` in both cases.

[Quarkus: access logs](https://quarkus.io/guides/http-reference#configuring-http-access-logs)

_The access log configuration was not run as written._

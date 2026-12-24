# HTTP tests

## Why is there a bearer token in my build log?
[REST Assured](https://github.com/rest-assured/rest-assured/wiki/Usage#logging) `log().all()` prints every header, including
`Authorization`. The token then ends up in build logs, and in any test output you save.

Logging only when a validation fails (`log().ifValidationFails()`) means less output, but a failing test still prints the header.
Keep the header out of the log itself:

```java
RestAssured.config = RestAssured.config()
    .logConfig(LogConfig.logConfig().blacklistHeader("Authorization"));
```

This advice was not tried. After applying it, look at the output of a test to see that the token is gone.

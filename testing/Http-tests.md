# HTTP tests

## Why is there a bearer token in my build log?
[REST Assured](https://rest-assured.io/docs/usage/logging/) `log().all()` prints every header, including
`Authorization`. The token then ends up in build logs, and in any test output you save.

Logging only when a validation fails (`log().ifValidationFails()`) means less output, but a failing test still prints the header.
Keep the header out of the log itself. Set this once, before the tests:

```java
RestAssured.config = RestAssured.config()
    .logConfig(LogConfig.logConfig()
        .blacklistHeader("Authorization", "Set-Cookie")
        .enableLoggingOfRequestAndResponseIfValidationFails()); // optional
```

The log then shows `Authorization=[ BLACKLISTED ]`, for requests and responses. The token is still printed when:

- you call `RestAssured.enableLoggingOfRequestAndResponseIfValidationFails()` afterwards: it replaces the whole `LogConfig`, so use the option above;
- a request brings its own `config(...)` without the blacklist, or its own `RequestLoggingFilter`;
- the token is in the body, such as the response of a token endpoint.

Before REST Assured 7, the failure option above still prints the response headers.

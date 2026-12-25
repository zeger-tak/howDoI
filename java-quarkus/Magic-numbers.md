# Magic numbers

A magic number is a value in the code whose meaning you have to know or look up. The same goes for a text such as `"A7"`.

## What do I use for an HTTP status?
A constant that already exists. The JDK has them in [`HttpURLConnection`](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/net/HttpURLConnection.html):

```java
.then().statusCode(401);                // look it up: 401 or 403?
.then().statusCode(HTTP_UNAUTHORIZED);  // static import from HttpURLConnection
```

- It has no constant for some newer statuses, such as 422 and 429. With Jakarta REST, `Response.Status` has 429. Up to version 4.0 it does not have 422 either, so write your own constant for that.
- For 500, use `HTTP_INTERNAL_ERROR`. `HTTP_SERVER_ERROR` is deprecated.
- Pick one source per project. Do not use the constants of a library that only comes along with another one. REST Assured 7, for example, no longer brings Apache HttpClient by default, so tests that use its `HttpStatus.SC_OK` stop compiling after the upgrade.

## What if the status alone does not say enough?
Several errors share a status. A test that expects "404" for an unknown library also passes when the path has a typo. So give each error a name, with its status and message together, as in [`ApiError`](../testing/example/src/main/java/example/library/http/ApiError.java):

```java
UNKNOWN_PATH(HTTP_NOT_FOUND, "Unknown path"),
UNKNOWN_LIBRARY(HTTP_NOT_FOUND, "Unknown library");
```

A small [helper](../testing/example/src/test/java/example/library/helper/ApiResponses.java) then checks both, here with a [response specification](https://rest-assured.io/docs/usage/specification-reuse/) of REST Assured:

```java
run.given().get(MEMBERS, UUID.randomUUID()).then().spec(error(ApiError.UNKNOWN_LIBRARY));
```

**Watch out:** code and tests now use the same constant. Change 404 to 400 in the enum, and all those tests still pass. Write the values out in [one test](../testing/example/src/test/java/example/library/http/ApiErrorTest.java), because callers depend on them:

```java
"UNKNOWN_PATH", "404 Unknown path",
"UNKNOWN_LIBRARY", "404 Unknown library"));
```

## What about other numbers?
- **A number with a unit:** use a type that contains the unit. `Duration.ofSeconds(30)` instead of `30000`.
- **A number with a special meaning:** name the meaning. In `new InetSocketAddress(address, 0)`, the 0 means "any free port", so call it `ANY_FREE_PORT`.
- **A limit or a business rule:** a constant next to the rule, or [configuration](Quarkus-configuration.md) if it differs per environment.
- **The expected value in a test:** take it from the test data, such as `WHITE_RABBIT.name()`. See [Fixed test data](../testing/Fixed-test-data.md#what-do-i-expect-in-the-assertion).

## When is the number itself fine?
- When a name adds nothing: `index + 1`, or `size() == 0`. Do not write `ONE = 1` or `STATUS_404 = 404`: the name has to say what it means, not what it is.
- When the value is the point of the test. `assertThat(add(2, 3)).isEqualTo(5)` is clearer than with three constants.
- In text for a reader, such as "Status 404" in the description of a case.

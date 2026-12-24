# Quarkus JSON and REST

## Where do I register a Jackson module?

In a customizer bean, which runs while the mapper is built:

```java
@Singleton
public class MyModuleCustomizer implements ObjectMapperCustomizer {
    @Override
    public void customize(ObjectMapper mapper) {
        mapper.registerModule(new MyModule());
    }
}
```

Not in a `StartupEvent` observer. Another observer of the same event, such as one that starts a message listener, may deserialize first, and Jackson caches the deserializer per type: that type stays without your module for the life of the process. Do not inject the `ObjectMapper` inside the customizer.

This is for Quarkus 3 ([guide](https://quarkus.io/version/3.40/guides/rest-json#jackson)). Quarkus 4 uses Jackson 3 and has [`JsonMapperBuilderCustomizer`](https://quarkus.io/guides/rest-json#jackson) instead: there you call `builder.addModule(new MyModule())`.

## Why is my exception mapper for a JSON error never called?

Quarkus REST (formerly RESTEasy Reactive) wraps some failures while reading the request body in a `WebApplicationException` with status 400. This happens for malformed JSON, and for your own exception thrown inside a deserializer. A mapper for the original type does not run, the message is only `HTTP 400 Bad Request`, and a server-side failure is blamed on the client.

A `MismatchedInputException` (such as text where a number is expected) is not wrapped, so a mapper for that type does work ([source](https://github.com/quarkusio/quarkus/blob/3.40.2/extensions/resteasy-reactive/rest-jackson/runtime/src/main/java/io/quarkus/resteasy/reactive/jackson/runtime/serialisers/ServerJacksonMessageBodyReader.java)).

For the wrapped ones, map `WebApplicationException` and look through the whole cause chain. Jackson adds a `JsonMappingException` in between:

```java
@ServerExceptionMapper
public Response map(WebApplicationException e) {
    for (Throwable cause = e.getCause(); cause != null; cause = cause.getCause()) {
        if (cause instanceof MyServerSideException) {
            return Response.serverError().build();
        }
    }
    return e.getResponse();
}
```

Log the type of the cause and the field, not its message, see [Java: JSON and validation](Java-JSON-and-validation.md#how-do-i-log-a-jackson-error-without-the-input).

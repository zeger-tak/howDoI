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

`io.quarkus.jackson.ObjectMapperCustomizer` is the Jackson 2 interface. Newer Quarkus versions document [`JsonMapperBuilderCustomizer`](https://quarkus.io/guides/rest-json#jackson), so check the guide for your version.

## Why is my exception mapper for a JSON error never called?

RESTEasy Reactive can wrap a failure while reading the request body in a `WebApplicationException` with status 400, with the real exception as its cause. A mapper for the original exception type does not run, the log only says `HTTP 400 Bad Request`, and a server-side failure inside a deserializer is blamed on the client.

Map `WebApplicationException` and look through the cause chain:

```java
@ServerExceptionMapper
public Response map(WebApplicationException e) {
    if (e.getCause() instanceof MyServerSideException) {
        return Response.serverError().build();
    }
    return e.getResponse();
}
```

The snippet is a sketch that was not run; the behaviour itself was seen and fixed in an application. Log the type of the cause and the field, not its message (see [input values in logs](Java-JSON-and-validation.md#why-do-input-values-end-up-in-my-logs)).

# Java: JSON and validation

## How do I log a Jackson error without the input?

Jackson puts the bad value in the exception message, see [Logging sensitive data](../observability/Logging-sensitive-data.md#why-does-a-failed-parse-put-user-data-in-my-log). `getOriginalMessage()` contains it too. Log the type and the path instead:

```java
} catch (JsonMappingException e) {
    Log.warnf("Invalid JSON: %s at %s", e.getClass().getSimpleName(), e.getPathReference());
}
```

- The path has names only, but the name of an unknown property or a `Map` key also comes from the input.
- Malformed JSON gives a `JsonParseException`, which has no path. Log the line and column of `getLocation()`.
- `INCLUDE_SOURCE_IN_LOCATION` adds a piece of the source document as well. It is [off by default since 2.16](https://github.com/FasterXML/jackson-core/blob/2.x/src/main/java/com/fasterxml/jackson/core/JsonParser.java). Keep it off, but that does not remove the bad value from the message.

## Why does `@Nonnull` not validate anything?

`jakarta.annotation.Nonnull` and `Nullable` are not validation constraints, so `Validator.validate` ignores them:

```java
record Product(@Nonnull String id) {}   // validate(new Product(null)): no violations
record Product(@NotNull String id) {}   // one violation
```

## Why do I get `ValidationException` HV000028?

An exception thrown inside `ConstraintValidator.isValid` is wrapped in a `jakarta.validation.ValidationException` ("Unexpected exception during isValid call"). A handler for your own exception type is skipped.

Either handle `ValidationException` and look at `getCause()`, or catch the exception in the validator and report a violation:

```java
@Override
public boolean isValid(String value, ConstraintValidatorContext context) {
    try {
        return lookup.exists(value);
    } catch (LookupException e) {
        return false;
    }
}
```

Returning `false` blames the input. Do that only if the input is the problem.

# Java: JSON and validation

## Why do input values end up in my logs?

Parse exceptions quote what they could not parse. Jackson messages contain the bad value, and `UUID.fromString` does the same. Logging `getMessage()` or the whole exception then writes user data to the log.

- Log the exception type and the property path instead of the message.
- Jackson can also quote a snippet of the source document. That is off by default since 2.16; keep [`INCLUDE_SOURCE_IN_LOCATION`](https://github.com/FasterXML/jackson-core/blob/2.x/src/main/java/com/fasterxml/jackson/core/StreamReadFeature.java) disabled.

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

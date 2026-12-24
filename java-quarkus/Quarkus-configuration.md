# Quarkus configuration

## Why is my environment variable ignored?

MicroProfile Config turns a property name into an environment variable name by replacing every character that is not a letter, a digit or `_` with `_`, then upper-casing:

| Property | Environment variable |
|---|---|
| `app.defaults.key-store` | `APP_DEFAULTS_KEY_STORE` |
| `app."my-key".url` | `APP__MY_KEY__URL` |

For a property with a fixed name (a `@ConfigProperty`, or a method of a `@ConfigMapping`) this is enough, also when the name contains a dash.

For a dynamic key (a key of a `Map`, or keys you find by scanning property names) the way back is ambiguous: `APP_DEFAULTS_KEY_STORE` could be `key-store`, `key.store` or `key_store`. It only matches the dashed key if that key also exists, spelled with dots and dashes, in another source. Otherwise it is read as `app.defaults.key.store`, and your default silently stays in place.

- Declare every dynamic key in `application.properties`, for example with a placeholder.
- Name the variable exactly as the env form of the property. `APP_DEFAULT_...` instead of `APP_DEFAULTS_...` is usually ignored without a warning. If the application reads everything under `app` as a `Map`, the wrong name becomes an extra entry `default`. Startup then fails with `SRCFG00014` when that entry misses a required property.
- A test that checks that each `${ENV_NAME}` placeholder is the env form of its own property catches typos.

Docs: [environment variables](https://quarkus.io/guides/config-reference#environment-variables)

## Why do I get `SRCFG00040` for a property that has a value?

SmallRye treats an empty string as a missing value. This fails at startup instead of giving an empty list:

```java
@ConfigProperty(name = "app.names", defaultValue = "")
List<String> names;
```

Use an `Optional` without a default:

```java
@ConfigProperty(name = "app.names")
Optional<List<String>> names;
```

The same goes for `app.url=${APP_URL:http://localhost}` when `APP_URL` is set but empty: the empty value wins over the fallback, and a required `String` fails. Leave the variable unset instead of empty.

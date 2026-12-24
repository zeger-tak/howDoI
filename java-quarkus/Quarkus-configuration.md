# Quarkus configuration

## Why is my environment variable ignored?

MicroProfile Config turns a property name into an environment variable name by replacing every character that is not a letter, a digit or `_` with `_`, then upper-casing:

| Property | Environment variable |
|---|---|
| `app.defaults.key-store` | `APP_DEFAULTS_KEY_STORE` |
| `app."my-key".url` | `APP__MY_KEY__URL` |

The reverse is ambiguous: `APP_DEFAULTS_KEY_STORE` could be `key-store`, `key.store` or `key_store`. It only reaches a dashed or dynamic key (a `Map` entry, or keys you find by scanning property names) if that key also exists, spelled with dots and dashes, in another source. Otherwise it is read as `app.defaults.key.store` and your default silently stays in place.

- Declare every such key in `application.properties`, for example with a placeholder.
- Name the variable exactly as the env form of that property. `default` instead of `defaults` is enough to be ignored.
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

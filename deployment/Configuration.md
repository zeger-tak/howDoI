# My environment variable is ignored, or stops the startup
With Quarkus and other MicroProfile Config implementations, the name of the variable is derived from the property name: every character that is not a letter or digit becomes `_`, and the result is upper case.

| Property | Environment variable |
|---|---|
| `clients.defaults.key-alias` | `CLIENTS_DEFAULTS_KEY_ALIAS` |

A name that is almost right (`CLIENTS_DEFAULT_KEY_ALIAS`) is usually ignored without a warning. When the application reads all properties under a prefix, such as `clients.`, the wrong name becomes a new entry (`clients.default`) and can fail the validation at startup.

A `${...}` placeholder in `application.properties` with the same wrong name makes it look correct. Compare with the property itself, or write a test that does.

[Quarkus: environment variables](https://quarkus.io/guides/config-reference#environment-variables)

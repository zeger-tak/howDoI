# `Database not up-to-date` during `kc.sh import` after an upgrade
`import` only validates the database schema, it does not migrate it. A normal `start` does migrate by default, but it is too late when your container runs `import` first.

1. Back up the database. Keycloak cannot roll back a migration: to go back to the old version, you have to restore the backup.
2. Deploy once with:
   ```bash
   KC_SPI_CONNECTIONS_JPA__QUARKUS__MIGRATION_STRATEGY=update
   ```
3. Remove the variable after the first successful start. The `import` of the next upgrade then stops again before it touches the database.

[Upgrading guide](https://www.keycloak.org/docs/latest/upgrading/index.html), read it for every version you skip. That `import` only validates is not in the documentation, but in the [default configuration](https://github.com/keycloak/keycloak/blob/main/quarkus/runtime/src/main/resources/application.properties) of Keycloak.

_The steps were not run again for this page._

# Other errors after an upgrade
- Truststore or keystore files: [Keycloak truststores and keystore files](../security/Keycloak-truststore.md#why-does-keycloak-fail-on-its-truststore-or-keystore-files-after-an-upgrade-to-26x)
- Clients reject your tokens: [the `kid` of the signing key changed](../security/Keycloak-keys-and-realm-import.md#why-did-the-kid-of-my-signing-key-change-while-the-key-did-not)

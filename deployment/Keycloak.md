# `Database not up-to-date` during `kc.sh import` after an upgrade
`import` only validates the database schema, it does not migrate it.

1. Back up the database. The old version cannot reliably use a migrated database.
2. Deploy once with:
   ```bash
   KC_SPI_CONNECTIONS_JPA__QUARKUS__MIGRATION_STRATEGY=update
   ```
3. Remove the variable after the first successful start. The next upgrade then stops before it touches the database.

[Upgrading guide](https://www.keycloak.org/docs/latest/upgrading/index.html), read it for every version you skip. The behaviour of `import` was seen in practice.

# `Failed to save truststore` or `Permission denied` at startup (Keycloak 26.7)
Keycloak now trusts the Kubernetes service account CA by default, and writes a combined truststore to `<data dir>/keycloak-truststore.p12`. Do not put your own truststore on that path, for example move it to `/opt/keycloak/certificates/`.

To switch the Kubernetes CA off instead:
```bash
KC_TRUSTSTORE_KUBERNETES_ENABLED=false
```

[Configuring trusted certificates](https://www.keycloak.org/server/keycloak-truststore). The path of the combined truststore was seen in practice.

# `Keystore file ... is not under the realm directory`
Recent versions only load the file of a `java-keystore` key provider from `<data dir>/<realm name>/`. Write or mount the keystore there, for example `/opt/keycloak/data/myrealm/signing.p12`.

[Upgrading guide](https://www.keycloak.org/docs/latest/upgrading/index.html)

# Clients reject my tokens after a restart, because the `kid` changed
A `java-keystore` key provider without a fixed `kid` can get a new, random key ID every time the realm is imported (seen after an upgrade to 26.7). Clients that look up the key by `kid` in the JWKS then no longer find it.

Set it in the realm JSON, in the `config` of the key provider:
```json
"kid": ["${REALM_KEY_ID}"]
```
Make sure the variable is set: an unresolved placeholder is published as literal text. Use the `kid` you publish now, then nothing changes for your clients.

Check after every deployment:
```bash
curl -s https://auth.example.com/realms/myrealm/protocol/openid-connect/certs
```
This was confirmed with a working client, I found no documentation for the `kid` setting.

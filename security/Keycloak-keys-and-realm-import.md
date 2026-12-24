# Keycloak signing keys and realm import

## Why did the `kid` of my signing key change, while the key did not?
Since Keycloak 26.6.0, a `java-keystore` key provider without a configured `kid` gets a random one when it is created. Before that, the `kid` of an RSA or EC key was derived from the public key, so it stayed the same. If the realm is recreated by an import, you now get a new `kid` for the same key. Parties that look up your key by `kid` then reject your tokens or client assertions, often with `invalid_client`.

Pin it in the provider configuration of the realm file:

```json
"config": {
  "keystore": ["${REALM_KEYSTORE_PATH}"],
  "keyAlias": ["signing"],
  "kid": ["${REALM_KEY_ID}"]
}
```

- Use the currently published value the first time, so nobody breaks.
- Let startup fail if the variable is not set, else the literal `${REALM_KEY_ID}` gets published.
- Give a new key a new `kid`.
- The `kid` property is not in the official documentation, this comes from the source. The change was a side effect of [a fix for HMAC keys](https://github.com/keycloak/keycloak/pull/47752), which had a random `kid` after every restart.

A client that signs its own assertions must send exactly the `kid` that is in its published JWKS.

## Why is Keycloak signing with another key than the one in my keystore?
When the keystore of an existing realm cannot be loaded (wrong path, wrong password, missing environment variable), Keycloak can start anyway, log `Failed to load provider` and sign with a generated key.

After a deployment, compare `kid` and `x5c` with what you expect:

```bash
curl https://keycloak.example.org/realms/my-realm/protocol/openid-connect/certs
```

## What does a realm import actually do?
See [Importing and exporting realms](https://www.keycloak.org/server/importExport).

- `kc.sh import` overrides by default (`--override true`): the realm is deleted and created again. Manually added users, sessions and generated keys are lost. Stop all Keycloak nodes first, else they keep working with outdated caches.
- `kc.sh start --import-realm` skips realms that already exist.
- `openid` in `defaultClientScopes` is ignored with `Referenced client scope 'openid' doesn't exist`.
- `"defaultClientScopes": []` is not the same as leaving the key out. Without the key the client gets the default scopes of the realm, which changes the tokens.

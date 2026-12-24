# Keycloak client authentication with `private_key_jwt`

The client signs a JWT ([RFC 7523](https://www.rfc-editor.org/rfc/rfc7523)) and Keycloak verifies it with the keys of that client, often fetched from a `jwks.url`.

## Why does Keycloak not get my keys, while the JWKS URL works in the browser?
Since 26.6.1, Keycloak [does not follow redirects](https://www.keycloak.org/docs/latest/upgrading/index.html#outgoing-http-connections-do-not-follow-redirects) on outgoing calls, so also not for `jwks.url`. The log shows `KC-SERVICES0025 ... status code: 301`, followed by `invalid_client`. Do not switch redirects back on (`allow-redirects`): that option is deprecated and makes server-side request forgery easier.

Check for a redirect and configure the final URL:

```bash
curl -I https://www.example.org/.well-known/jwks.json
```

## Which `aud` does Keycloak accept in a client assertion?
The issuer of the realm, or the URL of one of its endpoints such as the token or introspection endpoint (from the Keycloak 26.7 source).

- These are based on the base URL as Keycloak sees it, so check the hostname and proxy settings.
- Prefer the issuer, that is what the newer OpenID Connect specification requires.
- Send a single string. Several audiences are rejected since 26.2. The server option `allow-multiple-audiences-for-jwt-client-authentication` allows them again, but for all realms. It weakens the check and will be removed.

## Why does Keycloak report `Available kids: '[]'`, while my JWKS contains the `kid`?
The full message starts with `PublicKey wasn't found in the storage`. Keycloak fetched the JWKS, but skipped the key. It only says so at debug level (`org.keycloak.util.JWKSUtils`: `Ignoring JWK key`). Check that the key has:

- `n` and `e`. These are [required for RSA keys](https://www.rfc-editor.org/rfc/rfc7518#section-6.3.1), a certificate chain in `x5c` alone is not enough.
- `"use": "sig"`. A key with another `use` is skipped. A key without `use` is accepted from a `jwks.url`, but not from a JWKS pasted into the client.

```json
{
  "kty": "RSA",
  "use": "sig",
  "kid": "my-key-1",
  "n": "...",
  "e": "AQAB",
  "x5c": ["<leaf>", "<intermediate 1>", "<intermediate 2>"]
}
```

## Why do I get `Path does not chain with any of the trust anchors` while the certificate is valid?
This applies to servers that validate the `x5c` chain, for example with a custom authenticator. Standard `private_key_jwt` does not do that.

The path is built from the `x5c` entries and the trusted certificates only. Publish the leaf first, followed by **all** intermediates. Trusting the issuing intermediate also works, but the verifier then no longer checks whether that intermediate itself is expired or revoked.

_The behaviour on this page comes from the documentation and the source of Keycloak 26.8, it was not run on a server for this page._

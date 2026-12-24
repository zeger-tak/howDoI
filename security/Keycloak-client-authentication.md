# Keycloak client authentication with `private_key_jwt`

The client signs a JWT ([RFC 7523](https://www.rfc-editor.org/rfc/rfc7523)) and Keycloak verifies it with the keys of that client, often fetched from a `jwks.url`.

## Why does Keycloak not get my keys, while the JWKS URL works in the browser?
Keycloak did not follow a redirect for `jwks.url` (observed, not documented). The log shows `KC-SERVICES0025 ... status code: 301`, followed by `invalid_client`.

Check for a redirect and configure the final URL:

```bash
curl -I https://www.example.org/.well-known/jwks.json
```

## Which `aud` does Keycloak accept in a client assertion?
The issuer of the realm, or the URL of one of its endpoints such as the token or introspection endpoint (from the Keycloak 26.7 source).

- These are based on the base URL as Keycloak sees it, so check the hostname and proxy settings.
- Send a single string. Several audiences are rejected, unless the realm setting `allowMultipleAudiencesForJwtClientAuthentication` is on.

## Why does Keycloak report `Available kids: '[]'`, while my JWKS contains the `kid`?
The full message starts with `PublicKey wasn't found in the storage`. Check that the key has `n` and `e`. These are [required for RSA keys](https://www.rfc-editor.org/rfc/rfc7518#section-6.3.1), a certificate chain in `x5c` alone is not enough. Also leave out empty members such as `"key_ops": []`.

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

The path is built from the `x5c` entries and the trusted certificates only. Publish the leaf first, followed by **all** intermediates, or let the verifier trust the issuing intermediate.

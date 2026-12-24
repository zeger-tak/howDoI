# Docker Compose

## Keycloak: the browser and the back end see different issuers
The browser reaches Keycloak through the published port on `localhost`; another container reaches it through the service name. Tokens then carry an issuer that the back end does not accept.

Fix one public address, and let back-end calls keep using the address they came in on:
```yaml
services:
  keycloak:
    environment:
      KC_HOSTNAME: http://localhost:8080   # the published address
      KC_HOSTNAME_BACKCHANNEL_DYNAMIC: "true"
```
The back end must still expect the issuer with the public address.

See [Keycloak: configuring the hostname](https://www.keycloak.org/server/hostname).

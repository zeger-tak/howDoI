# Keycloak truststores and keystore files

Official guide: [Configuring trusted certificates](https://www.keycloak.org/server/keycloak-truststore)

## How do I use a password protected PKCS12 truststore?
`--truststore-paths` (`KC_TRUSTSTORE_PATHS`) accepts PEM files and PKCS12 files **without** a password only. A protected PKCS12 given this way results in an empty truststore.

If the store has a password, pass it as a JVM truststore and include the password:

```bash
export JAVA_OPTS_APPEND="-Djavax.net.ssl.trustStore=/path/to/truststore.p12 \
  -Djavax.net.ssl.trustStoreType=PKCS12 \
  -Djavax.net.ssl.trustStorePassword=$TRUSTSTORE_PASSWORD"
```

Without the password, Keycloak starts without any error, but trusts no CA. Every outgoing HTTPS call, such as fetching the `jwks.url` of a client, then fails.

## Why do I get `PKIX path building failed` for a valid public certificate?
If `javax.net.ssl.trustStore` is set, that file takes the place of the JDK `cacerts` as the default truststore (seen in Keycloak 26.7). Upgrading the base image then brings no new public root certificates.

1. Find the chain of the remote server:
   ```bash
   openssl s_client -showcerts -connect example.org:443 -servername example.org </dev/null
   ```
2. Get the missing root from its issuer and check its validity and SHA-256 fingerprint.
3. Prove it is the missing one: `openssl verify -CAfile root.pem -untrusted intermediates.pem server.pem`
4. Add it to your truststore and restart.

Remember that every entry is trusted for all of Keycloak, not only for one client.

An alternative is to drop the property and give only your private CAs to `--truststore-paths`, so the JDK roots stay in use. I have not tried this.

## How do I inspect and change a PKCS12 truststore safely?
`keytool -list` on an encrypted PKCS12 without the password can show 0 entries. That does not mean the store is empty.

Keep the password off the command line by reading it into an environment variable (PowerShell):

```powershell
$env:TS_PASS = Read-Host
```

```powershell
& "$env:JAVA_HOME\bin\keytool.exe" -list -v -keystore truststore.p12 -storepass:env TS_PASS
```

```powershell
& "$env:JAVA_HOME\bin\keytool.exe" -importcert -keystore truststore.p12 -storepass:env TS_PASS -alias new-root -file root.pem
```

After an import:
- Compare alias, entry type and SHA-256 fingerprint of all old entries with the list from before the change.
- Let the build print the checksum of the truststore file, to prove the new file ended up in the image.

## Why does Keycloak fail on its truststore or keystore files after an upgrade to 26.x?
- **Java keystore key providers** only accept a keystore inside a directory named after the realm, by default `<keycloak home>/data/<realm>/` ([upgrade note](https://www.keycloak.org/docs/latest/upgrading/index.html#files-for-the-java-keystore-provider-should-be-placed-inside-a-fixed-realm-directory)). The base directory can be changed with `spi-keys--java-keystore--keystores-path`.
- **`Permission denied` on `data/keycloak-truststore.p12`**: Keycloak writes a merged truststore to this path (seen in 26.7). Do not place your own read-only file there.
- On Kubernetes the service account CA is trusted by default. Turn this off with `KC_TRUSTSTORE_KUBERNETES_ENABLED=false` if you do not want that.

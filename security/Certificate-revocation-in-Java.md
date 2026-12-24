# Certificate revocation checking in Java

## Why do I get `Could not determine revocation status` without the real cause?
The JDK looks for a new CRL at a URL at most once every 30 seconds (`CHECK_INTERVAL` in [`URICertStore`](https://github.com/openjdk/jdk/blob/master/src/java.base/share/classes/sun/security/provider/certpath/URICertStore.java)), also when the download failed. The attempt that downloads fails with the network error as cause. Calls within the next 30 seconds do not try again and simply find no CRL, so code that looks for an `IOException` in the cause chain misses them.

So the same certificate can give different errors (or results, if you handle some errors as acceptable) depending on the timing.

- Tests that use a new URL each time do not show this. Validate with the same unreachable URL a few times in a row.
- If you need to tell unreachable, expired and invalid CRLs apart, download the CRLs yourself and add them to the `CertStore` of your `PKIXParameters`.
- The default checker only downloads from the CRL distribution points with `-Dcom.sun.security.enableCRLDP=true`. Without it you get this same message on every call. A `PKIXRevocationChecker` that you add to the parameters yourself always downloads.

## How do I check a CRL by hand?
Read the CRL distribution point of every certificate in the chain, except the root:

```bash
openssl x509 -in certificate.pem -noout -text | grep -A4 "CRL Distribution"
```

```bash
curl -o ca.crl http://crl.example.org/ca.crl
```

```bash
openssl crl -inform DER -in ca.crl -noout -lastupdate -nextupdate -CAfile issuer.pem
```

An HTTP 200 does not mean the CRL is usable. It can be correctly signed and expired months ago, so check `nextUpdate`.

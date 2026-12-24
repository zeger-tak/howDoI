# Secrets and field permissions
The example illustrates the point and was not run as written.

## Can someone who may only edit a record get at its stored secret?
Yes, when the record also says where that secret is sent. A role that may change the token URL of a connection can point it to
a server of its own, and the application then delivers the stored secret there. The role never needs to read the secret.

Review permissions field by field, not only per record. Let only the most trusted role set, change or clear the fields that
decide where secrets, tokens or data go:

```java
boolean moved = !Objects.equals(in.tokenUrl(), stored.tokenUrl())
    || !Objects.equals(in.secretRef(), stored.secretRef());
if (moved && !caller.isAdministrator()) {
    throw new ForbiddenException();
}
```

## Can one tenant use the secret of another tenant?
It can when records hold a reference to a secret and all tenants share the same names: a reference in one tenant then resolves
to the secret of another. Scope secret names per tenant, and resolve a reference only within the tenant of the record.

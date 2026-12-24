# Command line arguments

## Why does Maven report an unknown lifecycle phase in PowerShell?

Windows PowerShell can split an unquoted argument at a dot. `-Dapp.db.url=value` then arrives as two arguments, and Maven takes the second one (`.db.url=value`) for a goal or phase.

Quote the whole argument:

```powershell
mvn test '-Dapp.db.url=jdbc:postgresql://localhost:5432/demo'
```

For many arguments, use an array:

```powershell
$mvnArgs = @('-Dapp.db.url=jdbc:postgresql://localhost:5432/demo', '-Dapp.db.user=demo')
mvn test @mvnArgs
```

See [About parsing](https://learn.microsoft.com/powershell/module/microsoft.powershell.core/about/about_parsing).

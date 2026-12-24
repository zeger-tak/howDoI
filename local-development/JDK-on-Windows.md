# JDK on Windows

## `release version N not supported`
The build runs on an older JDK than the project asks for. `java -version` is not enough, because Maven uses `JAVA_HOME`. Check which Java Maven uses:

```powershell
mvn -v
```

Also check for conflicting values:
```powershell
[Environment]::GetEnvironmentVariable('JAVA_HOME', 'Machine')
[Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')   # overrides the machine value
(Get-Command java).Source
```

- Point `JAVA_HOME` at the right JDK, on both levels if both are set.
- Put `%JAVA_HOME%\bin` first on the machine `Path` and remove Oracle's `...\Common Files\Oracle\Java\javapath`.
- Restart terminals and IDEs: running programs keep the old environment.

## `keytool` or `javap` is not found
The JDK's `bin` folder is not on `PATH`.
```bash
"$JAVA_HOME/bin/keytool" -help
```

See [installing Maven and `JAVA_HOME`](https://maven.apache.org/configure.html).

# Local development on Windows: PowerShell 5.1

Traps that mostly hit Claude Code sessions. They apply to Windows PowerShell 5.1 (`powershell.exe`); PowerShell 7 (`pwsh`) behaves differently on several of them.

## A successful command fails with `NativeCommandError`
With `2>&1` (or `2>$null` under `$ErrorActionPreference = 'Stop'`), 5.1 turns every stderr line of a program into an error, even a progress message. Leave the redirect out and check the exit code.

```powershell
git fetch
if ($LASTEXITCODE -ne 0) { exit 1 }
```
See [about_Redirection](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_redirection).

## `Unexpected token` on the first character, or `é` shows as `Ã©`
- `>` writes UTF-16, and `Out-File -Encoding utf8` writes UTF-8 with a BOM. JSON parsers often reject both.
- `Get-Content` reads a file without a BOM as ANSI.
- Output of programs is decoded with the console encoding, which is often not UTF-8.

```powershell
[IO.File]::WriteAllText($path, $text, (New-Object Text.UTF8Encoding $false))   # no BOM; use a full path
Get-Content $path -Encoding UTF8
[Console]::OutputEncoding = [Text.Encoding]::UTF8
```
See [about_Character_Encoding](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_character_encoding).

## A program receives an argument without its double quotes
`'{"a":"b"}'` arrives as `{a:b}`. Pipe the text through stdin, or put it in a file.

```powershell
$OutputEncoding = New-Object Text.UTF8Encoding $false   # the default is ASCII: é arrives as ?
$json | some-program --input -
```
Escaping also works, but only for a value without spaces:
```powershell
some-program $json.Replace('"', '\"')
```
See [about_Parsing](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_parsing).

## A script reports the wrong exit code or return value
- `$LASTEXITCODE` only changes when a program runs. End a successful script with `exit 0`.
- `Write-Error` alone does not give a failing exit code. Use `exit 1`.
- Check `$LASTEXITCODE` before using or caching the output of a program.
- Everything a function writes to the output is part of its return value. Log with `Write-Host`.

```powershell
function Get-Count { Write-Output 'counting'; return 1 }
@(Get-Count).Count   # 2, not 1
```
See [about_Return](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_return) and [automatic variables](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_automatic_variables).

## A JSON array counts as one item
`ConvertFrom-Json` passes the whole array on as one object. Assign it first, then wrap it.

```powershell
@('[1,2,3]' | ConvertFrom-Json).Count        # 1
$items = '[1,2,3]' | ConvertFrom-Json
@($items).Count                              # 3
```
See [ConvertFrom-Json](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.utility/convertfrom-json).

## `running scripts is disabled on this system`
Bypass the execution policy for that one run. A group policy can still block it.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\script.ps1
```
See [about_Execution_Policies](https://learn.microsoft.com/en-us/powershell/module/microsoft.powershell.core/about/about_execution_policies).

## An argument with a dot arrives as two arguments
`-Dapp.url=x` arrives as `-Dapp` and `.url=x`. Quote the whole argument. See [Maven command line arguments](../../maven/Command-line-arguments.md).

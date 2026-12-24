# Keeping a to-do list

For your own open items: the things you noticed during other work and put off.

## How do I keep a long list usable?
One flat list turns into a pile that you cannot pick from. Use one file per item, and let the folder be the status:
```
todo/
  README.md    the rules, and at most 3 links under "Next up"
  ready/       can start now
  waiting/     blocked; the file says on what
  someday/     ideas without a concrete next step
```
Changing the status is moving the file (`git mv`, if the list is in git).

## What do I write down per item?
Enough to pick it up without remembering it:
```markdown
---
title: The export drops the last row of a page
size: S            # S: 30 minutes, M: half a day, L: several days
checked: 2026-01-15
waits-on:          # only in waiting/
---
**Start:** write a test that exports two full pages.

The details, and where the item came from.
```
- The `title` says what it is about in your own words. A ticket number alone tells you nothing later.
- `size` and `Start` are meant to answer "what fits in the 30 minutes that I have?"; that has not been tried for long. Give a large item a small first step.
- Keep "Next up" short and fill it by hand.

## How do I keep the list from going stale?
- Delete an item in the same session in which you finish it, or find out that it no longer applies. Git history keeps it.
- `checked` is the last date you verified that the item is still true. Once a week, verify the ones older than a month.
- Delete `someday` items that you have not looked at for three months.

## How do I get an overview of all items?
Generate it, do not maintain it by hand. Committing the generated table makes every change show up twice in the diff, so ignore the file in git (`todo/INDEX.md` in `.gitignore`).

This PowerShell script, saved in the `todo` folder, writes the overview:
```powershell
$rows = foreach ($folder in 'ready', 'waiting', 'someday') {
    foreach ($file in Get-ChildItem "$PSScriptRoot\$folder" -Filter *.md -ErrorAction SilentlyContinue) {
        $text = Get-Content $file.FullName -Raw -Encoding UTF8
        $title = [regex]::Match($text, '(?m)^title:\s*(.+?)\s*$').Groups[1].Value
        $size = [regex]::Match($text, '(?m)^size:\s*(\w)').Groups[1].Value
        "| $folder | $size | [$title]($folder/$($file.Name)) |"
    }
}
@('| Status | Size | Item |', '|---|---|---|') + $rows |
    Set-Content "$PSScriptRoot\INDEX.md" -Encoding UTF8
```

# Editing files

## "File has not been read yet" or "modified since read"
- A formatter, `sed` or another session changed the file after Claude read it. Let formatters run after the last edit.
- Viewing a file with a shell command only counts for a simple command on one file, such as `cat file` or `grep text file`, without pipes or redirects. A `Read` counts too, unless it was cut short with a `PARTIAL view` notice.

See [Edit tool behavior](https://code.claude.com/docs/en/tools-reference#edit-tool-behavior).

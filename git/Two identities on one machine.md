# How do I use a different SSH key and identity per folder?
See [Configure identity](Configure%20identity.md) for the identity alone. To also select the SSH key, add this at the end of `~/.gitconfig`. A `[user]` section below it would win:
```
[includeIf "gitdir/i:C:/path/to/personal/"]
	path = ~/.gitconfig-personal
```
And in `~/.gitconfig-personal`:
```
[user]
	name = Your Name
	email = your-email@gmail.com
[core]
	sshCommand = ssh -F none -i ~/.ssh/your_personal_key -o IdentitiesOnly=yes
```
`-F none` ignores your SSH config. Without it, keys configured there for `github.com` are offered too, and the wrong account can be used.

This works without a host alias, so remote URLs stay `git@github.com:...`. Remotes that use the alias from [the SSH key page](Configure%20SSH%20key%20on%20windows%20via%20git%20bash.md) stop working in this folder; change them with `git remote set-url origin git@github.com:<owner>/<repo>.git`.

# How do I check which account is used?
```bash
git config user.email         # Run inside a repository in that folder
git config core.sshCommand
ssh -F none -i ~/.ssh/your_personal_key -o IdentitiesOnly=yes -T git@github.com
```
`Permission denied (publickey)` is expected as long as the public key is not added to the account.

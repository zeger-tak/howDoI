# How do I use a different SSH key and identity per folder?
See [Configure identity](Configure%20identity.md) for the identity alone. To also select the SSH key, add to `~/.gitconfig`:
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

This works without a host alias, so remote URLs stay `git@github.com:...`.

# How do I check which account is used?
```bash
git config core.sshCommand    # Run inside a repository in that folder
ssh -F none -i ~/.ssh/your_personal_key -o IdentitiesOnly=yes -T git@github.com
```
`Permission denied (publickey)` is expected as long as the public key is not added to the account.

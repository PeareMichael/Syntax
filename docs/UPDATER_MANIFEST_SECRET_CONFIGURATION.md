# Updater manifest signing secret configuration

## Canonical secret

The manually dispatched personal-use validation workflow prefers the repository Actions secret:

`SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64`

Its value is the Base64 encoding of the PEM-encoded RSA private key. The workflow decodes it into a runner-temporary file with restrictive permissions, validates the key with OpenSSL, derives the public key, and compares it byte-for-byte with the app-pinned public key. The private value and derived private material are never printed or uploaded.

## Compatibility fallback

For migration continuity only, the workflow accepts the older secret name:

`SYNTAX_UPDATE_PRIVATE_KEY`

That legacy value is expected to be PEM text, not Base64. The canonical secret always takes precedence when both are configured. The workflow records only which input path was used, never the value.

## What this does not establish

GitHub's Actions secret values cannot be read through the connected repository integration. Therefore this source change does not establish whether either secret is currently configured, whether either value is correct, or whether a signing run will pass. The manual workflow must be run by an authorized owner after confirming the canonical secret has been provisioned. Do not paste secret material into ChatGPT, issues, pull requests, workflow inputs, or repository files.

This change does not generate, rotate, expose, or alter any signing key. It does not build an APK, publish a release, or authorize distribution.

# SYNTAX — Development Signing Keys and GitHub Actions Secrets

**Status:** Approved development-only preparation plan; keys and secrets not yet created.
**Date:** 24 December 2026
**Repository:** `PeareMichael/Syntax`
**Scope:** Disposable development identities for validating update and plugin signing workflows. These are not production/personal-use release identities.

## 1. Approved scope

The owner explicitly approved creation of two separate development-only identities and storage of their private material in GitHub Actions encrypted repository secrets:

1. Android development APK signing keystore.
2. Ed25519 plugin development publisher key.

This approval does not authorise a production key, a release, deployment, merge, or any signing operation. Any build remains separately approval-gated. Each actual signing operation remains separately approval-gated.

## 2. Required separation

Never reuse or derive one key from the other.

- Android key: used only by the Android Gradle signing configuration for development APK update-continuity tests.
- Plugin key: used only by the plugin package signer/verifier test path.
- Neither key is a production publisher identity.
- The Android debug build's existing automatic debug key remains separate and must not be confused with the approved development keystore.

## 3. Planned repository secret names

The workflow integration should use these exact names unless a reviewed implementation demonstrates a concrete incompatibility:

### Android development keystore

- `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64` — base64-encoded JKS or PKCS12 keystore bytes.
- `SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD` — keystore password.
- `SYNTAX_DEV_ANDROID_KEY_ALIAS` — key alias.
- `SYNTAX_DEV_ANDROID_KEY_PASSWORD` — key password.

The keystore format, alias and passwords must be generated together and recorded only in encrypted repository secrets. The workflow must decode the keystore into a runner-temporary path, set restrictive file permissions, and delete it in an unconditional cleanup step. It must never upload the keystore, print its contents, or echo passwords.

### Plugin development identity

- `SYNTAX_DEV_PLUGIN_ED25519_PRIVATE_KEY_PKCS8_BASE64` — Ed25519 private key in PKCS#8 DER, base64 encoded.

The matching Ed25519 public key is not secret. Record its exact encoded form and SHA-256 fingerprint in a reviewed, non-secret trust-fixture file only after the keypair is generated and verified. Do not commit the private key.

## 4. Workflow requirements before secrets are populated

- Do not make a workflow that prints, uploads, caches, or otherwise exposes private key material.
- Do not attempt to store secrets by committing them, placing them in workflow inputs, or writing them to artifacts.
- CI must fail closed when a required secret is absent or malformed.
- Restrict signing jobs to trusted manual dispatch or protected refs; never expose secrets to untrusted pull-request code.
- Keep validation/test jobs without signing credentials.
- Do not start a build or signing job without the separate required approval.
- Add redaction-safe checks that verify only presence, decoding success, key type, alias/certificate metadata and public-key fingerprint. Never log secret values.
- Use disposable development identities only. Do not use these keys for a public release or personal-use release.

## 5. Provisioning limitation and next implementation step

The available GitHub integration can read and write repository files and inspect Actions workflows, but it does not expose GitHub's repository Actions-secrets write API or the required public-key encryption operation. Therefore it cannot directly create or update repository secrets.

The GitHub web UI can accept a secret value, but it cannot generate the key material itself. A safe end-to-end provisioning path must generate the keypairs in a controlled environment and transfer them directly into GitHub's encrypted secret store without putting private values in chat, source control, workflow logs, artifacts or ordinary workflow inputs.

Do not create placeholder secrets or a workflow that prints generated private keys. Do not claim provisioning is complete until each secret is present and a redaction-safe workflow verifies its format.

## 6. Current state

- No development keypair or keystore has been generated.
- No GitHub Actions secret has been created or changed.
- No workflow has been modified to consume these secrets.
- No build, APK signing operation, merge, release or deployment has occurred.

The Android updater and plugin signing implementations remain unfinished. This document records the approved development-key boundary and the exact intended secret interface; it does not claim either feature works.


## 7. Clarification: development versus production custody

This plan is the explicit exception for disposable development identities only:

- **Development Android key:** may be stored in the five GitHub Actions encrypted repository secrets above, solely for controlled development/update-continuity validation. It must not be used for public or personal-use release distribution.
- **Development plugin key:** may be stored in its separate Actions secret, solely for plugin signature test fixtures and controlled development validation.
- **Production/personal-use Android signing key:** remains owner-controlled and outside GitHub and CI. It requires a separately approved custody, backup and recovery plan.
- **Production plugin publisher identity:** requires a separately accepted plugin trust and publisher-custody policy.

For consistency, use **PKCS12** for the development Android keystore. Generate it with an explicit `-storetype PKCS12`; use the same strong random password for the store and key because PKCS12 commonly normalises these password fields. Populate both password secret names with that same value. Do not leave the format as an implementation-time choice.

## 8. Safe provisioning procedure (owner-controlled environment)

The GitHub connector used for repository work cannot create Actions secrets. A provisioning operator must therefore use an authenticated GitHub CLI session with sufficient repository Actions-secret administration permission, or the GitHub web UI after generating the values in a secure environment.

Preferred CLI route, only if the owner has an available trusted Codespace or workstation:

1. Create a short-lived private working directory with owner-only permissions. Generate all material there; never generate keys in a repository checkout.
2. Generate a disposable PKCS12 Android development keystore using JDK 17 `keytool`, explicitly selecting PKCS12, alias `syntax-dev`, RSA 2048 or stronger, and a random high-entropy password. Keep the keystore and password files readable only by the provisioning account.
3. Generate an independent Ed25519 keypair with OpenSSL. Export the private key as PKCS#8 DER and base64-encode those DER bytes for the named private-key secret. Export the public key as DER, calculate its SHA-256 fingerprint over the DER bytes, and retain only the public key and fingerprint for the repository trust fixture.
4. Use `gh secret set SECRET_NAME --repo PeareMichael/Syntax` with each secret value supplied through standard input from its protected temporary file. Do not place secret values in command arguments, shell history, chat, repository files, workflow inputs, logs or artifacts. Confirm the CLI reports success; use `gh secret list` to confirm names only.
5. Locally verify the keystore can be opened, its alias and certificate are present, the Ed25519 private key parses as PKCS#8, and the derived public key matches the generated public key. Never print private material.
6. Record the public Ed25519 key encoding and SHA-256 fingerprint in a non-secret trust fixture only after independent derivation and verification.
7. Remove temporary private files using a cleanup trap, close the provisioning environment, and retain no private key copies outside the encrypted repository secret store. This is a development-key disposal rule, not a production backup policy.

If Codespaces is unavailable, requires paid usage, or lacks the required repository permission, stop and use another owner-approved secure environment. Do not assume Codespaces access or billing entitlement. Do not ask the user to paste private values into chat. Secret names can be confirmed through GitHub CLI, but GitHub does not reveal stored secret values; validation of actual secret decoding in CI would require a separate redaction-safe validation workflow and its own review before it is added or run.

## 9. Verification and completion criteria

Provisioning is not complete merely because the secret names exist. Completion requires all of the following evidence:

- the four Android secret names and the Ed25519 private-key secret name appear in the repository Actions secret list;
- the generated Android PKCS12 keystore and alias were locally reopened and validated;
- the Ed25519 PKCS#8 private key was parsed and its derived public-key bytes/fingerprint match the recorded public key;
- the public key fixture is read back from GitHub and independently fingerprint-checked;
- a later, separately reviewed redaction-safe workflow validates the stored secret formats without printing or uploading private values;
- no production identity, signing operation, APK build, merge, release or deployment is implied by this development-only provisioning completion.

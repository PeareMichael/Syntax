# SYNTAX — Development Signing Keys and GitHub Actions Secrets

**Status:** Development identities generated and locally validated; GitHub Actions secret provisioning pending.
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

The Android development keystore is PKCS12 with alias `syntax-dev-apk`; the key and keystore passwords are identical generated values. The secret values are prepared for direct entry into GitHub Actions. Do not put private values in this repository. The workflow must decode the keystore into a runner-temporary path, set restrictive file permissions, and delete it in an unconditional cleanup step. It must never upload the keystore, print its contents, or echo passwords.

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

- Android PKCS12 development keystore generated and locally opened successfully; alias and certificate metadata verified.
- Ed25519 PKCS#8 DER development private key generated and parsed; matching public key and SHA-256 fingerprint derived.
- Five secret values prepared for manual entry; GitHub Actions secret presence is not yet verified.
- No workflow has yet been modified to consume these secrets.
- No build, APK signing operation, merge, release or deployment has occurred.

The Android updater and plugin signing implementations remain unfinished. This document records the approved development-key boundary and the exact intended secret interface; it does not claim either feature works.

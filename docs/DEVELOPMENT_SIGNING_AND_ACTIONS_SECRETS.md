# SYNTAX — Development APK Signing and GitHub Actions Secrets

**Status:** Historical provisioning guide; development identities were created and successfully validated read-only. No APK has been signed with the development identity by that verification.  
**Purpose:** Produce installable, repeatably updateable development builds for owner testing.  
**Application ID:** `com.pearemichael.syntax`

## Development signing identity

The first installable test APK should use a dedicated, persistent SYNTAX development signing identity. The same development identity must be used for every subsequent development APK intended to update that installation.

This is distinct from a future production/release identity. Do not use another project's key. Do not treat a development-signed APK as a public production release.

A development APK can be installed on the owner's Android device and updated by later APKs signed with the same development key. Replacing it with a differently signed production APK may require uninstalling the development build first, which can remove app data. Plan that transition deliberately.

## GitHub Actions secrets required

Repository: `PeareMichael/Syntax`  
Location: **Settings → Secrets and variables → Actions**

Create these four repository Actions secrets:

| Secret name | Value |
|---|---|
| `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64` | Base64-encoded PKCS12 keystore bytes |
| `SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD` | PKCS12 keystore password |
| `SYNTAX_DEV_ANDROID_KEY_ALIAS` | Alias inside the keystore |
| `SYNTAX_DEV_ANDROID_KEY_PASSWORD` | Private-key password (for PKCS12, use the same password as the store password) |

The release workflow reads these names only. It does not generate a key. If a required secret is absent or invalid, the workflow fails before signing.

For the later plugin-publisher workflow, the separately scoped secret name is `SYNTAX_DEV_PLUGIN_ED25519_PRIVATE_KEY_PKCS8_BASE64`. It is not used by the Android APK workflow and must never be reused as the APK signing key.

## GitHub-based provisioning

Use a private, owner-controlled GitHub Codespace or another trusted GitHub-hosted terminal already authenticated to this repository. Do not paste secret values into chat, commits, issues, terminal transcripts or logs.

1. Generate one PKCS12 keystore for the SYNTAX development identity with `keytool`. Use a dedicated alias such as `syntax-dev`, RSA 3072-bit key material, and a long validity period suitable for ongoing device testing.
2. Generate a strong random password in the terminal and use that same password for the PKCS12 store and key.
3. Base64-encode the keystore without line breaks.
4. Add the four values above as repository Actions secrets using GitHub's secret interface or authenticated GitHub CLI. Supply secret values through standard input rather than command-line arguments where supported.
5. Keep a user-controlled copy of the exact keystore file and its password in a safe place if future device updates must remain compatible. Do not regenerate the key for routine troubleshooting.
6. Verify only non-secret facts: the secret names exist, the keystore opens, the alias exists, and the certificate SHA-256 fingerprint can be recorded. Never print or expose the private key or passwords.
7. Remove temporary plaintext/base64 working files from the Codespace after successful provisioning.

### Example Codespaces provisioning commands

Run these in a private Codespace terminal opened for `PeareMichael/Syntax`. The password is generated inside the terminal and is not hard-coded into the commands.

```bash
umask 077
mkdir -p "$HOME/syntax-dev-signing"
cd "$HOME/syntax-dev-signing"

STORE_PASSWORD="$(openssl rand -hex 32)"
KEY_ALIAS="syntax-dev"

keytool -genkeypair -noprompt \
  -storetype PKCS12 \
  -keystore syntax-dev.p12 \
  -storepass "$STORE_PASSWORD" \
  -keypass "$STORE_PASSWORD" \
  -alias "$KEY_ALIAS" \
  -keyalg RSA -keysize 3072 -validity 3650 \
  -dname "CN=SYNTAX Development"

base64 -w0 syntax-dev.p12 | gh secret set SYNTAX_DEV_ANDROID_KEYSTORE_BASE64 --repo PeareMichael/Syntax
printf '%s' "$STORE_PASSWORD" | gh secret set SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD --repo PeareMichael/Syntax
printf '%s' "$KEY_ALIAS" | gh secret set SYNTAX_DEV_ANDROID_KEY_ALIAS --repo PeareMichael/Syntax
printf '%s' "$STORE_PASSWORD" | gh secret set SYNTAX_DEV_ANDROID_KEY_PASSWORD --repo PeareMichael/Syntax

gh secret list --repo PeareMichael/Syntax
keytool -list -v -storetype PKCS12 -keystore syntax-dev.p12 \
  -storepass "$STORE_PASSWORD" -alias "$KEY_ALIAS" | grep -E 'Alias name:|SHA256:'
```

Before deleting the Codespace, download `syntax-dev.p12` through the Codespaces file explorer and keep the exact file for future same-key updates. Keep the password available to the owner. Do not commit either item.

The GitHub repository connection available to this assistant does not expose Actions secret values or provide a secret-write action. Therefore these four values must be entered through GitHub by the owner; their contents must never be sent in this chat.

## Workflow and approval

Workflow: `.github/workflows/android-release-only.yml`

It is manual-only and requires the exact dispatch input:

`I explicitly approve one signed SYNTAX development release APK build and release unit tests`

The workflow:
- Checks out the exact dispatched commit.
- Runs `testReleaseUnitTest` and `assembleRelease`, without debug APK or debug test tasks.
- Uses the four development signing secrets to sign the release-variant APK.
- Verifies package ID and APK signature, records signer certificate metadata and APK SHA-256, and uploads the signed APK plus test evidence.
- Deletes the temporary keystore copy from the runner when the signing step exits.

The exact workflow/branch/commit and signing plan must still be explicitly approved in chat before dispatch. The workflow's approval input is an additional gate, not a substitute for that approval.

## Current state — corrected 25 December 2026

- [x] Development signing workflow source prepared and read back.
- [x] Development Android keystore created by the owner.
- [x] Four Android Actions secrets and the development Ed25519 identity were validated by a successful read-only workflow run.
- [x] Android PKCS12 decoding, store/password/alias access and private-key validity were verified without exposing values.
- [x] Ed25519 PKCS#8 parsing and derived public-key match were verified.
- [x] Exact evidence read back: workflow run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730), run number 3; branch `main`; exact commit `a2048666622faca350bfbce7822745f835f12553`; job `159760552258`, success.
- [ ] Exact APK build/signing plan approved for a future operation.
- [ ] Signed development release APK built and signed on an approved commit.
- [ ] APK installed and browser runtime tested on the Android device.
- [ ] Same-key update tested with a subsequent development APK.

The read-only verification closes the development-identity provisioning priority. It did not build or sign an APK, upload a build artifact, publish a release, deploy or merge anything. Do not ask the owner to recreate or re-enter these already verified development secrets. No secret values are recorded in this document.

The production/release signing identity and production plugin publisher trust remain separate from the development identities and are governed by their own explicit approval requirements.


## Goal -1 integration disposition — 25 December 2026

The release-oriented workflows described in this document (`android-release-only.yml` and `android-working-release.yml`) remain preserved on the original recovery branch as reference material. They were not copied into the active Goal -1 branch. Goal -1 currently carries one explicitly gated debug/API 35 build workflow plus a separate JVM-only test workflow. No release APK was built from Goal -1 and no signing operation was initiated during consolidation.

Development identity verification remains read-only evidence from run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730). The owner does not need to recreate or re-enter the configured secrets. Any future signed development APK still requires the exact build/signing plan and separate explicit approval; this document does not authorise dispatch or signing.

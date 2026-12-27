# SYNTAX GitHub Update Manifest

**Status:** Manifest discovery, RSA signature verification, APK digest/package/version/signer verification and Android installer handoff are implemented in source. The app's RSA publisher public key is pinned in `browser_update_public_key`. The matching private-key secret's presence and value remain unverified because Actions secret values are not exposed through the repository integration. No signed update release is currently published.

## Current personal-use candidate

- Package: `com.pearemichael.syntax`
- Installed owner-device baseline: `0.2.4` / versionCode `6` (owner-reported; mirrored in the workflow as `INSTALLED_BASELINE_VERSION_CODE`).
- Current preparation candidate: `0.2.5` / versionCode `7`.
- Planned release tag: `v0.2.5`.
- APK asset: `syntax.apk`.
- Manifest asset: `syntax-update.json`.
- Planned APK URL: `https://github.com/PeareMichael/Syntax/releases/download/v0.2.5/syntax.apk`.

The candidate must be strictly newer than the installed baseline. These values describe the current preparation branch and manual validation workflow; they do not establish that an APK has been built, signed, installed or published.

## Discovery

The Android app queries the official GitHub latest-release API:

`https://api.github.com/repos/PeareMichael/Syntax/releases/latest`

The release must contain an asset named `syntax-update.json`. The manifest asset and APK URL are constrained to HTTPS GitHub release-download paths for `PeareMichael/Syntax`. The current installed updater's GitHub redirect allowlist accepts only the literal APK filename `syntax.apk` (not `syntax-0.2.5.apk`); keep that stable asset name unless the app's allowlist is changed in a separately qualified app update. Manifest discovery redirects are restricted to GitHub's release asset hosts. The APK digest and pinned publisher signature remain the trust controls for the downloaded bytes.

## Manifest fields

```json
{
  "packageName": "com.pearemichael.syntax",
  "versionCode": 7,
  "versionName": "0.2.5",
  "apkUrl": "https://github.com/PeareMichael/Syntax/releases/download/v0.2.5/syntax.apk",
  "sha256": "<64 lowercase hexadecimal characters>",
  "signature": "<base64 RSA signature>"
}
```

The signature algorithm is RSA with SHA-256. The signed UTF-8 payload is exactly:

```text
packageName
versionCode
versionName
apkUrl
sha256
```

There is one newline between fields and no trailing newline. The digest is lowercased before canonicalisation. The signature covers the package identity, version, exact APK URL and APK digest. The parser rejects unknown fields and fails closed on malformed or invalid signatures.

## Publisher trust and key custody

- The app reads its pinned X.509-encoded RSA public key (Base64) from Android string resource `browser_update_public_key`.
- The manual personal-use validation workflow checks the updater private key against the public key pinned in the app.
- Canonical Actions secret: `SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64`, containing Base64-encoded PEM private-key text.
- Migration fallback: `SYNTAX_UPDATE_PRIVATE_KEY`, containing PEM text. The canonical secret takes precedence if both are configured.
- The workflow validates the private key and derives its public key for comparison; it records which input path was used, not the secret value.
- The app resource public key and workflow's expected public key were read back and found to match. The actual private-key secret value and key-pair match have **not** been verified in this review.
- Never commit or print private keys. Never generate a replacement key, rotate the trust anchor, or fetch a replacement trust key from the update manifest.
- Any future trust-anchor change requires a separately approved migration/rotation design and an app update.

## APK verification and install handoff

The app:
1. Checks the signed manifest and rejects an unconfigured key, invalid signature, wrong package, invalid version, unsafe URL or malformed digest.
2. Downloads the APK using Android DownloadManager with a 250 MiB limit.
3. Checks the downloaded bytes against the signed SHA-256 digest.
4. Inspects the APK package name, version code and version name.
5. Compares APK signing-certificate digests with the installed SYNTAX app, preserving Android signing-identity continuity.
6. Opens Android's package installer using a private FileProvider content URI. Android presents the final installation confirmation; SYNTAX never silently installs an update.

The app may need the user to enable its Android “Install unknown apps” permission. This is separate from, and does not replace, Android's final installer confirmation.

## Current blockers and limitations

- The configured updater private-key secret has not been verified against the pinned public key. Do not change, expose or rotate existing signing material.
- No signed update manifest and APK have been published together in a GitHub release; the repository Releases API was empty at the last read-back.
- The current preparation branch targets version code `7` / version name `0.2.5`, tag `v0.2.5` and asset `syntax.apk`; `0.2.4` / versionCode `6` is the installed owner-reported baseline, not the candidate.
- The current workflow is a manual validation workflow. It creates a short-lived CI artifact containing `syntax.apk`, `syntax-update.json` and release evidence, and does not create or publish a GitHub release. Its artifact paths are checked by the no-secrets validator. Signing secrets are step-scoped, not job-scoped. It must not be treated as permission to publish a release.
- Download/cancel lifecycle, process-death recovery and real Android installer behaviour still require physical-device validation. Unit tests are not a substitute.
- The latest no-emulator CI workflow did not assemble an APK, run an emulator/device, or execute the manual signed validation workflow.

## Acceptance sequence

1. Preserve all existing Android and updater signing material.
2. Review and test source changes without running a build or release workflow unless separately approved.
3. At an explicitly approved release-validation point, have the authorized owner confirm the canonical Actions secret is provisioned, then verify it against the already-pinned public key without modifying either.
4. Only after that separate authorization, run the manual workflow to build the version `0.2.5` / version-code `7` candidate, verify the existing Android signing identity, APK metadata/alignment/signature/digest, and generate/verify the signed manifest.
5. Inspect the resulting short-lived artifact and evidence. This workflow does not publish a GitHub release.
6. After separate release-publication authorization, publish the matching APK and `syntax-update.json` under tag `v0.2.5`.
7. Validate discovery, signature, digest, package, version and signer checks on the physical phone; confirm Android's installation prompt and verify the installed version after the user accepts.
8. Keep publication, merge and deployment behind their separate approval boundaries.

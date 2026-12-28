# SYNTAX GitHub Update Manifest

**Status:** Manifest discovery, RSA signature verification, APK digest/package/version/signer verification and Android installer handoff are implemented in source. The app's RSA publisher public key is pinned in `browser_update_public_key`. The matching private-key secret's presence and value remain unverified because Actions secret values are not exposed through the repository integration. The latest published stable release is signed candidate `v0.2.5` / versionCode `7`, published 28 December 2026 with `syntax.apk`, `syntax-update.json` and `release-evidence.txt`; the current Device 1 source candidate is `v0.2.6` / versionCode `8` and has not yet been signed or published.

## Current personal-use candidate

- Package: `com.pearemichael.syntax`
- Candidate version: `0.2.6`
- Candidate version code: `8`
- Planned release tag: `v0.2.6`
- APK asset: `syntax.apk`
- Manifest asset: `syntax-update.json`
- Planned APK URL: `https://github.com/PeareMichael/Syntax/releases/download/v0.2.6/syntax.apk`

The candidate version must be strictly newer than the version installed on the receiving device. These values describe the current consolidated Device 1 source candidate; they do not establish that an APK has been built, signed, installed or published.

## Discovery

The Android app queries the official GitHub latest-release API:

`https://api.github.com/repos/PeareMichael/Syntax/releases/latest`

The release must contain an asset named `syntax-update.json`. The manifest asset and APK URL are constrained to HTTPS GitHub release-download paths for `PeareMichael/Syntax`. Manifest discovery redirects are restricted to GitHub's release asset hosts. The APK digest and pinned publisher signature remain the trust controls for the downloaded bytes.

## Manifest fields

```json
{
  "packageName": "com.pearemichael.syntax",
  "versionCode": 8,
  "versionName": "0.2.6",
  "apkUrl": "https://github.com/PeareMichael/Syntax/releases/download/v0.2.6/syntax.apk",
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
- The latest published release read back during the consolidation is `v0.2.5` / versionCode `7`; no `v0.2.6` signed candidate or matching manifest/APK release has been built or published.
- The current U1 source-derived signed review-bundle workflow reads version code `8` / version name `0.2.6` from `app/build.gradle`, targets tag `v0.2.6` and emits the updater-compatible asset `syntax.apk`. This supersedes obsolete versioned APK asset naming in earlier revisions of this document.
- The current workflow is a manual validation workflow. It creates a short-lived CI artifact and does not create or publish a GitHub release. It must not be treated as permission to publish a release.
- Download/cancel lifecycle, process-death recovery and real Android installer behaviour still require physical-device validation. Unit tests are not a substitute.
- The latest no-emulator CI workflow did not assemble an APK, run an emulator/device, or execute the manual signed validation workflow.

## Acceptance sequence

1. Preserve all existing Android and updater signing material.
2. Review and test source changes without running a build or release workflow unless separately approved.
3. At an explicitly approved release-validation point, have the authorized owner confirm the canonical Actions secret is provisioned, then verify it against the already-pinned public key without modifying either.
4. Only after that separate authorization, run U1 on `main` to build the source-derived version `0.2.6` / version-code `8` candidate, verify the existing Android signing identity, APK metadata/alignment/signature/digest, and generate/verify the signed manifest.
5. Inspect the resulting short-lived artifact and evidence. This workflow does not publish a GitHub release.
6. After separate release-publication authorization, publish the matching APK and `syntax-update.json` under tag `v0.2.6`.
7. Validate discovery, signature, digest, package, version and signer checks on the physical phone; confirm Android's installation prompt and verify the installed version after the user accepts.
8. Keep publication, merge and deployment behind their separate approval boundaries.

# SYNTAX GitHub Update Manifest

**Status:** Manifest discovery, RSA signature verification, APK digest/package/version/signer verification and Android installer handoff are implemented in source. The app's RSA publisher public key is pinned in `browser_update_public_key`. The matching private-key secret has not been verified in this review; no secret was read, changed or rotated. No signed update release is currently published.

## Discovery

The Android app queries the official GitHub latest-release API:

`https://api.github.com/repos/PeareMichael/Syntax/releases/latest`

The release must contain an asset named `syntax-update.json`. The manifest asset and APK URL are constrained to HTTPS GitHub release-download paths for `PeareMichael/Syntax`. Manifest discovery redirects are restricted to GitHub's release asset hosts. The APK digest and pinned publisher signature remain the trust controls for the downloaded bytes.

## Manifest fields

```json
{
  "packageName": "com.pearemichael.syntax",
  "versionCode": 2,
  "versionName": "0.2.0",
  "apkUrl": "https://github.com/PeareMichael/Syntax/releases/download/v0.2.0/syntax-release.apk",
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
- The personal-release workflow contains an expected public-key value and checks the configured `SYNTAX_UPDATE_PRIVATE_KEY` secret against it at workflow runtime.
- The public key in the app resource and the expected public key in that workflow were read back and found to match.
- The private-key secret's actual value and key-pair match have **not** been verified in this review. The secret must remain untouched unless the user explicitly authorises otherwise.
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

- The private updater key secret has not been verified against the pinned public key. The existing secret is not to be changed or rotated.
- No signed update manifest and APK have been published together in a GitHub release.
- The app configuration and manual personal-release workflow are now aligned on candidate version code `2` / version name `0.2.0`, intended to update an installed version-1 foundation build. This candidate has not yet been built or signed by the protected manual workflow, and no signed manifest has been published.
- The current release workflow is a manual validation workflow. It must not be treated as permission to publish a GitHub release.
- Download/cancel lifecycle, process-death recovery and real Android installer behaviour still require physical-device validation. Unit tests are not a substitute.
- A prior personal-use APK signing validation confirmed Android signing identity continuity; it did not prove the updater publisher-key pair, a live signed manifest, update download, installer handoff or physical-device update acceptance.

## Acceptance sequence

1. Preserve all existing Android and updater signing material.
2. Review and test source changes without running a build or release workflow unless separately approved.
3. At an explicitly approved release-validation point, verify the existing updater secret against the already-pinned public key without modifying either.
4. Build the version-2 (`0.2.0`) candidate with a version code greater than the installed version; verify the signed manifest and exact APK digest.
5. Validate discovery, signature, digest, package, version and signer checks on the physical phone.
6. Confirm Android's installation prompt and verify the installed version after the user accepts.
7. Keep publication, merge and deployment behind their separate approval boundaries.

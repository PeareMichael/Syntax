# SYNTAX GitHub Update Manifest

**Status:** Verifier and update handoff are implemented in source; publisher trust anchor remains unconfigured and signed update acceptance remains blocked. No update can be authorised until a dedicated RSA public key is pinned.

## Discovery

The Android app queries the official GitHub latest-release API:

`https://api.github.com/repos/PeareMichael/Syntax/releases/latest`

The release must contain an asset named `syntax-update.json`. Both the manifest asset and APK URL are constrained to HTTPS GitHub release-download paths for `PeareMichael/Syntax`. Redirects are restricted to GitHub's release asset hosts.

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

There is one newline between fields and no trailing newline. The digest is lowercased before canonicalisation. The signature covers the package identity, version, exact APK URL and APK digest.

## Publisher key

The app reads the pinned X.509-encoded RSA public key (Base64) from Android string resource `browser_update_public_key`. It is currently empty, so the verifier fails closed. Before the first release:
1. Generate/approve a dedicated publisher signing key outside the repository.
2. Keep the private key offline or in a protected release secret; never commit it.
3. Pin only the public key in the app.
4. Sign the canonical payload with the private key and publish the manifest beside the APK.
5. Test a real signed release end-to-end before enabling update claims.

Changing the pinned key requires an app update or a separately designed key-rotation procedure. Do not fetch a replacement trust key from the same untrusted manifest.

## APK verification and install handoff

The app:
1. Checks the signed manifest and rejects an unconfigured key, invalid signature, wrong package, invalid version, unsafe URL or malformed digest.
2. Downloads the APK using Android DownloadManager with a 250 MiB limit.
3. Checks the downloaded bytes against the signed SHA-256 digest.
4. Inspects the APK package name, version code and version name.
5. Compares APK signing-certificate digests with the installed SYNTAX app.
6. Opens Android's package installer using a content URI. Android presents the final installation confirmation; SYNTAX never silently installs an update.

The app may need the user to enable its Android “Install unknown apps” permission. This is a separate system permission and does not replace the final installer confirmation.

## Current limitations

- No publisher public key is pinned.
- No signed release asset has been published on the protected/default branch.
- A personal-use release APK was assembled and signed using the existing authorised Android development key in run [51781960359](https://github.com/PeareMichael/Syntax/actions/runs/51781960359); this did not validate the update-manifest RSA trust anchor, release asset publication, DownloadManager flow or device installation.
- The implementation is source-only until the release key, signed asset and authorised runtime evidence exist.


## Verified signing/build boundary — 25 December 2026

The existing Android APK-signing identity is distinct from the RSA update-manifest trust anchor. Release validation run `51781960359` confirmed the installed keystore fingerprint and signed APK continuity; this does not satisfy the updater publisher-authentication requirement. Do not place a public APK in a public Actions artifact or release until the exact distribution model is approved and the RSA trust anchor is established.
# SYNTAX updater integration readiness

**Status:** Integration preparation only. No APK build, signing operation, key generation or key configuration is performed by this work.

## Existing source components

- `BrowserUpdateChecker`: discovers the latest official GitHub release, validates trusted HTTPS endpoints and verifies the signed manifest using the pinned publisher public key resource.
- `BrowserUpdateManifest`: strict manifest parsing, RSA/SHA-256 signature verification, package/version checks and APK digest verification.
- `BrowserUpdateInstaller`: downloads to app-controlled storage, verifies the digest, package ID, version and installed signing certificate, then exposes the verified DownloadManager content URI for Android's installer handoff.
- `browser_update_public_key`: intentionally empty. Verification fails closed until the owner approves creation and custody of a separate updater-publisher identity and the corresponding public key is reviewed.

## Required application integration

1. Add a browser-owned **Check for updates** entry in Settings/About.
2. Run release discovery and download/verification on a bounded background executor; never block the UI thread.
3. Present candidate version and release notes before downloading.
4. Show progress and allow cancellation; do not treat a completed download as verified.
5. Invoke the Android package installer only after manifest signature, SHA-256, package ID, version and signer continuity checks pass.
6. Respect Android's package-install confirmation and any required per-app install permission. No silent-install promise.
7. Observe installer result where supported; on next launch verify installed version. Never uninstall first; in-place package updates preserve app data when package ID and signing identity remain compatible.
8. Keep the current installed app and user data untouched on cancellation or failure; clean only temporary staged files.
9. Add tests for UI state, executor/error handling, cancellation, install permission denial, installer handoff, and post-update version verification.

## Security boundary

The updater publisher RSA key is distinct from the Android APK signing key and any plugin publisher key. Do not generate, store, configure, rotate or expose a private publisher key as part of source preparation. The updater remains disabled/fail-closed while the trusted public key is absent. A checksum without an authenticated manifest is not publisher authentication.

## Acceptance gate

- [ ] Owner approves creation/custody of a dedicated updater publisher identity.
- [ ] Public key fingerprint and encoded public key are reviewed and configured.
- [ ] Signed release manifest is produced by a controlled process and independently verified.
- [ ] End-to-end tests cover discovery through installer handoff.
- [ ] Physical-phone update test confirms Android confirmation and app-data continuity.
- [ ] Failure/cancellation paths preserve the installed app and user data.
- [ ] Only after source review and test acceptance may a signed APK be built.

## Verified implementation gaps from source review

- No Settings/About action currently invokes `BrowserUpdateChecker.checkForUpdate`; discovery is not user-accessible in the browser UI.
- `BrowserUpdateInstaller.downloadAndVerify` is explicitly blocking and polls DownloadManager. It must be called only from a worker, and currently has no caller-provided cancellation/progress callback.
- The current installer helper returns a DownloadManager content URI after checks, but a complete ActivityResult/installer-permission flow and post-install result handling are not yet integrated.
- Add tests for worker dispatch, progress/cancel, download cleanup on every failure, installer permission denial, and re-checking the installed version after returning from Android's package installer.
- A focused JVM test now locks in the fail-closed behaviour when the publisher public key is empty. This does not make updater discovery or installation operational.

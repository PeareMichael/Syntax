# SYNTAX updater integration readiness

**Status:** Partial application integration exists; the end-to-end updater is not yet release-ready. No APK build, signing operation, key generation or key configuration is performed by this work.

## Existing source components

- `BrowserUpdateChecker`: discovers the latest official GitHub release, validates trusted HTTPS endpoints and verifies the signed manifest using the pinned publisher public key resource.
- `BrowserUpdateManifest`: strict manifest parsing, RSA/SHA-256 signature verification, package/version checks and APK digest verification.
- `BrowserUpdateInstaller`: downloads through Android DownloadManager, verifies the digest, package ID, version and installed signing certificate, then exposes the verified DownloadManager content URI for Android's installer handoff.
- `browser_update_public_key`: intentionally empty. Verification fails closed until the owner approves creation and custody of a separate updater-publisher identity and the corresponding public key is reviewed.
- `MainActivity.showSettings()`: already exposes a **Check for updates** action.
- `MainActivity.checkForUpdates()`: already performs release discovery on a worker thread and presents verified update availability.
- `MainActivity.downloadAndVerifyUpdate()`: already downloads/verifies on a worker thread and asks before handing the APK to Android.
- `MainActivity.prepareUpdateInstall()`: already handles Android's per-app unknown-source install permission and user-confirmed installer handoff.

## Remaining application integration

1. Replace the current non-cancellable waiting dialogs with visible download progress and a working cancel action.
2. Make cancellation interrupt the worker, remove the active DownloadManager request and clean temporary staged files without touching the installed app or browser data.
3. Ensure worker completion cannot update a dismissed Activity; handle Activity destruction/recreation and duplicate update actions safely.
4. Keep the verified APK staged only until the user chooses to continue or cancel; clean it on cancellation, failure or stale handoff.
5. Record the expected version before installer handoff, then verify on the next app launch/resume that the installed version reached that version. Report cancellation/failure accurately; never uninstall first.
6. Add focused tests for progress reporting, cancellation and DownloadManager cleanup, UI state/lifecycle, installer permission denial, installer handoff, and post-update version verification.
7. Keep app updater trust separate from Android APK signing identity and any future plugin publisher trust.

## Security boundary

The updater publisher RSA key is distinct from the Android APK signing key and any plugin publisher key. Do not generate, store, configure, rotate or expose a private publisher key as part of source preparation. The updater remains disabled/fail-closed while the trusted public key is absent. A checksum without an authenticated manifest is not publisher authentication.

## Acceptance gate

- [ ] Owner approves creation/custody of a dedicated updater publisher identity.
- [ ] Public key fingerprint and encoded public key are reviewed and configured.
- [ ] Signed release manifest is produced by a controlled process and independently verified.
- [ ] End-to-end tests cover discovery through installer handoff, cancellation and failure cleanup.
- [ ] Physical-phone update test confirms Android confirmation and app-data continuity.
- [ ] Post-install verification confirms the expected version is running.
- [ ] Only after source review and test acceptance may a signed APK be built.

## Verified implementation gaps from source review

- Update discovery is already reachable from Browser settings; do not duplicate this entry point.
- Release discovery and APK download currently run on dedicated raw worker threads, but there is no user-visible progress or cancellation callback.
- `BrowserUpdateInstaller.downloadAndVerify` is blocking and polls DownloadManager. It removes the active request on several failures and thread interruption during its sleep, but has no explicit cancellation/progress contract and needs a complete cleanup review.
- The current installer helper returns a DownloadManager content URI after checks. The Activity launches Android's installer, but does not persist the expected version or verify after returning/relaunching that the update actually installed.
- The current JVM workflow (run #46, commit `4750cffa8d409d7db13e71a34fd9b9bb33938ecc`) completed successfully. Its archived JUnit XML reports **61 tests, 61 passed, 0 failures, 0 errors**: 50 address resolver, 2 tab-selection bounds, and 9 update-checker tests. This is JVM unit evidence only, not a physical-device updater test or APK build.
- The public publisher key resource remains empty; the fail-closed test verifies that missing-key behaviour. It does not make updater discovery or installation operational.

# SYNTAX updater integration readiness

**Status:** Partial updater integration is present, but the end-to-end updater is not release-ready. No APK build, signing operation, publisher-key generation/configuration, or release has been performed.

## Existing implementation

- `BrowserUpdateChecker` discovers the latest official GitHub release, validates trusted HTTPS endpoints and verifies the signed manifest against the pinned publisher public-key resource.
- `BrowserUpdateManifest` performs strict manifest parsing, RSA/SHA-256 signature verification, package/version checks and APK digest verification.
- `BrowserUpdateInstaller` downloads with Android DownloadManager, reports progress through a listener, supports cooperative cancellation during polling, checks the APK digest/package/version/installed signing certificate, and returns a DownloadManager content URI for Android's installer.
- The settings screen already exposes **Check for updates**. Discovery and download run on worker threads.
- The download dialog now displays progress and offers cancellation. The worker is interrupted when the Activity is destroyed.
- Before installer handoff, the Activity persists the expected version and staged URI. On resume/installer return it compares the installed version with the expected version and reports success or failure.
- The public resource `browser_update_public_key` remains intentionally empty. The updater fails closed until the owner explicitly approves the publisher identity and public-key configuration.

## Remaining work from source audit

1. **Cancellation coverage:** the DownloadManager polling loop checks the listener and removes the active request. However, the APK copy/inspection helper checks thread interruption rather than the listener's cancellation state. Propagate cooperative cancellation through digesting and copying so cancellation is prompt throughout verification.
2. **Installer-result semantics:** `verifyPendingUpdateResult(true)` currently treats any installer activity return as terminal, then reports failure if the installed version is still below the target. Review Android installer result semantics and make the persisted state machine robust to cancellation, delayed package replacement, process death and relaunch. Do not report success until the installed version is observed.
3. **Activity lifecycle:** the raw worker captures the Activity for progress/completion callbacks. Destruction interrupts it, but rotation/recreation and duplicate update actions need explicit handling and regression coverage.
4. **Staged-download cleanup:** verify cleanup for every failure/cancel path, permission denial, installer cancellation, process death and stale pending state. Do not delete a staged APK while Android may still be consuming it.
5. **Focused tests:** add coverage for progress, cancellation during each phase, DownloadManager cleanup, installer permission denial/handoff, duplicate actions, lifecycle/process recreation, and post-install state transitions. JVM tests alone cannot establish Android installer behaviour.
6. **Physical-device acceptance:** validate update discovery, signed-manifest rejection cases, download/cancel, Android's confirmation UI, app-data continuity, and actual installed-version verification on the phone. No Termux testing is part of this plan.
7. Keep app-updater trust separate from the Android APK signing identity and future plugin-publisher trust.

## Security boundary

The updater publisher RSA key is distinct from the Android APK signing key and any plugin publisher key. Do not generate, store, configure, rotate or expose a private publisher key without the owner's explicit approval. The updater remains fail-closed while the trusted public key is absent. A checksum without an authenticated manifest is not publisher authentication. Android's user-confirmed package installer remains mandatory; no silent-install or security bypass is intended.

## Acceptance gate

- [ ] Owner explicitly approves creation/custody of a dedicated updater publisher identity.
- [ ] Public-key fingerprint and encoded public key are reviewed and configured.
- [ ] Signed release manifest is produced by a controlled process and independently verified.
- [ ] Source audit and focused regression tests pass.
- [ ] End-to-end tests cover discovery through installer handoff, cancellation and failure cleanup.
- [ ] Physical-phone update test confirms Android confirmation and app-data continuity.
- [ ] Post-install verification confirms the expected version is actually running.
- [ ] Only after source review and test acceptance may the signed personal-use APK be built.

## Verified test evidence

- GitHub Actions workflow run **#56** on commit `09b38ef4fed6a47e8c102f86b88c3dc96c11d1d9` completed successfully.
- The recorded JVM suite result is **61 tests passed, 0 failures, 0 errors, 0 skipped**. This covers address resolution, tab-selection bounds and update-checker unit tests.
- This workflow runs JVM unit tests only. It does **not** build an APK, exercise Android's installer, validate a physical phone, or prove the updater works end to end.
- The publisher public-key resource is still empty, so signed update verification is intentionally unavailable until the approval gate is completed.

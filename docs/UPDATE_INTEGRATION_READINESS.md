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

1. **Cancellation coverage (partially improved):** cancellation is now checked while copying the downloaded APK into the verification archive and throughout SHA-256 digest reads, in addition to DownloadManager polling. Package/signature inspection and all Android I/O cancellation edges still need device-level validation.
2. **Installer-result semantics (partially improved):** expected version, staged URI, handoff time and installer return/result are persisted. The installed version takes precedence over the installer activity result; a successful installer activity return does not itself claim success. A cancellation result gets a short settling window for package replacement, and unresolved states remain pending until a later resume/recheck or timeout. Validate actual PackageInstaller behaviour on-device, including process death/relaunch and delayed package replacement.
3. **Pre-installer lifecycle persistence (confirmed source gap):** the verified `pendingUpdateUri`, version code and version name are held only in Activity fields until installer handoff. If the Activity/process is recreated while the verified-update confirmation or unknown-source permission screen is open, that in-memory state is lost and the staged DownloadManager item may be orphaned. Persist a distinct pre-handoff state and restore/clean it safely, with lifecycle tests.
4. **Installer handoff failure handling (confirmed source gap):** `launchUpdateInstaller()` catches `ActivityNotFoundException` only. Other expected launch failures such as `SecurityException` can escape while persisted handoff metadata remains. Harden the failure path and verify metadata/download cleanup without deleting a URI after Android has accepted the handoff.
5. **Activity lifecycle and callback ordering:** the raw worker still captures the Activity for progress/completion callbacks. Destruction interrupts it, but rotation/recreation and duplicate update actions need explicit handling. The delayed post-installer verification also carries the old result code without a handoff-generation token; protect a newer handoff from a stale delayed callback.
6. **Staged-download cleanup:** verify cleanup for every failure/cancel path, permission denial, installer cancellation, process death and stale pending state. Do not delete a staged APK while Android may still be consuming it.
7. **Focused tests:** JVM coverage now includes cancellation before/during digest reads and installer state decisions. Still add coverage for progress, DownloadManager cleanup, permission denial/handoff, duplicate actions, lifecycle/process recreation and Android installer integration. JVM tests alone cannot establish Android installer behaviour.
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

- GitHub Actions workflow run **#68** (run ID `51802617361`) on commit `61dc981bd9d5d403f0096b793083745384005765` completed successfully. Its uploaded JUnit XML artifact (artifact ID `17854894488`) was downloaded and inspected: **70 tests, 70 passed, 0 failures, 0 errors, 0 skipped**. It validates the readiness-document commit and reruns the same five suites.
- GitHub Actions workflow run **#67** (run ID `51802369218`) on commit `9f280947fbd42fcc30a4bb7c3abf30f3f933cf85` completed successfully.
- The uploaded JUnit XML artifact (`syntax-browser-unit-test-reports`, artifact ID `17855541193`) was downloaded and inspected. Exact totals: **70 tests, 70 passed, 0 failures, 0 errors, 0 skipped**.
- Suite breakdown: `BrowserAddressResolverTest` 50; `BrowserTabSelectionTest` 2; `BrowserUpdateCheckerTest` 9; `BrowserUpdateInstallStateTest` 5; `BrowserUpdateManifestCancellationTest` 4.
- The new tests verify the pure-Java cancellation checks in digest verification and the pure-Java installer-state decision rules. They do not exercise Android DownloadManager, PackageInstaller, Activity lifecycle, or real APK installation.
- This workflow runs JVM unit tests only. It does **not** build an APK, exercise Android's installer, validate a physical phone, or prove the updater works end to end.
- The publisher public-key resource is still empty, so signed update verification is intentionally unavailable until the approval gate is completed.

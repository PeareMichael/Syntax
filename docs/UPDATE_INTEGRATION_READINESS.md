# SYNTAX updater integration readiness

**Status:** Updater source integration is improved and the current JVM regression workflow passes. The updater is **not end-to-end or release ready**. No APK was built, no signing operation was performed, and no publisher key was generated or configured.

## Implemented source behaviour

- `BrowserUpdateChecker` discovers the latest official GitHub release and validates trusted HTTPS endpoints and the signed manifest against the pinned publisher public-key resource.
- `BrowserUpdateManifest` performs strict manifest parsing, RSA/SHA-256 signature verification, package/version checks and APK digest verification. Digest reads support cooperative cancellation.
- `BrowserUpdateInstaller` downloads through Android DownloadManager, reports progress, supports cooperative cancellation during polling and staged-file copying, and checks APK digest, package/version and installed signing certificate before returning a content URI.
- Before showing the verified-update confirmation, `MainActivity` persists the staged URI, version code/name and creation timestamp. Recovery accepts only complete metadata within a 30-minute window. Incomplete, invalid or expired state is cleared; a staged URI is discarded when it can be safely identified.
- The unknown-source permission flow retains the verified update across Activity/process recreation and resumes when permission is granted. A settings-launch failure clears the pending verified update and reports the failure.
- Before launching Android's package installer, the expected version, staged URI, handoff time and monotonically advancing handoff generation are synchronously persisted. A persistence failure prevents launch.
- Installer launch failures (`ActivityNotFoundException`, `SecurityException` and `IllegalArgumentException`) are handled by clearing handoff state and cleaning the staged download.
- Installer results and delayed verification carry a handoff generation. Verification ignores callbacks whose generation no longer matches the active handoff. Installed-version inspection, not the Activity result alone, determines success.
- Terminal installer outcomes clear persisted handoff state and discard the staged download. The shared verified-state cleanup also removes the permission-wait flag.

## Current JVM test evidence

Latest GitHub Actions workflow **#119** (run ID `51815327747`) completed successfully on branch `syntax/goal0-tab-address-updater-prep`, exact source commit `a3c5805cffb9953ae748607fd2112cf4ca2af3a8`. Its JUnit XML artifact (artifact ID `17859344142`) was downloaded and inspected.

**Exact result: 81 tests, 81 passed, 0 failures, 0 errors, 0 skipped.**

| JUnit suite | Tests | Passed |
|---|---:|---:|
| `BrowserAddressResolverTest` | 50 | 50 |
| `BrowserTabSelectionTest` | 8 | 8 |
| `BrowserUpdateCheckerTest` | 9 | 9 |
| `BrowserUpdateHandoffStateTest` | 5 | 5 |
| `BrowserUpdateInstallStateTest` | 5 | 5 |
| `BrowserUpdateManifestCancellationTest` | 4 | 4 |
| **Total** | **81** | **81** |

The tab-selection suite now covers valid and invalid indexes, closing a tab before/at/after the selected tab, closing the final selected tab, empty-tab state, and restored-index clamping. `MainActivity.closeTab` uses the same tested selection helper. The resolver suite retains 50 cases, including case-insensitive single-label hostname handling, IDN/port parsing, malformed inputs and search fallback.

This workflow ran JVM unit tests only. It did **not** assemble an APK, run an emulator, install an app, or perform physical-phone testing. The earlier 75/75 result on commit `3f838c31b792446a5d5f102791532a02b262475c` remains historical evidence; the 81/81 result above supersedes it for the current tab-selection source.

## Remaining validation and acceptance work

1. **Physical-phone lifecycle validation:** test verified-update recovery after Activity recreation/process death, permission settings return/denial, installer launch failure, installer cancellation and delayed package replacement on the Android device. No Termux or emulator testing is required for this acceptance path.
2. **Android installer integration:** confirm Android's user-facing install confirmation, URI read access, package replacement behaviour, app-data continuity and post-install version verification. The JVM workflow is not a substitute for this.
3. **Worker/lifecycle review:** the download worker and Activity-bound progress/completion handling still need real lifecycle validation for rotation, Activity destruction and rapid repeated actions. Confirm no callback touches a destroyed Activity and no staged download is removed while Android is consuming it.
4. **Cleanup verification:** exercise cancellation, permission denial, process death, installer cancellation, timeout and all failure paths on-device; confirm DownloadManager records and staged files are not orphaned or removed prematurely.
5. **Publisher trust setup:** the public resource `browser_update_public_key` remains intentionally empty. Signed update verification remains fail-closed until the owner explicitly approves the dedicated publisher identity and public-key configuration.
6. **Signed personal-use release:** only after source review, owner approval of publisher-key setup, and successful device acceptance may a personal-use signed APK be built. Android's confirmation UI remains mandatory; silent installation is not intended.

## Security boundary

The updater publisher RSA identity is separate from Android APK signing and any future plugin-publisher identity. Do not generate, store, configure, rotate or expose a private publisher key without the owner's explicit approval. A checksum without an authenticated manifest is not publisher authentication. Do not bypass Android's installer confirmation.

## Acceptance checklist

- [x] Pre-installer verified state is persisted and has bounded recovery.
- [x] Installer handoff state is persisted before launch.
- [x] Expected installer-launch failures clear pending state and staged downloads.
- [x] Stale delayed callbacks are fenced by handoff generation.
- [x] Latest JVM workflow passes with inspected JUnit XML: 81/81 on `a3c5805cffb9953ae748607fd2112cf4ca2af3a8`.
- [ ] Physical-phone Activity/process lifecycle and permission recovery verified.
- [ ] Android installer confirmation, package replacement and app-data continuity verified.
- [ ] Publisher identity/public key explicitly approved and configured.
- [ ] Signed personal-use release reviewed, approved and built.

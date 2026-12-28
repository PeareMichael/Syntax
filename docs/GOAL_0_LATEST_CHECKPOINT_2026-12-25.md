> **Historical checkpoint — 25 December 2026.** This evidence predates the current Device 1 PMS/runtime branch and candidate. Retained for audit history only; do not use it as the current acceptance checklist. See [PMS runtime device acceptance](PMS_RUNTIME_DEVICE_ACCEPTANCE.md) and [PR #27](https://github.com/PeareMichael/Syntax/pull/27) for current status.

---

# SYNTAX Goal 0 — latest execution checkpoint

Date: 25 December 2026

## Latest verified evidence

- Implementation branch: `implementation/android-browser-foundation`.
- Current app implementation and test-launch correction are on that branch; most recent read-back branch head before this record update: `ad9ad760034c84aae67d7a797bdc716936cc19ab`.
- Debug validation run [51780176939](https://github.com/PeareMichael/Syntax/actions/runs/51780176939) tested earlier source commit `728b188df3d92e939c3ee9eb18102f122993d95e`: JVM tests 55/55 passed; debug APK assembled and metadata/debug signature passed; API 35 instrumentation had 8/9 pass with a MainActivity ActivityMonitor 15-second timeout failure. Artifact 17846849956 was inspected and contains the XML/HTML report and debug APK.
- Test-launch correction commit `7e55153327751c0d6b8c04f3a4a559982d433715` starts Activity launches via instrumentation main thread and extends ActivityMonitor wait to 60 seconds. JVM-only workflow [51782515406](https://github.com/PeareMichael/Syntax/actions/runs/51782515406) passed on that commit. The full Android build workflow [51782513666](https://github.com/PeareMichael/Syntax/actions/runs/51782513666) failed before creating any jobs (zero job records); it is not emulator evidence.
- The isolated personal-use release validation [51781960359](https://github.com/PeareMichael/Syntax/actions/runs/51781960359) passed on `3cf30f6340dac3c0ea77278056ad51fd6ddc0b71`: existing PKCS12 key fingerprint match; release tests and APK assembly; package/version metadata, zipalign, apksigner signature and signer fingerprint continuity. APK SHA-256 `d2b246580ddcc297dc60385d255bd60da3479c10726ef74602b77d6479055dc8`. APK stayed on ephemeral runner and was not delivered/uploaded.
- Engine decision is now documented in `docs/ANDROID_BROWSER_ARCHITECTURE.md`: retain Android System WebView for first Goal 0 release, with explicit size, provider-update and isolation limitations. Minimum API support is still provisional.

## Outstanding completion gates

1. Obtain a successful API 35 emulator instrumentation run on current exact source; inspect all 9 tests and provider/startup logs.
2. Test minimum Android API or formally choose the lowest support version from actual compatibility evidence.
3. Review visual layout, accessibility, Activity recreation, renderer recovery and device lifecycle beyond source-presence.
4. Configure a dedicated RSA browser-update trust anchor and validate an actual signed manifest/APK update flow. Keep it separate from Android APK signing and plugin publisher identity.
5. Provide a secure private APK handoff and complete installation/operation on the actual Samsung Galaxy A14 Android 15 device. Android installer permissions/confirmation remain user-controlled.
6. Safely integrate the implementation to main via a reviewed clean branch; PR #1 is stale/conflicting and must not be force-merged.
7. Read back and reconcile all status, roadmap, and signing/governance documentation.

**Status:** Goal 0 remains incomplete. Device 2 remains paused; Goal 1 has not started. No public release, physical-device installation or end-to-end updater acceptance is claimed.

**Continue from:** inspect the latest API 35 workflow trigger/run configuration, then execute the corrected API 35 test on the exact current source commit.

## API 35 instrumentation result — workflow 51783812427 — 25 December 2026

- Exact tested branch/commit: `implementation/android-browser-foundation` / `ad8505fe21410bddd232e54d28d5a55a127e64f7` (test-only clean-task Activity launch correction).
- Workflow [51783812427](https://github.com/PeareMichael/Syntax/actions/runs/51783812427), run #75, reached terminal state **failure**. Android job `160089404395` completed; steps 1–9 passed, API 35 instrumentation step 10 failed, emulator log capture step 11 passed, and artifact upload step 12 passed.
- JVM companion workflow [51783812388](https://github.com/PeareMichael/Syntax/actions/runs/51783812388) passed on the same commit. Its JUnit reports show BrowserAddressResolverTest 47/47 and BrowserUpdateCheckerTest 8/8: **55/55 JVM tests passed**.
- API 35 JUnit XML and HTML report: **9 tests, 8 passed, 1 failed (88%)**. The only failure is `appWebViewUsesRestrictedSettingsAndRendersLocalPage`, with `AssertionError: Root window insets must be dispatched` at `BrowserEngineSmokeTest.java:70`. The ActivityMonitor launch assertion passed; probe log records `main-activity-launch-observed=true;elapsedMs=38216`.
- Diagnosis: this test reads `root.getRootWindowInsets()` immediately after ActivityMonitor observes the Activity. `MainActivity.onCreate` installs an `OnApplyWindowInsetsListener` on its root and applies status/navigation/cutout padding when the framework dispatches insets. The observed null value is consistent with the test inspecting the view before the first insets dispatch. It does **not** establish a production WebView/security defect; WebView settings and local-page rendering assertions were not reached in this run. Emulator probe log contains no `FATAL EXCEPTION` or app-process crash signature; it records a very slow emulator/activity launch and the successful Activity observation.
- Artifact [syntax-browser-debug-and-tests, ID 17848008023](https://github.com/PeareMichael/Syntax/actions/runs/51783812427/artifacts/17848008023), 929,995 bytes, SHA-256 `a41134659561a0fc942eb7b355a3648fcd6f8eeab64c6f6e4bb8e920f58576d3`, contains the debug APK, both JVM XML reports, API 35 XML/HTML reports and the 21,182-byte emulator probe log. Artifact was inspected locally; no APK was installed or released.
- Smallest justified next change: make the instrumentation wait (off the UI thread, with a bounded timeout) for `root.getRootWindowInsets()` to become non-null after Activity launch, then perform the existing padding assertions. Do not weaken/remove the assertions or alter production inset handling without new evidence. Re-run the full API 35 test on the resulting exact commit.
- Goal 0 remains incomplete. API 35 acceptance is not passed; minimum-API evidence, physical Galaxy A14 operation, visual/accessibility/lifecycle acceptance and dedicated updater RSA trust-anchor/signed-update validation remain outstanding. PR #1 remains draft/unmerged. Device 2 remains paused; Goal 1 has not started.

**Next action:** apply the bounded insets-dispatch wait in the instrumentation test only, run the existing JVM/API 35 validation once on the exact resulting commit, and inspect the full reports before claiming acceptance.

## Physical-device preparation build — workflow 51790885720 — 25 December 2026

- Exact branch/commit: `implementation/android-browser-foundation` / `41f4f453995ec29eb435684b754217d920aac857`.
- Workflow [51790885720](https://github.com/PeareMichael/Syntax/actions/runs/51790885720), run #82, completed successfully. Its single `android-debug` job passed all steps, including JVM test execution, both APK assemblies, APK metadata/debug-signature verification, and artifact upload.
- Downloaded and inspected artifact [syntax-browser-physical-device-test-bundle, ID 17850187762](https://github.com/PeareMichael/Syntax/actions/runs/51790885720/artifacts/17850187762). It contains `app-debug.apk` (925,450 bytes), `app-debug-androidTest.apk` (939,207 bytes), and the two JVM JUnit XML reports. Artifact SHA-256: `6bd298aa403ab8af42055c2c8e540deb07b1cdf61c8fe8a6ae616382b0ef850a`; expires 1 January 2027.
- Inspected JUnit XML directly: `BrowserAddressResolverTest` 47/47 passed; `BrowserUpdateCheckerTest` 8/8 passed; total **55/55 JVM tests passed**, zero failures/errors/skips.
- APK SHA-256: app `314b0e2e5536437a4b889f6d4823916687b1b5a9babc19bd63bb792e38cd49df`; instrumentation `6a050e78b96d8171a420b98c133f837a0fd4217e02f9a8bc23761c6a2cd1fe99`.
- The artifact contains a **debug** app APK and an instrumentation APK, not the personal-use signed release APK. The successful job's signature checks are debug-signature verification only.
- This workflow did not run Android instrumentation tests on an emulator or physical device. No phone installation, interaction, accessibility review, or diagnostics evidence is claimed.
- Physical-device acceptance remains outstanding. Keep the personal-use signed release APK requirement and existing Android signing identity separate from this debug test bundle. Do not treat this artifact as a release candidate.
- Device 2 remains paused; its plugin is not a prerequisite for this Device 1 checkpoint.

**Next:** prepare the approved personal-use signed release build using the existing SYNTAX Android signing identity, while preserving the current debug APK bundle as test evidence; then complete actual Galaxy A14 installation and browser acceptance checks with recorded results. No release publication or PR merge is implied.


## Updater manifest verification tests and current build — 25 December 2026

- Current implementation branch head: `49531de15f284ced41a4f6cdfc59a57f4d63da50`.
- Added `BrowserUpdateManifestTest` with eight focused JVM tests using an ephemeral RSA key generated only inside the test process. Coverage includes valid signed manifest parsing, missing trust anchor, tampering, wrong publisher key, package and URL rejection, non-integer version rejection, APK digest match/mismatch, and weak RSA key rejection. No production/private publisher key was generated or configured.
- The first test attempt exposed that Android's JVM test stubs do not implement `org.json`; eight tests failed because the test environment lacked a real JSON implementation. Corrected this by adding the test-scoped `org.json:json:20240303` dependency. This does not replace the Android runtime JSON implementation.
- Unit workflow [51806836819](https://github.com/PeareMichael/Syntax/actions/runs/51806836819) passed on the exact current head. Downloaded and inspected artifact [17857071907](https://github.com/PeareMichael/Syntax/actions/runs/51806836819/artifacts/17857071907): `BrowserAddressResolverTest` 47/47, `BrowserTabSelectionTest` 6/6, `BrowserUpdateCheckerTest` 8/8, and `BrowserUpdateManifestTest` 8/8; **69/69 JVM tests passed**, zero failures/errors/skips.
- Android build workflow [51806836818](https://github.com/PeareMichael/Syntax/actions/runs/51806836818) completed successfully on the same commit. Its Android job passed JVM tests, `assembleDebug`, `assembleDebugAndroidTest`, APK metadata checks, debug signature verification and artifact upload.
- Downloaded and inspected artifact [syntax-browser-physical-device-test-bundle, ID 17857035705](https://github.com/PeareMichael/Syntax/actions/runs/51806836818/artifacts/17857035705). It contains `app-debug.apk` (925,642 bytes), `app-debug-androidTest.apk` (939,207 bytes), and all four JVM XML reports. Artifact ZIP SHA-256: `44e2e845ee8ca900d6e7576bfc5d49391e9e5846e63dd56f436420fc20ba9bfd`. App APK SHA-256: `c62d9901f5be42e461897abd7d60f499612489f0d813d6dc05a467ecb1a954b7`. Instrumentation APK SHA-256: `046d3af5cc7414013e1eef8b56b9cd68c88733964f07e9c981efea9ee88d1241`.
- These are **debug** APKs for physical-device preparation, not a personal-use signed release. No APK was installed on the phone; no physical-device acceptance is claimed. This workflow assembled the instrumentation APK but did not execute API 35 instrumentation tests.
- The publisher trust anchor remains intentionally unconfigured (`browser_update_public_key` is blank). The new tests use ephemeral test-only keys and do not authorize or create a production publisher key.
- Goal 0 remains incomplete. Next: continue updater integration/security review without key generation, then complete actual Galaxy A14 physical-device validation and signed-update acceptance only after explicit publisher-key approval and the existing release approval gates. Device 2 remains paused.

## Updater verified-file handoff hardening — 25 December 2026

- Starting checkpoint: `cac9fda3deb46f4e7c978eedaebb74266208a75d`.
- Security review found a time-of-check/time-of-use gap: the previous updater hashed the DownloadManager URI, separately copied it for package/signer inspection, and then passed the original URI to Android. The inspected bytes and installer input were not guaranteed to be identical.
- Fixed by copying the download once into app-private internal cache `cache/verified-updates/`, fsyncing the copy, hashing that exact file, checking package name/version and installed signer against that same file, then creating a non-exported AndroidX `FileProvider` URI restricted to that directory. The installer receives this exact verified file via read grant; the original DownloadManager entry is removed after successful verification.
- Added seven-day cleanup for old cached verified APKs and preserved the pending FileProvider URI across `MainActivity` recreation, including the Android unknown-app-sources settings round trip. No public storage path or broad file-provider path was added.
- Added AndroidX Core `1.15.0` for the platform FileProvider implementation; provider authority is `${applicationId}.updates`, `exported=false`, `grantUriPermissions=true`, with only `@xml/syntax_update_paths` exposing `cache/verified-updates/`.
- Exact tested implementation head: `f54eda3f0ba8692e2383649b5c0c9f877a651b3b`.
- Unit workflow [51807225346](https://github.com/PeareMichael/Syntax/actions/runs/51807225346) passed. Downloaded and inspected report artifact [17856697031](https://github.com/PeareMichael/Syntax/actions/runs/51807225346/artifacts/17856697031): BrowserAddressResolverTest 47/47, BrowserTabSelectionTest 6/6, BrowserUpdateCheckerTest 8/8, BrowserUpdateManifestTest 8/8; **69/69 JVM tests passed**, zero failures/errors/skips.
- Android build workflow [51807225367](https://github.com/PeareMichael/Syntax/actions/runs/51807225367) passed on the same exact head. Logs confirm `clean testDebugUnitTest assembleDebug assembleDebugAndroidTest`, `BUILD SUCCESSFUL`, APK metadata checks and v2 debug-signature verification for both APKs.
- Downloaded and inspected physical-device preparation artifact [17855564990](https://github.com/PeareMichael/Syntax/actions/runs/51807225367/artifacts/17855564990): app-debug APK 2,391,938 bytes; instrumentation APK 406,515 bytes; four JVM XML reports. Artifact ZIP SHA-256 `8c963145fa78e84f35d131c5844641abf67db88764e02deba707e38bef448b3d`; app-debug APK SHA-256 `c5a134efd92ff34122aa769faa88510fa354b15e88c401c61657d8aeacfa77cf`; instrumentation APK SHA-256 `bec41090c7b8e52de559c46d6c0a1e602d6e9998666f823279b2efb12dca632b`.
- These remain debug APKs, not the personal-use signed release. The build assembled the instrumentation APK but did not run instrumentation on emulator or physical phone. No phone install or actual update handoff is claimed.
- Production updater publisher trust anchor remains blank; no production key was generated, configured, or used. Signed manifest and APK handoff cannot be accepted end-to-end until the user explicitly approves publisher-key configuration and an actual signed release is validated.
- Remaining updater verification: exercise FileProvider-to-Android-installer handoff on the physical Galaxy A14; validate Android 15 unknown-app-sources permission flow, cancellation/retry, activity recreation, and a real signed update. Also consider a dedicated Android instrumentation test for provider URI grant/access as part of physical-device evidence.
- Goal 0 remains incomplete. Continue updater integration/security review without publisher-key generation, then complete approved signing and physical-device acceptance. Device 2 remains paused.
## Exact updater manifest asset-name hardening — 25 December 2026

- Additional review confirmed the release-manifest URL validator accepted any single `.json` filename inside the official SYNTAX release-download path, although the GitHub release API lookup selected the asset named `syntax-update.json`.
- Tightened the URL validator to require the exact `/PeareMichael/Syntax/releases/download/{tag}/syntax-update.json` path. Added regression cases rejecting another JSON filename, filename case variation, and query-string mutation.
- Implementation change commits: `61ce787db38b167868316824988646179f3eabe4` and `187e8acb67720b037c71b72cce40e5e50eea5404`.
- Current branch head at this checkpoint: `187e8acb67720b037c71b72cce40e5e50eea5404`.
- CI workflows for the exact current head are running: unit tests [51807651819](https://github.com/PeareMichael/Syntax/actions/runs/51807651819) and Android build [51807651821](https://github.com/PeareMichael/Syntax/actions/runs/51807651821). Their final conclusions are not yet available; do not claim this new change has passed until both finish successfully.
- No production publisher key was created, configured, or requested. The trust anchor remains blank. No release APK or phone installation was performed.
## Goal 0 closeout assessment — 25 December 2026

### Exact-commit CI verification
- Re-read the feature branch and confirmed source head `4fe4c6c020dc3fc4a1acb47668ae61eaeb0f77c2`.
- Unit workflow [51807746691](https://github.com/PeareMichael/Syntax/actions/runs/51807746691) completed successfully on that exact SHA.
- Android build workflow [51807746654](https://github.com/PeareMichael/Syntax/actions/runs/51807746654) completed successfully on that exact SHA. It ran JVM tests and assembled/checked debug app and instrumentation APKs; it did not run instrumentation tests on a physical device.
- The Android workflow artifact is `syntax-browser-physical-device-test-bundle`, ID `17856969338`, SHA-256 `79116379e5b99688e320655f8451ac68c8a237f88b617150dad69126d344e1d0`. It is a short-lived debug validation bundle, not the required signed personal-use release deliverable.

### Installer lifecycle source review
- Confirmed the verified update is exposed only through the non-exported FileProvider scoped to `cache/verified-updates/`.
- Confirmed installer handoff uses `FLAG_GRANT_READ_URI_PERMISSION`, checks `canRequestPackageInstalls()` on Android 8+, re-checks permission after returning from system settings, and saves/restores the pending content URI through activity recreation.
- Confirmed the app does not claim silent installation. The Android package installer remains the confirmation authority.
- Remaining acceptance gap: the app currently starts the installer with `startActivity`, clears the pending URI after successful activity launch, and does not independently record the installer's final accepted/cancelled outcome or verify the installed version after return. This must be completed and tested before updater lifecycle acceptance.
- No Android instrumentation tests were executed on the physical Galaxy A14. No FileProvider grant, unknown-app-sources settings round trip, installer cancellation/retry, or actual update was observed on that device.

### Release and trust blockers
- The production update-manifest public-key resource `browser_update_public_key` remains empty. This is fail-closed and means automatic update discovery cannot authenticate a release manifest yet.
- User instruction for this checkpoint: do not create or configure a publisher key. Therefore do not merge or cherry-pick the draft publisher-key branch/PR #13, do not provision `SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64`, and do not build an APK that is represented as having a working authenticated updater.
- Draft PR #14's existing personal-use release build is based on an older divergent source branch/commit and its successful artifact is not the exact current source head. It is not a valid deliverable for this checkpoint.
- The latest exact-head CI artifact is debug-signed only. Do not present it as the requested personal-use signed release APK.

### Goal 0 decision
- Goal 0 is **not complete**. The native browser foundation and updater verification components compile, and exact-head CI passes, but the required operational authenticated updater, post-installer outcome verification, personal-use signed release built from the final source, and physical Galaxy A14 acceptance are not evidenced.
- No publisher key was created, configured, provisioned or used. No current-source release APK was built, installed or delivered. No merge or public release was performed.
- Minimum remaining gates: complete and test installer-result/post-install-version handling; obtain explicit permission to configure the dedicated updater trust anchor (or formally change the updater requirement); perform physical Galaxy A14 validation; then run the consolidated personal-use signed release workflow against the accepted exact source and deliver the verified APK plus checksum.
- Device 2 integration remains deferred until Goal 0 is accepted.

## Installer result handling and regression verification — 25 December 2026

- Starting checkpoint: `2cb117590000321116e77c733172c75738f0337d`.
- Implemented in commit `2fae6a5788cef35f7ddfedef01caeea2934957f5` on `implementation/android-browser-foundation`.
- Replaced the fire-and-forget `ACTION_VIEW` installer launch with Android's `ACTION_INSTALL_PACKAGE` flow and `EXTRA_RETURN_RESULT=true`; the verified FileProvider URI is no longer cleared merely because the installer activity opened.
- Preserved the expected version code/name alongside the pending URI in activity saved state. On return, SYNTAX reads the actually installed package version and classifies the result: exact version/name = installed; a higher version = update superseded; lower version, missing package data, or a version-name mismatch = not confirmed.
- Installer cancellation/failure retains the verified private APK and presents retry/discard actions. A launch failure also retains the verified update. The Android installer remains the user-confirmation authority; no silent install behavior is claimed.
- Added `BrowserUpdateInstallResult` and five JVM regression tests covering exact success, newer installed version, lower version/cancellation state, equal-code name mismatch, and invalid/missing version data.
- Exact-commit unit workflow [51808682815](https://github.com/PeareMichael/Syntax/actions/runs/51808682815) passed. Inspected JUnit XML from artifact [17857214551](https://github.com/PeareMichael/Syntax/actions/runs/51808682815/artifacts/17857214551): 74/74 JVM tests passed (BrowserAddressResolver 47, BrowserTabSelection 6, BrowserUpdateChecker 8, BrowserUpdateInstallResult 5, BrowserUpdateManifest 8), zero failures/errors/skips.
- Exact-commit Android build workflow [51808682791](https://github.com/PeareMichael/Syntax/actions/runs/51808682791) completed successfully. It assembled and checked the debug app and instrumentation APKs and uploaded artifact [17857682332](https://github.com/PeareMichael/Syntax/actions/runs/51808682791/artifacts/17857682332). Artifact ZIP SHA-256: `11abad20a8577b53fad8b1c90af1bdfdc4283435238e8bec8402df7f5a7f0731`. App debug APK SHA-256: `9a008e6c30c46a5a6b90402d34d3fd155555b88778cc10fef2aebb7ab7ed5d0f`; instrumentation APK SHA-256: `b1b65c838736bfb14129af1bbc96be95f8c154073c0bb22b50c416149a9ec13d`.
- The artifact contains a debug-signed app APK and instrumentation APK. Instrumentation was assembled, not executed; no emulator or physical Galaxy A14 installer interaction is claimed. No personal-use signed release APK was built.
- Publisher trust anchor remains intentionally blank. No publisher key was generated, configured, provisioned, or used. Authenticated update discovery and an actual signed update therefore remain blocked by the user's explicit no-key instruction.
- Goal 0 remains incomplete. Remaining gates include the dedicated publisher trust anchor decision, end-to-end signed update, physical Galaxy A14 validation (including unknown-app-sources, installer cancel/retry, and update success), personal-use signed release built from accepted source, and final project integration/acceptance. Device 2 remains deferred until Goal 0 acceptance.


## Personal-use signed validation APK — 25 December 2026

- Added release signing configuration that reads only the existing Android signing identity from CI-injected environment variables and fails closed if the identity is absent. No key-generation command or key-creation fallback exists.
- Added workflow `.github/workflows/android-browser-personal-release.yml` for the feature branch. It verifies the existing PKCS#12 private-key entry and pinned certificate fingerprint before building, runs the JVM suite, assembles `assembleRelease`, verifies package/version metadata, zip alignment and APK signature/fingerprint, and uploads a short-lived private-use artifact. It does not publish a GitHub Release.
- The workflow does not reference, create, or configure the updater publisher key. The artifact evidence explicitly says the publisher trust anchor is blank and authenticated automatic update discovery is not operational.
- Source commit used for the build: `f08a15a069e3f2cf617aaaf98850823675ec1749`.
- Personal release workflow [51809044602](https://github.com/PeareMichael/Syntax/actions/runs/51809044602) completed successfully. The existing Android signing identity and certificate fingerprint were verified; release assembly, APK metadata, zipalign and signature checks all passed. The temporary keystore was removed from the runner.
- Companion JVM workflow [51809044608](https://github.com/PeareMichael/Syntax/actions/runs/51809044608) passed. The Android debug validation workflow [51809044671](https://github.com/PeareMichael/Syntax/actions/runs/51809044671) also passed.
- Personal-use artifact [17857441821](https://github.com/PeareMichael/Syntax/actions/runs/51809044602/artifacts/17857441821) was downloaded and inspected. It contains the signed `app-release.apk` (1,741,871 bytes) and release evidence. APK SHA-256: `2b059100126731638323ff50dcb5d50528a4800714567f4c085db7da45fcfe2f`. Artifact ZIP SHA-256: `a718e9cc176cc6a347427655aaa79e2d595ef5cecbf613d6957b401dee913d11`.
- The APK is a **personal-use signed validation build**, not a public release and not Goal 0 acceptance. It can validate the browser shell on the Galaxy A14, but the updater will fail closed until the dedicated publisher trust anchor is explicitly authorized and configured.
- No physical-device install or interaction is claimed. No publisher key was created/configured. Goal 0 remains incomplete pending authenticated updater enablement, actual Galaxy A14 validation, and final acceptance/integration.

- The exact-source companion unit workflow [51809044608](https://github.com/PeareMichael/Syntax/actions/runs/51809044608) was inspected from artifact [17856914112](https://github.com/PeareMichael/Syntax/actions/runs/51809044608/artifacts/17856914112): **74/74 JVM tests passed**, zero failures/errors/skips.
- Added `docs/GOAL_0_PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md` for the Samsung Galaxy A14 Android 15 physical test path. It explicitly separates CI/source evidence from actual phone results and marks updater-specific checks blocked until the trust-anchor decision is authorized.

## Latest exact-source verification and physical handoff — 25 December 2026

### Exact source and CI
- Source branch: `implementation/android-browser-foundation`.
- Source commit used for the current validation build: `c1e3fc599782935001e2746dfa34be3be489a615`.
- Unit workflow [51809350880](https://github.com/PeareMichael/Syntax/actions/runs/51809350880) completed successfully on that exact source commit. Its downloaded JUnit artifact [17858335411](https://github.com/PeareMichael/Syntax/actions/runs/51809350880/artifacts/17858335411) was inspected: BrowserAddressResolverTest 47/47, BrowserTabSelectionTest 6/6, BrowserUpdateCheckerTest 8/8, BrowserUpdateInstallResultTest 5/5, BrowserUpdateManifestTest 8/8 — **74/74 passed**, zero failures, errors or skips.
- Android build workflow [51809350871](https://github.com/PeareMichael/Syntax/actions/runs/51809350871) completed successfully on the same exact source commit. It assembled the app and instrumentation APKs and uploaded the physical-device preparation bundle [17857631683](https://github.com/PeareMichael/Syntax/actions/runs/51809350871/artifacts/17857631683). This workflow did not execute Android instrumentation on an emulator or physical phone.
- Personal-use signed release validation workflow [51809350924](https://github.com/PeareMichael/Syntax/actions/runs/51809350924) completed successfully on the same exact source commit. It reused the existing Android signing identity; no signing key was generated.

### Downloaded signed validation APK
- Artifact [17857377334](https://github.com/PeareMichael/Syntax/actions/runs/51809350924/artifacts/17857377334), `syntax-personal-use-signed-validation-apk`, was downloaded and extracted.
- Local verified file: `/mnt/data/SYNTAX-personal-use-validation.apk` (approximately 1.7 MB).
- Package/version: `com.pearemichael.syntax`, version code 1, version name `0.1.0-foundation`.
- APK SHA-256: `a6c02c05ad4504784155cde34a2668c1ad6bfeea249adac30839a8c7db79fe8f`.
- Signing certificate SHA-256: `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- The release workflow checked the existing signing certificate, APK metadata, alignment and signature. This is a **signed personal-use validation build for physical-device smoke checks only**. It is not Goal 0 acceptance or a final release. No physical-device installation is claimed.

### Checklist correction and read-back
- Updated `docs/GOAL_0_PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md` to point to source commit `c1e3fc599782935001e2746dfa34be3be489a615`, the exact validation APK SHA-256 and the verified signing-certificate fingerprint. Corrected the old candidate's mistyped certificate fingerprint.
- Change commit: `2aecd54b4ca94be397170aa77bc27b4eee9c3070`.
- Read-back verified the checklist blob SHA `dc186fb08ee40f561d2e96fb7a3a4c6c959901c2` and confirmed branch head `2aecd54b4ca94be397170aa77bc27b4eee9c3070`. This latest commit is documentation-only; the APK remains tied to source commit `c1e3fc599782935001e2746dfa34be3be489a615`.

### Remaining blockers — unchanged
- The publisher public-key resource `browser_update_public_key` remains empty. No dedicated updater publisher private key was generated or configured; explicit user approval is still required. Authenticated automatic update discovery and real signed-update acceptance remain blocked.
- The corrected signed APK has not yet been installed or exercised on the Samsung Galaxy A14. Physical browser smoke checks, Android installer lifecycle checks, visual/accessibility review and device diagnostics remain NOT RUN.
- The latest source commit has passing JVM and build/release CI, but no fresh API 35 instrumentation execution on that exact source commit. Earlier API 35 test failures must not be represented as passed.
- Do not merge, publish publicly, or mark Goal 0 complete. Device 2 integration remains gated until Goal 0 acceptance.

**Current decision:** continue safe source/security review and prepare the physical-device handoff. Do not create/configure the updater publisher key, claim physical acceptance, or call this validation APK the final Goal 0 release without the outstanding approvals and evidence.

## User-directed physical-test route — Diagnostics Plugin Foundation — 25 December 2026

- User direction is to use the separate **Diagnostics Plugin Foundation** for physical Galaxy A14 testing and evidence collection. Do not substitute Termux testing, computer-only checks or emulator testing as the acceptance route.
- Device 2 repository: `PeareMichael/Syntax-plugin-foundation`; active preparation branch: `device-2/v0.7-host-integration-prep`; latest branch head rechecked as `eb040e4243d6d865da2e54e684a137a2df48775b`.
- Device 2 V0.7 independent SDK preparation is complete and can continue independently. Its SDK/fake-transport tests and prepared compatibility vectors are not real SYNTAX-host or physical-device evidence.
- Re-read Device 2's `docs/DEVICE_2_HOST_HANDOFF.md` and `docs/V0_7_DEVICE_2_CLOSEOUT_HANDOFF.md`. The plugin requires Device 1 to provide an actual host runtime/entrypoint, concrete session-bound bridge, host-owned capability/lifecycle enforcement, diagnostics consent/redaction mapping, and a trusted test-install/removal route. Its current demo package has a zero-placeholder signature and is explicitly non-installable.
- Re-read Device 1 architecture at this branch head: `PluginHost` is currently a later boundary; no production plugin runtime, bridge, admission/trust store or real host-backed test path is implemented. Android System WebView for ordinary browsing is not itself a plugin runtime and must not be treated as one.
- Therefore the user's chosen physical-test route is recorded, but **plugin-driven physical testing is currently BLOCKED on Device 1 host implementation and security design**. Do not claim the plugin can already run in SYNTAX, and do not install Device 2's placeholder package.
- The next safe integration step is a reviewed, minimal host/runtime design that maps the pinned Device 2 contract without changing its immutable snapshot or inventing SDK semantics. Runtime isolation, session binding, capability enforcement, diagnostics privacy and package trust must be evidenced before a test package is admitted. Any new runtime/dependency or change to the Goal 0 scope must be surfaced as a real scope decision rather than silently added.
- This user direction supersedes any suggestion that manual-only testing is the intended final path. It does not waive the existing security, signing-key, install and release approvals.

**Current status:** Device 2 remains working independently; Device 1 continues the browser/updater foundation. Goal 0 is not complete. Physical acceptance must use the Diagnostics Plugin Foundation once a real, reviewed Device 1 host path exists.


## Autonomous updater delivery session — start checkpoint — 25 December 2026

- User confirmed the immediate deliverable: a personal-use signed SYNTAX release APK using the existing Chrome-inspired browser UI and the existing updater foundation, with future updates discoverable/downloadable/verified/handed to Android from inside SYNTAX. Target work window: 45 minutes. Scope is frozen to this deliverable; no unrelated features.
- Active implementation branch confirmed by read-back: `implementation/android-browser-foundation`. Latest known branch head from the prior verified checkpoint: documentation-only commit `2aecd54b4ca94be397170aa77bc27b4eee9c3070`; app source and tested release candidate remain tied to source commit `c1e3fc599782935001e2746dfa34be3be489a615`. Do not confuse the documentation head with the tested source commit.
- Re-read current source files: `MainActivity.java`, `BrowserUpdateManifest.java`, `BrowserUpdateInstaller.java`, `BrowserUpdateChecker.java`, `app/build.gradle`, `AndroidManifest.xml`, and `strings.xml`. Existing code already contains signed-manifest verification, GitHub latest-release discovery, APK download, private-cache copy, SHA-256 verification, package/version and installed-signer continuity checks, restricted FileProvider handoff, Android install permission flow, cancellation/retry handling and installer-result verification. Chrome-inspired browser toolbar and tab UI are in MainActivity.
- The pinned updater trust-anchor resource `browser_update_public_key` is still blank. Production updater checks therefore fail closed. No updater publisher key has been generated/configured. This remains a hard approval gate; Android APK signing identity and updater publisher identity are separate.
- Existing Android release signing configuration uses injected environment secrets and fails closed without the keystore. Prior exact-source personal-use release workflow `51809350924` passed on source commit `c1e3fc599782935001e2746dfa34be3be489a615`; its artifact was inspected and documented in the previous section. This does not mean a fresh APK for this session has been built or delivered.
- Exact-source JVM workflow `51809350880` passed with **74/74 tests** on `c1e3fc599782935001e2746dfa34be3be489a615`. Android build workflow `51809350871` passed on that source. Later push-triggered runs on documentation-only commit `2aecd54b4ca94be397170aa77bc27b4eee9c3070` were cancelled; do not report those as passing.
- No physical-phone installation, updater execution, or end-to-end signed update is evidenced. User requires physical Android phone validation and does not want Termux testing. Do not claim physical acceptance until actual device evidence exists.
- Immediate session plan: (1) inspect current MainActivity menu and release workflow; (2) make only the smallest safe integration/documentation changes that do not require the updater key; (3) run tests and a fresh personal-use release build if the existing approved signing workflow is available; (4) verify exact branch/commit, artifact and signer; (5) record precise remaining publisher-key and physical-phone gates. No public release, merge, or secret exposure.
- Session start status: source recovery and updater foundation inspection complete; release artifact delivery and authenticated updater activation remain unverified for this session.

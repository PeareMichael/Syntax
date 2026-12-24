# SYNTAX Android implementation checkpoint

**Checkpoint:** Native browser scaffold built, unit tests passed, APK metadata and debug signature verified in GitHub Actions.  
**Branch:** `implementation/android-browser-foundation`  
**Verified implementation/build commit:** `90ec7d273c9d58827530faa49dfb5b8ecafdab09`

## Source implemented

- [x] Native Android application module and manifest.
- [x] Java 17 build configuration; AGP 9.5.0 and Gradle 9.6.0 pinned in CI.
- [x] Purple browser chrome with address/search and navigation controls.
- [x] WebView candidate with restrictive defaults.
- [x] Seven address resolver unit tests.
- [x] Branch-scoped CI workflow.
- [x] `testDebugUnitTest` passed: 7 tests, 0 skipped, 0 failures, 0 errors.
- [x] `assembleDebug` passed.
- [x] APK package metadata verified as `com.pearemichael.syntax`, versionCode 1, versionName `0.1.0-foundation`.
- [x] APK debug signature verified by `apksigner` (APK Signature Scheme v2).
- [x] APK and JUnit XML uploaded as CI artifacts; downloaded and inspected.
- [ ] Debug APK installed and smoke-tested on a physical Android 15 device.
- [ ] GeckoView comparison; final engine choice remains open.
- [ ] Final min/target SDK policy and compatibility matrix.
- [x] Standard Gradle 9.6.0 Wrapper scripts/JAR committed from upstream `v9.6.0`; distribution checksum pinned to the official release value.
- [x] CI checks the official Wrapper JAR SHA-256 and uses the Wrapper for build/test tasks.
- [ ] Exact commit's Wrapper-based CI run passes (pending).

## Verified CI evidence

- Successful run: [51664129595](https://github.com/PeareMichael/Syntax/actions/runs/51664129595)
- Tested head SHA: `90ec7d273c9d58827530faa49dfb5b8ecafdab09`
- Gradle command: `gradle --no-daemon clean testDebugUnitTest assembleDebug`
- Result: `BUILD SUCCESSFUL`; test, assemble, package metadata, signature verification and artifact upload steps all passed.
- Test report: `BrowserAddressResolverTest` — 7 tests, 0 skipped, 0 failures, 0 errors.
- Artifact: `syntax-browser-debug-and-tests`, ID `17798773862`, 873,024-byte ZIP.
- Extracted APK: 880,486 bytes; SHA-256 `9c30b374e1f5ba01e0d88664410fcae9cda204fe2a832e523045dc2f7e5b38f9`.
- APK package ID/version were printed by `aapt dump badging`; `apksigner verify --verbose` reported v2 signature verification true.
- APK ZIP integrity check passed with no errors.
- The APK has not been installed or device-tested.

## Evidence boundaries

A successful build does not prove browser behaviour on a physical device. The APK uses the standard Gradle debug signing configuration, not a user-controlled release key. No release signing, key creation/change, publishing, deployment or merge occurred. The pull request remains draft and must not be merged without required approval.


## Current workflow verification boundary — 24 December 2026

The current branch workflow `.github/workflows/android-browser-build.yml` now includes additional gates beyond the earlier successful run: official Gradle Wrapper JAR checksum verification, Wrapper-based build/test execution, and an API 35 emulator smoke test that checks the WebView provider, restrictive settings and local-page rendering.

The earlier run [51664129595](https://github.com/PeareMichael/Syntax/actions/runs/51664129595) succeeded for source commit `90ec7d273c9d58827530faa49dfb5b8ecafdab09`, but its recorded job steps show direct pinned-Gradle build/test, APK metadata/signature verification and artifact upload only. It did **not** execute the newer Wrapper checksum or emulator smoke-test steps. Those newer workflow gates remain pending until a run on the current workflow revision completes successfully.

No physical-device installation or test is established by an emulator run. WebView remains a prototype candidate; GeckoView comparison and final Android support policy remain open. This checkpoint does not authorise merging the draft PR.


## API 35 emulator CI failure and runner-tooling correction — 24 December 2026

**Workflow run:** [51665423637 — failure](https://github.com/PeareMichael/Syntax/actions/runs/51665423637)  
**Tested workflow/source checkpoint:** previous branch revision before the current Android SDK setup correction.

The run verified the Gradle Wrapper JAR checksum, completed `clean testDebugUnitTest assembleDebug`, and passed APK package metadata plus debug-signature verification. The API 35 emulator step failed before emulator boot or instrumentation tests began: the shell reported `adb: command not found`. This is a CI runner PATH/tool installation defect, not evidence of an application/WebView test failure. The subsequent log-capture command also could not find `adb`; artifact upload succeeded.

The current branch workflow has been corrected to explicitly install the Android `platform-tools` package, add both `$ANDROID_HOME/platform-tools` and `$ANDROID_HOME/emulator` to the GitHub Actions PATH, and assert that the `adb` and emulator executables exist before continuing. The current workflow file was read back and verified at blob `1b639d88399e97c28a9e4649bb6b4bcc15165f76`; the prior tested revision's workflow blob `dd2a94e987dcef013992aa6cfbccf02e4988d2f2` lacked this setup.

**Status:** CI tooling correction is present in the current branch file. It is not yet validated by a successful rerun. The emulator test remains pending; no API 35 emulator behaviour result and no physical-device test may be claimed from run 51665423637.


## Wrapper build failure and CI diagnostic-capture hardening — 24 December 2026

**Workflow run:** [51665803180](https://github.com/PeareMichael/Syntax/actions/runs/51665803180)  
**Source checkpoint used by run:** commit `835383719b545284998954b4fbda82e129255914`.

The run passed Android SDK installation and the official Gradle Wrapper JAR checksum. The Wrapper-based `clean testDebugUnitTest assembleDebug` step then failed. APK metadata/signature verification and API 35 emulator tests were skipped. The job's always-run log-capture step remained in progress, so GitHub had not made downloadable job logs available through the connected interface; the exact Gradle exception is therefore **not yet known**. No application-code change is justified until that failure output is retrieved.

A separate confirmed CI diagnostics defect was hardened on the implementation branch: commit `9b67285a73b6df396933b407fb7e7a0605d2948a` updates the log-capture step with a one-minute step timeout, a 10-second command timeout plus forced kill-after, output redirection, and a safe missing-ADB fallback. Workflow file read-back confirmed blob `96d4316a3256d16a7e1bb3ee536409347796d625`. This change does not fix or explain the Gradle build failure; it makes future failure capture bounded and non-blocking.

**Next gate:** retrieve the completed run's logs, identify the precise Gradle failure, make only a cause-supported correction, and rerun unit/build/APK/emulator gates. Until then the browser remains unverified by the updated Wrapper/emulator pipeline. No physical-device test, release signing, merge, or publication is established or authorised.

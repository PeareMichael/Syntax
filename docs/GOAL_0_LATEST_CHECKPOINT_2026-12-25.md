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

## Personal-use signed release build — workflow 51793816455 — 25 December 2026

- Release build branch: `device1/personal-release-build`; source commit: `7e60a4dc04c67b3c1629d6597e95aecaf5755283`.
- Workflow [51793816455](https://github.com/PeareMichael/Syntax/actions/runs/51793816455) completed successfully. All job steps passed, including existing keystore fingerprint verification, JVM tests, signed release assembly, package/version checks, zip alignment, apksigner verification against the recorded SYNTAX certificate, artifact upload, and temporary keystore cleanup.
- The existing PKCS12 signing identity was used; no new key was generated or substituted. Expected certificate SHA-256: `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- Personal-use APK: `com.pearemichael.syntax`, versionCode 1, versionName `0.1.0-foundation`, size 682,694 bytes, SHA-256 `2cb5b609f6ca2b5da814acb4f15fc3b369d76cd55ac0b3fc99f7ae31c8f07df3`.
- Artifact [syntax-personal-use-signed-release-apk, ID 17851726687](https://github.com/PeareMichael/Syntax/actions/runs/51793816455/artifacts/17851726687) contains the release APK and release evidence record; expires 26 December 2026. The artifact was downloaded and inspected; the APK's SHA-256 matches the workflow summary.
- Draft PR [#14](https://github.com/PeareMichael/Syntax/pull/14) carries the release-signing configuration and workflow back to the Device 1 implementation branch. It remains unmerged.
- This is a signed personal-use build, not a public GitHub Release or Play Store publication. Physical installation and Galaxy A14 operation have not yet been performed; no device acceptance is claimed.
- The debug validation bundle remains separate and is not the release APK. Device 2 remains paused.

**Next:** complete actual Galaxy A14 installation and browser acceptance using the signed personal-use APK, then record evidence. Preserve the existing signing identity; do not publish or merge without the established review gates.

# SYNTAX Goal -0.5 — Initial Android Engineering Baseline

**Assessment date:** 25 December 2026  
**Phase:** Goal -0.5 — Active  
**Repository:** `PeareMichael/Syntax`  
**Working branch:** `goal-minus-0.5/engineering-readiness`  
**Current documentation/verification head:** `71caae13de4489ffb0166f04e6b484b15c88cf0c`  
**Accepted source baseline:** `goal-minus-1/project-consolidation` at `bb657c1219cb5320c99e0e2fd8f8c3d1303d7971`

## 1. Baseline provenance

The Goal -0.5 branch was created directly from the owner-accepted Goal -1 head `bb657c1219cb5320c99e0e2fd8f8c3d1303d7971`. The initial Goal -0.5 commits up to this assessment update governance/workflow documentation only; no Android application source, tests, Gradle configuration, contract schemas or validators were changed by those documentation updates.

The Android source and build configuration therefore remain the exact accepted Goal -1 snapshot until a separately recorded source change is made.

## 2. Android project configuration — observed

| Item | Read-back value |
|---|---|
| Application ID / namespace | `com.pearemichael.syntax` |
| minSdk | 26 (prototype setting; not a support commitment) |
| targetSdk | 35 (provisional) |
| compileSdk | 36 |
| Java source/target | 17 |
| Android Gradle Plugin | 9.5.0 |
| Gradle Wrapper distribution | 9.6.0 |
| Gradle distribution SHA-256 | `bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01` |
| JUnit | 4.13.2 |
| AndroidX test runner | 1.6.2 |
| AndroidX JUnit extension | 1.2.1 |
| Version | `0.1.0-foundation` (versionCode 1) |
| Repositories | Google Maven and Maven Central; plugin portal for plugin resolution |

Observed configuration blobs at accepted source baseline:
- `settings.gradle`: `9e10878c65d865c101cebb5f92b1680c9f326028`
- root `build.gradle`: `1364976e2397ab487edd7a7bd3a537fc25073270`
- `app/build.gradle`: `4eda067c8ed5239167a791139db4232515fe89ba`
- `gradle/wrapper/gradle-wrapper.properties`: `61252ad38073110f0efc7a7a7bf8367f27793429`
- `gradlew`: `203529cbc6f40b75a82fe2b6a6e3f8d5bc2efd55`

The Android workflows verify the Gradle Wrapper JAR against SHA-256 `497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7`. This is workflow-defined verification; this report does not claim an independent local hash calculation.

## 3. Implemented Android source — observed

The current native application is a small Java Android Activity with:
- address/search input and Go;
- Back, Forward, Reload and Home controls;
- Android System WebView behind the current prototype;
- HTTPS-only top-level navigation policy;
- SSL-error cancellation;
- Safe Browsing, mixed-content blocking, disabled file/content access, disabled third-party cookies and disabled automatic pop-ups/multiple windows;
- browser session save/restore through Activity state;
- renderer-exit recovery handling.

Current source files:
- `MainActivity.java` — blob `62fc4d237e0db35d7791fd8f60e19320ddae3651`
- `BrowserAddressResolver.java` — blob `74b0fea45c582fc20ddde0b6df764278c6fe3905`
- `BrowserNavigationPolicy.java` — source included in the accepted Goal -1 tree.
- `AndroidManifest.xml` — blob `0dc03d5602aee3317f0bd56798ab429741f8c771`

The source is a browser scaffold, not a completed Goal 0 browser.

## 4. Test and workflow evidence

Historical exact-code checkpoint recorded in the Goal -1 handover (superseded for current branch verification):
- JVM-only workflow run [51706742823](https://github.com/PeareMichael/Syntax/actions/runs/51706742823), tested code head `2b87e442e0f4a703aa93f18da578b1f0e402d39f`.
- JUnit artifact [17816803539](https://github.com/PeareMichael/Syntax/actions/runs/51706742823/artifacts/17816803539) confirms 34/34 passed: 26 address-resolver tests and 8 navigation-policy tests; zero failures, errors or skips.
- Contract/reference validation run [51706742758](https://github.com/PeareMichael/Syntax/actions/runs/51706742758) succeeded across its defined validation stages.
- Accepted Goal -1 head `bb657c1219cb5320c99e0e2fd8f8c3d1303d7971` is a documentation-only successor to tested code head `2b87e442e0f4a703aa93f18da578b1f0e402d39f`; no application source, test source, Gradle build input, workflow definition, contract schema or validator changed after that tested code head.
- No exact-head test run is claimed for `bb657c12` or the initial Goal -0.5 branch before this report.

### Goal -0.5 CI enablement

The APK-free JVM unit-test workflow and pinned contract-validation workflow have been updated to trigger on pushes to `goal-minus-0.5/engineering-readiness`. Their permissions remain read-only. The JVM workflow runs only `testDebugUnitTest` and uploads JUnit XML; it does not assemble an APK, sign, install or run an emulator. The contract workflow validates its immutable pinned contract snapshot and does not build an APK.

### Exact current Goal -0.5 branch verification

Both APK-free workflows were read back on the exact current branch head `71caae13de4489ffb0166f04e6b484b15c88cf0c`:
- JVM-only run [51707922937](https://github.com/PeareMichael/Syntax/actions/runs/51707922937): successful. The job checked out the exact commit, set up JDK 17/Gradle/Android compile SDK, verified the Gradle Wrapper JAR, ran `testDebugUnitTest`, and uploaded JUnit XML only. The log reports `BUILD SUCCESSFUL`; the exact test case count was not extracted from the XML artifact and is therefore not restated here.
- Contract validation run [51707922833](https://github.com/PeareMichael/Syntax/actions/runs/51707922833): successful. Draft 2020-12 schema/semantic fixtures, independent Ajv validation, deterministic hostile ZIP corpus, Commons Compress structural probe and deferred package/streaming checks all passed.

These runs do not assemble an APK, sign, install or run an emulator. Current CI verification is exact-head verified; physical-device and emulator behaviour remain unverified.

## 5. Historical APK/emulator evidence — separate

The latest previously recorded APK-producing workflow run [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387) passed its two APK build-stage steps (assembly and package/signature metadata verification), but its separate API 35 emulator smoke test failed. The overall workflow failed. This is historical evidence from another branch and commit, not Goal -0.5 verification. No new APK build or emulator/device test has been started.

## 6. Known gaps — not defects to silently clean up

The inspected app does not yet contain:
- durable user settings/preferences;
- GitHub update discovery or update metadata parsing;
- verified APK download and Android installer handoff;
- tabs, bookmarks, history UI or download management;
- plugin host/runtime, plugin manager or production package admission.

These are product-goal gaps already identified in the roadmap, not permission to expand Goal -0.5 into feature implementation.

The Android engine and minimum Android support remain provisional. Goal 0 initially uses WebView behind a replaceable boundary; the final full-browser engine and support floor remain evidence-led. Physical-device and emulator acceptance are not established by JVM tests.

## 7. Reproduction instructions — APK-free

On a development machine with JDK 17 and Android SDK platform 36 / Build Tools 36.0.0 installed:

```sh
./gradlew --version
./gradlew --no-daemon testDebugUnitTest
```

The first command bootstraps/verifies the pinned Gradle distribution. The second runs JVM unit tests only. Do not substitute `assembleDebug`, `assembleRelease`, `connectedDebugAndroidTest` or any APK-producing task without the separate exact approval.

## 8. Current baseline classification

- Android source presence: verified by exact GitHub tree and file read-back.
- JVM test suite: present; latest recorded exact-code CI evidence is 34/34 on `2b87e442`.
- Current Goal -0.5 exact-head APK-free CI: both workflows passed on `71caae13`; JVM suite completed successfully, exact test count not separately extracted.
- Gradle Wrapper: pinned distribution and CI JAR checksum check are documented; independent local execution is not claimed.
- Emulator/physical device: not verified at the accepted consolidated head.
- APK build: not authorised by Goal -0.5.

## 9. Next actions

1. Complete the deeper Android source/dependency/workflow inventory and close or explicitly defer every cleanup-register item.
2. Complete the method-level interface inventory and architecture decision records.
3. Freeze a versioned, immutable host contract/SDK proposal with compatibility fixtures; keep owner acceptance explicit.
4. Prepare the Device 2 repository's independent baseline and CI plan, but do not add implementation until the host contract/SDK hand-off gate is met.
5. Verify the forward roadmap, integration matrix and Goal 0 readiness gate against all workstream evidence.

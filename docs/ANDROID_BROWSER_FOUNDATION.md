# SYNTAX — Native Android Browser Foundation
**Status:** Browser scaffold integrated into the Goal -1 candidate branch; Goal 0 uses WebView behind a replaceable boundary; exact-head test evidence pending.  
**Identity:** `SYNTAX` / `com.pearemichael.syntax`

## Included
- Native Android Java 17 application.
- Dark interface with restrained purple accents.
- Address/search, Go, Back, Forward, Reload and Home controls.
- DuckDuckGo start page.
- HTTPS-only top-level navigation; typed HTTP addresses are upgraded to HTTPS and non-HTTPS navigation schemes are blocked. Android cleartext traffic remains disabled.
- WebView defaults: Safe Browsing, cleartext disabled, mixed content blocked, file/content access disabled, third-party cookies disabled, no native JavaScript bridge.
- URL resolver unit tests and branch-scoped debug-build CI.

## Provisional decisions — not final support commitments
- Goal 0 uses Android System WebView as the initial engine behind a replaceable internal boundary. The later complete-browser engine choice remains open against GeckoView and the approved comparative test protocol.
- minSdk 26 is the current prototype setting and a temporary evaluation floor only; it is not a support guarantee.
- targetSdk 35 and compileSdk 36 are provisional settings.
- Gradle 9.6.0, AGP 9.5.0 and JDK 17 are pinned for this initial build.

The repository includes the official Gradle 9.6.0 Wrapper scripts and JAR. The Wrapper distribution URL is pinned to the official HTTPS Gradle service and its SHA-256 is pinned in `gradle/wrapper/gradle-wrapper.properties`. The Wrapper JAR is sourced from the Gradle `v9.6.0` repository tag and its official SHA-256 is checked in CI; Gradle Setup Action v4 validates the Wrapper JAR on each run. Local builds require JDK 17 and Android SDK platform 36 / Build Tools 36.0.0. Run `./gradlew --version` to bootstrap and verify the distribution before building.

## Not yet implemented
Tabs, bookmarks, persistent history, downloads, file chooser, site permission prompts, private profiles and full data controls are later full-browser features. Persistent basic settings and the GitHub browser updater are still required for Goal 0 and are not yet implemented. Plugin host/runtime, publisher trust, production package validation, GeckoView full-browser comparison, production release signing and device acceptance are also not yet implemented.

No signing key was created or used. No release, publication, deployment, merge or device installation occurred.

## Build
Requirements: JDK 17, Gradle 9.6.0, Android SDK platform 36 and Build Tools 36.0.0.
```bash
./gradlew --version
./gradlew --no-daemon clean testDebugUnitTest assembleDebug
```
Expected debug APK: `app/build/outputs/apk/debug/app-debug.apk`. This is a test artifact, not a personal-use release APK.

The comparison record is `docs/architecture/BROWSER_ENGINE_AND_ANDROID_SUPPORT_EVALUATION.md`. The WebView Goal 0 direction does not close the final full-browser engine decision.


## Goal -1 integration status — 25 December 2026

The reviewed Android project/source/test files from `recovery/browser-p1-test-and-build-gates` have been copied into `goal-minus-1/project-consolidation`. The source remains unmerged into `main`. The hardened resolver also includes the selective bare-host:port correction from `fix/address-bar-host-port`. The browser build workflow now has an explicit manual approval input, and a separate JVM unit-test-only workflow runs without APK assembly.

No APK has been built from the Goal -1 integration branch. Exact unit-test and later emulator evidence must be read back before accepting the source as the canonical baseline.


## Goal -1 verification update — 25 December 2026

The integrated Goal -1 source passed 34/34 JVM tests on code/test checkpoint `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`: 26 resolver tests and 8 navigation-policy tests. JUnit artifact `17814848309` from run [51701715881](https://github.com/PeareMichael/Syntax/actions/runs/51701715881) was downloaded and inspected. No APK was assembled by this JVM-only workflow.

The latest historical APK build [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387) assembled and verified a debug APK but failed the API 35 instrumentation smoke test on the earlier implementation branch. The corrected instrumentation source is integrated into Goal -1, but it has not been executed on an emulator/device at the consolidated head. No APK has been built from the Goal -1 branch.


## Goal -1 consolidated browser-source update — 25 December 2026

The selected resolver supports bare host/port inputs such as `localhost:3000`, `127.0.0.1:8080` and `example.com:8080/path` by applying HTTPS. Invalid, empty, zero and out-of-range ports, credential-bearing URLs and unsupported schemes fall back to search. Internationalised hostnames are converted to IDN ASCII without rewriting raw path/query/fragment bytes.

The current consolidated source has 26 address-resolver tests and 8 navigation-policy tests. On code head `542ca15c40cde1d85e84ba5d616200a7a4049ea4`, the JVM-only retry in run [51703882028](https://github.com/PeareMichael/Syntax/actions/runs/51703882028) completed successfully; downloaded JUnit artifact [17815359580](https://github.com/PeareMichael/Syntax/actions/runs/51703882028/artifacts/17815359580) confirms 34/34 passed, zero failures/errors/skips. The first attempt hit Maven Central HTTP 429 before test execution; the retry is the successful evidence.

The API 35 instrumentation source now performs WebView and view access on the main thread, but no emulator/physical-device acceptance is claimed. The APK-producing workflow requires manual dispatch and the exact explicit approval input; push events skip the APK build job. No APK build, signing, installation or emulator run was started from Goal -1.

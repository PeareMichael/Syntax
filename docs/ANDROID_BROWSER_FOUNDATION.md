# SYNTAX — Native Android Browser Foundation
**Status:** Initial implementation scaffold; engine and Android support policy remain open.  
**Identity:** `SYNTAX` / `com.pearemichael.syntax`

## Included
- Native Android Java 17 application.
- Dark interface with restrained purple accents.
- Address/search, Go, Back, Forward, Reload and Home controls.
- DuckDuckGo start page.
- HTTP/HTTPS-only top-level navigation; non-web schemes blocked.
- WebView defaults: Safe Browsing, cleartext disabled, mixed content blocked, file/content access disabled, third-party cookies disabled, no native JavaScript bridge.
- URL resolver unit tests and branch-scoped debug-build CI.

## Provisional decisions — not final support commitments
- The first browser-shell prototype uses Android System WebView as a disposable candidate. Final engine selection remains open against GeckoView and the approved comparative test protocol.
- minSdk 26 is a temporary build/evaluation floor only.
- targetSdk 35 and compileSdk 36 are provisional settings.
- Gradle 9.6.0, AGP 9.5.0 and JDK 17 are pinned for this initial build.

The repository includes the official Gradle 9.6.0 Wrapper scripts and JAR. The Wrapper distribution URL is pinned to the official HTTPS Gradle service and its SHA-256 is pinned in `gradle/wrapper/gradle-wrapper.properties`. The Wrapper JAR is sourced from the Gradle `v9.6.0` repository tag and its official SHA-256 is checked in CI; Gradle Setup Action v4 validates the Wrapper JAR on each run. Local builds require JDK 17 and Android SDK platform 36 / Build Tools 36.0.0. Run `./gradlew --version` to bootstrap and verify the distribution before building.

## Address-bar correction — 24 December 2026
The resolver previously treated bare host-and-port input such as `localhost:3000` or `example.com:8080/path` as an unsupported URI scheme, sending it to search instead of opening the address. The resolver now recognises a valid bare host/port authority and applies HTTPS, while retaining the rejection of unsupported schemes and out-of-range ports. Regression cases cover domain, localhost and IPv4 host/port inputs plus an out-of-range port.

**Validation status:** source and regression tests are committed on the isolated fix branch. Gradle tests and builds have not been run; explicit approval is still required before starting a build. No APK was created.

## Not yet implemented
Tabs, bookmarks, persistent history, downloads, file chooser, site permission prompts, private profiles, settings/data controls, browser updater, plugin host/runtime, publisher trust, production package validation, GeckoView comparison harness, release signing and device acceptance.

No signing key was created or used. No release, publication, deployment, merge or device installation occurred.

## Build
Requirements: JDK 17, Gradle 9.6.0, Android SDK platform 36 and Build Tools 36.0.0.
```bash
./gradlew --version
./gradlew --no-daemon clean testDebugUnitTest assembleDebug
```
Expected debug APK: `app/build/outputs/apk/debug/app-debug.apk`. This is a test artifact, not a personal-use release APK.

The comparison record is `docs/architecture/BROWSER_ENGINE_AND_ANDROID_SUPPORT_EVALUATION.md` on `architecture/engine-evaluation`. The WebView prototype does not close the engine decision.

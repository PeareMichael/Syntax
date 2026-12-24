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

CI provisions Gradle 9.6.0 directly. A Gradle Wrapper has not yet been generated or committed; wrapper generation and checksum verification remain a reproducibility improvement. Local builds require the pinned Gradle and Android SDK versions.

## Not yet implemented
Tabs, bookmarks, persistent history, downloads, file chooser, site permission prompts, private profiles, settings/data controls, browser updater, plugin host/runtime, publisher trust, production package validation, GeckoView comparison harness, release signing and device acceptance.

No signing key was created or used. No release, publication, deployment, merge or device installation occurred.

## Build
Requirements: JDK 17, Gradle 9.6.0, Android SDK platform 36 and Build Tools 36.0.0.
```bash
gradle --version
gradle --no-daemon clean testDebugUnitTest assembleDebug
```
Expected debug APK: `app/build/outputs/apk/debug/app-debug.apk`. This is a test artifact, not a personal-use release APK.

The comparison record is `docs/architecture/BROWSER_ENGINE_AND_ANDROID_SUPPORT_EVALUATION.md` on `architecture/engine-evaluation`. The WebView prototype does not close the engine decision.

# SYNTAX — Browser Engine and Android Support Evaluation

**Date:** 2026-12-24  
**Status:** Comparative research baseline; Goal 0 uses WebView initially, final full-browser engine and minimum API remain open  
**Authority:** `docs/USER_DECISIONS/MASTER_DECISIONS_2026-12-24.md`  
**Scope:** Goal 0 initial engine direction, later complete-browser engine selection and plugin-runtime prerequisites

## 1. User-selected decision to implement

The accepted master decision originally delegated the full-browser engine choice to comparative evaluation of Android System WebView and GeckoView. The later Goal 0 decision selects Android System WebView as the initial minimal browser engine behind a replaceable boundary. The final full-browser engine remains evidence-led. Android compatibility remains the widest reliably supportable range after research and testing.

Accordingly:
- Goal 0 uses Android System WebView as the initial engine; do not add dual-engine complexity.
- This document does not select the final engine for the later complete-browser goal.
- API 26 is the current prototype's Gradle setting and an evaluation point, not a final support guarantee.
- No dual-engine production implementation is authorised by the existence of an adapter proposal.
- No support claim is made until exact dependencies and actual devices have passed the acceptance matrix.

## 2. Current documented evidence

### Android System WebView

Android's official documentation describes WebView as a component for embedding web content, not a complete browser UI. The application must provide its own browser chrome, navigation, history, bookmarks, downloads and permissions. WebView is a system service; provider updates are delivered separately from the app. This reduces the amount of engine code bundled in the APK, but makes runtime behaviour depend on the provider installed on each device.

**Advantages to test**
- Smaller app download because the engine is supplied by the platform.
- Engine updates arrive independently of the SYNTAX APK.
- Familiar Android integration and platform lifecycle.

**Risks to test**
- Provider/version differences across devices.
- Browser-oriented API and advanced Web API gaps relevant to a full everyday browser.
- Security configuration, renderer process recovery, downloads, permissions and media behaviour must be validated against the provider actually installed.

### Mozilla GeckoView

Mozilla documents GeckoView as a self-contained engine designed for apps and browsers. It bundles the engine used by the application, which makes the tested engine more predictable across devices. Mozilla also notes that a browser embedder still owns the browser UI/state; GeckoView does not provide a browser's tab model automatically. The current consumer quick-start documents Java 17 compatibility requirements.

**Advantages to test**
- Browser-oriented APIs and broad web-platform support.
- Bundled engine reduces provider-version variability.
- Explicit runtime/session model suitable for a native browser architecture.

**Risks to test**
- Larger APK and ABI-specific artifact footprint.
- Engine security updates become part of SYNTAX's release cadence.
- Java 17/build-tool compatibility and exact stable dependency support must be checked.
- Memory, startup, tab lifecycle, media, downloads, accessibility and renderer recovery must be measured on the target device.

### Independent architecture reference

Mozilla's Android browser components documentation describes an engine abstraction with WebView and GeckoView implementations. This is evidence that a narrow engine boundary can be useful; it is not a reason to implement and maintain two engines in SYNTAX before a requirement exists.

## 3. Comparative scoring model

Score each engine from 1–5 only after the same test suite has been run. A missing test result is **unknown**, not a zero or a pass.

| Criterion | Weight | Evidence |
|---|---:|---|
| Security controls and safe defaults | 25% | TLS/mixed content, file/content URLs, origin isolation, JavaScript bridge absence, permissions, renderer isolation/recovery |
| Everyday browser feature completeness | 20% | Tabs/session restore, navigation, downloads, file chooser, media, pop-ups, permissions, accessibility |
| Compatibility breadth | 15% | Real-site compatibility, modern APIs, provider/device variance, API-level matrix |
| Reliability and recovery | 10% | Crashes, process death, low memory, offline, interrupted downloads, restore |
| Performance and memory | 10% | Cold start, first paint, tab switching, 1/3/5 tab memory, battery under fixed workload |
| Artifact/storage footprint | 10% | APK/AAB size by ABI, installed size, cache/data growth |
| Maintenance and update burden | 10% | Stable release cadence, security update lag, dependency compatibility, release workload |

A high weighted score cannot compensate for a critical security failure. Any engine that fails a mandatory security or core browser feature gate is rejected regardless of score.

## 4. Required common test protocol

Run both engine candidates on the same hardware, OS images, network, workload and app shell. Use the same native browser chrome and persistence layer so the comparison isolates the engine.

### Functional tests
- HTTPS navigation, redirects, history/back-forward and new-window/pop-up policy.
- Tabs/session lifecycle, restore after process death and tab close.
- Downloads: content disposition, MIME handling, progress, cancellation, interrupted transfer and safe file handoff.
- File chooser and content URI handling.
- Media playback, audio focus, fullscreen and orientation.
- Site permissions, geolocation/camera/microphone prompt policy and revocation.
- TLS failures, mixed content, cleartext policy, external intents and file/content URL restrictions.
- Accessibility, keyboard navigation, screen readers and text scaling.

### Security tests
- Arbitrary website JavaScript cannot reach native browser chrome, plugin manager, plugin storage, update service or permission broker.
- No broad JavaScript interface exposed to arbitrary pages or frames.
- Origin-scoped permissions are enforced and revocable.
- Unsafe TLS, mixed content, file URL and intent cases fail closed.
- Renderer crash or malicious page cannot corrupt browser-owned state.
- Website and plugin execution contexts remain separate.

### Performance and reliability tests
- Cold launch and first meaningful paint across 10 repetitions.
- Fixed page set across 1, 3 and 5 tabs.
- Memory before launch, after one tab, after five tabs and after tab closure/idle.
- Low-memory process kill, app background/foreground and renderer recovery.
- Offline transition and network interruption.
- APK size by ABI, installed size and engine cache growth.
- Repeat on a clean install and after an app update.

## 5. Android compatibility matrix

Test the widest range that the selected engine and all required dependencies genuinely support. Initial evaluation points:

| Android API | Platform | Role |
|---:|---|---|
| 26 | Android 8.0 | Candidate lower-bound probe only |
| 28 | Android 9 | Compatibility boundary |
| 29 | Android 10 | Storage behaviour transition |
| 31 | Android 12 | Modern permission/background behaviour |
| 35 | Android 15 | Primary physical-device acceptance target |
| Latest stable API | Current Android | Forward compatibility |

Add a real device for any API/provider combination that behaves materially differently from the emulator. Record exact model, build fingerprint, API, ABI, available RAM, WebView provider package/version, engine artifact version and test result. A passing API 35 device does not prove API 26 support.

## 6. Plugin JavaScript runtime — separate candidate evaluation

AndroidX JavaScriptEngine stable `1.1.1` is the leading candidate for a proof because the official release page identifies it as the current stable release and includes a fix to `JavaScriptSandbox.isSupported()`. The sandbox is provider-dependent; support must be detected on the installed provider, not inferred from Android API level.

AndroidX `1.2.0-alpha01` adds concurrent sandbox creation APIs. It is alpha and is not selected for production v1. The first production candidate remains a serial one-session-at-a-time model until the stable API, process boundaries, termination and resource controls are proven.

Required tests:
- Runtime support and required feature checks on each target provider.
- Sandbox creation and close; verify process termination.
- Forced close with pending evaluations; no late message accepted.
- Sequential plugin session switching.
- Evaluation timeout, oversized input/output, memory exhaustion and recovery.
- Unsupported provider: plugin execution disabled, browser remains usable.
- Website WebView/GeckoView cannot reach the plugin runtime or broker.
- No fallback to in-process JavaScript or website WebView.

A separate process is not by itself proof of a complete hostile-code security boundary. The threat model must account for provider implementation, Android sandbox policy, broker protocol, resource exhaustion and data access.

## 7. Selection gate

The later full-browser engine decision record must include:
1. Exact engine artifact/provider version and build configuration.
2. Exact Android min/target SDK proposal with dependency evidence.
3. Full test matrix, failures, measured results and weighted score.
4. Critical security gate outcomes.
5. APK/installed size and memory/performance comparison.
6. Maintenance/update implications and release burden.
7. Reasoned final selection and any accepted limitations.

Until that evidence exists, the later full-browser engine and final minimum API remain **open**. Goal 0 may proceed with WebView behind the replaceable boundary and the current prototype API configuration; do not add both engines to a release build merely to keep the choice open.

## 8. Sources

- Android Developers, *Embedding web content into your app as primary or supporting content*, updated 2026-10-01: https://developer.android.com/develop/ui/views/layout/webapps/embed-web-content-in-app
- Mozilla, *GeckoView*: https://mozilla.github.io/geckoview/
- Mozilla, *GeckoView architecture*: https://source.firefox.dev/docs/mobile/android/geckoview/contributor/geckoview-architecture.html
- Mozilla, *GeckoView consumer quick start* (Java 17 compatibility requirements): https://source.firefox.dev/docs/mobile/android/geckoview/consumer/geckoview-quick-start.html
- Mozilla Android Components, engine abstraction and WebView/GeckoView implementations: https://github.com/mozilla-mobile/firefox-android/blob/main/docs/components.md
- Android Developers, *JavaScriptEngine release notes*: https://developer.android.com/jetpack/androidx/releases/javascriptengine
- Android Developers, *Executing JavaScript and WebAssembly*: https://developer.android.com/develop/ui/views/layout/webapps/jsengine

## 9. Explicit boundaries

This evaluation record does not create an app, engine dependency, plugin runtime, signing key, signature, release, publication or deployment. It does not accept the plugin contract or claim device testing. The existing EXTENZA repository and artifacts remain untouched. All previously recorded approval gates remain in force.


---

## 5. Current upstream compatibility findings — 24 December 2026

### GeckoView

- Mozilla's current GeckoView consumer guide requires Java 17 compatibility settings.
- Mozilla's GeckoView minimum SDK was raised to API 26 / Android 8.0, and current Mozilla issue records confirm that API 26 remains the minimum.
- The latest stable artifact visible in the Maven version index at research time is `162.0.20261218144139` (published 18 December 2026). Pin the exact stable artifact only after dependency-size and device tests.
- Mozilla's consumer guide explicitly recommends evaluating Android Components when building a browser rather than assuming raw GeckoView alone supplies browser UX.
- GeckoView's bundled engine offers more control over the rendering engine and consistent engine versioning, but it increases the app's native binary footprint and means SYNTAX must ship engine security updates itself.

Sources:
- GeckoView consumer guide / Java 17: https://mozilla.github.io/geckoview/consumer/docs/geckoview-quick-start.html
- GeckoView minSdk 26 decision: https://bugzilla.mozilla.org/show_bug.cgi?id=1982312
- Current GeckoView artifact version index: https://mvnrepository.com/artifact/org.mozilla.geckoview/geckoview
- Android Components recommendation: same GeckoView consumer guide.

### Android WebView

- AndroidX WebKit stable `1.18.0` was published 16 December 2026. AndroidX WebKit 1.16 raised its minSdk to API 24; 1.18 is the current stable line in the official release notes.
- WebView is updated as a system/provider component on supported Android devices, reducing SYNTAX's need to bundle and ship engine binaries.
- Its exact feature/API support depends on the installed WebView provider. The browser must record provider package/version and gate optional APIs.
- A WebView-based browser still needs native host implementation for tabs, navigation, history, downloads, site permissions, private browsing, and secure browser chrome. The rendering component does not supply a complete browser product.

Sources:
- AndroidX WebKit release history: https://developer.android.com/jetpack/androidx/releases/webkit
- Android WebView guidance: https://developer.android.com/develop/ui/views/layout/webapps/webview

### Plugin runtime compatibility affects the whole-product floor

- AndroidX JavaScriptEngine stable `1.1.1` was published 23 September 2026.
- JavaScriptSandbox is supported on API 26+ only when the installed WebView implementation meets its provider-version requirement. Android's documentation says to call `JavaScriptSandbox.isSupported()` before use and to check each required feature.
- A Google source change in September 2026 raised the provider minimum to WebView version code `5112_000_00` (Chromium M112). Thus Android API level alone does not guarantee plugin sandbox support.
- Unsupported providers must fail closed for plugin execution while browser browsing remains available. Do not fall back to WebView/GeckoView page JavaScript or in-process execution.

Sources:
- AndroidX JavaScriptEngine 1.1.1 release: https://developer.android.com/jetpack/androidx/releases/javascriptengine
- Android JavaScriptSandbox support guidance: https://developer.android.google.cn/develop/ui/views/layout/webapps/jsengine
- Provider minimum change: https://android.googlesource.com/platform/frameworks/support/%2B/459f5a832fa808991e1dbbb47bceb95e9e2f8eb2

## 6. Updated evaluation implications

1. A whole-product minSdk of API 26 is the current leading baseline if both browser and secure plugin execution must be available on every supported device. WebView's lower library floor does not remove JavaScriptSandbox's API-26 requirement; GeckoView itself also requires API 26.
2. If the product prioritizes browser-only support below API 26, WebView could be considered with plugin execution disabled on unsupported devices. This is a separate support-tier decision and should not be assumed.
3. Engine selection remains open. GeckoView has browser-focused control but higher package/update costs; WebView has lower bundle cost and independent engine updates but provider variability and browser-specific feature constraints.
4. Before choosing, measure actual AAR/APK size by ABI, cold start, memory, tab cost, renderer recovery, downloads, permissions and web compatibility on the physical target. The current user's Galaxy A14 4G / Android 15 is the primary performance device; no such measurements have yet been run.
5. Compare GeckoView with selected Android Components modules, not just raw GeckoView. Record license and transitive dependency footprint.
6. Keep the JavaScriptSandbox plugin runtime separate from whichever browser engine is selected.

**Current status:** Goal 0 uses Android System WebView behind a replaceable boundary. The final full-browser engine and minimum Android API remain open; API 26 is a candidate evaluation point, not a support guarantee. No GeckoView dependency has been added to the app and no APK has been built or signed.


---

## 7. Dependency footprint and transitive-vulnerability probe — 24 December 2026

A read-only GitHub Actions metadata probe ran successfully: [51659471053](https://github.com/PeareMichael/Syntax/actions/runs/51659471053), runner commit `9dfb492e91b19a10cecc6cee1d1af31b840a970f`.

### Exact artifact sizes from Maven Content-Length

| Artifact | Download size |
|---|---:|
| GeckoView 162.0.20261218144139 aggregate AAR | 251,108,842 bytes (239.5 MiB) |
| GeckoView arm64-v8a AAR | 94,011,155 bytes (89.7 MiB) |
| GeckoView armeabi-v7a AAR | 91,037,705 bytes (86.8 MiB) |
| AndroidX WebKit 1.18.0 AAR | 295,710 bytes (0.28 MiB) |
| AndroidX JavaScriptEngine 1.1.1 AAR | 104,765 bytes (0.10 MiB) |

These are AAR download sizes, not final APK sizes. A final GeckoView APK may be smaller when only one ABI is packaged, but it still adds a substantial native engine payload. A split arm64 build is the relevant comparison for the primary device; no final APK was built.

### Transitive dependency finding

The pinned POMs show:
- GeckoView 162.0.20261218144139 brings Media3 1.11.1, which brings Guava 33.3.1-android.
- AndroidX JavaScriptEngine 1.1.1 declares Guava 32.0.1-android.
- CVE-2026-102554 affects Guava versions through 33.7.1 and is fixed in 33.7.2-android. Maven dependency listings flag the GeckoView path; the JS Engine POM independently declares an older affected version.

**Required mitigation before either candidate enters the app:** enforce a tested dependency constraint for `com.google.guava:guava:33.7.2-android` (or a later verified fixed release), inspect the resolved runtime graph, run compatibility tests and scan the final graph. Do not accept the upstream POM defaults as-is. This is a dependency-resolution requirement, not an app dependency change yet.

### Updated trade-off

- GeckoView gives a browser-focused, bundled engine and consistent engine versioning, but its arm64 AAR alone is about 90 MiB and it increases APK size, memory pressure and the responsibility to ship engine security updates.
- WebView + AndroidX WebKit has a tiny app-side library footprint and receives engine updates from the installed provider. It has provider/API variability and still requires a native browser shell and feature-specific compatibility handling.
- Both options still require the separate JavaScriptSandbox plugin runtime, which depends on a sufficiently recent system WebView provider. Browser engine choice does not remove that requirement.

**Evaluation status:** The measured dependency footprint materially favors WebView for a small personal-use APK and a low-memory phone, while GeckoView remains viable if browser feature/control tests justify the extra size. No engine is selected until rendering, memory, startup, tabs, downloads, permission, crash-recovery and compatibility tests are run.


---

## Goal 0 direction clarification — 25 December 2026

Goal 0 is not the complete everyday browser. Its accepted engine direction is Android System WebView behind a replaceable internal interface, paired with a minimal native browser shell. This avoids bundling a large engine and allows the smallest installable browser foundation to be delivered first.

The WebView/GeckoView comparison remains useful for the later complete-browser goal. The measured dependency footprint and provider differences must still be considered before final full-browser scope is frozen. The current prototype's `minSdk 26` is not a support guarantee; Goal 0's minimum support claim must be based on actual dependency/build/device evidence.

Plugin runtime evaluation remains separate from browser rendering. AndroidX JavaScriptSandbox availability is provider-dependent; do not implement plugin execution or assume it is supported merely because WebView is present.


## 8. Repeatable dependency-metadata probe retained in Goal -1

The read-only probe from `architecture/engine-evaluation` is preserved as:
- `tools/engine-dependency-probe.py`
- `.github/workflows/engine-dependency-probe.yml`

The workflow is manual-dispatch only in the Goal -1 branch; it does not run on every push. It reads Maven artifact Content-Length metadata and POM dependency declarations only. It does not resolve or add dependencies, download/assemble an APK, scan a final runtime graph or test on device.

Historical successful metadata-only runs:
- [51659471053](https://github.com/PeareMichael/Syntax/actions/runs/51659471053), runner commit `9dfb492e91b19a10cecc6cee1d1af31b840a970f`.
- [51659565205](https://github.com/PeareMichael/Syntax/actions/runs/51659565205), branch head `2ea7b01f44a5c857d94e496cc696b9e034609be5`.

The observed GeckoView AAR sizes and Guava dependency concern above remain evaluation evidence, not a final engine selection. No GeckoView, AndroidX WebKit or JavaScriptEngine dependency was added to the Android app by this probe. Goal 0 continues with the existing WebView prototype behind a replaceable boundary; the full-browser engine decision remains open pending the documented comparative/device tests.

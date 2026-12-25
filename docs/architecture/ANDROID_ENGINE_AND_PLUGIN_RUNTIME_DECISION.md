# SYNTAX — Android Engine and Plugin Runtime Decision

**Decision date:** 2026-12-24  
**Status:** Goal 0 uses WebView initially; final full-browser engine and Android minimum remain open  
**Scope:** Goal 1 native browser and Goal 2 plugin runtime  
**Repository:** `PeareMichael/Syntax`

## Decision summary

1. **Browser engine:** compare Android System WebView and GeckoView through documented requirements, clean builds, provider/engine security review, feature compatibility, APK size, memory, performance and physical-device tests. The `BrowserEngine` adapter is the replaceable boundary for the Goal 0 WebView implementation, not a commitment to ship two engines.
2. **Android minimum:** no minimum SDK is selected. Determine the widest reliably supportable range after checking the chosen engine, JavaScript runtime, dependencies and emulator/physical-device matrix. API 26 is a candidate test point, not an approved support floor.
3. **Plugin JavaScript runtime:** AndroidX JavaScriptEngine stable `1.1.1` is the current leading candidate for a proof, not a final implementation commitment. Test actual process boundaries, provider support, termination and resource controls.
4. **Plugin runtime support:** check `JavaScriptSandbox.isSupported()` and every required feature at runtime. If unavailable, fail closed and disable plugin execution; never fall back to website WebView, GeckoView, in-process JavaScript or native plugin code.
5. **No alpha runtime APIs for production:** do not adopt `1.2.0-alpha01` concurrent-sandbox APIs for production v1. It may be evaluated in a disposable research spike only if needed, without shipping alpha APIs.

This corrects the earlier premature GeckoView selection: the accepted master decision delegates the full-browser engine to comparative evaluation and device testing. Goal 0 uses WebView initially behind a replaceable boundary; the final full-browser engine and minimum Android API remain open.

## Browser engine comparison

### Browser engine comparison — decision pending

- Mozilla describes GeckoView as suited to mobile browsers, self-contained, and standards compliant. The engine bundled and tested with the app is the engine that runs on the device, reducing provider-version variation.
- Mozilla's own GeckoView documentation says Android WebView is not intended for building browsers, disables some advanced Web APIs, and varies by the WebView version installed on each phone.
- The later complete-browser goal is a complete everyday browser, not a thin web wrapper. Goal 0 is deliberately smaller and uses WebView as its initial engine. A browser-focused engine may be reconsidered for the later full-browser goal if measured feature, compatibility and performance evidence justifies it.
- GeckoView remains an embedded rendering component; SYNTAX must still implement its own native browser chrome, tabs, navigation, downloads, bookmarks, history, permissions, privacy controls and update UX.

### Trade-offs to measure

- GeckoView is bundled with the APK, increasing app artifact size and making browser-engine security updates part of SYNTAX's own release/update cadence.
- The system WebView provider is independently updated by Android/device vendors; using it as the browser engine would reduce bundled engine size but expose SYNTAX to provider-version differences and browser feature gaps.
- GeckoView memory, cold-start, tab cost, media, downloads, file chooser, permissions, renderer recovery and low-storage behaviour must be measured on the actual device before Gate B.
- The `BrowserEngine` adapter is an abstraction boundary, not a promise of a second engine implementation. Do not add dual-engine complexity until test evidence demonstrates a need.

### Browser security rules

- Browser chrome, address bar, permission prompts, update/install flows and plugin-management UI remain native and host-owned.
- Do not expose a broad `addJavascriptInterface` bridge to arbitrary websites or frames.
- Website JavaScript receives no SYNTAX plugin API, Android API, private browser data or plugin broker authority.
- Keep origin/site permission handling, TLS errors, mixed content, file/content URLs, external intents, downloads and pop-ups under explicit host policy.
- No engine choice relaxes the browser-owned security boundary.

## Android version policy

- API 26 is a candidate compatibility test point because current GeckoView and AndroidX JavaScriptSandbox requirements both converge there. It is not a selected `minSdk` and does not imply that every API-26 WebView provider supports the plugin sandbox.
- Compare API 24/26 support if WebView is selected, and decide whether browser-only support below API 26 is worth the additional product complexity.
- Freeze `minSdk` only after dependency manifest inspection, clean builds and a real API-26 emulator/device compatibility pass.
- Set `compileSdk` and `targetSdk` to the latest stable Android SDK supported by the build toolchain at implementation freeze; document the exact versions in the build evidence. Do not chase preview SDKs.
- Primary physical acceptance device: the user's Samsung Galaxy A14 4G on Android 15 / API 35. Record exact build fingerprint, WebView provider package/version, storage and memory state during tests.
- Emulator matrix: API 24 and API 26 comparison points, API 35 target-device parity, and the latest stable Android API available at final acceptance. The final supported API remains undecided; Goal 0's current prototype configuration is minSdk 26 and is not a support guarantee.
- API 26 minimum does not imply JavaScriptSandbox availability. That feature is provider-dependent and must be probed independently.

## Plugin runtime decision

### Stable baseline

Use `androidx.javascriptengine:javascriptengine:1.1.1` as the first candidate. AndroidX documentation states that a JavaScriptSandbox connects to an isolated process exclusive to the calling app, and the stable API permits only one sandbox process per app at a time. Closing the sandbox terminates the isolated process and pending evaluations.

For v1:
- Run only one plugin runtime session at a time.
- Do not run multiple mutually untrusted plugins in separate isolates within the same sandbox process and claim strong isolation between them.
- On stop, permission revocation, timeout, update, uninstall or failure: cancel pending work, invoke bounded cleanup where possible, close the sandbox, and verify that the process is terminated before a different plugin starts.
- Check support before creation and check every required runtime feature before depending on it.
- Enforce host-side message size, output size, deadlines, request correlation, capability checks and storage quotas. The sandbox is not a replacement for the broker.
- No background plugin execution in v1.
- Unsupported provider/runtime means plugin execution unavailable with a clear diagnostic; browsing must continue normally.

### Stable versus alpha plugin runtime APIs

AndroidX JavaScriptEngine `1.2.0-alpha01` adds shared and dedicated sandbox creation APIs for multiple concurrent sandboxes. This is an alpha release, not the selected stable baseline. Do not use it to promise concurrent plugin execution. Reconsider only after a stable release, an updated threat model and device evidence for process boundaries, resource limits and termination.

### Runtime and browser engine remain separate

GeckoView renders untrusted web pages. AndroidX JavaScriptSandbox executes plugin JavaScript in its restricted isolated process. Do not execute plugins inside a GeckoView browser session or ordinary website WebView. Do not expose the plugin broker to page content.

## Required proof before Gate B / Gate E

- [ ] Build and launch a GeckoView proof on API 26 and the user's API 35 device.
- [ ] Record exact GeckoView stable artifact version, APK size by ABI, startup time, memory use and low-memory behaviour.
- [ ] Verify tabs/session lifecycle, navigation, TLS error handling, downloads, file chooser, media, permissions, renderer crashes, process death and accessibility.
- [ ] Verify WebView provider package/version on the user's device independently of GeckoView.
- [ ] Verify JavaScriptSandbox support and required feature flags on API 35; record the result, not an inferred support claim.
- [ ] Verify sandbox start/stop, forced close, pending-evaluation termination, sequential plugin switching, timeouts, memory exhaustion and recovery.
- [ ] Verify unsupported-provider behaviour: plugin execution fails closed while browser browsing remains functional.
- [ ] Verify no browser website can reach native browser chrome, plugin APIs, plugin storage or permission broker.
- [ ] Reassess API 26 support using actual dependency metadata and emulator/device evidence before freezing the minimum.

## Evidence and sources reviewed

- AndroidX JavaScriptSandbox API: https://developer.android.com/reference/androidx/javascriptengine/JavaScriptSandbox
- AndroidX JavaScriptEngine release history: https://developer.android.com/jetpack/androidx/releases/javascriptengine
- Android security guidance for WebView and JavaScript interfaces: https://developer.android.com/privacy-and-security/security-tips
- Mozilla GeckoView overview: https://mozilla.github.io/geckoview/
- Mozilla GeckoView minimum SDK change: https://bugzilla.mozilla.org/show_bug.cgi?id=1982312
- Mozilla Fenix/Focus minimum SDK change: https://bugzilla.mozilla.org/show_bug.cgi?id=1981499
- GeckoView consumer setup: https://mozilla.github.io/geckoview/consumer/docs/geckoview-quick-start

## Explicit non-acceptance

This record does not claim that GeckoView or JavaScriptSandbox has been built, installed or tested on the user's device. It does not close A1–A3 or accept the plugin contract. It does not authorize signing, key creation/change, publication, deployment, spending, permission expansion, merging or destructive actions. No application/runtime source or dependencies are changed by this architecture decision.


## Decision-governance correction — 24 December 2026

The master user decision record `docs/USER_DECISIONS/MASTER_DECISIONS_2026-12-24.md` selects comparative evaluation for the browser engine and the widest reliably supportable Android range. Therefore, any earlier wording in this file that appeared to select GeckoView or API 26 as final is superseded. GeckoView and API 26 are evaluation candidates only. The engine and minimum API remain open until evidence-based comparison and device tests are recorded. AndroidX JavaScriptEngine 1.1.1 remains a candidate proof target, not an accepted security boundary.


## 9. Updated dependency-footprint evidence

The separate `architecture/engine-evaluation` branch records read-only Maven metadata run [51659471053](https://github.com/PeareMichael/Syntax/actions/runs/51659471053):
- GeckoView 162.0.20261218144139 aggregate AAR: 251,108,842 bytes; arm64-v8a AAR: 94,011,155 bytes.
- AndroidX WebKit 1.18.0 AAR: 295,710 bytes.
- AndroidX JavaScriptEngine 1.1.1 AAR: 104,765 bytes.
- Both GeckoView's Media3 dependency path and JavaScriptEngine 1.1.1 declare Guava versions affected by CVE-2026-102554. Any app candidate must constrain Guava to 33.7.2-android or later after compatibility and dependency-graph testing.

This materially favors WebView for app footprint, but no engine is selected without real feature/performance tests. No app dependency or APK was added.


---

## Goal 0 scope and engine direction — 25 December 2026

The owner-approved Goal 0 acceptance target is the smallest usable installable Android SYNTAX application: working browser engine, basic interface, address/search, navigation controls, persistent basic settings, and GitHub-based update discovery/download/verification/Android installer handoff with user confirmation.

For this milestone:
- Use Android System WebView behind the replaceable `BrowserEngine` boundary.
- Do not add GeckoView or maintain two engines.
- Do not require full tabs/bookmarks/history/download manager/private browsing/site-permission UI before Goal 0 acceptance.
- Keep the full-browser WebView/GeckoView comparison as later evidence-led work.
- Treat minSdk 26 as the current prototype setting only; no final compatibility claim is made until Goal 0's build/dependency and device tests prove it.

The plugin runtime decision remains separate. AndroidX JavaScriptSandbox 1.1.1 is a candidate for a later proof, not an implemented or accepted production security boundary. Plugin execution remains blocked until runtime, broker, publisher trust, package admission and device gates are proven.

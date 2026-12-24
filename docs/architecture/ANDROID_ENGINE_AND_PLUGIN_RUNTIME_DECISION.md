# SYNTAX — Android Engine and Plugin Runtime Decision

**Decision date:** 2026-12-24  
**Status:** Technical direction selected for implementation proof; device acceptance remains open  
**Scope:** Goal 1 native browser and Goal 2 plugin runtime  
**Repository:** `PeareMichael/Syntax`

## Decision summary

1. **Browser engine:** use Mozilla GeckoView on its stable release channel behind a narrow internal `BrowserEngine` adapter. Do not use Android System WebView as the primary browser engine for the first implementation proof.
2. **Provisional minimum Android version:** API 26 (Android 8.0). Do not claim support until the exact stable GeckoView dependency and app build are tested on API 26 and the physical target.
3. **Plugin JavaScript runtime:** use AndroidX JavaScriptEngine stable `1.1.1` as the initial implementation candidate. Keep the v1 runtime serial: one active plugin session at a time and close the sandbox process before another plugin session starts.
4. **Plugin runtime support:** check `JavaScriptSandbox.isSupported()` and every required feature at runtime. The WebView provider installed on the device supplies the sandbox implementation. If unavailable, fail closed and disable plugin execution; never fall back to website WebView, GeckoView, in-process JavaScript or native plugin code.
5. **No alpha runtime APIs:** do not adopt JavaScriptEngine `1.2.0-alpha01` concurrency APIs for the first implementation. Re-evaluate only after a stable release and renewed isolation review.

This supersedes the earlier preference for WebView as the first browser-engine proof. It does not close the device, performance, security or architecture acceptance gates.

## Browser engine comparison

### Why GeckoView is selected

- Mozilla describes GeckoView as suited to mobile browsers, self-contained, and standards compliant. The engine bundled and tested with the app is the engine that runs on the device, reducing provider-version variation.
- Mozilla's own GeckoView documentation says Android WebView is not intended for building browsers, disables some advanced Web APIs, and varies by the WebView version installed on each phone.
- SYNTAX's accepted first goal is a complete everyday browser, not a thin web wrapper. A browser-focused engine gives the product a better foundation for consistent navigation, web compatibility and browser-specific controls.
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

- Set `minSdk = 26` provisionally. Mozilla's GeckoView project records the move of GeckoView to API 26 / Android 8.0; its Fenix/Focus browser projects also moved to API 26.
- This is a technical baseline, not a claim that every API-26 device/provider supports all SYNTAX features.
- Freeze `minSdk` only after dependency manifest inspection, clean builds and a real API-26 emulator/device compatibility pass.
- Set `compileSdk` and `targetSdk` to the latest stable Android SDK supported by the build toolchain at implementation freeze; document the exact versions in the build evidence. Do not chase preview SDKs.
- Primary physical acceptance device: the user's Samsung Galaxy A14 4G on Android 15 / API 35. Record exact build fingerprint, WebView provider package/version, storage and memory state during tests.
- Emulator matrix: API 26 minimum, API 35 target-device parity, and the latest stable Android API available at the time of final acceptance.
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

### Why not the alpha concurrency API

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

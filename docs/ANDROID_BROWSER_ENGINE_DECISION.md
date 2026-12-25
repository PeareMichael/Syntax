# SYNTAX Android browser engine decision — Goal 0

**Decision date:** 25 December 2026  
**Scope:** Goal 0 / first personal-use Android browser release only  
**Decision:** Use Android System WebView for the 0.1.0 foundation. Re-open the choice only if physical-device or compatibility evidence shows a material blocker.

## Rationale

1. **Device footprint and resource budget.** The read-only dependency probe recorded a GeckoView 162 arm64 AAR of 94,011,155 bytes. AndroidX WebKit's API wrapper was 295,710 bytes; the actual WebView engine is supplied and updated by the Android system, not bundled as a comparable AAR. This is a substantial APK-footprint advantage for the first release and the target Galaxy A14's constrained memory/storage budget. See FIRST_TWO_GOALS_ACTION_PLAN.md §§23.4–23.5 and workflow run https://github.com/PeareMichael/Syntax/actions/runs/51659471053.
2. **Maintenance and patch delivery.** System WebView receives engine updates independently of the SYNTAX APK. SYNTAX can report the provider package/version and does not need to bundle or independently ship a full browser engine for the first milestone.
3. **Existing implementation and evidence.** The current native browser shell, lifecycle recovery, navigation, downloads, permissions and smoke tests are implemented around WebView. Switching engines now would require a substantial port and a new complete validation cycle.
4. **Dependency risk.** The GeckoView dependency probe found a transitive Guava version affected by CVE-2026-102554 and recorded a requirement for a tested override to Guava 33.7.2-android or later plus a resolved dependency scan before adoption. That extra dependency remediation is not justified for the first release without a demonstrated WebView blocker.

## Accepted trade-offs and limits

- The WebView provider version can differ between Android devices and is maintained by the device/system update channel.
- WebView is an embeddable rendering component, not a complete browser engine distribution. Some browser-grade features and advanced web APIs may differ from Firefox/GeckoView.
- Do not claim GeckoView-equivalent site isolation or full browser-engine parity. Do not add a JavaScript-to-native bridge for ordinary websites.
- Continue to enforce the implemented restrictions: file/content access disabled, file-URL cross-access disabled, mixed content blocked, Safe Browsing enabled, third-party cookies disabled, sensitive site permissions HTTPS-only and user-mediated, renderer recovery, and no browsing telemetry by default.

## Required validation before Goal 0 acceptance

- Pass the API 35 emulator suite, including cold MainActivity launch, restricted WebView settings, local rendering, lifecycle resume, permission cancellation/isolation, storage and manifest-verifier tests.
- Record the exact WebView provider package/version and memory probe from the API 35 run.
- Verify on the user's Galaxy A14 that the installed system WebView provider is present, current enough for normal browsing, and that the app's startup, rendering, tab use, permissions, downloads and recovery are acceptable.
- Re-open this decision if a critical target site/API fails, provider support is unreliable on the target Android range, or physical-device memory/performance evidence is unacceptable. Any engine switch requires a new compatibility/security/dependency review and complete regression tests.

This is a scoped 0.1.0 implementation decision, not a claim that WebView is universally superior to GeckoView or that physical-device acceptance has already occurred.

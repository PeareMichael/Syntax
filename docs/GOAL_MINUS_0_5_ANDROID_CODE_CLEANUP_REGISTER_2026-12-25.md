# SYNTAX Goal -0.5 — Android Code Cleanup Register (Initial)

**Assessment date:** 25 December 2026  
**Source baseline:** `bb657c1219cb5320c99e0e2fd8f8c3d1303d7971`  
**Working branch:** `goal-minus-0.5/engineering-readiness`  
**Status:** Initial read-only assessment; no application source changed. The register is being reconciled with exact-head APK-free CI evidence.

| ID | Path / area | Finding | Classification | Risk | Disposition / next action |
|---|---|---|---|---|---|
| CR-01 | `MainActivity.java` | The Activity constructs the complete UI, owns navigation actions, configures WebView, handles browser state, progress, errors and renderer recovery. | Safe refactor candidate | Medium | Defer extraction until the architecture map and test seams are agreed. Preserve behaviour; no feature expansion. |
| CR-02 | Browser engine boundary | Product/architecture documentation describes WebView behind a replaceable engine boundary, but the current source directly constructs `new WebView(this)` in `MainActivity`; the accepted source tree has no separate engine interface/adapter. | Architecture/documentation mismatch; required decision | Medium | Record the actual implementation fact. Decide the smallest truthful adapter boundary before Goal 0 implementation; do not claim it already exists. |
| CR-03 | `MainActivity.java` formatting | Several methods and declarations are densely compressed onto single lines, unlike the more consistently formatted policy and test classes. | Cosmetic cleanup candidate | Low | Defer a formatting-only pass until functional baseline CI is green; no semantic changes. |
| CR-04 | WebView lifecycle / renderer recovery | Renderer-process exit destroys the failed WebView and recreates the Activity. Existing instrumentation exercises rendering, settings and state restore, but the inspected test does not demonstrate an actual renderer-process crash/recovery. | Verification gap | Medium | Design a deterministic, APK/device-gated renderer recovery test later; do not claim this path is runtime-verified. |
| CR-05 | Navigation and address policies | Address resolution and HTTPS navigation are isolated in separate pure-Java classes with focused JUnit suites. | Retain as-is | Low | Preserve these testable boundaries; no cleanup required absent new evidence. |
| CR-06 | Settings and update services | No durable settings store or GitHub updater/installer service exists in the current app source. | Product-scope gap, not cleanup | N/A | Keep in Goal 0 roadmap; do not implement during Goal -0.5. |
| CR-07 | Tabs, bookmarks, history and downloads | These full-browser features are absent from the current scaffold. | Deferred product scope, not cleanup | N/A | Keep out of stabilisation; roadmap separately. |
| CR-08 | Plugin host/runtime | No production plugin host/runtime or plugin manager exists in the Android app source. | Deferred product scope, not cleanup | N/A | Keep behind contract/runtime readiness gates; do not implement during Goal -0.5. |

## Source observations

- `MainActivity.java` is 242 lines and is the central UI/WebView/lifecycle implementation.
- `BrowserAddressResolver.java` and `BrowserNavigationPolicy.java` are separate pure-Java policy classes with JUnit tests.
- The manifest requests INTERNET only; cleartext traffic is disabled; app backup is disabled.
- WebView JavaScript is enabled for ordinary websites, but no broad native JavaScript bridge is installed.
- File/content access and mixed content are disabled; Safe Browsing is enabled; third-party cookies are disabled.
- Historical exact-code CI evidence is 34/34 JVM tests passed on code head `2b87e442e0f4a703aa93f18da578b1f0e402d39f`. Current Goal -0.5 exact-head JVM CI run `51707922937` passed on `71caae13de4489ffb0166f04e6b484b15c88cf0c`; the JUnit XML artifact was uploaded, but its exact test count has not been extracted. Contract validation run `51707922833` also passed on the same commit. See the baseline report for exact job/step evidence.

## Cleanup policy

No source refactor is approved by this register alone. Any accepted cleanup must be small, reviewable, preserve the current browser behaviour, add/update relevant tests, and be recorded against the exact resulting commit. Do not combine cleanup with Goal 0 feature work.

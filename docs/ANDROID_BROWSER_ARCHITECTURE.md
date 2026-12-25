# SYNTAX Android Browser Architecture — Goal 0

**Status:** Working architecture baseline; decisions remain subject to implementation evidence and the Goal 0 acceptance gates.
**Repository:** `PeareMichael/Syntax`
**Implementation branch:** `implementation/android-browser-foundation`
**Current rendering implementation:** Android System WebView hosted by a native Android Activity.

## 1. Product boundary

SYNTAX is a native Android browser. Website content is rendered by an Android-provided rendering component; the browser's address bar, navigation, settings, tab controls, trusted prompts, storage policy and update UI remain native host-owned surfaces.

This phase does not introduce a desktop/web wrapper, an alternate rendering engine, arbitrary native plugin execution, background telemetry, or automatic APK installation.

## 2. Rendering-engine decision

### Current decision: retain Android System WebView for the first usable browser foundation

Reasons:
- It is already integrated in the current Android app and has a real API 35 emulator smoke test.
- The Android platform/provider supplies engine updates independently of the app's release.
- It avoids adding a large second engine dependency before browser basics and device behaviour are measured.
- The current app can exercise the standard WebView navigation, settings and lifecycle APIs.

Trade-offs and limits:
- SYNTAX does not control the provider's release schedule or patch rollout.
- WebView process isolation and provider behaviour must not be described as a SYNTAX-controlled sandbox.
- Multiple independent profiles and advanced extension facilities are not assumed.
- Provider package/version must be recorded in diagnostic test output, and unsupported or missing provider states must fail clearly.

GeckoView remains a future reconsideration only if measured requirements show WebView cannot meet an agreed capability, compatibility, privacy or reliability need. Any engine migration requires a documented comparison, dependency/size review and regression evidence; it is not part of this current implementation step.

## 3. Logical modules and ownership

Keep module boundaries explicit even while the initial app remains a small Java Android application.

| Boundary | Responsibility | Must not own |
|---|---|---|
| BrowserActivity / native shell | Native chrome, user interaction, window/insets, trusted dialogs | Website DOM or plugin authority |
| AddressResolver | Normalize HTTP(S), distinguish search input, reject unsupported schemes and credentials | Navigation history or network execution |
| BrowserController | Coordinate navigation commands and visible loading/error state | Persistent storage schema |
| BrowserEngine adapter | Encapsulate WebView creation, configuration, callbacks and destruction | Browser chrome or host permission grants |
| Session/Tab store | Active tab metadata and restorable session state | WebView internal implementation details |
| BrowserDataStore | Bookmarks, history, settings and download metadata | Raw WebView cache internals |
| DownloadCoordinator | Validate download requests, destination and progress/cancel state | Silent access to arbitrary files |
| SitePermissionCoordinator | Translate web permission requests into host-owned decisions | Automatic grants |
| UpdateCoordinator | Discover release metadata, verify expected package/version/digest and hand off to Android | Silent installation or signing keys |
| PluginHost boundary (later) | Host-owned plugin validation, permissions, lifecycle and API | Browser engine internals or plugin-owned trust decisions |

The current code has a single Activity and direct WebView integration. Extract boundaries incrementally when a second implementation or test seam requires it; avoid a large speculative rewrite.

## 4. Navigation and URL rules

- User input is resolved by one address resolver.
- Only HTTP and HTTPS are navigated directly.
- Search text is encoded as a search query; unsupported schemes are never passed to WebView as executable navigation.
- Reject credential-bearing URLs and invalid ports.
- Redirects remain within WebView's normal HTTP(S) navigation path; external/custom schemes require a later explicit host-owned handoff design.
- Never bypass TLS or certificate errors. No permissive certificate override is allowed.
- Browser-owned controls and dialogs remain outside website-rendered content.
- Do not expose a JavaScript-to-native bridge to arbitrary pages.

## 5. WebView configuration baseline

Current source configures JavaScript and DOM storage for ordinary site compatibility; disables file/content access and file-URL cross-access; blocks mixed content; enables Safe Browsing; disables third-party cookies; and disallows automatic JavaScript windows and multiple windows.

These are configuration facts, not proof of complete browser security or process isolation. Changes require focused regression tests. Do not log page contents, cookies, credentials, full browsing history or sensitive URLs.

## 6. Lifecycle and failure handling

- Create the engine on the Activity/UI thread.
- Save browser session state during Activity state saving; restore only when WebView reports a restorable state.
- Stop loading and detach clients before destroying the WebView.
- Keep engine callbacks guarded against a destroyed Activity.
- A renderer crash, provider absence, low-memory event and process recreation need explicit tests before claiming resilient recovery.
- Do not promise tab isolation while all tabs share one WebView/profile process model.
- Back navigation should first consume WebView history; otherwise delegate to Android navigation.

## 7. Current implementation gap

Present: one WebView, address/search, Go, back/forward/reload/home, loading progress, local homepage preference, HTTP(S) resolver, basic WebView hardening, save/restore attempt, bookmark save/list/open/delete controls, and history recording/list/clear controls.

Not yet present or not yet verified: tab model/UI, download coordinator, site permission UI, broader clear-data controls, update discovery/validation/handoff, renderer-crash recovery, accessibility review, bookmark/history instrumentation execution and physical-device evidence. History and bookmark features have source and test coverage but remain unverified at runtime.

## 8. Acceptance gates

- [ ] API 35 emulator smoke test completes and its logs/artifacts are inspected.
- [ ] Minimum supported API level is tested or explicitly scoped.
- [ ] Engine provider identity/version and local render result are captured.
- [ ] Navigation and address resolver regression tests pass.
- [ ] No TLS-error bypass, broad JS bridge or silent external-scheme launch exists.
- [ ] Activity recreation and WebView destruction paths are exercised.
- [ ] Data schemas and deletion/retention rules are accepted in the companion data foundation.
- [ ] Device installation/operation is separately verified before claiming real-device success.

## 9. Decision log

| ID | Decision | Rationale | Revisit trigger |
|---|---|---|---|
| ENG-001 | Retain Android System WebView for the first browser foundation | Existing implementation, Android-managed provider updates, lower integration burden | Evidence of unmet requirement or unacceptable provider/device behaviour |
| ENG-002 | Keep native browser chrome and trusted UI outside web content | Clear separation of user controls from untrusted pages | No change without explicit architecture review |
| ENG-003 | Extract interfaces incrementally, not via a speculative rewrite | Preserve working implementation and keep changes testable | A concrete feature/test seam requires extraction |
| ENG-004 | Do not claim WebView is a SYNTAX sandbox | Provider/process boundaries are platform-controlled | Only revise with specific, tested isolation evidence |

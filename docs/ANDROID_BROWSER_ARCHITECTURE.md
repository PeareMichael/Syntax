# SYNTAX Browser Architecture Decision — 25 December 2026

**Decision:** Retain Android System WebView for the first Goal 0 usable browser release.

**Evidence and rationale:** The current native application already embeds Android System WebView and exercises its settings/lifecycle through Android instrumentation. AndroidX WebKit 1.18.0 was measured at 295,710 bytes, while GeckoView 162.0.20261218144139 has a 251,108,842-byte aggregate AAR and a 94,011,155-byte arm64 AAR. GeckoView and the JavaScriptEngine alternative also require a dependency override and resolved-graph scan because the probed dependency metadata included Guava versions affected by CVE-2026-102554; the fixed version identified in the evaluation was 33.7.2-android. For the first personal-use browser, WebView minimizes bundled engine size and maintenance surface while relying on Android System WebView provider updates.

**Trade-offs and safeguards:** SYNTAX does not control WebView provider update timing, cannot promise a SYNTAX-managed renderer sandbox, and currently shares a WebView profile/cookie store across tabs. Keep third-party cookies disabled, mixed content blocked, file/content access disabled, Safe Browsing enabled, and native JavaScript bridges absent. Record provider package/version on successful emulator/device probes. GeckoView may be reconsidered only if tested WebView behaviour fails an agreed capability, security, privacy, compatibility or reliability requirement; any migration requires a new dependency/security/size evaluation.

**Scope:** This is a reasoned Goal 0 first-release engine choice, not proof of emulator or physical-device acceptance. Minimum Android API support remains provisional pending minimum-API and physical-device testing.

---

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

- Create each tab's WebView on the Activity/UI thread.
- Persist up to 8 validated tab URLs and the selected index; restore tabs lazily. This does not restore each WebView's complete back/forward stack or renderer state.
- Stop loading, detach clients and destroy every WebView before Activity teardown.
- Keep progress UI tied to the active tab; background tabs must not overwrite active navigation state.
- WebView renderer termination now replaces the affected tab's WebView and reloads its last URL; provider absence, low-memory behaviour and process recreation still need explicit tests before claiming resilient recovery.
- Tabs currently share the Android WebView profile/cookie store; do not promise per-tab isolation.
- Back navigation should first consume active WebView history; otherwise delegate to Android navigation.

## 7. Current implementation gap

Present in source: native address/search and navigation, homepage preference, HTTP(S) resolver, WebView configuration, bookmark save/list/open/edit/delete, history recording/list/clear, multi-WebView tabs with lazy URL-session restoration (up to 8), DownloadManager integration with status/cancel/open, remembered per-origin camera/microphone/location consent plus Android runtime permissions, site-permission management/revocation, confirmed clear-browsing-data controls, renderer-process recovery, GitHub release discovery, signed RSA manifest verification, bounded APK download, SHA-256/package/version/signing-certificate checks and Android installer handoff.

Release trust is intentionally incomplete: the pinned publisher public key is empty, so the verifier fails closed until the official key is configured and a signed release asset is published. Tab restore saves URLs/selected index, not each tab's complete navigation stack. Android app-level permission grants remain managed in system settings.

Still outstanding: configure the release trust anchor, run unit/instrumentation tests, inspect the app visually and functionally, test renderer recovery and Activity recreation, complete accessibility/minimum-API review, and obtain physical-device evidence. All new features remain unverified at runtime.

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
| ENG-005 | Require a pinned RSA publisher key and signed manifest before APK update handoff | GitHub HTTPS and a matching digest alone do not establish publisher authenticity | Key rotation or a separately approved trust-anchor design |

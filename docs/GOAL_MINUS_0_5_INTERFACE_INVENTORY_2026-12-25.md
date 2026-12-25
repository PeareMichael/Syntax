# SYNTAX Goal -0.5 — Interface Inventory and Boundary Proposal

**Assessment date:** 25 December 2026  
**Source code baseline:** `bb657c1219cb5320c99e0e2fd8f8c3d1303d7971`  
**Documentation review head:** `5054bbc5a673a4781f476feafe392c17cb1b2117`  
**Status:** Source-level interface inventory complete; proposed interfaces are not implemented or owner-accepted.

## 1. Summary

The Android application has two reusable pure-Java policy entry points, but no browser-engine abstraction. `MainActivity` directly constructs and configures Android System WebView and owns UI, navigation, browser state, errors and renderer recovery. The plugin contract has a substantial draft schema/protocol surface but no production Android host, broker or runtime.

This inventory separates existing code from proposed future interfaces. It does not authorise Goal 0 or plugin implementation.

## 2. Build and dependency boundary

| Area | Observed configuration |
|---|---|
| Application module | `:app` |
| Android Gradle Plugin | 9.5.0 |
| Gradle Wrapper | 9.6.0 |
| Java | 17 |
| compileSdk / targetSdk / minSdk | 36 / 35 / 26 (minSdk is provisional, not a support commitment) |
| App runtime libraries | No explicit external runtime dependencies declared in `app/build.gradle`; Android platform APIs only |
| Unit tests | JUnit 4.13.2 |
| Instrumentation tests | AndroidX test runner 1.6.2 and AndroidX JUnit extension 1.2.1 |
| Repositories | Google Maven and Maven Central; Gradle Plugin Portal for plugin resolution |

No dependency-injection framework, persistence library, HTTP client, browser-engine library or JavaScript plugin runtime is declared in the app module. Do not add libraries until a concrete work package justifies them.

## 3. Existing Android interfaces

### 3.1 Address resolution

**Class:** `BrowserAddressResolver`

| Member | Current signature | Responsibility |
|---|---|---|
| Home URL | `public static final String HOME_URL` | DuckDuckGo URL used by the current prototype |
| Resolve input | `public static String resolve(String input)` | Converts user input into an HTTPS URL or encoded search URL |

Private helpers handle whitespace, bare host/port parsing, IDN normalization, empty ports and search URL encoding. This class is pure Java and suitable for JVM tests. It must not become responsible for rendering, persistence or network access.

### 3.2 Navigation policy

**Class:** `BrowserNavigationPolicy`

| Member | Current signature | Responsibility |
|---|---|---|
| Allow decision | `public static boolean isAllowed(String url)` | Allows valid HTTPS URLs with a host, no user-info and a valid/no explicit port |

This is a pure-Java policy gate. It is not a complete download, redirect, external-intent or subresource policy. Future expansion must be requirement-led and separately tested.

### 3.3 Activity / WebView ownership

**Class:** `MainActivity extends Activity`

Current lifecycle entry points:
- `onCreate(Bundle)`: constructs browser chrome, creates WebView, configures settings/clients, wires controls and restores session state.
- `onSaveInstanceState(Bundle)`: saves WebView back/forward state.
- `onDestroy()`: stops loading, detaches clients and destroys WebView.
- `onBackPressed()`: navigates back or delegates to Activity.

Current internal operations:
- `configureBrowser()`: applies WebSettings, cookie policy and WebView/WebChrome clients.
- `loadAddress()`: resolves address input, loads URL and hides keyboard.
- `updateNavigation()`: updates Back/Forward availability.
- `restoreBrowserState(Bundle)`: restores WebView session state.
- `syncBrowserChrome()`: synchronises address and navigation UI.
- `recoverFromRendererExit(WebView)`: removes/destroys failed renderer and recreates Activity.

Current WebView callback surface:
- `WebViewClient.shouldOverrideUrlLoading`
- `onPageStarted`, `onPageFinished`
- `onReceivedError`, `onReceivedSslError`
- `onRenderProcessGone`
- `WebChromeClient.onProgressChanged`

These callbacks currently close over the Activity and its views. No interface isolates them from Android framework types.

## 4. Proposed browser-engine port (not implemented)

A minimum replaceable boundary should expose browser operations and state/events without leaking WebView types into the controller.

Proposed conceptual method surface:

| Operation | Proposed shape | Notes |
|---|---|---|
| Navigate | `loadUrl(String url)` | Accepts a URL already resolved/approved by controller policy |
| Back / forward | `canGoBack()`, `goBack()`, `canGoForward()`, `goForward()` | State reported after history changes |
| Reload / stop | `reload()`, `stopLoading()` | Stop should be idempotent |
| Current page | `getCurrentUrl()` | Nullable until a page is committed |
| Session | `saveState(...)`, `restoreState(...)` | Final representation should be an engine-neutral snapshot, not durable WebView internals |
| Events | `setListener(BrowserEngine.Listener)` | Listener receives main-frame start/finish, progress, title, navigation error, SSL failure and renderer failure |
| Lifecycle | `destroy()` | Releases resources and detaches callbacks |

The port must not expose arbitrary JavaScript execution, unrestricted WebSettings, raw WebView, CookieManager, native object bridges or browser-private data. The WebView adapter owns framework-specific calls; the controller owns user-facing state and responses.

### Proposed event semantics

- Events are delivered on the Android main thread or explicitly marshalled by the adapter.
- A navigation identifier prevents stale progress/errors overwriting a newer page state.
- Main-frame errors are distinguished from subresource failures.
- SSL failures are terminal and fail closed.
- Renderer loss is a lifecycle event; the controller replaces the failed engine and restores only a validated engine-neutral snapshot.
- Listener detachment precedes engine destruction.

These semantics require an ADR and tests before the interface is frozen.

## 5. Proposed host/plugin boundary (draft contract mapping)

The current machine-readable contract declares:
- Contract ID `syntax.plugin-host`, version `0.2.0-draft`.
- Protocol `syntax.plugin/1`.
- Manifest schema version 1.
- Package format `syntax-plugin-zip/1`.
- Host API `1.1.0`.
- Capability catalogue `1.1.0-draft`.
- Runtime ID `syntax-js-sandbox`, status `proposed-unverified`.

Draft plugin-to-host request methods:
- `ui.panel.present`
- `storage.get`, `storage.put`, `storage.delete`
- `health.summary.read`
- `diagnostics.report.present`

Draft host-to-plugin lifecycle events:
- `lifecycle.start`
- `lifecycle.stop`
- `lifecycle.permission_changed`
- `lifecycle.host_state_changed`
- `lifecycle.update_pending`

The protocol schema does not implement session binding, request correlation, deadline enforcement, capability checks or runtime isolation. Those remain host broker responsibilities and are not implemented.

## 6. Ownership and trust boundaries

| Boundary | Owner | Contract |
|---|---|---|
| Website rendering | Android browser engine | Arbitrary website JavaScript; no privileged SYNTAX host/plugin bridge |
| Native browser chrome | D1 Android host | Owns address/navigation UI, settings, permissions, updates and trusted management surfaces |
| Plugin execution | D1 host/runtime adapter | Separate restricted runtime; no implementation or device proof yet |
| Plugin source/package | D2 plugin repository | Consumes immutable D1 SDK/contract; cannot self-grant host permissions |
| Canonical host API | D1 `PeareMichael/Syntax` | Versioned schemas, protocol, capability catalogue, fixtures and SDK |
| Plugin implementation | D2 `PeareMichael/Syntax-plugin-foundation` | Independent source, tests, deterministic package and release metadata |

The EXTENZA diagnostics repository is not D2 and remains separate reference material.

## 7. Interface freeze checklist

- [ ] Browser-engine port method and event semantics accepted.
- [ ] Session snapshot format and restore failure policy defined.
- [ ] Main-frame vs subresource error mapping defined.
- [ ] Browser settings and persistence interface defined.
- [ ] Host protocol request/result semantics accepted.
- [ ] Session binding, correlation, timeout and cancellation behaviour specified.
- [ ] Capability checks and revocation ordering specified.
- [ ] Runtime lifecycle and failure containment proven on target Android device.
- [ ] Contract/SDK snapshot accepted and pinned by D2.

## 8. Verification status and limitations

- Android app source and build configuration were read from the Goal -0.5 branch; no application source was modified during this inventory.
- Current APK-free JVM workflow run on the latest branch head must be read back before claiming exact-head CI status.
- Contract schema/fixture validation does not prove an implemented plugin host or sandbox.
- No emulator or physical-device acceptance is claimed.
- Branch protection is disabled on the Goal -0.5 branch and repository rulesets were empty at the audit; no administrative setting was changed.

**Disposition:** retain the pure-Java policy classes. Add the proposed engine port only as a scoped Goal 0 work package after its ADR and method/event contracts are accepted. Keep the plugin protocol draft until owner acceptance and runtime/device evidence gates are satisfied.


---

## 9. Goal -0.5 closure review — 25 December 2026

**Latest documentation review head before this update:** `3861cd790c1ee0c6ae735bde2030e034d87a1261`.

### 9.1 Proposed browser-engine port contract

The following is the recommended minimum method/event contract for the later Goal 0 implementation. It is a design baseline, not an implemented or owner-accepted Java API.

| Surface | Proposed operation | Contract |
|---|---|---|
| Navigation | `loadUrl(String url)` | Controller supplies a resolved URL; adapter does not resolve search input. |
| History | `canGoBack()`, `goBack()`, `canGoForward()`, `goForward()` | Availability is reported from engine state; controller does not inspect WebView internals. |
| Loading | `reload()`, `stopLoading()` | Stop is idempotent; new navigation supersedes stale progress/error events. |
| State | `getCurrentUrl()`, `getTitle()`, `getProgress()` | Nullable/unknown state is explicit; progress is bounded 0–100. |
| Session | `saveSession()`, `restoreSession(BrowserSessionSnapshot)` | Snapshot is engine-neutral and versioned; never persist a raw WebView object or framework parcel as the cross-engine contract. |
| Events | `setListener(Listener)`, `clearListener()` | Callbacks are marshalled to the main thread and tagged with a monotonically increasing navigation ID. |
| Lifecycle | `destroy()` | Idempotent; detaches callbacks before releasing renderer resources. |

Required listener events: main-frame navigation started/committed/finished, progress, title changed, navigation error (with main-frame/subresource distinction), terminal SSL failure, and renderer loss. SSL failure is fail-closed. A renderer-loss event invalidates the failed engine instance; restoration uses only a validated snapshot and has a bounded retry policy. The Activity/controller must not receive raw WebView, WebSettings, CookieManager or unrestricted JavaScript execution methods.

### 9.2 Proposed browser state and settings boundaries

- A browser controller owns address resolution, navigation policy, loading/error presentation and control enabled state.
- A settings repository owns typed, versioned preferences and migration; UI components do not write persistence directly.
- A session repository owns a bounded, versioned engine-neutral session snapshot. Session restore is best-effort and must fall back to a clean home page without crashing if data is corrupt or incompatible.
- The initial persistence technology is intentionally not frozen in Goal -0.5. Choose the smallest Android-supported mechanism when Goal 0 implementation begins; do not add a persistence dependency without a concrete need.
- Browser history/bookmarks/downloads remain distinct repositories and are not implied by the basic settings/session boundary.

### 9.3 Proposed host protocol boundary

- Transport is host-mediated and bound out-of-band to one active plugin session; website JavaScript never receives the channel.
- Requests use a closed method allowlist and schema-validated bounded JSON envelopes. The host binds plugin identity, publisher identity, session identity and grants; plugin-supplied fields cannot establish them.
- Each request ID is unique while outstanding; responses must match the same session and pending method. Duplicate, late, unsolicited, mismatched and cross-session responses are rejected.
- The broker re-checks enabled state and the current capability grant on every privileged call. Revocation invalidates authority before subsequent operations.
- Request deadlines, cancellation, message-size ceilings, output limits and outstanding-request ceilings must be centrally enforced by the host. Existing draft numeric limits remain proposals until target-device evidence confirms enforceability.
- D2 consumes only a pinned SDK/contract snapshot; it never defines host authority or changes canonical semantics independently.

### 9.4 Interface freeze disposition

The method-level design above closes the *inventory and proposal* work, but not owner acceptance or runtime proof. The browser-engine interface belongs to Goal 0 implementation; freezing it now would over-constrain a prototype before its adapter is written. The plugin protocol and package profile remain `0.2.0-draft`; the exact schema/fixture snapshot can be pinned for review, but it must not be called an accepted production contract.

**Remaining owner gate:** explicit acceptance or requested changes to the exact `syntax.plugin-host 0.2.0-draft` snapshot before Device 2 implementation is bootstrapped. No acceptance is inferred from the request to finish Goal -0.5.

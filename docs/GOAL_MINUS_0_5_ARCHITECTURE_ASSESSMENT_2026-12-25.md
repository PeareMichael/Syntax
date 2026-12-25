# SYNTAX Goal -0.5 — Architecture Assessment and Component Map

**Assessment date:** 25 December 2026  
**Working branch:** `goal-minus-0.5/engineering-readiness`  
**Assessed source baseline:** Goal -1 accepted source at `bb657c1219cb5320c99e0e2fd8f8c3d1303d7971`  
**Current Goal -0.5 exact-head verification commit:** `71caae13de4489ffb0166f04e6b484b15c88cf0c`

## 1. Executive assessment

SYNTAX has a working Android browser scaffold and a substantial browser/plugin contract design history, but it is not yet a layered browser platform. The current app is intentionally small: one Activity builds the native browser chrome and directly owns an Android System WebView. Address resolution and navigation policy are already isolated as pure-Java components. The Goal 0 implementation should retain this minimal scope while adding only the narrow interfaces needed to make the engine replaceable and to keep update/plugin services host-owned.

The plugin subsystem must remain an independent workstream/repository. Browser page JavaScript, plugin JavaScript and native browser chrome are distinct trust and execution contexts.

## 2. Current implementation facts

| Component | Current fact | Readiness |
|---|---|---|
| Android entry point / UI | `MainActivity` builds address bar, Go, Back, Forward, Reload, Home, progress UI and WebView in one Activity. | Prototype exists; high coupling. |
| Browser engine | Direct `new WebView(this)` construction in `MainActivity`; no `BrowserEngine` interface or adapter exists in the source tree. | Functional prototype; replaceable boundary is design-only. |
| Address resolution | Separate pure-Java `BrowserAddressResolver`. | Isolated and JVM-testable. |
| Navigation policy | Separate pure-Java `BrowserNavigationPolicy`; current top-level navigation is HTTPS-only. | Isolated and JVM-testable. |
| Browser persistence | WebView back/forward state is saved/restored through Activity state. | Session-state prototype only; no durable preferences/settings database. |
| Browser updates | Design documentation describes GitHub release discovery, verified download and Android installer handoff. | Design only; no updater service. |
| Plugin host | Browser-owned draft contract/protocol, schemas, fixtures and validation history exist. | Contract remains draft; no production host/runtime. |
| Plugin execution | No AndroidX JavaScriptSandbox integration in app source. | Not implemented; runtime candidate remains unproven on devices. |
| Plugin repository | Dedicated `PeareMichael/Syntax-plugin-foundation` exists but is empty (no commits, branches, PRs or Actions runs at assessment). | Selected as Device 2 repository; initial baseline must be created in that repository after contract/SDK handoff is frozen. |
| CI | APK-free JVM test workflow and draft contract validation workflow now trigger on Goal -0.5 branch. | Exact current branch run passed both workflows. |

## 3. Proposed component responsibility map

### Device 1 — SYNTAX Android application repository

1. **Native browser UI** — address/search bar, navigation controls, tabs and user-facing browser screens.
2. **Browser controller/state** — coordinates UI events, active tab/session state and lifecycle.
3. **Browser engine port** — narrow `BrowserEngine` interface exposing only required navigation, history, progress, page events and lifecycle operations.
4. **WebView adapter (Goal 0)** — wraps Android System WebView behind that port. Do not add GeckoView or a second engine in Goal 0.
5. **Address and navigation policy** — retain pure-Java resolver/policy and extend only with tests when requirements arise.
6. **Settings/persistence service** — future host-owned durable preferences; not present yet.
7. **Browser update service** — future GitHub discovery, verified private download and Android installer handoff; browser APK updates must always retain Android's user confirmation.
8. **Plugin host/broker** — future native authority for manifest admission, capability checks, permission decisions, plugin lifecycle and storage quotas.
9. **Plugin runtime adapter** — separate from website rendering; AndroidX JavaScriptEngine stable 1.1.1 is a proof candidate only. Unsupported providers disable plugins, not browsing.
10. **Contract/SDK and compatibility tests** — owned/versioned by Device 1 and consumed immutably by Device 2.

### Device 2 — independent plugin subsystem repository

1. **Plugin authoring/source** — plugin-specific JavaScript and UI assets.
2. **Manifest/package builder** — deterministic package inventory, validation and metadata.
3. **Contract SDK/fixtures consumer** — pins an immutable SYNTAX host contract/SDK version.
4. **Plugin tests** — unit tests, package validation and host-compatibility fixtures.
5. **Release metadata/artifact** — plugin package identity, version, digest and publisher statement; no private keys in repository or CI.
6. **Integration handoff** — records exact plugin commit, contract version, artifact digest and validation run.

## 4. Trust boundaries and data flow

- **Website context:** arbitrary site JavaScript runs only inside the browser engine. It receives no native browser, updater, plugin manager, storage or capability-broker authority.
- **Native host context:** owns browser chrome, persistent settings, permission prompts, update/install UX and plugin admission.
- **Plugin context:** runs only in the separate restricted plugin runtime when provider support and required features are positively detected. It communicates through a narrow, versioned message/capability broker.
- **Device 2 build context:** builds and tests plugin packages but cannot grant itself capabilities or publisher trust. It consumes a pinned host contract; it does not define native host authority.
- **GitHub:** source/metadata/artifact transport only. A release page or checksum string is not publisher authentication.

## 5. Architecture decisions and current dispositions

| ID | Decision | Disposition |
|---|---|---|
| ADR-0.5-01 | Goal 0 browser engine | Use Android System WebView initially; no dual-engine production complexity. |
| ADR-0.5-02 | Engine boundary | Add a narrow replaceable interface/adapter before or with Goal 0 implementation. Current source does not yet contain it. |
| ADR-0.5-03 | Final full-browser engine | Remains open; compare WebView and GeckoView using the common evidence protocol at the later full-browser gate. |
| ADR-0.5-04 | Android minimum | Do not freeze minSdk yet. Current 26 is prototype configuration, not a support promise. |
| ADR-0.5-05 | Plugin runtime | AndroidX JavaScriptEngine stable 1.1.1 is a proof candidate only; one session at a time; fail closed if unsupported. No production runtime choice until device proof. |
| ADR-0.5-06 | Plugin API ownership | Device 1 owns canonical host contract and SDK; Device 2 consumes immutable versioned snapshots. Existing 0.1.0/0.2.0 contract lines remain drafts until explicit acceptance and compatibility evidence. |
| ADR-0.5-07 | Plugin repository | Select `PeareMichael/Syntax-plugin-foundation` as Device 2's clean, dedicated repository. Keep `PeareMichael/-Adim-diagnostics-plugin` as an EXTENZA reference only; do not transplant its implementation or identity. |
| ADR-0.5-08 | Website/plugin isolation | Website JavaScript, plugin JavaScript and native host remain separate contexts; no broad page bridge. |

## 6. Decisions still required before implementation

- Exact accepted host contract version and immutable SDK/fixture artifact.
- BrowserEngine interface method surface and lifecycle/error semantics.
- Settings schema and persistence migration policy.
- Exact plugin runtime provider support and termination/resource behaviour on the target device.
- Browser update manifest/signature format and installer continuity proof.
- Android support floor and full-browser engine selection after comparative device evidence.
- Plugin package authoring/build toolchain and deterministic output requirements.

## 7. Architecture exit criteria

- [x] Current source facts separated from proposals.
- [x] Device 1 / Device 2 responsibility boundaries described.
- [x] Website, plugin and native host contexts separated.
- [x] Goal 0 engine direction and later full-browser decision distinguished.
- [ ] Contract/SDK immutable baseline accepted.
- [ ] Interface inventory and method-level contracts complete.
- [ ] Runtime and browser engine compatibility evidence available.
- [ ] Architecture decisions approved and linked to roadmap work packages.

## 8. Scope and verification limits

This is a documentation-level architecture assessment. It does not claim the proposed interfaces or services are implemented. No Android application source, plugin source, signing material, APK, release or deployment was changed or produced by this assessment.

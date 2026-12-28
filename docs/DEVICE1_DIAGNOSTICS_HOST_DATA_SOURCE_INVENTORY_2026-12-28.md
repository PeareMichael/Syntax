# Device 1 — Diagnostics host data-source inventory

**Date:** 28 December 2026  
**Workstream:** SY-DIAG-01 / SY-DIAG-02 readiness  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `device-1/personal-pms-browser-updater-followup-2026-12-27`  
**Source checkpoint:** `7b2cc99e268f0d366c8e29440b080fd5a4a17475`  
**Status:** Read-only source inventory; no production Diagnostics contract migration or runtime wiring.

## 1. Purpose

Map the current host-owned sources to the fields proposed by Device 2's Diagnostics Report v1 contract. Identify which values are directly available, which are only partial signals, and which require new host-owned state or interfaces. This prevents fabricated report values and prevents the existing health-summary method from being misrepresented as a full Diagnostics implementation.

The Device 2 report schema and API remain draft proposals. This inventory does not accept Host API 1.1.0, add a capability, or change the production host API 1.0.0.

## 2. Exact review pins

- Device 1 source: `PeareMichael/Syntax@61c9060d1fffe4cdcbd4e91f21675538f39e12d1`.
- Device 1 contract reconciliation PR #20 remains draft/open/unmerged at `7edd3331473f76f55c4aa02b848b81b4951a19e8`.
- Device 2 Diagnostics PR #4 live head: `PeareMichael/Syntax-plugin-foundation@cf9437b684a9d94c37b2d6bbd01e3e731b798082`.
- Device 2 latest source/test checkpoint: `994895516b41ad41f515d50e8a98f5ae5cc39bbb`, workflow run [#338 / 52197590509](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52197590509), 166 passed, 0 failed, 0 skipped. The PR head is one documentation-only commit ahead of that source/test checkpoint; no exact-head run was returned for the PR head.
- Device 2 Diagnostics contract remains `syntax.plugin-host 0.2.0-draft` / Host API `1.1.0`, ownerAccepted=false and productionPinned=false. Its report schema blob is `88673b2d2ea34ca598b5c73837d7874bb7d58350`.

## 3. Current source-to-report mapping

| Proposed report area | Current authoritative source | What can safely be stated now | Missing / limitation |
|---|---|---|---|
| App identity/version | Android PackageManager in `PluginHostHealthSummaryProvider` | Installed package identity and version can be read locally. | A stable report snapshot and provenance wrapper do not exist. Do not infer build provenance from display version alone. |
| Browser engine | `WebView.getCurrentWebViewPackage()` in `PluginHostHealthSummaryProvider.browserStatus()` | Current provider checks whether a WebView package is available on API 26+. | It reports only a coarse status; it does not currently expose engine version or a detailed renderer-health state. |
| Android compatibility | `Build.VERSION.SDK_INT` and host build metadata | Android API level is locally available. | No Diagnostics compatibility evaluator maps it to supported/limited/unsupported; do not invent a compatibility verdict. |
| Update system | `BrowserUpdateChecker`, `BrowserUpdateManifest`, updater public-key resource | The updater verifies signed release metadata and checks version monotonicity when an update check is explicitly run. | Current health summary only checks local pinned-key configuration and installed version. It does not persist last-check time/result or a report-safe verification state. Report generation must not trigger a network check. |
| Plugin inventory | `PluginRepository.list()`, `LocalPluginRepository`, `PluginRecord` | Bounded installed metadata includes plugin ID, display name, version, compatibility string, declared capabilities and coarse metadata state. | Record states are only AVAILABLE, INSTALL_PENDING, INSTALL_FAILED, INSTALLED_DISABLED and ENABLED. They do not establish active runtime state, publisher trust category or last lifecycle outcome. |
| Runtime support | `AndroidXPluginRuntime.isRuntimeSupported()` and `isRuntimeActive()` | A coarse local runtime-supported/active signal exists. | One global active-runtime signal is not per-plugin health and cannot populate all proposed runtime states. |
| Permission decisions | `PluginPermissionStore.list(pluginId)`, `LocalPluginPermissionStore`, `PluginPermissionManager` | A capability decision stores plugin ID, capability ID, granted boolean and decision timestamp. Absent records fail closed. | A denied decision is stored as false; revoke removes the decision. Therefore revoked and not-requested are indistinguishable from current state alone. A report must not claim separate revoked counts without a host-owned audit/event source. |
| Publisher trust | `PluginCapabilityEnforcer.InstalledPackageVerifier` | Each host operation can re-check package and current publisher trust and fail closed. | The verifier interface returns only a boolean. No report-safe trust category/reason is exposed by this seam. Never serialize publisher statements, key IDs or key material. |
| Recent errors | No bounded host-owned recent-error repository found in the reviewed source. | Nothing beyond fixed error codes returned at an individual broker boundary. | No durable/aggregated source, severity registry, count reconciliation or retention policy exists. Raw exceptions/logs must not be used as a substitute. |
| Report persistence | No Diagnostics report repository found. | None. | Opaque report IDs, host-controlled report storage, expiry/retention, deletion and snapshot integrity need a separately reviewed host design. |
| Native report UI | Existing panel presenter is for short host panels only. | The existing native panel path is not a report viewer. | Overview/detail rendering, Copy, Android document-picker Export, accessibility and report deletion are absent. |
| Report provenance | Host-owned package/build metadata and timestamps are available in principle. | A report can record generation time from the host clock. | No report provenance envelope binds source snapshot versions, schema version, redaction version and report digest. |

## 4. Privacy and snapshot rules for future implementation

1. Build one immutable host snapshot from authoritative host services. Do not let the plugin provide report values or select data sources.
2. Do not call `BrowserUpdateChecker.checkForUpdate()` from report generation; it performs network I/O. Consume only a previously recorded, verified updater result when a suitable host-owned persisted state exists.
3. Never read browsing history, URLs, page text, tab titles, cookies, download names, file paths, content URIs, clipboard, account data, precise location, contacts, raw logs, raw exceptions, stack traces or signing material.
4. Treat plugin display names and all plugin-controlled strings as untrusted input; validate and redact before display or export.
5. Derive counts from the same immutable inventory/permission snapshot used for detail records. Reject inconsistent totals.
6. Unknown or unavailable values must remain explicit unknown/unavailable values. Do not infer trust, runtime activity, update verification or revocation state.
7. The plugin-facing broker response must contain only an opaque report ID and fixed acknowledgement. Report contents remain host-only.
8. Publisher integration is not part of report generation and remains disabled/non-operational until separately reviewed and accepted.

## 5. Contract-independent host work completed in this checkpoint

- Added a regression proving `diagnostics.report.present` remains an unknown method under the current host allowlist, with a fixed non-sensitive error and empty result.
- Added a regression proving the broker constructor refuses to register a Diagnostics handler before the host contract is accepted.
- These tests do not enable Diagnostics or alter the production protocol. Exact-head CI evidence is recorded separately when both workflows finish.


### 5.1 Lifecycle and permission race hardening — source checkpoint `e62dfbb8527635ba26fa3ed67528acac33d3c59c`

Ported the previously reviewed Device 1 permission/lifecycle gate into the active runtime branch and adapted it to the current runtime controller:

- Added one shared process-wide `PluginPermissionGate` so enablement, explicit decisions, revocation and record removal serialize around the same permission/metadata transition.
- Enablement now succeeds only when every declared capability has a current explicit grant. A plugin declaring no capabilities remains enableable without a grant.
- Explicit denial and revocation disable an enabled plugin before changing the durable permission decision.
- Record removal disables an enabled plugin before clearing its grants; if later record removal fails, the plugin remains disabled rather than enabled with missing grants.
- Runtime enablement now also enters the existing lifecycle start fence while the permission snapshot and metadata transition are performed. Existing disable/revoke/remove transitions continue to fence starts and stop runtime sessions.
- Added focused JVM coverage for missing/denied/partial grants, revocation, explicit denial, failed removal, concurrent enable/revoke ordering, no-capability plugins, and start-fence ordering.

This is host-side metadata/lifecycle hardening only. It does not add Diagnostics to the broker, migrate the contract, install or execute a plugin, or establish Android-device behaviour. The exact-head CI run for this checkpoint is pending.


### 5.2 Validation and test-fixture corrections

- Exact-head contract validation on the preceding checkpoint succeeded: [run 52201209173](https://github.com/PeareMichael/Syntax/actions/runs/52201209173).
- Android/JVM run [52201209167](https://github.com/PeareMichael/Syntax/actions/runs/52201209167) executed 336 tests and exposed two test-expectation issues, not production compilation errors:
  - The pre-existing repository lifecycle test granted only one of two declared capabilities; it now grants both before asserting enablement.
  - One runtime-controller event assertion did not include the newly required metadata-disable event before revocation; its expected order is now aligned with the fail-closed implementation.
- Both corrections are committed at `7b2cc99e268f0d366c8e29440b080fd5a4a17475`. Exact-head validation of the corrected tree is pending; no passing claim is made for that corrected commit yet.


### 5.3 Corrected exact-head verification

- Corrected source/documentation checkpoint: `035c48298eb240b901e391bc4623d7354f7b583f`.
- Android/JVM workflow [52201404642](https://github.com/PeareMichael/Syntax/actions/runs/52201404642): **336 passed, 0 failed, 0 errors, 0 skipped**. The workflow also successfully compiled Android instrumentation test sources.
- Plugin contract validation [52201404718](https://github.com/PeareMichael/Syntax/actions/runs/52201404718): **success**.
- These workflows run JVM tests and compile instrumentation test sources only. They do not assemble an APK, run an emulator, install on a phone, or establish physical-device acceptance.


### 6.1 Owner decision options — Option A approved by owner

**A — Retain current production contract.** Keep host contract `0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft` and the existing package acceptance profile. Diagnostics remains unsupported and contract-dependent work stays deferred.

**B — Accept Device 2's candidate as-is.** Adopt contract `0.2.0-draft`, Host API `1.1.0`, catalogue `1.1.0-draft`, Diagnostics capability/method and its proposed package profile. This accepts the change from 200 to 61 maximum payload files, 50 MiB to 25 MiB expanded payload, forbids ZIP directory entries and forbids data descriptors. Existing packages outside those limits would be rejected.

**C — Request a reconciled candidate.** Keep Diagnostics as an additive Host API 1.1.0 feature but separately version or preserve the existing package-acceptance profile, with explicit migration/compatibility rules. Device 2 would need to update its descriptor, validators, fixtures and cross-repository conformance pin to that reconciled profile. This is the compatibility-preserving route but requires additional Device 2 work.

The owner explicitly approved **Option A on 28 December 2026**. This is the authoritative decision for Device 1: retain `syntax.plugin-host 0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft`, and the existing package-acceptance profile. Do not import Device 2's API 1.1.0 Diagnostics method/capability or its stricter package limits. Diagnostics-specific production functionality remains deferred. Contract-independent host hardening may continue. No cross-device contract migration is authorized by this decision.

## 6. Required implementation order under the approved contract

The host remains on `syntax.plugin-host 0.1.0-draft` / Host API `1.0.0` by explicit owner decision (Option A, 28 December 2026). Device 2's `0.2.0-draft` / API `1.1.0` Diagnostics proposal and stricter package limits are not accepted for production. PR #20 remains a proposal; no production migration is authorized.

After explicit contract acceptance and a matching immutable descriptor/schema/catalogue/fixture pin, Device 1 can proceed in this order:

1. Add a host-owned Diagnostics capability and one-shot foreground-launch invocation authority.
2. Add report-source interfaces and immutable snapshots for only the data sources that actually exist.
3. Add missing report-safe state deliberately: updater result snapshots, permission audit semantics, trust categories, bounded error aggregates and lifecycle outcome records.
4. Implement schema and semantic/privacy validation in the host before persistence.
5. Add an opaque-ID report repository with retention/deletion semantics.
6. Add native overview/detail UI, explicit Copy and system document-picker Export.
7. Add negative tests for privacy leakage, inconsistent counts, stale sessions, revocation, storage failure and malformed requests.
8. Proceed to matched Gate B only with the exact trusted package and real host/device evidence.

**Current disposition:** contract-independent hardening and source inventory may proceed. Diagnostics production method, capability catalogue migration, package-profile migration, report persistence/UI and publisher interfaces remain unimplemented pending the required contract decision.


## 7. Owner decision record — 28 December 2026

- **Decision:** Option A — retain the existing production contract.
- **Approval:** Explicitly approved by the project owner in the SYNTAX Device 1 development conversation on 28 December 2026.
- **Pinned baseline:** `syntax.plugin-host 0.1.0-draft`; Host API `1.0.0`; capability catalogue `1.0.0-draft`; existing package-acceptance profile unchanged.
- **Deferred:** Diagnostics capability/method, report implementation and any contract-dependent integration requiring API 1.1.0.
- **Allowed continuation:** Contract-independent Device 1 host hardening and tests that preserve the pinned production contract.
- **Compatibility rationale:** Avoids changing package acceptance limits or rejecting packages that are valid under the current profile; minimizes blast radius to existing plugins and host behaviour.
- **Boundaries:** No Device 2 reassignment, production contract migration, package-profile migration, PR merge, APK build/signing, release or publication is authorized by this decision.

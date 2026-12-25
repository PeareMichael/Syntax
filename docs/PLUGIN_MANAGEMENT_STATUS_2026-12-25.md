# SYNTAX Plugin Management — Status and Contract Reconciliation

Date: 25 December 2026

**Repository:** `PeareMichael/Syntax`  
**Branch reviewed:** `implementation/android-browser-foundation`  
**Reviewed source head:** `9992ce08b83fcef5e25634d68d5fbcdb9018c65b`  
**Status:** DESIGN / CONTRACT RECONCILIATION — no production plugin manager or runtime is implemented.

## 1. Verified Device 1 baseline

At the reviewed branch head:

- `contracts/host-contract.json` declares `syntax.plugin-host 0.1.0-draft`.
- Host API is `1.0.0`; capability catalogue is `1.0.0-draft`.
- The runtime identifier `syntax-js-sandbox` is explicitly `proposed-unverified`.
- The current capability catalogue contains only `ui.panel.present`, `storage.private` and `health.summary.read`, all default-deny.
- The host contract, package specification, protocol and catalogue are draft reference material. They do not implement package admission, publisher trust, a runtime, a broker, lifecycle enforcement, plugin storage, a manager UI or an install/update route.
- The current host contract says AndroidX JavaScriptSandbox is the intended runtime adapter, but availability and isolation must be proven on supported devices before acceptance.
- `contracts/fixtures/fixture-set.json` remains `0.1.0-draft`; its hostile ZIP binary corpus is marked `not-generated`.
- `docs/contracts/CONTRACT_VALIDATION_PLAN.md` explicitly describes validation design only and says no implementation or validation pipeline is claimed. The current Android JVM workflow runs `testDebugUnitTest` only; it does not validate plugin schemas, fixtures, semantic cross-file rules, or hostile ZIP cases.

## 2. Device 2 pinned-contract mismatch

Device 2's current handoff at `PeareMichael/Syntax-plugin-foundation`, branch `device-2/v0.7-host-integration-prep`, head `eb040e4243d6d865da2e54e684a137a2df48775b`, pins Device 1 commit:

`293baa3555d3292b93427fbc203b01d3415c805f`

That immutable snapshot declares:

- host contract `0.2.0-draft`;
- host API `1.1.0`;
- capability catalogue `1.1.0-draft`;
- fixture set `0.2.0-draft`;
- additional default-deny capability `diagnostics.report.present` v1; and
- `DIAGNOSTICS_REPORT_SPECIFICATION.md`, defining a host-generated, privacy-filtered native report whose contents are never returned to plugin code.

The currently reviewed implementation branch remains on the earlier `0.1.0-draft` descriptor and does not contain that diagnostics-report extension. Therefore the Device 2 0.2.0 pin is not interchangeable with the current implementation-branch contract. Matching protocol major version alone does not establish compatibility.

**Required reconciliation:** preserve Device 2's immutable pin and V0.6 baseline. Device 1 must review the additive 0.2.0 diagnostics-report extension, reconcile its descriptor, capability catalogue, schemas, fixtures and protocol semantics on an explicitly reviewed branch, then publish a new immutable contract pin. Do not silently copy or edit Device 2's schemas/fixtures, rewrite its pin, or claim host compatibility before this is complete.

## 3. Plugin management implementation gaps

The following production components remain unimplemented/unverified in the reviewed Device 1 source:

1. Defensive ZIP admission and bounded extraction, including hostile archive handling.
2. Publisher identity trust store, enrolment, rotation, revocation and recovery.
3. Manifest, payload inventory and detached signature verification wired into a real install transaction.
4. Android isolated JavaScript runtime with device-proven isolation, termination and resource controls.
5. Session-bound host broker with per-operation capability checks, deadlines, cancellation and response correlation.
6. Host-owned plugin lifecycle, enable/disable, update, rollback, uninstall and data-clear semantics.
7. Host-rendered plugin manager and consent UI.
8. Host-generated Universal Diagnostics report and its privacy-safe copy/export controls.
9. A real test-install/removal path and host-backed integration evidence for Device 2.
10. An independent Draft 2020-12 schema/fixture validation job, semantic cross-file contract checks, and generated hostile-archive corpus tests.

The Device 2 SDK fake-transport tests and package-inspection checks are useful independent evidence, but they do not prove any of these Device 1 host behaviours.

## 4. Security and scope rules to preserve

- Website JavaScript receives no plugin API or general-purpose native bridge.
- Plugin code and package contents are untrusted until complete admission succeeds.
- All capabilities are default-deny, host-owned and checked on every broker operation.
- Diagnostics receives no report contents; the host generates and renders its own allowlisted report.
- No arbitrary plugin HTML/native views, filesystem, network, browsing history, cookies, DOM, shell, native code or background execution is added by implication.
- No plugin code executes during package admission.
- Updates stage and validate before activation; failed activation preserves the prior working package/data.
- Do not generate or configure publisher private keys without explicit user approval.
- Do not build/install a plugin package or claim physical-device validation without an approved test route and actual evidence.

## 5. Recommended sequence

1. Keep the current signed browser APK available for the user's separate physical-device check; do not make plugin work dependent on that check while the user is busy.
2. Reconcile the exact 0.2.0 contract extension and Device 2 immutable pin without changing the pinned SDK baseline.
3. Add a separate, credential-free contract-validation workflow for Draft 2020-12 schemas, positive/negative fixtures, catalogue/protocol consistency and semantic checks; generate and test the hostile ZIP corpus without enabling package installation. Complete threat review before runtime work.
4. Specify the smallest viable host architecture and test seams for package admission, publisher trust, isolated runtime, broker and lifecycle.
5. Obtain explicit scope approval before production runtime/dependency implementation if it expands the accepted Goal 0 boundary.
6. Implement package admission and trust before allowing any plugin execution.
7. Implement and test the host manager, consent/revocation, lifecycle, update/rollback and privacy-filtered diagnostics.
8. Provide Device 2 with exact host API/entrypoint/transport details and a trusted test-install/removal route.
9. Run real host-backed tests, then physical-device checks with diagnostic evidence.

## 6. Current decision

This record is a documentation-only status and reconciliation note. It does not accept draft contract 0.2.0, authorise a runtime/dependency change, create publisher keys, authorise package installation, or change the Goal 0 acceptance boundary.

**No production source, dependency, workflow, signing identity, publisher trust configuration, package, or Device 2 immutable contract was changed by this update.**


## 7. Follow-on runtime implementation branch

The follow-on branch `work/diagnostics-host-runtime-v0.1` adds the AndroidX dedicated JavaScript runtime adapter, lifecycle composition root, pending-session capability broker and app-private storage implementation. It deliberately retains the `0.1.0-draft` contract baseline. The implementation status and residual blockers are recorded in `docs/PLUGIN_RUNTIME_BROKER_IMPLEMENTATION_2026-12-25.md` and `docs/PLUGIN_RUNTIME_SECURITY_REVIEW.md` on that branch. It does not implement package signature/trust admission, wire the composition root into MainActivity, or provide Android device proof. No contract acceptance is implied.

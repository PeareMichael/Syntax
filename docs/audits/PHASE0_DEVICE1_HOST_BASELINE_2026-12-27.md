# Phase 0 — Device 1 SYNTAX Android host baseline audit

Date: 2026-12-27
Workstream: Milestone 1 / Phase 0 / Device 1 host audit
Repository: PeareMichael/Syntax
Audit mode: Read-only source and GitHub evidence review
Production source changes: None

## Scope and evidence

This is the Device 1 portion of Phase 0. It is not the complete two-device Phase 0 audit; Device 2 must be audited independently before the shared milestone can pass.

### Live pull request state

| PR | State | Head branch | Exact head | Base branch | Result |
|---|---|---|---|---|---|
| #21 | Open, draft, unmerged | planning/pms-diagnostics-e2e-milestone-2026-12-26 | 0197a98bf027f27fa732472baac000e4cd386c2c | main | Planning history; not implementation acceptance |
| #22 | Open, draft, unmerged | integration/pms-diagnostics-e2e-2026-12-26 | 7de009992ab123d6a4daccb73d8f0699d3ba9b7a | fix/installer-retained-state-lifecycle | PMS metadata foundation |
| #23 | Open, draft, unmerged | device-1/package-inventory-preflight-2026-12-26 | fec1df2bc60f653c30aedbd1cb4a502f59cf50ce | integration/pms-diagnostics-e2e-2026-12-26 | Strict package preflight and publisher verification foundation |

### CI evidence

- PR #22 head `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`:
  - Android browser unit tests run 52023332849: SUCCESS.
  - Plugin contract validation run 52023332793: SUCCESS.
  - PR description reports 93 JVM tests on its documented validation revisions. Confirm exact test count against the current head's run artifact before using that count as current-head evidence.
- PR #23 head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`:
  - Android browser unit tests run 52028013711: SUCCESS.
  - Plugin contract validation run 52028013714: SUCCESS.
  - PR description reports 111 JVM tests, zero failures, zero errors and zero skipped for the Android no-emulator JVM workflow. Instrumentation sources compiled; instrumentation tests were not executed.
- Combined commit-status endpoint returned no individual status entries for either PR head; the workflow-run records above are the available CI evidence.

## Source review findings

### PMS metadata management — PR #22

Reviewed:
- `PluginManagementActivity.java`
- `PluginLifecycle.java`
- `PluginInstallCoordinator.java` (test source only)

Findings:
- The built-in PMS screen manages local plugin metadata records and displays declared capabilities.
- Its own source explicitly states it does not load, execute or install plugin code.
- Enable/disable operations change metadata lifecycle state only; they do not start or stop plugin code.
- Removal in the reviewed lifecycle implementation removes the PMS record and permission records, not package files or application data.
- The install coordinator and adapter reviewed are under `app/src/test/java`; they are test-only simulation, not production installation.
- Therefore PR #22 is a meaningful PMS metadata/UI/repository/permission foundation, but does not prove a production installer or executable plugin runtime.

### Strict package preflight — PR #23

Reviewed:
- `PluginPackagePreflightService.java`
- `PluginStrictZipArchiveInspector.java`
- `docs/PMS_STRICT_ZIP_INSPECTION_STATUS_2026-12-26.md`

Findings:
- The preflight service validates descriptor consistency, archive digest, manifest semantics, publisher statement and strict ZIP payload inventory.
- The service's result explicitly sets `admitted=false`, including when structural checks succeed.
- The ZIP inspector explicitly validates archive structure and payload inventory only; it does not itself establish trust, consent, installation or execution.
- The status document states no production install path calls this service yet.
- Publisher signature/trust checks are not equivalent to user consent, capability grant or installation authority.
- This is a strong security preflight foundation, not a completed admission/install pipeline.

## Contract and integration blockers

- PR #22 documents a mismatch between the Android-side `packageName` expectation in `PluginRecord` / `PluginPackageDescriptor` and the current Device 2 plugin manifest conventions.
- PR #22 documents the existing host production baseline as draft contract 0.1.0 / Host API 1.0.0, while Device 2's 0.2.0-draft / Host API 1.1.0 remains a candidate, not accepted production authority.
- No contract migration or mapping is approved by this audit.
- PR #23 remains stacked on PR #22 and both are unmerged; do not infer that either is in the default production branch.
- No evidence reviewed here proves real host package admission, atomic installation/rollback, isolated runtime, broker-enforced capability dispatch, host-invoked Diagnostics, host-validated report storage, or real plugin removal.

## Phase 0 Device 1 checklist

- [x] Identify relevant live PRs and exact head commits.
- [x] Verify PR state and merge status.
- [x] Verify current-head workflow run results for PR #22 and PR #23.
- [x] Review PMS screen and metadata lifecycle source.
- [x] Confirm install coordinator/adapter reviewed are test-only.
- [x] Review strict ZIP/preflight implementation and explicit non-admission boundary.
- [x] Identify documented host/Device 2 contract mismatch.
- [ ] Complete full repository tree/source/test inventory beyond the reviewed PMS paths.
- [ ] Reconcile all other relevant host branches and outstanding PRs against the master plan.
- [ ] Complete Device 2 audit and shared cross-device gap matrix.

## Current assessment

Device 1 has substantial source/CI foundations for PMS metadata management and strict package preflight. The reviewed evidence does not establish a production installer, trust-to-consent admission transaction, runtime/broker, or Diagnostics execution path. PR #22 and PR #23 remain separate open draft changes and are not merged.

Phase 0 is **IN PROGRESS**, not complete. This record is a partial Device 1 audit, not a milestone acceptance.

## Safety and next action

- No production source was modified by this audit.
- No PR was merged or retargeted.
- No APK was built or signed.
- No trust root, signing key or publisher enrollment was changed.
- No release, deployment or external publication was performed.

Next: finish the Device 1 source/test/branch inventory, then complete the independent Device 2 audit. Only after both are reconciled should Phase 0 be closed and Phase 1 contract pinning begin.


## 27 December live-state refresh — expanded PR and CI reconciliation

This addendum extends the initial audit above. It does not close Phase 0.

### Current PR metadata re-fetched

- PR #22 remains OPEN, DRAFT, UNMERGED; API-reported head branch `integration/pms-diagnostics-e2e-2026-12-26`, head SHA `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`, base `fix/installer-retained-state-lifecycle` at `0d3045c28aa98aa54447e26b4c11f8924f8a515a`.
- PR #22 body separately states a later branch head `2ee6e1688102d424902b9763fdbc8b5c38bdacf2` and source/test commit `f0b04a13d0f60ee91020a707d4b649c075df4075`. This does not match the API-reported PR head SHA. Treat the two refs as separate evidence points; do not silently choose one or claim the body SHA is the current PR head.
- PR #23 remains OPEN, DRAFT, UNMERGED; head branch `device-1/package-inventory-preflight-2026-12-26`, head SHA `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`, based on PR #22's branch at `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`. It remains stacked and is not integrated into the default branch.

### Changed-file inventory

PR #22 changes:
- PMS UI/navigation: `PluginManagementActivity.java`, `MainActivity.java`, Android manifest.
- Host metadata model/storage: `PluginRecord`, `PluginRepository`, `LocalPluginRepository`, `PluginPackageDescriptor`, `PluginPackageValidator`.
- Permission/lifecycle: `PluginPermissionStore`, `LocalPluginPermissionStore`, `PluginPermissionManager`, `PluginLifecycle`.
- Test-only installer simulation: `PluginInstallAdapter`, `FakePluginInstallAdapter`, `PluginInstallCoordinator` under `app/src/test/java`.
- Tests: repository/permission/lifecycle JVM tests and an Android instrumentation source test.
- Workflows and PMS/update planning documentation.

PR #23 changes:
- Strict archive/inventory: `PluginStrictZipArchiveInspector`, `PluginZipInventoryPreflight`.
- Manifest/publisher checks: `PluginPackageManifestValidator`, `PluginPublisherStatementValidator`, `PluginPublisherSignatureVerifier`.
- Trust/preflight: `PluginPublisherTrustStore`, `LocalPluginPublisherTrustStore`, `PluginPackagePreflightService`.
- Focused JVM tests, CI workflow entries and strict ZIP status documentation.

### Re-fetched CI evidence

- PR #22 API-reported head `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`: Android no-emulator JVM workflow run `52023332849` SUCCESS; plugin contract validation run `52023332793` SUCCESS.
- PR #22 body-referenced commit `2ee6e1688102d424902b9763fdbc8b5c38bdacf2`: Android no-emulator JVM workflow run `52022452394` SUCCESS; plugin contract validation run `52022452401` SUCCESS. Its body reports 93 JVM tests (10 PMS + 83 existing browser/updater), but this is evidence for the body-referenced commit, not proof that the API-reported PR head equals that commit.
- PR #23 head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`: Android no-emulator JVM workflow run `52028013711` SUCCESS; plugin contract validation run `52028013714` SUCCESS. PR body reports 111 JVM tests, 0 failures/errors/skipped. Instrumentation sources compiled; instrumentation tests were not executed.
- No APK build, emulator execution or physical-device validation is established by these workflow results.

### Cross-device live pointer check

- Device 2 PR #4 remains OPEN, DRAFT, UNMERGED. Its API-reported head is `ca0a3a8525b97f8f5af69d820431f4ad97f03179`; the PR body still describes a different earlier documentation head `93bfa3bede64cffff57ae6e5f7be6ab81a7f667c`.
- A push-triggered Device 2 conformance workflow for API-reported head `ca0a3a8525b97f8f5af69d820431f4ad97f03179` was IN_PROGRESS when checked (run `52030211147`). No result is inferred.
- The canonical ledger still has no verified Device 2 Phase 0 audit report or accepted handoff. Device 2 PR #4 is implementation/handoff evidence, not the independent Phase 0 audit required for the Phase 0 exit.

### Updated Device 1 audit checklist

- [x] Re-fetch PR #22 and #23 metadata and exact API-reported head/base refs.
- [x] Enumerate changed paths for PR #22 and #23.
- [x] Re-fetch push workflow evidence for both PR heads and the separately body-referenced PR #22 commit.
- [x] Record PR-body/API-head discrepancies rather than treating descriptions as live branch truth.
- [ ] Resolve exact current branch-head discrepancies through a direct ref/commit read and reconcile the full set of host branches/PRs.
- [ ] Complete full repository tree/source/test inventory beyond PMS-focused PR paths.
- [ ] Verify remaining host branch/PR relationships and relevant CI.
- [ ] Complete Device 2 independent audit and shared cross-device gap matrix.

### Current assessment after refresh

The focused PMS audit is stronger: PR #22 supplies metadata/UI/permission foundations and test-only installer simulation; PR #23 supplies strict package structure, manifest, publisher-signature and trust/preflight foundations. Both remain unmerged. The API/body SHA discrepancies require further reconciliation before treating descriptive PR text as current-head evidence. Production admission, install transaction/rollback, executable host runtime/broker, host Diagnostics dispatch/report handling and physical-device acceptance remain unproven.

Phase 0 remains **IN PROGRESS**. No production source, PR state, contract version, trust root, signing credential, APK, release or deployment was changed by this audit refresh.


## 27 December 2026 — full Device 1 source/branch/test reconciliation and cross-device matrix

### Exact Device 1 control and source refs

- Device 1 canonical master-plan / audit branch: `milestone/device-1-host-autonomous-remaining-work-2026-12-26` at exact HEAD `70ec779c3d6e22c5c74ff0ebb26175890fefd8d2`. The canonical branch ref was read directly from GitHub. Its tree is a documentation/contract/coordination control plane, not the Android product-source branch.
- Master plan blob: `2201116c7d39984f50c73fb5fcf5e6bb1b815098`; coordination protocol blob: `a44d9b8b570cadfe7366316a3ef58753119563c4`; coordination ledger before this addendum: `cefa7ba8a0ddb7a7c464aa9995f0e78b5283e624`.
- Device 1 default branch `main`: `0199b485569537a8b4a1adbe5388021ea46b2414`; its recursive tree has 41 files, no `app/src/main` files and one test file. The PMS product implementation is therefore not present on default `main`.
- Host source baseline used by the PMS draft stack: `fix/installer-retained-state-lifecycle` at `0d3045c28aa98aa54447e26b4c11f8924f8a515a` (PR #19 base). Its recursive tree has 110 files, 21 `app/src/main` files and 10 test-source files.
- PR #22 source branch `integration/pms-diagnostics-e2e-2026-12-26` is directly confirmed at `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`; its tree has 127 files, 31 `app/src/main` files and 15 test-source files. PR #22 API head and branch ref agree. Its description also mentions `2ee6e1688102d424902b9763fdbc8b5c38bdacf2` as a later branch head, which is not the live branch ref; treat that body SHA as historical/stale, not current.
- PR #23 source branch `device-1/package-inventory-preflight-2026-12-26` is directly confirmed at `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`; its tree has 137 files, 39 `app/src/main` files and 16 test-source files. It is stacked on PR #22 and is not merged.
- Repository-wide branch enumeration returned 48 branches. Relevant current PMS refs and legacy candidates are recorded below. The canonical master-plan branch, product-source PR branches and older runtime prototypes are separate refs and must not be conflated.

### Relevant open PR inventory

| PR | Exact live head | Base | Live state / relevance |
|---|---|---|---|
| #19 | `fix/installer-retained-state-lifecycle` / `0d3045c28aa98aa54447e26b4c11f8924f8a515a` | `feature/installer-full-ui-milestone` | OPEN / DRAFT / UNMERGED; host browser/updater source baseline for PR #22 |
| #20 | `device-1/plugin-contract-reconciliation-2026-12-26` / `7edd3331473f76f55c4aa02b848b81b4951a19e8` | `integration/syntax-unified-baseline` | OPEN / DRAFT / UNMERGED; contract proposal only, not owner acceptance |
| #21 | `planning/pms-diagnostics-e2e-milestone-2026-12-26` / `0197a98bf027f27fa732472baac000e4cd386c2c` | `main` | OPEN / DRAFT / UNMERGED; planning history only |
| #22 | `integration/pms-diagnostics-e2e-2026-12-26` / `7de009992ab123d6a4daccb73d8f0699d3ba9b7a` | `fix/installer-retained-state-lifecycle` / `0d3045c28aa98aa54447e26b4c11f8924f8a515a` | OPEN / DRAFT / UNMERGED; metadata UI/repository/permissions/lifecycle |
| #23 | `device-1/package-inventory-preflight-2026-12-26` / `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce` | PR #22 branch / `7de009992ab123d6a4daccb73d8f0699d3ba9b7a` | OPEN / DRAFT / UNMERGED; strict ZIP, manifest, publisher statement/signature and trust preflight |

GitHub search returned 20 open PRs in total; the five above are the directly relevant PMS/contract/planning stack. Other open PRs concern browser UI, updater, signing, historical recovery and operating rules; no unrelated PR was modified.

### Exact CI and test evidence

- PR #22 exact head `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`: Android no-emulator JVM workflow run `52023332849` SUCCESS; plugin contract validation run `52023332793` SUCCESS. The JVM workflow executed JVM unit tests and separately compiled instrumentation test sources. Its report artifact is `17940598154` (SHA-256 `bd26784a6d0a4c763a3fcd1128fcb8ebc7b6037ce9059610ded5ee6e10e09575`). PR description reports 93 JVM tests, 0 failures/errors/skips; artifact exists on this exact head. No instrumentation test execution, APK assembly or emulator/device run occurred.
- PR #23 exact head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`: Android no-emulator JVM workflow run `52028013711` SUCCESS; plugin contract validation run `52028013714` SUCCESS. The job steps confirm JVM-only unit test execution and instrumentation-source compilation only. The report artifact is `17943257499` (SHA-256 `39f86123fbe305855c10a888309148895126666031a0ec902a3cce1c28e99582`). PR description reports 111 JVM tests, 0 failures/errors/skips. Instrumentation tests were NOT executed.
- Historical runtime prototype branches also have successful JVM-only workflow runs: `work/diagnostics-host-runtime-v0.1` at `4bd2414f9b4e90d4ccfb4d9887c8e91ce3c19edf` / run `51846328488`; `work/syntax-android-plugin-runtime` at `0704369dd1e85d518f09ed9cbe881abf4316c30c` / run `51847118771`; `work/syntax-android-plugin-runtime-isolation-v0.1` at `719b7a63dee753a28fc62eedc24fbc1372286c9a` / run `52000650391`; `work/plugin-management-device-2` at `2c4652cd094d20b27883c9dc9d94df4a2ef6148b` / run `51839909887`. These are historical candidate-branch CI records, not proof those branches are integrated, current, production-ready or device-tested.
- No reviewed CI run built an APK, ran an emulator, executed Android instrumentation tests or validated the owner device. No physical-device acceptance is claimed.

### Host source and test inventory disposition

| Requirement / area | Evidence and current disposition |
|---|---|
| PMS navigation and UI | PRESENT in PR #22 (`PluginManagementActivity`, `MainActivity`, manifest). It is a metadata manager, not an installer/runtime. Preserve the existing browser and updater UI. |
| Metadata persistence | PRESENT in PR #22 (`PluginRecord`, `PluginRepository`, `LocalPluginRepository`) using app-private JSON storage and bounded atomic-replacement writes. Package bytes are deliberately outside this metadata store. |
| Permission decisions | PARTIAL in PR #22 (`PluginPermissionManager`, local store): explicit grant/deny/revoke decisions and deny-by-default metadata. No active runtime broker consumes/enforces these grants in the current PR #22/#23 stack. |
| Lifecycle | PARTIAL in PR #22: enable/disable changes metadata state only. It does not start or stop executable plugin code. |
| Remove | NOT IMPLEMENTED as package removal in PR #22: `removeRecord` deletes metadata and permission records only; it does not delete package bytes or plugin application data. |
| Install coordinator | TEST-ONLY in PR #22: `PluginInstallCoordinator`, `PluginInstallAdapter` and `FakePluginInstallAdapter` are under `app/src/test/java`; they are not production installer code. |
| Strict archive inspection | PRESENT as structural/payload inventory validation in PR #23 (`PluginStrictZipArchiveInspector`), with hostile ZIP-focused JVM tests. Structural validity is not admission. |
| Manifest and publisher statement | PRESENT as validation code in PR #23 (`PluginPackageManifestValidator`, `PluginPublisherStatementValidator`), with JVM negative/positive coverage. |
| Publisher signature and trust | PARTIAL in PR #23 (`PluginPublisherSignatureVerifier`, trust-store interfaces/local store): Ed25519 verification and deny-by-default host key lookup/enrolment/revocation primitives exist. No real publisher key has been enrolled; no completed user-facing host trust ceremony or accepted production trust root was evidenced. |
| Preflight/admission | BLOCKED by design in PR #23: `PluginPackagePreflightService.Result.admitted` is hard-set to `false`, even when structural checks succeed. Its private-staging path deletes the temporary copy on return; no retained immutable installed package is produced. |
| Atomic install / rollback | NOT IMPLEMENTED in the current PR #22/#23 production stack. No production install transaction consumes PR #23 preflight. |
| Runtime isolation / execution | NOT PRESENT in the current PR #22/#23 production stack. Historical `work/*` branches contain candidate AndroidX JavaScriptSandbox/runtime/broker/admission code, but they are unmerged, highly diverged and based on the older 0.1.0-draft contract. |
| Capability broker enforcement | NOT PRESENT in the current PR #22/#23 production stack. Historical prototype broker code checks declared and granted capabilities per request, but remains an unintegrated candidate and must be re-reviewed against the current host/plugin contract and admission pipeline. |
| Diagnostics host invocation | NOT IMPLEMENTED / NOT EVIDENCED. Device 2 local Diagnostics tests cannot prove host invocation. |
| Host report validation, sanitisation and storage | NOT IMPLEMENTED / NOT EVIDENCED in the current host stack. Device 2 report schema/validator is a proposal and local test evidence only. |
| Runtime stop, update and safe removal | NOT IMPLEMENTED / NOT EVIDENCED in the current host stack. Metadata-only disable/remove is insufficient. |
| Host-side tests | PARTIAL: 93 JVM tests on PR #22 exact head and 111 JVM tests on PR #23 exact head passed. These include browser/updater regression tests and PMS/preflight JVM tests; they do not prove Android runtime execution. |
| Instrumentation / physical device | NOT RUN. Instrumentation source compilation only; no emulator by user preference; no APK/device acceptance. |

### Historical runtime prototype branches — disposition

Four older branches were compared against the PR #19 host source baseline `0d3045c28aa98aa54447e26b4c11f8924f8a515a`. Each is divergent and 282 commits behind that baseline; none is a current PR #22/#23 integration or accepted production source:

- `work/diagnostics-host-runtime-v0.1` at `4bd2414f9b4e90d4ccfb4d9887c8e91ce3c19edf`: 57 commits ahead / 282 behind; contains an earlier AndroidX runtime, broker, storage, lifecycle and tests.
- `work/syntax-android-plugin-runtime` at `0704369dd1e85d518f09ed9cbe881abf4316c30c`: 75 ahead / 282 behind; contains an earlier JavaScript runtime factory, broker, storage and sandbox test.
- `work/syntax-android-plugin-runtime-isolation-v0.1` at `719b7a63dee753a28fc62eedc24fbc1372286c9a`: 119 ahead / 282 behind; contains candidate ZIP admission, publisher trust, verified package store, install adapter, runtime admission/lifecycle and tests.
- `work/plugin-management-device-2` at `2c4652cd094d20b27883c9dc9d94df4a2ef6148b`: 55 ahead / 282 behind; earlier metadata-management branch.

The runtime security review on the earlier v0.1 branch explicitly says no production-secure/installable/release-ready claim, no publisher key management or signature verification, no hostile ZIP corpus, no update rollback or Android device tests, and identifies remaining sandbox/runtime risks. The later isolation prototype has richer candidate admission/runtime code and JVM tests, but it is still a separate stale branch with no accepted integration or current end-to-end host evidence. These branches are preserved as research/reuse candidates only; do not merge, cherry-pick or treat their tests as proof for the current PR stack without a fresh contract/security review.

### Cross-device reconciliation against accepted H-0002

- H-0002 remains ACCEPTED for the exact Device 2 audit report submitted at report commit `66ad7d3e3eb4505931d78e6a980c7503eac5cea9`, blob `df005127efe66895ffc8451bd162c1b46dc2d22e`. Device 1's acceptance is limited to receipt and adequacy of that baseline audit; it does not accept Device 2's draft contract, schema, publisher interface or production compatibility.
- Device 2 canonical milestone branch has since advanced to `d73642f7176f74fdd2bd74c4462ca52eac712f8e`. Comparing from the report commit shows one additional pointer-only commit. The pointer blob `b00b32fdf883b97e177507cfc027cbde29c05805` still points to H-0002 and the original audit report; producer handoff status remains HANDED_OFF_PENDING_CONSUMER in the pointer text.
- Device 2 implementation PR #4 has advanced from the H-0002 report's recorded head `ccd9853c9d9784013b1a6356e07d072ac4703440` to current live head `fcda9c0206044c8d2023ed89d2c6b863c4237788` (six commits ahead). The delta includes changes to `packages/sdk/src/index.js` and `packages/sdk/test/sdk.test.js` as well as documentation. Latest-head CI lookup returned no workflow runs for the current PR head. The last exact tested implementation commit recorded in the report is no longer the current PR head.
- Device 2's submitted report is accepted as a historical Phase 0 baseline snapshot, but its implementation-branch inventory and CI evidence must be refreshed by Device 2 to satisfy the master plan's current exact-baseline requirement. Device 1 must not edit Device 2's audit or claim its tests passed on `fcda9c0`.
- Device 2's production contract remains `0.2.0-draft` / Host API `1.1.0` candidate; Device 1's host contract baseline remains `0.1.0-draft` / Host API `1.0.0`. Neither side's draft is promoted by Phase 0. No contract migration is accepted.

### Device 1 gap-matrix verdict and Phase 0 exit

- Device 1 host audit scope, relevant source trees, current PR #19–#23 stack, exact PR #22/#23 heads, current no-emulator JVM CI, source/test classification and historical runtime prototypes have now been reconciled and recorded.
- Device 1-owned Phase 0 host audit: **COMPLETE AS A BASELINE AUDIT**. This is not PMS implementation completion.
- Shared Phase 0 exit: **NOT YET SATISFIED**. Device 2 must refresh its exact implementation branch/head and CI/test evidence after the six-commit PR #4 advance; then Device 1 must reconcile that producer update against this host matrix. The master plan requires both exact baselines and a shared dependency/gap matrix.
- Phase 1: **BLOCKED_ON_PHASE_0**. Host/plugin contract mismatch remains unresolved and requires Phase 1 comparison plus explicit owner acceptance.
- No merge, source integration, APK build/signing, emulator/device test, trust-root change, publisher enrolment, release, deployment or publication was performed.



## Addendum — Device 2 exact-head recheck and current Phase 0 disposition (27 December 2026)

This addendum supersedes only the older Device 2 live-head/CI observation above. It does not alter the original H-0002 acceptance or Device 1's host source findings.

### Current Device 2 refs and producer read-back

- Device 2 canonical milestone branch remains `d73642f7176f74fdd2bd74c4462ca52eac712f8e`; it is still one pointer-only commit beyond the H-0002 report commit `66ad7d3e3eb4505931d78e6a980c7503eac5cea9`.
- Canonical producer report remains `docs/audits/PHASE0_DEVICE2_PLUGIN_FOUNDATION_BASELINE_2026-12-27.md`, blob `df005127efe66895ffc8451bd162c1b46dc2d22e). It does not identify current PR #4 head `28c2731f46e55d34dfb63a201366a037b0a2d756`.
- Canonical producer pointer remains `docs/handoffs/SYNTAX_MASTER_PLAN_DEVICE_2_WORKING_POINTER_2026-12-27.md`, blob `b00b32fdf883b97e177507cfc027cbde29c05805`; it still points to the original H-0002 report and prior implementation SHA/CI. No refreshed producer read-back exists yet.
- PR #4 remains OPEN/DRAFT/UNMERGED. Its live implementation branch and PR head are both `28c2731f46e55d34dfb63a201366a037b0a2d756`; PR contains 120 commits and 35 changed files.
- Compared with the previously observed `fcda9c0206044c8d2023ed89d2c6b863c4237788`, current head is 20 commits ahead. The intervening comparison includes SDK source and tests, contract reconciliation documentation, host handoff/start/progress documents and the foundation audit. SDK source changes harden UTC timestamp validation, redact untrusted host error messages, contain hostile response/panel objects, protect transport lifecycle cleanup and safely handle request-ID factory exceptions. Corresponding SDK regression tests were added. This is an independently inspected source/test diff, not inferred from the PR narrative.

### Exact-head CI now verified

- Exact-head Actions run [`52032150004`](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52032150004), event `push`, completed SUCCESS on `28c2731f46e55d34dfb63a201366a037b0a2d756`.
- Job `contract-conformance`, ID `160880948193`, completed SUCCESS. Its log reports **100 tests passed, 0 failed**; Python contract/semantic validation passed 82 checks; Diagnostics report schema/privacy validation passed 2 valid, 4 structural-negative and 5 semantic-negative fixtures; independent Ajv checks passed; hostile ZIP structural probe/corpus, deferred package/streaming cases, universal generator/package smoke and deterministic package reproduction passed.
- The exact run's generated compatibility output still labels the package local-only: contract `0.2.0-draft`, Host API `1.1.0`, `hostInstallable=false`, `hostTestStatus=BLOCKED`, publisher trust `NOT_EVALUATED`, and signature `TEST_PLACEHOLDER_NOT_A_SIGNATURE`. No Device 1 host admission, trust, consent, installation, runtime, report storage/publication or physical-device acceptance is established.
- CI completion resolves the exact-head test-evidence sub-blocker. It does not replace the producer-owned refreshed audit and pointer.

### Updated Phase 0 verdict

- Device 1 host baseline audit and host gap matrix remain **COMPLETE AS A BASELINE AUDIT**; no host implementation gap listed above is closed by Device 2 plugin-side CI.
- H-0002 remains **ACCEPTED only for its original submitted report snapshot**.
- Shared Phase 0 remains **IN PROGRESS — NOT COMPLETE** because Device 2 has not published/read-back verified a refreshed producer report and canonical pointer identifying current implementation head `28c2731f46e55d34dfb63a201366a037b0a2d756` and exact-head run `52032150004`; Device 1 must then independently consume and reconcile that refreshed handoff.
- Phase 1 remains **BLOCKED_ON_PHASE_0**. The contract mismatch remains Device 1 `0.1.0-draft` / Host API `1.0.0` versus Device 2 `0.2.0-draft` / Host API `1.1.0`; neither is promoted or accepted.
- No merge, cherry-pick, source integration, APK build/signing, installation, trust-root change, publisher enrolment, production contract migration, release, deployment or publication was performed.

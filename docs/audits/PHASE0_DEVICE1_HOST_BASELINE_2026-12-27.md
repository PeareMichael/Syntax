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

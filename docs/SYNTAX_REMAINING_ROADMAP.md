# SYNTAX — Reordered Remaining Master Plan

**Decision:** Milestone 0 — Baseline and Master Standards is complete; Milestone 1 — PMS end-to-end verification and acceptance closeout is active.  
**Date:** 29 December 2026  
**Authority:** `docs/MASTER_ROADMAP.md` and Issue #37  
**Baseline:** `docs/SYNTAX_BASELINE.md`  
**PMS acceptance record:** `docs/PMS_END_TO_END_ACCEPTANCE.md`  
**Owner-device runbook:** `docs/PMS_OWNER_DEVICE_ACCEPTANCE_RUNBOOK.md`

This plan reorders the remaining work without deleting accepted history or treating merged/published work as fully accepted. Each stage has its own exit gate. Work may be prepared in parallel only when it does not violate a dependency or owner-only gate.

## Milestone 0 — Baseline and Master Standards (COMPLETE)

**Outcome:** truthful baseline, master engineering standards, reusable Update and Plugin templates, and a reconciled dependency-ordered remaining plan.

1. Complete and read back the repository/release/branch/PR/issue/contract inventory.
2. Record exact product and technical baselines, evidence classes and limitations.
3. Define master standards.
4. Create Master Update and Master Plugin templates.
5. Validate the templates against PMS and Universal Diagnostics evidence without overstating acceptance.
6. Reconcile every outstanding item and publish a dependency-ordered plan.
7. Update the Master Roadmap and Issue #37; read back all authoritative records.

**Exit gate:** baseline and templates are internally consistent, source-linked and read-back verified; every remaining work item has a disposition, dependency, priority and acceptance evidence.

## Milestone 1 — PMS end-to-end verification and acceptance closeout (ACTIVE)

**Why next:** PMS source and the consolidated implementation have merged, but full production lifecycle and owner-device acceptance are not proven by source presence or CI alone.

1. Trace the main production path from package acquisition through staging, archive/manifest/digest/publisher verification, trust, consent, installed-disabled persistence, capability review/grants, one-shot Run, AndroidX runtime, broker, host UI, stop/revoke, update, uninstall and restart recovery.
2. Map each step to the main source implementation and existing tests.
3. Run safe test-only package fixtures through the real production composition root where possible; do not use production signing material.
4. Close any missing regression or production-wiring gap with minimal changes and exact-head tests.
5. Inspect current emulator/API 35 CI and distinguish infrastructure failure from product failure.
6. Prepare a device acceptance runbook and exact candidate identity.
7. Request separate owner approval for real publisher signing/trust enrollment or device installation only when the exact action and evidence are ready.

**Exit gate:** one coherent, tested production path; fail-closed package/trust/consent/capability/execution behaviour; update/uninstall/recovery tests; exact-head JVM/Android evidence; known limitations recorded. Physical owner-device acceptance remains a separate gate and must not be fabricated.

**Current evidence:** PMS integration PR #45 merged at `8414f5e...`; release v0.2.8 was published. This does not itself prove every PMS lifecycle path or owner-device acceptance.

## Milestone 2 — Universal Diagnostics plugin completion

**Why after PMS:** Diagnostics must prove the host using the accepted production admission and execution path.

1. Reconcile PR #47's branch against current main; do not merge the diverged branch wholesale.
2. Preserve the current minimal read-only scope and Host API 1.0.0; no silent API 1.1.0 or capability expansion.
3. Complete test coverage for package admission, trust, consent, installed-disabled state, grants and one-shot Run through production composition root.
4. Resolve the exact-head Android emulator/ADB failure and execute the AndroidX runtime integration test on the exact source head.
5. Build a real package using the approved signing process only after separate approval; verify package digest and signature.
6. Enrol publisher trust only through separate owner-confirmed out-of-band fingerprint verification.
7. Demonstrate actual privacy-filtered Diagnostics output through SYNTAX; verify stop, revoke, update, uninstall and recovery.
8. Keep owner-device installation/acceptance separately gated.

**Exit gate:** exact compatible package; verified identity and trust; explicit consent; installed-disabled state; per-capability grants; fresh one-shot Run; real Android runtime and lifecycle proof; exact CI and owner acceptance evidence as required.

## Milestone 3 — Browser toolbar and visual baseline reconciliation

1. Resolve the recorded conflict between the 24 December dark-purple product decision and current black/green source theme using the latest owner-approved visual decision.
2. Audit toolbar requirements and current UI on main.
3. Compare PRs #26/#27 only for still-required approved changes; their old branches are stale/diverged and must not be merged wholesale.
4. Implement only missing toolbar/UI corrections, with accessibility and regression tests.
5. Validate navigation, tabs, address entry, reload, menu, insets, dialogs and installer/PMS surfaces.

**Exit gate:** agreed visual decision recorded; toolbar acceptance checklist passed on exact source; no regression to browser/PMS functions.

## Milestone 4 — Secure Plugin Update end-to-end acceptance

The update coordinator, journal, Activity integration and startup recovery were included in the consolidated PMS merge. This milestone is therefore an **audit and gap-close**, not a greenfield rebuild.

1. Reconcile Issue #25 against merged main source and tests.
2. Verify update candidate identity, strict SemVer, archive/digest/signature/current trust and host compatibility.
3. Verify capability-delta consent and no silent grant restoration.
4. Verify disabled-only update, atomic metadata transition, old package retention, rollback revalidation and restart recovery.
5. Verify UI states and update history.
6. Add only missing production integration and failure-path tests.

**Exit gate:** all Issue #25 acceptance scenarios have exact-head evidence, including failure, interruption, rollback and data preservation.

## Milestone 5 — Browser APK update journey acceptance

The automatic signed publisher is already active and v0.2.8 is published. This stage closes the installed-app journey and refreshes the older Issue #35.

1. Reconcile Issue #35 against the active `syntax-auto-release.yml` workflow, current signing identity, v0.2.8 and update-manifest implementation.
2. Verify release discovery, cache/version policy, HTTPS origin, manifest signature, APK digest, package identity and signer continuity.
3. Verify download staging, cancellation/retry, Android installer handoff and post-install version check.
4. Verify failure behaviour and data preservation.
5. Obtain separate owner approval for a physical update/install test when ready; never claim silent install.

**Exit gate:** current source and published assets are read-back verified; update journey passes automated tests and the owner-device step is explicitly recorded as accepted or pending.

## Milestone 6 — Master template validation and second-plugin proof

The templates are created in Milestone 0; this later milestone proves they are useful in real development.

1. Validate the template against PMS and Universal Diagnostics with a gap matrix.
2. Add a minimal scaffold/generator only if required by the accepted product decision and current repo capability.
3. Select the smallest useful second plugin that tests a genuinely different supported capability/lifecycle path.
4. Generate it from the template without copying Diagnostics-specific assumptions.
5. Prove independent package identity, contract compatibility, least privilege, install/update/uninstall and recovery.
6. Update templates only from evidence-backed lessons.

**Exit gate:** independent second plugin passes the same production acceptance process; template reproducibility and maintenance are demonstrated.

## Milestone 7 — Full Universal Diagnostics reporting

The current PR #47 is a coarse health-summary panel, not the complete report experience selected in the master decisions.

1. Reconcile `contract/diagnostics-report-v1` and external plugin handoff proposals against current main.
2. Define privacy-reviewed, versioned diagnostic result schema and capability needs.
3. Provide detailed privacy-filtered report plus concise overview, copy/export and explanations.
4. Keep read-only by default; no automatic repair.
5. Validate host/plugin compatibility and report-data minimisation.

**Exit gate:** approved schema, host/plugin implementation, privacy/security review, tests and user-visible report acceptance.

## Milestone 8 — First-two-goals final acceptance and maintenance plan

1. Review browser feature completeness against accepted Goal 1.
2. Review plugin platform, diagnostics and template/second-plugin completeness against Goal 2.
3. Run full regression, compatibility, security and recovery matrix.
4. Reconcile all open issues and PRs; close or archive only with explicit, verified disposition and required approval.
5. Record final source/release/device evidence, known limitations and maintenance process.

**Exit gate:** both first-two-goals acceptance checklists pass and the owner explicitly accepts the deliverables.

---

## Cross-cutting work and dispositions

### Open PRs (29 at audit time)

| PR | Disposition |
|---:|---|
| #47 | Active Diagnostics candidate; retain and reconcile with main; no direct merge. |
| #41, #40 | Stale/overlapping PMS component branches; #45 consolidated PMS work. Inspect unique diffs only. |
| #31, #30, #29 | Historical device/release coordination branches; retain findings, no whole-branch merge. |
| #27, #26 | Historical toolbar/update UI sources; selectively compare against Milestone 3. |
| #24, #23 | Old PMS preflight/permission slices; superseded by consolidated #45 unless a unique missing fix is proven. |
| #22 | Old PMS integration snapshot; superseded by #45. |
| #21, #20 | Historical planning/contract reconciliation; use current main contract and baseline. |
| #19, #17, #16, #15 | Historical installer/theme/browser UI work; use only for unresolved acceptance evidence. |
| #14, #13, #7, #6, #5, #3, #2 | Historical release/update/CI experiments; current workflows take precedence after review. |
| #10, #9, #8, #4, #1 | Historical consolidation/foundation/operating-rule drafts; preserve as provenance. |

No stale PR or branch is deleted, closed, merged, retargeted or force-updated by this plan.

### Open non-PR issues

| Issue | Disposition |
|---:|---|
| #37 | Active authoritative milestone/execution record. |
| #35 | Refresh automatic APK update acceptance against v0.2.8/current publisher. |
| #25 | Audit merged Plugin Update path against acceptance checklist. |
| #18 | Historical v0.2.3 queue; superseded as active milestone, preserve history. |
| #11 | Historical Device 2 handoff; reconcile only after exact external repo/contract state is re-fetched. |

## Permanent approval boundaries

The roadmap does not authorise production signing, publisher trust enrollment, merge, release, publication, deployment, installation, spending, credential access, destructive changes or final owner acceptance beyond existing approvals. Continue safe source audit, tests, documentation and reversible in-scope implementation autonomously. Stop only at the exact separately gated action and continue independent work where possible.

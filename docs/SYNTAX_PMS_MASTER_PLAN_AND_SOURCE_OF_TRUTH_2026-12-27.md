# SYNTAX — Plugin Management System Master Plan and Single Source of Truth

**Plan date:** 27 December 2026  
**Status:** Consolidated execution plan; baseline and implementation state must be re-verified at each work start  
**Authoritative home:** `PeareMichael/Syntax`  
**Master branch:** `milestone/device-1-host-autonomous-remaining-work-2026-12-26`  
**Companion Device 2 repository:** `PeareMichael/Syntax-plugin-foundation`  
**Scope:** SYNTAX Android host, built-in Plugin Management System (PMS), universal plugin foundation, Universal Diagnostics, end-to-end integration and owner-device acceptance.

This document is the single working plan for the SYNTAX PMS completion effort. It consolidates the goal, phases, two-device ownership split, dependencies, milestones, acceptance criteria, governance, evidence rules, progress reporting and next actions. If older planning documents, handoffs or checklists conflict with this document, follow this master plan and record the discrepancy; do not silently discard historical evidence. Supporting documents remain useful for implementation detail and history but are not competing roadmaps.

**Current two-device execution allocation:** follow the companion [SYNTAX Parallel Device Completion & Joint Integration Plan](SYNTAX_PARALLEL_DEVICE_COMPLETION_AND_INTEGRATION_PLAN_2026-12-27.md) for the detailed Device 1 / Device 2 work split, matched-readiness gates and joint integration checklist. This supplement does not change the ownership boundaries or approval gates in this master plan; it supersedes the earlier temporary direction that Device 2 move to maintenance-only mode.

**Next shared milestone: SM-01 — Dual-device matched readiness.** Device 1 Gate A (host-ready) and Device 2 Gate B (plugin-ready) will be completed in parallel using the mapped work packages and Device 2 five-cycle mapping in the companion plan. Once both gates pass and exact commits/contracts/package digests are frozen, the next milestone is SM-02 — joint integration, review and end-to-end verification. The overlap review found no duplicated implementation ownership; contract, Diagnostics, package validation, publisher identity and lifecycle/capability boundaries have explicit lead/consumer or client/host sequencing.

---

## 1. One overall goal

Complete SYNTAX's built-in Android Plugin Management System so SYNTAX can securely manage real, compatible plugins from package intake through admission, consent, installation, execution, diagnostics, update/rollback where supported, stopping and removal.

At the same time, complete a separate, reusable Universal Plugin Foundation so future SYNTAX plugins can be authored consistently using a shared template, SDK, package conventions, capability model, lifecycle/message semantics, test harness and conformance suite.

Universal Diagnostics is the first reference plugin built on that universal foundation. It must be installed and run as an ordinary separate plugin through the actual host PMS. It must not receive special host privileges or be used to fake proof of host capability.

**End-state flow:**

1. A plugin is built using the Device 2 universal template and SDK.
2. Its package, manifest, identity and byte inventory are validated.
3. Device 1 checks publisher trust and host policy.
4. The user is shown the required consent/permission request.
5. Device 1 installs the package safely and atomically.
6. Device 1 runs it through the host-controlled runtime and bounded broker.
7. Universal Diagnostics, as a normal plugin, requests only its approved diagnostic capability and runs supported checks through host interfaces.
8. The host validates, sanitises and stores the diagnostic report.
9. The user can stop, disable, update/rollback where implemented, and remove the plugin safely.
10. Tests and reports identify exactly what passed, failed, was blocked or was not run, and whether evidence came from plugin simulation, host CI, real host runtime or the owner's physical device.

## 2. What completion means

There are three separate completion gates. Never collapse them into one percentage or claim.

### Gate A — Device 2 foundation complete

The reusable plugin foundation, minimal non-Diagnostics example, Diagnostics reference plugin, package validation, report contract and plugin-side conformance tests are complete. Device 2 supplies a reproducible integration package and handoff.

### Gate B — Device 1 host implementation complete

The SYNTAX Android host PMS securely admits, permissions, installs, executes, diagnoses, stops and removes a compatible plugin, with host-side evidence and passing relevant tests/CI. Device 1 owns this gate.

### Gate C — Overall owner-device acceptance complete

After the user explicitly approves an APK build and installs it, the user personally checks the integrated PMS on the Galaxy A14 (Android 15). The assistant does not operate the phone. Physical-device acceptance is recorded separately from source/CI and host-runtime evidence.

Overall SYNTAX PMS completion requires Gates A and B plus the separately approved owner-device acceptance in Gate C. Completing Device 1 or Device 2's workstream alone does not complete the whole project.

## 3. Device ownership — strict separation

### Device 1 — SYNTAX Android host

**Repository:** `PeareMichael/Syntax`

Device 1 is the host and the authority for:

- Built-in PMS UI, navigation and persisted management records.
- Host-side package admission and policy.
- Publisher identity, signature verification, trust roots and trust decisions.
- User consent and capability grant/deny/revocation.
- Secure staging, installation, atomic activation, rollback and removal.
- Host runtime, lifecycle, session/broker and capability enforcement.
- Host adapters and actual host dispatch of diagnostics.
- Report validation, provenance, redaction enforcement and storage.
- Host-side integration/security tests and authoritative host evidence.
- Any host-mediated GitHub/report publication boundary.

Device 1 decides whether a package is trusted, admitted, consented to, installed and executable. Plugin declarations or plugin-side tests cannot grant themselves host authority.

### Device 2 — Universal Plugin Foundation

**Repository:** `PeareMichael/Syntax-plugin-foundation`

Device 2 owns:

- Universal Plugin Foundation Template used by all future SYNTAX plugins.
- Plugin SDK and plugin-side lifecycle/capability declarations.
- Manifest and package conventions, build/inspection tooling.
- Universal Diagnostics as the first reference plugin.
- At least one minimal non-Diagnostics example proving template reuse.
- Plugin-side local harness, fixtures, tests and conformance suite.
- Sanitised diagnostic report schema and redaction contract.
- Host-reporting/publisher interface specification and plugin-side conformance tests.
- Reproducible package artifacts and integration handoff.

Device 2 does not own or claim Android host installation, host trust, host permission enforcement, production runtime, host broker enforcement, host report validation/storage or physical-device acceptance.

### Shared boundary

Device 2 supplies a pinned, reproducible package and contract evidence. Device 1 independently applies host trust, policy, consent, installation and runtime controls. The two repositories remain separate. No wholesale repository merge.

## 4. Consolidated roadmap and phases

Phases are the shared project sequence. Some Device 2 work and Device 1 host work can proceed in parallel after the initial baseline/contract boundaries are clear. A phase exit is evidence-based, not percentage-based.

### Phase 0 — Recover, audit and establish the baseline

**Owners:** Device 1 and Device 2 independently  
**Start:** Immediately, before implementation changes.

- [ ] Recover each repository's exact current branch and HEAD commit.
- [ ] Record working-tree state available to the agent, relevant open PRs, CI status and latest test evidence.
- [ ] Read current PMS, strict ZIP inspection, universal template, SDK, Diagnostics, report schema, contracts and prior handoffs.
- [ ] Reconcile historical claims against live source and executed test evidence.
- [ ] Build a file-level map: reuse as-is, adapt, replace test-only implementation, or defer.
- [ ] Preserve existing approved browser/updater behaviour and UI layouts as regression constraints.
- [ ] Record blockers, dependencies and approval gates in both repositories.

**Exit:** Both devices have exact source baselines, verified evidence inventories, gap matrices and a shared list of contract dependencies. No broad merge is performed.

### Phase 1 — Resolve and pin the production contract

**Lead:** Device 1, with Device 2 contract-consumer review  
**Start:** Once Phase 0 identifies the actual host and plugin contract versions.

- [ ] Compare the host's recorded 0.1.0-draft / API 1.0.0 baseline with Device 2's recorded 0.2.0-draft / API 1.1.0 candidate and any later live changes.
- [ ] Reconcile manifest, package profile, capability catalogue, Diagnostics request/response, permission semantics, lifecycle, messaging, error model, report schema and compatibility rules.
- [ ] Document breaking changes and migration recommendation.
- [ ] Obtain explicit owner acceptance before changing the production contract baseline.
- [ ] Pin one accepted version and matching schema/fixtures in both repositories.

**Exit:** One production contract is explicitly accepted and pinned, or the unresolved contract boundary is clearly documented. A draft/candidate is never silently treated as authoritative. Device 2 can continue contract-independent work while blocked.

### Phase 2 — Complete the reusable plugin foundation

**Lead:** Device 2  
**Can run in parallel with:** Device 1's contract-compatible PMS host integration.

- [ ] Complete universal manifest/package conventions.
- [ ] Complete SDK and documented plugin API.
- [ ] Define safe lifecycle, capability declarations, bounded messaging/session/error semantics and diagnostics result hooks.
- [ ] Complete template tooling, fixtures, local harness and conformance tests.
- [ ] Build/test a minimal non-Diagnostics example using only the template and SDK.
- [ ] Ensure future plugins can use the same reusable structure; template is not Diagnostics-specific.

**Exit:** The template/SDK are documented and tested; the minimal example conforms; reusable conventions and compatibility are pinned. Device 2's local tests are not host-runtime evidence.

### Phase 3 — Integrate and complete the SYNTAX host PMS

**Lead:** Device 1  
**Can run in parallel with:** Device 2 Phase 2 and Phase 4 preparation, subject to accepted contract boundaries.

- [ ] Integrate the PMS UI/navigation, records/repository, permission manager/store and lifecycle management into the current SYNTAX development source.
- [ ] Preserve existing approved app UI and browser/updater behaviour.
- [ ] Ensure records are persisted and management states are real, not fake adapter-only demonstrations.
- [ ] Enforce deny-by-default and host-side capability decisions.
- [ ] Connect strict package inspection to the real admission pipeline.
- [ ] Add/repair host JVM tests and instrumentation-source tests; label compilation separately from executed tests.

**Exit:** PMS management foundation is integrated into SYNTAX source, persisted state and host-side tests are verified. UI presence or fake adapters alone do not satisfy later installer/runtime phases.

### Phase 4 — Secure package admission, installation and host runtime

**Lead:** Device 1  
**Device 2 contribution:** supply accepted package/schema requirements and test fixtures.

- [ ] Enforce package size/count limits, strict archive paths, manifest/schema, identity/version binding and payload inventory.
- [ ] Implement approved publisher identity and cryptographic signature verification against a host-controlled trust root.
- [ ] Keep trust roots and signing credentials under host/release authority; never transfer private keys to Device 2 or plugins.
- [ ] Implement explicit user consent and deny-by-default capability grant/deny/revocation with host enforcement at runtime.
- [ ] Safely stage package bytes in app-private storage, verify integrity, activate atomically and roll back failures.
- [ ] Implement host-controlled lifecycle, bounded broker/session and capability dispatch.
- [ ] Ensure stop, disable, removal and failure cleanup leave package bytes, records and permissions consistent.
- [ ] Test hostile archives, corrupt packages, invalid/untrusted signatures, unsupported contracts, denied/revoked capabilities, interruption, rollback and lifecycle/broker failures.

**Exit:** A real package can pass host admission only when all approved trust and policy checks pass, can be installed atomically, and can be safely managed by the host runtime. Structural ZIP preflight alone is not admission.

### Phase 5 — Complete Diagnostics and cross-device end-to-end integration

**Joint owners:** Device 1 host integration; Device 2 plugin package and conformance.

Device 2:
- [ ] Rebuild/reconcile Universal Diagnostics as an ordinary plugin based on the universal template.
- [ ] Request only the approved diagnostics capability.
- [ ] Define versioned report schema, redaction rules, stable result IDs and evidence/provenance.
- [ ] Implement deterministic package construction, validation and negative fixtures.
- [ ] Define/test the host-mediated publisher interface. No plugin-held GitHub credentials or privileged direct publication.
- [ ] Produce exact package digest, contract/schema/fixture pins and plugin-side test evidence.

Device 1:
- [ ] Consume the pinned package and contract without silently migrating APIs.
- [ ] Independently apply host trust, admission, consent and permission policy.
- [ ] Install Diagnostics through the PMS UI and real installer.
- [ ] Invoke it through the host runtime/broker/session, not a local simulator.
- [ ] Validate and store sanitised reports with host-side provenance.
- [ ] Verify PMS list/detail, metadata, enable/disable, permission prompt, grant/deny/revocation, persistence, stop and removal.
- [ ] Exercise installer admission, integrity, lifecycle, dispatch, permission grant/denial, timeout/session closure, error sanitisation, report delivery and persistence.
- [ ] Repair failures and rerun affected checks.

**Exit:** A reproducible real host-to-plugin flow succeeds with evidence for package admission, trust, consent, install, runtime, diagnostics, report validation/storage and removal. Each test result is classified PASS, FAIL, BLOCKED or NOT RUN.

### Phase 6 — Regression, APK delivery and owner-device acceptance

**Lead:** Device 1 prepares source and delivery; user owns physical-device testing.

- [ ] Run relevant no-emulator source/JVM/CI regression checks on exact final commit(s).
- [ ] Confirm app version/release metadata and identify the exact PMS-enabled build source.
- [ ] Obtain separate explicit approval before any new APK build/signing operation.
- [ ] If approved, produce and deliver the APK through the existing SYNTAX update path.
- [ ] User installs and tests on the Galaxy A14 (Android 15); assistant does not operate the device.
- [ ] User checks PMS UI, real Diagnostics installation, permission decisions, diagnostic run/report, restart persistence, removal and updater continuity.
- [ ] Record owner-reported device checks separately from CI and host-runtime evidence.

**Exit:** Source/CI, real host/plugin integration and user-run physical-device acceptance are separately evidenced. No public release, deployment or publication is implied.

## 5. Exact workstream start and finish points

### Device 1 start

Fresh audit of `PeareMichael/Syntax`, exact host branch/HEAD, open PRs, CI and existing PMS/strict ZIP implementation. Pin the accepted production contract before contract-dependent work.

### Device 1 finish

Host implementation gate (Gate B) passes: host-controlled trust/admission, consent and enforced permissions, atomic installation/rollback, actual runtime/broker, real Diagnostics invocation, sanitised host-validated report, safe stop/removal, and passing relevant host tests/CI with exact evidence.

### Device 2 start

Fresh audit of `PeareMichael/Syntax-plugin-foundation`, exact branch/HEAD, template, SDK, Diagnostics, harness, schema, publisher contract and live Device 1 accepted contract. Verify reported local completion rather than assuming it.

### Device 2 finish

Foundation gate (Gate A) passes: reusable template/SDK, minimal non-Diagnostics example, Diagnostics conforming to the same foundation, deterministic validated package, tested report/publisher contracts, passing plugin-side tests/CI, and complete reproducible package handoff.

### Shared integration finish

Phase 5 passes with real host evidence. Device 2's local success is not sufficient. Device 1's host code without a compatible plugin package is not sufficient.

### Overall finish

Gate A + Gate B + separately approved and user-completed Gate C.

## 6. One shared acceptance checklist

- [ ] Phase 0: both repository baselines and evidence inventories reconciled.
- [ ] Phase 1: accepted production contract pinned in both repositories.
- [ ] Phase 2: universal template/SDK and non-Diagnostics example conform.
- [ ] Phase 3: built-in PMS is integrated into SYNTAX and persists real records.
- [ ] Phase 4: host admission, trust, consent, permissions, secure install/rollback and runtime are implemented and tested.
- [ ] Phase 5: Diagnostics is a normal template-based plugin and completes real host-to-plugin integration.
- [ ] Phase 5: sanitised report is validated/stored by host with evidence provenance.
- [ ] Phase 5: stop/removal and failure/revocation paths are verified.
- [ ] Phase 6: no-emulator source/CI regression evidence recorded.
- [ ] Phase 6: APK build/signing has separate explicit approval.
- [ ] Phase 6: owner-run physical-device acceptance recorded.
- [ ] Final records contain exact commits, artifact digest, contract/schema versions, tests, CI, blockers and approvals.

## 7. Autonomous execution rules

Both devices work autonomously on routine engineering tasks within their own repository and milestone. They should make routine technical, implementation, sequencing and test-repair decisions without repeatedly asking the user. They should continue safe independent work when the other device is blocked.

They must:
- Use the shortest safe dependency path and small, reviewable changes.
- Preserve repository separation, approved UI layouts, existing updater/browser behaviour and recoverable branches/PRs.
- Record decisions and rationale, progress, blockers, test results, approvals and next actions in GitHub.
- Read back saved records and verify exact branch, path and commit before claiming work was saved.
- Mark work PASS/FAIL/BLOCKED/NOT RUN with evidence.
- Show the next DEVELOPMENT action whenever work pauses.
- Never fabricate progress, tests, CI, package digests, trust or runtime results.

Interrupt the user only for essential decisions, genuine blockers, explicit approval gates, irreversible/external actions, credentials/security-sensitive access, spending, legal commitments, APK build/signing, merge, release, deployment or publication.

## 8. Non-negotiable security and approval boundaries

- No emulator testing; preserve the user's no-emulator preference.
- No APK build/install/signing operation without separate explicit user approval.
- User personally performs physical-device testing after an approved APK build.
- No merge, public release, external publication or deployment without applicable explicit approval.
- No trust-root enrolment or key changes as a shortcut. Never expose or transfer private signing keys.
- No plugin-held GitHub credentials. Publisher/report export is host-mediated.
- No production contract migration without explicit acceptance.
- No use of placeholder signatures or test-only packages as trusted/installable production packages.
- No treating strict archive preflight as admission.
- No treating source compilation as executed tests, local simulations as host runtime, or host-runtime tests as physical-device acceptance.
- Do not change unrelated app behaviour, dependencies, workflows, settings or release configuration unless required and authorised.

## 9. Evidence and progress reporting standard

Every milestone report must include:

- Repository, branch and exact HEAD commit.
- Relevant PRs and CI run URLs/status.
- Changed paths and read-back verified records.
- Requirements marked PASS / FAIL / BLOCKED / NOT RUN.
- Exact test commands and actual executed results.
- Contract and schema versions.
- Package filename and SHA-256 digest where applicable.
- Distinction between plugin-local, host-source/CI, real host-runtime and physical-device evidence.
- Current blockers, approval gates and next action.

Progress percentages must be estimates calculated from the phase checklist and explicit weighting. Report Device 1, Device 2, integration and overall completion separately. Do not reuse historical percentages without a fresh evidence audit. Do not award completion credit merely because a document or plan was created.

## 10. Historical baseline snapshot — verify before relying on it

The 26 December 2026 planning snapshot recorded:
- Device 1 PR #19 `fix/installer-retained-state-lifecycle` at head `0d3045c28aa98aa54447e26b4c11f8924f8a515a`, open/draft at that snapshot.
- Device 1 PR #20 `device-1/plugin-contract-reconciliation-2026-12-26`, open/draft at that snapshot; it recorded host 0.1.0-draft / API 1.0.0 and Device 2 0.2.0-draft / API 1.1.0 candidate. It was not production contract acceptance.
- Device 1 strict ZIP inspection implemented strong archive and manifest/publisher-statement structural validation. Its preflight result explicitly remained `admitted=false`; no production installer called it at that snapshot.
- Device 2 Diagnostics candidate was local/test-only, with placeholder signature, trust NOT_EVALUATED, host test BLOCKED and `hostInstallable=false`.
- Device 2 local foundation was previously reported complete, but host integration was 0% at that snapshot.
- Prior test counts and CI runs in older handoffs are historical evidence for their exact revisions only.

These details are historical checkpoints, not a substitute for Phase 0 live reconciliation. Re-check current branches, PRs, commits and CI before making implementation or progress claims.

## 11. Supporting records (history and detail, not competing roadmaps)

- Device 1 PMS + Diagnostics phase detail: `docs/milestones/PMS_DIAGNOSTICS_END_TO_END_MILESTONE_2026-12-26.md`.
- Device 1 strict ZIP implementation boundary: `docs/PMS_STRICT_ZIP_INSPECTION_STATUS_2026-12-26.md`.
- Device 1 autonomous host milestone: `docs/handoffs/DEVICE_1_SYNTAX_ANDROID_HOST_AUTONOMOUS_MILESTONE_2026-12-26.md`.
- Device 2 autonomous foundation milestone: `docs/handoffs/DEVICE_2_UNIVERSAL_PLUGIN_FOUNDATION_AUTONOMOUS_MILESTONE_2026-12-26.md`.
- Device 2 universal foundation/Diagnostics design handoff: `docs/handoffs/UNIVERSAL_PLUGIN_FOUNDATION_AND_DIAGNOSTICS_HANDOFF_2026-12-26.md` (verify current path/branch if unavailable from the current ref).

This master plan governs sequencing and acceptance. Supporting records provide detail and historical traceability.

## 12. Immediate next action

Start Phase 0 on both devices. Device 1 audits the live SYNTAX host and Device 2 audits the live plugin foundation independently. Both return exact baseline commits, open PR/CI state, gap matrices and evidence. Then Device 1 leads Phase 1 contract pinning while both continue safe contract-independent tasks. Do not begin a broad merge or claim the master plan itself is implementation progress.


## 13. Permanent dual-device coordination system

The permanent operating protocol is defined in:
`docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_PROTOCOL_2026-12-27.md`

The canonical shared coordination ledger is:
`docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_LEDGER_2026-12-27.md`

Both documents live in this repository on the master-plan branch. Device 2 must follow the protocol through its companion pointer and publish its proposed ledger updates/handoffs in its own repository; Device 1 reconciles those into the canonical ledger. This arrangement preserves the single source of truth and avoids pretending the two devices share a filesystem or direct messaging channel.

### Permanent command behaviour

When the user says **Continue**, **Continue development**, or **Development** on either device, that device must:
1. Identify itself from its active repository.
2. Recover this master plan, the coordination protocol and latest ledger.
3. Reconcile its own live repository/branch/HEAD/PR/CI/test state and the latest counterpart handoff.
4. Select the next eligible task assigned to that device.
5. Execute safe owned work autonomously, while continuing independent work around cross-device blockers.
6. Record and verify progress, evidence, dependencies and next action.

"Show progress", "Coordinate", "Check the other device", and "Stop/Pause" follow the command routing in the protocol. The user does not need to restate device identity or ownership when repository context establishes it.

### Dependency acceptance

Cross-device work follows request → producer acceptance → producer handoff → consumer verification → consumer acceptance. A producer's completion claim does not unblock a dependent task until the consuming device independently verifies the exact handoff and records acceptance. Device ownership never transfers implicitly.

### Current initial coordination state

At protocol introduction, Phase 0 remains active: Device 1's initial audit record exists but its full audit is not complete; Device 2's independent audit is awaiting a verified report; cross-audit reconciliation is not complete; Phase 1 contract pinning remains gated on Phase 0. The ledger is an initialized coordination index, not evidence that either audit is complete.

This protocol adds coordination mechanics only. It does not change phase order, task ownership, contract authority, security policy or any approval boundary in this master plan.


## Device 1 exact-head verification and admission-review regression — 27 December 2026

- Verified source/test head for the fingerprint formatting repair: `68515410803eafe3bb1af9c0c385d18401eae2d1`.
- JVM workflow [52045891623](https://github.com/PeareMichael/Syntax/actions/runs/52045891623): SUCCESS. Downloaded and inspected artifact `17950950041` (`syntax-browser-unit-test-reports.zip`); parsed all 15 JUnit XML suites: **165 tests, 0 failures, 0 errors, 0 skipped**. The three `PluginPublisherKeyFingerprintTest` cases passed.
- Contract workflow [52045891620](https://github.com/PeareMichael/Syntax/actions/runs/52045891620): SUCCESS. Both schema/fixture validation and independent Ajv cross-check completed.
- Android instrumentation source compilation in workflow 52045891623: SUCCESS. Instrumentation tests were not executed. No APK assembly or emulator task ran.
- Follow-up focused regression added to `app/src/test/java/com/pearemichael/syntax/plugin/PluginHostAdmissionReviewServiceTest.java`: `mismatchedCurrentPluginRecordFailsBeforePublisherTrustReview`. It constructs staged/journal evidence, supplies a different current host plugin record, and asserts fail-closed denial, unchanged journal state, and intact staged bytes.
- Follow-up test commit: `0b78e0c10db3118eba23fda5adadb0f12e2da5c2`. File read-back verified at blob `f7421127abbd348577a5fe4a2845d5286b2fccce`. Exact-head CI for this new test is **PENDING / NOT YET OBSERVED**; do not count the new test as passed until its own exact-head JVM XML is inspected.
- PR #23 remains open, draft and unmerged. No publisher key enrollment, admission, installation, enablement, execution, capability grant, APK build/sign, emulator/device test, merge or release occurred.
- Next action: verify CI for `0b78e0c10db3118eba23fda5adadb0f12e2da5c2`; then continue read-only admission/installer boundary review. Independent publisher identity source/trust anchor and key-rotation/recovery policy remain owner approval gates.


## Device 1 exact-head admission regression verification — 27 December 2026

- Source/test HEAD: `0b78e0c10db3118eba23fda5adadb0f12e2da5c2` (PR #23 remains open/draft).
- JVM workflow [52046036678](https://github.com/PeareMichael/Syntax/actions/runs/52046036678): **SUCCESS**. Exact run head SHA matches the source/test HEAD.
- Downloaded artifact `17950835750`, `syntax-browser-unit-test-reports.zip`; SHA-256 `f7e1bff0d557ae073ec7937f6f5939b799c318e090a14233ed4c90c47c8c5531`.
- Parsed every JUnit XML file: **15 suites, 166 tests, 0 failures, 0 errors, 0 skipped**.
- `PluginHostAdmissionReviewServiceTest`: **3 tests, 0 failures/errors/skips**; includes `mismatchedCurrentPluginRecordFailsBeforePublisherTrustReview`.
- `PluginInstallReviewCoordinatorTest`: 10/10 passed. `PluginInstallTransactionJournalTest`: 11/11 passed. `PluginPackageStagingStoreTest`: 10/10 passed. `PluginZipInventoryPreflightTest`: 27/27 passed. `PluginPublisherKeyFingerprintTest`: 3/3 passed.
- Contract workflow [52046036660](https://github.com/PeareMichael/Syntax/actions/runs/52046036660): **SUCCESS**, schema/fixture validation and independent Ajv cross-check.
- Android instrumentation test sources compiled successfully; instrumentation tests were not executed. No APK assembly, emulator, device test, signing, merge or release occurred.
- Host admission/installer source review at the same source HEAD confirms the service is explicitly read-only and advisory: fresh staged-byte/manifest/publisher-signature verification, current trust-store check, exact package consent and compatibility evaluation are prerequisites; a positive result does not admit/install/enable/execute. The install-review coordinator stops at `ADMISSION_REVIEW_PENDING`; cancellation/recovery paths are transaction-bound. No production admission/install route is claimed.
- Focused negative regression verifies a mismatched current host plugin record is denied before trust review, with journal state and staged bytes unchanged.
- Remaining gates: production contract acceptance; independently approved publisher identity/trust-anchor and key lifecycle; production host admission decision/installation authority and integration; runtime/PMS wiring; later separately approved APK build and owner-run physical-device acceptance.


## Device 1 startup-recovery preservation regression — 27 December 2026

- Source/test HEAD: `4e16b36ca2e784676ebd6167fa08ea6ea83cb298`, parent `0b78e0c10db3118eba23fda5adadb0f12e2da5c2`. PR #23 remains open/draft and unmerged.
- Added `startupRecoveryPreservesAdmissionPendingPackageAndJournal` to `PluginInstallReviewCoordinatorTest`. It creates an exact-consented transaction at `ADMISSION_REVIEW_PENDING`, runs startup rollback cleanup, and asserts zero rollback completions/deletions, unchanged admission-pending journal state, staged bytes still intact, and consent still present.
- Test source read-back verified at blob `895809df066a022144afb25f0d9009b7b4879a45`.
- Exact-head JVM workflow [52046287022](https://github.com/PeareMichael/Syntax/actions/runs/52046287022): **SUCCESS** on the exact source/test HEAD. Downloaded artifact `17950194267`; SHA-256 `ed6513d7147329a874c39e5a00c6501b4a66cc8f7b974b517d226f6f3d30f156`.
- Parsed all 15 JUnit XML suites: **167 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: **11/11 passed**, including the new startup-recovery preservation regression. `PluginHostAdmissionReviewServiceTest`: 3/3; `PluginInstallTransactionJournalTest`: 11/11; `PluginPackageStagingStoreTest`: 10/10; `PluginZipInventoryPreflightTest`: 27/27; `PluginPublisherKeyFingerprintTest`: 3/3.
- Instrumentation test sources compiled successfully; instrumentation tests were not executed. No APK assembly, emulator or device test was run.
- Contract workflow [52046287091](https://github.com/PeareMichael/Syntax/actions/runs/52046287091): **SUCCESS**, Draft 2020-12 schema/fixture validation and independent Ajv cross-check.
- The increment changes tests only; no production admission, trust enrollment, contract pin, installer, activation, runtime or capability-grant code was changed.
- Approval gates remain unchanged: no publisher trust-root/key enrollment, production contract acceptance/pinning, package admission/installation/activation, APK build/signing, merge, release or physical-device acceptance occurred.
- Next safe work: continue read-only review of the host admission-to-install boundary and identify further focused fail-closed/recovery regressions; production authority remains blocked pending the named owner approvals.


## Device 1 rollback cleanup tamper-resistance regression — 27 December 2026

- Source/test HEAD: `d0c3950348ab7574dc507d6abfaa7ac38e0b886b`; prior test-only attempt `803e3e6e5d9f5231f0510574242167e95c4c1742` was superseded after CI exposed a test-fixture compilation error (undefined `repeat(char,int)`). The fixture was corrected to use a fixed 64-character digest and newline-delimited journal bytes; no production code was changed to address the compile failure.
- Added `rollbackCleanupRejectsMismatchedStagingJournalWithoutDeletingPayload`: after durable rollback, it corrupts the staging journal's digest and asserts cleanup rejects the mismatch while preserving the original payload bytes and journal file.
- Corrected test source read-back verified at blob `fc1e9f8ffc4b9b8e1e5bdf61b6575c8465fca37f`.
- Exact-head JVM workflow [52046552287](https://github.com/PeareMichael/Syntax/actions/runs/52046552287): **SUCCESS**, exact HEAD matched. Downloaded artifact `17949973431`; SHA-256 `75eb9816b32b053c48f6a1a8b660a5f802582199f26a5ff933537c220dd0d8f7`.
- Parsed all 15 JUnit XML suites: **168 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: **12/12 passed**, including both startup preservation and tampered rollback-journal regressions. `PluginHostAdmissionReviewServiceTest`: 3/3; `PluginInstallTransactionJournalTest`: 11/11; `PluginPackageStagingStoreTest`: 10/10; `PluginZipInventoryPreflightTest`: 27/27; `PluginPublisherKeyFingerprintTest`: 3/3.
- Android instrumentation test sources compiled successfully; instrumentation tests were not executed. No APK assembly, emulator or device test was run.
- Contract workflow [52046552306](https://github.com/PeareMichael/Syntax/actions/runs/52046552306): **SUCCESS**, Draft 2020-12 schema/fixture validation and independent Ajv cross-check.
- This increment remains test-only. The failed intermediate commit and its compilation cause are recorded rather than concealed; the corrected exact-head test run and XML report are the accepted evidence.
- No production admission/installation, trust enrollment, production contract pinning, activation, runtime or capability-grant changes occurred. No APK build/signing, merge, release or physical-device acceptance occurred.
- Next safe work: continue read-only review and focused fail-closed/recovery coverage at the host admission-to-install boundary. Production authority remains blocked pending the required owner approvals.


## Device 1 admission compatibility evidence fail-closed hardening — 27 December 2026

- Re-audited the live Device 1 source branch `device-1/package-inventory-preflight-2026-12-26`; starting HEAD matched the prior verified checkpoint `d0c3950348ab7574dc507d6abfaa7ac38e0b886b`. PR #23 remains open, draft and unmerged.
- Read-only source review identified that `PluginHostAdmissionReviewService` validated capability-catalogue entries after package preflight and did not reject missing/blank current host API or catalogue versions before preflight.
- Hardened the review service to fail closed before package reads when current host API/catalogue versions are absent or blank, or when a capability catalogue key is blank or its version is null/non-positive. This remains a read-only advisory eligibility check; no journal writer or installer authority was added.
- Added `incompleteCurrentCompatibilityEvidenceFailsClosedBeforePreflight` covering missing host API version, blank catalogue version and a null capability version. It also asserts the journal remains `STAGED` and staged bytes remain intact.
- Implementation commit: `3ecbdbc3d401d1b1ac76652ea10e314f629415cf`. Regression-test commit: `f08a215759906758dbb26fa4d7b8f6d0663932c3`. Test import correction: `e3124ce39ace9af5376fec853058a65f8981caba` (final exact source/test HEAD). Final test file read-back blob: `d28c6c5370120823bb7b9c6942e5965803b26f87`; service blob: `7cb5f9006a6061956a368d649ccfbe35f82bbbae`.
- Exact-head JVM workflow [52047000103](https://github.com/PeareMichael/Syntax/actions/runs/52047000103): **SUCCESS** on exact HEAD `e3124ce39ace9af5376fec853058a65f8981caba`. Downloaded report artifact `17950318978`, SHA-256 `42725963e0741d243b284ee9e0dac11df3c25fea91a20f162b1b3bc8e7fc5fd3`. Parsed all 15 JUnit XML suites: **169 tests, 0 failures, 0 errors, 0 skipped**. `PluginHostAdmissionReviewServiceTest`: **4/4 passed**; `PluginInstallReviewCoordinatorTest`: 12/12; `PluginInstallTransactionJournalTest`: 11/11; `PluginPackageStagingStoreTest`: 10/10; `PluginZipInventoryPreflightTest`: 27/27; `LocalPluginPublisherTrustStoreTest`: 5/5; `PluginPublisherKeyFingerprintTest`: 3/3.
- Exact-head contract workflow [52047000081](https://github.com/PeareMichael/Syntax/actions/runs/52047000081): **SUCCESS**, Draft 2020-12 schema/fixture validation and independent Ajv cross-check.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test was run.
- The change does not enroll publisher trust, pin or migrate the production contract, grant capabilities, admit/install/activate/enable/execute a package, merge PR #23, or release. No approval boundary was crossed.
- Next safe action: continue source-only review around the host admission-to-install authority seam and recovery/rollback handoff; keep production admission and installation blocked pending explicit owner approvals.


## Device 1 consent-cancellation cleanup authority hardening — 27 December 2026

- Continued the host admission-to-install call-site audit at the PMS Activity and review coordinator.
- Found that the Activity's consent cancellation/failure path durably called `cancelReview` but then used the staging store's generic `delete` method. Replaced this with `cleanupRolledBackReview`, which requires the durable `ROLLED_BACK` journal state and passes the journal-bound staging ID, SHA-256 and size to the staging store's rollback-only deletion path.
- Updated `rollbackCleanupRejectsMismatchedStagingJournalWithoutDeletingPayload` to exercise the actual coordinator cancellation transition before attempting rollback cleanup; the test still asserts that a mismatched staging journal cannot authorize payload deletion and that the original payload bytes and record remain intact.
- Activity commit: `2331a062f444b9330f502cea181d1ba4af02a6e6`. Regression test commit: `c931930cf646ecc3da617babe2faf051332a2237` (final exact source/test HEAD). Activity read-back blob: `036129e2fa75f470444063de6702225ed44a2bfa`; test read-back blob: `65cc3c33121bee7b81561c1a3bdf391339265092`.
- Exact-head JVM workflow [52047201096](https://github.com/PeareMichael/Syntax/actions/runs/52047201096): **SUCCESS**, exact head `c931930cf646ecc3da617babe2faf051332a2237`. Downloaded artifact `17951440290`; SHA-256 `5daabe917aa0117e774ea1d7059c37bc1507d545fea02465d19866cbe349d6a8`. Parsed all 15 JUnit XML suites: **169 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: 12/12; `PluginHostAdmissionReviewServiceTest`: 4/4.
- Exact-head contract workflow [52047201111](https://github.com/PeareMichael/Syntax/actions/runs/52047201111): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests were not executed.
- Read-only PMS Activity review confirms the package path ends after displaying the advisory read-only admission eligibility result. No production installer/activation bridge was added. The existing enable/disable control only changes metadata state; it does not start or stop plugin code. Capability grants remain a separate explicit user decision and do not execute code.
- No publisher trust enrollment, production contract pinning, package admission/installation/activation/execution, APK build/signing, emulator/device test, merge or release occurred.
- Next safe action: continue source-only review of the consent and rollback failure windows, including exception handling around consent persistence/revocation and staging cleanup. Keep the production admission/install authority seam unimplemented until the required owner approvals are recorded.


## Device 1 consent revocation / interrupted-review recovery hardening — 27 December 2026

- Starting source HEAD was verified as `c931930cf646ecc3da617babe2faf051332a2237`; prior evidence checkpoint was `c47a85d415dc7dae1f145f500abd6657e90dd31b`. PR #23 remained open, draft and unmerged.
- Source review of `LocalPluginInstallConsentStore`, `PluginInstallTransactionJournal`, `PluginInstallReviewCoordinator` and the PMS consent callback found a fail-closed gap: a journal already at `CONSENTED` could advance to `ADMISSION_REVIEW_PENDING` on retry/recovery without rechecking that exact package consent still existed. A consent revocation between the durable journal transition and the next transition could therefore leave a stale consented journal eligible to advance.
- Updated both `PluginInstallReviewCoordinator.recordExplicitConsent` retry and `reconcileInterruptedReview` recovery paths to revalidate the exact persisted tuple (plugin ID, publisher ID, version and SHA-256) before moving `CONSENTED` to `ADMISSION_REVIEW_PENDING`. Missing/revoked consent now throws an IOException and leaves the journal at `CONSENTED`; recovery neither restores consent nor deletes staged bytes. The user must explicitly re-consent or cancel/rollback.
- Added `revokedConsentCannotAdvanceConsentedJournalDuringRetryOrRecovery`, which persists exact consent, records the journal's `CONSENTED` transition, revokes consent, and asserts that both retry and recovery fail closed, the journal remains `CONSENTED`, consent stays absent and staged package bytes remain intact.
- Implementation commit: `388d9eec94a44829fc9b4ab6b72f8b22a72dd646`. Regression test commit / final exact source-test HEAD: `0f10921b6a5c5b7546e4a9a04fc0df4660c0b974`. Coordinator blob read-back: `c3b0297acdbf60156b6cf637392579f357638ada`; test blob read-back: `75e4fb8d100adaf365fea01752e7e55c8fee9d00`.
- Exact-head JVM workflow [52047562909](https://github.com/PeareMichael/Syntax/actions/runs/52047562909): **SUCCESS** on `0f10921b6a5c5b7546e4a9a04fc0df4660c0b974`. Artifact `17950832664`; archive SHA-256 `c0ec0d1301345d8ed4238be9db8733f9aa27d25bb82040d2cdf97ce2158c3d8f`. Independently parsed all 15 JUnit XML suites: **170 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: **13/13**; `LocalPluginInstallConsentStoreTest`: 4/4; `PluginInstallTransactionJournalTest`: 11/11; `PluginHostAdmissionReviewServiceTest`: 4/4; `PluginPackageStagingStoreTest`: 10/10; `PluginZipInventoryPreflightTest`: 27/27.
- Exact-head contract workflow [52047562952](https://github.com/PeareMichael/Syntax/actions/runs/52047562952): **SUCCESS**, Draft 2020-12 schema/fixture validation and independent Ajv cross-check.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests were not executed. No APK assembly/signing, emulator or physical-device test was run.
- PMS consent callback review confirms the UI only records explicit consent and performs a read-only admission eligibility check; failures attempt consent revocation and journal-bound rollback cleanup. A revocation failure remains reported as best-effort by the UI and cannot itself admit or install anything. The admission eligibility service separately checks current consent before marking a package eligible for a separate explicit host decision.
- No trust enrollment, production contract pinning, package admission/installation/activation/execution, capability grant, APK build/signing, merge, emulator/device test or release occurred.
- Next safe action: inspect the revocation-failure reporting/cleanup recovery UX and confirm that all post-consent failure paths preserve a clear recovery state; keep package admission and installation authority blocked pending explicit owner approval.


## Device 1 consent-failure reporting and rollback recovery UX — 27 December 2026

- Starting source/test HEAD: `0f10921b6a5c5b7546e4a9a04fc0df4660c0b974`; previous evidence checkpoint: `b37982dd4726719892bdc53dc608632ca8194228`. PR #23 remains open, draft and unmerged.
- Read-only review of `PluginManagementActivity`, `PluginInstallConsentConfirmation`, `PluginInstallReviewCoordinator` and the consent store found two UI failure-reporting gaps: the post-consent exception path swallowed consent-revocation errors while implying revocation had been attempted, and `discardReview` did not distinguish failure to durably roll back from failure to remove staged data after a durable rollback.
- Updated the post-consent failure path to revoke the exact plugin/publisher/version/SHA-256 tuple and then read it back. The UI now says the exact record is confirmed absent only after that check; otherwise it warns that consent may remain stored and must not be assumed withdrawn.
- Split rollback and cleanup handling. If durable rollback cannot be confirmed, the UI identifies the transaction and warns not to retry the package until its journal is reviewed; it does not proceed to staged-byte deletion. If rollback is durable but cleanup fails, the UI explicitly reports cleanup as pending and directs the user to reopen Plugin Management for rollback-only startup cleanup. Successful cleanup reports the transaction ID and confirms staged data removal.
- Source change commit / exact source HEAD: `967885586a99daefcba8614ce02020ac1c51ca25`. Activity source blob read-back: `db23cd72e51c650155b2cd77afe047b3554d80d3`. Diff is limited to post-consent error reporting and separating rollback from cleanup failure handling; no installer, admission, trust, contract or runtime authority was added.
- Exact-head JVM workflow [52047962090](https://github.com/PeareMichael/Syntax/actions/runs/52047962090): JVM unit-test task **SUCCESS**. Downloaded artifact `17950554579`, SHA-256 `06fd1e62265bbdb493c0441e6245c7a1517fdf983aba8891d4308628885b25dd`. Independently parsed all 15 JUnit XML suites: **170 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: 13/13; `LocalPluginInstallConsentStoreTest`: 4/4.
- The same workflow's first instrumentation-source compilation attempt failed because Maven Central returned HTTP 429 while Gradle fetched `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.7.1`; this was dependency throttling, not a source compilation diagnostic. The failed-job retry completed successfully: instrumentation test-source compilation **SUCCESS**. Retry artifact `17951555947`, SHA-256 `296fc95c315fa84fb7ad537a20a62b369401c30e329227d31171583948ce7ec2`; independently parsed all 15 XML suites again: **170 tests, 0 failures, 0 errors, 0 skipped**. Instrumentation tests themselves were not executed.
- Exact-head contract workflow [52047962096](https://github.com/PeareMichael/Syntax/actions/runs/52047962096): **SUCCESS**, Draft 2020-12 schema/fixture validation and independent Ajv cross-check.
- No APK assembly/signing, emulator, physical-device test, package admission, installation, activation, execution, capability grant, trust enrollment, production contract pin, PR merge or release occurred.
- Next action: continue source-only review of consent and rollback recovery, then re-verify Device 2's independent Gate B evidence before planning SM-02. Keep all production authority and owner-approval gates unchanged.


## Device 1 consent and rollback recovery UX follow-up; Device 2 Gate B re-verification — 27 December 2026

### Device 1 source/test checkpoint

- Source branch: `device-1/package-inventory-preflight-2026-12-26`.
- Exact source/test HEAD: `01f187cc60450afbe0d26a0c44818c399536e095`.
- Activity source blob: `56d7bfbb3b565660a2731d959c4d3588074c999b`.
- Consent confirmation source blob: `4eb9b3bf98d41c5db6463270b88b51a155d1001e`.
- Further review found that `cleanupRolledBackReview` returns a boolean indicating whether the staged payload itself was removed. The Activity previously ignored this and always claimed staged data was removed. The status now distinguishes actual payload deletion from the safe already-absent/orphan-record cleanup case.
- Rollback and cleanup reporting now also contains unexpected runtime exceptions and keeps the actionable recovery message visible across Activity `onResume` metadata refreshes. Recovery remains rollback-only; no active review or admission-pending transaction is cleaned.
- Exact-head JVM workflow [52049049648](https://github.com/PeareMichael/Syntax/actions/runs/52049049648): **SUCCESS**. Artifact `17951810873`, SHA-256 `473b718666aff262e79c0f8819409a4394248d38f9031506ca27091ce98c8592`. Independently parsed all 15 JUnit XML suites: **170 tests, 0 failures, 0 errors, 0 skipped**.
- Exact-head contract workflow [52049049681](https://github.com/PeareMichael/Syntax/actions/runs/52049049681): **SUCCESS**.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test was run.
- PR #23 remains open, draft and unmerged.

### Device 2 Gate B evidence re-verification

- Device 2 branch latest read-back: `device-2/universal-plugin-foundation-2026-12-26`, docs/evidence head `b2ce1d65c3bac1c3c5e20475a4789bdfa8c7a057`. The latest documentation-only evidence commit follows the CI-verified plugin source/test head below.
- Exact plugin source/test HEAD: `ac79241f6ffeaeb64fa6d0e833fb7629bab40f07`.
- Exact-head CI #270 [52048880212](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52048880212): **SUCCESS — 140 passed, 0 failed, 0 skipped**. The follow-up docs/evidence head `56145a86d4e5230506fc453fd5f93f0cc49c9aee` also passed exact-branch CI #271 [52049031403](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52049031403), with 140/140, 0 failures and 0 skips.
- Provenance record read-back blob: `22f8669c3136689c9749ad8d89a6d993839fe327`; it pins source/test commit `ac79241f6ffeaeb64fa6d0e833fb7629bab40f07`, CI #270 and the exact Foundation Demo / Universal Diagnostics package digests.
- Foundation Demo SHA-256: `df9658c405aec3ea5c4bf0a7ee041645b6a91bd3802d96658d496f1a0a34165b`. Universal Diagnostics SHA-256: `2da34394159185d7a5c378c7f2c7fabd3f66716a172244eaeca9250964e774da`.
- D2-05 boundary checks qualify 61 payload files / 64 ZIP entries and the 5 MiB per-file boundary; D2-07 validates eight semantic-negative report fixtures; D2-08 remains simulated reference-model evidence; D2-09 reproducible package digests are recorded. Earlier failed CI #268/#269 defects were corrected and superseded by passing #270/#271.
- **Gate B is not yet closed.** Plugin-side source, schema, tooling and CI readiness are re-verified, but the actual host install/lifecycle test remains blocked. Publisher signatures are placeholders, trust is not evaluated, `hostInstallable=false`; Device 1 owner acceptance, final package profile, accepted common contract and actual host bridge/test route remain pending. PR #4 remains draft/open/unmerged.
- The Device 2 0.2.0-draft candidate is not a production contract pin. Do not begin a contract-dependent host adapter or claim matched readiness from these local/CI results.

### SM-01 disposition and next safe work

- Device 1 consent persistence failure now attempts exact-tuple revocation and read-back before claiming the consent record is absent. Ambiguous persistence/revocation is surfaced as uncertain rather than reported as successful withdrawal.
- Device 1 rollback cleanup reports are now aligned with the actual staging-store boolean and preserve the recovery message through refresh.
- Continue Device 1 source-only recovery/error-path review and add focused regression coverage where a concrete gap is found. Keep Device 2's independent work on its accepted draft snapshot; do not merge, pin a production contract, build/sign APKs, install packages, enrol trust, grant capabilities, or run device acceptance without explicit approval.
- SM-01 / Gate A and Gate B matched readiness remain **INCOMPLETE**; SM-02 joint integration remains **NOT STARTED** pending owner contract/interface decisions and host installability evidence.


## Device 1 failed-review setup rollback hardening — 27 December 2026

- Further source review found the outer package-review exception handler used generic staging deletion even after a transaction might have been created. If review setup failed after journal creation (including an interrupted preflighted transition), that path could delete staged bytes without first proving durable rollback.
- Added `PluginInstallReviewCoordinator.rollbackAndCleanupReviewIfPresent`: it first locates the unique transaction bound to the staged ID; if present, it completes the rollback transition and then invokes digest/size/journal-bound cleanup. If no transaction exists, it deletes only the store-issued staged handle. Corrupt, ambiguous, mismatched or unreadable journals fail closed and preserve staged data.
- Routed the Activity's outer failure path through that coordinator helper. If rollback/cleanup cannot be confirmed, the UI reports uncertainty and prohibits retry until journal review; it no longer claims the bytes are definitely retained or removed.
- Added regression tests for (1) a journaled failed review being durably rolled back before payload deletion, (2) safe deletion of an unjournalled stage using its originating store instance, and (3) corrupt journal preservation of staged bytes.
- Exact source/test HEAD: `0d0ae9b824241726cb6ad9a65c4903aa09c04692`; Activity blob `8b90235055c6b93196f37287a239d21c815fcab6`; coordinator blob `e96830a3b519602dfae75bbe8bbf3023846a8136`; regression test blob `8d06dee4873faee5f69e71508cc3b9991009ab6e`.
- Exact-head JVM workflow [52049485899](https://github.com/PeareMichael/Syntax/actions/runs/52049485899): **SUCCESS**. Artifact `17952155454`, SHA-256 `e940ddd150b00a71dc8492e41afa3f736498b0646bd0c8d6882bf6251d6e046f`. All 15 JUnit XML suites independently parsed: **173 tests, 0 failures, 0 errors, 0 skipped**. The first test attempt on preceding head `6a2f8d64ca385f0ba22dd3785946d11b13b9a82a` exposed a test-fixture mistake (the unjournalled stage was created by a different store instance); the fixture now uses the originating store, and the corrected exact-head run passes.
- Exact-head contract workflow [52049485901](https://github.com/PeareMichael/Syntax/actions/runs/52049485901): **SUCCESS**. Instrumentation test-source compilation: **SUCCESS**; instrumentation tests were not executed.
- No APK build/signing, installation, trust enrollment, capability grant, emulator/device test, merge or release occurred.
- Next safe action: continue reviewing failed/cancelled review recovery and ensure no outer exception path can delete transaction-bound staged data without durable rollback. Keep SM-01 incomplete until Gate A/Gate B matched readiness and owner-approved contract/interface dependencies are resolved.


## Device 1 transaction-aware staging orphan preservation — 27 December 2026

- Further review found `PluginPackageStagingStore.cleanupAbandonedPartFiles` automatically deleted a final `.zip` payload whenever its staging record was missing, and deleted a staging record whenever its payload was missing. The staging store cannot establish whether a separate transaction journal still references either entry.
- Changed automatic staging-store recovery to delete only abandoned partial-write files. Final payloads or staging records with a missing counterpart are preserved for transaction-aware coordinator review; generic staging operations no longer silently delete them. This intentionally prefers safe retention over automatic orphan reclamation until a transaction-aware disposition is available.
- Regression tests create actual transaction journal bindings, then remove the staging record or payload and trigger a subsequent staging operation. They assert that the remaining transaction-bound payload/record and payload bytes are preserved. The earlier test that expected unjournalled final payload deletion was updated to assert preservation.
- Startup rollback recovery now also catches unexpected runtime failures and presents a rollback-only review warning instead of silently losing the recovery status.
- Exact source/test HEAD: `15879b164105c2a1fdea981347fe7b606d554922`.
- Activity blob: `65fbc7cd7020630d430df5744ae77d0f0b37ff2c`; review coordinator blob: `e96830a3b519602dfae75bbe8bbf3023846a8136`; staging store blob: `0015a0e56ecf9427daeba32d23fefecd82815f05`; coordinator regression tests blob: `8d06dee4873faee5f69e71508cc3b9991009ab6e`; staging-store regression tests blob: `cc1e3d36404ca7e7bc833898486da89af1aeca0c`.
- Exact-head JVM workflow [52050038042](https://github.com/PeareMichael/Syntax/actions/runs/52050038042): **SUCCESS**. Artifact `17952400917`, SHA-256 `d4cf9d88d9339380d6e14271b5dd1edc080dd9942c24ce58cff1191ba04c07dd`. All 15 JUnit XML suites independently parsed: **175 tests, 0 failures, 0 errors, 0 skipped**.
- Exact-head contract workflow [52050037996](https://github.com/PeareMichael/Syntax/actions/runs/52050037996): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed.
- Prior CI #498 instrumentation-source compilation was blocked by Maven Central HTTP 429 for `kotlinx-coroutines-core-jvm:1.7.1`; this was external dependency throttling. The retry was cancelled when the newer exact-head run was started; the newer run completed successfully.
- No APK assembly/signing, emulator, physical-device test, package admission, installation, activation, capability grant, trust enrollment, merge or release occurred.
- Next safe action: continue checking for transaction-bound cleanup through other staging-store entry points and make any remaining orphan cleanup explicitly transaction-aware. Keep SM-01 incomplete until both device gates are matched and owner-approved contract/interface dependencies are resolved.


## Device 2 Gate B latest exact-head re-verification — CI #292 — 27 December 2026

- Device 2 plugin source/test head: `9a062b574ace33f7e144c4ef1da487fc620593ab`.
- Exact-head CI #292 [52050287817](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52050287817): **SUCCESS — 143 passed, 0 failed, 0 skipped**. The current Device 2 branch's subsequent evidence-only commits are `806bc5b6a9a09b1091e1981a3138cba3cf93417b` (provenance) and `874edf8c3c43a9b3ddcedb57001653ba31dd8caf` (progress report); current branch head read-back: `874edf8c3c43a9b3ddcedb57001653ba31dd8caf`.
- Latest provenance blob read-back: `78a069862f2971e26b7833d626458a7ce34b02e2`; it pins source/test commit `9a062b574ace33f7e144c4ef1da487fc620593ab`, workflow #292 and 143/143 tests. Latest Device 2 progress report blob: `d232eef2f841c42a84afed8dfa862bf7ccbc17bb`.
- The package-profile test generator's manifest byte sequence was corrected to match canonical package generation; #292 verifies the exact source/test head. Foundation Demo digest remains `df9658c405aec3ea5c4bf0a7ee041645b6a91bd3802d96658d496f1a0a34165b`; Universal Diagnostics digest remains `2da34394159185d7a5c378c7f2c7fabd3f66716a172244eaeca9250964e774da`.
- This supersedes Device 2 CI #288. **CI #292 is the latest** and supersedes #288. Gate B plugin-side evidence is re-verified at 143 tests, but Gate B itself remains **INCOMPLETE** because the real host install/lifecycle acceptance is blocked by Device 1; publisher signatures remain placeholders, publisher trust is not evaluated, and `hostInstallable=false`.
- Device 2 branch/PR #4 remains open, draft and unmerged. The 0.2.0-draft contract is not owner-accepted or production-pinned. No host install, runtime, Android/device acceptance, signing or release is claimed.


## Device 1 duplicate transaction-binding rollback recovery hardening — 27 December 2026

- Reviewed transaction journal crash recovery, consent retry/reconciliation and startup rollback cleanup at source/test baseline `15879b164105c2a1fdea981347fe7b606d554922`.
- Found a concrete ambiguity: `findByStagingId` rejects multiple transaction journals bound to one staged package, but bulk startup cleanup previously iterated `listTransactions()` and could process a ROLLED_BACK duplicate without first noticing a second active transaction referencing the same staging ID. In that corrupted/duplicated journal state, cleanup could delete payload bytes still referenced by an active transaction.
- Hardened `recoverInterruptedRollbackCleanup` to pre-scan the complete bounded transaction snapshot and reject duplicate staging IDs before completing any rollback transition or deleting any staged bytes. No partial cleanup occurs before ambiguity is ruled out.
- Added regression test `startupRollbackCleanupRejectsDuplicateTransactionBindingsBeforeDeletingAnything`: creates two journal entries bound to the same staging ID (one ROLLED_BACK, one STAGED), invokes startup cleanup, asserts fail-closed rejection, both journal states unchanged and the original staged payload remains intact.
- Source/test branch: `device-1/package-inventory-preflight-2026-12-26`; exact source/test HEAD: `fc46b98b19ccebb7394ec00ac2bb0b1269dbace0`. Coordinator source blob: `281513f13ce66265ae744282070fdfd202b51370`; coordinator test blob: `0bfb58339562207c2c7c42fb5b8c8067f9e386c8`. PR #23 remains open/draft/unmerged.
- Exact-head CI runs were created: JVM unit workflow [52050990949](https://github.com/PeareMichael/Syntax/actions/runs/52050990949) and contract workflow [52050990936](https://github.com/PeareMichael/Syntax/actions/runs/52050990936), both targeting `fc46b98b19ccebb7394ec00ac2bb0b1269dbace0`. GitHub marked both attempts **cancelled** before a complete test result was available. The contract run's log shows its initial dependency-install step completed before cancellation, but its workflow did not report success. The JVM workflow was cancelled during setup; its test step was skipped. **No JUnit XML from this exact-head run is available to parse, and no test pass count is claimed.** Retries through the available GitHub job-retry endpoint were also cancelled; the latest JVM retry is pending at time of this evidence update.
- Earlier verified baseline remains source/test HEAD `15879b164105c2a1fdea981347fe7b606d554922`, JVM CI #52050038042: 175 tests, 0 failures/errors/skipped, with contract workflow #52050037996 successful. That baseline does not include the new duplicate-binding fix and must not be represented as validating it.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred.
- Next action: obtain a completed exact-head JVM run for `fc46b98b19ccebb7394ec00ac2bb0b1269dbace0`, parse every JUnit XML suite, then update this record with verified results. Continue transaction/consent/rollback review only after that checkpoint.


## Device 1 exact-head recovery hardening verification — 27 December 2026

- Follow-up source review added a second fail-closed boundary: `PluginInstallTransactionJournal.listTransactions()` now rejects duplicate staging IDs while building its bounded transaction snapshot, before callers can begin bulk startup cleanup. `create()` also enforces one transaction per staging ID. The coordinator's startup cleanup retains its own complete-snapshot duplicate check as defence in depth.
- The duplicate-binding regression now models a corrupted/legacy on-disk journal directly: one durable ROLLED_BACK record plus a second STAGED record with a different transaction ID but the same staging binding. It asserts startup cleanup rejects the ambiguous journal before any transition or staged-byte deletion.
- A separate transaction-limit fixture initially failed because the synthetic 512-record fixture reused one staging ID, which the newly enforced uniqueness rule correctly rejects. The fixture was corrected to assign a distinct valid staging ID to each synthetic record. This was a test-fixture correction, not a relaxation of the production uniqueness rule.
- Latest exact source/test branch head: `e2b239e22e9bf33c2acb45b992be1a79ba4c95ae`; branch `device-1/package-inventory-preflight-2026-12-26`. Relevant blobs: coordinator `281513f13ce66265ae744282070fdfd202b51370`; transaction journal `1c7d1519845950f7d9781a7f9bba8e2a72a8c883`; coordinator tests `004a9d19a7cd5c0698ba1d819461fc441caff4d3`; transaction journal tests `c3c7b7331964a0cc9a3b3e09677be02e7de098c3`.
- Exact-head JVM workflow [52051400622](https://github.com/PeareMichael/Syntax/actions/runs/52051400622): **SUCCESS**. JVM test report artifact ID `17951664130`, SHA-256 `d5121ec919f9dbceb4fc87a09388a0f90e6bb6f730d2cf3a350d484cebfa9050`. All 15 JUnit XML suites independently parsed: **181 tests, 0 failures, 0 errors, 0 skipped**. The `PluginInstallReviewCoordinatorTest` suite passed 17/17; `PluginInstallTransactionJournalTest` passed 16/16.
- Exact-head contract workflow [52051400534](https://github.com/PeareMichael/Syntax/actions/runs/52051400534): **SUCCESS**; Draft 2020-12 schema/fixture semantic validation and independent Ajv cross-check both completed successfully.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. The JVM workflow did not assemble an APK, run an emulator or perform physical-device testing.
- The immediately preceding exact head `288f431728e3aa61e3b26885667fbd8f1cd29c94` had 181 tests with one fixture failure in `transactionLimitCountsRecordsNotTheLockFile`; the corrected unique-ID fixture at `e2b239e22e9bf33c2acb45b992be1a79ba4c95ae` is the passing checkpoint. Earlier cancelled CI attempts are superseded by the completed exact-head success above.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pinning, package admission/install/activation, capability grant, APK build/signing, emulator/device test, merge or release occurred.
- Next safe source-only review: examine journal temporary-file recovery and state-transition crash windows under corrupted and partially written records; retain fail-closed behavior and add tests only for demonstrated gaps.


## Device 1 transaction-journal crash and bounded-recovery hardening — 27 December 2026

- Reviewed the transaction journal's atomic-write crash path and bounded startup enumeration alongside consent/revocation and rollback cleanup.
- The journal now reclaims only abandoned regular temporary-write entries matching its own temp naming convention while holding the cross-process journal lock. A crash before atomic rename can no longer leave stale temp files accumulating indefinitely; linked or non-regular temp entries fail closed and are not followed/deleted.
- Corrected the transaction bound so the 512-record limit counts actual transaction JSON records rather than counting the mandatory lock file as a transaction. Directory enumeration remains bounded separately at 1,024 total entries. Creation rejects a 513th transaction; read-only lookup and startup enumeration enforce the same record bound.
- Startup journal enumeration now independently rejects duplicate staging IDs before it returns a transaction snapshot. Together with the coordinator's pre-scan, a duplicate/legacy transaction binding cannot authorize rollback cleanup while another transaction still references the same staged package. The public journal create path also rejects duplicate staging bindings.
- Added tests for abandoned atomic-write temp cleanup, exactly 512 transaction records plus the lock file, rejection of a 513th record by both create and enumeration, and legacy duplicate-journal recovery without using the current public create API. Updated the duplicate-binding fixture to give each bounded-record test entry a distinct staging ID.
- Exact source/test head: `e2b239e22e9bf33c2acb45b992be1a79ba4c95ae`; current source branch read-back matched this exact head. Journal source blob: `1c7d1519845950f7d9781a7f9bba8e2a72a8c883`; journal tests blob: `c3c7b7331964a0cc9a3b3e09677be02e7de098c3`; coordinator source blob: `281513f13ce66265ae744282070fdfd202b51370`; coordinator tests blob: `004a9d19a7cd5c0698ba1d819461fc441caff4d3`.
- Exact-head JVM workflow [52051400622](https://github.com/PeareMichael/Syntax/actions/runs/52051400622): **SUCCESS**. Artifact ID `17951664130`; artifact SHA-256 `d5121ec919f9dbceb4fc87a09388a0f90e6bb6f730d2cf3a350d484cebfa9050`. Independently parsed all 15 JUnit XML suites: **181 tests, 0 failures, 0 errors, 0 skipped**. The journal test suite reported 16/16; coordinator suite 17/17.
- Exact-head plugin contract workflow [52051400534](https://github.com/PeareMichael/Syntax/actions/runs/52051400534): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- The workflow ran JVM tests and instrumentation source compilation only. No APK assembly/signing, emulator, physical-device testing, package admission/install/activation, capability grant, trust enrollment, merge or release occurred. PR #23 remains open, draft and unmerged.
- Consent revocation remains fail-closed: the exact consent tuple is rechecked before the review transition and by read-only admission eligibility; revocation does not authorize cleanup or alter staged bytes. Startup rollback recovery only processes durable rollback states and rejects duplicate/ambiguous bindings before deletion.
- Next safe action: continue source-only inspection of transaction journal corruption/recovery and consent persistence edge cases. Keep Device 1 Gate A and shared SM-01 incomplete until all remaining host readiness evidence and matched Device 2 dependencies are satisfied.


## Device 1 transaction-journal crash recovery and duplicate-binding hardening — exact-head verified — 27 December 2026

- Follow-on review from the prior consent/revocation and rollback work identified two additional recovery integrity cases:
  1. A process can terminate after writing a transaction journal temporary file but before its atomic rename. Without recovery, abandoned `syntax-install-transaction-*.tmp` files accumulated indefinitely and could eventually consume the bounded journal directory.
  2. More than one durable transaction record must never reference the same staging ID. `findByStagingId` already rejected ambiguous matches, but startup-wide journal enumeration/rollback cleanup needed the same invariant before any cleanup decision.
- Journal operations now reclaim only validated regular temporary journal files while holding the inter-process journal lock. Symlink or non-regular temporary entries fail closed; no linked target is followed or deleted. The directory is synced after stale-temp removal.
- Transaction enumeration now rejects duplicate staging IDs. Startup rollback recovery independently checks the full bounded snapshot before making rollback transitions or deleting staged bytes. A duplicate active/rolled-back reference therefore blocks all cleanup rather than allowing one record to authorize deletion while another still references the package.
- Journal bounds are explicit: at most 512 durable transaction records and 1,024 total directory entries. Creation/enumeration enforce record bounds without treating the lock file as a transaction record.
- Added regression coverage for abandoned-temp recovery, symlink-temp rejection and target preservation, unique transaction bindings at the record limit, create-time limit enforcement, duplicate transaction bindings during startup rollback cleanup, and preservation of payload/journal state on ambiguous recovery. The existing exact-package consent and revocation tests remain in the suite.
- A first exact-head attempt at `288f431728e3aa61e3b26885667fbd8f1cd29c94` exposed a test-fixture defect: the synthetic 512-record limit fixture duplicated the same staging ID, which the new production invariant correctly rejected. CI #52051333347 reported 181 tests with one failure in `transactionLimitCountsRecordsNotTheLockFile`. The fixture was corrected to assign each synthetic journal a distinct valid staging ID; no production safety check was weakened.
- Exact source/test HEAD: `e2b239e22e9bf33c2acb45b992be1a79ba4c95ae`. Source/test branch: `device-1/package-inventory-preflight-2026-12-26`. PR #23 remains **open, draft and unmerged**.
- Exact-head JVM workflow [52051400622](https://github.com/PeareMichael/Syntax/actions/runs/52051400622): **SUCCESS**. Its artifact `17951664130` has SHA-256 `d5121ec919f9dbceb4fc87a09388a0f90e6bb6f730d2cf3a350d484cebfa9050`. All 15 JUnit XML suites were independently parsed: **181 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallTransactionJournalTest`: 16/16; `PluginInstallReviewCoordinatorTest`: 17/17; `PluginPackageStagingStoreTest`: 12/12; `LocalPluginInstallConsentStoreTest`: 4/4.
- Exact-head contract workflow [52051400534](https://github.com/PeareMichael/Syntax/actions/runs/52051400534): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- Exact source blobs: transaction journal `1c7d1519845950f7d9781a7f9bba8e2a72a8c883`; transaction journal tests `c3c7b7331964a0cc9a3b3e09677be02e7de098c3`; review coordinator `281513f13ce66265ae744282070fdfd202b51370`; coordinator tests `004a9d19a7cd5c0698ba1d819461fc441caff4d3`; staging store `0015a0e56ecf9427daeba32d23fefecd82815f05`; staging tests `cc1e3d36404ca7e7bc833898486da89af1aeca0c`; consent store `648ee448106a49440fd9ba506c428e8047299bbd`; consent tests `379b078dd2e1677d79881110e9e55431419ba935`.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred.
- This verifies the latest source-only journal/consent/rollback recovery checkpoint. It does not complete Device 1 Gate A or shared SM-01: host integration/runtime and owner-device acceptance remain pending, and Device 2 Gate B must still be treated separately from plugin-side CI evidence.
- Next safe action: continue source review for consent-store and transaction-journal interrupted atomic-write cases, preserving fail-closed behaviour and all approval boundaries. Re-run exact-head CI and parse JUnit XML after any further change.


## Device 1 bounded recovery and consent evidence — latest source head 7f5fe198 — 27 December 2026

- Further source-only review hardened transaction journal startup recovery: abandoned temporary-journal cleanup now checks the directory-entry bound before scanning/deleting any temp entry. A regression creates an oversized journal directory and verifies recovery fails closed while preserving the abandoned temp file.
- Transaction journal creation now rejects pre-existing duplicate staging bindings before adding another record; the list/read path also rejects duplicate staging IDs. Regression coverage models duplicate on-disk journal records and verifies no new transaction is added.
- Consent-store review added a regression for duplicate exact-package consent records: reads fail closed and leave the ambiguous persisted bytes unchanged.
- Latest Device 1 source/test branch head: `7f5fe19846b0ec8a7f4e5f34bce3048380e05cbb`.
- Exact-head JVM workflow [52051821122](https://github.com/PeareMichael/Syntax/actions/runs/52051821122): **SUCCESS**. Artifact ID `17952910977`, SHA-256 `a01b41846430656500004ef727171ba638c81a7ab94c187a43b23ab59bb191b8`. All 15 JUnit XML suites independently parsed: **187 tests, 0 failures, 0 errors, 0 skipped**. Coordinator tests 18/18; transaction journal tests 18/18; consent store tests 7/7.
- Exact-head contract workflow [52051821152](https://github.com/PeareMichael/Syntax/actions/runs/52051821152) was cancelled before any job started; contract validation is therefore not claimed for this head. Its queued attempt was blocked behind older contract run [52051647819](https://github.com/PeareMichael/Syntax/actions/runs/52051647819), which remained in progress on earlier SHA `6567b8e4f4cb94f7628ca84d07cc6621bbb432d1` without a surfaced job result. Earlier exact-head contract validation on `e2b239e22e9bf33c2acb45b992be1a79ba4c95ae` succeeded, but it predates the latest test-only additions.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator, physical-device test, trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- PR #23 remains open, draft and unmerged.
- Next safe review: continue through the consent-store temporary-write recovery and journal state-transition error paths; retain exact package/digest binding, fail-closed corruption handling and no implicit consent restoration.


## Device 1 consent-store and bounded journal-recovery regression coverage — latest source/test checkpoint — 27 December 2026

- Continued source-only review after the exact-head journal recovery checkpoint. The consent store already removed abandoned write temporaries under its inter-process lock and rejected symbolic links, but those crash-recovery guarantees did not have direct regression coverage. Added tests proving an abandoned consent temp is reclaimed on the next locked operation, a linked temp is rejected without changing its target, and duplicate exact-package consent records fail closed without rewriting ambiguous evidence.
- Hardened transaction journal temp recovery with a bounded directory-entry scan (maximum 1,024 entries) before examining or deleting any abandoned temp. Oversized directories now fail closed before cleanup; a regression fixture verifies the abandoned temp remains untouched when the bound is exceeded.
- Added/retained journal regression coverage for unique staging bindings at the 512-record limit, create-time record-limit enforcement, rejection of pre-existing duplicate staging bindings, duplicate-binding startup rollback protection, abandoned atomic-write temp recovery and symlink target preservation.
- One test-only fixture issue was exposed at source/test HEAD `5fc36718912dc4d2f35ffe76207f860629628939`: the oversized-directory fixture populated the parent test directory rather than the journal directory, so the intended bound was not exercised. It was corrected to create 1,024 entries plus the abandoned temp inside the actual journal directory. No production safety check was weakened.
- Exact source/test HEAD: `7f5fe19846b0ec8a7f4e5f34bce3048380e05cbb`; branch `device-1/package-inventory-preflight-2026-12-26`; PR #23 remains open/draft/unmerged.
- Exact-head JVM workflow [52051821122](https://github.com/PeareMichael/Syntax/actions/runs/52051821122): **SUCCESS**. Artifact `17952910977`, SHA-256 `a01b41846430656500004ef727171ba638c81a7ab94c187a43b23ab59bb191b8`. All 15 JUnit XML suites independently parsed: **187 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallTransactionJournalTest`: 18/18; `PluginInstallReviewCoordinatorTest`: 18/18; `LocalPluginInstallConsentStoreTest`: 7/7; `PluginPackageStagingStoreTest`: 12/12.
- Exact-head contract workflow [52051821152](https://github.com/PeareMichael/Syntax/actions/runs/52051821152) was **CANCELLED before job start**; do not treat it as passed. The older contract run [52051647819](https://github.com/PeareMichael/Syntax/actions/runs/52051647819) remained in progress on a previous SHA and blocked the queued exact-head attempt. Android instrumentation test-source compilation within the JVM workflow: **SUCCESS**; instrumentation tests themselves were not executed.
- Exact source blobs at this checkpoint: transaction journal `ae77f251589dd5834e3b2c0891a1a9d4d3d8b746`; transaction journal tests `dc7e2cb7b65abf5ee245fcd2d3e9e0da229ff9a2`; review coordinator `d965687ab575d814b5043c27732b74472a9c2dc5`; coordinator tests `7da9ddf96a1975d2cabcc6fe6c489d6b451eb4c5`; consent store `648ee448106a49440fd9ba506c428e8047299bbd`; consent tests `98b378150ff5101d3b7ede5973d47943f212e537`.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred. Device 1 Gate A and shared SM-01 remain incomplete; this checkpoint covers source-only review and JVM evidence only.
- Next safe action: finish exact-head contract workflow verification, then continue review of the consent-store read/write boundary and interrupted rollback cleanup. Preserve fail-closed behaviour and all approval boundaries.


## Device 1 active-review startup recovery — exact-head verification — 27 December 2026

- Added bounded startup reconciliation for active PMS review transactions in `PluginInstallReviewCoordinator.recoverInterruptedReviewStates`. It reopens and digest-verifies each staged package, reconciles only transitions justified by durable evidence, and preserves staged bytes. It does not create consent, grant trust, admit, install, enable, execute or grant capabilities.
- Startup now performs rollback-only cleanup first, then active-review reconciliation. The UI reports counts for recovered preflight/consent transitions, reviews still awaiting explicit consent and reviews awaiting a separate host decision. Recovery exceptions display a fail-closed pending warning; no package is admitted or installed.
- Regression coverage verifies: persisted exact consent after process death advances only to admission-review-pending; absent consent leaves a review awaiting explicit consent; revoked consent in an already-pending review fails closed; staged bytes and journal remain intact. This supplements prior duplicate-journal, transaction-temp, consent-temp, directory-bound, consent-integrity and orphan-cleanup cases.
- Latest exact Device 1 source/test HEAD: `3383a8cf3bd7a65d561a5b6b57eab229c510d750`. Relevant blobs: coordinator `a01d237db4a0640fb715ada8daa6a33b6b96efa4`; Plugin Management Activity `5ebc514203afe1663a603fc425495726dfc361dc`; coordinator tests `7dd46c612338070c5b860d318c98c94f138be9f1`.
- Exact-head JVM workflow [52052498611](https://github.com/PeareMichael/Syntax/actions/runs/52052498611): **SUCCESS**. Artifact ID `17952947350`, SHA-256 `df2217ff750ae107ec64a7525ca8d3d67392c9e6e86f3ffe870593a7889d3eaf`. All 15 JUnit XML suites independently parsed: **194 tests, 0 failures, 0 errors, 0 skipped**. Coordinator suite 21/21; transaction journal 18/18; consent store 10/10.
- Exact-head contract workflow [52052498587](https://github.com/PeareMichael/Syntax/actions/runs/52052498587): **SUCCESS**. Draft 2020-12 schema/fixture semantic validation and independent Ajv cross-check completed.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test was run.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Next safe action: continue review of the new startup reconciliation's failure isolation and bounded-work behavior, particularly multiple simultaneous active reviews and one corrupt review among otherwise recoverable records. Preserve fail-closed semantics and never delete active-review staged bytes.


## Device 1 startup review reconciliation and consent-read hardening — exact-head verified — 27 December 2026

- Continued the source-only review into the consent data-file read boundary. Consent-store reads now open the data file with `NOFOLLOW_LINKS` and read through a bounded `FileChannel` buffer capped at `MAX_FILE_BYTES + 1`, so a file that grows after the preliminary size check cannot cause an unbounded read. Oversized data fails closed; symbolic-link data files are rejected without touching their targets.
- Added consent-store regression tests for linked data-file rejection/target preservation, oversized data rejection, abandoned temp cleanup, linked temp rejection/target preservation and duplicate exact-package consent records failing closed without rewriting the file.
- Added a 1,024-entry bound to staging-store abandoned-part recovery. Oversized staging directories fail closed before partial-file cleanup; the regression test confirms the abandoned partial payload remains byte-for-byte intact.
- Extended PMS startup recovery to reconcile active review transactions as well as rollback cleanup. The startup worker first runs rollback-only cleanup, then reopens and verifies active staged packages and advances only transitions supported by already durable evidence:
  - `STAGED -> PREFLIGHTED` only because the transaction journal is created after successful host preflight.
  - `PREFLIGHTED -> CONSENTED -> ADMISSION_REVIEW_PENDING` only when exact persisted consent for the same plugin ID, publisher ID, version and SHA-256 exists.
  - Missing consent leaves the package awaiting explicit user consent. Revoked consent fails closed and leaves the existing journal state and staged bytes unchanged.
  - `ADMISSION_REVIEW_PENDING` is preserved awaiting a separate host decision. Rollback remains a separate path.
- Startup reconciliation does not create consent, establish publisher trust, admit/install/activate a package, grant capabilities, or delete active review payloads. The UI recovery message reports only reconciled state counts and explicitly states that no package was admitted or installed.
- Added three startup-recovery regression tests for persisted-consent reconciliation, missing-consent preservation and revoked-consent rejection. Existing tests continue to cover interrupted preflight/rollback transitions, duplicate transaction bindings, rollback cleanup, and staged-byte integrity.
- Exact source/test HEAD: `3383a8cf3bd7a65d561a5b6b57eab229c510d750`; branch `device-1/package-inventory-preflight-2026-12-26`; PR #23 remains **open, draft and unmerged**.
- Exact-head JVM workflow [52052498611](https://github.com/PeareMichael/Syntax/actions/runs/52052498611): **SUCCESS**. Artifact `17952947350`, SHA-256 `df2217ff750ae107ec64a7525ca8d3d67392c9e6e86f3ffe870593a7889d3eaf`. All 15 JUnit XML suites independently parsed: **194 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: 21/21; `PluginInstallTransactionJournalTest`: 18/18; `LocalPluginInstallConsentStoreTest`: 10/10; `PluginPackageStagingStoreTest`: 13/13.
- Exact-head contract workflow [52052498587](https://github.com/PeareMichael/Syntax/actions/runs/52052498587): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- Exact source blobs: PMS activity `5ebc514203afe1663a603fc425495726dfc361dc`; review coordinator `a01d237db4a0640fb715ada8daa6a33b6b96efa4`; coordinator tests `7dd46c612338070c5b860d318c98c94f138be9f1`; consent store `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests `96ea18732e7861676ecc6c9baa00b46d0fd086c7`; staging store `15b2daa8b1823a80b60591825ef006f4d421a866`; staging tests `d8913877628653704918e7944617a2ef4d49a835`; transaction journal `ae77f251589dd5834e3b2c0891a1a9d4d3d8b746`; transaction journal tests `dc7e2cb7b65abf5ee245fcd2d3e9e0da229ff9a2`.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred. Device 1 Gate A and shared SM-01 remain incomplete; this checkpoint verifies source-only startup recovery and CI only.
- Next safe action: review the startup recovery UI/lifecycle interaction and recovery retry semantics for partial multi-transaction reconciliation. Preserve exact-consent checks, fail-closed duplicate detection, rollback-only deletion authority and every approval boundary.


## Device 1 active-review startup recovery and bounded consent/staging stores — 27 December 2026

- Active review recovery is now a distinct startup phase after rollback-only cleanup. `recoverInterruptedReviewStates` reads a complete bounded transaction snapshot, rejects duplicate staging bindings before transitions, reopens and verifies each active staged package, and reconciles only transitions justified by durable evidence.
- A persisted exact consent record can complete the existing `PREFLIGHTED -> CONSENTED -> ADMISSION_REVIEW_PENDING` recovery path. Missing consent leaves the transaction `PREFLIGHTED` and awaiting explicit user consent. Revoked or mismatched consent fails closed. Recovery never creates/restores consent, deletes active-review staged bytes, grants capabilities, admits, installs or starts plugin code.
- Plugin Management now runs rollback cleanup followed by active-review reconciliation off the UI thread. Its status reports recovered preflight/consent transitions, reviews awaiting explicit consent, reviews awaiting a separate host decision and rollback payload removals. Failures show a pending-recovery warning and do not imply admission or installation.
- Consent-store reads now use a bounded `FileChannel` read with `NOFOLLOW_LINKS` and a MAX+1 buffer after file-type validation, closing the size-check/read TOCTOU gap. Consent and staging temporary-file recovery both enforce directory-entry bounds before scanning or deleting temp entries. Oversized, linked, corrupt or ambiguous data remains fail-closed.
- Added regression tests for active-review startup recovery with persisted consent, missing consent and revoked consent; linked/oversized consent data; consent temp recovery bounds; staging temp recovery bounds; and prior transaction journal duplicate binding, temp recovery, record/directory bounds, consent revocation and rollback cleanup cases.
- Exact Device 1 source/test branch head: `3383a8cf3bd7a65d561a5b6b57eab229c510d750`. PR #23 remains **open, draft and unmerged**.
- Relevant exact source blobs: Plugin Management Activity `5ebc514203afe1663a603fc425495726dfc361dc`; review coordinator `a01d237db4a0640fb715ada8daa6a33b6b96efa4`; coordinator tests `7dd46c612338070c5b860d318c98c94f138be9f1`; consent store `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests `96ea18732e7861676ecc6c9baa00b46d0fd086c7`; transaction journal `ae77f251589dd5834e3b2c0891a1a9d4d3d8b746`; journal tests `dc7e2cb7b65abf5ee245fcd2d3e9e0da229ff9a2`; staging store `15b2daa8b1823a80b60591825ef006f4d421a866`; staging tests `d8913877628653704918e7944617a2ef4d49a835`.
- Exact-head JVM workflow [52052498611](https://github.com/PeareMichael/Syntax/actions/runs/52052498611): **SUCCESS**. Artifact ID `17952947350`, SHA-256 `df2217ff750ae107ec64a7525ca8d3d67392c9e6e86f3ffe870593a7889d3eaf`. All 15 JUnit XML suites independently parsed: **194 tests, 0 failures, 0 errors, 0 skipped**. Coordinator 21/21; transaction journal 18/18; consent store 10/10; staging store 13/13.
- Exact-head contract workflow [52052498587](https://github.com/PeareMichael/Syntax/actions/runs/52052498587): **SUCCESS**. Draft 2020-12 schema/fixture semantic validation and independent Ajv cross-check passed.
- Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed. No APK assembly/signing, emulator, physical-device testing, trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Device 1 Gate A and shared SM-01 remain **incomplete**. This is source/CI and simulated recovery evidence only; owner-device acceptance and matched Device 2 readiness remain separate gates.
- Next safe action: continue reviewing startup recovery for partial-write and mixed active/rollback transaction sets, and verify user-visible recovery status persistence. Preserve exact consent binding, rollback-only cleanup authority and all approval boundaries.


## Device 1 startup retry UX and isolated multi-transaction recovery — exact source/test checkpoint — 27 December 2026

- Continued recovery UX review after startup reconciliation was introduced. PMS now exposes a visible **Retry package recovery** control when startup rollback/review recovery encounters an isolated consent or staged-evidence failure. The retry control is hidden during a recovery attempt; a failed attempt makes it available again. Returning to the Activity also retries when the previous attempt failed. Recovery still runs off the UI thread and status updates are posted to the UI thread.
- Startup review reconciliation now isolates an individual transaction's `IOException`, records whether exact consent needs revalidation or local staged/journal evidence needs review, and continues reconciling independent transactions. A failed transaction remains in its durable state and its staged package is preserved. The retry control is exposed when any active transaction needs follow-up.
- Consent failure classification now uses the specific exact-package-consent failure prefix rather than a broad substring match, avoiding unrelated errors that happen to mention consent being misreported as revocation.
- Added regression coverage for:
  - Retry after staged evidence is repaired, confirming the transaction state and package bytes are preserved across failure and retry.
  - Multiple independent review transactions where one has revoked consent: the revoked transaction remains `CONSENTED`, the independent transaction still remains correctly awaiting explicit consent, and re-consenting the exact package allows a later retry to advance only that transaction.
  - Existing startup tests for persisted consent, absent consent, revoked consent, rollback cleanup, duplicate journal references and staging integrity.
- Exact source/test HEAD: `83dab1ab32ab4e452d15c3141c6be4ef3156f831`; branch `device-1/package-inventory-preflight-2026-12-26`; PR #23 remains **open, draft and unmerged**.
- Exact-head JVM workflow [52053027485](https://github.com/PeareMichael/Syntax/actions/runs/52053027485): **SUCCESS**. Artifact `17952927339`, SHA-256 `e584feed4dbb252f2fe6bac7ef88259295e7683d9a58f7d07738dc789a6a39e8`. All 15 JUnit XML suites independently parsed: **199 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: 26/26; `PluginInstallTransactionJournalTest`: 18/18; `LocalPluginInstallConsentStoreTest`: 10/10; `PluginPackageStagingStoreTest`: 13/13.
- Exact-head contract workflow [52053027488](https://github.com/PeareMichael/Syntax/actions/runs/52053027488) was created for the same SHA but remains **PENDING** at this update; do not count it as passed until GitHub reports completion. Android instrumentation test-source compilation within the JVM workflow: **SUCCESS**; instrumentation tests themselves were not executed.
- Exact source blobs: PMS activity `434917a24054180c241b3b25f49412c6e14102c5`; review coordinator `0073b2d7644ba8ffd234386e5ff716999c6ccf7a`; coordinator tests `81ca4bdd0543a6f552c863acc91369bdbe9a4dde`; consent store `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests `96ea18732e7861676ecc6c9baa00b46d0fd086c7`; staging store `15b2daa8b1823a80b60591825ef006f4d421a866`; staging tests `d8913877628653704918e7944617a2ef4d49a835`; transaction journal `ae77f251589dd5834e3b2c0891a1a9d4d3d8b746`; transaction journal tests `dc7e2cb7b65abf5ee245fcd2d3e9e0da229ff9a2`.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred. Device 1 Gate A and shared SM-01 remain incomplete.
- Next safe action: finish the exact-head contract workflow, then continue review of activity recreation/cancellation during recovery and ensure an interrupted worker cannot leave stale retry/status UI. Preserve rollback-only deletion authority and every approval boundary.


## Device 1 active-review failure isolation and retry UX — 27 December 2026

- Active startup review reconciliation now isolates each transaction's local recovery failure. One revoked/missing exact consent is counted separately from a damaged staged record or corrupt consent store; independent active reviews continue reconciling. The failed transaction remains in its durable state and its staged bytes are not deleted.
- Recovery result reports separate `consentRevalidationFailures` and `recoveryFailures`. The Plugin Management screen shows the counts and exposes a visible **Retry package recovery** action when isolated failures remain; retry resets the startup guard so the user can retry after repairing the underlying evidence. Global journal corruption/ambiguity and rollback-cleanup failures still fail closed through the global recovery warning and retry action.
- Added regression coverage for multiple active reviews with one revoked consent, independent valid-review recovery, corrupt staged-package isolation, corrupt consent-store classification without rewriting evidence, and retry after staged evidence is repaired.
- Latest exact Device 1 source/test HEAD: `83dab1ab32ab4e452d15c3141c6be4ef3156f831`. Coordinator source blob: `117766082b8b47e63c724ff2fcd6a51df3fed919`; Plugin Management Activity blob: `0073b2d7644ba8ffd234386e5ff716999c6ccf7a`; coordinator tests blob: `81ca4bdd0543a6f552c863acc91369bdbe9a4dde`.
- Exact-head JVM workflow [52053027485](https://github.com/PeareMichael/Syntax/actions/runs/52053027485): **SUCCESS**. Artifact ID `17952927339`, SHA-256 `e584feed4dbb252f2fe6bac7ef88259295e7683d9a58f7d07738dc789a6a39e8`. All 15 JUnit XML suites independently parsed: **199 tests, 0 failures, 0 errors, 0 skipped**. Coordinator suite 26/26; consent store 10/10; transaction journal 18/18.
- Exact-head contract workflow [52053027488](https://github.com/PeareMichael/Syntax/actions/runs/52053027488) was created but remained pending with no job result at the time of this update. Contract validation is not claimed for this head. Exact-head contract validation on the immediately preceding source head `3383a8cf3bd7a65d561a5b6b57eab229c510d750` succeeded (run #52052498587).
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- Next safe review: verify startup retry is safely repeatable across Activity recreation and confirm recovery result counts remain stable when a transaction changes state concurrently. Then re-run exact-head CI after any justified changes.


## Device 1 persisted-review visibility and confirmed cancellation — 27 December 2026

- Plugin Management now exposes a **Review pending package transactions** action for active durable review states (STAGED, PREFLIGHTED, CONSENTED and ADMISSION_REVIEW_PENDING). The list excludes completed rollback records and presents exact plugin/publisher/version/digest/size/state details without granting authority.
- A user-confirmed cancellation path is available after process restart, when the original in-memory staged handle is gone. It withdraws the exact persisted consent tuple, verifies consent is absent, then records/completes durable rollback and permits only staging-store journal/digest/size-bound cleanup. If consent withdrawal or cleanup cannot be confirmed, staged bytes remain and the UI offers recovery retry. This path does not admit or install packages.
- Regression tests cover persisted-review cancellation, exact consent withdrawal, rollback state, successful staged payload/record cleanup and preservation when staging evidence is corrupt.
- Latest exact Device 1 source/test HEAD: `8aaf7ed5a108028f6f0d8675fb71fd580cff95be`. Coordinator source blob: `6ec3574487107cb9281fba9dda3d3d86c5928f6c`; Plugin Management Activity blob: `470d0f0814f38fad68c057e3ae764b3e8d2c8620`; coordinator tests blob: `f52e7b0b6d664db76ad63680fe4e2ac488288a33`.
- Exact-head JVM workflow [52053356782](https://github.com/PeareMichael/Syntax/actions/runs/52053356782): **SUCCESS**. Artifact ID `17952684689`, SHA-256 `8853e47ab67729137aefd877946123c72c7b8ab03e45fb79a1a38cb8e5fcc2ba`. All 15 JUnit XML suites independently parsed: **202 tests, 0 failures, 0 errors, 0 skipped**. Coordinator suite 29/29; consent store 10/10; transaction journal 18/18.
- Exact-head contract workflow [52053356829](https://github.com/PeareMichael/Syntax/actions/runs/52053356829) remained pending with no job result at the time of this update. Contract validation is not claimed for this head. The exact-head contract workflow at `3383a8cf3bd7a65d561a5b6b57eab229c510d750` previously succeeded.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- Next safe action: inspect pending-review list/cancellation behavior for Activity recreation, consent-store failure and races with startup reconciliation; then rerun exact-head CI.


## Device 1 latest compile-clean source checkpoint — 27 December 2026

- Removed a duplicate Java collection import from `PluginManagementActivity` after the persisted-review cancellation UI was added. No runtime behavior or authority boundary changed.
- Latest exact Device 1 source/test HEAD: `b2bad39b1c531600b5e90492da54eb69e3587df2`.
- Exact-head JVM workflow [52053531253](https://github.com/PeareMichael/Syntax/actions/runs/52053531253): **SUCCESS**. Artifact ID `17953268453`, SHA-256 `140da431a68f5f4d61fb39bd1aa5714a52f49966983592e2216b07a6710b6ae2`. All 15 JUnit XML suites independently parsed: **204 tests, 0 failures, 0 errors, 0 skipped**. Coordinator suite 31/31.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed.
- Exact-head contract workflow [52053531216](https://github.com/PeareMichael/Syntax/actions/runs/52053531216) remained pending with no job result at this update. Contract validation is not claimed for this head; the preceding source head's contract workflow status remains as previously recorded.
- PR #23 remains open, draft and unmerged. No APK assembly/signing, emulator/device test, trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.


## Device 1 persisted-review queue and user-confirmed cancellation — exact-head verified — 27 December 2026

- PMS now exposes a pending package-review transaction list and read-only details (plugin ID, publisher ID, version, exact SHA-256, size and journal state). It explicitly states that review transactions do not admit, install or execute packages.
- A user must confirm cancellation in a second confirmation dialog. Cancellation for a recovered transaction does not require the original in-memory staged handle: it withdraws consent for the exact plugin/publisher/version/digest tuple, verifies that exact consent is absent, records durable rollback, completes rollback, then asks the staging store to delete only the matching journal-bound digest/size payload.
- If consent withdrawal fails, cancellation stops before rollback/cleanup. If staging evidence is corrupt or mismatched, the durable rollback state remains but staged bytes are preserved. The UI reports the outcome and leaves recovery controls available; it never treats unverified bytes as safe to delete.
- Added regression tests for cancellation of a recovered review, exact consent withdrawal, cleanup of the matching staged payload, and preservation of bytes when staging evidence is corrupt.
- Pending review details tell the user to cancel the existing transaction before starting a new review from the matching plugin record, avoiding ambiguous duplicate review attempts.
- Exact source/test HEAD: `99d0b541dc87797cb0206800e04c299a07c14501`; branch `device-1/package-inventory-preflight-2026-12-26`; PR #23 remains **open, draft and unmerged**.
- Exact-head JVM workflow [52053656353](https://github.com/PeareMichael/Syntax/actions/runs/52053656353): **SUCCESS**. Artifact `17952309938`, SHA-256 `9faf8253f4150f9c96423982ff992ace6d2e537f61caebf2749eba9e2e82339c`. All 15 JUnit XML suites independently parsed: **204 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: 31/31; `PluginInstallTransactionJournalTest`: 18/18; `LocalPluginInstallConsentStoreTest`: 10/10; `PluginPackageStagingStoreTest`: 13/13.
- Exact-head contract workflow [52053656368](https://github.com/PeareMichael/Syntax/actions/runs/52053656368): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- Exact source blobs: PMS activity `edd6f655dfb3bf32ac8ba1ff6c65fe0ae274f24d`; review coordinator `6ec3574487107cb9281fba9dda3d3d86c5928f6c`; coordinator tests `304c8c080fc4435134fbdff69116d6c74c687c8e`; consent store `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests `96ea18732e7861676ecc6c9baa00b46d0fd086c7`; staging store `15b2daa8b1823a80b60591825ef006f4d421a866`; staging tests `d8913877628653704918e7944617a2ef4d49a835`; transaction journal `ae77f251589dd5834e3b2c0891a1a9d4d3d8b746`; transaction journal tests `dc7e2cb7b65abf5ee245fcd2d3e9e0da229ff9a2`.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred. Device 1 Gate A and shared SM-01 remain incomplete.
- Next safe action: make the pending-review queue include transactions already durably rolled back but still awaiting staging cleanup, then verify the cancellation/cleanup retry path and current exact-head CI.


## Device 1 persisted review management and cancellation recovery — 27 December 2026

- Plugin Management now exposes a pending-review list for durable active states (`STAGED`, `PREFLIGHTED`, `CONSENTED`, `ADMISSION_REVIEW_PENDING`). Details show the exact plugin, publisher, version, digest, size and state. The UI explicitly explains that review state is not admission, installation or execution.
- A user-confirmed cancellation path works after process restart without the original in-memory staged handle. It first revokes and verifies absence of the exact persisted consent tuple, then records/completes durable rollback and permits only journal/digest/size-bound staging cleanup. If consent revocation or staged-evidence validation fails, the transaction is not cleaned and staged bytes are preserved.
- Cancellation of a persisted review is now wired through the Activity with the consent store. The review details explain that a new review should start only after cancelling the previous transaction. Failed active-review recovery exposes a retry action; isolated per-transaction failures do not block independent transactions from reconciling.
- Startup recovery reports separate counts for preflight transitions, exact-consent transitions, reviews awaiting explicit consent, reviews awaiting a separate host decision, consent revalidation failures, local evidence/store failures and rollback package removals. It does not imply that any package was admitted or installed.
- Exact Device 1 source/test HEAD: `99d0b541dc87797cb0206800e04c299a07c14501`. Activity blob `edd6f655dfb3bf32ac8ba1ff6c65fe0ae274f24d`; coordinator blob `6ec3574487107cb9281fba9dda3d3d86c5928f6c`; coordinator tests blob `304c8c080fc4435134fbdff69116d6c74c687c8e`; journal blob `ae77f251589dd5834e3b2c0891a1a9d4d3d8b746`; journal tests blob `dc7e2cb7b65abf5ee245fcd2d3e9e0da229ff9a2`; consent store blob `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests blob `96ea18732e7861676ecc6c9baa00b46d0fd086c7`; staging store blob `15b2daa8b1823a80b60591825ef006f4d421a866`; staging tests blob `d8913877628653704918e7944617a2ef4d49a835`.
- Exact-head JVM workflow [52053656353](https://github.com/PeareMichael/Syntax/actions/runs/52053656353): **SUCCESS**. Artifact ID `17952309938`, SHA-256 `9faf8253f4150f9c96423982ff992ace6d2e537f61caebf2749eba9e2e82339c`. All 15 JUnit XML suites independently parsed: **204 tests, 0 failures, 0 errors, 0 skipped**. Coordinator suite 31/31; journal 18/18; consent store 10/10; staging store 13/13.
- Exact-head contract workflow [52053656368](https://github.com/PeareMichael/Syntax/actions/runs/52053656368): **SUCCESS**. Contract schema/fixture semantic validation and independent Ajv cross-check passed.
- Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- Next safe action: review cancellation UI lifecycle and ensure repeated cancellation/retry remains idempotent when consent has already been withdrawn or rollback is already durable; then continue source-only recovery review.


## Device 1 pending-review guidance — latest exact-head CI — 27 December 2026

- Pending-review details now explain the safe next action: a new review must begin only after the current transaction is cancelled, then the user can choose **Review package and consent** from the matching plugin record. This prevents users assuming an existing persisted review can silently be restarted.
- Latest exact Device 1 source/test HEAD: `99d0b541dc87797cb0206800e04c299a07c14501`.
- Exact-head JVM workflow [52053656353](https://github.com/PeareMichael/Syntax/actions/runs/52053656353): **SUCCESS**. Artifact ID `17952309938`, SHA-256 `9faf8253f4150f9c96423982ff992ace6d2e537f61caebf2749eba9e2e82339c`. All 15 JUnit XML suites independently parsed: **204 tests, 0 failures, 0 errors, 0 skipped**. Coordinator suite 31/31.
- Exact-head contract workflow [52053656368](https://github.com/PeareMichael/Syntax/actions/runs/52053656368): **SUCCESS**, including Draft 2020-12 semantic validation and independent Ajv cross-check.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed; no APK was assembled or signed and no emulator/physical-device test occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- Next safe action: inspect persisted-review cancellation under consent-store corruption and repeated cancellation, and verify the pending-review UI does not present completed rollback records or allow a stale transaction to be cancelled after state changes. Preserve all approval boundaries.


## Device 1 cancellation ambiguity guard — latest exact-head verification — 27 December 2026

- Hardened persisted-review cancellation to re-resolve the transaction by its staging ID and require that the resolved unique journal entry is the same transaction ID before revoking consent or changing state. Duplicate/ambiguous transaction bindings now fail closed before consent withdrawal or cleanup.
- Regression coverage asserts cancellation rejects duplicate transaction bindings before revoking consent or changing journal state. Existing cancellation tests cover repeated cancellation, already-rolled-back cleanup, consent-store failure, exact consent revocation and corrupted staging evidence.
- Latest exact Device 1 source/test HEAD: `8236b8e78ed22cb2bf10ecc663aa393043f6eaab`. Coordinator source blob: `9196d27d1a95cbc4baf5c833839da867c51d6ebd`; Plugin Management Activity blob: `4de040e2caac2a1bc3a9693cd1d55cffd0c50e33`; coordinator tests blob: `ebc630bf829c15df3a982a34d725d6b3292018c5`.
- Exact-head JVM workflow [52053936961](https://github.com/PeareMichael/Syntax/actions/runs/52053936961): **SUCCESS**. Artifact ID `17953866753`, SHA-256 `0e5837d867d4b1a29e185131016b8297f435e3fdbd5992316bf1ad3eadd65c27`. All 15 JUnit XML suites independently parsed: **207 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 34/34; consent store 10/10; transaction journal 18/18; staging store 13/13.
- Exact-head contract workflow [52053936951](https://github.com/PeareMichael/Syntax/actions/runs/52053936951): **SUCCESS**, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- Android instrumentation test-source compilation: **SUCCESS**. Instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Next safe review: inspect repeated cancellation when consent has already been revoked, cancellation while startup recovery is concurrently reconciling, and whether all user-visible failure paths preserve the transaction for retry.


## Device 1 SM-01 — repeated cancellation and stale-review safety checkpoint — 27 December 2026

- Latest exact source/test head: `8236b8e78ed22cb2bf10ecc663aa393043f6eaab`.
- The pending-review UI lists only active `STAGED`, `PREFLIGHTED`, `CONSENTED` and `ADMISSION_REVIEW_PENDING` transactions. Completed rollback records are not presented as active reviews.
- Pending-review details identify plugin, publisher, version, SHA-256, size and durable state. They explain that a fresh review requires cancelling the existing transaction first, then choosing **Review package and consent** from the matching plugin record.
- Cancellation requires a second explicit confirmation. It withdraws and verifies the exact persisted consent tuple before durable rollback; staged deletion remains conditional on matching staging journal, digest and size. Consent-store corruption or staging-evidence corruption fails closed and preserves the staged payload.
- Added regression coverage for repeated cancellation after cleanup (idempotent no-op), stale dialog cancellation after rollback has already been recorded (cleanup can safely finish), exact consent withdrawal before cleanup, and failure to cancel when consent withdrawal cannot be verified.
- Startup recovery isolates independent transactions: revoked exact consent is counted separately from corrupt consent-store/staging/journal evidence; one failed transaction does not block other valid transactions from reconciling. Failed transactions remain durable and staged bytes are preserved. Plugin Management exposes retry and pending-review actions with explicit no-admission/no-install messaging.
- Exact-head JVM workflow [52053936961](https://github.com/PeareMichael/Syntax/actions/runs/52053936961): **SUCCESS** on `8236b8e78ed22cb2bf10ecc663aa393043f6eaab`. Artifact ID `17953866753`, SHA-256 `0e5837d867d4b1a29e185131016b8297f435e3fdbd5992316bf1ad3eadd65c27`. All 15 JUnit XML suites independently parsed: **207 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 34/34; consent store 10/10; transaction journal 18/18; staging store 13/13.
- Exact-head contract workflow [52053936951](https://github.com/PeareMichael/Syntax/actions/runs/52053936951): **SUCCESS**, including Draft 2020-12 schema/fixture validation and independent Ajv cross-check.
- Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device test occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- Next safe action: inspect whether duplicate active transactions for the same exact package identity can be created under different staging IDs and ensure cancellation/re-consent semantics remain unambiguous. Keep SM-01 open pending remaining Device 1 acceptance, Device 2 Gate B and joint two-device integration/end-to-end verification.


## Device 1 retryable rollback cleanup queue and active-package uniqueness — 27 December 2026

- Pending-review management now also surfaces `ROLLBACK_PENDING` and `ROLLED_BACK` transactions when staging payload/record artifacts remain. Details distinguish rollback requested from rollback completed; the retry action withdraws any remaining exact consent and resumes only durable rollback-bound cleanup. Fully cleaned rollback records are not shown as pending work.
- The staging store exposes a bounded, no-follow artifact-presence check for recovery-queue presentation. It reports whether the exact staging payload or record path remains without treating a symlink as trusted package content.
- Transaction creation now rejects a second active transaction for the same exact package identity (plugin ID, publisher ID, version, SHA-256 and size), even if a different staging ID is used. It allows a new review only after the previous transaction is durably `ROLLED_BACK`. The check occurs under the journal lock, so concurrent creators cannot race past the identity guard.
- The journal still rejects duplicate staging-ID bindings and bounded directory/record overflow before accepting a new transaction. Tests cover duplicate active package identities, retry after rollback, record limits, pending artifact presence, cancellation retry and consent revocation ordering.
- Exact Device 1 source/test HEAD: `bc351ddf4d5dd3d9c272a36931ee0688b3d44ddc`. Activity blob `4d7c25a2e82fbadaa88df6693a5c40f99a7f2687`; review coordinator blob `9196d27d1a95cbc4baf5c833839da867c51d6ebd`; coordinator tests blob `795e60c7929e7bfa1fc74d0f43b9680872cc83ed`; transaction journal blob `f826d8161a8b455dcc2beeb517567b5243cced0e`; journal tests blob `d5ee9182ee39343bb1cedfb09670f64fbdc15994`; staging store blob `371879c8a3a076f78c435a5ae2966d858e360870`; staging tests blob `121a9b5071969231ca7960e1db1e29b8ad1cca6f`; consent store blob `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests blob `96ea18732e7861676ecc6c9baa00b46d0fd086c7`.
- Exact-head JVM workflow [52054744167](https://github.com/PeareMichael/Syntax/actions/runs/52054744167): **SUCCESS**. Artifact ID `17953188778`, SHA-256 `7b22dd4dd30b23e0cdca0fab0bbb1a21c15e295bc602b428aefbbee01f526401`. All 15 JUnit XML suites independently parsed: **211 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 34/34; transaction journal 20/20; staging store 15/15; consent store 10/10.
- Exact-head contract workflow [52054744234](https://github.com/PeareMichael/Syntax/actions/runs/52054744234): **SUCCESS**. Contract semantic validation and independent Ajv cross-check passed.
- Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device testing occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Next safe action: continue reviewing rollback cleanup retries when artifacts are absent, partially deleted, mismatched or symlinked, and ensure the queue remains accurate across Activity recreation. Keep the host install authority and owner-device acceptance gates separate.


## Device 1 rollback-cleanup queue and final journal-create regression checkpoint — exact-head verified — 27 December 2026

- Completed the rollback cleanup recovery queue path. The PMS pending-review list now includes:
  - Active `STAGED`, `PREFLIGHTED`, `CONSENTED` and `ADMISSION_REVIEW_PENDING` transactions.
  - `ROLLBACK_PENDING` transactions awaiting durable rollback completion.
  - `ROLLED_BACK` transactions only when the staging store still reports a payload or record artifact using a non-destructive, `NOFOLLOW_LINKS` existence snapshot.
- The queue distinguishes **Cancel review and clean** from **Retry rollback cleanup** and gives state-specific confirmation wording. For rollback-pending records it explains that consent withdrawal precedes rollback completion; for rolled-back records it explains that consent withdrawal precedes cleanup retry. A read-only artifact snapshot can become stale during concurrent cleanup, but the destructive coordinator path revalidates journal, digest, size and staging record under its lock before deleting anything.
- The staging store's new `hasStagingArtifacts` helper does not follow symlinks and does not authorize deletion. Regression tests prove it reports real payload/record pairs, returns false after normal store deletion, and recognizes a dangling symlink without following or changing its target.
- Hardened journal creation to scan for duplicate staging-ID references before returning the separate exact-package active-transaction conflict. This ensures a duplicate-reference journal cannot be masked by an earlier package-identity conflict. The active package identity result is evaluated only after the scan.
- Synthetic journal-limit fixtures now use distinct staging IDs and package identities; rollback-recovery fixtures use a distinct package digest/publisher identity. These preserve the intended bounded-record and rollback-cleanup assertions under the new active-review uniqueness rule.
- One exact-head CI attempt at `08ba44a032fda5e34f139d9c732e898ff446b3d1` exposed a missing local declaration for `activePackageIdentityExists`; the declaration was restored before the passing run. The previous test-fixture failure at `d52fe1c32fe2f0c091b7d1a92c7a0a13a15068b0` was also corrected by separating the active and rollback package identities. No safety check was weakened.
- Exact source/test HEAD: `bc351ddf4d5dd3d9c272a36931ee0688b3d44ddc`; branch `device-1/package-inventory-preflight-2026-12-26`; PR #23 remains **open, draft and unmerged**.
- Exact-head JVM workflow [52054744167](https://github.com/PeareMichael/Syntax/actions/runs/52054744167): **SUCCESS**. Artifact `17953188778`, SHA-256 `7b22dd4dd30b23e0cdca0fab0bbb1a21c15e295bc602b428aefbbee01f526401`. All 15 JUnit XML suites independently parsed: **211 tests, 0 failures, 0 errors, 0 skipped**. `PluginInstallReviewCoordinatorTest`: 34/34; `PluginInstallTransactionJournalTest`: 20/20; `LocalPluginInstallConsentStoreTest`: 10/10; `PluginPackageStagingStoreTest`: 15/15.
- Exact-head contract workflow [52054744234](https://github.com/PeareMichael/Syntax/actions/runs/52054744234): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- Exact source blobs: PMS activity `4d7c25a2e82fbadaa88df6693a5c40f99a7f2687`; review coordinator `9196d27d1a95cbc4baf5c833839da867c51d6ebd`; coordinator tests `795e60c7929e7bfa1fc74d0f43b9680872cc83ed`; staging store `371879c8a3a076f78c435a5ae2966d858e360870`; staging tests `121a9b5071969231ca7960e1db1e29b8ad1cca6f`; transaction journal `f826d8161a8b455dcc2beeb517567b5243cced0e`; transaction journal tests `d5ee9182ee39343bb1cedfb09670f64fbdc15994`; consent store `ec01703d7b475d6bac0e78b1eee801862a609cb4`; consent tests `96ea18732e7861676ecc6c9baa00b46d0fd086c7`.
- No APK assembly/signing, emulator, physical-device test, package admission/install/activation, capability grant, trust enrollment, merge or release occurred. Device 1 Gate A and shared SM-01 remain incomplete.
- Next safe action: inspect activity recreation and background-worker lifecycle so a stale Activity cannot publish recovery status or queue dialogs after destruction. Preserve all exact-consent and rollback-only deletion boundaries.


## Device 1 rollback retry versus newer active review consent — 27 December 2026

- A rolled-back transaction can remain in the recovery queue while its staging artifacts await cleanup, and a newer review of the same exact package may already be active. Retrying cleanup for the older `ROLLED_BACK` transaction is now cleanup-only: it removes only that transaction's journal-bound staging artifacts and does **not** revoke package consent that may belong to the newer active review.
- Active or `ROLLBACK_PENDING` cancellation still withdraws and verifies exact package consent before durable rollback. The UI distinguishes the two cases so it does not claim that cleanup-only retry withdraws newer consent.
- Transaction-journal enumeration now rejects legacy duplicate active package identities (plugin ID, publisher ID, version, digest and size) before startup reconciliation. `ROLLED_BACK` entries are excluded from the active-identity uniqueness set so a new review can safely proceed while old rollback artifacts are being cleaned.
- Added regression coverage for an old rollback cleanup retry alongside a newer active review, preservation of the newer review's consent and staged bytes, rejection of legacy duplicate active identities, and transaction-limit fixtures that isolate package identity from record-count behavior.
- Exact Device 1 source/test HEAD: `cc4bbad0680ed89a57351f75ac475c73093c7af4`. Activity blob `8f456a03acb46721b51f6475ca95681191703385`; review coordinator blob `35d340f416b73cbc3702f2ecb05cea661ced00c3`; coordinator tests blob `857a3f13a1f3ff8d021566c28d908941b24e75ba`; transaction journal blob `a2cd3fa7036d589d40e12415c6aa16315a01d51c`; journal tests blob `3f97d8db999c6da9d840a473c549977bdb669256`; staging store blob `371879c8a3a076f78c435a5ae2966d858e360870`; staging tests blob `121a9b5071969231ca7960e1db1e29b8ad1cca6f`.
- Exact-head JVM workflow [52055421162](https://github.com/PeareMichael/Syntax/actions/runs/52055421162): **SUCCESS**. Artifact ID `17953094672`, SHA-256 `14db2fb5e397de2bbdffdde627b1bb60be9ebcc4e3883ddc43361cf6d3bbd60f`. All 15 JUnit XML suites independently parsed: **213 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 35/35; transaction journal 21/21; consent store 10/10; staging store 15/15.
- Exact-head contract workflow [52055421085](https://github.com/PeareMichael/Syntax/actions/runs/52055421085): **SUCCESS**. Contract schema/fixture validation and independent Ajv cross-check passed.
- Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed. No APK assembly/signing, emulator or physical-device testing occurred.
- PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, admission/install/activation, capability grant, merge or release occurred.
- Next safe action: continue source-only review of partially deleted, missing, mismatched and symlinked rollback artifacts; verify recovery queue behavior after Activity recreation and repeated retry. Preserve transaction-scoped cleanup and never withdraw consent belonging to a newer active review.


## Device 1 symlink-safe rollback cleanup regression coverage — 27 December 2026

- Added rollback-cleanup regression tests for both a symlinked staged payload and a symlinked staging record. In each case, cleanup fails closed, leaves the symlink in place for review, preserves the external target bytes, and preserves any valid package payload/record that must not be removed.
- This confirms the transaction-aware cleanup path rejects linked entries before following or deleting their targets. Existing tests also cover the interrupted payload/record deletion window, orphan record repair, missing/mismatched evidence, retry after durable rollback, and read-only queue presence checks.
- Exact Device 1 source/test HEAD: `4ed98415b91c8c0e54d3c867eb1e59ed1f165f81`. Activity blob `8f456a03acb46721b51f6475ca95681191703385`; review coordinator blob `35d340f416b73cbc3702f2ecb05cea661ced00c3`; coordinator tests blob `37a7a21a1c8c0d6a7148c2ca9f188940554c5515`; staging store blob `371879c8a3a076f78c435a5ae2966d858e360870`; staging tests blob `121a9b5071969231ca7960e1db1e29b8ad1cca6f`.
- Exact-head JVM workflow [52055889918](https://github.com/PeareMichael/Syntax/actions/runs/52055889918): **SUCCESS**. Artifact ID `17954009757`, SHA-256 `4960ac2f60ec4f6b36d8e37284fac7cb741552b14f740924bf702896bfd9571e`. All 15 JUnit XML suites independently parsed: **215 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 37/37; transaction journal 21/21; staging store 15/15; consent store 10/10.
- Exact-head contract workflow [52055889926](https://github.com/PeareMichael/Syntax/actions/runs/52055889926): **SUCCESS**. Contract schema/fixture validation and independent Ajv cross-check passed. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- Intermediate run [52055758765](https://github.com/PeareMichael/Syntax/actions/runs/52055758765) had two assertion-only failures because the new tests expected the diagnostic substring `linked`, while the existing fail-closed guard correctly reports `is a link`. The assertions were corrected to match the stable `link` diagnostic; no production-code defect was found, and the exact-head rerun passed 215/215.
- No APK assembly/signing, emulator or physical-device testing occurred. PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Next safe action: continue source-only review of partial rollback cleanup and Activity recreation, especially repeated retry when one artifact has already been removed and the other remains. Preserve exact transaction binding and no-follow semantics.


## Device 1 startup repair of partially deleted rollback artifacts — 27 December 2026

- Added a mixed-state startup regression: an older transaction is already `ROLLED_BACK` with its payload removed but its matching staging record left behind, while a newer review of the same exact package is active and has persisted consent.
- Startup rollback cleanup removes only the old transaction's orphan record. Subsequent active-review reconciliation leaves the newer transaction `ADMISSION_REVIEW_PENDING`, preserves its exact consent and staged payload, and reports the pending host-decision state. This validates the required rollback-cleanup-before-active-review startup ordering.
- Exact Device 1 source/test head: `2bfcae8b868a7e957a273a087fb6bc16705633de`. The source branch then received a documentation-only update at `2465e20bacc36d7cabc80e775e554ba4a861785d`; no production/test source changed after the tested head.
- Review coordinator tests blob: `7e7c2d2e304884b3c49900435b295ae1e511c043`.
- Exact-head JVM workflow [52056152768](https://github.com/PeareMichael/Syntax/actions/runs/52056152768): **SUCCESS**. Artifact ID `17954711213`, SHA-256 `898fe5cfa4bbeafd6e317d44d3eb7b0f912fe8f6337bbd03579fbdc6585d59d3`. All 15 JUnit XML suites independently parsed: **216 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 38/38; transaction journal 21/21; staging store 15/15; consent store 10/10.
- Exact-head contract workflow [52056152760](https://github.com/PeareMichael/Syntax/actions/runs/52056152760): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- No APK assembly/signing, emulator or physical-device testing occurred. PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Next safe action: continue testing rollback recovery when a payload is missing but its record is mismatched, when a record is missing but a payload remains, and when the staging directory changes between queue display and confirmed cleanup. Keep the destructive path revalidating every artifact under lock.


## Device 1 rollback queue TOCTOU and mismatched orphan-record recovery — 27 December 2026

- Added a recovery-queue snapshot race test: after the queue reports a staging artifact, the staging record is removed before the user confirms cleanup. The destructive path revalidates under its cross-process lock, refuses to delete the remaining payload without its recovery record, and succeeds only after the exact original record is restored.
- Added a mismatched orphan-record test: when the payload is already absent but the record digest no longer matches the durable transaction binding, cleanup preserves the mismatched record. After restoring the exact record, retry safely removes the orphan record and completes cleanup.
- The latest exact suite also includes the host admission review check that exact consent can make a read-only review eligible without admitting a package, and revocation is observed immediately.
- Exact Device 1 source/test HEAD: `e3a900a69f54f86befcc2900e49517557027641c`. Review coordinator tests blob `0f663525a9784fe30c83c67fedb1cd84326fb30c`; host admission review tests blob `f9c7228f0b2339eacf804ff762864cbc85527bf7`; transaction journal blob `a2cd3fa7036d589d40e12415c6aa16315a01d51c`; review coordinator blob `35d340f416b73cbc3702f2ecb05cea661ced00c3`; Plugin Management Activity blob `8f456a03acb46721b51f6475ca95681191703385`.
- Exact-head JVM workflow [52056453259](https://github.com/PeareMichael/Syntax/actions/runs/52056453259): **SUCCESS**. Artifact ID `17954309317`, SHA-256 `06d61ac6f1bc559219aed6a929f34914788c44e60771c05d6478266d27698f86`. All 15 JUnit XML suites independently parsed: **219 tests, 0 failures, 0 errors, 0 skipped**. Review coordinator 40/40; host admission review 5/5; transaction journal 21/21; staging store 15/15; consent store 10/10.
- Exact-head contract workflow [52056453252](https://github.com/PeareMichael/Syntax/actions/runs/52056453252): **SUCCESS**. Android instrumentation test-source compilation: **SUCCESS**; instrumentation tests themselves were not executed.
- No APK assembly/signing, emulator or physical-device test occurred. PR #23 remains open, draft and unmerged. No trust enrollment, production contract pin, package admission/install/activation, capability grant, merge or release occurred.
- Next safe action: continue testing cleanup idempotence across repeated retries after each possible partial deletion, including a record disappearing after verification and a payload changing between digest verification and deletion. Preserve lock-scoped revalidation and never delete unverified bytes.


## SM-01 live repository and exact-head CI refresh — 27 December 2026, 04:32 UTC

- Read-only live ref refresh performed before continuing Device 1 work. Device 1 product-source branch `device-1/package-inventory-preflight-2026-12-26` and PR #23 both resolve to exact HEAD `20685da4edbfc4db1288d79d38746616b4f638d0`; PR #23 remains OPEN / DRAFT / UNMERGED and targets `integration/pms-diagnostics-e2e-2026-12-26` at `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`.
- Exact-head Device 1 unit-test workflow [52057065627](https://github.com/PeareMichael/Syntax/actions/runs/52057065627): completed SUCCESS on `20685da4edbfc4db1288d79d38746616b4f638d0`; report artifact `17955081351` exists. The XML artifact was not downloaded/parsed in this refresh, so no test count is asserted here.
- Exact-head Device 1 contract-validation workflow [52057065616](https://github.com/PeareMichael/Syntax/actions/runs/52057065616): completed SUCCESS on the same exact source/test HEAD.
- Device 2 implementation branch `device-2/universal-plugin-foundation-2026-12-26` and PR #4 resolve to exact HEAD `e3510addf535f24ccbf06615f3d145d9f458dd73`; PR #4 remains OPEN / DRAFT / UNMERGED. Exact-head plugin conformance workflow [52053313878](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52053313878) completed SUCCESS on that exact head.
- Device 2 canonical milestone branch `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26` currently resolves to `ea8e5f31cba3ecaa1ad86d9542a7f109a7bf1ba1`. Its five-cycle re-audit and H-0004 handoff remain producer evidence; Device 1 must continue to distinguish plugin-side qualification from host acceptance.
- This refresh changes no product source, contract pin, trust state, PR state or release state. The two source repositories remain independent. No merge, APK build/sign, install, publisher enrollment, capability grant, deployment or release was performed.
- **SM-01 remains INCOMPLETE.** Device 1 Gate A is not accepted as complete; Device 2 Gate B is not accepted as complete for host lifecycle; SM-02 remains NOT STARTED. Continue the Device 1-owned recovery/error-path review and targeted tests, then reconcile both gates and owner-approved contract/interface dependencies. No dependent integration is authorised by this evidence refresh.


## AUTHORITATIVE OWNERSHIP CHANGE — SINGLE-DEVICE DEVELOPMENT — 27 December 2026

**This decision supersedes the earlier two-device / parallel-development model and the SM-01 dual-gate execution requirement.**

- **Sole active development device and owner:** Device 1 — the SYNTAX Android host repository, `PeareMichael/Syntax`, using the approved Device 1 development branch/workflow. Device 1 owns all active implementation, integration, host authority, testing, milestone acceptance and release-readiness work.
- **Device 2 is no longer an active development lane.** Stop parallel implementation, new feature work, independent milestone advancement and new PR/source changes in `PeareMichael/Syntax-plugin-foundation`. Retain its current repository, commits, PRs, five-cycle evidence, SDK, templates, fixtures and handoff documents as a read-only reference/source archive. Do not delete, merge, close, rewrite or otherwise mutate that repository or its PRs as part of this ownership change.
- Device 1 may selectively reuse or transfer Device 2 assets only after inspecting the exact source revision, checking licences/security/compatibility, mapping dependencies and tests, and recording provenance. Reconcile the plugin foundation into Device 1's single-device architecture; do not assume that producer-side tests prove host integration or acceptance. Preserve the universal plugin foundation as the reusable standard for future plugins.
- Keep existing approval boundaries: no production contract pin/migration without explicit owner acceptance; no real publisher trust enrollment, signing, APK build/release, installation, capability grant, external publication, deployment, merge or irreversible action unless already explicitly authorised. Existing draft PRs remain unchanged pending a separate decision.
- **Milestone reset:** replace the dual-device SM-01 Gate A/Gate B dependency with a single-device readiness and consolidation track owned by Device 1. First inventory and rank Device 2 assets for safe adoption; then close Device 1 host security/recovery gaps; then integrate approved plugin foundation components; then run the complete host/plugin contract, regression and end-to-end verification. Re-baseline percentages and acceptance evidence under the single-device plan; do not count the old two-gate milestone as complete merely because Device 2 work is archived.
- This ownership change is a workflow/governance decision, not evidence that integration is complete. Device 2's last known source head remains preserved as historical input. Device 1 continues from its own current branch and must not import unreviewed code.

### Immediate next action
Device 1 performs a read-only inventory of the Device 2 repository at its recorded immutable heads, identifies the minimum safe assets needed, then creates a Device 1-owned adoption plan with exact file/commit provenance and tests. Implement only the first bounded, low-risk adoption after review; leave all other assets untouched until their dependencies and security boundaries are established.


## NEXT MILESTONE — PERSONAL RELEASE APK WITH BUILT-IN PMS — 27 DECEMBER 2026

**Priority:** First active milestone under single-device development. This supersedes the previous immediate next action to inventory Device 2 assets. Device 1 (`PeareMichael/Syntax`) is the sole active owner; Device 2 remains a read-only reference archive.

**Objective:** Deliver an updated personal-use SYNTAX APK that can update the existing personal installation and includes the built-in Plugin Management System (PMS). Do not equate a visible PMS screen with secure real-plugin installation or runtime; report each capability separately.

### Fastest safe execution plan

1. **Release baseline (read-only):** establish the actual current Device 1 product branch/HEAD, current app package/version, installed signing-certificate continuity, updater contract and existing release artifacts. Do not assume an old workflow pin is current.
2. **PMS gap audit:** inspect current host source and tests; classify PMS UI/navigation, persisted plugin records, package intake/preflight, publisher trust, consent/permissions, installation, runtime/lifecycle, diagnostics and removal as implemented/tested, partial, blocked or absent. Prioritise the minimum complete, safe personal-use PMS path; do not import Device 2 code unless this is demonstrably the critical path.
3. **Release workflow correction:** reconcile `.github/workflows/android-browser-personal-release.yml` against the verified product source, app version and existing signing/updater identity. The workflow currently inspected is pinned to `0d3045c28aa98aa54447e26b4c11f8924f8a515a` and hardcodes versionCode `4` / versionName `0.2.2`; these are stale candidates until independently reconciled. Do not dispatch it while the pin/version are unresolved.
4. **Implement only critical gaps:** make the smallest reviewable Device 1 changes needed for PMS integration and upgrade-safe release. Preserve package ID, signing certificate, app data, browser and updater behaviour. No emulator testing.
5. **Batch verification:** run relevant JVM/unit, package/contract, static and CI checks on the exact candidate commit; inspect failures and rerun affected tests. Record test counts and exact commit, not inferred success.
6. **Release candidate validation:** verify package name, versionCode/versionName, signature certificate continuity, APK alignment/signature, updater manifest compatibility and SHA-256. Record workflow run and artifact ID.
7. **Approval checkpoint:** stop and request the separate explicit approval for APK build/signing before dispatch. This milestone priority is not itself that approval. No credentials/key changes.
8. **Owner install and acceptance:** after approved artifact handoff, user installs it. Check update-in-place, launch, PMS UI and persisted state, supported PMS operations, restart persistence, browser/updater continuity and report unsupported functions honestly. User performs physical-device testing; assistant does not operate the phone.

### Acceptance checklist

- [ ] Exact active product source branch and HEAD verified.
- [ ] Current installed package/version/signer and updater constraints established.
- [ ] PMS feature/gap matrix backed by source and executed tests.
- [ ] Minimum required host PMS gaps implemented and regression-tested.
- [ ] Release workflow source pin and version metadata reconciled.
- [ ] Exact-commit tests/CI pass; failures and unrun checks disclosed.
- [ ] Candidate APK metadata, signature, certificate continuity and digest verified.
- [ ] Separate explicit user approval obtained before build/signing dispatch.
- [ ] Approved APK delivered as a personal-use artifact (no public release).
- [ ] User-reported physical-device upgrade and PMS acceptance recorded.

**Boundaries:** No public release/distribution, deployment, merge, production contract migration, publisher trust enrollment, capability grant or irreversible action without its own approval. Preserve Device 2 source/PRs. No APK build/signing until separately approved. No assistant-performed device installation.

**Status when recorded:** NOT STARTED — milestone priority and execution breakdown recorded only. No source implementation, workflow dispatch, APK build/signing or installation is claimed.

**Immediate action:** Device 1 performs steps 1–3 as a read-only audit, then implements the shortest safe critical path.

## MILESTONE EXECUTION OPERATING STANDARD — FASTEST SAFE, HIGHEST-VERIFIABLE-QUALITY — 27 DECEMBER 2026

This standard governs execution of the next personal-use PMS APK milestone and future work within that milestone. It records the user's requested way of working.

1. **Single active developer:** Device 1 in `PeareMichael/Syntax` is the sole active developer, integrator, test owner and acceptance authority. Device 2 in `PeareMichael/Syntax-plugin-foundation` is read-only reference/source archive only. Preserve its history; do not make parallel changes, bulk-copy code or merge repositories.
2. **Critical-path priority:** Work in dependency order and address only gaps that block the minimum safe personal-use PMS APK. Defer optional features and polish until the release-critical path is complete.
3. **Batch and reuse:** Group related read-only audits, implementation work and tests; reuse existing verified components and evidence where the exact source revision still matches. Avoid duplicate work.
4. **Quality gates throughout:** Review security, compatibility and regression risk before changes; run focused checks after changes and batch the relevant full suite against the exact candidate commit. Repair failures and rerun affected checks.
5. **Preserve installed-app continuity:** Do not change package identity, signing identity, app data compatibility, browser behaviour, updater protocol or update trust without an explicit approved plan and evidence.
6. **Evidence-led reporting:** Record exact branch, commit, paths, test commands/counts/results, CI run IDs, artifact identifiers/digests, blockers, decisions and next actions. Classify each acceptance item PASS / FAIL / BLOCKED / NOT RUN. Read back every GitHub record and verify the exact saved branch/path/commit before claiming it is saved.
7. **Autonomous routine decisions:** The assistant chooses routine technical, architecture, sequencing and test-repair details within the approved scope. Minimise questions and status interruptions; ask only for essential missing input or a genuine blocker.
8. **Approval boundaries remain binding:** This operating standard is not approval to dispatch a personal release workflow, build or sign an APK, install on a device, publish, deploy, merge, migrate production contracts, enrol trust or perform irreversible/external actions. Stop for the required explicit approval before each gated action.
9. **Physical-device boundary:** The user performs physical-device installation and acceptance. No emulator testing and no claim that the assistant operated the phone.
10. **Honest completion:** Optimise for the fastest safe route and the highest verifiable quality. “Perfect” is an aspiration, never a guarantee; report only what exact evidence proves.

**Execution sequence:** baseline audit → PMS gap audit → release workflow/source/version reconciliation → minimum critical implementation → focused and full relevant tests → exact-candidate release validation → explicit APK build/signing approval → user-run device acceptance.

**Current status at entry:** operating standard saved as governance; engineering audit is the next action. No APK build/signing or release operation is authorised by this standard.

## DEVICE 1 PERSONAL-APK BASELINE AND PMS GAP AUDIT — 27 DECEMBER 2026

**Audit scope:** live Device 1 product candidate, PR #23, PMS source/UI/persistence/review pipeline, release workflow and exact-head CI. Read-only audit only; no product source or release workflow changed.

### Exact baseline

- Candidate source branch: `device-1/package-inventory-preflight-2026-12-26`.
- Candidate HEAD: `20685da4edbfc4db1288d79d38746616b4f638d0`.
- PR: [#23 — Draft: PMS package verification, trust and preflight foundation](https://github.com/PeareMichael/Syntax/pull/23), OPEN / DRAFT / UNMERGED; base branch `integration/pms-diagnostics-e2e-2026-12-26`.
- App identity from this exact source: `com.pearemichael.syntax`, versionCode `4`, versionName `0.2.2`.
- Manifest registers `PluginManagementActivity` as non-exported. `MainActivity` exposes it through the browser menu's Plugins action.
- The candidate branch and PR are not merged into the release workflow's pinned source. No branch switch, merge or dispatch was performed.

### PMS gap matrix — source inspection, not device acceptance

| Area | Evidence-based status | Finding |
|---|---|---|
| Built-in PMS navigation/UI | **IMPLEMENTED — source only** | Browser menu opens the internal Plugin Management screen. |
| Persisted plugin records | **IMPLEMENTED — source only** | App-private local repository stores and reads plugin metadata. |
| Package intake and private staging | **IMPLEMENTED — source only** | Document picker, bounded copy, digest and private staging exist. |
| Strict archive / manifest preflight | **IMPLEMENTED — source only** | Strict ZIP inventory and manifest validation are connected to package review. |
| Publisher signature/trust review | **PARTIAL** | Verifier and host-owned trust store exist; no complete user-facing trusted-publisher enrollment/review flow or production trust policy acceptance was established by this audit. |
| Explicit package consent | **IMPLEMENTED — source only** | Consent is bound to exact package identity/version/digest and persisted. Consent is not admission or installation. |
| Host admission decision | **PARTIAL / READ-ONLY** | Host review service reports eligibility for a separate decision; it explicitly does not admit or install. |
| Real package installation / atomic activation / rollback | **ABSENT in production source** | Transaction journal and staging recovery are present, but their own comments and APIs explicitly state they do not install. Install adapter/coordinator found only under test sources. |
| Plugin execution / runtime / lifecycle dispatch | **ABSENT in production source** | No production plugin runtime/loader/broker or execution dispatcher found in the candidate tree. |
| Capability permission records | **IMPLEMENTED — source only** | Allow/deny/revoke decisions persist and default to denied. |
| Runtime capability enforcement | **ABSENT / NOT PROVEN** | No production runtime exists to enforce the stored decisions. UI text correctly says decisions do not execute code. |
| Enable / disable | **METADATA ONLY** | Current screen explicitly says these actions only change a PMS metadata flag; no plugin code is started or stopped. |
| Removal | **METADATA ONLY** | Current remove action deletes the PMS record only; it does not remove an installed plugin package. |
| Diagnostics end-to-end | **NOT IMPLEMENTED / NOT PROVEN** | No ordinary plugin execution and host report path exists in this candidate source. |
| Startup review/rollback recovery | **IMPLEMENTED — source only** | Bounded journal/recovery and staged-data cleanup logic are connected to PMS startup. |

The current PMS Activity itself describes the screen as a metadata manager that does not load, execute or install plugin code. The current review coordinator and transaction journal likewise explicitly disclaim admission, installation, enablement and execution. These are important honest boundaries, not defects to hide with labels.

### Exact-head verification evidence

- Unit-test workflow [52057065627](https://github.com/PeareMichael/Syntax/actions/runs/52057065627): **SUCCESS** on exact HEAD `20685da4edbfc4db1288d79d38746616b4f638d0`. Job executed `testDebugUnitTest`; 15 XML report files were uploaded as artifact `17955081351`. The report contents/test count were not parsed in this audit, so no test count is asserted.
- The same workflow compiled Android instrumentation test sources only. **Instrumentation tests were not executed**; no emulator/device was used.
- Contract-validation workflow [52057065616](https://github.com/PeareMichael/Syntax/actions/runs/52057065616): **SUCCESS** on the same exact HEAD.
- These runs verify the candidate source/CI checks only; they do not prove rendered UI, actual plugin installation/runtime, or physical-device acceptance.

### Release workflow and compatibility risks

- Existing `.github/workflows/android-browser-personal-release.yml` blob at audit time: `525c0564f48e568f993224c741a938f2fb2d5609`.
- Workflow checkout is pinned to old source commit `0d3045c28aa98aa54447e26b4c11f8924f8a515a`, not candidate HEAD `20685da4edbfc4db1288d79d38746616b4f638d0`.
- Workflow hardcodes package `com.pearemichael.syntax`, versionCode `4`, versionName `0.2.2`, and an existing signing certificate/updater public-key continuity check. The Gradle source metadata also says versionCode 4 / versionName 0.2.2.
- The workflow is therefore a stale source-pin candidate for this milestone and must not be dispatched as-is. An update APK must have a versionCode higher than the version installed on the owner's device; the installed version and signer have not been independently read from that device in this audit.
- No secret values were read or recorded. No key was generated/changed. No workflow dispatch, APK build/signing, install, publication or release was performed.

### Fastest safe implementation direction

1. Freeze the exact source baseline and preserve PR #23 as an unmerged candidate until its review/branch integration is deliberately resolved.
2. Complete the release/updater and version-history audit, including the actual release tags/assets and all existing package/update compatibility assumptions.
3. Split the remaining work into two honest scopes: (A) a personal-use APK that includes the built-in PMS management/review UI with only source-proven supported operations; (B) full secure plugin installation, execution, capability enforcement, Diagnostics and package removal. Scope B is substantially larger and is not present in the audited production source.
4. Do not label review/consent/metadata toggles as installed, running, enforced or removed plugins. Keep all unavailable runtime operations visibly unavailable until implemented and tested.
5. Resolve the target scope and exact candidate source/version before any release workflow correction. Then implement only the minimum changes required for the agreed safe personal-use milestone and test the exact candidate.

**Audit status:** baseline and PMS source gap map RECORDED. Full release/updater history audit and final minimum-scope selection remain IN PROGRESS. No product source was changed by this audit. No APK build/signing approval has been requested or exercised.



## PERSONAL PMS APK AUDIT REFRESH — EXACT TEST REPORT AND RELEASE WORKFLOW CORRECTION — 27 DECEMBER 2026

This refresh supersedes only the earlier audit statements below where newer exact evidence is now available. It does not change the product scope or approval boundaries.

### Exact-head test report inspected

- Candidate remains Device 1 branch `device-1/package-inventory-preflight-2026-12-26`, exact HEAD `20685da4edbfc4db1288d79d38746616b4f638d0`, PR #23 OPEN / DRAFT / UNMERGED.
- Unit workflow `52057065627` completed SUCCESS on that exact head. Artifact `17955081351` was downloaded and all 15 XML reports were parsed: **222 tests, 0 failures, 0 errors, 0 skipped**.
- The same workflow's Android instrumentation test-source compilation step completed SUCCESS. Instrumentation tests themselves were NOT RUN.
- Contract workflow `52057065616` completed SUCCESS on the same exact head, including Python schema/semantic validation and independent Ajv cross-validation.
- These are source/CI checks only. No APK assembly/signing, emulator, physical-device test, actual plugin admission/install/runtime or end-to-end Diagnostics execution occurred.

### Release workflow source reconciliation

Three distinct workflow/source states must not be conflated:

1. Default-branch workflow blob `525c0564f48e568f993224c741a938f2fb2d5609` still checks out old source commit `0d3045c28aa98aa54447e26b4c11f8924f8a515a`. That exact source has package `com.pearemichael.syntax`, versionCode 4 / versionName 0.2.2, but it does **not** contain `PluginManagementActivity` and its browser menu has no Plugins action. Do not use this pin for the PMS APK.
2. The candidate PR-head workflow copy asserts versionCode 2 / versionName 0.2.0 and asset `syntax-0.2.0.apk`, which conflicts with that candidate's actual Gradle metadata versionCode 4 / versionName 0.2.2. Do not dispatch that copy.
3. The milestone branch workflow has now been corrected to check out the exact PMS-enabled candidate commit `20685da4edbfc4db1288d79d38746616b4f638d0`; its metadata assertions and artifact names remain aligned to versionCode 4 / versionName 0.2.2 and the existing signing/updater public-key checks.

Workflow correction evidence:
- Path: `.github/workflows/android-browser-personal-release.yml`
- Branch: `milestone/device-1-host-autonomous-remaining-work-2026-12-26`
- Commit: `63b85fc824cd6cc42398f2e906309a2cea305b89`
- Blob SHA read-back verified: `583a2a2d9664ea990c7db93495b0718fba969a9f`
- Exact source pin and version assertions were re-read and verified.
- This is a prepared milestone-branch workflow only. The default-branch workflow has not been changed, no workflow was dispatched, and no signing secret was read or modified.

### Current acceptance status and next safe work

- PMS UI/navigation, persistent metadata, bounded private staging, strict package preflight, publisher signature/trust checks, explicit consent records and journal recovery are present in candidate source.
- Package admission remains read-only; production installer/atomic activation, plugin runtime/broker, enforced capabilities, actual execution, Diagnostics invocation/report storage and package-byte removal are absent or not proven. UI enable/disable and removal remain metadata-only and must continue to be described honestly.
- Current source version is 4 / 0.2.2. The user's actually installed version and installed signer have not been independently read from the physical device; therefore upgrade-in-place eligibility is NOT YET VERIFIED.
- Next: finish the release/updater history and owner-install baseline audit; confirm whether this milestone is the bounded personal-use PMS management/review build or whether the user expects full real plugin installation/runtime before APK handoff. Do not expand into production runtime/contract migration without resolving its separate approval and security requirements.
- **Status:** source/CI baseline and PMS gap audit RECORDED; milestone-branch workflow prepared and read-back verified; release baseline and minimum-scope acceptance remain IN PROGRESS. APK build/signing remains NOT STARTED and requires separate explicit approval.


---

## DUAL INSTALL-READINESS PROGRAMME — SYNTAX SELF-UPDATE + PLUGIN INSTALLATION — 27 DECEMBER 2026

**Owner objective confirmed:** SYNTAX must be able to install (A) future SYNTAX application updates through its own built-in updater and (B) compatible plugins through its own Plugin Management System. These are two distinct installation pipelines, developed in parallel under Device 1 and Device 2 ownership, then qualified together where their integration dependencies meet.

This section is an explicit extension and clarification of SM-01 / SM-02. It supersedes any earlier temporary direction that Device 2 is read-only or maintenance-only. It does not erase historical evidence, change repository ownership, or grant any protected-action approval.

### 1. Target end state

**A. SYNTAX self-update pipeline — Device 1 owns**

A future SYNTAX version can be prepared using a repeatable release procedure and then discovered, downloaded, cryptographically verified and offered for installation from the already-installed SYNTAX app. Android remains the final package installer. The update must preserve the established application identity, signing certificate, updater publisher identity, user data/settings and approved browser experience.

**B. Plugin installation pipeline — Device 1 host + Device 2 package**

A plugin built from the reusable Device 2 foundation can be packaged reproducibly, handed off with provenance and digest, discovered/imported by SYNTAX, independently validated and trusted by Device 1, reviewed with the user, and installed/managed by the actual host PMS. Plugin execution is a separate consent/permission-controlled stage and must never be implied by package readiness or installation.

These pipelines share release discipline and evidence standards but are not interchangeable: app updates are Android application packages governed by the SYNTAX updater; plugins are separate packages governed by the host PMS.

### 2. Parallel workstream allocation

| Workstream | Owner | Required deliverable | Completion evidence |
|---|---|---|---|
| A1 — Updater source/version baseline | Device 1 | Correct source branch, monotonically increasing version metadata, package identity and update compatibility | Exact source commit and metadata read-back |
| A2 — Reusable update build procedure | Device 1 | Repeatable workflow that builds APK, checks existing Android signer continuity, validates APK integrity and creates a signed updater manifest | Exact workflow run, APK metadata, signer fingerprint, manifest signature and SHA-256 |
| A3 — Update publication/discovery readiness | Device 1 | Correctly paired APK + manifest at the release location expected by the installed updater | Published asset URLs and installed-app discovery test; publication only after explicit approval |
| A4 — In-app update acceptance | Device 1 prepares; user performs device acceptance | Installed SYNTAX discovers, downloads, verifies and offers the new version for Android installation | Exact candidate version, digest/signature checks, user-reported successful update and continuity checks |
| B1 — Universal foundation and SDK | Device 2 | Reusable plugin template, SDK, lifecycle/protocol conventions and examples | Exact-head plugin-side tests and template conformance |
| B2 — Installable plugin package | Device 2 | Minimal ordinary test plugin and Universal Diagnostics, both using the same template and accepted package profile | Reproducible package bytes, manifest, inventory, provenance, SHA-256 and negative fixtures |
| B3 — Contract and interface compatibility | Device 1 leads host contract; Device 2 reviews as consumer | One accepted, pinned host/plugin contract, schemas, capabilities and package profile | Explicit owner decision before production migration; matching version pins and conformance evidence |
| B4 — Plugin publisher handoff | Device 2 supplies public metadata/proofs; Device 1 owns trust | Complete verifiable publisher statement, signature format and package handoff without transferring private keys | Device 1 verifies publisher identity/signature against host-controlled trust policy |
| B5 — Host install and runtime | Device 1 | Actual host admission, consent, secure install/rollback, runtime, capability enforcement, lifecycle and removal | Host-side exact-head tests and real host-to-plugin integration evidence |

### 3. Recommended execution sequence

**Track A — Device 1 self-update (parallel critical path)**

1. Re-audit the installed updater's actual manifest schema, release discovery rules, asset naming/location, version comparison, publisher key and Android signer continuity. Preserve existing keys and package identity.
2. Reconcile the current 0.2.5 preparation branch against the real SYNTAX product source. The recorded preparation checkpoint is branch `device-1/syntax-0.2.5-updater-preparation-2026-12-27`, tip commit `6f5c17ac877c61458fbcda1d03c2aee63fe0c2c7`; it contains versionCode 7 / versionName 0.2.5 and workflow metadata changes. This is a preparation checkpoint only, not a successful build or installable candidate.
3. Review workflow inputs, source checkout, version assertions, artifact paths, signing checks, manifest generation and failure handling. Correct any discrepancy before dispatch.
4. Run non-signing/source checks first. APK build/signing remains behind its separate explicit approval checkpoint.
5. After approval, build and inspect the exact APK and signed manifest. Verify package ID, version, Android signer certificate, updater publisher signature, APK SHA-256 and manifest-to-asset correspondence.
6. Prepare the release containing both assets. Do not publish it until explicit publication approval is obtained.
7. Once an approved release exists, test discovery and download from the already-installed SYNTAX updater. Verify all checks occur before Android installation is offered.
8. User performs installation and reports the result. Verify version increase, app launch, data/settings continuity, browser behaviour and unchanged approved toolbar.
9. Freeze the proven steps as the **SYNTAX Self-Update Template**: version bump, build inputs, signing continuity checks, manifest generation, asset naming, release layout, discovery test, verification checklist and rollback/recovery notes. Future updates reuse this template and change only versioned release inputs unless a verified defect requires revision.

**Track B — Device 2 plugin readiness (parallel critical path)**

1. Re-audit the live Device 2 branch, all five required cycle records, current template/SDK/Diagnostics sources, CI and package outputs. Re-verify old cycle completion claims against exact commits.
2. Preserve the completed universal template baseline; continue the active Device 2 workstream rather than redesigning the template without a concrete defect.
3. Complete SDK lifecycle/protocol hardening and a minimal non-Diagnostics plugin. Complete Universal Diagnostics as an ordinary plugin using the same template.
4. Align manifests, package layout, archive inventory and version pins with the host package profile. Keep contract-dependent finalisation explicitly blocked until Device 1's production contract is accepted.
5. Complete report schema, privacy/redaction fixtures, stable result identifiers and host-mediated publisher interface conformance. Plugin code must not receive host trust, storage or publication authority.
6. Produce deterministic packages and a complete handoff: exact source commit, package version, manifest/schema/contract pins, package SHA-256, provenance, test report, known limitations and negative test fixtures.
7. Rebuild/revalidate the package after any material source or contract change. Plugin-side simulation is not evidence of host installation or execution.

**Track C — Device 1 host PMS readiness (continues alongside Track B)**

1. Continue Device 1's host-owned admission, publisher trust, explicit consent, installation transaction, rollback, runtime/broker, capability enforcement, lifecycle, Diagnostics dispatch/report validation/storage and removal work.
2. Resolve the production contract with explicit owner acceptance before changing the host production pin or migrating production code. Device 2 reviews and conforms; it does not control host authority.
3. Independently inspect and validate Device 2's exact package bytes and metadata. Device 1 alone makes trust, admission, consent, install and execution decisions.
4. Keep unsupported operations unavailable rather than representing metadata-only state as installed, running or removed.

### 4. Matched readiness and joint integration gates

**SM-01A — Self-update candidate readiness (Device 1):**
- [ ] Exact source branch/commit and version metadata verified.
- [ ] Existing package ID, Android signer and updater publisher key continuity preserved.
- [ ] Workflow source, build inputs and artifact paths reviewed.
- [ ] APK and signed manifest built only after explicit build/signing approval.
- [ ] APK signature, certificate fingerprint, manifest signature, package/version and SHA-256 independently checked.
- [ ] Paired APK/manifest release assets prepared; publication approval remains separate.
- [ ] In-app discovery/download/verification/Android-install offer tested against an approved candidate.
- [ ] User-run update-in-place and app/browser/data continuity recorded.
- [ ] Reusable Self-Update Template documented and read-back verified.

**SM-01B — Plugin-ready package gate (Device 2 with Device 1 contract review):**
- [ ] Universal template/SDK baseline preserved and exact current state verified.
- [ ] Minimal non-Diagnostics plugin and Universal Diagnostics conform to the same template.
- [ ] Five-cycle records reconciled with exact evidence; host-dependent Cycle 3 acceptance remains pending until real host testing.
- [ ] Accepted contract/package/schema pins applied without unilateral production migration.
- [ ] Package builder/inspector, deterministic output and hostile/negative fixtures pass.
- [ ] Publisher interface and report privacy/redaction contracts pass plugin-side conformance.
- [ ] Exact package artifacts, provenance, SHA-256 and reproducible handoff are complete.
- [ ] Device 2 exact-head plugin CI passes.

**SM-01C — Host-ready gate (Device 1):**
- [ ] Host trust, signature verification and fail-closed admission are implemented and tested.
- [ ] Explicit user consent and host-enforced capability grant/deny/revocation are implemented.
- [ ] Secure install, atomic activation, rollback, stop, disable and package-byte removal are implemented and tested.
- [ ] Host-controlled runtime/broker/lifecycle and Diagnostics dispatch are implemented and tested.
- [ ] Host validates, sanitises and stores reports with provenance.
- [ ] Exact-head host tests and security regression CI pass.
- [ ] PMS UI and records represent actual state rather than simulation or metadata-only claims.

**SM-02 — Joint integration and end-to-end qualification:**
Only after the relevant self-update and plugin/host readiness gates are met:
1. Freeze exact Device 1 and Device 2 commits and all contract/schema/fixture pins.
2. Verify Device 2 package provenance and digest independently on Device 1.
3. Run the real host sequence: intake → package validation → publisher trust → admission → consent → install → start → bounded interaction → Diagnostics → host report validation/storage → stop/disable → removal.
4. Run negative cases for tampering, invalid/untrusted publisher, unsupported contract, denied/revoked capabilities, malformed messages, timeout, crash/recovery, privacy violations and failed removal.
5. Run the updater acceptance sequence separately: release discovery → paired asset download → manifest/publisher verification → APK digest and Android signer verification → Android install offer → user-run update → continuity checks.
6. Record two separate acceptance reports and one combined integration report. Do not conflate app-update success with plugin-install success.
7. Preserve the approved browser toolbar and existing app data/signing/updater identity throughout.

### 5. Reusable operating templates

After successful evidence-based acceptance, maintain two reusable procedures under Device 1's authoritative project records:

- **SYNTAX Self-Update Template:** repeatable preparation, build, signing verification, manifest, release asset pairing, discovery, download, verification, install and post-update checks.
- **SYNTAX Plugin Installation Template:** repeatable template-based plugin creation, deterministic packaging, provenance/digest, host contract validation, publisher trust, admission, user consent, install, permissions, runtime, update/rollback where supported, diagnostics and removal.

A template is marked proven only after its complete end-to-end acceptance flow has passed. Until then, label it draft/preparation/partially verified and list the exact unproven steps.

### 6. Governance, sequencing and approval boundaries

- Both workstreams proceed in parallel; do not force equal percentages or block independent work unnecessarily.
- Device 1 remains the sole owner of the Android host, updater, PMS trust/admission/installation/runtime and host acceptance.
- Device 2 remains the owner of the universal plugin template, SDK, plugin implementations, package tooling and plugin-side tests/handoff.
- Keep repositories separate; no wholesale merge or silent copying of unreviewed code.
- Preserve the approved SYNTAX browser toolbar and installed-app identity/signing/updater keys.
- No production contract migration, real publisher enrolment/trust-root change, package admission/install, plugin execution/capability grant, APK build/signing, merge, release, deployment or external publication without the applicable separate explicit approval.
- User performs physical-device installation and acceptance; no emulator testing.
- Record exact commits, workflow runs, tests, package digests, signatures, approvals, limitations and user-reported outcomes. Read back every saved update before claiming completion.

### 7. Current checkpoint and immediate next actions

- **Device 1 updater preparation:** branch `device-1/syntax-0.2.5-updater-preparation-2026-12-27`, recorded tip `6f5c17ac877c61458fbcda1d03c2aee63fe0c2c7`; version metadata is prepared, but no 0.2.5 build, release publication or in-app update acceptance is evidenced.
- **Device 1 host PMS:** continues the host-owned SM-01 readiness work. The latest verified host evidence must be rechecked against the live branch before using any test totals or declaring readiness.
- **Device 2:** the universal template baseline is complete, but Device 2 remains active. The Diagnostics package previously inspected was not host-installable: placeholder signature, publisher trust not evaluated, host test blocked and `hostInstallable=false`; its recorded Host API minimum 1.1.0 does not match the previously audited Device 1 API 1.0.0 baseline. Reconcile live exact heads and obtain the accepted contract before final package qualification.
- **Immediate next action — both devices:** re-audit exact live branches/commits and outstanding approvals; Device 1 continues updater workflow/source review and host PMS implementation; Device 2 continues the five-cycle closeout, minimal plugin, Diagnostics, package and compatibility preparation. No release, APK build/signing, plugin installation or execution is implied by this plan update.

**Programme completion:** the SYNTAX self-update template and plugin installation template are separately proven, Device 1 and Device 2 readiness gates pass, SM-02 joint integration passes, and the user's physical-device acceptance is separately recorded.


---

## BASELINE CLARIFICATION AND MILESTONE WORK PHASES — 0.2.4 UPDATE + PLUGIN DELIVERABLES — 27 DECEMBER 2026

**Owner clarification (authoritative planning decision):** The user has SYNTAX **0.2.4 installed** and identifies it as the current working baseline. The user reports that this installed version already contains a functioning Plugin Management System and plugin installer. Planning must therefore treat 0.2.4 as the existing host/product baseline, not as an app that needs its PMS or installer rebuilt from scratch. This is an owner-reported physical-device baseline; the assistant has not independently inspected the device. Preserve the installed app identity, signing continuity, data and approved browser UI.

**Corrected responsibility split:**
- **Device 1 (PeareMichael/Syntax):** create, complete and verify the reusable **SYNTAX Self-Update Template** so future SYNTAX versions are published in the correct format and are discoverable by the updater already present in the installed app. Audit the existing 0.2.4 PMS/installer for compatibility with incoming plugins and fix only demonstrated gaps required for integration; do not rebuild functioning PMS features unnecessarily.
- **Device 2 (PeareMichael/Syntax-plugin-foundation):** produce two actual plugins using its reusable foundation, in this order: (1) the minimal ordinary test plugin, then (2) the proper Universal Diagnostics plugin. Complete their package artifacts and plugin-side evidence for intake by the existing SYNTAX PMS.
- **Joint:** integrate and verify both pipelines against the existing 0.2.4 baseline. App self-updates and plugin packages remain distinct installation workflows.

### Milestone SM-01A — Device 1: SYNTAX Self-Update Template

**Purpose:** Make future SYNTAX app updates consistently prepared and discoverable by the updater already contained in the installed 0.2.4 baseline.

**Work phases**
1. **A1 — Baseline and updater contract audit:** identify the actual updater code and exact manifest schema, discovery endpoint/release lookup, required asset names/locations, version ordering, publisher-key verification, APK digest checks, Android package/signing continuity and failure behaviour. Record the 0.2.4 compatibility baseline. Do not assume a GitHub Release is discoverable until its exact format is proven from source.
2. **A2 — Template design:** define the repeatable version-bump inputs, release metadata, APK/manifest pairing, asset naming, publication layout, integrity/signature requirements, validation steps and rollback/recovery notes. Keep private signing material out of source and logs.
3. **A3 — Automation and validation:** implement or adapt the repeatable workflow and template documentation. Add non-signing checks for version consistency, package ID, workflow source pin, asset naming, manifest schema and release pairing. Keep the workflow on the correct candidate branch and do not silently change the default branch.
4. **A4 — Candidate build evidence:** after separate explicit approval for build/signing, build the exact candidate, verify APK package/version and Android signer continuity, verify updater-manifest signature and APK SHA-256, and preserve the exact workflow run and artifact evidence.
5. **A5 — Discovery qualification:** after separate explicit publication approval, publish the paired assets in the location expected by the installed updater. Test discovery and download from the existing app; verify signature/digest checks happen before Android installation is offered.
6. **A6 — Owner update acceptance:** user performs the update on the physical device. Record user-reported install success, version transition, app/data/settings continuity and browser regression checks. No emulator testing.
7. **A7 — Reusable template closeout:** freeze the exact proven procedure, inputs, workflow, manifest schema, release layout, checks and recovery steps. Mark it PROVEN only after the complete owner-device flow succeeds; otherwise retain DRAFT/PARTIALLY VERIFIED and list the missing evidence.

**SM-01A exit:** reproducible update preparation plus verified in-app discovery/download/verification and user-run update-in-place evidence. A workflow file or successful CI alone does not prove discoverability.

### Milestone SM-01B — Device 2: Actual plugin production

**Purpose:** Deliver both actual plugin products for the existing SYNTAX 0.2.4 Plugin Management System. The minimal test plugin is first; Universal Diagnostics is second. They are both required deliverables.

**Work phases**
1. **B1 — Source and contract re-audit:** verify exact Device 2 branch/HEAD, universal template and SDK baseline, existing plugin sources, five-cycle records, current Device 1 host contract and package profile. Preserve completed foundation work; do not redesign it without a concrete defect. Resolve compatibility differences explicitly rather than silently changing production contracts.
2. **B2 — Minimal test plugin implementation:** complete a deliberately small, ordinary non-Diagnostics plugin using the universal template and SDK. Finalise its manifest, entry point, lifecycle behaviour, requested capabilities (minimum necessary), package layout and deterministic build. Keep its behaviour synthetic and bounded. Produce positive and negative plugin-side fixtures.
3. **B3 — Minimal test plugin qualification:** run template conformance, manifest/schema validation, package inventory/ZIP checks, lifecycle/protocol tests, reproducibility checks and exact-head CI. Produce the package, SHA-256, source commit, contract/schema pins, provenance and a concise handoff. Label it plugin-side ready only; Device 1 must still independently admit and install it.
4. **B4 — Universal Diagnostics implementation:** complete the proper Diagnostics plugin as an ordinary second plugin built from the same universal template—not a privileged host component. It requests only the accepted diagnostics capability and uses the host-mediated interface. It must not read private host data directly, bypass consent, store or publish reports itself, or receive host trust authority.
5. **B5 — Diagnostics qualification:** complete report schema/version pins, privacy and redaction fixtures, stable result identifiers, bounded request/response and error handling, package inventory, deterministic build, conformance and negative tests. Produce exact package digest, provenance, source commit, contract pins and test evidence.
6. **B6 — Reproducible handoff:** deliver both separately versioned packages and complete metadata/evidence to Device 1. Device 2 does not claim Android installation, host trust/admission, permission enforcement, plugin execution or physical-device acceptance.

**SM-01B exit:** both packages exist and pass their plugin-side checks; the minimal plugin is ready before Diagnostics; each handoff is reproducible and pinned. Neither package is called host-installable until Device 1 proves it through the real PMS.

### Milestone SM-01C — Device 1: Existing PMS compatibility and gap-only host preparation

**Purpose:** Use the already-installed 0.2.4 PMS and installer as the starting point. Establish what is already functional, then close only the gaps needed to intake and safely manage the two Device 2 plugins.

**Work phases**
1. **C1 — 0.2.4 baseline mapping:** map existing PMS screens, package intake, manifest/profile validation, publisher trust, consent, installation transaction, runtime, capability controls, persistence, update/rollback and removal against actual source and available owner evidence. Distinguish user-reported physical-device behaviour from source/CI proof.
2. **C2 — Compatibility contract:** compare the 0.2.4 host's actual API/package/capability support with Device 2's minimal plugin and Diagnostics requirements. Record exact compatible and incompatible fields. Any production contract migration requires a separate explicit owner decision.
3. **C3 — Gap-only implementation:** fix only verified host gaps required for safe intake, validation, trust, consent, installation, runtime and removal of the two plugins. Reuse existing working components. Do not replace or duplicate the existing PMS/installer.
4. **C4 — Host-side tests:** add targeted tests for each identified gap, including invalid package, unsupported API/capability, untrusted publisher, denied permission, interrupted install/rollback and safe removal. Run the relevant exact-head host CI. Instrumentation-source compilation is not an executed device test.
5. **C5 — Host readiness report:** record the precise baseline, reused components, changed files, tests, known limitations and package-specific readiness. Device 1 alone determines host trust, admission, consent, install and execution eligibility.

**SM-01C exit:** existing 0.2.4 PMS is mapped and preserved; only necessary gaps are repaired and evidenced; host compatibility decisions are explicit. No claim of real plugin acceptance without real host evidence.

### Milestone SM-02 — Joint integration against the 0.2.4 baseline

**Prerequisite:** SM-01A update candidate and template work, SM-01B both plugin packages and SM-01C host compatibility/gap work have reached their applicable readiness gates. Protected actions remain separately approval-gated.

**Work phases**
1. **I1 — Freeze inputs:** pin Device 1 and Device 2 source commits, package digests, manifests, schemas, SDK/API versions, test fixtures and workflow runs. Independently recompute package digests on the host side.
2. **I2 — Minimal plugin host intake:** use the existing SYNTAX PMS to import/inspect the minimal test package; verify compatibility and publisher/trust policy; show and obtain required user consent; install only after approval. Verify list/detail/persistence and safe stop/disable/removal.
3. **I3 — Minimal plugin bounded execution:** only after separate explicit approval for the exact synthetic test plugin execution, verify the approved bounded behaviour, capability denial/allowance, lifecycle, error handling and removal. Each execution test requires fresh explicit approval.
4. **I4 — Diagnostics host integration:** apply the same independent host validation and consent flow to Universal Diagnostics. After separate explicit approval for its exact execution test, invoke it through the real host runtime/broker, validate the privacy-filtered report in the host and verify report storage/provenance and cleanup.
5. **I5 — Negative/security qualification:** test tampering, invalid/untrusted publisher, incompatible API/capability, malformed package/message, denied/revoked permission, timeout/crash, interrupted install, rollback and failed removal. Record PASS/FAIL/BLOCKED/NOT RUN with exact evidence.
6. **I6 — Self-update flow qualification:** separately test approved release discovery, paired asset retrieval, manifest/publisher verification, APK digest and Android signer checks, Android installation offer and user-run update. Keep this workflow distinct from plugin installation.
7. **I7 — Combined closeout:** issue separate Self-Update and Plugin Integration reports plus a combined milestone report. Record remaining gaps and exact next action; do not collapse source CI, host tests and physical-device acceptance into one status.

**SM-02 exit:** both distinct installation pipelines have evidence-backed end-to-end results against the 0.2.4 baseline, with any protected or user-operated steps separately approved and recorded.

### Milestone SM-03 — Reusable template closeout and future-operation readiness

1. **M1 — Self-Update Template closeout:** document the proven versioning, build, signing verification, manifest, asset pairing, release/discovery, update and recovery procedure. Mark proven only if the full update flow passed.
2. **M2 — Plugin Installation Template closeout:** document the proven plugin authoring, manifest, deterministic packaging, provenance/digest, compatibility, host trust/admission, consent, installation, execution approval, permissions, lifecycle, update/rollback where supported and removal procedure. Mark proven only after both plugin types have passed the applicable real-host flow.
3. **M3 — Regression and maintenance rules:** define how future app releases and future plugins reuse the templates, how contract/version changes are reviewed, how signing identity is preserved, and how CI and physical-device evidence are refreshed.
4. **M4 — Final acceptance record:** publish exact repository branches/commits, package digests, release references, tests, user-reported device outcomes, known limitations and approvals. No release, merge or external publication without its separate approval.

**SM-03 exit:** two separately proven reusable templates (or explicitly labelled partial templates if an acceptance step remains unproven), complete evidence records and a clear repeatable path for future SYNTAX updates and plugins.

### Immediate execution order and status discipline

- Device 1 proceeds with SM-01A and SM-01C in parallel: prioritise the self-update template/discovery path while mapping and preserving the existing 0.2.4 PMS; only implement demonstrated PMS compatibility gaps.
- Device 2 proceeds with SM-01B in order: minimal test plugin first, then Universal Diagnostics, both using the existing universal foundation.
- Do not block Device 2's independent plugin-side work while Device 1 resolves a host contract; clearly label any contract-dependent packaging as blocked pending the accepted pin.
- Do not claim 0.2.4 physical-device behaviour has been independently verified by the assistant. Treat it as the user's stated working baseline until exact source/test/device evidence is recorded.
- Do not rebuild the existing PMS/installer, change production contracts, build/sign APKs, publish releases, install plugins, execute plugins, grant capabilities, merge or deploy without the applicable explicit approval.
- On every pause, show the next DEVELOPMENT action and resume from the latest read-back-verified checkpoint.


---

## DEVICE 1 RESUMED — SELF-UPDATE TEMPLATE CHECKPOINT — 27 DECEMBER 2026 23:21 UTC

**Execution scope:** Device 1 resumed against the owner-reported installed SYNTAX 0.2.4 baseline. Device 2 was already active and was not restarted or modified by this action.

**Source audit:** On `device-1/syntax-0.2.5-updater-preparation-2026-12-27`, exact source commit initially audited: `6f5c17ac877c61458fbcda1d03c2aee63fe0c2c7`. Confirmed the existing updater queries the official GitHub latest-release API, requires the exact `syntax-update.json` release asset, verifies the RSA-signed manifest using the app-pinned public key, verifies APK digest/package/version/Android signer, and hands installation to Android for user confirmation. This confirms Device 1's task is a repeatable publishing/update template and end-to-end qualification, not rebuilding the updater or PMS.

**Device 1 changes saved and read back on its preparation branch:**
- Added `docs/SYNTAX_SELF_UPDATE_TEMPLATE.md` (blob `4e2cd005bbda08c9433a0cfd67e743090fb1317f`): DRAFT template, exact updater contract, per-release inputs, repeatable preparation checklist, fail-closed checks, approvals and current evidence gaps.
- Corrected `docs/UPDATE_MANIFEST_SPEC.md` (blob `2ac1bec95465ed16d5bfc707d5212c54b1646aca`): clearly distinguishes owner-reported installed baseline 0.2.4/versionCode 6 from preparation candidate 0.2.5/versionCode 7 and aligns planned tag/asset/acceptance references.
- Both files were fetched again from the branch after writing. The obsolete 0.2.4-as-candidate statement is absent.
- Latest preparation branch head at checkpoint: `616dca0d6fcddc44d71ef376b7ef76e8c56f9801`.

**Verified limitations / not done:** No workflow_dispatch run exists for the initial candidate source commit; Actions secret values cannot be inspected. No APK build/signing, release publication, app installation, merge or deployment was performed. The self-update template remains DRAFT. The exact workflow is a manual signed validation workflow that creates a one-day artifact; it does not publish a GitHub Release. Physical-device discovery and update acceptance remain pending and approval-gated.

**Next Device 1 actions:** (1) finish non-signing validation of version/asset/manifest consistency and workflow input repeatability; (2) audit whether the workflow's candidate values are maintained from one source or duplicated; (3) run permitted source-level checks without triggering build/signing; (4) request separate approval before any build/signing workflow; (5) request separate approval before release publication; (6) complete physical-device update acceptance only with owner participation.


## DEVICE 1 CONTINUED — SECRET-FREE UPDATE CONFIGURATION VALIDATION — 27 DECEMBER 2026 23:25 UTC

- Added `tools/validate_syntax_update_release_config.py`, a read-only validator. It compares Gradle application ID/version with workflow package/version, checks release tag and APK naming derivation, confirms the candidate exceeds the owner-reported 0.2.4 baseline, checks the signed APK URL expression and manifest asset naming, and confirms the signed build/publish steps remain separate.
- Added `.github/workflows/syntax-update-config-validation.yml`, a separate CI workflow with contents:read permission only. It runs Python validation on matching pushes/PRs and manual dispatch. It does not access signing secrets, build APKs, sign, publish, deploy, merge or install anything.
- Exact-head run **52187732821** completed **SUCCESS** on Device 1 branch commit `b9b7805f45c8b375d828a7fe3e341180179a6270`; job `validate-update-metadata` and its validation step succeeded. Logs show every metadata check passing.
- Template updated and read back: `docs/SYNTAX_SELF_UPDATE_TEMPLATE.md`, blob `2e0c9460ca2ea8d1540c9508dccf55fc54b04371`. It records the exact CI run and remaining DRAFT gates.
- Clarification: the earlier suspected APK-name mismatch was not a real defect. The literal `syntax.apk` pattern is used for redirect-host classification; the actual manifest APK URL validator accepts official GitHub release asset filenames ending in `.apk`, including `syntax-0.2.5.apk`. No updater production code change was made.
- No APK build/signing, release publication, device install, merge or deployment was run. Device 1 remains in self-update-template qualification; physical-device update acceptance is still pending.

**Next:** continue non-signing audit and add regression coverage for manifest/release metadata pairing where appropriate; then pause for the separate explicit build/signing approval before any signed candidate run. Release publication remains separately approval-gated.


---

## Device 2 new minimal host-test plugin and Diagnostics qualification — 27 December 2026

Device 2 has completed a new plugin-side qualification increment under SM-01 without changing Device 1 production code or moving host authority.

- Device 2 exact verified source/test/workflow head: `PeareMichael/Syntax-plugin-foundation@cecd7bd8e71ca5f7bd87f9997852fd292a0c700f`.
- Exact-head CI #314 [52187847441](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52187847441): **SUCCESS — 155 passed, 0 failed, 0 skipped**.
- New minimal non-Diagnostics plugin: `org.example.syntax.host-test` v`0.1.0`; requests only `ui.panel.present@1`; focused injected-client test and universal-template create/validate/package/inspect/blocked-report smoke pass.
- Minimal test package SHA-256: `2c3596eb262b440e0693a61aed3c1bc0c0e678e0723c473b02e1060adb9ac32e`; byte-for-byte reproduction passed across independent output directories.
- Universal Diagnostics package smoke also passed on the same exact head; package SHA-256 remains `2da34394159185d7a5c378c7f2c7fabd3f66716a172244eaeca9250964e774da`; report schema/privacy fixtures passed.
- Both package outputs are test-only: signature `TEST_PLACEHOLDER_NOT_A_SIGNATURE`, publisher trust `NOT_EVALUATED`, host test `BLOCKED`, `hostInstallable=false`. No package was installed or published.
- Device 2 five-cycle reconciliation: Cycles 1, 2 and 4 are locally verified complete; Cycle 3 local work is complete but real host install/lifecycle remains blocked; Cycle 5 local hardening is complete but host acceptance remains blocked. Device 2 Gate B / matched readiness is not yet complete.
- Detailed handoff and evidence: [Device 2 Minimal Host-Test Plugin and Diagnostics Handoff](https://github.com/PeareMichael/Syntax-plugin-foundation/blob/device-2/universal-plugin-foundation-2026-12-26/docs/handoffs/DEVICE2_MINIMAL_HOST_TEST_PLUGIN_HANDOFF_2026-12-27.md); Device 2 progress pointer: `docs/DEVICE_2_UNIVERSAL_DIAGNOSTICS_PROGRESS.md` on the same branch.

**Ownership and dependency unchanged:** Device 1 alone owns the accepted production contract, host package profile, trust/admission, consent, installation, runtime, capability enforcement and host report validation/storage. Device 2 remains pinned to contract `0.2.0-draft` / Host API `1.1.0`; Device 1's recorded baseline is `0.1.0-draft` / API `1.0.0`. Owner acceptance and a common immutable contract, plus the real host bridge/test-install route, remain outstanding. No speculative adapter or production contract migration is permitted.

Device 1's self-update and host PMS workstreams remain separate and were not modified by this Device 2 increment. No APK build/signing, trust enrolment, package installation, merge, release, deployment or external publication was performed or authorised.


## DEVICE 1 CONTINUED — UPDATER RELEASE-ASSET COMPATIBILITY + JVM REGRESSION CHECKPOINT — 27 DECEMBER 2026 23:28 UTC

**Baseline and scope:** Continue Device 1 self-update template work against owner-reported installed SYNTAX 0.2.4. Device 2 remains independently active; no Device 2 files or branch were changed.

**Important compatibility finding:** The installed updater has two different APK URL checks. `BrowserUpdateManifest.validateReleaseUrl` accepts official GitHub release APK filenames ending in `.apk`, but `BrowserUpdateChecker.isTrustedFinalUrl` restricts GitHub-hosted release asset paths to the literal `syntax.apk` or `syntax-update.json`. Therefore the previous 0.2.5 workflow asset name `syntax-0.2.5.apk` would be rejected by the network allowlist before download. Do not change the 0.2.4 updater's production code just to accommodate the candidate filename; use the already-supported stable asset name `syntax.apk`.

**Changes committed on `device-1/syntax-0.2.5-updater-preparation-2026-12-27`:**
- Updated `.github/workflows/android-browser-personal-release.yml` to set `APK_ASSET=syntax.apk`; release tag remains version-specific (`v0.2.5`). Commit `805e8b0af0e6c60b4735553d83b549c75542ddc8`.
- Updated `tools/validate_syntax_update_release_config.py` to enforce the exact installed-updater allowlist asset name. Final blob `378531b3ea3351ed38324df5b9a7f6237cb79b58`.
- Added a JVM regression assertion that `syntax-0.2.5.apk` is rejected by `BrowserUpdateChecker.isTrustedFinalUrl`, while existing tests preserve acceptance of `syntax.apk`. Test blob `ca8927b019986a836f817843dc889082a3a50dd7`.
- Updated `docs/UPDATE_MANIFEST_SPEC.md` and `docs/SYNTAX_SELF_UPDATE_TEMPLATE.md` to define the stable asset-name requirement and correct the manifest example to candidate 0.2.5 with `syntax.apk`.
- Enabled the existing no-emulator, no-APK-assembly JVM unit-test workflow on this Device 1 preparation branch. Workflow file blob `fad39598541c8671ed4a0c02d57d209a1c364bea`.

**CI evidence:**
- Secret-free update metadata validation succeeded on commit `eb5bb48de47ce55569ad753a565e9823df223a85`, run **52187909542**.
- Android JVM unit test workflow succeeded on exact branch head `99ca5fab260b088c7bdd9abc8d09a1ce90249b50`, run **52187933189**. JVM tests passed and instrumentation test sources compiled. This workflow did not assemble an APK, use an emulator, sign, publish, install or deploy. Test report artifact ID `18005734156`, SHA-256 `b60a98a8f27d5080dbb8b0c8784859896dd5ecd303174dadc02f78238f15a44c`.
- The self-update metadata validator had intermediate failed runs while its expected APK naming rule was being corrected; the later run above succeeded after the stable-name rule was implemented. The earlier failures are retained as history, not hidden.

**Current branch head:** `99ca5fab260b088c7bdd9abc8d09a1ce90249b50`.

**Still not done / approval gates:** No APK build/signing, no release publication, no app installation, no physical-device update acceptance, no merge or deployment. The self-update template remains DRAFT. The exact private signing secret values are not visible to repository read access and must only be verified through a separately approved signed validation workflow.

**Next Device 1 actions:** Continue non-signing review of the updater manifest/asset pairing, ensure the template's candidate checklist uses the fixed asset name consistently, inspect unit test report details if available, and prepare a final non-signing readiness summary. Ask for explicit approval before any build/signing; request separate approval before publishing a GitHub Release. Device 2's plugin work remains independent.


## DEVICE 1 FOLLOW-UP — BASELINE-AWARE TEMPLATE VALIDATION — 27 DECEMBER 2026 23:30 UTC

- Hardened the reusable validator so it no longer hardcodes the original 0.2.4 baseline. The signed workflow now declares `INSTALLED_BASELINE_VERSION_CODE=6`; the secret-free validator requires the candidate versionCode to be strictly greater than that declared installed baseline. Future releases must advance this input to the version actually installed before choosing a new candidate.
- Corrected the validator's shell-variable extraction to anchor exact variable names. A prior run failed because the unanchored `VERSION_CODE` regex also matched the suffix in `INSTALLED_BASELINE_VERSION_CODE`. This was a validator bug, not an app or workflow build failure; it has been fixed and re-run successfully.
- Final secret-free configuration validation: **SUCCESS**, run `52188198598`, exact head `c63b666bdb177185b9050f22fa93754107a581c1`.
- Final no-emulator Android JVM unit-test workflow: **SUCCESS**, run `52188198634`, same exact head `c63b666bdb177185b9050f22fa93754107a581c1`. JVM tests passed; Android instrumentation sources compiled; no APK was assembled and no emulator/device task ran. Report artifact ID `18005899761`, SHA-256 `fc5e22b3cbc23c1350cf760d52209fd14ad8f3d897197a64152dbb28944552d7`.
- The intermediate validator failure on `219267f1d2dbd36d7791e4a1dbf70b40b335917f` is retained in Actions history; final corrected validation on the later exact head passed.
- Device 1 branch head at this checkpoint: `c63b666bdb177185b9050f22fa93754107a581c1`.
- Still no APK build/signing, no release publication, no app install, no physical-device update acceptance, no merge or deployment. The template remains DRAFT pending the approval-gated signed validation and owner-device discovery/update test. Device 2 remains independent and active.


## DEVICE 1 — SELF-UPDATE TEMPLATE HARDENING CLOSEOUT CHECKPOINT — 27 DECEMBER 2026 23:40 UTC

**Scope:** Non-signing source audit, regression coverage and reusable template hardening only. Device 2 remains independently active; no Device 2 branch or files were changed.

**Source audit findings corrected:**
1. Existing updater release redirect allowlist accepts the literal APK filename `syntax.apk`; release workflow and template now preserve that exact stable asset name.
2. The release workflow previously copied the APK to `release-evidence/syntax.apk` but still uploaded the stale `release-evidence/syntax-0.2.5.apk` path. Corrected the upload to include the actual `syntax.apk` alongside `syntax-update.json` and `release-evidence.txt`.
3. Signing credentials were originally declared in the release job's global environment. Moved them to the specific steps that need them: Android keystore Base64/password/alias for identity verification, password/alias for the Gradle signing step, and updater private-key secrets only for publisher-key verification. No signing secrets are in a job-wide environment or passed to checkout, Gradle cache setup or artifact upload actions.
4. Expanded the no-secrets validator to enforce candidate versionCode greater than declared installed baseline, stable APK allowlist name, release URL derivation, unique upload step and exact APK/manifest artifact paths, absence of stale versioned APK path, absence of job-wide environment, publisher public-key equality between the app resource and both workflow key declarations, and manual-only trigger for the signed workflow.
5. Added/retained regression coverage for rejected versioned APK paths, URL/authority edge cases, manifest signature, digest, package, integer versionCode, key strength and size limits.

**Final exact-head evidence:**
- Device 1 branch: `device-1/syntax-0.2.5-updater-preparation-2026-12-27`.
- Latest source/doc branch head: `37f9782e533bf24c661f8f26abbfdb39848ba53e`.
- Secret-free metadata/config validation: **SUCCESS**, run `52189156434`, exact latest head.
- No-emulator Android JVM workflow: **SUCCESS**, run `52189156436`, exact latest head. JVM unit tests passed, instrumentation test sources compiled, report artifact ID `18006404836`, SHA-256 `88cb0ed10339078c12819d2f6cae7bb4d8f94dc7b4913750afaf309cd9b9a2bc`.
- Earlier exact-head test evidence on source commit `d9a3d0c30d800c14b908fc908ab320f168ab3c50`: config run `52189005344` and JVM run `52189005360` both succeeded. The final doc-only template update was revalidated at head `37f9782e533bf24c661f8f26abbfdb39848ba53e` by both workflows.

**Audit/debug history retained:** The stale artifact upload path was a real defect and was corrected before any signed workflow execution. Intermediate validator failures came from validator implementation mistakes (literal-vs-variable upload path assumption, then over-escaped regex) and were corrected. The final latest-head validator and JVM workflow both pass.

**Approval boundaries preserved:** No signed APK build, APK signing, release publication, app install, physical-device update acceptance, merge or deployment occurred. The signed release workflow was not dispatched. The template remains DRAFT until a separately approved signed validation and subsequent physical-device acceptance. No keys were generated, rotated or exposed. Device 2 remains independent.

**Next Device 1 gate:** The non-signing source/template audit is complete for this pass. Remaining end-to-end proof requires explicit user approval for the manual signed validation workflow, then separate approval for publication, followed by owner-device update acceptance. Do not infer those approvals from this checkpoint.


## DEVICE 1 FINAL READ-BACK — CURRENT TEMPLATE REVISION — 27 DECEMBER 2026

- Updated the self-update template's evidence list to distinguish the code/config validation head from the final documentation head and to cite the latest exact-head runs.
- Latest Device 1 preparation branch head: `1f8a7b6a6392adfdce35894e0629597b01d91915`.
- Exact-head secret-free configuration validation: **SUCCESS**, run `52189316944`.
- Exact-head no-emulator JVM regression workflow: **SUCCESS**, run `52189316966`. JVM unit tests and instrumentation-source compilation passed; report artifact `18007097789`, SHA-256 `011eb77850a105493e0a5b11b281d88a4864cca4746aa84b8ea1b1dbc6af99c5`.
- These workflows did not assemble an APK, run an emulator, sign, publish, install or deploy. Signed workflow remains undispatched. All protected approvals remain outstanding as recorded above.


## DEVICE 1 — FINAL TEMPLATE READ-BACK AND EXACT-HEAD CI — 27 DECEMBER 2026

- Updated the reusable self-update template to reflect the latest branch revision and exact-head CI evidence.
- Latest Device 1 branch head: `0901cbd7b113ed5fe1b20735a20921c2acdce25a`.
- Exact-head secret-free configuration validation: **SUCCESS**, run `52189481630`.
- Exact-head no-emulator JVM regression workflow: **SUCCESS**, run `52189481642`. JVM unit tests and instrumentation-source compilation passed; report artifact `18007692940`, SHA-256 `a150a294e9cac541eb6b43a8cb42af05956e07cb0836de4d582249cab86cce02`.
- The template, manifest spec, release workflow and validator were read back. The final checks confirmed the stable APK and manifest upload paths, no job-wide secret environment, manual-only signed workflow, publisher-key continuity checks and updated template checkpoint. The template remains DRAFT pending separately approved signed validation and physical-device acceptance.
- No APK build/sign, release publication, installation, merge or deployment occurred. Device 2 remains independently active.


## DEVICE 1 — CANONICAL PAYLOAD TEST FIX AND EXACT-HEAD VERIFICATION — 27 DECEMBER 2026 23:46 UTC

- The first JVM run after the test/secret separation change exposed one test-only regression: the canonical-payload test expected literal backslash-n characters instead of newline characters. Production `BrowserUpdateManifest.canonicalPayload` already emitted the correct newline-delimited payload.
- Corrected the test expectation only. No production updater, release workflow, key, signing, or publication behaviour changed.
- Test-fix source commit: `34f77749e16def8befe8b45d26870f1862603acf`; branch read-back verified.
- Exact-head Android/JVM workflow [#52189968752](https://github.com/PeareMichael/Syntax/actions/runs/52189968752): **SUCCESS**. JVM unit tests and Android instrumentation-source compilation passed; no APK assembly or emulator/device execution.
- Downloaded and inspected artifact `18008031812`: 327 tests, 28 XML suites, 0 failures, 0 errors, 0 skipped. SHA-256 `483acc29f4a46bc19d0b25ee9ac2ada5c1bf317ee1c1cc9e539e85408bb6c4f9`.
- Self-update template updated and read-back verified in commit `6171bad791c6df90028c172905f508e7710b2564`, blob `3bfadee947a23e179e378481cf7f75415e7966c4`, recording the failure cause, narrow correction and exact-head evidence.
- No signed workflow dispatch, APK build/signing, release publication, device installation, merge or deployment occurred. Approval boundaries remain unchanged. Device 2 remains independent.


## DEVICE 1 — FINAL SELF-UPDATE TEMPLATE HEAD VALIDATION — 27 DECEMBER 2026 23:48 UTC

- Final self-update template/source branch: `device-1/syntax-0.2.5-updater-preparation-2026-12-27`.
- Latest template branch head: `6171bad791c6df90028c172905f508e7710b2564`; template blob: `3bfadee947a23e179e378481cf7f75415e7966c4`.
- Exact-head secret-free configuration validation [#52190138422](https://github.com/PeareMichael/Syntax/actions/runs/52190138422): **SUCCESS**.
- Exact-head Android/JVM workflow [#52190138416](https://github.com/PeareMichael/Syntax/actions/runs/52190138416): **SUCCESS**. JVM tests passed and instrumentation test sources compiled; no APK was assembled and no emulator/device was run.
- Downloaded and inspected report artifact `18007857311`: 327 tests, 28 XML suites, 0 failures, 0 errors, 0 skipped. SHA-256 `0e649ecbd431cb8e220be5013e57abc69194bb3bc41becef22a5471a86676353`.
- The template's section 11 records the prior test-only failure, narrow correction and preceding exact-head run. The current final template-head run independently confirms the documentation revision and source still pass both workflows.
- Read-after-write verification of this master-plan update is required before treating this ledger entry as recorded.
- No signed build workflow was dispatched; no APK was assembled or signed, no release was published, and no physical-device updater flow was executed. Do not cross those gates without the user's separate approvals. Device 2 remains independent.


## DEVICE 1 — SIGNED SELF-UPDATE VALIDATION WORKFLOW — 27 DECEMBER 2026 23:51 UTC

- User explicitly approved the manual signed validation workflow using the existing Android and updater signing keys, with the explicit restriction: do not publish or release anything.
- Manual workflow run [#52190595265](https://github.com/PeareMichael/Syntax/actions/runs/52190595265): **SUCCESS**, workflow `.github/workflows/android-browser-personal-release.yml`, run attempt 1.
- Exact source branch: `device-1/syntax-0.2.5-updater-preparation-2026-12-27`; exact source commit: `6171bad791c6df90028c172905f508e7710b2564`.
- All workflow steps succeeded: source checkout, JDK/Gradle/Android SDK setup, Gradle wrapper checksum, existing Android signing identity verification, updater publisher private/public key match, JVM tests, signed APK assembly, APK metadata/alignment/signature/digest verification, signed update manifest generation and signature verification, artifact upload, and temporary keystore cleanup.
- Artifact [`syntax-personal-use-signed-validation-apk`](https://github.com/PeareMichael/Syntax/actions/runs/52190595265) ID `18008646045`, size 2,628,143 bytes, expires 28 December 2026 23:51 UTC; artifact ZIP SHA-256 `930e49af5712c25eb5ffae39ff2f9690e908b9a62f2759d3718fd66e294c0b09`.
- Downloaded and inspected artifact contents: `syntax.apk` (2,689,884 bytes), `syntax-update.json` (794 bytes), `release-evidence.txt` (845 bytes). ZIP integrity check passed. APK SHA-256 `370ac4e6a1a3cc2a0ace99ab8e84d1d5643e09be7b22ef88f7857746002a0f5a`, matching the manifest digest and workflow evidence.
- Candidate APK identity: package `com.pearemichael.syntax`, versionCode 7, versionName `0.2.5`. Existing Android signing certificate fingerprint remains `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`; no key generated or rotated.
- Signed update manifest points to the planned `v0.2.5/syntax.apk` GitHub release asset. This is a validation artifact only: **no GitHub Release was created or published**, no app was installed, no physical-device updater acceptance was performed, and no PR was merged or deployment made.
- This closes the **manual signed validation workflow gate** only. The overall self-update milestone remains pending separately authorised publication and physical-device updater discovery/update acceptance. Device 2 remains independent and unchanged.


---

## Device 2 continuation — SDK lifecycle resource bounds — 28 December 2026

The current master plan's Track B allocation keeps Device 2 active on the reusable plugin foundation, SDK, Diagnostics, package tooling and plugin-side conformance while Device 1 independently owns host authority. This continuation does not change the repository split, acceptance gates or approval boundaries.

- Device 2 source/test head: `PeareMichael/Syntax-plugin-foundation@994895516b41ad41f515d50e8a98f5ae5cc39bbb`.
- SDK lifecycle callback retention is now bounded to 64 distinct listeners per client. Duplicate callback registration consumes no additional slot; the 65th distinct callback fails with fixed `RESOURCE_LIMIT`; unsubscribe frees a slot. On normal `lifecycle.stop`, registered callbacks receive the terminal event and are then released.
- Exact-head CI #337 [52197448421](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52197448421): **SUCCESS — 165 passed, 0 failed, 0 skipped**.
- Exact-head CI #338 [52197590509](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52197590509): **SUCCESS — 166 passed, 0 failed, 0 skipped**; complete Goal 1 contract/schema/privacy/Ajv/hostile ZIP/Commons Compress/deferred package, SDK, template and reproducible package checks passed.
- Device 2 provenance, audit, progress, compatibility, readiness and handoff records were updated and read back at documentation commit `cf9437b684a9d94c37b2d6bbd01e3e731b798082`; PR #4 remains OPEN / DRAFT / UNMERGED.
- Fresh Device 1 re-audit: PR #27 is OPEN / DRAFT / UNMERGED at `7f8829b195a70118e632b445119d135b4aa9c6b8`; its exact host descriptor remains API `1.0.0`, capability catalogue remains `1.0.0-draft`, and neither catalogue nor handler registry exposes `diagnostics.report.present@1`. PR #20 remains draft/unaccepted. Device inventory/sandbox probe and device-executed install/run/diagnose/stop/revoke/remove acceptance remain outstanding.
- **Matched Gate B remains NOT READY; SM-02 remains HOLD.** Continue contract-independent Device 2 hardening; do not downgrade the API, substitute a capability, relax the package profile or start speculative integration.
- Diagnostics package digest remains `10f76edc7c5ac7a302d4f397ee54be6b4e9b3d3806cdb326a289210f52f4ce0c`; signature is a test placeholder, publisher trust is not evaluated, host test is blocked and `hostInstallable=false`.

No host integration, signing, installation, trust enrolment, external publication, merge, release or deployment occurred.

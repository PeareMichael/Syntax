# SYNTAX Dual-Device Coordination Ledger

**Authority:** Device 1 master plan and Dual-Device Coordination Protocol  
**Canonical repository:** `PeareMichael/Syntax`  
**Branch:** `milestone/device-1-host-autonomous-remaining-work-2026-12-26`  
**Status:** Initialized; Phase 0 audits remain in progress until both devices independently complete and verify their audits.

## Current shared position

- **Current phase:** Phase 0 — Recover, audit and establish the baseline.
- **Milestone 1:** Independent baseline audits on both devices.
- **Milestone 2 / Phase 1:** Production contract pin, led by Device 1, only after Phase 0 evidence is reconciled.
- **Device 1 audit:** Initial live audit recorded; full repository/branch/PR reconciliation remains incomplete.
- **Device 2 audit:** Awaiting its independently completed and verified Phase 0 audit report.
- **Shared contract:** No new production contract is accepted or pinned by this ledger.
- **Integration status:** No real end-to-end host/plugin integration is claimed by this ledger.

## Device registry

| Device | Repository | Responsibility | Current audit state |
|---|---|---|---|
| DEVICE_1 | `PeareMichael/Syntax` | Android host, built-in PMS, trust/admission, consent, install/runtime, host diagnostics/report validation | IN_PROGRESS |
| DEVICE_2 | `PeareMichael/Syntax-plugin-foundation` | Universal template, SDK, tooling, plugin-side tests, Diagnostics reference plugin and reproducible package handoff | PENDING_VERIFIED_REPORT |

## Current task queue

| Task ID | Phase | Owner | Status | Prerequisite / acceptance |
|---|---|---|---|---|
| P0-D1-AUDIT | Phase 0 | DEVICE_1 | IN_PROGRESS | Complete live host repository/branch/PR/source/test/CI inventory; save and read-back verify final audit |
| P0-D2-AUDIT | Phase 0 | DEVICE_2 | IN_PROGRESS_BY_REQUEST_NOT_YET_VERIFIED | Complete independent plugin-foundation audit; save and read-back verify report |
| P0-CROSS-RECONCILE | Phase 0 | BOTH | NOT_STARTED | Compare both verified audits, produce shared gap/dependency matrix |
| P1-CONTRACT-PIN | Phase 1 | DEVICE_1 (lead), DEVICE_2 (consumer review) | BLOCKED_ON_PHASE_0 | Reconcile contract and obtain explicit owner acceptance before production pin |

## Verified Device 1 audit record

- Repository: `PeareMichael/Syntax`
- Branch: `milestone/device-1-host-autonomous-remaining-work-2026-12-26`
- Path: `docs/audits/PHASE0_DEVICE1_HOST_BASELINE_2026-12-27.md`
- Commit: `2acb9070e3321a9bc4929313095afe520d7bd9a3`
- Blob SHA: `3b9d8eb20b22c4025a45890aad5746473fd5cd49`
- Read-back verified: YES
- Audit status: IN PROGRESS; this is an initial audit record, not a completed Phase 0 exit.

## Device 2 audit record

- Repository: `PeareMichael/Syntax-plugin-foundation`
- Report path/branch/commit/blob: PENDING
- Read-back verified: NO
- Audit status: Awaiting Device 2's own independent Phase 0 audit.

## Cross-device handoffs

No verified handoff has been accepted yet for this coordination cycle.

| Handoff ID | Producer | Consumer | Request / deliverable | State |
|---|---|---|---|---|
| H-0001 | DEVICE_2 | DEVICE_1 | Phase 0 Device 2 audit report with exact source/branch/PR/CI/test inventory, gap matrix and dependencies | REQUESTED; awaiting verified report |

## Operating rules

- Each device follows the startup/recovery, task-routing, dependency and evidence rules in `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_PROTOCOL_2026-12-27.md`.
- Generic "continue development" means continue the active device's own next eligible task after reconciliation.
- No task transfers ownership merely because one device is blocked.
- A handoff is not accepted until the consumer independently verifies it.
- Preserve append-only dated history when updating this ledger; never erase prior evidence.
- No new approval is granted by this ledger.

## Update template

For each device update, record:
- Timestamp (UTC):
- Device:
- Repository / branch / HEAD:
- Phase / task ID:
- Status:
- Work completed:
- Exact evidence (paths, commits, PRs, workflow runs, test commands/results):
- Handoff request/deliverable:
- Consumer acceptance state:
- Blockers / approval gates:
- Next owned action:

## Initialisation note

This ledger is a coordination index, not a progress claim. Its initial state reflects the known records at creation time. Each device must reconcile live GitHub state before relying on it.


## Verified coordination-system installation

- Master plan path: `docs/SYNTAX_PMS_MASTER_PLAN_AND_SOURCE_OF_TRUTH_2026-12-27.md`
- Master plan commit: `db89277553a225a644c45544f879df2ae4f03c78`
- Master plan blob SHA: `2201116c7d39984f50c73fb5fcf5e6bb1b815098`
- Protocol path: `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_PROTOCOL_2026-12-27.md`
- Protocol blob SHA: `37d2cdf4be241842ec6a710bfb3ad4ac11eb2d52`
- Device 2 pointer path: `docs/handoffs/SYNTAX_MASTER_PLAN_DEVICE_2_WORKING_POINTER_2026-12-27.md`
- Device 2 pointer commit: `6c851a040e23a704ab2901efc842a1de688ff7b9`
- Device 2 pointer blob SHA: `96251952b607549c3f7aa53815abefd7d584765a`
- Read-back verification: all four coordination/master/ledger/pointer files were fetched from their exact target branches after writing; the master plan contains the permanent protocol section, the protocol and ledger exist, and Device 2 pointer contains the Device 2 startup/continuation rules.



## Coordination repair and retest preparation — 27 December 2026

### Live state reconciled before this update

- Device 1 canonical branch `milestone/device-1-host-autonomous-remaining-work-2026-12-26` was at `b0fea3d0a23dc4fc9b392ace2b32de1350208185` before the coordination documentation changes in this update. That commit extends the Phase 0 host audit with live PR/CI reconciliation.
- Device 2 canonical coordination branch `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26` remains at `6c851a040e23a704ab2901efc842a1de688ff7b9`, the pointer update commit. This branch does not contain a current Phase 0 audit/handoff response.
- Device 2 implementation PR #4 is open, draft and unmerged; live PR head is `ca0a3a8525b97f8f5af69d820431f4ad97f03179` on `device-2/universal-plugin-foundation-2026-12-26`. CI run `52030211147` completed successfully on that exact PR head. This is implementation/CI evidence, not a Phase 0 audit handoff and not the canonical coordination branch head.
- Device 1 PR #23 remains open, draft and unmerged at head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`. The newer Device 1 canonical audit/docs branch and the PR branch are distinct refs; do not conflate them.
- The existing Device 2 general foundation/Diagnostics handoff is historical design and implementation material. It is not a current independent Phase 0 audit report and does not satisfy H-0001 by itself.

### First coordination test assessment

- Device 1 and Device 2 show independent, correctly scoped development activity in their own repositories.
- Device 2 has a successful exact-head CI run for PR #4.
- No current Device 2 canonical-branch handoff responding to H-0001 was found; no consumer acceptance event exists in this ledger.
- Verdict: `PARTIAL` for the first coordination test. The handoff/consumer-acceptance stage was not demonstrated. The user's run duration cannot be verified from GitHub metadata.

### Protocol repair

- Updated `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_PROTOCOL_2026-12-27.md` to define canonical record locations, mandatory handoff envelope, producer read-back, consumer discovery/verification/acceptance, branch-vs-PR freshness rules, stale/missing handling and explicit PASS/PARTIAL/FAIL criteria.
- Protocol update commit: `07d81245448f1c027a52aabe934959338ca1b47e` (read-back pending at the time of this ledger entry).
- Added repeatable runbook `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_TEST_RUNBOOK_2026-12-27.md`.
- Runbook creation commit: `f86d654fbfa8b1127a1e5ead69a0bbc57e8bb00f` (read-back pending at the time of this ledger entry).

### Open retest request

| Request ID | Producer | Consumer | Deliverable | State |
|---|---|---|---|---|
| H-0002 | DEVICE_2 | DEVICE_1 | Current Device 2 Phase 0 audit/status handoff in Device 2 canonical milestone branch; exact branch/HEAD vs PR head; evidence/limitations; discoverable pointer; producer read-back | REQUESTED; awaiting Device 2 response |

- Device 1 must not create or edit Device 2's handoff or pointer. Device 2 owns that response.
- Device 1 consumer action: fetch the canonical Device 2 pointer and exact handoff, validate request/producer refs/CI, then append `ACCEPTED`, `REJECTED` or `NEEDS_CHANGES` with reasons. If absent, record `NOT_FOUND` and keep the dependency blocked.
- Phase 0 remains IN PROGRESS. Phase 1 contract pin remains BLOCKED_ON_PHASE_0.
- No merge, APK build/signing, install, trust-root change, release, deployment, external publication, credential action or production contract migration was performed or authorised.

### Next actions

1. Device 2: discover H-0002, publish and read-back verify its own current Phase 0 audit/status handoff and canonical pointer.
2. Device 1: discover and independently verify that handoff; record consumer disposition in this ledger and read it back.
3. Repeat the test using the runbook; only then score the handshake PASS/PARTIAL/FAIL.
4. Continue Device 1's remaining Phase 0 host audit independently; do not wait idle for Device 2.


### Read-back verification of coordination repair — 27 December 2026

- Protocol: `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_PROTOCOL_2026-12-27.md`; blob SHA `a44d9b8b570cadfe7366316a3ef58753119563c4`; content fetched from the exact Device 1 milestone branch and the new Section 11 handshake rules were confirmed present. Update commit: `07d81245448f1c027a52aabe934959338ca1b47e`.
- Test runbook: `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_TEST_RUNBOOK_2026-12-27.md`; blob SHA `f01e48ee578cd3293e4c3c27d7d0312a47805923`; content fetched from the exact Device 1 milestone branch and H-0002 / repeatable execution / verdict rules were confirmed present. Creation commit: `f86d654fbfa8b1127a1e5ead69a0bbc57e8bb00f`.
- Ledger: fetched after update; blob SHA `48f65da87fc054ce533bd3b2781548389466eb48`; H-0002 and the PARTIAL first-test assessment were confirmed present.
- Device 1 canonical branch HEAD after these writes: `f263660ad800bb39234696caf1856630b75b5405`.
- The protocol and runbook writes are verified. H-0002 remains awaiting Device 2; no producer response or consumer acceptance is claimed.


### H-0002 consumer discovery result — 27 December 2026

- Consumer: DEVICE_1
- Discovery outcome: NOT_FOUND
- Device 2 canonical repository/branch checked: `PeareMichael/Syntax-plugin-foundation` / `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26`.
- Canonical pointer fetched: `docs/handoffs/SYNTAX_MASTER_PLAN_DEVICE_2_WORKING_POINTER_2026-12-27.md`; blob SHA `96251952b607549c3f7aa53815abefd7d584765a`. Its content does not reference H-0002 or a current Phase 0 audit handoff.
- Device 2 canonical branch enumeration confirmed the expected milestone branch exists. No discoverable H-0002 handoff path was supplied by the pointer. Repository code search for `H-0002 Phase 0 Device 2 audit handoff` and `PHASE0_DEVICE2` returned no results (code search covers the default branch, so this is supplementary evidence only).
- Device 2 PR #4 remains open and draft. Its PR description reports prior plugin-foundation work and CI, but this is implementation/CI evidence, not a current canonical Phase 0 handoff. The PR head and canonical coordination branch must not be conflated.
- Consumer disposition: `NOT_FOUND`; no acceptance or rejection of an unseen artifact is implied.
- Phase 0 remains IN PROGRESS. Phase 1 production contract pin remains BLOCKED_ON_PHASE_0.
- Next action: DEVICE_2 must publish H-0002 response in its own canonical milestone branch, read it back, and update its pointer. DEVICE_1 will then independently verify and record a new consumer disposition.
- Safety: no Device 2 files changed; no merge, APK build/signing, install, trust-root change, release, deployment, publication, credential action or production contract migration performed.


### Repeat coordination test — second consumer verification — 27 December 2026

- User reported repeating the two-device coordination test.
- DEVICE_1 re-ran live discovery against Device 2 canonical branch `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26`.
- Canonical pointer `docs/handoffs/SYNTAX_MASTER_PLAN_DEVICE_2_WORKING_POINTER_2026-12-27.md` was fetched again; blob SHA remains `96251952b607549c3f7aa53815abefd7d584765a`, and it still does not point to a current H-0002 / Phase 0 audit handoff.
- Checked likely Phase 0 audit/H-0002 handoff paths under Device 2 `docs/audits/`, `docs/handoffs/` and `docs/coordination/`; none were found. Supplementary Device 2 repository code/commit searches for H-0002 returned no matching results. These searches do not replace canonical branch inspection.
- Device 2 PR #4 remains open and draft; its description still identifies the prior implementation head and existing CI evidence, not a new canonical coordination handoff. No PR comments were present. PR activity alone does not satisfy the handoff protocol.
- Second retest disposition: `NOT_FOUND`; overall repeat coordination test remains `PARTIAL`, not PASS. No producer handoff was available for consumer acceptance.
- Phase 0 remains IN PROGRESS; Phase 1 remains BLOCKED_ON_PHASE_0. Device 2 must publish its own current H-0002 handoff and update/read-back verify its canonical pointer before another acceptance attempt.
- No Device 2 repository files were changed. No merge, APK build/signing, install, trust-root change, release, deployment, external publication, credential action or production contract migration occurred.


### H-0002 consumer verification — ACCEPTED — 27 December 2026

- Consumer: DEVICE_1 (PeareMichael/Syntax); producer: DEVICE_2 (PeareMichael/Syntax-plugin-foundation).
- Disposition: **ACCEPTED** for the requested Phase 0 Device 2 audit/status handoff only. This does not accept Device 2's draft contract, report schema, publisher interface, package trust, host integration or any production migration.
- Canonical producer branch checked: `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26`.
- Producer report: `docs/audits/PHASE0_DEVICE2_PLUGIN_FOUNDATION_BASELINE_2026-12-27.md`; fetched from that exact branch; blob SHA `df005127efe66895ffc8451bd162c1b46dc2d22e`; report's stated creation commit `66ad7d3e3eb4505931d78e6a980c7503eac5cea9`.
- Canonical branch membership independently checked by comparing prior canonical pointer commit `6c851a040e23a704ab2901efc842a1de688ff7b9` to report commit `66ad7d3e3eb4505931d78e6a980c7503eac5cea9`: report commit is one commit ahead; the only changed file is the expected new Phase 0 audit report.
- Producer pointer: `docs/handoffs/SYNTAX_MASTER_PLAN_DEVICE_2_WORKING_POINTER_2026-12-27.md`; fetched from the exact canonical branch; blob SHA `b00b32fdf883b97e177507cfc027cbde29c05805`. It now links H-0002 to the report, records `HANDED_OFF_PENDING_CONSUMER`, and includes the report commit/blob, implementation PR and CI references. This is the producer read-back evidence.
- Authority check: Device 1 master plan fetched from its canonical branch; blob SHA `2201116c7d39984f50c73fb5fcf5e6bb1b815098`. Device 1 coordination protocol fetched from its canonical branch and confirms the producer/consumer handoff and disposition workflow.
- Implementation evidence independently checked: Device 2 PR #4 remains OPEN/DRAFT/UNMERGED. Exact implementation commit `ccd9853c9d9784013b1a6356e07d072ac4703440` has GitHub Actions run `52030812244` (SYNTAX Plugin Contract Conformance), completed SUCCESS. The report records 96 tests passed, 0 failed. This is plugin-side CI evidence only, not Android host runtime or device acceptance.
- Audit reviewed: repository/branch inventory, open PRs, immutable draft contract pin, template/SDK/example/Diagnostics/report/publisher/tooling inventory, package/test evidence, ownership boundaries, blockers and explicit non-claims. It correctly leaves production contract acceptance and Device 1 host capabilities with Device 1.
- Limitation: the producer report is a baseline snapshot and explicitly records the canonical branch's pre-handoff baseline. The report commit's membership and the current pointer's read-back are verified; no claim is made that every PR description's historical SHA is current beyond the exact live refs checked above.
- Result: H-0002 producer deliverable accepted; Phase 0 cross-device audit handoff requirement satisfied. Phase 0 overall remains IN PROGRESS until Device 1 completes its remaining host audit and reconciles both audit matrices. Phase 1 remains BLOCKED_ON_PHASE_0. No production contract pin or implementation gate is unlocked by this acceptance alone.
- Safety: no merge, APK build/signing, install, trust-root change, credential action, release, deployment, publication or production contract migration performed.


### Device 1 Phase 0 host audit completion and shared-baseline reconciliation — 27 December 2026

- Device 1 has completed its Phase 0 host baseline audit and full relevant source/branch/test reconciliation. This is audit completion only, not host PMS implementation completion.
- Audit: `docs/audits/PHASE0_DEVICE1_HOST_BASELINE_2026-12-27.md`; update commit `36cab39f4c9c22ce20cc5d8fafeeffaaaa8cc385`; read-back blob SHA `85ab11f97b31da3a47ef764c1ce275ff5b5b0365`. The audit update was fetched from the exact canonical branch after the write and the full source/branch/test/cross-device matrices and exit verdict were confirmed present.
- Device 1 control branch HEAD immediately before this ledger write: `36cab39f4c9c22ce20cc5d8fafeeffaaaa8cc385`. The master plan blob remains `2201116c7d39984f50c73fb5fcf5e6bb1b815098`.
- Device 1 product-source refs reconciled: PR #19 base `0d3045c28aa98aa54447e26b4c11f8924f8a515a`; PR #22 exact head `7de009992ab123d6a4daccb73d8f0699d3ba9b7a`; PR #23 exact head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`. PRs #19–#23 remain open/draft/unmerged; #22 and #23 are a stacked PMS draft, not default-branch integration.
- Exact Device 1 CI: PR #22 runs `52023332849` and `52023332793` SUCCESS; 93 JVM tests reported on the exact PR #22 head and instrumentation sources compiled only. PR #23 runs `52028013711` and `52028013714` SUCCESS; 111 JVM tests reported on exact PR #23 head and instrumentation sources compiled only. No instrumentation execution, APK build, emulator or physical-device test.
- Host gap-matrix result: metadata UI/repository and explicit permission-decision storage exist in PR #22; lifecycle enable/disable and remove are metadata-only; install coordinator/adapters are test-only; PR #23 supplies strict ZIP/manifest/publisher signature/trust preflight but `admitted=false`; no production atomic installer/rollback, integrated runtime/broker, host Diagnostics invocation, host report validation/storage or package-byte removal is evidenced.
- Historical runtime prototypes exist on four divergent branches, all 282 commits behind the current PR #19 source baseline. They remain unmerged candidate research, use the earlier 0.1.0-draft contract and have historical JVM CI only; they are not accepted as current host runtime evidence.
- H-0002 remains ACCEPTED for Device 2's submitted baseline report at commit `66ad7d3e3eb4505931d78e6a980c7503eac5cea9`, blob `df005127efe66895ffc8451bd162c1b46dc2d22e`. This limited acceptance is unchanged.
- Shared baseline refresh finding: Device 2 canonical milestone branch is now at `d73642f7176f74fdd2bd74c4462ca52eac712f8e`, with the pointer still referencing the accepted H-0002 report. Device 2 PR #4 implementation head is now `fcda9c0206044c8d2023ed89d2c6b863c4237788`, six commits ahead of the H-0002 report's recorded implementation head `ccd9853c9d9784013b1a6356e07d072ac4703440`. The delta includes SDK source and test changes; no CI run was returned for the latest head. Device 1 does not edit Device 2's producer-owned audit. Device 2 must refresh its exact implementation baseline and tests/CI, then Device 1 will consume that update.
- Shared Phase 0 verdict: **IN PROGRESS — NOT COMPLETE**. Device 1's host baseline audit is complete; the current Device 2 implementation/test baseline refresh and final shared reconciliation remain outstanding. Phase 1 remains **BLOCKED_ON_PHASE_0**. The contract mismatch remains host 0.1.0-draft/API 1.0.0 versus Device 2 0.2.0-draft/API 1.1.0 candidate; neither is promoted.
- Safety: no merge, cherry-pick, branch rewrite/deletion, source integration, APK build/signing, emulator/device test, trust-root change, publisher enrolment, release, deployment, publication or production contract migration was performed.



### Device 2 live-head recheck and Phase 0 refresh blocker — 27 December 2026

- Consumer recheck performed against live GitHub refs; Device 1 did not edit Device 2-owned files.
- Device 2 canonical milestone branch remains at `d73642f7176f74fdd2bd74c4462ca52eac712f8e`. Comparing from the accepted H-0002 report commit `66ad7d3e3eb4505931d78e6a980c7503eac5cea9` still shows exactly one pointer-only commit. The canonical pointer blob remains `b00b32fdf883b97e177507cfc027cbde29c05805`; it still identifies the original H-0002 report, not a refreshed audit.
- The producer report remains at `docs/audits/PHASE0_DEVICE2_PLUGIN_FOUNDATION_BASELINE_2026-12-27.md`, blob `df005127efe66895ffc8451bd162c1b46dc2d22e`. Its H-0002 implementation head and CI evidence are historical for the current recheck; no refreshed producer audit/read-back was found on the canonical branch.
- PR #4 remains OPEN/DRAFT/UNMERGED. Live implementation branch `device-2/universal-plugin-foundation-2026-12-26` and PR #4 head both resolve to `28c2731f46e55d34dfb63a201366a037b0a2d756`. PR updated at 2026-12-27T00:33:45Z; 120 commits; 35 changed files.
- Since previously observed head `fcda9c0206044c8d2023ed89d2c6b863c4237788`, the current head is 20 commits ahead. The changed-file comparison includes `packages/sdk/src/index.js` (+30/-6), `packages/sdk/test/sdk.test.js` (+68), the contract reconciliation matrix, Device 2 handoff/start/progress documentation and foundation audit. SDK delta adds strict calendar-valid UTC timestamp checks, fixed/redacted host error messages, defensive handling of hostile/malformed host responses and panel input accessors/proxies, safe transport subscribe/send/unsubscribe failure handling, and regression tests for those cases. This is source/test change inventory only, not a test-pass claim.
- Exact-head CI lookup: push workflow run `52032150004` (SYNTAX Plugin Contract Conformance) is attached to exact head `28c2731f46e55d34dfb63a201366a037b0a2d756`, but was still IN_PROGRESS at the time of this record. No completed exact-head result is yet evidenced. No PR-triggered run or completed combined status was returned at the check time.
- Device 1 independently re-read its completed host audit (blob `85ab11f97b31da3a47ef764c1ce275ff5b5b0365`) and canonical protocol (blob `a44d9b8b570cadfe7366316a3ef58753119563c4`). The Device 1 host baseline/gap matrix remains complete as an audit; its recorded host implementation gaps and contract mismatch remain unchanged.
- H-0002 remains ACCEPTED only for the original submitted snapshot. It is not acceptance of the newer PR #4 source or CI, and does not satisfy the current exact-baseline refresh requirement.
- **Precise Phase 0 blockers:** (1) Device 2 must publish a refreshed producer-owned Phase 0 audit identifying canonical branch/head, current PR #4 head, source/test inventory and exact-head completed CI; (2) Device 2 must update its canonical pointer with the refreshed report commit/blob and verify producer read-back; (3) Device 1 must independently consume that refreshed evidence and reconcile it with the already-completed Device 1 host audit and shared dependency/gap matrix. The exact-head CI run must complete successfully or its failures must be reconciled before the producer baseline can be accepted.
- **Shared verdict:** Phase 0 **IN PROGRESS — NOT COMPLETE**. Phase 1 remains **BLOCKED_ON_PHASE_0**. Device 2 contract candidate remains 0.2.0-draft / Host API 1.1.0 versus Device 1 baseline 0.1.0-draft / Host API 1.0.0; neither is promoted or accepted.
- Safe independent Device 1 work is limited to maintaining the completed host audit and preparing consumer reconciliation; no production source change is justified by this Device 2-owned refresh gap. No merge, cherry-pick, APK build/signing, install, contract migration, trust-root change, publisher enrolment, release, deployment or publication was performed.


### Device 2 exact-head CI completion — 27 December 2026

- Follow-up to the live-head recheck above: Device 2 Actions run [`52032150004`](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52032150004) has now completed **SUCCESS** on exact source/test/PR head `28c2731f46e55d34dfb63a201366a037b0a2d756`.
- Job `contract-conformance` (job ID `160880948193`) completed successfully. Its log confirms **100 tests passed, 0 failed**; the Python Draft 2020-12/semantic contract validator passed 82 checks; Diagnostics report validation accepted 2 valid fixtures and rejected 4 schema-negative plus 5 semantic-negative fixtures; independent Ajv validation passed; hostile ZIP structural corpus, deferred package/streaming checks, universal generator/package smoke and deterministic package reproduction passed.
- The run's compatibility output is still explicitly local-only: contract `0.2.0-draft`, Host API `1.1.0`, `hostInstallable=false`, `hostTestStatus=BLOCKED`, publisher trust `NOT_EVALUATED`, and signature status `TEST_PLACEHOLDER_NOT_A_SIGNATURE`. This CI does not establish Device 1 host admission, trust, consent, installation, runtime, report storage/publication or device acceptance.
- This completed exact-head CI resolves the prior CI-in-progress sub-blocker. It does **not** resolve the missing producer-owned refreshed Phase 0 audit and canonical pointer read-back. The existing Device 2 report and pointer still identify the older H-0002 snapshot. Device 1 must not rewrite those producer-owned records or infer producer acceptance from PR CI alone.
- **Current shared verdict unchanged:** Phase 0 **IN PROGRESS — NOT COMPLETE** until Device 2 publishes and read-back verifies its refreshed audit/pointer and Device 1 independently reconciles that handoff. Phase 1 remains **BLOCKED_ON_PHASE_0**.


### Device 1 audit addendum read-back — 27 December 2026

- Device 1 updated its own Phase 0 host audit with the exact Device 2 live-head diff, completed CI result and remaining producer-handoff blocker: `docs/audits/PHASE0_DEVICE1_HOST_BASELINE_2026-12-27.md`.
- Audit addendum commit: `e2e3441025ef03382194b45491a5fb53793882e4`; read-back verified blob SHA: `18eb38ab17aafb34ba4453ee2fcde6b1ee4e0ea5`. Read-back confirms current Device 2 head `28c2731f46e55d34dfb63a201366a037b0a2d756` and exact-head CI run `52032150004` with 100 passed / 0 failed.
- This audit addendum is a Device 1 consumer record only. Device 2's producer-owned report and pointer remain unchanged and stale for the current implementation head. Device 1 will not edit them.
- Phase 0 remains **IN PROGRESS — NOT COMPLETE**; Phase 1 remains **BLOCKED_ON_PHASE_0** until Device 2 refreshes and read-back verifies its producer report/pointer and Device 1 completes final consumption/reconciliation.



### Device 2 live PR/source recheck and producer-refresh blocker — 27 December 2026, 00:37 UTC

- DEVICE_1 rechecked the live Device 2 PR metadata, canonical producer report and pointer, implementation diff, and exact-commit workflow lookup. Device 1 did not edit Device 2-owned files.
- Device 2 PR #4 remains OPEN / DRAFT / UNMERGED. Live PR head reported by GitHub API: `7516d8d86700788ce0bb3687cb26f58016cbcf0d`, branch `device-2/universal-plugin-foundation-2026-12-26`; PR metadata reports 126 commits and 35 changed files. This is the live PR head and must not be conflated with the latest source/test commit.
- PR head commit `7516d8d86700788ce0bb3687cb26f58016cbcf0d` is a documentation-only update to `docs/DEVICE_2_START_HERE.md`. Its diff identifies the latest source/test commit as `1219d3a568a603b3301bea33be81c767f5f005b6` and claims exact-head CI run `52032288746`, 101/101 passed. The commit's own docs diff is read directly from GitHub. Direct workflow-run lookup by commit `1219d3a...` (pull_request and push events) returned no runs in this verification session; therefore run `52032288746` is recorded as a producer-referenced CI claim, not independently confirmed here.
- Compared source/test commit `28c2731f46e55d34dfb63a201366a037b0a2d756` to `1219d3a568a603b3301bea33be81c767f5f005b6`: four commits ahead. Changed paths are `packages/sdk/src/index.js` (+11/-4), `packages/sdk/test/sdk.test.js` (+24), `docs/DEVICE_2_UNIVERSAL_DIAGNOSTICS_PROGRESS.md` (+13), and `docs/DEVICE_2_START_HERE.md` (+1/-1). This is a source/test delta inventory; no test result is inferred from the diff.
- Device 2 producer report `docs/audits/PHASE0_DEVICE2_PLUGIN_FOUNDATION_BASELINE_2026-12-27.md` remains blob `df005127efe66895ffc8451bd162c1b46dc2d22e` and still describes the old implementation head `ccd9853c9d9784013b1a6356e07d072ac4703440` / run `52030812244`. Its canonical pointer remains blob `b00b32fdf883b97e177507cfc027cbde29c05805` and still points to that original H-0002 report. Both were fetched from the exact Device 2 canonical milestone branch during this recheck; neither is a refreshed producer handoff.
- The Device 2 canonical branch name was confirmed to exist. Its exact current HEAD was not returned by the branch-search endpoint in this session, so no new canonical branch SHA is asserted. The previously recorded `d73642f...` must be treated as the last known canonical HEAD, not silently represented as newly reverified.
- H-0002 remains ACCEPTED only for the original submitted snapshot. The live PR source/test evolution and later PR metadata do not refresh the producer audit or update its pointer.
- **Precise remaining Phase 0 blockers:** (1) DEVICE_2 must update its producer-owned audit to identify the current canonical branch HEAD, live PR #4 head `7516d8d...`, source/test head `1219d3a...`, changed paths and independently verifiable exact-head CI evidence; (2) DEVICE_2 must update its canonical pointer to the refreshed report commit/blob and fetch both back; (3) DEVICE_1 must independently verify canonical branch membership, report and pointer read-back, exact source/test commit and completed CI, then reconcile the refreshed Device 2 gap matrix against the completed Device 1 host audit and record the shared exit verdict.
- **Shared verdict:** Phase 0 remains **IN PROGRESS — NOT COMPLETE**. Phase 1 remains **BLOCKED_ON_PHASE_0**. No contract pin/migration or dependent integration gate is opened.
- Safe independent Device 1 work: preserve the completed host audit, maintain this live consumer discrepancy record, and prepare the reconciliation matrix. Device 1 must not author/modify Device 2's producer-owned audit or pointer. No merge, cherry-pick, APK build/signing, install, trust-root change, publisher enrolment, contract migration, release, deployment or publication occurred.


### CI evidence follow-up correction — 27 December 2026, 00:37 UTC

- Follow-up inspection of Device 2 Actions run `52032288746` via its job record confirms job `contract-conformance` (job ID `160881403436`) completed with conclusion `success`; all listed validation, schema/privacy, Ajv, hostile ZIP, deferred package/streaming and Goal 1 suite steps completed successfully.
- Device 2 commit `7516d8d...` itself documents the exact source/test commit for this run as `1219d3a568a603b3301bea33be81c767f5f005b6` and reports 101/101 tests passed. The workflow job is now independently confirmed successful; the source/test SHA association is supported by the producer's commit documentation. This still does not refresh the producer-owned Phase 0 audit/pointer.
- The prior entry's statement that direct commit-to-run lookup returned no runs remains accurate; the run was independently resolved by its run ID. The exact-head CI blocker is therefore cleared, but the producer audit/pointer and final consumer reconciliation blockers remain unchanged.


---

### H-0002 refreshed producer handoff — consumer verification and Phase 0 cross-reconciliation — 27 December 2026

**Consumer:** DEVICE_1  
**Producer:** DEVICE_2  
**Disposition:** **ACCEPTED — refreshed Phase 0 audit/status handoff only.**

#### Producer-owned records independently fetched from the canonical Device 2 branch

- Repository: `PeareMichael/Syntax-plugin-foundation`.
- Canonical branch: `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26`.
- Live canonical branch HEAD: `d0a1bed11df89076cb6d9409a6467d4e2484c26b`.
- Refreshed audit: `docs/audits/PHASE0_DEVICE2_PLUGIN_FOUNDATION_BASELINE_2026-12-27.md`; fetched from the exact canonical branch; blob SHA `82ed44b867a2d5d549f33832d3de6994530d0546`.
- Audit commit: `5a2d0f2a57ad93097473b0bec91971ec1f430d79`. The canonical branch comparison confirms this report commit is an ancestor of the live canonical HEAD; the only subsequent commit changes the expected pointer file.
- Refreshed pointer: `docs/handoffs/SYNTAX_MASTER_PLAN_DEVICE_2_WORKING_POINTER_2026-12-27.md`; fetched from the exact canonical branch; blob SHA `282ecdf477a9cec53ac01d05942484a587dcc67d`. It points to the refreshed audit commit/blob and records the producer's pending-consumer state. Both report and pointer were independently fetched after producer publication.
- Canonical branch compare: prior recorded HEAD `d73642f7176f74fdd2bd74c4462ca52eac712f8e` to live HEAD `d0a1bed11df89076cb6d9409a6467d4e2484c26b` is two commits ahead: the refreshed audit and pointer updates. Compare from audit commit `5a2d0f2a57ad93097473b0bec91971ec1f430d79` to live HEAD is one pointer-only commit.

#### Live implementation and executed CI verification

- Device 2 PR #4: OPEN / DRAFT / UNMERGED; live head `d311a63c00bb05becb95c8e1840782062a407136`; base `device-2/diagnostics-test-prep`.
- Exact source/test commit: `d311a63c00bb05becb95c8e1840782062a407136`; latest SDK change guards hostile transport accessors/Proxy inspection and preserves the original receiver for captured `send`/`subscribe` methods. Regression tests are in `packages/sdk/test/sdk.test.js`.
- Exact-head Actions run: [52032701911](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52032701911). Independently fetched completed `contract-conformance` job ID `160882738311`, conclusion SUCCESS. Producer audit records 103 tests passed, 0 failed and lists the completed schema/privacy, Ajv, hostile ZIP, deferred package/streaming, generator and deterministic package checks.
- The report's exact implementation SHA matches the live PR #4 head. PR #4 remains draft/open/unmerged; no merge was performed.
- Host boundary remains explicit: test package is placeholder-signed; publisher trust NOT_EVALUATED; host test BLOCKED; `hostInstallable=false`. Device 2 CI is plugin-side evidence only.

#### Cross-device gap/dependency reconciliation

- DEVICE_1 host audit is complete as a source/branch/test baseline audit (not implementation completion). Its verified gap matrix records PMS UI/metadata and permission-decision records in draft source, but lifecycle/remove are metadata-only; installer adapters/coordinator are test-only; strict package preflight still returns `admitted=false`; production atomic install/rollback, enforced runtime/broker, host Diagnostics invocation, host report validation/storage and safe package-byte removal remain unimplemented or unevidenced.
- DEVICE_2 audit confirms reusable universal template/SDK, a non-Diagnostics Foundation Demo, Universal Diagnostics reference plugin, package tooling and plugin-side conformance, plus draft report schema/privacy and host-mediated publisher-interface proposals. It does not claim Android host runtime, admission, trust, consent, installation, host report storage/publication or device acceptance.
- Ownership boundary reconciled: DEVICE_2 supplies plugin-side template/SDK/package/contracts and reproducible test evidence; DEVICE_1 owns host admission, trust, consent, installation, permission enforcement, runtime/broker and report validation/storage. No ownership transfer or repository merge.
- Contract dependency is identified, not resolved: DEVICE_1 recorded host baseline `0.1.0-draft` / Host API `1.0.0`; DEVICE_2 immutable candidate snapshot is `0.2.0-draft` / Host API `1.1.0`. Neither is promoted or accepted as the production contract. Phase 1 must compare all contract surfaces and obtain explicit owner acceptance before any production pin or migration.
- No real host-to-plugin end-to-end integration or physical-device acceptance is claimed.

#### Phase 0 exit disposition

- DEVICE_1 exact host baseline and evidence inventory: COMPLETE as audit.
- DEVICE_2 exact plugin-foundation baseline, refreshed producer report and pointer: COMPLETE; consumer verification ACCEPTED.
- Both gap matrices and ownership/dependency boundaries: RECONCILED in this entry.
- Shared contract dependency list: RECORDED; version mismatch deliberately carried into Phase 1, not silently resolved.
- **Shared Phase 0: COMPLETE — baseline/audit gate only.**
- **Phase 1: READY TO START — Device 1 leads production-contract reconciliation; Device 2 participates as contract consumer.** Production contract pin remains pending explicit owner acceptance. No contract migration, source integration, merge, signing, trust enrolment, APK build/install, publication, deployment or release is authorised by this status update.

#### Next owned action

DEVICE_1 begins Phase 1 contract comparison against the exact host source baseline and Device 2 immutable candidate snapshot; DEVICE_2 supplies consumer-side compatibility analysis against its pinned snapshot. Record the proposed compatibility decision and breaking-change matrix, then request explicit owner acceptance before pinning or migrating anything.



---

### Phase 1 contract comparison — compatibility matrix recorded; owner gate remains closed — 27 December 2026

**Status:** DEVICE_1 comparison complete; DEVICE_2 consumer review pending; owner acceptance pending. No production pin or migration.

#### Authoritative records and exact refs recovered

- Master plan: `docs/SYNTAX_PMS_MASTER_PLAN_AND_SOURCE_OF_TRUTH_2026-12-27.md`, blob `2201116c7d39984f50c73fb5fcf5e6bb1b815098`. Phase 1 requires full descriptor/schema/protocol/capability/package/Diagnostics/fixture/compatibility comparison and explicit owner acceptance before pinning.
- This canonical ledger was fetched before the update at blob `b4a2ab8e2350d42d8bcc94e6d1238f00ea344c4f`.
- Device 1 host product baseline: `PeareMichael/Syntax:fix/installer-retained-state-lifecycle`, exact HEAD `0d3045c28aa98aa54447e26b4c11f8924f8a515a`; descriptor blob `7bd84c02b187a9d630e8c868b68c4be8d67f4e85`; capability catalogue blob `801743cb9babc85a8eec833cae999f2653a77db6`; fixture index blob `8f7fb7e18738bba74f39b3228fa608f25aae237c`. Baseline is 0.1.0-draft / Host API 1.0.0.
- Device 2 immutable candidate: `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f`; reproducible validator pin `d2ad1276fc4633f06011c1a1e254c1870d80bc8d); copied Device 2 snapshot branch `contract/0.2.0-draft-snapshot` at `1f9d3233befd44851fcf4e8e934891b8f6a022ea`. Core descriptor/schema/catalogue/fixture/report/package blobs were checked and match the documented immutable candidate. Candidate is 0.2.0-draft / Host API 1.1.0, not production accepted.
- Device 2 PR #4 live head has advanced to `116978af8577b0129f247fb04e1233375f2bcdfa`, 14 commits after the prior producer-audit source/test head `d311a63c00bb05becb95c8e1840782062a407136`. The diff is SDK/types/tests and progress/start documentation, not contract files. No push or pull-request workflow run was returned for this latest head at review time. This does not move the separate immutable candidate snapshot.
- Device 1 PR #20 remains OPEN/DRAFT/UNMERGED at `7edd3331473f76f55c4aa02b848b81b4951a19e8`; it is a proposal, not acceptance.

#### Executed candidate reference validation

- Device 1 run [51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008), job `schema-and-fixtures` ID `159847388764`: completed SUCCESS. Logs show checkout of candidate validator pin `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`, 82 Python checks, independent Ajv validation and 44 deterministic hostile ZIP vectors.
- Device 2 copied-snapshot run [51709366395](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51709366395), job `contract-conformance` ID `159850199233`: completed SUCCESS. Logs show copied snapshot `1f9d3233befd44851fcf4e8e934891b8f6a022ea`, pinned candidate `293baa3555d3292b93427fbc203b01d3415c805f`, 82 checks and 44 hostile ZIP vectors.
- These are reference/schema/semantic/structural-corpus checks only. Logs disclaim production extraction, signature trust, production broker, plugin execution and Android runtime.

#### Findings recorded in the compatibility matrix

- New default-deny `diagnostics.report.present@1` capability and closed request/result; host-generated native report; no report data returned to plugin; foreground/user-initiated, one request per launch and dispatch-time revocation requirements.
- Protocol major remains `syntax.plugin/1`; candidate adds the Diagnostics method and lifecycle capability ID. Old 0.1.0 hosts do not know the method and must reject it. No forward/backward compatibility is assumed.
- Manifest schema remains v1 but `files.maxItems` tightens 200 → 61.
- Package format remains `syntax-plugin-zip/1`, but candidate tightens payload count 200 → 61, total expanded bytes 50 MiB → 25 MiB, total ZIP entries to 64, forbids explicit directory entries and forbids data descriptors. Publisher schema is byte-identical; this does not establish publisher trust.
- Candidate fixture index grows positive fixtures 6 → 10 and hostile archive cases 42 → 44, but negative-schema fixtures drop 4 → 3 and negative-semantic fixtures drop 11 → 3. Nine previously indexed negative fixtures are omitted and require restoration or an explicit equivalent indexed-test disposition.
- Host source mismatch: manifest validator still permits 200 payload files; strict ZIP inspector uses 205 entries / 50 MiB expanded and accepts valid data descriptors; candidate requires 64 / 25 MiB and rejects data descriptors. Host package descriptor permits 50 MiB while inspector caps archives at 25 MiB. Host package prose permits safe directory entries while inspector rejects them.
- Host `PluginRecord` and `PluginPackageDescriptor` require `packageName`, which is not a manifest field; `manifest.id` is bound to `PluginRecord.id`, but explicit handling of this extra host field remains undefined.
- Runtime remains proposed/unverified; production admission, publisher trust, atomic installer/rollback, enforced broker/runtime, host Diagnostics rendering/report storage and device acceptance remain open.

#### Device 1 recommendation (not approval)

Do **not** promote or pin the current 0.2.0 snapshot as production yet. Keep the 0.1.0 host baseline unchanged while Device 2 reviews the matrix and restores/replaces the nine omitted negative fixtures, and Device 1 resolves source mapping and aligns parser/resource ceilings and data-descriptor handling. Then both devices must run exact-pin cross-consumer and compatibility tests and complete threat/privacy/trust/limit reviews. Return the revised immutable pins for explicit owner acceptance before any production pin or migration.

- Full matrix: `docs/contract-reconciliation/PHASE1_PRODUCTION_CONTRACT_COMPATIBILITY_MATRIX_2026-12-27.md`
- Matrix commit: `4c680bb66b497541f79a1411904512464ae5b03e`
- Matrix blob, read-back verified: `dbab522a9b31a2efb00c2886faa3977df2beabd0`
- Device 2 consumer review: PENDING.
- Explicit owner acceptance: PENDING.
- Production contract pin/migration: NOT PERFORMED.
- Phase 1 status: **REVIEW RECORDED — NOT ACCEPTED / NOT PINNED**. No production code, contract source, schema, fixture, dependency, workflow, PR state, signing, trust, APK, release or deployment changed.

#### Next owned action

DEVICE_2 independently reviews the exact matrix and returns a compatibility disposition against its immutable 0.2.0 snapshot. DEVICE_1 then reconciles the response and presents the final owner acceptance decision. Do not pin or migrate until explicit owner acceptance.


### SM-01 live-ref and exact-head CI refresh — 27 December 2026, 04:32 UTC

- Device 1 product-source branch and PR #23 live head independently re-fetched: `device-1/package-inventory-preflight-2026-12-26` / `20685da4edbfc4db1288d79d38746616b4f638d0`; PR #23 remains OPEN / DRAFT / UNMERGED.
- Device 1 exact-head unit-test workflow [52057065627](https://github.com/PeareMichael/Syntax/actions/runs/52057065627) completed SUCCESS; report artifact `17955081351` exists but was not parsed in this refresh, so test count is deliberately not asserted. Exact-head contract-validation workflow [52057065616](https://github.com/PeareMichael/Syntax/actions/runs/52057065616) completed SUCCESS.
- Device 2 product-source branch and PR #4 live head independently re-fetched: `device-2/universal-plugin-foundation-2026-12-26` / `e3510addf535f24ccbf06615f3d145d9f458dd73`; PR #4 remains OPEN / DRAFT / UNMERGED. Exact-head plugin conformance workflow [52053313878](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52053313878) completed SUCCESS.
- Device 2 canonical milestone branch independently re-fetched at `ea8e5f31cba3ecaa1ad86d9542a7f109a7bf1ba1`. Producer-side five-cycle audit/H-0004 evidence does not itself constitute Device 1 host lifecycle acceptance.
- No source, contract, trust, permission, PR, merge, APK, installation or release state changed. Repositories remain separate and no integration was performed.
- **Shared SM-01: IN PROGRESS / NOT ACCEPTED.** Device 1 Gate A and Device 2 Gate B remain open; SM-02 is NOT STARTED. Next owner: Device 1 continues bounded recovery/error-path review and tests; Device 1 then independently reconciles the latest Device 2 evidence and both gate checklists before any joint integration.


## GOVERNANCE DECISION — SWITCH TO SINGLE-DEVICE DEVELOPMENT — 27 December 2026

**Supersedes all earlier instructions in this ledger that require parallel Device 1/Device 2 execution, matched readiness gates, or a Device 2-owned active cycle.**

- Sole active developer: **Device 1**, repository `PeareMichael/Syntax`. All new implementation, integration, test execution, evidence collection, milestone tracking and acceptance are owned by Device 1.
- Device 2 repository `PeareMichael/Syntax-plugin-foundation` becomes **read-only reference/source archive**. No further parallel development or independent milestone progression. Preserve current commits, PR #4, five-cycle evidence and H-0004 handoff as-is; do not close, merge, rewrite or delete anything under this decision.
- Device 1 will selectively adopt Device 2's reusable Universal Plugin Foundation assets only after source revision/provenance, licence, security, compatibility and dependency review. Device 2 CI evidence remains evidence about its own source only, not host integration or acceptance.
- Retire the dual-gate SM-01 completion condition. Replace it with a Device 1-owned sequence: (1) inventory and qualify reusable Device 2 assets, (2) close host security/recovery gaps, (3) selectively consolidate approved assets, (4) execute host/plugin contract, regression and end-to-end tests, (5) record single-device acceptance.
- All prior approval restrictions remain. This switch does not authorise contract pin/migration, signing, real trust enrollment, APK build/release, install, capability grant, external publication, deployment, merge or irreversible changes.
- Immediate owner action: Device 1 read-only inventory of Device 2's immutable source and handoff evidence, then a provenance-linked adoption plan. No bulk copy or unreviewed code import.


## PRIORITY UPDATE — PERSONAL PMS APK IS NEXT — 27 DECEMBER 2026

The next milestone is the updated **personal-use SYNTAX release APK with the built-in Plugin Management System included**. Device 1 is the only active developer. This priority supersedes starting with the Device 2 asset inventory; Device 2 stays read-only.

Fast path: (1) verify active Device 1 source HEAD and current installed package/version/signer/updater constraints; (2) audit PMS source and tests into implemented / partial / blocked / absent; (3) reconcile personal-release workflow source pin and version; (4) implement only the minimum safe PMS gaps; (5) batch exact-commit tests and CI; (6) verify candidate package metadata, signer continuity, updater compatibility and digest; (7) pause for separate explicit APK build/signing approval; (8) deliver the approved personal APK for the user to install and test.

The inspected `.github/workflows/android-browser-personal-release.yml` was pinned to `0d3045c28aa98aa54447e26b4c11f8924f8a515a` and hardcoded versionCode `4` / versionName `0.2.2`. Reconcile these against the actual current product source before any workflow dispatch. They are not accepted as the new release baseline.

Acceptance must distinguish PMS UI/records from actual secure package admission, consent, installation, execution, permission enforcement, diagnostics and removal. No capability is marked complete without evidence. Preserve app identity, signing/updater keys, user data, browser and updater behaviour. No emulator, public release, merge, production contract migration, trust enrollment or assistant-performed device install.

**Status:** NOT STARTED — priority and breakdown recorded; no implementation/build/sign/install has been performed. The user's milestone request does not waive the separate explicit approval required before APK build/signing.


## PERSONAL PMS APK MILESTONE — LIVE AUDIT PROGRESS — 27 DECEMBER 2026

- Active owner remains Device 1 only. Device 2 remains read-only.
- Verified Device 1 candidate: `device-1/package-inventory-preflight-2026-12-26` @ `20685da4edbfc4db1288d79d38746616b4f638d0`; PR #23 OPEN / DRAFT / UNMERGED.
- Exact-head JVM report artifact `17955081351` inspected: **222 tests, 0 failures, 0 errors, 0 skipped**. Instrumentation test sources compiled; instrumentation tests NOT RUN. Exact-head contract validation passed.
- PMS source audit confirms the built-in UI, metadata persistence, private staging, strict preflight, signature/trust checks, consent and transaction recovery exist. The flow stops at read-only admission review; production install/runtime/broker/enforced capabilities/Diagnostics execution and actual package removal are not present or proven. Metadata toggles remain metadata-only.
- Prepared the milestone-branch personal-release workflow to check out the exact PMS-enabled candidate commit. Workflow commit `63b85fc824cd6cc42398f2e906309a2cea305b89`, blob `583a2a2d9664ea990c7db93495b0718fba969a9f`, read-back verified. No workflow dispatch or APK build/signing.
- Default-branch release workflow still points at the older non-PMS source; candidate PR workflow has stale 2 / 0.2.0 assertions. Both are explicitly excluded from dispatch.
- User's installed version/signer remain unverified. Upgrade-in-place cannot yet be claimed.
- Next: finish release/updater history and owner-install baseline audit, then lock the minimum personal-use scope. Stop for explicit APK build/signing approval.

## PERSONAL PMS APK MILESTONE — OWNER DEVICE FEEDBACK ADDENDUM — 27 DECEMBER 2026

The owner inspected the browser toolbar and built-in Installer & Updates screen on the Samsung Android device after the signed 0.2.3 browser validation candidate was built.

### Additional requirements for the next personal-use PMS-enabled update

1. **Browser address/search field expansion (deferred UI fix).** The compact neon-green toolbar is present on-device and matches the approved control order, but the address/search field does not expand its usable text area as expected while the user focuses/types a long URL. Fix this in the next PMS-enabled personal update. The field must use the available flexible toolbar width and keep the approved SYNTAX mark, Home, new-tab, tab count and overflow controls fixed in position and size. Preserve the approved compact single-row layout, neon-green styling and all existing browser behaviour.

2. **Built-in updater installation/discovery fix.** The on-device Installer & Updates screen showed installed version 0.2.2 (code 4), status 'Update check failed: No published SYNTAX release was found', no verified package waiting, and disabled Download/Install/Retry controls. The signed 0.2.3 (code 5) validation candidate exists as a short-lived CI artifact, but no GitHub release was published. The next PMS-enabled update must make the supported release/manifest discovery and installation path reliable end-to-end: discover the intended release and signed manifest; download the APK; verify manifest signature, APK digest, package identity, version and installed signing-certificate continuity; hand the verified package to Android; preserve Android's user confirmation; and correctly report success, cancellation, retry and failure. Do not weaken verification or bypass Android confirmation.

### Milestone sequencing and evidence

- These two requirements are added to the personal PMS-enabled update scope and acceptance checklist; they are not yet fixed or passed.
- Preserve the browser toolbar design and existing app identity, signing/updater keys, user data and unrelated screens.
- Treat the missing published release in the screenshot as an observed current state, not as permission to publish. No release publication is authorised by this addendum.
- Device 1 remains the sole active developer; Device 2 remains read-only reference.
- Continue the existing personal PMS APK milestone from its latest verified checkpoint. Audit the exact candidate source and updater/release workflow, then implement/test the minimum safe PMS and updater gaps. Keep APK build/signing, installation, merge, release/publication and deployment behind their existing separate approval gates.
- No source implementation, workflow dispatch, APK build/signing, release publication, merge, deployment, key/trust change or device installation was performed by this addendum.

**Status:** Scope amendment recorded; both new requirements are OPEN / NOT IMPLEMENTED / NOT DEVICE-VERIFIED.

## PERSONAL PMS UPDATE — FOLLOW-UP IMPLEMENTATION CHECKPOINT — 27 DECEMBER 2026

- Follow-up branch: `device-1/personal-pms-browser-updater-followup-2026-12-27`.
- Draft PR #27: `https://github.com/PeareMichael/Syntax/pull/27`; base is the current PMS candidate branch `device-1/package-inventory-preflight-2026-12-26` at `61899b86c2807eea47595e6bd7d45fcf639bc968`; follow-up head `359d1a4245b9eb3dc434451825ac3ed3d01da29f`.
- MainActivity now carries the approved compact single-row neon-green toolbar and Home action into the PMS candidate; existing PMS menu and Installer & Updates navigation are preserved. The single-line address field is configured for horizontal scrolling. Physical-device expansion behaviour remains OPEN / NOT VERIFIED.
- The personal-use signed validation workflow now asserts package `com.pearemichael.syntax`, versionCode 5, versionName 0.2.3 and artifact filename `syntax-0.2.3.apk`. It remains manual-dispatch only; no build was triggered.
- Added the follow-up branch to the no-emulator JVM and contract-validation workflow branch filters.
- Exact-head contract-validation run `52136133621` on `359d1a4245b9eb3dc434451825ac3ed3d01da29f` completed SUCCESS.
- Exact-head JVM unit-test run `52136133592` on the same commit is PENDING / QUEUED at this checkpoint; no JVM test result is claimed.
- Read-only updater review: `BrowserUpdateChecker` queries the official GitHub latest-release API and requires the signed `syntax-update.json` release asset. The phone's 404 / “No published SYNTAX release was found” is explained by the absence of a published release; the short-lived Actions artifact is not discoverable through this API. `InstallerActivity` correctly keeps download/install/retry disabled until a newer signed manifest/package is selected and verified. `BrowserUpdateInstaller` performs bounded download, digest, package/signer checks, private retention and Android user-confirmed handoff. End-to-end update installation remains BLOCKED on a separately approved release publication and physical-device test; do not bypass the approval gate.
- No merge, APK build/signing, release publication, deployment, key/trust change or physical-device install was performed.

**Current status:** Follow-up source/workflow changes are committed and draft PR #27 is open. Contract validation PASS; JVM tests PENDING; address-bar physical acceptance NOT RUN; updater end-to-end test BLOCKED pending publication approval. Continue with the personal PMS update milestone; Device 2 remains read-only.

## PERSONAL PMS UPDATE — DISABLED PACKAGE INSTALL IMPLEMENTATION CHECKPOINT — 27 DECEMBER 2026

- Active follow-up branch: `device-1/personal-pms-browser-updater-followup-2026-12-27`.
- Draft PR #27 remains open and unmerged: https://github.com/PeareMichael/Syntax/pull/27.
- The next PMS-enabled app candidate is version `0.2.4` / versionCode `6`; 0.2.3 remains the earlier browser validation candidate. The manual signed workflow is aligned to 0.2.4 but has not been dispatched.
- Added a private installed-disabled package store with atomic placement and digest/size verification.
- Added a separate final **Install disabled** confirmation after fresh publisher/trust/consent/API/catalogue review. Successful installation persists `INSTALLED_DISABLED` metadata and a durable transaction state. It does not load or execute plugin code and grants no capabilities.
- Added startup reconciliation for exact digest-bound interrupted install completion; installed packages are excluded from review cancellation and rollback.
- Added JVM tests for private package storage, tampering, explicit final confirmation and durable installed-disabled state.
- The existing JVM workflow was still queued/pending while rapid source commits were being pushed; previous intermediate runs were cancelled by the workflow's configured same-branch concurrency policy. Contract validation passed on `f34298ec9cf3236b4de27821c4a0f5543dc24738`, but that result predates the final installation and version changes. Latest combined exact-head CI is pending; no tests are claimed passed for it yet.
- The browser address field's horizontal text scrolling is in source but physical expand-while-typing acceptance remains open. Preserve the approved compact neon-green toolbar.
- The app updater still uses the signed official GitHub release + `syntax-update.json` path. The phone screenshot's 404 is expected while no matching release has been published. The short-lived CI artifact is not a release asset. End-to-end updater installation requires separate approval to publish the matching signed APK and manifest, then owner-run device verification.
- No APK build/signing, merge, release publication, deployment, key/trust change or physical-device installation was performed.
- Device 1 remains the sole active developer; Device 2 remains read-only reference.

**Status:** Disabled-package installation source path implemented but exact-head JVM/contract validation pending. Plugin execution/runtime, capability enforcement, uninstall and device acceptance remain open.
## PERSONAL PMS UPDATE — EXACT-HEAD VALIDATION RESULT — 27 DECEMBER 2026

- Tested source head: `4be704752907efb6412be3e16fc190ded5ba4f88`.
- Android no-emulator JVM workflow #52137310016: **SUCCESS**; JVM unit-test task and Android instrumentation test-source compilation passed.
- Plugin contract validation #52137310028: **SUCCESS** on the same exact source head.
- Test-report artifact `17987286771` uploaded successfully.
- Prior test attempt `52137072078` reported 227 tests / 1 failure because the new tamper test changed file size before digest verification. The fixture was corrected to same-length tampering; the latest exact-head run passed.
- The source checkpoint includes private disabled-package storage, explicit host install confirmation, durable `INSTALLED_DISABLED` transaction state, startup reconciliation and the 0.2.4/code 6 candidate configuration.
- The latest source-validation runs did not assemble or sign an APK, run emulator/instrumentation tests, publish a release, merge, deploy or install on the physical device.
- Draft PR #27 remains open and unmerged. Follow-up documentation-only commit records the exact-head validation result.

**Status:** Source/JVM and contract gates pass for the tested source head. Physical-device UI acceptance, updater end-to-end publication/install, plugin runtime execution, capability enforcement and uninstall remain open.
## PERSONAL PMS UPDATE — CAPABILITY GATE AND UPDATER HARDENING — 27 DECEMBER 2026

- Follow-up implementation branch: `device-1/personal-pms-browser-updater-followup-2026-12-27`.
- Draft PR #27 remains open, draft and unmerged: https://github.com/PeareMichael/Syntax/pull/27.
- Current follow-up source head: `ad3b7f6b1490c5d44134a1639929deee08c29235`.
- Added `PluginCapabilityEnforcer`, a fail-closed per-operation authorization decision point. Every authorization re-reads the current plugin record and explicit permission store; it checks session open/closed state, plugin existence and enabled state, version binding, declared capability and exact host-supported capability version. Absent/revoked permission denies; storage errors propagate rather than allowing.
- Added 10 JVM tests covering deny-by-default, explicit grant, undeclared capability, unsupported version, disabled plugin, disable during a session, permission revocation during a session, plugin version change, closed session and missing plugin.
- Hardened updater source: `BrowserUpdateChecker.checkForUpdate(null)` now fails before network activity; retained update verification rejects null app context and malformed version-name metadata before inspecting retained bytes.
- Read-back verified the branch points to the same head as PR #27, the capability enforcer performs a per-operation permission read and explicitly does not cache authorization, and the retained updater context/version guard is present.
- Android no-emulator workflow #52137967327 **SUCCESS** on exact source head `ad3b7f6...`; 238 JVM tests passed, 0 failures, 0 errors, 0 skipped (verified by downloaded XML report artifact `17987596618`). Android instrumentation test-source compilation passed. No emulator, instrumentation execution or APK assembly.
- Plugin contract validation #52137967307 is pending/queued on the same exact head. Earlier exact-head success #52137464329 on `81081ba...` predates these new source changes and is not substituted for the pending run.
- CI report artifact `17987596618` (`syntax-browser-unit-test-reports`) was uploaded successfully.
- `PluginCapabilityEnforcer` is an authorization gate only, not a plugin runtime or sandbox. Runtime composition must still verify installed package bytes and current publisher trust before opening a session, then call this gate for every host operation. Runtime isolation, resource limits, IPC/session broker, cancellation, timeouts, in-flight revocation and UI wiring remain incomplete.
- Browser updater still needs a separately approved signed GitHub release containing both the APK and `syntax-update.json` before the phone's release checker can discover an update. The CI report artifact is not a release asset.
- No APK build/signing, physical-device test, merge, release publication, deployment or signing/trust-key changes occurred.

**Status:** Per-operation capability authorization foundation and small updater fail-closed guards implemented. JVM suite passed on exact head; contract validation remains pending. Production runtime and end-to-end device acceptance are not complete.
## PERSONAL PMS UPDATE — REQUIRE PACKAGE VERIFICATION BEFORE CAPABILITY SESSION — 27 DECEMBER 2026

- Follow-up branch advanced to `8b238719db84a106d1e0daca19cd34879c667084`; PR #27 head read-back matched this commit, remains open/draft/unmerged.
- Tightened `PluginCapabilityEnforcer`: session opening now requires an injected `InstalledPackageVerifier` that must verify exact installed package bytes and the publisher's current trust status. A missing verifier is rejected at construction; a false verification result prevents session creation; verifier I/O errors propagate and cannot create a session.
- Added JVM tests for unverified package rejection and package/current-trust verification failure propagation.
- CI started for exact head: Android JVM workflow #52138398890 in progress; plugin contract workflow #52138398847 pending. Previous ad3 JVM success (238 tests) remains valid only for ad3; no pass is claimed yet for 8b23871.
- This remains a security boundary only. No production verifier/runtime implementation is wired into an executable plugin host yet; no plugin code executes.
- No APK build/signing, physical-device test, merge, release publication, deployment or signing/trust-key changes occurred.
## PERSONAL PMS UPDATE — EXACT-HEAD CI PASS FOR PACKAGE-VERIFIED CAPABILITY GATE — 27 DECEMBER 2026

- Follow-up implementation branch exact head: `8b238719db84a106d1e0daca19cd34879c667084`.
- Android no-emulator workflow #52138398890: **SUCCESS**. Downloaded and inspected JUnit XML artifact `17987269909`: **240 tests, 0 failures, 0 errors, 0 skipped**; `PluginCapabilityEnforcerTest` contributed 12 passing cases. Android instrumentation test-source compilation passed. No emulator/instrumentation execution or APK assembly.
- Plugin contract validation #52138398847: **SUCCESS** on the same exact head; Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check both passed.
- The capability session now requires an injected installed-package/current-publisher-trust verifier; false results prevent session creation and I/O failures propagate. The enforcer checks live plugin state/version/declaration/catalogue and explicit permission on each authorization call.
- Updater source guard changes are included: missing app context is rejected before release-check network activity; retained update context and version metadata are validated before APK re-verification.
- CI report artifact `17987269909` (`syntax-browser-unit-test-reports`) uploaded successfully; retention through 3 January 2027.
- PR #27 remains open, draft, and unmerged. No production runtime, sandbox, package-verifier implementation, UI permission wiring, or end-to-end updater publication/device acceptance is claimed.
- No APK build/signing, physical-device test, merge, release publication, deployment or signing/trust-key changes occurred.
## PERSONAL PMS UPDATE — CONCRETE INSTALLED-PACKAGE VERIFIER AND PROTOCOL BROKER FOUNDATION — 27 DECEMBER 2026

- Device 1 follow-up branch: `device-1/personal-pms-browser-updater-followup-2026-12-27`; current source head `ef891b420fb2eec5627272f03af04d09d7eb34a6`; PR #27 remains open, draft and unmerged.
- Added `LocalInstalledPluginPackageVerifier`: re-reads the host plugin record, requires the current record to remain enabled and unchanged, finds exactly one matching host-private package, rejects missing/ambiguous/symlink/non-regular files, verifies directory/file privacy and exact size/SHA-256, then revalidates the manifest, payload inventory and Ed25519 publisher signature using a fresh lookup in the host-owned trust store.
- Added `PluginPackagePreflightService.inspectInstalledPackage` for read-only verification of already installed bytes and strengthened installed-store revalidation to check canonical private directory and owner-only package file permissions.
- Added 7 verifier JVM tests: valid trusted package, immediate trust revocation, byte tampering, missing package, stale/disabled record, ambiguous package match, and symbolic-link rejection.
- Added `PluginHostOperationBroker`, a typed dispatch boundary for the existing `syntax.plugin/1` allowlist. It binds identity to the host session, checks exact method parameter shapes, bounds values and request counts, enforces unique request IDs, re-runs the capability gate on each request, sanitizes host errors, and exposes cooperative cancellation checks for deadline/session-close/permission-revocation.
- Added broker JVM tests for fresh grants, rejection of caller-supplied identity, request ID reuse, unknown/unregistered methods, malformed IDs/params, disable/close, and sanitized exceptions.
- Plugin contract workflow #52141348903: **SUCCESS** on exact head `ef891b4...` (Draft 2020-12 and independent Ajv).
- Android JVM workflow #52141348909: **IN PROGRESS** on exact head `ef891b4...`; tests are running. No pass claimed until completion and JUnit XML inspection. Prior 240-test success on `8b238719...` does not cover these later additions.
- No actual JS runtime/sandbox, transport parser, production host handler set, hard cancellation/termination adapter, storage quota enforcement, active-session trust invalidation, or UI wiring is implemented. The broker is a typed dispatch foundation only; cancellation is cooperative.
- Publisher identity enrollment and trust-anchor selection remain unapproved; no key was enrolled or changed.
- Candidate remains 0.2.4 / code 6. No APK build/signing, physical-device test, merge, release publication or deployment occurred.
## EXACT-HEAD PMS VERIFIER + BROKER CI ACCEPTANCE — 27 DECEMBER 2026

- Follow-up source head: `0a19f789b0c4fa1f419cd91e4bc38ad821cf905e`; branch and draft PR #27 head were read back and matched. PR remains open, draft, unmerged.
- Android no-emulator workflow #52141525705: **SUCCESS** on exact head. Downloaded and inspected artifact `17989176693` (`syntax-browser-unit-test-reports`): **255 tests, 0 failures, 0 errors, 0 skipped across 19 XML suites**. The 7 `LocalInstalledPluginPackageVerifierTest` cases and 8 `PluginHostOperationBrokerTest` cases all passed.
- Android instrumentation test-source compilation passed. No emulator/instrumentation execution or APK assembly.
- Plugin contract workflow #52141525693: **SUCCESS** on exact same head, including Draft 2020-12 schema/fixture/semantic checks and independent Ajv cross-check.
- First JVM run on predecessor `ef891b4...` exposed two test expectation mismatches: the concrete verifier deliberately throws I/O integrity/ambiguity errors rather than returning false. Tests were corrected to assert fail-closed exceptions; exact-head rerun passed all 255 tests.
- Concrete verifier checks current host metadata, exact installed package uniqueness, canonical/private storage, regular file/no symlink, size/SHA-256, manifest/inventory and current publisher signature/trust. Revocation and byte-tamper regression cases passed.
- Typed protocol broker foundation enforces method allowlist, exact request parameter shapes, bounded values, per-session unique request IDs, per-operation capability authorization, and cooperative cancellation checks; host handler registry remains injected, with no production handler set wired.
- Next runtime adapter is already specified by the unchanged host contract as AndroidX JavaScriptSandbox. Current app module has not added the engine dependency or runtime bridge yet. Research confirms stable `androidx.javascriptengine:javascriptengine:1.1.1` (release 23 Sep 2026); use stable rather than 1.2 alpha. Require dedicated legacy/isolated process support, heap limit, message ports, and termination support before enabling plugin execution. Device support still needs testing.
- No independent publisher identity enrollment/trust-anchor policy, APK build/signing, physical-device test, merge, release publication, deployment or signing/trust-key changes occurred.
## ISOLATED ANDROIDX RUNTIME + STRICT PROTOCOL BRIDGE — EXACT-HEAD ACCEPTANCE — 27 DECEMBER 2026

- Device 1 branch `device-1/personal-pms-browser-updater-followup-2026-12-27`; exact tested head `c7411af8ccf3bf41eea7e52438bcb530fb942783`; PR #27 remains open, draft and unmerged. PR body updated and read back.
- Added stable dependency `androidx.javascriptengine:javascriptengine:1.1.1` and `AndroidXPluginRuntime`. Startup fails closed unless AndroidX sandbox is supported and the device reports isolate heap-limit, isolate termination, message-port and promise-return features. Runtime applies a 32 MiB isolate heap, 256 KiB entrypoint ceiling, one active runtime, bounded 32-task callback queue and a 10-second request deadline. Stop revokes the session immediately, emits `lifecycle.stop`, and schedules forced sandbox cleanup.
- Runtime start is bound to the exact verified plugin ID/version token and the same `PluginCapabilityEnforcer` instance as the broker. Current installed package and publisher trust are rechecked immediately before executing entry source and again when constructing the lifecycle-start grant snapshot.
- `LocalInstalledPluginPackageVerifier.loadVerifiedEntrypoint` reads the entrypoint only from a currently trusted, private, digest-verified installed package; validates the manifest/inventory and entrypoint SHA-256; enforces strict UTF-8 and the runtime byte ceiling; and returns a host-created `VerifiedPluginEntrypoint` token.
- `PluginProtocolJson` parses exact `syntax.plugin/1` request envelopes with strict UTF-8, duplicate-key rejection, exact field allowlists, bounded message/depth/member counts, finite numbers and Unicode validation. Responses and lifecycle events are bounded JSON. The isolate receives a non-writable host `syntaxHost` API; no website JS bridge is exposed.
- `PluginHostOperationBroker` is connected to the message-port adapter; requests are dispatched against host-session identity and re-authorized against current package trust, plugin state/version, declarations, supported capability version and explicit grants. Session stop closes the broker session; runtime timeout triggers forced sandbox shutdown.
- Added tests for strict protocol parsing, mandatory runtime feature combinations, entrypoint loading from verified installed bytes, active-session trust revocation and lifecycle grant-snapshot trust revalidation.
- Android JVM workflow #52143340462: **SUCCESS** on exact head. Downloaded and inspected artifact `17989657551`: **273 tests, 0 failures, 0 errors, 0 skipped across 21 suites**. `PluginCapabilityEnforcerTest` 15, `PluginProtocolJsonTest` 8, `LocalInstalledPluginPackageVerifierTest` 8 and `PluginRuntimeFeatureGateTest` 6 all passed.
- Android instrumentation test-source compilation: **SUCCESS** on exact head; no emulator execution, no physical-device test, and no APK assembly.
- Plugin contract workflow #52143340499: **SUCCESS** on exact same head, including Draft 2020-12 semantic checks and independent Ajv validation.
- An intermediate exact-head test run (#52143221749 on `3bea953...`) exposed one test-fixture error: the new lifecycle grant-snapshot test had not explicitly granted its capability. The fixture was corrected in `c7411af...`; the exact-head rerun above passed all 273 tests.
- Contract remains `0.1.0-draft`; candidate remains `0.2.4` / code 6; approved toolbar source is unchanged.
- Remaining: runtime adapter is not yet wired into the production PMS UI/lifecycle composition root; storage/UI/health handler registry and storage quota enforcement are not implemented; permission-change/update lifecycle notifications and method-specific response schema checks remain; on-device sandbox support, heap enforcement, message ports, termination and hostile-runtime behavior must be proven on the Samsung device. The Android instrumentation test is compiled but not executed.
- No APK build/signing, physical-device test, merge, release publication, deployment, or signing/trust-key enrollment/change occurred.
## STABLE ANDROIDX JAVASCRIPT RUNTIME + STRICT PROTOCOL TRANSPORT — EXACT-HEAD ACCEPTANCE — 27 DECEMBER 2026

- Device 1 PMS follow-up branch / PR #27 exact head: `c7411af8ccf3bf41eea7e52438bcb530fb942783`. Branch and PR head were read back and matched. PR #27 remains open, draft and unmerged.
- Added stable `androidx.javascriptengine:javascriptengine:1.1.1` dependency. The runtime uses the stable API's app-exclusive connected isolated process (`createConnectedInstanceAsync`), not the 1.2 alpha dedicated/shared API.
- Runtime refuses to start unless `JavaScriptSandbox.isSupported()` and all mandatory features are present: `JS_FEATURE_ISOLATE_MAX_HEAP_SIZE`, `JS_FEATURE_ISOLATE_TERMINATION`, `JS_FEATURE_MESSAGE_PORTS`, and `JS_FEATURE_PROMISE_RETURN`. An explicit 32 MiB heap ceiling is applied.
- Only one runtime may be active. Startup requires a current enforcer session bound to the exact verified plugin ID/version, a verified entrypoint token created only by `LocalInstalledPluginPackageVerifier`, and a broker bound to the same enforcer.
- `loadVerifiedEntrypoint` rechecks current installed package bytes and publisher trust, validates manifest/inventory, enforces entrypoint size and digest, and performs strict UTF-8 decoding before creating the package-private `VerifiedPluginEntrypoint` token.
- `AndroidXPluginRuntime` establishes the named message port, installs the JS bootstrap and request API, connects parsed requests to `PluginHostOperationBroker`, returns protocol-v1 response envelopes, delivers lifecycle events, and emits a host-owned `lifecycle.start` snapshot with plugin version, API version, current granted capabilities and non-authorizing session context.
- Stop closes the broker session immediately, sends one bounded lifecycle stop event, then closes the message port, isolate and exclusive sandbox process after a bounded 250 ms grace period. Requests are subject to the broker deadline and runtime fail-closed termination; callback queue is bounded.
- `PluginProtocolJson` enforces exact protocol/type/request envelope fields, strict UTF-8 and Unicode, duplicate-key rejection, malformed/trailing JSON rejection, 64 KiB message ceiling, depth/member bounds and bounded JSON response/event encoding.
- Added Android instrumentation test `PluginJavaScriptSandboxCapabilityTest` to query required feature support on-device. CI only compiled the instrumentation test source; it did not run on an emulator or physical device.
- Android JVM workflow #52143340462: **SUCCESS** on exact head. Downloaded/inspected artifact `17989657551`: **273 tests, 0 failures, 0 errors, 0 skipped across 21 suites**. This includes 15 capability-enforcer tests, 8 strict protocol JSON tests, 8 broker tests and 6 runtime feature-gate tests.
- Android instrumentation test-source compilation: **SUCCESS**; no instrumentation execution or APK assembly.
- Plugin contract workflow #52143340499: **SUCCESS** on same exact head; Draft 2020-12 schema/fixture checks and independent Ajv validation passed.
- A predecessor run on `3bea953...` exposed a missing explicit capability grant in the new lifecycle snapshot test fixture; the test was corrected and the exact-head rerun passed.
- Contract remains `0.1.0-draft`; app candidate remains `0.2.4` / code `6`; approved browser toolbar preserved.
- Remaining: physical-device feature proof; production storage/UI/health handler registry and PMS composition-root/lifecycle wiring; method-specific result validation; runtime resource/termination hostile tests; full plugin install/enable/run/disable/revoke/uninstall acceptance. Native host handlers must be bounded and poll cooperative cancellation.
- No APK build/signing, physical-device run, merge, release publication, deployment, or publisher-key/trust-anchor changes occurred.
## Production PMS host-operation integration — 27 December 2026

Implementation checkpoint: `e21eaa0f782919aca5f23d47407376464daa9dac` (branch and PR head read back matched; PR remains open, draft, unmerged).

- Added `PluginHostCompositionRoot`: composes the current capability enforcer, permission store, lifecycle service and bounded host-operation registry into one host-owned broker.
- Added `PluginHostOperationRegistry` with injected host-only panel and health providers plus private storage handlers for `storage.get`, `storage.put`, and `storage.delete`.
- Added `PluginPrivateStorage`: plugin-ID-derived private namespace, atomic JSON replacement, symlink/path checks, 256 KiB total serialized quota, 512-key ceiling, 16 KiB per-value serialized ceiling, and owner-only file/directory permissions.
- Broker now rejects method-specific response-shape mismatches. Storage response shapes follow protocol v1; panel success is `{panelId,presentation:"accepted"}`; health summary follows the fixed schemaVersion/checkedAt/overallStatus/subsystems shape and only the five enumerated subsystem IDs/status values.
- Host panel and health adapters receive the authenticated plugin ID from the broker; plugin request parameters cannot choose another identity. The health provider is required and no health data is exposed if it cannot supply the fixed contract shape.
- Added `AndroidXPluginRuntime.stopPlugin(pluginId, reason)` and `PluginHostCompositionRoot.disable/revoke/remove` lifecycle hooks. Permission revocation persists removal before terminating the matching active runtime; disable and uninstall stop the matching runtime before changing lifecycle metadata.
- Fixed lifecycle grant snapshots to re-check installed package bytes and current publisher trust, rather than returning cached/unchecked grants.
- Preserved contract `0.1.0-draft`, toolbar and candidate `0.2.4` / code `6`.

Validation on exact head `e21eaa0f782919aca5f23d47407376464daa9dac`:
- Plugin contract validation run #52145046656: in progress at time of this record.
- JVM/Android unit-test workflow #52145046517: in progress at time of this record; no APK assembly, signing or emulator execution in this workflow.
- Earlier exact-head runs on prior commits were cancelled by newer pushes and are not acceptance evidence for this head.
- Physical-device validation, actual UI presenter integration, concrete health-summary provider integration, runtime host startup from the PMS screen, and full install/enable/execute/revoke/uninstall acceptance remain open.
- No APK build/signing, physical-device run, merge, publication or deployment.

## Follow-up correction — protocol-v1 response alignment and CI repair

Latest source checkpoint: `b149f01858fd3db747a457f8eb3deb95e035f9af` (branch head read back). The earlier JVM run #52145046517 failed at Java compilation because the newly added response validator lacked its final default `return false`. This was fixed in `b149f01858fd3db747a457f8eb3deb95e035f9af`; the exact-head rerun is #52145195977 and was queued when this note was written.

A protocol review against `docs/contracts/PLUGIN_PROTOCOL.md` and the shared fixtures found two response-shape mismatches in the first implementation. They are corrected:
- Panel result now follows `{panelId,presentation:"accepted"}`.
- Health summary now follows the fixed `schemaVersion/checkedAt/overallStatus/subsystems` structure with enumerated IDs/statuses, not an invented aggregate object.
- Storage values are converted from org.json structures into bounded Java JSON values before broker responses; the per-value serialized ceiling and 512-key ceiling are enforced in addition to the 256 KiB store quota.
- Broker rejects any unsupported method result shape.
- Broker test fixture now asserts the exact panel result contract.

Contract validation #52145195943 on the same head was running at record time. Do not treat the preceding JVM failure or earlier cancelled runs as passing evidence. Final acceptance waits for #52145195977 (JVM tests, instrumentation-source compilation and report artifact) to complete successfully.


## Device 1 PMS follow-up checkpoint — 27 December 2026 (UTC)

- Source branch: `device-1/personal-pms-browser-updater-followup-2026-12-27`
- Source HEAD read back: `b149f01858fd3db747a457f8eb3deb95e035f9af` (advanced beyond requested checkpoint `4a36df8a60b986626d1951533139f74a808b4f51`). PR #27 head matched at inspection; PR remains open, draft and unmerged.
- Contract/candidate pins: `0.1.0-draft`; `0.2.4` / versionCode `6` (read from `app/build.gradle`).
- Android JVM workflow #52145195977: SUCCESS on exact HEAD. Downloaded artifact `17989952859` (`syntax-browser-unit-test-reports`) and inspected all 21 JUnit XML suites: **274 tests, 0 failures, 0 errors, 0 skipped**. Instrumentation test sources compiled; no emulator or device execution.
- Plugin contract workflow #52145195943: SUCCESS on exact HEAD; Draft 2020-12 schema/fixture/semantic checks and independent Ajv cross-check completed successfully.
- Production composition gap: `PluginHostCompositionRoot` exists and creates a `PluginHostOperationRegistry` and broker, but source inspection of `PluginManagementActivity` found no reference/instantiation of this root. The screen still updates lifecycle metadata directly and explicitly describes enable/disable as metadata-only; no production PMS-screen runtime startup/stop path is proven.
- Health-consent gap: the registry accepts an injected `HealthSummaryProvider` and the broker re-authorizes the `health.summary.read` capability per request. The PMS permission UI can explicitly grant/revoke declared capabilities, but no concrete host health provider, health-data source consent adapter, or verified user-consent gate was found in the activity/registry path. Therefore health summary privacy gating is NOT accepted as complete; provider must fail closed until a concrete, separately consent-aware implementation is wired.
- Duplicate handler implementations exist (`PluginHostHandlerRegistry` and `PluginHostOperationRegistry`); the composition root uses the latter. Avoid treating the former as the production path without evidence.
- Acceptance remains BLOCKED on actual PMS UI composition-root wiring, concrete consent-gated health provider, runtime lifecycle/revocation integration from screen/store events, and tests for those integrations. No source fix was committed in this checkpoint because the missing host provider and screen wiring require a coherent production integration rather than a misleading test-only claim.
- No APK build/signing, physical-device execution, merge, publication or deployment. Preserve contract/candidate pins and draft status.


## PMS integration continuation review — 27 December 2026 (UTC)

- Requested starting HEAD: `b149f01858fd3db747a457f8eb3deb95e035f9af`; live branch and PR #27 head both re-read as the same SHA. PR remains open, draft and unmerged.
- Existing exact-head CI remains green: Android JVM run `52145195977`; plugin contract run `52145195943`. Previously inspected JUnit artifact `17989952859`: 274 tests, 0 failures, 0 errors, 0 skipped, 21 suites. These are baseline results, not tests of new integration changes (none were committed in this continuation).
- Read-back confirms `PluginManagementActivity.java` (720 lines) has no `PluginHostCompositionRoot` reference and no `HealthSummaryProvider`; its enable/disable UI still states it only changes PMS metadata. The activity's permission UI persists capability grants/denials directly; revocation does not call a runtime termination owner.
- `PluginHostCompositionRoot` currently owns a broker and lifecycle metadata helper but exposes no enable/start method and does not itself verify/load/start a `VerifiedPluginEntrypoint`. Existing `AndroidXPluginRuntime.start` is separate. Therefore simply constructing the root in the Activity would not constitute production runtime wiring.
- `PluginHostOperationRegistry` requires both a panel presenter and a health provider. No approved concrete health-data source or host-owned health-consent store/flow was found in the repository paths inspected. The broker capability grant is not a separate health-data consent. Do not provide fabricated or empty-as-real health data; the health operation must remain unavailable/denied until a real source and explicit consent UX/storage are specified and tested.
- Duplicate registry ownership remains: `PluginHostHandlerRegistry` (legacy bounded SharedPreferences storage and {summary} response) and `PluginHostOperationRegistry` (production composition root, PluginPrivateStorage, panelId/presentation response) coexist. Broker method response validation and the legacy registry's expected result shape require a coordinated schema choice before deleting either implementation.
- No code was changed in this continuation: making the activity instantiate the current incomplete root would give a false impression of runtime lifecycle safety; inventing a health source or consent persistence would be unsafe. This is an integration blocker requiring a concrete host health source/consent design and a full runtime start/stop composition, not a CI failure.
- Pins unchanged: contract `0.1.0-draft`; candidate `0.2.4` / versionCode `6`. No APK build/signing, device execution, merge, publish or deploy.

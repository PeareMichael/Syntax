# SYNTAX — Implementation Readiness and Contract Reconciliation

**Status:** Engineering control record; original baseline 24 December 2026, current priority overlay 25 December 2026  
**Base:** `main` at `ca94bc34464f5b32c36f5eefc04e3b0bc85da164`  
**Purpose:** Prevent draft-contract drift and prevent substantial implementation from proceeding on unproven security or Android assumptions.  
**Authority:** Supplements (does not replace) `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`, `docs/MASTER_ROADMAP.md` and `docs/DEVELOPMENT_RULES.md`.

## 1. Verified repository baseline

At the recorded base commit:

- The `main` tree contains 41 entries and no Android application source, Gradle project, Android manifest, or app build pipeline.
- The main-branch contract index identifies `syntax.plugin-host 0.1.0-draft`.
- The detailed contract branch `contract/diagnostics-report-v1` contains a separate `0.2.0-draft` extension, including the host-generated Diagnostics report and additional trust/ZIP design documents. It is not merged into `main` and is not owner-accepted.
- The isolated branch `fix/zip-probe-maven-invocation` contains the Maven invocation correction. Its validation workflow passed in run [51662580089](https://github.com/PeareMichael/Syntax/actions/runs/51662580089), including schema/fixture checks, deterministic hostile ZIP corpus generation, Commons Compress structural probe and deferred package-stage reference checks.
- That CI run validates a reference/contract test pipeline, not a production package installer, production cryptographic verifier, Android app, runtime sandbox or device behaviour.
- The validation workflow is not present in the inspected `main` tree. It must be deliberately integrated after its workflow permissions, pinned actions/dependencies and trigger scope are reviewed. Do not assume a successful branch workflow protects `main`.

These facts are a dated checkpoint, not a substitute for rechecking GitHub before future changes.

## 2. Contract authority and version reconciliation

Until an explicit owner acceptance and controlled integration occur:

| Item | Authoritative state |
|---|---|
| Main-branch contract baseline | `syntax.plugin-host 0.1.0-draft` |
| Expanded contract candidate | `syntax.plugin-host 0.2.0-draft` on `contract/diagnostics-report-v1` |
| Protocol | `syntax.plugin/1` draft |
| Package format | `syntax-plugin-zip/1` draft |
| Host API 1.1.0 / Diagnostics report capability | Candidate extension only; not accepted or implemented |
| Validation evidence | Exact immutable candidate snapshot and run must be cited; evidence does not equal acceptance |

Rules:

1. Do not describe 0.2.0 as the main-branch contract or as accepted.
2. Do not silently copy individual 0.2.0 files into main. Review the complete descriptor, schemas, fixtures, protocol, capability catalogue, package rules and diagnostics specification as one versioned set.
3. Before promotion, run all checks against the exact candidate commit, pin that commit in the browser and plugin compatibility records, document compatibility and migration impact, and obtain owner acceptance where required.
4. Keep 0.1.0 and 0.2.0 draft evidence distinguishable. A test result for one snapshot does not validate another.

## 3. P0 readiness gates

Substantial browser/plugin implementation must be staged behind the following evidence gates. Small isolated feasibility prototypes and build-pipeline work may proceed where they do not assume an unproven security guarantee.

### R1 — Android platform and browser engine

- [ ] Record the minimum supported Android API, target SDK policy and tested device/API matrix.
- [ ] Compare Android System WebView and GeckoView for compatibility, security updates, maintenance, app size, memory, performance, downloads, permissions and lifecycle.
- [ ] Test on the intended physical Android device and at least one declared minimum-API environment where available.
- [ ] Select an engine only from measured evidence; document fallback and unsupported-device behaviour.

### R2 — Plugin runtime security

- [ ] Prove runtime availability on every declared supported Android class.
- [ ] Test process/isolation boundaries, host communication, timeout, termination, memory/resource controls, crash containment and restart.
- [ ] Verify hostile plugin input cannot access arbitrary filesystem, browser data, page DOM, cookies, history, native APIs or undeclared network.
- [ ] Document controls the platform cannot enforce. Do not label a runtime a sandbox beyond evidence.

### R3 — Publisher trust and update provenance

- [ ] Specify first publisher enrolment and proof of control.
- [ ] Define authenticated trust-anchor distribution, key purpose and plugin/publisher binding.
- [ ] Define rotation, revocation, compromise response, recovery, validity and anti-rollback.
- [ ] Authenticate release metadata and bind source commit, build workflow, package digest and publisher statement.
- [ ] Keep browser APK signing identity separate from plugin publisher identities.
- [ ] Do not create keys or perform signing without the existing per-operation user approval.

### R4 — Production package admission

- [ ] Select and pin a production ZIP parser/version after review.
- [ ] Implement strict central/local header agreement, path canonicalisation, duplicate detection, limits, CRC/hash streaming and safe extraction.
- [ ] Test actual hostile binary archives, parser fuzzing, interrupted downloads, cleanup and atomic staging.
- [ ] Run the existing hostile corpus against the production implementation; reference probes alone do not close this gate.

### R5 — Storage and recovery

- [ ] Specify concrete persistent record formats, quotas, retention and backup/restore boundaries.
- [ ] Define atomic update, data preservation, rollback and uninstall semantics.
- [ ] Test process death, low storage, corrupted state and failed migrations.
- [ ] Never restore publisher trust or permission grants merely by restoring data.

### R6 — Contract and CI integration

- [ ] Reconcile the selected contract version as one complete set.
- [ ] Cross-review browser-owned contract and the separate plugin project against the exact same pinned commit/fixtures.
- [ ] Add protocol, duplicate-key, path, SemVer, inventory and capability semantic tests.
- [ ] Review CI least-privilege permissions, immutable action pins, dependency pinning, branch triggers and artifact handling.
- [ ] Integrate validation into the authoritative branch only after review; keep validation workflows unable to sign or publish.

## 4. Safe implementation sequence

1. Resolve R6 contract/version status and review CI integration.
2. Complete R1 browser engine/platform feasibility; in parallel establish a minimal native Android project and reproducible debug build that does not depend on the final plugin runtime.
3. Complete R2/R3/R4 security feasibility and production design before enabling third-party plugin execution.
4. Build browser navigation and core browser services behind the selected engine.
5. Implement the host broker and plugin lifecycle only after its runtime and trust gates are evidenced.
6. Build Universal Diagnostics against the accepted contract.
7. Generate and verify the second independent plugin from the reusable template.
8. Complete update, rollback, privacy, security and physical-device acceptance.

The minimum Android scaffold must not be mistaken for a completed browser, and a debug build must not be represented as a signed release APK.

## 5. Evidence and change control

For every gate, record:

- Exact repository, branch and commit SHA.
- Exact source files and tool/dependency versions.
- Reproducible test command or workflow run.
- Pass/fail output and known limitations.
- Device/API details where relevant.
- Explicit approval record for any approval-gated action.

A gate is closed only when the relevant implementation and tests exist at the exact reported commit. Documentation, a prototype, a reference probe or a CI success on a different branch is not sufficient.

No merge, signing, key creation/change, publication, release, deployment, paid action or destructive operation is authorized by this record.


---

## Current priority and readiness correction — 25 December 2026

The baseline measurements and branch SHAs in sections 1–2 are historical checkpoints. The current verified repository state is recorded in the Goal -1 inventory. Goal -1 is now the highest priority and must finish before Goal 0 implementation.

### Goal 0 allowed implementation path

The owner-approved Goal 0 is intentionally smaller than the earlier complete-browser/plugin-platform first milestone. After Goal -1 consolidation, the following work may proceed without waiting for the production plugin-runtime gates:

- Native Android app and basic browser UI.
- Android System WebView as the initial engine behind a replaceable internal boundary.
- Address/search input and back/forward/reload/home navigation.
- Basic settings with durable persistence.
- GitHub update discovery, compatible APK selection, download, integrity/package identity verification, and Android installer handoff with user confirmation.
- Focused tests and diagnostics foundation needed to prove these Goal 0 capabilities.

The current prototype already contains a native Activity, WebView, address resolver and HTTPS navigation policy on unmerged branches. It does not yet contain durable settings or an app updater/installer flow. Goal 0 must build on the strongest existing source rather than restart from scratch.

### Gates retained for later plugin execution

The following remain mandatory before any third-party plugin code is executed or treated as production:
- R2 — plugin runtime/provider support, isolation, process termination, resource limits and broker proof.
- R3 — production publisher trust, enrolment, signature verification, rotation/revocation/recovery and anti-rollback.
- R4 — production ZIP parser, bounded safe extraction, inventory verification and atomic admission.
- R5 — plugin storage, migration, backup/restore and rollback semantics.
- R6 — one owner-accepted contract version integrated and tested on the exact commit.

The current schemas, fixtures, 80-check validation workflow and Commons Compress probe are draft/reference assets only. They do not close production gates.

### Current sequence

1. Finish Goal -1 full repository inventory, preserve all useful work, reconcile competing branches/docs/contracts and create one authoritative starting point.
2. Complete Goal 0 minimum browser, durable settings and GitHub update/installer path.
3. Complete the broader browser feature set.
4. Complete plugin runtime, trust, package admission and storage gates.
5. Implement Universal Diagnostics and then Sandbox Self-Test from the reusable template.
6. Complete exact-commit CI, emulator and physical-device acceptance.

The Work Menu's nine-control layout and behaviours are defined only in [SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md](SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md).

**Approval boundaries:** No APK build without exact explicit approval for that build. Signing operations, merges, destructive changes, release/publication/deployment, spending and sensitive access remain separately approval-gated. No readiness document authorizes those actions.

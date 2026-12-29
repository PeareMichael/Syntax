# SYNTAX — PMS + Universal Diagnostics End-to-End Milestone

**Planning checkpoint:** 26 December 2026  
**Status:** Agreed next milestone; implementation not yet started under this milestone  
**Scope:** Integrate the existing Plugin Management System (PMS) into the SYNTAX Android host, complete a real plugin installation path, then install and run Universal Diagnostics as a separate plugin to validate and report on the integrated system.

## 1. Milestone outcome

SYNTAX must be able to manage a real plugin through its own host-side Plugin Management System. Universal Diagnostics remains a separate plugin package. It must be admitted, installed, permissioned, enabled, invoked and removed/disabled through the PMS and host runtime—not called directly from a test harness.

Universal Diagnostics then acts as an end-to-end diagnostic client: it requests host-approved diagnostics, runs supported integration checks and produces privacy-filtered reports that distinguish PASS, FAIL, BLOCKED and NOT RUN. Reports must identify the tested host/build/contract/plugin versions and the evidence source. A simulated SDK test must never be presented as proof of a real host/runtime test.

## 2. Existing work to preserve and reuse

### Device 1 — `PeareMichael/Syntax`

- Current SYNTAX 0.2.3 development source is PR #19, branch `fix/installer-retained-state-lifecycle`, head `0d3045c28aa98aa54447e26b4c11f8924f8a515a`; PR #19 is open/draft and targets `feature/installer-full-ui-milestone`.
- The recent personal-use APK was built from that development source but reports app version 0.2.2 / versionCode 4. The owner reported no visible issue with the app update only. This is not PMS or plugin-runtime acceptance.
- PMS implementation already exists on isolated Device 1 branches: management activity/UI, repository and records, permission manager/store, package descriptor/validator, install coordinator/adapter interfaces, lifecycle model, manifest registration and JVM/instrumentation test sources.
- The current PMS adapter includes a fake/test adapter. It does not prove real package-byte installation or plugin execution.
- PR #20 (`device-1/plugin-contract-reconciliation-2026-12-26`) is open/draft. It records the host 0.1.0-draft / API 1.0.0 baseline against Device 2's 0.2.0-draft / API 1.1.0 candidate and supplies isolated JVM contract-consumer/parity tests. It does not migrate production Android code or approve the newer contract.
- PR #19 and PR #20 must remain separate review streams until their code/contract dependencies are understood. Do not wholesale-merge divergent branches.

### Device 2 — `PeareMichael/Syntax-plugin-foundation`

- PMS handoff documents the split: Device 2 owns SDK/package tooling and plugin-side implementation; Device 1 owns Android management UI, user consent, package admission/installation, trust, runtime, broker and host dispatch.
- PMS 0.1–0.6 foundations and JVM coverage exist on earlier branches. The historical closeout reports 85 JVM tests passed (10 PMS + 75 browser/updater); instrumentation source compilation is not an executed instrumentation test.
- Universal Diagnostics candidate exists at `plugins/universal-diagnostics/`, plugin ID `org.example.syntax.universal-diagnostics`, version 0.1.0, requesting `diagnostics.report.present` v1. Its nine tests are simulated/local candidate tests.
- Diagnostics candidate CI run 52001716871 passed 68 tests, but the artifact is explicitly test-only: placeholder signature, publisher trust not evaluated, host test blocked, and `hostInstallable=false`.
- Separate SDK regression/hardening runs 52005013048 and 52006922341 passed 71 tests each on their own revisions. These are SDK checks, not host-runtime tests; do not add separate run counts together or describe them as a single combined suite.
- Device 2 work remains separate until exact contracts and artifacts are deliberately consumed by Device 1.

## 3. Phases and today's execution target

Phases are dependency ordered. The target for today is to complete as many safe, source/CI-ready phases as possible and leave exact blockers/approval gates documented. A fully working Android plugin runtime and owner-device acceptance are not promised for one day.

### Phase 0 — Recover and freeze the working baseline

- [ ] Re-read PR #19 and PR #20 live heads, base branches, changed files and CI evidence before editing.
- [ ] Re-read Device 1 PMS implementation and Device 2 PMS/Diagnostics source at their exact current branch heads.
- [ ] Build a file-level reuse map: reuse as-is, adapt, replace fake/test-only code, or defer.
- [ ] Record current browser/updater behaviour and both owner-approved layouts as regression constraints.
- [ ] Create a dedicated integration branch from the current accepted SYNTAX development head; do not overwrite or merge the existing source branches.
- **Exit:** exact source SHAs, dependencies, preserved behaviour and selected integration branch are recorded.

### Phase 1 — Resolve the production host contract

- [ ] Compare the production host API 1.0.0 / capability catalogue 1.0.0-draft baseline with Device 2 host API 1.1.0 / capability catalogue 1.1.0-draft.
- [ ] Verify the Diagnostics request/response schema, capability name/version, privacy boundary, permission semantics, error model and compatibility rules.
- [ ] Prepare a concise migration recommendation and list any breaking changes.
- [ ] Obtain explicit owner acceptance before changing the production contract baseline. Existing PR #20 is test/reconciliation evidence, not acceptance.
- **Exit:** one pinned production contract and matching schema/fixtures are explicitly accepted, or implementation is held at the exact unresolved contract boundary.

### Phase 2 — Integrate PMS into the SYNTAX Android host

- [ ] Port/adapt the existing PMS UI, records/repository, permission store/manager and lifecycle/coordinator code into the current development source selectively.
- [ ] Register the management screen and navigation entry without changing the approved browser or Installer & Updates layouts.
- [ ] Make list/detail/empty/error/loading states and permission summaries use real persisted PMS records.
- [ ] Enforce deny-by-default and ensure UI consent maps to host-side decisions; a displayed permission record alone is not runtime enforcement.
- [ ] Add/repair host JVM and instrumentation-source tests for management UI, persistence, permission state and lifecycle.
- **Exit:** PMS is present in the current SYNTAX source, persists real records and passes available host-side tests. Instrumentation compilation is labelled as compilation, not execution.

### Phase 3 — Complete a real plugin installer and host runtime boundary

- [ ] Replace the fake adapter on the production path with a real, bounded package-admission pipeline.
- [ ] Validate package identity, manifest/schema, version, requested capabilities, archive paths, size/count limits and digest before activation.
- [ ] Implement actual signature/publisher-trust verification against an approved development trust identity; never accept the candidate's placeholder signature as trusted.
- [ ] Safely stage/extract into app-private storage, reject traversal/duplicate/unsupported entries, and activate atomically with rollback on failure.
- [ ] Implement host-side plugin lifecycle, isolated session/broker and capability dispatch required by the accepted API. Do not load arbitrary code or grant Android permissions merely because a plugin declares a capability.
- [ ] Ensure uninstall/disable/revocation and failed installation leave package bytes, records and permissions in consistent documented states.
- [ ] Add hostile-package, corrupt archive, invalid signature, unsupported API, denied permission, interruption and rollback tests.
- **Exit:** a real package can be validated and installed into the host-managed private plugin area, and the host can safely manage its lifecycle. A fake adapter or simulated package does not satisfy this exit.

### Phase 4 — Prepare Universal Diagnostics as a separate installable plugin

- [ ] Reconcile its manifest and package profile with the accepted production host contract.
- [ ] Replace test-only package/signature placeholders with a correctly signed development test package under the approved development trust process.
- [ ] Ensure the plugin requests only `diagnostics.report.present` and does not receive raw report contents or sensitive host data.
- [ ] Define test catalogue, report schema and status meanings (PASS / FAIL / BLOCKED / NOT RUN).
- [ ] Ensure reports identify exact host, API, plugin, package and test-suite versions and evidence references.
- **Exit:** Diagnostics is a real package the PMS can admit; its host-facing API contract is exact and its privacy boundary is enforced.

### Phase 5 — End-to-end integration and diagnostic validation

- [ ] Install Universal Diagnostics using the PMS UI and real installer.
- [ ] Verify PMS listing, metadata, enable/disable, permission prompt, grant/deny, persistence and removal.
- [ ] Invoke Diagnostics through the host broker/session, not directly from a JVM simulator.
- [ ] Run the available integration checks: installer admission, package integrity, lifecycle, host API dispatch, permission grant/denial, timeout/session closure, error sanitisation, report delivery and PMS persistence.
- [ ] Generate a diagnostic report with explicit PASS / FAIL / BLOCKED / NOT RUN states and exact evidence links.
- [ ] Fix failures and rerun the affected checks; retain prior reports/evidence for comparison.
- **Exit:** a reproducible real host-to-plugin diagnostics run completes and its report proves which integrated paths passed and which remain untested.

### Phase 6 — Update delivery and owner-device acceptance

- [ ] Run source/CI regression checks first, with emulator tests intentionally omitted.
- [ ] Confirm the exact PMS-enabled development commit and release metadata.
- [ ] Request/confirm the separate explicit approval required for a new APK build/signing operation before dispatching the personal-use APK workflow.
- [ ] Deliver the PMS-enabled APK through the existing SYNTAX update path; verify update continuity and that the installed build contains the PMS integration.
- [ ] Owner installs/tests on the Galaxy A14 (Android 15). Assistant does not operate the phone.
- [ ] Owner checks PMS UI, real Diagnostics installation, permissions, diagnostics run/report, restart persistence and updater behaviour.
- [ ] Record owner-reported checks separately from automated CI and host-runtime evidence.
- **Exit:** source/CI, real host/plugin integration and owner-run device acceptance are separately evidenced. No public release is implied.

## 4. What is realistically achievable today

**Today's priority (safe to start without another user decision):**
1. Phase 0 source/branch/evidence reconciliation.
2. File-level PMS and Diagnostics reuse map.
3. Contract 1.0.0 vs 1.1.0 migration review and a specific owner decision request.
4. Create the isolated integration branch and begin only contract-compatible, low-risk PMS integration work.
5. Add or repair tests that can run without an emulator and without building an APK.
6. Save exact commits, test runs, blockers and next actions.

**Potentially achievable today if the source review and contract gate are clean:**
- PMS UI/repository/permission foundations integrated into the development branch.
- Host-side tests and CI for the integrated management layer.
- Diagnostics manifest/schema adaptation and a concrete list of runtime interfaces still required.

**Not to promise as completed today:**
- Production-grade package trust, archive admission, atomic install/rollback and plugin runtime/broker unless implementation and security tests actually prove them.
- A genuine Universal Diagnostics install-and-execute run until the real host runtime exists.
- A new APK build/signing operation before explicit approval.
- Physical-device acceptance before the owner installs and tests the APK.

## 5. Acceptance checklist

- [ ] PMS is a host feature in the current SYNTAX development APK/source, not a separate demo.
- [ ] Installer processes real package bytes and rejects invalid/untrusted packages.
- [ ] Plugin trust, capability consent and runtime enforcement are distinct and enforced by the host.
- [ ] Universal Diagnostics remains a separate plugin package and is installed through PMS.
- [ ] Diagnostics executes through the real host API/broker/session.
- [ ] Diagnostics reports accurately distinguish automated, simulated, host-runtime and owner-device evidence.
- [ ] PMS and Diagnostics survive restart and handle failure/revocation safely.
- [ ] Existing browser and Installer & Updates layouts/functionality remain intact.
- [ ] No emulator test is introduced.
- [ ] APK build/signing, merge, public release, publication and deployment remain separate approval gates.

## 6. Governance and evidence rules

- Work on isolated branches; preserve PR #19, PR #20 and Device 2 source branches as recoverable evidence. Do not wholesale-merge divergent branches.
- Do not change the production host contract until the owner explicitly accepts the migration recommendation.
- Do not use placeholder signatures or test-only archives as production-installable packages.
- Never equate source compilation with executed tests, SDK simulations with host-runtime tests, or host-runtime tests with physical-device acceptance.
- No emulator tests.
- No new APK build/signing, merge, release, publication or deployment without the applicable explicit approval.
- Preserve the existing signing identity and key custody. Never generate, replace, expose or change keys as a shortcut.
- Preserve the approved UI layouts and existing browser/updater behaviour.
- Every claimed completion must have exact branch/commit, test run and read-back evidence. Record blockers honestly and continue independent safe work.

## 7. First action when work starts

Start with Phase 0. Reconcile live GitHub state and exact Device 1/Device 2 heads, then produce the file-level integration map. Do not begin a broad merge. The first implementation slice should be the smallest contract-compatible PMS host integration that can be tested without APK assembly; keep the real installer/runtime as a separately evidenced next slice.

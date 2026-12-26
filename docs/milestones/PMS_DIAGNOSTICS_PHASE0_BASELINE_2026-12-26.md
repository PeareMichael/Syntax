# SYNTAX PMS + Universal Diagnostics — Phase 0 baseline and reuse map

**Prepared:** 26 December 2026  
**Integration branch:** `integration/pms-diagnostics-e2e-2026-12-26`  
**Branch base:** `0d3045c28aa98aa54447e26b4c11f8924f8a515a` (live Device 1 PR #19 head)  
**Status:** Phase 0 complete; Phase 2 metadata/UI foundation integrated and CI-verified on this isolated branch. Real package admission/runtime and Diagnostics integration remain gated.

## Phase 0 — recover and freeze baseline

- [x] Re-read live PR #19, #20 and #21 metadata, branch refs and changed-file inventories.
- [x] Re-read Device 1 PMS and runtime source at exact branch heads.
- [x] Re-read Device 2 PMS handoff, immutable contract snapshot and Universal Diagnostics candidate.
- [x] Compare host contract, API, capability catalogue, fixtures and diagnostics request/report specification.
- [x] Produce file-level reuse/adapt/replace/defer map below.
- [x] Record browser/updater and approved-layout preservation constraints.
- [x] Create an isolated integration branch from the exact live PR #19 head; no existing PR/branch was merged, rewritten or modified.
- [x] Read back this Phase 0 record from the integration branch.

### Authoritative live refs

| Workstream | Branch / PR | Exact head |
|---|---|---|
| Device 1 active SYNTAX source | PR #19, `fix/installer-retained-state-lifecycle` | `0d3045c28aa98aa54447e26b4c11f8924f8a515a` |
| Device 1 contract reconciliation | PR #20, `device-1/plugin-contract-reconciliation-2026-12-26` | `7edd3331473f76f55c4aa02b848b81b4951a19e8` |
| Device 1 PMS metadata/UI source | `work/plugin-management-device-2` | `2c4652cd094d20b27883c9dc9d94df4a2ef6148b` |
| Device 1 runtime experiment | `work/syntax-android-plugin-runtime` | `0704369dd1e85d518f09ed9cbe881abf4316c30c` |
| Device 1 runtime/diagnostics experiment | `work/diagnostics-host-runtime-v0.1` | `4bd2414f9b4e90d4ccfb4d9887c8e91ce3c19edf` |
| Device 1 runtime isolation experiment | `work/syntax-android-plugin-runtime-isolation-v0.1` | `719b7a63dee753a28fc62eedc24fbc1372286c9a` |
| Device 2 PMS completion handoff | `work/device-2-plugin-management-completion` | `e05705a74a131ac104d789b2e01e584acc51664c` |
| Device 2 immutable contract snapshot | `contract/0.2.0-draft-snapshot` | `1f9d3233befd44851fcf4e8e934891b8f6a022ea` |
| Device 2 Diagnostics candidate / PR #1 | `device-2/diagnostics-test-prep` | `aa04e6d382295496e6a64bcbc3bda0a4f0c8d8e5` |
| Device 2 host integration prep | `device-2/v0.7-host-integration-prep` | `a9c9f91d245981280189fa9482af7a3625f5f422` |

PR #19, #20, #21 and Device 2 PR #1 are all open, draft and unmerged. The PR #19 description contains stale/conflicting checkpoint SHAs; GitHub's live pull-request head and branch ref agree on `0d3045c28aa98aa54447e26b4c11f8924f8a515a`, which is authoritative for this baseline.

## Existing work — file-level disposition

### Device 1 PMS branch `2c4652cd...`

| Path / component | Decision | Reason / required action |
|---|---|---|
| `PluginRecord.java`, `PluginRepository.java` | REUSE / REVIEW | Core metadata model and repository interface; check field compatibility and immutable validation before copying. |
| `LocalPluginRepository.java` | REUSE / REVIEW | App-private bounded persistence; preserve corruption fail-closed and atomic replacement semantics. |
| `PluginPermissionStore.java`, `LocalPluginPermissionStore.java`, `PluginPermissionManager.java` | REUSE / REVIEW | Default-deny, persisted explicit decisions and revocation; UI records are not runtime enforcement. |
| `PluginLifecycle.java` | REUSE WITH LABELS | Metadata lifecycle only; enable/disable does not execute or stop code. |
| `PluginPackageDescriptor.java`, `PluginPackageValidator.java` | ADAPT / LIMIT | Descriptor shape checks only; do not treat declared digest or metadata validation as byte-level integrity verification. |
| `PluginInstallAdapter.java`, `FakePluginInstallAdapter.java`, `PluginInstallCoordinator.java` | REPLACE PRODUCTION PATH | Fake adapter is test-only and must never be wired as a real installer. Retain interface/tests only if useful. |
| `PluginManagementActivity.java` | ADAPT / REUSE | Native metadata-management UI; preserve its explicit metadata-only wording and existing browser layout. |
| `MainActivity.java` | MANUAL ADAPT | PMS branch copy is based on divergent browser/updater source. Port only the menu/navigation entry onto this branch; do not replace the active MainActivity. |
| `AndroidManifest.xml` | MANUAL ADAPT | Add only the private PMS activity declaration after checking current manifest; preserve all existing components/providers/permissions. |
| PMS JVM and instrumentation test sources | ADAPT / RUN | Port relevant tests with source; run JVM tests. Instrumentation source compilation is not execution. |
| PMS branch workflow | DO NOT COPY WHOLE | Existing active source already has no-emulator unit workflow. Use its safe manual-dispatch test path; do not copy a divergent workflow wholesale. |

PMS closeout at this branch explicitly says the adapter is fake; no real package-byte acquisition, digest verification, extraction or Android plugin installer exists. Metadata enable/disable and capability decisions do not enforce execution permissions.

### Device 1 runtime experiments

| Path / component | Decision | Reason / required action |
|---|---|---|
| `plugin/runtime/AndroidXJavaScriptRuntimeFactory.java` | DEFER | Requires feature-gated JavaScriptSandbox support; device/isolation proof is absent. |
| `plugin/runtime/PluginHostBroker.java` | DEFER / REVIEW | Candidate broker, but production wiring, capability enforcement, timeout and revocation semantics are not accepted. |
| `plugin/runtime/PluginRuntimeManager.java`, `PluginRuntimeEngine.java` | DEFER | Runtime lifecycle is not wired into production manager/host and admission is incomplete. |
| `plugin/runtime/FilePluginPrivateStorage.java` | DEFER / REVIEW | Candidate private storage implementation; requires runtime integration and quota/symlink tests. |
| `plugin/runtime/StrictJsonParser.java` | REUSE AS TEST/REFERENCE | Defensive parser candidate; not proof of a complete package trust/admission pipeline. |
| `PluginPackageAdmissionVerifier.java` | REPLACE / IMPLEMENT | Experimental verifier is a stub/incomplete boundary; production verifier must fail closed and validate actual archive, inventory, trust and consent. |
| `docs/PLUGIN_ANDROID_RUNTIME.md` | REUSE AS DESIGN INPUT | Records explicit activation gates: real admission, host lifecycle wiring, device/runtime/resource proof remain absent. |

Do not enable plugin execution until real archive admission, publisher trust, consent, broker enforcement and rollback/disable semantics are implemented and independently tested.

### Device 2 plugin-side assets

| Path / component | Decision | Reason / required action |
|---|---|---|
| `plugins/universal-diagnostics/manifest.json`, `plugin/main.js` | ADAPT AFTER CONTRACT ACCEPTANCE | Plugin requests only `diagnostics.report.present` v1 and receives opaque report acknowledgement only; manifest currently requires Host API 1.1.0. |
| `tools/test/universal-diagnostics.test.js` | REUSE AS PLUGIN-SIDE TESTS | Nine tests are explicitly simulated/local; keep labels and do not report as host integration. |
| `tools/smoke-universal-diagnostics.mjs` | REUSE AS LOCAL PACKAGE SMOKE ONLY | Produces test-only placeholder-signed package and blocked compatibility report; never use as trusted install artifact. |
| `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md` | REUSE AS PRIVACY DESIGN INPUT | Host-generated report only; report contents never returned to plugin code; user-initiated foreground request and copy/export. |
| `docs/contracts/PUBLISHER_TRUST_AND_UPDATE_SECURITY.md` | REUSE AS SECURITY DESIGN INPUT | Private keys stay outside source/CI; explicit first trust; Ed25519/JCS, revocation, anti-rollback and fail-closed admission. No key enrolment is authorised. |
| SDK / package / schema / fixture tooling | KEEP IN DEVICE 2 | Device 2 owns SDK and authoring tools; do not copy a competing SDK or mutate immutable contract snapshot. |
| Device 2 PMS docs/handoff | REUSE AS OWNERSHIP MAP | Device 2 owns SDK/package tooling; Device 1 owns Android UI, consent, admission, trust, runtime and dispatch. |

## Contract gate — unresolved; production migration held

| Item | Device 1 production baseline | Device 2 immutable candidate |
|---|---|---|
| Contract | `syntax.plugin-host 0.1.0-draft` | `syntax.plugin-host 0.2.0-draft` |
| Host API | `1.0.0` | `1.1.0` |
| Capability catalogue | `1.0.0-draft` | `1.1.0-draft` |
| Fixture set | `0.1.0-draft` | `0.2.0-draft` |
| Diagnostics capability | Absent | `diagnostics.report.present` v1, default-deny |
| Diagnostics report schema/spec | Not in current 0.1.0 baseline | Host-generated privacy-filtered native report; opaque acknowledgement to plugin |

Device 2's pinned source commit is `293baa3555d3292b93427fbc203b01d3415c805f`; its immutable copied snapshot is `1f9d3233befd44851fcf4e8e934891b8f6a022ea`. PR #20's schema/fixture/JCS/ZIP reference validation does not approve a production migration. The owner-acceptance, threat/privacy review, data-migration and device-proof gates remain outstanding. **Do not change production host contract or claim Diagnostics compatibility until explicit owner acceptance.**

## Current CI evidence (exact SHA only)

- Device 1 active PR #19 head `0d3045c28aa98aa54447e26b4c11f8924f8a515a`: Android no-emulator unit workflow [52009986046](https://github.com/PeareMichael/Syntax/actions/runs/52009986046) SUCCESS; plugin contract validation [52009985962](https://github.com/PeareMichael/Syntax/actions/runs/52009985962) SUCCESS.
- PR #19 workflow runs JVM unit tests and compiles Android instrumentation sources; it does not assemble APKs or execute instrumentation tests.
- Device 1 PMS branch final historical run [51839744414](https://github.com/PeareMichael/Syntax/actions/runs/51839744414): 85 JVM tests passed (10 PMS + 75 browser/updater); instrumentation source compilation succeeded, not executed. This run is on PMS branch source `938c9790f37a93bfac7e9ffae0c79749e4a49cb5`, not the current PR #19 head.
- Device 2 Diagnostics candidate run [52001716871](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52001716871): 68 SDK/tooling tests passed; nine Diagnostics tests simulated/local. Test package placeholder signature, publisher trust NOT_EVALUATED, host test BLOCKED, `hostInstallable=false`.
- Device 2 SDK hardening runs are separate evidence and must not be combined with host tests.

## Regression and governance constraints

- Preserve the active browser source, updater lifecycle, current updater workflow and both approved layouts exactly.
- Keep Device 1 and Device 2 branches/repositories separate; consume only explicitly mapped files.
- No emulator testing.
- Do not use a fake adapter or simulated SDK transport as production host evidence.
- Do not generate, replace, enrol or expose signing keys or trust identities.
- No merge, APK build/assembly/signing, release, publication or deployment without the applicable explicit approval.
- Do not claim instrumentation execution, real host plugin installation, Diagnostics execution or physical-device acceptance without corresponding evidence.

## Phase 1 and next safe action

- [ ] Obtain explicit owner acceptance of the proposed production contract migration to 0.2.0-draft / Host API 1.1.0 after threat/privacy review; do not mutate the production contract before acceptance.
- [x] Selectively integrate PMS metadata, repository, permission-decision and lifecycle foundations on the isolated branch.
- [x] Register the private Plugin Management screen and add a Plugins entry without replacing MainActivity or removing Installer & Updates.
- [x] Port PMS JVM repository/permission/lifecycle/fake-adapter test coverage; keep fake adapter test-only and disconnected from production UI.
- [x] Run no-emulator JVM tests and Android instrumentation-source compilation on the integrated branch.
- [x] Read back the integration source and checklist from GitHub.

## Phase 2 — PMS metadata/UI foundation (partial completion)

**Latest source/test commit:** `f0b04a13d0f60ee91020a707d4b649c075df4075`  
**Draft review:** [PR #22](https://github.com/PeareMichael/Syntax/pull/22) — open, draft, unmerged.  
**Base:** live PR #19 head `0d3045c28aa98aa54447e26b4c11f8924f8a515a`.

- [x] Added `PluginRecord`, `PluginRepository` and bounded app-private `LocalPluginRepository`.
- [x] Added persisted explicit capability decisions, deny-by-default `PluginPermissionManager` and `PluginLifecycle`.
- [x] Added native `PluginManagementActivity`, private manifest registration and Plugins menu navigation.
- [x] Preserved current browser MainActivity implementation and its existing Installer & Updates menu item; only one Plugins action and dispatch were added.
- [x] Added PMS JVM tests and Android instrumentation source test.
- [x] Moved `PluginInstallAdapter`, `FakePluginInstallAdapter` and `PluginInstallCoordinator` into `app/src/test/java`; the simulated adapter/coordinator are no longer in app source and are not connected to the management UI or a production install route.
- [ ] Real package-byte admission, ZIP path/size/inventory validation, cryptographic publisher trust and atomic install/rollback.
- [ ] Host runtime/broker/session wiring and runtime permission enforcement.
- [ ] Actual plugin install, enable/disable execution semantics, update and uninstall.
- [ ] Rendered UI/device acceptance (owner-run only after a separately approved APK build).

### Exact validation evidence

- Initial integration validation: [run 52022043408](https://github.com/PeareMichael/Syntax/actions/runs/52022043408) SUCCESS on `28ef1c2...`.
- Final post-isolation validation: Android no-emulator workflow [52022286522](https://github.com/PeareMichael/Syntax/actions/runs/52022286522) — **SUCCESS** on exact latest source/test commit `f0b04a13d0f60ee91020a707d4b649c075df4075`.
- Executed JVM suite: **93 passed, 0 failures, 0 errors, 0 skipped**, including **10 PMS tests** and 83 existing browser/updater tests.
- Android instrumentation Java test sources compiled successfully; instrumentation tests were **not executed**.
- Credential-free contract validation [52022286495](https://github.com/PeareMichael/Syntax/actions/runs/52022286495) — **SUCCESS** on the same exact latest source/test commit.
- The test workflow uses Android SDK platform/build-tools only. It did not assemble an APK, run an emulator, or run any device task.
- Final JVM XML report artifact ID `17940208535`; SHA-256 `4ba07c51acb999068d5c03b9366acfeaa75fd946b551c189f6d0710258af0e62`. The artifact was downloaded and read back; the 10-test PMS suite had 0 failures/errors/skips.

### Phase 2 completion boundary

This is an integrated **metadata manager foundation**, not a complete installable plugin platform. The manager can list and manage persisted records and capability-decision metadata. It cannot yet acquire, verify, install or execute real package bytes. A metadata enable flag is not runtime activation; a persisted permission decision is not broker enforcement. The Diagnostics plugin remains separate and cannot yet be installed or invoked by this host.

## Phase 1 — production contract migration decision (analysis complete; owner gate pending)

The live contract comparison confirms:
- Device 1 production descriptor: `syntax.plugin-host 0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft`, fixture set `0.1.0-draft`.
- Device 2 immutable candidate: `syntax.plugin-host 0.2.0-draft`, Host API `1.1.0`, capability catalogue `1.1.0-draft`, fixture set `0.2.0-draft`.
- The candidate adds default-deny `diagnostics.report.present` v1 and a host-generated privacy-filtered report request/acknowledgement contract. The plugin receives only an opaque report ID and accepted status, never report contents.
- PR #20's contract schema, fixture, JCS and reference ZIP checks are useful independent contract evidence, but they do not migrate production Android code or constitute owner acceptance.
- **Recommendation for owner decision:** accept the 0.2.0-draft / API 1.1.0 contract as the target for a subsequent reviewed migration, subject to explicit threat/privacy and data-migration review. Keep 0.1.0 / API 1.0.0 as production authority until that decision is recorded. No production contract file has been changed on this integration branch.



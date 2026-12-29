# SYNTAX — PMS End-to-End Acceptance Record

**Status:** Milestone 1 active; source audit complete; production composition-root Android proof and exact-head API 35 execution pending.  
**Date:** 29 December 2026  
**Controlling records:** [Master Roadmap](MASTER_ROADMAP.md), [Remaining Roadmap](SYNTAX_REMAINING_ROADMAP.md), [Owner-Device Acceptance Runbook](PMS_OWNER_DEVICE_ACCEPTANCE_RUNBOOK.md), [Issue #37](https://github.com/PeareMichael/Syntax/issues/37)  
**Production source baseline:** PMS consolidation commit `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb`  
**Inspected main baseline:** `279f6ce45883c6ec125eceea4391ce4fac8377a9` (26 commits ahead of PMS merge; compare showed only seven documentation files changed, zero application source/test changes).  

This record separates source inspection, JVM tests, instrumentation-source compilation, executed Android instrumentation, release CI and owner-device acceptance. One evidence class must never be presented as another.

## 1. Production lifecycle trace

| Stage | Production path and control | Existing evidence | Current disposition |
|---|---|---|---|
| Package selection and staging | `PluginManagementActivity.reviewSelectedPackageFile` copies to a bounded temporary file, hashes it, then `PluginPackageStagingStore.stage` writes digest-bound staged bytes and journal. | `PluginPackageCandidateReaderTest`, `PluginPackageStagingStoreTest`, `PluginZipInventoryPreflightTest`. | Source and component tests present; full Android import journey not yet device-executed. |
| Strict package preflight | `PluginPackagePreflightService`, `PluginStrictZipArchiveInspector`, `PluginPackageManifestValidator`, `PluginPublisherStatementValidator`, signature verifier and candidate reader bind exact archive, manifest, inventory, entrypoint and publisher statement. | `PluginPackageCandidateReaderTest`, `PluginZipInventoryPreflightTest`, `LocalInstalledPluginPackageVerifierTest`; PR #47 package-builder CI also exercises the production strict ZIP parser with ephemeral test keys, but is a separate Diagnostics branch. | Source/component evidence; no production signing material used in this milestone. |
| Publisher trust | `LocalPluginPublisherTrustStore` stores only explicitly enrolled Ed25519 keys; the UI requires an independent out-of-band fingerprint check and a separate confirmation. | `LocalPluginPublisherTrustStoreTest`, `PluginPublisherKeyFingerprintTest`, `LocalInstalledPluginPackageVerifierTest`. | **Main has a confirmed Android API 35 defect:** the default Ed25519 `KeyFactory` resolves to Android Keystore and rejects encoded publisher public keys. The BC/SunEC software-provider fix is in draft PR #48 and awaits exact-head CI and owner-approved merge. Real publisher identity enrollment remains owner-only. |
| Package consent and host admission | `PluginInstallConsentConfirmation`, `LocalPluginInstallConsentStore`, `PluginInstallReviewCoordinator`, `PluginHostAdmissionReviewService`; exact digest-bound consent is followed by a read-only re-review and a separate host install confirmation. | `LocalPluginInstallConsentStoreTest`, `PluginInstallReviewCoordinatorTest`, `PluginInstallTransactionJournalTest`, `PluginHostAdmissionReviewServiceTest`. | Source/component evidence present; real-world publisher consent is not claimed. |
| Disabled installation | `PluginPackageInstallCoordinator.installDisabled` verifies fresh admission, stores exact package bytes privately and persists `INSTALLED_DISABLED`; it does not execute code or grant capabilities. | `PluginPackageInstallStoreTest`, review/admission tests and installed-package verifier tests. | Component tests present; full Android import UI journey remains open. |
| Enablement and grants | `PluginRuntimeLifecycleController` persists metadata state; `LocalPluginPermissionStore` records explicit per-capability decisions; absent/denied decisions fail closed. | `PluginRuntimeLifecycleControllerTest`, `PluginCapabilityEnforcerTest`, permission-store and repository tests. | Component tests present. |
| Explicit Run and installed-package admission | `PluginManagementActivity.startPluginOnce` creates a fresh approval only after the positive Run confirmation; it reloads a verified entrypoint. `PluginRuntimeCompositionRoot.start` binds plugin/version, consumes one-shot approval, opens an authenticated session and starts the AndroidX runtime. | `OneShotPluginRunApprovalTest`, `LocalInstalledPluginPackageVerifierTest`, `PluginCapabilityEnforcerTest`, `PluginRuntimeStartGateTest`, `PluginRuntimeStartupCancellationTest`. | Production source wiring verified. **Main had no Android test of the complete composition-root path; PR #48 adds this missing test-only proof and is pending exact-head CI.** |
| Runtime and host operations | `AndroidXPluginRuntime` enforces sandbox feature/resource gates; `PluginHostOperationBroker` authenticates protocol requests and rechecks capabilities; `PluginHostOperationRegistry` routes only host-owned handlers. | `PluginHostOperationBrokerTest`, protocol/runtime policy tests, `PluginJavaScriptSandboxCapabilityTest`, `PluginHostHealthSummaryProviderTest`, `PluginPrivateStorageTest`. | Component/feature tests present. Actual root-to-runtime-to-broker execution awaits PR #48 Android CI. |
| Stop, revoke and disable | Lifecycle controller persists denial/state transition, fences starts, closes the broker session and terminates runtime. PMS Activity closes its runtime host when it leaves. | `PluginRuntimeLifecycleControllerTest`, `PluginRuntimeStartGateTest`, `PluginRuntimeStartupCancellationTest`, callback/resource tests. | Component tests and source wiring present; physical-device lifecycle acceptance remains open. |
| Update | `PluginPackageUpdateCoordinator.updateDisabled` requires a separate host confirmation, a disabled current record, a strictly newer version, verified current and candidate packages, current trust and exact consent. It retains the previous immutable package, clears old grants and journals every mutation. | `PluginPackageUpdateCoordinatorTest`, `PluginPackageUpdateJournalTest`, review, staging and installed-package tests. | Extensive component tests present; no full Android update journey or owner-device rollback acceptance claimed. |
| Interrupted update recovery and explicit rollback | Startup recovery rolls back incomplete journal phases; completed updates are not silently rolled back. Explicit rollback rechecks prior bytes, signature and current trust and does not restore old grants. | Update coordinator/journal tests cover interrupted phases, crash windows, rollback and completed-update retention. | Component evidence present; physical process-death/device acceptance remains open. |
| Uninstall | `PluginPackageUninstallCoordinator` stops first, verifies current and retained package files before deletion, then clears consent/grants/metadata; unsafe evidence blocks cleanup. | `PluginPackageInstallStoreTest`, `PluginRuntimeLifecycleControllerTest`, update/recovery tests. | Component evidence present; physical-device uninstall acceptance remains open. |
| Startup review/install/update recovery | `PluginManagementActivity.startStartupRecovery` reconciles rollback cleanup, active review states, completed disabled installs and interrupted updates without admitting or executing a package. | `PluginInstallReviewCoordinatorTest`, `PluginPackageInstallStoreTest`, `PluginPackageUpdateCoordinatorTest`, `PluginPackageUpdateJournalTest`. | Source and component evidence present; device/process-death acceptance remains open. |

**Existing PMS JVM test inventory:** 25 PMS-specific JVM test classes contain 307 public `@Test` methods on main. This is a source inventory count, not a separately reported CI execution count.

## 2. CI evidence and exact limits

### Main source release validation

- Workflow: [#52434686602](https://github.com/PeareMichael/Syntax/actions/runs/52434686602)
- Exact source: `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb`.
- Validate job completed successfully:
  - `./gradlew --no-daemon clean testDebugUnitTest` — `BUILD SUCCESSFUL`.
  - `./gradlew --no-daemon --stacktrace compileDebugAndroidTestJavaWithJavac` — `BUILD SUCCESSFUL`.
- Release job completed successfully and verified the existing signing identity, signed APK, signed update manifest and GitHub Release publication.
- No workflow artifacts were uploaded by this run.
- **Limit:** Android instrumentation sources were compiled, not executed, by this workflow.

The inspected main baseline after that source commit differs only in documentation. Thus the passing JVM result is valid for the same application source currently on main; it is not an exact-head Android instrumentation run.

### PR #47 — Universal Diagnostics (separate later milestone)

- PR #47 remains draft/open/unmerged and belongs to Milestone 2.
- Its AndroidX runtime integration test uses in-memory test fixtures and bypasses production composition-root admission, real publisher trust enrollment and the one-shot Run authorizer.
- Exact-head Android run [#52442103015](https://github.com/PeareMichael/Syntax/actions/runs/52442103015) failed during emulator setup with `adb: device unauthorized`, before Gradle or instrumentation. This is infrastructure failure, not a source-test failure.
- Do not use PR #47's test as proof of the main production composition root.

### PR #48 — production composition-root test

- Draft PR: [#48](https://github.com/PeareMichael/Syntax/pull/48)
- Branch: `milestone-1/pms-production-composition-root-test`
- Current PR head: `c31bc860c628622f7fc4134e91b368a5fd5edf4b` (previous tested heads: `37297725b0cf4d3856a65fd35aebe8f42dd3313e`, `8186ad67704bdb3a5def16e7cfd3d261c2e1afdc`).
- Test file: `app/src/androidTest/java/com/pearemichael/syntax/plugin/PluginRuntimeCompositionRootTest.java`
- Production fix: add `PluginEd25519Crypto` to resolve Ed25519 decoding and verification only through the known software providers `BC` (Android) and `SunEC` (JVM), excluding Android Keystore. Update `LocalPluginPublisherTrustStore` and `PluginPublisherSignatureVerifier` to use it. No dependency is added.
- Instrumentation test: creates an ephemeral Ed25519 package using a uniquely named Android Keystore key initialized with `KeyGenParameterSpec`, signs the package, enrols only its test public key in an isolated temporary trust store, records exact package consent and capability grants, obtains an entrypoint from the real installed-package verifier, verifies no-approval denial, starts the actual production composition root after a one-shot approval, exercises health-summary and host-panel operations through the production broker, stops the runtime, verifies approval cannot be reused, and deletes the test key alias.
- No production signing key, publisher identity, application source, dependency or release workflow is changed.
- API 35 Android workflow [#52580810705](https://github.com/PeareMichael/Syntax/actions/runs/52580810705) on the first test head completed after a retry. Attempt 1 failed at emulator setup with repeated `adb: device unauthorized`; Gradle and tests were skipped (infrastructure failure). Attempt 2 booted API 35 and ran Gradle. Its artifact contains **404 JVM tests, all passing with zero failures/errors/skips**, and **49 Android instrumentation tests: 48 passed and one failed**. That first failure was the uninitialised Android Keystore test key generator, before production code execution. The debug APK and reports were uploaded as CI artifact `18171425223`; it was not installed on a phone.
- The corrected Android Keystore fixture ran on API 35 in [#52582661502](https://github.com/PeareMichael/Syntax/actions/runs/52582661502). It again had **404 JVM tests passing**, while the 49-test instrumentation suite had 48 passing and one failure at `LocalPluginPublisherTrustStore.recordExplicitEnrollment`: Android's default Ed25519 `KeyFactory` resolved to Android Keystore and rejected the portable X.509 public key. This is the confirmed production compatibility defect. The instrumentation-result verifier and APK verification steps were skipped because Gradle returned failure. Artifact `18171716725` contains the log and test reports.
- PR #48 now includes the production fix in `PluginEd25519Crypto` and uses an explicit Android Keystore signer for the ephemeral test key. Current PR head is `c31bc860c628622f7fc4134e91b368a5fd5edf4b`. Exact-head Android workflow [#52584045108](https://github.com/PeareMichael/Syntax/actions/runs/52584045108) attempt 1 failed at emulator setup with repeated `adb: device unauthorized` and `Android emulator did not become available to adb within 120 seconds`; no Gradle tests ran. This is infrastructure failure, not a source failure. The failed Android job was retried and attempt 2 is queued. A separate no-emulator JVM/compile run [#52584828579](https://github.com/PeareMichael/Syntax/actions/runs/52584828579) completed successfully on branch head `48d4553d197e685ab190b92f687d8a0416d15c6b`, containing the same production-fix and instrumentation-test source as PR #48. Its uploaded XML reports confirm **404 JVM tests, zero failures, zero errors and zero skips**; `compileDebugAndroidTestJavaWithJavac` also completed successfully. It does not execute instrumentation. The exact-head API 35 job retry is now attempting emulator boot again; inspect its final run and reports before declaring the Android integration proof complete. Do not claim the production fix has passed until exact-head Android runtime tests and reports are inspected.
- A separate no-emulator workflow [#52581815319](https://github.com/PeareMichael/Syntax/actions/runs/52581815319) passed on branch `milestone-1/pms-jvm-androidtest-compile` head `af9c9c028d71a45bd8dc6dc282e4cc1a05dbf8dc`: `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac` both reported `BUILD SUCCESSFUL`. This confirms JVM suite success and Android test-source compilation, but does not execute instrumentation.

## 3. Current evidence gaps

1. Exact-head API 35 Android instrumentation on the current main application source has not yet completed. PR #48 is intended to close the composition-root integration gap and execute the complete instrumentation suite on a branch based on current main.
2. The AndroidX provider/runtime may be unavailable on some devices. The test is explicitly conditional on provider availability; any skip must be reported as a skip, not a pass.
3. The integration fixture verifies the production runtime admission and broker path from an already-installed, enabled record. It does not replace the separately tested installation transaction path, nor does it claim that the real publisher or a real Universal Diagnostics package was installed.
4. No owner-device acceptance, production publisher trust enrollment, real plugin signing, real package installation, release approval or physical update/rollback has occurred in this milestone.
5. Browser APK update acceptance remains separately tracked by Issue #35; do not fold it into PMS acceptance.

## 4. Owner-only gates

- Real publisher identity verification and trust-key enrollment.
- Any production package signing or release-signing action.
- Merge of draft PR #48 or PR #47.
- Production release, publication, deployment or installation.
- Physical owner-device acceptance, including actual package import, capability grants, plugin Run, stop/revoke, update, rollback and uninstall.
- Final owner acceptance of the PMS milestone.

No such action is authorised or claimed by this record.

## 5. Milestone 1 exit checklist

- [x] Re-fetch main, controlling roadmap and Issue #37.
- [x] Compare current main application source with PMS merge source.
- [x] Trace the production Activity wiring and component boundaries.
- [x] Inventory existing PMS JVM and Android instrumentation tests.
- [x] Inspect exact source release validation and distinguish test execution from test compilation.
- [x] Identify the missing production composition-root integration proof.
- [x] Add a test-only production composition-root integration test in draft PR #48.
- [ ] Exact-head PR #48 API 35 workflow completes successfully and reports are inspected.
- [ ] Read back PR #48 file and all CI evidence; fix any verified test defects without weakening production security.
- [ ] Finish and read back this acceptance record with exact final evidence.
- [ ] Prepare the owner-device acceptance runbook.
- [ ] Final owner review and acceptance; separate from engineering/CI closeout.

**Current disposition:** PMS source has broad component-level coverage and a successful JVM release-validation run. Production composition-root Android execution and exact-head API 35 evidence are pending PR #48. The milestone is not yet accepted.

# SYNTAX — PMS End-to-End Acceptance Record

**Status:** Milestone 1 active; exact-head source validation and API 35 CI pass; production runtime/broker execution is blocked by the pinned WebView provider's missing message-port feature; owner-device acceptance remains pending.  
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
| Publisher trust | `LocalPluginPublisherTrustStore` stores only explicitly enrolled Ed25519 keys; the UI requires an independent out-of-band fingerprint check and a separate confirmation. | `LocalPluginPublisherTrustStoreTest`, `PluginPublisherKeyFingerprintTest`, `LocalInstalledPluginPackageVerifierTest`, PR #48 API 35 composition-root instrumentation. | PR #48 adds a dedicated bundled Bouncy Castle software provider for portable Ed25519 public-key decoding and signature verification. Exact-head JVM/Android CI passes; the production fix remains unmerged. Real publisher identity enrollment remains owner-only. |
| Package consent and host admission | `PluginInstallConsentConfirmation`, `LocalPluginInstallConsentStore`, `PluginInstallReviewCoordinator`, `PluginHostAdmissionReviewService`; exact digest-bound consent is followed by a read-only re-review and a separate host install confirmation. | `LocalPluginInstallConsentStoreTest`, `PluginInstallReviewCoordinatorTest`, `PluginInstallTransactionJournalTest`, `PluginHostAdmissionReviewServiceTest`. | Source/component evidence present; real-world publisher consent is not claimed. |
| Disabled installation | `PluginPackageInstallCoordinator.installDisabled` verifies fresh admission, stores exact package bytes privately and persists `INSTALLED_DISABLED`; it does not execute code or grant capabilities. | `PluginPackageInstallStoreTest`, review/admission tests and installed-package verifier tests. | Component tests present; full Android import UI journey remains open. |
| Enablement and grants | `PluginRuntimeLifecycleController` persists metadata state; `LocalPluginPermissionStore` records explicit per-capability decisions; absent/denied decisions fail closed. | `PluginRuntimeLifecycleControllerTest`, `PluginCapabilityEnforcerTest`, permission-store and repository tests. | Component tests present. |
| Explicit Run and installed-package admission | `PluginManagementActivity.startPluginOnce` creates a fresh approval only after the positive Run confirmation; it reloads a verified entrypoint. `PluginRuntimeCompositionRoot.start` binds plugin/version, consumes one-shot approval, opens an authenticated session and starts the AndroidX runtime. | `OneShotPluginRunApprovalTest`, `LocalInstalledPluginPackageVerifierTest`, `PluginCapabilityEnforcerTest`, `PluginRuntimeStartGateTest`, `PluginRuntimeStartupCancellationTest`. | Production source wiring verified. **Main had no Android test of the complete composition-root path; PR #48 adds this missing test-only proof and is pending exact-head CI.** |
| Runtime and host operations | `AndroidXPluginRuntime` enforces sandbox feature/resource gates; `PluginHostOperationBroker` authenticates protocol requests and rechecks capabilities; `PluginHostOperationRegistry` routes only host-owned handlers. | `PluginHostOperationBrokerTest`, protocol/runtime policy tests, `PluginJavaScriptSandboxCapabilityTest`, `PluginHostHealthSummaryProviderTest`, `PluginPrivateStorageTest`, PR #48 API 35 composition-root test. | Exact-head API 35 CI confirms the production composition root fails closed when the pinned WebView lacks mandatory message ports. Actual successful root-to-runtime-to-broker execution still requires a provider with all mandatory features. |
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

### PR #48 — Android Ed25519 compatibility fix and production composition-root test

- Draft PR: [#48](https://github.com/PeareMichael/Syntax/pull/48)
- Branch: `milestone-1/pms-production-composition-root-test`
- Current PR head: `53097a482483e0fb4841c6a5fbc007d2f84f84ca` (dependency-backed predecessor: `cd5a0d54785729b30f64cf906aaae6f2a9f24ec4`).
- Production changes:
  - Add `org.bouncycastle:bcprov-lts8on:2.73.14` as the software crypto dependency.
  - Add `PluginEd25519Crypto`, using a dedicated `BouncyCastleProvider` instance for X.509 Ed25519 public-key decoding and signature verification. It does not mutate Android's global provider order.
  - Update `LocalPluginPublisherTrustStore` and `PluginPublisherSignatureVerifier` to use the dedicated software provider.
- Instrumentation test: creates an ephemeral Ed25519 key pair through the dedicated bundled Bouncy Castle software provider (and asserts the generated key algorithm is Ed25519/EdDSA, not EC), signs an ephemeral package, enrols only its test public key in an isolated temporary trust store, records exact package consent and capability grants, obtains the entrypoint from the real installed-package verifier, checks denial without fresh one-shot Run approval, and requests production startup after approval. When all mandatory WebView features are present, it exercises health-summary and host-panel operations through the production broker, stops the runtime and verifies approval cannot be reused. When features are missing, it asserts fail-closed rejection and no active runtime. The current API 35 CI provider takes the fail-closed branch; it does not claim successful broker execution. The fixture uses no Android Keystore alias, production signing material or persistent trust record.
- No production signing key, real publisher identity, persistent trust record or owner-device data is used. No global Android security-provider changes are made.
- API 35 run [#52580810705](https://github.com/PeareMichael/Syntax/actions/runs/52580810705): attempt 1 failed at emulator setup (`adb: device unauthorized`). Attempt 2 booted and ran **404 JVM tests (all pass)** and **49 Android instrumentation tests (48 pass, one fixture failure)**. The first failure was an uninitialised Android Keystore test key generator; artifact `18171425223` contains reports.
- API 35 run [#52582661502](https://github.com/PeareMichael/Syntax/actions/runs/52582661502): **404 JVM tests passed** and **48/49 Android tests passed**. The composition-root test exposed the production defect: Android's default Ed25519 `KeyFactory` resolved to Android Keystore and rejected portable X.509 publisher keys. Artifact `18171716725` contains the failure report.
- API 35 run [#52584045108](https://github.com/PeareMichael/Syntax/actions/runs/52584045108) on the provider-selection-only fix: attempt 1 failed at emulator setup. Attempt 2 booted and again passed all **404 JVM tests** and **48/49 Android tests**, but the root test showed that the emulator's reduced built-in BC provider also lacks Ed25519 `KeyFactory` support. Artifact `18170768438` contains reports. This justified bundling a dedicated BC LTS software provider.
- No-emulator run [#52584828579](https://github.com/PeareMichael/Syntax/actions/runs/52584828579) passed **404 JVM tests with zero failures/errors/skips** and compiled Android instrumentation sources on the provider-selection-only source. It did not execute instrumentation or include the new BC dependency.
- The dependency-backed no-emulator run [#52587696460](https://github.com/PeareMichael/Syntax/actions/runs/52587696460) completed successfully on the same app/test source: **404 JVM tests, zero failures, zero errors and zero skips**, and `compileDebugAndroidTestJavaWithJavac` completed successfully (artifact `18172976746`). It does not execute instrumentation.
- API 35 run [#52587172118](https://github.com/PeareMichael/Syntax/actions/runs/52587172118) failed before Gradle because ADB reported `device unauthorized` and `ADB_VENDOR_KEYS is not set`. The PR now initializes a fresh host key, explicitly exports `ADB_VENDOR_KEYS`, restarts the ADB server, and waits for the emulator's authorized `device` state. The secret-free validator was updated to enforce this stronger startup check.
- Run [#52587987045](https://github.com/PeareMichael/Syntax/actions/runs/52587987045) on the ADB-fix predecessor successfully booted API 35 and passed WebView, wrapper checksum and signer checks; its Gradle step was cancelled when the next PR commit superseded it, so it provides emulator-startup evidence only.
- Exact-head release/CI validation [#52588283339](https://github.com/PeareMichael/Syntax/actions/runs/52588283339) passed the custom Android CI validator, YAML parsing, actionlint, embedded Bash syntax, ShellCheck and validator compilation.
- Current exact-head API 35 run [#52594826505](https://github.com/PeareMichael/Syntax/actions/runs/52594826505) completed successfully on `aed803a4eb35d22cef2f60d5dbaba147e3038fb6`: 404 JVM tests and 49 Android instrumentation tests passed with zero failures, errors or skips; the instrumentation validator and APK metadata/debug-signature verification passed. Artifact [18175562754](https://github.com/PeareMichael/Syntax/actions/runs/52594826505/artifacts/18175562754) was inspected. Exact-head source validation [#52594826386](https://github.com/PeareMichael/Syntax/actions/runs/52594826386) also passed. The API 35 composition-root test confirms fail-closed rejection because WebView 124.0.6367.219 lacks `JS_FEATURE_MESSAGE_PORTS`; the successful CI result does not mean the plugin runtime/broker was started. Main remains affected until the owner-approved PR merge.

## 3. Current evidence gaps

1. Exact-head API 35 JVM and Android instrumentation completed successfully on PR #48 with zero failures/errors/skips; the source-validation and APK metadata/signature checks also passed.
2. The pinned API 35 WebView provider 124.0.6367.219 lacks `JS_FEATURE_MESSAGE_PORTS`. The composition-root test proves startup is rejected and no runtime remains active; this is fail-closed evidence, not a skip or a successful plugin execution. API 36 provider 133.0.6943.137 was also observed missing the same feature.
3. The fixture exercises real package verification, ephemeral Ed25519 trust, exact consent, grants and one-shot approval. The successful broker/entrypoint path is conditional on all mandatory WebView features and was not executed by the current API 35 CI provider. It does not replace the separately tested installation transaction path or claim that a real publisher or Universal Diagnostics package was installed.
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
- [x] Exact-head PR #48 API 35 workflow completed successfully; 404 JVM and 49 Android tests reported zero failures/errors/skips.
- [x] Inspect the exact-head source-validation run, instrumentation reports, API 35 WebView diagnostics and APK metadata/debug signature.
- [x] Read back PR #48 source changes and exact CI evidence; fix verified defects without weakening production security.
- [x] Update and read back this acceptance record, MASTER_ROADMAP.md and Issue #37.
- [x] Prepare and update the owner-device acceptance runbook with the mandatory WebView feature precondition.
- [ ] Execute the actual production entrypoint/runtime/host-broker path on a trusted provider supporting every mandatory feature.
- [ ] Owner-device lifecycle acceptance, final owner review and milestone acceptance; separate from engineering/CI closeout.

**Current disposition:** PMS source and exact-head CI evidence are complete for the tested API 35 compatibility path: 404/404 JVM tests, 49/49 Android instrumentation tests, zero failures/errors/skips, and APK metadata/debug-signature verification passed. The composition-root test confirms fail-closed behaviour because the pinned WebView provider lacks message ports. Actual successful plugin runtime/broker execution and owner-device acceptance remain open; Milestone 1 is not yet accepted.


## PMS Milestone 1 — exact-head API 35 result and fixture correction (29 December 2026)

- PR #48 exact-head Android workflow [#52588283295](https://github.com/PeareMichael/Syntax/actions/runs/52588283295) completed its Gradle step with failure. The job log and uploaded artifact [18173223929](https://github.com/PeareMichael/Syntax/actions/runs/52588283295/artifacts/18173223929) were inspected.
- Artifact SHA-256: `48bc35410ba78b06e303bad081a58c0ddbf4c06090169d214f85e714b100d3c5`.
- JVM report aggregation: **404 tests, 0 failures, 0 errors, 0 skipped**.
- API 35 Android instrumentation report: **49 tests, 1 failure, 0 errors, 0 skipped**. The 48 other instrumentation tests passed. The failing test was `PluginRuntimeCompositionRootTest.verifiedInstalledPackageRequiresFreshRunAndUsesProductionBroker`; its fixture passed a cache path whose absolute and canonical forms differed to `LocalPluginInstallConsentStore`, which correctly rejected the non-canonical consent directory. This was a test-fixture path defect, not evidence of a production consent-store defect or a passing composition-root test.
- The debug APK was present in the artifact, but the workflow's post-Gradle APK verification step was skipped after Gradle failed. Do not treat artifact presence as a verified APK-signature result.
- Minimal test-only correction committed as `b0480da470d9449063a2646d008def5714eafc06`: the fixture now derives its temporary root from `context.getCacheDir().getCanonicalFile()`. The production consent-store canonical-path validation was not weakened or changed.
- The changed test file was read back from the PR branch; its blob SHA is `d6f7221b62a5dc3b85ab433913f69b82dcc1bfdb`. PR #48 remains draft/open/unmerged and its current head is `b0480da470d9449063a2646d008def5714eafc06`.
- Exact-head source-validation run [#52588283339](https://github.com/PeareMichael/Syntax/actions/runs/52588283339) passed on the predecessor `5e988a91b0adf67f8fc396b14962d3cde5c2f5f9`; it is not evidence for the new fixture correction. No subsequent Android or source-validation run was returned for `b0480da470d9449063a2646d008def5714eafc06` at this read-back. Re-run validation on the corrected head before claiming closure.
- Owner-only boundaries remain unchanged: no merge, production signing, real publisher enrollment, release, publication, deployment, installation, owner-device acceptance or final milestone acceptance is authorised or claimed.


## PMS Milestone 1 — corrected-head CI rerun checkpoint (29 December 2026)

- The canonical-path fixture correction is committed and read-back verified at PR #48 head `b0480da470d9449063a2646d008def5714eafc06`.
- Exact corrected-head source validation [#52589240682](https://github.com/PeareMichael/Syntax/actions/runs/52589240682) completed **SUCCESS**. Its log confirms the release-pipeline validator, Android CI validator, workflow YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and validator compilation all passed.
- Exact corrected-head API 35 Android run [#52589240683](https://github.com/PeareMichael/Syntax/actions/runs/52589240683) is running. At this checkpoint SDK/API 35 components are installed successfully; the clean API 35 emulator boot step is active. JVM and instrumentation results are not yet available.
- The Android run is tied to the corrected PR #48 head. Keep PR #48 draft/open/unmerged. Do not infer success from the source-validation workflow or from the prior run's artifact.
- Owner-only boundaries remain unchanged.


## PMS Milestone 1 — current PR #48 head rerun (29 December 2026)

- Current PR #48 branch head: `fe99d9b06bc2ccd22f0fbfb9a79058546661096f`. It contains the same one-line canonical-cache-root correction as predecessor commit `b0480da470d9449063a2646d008def5714eafc06`; comparison confirms only the Android instrumentation test file differs between those two commits.
- Exact-head source-validation run [#52589426115](https://github.com/PeareMichael/Syntax/actions/runs/52589426115) completed successfully on `fe99d9b06bc2ccd22f0fbfb9a79058546661096f`.
- Exact-head API 35 Android run [#52589426212](https://github.com/PeareMichael/Syntax/actions/runs/52589426212) is in progress on that same head. The job has started and is installing pinned Android SDK/API 35 emulator components; no JVM or instrumentation result is available yet.
- The preceding API 35 run [#52589240683] on `b0480da...` was cancelled during emulator boot when the branch advanced to the current head; it executed no Gradle tests and is not counted as a result.
- PR #48 remains draft/open/unmerged. Do not merge, sign, publish, deploy, install, enroll a real publisher or claim owner acceptance.


## PMS Milestone 1 — runtime feature-gate finding and next exact-head test (29 December 2026)

- API 35 run [#52589426212](https://github.com/PeareMichael/Syntax/actions/runs/52589426212) completed on `fe99d9b06bc2ccd22f0fbfb9a79058546661096f`. Its artifact [18172518941](https://github.com/PeareMichael/Syntax/actions/runs/52589426212/artifacts/18172518941) reports 404/404 JVM tests passed and 48/49 Android instrumentation tests passed, zero skipped. The failing composition-root test reached the production runtime start and was correctly rejected by `AndroidXPluginRuntime` because the API 35 emulator's WebView JavaScriptSandbox lacked one or more mandatory features (heap limit, isolate termination, message ports or promise return). This is a provider-capability limitation, not evidence of a crypto or consent-store regression. The existing feature-gate instrumentation test passed and confirms fail-closed admission.
- The emulator diagnostics in the test artifact show WebView provider `com.google.android.webview`, version `124.0.6367.219`. The full production broker/entrypoint execution path therefore remains unproven on this emulator.
- Test-only correction committed as `de455dde8902b5a08fdb960bc152adc8ef9b1743`: the composition-root test now probes the same four mandatory sandbox features and asserts that the production composition root rejects startup when they are unavailable; when all are available, it continues to exercise the real broker path. It does not weaken production admission or change the runtime feature requirements. The test name was updated to describe the feature-gate behaviour.
- The changed test file was read back from the current PR branch at blob SHA `9229747ad54e8de1a2a5bee6fb933893b8b8053a`. Current PR #48 head is `de455dde8902b5a08fdb960bc152adc8ef9b1743`.
- Exact-head source validation [#52590424438](https://github.com/PeareMichael/Syntax/actions/runs/52590424438) and API 35 Android run [#52590424411](https://github.com/PeareMichael/Syntax/actions/runs/52590424411) are in progress on the corrected head. The Android run has started; its final test and APK results are pending.
- The previous run's APK artifact was uploaded but APK metadata/signature verification was skipped after the instrumentation failure. No APK signature pass is claimed.
- PR #48 remains draft/open/unmerged. All owner-only gates remain unchanged.


## PMS Milestone 1 — runtime feature identifier correction (29 December 2026)

- A further source audit found a production feature-gate mapping defect: `AndroidXPluginRuntime` passed AndroidX JavaScriptSandbox feature-name strings directly into `PluginRuntimeFeatureGate`, whose contract uses SYNTAX-owned identifiers. The two identifier sets are not interchangeable. This made the host gate reject the reported feature set instead of mapping each supported AndroidX feature to its corresponding SYNTAX gate identifier.
- Production correction is commit `034ca0a271f310160db2bcbf7d9eebfc70fb925d`: map each AndroidX feature constant to `PluginRuntimeFeatureGate.HEAP`, `TERMINATION`, `MESSAGE_PORTS` or `PROMISE_RETURN`; preserve fail-closed rejection and report exact missing internal feature identifiers. No required feature was removed or weakened.
- The composition-root fixture and `PluginJavaScriptSandboxCapabilityTest` were both updated to use the same explicit mapping, in commits `261350927f0ff7e50009c699ed81d6ac69ccb6d3` and `2ddf1e739f387d7028b64bb5a272559c8acda782`. Read-back verified the current test blob SHAs `88bf0e8ab7d7a2b93d25f8144a14f5d45deff9ad` and `709011328372b56a547ccc3c4bf7bb60cf28e666` respectively before the latest branch-head check.
- The earlier description that the API 35 emulator definitely lacked mandatory features is superseded: the prior test used a mismatched feature-gate mapping, so it did not establish the actual provider feature set. The current exact-head test now distinguishes available features from missing ones and verifies either the full production broker path (if all features are present) or fail-closed rejection (if any are absent).
- Current PR #48 head: `2ddf1e739f387d7028b64bb5a272559c8acda782`. Exact-head source validation [#52591045561](https://github.com/PeareMichael/Syntax/actions/runs/52591045561) and API 35 Android run [#52591045772](https://github.com/PeareMichael/Syntax/actions/runs/52591045772) are in progress. The predecessor API 35 run [#52590936260] was cancelled when the branch advanced; no results from that run are counted.
- PR #48 remains draft/open/unmerged. No merge, production signing, real publisher enrollment, release, publication, deployment, installation or owner-device acceptance is authorised or claimed.


## PMS Milestone 1 — exact-head API 35 CI closeout and remaining provider gate (29 December 2026)

- Current PR #48 head: `aed803a4eb35d22cef2f60d5dbaba147e3038fb6`; PR #48 remains draft/open/unmerged.
- Exact-head source validation [#52594826386](https://github.com/PeareMichael/Syntax/actions/runs/52594826386) completed successfully. It validates the Android CI workflow, pinned actions, Bash/ShellCheck and custom validator.
- Exact-head API 35 Android workflow [#52594826505](https://github.com/PeareMichael/Syntax/actions/runs/52594826505) completed successfully. Read-back confirms **404 JVM tests (0 failures, 0 errors, 0 skipped)** and **49 Android instrumentation tests (0 failures, 0 errors, 0 skipped)**. The instrumentation verifier passed.
- The workflow's APK metadata/package identity and debug-signature verification step passed. Artifact [18175562754](https://github.com/PeareMichael/Syntax/actions/runs/52594826505/artifacts/18175562754) was downloaded and inspected; it contains the debug APK, JVM XML reports, API 35 instrumentation XML, device metadata and per-test logcat. This is a CI artifact only; no APK was installed on an owner device.
- The production composition-root test passed its API 35 feature-gate branch. The test exercised ephemeral Ed25519 package signing/verification, isolated test publisher trust, exact consent, capability grants, installed-package verification and one-shot Run denial/approval. The runtime did not start because the pinned API 35 WebView provider `com.google.android.webview 124.0.6367.219` lacks `JS_FEATURE_MESSAGE_PORTS`; the production composition root rejected startup and left no runtime active. This is a successful fail-closed test, **not** a successful plugin runtime/broker execution.
- An additional API 36 probe on WebView `133.0.6943.137` also lacked `JS_FEATURE_MESSAGE_PORTS`. API 37 system-image packages were not available from the configured SDK repository. CI therefore remains on the pinned API 35 image and does not weaken the required runtime feature set to force a pass.
- Production Ed25519 provider mapping was corrected to translate AndroidX feature identifiers into SYNTAX gate identifiers; all mandatory features remain enforced. Exact-head source validation and Android tests passed on the resulting code.
- **Remaining engineering/device gate:** obtain an Android WebView provider that supports all mandatory JavaScriptSandbox features and exercise the actual plugin entrypoint, runtime and host broker. The owner-device runbook now requires this preflight and explicitly classifies unsupported providers as blocked, not passed.
- No real publisher trust enrollment, production signing, merge, release, publication, deployment, installation or owner-device acceptance is claimed. Milestone 1 remains active pending the actual supported-provider runtime path and separate owner acceptance.


## WebView message-port provider investigation — 29 December 2026

- Upstream Chromium added native/JNI `MessagePort(postMessage)` support to the Android WebView JavaScript Sandbox in commit [`af2856ab41d8ac5994e78eedcbe2bbc710da440a`](https://chromium.googlesource.com/chromium/src/+/af2856ab41d8ac5994e78eedcbe2bbc710da440a), authored 9 October 2025. The implementation provides two-way messaging between the Android host and the sandboxed JavaScript environment.
- AndroidX states that JavaScriptSandbox feature availability is provided by the installed WebView version and must be checked at runtime with `isFeatureSupported` ([API reference](https://developer.android.com/reference/androidx/javascriptengine/JavaScriptSandbox)).
- The inspected CI providers, API 35 WebView `124.0.6367.219` and API 36 WebView `133.0.6943.137`, predate the upstream implementation commit. Their missing `JS_FEATURE_MESSAGE_PORTS` result is therefore consistent with an outdated provider. This does not establish the first shipping WebView version containing the change.
- Google’s official System Services Release Notes list Android WebView **v160** rolling out from 9 December 2026 ([official release notes](https://support.google.com/product-documentation/answer/14343500?hl=en)). It is a current official test candidate after the upstream Chromium implementation date; its actual `JS_FEATURE_MESSAGE_PORTS` support on the target emulator/device is not yet verified.
- **Next safe engineering action:** provision WebView v160 through a trusted official channel on a disposable API 35 Google Play emulator, record the actual provider package/version, and run the existing exact production composition-root instrumentation test. The test must continue to require heap limit, isolate termination, message ports and promise return. Provider version alone is not acceptance; the runtime feature probe and actual entrypoint-to-broker test are required.
- Do not introduce a fallback bridge, weaken runtime admission, or treat fail-closed CI as successful plugin execution. PR #48 remains draft/open/unmerged and all owner-only gates remain separate.


## PMS Milestone 1 — official WebView 160 disposable-emulator CI attempt (29 December 2026)

- Google’s official System Services Release Notes list Android WebView v160 dated 9 December 2026. This establishes v160 as an official release candidate, not that it supports the JavaScriptSandbox message-port feature on this API 35 emulator.
- PR #48 adds `tools/update_webview_from_play_store.py`. It targets only `emulator-5554`, opens the official Play Store listing for `com.google.android.webview`, interacts only with an accessibility node explicitly labelled `Update` and marked clickable, refuses APK sideloading, and requires the active WebView provider diagnostics to report v160.
- `.github/workflows/android-browser-build.yml` now performs this official Play Store update attempt before recording provider diagnostics and running the existing JVM/Android instrumentation suites. Update/provider logs are retained in the CI artifact. `tools/validate_syntax_android_ci.py` checks the official Play Store route and compiles the helper.
- Exact-head source validation [#52597877555](https://github.com/PeareMichael/Syntax/actions/runs/52597877555) completed SUCCESS on PR #48 head `cfc808b9be37a7beec0864c7f72b81062e288845`; YAML parsing, actionlint, embedded Bash syntax, ShellCheck, structural validators and helper compilation passed.
- Exact-head API 35 Android workflow [#52597877497](https://github.com/PeareMichael/Syntax/actions/runs/52597877497) is in progress. JDK/Gradle setup, KVM enablement, SDK/API 35 installation and clean emulator boot passed. The official Play Store WebView 160 update step is currently active. No WebView 160 installation, feature-support result, JVM test result or Android instrumentation result is claimed yet.
- If all four required JavaScriptSandbox features are available, the production composition-root instrumentation fixture will exercise its verified ephemeral package, fresh one-shot Run approval, sandbox runtime, test entrypoint, host broker health-summary/panel round trip and stop/reuse-denial path. If any feature is missing, the test must retain fail-closed rejection; that outcome is not broker execution. The entrypoint is an ephemeral test fixture, not a production-published plugin or a Milestone 2 Diagnostics acceptance claim.
- PR #48 remains draft/open/unmerged. No owner-device installation, production signing, real publisher enrollment, merge, release, publication, deployment or final owner acceptance has occurred.


## PMS Milestone 1 — official Play Store WebView 160 attempt blocked (29 December 2026)

- Exact-head API 35 workflow [#52597877497](https://github.com/PeareMichael/Syntax/actions/runs/52597877497) completed with failure on PR #48 merge checkout `3105fba70ee25162dc1cc9ef0a2a5f6ddb250f57`, containing PR head `cfc808b9be37a7beec0864c7f72b81062e288845`.
- The clean API 35 Google Play emulator booted and the official Play Store update helper ran for its full 360-second timeout. It observed installed `com.google.android.webview` version `124.0.6367.219` initially and at timeout; WebView major 160 was not installed/activated. The helper did not sideload an APK.
- Captured artifact [18178690089](https://github.com/PeareMichael/Syntax/actions/runs/52597877497/artifacts/18178690089), SHA-256 `afd6c2424888bd88f369049c135b074f13a75a3b9df5b210b72801687240ac0a`, was downloaded and inspected. It contains only the 99-byte updater summary (emulator serial and initial provider version); no provider diagnostic file was produced because the workflow stopped at the failed update step.
- Provider diagnostics, Gradle Wrapper/signature checks, JVM tests and Android instrumentation were skipped. Consequently this run supplies no evidence for the four mandatory JavaScriptSandbox features (heap limit, isolate termination, message ports, promise return), and no evidence of production composition-root startup, entrypoint execution, host-broker health-summary/panel round trip or runtime stop. These are untested, not passed or failed.
- The prior fail-closed feature-gate evidence remains valid only for the earlier exact provider/version and test configuration already documented. This attempt does not establish whether WebView 160 supports the required features because v160 was never obtained.
- Next safe investigation: determine why the disposable Play Store emulator did not offer/apply the update (Play Store account/catalog/rollout or UI state), and test a supported official Google delivery path on a disposable emulator only. Do not sideload, weaken feature gates or use an owner device. If official v160 cannot be made available, keep the runtime/broker gate blocked and continue independent Milestone 1 work.
- PR #48 remains draft/open/unmerged. No owner-device installation, production signing, real publisher trust enrollment, merge, release, publication, deployment or final owner acceptance occurred.


## PMS Milestone 1 — Play Store updater diagnostics and official channel investigation (29 December 2026)

- The prior official Play Store attempt on API 35 workflow [#52597877497](https://github.com/PeareMichael/Syntax/actions/runs/52597877497) established only that the disposable Google Play emulator retained com.google.android.webview 124.0.6367.219 after 360 seconds. Its original artifact lacked UI-state evidence; the precise cause was therefore undetermined. Do not infer a sign-in, network, catalog, compatibility or staged-rollout cause from that run.
- The updater now writes an allowlisted JSON diagnostic stream: provider/Play Store package versions, resumed/focused package identifiers, generic action-label counts (Update, Install, Open, Pending, sign-in/retry/network labels), network INTERNET/VALIDATED booleans, elapsed samples and exact clickable Update-control counts. It does not persist screenshots, raw accessibility trees, arbitrary page text, account identifiers or other personal data. It refuses any target other than emulator-5554, only taps an exact accessible clickable Update node, and does so once. No APK sideloading is implemented.
- The Android workflow now retains provider diagnostics and the diagnostic JSON even when the update step fails. The API 35 rerun on PR head b7174ce6e0e9973e939dd2680c2fe93da9f10955 is [#52600936953](https://github.com/PeareMichael/Syntax/actions/runs/52600936953); at the time of this record it is in progress, with SDK provisioning running. Do not infer its outcome until completed.
- Exact-head independent JVM workflow [#52600936964](https://github.com/PeareMichael/Syntax/actions/runs/52600936964) is in progress; it is configured to run JVM tests and compile instrumentation sources without emulator/device work. The preceding exact-head run [#52600611401](https://github.com/PeareMichael/Syntax/actions/runs/52600611401) passed both tasks and its artifact [18177822877](https://github.com/PeareMichael/Syntax/actions/runs/52600611401/artifacts/18177822877) was inspected: 404 JVM tests, 0 failures, 0 errors, 0 skipped; Android instrumentation source compilation succeeded. This previous run was on head 9742587003a1f731c8aa50ff40aabdbce57e7467, not the current head, so it is supporting evidence rather than current exact-head proof.
- The exact-head source-validation run [#52600941665](https://github.com/PeareMichael/Syntax/actions/runs/52600941665) passed on b7174ce6e0e9973e939dd2680c2fe93da9f10955: publisher/signing validation, Android CI structural checks, YAML parsing, actionlint, embedded Bash syntax, ShellCheck and validator compilation.
- Official Google release notes list Android WebView v160 dated 9 December 2026. Chromium's official channel guidance confirms stable, Beta, Dev and Canary Play Store delivery. Beta requires joining the official tester program with the Google account used on the device; Dev and Canary are separately installed packages and require selecting the active WebView implementation. Beta is less tested than Stable; Dev is minimally tested and Canary is daily/unvetted. These are legitimate official alternatives to investigate on disposable infrastructure, but are not equivalent to proving the Stable v160 provider or its four mandatory JavaScriptSandbox capabilities. No account sign-in/opt-in or pre-release provider switch has been performed.
- Keep all four JavaScriptSandbox requirements unchanged: heap limit, isolate termination, message ports and promise return. Until an official provider exposes all four, the production runtime must continue to fail closed; no production composition-root entrypoint/broker round trip or runtime stop is claimed.
- PR #48 remains draft/open/unmerged. No owner-device installation, production signing, real publisher trust enrollment, merge, release, publication, deployment or final owner acceptance occurred.


## PMS Milestone 1 — privacy-safe WebView update diagnostics and official channel investigation (29 December 2026)

- PR #48 current head at this record: `b7174ce6e0e9973e939dd2680c2fe93da9f10955`. The updater now records allow-listed package/activity identifiers, Play Store version, connectivity capability flags, and counts of generic exact UI labels (including sign-in and network-error states). It does not capture screenshots, arbitrary UI text, account identifiers or credentials. It still interacts only with a clickable accessibility node whose exact text/content description is `Update`, and only on `emulator-5554`; no APK sideloading is permitted.
- Exact-head source validation [#52600941665](https://github.com/PeareMichael/Syntax/actions/runs/52600941665) completed SUCCESS on `b7174ce6e0e9973e939dd2680c2fe93da9f10955`, including workflow YAML, actionlint, embedded Bash syntax, ShellCheck, and validator compilation.
- Exact-head independent JVM/instrumentation-source workflow [#52600936964](https://github.com/PeareMichael/Syntax/actions/runs/52600936964) completed SUCCESS on b7174ce6e0e9973e939dd2680c2fe93da9f10955: 404 JVM tests, 0 failures, 0 errors, 0 skipped; instrumentation-source compilation passed. Artifact [18178787772](https://github.com/PeareMichael/Syntax/actions/runs/52600936964/artifacts/18178787772), SHA-256 8c9b8796a44064ca024b461314cf3db1d27ef45b6be8f4cb92a6d26df3797705, was downloaded and inspected. The immediately preceding head `9742587003a1f731c8aa50ff40aabdbce57e7467` completed 404 JVM tests with zero failures/errors/skips and compiled instrumentation sources; artifact [18177822877](https://github.com/PeareMichael/Syntax/actions/runs/52600611401/artifacts/18177822877), SHA-256 `eb1d1a6d68cbc15895ed5833e4f7b9b259ee62b25b1cc16534cb108acfd04a24`, was inspected.
- A separate run [#52600611372](https://github.com/PeareMichael/Syntax/actions/runs/52600611372) was cancelled during emulator boot before the updater ran. Its provider-only artifact [18177548399](https://github.com/PeareMichael/Syntax/actions/runs/52600611372/artifacts/18177548399) showed stable `com.google.android.webview 124.0.6367.219`; Beta, Dev, Canary and debug WebView provider packages were not installed. This is only a provider inventory, not evidence about Play Store account/catalog availability or an update attempt.
- Official Google alternative channels are documented by Android Developers: install WebView Beta, Dev or Canary through their Play Store listings, then use WebView DevTools `Change Provider` to select the installed channel. Beta enrolment is account-based. This is a supported official route to test prerelease WebView builds, but it is not an unattended credential-free CI path; no account sign-in or credential handling is authorised. Reference: https://developer.android.com/develop/ui/views/layout/webapps/debug-webview-devtools-app
- Current exact-head API 35 updater run [#52600936953](https://github.com/PeareMichael/Syntax/actions/runs/52600936953) is still running; its UI/activity/network samples and result have not yet been inspected. Do not infer the cause of the earlier Play Store failure until that artifact/log is available.
- The four mandatory JavaScriptSandbox features and production composition-root/entrypoint/host-broker/stop path remain gated on an active provider that demonstrably supports every required feature. No feature gate is weakened. PR #48 remains draft/open/unmerged; owner-only installation, signing, enrollment, merge, release, publication, deployment and acceptance boundaries remain unchanged.


## PMS Milestone 1 — exact-head independent checks complete (29 December 2026)

At PR #48 head `b7174ce6e0e9973e939dd2680c2fe93da9f10955`, source validation [#52600941665](https://github.com/PeareMichael/Syntax/actions/runs/52600941665) completed SUCCESS. The independent Android-browser JVM workflow [#52600936964](https://github.com/PeareMichael/Syntax/actions/runs/52600936964) also completed SUCCESS: **404 JVM tests, 33 suites, 0 failures, 0 errors, 0 skipped**; instrumentation Java sources compiled successfully. Artifact [18178787772](https://github.com/PeareMichael/Syntax/actions/runs/52600936964/artifacts/18178787772), SHA-256 `8c9b8796a44064ca024b461314cf3db1d27ef45b6be8f4cb92a6d26df3797705`, was downloaded and its 33 XML suites were inspected.

The exact-head API 35 Google Play emulator run [#52600936953](https://github.com/PeareMichael/Syntax/actions/runs/52600936953) is still in progress at emulator boot. It has not yet reached the official WebView updater step, so no fresh Play Store UI diagnosis, WebView 160 capability result, or production runtime/broker execution is claimed. Preserve the four feature gates and all owner-only boundaries.


## PMS Milestone 1 — Play Store sign-in blocker identified (29 December 2026)

- The diagnostic API 35 run [#52600936953](https://github.com/PeareMichael/Syntax/actions/runs/52600936953) completed its official Play Store update step with failure after the 360-second wait. Its artifact [18177578800](https://github.com/PeareMichael/Syntax/actions/runs/52600936953/artifacts/18177578800), SHA-256 74c86c1d6258e0daeedc03de73fad1c50224191a216c1cb1232cf3cf223b8b81, was downloaded and inspected.
- The allowlisted UI samples consistently showed exactly one generic “sign in” label, zero exact clickable Update controls, and Play Store foreground package com.android.vending. Installed provider remained com.google.android.webview 124.0.6367.219. The provider inventory confirms Beta, Dev and Canary packages were not installed. This directly identifies the immediate blocker: the clean emulator's Play Store session requires Google Account sign-in; no credentials/account are available or authorised for unattended sign-in. Do not infer catalog/rollout failure.
- The first network capability parser used an overly narrow line prefix and reported INTERNET/VALIDATED false. It has been corrected to recognise Android's NetworkCapabilities format; those first-run false flags are not treated as conclusive network evidence.
- The updater now fails fast when the Play Store shows a sign-in prompt and no exact Update action, explicitly refusing unattended account sign-in. It still stores only allowlisted generic labels, package/activity identifiers and network booleans; no screenshots, raw UI tree, arbitrary text or credentials. The exact Update control remains the only permitted tap, once, on emulator-5554.
- The corrected helper and validator are being checked on current PR head 72c35bc5af9e2e81b5997dc368041effbcd7fdaa: source validation [#52602447764](https://github.com/PeareMichael/Syntax/actions/runs/52602447764), API 35 run [#52602439007](https://github.com/PeareMichael/Syntax/actions/runs/52602439007), and independent JVM run [#52602438946](https://github.com/PeareMichael/Syntax/actions/runs/52602438946) were started. Their results are pending.
- Official Beta/Dev/Canary channels remain possible only through Google's Play Store sign-in/opt-in or installation path. No account sign-in, opt-in, credential handling, sideloading or owner-device testing is authorised or performed. Without an authorised signed-in disposable test environment, no official provider update can be fetched through Play Store in this CI environment.
- All four mandatory JavaScriptSandbox features remain required. No production composition-root entrypoint/broker round trip or runtime-stop success is claimed. PR #48 remains draft/open/unmerged; owner-only gates remain unchanged.


## PMS Milestone 1 — sign-in fail-fast helper validation (29 December 2026)

- Current PR head: 72c35bc5af9e2e81b5997dc368041effbcd7fdaa.
- Exact-head source validation [#52602447764](https://github.com/PeareMichael/Syntax/actions/runs/52602447764) completed SUCCESS: Android CI structural checks, YAML parsing, actionlint, embedded Bash syntax, ShellCheck and validator compilation all passed.
- Exact-head independent JVM workflow [#52602438946](https://github.com/PeareMichael/Syntax/actions/runs/52602438946) completed SUCCESS: 404 tests, 0 failures, 0 errors, 0 skipped; Android instrumentation-source compilation passed. Artifact [18180335366](https://github.com/PeareMichael/Syntax/actions/runs/52602438946/artifacts/18180335366), SHA-256 ab0030b52e3cc94153e322f9783d0c2d6fed09264933e78c9e43bc002654b340, was downloaded and inspected.
- The corrected API 35 fail-fast rerun [#52602439007](https://github.com/PeareMichael/Syntax/actions/runs/52602439007) is still provisioning/booting the disposable emulator. Its outcome is pending.
- No Play Store account sign-in or credentials are used. The fail-fast logic should stop the next Play Store attempt immediately when it detects a sign-in prompt and no exact Update action, rather than spending another 360 seconds.


## PMS Milestone 1 — explicit sign-in event snapshot and latest exact-head validation (29 December 2026)

- Current PR head: 6c1425945a9ebbb84d33af6b188a370a6275fad2. The source-validation workflow [#52602964791](https://github.com/PeareMichael/Syntax/actions/runs/52602964791) completed SUCCESS, including structural checks, YAML/actionlint, Bash syntax, ShellCheck and validator compilation.
- Independent JVM/instrumentation-source workflow [#52602958548](https://github.com/PeareMichael/Syntax/actions/runs/52602958548) completed SUCCESS: 404 tests, 0 failures, 0 errors, 0 skipped; Android instrumentation-source compilation passed. Artifact [18178423104](https://github.com/PeareMichael/Syntax/actions/runs/52602958548/artifacts/18178423104), SHA-256 7c86500b0b491432021c2c413803a3fd24597d4039ec384226582aa45ccb85bb, was downloaded and inspected.
- The previous corrected API 35 run [#52602439007](https://github.com/PeareMichael/Syntax/actions/runs/52602439007) confirmed internet/validated connectivity and emitted the fail-fast sign-in diagnostic in job logs; the initial scheduled sample occurred before the sign-in label appeared. The updater has now been improved to preserve an immediate explicit sign-in event snapshot in its privacy-filtered JSON artifact. It still does not collect raw UI text or account data.
- Latest API 35 rerun [#52602964603](https://github.com/PeareMichael/Syntax/actions/runs/52602964603) is in progress. Its result/artifact is pending.


## PMS Milestone 1 — confirmed Play Store sign-in event on current head (29 December 2026)

- Current PR head: 6c1425945a9ebbb84d33af6b188a370a6275fad2. The latest API 35 run [#52602964603](https://github.com/PeareMichael/Syntax/actions/runs/52602964603) completed with the expected fail-closed update-step failure after the Play Store presented a sign-in prompt. The helper stopped after approximately 18 seconds; it did not wait 360 seconds or attempt sign-in.
- Artifact [18180210386](https://github.com/PeareMichael/Syntax/actions/runs/52602964603/artifacts/18180210386), SHA-256 787ba84d6026d221ae6328b07ca23a9973bc6d7d6506d8db6cb840ad1790fc3d, was downloaded and inspected. It records sign_in=1, sign_in_prompt_detected=true, exact_clickable_update_count=0, INTERNET=true and VALIDATED=true. WebView remained at 124.0.6367.219; Beta/Dev/Canary packages were absent.
- The dedicated sign-in event snapshot is now captured immediately when detected. This closes the diagnostics gap from the previous fail-fast attempt.
- The source-validation workflow [#52602964791](https://github.com/PeareMichael/Syntax/actions/runs/52602964791) and exact-head JVM/instrumentation-source workflow [#52602958548](https://github.com/PeareMichael/Syntax/actions/runs/52602958548) both passed on this head: 404 tests, 0 failures/errors/skips, instrumentation-source compilation passed. The full provider-dependent instrumentation remains blocked because no signed-in Google Play session is available.


## PMS Milestone 1 — API 35 feature-level fail-closed evidence (29 December 2026)

- Exact PR head b0c302d18761747ed0120f0b5dd871cd6ce7105d source validation passed [#52604711211](https://github.com/PeareMichael/Syntax/actions/runs/52604711211); independent JVM validation passed [#52604706517](https://github.com/PeareMichael/Syntax/actions/runs/52604706517): 404 tests, 0 failures, 0 errors, 0 skipped; Android instrumentation source compilation passed. Its JVM artifact [18178294993](https://github.com/PeareMichael/Syntax/actions/runs/52604706517/artifacts/18178294993), SHA-256 1a7b5d8a3a32c37e53c7680b4fdca0fc50057fffc4b46267fca4f80212cdb66e, was inspected.
- API 35 Android run [#52604711264](https://github.com/PeareMichael/Syntax/actions/runs/52604711264) executed all 49 instrumentation tests: 49 passed, 0 failures, 0 errors, 0 skipped. JVM tests/build, Android instrumentation, debug APK package metadata and debug signature checks passed. The final WebView 160 gate failed as intended because official Play Store sign-in blocked the update. Artifact [18180567656](https://github.com/PeareMichael/Syntax/actions/runs/52604711264/artifacts/18180567656), SHA-256 479231ca4c4296b9d2c0c90d163dcb4717db47cd5f220421a1e9a00111627ba2, was downloaded and inspected.
- Feature-level probe on installed official provider com.google.android.webview 124.0.6367.219:
  - JS_FEATURE_ISOLATE_MAX_HEAP_SIZE = true
  - JS_FEATURE_ISOLATE_TERMINATION = true
  - JS_FEATURE_MESSAGE_PORTS = false
  - JS_FEATURE_PROMISE_RETURN = true
- Production composition-root test emitted RESULT=FAIL_CLOSED; missingFeatures=[JS_FEATURE_MESSAGE_PORTS]; runtimeActive=false. The verified ephemeral entrypoint and host broker were deliberately not executed. This proves the production feature gate blocks runtime admission on the current provider; it does not prove the successful broker round trip or runtime stop path.
- No WebView 160 provider was obtained; no message-port requirement was relaxed. No actual health-summary/panel broker round trip, runtime-stop success, owner-device installation, merge, signing, release, publication or deployment is claimed.

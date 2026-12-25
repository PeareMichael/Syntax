# SYNTAX Integrated Baseline — Integration Checkpoint

**Priority:** Highest active SYNTAX milestone  
**Branch:** `integration/syntax-unified-baseline`  
**Latest tested integration commit:** `d07326f3c1dd474e8043588da2539347b59f7fe8`  
**Baseline:** Device 1 `feature/installer-full-ui-milestone`  
**PMS source:** Device 2 `work/plugin-management-device-2`

## Objective

Deliver one cohesive SYNTAX Android app preserving the approved browser and secure Installer & Updates experience, while integrating the built-in Plugin Management System (PMS) and the approved black/green visual theme.

## Integrated repository checklist

- [x] Integration branch created from Device 1 installer/browser baseline; original workstream branches remain separate.
- [x] PMS activity, model, repository, lifecycle, permission store/manager, package descriptor/validator, adapter contract, fake adapter, coordinator, JVM tests and Android instrumentation test source ported from Device 2.
- [x] Private `PluginManagementActivity` registered in the Android manifest.
- [x] Plugin Management entry added to the existing browser overflow menu; Installer & Updates entry and existing browser actions retained.
- [x] Existing FileProvider declaration and host-app install permission preserved; no duplicate provider introduced.
- [x] Integration branch added to the safe JVM/instrumentation-source-compile workflow.
- [x] Test-only package-flow simulation is explicitly labelled and disclosed; instrumentation smoke-test source asserts that the control is present.
- [x] Source-level theme review completed for browser, installer and PMS: black backgrounds, green/green-muted text and controls, dark-green separators/surfaces; app theme supplies matching accent, status/navigation bar and alert-dialog colours. Approved browser layout remains intact.
- [x] PMS activity updated for Android 11+ edge-to-edge system-bar and display-cutout insets; Android 15+ status/navigation bars are transparent over the black app background, with contrast scrims disabled to match the browser and installer handling.
- [x] Manifest/resource processing and production Java compilation succeeded in CI.
- [x] Integrated JVM unit-test task succeeded in CI; the latest inspected report contains 121 tests with no failures, errors or skips.
- [x] Android instrumentation test source compilation succeeded in CI, including the browser launch/address-bar/tab-controls smoke test, Installer dashboard test and PMS management screen test.
- [x] Official Gradle Wrapper JAR checksum verification succeeded in CI.
- [x] Workflow test-report artifact uploaded and available for inspection.
- [x] Added six direct JVM tests for the PMS package descriptor validator (valid descriptor, missing descriptor/record, and plugin ID/package/version mismatches); all six passed in CI.
- [x] Added six direct JVM tests for PMS install-coordinator failure handling, null adapter results, missing plugin metadata, invalid lifecycle state, null descriptor rejection and confirmed cancellation; all six passed in CI.
- [x] Added six direct JVM tests for permission-store persistence, replacement, scoped removal, malformed/duplicate store rejection, immutable results and invalid lookup inputs. The tests exposed and drove a fix for missing lookup-key validation; all six now pass.
- [x] Expanded signed-updater manifest rejection coverage for non-positive version codes, malformed digest values, credential-bearing release URLs and invalid signature encoding; all three additional tests pass.
- [x] Added a MainActivity Android instrumentation smoke test for the approved purple symbol, address/search field, three-dot menu, tab switcher and new-tab control; its source compiles in CI (device/emulator execution remains pending).
- [x] Added six JVM lifecycle regression tests for enable/disable transitions, missing records, metadata removal and permission-decision cleanup; all six pass in CI.
- [x] Added strict persisted PMS permission-record validation: reject unsupported JSON fields and non-integer, non-positive or out-of-range decision timestamps; regression tests cover each rejection class.
- [x] Added Android instrumentation coverage for the real app-private PMS permission store: deny-by-default, explicit grant, explicit denial, revocation, persistence and rejection of undeclared capabilities. Source compilation passes in CI; runtime execution remains pending.
- [x] Closed the retained-updater cache trust gap: before each Android installer hand-off, SYNTAX now validates the private FileProvider URI and exact cache path, version-bound filename, bounded SHA-256 digest, APK package/version and installed signing identity again. The post-settings return path also repeats verification.
- [x] Added four JVM tests proving retained update files pass only when their digest remains intact, and fail closed for modified, malformed-digest, missing and empty files.

## Latest CI evidence

- **Previous inspected integration workflow:** [run 51848836255](https://github.com/PeareMichael/Syntax/actions/runs/51848836255) — completed successfully for commit `09f57192f77f5e206eaeb844b296f1585b8de0d2`.
- **Job:** `unit-tests` — all steps completed successfully, including Android SDK setup, official Gradle Wrapper JAR checksum verification, updater release-version consistency check, JVM unit tests, Android instrumentation test-source compilation and test-report upload.
- **Tasks:** `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac` both completed successfully on the tested integration commit `09f57192f77f5e206eaeb844b296f1585b8de0d2`.
- Test report artifact: `syntax-browser-unit-test-reports`, artifact ID `17871814727`; downloaded and inspected successfully.
- The previous downloaded JUnit XML artifact was inspected: **116 JVM tests passed, 0 failures, 0 errors and 0 skipped**. This count belongs to run 51848836255, not the newer run below. Suite breakdown: BrowserAddressResolverTest 47; BrowserTabSelectionTest 6; BrowserUpdateCheckerTest 8; BrowserUpdateInstallResultTest 5; BrowserUpdateInstallerTest 4; BrowserUpdateManifestTest 12; LocalPluginPermissionStoreTest 6; PluginInstallCoordinatorTest 6; PluginLifecycleTest 6; PluginPackageValidatorTest 6; PluginRepositoryTest 10.
- A confirmed version mismatch in the manual signed-release workflow was corrected: its package/version assertions and generated APK/manifest naming now match `app/build.gradle` (`versionCode 4`, `versionName 0.2.2`). A safe CI check now prevents this configuration from silently drifting again.
- **Latest integration workflow:** [run 51849599910](https://github.com/PeareMichael/Syntax/actions/runs/51849599910) — completed successfully for exact branch HEAD `8d4ab1e2c3c5e7c0789f162b602e3e034b3b2152`.
- **Latest job:** `unit-tests` — all steps completed successfully, including JVM unit tests, Android instrumentation test-source compilation and test-report upload.
- Latest test-report artifact: `syntax-browser-unit-test-reports`, artifact ID `17872493700`; uploaded successfully. The two additional updater manifest rejection tests (`rejectsStringEncodedVersionCode` and `rejectsVersionCodeOutsideSignedLongRange`) are included in this successful run.
- **Previous integration workflow:** [run 51849824334](https://github.com/PeareMichael/Syntax/actions/runs/51849824334) — completed successfully for exact branch HEAD `94f1e7177eb5b2901d7a9f4f7b7c4b7e7f8fda2f`. Its first attempt was blocked during instrumentation-source dependency resolution by Maven Central HTTP 429; the failed job was retried without source changes and the retry passed.
- **Current job:** `unit-tests` — every step passed, including Gradle Wrapper checksum, updater version consistency, JVM unit tests, Android instrumentation test-source compilation and report upload.
- Current test-report artifact: `syntax-browser-unit-test-reports`, artifact ID `17873906248`; downloaded and inspected. **120 JVM tests passed, 0 failures, 0 errors and 0 skipped.** Suite breakdown: BrowserAddressResolverTest 47; BrowserUpdateCheckerTest 8; BrowserTabSelectionTest 6; BrowserUpdateInstallResultTest 5; BrowserUpdateInstallerTest 4; BrowserUpdateManifestTest 16; LocalPluginPermissionStoreTest 6; PluginInstallCoordinatorTest 6; PluginLifecycleTest 6; PluginPackageValidatorTest 6; PluginRepositoryTest 10.
- The two APK size-boundary tests (`acceptsApkSizeLimitBoundary` and `rejectsNegativeAndOversizedApkLengths`) are included in the successful current run. Instrumentation test sources compile, but the tests are not executed on a device/emulator.
- **Current integration workflow:** [run 51850242345](https://github.com/PeareMichael/Syntax/actions/runs/51850242345) — completed successfully for exact branch HEAD `d07326f3c1dd474e8043588da2539347b59f7fe8`.
- **Current job:** `unit-tests` — every step passed, including Gradle Wrapper checksum, updater version consistency, JVM unit tests, Android instrumentation test-source compilation and report upload.
- Current test-report artifact: `syntax-browser-unit-test-reports`, artifact ID `17873259865`; downloaded and inspected. **121 JVM tests passed, 0 failures, 0 errors and 0 skipped.** Suite breakdown: BrowserAddressResolverTest 47; BrowserUpdateCheckerTest 8; BrowserTabSelectionTest 6; BrowserUpdateInstallResultTest 5; BrowserUpdateInstallerTest 4; BrowserUpdateManifestTest 16; LocalPluginPermissionStoreTest 7; PluginInstallCoordinatorTest 6; PluginLifecycleTest 6; PluginPackageValidatorTest 6; PluginRepositoryTest 10.
- The new permission-store record validation test rejects unknown fields, string and fractional timestamps, non-positive timestamps and values outside the signed-long range. Android instrumentation test sources compile, but instrumentation tests are not executed on a device/emulator.
- This workflow does not assemble an APK, launch an emulator, or execute instrumentation tests.

## Updater release readiness

The signed updater workflow is version-aligned with the app and its consistency check passes in CI. The release workflow itself has not been run. The repository currently has no published GitHub Releases, so the in-app updater cannot discover a live release until the matching signed APK and signed `syntax-update.json` manifest are published together. Creating that release, running the signing workflow, or distributing an APK remains subject to explicit owner approval.

## Explicit PMS limitations

The plugin package adapter remains fake/test-only. The package descriptor validates metadata shape; it does not hash or inspect actual package bytes. The app does not download, extract or install plugin packages, execute plugin code, or provide a marketplace/runtime. Enable/disable controls represent metadata lifecycle only. Capability decisions are local consent records, not OS-enforced sandbox permissions.

## Remaining acceptance checklist

- [ ] Render and inspect all screens, dialogs, overflow menus and progress states on Android; source inspection is not a substitute for visual runtime validation.
- [ ] Execute the browser, installer and PMS instrumentation UI tests on an Android device/emulator.
- [ ] Install and validate the integrated app on the physical Samsung Galaxy A14 (Android 15), including browser navigation, tabs, overflow entries, updater permission/confirmation flow, PMS record/permission controls and edge-to-edge insets.
- [ ] Record physical-device results and repair any confirmed issues.
- [ ] Final integrated-baseline acceptance sign-off.

These remaining items require an Android runtime and, for the final device check, the owner's physical phone. They cannot be truthfully marked complete from GitHub source/CI alone.


## Cross-workstream dependency watch — 25 December 2026

The integrated baseline remains intentionally separate from the active installer-lifecycle hardening work in draft PR [#19](https://github.com/PeareMichael/Syntax/pull/19), branch `fix/installer-retained-state-lifecycle`. Do not treat that branch as integrated or accepted, and do not merge it as part of this checkpoint.

- Integration branch documentation head before this checkpoint: `9e56b12f3c24a93952e7e5ce0f0df14e132a7647`; latest tested integration source remains `d07326f3c1dd474e8043588da2539347b59f7fe8` (workflow [51850242345](https://github.com/PeareMichael/Syntax/actions/runs/51850242345)).
- PR #19 currently contains retained verified-update persistence, authority-constrained cache cleanup, and Activity configuration-change continuity for an in-flight download.
- PR #19's latest recorded validation candidate is workflow [51856955608](https://github.com/PeareMichael/Syntax/actions/runs/51856955608): the `android-debug` job completed successfully, including its build, metadata/signature checks and artifact upload; the `android-instrumentation` job is still in progress. No instrumentation pass is claimed.
- The PR body identifies a remaining cancellation-versus-persistence race: cancellation and the verified-package persistence/finished transition are not yet serialized on one shared lock. The next code task is to make that transition atomic with respect to cancellation and add a focused instrumentation regression test proving that a cancellation winning before commit removes only the newly retained file and preserves prior pending metadata.
- Do not edit the PR branch while its emulator workflow is running; first let the current run finish, inspect its exact result, then resume the race fix on that isolated branch. Any later integration remains subject to the existing review/approval and merge boundaries.
- Physical Samsung Galaxy A14 / Android 15 validation remains outstanding. No physical-device result is inferred from emulator or source evidence.

This is a dependency/status note only. It does not change product scope, approved layouts, acceptance criteria or approval boundaries, and it does not claim PR #19 is part of the integrated baseline.

## Approval boundaries

No APK assembly/build, signing, release, publication, deployment, signing-key change, physical installation or merge was performed. Those actions remain subject to explicit owner approval. The integration branch remains unmerged.

# SYNTAX Integrated Baseline — Integration Checkpoint

**Priority:** Highest active SYNTAX milestone  
**Branch:** `integration/syntax-unified-baseline`  
**Current branch HEAD:** `ecb6159b5490804703d067e303eefc69dddbee0a` (CI evidence documentation only)  
**Latest code commit covered by CI:** `88f1d900ed095dcc205dc383c1538ba628a7fe17`  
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
- [x] Integrated JVM unit-test task succeeded in CI.
- [x] Android instrumentation test source compilation succeeded in CI.
- [x] Official Gradle Wrapper JAR checksum verification succeeded in CI.
- [x] Workflow test-report artifact uploaded and available for inspection.

## Latest CI evidence

- **Latest integration workflow:** [run 51844860448](https://github.com/PeareMichael/Syntax/actions/runs/51844860448) — completed successfully for code commit `88f1d900ed095dcc205dc383c1538ba628a7fe17`; the current branch HEAD `ecb6159b5490804703d067e303eefc69dddbee0a` adds only this CI evidence correction.
- **Job:** `unit-tests` — all steps completed successfully, including Android SDK setup, official Gradle Wrapper JAR checksum verification, JVM unit tests, Android instrumentation test-source compilation and test-report upload.
- **Tasks:** `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac` both completed successfully on the current integration commit.
- Test report artifact: `syntax-browser-unit-test-reports`, artifact ID `17871721561`; downloaded and inspected successfully.
- The earlier edge-to-edge-only run [51844830815](https://github.com/PeareMichael/Syntax/actions/runs/51844830815) was cancelled when the documentation commit triggered the newer run; successful run `51844860448` verifies the code commit listed above.
- The downloaded JUnit XML artifact was inspected: **85 JVM tests passed, 0 failures, 0 errors and 0 skipped**. Suite breakdown: BrowserAddressResolverTest 47; BrowserTabSelectionTest 6; BrowserUpdateCheckerTest 8; BrowserUpdateInstallResultTest 5; BrowserUpdateManifestTest 9; PluginRepositoryTest 10.
- This workflow does not assemble an APK, launch an emulator, or execute instrumentation tests.

## Explicit PMS limitations

The plugin package adapter remains fake/test-only. The package descriptor validates metadata shape; it does not hash or inspect actual package bytes. The app does not download, extract or install plugin packages, execute plugin code, or provide a marketplace/runtime. Enable/disable controls represent metadata lifecycle only. Capability decisions are local consent records, not OS-enforced sandbox permissions.

## Remaining acceptance checklist

- [ ] Render and inspect all screens, dialogs, overflow menus and progress states on Android; source inspection is not a substitute for visual runtime validation.
- [ ] Execute the browser, installer and PMS instrumentation UI tests on an Android device/emulator.
- [ ] Install and validate the integrated app on the physical Samsung Galaxy A14 (Android 15), including browser navigation, tabs, overflow entries, updater permission/confirmation flow, PMS record/permission controls and edge-to-edge insets.
- [ ] Record physical-device results and repair any confirmed issues.
- [ ] Final integrated-baseline acceptance sign-off.

These remaining items require an Android runtime and, for the final device check, the owner's physical phone. They cannot be truthfully marked complete from GitHub source/CI alone.

## Approval boundaries

No APK assembly/build, signing, release, publication, deployment, signing-key change, physical installation or merge was performed. Those actions remain subject to explicit owner approval. The integration branch remains unmerged.

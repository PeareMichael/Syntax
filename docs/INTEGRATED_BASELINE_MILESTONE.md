# SYNTAX Integrated Baseline — Integration Checkpoint

**Priority:** Highest active SYNTAX milestone  
**Branch:** `integration/syntax-unified-baseline`  
**Latest implementation commit:** `fd60679f42b5a48d82bf943ef1dd5edf7ed10063`  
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

- **Previous integrated baseline workflow:** [run 51844360579](https://github.com/PeareMichael/Syntax/actions/runs/51844360579) — completed successfully for commit `e9bf32a9731e2c63fa914239c585e47f1302a15f`.
- **Latest edge-to-edge change workflow:** [run 51844830815](https://github.com/PeareMichael/Syntax/actions/runs/51844830815) — triggered for commit `fd60679f42b5a48d82bf943ef1dd5edf7ed10063`; final result must be checked before treating this change as CI-verified.
- **Job:** `unit-tests` — successful.
- **Tasks:** `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac` both completed successfully.
- **Artifact:** `syntax-browser-unit-test-reports`, artifact ID `17870673028`.
- Exact aggregate test count is not stated in the job log; it is intentionally not inferred from the separate Device 1 or Device 2 test totals.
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

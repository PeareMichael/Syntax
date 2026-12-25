# SYNTAX Integrated Baseline — Integration Checkpoint

**Priority:** Highest active SYNTAX milestone  
**Branch:** `integration/syntax-unified-baseline`  
**Baseline:** Device 1 `feature/installer-full-ui-milestone`  
**PMS source:** Device 2 `work/plugin-management-device-2`

## Objective

Deliver one cohesive SYNTAX Android app preserving the approved browser and secure Installer & Updates experience, while integrating the built-in Plugin Management System (PMS) and the approved black/green visual theme.

## Integration completed in this checkpoint

- Created this integration branch from the Device 1 installer/browser baseline. Original workstream branches remain separate.
- Ported the PMS activity, model, repository, lifecycle, permission store/manager, package descriptor/validator, adapter contract, fake adapter, coordinator, JVM tests and Android instrumentation test source from Device 2.
- Added a private `PluginManagementActivity` declaration to the Device 1 manifest.
- Added a Plugin Management entry to the existing browser overflow menu. The existing Installer & Updates entry and browser menu actions remain in place.
- Preserved the existing FileProvider declaration and install permission; no duplicate provider was introduced.
- Added this branch to the existing no-APK JVM/instrumentation-source-compile workflow trigger.

## Explicit PMS limitations

The plugin package adapter remains fake/test-only. The package descriptor validates metadata shape; it does not hash or inspect actual package bytes. The app does not download, extract or install plugin packages, execute plugin code, or provide a marketplace/runtime. Enable/disable controls represent metadata lifecycle only. Capability decisions are local consent records, not OS-enforced sandbox permissions.

## Validation status

- GitHub read-back verified the integrated PMS source, tests, manifest registration, browser overflow navigation and workflow branch trigger on this branch.
- Device 1 baseline previously recorded 75 JVM tests passing and Android instrumentation sources compiling on its source head; that is not a test result for this integrated branch.
- Device 2 PMS previously recorded 85 JVM tests passing and instrumentation sources compiling on its own source head; that is not a test result for this integrated branch.
- No workflow run was returned for the current integration head at checkpoint time. Integrated JVM tests and instrumentation-source compilation are therefore **not yet verified**.
- No instrumentation UI test has been executed and no physical Galaxy A14 validation has been performed.

## Remaining work

1. Obtain and inspect CI evidence for this integration branch; fix any confirmed integration failures.
2. Complete a full visual consistency pass for browser, installer, PMS, settings, dialogs and progress states against the approved black/green SYNTAX theme while preserving the browser layout.
3. Verify navigation and manifest/resource compatibility, then perform physical Galaxy A14 validation.
4. Keep host APK updating separate from plugin package management.

## Approval boundaries

No merge, APK assembly/build, signing, release, publication, deployment, signing-key change, or physical installation was performed. Those actions remain subject to explicit owner approval. The integration branch is not merged.

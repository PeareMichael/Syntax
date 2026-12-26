# SYNTAX Installer, Installer UI and Full-App Theme Milestone

**Status:** Phase 1 pre-APK work closed against the documented checklist; Phase 2 runtime/device acceptance awaits an explicitly approved APK build and owner testing.  
**Working branch:** `fix/installer-retained-state-lifecycle`  
**Latest verified source/test checkpoint:** `43ab1ff7704232298c1808aeeb53fc9814e6742e` (Android no-emulator CI run `52009280108` and plugin contract validation run `52009280109` both passed on documentation head `4279f1a2317a785691188a2d4375fa372391dc54`; source/test commit `43ab1ff` remains unchanged).  
**Latest documentation checkpoint:** current branch head; verified by GitHub read-back after each update.  
**Pull request:** [#19 — draft, open, unmerged](https://github.com/PeareMichael/Syntax/pull/19)  
**Device 1:** Host-app updater, installer experience and full-app theme  
**Device 2:** Independent Plugin Management System (PMS) SDK/contract workstream

## Goal

Deliver these three parts together as one milestone, extending the approved SYNTAX browser baseline rather than replacing it:

1. A secure host-application update/installer engine.
2. A dedicated Installer & Updates screen with functional subpanels.
3. A coherent black-and-green UI theme applied throughout the application.

Preserve the two owner-approved layouts exactly: the existing browser layout and the existing Installer & Updates layout, including their structure, tabs, panels and controls. Do not redesign or rearrange them. Keep the existing app signing identity and updater publisher trust anchor unchanged.

## Device 1 acceptance checklist

- [x] Update discovery, signed-manifest verification, APK download, digest/package/version/signer checks and Android's user-confirmed installer hand-off are implemented in source.
- [x] Installer dashboard and Overview, Package and Security panels are implemented; cancellation, retained package recovery, metadata rollback and activity recreation handling have focused source tests.
- [x] Cancellation and package-persistence transitions are synchronized.
- [x] Expired-cache cleanup preserves the exact pending verified APK, removes only expired unreferenced update archives and leaves unrelated cache files untouched.
- [x] Installer regression instrumentation cases are authored and compile.
- [x] Browser source regression suite covers WebView restrictions/rendering, homepage validation, bookmarks, site permissions, signed update manifest/digest, downloads, tabs, history and permission cancellation.
- [x] Source review confirms JavaScript is enabled for normal browsing, local file/content access is disabled, file-origin universal access is disabled, mixed content is blocked, Safe Browsing is enabled, third-party cookies are disabled and no native JavaScript bridge is exposed.
- [x] Black-and-green theme resources and shared app/dialog theme are present in source.
- [x] No-emulator JVM and instrumentation-source validation passed on the current checkpoint.
- [x] Emulator instrumentation is intentionally skipped by owner instruction; do not schedule. This is not an open acceptance task.
- [ ] Rendered UI, dialogs, menus, progress and accessibility acceptance — remains unverified without runtime execution.
- [ ] Owner-run Galaxy A14 Android 15 validation — pending a future APK build explicitly approved by the owner. The assistant must not test on the owner's phone.

## Device 2 coordination and PMS

Device 2 is the independent `PeareMichael/Syntax-plugin-foundation` repository, branch `device-2/v0.7-host-integration-prep`. Do not import its code into this branch or treat its SDK tests as proof of a production Android host.

The host baseline reviewed for PMS is contract `0.1.0-draft` / API `1.0.0`; Device 2's immutable contract pin is `0.2.0-draft` / API `1.1.0`, with an additive default-deny diagnostics-report capability. The pinned contract's schema/fixture reference validation passed, but the version mismatch must be explicitly reconciled and repinned before host integration. The real Android plugin host, broker, publisher trust, package admission, runtime and host-backed integration tests remain unimplemented/unverified. Keep PMS integration blocked rather than inventing an adapter or claiming production readiness.

## Security and approval boundaries

- Preserve the existing Android app signing identity and updater publisher trust anchor; do not generate, rotate, export or replace signing keys.
- Android's normal installation confirmation remains mandatory; no silent install or platform-security bypass.
- Build/assemble APKs, signing, release, publication, deployment and merge require explicit owner approval.
- Build and signed-release workflows must remain manual-dispatch-only. Do not dispatch them without explicit approval.
- Do not claim tests, publication or physical-device checks passed without direct evidence.
- Emulator tests are intentionally skipped. The owner will personally test the APK after explicitly approving its build.
- Do not change either approved UI layout.

## Acceptance

The milestone is not complete until source checks, browser and installer runtime behaviour, rendered UI/theme review and owner-run physical-device acceptance are recorded. PMS host integration remains a separate blocked workstream and must not be represented as accepted merely because the Device 1 installer milestone is complete.

## Implementation checkpoint — 25 December 2026

Device 1 implementation branch created from the approved browser baseline. Latest observed branch head: `4793b2cccaca152d98948d3eec5811e333ede272`.

Committed implementation:
- `app/src/main/java/com/pearemichael/syntax/InstallerActivity.java`: dedicated native dashboard with Overview, Package and Security panels; update check; download/verification; retained package details; Android install permission/confirmation hand-off; outcome verification and retry.
- `app/src/main/java/com/pearemichael/syntax/MainActivity.java`: Installer & Updates entry added to the overflow menu and Settings.
- `app/src/main/java/com/pearemichael/syntax/BrowserUpdateInstaller.java`: optional progress listener for DownloadManager percentage and digest/package/signer verification stages, plus cancellation checks during download and private-cache copy. Existing no-listener API remains available.
- `app/src/main/res/values/styles.xml`: app-wide dark surfaces, readable light text, green accent and shared dark alert-dialog theme.
- `app/src/androidTest/java/com/pearemichael/syntax/InstallerActivityTest.java`: instrumentation smoke test authored for dashboard launch and subpanel presence; not executed.
- `app/src/main/AndroidManifest.xml`: non-exported installer activity registered.

Verification state:
- Source files and branch head have been read back from GitHub.
- No CI result exists for this feature branch yet; the existing unit-test workflow is configured to run on pushes to `implementation/android-browser-foundation`, not this feature branch. No APK build/sign/release was started.
- No physical-device installer or full-theme validation has been performed.
- The existing official-release updater discovery remains blocked until the matching signed APK and manifest are published with explicit owner approval.
- This checkpoint does not mark the milestone complete. Remaining work includes source/build validation, installer lifecycle/security review, progress/cancellation polish, all-screen theme refinement, physical Galaxy A14 validation and the later Device 2 integration/review.


Additional installer interface behaviour: a Cancel download control is shown only during a download. Cancellation is observed by the engine's polling/copy loops and removes the active DownloadManager request and partial verified-cache file. This is source-level implementation only until compiled and exercised on a device.


## Device 2 coordination checkpoint — 25 December 2026

The legacy same-repository copy `work/plugin-management-device-2` is not the canonical Device 2 workstream. The canonical Device 2 SDK/contract work is in `PeareMichael/Syntax-plugin-foundation`, branch `device-2/v0.7-host-integration-prep`; its current head and immutable contract pin are recorded in the later PMS provenance/reconciliation section.

Verified evidence:
- PMS closeout: `docs/PLUGIN_MANAGEMENT_CLOSEOUT_2026-12-25.md`.
- Final JVM and instrumentation-source compile workflow: [run 51839744414](https://github.com/PeareMichael/Syntax/actions/runs/51839744414), completed successfully on tested code head `938c9790f37a93bfac7e9ffae0c79749e4a49cb5`.
- 85 JVM tests passed; 0 failures, 0 errors, 0 skipped. Android instrumentation test sources compiled.
- Instrumented PMS UI test and physical-phone validation remain outstanding.
- PMS 0.5 is a fake/test adapter contract only; it is not a production plugin package installer. Plugin execution/runtime and marketplace are out of scope.

Integration sequencing: keep Device 2 independent. Its current host-integration handoff explicitly remains blocked pending a real Device 1 runtime, broker, trust/admission implementation and approved host test-install route. A future integration decision requires a separate explicit owner review and a new immutable contract pin; completion of this installer milestone alone does not authorize importing Device 2 changes.


## Device 1 follow-on implementation checkpoint — 25 December 2026

Further changes after the initial dashboard:
- Download cancellation remains visible at the installer-screen level while switching between Overview, Package and Security.
- Cancellation is handled by the engine during DownloadManager polling and private-cache copying; the active DownloadManager request and partial verified-cache file are removed.
- Cancellation status distinguishes a first-time download from cancellation when a previously verified package is already retained.
- Package and Security subpanels now show state-aware release, retained package, digest, publisher verification and Android install-permission information instead of presenting every check as already passed.
- Instrumentation smoke test now exercises navigation into Package and Security and checks their panel content.
- JVM workflow is configured to compile Android instrumentation test sources without emulator use or APK assembly.

Verification:
- Prior source checkpoint `78db67f5a4439758fa692ae435a62686582b048a` passed the JVM unit-test workflow (run [51840581811](https://github.com/PeareMichael/Syntax/actions/runs/51840581811)).
- Expanded test run [51840818980](https://github.com/PeareMichael/Syntax/actions/runs/51840818980) was running against `b0ce08c47cb688fdf084e71648c90cc97174368e` at the time of this checkpoint. It includes the instrumentation-source compile step. The later cancellation-message correction is a source change after that run began; a fresh run is required before recording final CI status.
- No APK was assembled or signed, no release was published, and no phone validation was performed by these CI runs.

Remaining milestone work: complete CI on the latest source head, continue full-app visual consistency and lifecycle/security review, and retain physical Galaxy A14 validation as owner-run testing after an explicitly approved APK build. Device 2 PMS remains an independent workstream; host integration is separately blocked and is not implied by this milestone.

## Device 1 audit and verification checkpoint — 25 December 2026

Latest source head: `649258c620ef3f76ec870d0007a8a94cd69510b5` on `feature/installer-full-ui-milestone` (draft PR [#17](https://github.com/PeareMichael/Syntax/pull/17)).

Changes after the previous checkpoint:
- Removed the unreachable duplicate updater dialog/download/install flow from `MainActivity`. The dedicated `InstallerActivity` is now the single host-update UI and orchestration path. Browser settings, browser privacy, tabs, bookmarks, history, downloads and file chooser result handling remain in `MainActivity`.
- Preserved and restored the existing Clear Browsing Data action during the cleanup; method-signature comparison against the approved baseline confirms that the only removed methods are the six legacy updater methods now superseded by the dedicated installer.
- Pending installer recovery now validates the persisted FileProvider URI authority, SHA-256 format, pending version against the currently installed app, and the existence/readability of the retained private-cache APK. An update already installed (or superseded by a newer installed version) is cleared from the pending state rather than offered for reinstall.
- Progress callbacks now avoid updating destroyed installer activities, and the retained package filename is constrained to the generated update filename format.
- Installer instrumentation test sources exercise Overview, Package and Security panel navigation and key panel content.

Automated verification:
- Workflow [51842099334](https://github.com/PeareMichael/Syntax/actions/runs/51842099334) completed successfully on head `649258c620ef3f76ec870d0007a8a94cd69510b5`.
- The uploaded JVM XML reports were downloaded and inspected: **75 tests passed; 0 failures, 0 errors, 0 skipped** (47 address resolver, 6 tab selection, 8 update checker, 5 install-result classification, 9 signed-manifest tests).
- `compileDebugAndroidTestJavaWithJavac` also completed successfully, compiling the installer instrumentation test sources.
- This workflow does not assemble an APK, execute Android instrumentation tests, run an emulator, or validate on a physical device.
- An earlier run failed because the legacy-updater cleanup also removed the Clear Browsing Data method; that method was restored from the approved baseline, and the successful run above validates the corrected source.

Still outstanding: instrumented UI/runtime acceptance and full visual inspection remain unverified. Emulator testing is skipped by owner instruction; the owner will test a future APK personally after explicitly approving its build. PMS host integration remains separately blocked pending an actual host runtime and owner-approved compatibility decision. No approved deliverable APK or release has been produced in this current work.

## Latest UI and Android 15 layout checkpoint — 25 December 2026

Latest source head: `2a6c7d9871ad01e2f6c07a482322da03d98cc9b7` on `feature/installer-full-ui-milestone` (draft PR [#17](https://github.com/PeareMichael/Syntax/pull/17)).

- Extended the shared black/green theme with muted green control states, activated controls, subtle interaction highlights and matching hint colours across the app and alert dialogs.
- Added Android 11+ edge-to-edge system-bar and display-cutout inset handling to the Installer & Updates screen. This is important for the Android 15 / API 35 target device and keeps the header, scroll area and bottom controls clear of system UI.
- Preserved the approved browser layout and shared browser navigation/dialog behaviours.

Latest validation: [workflow run 51842395759](https://github.com/PeareMichael/Syntax/actions/runs/51842395759) completed successfully on this exact source head. The downloaded XML reports confirm **75 JVM tests passed, 0 failures, 0 errors, 0 skipped**. Android instrumentation test sources compiled successfully. The workflow does not assemble an APK or execute instrumentation tests. No APK build/sign/release, publication, merge or physical-phone test occurred.

The remaining acceptance work is owner-run visual and installer/update lifecycle testing on the Galaxy A14 after an explicitly approved APK build. Emulator instrumentation is intentionally not part of the acceptance plan. PMS host integration requires its own future host-readiness and explicit owner review; it is not automatically sequenced after this milestone.


## Installer lifecycle execution checkpoint — 25 December 2026

**Active branch:** `fix/installer-retained-state-lifecycle`  
**Latest observed head:** `81ae9bacce45dd203cc2558966415c7608811c71`  
**Review:** draft PR #19; open and unmerged.

### Implemented in this branch
- Persist verified pending-update URI, version metadata and SHA-256 before Activity UI callbacks.
- Validate retained package URI, canonical private-cache location, safe filename, file readability/size, digest, package identity, version and signer again before installer hand-off.
- Clear pending state by deleting only the exact trusted app-private FileProvider file; reject untrusted authorities and unsafe paths.
- Retain an in-flight `DownloadSession` across Activity configuration changes. The worker owns application context and manifest inputs, not Activity/View references; a weak Activity reference is reattached to the recreated Activity. A true Activity finish requests cancellation; a configuration change does not.
- Check cancellation after APK verification and before metadata persistence; if cancellation wins, discard only the exact new retained package and preserve previous pending state.
- Added instrumentation test `activeDownloadWorkerSurvivesActivityConfigurationRecreation`, which blocks a synthetic worker, recreates the Activity, verifies the same session/worker remains attached and uncancelled, and then checks completion reaches the session.

### Evidence and limitations
- Installer source blob: `6f5944b5cfaa0f1a5a4258b6bcca96500c508ed6`.
- Installer instrumentation test blob: `958e1df5e9e1dcec0a6e08af2e51773ade71ee16`.
- JVM policy coverage includes official HTTPS endpoints and redirect policy, signed-manifest parsing and tamper rejection, digest checks, strict version upgrades, package/version policy and installer outcome reconciliation.
- Instrumentation tests currently cover dashboard panels, persisted metadata/reopen recovery, in-flight worker continuity across Activity recreation, and exact trusted-file cleanup. They do not yet exercise the complete real DownloadManager network-failure/cancellation matrix on device.
- Historical Android 15 emulator run [#51856670491](https://github.com/PeareMichael/Syntax/actions/runs/51856670491) did not provide an executed instrumentation pass; its emulator step was cancelled during workflow cleanup. Emulator runs are now intentionally skipped under the owner's instruction.
- Physical Samsung Galaxy A14 / Android 15 validation remains outstanding. The retained non-configuration session is scoped to Activity configuration recreation; process-death continuity of an in-flight transfer is not claimed.

### Current estimated progress (not acceptance sign-off)
- A — recovery/map: 100%.
- B — installer/updater: 72%.
- C — full green-and-black UI: 38%.
- D — existing plugin framework: 55%.
- E — verification/acceptance: 30%.
- F — complete APK: 0% (gated on A–E acceptance and explicit approval).
- Overall estimated engineering progress: 46%.

The approved browser and Installer & Updates layouts remain locked. No merge, production signing, release, publication, deployment or physical installation is included.

## Cancellation race and owner-approved validation boundary — 25 December 2026

**Active branch:** `fix/installer-retained-state-lifecycle`  
**Current source/workflow head at checkpoint:** `d6fe06623a2baeb2b853af6125f6f1447ae593c8`  
**PR:** #19, open, draft and unmerged.

### Cancellation/persistence correction

- `InstallerActivity.DownloadSession` now serializes `requestCancel()` against the durable pending-update preference commit with one shared state lock.
- If cancellation acquires the lock first, the newly retained file is discarded and the previous pending URI/version/digest metadata is left unchanged.
- If persistence acquires the lock first, it marks the session finished before releasing the lock; later cancellation is rejected.
- Added instrumentation regression cases for cancellation-before-persistence (including preservation of previous pending metadata and deletion of only the new package) and rejection of cancellation after a completed commit.
- The new instrumentation cases are source-compiled, not executed. Emulator execution is intentionally skipped by the owner.

### Verified automated evidence

- Commit `d5898201f9ce3a2e6acf6c7ee9151fdc24d65934` added the race correction and regression cases.
- JVM/source validation workflow [51858392048](https://github.com/PeareMichael/Syntax/actions/runs/51858392048) completed successfully on that exact commit:
  - JVM unit-test task: passed.
  - Android instrumentation Java source compilation: passed.
  - No emulator test or APK assembly was part of this workflow.
- Workflow-only safeguard commit `d6fe06623a2baeb2b853af6125f6f1447ae593c8` removes the remaining `push` trigger from `.github/workflows/android-browser-build.yml`. The APK-validation workflow now has only `workflow_dispatch` as its trigger on this branch. The target branch's workflow definition was also changed to manual-only in commit `b5a5f990b38d0d30a2abd3d17a523e3fb6159ed2`.
- The personal-use signed-release workflow is also manual-dispatch-only. The JVM/source-check workflow may run on pushes; its declared Gradle tasks are unit tests and instrumentation-source compilation only, with no APK assembly or emulator/device execution.
- A subsequent no-emulator validation run [51858555738](https://github.com/PeareMichael/Syntax/actions/runs/51858555738) was started by the workflow-only push and was still running when this checkpoint was written. Its result must be read back before claiming success on the workflow-only head.

### Unrequested prior workflow run — transparent record

- Before the manual-only safeguard was in place on the PR target workflow definition, PR #19 triggered full workflow run [51858397154](https://github.com/PeareMichael/Syntax/actions/runs/51858397154).
- Its Android debug job completed APK assembly, debug-signature checks and artifact upload. Its Android 15 emulator job later failed because `adb` could not find `emulator-5554` and timed out waiting for the emulator to boot. The debug APK artifact from this unintended CI run is not an approved user deliverable.
- This was an unintended automatic workflow consequence, not an owner-approved build request. The resulting artifact is not being distributed or treated as the requested user-test APK. No release or publication occurred.
- The run is now completed with an overall failure due to the unavailable emulator. The current build and signed-release workflows have since been made manual-dispatch-only; no further build workflow was dispatched.
- The workflow trigger has since been made manual-only on both PR branch and target branch. No future build workflow is to be manually dispatched by the assistant without explicit operation-specific approval.

### Acceptance boundary

- Emulator tests: skipped by owner instruction; do not report as passed.
- Physical Samsung Galaxy A14 / Android 15 test: to be performed by the owner after approving a future APK build; no phone test is performed by the assistant.
- APK build/assembly, signing, release, publication, deployment and merge: require explicit owner approval. The assistant must not initiate them.
- The cancellation regression tests remain unexecuted runtime tests. Their source compilation is not equivalent to test execution.
- Browser and Installer & Updates layouts remain locked. This checkpoint does not constitute installer/UI milestone acceptance or overall SYNTAX completion.

## Retained-package status wording correction — 25 December 2026

- Source review found the Security and Package panels could describe a retained package as currently verified immediately after app restart, even though the installer correctly performs a fresh digest/package/signer verification immediately before Android hand-off.
- Updated the existing panel copy to distinguish **previously verified** retained state from the mandatory final recheck before installation. No layout, navigation, controls or verification policy changed.
- Updated the installer dashboard instrumentation source to assert the new Package and Security explanatory copy.
- Source commit: `6833802923cf060168f443dc57b9494b42dc3129`; test commit: `1591aaf831e8b69c46c2b5ae9a8932f97e12ff5d`.
- These UI/test source changes have not yet been executed. The owner-approved no-emulator boundary remains in force; compile-only validation is permitted, but no APK build or device/emulator test is authorised.

## Updater trust-anchor source cross-check — 25 December 2026

- Re-read `app/src/main/res/values/strings.xml`: `browser_update_public_key` is populated on the current branch.
- Compared the pinned public key byte-for-byte with `EXPECTED_UPDATE_PUBLIC_KEY` in the manual-only personal-release workflow; the values match.
- This corrects older checkpoint wording that described the updater public key as unconfigured.
- The corresponding private-key secret has **not** been exercised or verified in this work session. Its private/public match check is part of the manual signed-release workflow, which has not been dispatched. No key material was accessed or exposed.
- Signed-release validation remains gated by explicit owner approval because that workflow assembles and signs an APK. No claim is made that the release workflow or private-key match has passed on the current source.

## Current-source no-emulator validation and source review — 25 December 2026

### Run 51858675356 result

- Exact checked-out commit: `9c80b241e1b837ea74d2a60dd7a99ac9aa0a5bbe`.
- Final conclusion: **cancelled**, not passed.
- The JVM test step started and was itself marked cancelled. The instrumentation source-compilation step was skipped.
- The run was cancelled by later pushes to the same branch because the workflow uses same-ref concurrency with `cancel-in-progress: true`.
- This run does not validate the later UI-copy/test-assertion changes or the current head. Do not count it as successful evidence.

### Additional read-only installer source review

- Pending metadata persistence uses a synchronous SharedPreferences `commit()` and verifies URI authority, safe filename, canonical private-cache parent, readable nonempty file, size ceiling and exact FileProvider URI before storing.
- Retained-package hand-off rechecks the canonical cache file, exact FileProvider URI, SHA-256, package identity, version and installed signing certificate before opening Android's installer.
- Failed final verification clears the pending state and deletes only the exact trusted private package. Android cancellation or a failed installation outcome retains the verified package for retry.
- Startup recovery validates persisted metadata, installed version state and existence of the retained package; full digest/package/signer verification is intentionally repeated immediately before installation rather than trusting startup metadata.
- The source review did not run Android runtime tests and is not a substitute for them.

### Validation rerun

- A fresh push-triggered run of `.github/workflows/android-browser-unit-tests.yml` is being requested by this documentation-only checkpoint. That workflow contains only `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac`; it does not assemble APKs, run emulators or install to devices.
- The run's exact head and both task conclusions must be read back before reporting validation as passed.
- The APK build workflow and signed personal-release workflow remain manual-dispatch-only. Neither is being dispatched. PR #19 remains draft and unmerged.

### Follow-up run 51858730870

- Checked-out source commit: `b2eb5f02486d1f6491549eb4c2720792a78d4938`; current branch documentation has since advanced without changing app/test source.
- JVM unit tests: **passed**.
- Android instrumentation source compilation: **cancelled** before completion when the subsequent documentation-only push superseded the run under the branch's `cancel-in-progress: true` concurrency policy.
- Overall run: not a complete validation pass. This is partial evidence only.
- A final no-emulator validation run is being triggered after this checkpoint so it can run without a later branch push cancelling it. No APK build, emulator, device install or signing task is part of that workflow.



## Verified no-emulator validation and installer hardening — 25 December 2026

**Branch:** `fix/installer-retained-state-lifecycle`  
**Validated source head:** `c070a4aeab8ee2fb682590aee26593eee85f4d14`  
**PR:** #19 remains open, draft and unmerged.

### Exact validation evidence

- Earlier no-emulator run [51858864762, attempt 2](https://github.com/PeareMichael/Syntax/actions/runs/51858864762) completed successfully on exact commit `023305edd42d7301b4db53a92998331539067403`.
- Its JVM unit-test task passed and Android instrumentation test Java sources compiled successfully. The workflow did not assemble an APK, execute instrumentation tests, run an emulator or install to a device.
- The earlier instrumentation-source task failure on that run's first attempt was caused by Maven Central HTTP 429 (Too Many Requests) while resolving `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.7.1`. The retry succeeded; no source compiler defect was established by that failed attempt.
- Latest no-emulator run [51859392970](https://github.com/PeareMichael/Syntax/actions/runs/51859392970) completed successfully on exact head `c070a4aeab8ee2fb682590aee26593eee85f4d14`.
- On that exact head, JVM unit tests passed and Android instrumentation test source compilation passed. Android SDK platform setup and Gradle wrapper checksum verification also passed.
- These are compile/unit-test checks only. The instrumentation tests were not executed.

### Additional installer hardening

- Commit `a3795352946f8d8d9af858c28115fd8b7d7ba621` snapshots the previous pending-update metadata before attempting a synchronous SharedPreferences commit. If `commit()` returns false, it restores the previous URI/version/digest values so the current process does not continue exposing metadata for a newly discarded archive. Source read-back blob: `4385a2daa7adb0b4bdf29d43f6fd20da92ad7747`.
- Commit `c070a4aeab8ee2fb682590aee26593eee85f4d14` updates the installer instrumentation fixtures to snapshot and restore the original preference contents rather than clearing the entire installer preference file after each test. Test source read-back blob: `f7fa0bf3688df02e9118a409b2272df7fc304040`.
- The latest validation run above compiles the updated instrumentation test sources and runs the JVM suite. It does not execute those instrumentation cases.

### Current acceptance boundaries

- Emulator tests remain intentionally skipped by owner instruction.
- The assistant does not test on the owner's Galaxy A14. The owner will test a future APK personally after explicitly approving its build.
- APK build/assembly, signing, release, publication, deployment and merge remain approval-gated. Build and signed-release workflows remain manual-dispatch-only.
- Superseded status: unintended run [51858397154](https://github.com/PeareMichael/Syntax/actions/runs/51858397154) completed with failure. The debug job did assemble and upload an unapproved debug artifact; the emulator job failed because `emulator-5554` was unavailable. This artifact is not an approved deliverable and must not be represented as the owner's test APK.
- Installer runtime lifecycle acceptance, full visual/theme acceptance, browser regression acceptance and final PMS integration/contract reconciliation remain outstanding. Source presence and compile-only checks do not close those items.


## PMS contract and integration reconciliation — 25 December 2026

Read-only comparison of the current installer branch and the independent Device 2 branch:

- Installer branch head at review: `57aba0bfe9a2cd40f480284b3f2e38849f3f131d`.
- Device 2 branch head at review: `2c4652cd094d20b27883c9dc9d94df4a2ef6148b`.
- Device 2 closeout states PMS 0.1–0.6 source work is present on its branch, but its adapter remains fake/test-only: it does not download, hash, extract or install package bytes; enable/disable is metadata state; permission decisions are consent records, not OS-enforced sandbox grants; no plugin code/runtime is executed.
- The installer branch contains the draft contract descriptor `contracts/host-contract.json` at `0.1.0-draft`, host API `1.0.0`, capability catalogue `1.0.0-draft`, fixture set `0.1.0-draft`, and runtime `syntax-js-sandbox` marked `proposed-unverified`. Its application source tree does not contain Device 2's `PluginManagementActivity` or `plugin/` implementation.
- Device 2's status/handoff records also describe a separate immutable host-contract pin at `0.2.0-draft` / host API `1.1.0` with an additive default-deny diagnostics capability. This does not match the current installer branch's 0.1.0/1.0.0 descriptor. Version strings and protocol major alone do not establish compatibility.
- Required next step is a controlled, read-only field-by-field reconciliation of the exact immutable Device 2 pin, host descriptor, catalogue, schemas, fixtures and protocol semantics against the current host branch. Preserve Device 2's pin and baseline; do not silently copy or rewrite it. No cross-branch integration or merge is accepted by this note.
- Independent schema/fixture validation, hostile ZIP binary corpus generation, real package admission, publisher trust, isolated runtime, host broker enforcement and host-backed Device 2 installation tests remain unimplemented or unverified. No production PMS claim is made.

This is a source/documentation comparison only. No Device 2 files or branch were modified.


## Latest validation and acceptance source review — 25 December 2026

### Validation checkpoint

- Run [51859631524](https://github.com/PeareMichael/Syntax/actions/runs/51859631524), attempt 1, completed **successfully** on exact head `1a1a93c761c36e0ef94314a5edd0415f0123c326`.
- Exact job `unit-tests` completed successfully. Job log confirms `testDebugUnitTest` returned `BUILD SUCCESSFUL` and `compileDebugAndroidTestJavaWithJavac` returned `BUILD SUCCESSFUL`; the JVM test report upload and cleanup steps also completed successfully.
- This run does not report instrumentation test execution, emulator use or APK assembly.

### Browser regression source review

Read-back reviewed:
- `MainActivity.java` blob `e62a6ed70d4ce99d997ecb6902c65ea913b69aa6`.
- `BrowserEngineSmokeTest.java` blob `eef0d1814207c0e00cfb3326fec3292bd20900b4`.
- `BrowserPreferences`, address resolver, tab/session, bookmark, history, download and site-permission source/test surfaces from the branch tree.

The instrumentation source contains focused cases for:
- restricted WebView settings, local rendering and Activity resume;
- home-page preference persistence and unsafe-scheme rejection;
- bookmark create/list/edit/duplicate rejection/delete;
- per-origin site permission remember/revoke;
- signed update manifest and APK digest verification;
- download filename sanitization;
- tab-session persistence and selected-tab handling;
- history recording, listing, unsafe URL rejection and clearing;
- cancellation scoped to the owning tab.

These are authored instrumentation tests and compile successfully, but have not been executed. This is not browser runtime acceptance. No source defect was confirmed during this read-only pass; no speculative code change was made.

### Full UI/theme source review

- Browser source uses a black background, dark green surfaces, green controls and light-green text. The Android theme resources use the same black/green palette and theme dialogs consistently.
- Browser toolbar, tab controls, progress indicator, overflow menu and settings actions remain in the existing implementation.
- The existing installer and updates screen source remains the approved implementation; no layout or control changes were made during this review.
- Static source inspection cannot establish actual rendered appearance, touch targets, clipping, contrast, keyboard behaviour, scrolling or dialog layout on the target device. Full visual/UI acceptance remains open pending the owner's own later APK testing and any safe, non-emulator evidence route.

### PMS contract provenance correction and exact pin

The canonical Device 2 contract handoff is in the separate repository `PeareMichael/Syntax-plugin-foundation`, not the legacy same-repository branch copy:

- Device 2 work branch at review: `device-2/v0.7-host-integration-prep`.
- Current Device 2 branch head: `e62ae74d0068b0590676a0afb86e681fe7c97a49`.
- Immutable SYNTAX host source pin: `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f`.
- Device 2 pinned descriptor: `syntax.plugin-host 0.2.0-draft`, host API `1.1.0`, capability catalogue `1.1.0-draft`, fixture set `0.2.0-draft`.
- Device 2's descriptor adds default-deny `diagnostics.report.present` v1; its protocol defines a host-generated report whose report data is not returned to plugin code.
- Device 2's latest branch descriptor blob: `c51570073d5c203ca487093b20516d99e6742e97`; capability catalogue blob: `e19afc4901904523f428f039ab697fdc62e4c095`; fixture index blob: `6cd090451842b570551f11acedbfa0e1605712de`.
- The Device 2 handoff explicitly identifies real-host integration as blocked pending Device 1 host runtime, broker, installer, trust store and test-install route. Its fake transport and local package tools are not host integration evidence.

The current installer branch remains at contract `0.1.0-draft` / host API `1.0.0` / catalogue `1.0.0-draft` / fixture set `0.1.0-draft`, and does not implement a production plugin host. The legacy same-repository Device 2 branch `work/plugin-management-device-2` is a historical copy and must not be mistaken for the canonical external Device 2 source branch.

**Reconciliation decision:** retain both immutable baselines. Do not copy Device 2's draft descriptor, diagnostics capability, protocol or schemas into the host branch without an explicit compatibility review and a new immutable host pin. No cross-repository files or branches were modified. No runtime, dependency, package installer, publisher trust or plugin execution was added.

### Current acceptance boundaries

- Browser regression instrumentation: authored and source-compiled; execution outstanding.
- Installer instrumentation: authored and source-compiled; execution outstanding.
- Full visual/theme acceptance: source-reviewed; rendered acceptance outstanding.
- PMS contract reconciliation: provenance and version mismatch documented; host adoption/integration not approved and not implemented.
- Emulator tests remain skipped. The owner will test a future APK personally after explicitly approving its build.


## Final checkpoint after source review — 25 December 2026

### Current source branch validation

- [Run 51859852286](https://github.com/PeareMichael/Syntax/actions/runs/51859852286), attempt 1, completed successfully on exact source head `bf6f1b15178d20aa3fb042e66cd69471a349edf1`.
- The single `unit-tests` job succeeded. Its log shows `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac` both completed with `BUILD SUCCESSFUL`; report upload and cleanup completed.
- This workflow is deliberately no-emulator and no-APK-assembly. It validates JVM tests and instrumentation source compilation only.

### PMS immutable contract source validation

- The exact immutable Device 2 host source pin `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f` has a successful schema/fixture validation run: [SYNTAX run 51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008), exact SHA `293baa3555d3292b93427fbc203b01d3415c805f`.
- Its `schema-and-fixtures` job succeeded. Logs show the pinned contract/reference checks passed, including schema/fixture checks, transient hostile ZIP corpus generation, ZIP structural reference checks and package-shape/reference rejection checks.
- The workflow explicitly labels the checks as reference-only: it does not execute a production parser, extract/install a package, verify a real publisher signature, execute plugin code or prove Android runtime integration.
- Device 2's separate SDK branch run [51838186623](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51838186623) is a successful independent workstream run on SHA `af3503a0c4f1ade525f3635d0ae0ac1fb0a50890`; its own closeout evidence remains SDK/fake-transport-side, not real host integration.

### Unintended historical build run — final status

- Run [51858397154](https://github.com/PeareMichael/Syntax/actions/runs/51858397154), triggered before the manual-only workflow safeguard, is now completed with overall failure.
- The debug job did assemble APKs, run debug metadata/signature checks and upload an artifact. This was unintended and is not an approved APK deliverable.
- The emulator job failed because ADB repeatedly reported `emulator-5554` not found and timed out waiting for emulator boot. No instrumentation pass is claimed.
- Current build and signed-release workflow definitions remain manual-dispatch-only. No workflow dispatch was performed in this work.

### Review outcome and boundaries

- Installer source review: no additional confirmed defect was found in this read-only pass. The six focused installer instrumentation cases cover dashboard rendering, metadata persistence, Activity recreation, cancellation-before/after persistence and exact private-file cleanup; they compile but have not been executed.
- Browser source review: no additional confirmed defect was found. The browser instrumentation cases cover WebView settings/render/resume, homepage validation, bookmarks, site permissions, signed update manifest/digest, downloads, tabs and history; they compile but have not been executed.
- Theme source review confirms the black/dark-green/green palette is consistently applied in browser resources and source. Actual rendered visual acceptance remains open.
- PMS contract/reference validation passes on the immutable 0.2.0 draft pin, but the current host branch remains on 0.1.0 draft and has no production plugin host. Do not silently adopt the newer pin or claim integration.
- No code defect was sufficiently confirmed to justify a speculative source change in this review. Existing approved browser and installer layouts remain unchanged.
- Emulator tests remain skipped. The owner will test the APK personally after explicitly approving its build. No new APK build, signing, release, publication, deployment or merge is authorised.


## Confirmed retained-cache cleanup defect and correction — 25 December 2026

A source-level lifecycle defect was confirmed: the seven-day cleanup previously deleted every expired file in the verified-update directory without checking whether an expired archive was still referenced by the pending-update preference. This could leave the installer metadata pointing to a missing package after the user had retained an update for more than seven days.

### Correction

Commit `c2aa7369a58d5573dec172cd8c0b08604c65d346`:

- Centralizes the pending preference-file and URI-key constants between the installer and updater.
- Resolves the current pending archive from the application-scoped preference, then validates its content URI authority, safe filename, canonical private-cache parent and exact FileProvider URI.
- Excludes that exact pending archive from age-based cleanup.
- Restricts cleanup to expired files matching the verified-update filename pattern.
- Leaves unrelated cache files untouched and fails closed when a candidate cannot be canonicalized.
- Adds instrumentation regression test `expiredCacheCleanupPreservesCurrentPendingPackage`, which creates an expired pending archive, an expired stale update archive and an unrelated cache file, then asserts that only the stale update archive is removed.

Read-back verified:
- `BrowserUpdateInstaller.java`: blob `8494e4c9fa215c88c760db4b9808ae384d926652`.
- `InstallerActivity.java`: blob `797c3aed17256d80667f0805626bb5915e00d986`.
- `InstallerActivityTest.java`: blob `948eb5a7538afe4cf17c5f07d2c9650ac300e549`.

### Validation

- [Run 51860141779](https://github.com/PeareMichael/Syntax/actions/runs/51860141779), attempt 1, completed successfully on exact commit `c2aa7369a58d5573dec172cd8c0b08604c65d346`.
- Job logs confirm `testDebugUnitTest` completed with `BUILD SUCCESSFUL` and `compileDebugAndroidTestJavaWithJavac` completed with `BUILD SUCCESSFUL`. Report upload and cleanup passed.
- The new regression test is instrumentation source only. It was compiled, not executed. Emulator testing remains skipped.
- No APK assembly, signing, release, publication, deployment or merge was performed.

This correction supersedes the earlier source-review statement that no further confirmed installer defect had been found. The cleanup defect is corrected in source and compile-validated; runtime acceptance remains open.


## Latest verified checkpoint — 25 December 2026

- [Run 51860272442](https://github.com/PeareMichael/Syntax/actions/runs/51860272442) completed successfully against the exact source SHA `8e3476427a4455e37d9fa5650b9ee23ba28ae7a1`.
- The sole `unit-tests` job succeeded. Its log confirms `testDebugUnitTest` completed with `BUILD SUCCESSFUL`, followed by `compileDebugAndroidTestJavaWithJavac` with `BUILD SUCCESSFUL`.
- This workflow installs the Android SDK platform only. It does not assemble an APK, start an emulator or execute instrumentation tests.
- Read-only browser source acceptance reviewed WebView restrictions, mixed-content handling, safe browsing, third-party cookies, non-standard scheme blocking, per-origin HTTPS media/location prompts, Android runtime permission gating, pending chooser/permission cancellation, renderer recovery and WebView teardown. No additional confirmed defect was found in this pass.
- Theme source review confirmed the shared dark app/dialog theme and black, dark-surface, green, light-text and muted-text resources. Visual rendering remains unverified.
- PMS source reconciliation remains as stated above: the immutable Device 2 0.2.0/API 1.1.0 contract pin is not interchangeable with the reviewed host 0.1.0/API 1.0.0 draft. Device 2's closeout explicitly says real host integration is blocked pending Device 1 host entrypoint, bridge, capability enforcement, session/lifecycle, trust/admission and approved test-install evidence.
- No further source change was justified by this read-only review. The previous confirmed retained-cache cleanup defect remains fixed in commit `c2aa7369a58d5573dec172cd8c0b08604c65d346`; its regression test compiled in run 51860141779.
- PR #19 remains open, draft and unmerged. No APK build/sign/release, publication, deployment, emulator test or phone test was performed.


## Live GitHub recovery and final acceptance reconciliation — 25 December 2026

### Exact branch and CI read-back

- Active branch: `fix/installer-retained-state-lifecycle`.
- Prior verified checkpoint: `64fbf9595fe5a8c80c9a060daab0de7b03b4b5f9`; subsequent source fix/test commits are `e747952f4bb47259b5cdc6f02171eaa081ed9b89` and `3e5d3f2d4a62187431106d9e99affab641457a18`. The latest documentation-only read-back follows those source commits.
- PR #19: open, draft, unmerged; head SHA matches the branch.
- Latest validation: [run 51860601847](https://github.com/PeareMichael/Syntax/actions/runs/51860601847), completed successfully on exact SHA `08a1cb6c7895fcf8c421a67d30b4ff8cae128acc`.
- Its only job, `unit-tests`, completed successfully. Read-back job steps and logs confirm:
  - `testDebugUnitTest`: `BUILD SUCCESSFUL in 12s`.
  - `compileDebugAndroidTestJavaWithJavac`: `BUILD SUCCESSFUL in 9s`.
  - SDK platform setup, Gradle wrapper checksum, report upload and cleanup also succeeded.
- This workflow runs JVM unit tests and compiles instrumentation Java sources only. It does not assemble an APK, execute instrumentation tests, start an emulator or install to a device.
- Documentation checkpoint [run 51860990832](https://github.com/PeareMichael/Syntax/actions/runs/51860990832) also completed successfully on exact SHA `64fbf9595fe5a8c80c9a060daab0de7b03b4b5f9`; its job logs confirm `testDebugUnitTest` (`BUILD SUCCESSFUL in 18s`) and `compileDebugAndroidTestJavaWithJavac` (`BUILD SUCCESSFUL in 13s`).
- The previous exact-source validation run [51860272442](https://github.com/PeareMichael/Syntax/actions/runs/51860272442) remains successful on SHA `8e3476427a4455e37d9fa5650b9ee23ba28ae7a1`.

### Installer lifecycle source acceptance

Read-back confirms the installer implementation and regression source remain at:
- `InstallerActivity.java`: blob `797c3aed17256d80667f0805626bb5915e00d986`.
- `BrowserUpdateInstaller.java`: blob `8494e4c9fa215c88c760db4b9808ae384d926652`.
- `InstallerActivityTest.java`: blob `948eb5a7538afe4cf17c5f07d2c9650ac300e549`.

The six installer instrumentation cases cover dashboard panels, retained metadata recovery, configuration recreation during download, cancellation before/after persistence, trusted private-file deletion and preservation of the exact pending archive during expired-cache cleanup. Their source compiles; none has been executed. No additional confirmed lifecycle defect was established by this pass.

### Browser regression and full UI/theme acceptance

- Read-back confirms the browser Activity source remains unchanged from the PR base in this branch's diff; the current source review also rechecked per-origin HTTPS permission gating, media/location runtime permission handling, tab-scoped cancellation, renderer recovery and WebView teardown.
- Browser instrumentation cases cover restricted WebView settings/local rendering, homepage validation, bookmarks, remembered site permissions, signed update manifest and APK digest, download filename validation, tab session persistence, history and owning-tab permission cancellation. They are source-compiled only, not executed.
- The existing browser layout and existing Installer & Updates layout remain the approved layouts. No layout redesign or rearrangement is included in this checkpoint.
- Source resources retain the black/dark-green/green palette, light text and shared dark dialog theme. Static source review cannot prove rendered spacing, clipping, touch targets, contrast, scrolling, dialogs or accessibility. Full rendered UI/theme acceptance therefore remains OPEN for later owner-run device validation.
- No new UI change is justified without rendered evidence; both layouts are preserved as-is.

### PMS contract reconciliation — exact immutable baselines

The current host branch and Device 2's immutable contract snapshot are different draft baselines and must not be silently combined.

**Current SYNTAX host branch** (`fix/installer-retained-state-lifecycle`; contract files re-read on the active branch):
- Descriptor: `syntax.plugin-host 0.1.0-draft`, host API `1.0.0`, catalogue `1.0.0-draft`, fixture set `0.1.0-draft`.
- Read-back blobs: descriptor `7bd84c02b187a9d630e8c868b68c4be8d67f4e85`; catalogue `801743cb9babc85a8eec833cae999f2653a77db6`; fixture index `840aae923e803414c646d816b297f389c0cb13a6`.
- Catalogue has three default-deny capabilities: `ui.panel.present`, `storage.private`, `health.summary.read`.
- Fixture index declares 42 hostile-archive rejection cases and no persisted binary corpus.

**Canonical Device 2 pin** (authority source `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f`; Device 2 working branch `PeareMichael/Syntax-plugin-foundation@e62ae74d0068b0590676a0afb86e681fe7c97a49`):
- Descriptor: `syntax.plugin-host 0.2.0-draft`, host API `1.1.0`, catalogue `1.1.0-draft`, fixture set `0.2.0-draft`.
- Device 2's copied descriptor/catalogue/fixture-index blobs are `c51570073d5c203ca487093b20516d99e6742e97`, `e19afc4901904523f428f039ab697fdc62e4c095`, and `6cd090451842b570551f11acedbfa0e1605712de`; these match the corresponding files read directly from the immutable host source pin.
- The catalogue adds `diagnostics.report.present` v1, still default-deny. Its report is host-generated and privacy-filtered; report data is not returned to plugin code and copy/export remain user-initiated host actions.
- Fixture index declares 44 hostile-archive rejection cases, additional diagnostics protocol/lifecycle fixtures, and reference-vector metadata. Its binary hostile ZIP corpus is generated ephemerally in CI, not persisted.

**Reconciliation outcome:** the version, host API, capability catalogue and fixture-set versions differ; Device 2's additive diagnostics capability and expanded fixture set are not present in the active host branch. Matching protocol major `syntax.plugin/1` and shared schema paths do not establish compatibility. Retain both immutable baselines. Do not copy, re-pin, migrate or implement an adapter without a separately reviewed compatibility decision and new immutable host pin.

The exact Device 2 pin's schema/fixture reference checks passed in [run 51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008). That evidence is contract/reference validation only. Device 2's handoff still blocks real host integration pending Device 1's actual entrypoint/runtime, bridge, host-side capability enforcement, session/lifecycle semantics, trust/package admission and approved host-backed test-install route. No production PMS host, broker, publisher trust or package admission is claimed.

### Workflow and owner boundaries rechecked

- `.github/workflows/android-browser-build.yml` and `.github/workflows/android-browser-personal-release.yml` each declare only `workflow_dispatch`; neither was dispatched.
- The no-emulator unit-test workflow is the only workflow run for this checkpoint.
- Emulator tests remain skipped. The assistant does not test on the owner's phone; owner-run Galaxy A14 validation remains pending a future APK build explicitly approved by the owner.
- No APK build/assembly, signing, release, publication, deployment or merge was performed in this checkpoint. PR #19 remains draft and unmerged.


## PMS / Device 1 runtime branch recheck — 25 December 2026

A fresh live branch inventory found three separate experimental Device 1 plugin-runtime work branches. These were absent from the earlier narrow host-implementation audit. They are important new source evidence, but none is an accepted/merged production host baseline or an approved Device 2 integration target.

### Experimental runtime/broker branch

- Branch: `work/syntax-android-plugin-runtime`.
- Exact head: `0704369dd1e85d518f09ed9cbe881abf4316c30c`.
- CI: [run 51847118771](https://github.com/PeareMichael/Syntax/actions/runs/51847118771) passed JVM unit tests and Android instrumentation-source compilation.
- Source includes AndroidX JavaScriptSandbox adapter, broker, runtime manager, app-private plugin storage and runtime tests.
- Its accompanying implementation record says the production package verifier/publisher trust, real manager/UI wiring, CPU deadline/backpressure and device proof remain absent; default admission fails closed. It remains draft contract 0.1.0 / host API 1.0.0, not Device 2's pinned 0.2.0 / API 1.1.0.

### Diagnostics host runtime branch

- Branch: `work/diagnostics-host-runtime-v0.1`.
- Exact head: `4bd2414f9b4e90d4ccfb4d9887c8e91ce3c19edf`.
- CI: [run 51846328488](https://github.com/PeareMichael/Syntax/actions/runs/51846328488) passed JVM unit tests and Android instrumentation-source compilation.
- Source adds a broker/lifecycle composition root, AndroidX runtime adapter, host-service interfaces and private storage. The implementation record explicitly says package trust/admission is still absent and the default verifier rejects activation. The composition root is not wired into `MainActivity` or a persistent host service; panel and health implementations are injected interfaces. CPU deadlines, backpressure, process-death recovery and Android runtime proof remain open.
- The branch is a separate work branch, not an accepted integration into the active browser/installer baseline.

### Runtime-isolation / trust experiment

- Branch: `work/syntax-android-plugin-runtime-isolation-v0.1`.
- Exact head: `4d5418d3396d4af262e357fc8ae64704ef1399f5`.
- CI: [run 51850719066](https://github.com/PeareMichael/Syntax/actions/runs/51850719066) failed during JVM test compilation. The compiler reports unresolved `Base64` symbols in `LocalPublisherTrustStore.java:124`; instrumentation-source compilation was skipped.
- This branch adds standalone ZIP admission, a local publisher-key trust store, durable verified-package provenance and runtime re-admission checks. Its security review still records no concrete archive provider or foreground consent UI, no trust-store owner/provisioning UI, no production wiring of the verified admission path, and no integration with `PluginManagementActivity` / `MainActivity`. The default host composition continues to deny activation.
- The compile failure is confirmed branch evidence, not a defect in the active browser/installer branch. It is not silently cherry-picked or treated as an accepted fix.

### PMS reconciliation decision

- Live Device 1 repository inventory contains these `work/*runtime*` branches, but no corresponding open runtime integration PR was found. The active browser/installer branch does not contain these runtime files.
- The runtime/broker experiments therefore update the evidence from “no runtime source exists” to “experimental runtime/broker source exists on separate work branches; trust, UI/lifecycle integration, accepted contract compatibility and device-backed acceptance remain incomplete.”
- Device 2's immutable contract pin remains `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f`, contract `0.2.0-draft`, host API `1.1.0`, capability catalogue `1.1.0-draft`, fixture set `0.2.0-draft`, including default-deny `diagnostics.report.present`.
- The reviewed runtime branches use the older `0.1.0-draft` / API `1.0.0` host contract and do not establish the Device 2 diagnostics extension. No immutable pin, copied schema, capability catalogue or fixture was changed.
- Device 2's 25 December recheck record was written against a 23-branch inventory and states that no runtime-named branch was present. The current live inventory is larger and includes the branches above; that branch-inventory sentence is now stale. Its core decision remains valid: no concrete accepted host API, trusted test-install route or host-backed lifecycle evidence is available.
- Keep Device 2 adapter integration BLOCKED. Next valid dependency is a reviewed Device 1 integration branch/PR that wires package admission/trust, explicit consent, host manager/lifecycle and the selected contract pin, followed by executable host-backed tests and supported-device proof. Do not bind Device 2 to the experimental `send/subscribe` proposal or infer production readiness from source compilation.

### Active baseline remains unchanged

No experimental runtime code was copied into `fix/installer-retained-state-lifecycle`. The browser and Installer & Updates layouts remain unchanged. This reconciliation is evidence/documentation only; it does not approve a new runtime dependency, signing/trust operation, APK build, package installation, release, merge or deployment.


## Additional installer cleanup fail-closed correction — 25 December 2026

A further source review identified a distinction the previous cleanup implementation did not enforce: absent pending-update metadata and present-but-invalid/unresolvable metadata were both represented by a null retained archive. The cleanup loop could consequently proceed to delete expired candidate archives when pending metadata existed but could not be trusted.

The cleanup now checks whether the pending URI metadata key exists independently of resolving its value. If metadata is present but the exact retained archive cannot be validated and resolved, cleanup returns without deleting any candidate. Normal orphan cleanup remains available when no pending metadata key exists.

Regression coverage:
- `expiredCacheCleanupFailsClosedWhenPendingMetadataIsInvalid` supplies a pending content URI with an untrusted authority, ages a candidate archive beyond the cleanup threshold, invokes cleanup, and asserts the candidate remains.
- The test snapshots/restores the complete installer preference map and deletes its temporary archive in `finally`.

Exact commits and read-back:
- Source fix commit: `e747952f4bb47259b5cdc6f02171eaa081ed9b89`; source blob `db934eb6ce3d7a85afce3bc65843afd5097415e7`.
- Regression test commit / combined branch HEAD: `3e5d3f2d4a62187431106d9e99affab641457a18`; test blob `32fd1c0a7d9efba16db25efb48eb67c8db63cf12`.
- No-emulator validation [run 51861500409](https://github.com/PeareMichael/Syntax/actions/runs/51861500409) completed successfully on exact HEAD `3e5d3f2d4a62187431106d9e99affab641457a18`. The JVM unit-test task and instrumentation Java source compilation both completed successfully. This did not execute instrumentation tests, assemble an APK, start an emulator or install to a device.

This is a cache lifecycle safety correction only. Both approved layouts and the black-and-green UI/theme resources remain untouched. PMS host integration remains blocked on the separately documented upstream host and contract reconciliation. Build/release workflows remain manual-only; no build, signing, release, publication, deployment, device test or merge was performed.


## Additional source-acceptance pass — 25 December 2026

### Live branch and PR recovery

- Source-review checkpoint: `fix/installer-retained-state-lifecycle` at `8855657dfffd9c68e212ecc5ce2f9e59fccd3498`. The acceptance record was committed as `a11a2e517105b6fc297e1af8dcab9bec49efab43` and read-back verified at blob `2e0ace6fc947c59b2f59fed62537affe05ec8b72`.
- PR #19 remains open, draft and unmerged; its head SHA matches the active branch.
- PR changed-file inventory remains limited to the two workflow files, installer source/test files and this milestone document. No layout XML or browser UI layout file is changed by this PR.

### Installer lifecycle review

- Re-read `BrowserUpdateInstaller.java` (blob `db934eb6ce3d7a85afce3bc65843afd5097415e7`), `InstallerActivity.java` (blob `797c3aed17256d80667f0805626bb5915e00d986`) and `InstallerActivityTest.java` (blob `32fd1c0a7d9efba16db25efb48eb67c8db63cf12`) from the live branch.
- Reviewed download manifest validation, DownloadManager completion/failure/timeout/cancellation, APK size bounds, private-cache copy and digest verification, package/version/signer checks, retained FileProvider URI validation, synchronous preference persistence and rollback, Activity configuration retention, cancellation-vs-persistence locking, exact-file deletion and fail-closed expired-cache cleanup.
- Rechecked the focused regression cases for retained metadata recovery, configuration recreation, cancellation before/after persistence, trusted-vs-untrusted URI deletion, invalid pending metadata fail-closed cleanup and preservation of the exact pending archive.
- No additional confirmed defect was established in this source pass. No speculative source change or extra dependency was introduced.

### Workflow and validation boundaries

- The no-emulator unit-test workflow remains limited to `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac`; it does not assemble APKs or execute instrumentation tests.
- Latest branch-head validation remains [run 51861903386](https://github.com/PeareMichael/Syntax/actions/runs/51861903386), successful on exact HEAD `8855657dfffd9c68e212ecc5ce2f9e59fccd3498`.
- Build and signed-release workflows were re-read and both expose only `workflow_dispatch`. Neither was dispatched. The APK-assembly and signing steps remain behind those manual workflows and were not run.
- Emulator tests remain skipped. No phone testing was performed; owner-run Galaxy A14 validation remains pending a future APK build explicitly approved by the owner.
- Both owner-approved layouts remain unchanged. Rendered visual/accessibility acceptance remains open because no emulator or device test was performed.
- PMS / Device 2 integration remains blocked: no accepted Device 1 host integration resolving trust/admission, consent, manager/lifecycle wiring and the immutable contract mismatch was found. Experimental runtime branches remain separate evidence, not an accepted host baseline.
- No APK build/assembly, signing, release, publication, deployment, merge or device test was performed.

## Fast Execution source-acceptance continuation — 25 December 2026

### Live GitHub recovery

- Repository: `PeareMichael/Syntax`.
- Active PR branch: `fix/installer-retained-state-lifecycle`.
- Live PR #19 head at review start: `ac0a26e989e16f918f76b9eedb14a1fb5d0bd96e`; PR remains open, draft and unmerged.
- The supplied prior checkpoint `8855657dfffd9c68e212ecc5ce2f9e59fccd3498` is an ancestor of the live head. GitHub comparison reports exactly two commits ahead and zero behind; the intervening changes are documentation-only.
- The latest PR changed-file inventory remains six paths: the two workflow definitions, installer source and instrumentation test files, and this milestone document. No browser layout or installer layout resource is part of the PR diff.

### Source acceptance review

- Re-read the current-branch versions of `InstallerActivity.java`, `BrowserUpdateInstaller.java`, `BrowserUpdateChecker.java`, `BrowserUpdateManifest.java` and `InstallerActivityTest.java`.
- Reviewed DownloadManager completion/failure/timeout/cancellation, downloaded-file size limits, private-cache copying, digest and APK identity/signer verification, retained FileProvider URI checks, synchronous pending metadata persistence and rollback, Activity configuration retention, cancellation/persistence locking, cleanup fail-closed behaviour and focused regression coverage.
- Rechecked the existing test coverage for retained-state recovery, cancellation before and after persistence, trusted/untrusted URI deletion, invalid pending metadata and preservation of the current pending archive.
- No additional reproducible source defect was established in this pass. No speculative production change or new dependency was introduced.

### Current acceptance boundaries

- The last recorded successful no-emulator validation remains [run 51861903386](https://github.com/PeareMichael/Syntax/actions/runs/51861903386), on exact source/documentation checkpoint `8855657dfffd9c68e212ecc5ce2f9e59fccd3498`. Later commits up to the live PR head at review start change documentation only; they do not change the validated source or instrumentation test files.
- JVM unit tests and Android instrumentation Java source compilation are the recorded tasks. Instrumentation tests are not executed.
- Both approved layouts remain unchanged. Visual rendering/accessibility acceptance remains pending owner-run validation.
- PMS Device 2 integration remains blocked until an accepted host integration resolves publisher trust/admission, explicit consent, host manager/lifecycle wiring and the immutable contract mismatch. Experimental runtime branches do not satisfy this gate.
- Emulator tests remain skipped. The owner will personally test a future APK after explicitly approving its build.
- Build and signed-release workflows remain manual-dispatch-only. No APK build/assembly, signing, release, publication, deployment, emulator/phone test or merge was performed.


## Installer dashboard initial-state acceptance — 25 December 2026

- Dashboard acceptance instrumentation source was added in commit `d615898ee598a523a86ff7b8afcc41259b840f28` (`test(installer): cover dashboard initial action states`), on branch `fix/installer-retained-state-lifecycle`.
- Exact-source validation workflow [51867349084](https://github.com/PeareMichael/Syntax/actions/runs/51867349084) completed successfully on that exact commit SHA.
- Job `unit-tests` (ID `160356056898`) completed with success. The job log independently confirms:
  - `./gradlew --no-daemon --stacktrace testDebugUnitTest` — `BUILD SUCCESSFUL in 19s`.
  - `./gradlew --no-daemon --stacktrace compileDebugAndroidTestJavaWithJavac` — `BUILD SUCCESSFUL in 14s`.
- The instrumentation source includes assertions for idle update discovery, disabled download/install/retry actions until their prerequisites exist, hidden cancellation while idle, and an accessible return-to-browser control. It restores the original installer preferences after the test.
- This workflow compiles the instrumentation source only; it does not execute the instrumentation test. Dashboard runtime acceptance remains pending a later user-run phone test.
- No emulator test, APK assembly/build, signing, release, publication, deployment or merge was performed. Download/install and personal-device checks remain grouped at the end of the acceptance sequence and require the owner's explicit APK-build approval.


## Installer dashboard accessibility source acceptance — 26 December 2026

- Recovered the live branch and PR #19 before continuing. Active branch: `fix/installer-retained-state-lifecycle`; PR remains open, draft and unmerged.
- Source commit `a268fa96c487e4e3020ed702e26fb2789db1b235` (`fix(accessibility): label installer progress and tab state`) adds an accessible description to the download progress indicator, polite live-region announcements for changing download status, and selected/unselected accessibility descriptions plus selected state for the Overview, Package and Security tabs.
- The source changes preserve the existing Installer & Updates structure, panel order, control inventory and approved layout. No layout resource or browser screen was changed.
- Regression instrumentation source was extended in commit `b8eb036701c54c03f0709702a38d69bb4cc4a199` (`test(installer): cover accessible progress and tab state`). It checks the progress description and idle visibility, polite live-region presence, initial tab selected states, and selected-state announcement after switching to Package.
- Exact-source validation [run 51867854478](https://github.com/PeareMichael/Syntax/actions/runs/51867854478) completed successfully on commit `b8eb036701c54c03f0709702a38d69bb4cc4a199`. Job `unit-tests` (ID `160357659408`) completed successfully; logs confirm:
  - `./gradlew --no-daemon --stacktrace testDebugUnitTest` — `BUILD SUCCESSFUL in 15s`.
  - `./gradlew --no-daemon --stacktrace compileDebugAndroidTestJavaWithJavac` — `BUILD SUCCESSFUL in 11s`.
- The preceding source-only accessibility commit `a268fa96c487e4e3020ed702e26fb2789db1b235` also passed [run 51867699498](https://github.com/PeareMichael/Syntax/actions/runs/51867699498), with JVM tests and instrumentation-source compilation successful.
- These workflows compile instrumentation source but do not execute it. They do not prove rendered layout, touch target size, contrast, clipping, scrolling, screen-reader behaviour, dialogs or menu presentation.
- Rendered UI/accessibility acceptance therefore remains OPEN for the final owner-run phone validation. Emulator tests remain prohibited by owner instruction; no APK was assembled or signed, no download/install test was run, and no merge/release/publication/deployment occurred.
- Download, installation and personal-device checks remain grouped at the very end, after explicit APK-build approval.


## Source-only browser and installer UI/accessibility review — 26 December 2026

- Re-read the active-branch browser screen source, installer screen source, shared app/dialog theme and palette after the installer progress/tab accessibility change.
- Confirmed the browser's address field, overflow control, tabs/new-tab controls, page progress indicator and custom overflow actions have accessible text/descriptions; the shared dark dialog theme applies the green accent, light primary text and muted secondary text.
- Confirmed the installer return-to-browser control is described, progress has an accessible description and polite status live region, and Overview/Package/Security tabs expose their selected state.
- Source-level touch-target observation for final device acceptance: several existing controls have explicit 42dp or 44dp bounds (including installer tabs/cancel, browser menu/tab controls, overflow actions and some settings actions), while primary installer actions are 48dp. Do not silently resize or rearrange these controls because the approved layouts are locked. Record physical usability and accessibility impact during the final owner-run device check; any layout/dimension change requires a separate explicit approval.
- No confirmed colour/theme resource defect was established from source inspection. Static values cannot prove actual rendered contrast, scaling, clipping, dialog appearance, scrolling, screen-reader order or touch usability.
- No source/layout change was made during this pass. The existing browser and Installer & Updates layouts remain untouched. Final rendered UI/accessibility acceptance remains pending the owner's phone validation at the end of the sequence; emulator testing remains skipped.


## Detailed milestone progress estimate — 26 December 2026

This estimate supersedes the earlier 46% checkpoint above and the prior 66% judgement estimate. Percentages are engineering-progress estimates, not acceptance sign-off or a claim that runtime/device checks have passed. The former 66% overall figure was not reproducible from the listed subcomponents. This refresh calculates each core Device 1 milestone workstream as the arithmetic mean of its listed subcomponents, then takes an unweighted mean of the five core workstream averages. The PMS workstream is a separate Device 2 / host-contract coordination track and is excluded from the SYNTAX 0.2.3 core milestone percentage.

- Overall SYNTAX 0.2.3 core milestone: **71% recalculated** (unweighted mean of the five core workstream averages; 71.4% using the displayed rounded averages, approximately 71.45% using unrounded component means, before rounding).

### Installer and updater — 84% recalculated mean (previous estimate: 83%)
- Installer dashboard: 95%.
- Overview panel: 90%.
- Package panel: 90%.
- Security panel: 90%.
- Update discovery: 80%.
- Download and verification: 90%.
- Progress reporting: 85%.
- Cancellation: 85%.
- Retained-package recovery: 85%.
- Activity recreation: 85%.
- Installer lifecycle acceptance: 45%.

### Full black-and-green UI — 65% recalculated mean
- Main theme foundation: 90%.
- Shared colours and controls: 85%.
- Installer theme: 85%.
- Browser theme: 75%.
- Settings: 55%.
- Downloads: 55%.
- Bookmarks and history: 55%.
- Privacy: 50%.
- Dialogs: 80%.
- Full visual acceptance: 20%.

### Browser preservation — 90% recalculated mean
- Existing browser layout: 100%.
- Navigation preservation: 100%.
- Tabs and controls: 95%.
- Browser settings: 90%.
- WebView security review: 80%.
- Regression acceptance: 75%.

### Separate PMS coordination workstream — 69% recalculated mean (excluded from the core SYNTAX 0.2.3 percentage)
- PMS source implementation: 100%.
- Management interface: 90%.
- Permission management: 90%.
- Lifecycle management: 90%.
- Browser integration: 90%.
- Combined regression testing: 90%.
- Production package installation: 0%.
- Production plugin execution: 0%.

### Automated verification — 97% recalculated mean (previous estimate: 93%)
- JVM unit tests: 100%.
- Installer regression coverage: 96%.
- PMS regression coverage: 100%.
- Browser regression coverage: 90%.
- Android instrumentation source compilation: 100%.
- Instrumentation execution: 0% (emulator execution is prohibited; owner-run device validation is retained for the end).
- Physical-device acceptance: 0%.

### Final acceptance and delivery — 21% recalculated mean (previous estimate: 10%)
- Source implementation: 90%.
- Combined acceptance: 40%.
- Full visual inspection: 20%.
- Installer runtime acceptance: 0%.
- APK preparation: 0%.
- Owner phone testing: 0%.
- Final milestone sign-off: 0%.


Calculation details: Installer/updater = 920 ÷ 11 = 83.64% → 84%; UI = 650 ÷ 10 = 65%; browser = 540 ÷ 6 = 90%; automated verification = 486 ÷ 5 = 97.2% → 97%; final acceptance/delivery = 150 ÷ 7 = 21.43% → 21%. The separate PMS coordination average is 550 ÷ 8 = 68.75% → 69% and is excluded from the core milestone calculation. The core overall is the equal-weight mean of the five core workstream averages: (84 + 65 + 90 + 97 + 21) ÷ 5 = 71.4% using displayed rounded values; using the unrounded component means gives approximately 71.45%, which rounds to 71%. It is not effort-weighted, and automated verification and final acceptance overlap conceptually. Instrumentation execution and physical-device acceptance remain 0%; they are not inferred from source compilation. Treat 71% as an indicative engineering-progress estimate, not release readiness or milestone acceptance.

The accessibility source changes and their successful no-emulator CI runs are recorded above. The browser source patch raised several existing touch targets from 42dp/44dp/46dp to 48dp (including the address-row menu, tab controls, overflow-menu rows and Settings actions); it retained the existing screen structure, control order, labels and actions. This is a bounded touch-target sizing adjustment, not a redesign. Download, installation, rendered UI and owner phone checks remain grouped at the very end. APK assembly/signing, merge, release, publication and deployment remain approval-gated.


## Secondary browser surfaces source-only theme review — 26 December 2026

- Re-read the active-branch `MainActivity.java` and shared `colors.xml` / `styles.xml` resources.
- Reviewed the existing overflow menu, Settings, Browser Privacy, remembered site permissions, Downloads, Bookmarks and History surfaces, including empty states and item/action dialogs.
- These surfaces use the shared `AppTheme` / `SyntaxAlertDialogTheme`; the app palette supplies the black background, dark surface, green accent, light primary text and muted secondary text. The existing custom menu/settings buttons use the same green-on-dark control treatment.
- Confirmed the existing feature entry points and actions are present in source. No missing action or reproducible functional defect was established in this bounded pass.
- The earlier 42dp/44dp touch-target observation is partially superseded by the later browser source patch: address/menu, tab, overflow-row and Settings actions were increased to 48dp. The existing screen hierarchy, control order, labels and actions were retained. Any other controls not covered by those changes still require source inventory and device acceptance; do not make further layout changes without separate approval.
- This is static source inspection only. It cannot establish rendered contrast, clipping, scrolling, dialog sizing, scaling, screen-reader order or real touch usability. Those remain part of final device acceptance.
- The bounded source change altered selected control dimensions but did not redesign or rearrange either approved layout. Emulator testing remains skipped and owner phone validation stays at the end of the checklist.

## Browser tab-session invalid-entry recovery correction — 26 December 2026

- Source review found that BrowserTabSessionStore.save() stopped scanning input after the first eight list positions, rather than after collecting eight valid HTTP(S) URLs. Invalid entries near the beginning could therefore cause later valid tabs to be discarded.
- Corrected the loop to continue scanning until the valid-tab limit is reached or the input is exhausted.
- Source commit: d17edb3a96f5bfe942fe72a93b2e8b1dab86d03a.
- Added instrumentation regression saveContinuesPastInvalidEntriesUntilMaximumValidTabCount, covering an invalid prefix followed by valid URLs and preservation of the selected valid tab.
- Regression-test commit and exact validation SHA: c454755bb44b1f46c2e6bdad18c4a4f7aa3fd119.
- GitHub Actions [run 51882508467](https://github.com/PeareMichael/Syntax/actions/runs/51882508467) completed its no-emulator validation successfully on that exact SHA. The testDebugUnitTest task and compileDebugAndroidTestJavaWithJavac task both passed. The instrumentation test source was compiled, not executed.
- This workflow did not assemble an APK, run an emulator, or perform device testing. The browser and Installer & Updates layouts remain unchanged. No merge, signing, release, publication or deployment was performed.

### Progress estimate refresh — 26 December 2026

- Overall SYNTAX 0.2.3 milestone remains **66%**; the focused correction does not materially change the overall milestone estimate.
- Browser preservation remains **90%**; browser regression acceptance increases from 70% to **75%** following the added regression source and successful CI compilation.
- Automated verification increases from 92% to **93%**. JVM unit tests remain 100%; Android instrumentation source compilation remains 100%; instrumentation execution and physical-device acceptance remain 0%.
- All runtime, rendered UI/accessibility, PMS host integration and owner-run phone acceptance gates remain open as documented above.

## Installer retained-metadata type recovery — 26 December 2026

- InstallerActivity.loadPending() previously used typed SharedPreferences getters directly. If one retained-update key had been persisted with the wrong value type, Android could throw ClassCastException during dashboard startup and prevent recovery.
- Reworked loading to inspect the preference map and validate each stored value's runtime type before using it. Invalid or mixed-type metadata now follows the existing safe invalid-state cleanup path.
- Hardened persistPendingUpdate() rollback snapshots to use the preference map rather than typed getters, and added a type-preserving restore helper for supported SharedPreferences values. Valid new metadata can now replace malformed old values without a ClassCastException.
- Added instrumentation regression installerRecoversFromWrongTypedRetainedMetadata. It covers dashboard recovery from wrong-typed values and replacing malformed values with a valid retained package record.
- Source commit: ceea53e3be13c7c1474f14d1de0ad12ca1e9eac9. Regression-test and exact validation commit: bf31c0ab988d65f061f704d62c8bd62eb8122daa.
- GitHub Actions [run 51882955619](https://github.com/PeareMichael/Syntax/actions/runs/51882955619) completed successfully on the exact source/test commit. JVM unit tests and Android instrumentation-source compilation both passed. The new instrumentation test was compiled, not executed.
- No APK was assembled, no emulator or device was run, and no approved layout was changed. Merge, signing, release, publication and deployment remain untouched.

### Progress estimate refresh — 26 December 2026

- Overall SYNTAX 0.2.3 remains **66%**; Installer and updater engineering progress is now **83%**.
- Installer lifecycle acceptance estimate increases from 40% to **45%** and installer regression coverage from 95% to **96%** based on the added recovery path, regression source and successful CI compilation. Runtime execution and owner phone validation remain outstanding.
- Automated verification remains **93%**; the latest CI run adds another successful JVM and instrumentation-source compilation checkpoint, but does not execute instrumentation tests.
- All final visual, runtime, PMS host-integration and owner-run phone acceptance gates remain open. Emulator testing remains skipped; APK build and signing remain approval-gated.


## Wrong-typed cleanup metadata regression — CI verified, 26 December 2026

- Extended `expiredCacheCleanupFailsClosedWhenPendingMetadataIsInvalid` to store a wrong-typed integer for the pending URI preference and verify expired verified-update archives are preserved when the pending reference cannot be trusted.
- Test commit and exact validation SHA: `784c1d91cc9bce187b043cc2f351a7e11d135f34`; regression test blob read-back: `951e175df819402538f9e791f6b20de746575582`.
- GitHub Actions [run 51883311297](https://github.com/PeareMichael/Syntax/actions/runs/51883311297) completed successfully on that exact SHA. Android SDK platform-only setup, Gradle Wrapper checksum verification, JVM unit tests and Android instrumentation-source compilation all passed. The instrumentation test source was compiled, not executed.
- No production source or layout resource changed in this test-only commit. The browser and Installer & Updates layouts remain locked and unchanged.
- Progress estimates remain: overall SYNTAX 0.2.3 **66%**; Installer and updater **83%**; installer lifecycle acceptance **45%**; installer regression coverage **96%**; automated verification **93%**. The additional source-compiled regression improves coverage evidence but does not close runtime acceptance, so no percentage is increased.
- No APK assembly, signing, emulator/device testing, merge, release, publication or deployment was performed.


## Installer lifecycle completion-render assertion — 26 December 2026

- Strengthened `activeDownloadWorkerSurvivesActivityConfigurationRecreation`: after the retained worker finishes, the regression now waits for the recreated InstallerActivity to render the worker's final failure status. Previously the test only proved that the worker completed and retained its failure in the session object; it did not verify that the new Activity received and displayed the completion callback.
- Test commit: `2548aa35d952ec0cde7e4603c3002db2a27898a6`; test blob read-back: `864269734d248362737be72009f1cb7a5cf39ad6`.
- The change is test-only and preserves both approved layouts. No production source or UI resources changed.
- Validation run [51883875132](https://github.com/PeareMichael/Syntax/actions/runs/51883875132) was queued at this checkpoint. Do not count the new assertion as CI-validated until the run completes. The previous wrong-typed cleanup regression passed run [51883311297](https://github.com/PeareMichael/Syntax/actions/runs/51883311297).
- Current estimates remain overall SYNTAX 0.2.3 **66%**, Installer/updater **83%**, lifecycle acceptance **45%**, installer regression coverage **96%**, automated verification **93%**. Instrumentation remains source-compiled only; no runtime execution or owner phone validation is claimed.
- No APK assembly, signing, emulator/device testing, merge, release, publication or deployment was performed.


## Installer lifecycle completion-render CI result — 26 December 2026

- The retained-worker Activity-recreation regression test commit is `2548aa35d952ec0cde7e4603c3002db2a27898a6`; its test-source blob is `864269734d248362737be72009f1cb7a5cf39ad6`.
- GitHub Actions [run 51883875132](https://github.com/PeareMichael/Syntax/actions/runs/51883875132) completed successfully on that exact test SHA after its accepted rerun. Job `unit-tests` (ID `160409553220`) completed with success.
- Job logs confirm `testDebugUnitTest` completed with `BUILD SUCCESSFUL in 14s`, and `compileDebugAndroidTestJavaWithJavac` completed with `BUILD SUCCESSFUL in 10s`. Android SDK platform-only setup and Gradle Wrapper checksum verification also passed.
- The new completion-render assertion is CI-validated at source-compilation level. Android instrumentation tests were not executed; no emulator or phone test was run and no APK was assembled.
- The milestone document was refreshed in the subsequent documentation commit. Both approved layouts remain unchanged. No merge, signing, release, publication or deployment was performed.


## Successful retained-download Activity recreation — CI verified, 26 December 2026

- Added `successfulDownloadSurvivesActivityRecreationAndRendersRetainedPackage` to complement the existing failure-path recreation test. It checks that the same download session remains attached to the recreated Activity, cancellation is not spuriously requested, the successful worker finishes without failure, the verified FileProvider URI and version metadata are persisted, and the recreated Activity renders the final retained-package success status.
- Exact final source/test commit: `87f9430be292b516287ba49616a8c594c4fa3283`; instrumentation test file blob read-back: `484893f9a1caa774f19c00ca42fcce1ca1b33bd7`.
- Initial run [51885733195](https://github.com/PeareMichael/Syntax/actions/runs/51885733195) passed JVM unit tests but failed Android instrumentation-source compilation because the test used an unavailable JUnit `assertNull(String, Exception)` overload. Corrected to the supported `assertTrue(message, session.getFailure() == null)` in commit `28ffada03499feb3b67e4406d3c1124f74da54df`.
- Follow-up run [51885954962](https://github.com/PeareMichael/Syntax/actions/runs/51885954962) passed JVM unit tests but exposed a second test-only Java compile issue: a lambda captured the mutable `recreated` local. Corrected by capturing it in an effectively-final `progressActivity` local in the final commit above.
- Final exact-source no-emulator validation [run 51886056211](https://github.com/PeareMichael/Syntax/actions/runs/51886056211) completed successfully on `87f9430be292b516287ba49616a8c594c4fa3283`. Job `unit-tests` (ID `160416382673`) succeeded. Logs confirm JVM unit tests: `BUILD SUCCESSFUL in 14s`; Android instrumentation-source compilation: `BUILD SUCCESSFUL in 9s`. Android SDK platform-only setup, Gradle Wrapper checksum and report upload also succeeded.
- Instrumentation tests were compiled, not executed. No emulator, phone test or APK assembly was performed. This test-only work changed no production code or layout resources. Both approved layouts remain unchanged.
- Progress estimates remain unchanged pending runtime acceptance: overall SYNTAX 0.2.3 **66%**; Installer/updater **83%**; installer lifecycle acceptance **45%**; installer regression coverage **96%**; automated verification **93%**. Source compilation does not count as runtime instrumentation acceptance.
- No signing, merge, release, publication or deployment was performed.


## Cancellation across Activity recreation — source compilation CI verified, 26 December 2026

- Added `cancellationAfterActivityRecreationKeepsPreviousPendingUpdate` to cover cancellation after the active DownloadSession has been retained by a recreated InstallerActivity.
- The test seeds a prior verified private-cache package, pauses a synthetic replacement download before its persistence gate, recreates the Activity, requests cancellation, and verifies that cancellation wins before persistence: the replacement URI is not published, its uncommitted archive is discarded, prior URI/version/digest metadata and archive remain recoverable, and the recreated Activity renders the previous-package recovery status.
- Exact source/test commit: `333b50aad840a14b903f1382f7bc8189783fe5b9`; test file blob read-back: `f9623cfd95342060a656811d0f03df6c06e30c75`.
- Exact-source no-emulator workflow [run 51886218774](https://github.com/PeareMichael/Syntax/actions/runs/51886218774) completed successfully on that SHA. Job `unit-tests` (ID `160417006537`) succeeded. Logs confirm JVM unit tests `BUILD SUCCESSFUL in 19s` and Android instrumentation-source compilation `BUILD SUCCESSFUL in 14s`; SDK platform-only setup, wrapper checksum and report upload also passed.
- The test is source-compiled, not runtime-executed. No emulator, phone test or APK assembly was performed. No production source or layout resources changed; both approved layouts remain unchanged.
- Progress estimates remain unchanged pending runtime acceptance: overall SYNTAX 0.2.3 **66%**; Installer/updater **83%**; installer lifecycle acceptance **45%**; installer regression coverage **96%**; automated verification **93%**. CI source compilation does not establish runtime behaviour.
- No APK build/signing, merge, release, publication or deployment was performed.


## Fast Execution checkpoint — documentation validation confirmed, 26 December 2026

- Recovered the live pull request and branch before continuing: PR #19 remains open and draft, targeting `feature/installer-full-ui-milestone`; no merge was performed.
- Current branch head before this checkpoint: `1f85a0a6483be4e7457c7e109e27a247e68236aa`.
- The milestone document at this branch head was read back and its blob SHA verified as `4a291ed04f6dacfb2a4cd539052379d15b44a8ea`.
- The documentation commit's no-emulator workflow [run 51886363266](https://github.com/PeareMichael/Syntax/actions/runs/51886363266) completed successfully on the exact head SHA. Job `unit-tests` passed; SDK platform-only setup, Gradle Wrapper checksum verification, JVM unit tests, and Android instrumentation-source compilation all succeeded.
- The workflow does not execute Android instrumentation tests, assemble APKs, or run emulator/device tests. The successful result confirms JVM tests and instrumentation-source compilation only.
- Both approved browser and Installer & Updates layouts remain unchanged. No APK build/assembly, signing, emulator/phone test, merge, release, publication or deployment was performed.
- Remaining dependency gates are unchanged: runtime instrumentation/device acceptance, rendered visual/accessibility acceptance, and a compatible production PMS host integration. The owner's Galaxy A14 test remains pending a separately approved APK build.


## Latest exact-head CI validation — 26 December 2026

- Branch: `fix/installer-retained-state-lifecycle`; exact tested head: `83b4773afe4811dc44c05d279f53535d7bd7b0c0`.
- Workflow [run 51969069032](https://github.com/PeareMichael/Syntax/actions/runs/51969069032) completed successfully. The `unit-tests` job passed, including Gradle Wrapper checksum verification, JVM unit tests, and Android instrumentation-source compilation.
- This workflow uses Android SDK platform-only setup and runs no emulator, APK assembly, or device tests. Instrumentation sources are compiled, not executed.
- The cancellation/persistence race is addressed in the current implementation: cancellation requests and the verified-package persistence/finished transition synchronize on a shared lock. Instrumentation-source cases cover cancellation before persistence, cancellation after Activity recreation, and rejection of cancellation after persistence. Runtime execution remains outstanding.
- Both approved layouts remain unchanged. Remaining acceptance gates include rendered visual/accessibility review, runtime Android behaviour, owner-run Galaxy A14 validation after an explicitly approved APK build, and compatible production PMS host integration.
- No APK build/assembly, signing, emulator/phone test, merge, release, publication or deployment was performed.


## Fast Execution continuation — source inventory and acceptance accounting

- Latest branch checkpoint: `93d578429b6c418fd338cc2da37987856d65aa3d`; PR #19 remains draft, open and unmerged.
- Exact-head CI [run 51969235878](https://github.com/PeareMichael/Syntax/actions/runs/51969235878) completed successfully. JVM unit tests, wrapper checksum verification, and Android instrumentation-source compilation passed. Instrumentation sources were not executed.
- Source-level installer implementation covers deterministic update-check outcomes and retry, progress/cancellation/lifecycle recovery, signed manifest and APK digest checks, package/version/signer validation, private-cache-only installer hand-off, Android user confirmation, return handling and post-install version refresh. Focused tests compile; runtime behaviour remains unverified.
- The source inventory covers browser navigation/address bar, tabs, WebView, downloads, bookmarks, history, site permissions/privacy, settings, installer Overview/Package/Security panels, dialogs, shared controls, progress and theme resources.
- Emulator instrumentation is intentionally skipped per owner instruction and must not be scheduled. The owner-run Galaxy A14 test remains pending a separately approved APK build.
- Rendered visual/accessibility acceptance and production PMS host integration remain open. Both approved layouts remain locked.
- No APK build/assembly, signing, emulator or phone test, merge, release, publication or deployment was performed.


## Latest installer regression checkpoint — 26 December 2026

- Branch head: `b20f882da3c09593d74c1c5c6458bac2450fa9d6`; PR #19 remains draft/open/unmerged.
- Added `retainedPackageFinalVerificationRejectsDigestMismatchAndUntrustedUri`, covering final installer rejection of a changed retained APK digest and an untrusted FileProvider authority.
- Exact-head workflow [51969838765](https://github.com/PeareMichael/Syntax/actions/runs/51969838765) completed successfully. Gradle Wrapper checksum verification, JVM unit tests, and Android instrumentation-source compilation passed.
- The new instrumentation case was compiled, not executed. No emulator, device test, APK assembly or signing was performed.
- Reconciled stale purple-theme descriptions in README and active roadmap/foundation documents to the approved black-and-green theme. These were documentation-only changes; no browser or installer layout structure was changed.
- The queue's device-validation/build sequencing is clarified: after source/CI and static review, explicit owner approval is required for one complete candidate APK; the owner personally tests it on the Galaxy A14; the same APK may be delivered after final acceptance if no fixes are required. Any rebuild requires approval.


## Latest exact-head verification — 26 December 2026

- Recovered branch `fix/installer-retained-state-lifecycle` at exact head `503996c8a2987d76f2539ef9d74468162903e486`; PR #19 remains open, draft and unmerged.
- Exact-head workflow [51970015260](https://github.com/PeareMichael/Syntax/actions/runs/51970015260) completed successfully on that commit. The `unit-tests` job passed setup, Gradle Wrapper checksum verification, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup.
- The workflow intentionally uses Android SDK platform-only setup. Instrumentation sources are compiled but not executed; no emulator, APK assembly or device test occurred.
- Current source review confirms the updater manifest is signature-verified against the pinned RSA publisher key; manifest fields are allow-listed; release asset URLs are constrained to the official SYNTAX GitHub release path; redirects are HTTPS/host/port checked; APK size/digest, package identity, strict version upgrade and signer continuity are checked; retained package hand-off is revalidated against the private FileProvider URI and digest.
- The focused installer instrumentation suite now includes final retained-package rejection for digest mismatch and untrusted FileProvider authority. The test source compiles in CI but remains runtime-unexecuted.
- Static review also confirms the Installer dashboard acceptance source asserts safe idle controls, disabled unavailable operations, hidden idle progress, accessible Back action, polite live-region status and selected/unselected Overview/Package/Security tab state. These are source assertions, not rendered-device evidence.
- Both approved layouts remain locked. Rendered UI/accessibility review and owner-run Galaxy A14 Android 15 acceptance remain open. The owner must explicitly approve one complete APK build before the owner performs phone validation; the assistant must not test on the phone.
- Production PMS host integration remains blocked on the documented contract mismatch and missing host runtime. No adapter or Device 2 code was imported.
- No APK build/assembly, signing, emulator or phone test, merge, release, publication or deployment was performed.


## Browser and installer touch-target accessibility correction — 26 December 2026

- Static layout inspection found several existing interactive browser and installer controls below the 48 dp minimum touch-target baseline: the browser menu, address/search field, tab controls, Settings actions, overflow-menu actions, installer cancel control and Overview/Package/Security tabs.
- Increased those existing controls to at least 48 dp while preserving the approved browser and Installer & Updates hierarchy, order, labels, panels and actions. No new UI surface was added and no control was moved or removed.
- Added instrumentation-source assertions in `BrowserEngineSmokeTest.browserPrimaryControlsMeetMinimumTouchTarget` for the browser menu, tab controls and address/search field; added 48 dp assertions for installer actions and all three panel tabs in `InstallerDashboardAcceptanceTest`.
- Production source read-back blobs: MainActivity `a8281e65592673e77bd1e6d11902bd6b768a9a3a`; InstallerActivity `29517ec8aa5980d6948eb719843de45fbaa23b07`. Test source read-back blobs: BrowserEngineSmokeTest `941942329de9e5edb650743c4c007691158e2633`; InstallerDashboardAcceptanceTest `d2e9962cacd8efd66bf94be31354da0f83987518`.
- Exact source/test head: `0170492e1d2f2699c06ac229d5eed91be3873a88`. No-emulator workflow [51970403002](https://github.com/PeareMichael/Syntax/actions/runs/51970403002) was queued for this exact head; its result is pending at this checkpoint.
- The new assertions are instrumentation-source tests. They must not be described as runtime-executed unless a permitted test environment actually runs them. Emulator execution remains intentionally skipped; physical-device testing remains owner-run after explicit APK-build approval.


## Accessible control and theme-state validation — 26 December 2026

- Exact source/test head: `e5e955bfeeb3704d833ce79f2201eae600d8d4f8`. Exact-head workflow [51970967749](https://github.com/PeareMichael/Syntax/actions/runs/51970967749) completed successfully. Gradle Wrapper checksum verification, JVM unit tests, Android instrumentation-source compilation, report upload and job cleanup all passed.
- All existing interactive browser and installer controls identified in the static layout audit now have at least 48 dp height: browser address/search field, overflow/menu actions, tab controls, Settings actions, bookmark/tab controls and installer Back, Cancel, Overview, Package, Security and action buttons. The approved control hierarchy, order, labels and panels are unchanged.
- Installer unavailable actions are now visually de-emphasized when disabled (alpha 0.42) and restored to full emphasis when enabled. Instrumentation-source acceptance assertions cover enabled/disabled action state and minimum touch-target dimensions.
- The shared muted-green outline token was raised from `#0D5C1B` to `#19752B`, giving a calculated 3.36:1 contrast against the `#080E09` surface. The installer muted text token now matches shared `#709A69`; calculated contrast is 6.05:1 against the surface. Primary text `#DCFFD6` is 17.94:1 against the surface, and accent `#39FF14` is 14.38:1. These are static color calculations, not a rendered UI audit.
- Added instrumentation-source checks that compare MainActivity and InstallerActivity color constants with the shared resource tokens and calculate text/non-text contrast baselines. The tests compiled in CI but were not executed.
- Latest source/test read-back blobs: MainActivity `beca6b334e4c50d934b0144047ee3922c8cbd2f0`; InstallerActivity `6046299dacd75fe21ca5e57ea449f3add7aba606`; colors.xml `bc13649043985227ff2d1d43a88b4e8b5956430b`; BrowserEngineSmokeTest `09ffe46d930246f5c2a23d8b5a90eb7cd43be0bb`; InstallerDashboardAcceptanceTest `bf39052e36018995f63877fe2098c57f3a072f1b`.
- Instrumentation tests remain source-compiled only. No emulator, APK assembly, phone test, signing, merge, release, publication or deployment was performed. Rendered UI/accessibility review and owner-run Galaxy A14 acceptance remain open.

## Fast Execution exact-head checkpoint — 26 December 2026

- Recovered canonical branch `fix/installer-retained-state-lifecycle` at `23c789a42f8d72cea91365893fe8236be3ed5aaf`; PR #19 remains open, draft and unmerged.
- Exact-head workflow [51971314165](https://github.com/PeareMichael/Syntax/actions/runs/51971314165) completed successfully. Job `unit-tests` passed setup, Gradle Wrapper checksum verification, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup.
- This workflow executes JVM unit tests and compiles Android instrumentation sources only. It does not execute instrumentation, build/assemble an APK, or run emulator/device tests.
- The latest branch commit removes a stale self-referential documentation checkpoint line only; no production code, tests or UI resources changed in that commit. The previous accepted source/test checkpoint remains `e5e955bfeeb3704d833ce79f2201eae600d8d4f8`.
- Outstanding milestone gates remain: B6 runtime failure/recovery exercise; C6 rendered UI/accessibility review; E3 visual evidence; E4 owner-run Galaxy A14 validation after explicit APK-build approval; C4/D1/D2 compatible plugin-host contract and real entry-point design; F1–F4 approval-gated candidate build and final delivery.
- Emulator testing remains intentionally skipped. No APK build/assembly, signing, device test, merge, release, publication or deployment was performed.

## Reconciled installer and static UI acceptance checkpoint — 26 December 2026

- Recovered branch head remains `1842195b19ff4f84d95d65b506bb47b79317b502`; PR #19 is open, draft and unmerged.
- CI run [51971739231](https://github.com/PeareMichael/Syntax/actions/runs/51971739231) completed successfully at the exact branch head. The JVM unit suite and Android instrumentation-source compilation passed; instrumentation was not executed.
- The retained-package final-verification regression is present in the current branch's `InstallerActivityTest.java` (blob `4e58d7fdab015399907124e27a2356198cb1bd67`). Its source commit is `b20f882da3c09593d74c1c5c6458bac2450fa9d6`; its dedicated CI run [51969838765](https://github.com/PeareMichael/Syntax/actions/runs/51969838765) completed successfully. The test rejects a changed retained APK digest and an untrusted FileProvider authority, but was only compiled, not executed on Android.
- Static source review confirms the installer dashboard's action buttons, tabs and cancellation control are laid out at 48dp; browser primary controls are 48dp; key controls expose content descriptions; installer progress uses a polite accessibility live region; the installer panel is scrollable; and both screens account for system bars/display cutouts. Existing instrumentation-source acceptance checks assert installer action availability/disabled states, 48dp touch targets, selected tab state, progress description/live region and browser primary-control touch targets.
- Shared palette static contrast calculations and token consistency assertions are already documented above. These source checks do not establish rendered visual quality, TalkBack behaviour, or runtime accessibility acceptance. C6/E3 remain open pending rendered evidence.
- No new production-code change was warranted by this review. No emulator, APK assembly, phone test, signing, merge, release, publication or deployment was performed.

## Installer panel acceptance expansion — 26 December 2026

- Added source-level instrumentation assertions in `app/src/androidTest/java/com/pearemichael/syntax/InstallerDashboardAcceptanceTest.java` (commit `709940d251a7034f645ab1aea89266477b8e963f`, blob `21933a5b50af5469a1ceb64bfb1cf3797b333131`). The dashboard test now navigates Overview → Package → Security → Overview; checks package identity/digest/download-verification headings; checks publisher trust, APK integrity, package identity, signing identity, install permission and Android-controlled final-installation disclosures; and checks the Security tab selected-state announcement and 48dp Back-to-overview touch target.
- This is instrumentation source coverage only. CI run [51972284538](https://github.com/PeareMichael/Syntax/actions/runs/51972284538) was triggered for the exact commit and was still running at the time this record was written. Do not treat the new assertions as compiled/passed until the run completes successfully; do not treat source compilation as Android runtime acceptance.
- Plugin blocker rechecked against `docs/PLUGIN_MANAGEMENT_STATUS_2026-12-25.md`: the implementation branch still lacks production package admission, publisher trust, isolated runtime, broker, lifecycle and manager UI. Device 2 pins a distinct immutable 0.2.0-draft / API 1.1.0 contract while this implementation baseline is 0.1.0-draft / API 1.0.0. Resolving this requires a reviewed additive contract reconciliation and scope/architecture decision; do not silently import Device 2 schemas, alter its immutable pin, add runtime dependencies, or create publisher keys. Safe independent work is limited to documenting/validating the compatibility boundary until the approved contract and host entry point exist.
- No production UI/layout, plugin runtime, dependencies, workflow, signing configuration or immutable Device 2 contract was changed. No emulator, APK build/assembly, phone test, signing, merge, release, publication or deployment was performed.


## Fast Execution verification checkpoint — 26 December 2026 (16:04 UTC)

- Recovered canonical branch `fix/installer-retained-state-lifecycle` at exact head `abb1d2622cb54c658e6d4ee4bc8790dda709fe28`. Pull request [#19](https://github.com/PeareMichael/Syntax/pull/19) remains open, draft and unmerged; no merge was attempted.
- Exact-head GitHub Actions run [51972359125](https://github.com/PeareMichael/Syntax/actions/runs/51972359125) completed successfully on the same SHA. JDK 17, Gradle cache, Android SDK platform-only setup, official Gradle Wrapper JAR checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all passed.
- The workflow intentionally did not assemble an APK, execute Android instrumentation, or run an emulator/device test. The newly added Overview → Package → Security → Overview dashboard assertions are compiled source only, not runtime acceptance.
- Latest milestone-document read-back before this checkpoint: blob `abd39f1f1f7bfcb9e4b0cf1859c07f7bf97e0aa7`. No production code, tests, dependencies, workflow, signing identity, Device 2 contract, or locked UI layout changed in this checkpoint.
- Remaining acceptance gates: B6 Android runtime failure/recovery exercise; C6/E3 rendered visual, touch and TalkBack evidence; E4 owner-run Galaxy A14 validation after explicit approval for one complete APK build; plugin host contract reconciliation and a real host entry point; F1–F4 approval-gated build/sign/delivery.
- Plugin integration remains blocked: Device 2's immutable 0.2.0-draft/API 1.1.0 contract differs from the current implementation baseline 0.1.0-draft/API 1.0.0, and the production package-admission, publisher-trust, isolated-runtime, broker, lifecycle and manager entry points remain absent. Do not invent an adapter, silently change the pin, or add dependencies.
- No APK build/assembly, signing, emulator or phone test, merge, release, publication or deployment was performed.


## Fast Execution — policy regression and contract validation checkpoint (26 December 2026)

- Confirmed prior documentation checkpoint CI run [51972881406](https://github.com/PeareMichael/Syntax/actions/runs/51972881406) completed successfully on `9f8425fb256df50d1ca09356fea593ece7a82853`.
- Added JVM policy regression tests for 10 untrusted/ambiguous release URL variants (non-HTTPS, host spoofing, user-info, disallowed port, query, fragment, encoded path and wrong repository paths) and APK size-limit boundary values. Test source blob: `fec290d71e368d980e0b938efdd0b482484ffba1`.
- Exact-head Android no-emulator workflow [51973526150](https://github.com/PeareMichael/Syntax/actions/runs/51973526150) passed on source commit `471dbc77730b86ae87bf0ba59322c36bf190a7be`: JDK 17, Gradle cache, Android SDK platform-only setup, wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup. No APK assembly or emulator/device execution.
- Added `tools/validate_plugin_contract.py` (blob `3c000459d39b7724be5dd49042328ea5ed102657`) and credential-free workflow `.github/workflows/plugin-contract-validation.yml` (blob `557e6971afc36a5b0cade99c64fad78552669723`). The workflow uses read-only repository permissions and an isolated `jsonschema==4.23.0` environment; no Android runtime dependency or signing credential was added.
- Contract validation workflow [51973526084](https://github.com/PeareMichael/Syntax/actions/runs/51973526084) passed on the same source commit `471dbc77730b86ae87bf0ba59322c36bf190a7be`. It checked all four Draft 2020-12 schemas against the meta-schema; descriptor/schema/catalogue/fixture references; six positive fixtures; three expected schema rejections; three expected semantic rejections; capability default-deny and ID uniqueness; protocol-method/lifecycle capability mapping; and all 42 unique hostile-archive case definitions.
- This validator proves only strict JSON/schema/selected fixture-semantic consistency. The 42-case binary ZIP corpus is still not generated or executed. No ZIP parser, package admission, cryptographic publisher trust, broker, isolated runtime, or device behaviour is validated by this workflow. Independent second-validator cross-check remains outstanding.
- Updated `docs/contracts/CONTRACT_VALIDATION_PLAN.md` to distinguish implemented checks from future acceptance work. No Device 2 immutable contract/pin was changed.
- No production app code, locked UI layout, Android dependency, signing configuration, APK, emulator/device test, merge, release, publication or deployment was changed or performed.
- PR #19 remains open, draft and unmerged. Owner-run Galaxy A14 validation remains pending explicit approval for one complete APK build and the user's own phone testing.


## Fast Execution — portable plugin inventory-path validation (26 December 2026)

- Recovered exact branch head `4ad0f76b60dddb5d62c3734467810fb7e3da5b14`; verified Android no-emulator CI run [51973735708](https://github.com/PeareMichael/Syntax/actions/runs/51973735708) completed successfully on that commit.
- Tightened `tools/validate_plugin_contract.py` to reject non-ASCII/non-canonical inventory paths, trailing-slash paths, dot/dot-dot/empty segments, trailing-dot/space segments, Windows reserved device-name segments (including extensions), and case-folding path collisions.
- Added four negative semantic fixtures: trailing slash, trailing dot, reserved device name and case-insensitive collision. The fixture index now contains seven semantic-negative manifest fixtures in total.
- Validator code commit: `bb1efa7c070fb1bcb8f03c810dcc7436c28d8bab` (blob `d8cae47a35f529cb09eceee9d7abf5131b2ddf7a`). Fixture-set index commit: `bf04f12f3f3df12449be20a7a7709b2433d95f24` (blob `c3e621a502aa2c32f933478930fe403b35811a4f`).
- Exact-head contract workflow [51974037499](https://github.com/PeareMichael/Syntax/actions/runs/51974037499) passed on `bf04f12f3f3df12449be20a7a7709b2433d95f24`. Exact-head Android no-emulator workflow [51974037498](https://github.com/PeareMichael/Syntax/actions/runs/51974037498) also passed on that SHA: JVM unit tests and instrumentation-source compilation passed; no APK assembly or emulator/device execution.
- Path portability rules align with Microsoft's documented Windows naming constraints: [Naming Files, Paths, and Namespaces](https://learn.microsoft.com/en-us/windows/win32/fileio/naming-a-file). The repository remains ASCII-only for plugin inventory paths.
- Updated `docs/contracts/CONTRACT_VALIDATION_PLAN.md` to match the implemented checks. This remains structural/semantic contract validation only; no ZIP parser/corpus execution, publisher trust, package admission, broker/runtime or device validation is claimed.
- No production Android code, locked browser/Installer & Updates layout, runtime dependency, signing configuration, APK, emulator/device test, merge, release, publication or deployment changed or occurred. PR #19 remains open, draft and unmerged.


## Independent plugin contract validator checkpoint — 26 December 2026

- Added `tools/validate_plugin_contract_ajv.cjs`, an independent Draft 2020-12 schema/fixture cross-check using Ajv 8.17.1 and ajv-formats 3.0.1. Its dependencies are installed in an ephemeral runner directory only; no repository package manifest, Android runtime dependency or application code changed.
- Extended the credential-free, contents-read-only contract workflow to run the Ajv validator after the existing Python `jsonschema==4.23.0` semantic validator.
- The independent validator compiles all four schemas with Draft 2020-12 meta-schema validation; it checks all positive fixture acceptances, negative-schema fixture rejections and semantic-negative fixture schema acceptances. It does not duplicate Python strict JSON duplicate-key checks or semantic rules, and does not validate ZIP archives, publisher trust, package admission, broker/runtime or device behaviour.
- Exact-head contract workflow [51974683764](https://github.com/PeareMichael/Syntax/actions/runs/51974683764) passed on `ad4b417d699139857a7f6b43f5a0f0b2eca2dc3b`, including both Python semantic validation and the independent Ajv cross-check.
- Validator source commit: `43dfd5b899e871f97bdb8484a273144c1f33dc7d`; workflow integration commit: `ad4b417d699139857a7f6b43f5a0f0b2eca2dc3b`. Validation-plan update follows in commit `1d6622e2ed81a3c86ab29997ef38cf51e2af5356`.
- Android no-emulator CI for `ad4b417d699139857a7f6b43f5a0f0b2eca2dc3b` was still running at the time of this record; do not claim that run passed until completion.
- No production Android code, browser/Installer & Updates layout, signing identity, APK, emulator/device test, merge, release, publication or deployment changed or occurred. PR #19 remains open, draft and unmerged.


### Independent validator completeness refinement — 26 December 2026

- Extended the independent Ajv runner to take schema paths and contract identifiers from the authoritative host descriptor, verify descriptor/fixture-set schema, protocol, catalogue and version references, and validate the capability-catalogue instance independently.
- Exact-head contract workflow [51974848171](https://github.com/PeareMichael/Syntax/actions/runs/51974848171) passed on `ebb575edf7fc072114140b4851f7971f9b9f1aea`, including the Python semantic validator and independent Ajv checks.
- Exact-head Android no-emulator workflow [51974848159](https://github.com/PeareMichael/Syntax/actions/runs/51974848159) passed on the same commit. JVM unit tests and Android instrumentation-test source compilation passed; no APK assembly or emulator/device execution occurred.
- Ajv runner update commit: `ebb575edf7fc072114140b4851f7971f9b9f1aea`; script blob: `49e01121e8cde140d258405110d15f2717f50011`.
- The independent cross-check now validates four Draft 2020-12 schemas, the capability catalogue instance, six positive fixture acceptances, three negative-schema rejections and seven semantic-negative schema acceptances. It remains a schema/fixture cross-check, not a second semantic validator or package/runtime security proof.
- No Android production code, tests, locked layouts, app dependencies, signing identity, APK, emulator/device tests, PR merge, release, publication or deployment changed or occurred. PR #19 remains open, draft and unmerged.


## Final exact-head independent validation and Android CI — 26 December 2026

- Recovered and reviewed the latest branch commit `ebb575edf7fc072114140b4851f7971f9b9f1aea`, which extends the independent Ajv check to derive schema paths from `contracts/host-contract.json`, compare descriptor/fixture-set schema and version/protocol/catalogue references, and independently validate the capability catalogue instance. No Android source or UI layout changed in that commit.
- Contract validation [51974848171](https://github.com/PeareMichael/Syntax/actions/runs/51974848171) passed on exact commit `ebb575edf7fc072114140b4851f7971f9b9f1aea`, including Python semantic validation and independent Ajv schema, descriptor, catalogue and fixture checks.
- Android no-emulator CI [51974848159](https://github.com/PeareMichael/Syntax/actions/runs/51974848159) passed on the same exact commit: JDK/SDK setup, wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all passed. No APK assembly, emulator or device execution occurred.
- The independent validator remains schema/fixture/descriptor/catalogue validation only. It does not duplicate strict duplicate-key JSON parsing or Python semantic checks and does not establish ZIP parser safety, publisher trust, package admission, broker/runtime or device behaviour.
- The contract validation plan was clarified in commit `db26a3c0513f28e38d71b110644ca23fb061d05f`; the final milestone documentation and issue record are updated after this checkpoint.
- PR #19 remains open, draft and unmerged. Both approved layouts remain unchanged. No APK build/assembly, signing, emulator/phone test, merge, release, publication or deployment was performed.

## Fast Execution continuation — exact-head validation and source audit (26 December 2026)

- Recovered PR #19 head `fcd0a5c15a0e8202868840d442ed777efbac2a84` on `fix/installer-retained-state-lifecycle`; PR #19 remains open, draft and unmerged, targeting `feature/installer-full-ui-milestone`.
- Earlier Android run [51974997625](https://github.com/PeareMichael/Syntax/actions/runs/51974997625) ended cancelled during Gradle cache setup; SDK setup, wrapper checksum and tests were skipped. It is not passing evidence.
- Contract run [51975254058](https://github.com/PeareMichael/Syntax/actions/runs/51975254058) failed on intermediate owner-authored commit `a861d2f9a6cf6fc0ae04fbfc9ba63f3aecba6455`: the runtime-pair fixture was being treated as semantic-negative despite the schema rejecting its runtime version. The repository owner corrected its classification as a schema-negative fixture in commit `fcd0a5c15a0e8202868840d442ed777efbac2a84`; the schema was not weakened.
- Exact-head contract validation [51975333807](https://github.com/PeareMichael/Syntax/actions/runs/51975333807) passed on `fcd0a5c15a0e8202868840d442ed777efbac2a84`. Both the Python semantic validator and independent Ajv schema/fixture cross-check completed successfully.
- Exact-head Android no-emulator validation [51975333796](https://github.com/PeareMichael/Syntax/actions/runs/51975333796) passed on the same SHA. JDK/SDK setup, Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all succeeded. Instrumentation sources were compiled only; no instrumentation execution, APK assembly, emulator or device testing occurred.
- Reviewed the installer download/session cancellation and persistence path, retained-package verification/cleanup path, InstallerActivity instrumentation coverage and browser tab-session recovery source/tests. The current source includes targeted coverage for Activity recreation, progress/completion rendering, cancellation before/after persistence, wrong-typed metadata recovery, retained-package digest/URI rejection, fail-closed cleanup and tab-session corruption. No additional reproducible source defect was established by this read-only audit; no speculative code changes were made.
- Both approved layouts remain locked and unchanged. B6 Android runtime failure/recovery exercise, rendered visual/TalkBack acceptance, plugin-host reconciliation and owner-run Galaxy A14 validation remain outstanding. APK build/assembly, signing, emulator/device testing, PR merge, release, publication and deployment remain prohibited without the required explicit approval.


## Host API and runtime compatibility semantic checks — 26 December 2026

- Extended `tools/validate_plugin_contract.py` so manifest host API ranges must include the host API version from `contracts/host-contract.json`, and the manifest runtime name/version must match the descriptor.
- Added `manifest.invalid-host-api-incompatible.json` as a schema-valid semantic-negative fixture. Added `manifest.invalid-runtime-pair.json` as a schema-negative fixture because the manifest schema already constrains the runtime pair.
- The semantic-negative manifest fixture count is now eight; the independent Ajv validator confirms semantic-negative vectors pass schema validation and rejects the runtime-pair fixture at the schema layer.
- Contract CI [51975333807](https://github.com/PeareMichael/Syntax/actions/runs/51975333807) passed on `fcd0a5c15a0e8202868840d442ed777efbac2a84`, including the Python semantic validator and independent Ajv cross-check.
- Android no-emulator CI [51975333796](https://github.com/PeareMichael/Syntax/actions/runs/51975333796) passed on the same commit: JDK/SDK setup, wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup. No APK assembly or emulator/device execution occurred.
- Validator implementation commit: `3d3941aa11fa0068f686343dff37b4eac1912ec4`; fixture index commit: `fcd0a5c15a0e8202868840d442ed777efbac2a84`; contract plan update commit: `6c3e1dc787dd1aad1184a8abb62745fe2d35bad2`.
- No Android production code, tests, app runtime dependencies, locked layouts, signing identity, APK, emulator/device tests, PR merge, release, publication or deployment changed or occurred. PR #19 remains open, draft and unmerged.

## Host API exclusive upper-bound regression — 26 December 2026

- Added `contracts/fixtures/manifest.invalid-host-api-maximum-exclusive.json`: the host API version equals `maximumExclusive`, so it must be rejected by semantic compatibility validation even though the manifest remains schema-valid.
- Indexed it as the ninth semantic-negative manifest fixture. The existing valid-minimal fixture covers equality at the inclusive minimum; this new vector covers equality at the exclusive upper bound.
- Fixture commit `d39e14be5f301d2c69cf69a786acb8a283fe79cb`; fixture-set index commit `6b153f7bf636ca40bba726c9780a7f5d27247c20`; validation-plan update commit `a0f849ce0a48cf3599dde7a8ab205fea9358c413`.
- Superseding exact-head evidence: contract CI [51975961320](https://github.com/PeareMichael/Syntax/actions/runs/51975961320) passed on `0e7c3a2d6c345f267bd0138c52ee264d72fe08b2`; Python semantic validation rejected this schema-valid upper-bound fixture and independent Ajv confirmed its schema acceptance. Android no-emulator CI [51975961331](https://github.com/PeareMichael/Syntax/actions/runs/51975961331) also passed on the same source/test head.
- No validator implementation, Android production source, locked layout, dependency, signing configuration or workflow changed. No APK assembly, emulator/device test, signing, PR merge, release, publication or deployment occurred.


## Manifest ↔ publisher-statement cross-file binding — 26 December 2026

- Extended `tools/validate_plugin_contract.py` to enforce exact cross-file equality: manifest `id` ↔ publisher `pluginId`; manifest `version` ↔ publisher `pluginVersion`; manifest `publisher.id` ↔ publisher `publisherId`.
- Added a matching control and three schema-valid negative publisher-statement fixtures for plugin ID, plugin version and publisher ID mismatches. The fixture index now declares four cross-file binding vectors. The Ajv runner independently validates both document schemas; Python checks their semantic binding.
- Contract CI [51975961320](https://github.com/PeareMichael/Syntax/actions/runs/51975961320) passed on `0e7c3a2d6c345f267bd0138c52ee264d72fe08b2`, including Python semantic and independent Ajv checks.
- Android no-emulator CI [51975961331](https://github.com/PeareMichael/Syntax/actions/runs/51975961331) passed on the same SHA: JVM unit tests and Android instrumentation-source compilation passed; no APK assembly or emulator/device execution occurred.
- Cross-file validator implementation commit: `a6fb0a6e8f0d11a40df980efe2c3b3044705d2e9`; publisher fixture index commit: `16f99620ee4dc1d4f8d26170fe5b38d91a02949b`; Ajv fixture-schema check commit: `5017ea68e26791e29cbf4a7d2dd83a306b35a667`; corrected function signature commit: `0e7c3a2d6c345f267bd0138c52ee264d72fe08b2`; validation-plan update commit: `338e98740ae6ce05c8a633df9eb612fa26646e12`.
- This establishes only schema validity and cross-file identity/version binding. It does not verify manifest byte digests, inventory canonicalization, Ed25519 signatures or publisher trust.
- No Android production code, locked layouts, APK build/sign, emulator/phone test, PR merge, release, publication or deployment. PR #19 remains open, draft and unmerged.

## Unsupported capability request regressions — 26 December 2026

- Added schema-valid semantic-negative manifest fixtures for an unknown capability ID and a known capability requested at an unsupported version.
- Indexed as fixtures ten and eleven of the semantic-negative manifest set (11 total). The Python validator checks requested `(id, version)` pairs against the pinned capability catalogue; Ajv independently confirms these fixtures remain schema-valid.
- Fixture commits: `2112f3e3273ae877a4268fb7ef8636c298f8acf8` and `582a0d4e24c135e4458519e2f177d9c17323db33`; fixture-set commit: `0e900c163603fae0559b013303625b03b29657c8`; contract-plan commit: `a76f427a13f78a1fa620f573d334ba9bb32ee0ce`.
- Exact-head CI for the updated fixture set is pending; no pass is claimed yet. The previous successful exact-head runs do not include these two new fixtures.
- No production Android code, UI layout, runtime dependency, archive parser, signing or package admission behavior changed. Both approved layouts remain locked; APK build/assembly, signing, emulator/device tests, merge, release, publication and deployment remain approval-gated.


## Exact-head queued workflow observation — 26 December 2026

- Contract workflow [51976611773](https://github.com/PeareMichael/Syntax/actions/runs/51976611773) is associated with exact head `87b67f19c1e872c36a09ba83ad6e51bc2ba3daae`. The workflow run API reports `status: pending`, `conclusion: null`; `/actions/runs/51976611773/jobs` and attempt 1 jobs both return `total_count: 0`. The commit's check-runs endpoint contains only the Android `unit-tests` check run; no contract job/check-run exists yet. This is queued/unstarted evidence, not a pass or failure.
- Android no-emulator workflow [51976611708](https://github.com/PeareMichael/Syntax/actions/runs/51976611708) completed successfully on the same exact head. JDK/SDK setup, wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup passed. No APK assembly or instrumentation/emulator/device execution.
- Source read-back confirms the Python semantic validator rejects requested capability `(id, version)` pairs absent from the pinned catalogue. The unknown-ID and unsupported-version fixtures are schema-valid test vectors and remain awaiting exact-head contract CI execution.
- Workflow definition is active, push-triggered on this branch, read-only (`contents: read`), credential-free, and runs Python semantic checks followed by independent Ajv schema/fixture checks. No workflow configuration change or rerun was made; the pending run exposes no job ID to rerun.


## Exact-head CI resolution — 26 December 2026

- Contract workflow [51977125400](https://github.com/PeareMichael/Syntax/actions/runs/51977125400) completed successfully on exact head `8a4057e8f63d1278c57aa19cedef2eb0c5ec2678`. Python Draft 2020-12 schema/semantic validation and independent Ajv schema/fixture cross-check both passed.
- Python output explicitly passed semantic rejection for `manifest.invalid-unknown-capability.json` and `manifest.invalid-unsupported-capability-version.json`; it also passed all 11 semantic-negative manifest fixtures, publisher-binding match/rejection vectors, and the 42-case hostile-archive index. Ajv independently accepted all 11 semantic-negative fixtures as schema-valid and validated the four schemas, catalogue instance, positive/negative-schema fixtures and publisher-binding document schemas.
- Android no-emulator workflow [51977125344](https://github.com/PeareMichael/Syntax/actions/runs/51977125344) completed successfully on the same exact head: JDK/SDK setup, Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup passed.
- Neither workflow assembled an APK or executed instrumentation, emulator or device tests. Contract evidence is schema/semantic-fixture coverage only; the hostile archive corpus is still not generated/executed, and no ZIP parser, publisher trust, package admission, broker, runtime or device security claim is made.
- These exact-head runs supersede the earlier queued/pending observation for run `51976611773`. The workflow queue recovered on the documentation follow-up head; no manual rerun or workflow configuration change was required.


## Installer manifest-boundary regression — exact-head verification (26 December 2026)

- Owner-added JVM regression `rejectsMissingOrMalformedVersionMetadataBeforeDownload()` in `app/src/test/java/com/pearemichael/syntax/BrowserUpdateInstallerPolicyTest.java` (commit `aa22f7ca34e020b1c0ce3b62e7737dbb56365a7a`, blob `086dbd1d7aaa8116e6faac914f5f5ab64f906e7d`) covers null manifest, zero/negative version code, missing/empty/path-like version name, blank asset URL and missing SHA-256 before download.
- Source review confirms `BrowserUpdateInstaller.validateDownloadManifest()` rejects these cases with `GeneralSecurityException`; production implementation was unchanged by this test-only commit.
- Exact-head Android no-emulator CI [51977383417](https://github.com/PeareMichael/Syntax/actions/runs/51977383417) passed on `aa22f7ca34e020b1c0ce3b62e7737dbb56365a7a`: JVM tests and Android instrumentation-source compilation passed, with setup, wrapper checksum, report upload and cleanup. No APK assembly or runtime instrumentation/emulator/device execution.
- Exact-head contract CI [51977383513](https://github.com/PeareMichael/Syntax/actions/runs/51977383513) also passed. This test-only addition does not establish Android runtime acceptance; B6, rendered visual/TalkBack, owner phone validation and approval-gated APK steps remain open.


## Installer manifest-boundary regression CI — 26 December 2026

- Added JVM policy regression `rejectsMissingOrMalformedVersionMetadataBeforeDownload()` in `app/src/test/java/com/pearemichael/syntax/BrowserUpdateInstallerPolicyTest.java`. It covers null manifest, zero/negative version code, missing/empty/path-like version name, blank asset URL and missing digest. Production installer code and both locked layouts are unchanged.
- Test commit: `aa22f7ca34e020b1c0ce3b62e7737dbb56365a7a`; read-back verified test-file blob `086dbd1d7aaa8116e6faac914f5f5ab64f906e7d`.
- Exact-head Android no-emulator CI [51977383417](https://github.com/PeareMichael/Syntax/actions/runs/51977383417) passed: JVM tests, instrumentation-source compilation, JDK/SDK setup, wrapper checksum, report upload and cleanup. Instrumentation sources were compiled, not executed.
- Exact-head contract CI [51977383513](https://github.com/PeareMichael/Syntax/actions/runs/51977383513) passed Python semantic/schema checks and independent Ajv schema/fixture cross-check.
- No APK was assembled; no instrumentation/emulator/device test, signing, merge, release, publication or deployment occurred. Runtime installer failure/recovery and rendered visual/TalkBack gates remain outstanding.

## Fast Execution — installer touch-target dimension acceptance (26 December 2026)

- Source review found that the existing installer dashboard acceptance helper asserted only the configured 48dp touch-target height. It did not assert the width dimension, so a narrow control could satisfy the helper despite falling short of Android's 48dp-by-48dp minimum touch-target expectation.
- Extended the shared installer acceptance helper to assert both dimensions. Fixed-width controls use their configured width; weighted or match-parent controls use their measured width after the Activity has rendered. Existing height validation remains unchanged.
- Test-only commit: `f233ad427f5309ff9471d4d4b619d1271b58f567`; read-back blob: `e2fdaa8dd52205066a813157c5beca521ca2b504`.
- Applied the same two-dimensional assertion to the browser primary-control acceptance helper for the menu, open-tabs, new-tab and address/search controls. Browser test commit: `cd3270dccedfd05984eea10e2bc2ff9a4cfaf537`; read-back blob: `3a4d90fc4d90386b85071dcdb7ffd45de72c0a97`. This closes the same width-check gap in the browser acceptance source without changing browser layout or controls.
- This strengthens the acceptance assertion only; it does not change either locked layout or production UI. Exact-head Android no-emulator CI and contract CI are required before claiming compilation/validation for this change. Instrumentation execution and rendered-device/TalkBack acceptance remain outstanding.
- No APK assembly, emulator/device test, signing, merge, release, publication or deployment.

## Fast Execution — two-dimensional touch-target CI confirmation (26 December 2026)

- Installer dashboard acceptance now checks both configured 48dp height and actual/configured width for its interactive controls. Browser primary-control acceptance applies the same two-dimensional assertion to the menu, open-tabs, new-tab and address/search controls.
- Installer test commit `f233ad427f5309ff9471d4d4b619d1271b58f567`, blob `e2fdaa8dd52205066a813157c5beca521ca2b504`; browser test commit `cd3270dccedfd05984eea10e2bc2ff9a4cfaf537`, blob `3a4d90fc4d90386b85071dcdb7ffd45de72c0a97`.
- Both test files and this milestone record were read back from exact branch head `20d4867b4f15fc82b9a97a53d795f82b3972a19e`; documentation blob `9c874a089f7efe9efe6d2b64a880b525f4ef6067`. Branch comparison confirms the active branch currently matches that exact head.
- Exact-head Android no-emulator CI [51992227849](https://github.com/PeareMichael/Syntax/actions/runs/51992227849) passed. JDK/Android SDK setup, official Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all succeeded.
- Exact-head plugin contract CI [51992227837](https://github.com/PeareMichael/Syntax/actions/runs/51992227837) passed Python schema/semantic validation and independent Ajv cross-check.
- These runs do not execute instrumentation tests, render the UI on a device, run TalkBack, assemble an APK or validate physical-device behaviour. Runtime installer acceptance and owner-run Galaxy A14 testing remain outstanding. Both approved layouts and production UI remain unchanged.
- No APK assembly, emulator/device test, signing, PR merge, release, publication or deployment.

## Fast Execution — browser control accessibility acceptance (26 December 2026)

- Source audit confirmed the browser's menu, open-tabs, new-tab and address/search controls have explicit content descriptions and click/editor actions in the existing locked layout.
- Strengthened the browser instrumentation acceptance test to assert those four controls are visible, enabled, clickable, focusable and expose non-empty accessibility descriptions, in addition to the existing 48dp-by-48dp touch-target checks.
- Test-only commit: `45e55190f2c77b75703c0eb6e7c537cb864fb4c6`; read-back blob: `67131317a613ae9712e73bbeff0a3343b9e390d4`.
- No production UI, layout, controls, dependencies or workflow changes. Exact-head no-emulator CI is pending for this new assertion set; instrumentation remains compile-only in that workflow and requires a separately approved runtime test environment.
- Both locked browser and installer layouts remain unchanged. No APK assembly, emulator/device test, signing, merge, release, publication or deployment.

## Fast Execution — browser accessibility acceptance CI confirmation (26 December 2026)

- Browser primary-control instrumentation acceptance now checks 48dp-by-48dp touch-target dimensions and, for menu, open-tabs, new-tab and address/search controls, visibility, enabled state, clickability, focusability and a non-empty accessibility description.
- Exact source/test commit: `45e55190f2c77b75703c0eb6e7c537cb864fb4c6`; test blob: `67131317a613ae9712e73bbeff0a3343b9e390d4`.
- Android no-emulator CI [run 51992527958](https://github.com/PeareMichael/Syntax/actions/runs/51992527958) completed successfully on that exact source/test commit. Android SDK platform-only setup, official Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all passed.
- Plugin contract CI [run 51992527962](https://github.com/PeareMichael/Syntax/actions/runs/51992527962) completed successfully. Python semantic/schema validation and independent Ajv cross-check passed.
- Instrumentation tests were compiled, not executed. These results do not prove rendered UI or TalkBack behaviour; those acceptance gates and owner-run physical-device validation remain outstanding.
- No production UI, locked layout, control order, dependencies or workflow changed. No APK assembly, emulator/device test, signing, merge, release, publication or deployment.

## Installer dashboard accessibility and recreated-UI cancellation acceptance — 26 December 2026

- Expanded `InstallerDashboardAcceptanceTest` to verify accessible names, visibility, focusability, enabled/disabled state and clickability for enabled primary actions, dashboard return navigation and all three tabs. Existing 48dp-by-48dp touch-target checks and disabled-action de-emphasis checks remain in place.
- Updated `cancellationAfterActivityRecreationKeepsPreviousPendingUpdate` to locate and click the actual visible **Cancel download** control on the recreated Activity. It now verifies the user-facing control dispatches cancellation before checking that the replacement archive is discarded and the previous verified URI, version and digest remain recoverable.
- Test-only commits:
  - Dashboard accessibility: `7521f22960911d99e5400fb0af17393a0cae9479`; read-back blob `d0c64e76e59f44aa0105686e67611efcd511c04e`.
  - Recreated-UI cancellation: `e0a42031a135ea480f04bd8bc10d21ee938d41f8`; read-back blob `73c01c2e525e7139a729883b4888aa2b41eeeb33`.
- Exact combined source/test head `e0a42031a135ea480f04bd8bc10d21ee938d41f8` passed no-emulator Android CI [run 51992805438](https://github.com/PeareMichael/Syntax/actions/runs/51992805438): SDK platform-only setup, official Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all passed.
- Plugin contract validation [run 51992805432](https://github.com/PeareMichael/Syntax/actions/runs/51992805432) also passed its semantic/schema validation and independent Ajv cross-check.
- Important limit: Android instrumentation tests were compiled, not executed. This does not prove runtime TalkBack behaviour, rendered touch-target dimensions, Activity recreation or cancellation on a device. Runtime acceptance and owner-run physical-device validation remain outstanding.
- No production source, UI resources, control order, dependencies or workflows changed. Both approved browser and Installer & Updates layouts remain locked and unchanged. No APK assembly, emulator/device test, signing, merge, release, publication or deployment.
- Progress remains evidence-conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95%; runtime acceptance 0%; owner phone validation pending.

## Follow-up installer accessibility audit — 26 December 2026

- Audit found a weakness in the installer touch-target helper: the initial dashboard deliberately keeps the Cancel button `GONE`, but the helper tried to infer its width from a zero measured width. Updated the test helper to use the measured parent width for `MATCH_PARENT` controls, allowing a hidden full-width control to be checked against its configured 48dp height without treating its unmeasured own width as zero.
- Added the missing accessible-control assertion for the Security panel's **Back to overview** action.
- Strengthened the recreated-download cancellation test to inspect the actual visible Cancel button on the recreated Activity: visible, enabled, clickable, focusable, non-empty accessible name and measured width/height of at least 48dp, before dispatching its click.
- Test-only commits:
  - Dashboard helper and navigation check: `4a20109fc145fc090b772577372a90d8c9a02f9b`; blob `f65f34a74c46390df000ffe78f2e3fddc57eb110`.
  - Active cancel-control acceptance: `a6250f436e6f810649a79ae3eb9dc1a4049a91c9`; blob `325367c6d34ea585662de4637daafa4016310606`.
- No production source, layouts, UI resources, dependencies or workflow files changed. The previous exact-source no-emulator CI passed at `e0a42031a135ea480f04bd8bc10d21ee938d41f8`; no CI run has yet been returned for the newer helper/assertion commits, so these new changes are **not yet CI-verified**.
- Runtime instrumentation, TalkBack, actual rendered touch-target behaviour and physical-device acceptance remain pending. No APK assembly, emulator/device test, signing, merge, release, publication or deployment.
- Progress remains conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95% (prior verified CI only; new commits pending CI); runtime acceptance 0%; owner phone validation pending.

## Fast Execution — installer/browser layout-timing and UI-thread-safe acceptance — 26 December 2026

- Follow-up audit identified a timing weakness in measured touch-target checks: Activity-monitor launch observation does not itself guarantee the first layout pass has completed. Added `Instrumentation.waitForIdleSync()` after installer-dashboard and browser Activity launch before measuring controls.
- The recreated installer cancellation test now waits up to five seconds for the actual Cancel control to receive non-zero measured dimensions before enforcing its 48dp-by-48dp rendered-size assertions.
- A second review found the recreated Cancel control was being located and its dimensions read from the instrumentation thread. Moved view-tree lookup and all measured-size reads onto the Android main/UI thread; the click and remaining view assertions also execute on that thread.
- Test-only commits:
  - Recreated Cancel layout wait: `ba11167625d270a839367fca98a3dfd2bb7bb4be`; blob `55b0e2e3deebfcea6e847c7d22d547f6871d33da`.
  - Installer dashboard layout synchronization: `c002053e9d8e5775cdd4018473d4351c99168385`; blob `68e2a4010cacce4c3548336e26603c3f9c9e6824`.
  - Browser control layout synchronization: `5e8972726bec3bfd75400bd879449a26c0f06240`; blob `4b89b139f3d4902e2e935b9f3a31b59e6fe5a1fb`.
  - UI-thread-safe Cancel lookup/read: `1d3a7af19cc1962012657a433c0c49e7b8055385`; this intermediate revision's Android instrumentation-source compilation failed in [run 51993394472](https://github.com/PeareMichael/Syntax/actions/runs/51993394472). The job-log endpoint was unavailable, so no unsupported diagnosis is recorded.
  - Follow-up compile correction: `085a1e5c8ca014ba8d68655056653c9f0f6d681c`; test blob `66f7142b3fd49db279db2044496fc18a6dcb7540`.
- Exact final source/test head `085a1e5c8ca014ba8d68655056653c9f0f6d681c) passed Android no-emulator CI [run 51993491715](https://github.com/PeareMichael/Syntax/actions/runs/51993491715). Job `unit-tests` completed successfully: Android SDK platform-only setup, official Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all passed.
- Exact same head passed plugin contract validation [run 51993491648](https://github.com/PeareMichael/Syntax/actions/runs/51993491648): Draft 2020-12 semantic/schema validation and independent Ajv cross-check passed.
- The immediately preceding source/test head `5e8972726bec3bfd75400bd879449a26c0f06240` also passed Android no-emulator CI [run 51993247692](https://github.com/PeareMichael/Syntax/actions/runs/51993247692) and plugin contract validation [run 51993247659](https://github.com/PeareMichael/Syntax/actions/runs/51993247659). The later final-head runs above include the UI-thread correction.
- These workflows do not execute instrumentation tests, run an emulator/device, assemble APKs or establish TalkBack/runtime behaviour. Both approved browser and Installer & Updates layouts, production source, UI resources, control order, dependencies and workflows remain unchanged.
- Progress remains evidence-conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95%; runtime acceptance 0%; owner-run phone validation pending.
- No APK assembly, emulator/device test, signing, merge, release, publication or deployment occurred.

## Fast Execution — cancellation pending-state accessibility — 26 December 2026

- Further lifecycle/UI audit confirmed the Cancel action intentionally transitions to a disabled pending state while the worker safely completes cancellation. Extended `cancellationAfterActivityRecreationKeepsPreviousPendingUpdate` to verify the real recreated-dashboard control dispatches the action, then waits for the main-thread update and asserts that the Cancel control becomes disabled and the polite status text announces `Cancelling download safely…` before releasing the synthetic worker.
- Test-only commit: `27fc9b77b87b0df482fca8c46d11b6ffdf3752c7`; installer lifecycle test blob `5957202d641cf7e3d06ca6fbd0f00a3590267266`.
- Source/test head `27fc9b77b87b0df482fca8c46d11b6ffdf3752c7` triggered Android no-emulator workflow [run 51993826807](https://github.com/PeareMichael/Syntax/actions/runs/51993826807). At documentation time, the JVM unit-test step was still running; Android instrumentation-source compilation had not started. Therefore this new assertion is not yet CI-verified.
- The same head's plugin contract validation [run 51993827090](https://github.com/PeareMichael/Syntax/actions/runs/51993827090) completed successfully, including Draft 2020-12 semantic/schema checks and independent Ajv cross-check.
- Earlier documentation-only commit `505e27d7949f140069bc8686d7e85204bd27b43d` was also validated by Android no-emulator run `51993612419` (JVM unit tests and instrumentation-source compilation both passed) and contract run `51993612439` (passed). Those runs validate the previous source/test head, not the new cancellation-pending assertion.
- Audits found no evidenced production-code defect in the inspected installer session ownership/persistence flow or browser tab-session recovery/accessibility checks that justified changing production code. No production source, UI resources, control order, dependencies, workflows or either locked layout changed.
- Progress remains conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95%; runtime acceptance 0%; owner-run phone validation pending.
- Instrumentation runtime, TalkBack and physical-device acceptance remain unverified. No APK assembly, emulator/device test, signing, merge, release, publication or deployment.

## Fast Execution — CI confirmation and source audit — 26 December 2026

- Recovered branch `fix/installer-retained-state-lifecycle`; PR #19 remains open, draft and unmerged. At audit start, branch head exactly matched `c6e8723c924412bc4b915eb06e82d7eb144274f7`.
- The documentation commit's fresh Android no-emulator workflow [run 51993959883](https://github.com/PeareMichael/Syntax/actions/runs/51993959883) completed successfully. Android SDK platform-only setup, official Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup all passed. No emulator, instrumentation runtime execution or APK assembly was performed.
- The same commit's plugin contract workflow [run 51993959956](https://github.com/PeareMichael/Syntax/actions/runs/51993959956) completed successfully: Draft 2020-12 schema/semantic validation and independent Ajv cross-check passed.
- The passing Android run includes the cancellation pending-state assertion from source/test commit `27fc9b77b87b0df482fca8c46d11b6ffdf3752c7` (installer test blob `5957202d641cf7e3d06ca6fbd0f00a3590267266`). The earlier run `51993826807` reached successful JVM and instrumentation-source compilation steps but was cancelled during workflow cleanup after the subsequent documentation push; it is not counted as an overall pass.
- Read-only source audit at this checkpoint recorded these exact blobs:
  - Installer lifecycle and retained-state implementation: `InstallerActivity.java`, `6046299dacd75fe21ca5e57ea449f3add7aba606`.
  - Browser tab/session and lifecycle implementation: `MainActivity.java`, `6b752a6d2be78f04d1cb57a78a50fd94a055dbc3`.
  - URL validation, eight-tab bound and selected-index recovery: `BrowserTabSessionStore.java`, `8f36c6bb1ed48df1d2b32b7f2f8a404b3a2278c6`.
  - Browser engine/accessibility acceptance source: `BrowserEngineSmokeTest.java`, `b93d52f20a33ac909456d326958183dd6dc2365f`.
  - Recreated installer cancellation acceptance source: `InstallerActivityTest.java`, `5957202d641cf7e3d06ca6fbd0f00a3590267266`.
- Installer review covered application-context worker ownership, weak Activity attachment, configuration-change retention, cancellation/persistence locking, synchronous preference commit/rollback, and detach/cancel handling on Activity destruction. Browser review covered HTTP(S)-only session recovery, maximum tab count, selected-tab normalization, lifecycle/navigation saves, and callback cleanup on tab close/renderer recovery. Existing browser primary-control tests assert accessible names, focusability, clickability, visibility and minimum touch targets; installer acceptance covers dashboard actions and cancellation announcements.
- No evidence justified a production-code, resource, dependency or workflow change. Both approved browser and Installer & Updates layouts and their control order remain unchanged. No source/test change was needed in this audit pass.
- Progress remains evidence-conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95%; runtime acceptance 0%; owner-run phone validation pending.
- Instrumentation runtime, TalkBack and physical-device acceptance remain unverified. No APK assembly, emulator/device test, signing, merge, release, publication or deployment occurred.

## Fast Execution — browser tab accessibility correction — 26 December 2026

- Continued browser accessibility audit found a deterministic locator mismatch: `MainActivity.updateTabCount()` exposed a dynamic content description containing the tab count, while `BrowserEngineSmokeTest.browserPrimaryControlsMeetMinimumTouchTarget()` searched for the obsolete fixed string `Show open tabs`. This test could not locate the real tabs control after initialization.
- Corrected the production accessibility label to use singular grammar for one tab (`Show 1 open tab`) and plural grammar for multiple tabs (`Show N open tabs`). This changes only the accessibility description, not the approved browser layout, visible control order or control dimensions.
- Corrected the browser acceptance test to find the dynamic tabs description by prefix and assert that it contains a valid current count from 1 through 8. The remaining visibility, enabled, clickable, focusable, accessible-name and 48dp target checks remain in place.
- Production change commit: `37aca49f70383d25adfdaf171a32652bc736d8fe`; MainActivity blob `6b752a6d2be78f04d1cb57a78a50fd94a055dbc3`.
- Instrumentation test commit: `349018ae4b078ef7660059fe0b05d17b7ccec63f`; BrowserEngineSmokeTest blob `b93d52f20a33ac909456d326958183dd6dc2365f`.
- Plugin contract workflow [run 51994162501](https://github.com/PeareMichael/Syntax/actions/runs/51994162501) passed. Android no-emulator run [51994162530](https://github.com/PeareMichael/Syntax/actions/runs/51994162530) was cancelled before JVM tests or instrumentation-source compilation completed; its retry was also cancelled during Gradle cache setup. It is not counted as a pass. A later documentation push created the current validation run; record its final result separately.
- Installer lifecycle audit found no evidenced production defect requiring a code change. It covered application-context worker ownership, weak Activity attachment, configuration-change retention, cancellation/persistence locking, synchronous preference commit/rollback, and detach/cancel on Activity destruction. Browser tab-session review covered HTTP(S)-only recovery, the eight-tab bound, selected-index normalization, lifecycle saves, and renderer/tab callback cleanup.
- Progress remains evidence-conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95%; runtime acceptance 0%; owner-run phone validation pending.
- Instrumentation runtime, TalkBack and physical-device acceptance remain unverified. No APK assembly, emulator/device test, signing, merge, release, publication or deployment occurred. Both approved layouts remain locked and unchanged.

## Fast Execution — browser correction CI completion — 26 December 2026

- Latest source/test head `349018ae4b078ef7660059fe0b05d17b7ccec63f` was validated by Android no-emulator workflow [run 51994351537](https://github.com/PeareMichael/Syntax/actions/runs/51994351537): Android SDK platform-only setup passed; Gradle wrapper checksum passed; JVM unit tests passed; Android instrumentation test sources compiled; report upload and cleanup passed. No emulator, instrumentation runtime execution or APK assembly was performed.
- The same head's plugin contract validation [run 51994351461](https://github.com/PeareMichael/Syntax/actions/runs/51994351461) passed Draft 2020-12 semantic/schema validation and the independent Ajv cross-check.
- The earlier Android run `51994162530` was cancelled during Gradle cache setup and its retry was also cancelled before tests; neither is counted as successful. The completed passing run `51994351537` supersedes those attempts for the current source/test head.
- Documentation commit for this record: `916252b2ae1987c356d3a69e09140eb6edb9575f`; milestone document read-back blob `cfbc71a652bac82c6bac379ecb96d07ba0d59d4a` verified from the active branch. This is documentation-only; no source/test changes are included.
- Progress remains evidence-conservative: overall SYNTAX 0.2.3 66%; Installer/updater 83%; lifecycle acceptance 45%; installer regression coverage 96%; automated verification 95%; runtime acceptance 0%; owner-run phone validation pending.
- Android instrumentation sources compile, but the instrumentation tests themselves have not been executed. TalkBack and physical-device acceptance remain unverified. No APK assembly, emulator/device test, signing, merge, release, publication or deployment occurred.


## Fast Execution — browser corrupt-session recovery regression — 26 December 2026

- Added instrumentation regression coverage `tabSessionStoreRecoversFromCorruptAndMistypedPreferences` in `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java`. It verifies safe fallback recovery from malformed JSON, recovery from a wrong-typed tab-list preference, normalization of a wrong-typed selected index, clamping of an out-of-range selected index, and clamping of a negative selected index. The test restores the original SharedPreferences values in a `finally` block.
- The test-only repair commit `3fdb42db59a0e3405bd03db2434850bcb2dcf5ba` also restores the pre-existing `tabSessionStorePersistsValidUrlsAndSelectedTab` fixture after an earlier edit accidentally changed its list contents. The malformed Java string escaping in the new JSON fixture was corrected. No production source or UI layout changed.
- Android no-emulator workflow [run 51996440377](https://github.com/PeareMichael/Syntax/actions/runs/51996440377) completed successfully on source/test head `3fdb42db59a0e3405bd03db2434850bcb2dcf5ba`: Android SDK platform-only setup, Gradle wrapper checksum verification, JVM unit tests, Android instrumentation test-source compilation, report upload and cleanup all passed. No emulator was installed or run, no instrumentation test runtime execution occurred, and no APK was assembled.
- Plugin contract validation [run 51996440371](https://github.com/PeareMichael/Syntax/actions/runs/51996440371) also passed on the same head, including Draft 2020-12 semantic/schema validation and the independent Ajv cross-check.
- The earlier Android run `51996262323` failed only at Android instrumentation-source compilation because the test edit contained Java syntax errors. The failure was diagnosed from job logs; the existing persistence test fixture and new JSON fixture were corrected in `3fdb42db59a0e3405bd03db2434850bcb2dcf5ba`. The passing run above validates the corrected source. The preceding run `51996166843` had been cancelled during the earlier repair iteration and is not counted as a pass.
- The milestone document was updated after the passing CI result. This is documentation-only; both approved browser and Installer & Updates layouts remain locked and unchanged.
- Instrumentation runtime, TalkBack and physical-device acceptance remain unverified. Owner-run phone validation remains pending. No APK assembly, emulator/device test, signing, merge, release, publication or deployment occurred.


## Browser session mixed-type entry recovery — 26 December 2026

- Hardened `BrowserTabSessionStore.load()` so that entries from the persisted JSON tab array are accepted only when the JSON value is a string. Numeric, null, object, array, boolean and other non-string entries are ignored rather than coerced to strings and passed to the HTTP(S) address resolver. Valid string URL entries are retained in their original order; fallback and selected-index clamping remain in force.
- Added mixed-type fixture coverage to `tabSessionStoreRecoversFromCorruptAndMistypedPreferences` in `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java`. The regression fixture includes valid URL strings interspersed with a number, null and object; assertions verify only the two valid string URLs are restored in order and the selected index is clamped to the final restored tab.
- Production change: commit `7aed90efa7671b6eb0274e970374104311f0d2b3`, file `app/src/main/java/com/pearemichael/syntax/BrowserTabSessionStore.java`, blob `0ed5e3e079a9e41f6c4e349d5adb1ed121ba9363`.
- Regression test and corrected Java JSON fixture: commit `d5f5f31bd201e15cbce3a473b0ba47aca1aa8c31`, file `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java`, blob `01e51924ab3aa867679f5d7a210f3edef5ae4883`.
- Android no-emulator workflow [run 51996675552](https://github.com/PeareMichael/Syntax/actions/runs/51996675552) completed successfully on exact head `d5f5f31bd201e15cbce3a473b0ba47aca1aa8c31`. The JVM unit test step passed, Android instrumentation test sources compiled successfully, Gradle wrapper checksum verification passed, and JVM report upload succeeded.
- Plugin contract validation [run 51996675439](https://github.com/PeareMichael/Syntax/actions/runs/51996675439) completed successfully on the same head.
- Scope of evidence: the workflow ran JVM unit tests and compiled Android instrumentation test sources only. It did not execute instrumentation tests on an emulator or physical device, and it did not assemble an APK. Instrumentation runtime, accessibility/TalkBack and owner-run phone acceptance remain pending.
- This change does not alter either locked UI layout. No APK build/assembly, signing, emulator/device execution, merge, release, publication or deployment occurred.

### Browser session rejected-save regression — 26 December 2026

- Extended `tabSessionStorePersistsValidUrlsAndSelectedTab` in `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java` to cover null, malformed, unsupported-scheme and credential-bearing URL entries being filtered from a session save.
- Verified that an all-invalid replacement is rejected and that the previously persisted valid tabs and selected valid-tab index remain unchanged.
- Test-only commit: `cbc714a5afab7de9728902b3aa7eb23010db4249` (test file blob `1a45caac8c92f47a540eccbd568306e50f709379`).
- Android no-emulator CI run `51997092792`: completed successfully on the exact test commit. JVM unit tests passed and Android instrumentation test sources compiled successfully; no emulator/device instrumentation runtime was executed.
- Plugin contract validation run `51997092772`: completed successfully on the same exact commit.
- No production code or UI layout changed in this regression. APK assembly/signing, emulator/device testing, merge, release, publication and deployment remain outside this validation.

### Browser download tracking wrong-type recovery — 26 December 2026

- Hardened `BrowserDownloadStore.readIds()` to catch `ClassCastException` when the persisted `browser_download_ids` SharedPreferences entry has the wrong type. The store now fails closed with an empty tracked-ID list rather than allowing malformed preference metadata to interrupt browser download handling.
- Added `browserDownloadStoreRecoversFromWrongTypedDownloadIdsPreference` in `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java`. The regression writes an integer where the store expects its serialized string, verifies the read returns an empty list, and restores the original preference value in a `finally` block.
- Production fix commit: `8fca168b371df2e4a016de9def93d5ea24e123c4`; `BrowserDownloadStore.java` blob `74a850e36b3c334a75f24beb038c6398f55c81ea`.
- Regression test commit: `bf4c22dcdcd7cd5537b861690a9497fe4e3f0785`; final corrected test commit: `78097556edd0781d5120cdf5dcfc0e67218ec967`; `BrowserEngineSmokeTest.java` blob `5d6b26ac5e391e6cd7ce4a4ef81e30d201e3ebec`. The final test edit explicitly qualifies the Android `SharedPreferences.Editor` type.
- Android no-emulator CI [run 51997576208](https://github.com/PeareMichael/Syntax/actions/runs/51997576208) completed successfully on exact head `78097556edd0781d5120cdf5dcfc0e67218ec967`. Android SDK platform-only setup, Gradle wrapper checksum verification, JVM unit tests, Android instrumentation test-source compilation, report upload and cleanup all passed.
- Plugin contract validation [run 51997576207](https://github.com/PeareMichael/Syntax/actions/runs/51997576207) completed successfully on the same exact head, including Draft 2020-12 schema/semantic validation and independent Ajv cross-check.
- An earlier Android attempt on intermediate test commit `bf4c22dcdcd7cd5537b861690a9497fe4e3f0785` was superseded/cancelled after the final test type qualification was pushed. It is not counted as a pass or failure; the successful run above validates the final corrected head.
- Evidence scope: JVM unit tests ran and Android instrumentation sources compiled; instrumentation tests did not execute on an emulator or physical device. No APK was assembled. This storage recovery does not change either locked browser or Installer & Updates layout. No APK build/assembly, signing, emulator/device testing, merge, release, publication or deployment occurred.

## Installer failed-download retained-state regression — 26 December 2026

- Added `downloadFailureBeforePersistenceKeepsPreviousPendingUpdate` to `app/src/androidTest/java/com/pearemichael/syntax/InstallerActivityTest.java`.
- The synthetic download operation throws an `IOException` before producing a verified package. The regression verifies the worker reaches its finished failure state, publishes no new verified URI, and preserves the previously verified private archive plus its URI, version code, version name and SHA-256 preference metadata.
- Test-only commit: `74baace71d0906d1ae8f99bc263d88dabd9bf6bd`; test file blob read-back: `a915c3000bd84affa8f1645d74fe3b16a77a158c`.
- Android no-emulator workflow [run 52002690031](https://github.com/PeareMichael/Syntax/actions/runs/52002690031) completed successfully on that exact test commit. Job `unit-tests` passed; Android SDK platform-only setup, Gradle Wrapper checksum verification, `testDebugUnitTest`, `compileDebugAndroidTestJavaWithJavac`, JVM report upload and cleanup all succeeded.
- Independent plugin contract validation [run 52002690041](https://github.com/PeareMichael/Syntax/actions/runs/52002690041) also completed successfully on the same exact commit.
- Evidence boundary: JVM unit tests executed; Android instrumentation test sources compiled but the new instrumentation test was not executed. No emulator, physical-device test or APK assembly was run.
- No production code, layout resource, workflow configuration or Device 2 repository was changed. Both approved layouts remain preserved. No APK build/signing, merge, release, publication or deployment occurred.

## Installer failed replacement after Activity recreation — 26 December 2026

- Strengthened `activeDownloadWorkerSurvivesActivityConfigurationRecreation` to begin with an existing verified private update, recreate the Activity while a replacement download is in progress, then force the replacement operation to fail.
- The regression verifies the recreated Activity renders the failure status while the previous archive, FileProvider URI, version code, version name and SHA-256 metadata all remain recoverable.
- Test commit: `1d00bf036f58264d95f3a96337417054d847a5e1`; test file blob read-back: `4e65e354bda89df23c172602ca965d1a4fbd5459`.
- Android no-emulator workflow [run 52002997787](https://github.com/PeareMichael/Syntax/actions/runs/52002997787) completed successfully on that exact test commit. Job `unit-tests` passed; JVM unit tests and Android instrumentation-source compilation both returned `BUILD SUCCESSFUL`.
- Independent plugin contract validation [run 52002997832](https://github.com/PeareMichael/Syntax/actions/runs/52002997832) also completed successfully on the same exact commit.
- Evidence boundary: JVM unit tests executed; Android instrumentation sources compiled, but the Activity-recreation regression was not executed. No emulator, physical-device runtime or APK assembly was run.
- No production code or layout resource changed. Both approved layouts remain preserved. No APK build/signing, merge, release, publication or deployment occurred.


## SYNTAX 0.2.3 milestone completion recovery — 26 December 2026 (20:29 UTC)

- Recovered the authoritative Device 1 branch `fix/installer-retained-state-lifecycle` at exact head `bb00fb30da0e1709a95a6a4d783e7db6bb3c4e2d`. Pull request [#19](https://github.com/PeareMichael/Syntax/pull/19) remains open, draft and unmerged, targeting `feature/installer-full-ui-milestone`.
- Verified exact-head Android no-emulator workflow [52003135630](https://github.com/PeareMichael/Syntax/actions/runs/52003135630) completed successfully on that exact SHA. Its `unit-tests` job passed JDK/SDK setup, Gradle Wrapper checksum verification, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup. This workflow did not execute instrumentation tests, assemble an APK, or run emulator/device tests.
- The two latest installer regression additions remain test-source-only: `downloadFailureBeforePersistenceKeepsPreviousPendingUpdate` (commit `74baace71d0906d1ae8f99bc263d88dabd9bf6bd`) and the strengthened `activeDownloadWorkerSurvivesActivityConfigurationRecreation` (commit `1d00bf036f58264d95f3a96337417054d847a5e1`). Their respective exact-source Android runs [52002690031](https://github.com/PeareMichael/Syntax/actions/runs/52002690031) and [52002997787](https://github.com/PeareMichael/Syntax/actions/runs/52002997787) passed JVM tests and instrumentation-source compilation; neither executed the instrumentation tests.
- The last reproducible detailed arithmetic estimate in this document remains 71% overall (Installer/updater 84%, UI 65%, browser preservation 90%, PMS 69%, automated verification 97%, final acceptance/delivery 21%). Later test/source changes are not yet incorporated into a new complete arithmetic refresh. Any later continuation notes repeating 66% overall or older sub-workstream figures are superseded as estimates by the detailed 71% calculation, but 71% must itself be labelled the last formal calculation, not a freshly recalculated current percentage.
- PR [#20](https://github.com/PeareMichael/Syntax/pull/20) remains a separate open draft for Device 1 plugin-host contract reconciliation. Production plugin installation/execution and compatible host runtime integration remain unaccepted; Device 2's immutable contract must not be imported or changed implicitly.
- Current completion gates remain: finish evidence-backed source/CI acceptance; close the documented installer lifecycle runtime exercise only in an owner-approved environment (no emulator); complete rendered UI, touch and accessibility review; resolve the plugin-host compatibility/entry-point decision without changing the accepted baseline implicitly; then obtain explicit owner approval before one complete APK build/signing. The owner performs Galaxy A14 validation personally. Final sign-off follows that validation.
- Both approved layouts remain locked. Device 2 remains separate. No APK assembly/build, signing, emulator/device testing, merge, release, publication or deployment was performed in this checkpoint.


## Completion sprint — latest exact-head CI confirmation (26 December 2026)

- Documentation checkpoint commit `c94155f16cf58f0101f420aa882bcfab0b291603` passed Android no-emulator CI [run 52004434538](https://github.com/PeareMichael/Syntax/actions/runs/52004434538). The complete job succeeded: Android SDK platform-only setup, Gradle Wrapper checksum verification, JVM unit tests, Android instrumentation-source compilation, JVM report upload and cleanup. No emulator, instrumentation runtime execution or APK assembly occurred.
- The same exact commit passed independent plugin contract validation [run 52004434489](https://github.com/PeareMichael/Syntax/actions/runs/52004434489), including Draft 2020-12 semantic/schema validation and the independent Ajv cross-check.
- Both workflow runs are completed with conclusion `success`; these validate the documentation checkpoint and the source/test tree it references, not Android runtime behaviour.
- Source audit re-confirmed that the SYNTAX 0.2.3 milestone goal is the secure host-app updater/installer, dedicated Installer & Updates screen and coherent black-and-green app theme. The production plugin runtime is not one of the three explicit milestone deliverables. Keep the Device 2 SDK work and the Device 1 draft host-contract reconciliation separate; do not expand this milestone into implementing a new production plugin runtime.
- No new production defect was confirmed by the bounded installer lifecycle source review. The existing retained-session logic uses application context, weak Activity attachment, a shared cancellation/persistence lock, and preserves prior pending metadata on replacement-download failure. Additional runtime proof remains outstanding because instrumentation tests were compiled, not run.
- The latest verified CI checkpoint is now `c94155f16cf58f0101f420aa882bcfab0b291603`. The last formal arithmetic estimate remains 71% overall; it has not been freshly recalculated from all later source/test changes and must not be presented as a current exact percentage.
- Remaining gates: complete any remaining source-level installer/updater and UI acceptance gaps; perform owner-approved runtime/visual/accessibility validation without emulator use; obtain explicit owner approval for the complete APK build/signing; user-run Galaxy A14 validation; final acceptance and sign-off. No APK build/signing, emulator/device test, merge, release, publication or deployment occurred in this sprint.


## SPEED DEVELOPMENT source audit and progress-scope correction — 26 December 2026

- Recovered branch head `a1d2d4814752e6186dd3b32be53e85e4a96daeda`, PR #19 (open, draft, unmerged), and PR #20 (open, draft, unmerged). Device 2 implementation remains outside this session.
- On exact head `a1d2d4814752e6186dd3b32be53e85e4a96daeda`, plugin contract validation [run 52004589329](https://github.com/PeareMichael/Syntax/actions/runs/52004589329) completed successfully. Android no-emulator workflow [run 52004589337](https://github.com/PeareMichael/Syntax/actions/runs/52004589337) was still in progress at the time of this audit: JVM unit tests passed; instrumentation-source compilation was running. No final Android workflow conclusion is claimed here.
- Re-read `InstallerActivity.java`, `BrowserUpdateInstaller.java`, `InstallerActivityTest.java`, `InstallerDashboardAcceptanceTest.java`, `BrowserTabSessionStore.java`, shared theme resources and the manifest. The bounded review did not establish a reproducible new production defect that justified a source change. Existing source handles Activity configuration retention, weak Activity attachment, serialized cancellation/persistence, retained package URI/path validation and digest verification. Instrumentation acceptance tests include selected-tab state, accessible names/live-region status and 48dp bounds for the covered primary installer controls; these sources have not been runtime-executed.
- Corrected the milestone progress calculation scope: the five core Device 1 milestone workstreams are installer/updater, full UI, browser preservation, automated verification and final acceptance/delivery. The PMS coordination figure is separate and excluded from the core milestone average because production plugin runtime is not one of the three milestone deliverables and Device 2 remains separate. The recalculated core estimate remains approximately 71% (71.4% using displayed rounded workstream means; approximately 71.45% using unrounded component means). This remains an estimate, not acceptance sign-off.
- Updated the document's top-level checkpoint metadata to the actual verified branch head. No production source change was made in this bounded audit because no new source defect was confirmed. Both approved layouts remain locked.
- Remaining actual gates: latest Android workflow conclusion; any remaining source-level acceptance evidence; owner-performed runtime/visual/accessibility and installer validation after an explicitly approved APK build; owner Galaxy A14 testing; final sign-off. No APK build/assembly, signing, emulator/device test, merge, release, publication or deployment occurred.


## SPEED DEVELOPMENT acceptance audit — 26 December 2026

- Recovered Device 1 branch `fix/installer-retained-state-lifecycle` at source head `0d672906c84e3eeff3552601aedcb80cca4bdb94`; PR #19 remains open, draft and unmerged. Device 2 remains separate.
- Android no-emulator workflow [run 52004756497](https://github.com/PeareMichael/Syntax/actions/runs/52004756497) completed successfully on the exact source head above. All steps passed: JDK/Android SDK platform-only setup, official Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup.
- Plugin contract validation [run 52004756508](https://github.com/PeareMichael/Syntax/actions/runs/52004756508) completed successfully on the same exact source head.
- Re-audited the installer activity, updater engine, installer lifecycle tests, dashboard acceptance tests, manifest/FileProvider configuration, theme resources and no-emulator CI workflow. The test sources cover wrong-typed retained metadata, cancellation/persistence ordering, retained-package digest and URI rejection, exact private-file cleanup, expired-cache handling, failed replacement preservation, Activity recreation and dashboard tab/action/accessibility semantics. The updater re-verifies retained package digest, package identity, version and installed signer immediately before Android installer hand-off.
- No additional reproducible production defect or missing source-level acceptance case was established in this bounded review; no production source or UI layout changes were warranted. The locked browser and Installer & Updates layouts remain unchanged.
- The automated source checkpoint is green. Remaining unverified acceptance is rendered UI/dialog/menu/progress review and real installer/update runtime behaviour, plus owner-run Galaxy A14 validation. Emulator testing remains intentionally excluded. These runtime gates require the owner-approved APK build and the owner's own device test.
- No APK was assembled or signed; no emulator/device execution, merge, release, publication or deployment occurred. No approval gate was bypassed.


## Owner-approved milestone workflow update — APK-first device validation (26 December 2026)

**This section is the current authoritative sequencing rule for the remaining SYNTAX 0.2.3 milestone work. It supersedes any older wording elsewhere in this document that could be read as requiring device/runtime acceptance before APK production.**

### Stage 1 — Complete all work possible before APK production

- Continue source implementation and source-level review for the approved milestone scope.
- Complete and rerun automated JVM tests, CI checks, contract checks and Android instrumentation-test-source compilation.
- Complete static security, updater/installer lifecycle, browser-preservation and retained-state checks.
- Complete documentation, evidence reconciliation and acceptance-pack preparation.
- Review the two approved UI layouts and all available source-level theme, accessibility and Android 15 inset requirements without claiming rendered/runtime acceptance that has not been observed.
- Prepare a concise post-build runtime/device test plan and record all remaining runtime-only checks as pending.
- Do not run emulator tests; the owner has explicitly excluded them.
- Do not require or attempt physical-device testing before an APK exists.

### Stage 2 — Only after an APK has been produced

- APK build/assembly/signing remains gated by the owner's explicit approval. Do not start or dispatch the build/signing workflow before that approval.
- Once the approved APK is produced and made available, the owner downloads and personally tests it on their Samsung Galaxy A14 running Android 15.
- The owner-run validation covers installation and the relevant browser, Installer & Updates, updater, cancellation, retained-package recovery, failure/retry, Android installation-confirmation and UI behaviour.
- Record the exact APK/build identity, test outcomes and evidence. Treat unperformed or failed checks as pending/failed; do not claim acceptance without evidence.
- Fix confirmed defects, rerun applicable automated checks, and repeat owner-run validation as needed.
- Complete final milestone acceptance/sign-off only after the required post-APK validation evidence is recorded.

### Permanent working rules

1. Device testing is a **post-APK activity**, never a prerequisite to APK production.
2. Pre-APK progress must be measured against work that can genuinely be completed before a binary exists. Do not mark runtime, rendered-UI or physical-device acceptance complete based only on source review, JVM tests, CI or instrumentation-source compilation.
3. The user performs physical-device testing personally. The assistant must not claim to operate or test the user's phone.
4. No emulator testing is to be scheduled.
5. Explicit owner approval remains mandatory before APK build/assembly/signing. This sequencing update does not grant approval to build, sign, merge, release, publish or deploy.
6. Preserve both owner-approved layouts exactly and retain all existing project separation, security, signing-identity, publisher-trust and approval boundaries.
7. Continue autonomous, evidence-led development on all safe and authorised pre-APK tasks; prepare the post-APK test pack in parallel where useful. Do not pause otherwise useful work merely because device testing is not yet possible.

**Owner decision:** The owner confirmed: “Device testing should be left until after the APK is produced.” This staged workflow is adopted as the milestone's permanent working method unless the owner explicitly changes it.


## SPEED DEVELOPMENT — Phase 1 pre-APK closeout and Phase 2 test-pack preparation (26 December 2026, 21:07 UTC)

### Recovered authoritative state

- Repository: `PeareMichael/Syntax`.
- Working branch: `fix/installer-retained-state-lifecycle`.
- Current branch / PR #19 head before this record: `d7a4165f48be39671d37a7cd92a9a074b397ab81`; PR #19 remains open, draft, unmerged, targeting `feature/installer-full-ui-milestone`.
- Latest source/test commit: `43ab1ff7704232298c1808aeeb53fc9814e6742e`; the documentation-only head commit `d7a4165f48be39671d37a7cd92a9a074b397ab81` has this source/test commit as its parent.
- Device 2 remains a separate paused workstream. Its SDK/contract work is not imported and production plugin runtime is not a deliverable or gate for this milestone.

### Phase 1 — pre-APK checklist closeout

The complete defined Stage 1 checklist is closed for the current source checkpoint:

- Source implementation and bounded review: updater/installer lifecycle, retained package verification and recovery, cancellation/persistence ordering, browser preservation, approved screen structures, shared theme resources and Android 15 inset handling have been reviewed. No new reproducible in-scope production defect was established by this audit, so no speculative source change was made.
- Automated validation: Android no-emulator workflow [run 52004929956](https://github.com/PeareMichael/Syntax/actions/runs/52004929956) passed on exact source/test commit `43ab1ff7704232298c1808aeeb53fc9814e6742e`. The log confirms `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac` both completed with `BUILD SUCCESSFUL`; Android SDK platform-only setup and Gradle Wrapper JAR checksum verification also passed.
- Contract validation: independent plugin contract workflow [run 52004929954](https://github.com/PeareMichael/Syntax/actions/runs/52004929954) passed on the same exact source/test commit. Python Draft 2020-12 schema/semantic validation and the independent Ajv cross-check passed.
- Static security and UI source checks: retained package URI/path/digest/package/version/signer re-verification; cancellation and persistence locking; browser WebView restrictions; 48dp source-level touch-target checks; accessible labels/live-region source checks; shared theme token and static contrast checks are documented in the preceding checkpoints.
- Documentation and acceptance preparation: this checkpoint consolidates the latest exact source/test SHA, CI evidence, approval boundaries and the post-APK owner test pack below.

**Phase 1 status: 100% of the defined pre-APK checklist complete.** This is a stage-specific engineering closeout, not a claim that the entire milestone is complete. The successful workflow executed JVM unit tests and compiled Android instrumentation test sources; it did not execute instrumentation tests, render the UI, assemble an APK or validate Android runtime behaviour.

### Phase 2 — post-APK owner test pack (prepared; execution not started)

Only after an APK has been produced following explicit owner approval, the owner will test the candidate personally on the Samsung Galaxy A14 / Android 15. Record the exact APK filename, version, SHA-256, installed baseline version, device model/Android version, date, each result and supporting evidence.

1. Install/upgrade and launch: verify package identity, update path, Android's normal installation confirmation, successful launch and existing signing identity continuity.
2. Browser preservation: verify the approved browser layout, navigation/address entry, tabs, bookmarks, history, downloads, settings and privacy controls remain usable and unchanged.
3. Installer interface: inspect Overview, Package and Security panels; tab selection; Back-to-browser; enabled/disabled actions; progress, cancellation and status presentation.
4. Update security and download: check signed-manifest acceptance/rejection, official asset/redirect policy, download progress, digest/package/version/signer verification and rejection of invalid packages.
5. Cancellation and recovery: test cancellation before persistence, Activity recreation during download, failed replacement download, preservation of the previous verified package, and recovery after returning to the Installer screen.
6. Installation result and retry: verify Android install confirmation, success/cancel/failure outcomes, retry availability and reconciliation when the candidate or a newer version is already installed.
7. Visual/accessibility review: inspect dialogs, menus, progress, contrast in rendered context, 48dp controls, TalkBack names/announcements, scrolling and Android 15 status/navigation-bar/display-cutout insets.

Do not run emulator tests. Do not claim a check passed until the owner records its actual result. Fix confirmed defects, rerun relevant automated checks, and repeat owner testing as needed before sign-off.

### Two-phase progress accounting from this checkpoint

- Phase 1 pre-APK: **100%** — defined Stage 1 checklist complete and exact-source automated validation green.
- Phase 2 post-APK: **0%** — APK production and owner-run runtime/device acceptance have not started.
- Overall milestone: **50%** using equal phase weighting (Phase 1 50%, Phase 2 50%). This is intentionally not the old five-workstream 71% estimate.
- The Phase 2 test pack is prepared; preparation does not count as execution.

### Explicit boundaries retained

No APK build/assembly/signing was started or authorised by this checkpoint. No emulator or physical-device testing, merge, release, publication or deployment occurred. Both approved layouts remain locked. Device 2 remains separate and paused. PR #19 remains draft/open/unmerged.


## SPEED DEVELOPMENT — CI completion and latest state refresh (26 December 2026, 21:12 UTC)

### Latest authoritative read-back

- Device 1 branch `fix/installer-retained-state-lifecycle` points to `4279f1a2317a785691188a2d4375fa372391dc54`.
- PR #19 head matches that exact commit; PR #19 remains open, draft and unmerged, targeting `feature/installer-full-ui-milestone`.
- The commit range from source/test checkpoint `43ab1ff7704232298c1808aeeb53fc9814e6742e` to the current branch head contains documentation-only changes to this milestone record; no production source, dependencies, workflow, settings or build files changed.

### CI completion on latest branch head

- Android no-emulator workflow [run 52009280108](https://github.com/PeareMichael/Syntax/actions/runs/52009280108): **success**. SDK platform-only setup, Gradle Wrapper checksum verification, JVM unit tests and Android instrumentation test-source compilation all completed successfully. No APK assembly and no emulator were run.
- Plugin contract validation [run 52009280109](https://github.com/PeareMichael/Syntax/actions/runs/52009280109): **success**. Draft 2020-12 schema/semantic validation and independent Ajv cross-check completed successfully.
- Both workflow runs are tied to the documentation-only head `4279f1a2317a785691188a2d4375fa372391dc54`, whose source/test tree is unchanged from the verified source checkpoint `43ab1ff7704232298c1808aeeb53fc9814e6742e`.

### Refreshed progress

- Phase 1 pre-APK: **100%** — all defined pre-APK checklist items complete; both latest CI workflows passed.
- Phase 2 post-APK: **0%** — APK production and owner-run runtime/device validation remain unstarted.
- Overall: **50%** — equal weighting of the two defined phases.
- No newly evidenced defect or outstanding pre-APK acceptance task was found in this refresh. No source change was warranted.

### Boundaries confirmed again

No APK build/assembly/signing, emulator test, physical-device test, PR merge, release, publication or deployment occurred. Device 2 remains separate and paused. Both approved layouts and existing signing/publisher trust boundaries remain unchanged.

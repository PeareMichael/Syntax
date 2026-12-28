> **Historical record — superseded; do not use as the current test plan.** This checklist records the earlier `0.2.2` / versionCode `4` candidate and its historical CI artifact. It is retained for audit history only. The current Device 1 PMS/runtime acceptance authority is [PMS_RUNTIME_DEVICE_ACCEPTANCE.md](PMS_RUNTIME_DEVICE_ACCEPTANCE.md), which targets source candidate `0.2.6` / versionCode `8` (installed candidate identity must still be read from the device) and explicitly requires fresh per-test authorization for plugin execution. Do not install or test the historical artifact described below as part of the current milestone. The current updater workflow and release gates are documented in [UPDATE_MANIFEST_SPEC.md](UPDATE_MANIFEST_SPEC.md). Reconcile any historical device notes against fresh evidence from the designated device; do not assume that the older device details or test results describe the current candidate.

---

# SYNTAX Goal 0 — Galaxy A14 physical-device acceptance

Date updated: 25 December 2026  
Target device: Samsung Galaxy A14 4G, Android 15 / API 35  
Test route: physical phone only. Termux and emulator checks are not substitutes.

## Exact candidate under test

- Source branch: `feature/green-black-brand-refresh`
- Exact source commit used by the signed release workflow: `3c7191f794d71b342173347f2d846e488d3b30ca`
- Package: `com.pearemichael.syntax`
- Version: version code `4`, version name `0.2.2`
- Signed personal-use validation APK SHA-256: `6868d6f367d69716555e08e32f1c587b73d1a56b60f90453f85dbb6c73ef5699`
- Existing Android signing certificate SHA-256: `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`
- Workflow: [personal-use signed release run #51834460714](https://github.com/PeareMichael/Syntax/actions/runs/51834460714), completed successfully.
- Artifact: [ID 17868075260 — syntax-personal-use-signed-validation-apk](https://github.com/PeareMichael/Syntax/actions/runs/51834460714/artifacts/17868075260). Expires **26 December 2026 at 19:12 UTC**.
- Artifact ZIP SHA-256: `2e8bbe29960502eb67dc9c261be0514a08fee0ec4eb096a3ba01a4737d3b7b1a`.
- Artifact classification: signed personal-use validation candidate only. It is not a public release and does not mean Goal 0 is accepted.

The workflow checked out the exact source commit above; verified the existing Android signing identity and the existing updater publisher private key against their pinned public identities; ran JVM tests; assembled the signed release APK; verified package/version, alignment, signature and digest; generated and verified the signed update manifest; uploaded the artifact; and removed temporary key material from the runner. No key was generated or rotated.

**Important:** install only this signed release APK for the physical check. Do not install the debug-signed physical-device preparation bundle over the personal-use app. Do not uninstall the existing app merely to make an update fit; preserve app data and test an in-place upgrade where Android permits it.

## Physical-device browser and UI checks

Record each result as PASS, FAIL, or NOT RUN. Do not infer a pass from CI, source inspection, or earlier phone checks against a different version.

- [ ] Confirm the existing installed app's package and signer are compatible before upgrading.
- [ ] Install/upgrade using Android's normal package installer.
- [ ] Confirm Android reports package `com.pearemichael.syntax` and version `0.2.2`.
- [ ] Launch SYNTAX and confirm the main browser screen appears without a crash.
- [ ] Confirm the approved black background and green writing/controls are readable.
- [ ] Confirm the SYNTAX symbol is at the left of the address/search bar, the address/search field is centred, and the three-dot menu is at the far right.
- [ ] Confirm tabs are directly below the address bar and there is no Quick Access section.
- [ ] Confirm the home screen, overflow menu and navigation controls are laid out correctly without clipping.
- [ ] Open a normal HTTPS website.
- [ ] Enter a URL and a search phrase; confirm correct URL/search resolution.
- [ ] Open a second tab, switch between tabs, and close a tab.
- [ ] Verify Back, Forward, Refresh and the other existing browser actions.
- [ ] Save and reopen a bookmark.
- [ ] Open browsing history and confirm a visited page is recorded.
- [ ] Start and inspect a normal file download.
- [ ] Rotate the device and background/foreground the app; confirm the current tab remains usable.
- [ ] Confirm the app remains stable after repeated navigation and tab changes.

## Updater status and physical checks

The SYNTAX updater publisher trust anchor is now configured in the existing workflow environment and its private/public key match was verified in CI against the app-pinned public key. The workflow generated and signature-verified the signed update manifest. The manifest points to the planned GitHub release asset.

**The in-app update service is not yet operational for public discovery:** the matching APK and signed manifest have not been published together in a GitHub Release. Publication requires separate explicit owner approval. Do not treat the successful CI artifact as a published update.

After the matching APK and manifest are published with approval, perform these physical-device checks:

- [ ] Confirm SYNTAX discovers the published candidate from the configured official release source.
- [ ] Confirm a tampered or unsigned manifest is rejected.
- [ ] Download the release APK and confirm digest, package, version and installed signing-certificate checks pass.
- [ ] Confirm the restricted FileProvider URI is usable by Android's package installer and not exposed to unrelated apps.
- [ ] Exercise Android 15 unknown-app-sources permission settings and return to SYNTAX.
- [ ] Cancel the installer; confirm SYNTAX does not report success and offers retry/discard.
- [ ] Retry and accept the update; confirm Android's required confirmation UI is shown.
- [ ] On return, confirm SYNTAX verifies the installed package version before reporting success.
- [ ] Rotate/recreate the activity while the installer is pending; confirm pending state is retained.

## Evidence record

- Device model / Android version:
- Test date:
- Installed version before test:
- Installed version after test:
- APK SHA-256 verified on device:
- Browser/UI results (PASS / FAIL / NOT RUN):
- Updater results (PASS / FAIL / BLOCKED / NOT RUN):
- Failures / screenshots / diagnostics:
- Tester confirmation:

**Acceptance rule:** Goal 0 is not complete until the required physical browser/UI checks pass, the matching APK and signed manifest are published through the separately approved route, authenticated updater lifecycle checks pass on the Galaxy A14, and final owner acceptance is recorded. CI, a signed artifact, or source review alone is not physical-device acceptance.

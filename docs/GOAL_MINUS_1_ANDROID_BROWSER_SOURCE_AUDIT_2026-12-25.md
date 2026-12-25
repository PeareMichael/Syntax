# SYNTAX Goal -1 — Android Browser Source Audit (Initial)

**Snapshot date:** 2026-12-25  
**Source branch reviewed:** `recovery/browser-p1-test-and-build-gates`  
**Exact branch head:** `84f4c7a4648696d03ff0ffdfdb138120ec57df48`  
**Classification:** Implemented browser prototype; incomplete Goal 0 product; not yet canonical integration baseline.

## 1. Exact tree inventory

GitHub returned a complete, non-truncated recursive tree of **94 entries** for the recovery branch. It includes:
- Android Gradle project and wrapper.
- One Android manifest.
- One native browser Activity.
- Address resolver and navigation policy.
- One unit test class for each policy class.
- One Android instrumentation test class.
- Browser resources and theme.
- Three overlapping Android build/release workflows.
- Product/implementation/readiness documentation.
- Contract schemas, descriptors and fixtures inherited from the project baseline.

This branch tree does **not** contain a dedicated settings/preferences implementation, update-discovery/download/verification/installer module, plugin host/runtime, plugin installer, or diagnostics plugin implementation.

The contract/validation branch `fix/zip-probe-maven-invocation` has a separate complete, non-truncated 71-entry tree with architecture docs, validation tools and package probes, but no Android app source tree. The engine evaluation branch has a separate 48-entry tree. The eventual consolidated baseline must combine compatible contributions from these families rather than treating any one branch as the entire project.

## 2. Android project configuration

| Item | Observed value |
|---|---|
| Application ID | `com.pearemichael.syntax` |
| Namespace | `com.pearemichael.syntax` |
| minSdk | 26 |
| targetSdk | 35 |
| compileSdk | 36 |
| Java source/target | 17 |
| Android Gradle Plugin | 9.5.0 |
| Gradle wrapper distribution | 9.6.0 |
| versionCode | 1 |
| versionName | `0.1.0-foundation` |
| Unit test framework | JUnit 4.13.2 |
| Instrumentation | AndroidX runner 1.6.2; AndroidX JUnit 1.2.1 |

Exact reviewed blobs:
- `app/build.gradle`: `4eda067c8ed5239167a791139db4232515fe89ba`.
- root `build.gradle`: `1364976e2397ab487edd7a7bd3a537fc25073270`.
- `settings.gradle`: `9e10878c65d865c101cebb5f92b1680c9f326028`.
- `AndroidManifest.xml`: `0dc03d5602aee3317f0bd56798ab429741f8c771`.

Manifest observations: INTERNET permission only; application label/theme; `allowBackup=false`; cleartext traffic disabled; launcher Activity exported. No storage or broad package-install permission is requested in this foundation.

## 3. Browser implementation

### MainActivity
File: `app/src/main/java/com/pearemichael/syntax/MainActivity.java`  
Blob: `62fc4d237e0db35d7791fd8f60e19320ddae3651`  
242 lines.

Implemented in the inspected source:
- Native Android Activity with address input, Go action, back, forward, reload and home controls.
- Android System WebView as rendering engine.
- Loading progress indicator and address display updates.
- WebView session save/restore through `onSaveInstanceState` and `restoreBrowserState`.
- UI-thread browser operations and browser chrome sync.
- HTTPS-only navigation through `BrowserNavigationPolicy`.
- SSL errors are cancelled, not bypassed.
- File/content access disabled; mixed content blocked; Safe Browsing enabled; automatic JS popups and multiple windows disabled; third-party cookies disabled.
- Renderer-exit handling destroys the failed WebView and recreates the Activity.
- Modern system-bar/cutout insets handling and 48dp navigation touch targets.

Important boundaries/gaps observed directly in this file:
- There is **no settings screen or persisted settings store**. The source has no `SharedPreferences`, `getPreferences` or `getSharedPreferences` use.
- The WebView session is saved to Activity instance state; this is not equivalent to durable user settings or guaranteed session persistence across force-stop/restart.
- There is no browser update discovery, release/manifest client, download verification, APK identity check, or Android package-installer handoff.
- No download listener or download-management surface is present.
- No tabs, bookmarks, history UI, downloads UI, or private-session controls are implemented in this prototype.
- No plugin host/runtime or plugin management implementation is present.
- JavaScript is enabled for ordinary sites; this is a deliberate functional choice in the prototype and must remain part of the documented WebView threat/compatibility model.

### Address resolver
File: `BrowserAddressResolver.java`  
Blob: `5e8837ef5948648aa46abd0697ccef2fa724aab3`.

Observed behaviour:
- Blank input opens DuckDuckGo home.
- Plain words/whitespace become DuckDuckGo search queries.
- Domain input defaults to HTTPS.
- HTTP is upgraded to HTTPS.
- Non-web schemes become search queries.
- International DNS names are converted to IDN ASCII while preserving raw path/query/fragment.
- Credentials, malformed authorities, invalid ports and explicit empty ports do not pass through as a navigable URL.

### Navigation policy
File: `BrowserNavigationPolicy.java`  
Blob: `13a2ceade72daf391088f8684882f0dcbcc05f07`.

Observed behaviour: permits valid HTTPS URLs with a host and valid/no port; rejects HTTP, file, content, JavaScript, intent, mailto, credentials, malformed/relative URLs and invalid ports. The policy is wired into the production WebViewClient in the reviewed Activity.

## 4. Tests and coverage

### Unit tests
- `BrowserAddressResolverTest.java`, blob `5f0d8ef9c0d935bd0e3c1923559a8a841e5bddeb`: 21 focused JUnit test methods covering home/search, HTTPS defaults/upgrades, IDN, raw URL components, ports, IPv6, unsupported schemes, credentials, whitespace and malformed input.
- `BrowserNavigationPolicyTest.java`, blob `8ac22295e2c37497a3cc161331ec4109850f56c1`: 7 focused JUnit test methods covering valid HTTPS and rejected schemes/credentials/malformed ports/relative input.

### Instrumentation
- `BrowserEngineSmokeTest.java`, blob `8f1b3c2efafaaf611ccde059524bdc529f7bcf94`: one instrumentation test method with multiple assertions. It checks WebView settings, HTTPS policy, 48dp touch targets, API 35 system-bar insets, local HTML rendering, cleartext-link blocking, browser session restore and address/back-button synchronization, plus device/WebView probe logging.
- The recovery-branch test uses `Instrumentation.runOnMainSync` for WebView and view operations.
- The recovery-head test itself uses `Instrumentation.runOnMainSync` for WebView and view operations. The exact API 35 fix is therefore present in the recovery source, although that exact head has not yet been tested by CI.

## 5. Build and workflow assessment

The recovery branch contains three overlapping workflows:
1. `.github/workflows/android-browser-build.yml` — debug build and API 35 emulator test. The inspected recovery-head version still has a `push` trigger on `implementation/android-browser-foundation` and an unguarded build job. This is not acceptable for the final project operating rule requiring explicit approval before any APK build.
2. `.github/workflows/android-release-only.yml` — manual workflow dispatch with a required explicit approval choice, release unit tests, release APK assembly, real development-key signing, verification and artifact upload.
3. `.github/workflows/android-working-release.yml` — manual workflow dispatch with an explicit approval choice, JVM tests, release assembly, ephemeral test-key signing, API 35 emulator instrumentation, install/launch and artifact upload.

Exact workflow blobs:
- Android debug: `05ca6ca9a7f22e5e8912d2e57492cea30a7b838f`.
- Signed development release: `4b4f848fc8cc943e96fc10ec6dec9f65fbc59b5f`.
- Working release: `cad529b2e505fd7d343b4105fbe6784dc8011bdf`.

**Disposition:** preserve the release workflows and their approval design for review. The recovery-head debug workflow is unguarded and must not be selected. The `validation/api35-fix-manual-build-gate` branch contains a safer workflow with a required `workflow_dispatch` approval input and a job-level condition that skips push events; transplant that workflow only, while retaining the more complete recovery-head instrumentation test. The `safety/manual-approval-for-apk-ci` branch contains an earlier form of the same gate. Do not retain redundant workflows or any path that can build an APK without the exact explicit approval input.

## 6. Evidence classification

- Android project/source presence: **verified** by exact branch tree and read-back of source blobs.
- Browser UI and WebView implementation: **implemented, not yet accepted as integrated baseline**.
- Address resolver/navigation policy: **implemented**; 24 focused local JVM assertions were previously recorded, but this is not Gradle/JUnit or Android runtime evidence.
- JUnit tests: **present**; the latest observed CI run reports unit tests and debug APK assembly succeeded on commit `2c7229ac8b6d1802db7e06fb096e19924181385d`.
- API 35 emulator instrumentation: **not passing on the latest observed run**; step 10 failed in run `51682603387`. The failure root cause has not yet been established from logs.
- APK assembly: **passed on the exact commit in run `51682603387`**, but the overall workflow failed at emulator instrumentation. This historical build does not authorize a new build.
- Settings persistence: **not implemented in inspected source**.
- GitHub browser update path: **design/documentation exists elsewhere; no implementation found in the inspected Android app tree**.
- Plugin platform and Universal Diagnostics: **draft contracts/specifications and validation tools exist; production host/plugin implementation absent from the inspected app tree**.

## 7. Goal 0 gap list derived from source inspection

1. Add a minimal settings surface and durable settings persistence.
2. Implement GitHub update discovery from the approved release/manifest source.
3. Implement compatible release selection and metadata parsing.
4. Implement download lifecycle, temporary-file handling and integrity verification.
5. Implement package/application identity and signing-certificate continuity checks.
6. Implement the Android installer handoff with explicit user confirmation and post-install verification.
7. Add tests for update metadata, integrity failures, identity mismatch, interrupted downloads, installer handoff state and recovery.
8. Reconcile API 35 instrumentation fix and recover the latest failed run's cause.
9. Consolidate the build workflows behind exact explicit approval; no push/PR-triggered APK build.
10. Select and integrate the strongest browser code with the plugin/architecture/contract work without losing provenance.

These are identified gaps, not a new scope expansion. They are part of the already accepted Goal 0 acceptance target and the broader Goal -1 consolidation.

## 8. Next actions

- Review full `MainActivity` lifecycle and renderer recovery, including whether `recreate()` safely handles renderer loss.
- Inspect all resource/theme values and accessibility behaviour.
- Compare the address resolver follow-up branch and API 35 instrumentation branch line-by-line.
- Recover the exact failure reason from run `51682603387` logs if available; otherwise retain the unknown classification.
- Inspect the entire update-system and browser-product-defaults documentation against Goal 0 and the actual missing implementation.
- Produce requirement-to-source-to-test traceability before selecting a canonical integration branch.

## 9. Safety

This source audit was read-only. No source code, workflow, branch or PR was changed by the audit. No APK was built, no signing operation was performed, no secrets were read, and no branch or PR was merged or deleted.


## 10. Evidence correction after artifact inspection

The failure previously noted for run `51682603387` is now diagnosed. It occurred on the older implementation-branch commit `2c7229ac8b6d1802db7e06fb096e19924181385d`, not on the later recovery branch head reviewed for this source audit.

The uploaded artifact (ID `17808665757`) contains:
- Unit report: 12 resolver tests, 0 failures on the older branch commit.
- API 35 instrumentation report: 1 test, 1 failure.
- Exact cause: `WebView.getSettings()` was called on the instrumentation runner thread rather than the main/UI thread (test source line 58).
- Empty engine probe logcat.

The main-thread correction is present in the later API 35 fix/PR #5 and in the reviewed cumulative recovery-branch test source. The corrected recovery-branch head has **not** yet been validated by a new CI run. The 21 resolver tests and 7 navigation-policy tests visible in the recovery source are test source counts, not test execution results for that branch head.

Run `51665026405` is an earlier successful unit-test/debug-assembly run and did not execute Android emulator instrumentation. The exact current browser acceptance status is therefore: resolver/policy code and expanded tests exist; older API 35 instrumentation failure is explained and source-corrected later; exact recovery-head instrumentation remains unverified.


## 11. Additional reconciliation findings — 25 December 2026

### Bare host with port
The hardened recovery resolver correctly handles HTTPS defaults, HTTP-to-HTTPS upgrade, IDN, credentials and malformed ports, but it treats a bare host with an explicit port (for example `example.com:8080`, `localhost:3000` or `127.0.0.1:8080`) as an unsupported URI scheme and sends it to search. The separate `fix/address-bar-host-port` branch contains a narrow helper and tests for this case, but its resolver is older and lacks the later hardening. Preserve the recovery resolver and selectively transplant only the host:port detection and focused tests.

### Build approval workflow
- Recovery branch debug workflow blob `05ca6ca9a7f22e5e8912d2e57492cea30a7b838f` has a push trigger and no job-level approval condition.
- Safer workflow candidate: `validation/api35-fix-manual-build-gate`, blob `dfce689a78e9dba0b41232df900500b9bf1c47ec`. It requires the exact dispatch input `I explicitly approve this debug APK build and API 35 test run`; the job condition excludes push events.
- Keep the recovery-head instrumentation test blob `8f1b3c2efafaaf611ccde059524bdc529f7bcf94`, not the older test blob from the manual-gate branch. The recovery version includes the main-thread fix plus session-restore and UI assertions.

### UI and packaging gaps
- **Correction after integrated-source read-back:** all four navigation controls explicitly set content descriptions (`Back`, `Forward`, `Reload`, `Home`). The earlier note that reload/home lacked descriptions was incorrect and is withdrawn.
- No custom launcher icon resources are present in the inspected app tree.
- The address field uses URI-oriented input configuration while the resolver supports multiword search; verify keyboard usability for spaces on a real device.
- The home control currently opens DuckDuckGo. The local SYNTAX home page in broader product defaults is an assistant-selected later default, not a Goal 0 acceptance requirement.
- The manifest requests only INTERNET, disables backup and cleartext traffic, and does not request storage or package-install permissions.

### Exact source/test status
The original recovery branch had 21 resolver and 8 navigation-policy test methods. Goal -1 added four bare-host:port resolver tests, giving 25 resolver + 8 navigation-policy = 33 JVM tests, plus one API 35 instrumentation test method in source. Those source counts are not successful execution evidence. Run 51682603387 failed on the older implementation commit; the recovery-head test has not yet been executed in a successful exact-head CI run.


### Exact JVM test evidence

Run [51696414123](https://github.com/PeareMichael/Syntax/actions/runs/51696414123), job `159807045287`, passed on Goal -1 integration commit `8110f55ca69a75270aed0fdc530072ac7c2e2e85`. The JUnit artifact reports 25 resolver tests and 8 navigation-policy tests, all with zero failures/errors/skips. This was a JVM unit-test-only run, not an APK build or emulator test.


## 12. Integrated-source read-back and JVM verification — 25 December 2026

The Goal -1 branch contains the selected recovery-branch versions of `MainActivity.java`, `BrowserAddressResolver.java`, `BrowserNavigationPolicy.java`, the two JVM test classes, the API 35 instrumentation test and the explicit-approval build workflow. The 19 Android project/source files copied from the recovery branch were compared by blob SHA and matched exactly before the narrow host:port resolver/test change was applied.

The host:port enhancement preserves the hardened recovery resolver's HTTP-to-HTTPS upgrade, IDN/raw path/query/fragment handling, credentials rejection and invalid-port rejection. It adds recognition of bare DNS/localhost/IPv4 host:port input. Four regression tests cover DNS, localhost, IPv4 and an out-of-range port.

Exact JVM validation:
- Run [51696772098](https://github.com/PeareMichael/Syntax/actions/runs/51696772098), exact tested commit `1cac5b4293c4fa66f3126ed4bb863402551449c8`.
- JUnit artifact `17812249891` was downloaded and inspected.
- Resolver: 25 tests, 0 failures/errors/skips.
- Navigation policy: 8 tests, 0 failures/errors/skips.
- Total: **33/33 passed**.

Source-backed boundaries:
- All four navigation buttons have explicit content descriptions.
- WebView session save/restore uses Activity instance state only; it does not provide guaranteed durable session persistence across force-stop/restart.
- No persistent settings store, tabs, bookmarks, history UI, downloads UI, private-session controls, custom launcher icon or GitHub updater/installer exists in the inspected source.
- The address field uses URI input configuration; keyboard behaviour for multiword search still needs physical-device verification.
- Home currently opens DuckDuckGo; no custom SYNTAX home page is implemented.
- JavaScript and DOM storage are enabled for normal websites; file/content access is disabled, mixed content is blocked, third-party cookies are disabled, Safe Browsing is enabled, and SSL errors are cancelled.

The JVM run proves source-level Android unit tests only. It does not execute WebView on an emulator/device or prove Android instrumentation, installability, APK build, update delivery or plugin capability.


## 7. Goal -1 integrated-source review — 2026-12-25 01:07 UTC

This follow-up reads the actual files in `goal-minus-1/project-consolidation`, not only the earlier recovery branch.

### Exact integrated source and build configuration

| File | Blob SHA | Review result |
|---|---|---|
| `MainActivity.java` | `62fc4d237e0db35d7791fd8f60e19320ddae3651` | Same source blob as the reviewed recovery implementation |
| `BrowserAddressResolver.java` before port correction | `9876a39f199d87ffec4078fa098ce8bb424a5959` | Hardened resolver with IDN, raw URL component preservation and bare host:port handling |
| `BrowserNavigationPolicy.java` | `13a2ceade72daf391088f8684882f0dcbcc05f07` | Central HTTPS-only policy |
| `AndroidManifest.xml` | `0dc03d5602aee3317f0bd56798ab429741f8c771` | INTERNET only; cleartext disabled; backup disabled; launcher Activity |
| `app/build.gradle` | `4eda067c8ed5239167a791139db4232515fe89ba` | minSdk 26, targetSdk 35, compileSdk 36, Java 17, JUnit 4.13.2 |
| Root `build.gradle` | `1364976e2397ab487edd7a7bd3a537fc25073270` | Android Gradle Plugin 9.5.0 |
| `gradle-wrapper.properties` | `61252ad38073110f0efc7a7a7bf8367f27793429` | Gradle 9.6.0 distribution with pinned SHA-256 |

The application has no additional production library dependency in `app/build.gradle`; the declared dependencies are JUnit and AndroidX instrumentation runner/test support. The source UI is built programmatically in `MainActivity`.

### MainActivity behaviour confirmed by source read

- Address/search field, Go action, back, forward, reload and home controls; page-load progress.
- WebView state save/restore through Activity instance state. This is not durable preferences or guaranteed process-death session persistence.
- JavaScript and DOM storage are enabled for ordinary sites.
- File/content access and file-origin universal access are disabled; mixed content is blocked; Safe Browsing is enabled; automatic JS windows and multiple windows are disabled; third-party cookies are rejected.
- HTTPS navigation is enforced through `BrowserNavigationPolicy`; SSL errors are cancelled.
- Main-frame load errors produce a short user-facing error; WebView renderer exit destroys the failed instance and recreates the Activity.
- Modern system-bar and display-cutout insets are applied.

The earlier product gaps remain: no durable settings/preferences surface, local new-tab/home page, update discovery/download/integrity/package identity/installer handoff, download manager, tabs, bookmarks, history, private browsing, plugin host/runtime or diagnostics plugin. These are recorded as absent rather than silently counted as implemented.

### New correctness finding and correction — port zero

Review found that explicit port `0` passed the resolver's upper-bound-only check and the navigation policy's non-negative port check, even though the bare-host path already required ports 1–65535.

The Goal -1 branch now:
- Requires an explicit port to be in the inclusive range 1–65535 in `BrowserAddressResolver`.
- Requires an explicit port to be in the inclusive range 1–65535 in `BrowserNavigationPolicy`.
- Adds a resolver regression test requiring `https://example.com:0/` to become a search query.
- Adds a navigation-policy regression assertion rejecting `https://example.com:0/`.

Current corrected source blobs:
- `BrowserAddressResolver.java`: `74b0fea45c582fc20ddde0b6df764278c6fe3905`.
- `BrowserNavigationPolicy.java`: `ea4478dad373bae4c53199d8ba15e1d9af0d953e`.
- `BrowserAddressResolverTest.java`: `74c68dc4c1886a02745f0d19c928819cc575796e`.
- `BrowserNavigationPolicyTest.java`: `f6fe5b04b9cfd23b4b0cdd07bdf39ec0ebd900db`.

Exact-head JVM workflow [51698859913](https://github.com/PeareMichael/Syntax/actions/runs/51698859913) passed on `62a8b04ed98370def8bc1479dca49b3830846c86`. Downloaded JUnit artifact [17812859766](https://github.com/PeareMichael/Syntax/actions/runs/51698859913/artifacts/17812859766) was inspected:
- Address resolver: 26 tests, zero skipped/failures/errors.
- Navigation policy: 8 tests, zero skipped/failures/errors.
- **34/34 passed.**

The contract/reference workflow [51698859886](https://github.com/PeareMichael/Syntax/actions/runs/51698859886) also passed on that exact commit. The log records 28 structural rejections and 16 deferred package-stage cases, with all 16 deferred cases rejected at their expected later stage.

### Local key/build-output ignore guard

The Goal -1 branch had no root `.gitignore`. A standard ignore file was added at `.gitignore` to exclude Gradle/Android build output, local properties, generated APK/AAB bundles, local environment files and common local keystore/private-key formats. A recursive tree read returned 143 entries, was not truncated, and found no tracked APK/AAB/APKS, keystore, P12/PFX, PK8/P8, KEY or PEM files. This is a current-tree check only; it is not a complete historical secret scan.

### Verification boundaries

The 34/34 result is JVM-only. It does not execute `BrowserEngineSmokeTest`, build an APK, sign, install, launch on a device, or prove Android API 35 instrumentation. The source-level API 35 correction remains implemented but unverified on an emulator/physical device. No APK build or signing was performed during this follow-up.

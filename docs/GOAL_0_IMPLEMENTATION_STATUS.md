> **Historical Goal 0 snapshot — superseded for current Device 1 execution.** This document records the earlier browser-foundation branch and historical test evidence. It is retained for traceability, not as the live PMS/runtime work order. The current branch, candidate, acceptance gates and latest evidence are tracked in [PR #27](https://github.com/PeareMichael/Syntax/pull/27), [PMS runtime device acceptance](PMS_RUNTIME_DEVICE_ACCEPTANCE.md), and [the update manifest specification](UPDATE_MANIFEST_SPEC.md). Do not treat historical checkboxes or test results here as acceptance of candidate `0.2.4` / versionCode `6`.

---

# SYNTAX Goal 0 — Implementation Status

**Goal:** Native Android browser core  
**Repository:** `PeareMichael/Syntax`  
**Working branch:** `implementation/android-browser-foundation`  
**Latest verified browser source commits:** `e84700d09dad6d6dbfec1781a74300b9bf381efd` (IDN normalization), `390ddd843519339c3283f0131505e9df08391cc3` (resolver tests), `404411b51e167887ac6d21d941c473b6b4039b41` (WebView lifecycle), `46fcd4a222abd7660ae095301366a923f63fac5a` (lifecycle instrumentation), `c828dffc9ad6277d867fc8e9d14016bfa6e72b31` (HTTP browsing policy), and `7a3dc07a45477dbf09edfe92c3d8e0d5fac4db33` (HTTP policy instrumentation assertion), `3f2eeafe130b79d078c02be15899a49108ba0cd0` (host-and-port address parsing), `7f316cfb29a1ee6144e31595915b8a55006c1855` (host-and-port regression tests), `19019ce99428beea35f0477ab50249f3e03d9f58` (collision-safe download names), `eec9ff197596feb198550870a463497f8f47547a` (download-name instrumentation tests), `24b7b8810e919be5fc1fd7f823528afb9dfd62b9` (48-bit download-name suffixes), `f4de132e628d9d094b7b7f030e0e315b76998b4e` (suffix regression tests), `db0eb531ab7f88648cf9016a7663b95fc0de1994` / `4dad6c2d420c1941c7006f14a5c97f3708e5dad5` (stop-loading action and completion-state handling), and `f0bd8a4dea67ba0f2cd5f7eab2fa0f769fa3f5be` (browser-client-preserving lifecycle/render test) `da02976cd776a592a74f75119841ba76c7485203` / `559b41941ec69b19557c0bdb501d6d691211fe62` (latest approved governance/signing records)  
**Latest coordination record:** `14f5cba344b514df368c6687e6a5fdea72b879c5` (Device 2 V0.7 host handoff response; documentation only)  
**Status:** Active implementation; not accepted as complete.

## Source implementation present

- [x] Native Android Activity and Android System WebView browser shell.
- [x] HTTP(S) address/search resolution, home, back, forward, reload and stop-loading action. The reload control changes to an accessible Stop loading action while a page is loading, then returns to Reload on completion/error. Android cleartext policy explicitly permits user-requested HTTP pages; WebView mixed content remains blocked and sensitive site permissions remain HTTPS-only (manifest commit `c828dffc9ad6277d867fc8e9d14016bfa6e72b31`; stop control commits `db0eb531ab7f88648cf9016a7663b95fc0de1994` and `4dad6c2d420c1941c7006f14a5c97f3708e5dad5`).
- [x] Address bar distinguishes bare host-and-port inputs such as `example.com:8080` and `localhost:3000/path` from unsupported URI schemes; invalid ports and known non-web schemes remain rejected (resolver commit `3f2eeafe130b79d078c02be15899a49108ba0cd0`).
- [x] Internationalized domain names are normalized to ASCII/Punycode before navigation; invalid IDN hostnames remain rejected. Source and focused unit tests saved in commits `e84700d09dad6d6dbfec1781a74300b9bf381efd` and `390ddd843519339c3283f0131505e9df08391cc3`; execution of these new tests is pending.
- [x] Resolver regression tests added for domain/localhost ports, invalid bare ports and non-web schemes with numeric suffixes; the JVM resolver test file now contains 47 tests (test commit `7f316cfb29a1ee6144e31595915b8a55006c1855`).
- [x] Persisted homepage preference and validation.
- [x] Bookmark persistence, save/list/open/edit/delete.
- [x] History recording, listing and clear-all.
- [x] Up to 8 tabs, tab creation/switch/close and lazy URL-session restoration.
- [x] Android DownloadManager integration, download list/status, cancel and open completed file.
- [x] Sanitised, bounded, collision-resistant download filenames. Each download receives a unique suffix while retaining its file extension (source commit `19019ce99428beea35f0477ab50249f3e03d9f58`).
- [x] User-mediated camera/microphone/location prompts, optional remembered per-origin allow/block decisions, a site-permission management/revocation screen and Android runtime permission checks.
- [x] Sensitive camera/microphone/location permission requests are denied for non-HTTPS origins; remembered site decisions are stored only for HTTPS origins. Source and instrumentation assertion saved/read-back verified in commits `5cd608d3ff1609d16ca028a0904cecc4dae93498`, `63e711fb80aa6f3327b20cc3a5e9248fd58ed94c` and `9a3bd7caaae7566c4bf45eff749d5a3b09d4afeb`.
- [x] Device 2 V0.7 host-integration handoff reviewed and answered in `docs/coordination/DEVICE_2_V0_7_HOST_HANDOFF_RESPONSE.md` (commit `14f5cba344b514df368c6687e6a5fdea72b879c5`). The response confirms that the current Goal 0 branch does not provide a plugin runtime/bridge and keeps Device 2 host integration gated.
- [x] Clear browsing data action for WebView cache/form/history state, cookies, WebStorage, SYNTAX history and remembered site decisions; bookmarks/downloaded files retained.
- [x] WebView renderer-process termination recovery by replacing the affected tab and reloading its last URL.
- [x] WebViews receive `onPause()`/`onResume()` alongside the Activity lifecycle so background tabs also suspend and resume their WebView work. Source saved and read-back verified in commit `404411b51e167887ac6d21d941c473b6b4039b41`; runtime lifecycle verification remains pending.
- [x] GitHub latest-release discovery and strict signed-manifest verifier.
- [x] APK download verification, package/version inspection, installed-certificate comparison and Android installer handoff with user confirmation.
- [x] Owner decision: reuse the existing SYNTAX Android PKCS12 signing identity temporarily as the current Goal 0 APK signing identity; do not generate a replacement. Its GitHub Actions secret provisioning was previously verified separately on `main`: GitHub Actions run #3 / ID `51682328730`, job `159760552258`, completed successfully. Its redacted log confirms all five development secrets are present, the Android PKCS12 keystore opens with the configured alias/password and contains a private-key entry, and the Ed25519 PKCS#8 key matches its recorded public key. The workflow explicitly performed no APK build, signing, artifact upload or release. Development certificate metadata is recorded in `docs/keys/SYNTAX_DEV_ANDROID_CERTIFICATE.md` (copied to this branch in commit `291ff4403e20960bfbc2c323af8bdfe53aed72b5`). This temporary signing-identity decision does not itself authorize a build or signing operation. The recorded certificate fingerprint still needs to be matched against the actual keystore before signing. This key is not yet the browser update-manifest trust anchor; updater publisher-key configuration remains a separate task.
- [x] Architecture, data-lifecycle and update-manifest documentation updated.

## Tests and evidence

- [x] Instrumentation coverage added for homepage persistence/validation, bookmark CRUD/edit, history, tab-session persistence, download filename sanitisation and site permission remember/revoke.
- [x] API 35 instrumentation assertion added to verify that explicit HTTP browsing is enabled at the Android application policy layer while the existing WebView mixed-content restriction remains in force (test source commit `7a3dc07a45477dbf09edfe92c3d8e0d5fac4db33`); execution is pending.
- [x] API 35 instrumentation assertions added for collision-safe download destination names, extension preservation and filename length bounds (test source commit `eec9ff197596feb198550870a463497f8f47547a`); execution is pending.
- [x] Instrumentation assertion added to reject remembered permission grants for insecure HTTP origins; execution remains pending with the API 35 suite.
- [x] Instrumentation test source added for RSA-signed manifest verification, manifest tampering rejection and APK digest mismatch rejection.
- [x] JVM unit tests passed on earlier source snapshot: unit-test workflow run #11 passed on implementation commit `db37f2acfb0d391c80dff958e3241815b5324322`; run #12 also passed on the subsequent documentation/policy-only commit `16e933d222aa1045802c1c1c9a1789dbd524b2f6` (source unchanged). The later IDN normalization and test additions have not yet been executed.
- [x] Earlier unit-test-only run exposed an incorrect download callback override in `MainActivity`; corrected by moving download handling to `WebView.setDownloadListener` (commit `018705dea3e3a3778b554ca56e85e2a8e85cb51c`). The corrected source subsequently passed unit-test workflows #11 and #12.
- [ ] Current JVM unit-test suite executed successfully after the IDN and host-port changes.
- [x] Seven standalone Java resolver smoke probes passed for host:port, localhost:port/path, malformed port search fallback, unsafe numeric pseudo-scheme handling, IDN normalization and IPv6. These were direct `javac`/`java` probes against a standalone copy, not Gradle/JUnit or Android tests.
- [x] API 35 lifecycle smoke-test source now exercises Activity pause/resume and verifies that the WebView renders a second local page afterward without replacing the browser's own clients; it also checks the completed-page Reload accessibility action (test commit `f0bd8a4dea67ba0f2cd5f7eab2fa0f769fa3f5be`). Execution remains pending on the API 35 workflow.
- [ ] Instrumentation tests executed successfully on API 35.
- [x] Previous API 35 run #60 built and signed the debug APK successfully, then executed 4 instrumentation tests: 3 passed (homepage preferences, bookmark store, history store); 1 failed because `Instrumentation.startActivitySync` timed out waiting for the app main thread to become idle while launching `MainActivity`. This is a launch/idle timeout, not a failed WebView rendering assertion. Artifact report inspected; run was on older commit `afb61d05705dce22b9c99e5fd3767ae7c08b1ca0`, not current branch tip.
- [x] Updated the WebView smoke test to launch through an `ActivityMonitor` instead of `startActivitySync`, avoiding the unnecessary global main-thread-idle wait; change is saved and read-back verified in commit `cfa3067df6322d34cc82a4b315d49fa64301e88c`.
- [x] Further corrected the smoke test so Activity view lookup, WebView settings inspection and WebView client/load operations run on the Android UI thread; the launched Activity is captured as a final reference for the instrumentation callback. Saved and read-back verified in commit `4d74b5d5ac72c56d1bb350e21220c12fc9f050ef` and follow-up compile-safety correction `a3b78795f142251b80d4ed098cfd0f8f95f9a3c0`. These are test-source changes only; no emulator pass is claimed.
- [x] Corrected stale tab-session source documentation to describe the actual `MAX_TABS` limit (8), saved and read-back verified in commit `06454c4242c70422aaf2deaf3fcb0c151763fa81`.
- [x] Corrected browser history recording so failed main-frame navigations and subframe URLs are not recorded as successful top-level visits; per-WebView failure markers are cleared when navigation completes or a tab is destroyed. Saved in commit `830310d59571c32f0ec826e6461ccb0fe029ef6e` and lifecycle cleanup in `a364bf16dc64470f4527b10d7a729dc9fbafb7cf`; both source changes read-back verified.
- [ ] Run the JVM unit-test workflow once against the current source to validate IDN normalization and all existing resolver tests; then run the API 35 build/emulator workflow against the current branch when meaningful. Both workflows are manual-dispatch only; no workflow-dispatch action is available through the connected GitHub tools in this session.
- [ ] Browser flows visually and functionally checked on emulator.
- [ ] Physical Android installation and operation verified.
- [ ] Activity recreation, multi-tab lifecycle, WebView pause/resume and renderer-crash recovery verified at runtime (implementations are present in source).
- [ ] Accessibility and minimum-supported-API review completed.

Tests are not marked as passed until their actual result is inspected. Source-code changes and routine static review may continue autonomously. The current `docs/DEVELOPMENT_RULES.md` explicitly grants standing owner authorization for autonomous in-scope builds, tests and signing with the already-authorized existing key. This replaces older per-operation approval wording in this historical status record. Do not create or replace keys, change key custody, expose secrets, spend money, or bypass mandatory Android confirmation. Physical-device acceptance and public release distribution remain separate acceptance/security considerations.

## Remaining implementation

1. Configure the separate RSA publisher public key for the browser update manifest, then publish a signed manifest and matching APK release asset after the required signing/build approvals. The verified development Android keystore is for development APK identity; the separate Ed25519 development key is for plugin publisher tests. Neither is the RSA update-manifest public key currently expected by `BrowserUpdateManifest`.
2. Execute the signed update check/download/digest/package/signing-certificate/Android installer flow on an authorised test device.
3. Exercise renderer-process recovery and harden lifecycle behaviour with authorised runtime tests.
4. Exercise remembered per-origin site permission decisions, revocation and Android app-permission handoff.
5. Accessibility and compact-screen UI review (toolbar labels and touch targets have received source-level improvements, but no visual review has occurred).
6. Full Goal 0 acceptance checklist and evidence.

## Release/update trust blocker

A production update verifier fails closed until the official publisher public key is pinned in the app. The verifier, GitHub release discovery, APK digest/package/version checks and Android installer handoff are present in source. The key must be the public half of a release-signing key controlled outside the repository; never place a private signing key in source control. Until that trust anchor exists and a signed release manifest is published, no APK update can be authorised.

## Workflow and branch boundaries

- Implementation remains on `implementation/android-browser-foundation`; no merge to `main` is implied.
- The Android browser workflow remains manual-dispatch only; pushes must not automatically trigger APK builds or emulator tests.
- The JVM unit-test workflow is also manual-dispatch only to conserve Actions minutes; its latest recorded runs #11 and #12 passed. Do not trigger duplicate runs for documentation-only changes.
- Minimise GitHub Actions consumption: perform inexpensive/local checks first, batch related changes, inspect existing runs before dispatching, and use one targeted workflow run only when it provides meaningful new evidence. Avoid rerunning successful jobs or repeating equivalent runs. Prefer local execution where available; do not assume Actions minutes are unlimited or free.
- The latest implementation commits were checked for push-triggered workflow runs; none were returned. Both browser workflows remain manual-dispatch only. The current execution environment has Java 21 but no Gradle executable or Android SDK/ADB, so Gradle and emulator checks cannot be run locally here. The available GitHub connector has no workflow-dispatch action.
- Source changes are read back from GitHub after writes. Read-back proves repository persistence, not compilation or runtime correctness.

## Completion rule

Goal 0 is complete only when the source features, tests, signed update path, browser lifecycle, and acceptance evidence are all verified. Source presence and documentation alone are insufficient.

## CI dependency-throttling investigation — 25 December 2026

- GitHub Actions run #60, attempt 2 (run ID `51716242401`, job ID `159897951833`) was re-inspected from its job logs. It checked out commit `afb61d05705dce22b9c99e5fd3767ae7c08b1ca0`, not the then-current PR head `00ed3f15cbc5927c537a408cd19736568a882625`, and its event was `push`, not the specifically approved manual dispatch.
- The failure is confirmed as Maven Central HTTP 429 while Gradle requested `org.bouncycastle:bc-jdk18on-bom:1.80.2`. APK assembly, package/signature verification and API 35 emulator tests were skipped. The uploaded artifact contains only a small diagnostic log, not an APK.
- The Gradle setup action reported **“Gradle User Home cache not found”** and was configured **read-only**, so this attempt could neither reuse nor save a Gradle dependency cache. This is a CI cache configuration issue in addition to upstream Maven Central throttling.
- Workflow mitigation committed as `15a197ba527af21d02b9e68b9b01b43f18c781e9`: explicitly enable branch-scoped Gradle cache writes, retain partially populated dependency cache after failed attempts, and retry only transient repository/network failures (HTTP 429/5xx and connection timeouts/resets) up to three times with bounded 20s/40s backoff. Non-transient build/test failures still fail immediately.
- Workflow file read-back verified; current workflow blob is `29386be4089b8e1b9bbf5e4ce48ba633c1675d58`.
- This workflow-only change has not yet been executed. It does not prove a build, APK, unit-test or emulator pass. No new Actions run was triggered by the commit.
- The earlier one-run approval for commit `00ed3f15cbc5927c537a408cd19736568a882625` was superseded by the user's later explicit approval for one combined debug validation run on exact commit `8ee4b0dba83b3ffa599aa3b1f6549a4cc57ab00f`; see the exact-commit validation record below. Run #60 did not exercise either approval.


## Exact-commit validation and dispatch availability — 25 December 2026

- Rechecked the open draft PR #1: head remains `8ee4b0dba83b3ffa599aa3b1f6549a4cc57ab00f` on `implementation/android-browser-foundation`; base remains `main`. No merge was performed.
- Queried workflow runs for exact head `8ee4b0dba83b3ffa599aa3b1f6549a4cc57ab00f` with event `workflow_dispatch`: no runs were returned.
- Latest unit-test run #12 (run ID `51718756731`) completed successfully, but it is a push-triggered unit-test-only run on commit `16e933d222aa1045802c1c1c9a1789dbd524b2f6`, not the approved exact-head combined debug build. It does not validate APK assembly or API 35 instrumentation on the current source.
- The latest full debug-build run in branch history is not a successful exact-head validation; prior run #60 checked out an older commit and failed dependency resolution before APK assembly/emulator execution.
- The current combined debug-build workflow at `.github/workflows/android-browser-build.yml` is manual-only and read-back verified on the implementation branch (blob `29386be4089b8e1b9bbf5e4ce48ba633c1675d58`). A read of the same path on the repository default branch `main` returned HTTP 404: the workflow file is not present on the default branch. GitHub's documented `workflow_dispatch` behaviour requires the workflow file to exist on the default branch before it can be manually dispatched. See [GitHub workflow dispatch requirements](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow) and [REST dispatch permissions](https://docs.github.com/en/rest/actions/workflows#create-a-workflow-dispatch-event).
- The connected GitHub toolset exposes GET/read operations and rerun operations, but no create-workflow-dispatch action. No workflow was started by this check.
- The user has explicitly approved one combined debug validation run against exact commit `8ee4b0dba83b3ffa599aa3b1f6549a4cc57ab00f`, including standard automatic debug signing, JVM unit tests, debug APK assembly, APK metadata/debug-signature checks and API 35 emulator tests. This does not authorise production signing, publication, physical-device installation or merging to `main`.
- **Current blocker:** the approved run cannot be dispatched from the implementation branch while its workflow file is absent from `main`; the connected tool also cannot issue the required POST. Do not bypass this by pushing to `main`, merging PR #1, or changing approval boundaries. Resolve the workflow availability/dispatch route without spending another Actions run, then execute the already-approved exact-head validation.
- Goal 0 remains active and incomplete. Device 2 remains paused. Source changes and static review may continue, but the current IDN/host-port additions and API 35 suite still lack exact-head Gradle/emulator execution evidence.


## Update-check redirect hardening — 25 December 2026

- Static review found that the release/update HTTP client validated the final redirect host but did not explicitly require the final URL to remain HTTPS. A downgrade redirect to an otherwise allowed host could therefore pass the host-only check.
- Updated `BrowserUpdateChecker` to validate the final URL's scheme, host, user-info and port after redirects. API responses are restricted to `api.github.com`; release assets are restricted to `github.com`, `release-assets.githubusercontent.com` and `objects.githubusercontent.com`; HTTPS and default/443 port are required.
- Added six JVM unit tests covering trusted official endpoints, permitted signed asset query strings, HTTP downgrade rejection, wrong host/endpoint class, embedded credentials, unexpected ports and malformed URLs.
- Source file read-back verified: `app/src/main/java/com/pearemichael/syntax/BrowserUpdateChecker.java`, blob `4af31b08b7f1434995fb3e22e4e77c486d4e6d8f`.
- Test file read-back verified: `app/src/test/java/com/pearemichael/syntax/BrowserUpdateCheckerTest.java`, blob `8a97de02a1f7cb01decf82e812abc352f8a4455f`.
- This is source/test evidence only. No Gradle test, APK build or emulator run was started; the repository's explicit per-build approval gate and GitHub dispatch blocker remain in force.


## Autonomous Goal 0 continuation checkpoint — 25 December 2026

- User instructed the assistant to finish Goal 0 without asking for further input. Continue all work that can be completed within existing project boundaries; do not treat this instruction as approval to merge to `main`, publish/sign a production release, install on a physical device, spend money, or bypass repository governance.
- Rechecked the current branch head: `34f9d4c3ae486b7ae3030591889f4eaadae65eaa`. PR #1 remains open, draft, base `main`; no merge occurred.
- Queried `workflow_dispatch` runs for this exact head: none exist.
- Checked `.github/workflows` on `main`: the only workflow file there is `verify-development-secrets.yml`; it verifies development secret formats only and performs no checkout, compilation, APK build, or emulator testing. The Android browser build workflow is present only on the implementation branch. No existing default-branch workflow can safely be reused to validate the browser source.
- No GitHub connector action supports creating a new workflow dispatch. The available workflow actions are read, inspect, artifact download and rerun existing runs; rerunning an older run would validate its old commit, not the current source. No Actions run was started.
- Continued source audit found the updater's post-redirect check did not require HTTPS. Fixed `BrowserUpdateChecker.isTrustedFinalUrl` to require HTTPS, trusted endpoint class/host, no URL credentials, and default/443 port after redirects. Added six JVM tests for trusted endpoints, redirect downgrade, host/endpoint confusion, credentials, ports and malformed URLs.
- Exact source/test read-back verified: `BrowserUpdateChecker.java` blob `4af31b08b7f1434995fb3e22e4e77c486d4e6d8f`; `BrowserUpdateCheckerTest.java` blob `8a97de02a1f7cb01decf82e812abc352f8a4455f`.
- Existing instrumentation suite includes WebView security/render/lifecycle checks, homepage persistence, bookmark CRUD, site permission decisions, update manifest signature/digest checks, download filename safety, tab session restore and history behaviour. Those tests remain unexecuted against the current head.
- **Goal 0 acceptance remains blocked by missing current-head build evidence:** JVM test execution, debug APK assembly/metadata/signature checks, API 35 emulator execution, and visual/accessibility/runtime review have not been verified for current source. Source presence and older workflow successes are not substitutes.
- **Safe dispatch resolution:** cannot be completed with the currently connected GitHub capabilities without modifying the default branch or using a separate runner. Do not modify `main`, merge PR #1, force a push trigger, or rerun stale workflow results as a workaround. Keep this blocker explicit until an authorised dispatch route or approved local runner is available.
- Device 2 remains fully paused until Goal 0 is actually complete.

## Further static review checkpoint — 25 December 2026

- Re-read the current branch tip and confirmed it remains `28c7b83a216c236f54e24e0baad6e425b42a4f1f`; no source commits or Actions runs were introduced during this review.
- Reviewed `BrowserUpdateInstaller` and `BrowserUpdateManifest`: the updater fails closed when the publisher key is absent; it verifies the manifest signature, APK digest, package ID, version name/code and equality of the APK signing-certificate set with the installed app before exposing the DownloadManager content URI to Android's user-confirmed installer. The download loop enforces a 250 MiB limit and removes failed/timed-out downloads. This is source inspection, not an executed update-flow test.
- Reviewed `SitePermissionStore` and its instrumentation coverage: remembered decisions are limited to HTTPS origins and the three supported permission types (camera, microphone, location); the store strips path/query from the origin and supports revocation. Existing instrumentation source exercises allow/revoke and rejects HTTP/file origins. Runtime permission prompt cancellation/navigation races still need device/emulator exercise before this area can be accepted.
- Reviewed `BrowserDownloadStore`: downloads are routed to the app-specific external-files Downloads directory, names are sanitised and bounded, and unique suffixes avoid collisions. Cookie forwarding is retained for authenticated downloads; redirect behaviour and cookie scope need runtime/security verification before treating this as fully accepted.
- Rechecked the current execution environment: Java 21 is available, but no Gradle executable, Android SDK, ADB or mounted project Gradle wrapper is available. Therefore no local Gradle/JUnit, APK or emulator validation was possible.
- No additional source defect was confirmed strongly enough to justify a speculative code change. The next safe engineering work is to obtain a supported exact-head build/test runner and complete focused runtime checks, especially permission prompt cancellation, download redirects, tab recreation and compact-screen accessibility.
- No workflow dispatch was attempted. The existing exact-head validation approval and the documented default-branch workflow availability blocker remain unchanged. No change to `main`, PR merge, push-trigger workaround, physical-device installation or production release action was performed.
- Device 2 remains paused; this review did not start plugin SDK implementation or integration.

## Site-permission cancellation hardening — 25 December 2026

- Static review found a cancellation race in the WebView permission callbacks: a site could cancel a camera/microphone or geolocation request while the SYNTAX confirmation dialog was still visible, and the stale dialog's later Allow action could continue processing that request.
- Updated `MainActivity` to retain the active media request and geolocation callback from the start of the prompt flow, check request identity before accepting dialog actions, dismiss superseded prompts, and clear pending state after denial, cancellation, runtime permission completion, prompt hiding and Activity destruction.
- A remembered geolocation denial now clears its pending callback immediately instead of leaving a stale callback registered.
- The media and location dialog cancel paths now fail closed. A cancelled WebView media request is not granted when a later Android runtime permission result arrives because the active request reference has already been cleared.
- Source read-back verified: `app/src/main/java/com/pearemichael/syntax/MainActivity.java`, blob `2ceacfc51470d763e3733b422e6093c81f6c9572` (follow-up commit `2d832aef527f5401cd665cc064865877636cca73`; initial race hardening commit `a92cd55ea545bc512ea2e6d6eaae740927c39281`).
- This is a static source correction only. No Gradle/JUnit, APK, emulator or physical-device test was run. The existing API 35 instrumentation suite still needs focused coverage/execution for media and location prompt cancellation, supersession, remembered denial and Activity destruction.
- No workflow was dispatched; no Actions minutes were consumed. No change to `main`, PR merge, production signing, physical-device installation or Device 2 work occurred.

## Runtime permission prompt serialization — 25 December 2026

- Follow-up review identified a second-order race: even after a WebView permission request is cancelled, Android's OS-level runtime permission dialog can remain open. A new site request arriving before that dialog returns must not inherit the older dialog's result.
- Added explicit in-flight guards for media and location runtime permission requests. While an Android runtime prompt is outstanding, a second WebView request of the same permission family is denied rather than replacing the callback that the pending OS result will resolve.
- The in-flight flags are cleared when the matching Android permission result returns, including when the original WebView request has already been cancelled; the result is ignored if there is no active WebView callback. Activity destruction resets the guards.
- MainActivity source read-back verified at blob `d11b46bc0eb14912ea3fbe3b95a7cd1e414d8946`; source commit `959747d46cad5008c5099863ab0088cec8d7da0a`.
- The earlier dialog cancellation fixes are retained in the same source history. This remains static-review evidence only; no compile, JVM, API 35 emulator or device test has been executed for these changes.
- Required follow-up runtime tests: cancel WebView media prompt before tapping Allow; cancel while Android runtime permission UI is active; issue a second request before the first runtime result; repeat the same cases for geolocation; verify navigation, Activity destruction and prompt dismissal all fail closed.
- No Actions run or other paid workflow execution was started. Device 2 remains paused.

## Current branch checkpoint — 25 December 2026

- Current source head after the permission-cancellation hardening is `959747d46cad5008c5099863ab0088cec8d7da0a`. PR #1 remains open/draft with `main` as its base and tracks the latest documentation checkpoint. No merge occurred.
- Permission-flow source changes are on the branch through `959747d46cad5008c5099863ab0088cec8d7da0a`; latest MainActivity blob is `d11b46bc0eb14912ea3fbe3b95a7cd1e414d8946`. They address stale site-dialog actions, callback cleanup, and serialization of overlapping Android runtime permission prompts.
- The Goal 0 status record was read back after the current checkpoint update and its latest contents were verified.
- Queried workflow-dispatch runs for the latest source commit: none exist. No workflow run was started.
- Rechecked the execution environment: Java exists, but Gradle, Android SDK, ADB and a project Gradle wrapper are unavailable in this runtime. No local compile or emulator route is currently available.
- The default-branch workflow dispatch limitation remains unchanged: `.github/workflows/android-browser-build.yml` is on the implementation branch, not `main`; connected GitHub tools still provide no workflow-dispatch action. Do not modify `main`, merge PR #1 or create a push-trigger workaround.
- Remaining verification must include compilation/JVM tests for the permission changes, API 35 cancellation/supersession/runtime-dialog tests, complete browser instrumentation, and visual/accessibility review. The updater trust-anchor/release blocker remains unresolved.
- Device 2 remains paused. No plugin implementation or integration was started.

## Per-tab site-permission isolation — 25 December 2026

- Continued the permission-flow audit and found that geolocation prompt state was stored globally on the Activity. A prompt-hide callback from one WebView tab could therefore cancel a different tab's pending geolocation request.
- Bound pending media requests and geolocation callbacks to their originating WebView. Geolocation prompt-hide handling now delegates to an owner-scoped cancellation method; callbacks from unrelated tabs leave the pending request untouched.
- Added cleanup when a tab closes or its renderer is replaced. Pending permissions belonging to that WebView are denied, dialogs dismissed and callback state cleared. Runtime OS permission in-flight guards remain active until their matching OS result returns, so a later tab cannot inherit an earlier permission result.
- Moved HTTPS-origin validation before replacement of any existing geolocation prompt. An invalid/insecure origin is denied without being able to cancel another tab's valid pending prompt.
- Added API 35 instrumentation source test `sitePermissionCancellationIsScopedToOwningTab`: it verifies that cancellation from another WebView leaves the callback pending, while cancellation from the owning WebView denies and clears it.
- Source and test read-back verified:
  - `MainActivity.java` blob `4fdb494d11435dd365666fd97a850dc534714de7`.
  - `BrowserEngineSmokeTest.java` blob `9cf4a6ed37eabd52771cf00316c441b514278e17`.
- Relevant implementation commits: `af3c93f9748388673544623fb3b57a414245ca61`, `3516ded82eb1d0024729cba483c9474c090daf78`, `b825bdef323ff28d8a161a53963948bd209dbe3b`, `98c5fb4452ccc017dcd7ca2d138c8d5056163e72`; instrumentation test commit `c967291355a3a873a52694143d144123f258d67f`.
- This test has not been executed. The environment still has no Gradle executable, Android SDK or ADB; no compile/JVM/API 35 run was performed.
- Device 2 remains paused. No Actions run, merge, default-branch change, physical-device installation or production release action was performed.

## Autonomous work-session checkpoint — 25 December 2026

- Revalidated the active draft PR and implementation branch after the latest per-tab permission isolation changes. PR #1 head is `25e928b723244738f7fb1d590a075bd70053dfbe`, base is `main`, state is open/draft, and it is not merged.
- Re-read the current `MainActivity.java`, API 35 `BrowserEngineSmokeTest.java`, update manifest/verifier/installer sources, app manifest, app Gradle configuration and manual debug-build workflow.
- Confirmed the current per-tab permission implementation associates media and geolocation prompts with their owning WebView, cancels those prompts when their tab closes or renderer is replaced, and serializes Android runtime permission prompts. The new instrumentation test `sitePermissionCancellationIsScopedToOwningTab` is present in the current test source.
- This review did not find a further defect in the inspected permission teardown, updater manifest verification, APK digest/package/signer validation or app manifest that could be safely corrected without runtime evidence. No speculative source change was made.
- **Important current evidence limitation:** the latest permission source and instrumentation test have only been read-back verified. The current head has no matching `workflow_dispatch` or `push` validation run. No current-head JVM test, APK assembly, API 35 emulator test, physical-device test, or visual/accessibility pass is established.
- The implementation branch still contains the combined Android debug-build workflow as manual-only, but that workflow file is not on the default branch `main`. The connected GitHub toolset has no workflow-dispatch operation. The current runtime has no local Gradle executable, Android SDK or ADB. Therefore the exact-head build/test route remains blocked without a supported runner/dispatch path; do not change `main`, merge PR #1, or trigger a push workflow as a workaround.
- The PR description still records a separate explicit approval gate for each APK build/signing operation. The user's instruction to continue autonomously does not override the existing restrictions on production signing, publication, physical-device installation or merging to `main`. No APK build or signing operation was initiated in this session.
- No GitHub Actions run was started and no Actions minutes were consumed. Device 2 remains fully paused.
- Goal 0 remains incomplete. Outstanding acceptance evidence includes current-head JVM tests, debug APK build and metadata/signature checks, API 35 instrumentation (including permission cancellation and cross-tab isolation), browser runtime/lifecycle checks, compact-screen visual/accessibility review, and resolution of the empty pinned updater publisher-key resource before a real signed update can be offered.

## Update-manifest version parsing hardening — 25 December 2026

- Static review found that Android's JSON `getLong("versionCode")` conversion could accept a fractional JSON number by truncating it to a long. That made the parsed version differ from the literal manifest value, even though signature verification canonicalised the truncated value.
- Changed the parser to require a positive base-10 integer representation and parse it with `Long.parseLong`; fractional, exponent-form, zero/negative, malformed and out-of-range version codes now fail closed before signature verification.
- Added an API 35 instrumentation assertion that a fractional `versionCode` is rejected rather than truncated.
- Read-back verified:
  - `BrowserUpdateManifest.java` blob `115154c4cf6ae03f1f0bba43d9d3b771165ac700`.
  - `BrowserEngineSmokeTest.java` blob `3519f2cbd12cd1c5af6f543570f076cd5319f259`.
- This is a source and test change only. No Gradle/JUnit, APK build or API 35 emulator run was performed; the new assertion remains unexecuted.

## Latest source checkpoint — 25 December 2026

- Current implementation branch head: `7eb4b22e991140e618d55dfe02162181a0048b0a`. PR #1 remains open and draft, based on `main`, and unmerged.
- The update-manifest parser now rejects fractional and non-integer version-code representations before signature verification; a focused instrumentation assertion is present.
- Source, test and this status update have been committed and read-back verified. The new assertion has not been executed.
- No Actions run was started. Current runtime still has Java only; Gradle, Android SDK and ADB are unavailable. The exact-head validation route remains blocked by the manual-dispatch workflow not existing on the default branch and no dispatch action being available through the connected GitHub tools.
- Goal 0 remains incomplete; Device 2 remains paused.

## Optional browser media hardware — 25 December 2026

- Manifest review found that camera and microphone permissions were declared without corresponding optional hardware feature declarations. Android distribution filtering can otherwise treat those capabilities as device requirements, despite the browser handling permission denial and not requiring media hardware for ordinary browsing.
- Declared camera and microphone hardware features as optional. Devices without either capability can still install and use SYNTAX; site media requests remain gated by runtime permission and hardware availability.
- Manifest read-back verified at blob `91c352f14edf839b4aeddd9569c46c86a4d4f06d`.
- Static manifest change only; no APK packaging, device install or compatibility test was run.

## Follow-up implementation checkpoint — 25 December 2026

- Added strict positive-integer parsing for signed update-manifest version codes and an instrumentation assertion rejecting fractional values; source and test were read back from the branch.
- Declared camera and microphone hardware features optional so media capability does not become an installation requirement for devices that can still use the browser normally. Manifest read-back verified at blob `91c352f14edf839b4aeddd9569c46c86a4d4f06d`.
- The source changes are committed on `implementation/android-browser-foundation`; PR #1 remains open/draft and unmerged.
- No current-head tests or build were run. No Actions run was started. The manual-dispatch/default-branch limitation and lack of a local Android SDK/Gradle runner remain unresolved. Goal 0 remains incomplete and Device 2 remains paused.

## Signed manifest JSON type enforcement — 25 December 2026

- Tightened the version-code parser further: it now requires a JSON numeric value as well as a positive integer lexical representation. Numeric strings such as `"2"`, fractional numbers, exponent-form values, zero/negative values and out-of-range values are rejected before signature verification.
- Added an instrumentation assertion that numeric strings are rejected.
- Read-back verified: `BrowserUpdateManifest.java` blob `4c00dba2a80453e2b4352305a4e5eb69175307df`; `BrowserEngineSmokeTest.java` blob `371f9b296a335ccc1d5569bea6dab8aae689a954`. No runtime test was run for this change.

## Current Goal 0 continuation checkpoint — 25 December 2026

- Current branch: `implementation/android-browser-foundation`.
- Source and instrumentation assertion for strict JSON numeric version-code validation were read back and verified. Status document updated to include their exact blob IDs.
- PR #1 is open, draft, based on `main`, and unmerged. No change to `main`.
- No current-head validation run was started. No GitHub Actions minutes were consumed.
- Current-head JVM tests, debug APK assembly/signature checks, API 35 instrumentation, physical browser operation and compact-screen visual/accessibility checks remain unverified. The build-dispatch limitation and unavailable local Android SDK/Gradle runner remain active.
- Goal 0 is not complete. Device 2 remains paused.

## Version-code boundary test expansion — 25 December 2026

- Expanded the API 35 manifest verification test to cover numeric strings, fractional values, decimal-form whole numbers, zero, negative values and an integer beyond the signed 64-bit range.
- Instrumentation test source read-back verified at blob `48690d5eed2ece5d43dc2b68d70b9421aecbe0cb`. These cases have not been executed because current-head emulator validation remains unavailable.

## Validation-route recheck — 25 December 2026

- Rechecked the default branch workflow directory through GitHub: it still contains only `verify-development-secrets.yml`; the Android build workflow remains branch-only. The connected GitHub toolset exposes workflow-run reads and reruns, but no workflow-dispatch operation.
- Rechecked the local execution environment: Java 21 is present; Gradle, ADB, `ANDROID_HOME`, and `ANDROID_SDK_ROOT` are absent, and there is no project checkout or Gradle wrapper in the runtime.
- Therefore no safe exact-head JVM/APK/emulator run can be started from the available environment without changing the protected default branch or consuming an unapproved workaround. No Actions run was initiated.

## Site-permission origin parsing hardening — 25 December 2026

- Static review found the permission store used Android `Uri.getPort()` without distinguishing an absent port from malformed explicit port text. A malformed origin such as `https://example.com:bad` could therefore risk normalizing to the same stored origin as `https://example.com`.
- Updated `SitePermissionStore.normalizeOrigin` to pass input through the strict HTTP(S) address resolver before deriving the HTTPS origin. Invalid ports, credentials, invalid IDNs and ambiguous authorities now fail closed; explicit default port 443 still normalizes to the ordinary HTTPS origin.
- Added API 35 instrumentation assertions for default-port equivalence, malformed ports, port zero and rejection of a malformed stored decision.
- Read-back verified: `SitePermissionStore.java` blob `8be336478a75230846749f975403d39a9070604d`; `BrowserEngineSmokeTest.java` blob `77fe749c4355c5ffaf1de6f2012035f787c7a558`.
- No runtime test or APK build was executed; these assertions remain unrun.

## Update asset URL port validation — 25 December 2026

- Static review found both signed APK URL and release-manifest URL validation used Android `Uri.getPort()`, which can fail to distinguish an absent port from malformed explicit port text.
- Replaced these checks with strict `java.net.URI` parsing. Malformed authorities and ports now fail closed; only HTTPS GitHub release URLs on the default port are accepted.
- Added API 35 instrumentation assertions for malformed and non-default APK asset ports.
- Read-back verified: `BrowserUpdateManifest.java` blob `b4bdbbbba53314a3042d1af9f02e24b7973400ec`; `BrowserUpdateChecker.java` blob `b97d31a22ac081105ae0e3fbc7dcb9bd556d9090`; `BrowserEngineSmokeTest.java` blob `29bdf8aa4b435871951b9d61cfe054c1e85d7c75`.
- No runtime test was executed; the new instrumentation assertions remain unrun.

## Goal 0 autonomous continuation checkpoint — 25 December 2026

- Added strict site-permission origin parsing and strict update asset URL authority parsing after static review found malformed explicit ports could be confused with an absent port by Android `Uri.getPort()`.
- Added API 35 instrumentation assertions for malformed site origins and malformed/non-default signed APK URL ports.
- Read-back verification for all source and test changes is recorded in the sections above. These tests have not been executed.
- Current validation constraints remain unchanged: no local Gradle/Android SDK/ADB runner, no connected workflow-dispatch action, and the Android build workflow is not on the default branch. No Actions run was started and no default-branch change was made.
- PR #1 remains draft/open/unmerged. Goal 0 remains incomplete pending current-head JVM tests, APK assembly/signature verification, API 35 emulator tests, real browser runtime checks and visual/accessibility validation. Device 2 remains paused.

## Site-permission search-fallback isolation — 25 December 2026

- Follow-up review found an important flaw in the prior hardening: `BrowserAddressResolver` intentionally converts malformed address-bar input into a search URL. Reusing it inside the permission store could therefore map invalid permission-origin text to the search provider's HTTPS origin.
- Corrected `SitePermissionStore.normalizeOrigin` to parse the original supplied value directly with strict `java.net.URI`; it now requires a syntactically valid HTTPS URI, a real host and authority, no credentials, and a valid explicit port. It no longer invokes the address-bar resolver.
- Added regression assertions proving malformed origin text is rejected and cannot be stored as a DuckDuckGo permission.
- Read-back verified: `SitePermissionStore.java` blob `2d1039a6c2772f4cff26f3b5237b39a73236ff52`; `BrowserEngineSmokeTest.java` blob `ea9d297812dd9d7890e3152caefeb2561aa2dc45`.
- Runtime tests have not been executed. This change is source- and test-readback verified only.

## Download redirect credential isolation — 25 December 2026

- Static security review identified that forwarding the WebView's Cookie header to Android DownloadManager leaves redirect handling outside SYNTAX's control. A cross-origin redirect could potentially receive session credentials.
- Removed automatic WebView cookie forwarding from DownloadManager requests. Downloads that require browser-session cookies may not work until a redirect-aware downloader can enforce same-origin credential forwarding. Public downloads remain supported through DownloadManager.
- Source read-back verified: `BrowserDownloadStore.java` blob `14f3cc7b48b41b59e1410b4ce3c63a02e6fb555e`.
- No runtime test was run for this security change.

## Browser file upload support — 25 December 2026

- Added WebView file chooser support using Android's system `ACTION_OPEN_DOCUMENT` picker and `CATEGORY_OPENABLE`.
- Honors accepted MIME types and WebView single/multiple selection mode; routes picker results back through `FileChooserParams.parseResult`.
- Cancels any superseded chooser callback and returns cancellation on Activity destruction. Does not request broad storage access or enable WebView file/content URL access.
- Source read-back verified: `MainActivity.java` blob `a069dbfd55ea89996ba0c882f970601b05eea58a`.
- File selection has not yet been exercised on an Android device/emulator; runtime validation remains required.

## File picker failure-path hardening — 25 December 2026

- Expanded the file chooser launch failure handling to include invalid picker arguments, ensuring the pending WebView callback is completed with cancellation rather than left waiting.
- Read-back verified latest `MainActivity.java` blob `fb0ba81a28519b04704934c85da035edb8ac2b63`.
- No Android runtime or instrumentation test has yet exercised the file picker.

## Empty explicit port rejection — 25 December 2026

- A Java URI parser probe exposed a subtle edge case: authorities ending in a colon (for example `https://example.com:`) can report a valid host and port `-1`, indistinguishable from an omitted port unless the raw authority is inspected.
- Added explicit rejection of empty ports to site-permission origin parsing, signed APK URL validation, manifest asset URL validation and final redirect URL validation.
- Added regression coverage for empty ports in site permission origins, APK asset URLs and update redirect URLs.
- Source/test read-back verification is recorded by exact blobs: `SitePermissionStore.java` `b33c6d7a4e244897b0a0edfa8527c0541f30cf8c`; `BrowserUpdateManifest.java` `0ed45ac5b08c678cca0982174e8e3829150726ab`; `BrowserUpdateChecker.java` `2897534e6f633000c6bd71a30f26951acef23ee1`; `BrowserEngineSmokeTest.java` `fc596772df38186bb1da69260ee61cc769b2cd29`; `BrowserUpdateCheckerTest.java` `762a81640c74f337e7b5ccec7079c05adf58a75f`.
- Runtime tests remain unexecuted.

## Autonomous Goal 0 checkpoint — 25 December 2026

- Added a native Android file picker for web file-upload controls. It uses the system document picker, respects MIME filters and multiple-selection mode, and completes pending callbacks on replacement, picker failure or Activity destruction.
- Removed automatic WebView Cookie-header forwarding from DownloadManager requests to avoid exposing session credentials across redirects. Browser-session-authenticated downloads remain a known limitation until a redirect-aware downloader is implemented.
- Hardened permission-origin and update-asset URL parsing against invalid origin fallback and empty explicit ports.
- Read-back verified the latest relevant source and test blobs:
  - `MainActivity.java`: `fb0ba81a28519b04704934c85da035edb8ac2b63`
  - `SitePermissionStore.java`: `b33c6d7a4e244897b0a0edfa8527c0541f30cf8c`
  - `BrowserUpdateManifest.java`: `0ed45ac5b08c678cca0982174e8e3829150726ab`
  - `BrowserUpdateChecker.java`: `2897534e6f633000c6bd71a30f26951acef23ee1`
  - `BrowserDownloadStore.java`: `14f3cc7b48b41b59e1410b4ce3c63a02e6fb555e`
  - `BrowserUpdateCheckerTest.java`: `762a81640c74f337e7b5ccec7079c05adf58a75f`
  - `BrowserEngineSmokeTest.java`: `fc596772df38186bb1da69260ee61cc769b2cd29`
- No current-head validation run has been triggered. The exact-head build/test/emulator workflow still cannot be dispatched through the available connected GitHub tools; it remains absent from the default branch, and this runtime still lacks Gradle and the Android SDK/ADB.
- No changes to `main`, no merge, and no GitHub Actions minutes consumed. PR #1 remains draft/open/unmerged.
- Goal 0 is not complete. Current-head JVM tests, APK assembly and signature checks, API 35 emulator instrumentation, live browser behavior, file chooser behavior, and compact-screen visual/accessibility checks still require execution evidence. Device 2 remains paused.

## File chooser Activity-result integration correction — 25 December 2026

- Static integration review caught that file-picker handling had initially been added as a second `onActivityResult` override alongside the existing update-installer permission handler, which would prevent compilation.
- Merged file-picker and update-installer result handling into the single existing override. Read-back verified exactly one override remains and both request codes are handled.
- Latest `MainActivity.java` blob: `62594272c5eeddfd9d1b97ea302b892df2d6673b`. No Gradle compile has run; this source-level correction is not a build verification.

## File chooser tab-lifecycle isolation — 25 December 2026

- Associated each pending file-selection callback with its originating WebView.
- A pending selection is now cancelled when a newer chooser replaces it, its tab closes, its renderer is replaced, the picker fails, a result returns, or the Activity is destroyed.
- Merged Activity-result handling remains a single override and supports both file selection and update-installer permission return.
- Read-back verified `MainActivity.java` blob `41315853b28fcbed4fbba5c8663eb121ab04ec1c`. No Android runtime test has executed.

## Site permission prompt origin gate — 25 December 2026

- Hardened the WebChromeClient permission-prompt gate to parse the original origin with `java.net.URI`, require HTTPS and a real host/authority, reject credentials and empty explicit ports, and enforce the valid port range.
- Malformed origins are denied before any website prompt or Android runtime permission request is shown.
- Read-back verified `MainActivity.java` blob `4d0623b7422e768a12ae42f5cc0020bfdafba600`. Runtime permission-flow tests remain pending.

## Final source checkpoint for this continuation — 25 December 2026

- File chooser callback ownership is now tied to the originating WebView and is cancelled on tab close, renderer replacement, replacement chooser, picker failure, picker result or Activity destruction.
- Combined file-picker and update-installer permission return handling into exactly one `onActivityResult` override; read-back confirms the single override handles both request codes.
- Qualified the nested `WebChromeClient.FileChooserParams` type explicitly.
- Latest source read-back verified: `MainActivity.java` blob `c297e5a35d6dbc6c29db75d1e42a86fbde73ca73`.
- Branch head at this checkpoint: `1c26d31ea2bcde6f89648d8e343a94efca5693cc`. PR #1 remains open, draft and unmerged.
- No exact-head workflow run was initiated. No build, unit test, emulator, physical-device or visual/accessibility validation has been performed for the latest changes. Goal 0 remains incomplete and Device 2 remains paused.

## Strict download URL validation — 25 December 2026

- Static review found download enqueue reused the address-bar resolver. Invalid download URLs could therefore be transformed into a DuckDuckGo search URL instead of being rejected.
- Added a dedicated strict HTTP(S) URL parser for download requests. It requires a valid URI, host and authority, rejects credentials, empty/malformed/out-of-range ports and unsupported schemes, and preserves valid query strings.
- Added JVM regression cases for valid HTTP/HTTPS, search text, malformed URL, unsupported scheme, credentials, malformed/empty/zero/out-of-range ports and null input.
- Read-back verified `BrowserDownloadStore.java` blob `7f851bac232c28e2734472285518d5ae15a25572` and `BrowserAddressResolverTest.java` blob `d02332d27ce5de1791f85f279bf4f0a80b866c7b`.
- JVM tests have not yet been run.

## Address-bar empty-port edge case — 25 December 2026

- Static Java URI probing confirmed that `https://example.com:` reports a valid host and port `-1`, so it could be treated as if the port were omitted.
- Updated `BrowserAddressResolver.resolveWebAddress` to reject authorities ending in an empty explicit port, consistent with the stricter download, site-permission and updater URL validators.
- Added JVM regression tests for search fallback and homepage-address rejection.
- Read-back verified `BrowserAddressResolver.java` blob `893f4cda09894728dca6d095dc889de2d001778a` and `BrowserAddressResolverTest.java` blob `a4981de097e70816ea2b46077424865385aaafeb`.
- No Gradle/JUnit run has executed for this change.

## Additional security and integration hardening — 25 December 2026

- File chooser launch failures now complete the WebView callback and return `true` to indicate the chooser request was handled, avoiding an unhandled callback path.
- Tightened signed APK and update-manifest asset URL validation to require a literal two-segment GitHub release path (tag plus filename), ASCII-safe path segments, and a literal raw path. Encoded slashes, extra path segments and dot-segment traversal forms are rejected.
- Added JVM regression tests for valid official release asset URLs, extra path segments, encoded slashes and dot-segment traversal.
- Exact read-back blobs:
  - `MainActivity.java`: `8e64aa1a061b0493645848ff38d93ba503c992cc`
  - `BrowserUpdateManifest.java`: `01e057ef69863a4e6ab49caf7c720e780c482cf8`
  - `BrowserUpdateChecker.java`: `6b5a8c857b19afcd9d72669745742a73d4435c40`
  - `BrowserUpdateCheckerTest.java`: `90ef677aa6fad4c6ae04edb380f74f9141483bc3`
- The tests have been added but not executed. No compile, APK build or emulator test has run for these changes.

## Internationalized download hostname support — 25 December 2026

- Browser download URL validation previously used `URI.getHost()` directly and rejected valid Unicode IDN hostnames, even though the address bar supports normalizing them to ASCII/Punycode.
- Updated download URL normalization to require an explicit HTTP(S) scheme, then reuse the strict browser address resolver for IDN/authority validation and ASCII normalization. Credentials, malformed authorities, empty/invalid ports and unsupported schemes remain rejected.
- Added JVM regression tests for IDN download URL normalization and scheme-less input rejection.
- Read-back verified `BrowserDownloadStore.java` blob `c417fc4927d3c79b14d61e6ffb5e2d698541ad5d` and `BrowserAddressResolverTest.java` blob `a2eb019ad9e2c951b12d788289c13a8d198a2fbd`.
- No Gradle/JUnit run has executed for this change.

## Release path and chooser follow-up — 25 December 2026

- Narrowed official release asset paths further: only a single safe tag segment and a single safe filename segment are accepted, with literal raw path separators. Dot-only segments, encoded separators and additional segments are rejected.
- Added JVM regression coverage for these malformed release paths.
- File chooser failure now resolves its callback and reports the request handled.
- Read-back verified latest source/test blobs: `BrowserUpdateManifest.java` `01e057ef69863a4e6ab49caf7c720e780c482cf8`; `BrowserUpdateChecker.java` `6b5a8c857b19afcd9d72669745742a73d4435c40`; `BrowserUpdateCheckerTest.java` `90ef677aa6fad4c6ae04edb380f74f9141483bc3`; `MainActivity.java` `8e64aa1a061b0493645848ff38d93ba503c992cc`.
- These changes remain uncompiled and untested at runtime.

## File chooser navigation cancellation — 25 December 2026

- Added an originating-WebView cancellation helper and invoke it when that tab begins a new top-level navigation, closes, or its renderer is replaced.
- Prevents a delayed system document-picker result from being delivered to a page that has since navigated away from the page that requested the file.
- Read-back verified `MainActivity.java` blob `cd87d66f66c903e4706630b5ab4a576cbab88d3e`; confirmed the navigation hook and shared cancellation helper are present.
- Android runtime validation remains pending.

## File chooser type qualification — 25 December 2026

- Fully qualified the nested `WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE` constant in the native file chooser implementation to remove reliance on inherited nested-type name resolution inside the anonymous WebChromeClient subclass.
- Read-back verified `MainActivity.java` blob `9fe5dddc09214b83a0f3cb1a74a8b37b2cd7b727`.
- This is a source-level clarity/compile-risk reduction, not a compile result.

## Update redirect-chain enforcement — 25 December 2026

- Replaced automatic `HttpURLConnection` redirect following with explicit bounded redirect handling (maximum five redirects).
- Every redirect destination is resolved and checked against the HTTPS GitHub host allowlist before a request is made to it. Downgrades, untrusted intermediate hosts, missing redirect locations and excessive redirect chains fail closed.
- Read-back verified `BrowserUpdateChecker.java` blob `235839588eab88b03c04cc6224394f3b9da6775b`.
- This network path has not been exercised against live GitHub or a redirect test server; no runtime test or build has run.

## Download filename regression coverage — 25 December 2026

- Added JVM regression tests for traversal-like filename sanitization, unsafe character replacement, collision-token placement before extensions and the 120-character filename bound.
- Corrected the traversal test's expected value after manually tracing the sanitizer's leading-dot removal.
- Read-back verified `BrowserAddressResolverTest.java` blob `e1f5c7715825544d05881192fc7f9136998d63e3`.
- Tests have not been executed; source assertions are not represented as passing runtime tests.

## Latest read-back reconciliation — 25 December 2026

- Current branch head at this read-back: `d9bdad0ac34140d7e62fa48b47e2a268121703ef`.
- The current `MainActivity.java` read-back blob is `9fe5dddc09214b83a0f3cb1a74a8b37b2cd7b727`; it contains the file chooser failure completion, originating-WebView ownership, a single combined Activity-result override and both file-picker and update-installer result handling.
- The current `BrowserUpdateManifest.java` blob is `00bf1fc40f08f03b9c4754a1933c77b6c4121b96`; `BrowserUpdateChecker.java` is `235839588eab88b03c04cc6224394f3b9da6775b`; `BrowserUpdateCheckerTest.java` is `90ef677aa6fad4c6ae04edb380f74f9141483bc3`.
- The current-head manual workflow-dispatch run count remains zero. No compilation, JVM suite, APK build, API 35 emulator run or visual/accessibility validation has been performed at this head. Goal 0 remains incomplete; Device 2 remains paused.

## Latest autonomous source audit checkpoint — 25 December 2026

- Confirmed update downloads now follow redirects manually, one hop at a time, with HTTPS, exact host allow-lists, no credentials, default-port-only validation and a five-redirect ceiling. The implementation disconnects each response before moving to the next hop and does not forward credentials.
- Confirmed the native file chooser and installer-permission return share exactly one Activity-result override.
- Added strict rejection of empty explicit ports to browser navigation and added IDN/Punycode normalization for valid HTTP(S) download URLs.
- Added filename sanitization, collision-suffix and length-bound JVM regression coverage.
- Latest source/test read-back:
  - `MainActivity.java`: `9fe5dddc09214b83a0f3cb1a74a8b37b2cd7b727`
  - `BrowserAddressResolver.java`: `893f4cda09894728dca6d095dc889de2d001778a`
  - `BrowserDownloadStore.java`: `c417fc4927d3c79b14d61e6ffb5e2d698541ad5d`
  - `BrowserUpdateChecker.java`: `235839588eab88b03c04cc6224394f3b9da6775b`
  - `BrowserUpdateManifest.java`: `00bf1fc40f08f03b9c4754a1933c77b6c4121b96`
  - `SitePermissionStore.java`: `b33c6d7a4e244897b0a0edfa8527c0541f30cf8c`
  - `BrowserAddressResolverTest.java`: `e1f5c7715825544d05881192fc7f9136998d63e3`
  - `BrowserUpdateCheckerTest.java`: `90ef677aa6fad4c6ae04edb380f74f9141483bc3`
- Implementation source head before this documentation-only checkpoint commit: `e01de28fd3cac2c0b7109c3367b1f32b9ba05a5d`; PR #1 is open, draft=true, merged=false.
- Exact-head `workflow_dispatch` runs: none. This runtime has Java 21 but no Gradle executable, Android SDK, ADB or checked-out project. The build workflow is still not present on the default branch, and no safe connected workflow-dispatch action is available.
- No build, test, emulator or device validation is claimed. Goal 0 remains incomplete; Device 2 remains paused.


## Bounded updater APK verification — 25 December 2026

- Static audit found the updater's 250 MiB limit was only checked while polling DownloadManager. A fast transfer could exceed the limit between polls, and the subsequent digest stream had no independent hard bound.
- Added a shared APK-size policy and an early-stop bound to the SHA-256 verification stream. Oversized content now fails verification as soon as the running byte count crosses 250 MiB.
- Added a second hard bound to the temporary APK inspection copy, and reused the shared size policy for DownloadManager progress metadata.
- Added JVM boundary assertions for zero bytes, the exact 250 MiB limit, one byte over the limit and negative values.
- Read-back verified:
  - `BrowserUpdateManifest.java`: `5b9167c72edf440900b664aafd327e557237d966`
  - `BrowserUpdateInstaller.java`: `cb126441a305bd1cddc9ac52f8cf56d1be5a96f4`
  - `BrowserUpdateCheckerTest.java`: `d8fb02f0bdd35c096f0d1be1bb4ad4ff656332b0`
- Source writes completed on the implementation branch; current branch head at this checkpoint: `19f2508c0a28edf567831a0c97dac67480d1655d`.
- No Gradle/JUnit, compile, APK build, API 35 emulator, live updater or visual/accessibility test has been executed. Goal 0 remains incomplete; Device 2 remains paused.

- Follow-up review preserved DownloadManager's documented unknown-total sentinel (`-1`) while still enforcing the hard cap on received bytes and on any known total. Latest installer read-back: `cb126441a305bd1cddc9ac52f8cf56d1be5a96f4`; current branch head: `5f317ecf13b16125a264646f5995a5740d53b532`.


## Current-head reconciliation — 25 December 2026

- Latest branch commit read from GitHub before this reconciliation: `3f778849413df8d499937a32c02c75cf8bbc9017` (documentation-only checkpoint). Latest implementation/source checkpoint: `5f317ecf13b16125a264646f5995a5740d53b532`; the draft PR #1 remains open and unmerged.
- Recounted the current `BrowserAddressResolverTest.java` source directly: **47 JUnit test methods**, not the previously documented 28. The update-checker JVM test source contains seven focused tests, including redirect-host policy, literal release-path validation and the APK-size boundary helper; API 35 instrumentation source contains the broader browser, data-store, permission and lifecycle tests.
- Latest source read-back confirms `MainActivity.java` `9fe5dddc09214b83a0f3cb1a74a8b37b2cd7b727`, `BrowserDownloadStore.java` `c417fc4927d3c79b14d61e6ffb5e2d698541ad5d`, `BrowserUpdateChecker.java` `235839588eab88b03c04cc6224394f3b9da6775b`, `BrowserUpdateManifest.java` `5b9167c72edf440900b664aafd327e557237d966`, `BrowserUpdateInstaller.java` `cb126441a305bd1cddc9ac52f8cf56d1be5a96f4`, `BrowserUpdateCheckerTest.java` `d8fb02f0bdd35c096f0d1be1bb4ad4ff656332b0`, `SitePermissionStore.java` `b33c6d7a4e244897b0a0edfa8527c0541f30cf8c`, and API 35 instrumentation source `fc596772df38186bb1da69260ee61cc769b2cd29`.
- The updater hard limit now applies during DownloadManager polling, digest streaming and the temporary APK inspection copy. The documented unknown DownloadManager total-size sentinel (`-1`) is accepted while received bytes and any known total remain bounded. The 250 MiB inclusive boundary helper has JVM assertions; these tests have not been executed.
- Current implementation-head `workflow_dispatch` run count remains zero. No new Actions run was started.
- Static review confirms bounded redirect handling, strict GitHub host validation, a 250 MiB APK ceiling, signed-manifest digest verification, package/version and installed signer comparison, and Android's user-confirmed installer handoff. The publisher RSA public key remains intentionally unset, so update checks fail closed.
- The current runtime still has no Gradle executable, Android SDK/ADB or local project checkout. The connected GitHub interface still has no workflow-dispatch operation, and the manual-only build workflow is not on the default branch. No compile, JUnit, APK, emulator, physical-device, visual or accessibility pass is claimed.
- Goal 0 remains incomplete. Do not start APK build/signing without the specific approval required by `docs/DEVELOPMENT_RULES.md`; do not merge to `main`, install on a physical device, publish a release or provision/change the publisher trust anchor without the applicable approval. Device 2 remains paused.


## Resumed source audit checkpoint — 25 December 2026

- Audited the live `implementation/android-browser-foundation` branch at source commit `f3370a4bc018315d8025b9bfe28b7151dd676cfa`.
- Read back and reviewed the updater manifest parser/signature verifier, GitHub release discovery and redirect validation, APK download/digest/package/version/installed-signer verification, Android installer handoff, main browser Activity, tab/session lifecycle, WebView security settings, site permission prompts/runtime permission handoff, renderer recovery, Android manifest and Gradle configuration.
- **No confirmed source defect was identified in this pass.** No production source files were changed; no speculative patch was made.
- Confirmed updater trust anchor remains deliberately unconfigured: `browser_update_public_key` is empty and manifest verification fails closed. This is a release/update readiness blocker, not a reason to weaken verification.
- The temporary Android signing identity decision remains recorded. The actual keystore certificate fingerprint still needs a safe, redacted match against the recorded certificate before any signing. No secret values were read or exposed in this audit.
- No build, signing, workflow dispatch, APK artifact creation, installation, release, or merge was performed.
- Current-source JVM/API 35 execution, visual review, physical-device acceptance and the complete signed update path remain unverified. Existing prior workflow evidence is not promoted to current-head evidence.
- **Next action:** continue focused review of the remaining browser storage/resolver/test contracts, then consolidate source-only fixes and prepare one evidence-driven validation attempt subject to the exact build/signing approvals in this rulebook.

### Follow-on storage and address-resolution review

- Reviewed `BrowserAddressResolver`, `SitePermissionStore`, `BrowserTabSessionStore`, `BrowserDownloadStore`, `BookmarkStore`, `HistoryStore` and the resolver/download regression test source at the branch head after the audit checkpoint.
- The inspected paths consistently reject non-HTTP(S) destinations for navigation/persistence, reject malformed authorities/credentials for sensitive origins and downloads, bound tab/download names, and use parameterized database operations.
- No additional confirmed defect was identified from this source review. No production source change or test execution was performed.
- Follow-up test coverage remains required on the exact current source commit; source inspection is not a substitute for running Gradle/JUnit or Android instrumentation.


## Follow-on Goal 0 audit and acceptance mapping — 2026-12-25

**Audit baseline:** requested checkpoint `e9aea92f549ae8037656ea97f8b124f88348e380`. The checkpoint commit was fetched directly and its diff confirms it only extended this status document. The branch's inspected source files were read through the repository contents API; the corresponding file/blob identifiers are retained in the audit evidence below. No source defect was confirmed in this pass, so no speculative production-code change was made.

### Source audit coverage and findings

- Address resolution: reviewed `BrowserAddressResolver.java` and its 47-case JVM test source. HTTP(S)-only output, credential rejection, IDN ASCII normalization, host/port parsing, malformed port rejection, and search fallback are represented in source/tests. Latest test execution remains unverified.
- Persistence: reviewed `SitePermissionStore.java`, `BrowserTabSessionStore.java`, `BrowserDownloadStore.java`, `BookmarkStore.java` and `HistoryStore.java`. URL validation is applied at persistence boundaries; tab count and download names are bounded; permission decisions are restricted to HTTPS origins; database operations use parameterized selection arguments. No confirmed defect identified.
- WebView and lifecycle: reviewed browser configuration, navigation callbacks, main-frame history recording, renderer-process recovery, tab restoration and Activity pause/resume handling in `MainActivity.java`. Source implementation is present; runtime lifecycle and renderer-recovery acceptance are not yet evidenced.
- Permission handling: reviewed WebChromeClient media/location request routing, HTTPS-origin gating, remembered allow/deny decisions, Android runtime permission requests and cancellation/revocation paths. Source implementation is present; API 35 permission-flow execution remains pending.
- Browser updater: reviewed `BrowserUpdateManifest.java`, `BrowserUpdateChecker.java` and `BrowserUpdateInstaller.java`. The parser validates the package/version/digest/release-asset URL, uses RSA/SHA-256 manifest verification, and the installer checks APK digest, package/version and installed signer before the Android installer handoff. The configured publisher public key is still empty and verification correctly fails closed. This is an unresolved release-update acceptance blocker, not a defect to bypass.
- Signing governance: `docs/keys/SYNTAX_DEV_ANDROID_CERTIFICATE.md` records the temporary development certificate fingerprint. The actual keystore fingerprint has not yet been compared with that record. No signing operation is authorised by the general Goal 0 continuation instruction.

### Goal 0 acceptance mapping

| Acceptance area | Source / evidence state | Remaining acceptance evidence |
|---|---|---|
| Native Android browser shell and core navigation | Implemented in source; not yet accepted at runtime | Current-source compile/test evidence and emulator/physical-device browsing checks |
| Address/search, HTTP(S), IDN and host:port handling | Implemented; focused JVM test source present | Execute the current JVM suite on the exact source commit |
| Tabs and session restoration | Implemented; persistence source and instrumentation coverage present | API 35 instrumentation plus close/reopen and tab lifecycle checks |
| Bookmarks and history | Implemented; storage source and instrumentation coverage present | Current API 35 CRUD/history execution and functional UI checks |
| Downloads | Implemented; URL validation, filename bounds and collision suffixes present | Current API 35 execution, successful download/open/cancel checks |
| Site permissions and browsing-data clearing | Implemented in source with HTTPS-only sensitive grants | API 35 allow/deny/remember/revoke and clear-data verification |
| WebView security, lifecycle and renderer recovery | Security settings and recovery code present | Runtime tests on API 35; minimum API compatibility and accessibility review |
| GitHub update discovery and signed manifest | Implemented in source; fails closed with empty pinned key | Approve/provision a dedicated updater trust anchor and signed manifest process; execute end-to-end verification |
| APK digest, package/version/signer validation and installer handoff | Implemented in source | Verify actual signing certificate continuity; exact approved build/signing and user-mediated installer test |
| Release-ready personal-use APK and physical-device operation | Not evidenced | Explicit build approval, explicit signing approval, artifact inspection, install approval and device acceptance |

### Approval and execution controls retained

- No Gradle build, APK assembly, APK signing, workflow dispatch/re-run, artifact creation/upload, physical-device installation, release/publication, deployment or PR merge was performed in this audit.
- No approval is inferred for any particular APK build or signing operation. The existing temporary PKCS12 identity remains distinct from the updater RSA trust anchor and plugin publisher identity.
- No new GitHub Actions run was started. Current-source JVM/API 35 results remain unverified; historical workflow results are not promoted to this source snapshot.
- Device 2 plugin-host integration remains gated; this Goal 0 pass does not begin Goal 1 or merge PR #1.

**Next action:** continue the remaining source/acceptance review and consolidate a single exact-commit validation plan. Before any APK build or signing step, stop for the specific approvals required by `docs/DEVELOPMENT_RULES.md`; the updater public-key decision must be resolved separately before signed update acceptance can pass.


## Additional Goal 0 source-audit continuation — 25 December 2026

**Continuation baseline:** the user-directed resume point remains `e9aea92f549ae8037656ea97f8b124f88348e380`. The branch already contains subsequent audit and acceptance-mapping records; those were preserved in place. No reset, rebase, merge or branch switch was performed.

### Further source review completed

- Reviewed the complete `MainActivity.java` source (1,134 lines), including the browser UI and window-inset handling, WebView settings and navigation callbacks, main-frame history recording, file chooser launch/result/cancellation, per-tab ownership of pending prompts, media and geolocation permission flows, runtime permission callbacks, tab creation/switch/close/session persistence, renderer-process recovery, settings, browsing-data clearing, update-check/download/installer handoff and Activity destruction.
- Reviewed the complete `BrowserDownloadStore.java` implementation: explicit HTTP(S) URL requirement, host/authority/port/credential validation, IDN normalization, app-specific DownloadManager destination, no forwarding of WebView cookies, bounded filename sanitization, collision suffixes and persisted download IDs.
- Rechecked `BrowserUpdateChecker.java` redirect and response handling: redirects are followed manually, each destination is revalidated against the HTTPS host allowlist, the chain is bounded to five redirects, response bodies have explicit byte ceilings, and each connection is disconnected. Rechecked `BrowserUpdateInstaller.java` download size enforcement, digest verification, temporary inspection copy, package/version/signer checks and Android installer handoff.
- Rechecked the test inventory by counting annotations in the exact source read-back: 47 address/download JVM tests, 7 updater JVM tests and 9 API 35 instrumentation tests. These are source counts only; no test execution is claimed.
- Read-back identifiers for this review: `MainActivity.java` blob `9fe5dddc09214b83a0f3cb1a74a8b37b2cd7b727`; `BrowserDownloadStore.java` blob `c417fc4927d3c79b14d61e6ffb5e2d698541ad5d`; `BrowserUpdateChecker.java` blob `235839588eab88b03c04cc6224394f3b9da6775b`; `BrowserUpdateInstaller.java` blob `cb126441a305bd1cddc9ac52f8cf56d1be5a96f4`; `BrowserAddressResolverTest.java` blob `e1f5c7715825544d05881192fc7f9136998d63e3`; `BrowserUpdateCheckerTest.java` blob `d8fb02f0bdd35c096f0d1be1bb4ad4ff656332b0`; `BrowserEngineSmokeTest.java` blob `fc596772df38186bb1da69260ee61cc769b2cd29`.
- No confirmed production-source defect was identified in this additional pass. No production source file was changed and no speculative patch was made.

### Acceptance evidence update

- Source coverage for file selection, per-tab cancellation, media/location permission handling, renderer recovery, data clearing and update handoff is present. Their runtime acceptance remains open because the API 35 instrumentation suite has not been executed against the current branch source.
- The three source test groups total 63 test methods (54 JVM + 9 instrumentation). This does not mean 63 tests passed.
- The update path remains intentionally unavailable until a dedicated updater RSA public key is approved and configured with a matching signed-release process. Do not substitute the Android APK signing certificate or plugin publisher key; these are distinct key purposes.
- Current runtime limitations remain: no local checkout, Gradle executable, Android SDK or ADB is available in this session; no workflow-dispatch action is available. The debug-build workflow is not a default-branch validation route and the owner-approved rulebook prohibits unrequested debug APK builds.

### Controls and next action

- No build, APK assembly, signing, Actions dispatch/re-run, artifact creation, physical-device installation, publication/deployment or PR merge was performed.
- Preserve the temporary development keystore approval as temporary only; the recorded certificate fingerprint still needs a safe redacted match before any separately approved signing operation. The updater RSA trust anchor remains a separate unresolved decision.
- Continue with source-only acceptance traceability and test-gap review. The next validation stage must be a single planned, exact-commit validation attempt that does not violate the debug-build restriction or spend Actions minutes unnecessarily. Stop for explicit, operation-specific build/signing approval and separate installation/merge/release approvals.
- Goal 0 remains incomplete; Device 2 remains paused and Goal 1 has not started.


## Goal 0 test-gap and acceptance traceability review — 25 December 2026

### Exact test inventory read-back

- Re-read the complete API 35 instrumentation source and enumerated its nine test methods: WebView restricted settings/local rendering/lifecycle resume; home-page preference persistence and scheme rejection; bookmark CRUD and duplicate handling; remembered site-permission normalization/revocation; signed manifest and APK digest verification; download filename sanitization/bounds; tab-session filtering/selection/cap; history recording/rejection/clear; and site-permission callback ownership when a tab is closed.
- Re-read the updater JVM test source. Its seven methods cover official endpoint allowlisting, HTTPS downgrade rejection, untrusted host/endpoint-class rejection, credentials and port rejection, strict release-asset URL path validation, inclusive APK size limit and malformed redirect URL rejection.
- Together with the 47 resolver/download JVM test methods, the checked-in source inventory is 63 test methods. No execution is claimed.

### Remaining runtime acceptance gaps (explicit)

- **Navigation and WebView:** test real HTTP and HTTPS navigation, redirects, search submission, back/forward/reload, main-frame versus subresource history behavior, popup/new-window policy and external intent handling on API 35 and the minimum supported API.
- **Tabs and lifecycle:** exercise actual UI creation/switch/close, closing selected and non-selected tabs, all-tabs-closed recovery, process death/session restore, corrupted stored session fallback, tab cap behavior through the UI, background/foreground and renderer termination/recovery.
- **Downloads and file selection:** exercise real DownloadManager enqueue/progress/completion/failure/cancel/open behavior; malicious redirect and cookie isolation with a controlled server; duplicate destination handling; Android document picker result, cancellation, MIME filters, multiple selection and tab-close cancellation.
- **Permissions and privacy:** exercise actual WebChromeClient camera/microphone/geolocation requests; allow/deny/remember choices; Android runtime permission denial/revocation; concurrent prompts; navigation/owner-tab cancellation; and clear browsing data across cookies, cache, history and site decisions.
- **Updater:** exercise live or controlled HTTP redirect chains, response-size bounds, absent/malformed release metadata, invalid signatures, wrong package/version/signer, truncated/oversized APK, digest mismatch, DownloadManager status transitions and the user-mediated package installer. The production updater key remains unconfigured, so only test-key cryptographic logic is presently represented.
- **Usability and compatibility:** verify small-screen layout, edge-to-edge insets, keyboard/focus behavior, TalkBack labels/order, touch target sizes, contrast, orientation/configuration changes, memory pressure, and the minimum Android API. No visual/accessibility pass is claimed.
- **Release identity:** safely compare the actual temporary development keystore certificate fingerprint to the committed public certificate record before any separately approved signing operation; establish a separate approved updater RSA public-key/signing process. These are distinct identity purposes.

### Audit conclusion

- This pass found no confirmed defect warranting a production source change. Test gaps are recorded as missing acceptance evidence, not presumed implementation failures.
- Current-source JVM/API 35 tests, compilation, emulator behavior and device behavior remain unverified. No build, signing, Actions run, artifact, installation, release, deployment or merge was performed.
- Next: continue source-only review of the UI and acceptance contracts, then prepare a single consolidated exact-commit validation proposal. Respect the owner-approved prohibition on unrequested debug APK builds and all operation-specific approval gates.


## UI, manifest and platform-configuration audit — 25 December 2026

- Re-read the UI construction and first 300 lines of `MainActivity.java`, including address entry, navigation controls, bookmarks/history/settings controls, tabs/download controls, progress indicator, edge-to-edge inset handling, WebView configuration, URL-scheme restriction, main-frame history handling, renderer callback and file-picker launch path.
- Re-read `AndroidManifest.xml`, `styles.xml`, `colors.xml`, `strings.xml` and `app/build.gradle`. Confirmed package/namespace `com.pearemichael.syntax`, Java 17, minSdk 26, targetSdk 35, compileSdk 36, INTERNET and optional media hardware declarations, no backup, dark theme, and explicit HTTP cleartext support required for a general-purpose browser.
- The visible controls reviewed have accessibility content descriptions, including address, Go, back/forward/reload/home/settings, bookmarks/history, tabs/downloads/new tab and loading progress. This is source inspection only; TalkBack order, focus traversal, touch-target sizing and contrast remain runtime/manual acceptance items.
- The manifest includes `REQUEST_INSTALL_PACKAGES`; that permission is used only for the user-mediated update installer flow and does not grant silent installation. Physical install and package-installer acceptance remain gated.
- No confirmed source/configuration defect was identified in this pass. No production source or build configuration was changed.
- Read-back identifiers: `MainActivity.java` blob `9fe5dddc09214b83a0f3cb1a74a8b37b2cd7b727`; `AndroidManifest.xml` blob `91c352f14edf839b4aeddd9569c46c86a4d4f06d`; `app/build.gradle` blob `4eda067c8ed5239167a791139db4232515fe89ba`; `styles.xml` blob `b1beef4984ae17c6dc3012099e130017e8b3453e`; `strings.xml` blob `3ac7ed38a1217607ca9e9cf585a3d0b5346c7f2f`; `colors.xml` blob `13eed34bafa3e7e21bf74dae36950c1892c597cc`.

**State:** Goal 0 remains incomplete. No build, signing, workflow dispatch, artifact creation, installation, release, deployment or merge was performed. Continue source-only review and consolidate the outstanding validation prerequisites; preserve the exact approvals documented in `docs/DEVELOPMENT_RULES.md`.


## Continuation — persistence, download and update-path test trace review — 25 December 2026

### Source and test cross-check

- Re-read `BrowserAddressResolver.java`, `BrowserPreferences.java`, `BrowserTabSessionStore.java`, `SitePermissionStore.java`, `BookmarkStore.java`, `HistoryStore.java`, `BrowserDownloadStore.java`, `BrowserUpdateManifest.java`, `BrowserUpdateChecker.java` and `BrowserUpdateInstaller.java`, then cross-checked the resolver/download and updater JVM test sources and the API 35 instrumentation source.
- Confirmed the existing test cases exercise address parsing and IDN/IPv6/port/credential rejection; strict HTTP(S)-only download URLs; filename traversal and length handling; updater endpoint allowlisting, redirect downgrade/host rejection, release URL validation, manifest signature, APK digest and size limits; session filtering/cap/selection; bookmark/history persistence; secure-origin permission decisions and revocation; and scoped pending-location callback cancellation on tab close.
- Reviewed MainActivity's remaining flows: tab selection/closure and replacement after renderer loss; downloads list/status/open/cancel; settings/homepage validation; updater worker-thread check and explicit user confirmation before download/install; installer permission handoff; file chooser result/cancellation; browsing-data clearing; bookmark CRUD; history list/clear; address submission; Activity pause/resume/save/destroy cleanup.
- The source review did not establish a confirmed defect that warrants changing production code. Several behaviors remain acceptance gaps because their Android framework interactions require runtime execution (DownloadManager redirects/status, document picker, real media/location prompts, installer handoff, renderer death, WebView navigation and process restoration). These are not being mislabeled as source defects.

### Read-back identifiers

- `BrowserAddressResolver.java`: `893f4cda09894728dca6d095dc889de2d001778a`
- `BrowserPreferences.java`: `eac03f5d6ae8360f91eb8ccfbbc647f5eef4507d`
- `BrowserTabSessionStore.java`: `2b7f3132414aa0ae16ea8b90cef27a13c051912b`
- `SitePermissionStore.java`: `b33c6d7a4e244897b0a0edfa8527c0541f30cf8c`
- `BookmarkStore.java`: `a17cd5e4508e0709cf8889222f0f0413ee0b37c4`
- `HistoryStore.java`: `9879b81729483ddd127d307b455d2d806f0a046f`
- `BrowserDownloadStore.java`: `c417fc4927d3c79b14d61e6ffb5e2d698541ad5d`
- `BrowserUpdateManifest.java`: `5b9167c72edf440900b664aafd327e557237d966`
- `BrowserUpdateChecker.java`: `235839588eab88b03c04cc6224394f3b9da6775b`
- `BrowserUpdateInstaller.java`: `cb126441a305bd1cddc9ac52f8cf56d1be5a96f4`
- `BrowserAddressResolverTest.java`: `e1f5c7715825544d05881192fc7f9136998d63e3`
- `BrowserUpdateCheckerTest.java`: `d8fb02f0bdd35c096f0d1be1bb4ad4ff656332b0`
- `BrowserEngineSmokeTest.java`: `fc596772df38186bb1da69260ee61cc769b2cd29`

### State and next action

- No source or build file was modified in this pass. No build, compilation, test execution, APK generation, signing, Actions dispatch/re-run, artifact creation, device/emulator installation, publication, deployment or merge was performed.
- The next meaningful validation requires an exact-commit plan that respects the owner-approved no-unrequested-debug-APK-build boundary. If validation requires a build task, stop and request operation-specific approval first; separately retain signing, physical installation, release and merge gates.
- Goal 0 remains incomplete. Device 2 remains paused; Goal 1 remains unstarted.


## Operating rules and completion dependency review — 25 December 2026

### Updated owner operating rules

- The user has removed operation-by-operation approval requirements for in-scope SYNTAX work, including builds, signing with the existing authorised key, tests, installation, merge and release.
- Conserve GitHub Actions minutes, build time and tool usage. Batch related work, avoid speculative or duplicate runs, reuse reliable evidence and do not repeat completed audits without changed evidence.
- Continue to protect credentials and private keys. Do not create or replace signing keys, change key custody, spend money or enter paid commitments without a separate explicit instruction.
- Respect Android/platform installer confirmation prompts; never claim or attempt silent installation.
- Keep work within the existing Goal 0 scope, verify every result and record meaningful decisions and evidence.

### Completion dependencies rechecked

- **Build/test execution:** no local Android SDK, Gradle installation or ADB is available in the current working session. Current-source compilation and test execution remain unverified. Inspect the repository workflows and available execution routes before choosing the lowest-cost viable validation path.
- **Updater trust anchor:** the production updater RSA public key remains unconfigured. Signed-update acceptance cannot pass until a dedicated updater key and matching signed-manifest process are established. This key must not be conflated with the Android APK signing identity or plugin publisher key.
- **Device acceptance:** API 35 emulator and physical-device acceptance evidence remains outstanding. Android may require user confirmation during package installation.

These are real completion dependencies, but none prevents continued source, workflow, test-preparation or configuration work in the meantime. No Goal 0 completion claim is made.

**Next action:** inspect the current build/release workflows and signing-certificate record, identify the least wasteful exact-commit validation route, and continue resolving the updater trust-anchor and runtime acceptance dependencies without repeating completed source audits.


## Exact-commit JVM validation — 25 December 2026

- **Source commit:** `592272477266279b4c8183f1666e2b4da948f4a6` on `implementation/android-browser-foundation`.
- **Workflow:** [SYNTAX Android browser unit tests, run #13](https://github.com/PeareMichael/Syntax/actions/runs/51778220365), run ID `51778220365`, event `push`.
- **Result:** completed / success. Job `unit-tests` (`160071289042`) completed successfully. The verified Gradle Wrapper checksum passed; Android app Java sources and JVM test sources compiled; `testDebugUnitTest` completed; Gradle reported `BUILD SUCCESSFUL` (38 seconds).
- **Evidence artifact:** `syntax-browser-unit-test-reports`, artifact ID `17844984035`, SHA-256 `632de00bcd368de34f7d9e84af2029435b0020c7c96b2283bcab1ccb2f6f05a4`, seven-day retention. The workflow did not assemble an APK or run an emulator.
- This is the first verified current-branch JVM test execution for the accumulated resolver/download and updater test source. It does not establish API 35 instrumentation, physical-device behaviour, release signing, update-key readiness or Goal 0 completion.

### Remaining hard blockers and next execution boundary

- The only checked-in full Android build workflow is `.github/workflows/android-browser-build.yml`; it assembles a **debug** APK and runs API 35 emulator instrumentation. The current project rulebook explicitly prohibits starting a debug APK build unless specifically requested. The user’s general request to finish Goal 0 does not supersede that narrower debug-build restriction.
- No release-configuration build/sign/verify workflow is currently present. The existing temporary Android development certificate is approved for temporary use, but its actual keystore fingerprint still needs a safe match against the committed public fingerprint before signing. Do not put keystore material or passwords in source, artifacts or logs.
- The separate browser-update RSA trust anchor remains unconfigured. It is not the APK signing certificate or plugin publisher key. Do not invent or silently generate a replacement identity; signed-update acceptance remains blocked until the dedicated trust anchor and signed manifest/release process are established.
- API 35 instrumentation and physical-device install/operation evidence remain outstanding. The prior 3/4 instrumentation result belongs to an earlier source snapshot and is not current-commit acceptance.
- Device 2 remains paused; Goal 1 has not started. PR #1 remains draft and unmerged.

**Verified conclusion:** JVM validation now passes on the exact source commit above. Goal 0 is still not accepted as complete; no APK, release signature, emulator pass, physical installation or end-to-end updater acceptance is claimed.


## Latest execution checkpoint — 25 December 2026

- Current branch head: `628e8c3fe379ff2b348735d979a246249b21c70b` (`ci: run consolidated API 35 validation on implementation branch`). This commit adds a push trigger to the implementation-branch build workflow file; GitHub did not launch that full build because the default-branch workflow definition remains manual-dispatch-only.
- JVM-only Actions run #15: `51778822456`, running on the current head at last check. This is not an APK build or emulator run. The prior JVM-only run #13 (`51778220365`) passed on app source commit `592272477266279b4c8183f1666e2b4da948f4a6`.
- The connected GitHub integration exposes no workflow-dispatch action, and this execution environment has no local Android SDK/ADB. Therefore API 35 instrumentation and APK assembly have not been executed from this session.
- No separate RSA browser-update trust anchor exists in the project configuration. Creating a new cryptographic identity or changing key custody is outside the existing authorisation; do not reuse the APK signing key or plugin publisher key as a substitute.
- Goal 0 remains open. No APK build, emulator pass, release signature, physical install, or updater end-to-end acceptance is claimed.


## UPDATE — verified run #15 and current branch head — 25 December 2026

- Rechecked Actions run #15 (`51778822456`): completed successfully; job `160073188476` completed with success. All eight main job steps passed, including Gradle Wrapper checksum verification and the JVM unit-test task.
- Exact tested source commit: `628e8c3fe379ff2b348735d979a246249b21c70b`. The test job was explicitly JVM-only; its step name confirms no APK assembly or emulator.
- Current implementation branch head is now `ff682d0339826e48a28721f1762f783d9e0e8a78`, a documentation-only commit adding `docs/GOAL_0_LATEST_CHECKPOINT_2026-12-25.md`. Therefore run #15 tested the immediately preceding source commit, not the current documentation-only head.
- PR #1 remains open and draft, base `main`, head `ff682d0339826e48a28721f1762f783d9e0e8a78`; no merge has occurred.
- Goal 0 remains incomplete. Current-source Android APK assembly and API 35 instrumentation are still outstanding; the separate updater RSA trust anchor remains unconfigured. Device 2 remains paused.
- Verified read-back: `docs/GOAL_0_LATEST_CHECKPOINT_2026-12-25.md`, blob `128ca7a8e54f1ee87e9bec156cb77279402a3b15`, commit `ff682d0339826e48a28721f1762f783d9e0e8a78`.


## Android validation workflow bootstrap — 25 December 2026

- The full Android browser build workflow was registered on the default branch through bootstrap PR #12, merged as commit `a8911fc7ed0401618fc8613c4f5b1b125baf5640`. Its workflow content is identical to the reviewed implementation-branch workflow (blob `d661064b9ac712d05fd1f554eacf22ee12820302`).
- The workflow's push trigger remains restricted to `implementation/android-browser-foundation`; it does not run on pushes to `main`. This makes the default-branch workflow definition available for the isolated branch's push event.
- The next implementation-branch commit is intended to trigger the exact-source Android debug APK assembly and API 35 emulator instrumentation workflow. This is a CI validation artifact only, not a release APK or publication.
- The dedicated browser-update RSA trust anchor remains a separate security dependency; no other signing identity will be substituted.


## Verified execution update — 25 December 2026 (latest evidence)

### Debug/API 35 validation — commit 728b188df3d92e939c3ee9eb18102f122993d95e

- Workflow [51780176939](https://github.com/PeareMichael/Syntax/actions/runs/51780176939) completed with failure in the API 35 instrumentation step; workflow build itself successfully compiled/ran JVM tests, assembled the debug APK, and passed package metadata and debug-signature verification.
- JVM JUnit reports: 47 address-resolver tests + 8 update-checker tests = **55 passed, 0 failures, 0 errors**.
- API 35 instrumentation report: **9 tests, 8 passed, 1 failed**. Eight successful tests covered homepage preference persistence, download filename bounds, site permission cancellation scoped to owning tab, remembered/revoked site permission decisions, tab-session persistence, RSA manifest signature/tamper/digest behaviour, bookmarks and history.
- One failed test was `appWebViewUsesRestrictedSettingsAndRendersLocalPage`: the test's ActivityMonitor did not observe `MainActivity` within its original 15-second timeout. The failure occurred at the Activity-launch assertion, before its WebView setting/render assertions. This is a test launch/timeout failure and does not establish that the WebView assertions passed.
- Inspected artifact: [syntax-browser-debug-and-tests, artifact 17846849956](https://github.com/PeareMichael/Syntax/actions/runs/51780176939/artifacts/17846849956), 923,817 bytes; ZIP digest `f025645a1aad1a9c42fd4fee2503fefbbe0ebe6b00b247443ed2fd6a2321fd3c`. Artifact includes debug APK, both JUnit XML reports and API 35 HTML/XML instrumentation report. Emulator probe log was empty for this run.

### Cold-start instrumentation correction

- Commit `7e55153327751c0d6b8c04f3a4a559982d433715` changes both ActivityMonitor launches to start on the instrumentation main thread and extends the observation timeout to 60 seconds; adds launch timing diagnostics and AndroidRuntime/ActivityTaskManager emulator log capture.
- Read-back verified test blob `34a985e18251ae6d7adf3e8ed68e1e9754b16a8f`; latest workflow blob `22a00def287feff1006e7fb117209072be890a90` on the implementation branch.
- JVM workflow [51782515406](https://github.com/PeareMichael/Syntax/actions/runs/51782515406) passed on exact commit `7e55153327751c0d6b8c04f3a4a559982d433715`. This was explicitly JVM-only; it does not validate the emulator correction.
- Full Android workflow [51782513666](https://github.com/PeareMichael/Syntax/actions/runs/51782513666) returned failure with zero jobs. It did not run tests. This is a workflow trigger/run-creation failure; it is not an application test result.

### Personal-use release build and signing validation

- Isolated validation branch `goal0-release-validation`; successful run [51781960359](https://github.com/PeareMichael/Syntax/actions/runs/51781960359), exact commit `3cf30f6340dac3c0ea77278056ad51fd6ddc0b71`.
- Existing PKCS12 key/alias opened successfully; private-key entry was present; actual certificate SHA-256 matched the recorded SYNTAX public fingerprint `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- Release JVM tests, release APK assembly, package check (`com.pearemichael.syntax`, versionCode 1, versionName `0.1.0-foundation`), zipalign, apksigner signature verification and signer-certificate continuity checks passed. Temporary signing keystore was removed from the runner.
- APK SHA-256: `d2b246580ddcc297dc60385d255bd60da3479c10726ef74602b77d6479055dc8`. This APK remained on the ephemeral validation runner. No public release or artifact upload occurred; no APK has been delivered or physically installed.

### Current status and dependencies

- Browser implementation remains active and Goal 0 **is not accepted complete**.
- API 35 cold-start correction still needs a successful instrumentation run on the latest exact app/test commit. Do not count the failed zero-job run as a test.
- First-release rendering engine recommendation/decision: Android System WebView, recorded with footprint/security trade-offs in `docs/ANDROID_BROWSER_ARCHITECTURE.md`. Minimum Android API support remains provisional; API 26 is not accepted without test evidence.
- Browser update verifier deliberately fails closed: `browser_update_public_key` remains empty. A dedicated RSA update-manifest trust anchor, signed manifest and release source must be approved/provisioned; do not reuse APK or plugin keys.
- Physical Galaxy A14 installation/operation, visual/accessibility acceptance and minimum-API review remain outstanding.
- PR #1 remains draft and unmerged; use a reviewed clean integration branch rather than force-merging its stale/conflicting history.
- Device 2 plugin-host work remains paused; Goal 1 has not started.

**Next action:** rerun the API 35 validation only after confirming the workflow trigger configuration is eligible on the exact branch head; inspect all nine instrumentation results and retain the XML/HTML/log evidence.

## API 35 instrumentation result — workflow 51783812427 — 25 December 2026

- Exact tested branch/commit: `implementation/android-browser-foundation` / `ad8505fe21410bddd232e54d28d5a55a127e64f7` (test-only clean-task Activity launch correction).
- Workflow [51783812427](https://github.com/PeareMichael/Syntax/actions/runs/51783812427), run #75, reached terminal state **failure**. Android job `160089404395` completed; steps 1–9 passed, API 35 instrumentation step 10 failed, emulator log capture step 11 passed, and artifact upload step 12 passed.
- JVM companion workflow [51783812388](https://github.com/PeareMichael/Syntax/actions/runs/51783812388) passed on the same commit. Its JUnit reports show BrowserAddressResolverTest 47/47 and BrowserUpdateCheckerTest 8/8: **55/55 JVM tests passed**.
- API 35 JUnit XML and HTML report: **9 tests, 8 passed, 1 failed (88%)**. The only failure is `appWebViewUsesRestrictedSettingsAndRendersLocalPage`, with `AssertionError: Root window insets must be dispatched` at `BrowserEngineSmokeTest.java:70`. The ActivityMonitor launch assertion passed; probe log records `main-activity-launch-observed=true;elapsedMs=38216`.
- Diagnosis: this test reads `root.getRootWindowInsets()` immediately after ActivityMonitor observes the Activity. `MainActivity.onCreate` installs an `OnApplyWindowInsetsListener` on its root and applies status/navigation/cutout padding when the framework dispatches insets. The observed null value is consistent with the test inspecting the view before the first insets dispatch. It does **not** establish a production WebView/security defect; WebView settings and local-page rendering assertions were not reached in this run. Emulator probe log contains no `FATAL EXCEPTION` or app-process crash signature; it records a very slow emulator/activity launch and the successful Activity observation.
- Artifact [syntax-browser-debug-and-tests, ID 17848008023](https://github.com/PeareMichael/Syntax/actions/runs/51783812427/artifacts/17848008023), 929,995 bytes, SHA-256 `a41134659561a0fc942eb7b355a3648fcd6f8eeab64c6f6e4bb8e920f58576d3`, contains the debug APK, both JVM XML reports, API 35 XML/HTML reports and the 21,182-byte emulator probe log. Artifact was inspected locally; no APK was installed or released.
- Smallest justified next change: make the instrumentation wait (off the UI thread, with a bounded timeout) for `root.getRootWindowInsets()` to become non-null after Activity launch, then perform the existing padding assertions. Do not weaken/remove the assertions or alter production inset handling without new evidence. Re-run the full API 35 test on the resulting exact commit.
- Goal 0 remains incomplete. API 35 acceptance is not passed; minimum-API evidence, physical Galaxy A14 operation, visual/accessibility/lifecycle acceptance and dedicated updater RSA trust-anchor/signed-update validation remain outstanding. PR #1 remains draft/unmerged. Device 2 remains paused; Goal 1 has not started.

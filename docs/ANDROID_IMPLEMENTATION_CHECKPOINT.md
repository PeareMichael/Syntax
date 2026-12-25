# SYNTAX Android implementation checkpoint

> **Historical evidence ledger.** Entries below preserve their original branch/commit context and are not a live status summary. Current status and corrections are appended at the end and in the Goal -1 source/CI audit records.

**Checkpoint:** Native browser scaffold built, unit tests passed, APK metadata and debug signature verified in GitHub Actions.  
**Branch:** `implementation/android-browser-foundation`  
**Verified implementation/build commit:** `90ec7d273c9d58827530faa49dfb5b8ecafdab09`

## Source implemented

- [x] Native Android application module and manifest.
- [x] Java 17 build configuration; AGP 9.5.0 and Gradle 9.6.0 pinned in CI.
- [x] Purple browser chrome with address/search and navigation controls.
- [x] WebView candidate with restrictive defaults.
- [x] Seven address resolver unit tests.
- [x] Branch-scoped CI workflow.
- [x] `testDebugUnitTest` passed: 7 tests, 0 skipped, 0 failures, 0 errors.
- [x] `assembleDebug` passed.
- [x] APK package metadata verified as `com.pearemichael.syntax`, versionCode 1, versionName `0.1.0-foundation`.
- [x] APK debug signature verified by `apksigner` (APK Signature Scheme v2).
- [x] APK and JUnit XML uploaded as CI artifacts; downloaded and inspected.
- [ ] Debug APK installed and smoke-tested on a physical Android 15 device.
- [ ] GeckoView comparison; final engine choice remains open.
- [ ] Final min/target SDK policy and compatibility matrix.
- [x] Standard Gradle 9.6.0 Wrapper scripts/JAR committed from upstream `v9.6.0`; distribution checksum pinned to the official release value.
- [x] CI checks the official Wrapper JAR SHA-256 and uses the Wrapper for build/test tasks.
- [ ] Exact commit's Wrapper-based CI run passes (pending emulator smoke test).

## Verified CI evidence

- Successful earlier run: [51664129595](https://github.com/PeareMichael/Syntax/actions/runs/51664129595)
- Tested head SHA: `90ec7d273c9d58827530faa49dfb5b8ecafdab09`
- Gradle command: `gradle --no-daemon clean testDebugUnitTest assembleDebug`
- Result: `BUILD SUCCESSFUL`; test, assemble, package metadata, signature verification and artifact upload steps all passed.
- Test report: `BrowserAddressResolverTest` — 7 tests, 0 skipped, 0 failures, 0 errors.
- Artifact: `syntax-browser-debug-and-tests`, ID `17798773862`, 873,024-byte ZIP.
- Extracted APK: 880,486 bytes; SHA-256 `9c30b374e1f5ba01e0d88664410fcae9cda204fe2a832e523045dc2f7e5b38f9`.
- APK package ID/version were printed by `aapt dump badging`; `apksigner verify --verbose` reported v2 signature verification true.
- APK ZIP integrity check passed with no errors.
- The APK has not been installed or device-tested.

## Evidence boundaries

A successful build does not prove browser behaviour on a physical device. The APK uses the standard Gradle debug signing configuration, not a user-controlled release key. No release signing, key creation/change, publishing, deployment or merge occurred. The pull request remains draft and must not be merged without required approval.

## Current workflow verification boundary — 24 December 2026

The current branch workflow `.github/workflows/android-browser-build.yml` includes official Gradle Wrapper JAR checksum verification, Wrapper-based build/test execution, and an API 35 emulator smoke test that checks the WebView provider, restrictive settings and local-page rendering.

The earlier run [51664129595](https://github.com/PeareMichael/Syntax/actions/runs/51664129595) succeeded for source commit `90ec7d273c9d58827530faa49dfb5b8ecafdab09`, but did not execute the newer Wrapper checksum or emulator smoke-test steps. Those newer workflow gates remain pending until a run on the current workflow revision completes successfully.

No physical-device installation or test is established by an emulator run. WebView remains a prototype candidate; GeckoView comparison and final Android support policy remain open. This checkpoint does not authorise merging the draft PR.

## API 35 emulator CI failure and runner-tooling correction — 24 December 2026

**Workflow run:** [51665423637 — failure](https://github.com/PeareMichael/Syntax/actions/runs/51665423637)

The run verified the Gradle Wrapper JAR checksum, completed `clean testDebugUnitTest assembleDebug`, and passed APK package metadata plus debug-signature verification. The API 35 emulator step failed before emulator boot or instrumentation tests began: the shell reported `adb: command not found`. This is a CI runner PATH/tool installation defect, not evidence of an application/WebView test failure.

The workflow was corrected to install Android `platform-tools`, add `$ANDROID_HOME/platform-tools` and `$ANDROID_HOME/emulator` to PATH, and assert that the executables exist. Subsequent CI runs confirmed those checks pass.

## Wrapper build failure and CI diagnostic-capture hardening — 24 December 2026

**Workflow run:** [51665803180](https://github.com/PeareMichael/Syntax/actions/runs/51665803180)  
**Source checkpoint:** `835383719b545284998954b4fbda82e129255914`.

The run passed Android SDK installation and the official Gradle Wrapper JAR checksum. The Wrapper-based `clean testDebugUnitTest assembleDebug` step failed. APK metadata/signature verification and API 35 emulator tests were skipped. The job's always-run log-capture step remains in progress; GitHub's job-log download endpoint has returned BlobNotFound, so the exact Gradle exception is still **unknown**. Do not invent a root cause.

A separate diagnostics defect was hardened in commit `9b67285a73b6df396933b407fb7e7a0605d2948a`: the capture step now has a one-minute timeout, a 10-second command timeout plus forced kill-after, output redirection and a missing-ADB fallback. The workflow file was read back and verified at blob `96d4316a3256d16a7e1bb3ee536409347796d625`.

The retry [51666278213](https://github.com/PeareMichael/Syntax/actions/runs/51666278213), on source commit `315d14e1d60af36ea11b040fe78528553ccb2e1c`, passed the Wrapper checksum, `clean testDebugUnitTest assembleDebug`, APK metadata/signature verification and artifact upload. Gradle reported `BUILD SUCCESSFUL` and the unit tests completed. This establishes that the Gradle failure did not reproduce on the retry; it does not reveal the original failure's precise cause. The emulator smoke test then failed for the separate AVD issue below.

## API 35 AVD path correction — 24 December 2026

Run [51666278213](https://github.com/PeareMichael/Syntax/actions/runs/51666278213) completed with a successful Gradle build, unit tests, APK metadata/signature checks and artifact upload (artifact ID `17800824517`; ZIP SHA-256 `fe7332ae7a8b23c52bc22829fe7dcd2ad16223e2ee4f43f7f096be69553a091e`). Its emulator smoke test failed before boot: the emulator reported `Unknown AVD name [syntax-api35]` and that `$HOME/.android/avd/syntax-api35.ini` did not exist. The evidence establishes that the AVD definition was not present at the location the emulator searched; no application-level emulator test ran.

Corrective workflow change committed on the isolated implementation branch:
- Commit: `4370b42316dd07fcff3af680a032ba9840aa23a1` — `ci(android): pin emulator AVD storage path`.
- Explicitly exports `ANDROID_AVD_HOME="$HOME/.android/avd"` and creates that directory before AVD creation.
- Uses an explicit newline input to `avdmanager`.
- Asserts both the AVD `.ini` and `.avd/config.ini` exist before launching the emulator, and prints the registered AVD list for diagnostics.
- Workflow read-back verified blob SHA `9d66d2b23e67d60976346baf5c34c82ea97dd58e`.

**Next gate:** verify the new workflow run from commit `4370b42316dd07fcff3af680a032ba9840aa23a1`. If the emulator starts, inspect the WebView smoke-test result and only fix confirmed failures. Continue attempting to retrieve logs for run `51665803180` when GitHub makes them available. No physical-device test, release signing, merge, or publication is established or authorised.

## Address resolver edge-case coverage — 24 December 2026

Expanded the pure JVM unit-test suite from 7 to 12 cases without changing production navigation behaviour. Added explicit checks that file URLs and credential-bearing URLs are converted to search queries, IPv6 literal hosts are accepted, malformed ports become search queries, and reserved search-query characters are percent-encoded.

- Test file: `app/src/test/java/com/pearemichael/syntax/BrowserAddressResolverTest.java`
- Commit: `093db884d7b3ea2dc5964df04274ec13900096ac`
- Read-back blob: `1e1c30eed2424ed842501826cc077cee0a4089ed`
- Verification status: source and test changes read back from the implementation branch. CI execution for this exact commit is pending; no test-pass claim is made yet.

The concurrent workflow run `51667880440` is still executing the earlier documentation commit `183486e23d0912d5dc02d4aa769632a3ef87915f`; its SDK installation and Wrapper checksum steps passed and the Gradle unit-test/build step is in progress. That run cannot verify the later test-only commit.

## API 35 emulator acceleration correction — 24 December 2026

The API 35 AVD path correction succeeded in run [51667078458](https://github.com/PeareMichael/Syntax/actions/runs/51667078458): the AVD was created and registered at `$HOME/.android/avd/syntax-api35.avd`. The run also passed the Wrapper checksum, all then-current JVM unit tests, debug APK assembly, APK metadata and debug-signature verification, and artifact upload.

The emulator then exited before boot with an explicit runner error: software CPU emulation using `-accel off` is not enabled unless `ANDROID_I_WANT_MY_TCG=yes` is set. No application-level emulator test ran.

Evidence-backed workflow correction:
- Commit: `ffc3f7144db294627ee98d3a8ad286449c9b0ede`.
- Export `ANDROID_I_WANT_MY_TCG=yes` before launching the emulator with `-accel off`.
- Add `-no-metrics` so the CI emulator does not prompt for usage-metrics configuration.
- Increase the ADB connection wait to 300 seconds and the boot-completion polling budget to 15 minutes to account for slower software emulation.
- Workflow read-back blob: `1f0884cbccaa522522abbdb6c1006aeb9d3a1fcd`.

The correction is committed and read back. Its CI result is pending; do not claim emulator boot or smoke-test success until a run on this exact workflow revision completes.

## CI validation diagnosis and run de-duplication — 24 December 2026

The unit-test step failed after the 12-case resolver test expansion. The workflow job-log endpoint returned `BlobNotFound`, but the CI artifact JUnit XML provided exact evidence: 12 tests ran, 1 failed, and the failing test was `ipv6LiteralAddressIsAccepted`; JUnit reported expected `https://[2001:db8::1]/` but actual `https://[2001:db8::1]`. The artifact was `17802040626` from run `51668028620` (SHA-256 `5e63d2537069310e13c1025ec787255d241ed1a9617fd8c5900719bbf89be92b`). A local JDK URI probe independently confirmed the actual serialization. Corrected the test expectation without changing production code.

- Test correction commit: `0630b0770fad3335a7694296700a2b8fc03f456f`.
- Test file read-back blob: `46f8bafb1c7fe21242f0a06fd5778d7a834cc5b7`.
- The test correction is a source-level diagnosis supported by the JDK probe; its CI pass remains pending.

Multiple push-triggered Android workflow runs were concurrently installing the same SDK and building successive commits. Added a branch-scoped GitHub Actions concurrency group with `cancel-in-progress: true` so only the newest validation run for this branch continues, avoiding redundant runner work.

- Workflow optimisation commit: `4c37b4584f4249593177c42f154994aeaee8c197`.
- Workflow read-back blob: `65c95b1ca95bd02f825f6cac5a99b613796fa420`.

The API 35 emulator's previous failure was explicit: `-accel off` requires `ANDROID_I_WANT_MY_TCG=yes`. Although that override was briefly added, GitHub documents hardware acceleration support on hosted Linux runners, and the Android emulator CI reference recommends enabling KVM. The current workflow therefore uses a dedicated KVM setup step (udev permissions plus `/dev/kvm` checks) and launches with `-accel on` rather than slow TCG software emulation. This is the preferred fast path; the next run must prove KVM availability, emulator boot and the smoke test. No emulator pass is claimed.

## Browser P1 hardening — 24 December 2026

**Implementation branch:** `improvements/browser-p1-hardening`  
**Initial P1 implementation commit:** `07c1e2476f31da040aa0c5e09cd5e1b64e233381`  
**Parent:** `a8074e7348ca6f239a08cf443eee7ed4431de24d`

Implemented the three highest-priority findings from the source review:

- **HTTP policy consistency:** typed `http://` addresses are upgraded to HTTPS; production top-level navigation now permits only HTTPS URLs with a valid host and no embedded credentials. The manifest's cleartext-disabled setting remains unchanged.
- **Production navigation test coverage:** the API 35 smoke test no longer replaces the app's production `WebViewClient`. A shared `BrowserNavigationPolicy` is used by production navigation and dedicated JVM regression tests for HTTPS, HTTP, file, content, JavaScript, intent, credentials and malformed URLs.
- **Session restoration:** restored WebView history now synchronises the address field and Back/Forward controls. Instrumentation coverage saves a multi-page session, navigates away, restores it and checks the restored URL and Back availability.

Eight implementation/source/documentation paths were committed and read back from GitHub with matching blob SHAs. This checkpoint record is the ninth changed path; its update commit is `b3562ebbbcaacae778e65867109abcd606d0f473`. The P1-only checkpoint was verified at `b3562ebbbcaacae778e65867109abcd606d0f473`; follow-on crash handling and IDN changes were committed later. See the optimisation/cleanup checkpoint below for the current branch head.

**Verification boundary:** source read-back and static assertions passed. JVM tests, Android instrumentation tests and APK build have **not** been run for this commit. The existing Android build run `51669645751` is tied to parent commit `a8074e7...`; this work is on a separate branch to avoid triggering another build before the user is notified. No build was started, no PR was merged, and no release/signing action occurred.

**Next gate:** inspect the exact changes, then ask the user before starting a CI build for this implementation branch or transferring these changes to the build-triggering implementation branch.


## WebView failure handling — prepared on isolated improvement branch

**Commit:** pending  
**Parent:** `ef5dfd5aad68a7d7a2fd3c78309e8f5d58b9d956`

- Added explicit SSL-error cancellation. SYNTAX never proceeds through an untrusted certificate; users receive a clear warning.
- Added WebView renderer-exit recovery for API 26+: remove and destroy the failed WebView without making further calls into the terminated renderer, then recreate the Activity so a fresh browser view is constructed.
- Preserved file/content access restrictions, mixed-content blocking, Safe Browsing and HTTPS-only navigation.

**Verification boundary:** source-level change only. No JVM test, instrumentation test, APK build or physical-device test has run for this change. Renderer termination is an Android platform lifecycle event and still needs an emulator/device regression test. The SSL cancellation path needs a test harness or controlled invalid-certificate test before being called fully verified.


## URL resolver international-domain handling — prepared

**Parent commit:** `640fd8c54bff81d5da64abdb40d6a32498a6f94d`

- Added IDN hostname conversion to ASCII/Punycode before a URL is handed to WebView.
- Added regression cases for a Unicode domain and preservation of explicit port, encoded path and fragment.
- Existing HTTPS-only navigation and HTTP-to-HTTPS upgrade policy remains unchanged.

**Implementation commit:** `90d243ffbf23fa501bb0a6184c0f558c66a30547`. Resolver and test files were read back from GitHub; CI verification is pending.

**Verification boundary:** source/test changes only. No JVM tests, instrumentation tests or build have run for this commit.


## Optimisation and cleanup pass — source checkpoint

**Branch:** `improvements/browser-p1-hardening`  
**Base commit:** `81b53ce32835cb0a88b696220216d7ef08bfab33`

- Reformatted the address resolver and its regression tests for consistent readability.
- Corrected IDN normalisation to preserve raw percent-encoded path, query and fragment bytes; added regression tests for encoded separators and ports.
- Simplified renderer-exit cleanup: avoid invoking additional WebView operations after renderer death, detach and destroy the failed view, and guard against duplicate recovery callbacks.
- Tightened the shared HTTPS navigation policy to reject out-of-range ports and added corresponding regression coverage.
- Normalised instrumentation-test imports and removed fully-qualified Instrumentation references.

**Verification boundary:** these are source and test changes only. No build, JVM test execution, emulator test, APK generation, merge or release was started. GitHub read-back is required after commit; runtime behaviour remains unverified until an approved build/test run.


The cleanup pass also rejects out-of-range numeric ports at address-entry resolution, with a regression case for port 65536. The shared navigation policy independently enforces the same upper bound.


A standalone Java 21 compilation/probe caught and corrected a compatibility detail during cleanup: Unicode host normalisation now retains the resolver's existing trailing-slash output when the input has no path. The probe also checks preservation of encoded path/query/fragment separators and port boundaries. This is a local pure-Java check, not an Android/Gradle build or CI test run.


## Optimisation and cleanup result — 24 December 2026

**Branch:** `improvements/browser-p1-hardening`  
**Cleanup base:** `81b53ce32835cb0a88b696220216d7ef08bfab33`  
**Cleanup implementation:** `6f329f6b0f3b91d259512a35aaee69b6542df640`  
**Follow-up correctness fixes:** `0f0e5fddec9f1df37879f99ec1e10e090a5c7775`, `31c34e5750b72d4c450abc28010876f952690023`, `4eb227967df7b96a48bd7e3a2dfc8600c9909af3`.

The cleanup pass:
- Reformatted the resolver and tests into readable, consistent Java layout.
- Preserved raw percent-encoded URL path, query and fragment components while converting Unicode DNS names to IDN ASCII.
- Preserved the established trailing slash for Unicode domains entered without a path.
- Rejected out-of-range numeric ports in both address resolution and the shared navigation policy.
- Simplified renderer-crash recovery by detaching/destroying the failed WebView without further calls into the dead renderer, and guarded duplicate recovery callbacks.
- Tidied instrumentation-test imports and removed an unused resolver helper.

Regression coverage now includes encoded path/query/fragment separators, IDN port preservation, default path output, and invalid port boundaries.

**Local verification:** the two pure-Java production classes compiled with Java 21 using `javac -Xlint:all`; a standalone probe passed 8 assertions covering IDN/default path, raw encoded components, IDN port, HTTP upgrade, invalid port handling, and HTTPS navigation policy. This is not the project's Gradle/JUnit suite and does not establish Android instrumentation, APK build, emulator or physical-device behaviour.

**Not run:** no Gradle build, Android test, APK generation, CI workflow, merge, release, signing or deployment. The user explicitly requires advance notice before a new build; that approval gate remains in force.


## Follow-up edge-case regression coverage — 24 December 2026

Added focused resolver and navigation-policy tests for uppercase HTTP/HTTPS schemes, Unicode domains with invalid ports, empty and malformed ports, relative URLs and whitespace-containing navigation targets. These tests extend existing coverage without changing production behaviour. Source and test read-back is required; the Gradle/JUnit suite remains unexecuted until the user approves a build.


## Additional URL validation cleanup — 24 December 2026

**Branch:** `improvements/browser-p1-hardening`  
**Source/test commit:** `7e6bf6edda9a840ffa7768a631d53053a573239c`  
**Corrective commit:** `4023769197daa3e117843731e8b8a1fd86a6b8da`

Expanded resolver and navigation-policy regression coverage for uppercase schemes, malformed/empty ports, relative URLs and whitespace. The standalone Java 21 probe exposed a subtle URI parsing behaviour: `https://example.com:/` is reported with no numeric port by `java.net.URI`. Both address resolution and production navigation policy now explicitly reject an authority ending in an empty port delimiter. Regression tests cover both paths.

**Local verification:** exact production logic was compiled with Java 21 using `javac -Xlint:all -Werror`; a standalone probe passed 17 assertions, including Unicode domains, preservation of encoded URL components, HTTP-to-HTTPS upgrade, valid and invalid ports, uppercase HTTPS, credential rejection, relative URLs and whitespace. This is a focused pure-Java check, not Gradle/JUnit, Android instrumentation, APK, emulator or physical-device verification.

**GitHub verification:** source/test/documentation changes are committed on this isolated branch and read back from GitHub. No build or CI workflow was started. The branch is not merged and no release or signing action occurred.


## Production WebView HTTPS navigation regression — 24 December 2026

**Commit:** `b89cae7bfc0cc42de9914afd90bfe3ebe4bd6317`

Extended the API 35 instrumentation smoke test to click an HTTP link from a locally rendered HTTPS-origin page and assert that the production WebView remains on the original HTTPS page. Unlike the existing pure-JVM policy tests, this exercises the WebViewClient actually installed by `MainActivity`, closing a gap between policy-unit coverage and app wiring.

**Verification boundary:** test source was committed and read back from GitHub (blob `177891e15d796799ecf3f5ea03ff43b0ecf007d6`). The test has not been executed. No Gradle build, CI run, APK generation, emulator test, physical-device test, merge or release was started. The user's build approval gate remains active.


## Browser navigation touch-target improvement — 24 December 2026

**Commits:** `dc8cb536fc34eff4d827d5ccc52d7328347161ca`, `e895f177f2863246cd6a02eccf6b827d415928bd`, `39dad08944c510d8c08fc4e0bceb3ab2dd7f3c78`

Expanded the four browser navigation controls from 42dp to 48dp high, meeting the common Android minimum touch-target recommendation. Added stable IDs for Reload and Home, and instrumentation assertions that all four navigation controls render at least 48dp high.

**Verification boundary:** source and test changes committed; execution is pending. No Gradle build, CI run, APK generation, emulator test, physical-device test, merge or release was started. The build approval gate remains active.


## Android 15 system-bar inset API modernisation — 24 December 2026

**Commits:** `8add16a2ada3e67ecfd5e18cb9c5c3c1cc3b47a6`, `f714c52ac46c028f31808d338f9b0c3181d375a9`

Updated the edge-to-edge root inset listener to use `WindowInsets.Type.systemBars()` and `android.graphics.Insets` on API 30+, retaining the legacy inset accessors only for API 26–29. Kept display-cutout safe-inset handling. Updated the API 35 instrumentation assertions to use the modern system-bars API and verify left/right as well as top/bottom content padding.

**Verification boundary:** source and instrumentation changes committed; test execution is pending. No Gradle build, CI run, APK generation, emulator test, physical-device test, merge or release was started. The build approval gate remains active.


## Fresh source review — first reviewable APK readiness — 24 December 2026

**Reviewed branch:** `improvements/browser-p1-hardening`  
**Reviewed commit:** `768c8fb5a5723c75149f2707ab7c1ccecfa49033`

Re-read the current Activity, address resolver, navigation policy, manifest, app build configuration, theme, JVM regression tests, Android instrumentation smoke test and Android CI workflow at this exact commit.

Review conclusions:
- The HTTPS-only navigation policy is shared by production WebView wiring and JVM regression tests; typed HTTP addresses are upgraded to HTTPS.
- WebView file/content access, file-URL access, mixed content and third-party cookies remain restricted; Safe Browsing is enabled and SSL errors are cancelled.
- Browser session restoration synchronises address and navigation controls; renderer-exit recovery recreates the Activity.
- The API 35 edge-to-edge path uses modern system-bar insets, with a legacy API 26–29 path and display-cutout safe insets.
- The four navigation controls have 48dp layout heights, with instrumentation assertions.
- Resolver and policy tests cover IDN hosts, encoded URL components, unsupported schemes, credentials, malformed/empty/out-of-range ports and whitespace.
- No additional source change was justified by this static review; changing lifecycle, inset or error handling without runtime evidence would be speculative.

**Verification boundary:** this was a source/configuration review and GitHub read-back only. No test command, Gradle build, CI run, APK generation, emulator or physical-device test was started. The latest instrumentation additions remain unexecuted. No merge, release, signing or deployment occurred.

**Next gate:** obtain explicit user approval for the exact build/test plan before running the Gradle unit tests, assembling the debug APK, verifying its metadata/signature or starting API 35 instrumentation tests. Do not start a build or CI workflow without that approval.


## Additional Android browser security assertions — 24 December 2026

**Commit:** `6bea381fe174189fd771f28c2cccfe56800e9b8a`

Extended the API 35 browser-engine instrumentation smoke test to assert three existing production safeguards directly on the running app:
- JavaScript cannot open windows automatically.
- Multiple WebView windows are disabled.
- The application does not opt into cleartext traffic in its manifest/application flags.

These assertions cover configuration already present in `MainActivity` and `AndroidManifest.xml`; no production behaviour or dependencies were changed. This is a test-only hardening step to make the first APK review's security evidence more complete.

**Verification boundary:** test source committed and read back from GitHub. The test has not been executed; no Gradle/JUnit command, Android instrumentation run, build, CI dispatch or APK generation was started. No merge, release, signing or deployment occurred.


## Follow-up review after security-test hardening — 24 December 2026

**Reviewed commit:** `118edf07759b830f8e8a338c29552768234e3709`  
**Branch:** `improvements/browser-p1-hardening`

Re-read the address resolver and its JVM tests, HTTPS navigation policy and tests, app manifest, WebView configuration, API 35 instrumentation smoke test, Android resources, Gradle configuration and CI workflow.

Review findings:
- Address resolution consistently upgrades explicit HTTP input to HTTPS, defaults bare hosts to HTTPS, converts international DNS names to ASCII while preserving raw URL components, and turns unsupported or malformed input into an encoded search query.
- Navigation policy rejects non-HTTPS schemes, missing hosts, credentials, malformed authorities and invalid ports.
- Instrumentation now directly asserts JavaScript popup and multiple-window restrictions and the absence of the cleartext-traffic application flag, in addition to existing WebView restrictions, local-page rendering, HTTPS-link blocking, touch-target and session-restore checks.
- Manifest cleartext traffic is explicitly disabled; the app requests only internet permission.
- No further source change was justified by this static pass. The remaining uncertainty is runtime behaviour, so additional speculative source edits would not be a better next step than executing the existing test plan.

**Verification boundary:** static source/configuration review and GitHub read-back only. No Gradle task, unit test, instrumentation test, CI workflow, build, APK generation, emulator or physical-device test was run. No merge, release, signing or deployment occurred.

**Next gate:** obtain explicit approval for the exact build and test plan before any build, CI dispatch, APK generation or emulator instrumentation execution.


## Approved working release build execution — 24 December 2026

**Approved source baseline:** `2244719c5b2981ee77de21169b9fe61ab5c44cd5`  
**Build workflow commit:** `3641bf6b05916c3372987fbef3a1199dc157c286`  
**Branch:** `improvements/browser-p1-hardening`

The user explicitly approved a working, installable non-debug browser APK, not a store-ready release. A dedicated GitHub Actions workflow, `.github/workflows/android-working-release.yml`, was added for this bounded validation.

Workflow plan:
- Verify the Gradle Wrapper JAR checksum.
- Run JVM unit tests and `assembleRelease`.
- Sign the release APK with an ephemeral two-day test key generated on the runner; the key is not a production key and is deleted after signing.
- Verify APK package metadata and signature.
- Boot an API 35 emulator, run the existing debug instrumentation suite, then install and launch the signed release APK.
- Upload the working release APK and test evidence as a seven-day CI artifact.

The workflow has read-only repository permissions. It does not publish, deploy, create a GitHub release, merge a pull request, or use production signing credentials. The resulting APK is a working test build and is not suitable for Play Store distribution or upgrades signed with any future production key.

**Execution evidence at documentation time:** workflow file committed and read back; workflow registered as active by GitHub; no workflow run had yet appeared in the Actions run list. Build/test outcome remains pending and must not be represented as passed until the run and artifacts are inspected.


## Instrumentation test compilation correction — 24 December 2026

**Source baseline:** `8f21c7880a71f562fa1d958250fa5be692f01441`  
**Workflow run:** [51673731852](https://github.com/PeareMichael/Syntax/actions/runs/51673731852)

The latest working-release workflow completed the JVM tests, release assembly and temporary test-key APK signing/verification, but Android instrumentation-test compilation failed because `BrowserEngineSmokeTest` calls `MainActivity.restoreBrowserState(Bundle)` while that method was private. The emulator install/launch step was therefore skipped. The uploaded artifact is not evidence of an installable, runtime-tested APK.

A minimal source correction changes only `restoreBrowserState(Bundle)` from private to package-private. This keeps the method unavailable outside the application package while allowing the instrumentation test, which is in the same package, to exercise the existing session-restore path. No runtime logic or public API is changed.

**Verification boundary:** source change and documentation only. No Gradle task, build, CI workflow, APK generation, signing operation, emulator test, installation, merge or release was run after this correction. The next validation still requires the user's explicit approval to start a build/test workflow.


The temporary signing-key step in the working-release workflow was also hardened with a restrictive umask and an EXIT cleanup trap, so the ephemeral keystore is removed even when key generation, APK signing or verification fails. This changes workflow source only; the workflow has not been rerun.



## Recovery checkpoint — working-release workflow and API 35 instrumentation — 24 December 2026

### Recovered workflow attempts

- [Run 51673344430](https://github.com/PeareMichael/Syntax/actions/runs/51673344430) was cancelled during Android SDK installation; no APK assembly or signing step ran.
- [Run 51673373449](https://github.com/PeareMichael/Syntax/actions/runs/51673373449) passed JVM tests and release APK assembly but failed at the temporary PKCS12 signing step. The log showed a key-password/store-password mismatch while the workflow still used separate values and a JKS path. The subsequent workflow change standardised on PKCS12 and one password.
- [Run 51673731852](https://github.com/PeareMichael/Syntax/actions/runs/51673731852) passed release APK assembly, temporary signing and APK signature verification, then failed while compiling the instrumentation test: `restoreBrowserState(Bundle)` was private. The descendant branch `fix/browser-session-restore-test-access` already corrected this to package-private for same-package test access. The run did not reach emulator tests or release APK installation.

### New recovery changes

**Branch:** `recovery/browser-p1-test-and-build-gates`

1. Updated `BrowserEngineSmokeTest` so root view/insets access, WebView lookup, navigation view access, WebSettings reads and third-party-cookie checks execute on the Android main UI thread. Assertion failures are captured on the UI thread and rethrown as a test failure on the instrumentation thread. Existing touch-target, navigation-policy, HTTPS-link blocking and session-restore checks are retained.
2. Changed `.github/workflows/android-working-release.yml` to remove its automatic push trigger. The workflow now runs only by manual dispatch with a required explicit approval choice, and the job-level condition checks that exact approval value. The existing temporary-key restrictive umask and unconditional cleanup trap are retained.
3. The existing session-restore visibility correction is preserved from the parent branch; no public API is introduced.

**Read-back evidence:**
- Instrumentation test blob: `efa0dda9b6eab3cfec1f47d33899e8ffdcb9ddde`.
- Working-release workflow blob: `cad529b2e505fd7d343b4105fbe6784dc8011bdf`.
- Workflow approval guard and manual-only trigger were verified by fetching the file back from GitHub.

**Verification boundary:** no Gradle task, APK build, signing operation, workflow dispatch, instrumentation rerun, emulator test, installation, merge or release was started during this recovery. The test-thread correction is source-level only and remains unexecuted. The working-release workflow now requires a fresh manual dispatch with the exact approval input before it can build or sign a temporary test APK.



**Follow-up test-thread correctness check:** `Instrumentation.waitForIdleSync()` remains on the instrumentation thread, before entering `runOnMainSync`; only Android view/WebView operations run on the UI thread. This avoids blocking the main looper while waiting for idleness. Follow-up commit `3e293a371d4c6fafec76b367523c6701a4d8bc40`; test blob read-back `8f1b3c2efafaaf611ccde059524bdc529f7bcf94`. This remains source-level verification only; no test or APK build was run.


## Release-first readiness audit — 24 December 2026

**Reviewed branch:** `recovery/browser-p1-test-and-build-gates`  
**Reviewed source commit:** `5d093e3948a212a1e88f9edcf90a747d10b60379`  
**Review type:** GitHub source/workflow read-only inspection only. No Gradle task, Actions dispatch, APK build, signing, installation or merge was performed.

The owner has approved proceeding toward the first proper release APK and explicitly rejected unnecessary debug APK builds. The release/signing safeguards remain in force: this approval does not authorise production key creation or any signing operation without the separate, exact approval required by `docs/SIGNING_AND_KEY_CUSTODY.md`.

### Findings that block the current workflow from being the approved release run

1. `.github/workflows/android-working-release.yml` currently runs `testDebugUnitTest` and later `connectedDebugAndroidTest`. These tasks build and install the debug app variant, contrary to the owner's release-only/no-debug-build instruction. This workflow must not be dispatched in its current form.
2. The workflow creates an ephemeral two-day test PKCS12 key and signs the output with it. That certificate is not a persistent SYNTAX release identity and cannot provide signing continuity for future updates. It is not a suitable first user release APK.
3. The same workflow runs debug instrumentation before installing the ephemeral-key-signed release APK. The debug app and temporary-key release app have different signing certificates; the workflow must explicitly account for uninstall/reinstall between variants if that testing structure is retained. This is an additional workflow integration issue, not a test result.
4. `app/build.gradle` still declares application ID `com.pearemichael.syntax`, versionCode 1 and versionName `0.1.0-foundation`; the Android compatibility policy remains provisional (minSdk 26, targetSdk 35). The signing policy requires the application ID to be frozen before the first release-signed APK. Confirming/finalising these release identity values is therefore a prerequisite.
5. `docs/SIGNING_AND_KEY_CUSTODY.md` says the dedicated SYNTAX production signing identity is design-only and has not been created. It requires user-controlled encrypted custody and backups, public certificate fingerprint recording, and explicit approval before key creation and each signing operation. No production signing key may be substituted with an EXTENZA key, development certificate or temporary CI key.
6. The API 35 instrumentation-thread correction and session-restore access correction in this branch are source-level changes only. They have not been executed on this exact commit. Earlier runs failed at separate points; they do not validate this recovered source revision.

### Safe release preparation sequence

- Complete the remaining static source/workflow review and reconcile the minimum first-release scope against the approved roadmap.
- Freeze the package/application ID, versionCode/versionName and supported Android API policy before creating the first release identity.
- Prepare a release-only workflow that does not invoke debug APK tasks, does not use push triggers, and does not expose signing secrets to untrusted pull-request workflows. Consolidate release assembly and required release-variant tests into one deliberate run where technically supported.
- Keep the production signing operation separate until the exact source commit, variant, package metadata, signing identity fingerprint, output path and secret-safe signing environment are presented and the owner explicitly approves that operation.
- Only after source/workflow readiness and the required approvals are satisfied, use one planned Actions run. Preserve the run, per-step outcomes, artifact checksum, package metadata and signer fingerprint as evidence.

**Current decision:** do not dispatch the existing working-release workflow. It is not compliant with the no-debug-build instruction and it produces only a temporary-key test artifact. Continue safe preparation; no build or signing has been authorised by this audit.


## Release identity decision — application ID frozen

**Owner confirmation:** 24 December 2026. The permanent SYNTAX Android application ID is `com.pearemichael.syntax`.

- This is a project identity decision, not an approval to create/use a signing key, sign an APK, start a build, publish or install an APK.
- `app/build.gradle` on this branch already declares `applicationId 'com.pearemichael.syntax'`; the existing value is retained. No package rename or source edit is required for this decision.
- Keep the package ID stable for all future SYNTAX updates. Do not reuse another project's package ID.
- Version code/name and the supported Android API policy remain to be reviewed and frozen before the first release build.
- The first production signing identity remains uncreated and requires the separate explicit key-creation approval. Each signing operation still requires its own exact approval.


## Release-only workflow preparation — 24 December 2026

**Branch:** `recovery/browser-p1-test-and-build-gates`  
**Workflow preparation commit:** `360c2a02861a468dbe2f6a20b9ccad5e90d2d38b`  
**Workflow:** `.github/workflows/android-release-only.yml`

A separate manual-only release workflow was added so the existing debug-oriented working-release workflow remains untouched and is not dispatched.

The new workflow:
- Has no push, pull-request or schedule trigger; it can only be manually dispatched.
- Requires the exact approval input: `I explicitly approve this unsigned release APK build and release unit tests`.
- Runs `testReleaseUnitTest` and `assembleRelease`; it does not invoke debug build or debug test tasks.
- Produces an unsigned release APK, verifies its package ID is `com.pearemichael.syntax`, records its SHA-256 checksum and uploads the APK plus test evidence.
- Does not create/use a signing key, sign the APK, run an emulator, install the app, publish a release or merge a pull request.

**Important limitation:** the output is an unsigned APK and cannot be installed as a normal Android app. This workflow validates the release build variant and produces a reviewable artifact; a separately approved signing operation is still needed for an installable APK.

**Verification boundary:** workflow source was committed. No Gradle task, workflow dispatch, APK build, signing, emulator run, installation, merge or release was started. The new workflow has not yet been executed. Its first run requires the exact approval input above.


## Signed development APK workflow preparation — 24 December 2026

**Workflow:** `.github/workflows/android-release-only.yml`  
**Workflow source commit:** `575ca5cbe7c5c743abadfa3758e67e0d872ce8bc`  
**Workflow blob read-back:** `4b4f848fc8cc943e96fc10ec6dec9f65fbc59b5f`  
**Development signing instructions:** `docs/DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md`  
**Instructions blob read-back:** `46f36bafb9500378a4007298fb63fd5587c2fe5a`

The earlier unsigned-only workflow was superseded by a manual-only signed development release workflow. This is the intended route to the first installable test APK, using a dedicated persistent SYNTAX development key rather than an ephemeral temporary key. It remains distinct from any future production release identity.

The workflow:
- Requires a manual dispatch with exact approval input: `I explicitly approve one signed SYNTAX development release APK build and release unit tests`.
- Checks that the four required Actions secrets are present before Gradle build work.
- Runs `testReleaseUnitTest` and `assembleRelease`; it contains no debug APK or debug test task.
- Signs the release-variant APK using the dedicated development PKCS12 key supplied through Actions secrets.
- Verifies package ID `com.pearemichael.syntax`, APK signature and certificate metadata; records SHA-256; uploads the signed development APK and test evidence.
- Removes the temporary runner keystore file on exit.

Required Actions secrets are documented in `docs/DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md`. The repository connector cannot write GitHub Actions secrets, so the owner must populate those values through GitHub. No secret values are requested in chat.

**Approval and verification boundary:** the workflow source and instructions were committed and read back from GitHub. No development key has been generated, no Actions secret has been created, no Gradle task/build/signing/dispatch has been performed, and no APK has been installed. The workflow requires both populated secrets and exact approval in chat before dispatch. This section supersedes the preceding note that described an unsigned-only workflow as the current plan.


**Codespaces provisioning follow-up:** the development signing instructions now include owner-run GitHub Codespaces commands to generate the PKCS12 development key, populate the four Actions secrets through authenticated `gh secret set` standard-input flows, list secret names without revealing values, and inspect the public certificate SHA-256 fingerprint. The exact keystore file must be downloaded from Codespaces before the Codespace is deleted if same-key updates are to remain possible. Documentation blob after read-back: `3ae17eea99694637df7f14c6881eefeb79247782`. This is instruction-only; no Codespace, key or secret was created by the assistant.

## Owner-reported development Actions secrets setup — 24 December 2026

The owner has now reported in chat that the four Android development signing Actions secrets have been created. This supersedes the earlier owner-setup-pending wording above. The repository connector cannot inspect secret presence or values, so this is recorded as an owner report, not independently verified evidence. No secret values were requested or received.

- Reported setup: `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64`, `SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD`, `SYNTAX_DEV_ANDROID_KEY_ALIAS`, and `SYNTAX_DEV_ANDROID_KEY_PASSWORD`.
- Still unverified: secret availability to Actions, keystore decoding, alias/password validity, and certificate fingerprint.
- No workflow dispatch, Gradle task, APK build, signing operation, installation, merge or publication has been performed.
- The exact signed development APK build plan still requires explicit chat approval and a manual workflow dispatch. The workflow remains on this draft branch; no PR merge is authorised.

## Autonomous continuation — source and release-workflow review — 24 December 2026

**Reviewed branch head before this documentation update:** `b4c63bc703f6cd47dd6f7c436465fdc6860a53d0`.  
**Review type:** read-only source and workflow inspection; no Gradle task, test run, Actions dispatch, APK build, signing, installation, merge or publication.

### Source review

Read back the Android application module, manifest, browser activity, address resolver, navigation policy, JVM regression tests and API 35 instrumentation smoke test from the recovery branch. The review confirmed:
- The package identity remains `com.pearemichael.syntax`.
- Typed HTTP addresses are upgraded to HTTPS; production top-level navigation rejects non-HTTPS, malformed and credential-bearing URLs.
- WebView file/content access and third-party cookies remain disabled; mixed content is blocked; Safe Browsing is enabled; no native JavaScript bridge is present.
- The recovered instrumentation test performs WebView/settings/view access on the Android UI thread and propagates captured assertion failures to the test thread.
- Address-resolution and navigation-policy regression tests cover common malformed inputs, unsupported schemes, credentials, port errors, IDN and IPv6 cases.

No production-source change was justified by this static review. The instrumentation changes and current unit-test sources remain unexecuted on this exact branch head; source inspection is not a test pass. The native browser is still a foundation: tabs, bookmarks, persistent history, downloads, settings/data controls, updater and plugin host/runtime are not yet implemented (see `docs/ANDROID_BROWSER_FOUNDATION.md`).

### Release workflow review

Read back `.github/workflows/android-release-only.yml` and `app/build.gradle`. The workflow is manual-only, has a required exact approval choice, runs only `clean testReleaseUnitTest assembleRelease`, uses the four dedicated development signing secrets, verifies package ID and APK signature, records SHA-256 and uploads test evidence. The Gradle release build has no configured Gradle signing identity; the workflow signs the unsigned release APK afterward using the persistent development PKCS12 secret. No debug APK task is included.

The workflow is not yet dispatchable through the normal repository Actions UI while it exists only on this recovery branch: GitHub requires a `workflow_dispatch` workflow to be present on the default branch. PR #6 currently targets `improvements/browser-p1-hardening`, not default branch `main`. A deliberate, owner-approved integration path to `main` remains necessary; no retarget or merge was performed.

### Current verification boundary

- Source and workflow review: completed by GitHub read-back.
- Latest Android unit/instrumentation test outcome for this exact recovery head: not run / unverified.
- Development signing secrets: owner-reported as created; presence, keystore validity, alias and certificate fingerprint not independently verified.
- Release build, signing, workflow dispatch, APK install/device test, PR merge and publication: not performed.
- No new production code was changed during this continuation; this entry records the review and precise next gates only.

## Focused local JVM policy probe — 24 December 2026

To obtain test evidence without starting an Android Gradle build or any APK workflow, the exact `BrowserAddressResolver.java` and `BrowserNavigationPolicy.java` source contents were read back from branch commit `29693fdcac9b4aae7aa4daacb886fb3568431ac5` and compiled with the available local JDK. A temporary, uncommitted assertion harness exercised 24 focused cases covering blank input, HTTPS defaults, IDN conversion and raw path/query/fragment preservation, ports, HTTP upgrade, unsupported schemes, file URLs, credential-bearing URLs, IPv6, malformed ports, HTTPS policy, uppercase schemes, and rejection of HTTP/file/content/JavaScript/intent/credential/invalid URLs.

**Result:** 24/24 focused JVM assertions passed. This is a local source-level probe, not the repository's JUnit suite, not Android instrumentation, not a Gradle run, and not a CI result. It does not verify WebView behaviour or the full app. No repository source code was changed by the probe; no APK build, signing or workflow dispatch occurred.


---

## Current consolidated status correction — 25 December 2026

This addendum supersedes earlier status statements where they conflict. The earlier timeline remains preserved as historical evidence.

### Current browser source candidate
- Candidate branch: `recovery/browser-p1-test-and-build-gates`.
- Exact head: `84f4c7a4648696d03ff0ffdfdb138120ec57df48`.
- Browser Activity, WebView configuration, address resolver, HTTPS navigation policy, resolver/policy unit tests and API 35 instrumentation source are present at that branch.
- This branch is not merged into `main`; `main` still has no Android app/Gradle project.
- The recovery branch's browser source has not been proven by a successful CI run on its exact head.
- The current source still lacks persistent basic settings and the GitHub APK updater/installer handoff required by Goal 0.

### API 35 instrumentation failure — exact root cause
Run [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387), job `159761455055`, ran on the older implementation branch commit `2c7229ac8b6d1802db7e06fb096e19924181385d`. The uploaded artifact `17808665757` shows 12 unit tests passed and the single API 35 instrumentation test failed because `WebView.getSettings()` was called from the instrumentation runner thread rather than the WebView main/UI thread. The exact failure was at `BrowserEngineSmokeTest.java:58`.

The main-thread correction is present in PR #5 / the API 35 fix branch and in the later cumulative recovery source. The recovery head itself has not yet been run through the corrected emulator test. The earlier successful run `51665026405` did not run emulator instrumentation.

### Additional browser branch finding
The separate `fix/address-bar-host-port` branch contained a narrow bare-host-with-port correction (for example `example.com:8080`, `localhost:3000`, and `127.0.0.1:8080`). This helper and four focused tests have now been selectively transplanted into the Goal -1 resolver. The hardened recovery resolver remains the base; the older resolver was not substituted. Exact JVM run 51699810746 on code/test checkpoint `593653e6e6714c5faa0ba2bc5cb2845263004e5d` passed 26 resolver tests.

### Build workflow approval
The original recovery branch's `.github/workflows/android-browser-build.yml` has a push trigger and an unguarded APK build job; it is not the selected active workflow. The Goal -1 branch instead contains the exact manual-approval workflow from `validation/api35-fix-manual-build-gate`: push/PR events do not execute the build job, and the job requires `workflow_dispatch` plus the exact approval input. The two release-oriented workflows on the recovery branch remain reference-only and were not copied into the Goal -1 branch. The gated workflow is still on a draft branch, not `main`; no dispatch occurred.

### Development identities
Development Android and Ed25519 identities were successfully validated read-only in run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730), exact commit `a2048666622faca350bfbce7822745f835f12553`, job `159760552258`, success. Do not ask the owner to recreate or re-enter these secrets. This run did not sign an APK or create a production/release key.

### Goal 0 scope
Goal 0 is the minimum core foundation: WebView-backed browser engine behind a replaceable boundary, basic interface, address/search and navigation, persistent basic settings, and GitHub update discovery/download/verification/Android installer handoff with user confirmation. The complete browser feature set and plugin platform remain later goals.

No APK build, signing operation, merge, release, publication, deployment, branch deletion or history rewrite was performed during this addendum.


## Goal -1 source integration update — 25 December 2026

The browser source has now been selectively copied from `recovery/browser-p1-test-and-build-gates` into `goal-minus-1/project-consolidation`. The copy includes the Android Gradle project, wrapper, Activity, WebView engine, hardened resolver/navigation policy, unit tests, and API 35 instrumentation test. The copied files were read-back checked against the recovery branch blobs.

Additional reviewed changes:
- Bare host:port recognition and four tests were transplanted from `fix/address-bar-host-port` without replacing the hardened resolver.
- `.github/workflows/android-browser-build.yml` uses the explicit approval gate from `validation/api35-fix-manual-build-gate`; push events skip the build job.
- `.github/workflows/android-unit-tests.yml` runs only `testDebugUnitTest`, without APK assembly or signing.

The exact latest JVM-only run is [51699810746](https://github.com/PeareMichael/Syntax/actions/runs/51699810746), job `159818240172`, on code/test checkpoint `593653e6e6714c5faa0ba2bc5cb2845263004e5d`. Its JUnit XML artifact `17815235500` was downloaded and inspected: 26 resolver tests plus 8 navigation-policy tests = 34/34, zero failures/errors/skips. It ran `testDebugUnitTest` only and did not assemble an APK. The contract-validation workflow also runs on pushes to the Goal -1 branch.

No APK build, signing, emulator install, release, publication or deployment was performed.


## Goal -1 JVM unit-test result — 25 December 2026

The first unit-test workflow attempt, run [51696048479](https://github.com/PeareMichael/Syntax/actions/runs/51696048479), did not execute Gradle because the copied `gradlew` file had lost its executable bit (exit 126). The file mode was corrected to `100755`.

The next run exposed two incorrect test expectations for trailing slashes on bare localhost/IPv4 URLs. The resolver correctly returns the URI without an added slash, consistent with its existing IPv6 behaviour; the test expectations were corrected.

Run [51696414123](https://github.com/PeareMichael/Syntax/actions/runs/51696414123), job `159807045287`, then completed successfully on exact commit `8110f55ca69a75270aed0fdc530072ac7c2e2e85`:
- `BrowserAddressResolverTest`: 25 tests, 0 failures, 0 errors, 0 skipped.
- `BrowserNavigationPolicyTest`: 8 tests, 0 failures, 0 errors, 0 skipped.
- **34/34 JVM unit tests passed.**

The workflow ran only `testDebugUnitTest` and uploaded JUnit XML. It did not run `assembleDebug`, `assembleRelease`, signing, emulator instrumentation, APK artifact upload or installation. The API 35 instrumentation test remains unexecuted on this exact integration head.


## Latest exact browser and contract evidence — 25 December 2026

Run [51699810746](https://github.com/PeareMichael/Syntax/actions/runs/51699810746), job `159818240172`, tested code/test checkpoint `593653e6e6714c5faa0ba2bc5cb2845263004e5d`. JUnit artifact `17815235500` was downloaded and read: 26 resolver tests and 8 navigation-policy tests, **34/34 passed**, zero failures/errors/skips.

Run [51698080704](https://github.com/PeareMichael/Syntax/actions/runs/51698080704), job `159812586015`, runner commit `593653e6e6714c5faa0ba2bc5cb2845263004e5d`, pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`: 82 Python checks; four schemas; 10 positive/3 negative Ajv fixtures; 44 deterministic ZIP vectors; 28 exact-code structural rejections; 16 package-stage rejects including two streaming cases.

The latest historical APK workflow [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387), on earlier implementation commit `2c7229ac8b6d1802db7e06fb096e19924181385d`, passed APK assembly and metadata/debug-signature verification (2/2 = 100% APK build stage) but failed later at the API 35 WebView instrumentation test. The artifact contains the debug APK. The corrected instrumentation source is present in Goal -1 but has not run on an emulator/device at the integrated head.

No APK was built from the Goal -1 branch. No new APK build, signing operation, emulator install, release, publication or deployment was started during this Goal -1 work.

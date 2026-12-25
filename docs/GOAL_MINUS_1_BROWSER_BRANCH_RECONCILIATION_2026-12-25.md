# SYNTAX Goal -1 — Browser Branch and CI Reconciliation (Initial)

**Snapshot:** 2026-12-25  
**Repository:** `PeareMichael/Syntax`  
**Working branch:** `goal-minus-1/project-consolidation`  
**Purpose:** Record the first direct branch-to-branch comparison of the Android browser implementation family and correlate the available CI job-step evidence. This is an intermediate audit, not canonical-source selection.

## 1. Browser branch lineage and comparison

The initial browser foundation is on `implementation/android-browser-foundation` (head `2c7229ac8b6d1802db7e06fb096e19924181385d`). Direct comparison results:

| Base | Compared branch | Relationship | Ahead / behind | Changed paths |
|---|---|---|---:|---:|
| `implementation/android-browser-foundation` | `improvements/browser-p1-hardening` | diverged | 30 / 1 | 10 |
| `improvements/browser-p1-hardening` | `recovery/browser-p1-test-and-build-gates` | ahead | 23 / 0 | 6 |
| `recovery/browser-p1-test-and-build-gates` | `fix/browser-session-restore-test-access` | behind | 0 / 19 | 0 |
| `recovery/browser-p1-test-and-build-gates` | `fix/api35-webview-main-thread-smoke-test` | diverged | 4 / 53 | 3 |
| `recovery/browser-p1-test-and-build-gates` | `fix/address-bar-host-port` | diverged | 3 / 53 | 3 |
| `recovery/browser-p1-test-and-build-gates` | `fix/android-kvm-permissions` | diverged | 2 / 53 | 2 |
| `recovery/browser-p1-test-and-build-gates` | `safety/manual-approval-for-apk-ci` | diverged | 2 / 53 | 2 |
| `recovery/browser-p1-test-and-build-gates` | `validation/api35-fix-manual-build-gate` | diverged | 5 / 53 | 4 |

The direct comparisons show:
- The hardening branch adds a hardened address resolver, a central navigation policy, significantly expanded resolver/navigation tests, updated Activity/test code, and a working-release workflow.
- The recovery branch is a direct 23-commit descendant of hardening and adds release-only workflow, modifies the working-release workflow, changes instrumentation test/UI thread handling, and adds signing/Actions documentation.
- The session-restore test-access branch is 19 commits behind recovery and contributes no unique diff against recovery in this comparison. Retain its history, but do not treat it as a stronger current source without new evidence.
- The API 35, address/port, KVM and manual-build-gate branches each contain unique changes not present in the recovery head. They require selective reconciliation; do not replace the recovery branch wholesale with any of them.
- `validation/api35-fix-manual-build-gate` combines API 35 test changes and manual build-gate changes in a separate branch, but it is still based on the older browser foundation. Its unique changes must be assessed individually.

## 2. Unique follow-up changes requiring preservation and review

### API 35 WebView instrumentation
`fix/api35-webview-main-thread-smoke-test` adds 4 commits relative to the recovery branch. Its changed paths are:
- `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java` (42 additions, 25 deletions).
- `docs/ANDROID_IMPLEMENTATION_CHECKPOINT.md` (26 additions).
- `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` (64 additions).

The test change moves WebView, WebSettings, CookieManager and view/window-inset reads onto the instrumentation main thread using `runOnMainSync`, capturing exceptions for assertion on the test thread. This appears to correct a real test-thread access issue, but compile/runtime evidence on the exact branch head is still required. The same test change appears in PR #7's diff.

### Address/port resolver
`fix/address-bar-host-port` adds 3 commits relative to recovery. Changed paths:
- `BrowserAddressResolver.java` (14 additions, 1 deletion).
- `BrowserAddressResolverTest.java` (4 additions, 1 deletion).
- `ANDROID_BROWSER_FOUNDATION.md` (5 additions).

This is a narrow follow-up to the hardened resolver. Preserve and inspect its exact test cases before integration; do not overwrite the hardened resolver with the earlier version.

### KVM workflow
`fix/android-kvm-permissions` adds 2 commits relative to recovery. It changes:
- `.github/workflows/android-browser-build.yml` (11 additions, 16 deletions).
- `ANDROID_IMPLEMENTATION_CHECKPOINT.md` (26 additions).

PR #2 replaces the optional KVM/TCG detection fallback with a udev rule that attempts to expose `/dev/kvm`, then fails if the device is unavailable and forces emulator acceleration. This is an environment-specific CI experiment, not automatically a correctness improvement. Retain the experiment and compare runner constraints before selecting a workflow. Avoid assuming a GitHub-hosted runner permits arbitrary udev/device-node changes.

### Manual APK-build approval gate
`safety/manual-approval-for-apk-ci` adds 2 commits relative to recovery. It changes:
- `.github/workflows/android-browser-build.yml` (8 additions).
- `ANDROID_IMPLEMENTATION_CHECKPOINT.md` (26 additions).

PR #3 introduces a required explicit `workflow_dispatch` approval input and an `if` condition that skips the build job for other events. However, the earlier PR #1 workflow includes a `push` trigger for the browser branch. The approval gate must be verified in the final integrated workflow, not inferred from the presence of an input alone. PR #7 also contains a manual gate in its workflow diff. The consolidated workflow must not run an APK build automatically on push or pull request.

### Combined API 35 + manual gate
`validation/api35-fix-manual-build-gate` adds 5 commits relative to recovery and changes:
- `.github/workflows/android-browser-build.yml` (8 additions).
- `BrowserEngineSmokeTest.java` (42 additions, 25 deletions).
- `ANDROID_IMPLEMENTATION_CHECKPOINT.md` (26 additions).
- `FIRST_TWO_GOALS_ACTION_PLAN.md` (64 additions).

This is useful evidence of the intended combined fix, but it is not a replacement for the cumulative hardening/recovery code. Assess and transplant only reviewed changes after checking parent history and exact workflow semantics.

## 3. Pull request-specific findings

All PRs #1–#10 were returned open and draft, with `merged=false`.

- **PR #1** (`implementation/android-browser-foundation` → `main`): 28 files, +1,418 lines. Introduces the Android app, Gradle wrapper/build, browser UI, initial tests and CI. Its original Android debug workflow has a `push` trigger for the implementation branch, so the initial form can automatically build on push. Do not adopt this trigger as-is.
- **PR #2** (`fix/android-kvm-permissions` → implementation branch): 1 workflow file, +11/-16. Forces KVM through a udev/device-node change; experimental and runner-dependent.
- **PR #3** (`safety/manual-approval-for-apk-ci` → implementation branch): 1 workflow file, +8. Adds explicit dispatch approval condition. Verify it is carried into the selected final workflow.
- **PR #4** (`docs/consolidated-syntax-operating-contract` → implementation branch): 4 files, +260/-186. Consolidates the operating contract and replaces duplicate development-button text with an index. The canonical operating contract is valuable, but its content must be reconciled with current Goal -1 button rules.
- **PR #5** (`fix/api35-webview-main-thread-smoke-test` → implementation branch): 2 files, +106/-25. Moves instrumentation WebView checks to the main thread; follow-up evidence still needed.
- **PR #6** (`recovery/browser-p1-test-and-build-gates` → hardening branch): 6 files, +481/-54. Adds a signed development release workflow with explicit approval, revises the working-release workflow, updates instrumentation and adds signing/Actions documentation. This is the latest cumulative browser candidate among the primary branches, not yet canonical.
- **PR #7** (`validation/api35-fix-manual-build-gate` → implementation branch): 3 files, +114/-25. Combines explicit build approval and API 35 instrumentation corrections in an older-base branch.
- **PR #8** (`recovery/development-identities-verified` → main): 1 documentation file, +19. Records successful read-only development identity validation; it does not authorize signing/building.
- **PR #9** (`goals/syntax-core-foundation` → main): 2 documentation files, +40. Records Goal 0 product acceptance. Goal -1 is now the higher-priority prerequisite, not a cancellation of Goal 0.
- **PR #10** (`goal-minus-1/project-consolidation` → main): current Goal -1 work order, roadmap update and this initial repository inventory. It remains draft and unmerged.

## 4. Workflow run evidence reviewed

### Latest observed Android debug run
Run **51682603387**:
- Workflow: SYNTAX Android browser debug build.
- Branch: `implementation/android-browser-foundation`.
- Exact commit: `2c7229ac8b6d1802db7e06fb096e19924181385d`.
- Job: `android-debug`, job ID `159761455055`.
- Overall conclusion: **failure**.
- Completed step results:
  1. Set up job — success.
  2. Checkout — success.
  3. Set up JDK 17 — success.
  4. Gradle Wrapper setup — success.
  5. Android SDK install — success.
  6. Wrapper JAR checksum — success.
  7. Unit tests and debug APK assembly — success.
  8. APK package metadata and debug signature verification — success.
  9. Emulator acceleration selection — success.
  10. API 35 emulator browser-engine smoke tests — **failure**.
  11. Emulator probe log capture — success.
  12. Artifact upload — success.

The failing step is identified, but the failure's root cause has not yet been recovered from job logs. Do not guess the cause. This is strong evidence that JVM tests and APK assembly passed on this exact commit, but the API 35 emulator instrumentation gate did not pass.

### Earlier successful Android debug run
Run **51665026405** completed successfully on an earlier implementation branch commit (the run's exact commit and job evidence must be retained with the run record). It does not validate the newer branch head or the latest API 35 instrumentation changes. The latest failed run takes precedence for the current head's acceptance state.

### Contract validation run
Run **51658834316**, job `schema-and-fixtures`, job ID `159682779451`, completed successfully. All 12 named setup/validation/generation/probe steps completed successfully. This supports the reported schema/fixture/JCS/ZIP-reference-harness results only; it does not prove a production plugin host, package extractor, publisher trust implementation or Android runtime.

### Development identity verification
Run **51682328730**, job `Verify development secret presence and formats`, job ID `159760552258`, completed successfully. Its one substantive validation step passed. It was read-only; it did not build or sign an APK. Secret values were not accessed or recorded in this audit.

## 5. Preliminary implementation disposition

| Area | Current classification | Next action |
|---|---|---|
| Initial Android app and WebView | Implemented, not yet accepted as integrated baseline | Review latest source and compile/test evidence |
| Hardened address resolver | Implemented; focused local JVM evidence previously recorded | Inspect follow-up host/port changes and retain tests |
| Navigation policy | Implemented on hardening/recovery line | Verify production wiring and all scheme/redirect cases |
| Browser UI/session state | Implemented prototype | Review lifecycle/session restore tests and settings persistence gap |
| Browser unit tests | Present on hardening/recovery branches | Run only non-APK source/unit checks where possible; build gate remains approval-controlled |
| API 35 instrumentation | Present but latest observed run fails at emulator step | Recover logs and reconcile main-thread fix |
| Android build workflows | Multiple overlapping variants | Consolidate one manually gated workflow; no automatic APK build triggers |
| Signing workflow | Explicitly gated workflow exists | Preserve; no signing/build dispatch without exact approval |
| Development identities | Read-only verification run passed | Retain evidence; never expose values |

## 6. Next browser-audit actions

1. Recover the failing step's logs for run `51682603387` if GitHub exposes them through the available read-only API; otherwise record log-access limitation and do not infer root cause.
2. Inspect and compare full current browser source/test/build configuration from `recovery/browser-p1-test-and-build-gates`, `fix/address-bar-host-port`, and `validation/api35-fix-manual-build-gate`.
3. Compare every browser test against actual production code, including UI-thread assumptions, session restoration, address parsing, redirect policy, back/forward and settings persistence.
4. Reconcile the manual approval changes from PRs #3/#7 with the final candidate workflow; remove push-triggered APK build behaviour only in a controlled, tested integration change.
5. Select a candidate browser baseline only after exact commit and test coverage mapping; do not merge PRs as part of this step.

## 7. Safety and completeness

This reconciliation was read-only. No workflow was dispatched, no APK was built, no signing occurred, no branch or PR was changed, and no source was deleted. The browser baseline remains undecided. This document does not close G-1.1 or Goal -1.


## 8. Artifact and test-log inspection — failure root cause recovered

The previously unknown failure in run **51682603387** has now been diagnosed from the actual workflow job log and the uploaded test-report artifact (artifact ID `17808665757`, SHA-256 `fe8472422af38a21fd368e00f3d2180f92b3ed4458842ba77b14e52f0f89e38c`).

Exact evidence:
- Unit test report: `BrowserAddressResolverTest` had **12 tests, 0 failures** on the older implementation-branch commit.
- Instrumentation report: `BrowserEngineSmokeTest` had **1 test, 1 failure** on API 35 emulator `syntax-api35`.
- Failure: `WebView.getSettings()` was called from the Android instrumentation runner thread rather than the WebView's main/UI thread.
- Stack points to `BrowserEngineSmokeTest.java:58`; Android reports that all WebView methods must be called on the same thread.
- The Gradle task `:app:connectedDebugAndroidTest` failed because of this test failure. The earlier Gradle unit-test and debug APK assembly steps succeeded.
- The artifact's `syntax-engine-probe-logcat.txt` is empty; it adds no further diagnosis.

**Correction already present in later source:** PR #5 and the separate API 35 fix branch move WebView/view/WindowInsets checks into `Instrumentation.runOnMainSync`. The cumulative `recovery/browser-p1-test-and-build-gates` source also contains the main-thread handling. This is a source correction only: no workflow run has yet proven the corrected recovery branch's exact head.

**Important distinction:** the failed run was on `implementation/android-browser-foundation` at `2c7229ac8b6d1802db7e06fb096e19924181385d`, not on the later recovery branch head `84f4c7a4648696d03ff0ffdfdb138120ec57df48`. Do not report the older failure as a test failure on the recovery head.

The earlier successful run **51665026405** predates the emulator instrumentation step; its job ran unit tests and debug APK assembly but did not execute `connectedDebugAndroidTest`. It is not emulator evidence.

No new workflow was dispatched and no APK was built during this diagnosis.


## 6. Selective integration status in Goal -1 — 25 December 2026

The following source choices have now been applied to `goal-minus-1/project-consolidation` as a new integration candidate. This is not a merge to `main`.

| Contribution | Selected source | Integration result |
|---|---|---|
| Android Gradle project, app resources, Activity, WebView engine, resolver, navigation policy, JUnit/instrumentation tests | `recovery/browser-p1-test-and-build-gates` head `84f4c7a4648696d03ff0ffdfdb138120ec57df48` | Copied into Goal -1 branch; exact source blobs verified against recovery tree. |
| API 35 WebView main-thread fix and session-restore assertions | Recovery-head `BrowserEngineSmokeTest.java` blob `8f1b3c2efafaaf611ccde059524bdc529f7bcf94` | Retained. It already uses `runOnMainSync`; do not replace with the older test from the API35-only branch. |
| Bare host:port address handling | `fix/address-bar-host-port` | Narrow helper and four tests selectively transplanted into the hardened resolver. Hardened HTTP upgrade, IDN, credentials and malformed-port behaviour retained. |
| Explicit APK build approval gate | `validation/api35-fix-manual-build-gate` workflow blob `dfce689a78e9dba0b41232df900500b9bf1c47ec` | Copied into Goal -1 branch. Required exact `workflow_dispatch` approval input and job-level condition skip push events. No APK workflow dispatched. |
| KVM/udev experiment | `fix/android-kvm-permissions` | Not selected. Retain as historical CI experiment; no evidence justifies replacing the hosted-runner acceleration fallback. |
| Session-restore test-access branch | `fix/browser-session-restore-test-access` | No unique diff against recovery in the recorded comparison; keep original branch/history only. |

### Current Goal -1 browser source state

- The Goal -1 branch now contains the complete 19-file Android Gradle/app source set plus the manually gated browser workflow.
- The resolver now recognises `example.com:8080/path`, `localhost:3000` and `127.0.0.1:8080` as HTTPS destinations, with tests for invalid/out-of-range bare ports.
- The Goal -1 branch contains a separate `.github/workflows/android-unit-tests.yml` workflow that runs only `testDebugUnitTest` and uploads JUnit XML. It deliberately does not call `assembleDebug`, `assembleRelease`, emulator install or signing.
- Initial unit-test run [51696048479](https://github.com/PeareMichael/Syntax/actions/runs/51696048479) failed before Gradle started because the imported `gradlew` mode was not executable; the mode was corrected to `100755`.
- The next run exposed two incorrect trailing-slash expectations in the new host:port tests; those expectations were corrected to match the resolver's URI normalization.
- JVM unit-test-only run [51696414123](https://github.com/PeareMichael/Syntax/actions/runs/51696414123), job `159807045287`, then passed 34/34 tests on exact commit `8110f55ca69a75270aed0fdc530072ac7c2e2e85`.
- Contract-validation run [51696048384](https://github.com/PeareMichael/Syntax/actions/runs/51696048384) was also queued on the same commit; its result must be read back.
- No APK build, signing operation, release, publication, deployment or emulator install was performed during this integration.

The Goal -1 branch is now the first combined browser + plugin-contract consolidation candidate. It is not yet accepted as the canonical baseline: the unit test result, full file disposition, package-contract profile issues and later exact emulator evidence still need reconciliation. The original source branches and PRs remain untouched.


## 5. Goal -1 follow-up pairwise provenance checkpoint — 2026-12-25 01:03 UTC

The browser-family comparisons were re-run directly against current branch refs. These are pairwise results, not another comparison against `main`:

| Base | Compared branch | Status | Ahead | Behind | Changed paths |
|---|---|---:|---:|---:|---:|
| `recovery/browser-p1-test-and-build-gates` | `implementation/android-browser-foundation` | diverged | 1 | 53 | 1 |
| `recovery/browser-p1-test-and-build-gates` | `improvements/browser-p1-hardening` | behind | 0 | 23 | 0 |
| `recovery/browser-p1-test-and-build-gates` | `fix/address-bar-host-port` | diverged | 3 | 53 | 3 |
| `recovery/browser-p1-test-and-build-gates` | `fix/android-kvm-permissions` | diverged | 2 | 53 | 2 |
| `recovery/browser-p1-test-and-build-gates` | `fix/api35-webview-main-thread-smoke-test` | diverged | 4 | 53 | 3 |
| `recovery/browser-p1-test-and-build-gates` | `fix/browser-session-restore-test-access` | behind | 0 | 19 | 0 |
| `recovery/browser-p1-test-and-build-gates` | `safety/manual-approval-for-apk-ci` | diverged | 2 | 53 | 2 |
| `recovery/browser-p1-test-and-build-gates` | `validation/api35-fix-manual-build-gate` | diverged | 5 | 53 | 4 |

The results strengthen the prior interpretation:
- `improvements/browser-p1-hardening` is an ancestor of the recovery branch at the current refs (the recovery branch is 23 commits ahead); it contributes no unique tree delta relative to the recovery head.
- `fix/browser-session-restore-test-access` is also behind the recovery head and contributes no unique tree delta in this comparison.
- The other follow-up branches retain distinct deltas and must not be discarded merely because the recovery branch is the leading cumulative browser candidate.
- `implementation/android-browser-foundation` differs from recovery only by its implementation-checkpoint document in this direction; its original app implementation is already represented in the later browser lineage.

### Exact follow-up file comparison

The address/port branch adds a small bare-host-with-port path. Its branch source blob is `a1fff5a5eabda7c68d7c46fa94f7c0bf3f921a68`; its branch test blob is `2ad2816b9bd13d98c6072f235d148d8ecc4da15b`. The Goal -1 integrated equivalents are not byte-identical (source blob `9876a39f199d87ffec4078fa098ce8bb424a5959`, test blob `8bc5af3cdd827909bf6639d04d0b59ffdb915322)); the integrated source is the larger hardened resolver, and its tests explicitly cover bare host:port, localhost, IPv4, malformed/empty/out-of-range ports and internationalized domains. The Goal -1 exact-head JVM workflow subsequently passed all 26 resolver and 8 navigation-policy tests. This supports a disposition of **functionality selectively integrated into a more complete implementation**, not a byte-for-byte cherry-pick.

The API 35 branch source blob `9dd1729b6c9d63d5c17ad56191c44de5911926e3` differs from the integrated instrumentation blob `8f1b3c2efafaaf611ccde059524bdc529f7bcf94`. The API 35 main-thread correction is present in the integrated test source; however, no exact-head instrumentation/emulator result is claimed. The JVM-only workflow does not execute this instrumentation class.

### Current Goal -1 workflow policy check

The current consolidated `.github/workflows/android-browser-build.yml` blob is `dfce689a78e9dba0b41232df900500b9bf1c47ec`. It retains a push trigger for the original implementation branch, but the APK-producing job has a job-level condition requiring `workflow_dispatch` and the exact explicit approval choice. Thus the push event cannot execute the APK build job. The separate `android-unit-tests.yml` is the JVM-only no-APK workflow. The current workflows directory contains four workflows: Android browser build, Android JVM unit tests, draft contract validation, and read-only development-secret verification.

The older KVM branch workflow change remains an experiment: the selected consolidated workflow uses runtime detection and a TCG fallback when `/dev/kvm` is unavailable rather than requiring a udev/device-node mutation. The manual approval gate is retained in the consolidated build workflow.

**Coverage limitation:** These pairwise comparisons cover the listed browser-family refs and the selected file deltas. They do not complete every commit's patch-level review or all cross-family provenance. Preserve the original branches and PRs until the full Goal -1 disposition register is complete.


## 7. Pairwise branch-family provenance and final source selection — 25 December 2026

| Comparison | Ahead / behind | Unique changed files | Decision |
|---|---:|---:|---|
| `implementation/android-browser-foundation` → `recovery/browser-p1-test-and-build-gates` | 53 / 1 | 12 | Use recovery as cumulative browser source. |
| `improvements/browser-p1-hardening` → recovery | 23 / 0 | 6 | Recovery is a strict descendant. |
| implementation → `fix/address-bar-host-port` | 3 / 1 | 3 | Port only host:port handling and focused tests. |
| implementation → `fix/api35-webview-main-thread-smoke-test` | 3 / 0 | 2 | Recovery instrumentation includes the main-thread fix plus session/UI coverage. |
| recovery → `fix/browser-session-restore-test-access` | 0 / 19 | 0 | Session-restore branch is an ancestor. |
| implementation → `fix/android-kvm-permissions` | 1 / 0 | 1 | Do not adopt its hard KVM requirement; selected workflow uses KVM detection and software fallback. |
| `safety/manual-approval-for-apk-ci` → `validation/api35-fix-manual-build-gate` | 4 / 1 | 3 | Select explicit approval gate and retain cumulative recovery instrumentation. |
| `fix/zip-probe-maven-invocation` → `contract/diagnostics-report-v1` | 2 / 2 | 2 | Preserve unique Maven invocation record in the first-two-goals action plan. |
| `architecture/readiness-decisions` → `improvements/readiness-and-contract-reconciliation` | 10 / 5 | 5 | Both readiness gate and development-button/quality rules are retained. |
| `architecture/update-signing-trust` → `docs/development-signing-scope-clarification` | 2 / 1 | 2 | Preserve later signing-scope clarifications. |

The original unguarded push-triggered debug workflow was not selected. The Goal -1 branch carries the manual approval gate from the API 35 validation branch; the two release-oriented workflows on the recovery branch remain reference-only. The KVM hard-requirement workflow is not selected. The older address resolver was not copied wholesale.

Exact Goal -1 JVM run [51701715881](https://github.com/PeareMichael/Syntax/actions/runs/51701715881), checkpoint `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`, passed 34/34 tests; JUnit artifact `17814848309` was inspected. Historical APK run [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387) assembled and verified a debug APK but failed API 35 instrumentation. The corrected instrumentation source has not been run on an emulator/device at the integrated head.


## 8. Final browser-family source read-back — 25 December 2026

Fresh comparisons used `recovery/browser-p1-test-and-build-gates` as the base:

| Compared branch | Ahead / behind | Changed paths | Disposition |
|---|---:|---|---|
| `fix/address-bar-host-port` | 3 / 53 | Resolver, resolver tests, browser foundation doc | Three commits inspected; retain host:port fix and focused tests. |
| `fix/android-kvm-permissions` | 2 / 53 | Android build workflow, implementation checkpoint | Two commits inspected; reject hard KVM/udev requirement, retain KVM detection plus TCG fallback. |
| `fix/api35-webview-main-thread-smoke-test` | 4 / 53 | Instrumentation test, implementation checkpoint, action plan | Four commits inspected; retain main-thread test correction and evidence. |
| `fix/browser-session-restore-test-access` | 0 / 19 | None | Ancestor of recovery branch; preserve history. |
| `improvements/browser-p1-hardening` | 0 / 23 | None | Ancestor of recovery branch; preserve history. |
| `implementation/android-browser-foundation` | 1 / 53 | Implementation checkpoint | Preserve the one documentation checkpoint. |
| `validation/api35-fix-manual-build-gate` | 5 / 53 | Build workflow, instrumentation test, implementation checkpoint, action plan | Five commits inspected; retain explicit manual approval gate and corrected instrumentation source. |

Branch-exclusive patch SHAs inspected: address/port `cf1b9580835b147ec89a3a5066bc3fde77db0f96`, `325d786c616792c15f08c3b32093977cdcad98e0`, `8b70329efaf5ecec69c9746e7e2d6411b4829362`; KVM `8805b355ad28c3bda12e57080834af7cc31942b7`, `2c7229ac8b6d1802db7e06fb096e19924181385d`; API 35 `619a9648a31c046cdd4ff601694ad55d31a33a97`, `f45857cf5ef70c5171019b499b3ae77b9771c526`, `342cd0b9426db5aa6a12b743464faa83d44d3f18`; manual gate `5742bec5f405dc2e864fe79973193727443631ac`. The API 35 branch also shares the implementation-checkpoint commit above.

### Current consolidated tree read-back

- `BrowserAddressResolver.java` blob `74b0fea45c582fc20ddde0b6df764278c6fe3905`: bare host:port handling, HTTPS normalisation, IDN conversion, credential and invalid-port rejection.
- `BrowserAddressResolverTest.java` blob `74c68dc4c1886a02745f0d19c928819cc575796e`: 26 tests.
- `BrowserNavigationPolicy.java` blob `ea4478dad373bae4c53199d8ba15e1d9af0d953e`; test blob `f6fe5b04b9cfd23b4b0cdd07bdf39ec0ebd900db`: HTTPS-only policy and 8 tests.
- `BrowserEngineSmokeTest.java` blob `8f1b3c2efafaaf611ccde059524bdc529f7bcf94`: WebView, WebSettings, CookieManager and view/inset operations are marshalled to the UI thread; 48dp navigation touch targets are asserted.
- `.github/workflows/android-browser-build.yml` blob `dfce689a78e9dba0b41232df900500b9bf1c47ec`: APK job requires workflow_dispatch and the exact explicit approval choice; push events do not run the APK-producing job. KVM detection retains a TCG fallback.
- `MainActivity.java` blob `62fc4d237e0db35d7791fd8f60e19320ddae3651`: central navigation policy is used by the WebView.

The compare from Goal -1 to the recovery branch reports 93 commits ahead, 169 behind and 33 changed paths. This is a divergent history, not a claim that the entire recovery commit graph was imported. The current tree contains the selected browser source/test/workflow assets listed above.

JVM retry run [51703882028](https://github.com/PeareMichael/Syntax/actions/runs/51703882028), on code head `542ca15c40cde1d85e84ba5d616200a7a4049ea4`, produced JUnit artifact [17815359580](https://github.com/PeareMichael/Syntax/actions/runs/51703882028/artifacts/17815359580): 26 resolver + 8 navigation-policy tests = **34/34**, zero failures/errors/skips. The first attempt failed before test execution due Maven Central HTTP 429 rate limiting; the retry passed.

**Still open:** full historical patch-by-patch review across the browser lineage and final Goal -1 owner acceptance. API 35 emulator/physical-device acceptance is a separate unverified gate. No APK build, signing, installation, emulator launch, merge, release, deployment, branch deletion or history rewrite was performed by this audit.


## 9. Architecture, readiness, signing and Goal 0 branch-family provenance — 25 December 2026

Fresh comparisons against `goal-minus-1/project-consolidation` and individual patch reads establish the following:

| Source branch | Ahead / behind vs Goal -1 | Changed paths | Reviewed contribution and disposition |
|---|---:|---|---|
| `architecture/engine-evaluation` | 6 / 174 | Engine evaluation doc, read-only dependency probe, manual probe workflow, action plan | Six distinct commits reviewed. Preserve the comparative research, size/CVE evidence and read-only probe. The consolidated workflow is manual-dispatch-only; the source branch's push trigger was removed. No engine dependency is added to the Android app. |
| `architecture/readiness-decisions` | 5 / 174 | Action plan, engine/runtime decision | Five commits reviewed. The history contains an early GeckoView/API-26 selection proposal followed by corrections to the accepted user decision. The current consolidated record correctly uses WebView for Goal 0 initially and leaves the later full-browser engine/minimum API open. |
| `architecture/update-signing-trust` | 3 / 170 | Browser update trust proposal, development signing key guide | Three commits reviewed. Preserve the update-verification proposal as unaccepted technical design; retain the development signing guide only as a pointer to the current canonical secret record. |
| `docs/development-signing-scope-clarification` | 4 / 170 | Browser update trust proposal, development signing key guide | Four branch commits reviewed; two are shared with the update-signing branch. Preserve the explicit separation of development identities from production/personal-use release identity and the independent approval gates. |
| `improvements/readiness-and-contract-reconciliation` | 6 / 170 | Development controls, rules, action plan, readiness gate, contract index | Six commits reviewed. Preserve the readiness gate and development quality controls; the old buttons document is now a compatibility pointer to the canonical operating contract. |
| `goals/syntax-core-foundation` | 2 / 156 | Action plan, master roadmap | Two commits reviewed. The accepted Goal 0 scope is retained in the current action plan and roadmap; Goal -1 remains the active prerequisite and Goal 0 is not being started here. |

### Read-back and decision consistency

- `docs/USER_DECISIONS/MASTER_DECISIONS_2026-12-24.md` records the accepted direction: WebView behind a replaceable boundary for the smallest Goal 0 app; evaluate the final full-browser engine later; do not implement dual engines prematurely.
- The current engine evaluation doc, engine/runtime decision, Goal 0 action plan and Master Roadmap preserve that distinction. Two stale sentences that said no WebView/GeckoView choice had been made at all have been corrected: the initial Goal 0 engine is WebView, while the later full-browser engine and final Android minimum remain open.
- `tools/engine-dependency-probe.py` is a read-only metadata/size probe. It performs HTTP HEAD/GET requests and parses POM metadata; it does not write app dependencies or build an APK. The consolidated `.github/workflows/engine-dependency-probe.yml` has `workflow_dispatch` only and `contents: read`; no probe run was initiated during this audit.
- `docs/DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md` is the canonical current status record: development Android and Ed25519 identities were already created and read-only validated. The owner must not be asked to recreate/re-enter them. Production/personal-use release identity, custody and signing remain separate and approval-gated.
- `docs/architecture/BROWSER_UPDATE_SIGNING_AND_TRUST_DECISION.md` remains a proposal, not an accepted implementation contract. It does not create a production key or authorise signing, release or deployment.

These branch-family patch reviews are complete for the listed source branches. They do not complete the separate `docs/consolidated-syntax-operating-contract` family (49 commits ahead and 28 changed paths versus Goal -1), nor do they prove every historical commit in all branch families has been reviewed. Those remain open Goal -1 provenance tasks.


## 10. Canonical Work Menu and operating-contract branch provenance — 25 December 2026

The `docs/consolidated-syntax-operating-contract` branch was compared with the browser recovery branch (9 commits ahead, 53 behind, five changed paths) and the Goal -1 consolidation branch (49 commits ahead, 170 behind, 28 changed paths). The source branch's paginated commit set contains eight Work Menu/operating-contract commits not present on the recovery branch, plus the shared browser checkpoint `2c7229ac8b6d1802db7e06fb096e19924181385d`.

The eight control-specific commits were fetched and patch-inspected:
- `47cf97e5ae854c2c0165e8d1e49790553172851c` — create the canonical operating contract.
- `556d53e17bd5a74eeb742d5eff096fbb96ff47bb` — point the development rulebook to the canonical contract.
- `f784c4889fa306523044c4b915ac61dec3d07abb` — reduce the legacy development-buttons guide to a compatibility index.
- `fd44152628f3af5102b5d12bed815916c939de63` — link the canonical contract from README.
- `80ba23f5b209dc58d28c49c464128b1321f267e4` — remove duplicated legacy AUTO SUGGEST rules.
- `0c939d6f470b1a8cc5f3f59cdb9cb4d2f56b4d85` — clarify that CONTINUE must pursue a coherent chain of real project work, not stop after documentation or one administrative action.
- `edd41403e5fbda2e9de0a5312673b7ff03aa67b1` — add the ninth permanent FIX INTERRUPTED ACTIONS control.
- `f589ec68fd27dade0bdee7924b81bcdfdb86b593` — align AUTO SUGGEST wording with the nine-control menu.

### Selected current operating source

The Goal -1 branch's `docs/SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md` is the integrated canonical source (blob `0c00ae5dc68e55a625efe51429bac87e0234a7bd` at the audited snapshot), not the older source-branch copy. It preserves the nine controls in this exact order:

1. CONTINUE SYNTAX
2. RECOMMENDED NEXT STEP
3. UPDATE
4. REVIEW & IMPROVE
5. IMPLEMENT RECOMMENDATIONS
6. OPTIMISE & CLEAN
7. RECOVER LAST CHAT
8. PROGRESS
9. FIX INTERRUPTED ACTIONS

AUTO SUGGEST remains a separate recommendation-only helper, not a tenth permanent button. The current Goal -1 version also includes the 25 December priority overlay: Goal -1 is active, Goal 0 follows Goal -1, the initial Goal 0 engine is WebView behind a replaceable boundary, and no APK build may start without exact explicit approval. Each signing operation remains separately approval-gated.

The current README links to the canonical operating contract; `DEVELOPMENT_RULES.md` and the legacy buttons document point back to it rather than maintaining duplicate button semantics. No Work Menu UI, labels or behaviour were changed by this audit.

**Remaining:** the 49-commit / 28-path comparison against Goal -1 is not yet a complete patch-by-patch review of every shared browser/build/operating-contract change. Preserve the source branch and complete that broader path/commit disposition before Goal -1 acceptance.


## 11. Full 28-path operating-contract branch file comparison — 25 December 2026

The 28 changed paths from docs/consolidated-syntax-operating-contract were reviewed against the Goal -1 tree:

- Identical build inputs: app/build.gradle, root build.gradle, app/src/main/AndroidManifest.xml, colors.xml, strings.xml, styles.xml, gradle.properties, Gradle wrapper properties, gradlew, gradlew.bat, and the Gradle Wrapper JAR (same blob SHA b1b8ef56b44f16b14dc800fa8103a6d89abb526f).
- More complete in Goal -1: .gitignore now excludes APK/AAB outputs, local environment files and signing/private-key material; ids.xml contains IDs for the address bar and all navigation controls; MainActivity.java includes safe navigation, renderer recovery, UI insets and control IDs; BrowserAddressResolver.java and its tests include IDN, host/port, invalid-port, credential and raw-path cases; the instrumentation test includes main-thread access, API 35 insets and navigation touch-target assertions.
- Superseded by canonical current records: README links to the current work order and roadmap; ANDROID_IMPLEMENTATION_CHECKPOINT.md is now a historical evidence ledger with later exact-head evidence; DEVELOPMENT_BUTTONS_AND_CODE_QUALITY.md is an index to the canonical operating contract; DEVELOPMENT_RULES.md, FIRST_TWO_GOALS_ACTION_PLAN.md and IMPLEMENTATION_READINESS_GATE.md carry the reconciled Goal -1 / Goal -0.5 / Goal 0 sequence; SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md includes the nine-control menu and 25 December priority overlay.
- Contract index correction: the Goal -1 docs/contracts/README.md describes the consolidated 0.2.0 candidate but omitted the main-branch 0.1.0 baseline distinction. The version reconciliation note is added below; 0.2.0 remains unaccepted.
- Cross-platform line endings: the source branch had a small .gitattributes file that was absent from Goal -1. The wrapper files themselves are identical and the Gradle Wrapper JAR is byte-identical, but the line-ending policy is useful for reproducible Windows/Linux checkout. It is now adopted with * text=auto, gradlew LF, gradlew.bat CRLF and *.jar binary.

No source-branch build configuration or stale UI code was copied over the more complete Goal -1 implementation. The source branch and its original history remain preserved.


## 12. Manual APK approval and development-identity recovery provenance — 25 December 2026

### Manual APK approval branch

The `safety/manual-approval-for-apk-ci` branch was compared directly with the browser recovery branch (2 commits ahead, 53 behind; workflow and implementation-checkpoint paths changed). Its unique manual-gate commit `a3d59987f0e206dea45a0758d7d21f79c76f114d` was fetched and inspected. It adds a workflow_dispatch approval choice and a job-level condition so a push cannot start the APK-producing job.

The later `validation/api35-fix-manual-build-gate` branch adds the corrected API 35 test-thread fix and uses a more specific approval phrase. The Goal -1 workflow is the selected stronger version: blob `dfce689a78e9dba0b41232df900500b9bf1c47ec`; the APK job requires workflow_dispatch plus the exact approval input. Push events do not execute it. No APK workflow was dispatched.

### Development-identity verification branch

The `recovery/development-identities-verified` branch has one commit ahead of Goal -1, `fa5b73e592abd5dec32a6adc452207a2a1b94a5c`, changing only MASTER_ROADMAP.md. Its read-only verification record is already represented in the current Goal -1 Master Roadmap and canonical development-secrets record, including run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730), exact run commit `a2048666622faca350bfbce7822745f835f12553`, all five secret-presence/format checks and the matching Ed25519 public-key verification. The branch-only commit is preserved; its information is semantically integrated, so no duplicate commit or second copy of its section was added.

The development identities were verified read-only. This is not an APK build or signing approval. Do not ask the owner to recreate or re-enter those development secrets. Production/personal-use release identity and custody remain separate.

No secret values were read, copied or written during this audit. No APK build, signing, installation, merge, release, publication, deployment, branch deletion or history rewrite was performed.


## 13. Completion of the 49-commit / 28-path operating-contract branch audit — 25 December 2026

The full unique commit set from docs/consolidated-syntax-operating-contract relative to Goal -1 was paginated and reconciled: **49 unique commits**, each individually fetched and patch-inspected. The 28 changed paths were compared file-by-file with the Goal -1 tree. This closes the patch-level audit for this branch family.

The 49 commits fall into these dispositions:

- **Canonical Work Menu and autonomy:** eight control-specific commits consolidated into one authoritative nine-control contract. Duplicate legacy button definitions were reduced to pointers. AUTO SUGGEST remains separate and recommendation-only. The CONTINUE execution-depth requirement is retained.
- **Initial browser foundation and build inputs:** initial Android app, Gradle 9.6 wrapper, Android manifest, app Gradle configuration and resource files preserved. The current Goal -1 build inputs are identical where appropriate; the Gradle Wrapper JAR is byte-identical.
- **Browser code and tests:** older 33-line resolver and 12-case test were superseded by the current 137-line hardened resolver and 26 regression cases. MainActivity was expanded with renderer recovery, safe navigation, API-level insets and control IDs. The current API 35 instrumentation source is newer and uses main-thread WebView access.
- **Android CI history:** the historical automatic push/PR APK build was superseded by a manual workflow_dispatch approval gate. KVM udev mutation/hard requirement was rejected in favour of runtime KVM detection and TCG fallback. SDK path, AVD storage, boot waits and log capture were improved in historical steps; the current selected workflow retains bounded diagnostics and the manual approval gate. No APK-producing workflow was dispatched.
- **Historical documentation:** earlier build, emulator and test failures remain preserved in the implementation checkpoint, labelled as dated evidence rather than current status.
- **Repository hygiene:** the source branch's .gitattributes policy was adopted; the Goal -1 .gitignore is more protective than the source version and remains selected.

The 28-path file review confirmed that no older source-branch file should overwrite the more complete Goal -1 code. The current contract README now explicitly distinguishes the main 0.1.0-draft baseline from the unaccepted 0.2.0 candidate on the isolated Goal -1 branch.

**Disposition:** all 49 commits and 28 changed paths are reviewed and accounted for. Keep the original source branch intact. This closes this branch-family audit only; it does not close Goal -1 overall.


## 14. Full browser/recovery branch patch audit — 25 December 2026

The recovery branch comparison against Goal -1 reports 93 commits ahead, 180 behind and 33 changed paths. The 93-commit unique set was reconciled against the operating-contract branch: 40 commits overlap with that branch and were already individually patch-inspected in §13; the remaining 53 commits were then individually fetched and patch-inspected. **All 93 unique commits are now reviewed.**

The 33-path file comparison was reconciled against the current Goal -1 tree. Thirty-one assets are present in the Goal -1 tree with current, more complete or explicitly reconciled content. The two absent workflow files are intentionally excluded and remain preserved on the original recovery branch:

- .github/workflows/android-release-only.yml: signed development release workflow using the persistent development keystore. It has workflow_dispatch and an exact approval input, but it is intentionally not copied into the active Goal -1 branch. The canonical signing record explicitly keeps release-oriented workflows on the recovery branch as reference material. Future use still requires the exact build/signing plan and separate explicit approval.
- .github/workflows/android-working-release.yml: temporary-key working-release workflow with historical push-triggered behaviour. It is not selected for the consolidated branch and must not be restored or run.

The active Goal -1 branch retains only the manual approval-gated debug/API 35 workflow plus the JVM-only test workflow. The debug workflow requires the explicit approval input; push events do not start an APK build. The signed development workflow is not present in the active branch, and no APK build or signing operation was initiated.

The 53 newly inspected commits include historical Android SDK/AVD setup, emulator storage/boot diagnostics, KVM/TCG experiments, renderer and navigation hardening, address resolver/test updates, signing setup and workflow experiments. Current source files and dated implementation evidence are retained in Goal -1. Earlier push-triggered and temporary-key workflows are superseded by the current manual gate or intentionally preserved only on their original branch.

The development Android and Ed25519 identities remain verified by read-only run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730); no secret values were read or changed. Do not ask the owner to recreate or re-enter them.

**Disposition:** the complete 93-commit browser/recovery branch patch audit is closed. The two excluded workflows remain preserved on their original branch, with the signed workflow explicitly approval-gated and the temporary-key workflow unselected. This does not itself authorise a build or signing operation.

# SYNTAX Goal -1 — Repository Inventory (Initial Verified Snapshot)

**Snapshot date:** 2026-12-25  
**Repository:** `PeareMichael/Syntax`  
**Default branch:** `main`  
**Default-branch baseline:** `56492efe1e150f915cd202d71f76d6836ec3c99b`  
**Inventory branch:** `goal-minus-1/project-consolidation`  
**Inventory status:** Initial verified snapshot; not yet a complete historical audit.

## 1. Repository state

Read-only GitHub API inspection returned:
- 22 branches (one default branch plus 21 working branches).
- 10 pull requests, all open and draft at the time of this snapshot; none reported merged.
- Default branch `main` tree: 47 entries, not truncated.
- The `main` tree contains project contracts, schemas, fixtures and documentation, but no Android `app/` source tree, Gradle project, or Android browser build workflow.
- The Android browser application, tests, Gradle build files and Android workflows therefore remain on unmerged working branches. The current main branch is not a complete implementation baseline.
- Repository is public; default branch is `main`; repository connection reported push/admin capability. All work in this snapshot was read-only.

**Immediate consolidation implication:** Do not start Goal 0 by building from `main` alone. Preserve and compare the browser implementation branches, plugin/contract branch family and all independent documentation branches before selecting an integration baseline.

## 2. All observed branches and exact heads

The following 22 branch names and head SHAs were returned by the paginated branch-list endpoint (`per_page=100`):

| Branch | Head commit |
|---|---|
| `architecture/engine-evaluation` | `2ea7b01f44a5c857d94e496cc696b9e034609be5` |
| `architecture/readiness-decisions` | `69153bce240146e05c5c8f2056703fbebad3e768` |
| `architecture/update-signing-trust` | `9c16b5521b312398fe8cdae0ca531ee7580e4a57` |
| `contract/diagnostics-report-v1` | `dd4ce2fcf0653f252877c851a413a2057de51377` |
| `docs/consolidated-syntax-operating-contract` | `f589ec68fd27dade0bdee7924b81bcdfdb86b593` |
| `docs/development-signing-scope-clarification` | `262044170139526b449c7978a2cc3d304339a986` |
| `fix/address-bar-host-port` | `8b70329efaf5ecec69c9746e7e2d6411b4829362` |
| `fix/android-kvm-permissions` | `8805b355ad28c3bda12e57080834af7cc31942b7` |
| `fix/api35-webview-main-thread-smoke-test` | `342cd0b9426db5aa6a12b743464faa83d44d3f18` |
| `fix/browser-session-restore-test-access` | `2cbfc3ba09857f58af2b67d9dd0bc7d6e1dd2131` |
| `fix/zip-probe-maven-invocation` | `876ddd560b8ce5bd9b0139c8e763a3b8047b7c68` |
| `goal-minus-1/project-consolidation` | `b76a9d774a0c6290c6b738fde43500cd14dabf0f` |
| `goals/syntax-core-foundation` | `4ee5092fcdba15dd8531c1d48ca6a8779df42212` |
| `implementation/android-browser-foundation` | `2c7229ac8b6d1802db7e06fb096e19924181385d` |
| `improvements/browser-p1-hardening` | `8f21c7880a71f562fa1d958250fa5be692f01441` |
| `improvements/readiness-and-contract-reconciliation` | `841487c0a89c3b87cb8847942634b4a14cf128fa` |
| `main` | `56492efe1e150f915cd202d71f76d6836ec3c99b` |
| `recovery/browser-p1-test-and-build-gates` | `84f4c7a4648696d03ff0ffdfdb138120ec57df48` |
| `recovery/development-identities-verified` | `fa5b73e592abd5dec32a6adc452207a2a1b94a5c` |
| `safety/manual-approval-for-apk-ci` | `a3d59987f0e206dea45a0758d7d21f79c76f114d` |
| `validation/api35-fix-manual-build-gate` | `5742bec5f405dc2e864fe79973193727443631ac` |
| `validation/draft-2020-12` | `26c50870987cd4919b977a0e1decceb7805e228f` |

These are exact branch heads at snapshot time, not endorsements that every head is the best implementation.

## 3. Pull request register

The repository returned exactly these 10 pull requests. Every one was `open` and `draft=true`; none was merged.

| PR | Title | Head branch | Base branch | Head SHA |
|---:|---|---|---|---|
| #1 | Build initial SYNTAX Android browser foundation | `implementation/android-browser-foundation` | `main` | `2c7229ac8b6d1802db7e06fb096e19924181385d` |
| #2 | Enable KVM for Android emulator smoke tests | `fix/android-kvm-permissions` | `implementation/android-browser-foundation` | `8805b355ad28c3bda12e57080834af7cc31942b7` |
| #3 | Require explicit approval before Android APK CI builds | `safety/manual-approval-for-apk-ci` | `implementation/android-browser-foundation` | `a3d59987f0e206dea45a0758d7d21f79c76f114d` |
| #4 | Consolidate SYNTAX Work Menu and operating rules | `docs/consolidated-syntax-operating-contract` | `implementation/android-browser-foundation` | `f589ec68fd27dade0bdee7924b81bcdfdb86b593` |
| #5 | Fix API 35 WebView smoke-test thread access | `fix/api35-webview-main-thread-smoke-test` | `implementation/android-browser-foundation` | `342cd0b9426db5aa6a12b743464faa83d44d3f18` |
| #6 | Recover browser tests and prepare signed development release workflow | `recovery/browser-p1-test-and-build-gates` | `improvements/browser-p1-hardening` | `84f4c7a4648696d03ff0ffdfdb138120ec57df48` |
| #7 | Validate API 35 WebView fix behind explicit APK-build approval | `validation/api35-fix-manual-build-gate` | `implementation/android-browser-foundation` | `5742bec5f405dc2e864fe79973193727443631ac` |
| #8 | Record verified development identities and resume roadmap | `recovery/development-identities-verified` | `main` | `fa5b73e592abd5dec32a6adc452207a2a1b94a5c` |
| #9 | Set SYNTAX Core Foundation as priority goal | `goals/syntax-core-foundation` | `main` | `4ee5092fcdba15dd8531c1d48ca6a8779df42212` |
| #10 | Establish Goal -1 project consolidation and recovery | `goal-minus-1/project-consolidation` | `main` | `1cac5b4293c4fa66f3126ed4bb863402551449c8` |

No PR was merged, closed, retargeted or otherwise changed during this inventory.

## 4. Branch comparison and contribution families

Branch comparisons were performed against `main`. A branch marked `diverged` has both unique commits and commits absent from current main; this is expected for work developed on earlier branch bases. It does not imply the branch is disposable.

### Android browser implementation family

- `implementation/android-browser-foundation`: 41 commits ahead, 14 behind; adds Android Gradle project, manifest, native Activity, WebView, address resolver, resources, instrumentation and unit tests, browser build workflow, wrapper and implementation/readiness documentation.
- `improvements/browser-p1-hardening`: 70 ahead, 14 behind; includes the browser foundation plus hardened resolver, navigation policy, larger unit/instrumentation coverage and a working-release workflow.
- `recovery/browser-p1-test-and-build-gates`: 93 ahead, 14 behind; extends browser work with recovery/test/build-gate documentation, development-signing documentation, release-only and working-release workflow variants, and expanded instrumentation.
- `fix/address-bar-host-port`: 43 ahead, 14 behind; browser source and tests with address/port changes.
- `fix/browser-session-restore-test-access`: 74 ahead, 14 behind; browser implementation, navigation policy, session/test changes and workflow variant.
- `fix/api35-webview-main-thread-smoke-test`: 44 ahead, 14 behind; browser implementation plus API 35 instrumentation changes.
- `fix/android-kvm-permissions`: 42 ahead, 14 behind; browser implementation and emulator KVM workflow adjustment.
- `safety/manual-approval-for-apk-ci`: 42 ahead, 14 behind; browser implementation and explicit manual build-approval workflow changes.
- `validation/api35-fix-manual-build-gate`: 45 ahead, 14 behind; browser implementation and API 35/build-gate changes.
- `docs/consolidated-syntax-operating-contract`: 49 ahead, 14 behind; browser foundation plus operating contract and development guidance.

**Initial decision:** `recovery/browser-p1-test-and-build-gates` is the leading browser candidate for detailed comparison because it is the latest known cumulative recovery branch, but it is not yet accepted as canonical. Compare its exact source, tests, workflows and history with all browser branches before selecting any code.

### Plugin contract, validation and hostile-package research family

- `contract/diagnostics-report-v1`: 98 ahead, 18 behind; includes contract-validation workflow, schema/contract/fixture updates, diagnostics report specification, publisher trust/update design, browser/plugin update architecture, reference plugin architecture, validators, hostile ZIP generator, Java Commons Compress structural probe and validation results.
- `fix/zip-probe-maven-invocation`: 98 ahead, 18 behind; the same broad contract/validation family with a later parser-probe invocation fix. This is a candidate for the strongest current validation snapshot, but its exact delta against `contract/diagnostics-report-v1` and tested commits must be reconciled.

### Architecture and decisions family

- `architecture/engine-evaluation`: 6 ahead, 18 behind; browser-engine evaluation document and dependency metadata probe workflow/script.
- `architecture/readiness-decisions`: 5 ahead, 18 behind; Android engine and plugin-runtime decision document and action-plan changes.
- `architecture/update-signing-trust`: 3 ahead, 14 behind; browser update signing/trust and GitHub development signing architecture documents.
- `docs/development-signing-scope-clarification`: 4 ahead, 14 behind; related signing-scope clarification documents.
- `improvements/readiness-and-contract-reconciliation`: 6 ahead, 14 behind; implementation-readiness gate and development quality/rules documentation.

### Goal and operating records

- `goals/syntax-core-foundation`: 2 commits ahead, 0 behind; Goal 0 roadmap/action-plan updates.
- `recovery/development-identities-verified`: 1 commit ahead, 0 behind; records verified development identities in the master roadmap.
- `goal-minus-1/project-consolidation`: 2 commits ahead, 0 behind at the time of the branch comparison; establishes this Goal -1 work order and places it first in the master roadmap.

## 5. Code and workflow spot-inspection

The following exact source files were read from their stated branch heads:

- Initial browser `MainActivity.java` on `implementation/android-browser-foundation`, blob `2456af9db187cd33f264b8edde24fea99a1e5476`: native Android Activity, address input, Go action, back/forward/reload/home controls, WebView, progress indicator, saved WebView state, and WebView settings. This confirms source exists, not that the current app builds or runs.
- Hardened `BrowserAddressResolver.java` on `improvements/browser-p1-hardening`, blob `5e8837ef5948648aa46abd0697ccef2fa724aab3`: HTTPS-first resolution, search fallback, IDN normalization, rejects non-web schemes, credentials and malformed/invalid port cases.
- `BrowserNavigationPolicy.java` on the same branch, blob `13a2ceade72daf391088f8684882f0dcbcc05f07`: HTTPS-only URI validation.
- Browser instrumentation test on `recovery/browser-p1-test-and-build-gates`, blob `8f1b3c2efafaaf611ccde059524bdc529f7bcf94`: includes WebView and API 35 window-inset checks and browser navigation/UI probes. Its full test coverage and current compile/runtime status still require review.
- `android-release-only.yml` on the recovery branch, blob `4b4f848fc8cc943e96fc10ec6dec9f65fbc59b5f`: manual workflow dispatch with an explicit approval choice, then release unit tests, APK assembly, signing, verification and artifact upload. This workflow is approval-gated but must not be dispatched without a fresh exact user approval.
- `android-working-release.yml` on the recovery branch, blob `cad529b2e505fd7d343b4105fbe6784dc8011bdf`: explicit manual dispatch gate, debug unit tests, release assembly, ephemeral test signing, API 35 emulator instrumentation, install/launch and artifact upload. It builds an APK and therefore also remains behind explicit approval.

## 6. Existing test and evidence claims — preliminary classification

### Browser
A prior recorded local JVM harness reportedly passed 24 focused assertions for the address resolver/navigation policy. This is source-level local evidence only; it is not Gradle/JUnit, GitHub Actions, Android instrumentation, emulator or physical-device evidence. The exact harness source, invocation and commit provenance still need to be captured.

### Plugin contracts and package validation
The validation report at `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md`, blob `9ed22002f83c3a006757de33b3b53c46832ae1bc`, states:
- 4/4 schemas passed two Draft 2020-12 validators.
- 8/8 positive fixtures and 3/3 negative-schema fixtures behaved as expected.
- 3/3 indexed semantic-negative fixtures were rejected.
- Python reference suite: 80 checks passed.
- Six imported JCS reference pairs and 26 Appendix B number vectors passed.
- 42 hostile ZIP vectors generated twice with matching hashes.
- Commons Compress structural probe rejected 26 early-rejection cases; Python package-stage reference probe rejected 16 deferred cases.
- Run `51658834316` is linked as a successful workflow run on tested commit `d2542e10716155457e422857b5708d22e3871903`.

The same report's opening summary says the Python reference suite passed **48** checks, while its detailed results say **80**. This internal inconsistency must be resolved against the exact workflow logs and commit before using the count as a final claim. The report explicitly does not prove production package admission, cryptographic publisher verification, trust lifecycle, runtime isolation, install/update, emulator or device behaviour.

### Diagnostics
`DIAGNOSTICS_REPORT_SPECIFICATION.md`, blob `4f3c7be37d9a9c7bfb303397491edb600cb6ae0d`, is a draft specification for a host-generated, read-only, user-initiated diagnostics report. It is not a diagnostics plugin, host UI, privacy-filter implementation or device-tested feature.

### Development signing identities
Prior recorded evidence identifies successful read-only secret/key validation run `51682328730` at commit `a2048666622faca350bfbce7822745f835f12553`. This snapshot did not inspect the run's complete job logs. No secret values were read or copied. The identity verification is not an APK build or signing operation.

### Android Actions runs
The current first page of the latest 100 workflow runs includes multiple successful and failed/cancelled historical Android build attempts. The newest observed Android browser debug build run is `51682603387`, on branch `implementation/android-browser-foundation`, commit `2c7229ac8b6d1802db7e06fb096e19924181385d`, conclusion `failure`. Older successful build runs exist, including run `51665026405` and earlier. These results must be reconciled with their exact commits and workflow/job logs; success on an earlier commit does not validate the current branch head. No build was triggered by this inventory.

## 7. Risks and reconciliation tasks discovered

1. **Main is incomplete as an app baseline.** Browser source and Android build workflows are unmerged; integration strategy is a critical Goal -1 decision.
2. **Branch divergence is substantial.** Many browser branches are based on earlier commits and diverge from current `main`; simple cherry-pick or merge assumptions are unsafe.
3. **Overlapping browser branches.** Resolver, Activity, instrumentation and workflow versions need a file-by-file diff and tests to identify the best compatible set.
4. **Multiple build workflow variants.** Browser debug, working-release and signed-development-release workflows differ. Their triggers, permissions, signing, artifact retention and approval gates must be reconciled. Do not execute build workflows during this audit.
5. **Contradictory validation counts.** Validation report summary says 48, detailed section says 80. Resolve from workflow output.
6. **Test evidence has multiple levels.** Local harness, unit tests, contract validators, emulator instrumentation, APK install/launch and physical-device evidence must not be conflated.
7. **Draft decisions/contracts.** Diagnostics and plugin contracts remain draft/unaccepted unless a user decision explicitly says otherwise.
8. **Future-use assets must survive.** Hostile ZIP vectors, JCS vectors, validation tools, engine research, diagnostics design, publisher trust design and plugin architecture may be valuable even though the plugin runtime is not yet implemented.
9. **Approval boundary.** No APK build, signing, release, merge, deletion, branch closure or history rewrite is authorised by this inventory.

## 8. Next inventory actions

- Fetch all PR diffs/reviews/comments and classify unique contribution and base ancestry.
- Fetch branch commit histories and compare the cumulative browser branches directly to one another, not only to `main`.
- Inspect complete file trees for all material branch heads and identify unique paths.
- Read the full Android Gradle configuration, manifests, Activity, resolver, policy, resources and every test variant from the candidate browser branch.
- Inspect all Android workflow variants and all relevant run/job logs, including run `51682603387` and successful historical runs, without dispatching anything.
- Inspect all contract-validation scripts, schemas, fixtures, hostile ZIP generator/probes and exact workflow logs; resolve the 48/80 discrepancy.
- Reconcile master roadmap, first-two-goals plan, readiness gate, implementation checkpoint, development rules, operating contract and user decisions.
- Produce a traceability/disposition register and then select the canonical integration baseline.

## 9. Snapshot completeness statement

This document is an evidence-backed initial repository inventory, not the final Goal -1 audit. It records all 22 branches and all 10 PRs returned by the first repository list responses and captures initial branch-to-main comparisons. It does not yet include exhaustive commit-by-commit histories, all PR reviews/comments, every branch's full tree, complete workflow run pagination/logs, or complete source/test review. No branch, PR, file, history or artifact was deleted or modified as part of this snapshot.


## 10. PR review and commit-history audit update

A read-only check of `pulls/{number}/reviews` and `issues/{number}/comments` for PRs #1–#10 returned:
- **0 submitted PR reviews** across all 10.
- **0 top-level PR conversation comments** across all 10.
- No reviewer feedback or discussion was found in those endpoints at snapshot time. This does not exclude commit messages, inline review comments or other events; those still need a separate endpoint check.

The PR commit endpoints returned these exact commit counts:

| PR | Commit count | Main contribution pattern |
|---:|---:|---|
| #1 | 41 | Browser foundation, Gradle/CI, resolver tests, emulator/tooling recovery and readiness documentation |
| #2 | 1 | Hosted-runner KVM experiment |
| #3 | 1 | Explicit manual APK-build approval gate |
| #4 | 8 | Canonical operating contract and removal of duplicated button guidance |
| #5 | 3 | API 35 WebView instrumentation main-thread correction and recovery note |
| #6 | 23 | Browser instrumentation/session recovery, release workflow variants, signing preparation and evidence |
| #7 | 4 | API 35 test correction plus manual debug-build approval gate |
| #8 | 1 | Read-only development identity verification record |
| #9 | 2 | Goal 0 acceptance and roadmap priority record |
| #10 | 11 | Goal -1 work order, roadmap priority, inventory and consolidation evidence updates |

### Complete history pages checked for principal branches

The commit-history endpoint was paged with `per_page=100` and page 2 for these principal refs:
- `fix/zip-probe-maven-invocation`: 100 commits on page 1 + 77 on page 2 = **177 history entries** returned.
- `recovery/browser-p1-test-and-build-gates`: 100 commits on page 1 + 76 on page 2 = **176 history entries** returned.
- `goal-minus-1/project-consolidation`: 100 commits on page 1 + 8 on page 2 = **108 history entries** returned.

These are full branch histories including shared ancestors, not counts of unique branch-only commits. Branch-to-main ahead/behind counts remain the correct unique/divergence evidence. The plugin and browser histories contain extensive iterative test, CI, documentation and recovery commits; preserve those histories and their provenance.

## 11. Expanded branch-tree inventory

Additional complete recursive tree snapshots (all `truncated=false`):
- `recovery/browser-p1-test-and-build-gates`: 94 tree entries; Android app/build/tests and three Android workflows plus contract baseline.
- `fix/zip-probe-maven-invocation`: 71 tree entries; contract schemas/fixtures, architecture, validators, hostile ZIP generator and parser probes; no Android app source.
- `architecture/engine-evaluation`: 48 tree entries; engine evaluation document and dependency metadata probe, alongside shared contract/docs baseline.
- `main`: 47 tree entries; contract/schema/fixture/docs baseline, no Android Gradle app or Android browser build workflow.

This confirms that the browser, contract-validation and engine-evaluation assets are distributed across different unmerged branch families. A consolidated baseline must integrate their compatible contents deliberately.

## 12. Remaining inventory coverage

Still outstanding before G-1.1 can be closed:
- All inline PR review comments, review-thread state and PR timeline events.
- Full workflow-run pagination beyond the first 100 runs, relevant artifacts and exact logs/annotations where available.
- Complete recursive trees for all remaining branch heads, especially unique architecture/fix/governance branches.
- Branch-specific commit provenance and unique commits for every non-PR branch.
- Full contract/architecture/source/documentation audit and contribution disposition for every material file.
- Cross-branch file-content comparisons for duplicate/competing docs and schemas.

No branch, PR, commit, source file, workflow, history or artifact was deleted or altered by these read-only inventory checks.


## 13. Artifact-backed CI diagnosis and validation-count resolution

### Android browser artifact
- Run: `51682603387`.
- Job: `159761455055`.
- Artifact: `17808665757`, `syntax-browser-debug-and-tests`.
- Artifact SHA-256: `fe8472422af38a21fd368e00f3d2180f92b3ed4458842ba77b14e52f0f89e38c`.
- Unit XML: 12 resolver tests, 0 failures on the older implementation branch commit.
- Instrumentation XML: 1 test, 1 failure.
- Exact failure: WebView API `getSettings()` called from the instrumentation runner thread rather than the main/UI thread, at `BrowserEngineSmokeTest.java:58`.
- The source correction exists in PR #5 / API35 fix branch and cumulative recovery branch. No new run has verified the recovery head.

This corrects the preliminary statement that the failure root cause was unknown. The previous successful run #51665026405 did not include emulator instrumentation.

### Contract validation log
- Run: `51658834316`.
- Job: `159682779451`.
- Exact Python result line: `RESULT: PASS (80 checks)`.
- Exact corpus result: 42 deterministic hostile ZIP vectors generated twice and hash-compared.
- Package-stage reference rejects: 16; streaming-stage reference rejects: 2.
- The run output states signature verification is stubbed and no production ZIP parser, production trust, broker or Android runtime is claimed.

**Resolved:** 80 is the tested count for this run; 48 is an earlier checkpoint/stale summary. The 42 generated ZIPs are transient CI inputs, not a committed binary corpus.


## 14. Latest contract validation — 25 December 2026

Run [51695506772](https://github.com/PeareMichael/Syntax/actions/runs/51695506772), job `159804077345`, completed successfully on runner commit `2761df407b6421a30122c534b452e9158e804b03`, pinned contract snapshot `e92f3f44001f524fb1ce3f40ef75e1f4d90d0784`.

- Python semantic/reference validator: **82 checks passed**.
- Four Draft 2020-12 schemas passed.
- Ajv passed 10 positive fixtures and 3 expected-rejection fixtures, including the two diagnostics lifecycle events.
- 42 deterministic hostile ZIP vectors generated twice with matching hashes.
- Commons Compress structural probe: 26 early rejections, 16 deferred.
- Python package-stage reference checks passed, including streaming checks.

This supersedes run 51658834316 as the latest contract-validation evidence. It remains reference validation only; production parser/extraction, real signature verification, production trust, plugin runtime and Android device behaviour remain unproven.


## 15. Current Goal -1 integration checkpoint — 25 December 2026

The Goal -1 branch contains the selective integration candidate combining the Android browser foundation, contract/reference-validation work, decision records and project governance. Latest branch head at this snapshot: `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`. The latest source/test checkpoint is `dd96ecb31c21f5d82f27ef62e01879f53fce8334`; later commits are documentation/evidence updates. PR #10 remains open/draft against `main`; GitHub reports 90 changed files, 137 commits, +9,069/-171 lines. It has not been merged.

Exact verification at that head:
- Android JVM unit-test run [51696772098](https://github.com/PeareMichael/Syntax/actions/runs/51696772098), job `159808298866`: success. Downloaded JUnit XML artifact `17812249891` was inspected. Resolver: 25 tests, 0 failures, 0 errors, 0 skipped. Navigation policy: 8 tests, 0 failures, 0 errors, 0 skipped. Total **34/34**.
- Contract-validation run [51696772120](https://github.com/PeareMichael/Syntax/actions/runs/51696772120): success. Runner output confirms 82 Python semantic/reference checks; four schemas; 10 positive and 3 negative Ajv fixtures; 42 deterministic hostile ZIP vectors; 26 structural rejections and 16 deferred package-stage checks.
- Android JVM workflow runs only `testDebugUnitTest`; no APK is assembled. API 35 instrumentation, emulator/device acceptance, APK build, signing and release remain unverified/not performed.

The browser source is now present on the Goal -1 branch, with the reviewed manual-approval Android build workflow and the improved host:port resolver. This is source integration plus JVM validation, not a complete installable app. Persistent settings and the GitHub update/download/Android installer handoff remain unimplemented.

The full branch and PR inventory below supersedes earlier partial counts. All original branches and PRs remain preserved.

## 16. Complete branch and pull-request inventory — 25 December 2026

GitHub returned **22 branches** (including `main`) and **10 pull requests**. All ten PRs were open and marked draft at the time of this read. No PR was merged or closed during this inventory. Branch comparison figures below are relative to `main`; “ahead/behind” counts are Git commit counts, while “files” is GitHub's comparison file count.

| Branch | Ahead | Behind | Files |
|---|---:|---:|---:|
| `architecture/engine-evaluation` | 6 | 18 | 4 |
| `architecture/readiness-decisions` | 5 | 18 | 2 |
| `architecture/update-signing-trust` | 3 | 14 | 2 |
| `contract/diagnostics-report-v1` | 98 | 18 | 33 |
| `docs/consolidated-syntax-operating-contract` | 49 | 14 | 29 |
| `docs/development-signing-scope-clarification` | 4 | 14 | 2 |
| `fix/address-bar-host-port` | 43 | 14 | 28 |
| `fix/android-kvm-permissions` | 42 | 14 | 28 |
| `fix/api35-webview-main-thread-smoke-test` | 44 | 14 | 28 |
| `fix/browser-session-restore-test-access` | 74 | 14 | 31 |
| `fix/zip-probe-maven-invocation` | 98 | 18 | 33 |
| `goal-minus-1/project-consolidation` | 111 | 0 | 84 |
| `goals/syntax-core-foundation` | 2 | 0 | 2 |
| `implementation/android-browser-foundation` | 41 | 14 | 28 |
| `improvements/browser-p1-hardening` | 70 | 14 | 31 |
| `improvements/readiness-and-contract-reconciliation` | 6 | 14 | 5 |
| `recovery/browser-p1-test-and-build-gates` | 93 | 14 | 33 |
| `recovery/development-identities-verified` | 1 | 0 | 1 |
| `safety/manual-approval-for-apk-ci` | 42 | 14 | 28 |
| `validation/api35-fix-manual-build-gate` | 45 | 14 | 28 |
| `validation/draft-2020-12` | 15 | 18 | 6 |
| `main` | 0 | 0 | baseline |

### Pull-request disposition

| PR | Title / purpose | Base ← head | State |
|---:|---|---|---|
| #1 | Initial Android browser foundation | `main` ← `implementation/android-browser-foundation` | Open, draft |
| #2 | Enable KVM for Android emulator tests | `implementation/android-browser-foundation` ← `fix/android-kvm-permissions` | Open, draft |
| #3 | Explicit approval before APK CI builds | `implementation/android-browser-foundation` ← `safety/manual-approval-for-apk-ci` | Open, draft |
| #4 | SYNTAX Work Menu and operating rules | `implementation/android-browser-foundation` ← `docs/consolidated-syntax-operating-contract` | Open, draft |
| #5 | API 35 WebView instrumentation thread fix | `implementation/android-browser-foundation` ← `fix/api35-webview-main-thread-smoke-test` | Open, draft |
| #6 | Browser test recovery and signed development workflow | `improvements/browser-p1-hardening` ← `recovery/browser-p1-test-and-build-gates` | Open, draft |
| #7 | API 35 fix behind manual APK-build gate | `implementation/android-browser-foundation` ← `validation/api35-fix-manual-build-gate` | Open, draft |
| #8 | Verified development identities and roadmap | `main` ← `recovery/development-identities-verified` | Open, draft |
| #9 | SYNTAX Core Foundation priority goal | `main` ← `goals/syntax-core-foundation` | Open, draft |
| #10 | Goal -1 project consolidation and recovery | `main` ← `goal-minus-1/project-consolidation` | Open, draft |

### Branch-family disposition

- **Browser implementation:** retain the recovery branch's hardened resolver, navigation policy, native WebView UI, session restoration and instrumentation source. Preserve the manual-approval workflow from the API 35 validation branch. The Goal -1 branch has selectively integrated this candidate; original branches remain untouched.
- **Contract and plugin validation:** retain the 0.2.0-draft schema/fixture/tooling snapshot and the corrected Goal -1 copy. The contract-validation run proves reference validation only; the production plugin parser, extractor, publisher trust and runtime remain future work.
- **Architecture and governance:** retain engine evaluation, Android/WebView decision, update/signing/trust records, Work Menu/operating contract, readiness gates and development rules as source material for the decision reconciliation. Do not silently discard conflicting drafts; record the authoritative decision and provenance.
- **Specialized fixes:** the host:port resolver change has been selectively ported to the Goal -1 browser source and covered by the passing JVM suite. KVM and API 35 source fixes are retained; instrumentation still requires a future explicitly approved device/emulator test run.
- **Signing:** the verified development identity record is documentation-only; the successful secret-verification workflow did not sign or build an APK.

### Remaining inventory coverage

The inventory now covers all 22 branch heads and all 10 PRs, with base/head references and comparison counts. Still outstanding before G-1.1 can be closed:
- Inline PR review comments, review-thread state and PR timeline events for all ten PRs.
- Full workflow-run pagination beyond the first 100 runs, relevant artifacts and exact logs/annotations where available.
- Unique commit provenance for every branch family and every material unmerged commit, not just branch-head comparisons.
- Cross-branch file-content comparisons for competing versions of README, roadmap, browser source, workflows, schemas and architecture records.
- Final contribution-by-contribution disposition for every material source, test, workflow, schema, fixture and document.
- Reconciliation of package resource ceilings and directory/data-descriptor semantics between package specification, schema and parser profile.
- Java ZIP probe review for broad exception handling, unused pinned path, root-size/gap checks and precise rejection-code assertions.

No branch, PR, commit, source file, workflow, history or artifact was deleted or discarded by this inventory. PR #10 remains draft until the outstanding audit, reconciliation, preservation and verification items are complete.


## 17. Pull-request discussion and review audit — 25 December 2026

All ten PRs were checked through their review, inline review-comment and issue-comment endpoints (first page, 100 items per endpoint). Results:
- PR #1–#10: **0 submitted reviews** each.
- PR #1–#10: **0 inline review comments** each.
- PR #1–#10: **0 issue/PR conversation comments** each.

There are therefore no existing review threads or comment decisions to reconcile in the inspected PR endpoints. This does not imply that commit history, workflow logs, branch protection or external discussions are empty; those remain separate audit sources.

At this update, the exact Goal -1 branch head is `3787f1e049dfaec5719cebadebdd4e512a189296`; the latest source/test checkpoint `1cac5b4293c4fa66f3126ed4bb863402551449c8` remains its ancestor. PR #10 is open/draft, 79 changed files, 94 commits, +7,655/-133 lines. No merge or destructive action occurred.


## 18. Complete workflow history and latest build evidence — 25 December 2026

The separate [GitHub Actions history and APK build evidence audit](GOAL_MINUS_1_WORKFLOW_HISTORY_AUDIT_2026-12-25.md) enumerates all **220 distinct workflow runs** returned across three pages and classifies every run by workflow and conclusion.

Key verified results:
- Latest historical APK build run [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387), commit `2c7229ac8b6d1802db7e06fb096e19924181385d`: APK assembly and metadata/debug-signature verification passed (2/2 = 100% APK build stage). The overall workflow failed at the API 35 emulator smoke test. Artifact `17808665757` was downloaded and inspected; it contains `app-debug.apk` (881,454 bytes), 12 passing JVM tests and one failed instrumentation test caused by WebView access on the instrumentation thread.
- Latest Goal -1 JVM-only run [51701715881](https://github.com/PeareMichael/Syntax/actions/runs/51701715881), exact commit `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`: **34/34** tests passed; JUnit artifact `17814848309` was downloaded and inspected; 26 resolver and 8 navigation tests, no failures/errors/skips. No APK was assembled by this workflow.
- Latest Goal -1 contract run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893), runner commit `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`, pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`: 82 Python checks, four schemas, 10 positive/3 negative fixtures, 44 ZIP vectors, 28 exact-code structural rejections and 16 package-stage rejects.

The current APK build-progress figure is the historical latest build's **100% APK assembly/verification**, with a failed API 35 smoke test. No new APK build has been initiated during Goal -1.


## 19. Pairwise branch-family comparison and selective retention — 25 December 2026

| Comparison | Ahead / behind | Unique changed files | Decision |
|---|---:|---:|---|
| `implementation/android-browser-foundation` → `recovery/browser-p1-test-and-build-gates` | 53 / 1 | 12 | Recovery is the cumulative browser source. |
| `improvements/browser-p1-hardening` → recovery | 23 / 0 | 6 | Recovery is a strict descendant. |
| implementation → `fix/address-bar-host-port` | 3 / 1 | 3 | Port only host:port handling and focused tests. |
| implementation → `fix/api35-webview-main-thread-smoke-test` | 3 / 0 | 2 | Recovery instrumentation includes the main-thread correction plus session/UI checks. |
| recovery → `fix/browser-session-restore-test-access` | 0 / 19 | 0 | Session-restore branch is an ancestor. |
| implementation → `fix/android-kvm-permissions` | 1 / 0 | 1 | Do not adopt hard KVM requirement; use KVM detection and software fallback. |
| `safety/manual-approval-for-apk-ci` → `validation/api35-fix-manual-build-gate` | 4 / 1 | 3 | Select explicit approval gate and cumulative recovery instrumentation. |
| `fix/zip-probe-maven-invocation` → `contract/diagnostics-report-v1` | 2 / 2 | 2 | Preserve unique Maven invocation verification record. |
| `architecture/readiness-decisions` → `improvements/readiness-and-contract-reconciliation` | 10 / 5 | 5 | Both readiness gate and development-button/quality rules are retained. |
| `architecture/update-signing-trust` → `docs/development-signing-scope-clarification` | 2 / 1 | 2 | Preserve later signing-scope clarifications. |

The `architecture/engine-evaluation` branch's read-only Maven metadata probe is now preserved at `tools/engine-dependency-probe.py`, with a manual-dispatch-only workflow at `.github/workflows/engine-dependency-probe.yml`. It adds no app dependency and performs no APK build.

The original recovery branch's release-oriented workflows remain reference-only; the unguarded push-triggered debug workflow and hard-KVM-only workflow are not selected. The older address resolver was not copied wholesale. All original branches and PRs remain preserved.

Latest exact Goal -1 JVM run [51700261455](https://github.com/PeareMichael/Syntax/actions/runs/51700261455): 34/34 tests passed, JUnit artifact `17814347360` inspected. Latest contract run [51700261477](https://github.com/PeareMichael/Syntax/actions/runs/51700261477): 82 checks, 44 ZIP vectors, 28 exact-code structural rejections and 16 package-stage rejects. Historical APK run [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387) achieved 100% APK assembly/verification but failed API 35 instrumentation; no Goal -1 APK build was initiated.


## 22. File-by-file disposition matrix and exact current checkpoint

The [Goal -1 file-by-file disposition matrix](GOAL_MINUS_1_FILE_DISPOSITION_MATRIX_2026-12-25.md) classifies all 89 paths present at code/test checkpoint `dd96ecb31c21f5d82f27ef62e01879f53fce8334` by source family, purpose and retention decision. The matrix itself is the 90th changed path in the current branch. No paths were deleted.

Current exact branch head at this snapshot: `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`. PR #10 remains open/draft, 90 changed files and 136 commits. Latest exact-head JVM run [51701715881](https://github.com/PeareMichael/Syntax/actions/runs/51701715881) passed 34/34 tests; latest exact-head contract run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893) passed 82 checks and the 44-case ZIP reference suite.

The remaining Goal -1 audit item is unique commit provenance for each material contribution, followed by final consistency/read-back and handover.


## 23. Final branch-family provenance and preservation status — 25 December 2026

A fresh live inventory confirms 22 branches and 10 PRs. All 10 PRs remain open, draft and unmerged. No original branch or PR was deleted, closed, merged, retargeted, force-updated or rewritten.

All identified branch-family unique commit sets have now been individually patch-inspected. The 98-commit contract branch delta, 93-commit browser/recovery delta, 49-commit operating-contract delta, 15-commit early validation delta and all smaller architecture, signing, readiness, safety, identity and implementation deltas are accounted for. The 93-path PR file matrix and current file/blob SHA evidence are recorded in the disposition matrix and branch reconciliation documents.

The signed development release workflow and temporary-key working-release workflow remain preserved only on the original recovery branch; they were intentionally not copied into the active Goal -1 branch. The current branch retains the manually approval-gated debug/API 35 workflow and JVM-only tests. No APK build or signing operation was started during this continuation.

This supersedes the older §22 statement that unique commit provenance remained the outstanding audit item. Remaining work is final record consistency/read-back and owner acceptance.


## 24. Latest exact state and verification — 25 December 2026

Current Goal -1 branch head: db60a0178b263d73c2d8d21d79cf46a0b0ff99cb. PR #10 remains open/draft/unmerged with 168 commits and 93 changed paths. The repository still has 22 branches and 10 open/draft/unmerged PRs; no original ref was deleted or rewritten.

All identified branch-family unique commit sets have been patch-inspected and dispositioned. The contract/validation, browser/recovery, operating-contract, architecture, signing, readiness, Goal 0, safety and identity reviews are closed. The two release-oriented workflows remain on the original recovery branch only by documented decision; the active branch keeps the manually approval-gated debug/API 35 workflow and JVM-only tests.

Latest successful exact-head test evidence is fa29e82af3e649d1563316bda065df7fdf9f4f0d: JVM run 51706496222, artifact 17815944618, 34/34 passed; contract/reference run 51706496219 succeeded. Current db60 is documentation-only after fa29. No APK build or signing operation was started during this continuation.

Goal -1 is at final dated-record consistency, authoritative read-back and owner-acceptance stage. Goal -0.5 is accepted but not active.


## 25. Exact current verification and actual APK build-stage progress — 25 December 2026

Current Goal -1 head: 2b87e442e0f4a703aa93f18da578b1f0e402d39f. PR #10 remains open/draft/unmerged (169 commits, 93 changed paths). All 22 branches and 10 PRs remain preserved.

Latest exact-head JVM run 51706742823 passed 34/34; JUnit artifact 17816803539 inspected. Contract/reference run 51706742758 succeeded.

Latest actual APK build run 51682603387 reached 100% of its defined APK build stage: assembly and package/signature verification both passed (2/2). API 35 emulator smoke testing failed, so the overall workflow failed. No APK build was initiated during this Goal -1 continuation. This exact build-stage calculation is the required PROGRESS reporting basis; do not substitute roadmap milestone estimates.

All identified branch-family unique commit sets are patch-inspected. Goal -1 is ready for owner acceptance, not complete until accepted.

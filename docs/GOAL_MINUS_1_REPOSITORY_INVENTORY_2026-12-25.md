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
| `goal-minus-1/project-consolidation` | `1f80c9fb2a00b7c22f6ebd982ba915787f2a74db` |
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
| #10 | Establish Goal -1 project consolidation and recovery | `goal-minus-1/project-consolidation` | `main` | `1f80c9fb2a00b7c22f6ebd982ba915787f2a74db` |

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

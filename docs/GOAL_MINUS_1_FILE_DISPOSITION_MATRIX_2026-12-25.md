# Goal -1 — File-by-file disposition matrix

**Repository:** `PeareMichael/Syntax`  
**Comparison:** `main` → `goal-minus-1/project-consolidation`  
**Comparison checkpoint:** `dd96ecb31c21f5d82f27ef62e01879f53fce8334`  
**Scope:** 89 changed paths returned by GitHub compare at checkpoint `dd96ecb31c21f5d82f27ef62e01879f53fce8334`; zero removed paths. This matrix is itself the 90th changed path added afterward.

## 1. Summary

| Category | Files | Origin and disposition |
|---|---:|---|
| Android application and Gradle foundation | 19 | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| CI and workflow controls | 4 | Retain one explicitly gated Android build workflow, one APK-free JVM test workflow, one pinned contract/reference validation workflow, and one manual read-only engine metadata probe. |
| Plugin contracts, schemas and fixtures | 16 | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| Validation and metadata tools | 7 | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| Root project metadata | 2 | Retain; README is the single public starting point for the current roadmap and evidence. |
| Roadmap, architecture, governance and evidence documentation | 41 | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |

All 89 inventoried paths are additions or modifications. No file was deleted by the Goal -1 branch relative to `main`. The matrix document itself was added after that comparison and is not included in its own 89-row inventory.

## 2. File-level inventory

### Android application and Gradle foundation (19 files)

**Origin:** `recovery/browser-p1-test-and-build-gates`; resolver host:port fix selectively from `fix/address-bar-host-port`

**Disposition:** Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed.

| File | Classification |
|---|---|
| `app/build.gradle` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/AndroidManifest.xml` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/java/com/pearemichael/syntax/BrowserAddressResolver.java` | Recovery implementation plus host:port fix and regression tests. |
| `app/src/main/java/com/pearemichael/syntax/BrowserNavigationPolicy.java` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/java/com/pearemichael/syntax/MainActivity.java` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/res/values/colors.xml` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/res/values/ids.xml` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/res/values/strings.xml` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/main/res/values/styles.xml` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `app/src/test/java/com/pearemichael/syntax/BrowserAddressResolverTest.java` | Recovery implementation plus host:port fix and regression tests. |
| `app/src/test/java/com/pearemichael/syntax/BrowserNavigationPolicyTest.java` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `build.gradle` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `gradle.properties` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `gradle/wrapper/gradle-wrapper.jar` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `gradle/wrapper/gradle-wrapper.properties` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `gradlew` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `gradlew.bat` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |
| `settings.gradle` | Retain as the selected Goal 0 browser source candidate; no production updater/settings/plugin runtime is claimed. |

### CI and workflow controls (4 files)

**Origin:** Manual APK gate from `validation/api35-fix-manual-build-gate`; contract workflow from `fix/zip-probe-maven-invocation`; JVM test and manual engine probe workflows added during Goal -1.

**Disposition:** Retain one explicitly gated Android build workflow, one APK-free JVM test workflow, one pinned contract/reference validation workflow, and one manual read-only engine metadata probe.

| File | Classification |
|---|---|
| `.github/workflows/android-browser-build.yml` | Manual APK-build gate; requires explicit workflow_dispatch approval. |
| `.github/workflows/android-unit-tests.yml` | JVM-only test workflow; no APK assembly. |
| `.github/workflows/contract-validation.yml` | Pinned contract/reference CI; no APK build. |
| `.github/workflows/engine-dependency-probe.yml` | Manual-only read-only Maven metadata probe. |

### Plugin contracts, schemas and fixtures (16 files)

**Origin:** `fix/zip-probe-maven-invocation` and `contract/diagnostics-report-v1`, reconciled on Goal -1 branch.

**Disposition:** Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime.

| File | Classification |
|---|---|
| `contracts/fixtures/README.md` | Canonical project entry point / product roadmap. |
| `contracts/fixtures/fixture-set.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/fixtures/hostile-zip-corpus/README.md` | Canonical project entry point / product roadmap. |
| `contracts/fixtures/jcs-cross-language-vector.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/fixtures/jcs-number-serialization-vectors.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/fixtures/jcs-reference-vectors.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/fixtures/package.rejection-cases.json` | 44 indexed hostile ZIP cases with expected structural diagnostics. |
| `contracts/fixtures/protocol.event-lifecycle-start-diagnostics.json` | Positive lifecycle fixture for diagnostics capability grant/revocation. |
| `contracts/fixtures/protocol.event-permission-changed-diagnostics.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/fixtures/protocol.request-diagnostics-report.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/fixtures/protocol.response-diagnostics-report.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/host-contract.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `contracts/plugin-capabilities.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `schemas/plugin-capability-catalogue.schema.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `schemas/plugin-manifest.schema.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |
| `schemas/plugin-protocol.schema.json` | Retain as versioned draft contract/reference material. 44-case fixture index and diagnostics lifecycle grants are CI-validated; not production host/runtime. |

### Validation and metadata tools (7 files)

**Origin:** ZIP tools from `fix/zip-probe-maven-invocation`; engine probe from `architecture/engine-evaluation`.

**Disposition:** Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code.

| File | Classification |
|---|---|
| `tools/engine-dependency-probe.py` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| `tools/generate_hostile_zip_corpus.py` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| `tools/validate_contracts-ajv.mjs` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| `tools/validate_contracts.py` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| `tools/validate_generated_packages.py` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| `tools/zip-parser-probe/pom.xml` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |
| `tools/zip-parser-probe/src/main/java/org/syntax/probe/ZipStructureProbe.java` | Retain as test/reference tooling. Java Commons Compress probe and Python package-stage validator are not production extraction/admission code. |

### Root project metadata (2 files)

**Origin:** Existing repository metadata plus Goal -1 consolidated README.

**Disposition:** Retain; README is the single public starting point for the current roadmap and evidence.

| File | Classification |
|---|---|
| `.gitignore` | Retain; README is the single public starting point for the current roadmap and evidence. |
| `README.md` | Canonical project entry point / product roadmap. |

### Roadmap, architecture, governance and evidence documentation (41 files)

**Origin:** Browser recovery, readiness, signing, architecture, contract and decision branches; Goal -1 consolidation updates.

**Disposition:** Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions.

| File | Classification |
|---|---|
| `docs/ANDROID_BROWSER_FOUNDATION.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/ANDROID_IMPLEMENTATION_CHECKPOINT.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/DEVELOPMENT_BUTTONS_AND_CODE_QUALITY.md` | Index/pointer to the canonical operating or signing record; not a duplicate ruleset. |
| `docs/DEVELOPMENT_RULES.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/GOAL_MINUS_0_5_TWO_DEVICE_PARALLEL_DEVELOPMENT_PLAN.md` | Accepted planning phase; no implementation or repository changes authorised during Goal -1. |
| `docs/GOAL_MINUS_1_ANDROID_BROWSER_SOURCE_AUDIT_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_BROWSER_BRANCH_RECONCILIATION_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_CONTRACT_BRANCH_PROVENANCE_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_DECISION_RECONCILIATION_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_PLUGIN_CONTRACT_AUDIT_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_PROJECT_CONSOLIDATION.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_PULL_REQUEST_HISTORY_AUDIT_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_REPOSITORY_INVENTORY_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_REPOSITORY_RECONCILIATION_UPDATE_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_VERIFICATION_CHECKPOINT_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/GOAL_MINUS_1_WORKFLOW_HISTORY_AUDIT_2026-12-25.md` | Dated audit/evidence record; preserve provenance and exact run/commit references. |
| `docs/IMPLEMENTATION_READINESS_GATE.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/MASTER_ROADMAP.md` | Canonical project entry point / product roadmap. |
| `docs/SIGNING_AND_KEY_CUSTODY.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md` | Single source of truth for nine Work Menu controls and approval/reporting rules. |
| `docs/UPDATE_SYSTEM.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/USER_DECISIONS/MASTER_DECISIONS_2026-12-24.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/architecture/ANDROID_ENGINE_AND_PLUGIN_RUNTIME_DECISION.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/architecture/BROWSER_AND_PLUGIN_UPDATE_FLOW.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/architecture/BROWSER_ENGINE_AND_ANDROID_SUPPORT_EVALUATION.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/architecture/BROWSER_PRODUCT_DEFAULTS.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/architecture/BROWSER_UPDATE_SIGNING_AND_TRUST_DECISION.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/architecture/DEVELOPMENT_SIGNING_KEYS_GITHUB_ACTIONS.md` | Index/pointer to the canonical operating or signing record; not a duplicate ruleset. |
| `docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/CONTRACT_VALIDATION_PLAN.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/PLUGIN_CAPABILITY_CATALOGUE.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/PLUGIN_HOST_CONTRACT.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/PLUGIN_PACKAGE_SPECIFICATION.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/PLUGIN_PROTOCOL.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/PUBLISHER_TRUST_AND_UPDATE_SECURITY.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/README.md` | Canonical project entry point / product roadmap. |
| `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |
| `docs/contracts/ZIP_PARSER_CANDIDATE_AND_STRICT_PROFILE.md` | Retain as canonical plans, architecture decisions, evidence records or index pointers. Historical proposals are explicitly marked superseded where they conflict with accepted decisions. |

## 3. Confirmed preservation decisions

- **Browser source:** retain the cumulative recovery implementation; selectively port only bare host:port support from the older resolver branch. Keep the newer recovery resolver, navigation policy, UI/session implementation and instrumentation test.
- **Android workflows:** retain the explicit manual build gate, JVM-only tests, contract validation and manual metadata probe. Do not select the original push-triggered unguarded build or the hard-KVM-only variant. Keep the two release-oriented workflows on their original branch as reference-only material.
- **Plugin contract:** retain all schemas, fixtures, validators, generator and Java structural probe. The 44-case strict-profile run is evidence for draft/reference consistency only; it does not implement production extraction, signature trust or plugin runtime.
- **Engine research:** retain the read-only metadata probe and evaluation. No GeckoView/other engine dependency was added to the app.
- **Governance:** retain one canonical Work Menu/Operating Contract. The development-button and signing-key architecture files are indexes/pointers, not duplicate button or secret rules.
- **Repository split:** SYNTAX owns the host contract, schemas, fixtures and SDK. The separate plugin source repository is selected only in accepted Goal -0.5 after audit; `PeareMichael/-Adim-diagnostics-plugin` remains an unselected candidate.
- **Historical proposals:** preserve them as dated records and mark superseded assumptions clearly rather than silently deleting provenance.

## 4. Duplicate and deletion decision

No deletion was made. The review found older competing proposals and workflow variants, but they contain provenance or reference value and are preserved on their original branches. In the consolidated branch, duplicate behaviour is reduced through canonical index/pointer documents rather than removing the underlying history.

A later cleanup may remove a file only if its content is proven fully duplicated, its references are migrated, it has no unique evidence or future use, and the user-approved Goal -1 scope clearly covers that removal. Branches, PRs, commits and history are not candidates for deletion or rewriting.

## 5. Exact verification boundary

- Browser JVM tests on exact checkpoint `dd96ecb31c21f5d82f27ef62e01879f53fce8334`: 34/34 passed (26 resolver, 8 navigation); JUnit artifact `17814347360` inspected.
- Contract/reference validation on the same checkpoint: 82 Python checks, four schemas, 10 positive/3 negative Ajv fixtures, 44 deterministic ZIP vectors, 28 exact-code structural rejections and 16 package-stage rejects.
- No APK was built from Goal -1. The historical APK build on the earlier implementation branch completed assembly/verification but failed API 35 instrumentation; see the workflow-history audit.


## 6. Superseding final inventory addendum — 25 December 2026

The earlier 89-path comparison and 90th-path self-reference above are historical counts. The latest GitHub PR #10 file listing and `main...goal-minus-1/project-consolidation` comparison at reviewed head `96caadf6a1f1dccd239851e23a89865b757dbb98` report **91 changed paths**, all additions or modifications, with **zero removed paths**. The PR records 139 commits (+9,162/-171). The matrix itself is one of the 91 paths.

The additional non-matrix path not listed in the original 89-row inventory is:

| File | Origin | Classification and disposition |
|---|---|---|
| `docs/contracts/VALIDATION_RESULTS_2026-12-24.md` | `validation/draft-2020-12` | Preserve as a historical initial 43-check contract-validation record. It is explicitly superseded for current status by `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md` and the later 82-check Goal -1 validation evidence. |

Accordingly, the non-self-referential disposition inventory is 90 paths: the original 89 plus this historical validation record. The matrix itself is the 91st changed path. No path was removed. The final handover and README link to the current evidence and preserve all earlier snapshots as history.


## 7. Live PR #10 file-inventory reconciliation — 25 December 2026

The live GitHub PR #10 files endpoint was read back at head `542ca15c40cde1d85e84ba5d616200a7a4049ea4` and returned **92 changed paths**. An exact filename comparison against the disposition table found 90 existing table entries; the two unlisted paths were the matrix itself (intentionally not self-listed) and the final handover document.

The final handover document is now explicitly classified:

| File | Origin | Classification and disposition |
|---|---|---|
| `docs/GOAL_MINUS_1_FINAL_HANDOVER_2026-12-25.md` | `goal-minus-1/project-consolidation` | Recovery/continuity handover. Preserve as a governance and evidence record; its earlier completion wording is superseded by the current Goal -1 status correction while final audit and owner acceptance remain open. |

The disposition table therefore contains 91 non-self paths. The matrix itself is the 92nd changed path. The live PR reports zero removed paths; no file, branch, PR or history was deleted.

## 8. Additional adopted file and live PR inventory — 25 December 2026

The .gitattributes file was adopted from the preserved operating-contract branch after comparing the 28 changed paths. It defines * text=auto, forces gradlew to LF, gradlew.bat to CRLF and treats *.jar as binary. The wrapper scripts and JAR were already byte-identical across the compared branches; this adds checkout policy, not a build dependency.

| File | Origin | Classification and disposition |
|---|---|---|
| .gitattributes | docs/consolidated-syntax-operating-contract | Cross-platform text/binary and line-ending attributes. Adopted into Goal -1. |

The live PR now contains 93 changed paths: 92 non-self paths classified in the matrix and the matrix itself as path 93. This supersedes the earlier 92-path snapshot in §7.

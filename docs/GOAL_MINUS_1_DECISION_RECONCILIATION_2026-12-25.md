# SYNTAX Goal -1 — Decision and Documentation Reconciliation (Initial)

**Snapshot:** 2026-12-25  
**Working branch:** `goal-minus-1/project-consolidation`  
**Status:** Initial reconciliation register; decisions below are working resolutions for consolidation, not permission to perform approval-gated operations.

## 1. Authority order

Use this order when sources conflict:
1. Latest explicit user decision and accepted project scope.
2. Current Goal -1 work order and accepted Goal 0 definition.
3. Current master roadmap and master decision register after reconciliation.
4. Current architecture/contract documents, with their draft/accepted status respected.
5. Older action plans, checkpoints and branch-specific notes.
6. Implementation state and test evidence, which show what exists but do not by themselves change product requirements.
7. Assistant proposals and experiments, which remain proposals unless adopted.

Preserve older records and provenance. Mark superseded text rather than silently rewriting historical evidence.

## 2. Conflicts and working resolutions

### R-01 — Browser engine for Goal 0 versus full browser engine selection
**Conflicting sources:**
- `docs/USER_DECISIONS/MASTER_DECISIONS_2026-12-24.md` says compare WebView and GeckoView and select after comparative testing.
- `docs/architecture/ANDROID_ENGINE_AND_PLUGIN_RUNTIME_DECISION.md` says no engine is finally selected.
- `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` records Android System WebView as the preferred first engine behind a small adapter.
- Existing Android browser source uses WebView.

**Working resolution:** Goal 0 uses Android System WebView as the initial engine behind a small replaceable internal engine boundary. This is the practical minimum foundation and aligns with the user's later accepted Goal 0 direction. Do not interpret it as a final full-browser engine decision or implement dual engines. Retain the WebView/GeckoView comparative evaluation for the later complete-browser decision if the evidence or requirements justify reconsideration.

**Required doc action:** Update the authoritative roadmap/architecture decision to distinguish the Goal 0 implementation choice from the later full-browser evaluation. Mark the old blanket "no engine selected" wording as superseded for Goal 0 only.

### R-02 — Android minimum API
**Conflicting sources:**
- Architecture documents say the final minimum Android API is not selected and API 26 is only a candidate test point.
- The current prototype's Gradle config sets `minSdk 26`.

**Working resolution:** Treat API 26 as the current prototype's build setting, not a verified support guarantee or final product minimum. Do not lower or raise it without dependency/device evidence. Final support floor requires compatibility tests across the selected engine and dependencies, with API 35 physical-device acceptance.

### R-03 — Plugin identifiers
**Conflicting sources:**
- `docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md` calls `com.pearemichael.syntax.universaldiagnostics` a provisional ID.
- `docs/architecture/BROWSER_PRODUCT_DEFAULTS.md` and the action plan use `com.pearemichael.syntax.plugins.universal-diagnostics` and `com.pearemichael.syntax.plugins.sandbox-self-test`.

**Working resolution:** Use the namespaced pair from the product defaults/action plan as the canonical planned IDs:
- `com.pearemichael.syntax.plugins.universal-diagnostics`
- `com.pearemichael.syntax.plugins.sandbox-self-test`

Treat `com.pearemichael.syntax.universaldiagnostics` as an earlier provisional proposal, not an implemented identity. No plugin packages or publisher keys exist as a result of this resolution.

### R-04 — Plugin source repository layout
**Conflicting sources:**
- The master roadmap says the complete reference plugin/template is developed in a separate plugin repository.
- The product defaults and reference-plugin architecture use the existing SYNTAX monorepo, with independent plugin package boundaries and release tags.

**Updated working resolution:** Keep the browser host, authoritative host contract, schemas, fixtures, SDK/interface definitions and shared validation tools in the SYNTAX repository. The user subsequently accepted Goal -0.5, which requires a separate repository for the parallel reference-plugin implementation workstream. The specific repository remains unselected until the Goal -0.5 source audit and compatibility review. Each plugin remains independently packaged, versioned, tested, installed, updated and removable.

**Required doc action:** Reconcile older monorepo-only architecture wording with the accepted Goal -0.5 two-repository plan. Keep host contract and shared SDK/validation authoritative in SYNTAX; select the separate plugin source repository only after audit.

### R-05 — Home page versus search provider
**Conflicting sources:**
- `BROWSER_PRODUCT_DEFAULTS.md` specifies a local SYNTAX new-tab/home page and DuckDuckGo as the configurable default search provider.
- Current `BrowserAddressResolver.java` uses DuckDuckGo itself as `HOME_URL`.

**Working resolution:** Local SYNTAX new-tab/home page is the intended product default; DuckDuckGo is the default search provider only. The existing remote DuckDuckGo home URL is a prototype shortcut and should be replaced when the home/new-tab surface is implemented. This is a product-default/code mismatch, not grounds to discard the resolver's search logic.

### R-06 — Browser settings and session persistence
**Conflicting sources:**
- Product defaults require configurable search provider and local preferences/session behaviour.
- Current `MainActivity.java` saves WebView state in Activity instance state but has no durable preferences store or settings screen.

**Working resolution:** Treat the current browser as lacking Goal 0 settings persistence. WebView instance-state restoration is not a substitute for persistent settings. Add a small native settings surface and durable local preferences as part of Goal 0 implementation after consolidation.

### R-07 — Browser update path
**Conflicting sources:**
- `UPDATE_SYSTEM.md` and architecture docs define a detailed GitHub update design.
- The inspected Android source tree contains no updater/discovery/download/integrity/package identity/installer-handoff implementation.

**Working resolution:** The update system is design/specification only. Do not mark it implemented. Goal 0 requires a working end-to-end GitHub update path with package identity and integrity checks followed by Android installer handoff and user confirmation. The browser APK signing key remains distinct from plugin publisher identity.

### R-08 — Universal Diagnostics scope and timing
**Conflicting sources:**
- Earlier architecture describes Universal Diagnostics as the first independently installable reference plugin.
- Goal 0 is now the minimum usable browser foundation and must not be delayed by a premature full plugin runtime.

**Working resolution:** During Goal 0, build only the internal diagnostics/test foundation needed to verify the browser and update system. After the browser host and plugin runtime are ready, implement Universal Diagnostics as the first independently installable plugin. Preserve its host-generated, read-only, privacy-filtered report design.

### R-09 — Validation suite count
**Conflicting sources:**
- The opening summary of `VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md` says the Python reference suite passed 48 checks.
- Its detailed results section says 80 checks passed.
- `FIRST_TWO_GOALS_ACTION_PLAN.md` records the earlier 48-check checkpoint.

**Working resolution:** Do not select either number as the final count until the exact successful workflow run's step output and tested commit are inspected. Preserve both as historical checkpoints if they refer to different suite revisions. The latest detailed report claims 80; mark that as reported, not independently reconciled.

### R-10 — Hostile ZIP corpus status
**Conflicting sources:**
- `CONTRACT_VALIDATION_PLAN.md` contains stale wording that the 42-case binary corpus has not yet been generated.
- Later validation results and workflow evidence say all 42 indexed cases were generated twice with matching hashes and checked by reference probes.

**Working resolution:** The old sentence is stale. Update the plan to state that the 42-case corpus was generated transiently in CI and not committed or persisted; distinguish generated test archives from production package parser/extractor implementation.

### R-11 — Browser build workflow approval
**Conflicting sources:**
- Initial PR #1 debug workflow triggers on push to the implementation branch and has no job approval condition.
- PR #3/#7 add explicit workflow-dispatch approval conditions.
- Later release workflows are manually dispatched with explicit approval choices.

**Working resolution:** The final canonical workflow must not run APK build steps on push or pull request. APK build must be explicitly approved for the exact run. Keep signing approval separate. Do not dispatch any workflow during Goal -1 inventory/reconciliation.

### R-12 — Main branch as source of truth
**Conflicting sources:**
- Current `main` is the default branch and has the contract/fixture/docs foundation.
- The Android browser app, Gradle project, tests and build workflows are on unmerged branches.
- Plugin/architecture validation tools and architecture docs are on a different branch family.

**Working resolution:** `main` is the repository's default branch, not a complete product baseline. The Goal -1 working branch remains an isolated consolidation branch. Select a canonical integration baseline only after combining and verifying the best browser, contract, architecture, testing and governance contributions. Do not merge existing draft PRs as a shortcut.

## 3. Known implementation versus design

| Capability | Current status after source review |
|---|---|
| Native Android Activity and WebView | Prototype source exists on unmerged branch |
| Address/search resolver | Implemented with focused tests |
| HTTPS navigation policy | Implemented and wired into WebViewClient |
| Basic back/forward/reload/home | Implemented in prototype |
| WebView session state | Activity-instance state only; not durable settings |
| Persistent settings UI/store | Not found in inspected app source |
| Browser update discovery/download/verification/installer handoff | Design only; no app implementation found |
| Plugin host/runtime/broker | Not found in inspected app source |
| Plugin manifest/schema/contract/fixtures | Present on contract branch |
| Plugin validators and hostile ZIP reference probes | Present; CI validation evidence exists |
| Production plugin package admission/extraction | Not implemented/proven |
| Publisher trust/signature verification/key lifecycle | Design only; real publisher key not created/enrolled |
| Universal Diagnostics report | Specification and fixtures only; no host UI/plugin implementation |
| Second plugin/template/generator | Design only; no production package implementation |

## 4. Follow-up documentation work

1. Apply the resolutions above to the consolidated roadmap and relevant architecture docs.
2. Preserve prior versions/branch SHAs in the decision register.
3. Ensure the Goal 0 requirements are mapped to actual code and tests.
4. Reconcile contract validation counts from the exact workflow run.
5. Reconcile stale corpus wording and other historical checkpoints.
6. Mark every design/specification as draft or accepted explicitly; do not convert proposals into accepted user decisions without evidence.
7. Read back every updated file and record commit/blob identifiers.

## 5. Safety

This is a reconciliation record, not an authorization to create publisher keys, sign, build APKs, publish, deploy, merge, delete branches or rewrite history. No code, workflows or secrets were changed by this decision analysis.


### R-13 — Development signing status versus stale setup documentation
**Conflicting sources:**
- `docs/DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md` still marks keystore generation and secret verification as incomplete.
- The verified read-only Actions run `51682328730`, exact commit `a2048666622faca350bfbce7822745f835f12553`, completed successfully. Its job `159760552258` validated required secret presence/formats, Android PKCS12 private-key validity and Ed25519 key parsing/public-key match.

**Working resolution:** The development signing identity provisioning/verification task is complete. Do not ask the user to recreate or re-enter the development secrets. This evidence does not mean an APK has been signed or built. Keep signing operations separately approval-gated. Update setup/checklist documentation to mark the successful read-only validation and retain exact run/commit provenance. Do not copy any secret values into GitHub documentation.

### R-14 — Development identities versus production release/publisher trust
**Conflicting sources:**
- Development signing records refer to the user-created development Android keystore and development Ed25519 identity.
- `SIGNING_AND_KEY_CUSTODY.md` and `PUBLISHER_TRUST_AND_UPDATE_SECURITY.md` describe production release signing and publisher trust/key lifecycle.

**Working resolution:** Keep the identities and purposes distinct. The development Android key and development publisher key have passed read-only validation; they have not thereby been used to sign an APK or plugin. Production release-key custody, production publisher enrolment/trust, rotation/revocation and anti-rollback remain design/approval-gated work. Do not infer production readiness from development secret verification.


## 6. Evidence-backed resolution of validation count and corpus status

The successful contract workflow job log for run `51658834316`, job `159682779451`, was inspected directly:
- Python semantic/reference validation emitted `RESULT: PASS (80 checks)`.
- The same run generated **42 deterministic hostile ZIP vectors**, each generated twice and hash-compared.
- Package-stage reference validation rejected 16 cases; streaming-stage reference validation rejected 2.
- The workflow's overall job completed successfully.

**Resolved count:** 80 checks is the result for the tested run/commit `d2542e10716155457e422857b5708d22e3871903`. The 48-check count in the earlier action-plan checkpoint and validation-report opening summary is an earlier/stale count. Update the validation report summary to 80 while preserving the historical 48-check checkpoint as superseded. This remains reference validation only; the log explicitly says signature verification is stubbed and no production ZIP parser, production trust, broker or Android runtime is proven.

**Resolved corpus wording:** the 42-case binary corpus is generated transiently during CI, twice with matching hashes; it is not a committed persistent binary corpus. The old sentence "actual binary corpus has not yet been generated" is stale and must be replaced with this accurate status.


### R-15 — Goal 0 core foundation versus older complete-browser scope
**Conflicting sources:**
- The owner-approved Goal 0 section in the master roadmap and first-two-goals action plan defines a deliberately small first installable app: working browser engine, basic UI, address/search and navigation, persistent basic settings, GitHub update discovery/delivery, and extensible architecture.
- Older engine and development-rule documents describe a complete everyday browser with tabs, bookmarks, history, downloads, private sessions, advanced permissions and a full plugin platform as the first implementation target.
- `BROWSER_PRODUCT_DEFAULTS.md` is explicitly labelled assistant-selected routine defaults for the larger first-two-goals product, not an owner-approved Goal 0 acceptance list.

**Working resolution:** Goal 0 is the minimum usable core foundation, not the complete everyday browser. Keep advanced tabs/bookmarks/history/download manager/private browsing/site-permission UI and full plugin platform outside Goal 0 unless they are essential to the core browser/update acceptance or the user changes scope. Preserve those designs as later product goals. Do not expand Goal 0 to match older broad-browser documents.

### R-16 — Canonical Work Menu and development operating rules
**Conflicting sources:**
- `SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md` defines the exact nine-control menu and button behaviours.
- `DEVELOPMENT_BUTTONS_AND_CODE_QUALITY.md` is intentionally only an index.
- Older development-rule and reference-plugin documents repeat legacy button behaviour and the earlier monorepo-only plugin-source assumption.

**Working resolution:** The Work Menu and Operating Contract is the single source for ChatGPT-facing controls and behaviour. Preserve exactly nine controls and their order; AUTO SUGGEST is a recommendation-only helper, not a tenth permanent menu button. Keep the index as an index; do not duplicate button definitions. Update development rules to reflect Goal -1 → accepted Goal -0.5 → Goal 0 and the approved repository boundary: SYNTAX owns the host contract/SDK; the reference plugin source lives in a separate repository selected after the Goal -0.5 audit.

### R-17 — Readiness gates versus Goal 0
**Conflicting sources:**
- The 24 December implementation-readiness gate places full browser-engine comparison and plugin runtime/trust/package gates before substantial implementation.
- The 25 December owner-approved Goal 0 deliberately permits the minimum browser core and update foundation before the complete plugin platform.

**Working resolution:** After Goal -1 consolidation, complete the accepted Goal -0.5 two-device/repository plan. Then proceed with Goal 0 browser-core implementation without implementing a plugin runtime or accepting draft plugin contracts. Retain plugin runtime, publisher trust and production package-admission gates before third-party plugin execution. The browser-only Goal 0 path must not claim those plugin gates are closed.

### R-18 — Historical development-key recovery instructions
The roadmap contains earlier recovery notes that requested replacing a malformed secret and re-running verification. These notes describe the state before successful run `51682328730`. They are historical only and superseded by the verified development-identity status correction. Never repeat the old secret-replacement instruction or ask for values already verified.


### R-9 latest evidence update — 25 December 2026

The 80-check result for run 51658834316 was correct for that earlier runner/snapshot. A newer Goal -1 validation run [51695506772](https://github.com/PeareMichael/Syntax/actions/runs/51695506772), job `159804077345`, now reports **82 Python checks passed**, four schemas passed, 10 positive/3 negative Ajv fixtures passed, and the 42-vector ZIP/package reference checks passed. The new run includes the diagnostics lifecycle capability parity correction. Use run 51695506772 as the latest evidence; preserve the earlier 80-check record as history.


## 3. Architecture and decision branch pairwise provenance — 2026-12-25 01:05 UTC

The following direct comparisons were performed between the remaining architecture/readiness/decision branches:

| Base | Compared branch | Status | Ahead | Behind | Changed paths |
|---|---|---:|---:|---:|---:|
| `architecture/engine-evaluation` | `architecture/readiness-decisions` | diverged | 5 | 6 | 2 |
| `architecture/engine-evaluation` | `architecture/update-signing-trust` | diverged | 7 | 6 | 3 |
| `architecture/readiness-decisions` | `improvements/readiness-and-contract-reconciliation` | diverged | 10 | 5 | 5 |
| `architecture/update-signing-trust` | `docs/development-signing-scope-clarification` | diverged | 2 | 1 | 2 |
| `docs/consolidated-syntax-operating-contract` | `improvements/readiness-and-contract-reconciliation` | behind | 0 | 43 | 0 |
| `goals/syntax-core-foundation` | `recovery/development-identities-verified` | diverged | 1 | 2 | 1 |

### Unique material and disposition

- `architecture/readiness-decisions` adds `docs/architecture/ANDROID_ENGINE_AND_PLUGIN_RUNTIME_DECISION.md` and extends `FIRST_TWO_GOALS_ACTION_PLAN.md`. Preserve the engine/runtime decision history; its current authority must be reconciled with the Goal -1 owner-decision register and the current product-defaults record.
- `architecture/update-signing-trust` adds `BROWSER_UPDATE_SIGNING_AND_TRUST_DECISION.md` and `DEVELOPMENT_SIGNING_KEYS_GITHUB_ACTIONS.md`, and updates the action plan. Preserve both as distinct trust domains: browser update signing and development APK signing are not publisher identity/signing.
- `docs/development-signing-scope-clarification` is a follow-up with two unique commits and modifications to the two signing architecture documents. Preserve its explicit clarification and reconcile it with the latest owner-approved signing boundaries; do not copy old key setup instructions blindly.
- `improvements/readiness-and-contract-reconciliation` adds the development button/code-quality guide and implementation-readiness gate, and updates development rules, action plan and contracts index. The operating-contract branch is an ancestor in this comparison; retain the canonical operating contract and the later readiness additions as complementary records, not competing button specifications.
- `recovery/development-identities-verified` and `goals/syntax-core-foundation` have divergent histories; the identity branch contributes a master-roadmap change. Preserve both as separate decision provenance and do not treat read-only key identity verification as an authorization to sign or build.
- The Goal -1 consolidated documents are the current reconciliation destination. Branch comparison alone does not make any source branch canonical or authorize branch deletion.

### Remaining limitations

These comparisons establish branch-level divergence and changed-path sets, not a complete per-commit patch review or decision chronology. Review the exact changed document versions, identify which explicit user decisions supersede earlier proposals, and map each accepted decision to the consolidated record before Goal -1 closure.


### R-20 — Latest exact-head verification and Goal -0.5 sequencing

The latest exact integrated Goal -1 head at this snapshot is `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`. JVM-only run [51701715881](https://github.com/PeareMichael/Syntax/actions/runs/51701715881), job `159824454905`, passed 34/34 tests (26 resolver, 8 navigation); artifact `17814848309` was read back. Contract/reference run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893), job `159824454939`, passed 82 Python checks, four schemas, 10 positive/3 negative fixtures, 44 ZIP vectors, 28 exact-code structural rejections and 16 package-stage rejects.

Goal -0.5 remains the accepted planning phase after Goal -1 and before Goal 0. The separate plugin repository `PeareMichael/-Adim-diagnostics-plugin` remains an unselected candidate pending audit; no changes to it are authorised during Goal -1.

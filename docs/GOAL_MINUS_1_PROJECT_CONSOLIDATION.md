# SYNTAX Goal -1 — Full Project Consolidation and Recovery

**Priority:** Highest; must be completed before Goal 0 product implementation resumes as the active priority.  
**Status:** Active — final contribution provenance, file-level disposition, evidence consistency and owner-acceptance review remain in progress on the isolated consolidation branch; PR #10 remains open/draft and unmerged.  
**Repository:** `PeareMichael/Syntax`  
**Baseline branch:** `main`  
**Baseline commit:** `56492efe1e150f915cd202d71f76d6836ec3c99b`  
**Working branch:** `goal-minus-1/project-consolidation`  
**Purpose:** Recover, preserve, understand, reconcile and improve all useful SYNTAX work into one authoritative, maintainable starting point. This is a consolidation—not a restart.

## 1. Accepted objective

SYNTAX has accumulated meaningful work across branches, pull requests, commits, source files, tests, workflows, architecture documents, plugin contracts, security designs, experiments and decisions. Goal -1 makes that entire body of work the subject of one deliberate recovery and consolidation effort.

The outcome must be one coherent, traceable project baseline and one authoritative plan. It must preserve valuable completed work and future-use material, identify what is actually implemented and proven, and remove duplication or unnecessary material only after its purpose and dependencies are understood.

**Preserve first. Understand second. Reconcile third. Review and improve fourth. Remove only after proof.**

Goal -0.5 — Engineering Readiness & Development Roadmap — follows Goal -1 and must be completed before Goal 0 implementation begins. It includes codebase stabilisation, a reproducible technical baseline, architecture assessment, a complete dependency-aware roadmap and coordinated two-device workstreams. Goal -1 does not replace, reduce or silently redefine Goal 0.

## 2. What is in scope

Audit the whole accessible SYNTAX project history and working surface, not only `main`:

- Every discoverable branch and its divergence from the baseline.
- All open, closed, draft, merged and abandoned pull requests, including review discussion and change history where accessible.
- Commit history, changed files, branch ancestry and unique work not present on `main`.
- All application source, resources, build configuration, dependencies and Android manifests.
- Unit, integration, instrumentation, device, contract, security, hostile-input and regression tests.
- GitHub Actions workflows, scripts, fixtures, artifacts and execution results.
- Product roadmaps, architecture, interface/API contracts, plugin manifests, schemas and compatibility rules.
- Browser, navigation, settings, downloads, updater, package handling, plugin host, diagnostics and recovery work.
- Signing/update identity configuration and validation evidence, without exposing or copying secret values.
- Experiments, prototypes, parser evaluations, generated corpora, test harnesses and disposable probes.
- Decisions, accepted requirements, constraints, approvals, known limitations and future plans.
- Relevant lessons and reusable concepts from EXTENZA, while keeping SYNTAX independent and not blindly copying unstable EXTENZA implementation.

Do not assume that a branch is redundant because it is old, that a PR is useless because it is draft, or that a document is authoritative because it is on `main`. Establish evidence and provenance.

## 3. Required work sequence

### G-1.1 — Freeze the recovery baseline and build the inventory

1. Record the exact starting commit, default branch, repository permissions and current branch/PR/workflow state.
2. Enumerate all accessible branches, including pagination; record each head SHA and relationship to the baseline.
3. Enumerate all PRs and their base/head branches, exact head commits, state, draft/merge status, changed files, review status and unique contribution.
4. Map commit histories and unique file changes so branch-only work is not missed.
5. Inventory all source, tests, build files, workflows, docs, schemas, fixtures, scripts and artifacts.
6. Record workflow run IDs, tested commit SHAs, job outcomes and artifact availability.
7. Preserve the raw inventory and evidence references in the repository.

**Exit evidence:** A dated inventory with complete/partial coverage stated explicitly, exact refs and commit IDs, and no claim that an unsearched area was audited.

### G-1.2 — Classify and trace every material contribution

Classify each material item using these states:

- **Verified working:** exact code and successful relevant test/build/device evidence.
- **Implemented, not yet verified:** code exists; required evidence is missing.
- **Partially implemented:** useful working subset with named gaps.
- **Specification/design:** useful plan or contract, not production implementation.
- **Experiment/probe:** informative but not production-ready.
- **Future-use asset:** useful reusable code, tests, fixtures, decisions or research not required immediately.
- **Duplicate candidate:** appears to overlap another item; dependency and unique-value review required.
- **Obsolete candidate:** superseded or invalidated by a recorded decision and evidence.
- **Unknown/unverified:** provenance, behaviour or status not yet established.

For every source/test/document contribution, record its originating branch/commit/path, current equivalent (if any), dependencies, test evidence, limitations and intended disposition. Separate code presence from runtime proof. Separate test-harness success from production implementation. Separate design from accepted policy.

### G-1.3 — Reconcile decisions and create the single source of truth

1. Recover all user-approved requirements, product decisions, constraints and explicit approval boundaries.
2. Resolve conflicting documents and stale statements against the latest explicit user decisions and verified evidence.
3. Produce one authoritative master roadmap and a concise project operating/change-control standard.
4. Maintain a decision register with decision, rationale, date, evidence, status and superseded records.
5. Maintain a requirement-to-code-to-test-to-evidence traceability map.
6. Clearly label draft proposals, unaccepted contracts, assumptions and unresolved questions.
7. Preserve historical documents as historical records where their context is useful; do not silently rewrite history.

The consolidated plan must preserve Goal 0 and the longer-term independently installable plugin platform, Universal Diagnostics, reusable plugin template, second-plugin compatibility proof, browser/plugin updater separation, and other accepted future capabilities.

### G-1.4 — Select the best implementation baseline

1. Compare competing implementations by correctness, completeness, maintainability, Android compatibility, dependencies, test evidence and alignment with accepted requirements.
2. Prefer proven useful code over a clean-looking rewrite.
3. Reconcile unique work from multiple branches without losing provenance.
4. Preserve alternative implementations and experiments in a clearly labelled archive/reference area when they may be useful later.
5. Establish one canonical integration branch and a clearly identified set of authoritative source paths.
6. Ensure each retained production component has a clear owner/module boundary and test strategy.
7. Do not merge PRs or rewrite branch history as part of this step without explicit approval.

### G-1.5 — Review, clean and optimise

After the inventory and baseline selection:
- Review code for correctness, duplication, dead paths, inconsistent interfaces, unnecessary complexity, dependency risk and maintainability.
- Review tests for missing coverage, false positives, flaky assumptions, duplicated fixtures and tests that do not exercise production code.
- Review workflows for accidental build/sign/release/deploy behaviour and unnecessary execution cost.
- Review documentation for contradictions, stale instructions and duplicated sources of truth.
- Improve code in small, reviewable, behaviour-preserving changes.
- Add or adjust tests before changing behaviour.
- Run the narrowest relevant tests, then broader regression tests, against the exact resulting commit.
- Record all changes, evidence, limitations and remaining risks.

Do not optimise by deleting features, reducing tests or weakening validation merely to simplify the repository.

### G-1.6 — Remove confirmed duplication and unnecessary material

Deletion is the final, evidence-led step—not an early cleanup technique.

Before any removal, document:
- Exact path/branch/PR/record affected.
- Why it is genuinely redundant, obsolete or unnecessary.
- Which canonical item replaces it.
- Whether any unique code, test vector, rationale, provenance or future value would be lost.
- How the replacement and its tests were verified.

Keep useful future-use assets even if they are not needed for Goal 0. Prefer marking material superseded or moving it to a clearly named archive/reference location over irreversible deletion when its future value is uncertain.

**Explicit approval required:** deleting remote branches, closing PRs, rewriting history, force-pushing, deleting unique source/test assets, or any other irreversible/destructive repository action. Goal -1 does not itself grant those permissions.

### G-1.7 — Establish and verify the new starting point

Deliver:
1. One consolidated master roadmap.
2. One canonical code/integration baseline and branch strategy.
3. One project inventory and contribution disposition register.
4. One decision/approval register.
5. One requirements-to-implementation-to-test evidence map.
6. A clean, reviewed, optimised source tree with useful future assets retained.
7. Reproducible test instructions and exact evidence from the consolidated commit.
8. A list of remaining gaps, known limitations and the next Goal -0.5 planning tasks and Goal 0 prerequisites in priority order.
9. A recovery note sufficient for a future chat/session to resume without repeating the audit.
10. A hand-off into Goal -0.5 with the verified repository baseline, unresolved interface decisions and explicit boundary that the separate plugin repository remains untouched until Goal -1 is accepted.

Read back every authoritative GitHub change and record exact branch, commit SHA, file path and blob SHA. No work is complete merely because a file was written or a workflow was configured.

The latest branch-head, PR-state and direct comparison snapshot is recorded in [Goal -1 Repository Reconciliation Update](GOAL_MINUS_1_REPOSITORY_RECONCILIATION_UPDATE_2026-12-25.md). The latest exact-head CI evidence is recorded in [Goal -1 Verification Checkpoint](GOAL_MINUS_1_VERIFICATION_CHECKPOINT_2026-12-25.md); it supersedes the earlier pending/failing validation snapshot for the tested head without erasing that history. The all-PR history, review, comment and event snapshot is recorded in [Goal -1 Pull Request History Audit](GOAL_MINUS_1_PULL_REQUEST_HISTORY_AUDIT_2026-12-25.md). The contract/validation branch comparison is recorded in [Goal -1 Contract Branch Provenance](GOAL_MINUS_1_CONTRACT_BRANCH_PROVENANCE_2026-12-25.md). It refreshes the initial inventory but explicitly leaves pairwise sibling-branch provenance and contribution-by-contribution disposition open.

## 4. Initial repository evidence already identified

This is an initial evidence index, not a claim that the full audit is complete. Recheck every ref before using it for integration.

### Known branch families and work areas

The initial scan identified branches covering:
- Android browser foundation and browser P1 hardening/test recovery.
- Address-bar host/port handling and Android API 35 WebView smoke testing.
- Browser session-restore test access.
- Readiness and engine evaluation.
- Plugin contract and diagnostics report specification.
- Draft 0.2.0 schemas, fixtures, semantic validation and RFC 8785/JCS.
- Hostile ZIP corpus generation and parser candidate/strict package profile.
- Publisher trust, signing and update-flow architecture.
- Development identity validation and APK CI manual-build gates.
- Goal and operating-contract documentation.

Initial named refs observed include `implementation/android-browser-foundation`, `improvements/browser-p1-hardening`, `recovery/browser-p1-test-and-build-gates`, `fix/api35-webview-main-thread-smoke-test`, `fix/browser-session-restore-test-access`, `fix/address-bar-host-port`, `architecture/engine-evaluation`, `architecture/readiness-decisions`, `architecture/update-signing-trust`, `contract/diagnostics-report-v1`, `fix/zip-probe-maven-invocation`, `improvements/readiness-and-contract-reconciliation`, `goals/syntax-core-foundation`, `safety/manual-approval-for-apk-ci`, `validation/api35-fix-manual-build-gate`, `validation/draft-2020-12`, `recovery/development-identities-verified`, and `goal-minus-1/project-consolidation`.

### Known pull requests

An initial scan found PRs #1 through #9, including browser foundation, browser hardening, diagnostics/contract work, readiness reconciliation, development identity validation and Goal 0 documentation. Their current state, diffs, reviews and unique contributions must be captured in the complete inventory before any integration or closure decision.

### Evidence already recorded (must be independently rechecked)

- Browser address resolver/navigation policy: 24/24 focused local JVM assertions passed on a recorded recovery branch. This was not a Gradle/JUnit, Android instrumentation, emulator or physical-device test.
- Draft plugin contract validation: recorded workflow evidence reports four schemas passing two Draft 2020-12 validators, 80 Python reference checks, independent Ajv checks, Python/Node JCS agreement, 42 reproducible hostile ZIP vectors, and structural/package-stage reference probes. This does not establish a production package parser, broker, publisher-trust implementation, plugin runtime, Android device behaviour or production security.
- Development identities: workflow run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730) previously passed validation of configured development secrets and key material without exposing values. This is not an APK build or signing operation.
- Draft Universal Diagnostics report specification exists. It defines a user-initiated, read-only, privacy-filtered host-generated report; it is a specification, not an implemented plugin or full-system test runner.
- Browser updater and plugin updater architecture documents exist. A design is not a working updater.
- Android build and signing workflows exist in draft/working branches. Their existence does not prove a successful APK build, installation or release.

## 5. Universal Diagnostics relationship

Universal Diagnostics remains an important future plugin and should ultimately be the unified SYNTAX diagnostics/test interface. During Goal -1, inventory and preserve its existing report specification, contracts, fixtures and validation harnesses.

For Goal 0, use only the smallest practical internal test/diagnostics capability needed to verify browser, settings and updater development. Do not block the browser foundation on implementing the independent plugin runtime.

When the plugin host exists, evolve Universal Diagnostics into the independent plugin that discovers and runs supported on-device checks and presents available CI/development-tool results. Clearly distinguish on-device tests from Gradle, emulator, repository and GitHub Actions tests. Report pass/fail/skipped/blocked with evidence; never convert unavailable or skipped tests into passes.

## 6. Governance and safety boundaries

- One priority at a time: Goal -1 first; accepted Goal -0.5 planning follows its verified exit; Goal 0 follows Goal -0.5.
- Preserve working code and provenance. Make small controlled changes and test exact commits.
- Maintain one authoritative roadmap and traceable project records.
- No unverified claims of code completion, tests, builds, device support or saved changes.
- No merge without explicit user approval.
- No APK build or rerun without the user's exact approval of the build plan.
- No signing/key creation, replacement, export, restoration, rotation or custody change without explicit approval.
- No public release, publication, deployment, spending, credential exposure, sensitive permission change, destructive action or material security/privacy trade-off without the required explicit approval.
- Android installer handoff always requires Android's user confirmation.
- Do not expose secret values. Do not copy secrets into repository documentation or test fixtures.
- Routine inspection, read-only retrieval, reversible documentation and safe tests may proceed autonomously.
- If an action crosses an approval boundary, stop at that boundary and present the exact action and consequences.

## 7. Goal -1 completion gate

Goal -1 is complete only when:
- Repository branches, PRs, commits, source, tests, workflows, docs and material project records have been inventoried to a clearly stated coverage level.
- Every material contribution has a recorded classification and disposition.
- Unique valuable work and future-use assets are retained or deliberately superseded with traceability.
- Conflicts have been reconciled into one accepted roadmap, decision register and operating standard.
- One canonical implementation baseline and integration strategy are established.
- Code, tests, docs and workflows have been reviewed and safely improved where justified.
- Confirmed duplicates/unnecessary material have been handled without unapproved destructive changes.
- Relevant regression checks pass on the exact consolidation commit, with all gaps and unrun checks disclosed.
- The new starting point is read-back verified and the next Goal -0.5 planning handover is explicit.

**Goal -1 exit does not require an APK build, signing, merge, public release or deployment.** Those remain separately gated.

## 8. Immediate next action

Continue G-1.1/G-1.2: complete unique commit provenance and contribution-by-contribution file disposition across every branch family. Branch/PR/workflow inventories and the main pairwise family comparisons are now captured; do not repeat them. Preserve original branches/PRs and do not merge or delete while completing the final source/document disposition.


## 9. Live Goal -1 evidence index — 25 December 2026

The following records are the current working evidence set. They are initial snapshots and do not by themselves close G-1.1:

- [Initial repository inventory](GOAL_MINUS_1_REPOSITORY_INVENTORY_2026-12-25.md) — 22 branches, 10 open draft PRs, exact branch heads, branch-to-main comparisons and initial workflow evidence.
- [Browser branch and CI reconciliation](GOAL_MINUS_1_BROWSER_BRANCH_RECONCILIATION_2026-12-25.md) — browser branch lineage, unique follow-up changes, PR findings and exact job-step results.
- [Android browser source audit](GOAL_MINUS_1_ANDROID_BROWSER_SOURCE_AUDIT_2026-12-25.md) — exact source blobs, tests, project configuration, implemented features and Goal 0 code gaps.
- [Decision and documentation reconciliation](GOAL_MINUS_1_DECISION_RECONCILIATION_2026-12-25.md) — current resolutions for conflicting engine, platform, plugin ID, update, diagnostics, signing and validation records.
- [Plugin contract and validation audit](GOAL_MINUS_1_PLUGIN_CONTRACT_AUDIT_2026-12-25.md) — schemas, fixtures, Python/Ajv validators, ZIP generator/probe, exact 82-check evidence and unresolved contract inconsistencies.
- [Consolidated repository README](../README.md) — single starting point for project status, roadmap, source candidates and approval boundaries.
- [Canonical Work Menu and Operating Contract](SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md) — exact nine-control layout and button behaviours.
- [Development signing status](DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md) — corrected read-only verification evidence; development secrets are already validated and must not be requested again.

**Current execution checkpoint:** All 21 non-main branch heads and 10 PRs have been inventoried; all ten PR review, inline-review-comment and issue-comment endpoints returned zero items. Three-page workflow history (220 runs at the recorded snapshot) has been classified. Principal browser, plugin, readiness and signing branch families have been compared pairwise; the Android source, plugin validators and workflows have been reviewed. Remaining G-1.1/G-1.2 work is unique commit provenance and complete contribution-by-contribution file disposition, plus final documentation consistency.



---

## Historical execution checkpoint — superseded by section 15

**Current consolidation branch:** `goal-minus-1/project-consolidation`  
**Current head at checkpoint:** `4731546cbc05bd9195de8e4f2ff3cddcc4c286a7`  
**Draft PR:** [#10](https://github.com/PeareMichael/Syntax/pull/10), open, not merged; 79 changed files across 89 commits.

### Completed and read-back verified
- Created the Goal -1 branch, work order, master-roadmap priority, owner-decision update and consolidated README.
- Consolidated the canonical nine-control Work Menu and reconciled older development/readiness documentation.
- Audited browser source, tests, Android manifest/Gradle configuration and competing workflow gates.
- Copied the reviewed Android browser Gradle project/source/tests into the Goal -1 branch; retained the original source branch.
- Transplanted only the bare host:port helper/tests from the older resolver branch, retaining hardened resolver behaviour.
- Replaced the unguarded browser workflow with the manually gated workflow candidate; added a separate JVM-only test workflow that does not assemble APKs.
- Imported the 0.2.0-draft plugin contract schemas, fixtures and reference validation tools; preserved the original contract branches.
- Corrected diagnostics lifecycle capability parity and added two positive event fixtures.
- Updated historical signing records and removed obsolete requests to recreate already-verified development secrets.

### Verified test evidence
- Contract validation: run [51696193081](https://github.com/PeareMichael/Syntax/actions/runs/51696193081) succeeded with 82 Python checks, four schemas, 10 positive/3 negative Ajv fixtures, 42 deterministic ZIP vectors, 26 structural rejections and 16 package-stage checks.
- Browser JVM unit tests: run [51696414123](https://github.com/PeareMichael/Syntax/actions/runs/51696414123), exact source commit `8110f55ca69a75270aed0fdc530072ac7c2e2e85`, passed 25 resolver + 8 navigation-policy tests (33/33).
- Neither workflow assembled an APK. No APK build, signing, emulator installation, release, merge or deployment occurred.

### Still open before Goal -1 can close
- Finish unique commit provenance and contribution-by-contribution file disposition across the historical branch families; branch/PR/workflow inventories and principal pairwise comparisons are already recorded.
- The draft resource ceilings and directory/data-descriptor conflicts are resolved and passed the 44-case reference suite; production parser/extraction and publisher trust remain future plugin-platform work, not Goal -1 deliverables.
- The active Android debug workflow is explicitly gated; the original unguarded and release-oriented variants remain preserved as reference-only source branches.
- Run the API 35 instrumentation test on the exact consolidated head only after a separate exact APK build/test plan is approved; no APK build was started from Goal -1.
- Complete final README/roadmap cross-link checks and a full read-back audit of every changed file.

Goal -1 remains **in progress**. After its exit criteria are satisfied, Goal -0.5 planning is next; Goal 0 implementation must wait until Goal -0.5 is complete. This checkpoint does not authorize a build or merge.


## 14. Evidence index

- [Repository inventory and branch/PR register](GOAL_MINUS_1_REPOSITORY_INVENTORY_2026-12-25.md)
- [File-by-file disposition matrix for the 89-path baseline](GOAL_MINUS_1_FILE_DISPOSITION_MATRIX_2026-12-25.md)
- [Repository reconciliation addendum](GOAL_MINUS_1_REPOSITORY_RECONCILIATION_UPDATE_2026-12-25.md)
- [Android browser source audit](GOAL_MINUS_1_ANDROID_BROWSER_SOURCE_AUDIT_2026-12-25.md)
- [Plugin contract and validation audit](GOAL_MINUS_1_PLUGIN_CONTRACT_AUDIT_2026-12-25.md)
- [GitHub Actions history and APK build evidence](GOAL_MINUS_1_WORKFLOW_HISTORY_AUDIT_2026-12-25.md)
- [Android implementation checkpoint](ANDROID_IMPLEMENTATION_CHECKPOINT.md)
- [First two goals action plan and Maven ZIP-probe provenance](FIRST_TWO_GOALS_ACTION_PLAN.md)
- [Browser engine and Android support evaluation](architecture/BROWSER_ENGINE_AND_ANDROID_SUPPORT_EVALUATION.md)
- [Accepted Goal -0.5 two-device parallel development plan](GOAL_MINUS_0_5_TWO_DEVICE_PARALLEL_DEVELOPMENT_PLAN.md)
- [Decision and documentation reconciliation](GOAL_MINUS_1_DECISION_RECONCILIATION_2026-12-25.md)

These records are evidence indexes and dated snapshots. The exact GitHub branch head, workflow run and commit are authoritative for any individual verification claim.


## 15. Latest execution checkpoint — 25 December 2026

**Active branch:** `goal-minus-1/project-consolidation`  
**Latest exact tested checkpoint:** `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`  
**Draft PR:** [#10](https://github.com/PeareMichael/Syntax/pull/10), open/draft, unmerged; 89 changed files, 134 commits.

### Plan and decisions already completed
1. Inventory all 22 branch heads and 10 PRs; compare all 21 non-main branches against `main`.
2. Inspect all PR reviews, inline comments and issue comments; none were present.
3. Enumerate the Actions history (220 distinct runs at the recorded snapshot), identify the latest APK build and inspect its artifact.
4. Compare browser, contract, readiness and signing branch families; select the recovery browser source, manual build gate and contract/reference harness.
5. Reconcile draft contract limits and ZIP rules; align the schema, package specification, Python reference and Java structural probe.
6. Preserve the engine metadata probe and its read-only findings; keep its workflow manual-dispatch only.
7. Consolidate the canonical README, roadmap, Work Menu/operating contract, evidence indexes and branch-family disposition.

### Latest exact verification
- JVM-only run [51700261455](https://github.com/PeareMichael/Syntax/actions/runs/51700261455), job `159819697165`, exact head `dd96ecb31c21f5d82f27ef62e01879f53fce8334`: **34/34 tests passed** (26 resolver, 8 navigation). JUnit artifact `17814347360` was downloaded and inspected. No APK assembly.
- Contract run [51700261477](https://github.com/PeareMichael/Syntax/actions/runs/51700261477), job `159819696859`, same runner head, pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`: 82 Python checks, four schemas, 10 positive/3 negative Ajv fixtures, 44 deterministic ZIP vectors, 28 exact-code structural rejections, 16 package-stage rejects including two streaming cases.
- Latest historical APK build [51682603387](https://github.com/PeareMichael/Syntax/actions/runs/51682603387): APK assembly and debug metadata/signature verification passed (100% APK build stage); API 35 emulator smoke test failed. No APK was built from the Goal -1 branch.

### Remaining Goal -1 work
- Complete unique commit provenance and file-by-file contribution disposition across the entire history, identifying duplicates, superseded variants and future-useful assets.
- Complete final consistency/read-back review of all consolidated documents and source files.
- Ensure the final README, master roadmap, Goal -1 work order and evidence register all point to the same exact baseline and next action.
- Produce the final Goal -1 handover and Goal -0.5 planning handover.

Goal -1 remains in progress. Goal -0.5 planning follows Goal -1; Goal 0 product implementation does not begin until both Goal -1 and Goal -0.5 are complete. No APK build, signing, merge, release, publication, deployment, branch deletion or history rewrite was performed during this consolidation.


## 6. Final closeout — 25 December 2026

Goal -1 is complete on `goal-minus-1/project-consolidation`. The consolidated baseline, inventory, branch/PR history, file disposition, decision reconciliation, test/workflow evidence and recovery handover are recorded in [the final consolidation handover](GOAL_MINUS_1_FINAL_HANDOVER_2026-12-25.md). The README now points to that handover as the project entry point.

Final reviewed content checkpoint: `96caadf6a1f1dccd239851e23a89865b757dbb98`. PR #10: 139 commits and 91 changed paths; 22 branches and 10 PRs preserved. Latest exact-head Actions runs: JVM-only run `51702265743` succeeded; contract validation run `51702265659` succeeded. No Goal -1 APK build, signing, merge, release, publication, deployment, branch deletion or history rewrite occurred.

The final handover states the remaining product/runtime limitations and the exact Goal -0.5 next phase. Goal -0.5 remains planning-only and must be completed before Goal 0 implementation. The isolated consolidation branch is the handover baseline; no merge to `main` is implied or authorised by this closeout.


## 9. Final Goal -1 closeout addendum — 25 December 2026

The final branch/PR reconciliation and handover supersede the earlier open-audit wording in sections 7–8. Goal -1 is complete on the isolated consolidation branch; PR #10 remains open/draft and unmerged.

- All 22 branches and 10 pull requests were inventoried and preserved.
- Pairwise branch-family comparisons, unique contribution/provenance analysis, file-level disposition, PR review/comment checks, workflow history and evidence reconciliation were recorded in the linked Goal -1 audit documents and final handover.
- The selected branch retains the Android browser source/tests, guarded CI workflows, draft contract/reference assets, architecture decisions and operating/governance records.
- At checkpoint `ff6ac9d4ad342d0770ff3d2b45dce8c0a5638fda`, exact-head JVM-only and contract/reference workflows both succeeded (runs [51703280777](https://github.com/PeareMichael/Syntax/actions/runs/51703280777) and [51703280849](https://github.com/PeareMichael/Syntax/actions/runs/51703280849)). The JVM workflow runs `testDebugUnitTest` only; neither workflow assembles an APK.
- The final handover is `docs/GOAL_MINUS_1_FINAL_HANDOVER_2026-12-25.md`. It explicitly records remaining Android instrumentation/physical-device acceptance and draft plugin-runtime limitations.

No merge, APK build, signing, installation, release, publication, deployment, branch deletion or history rewrite is authorised by this closeout. Goal -0.5 is the next phase, with its expanded scope defined in `docs/GOAL_MINUS_0_5_TWO_DEVICE_PARALLEL_DEVELOPMENT_PLAN.md`.


## 10. Current Goal -1 status correction and remaining work — 25 December 2026

This section supersedes the earlier closeout wording in §9 and any linked document that describes Goal -1 as fully complete. The prior closeout overstated the completeness of contribution-by-contribution review. Goal -1 remains the active phase; Goal -0.5 is accepted as the next phase but has not started.

### Verified work completed

- All 22 branch names and all 10 pull requests were inventoried; original refs remain preserved and all PRs remain open/draft/unmerged.
- The live PR #10 files endpoint returned 92 changed paths. The disposition matrix now accounts for all 91 non-self paths; the matrix is the 92nd path.
- The contract family was fully paginated: 177 commit entries on each of `contract/diagnostics-report-v1` and `fix/zip-probe-maven-invocation`, 175 exact shared SHAs and two branch-exclusive commits on each. All four exclusive commits were fetched and their patches inspected. The two tips differ in two paths. The compare from the Goal -1 branch reports the same 33 changed paths for both source refs.
- Contract requirement → schema → fixture → validator → evidence traceability is recorded in the contract provenance addendum. The validation-plan status now accurately distinguishes the CI-verified reference pipeline from unimplemented production admission/runtime.
- Latest contract/reference workflow on head `542ca15c40cde1d85e84ba5d616200a7a4049ea4`, run [51703882042](https://github.com/PeareMichael/Syntax/actions/runs/51703882042), succeeded.
- Latest JVM-only run on that same head, [51703882028](https://github.com/PeareMichael/Syntax/actions/runs/51703882028), failed during dependency resolution because Maven Central returned HTTP 429 rate limits. The Gradle JVM test task did not reach test execution. A retry of the failed JVM job was initiated; its result must be read back.

### Remaining Goal -1 work

1. Complete commit-by-commit patch review and unique-contribution classification across the remaining browser, architecture, operating-contract, signing, validation, goals and recovery branch families. Existing pairwise comparisons and branch inventories are evidence inputs, not substitutes for reviewing each unique patch.
2. Reconcile each unique material contribution to its exact changed path(s), current consolidated equivalent, disposition and relevant test/workflow evidence.
3. Review and reconcile stale or contradictory status statements in the historical inventory, PR, browser, workflow and verification records without erasing their dated history.
4. Re-read the final authoritative files and confirm their exact branch, commit and blob SHAs.
5. Complete the final owner-acceptance review before closing Goal -1 or starting Goal -0.5.

### Unchanged approval boundaries

No APK build, signing, installation, emulator/device run, merge, release, publication, deployment, branch deletion, PR closure or history rewrite is authorised by this status correction. PR #10 remains open/draft. The separate plugin repository remains untouched and unselected.

## 11. Operating-contract file review and additional baseline policy — 25 December 2026

The 28-path comparison against docs/consolidated-syntax-operating-contract is recorded in the browser/operating-contract reconciliation audit. Build inputs and wrapper files were compared; the current Goal -1 implementation is more complete than the source branch for browser code, tests, IDs and .gitignore. The source branch's .gitattributes was adopted to make line endings and binary classification explicit. The contract index now states that 0.2.0 is only the isolated candidate while main remains 0.1.0-draft.

The PR file count increases from 92 to 93 (92 non-self paths plus the disposition matrix itself). The new file is included in the updated matrix. Goal -1 remains active; this does not authorize advancing to Goal -0.5.


## 12. Latest verified repository checkpoint — 25 December 2026

**Current Goal -1 branch head:** 774971e005e7ce7b8c8d6efb9800a5658ebbfa6c.  
**PR #10:** open, draft, unmerged; 160 commits and 93 changed files.  
**Preserved repository inventory:** 22 branches and 10 open pull requests.

The latest exact code-and-documentation test checkpoint is commit ecaf9076ce32778605bd9424424ca2007a47142a:
- JVM-only run [51704286763](https://github.com/PeareMichael/Syntax/actions/runs/51704286763) succeeded. JUnit artifact [17815289095](https://github.com/PeareMichael/Syntax/actions/runs/51704286763/artifacts/17815289095) was downloaded and inspected: 26 BrowserAddressResolver tests plus 8 BrowserNavigationPolicy tests = **34/34 passed**, zero failures, errors or skips.
- Contract/reference run [51704286805](https://github.com/PeareMichael/Syntax/actions/runs/51704286805) succeeded; all Python, Ajv, hostile ZIP structural and package-stage reference steps passed.

The current branch head 774971e005e7ce7b8c8d6efb9800a5658ebbfa6c is later than that tested checkpoint but contains only documentation and the adopted .gitattributes line-ending policy. No application source, test source, Gradle build file, workflow or contract schema/validator changed after ecaf9076ce32778605bd9424424ca2007a47142a. A fresh workflow-run lookup returned no runs attached to 774971e005e7ce7b8c8d6efb9800a5658ebbfa6c; therefore the evidence above is explicitly for ecaf9076, not a claimed exact-head run on 774971.

The current .gitattributes policy matches the existing wrapper files: gradlew is LF, gradlew.bat is CRLF and the Gradle Wrapper JAR is treated as binary. The wrapper scripts and JAR were identical to the preserved source branch before adopting the attributes.

The earlier JVM run 51703882028 initially hit Maven Central HTTP 429 before test execution; its retry artifact 17815359580 independently confirmed 34/34. The later fully successful JVM run 51704286763 supersedes that retry as the latest green workflow evidence.

**Goal -1 remains active.** Remaining work is exhaustive commit-by-commit unique-contribution review across all remaining branch families, reconciliation of historical status records and final owner acceptance. Goal -0.5 is accepted but not active.

No APK build, signing operation, install, emulator/device run, merge, release, publication, deployment, branch deletion, PR closure or history rewrite was performed.


## 13. Latest audit status and exact repository pointer — 25 December 2026

**Current branch head:** 6bb733e5e3aad5f228d8e1b1500fa037427c6b13.  
**PR #10:** open, draft, unmerged; 162 commits and 93 changed paths.  
**Preserved inventory:** 22 branches and 10 pull requests.

### Newly completed audit work
- Browser branch-family comparisons, selected address/port, KVM, API 35 and manual-build-gate patch reviews, and current consolidated source read-back are recorded.
- Architecture, readiness, signing, Goal 0 and development-identity branch-specific commits were fetched and patch-inspected; current records preserve the accepted WebView-first Goal 0 boundary, keep later full-browser engine choice open and preserve development/production signing separation.
- The operating-contract branch's 28 changed paths were compared with Goal -1. Eight Work Menu-specific commits were inspected; the integrated nine-control canonical contract and its 25 December priority overlay are identified. The source branch's .gitattributes was adopted; the file inventory now totals 93 paths.
- All 15 unique commits on validation/draft-2020-12 were inspected and classified as historical 0.1.0 validation work. The current 0.2.0 candidate and its later validators remain separate and unaccepted.
- Contract sibling branches were fully paginated (177 commits each, 175 shared and two exclusive commits each); all four sibling-exclusive patches were inspected. Requirements/schema/fixture/validator/evidence traceability is recorded.

### Still open — do not declare Goal -1 complete
1. Individually inspect and classify the 98 commits ahead on contract/diagnostics-report-v1 relative to Goal -1. The 33-path compare is not a substitute for patch review.
2. Complete the 49-commit/28-path patch-level history review for docs/consolidated-syntax-operating-contract beyond the eight Work Menu-specific commits already inspected.
3. Complete full historical patch-level contribution review for the remaining browser/recovery branch graph and any other source-family deltas not yet individually reviewed.
4. Reconcile remaining historical status statements, read back authoritative records and obtain final owner acceptance.

### Current verification boundary
Latest successful code/test checkpoint: ecaf9076ce32778605bd9424424ca2007a47142a. JVM run [51704286763](https://github.com/PeareMichael/Syntax/actions/runs/51704286763) and JUnit artifact [17815289095](https://github.com/PeareMichael/Syntax/actions/runs/51704286763/artifacts/17815289095) confirm 34/34 passed; contract/reference run [51704286805](https://github.com/PeareMichael/Syntax/actions/runs/51704286805) succeeded. Current head 6bb733e5e3aad5f228d8e1b1500fa037427c6b13 contains only documentation changes after the tested code head; no exact-head run is claimed.

No APK build, signing, installation, emulator/device run, merge, release, publication, deployment, branch deletion, PR closure or history rewrite was performed. Goal -0.5 remains accepted but not active.


## 14. Operating-contract branch audit closed — 25 December 2026

The 49-commit / 28-path audit of docs/consolidated-syntax-operating-contract is complete. All 49 unique commits were fetched and patch-inspected; all 28 changed paths were compared against Goal -1 and classified. The canonical nine-control Work Menu is preserved, older browser/build code is superseded by the more complete Goal -1 tree, historical CI experiments are retained as evidence, the manual APK approval gate is preserved, and .gitattributes has been adopted.

This removes the operating-contract branch family from the remaining patch-review list. Goal -1 still remains active because the 98 commits ahead on contract/diagnostics-report-v1 have not been individually patch-inspected, the remaining browser/recovery history still needs full patch-level disposition, and final owner acceptance is open.


## 15. Latest successful test evidence and operating-contract audit closure — 25 December 2026

**Current Goal -1 branch head:** b734e76e6dd3bc32edd99c64b6ae98ffcce9b2ec.  
**PR #10:** open, draft, unmerged; 164 commits and 93 changed paths.

The 49-commit / 28-path operating-contract branch audit is now closed: all 49 unique commits were individually fetched and patch-inspected, all 28 changed paths were compared against Goal -1, and dispositions are recorded in the browser/operating-contract reconciliation document. The nine-control Work Menu remains canonical; no menu UI or semantics were changed.

Latest successful test evidence is on head ffeb0bd404974035e09924dca07fdd463d9aceb1:
- JVM-only run [51705453883](https://github.com/PeareMichael/Syntax/actions/runs/51705453883) succeeded. JUnit artifact [17816851933](https://github.com/PeareMichael/Syntax/actions/runs/51705453883/artifacts/17816851933) was downloaded and inspected: 26 resolver tests plus 8 navigation-policy tests = **34/34 passed**, zero failures/errors/skips.
- Contract/reference run [51705453912](https://github.com/PeareMichael/Syntax/actions/runs/51705453912) succeeded through Python, Ajv, deterministic ZIP, Commons Compress and package-stage reference checks.

Current head b734e76e6dd3bc32edd99c64b6ae98ffcce9b2ec is later than ffeb but contains documentation-only updates. No app source, test source, Gradle build input, workflow, schema or validator changed after ffeb. No exact-head workflow run is claimed for b734.

Remaining Goal -1 work: individually patch-review the 98 commits ahead on contract/diagnostics-report-v1 relative to Goal -1; finish the remaining historical browser/recovery branch graph; reconcile remaining historical status records; read back the final authoritative state; and obtain owner acceptance. Goal -0.5 is accepted but not active. No APK build, signing, install, emulator/device run, merge, release, deployment, branch deletion or history rewrite occurred.


## 16. Contract/validation branch-family patch audit closed — 25 December 2026

The contract/validation branch-family audit is now complete: all 98 unique commits on contract/diagnostics-report-v1 relative to Goal -1 were individually fetched and patch-inspected; all 33 changed paths were verified present in Goal -1 and their current blob SHAs recorded. The 15 unique commits on validation/draft-2020-12 and the four sibling-exclusive patches were also individually inspected. Requirements/schema/fixture/validator/evidence traceability is documented.

This removes the contract/validation family from the remaining patch-review list. Goal -1 remains active because full historical browser/recovery contribution review, any remaining source-family disposition, historical status reconciliation and final owner acceptance are still open.


## 17. Browser/recovery branch audit closed — 25 December 2026

The full 93-commit unique history of recovery/browser-p1-test-and-build-gates relative to Goal -1 has now been individually patch-inspected: 40 commits were shared with the operating-contract branch and reviewed there; the remaining 53 were fetched and inspected in this continuation. All 33 changed paths were reconciled: 31 assets are present in Goal -1 with selected/current content; two workflow files remain intentionally preserved only on the original recovery branch.

The signed development release workflow remains reference-only and separately approval-gated; the temporary-key push-triggered working-release workflow remains unselected. Goal -1 retains the manual approval-gated debug/API 35 workflow and JVM-only test workflow. No APK build or signing operation was started.

This closes the browser/recovery branch family. Together with the completed contract/validation, operating-contract, architecture, signing, readiness, Goal 0, identity and safety branch reviews, all identified branch-family unique commit sets have now been patch-inspected. Remaining Goal -1 work is final historical-record reconciliation, authoritative read-back and owner acceptance.


## 18. All identified branch-family patch reviews complete — 25 December 2026

The full set of identified branch-family unique commits has now been individually patch-inspected and dispositioned. The 98-commit contract branch, 93-commit browser/recovery branch, 49-commit operating-contract branch, 15-commit early validation branch and all smaller architecture, signing, readiness, safety, identity and implementation branch deltas are complete. The 22-branch / 10-PR inventory is preserved; all 10 PRs remain open/draft/unmerged.

The 93-path disposition matrix, exact contract file blob inventory, browser source read-back, current operating contract, manual APK approval gate, development-identity evidence and Goal -0.5 roadmap placement are reconciled.

**Goal -1 is now at final record-reconciliation and owner-acceptance stage, not yet complete.** Remaining actions: reconcile any last stale dated status statements, re-read authoritative records/SHAs, verify the latest test run conclusion, and obtain owner acceptance. Do not start Goal -0.5 until Goal -1 is explicitly accepted.

Current branch head at this checkpoint: fa29e82af3e649d1563316bda065df7fdf9f4f0d. PR #10 is open/draft/unmerged with 167 commits and 93 changed files. No APK build, signing, installation, emulator/device run, merge, release, publication, deployment, branch deletion or history rewrite was performed.


## 19. Final exact verification and acceptance state — 25 December 2026

**Current branch head:** db60a0178b263d73c2d8d21d79cf46a0b0ff99cb.  
**PR #10:** open, draft, unmerged; 168 commits and 93 changed paths.  
**Repository inventory:** 22 branches and 10 PRs, all preserved.

All identified branch-family unique commit sets have been individually patch-inspected and dispositioned. The 93-path file matrix is current; all 10 PRs remain open/draft/unmerged. No destructive repository operation occurred.

Latest successful exact-head verification on fa29e82af3e649d1563316bda065df7fdf9f4f0d:
- JVM-only run 51706496222, JUnit artifact 17815944618: 34/34 passed (26 resolver, 8 navigation policy; zero failures/errors/skips).
- Contract/reference run 51706496219: succeeded.

Current head db60 is a documentation-only successor to fa29. No app source, test source, Gradle build input, workflow, contract schema or validator changed after fa29; no exact-head run is claimed for db60.

**Goal -1 is ready for final owner acceptance, but is not complete until accepted.** The only remaining gate is final user review/acceptance of the consolidated baseline and records. Goal -0.5 — Engineering Readiness & Development Roadmap is accepted as the next phase but must not start until Goal -1 is explicitly accepted.

No APK build, signing, installation, emulator/device run, merge, release, publication, deployment, branch deletion, PR closure or history rewrite was performed during this continuation.


## 20. Exact current-head verification and actual APK progress — 25 December 2026

**Current branch head:** 2b87e442e0f4a703aa93f18da578b1f0e402d39f.  
**PR #10:** open, draft, unmerged; 169 commits and 93 changed paths.  
**Inventory:** 22 branches and 10 PRs; all original refs preserved.

Latest exact-head verification:
- JVM-only run 51706742823 succeeded; JUnit artifact 17816803539 was downloaded and inspected: 26 resolver tests + 8 navigation-policy tests = **34/34 passed**, zero failures/errors/skips.
- Contract/reference run 51706742758 succeeded across all validation stages.

Actual APK build progress (not roadmap progress): latest APK-producing run 51682603387, branch implementation/android-browser-foundation, commit 2c7229ac8b6d1802db7e06fb096e19924181385d. The two APK build-stage steps (assemble debug APK; verify package metadata/signature) both passed: **2/2 = 100% APK build stage complete**. The separate API 35 emulator smoke-test step failed, so the overall workflow conclusion is failure. No newer APK-producing run was found, and no APK build was initiated during this Goal -1 continuation.

All identified branch-family unique commit sets have been individually patch-inspected and dispositioned. Goal -1 is ready for final owner acceptance, not complete until accepted. Goal -0.5 is accepted but must remain inactive until explicit Goal -1 acceptance.

No APK build, signing, installation, emulator/device run, merge, release, publication, deployment, branch deletion, PR closure or history rewrite was performed during this continuation.

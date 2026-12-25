# SYNTAX

SYNTAX is a native Android browser foundation designed to grow into a browser with an independently installable plugin platform.

## Current priority

**Goal -1 — Full Project Consolidation and Recovery was accepted by the owner on 25 December 2026. Goal -0.5 — Engineering Readiness & Development Roadmap is now ACTIVE** on the isolated `goal-minus-0.5/engineering-readiness` branch. Goal 0 remains paused until Goal -0.5 is complete and the owner explicitly instructs it to begin.

- [Goal -1 final consolidation and recovery handover](docs/GOAL_MINUS_1_FINAL_HANDOVER_2026-12-25.md)
- [Goal -1 work order](docs/GOAL_MINUS_1_PROJECT_CONSOLIDATION.md)
- [Goal -0.5 engineering readiness work order](docs/GOAL_MINUS_0_5_TWO_DEVICE_PARALLEL_DEVELOPMENT_PLAN.md)
- [Goal -0.5 forward development roadmap](docs/GOAL_MINUS_0_5_FORWARD_DEVELOPMENT_ROADMAP.md)
- [Goal -0.5 architecture assessment](docs/GOAL_MINUS_0_5_ARCHITECTURE_ASSESSMENT_2026-12-25.md)
- [Goal -0.5 Android technical baseline](docs/GOAL_MINUS_0_5_ANDROID_BASELINE_2026-12-25.md)
- [Goal -0.5 Android code cleanup register](docs/GOAL_MINUS_0_5_ANDROID_CODE_CLEANUP_REGISTER_2026-12-25.md)
- [Goal -0.5 Device 2 repository audit and selection](docs/GOAL_MINUS_0_5_DEVICE_2_REPOSITORY_AUDIT_2026-12-25.md)
- [Goal -0.5 interface inventory](docs/GOAL_MINUS_0_5_INTERFACE_INVENTORY_2026-12-25.md)
- [Master roadmap](docs/MASTER_ROADMAP.md)
- [Current owner decisions](docs/USER_DECISIONS/MASTER_DECISIONS_2026-12-24.md)
- [Goal -1 repository inventory](docs/GOAL_MINUS_1_REPOSITORY_INVENTORY_2026-12-25.md)
- [Goal -1 file-by-file disposition matrix](docs/GOAL_MINUS_1_FILE_DISPOSITION_MATRIX_2026-12-25.md)
- [Goal -1 repository reconciliation update](docs/GOAL_MINUS_1_REPOSITORY_RECONCILIATION_UPDATE_2026-12-25.md)
- [Goal -1 verification checkpoint](docs/GOAL_MINUS_1_VERIFICATION_CHECKPOINT_2026-12-25.md)
- [Goal -1 pull request history audit](docs/GOAL_MINUS_1_PULL_REQUEST_HISTORY_AUDIT_2026-12-25.md)
- [Goal -1 contract branch provenance](docs/GOAL_MINUS_1_CONTRACT_BRANCH_PROVENANCE_2026-12-25.md)
- [Browser branch and CI reconciliation](docs/GOAL_MINUS_1_BROWSER_BRANCH_RECONCILIATION_2026-12-25.md)
- [Android browser source audit](docs/GOAL_MINUS_1_ANDROID_BROWSER_SOURCE_AUDIT_2026-12-25.md)
- [Plugin contract and validation audit](docs/GOAL_MINUS_1_PLUGIN_CONTRACT_AUDIT_2026-12-25.md)
- [GitHub Actions history and APK build evidence audit](docs/GOAL_MINUS_1_WORKFLOW_HISTORY_AUDIT_2026-12-25.md)
- [Decision and documentation reconciliation](docs/GOAL_MINUS_1_DECISION_RECONCILIATION_2026-12-25.md)

## Product sequence

1. **Goal -1 — Full Project Consolidation and Recovery.**
2. **Goal -0.5 — Engineering Readiness & Development Roadmap:** stabilise and clean the codebase, establish a reproducible technical baseline, assess architecture, produce the complete dependency-aware roadmap, coordinate two independent device/repository workstreams and verify Goal 0 readiness.
3. **Goal 0 — SYNTAX Core Foundation:** smallest usable installable Android app with a WebView-backed browser engine behind a replaceable boundary, basic browser UI, address/search and navigation, persistent basic settings, and GitHub update discovery/download/verification/Android installer handoff with user confirmation.
4. **Goal 1 — Complete Android browser.**
5. **Goal 2 — Independent plugin host/platform.**
6. **Goal 3 — Universal Diagnostics and Sandbox Self-Test from a reusable template.**
7. **Goal 4 — Full CI, installation, update and physical-device acceptance.**

Goal 0 is not the complete everyday browser and does not require a production plugin runtime. Tabs, bookmarks, history, downloads management, private browsing and the full plugin platform remain later work.

## Consolidated repository state

- Default branch: `main`, preserved at baseline `56492efe1e150f915cd202d71f76d6836ec3c99b`.
- Goal -1 accepted working branch: `goal-minus-1/project-consolidation`.
- Goal -0.5 active working branch: `goal-minus-0.5/engineering-readiness`.
- PR #10 remains open/draft and unmerged. The Goal -1 baseline is the isolated branch; it has not been promoted to `main`.
- At the final handover checkpoint, 22 branches and 10 pull requests were preserved; PR #10's live commit/file counts are shown on [the pull request](https://github.com/PeareMichael/Syntax/pull/10). Original branches and PRs remain preserved.
- Selected browser source, tests, controlled workflows, draft plugin contracts/reference tooling, architecture decisions and governance records are retained. No branch/history cleanup was performed.

## Core project records

- [SYNTAX Work Menu and Operating Contract](docs/SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md) — canonical ChatGPT Work Menu layout and button behaviour.
- [Development rules](docs/DEVELOPMENT_RULES.md) — project operating and quality rules.
- [Implementation readiness gate](docs/IMPLEMENTATION_READINESS_GATE.md) — engineering gates, with the current Goal 0 path appended.
- [Android browser foundation](docs/ANDROID_BROWSER_FOUNDATION.md) — source-level browser foundation summary.
- [Android implementation checkpoint](docs/ANDROID_IMPLEMENTATION_CHECKPOINT.md) — historical implementation, CI and test evidence.
- [Browser APK and plugin update system](docs/UPDATE_SYSTEM.md) — update design and Goal 0 scope.
- [Development signing status](docs/DEVELOPMENT_SIGNING_AND_ACTIONS_SECRETS.md) — read-only development identity verification; do not request secret values.

## Contracts and plugin architecture

The plugin contract remains **draft**. Schema and fixture validation does not prove a production host, runtime isolation, publisher trust, package extraction or device behaviour.

- [Contract specifications](docs/contracts/README.md)
- [Contract validation plan](docs/contracts/CONTRACT_VALIDATION_PLAN.md)
- [Validation results](docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md)
- [Plugin contract audit](docs/GOAL_MINUS_1_PLUGIN_CONTRACT_AUDIT_2026-12-25.md)
- [Browser and plugin update flow](docs/architecture/BROWSER_AND_PLUGIN_UPDATE_FLOW.md)
- [Browser product defaults](docs/architecture/BROWSER_PRODUCT_DEFAULTS.md)
- [Reference plugins and master template](docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md)

## Approval boundaries

- **Never start an APK build without explicit approval for that exact build.** Generic CONTINUE or autonomous-work instructions are not build approval.
- Signing/key-custody operations, merges, destructive or irreversible changes, release/publication/deployment, spending and sensitive access require their separate explicit approvals.
- Do not expose secret values. Development identities have already passed read-only validation; production release signing and production publisher trust remain separate.
- Android installation must use the supported installer flow and user confirmation.
- Record exact branch, commit, workflow run, test evidence and read-back verification for every material change.

## Build and test status

Latest exact-head checks are recorded in the [Goal -1 final handover](docs/GOAL_MINUS_1_FINAL_HANDOVER_2026-12-25.md). On code checkpoint `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`, 34/34 JVM unit tests passed and the contract/reference validation passed (82 Python checks, four schemas, 10 positive/3 negative fixtures, 44 ZIP vectors, 28 structural rejections and 16 package-stage checks). The later documentation-only head `96caadf6a1f1dccd239851e23a89865b757dbb98` also passed the JVM-only workflow (run [51702265743](https://github.com/PeareMichael/Syntax/actions/runs/51702265743)) and contract-validation workflow (run [51702265659](https://github.com/PeareMichael/Syntax/actions/runs/51702265659)). No APK was assembled, signed, installed or run in an emulator by those Goal -1 workflows. API 35 instrumentation and physical-device acceptance remain unverified.

No APK build is authorized by this README. Use the Goal -1 handover and current approval rules before any build or signing action.

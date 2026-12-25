# SYNTAX

SYNTAX is a native Android browser foundation designed to grow into a browser with an independently installable plugin platform.

## Current priority

**Goal -1 — Full Project Consolidation and Recovery** is the active highest priority. Audit and preserve all previous implementation, tests, workflows, contracts, architecture and decisions; reconcile them into one authoritative starting point before Goal -0.5 planning and Goal 0 implementation.

- [Goal -1 work order](docs/GOAL_MINUS_1_PROJECT_CONSOLIDATION.md)
- [Goal -0.5 two-device parallel development plan](docs/GOAL_MINUS_0_5_TWO_DEVICE_PARALLEL_DEVELOPMENT_PLAN.md)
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
2. **Goal -0.5 — Two-Device Parallel Development Plan:** complete device/repository boundaries, contract versioning, independent work packages and integration gates before implementation.
3. **Goal 0 — SYNTAX Core Foundation:** smallest usable installable Android app with a WebView-backed browser engine behind a replaceable boundary, basic browser UI, address/search and navigation, persistent basic settings, and GitHub update discovery/download/verification/Android installer handoff with user confirmation.
4. **Goal 1 — Complete Android browser.**
5. **Goal 2 — Independent plugin host/platform.**
6. **Goal 3 — Universal Diagnostics and Sandbox Self-Test from a reusable template.**
7. **Goal 4 — Full CI, installation, update and physical-device acceptance.**

Goal 0 is not the complete everyday browser and does not require a production plugin runtime. Tabs, bookmarks, history, downloads management, private browsing and the full plugin platform remain later work.

## Repository state during consolidation

The default branch is `main`. The Goal -1 branch now contains a reviewed copy of the Android Gradle/browser source, tests, a manually gated browser workflow, a test-only JVM workflow, and the draft plugin contracts/validation tools. The original source branches and PRs remain untouched. This integration candidate has not been merged to `main`; do not treat it as a verified release baseline until exact-commit tests and the full disposition audit are complete.

Primary source candidates:
- Browser: `recovery/browser-p1-test-and-build-gates` (head `84f4c7a4648696d03ff0ffdfdb138120ec57df48`).
- Plugin contracts/reference validation: `fix/zip-probe-maven-invocation` (head `876ddd560b8ce5bd9b0139c8e763a3b8047b7c68`).
- Goal -1 consolidation: `goal-minus-1/project-consolidation`.

These remain provenance sources; their useful contents have been selectively copied into the Goal -1 candidate. Keep original branches and PRs intact until the full audit and explicit integration approvals are complete.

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

The latest verified branch checkpoint `138423bc89b4edf2f8c28b9576b59bdfc7b1f23d` passed 34/34 JVM unit tests in run [51701289705](https://github.com/PeareMichael/Syntax/actions/runs/51701289705); JUnit artifact `17815076586` was downloaded and inspected (26 resolver + 8 navigation tests, zero failures/errors/skips). Contract/reference validation also passed on that exact head in run [51701289597](https://github.com/PeareMichael/Syntax/actions/runs/51701289597): 82 Python checks, four schemas, 10 positive/3 negative fixtures, 44 ZIP vectors, 28 exact-code structural rejections and 16 package-stage checks. Both workflows are test-only and did not assemble an APK, sign, install or run an emulator. API 35 instrumentation and physical-device acceptance remain unverified. See the [Goal -1 verification checkpoint](docs/GOAL_MINUS_1_VERIFICATION_CHECKPOINT_2026-12-25.md) and [integrated browser source audit](docs/GOAL_MINUS_1_ANDROID_BROWSER_SOURCE_AUDIT_2026-12-25.md) for exact evidence and limitations.

No APK build is authorized by this README. Use the Goal -1 work order and current approval rules before any build or signing action.

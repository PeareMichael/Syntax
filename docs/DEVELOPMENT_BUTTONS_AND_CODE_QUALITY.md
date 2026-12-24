# SYNTAX — Development Buttons and Code Quality Workflow

**Status:** Proposed operating standard recorded 24 December 2026  
**Scope:** SYNTAX browser and independently installable plugin platform; first two approved product goals only.  
**Authority:** This document defines the four user-facing development actions and their safe operating cycle. It does not expand product scope or override `docs/DEVELOPMENT_RULES.md`, `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`, approval boundaries or owner decisions.

## 1. The four permanent development actions

### CONTINUE
Purpose: advance the approved development plan from the latest verified checkpoint.

- Re-read the current authoritative plan and inspect live GitHub state before acting.
- Select the highest-priority dependency-ready task already within approved scope.
- Implement, test and record it; do not redo completed work without evidence.
- Continue autonomously through routine decisions. Pause only for genuine blockers or approval boundaries.
- Report completion or a blocker with exact branch, commit, evidence and next action.

### REVIEW & IMPROVE
Purpose: inspect and diagnose without changing project files.

Review:
- correctness, defects, omissions and incomplete acceptance criteria;
- security, privacy, permissions and trust boundaries;
- Android compatibility, lifecycle and device limitations;
- architecture, integration, dependency and API consistency;
- performance, reliability, accessibility and recovery;
- test coverage, build reproducibility and CI controls;
- documentation drift and avoidable complexity.

Output a prioritised list with severity, evidence, impact, dependencies, recommended fix and acceptance test. **Do not implement changes during this action.**

### IMPLEMENT IMPROVEMENTS
Purpose: implement the outstanding, in-scope improvements identified by the latest review and approved project records.

- Refresh the live repository and confirm that each finding still exists.
- Work in a focused isolated branch; preserve known-good commits.
- Prioritise blockers, security/correctness defects, compatibility/integration failures, then quality improvements.
- Make the smallest complete change; add regression tests for defects.
- Do not silently expand scope or treat an unaccepted draft as an accepted product contract.
- Verify each changed path by GitHub read-back and record exact commit/blob IDs.
- Never merge, sign, create/change keys, publish, release, deploy, spend, change credentials or perform destructive/irreversible actions without required explicit approval.

### CLEAN & OPTIMISE
Purpose: improve the quality and maintainability of existing implementation without changing intended behaviour.

Review and improve, where evidence supports it:
1. Code structure, naming, readability and module boundaries.
2. Duplication and opportunities for safe reuse.
3. Dead or unreachable code and unused dependencies.
4. Unnecessary complexity and fragile coupling.
5. Performance, memory use, startup cost and avoidable work.
6. Error handling, lifecycle safety and resource cleanup.
7. Security-sensitive patterns, permission handling and data exposure.
8. Accessibility, consistency and maintainability.
9. Build configuration, dependency hygiene and reproducibility.
10. Documentation and comments that no longer match implementation.

Rules:
- Do not delete code/files/dependencies merely because they appear unused; trace references, build wiring, reflection, manifest registration, generated sources and runtime entry points first.
- Do not perform broad cosmetic rewrites or reformat unrelated files.
- Preserve public APIs, package identities, persisted data, user settings and plugin compatibility unless an explicitly approved change requires otherwise.
- Prefer small, measurable refactors with tests over speculative optimisation.
- Establish a baseline before performance changes and compare after; do not claim a speed or memory improvement without measurements.
- If safe cleanup cannot be proven, report the finding instead of changing it.
- No cleanup may weaken security checks, tests, validation, logging privacy or failure handling.

## 2. Shared quality and verification rules

All implementation and cleanup work must:
- use isolated, reviewable branches and retain the last known-good checkpoint;
- map meaningful changes to requirements and acceptance tests;
- run focused tests, then relevant regression tests;
- build from a clean checkout at important milestones;
- verify the exact tested commit, not merely a nearby commit;
- read changed files back from GitHub and verify branch, commit, paths and blob IDs;
- update existing authoritative project records rather than creating duplicate trackers;
- distinguish planned, implemented, built, tested, installed and device-verified states;
- state what was not tested and any remaining risk.

A test failure is evidence to diagnose, not a reason to weaken or remove the test. If a refactor changes observable behaviour, treat it as a feature/bug change and document the impact.

## 3. Recommended coordinated development cycle

1. **CONTINUE** — implement the next approved feature or milestone.
2. **REVIEW & IMPROVE** — inspect the resulting project and prioritise any newly exposed issues.
3. **IMPLEMENT IMPROVEMENTS** — fix the verified issues in priority order.
4. **CLEAN & OPTIMISE** — simplify and strengthen the implementation where measurable benefit exists.
5. **TEST & VERIFY** — run the required regression/build checks and verify exact GitHub state.
6. Return to **CONTINUE** for the next dependency-ready milestone.

This is a recommended cycle, not a requirement to run every action after every tiny change. Do not refactor already healthy code merely to keep the cycle busy. Run CLEAN & OPTIMISE at meaningful milestones, after substantial implementation, or when review identifies worthwhile maintenance work.

## 4. Quality report

After a meaningful cleanup or implementation cycle, report:
- files/modules changed and why;
- defects or complexity removed;
- behaviour/API/data compatibility preserved;
- tests and builds actually run, with exact results;
- performance measurements where optimisation is claimed;
- remaining technical debt and risks;
- exact branch, commit SHA, changed paths and read-back evidence;
- whether the milestone is ready to continue.

## 5. Current project boundary

The first two SYNTAX goals remain:
1. Reliable native Android browser with GitHub-based update discovery, download, verification and Android installer handoff.
2. Independently installable plugin platform proven by Universal Diagnostics and a second plugin generated from a reusable template.

The workflow does not authorise desktop/iOS ports, a general app builder, unrelated product expansion, silent Android installation, arbitrary native plugin code, telemetry or automatic repair. Existing security, privacy, signing, key custody, merge and release approval rules remain in force.

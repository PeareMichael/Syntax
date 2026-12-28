# SYNTAX — Development Buttons and Code Quality Workflow

**Status:** Proposed operating standard recorded 24 December 2026  
**Scope:** SYNTAX browser and independently installable plugin platform; first two approved product goals only.  
**Authority:** This document defines the four user-facing development actions and their safe operating cycle. It does not expand product scope or override `docs/DEVELOPMENT_RULES.md`, `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`, approval boundaries or owner decisions.

## 1. The four permanent development actions

### CONTINUE SYNTAX
Purpose: the primary execution engine. One activation advances all currently executable, already-approved work rather than stopping after one small task.

**Autonomous execution loop:**
1. Recover and verify the live repository, branch, commit, rules, roadmap, first-two-goals plan, progress, pull requests, workflows and latest checkpoint.
2. Select the highest-priority dependency-ready task within approved scope. Prioritise blockers, correctness/security defects, integration and acceptance gates, then useful implementation and quality work.
3. Plan coherent work units and parallelise independent tasks where there are no shared-file, branch, resource or dependency conflicts.
4. Make routine technical and sequencing decisions, implement the smallest complete change, and integrate with real dependent components early.
5. Run focused tests, relevant regressions and builds. Diagnose failures from actual evidence, fix confirmed root causes and rerun affected checks. Never weaken tests.
6. Save to an appropriate isolated branch. Read every changed file back from GitHub and verify repository, branch, commit, paths and blob IDs. Update existing authoritative progress/checkpoint records.
7. Immediately select the next dependency-ready approved task and repeat without routine check-ins or completion pauses.
8. Continue until approved executable work is exhausted, an essential decision/approval is needed, a genuine dependency blocker remains, or the active session/tool limit is reached.

**Efficiency rules:**
- Do useful independent work while CI is running; do not let one slow workflow idle the entire session.
- Check status before polling and use bounded progressive backoff. Avoid repeated requests when the job has not changed.
- Retrieve logs when available; record unavailable logs honestly and never guess a failure cause.
- Use bounded retries and change diagnostic strategy after repeated failures.
- Avoid duplicate discovery, unnecessary builds, micro-commits, speculative rewrites and cosmetic churn.
- Continue only in the active session; do not claim background execution after it ends.

**Interrupt only when essential:** ask for a specific user decision or missing information only when work cannot safely proceed without it. Preserve the checkpoint and resume after the answer. Stop for all existing approval boundaries: signing/key operations, merge, release/publication/deployment, spending, credentials/sensitive access, destructive or irreversible actions, and material scope/security/privacy changes. CONTINUE is not blanket approval.

The three project controls remain available: CONTINUE SYNTAX executes; REVIEW & IMPROVE diagnoses and recommends without implementation; OPTIMISE & CLEAN performs evidence-backed, behaviour-preserving improvements.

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


## 6. Unified development control panel — accepted 28 December 2026

The existing SYNTAX development controls remain the foundation. The new controls are a clearer user-facing layer over those same operations, **not a second execution engine**. Preserve existing project-specific buttons, behaviour and approval checks.

### 6.1 Primary resume control

**DEVELOPMENT** — the prominent primary start/resume action. It resumes the same active SYNTAX milestone from the latest verified checkpoint and continues through eligible, authorised work. It must not restart completed work, silently switch projects or grant permissions. Keep it available while the active milestone remains unfinished, including at checkpoints and pauses.

### 6.2 Contextual controls and mapping

| Displayed control | Existing SYNTAX operation it uses | Contract |
|---|---|---|
| **DEVELOPMENT** | CONTINUE SYNTAX | Execute/resume the active approved milestone. |
| **QUALITY CHECK** | REVIEW & IMPROVE | Inspect and diagnose; do not modify files during a review-only run. |
| **OPTIMISE** | CLEAN & OPTIMISE | Make evidence-backed, behaviour-preserving improvements within the approved scope and existing authority. |
| **COMPLETION REPORT** | Quality report / evidence summary | Read authoritative records and report verified progress, acceptance gates, tests, limitations and next action. It must not invent percentages or change project state. |
| **RECOVER** | Existing checkpoint/recovery process | Reconcile live repository and records, restore the latest trustworthy checkpoint, verify whether interrupted actions already took effect, then resume only eligible work. |

The existing **IMPLEMENT IMPROVEMENTS** action remains available for implementing verified findings from REVIEW & IMPROVE. Do not remove or silently change its contract.

### 6.3 Shared execution rules

- All buttons and typed commands must resolve to the same canonical operation and policy checks.
- A button performs the action its label advertises; if unavailable, show it as unavailable rather than pretending it ran.
- QUALITY CHECK is read/review only. Implementation is performed through the existing authorised implementation path.
- OPTIMISE must not expand product scope, change accepted contracts or weaken tests/security to improve apparent speed.
- COMPLETION REPORT is evidence-derived and read-only.
- RECOVER verifies current repository state and external effects before replaying any interrupted or non-idempotent action.
- No control grants new approval or bypasses the existing SYNTAX autonomy, signing, key custody, merge, release, security or platform safeguards.
- Keep the approved SYNTAX visual design and existing menu layout; add these as contextual controls without redesigning unrelated screens.

### 6.4 Efficient work loop

1. DEVELOPMENT resumes the highest-priority dependency-ready task.
2. Run focused verification and fix confirmed failures.
3. QUALITY CHECK reviews meaningful implementation stages and acceptance gaps.
4. IMPLEMENT IMPROVEMENTS addresses verified findings.
5. OPTIMISE performs worthwhile cleanup only when evidence supports a benefit.
6. COMPLETION REPORT records a milestone result when a meaningful gate is reached.
7. RECOVER restores from verified checkpoints if work is interrupted.
8. Return to DEVELOPMENT until the milestone is accepted or a genuine blocker/approval boundary is reached.

Do not run every control after every small change. Use them when they add value; avoid process overhead and repeated checks.

### 6.5 Implementation status

This is an accepted operating/UI specification update. It does not claim that new runtime buttons have already been implemented or visually deployed. Runtime work must follow the existing SYNTAX roadmap, current branch/integration process and approval rules. The existing green DEVELOPMENT control is the primary resume control; the other four are contextual supporting controls.

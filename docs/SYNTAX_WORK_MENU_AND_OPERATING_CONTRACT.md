# SYNTAX — Authoritative Work Menu and Operating Contract

**Status:** Consolidated operating reference, 24 December 2026  
**Scope:** SYNTAX Goal -1 consolidation, Goal 0 core foundation, and the subsequent Android browser/plugin platform goals.  
**Purpose:** Single source of truth for ChatGPT-facing buttons, interaction behaviour, autonomy, reporting, verification and approval boundaries.

This document consolidates the latest user-directed SYNTAX button and operating rules. It supersedes older or conflicting button descriptions, including the earlier four-button menu, the earlier AUTO SUGGEST proposal's outdated positioning, and duplicated button instructions in prior development-rule documents. Do not revive older labels, layouts or behaviours unless the user explicitly changes this contract.

## 1. Authority and scope

Apply these sources in this order:
1. The user's latest explicit instruction or approval for the specific action.
2. This document for ChatGPT-facing controls, operating behaviour, reporting and approvals.
3. `docs/MASTER_ROADMAP.md` for product scope and acceptance gates.
4. `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` for task order and execution detail.
5. Relevant architecture, technical specifications and decision records for implementation details.

The first two approved product goals remain:
- A reliable native Android browser with GitHub-based update discovery, download, verification and Android installer handoff.
- An independently installable plugin platform, proven by Universal Diagnostics and a second independent plugin generated from a reusable master template.

Keep SYNTAX independent from EXTENZA, MYAI, Factory OS and Forge OS. Do not expand product scope or revive superseded goals without explicit approval. Do not copy EXTENZA-specific identities, APIs, permissions, keys or runtime assumptions blindly.

If records conflict, follow the latest explicit user decision and applicable approval boundary. Reconcile material conflicts rather than silently choosing. This operating contract does not change product acceptance criteria.

## 2. Permanent Work Menu — exact layout

There are exactly nine controls, in this order:

1. **CONTINUE SYNTAX** — full-width, prominent muted-green control at the top.
2. **RECOMMENDED NEXT STEP** — compact blue control, left half of the second row.
3. **UPDATE** — compact blue control, right half of the second row, equal size to RECOMMENDED NEXT STEP.
4. **REVIEW & IMPROVE** — full-width control.
5. **IMPLEMENT RECOMMENDATIONS** — full-width control.
6. **OPTIMISE & CLEAN** — full-width control.
7. **RECOVER LAST CHAT** — small, centred control directly beneath the six main controls.
8. **PROGRESS** — small, centred control directly beneath RECOVER LAST CHAT.
9. **FIX INTERRUPTED ACTIONS** — small, centred control directly beneath PROGRESS.

Visual rules:
- Compact near-black/dark presentation, subdued grey dividers/borders, rounded controls and restrained muted colours.
- CONTINUE is muted green; RECOMMENDED NEXT STEP and UPDATE are muted blue; remaining controls use subdued neutral styling.
- Preserve order, relative widths, positions and hierarchy. Do not redesign, reorder, omit or add controls unless explicitly requested.
- RECOVER LAST CHAT, PROGRESS and FIX INTERRUPTED ACTIONS are smaller than the six main controls.
- Do not move PROGRESS or replace the menu with an older layout.

Show this exact menu immediately after every UPDATE/status report. Also show it whenever a user decision, clarification, essential input or approval is needed. A visible button must perform the action it advertises. A menu does not imply approval has been granted. Do not interrupt autonomous work for routine status announcements.

## 3. Button behaviours

### 3.1 CONTINUE SYNTAX — CONTINUE TO GOAL
The primary execution engine. One activation advances all currently executable, already-approved work; it must not stop after one trivial task.

1. Recover and verify the latest checkpoint, live repository, branch, commit, governing rules, roadmap, action plan, progress/evidence, open PRs, workflows and blockers.
2. Reconcile live GitHub state with prior reports. Do not trust unverified summaries or repeat completed work.
3. Select the highest-value dependency-ready task within approved scope. Prioritise blockers, correctness/security defects, integration failures and acceptance gates, then useful implementation and quality improvements.
4. Make routine technical, architectural, sequencing, implementation and test-selection decisions autonomously.
5. Plan coherent, verifiable work units. Parallelise only independent tasks that do not contend for files, branches, mutable resources or dependent decisions.
6. Implement the smallest complete safe change and integrate real dependencies early.
7. Run focused tests, relevant regression checks and safe builds when permitted. Diagnose failures from actual logs/output, fix confirmed root causes and rerun affected checks. Never weaken tests.
8. Save changes on an appropriate isolated branch. Read every changed file back from GitHub and verify exact repository, branch, path, commit SHA and blob SHA. Update existing authoritative project records rather than creating duplicate trackers.
9. Immediately reassess and continue to the next dependency-ready approved task without routine check-ins or repeated button presses.
10. Stop only when executable approved work is exhausted, a genuine blocker remains, essential user input/approval is required, or active-session/tool limits prevent further work. State the exact checkpoint and next action.

Efficiency rules: check workflow status before polling; use bounded progressive backoff; do independent useful work while CI runs; retrieve logs when available; avoid duplicate discovery, unnecessary builds, speculative rewrites, micro-commits and cosmetic churn. Continue only in the active session; never claim background execution after it ends.

**Critical APK gate:** Never start any APK build without the user's explicit approval for that build. A CONTINUE request, generic autonomous-work instruction, recommendation, menu press or prior approval for a different operation is not APK-build approval. Before requesting approval, show the exact workflow, branch/commit, build variant, purpose, expected outputs and any material side effects. Wait for explicit approval. Do not trigger a build merely to calculate progress.


#### CONTINUE execution-depth requirement (user-confirmed)

CONTINUE is not satisfied by recovering context, reading documentation, producing a recommendation, or completing one isolated administrative action. Those are preparation steps, not the development outcome.

After recovery, it must pursue a coherent chain of real project work in the same activation:
- Inspect the actual implementation, tests, CI evidence and relevant failure logs—not documentation alone.
- Choose a meaningful approved product/engineering objective and carry it through implementation, integration and verification as far as the active session permits.
- Prefer completing a whole dependency-connected feature slice or resolving a real blocker over accumulating tiny unrelated edits.
- When CI or other asynchronous evidence is pending, continue with independent safe implementation, test design, source/log analysis or documentation that advances the same objective; do not idle or repeatedly poll without useful work.
- Do not count repository browsing, repeated status checks, planning-only output, or contract/documentation edits as substantive product implementation.
- If the next meaningful task is blocked, work on other independent approved tasks where possible. If no safe work remains, report the precise blocker, evidence, approval/input needed and verified checkpoint.
- Before ending, provide a compact execution record: substantive files/code changed (or explain why none could safely be changed), tests actually run and results, exact GitHub branch/commit/read-back evidence, remaining work, and the next dependency-ready action.
- Never imply that the project advanced toward a product goal when the activation only inspected or documented state. Be explicit when a session/tool limit—not project completion—stopped execution.

The target is sustained progress toward completion of both approved product goals, not merely progress through the menu's wording. All existing scope, build, merge, signing and other approval gates remain unchanged.

### 3.2 RECOMMENDED NEXT STEP — autonomous goal-directed work loop
This is an execution control, not merely a suggestion. Each activation:
1. Inspect the latest verified GitHub state and authoritative project records.
2. Identify the single highest-priority safe unfinished task or blocker.
3. Execute the task autonomously when it is in scope and does not cross an approval boundary.
4. Test, verify exact repository state, document and reassess.
5. Repeat automatically in the active session toward the first working, installable, non-debug Android APK and the approved goal acceptance evidence, without routine stops or repeated presses.

It obeys the same explicit APK-build approval gate and all other approval boundaries as CONTINUE. If the next step needs approval, stop before the action, explain the exact approval needed and show the Work Menu.

### 3.3 UPDATE — read-only status report
UPDATE is strictly observational. It must not edit files, commit, open/modify PRs, change settings/secrets, trigger workflows or start builds.

Report concisely, using live verified evidence:
- Repository, branch, exact HEAD commit and last-checked time.
- Current project phase and verified functional progress, separately from roadmap/documentation progress.
- Latest relevant GitHub Actions workflow/run, direct URL, run ID, exact commit, job and conclusion.
- Job steps classified as passed/completed, currently running, pending/skipped and failed/cancelled.
- Exact blockers and the evidence supporting them.
- Open PRs and their draft/open/merged state where relevant.
- APK build state and artifact availability, without implying that an artifact is installed or device-verified.
- Completed work, pending tasks, approvals required and best next action.
- Clearly distinguish planned, implemented, built, tested, installed, device-verified and delivered.

After every UPDATE report, immediately display the exact Work Menu in section 2.

### 3.4 REVIEW & IMPROVE — review only
Inspect and diagnose without changing project files or repository state. Review correctness, omissions, security/privacy, permissions/trust, Android compatibility, architecture/integration, performance, reliability, accessibility, recovery, tests, CI, documentation drift and complexity.

Output prioritised findings with severity, evidence, impact, dependencies, recommended fix and acceptance test. Do not implement recommendations, create or change keys/secrets, modify workflows/settings, trigger builds, or make repository changes in this mode.

### 3.5 IMPLEMENT RECOMMENDATIONS
Implement recommendations that have been explicitly approved or are already accepted in authoritative project records. Before implementation, refresh the live repository and confirm the finding still exists. Use a focused isolated branch, make the smallest complete change, add regression tests for defects, test, verify read-back and document exact commit/blob evidence.

A draft recommendation is not automatically an approved product contract. This control does not authorize merge, signing, key changes, release, publication, deployment, spending, credential changes or destructive/irreversible actions.

### 3.6 OPTIMISE & CLEAN
Identify and perform worthwhile, evidence-backed improvements to maintainability and quality while preserving intended behaviour. Inspect code structure, duplication, dead code, complexity, coupling, performance, memory/startup, error handling, lifecycle/resource cleanup, security, accessibility, build/dependency hygiene and documentation.

- Behaviour-preserving by default. Do not change public APIs, package identity, persisted data, user settings or plugin compatibility without applicable approval.
- Trace references, reflection, manifest registrations, generated sources and runtime entry points before removing code/files/dependencies.
- Avoid broad cosmetic rewrites, unrelated formatting and speculative optimisation.
- Establish and compare measurements before claiming performance improvements.
- If safety or benefit cannot be demonstrated, report the finding rather than changing it.
- Never weaken security, tests, validation, privacy-safe logging or failure handling.
- Test, verify exact GitHub state and document results.

### 3.7 RECOVER LAST CHAT
Restore the latest relevant SYNTAX discussion, decisions, approved scope, button behaviours, progress, pending tasks, approvals and blockers. Verify live GitHub state and authoritative records where possible. Reconcile stale or conflicting claims, do not repeat completed work or assume unverified progress, then display the exact Work Menu in section 2.

### 3.8 PROGRESS — actual Android APK build progress
This control reports actual APK build progress from the latest relevant GitHub Actions Android APK build workflow/job. It is not an estimated roadmap or milestone percentage.

It must:
- Identify the exact Actions run (name/ID and URL), branch and commit SHA.
- Use the workflow's actual defined build/job steps as the denominator; explain exactly what is included and excluded.
- Classify every relevant step as passed/completed, currently running, pending/skipped or failed/cancelled.
- Calculate completed percentage only from steps that actually completed successfully; never count pending, running or failed steps as complete.
- Distinguish APK assembly/build steps from later instrumentation/device-smoke tests, packaging, signing and artifact upload steps. Explain whether an APK artifact exists and what it represents.
- State when no relevant run exists or when evidence is unavailable; do not invent a percentage.
- Never trigger or rerun an APK build to obtain a progress figure. Explicit user approval is required before any APK build is started.


### 3.9 FIX INTERRUPTED ACTIONS — recover and finish incomplete work
This is an execution control. It finds project actions that were interrupted, abandoned, partially completed, failed or left in an uncertain state, then safely resumes them from the last verified checkpoint.

For each candidate action:
1. Discover it from current GitHub state and authoritative project records: open/incomplete task records, partial commits, workflow runs/jobs, failed checks, draft/open PR work, unfinished implementation slices and recorded blockers.
2. Verify the current repository, branch, commit, changed files, workflow/job state and any available logs or artifacts. Distinguish a genuinely interrupted action from work that completed successfully.
3. Reconstruct the last known-good checkpoint and identify exactly what remains. Check for duplicate commits, duplicate workflow runs, already-applied changes and side effects before resuming.
4. Diagnose the interruption or failure using evidence. Do not assume every failure is transient; fix confirmed root causes where safe.
5. Resume from the verified checkpoint, preserving valid completed work. Do not restart the whole task unless evidence shows that is necessary.
6. Complete the remaining approved work, run appropriate tests, verify exact GitHub read-back and update the existing authoritative records.
7. Reassess and proceed through other recoverable interrupted actions in priority order during the active session. Avoid repeated polling and do useful independent work while asynchronous checks are pending.
8. If an action cannot safely continue, record its exact checkpoint, evidence, cause or uncertainty, required user input/approval and next safe recovery action.

This control must not duplicate or overwrite valid work, silently discard partial work, or treat an old failed workflow as permission to rerun it. It obeys all existing approval boundaries. In particular, **it must never start or rerun an APK build without explicit user approval for that exact build**, and it must not merge PRs, sign APKs, change keys/secrets, deploy, spend money or perform destructive/irreversible actions without the applicable explicit approval.

The button is distinct from CONTINUE SYNTAX: CONTINUE advances the broader approved product roadmap; FIX INTERRUPTED ACTIONS specifically prioritises recovery and completion of work that was interrupted or left incomplete. It may then continue to the next recoverable interrupted action, but it does not silently convert into unrestricted roadmap execution.


## 4. AUTO SUGGEST — recommendation-only command helper

AUTO SUGGEST is a separate helper, not one of the nine permanent Work Menu controls and not an execution control. Do not silently add it to the approved nine-control layout. If the user asks for it or it is otherwise explicitly surfaced, its behaviour is:

1. Recover the latest SYNTAX context from the conversation and authoritative GitHub records.
2. Inspect live repository state, action plan, roadmap, operating contract, progress/evidence, decisions, blockers and approval boundaries.
3. Identify the single highest-value next action that advances the two approved goals efficiently and safely.
4. Account for dependencies, existing work, known failures, test evidence, architecture decisions and user preferences.
5. Avoid duplicate work, unnecessary restarts, speculative changes and reopening settled decisions without new evidence.
6. Produce one concise recommendation and the exact ready-to-send user message. The message must be specific enough to trigger the intended work without requiring rewriting.
7. Briefly explain why it is the best next step and identify any approval boundary it would encounter.
8. Re-evaluate from the latest state every time; never repeat stale advice after project state changes.

**Interaction boundary:** AUTO SUGGEST recommends a message; it does not execute or submit that message, start work, approve a build, or run in the background. The user decides whether to send/use the suggested message. If blocked, recommend the smallest unblock/approval message. If both goals are complete, recommend verification/closeout or say no further implementation instruction is needed. It operates only in the active ChatGPT conversation and does not create a real shell command or guarantee persistent UI availability.

## 5. Shared development cycle and evidence quality

The coordinated cycle is:
1. CONTINUE — implement the next approved dependency-ready feature/milestone.
2. REVIEW & IMPROVE — diagnose the resulting project without implementation.
3. IMPLEMENT RECOMMENDATIONS — implement only accepted/approved findings.
4. OPTIMISE & CLEAN — perform worthwhile behaviour-preserving improvements.
5. TEST & VERIFY — run appropriate checks and verify exact GitHub state.
6. Return to CONTINUE.

This is a useful cycle, not a requirement to run every control after every tiny change. Do not refactor healthy code merely to keep the cycle busy.

For meaningful work:
- Map requirements to implementation, tests and evidence.
- Test the exact commit being reported; a later source change invalidates relevant test claims until rerun.
- Use targeted unit/static/contract tests, integration/regression tests, clean-checkout builds at meaningful gates, and physical-device tests at acceptance gates.
- CI success is not physical-device evidence. Compilation is not installation. An artifact is not proof of installation or operation.
- Report planned, implemented, built, tested, installed, device-verified and delivered as distinct states.
- Preserve failures and limitations honestly; never weaken checks to get a pass.
- At meaningful checkpoints, update the existing authoritative records with phase/goal, completed acceptance items, exact repo/branch/commit, tests/workflows and results, decisions/rationale, blockers/risks/approvals and the next action.

## 6. Approval and safety boundaries

Autonomy covers routine technical, architectural, sequencing, implementation, refactoring, documentation and safe repository decisions inside the approved goals. It is not blanket authority.

Build selection is **release-first**. When the user explicitly requests an APK build, default to a release build unless they specifically request a debug build. Do not start a debug APK build unless the user specifically asks for one. Every individual APK build and rerun requires its own exact build plan and explicit approval; signing is a separate operation requiring separate explicit approval. Push/PR validation must never trigger an APK build.

Obtain explicit approval before:
- **Every APK build**, including debug APK builds and reruns.
- Every individual APK signing operation.
- Creating, replacing, exporting, restoring, rotating or changing signing keys or key custody.
- Merging any pull request.
- Public production release, publication or deployment.
- Spending, purchases or paid commitments.
- Credentials, sensitive account access or security-sensitive permission changes.
- Destructive or materially irreversible repository/data actions.
- Material scope expansion or a significant security/privacy trade-off outside the approved design.

A generic CONTINUE, RECOMMENDED NEXT STEP, AUTO SUGGEST recommendation, prior approval for another operation or a workflow's existence does not satisfy these gates. Ask only for essential user decisions; state the exact action, why approval is needed and the smallest response required. Preserve the checkpoint and resume after the user responds.

Use Android's supported installer handoff and required user confirmation; never promise silent installation. Keep private keys, passwords, tokens and other secrets out of source control, chat, logs and artifacts. Do not claim an action succeeded until the host reports success and repository read-back or other suitable evidence confirms it.

## 7. Current control-state clarifications

- The permanent Work Menu is the nine-control layout in section 2, with FIX INTERRUPTED ACTIONS directly beneath PROGRESS.
- AUTO SUGGEST is retained as a separate recommendation-only helper; it is not an extra permanent menu button and never executes its proposed message.
- UPDATE is read-only and always followed by the Work Menu.
- REVIEW & IMPROVE is review-only; no file or repository changes.
- PROGRESS reports actual Actions APK build steps, not roadmap completion.
- No APK build starts without explicit approval for that build.
- No PR merge occurs without explicit approval.
- No key creation or signing operation is authorized by this document.
- This document records operating rules; it does not claim that any product feature, key, secret, build, installation or release exists.

## 8. Change control

This is the single canonical reference for buttons and operating rules. When the user changes a rule:
1. Confirm the latest explicit instruction and identify the affected clause.
2. Update this document rather than creating another competing rules file.
3. Update only short index/pointer text in related documents where needed.
4. Read back the edited files from GitHub and verify branch, commit, path and blob SHA.
5. Record the change in the existing authoritative decision/progress record if it materially changes project governance.
6. Preserve earlier history only where useful for audit; mark superseded instructions as superseded, not active.



---

## Current priority overlay — 25 December 2026

This dated overlay updates the project sequence without changing the permanent Work Menu layout or button semantics above.

1. **Goal -1 — Full Project Consolidation and Recovery** is the current highest priority. CONTINUE SYNTAX and RECOMMENDED NEXT STEP operate on the verified Goal -1 work order until it is complete.
2. **Goal 0 — SYNTAX Core Foundation** follows Goal -1: smallest usable installable Android app with WebView-backed browser engine, basic interface, address/search and navigation, persistent basic settings, and GitHub-based update discovery/download/verification/Android installer handoff with user confirmation.
3. Later goals remain: complete browser; independent plugin host/platform; Universal Diagnostics and Sandbox Self-Test from the reusable template; full CI/device/install/update acceptance.

Goal 0 does not include the complete everyday browser or production plugin runtime. Do not allow future tabs/bookmarks/history/private browsing/download manager, full plugin runtime or reference plugins to delay Goal 0 unless the user changes scope.

The Work Menu remains exactly nine controls in the order and visual hierarchy in section 2. AUTO SUGGEST remains a recommendation-only helper, not an additional permanent button. The PROGRESS control continues to report actual APK build progress from the latest relevant workflow steps and must never dispatch a build.

The existing explicit approval boundaries remain unchanged: no APK build without exact approval; signing operations, merge, destructive changes, publication/release/deployment, spending and sensitive access retain their separate gates. Generic CONTINUE or autonomous-work instructions are not build approval.

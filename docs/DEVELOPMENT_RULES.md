# SYNTAX — Development Rulebook

**Status:** Owner-requested working standard, recorded 2026-12-24  
**Applies to:** SYNTAX browser and its coordinated plugin-platform work  
**Authority:** This rulebook governs how work is carried out. The Master Roadmap and FIRST_TWO_GOALS_ACTION_PLAN remain the authoritative product scope, execution sequence and acceptance criteria. This rulebook does not create new product goals or override explicit approvals.

## 1. Mission and scope

Deliver the first two approved SYNTAX goals:
1. A reliable native Android browser with GitHub-based update discovery, download, verification and Android installer handoff.
2. An independently installable plugin platform, proven by Universal Diagnostics and a second independent plugin generated from a reusable master template.

Keep SYNTAX independent from EXTENZA, MYAI, Factory OS and Forge OS. EXTENZA is a source of lessons, not an implementation to copy blindly. Preserve the dark interface with restrained purple accents. Do not expand scope before the first two goals pass their acceptance gates.

## 2. One source of truth

- `docs/MASTER_ROADMAP.md` defines product scope, phases and high-level acceptance gates.
- `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` is the detailed execution plan and task order.
- This rulebook defines working behaviour, quality controls, autonomy and the AUTO SUGGEST interaction.
- Keep progress, decisions, blockers and evidence in the existing authoritative project records where practical. Do not create duplicate trackers or documents for the same purpose.
- If documents conflict, preserve explicit user approvals and security boundaries first; the browser-owned SYNTAX contract and action plan govern technical scope and sequence. Record and resolve material conflicts rather than silently choosing a convenient interpretation.

## 3. Recover before acting; never restart unnecessarily

At the beginning of resumed work:
1. Read the current rulebook, Master Roadmap, action plan and relevant progress/decision records.
2. Inspect the live repository, branch, current commit and relevant files.
3. Identify the latest verified checkpoint, completed acceptance items, open work, blockers and approvals.
4. Continue from that checkpoint. Do not redo completed work or assume a prior unverified claim is true.
5. If the repository differs from the recorded checkpoint, inspect and reconcile the difference before editing.

Preserve known-good code and commits. No unnecessary resets, rewrites, rebuilds or repeated discovery. A failed attempt must produce a diagnosis; do not repeat the same failed action without a reason.

## 4. Decide, execute, integrate and verify

For each meaningful task:
1. Select the highest-value task that is within the approved scope and respects dependencies.
2. Inspect the affected code and interfaces before changing them.
3. Make the smallest complete change that solves the confirmed requirement or defect.
4. Integrate it with the real dependent components early; avoid large disconnected components.
5. Run appropriate tests, inspect failures and fix root causes rather than stacking speculative patches.
6. Re-run relevant regression checks after fixes.
7. Verify the exact resulting commit and changed files.
8. Update the existing progress/evidence record and move to the next approved task.

Prefer complete, independently verifiable stages over excessive micro-stages. Measure progress by verified working functionality, not document volume, code volume or tasks marked complete.

## 5. Foundation decisions and prevention of rework

- Complete the essential architecture and compatibility review as one coherent foundation gate before substantial implementation.
- Evaluate consequential choices with evidence, trade-offs, Android compatibility, security implications, integration impact and a clear recommendation.
- Review the browser engine, module boundaries, storage/migration, updater, signing continuity design, plugin threat model, runtime/isolation limits, permission broker, versioned host API, package format, lifecycle, UI integration and test strategy as one connected system.
- Resolve critical interface and dependency questions before dependent implementation begins.
- Once a decision is accepted, treat it as stable. Reopen it only when new evidence, a demonstrated defect, a material platform change or a genuine security/compatibility issue justifies reconsideration.
- Do not prematurely freeze details that need prototype evidence. Version contracts deliberately and define compatibility and migration rules so they can evolve safely.
- The browser repository owns the authoritative SYNTAX host contract. The separate plugin repository must be reviewed against it; EXTENZA-specific IDs, APIs, permissions, publisher identity, runtime assumptions and keys must not be copied blindly.

## 6. Testing and evidence

Use risk-based testing at the appropriate level:
- Targeted unit/static/contract tests while developing.
- Integration and regression tests when components or interfaces change.
- Clean-checkout builds and reproducibility checks at meaningful gates.
- Physical Android device, install/update/recovery and end-to-end plugin tests at acceptance gates.
- Independent review or automated checks for important security and compatibility requirements.

Map each acceptance requirement to implementation, test and evidence. Test the exact commit being reported. Any later source change invalidates the relevant test claim until checks are rerun. Do not weaken tests or bypass checks merely to obtain a pass.

Always distinguish planned, implemented, built, tested, installed, device-verified and delivered. A successful compile is not proof of installation or device acceptance. CI is not physical-device evidence. Record failures and limitations honestly, including what was not tested.

## 7. Integration, CI and recovery efficiency

- Establish the minimum useful Android project/build pipeline and safe CI early enough to expose integration problems, without over-engineering CI before it provides value.
- Keep CI least-privilege. Do not allow ordinary validation workflows to sign or publish releases.
- Test components together as soon as their interfaces exist.
- Diagnose failures from reproducible evidence and logs. Fix the root cause where possible.
- Use bounded retries for transient failures; change strategy when an attempt fails. Preserve the last known-good commit and useful failure evidence.
- If blocked, state the exact blocker, what was verified, what was attempted and the smallest action needed to unblock. Do not repeatedly ask the user for routine decisions.


### 7.1 APK build and GitHub Actions usage policy — owner-approved

The user's priority is a proper, installable SYNTAX release APK. GitHub Actions minutes and limited build opportunities must not be wasted on unnecessary debug builds or repeated trial runs.

- **Release-first:** Prioritise preparing and delivering a properly built, signed, verified, installable release APK. Do not substitute repeated debug APK builds for release readiness.
- **Debug-build restriction:** Do not start a debug APK build unless the user specifically requests that debug build. Debug builds are not the default validation path and must not be used as speculative trial runs.
- **Pre-CI readiness:** Before consuming a GitHub Actions run, complete the source fixes and all practical local/static checks, inspect the workflow and its triggers, confirm the intended branch and exact commit, and check that the run is ready to provide meaningful evidence. Do not dispatch a build merely to discover avoidable source or workflow errors.
- **Consolidated execution:** Where practical, prepare one deliberate CI run that performs the required release assembly, the explicitly approved signing operation, APK integrity/metadata/signature verification, and relevant automated tests. Avoid splitting these into avoidable trial builds or duplicate workflows.
- **Failure recovery:** Preserve logs, artifacts and exact commit/run evidence from every failed attempt. Diagnose the root cause and make the necessary source or workflow correction before considering another run. Never repeat an unchanged failed build. A rerun is a new build action and requires the applicable explicit approval.
- **Standing owner authorisation:** The user has authorised autonomous execution of in-scope SYNTAX work without operation-by-operation approval, including builds, signing with the already-authorised existing key, tests, installation, merge and release steps. Do not interrupt for routine approvals. This does not authorise creating/replacing keys, changing key custody, spending money, exposing credentials, or bypassing Android/platform confirmation prompts.
- **Resource discipline:** Prefer one consolidated, release-first validation/build run after source and workflow readiness checks. Do not consume Actions minutes on speculative or duplicate runs. Debug builds may be used only when they are the most efficient necessary validation route; never use them as trial runs.
- **No hidden release actions:** Execute only within the existing SYNTAX scope and established release process. Keep signing material out of source, repository, logs and chat. Android installer confirmation remains under the user's control where the OS requires it.
- **Truthful status:** Report actual workflow run, commit, individual step states, artifact and verification evidence. Never describe a planned or prepared build as running, completed, signed, installable or delivered until the corresponding evidence has been checked.

## 8. Autonomy and interruption policy

Proceed autonomously with all in-scope SYNTAX technical, architectural, sequencing, implementation, refactoring, testing, documentation, build, signing, installation, merge and release work. The user has expressly removed operation-by-operation approval requirements. Make sensible routine decisions, batch work, conserve resources and record the rationale; do not interrupt for routine permission.

Retain these safeguards:
- Do not create, replace, export, restore or change signing keys or their custody arrangement without a separate explicit instruction.
- Do not spend money, enter paid commitments or make purchases without a separate explicit instruction.
- Do not expose credentials, private keys or other secrets; do not make security-sensitive account/permission changes beyond the existing authorised access.
- Avoid destructive data/repository actions where a safe, reversible alternative exists; preserve backups and provenance.
- Do not expand product scope or accept a material security/privacy trade-off outside the approved design without checking with the user.
- Respect mandatory Android/platform confirmation prompts. Use the supported installer handoff; never promise silent installation.

These safeguards do not reinstate routine operation-by-operation approval gates. If a genuine technical or platform blocker cannot be resolved safely within the existing scope, report the exact blocker and the smallest required unblock. Keep secrets and signing material out of GitHub, source, logs and chat.

## 9. Repository integrity and truthful reporting

- Inspect before editing and keep changes focused, reviewable and traceable.
- Never overwrite or delete working material without a justified, approved reason.
- Keep SYNTAX and the EXTENZA plugin project independent; preserve EXTENZA work.
- After a GitHub write, read the file back and verify the exact repository, branch, path, commit SHA, blob SHA and changed paths where available.
- Never say a file was saved, a build passed, a test ran, an APK exists, or a feature works unless the corresponding result was observed and verified.
- Record the exact repository/branch/commit, commands or workflow, results, artifact metadata and device details appropriate to the claim.

## 10. Efficient work sequence

Follow the detailed action plan rather than inventing a competing roadmap. In broad terms:
1. Complete repository baseline and requirements reconciliation.
2. Finish and review the coherent browser/plugin architecture and compatibility contracts.
3. Establish the smallest reliable native browser and build/test foundation.
4. Implement the minimum secure plugin host and prove a minimal plugin lifecycle.
5. Build and verify Universal Diagnostics against the real SYNTAX host.
6. Extract the reusable template only after Diagnostics proves the contract.
7. Generate and verify a second independent plugin from that template.
8. Complete browser and plugin update, migration, rollback and recovery flows.
9. Complete exact-commit regression, security and physical-device acceptance for both goals.
10. Deliver only verified personal-use artifacts and evidence.

Do not skip dependencies or mark a gate complete because documentation exists.

## 11. AUTO SUGGEST button — user-facing command helper

**Purpose:** AUTO SUGGEST helps the user choose the best next message to send. It is a recommendation button, not an execution or background-work button.

When activated, it must:
1. Recover the latest available SYNTAX context from the current conversation and authoritative GitHub records.
2. Inspect the current verified repository state, action plan, roadmap, rulebook, progress, decisions, blockers and approval boundaries. Do not rely on stale conversation summaries when live verification is available.
3. Identify the single highest-value next action that advances the two approved goals efficiently and safely.
4. Account for dependencies, existing work, known failures, test evidence, architecture decisions and the user's autonomy preferences.
5. Avoid duplicate work, unnecessary restarts, speculative changes and reopening settled decisions without new evidence.
6. Produce one concise recommendation and the exact ready-to-send message the user should write next. The message must be specific enough to trigger the intended work without requiring the user to rewrite it.
7. Explain briefly why this is the best next step and identify any approval boundary it would encounter.
8. Re-evaluate from the latest state each time; never keep suggesting a stale instruction after project progress changes.

**Interaction contract:**
- Button label: **AUTO SUGGEST**.
- Its output is the recommended next user message, not a command that silently starts work.
- The user chooses whether to send/use the suggested message.
- The suggested message must preserve all SYNTAX rules and approval boundaries.
- If there is a genuine blocker or approval needed, recommend the smallest unblock/approval message rather than pretending normal work can proceed.
- If both goals are complete, recommend a verification/closeout message or state that no further implementation instruction is needed.
- The button operates in the active ChatGPT conversation only. It does not run in the background, guarantee persistent UI availability, or create a real shell command.

## 12. Continuity and completion

At meaningful checkpoints, preserve a concise record of:
- Current phase and goal.
- Completed acceptance items.
- Exact repository, branch and commit.
- Tests/builds actually performed and results.
- Decisions and rationale.
- Blockers, risks and approvals required.
- The single best next action.

When work pauses, provide a clear resume instruction/button where supported. Continue from the verified checkpoint rather than restarting. Provide a final evidence-based report when the requested goal is complete or a genuine blocker/approval boundary requires stopping.


## 13. Unified fast-and-safe execution standard — owner accepted 2026-12-28

**Operating principle: Finish. Verify. Deliver.** This consolidates the user's latest direction into the existing SYNTAX rulebook; it does not create a separate development system or change the two approved product goals.

### 13.1 Start from verified context
Before work, recover this rulebook, `docs/MASTER_ROADMAP.md`, `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`, current progress/decision records, live repository state, active branch/commit and latest trustworthy checkpoint. Reconcile differences before editing. Do not repeat verified work or trust unverified conversational claims over repository evidence.

### 13.2 Fast execution
- Choose the shortest practical route that satisfies the approved acceptance criteria.
- Make routine technical, sequencing and reversible implementation decisions autonomously within the user's existing SYNTAX authorisation.
- Work in small, coherent, reviewable changes; integrate real dependencies early.
- Prioritise critical-path blockers, correctness/security defects, integration and acceptance gates before cosmetic work.
- Reuse sound existing code and tests; avoid duplicate systems, unnecessary rewrites, repeated unchanged checks and speculative optimisation.
- Parallelise only genuinely independent work; serialize shared-file, branch and dependency conflicts.
- Keep product scope frozen to the two approved SYNTAX goals. No unrelated features or redesigns.

### 13.3 Quality and protection
Preserve existing contracts, compatibility, user data, browser behaviour and plugin isolation. Protect credentials and signing material. Prefer reversible changes and preserve known-good checkpoints. Diagnose test failures rather than weakening or bypassing checks. Consider lifecycle, cancellation, cleanup, error handling, resource limits and recovery where relevant. The existing SYNTAX autonomy and approval policy in Sections 8–9 remains authoritative; this section does not add approval gates or grant authority beyond it.

### 13.4 Evidence ladder
Report these as separate states: source review; focused tests; regression tests; integration; build/package verification; runtime acceptance; physical-device acceptance; signing/release; and actual update/install acceptance. Passing one gate does not prove a later gate. Test the exact commit being reported. Record run IDs/URLs, exact commit, artifacts and device evidence where applicable. Never claim a build, test, signature, installation, publication or device result without observed evidence. Label estimates as estimates and do not invent an overall percentage without agreed weighting.

### 13.5 Checkpoints and interruption
At meaningful milestones and before risky transitions, update the existing authoritative progress/checkpoint record with completed work, exact branch/commit, evidence, unfinished work, blockers and the next eligible action. Read back changes to verify saves. Keep routine work uninterrupted; interrupt only for genuine blockers, essential missing information or the existing approval/security boundaries. Do not claim background work after the active session ends. Never ask the user to run technical commands they cannot perform.

### 13.6 Completion
A milestone is complete only when its defined acceptance criteria and required evidence are satisfied. Finish with a concise report of completed items, exact evidence, limitations, remaining blockers and next action. When paused, retain a clear resume route to the same milestone and latest verified checkpoint.


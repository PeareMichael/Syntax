# SYNTAX — Development Rulebook

**Status:** Owner-requested working standard; reconciled for Goal -1, Goal -0.5 and Goal 0 on 2026-12-25  
**Applies to:** SYNTAX browser and its coordinated plugin-platform work  
**Authority:** This rulebook governs how work is carried out. The Master Roadmap and FIRST_TWO_GOALS_ACTION_PLAN remain the authoritative product scope, execution sequence and acceptance criteria. This rulebook does not create new product goals or override explicit approvals.

## 1. Mission and scope

Deliver the approved SYNTAX roadmap in order:
1. **Goal -1 — Full Project Consolidation and Recovery:** preserve, audit, reconcile and consolidate all existing project work before selecting an implementation baseline.
2. **Goal -0.5 — Two-Device Parallel Development Plan:** complete device/repository boundaries, contract versioning, independent work packages and integration gates before implementation.
3. **Goal 0 — SYNTAX Core Foundation:** smallest usable installable Android app with a working WebView-backed browser engine, basic browser UI, address/search and navigation, persistent basic settings, and GitHub update discovery/download/verification/Android installer handoff with user confirmation.
3. **Later goals:** complete Android browser; independent plugin host/platform; Universal Diagnostics and Sandbox Self-Test from a reusable template; full CI/device/install/update acceptance.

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

- Complete the essential architecture and compatibility review as one coherent foundation gate before substantial full-browser/plugin implementation. Goal 0 may proceed with the accepted minimum WebView-backed browser foundation and updater path; it must not wait for a production plugin runtime.
- Evaluate consequential choices with evidence, trade-offs, Android compatibility, security implications, integration impact and a clear recommendation.
- For Goal 0, use Android System WebView behind a replaceable internal engine boundary. For the later complete browser, retain evidence-led engine reconsideration.
- Review the broader module boundaries, storage/migration, updater, signing continuity design, plugin threat model, runtime/isolation limits, permission broker, versioned host API, package format, lifecycle, UI integration and test strategy as one connected system before third-party plugin execution.
- Resolve critical interface and dependency questions before dependent implementation begins.
- Once a decision is accepted, treat it as stable. Reopen it only when new evidence, a demonstrated defect, a material platform change or a genuine security/compatibility issue justifies reconsideration.
- Do not prematurely freeze details that need prototype evidence. Version contracts deliberately and define compatibility and migration rules so they can evolve safely.
- The SYNTAX repository owns the authoritative browser host, host contract, schemas, fixtures, SDK/interface definitions and shared validation tools. Plugin implementation source and its independent package/release pipeline will live in a separate repository selected during Goal -0.5. The repository candidate `PeareMichael/-Adim-diagnostics-plugin` is not selected until audited. Plugins remain independently packaged, versioned, installed, updated and removed. EXTENZA-specific IDs, APIs, permissions, publisher identity, runtime assumptions and keys must not be copied blindly.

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
- Build selection is release-first: when an APK build is explicitly requested, use a release build by default. Do not start a debug APK build unless the user specifically requests a debug build. Every APK build still requires its own exact build plan and explicit approval; signing requires separate explicit approval. Push/PR validation must never trigger an APK build.
- Test components together as soon as their interfaces exist.
- Diagnose failures from reproducible evidence and logs. Fix the root cause where possible.
- Use bounded retries for transient failures; change strategy when an attempt fails. Preserve the last known-good commit and useful failure evidence.
- If blocked, state the exact blocker, what was verified, what was attempted and the smallest action needed to unblock. Do not repeatedly ask the user for routine decisions.

## 8. Autonomy and interruption policy

Proceed autonomously with routine technical, architectural, sequencing, implementation, refactoring, testing, documentation and safe repository decisions inside the approved goals. Make the sensible choice and record the rationale; avoid routine progress interruptions.

Pause and obtain explicit approval before:
- Creating, replacing, exporting, restoring or changing signing keys or their custody arrangement.
- Every individual signing operation.
- Spending, paid commitments or purchases.
- Credentials, sensitive account access or security-sensitive permission changes.
- Destructive or materially irreversible repository/data actions.
- Public production release, publication or deployment.
- Material scope expansion or a significant security/privacy trade-off outside the approved design.
- Any genuine blocker that cannot be resolved safely within the approved scope.

A plan, command, button or autonomous-work request does not override these boundaries. Android app updates must use the supported installer handoff and any required user confirmation; never promise silent installation. Keep secrets and signing material out of GitHub, source, logs and chat.

## 9. Repository integrity and truthful reporting

- Inspect before editing and keep changes focused, reviewable and traceable.
- Never overwrite or delete working material without a justified, approved reason.
- Keep SYNTAX and the EXTENZA plugin project independent; preserve EXTENZA work.
- After a GitHub write, read the file back and verify the exact repository, branch, path, commit SHA, blob SHA and changed paths where available.
- Never say a file was saved, a build passed, a test ran, an APK exists, or a feature works unless the corresponding result was observed and verified.
- Record the exact repository/branch/commit, commands or workflow, results, artifact metadata and device details appropriate to the claim.

## 10. Efficient work sequence

Follow the detailed action plan rather than inventing a competing roadmap. In broad terms:
1. Complete Goal -1 repository inventory, preservation, reconciliation and consolidation.
2. Complete the accepted Goal -0.5 two-device plan, including selecting/auditing the separate plugin repository and defining the versioned host-contract boundary.
3. Implement and verify Goal 0's minimum installable browser, persistent settings and GitHub update/installer path.
4. Complete the broader browser feature set and its compatibility/update acceptance.
5. Implement the plugin host/runtime in SYNTAX only after its contract, trust, package admission and runtime gates are evidenced; develop the reference plugin in the selected separate repository.
6. Build and verify Universal Diagnostics as the first independent plugin.
7. Extract the reusable template only after Diagnostics proves the contract.
8. Generate and verify Sandbox Self-Test as the second independent plugin.
9. Complete plugin update, migration, rollback and recovery flows.
10. Complete exact-commit regression, security and physical-device acceptance for each goal.
11. Deliver only verified personal-use artifacts and evidence.

Do not skip dependencies or mark a gate complete because documentation exists.

## 11. Button and AUTO SUGGEST authority

All current button and AUTO SUGGEST behaviours are defined only in [SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md](SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md). This canonical contract supersedes older helper instructions; do not maintain duplicate definitions here.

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


## 13. User-facing controls and operating contract

The canonical and current ChatGPT-facing Work Menu, AUTO SUGGEST behaviour, autonomy model, reporting rules, progress calculation and approval boundaries are maintained in [SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md](SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md).

That document supersedes all earlier button descriptions and duplicate button rules. Do not use the legacy four-button/AUTO SUGGEST layout or the former button behaviours. The first two product goals, technical scope and acceptance criteria remain governed by the Master Roadmap and FIRST_TWO_GOALS_ACTION_PLAN.

This rulebook continues to govern general engineering quality, testing, repository integrity and continuity in sections 1–10. If a working-behaviour detail is duplicated here or conflicts with the canonical operating contract, use the canonical contract and reconcile the documentation rather than maintaining parallel versions.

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


## 11. User-facing development buttons and code quality

The four permanent actions and their operating rules are defined in [DEVELOPMENT_BUTTONS_AND_CODE_QUALITY.md](DEVELOPMENT_BUTTONS_AND_CODE_QUALITY.md): CONTINUE, REVIEW & IMPROVE, IMPLEMENT IMPROVEMENTS and CLEAN & OPTIMISE. Use the coordinated cycle and quality-report requirements there. CLEAN & OPTIMISE is behaviour-preserving by default; do not refactor without evidence or run it merely for cosmetic churn.

## 13. CONTINUE button — maximum practical autonomy

**Purpose:** CONTINUE is the execution control for approved SYNTAX work. It should do as much useful work as safely possible without routine user input.

When CONTINUE is selected:
1. Recover and verify the latest repository, branch, commit, project rules, action plan, progress records, workflow results and exact checkpoint before acting.
2. Continue the highest-priority unfinished task already authorised by the first-two-goals plan. Do not ask the user to choose routine technical, implementation, testing, troubleshooting or sequencing details.
3. Independently make ordinary engineering decisions, implement in-scope changes, run relevant tests, diagnose evidence-backed failures, fix confirmed causes, rerun regression checks and document the outcome.
4. When a task passes its evidence gate, proceed directly to the next dependency-ready approved task in the same active work session. Do not stop merely to announce routine completion or request permission for an already-approved next step.
5. Keep the user-facing project controls available at checkpoints: CONTINUE SYNTAX, REVIEW & IMPROVE, and OPTIMISE & CLEAN. CONTINUE remains the autonomous execution action; review/recommendation actions do not silently implement unapproved proposals.
6. Ask for input only when a specific decision genuinely belongs to the user or work cannot safely proceed without missing information. State the exact decision, why it matters, and the smallest required response. After the user answers, resume from the recorded checkpoint without restarting.
7. Pause for all approval boundaries in section 8, including signing/key operations, merge, release/publication/deployment, spending, sensitive access, destructive/irreversible actions and material scope changes. CONTINUE does not grant blanket approval for these actions.
8. Do not imply background execution or continuous monitoring after the active session ends. Work only while the active interaction and available tools permit; report pending work accurately.

**Default:** If no user input or approval is required, keep working autonomously through the approved plan. No routine check-in is required between safe, in-scope tasks.

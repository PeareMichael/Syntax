# SYNTAX — Device 2 Updated Autonomous Handoff

**Workstream:** Built-in SYNTAX Plugin Management System (PMS)  
**Owner:** Device 2  
**Working branch:** `work/plugin-management-device-2`  
**Starting point:** `feature/green-black-brand-refresh` — provisional black-and-green UI implementation. Inspect branch and repository state before editing; do not merge branches.  
**Milestone record:** [PLUGIN_MANAGEMENT_MILESTONE.md](./PLUGIN_MANAGEMENT_MILESTONE.md)  
**Previous handoff:** Superseded by this updated handoff.

## 1. Mission — what you are building now

Build the **Plugin Management System as a permanent, built-in part of the SYNTAX application**.

This is management infrastructure. It is **not an individual plugin, sample plugin, plugin marketplace, or standalone application**. It will manage separately developed plugins when those are built in a later phase.

The system's eventual responsibilities include plugin records, presentation/discovery of available plugin entries, installation state, enable/disable state, permissions, compatibility, and removal.

Work autonomously on routine engineering decisions. Keep each delivery small, independently testable, modular and straightforward to integrate. Preserve the existing browser functionality and the approved black background / green writing and controls design. Do not revert to the older purple/grey UI.

Device 1 is independently prioritizing the secure SYNTAX application installer/updater. Device 2 may work in parallel, but must not duplicate or replace that application updater.

## 2. Versioned delivery plan — deliver value early

Implement and report each increment separately. Do not hold all work until the whole milestone is complete.

### PMS 0.1 — Core model and repository foundation
- Define plugin metadata and stable identifiers.
- Define lifecycle states and validation rules.
- Add a small local repository/storage abstraction for management records.
- Add focused unit tests for valid/invalid records, identifiers and state transitions.

**Acceptance:** Records can be created, validated, listed and retrieved through the management layer. No plugin execution is required.

### PMS 0.2 — Built-in management UI
- Add a management screen/entry point inside SYNTAX.
- Display plugin entries and their status, with a useful empty state.
- Provide a detail view for name, version, description, compatibility and permission summary where available.
- Follow the approved black-and-green design.

**Acceptance:** UI uses real management-layer data; navigation works; existing browser tabs and navigation are unaffected; focused UI tests or reproducible verification evidence are recorded.

### PMS 0.3 — Local lifecycle controls
- Add enable and disable controls.
- Add safe removal/uninstall management.
- Enforce valid state transitions and handle missing/invalid records.
- Clearly distinguish removing a management record from uninstalling a real package if package removal is not yet safely implemented.

**Acceptance:** Actions update state predictably and the UI reflects it. No arbitrary plugin code is executed and no silent/destructive package operation is introduced.

### PMS 0.4 — Permission and trust foundation
- Define permission declarations and a minimal permission model.
- Require explicit user consent; default to deny for undeclared or unapproved capabilities.
- Record permission decisions for audit.
- Document trust boundaries and limitations.

**Acceptance:** Permissions are visible and explicit; tests cover undeclared, denied and granted cases. Do not claim sandboxing or runtime isolation unless implemented and verified.

### PMS 0.5 — Controlled installation boundary
- Define the management-facing installation workflow and status/error model.
- Keep package acquisition, integrity verification and privileged installation behind a narrow adapter/interface.
- Use a fake adapter for tests if Device 1's real contract is not yet available.
- Do not create a second downloader, application updater, signing system or competing package installer.

**Acceptance:** The management layer can request installation through an adapter and represent pending/success/failure. Tests use a fake adapter; real installer integration remains disabled until the interface is agreed with Device 1.

### PMS 0.6 — Device 1 integration checkpoint (MANDATORY STOP)
- Compare the proposed plugin-install adapter and package metadata with Device 1's actual installer/updater contract.
- Agree the smallest interface possible: responsibilities, trust boundaries, version/integrity fields, status/error handling and compatibility expectations.
- Identify conflicts and propose options; do not modify Device 1's implementation.

**Checkpoint report must include:**
1. Completed and incomplete features for every PMS increment.
2. Changed files/modules and relevant commit references.
3. Exact test commands and actual results, including failures.
4. What is demonstrably working versus only designed.
5. Security/permission model and known limitations.
6. Proposed or confirmed Device 1 integration contract.
7. Dependencies, incompatibilities and architectural risks.
8. Recommended next steps.

**STOP RULE:** After PMS 0.6, stop. Do not proceed into advanced plugin execution, marketplace functionality, developer tooling, remote repositories, plugin auto-updates or deeper integration until the checkpoint has been reviewed and the interface agreed. If Device 1's real contract is not available, label the adapter provisional, report the blocker and wait.

## 3. After PMS completion — switch to actual plugin development

Once PMS 0.1–0.6 meet their acceptance criteria and the PMS 0.6 checkpoint has been reviewed:

- The current PMS assignment is considered complete only after the owner accepts the checkpoint.
- Device 2's next assignment will switch from management infrastructure to **building actual SYNTAX plugins** that the built-in PMS will manage.
- Actual plugins are a separate development phase and must not be pulled into the current PMS milestone.
- Do not start individual plugin implementations early.
- A separate plugin-development milestone will define the first plugins, their order, capabilities, permission needs, compatibility requirements and acceptance tests.
- Keep the PMS/plugin boundary clean: plugins are managed by PMS; plugins are not themselves the management system.

## 4. Scope and approval boundaries

For the current PMS assignment:
- Do not build individual plugins, a marketplace, public plugin repository, developer SDK or advanced plugin runtime.
- Do not duplicate or replace Device 1's SYNTAX application installer/updater.
- Do not invent Device 1 APIs or change Device 1's implementation.
- Do not weaken Android security, permission prompts, package verification or trust checks.
- Do not modify signing identities, private keys, credentials or updater secrets.
- Do not build/sign/release/publish an APK, deploy publicly, merge branches or perform irreversible actions without explicit owner approval.
- Do not change unrelated browser functionality, architecture or dependencies without demonstrated need; document proposed scope changes for approval.
- Physical-phone validation is required for end-user behaviour. Do not use Termux testing as a substitute.

## 5. Autonomous working protocol

1. Inspect the repository, branch, current implementation and working-tree state before editing. Preserve unrelated work.
2. Implement only the next PMS increment, with the smallest sensible change set.
3. Add focused tests alongside each increment and run the relevant available checks.
4. Record exact files, commands, outcomes and commit SHA in project records.
5. After each increment, provide a concise report and continue to the next bounded increment unless blocked.
6. If tests fail, investigate and fix within scope; never report failure as success.
7. If a browser regression, security issue, Device 1 conflict or scope expansion is encountered, stop the affected work and document it rather than making speculative cross-system changes.
8. Coordinate with Device 1 asynchronously where possible. The formal comparison and stop point is PMS 0.6.
9. Keep the milestone tracker current. A planned increment is not complete until its acceptance evidence is recorded.
10. At PMS 0.6, stop and wait for review; do not self-authorize the next plugin-development phase.

## 6. Definition of success

Device 2 delivers an independently testable, modular, built-in SYNTAX Plugin Management System in small increments, with a reviewed integration boundary to Device 1's installer/updater. Only after that milestone is accepted does Device 2 switch to developing actual plugins as a separate phase.

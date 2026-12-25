# SYNTAX Plugin Management System — Device 2 Autonomous Handoff

**Workstream:** Built-in SYNTAX application subsystem  
**Owner:** Device 2  
**Working branch:** `work/plugin-management-device-2`  
**Starting point:** `feature/green-black-brand-refresh` (provisional approved black-and-green UI implementation; do not merge this branch)  
**Priority relationship:** Device 1 owns the secure application installer/updater and remains the first release priority. Device 2 may develop this bounded management subsystem in parallel.

## Mission and scope

Build the **Plugin Management System as a permanent, built-in part of the SYNTAX application**. It is management infrastructure, not a plugin, not a sample plugin, and not a marketplace.

The subsystem will eventually manage separately developed plugins: their records, discovery/catalogue presentation, installation state, enable/disable state, permissions, compatibility and removal. Keep the management system independent of any individual plugin implementation.

Work autonomously on routine technical choices. Keep changes modular, small, testable and easy to integrate. Preserve the existing browser functionality and the approved black background / green writing and controls UI. Do not reintroduce the older purple/grey UI.

## Versioned delivery plan

Deliver each version as a small, reviewable increment. Do not wait for the whole system before reporting useful progress.

### PMS 0.1 — Core model and repository foundation
**Scope**
- Define plugin metadata and stable identifiers.
- Define lifecycle states and validation rules.
- Add a small repository/storage abstraction for plugin records; do not assume or build a remote marketplace.
- Add focused unit tests for valid/invalid records, identifiers and state transitions.

**Acceptance**
- Plugin records can be created, validated, listed and retrieved through the management layer.
- No plugin code execution is required.
- Tests pass and actual commands/results are recorded.

### PMS 0.2 — Built-in management UI
**Scope**
- Add a management screen/entry point within SYNTAX.
- Display installed/known plugin records and useful status.
- Show a plugin detail view (name, version, description, compatibility and permission summary where available).
- Match the approved black-and-green SYNTAX visual design.

**Acceptance**
- UI renders real management-layer data, including a clear empty state.
- Navigation into and out of the management area works.
- Existing browser tabs/navigation remain unaffected.
- Focused UI tests or reproducible verification evidence are recorded.

### PMS 0.3 — Local lifecycle controls
**Scope**
- Implement management actions for enable, disable and uninstall/remove-record.
- Validate allowed state transitions and handle missing/invalid records.
- Clearly distinguish removing a management record from deleting an installed package if package removal is not yet safely implemented.
- Add focused tests for success and failure paths.

**Acceptance**
- Lifecycle actions update state predictably and the UI reflects the result.
- No arbitrary plugin code is executed.
- No silent or destructive package operation is introduced.

### PMS 0.4 — Permission and trust foundation
**Scope**
- Define permission declarations and a minimal permission model.
- Provide explicit user-consent states and deny-by-default handling for undeclared/unapproved capabilities.
- Record permission decisions in a way that can be audited.
- Document trust and validation boundaries.

**Acceptance**
- Permissions are visible and explicit.
- No plugin receives unrestricted device or browser access by default.
- Tests cover undeclared, denied and granted permission cases.
- Do not claim sandboxing or runtime isolation unless it is actually implemented and verified.

### PMS 0.5 — Controlled installation boundary
**Scope**
- Define a management-facing installation workflow and status/error model.
- Keep package acquisition, integrity verification and privileged installation behind a narrow adapter/interface.
- Use a mock/fake adapter in tests if Device 1's installer contract is not yet agreed.
- Do not implement a second downloader, app updater, signing system or competing package installer.

**Acceptance**
- The management system can request an install through an adapter and represent pending/success/failure states.
- Tests use a fake adapter and do not install untrusted packages.
- Real installer integration remains disabled until Device 1's interface is agreed.

### PMS 0.6 — Device 1 integration checkpoint (MANDATORY STOP)
**Scope**
- Compare the proposed plugin-install adapter and package metadata with Device 1's actual installer/updater contract.
- Document the smallest agreed interface, ownership of responsibilities, trust boundaries, version/integrity fields, error/status handling and compatibility expectations.
- Identify conflicts and propose options; do not modify Device 1's work.

**Checkpoint report must include**
1. Implemented features by PMS version.
2. Changed files/modules.
3. Exact test commands and actual results (including failures).
4. What is demonstrably working versus only designed.
5. Security and permission model, including limitations.
6. Proposed/confirmed Device 1 integration contract.
7. Dependencies, incompatibilities and architectural risks.
8. Recommended next small increment.

**STOP RULE:** After PMS 0.6 and its report, stop development. Do not proceed to advanced plugin execution, marketplace functionality, developer tooling, remote repositories, auto-updates for plugins, or deeper integration until the checkpoint has been reviewed and the interface is agreed. If Device 1's contract is not available, provide the report with an explicitly provisional adapter and wait at the checkpoint.

## Boundaries — not authorized in this assignment

- Do not build individual plugins or treat a plugin as the management system.
- Do not build a plugin marketplace, public repository, developer SDK or advanced plugin runtime.
- Do not duplicate or replace Device 1's SYNTAX application installer/updater.
- Do not invent Device 1 APIs or change Device 1's implementation.
- Do not weaken Android security, permission prompts, package verification or trust checks.
- Do not modify signing identities, private keys, credentials or updater secrets.
- Do not build/sign/release/publish an APK, deploy publicly, merge branches or perform irreversible actions without explicit owner approval.
- Do not change unrelated browser functionality, app architecture or dependencies without a demonstrated need; document any proposed expansion for approval first.
- Do not use Termux as a substitute for the required physical-phone validation.

## Autonomous working protocol

1. Inspect the existing repository and current branch before editing; preserve unrelated work.
2. Implement only the current PMS increment, with the smallest sensible change set.
3. Add focused tests alongside each increment and run the relevant available checks.
4. Record exact files, commands, outcomes and commit SHA in the project records.
5. Deliver a concise version report at each increment; continue autonomously to the next bounded increment unless blocked.
6. If a test fails, investigate and fix within scope; never report it as passing.
7. If an existing browser regression, security issue, Device 1 conflict or scope expansion is encountered, stop the affected work and document it rather than making speculative cross-system changes.
8. Keep Device 1 coordination asynchronous where possible. At PMS 0.6, request/compare the real interface and stop for review.

## Definition of success

Device 2 delivers an independently testable, modular, built-in SYNTAX Plugin Management System foundation, in small increments, that can later manage separately installed plugins and integrate cleanly with Device 1's installer/updater. The goal is integration readiness, not an oversized or independently complete plugin ecosystem.

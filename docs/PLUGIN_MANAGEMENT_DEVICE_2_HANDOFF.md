# SYNTAX — Device 2 Autonomous Handoff (Independence Revision)

**Workstream:** Built-in SYNTAX Plugin Management System (PMS)  
**Owner:** Device 2  
**Working branch:** `work/plugin-management-device-2`  
**Milestone record:** [PLUGIN_MANAGEMENT_MILESTONE.md](./PLUGIN_MANAGEMENT_MILESTONE.md)  
**Revision:** Explicit separation from Device 1; Device 2 must complete PMS without Device 1 deliverables.
**Implementation status:** PMS 0.1–0.6 source work and final JVM verification complete; owner review pending. See [PMS closeout](./PLUGIN_MANAGEMENT_CLOSEOUT_2026-12-25.md).

## 1. Mission and ownership

Build the **Plugin Management System as a permanent, built-in part of SYNTAX**. It manages separately developed SYNTAX plugins. It is not itself a plugin, marketplace, standalone app or the SYNTAX application updater.

Ownership is deliberately split:

- **Device 1:** secure discovery, verification and Android-confirmed installation of updates to the SYNTAX application (the host APK), preserving the existing application signing identity and its security requirements.
- **Device 2:** plugin-management infrastructure and plugin lifecycle: plugin metadata, local records, management UI, enable/disable state, permissions/trust decisions, plugin package installation boundary, and removal.
- **No shared ownership:** neither device edits, replaces, blocks, or waits on the other's implementation.

An application-APK updater and a plugin-package manager are different product responsibilities. Do not assume they use the same package format, trust model, signing keys, repository, version scheme, installer, storage, or lifecycle. Do not route plugin installation through the host-app updater merely to create reuse.

## 2. Independence rule — critical

**Device 2 must complete PMS 0.1–0.6 autonomously. Device 1's progress, availability, response, API, branch, tests, or release schedule is not a dependency or a blocker.**

- Do not wait for Device 1 to finish its updater or provide an interface.
- Do not request Device 1 to change code, expose an API, or prioritize PMS.
- Do not modify Device 1 files, branches, commits, signing configuration, updater keys, or release workflow.
- Do not import, copy, or depend on Device 1 updater implementation unless a later owner-approved integration decision explicitly requires it.
- Build and test a self-contained plugin installation adapter/interface owned by PMS. Use a fake/in-memory/local test adapter where a real safe package installer is not yet justified or available.
- At PMS 0.6, perform a **read-only compatibility comparison** against Device 1's documented/available host-app updater contract. If no reliable contract is available, record that fact and complete the comparison by documenting the boundary and why no dependency is required. This is not a blocker.
- If a genuine shared component is identified, describe the opportunity and risks; keep the PMS adapter independent and continue. Do not integrate across workstreams without explicit owner approval.
- Device 1 must be able to continue its updater work without Device 2 changes or coordination.

## 3. Versioned delivery plan

Deliver each increment independently, record evidence, and then continue to the next increment without waiting for Device 1.

### PMS 0.1 — Core model and repository
- Define plugin metadata, stable identifiers, validation and lifecycle states.
- Add a local repository/storage abstraction for plugin management records.
- Add focused tests for valid/invalid records, identifiers, persistence and state transitions.

**Acceptance:** management records can be created, validated, listed, retrieved and updated through the PMS layer. No plugin execution required.

### PMS 0.2 — Built-in management UI
- Add a management entry point and screen inside SYNTAX.
- Show plugin entries, status, useful empty state and a detail view.
- Show version, description, compatibility and permission summary when known.
- Follow the approved black background / green writing and controls design.

**Acceptance:** UI reads actual PMS data; navigation works; browser tabs and normal browser navigation remain unaffected; record focused UI tests or reproducible evidence.

### PMS 0.3 — Lifecycle controls
- Implement safe enable/disable transitions and state persistence.
- Implement safe removal of PMS records.
- Clearly distinguish removing a record from deleting an installed plugin package.
- Handle invalid, missing and incompatible entries safely.

**Acceptance:** lifecycle actions update persistent state and UI predictably; tests cover allowed and rejected transitions. No arbitrary plugin code execution.

### PMS 0.4 — Permission and trust foundation
- Define plugin-declared capabilities/permissions and validation.
- Default to deny for undeclared or unapproved capabilities.
- Require explicit user consent before granting capabilities.
- Record decisions and make them inspectable/auditable.
- Document trust boundaries and limitations accurately.

**Acceptance:** permission declarations and decisions are visible; tests cover undeclared, denied, granted and revoked cases. Never claim sandboxing/isolation unless actually implemented and verified.

### PMS 0.5 — PMS-owned plugin installation boundary
- Define plugin package metadata, validation results, installation states and actionable errors.
- Implement a narrow PMS-owned adapter contract for plugin-package acquisition/validation/installation.
- Keep plugin package handling separate from the Device 1 host-APK updater.
- Build deterministic fake/local adapters and tests so the complete management workflow can be exercised without Device 1.
- Implement a real local plugin-package path only if it is safe, supported by the existing app architecture, and does not require privileged bypasses or unapproved security changes.
- Android/platform confirmation and security controls must never be bypassed.

**Acceptance:** PMS can drive a plugin-install request through its own adapter and represent pending, success, failure and cancellation; validation/error paths are tested. Device 1 is not required. Clearly label any platform-dependent adapter portion that remains a stub; do not describe a stub as a working installer.

### PMS 0.6 — Independent architecture and compatibility closeout
This is a review/report stage, not a dependency gate on Device 1.

- Review the completed PMS architecture and its own plugin adapter contract.
- Read available Device 1 documentation/contract only to compare responsibilities and identify accidental coupling.
- Confirm that Device 1 updates the SYNTAX host APK and PMS manages plugin packages.
- Record whether any shared interface is genuinely necessary. Default outcome: separate adapters and independent lifecycles.
- If Device 1's actual contract is unavailable, explicitly record “not available for verification”; do not wait, invent details, or mark a comparison as verified.
- Identify conflicts, trust boundaries, compatibility concerns and optional future integration points.
- Do not edit Device 1 implementation.

**Acceptance:** a complete evidence-based closeout report exists, all PMS increment criteria are accounted for, cross-workstream ownership is clear, and PMS has no runtime/build dependency on Device 1's updater.

## 4. Completion criteria and stop point

Device 2 may mark the PMS milestone **implemented** when:
1. PMS 0.1–0.5 acceptance evidence is recorded, including exact changed files and test commands/results.
2. PMS functionality is distinguished from design-only/stub functionality.
3. PMS 0.6 closeout is recorded, including the read-only Device 1 comparison or the explicit absence of a verifiable Device 1 contract.
4. No Device 1 files or updater implementation were changed or made a prerequisite.
5. Known limitations and any physical-phone validation still outstanding are clearly stated.

Do not claim physical-phone validation unless actually completed. Do not use Termux as a substitute for physical-phone validation.

After the closeout report, **stop and wait for owner review**. The next assignment—building actual SYNTAX plugins—is a separate phase and starts only after the owner accepts the PMS milestone. The specific plugin list/order/capabilities/permissions will be defined then. Do not start individual plugins during PMS.

## 5. Scope and approval boundaries

- No individual plugin implementations, marketplace, public plugin repository, developer SDK or advanced plugin runtime in this milestone.
- No duplicate SYNTAX host-app updater, host-APK downloader, host signing system or competing app-release process.
- No edits to Device 1 code, branch, keys, credentials, updater configuration or release process.
- No weakening Android security, package verification, permission prompts or trust checks.
- No signing identity/private-key/credential changes.
- No APK build/sign/release, publication, deployment, merge, irreversible action or paid commitment without explicit owner approval.
- Avoid unrelated browser changes, dependencies and architecture changes. Preserve existing browser behaviour and approved black/green UI.
- Physical-phone validation is required for end-user behaviour; report it separately from automated tests.

## 6. Autonomous working protocol

1. Inspect the repository, current branch, working tree and existing architecture before editing. Preserve unrelated work.
2. Work only on `work/plugin-management-device-2`; do not merge branches.
3. Implement the next PMS increment using the smallest maintainable change set.
4. Add focused tests and run the available relevant checks after each increment.
5. Record exact files, commands, actual outcomes, commit SHA and remaining limitations in the milestone record.
6. Continue to the next increment after reporting; do not wait for Device 1.
7. Fix in-scope failures. Report failures honestly; never claim unrun tests passed.
8. If Device 1 appears blocked or unavailable, continue using the independent PMS adapter and record the missing contract only at the compatibility closeout.
9. If an actual cross-workstream conflict, security issue, required scope expansion or approval-boundary action arises, isolate it and document it. Do not change Device 1 or stop unrelated PMS work.
10. At PMS 0.6, complete the report, then stop for owner review before the separate plugin-development phase.

## 7. Definition of success

Device 2 independently delivers a tested, modular, built-in Plugin Management System with its own plugin lifecycle and installation boundary. Device 1 can independently deliver the secure SYNTAX host-app updater. Neither workstream blocks, duplicates, or modifies the other. Any future integration is deliberate, minimal and owner-approved.


## Device 2 completion record

PMS 0.1–0.6 has been implemented on `work/plugin-management-device-2`. The closeout report records changed files, commit SHAs, exact Device 1 comparison, tests and limitations. The final JVM run passed **85 tests, 0 failures, 0 errors, 0 skipped**, and Android instrumentation test sources compiled, on head `938c9790f37a93bfac7e9ffae0c79749e4a49cb5` ([run 51839744414](https://github.com/PeareMichael/Syntax/actions/runs/51839744414)).

The built-in UI manages records and consent decisions; it does not run plugin code. The package adapter is a fake/test boundary, not a real installer. Device 1's host APK updater remains separate. No Device 1 files or release/signing settings were changed.

After final verification, stop for owner review. Do not begin individual plugin development until that review is accepted.

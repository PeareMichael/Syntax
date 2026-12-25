# SYNTAX Two-Device Development System

**Status:** Proposed operating system for parallel development; saved for both workstreams to follow.  
**Authority:** This document is the canonical coordination plan in `PeareMichael/Syntax`.  
**Device 1:** `PeareMichael/Syntax` (Android browser and host).  
**Device 2:** `PeareMichael/Syntax-plugin-foundation` (plugin-side subsystem).  
**Accepted contract pin:** `syntax.plugin-host 0.2.0-draft`, source commit `293baa3555d3292b93427fbc203b01d3415c805f`.  
**Important:** This plan does not start Goal 0, authorise an APK build, or approve production runtime, signing, publishing, installation, release or deployment.

## 1. Purpose

Allow Device 1 and Device 2 to make useful progress simultaneously without editing each other's implementation, silently changing their shared interface, or integrating unverified work. Each workstream owns its code and tests. The shared contract and compatibility evidence are the boundary between them.

## 2. Ownership boundaries

### Device 1 — Android browser and plugin host (`PeareMichael/Syntax`)

Owns:
- Android application, browser UI, navigation and browser-engine integration.
- Host-side plugin admission, permission decisions, runtime integration, lifecycle and host-facing UI.
- Canonical host contract, schemas, normative host behaviour and compatibility fixtures.
- Host simulator/contract consumer used by integration tests.

Must not:
- Depend on Device 2's unreviewed source branch or copy source files manually.
- Treat a plugin's requested capability as a granted permission.
- silently change a published contract version or fixture meaning.

### Device 2 — Plugin-side subsystem (`PeareMichael/Syntax-plugin-foundation`)

Owns:
- Plugin-side SDK implementation and developer-facing APIs.
- Example plugins, package creation/inspection tooling and plugin author workflow.
- Plugin-side conformance tests, compatibility reports and sample artifacts.

Must not:
- Implement or duplicate the Android browser host, host trust decisions, permission grants, installation authority or host lifecycle.
- Edit copied files under `contracts/`, `schemas/`, `docs/contracts/` or copied validators on the immutable snapshot branch.
- Claim that passing reference tests proves production sandbox isolation or trusted-plugin status.

## 3. Immutable contract and change control

The accepted contract snapshot is the initial interface agreement, not a production certification.

- Authority source: `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f`.
- Device 2 consumer snapshot: `contract/0.2.0-draft-snapshot`.
- Keep that snapshot branch immutable.
- Propose contract changes in Device 1 first, with rationale, compatibility impact, schema/fixture changes, migration notes and tests.
- Do not adopt a changed snapshot in Device 2 until Device 1 has validated it and a compatibility review explicitly records the new exact commit and fixture-set SHA.
- Prefer additive, backward-compatible changes during parallel work. Breaking changes require a new contract version and a migration plan; never silently rewrite the current pin.
- Every compatibility report must name both repository commits, contract version/source SHA, fixture-set version and blob SHA, and CI run URLs.

## 4. Branch and pull-request protocol

Use short-lived task branches; never develop directly on `main` or the immutable contract snapshot branch.

Suggested naming:
- Device 1: `device-1/<area>-<task>`
- Device 2: `device-2/<area>-<task>`
- Cross-repository coordination: `coordination/<topic>`

For each work item:
1. Create a branch from the correct current baseline.
2. Keep changes within the owning repository and declared task boundary.
3. Add or update focused automated tests and documentation.
4. Open a pull request with purpose, scope, out-of-scope items, contract pin, test evidence, risks and rollback notes.
5. Require green relevant checks and a compatibility report for interface-affecting changes.
6. Merge only with the repository owner's explicit approval. No automatic merge is implied by this plan.

Avoid simultaneous edits to the same file. If a shared contract file needs changing, Device 1 owns the edit and Device 2 consumes the resulting new pin.

## 5. Compatibility and integration test system

Build this in small stages; do not pretend it already exists.

**Stage A — Contract conformance (available baseline):**
- Run the existing schema, semantic, Ajv, canonicalisation/JCS and hostile ZIP reference checks in both repositories.
- Preserve the existing exact pinned-snapshot evidence.

**Stage B — Device 2 SDK contract tests:**
- Test SDK serialization, manifest validation, package creation/inspection, declared capability handling and error behaviour against pinned fixtures.
- Include valid, invalid, boundary and hostile inputs.
- Ensure deterministic output where the format requires it.

**Stage C — Host simulator / contract consumer (Device 1-owned):**
- Provide a JVM-testable host-facing contract adapter or simulator that consumes the same pinned fixtures.
- Test plugin/host request and response shapes without requiring an APK or physical device.
- Keep this simulator clearly labelled as a test harness, not the production runtime.

**Stage D — Cross-repository compatibility gate:**
- Device 2 publishes a versioned, immutable test artifact or fixture bundle from a reviewed commit.
- Device 1 downloads that exact artifact in CI and tests it against the host contract consumer.
- Device 2 tests against the exact contract pin supplied by Device 1.
- Record artifact digest, both commit SHAs, fixture SHA and workflow URLs.
- Fail closed on missing or mismatched pins; never silently use latest/main.

**Stage E — End-to-end Android acceptance (later, separately authorised):**
- Only after host and plugin implementations exist, define device/emulator acceptance tests.
- APK builds, signing, installation, releases and deployments remain subject to separate explicit user approval.

## 6. Versioned artifact handoff

- Device 2 produces versioned SDK/tooling artifacts from reviewed commits; use immutable commit/tag identifiers and checksums.
- Device 1 consumes only an explicitly selected artifact version, never a floating latest build.
- Do not publish publicly or sign artifacts without explicit approval.
- Keep source, test fixtures and build artifacts distinguishable.
- Retain enough metadata to reproduce each artifact: source commit, toolchain, dependency lock state, build workflow and SHA-256 digest.

## 7. Shared progress dashboard

Maintain one coordination record in this repository and a Device 2 mirror/pointer. Update it when a task changes state; avoid frequent status-only commits.

Track:
- Work item and owner (Device 1 / Device 2 / shared).
- Status: queued, active, blocked, review, verified or accepted.
- Dependency and contract pin.
- Branch/PR and exact commit.
- Tests run, result and evidence links.
- Blocker, next action and approval required.
- Last verified timestamp.

A task is not complete because code was written; it is complete when acceptance criteria and evidence are recorded.

## 8. Synchronisation and conflict protocol

- Work independently by default; coordinate at interface boundaries.
- Check the coordination record before starting a task and before changing a shared interface.
- When a dependency is not ready, use the pinned contract, fixtures or a clearly marked stub; do not wait unnecessarily or invent behaviour.
- If a compatibility check fails, stop only the affected integration path. Keep unrelated work moving.
- Report the first failing check, exact commits and reproduction command; assign the fix to the owner of the failing component.
- Resolve contract ambiguity in Device 1's canonical record, then update Device 2's pointer and pin only after validation.
- Never resolve conflicts by force-pushing, overwriting another device's work or copying unreviewed source.

## 9. Security and approval boundaries

Treat plugin source, manifests, archives and outputs as untrusted. Keep capability handling default-deny. Do not create, expose or move signing secrets. Do not sign packages, establish publisher trust, grant real host permissions, build/install APKs, merge, release, publish, deploy, delete branches or rewrite history without the required explicit approval. Test harness results are not production security claims.

## 10. Rollout order

1. Publish this coordination contract and the Device 2 start-here pointer.
2. Add independent task boards/checklists and branch/PR templates.
3. Expand Device 2 SDK and package conformance tests.
4. Build the Device 1 JVM host simulator/contract consumer.
5. Add pinned artifact exchange and cross-repository CI compatibility gate.
6. Add a concise dashboard/status report driven by repository evidence.
7. Plan end-to-end integration only when both implementations are ready and the user authorises the relevant build/test actions.

## 11. Initial next work packages

**Device 1**
- Define the JVM-testable host contract consumer/simulator from the accepted pin.
- Add host-side contract tests and fixture-consumption tests.
- Define the artifact-consumption interface for the later cross-repository workflow.
- Keep Android production implementation and Goal 0 work paused until separately instructed.

**Device 2**
- Start plugin-side SDK API design and implementation against the pinned contract.
- Build manifest/package authoring and inspection tools.
- Add deterministic package and negative/hostile-input tests.
- Create minimal example plugins and compatibility reports.
- Do not implement browser host or host-side permission/runtime authority.

## 12. Definition of a healthy two-device workflow

- Both workstreams can progress independently on their owned tasks.
- Shared interfaces are versioned, immutable per pin and changed deliberately.
- Every cross-repository test names exact source commits and artifact digests.
- A failed integration gate blocks only integration, not unrelated development.
- No task is marked complete without acceptance evidence.
- No unapproved APK build, signing, installation, merge, release or deployment occurs.

## 13. Work Menu

The permanently approved nine-button menu is recorded in [`SYNTAX_WORK_MENU.md`](./SYNTAX_WORK_MENU.md). Preserve its exact button order and behaviour unless the user explicitly requests a change.

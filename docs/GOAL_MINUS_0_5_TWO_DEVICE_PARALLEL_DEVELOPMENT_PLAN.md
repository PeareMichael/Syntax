# SYNTAX Goal -0.5 — Two-Device Parallel Development Plan

**Priority:** Required planning phase after Goal -1 and before Goal 0 implementation.
**Status:** Accepted as a roadmap goal; planning only. No implementation or builds are authorised by this goal.
**Purpose:** Prepare two independent development workstreams so the SYNTAX Android application and its independently packaged plugin can be developed and validated in parallel on two devices and in separate repositories.

## 1. Accepted outcome

Produce a practical, executable plan that assigns one device to SYNTAX application development and a second device to plugin development. The two workstreams must be able to progress concurrently without sharing a working tree or requiring constant serial hand-offs. They must remain compatible through a controlled, versioned interface and integration process.

Goal -0.5 follows Goal -1. It does not interrupt, replace or reduce the full consolidation and recovery work. Goal 0 implementation begins only after Goal -1 is accepted and the Goal -0.5 plan is complete.

## 2. Device and repository boundaries

### Device A — SYNTAX application
- Dedicated development environment and working copy for `PeareMichael/Syntax`.
- Owns the Android application, browser engine boundary, browser UI/navigation, persistent settings, browser update discovery and Android installer hand-off.
- Owns the canonical host/plugin API contract and compatibility policy.
- Runs application unit tests, integration tests and approved Android build/device tests.
- Does not absorb plugin implementation code into the app repository as an uncontrolled copy.

### Device B — Plugin
- Dedicated development environment and working copy for a separate plugin repository.
- Candidate repository: `PeareMichael/-Adim-diagnostics-plugin`; its current contents and suitability must be audited before it is selected or changed. It is currently known as an EXTENZA Admin Diagnostics sample, not a confirmed SYNTAX-ready plugin.
- Owns plugin implementation, plugin-specific UI, manifest, packaging, release metadata and plugin tests.
- Consumes the versioned SYNTAX host contract/SDK from an explicitly recorded compatible version.
- Produces an independently versioned plugin package; plugin changes should not require a browser APK rebuild when they remain within an already-supported host API.

The actual physical device models, operating systems, available storage and development tooling are not yet recorded. The plan must inventory these before assigning installation-specific setup instructions.

## 3. Shared contract and coordination

- SYNTAX repository is authoritative for host API definitions, capability names, lifecycle semantics, permission rules, compatibility ranges and contract test fixtures.
- Publish or otherwise distribute immutable, versioned contract/SDK snapshots. Never have both devices silently edit a shared live contract.
- Plugin work records the exact host API/SDK version it targets.
- Contract changes use a proposal/review/version-bump process and include compatibility tests.
- Keep repository credentials and signing material scoped to the relevant repository/device; never copy secrets into source, logs, chat or artifacts.
- Use GitHub issues/PRs and concise integration notes to coordinate; each workstream records exact branch, commit, test run and artifact identity.

## 4. Parallel work packages

| SYNTAX device | Plugin device |
|---|---|
| Browser host and application foundation | Plugin module skeleton and build |
| Host API/SDK and compatibility contract | Consume pinned host API/SDK |
| Browser settings and update path | Plugin manifest, lifecycle and UI |
| Host-side plugin discovery/management integration | Plugin package/release metadata |
| Host contract and app integration tests | Plugin unit and contract tests |

Parallel work is allowed only where the published contract is stable enough. Work that depends on an undecided interface remains isolated behind adapters or documented stubs; do not invent incompatible APIs independently.

## 5. Build, test and integration gates

1. Each repository has its own reproducible build and test workflow.
2. Plugin-only changes produce and validate a plugin package, not a SYNTAX APK.
3. SYNTAX APK builds remain subject to the existing exact-run explicit approval rule.
4. Contract tests run in both repositories against the same pinned contract version.
5. Each plugin release declares its supported host API range and Android requirements.
6. Integration tests verify discovery, package validation, install/update/remove lifecycle, permission handling, failure recovery and compatibility.
7. A combined acceptance run records both repository commits, contract version, test runs and package hashes.
8. Failed integration blocks promotion, not independent safe work in either repository.

## 6. Integration sequence

- Complete Goal -1 inventory, reconciliation, preservation and exact-head verification first.
- Complete the Goal -0.5 device capability inventory and final repository selection.
- Freeze and version the minimum host/plugin contract.
- Set up isolated device environments and independent CI workflows.
- Start compatible browser-host and plugin work packages concurrently.
- Integrate through versioned contract releases and automated compatibility tests.
- Perform combined install/update/lifecycle acceptance only when both sides meet their independent gates.

## 7. Goal -0.5 deliverables and acceptance checklist

- [ ] Device A and Device B capabilities and constraints inventoried.
- [ ] Device roles, ownership and independent working-copy boundaries documented.
- [ ] Plugin repository selected only after audit; no unreviewed repository replacement.
- [ ] Host API/SDK ownership, versioning and compatibility policy documented.
- [ ] Parallel work packages and dependency map agreed.
- [ ] Independent build/test/artifact workflows specified.
- [ ] Secret and signing-key boundaries documented without recording secret values.
- [ ] Cross-repository integration and combined acceptance tests specified.
- [ ] Recovery, rollback and provenance recording procedure specified.
- [ ] Final execution plan reviewed and ready before Goal 0 starts.

**Exit condition:** All deliverables are complete, repository and device boundaries are unambiguous, shared contracts are versioned, and the two workstreams can proceed independently while remaining testably compatible.

## 8. Explicit exclusions

Goal -0.5 does not authorise starting either implementation, creating or modifying the separate plugin repository, building APKs, signing, publishing, deploying, merging, deleting branches or changing repository history. Those actions remain governed by the existing project approval rules and later goals.


## 9. User-approved device-role orientation and repository selection boundary

The user accepted Goal -0.5 as the phase after Goal -1. The intended parallel orientation is:
- **This device:** develop the diagnostics foundation/template plugin in the separate plugin repository.
- **Other device:** continue SYNTAX browser/application core work in `PeareMichael/Syntax`.

The Device A/Device B labels above describe functional workstreams, not yet the physical device models. Record the actual device models, Android versions, storage and development tooling during the Goal -0.5 capability inventory.

`PeareMichael/-Adim-diagnostics-plugin` remains an assistant-identified candidate only. The user has not selected or approved it as the plugin repository. Audit its contents and suitability during Goal -0.5, then select the repository based on evidence. Do not modify it during Goal -1 or assume it is the chosen repository.

# SYNTAX — Reference Plugins, Master Template and Package Layout

**Date:** 2026-12-24  
**Status:** Product/architecture design; implementation gated by contract acceptance and runtime proof  
**Authority:** Master decisions 19, 21, 22, 23, 24–28

## 1. Delivery structure

Keep the SYNTAX browser host, host contract, schemas, SDK/interface definitions and shared validation tools in the SYNTAX repository. Keep each plugin implementation in its own independently maintained repository selected through Goal -0.5, while preserving the independent package boundary:

```text
plugins/
  universal-diagnostics/
    manifest.json
    plugin/main.js
    tests/
    README.md
  sandbox-self-test/
    manifest.json
    plugin/main.js
    tests/
    README.md
templates/
  plugin-master/
    manifest.template.json
    plugin/main.template.js
    tests/
    docs/
tools/
  create-plugin/
    ...
```

The SYNTAX repository owns the host and versioned contract. Each plugin implementation may live in a separate repository and has its own immutable plugin ID, version, manifest, payload inventory, test suite, package ZIP and release tag. One plugin's source or version must not be bundled into another plugin package. The host discovers releases by plugin ID and its configured release channel/tag convention; it must never assume a repository-wide latest release is the latest version of every plugin.

Goal -0.5 is the accepted planning phase for selecting and preparing the separate plugin repository and coordinating the two-device workstreams. Do not assume a candidate repository is selected before its source audit and compatibility review.

## 2. Universal Diagnostics plugin

**Canonical planned plugin ID:** `com.pearemichael.syntax.plugins.universal-diagnostics`  
**Purpose:** one-tap entry point to the host-generated SYNTAX diagnostics report.

Capabilities:
- `diagnostics.report.present` v1 only.

Flow:
1. User explicitly opens Universal Diagnostics from the SYNTAX plugin manager.
2. Host checks the capability grant and foreground/user-initiated launch state.
3. Plugin sends `diagnostics.report.present` with the selected detail level.
4. Host builds and displays its own overview/detailed native report.
5. Plugin receives only the report ID and accepted status; no diagnostic data.
6. User may copy or export using host-owned controls.

The plugin does not read browser internals, plugin inventory, permissions, updates or errors itself. It has no storage, network, filesystem, clipboard, repair or background capability. The host-generated report remains read-only.

## 3. Second independent plugin: Plugin Sandbox Self-Test

**Canonical planned plugin ID:** `com.pearemichael.syntax.plugins.sandbox-self-test`  
**Purpose:** independently prove the plugin lifecycle, capability checks, private storage, health-summary contract, host-rendered UI and failure reporting.

Capabilities:
- `ui.panel.present` v1;
- `storage.private` v1;
- `health.summary.read` v1.

On explicit launch it performs a bounded self-test:
1. Confirm the host API/protocol version from the lifecycle start context.
2. Read the coarse health summary, if the user granted the capability.
3. Write a namespaced test record with a generated run ID and schema version.
4. Read it back and compare exact values.
5. Delete the test record and confirm the deterministic missing-key result.
6. Present a host-rendered pass/fail information panel with only bounded result categories.
7. Stop cleanly on lifecycle stop, revocation, timeout or host shutdown.

It must not write to another plugin's namespace, persist personal content, use network access, run in the background or perform repairs. Test data is ephemeral and removed during the same run. Failure leaves no stale test record; if cleanup cannot be verified, report a cleanup warning without claiming success.

This is intentionally a test/maintenance plugin rather than an unrelated feature: it proves the template's storage and lifecycle path without adding new host capabilities.

## 4. Master plugin template and generator

The reusable template includes:
- strict manifest and immutable plugin ID/version;
- protocol adapter with bounded request IDs, deadlines and error handling;
- capability declarations and no self-grant path;
- lifecycle start/stop/revocation handlers;
- optional private storage wrapper with schema and quota checks;
- host-rendered panel/report API wrappers;
- structured privacy-safe logging with no secrets or browsing data;
- unit/contract tests and negative fixtures;
- package inventory/hash generation and deterministic ZIP packaging;
- CI checks for schema, semantics, tests, package contents and reproducibility;
- release/tag instructions that do not contain keys or signing secrets.

`tools/create-plugin` generates a new plugin directory from the template. It validates the requested ID/name, rejects path traversal and reserved names, refuses to overwrite existing directories, and creates no publisher key, signature, GitHub release or external repository. It emits an unsigned local test package only. A real signed/published package remains subject to separate trust design and operation-specific approval.

## 5. Independent versioning and update model

- Each plugin owns its own version and manifest.
- Each package contains only its own files and exact inventory.
- CI builds and tests each package independently.
- Release tags use plugin-specific prefixes, e.g. `universal-diagnostics-vX.Y.Z` and `sandbox-self-test-vX.Y.Z`.
- Host update discovery maps a plugin ID to its configured release/tag stream and verifies the package, publisher state and host API compatibility independently.
- Updating one plugin must not require rebuilding the browser or changing another plugin.
- A shared template update does not silently modify existing plugin source; generated updates are reviewed as ordinary source changes.

## 6. Security and approval boundaries

- No arbitrary native Android code in plugins.
- No general network, filesystem, page DOM, browser history, cookies, clipboard or automatic repair capability is added.
- All capabilities remain default-deny and revocable.
- Universal Diagnostics receives no report data; host owns report generation and Copy/Export actions.
- Self-Test receives only its own private storage and coarse health summary.
- No publisher keys, signing, release publication, deployment, paid infrastructure, external repository creation or destructive action is part of this design. Goal -0.5 must explicitly approve any repository creation or migration before it occurs.
- The exact draft contract must be accepted and the runtime/device gates passed before source implementation is treated as production work.

## 7. Completion evidence

Goal 2 is not complete until:
- [ ] Universal Diagnostics is a separately installable package and renders both report modes through the host.
- [ ] Sandbox Self-Test is a second separately installable package generated from the reusable template.
- [ ] Each plugin installs, updates, disables, re-enables and uninstalls independently.
- [ ] Capability denial/revocation, invalid package, API mismatch, runtime unavailable, timeout and rollback cases pass.
- [ ] Each package has its own exact source commit, manifest, ZIP digest and test evidence.
- [ ] Template generation creates a third clean test plugin without overwriting or borrowing another plugin's identity.
- [ ] Physical-device and emulator tests pass for the exact accepted host/runtime/contract commits.


---

## Current scope and identifier clarification — 25 December 2026

The canonical planned plugin IDs are:
- `com.pearemichael.syntax.plugins.universal-diagnostics`
- `com.pearemichael.syntax.plugins.sandbox-self-test`

The earlier shorter IDs in the original draft were provisional proposals and are superseded. No production package, publisher enrolment or plugin identity has been created by this documentation update.

These reference plugins, the master template, generator and plugin runtime are later goals. Goal 0 first delivers the minimum browser/settings/updater foundation; do not implement or package these plugins before the host/runtime, trust and package-admission gates are ready.

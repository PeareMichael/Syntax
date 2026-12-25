# SYNTAX Plugin Management Milestone — Device 2

**Owner:** Device 2  
**Status:** PMS 0.1–0.6 implemented; final branch verification pending; owner review required after final checks  
**Working branch:** `work/plugin-management-device-2`  
**Handoff:** [PLUGIN_MANAGEMENT_DEVICE_2_HANDOFF.md](./PLUGIN_MANAGEMENT_DEVICE_2_HANDOFF.md)

## Ownership split — no cross-device dependency

- **Device 1 owns the SYNTAX host application's APK updater.** Its responsibility is securely discovering/verifying host-app updates and invoking Android's required installation confirmation while preserving the existing app signing identity.
- **Device 2 owns the built-in Plugin Management System (PMS).** Its responsibility is plugin records, management UI, plugin lifecycle, plugin permissions/trust and a PMS-owned plugin-package installation boundary.
- These are different package domains and lifecycles. Do not assume the host-APK updater is a plugin installer or that the two systems share package formats, signing keys, repositories, version fields, storage or APIs.

**Device 2 is fully authorized to complete the PMS milestone on its own branch without waiting for Device 1.** Device 1's implementation, availability, schedule or response is not a prerequisite. Device 2 must not edit Device 1's code, branch, keys, credentials, updater configuration or release process. Device 1 must not need to change its updater to allow PMS development to proceed.

## Delivery sequence

Complete and evidence each increment in order:

- [x] **PMS 0.1 — Core model and repository:** plugin metadata, stable IDs, lifecycle states, validation, local repository/storage and focused JVM tests.
- [x] **PMS 0.2 — Built-in UI:** management entry point, plugin list, empty state, detail/status display, approved black/green styling and an authored instrumentation launch test (not yet executed).
- [x] **PMS 0.3 — Lifecycle controls:** persistent metadata enable/disable flags, metadata-only removal, invalid-state handling and tests. No plugin code is started/stopped.
- [x] **PMS 0.4 — Permission/trust foundation:** declared capabilities, deny-by-default, explicit user decisions, timestamps, revocation, record-removal cleanup and tests. Not an execution sandbox or publisher-signature trust store.
- [x] **PMS 0.5 — PMS-owned plugin installation boundary:** descriptor validation, PMS-owned adapter contract, pending/success/failure/cancel states and fake-adapter tests. No real package-byte verification or production installer. Do not call Device 1's host-app updater.
- [x] **PMS 0.6 — Independent closeout:** architecture, adapter and read-only Device 1 updater comparison recorded in `docs/PLUGIN_MANAGEMENT_CLOSEOUT_2026-12-25.md`.

## PMS 0.6 is not a Device 1 dependency

The comparison must not delay or prevent completion:
1. Confirm the boundary: Device 1 updates the host SYNTAX APK; Device 2 manages plugins.
2. Inspect only reliable, available Device 1 documentation or contracts. Do not infer undocumented APIs.
3. If no usable Device 1 contract exists, record **“not available for verification”** and explain why PMS remains independently complete.
4. Keep a PMS-owned adapter and separate lifecycle. Any proposed shared component is optional and must not be integrated without explicit owner approval.
5. Do not request or wait for Device 1 changes. Do not edit Device 1 implementation.

## Evidence required for each increment

For every increment, record:
- Implemented files/modules and commit SHA.
- Exact test/check commands and actual results (including failures).
- What works now versus design-only, stubbed or unverified.
- Browser regression checks and any outstanding physical-phone validation.
- Security, permission and compatibility limitations.

Do not claim tests passed unless run. Do not claim physical-phone validation unless performed. Termux is not a substitute for physical-phone validation.

## Milestone completion gate

PMS is ready for owner review when:
- [ ] PMS 0.1–0.5 acceptance criteria have evidence, with limitations plainly stated.
- [ ] PMS 0.6 independent closeout is complete.
- [ ] No dependency on Device 1's updater is required to build, test or operate the PMS management layer.
- [ ] No Device 1 implementation or signing/release configuration was changed.
- [ ] All known risks, stubs and outstanding phone-validation work are reported.

After recording the closeout, Device 2 stops and waits for owner review. The next phase—building actual SYNTAX plugins—begins only after the owner accepts this milestone. The plugin list, order, capabilities and permissions will be defined in a separate milestone. No individual plugins, marketplace, developer SDK or advanced runtime are part of the current PMS milestone.

## Global boundaries

- Preserve the approved black background / green writing and controls UI and existing browser functionality.
- No host-app updater duplication, plugin marketplace or unrelated architecture/dependency expansion.
- No signing identity, private-key, credential or updater-secret changes.
- No APK build/sign/release, publication, deployment, merge or irreversible action without explicit owner approval.
- Do not bypass Android platform security or permission confirmation.


## Implementation evidence and final stop point

The implementation and known limitations are recorded in [PMS closeout](./PLUGIN_MANAGEMENT_CLOSEOUT_2026-12-25.md). Final JVM verification passed **85 tests** (10 PMS, 75 existing), 0 failures/errors/skips, and the Android instrumentation test source compiled successfully on head `938c9790f37a93bfac7e9ffae0c79749e4a49cb5` in [workflow run 51839744414](https://github.com/PeareMichael/Syntax/actions/runs/51839744414). The uploaded test report was read back. The instrumented UI test itself and physical-phone validation remain unrun. The instrumented UI test and physical-phone validation have not been run.

PMS 0.5 is a fake-adapter contract/test path only. It is not a production plugin installer. No code execution runtime, package-byte signature verification, marketplace or individual plugin is included. The PMS metadata Enable/Disable flag does not execute code.

After recording the final JVM rerun, Device 2 stops for owner review. No APK build/sign/release, merge, publication, deployment or physical installation is authorised.

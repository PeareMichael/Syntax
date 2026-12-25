# Device 2 V0.7 Host Integration Handoff — Device 1 Response

**Date:** 25 December 2026  
**Device 1 repository:** `PeareMichael/Syntax`  
**Device 1 branch:** `implementation/android-browser-foundation`  
**Device 1 reviewed commit:** `68b6300390ca2c2609f0e2f574e98b6116c6519d`  
**Device 2 repository:** `PeareMichael/Syntax-plugin-foundation`  
**Device 2 branch:** `device-2/v0.7-host-integration-prep`  
**Device 2 handoff reviewed:** `docs/DEVICE_2_HOST_HANDOFF.md` (blob `405311bb474b23e22f100bb7062ec56f93427a89`)  
**Contract pin retained:** `PeareMichael/Syntax@293baa3555d3292b93427fbc203b01d3415c805f`; `syntax.plugin-host 0.2.0-draft`; protocol `syntax.plugin/1`; package `syntax-plugin-zip/1`; host API `1.1.0`.  
**Fixture pin retained:** `syntax.plugin-contract 0.2.0-draft`; blob `6cd090451842b570551f11acedbfa0e1605712de`.

## 1. Handoff receipt

Device 1 has reviewed the Device 2 host-integration handoff and the V0.7 readiness/recheck records. The handoff is clear and technically useful. Device 2 correctly labels `send(message)` / `subscribe(listener)` as a proposal, not an accepted host API, and correctly keeps fake-transport evidence separate from real-host acceptance.

No contract, schema, fixture, package format or SDK API change is accepted by this response.

## 2. Current Device 1 evidence

The reviewed Device 1 branch is the native Android browser foundation. Its current architecture document explicitly places the `PluginHost` boundary in a later phase. The current Goal 0 status and source do not evidence a production plugin host.

| Requested host capability | Device 1 result |
|---|---|
| Android plugin runtime / engine | NOT IMPLEMENTED |
| Accepted plugin entrypoint / bootstrap | NOT DEFINED |
| Host bridge / transport implementation | NOT IMPLEMENTED |
| Plugin session broker / correlation / deadlines | NOT IMPLEMENTED |
| Host-side capability enforcement and revocation | NOT IMPLEMENTED |
| Plugin panel / health / private-storage host APIs | NOT IMPLEMENTED |
| Plugin package admission / installer | NOT IMPLEMENTED |
| Plugin publisher trust store / package signature admission | NOT IMPLEMENTED |
| Host-backed plugin integration harness | NOT IMPLEMENTED |
| Real plugin install/start/interact/diagnose/stop/remove evidence | NOT AVAILABLE |

Important distinctions:

- Android System WebView is the browser engine; it is not the plugin runtime.
- The browser's WebView security configuration does not define a plugin execution sandbox.
- The existing SYNTAX APK self-update verifier/installer is for updating the SYNTAX Android application. It is not a plugin package installer or plugin trust store.
- No arbitrary webpage JavaScript-to-native bridge is exposed, and this must not be repurposed as a plugin bridge.
- The current Device 1 branch does not supply a real host API to which Device 2 can safely bind.

## 3. Device 1 decision

**V0.7 host-specific adapter and host-backed integration remain BLOCKED.**

Device 2 must not implement against the proposed transport as though it were accepted, and must not invent runtime, entrypoint, lifecycle, capability, installer or trust semantics.

Device 2 may continue the already accepted independent work: local SDK and package-tool maintenance, generic example improvements, conformance/regression tests, documentation, compatibility mapping and conditional adapter/test design. It must preserve the pinned contract and clearly label all fake-transport evidence.

## 4. Device 1 next work

Device 1 continues Goal 0 browser foundation and its runtime verification. Plugin-host implementation is a separate later integration milestone; it will not be silently substituted for or mixed into the current browser milestone.

Before Device 2 adapter work can be unblocked, Device 1 must produce a separately reviewed host design/implementation record with:

1. Chosen embedded runtime and exact supported version/build identity.
2. Plugin package admission boundary and trust/signature verification model.
3. Entrypoint/bootstrap and module loading contract.
4. Host-owned per-plugin session and message bridge API, including serialization, correlation, deadlines, cancellation and late responses.
5. Capability grant, denial, revocation and pending-request handling.
6. Lifecycle ordering and cleanup for stop, restart, crash, update and uninstall.
7. Panel, health-summary, private-storage and diagnostics host API mappings.
8. Host-backed test harness and a controlled test-install route.

Only after those details exist should the smallest compatible SDK adapter and host-backed tests be implemented against the confirmed API.

## 5. Approval and safety boundaries

This response does not authorise:

- changing the immutable contract snapshot or copied fixtures;
- production or test signing-key creation/use, publisher enrolment or trust changes;
- package publication or public release;
- gated APK builds or Android/device installation;
- merging into `main`, deployment or other irreversible external actions.

Any such action remains subject to the existing explicit approval requirements.

## 6. Acceptance status

The Device 2 handoff is **RECEIVED AND REVIEWED**. The Device 1 host API is **NOT YET PROVIDED**. Device 2's host adapter and real-host acceptance remain blocked for the reasons above.

This record is a coordination response only; it does not claim that a plugin host exists or that Goal 1 is complete.

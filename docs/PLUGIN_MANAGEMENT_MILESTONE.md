# SYNTAX Plugin Management Milestone — Device 2

**Milestone owner:** Device 2  
**Status:** Planned / in progress  
**Working branch:** `work/plugin-management-device-2`  
**Handoff:** [PLUGIN_MANAGEMENT_DEVICE_2_HANDOFF.md](./PLUGIN_MANAGEMENT_DEVICE_2_HANDOFF.md)

## Current phase — Build the built-in Plugin Management System

Device 2 must first complete the bounded Plugin Management System (PMS) as a permanent part of the SYNTAX application. It is management infrastructure, not an individual plugin.

Deliver in independently testable increments:
- PMS 0.1 — core models and repository foundation
- PMS 0.2 — built-in management UI
- PMS 0.3 — local lifecycle controls
- PMS 0.4 — permission and trust foundation
- PMS 0.5 — controlled installation boundary
- PMS 0.6 — mandatory integration checkpoint with Device 1's installer/updater

At every increment, report what is implemented, tests actually run and their results. Keep the scope bounded and preserve existing browser behaviour and the approved black-and-green UI. No marketplace, advanced plugin runtime or individual plugin implementation is part of this phase.

## Mandatory completion gate

After PMS 0.6:
1. Stop Device 2 development.
2. Produce the checkpoint report required by the handoff.
3. Compare the proposed management/installation interface with Device 1's actual installer/updater contract.
4. Record compatibility, security boundaries, unresolved questions and integration risks.
5. Wait for review and agreement before deeper integration.

Do not declare the milestone complete solely because the design or interfaces are documented; the version acceptance criteria and test evidence must be met.

## Next phase — Build actual SYNTAX plugins

**This phase starts only after the Plugin Management System milestone is completed and its integration checkpoint is reviewed.**

Once approved, switch Device 2's assignment from management infrastructure to developing actual SYNTAX plugins that will be managed by the built-in Plugin Management System.

The specific plugin list, order, capabilities and permissions will be planned as a separate milestone. Do not start implementing individual plugins early or expand the current PMS milestone to include them.

## Priority and boundaries

- Device 1 continues to prioritize the secure SYNTAX application installer/updater in parallel.
- Device 2 owns the PMS workstream until the completion gate.
- The PMS must integrate with Device 1's agreed interface; it must not duplicate the application updater.
- Preserve signing identities and secrets. No APK build/sign/release, publication, merge or irreversible action without explicit approval.
- Required end-user validation is on the physical phone; Termux testing is not a substitute.

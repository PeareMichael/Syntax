# SYNTAX Installer, Installer UI and Full-App Theme Milestone

**Status:** Active — implementation branch opened  
**Working branch:** `feature/installer-full-ui-milestone`  
**Baseline:** `feature/green-black-brand-refresh` at `bac64c9a26fb5440879905da54a230894021fa35`  
**Owner:** SYNTAX project owner  
**Device 1:** Host-app updater, installer experience and full-app theme  
**Device 2:** Independent Plugin Management System (PMS)

## Goal

Deliver these three parts together as one milestone, extending the approved SYNTAX browser baseline rather than replacing it:

1. A complete secure host-application update/installer engine.
2. A dedicated, polished Installer & Updates screen with functional subpanels.
3. A coherent black-and-green UI theme applied throughout the application.

The existing browser layout, navigation, tabs, working browser functions, Android signing identity and updater publisher trust anchor must be preserved.

## Device 1 work sequence

- [ ] Audit and retain the existing update discovery, signed-manifest verification, APK download, digest/package/version/signer checks and Android installer hand-off.
- [ ] Close any engine gaps found by source and test review; expose observable operation states/progress without weakening verification.
- [ ] Add a dedicated Installer & Updates entry point in the SYNTAX menu.
- [ ] Build a full themed installer dashboard: current version, update availability, check, download, verification, Android hand-off, outcome, errors and retry.
- [ ] Add installer subpanels for update details, download/verification details and retained/pending installer state.
- [ ] Ensure all controls are functional, state-aware, accessible and safe during activity recreation.
- [ ] Establish reusable theme components/tokens and apply them consistently to Settings, Downloads, Bookmarks, History, Privacy, dialogs, subpanels, buttons, cards and progress/status surfaces.
- [ ] Preserve the approved browser baseline and verify browser regression tests.
- [ ] Run CI/unit tests and source/security review. Record CI separately from physical-phone acceptance.
- [ ] Obtain physical Galaxy A14 validation for the installer lifecycle and full UI before milestone acceptance.

## Device 2 coordination

Device 2 works independently on `work/plugin-management-device-2`. Device 1 must not edit or block that branch, depend on its schedule, or route plugin installation through the host-app updater.

Latest observed Device 2 state at milestone kickoff:
- PMS 0.1–0.6 are marked implemented in its milestone record.
- Its record reports 85 JVM tests passing and Android instrumentation test source compilation.
- Instrumentation execution and physical-phone validation remain outstanding.
- PMS 0.5 is a fake-adapter contract/test path, not a production plugin package installer or execution runtime.
- Device 2's latest verification workflow was pending when inspected; do not mark its final verification complete until the run is read back.

After Device 1 completion and verification, inspect Device 2's actual branch head and evidence, then integrate only the implementation that is genuinely complete. Conduct a joint architecture, security, compatibility, lifecycle and functionality review before accepting integration. Keep host-app updates and plugin package lifecycle separate.

## Security and approval boundaries

- Preserve the existing Android app signing identity and updater publisher trust anchor.
- Do not generate, rotate, export or replace signing keys.
- Android's normal installation confirmation remains mandatory; no silent install or platform-security bypass.
- No GitHub release publication, APK build/sign/release, merge, deployment or other irreversible/external action without explicit owner approval.
- Do not claim tests, publication or physical-device checks passed without direct evidence.
- Do not use Termux or emulator testing as a substitute for physical-phone validation.

## Acceptance

The milestone is complete only when all three Device 1 deliverables are implemented and reviewed, automated checks pass, the browser baseline remains intact, physical-device checks are recorded, and the Device 2 integration review is complete with limitations clearly documented.

# SYNTAX — Master User Decisions

**Decision date:** 2026-12-24  
**Status:** User-selected recommendations; accepted product direction  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `main`  
**Scope:** First two SYNTAX goals only

The user selected **all recommendations** in the 28-item SYNTAX Master Decisions Checklist. Where the recommended option was C or D, that recommended option is selected (not a blanket selection of option A).

## Goal 1 — Native Android browser

| # | Decision | Selected direction |
|---:|---|---|
| 1 | Browser identity | Display name **SYNTAX**. Recommended permanent Android application ID: `com.pearemichael.syntax`. |
| 2 | Rendering engine | Evaluate Android System WebView and GeckoView; choose after comparative compatibility, security, maintenance and device testing. |
| 3 | Browser features | Complete everyday browser: tabs, bookmarks, history, downloads, search, navigation, private browsing, settings and site permissions. |
| 4 | Privacy | Privacy-first; no browsing telemetry by default, clear data controls, private browsing and secure connection handling. |
| 5 | Appearance | Dark interface with restrained purple accents. |
| 6 | Android compatibility | Select the widest reliably supportable Android range after compatibility research and testing. |
| 7 | Browser updates | Automatically check GitHub for updates, show available versions, download and verify, then hand off to Android's installer. |
| 8 | Update security | Design the strongest practical verification system, including checksums, application identity, signing-certificate continuity and compatibility checks. |
| 9 | Release channels | Stable releases only initially. |
| 10 | Downloads | Full download manager, including progress, pause/resume where supported, cancellation and file handling. |

## Goal 2 — Independent plugin platform

| # | Decision | Selected direction |
|---:|---|---|
| 11 | Plugin installation | Support direct installation from supported GitHub repositories, releases and compatible package links. |
| 12 | Plugin architecture | Select the safest architecture that satisfies independently packaged plugins and the documented, versioned API. |
| 13 | Plugin security | Strongest practical security: default-deny permissions, explicit approval, revocation, package validation and tested/documented runtime isolation. |
| 14 | Publisher trust | Verify package integrity and publisher identity; clearly identify unknown publishers. |
| 15 | Plugin management | Full management: install, update, enable, disable, uninstall, inspect permissions and recover from failures. |
| 16 | Appearance | Plugins follow the SYNTAX dark-purple design system. |
| 17 | Plugin storage | Design the safest practical storage model, favouring private per-plugin storage, quotas and clear data controls. |
| 18 | Plugin updates | Independently update plugins without rebuilding the browser when API compatibility permits. |

## Universal Diagnostics and reusable template

| # | Decision | Selected direction |
|---:|---|---|
| 19 | Diagnostics capabilities | Determine full diagnostic coverage, including browser/plugin health, compatibility, permissions, update status, errors and useful reports. |
| 20 | Diagnostic actions | Read-only diagnostics by default; potentially risky repair actions require separate approval. |
| 21 | Reports | Provide both detailed privacy-filtered reports (copy/export and explanations) and a simple overview. |
| 22 | Master template | Full reusable template plus automated plugin project generation/scaffolding, including manifest, API integration, permissions, lifecycle, storage, UI, logging, tests and release guidance. |
| 23 | Second independent plugin | Select the best second plugin based on what the template and independent plugin architecture need to prove. |

## Development, testing and delivery

| # | Decision | Selected direction |
|---:|---|---|
| 24 | Development approach | Maximum practical automation. The assistant makes routine technical and sequencing decisions and avoids routine interruptions. |
| 25 | Testing standard | Full testing wherever technically possible, including automated, security, clean-build, installation, physical-device and regression testing. |
| 26 | Device acceptance | Verify on the user's actual Android device as well as automated/emulator environments. |
| 27 | Delivery | Deliver both a complete source code repository and a verified personal-use release APK. |
| 28 | Future scope | Complete and verify the first two goals before considering additional features or platforms. |

## Governance and approval boundaries

These decisions establish product direction; they do not grant blanket authorization for sensitive or irreversible actions.

- No signing operation is authorized by this decision record. Obtain explicit approval for each signing operation.
- Do not create, replace, export, change or otherwise alter signing keys or their custody arrangement without explicit approval.
- Do not publish or create a public release, deploy, spend money, make paid commitments, change sensitive permissions, or perform destructive/irreversible actions without the required explicit approval.
- Use Android's supported installer handoff; do not promise silent self-installation.
- No browsing telemetry by default. No automatic repair by default.
- Do not execute arbitrary downloaded native Android code as plugins.
- Keep SYNTAX independent from EXTENZA and other projects. Preserve the existing EXTENZA-specific plugin repository and functionality; do not repurpose it without a separate decision.
- The existing action plan's acceptance criteria remain authoritative. A feature is not complete without evidence for the exact source commit and artifact; physical installation and operation require real device evidence.
- Routine technical choices within this approved scope may be made autonomously. Stop and ask only for genuine blockers or actions requiring approval.

## Implementation note

The selected recommendations that delegate a technical choice to the assistant (items 2, 6, 8, 12, 13, 17, 19, 22, 23 and 25) are not invitations to guess. Record the evaluation, rationale, trade-offs, test evidence and final selection in the relevant architecture/decision records before treating those technical choices as settled.

**No implementation, signing, publishing, merge, deployment or release action is authorized by this decision record itself.**

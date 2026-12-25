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


---

## Later owner decisions and priority changes — 25 December 2026

These later decisions supplement and, where stated, supersede earlier dated entries. The earlier records remain preserved as history.

### D-NEW-01 — Goal -1 is the highest priority
The owner accepted **Goal -1 — Full Project Consolidation and Recovery** as the new highest priority. Audit and consolidate all previous SYNTAX work before starting Goal 0 implementation. Preserve all useful source, tests, workflows, contracts, architecture, documentation and history. Remove only confirmed duplication/unneeded material after the complete inventory. No destructive deletion, branch deletion, history rewrite, merge or discard of uncertain work without explicit approval.

### D-NEW-02 — Goal 0 is the minimum core foundation
After Goal -1, the immediate product milestone is **Goal 0 — SYNTAX Core Foundation**. Deliver the smallest genuinely usable, installable Android application with:
- A functioning Android browser engine and basic browser interface.
- Address/search input and working navigation controls.
- Basic settings that persist across application restarts.
- GitHub-based update discovery and delivery: identify a compatible newer APK from an official release or controlled manifest, download it, verify integrity and package/signing identity, then hand installation to Android's supported installer for user confirmation.
- An extensible foundation for the later complete browser and independently installable plugin platform.

Goal 0 is not the complete everyday browser and is not the plugin platform.

### D-NEW-03 — Goal sequence
The current sequence is:
1. Goal -1 — Full Project Consolidation and Recovery.
2. Goal 0 — SYNTAX Core Foundation.
3. Goal 1 — Complete Android browser.
4. Goal 2 — Independent plugin host/platform.
5. Goal 3 — Universal Diagnostics and a second independent plugin from the reusable template.
6. Goal 4 — Full CI, installation, update and physical-device acceptance.

### D-NEW-04 — Goal 0 browser engine direction
For the minimum Goal 0 browser, use Android System WebView behind a replaceable internal engine boundary. This is an initial implementation direction, not a final full-browser engine decision. Keep later engine reconsideration evidence-led; do not implement dual engines prematurely.

### D-NEW-05 — Existing approval boundaries remain in force
No APK build may start without explicit approval for the exact build. Generic CONTINUE/autonomous-work instructions are not build approval. Signing operations, key custody changes, merges, destructive/irreversible changes, release/publication/deployment, spending and sensitive account/permission actions retain their separate explicit approval requirements. Android installer handoff must use the supported OS flow and user confirmation.

### D-NEW-06 — Development identities already created and verified
The development Android signing identity and development Ed25519 identity were created by the owner and passed read-only validation in Actions run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730), exact commit `a2048666622faca350bfbce7822745f835f12553`, job `159760552258`, success. Do not ask the owner to recreate or re-enter those development secrets. This verification did not sign or build an APK and does not establish production release/publisher trust readiness.

# SYNTAX — Installer, Installer UI & Full-App Theme Milestone

**Owner:** Device 1  
**Working branch:** `feature/installer-dashboard-full-theme`  
**Baseline:** `feature/green-black-brand-refresh` at `bac64c9a26fb5440879905da54a230894021fa35`  
**Status:** Active — implementation and verification pending  
**Date opened:** 25 December 2026

## Goal

Complete three coordinated deliverables while preserving the approved SYNTAX browser baseline:

1. **Secure host-app installer/update engine.** Complete and verify release discovery, signed-manifest verification, bounded download, digest/package/version/signer checks, private verified-package handling, Android's required installation confirmation, lifecycle recovery, retry/cancel/discard and useful progress reporting.
2. **Dedicated Installer & Updates interface.** Add an obvious entry point and a full installer dashboard with dedicated subpanels for update discovery, download/verification, pending verified package, installation hand-off/results and diagnostics/help. Controls must invoke real engine actions; status must reflect actual state rather than simulated success.
3. **Full-app UI theme.** Extend the approved black-and-green SYNTAX visual language across every existing screen, panel, subpanel, dialog, list, input, button, progress indicator, empty/error/success state and system surface.

## Baseline preservation — non-negotiable

- Use the existing approved browser baseline layout as the foundation.
- Preserve the SYNTAX logo at the left of the centred address/search field, three-dot overflow at the far right, tabs directly below, and existing home/browser content.
- Preserve existing browser navigation, tabs, bookmarks, history, downloads, permissions, privacy and data controls.
- Do not restore Quick Access or redesign/replace the approved browser composition.
- Keep host-app updates separate from Device 2's plugin package management and lifecycle.

## Required acceptance

### A. Engine
- [ ] Latest official release discovery works and handles no-release/network/error states clearly.
- [ ] Manifest signature and all release URL/package/version/digest constraints are verified fail-closed.
- [ ] Download is bounded, cancellable and reports real progress.
- [ ] APK digest, package, version and installed signer continuity are checked before hand-off.
- [ ] Verified APK is retained privately for retry and cleaned safely when discarded/expired.
- [ ] Android's normal installer confirmation and unknown-app-sources permission flow remain mandatory.
- [ ] Installer result is checked against the actually installed package/version; cancel/failure is never reported as success.
- [ ] Rotation/activity recreation and interruption preserve safe pending state.
- [ ] Focused tests cover success, invalid/tampered assets, failure, cancel, retry and lifecycle cases.

### B. Installer interface
- [ ] Dedicated Installer & Updates entry point is accessible from the main SYNTAX menu.
- [ ] Dashboard shows installed version, update status, available version and last check result.
- [ ] Dedicated subpanels present update details, download/verification progress, verified package state, installation result and troubleshooting.
- [ ] Check, download, cancel, install hand-off, retry and discard controls are connected to real operations.
- [ ] Progress and status are based on engine callbacks/Android state; no fake progress or premature success.
- [ ] Loading, empty, unavailable, failed, cancelled, verified and completed states are readable and actionable.

### C. Full UI theme
- [ ] Shared design tokens/components establish the approved near-black surfaces, readable green accents, subdued borders and consistent typography.
- [ ] All existing screens and subpanels use the shared theme.
- [ ] Dialogs, forms, lists, cards, status labels, progress and empty/error states are visually consistent.
- [ ] Contrast, touch targets, scrolling, keyboard/insets and small-screen behaviour are checked.
- [ ] Existing browser functionality and baseline geometry remain intact.

## Device coordination

- Device 1 owns only the SYNTAX host-application updater and this milestone.
- Device 2 independently owns the built-in Plugin Management System (PMS); do not modify or block its branch.
- The latest Device 2 milestone record reports PMS 0.1–0.6 implemented, 85 JVM tests passing on its tested code head, with final branch verification and owner review still pending. Its UI instrumentation and physical-phone validation remain unrun; its plugin package adapter is a fake/test boundary, not a production plugin installer.
- Once Device 1's milestone is complete and verified, inspect the exact current Device 2 branch/commit and integrate only the PMS functionality actually present and verified. Then conduct a joint architecture, security, compatibility, regression and functionality review. Do not imply that the PMS adapter is a production installer or that plugin execution exists unless separately implemented and verified.

## Approval and safety boundaries

- Preserve the existing Android signing identity and updater publisher trust anchor.
- No signing-key generation, rotation, replacement or credential changes.
- No APK build/sign/release, GitHub Release publication, deployment, PR merge, branch deletion/history rewrite or irreversible action without separate explicit owner approval.
- No silent install, Android security bypass, permission bypass or fabricated physical-device results.
- CI/source review and physical-phone validation must be reported separately. Physical validation must use the owner's Samsung phone; Termux is not a substitute.
- Keep progress, blockers, decisions, test commands/results, commit IDs and read-back evidence in this record. Never claim a change is saved or verified without exact GitHub read-back.

## Starting source assessment

At milestone start, the existing branch already contains:
- `BrowserUpdateChecker`: official GitHub latest-release lookup and signed-manifest verification.
- `BrowserUpdateManifest`: strict manifest parsing/signature and APK digest validation.
- `BrowserUpdateInstaller`: DownloadManager-based bounded download, private cache copy, digest/package/version/signer verification and FileProvider hand-off.
- MainActivity update actions are still exposed primarily through Settings and modal dialogs. There is no dedicated installer dashboard/subpanel navigation or coherent full-app shared panel system yet.
- The existing baseline is programmatic Android UI and currently has a compact black/green browser screen.

This is a source inventory, not proof of live update delivery or physical installer validation.

## Progress log

- 2026-12-25: Opened milestone branch from approved browser baseline commit `bac64c9a26fb5440879905da54a230894021fa35`.
- 2026-12-25: Initial source review confirmed the updater engine foundations exist and the dedicated installer dashboard/full-app themed subpanels remain to be delivered.
- 2026-12-25: Device 2 records report PMS 0.1–0.6 implementation and 85 passing JVM tests; final branch verification/owner review, UI instrumentation and physical-device validation remain outstanding.

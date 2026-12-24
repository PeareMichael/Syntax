# SYNTAX — Master Product Roadmap

**Status:** Initial baseline — proposed for staged implementation  
**Product:** SYNTAX  
**Primary repository:** https://github.com/PeareMichael/Syntax  
**Default branch:** `main`  
**Visual theme:** Dark interface with restrained purple accents  
**Platform priority:** Android first  
**Project relationship:** Independent new project. EXTENZA is a lessons-learned reference only; its implementation is not to be copied blindly.

---

## 1. Product vision

SYNTAX is an Android browser and reusable plugin platform. It will provide a reliable browser that can receive updates through GitHub and host independently developed plugins. A reusable Universal Diagnostics Plugin Template will establish the shared architecture and compatibility contract for future specialist plugins.

The project has two primary product goals:

1. **SYNTAX Browser:** a usable Android browser with a secure GitHub-based browser update flow and GitHub-based plugin discovery, download, installation, update and removal.
2. **Universal Diagnostics Plugin Template:** a complete reference plugin and cloneable foundation for future plugins, designed to reduce duplicated work and make independently developed plugins compatible with the browser.

The browser and plugin foundation must be designed and tested together. The first complete plugin will be a diagnostics/admin plugin based on the universal template. It will serve as the end-to-end proof that the browser, plugin host, permissions, lifecycle, UI and package/update mechanisms work together.

## 2. Product principles and non-goals

- Build a dependable, personally usable Android product before expanding scope.
- Browser foundation and plugin foundation are co-designed; do not bolt plugins onto an unstable browser.
- Keep plugins independent of private browser internals. Use a documented, versioned host API.
- Prefer independently updatable plugins so plugin changes do not require a browser APK rebuild when the existing host API supports them.
- Browser code changes still require a new compatible Android application package.
- Do not promise silent self-installation: normal Android app updates must use Android's supported installer flow and any required user confirmation.
- Preserve app data and installed plugins across compatible browser updates.
- No public/commercial release or Play Store process is assumed. Personal-use delivery is the initial target.
- Do not carry over EXTENZA source code or architecture without inspection, justification and fresh verification.
- Do not introduce unrelated platforms or features before Android acceptance criteria are met.

## 3. Visual design system

The default SYNTAX theme is a **dark purple theme**:

- Near-black / deep charcoal foundations.
- Restrained purple as the primary accent for focus, selected states and key actions.
- Muted supporting surfaces and subtle borders.
- Clear contrast, readable typography and accessible control states.
- Consistent visual language across browser chrome, settings, plugin manager, diagnostics UI and future plugins.
- Avoid neon overload, excessive gradients and visually noisy dashboards.

The theme is part of the product design baseline. Shared UI tokens/components should be documented so plugins can integrate visually without duplicating the browser's styling.

## 4. Core architecture

The architecture should be modular and documented before substantial implementation.

### 4.1 Browser application

Responsibilities:
- Browser navigation and rendering.
- Address/search input and navigation controls.
- Tabs and tab lifecycle.
- Back/forward, reload and stop.
- Bookmarks and browsing history.
- Downloads and download status.
- Browser settings and data management.
- Browser-owned native surfaces for trusted system/plugin interactions.
- Plugin manager and update centre.
- Host API, permission broker and plugin runtime integration.

### 4.2 Plugin host and SDK

Define a versioned plugin contract covering:
- Plugin identity and manifest.
- Plugin API and capability negotiation.
- Supported host API versions and Android compatibility.
- Install, validate, enable, disable, start, stop, update and uninstall lifecycle.
- Permission requests and revocation.
- Namespaced plugin storage and settings.
- Structured logging, diagnostics and error reporting.
- Resource cleanup and lifecycle recovery.
- UI integration rules.
- Automated contract and compatibility tests.

Plugins must not rely on undocumented internal browser classes or direct unrestricted access to browser data. Prefer narrow, capability-based host APIs.

### 4.3 Plugin package and trust model

A plugin package must be checked before it can be installed or executed:
- Package structure and manifest validity.
- Package integrity and cryptographic hash.
- Publisher identity/signature where the package format supports it.
- Publisher trust state and explicit review for unknown publishers.
- Host API and Android compatibility.
- Requested capabilities and permissions.
- Version and update relationship.
- Safe handling of malformed, incomplete or interrupted downloads.

A GitHub URL is a source location, not proof that a plugin is trustworthy. Unknown publishers must not be silently trusted. Plugin execution remains blocked until required validation and permission checks pass.

### 4.4 Runtime isolation and lifecycle

Define the safest practical Android-compatible execution model before implementing plugin execution. Document its actual security limits; do not call a design a sandbox unless isolation is technically enforced and tested.

Required lifecycle behaviour:
- Install and validate before activation.
- Explicit enable/disable controls.
- Start/stop and restart recovery.
- Resource and permission cleanup.
- Safe update and rollback strategy.
- Uninstall with clear data-retention/deletion confirmation.
- Prevent one plugin's failure from unnecessarily breaking the browser or other plugins.

### 4.5 GitHub release and update services

Use GitHub Releases and a documented registry/manifest approach.

**Browser update flow:**
1. Check the configured official release source.
2. Compare numeric version codes and supported release channels.
3. Display version information and release notes.
4. Select the correct compatible APK.
5. Download to a controlled temporary location.
6. Verify SHA-256 and expected package identity.
7. Verify signing certificate continuity against the installed app.
8. Hand off to Android's supported package installer.
9. Confirm the installed version after the user completes installation.
10. Preserve app data and installed plugin state where compatible.

A browser APK update requires a compatible application ID and signing identity. Android's installer controls installation and confirmation; the browser must not claim silent self-updating.

**Plugin update flow:**
1. Check registry and/or configured GitHub repository/release.
2. Compare plugin version and host API compatibility.
3. Display release notes and requested permission changes.
4. Download the package.
5. Verify integrity, publisher trust and package structure.
6. Ask the user before installation/update.
7. Install safely, preserving plugin data according to the migration contract.
8. Verify the new version and restore/rollback safely on failure.

Direct GitHub repository/release/package links must remain a supported acquisition route, subject to validation. Provide retry and cleanup for interrupted downloads.

## 5. Universal Diagnostics Plugin Template

The Universal Diagnostics Plugin is both:
- The first complete reference plugin; and
- The reusable template from which future specialist plugins can be cloned.

The template should provide:
- Standard manifest and package layout.
- Shared SDK/API integration.
- Compatibility declarations and checks.
- Permission declaration and request examples.
- Plugin lifecycle implementation.
- Namespaced settings and storage.
- Browser-consistent purple-themed UI integration.
- Structured logs and diagnostic reporting.
- Error handling and lifecycle recovery.
- Update metadata and release packaging.
- Security/integrity validation hooks.
- Unit, integration and host-contract tests.
- Clear documentation and a repeatable release workflow.

The diagnostics plugin should demonstrate real browser/plugin health information, plugin state, compatibility, permission state, update status and useful error reporting. It must not be a placeholder dashboard.

### Template reuse strategy

- Publish the template as a dedicated GitHub template repository.
- Keep the template's shared contract/SDK versioned.
- New plugins should be created from the template with their own identity, repository and release history.
- Shared SDK improvements should be adopted deliberately through versioned dependencies or documented template refreshes; cloning must not create hidden coupling.
- Test at least one second, independently created plugin against the same browser and host API before declaring the template proven.

## 6. Plugin management experience

The browser's plugin manager should provide:
- Installed plugins inventory.
- Plugin name, ID, version, source, publisher/trust state and status.
- Check for updates.
- Update one plugin and Update all, with explicit confirmation and visible progress.
- Download from GitHub link.
- Install from supported package/release sources.
- Enable/disable and start/stop where applicable.
- Compatibility and permission information.
- Retry and cleanup for incomplete downloads.
- Safe uninstall and explicit data deletion confirmation.
- Clear warnings for unknown publishers, incompatible packages and permission changes.

The plugin manager should use browser-owned native UI for trusted management surfaces. Plugins should not be allowed to inject arbitrary HTML/JavaScript into privileged browser chrome.

## 7. Phased roadmap and acceptance gates

Progress states are: **Planned → In development → Testing → Verified → Complete**. A task is not complete without evidence for its acceptance criteria on the exact commit being assessed.

### Phase 0 — Repository and project controls

Work:
- Verify GitHub repository access and write permission.
- Confirm default branch, branch strategy and workflow permissions.
- Establish project records, issue/decision tracking and protected working practices.
- Add this master roadmap and the development/prevention standard.
- Establish build/test CI that does not accidentally publish APKs or releases.

Exit criteria:
- Repository setup is read-back verified.
- One authoritative roadmap and development standard exist.
- CI can run safely on the intended branch.
- No unapproved release, signing or destructive action has occurred.

### Phase 1 — Architecture and compatibility contract

Work:
- Document browser modules and boundaries.
- Define plugin manifest, package format and versioned host API.
- Define permission/capability model.
- Define storage, lifecycle, error handling and runtime isolation model.
- Define update/registry metadata and trust model.
- Define shared purple UI tokens and plugin UI integration.
- Define test strategy and acceptance criteria.

Exit criteria:
- Architecture and API specifications are reviewed and internally consistent.
- Browser/plugin interfaces are testable before full implementation.
- Security assumptions and limitations are documented.
- No major implementation begins on undocumented interfaces.

### Phase 2 — Minimum usable browser foundation

Work:
- Implement core Android browser shell and navigation.
- Implement address/search, back/forward, reload/stop and tabs.
- Implement essential settings, bookmarks/history and downloads to the agreed minimum.
- Apply the SYNTAX purple theme consistently.
- Establish automated build, unit and UI/integration checks.

Exit criteria:
- A release-configuration build compiles.
- Core browsing works on a physical Android device.
- Basic browser state survives normal close/reopen as specified.
- No placeholder is presented as a completed feature.

### Phase 3 — Plugin host foundation

Work:
- Implement plugin inventory and manifest parsing.
- Implement package acquisition and validation.
- Implement permissions/capabilities and user approval.
- Implement lifecycle, storage, status and safe uninstall.
- Implement runtime isolation according to the approved Android-compatible design.
- Implement native browser-owned plugin management UI.

Exit criteria:
- A test plugin can be acquired, validated, installed, enabled, disabled and removed.
- Invalid, incompatible and untrusted packages are blocked or clearly held for review.
- Permission and lifecycle behaviour is tested.
- Plugin failures do not crash the browser in the tested scenarios.

### Phase 4 — Universal Diagnostics Plugin and reusable template

Work:
- Build the complete diagnostics/admin plugin from the shared template.
- Implement real browser/plugin health checks and useful diagnostic reports.
- Document template cloning and plugin identity setup.
- Add template build, test and release instructions.
- Create a second small independent test plugin from the template.

Exit criteria:
- Diagnostics installs and runs end-to-end in the browser.
- Its permissions, UI, storage and lifecycle work as specified.
- A second independently created plugin also works without browser-specific hacks.
- Both coexist without namespace, storage or lifecycle conflicts.
- Template compatibility tests pass.

### Phase 5 — GitHub browser and plugin update systems

Work:
- Implement browser release checking, notes, compatible APK selection and secure download.
- Verify package identity, checksum and signing-certificate continuity.
- Integrate Android installer handoff and post-install verification.
- Implement plugin registry/release checking and direct GitHub link acquisition.
- Implement plugin update, Update all, permission-change review, migration and rollback/recovery.

Exit criteria:
- A browser update can be discovered, verified and installed through Android's supported flow.
- A plugin can update independently without requiring a browser APK rebuild when the host API remains compatible.
- Incompatible or tampered downloads are rejected.
- Browser updates preserve compatible user data and installed plugins.
- Update failures are recoverable and clearly reported.

### Phase 6 — Personal-use acceptance and delivery

First complete product milestone:
- Install a complete release-configuration SYNTAX APK on the target Android device.
- Browse successfully.
- Acquire and install the Universal Diagnostics Plugin from a supported GitHub source.
- Review and approve its permissions.
- Run real diagnostics and view a useful report.
- Restart/reopen the browser and confirm plugin state/lifecycle recovery.
- Update the plugin independently.
- Verify browser update flow with Android installer confirmation.
- Verify uninstall and data handling.

Final acceptance evidence:
- Exact commit and branch.
- CI run and test results.
- Build output and package metadata.
- Device model/Android version and observed test results.
- APK checksum and package/signature verification where applicable.
- Update and recovery test evidence.
- Known limitations and unresolved issues.

No release is described as delivered until the actual deliverable and required verification are available.

### Phase 7 — Developer ecosystem and later expansion

Only after earlier acceptance gates:
- Improve plugin documentation and developer tooling.
- Expand registry discovery and plugin categories.
- Add further specialist plugins.
- Improve backup/restore and diagnostics.
- Consider additional browser capabilities and future platform targets.
- Consider advanced automation only where security and user consent remain enforceable.

## 8. Quality, testing and release policy

Testing must distinguish:
- Static checks and lint.
- Unit tests.
- Plugin contract tests.
- Integration tests.
- Build/packaging verification.
- Installation tests.
- Physical-device acceptance.
- Update, migration, rollback and recovery tests.

Rules:
- Test the exact latest commit being reported.
- Re-run relevant regression tests after fixes.
- Do not infer device acceptance from CI.
- Do not infer a finished APK from successful compilation.
- Do not infer a signed release from an unsigned build.
- Keep debug builds out of personal-use delivery unless explicitly requested.
- Do not publish or sign without the required explicit approval.
- Keep private keys, passwords and credentials outside GitHub and logs.
- Record evidence, not assumptions.

## 9. SYNTAX development governance

The following lessons from EXTENZA are mandatory prevention rules:

1. One priority at a time; do not start unrelated work before the current gate passes.
2. Inspect the repository and current implementation before changing anything.
3. Make small, controlled, reviewable changes.
4. Compile and run relevant tests after integration changes.
5. Verify the exact latest commit, not an earlier successful run.
6. Distinguish planned, implemented, built, tested, installed, device-verified and delivered.
7. Never claim completion without evidence and read-back.
8. Protect working code; no unnecessary resets, rewrites or destructive changes.
9. Investigate root causes instead of stacking patches.
10. Maintain one authoritative roadmap and accurate progress/blocker/decision records.
11. Make routine technical and sequencing decisions autonomously; avoid routine interruptions.
12. Stop at genuine blockers and approval boundaries.
13. Obtain explicit approval before irreversible actions, signing operations, signing-key arrangement changes, spending, public releases or sensitive access changes.
14. Keep all repository activity traceable. Quiet autonomous work means fewer routine updates, not hidden changes.
15. Do not silently widen scope or treat proposed features as approved requirements.

## 10. Initial repository layout (target)

The following is a suggested structure, not a claim that these files already exist:

```text
Syntax/
├── README.md
├── docs/
│   ├── MASTER_ROADMAP.md
│   ├── DEVELOPMENT_RULES.md
│   ├── ARCHITECTURE.md
│   ├── PLUGIN_API.md
│   ├── SECURITY_MODEL.md
│   ├── UPDATE_SYSTEM.md
│   ├── TEST_STRATEGY.md
│   └── decisions/
├── app/
├── plugin-sdk/
├── plugin-host/
└── .github/
    └── workflows/
```

The dedicated `Syntax-plugin-foundation` repository is intended to hold the reusable Universal Diagnostics Plugin Template once its contract and initial implementation are ready. The browser repository remains the source of truth for the host API and compatibility requirements.

## 11. Immediate next actions

1. Verify and record repository access, branch and Actions configuration.
2. Establish the project development/prevention standard in GitHub.
3. Create the architecture and plugin-contract specifications.
4. Review the architecture before beginning browser implementation.
5. Implement and verify the browser foundation.
6. Implement the plugin host and Universal Diagnostics template against the agreed contract.

---

**Current status:** Roadmap baseline recorded. No application features, build, APK, signing operation, plugin runtime or update flow are implied to be implemented by this document. Each phase must be verified independently before being marked complete.

# SYNTAX — First Two Goals Master Action Plan

**Status:** Expanded planning baseline; documentation and design only.  
**Product:** SYNTAX native Android browser and independently installable plugin platform.  
**Browser repository:** https://github.com/PeareMichael/Syntax  
**Current plugin reference repository:** https://github.com/PeareMichael/-Adim-diagnostics-plugin  
**Visual baseline:** Dark interface with restrained purple accents.  
**Scope:** Goal 1 (native Android browser) and Goal 2 (plugin platform, Universal Diagnostics and proven master template) only. Later product goals are explicitly out of scope.

> This plan is a sequence of design, implementation, verification and release gates. A checked item means evidence exists for the exact source commit and artifact. Documentation, a successful build, or a simulated test alone never proves physical installation or correct operation.

---

## 0. Mission and non-negotiable outcome

Deliver two independently versioned but jointly engineered products:

1. **SYNTAX Browser:** a native Android application that provides dependable everyday browsing and can discover, download, verify and hand off compatible browser updates from GitHub using Android's supported installation flow. It also hosts the plugin manager and the official plugin API.
2. **SYNTAX Plugin Foundation:** an independently installable plugin system, proven by a real Universal Diagnostics plugin, then a reusable master template from which a second independent plugin can be generated and verified.

The browser and plugin must be designed together from the first contract. They must not rely on undocumented internals, accidental matching versions, or manual code edits in the browser for ordinary plugin changes.

### Definition of success

- A release-configuration browser APK installs and runs on a real Android device.
- Core browsing works reliably.
- Browser update discovery, validation, download and Android installer handoff work and are verified.
- The plugin manager installs a separately packaged plugin from a supported GitHub source.
- The plugin is validated before activation and communicates only through the documented, versioned API.
- Permission grant, denial and revocation work as specified.
- Plugin enable, disable, restart, update, uninstall and recovery work.
- Universal Diagnostics provides real, privacy-safe checks rather than a placeholder screen.
- A second plugin generated from the master template works independently of Diagnostics.
- Both repositories declare and test the same host/plugin contract version.
- The exact source commits, build artifacts, checksums, tests and device evidence are recorded.

No item is complete merely because its source exists.

---

## 1. Lessons from previous projects — mandatory prevention controls

The following failure patterns are treated as design constraints:

| Previous failure pattern | Prevention built into this plan |
|---|---|
| Implementing features before the foundation was stable | Architecture and acceptance gates precede dependent code. |
| Browser and plugin assumptions drifting apart | One versioned host contract, mirrored compatibility declarations and cross-repository tests. |
| Repeated patches hiding root causes | Reproduce, isolate, identify root cause, fix once and add a regression test. |
| Missing imports, package-builder regressions and integration breakage | Clean-checkout builds, dependency/import checks, package-structure tests and full relevant regression runs. |
| Android API/minimum-version mismatches | Explicit min/target SDK policy, device/API matrix and tests on the declared minimum and target environments. |
| Build success being mistaken for installability | Verify APK metadata, signing identity, install, launch, core operation and update on device. |
| Incomplete regression testing | Baseline test inventory, risk-based regression suite and exact-commit test evidence. |
| Unsigned or wrongly signed APKs being treated as release-ready | Separate debug/test and personal-use release states; signature and certificate continuity verification. |
| Signing-key confusion or loss of update continuity | Dedicated SYNTAX release identity, user-controlled custody, secure backups and per-operation approval. |
| Updates losing app data or installed plugins | Upgrade, migration, rollback and data-preservation tests. |
| Plugin trust, permission or lifecycle gaps | Package validation, publisher trust, least privilege, explicit consent, lifecycle contract and failure isolation. |
| Overclaiming sandbox protection | Choose a runtime only after threat modelling; document and test actual isolation boundaries. |
| GitHub changes not being verified | Read-back exact paths, branch, commit SHA and blob SHA after every authoritative write. |
| Scope mixing between projects | SYNTAX has its own package ID, API, keys, publisher model, docs and release records. EXTENZA is lessons/reference only. |
| Work stopping without a usable checkpoint | Maintain current phase, evidence, blockers, approvals and a precise next action in GitHub. |

**Permanent engineering response to a failure:** stop progression when a critical defect appears; preserve the last known-good commit/artifact; reproduce the defect; identify the root cause; make a controlled fix; add a regression test; rerun focused and full relevant tests; verify the exact resulting commit. Do not stack speculative patches or report an unverified workaround as a fix.

---

## 2. Scope boundary

### Included in the first two goals

- Native Android browser application.
- Browser UI, navigation, tabs, rendering engine, downloads, bookmarks, history, settings and data management at the agreed minimum usable level.
- GitHub-based browser release discovery, secure APK download and Android installer handoff.
- Plugin discovery/acquisition from supported GitHub repository/release/package links.
- Plugin package format, manifest, validation, publisher trust and integrity.
- Plugin host, runtime, permissions, lifecycle, storage, UI contribution and compatibility API.
- Universal Diagnostics reference plugin.
- Reusable master plugin template and generator/scaffold.
- Test harness, contract fixtures, compatibility matrix, release evidence and recovery.
- Purple design system shared between browser and plugin surfaces.

### Explicitly excluded until these two goals pass

- Desktop, iOS or other platform ports.
- A general-purpose app builder or operating system.
- Public/commercial service commitments, paid infrastructure or Play Store launch.
- Unrelated AI, trading, automation or specialist products.
- Arbitrary downloaded native Android code as a plugin execution mechanism.
- Silent APK self-installation or claims that Android installer confirmation can be bypassed.
- Automatic repair actions or background data collection not separately designed and approved.

Any proposed scope expansion must be documented with its cost, security, compatibility and schedule impact and must receive explicit approval before implementation.

---

## 3. Governance and source-of-truth rules

### Repository responsibilities

**Browser repository — `PeareMichael/Syntax`**
- Authoritative source for browser architecture and host behaviour.
- Owns Plugin API versions, capability identifiers, permission broker, package validation rules, runtime contract, browser-owned plugin UI, browser updates and compatibility policy.
- Owns the master roadmap, architecture, threat model, API specification, test strategy and decision records.

**Plugin repository — `PeareMichael/-Adim-diagnostics-plugin`**
- Existing repository currently contains EXTENZA-specific documentation, manifest identity, runtime calls and implementation.
- It is not currently a verified SYNTAX plugin.
- Preserve all existing EXTENZA files and functionality. Do not silently repurpose or break them.
- Add a clearly separated SYNTAX migration/compatibility plan only after inspecting the full tree and recording the baseline.
- Reusable diagnostic ideas may be adapted; EXTENZA package IDs, publisher identity, host API calls, capabilities, runtime assumptions and keys must not be copied into SYNTAX.
- If repository history or ownership shows this is not the intended long-term SYNTAX plugin home, stop before changing its role and document the blocker.

### Cross-repository contract governance

- The browser repository is authoritative for host API behaviour.
- The plugin repository declares exact supported API versions/ranges and includes contract tests.
- Both sides record the same contract version and compatibility decision.
- Every breaking contract change requires a version increment, migration note, compatibility impact review and tests against supported plugin versions.
- Pin dependencies and test against explicit versions; do not depend on floating branches or undocumented source state.
- Every cross-repository acceptance record names both commit SHAs and the exact host/plugin versions tested.
- Never claim compatibility based only on matching version strings or successful compilation.

### GitHub change control

- Inspect current files, branches, history and CI configuration before edits.
- Prefer small, reviewable documentation/code changes and preserve working history.
- Never overwrite an unexpected concurrent change; re-fetch and reconcile.
- After each important write, read the exact file back from the intended branch.
- Record commit SHA, blob SHA, changed paths and verification result.
- Keep secrets out of repository files, issues, logs, workflows and artifacts.
- CI must not publish releases, sign APKs, deploy or change permissions unexpectedly.
- Branch protection and required checks should be evaluated and configured before implementation is merged; do not claim protection exists until read-back confirms it.

---

## 4. Phase A — Baseline audit and requirements freeze

### Actions

- [ ] Fetch and inspect every relevant SYNTAX document, source file, workflow, release, branch and commit history.
- [ ] Fetch and inspect the plugin repository's complete file tree, manifest, source, documentation, tests and workflows.
- [ ] Record exact baseline branch and HEAD commit for both repositories.
- [ ] Identify which plugin-repository files are EXTENZA-specific and which ideas are platform-neutral.
- [ ] Inventory existing build tools, Android Gradle Plugin, Kotlin, Java, SDK, dependencies and CI state; do not assume they exist.
- [ ] Identify any undocumented or contradictory requirements across roadmap, signing and update specifications.
- [ ] Create a requirements register with IDs, priority, rationale, owner repository, dependencies and acceptance evidence.
- [ ] Create a decision log and risk register.
- [ ] Define supported Android minimum version, target SDK policy and test-device matrix only after evaluating compatibility and maintenance implications.
- [ ] Freeze the first-release product boundary and explicit non-goals.

### Gate A — audit accepted

- [ ] Both repository baselines and relevant files are inspected.
- [ ] Existing EXTENZA implementation is protected.
- [ ] Contradictions and missing information are recorded.
- [ ] Requirements and non-goals are unambiguous.
- [ ] No implementation begins on unknown APIs or assumed build configuration.

---

## 5. Phase B — Native Android browser architecture

### B1. Platform and rendering-engine decision

The browser application must be a native Android app, not a website wrapped in an APK.

Evaluate candidate website-rendering engines (including Android System WebView and GeckoView) against:
- Android version/device support and update model.
- Security patch cadence and process isolation.
- Cookie, cache, storage and profile control.
- Downloads, file chooser, permissions and media handling.
- Multiple tabs and process/resource behaviour.
- Extension/plugin integration limits.
- Accessibility, performance, memory and battery.
- Offline/poor-network behaviour.
- Licensing, dependency size, maintenance and build complexity.
- Compatibility with the chosen Kotlin/native architecture.

Record a decision matrix and a reasoned choice. Do not choose an engine solely because it is easiest to embed. Keep the rendering engine behind an internal adapter where practical to reduce unnecessary coupling.

### B2. Browser module boundaries

Specify and test boundaries for:
- Application startup, configuration and dependency composition.
- Browser shell and navigation controller.
- Rendering-engine adapter and per-tab lifecycle.
- Address/search bar and URL normalization.
- Back, forward, reload, stop and loading/error states.
- Tab model, tab switching, close and restoration.
- Bookmarks and history.
- Downloads, destination selection, progress, cancellation and cleanup.
- File chooser and supported content handoff.
- Site permissions and Android runtime permissions.
- Cookies, cache, web storage and clear-data controls.
- Settings and preferences.
- Browser-owned trusted UI and dialogs.
- Plugin manager and update centre.
- Logging, crash/error reporting and diagnostics hooks.
- Data migration and backup/recovery.
- Release metadata and update service.

### B3. Browser behaviour and security requirements

- [ ] Correct handling of HTTP/HTTPS, invalid URLs, search queries and redirects.
- [ ] Clear TLS/certificate error handling; never silently ignore certificate errors.
- [ ] Safe handling of mixed content, file/content URLs, external intents and custom schemes.
- [ ] Restrict privileged JavaScript bridges; never expose a broad native interface to arbitrary web content.
- [ ] Keep browser chrome and trusted management UI separate from website content.
- [ ] Handle renderer crashes, out-of-memory conditions, app background/foreground and process recreation.
- [ ] Define tab/session restoration behaviour and limits.
- [ ] Prevent one bad tab or plugin from unnecessarily crashing the whole browser.
- [ ] Provide clear controls for cookies, cache, history, downloads and site permissions.
- [ ] Do not collect telemetry or transmit browsing data by default.
- [ ] Do not put credentials, cookies, full browsing history or sensitive URLs into logs or diagnostics.
- [ ] Provide understandable offline, timeout, DNS and download failure states.
- [ ] Use bounded retries and cancellation; avoid unbounded background work.
- [ ] Keep background services, notifications and battery usage within Android policy and user expectations.
- [ ] Define accessibility, text scaling, touch target and contrast requirements.

### B4. Browser UX and visual system

- [ ] Define navigation layout, address bar, tabs, menus and settings before implementation.
- [ ] Use near-black/deep-charcoal surfaces with restrained purple accents.
- [ ] Define design tokens for colour, typography, spacing, radius, elevation, focus and disabled states.
- [ ] Ensure consistent theme in browser, settings, plugin manager and plugin-contributed UI.
- [ ] Use host-owned components for security-sensitive confirmations and permission screens.
- [ ] Define loading, empty, error, offline, permission-denied and update states.
- [ ] Support accessibility and Android system settings appropriately.
- [ ] Avoid neon overload, clutter and inconsistent plugin styling.

### Gate B — browser architecture accepted

- [ ] Engine choice and rationale documented.
- [ ] Browser modules, data boundaries and lifecycle documented.
- [ ] Android version/device support policy recorded.
- [ ] Security and privacy threat model reviewed.
- [ ] UX states and design tokens documented.
- [ ] Browser APIs needed by plugins are identified without exposing internals.
- [ ] No major browser implementation begins before this gate.

---

## 6. Phase C — Browser data, storage and migration foundation

### Actions

- [ ] Define ownership and schema for settings, bookmarks, history, tabs/session state, downloads metadata, site permissions and plugin registry.
- [ ] Use transactional storage for structured records where appropriate.
- [ ] Define encryption requirements based on sensitivity and Android facilities.
- [ ] Keep plugin data namespaced by immutable plugin ID and data-schema version.
- [ ] Separate browser-private data from plugin-accessible data.
- [ ] Define cache eviction and storage quotas.
- [ ] Define clear-data behaviour for each data category.
- [ ] Define export/import only where explicitly in scope, with privacy and integrity checks.
- [ ] Define database migrations and forward/backward compatibility.
- [ ] Make migrations atomic or recoverable; preserve a recoverable prior state until migration succeeds.
- [ ] Test low-storage, corrupted database, interrupted migration and process death.
- [ ] Never let uninstalling one plugin delete another plugin's data.
- [ ] Explain plugin data retention/deletion during disable, update and uninstall.

### Gate C — data design accepted

- [ ] Data schemas and ownership are documented.
- [ ] Migration and recovery strategy exists.
- [ ] Plugin isolation is defined.
- [ ] Privacy and deletion behaviour are explicit.
- [ ] Data loss scenarios have tests planned.

---

## 7. Phase D — Browser GitHub update and release system

The browser must be able to discover and download updates from GitHub, but Android remains responsible for the final installation confirmation.

### D1. Release source and metadata

- [ ] Define official repository/release source and release channel policy.
- [ ] Define a strict release metadata schema.
- [ ] Use monotonic version codes for Android package updates.
- [ ] Validate semantic display version separately from Android versionCode.
- [ ] Define minimum browser version, supported Android versions, ABI/device requirements and release channel.
- [ ] Define release notes, mandatory update notices and known issues.
- [ ] Handle GitHub API rate limits, network errors, pagination, stale cache and unavailable releases.
- [ ] Never embed a personal GitHub token or long-lived secret in the APK.
- [ ] Prefer public release metadata and unauthenticated read access where possible; any private-repository authentication requires a separate security design and approval.
- [ ] Prevent downgrade or rollback to a vulnerable version unless a documented recovery policy authorises it.

### D2. Safe browser update pipeline

1. Query the configured official release source.
2. Validate metadata schema, repository identity and release channel.
3. Compare installed and offered version codes.
4. Check Android version, ABI and package compatibility.
5. Show version, release notes, download size and relevant warnings.
6. Download into a controlled staging location.
7. Enforce expected size and timeout limits.
8. Verify SHA-256 against trusted release metadata.
9. Verify package name/application ID and APK structure.
10. Verify signing certificate continuity with the installed app.
11. Reject tampered, malformed, incompatible, downgrade or unexpected packages.
12. Hand off to Android PackageInstaller/system installation UI.
13. Explain that user confirmation may be required; never promise silent self-installation.
14. After installation, re-read installed package version and signing identity.
15. Verify launch, essential browser operation and data/plugin preservation.
16. Clean temporary files safely and retain diagnostic failure information without sensitive data.

### D3. Signing and release integrity

- [ ] Freeze the SYNTAX application ID/package name before first release.
- [ ] Use a dedicated SYNTAX release signing identity, never EXTENZA's or another project's key.
- [ ] Maintain one stable signing identity for compatible future updates; changing it can prevent Android from accepting an update.
- [ ] User retains control/custody of the private key.
- [ ] Define encrypted primary storage and separately stored encrypted backups.
- [ ] Keep signing passwords separate from key files in a password manager.
- [ ] Verify backup restoration and certificate fingerprint before relying on backups.
- [ ] Never commit, upload to GitHub, attach to CI, log or send private keys/passwords in chat.
- [ ] Record only public certificate fingerprints and non-secret release metadata.
- [ ] Obtain explicit user approval before creating/changing the signing-key arrangement and before every signing operation.
- [ ] Never initiate signing merely because a build is ready.
- [ ] Define debug/test versus personal-use release build separation.
- [ ] Keep debug builds out of personal-use delivery unless explicitly requested.
- [ ] Verify APK signature, package identity, versionCode, alignment where required, checksum and actual installed certificate.
- [ ] Document key loss, suspected compromise and recovery limitations.

### D4. Browser update recovery

- [ ] Interrupted download resumes safely or restarts cleanly.
- [ ] Corrupt or tampered APK is rejected before installer handoff.
- [ ] Insufficient storage produces a clear failure without damaging the current installation.
- [ ] Installer cancellation leaves the existing browser intact.
- [ ] Failed installation leaves the current app usable.
- [ ] Post-update startup failure has a documented recovery path.
- [ ] App data and compatible plugins remain intact.
- [ ] Update records identify source version, target version, checksum and result.
- [ ] Never delete the currently installed APK or app data as an update workaround.

### Gate D — browser updater accepted

- [ ] Update metadata contract documented.
- [ ] Release source identity validated.
- [ ] Download staging, checksum, package and certificate checks implemented and tested.
- [ ] Android installer handoff verified on device.
- [ ] Post-install version and data preservation verified.
- [ ] Failure/cancellation/recovery paths tested.
- [ ] Signing controls and approval boundaries preserved.

---

## 8. Phase E — Plugin platform architecture and threat model

### E1. Plugin trust boundaries

The browser is the security authority. A plugin must never grant itself permissions or access browser internals directly.

Define separate trust dimensions:
- Package source/location (GitHub repository/release).
- Publisher identity and verification status.
- Package integrity.
- Host API compatibility.
- Declared capabilities.
- User-granted permissions.
- Runtime enforcement state.
- Plugin version and update lineage.

A GitHub URL alone is not trust. A valid checksum alone proves file consistency, not publisher identity. A publisher signature alone does not prove the plugin is safe.

### E2. Runtime decision — no premature sandbox claims

Evaluate viable Android-compatible plugin execution models against:
- Isolation from browser process and other plugins.
- Access to Android native APIs.
- Host bridge attack surface.
- Ability to enforce time, memory, CPU and output limits.
- Storage/network permissions and revocation.
- Debuggability and crash containment.
- Package size and update independence.
- Compatibility with the browser's chosen rendering engine.
- Android version support and security maintenance.

Prefer a constrained, non-native plugin package with a narrow host API. Do not download and execute arbitrary native Android code as the default plugin model. If a different model is proposed, document the threat model, attack surface, mitigations and approval requirement.

The words **isolated** and **sandboxed** may only be used for guarantees demonstrated by the actual implementation and tests. A separate JavaScript context alone must not be represented as a complete security boundary if it can reach privileged host objects.

### E3. Threat model and abuse cases

Document and test:
- Malicious or compromised publisher.
- Compromised GitHub account/repository/release.
- Tampered package or metadata.
- ZIP path traversal, symlink entries, archive bombs and oversized files.
- Duplicate paths, malformed manifests and parser edge cases.
- Downgrade, dependency confusion and plugin ID impersonation.
- Malicious plugin attempting privilege escalation.
- Plugin-to-plugin data access.
- Plugin-to-browser privileged UI spoofing.
- Host bridge injection and untrusted message payloads.
- Resource exhaustion, infinite loops and event floods.
- Storage exhaustion and malicious migrations.
- Revoked permission still being used.
- Update interrupted during staging or activation.
- Runtime crash, host restart and partial install.
- Debug/log/report leakage of private browsing data or credentials.

### Gate E — security model accepted

- [ ] Threat model and trust model documented.
- [ ] Runtime choice justified with enforceable controls.
- [ ] Package format and parser threat mitigations specified.
- [ ] Permission model and data boundaries documented.
- [ ] No plugin receives unrestricted browser or Android access.
- [ ] Security tests and negative cases are part of the acceptance plan.

---

## 9. Phase F — Versioned Plugin API and SDK contract

The Plugin API is the central compatibility boundary between the two repositories.

### F1. Contract elements

Specify and version:
- Plugin ID, publisher ID and immutable identity rules.
- Manifest schema and schema evolution.
- Package format and canonical file list.
- Entry point and runtime declaration.
- Host API version and compatibility range.
- Minimum Android/browser requirements.
- Required and optional capabilities.
- Permission explanation and user-facing purpose.
- Lifecycle hooks and event ordering.
- Async request/response and error semantics.
- Structured event/message schema.
- Namespaced plugin storage and schema migrations.
- UI contribution types and host-owned rendering.
- Logging and diagnostic result formats.
- Network access policy, if any.
- Resource quotas and execution timeouts.
- Dependency declarations and version pinning.
- Update/migration and rollback semantics.
- Uninstall and data deletion semantics.
- Publisher identity and package signature/trust metadata.

### F2. API design rules

- [ ] Use stable, explicit capability identifiers and versions.
- [ ] Validate every request at the native host boundary.
- [ ] Treat plugin messages and payloads as untrusted input.
- [ ] Validate types, lengths, allowed values and payload size.
- [ ] Reject unknown or unsupported privileged requests safely.
- [ ] Return structured success/error results; do not leak stack traces or secrets.
- [ ] Support cancellation and timeout.
- [ ] Make permission revocation effective immediately or at a clearly defined safe boundary.
- [ ] Do not expose arbitrary reflection, filesystem access, SQL, shell, WebView internals or generic native invocation.
- [ ] Never expose cookies, credentials, full history or page DOM by default.
- [ ] Keep APIs additive where possible; version breaking changes.
- [ ] Provide a machine-readable API schema and human-readable examples.
- [ ] Provide a host-side fake/mock implementation for deterministic plugin unit tests.
- [ ] Provide contract tests shared across both repositories.

### F3. Plugin UI contract

- [ ] Browser owns plugin manager, permission prompts, trust warnings and other privileged chrome.
- [ ] Plugins may contribute only documented UI types.
- [ ] No arbitrary injection into browser chrome.
- [ ] Define navigation between plugin views and browser surfaces.
- [ ] Define lifecycle when a plugin UI is backgrounded, closed or the tab changes.
- [ ] Use shared purple theme tokens and accessibility requirements.
- [ ] Bound UI size, actions and event rates.
- [ ] Ensure a plugin cannot impersonate browser/security/system dialogs.

### Gate F — API frozen for first implementation

- [ ] Manifest, package and API schemas are versioned.
- [ ] Lifecycle, capabilities, storage, UI and error contracts are documented.
- [ ] Positive and negative contract tests exist.
- [ ] Both repositories reference the same contract version.
- [ ] A minimal test plugin can be implemented without undocumented assumptions.

---

## 10. Phase G — Plugin package, installation and lifecycle system

### G1. Package structure and validation

- [ ] Define one canonical package layout and manifest schema.
- [ ] Define allowed file types, maximum package/file sizes and path rules.
- [ ] Reject absolute paths, traversal, duplicate normalized paths and unsafe links.
- [ ] Protect against archive bombs, decompression limits and malformed archives.
- [ ] Require an explicit file inventory and hashes for every package file.
- [ ] Verify hashes before activation.
- [ ] Verify publisher signature/trust where supported.
- [ ] Bind package identity, plugin ID, version and publisher metadata together.
- [ ] Reject packages whose contents do not match the manifest.
- [ ] Reject unknown mandatory fields or unsupported schema versions safely.
- [ ] Stage downloads separately from installed plugins.
- [ ] Activate only after all validation and permission checks pass.

### G2. Plugin acquisition from GitHub

- [ ] Support documented GitHub release assets and approved direct package links.
- [ ] Clearly identify repository, release, tag, version, publisher and source URL.
- [ ] Do not assume repository source ZIP is an installable plugin package.
- [ ] Do not install directly from a moving branch without a pinned commit and reproducible package validation.
- [ ] Handle private repositories only through a separately designed secure authentication mechanism; never embed tokens.
- [ ] Handle rate limits, redirects, expired links, unavailable assets and interrupted downloads.
- [ ] Show package size, permissions, compatibility and trust status before installation.
- [ ] Require user confirmation before installing or changing requested permissions.

### G3. Lifecycle state machine

Define and test states such as:
- Discovered.
- Downloading.
- Staged.
- Validating.
- Awaiting user approval.
- Installed.
- Disabled.
- Starting.
- Running.
- Stopping.
- Updating.
- Failed/recovery required.
- Uninstalling.
- Removed.

Specify allowed transitions and reject invalid transitions. Lifecycle operations must be idempotent where practical and safe after process death.

### G4. Install/update/disable/uninstall

- [ ] Validate before activation.
- [ ] Ask before first install and before permission expansion.
- [ ] Preserve plugin data on compatible update.
- [ ] Run versioned migrations transactionally.
- [ ] Retain prior package/data state until new version health checks pass.
- [ ] Roll back safely on failed activation or migration.
- [ ] Disable plugin without deleting its data.
- [ ] Revoke permissions and stop execution on disable.
- [ ] Uninstall only that plugin's files and data according to explicit user choice.
- [ ] Prevent plugin A from deleting plugin B's data.
- [ ] Verify registry consistency after each operation.
- [ ] Recover from interrupted install/update/uninstall after browser restart.
- [ ] Keep last-known-good version available for recovery where safe.

### G5. Resource and failure isolation

- [ ] Bound execution time, message size, output size and event frequency.
- [ ] Define resource policy appropriate to chosen runtime.
- [ ] Terminate unresponsive plugin execution safely.
- [ ] Prevent repeated crash loops with backoff/disabled recovery state.
- [ ] Ensure plugin exceptions cannot crash browser navigation.
- [ ] Ensure one plugin cannot block another plugin's lifecycle indefinitely.
- [ ] Clean up listeners, timers, jobs and resources on stop/revoke.
- [ ] Record sanitized failure reasons.

### Gate G — host lifecycle proven

- [ ] A minimal test plugin installs and starts.
- [ ] Permission grant/denial/revocation works.
- [ ] Disable/re-enable and restart work.
- [ ] Update/migration/rollback works.
- [ ] Uninstall/data handling works.
- [ ] Malformed packages and invalid lifecycle transitions are rejected.
- [ ] Failure isolation and cleanup tests pass.

---

## 11. Phase H — Plugin update system

Plugin updates must be independent of browser APK updates when the installed host API supports the new plugin version.

- [ ] Define plugin release metadata and compatibility declarations.
- [ ] Compare plugin version, host API range, Android requirements and dependencies.
- [ ] Detect permission changes and request renewed consent where required.
- [ ] Verify source, publisher trust, package integrity and complete file inventory.
- [ ] Download to staging and enforce size/time limits.
- [ ] Verify before replacing the active version.
- [ ] Migrate plugin-owned data transactionally.
- [ ] Activate and run bounded health checks.
- [ ] Retain last-known-good version until success.
- [ ] Roll back on failed migration/startup/health check.
- [ ] Support update-one and update-all with visible progress and per-plugin results.
- [ ] Do not silently install a plugin update that expands permissions.
- [ ] Do not silently downgrade.
- [ ] Handle plugin removal from source, revoked publisher trust and compromised releases.
- [ ] Cache metadata safely and revalidate package bytes.
- [ ] Keep browser update and plugin update flows separate but coordinated.

### Gate H — plugin updater accepted

- [ ] Plugin update succeeds without APK rebuild for compatible host APIs.
- [ ] Permission expansion is visible and consented.
- [ ] Tampered/incompatible packages are rejected.
- [ ] Failed migration restores the previous usable plugin.
- [ ] Installed data remains correct.
- [ ] Browser and plugin version pair is recorded.

---

## 12. Phase I — Universal Diagnostics plugin

Universal Diagnostics is the first complete SYNTAX plugin and the reference implementation. It is not allowed to bypass the API or use privileged internal shortcuts.

### I1. Repository migration and separation

- [ ] Preserve the existing EXTENZA implementation and documentation.
- [ ] Record baseline tree, branch and commit before adding SYNTAX-specific work.
- [ ] Separate reusable diagnostic concepts from EXTENZA runtime/API assumptions.
- [ ] Create SYNTAX-specific manifest identity, publisher identity, API adapter and package metadata.
- [ ] Do not copy EXTENZA plugin ID, publisher ID, capabilities, signatures, keys or runtime calls.
- [ ] Keep the SYNTAX implementation independently testable.
- [ ] Document source lineage and deliberate adaptations.

### I2. Diagnostic engine contract

Define stable check fields:
- Unique plugin-scoped check ID.
- Title and category.
- Description and risk/sensitivity classification.
- Required capabilities.
- Bounded execution policy.
- Normalized result status.
- Summary and sanitized details.
- Timestamp and check/engine version.

Use explicit statuses such as Pass, Warning, Fail, Skipped/Unavailable and Not Tested. Never convert missing permission or unsupported feature into a false pass. A runner exception must be distinguished from the underlying system being unhealthy.

### I3. Initial real checks

Subject to the approved API and least privilege:
- Browser version and host API compatibility.
- Browser/plugin runtime availability.
- Plugin installed/enabled/running state.
- Permission grant/denial/revocation state.
- Plugin package manifest and integrity status as reported by the host.
- Plugin update availability/status.
- Plugin-owned storage availability/quota.
- Lifecycle/start-stop health.
- Browser download/update subsystem status exposed through a narrow API.
- Basic safe configuration consistency.

Do not inspect cookies, credentials, full browsing history, page DOM, private page contents or unrelated app files. No telemetry by default. Diagnostic report export must be user initiated and privacy-reviewed.

### I4. Dashboard and reporting

- [ ] Overall status with clear pass/warning/fail/not-tested meanings.
- [ ] Categories and individual check detail.
- [ ] Timestamp, tested version and host API version.
- [ ] Explain what was checked and what was not checked.
- [ ] Explain failure and recommended safe next action.
- [ ] Distinguish measured data from estimates and unavailable information.
- [ ] Provide user-controlled report export only if included in the agreed scope.
- [ ] Redact secrets, sensitive URLs and private browsing data.
- [ ] No automatic repairs; recommendations only unless separately approved.
- [ ] Match SYNTAX purple theme and accessibility rules.

### Gate I — Diagnostics accepted

- [ ] Installs as a separate package.
- [ ] Uses only documented SYNTAX API calls.
- [ ] Permission denial and revocation are handled correctly.
- [ ] Checks return valid normalized results.
- [ ] A failed check does not stop unrelated checks.
- [ ] Resource/time limits are enforced.
- [ ] Dashboard reflects actual results, not placeholder values.
- [ ] Privacy review and data-redaction tests pass.
- [ ] Update, disable, uninstall and recovery are verified on the host.

---

## 13. Phase J — Master plugin template and second-plugin proof

Do not declare the template complete just because Diagnostics can be copied.

### J1. Template extraction

- [ ] Extract only stable, reusable structure from the proven Diagnostics implementation.
- [ ] Remove Diagnostics-specific feature code from generic starter files.
- [ ] Provide unique identity placeholders and safe generation rules.
- [ ] Include manifest, entry point, lifecycle, API adapter, capability declarations, storage namespace, UI examples and error handling.
- [ ] Include SDK/API version pinning and compatibility declarations.
- [ ] Include unit, contract, integration and package tests.
- [ ] Include build/package validation scripts and reproducible instructions.
- [ ] Include sample privacy-safe logging and diagnostics integration.
- [ ] Include documentation for install, update, permission changes and migration.
- [ ] Include a template version and migration/changelog policy.
- [ ] Prevent generated plugins from inheriting the example plugin's identity, publisher, data or secrets.
- [ ] Keep optional modules out of the minimal template unless required by a real use case.

### J2. Generator/scaffold

- [ ] Validate plugin name, package ID, publisher identity and version inputs.
- [ ] Generate collision-free IDs and namespaced storage.
- [ ] Generate a least-privilege manifest with no unnecessary capabilities.
- [ ] Generate a valid lifecycle implementation and example API calls.
- [ ] Generate tests, docs and package metadata.
- [ ] Generate a build that is reproducible from a clean checkout.
- [ ] Fail clearly on invalid or incomplete configuration.
- [ ] Never copy private keys, tokens or credentials into generated projects.

### J3. Independent second-plugin proof

- [ ] Generate a second plugin with a different ID and feature.
- [ ] Build it in a separate repository or clean independent project.
- [ ] Install it with Diagnostics absent.
- [ ] Verify it communicates through the same host API.
- [ ] Verify storage, permissions and lifecycle are independent.
- [ ] Verify both plugins coexist without namespace collisions.
- [ ] Verify one plugin's failure does not break the other.
- [ ] Verify updates independently.
- [ ] Run the same contract and package test suite.
- [ ] Record both repository commits and exact host/plugin version pair.

### Gate J — template proven

The master template is not complete until a second independent plugin generated from it passes real host installation, communication, permission, lifecycle, update and recovery tests.

---

## 14. Phase K — Browser and plugin integration test programme

### Test layers

1. Static analysis, formatting, lint and dependency checks.
2. Unit tests for pure logic and data handling.
3. API schema and plugin contract tests.
4. Package/manifest/security validation tests.
5. Host integration tests using a deterministic test runtime.
6. UI and navigation tests.
7. Clean build and reproducibility checks.
8. Emulator/device installation and runtime tests.
9. Physical-device acceptance tests.
10. Upgrade, migration, rollback and recovery tests.
11. Security negative tests and abuse-case tests.
12. Full regression suite on the exact candidate commit.

### Browser regression matrix

- Fresh install and first launch.
- Normal browsing, redirects and TLS errors.
- Tabs, navigation, process death and restoration.
- Bookmarks/history/settings persistence.
- Download start, cancel, retry, completion and failure.
- File chooser and external intent handling.
- Permission allow/deny/revoke.
- Low memory, low storage and offline operation.
- Clear data and app restart.
- Browser update and post-update launch.

### Plugin regression matrix

- Valid/invalid manifest and package.
- GitHub acquisition and interrupted download.
- Publisher trusted/unknown/revoked states.
- Compatible/incompatible host API.
- Required/optional capabilities.
- Permission grant/deny/revoke.
- Install, start, stop, disable, enable, update and uninstall.
- Plugin storage isolation and migration.
- Invalid API payloads and host bridge abuse.
- Runtime timeout, crash and resource exhaustion.
- Rollback and recovery.
- Multiple plugins and namespace collisions.
- Diagnostics absent while independent plugin runs.

### Release evidence rules

For every test run record:
- Exact repository, branch and commit SHA.
- Exact build variant and dependency/toolchain versions.
- Test command/workflow and timestamp.
- Passed/failed/skipped counts and failure details.
- Artifact filename, size and SHA-256 where applicable.
- APK package ID, versionCode/versionName and certificate fingerprint where applicable.
- Plugin ID/version/publisher and declared host API range.
- Device model, Android version/API level and observed steps for device tests.
- What was not tested and known limitations.

Never conflate:
- Source inspection with execution.
- Unit tests with integration tests.
- Simulated host with actual browser.
- Successful build with installable package.
- Package validation with device installation.
- Device installation with successful update.
- Unsigned APK with a signed personal-use release.
- A passing Diagnostics screen with proof of all browser subsystems.

### Exact-commit rule

Any source change after a successful test invalidates the claim that the changed commit passed that test until the relevant checks are rerun. Test the exact commit being reported.

---

## 15. Phase L — CI, build reproducibility and release controls

- [ ] Define pinned and supported JDK, Kotlin, Gradle, Android Gradle Plugin and SDK versions after baseline audit.
- [ ] Use dependency locking/version constraints where practical.
- [ ] Avoid dynamic dependency versions in release builds.
- [ ] Add clean-checkout build verification.
- [ ] Add static checks, unit tests, API schema validation and package tests to CI.
- [ ] Use least-privilege workflow permissions.
- [ ] Do not expose signing secrets to pull-request or untrusted workflows.
- [ ] Do not sign or publish automatically.
- [ ] CI must not upload personal signing keys or unsigned/private artifacts to public locations.
- [ ] Keep build outputs and release assets distinguishable by commit and variant.
- [ ] Generate checksums and provenance metadata for artifacts.
- [ ] Verify workflow files and Actions status from GitHub; never assume CI is enabled.
- [ ] Add branch protection/required status checks where supported and verify the final settings.
- [ ] Keep a known-good release artifact and source commit.
- [ ] Reproduce the release build from a clean checkout before calling it release-ready.

---

## 16. Phase M — Final acceptance of the first two goals

### Goal 1: Native browser acceptance

- [ ] Native Android app architecture is implemented as approved.
- [ ] Rendering engine choice is documented.
- [ ] Browser launches and core navigation works on physical Android device.
- [ ] Tabs and lifecycle behave as specified.
- [ ] Bookmarks/history/settings/downloads work at the agreed minimum.
- [ ] Data handling and privacy controls work.
- [ ] Browser update is discovered from GitHub.
- [ ] Download is validated by metadata, checksum, package identity and signing continuity.
- [ ] Android installer handoff is completed with required user confirmation.
- [ ] Installed version is verified after update.
- [ ] App data and installed compatible plugins are preserved.
- [ ] Cancellation, failure and recovery paths pass.
- [ ] Exact APK and source evidence are recorded.

### Goal 2: Plugin system and template acceptance

- [ ] Plugin API and manifest are versioned.
- [ ] Package validation and publisher trust checks work.
- [ ] Permissions are least privilege and user-controlled.
- [ ] Runtime isolation claims match enforced implementation.
- [ ] Plugin lifecycle, storage and UI contracts work.
- [ ] Plugin can be installed from a supported GitHub source.
- [ ] Diagnostics installs and communicates with the browser.
- [ ] Diagnostics performs real checks and gives accurate results.
- [ ] Plugin update works independently when API-compatible.
- [ ] Disable, uninstall, data handling and rollback work.
- [ ] Second independent plugin generated from template installs and works without Diagnostics.
- [ ] Both plugins coexist and remain isolated.
- [ ] Both repositories agree on exact contract version.
- [ ] Cross-repository test evidence records exact commits and versions.

### Overall first-two-goals release gate

- [ ] All critical and high-severity security issues are resolved or explicitly blocked with a documented risk decision.
- [ ] No known data-loss or signing-continuity defect remains.
- [ ] No unresolved compatibility mismatch remains between browser and plugin.
- [ ] Required tests pass on the exact candidate commits.
- [ ] Physical-device acceptance is recorded.
- [ ] Installation/update/recovery evidence exists.
- [ ] Known limitations are explicit.
- [ ] The user receives the exact verified deliverables and clear installation instructions.
- [ ] No public production publication or signing action occurs without the required approval.

---

## 17. Approval boundaries and autonomous work

The assistant should autonomously make routine technical, architectural, sequencing, implementation, testing and documentation decisions within this approved scope.

Interrupt only for:
- Creation or change of signing-key arrangement.
- Each signing operation.
- Credentials, sensitive account access or security-sensitive permission changes.
- Irreversible/destructive data or repository actions.
- Spending or paid commitments.
- Public production publication or deployment.
- Material scope expansion or a security/privacy trade-off that changes the agreed product.
- A genuine blocker that cannot be resolved safely within the approved scope.

A design plan does not itself authorise signing, key generation, publication, spending or destructive changes.

---

## 18. Work sequence and checkpoints

1. Audit both repositories and record baselines.
2. Reconcile all existing specifications and lessons.
3. Complete native browser architecture and engine evaluation.
4. Complete data/storage/migration design.
5. Complete browser update and signing/release design.
6. Complete plugin threat model and runtime decision.
7. Complete versioned Plugin API, manifest and package contracts.
8. Cross-review the contracts in both repositories.
9. Build the smallest native browser foundation.
10. Build the smallest plugin host and minimal test plugin.
11. Prove the full plugin lifecycle.
12. Build Universal Diagnostics against the proven API.
13. Prove Diagnostics on the actual browser.
14. Extract the master template.
15. Generate and prove a second independent plugin.
16. Complete browser and plugin GitHub update flows.
17. Complete regression, security, physical-device and recovery tests.
18. Record final evidence and deliver the first two goals only.

At every checkpoint, record: current phase, completed acceptance items, exact commit(s), test evidence, blockers, approval needed (if any), known risks and the single next action.

---

## 19. Current status and immediate next action

This plan is an expanded planning baseline, not evidence that the browser or plugin runtime is implemented.

**Next action:** complete the Phase A audit and reconcile the existing SYNTAX architecture, signing and update documents with the expanded first-two-goals plan. Then write the detailed browser architecture, security/threat model, Plugin API and test strategy specifications, cross-review the SYNTAX-specific plugin plan, and obtain a consistent documented contract before implementation.

**No app implementation, key generation, signing or public release is authorised by this plan.**

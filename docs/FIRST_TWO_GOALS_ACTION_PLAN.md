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


---

## 20. Phase A audit results and integrated architecture readiness review — 24 December 2026

**Review status:** GitHub-visible baseline audit completed. Architecture reviewed and recommended, but implementation readiness is **not yet granted**. This section records observed evidence and the recommended design direction; it does not claim any source implementation, device test, key creation, signing or release approval.

### 20.1 Exact repository baseline

**Browser repository — `PeareMichael/Syntax`**
- Default branch: `main`.
- Audited HEAD after the rulebook/roadmap documentation commits: `3cab1013f2bf5c4ee7c6b0c5ef4137fdd436a4ab`.
- Tracked tree contains only `docs/` and five Markdown files: `DEVELOPMENT_RULES.md`, `FIRST_TWO_GOALS_ACTION_PLAN.md`, `MASTER_ROADMAP.md`, `SIGNING_AND_KEY_CUSTODY.md`, and `UPDATE_SYSTEM.md`.
- No Android source, Gradle wrapper/build files, application modules, tests, README, CI workflow or release artifact was present in the audited tree.
- Branch protection is disabled on `main`; no required status checks are configured.
- Therefore SYNTAX remains a documentation foundation. No browser APK, runtime, updater, plugin manager or host implementation is present or verified.

**Diagnostics repository — `PeareMichael/-Adim-diagnostics-plugin`**
- `main` HEAD: `912cae4bca2606c4cecb1f22cd50479dbed61658`.
- `work/v0.1-diagnostics-starter` HEAD: `a9da4d9f6be6606c5fe82a4195b60702e340f579`.
- GitHub comparison reports the starter branch as 31 commits ahead and one behind `main`, with merge base `656d36cbb29460c15a8d19273ce935760df66e58`. The branches have diverged; neither is a safe drop-in replacement for the other.
- Branch protection is disabled on both inspected branches.
- `main` contains the EXTENZA source/docs but no `package.json`, test suite, validator or Actions workflows.
- The starter branch adds `package.json`, 15 automated tests, strict source-manifest validation, `docs/PROGRESS.md`, a test report and two GitHub Actions workflows. It also changes the manifest, plugin entry point and README. These changes are EXTENZA-specific and remain on the starter branch.
- Do not merge, reset, force-push or replace either branch as part of SYNTAX migration. Preserve both histories and the existing EXTENZA project.

### 20.2 Starter tests, workflows and release provenance

Observed GitHub Actions evidence:
- Validation run [51480341164](https://github.com/PeareMichael/-Adim-diagnostics-plugin/actions/runs/51480341164), on source commit `b2dcf456322842831b166b6901171f2bfcd3ca3e`, completed successfully. Its test and package-validation steps both succeeded. The checked-in report records 15 tests passed, zero failed, and `npm run validate` passed.
- Package/release run [51502255745](https://github.com/PeareMichael/-Adim-diagnostics-plugin/actions/runs/51502255745), on starter HEAD `a9da4d9f6be6606c5fe82a4195b60702e340f579`, completed successfully. Its source validation, ZIP creation and release-publication steps succeeded.
- GitHub lists release `v0.1.0` with asset `Admin-Diagnostics-plugin.zip`, size 3,394 bytes and SHA-256 `b6710c1937bc6c6623c68ad445aad07081811a1bbeadc166a4ed3a51c3443f9c`.
- **Release provenance discrepancy:** the `v0.1.0` Git tag resolves to merge-base commit `656d36cbb29460c15a8d19273ce935760df66e58`, not the starter source commit used by the successful package workflow. The workflow's release command does not specify `--target "$GITHUB_SHA"`; the release tag therefore does not identify the source commit from which the ZIP was built. Do not treat the tag as reproducible provenance for the asset until this is corrected in a separately approved EXTENZA release operation.
- The release description identifies the package as an EXTENZA Admin Diagnostics plugin. The starter manifest uses ID `com.extenza.admin-diagnostics`, publisher claim `com.extenza.samples`, runtime `extenza-js` API 1 and only the `ui.panel.show` capability. It is not a SYNTAX plugin.
- The package is a ZIP asset, not evidence of a cryptographically publisher-signed package. The report explicitly says no signed package or device installation had been completed. No physical-device installation/runtime evidence was found.
- The starter README and progress report still contain statements that no public release ZIP exists. Those statements are now stale because the release asset exists. This addendum supersedes those statements for the current audit date; it does not imply the asset is signed, device-tested or SYNTAX-compatible.
- The source validator tests source-tree file inventory, hashes, manifest fields and unsafe filesystem paths. The packaging workflow runs `unzip -t`, but this is not a complete hostile-archive security test. SYNTAX must independently validate archive entry paths, duplicate normalized paths, symlinks, compression/size limits, file inventory and extraction boundaries before activation.
- The successful EXTENZA tests are useful evidence of test discipline and reusable validation ideas only. They do not test the SYNTAX host contract, runtime, Android integration or security boundary.

### 20.3 Requirements and document reconciliation

The existing SYNTAX roadmap, action plan, update specification, signing/custody specification and development rulebook are mutually consistent on the two-goal scope, Android installer handoff, separation of browser/plugin trust, data preservation, least privilege, explicit approvals and evidence-based acceptance.

Clarifications now binding for execution:
1. The detailed action-plan Phase D is the **browser update/release design specification** stage. Implementation of browser and plugin update flows remains in the Master Roadmap's later update phase, after the plugin foundation and Diagnostics/template proof. This reconciles apparent ordering differences.
2. A GitHub URL or checksum alone is not publisher authentication. Browser APK trust must include Android package/signer continuity; plugin trust needs an independently authenticated publisher/signature model plus compatibility and user permission review.
3. A successful source validator, ZIP integrity check or CI run is not proof of package authenticity, device installation or runtime behaviour.
4. The existing EXTENZA diagnostics and template documents remain EXTENZA-owned source material. SYNTAX may reuse general patterns only after reimplementation against the SYNTAX host contract.
5. The action plan is the execution sequence; this review is an evidence/decision addendum, not a competing roadmap.

### 20.4 Integrated architecture recommendation

The following is the recommended baseline for the first two goals. It is suitable for detailed specification and small proof-of-concept work, not yet permission to begin substantial application implementation.

**Native application and browser engine**
- Use a native Kotlin Android application with Android-owned browser chrome and management UI.
- Preferred first engine: Android System WebView behind a small internal rendering-engine adapter, using AndroidX WebKit for supported modern controls. Keep GeckoView as the evaluated fallback only if a documented must-have cannot be met by WebView.
- Rationale: SYNTAX's plugins are a separate host-controlled plugin platform, not Firefox/Chromium browser extensions. The first two goals do not require Gecko extension compatibility. System WebView reduces embedded engine packaging and update burden while remaining an Android-native rendering component.
- Security constraints: never expose a broad `addJavascriptInterface` bridge to arbitrary websites or frames; keep browser chrome and plugin UI native and separate; use origin-restricted messaging only for explicitly trusted app-owned content; keep TLS errors, mixed content, file/content URLs, external intents, downloads and site permissions under explicit host policy.
- Retain an engine adapter so a future evidence-based engine change does not require rewriting browser features.
- This recommendation still requires a target-device proof covering WebView version/support, tabs, downloads, file chooser, media, permissions, process death, memory and accessibility before Gate B is accepted.

**Plugin execution and isolation**
- Preferred proof-of-concept: AndroidX `JavaScriptSandbox` / `JavaScriptIsolate` for non-native JavaScript plugins, with all privileged operations mediated by a native capability broker.
- The official AndroidX contract says the sandbox is an isolated process and code has no access to app data unless the host explicitly passes it. It also permits only one sandbox process per app; isolates within that process have only a moderate boundary from each other. Therefore do not run mutually untrusted plugins concurrently in separate isolates and claim strong plugin-to-plugin isolation.
- Recommended v1 safety constraint: multiple plugins may be installed and independently managed, but execute one plugin runtime session at a time. Close/terminate the sandbox process before starting another plugin so plugin sessions do not share a live runtime process. Persist only explicitly granted, namespaced data through the host broker. If concurrent plugin execution becomes a must-have, reopen the runtime architecture and prove a separate per-plugin process boundary before implementation.
- Check `JavaScriptSandbox.isSupported()` and every required feature at runtime. Android documentation describes support on API 26+ when the installed WebView implementation supports it; unsupported devices must fail closed for plugin execution. Do not silently fall back to in-process JavaScript or website WebView execution.
- No plugin receives direct Android APIs, filesystem, arbitrary network, browser internals, cookies, credentials, full history or page DOM. Use narrow, typed, size-bounded, timeout-bounded request/response messages. Permission revocation must be enforced by the native broker.
- This is a recommended architecture direction, not a completed sandbox implementation. Prove termination, timeouts, memory/resource limits, host-process separation, message validation, permission revocation and crash recovery on the target device before calling it a sandbox or accepting Gate E.

**Plugin API, package and UI**
- Browser repository owns the versioned host API, manifest schema, capability catalogue, package validator and compatibility policy.
- Use a non-native plugin package with immutable plugin ID, publisher identity, explicit API compatibility range, entry point, data schema version, canonical file inventory and per-file hashes.
- Keep plugin UI declarative and host-rendered through documented UI contribution types. Browser-owned trust warnings, permission prompts, address/navigation chrome and update/install surfaces must never be plugin-controlled.
- Reject unknown mandatory schema fields, unsupported API ranges, path traversal, duplicate normalized paths, symlinks, archive bombs, undeclared files, malformed metadata and unsupported executable content.
- Require explicit user approval for first install, permission expansion and publisher identity changes. Updates must stage separately, validate completely, migrate data recoverably and activate atomically where supported.

**Data and storage**
- Keep browser data and plugin data separate. Use transactional structured storage for browser records; namespace plugin storage by immutable plugin ID and schema version. Define quotas, retention, clear-data and uninstall behaviour before coding.
- Treat migrations as recoverable transactions; preserve the previous known-good data/package until the candidate passes activation and health checks.
- Do not expose browsing data to diagnostics or plugins by default.

**Updates and trust**
- Browser APK updates: public GitHub release metadata, strict schema/source validation, controlled staging, SHA-256, package/application ID validation, signer continuity, then Android installer handoff and post-install verification.
- Plugin updates: package integrity plus authenticated publisher provenance/signature, host API compatibility, capability-diff review, explicit approval, staged activation and rollback.
- Never treat a checksum published beside an asset on the same mutable GitHub release as sufficient publisher authentication.
- Keep browser APK signing identity and plugin publisher identity separate. Existing signing document remains design-only; no key is created or used by this review.

### 20.5 Open architecture gates and dependencies

The architecture review identifies these items as gates before substantial implementation:
- **A1 — target Android policy:** choose minimum supported Android version, target SDK policy and physical test-device matrix. API 26 is the provisional lower bound if the selected JavaScriptSandbox runtime is required; verify actual WebView support on the target device before freezing.
- **A2 — engine proof:** verify the WebView recommendation on the actual target device and document any feature gap that would justify GeckoView.
- **A3 — plugin runtime proof:** demonstrate JavaScriptSandbox support, process termination, one-plugin-at-a-time lifecycle, message boundary, resource limits and failure recovery. Confirm that serial runtime execution meets the first-release product requirement.
- **A4 — publisher trust:** specify the plugin publisher signature format, trust-anchor/enrolment and revocation/recovery model. Do not create keys as part of this design task.
- **A5 — data contract:** settle browser database schema/ownership, plugin namespaced storage, migration, quota and uninstall semantics.
- **A6 — package parser:** specify hostile ZIP validation and test fixtures independently of source-tree validation.
- **A7 — release provenance:** define authenticated release metadata/provenance and make release tags identify the exact source commit that produced each asset.
- **A8 — repository controls:** decide branch protection/required checks and safe CI permissions. Both repositories currently have branch protection disabled; no repository settings were changed during this audit.
- **A9 — cross-repository API:** publish one browser-owned machine-readable host API/manifest schema and shared contract fixtures before the plugin repository begins SYNTAX implementation.

### 20.6 Phase A status and implementation readiness

**Completed in this audit:** GitHub-visible trees, branch heads, branch divergence, branch protection state, starter workflows/tests, reported CI run evidence, release asset metadata, release tag/source mismatch, key documentation and cross-document sequence reconciliation were inspected.

**Not completed / not evidenced:** a local Android build environment inventory, physical target-device test, Android engine proof, plugin runtime proof, minimum/target SDK decision, final publisher trust model, final data schemas, archive-parser implementation, branch protection configuration or SYNTAX source/test/CI implementation.

**Gate status:** Phase A repository inventory is complete for the available GitHub state, but the requirements freeze is still open on A1/A8 and the architecture dependencies above. Gates B, C, E and F are not accepted. No substantial app or plugin implementation should begin until the target-device/runtime proofs and versioned cross-repository contracts are reviewed.

**Next action:** produce the browser-owned architecture, threat-model, data, package/manifest, host API and test-contract specifications using the recommendations above; resolve A1–A9 with evidence; cross-review the contract in both repositories; then conduct a final architecture readiness review before implementation.


---

## 21. Final resilience, privacy, compatibility and usability requirements — 24 December 2026

**Status:** Approved planning requirements within Goals 1 and 2; documentation only. These strengthen the existing browser and plugin goals and do not add a third product goal. They are requirements, not claims of implementation or device verification.

### 21.1 Browser resilience and everyday usability

The browser acceptance baseline must include:

- **Session recovery:** persist a bounded, privacy-aware tab/session snapshot; restore after ordinary restart and process death; handle corrupted or stale snapshots without blocking startup. Private/incognito sessions must not be restored into ordinary history or persisted beyond their explicitly defined private-session lifetime.
- **Download lifecycle:** show progress and destination; support cancellation; handle interrupted/resumed transfers only where the source and HTTP semantics permit; validate destination and file type; prevent path traversal and unsafe overwrite; clean abandoned temporary files safely. Do not auto-open downloaded files.
- **Site permission controls:** maintain per-origin grants/denials for supported permissions, honour Android runtime permission state, provide revocation and clear-data controls, and never turn a website permission into a plugin capability.
- **Safe navigation:** handle TLS errors without bypass, mixed content, redirects, external intents, custom schemes, file/content URLs, pop-ups and downloads through explicit host policy. Treat website content and URLs as untrusted; do not expose privileged browser or plugin APIs to page scripts.
- **Update continuity:** preserve compatible user data and installed plugin records across browser upgrades; validate migrations before activation; retain a recoverable prior state where technically possible. Explain that Android controls package installation and may require user confirmation.
- **Offline and degraded network:** browser shell, settings and installed plugin manager remain usable offline; browsing reports understandable network failures; update discovery/download clearly reports offline, rate-limit and server errors. Do not claim online functions work offline.
- **Accessibility:** define testable requirements for screen readers, touch target sizes, focus order, contrast, text scaling, keyboard/switch navigation where supported, and clear error/recovery wording.
- **Resource discipline:** bound tabs, renderer/process pressure, caches, download concurrency, retries, background work and log volume. Define behaviour under low memory, low storage, battery restrictions and process recreation.

### 21.2 Plugin management and failure containment

The host-owned plugin control centre must expose, per installed plugin:

- Stable identity, publisher, version, declared host API range and compatibility state.
- Enable/disable, uninstall and update controls.
- Requested versus granted capabilities, purpose text and revocation.
- Namespaced storage usage, quota status and explicit clear-data action.
- Last activation/health state and actionable failure explanation without exposing sensitive data.

Runtime and lifecycle requirements:

- A plugin crash, timeout, malformed message or resource-limit breach must not crash the browser process or corrupt another plugin's state.
- Enforce bounded execution time, message size, output size, memory/resource policy and cancellation/termination.
- Treat every plugin message, return value, diagnostic result and persisted value as untrusted; validate schema, type, size and state transition at the host boundary.
- Permission revocation must take effect for subsequent operations and terminate or constrain active work as necessary; an update cannot silently add capabilities.
- Stage updates separately, validate them before activation, preserve the last known-good installed version until activation succeeds where feasible, and define rollback/recovery behaviour.
- Uninstall must remove executable package and registration while applying the explicitly documented data-retention choice; never delete another plugin's namespace.
- Universal Diagnostics may report host/plugin health only through documented, least-privilege APIs. It must not read page DOM, passwords, cookies, full browsing history or arbitrary private browser data. No telemetry or automatic repair by default.

### 21.3 Shared Health and Recovery boundary

Add a browser-owned Health and Recovery service boundary, not a new product or a privileged plugin.

It may expose a narrow, versioned, privacy-filtered set of health events and status codes for startup, renderer, runtime, plugin lifecycle, storage/migration, downloads and update failures. The host retains control of sensitive logs and remediation.

- Plugins receive only explicitly documented, redacted health summaries needed for their function.
- No raw browsing history, credentials, cookies, page contents, full URLs or private-session data are exposed.
- Diagnostics must distinguish pass, fail, warning, skipped, unavailable and permission-denied; unsupported checks must never be reported as passing.
- Recovery actions that change data, permissions, packages or settings require host-owned confirmation and must be separately specified. No autonomous destructive repair.

### 21.4 Backup, restore and data lifecycle

Define before implementation:

- Which browser settings, bookmarks and other user-selected data can be exported/imported; whether history and open tabs are excluded by default; and how users preview the contents.
- Plugin package backup versus plugin data backup as separate choices. Reinstallation must revalidate package provenance, integrity, API compatibility and permissions; a backup must not confer trust.
- Integrity checks, schema versions, atomic restore/staging, conflict handling, insufficient-storage handling and rollback on failure.
- Never include APK signing keys, plugin publisher private keys, access tokens, passwords, cookies or other credentials in ordinary backups.
- Provide clear-data and deletion controls with precise scope; document what remains after disable, uninstall, browser reset and backup restore.
- Encrypt sensitive exported data where appropriate and warn users before creating or sharing an unencrypted archive.

### 21.5 Supply-chain and build integrity

- Pin direct and transitive dependencies where practical; record dependency versions and sources; review licenses, maintenance status and known vulnerabilities before adoption.
- Establish reproducible or at least traceable builds, dependency verification, source-commit-to-artifact provenance and artifact checksums.
- CI validation permissions must be least-privilege. Pull-request workflows must not receive release credentials or signing secrets.
- Separate validation, packaging, signing and publication jobs and identities. Signing and public release remain subject to the existing explicit approval rules.
- Protect default-branch changes with reviewed pull requests and required checks when repository settings are deliberately configured and verified; do not claim protection until GitHub read-back proves it.
- Never treat a checksum hosted beside a mutable artifact as publisher authentication. Verify trusted provenance/signatures and exact source commit/tag alignment.

### 21.6 Compatibility, migration and future-proofing

- The host API, manifest schema, package format, capability catalogue, diagnostic result schema and plugin data schema have separate explicit versioning rules.
- Publish supported and deprecated API ranges; define minimum host version, maximum tested version, forward-compatibility policy and end-of-support behaviour.
- Unknown mandatory manifest fields, capabilities or protocol messages must fail closed; unknown optional fields may be ignored only where the schema explicitly permits it.
- Do not expose undocumented browser internals or make plugins depend on private implementation details.
- Shared contract fixtures must be consumed by host and plugin CI. Compatibility requires exact version and integration evidence, not matching labels alone.
- Define migration ordering, backup/rollback, idempotence and interrupted-migration recovery for browser, plugin package and plugin data upgrades.

### 21.7 Android device and performance matrix

Before freezing minSdk/targetSdk or claiming support, define representative physical-device coverage including the declared minimum supported Android/API level, a current Android version, low-memory hardware, constrained storage and relevant WebView provider versions. Record device model, Android build/API, WebView package/version, available memory/storage and test commit.

Required proof includes:
- WebView engine support, navigation/security policy, renderer crash recovery, downloads, file chooser and site permissions.
- JavaScriptSandbox support detection, process/isolate lifecycle, termination, serial plugin activation, timeout/resource limits, crash recovery and unsupported-device fail-closed behaviour.
- Startup, memory, battery and tab-load performance under realistic low-resource conditions.
- Offline, network interruption, process death, low-storage and Android background restrictions.
- Accessibility checks and screen-reader/manual interaction on a real device.

The proposed API 26 lower bound remains provisional, not a frozen support promise. JavaScriptSandbox availability depends on the installed WebView implementation and must be detected at runtime. No in-process JavaScript or website-WebView fallback is allowed if the required isolation is unavailable.

### 21.8 Acceptance evidence and defect policy

For every requirement, maintain a trace from requirement ID to design decision, implementation, automated test, manual/device test and evidence artifact. Tests must cover positive, negative, boundary, malformed-input, interruption, recovery and regression cases.

A gate cannot pass on documentation alone. Distinguish static review, unit test, host integration, package validation, clean build, emulator test, physical-device test, install test and real update/rollback evidence. Record failures honestly and retest the exact final commit.

### 21.9 Final architecture freeze checklist

- [ ] Browser session, download, permission, navigation and update-recovery behaviours specified.
- [ ] Plugin control centre, capability revocation, crash containment and staged update behaviour specified.
- [ ] Health and Recovery host boundary and privacy filtering specified.
- [ ] Backup, restore, deletion and data-retention semantics specified.
- [ ] Dependency, CI, provenance and repository-protection policy reviewed.
- [ ] API/schema versioning, compatibility and migration policy specified.
- [ ] Minimum/current/low-resource physical-device matrix selected and recorded.
- [ ] WebView and JavaScriptSandbox target-device proofs completed.
- [ ] Requirement-to-test-to-evidence traceability established.
- [ ] Cross-repository contract and fixtures reviewed against the same version.

**Gate status:** These requirements are now part of the planning baseline. They do not close the open device/runtime, publisher trust, data-schema, hostile-archive, provenance or repository-governance gates. No substantial browser or plugin implementation is authorised by this documentation update alone.


---

## 22. Integrated architecture review outcome — 24 December 2026

**Review outcome: architecture direction is coherent enough to carry into proof and contract-definition work, but the architecture is NOT signed off for substantial implementation.** This is a conditional readiness review, not a release, security certification or device-compatibility claim.

### Coherent baseline decisions

1. Native Kotlin Android application with Android-owned browser chrome; Android System WebView through an internal engine adapter is the preferred first proof. GeckoView remains an alternative only if a documented requirement cannot be met safely by WebView.
2. Website content is untrusted and isolated from browser chrome and plugin privileges. No broad JavaScript bridge is exposed to arbitrary websites or frames.
3. Plugins are separately packaged, declarative-UI contributors running through a host-controlled JavaScript runtime and native capability broker. No arbitrary plugin native code.
4. JavaScriptSandbox/JavaScriptIsolate is the preferred runtime proof, with one active plugin runtime session at a time for v1. Runtime support is detected on-device; unsupported devices fail closed. No in-process JavaScript or website-WebView fallback.
5. The browser owns API, manifest/package, capability, permission, storage, lifecycle, UI, error and health contracts. Plugin repository mirrors exact versions and consumes shared fixtures.
6. Browser-private data and plugin namespaces are separated. Plugin storage is explicitly granted, namespaced, quota-bound and migrated under host control.
7. Browser APK trust/signing and plugin publisher trust are separate systems. Hashes provide integrity only when expected metadata is trusted; publisher authentication and source/artifact provenance are separately required.
8. Host-owned Health and Recovery is narrow, privacy-filtered and non-destructive. Diagnostics is an ordinary least-privilege consumer, not a privileged browser administrator.
9. GitHub validation, packaging, signing and publication are separate trust boundaries. CI is least-privilege and does not receive signing secrets for ordinary validation.

### Open gates and required evidence

| Gate | Still unresolved | Evidence required to close |
|---|---|---|
| A1 — Android support policy | Minimum/target SDK and supported device matrix | Decide after WebView/runtime checks; record actual physical devices, API levels and provider versions |
| A2 — WebView proof | Provider variation, security settings, renderer lifecycle and performance | Device tests for navigation, TLS/mixed content, downloads, permissions, crashes, memory and accessibility |
| A3 — plugin runtime proof | JavaScriptSandbox support and effective isolation/resource controls | Physical-device support check, termination, serial lifecycle, timeouts, resource exhaustion, crash recovery and fail-closed tests |
| A4 — publisher trust | Signature format, trust-anchor enrolment, rotation, revocation and recovery | Threat model and protocol decision; test vectors and verification tests; no key creation or signing without separate approval |
| A5 — data semantics | Complete schemas, quotas, retention, backup/restore and migration details | Versioned schemas, ownership matrix, migration/rollback plan and corruption/interruption tests |
| A6 — hostile package validation | Exact ZIP parser limits and canonicalization rules | Written parser specification plus malicious archive fixtures and rejection tests |
| A7 — release provenance | Authenticated release metadata and tag/source/artifact alignment | Reproducible provenance model, immutable source commit binding, trusted metadata and tamper tests |
| A8 — repository governance | Branch protection and CI permission settings | Configure only after deliberate review; read back exact settings and prove required checks |
| A9 — shared host contract | Machine-readable manifest/API schemas and shared fixtures | Browser-owned versioned schemas, compatibility policy, fixture set and cross-repository review against pinned commits |

### Dependency order before substantial implementation

1. Close A1 policy decisions using A2/A3 target-device evidence; do not freeze API support based on assumptions.
2. Complete threat model and decide publisher trust/provenance (A4/A7) without generating or using keys.
3. Complete data and archive specifications (A5/A6).
4. Publish browser-owned versioned machine-readable host contract and fixtures (A9), then cross-review the plugin plan.
5. Review CI permissions and branch protection (A8) before code integration.
6. Hold a final architecture sign-off against all evidence, then begin the smallest vertical implementation slice.

### Explicit non-acceptance

- No minSdk/targetSdk promise is frozen.
- No physical device compatibility or sandbox isolation is claimed.
- No publisher key, trust anchor, APK signing key or plugin signing key has been created, changed or used.
- No API schema is yet implementation-ready merely because its requirements are documented.
- No existing EXTENZA package, branch or release is accepted as a SYNTAX artifact.
- No browser or plugin application implementation, release publication, merge or destructive repository operation is authorised by this review.

**Next work item:** define the browser-owned machine-readable contract and detailed testable specifications while preserving the A1–A8 evidence gates; then cross-review those contracts in the plugin repository. Substantial implementation remains gated until the target-device/runtime and trust foundations are evidenced and the architecture is explicitly accepted.


---

## 23. Browser-owned plugin contract baseline — 24 December 2026

A browser-owned draft contract has now been written in `docs/contracts/` and the JSON Schema and shared fixtures have been added. This closes the documentation-definition task for the initial host contract baseline, but does **not** close architecture readiness or approve implementation.

### Authoritative contract files

- [Contract index](contracts/README.md)
- [Host contract and trust/lifecycle/storage rules](contracts/PLUGIN_HOST_CONTRACT.md)
- [Message protocol and error semantics](contracts/PLUGIN_PROTOCOL.md)
- [Capability catalogue](contracts/PLUGIN_CAPABILITY_CATALOGUE.md)
- [ZIP package, archive validation and provenance specification](contracts/PLUGIN_PACKAGE_SPECIFICATION.md)
- [Manifest JSON Schema](../schemas/plugin-manifest.schema.json)
- [Shared fixture guidance and test vectors](../contracts/fixtures/README.md)

**Draft identifier:** `syntax.plugin-host` `0.1.0-draft`; protocol `syntax.plugin/1`; package `syntax-plugin-zip/1`; manifest schema v1; capability catalogue `1.0.0-draft`.

### Contract decisions captured

- Browser repository is the sole authority for host API, manifest, package, protocol and capability semantics.
- Plugins are untrusted and use a narrow host-mediated protocol; website JavaScript receives no plugin API.
- Runtime identifier is proposed as `syntax-js-sandbox`; AndroidX JavaScriptSandbox remains an unproven implementation candidate, not a device-support claim.
- v1 capabilities are restricted to host-rendered panel presentation, own namespaced storage and privacy-filtered health summary. No general network, filesystem, page DOM, history, cookies, native code or arbitrary intents.
- Package admission requires exact inventory, hashes, strict archive parsing, publisher authentication, compatibility checks, explicit consent and staged activation.
- The package specification proposes Ed25519 detached publisher statements and RFC 8785 canonical JSON. This is a profile proposal only; publisher enrolment, trust anchors, rotation, revocation, compromise recovery and anti-rollback remain open.
- Initial archive/message/resource ceilings are draft values requiring adversarial and physical-device validation.
- Shared JSON fixtures include valid/invalid manifest examples, protocol examples and a hostile-package rejection case list. These are test vectors, not an implemented ZIP parser or cryptographic verifier.

### Remaining gates — do not mark complete

- [ ] Owner accepts or revises the draft contract and its versioning.
- [ ] Resolve A1–A3: Android minimum/target policy, WebView proof and JavaScriptSandbox support/isolation/termination/resource proof on target devices.
- [ ] Resolve A4/A7: publisher trust lifecycle, trust-anchor distribution, key rotation/revocation/recovery, authenticated release metadata and source-to-artifact provenance.
- [ ] Resolve A5: exact storage schemas, quotas, retention, backup/restore and migration/rollback semantics.
- [ ] Resolve A6: select/validate an archive parser, build actual hostile ZIP binary fixtures, fuzz and verify safe extraction.
- [ ] Validate JSON Schema with an independent Draft 2020-12 validator and add semantic validation tests (including duplicate JSON keys, path canonicalization and SemVer range ordering).
- [ ] Define precise panel action semantics, lifecycle payload schemas, storage record format, health-summary schema and diagnostics result schema.
- [ ] Cross-review the exact draft against the plugin compatibility plan and pin fixture version/commit for both repositories.
- [ ] Review branch protection and CI permission controls before code integration.

### Implementation boundary

No Android source, runtime, installer, cryptographic key, signature, plugin implementation, release or branch integration is created by this documentation milestone. Existing EXTENZA identities, branches, files and releases remain unchanged. No signing, publication, merge, destructive action or scope expansion is authorised.

**Next safe work:** cross-review this exact draft in the plugin compatibility plan, resolve schema/protocol ambiguities, and plan validation tooling. Physical runtime, trust and device gates remain prerequisites to substantial implementation.


### §23.1 Machine-readable registry extension

The draft now includes:
- `contracts/host-contract.json` — machine-readable descriptor linking all draft surfaces.
- `schemas/plugin-protocol.schema.json` — request, response, error and event envelopes.
- `schemas/publisher-statement.schema.json` — publisher statement structure.
- `contracts/plugin-capabilities.json` — machine-readable closed capability catalogue.

The contract index in `docs/contracts/README.md` links these files. The publisher signature encoding is clarified as a 64-byte raw Ed25519 signature. These additions make the draft easier to consume from independent implementations; they do not establish schema conformance, semantic validation, cryptographic trust or device support.

- [ ] Run independent Draft 2020-12 validation over every schema.
- [ ] Add protocol and publisher-statement positive/negative fixtures.
- [ ] Add semantic tests for duplicate JSON keys, normalized path collisions, SemVer ordering, capability/method mapping and package inventory equality.
- [ ] Cross-review the new registry files against the plugin repository plan and pin the exact descriptor/fixture commit after owner acceptance.


### §23.2 Contract validation design completed — documentation checkpoint

The draft contract has been reconciled across the manifest, protocol, capability catalogue, publisher statement, package rules and shared fixtures.

Resolved draft ambiguities:
- Corrected the protocol SemVer regular expression so it matches the same strict MAJOR.MINOR.PATCH subset as the manifest schema.
- Added method-specific successful response shapes and broker-side method/request/session correlation requirements.
- Restricted v1 panel actions to an empty array because no action callback event exists.
- Defined storage key/value shape, quotas, atomic put and deterministic missing-key responses.
- Chose the safer v1 migration boundary: dataSchemaVersion must remain unchanged on update; changed versions reject with SCHEMA_MISMATCH. No storage migration event or plugin migration callback exists in v1.
- Defined the fixed privacy-filtered health summary and UTC timestamp rules.
- Added the capability catalogue schema and a machine-readable fixture-set index.
- Expanded hostile ZIP rejection definitions from 24 to 42 named cases and specified deterministic binary-corpus generation requirements.

The validation plan is authoritative at `docs/contracts/CONTRACT_VALIDATION_PLAN.md`. The binary hostile ZIP corpus is not generated. No schema conformance run, ZIP parser test, signature verification, runtime or device test is claimed.

**Current documentation snapshot to cross-review:** `4daa91791995facc8a329270ec3be495f3f05bfe` (SYNTAX main). This is a review pin only, not owner acceptance.

Remaining acceptance gates:
- [ ] Run independent Draft 2020-12 schema/meta-schema validation with format assertion enabled.
- [ ] Run strict parser and semantic fixtures, including duplicate JSON keys, capability ID uniqueness, SemVer range ordering and inventory equality.
- [ ] Generate and test the 42 binary hostile ZIP cases when parser testing is authorised.
- [ ] Complete publisher trust lifecycle and authenticated release provenance.
- [ ] Prove runtime isolation/resource enforcement on target Android devices.
- [ ] Obtain explicit owner acceptance before treating this draft as an implementation contract.


---

## 27. Goal 2 diagnostics coverage and independent reference plugin decisions — 24 December 2026

**Design record:** `docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md`  
**Diagnostics API:** `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md`

### Gap resolved in the draft

The original `health.summary.read` method exposes only a coarse five-subsystem status. That alone cannot satisfy the accepted user decision for Universal Diagnostics to cover browser/plugin health, compatibility, permissions, update status, errors and useful reports.

Draft contract `0.2.0-draft` therefore adds the default-deny `diagnostics.report.present` capability and host method. This is intentionally a **host-generated UI request**, not a data-read API:
- The host creates the report from its own state and renders native UI.
- The plugin receives only an opaque report ID and accepted status; no diagnostic records or plugin inventory are returned to plugin code.
- Overview and detailed report modes are supported.
- The report is read-only. Copy is performed only after a user tap; export uses Android's document picker and user confirmation.
- No browsing content, credentials, cookies, private-session data, download names, filesystem paths, raw logs, stack traces or key material are included.
- Foreground/user-initiated launch, default-deny grant, one report per launch and revocation checks are mandatory.

Host API version is raised to `1.1.0`; protocol major remains `syntax.plugin/1`; capability catalogue becomes `1.1.0-draft`; contract/fixture set becomes `0.2.0-draft`. This is still a draft and not owner-accepted.

### Reference plugin decisions

1. **Universal Diagnostics** is a one-purpose plugin with only `diagnostics.report.present`. The host, not the plugin, generates and renders the overview/detailed report.
2. **Plugin Sandbox Self-Test** is the second independent plugin. It exercises private storage put/get/delete, coarse health summary, host-rendered panel, lifecycle stop and permission revocation without introducing extra host capabilities.
3. Keep plugin sources in `plugins/<plugin-id>/` in the SYNTAX repository initially, with separate manifests, inventories, packages, tests and plugin-specific release tag streams. This proves independent installation/update without creating a new external repository or changing repository visibility.
4. Store the reusable full template under `templates/plugin-master/`; generate projects through `tools/create-plugin/`. The generator refuses overwrites and path traversal and creates no keys, signatures, releases or external repositories.

These are architecture decisions within the user's accepted first-two-goals scope. Plugin source implementation remains gated by explicit acceptance of the revised contract and runtime/device proof.

### Next steps

1. Validate the new 0.2.0 schemas, catalogue and diagnostics fixtures with the pinned independent validators.
2. Add semantic tests for the diagnostics capability, request constraints, response shape, foreground/one-per-launch broker policy and report privacy exclusions.
3. Cross-review the exact 0.2.0 contract/fixture commit against the separate EXTENZA compatibility-plan branch without modifying EXTENZA source.
4. Complete publisher trust/provenance, general RFC 8785 and hostile ZIP parser/corpus gates.
5. Complete WebView-vs-GeckoView and JavaScriptSandbox target-device proof; select the widest supported Android range from evidence.
6. Obtain explicit owner acceptance of the exact revised contract snapshot before production host/plugin implementation.


---

## 28. Draft 0.2.0 independent validation checkpoint — 24 December 2026

**Immutable draft snapshot:** `976054894a36e74fc82be4067c90dde6d38aad82`  
**Runner/workflow commit:** `0a3acfa2f4ad173e6ba701dcea7c05e483fe7613`  
**GitHub Actions:** [51655578847 — success](https://github.com/PeareMichael/Syntax/actions/runs/51655578847)

- Python `jsonschema 4.26.0`: 47 checks passed, including all four Draft 2020-12 schema meta-checks, eight positive fixtures, three negative-schema fixtures, semantic reference tests and diagnostics no-data response checks.
- Ajv `8.17.1` + `ajv-formats 3.0.1`: all four schemas, eight positive fixtures and three negative-schema fixtures passed.
- New `diagnostics.report.present` v1 method is included in the capability catalogue/protocol method parity. Its success response contains only an opaque report ID and presentation status; report data is not returned to plugin code.
- Draft contract is now `syntax.plugin-host 0.2.0-draft`, host API `1.1.0`, fixture set `0.2.0-draft`, capability catalogue `1.1.0-draft`.

Exact results: `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md`.

This closes the initial independent schema/fixture validation task for the revised draft only. It does not close publisher trust, general RFC 8785, binary ZIP corpus/parser, production broker, runtime/device, diagnostics UI/privacy implementation or owner acceptance. The branch is not merged; no signing, key creation, publication, deployment, release or destructive operation occurred.


---

## 29. RFC 8785 cross-language canonicalization checkpoint — 24 December 2026

**Immutable contract/fixture snapshot:** `106ce5d99fb353eb02d017f53f7c941576d7bca3`  
**Runner/workflow commit:** `9c63ff85cefacf7cf890ce7e7378f2b8005b387b`  
**GitHub Actions:** [51656039200 — success](https://github.com/PeareMichael/Syntax/actions/runs/51656039200)

- Primary JSON Schema validator: Python `jsonschema 4.26.0`, Draft202012Validator, FormatChecker.
- Independent schema validator: Ajv `8.17.1` + `ajv-formats 3.0.1`.
- Python JCS implementation: `rfc8785 0.1.4`.
- Node JCS implementation: `canonicalize 5.1.0`.
- Python suite passed 48 checks; Ajv passed four schemas, eight positive fixtures and three negative-schema fixtures.
- Python and Node produced byte-identical canonical UTF-8 output for the shared vector containing Unicode, control characters, nested object ordering and numeric edge values. The manifest inventory digest reference now uses the standards-based Python JCS library.

This closes selection and initial cross-check of the JCS implementation for the current vector. It does not constitute a complete run of every official RFC 8785 vector. The ZIP corpus/parser, publisher trust/signature lifecycle, production broker, runtime/device and diagnostics UI gates remain open.

Full results: `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md`.


---

## 30. Publisher trust, key lifecycle and anti-rollback design — 24 December 2026

**Security design:** `docs/contracts/PUBLISHER_TRUST_AND_UPDATE_SECURITY.md`  
**Status:** Design documented; no key, signature, trust entry or release created.

The draft establishes:
- Ed25519 signatures over RFC 8785 canonical publisher statements, binding publisher/plugin identity, exact raw manifest digest and canonical payload-inventory digest.
- Separate checks for archive safety, payload integrity, cryptographic signature validity and local publisher trust.
- Unknown publisher clearly labelled; one-time install approval is separate from persistent publisher trust.
- Local trust store scoped by publisher ID, key fingerprint, plugin IDs and channel.
- Normal key rotation requires a signed chain from a trusted key; recovery requires an offline recovery key or manual trust reset. No recovery key is created.
- Revocation blocks new installs/updates; confirmed revoked plugins are disabled by default but user data is preserved.
- Anti-rollback high-water marks per plugin/publisher/channel; lower versions and same-version/different-digest packages reject. Recovery rollback is a separate confirmed action and does not silently lower the high-water mark.
- GitHub tags/releases/assets are transport/discovery only; publisher signatures remain the trust authority.
- Browser APK update verification remains subject to Android package identity/certificate continuity and Android installer handoff.

This is a design record only. Actual publisher key creation, custody, signing, rotation, revocation and release operations remain separate explicit approval gates.


---

## 31. Deterministic hostile ZIP corpus generation checkpoint — 24 December 2026

**Generator:** `tools/generate_hostile_zip_corpus.py`  
**Immutable snapshot:** `17c250fa37a966c8877d43b498a2c2bf46481456`  
**Runner/workflow commit:** `3f284fe335ea72e68bf94c021f4a7d9cbca5c119`  
**GitHub Actions:** [51656770770 — success](https://github.com/PeareMichael/Syntax/actions/runs/51656770770)

- All 42 indexed hostile ZIP cases were generated as binary archives.
- Each case was generated twice and its SHA-256 compared to prove deterministic output.
- The positive-control ZIP passed the standard-library CRC/open check.
- The generated corpus manifest recorded case ID, expected rejection phase, mutation description, context and archive digest.
- The vectors include path traversal/normalization, duplicate entries, symlink/special files, encrypted/unsupported compression, local/central mismatch, overlapping offsets, duplicate manifest, undeclared/missing/tampered/oversized payloads, expansion ratio, publisher trust states, API/capability mismatch, ZIP64/multi-disk/truncation/out-of-bounds, CRC/UTF-8/flags/trailing data, reserved names, inventory ambiguity, data-schema change and publisher statement/signature errors.
- All ZIPs existed only in the GitHub runner's temporary directory; they were not uploaded or committed. Signature bytes are zero-filled placeholders; trust-state vectors use a test stub. No real keys or signatures were created.

This run also passed the 48-check Python schema/semantic suite, independent Ajv validation and Python/Node RFC 8785 cross-check. This closes deterministic binary vector generation only. The ZIPs were ephemeral CI files and were not uploaded or committed. No hardened ZIP parser, extractor, package admission or expected rejection diagnostic has been run against the corpus. That is the next package-security gate.


---

## 32. Browser and plugin update flow design — 24 December 2026

**Design record:** `docs/architecture/BROWSER_AND_PLUGIN_UPDATE_FLOW.md`  
**Status:** Verification and UX flow defined; no build, signing, release or installation performed.

- Browser checks GitHub stable releases on launch and at most once per 24 hours, plus a manual check. Checks are read-only and require no GitHub token or telemetry.
- Downloads start only after user action and are staged in app-private storage.
- SHA-256 from release metadata detects corruption but is not an authentication anchor. Browser APK update authenticity depends on exact application ID, monotonic versionCode and installed signing-certificate continuity, followed by Android's own installer checks.
- Android PackageInstaller/system UI must obtain user confirmation; no silent install or bypass.
- Plugin updates are per plugin ID and release stream, independently downloaded, ZIP/schema/inventory/hash/signature/trust/API/rollback verified, and require separate consent for any newly requested capability.
- Plugin updates are staged atomically; failed update/migration restores the prior known-good package state without lowering anti-rollback high-water marks.
- No automatic download/install, permission expansion, repair, telemetry or destructive cleanup.

The actual release signer, signing operation, key custody, publication and deployment remain separate explicit approval gates.


---

## 33. ZIP parser candidate and strict admission profile — 24 December 2026

**Design:** `docs/contracts/ZIP_PARSER_CANDIDATE_AND_STRICT_PROFILE.md`  
**Status:** Candidate selected for a disposable JVM proof; not a production dependency decision.

- Leading candidate: Apache Commons Compress `1.28.0`, using file-backed `ZipFile` for central-directory-first metadata.
- The candidate exposes raw names, flags, external attributes, disk numbers, local/data offsets, methods and sizes required by a strict wrapper.
- A SYNTAX-owned preflight must inspect raw EOCD/local headers, reject duplicate/overlapping ranges and compare local/central metadata. Do not use convenience extraction.
- ZIP64, multi-disk, encryption, symlinks/special files, unsupported methods/flags, ambiguous paths, comments/trailing data and malformed extras are rejected.
- Streaming is bounded by per-file, total-size and compression-ratio limits and computes SHA-256/CRC-32 before activation.
- Zip4j was not selected as first candidate because recent archive-parser/extraction issues affected versions through 2.11.6; 2.12.0 contains fixes, but Commons Compress better exposes the metadata needed for the strict profile.

Next: build a disposable JVM proof using the generated corpus, verify each expected rejection phase, inspect the dependency tree/license and measure Android compatibility/size. No production dependency or app code is added by this design.


### §33.1 Commons Compress structural probe result — 24 December 2026

**GitHub Actions:** [51657408249 — success](https://github.com/PeareMichael/Syntax/actions/runs/51657408249)  
**Probe:** `tools/zip-parser-probe/`  
**Library:** Apache Commons Compress `1.28.0`, Java 17.

- Positive control passed strict structural preflight.
- 26/26 cases expected to reject before extraction were rejected.
- 16 cases were structurally accepted and correctly deferred to the later package/streaming layer.
- No payload extraction, plugin execution, signature verification or Android runtime occurred.

This is a successful candidate probe, not production parser acceptance. The 16 deferred cases still require manifest/publisher/trust/API/data-migration/CRC/size/ratio checks. Android compatibility and performance remain open.


### §33.2 Full 42-case structural and package-stage reference checkpoint — 24 December 2026

**GitHub Actions:** [51658121764 — success](https://github.com/PeareMichael/Syntax/actions/runs/51658121764)  
**Runner/workflow commit:** `3b2baea570181d27ac6bc199f35461ec9e744ab2`  
**ZIP library candidate:** Apache Commons Compress `1.28.0`.

- Positive control passed ZIP structural and package-shape validation with a signature-verifier test stub.
- 26/26 early-rejection cases rejected by the Commons Compress structural preflight.
- 16/16 later-stage cases rejected by the package/streaming reference validator, including CRC, payload hash, missing/undeclared files, size/ratio, trust state, API/capability, inventory, data migration and publisher statement checks.
- All 42 indexed cases reached their expected rejection phase across the two test stages.
- Payloads were read in bounded memory streams; no archive-controlled path was extracted to disk.

This closes the reference corpus expectation checks, not production package admission. Signature verification remains stubbed, the binary corpus remains ephemeral, and no Android implementation/device test has occurred. The production parser, actual Ed25519 trust, filesystem staging/atomic replacement, fuzzing and Android dependency/performance acceptance remain open.


---

## 34. RFC 8785 official/reference vector expansion — 24 December 2026

The JCS test set now includes:
- Six verbatim canonicalization input/output pairs from `cyberphone/json-canonicalization` at immutable upstream commit `32a48195b9b20fe67b1795e39e4509f14d860b45`, the reference data linked by RFC 8785 Appendix I.
- All 26 RFC 8785 Appendix B number serialization samples, including minus zero, smallest subnormals, largest finite values, integer/exponent boundaries, rounding cases and NaN/Infinity rejection.
- Both Python `rfc8785 0.1.4` and Node `canonicalize 5.1.0` run against the same imported fixtures and compare exact canonical output.

The upstream 100-million-number test file exceeds 3 GB and is intentionally not downloaded or committed. The bounded Appendix B sample set is used instead. GitHub Actions run [51658834316 — success](https://github.com/PeareMichael/Syntax/actions/runs/51658834316), immutable snapshot `6748b0c9f2f159388da0913f5f19c0be0290353b`, runner/workflow commit `d2542e10716155457e422857b5708d22e3871903`: both Python `rfc8785 0.1.4` and Node `canonicalize 5.1.0` passed all six imported reference pairs and all 26 Appendix B number vectors. The same run passed the 80-check Python suite, independent Ajv schemas/fixtures and both ZIP reference stages.


---

## 35. Browser product defaults and plugin monorepo layout — 24 December 2026

**Decision record:** `docs/architecture/BROWSER_PRODUCT_DEFAULTS.md`

Routine defaults are now set without further user input:
- App name SYNTAX; application ID `com.pearemichael.syntax`; dark UI with restrained purple accents.
- Local new-tab page; DuckDuckGo default search, user-changeable; local-only browsing data and no telemetry/sync.
- Ephemeral private sessions; third-party cookies blocked by default; per-origin permission prompts; TLS errors and active mixed content fail closed.
- Full download manager; no automatic opening; 15-tab soft warning and memory-pressure unloading.
- Stable-only update channel; launch/24-hour automatic checks, but download/install remain user-initiated.
- Host, plugins and master template remain in the existing SYNTAX monorepo; separate plugin packages and release tag streams provide independent install/update.
- Plugin IDs: `com.pearemichael.syntax.plugins.universal-diagnostics` and `com.pearemichael.syntax.plugins.sandbox-self-test`.

The real publisher ID, signing key custody and recovery arrangement remain unselected and require explicit approval. No keys, packages or releases are created by these defaults.


---

## 36. Maven ZIP-probe workflow repair verified — 24 December 2026

**Workflow:** Contract validation (Draft 2020-12)  
**GitHub Actions run:** [51665029678 — success](https://github.com/PeareMichael/Syntax/actions/runs/51665029678)  
**Workflow-fix commit:** `ee9b883222d68df38ed39dedd1d263a45fd3893f`  
**Changed file:** `.github/workflows/contract-validation.yml`

The Maven exec-plugin prefix invocation was replaced with the explicit pinned goal `org.codehaus.mojo:exec-maven-plugin:3.5.1:java`. The exact fix commit completed the full workflow successfully:
- Python Draft 2020-12 and semantic validation.
- Independent Ajv schema and fixture validation.
- Deterministic hostile ZIP corpus generation.
- Commons Compress strict structural ZIP probe.
- Deferred package and streaming reference validation.

All 12 substantive workflow steps completed successfully. This closes the CI invocation blocker and verifies the reference-validation pipeline at this commit. It does **not** establish production package admission, real publisher signature verification, a production extractor, Android integration, plugin runtime isolation or device acceptance. The workflow fix remains on the isolated `contract/diagnostics-report-v1` branch; no merge, release, signing, key creation or deployment occurred.

**Next:** continue the approved browser foundation work on its isolated implementation branch, keeping the rendering-engine choice and Android support policy provisional until target-device/security/performance evidence exists. Do not merge the draft browser PR without explicit approval.

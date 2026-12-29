# SYNTAX — Master Product Roadmap

 
## Current controlling milestone sequence — owner-directed update (29 December 2026)

**Milestone 0 — Baseline and Master Standards is complete. Milestone 1 — PMS end-to-end verification and acceptance closeout is active.** This controlling sequence supersedes earlier roadmap passages and historical issue comments that used older milestone labels. Older records remain as historical decision/evidence context; they must not be used to restore a superseded order.

**Current Milestone 1 checkpoint (29 December 2026):** PR #48 head `aed803a4eb35d22cef2f60d5dbaba147e3038fb6` passed exact-head source validation and API 35 CI: 404 JVM tests and 49 Android instrumentation tests, all with zero failures/errors/skips; APK metadata and debug-signature checks passed. The composition-root test confirms fail-closed behaviour because the pinned WebView lacks `JS_FEATURE_MESSAGE_PORTS`; the successful plugin runtime/broker path remains unverified until a provider with all mandatory features is available. PR #48 remains draft/open/unmerged; owner-device acceptance and all owner-only gates remain separate.

1. **Milestone 0 — Baseline and Master Standards (complete):** evidence-backed current baseline; authoritative master engineering standards; reusable Master Update and Master Plugin templates; template validation against existing PMS/Diagnostics evidence; full remaining-work reconciliation and dependency reorder.
2. **Milestone 1 — PMS end-to-end verification and acceptance closeout (active):** verify the merged production lifecycle and all security/recovery gates; owner-device acceptance remains separately gated.
3. **Milestone 2 — Universal Diagnostics plugin completion:** reconcile PR #47, prove production admission/trust/consent/grants/one-shot Run and Android runtime, and complete real package evidence.
4. **Milestone 3 — Browser toolbar and visual baseline reconciliation:** resolve the recorded purple versus black/green design discrepancy and selectively recover still-required toolbar work.
5. **Milestone 4 — Secure Plugin Update end-to-end acceptance:** audit and close remaining gaps in the update coordinator, journal, UI, rollback and recovery already merged through PMS consolidation.
6. **Milestone 5 — Browser APK update journey acceptance:** refresh Issue #35 against v0.2.8 and prove installed-app discovery, verification, Android installer handoff and post-install checks.
7. **Milestone 6 — Master template validation and second-plugin proof:** demonstrate that the templates produce an independent plugin, then improve them from evidence.
8. **Milestone 7 — Full Universal Diagnostics reporting:** deliver the separately versioned, privacy-reviewed detailed report experience beyond the current coarse health-summary slice.
9. **Milestone 8 — First-two-goals final acceptance:** complete browser and plugin-platform acceptance and record final evidence.

**Authoritative supporting records**
- [Evidence-backed baseline](SYNTAX_BASELINE.md)
- [Master standards](MASTER_STANDARDS.md)
- [Master Update template](templates/MASTER_UPDATE_TEMPLATE.md)
- [Master Plugin template](templates/MASTER_PLUGIN_TEMPLATE.md)
- [Template validation matrix](TEMPLATE_VALIDATION_MATRIX.md)
- [Reordered remaining master plan](SYNTAX_REMAINING_ROADMAP.md)
- [PMS end-to-end acceptance record](PMS_END_TO_END_ACCEPTANCE.md)
- [PMS owner-device acceptance runbook](PMS_OWNER_DEVICE_ACCEPTANCE_RUNBOOK.md)
- [Active execution issue #37](https://github.com/PeareMichael/Syntax/issues/37)

**Status discipline:** PMS PR #45 is merged and v0.2.8 is published, but these facts do not prove full PMS owner-device acceptance. Universal Diagnostics PR #47 remains draft/unmerged; its exact-head plugin CI passed while its latest exact-head Android emulator workflow failed before test execution. Do not collapse these statuses.

**Approval boundaries:** this sequence does not grant production signing, publisher trust enrollment, merge, release, publication, deployment, installation, destructive changes or final owner acceptance. Preserve all existing separate gates. The removed Milestone 0 acceptance prerequisite for starting Universal Diagnostics remains removed.



**Status:** Active master roadmap; current sequencing is defined by the controlling milestone block above  
**Product:** SYNTAX  
**Primary repository:** https://github.com/PeareMichael/Syntax  
**Default branch:** `main`  
**Visual baseline:** Current source uses black/green; the 24 December decision record says dark/purple. Reconciliation is explicitly scheduled in the reordered roadmap  
**Platform priority:** Android first  
**Project relationship:** Independent new project. EXTENZA is a lessons-learned reference only; its implementation is not to be copied blindly.

---

## 1. Product vision

SYNTAX is an Android browser and reusable plugin platform. It will provide a reliable browser that can receive updates through GitHub and host independently developed plugins. A reusable Universal Diagnostics Plugin Template will establish the shared architecture and compatibility contract for future specialist plugins.

The project has two primary product goals:

1. **SYNTAX Browser:** a native Android application with a secure GitHub-based browser update flow and GitHub-based plugin discovery, download, installation, update and removal. The initial rendering engine will be selected through an explicit technical evaluation; the browser application itself is not a website wrapped in an APK.
2. **Universal Diagnostics Plugin and Master Template:** a complete reference plugin and cloneable foundation for future plugins, developed in a separate plugin repository against the browser's versioned host contract. The browser and plugin are co-designed and tested together, while remaining independently versioned and installable.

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

Exit criteria:- A test plugin can be acquired, validated, installed, enabled, disabled and removed.- Invalid, incompatible and untrusted packages are blocked or clearly held for review.- Permission and lifecycle behaviour is tested.- Plugin failures do not crash the browser in the tested scenarios.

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

The browser repository (`PeareMichael/Syntax`) is the source of truth for the SYNTAX host API, compatibility requirements, permission broker, runtime and browser-owned management surfaces.

The separate existing diagnostics repository is `PeareMichael/-Adim-diagnostics-plugin`. Its current README and shared diagnostics design explicitly target EXTENZA, including EXTENZA-specific runtime calls, capabilities and lifecycle behaviour. It is therefore a reference/source repository only at this checkpoint, not a verified SYNTAX plugin and not yet a SYNTAX master template. Before using it for SYNTAX, inspect its complete source and deliberately separate reusable diagnostics concepts from EXTENZA-specific code. Do not copy EXTENZA host calls, package assumptions, publisher identities, signing keys or permissions into SYNTAX. The repository's role as the SYNTAX plugin/template home must be confirmed by that compatibility review and documented in both repositories.

The two repositories must be co-designed through versioned interface specifications and cross-repository compatibility tests. The browser owns and versions the host contract; the plugin repository declares the exact supported SYNTAX API range and tests against it. Changes to either side that affect the contract must be reviewed against the other side before implementation is considered compatible. Neither repository may depend on the other's private implementation details.


## 10.1 Cross-repository co-design and compatibility governance

The browser and plugin are separate deliverables but one coordinated system:

- **Browser repository:** `PeareMichael/Syntax` — owns the native Android browser, host API, plugin manager, permission broker, runtime, package validation requirements and compatibility policy.
- **Diagnostics/plugin repository:** `PeareMichael/-Adim-diagnostics-plugin` — existing repository currently documented for EXTENZA. Its future SYNTAX role is conditional on a source audit and deliberate migration to the SYNTAX contract. Until then, it is not approved as a SYNTAX installable plugin or template.

### Shared contract process

1. Specify the SYNTAX plugin manifest, package format, API versioning, capability identifiers, permission semantics, lifecycle events, storage namespace, UI contribution model, error/result model and compatibility policy in the browser repository.
2. Review the contract against the plugin repository before either side implements dependent behaviour.
3. Record the same contract version and compatibility decisions in both repositories, with the browser specification authoritative for host behaviour.
4. Implement the smallest end-to-end SYNTAX test plugin and host-side contract tests before building the full diagnostics feature set.
5. Build Universal Diagnostics as the first complete SYNTAX reference plugin. It must communicate only through documented host APIs and must not depend on EXTENZA.
6. Verify installation, permission grant/revocation, start/stop, browser communication, storage isolation, update, disable, uninstall and failure recovery against a real SYNTAX host build.
7. Extract/freeze the reusable master template only after the diagnostics plugin passes those tests. Then create a second independent sample plugin from the template to prove it is reusable.
8. For every host API change, assess plugin compatibility; for every plugin change, run the declared host-contract and package tests. Breaking API changes require an explicit version transition and migration plan.

### Native browser and plugin execution boundary

The SYNTAX browser is a native Android application. Website rendering may use an Android-compatible embedded engine selected during architecture evaluation. The browser owns privileged native functions and trusted management UI. Plugins use a constrained, versioned API and least-privilege capabilities; they must not inject arbitrary content into privileged browser chrome or receive unrestricted access to browser data. The chosen runtime and its actual isolation guarantees must be technically enforced and tested before being described as a sandbox. Prefer independently installable plugin packages that do not require executing arbitrary downloaded native Android code; any alternative requires a separate security review and explicit architecture decision.

### Cross-repository acceptance gate

- [ ] Host API and plugin manifest/package contracts are versioned and documented.
- [ ] Both repositories agree on the same contract version and compatibility range.
- [ ] A minimal plugin installs and communicates with the matching browser build.
- [ ] Invalid packages, incompatible APIs and denied permissions are handled safely.
- [ ] Diagnostics passes its lifecycle, permissions, storage, update and recovery tests.
- [ ] A second plugin created from the master template passes the same contract tests.
- [ ] Evidence identifies both repository commits and the tested host/plugin version pair.

No cross-repository compatibility claim is complete based solely on documentation or a successful build of one repository.

## 10.2 First two goals — comprehensive execution plan

The detailed, binding action sequence for the first two product goals is maintained in [`docs/FIRST_TWO_GOALS_ACTION_PLAN.md`](FIRST_TWO_GOALS_ACTION_PLAN.md). It expands the roadmap into baseline audit, browser architecture, data/storage/migration, GitHub browser updates, signing/release integrity, plugin threat model, versioned host API, package validation, permissions, runtime/lifecycle, plugin updates, Universal Diagnostics, master-template extraction, second-plugin proof, CI, regression, device acceptance and evidence gates.

The plan is deliberately limited to:
1. A reliable native Android browser with GitHub-based browser updates.
2. An independently installable plugin platform, proven by Universal Diagnostics and a second plugin generated from the master template.

The separate plugin repository has a companion planning document at [`docs/SYNTAX_PLUGIN_COMPATIBILITY_PLAN.md`](https://github.com/PeareMichael/-Adim-diagnostics-plugin/blob/main/docs/SYNTAX_PLUGIN_COMPATIBILITY_PLAN.md). Its existing EXTENZA implementation and approved project plan remain intact. The companion document is a SYNTAX planning track only; it does not assert that the current plugin is SYNTAX-compatible.

The detailed plan supersedes no existing security or approval boundary. In particular, no signing-key creation/change or signing operation is authorised by planning; each still requires explicit approval. Browser installation must use Android's supported installer flow, and the plan does not promise silent self-installation.


## 11. Immediate next actions

1. Verify and record repository access, branch and Actions configuration.
2. Establish the project development/prevention standard in GitHub.
3. Create the browser architecture and versioned plugin-contract specifications in SYNTAX.
4. Audit the separate diagnostics repository and identify EXTENZA-specific code versus reusable concepts.
5. Cross-review and record the same SYNTAX compatibility contract in both repositories before dependent implementation.
6. Review the architecture before beginning browser implementation.
7. Implement and verify the browser foundation and minimal plugin host.
8. Adapt/build Universal Diagnostics against the agreed contract, verify it end-to-end, then freeze the master template.

## 12. Development rulebook and AUTO SUGGEST

The governing working standard is [`docs/DEVELOPMENT_RULES.md`](DEVELOPMENT_RULES.md). It defines checkpoint recovery, autonomous execution, foundation and anti-rework controls, evidence-based testing, repository integrity, approval boundaries and the user-facing **AUTO SUGGEST** button. AUTO SUGGEST analyses the latest verified SYNTAX state and recommends the single best exact next message for the user to send; it does not start work or run in the background. The detailed execution sequence and acceptance criteria remain in [`docs/FIRST_TWO_GOALS_ACTION_PLAN.md`](FIRST_TWO_GOALS_ACTION_PLAN.md).

## 11. Immediate next actions

1. Use the Phase A and architecture-readiness addendum in `FIRST_TWO_GOALS_ACTION_PLAN.md` as the current checkpoint.
2. Complete the target Android/device policy, browser-engine proof and plugin-runtime proof before accepting the architecture.
3. Specify the browser-owned versioned plugin API, manifest/package format, threat model, data/migration contract and test fixtures.
4. Record the same SYNTAX contract version and compatibility range in the separate plugin repository without merging or replacing EXTENZA history.
5. Review the complete architecture and compatibility contract before substantial implementation.
6. Only after those gates pass, begin the smallest native browser foundation and minimum plugin-host proof.

The existing EXTENZA branch divergence and release provenance discrepancy are recorded in the companion plugin compatibility plan. Do not merge the divergent branches as a shortcut.

---
---

**Current status:** Roadmap baseline recorded. No application features, build, APK, signing operation, plugin runtime or update flow are implied to be implemented by this document. Each phase must be verified independently before being marked complete.


## Architecture readiness addendum — 24 December 2026

The first-two-goals plan now includes final resilience, privacy, compatibility and usability requirements in §21. These are acceptance requirements within the existing two goals, not new product scope. Before substantial implementation, the architecture review must explicitly cover browser session/download/permission/update recovery; plugin control centre, least-privilege revocation and failure containment; browser-owned privacy-filtered Health and Recovery boundary; backup/restore/deletion semantics; dependency and CI supply-chain integrity; independent API/schema versioning and migration; low-resource physical Android/WebView coverage; and requirement-to-test-to-evidence traceability.

**Do not mark the architecture freeze complete yet.** The target-device WebView/JavaScriptSandbox proofs, minimum Android policy, publisher trust/signature design, detailed data schemas, hostile ZIP validation specification, authenticated release provenance and verified GitHub branch protections remain open gates. Documentation completion is not implementation or device evidence. Continue to preserve signing, key custody, release, destructive-action and scope-expansion approvals.


## Plugin contract baseline addendum — 24 December 2026

The browser-owned contract draft is now recorded in `docs/contracts/`, with the JSON Schema in `schemas/plugin-manifest.schema.json` and shared JSON fixtures in `contracts/fixtures/`. The draft is `syntax.plugin-host 0.1.0-draft`; it is a documentation/schema baseline, not an accepted implementation contract. The action plan §23 records exact files, decisions and outstanding gates.

Next actions:
1. Cross-review the draft against the plugin repository compatibility plan and pin the same fixture set/version.
2. Independently validate the Draft 2020-12 schema and add semantic/hostile archive test design.
3. Resolve target-device runtime support, Android policy, publisher trust/revocation, data migration and authenticated provenance before implementation.
4. Keep the architecture freeze open until those evidence gates pass.

No Android implementation, runtime, signing key, package signature, release, merge or destructive repository operation is implied or authorised.


The machine-readable draft now includes a host-contract descriptor, protocol envelope schema, publisher-statement schema and capability catalogue JSON, with positive/negative protocol and publisher-shape fixtures. See `docs/contracts/README.md` and action plan §23.1. These files are draft inputs for independent validation, not proof of an accepted or implemented host API.


## Contract validation design checkpoint — 24 December 2026

The SYNTAX host contract now has a detailed validation plan, fixed protocol/storage/health result shapes, a strict v1 migration boundary, a capability catalogue schema and a machine-readable fixture-set index. The hostile ZIP case index contains 42 named vectors; the binary corpus remains ungenerated.
See `docs/contracts/CONTRACT_VALIDATION_PLAN.md` and action plan §23.2. Current documentation snapshot for cross-review: `4daa91791995facc8a329270ec3be495f3f05bfe`. This is not owner acceptance or implementation approval. Independent schema validation, semantic testing, hostile ZIP corpus, publisher trust and Android runtime evidence remain open.
## 11. Immediate priority — development signing keys and update readiness
**Priority:** This work must be completed before resuming the general goal-directed APK/browser roadmap.
**Status:** Approved to create development-only keys and store them in GitHub Actions repository secrets. Provisioning is not yet complete.
### 11.1 Required development identities

Create two independent development-only identities:

1. Android development keystore for controlled APK update-continuity testing.
2. Ed25519 development publisher key for plugin package signature testing.

These are development identities only, not production/personal-use release keys. The Android debug key remains separate.

### 11.2 GitHub Actions secrets

Configure these exact repository secrets in `PeareMichael/Syntax` → Settings → Secrets and variables → Actions:

- `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64` — base64-encoded PKCS12 keystore bytes.
- `SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD` — generated keystore password.
- `SYNTAX_DEV_ANDROID_KEY_ALIAS` — generated key alias.
- `SYNTAX_DEV_ANDROID_KEY_PASSWORD` — generated private-key password.
- `SYNTAX_DEV_PLUGIN_ED25519_PRIVATE_KEY_PKCS8_BASE64` — Ed25519 private key as PKCS#8 DER, base64 encoded.

The Android keystore format is standardised here as PKCS12. The generated alias and passwords must match the keystore. Never substitute placeholders.

### 11.3 Completion sequence

1. Prepare a practical key-generation and provisioning method that works with the user's current GitHub Actions secrets page and does not require Termux.
2. Generate the Android PKCS12 development keystore and the independent Ed25519 keypair.
3. Transfer the four Android values and one Ed25519 private-key value into the exact GitHub Actions secret names above.
4. Derive and record the Ed25519 public key and SHA-256 fingerprint as non-secret repository data.
5. Verify the five secret entries are present and that the values decode to the expected formats without printing secret values.
6. Verify the Android keystore can be opened and its alias/certificate metadata read; verify the Ed25519 private key parses and matches the recorded public key.
7. Update the development signing plan and this roadmap with verified evidence and exact commit references.
8. Only after this priority is complete, resume the broader browser update and APK goal.

### 11.4 Boundaries and truthful status

- Development-key creation and storage in GitHub Actions secrets are approved.
- The available GitHub repository connector cannot write Actions secrets or perform GitHub's required public-key encryption operation. Do not claim it can.
- Do not commit private material, expose it in chat, print it in logs, or upload it as a workflow artifact.
- Do not treat key provisioning as a build or signing approval.
- Any build and each actual APK/plugin signing operation remain separately approval-gated.
- Production-key creation, production custody, merge, release, publication and deployment remain separate approval gates.
- Do not claim completion until secret presence and key-format checks have been verified.

**Exit criteria:** Both development identities exist, all five exact Actions secrets are configured, key formats and matching public-key metadata are verified without disclosing private values, and GitHub roadmap/decision records are read-back verified.

### 11.5 Generated development identity metadata — 24 December 2026

Both development identities have now been generated and locally validated. This does not mean the GitHub Actions secrets have been populated.

- Android development keystore: PKCS12, alias `syntax-dev-apk`, RSA 3072-bit certificate.
- Android certificate SHA-256 fingerprint: `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- Ed25519 private key: PKCS#8 DER, base64 secret value prepared for `SYNTAX_DEV_PLUGIN_ED25519_PRIVATE_KEY_PKCS8_BASE64`.
- Ed25519 public-key SHA-256 fingerprint: `252ec5ce1f1d2e7b4f5881281e670b2064a214328d51cf997adad0b23310b4f6`.
- Ed25519 public key (SubjectPublicKeyInfo DER, base64): `MCowBQYDK2VwAyEAb/EZt8LLHVr7xHymViNKK/Pvilm92uA6GqjZHtBzsTY=`.

Non-secret public metadata is recorded in `docs/keys/SYNTAX_DEV_ANDROID_CERTIFICATE.md` and `docs/keys/SYNTAX_DEV_PLUGIN_PUBLISHER_PUBLIC_KEY.md`. Private material is not committed.

**Current stage:** Key generation and local format validation complete; manual entry of the five prepared values into GitHub Actions repository secrets is the remaining provisioning step. Secret presence cannot be verified through the current GitHub connector.


## Development secret provisioning checkpoint — 24 December 2026

The user confirmed that all five development signing values have been entered in the GitHub Actions repository secrets page. This is user-reported completion of manual entry; the GitHub connector cannot read secret values or independently enumerate repository secrets, so presence and correctness are not yet verified.

A manual, non-build verification workflow has been added:
- Path: `.github/workflows/verify-development-secrets.yml`
- Commit: `fb04b3b39e7a01bbab692d703fa149e27e289c10`
- Read-back blob SHA on `main`: `fe0ace0a697b86d0c5a1977a8be53035265b7d13`
- Trigger: manual `workflow_dispatch` only.
- Checks: all five secrets are non-empty; the Android PKCS12 store opens with the configured password and alias and contains a valid private-key entry; the Ed25519 PKCS#8 key parses and derives the exact public key already recorded above.
- It does not build an APK, perform APK/plugin signing, upload artifacts, publish a release, or print secret values.

**Next required action:** manually run **Actions → Verify development signing secrets → Run workflow** in GitHub. The workflow run result must be read back before provisioning can be marked verified. The available connector cannot dispatch this workflow. No build or signing approval is implied by this verification step.


## Development secret verification diagnostic — 24 December 2026

The first manual verification run was read back from GitHub Actions:
- Run: `51680534705`
- Job: `159754605562`
- Result: failed.
- Verified output: all five required secret values were available to the workflow; decoding the Android keystore Base64 value then failed with invalid input. The Android keystore, passwords/alias and Ed25519 key therefore remain unverified. No build, APK/plugin signing, artifact upload or release occurred.

The verification workflow was corrected and read back from `main`:
- File: `.github/workflows/verify-development-secrets.yml`
- Commit: `4e376d0956f077e1c2369f99f649a59b0d6bdb24`
- Blob SHA: `47048b879049809e665e459ba2e0ce76e17b6606`
- It now strips whitespace from Base64 inputs, validates each encoded value separately, and reports the exact secret name if a value is malformed without printing the value.

**Next action:** rerun the manual **Verify development signing secrets** workflow. If it identifies `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64`, replace only that secret with the complete Base64-encoded PKCS12 value (without a label, quotes or omitted characters), then rerun. Do not paste any secret value into chat. Once Android validation passes, the workflow will continue to verify the Ed25519 key against the recorded public key.

The key-provisioning priority remains open until a successful workflow run is independently read back. General browser/APK work remains paused behind this priority, and build/signing approval gates remain unchanged.


## Development secret verification rerun — 24 December 2026

The user reran the corrected manual verification workflow. GitHub Actions run 51680988211 (run number 2, branch main, head commit f4611b0683317b87c6db9ee7fe7001ab031de83e) was read back and completed its validation step with failure.

Verified, redacted diagnostic:
- All five required development secrets are available to the workflow.
- SYNTAX_DEV_ANDROID_KEYSTORE_BASE64 still fails Base64 validation after whitespace normalization.
- Validation stopped at this first Android keystore decoding gate. PKCS12 parsing, Android alias/password matching, and Ed25519 private/public-key matching were not reached or verified.
- No APK build, APK/plugin signing, artifact upload, release or deployment occurred.

**Next action required:** replace only SYNTAX_DEV_ANDROID_KEYSTORE_BASE64 in GitHub Actions with the complete Base64-encoded PKCS12 keystore bytes, then manually rerun Verify development signing secrets. Do not share secret values in chat. The original Android keystore value is not recoverable through the GitHub connector; if the complete original encoded value is no longer available, stop and arrange an approved development-keystore replacement rather than inventing or guessing a value.

The development-key priority remains open. Do not resume the general browser/APK goal until a successful verification run is read back. Existing build and each actual signing-operation approval gates remain unchanged.


## Recovered original Android keystore provisioning value — 24 December 2026

The original provisioning artifact was recovered from the user's ChatGPT Library: `SECRET_VALUES.txt` (created 2026-12-24 22:37 UTC). The saved original Android Base64 value is valid; the prior GitHub Actions failure therefore indicates the value currently stored in the repository secret does not exactly match the saved original (for example, an incomplete or altered copy), not that the generated keystore itself is malformed.

Local validation of the recovered original artifact completed successfully without printing private values:
- Android Base64: strict decode passed; 4,728 encoded characters, 3,544 decoded bytes.
- Android PKCS12: opened successfully with the saved store password and alias `syntax-dev-apk`; private-key extraction succeeded.
- Android certificate SHA-256 matches the already-recorded fingerprint `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- Ed25519 PKCS#8 value: strict Base64 decode and key parse passed; derived public key exactly matches the recorded SYNTAX development publisher public key.

A single-value recovery file was prepared from the original saved artifact at `/mnt/data/SYNTAX_DEV_ANDROID_KEYSTORE_BASE64.txt` for replacing only the malformed GitHub Actions secret. The complete five-value original artifact remains in the user's Library; no private value was added to this roadmap or committed to GitHub.

**Remaining action:** replace only `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64` with the complete value from the recovery file, then manually rerun the existing verification workflow. The other four GitHub secrets need not be re-entered. Once the workflow succeeds, read back the run and close the development-key priority. No build or signing operation is authorised by this recovery or verification.


---

## Definitive next major milestone — Plugin Management System update from v0.2.6

**Recorded:** 28 December 2026  
**Status:** OWNER-SET NEXT PRIORITY — supersedes the older immediate-next-action ordering and the standalone Plugin Update priority in issue #25.  
**Authoritative execution record:** [Issue #37 — NEXT MAJOR MILESTONE: Plugin Management System update from v0.2.6 baseline](https://github.com/PeareMichael/Syntax/issues/37)  
**Production baseline:** `v0.2.6`, tag `v0.2.6`, published 28 December 2026, source commit `60104b4c49e8566fbd9418d6fb218e03ffa29c5f`.  
**Device acceptance:** The owner reports that the v0.2.6 update downloaded and installed on the physical phone successfully and that everything worked as expected. This is the accepted working baseline.

### Owner's definitive next-step decision

The next major SYNTAX milestone is a **focused Plugin Management System update**, starting from the v0.2.6 production baseline. Review and reconcile existing plugin work first, then close the actual host/UI/package/runtime integration gaps and get the first trusted, SYNTAX-compatible Universal Diagnostics plugin installed and running.

Prefer small, test-backed incremental host updates through the now-working automatic updater. Do not rebuild or redesign the browser updater as part of this milestone.

### Current plugin position — source review at v0.2.6

The v0.2.6 main tree already contains substantial PMS implementation: native `PluginManagementActivity`; app-private plugin repository and lifecycle model; package manifest/protocol validation; strict ZIP preflight; package staging/install transactions and recovery journal; publisher signature/trust components; explicit install-consent and capability stores/enforcement; admission review; bounded host-operation broker/handlers; privacy-filtered health summary; host/runtime composition roots; AndroidX JavaScriptEngine runtime adapter and resource/feature gates; lifecycle/start fences; one-shot explicit Run approval; and JVM/Android instrumentation test sources.

This is an implemented source foundation, **not yet proof of a complete real plugin installation and execution on the owner's phone**. The remaining work must be determined by tracing the actual production wiring and failure paths, not by assuming every class is integrated because it exists.

### Contract constraint and Diagnostics gap

The current owner-approved production contract remains:
- `syntax.plugin-host` `0.1.0-draft`;
- Host API `1.0.0`;
- capability catalogue `1.0.0-draft`;
- existing package-acceptance profile unchanged.

The catalogue currently allows `ui.panel.present`, `storage.private` and `health.summary.read`. The existing health summary is a coarse read-only operational projection, not the full Diagnostics report capability or a complete Universal Diagnostics implementation. Do not silently import Device 2's proposed API 1.1.0 or its stricter package limits. Any required Diagnostics contract change must be minimal, additive, privacy-reviewed, compatibility-preserving, owner-reviewed and pinned to exact schemas/fixtures before dependent implementation.

### Existing work to reconcile

Open draft PRs #22 (PMS metadata integration), #23 (package verification/trust/preflight), #24 (explicit capability/lifecycle gate), #27 (browser/PMS integration) and #31 (Diagnostics host compatibility review) are not merged into main. Compare each exact branch/commit with v0.2.6, classify its changes as already present, still needed, superseded or unsafe/stale, and retain only necessary fixes/tests/docs. Do not blindly merge branch ancestry or duplicate code.

Device 2's plugin-foundation V0.6/V0.7 and the separate diagnostics repository are reference inputs, not proof of a SYNTAX-installable package. The previous all-zero/placeholder-signed candidate is not installable. Keep EXTENZA-specific calls and trust identities out of SYNTAX.

### Ordered execution

1. Pin and verify the v0.2.6 baseline; inventory PMS UI, package, trust, permission, lifecycle, runtime, persistence and recovery wiring.
2. Diff/reconcile PRs #22, #23, #24, #27 and #31 against v0.2.6; preserve useful tests/evidence and retire stale work without losing history.
3. Trace the complete host-owned path: acquisition → bounded staging → archive/manifest/digest/publisher verification → explicit install consent → durable installed-disabled state → capability review/grants → fresh explicit one-shot Run approval → isolated runtime → host UI/operations → disable/revoke/uninstall/update/recovery.
4. Fix the highest-risk integration gaps in small, reviewable changes; add targeted regressions and exact-head CI/contract validation. Preserve browser navigation, tabs, updater, release pipeline and original Android signing identity.
5. Define the smallest privacy-safe Diagnostics interface from authoritative host data. Never fabricate unavailable values or expose browsing data, credentials, raw logs or private-session information.
6. Build/adapt a real Diagnostics package against the accepted SYNTAX contract; verify package identity, digest, real publisher signature and compatibility; install disabled after explicit consent; execute only after a fresh explicit Run approval.
7. Deliver compatible host fixes as incremental updates through the existing automatic updater. Preserve all merge, signing, release, publication and installation approval boundaries and physical-phone acceptance requirements.

### Milestone completion criteria

- [ ] Exact v0.2.6 baseline and current main head recorded.
- [ ] Existing PMS branches/PRs reconciled with file-level disposition.
- [ ] One documented and tested production path covers package admission through runtime and recovery.
- [ ] Plugin manager accurately displays installed state, publisher/trust, compatibility, permissions and lifecycle outcome.
- [ ] Invalid, tampered, untrusted, incompatible and revoked packages fail closed.
- [ ] Install consent, capability grants/revocation and one-shot Run approval remain independent and enforced.
- [ ] Lifecycle transitions and crash/restart recovery are durable and regression-tested.
- [ ] Diagnostics uses only the accepted host contract and verified privacy-filtered data.
- [ ] A real, correctly signed SYNTAX Diagnostics package is installed disabled and demonstrably runs only after explicit user approval.
- [ ] Exact-commit CI evidence and separate owner-phone acceptance evidence are recorded.
- [ ] A focused compatible host update is delivered through the v0.2.6 updater path without changing the original Android signing identity.

**Definition of done:** the PMS works end-to-end from v0.2.6 and the first trusted Universal Diagnostics plugin is installed and demonstrably runs inside SYNTAX under explicit user control.



---

## Owner sequencing clarification — PMS first, Diagnostics second (28 December 2026)

The owner has clarified the execution order for issue #37:

1. **Finish the Plugin Management System update first.** Complete the PMS-only audit, implementation, regression coverage and end-to-end acceptance using a safe test package. The PMS must independently pass its exit criteria before the Diagnostics plugin becomes the active implementation priority.
2. **Then focus on the Universal Diagnostics plugin.** Adapt the existing plugin foundation to the verified SYNTAX host contract, resolve the Diagnostics interface gap, and install/run the first trusted package through the completed PMS under explicit user control.

Track the two workstreams independently. PMS completion percentage must count only PMS criteria; Universal Diagnostics percentage must count only plugin-specific criteria. Do not count Diagnostics work as PMS progress or claim the plugin is installable merely because its source foundation exists. Recalculate both percentages from evidence-backed checklists during the audit and label estimates separately from verified acceptance.

This sequencing clarification supersedes any interpretation of the earlier combined definition of done that would make full Diagnostics plugin completion a prerequisite for declaring the PMS itself complete. The overall product objective remains unchanged: a trusted Universal Diagnostics plugin must ultimately install and demonstrably run inside SYNTAX.

Authoritative execution record: [Issue #37 — Finish PMS first, then integrate Universal Diagnostics plugin](https://github.com/PeareMichael/Syntax/issues/37).

The separate v0.2.7 DNA launcher icon publishing test is not PMS progress and does not change this milestone order.


## Owner-confirmed next three milestones — 28 December 2026

The owner has confirmed the following three major SYNTAX milestones, in strict sequence:

1. **Finish and accept the Plugin Management System (PMS).** Complete the PMS-only audit, implementation, regression coverage and end-to-end acceptance using a safe test package. PMS must pass its own exit criteria before moving on.
2. **Integrate and accept the Universal Diagnostics plugin.** Only after PMS acceptance, adapt and validate the first real, trusted, SYNTAX-compatible Diagnostics package against the accepted host contract. Demonstrate controlled installation and execution through PMS, with the required consent, least-privilege grants and fresh Run approval.
3. **Review all remaining work, establish new baselines and create the Master Update & Plugin Template.** Only after both PMS and Diagnostics are accepted, audit every incomplete/deferred item against repository and device evidence; explicitly agree and record the next authoritative baselines; then create, read-back verify and validate a reusable master template for future SYNTAX updates and plugins.

Keep these as three separate milestones with separate checklists and acceptance evidence. Do not count later-stage work toward earlier-stage completion, and do not begin a later stage before the previous stage's acceptance gate passes. Preserve historical baselines and evidence; new baselines supersede them only through an explicit recorded decision.

The authoritative execution checklist is [Issue #37 — Finish PMS first, then integrate Universal Diagnostics plugin, then review remaining work and establish the master template](https://github.com/PeareMichael/Syntax/issues/37).


## Owner-confirmed milestone deliverables — 28 December 2026

The three next SYNTAX milestones have the following concrete deliverables and remain strictly sequential:

### Milestone 1 — PMS update
**Required deliverable:** a completed, tested and explicitly accepted Plugin Management System update. PMS must pass its own end-to-end acceptance criteria independently, with exact-commit CI evidence and known limitations recorded. The Diagnostics plugin is not part of the PMS completion gate.

### Milestone 2 — installable Universal Diagnostics plugin
**Required deliverable:** a real, trusted, SYNTAX-compatible Universal Diagnostics plugin packaged as an installable artifact and verified through the accepted PMS. Verify package identity, digest, publisher signature and compatibility; explicit install consent; installed-disabled state; separately reviewed least-privilege capability grants; fresh one-shot Run approval; real privacy-filtered output; and stop/revoke/update/removal/recovery. Record CI and owner-phone acceptance separately.

### Milestone 3 — browser baseline and two universal templates
All three deliverables are required:

1. **New Browser Baseline:** review, test and explicitly accept a new SYNTAX browser baseline. Record exact source commit, application version/release identity, host API and capability-catalogue versions, updater/signing continuity evidence, known limitations and owner-device acceptance state. Do not assume a version number or silently replace the previous baseline.
2. **Universal Master Plugin Template:** create a reusable, documented and validated master template for future SYNTAX plugins. Cover package structure, manifest and identity, host-contract compatibility, publisher trust/signatures, capabilities and permissions, lifecycle, UI integration, tests, acceptance evidence, versioning, release/update and recovery.
3. **Universal Master Update Template:** create a reusable, documented and validated master template for future SYNTAX browser/host updates. Cover scope and change classification, baseline/version rules, compatibility, migration, security, regression tests, exact-commit CI evidence, updater delivery, rollback/recovery, release evidence and approval gates.

Before closing Milestone 3, complete the project-wide audit of incomplete, partial, deferred and superseded work; record the agreed next baselines; and validate both templates against the completed PMS update and installable Diagnostics plugin. Store each deliverable separately and verify it by repository read-back.

**Sequence and approvals:** Milestone 2 begins only after Milestone 1 is accepted. Milestone 3 begins only after Milestones 1 and 2 are accepted. This milestone plan does not grant new merge, signing, release, publication, deployment or installation approvals. Preserve all existing approval and signing-identity boundaries.

Authoritative execution checklist: [Issue #37](https://github.com/PeareMichael/Syntax/issues/37).
---

## Owner-confirmed reduced-scope update milestone and scoring reset — 29 December 2026
This section records the owner's scope correction for the immediate PMS update milestone and supersedes any broader PMS completion interpretation or progress percentage that conflicts with it.
### User-facing milestone names

1. **Milestone 0 — Complete and accept the PMS update.**2. **Milestone 1 — Build and integrate the installable Universal Diagnostics plugin.**
3. **Milestone 2 — Establish the new Browser Baseline and create the Universal Master Plugin Template and Universal Master Update Template.**

These labels are the current user-facing names for the three sequential milestones. Preserve the existing acceptance gates and approval boundaries for later milestones.

### Milestone 0 — reduced deliverable

The immediate objective is to **complete the PMS update using the implementation and functionality already available**, not to finish every item in the original, broader PMS roadmap.

Scope rules:

- Include only work that is necessary to complete, verify and accept the agreed PMS update using the existing implementation.
- Reuse and verify existing functionality rather than expanding the update into a wider PMS completion or redesign exercise.
- Exclude additional PMS features, optional hardening, broader roadmap work and other items deliberately deferred from this update.
- Do not treat deferred work as unfinished Milestone 0 work or as a blocker to this update's completion.
- Do not remove a requirement that is genuinely necessary for the agreed update to be safe, usable, compatible and verifiable. The scope reduction is not permission to weaken security, tests or update integrity.
- Keep Universal Diagnostics and all Milestone 1/Milestone 2 deliverables outside Milestone 0.

### Progress scoring must be rebuilt

The former eight-workstream, 100-point PMS rubric and its **83.00%** result describe the broader PMS scope. They must **not** be reused as the Milestone 0 progress denominator or presented as the reduced-scope milestone percentage.

Create a fresh, evidence-backed weighted acceptance checklist for the reduced Milestone 0 deliverable:

1. Derive criteria only from the reduced update scope above and the owner's agreed update requirements.
2. Identify the already-existing implementation and evidence that can satisfy each criterion; do not create duplicate work.
3. Exclude deferred features and optional hardening from both numerator and denominator.
4. Preserve all genuinely required update safety, compatibility, verification and acceptance checks.
5. Allocate weights across independently verifiable outcomes, with a clearly stated denominator and no double-counting.
6. Award credit only where current source, test, CI, artifact or owner acceptance evidence supports the criterion.
7. Recalculate from this new checklist. Do not carry forward 83%, 81%, 65% or another historical broad-scope estimate as the reduced-scope result.
8. Keep engineering progress separate from formal milestone acceptance and any owner-only acceptance or disposition gate.

Until this reduced-scope checklist and its current evidence have been audited and recorded, the Milestone 0 percentage is **NOT YET VERIFIED**. Do not invent or infer a replacement percentage.

### Governance and sequencing

This scope correction changes the definition and measurement of Milestone 0; it does not itself claim that the update is complete or accepted. Continue only the work required by the reduced Milestone 0 scope. Deferred PMS work remains deferred and may be reconsidered during the later project-wide review, not silently pulled back into this milestone.

Milestone 1 remains gated on explicit Milestone 0 acceptance. Milestone 2 remains gated on acceptance of Milestones 0 and 1. Existing restrictions on merge, signing, release, publication, deployment and installation remain unchanged unless separately authorised.

The authoritative execution evidence and checklist remain tracked in [Issue #37](https://github.com/PeareMichael/Syntax/issues/37). This roadmap section is the governing record of the reduced scope and the requirement to rebuild the Milestone 0 progress calculation.

## Milestone 0 — reduced-scope update evidence checkpoint (29 December 2026)

This checkpoint applies the owner-confirmed reduced Milestone 0 definition above. It replaces the provisional percentage shown in chat with an evidence-backed score for the authorised repository/CI preparation work only. It does not reinstate the former broad PMS rubric.

### Current exact candidate

- Repository: `PeareMichael/Syntax`
- PR: [#45](https://github.com/PeareMichael/Syntax/pull/45), OPEN / DRAFT / UNMERGED, targeting `main`.
- Working branch: `dev/pms-milestone1-consolidated-integration-2026-12-28`.
- Exact head: `df54c9dc6c5367357141c15b5332aadf52fd3342`.
- Candidate app identity: `com.pearemichael.syntax`, version `0.2.8`, versionCode `10`, target SDK `35`.
- This is a development candidate on the PR branch, not a merged or released update.

### Reduced-scope weighted engineering checklist

The denominator is 100 points. Each criterion is a distinct outcome; evidence is not double-counted. The score measures repository-side preparation and verification for the first PMS update, not release or owner-device acceptance.

| Acceptance outcome | Weight | Verified | Evidence |
|---|---:|---:|---|
| Reduced update scope and delivery boundaries are recorded and unambiguous | 10 | 10 | This roadmap's reduced-scope reset and the first-update delivery-priority decision record the narrow objective, deferred work and owner-only gates. |
| Candidate source and version identity are pinned | 15 | 15 | Exact PR head `df54c9dc6c5367357141c15b5332aadf52fd3342`; `app/build.gradle` read-back confirms versionName `0.2.8` and versionCode `10`. |
| Exact-head Android build and source/workflow validation pass | 15 | 15 | Android workflow [#52432768626](https://github.com/PeareMichael/Syntax/actions/runs/52432768626) and source validation [#52432768551](https://github.com/PeareMichael/Syntax/actions/runs/52432768551) both completed SUCCESS on the exact head. |
| JVM regression suite passes without failures, errors or skips | 15 | 15 | Downloaded CI artifact contains 33 JVM JUnit suites: 404 tests, 0 failures, 0 errors, 0 skipped. |
| API 35 instrumentation completes without failures, errors or skips | 15 | 15 | Exact-head instrumentation report: 48 tests, 0 failures, 0 errors, 0 skipped. The instrumentation confirms fail-closed rejection when the emulator WebView lacks a mandatory runtime capability; it does not claim plugin execution on that provider. |
| Candidate APK metadata, debug signature and artifact integrity are verified | 15 | 15 | CI metadata/signature steps passed. Artifact `18106883578` ZIP SHA-256 `9f9f27a52654dd64c0a56bcc3d24f3a2cf87a916b70f07f1006aa87123dea3e4`, independently matched to the downloaded ZIP. APK size 4,136,996 bytes; SHA-256 `42bf595484ab7448f83dcf7cb3e0eb4fd07bba4ce7f7e39ba387fc7b1402c35e`. |
| Evidence, limitations and handoff boundaries are recorded | 15 | 15 | This checkpoint records exact source, CI runs, test totals, artifact digests, current version, the WebView limitation and the separate release/installation gates. |

**Reduced-scope repository/CI engineering preparation: 100/100 = 100%.**

### What this score does and does not mean

- The exact PR head has successful source validation, JVM tests, API 35 instrumentation, debug APK assembly, package metadata checks and debug-signature verification.
- The emulator's WebView provider remains `124.0.6367.219` and lacks `JS_FEATURE_MESSAGE_PORTS`. The runtime gate remains unchanged and fail-closed. Passing instrumentation verifies rejection of that incomplete provider, not successful plugin execution on it.
- The downloaded APK is a **CI debug APK**, not a production-signed update. It has not been installed or distributed. No production signing, release, publication, deployment or owner-device installation is claimed.
- PR #45 remains draft, open and unmerged. No merge or owner-device acceptance is claimed.
- Therefore **repository/CI preparation is complete for this reduced scope**, while **formal Milestone 0 acceptance and update delivery remain pending the separate owner-controlled review, signing/release and device-acceptance gates**. Those gates are not silently included in or credited by this engineering score.
- Milestone 1 (Universal Diagnostics) remains locked until Milestone 0 is explicitly accepted.

This checkpoint supersedes the provisional 85% estimate previously shown in chat. It does not revive the historical 83% broad-PMS score or imply that the PMS has passed every original Stage 1 lifecycle criterion.



## Milestone 0 — production update publication evidence and corrected repository state (29 December 2026)

This entry supersedes the stale candidate-state statements in the earlier “reduced-scope update evidence checkpoint” above wherever they say PR #45 is open/draft/unmerged, the candidate is unreleased, or production signing/publication is still pending. The historical checkpoint is retained as a point-in-time record; this section records the later verified outcome.

### Merged source and release

- Repository: `PeareMichael/Syntax`; branch: `main`.
- PR #45 was merged. Merge commit and current main read-back: `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb`.
- Application identity: `com.pearemichael.syntax`; version `0.2.8`; versionCode `10`; target SDK `35`.
- Published latest GitHub Release: [SYNTAX 0.2.8](https://github.com/PeareMichael/Syntax/releases/tag/v0.2.8), tag `v0.2.8`, target commit `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb`, published `2026-12-29T02:41:24Z`.
- Automatic release workflow: [run #52434686602](https://github.com/PeareMichael/Syntax/actions/runs/52434686602), push on `main`, exact head `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb`.

### Production workflow evidence

The validation job completed successfully. The release job's substantive steps were all observed completed successfully:

1. Owner-confirmed production environment protection passed.
2. Exact validated source commit checked out; JDK 17, Gradle and pinned Android build tools set up; Gradle Wrapper checksum verified.
3. Versioned-release check passed.
4. Existing Android signing identity verified without generating or rotating keys.
5. Production-signed release APK assembled.
6. APK package, version, alignment, signer and checksum verification passed.
7. Signed update manifest generated and verified.
8. APK, signed manifest and release evidence published together as one GitHub Release.
9. Temporary signing and verification material removed.

At the latest workflow-job poll, the release job was still in its post-job cleanup steps; all substantive build, verification and publication steps above had completed successfully. Do not describe the overall Actions run as fully concluded until GitHub reports the job/run conclusion. The GitHub Release itself is independently confirmed published by the release API read-back.

### Published asset read-back

GitHub Release `v0.2.8` independently returned all three uploaded assets in state `uploaded`:

| Asset | Size | GitHub SHA-256 digest |
|---|---:|---|
| `syntax.apk` | 3,063,670 bytes | `c01ee00b86b22a7bcd452753a2738030cb1c93d44fe69303d06718d695c20661` |
| `syntax-update.json` | 795 bytes | `3ed3a5a6d782a8d0b888942ddd53cdcd00e0d6dcf7590d567ce8ea97f05a2208` |
| `release-evidence.txt` | 563 bytes | `02346b78f126a73d9e8f10bc622eb8e8219e26ce7a05a02dd5cd651b6525cd2e` |

The release metadata states that the assets were automatically built, signed and verified from the exact merge commit. Workflow step results confirm APK signer/package/version/alignment/checksum verification and signed-manifest verification. The release API asset metadata read-back confirms publication, sizes and GitHub-reported digests. A separate binary download and independent local re-hash was not available in this session; do not misstate the API metadata read-back as a local binary re-hash.

### Progress and acceptance boundary

- Reduced-scope repository/CI engineering preparation remains `100/100 = 100%` under the previously recorded seven-outcome weighted checklist; this score is limited to repository-side engineering evidence and is not a formal PMS acceptance score.
- Production signing, release publication and asset metadata read-back are now complete and evidenced as above.
- Physical-device installation, on-device update/installer behaviour and owner acceptance remain separate and are not claimed by CI or release publication.
- The emulator WebView limitation recorded in the earlier checkpoint remains relevant: the API 35 instrumentation evidence demonstrated fail-closed rejection on the incomplete provider, not successful plugin execution on that provider.
- Milestone 1 (Universal Diagnostics) remains gated until explicit Milestone 0 acceptance. This release does not start or accept a later milestone.

Authoritative release: https://github.com/PeareMichael/Syntax/releases/tag/v0.2.8 . Authoritative workflow: https://github.com/PeareMichael/Syntax/actions/runs/52434686602 .


### Additional release-job log verification (29 December 2026)

After the workflow completed, its full release-job log was retrieved and inspected. This adds the following exact verification detail to the publication record above:

- The production APK verification step ran `zipalign -c -v 4` and `apksigner verify --verbose --print-certs`, required exactly one signer certificate, and compared that certificate's SHA-256 digest with the existing expected production certificate digest. It computed the APK's SHA-256 and byte size for the signed update metadata.
- The update-verification step downloaded the currently published APK and checked its SHA-256 against the manifest's APK digest. It verified the update-manifest signature using the public key pinned in the application resources.
- The publication/read-back step fetched the created release by tag, checked the tag target and exact three-asset set, downloaded all three published assets, and compared each downloaded asset's SHA-256 against the corresponding local pre-upload output. Its final summary assertion states that the release tag target and all three downloaded assets matched SHA-256.
- The full Actions run #52434686602 subsequently reached `completed / success`, including all post-job cleanup steps.

Therefore, although a separate download and re-hash was not performed in the assistant's local session, the production GitHub Actions runner did perform and pass an independent post-publication download/read-back and SHA-256 comparison for all three release assets. The earlier wording about the local-session limitation must not be read as a claim that the workflow omitted this check.


## Milestone 1 — fastest path to the first working Universal Diagnostics plugin (owner-directed scope revision, 29 December 2026)

This section supersedes earlier Milestone 1 descriptions to the extent that they imply building a broad new plugin framework or implementing every optional Diagnostics capability before producing a working plugin. The objective is to deliver the **first genuinely working, installable Universal Diagnostics plugin as soon as practical by reusing existing SYNTAX implementation, contracts, tests and tooling**.

### Delivery principle: inventory, reuse, connect, prove

1. **Inventory existing work first.** Inspect the current `main` source, plugin host, package format and validators, publisher trust/signature verification, capability catalogue/enforcement, consent and permission flows, install/update/uninstall coordinators, lifecycle/run gates, storage, UI and existing tests. Treat current source and passing tests as the baseline; do not rebuild existing facilities.
2. **Choose the smallest real Diagnostics capability.** Select a useful, privacy-safe diagnostic operation that can be supported by existing host APIs and permission boundaries. Prefer read-only, local, non-sensitive health/status information. Explicitly exclude secrets, credentials, personal content and unrestricted device/app data.
3. **Reuse existing contracts end-to-end.** Implement only the plugin package, manifest, adapter/glue, minimal UI and tests that are genuinely absent. Use the existing package validator, trust/signature model, capability catalogue, consent/grant flow, install path and runtime lifecycle. Do not create parallel registries, permission systems, package formats or host abstractions.
4. **Prove one complete vertical slice early.** Prioritise a minimal plugin that can be packaged, validated, trusted, installed through the existing PMS, remain disabled until the required user action, receive only its least-privilege approved capability, run with fresh one-shot approval, return real privacy-filtered diagnostic output, and stop cleanly. Test the same end-to-end path rather than treating compilation or a mock/demo screen as a working plugin.
5. **Expand only when required for that working slice.** Defer optional diagnostic categories, broad dashboards, extra capabilities, template work, generalised framework enhancements and unrelated hardening unless a concrete blocker or safety requirement makes them necessary. Record deferred items rather than allowing them to delay the first working plugin.
6. **Keep safety and evidence intact.** Do not bypass package identity, digest, publisher trust/signature verification, explicit install consent, least-privilege capability review, runtime admission, one-shot Run approval, privacy filtering, stop/revoke, or recovery safeguards. Do not weaken tests or security to accelerate delivery.
7. **Use evidence-led checkpoints.** Define a weighted checklist around independently verifiable outcomes for the minimal working vertical slice. Award points only for source/test/CI/artifact evidence; distinguish repository engineering progress from owner-device acceptance and formal milestone acceptance. Avoid counting the same implementation or test evidence twice.

### Required first deliverable

A real SYNTAX-compatible Universal Diagnostics plugin installable through the existing PMS, with at least one useful diagnostic operation demonstrably working end-to-end under the existing trust, consent, capability and runtime controls. Deliver the smallest safe useful implementation first; subsequent diagnostic breadth can follow as separately prioritised work.

### Execution boundaries

- Reuse the existing implementation and current supported host contract; inspect before changing.
- No parallel redesign or replacement of already-working PMS/plugin infrastructure.
- Do not start the Browser Baseline or Universal Master Plugin/Update Template work as part of this milestone.
- Preserve existing merge, signing, release, publication, deployment and installation approval boundaries.
- The toolbar layout correction discovered after v0.2.8 remains queued for an update **immediately after Milestone 1 is completed**; it must not interrupt or expand this milestone.
- Milestone 1 remains subject to the existing sequential gate: begin implementation only after explicit Milestone 0 owner acceptance. This scope revision changes Milestone 1's execution strategy, not that acceptance gate.

The authoritative milestone execution record remains Issue #37. Update its checklist to reflect this reuse-first vertical-slice strategy before treating the revised criteria as the active execution checklist.


## Milestone sequencing clarification — preserve Milestone 2 after toolbar-fix update (29 December 2026)

The owner confirms that the existing Milestone 2 deliverables are **retained**, not cancelled, deleted, merged into Milestone 1 or discarded. The revised delivery sequence is:

1. **Milestone 0:** Complete and obtain explicit owner acceptance of the PMS update.
2. **Milestone 1:** Use existing implementation to deliver the smallest genuinely working Universal Diagnostics plugin as quickly as safely possible, following the reuse-first vertical-slice strategy above.
3. **Post-Milestone-1 toolbar-fix update:** Immediately after Milestone 1 is completed, fix the browser toolbar layout issue observed on the installed v0.2.8 app, test the correction, and deliver it in a subsequent update under the applicable approval gates.
4. **Milestone 2:** After the toolbar-fix update is completed, resume the preserved Milestone 2 deliverables:
   - establish and explicitly accept the new Browser Baseline;
   - create and validate the Universal Master Plugin Template;
   - create and validate the Universal Master Update Template;
   - complete the project-wide audit and template validation already required by the original Milestone 2 definition.

The toolbar fix is a sequencing item between Milestones 1 and 2; it does not replace or renumber Milestone 2. Keep all three Milestone 2 deliverables and their existing acceptance requirements intact. Do not begin Milestone 2 before the toolbar-fix update is completed and the existing Milestone 1 acceptance gate has been satisfied. Preserve all separate owner approval boundaries for merge, signing, release, publication, deployment and installation.

### Owner-directed gate removal — Milestone 1 may proceed without Milestone 0 acceptance (29 December 2026)

The owner has explicitly removed the prior prerequisite that required formal Milestone 0 owner acceptance before work could begin on Milestone 1 (Universal Diagnostics). **Milestone 1 preparation and implementation may proceed now; do not pause or block it on Milestone 0 acceptance.** This instruction supersedes all earlier roadmap statements that Milestone 1 is gated on, depends on, or must wait for Milestone 0 acceptance. Those earlier statements are historical and no longer operative.

This changes only the sequencing prerequisite for starting Milestone 1. It does not retroactively mark Milestone 0 accepted, and does not waive any technical acceptance criteria for either milestone. Milestone 2 remains after completion/acceptance of Milestone 1 and delivery of the intervening browser toolbar-fix update, as already directed. Separate owner-only approval boundaries for merge, signing, release, publication, deployment, installation and final acceptance remain in force unless explicitly changed by the owner.


## Universal Diagnostics — first plugin implementation checkpoint (29 December 2026)

This is a progress checkpoint for the active Milestone 1 reuse-first vertical slice. It does not change milestone scope or acceptance gates.

### Implementation created

- Development branch: `feature/universal-diagnostics-minimal-plugin`
- Draft PR: [#47](https://github.com/PeareMichael/Syntax/pull/47), open and unmerged.
- Tested branch head: `119d5ad921be9a44d618553e88c8cf041230afec`.
- Added `plugins/universal-diagnostics/plugin/main.js`, `manifest.json`, focused Node tests and a dedicated least-permission GitHub Actions workflow.
- The plugin uses the existing host `health.summary.read` method and `ui.panel.present` method. It requests only those two default-deny capabilities and renders only the fixed privacy-filtered summary.
- The manifest binds the entrypoint to 2,259 UTF-8 bytes and SHA-256 `27727c4319794b9379ce066149059676722b9a01f72c72f21df4a51dd718c0ce`; the remote branch read-back confirms the digest.

### Verified source-level CI

GitHub Actions run [#52436715888](https://github.com/PeareMichael/Syntax/actions/runs/52436715888) completed SUCCESS on exact head `119d5ad921be9a44d618553e88c8cf041230afec`. The job checked the Node runtime and JavaScript syntax, then ran 3 plugin tests: 3 passed, 0 failed, 0 cancelled, 0 skipped. The full job log was inspected.

This is source-level contract evidence only. It does not prove AndroidX runtime support, signed-package admission, capability grants, Android execution, or owner-device lifecycle acceptance.

### Remaining blockers and sequence

- The development publisher public key is present, but the matching PKCS#8 private key is explicitly absent from the repository. Do not generate a replacement key, commit private signing material or bypass signature verification. A genuinely installable package needs the authorised development signing credential through an approved secure process.
- Publisher statement/signature creation, strict archive preflight, trust/consent, disabled install, capability review/grant, fresh one-shot Run, Android sandbox execution, stop/revoke and recovery remain to be demonstrated.
- After Milestone 1 is completed, deliver the deferred browser toolbar-fix update; only then begin the preserved Milestone 2. The Milestone 0 acceptance prerequisite remains removed and must not be reinstated. Separate owner-only gates remain unchanged.

## Universal Diagnostics — protocol correction and active continuation checkpoint (29 December 2026)

This addendum records the latest verified work on active Milestone 1. It supplements the earlier first-plugin checkpoint; where earlier implementation details refer to the original branch head, the exact-head evidence below is controlling.

### Current source checkpoint

- Repository: `PeareMichael/Syntax`.
- Branch: `feature/universal-diagnostics-minimal-plugin`.
- Draft PR: [#47](https://github.com/PeareMichael/Syntax/pull/47), open, draft and unmerged.
- Exact current head: `0304c70db28abcfca5cef8aed149f5c3b02d3243`.
- Scope: first read-only vertical slice using only existing Host API 1.0.0 capabilities `health.summary.read@1` and `ui.panel.present@1`. No API 1.1.0 migration or capability expansion is included.

### Contract correction

A source audit of the actual main-branch `PluginHostHandlerRegistry` established that `health.summary.read` returns a single `summary` string, limited to 2,048 characters. The initial plugin draft incorrectly expected a structured object containing `schemaVersion` and `subsystems`. That assumption did not match the host contract.

The plugin entrypoint was corrected to validate and display the actual `{ summary: string }` response, with a bounded warning panel for malformed or oversized responses. The manifest inventory was recalculated and read-back verified:

- Entry size: 1,663 UTF-8 bytes.
- Entry SHA-256: `9f0f7ff7941697d096c400a0e219931d39160b860930c5eaee512ed498ad4bb1`.
- Manifest file inventory records the exact size and digest above.

The README now explicitly describes this as the first compatible coarse health-summary slice, not a full Diagnostics report interface. This preserves the existing contract decision and avoids silently substituting a coarse health summary for the separately proposed Diagnostics report capability.

### Test evidence

- Four focused Node.js tests cover manifest byte binding/least privilege, actual host response shape, malformed/oversized response handling, duplicate-start idempotency and stop during an in-flight health read.
- Local Node.js execution against the corrected source/test files: **4 passed, 0 failed, 0 cancelled, 0 skipped**.
- The initial GitHub Actions run [#52436715888](https://github.com/PeareMichael/Syntax/actions/runs/52436715888) passed the original three-test revision at head `119d5ad921be9a44d618553e88c8cf041230afec`. It does not validate the corrected revision.
- A fresh GitHub Actions run for current head `0304c70db28abcfca5cef8aed149f5c3b02d3243` was not returned by the exact-commit workflow lookup. Therefore no fresh CI pass is claimed for the corrected head.

### Remaining work

1. Obtain fresh exact-head CI evidence for the corrected source and tests.
2. Build a package conforming to `syntax-plugin-zip/1`, including canonical publisher statement and detached Ed25519 signature, without changing the accepted package profile.
3. Use only the authorised development publisher identity. Its public key is recorded in `docs/keys/SYNTAX_DEV_PLUGIN_PUBLISHER_PUBLIC_KEY.md`; do not generate a replacement key, bypass verification or commit private material. Actual signing remains subject to its separate approval boundary.
4. Verify package admission through the existing PMS: publisher trust, explicit consent, installed-disabled state, capability review/grants and fresh one-shot Run approval.
5. Prove Android runtime execution, useful host-provided output, stop/revoke and recovery. Keep CI/source evidence distinct from owner-device acceptance.

Milestone 1 continues without the removed Milestone 0 acceptance prerequisite. Milestone 0's formal acceptance state is unchanged. Milestone 2 and the intervening toolbar-fix update remain in their recorded sequence. Merge, signing, release, publication, deployment, installation and final acceptance approval boundaries remain separate.

Authoritative execution record: [Issue #37](https://github.com/PeareMichael/Syntax/issues/37); active implementation: [PR #47](https://github.com/PeareMichael/Syntax/pull/47).

## Universal Diagnostics — authoritative protocol correction and exact-head CI (29 December 2026)

This correction supersedes the response-shape interpretation in the preceding “protocol correction and active continuation checkpoint” entry. The earlier entry relied on a legacy handler class and must not be used as the active host-contract reference.

### Authoritative active host path

- The current `PluginRuntimeCompositionRoot` constructs `PluginHostOperationRegistry`.
- `PluginHostOperationRegistry` delegates `health.summary.read` to the host-owned `HealthSummaryProvider`.
- The active `PluginHostOperationBroker.validResult` validates the exact structured response keys `schemaVersion`, `checkedAt`, `overallStatus` and `subsystems`, including allowed subsystem IDs/statuses and unique subsystem IDs.
- This matches `schemas/plugin-protocol.schema.json` `$defs.healthSummary`.
- A legacy `PluginHostHandlerRegistry` contains a different string-summary response, but it is not the active production composition path and is not the plugin's compatibility target.

### Corrected plugin checkpoint

- Branch: `feature/universal-diagnostics-minimal-plugin`.
- Draft PR: [#47](https://github.com/PeareMichael/Syntax/pull/47), open, draft and unmerged.
- Exact source head: `b675faaed80fbe494180d7d32b89f2d8b1ee8b52`.
- The plugin validates exact top-level/subsystem keys, schema version, UTC timestamp shape, enumerated statuses, known subsystem IDs, unique subsystem entries and the 1–5 subsystem bound.
- It requests only `health.summary.read@1` and `ui.panel.present@1`; no API or capability-catalogue expansion.
- Manifest inventory read-back: 3,578 UTF-8 bytes; SHA-256 `a12f0bd0579f76a9a6e55c39d5ef047b7a65016913f7851b75a7c5946c6b094a`.
- README and PR description have been corrected to match the active structured response contract.

### Exact-head verification

- GitHub Actions push run [#52437866036](https://github.com/PeareMichael/Syntax/actions/runs/52437866036) completed SUCCESS on exact branch head `b675faaed80fbe494180d7d32b89f2d8b1ee8b52`.
- Inspected job log confirms Node.js v22, `node --check` success and 4 tests passed, 0 failed, 0 cancelled, 0 skipped.
- Independent local Node.js execution also passed 4/4 tests.
- Earlier run #52437590054 tested an intermediate string-response revision and is not evidence for this corrected implementation.

### Remaining work and boundaries

1. Build a package conforming to `syntax-plugin-zip/1`, including canonical publisher statement and detached Ed25519 signature, without changing the accepted package profile.
2. Use only the authorised development publisher identity. The public key is recorded in `docs/keys/SYNTAX_DEV_PLUGIN_PUBLISHER_PUBLIC_KEY.md`; do not generate a replacement, bypass verification or commit private material. Actual signing remains separately approval-gated.
3. Verify package admission through the existing PMS: publisher trust, explicit consent, installed-disabled state, capability review/grants and fresh one-shot Run approval.
4. Prove Android runtime execution, real privacy-filtered output, stop/revoke and recovery. Source-level CI is not end-to-end or owner-device acceptance.

Milestone 1 continues without the removed Milestone 0 acceptance prerequisite. Milestone 0 formal acceptance remains unchanged. Milestone 2 and the intervening toolbar-fix update remain in their recorded sequence. Merge, signing, release, publication, deployment, installation and final acceptance approval boundaries remain separate.

Authoritative execution record: [Issue #37](https://github.com/PeareMichael/Syntax/issues/37); active implementation: [PR #47](https://github.com/PeareMichael/Syntax/pull/47).

## Universal Diagnostics — latest strict-validation checkpoint (29 December 2026)

This entry refreshes the exact-head implementation and CI evidence in the preceding protocol-correction addendum.

- Current branch: `feature/universal-diagnostics-minimal-plugin`.
- Draft PR: [#47](https://github.com/PeareMichael/Syntax/pull/47), open, draft and unmerged.
- Exact tested branch head: `a4dac606654039d3b7506bb0bb0b02d793e9dbe0`.
- The plugin follows the active structured Host API 1.0.0 health-summary contract and validates exact object keys, schema version, calendar-valid UTC timestamp, overall status, 1–5 unique known subsystem IDs and enumerated subsystem statuses.
- The manifest inventory binds the entrypoint to 3,794 UTF-8 bytes and SHA-256 `f1134efa567efdfc12a49483c4702c50dfd71be9ff5c1685712a79721faa6864`; the remote branch read-back and manifest-binding test agree.
- Exact-head GitHub Actions push run [#52438107863](https://github.com/PeareMichael/Syntax/actions/runs/52438107863) completed SUCCESS. Inspected log confirms Node.js v22, `node --check` success and 4 tests passed, 0 failed, 0 cancelled, 0 skipped.
- The earlier Android debug/instrumentation workflow was cancelled during emulator setup after a newer revision superseded it. No Android build, instrumentation or plugin runtime success is claimed for this head.

The current source remains a read-only vertical slice, not yet an installable signed package. Remaining work is canonical package/publisher-statement construction, separately approved secure signing, PMS admission and consent/grant/Run proof, Android runtime execution, stop/revoke/recovery and separate owner-device acceptance. No merge, release, publication, deployment or installation is claimed.

The owner-directed removal of the Milestone 0 acceptance prerequisite remains in force. Milestone 1 continues; Milestone 0 formal acceptance remains unchanged. The active execution record is [Issue #37](https://github.com/PeareMichael/Syntax/issues/37), and implementation remains in [PR #47](https://github.com/PeareMichael/Syntax/pull/47).

## Universal Diagnostics — signed-package preparation and strict ZIP verification (29 December 2026)

This entry refreshes the Milestone 1 implementation checkpoint and records package preparation. It does not authorise signing, trust enrolment, installation or release.

- Active branch: `feature/universal-diagnostics-minimal-plugin`.
- Draft PR: [#47](https://github.com/PeareMichael/Syntax/pull/47), open, draft and unmerged.
- Exact tested head: `3978c0d280e725377d29e13b0013cc3af16289bd`.
- The plugin remains a read-only Host API 1.0.0 vertical slice using only `health.summary.read@1` and `ui.panel.present@1`. It follows the active structured health-summary response contract.
- Added `tools/build_syntax_plugin_package.py`. It validates the manifest schema, exact payload file set and inventory digests; builds canonical publisher statement and inventory digests; pins the development key by public-key fingerprint; signs with Ed25519 only from an environment-supplied PKCS#8 key; self-verifies the signature; emits the exact `syntax-plugin-zip/1` metadata layout; and creates output atomically without overwriting an existing file.
- Added `requirements-plugin-package.txt` with pinned build-time `jsonschema`; updated plugin CI to run contract validation and package-builder tests.
- Added a deterministic key ID derived from the recorded X.509 public-key fingerprint: `ed25519-sha256-252ec5ce1f1d2e7b4f5881281e670b2064a214328d51cf997adad0b23310b4f6`. The key ID is only an identifier; host publisher trust still requires separate explicit user-confirmed enrollment.
- Added five package-builder tests using ephemeral test-only Ed25519 keys. The generated ZIP is passed to the production `PluginStrictZipArchiveInspector` Java class via a JDK harness; no production key or signing secret is used by tests.
- Added a manual signing workflow restricted to `main`, requiring exact dispatch confirmation `SIGN DEVELOPMENT PLUGIN PACKAGE`. It emits a short-lived Actions artifact only and does not publish, install or enroll trust. It has not been dispatched.
- Exact-head GitHub Actions push run [#52438940583](https://github.com/PeareMichael/Syntax/actions/runs/52438940583) and PR run [#52438946136](https://github.com/PeareMichael/Syntax/actions/runs/52438946136) completed SUCCESS. Both passed JavaScript syntax/tests, pinned schema validator setup, contract schema/fixture validation and all five package-builder tests including production strict ZIP parser acceptance.

### Remaining gates

1. Real development package signing remains a separate explicit owner action. Do not dispatch the manual signing workflow until that approval is given and the existing development secret has been validated against the pinned public key.
2. The host trust store must receive a separate user-confirmed enrollment of the publisher/key pair; package signatures do not self-establish trust.
3. Verify actual package admission, publisher trust, consent, installed-disabled state, capability review/grants and fresh one-shot Run.
4. Complete Android runtime execution, stop/revoke and recovery proof, then separate owner-device acceptance.

Android debug/instrumentation run [#52438946069](https://github.com/PeareMichael/Syntax/actions/runs/52438946069) is pending. Earlier emulator attempts were cancelled during setup after newer revisions superseded them; no Android runtime or device acceptance is claimed.

Milestone 1 continues without the removed Milestone 0 acceptance prerequisite. Milestone 0 formal acceptance remains unchanged. Merge, signing, trust enrolment, release, publication, deployment, installation and final acceptance boundaries remain separate. Authoritative execution record: [Issue #37](https://github.com/PeareMichael/Syntax/issues/37); implementation: [PR #47](https://github.com/PeareMichael/Syntax/pull/47).


## Universal Diagnostics — actual-plugin package-builder test and latest Android verification (29 December 2026)

This addendum supersedes the earlier pending Android status for the previous head and records the latest safe package-preparation test. It does not change any signing, trust, installation or owner-acceptance gate.

### Latest implementation checkpoint

- Branch: `feature/universal-diagnostics-minimal-plugin`.
- Draft PR: [#47](https://github.com/PeareMichael/Syntax/pull/47), open, draft and unmerged.
- Exact current branch head: `42432b637b446ec6fcb1577e9279d7f80a10dfbb`.
- Added a sixth package-builder regression test. It uses an ephemeral test-only Ed25519 key to build a package from the actual `plugins/universal-diagnostics` source directory, validates its real manifest/schema and payload inventory, and checks the exact ZIP entries and publisher statement identity. It passes the generated package to the production `PluginStrictZipArchiveInspector` Java implementation.
- The package-builder test file was read-back verified at blob `68414b10cc775821638619abfb38caa3b17f6629`.

### Exact-head plugin CI

- Push workflow run [#52439808693](https://github.com/PeareMichael/Syntax/actions/runs/52439808693) completed SUCCESS on exact head `42432b637b446ec6fcb1577e9279d7f80a10dfbb`.
- Inspected job log: four JavaScript tests passed; contract validation passed; all six package-builder tests passed, including actual Universal Diagnostics package construction and production strict ZIP parser acceptance.
- PR plugin check [#52439815125](https://github.com/PeareMichael/Syntax/actions/runs/52439815125) completed SUCCESS on the same exact head.
- All package-builder tests use ephemeral test-only keys. No production signing secret or real development signing key was used.

### Android verification

- Previous Android workflow run [#52438946069](https://github.com/PeareMichael/Syntax/actions/runs/52438946069) completed SUCCESS on previous head `3978c0d280e725377d29e13b0013cc3af16289bd`.
- Its job log and artifact were inspected. API 35 instrumentation executed 48 tests with 0 failures, 0 errors and 0 skipped. JVM unit tests, debug APK assembly, package metadata and debug signature checks passed.
- Artifact `syntax-browser-debug-and-unit-tests` (ID `18110571311`) contains 101 files, including the debug APK, 34 JVM JUnit XML files and Android instrumentation reports. Artifact ZIP SHA-256: `33656146606f8cd1a13f7db6ba386a7f18eb00d36a10f633961e1d4c896a520b`.
- New exact-head Android run [#52439815130](https://github.com/PeareMichael/Syntax/actions/runs/52439815130) for `42432b637b446ec6fcb1577e9279d7f80a10dfbb` is in progress. No Android result is claimed for the new head until it completes and its logs/artifacts are inspected.

### Remaining gates

Real development package signing remains separately approval-gated. Publisher trust enrollment remains a separate user-confirmed action. Actual package admission, consent, installed-disabled state, capability review/grants, fresh one-shot Run, Android plugin runtime execution, stop/revoke/recovery and owner-device acceptance remain unproven.

Milestone 1 continues without the removed Milestone 0 acceptance prerequisite; Milestone 0's formal acceptance state is unchanged. Do not dispatch signing or perform trust enrollment, merge, release, publication, deployment, installation or final owner acceptance without separate approval.

Authoritative execution record: [Issue #37](https://github.com/PeareMichael/Syntax/issues/37). Implementation: [PR #47](https://github.com/PeareMichael/Syntax/pull/47).

## Universal Diagnostics — exact-head Android CI completed (29 December 2026)

This addendum supersedes the pending Android status in the immediately preceding actual-plugin package-builder checkpoint. It records verification at the exact current Milestone 1 implementation head; it does not claim plugin installation or runtime execution.

- Branch: `feature/universal-diagnostics-minimal-plugin`.
- Exact head: `42432b637b446ec6fcb1577e9279d7f80a10dfbb`.
- Draft PR [#47](https://github.com/PeareMichael/Syntax/pull/47) remains open, draft and unmerged.
- Android workflow [#52439815130](https://github.com/PeareMichael/Syntax/actions/runs/52439815130) completed SUCCESS on this exact head. All job steps, including post-job cleanup, completed successfully.
- API 35 instrumentation: 48 tests, 0 failures, 0 errors, 0 skipped.
- JVM unit-test reports: 34 XML files, 452 tests, 0 failures, 0 errors, 0 skipped.
- Debug APK assembled and verified. Package metadata: `com.pearemichael.syntax`, version `0.2.8`; APK Signature Scheme v2 verification passed.
- CI artifact [`syntax-browser-debug-and-unit-tests`](https://github.com/PeareMichael/Syntax/actions/runs/52439815130/artifacts/18108804752), ID `18108804752`, contains 101 files including the debug APK, JVM test results and Android instrumentation reports. Artifact ZIP SHA-256: `1c6e413947d8ca26ceb08d26965c8ac2be7b8faa163ae524c7cdc5d74082d92f`. APK SHA-256: `7737971ccd6f23712b228285bf432ea91e828266255a7a92c0cc83e940e8fdeb`.
- The complete Android job log and downloaded artifact were inspected. The artifact is CI-only, not a phone update, plugin package, plugin runtime proof or owner-device acceptance.
- Exact-head plugin push run [#52439808693](https://github.com/PeareMichael/Syntax/actions/runs/52439808693) and PR plugin check [#52439815125](https://github.com/PeareMichael/Syntax/actions/runs/52439815125) also completed SUCCESS. The six package-builder tests include actual Universal Diagnostics source packaging and acceptance by the production `PluginStrictZipArchiveInspector`, using ephemeral test-only keys.

### Remaining Milestone 1 work and separate gates

The plugin remains a read-only protocol-v1 health-summary vertical slice using only `health.summary.read@1` and `ui.panel.present@1`. No Host API 1.1.0 migration or capability expansion is included.

Still unproven: real development package signing, publisher trust enrollment, package admission, explicit consent, installed-disabled state, capability review/grants, fresh one-shot Run, actual Android plugin runtime execution, stop/revoke/recovery and owner-device acceptance. Signing requires separate explicit approval and the verified existing secret; publisher trust enrollment is separately user-confirmed. Do not sign, enroll trust, merge, release, publish, deploy, install or perform final owner acceptance without the corresponding separate approval.

Milestone 1 continues without the removed Milestone 0 owner-acceptance prerequisite. Milestone 0 formal acceptance remains unchanged. This CI evidence does not satisfy the remaining plugin runtime or owner-device acceptance criteria.


## Universal Diagnostics — Android runtime architecture audit and terminal lifecycle regression (29 December 2026)

- Plugin implementation branch: `feature/universal-diagnostics-minimal-plugin`.
- Latest observed branch head during this record update: `302979e77a87ec13ef4a3b77e5a7d840ab90867b`. The branch advanced after the preceding documentation/test commits; the latest head was read back from PR #47 and its commit.
- Read back and traced the host integration path: `PluginRuntimeCompositionRoot.start` → `AndroidXPluginRuntime` → `PluginHostOperationBroker` → `PluginHostOperationRegistry`. The composition root requires a version-bound one-shot Run approval and current installed package state; the AndroidX adapter requires heap limit, termination, message-port and Promise-return features; the broker binds plugin identity to its authenticated session and re-authorizes operations; the registry supplies the structured health summary and host-owned panel.
- Updated `plugins/universal-diagnostics/README.md` with this architecture and an explicit distinction between Node VM/plugin contract tests, JVM broker tests and actual AndroidX runtime execution.
- Added a terminal lifecycle regression test to `plugins/universal-diagnostics/test/plugin.test.cjs`: stop before start and repeated starts after stop must issue no host operation. Read-back verified the new test is present.
- The current head also includes a separately added broker regression for impossible calendar dates and out-of-range UTC clock values; this is host contract validation, not Android plugin runtime execution.
- Plugin CI on intermediate head `9d82e60b3d117bd3946077e099822e01b3747a4a`, run [#52441987931](https://github.com/PeareMichael/Syntax/actions/runs/52441987931), was still running at last poll. On latest observed head `302979e77a87ec13ef4a3b77e5a7d840ab90867b`, plugin run [#52441993948](https://github.com/PeareMichael/Syntax/actions/runs/52441993948) had completed all test/validation steps successfully and was in post-job cleanup; Android run [#52441993981](https://github.com/PeareMichael/Syntax/actions/runs/52441993981) was queued. Do not claim final run conclusions until each workflow completes.
- Full end-to-end AndroidX plugin execution is not yet tested. The repo still needs a test-only installed-package/admission fixture capable of producing a verified entrypoint and one-shot Run approval, then executing the actual plugin source through the composition root on an emulator and asserting the host health/panel adapters. This fixture must preserve package trust and consent gates and must not use production signing material.
- No real package signing, publisher trust enrollment, merge, release, publication, deployment, installation or final owner acceptance was performed. The removed Milestone 0 owner-acceptance prerequisite is not reinstated.

Authoritative execution record: [Issue #37](https://github.com/PeareMichael/Syntax/issues/37). Implementation: [PR #47](https://github.com/PeareMichael/Syntax/pull/47).


## Universal Diagnostics — AndroidX isolated-runtime test added (29 December 2026)

This addendum supersedes the earlier statement that no AndroidX plugin execution test existed.

- Latest implementation head at this checkpoint: `c8c3c3dea91fafac35de20f879a1de58261a3218` on `feature/universal-diagnostics-minimal-plugin`.
- Added `app/src/androidTest/java/com/pearemichael/syntax/plugin/UniversalDiagnosticsRuntimeIntegrationTest.java`. It starts the actual Universal Diagnostics entrypoint through AndroidX JavaScriptEngine, dispatches `health.summary.read` and `ui.panel.present` through the host broker, checks the rendered panel content/bounds, and verifies orderly isolate shutdown.
- The Android instrumentation fixture uses in-memory test-only plugin metadata and permission grants with a permissive test package verifier. It exercises `AndroidXPluginRuntime` plus the host broker, but intentionally does not exercise `PluginRuntimeCompositionRoot`, production installed-package admission, publisher trust enrollment, or the composition root's one-shot Run authorizer. It is therefore Android isolate/runtime integration evidence, not full production admission proof.
- The source snapshot at `app/src/androidTest/assets/universal-diagnostics-main.js` was read back and confirmed byte-identical to `plugins/universal-diagnostics/plugin/main.js`. Added a Node regression test that enforces this parity so future plugin edits cannot silently leave the Android fixture stale.
- README now documents the Android isolated-runtime test and its explicit limitations.
- The exact-head Android CI run associated with the integration-test addition was queued/pending at the last poll; plugin CI was running. A later source-parity test commit was added at head `c8c3c3dea91fafac35de20f879a1de58261a3218`, for which workflow run IDs had not yet appeared in the commit-run listing. Do not claim current-head CI completion until a run tied to this exact SHA completes.
- The earlier Node plugin CI run [#52442054649](https://github.com/PeareMichael/Syntax/actions/runs/52442054649) completed SUCCESS on the pre-parity test head, and run [#52441987931](https://github.com/PeareMichael/Syntax/actions/runs/52441987931) completed SUCCESS on the earlier terminal-stop regression head. The latest Android runtime test has not yet been verified by completed exact-head CI.

No production signing, publisher trust enrolment, merge, release, publication, deployment, installation or final owner acceptance was performed. Milestone 1 continues without reinstating the removed Milestone 0 acceptance prerequisite.


## Universal Diagnostics — exact-head plugin CI passed; Android CI pending (29 December 2026)

- Exact implementation head: `c8c3c3dea91fafac35de20f879a1de58261a3218`.
- Exact-head plugin push run [#52442098942](https://github.com/PeareMichael/Syntax/actions/runs/52442098942) and PR check [#52442103048](https://github.com/PeareMichael/Syntax/actions/runs/52442103048) both completed SUCCESS. Full PR job log and step list were inspected.
- Six plugin JavaScript tests passed, including terminal stop and byte-for-byte parity between the Android instrumentation asset and the packaged plugin entrypoint.
- Contract/schema/fixture validation passed. All six package-builder tests passed, including actual plugin source packaging and acceptance by the production strict ZIP inspector with ephemeral test-only keys.
- Exact-head Android workflow [#52442103015](https://github.com/PeareMichael/Syntax/actions/runs/52442103015) was still pending/queued at last poll. It is the run that must execute `UniversalDiagnosticsRuntimeIntegrationTest`; no result is claimed yet.
- AndroidX integration test is implemented but only the completed API 35 run can establish that the emulator actually executed it. The test exercises the AndroidX runtime and broker using test-only in-memory trust/grant fixtures. It does not cover the production composition root, installed-package admission or one-shot Run authorizer.
- Earlier canceled runs were superseded by the exact-head runs above; no canceled run is treated as successful evidence.

No signing, publisher trust enrollment, merge, release, publication, deployment, installation or final owner acceptance was performed. Milestone 1 continues without reinstating the removed Milestone 0 acceptance prerequisite.

## Universal Diagnostics — broker timestamp hardening and exact-head CI checkpoint (29 December 2026)

- Implementation branch: `feature/universal-diagnostics-minimal-plugin`.
- Exact observed implementation head: `c8c3c3dea91fafac35de20f879a1de58261a3218`.
- Hardened `PluginHostOperationBroker` health-summary validation so UTC timestamps must be calendar/time-valid, not merely regex-shaped. Added JVM regression assertions for an impossible date and out-of-range clock fields.
- Added API 35 instrumentation `UniversalDiagnosticsRuntimeIntegrationTest`: executes the actual Universal Diagnostics source through AndroidX JavaScriptEngine and the host broker, checks the health-summary → host-panel round trip and orderly isolate shutdown. Its test-only in-memory fixture intentionally bypasses production package admission, publisher trust and the composition root's one-shot Run authorizer.
- The Android test asset was read-back verified byte-identical to the packaged plugin entrypoint; a Node regression test enforces parity.
- Exact-head plugin push run [#52442098942](https://github.com/PeareMichael/Syntax/actions/runs/52442098942) and PR check [#52442103048](https://github.com/PeareMichael/Syntax/actions/runs/52442103048) completed SUCCESS. The PR log confirms six JavaScript tests, contract/schema validation and six package-builder tests passed, including actual plugin packaging and production strict ZIP parser acceptance using ephemeral test-only keys.
- Exact-head Android workflow [#52442103015](https://github.com/PeareMichael/Syntax/actions/runs/52442103015) remains pending/queued with no job assigned at this checkpoint. It must complete and its logs/artifacts be inspected before claiming the AndroidX runtime integration or JVM broker regression passed.
- PR #47 remains open, draft and unmerged. Issue #37 has the matching execution comment. No real signing, publisher trust enrollment, merge, release, publication, deployment, installation or final owner acceptance occurred. Milestone 1 continues without reinstating the removed Milestone 0 owner-acceptance prerequisite.

## Universal Diagnostics — Android CI emulator retry checkpoint (29 December 2026)

- Implementation branch remains `feature/universal-diagnostics-minimal-plugin` at exact head `c8c3c3dea91fafac35de20f879a1de58261a3218`.
- Exact-head plugin push run [#52442098942](https://github.com/PeareMichael/Syntax/actions/runs/52442098942) and PR check [#52442103048](https://github.com/PeareMichael/Syntax/actions/runs/52442103048) are SUCCESS; inspected PR log confirms 6/6 JavaScript tests, contract/schema validation and 6/6 package-builder tests.
- Android run [#52442103015](https://github.com/PeareMichael/Syntax/actions/runs/52442103015) first attempt failed before build/test execution because the clean API 35 emulator remained `adb device unauthorized` and was not available within 120 seconds. Gradle, JVM and instrumentation steps were skipped; no APK or report artifact was created.
- Retried the failed Android job without changing source. At this checkpoint the retry is still in progress at pinned SDK installation; emulator boot and instrumentation have not yet started. The AndroidX integration test and broker JVM regression remain unverified by CI.
- PR #47's latest CI section and Issue #37's latest comment record the failure and retry status. PR remains open, draft and unmerged.
- No production signing, publisher trust enrolment, merge, release, publication, deployment, installation or final owner acceptance occurred. The removed Milestone 0 owner-acceptance prerequisite remains removed.

## Owner-directed next milestone — SYNTAX Baseline and Master Standards (29 December 2026)

The owner has selected **Baseline and Master Standards** as the next SYNTAX milestone. The remaining master plan must be reviewed and rearranged around this milestone rather than continuing to treat the previously listed sequence as fixed.

### Milestone purpose

Establish a truthful, evidence-backed baseline for the current SYNTAX product and create the authoritative reusable master standards/templates that will govern subsequent updates, plugins and platform work.

### Required work order

1. **Baseline audit:** inspect the current repository and exact main/active branch heads; inventory implemented production paths, contracts, capability catalogue, plugin packaging/trust, runtime, browser, update system, tests, release state and known limitations. Separate verified CI evidence, source-only evidence, owner-device reports, estimates and unverified claims.
2. **Baseline definition:** document the actual current application, browser, host API, capability catalogue, package format, plugin/runtime and update baselines. Preserve historical accepted baselines and identify any proposed promotion or compatibility change as a separate decision.
3. **Master standards:** define common requirements for architecture, scope, compatibility, versioning, security and trust, permissions, lifecycle, privacy, testing, acceptance evidence, update/release delivery, rollback/recovery, documentation and approval boundaries.
4. **Master templates:** create reusable, practical templates for product/update work and plugin work, including implementation plans, checklists, test matrices, evidence records and completion reports.
5. **Validation:** test the standards and templates against the existing PMS and Universal Diagnostics work, recording gaps rather than retroactively claiming either workstream meets a standard it has not been tested against.
6. **Remaining-plan reorganisation:** audit every remaining roadmap item and issue; classify as required foundation, dependency, feature, deferred, duplicate, superseded or owner-gated; then publish a dependency-ordered sequence with clear exit criteria and no duplicated work.
7. **Read-back and adoption:** verify the resulting baseline, standards, templates and reordered roadmap from the repository. Use the accepted templates for subsequent milestones.

### Exit criteria

- [ ] Evidence-backed current-state baseline and explicit known limitations.
- [ ] Historical baseline and release decisions preserved; no silent baseline promotion.
- [ ] Master standards are complete, internally consistent and security/approval aware.
- [ ] Reusable Master Update and Master Plugin templates are complete.
- [ ] Templates validated against existing PMS and Universal Diagnostics evidence.
- [ ] All remaining work is reconciled and reordered by dependency, priority and acceptance criteria.
- [ ] Roadmap and Issue #37 agree and have been read-back verified.

### Sequencing and governance

This owner-directed milestone supersedes the earlier placement of the baseline/template work as a late Stage 3 activity. It is now the next planned milestone. Existing PMS and Universal Diagnostics implementation/evidence remain separately tracked: this sequencing decision does not mark either workstream accepted, complete, cancelled or merged. Do not discard useful in-flight work or duplicate it; capture its current state in the baseline audit and make an explicit disposition in the reordered plan.

No merge, production signing, trust enrollment, release, publication, deployment, installation or final owner acceptance is authorised by this sequencing decision. Existing separate approval gates remain in force. The removed Milestone 0 acceptance prerequisite for starting Universal Diagnostics must not be reinstated.


## PMS Milestone 1 — exact-head API 35 result and fixture correction (29 December 2026)

- PR #48 exact-head Android workflow [#52588283295](https://github.com/PeareMichael/Syntax/actions/runs/52588283295) completed its Gradle step with failure. The job log and uploaded artifact [18173223929](https://github.com/PeareMichael/Syntax/actions/runs/52588283295/artifacts/18173223929) were inspected.
- Artifact SHA-256: `48bc35410ba78b06e303bad081a58c0ddbf4c06090169d214f85e714b100d3c5`.
- JVM report aggregation: **404 tests, 0 failures, 0 errors, 0 skipped**.
- API 35 Android instrumentation report: **49 tests, 1 failure, 0 errors, 0 skipped**. The 48 other instrumentation tests passed. The failing test was `PluginRuntimeCompositionRootTest.verifiedInstalledPackageRequiresFreshRunAndUsesProductionBroker`; its fixture passed a cache path whose absolute and canonical forms differed to `LocalPluginInstallConsentStore`, which correctly rejected the non-canonical consent directory. This was a test-fixture path defect, not evidence of a production consent-store defect or a passing composition-root test.
- The debug APK was present in the artifact, but the workflow's post-Gradle APK verification step was skipped after Gradle failed. Do not treat artifact presence as a verified APK-signature result.
- Minimal test-only correction committed as `b0480da470d9449063a2646d008def5714eafc06`: the fixture now derives its temporary root from `context.getCacheDir().getCanonicalFile()`. The production consent-store canonical-path validation was not weakened or changed.
- The changed test file was read back from the PR branch; its blob SHA is `d6f7221b62a5dc3b85ab433913f69b82dcc1bfdb`. PR #48 remains draft/open/unmerged and its current head is `b0480da470d9449063a2646d008def5714eafc06`.
- Exact-head source-validation run [#52588283339](https://github.com/PeareMichael/Syntax/actions/runs/52588283339) passed on the predecessor `5e988a91b0adf67f8fc396b14962d3cde5c2f5f9`; it is not evidence for the new fixture correction. No subsequent Android or source-validation run was returned for `b0480da470d9449063a2646d008def5714eafc06` at this read-back. Re-run validation on the corrected head before claiming closure.
- Owner-only boundaries remain unchanged: no merge, production signing, real publisher enrollment, release, publication, deployment, installation, owner-device acceptance or final milestone acceptance is authorised or claimed.


## PMS Milestone 1 — corrected-head CI rerun checkpoint (29 December 2026)

- The canonical-path fixture correction is committed and read-back verified at PR #48 head `b0480da470d9449063a2646d008def5714eafc06`.
- Exact corrected-head source validation [#52589240682](https://github.com/PeareMichael/Syntax/actions/runs/52589240682) completed **SUCCESS**. Its log confirms the release-pipeline validator, Android CI validator, workflow YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and validator compilation all passed.
- Exact corrected-head API 35 Android run [#52589240683](https://github.com/PeareMichael/Syntax/actions/runs/52589240683) is running. At this checkpoint SDK/API 35 components are installed successfully; the clean API 35 emulator boot step is active. JVM and instrumentation results are not yet available.
- The Android run is tied to the corrected PR #48 head. Keep PR #48 draft/open/unmerged. Do not infer success from the source-validation workflow or from the prior run's artifact.
- Owner-only boundaries remain unchanged.


## PMS Milestone 1 — current PR #48 head rerun (29 December 2026)

- Current PR #48 branch head: `fe99d9b06bc2ccd22f0fbfb9a79058546661096f`. It contains the same one-line canonical-cache-root correction as predecessor commit `b0480da470d9449063a2646d008def5714eafc06`; comparison confirms only the Android instrumentation test file differs between those two commits.
- Exact-head source-validation run [#52589426115](https://github.com/PeareMichael/Syntax/actions/runs/52589426115) completed successfully on `fe99d9b06bc2ccd22f0fbfb9a79058546661096f`.
- Exact-head API 35 Android run [#52589426212](https://github.com/PeareMichael/Syntax/actions/runs/52589426212) is in progress on that same head. The job has started and is installing pinned Android SDK/API 35 emulator components; no JVM or instrumentation result is available yet.
- The preceding API 35 run [#52589240683] on `b0480da...` was cancelled during emulator boot when the branch advanced to the current head; it executed no Gradle tests and is not counted as a result.
- PR #48 remains draft/open/unmerged. Do not merge, sign, publish, deploy, install, enroll a real publisher or claim owner acceptance.


## PMS Milestone 1 — runtime feature-gate finding and next exact-head test (29 December 2026)

- API 35 run [#52589426212](https://github.com/PeareMichael/Syntax/actions/runs/52589426212) completed on `fe99d9b06bc2ccd22f0fbfb9a79058546661096f`. Its artifact [18172518941](https://github.com/PeareMichael/Syntax/actions/runs/52589426212/artifacts/18172518941) reports 404/404 JVM tests passed and 48/49 Android instrumentation tests passed, zero skipped. The failing composition-root test reached the production runtime start and was correctly rejected by `AndroidXPluginRuntime` because the API 35 emulator's WebView JavaScriptSandbox lacked one or more mandatory features (heap limit, isolate termination, message ports or promise return). This is a provider-capability limitation, not evidence of a crypto or consent-store regression. The existing feature-gate instrumentation test passed and confirms fail-closed admission.
- The emulator diagnostics in the test artifact show WebView provider `com.google.android.webview`, version `124.0.6367.219`. The full production broker/entrypoint execution path therefore remains unproven on this emulator.
- Test-only correction committed as `de455dde8902b5a08fdb960bc152adc8ef9b1743`: the composition-root test now probes the same four mandatory sandbox features and asserts that the production composition root rejects startup when they are unavailable; when all are available, it continues to exercise the real broker path. It does not weaken production admission or change the runtime feature requirements. The test name was updated to describe the feature-gate behaviour.
- The changed test file was read back from the current PR branch at blob SHA `9229747ad54e8de1a2a5bee6fb933893b8b8053a`. Current PR #48 head is `de455dde8902b5a08fdb960bc152adc8ef9b1743`.
- Exact-head source validation [#52590424438](https://github.com/PeareMichael/Syntax/actions/runs/52590424438) and API 35 Android run [#52590424411](https://github.com/PeareMichael/Syntax/actions/runs/52590424411) are in progress on the corrected head. The Android run has started; its final test and APK results are pending.
- The previous run's APK artifact was uploaded but APK metadata/signature verification was skipped after the instrumentation failure. No APK signature pass is claimed.
- PR #48 remains draft/open/unmerged. All owner-only gates remain unchanged.


## PMS Milestone 1 — runtime feature identifier correction (29 December 2026)

- A further source audit found a production feature-gate mapping defect: `AndroidXPluginRuntime` passed AndroidX JavaScriptSandbox feature-name strings directly into `PluginRuntimeFeatureGate`, whose contract uses SYNTAX-owned identifiers. The two identifier sets are not interchangeable. This made the host gate reject the reported feature set instead of mapping each supported AndroidX feature to its corresponding SYNTAX gate identifier.
- Production correction is commit `034ca0a271f310160db2bcbf7d9eebfc70fb925d`: map each AndroidX feature constant to `PluginRuntimeFeatureGate.HEAP`, `TERMINATION`, `MESSAGE_PORTS` or `PROMISE_RETURN`; preserve fail-closed rejection and report exact missing internal feature identifiers. No required feature was removed or weakened.
- The composition-root fixture and `PluginJavaScriptSandboxCapabilityTest` were both updated to use the same explicit mapping, in commits `261350927f0ff7e50009c699ed81d6ac69ccb6d3` and `2ddf1e739f387d7028b64bb5a272559c8acda782`. Read-back verified the current test blob SHAs `88bf0e8ab7d7a2b93d25f8144a14f5d45deff9ad` and `709011328372b56a547ccc3c4bf7bb60cf28e666` respectively before the latest branch-head check.
- The earlier description that the API 35 emulator definitely lacked mandatory features is superseded: the prior test used a mismatched feature-gate mapping, so it did not establish the actual provider feature set. The current exact-head test now distinguishes available features from missing ones and verifies either the full production broker path (if all features are present) or fail-closed rejection (if any are absent).
- Current PR #48 head: `2ddf1e739f387d7028b64bb5a272559c8acda782`. Exact-head source validation [#52591045561](https://github.com/PeareMichael/Syntax/actions/runs/52591045561) and API 35 Android run [#52591045772](https://github.com/PeareMichael/Syntax/actions/runs/52591045772) are in progress. The predecessor API 35 run [#52590936260] was cancelled when the branch advanced; no results from that run are counted.
- PR #48 remains draft/open/unmerged. No merge, production signing, real publisher enrollment, release, publication, deployment, installation or owner-device acceptance is authorised or claimed.


## PMS Milestone 1 — exact-head API 35 CI closeout and remaining provider gate (29 December 2026)

- Current PR #48 head: `aed803a4eb35d22cef2f60d5dbaba147e3038fb6`; PR #48 remains draft/open/unmerged.
- Exact-head source validation [#52594826386](https://github.com/PeareMichael/Syntax/actions/runs/52594826386) completed successfully. It validates the Android CI workflow, pinned actions, Bash/ShellCheck and custom validator.
- Exact-head API 35 Android workflow [#52594826505](https://github.com/PeareMichael/Syntax/actions/runs/52594826505) completed successfully. Read-back confirms **404 JVM tests (0 failures, 0 errors, 0 skipped)** and **49 Android instrumentation tests (0 failures, 0 errors, 0 skipped)**. The instrumentation verifier passed.
- The workflow's APK metadata/package identity and debug-signature verification step passed. Artifact [18175562754](https://github.com/PeareMichael/Syntax/actions/runs/52594826505/artifacts/18175562754) was downloaded and inspected; it contains the debug APK, JVM XML reports, API 35 instrumentation XML, device metadata and per-test logcat. This is a CI artifact only; no APK was installed on an owner device.
- The production composition-root test passed its API 35 feature-gate branch. The test exercised ephemeral Ed25519 package signing/verification, isolated test publisher trust, exact consent, capability grants, installed-package verification and one-shot Run denial/approval. The runtime did not start because the pinned API 35 WebView provider `com.google.android.webview 124.0.6367.219` lacks `JS_FEATURE_MESSAGE_PORTS`; the production composition root rejected startup and left no runtime active. This is a successful fail-closed test, **not** a successful plugin runtime/broker execution.
- An additional API 36 probe on WebView `133.0.6943.137` also lacked `JS_FEATURE_MESSAGE_PORTS`. API 37 system-image packages were not available from the configured SDK repository. CI therefore remains on the pinned API 35 image and does not weaken the required runtime feature set to force a pass.
- Production Ed25519 provider mapping was corrected to translate AndroidX feature identifiers into SYNTAX gate identifiers; all mandatory features remain enforced. Exact-head source validation and Android tests passed on the resulting code.
- **Remaining engineering/device gate:** obtain an Android WebView provider that supports all mandatory JavaScriptSandbox features and exercise the actual plugin entrypoint, runtime and host broker. The owner-device runbook now requires this preflight and explicitly classifies unsupported providers as blocked, not passed.
- No real publisher trust enrollment, production signing, merge, release, publication, deployment, installation or owner-device acceptance is claimed. Milestone 1 remains active pending the actual supported-provider runtime path and separate owner acceptance.


## PMS Milestone 1 — WebView provider blocker refinement (29 December 2026)

The API 35 provider `124.0.6367.219` and API 36 provider `133.0.6943.137` used in CI predate Chromium's 9 October 2025 upstream implementation of JavaScript Sandbox message-port messaging ([Chromium change](https://chromium.googlesource.com/chromium/src/+/af2856ab41d8ac5994e78eedcbe2bbc710da440a)). AndroidX confirms that sandbox feature availability comes from the installed WebView provider and must be probed at runtime ([API reference](https://developer.android.com/reference/androidx/javascriptengine/JavaScriptSandbox)). Google's official System Services Release Notes list WebView v160 rolling out from 9 December 2026 ([release notes](https://support.google.com/product-documentation/answer/14343500?hl=en)); this is the current candidate to test on a disposable API 35 Google Play emulator, not a proven feature-support result. Execute the existing production composition-root instrumentation path and accept the provider only if the runtime feature probe confirms all mandatory features. Do not weaken the four-feature gate or claim broker execution from a fail-closed result. PR #48 stays draft/open/unmerged; owner-only actions remain separately gated. See [PMS end-to-end acceptance evidence](PMS_END_TO_END_ACCEPTANCE.md).


## PMS Milestone 1 — WebView 160 CI experiment underway (29 December 2026)

PR #48 now attempts to obtain official Android WebView v160 through the Play Store on the disposable API 35 Google Play emulator before the PMS instrumentation suite. The updater targets only `emulator-5554`, refuses sideloading and requires active-provider diagnostics to confirm v160. Exact-head source validation [#52597877555](https://github.com/PeareMichael/Syntax/actions/runs/52597877555) passed on `cfc808b9be37a7beec0864c7f72b81062e288845`. API 35 run [#52597877497](https://github.com/PeareMichael/Syntax/actions/runs/52597877497) has passed emulator boot and is currently in the Play Store update step; feature probes and instrumentation have not run yet. Preserve all four mandatory sandbox features. A fail-closed result is not successful broker execution. See `PMS_END_TO_END_ACCEPTANCE.md` for exact scope and current evidence. PR #48 remains draft/open/unmerged and all owner-only gates remain unchanged.


## PMS Milestone 1 — WebView 160 Play Store attempt blocked (29 December 2026)

The official Play Store update attempt on disposable API 35 workflow [#52597877497](https://github.com/PeareMichael/Syntax/actions/runs/52597877497) completed but did not update the installed provider: `com.google.android.webview 124.0.6367.219` remained installed after 360 seconds. The helper did not sideload an APK. The downloaded artifact [18178690089](https://github.com/PeareMichael/Syntax/actions/runs/52597877497/artifacts/18178690089) contains only the updater summary; provider diagnostics and all Gradle/JVM/instrumentation steps were skipped. This is not a WebView 160 capability result: the four required JavaScriptSandbox features and production entrypoint/broker path remain untested in this attempt. Diagnose official Play Store availability/update behaviour on disposable infrastructure only; do not weaken the feature gate or use an owner device. Keep PR #48 draft/open/unmerged and all owner-only gates intact. Detailed evidence is in `PMS_END_TO_END_ACCEPTANCE.md`.


## PMS Milestone 1 — WebView update diagnostics and official alternatives (29 December 2026)

The original official Play Store attempt failed to update the disposable API 35 emulator beyond WebView 124.0.6367.219; its artifact did not preserve enough UI state to identify the cause. The updater and CI now capture privacy-filtered, allowlisted Play Store action-label counts, package/activity identifiers, package versions, network INTERNET/VALIDATED state and exact clickable Update-control counts. Raw UI text, screenshots and account data are not retained. It targets only emulator-5554, taps only an exact accessible Update control once, and never sideloads.

Official Google release notes list WebView v160 on 9 December 2026. Official Chromium guidance documents stable, Beta, Dev and Canary Play Store channels; Beta requires tester opt-in, while Dev/Canary are separate packages and require provider selection. Pre-release channels are possible official test routes, but are not a substitute for proving the required capabilities on the intended provider. No account sign-in or channel opt-in is performed automatically.

Evidence:
- Source validation passed on PR #48 head b7174ce6e0e9973e939dd2680c2fe93da9f10955: [run #52600941665](https://github.com/PeareMichael/Syntax/actions/runs/52600941665).
- Independent exact-head JVM run #52600936964 completed SUCCESS on b7174ce6e0e9973e939dd2680c2fe93da9f10955: 404 JVM tests, 0 failures/errors/skips, and instrumentation-source compilation passed. Artifact [18178787772](https://github.com/PeareMichael/Syntax/actions/runs/52600936964/artifacts/18178787772) was downloaded and inspected.
- API 35 diagnostic rerun #52600936953 is in progress. The four mandatory JavaScriptSandbox feature gates remain unchanged; no runtime/broker success is claimed until all are verified.

PR #48 remains draft/open/unmerged. Owner-device acceptance, production signing, publisher enrollment, merge, release, publication, deployment and final acceptance remain separate owner gates.


## PMS Milestone 1 — exact-head JVM/source verification (29 December 2026)

At PR #48 head `b7174ce6e0e9973e939dd2680c2fe93da9f10955`, source validation [#52600941665](https://github.com/PeareMichael/Syntax/actions/runs/52600941665) passed, and independent JVM/instrumentation-source workflow [#52600936964](https://github.com/PeareMichael/Syntax/actions/runs/52600936964) passed: 404 tests, 33 suites, zero failures/errors/skips, with instrumentation Java sources compiled. Inspected artifact [18178787772](https://github.com/PeareMichael/Syntax/actions/runs/52600936964/artifacts/18178787772), SHA-256 `8c9b8796a44064ca024b461314cf3db1d27ef45b6be8f4cb92a6d26df3797705`. API 35 emulator run [#52600936953](https://github.com/PeareMichael/Syntax/actions/runs/52600936953) remains at emulator boot; no fresh provider update, feature probe or production runtime result is claimed yet. Full acceptance details are in `PMS_END_TO_END_ACCEPTANCE.md`.


## PMS Milestone 1 — diagnosed Play Store sign-in blocker (29 December 2026)

The improved disposable API 35 diagnostics [#52600936953](https://github.com/PeareMichael/Syntax/actions/runs/52600936953) show the Play Store foregrounded with a generic sign-in prompt, zero exact clickable Update controls, and the stable WebView provider still at 124.0.6367.219. Its artifact [18177578800](https://github.com/PeareMichael/Syntax/actions/runs/52600936953/artifacts/18177578800) was inspected. The immediate blocker is that this clean emulator has no signed-in Google Play account. No credentials or account sign-in are available or authorised for unattended use; therefore neither Stable nor the official Beta/Dev/Canary Play Store delivery routes can be used here without an authorised signed-in disposable environment.

The network diagnostic parser was also corrected to match Android's NetworkCapabilities output rather than assuming a line prefix. The updater now fails fast on the sign-in prompt, preserves privacy-filtered diagnostics, refuses arbitrary UI interaction and never sideloads. Current-head verification for helper/validator changes is running: source validation [#52602447764](https://github.com/PeareMichael/Syntax/actions/runs/52602447764), API 35 diagnostic run [#52602439007](https://github.com/PeareMichael/Syntax/actions/runs/52602439007), and independent JVM run [#52602438946](https://github.com/PeareMichael/Syntax/actions/runs/52602438946).

The four JavaScriptSandbox feature requirements and fail-closed runtime gate remain unchanged. PR #48 stays draft/open/unmerged; all owner-only acceptance, signing, merge, release, publication and deployment gates remain intact.


## PMS Milestone 1 — sign-in fail-fast helper validation (29 December 2026)

Current PR head 72c35bc5af9e2e81b5997dc368041effbcd7fdaa passed source validation [#52602447764](https://github.com/PeareMichael/Syntax/actions/runs/52602447764) and independent JVM/instrumentation-source validation [#52602438946](https://github.com/PeareMichael/Syntax/actions/runs/52602438946): 404 JVM tests, 0 failures/errors/skips, and instrumentation source compilation passed. Artifact [18180335366](https://github.com/PeareMichael/Syntax/actions/runs/52602438946/artifacts/18180335366) was inspected. The corrected API 35 fail-fast rerun [#52602439007](https://github.com/PeareMichael/Syntax/actions/runs/52602439007) is still booting its disposable emulator. The sign-in blocker remains; no account sign-in or credentials are used.


## PMS Milestone 1 — explicit sign-in event capture and exact-head checks (29 December 2026)

Current PR head 6c1425945a9ebbb84d33af6b188a370a6275fad2 passed source validation [#52602964791](https://github.com/PeareMichael/Syntax/actions/runs/52602964791) and independent JVM/instrumentation-source validation [#52602958548](https://github.com/PeareMichael/Syntax/actions/runs/52602958548): 404 JVM tests, 0 failures/errors/skips, instrumentation-source compilation passed. Artifact [18178423104](https://github.com/PeareMichael/Syntax/actions/runs/52602958548/artifacts/18178423104) was inspected. The previous API 35 fail-fast attempt confirmed internet connectivity and a Play Store sign-in requirement; the updater now preserves a dedicated sign-in event snapshot. Latest API 35 rerun [#52602964603](https://github.com/PeareMichael/Syntax/actions/runs/52602964603) remains in progress.


## PMS Milestone 1 — confirmed Play Store sign-in blocker (29 December 2026)

On current PR head 6c1425945a9ebbb84d33af6b188a370a6275fad2, API 35 run [#52602964603](https://github.com/PeareMichael/Syntax/actions/runs/52602964603) stopped after 18 seconds on the explicit Play Store sign-in prompt. Artifact [18180210386](https://github.com/PeareMichael/Syntax/actions/runs/52602964603/artifacts/18180210386) was inspected: sign_in_prompt_detected=true, sign_in=1, exact Update controls=0, INTERNET=true, VALIDATED=true, WebView 124.0.6367.219; Beta/Dev/Canary absent. No sign-in or credential entry was attempted. The fail-fast event snapshot is confirmed.

Source validation [#52602964791](https://github.com/PeareMichael/Syntax/actions/runs/52602964791) and independent JVM/instrumentation-source validation [#52602958548](https://github.com/PeareMichael/Syntax/actions/runs/52602958548) passed on this head: 404 JVM tests, zero failures/errors/skips, instrumentation sources compiled. Full provider-dependent tests remain blocked until an authorised signed-in disposable Play Store environment is available.


## PMS Milestone 1 — API 35 feature probe and fail-closed proof (29 December 2026)

Exact PR head b0c302d18761747ed0120f0b5dd871cd6ce7105d passed source validation [#52604711211](https://github.com/PeareMichael/Syntax/actions/runs/52604711211) and independent JVM validation [#52604706517](https://github.com/PeareMichael/Syntax/actions/runs/52604706517): 404 tests, 0 failures/errors/skips, instrumentation-source compilation passed. API 35 run [#52604711264](https://github.com/PeareMichael/Syntax/actions/runs/52604711264) passed 49/49 Android instrumentation tests, APK metadata and debug-signature checks. The final WebView 160 gate correctly failed because Play Store sign-in prevented provider update.

The feature probe on official WebView 124.0.6367.219 reports heap limit=true, isolate termination=true, message ports=false, promise return=true. The production composition-root test emitted RESULT=FAIL_CLOSED with missingFeatures=[JS_FEATURE_MESSAGE_PORTS] and runtimeActive=false. Therefore the ephemeral entrypoint and host broker were deliberately not executed. No successful broker round trip or runtime stop is claimed. Artifact [18180567656](https://github.com/PeareMichael/Syntax/actions/runs/52604711264/artifacts/18180567656) was inspected.

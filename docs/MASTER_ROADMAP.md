# SYNTAX — Master Product Roadmap

**Status:** Initial baseline — proposed for staged implementation  
**Product:** SYNTAX  
**Primary repository:** https://github.com/PeareMichael/Syntax  
**Default branch:** `main`  
**Visual theme:** Dark interface with restrained black-and-green accents  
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

The default SYNTAX theme is a **dark black-and-green theme**:

- Near-black / deep charcoal foundations.
- Restrained black-and-green as the primary accent for focus, selected states and key actions.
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
- Browser-consistent black-and-green-themed UI integration.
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
- Define shared black-and-green UI tokens and plugin UI integration.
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
- Apply the SYNTAX black-and-green theme consistently.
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

## Development secret verification closeout — 25 December 2026

The manual development-secret verification workflow completed successfully on 24 December 2026:
- Workflow run #3 / ID `51682328730`, branch `main`, head commit `a2048666622faca350bfbce7822745f835f12553`.
- Job `159760552258` completed with conclusion `success`.
- Redacted logs confirm all five configured development secrets were available; the Android PKCS12 keystore opened with its configured alias/password and contained a valid private-key entry; the Ed25519 PKCS#8 private key parsed and matched the recorded public key.
- The workflow did not build an APK, sign an APK/plugin, upload artifacts or publish a release.

This closes the development-secret presence/format verification priority only. It does not authorise any build or signing operation. The development Android certificate is not the production release identity, and the Ed25519 plugin key is not the RSA public key required by the browser update-manifest verifier. Production signing, browser update-manifest trust-anchor provisioning, APK builds/signing, publication, physical installation and merge approvals remain separate gates.


---

## 18. Consolidated execution plan — 28 December 2026

**Execution owner:** Device 1 only.  
**Device 2:** stopped; its branch and draft PR are preserved as review/evidence sources and must receive no further implementation commits.  
**Working base:** `device-1/personal-pms-browser-updater-followup-2026-12-27` (reviewed head `3a4cb72f77aacf62f4a851a43b54f21f250272fd`).  
**Default branch:** `main` remains untouched pending the explicit integration/release approvals below.

### 18.1 Consolidation decision and branch evidence

- Device 1 PR #27 remains draft/open/unmerged; head `3a4cb72f77aacf62f4a851a43b54f21f250272fd`. Its current base is `device-1/package-inventory-preflight-2026-12-26`, not `main`. Preserve that PR and its branch; do not assume it is a main-branch integration.
- Device 2 PR #30 remains draft/open/unmerged; latest API read-back head `a9258e96be03975d8d9c640e24b74775a3abbaae`. Its base is the Device 1 branch at the common ancestor checkpoint `7f8829b195a70118e632b445119d135b4aa9c6b8`.
- Live branch comparison: Device 2 is 93 commits ahead and 45 commits behind Device 1; common ancestor is `7f8829b195a70118e632b445119d135b4aa9c6b8`. This is a divergent history, not a fast-forward. Do not merge the complete Device 2 branch or rebase/force-push either preserved branch.
- The comparison identifies the Device 2 deliverable surface: source-derived U1 workflow (`.github/workflows/android-browser-personal-release.yml`), approval-gated U2 publisher (`.github/workflows/android-browser-release-publish.yml`), secret-free validation workflow, two Python validators, operator guide, and app version metadata.
- Both working branches were previously read back with package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`. The documented latest published release is v0.2.5 / code 7. Reconfirm source metadata and latest release before any signing or publication attempt.
- Device 2's documented static checks include U1/U2 structural validators, workflow YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation. These are static/secret-free checks, not a signed APK, device acceptance, or release rehearsal. Preserve their exact-head CI evidence; rerun on the consolidated Device 1 head before acceptance.
- Device 1's last documented Android/browser CI checkpoint passed 348 tests across 29 suites. Two later strict ZIP end-record regression tests were added after that run and require exact-head execution before claiming the current Device 1 source is fully green.

### 18.2 Contract and design boundaries retained

- Retain the owner-approved Option A production contract: plugin host `0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft`, and the existing package-acceptance profile.
- Do not import Device 2 Diagnostics API 1.1.0, the `diagnostics.report.present` method/capability, its report provider/persistence/UI, or its stricter package profile as production functionality. Diagnostics-specific production integration remains deferred pending a separate explicit contract decision.
- Continue only contract-independent Device 1 host hardening and acceptance work. Keep unknown methods/capabilities fail-closed.
- Preserve the approved compact neon-green browser toolbar without redesign.

### 18.3 Two deliverables — one Device 1 execution stream

**Deliverable A — Device 1 browser, plugin-host and updater candidate**
1. Continue from the preserved Device 1 branch and its reviewed Option A host boundary.
2. Finish source review and contract-independent host hardening; resolve only findings that fit the accepted API 1.0.0 contract.
3. Run exact-head JVM/unit and instrumentation-compilation CI, including the two pending strict ZIP tests; inspect failures and correct source/test defects.
4. Complete the existing physical-device acceptance checklist using actual device evidence. Do not claim sandbox/runtime acceptance without observed device capability and execution evidence. Plugin execution still requires separate explicit approval for the named synthetic test plugin.
5. Verify browser toolbar, PMS lifecycle, permission revocation, package integrity and updater behaviour against the current approved checklist.
6. Keep PR #27 draft until its acceptance evidence and integration target are correct.

**Deliverable B — automated signed-update bundle and approval-gated publisher**
1. Treat Device 2 PR #30 as a reviewed implementation/evidence source only; Device 1 owns the port and final acceptance.
2. Port the U1/U2 workflow and validator changes selectively onto the Device 1 branch. Do not merge the divergent Device 2 history wholesale. Reconcile the shared U1 workflow against the Device 1 source and preserve the accepted host/package contract.
3. Preserve U1's explicit false-by-default approval, main-ref execution guard, read-only default permissions, minimum signing-secret scope, exact source/version derivation, manifest signature verification, signer identity checks, artifact provenance and short-lived review artifact. U1 must not publish a Release.
4. Preserve U2's separate explicit approval, successful-main-U1-run provenance check, least-privilege write permission, exact source/tag binding, no-overwrite policy, digest-verified retry/recovery, prerelease rejection and final release asset read-back.
5. Preserve immutable action pins, actionlint, YAML parsing, embedded Bash syntax, ShellCheck and both secret-free structural validators. Rerun all checks against the consolidated exact commit.
6. Produce a verified, unsigned review candidate first. Any actual signing or publisher dispatch remains blocked until its dedicated approval and main-branch prerequisites are satisfied.

### 18.4 Matched acceptance and completion definition

Both deliverables must be tested against one consolidated source SHA. The final evidence record must identify the exact branch, commit SHA, workflow run URLs, test totals, failures/skips, artifact identity and device evidence. A successful static validator must not be described as a signed bundle or published update.

Completion requires:
- [ ] Device 1 host/browser/updater source and tests pass on the consolidated exact head.
- [ ] Device 2 U1/U2 implementation has been selectively ported and all secret-free validators/lint/syntax checks pass on that same head.
- [ ] Physical-device acceptance evidence is recorded, or each unexecuted item is explicitly marked blocked/not run.
- [ ] Both deliverables have separate operator instructions and rollback/recovery notes.
- [ ] A final matched Gate B report records exact evidence and outstanding limitations.

### 18.5 Approval and safety gates

- Device 2 remains stopped; preserve its branch and PR #30 as immutable review history.
- No merge, rebase, force-push, branch deletion, PR closure, or retarget is implied by this consolidation.
- Do not modify `main`, replace/disable the legacy main-branch release workflow, or dispatch U1/U2 until the consolidated source and workflows have passed review and the owner explicitly approves the main integration.
- Do not access signing secret values, create/replace signing keys, run a signed build, dispatch U1, dispatch U2, create/move tags, create or mutate GitHub Releases/assets, or deploy without the separate explicit approval required for that action.
- The existing main-branch legacy workflow is not a substitute for the new U1 pipeline and must not be dispatched.
- If a GitHub Actions workflow requires manual dispatch, provide the exact workflow URL, exact branch and all inputs with copy/paste-ready values and steps. Prefer verified automatic CI when available; never claim a run occurred unless its exact commit and result are read back.

**Immediate next action:** continue source-only review, then perform the read-only physical-device inventory on the designated Samsung Galaxy A14 (Android 15 previously identified; reverify live model/build, exact API and WebView). Do not infer installed-device facts. Keep signed-build and publication steps separately approval-gated.


### 18.6 Consolidation execution checkpoint — selectively ported and verified

- Selective port completed on Device 1; no Device 2 commits were merged or cherry-picked wholesale.
- Ported U1 source-derived signed review-bundle workflow, U2 separate approval-gated publisher, both secret-free Python validators, the YAML/actionlint/Bash/ShellCheck validation workflow, and the operator guide. The shared app metadata file was already identical on both branches: package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`.
- The Device 1 U1 workflow replacement removes the previous job-wide signing-secret exposure and uses the reviewed false-by-default explicit approval, `refs/heads/main` guard, read-only workflow permissions and step-scoped signing secrets. U2 keeps `contents: write` only in its approval-gated publish job.
- Each of the six ported files was read back from the Device 1 branch and its content exactly matched the reviewed Device 2 source blob. Device 2 branch/PR remain preserved and unchanged.
- Updated the release-pipeline validation workflow's push branch filter to the active Device 1 branch. This allowed the complete validator job to execute without merging anything into `main`.
- Exact consolidated source/test checkpoint: `337a4ad82f42a93fd2e9fb68b8ef6c299d993437`.
- Release-pipeline validation [52207788547](https://github.com/PeareMichael/Syntax/actions/runs/52207788547): **SUCCESS** on that exact checkpoint. Both validators, all three YAML parses, pinned actionlint v1.7.7, embedded Bash syntax checks, ShellCheck 0.9.0 and Python compilation passed.
- Android/JVM unit test workflow [52207788593](https://github.com/PeareMichael/Syntax/actions/runs/52207788593): **SUCCESS** on that exact checkpoint. Inspected artifact `18015137289` contains **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**. Both newly added strict ZIP EOCD cases (`strictInspectorRejectsBytesAfterEndRecord` and `strictInspectorRejectsTruncatedEndRecord`) are present in the JUnit XML. Instrumentation test sources compiled successfully.
- Plugin contract validation [52207788591](https://github.com/PeareMichael/Syntax/actions/runs/52207788591) was superseded/cancelled by the subsequent documentation-only branch-head update. The replacement exact-head run is tracked in section 18.7; do not count a queued run as passed.
- These CI checks did not assemble an APK, run an emulator or physical device, execute a plugin, access signing secrets, sign an APK, dispatch U1/U2, create a tag/release/asset, merge or deploy.
- Physical-device runtime/PMS acceptance remains outstanding and must be based on real device evidence. The prior signed v0.2.4 artifact is historical only; candidate source is now v0.2.6 / code 8.


### 18.7 Latest consolidated branch verification — 28 December 2026

- Current Device 1 branch/PR #27 head at this checkpoint: `4ee6f85e3b288a48f6970dcc50a150b2cdd96829`. The commit after the tested source checkpoint `337a4ad82f42a93fd2e9fb68b8ef6c299d993437` changes only this roadmap document; no production source or workflow code changed after the exact-head test run.
- Release-pipeline validation [52208043575](https://github.com/PeareMichael/Syntax/actions/runs/52208043575): **SUCCESS** on `4ee6f85e3b288a48f6970dcc50a150b2cdd96829`.
- Android/JVM unit tests [52208037779](https://github.com/PeareMichael/Syntax/actions/runs/52208037779): **SUCCESS** on the same branch head. Inspected artifact `18014627362` again confirms **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**, including both strict ZIP EOCD regressions. Instrumentation test sources compiled successfully; no APK was assembled.
- Plugin contract validation [52208037726](https://github.com/PeareMichael/Syntax/actions/runs/52208037726) remains queued with no job assigned as of this update. Previous successful Device 1 contract validation [52206496272](https://github.com/PeareMichael/Syntax/actions/runs/52206496272) is historical evidence on the earlier `3a4cb72f77aacf62f4a851a43b54f21f250272fd` head; it is not relabelled as an exact-current-head result.
- PR #27 remains draft/open/unmerged and still targets `device-1/package-inventory-preflight-2026-12-26`, not `main`. PR #30 remains draft/open/unmerged at `a9258e96be03975d8d9c640e24b74775a3abbaae`, explicitly marked stopped and retained for review history only.
- The default branch remains `main`; no main-branch file, branch ref, release, tag or asset was modified.
- Remaining hard blockers: real physical-device acceptance evidence; owner-approved main integration; separate explicit authorization for any signed U1 run; separate explicit authorization for U2 publication. No signing, secret access, release dispatch, merge, deployment or plugin execution has occurred.


### 18.8 Matched Gate B source/CI result — 28 December 2026

**Matched source revision:** `c53658fd861d6a0455c8296866fbea3b740c7088` (Device 1 branch and PR #27 head at this verification).

- [x] Device 1 Android/JVM unit tests: [52208256604](https://github.com/PeareMichael/Syntax/actions/runs/52208256604) **SUCCESS** on the matched revision. Inspected JUnit artifact `18015600894`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**. Both strict ZIP end-record regressions are present and passing.
- [x] Android instrumentation test sources compile on the matched revision. No emulator or physical device was used; no APK was assembled by this workflow.
- [x] Plugin contract validation: [52208256583](https://github.com/PeareMichael/Syntax/actions/runs/52208256583) **SUCCESS** on the matched revision, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- [x] U1/U2 release-pipeline validation: [52208261483](https://github.com/PeareMichael/Syntax/actions/runs/52208261483) **SUCCESS** on the matched revision, including both secret-free validators, YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation.
- [x] All selectively ported U1/U2 workflow, validator and operator-guide files were previously read back with exact content equality against the reviewed Device 2 branch source. The app version metadata is identical across both branches.
- [ ] Physical-device acceptance: not executed; requires actual designated-device evidence.
- [ ] Main-branch integration: not performed; PR #27 still targets the Device 1 package-inventory branch. `main` is untouched.
- [ ] Signed U1 review bundle: not built or dispatched; requires separate explicit approval and the reviewed pipeline/source to be integrated into `main`.
- [ ] U2 publication: not dispatched; requires separate explicit publication approval after a successful eligible U1 run from `main`.

**Gate B interpretation:** both code deliverables now share one reviewed Device 1 source revision and all available source-level CI/contract checks pass. This is a matched source/CI acceptance checkpoint, not final physical-device, signed-bundle or published-release acceptance. Keep those remaining gates open and explicit.


### 18.9 Acceptance documentation and release-asset reconciliation — 28 December 2026

- Read back the actual consolidated source metadata: package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`; latest published release remains v0.2.5 / code 7 per the reviewed release-pipeline baseline.
- Corrected `docs/PMS_RUNTIME_DEVICE_ACCEPTANCE.md` to identify 0.2.6 / code 8 as the expected source candidate while explicitly requiring installed package/version/signer details to be read from the actual designated device. No device identity or installed version is inferred.
- Corrected the superseded Goal 0 checklist's pointer to the current candidate metadata.
- Reconciled `docs/UPDATE_MANIFEST_SPEC.md` with the actual U1/U2 contract: release tag `v0.2.6`, manifest `syntax-update.json`, APK asset `syntax.apk`, and URL `https://github.com/PeareMichael/Syntax/releases/download/v0.2.6/syntax.apk`. Removed the stale version-specific APK filename from the manifest example and current-candidate note.
- Each changed document was read back from the Device 1 branch and checked against the exact intended content.
- This is documentation/contract reconciliation only. No production source, signing configuration, workflow permissions, secret values, release assets, tags or `main` were changed.
- Next safe work remains source-only review and exact-head validation. Physical-device inventory/runtime tests require the actual designated device and real evidence; plugin execution still requires a separate fresh explicit Run approval for each named synthetic test.


### 18.10 Live release baseline and operator-contract verification — 28 December 2026

- Read-only GitHub Releases API read-back confirms latest stable published release is `v0.2.5` (published 28 December 2026), with exactly three assets: `syntax.apk`, `syntax-update.json`, and `release-evidence.txt`. This corrects the earlier stale note that the Releases API was empty.
- The new consolidated source candidate remains `0.2.6` / versionCode `8`, strictly above the published release baseline. The actual U1 workflow emits the same generic APK filename `syntax.apk`; the manifest spec now matches it.
- Re-read the U1 and U2 workflows, both structural validators, app version metadata, updater manifest parser/checker/installer, and current release operator instructions. The existing approval guards remain intact: U1 is manual-dispatch only, false-by-default, main-only, read-only at token level, with signing secrets scoped to the specific steps that require them; U2 remains separately authorized, main-only and write-enabled only in its publish job.
- Latest documentation/source branch checkpoint before this record: `6ab9c424acd4081bdf820cf5da0c1d4e284c040c`. Release-pipeline validation [52209350394](https://github.com/PeareMichael/Syntax/actions/runs/52209350394) and plugin-contract validation [52209342219](https://github.com/PeareMichael/Syntax/actions/runs/52209342219) both **SUCCESS** on that exact checkpoint. Android/JVM workflow [52209342239](https://github.com/PeareMichael/Syntax/actions/runs/52209342239) remained pending with no job assigned because an older branch run was still occupying the workflow queue. The latest successful Android/JVM result remains [52208256604](https://github.com/PeareMichael/Syntax/actions/runs/52208256604): 350 tests / 29 suites / 0 failures / 0 errors / 0 skipped, including both strict ZIP EOCD regressions. A commit comparison from that tested source checkpoint `c53658fd861d6a0455c8296866fbea3b740c7088` to `6ab9c424acd4081bdf820cf5da0c1d4e284c040c` confirms only documentation files changed; no production source, test source, workflow or dependency changed. Therefore the 350-test result remains valid for the current code, while the exact-head workflow status is still reported as pending.
- No signing secrets were read, no APK was assembled/signed, no release/tag/asset was created or changed, and `main` remains untouched.


### 18.11 Designated physical acceptance target reconfirmed — 28 December 2026

- Current SYNTAX project context identifies Device 1 as the user's Samsung Galaxy A14, previously identified as running Android 15.
- The current acceptance plan now records this as the designated target, not as fresh live device evidence. Exact API level, current build fingerprint, WebView provider/version, installed SYNTAX package/version, signer fingerprint and AndroidX JavaScriptEngine feature support must still be captured from the device before any pass is recorded.
- The plan remains read-only for inventory and does not authorize building, signing, installing or running a plugin. Every synthetic plugin execution test still requires its own fresh, direct Run once approval.


### 18.12 Latest consolidated branch verification — 28 December 2026

- Device 1 branch and PR #27 head immediately before this record: `6ab9c424acd4081bdf820cf5da0c1d4e284c040c`.
- [x] Release-pipeline source validation [52209350394](https://github.com/PeareMichael/Syntax/actions/runs/52209350394): **SUCCESS** on that exact head. Both secret-free validators, YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation passed.
- [x] Plugin contract validation [52209342219](https://github.com/PeareMichael/Syntax/actions/runs/52209342219): **SUCCESS** on that exact head, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- [ ] Android/JVM exact-head workflow [52209342239](https://github.com/PeareMichael/Syntax/actions/runs/52209342239): queued/pending without a job assigned. The workflow queue still showed an older Device 1 run awaiting a runner. Do not describe this pending run as a pass.
- [x] Current code-source regression evidence remains [52208256604](https://github.com/PeareMichael/Syntax/actions/runs/52208256604) on `c53658fd861d6a0455c8296866fbea3b740c7088`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**, including both strict ZIP end-record cases; instrumentation test sources compiled. Compare confirms all later commits through `6ab9c424acd4081bdf820cf5da0c1d4e284c040c` were documentation-only, with no production/test/workflow/dependency changes.
- Latest master-plan and PMS acceptance docs are read back and aligned to source candidate 0.2.6 / code 8, the live latest published release v0.2.5 / code 7, the U1 `syntax.apk` asset name, and the designated Galaxy A14 / Android 15 target (live device details still unverified).
- Remaining work requiring physical device: read-only ADB inventory, sandbox feature probe, browser/PMS visual and lifecycle checks, and the per-test explicitly authorized synthetic-plugin execution matrix.
- Remaining approval gates: main integration; signed U1 run; U2 publication. None has been performed or authorized by this continuation.


### 18.13 Autonomous Device 1 continuation — exact-head matched CI complete — 28 December 2026

- Owner direction for this continuation: proceed autonomously through repository and GitHub CI work; do not ask the owner to use ADB, a computer, or technical commands. Physical-device checks remain pending until an authorised device-access path is available. Do not infer live device state or mark device-only tests passed.
- Exact current Device 1 branch and PR #27 head: `b07a848e93a64d7067fdbf7e5e4a3f0a3cbaf767`. PR #27 remains open, draft and unmerged, with base `device-1/package-inventory-preflight-2026-12-26`. Device 2 remains stopped.
- [x] Android/browser JVM unit tests [52209465115](https://github.com/PeareMichael/Syntax/actions/runs/52209465115): **SUCCESS** on the exact current head. Downloaded and inspected artifact `18015621766`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**. The report includes 29 suites, including browser updater, plugin capability/broker/lifecycle and strict ZIP inventory tests. Android instrumentation test sources compiled successfully. This workflow explicitly did not assemble an APK or use an emulator/device.
- [x] Plugin contract validation [52209465088](https://github.com/PeareMichael/Syntax/actions/runs/52209465088): **SUCCESS** on the exact current head.
- [x] U1/U2 release-pipeline source validation [52209473897](https://github.com/PeareMichael/Syntax/actions/runs/52209473897): **SUCCESS** on the exact current head.
- [x] All three current-head workflow run records were read back from GitHub and their `head_sha` matches the branch head above. Android/JVM job steps completed successfully, including wrapper checksum verification, JVM tests, instrumentation-source compilation and JUnit report upload.
- [ ] Physical-device acceptance remains pending/not run: live inventory, sandbox feature probe, browser/PMS visual and lifecycle checks, and any explicitly approved synthetic-plugin execution. No ADB/device commands are assigned to the owner as a manual task in this continuation. If no authorised remote/device bridge exists, keep these items blocked and continue all source/CI work that does not depend on them.
- [ ] Main integration remains unperformed and requires explicit owner approval. Signed U1 review-bundle dispatch/build remains separately approval-gated. U2 publication remains separately approval-gated and dependent on an eligible successful U1 run from `main`.
- No APK was assembled, signed or installed; no plugin was executed; no signing secret was accessed; no tag, release or asset was created or changed; `main` was not modified; no merge, deployment or publication occurred.
- **Matched Gate B source/CI status:** both deliverables' secret-free/source-level validation is green on one exact Device 1 head. This is not physical-device, signed-bundle, or published-release acceptance.


### 18.14 Exact latest-head CI report verified — 28 December 2026

- Current Device 1 branch/PR #27 head for this report: `84f928724244a31a6867bde5d7d5b1d1b5661c3b`.
- [x] Android/browser JVM unit tests [52209887015](https://github.com/PeareMichael/Syntax/actions/runs/52209887015): **SUCCESS** on the exact head. Inspected uploaded JUnit artifact `18015687075`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**. All 29 suite XML files were present. Instrumentation test sources compiled successfully. The workflow did not assemble an APK or use an emulator/physical device.
- [x] Plugin contract validation [52209887092](https://github.com/PeareMichael/Syntax/actions/runs/52209887092): **SUCCESS** on the exact head, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- [x] U1/U2 release-pipeline source validation [52209893328](https://github.com/PeareMichael/Syntax/actions/runs/52209893328): **SUCCESS** on the exact head, including secret-free validators, YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation.
- [x] The three workflow run records were read back and each reports the exact same head SHA above. Android/JVM artifact was downloaded and inspected rather than relying on the workflow summary alone.
- [ ] Physical-device acceptance remains pending/not run. No authorised device bridge was used; no live device inventory, installed package/signer verification, browser/PMS visual or lifecycle check, or plugin execution is claimed.
- [ ] Main integration, signed U1 build/dispatch and U2 publication remain separate approval gates. None was performed. No signing secrets were accessed, APK assembled/signed/installed, tag/release/asset changed, merge or deployment performed.
- **Matched Gate B source/CI status:** all three source-level workflows are green on the exact current Device 1 head; physical-device and approval-gated release stages remain open.


### 18.15 Exact-head matched Gate B verification — 28 December 2026

- Device 1 branch head tested: `31ba958fa41519154a394060017e1b895c655c08`.
- [x] Android/browser JVM unit tests [52210390513](https://github.com/PeareMichael/Syntax/actions/runs/52210390513): **SUCCESS**. Downloaded and inspected JUnit artifact `18014449623` (29 XML files): **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**. The focused suites include updater checks/manifest/installer policy, plugin capability enforcement, host-operation broker, lifecycle controller, package installation and strict ZIP inventory. Android instrumentation test sources compiled successfully. No APK was assembled; no emulator or physical device was used.
- [x] Plugin contract validation [52210390468](https://github.com/PeareMichael/Syntax/actions/runs/52210390468): **SUCCESS**. Draft 2020-12 schemas/fixtures/semantic rules and independent Ajv cross-check passed.
- [x] U1/U2 release-pipeline source validation [52210398166](https://github.com/PeareMichael/Syntax/actions/runs/52210398166): **SUCCESS**. Secret-free workflow validators, YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation passed.
- [x] All three run records report the same exact head SHA above. Android job step read-back confirms wrapper checksum, JVM tests, instrumentation-source compilation and JUnit report upload all succeeded.
- [x] Source-only review of the host operation broker, capability enforcer, AndroidX runtime adapter, browser updater/installer and current device-acceptance boundary was performed. No additional source edit was justified by this pass; retain the existing fail-closed contract and keep Diagnostics report/publisher functionality deferred and non-operational.
- [ ] Physical-device acceptance remains pending/not run. No live inventory, installed signer/version verification, sandbox feature probe, browser/PMS visual/lifecycle test or plugin execution is claimed.
- [ ] Main integration, signed U1 build/dispatch and U2 publication remain separate approval gates. None was performed. No signing secrets were accessed, APK assembled/signed/installed, plugin executed, tag/release/asset changed, merge or deployment performed.
- **Matched Gate B source/CI status:** all three source-level validation workflows pass on this exact Device 1 head. Device-only acceptance and separately approved integration/release stages remain open.


### 18.16 Exact documentation-head rerun and source-only review — 28 December 2026

- Exact Device 1 branch/PR #27 head: `c562e0662654c3d7823bb6b65a4ee1de36c0344f`. Compared with the preceding fully green source/test head `31ba958fa41519154a394060017e1b895c655c08`, this head changes only `docs/MASTER_ROADMAP.md` (one file, 13 additions, zero deletions); no production or test source changed.
- [x] Android/browser JVM tests [52210724397](https://github.com/PeareMichael/Syntax/actions/runs/52210724397): **SUCCESS**. Downloaded and inspected artifact `18015683618`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**. All 29 JUnit XML suites were present. Instrumentation test sources compiled. No APK assembly, emulator or device execution.
- [x] Plugin contract validation [52210724396](https://github.com/PeareMichael/Syntax/actions/runs/52210724396): **SUCCESS** on the exact head.
- [x] U1/U2 release-pipeline source validation [52210729935](https://github.com/PeareMichael/Syntax/actions/runs/52210729935): **SUCCESS** on the exact head.
- [x] Source-only review re-read the capability enforcer, host operation broker, AndroidX isolated runtime adapter/composition root, browser update checker, signed manifest verifier, APK digest/package/signer verifier, and lifecycle controls. Existing fail-closed boundaries, explicit one-shot plugin Run approval, session closure/cancellation, bounded isolate features/timeouts, strict trusted update endpoints, signed manifest verification, APK digest checks and installed-signer equality remain in place. No evidence-backed production/test source change was justified.
- [ ] Physical-device acceptance remains pending/not run: no live inventory, installed version/signer check, sandbox feature probe, browser/PMS visual/lifecycle check or device-side plugin test is claimed.
- [ ] Main integration, signed U1 dispatch/build and U2 publication remain separately approval-gated. None was performed. No protected secret was accessed, plugin executed, APK assembled/signed/installed, tag/release/asset changed, merge or deployment performed. Diagnostics report/publisher functionality remains deferred and non-operational.
- **Matched Gate B source/CI status:** all three source-level validation workflows pass on the exact current head; physical-device acceptance and separately approved integration/release stages remain open.


### 18.17 Exact-head autonomous continuation and live release baseline — 28 December 2026

- Device 1 branch and PR #27 head at the start of this continuation: `d23877be898d646e01fd4678d97aaadddfc9947f`. PR #27 remains open, draft and unmerged. No source or test changes were justified by the additional source-only audit.
- [x] Android/browser JVM workflow [52211289896](https://github.com/PeareMichael/Syntax/actions/runs/52211289896): **SUCCESS** on exact head `d23877be898d646e01fd4678d97aaadddfc9947f`. Inspected JUnit artifact `18015009075`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**; all 29 XML reports were present. Android instrumentation test sources compiled. No APK assembly, emulator or physical-device execution.
- [x] Plugin contract workflow [52211289928](https://github.com/PeareMichael/Syntax/actions/runs/52211289928): **SUCCESS** on the exact head, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- [x] U1/U2 release-pipeline validation [52211294695](https://github.com/PeareMichael/Syntax/actions/runs/52211294695): **SUCCESS** on the exact head; both secret-free validators, YAML parsing, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation passed.
- [x] Re-read the exact-head PR description, master roadmap, PMS device acceptance matrix, U1 signed-bundle workflow, U2 publisher workflow and both secret-free validators. Workflow authorization remains manual and explicit: U1 is restricted to the reviewed `main` workflow definition and requires `authorize_signed_build=true`; U2 is a separate `main`-only dispatch requiring a successful U1 run ID and `authorize_publication=true`. No dispatch was performed.
- [x] Read back the live latest stable GitHub Release: `v0.2.5`, published 28 December 2026, stable/non-draft, with exactly `syntax.apk`, `syntax-update.json` and `release-evidence.txt`. Its published updater candidate is versionCode 7; current Device 1 source metadata remains `0.2.6` / versionCode 8. The U1 workflow's canonical asset names and monotonic-version precondition are aligned with this baseline.
- [ ] Physical-device acceptance remains pending/not run. No authorised remote Android/ADB bridge is available in this development session; the designated Galaxy A14's current API/build, WebView, installed app/signer and sandbox feature support remain unverified. Device runtime and visual/lifecycle matrices remain unexecuted.
- [ ] Per-test synthetic plugin execution remains subject to fresh, direct approval for the exact test plugin. No plugin was executed.
- [ ] Signed U1 validation bundle for candidate 0.2.6 remains unbuilt. It requires a separate owner authorisation, the existing protected Android keystore and updater signing secrets; no secret values were accessed.
- [ ] U2 release publication and phone-side updater discovery/delivery remain unperformed and require a separate explicit publication authorisation after an eligible successful U1 run from `main`.
- No APK was assembled, signed or installed; no tag/release/asset was created or changed; `main` was not modified; no merge, deployment or publication occurred. Host API 1.0.0, capability catalogue 1.0.0-draft, plugin host 0.1.0-draft, existing package-acceptance profile and approved browser toolbar remain unchanged. Diagnostics report/publisher features remain deferred and non-operational.
- **Matched Gate B status:** source and CI acceptance is green on the exact current Device 1 head. This is not physical-device, signed-bundle, or published-update acceptance.


### 18.18 Release operator guide reconciliation and matched Gate B rerun — 28 December 2026

- Device 1 branch head tested: `52148cdfbebb0fa2337f910db77e958168445c60`. The only change since the prior recorded head was documentation: `docs/SYNTAX_AUTOMATED_RELEASE_OPERATOR_GUIDE.md` now accurately records that Device 2 is stopped, PR #27 targets the Device 1 package-inventory branch rather than `main`, and the complete approved Device 1 integration chain must reach `main` before the new U1/U2 workflows can be dispatched there. The stale dependency on Device 2 PR #30 was removed.
- [x] Android/browser JVM workflow [52212676891](https://github.com/PeareMichael/Syntax/actions/runs/52212676891): **SUCCESS** on exact head `52148cdfbebb0fa2337f910db77e958168445c60`. Downloaded and inspected artifact `18017206318`: **350 tests / 29 JUnit suites / 0 failures / 0 errors / 0 skipped**; all 29 XML files were present. Instrumentation test sources compiled successfully. No APK assembly, emulator or physical-device execution.
- [x] Plugin contract workflow [52212676850](https://github.com/PeareMichael/Syntax/actions/runs/52212676850): **SUCCESS** on the exact head, including independent Ajv validation.
- [x] U1/U2 release-pipeline source validation [52212682232](https://github.com/PeareMichael/Syntax/actions/runs/52212682232): **SUCCESS** on the exact head; both secret-free validators, YAML/actionlint, embedded Bash syntax, ShellCheck and Python compilation passed.
- [x] Confirmed `main` still contains only the legacy Goal 0 personal-release workflow; the new U1/U2 workflows are present on Device 1 PR #27 and are not yet available on `main`. The latest published stable release remains `v0.2.5` / versionCode 7; Device 1 candidate remains `0.2.6` / versionCode 8.
- [ ] Physical-device acceptance, per-test authorised synthetic-plugin execution, signed U1 bundle generation, U2 release publication and phone-side update delivery remain outstanding. These cannot be inferred from repository/CI evidence and retain their separate access/approval gates.
- PR #27 remains open, draft and unmerged. No production/test source changed. No protected secret was accessed, APK assembled/signed/installed, plugin executed, tag/release/asset changed, merge or deployment performed. Main remains untouched.
- **Matched Gate B status:** all three source-level workflows pass on this exact Device 1 head; documentation and operator prerequisites are reconciled, while physical-device and approval-gated release acceptance remain open.


### 18.19 Updater release-baseline documentation correction and exact-head Gate B rerun — 28 December 2026

- Exact Device 1 head: `cfd69fbbaa5d92031cc5346fccf77ba70f78c8b4`. Compared with `8f774e9fb10c20b4721ef95de560da26cf7aa0a4`, the only change is documentation: `docs/UPDATE_MANIFEST_SPEC.md` (one file, one status-paragraph correction). No production, test, workflow or validator source changed.
- Corrected the updater specification's stale opening status. Live GitHub Releases read-back confirms latest stable release `v0.2.5`, published 28 December 2026, non-draft/non-prerelease, with exactly `syntax.apk`, `syntax-update.json` and `release-evidence.txt`. GitHub reports SHA-256 asset digests for all three. The current Device 1 source candidate remains `0.2.6` / versionCode `8`; it is not signed or published.
- [x] Android/browser JVM workflow [52213120975](https://github.com/PeareMichael/Syntax/actions/runs/52213120975): **SUCCESS** on exact head. Downloaded and parsed artifact `18015644377`: **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**; all 29 JUnit XML reports were present. Android instrumentation test sources compiled. No APK assembly or emulator/device execution.
- [x] Plugin contract workflow [52213121061](https://github.com/PeareMichael/Syntax/actions/runs/52213121061): **SUCCESS** on exact head, including independent Ajv cross-check.
- [x] U1/U2 release-pipeline source validation [52213126290](https://github.com/PeareMichael/Syntax/actions/runs/52213126290): **SUCCESS** on exact head; secret-free U1/U2 validators, workflow YAML, pinned actionlint, embedded Bash syntax, ShellCheck and validator compilation passed. No signing or publication action was run.
- PR #27 remains open, draft and unmerged. Physical-device readiness/runtime acceptance, per-test explicit synthetic-plugin execution approvals, approved integration to `main`, signed U1 bundle generation, U2 publication and phone-side update verification remain open. No protected secret was accessed, plugin executed, APK assembled/signed/installed, tag/release/asset changed, merge or deployment performed.
- **Matched Gate B status:** all three source-level workflows are green on the exact current head; current release baseline and updater candidate are accurately documented. This is not physical-device, signed-candidate or published-update acceptance.


### 18.20 Unified development policy checkpoint and exact-head validation — 28 December 2026

- Current Device 1 branch/PR #27 head: `357605658522024a57f46b5f429c31a588d0d02c`. The two commits after the preceding implementation/documentation checkpoint `e53a96bba60399f3fbf6ee385a22d20f9d962fb4` change only `docs/DEVELOPMENT_RULES.md` and `docs/DEVELOPMENT_BUTTONS_AND_CODE_QUALITY.md`; comparison confirms no production or test source changed in those two commits.
- [x] Android/browser JVM workflow [52215100137](https://github.com/PeareMichael/Syntax/actions/runs/52215100137): **SUCCESS** on exact head `357605658522024a57f46b5f429c31a588d0d02c`. Downloaded and inspected artifact `18017457377`: **350 tests / 29 JUnit suites / 0 failures / 0 errors / 0 skipped**; all 29 XML reports were present. The workflow also passed the official Gradle Wrapper checksum and compiled Android instrumentation test sources. It ran JVM tests only: no APK assembly, emulator or physical-device execution.
- [x] Release-pipeline source validation [52215102733](https://github.com/PeareMichael/Syntax/actions/runs/52215102733): **SUCCESS** on the exact head.
- [ ] Plugin contract validation [52215100114](https://github.com/PeareMichael/Syntax/actions/runs/52215100114): pending at the latest status read; no jobs or artifacts were exposed. Do not count it as passed until completion is inspected.
- [x] Source-only review re-read the capability enforcer/session-close path, host operation broker/admission and cancellation path, permission transition gate, runtime lifecycle/start gate, AndroidX isolated runtime adapter and ZIP inventory preflight. No additional production or test change was justified by this review; preserve the current fail-closed boundaries rather than make speculative edits.
- PR #27 remains open, draft and unmerged. The accepted Option A contract remains unchanged: plugin host `0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft`, and the existing package-acceptance profile. Diagnostics-specific production functionality remains deferred.
- Physical-device acceptance, per-test explicit synthetic-plugin execution approval, signed U1 candidate generation, U2 publication, phone-side update delivery and approved integration to `main` remain outstanding. No protected secret was accessed; no plugin was executed; no APK was assembled, signed or installed; no merge, release, publication or deployment occurred.
- **Matched source/JVM status:** Android/JVM and release-pipeline validation are green on the exact head. Plugin contract validation is pending. This is not physical-device, signed-bundle or published-update acceptance.

---

## Ownership and completion-plan update — 28 December 2026

**This section supersedes earlier split Device 1 / Device 2 ownership notes wherever they conflict.**

### Single-owner decision
Device 1 is the sole development and production owner for both:
- Plugin/PMS host integration, secure package admission, trust, permissions, isolated runtime, broker, lifecycle, app UI and acceptance.
- Automated SYNTAX self-update delivery, including U1 signed validation bundles, U2 approval-gated release publication and phone-side update acceptance.

There is no separate Device 2 workstream. Former Device 2 U1/U2 responsibilities are consolidated into Device 1. Do not merge divergent Device 2 implementation history or treat it as an independent production dependency.

### Current tested source checkpoint
- Device 1 branch: `device-1/personal-pms-browser-updater-followup-2026-12-27`
- Latest source checkpoint before this plan update: `f86c9a0d93701d667141893011e2d75064675beb`.
- Android/JVM workflow [52216794628](https://github.com/PeareMichael/Syntax/actions/runs/52216794628): SUCCESS; inspected artifact [18016984540](https://github.com/PeareMichael/Syntax/actions/runs/52216794628) reports **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**.
- Instrumentation test-source compilation passed; this does not execute instrumentation tests, build an APK or run an emulator/device.
- Plugin contract validation [52216794626](https://github.com/PeareMichael/Syntax/actions/runs/52216794626): SUCCESS.
- U1/U2 release-pipeline source validation [52216797291](https://github.com/PeareMichael/Syntax/actions/runs/52216797291): SUCCESS.
- Source/CI success is not physical-device acceptance, signing, publication or delivery.

### Remaining plugin/PMS gates
- [ ] Finish source-level review of every real PMS user action and confirm UI states are backed by package/trust/runtime state, not metadata flags.
- [ ] Close any remaining evidence-backed lifecycle, recovery and atomic update/rollback gaps; add and pass regression tests.
- [ ] Integrate the reviewed Device 1 chain to `main` only through the separately approved PR chain. PR #27 is draft/open/unmerged and currently targets `device-1/package-inventory-preflight-2026-12-26`, not `main`.
- [ ] Obtain separate approval for a validation APK build/signing run; verify existing secrets are configured without reading/exposing values. No signing key generation, rotation or custody change.
- [ ] On the designated Samsung Galaxy A14, capture live device/API/WebView identity and probe all required JavaScriptSandbox capabilities; missing capabilities must block runtime admission.
- [ ] Execute hostile package/protocol, heap/resource, timeout, cancellation, callback-saturation and cleanup cases on the real device.
- [ ] With a synthetic non-production plugin, verify install/trust/grants/denials/revocation/enable/disable/Run-once/stop/update/rollback/remove/persistence/recovery. Each execution case needs its own fresh explicit Run approval.
- [ ] Record actual device evidence and final regression against the exact candidate.
- [ ] Close PMS only when functional, security, lifecycle and physical-device gates pass.

### Remaining automated app-update gates
- [ ] Integrate the Device 1 source and U1/U2 workflows onto `main` through the approved integration chain; the current branch workflows are not yet on `main`.
- [ ] Re-read integrated version/versionCode against the latest published signed manifest; branch candidate `0.2.6` / code `8` is not a guarantee of the next release version.
- [ ] Confirm existing Android signing and updater manifest private-key secrets are provisioned without exposing them; confirm signer and pinned updater public key.
- [ ] Obtain explicit approval, then run [U1 signed validation bundle](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-personal-release.yml) from `main` with `authorize_signed_build=true`.
- [ ] Verify exact bundle contents (`syntax.apk`, `syntax-update.json`, `release-evidence.txt`), source commit, package/version, APK signer, manifest signature, sizes and digests. U1 is not public publication.
- [ ] Obtain separate explicit publication approval, then run [U2 approved release publication](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-release-publish.yml) from `main` using the exact successful U1 run ID and `authorize_publication=true`.
- [ ] Verify tag/source commit/three release assets and their digests.
- [ ] Verify on the phone that the installed updater discovers the signed release, downloads and verifies it, hands off to Android's installer, and that the resulting app starts and passes browser/PMS regression.
- [ ] Record phone-side evidence and close the update milestone.

### Unchanged contract and approval boundaries
- Retain `syntax.plugin-host 0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft` and the existing package-acceptance profile.
- Device 2 Diagnostics API 1.1.0 additions, report provider/persistence/UI and stricter package rules remain deferred. A compatible Diagnostics plugin is not a prerequisite for general PMS completion under the current accepted contract.
- Preserve the approved compact neon-green browser toolbar.
- No merge, APK build/signing, key operation, public release, publication, deployment or destructive/external action without the applicable explicit approval. No plugin execution without fresh exact-plugin Run approval.
- Continue routine repository/CI work autonomously. If authorised device access is unavailable, keep device checks pending; do not fabricate results or ask the owner to run ADB as a routine workaround.

### Unified definition of done
The combined Device 1 delivery is complete only after PMS/plugin host passes source, security, lifecycle and physical-device acceptance; U1 produces a verified signed bundle; separately approved U2 publication is verified; the phone discovers/verifies/installs the update through Android's installer handoff; post-update browser/PMS regression passes; and exact commits, runs, artifacts, signer/digest checks and device evidence are read back and recorded.

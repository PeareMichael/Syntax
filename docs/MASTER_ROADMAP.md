# SYNTAX — Master Product Roadmap

**Status:** Goal -1 accepted; Goal -0.5 Engineering Readiness & Development Roadmap completed on 25 December 2026. Paused before Goal 0 pending a separate owner instruction.  
**Product:** SYNTAX  
**Primary repository:** https://github.com/PeareMichael/Syntax  
**Default branch:** `main`  
**Visual theme:** Dark interface with restrained purple accents  
**Platform priority:** Android first  
**Project relationship:** Independent new project. EXTENZA is a lessons-learned reference only; its implementation is not to be copied blindly.

---

## Highest priority — Goal -1: Full Project Consolidation and Recovery

**Status:** Owner accepted 25 December 2026. Consolidation closeout is accepted; PR #10 remains open/draft/unmerged as a preserved audit trail. No merge to `main` is implied.

Recover and consolidate all existing SYNTAX work—branches, pull requests, commits, application code, tests, workflows, contracts, architecture, documentation, experiments, decisions and useful future assets—into one authoritative, traceable project starting point. This is a consolidation, not a restart. Preserve useful work and provenance first; classify implementation and evidence accurately; reconcile conflicting plans; select the strongest existing implementation; review and optimise it; and remove only confirmed duplication or unnecessary material after dependencies and future value are understood.

The working execution record, inventory, classification, preservation decisions, approval boundaries and provisional handover are defined in [Goal -1 — Full Project Consolidation and Recovery](GOAL_MINUS_1_PROJECT_CONSOLIDATION.md) and [the recovery handover checkpoint](GOAL_MINUS_1_FINAL_HANDOVER_2026-12-25.md). The latest status correction in the work order supersedes earlier statements that Goal -1 is fully complete. This Master Product Roadmap remains the single product roadmap; Goal -1 is its prerequisite recovery phase, not a replacement for the product goals below. The current branch/PR inventory, browser source audit, plugin contract audit and [GitHub Actions/APK build evidence](GOAL_MINUS_1_WORKFLOW_HISTORY_AUDIT_2026-12-25.md) are linked from the work order's evidence index.

**Goal -1 safety rule:** no remote branch deletion, PR closure/merge, history rewrite, force-push or irreversible removal without explicit approval. No APK build without exact approval. Preserve useful future plugin, diagnostics, updater, contract, test and architecture work even when it is not needed immediately for Goal 0.

**Phase boundary:** Goal -0.5 — Engineering Readiness & Development Roadmap is complete. Its engineering baseline, roadmap, contract handoff and independent Device 2 conformance evidence are recorded. Work is paused here. Goal 0 — SYNTAX Core Foundation is the next planned phase, but is NOT active and must not begin until the owner separately instructs continuation. The existing product vision and future independent plugin-platform goals remain in scope.

---

## Goal -0.5 — Engineering Readiness & Development Roadmap

**Status:** COMPLETE — closed on 25 December 2026 after owner acceptance of the canonical Device 2 contract handoff and paired repository verification. Goal 0 remains paused and unauthorised.

Turn the consolidated Goal -1 repository into a reliable engineering starting point and prepare the complete forward development programme. This phase includes:

1. **Codebase stabilisation:** review and clean the selected code, correct justified defects, reduce duplication and complexity, and preserve useful work and provenance.
2. **Reliable technical baseline:** establish a reproducible branch/commit, documented toolchain and dependencies, APK-free test evidence, known limitations and exact reproduction instructions.
3. **Architecture assessment:** document application layers, browser engine boundary, host/plugin interfaces, ownership, unresolved decisions and rationale.
4. **Complete development roadmap:** sequence goals and work packages with dependencies, owners, outputs, tests, measurable acceptance criteria, risks and approval gates.
5. **Two-device parallel development:** Device 1 owns the SYNTAX Android application and canonical host contract in `PeareMichael/Syntax`; Device 2 uses the dedicated repository `PeareMichael/Syntax-plugin-foundation` against the owner-accepted immutable development contract snapshot. Device 2 has been bootstrapped with 45 byte-identical contract/schema/fixture/validation files and independent passing conformance CI. `PeareMichael/-Adim-diagnostics-plugin` remains EXTENZA-only reference material, not a SYNTAX candidate.
6. **Goal 0 readiness assessment:** verify the baseline, architecture, roadmap and integration arrangements are ready before implementation starts.

The two workstreams must have independent working copies, CI/test evidence and artifact identity, with controlled contract versioning and combined compatibility acceptance. Actual device capabilities must be inventoried before device-specific setup is prescribed.

The detailed work order is in [Goal -0.5 — Engineering Readiness & Development Roadmap](GOAL_MINUS_0_5_TWO_DEVICE_PARALLEL_DEVELOPMENT_PLAN.md). The complete dependency-sequenced forward programme is in [the Goal -0.5 Forward Development Roadmap](GOAL_MINUS_0_5_FORWARD_DEVELOPMENT_ROADMAP.md). The method-level interface inventory is in [the Goal -0.5 Interface Inventory](GOAL_MINUS_0_5_INTERFACE_INVENTORY_2026-12-25.md). Final evidence is in [the Goal -0.5 Final Readiness and Handoff](GOAL_MINUS_0_5_FINAL_READINESS_AND_HANDOFF_2026-12-25.md), and owner approval is recorded in [the Contract Owner Acceptance](GOAL_MINUS_0_5_CONTRACT_OWNER_ACCEPTANCE_2026-12-25.md). The independent Device 2 pin and CI evidence are in [the Device 2 Contract Handoff](https://github.com/PeareMichael/Syntax-plugin-foundation/blob/contract/0.2.0-draft-snapshot/docs/CONTRACT_HANDOFF.md).

**No feature implementation, APK build, signing, installation, merge, release, publication, deployment or destructive repository operation is authorised by Goal -0.5 itself.** Existing explicit approval boundaries remain in force.

Goal 0 becomes the active product implementation priority only after Goal -1 closeout is accepted and Goal -0.5 exit criteria are complete.
---

## 1. Product vision

SYNTAX is an Android browser and reusable plugin platform. It will provide a reliable browser that can receive updates through GitHub and host independently developed plugins. A reusable Universal Diagnostics Plugin Template will establish the shared architecture and compatibility contract for future specialist plugins.

The project has two primary product goals:

1. **SYNTAX Browser:** a native Android application with a secure GitHub-based browser update flow and GitHub-based plugin discovery, download, installation, update and removal. Goal 0 uses Android System WebView behind a replaceable internal engine boundary; later full-browser engine reconsideration remains evidence-led. The browser application itself is not a website wrapped in an APK.
2. **Universal Diagnostics Plugin and Master Template:** a complete reference plugin and cloneable foundation for future plugins, developed in the separate plugin repository selected during Goal -0.5, against the authoritative versioned host contract and SDK maintained in SYNTAX. The browser and plugin are co-designed and tested together.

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

The browser repository (`PeareMichael/Syntax`) is the source of truth for the SYNTAX host API, compatibility requirements, permission broker, runtime and browser-owned management surfaces.

The selected Device 2 repository is `PeareMichael/Syntax-plugin-foundation`, a clean dedicated repository that was verified to exist but was empty at the Goal -0.5 audit (no commits, branches, pull requests or Actions runs). It is the intended independent home for the SYNTAX plugin subsystem, subject to the contract/SDK hand-off gate. `PeareMichael/-Adim-diagnostics-plugin` is an EXTENZA-specific reference/source repository only; do not relabel, transplant or assume its implementation is compatible with SYNTAX. Preserve its identity and history.

The two repositories must be co-designed through versioned interface specifications and cross-repository compatibility tests. The browser owns and versions the host contract; the plugin repository declares the exact supported SYNTAX API range and tests against it. Changes to either side that affect the contract must be reviewed against the other side before implementation is considered compatible. Neither repository may depend on the other's private implementation details.


## 10.1 Cross-repository co-design and compatibility governance

The browser and plugin are separate deliverables but one coordinated system:

- **Browser repository:** `PeareMichael/Syntax` — owns the native Android browser, host API, plugin manager, permission broker, runtime, package validation requirements and compatibility policy.
- **Plugin subsystem repository:** `PeareMichael/Syntax-plugin-foundation` — selected clean Device 2 repository. It remains empty until Device 1 freezes and publishes the immutable, versioned host contract/SDK snapshot. `PeareMichael/-Adim-diagnostics-plugin` remains EXTENZA-only reference material.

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

**Historical note (24 December 2026):** an earlier working resolution preferred keeping plugin source in the SYNTAX monorepo. This was superseded by the user's later acceptance of Goal -0.5 and the two-device parallel plan. The current direction is a SYNTAX-owned host contract/SDK plus a separately maintained plugin implementation repository selected after audit. EXTENZA remains a lessons-learned reference and is not copied blindly.

The detailed plan supersedes no existing security or approval boundary. In particular, no signing-key creation/change or signing operation is authorised by planning; each still requires explicit approval. Browser installation must use Android's supported installer flow, and the plan does not promise silent self-installation.


## Historical immediate next actions — initial planning snapshot (superseded)

1. Verify and record repository access, branch and Actions configuration.
2. Establish the project development/prevention standard in GitHub.
3. Create the browser architecture and versioned plugin-contract specifications in SYNTAX.
4. Keep EXTENZA as a lessons-learned reference only; audit any candidate diagnostics repository before selection.
5. Keep the SYNTAX host contract, schemas, fixtures and SDK versioned in the SYNTAX repository; develop the independent reference plugin in the separate repository selected during Goal -0.5.
6. After Goal -1 exits, complete Goal -0.5 two-device planning; then implement and verify Goal 0 before resuming the full plugin host/runtime work.
7. Implement Universal Diagnostics only after the host/runtime foundation is ready; then prove the reusable template with the second independent plugin.

## 12. Development rulebook and AUTO SUGGEST

The governing working standard is [`docs/DEVELOPMENT_RULES.md`](DEVELOPMENT_RULES.md). It defines checkpoint recovery, autonomous execution, foundation and anti-rework controls, evidence-based testing, repository integrity, approval boundaries and the user-facing **AUTO SUGGEST** button. AUTO SUGGEST analyses the latest verified SYNTAX state and recommends the single best exact next message for the user to send; it does not start work or run in the background. The detailed execution sequence and acceptance criteria remain in [`docs/FIRST_TWO_GOALS_ACTION_PLAN.md`](FIRST_TWO_GOALS_ACTION_PLAN.md).

## Historical immediate next actions — architecture-readiness snapshot (superseded)

1. Use the Phase A and architecture-readiness addendum in `FIRST_TWO_GOALS_ACTION_PLAN.md` as the current checkpoint.
2. Complete the target Android/device policy, browser-engine proof and plugin-runtime proof before accepting the architecture.
3. Specify the browser-owned versioned plugin API, manifest/package format, threat model, data/migration contract and test fixtures.
4. Keep the SYNTAX contract version and compatibility range in the SYNTAX repository; pin that version in the separate plugin repository and preserve independent package/version/release boundaries.
5. Complete Goal -1 consolidation, then Goal -0.5 two-device planning, before resuming Goal 0 implementation.
6. Do not implement a full plugin runtime before Goal 0 is complete and its dependencies are ready.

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

**Historical status at the time of this entry; superseded by the successful read-only verification and status correction below (25 December 2026).**

The user reran the corrected manual verification workflow. GitHub Actions run 51680988211 (run number 2, branch main, head commit f4611b0683317b87c6db9ee7fe7001ab031de83e) was read back and completed its validation step with failure.

Verified, redacted diagnostic:
- All five required development secrets are available to the workflow.
- SYNTAX_DEV_ANDROID_KEYSTORE_BASE64 still fails Base64 validation after whitespace normalization.
- Validation stopped at this first Android keystore decoding gate. PKCS12 parsing, Android alias/password matching, and Ed25519 private/public-key matching were not reached or verified.
- No APK build, APK/plugin signing, artifact upload, release or deployment occurred.

**Historical next action at that time (superseded):** replace only SYNTAX_DEV_ANDROID_KEYSTORE_BASE64 in GitHub Actions with the complete Base64-encoded PKCS12 keystore bytes, then manually rerun Verify development signing secrets. Do not share secret values in chat. The original Android keystore value is not recoverable through the GitHub connector; if the complete original encoded value is no longer available, stop and arrange an approved development-keystore replacement rather than inventing or guessing a value.

At that time the development-key priority remained open. This status was superseded by successful read-only verification run 51682328730; the current priority is Goal -1, followed by the accepted Goal -0.5 two-repository planning phase, then Goal 0. Existing build and each actual signing-operation approval gates remain unchanged.


## Recovered original Android keystore provisioning value — 24 December 2026

**Historical recovery record only; superseded by successful read-only verification run 51682328730 and the current status correction below. Do not repeat the old secret-replacement instruction.**

The original provisioning artifact was recovered from the user's ChatGPT Library: `SECRET_VALUES.txt` (created 2026-12-24 22:37 UTC). The saved original Android Base64 value is valid; the prior GitHub Actions failure therefore indicates the value currently stored in the repository secret does not exactly match the saved original (for example, an incomplete or altered copy), not that the generated keystore itself is malformed.

Local validation of the recovered original artifact completed successfully without printing private values:
- Android Base64: strict decode passed; 4,728 encoded characters, 3,544 decoded bytes.
- Android PKCS12: opened successfully with the saved store password and alias `syntax-dev-apk`; private-key extraction succeeded.
- Android certificate SHA-256 matches the already-recorded fingerprint `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- Ed25519 PKCS#8 value: strict Base64 decode and key parse passed; derived public key exactly matches the recorded SYNTAX development publisher public key.

A single-value recovery file was prepared from the original saved artifact at `/mnt/data/SYNTAX_DEV_ANDROID_KEYSTORE_BASE64.txt` for replacing only the malformed GitHub Actions secret. The complete five-value original artifact remains in the user's Library; no private value was added to this roadmap or committed to GitHub.

**Historical remaining action at that time (superseded):** replace only `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64` with the complete value from the recovery file, then manually rerun the existing verification workflow. The other four GitHub secrets need not be re-entered. Once the workflow succeeds, read back the run and close the development-key priority. No build or signing operation is authorised by this recovery or verification.


---

## Current status correction and Goal -1 evidence — 25 December 2026

**Goal -1 is the active highest priority.** Its work order and evidence records are linked from [Goal -1 — Full Project Consolidation and Recovery](GOAL_MINUS_1_PROJECT_CONSOLIDATION.md).

Initial audit records:
- [Repository inventory](GOAL_MINUS_1_REPOSITORY_INVENTORY_2026-12-25.md)
- [Browser branch and CI reconciliation](GOAL_MINUS_1_BROWSER_BRANCH_RECONCILIATION_2026-12-25.md)
- [Android browser source audit](GOAL_MINUS_1_ANDROID_BROWSER_SOURCE_AUDIT_2026-12-25.md)
- [Decision and documentation reconciliation](GOAL_MINUS_1_DECISION_RECONCILIATION_2026-12-25.md)
- [Plugin contract and validation audit](GOAL_MINUS_1_PLUGIN_CONTRACT_AUDIT_2026-12-25.md)
- [Canonical Work Menu and Operating Contract](SYNTAX_WORK_MENU_AND_OPERATING_CONTRACT.md)

### Development identity status correction

The historical development-key recovery text earlier in this roadmap is superseded by the successful read-only verification:
- Run: [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730)
- Exact tested commit: `a2048666622faca350bfbce7822745f835f12553`
- Job: `159760552258`, success.

The development Android PKCS12 identity and development Ed25519 identity were validated without exposing secret values. The development-identity provisioning priority is closed. Do not ask the owner to recreate or re-enter the already verified secrets. This verification did **not** sign an APK, build a signed development release, publish, deploy or merge. Production/release signing and production publisher trust remain separate and approval-gated.

### Clarification of product decisions

- Goal 0 uses Android System WebView as its initial browser engine behind a replaceable internal boundary. The broader full-browser engine evaluation remains available if later requirements or device evidence justify reconsideration.
- API 26 is the current prototype's configured minimum only; it is not a final compatibility guarantee.
- Keep the browser host, authoritative contracts, schemas, fixtures and SDK in the SYNTAX repository. Develop the reference plugin and template in the separate repository selected during Goal -0.5, with independent packages and release history.
- Canonical planned plugin IDs are `com.pearemichael.syntax.plugins.universal-diagnostics` and `com.pearemichael.syntax.plugins.sandbox-self-test`.
- The intended home/new-tab surface is local SYNTAX UI; DuckDuckGo is the default search provider, not the final homepage.

These clarifications reconcile earlier draft documentation and do not imply that settings, the updater, plugin runtime or diagnostics plugin are already implemented.

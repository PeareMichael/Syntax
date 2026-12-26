# SYNTAX — PMS-enabled app update plan

**Prepared:** 26 December 2026  
**Repository:** `PeareMichael/Syntax`  
**Planning / integration branch:** `integration/pms-diagnostics-e2e-2026-12-26`  
**Related draft implementation PR:** [#22](https://github.com/PeareMichael/Syntax/pull/22)  
**Purpose:** Define the contents, implementation sequence and acceptance bar for the first SYNTAX app update that delivers a genuinely usable Plugin Management System (PMS).

## 1. Product outcome

Deliver PMS as a built-in part of the existing SYNTAX Android app. A user must be able to inspect, securely install, manage, permission, run, update and remove compatible plugins from the SYNTAX interface. PMS is host functionality; plugins such as Universal Diagnostics are separate packages managed by PMS.

The first PMS-enabled update is not complete merely because a Plugins menu item or metadata screen exists. The current metadata/UI foundation is an intermediate implementation checkpoint, not the final user-facing feature.

## 2. What the PMS-enabled update contains

### A. Plugin Management interface

- A Plugins entry in the existing browser menu and a native Plugin Management screen.
- Installed/available plugin list with name, ID, publisher, version, compatibility, status and requested capabilities.
- A plugin details view with package identity, publisher trust status, version, host API compatibility, package verification status and permissions.
- Clear states for available, awaiting consent, installing, installed-disabled, enabled, update available, failed, blocked/incompatible and removal.
- Explicit user actions for install, enable, disable, update, rollback where safe, permission review/revocation and uninstall.
- Clear error and recovery guidance without exposing stack traces, private paths, package contents or sensitive diagnostics.
- Preserve the existing browser layout, navigation and Installer & Updates flow. PMS must not repurpose the browser's existing app-updater as a plugin installer.

### B. Real package admission and installation

- A defined, user-initiated package acquisition/import route; no assumed source or silent background installation.
- Quarantine/staging before admission. No plugin code executes during validation.
- Strict manifest/schema and host API compatibility validation against the owner-accepted production contract.
- Exact archive inventory validation, bounded package/file/count/size/compression limits, safe path handling, duplicate/case-collision rejection and hostile ZIP rejection.
- Recompute payload digests from actual bytes; never trust manifest-declared digests alone.
- Publisher statement and detached signature verification using the approved trust design. A checksum is integrity evidence, not publisher authentication.
- Explicit unknown-publisher consent showing identity, fingerprint, package digest and requested capabilities. Invalid signatures, revoked keys and identity conflicts fail closed.
- Atomic activation only after all checks pass. Failed install/update must leave the previous working package intact and provide a recoverable state.

### C. Publisher trust and permissions

- Host-owned publisher trust store with unknown/trusted/revoked/expired states, plugin binding, key fingerprint and version/channel anti-rollback state.
- Explicit first-install trust and key-rotation/revocation/recovery semantics. No automatic trust from a repository or release page.
- Capabilities default-deny. Consent is scoped to the exact plugin identity and declared capability/version.
- Per-operation host-side enforcement, including denial, revocation and session invalidation. A stored UI decision alone is not enforcement.
- Plugins cannot read or modify the trust store or grant themselves capabilities.
- No private signing key, secret or credential committed to source or CI. Key generation/enrolment remains subject to explicit owner approval.

### D. Runtime and lifecycle

- A production Android runtime composition root and plugin entrypoint, using only a reviewed and device-supported runtime.
- Isolated plugin execution with bounded CPU/memory/time, termination, foreground/user-triggered execution and safe failure handling.
- Session-bound host broker with request correlation, capability checks on every operation, timeout, cancellation, closed-session handling and safe response validation.
- No general-purpose native bridge, shell, arbitrary filesystem/network access, browser DOM/history/cookies or background execution by implication.
- Real install/start/interact/stop/disable/update/rollback/uninstall semantics. Metadata flags must not be represented as execution controls until wired to the runtime.
- Package bytes, metadata and plugin-owned data have separately defined deletion and rollback behaviour.

### E. Universal Diagnostics as the first managed plugin

- Device 2's Universal Diagnostics candidate is packaged and installed through the real PMS admission path only after the host contract and trust gates are satisfied.
- It requests only `diagnostics.report.present` v1 unless a separately reviewed contract change justifies otherwise.
- The host generates and presents its own allowlisted, privacy-filtered report. Plugin code receives only an opaque report ID and accepted acknowledgement, never report contents.
- Explicit user invocation; bounded request; safe PASS / FAIL / BLOCKED / NOT RUN reporting.
- PMS can inspect its identity/permissions, enable/disable it, and remove it using real host lifecycle operations.
- Diagnostics must not be treated as proof of its own host integration until it has actually been installed and invoked through the production host broker.

## 3. Delivery sequence and completion gates

1. **PMS metadata/UI foundation — PARTIAL / IMPLEMENTED**
   - Current isolated branch contains metadata records/repository, permission-decision storage, metadata lifecycle, native screen and browser navigation.
   - Current screen's enable/disable actions are metadata flags; remove deletes the PMS record and permission decisions, not package bytes.
   - This checkpoint is covered by PR #22 and the no-emulator CI evidence below.

2. **Production contract decision — OWNER GATE**
   - Review the proposed Device 2 contract 0.2.0-draft / Host API 1.1.0 diagnostics extension, threat model, privacy/report schema, migration and compatibility policy.
   - Keep Device 1's 0.1.0-draft / API 1.0.0 production authority until explicit owner acceptance and a reviewed immutable production pin exist.
   - Do not silently copy or mutate Device 2's immutable contract snapshot.

3. **Secure package admission and publisher trust**
   - Implement and test byte-level archive admission, signature verification, publisher trust, explicit consent and atomic install/rollback.
   - Reject hostile, malformed, incompatible, unsigned/untrusted and revoked packages.

4. **Runtime, broker and lifecycle**
   - Wire the reviewed runtime into the actual Android app.
   - Prove isolation, per-operation capability enforcement, revocation, timeout, cancellation, termination and lifecycle semantics with host-side tests.
   - Keep fake adapters strictly in test sources.

5. **PMS UI completion**
   - Connect each UI action to the real installer/trust/runtime service.
   - Show truthful package, trust, permission, execution and recovery states.
   - Verify browser/updater regression coverage and preserve the existing layouts.

6. **Universal Diagnostics integration**
   - Accept a compatible Device 2 candidate, build a correctly trusted development test package using an explicitly approved trust identity, install through PMS, invoke through the real broker and verify host-generated report presentation.
   - Record evidence for install, permission grant/denial/revocation, report presentation, session close, removal and persistence.

7. **Release candidate and owner acceptance**
   - Run source/CI and host-runtime tests first; no emulator tests.
   - Reconcile all acceptance evidence and exact source commit.
   - Obtain separate explicit approval before APK build/signing. User performs physical-device acceptance personally; do not operate their phone.
   - No merge, APK build/signing, release, publication or deployment without the applicable explicit approval.

## 4. Acceptance checklist for the update

- [ ] Plugins entry and manager screen work in the existing SYNTAX app without changing the approved browser/updater layout.
- [ ] Plugin metadata persists safely across process restart and corrupted metadata fails closed without destructive overwrite.
- [ ] Package admission validates manifest, compatibility, exact archive inventory, paths, bounds and actual payload digests.
- [ ] Publisher signatures and trust decisions are verified by host-owned code; invalid/revoked identities are rejected.
- [ ] Consent and capability grants are explicit, scoped and revocable; runtime checks every protected operation.
- [ ] Install/update activation is atomic; failure preserves the previous working version.
- [ ] Runtime isolation, session lifecycle, cancellation, timeout and resource limits are evidenced.
- [ ] Enable/disable/update/rollback/uninstall act on real package/runtime state, not metadata alone.
- [ ] Universal Diagnostics installs and executes through PMS and the real broker; report contents remain host-only.
- [ ] Automated regression and security tests pass; instrumentation source compilation is not counted as executed instrumentation.
- [ ] Exact release source, CI evidence, package identity and owner-device acceptance are recorded.
- [ ] Explicit APK build/signing and release approvals are obtained before those actions.

## 5. Explicit exclusions / non-claims

Until the relevant gates pass, the current PMS screen is a metadata manager only. It does not install package bytes, authenticate publishers, execute plugins, enforce runtime permissions or run Universal Diagnostics. A test fake, local SDK test, contract validation, instrumentation-source compilation or metadata enable flag is not proof of those behaviours.

The browser's app updater remains separate from PMS. No automatic plugin downloads, background execution, telemetry, unrestricted native bridge, arbitrary file/network access, browser data access, shell/native code execution or automatic trust is included.

## 6. Current verified baseline

- Integration branch: `integration/pms-diagnostics-e2e-2026-12-26`.
- Latest source/test commit: `f0b04a13d0f60ee91020a707d4b649c075df4075`.
- Latest branch documentation head at planning start: `2ee6e1688102d424902b9763fdbc8b5c38bdacf2`.
- Draft PR #22: open, draft, unmerged.
- Android no-emulator workflow [52022452394](https://github.com/PeareMichael/Syntax/actions/runs/52022452394): 93 JVM tests passed (10 PMS, 83 browser/updater), 0 failures/errors/skips; instrumentation sources compiled but tests were not executed.
- Contract validation [52022452401](https://github.com/PeareMichael/Syntax/actions/runs/52022452401): success.
- No APK assembly, emulator, device test, merge, signing, release, publication or deployment was performed.

## 7. Definition of done

The PMS-enabled update is ready for owner-approved APK build only when the functional/security acceptance checklist is complete, Universal Diagnostics has been installed and exercised through the real host, all failures are resolved or explicitly accepted, and the exact source/CI evidence has been read back and recorded. The current metadata/UI checkpoint alone does not meet this bar.


## 8. Diagnostics test foundation and GitHub reporting architecture

Universal Diagnostics is intended to be the reusable system-test foundation/template. It must be able to run approved, repeatable test profiles against SYNTAX/PMS, aggregate truthful results, and produce a structured report. A report-display-only plugin is insufficient.

### Test execution model

- The plugin is the user-facing diagnostics orchestrator and test-profile client. It may run its own bounded, sandbox-safe self-checks.
- For host/PMS tests, the plugin requests named, allowlisted diagnostic suites from a narrow host-owned Diagnostics Test Provider. The provider executes probes using host-owned adapters; the plugin receives only structured, sanitised case outcomes, not internal host data or arbitrary privileged access.
- Proposed host operation: `diagnostics.tests.run`, scoped to approved suite IDs, case IDs, run duration and resource limits. This is a proposed contract addition, not an accepted production API. It requires threat/privacy review and explicit owner acceptance.
- Keep `diagnostics.report.present` as a separate report-presentation operation. It is not a substitute for test execution.
- Suites should cover, when implemented: PMS metadata/persistence, package admission and integrity, publisher trust, permissions and denial/revocation, install/update/rollback/removal, runtime/session/broker lifecycle, timeout/cancellation, report privacy/presentation, and browser/updater non-regression.
- Each test case returns only a stable case ID, PASS / FAIL / BLOCKED / NOT RUN, duration, safe error code and opaque evidence reference. A skipped or unavailable probe is never counted as passed.
- Host-side probes must be read-only by default. Destructive, mutating, networked or state-changing tests require separate explicit user confirmation and safe cleanup/rollback.

### Canonical report

The host, not the plugin, owns canonical report assembly, validation, sanitisation and storage. The plugin can request presentation and receive an opaque report ID plus accepted acknowledgement. The report should include:
- report/run ID, creation time and schema version;
- SYNTAX app version, PMS version, host API/contract pin, Diagnostics plugin ID/version and test-profile/suite versions;
- explicit test scope, case IDs, outcome counts and per-case PASS / FAIL / BLOCKED / NOT RUN;
- source/build/commit identifiers only where known and verified;
- safe error codes, durations and opaque evidence references/digests;
- clear separation between local/plugin tests, host-runtime tests, CI evidence and owner-device acceptance.

Exclude credentials/tokens, private signing material, personal data, unique device identifiers, raw logs, stack traces, private filesystem paths, browser data, report payloads and arbitrary plugin-supplied host claims. The host must reject malformed or over-sized reports and independently verify any claimed host metadata.

### GitHub export — optional host-side integration

- Default behaviour: retain the canonical report locally in SYNTAX and show it to the user. No network upload.
- Optional behaviour: after the user explicitly connects GitHub and selects an authorised repository and commit/PR context, a separate PMS host-side GitHub Reporting Connector may publish a sanitised summary as a GitHub Check Run. The plugin itself receives no GitHub token, GitHub API permission, arbitrary network permission or repository write access.
- Full JSON report upload to a dedicated report path/branch is a separate opt-in requiring a narrowly scoped GitHub App/credential with repository Contents write access, strict destination allowlisting, size limits, redaction, audit logging and explicit per-export confirmation. Do not silently commit reports into source branches or create issues/PRs by default.
- The first reporting increment should prefer a check summary with PASS / FAIL / BLOCKED counts and a link/reference to the locally retained report. Full report-file publishing can follow only after its permission and retention model is accepted.
- The host connector must use least-privilege permissions, never expose credentials to plugin code, and reject arbitrary repository/ref/path values supplied by a plugin. GitHub Actions supports scoped `GITHUB_TOKEN` permissions; use only the minimum needed for each reporting operation. See [GitHub workflow permissions](https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax) and [GitHub secure-use guidance](https://docs.github.com/en/actions/reference/security/secure-use).

### Acceptance additions

- [ ] Diagnostics can launch the approved test profile and receive real host-provider outcomes, not simulated-only results.
- [ ] Every test case has an explicit status; blocked/not-run cases are never counted as pass.
- [ ] Canonical report is host-generated, schema-validated, sanitised, persisted locally and viewable/exportable by the user.
- [ ] No GitHub access or secret is exposed to plugin code.
- [ ] GitHub export is off by default, separately connected, explicitly authorised and repository/ref constrained.
- [ ] GitHub Check Run summary is tested with minimum permissions; full report-file upload remains separately gated.
- [ ] Report export failures do not change test outcomes or cause tests to rerun.


## 9. Shared plugin foundation dependency

Device 2's Universal Plugin Foundation Template is the standard authoring foundation for all future SYNTAX plugins. Device 1/PMS must implement the corresponding host contract once so every conformant plugin can use the same manifest, SDK lifecycle, capability model, bounded session semantics, diagnostics descriptors/results, package format and test harness.

Universal Diagnostics is the first reference plugin built on that template. It is also the user-facing system-test orchestrator, but it is not privileged: plugin-local self-checks run within the plugin boundary; PMS/system probes run through the host-owned allowlisted Diagnostics Test Provider. Future plugins may contribute optional self-test descriptors/cases through the shared schema. They do not gain access to arbitrary host internals and Universal Diagnostics does not introspect arbitrary plugin code.

The PMS release acceptance gate must therefore include conformance tests for the shared foundation, not just a one-off Diagnostics integration. Device 1 must publish the accepted host API/contract mapping and a compatibility test suite for Device 2's versioned foundation before future plugins can be treated as supported.

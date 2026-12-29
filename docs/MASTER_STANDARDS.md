# SYNTAX — Master Engineering, Product and Delivery Standards

**Status:** Authoritative project standard for work initiated after adoption  
**Repository:** `PeareMichael/Syntax`  
**Applies to:** Browser, PMS, plugin host, plugins, contracts, tools, CI, updates and documentation  
**Authority:** Master Roadmap, accepted user decisions and explicit approval gates take precedence if a conflict exists.

## 1. Source of truth and evidence

1. `main` is the production source of truth. A branch, draft PR, issue, generated APK or CI artifact is not production state until its exact disposition is recorded.
2. The Master Roadmap defines product direction and milestone sequence. Issue #37 is the active execution record. This standard defines how work is planned, built, tested and evidenced.
3. Contracts and schemas are authoritative only at their exact recorded immutable commit. Draft status remains draft until its acceptance gates pass.
4. Every material claim must identify its evidence class: source inspection, unit test, integration test, CI build, signed release, owner-reported device result, independently observed device result or unverified assumption.
5. A test result applies only to the exact source SHA tested. Any relevant source change invalidates that result until rerun.
6. Never equate implemented, compiled, tested, packaged, signed, published, installed, device-verified or accepted.
7. Preserve historical decisions and baselines. Never silently promote a release, API, capability catalogue, runtime or package format.

## 2. Product and scope

- Keep SYNTAX an independent Android browser and plugin platform within the accepted first-two-goals scope.
- Browser and plugin installation/update are separate trust domains and installation mechanisms.
- Prefer the smallest complete, user-visible, supportable implementation that satisfies an accepted requirement.
- Reuse verified production components. Do not create parallel implementations or import stale branch snapshots.
- New product capabilities, permission expansion, new platform targets, background execution, automatic repair, network/filesystem/shell/native-code access or cross-plugin communication require explicit scope/security review and owner approval.
- A documentation or template milestone cannot quietly introduce runtime features, dependencies, build changes or release actions.

## 3. Architecture and boundaries

### Browser
- Browser navigation, WebView, browser data, site permissions, downloads, installer handoff and browser update UI remain host-owned.
- Web content is untrusted. Do not expose privileged plugin interfaces to website JavaScript or frames.
- Treat remote URLs, metadata, redirects, content types, downloads and archives as untrusted.
- Enforce HTTPS for update and publisher-controlled package/release transport unless a separately reviewed exception is explicitly documented. Browser support for HTTP does not imply that update/package channels may use cleartext HTTP.

### Plugin host
- The host owns package acquisition, staging, validation, publisher trust, consent, capability grants, installed state, runtime lifecycle, host UI, revocation and recovery.
- Plugin code, manifest, metadata, output and archive entries are untrusted.
- Plugins use only the documented, versioned protocol and broker. No reflection into host internals, direct privileged Android APIs, hidden browser state or ambient filesystem/network access.
- Unknown API versions, capabilities, fields where forbidden, archive forms, identities or trust states fail closed.
- Requested capabilities are not grants. Install consent, capability grants and one-shot execution approval are distinct decisions.
- Revocation and stop fence authority before the next privileged operation. Update/uninstall must stop first and preserve recoverable state until verified.

### Runtime
- Claim isolation only to the extent provided by the actual AndroidX JavaScriptEngine/provider and tested configuration.
- Feature/resource gates fail closed when mandatory runtime features are absent.
- Bound memory, execution time, message size, storage quota and operation concurrency.
- Runtime tests using permissive/in-memory fixtures must clearly state which production admission and authorisation layers they bypass.

## 4. Contract and compatibility management

- Version manifest, protocol, host API, capability catalogue, package format, runtime contract, diagnostic result schemas and plugin data independently.
- Pin immutable contract/schema/fixture commit SHAs in cross-repository integration records.
- Compatibility requires structural, semantic and runtime verification; matching version strings are insufficient.
- Reject unknown required fields, capabilities, unsupported versions and invalid ranges according to the exact schema/semantic contract.
- Additive changes require explicit compatibility analysis and fixture tests. Breaking changes require a new incompatible version and migration/rollback plan.
- Every contract change updates schemas, fixtures, validator, consumer tests, docs and compatibility matrix together.
- Do not silently migrate the draft host contract or add capabilities while integrating Diagnostics.

## 5. Security, privacy and permissions

- Default deny; least privilege; no silent capability expansion.
- Obtain explicit consent for first install and new/expanded capabilities.
- Display verified plugin ID, publisher identity, key fingerprint/trust status, version, compatibility and requested capabilities before consent.
- Never trust a display name, repository URL or checksum alone as publisher authentication.
- Keep APK signing identity separate from plugin publisher identity and update-manifest signing identity.
- Never generate, rotate, export, replace or reveal existing signing keys without explicit owner approval.
- Never expose secrets in source, logs, artifacts, issues, test fixtures or chat. Tests use ephemeral test-only keys and synthetic data.
- Diagnostics may access only documented, privacy-filtered host summaries. No credentials, browsing history, cookies, page content, raw private logs or unrelated personal data.
- No automatic repair or destructive action from Diagnostics. Any future action requires a separate capability, explanation and confirmation.
- Every Android permission must map to a feature, requesting component, user consent path, persistence/revocation behaviour and tests. Remove unused permissions only through a separately verified source change.
- Document cleartext, backup, exported components, file-provider paths, WebView settings and update-origin policies in threat review.

## 6. Lifecycle, persistence and recovery

- Define states and legal transitions before implementation.
- Make install/update/uninstall transactions atomic from the user's perspective; journal multi-step operations that can be interrupted.
- Persist only the minimum necessary metadata; keep package bytes in host-controlled private storage.
- On crash/restart, recover to a safe disabled state; never auto-run a plugin during recovery.
- Preserve previous known-good packages until candidate verification and transaction completion.
- Rollback revalidates package digest, publisher signature and current trust; never silently restore old permissions.
- Cancellation, concurrent requests, stale callbacks, Activity recreation, process death, disk-full and corrupted journal cases require regression tests.
- Stop and revoke must be idempotent and bounded.

## 7. User experience and accessibility

- Follow the currently owner-approved visual design decision after resolving the documented purple versus black/green discrepancy.
- Keep trust, compatibility, permission, install/update, disabled/active and failure states clear and distinguishable.
- Never represent untrusted or merely staged code as installed or active.
- Provide meaningful failure messages and recovery actions without leaking secrets or internal sensitive data.
- Use accessible labels, focus order, contrast, scalable text, touch targets and Android system insets.
- Avoid changing approved layouts or branding as incidental refactoring.

## 8. Build, dependency and CI standards

- Use the checked-in Gradle Wrapper and verify its checksum in CI.
- Pin plugin/dependency/action versions; pin third-party GitHub Actions to immutable commit SHAs.
- Use the minimum required GitHub token permissions for each job.
- Separate ordinary tests from APK assembly, signing and publishing. No pull-request workflow receives production signing credentials.
- Run static/contract checks and JVM tests first; compile instrumentation sources; execute emulator tests where configured; perform clean build/package/signature verification at the appropriate gate.
- Preserve test assertions. Never skip mandatory tests, weaken security checks or substitute fake runtime support merely to get green CI.
- Bound retries for infrastructure failures and record them separately from product-code failures.
- Inspect workflow logs and artifacts, not just the green/red badge.
- Keep CI artifacts labelled by exact source SHA, build type and purpose; CI/debug APKs are not production releases or owner-device acceptance.

## 9. Testing and acceptance evidence

For each requirement, map:
- requirement ID and risk;
- implementation path;
- test level and exact test name;
- exact source commit;
- workflow/run/job and artifact where applicable;
- expected and actual result;
- limitations and residual risk;
- owner-only acceptance action, if any.

Required test levels are selected by risk: unit, schema/contract, integration, archive/security corpus, Android instrumentation, clean build, release-pipeline validation and physical-device acceptance. A fake adapter proves only the fake boundary. A runtime fixture that bypasses production composition-root admission cannot prove admission. An emulator is not a physical owner's device.

## 10. Versioning and release

- Keep Android application versionCode monotonic and application ID stable.
- Preserve Android signing certificate continuity; fail closed on missing or mismatched identity.
- Keep APK signing, update-manifest signing and plugin publisher signing identities separate.
- Release automation must test exact source before signing, verify APK identity and manifest, publish atomically and read assets back.
- Do not introduce a second production release publisher without a reviewed migration and explicit owner approval.
- Android installation always uses supported system installer confirmation; never claim silent self-install.
- Published, downloaded, installer-handed-off and installed states must be recorded separately.

## 11. Change management

Every material change must include:
1. Scope and non-goals.
2. Current state and immutable baseline.
3. Design/compatibility/security impact.
4. Implementation and rollback/recovery plan.
5. Tests and acceptance evidence.
6. Documentation and template updates.
7. Approval requirements and explicit exclusions.

Prefer small, reviewable commits with clear messages. Do not merge, close/retarget stale PRs, delete branches, publish, deploy, install, sign or change protected settings without the applicable approval. A user request to complete a milestone authorises safe in-scope work, not actions that remain separately gated.

## 12. Documentation and decision records

- Record accepted decisions with date, owner authority, scope, rationale, alternatives and consequences.
- Mark proposals as proposed; do not present them as accepted.
- Record superseded decisions without deleting history and link to the replacement.
- Keep one current baseline document, one master roadmap, one active execution issue and reusable templates.
- Avoid duplicate competing status files. Older dated evidence records remain immutable historical evidence.
- Read back every important GitHub write by exact path, branch, commit SHA and content.

## 13. Milestone closeout

A milestone is complete only when all agreed exit criteria are evidenced, known limitations are documented, dependent records agree and the owner has given any required formal acceptance. Engineering completion and owner acceptance are separate states. The next milestone must not be marked started merely because planning or independent preparatory work exists.

## 14. Pre-merge checklist

- [ ] Scope and dependencies match the active milestone.
- [ ] No unrelated product or permission expansion.
- [ ] Contract and compatibility impacts are documented.
- [ ] Security/privacy and fail-closed behaviour reviewed.
- [ ] Tests added/updated and exact-head checks passed.
- [ ] Logs/artifacts inspected; limitations recorded.
- [ ] No secrets or production signing material exposed.
- [ ] Documentation and templates updated.
- [ ] Approval gates and rollback path are clear.
- [ ] Exact commit and changed files read back.

## 15. Release / install / acceptance checklist

- [ ] Exact source commit is approved for the relevant gate.
- [ ] Tests passed before signing.
- [ ] Existing signing identity independently verified.
- [ ] APK metadata, signature, digest and manifest verified.
- [ ] Release assets read back and checksummed.
- [ ] Update discovery and installer handoff tested.
- [ ] Owner-device installation/operation confirmed separately.
- [ ] No claim exceeds the evidence.

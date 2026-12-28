# SYNTAX — Revised Two-Device Execution Plan
**Plan date:** 28 December 2026  
**Status:** Revised allocation; execution starts with fresh exact-head audits  
**Authoritative repository:** `PeareMichael/Syntax`  
**Plan branch:** `coordination/device2-update-automation-device1-diagnostics-2026-12-28`  
**Device 2 repository:** `PeareMichael/Syntax-plugin-foundation`

## 1. Decision and revised allocation

The user has explicitly changed the next work allocation:

- **Device 2 — Automated SYNTAX self-update publishing.** Device 2 owns the next milestone: remove the manual release-asset upload process by implementing and verifying an automated, secure, repeatable publishing pipeline for signed SYNTAX APKs and their signed update manifests.
- **Device 1 — Universal Diagnostics host review and continuation.** Device 1 reviews Device 2's Diagnostics plugin and evidence, reconciles the plugin contract with the live SYNTAX host, then continues host-side implementation and qualification toward matched Gate B acceptance.

This revision supersedes the previous immediate next-step allocation that had Device 1 leading the general host PMS completion package while Device 2 continued general plugin-foundation work. It does **not** transfer host security authority, release signing authority, merge authority, or final acceptance authority away from Device 1.

Device 1 remains the host-side integration and acceptance authority. Device 2 owns its assigned implementation work and provides evidence/handoff for independent Device 1 review.

## 2. Current verified baseline

### SYNTAX self-update — completed 0.2.5 milestone evidence

- Repository: `PeareMichael/Syntax`.
- Release: [v0.2.5](https://github.com/PeareMichael/Syntax/releases/tag/v0.2.5).
- Release assets verified by live GitHub read-back: `syntax.apk`, `syntax-update.json`, and `release-evidence.txt`.
- APK size: 2,689,884 bytes.
- APK SHA-256: `4826eac2118f23ec77c5c3620a6fc06c6a412867d4be2033040451b1df00f1c4`.
- Manifest asset name is the exact updater-required name `syntax-update.json`.
- The user's screenshots show SYNTAX 0.2.4 discovering 0.2.5 and reporting the publisher signature valid, followed by the Package screen showing installed version **0.2.5 (code 7)**. This is owner-reported physical-device update evidence.
- This proves the 0.2.5 update path worked on the user's phone. It does **not** prove future release publishing is automated. Manual release-asset attachment was required for 0.2.5, and eliminating that manual step is Device 2's new milestone.

### Device 2 Diagnostics baseline

- Repository: `PeareMichael/Syntax-plugin-foundation`.
- PR #4 remains open, draft and unmerged: [Universal Plugin Foundation PR #4](https://github.com/PeareMichael/Syntax-plugin-foundation/pull/4).
- Latest fully documented Diagnostics/SDK security checkpoint: source/test head `6d7e2d6fa4e38102c44038a261e0b815b92b2fac`, CI run [#335 / 52193280360](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52193280360), **163 passed, 0 failed, 0 skipped**.
- A newer successful contract-conformance run was observed on head `59eb7e139423a59e6227df21a5bf116bbe206313` (run `52193478068`). Reconcile its exact changes and test totals before using it as the new baseline.
- Diagnostics package SHA-256 previously recorded: `10f76edc7c5ac7a302d4f397ee54be6b4e9b3d3806cdb326a289210f52f4ce0c`.
- The Diagnostics package remains placeholder-signed, publisher trust is not evaluated, host testing is blocked, and `hostInstallable=false`. Do not describe it as production-trusted or host-accepted.

### Device 1 host baseline

- Repository: `PeareMichael/Syntax`.
- Device 1 PR #27 remains open, draft and unmerged: [PR #27](https://github.com/PeareMichael/Syntax/pull/27).
- Live PR head read-back: `1e3e5adffa6072162772dd98fc839c2554fc492c`. The PR description contains an older head reference; always use the live PR API head, not stale text in the description.
- Device 1 PR #20 remains open, draft and unmerged: [PR #20](https://github.com/PeareMichael/Syntax/pull/20).
- Latest recorded compatibility finding: host descriptor/API is 0.1.0-draft / API 1.0.0 and does not expose `diagnostics.report.present@1`; Device 2 Diagnostics requires API 1.1.0. Recheck the exact live PR source before acting.
- **Matched Gate B is not ready.** No speculative adapter, contract downgrade, capability substitution, or weakening of the Diagnostics package profile is permitted.

## 3. Milestone map

| Milestone | Owner | Outcome | Exit condition |
|---|---|---|---|
| **SY-UPD-01 — Automated self-update publishing** | Device 2 implementation; Device 1 review/authority | A signed APK and matching signed manifest are built, validated and attached to a GitHub release by a repeatable workflow, without manual file uploads | Exact-head workflow evidence proves artifact generation, signature/digest checks, correct asset names and successful release-asset publication through an explicitly approved trigger |
| **SY-DIAG-01 — Diagnostics host review and compatibility resolution** | Device 1 | Device 1 independently reviews the Diagnostics package, schema, security claims and Device 2 evidence; resolves the API/capability mismatch through the accepted contract process | Written review, exact package and schema pins, host gap list, and explicit contract decision recorded |
| **SY-DIAG-02 — Host Diagnostics implementation** | Device 1 | Host implements only the accepted Diagnostics API/capability, consent, invocation, validation, sanitisation, provenance and storage behaviour | Host-side tests pass against pinned positive/negative fixtures; no simulated plugin test is counted as host execution |
| **SY-DIAG-03 — Matched Gate B / real integration** | Device 1 acceptance authority; Device 2 plugin support | Ordinary Diagnostics package completes the real host-controlled install/run/report/stop/remove lifecycle | Exact package digest and commits frozen; real host evidence and negative-path results pass; blockers explicitly closed |
| **SY-REL-02 — First automated future release rehearsal** | Device 2, reviewed by Device 1 | A later version is published using the automated workflow, with no manual asset upload | Approved test release is discoverable by the installed updater; exact APK/manifest/signature/hash/version checks pass |

SY-UPD-01 is the immediate next milestone. Device 1 can progress SY-DIAG-01 in parallel.

## 4. Device 2 — Automated self-update publishing workstream

**Repository boundary:** Device 2 may implement the workflow on a dedicated Device 2 branch in `PeareMichael/Syntax` because the publishing pipeline is part of the Android host/release repository. Device 2 must not modify Device 1's active development branch or production release state directly. Device 1 reviews the resulting branch/PR and retains host/release acceptance authority.

### Phase U0 — Baseline audit and pipeline map

- [ ] Re-read the current self-update workflow, manifest generator, signature verifier, updater asset-name requirements, release metadata and version rules.
- [ ] Audit the successful v0.2.5 build workflow/run and current release assets.
- [ ] Identify the exact signing identity and secret references without reading, printing, exporting or changing secret values.
- [ ] Map the current manual steps and identify which can safely become workflow steps.
- [ ] Define least-privilege GitHub permissions, branch/tag filters, artifact retention and failure behaviour.
- [ ] Record exact baseline commit, workflow files, secret *names only*, required approvals and risk controls.

**Exit:** A reviewed automation design and test plan; no secret changes and no release mutation.

### Phase U1 — Build and validate signed release bundle

- [ ] Reuse the existing verified Android build/signing path; do not create a parallel signing identity.
- [ ] Generate the APK and signed `syntax-update.json` from the same immutable version/build inputs.
- [ ] Enforce version name, version code, package ID, signing certificate, manifest signature, APK SHA-256 and APK size consistency.
- [ ] Enforce the exact updater asset filename `syntax-update.json` and canonical APK asset name `syntax.apk`.
- [ ] Generate a concise release evidence/provenance file containing non-secret metadata and exact commit/run/digests.
- [ ] Fail closed if signing, manifest generation, signature verification, digest matching, version monotonicity or filename checks fail.
- [ ] Upload a single versioned workflow artifact for review before any release publication.

**Exit:** Reproducible signed bundle and exact-head CI evidence; no external release created or changed by this phase.

### Phase U2 — Automated GitHub release asset publishing

- [ ] Implement a least-privilege workflow that attaches the validated APK, signed manifest and evidence file to the intended versioned release.
- [ ] Use a deliberate release/tag input and verify it matches the APK/manifest version and source commit.
- [ ] Require an explicit approval gate before public release creation/update or publication. A workflow dispatch alone must not bypass approval.
- [ ] Prevent accidental overwrite of an existing release or assets; define safe retry/idempotency behaviour.
- [ ] Ensure only the exact validated files are uploaded; reject duplicate/suffixed names such as `syntax.1.apk` or `syntax-update.3.json`.
- [ ] Never expose signing keys, tokens or secret values in logs, artifacts, release notes or generated evidence.
- [ ] Do not grant plugins or app runtime credentials to publish releases; publishing remains a host/repository workflow concern.

**Exit:** A controlled workflow can publish the validated release assets without manual file upload, while preserving explicit approval and least privilege.

### Phase U3 — End-to-end release rehearsal and handoff

- [ ] Run the workflow on an approved non-production/test tag or an explicitly approved release rehearsal.
- [ ] Read back the release through GitHub API and verify exact asset names, sizes, digests and URLs.
- [ ] Download the published manifest and APK and independently re-verify signature, digest, package identity and version metadata.
- [ ] Run workflow negative tests: mismatched tag/version, missing signing material, invalid signature, wrong digest, duplicate asset, insufficient permissions, failed upload and retry.
- [ ] Demonstrate the installed updater can discover the rehearsal release where a separate device check is explicitly approved.
- [ ] Document operator trigger steps, approval gates, rollback/retry and recovery instructions.

**Exit:** Device 2 hands over a repeatable workflow, exact run evidence and operator guide; Device 1 reviews and accepts it. No future public release is implied by milestone completion.

### Device 2 non-negotiable boundaries

- No reading or changing secret values; no new key generation, key rotation, trust-root change or publisher enrolment without Device 1/user approval.
- No public release, production tag, deployment, merge or signing-identity change without the applicable explicit approval.
- Do not change updater runtime security rules merely to make the workflow pass.
- Do not edit Device 1's active PR/branch. Use a dedicated branch and draft PR.
- Keep all automation in GitHub Actions/repository workflows; no plugin receives release credentials or general GitHub write authority.
- Device 1 reviews workflow permissions, trigger conditions, signing provenance and exact release assets before acceptance.

## 5. Device 1 — Diagnostics review and host continuation

### Phase D0 — Re-audit and independently review Diagnostics

- [ ] Fetch the live Device 2 PR #4 head and current successful CI run(s); reconcile the newer run after CI #335.
- [ ] Read the exact Diagnostics source, package manifest, capability request, package digest/provenance, report schema, semantic validator, privacy fixtures and publisher-interface contract.
- [ ] Verify the package is still placeholder-signed and hostInstallable=false; do not infer trust from plugin-side CI.
- [ ] Re-read Device 1 PR #27 and PR #20 live heads; map actual host descriptor, API version, capability catalogue, broker registry and report path.
- [ ] Reconcile the API 1.0.0 versus API 1.1.0 mismatch and missing `diagnostics.report.present@1` capability/handler.
- [ ] Produce a review matrix: accepted as-is, change required in Device 2, change required in Device 1, owner decision required, or blocked.
- [ ] Preserve all negative privacy cases and the rule that report contents are host-generated/host-controlled and never leaked back into plugin code.

**Exit:** Exact pinned review, host/plugin delta matrix and ranked implementation actions; no contract downgrade or speculative adapter.

### Phase D1 — Contract decision and host interface readiness

- [ ] Prepare the concrete production contract decision for the owner, with compatibility impact and migration risks.
- [ ] Do not migrate the production host contract or publish a new accepted pin until the user explicitly accepts the proposed contract.
- [ ] While awaiting a decision, continue contract-independent host security, lifecycle, persistence and test work that does not falsely claim Diagnostics compatibility.
- [ ] Once accepted, pin the same descriptor, schemas, capability catalogue and fixtures in the two repositories through reviewed, versioned changes.
- [ ] Ensure Device 1 remains the sole host contract authority and Device 2 remains the consumer/plugin implementer.

**Exit:** One explicitly accepted and reproducibly pinned contract, or a documented owner decision still pending. No silent migration.

### Phase D2 — Host Diagnostics implementation

- [ ] Implement the accepted host capability/handler in the actual SYNTAX host broker and registry.
- [ ] Enforce host-side permission grant/deny/revocation and request bounds; plugin declarations are not authority.
- [ ] Generate the report from host-owned sources, validate against the pinned schema and semantic/privacy rules, redact sensitive values and attach provenance.
- [ ] Store report content in host-controlled storage; return only an opaque report ID/accepted acknowledgement to the plugin.
- [ ] Add host tests for valid overview/detail, invalid schema, raw-log leakage, unknown fields, false redaction claims, count mismatch, unverified update claims, sensitive display-name text, denied/revoked capability, malformed requests, timeouts and storage failures.
- [ ] Ensure publisher/report interfaces remain host-internal, allowlisted, local-first, consent-bound and idempotent. No plugin credentials or direct plugin network authority.
- [ ] Preserve existing PMS/browser/updater behaviour and approved UI.

**Exit:** Exact-head host tests prove the real host path and fail-closed privacy/permission behaviour. Compilation alone is not execution evidence.

### Phase D3 — Matched Gate B and real integration

- [ ] Freeze exact Device 1 and Device 2 commits, accepted contract/schema/fixture versions and Diagnostics package digest.
- [ ] Device 1 independently verifies publisher trust and package admission; no placeholder signature may pass production trust.
- [ ] Install Diagnostics through the actual PMS, with explicit consent and capability decision.
- [ ] Run it through the actual host runtime/broker/session.
- [ ] Verify host report generation, validation, privacy filtering, provenance and storage.
- [ ] Verify start, bounded interaction, stop, disable, revoke, remove and restart/persistence behaviour.
- [ ] Run tampered package, untrusted publisher, unsupported contract, malformed request, timeout, privacy-negative report, crash/recovery and failed-removal cases.
- [ ] Classify each result PASS / FAIL / BLOCKED / NOT RUN and cite exact host/plugin CI and runtime evidence.

**Exit:** Matched Gate B accepted by Device 1 with exact evidence. Local SDK simulations are not real host acceptance.

## 6. Joint sequencing and handoffs

1. Both devices begin with fresh audits of their own assigned work.
2. Device 2 prioritises U0 and U1, then U2/U3. Device 1 prioritises D0 and D1 in parallel.
3. Device 1 provides Device 2 with review findings on the current updater workflow and release security boundaries; Device 2 provides Device 1 with Diagnostics review inputs only when requested.
4. Device 2's updater work is delivered as a dedicated branch/PR in `PeareMichael/Syntax`; Device 1 reviews and retains final authority. The Device 2 plugin-foundation repo remains separate and PR #4 stays draft/open/unmerged unless separately approved.
5. Device 1 does not wait for update automation to complete before continuing Diagnostics review.
6. Device 2 does not take over host Diagnostics implementation or host trust decisions.
7. After SY-UPD-01, Device 2 may support Device 1's Diagnostics plugin-side fixes and compatibility tests without crossing host ownership.
8. After SY-DIAG-03, both devices can prepare the broader PMS end-to-end and owner-device acceptance stages.

## 7. Shared acceptance and governance

- Preserve separate repositories and dedicated branches/PRs; no wholesale repository merge.
- Keep existing draft PRs open and unmerged unless the user explicitly approves merge.
- No production contract migration without explicit user acceptance.
- No secret value access, key rotation, trust-root change, publisher enrolment or signing identity change without explicit approval.
- No public release, deployment or external publication without explicit approval.
- No APK build/signing outside the already approved workflow scope without separate explicit approval.
- No emulator.
- No claims of real host execution from plugin simulation, source compilation or CI-only tests.
- Every result records exact repository, branch, commit, file paths, workflow run, test totals, artifact digest, contract/schema pin, approval and limitation.
- Read back every saved record and verify exact branch/path/commit before calling it authoritative.
- Routine implementation and test repair proceed autonomously; interrupt only for genuine blockers or required approvals.

## 8. Immediate next actions

### Device 2 — first
1. Audit current SYNTAX self-update workflow and v0.2.5 evidence.
2. Draft the automation architecture and threat/permission model.
3. Implement U1 signed bundle generation and fail-closed validation on a dedicated Device 2 branch.
4. Add exact-head workflow tests and handoff evidence.
5. Proceed to controlled asset publishing only behind explicit approval.

### Device 1 — first
1. Re-fetch Device 2 PR #4 and latest Diagnostics package/provenance/CI.
2. Re-fetch Device 1 PR #27 and PR #20 live heads and host API/capability source.
3. Complete the Diagnostics compatibility/security review matrix.
4. Prepare the owner contract decision; continue independent host work without downgrading or bypassing the contract.
5. Continue host Diagnostics implementation once the contract boundary is accepted.

**Next shared milestone after these parallel workstreams:** SY-UPD-01 accepted and SY-DIAG-01 review/contract decision completed; then Device 1 continues SY-DIAG-02/03 while Device 2 supports plugin-side qualification and fixes.


## 9. Autonomous execution and reporting policy — user instruction

**Both workstreams are to operate autonomously and continuously toward their assigned milestones, as quickly as safely and verifiably possible.**

This policy applies equally to Device 1 and Device 2 and takes precedence over any routine checkpoint/reporting pattern in earlier planning text.

### Autonomous execution

- Proceed through the phases and routine technical decisions without asking the user to select each next step.
- Independently inspect source, plans, evidence, dependencies and existing workflows; choose the fastest safe critical path.
- Batch related implementation work, reuse verified components, automate repeatable checks, integrate early and repair failures without waiting for user direction.
- Continue from the latest verified checkpoint after interruptions; do not restart completed work or voluntarily pause at intermediate checkpoints.
- Keep the two workstreams moving in parallel. Coordinate through concise repository records, PRs, commits and evidence rather than waiting for conversational handoffs.
- Device 1 may review Device 2's updater implementation while continuing Diagnostics work; Device 2 may support Diagnostics plugin-side fixes when that does not interrupt its updater milestone or cross Device 1's host authority.
- Do not treat the absence of a user message as a reason to stop routine in-scope work.

### No routine reports or wasted time

- **Do not produce or send reports at all unless the user explicitly asks.** This includes interim progress reports, status summaries, percentage updates, milestone-completion reports, routine handoffs and completion announcements.
- Do not interrupt the user for routine choices, ordinary technical sequencing, test repairs, documentation updates or non-blocking implementation decisions.
- Do not spend time producing conversational reports when that time can be spent implementing, testing, reviewing, documenting evidence or resolving blockers.
- Keep necessary project records current in the authoritative repository as part of the work; repository evidence is not a reason to send a chat report.
- Report in chat only when the user asks, when a genuine blocker requires user input, when an explicit approval is required, or when the assigned milestone is complete and a concise result/evidence handoff is useful.
- At milestone completion, record exact branch/commit, workflow/test evidence, acceptance status and limitations in the authoritative project records. Do not send a completion report unless the user explicitly asks.

### Hard stop / approval boundaries remain unchanged

Autonomy does not authorize:
- public release, deployment, publication or production distribution;
- merge, release tagging, irreversible external action or changing protected project state;
- reading, exposing, creating, rotating or changing signing secrets/keys or trust roots;
- publisher enrolment, package trust approval or signing-identity changes;
- production host API/contract migration or capability/security-policy weakening;
- paid commitments, credentials/security-sensitive access, legal commitments or physical-device installation;
- crossing Device 1 / Device 2 ownership boundaries or bypassing an explicit user approval.

When one of these boundaries is reached, continue all independent safe work and request only the specific approval or input that is genuinely required. Do not stop the entire workstream unnecessarily.

### Fastest-safe quality standard

Speed must be achieved by critical-path focus, parallel work, reuse, batching, automation and low-interruption execution — never by skipping security checks, weakening privacy, bypassing tests or claiming unverified outcomes. A milestone is complete only when its stated exit criteria and exact evidence are satisfied.

**Operating instruction:** Work continuously and autonomously toward SY-UPD-01 for Device 2 and SY-DIAG-01 → SY-DIAG-03 for Device 1. Produce no reports or routine chat updates unless the user explicitly asks; maintain evidence silently in the project records.

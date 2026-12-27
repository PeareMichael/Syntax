# SYNTAX — Parallel Device Completion & Joint Integration Plan
**Date:** 27 December 2026  
**Authority:** Device 1 master-plan repository  
**Device 1 repository:** `PeareMichael/Syntax`  
**Device 2 repository:** `PeareMichael/Syntax-plugin-foundation`  
**Purpose:** Divide the remaining SYNTAX PMS completion work across both devices so their independent deliverables reach integration readiness together, then complete a coordinated review and end-to-end verification.

## 1. Corrected project direction

The Universal Plugin Foundation Template is complete as a reusable local foundation and remains the shared standard for all future SYNTAX plugins. Universal Diagnostics is its first reference plugin.

**This does not mean Device 2 is finished.** The previous instruction to move Device 2 into maintenance-only mode is superseded. Device 2 must continue substantial plugin-side, SDK, packaging, compatibility, test and integration-preparation work. Device 1 and Device 2 are to progress in parallel and target a coordinated readiness checkpoint.

The goal is not to move Android host authority into Device 2. It is to split the remaining work by ownership so neither device waits idle and both sides are ready for joint integration.

## 2. Completion model

There are three checkpoints:

1. **Device 1 host-ready:** Android PMS, trust/admission, consent, installer, runtime and host-side Diagnostics/report handling are implemented and source/CI verified.
2. **Device 2 plugin-ready:** reusable template (already complete), SDK/plugin contracts, test plugins, Diagnostics, package tooling, compatibility matrix, conformance fixtures, reproducible handoff and plugin-side CI are complete.
3. **Joint integration-ready and accepted:** the exact Device 2 artifacts work through Device 1's real host-controlled flow, followed by regression review and separately approved APK/device acceptance.

Device 1 and Device 2 should close their independent readiness checklists at the same coordinated milestone. Neither is declared fully complete merely because its local tests pass. Joint integration is a separate shared stage and must be evidenced.

## 3. Ownership remains strict

### Device 1 — Android host authority
Repository: `PeareMichael/Syntax`

Device 1 alone owns:
- PMS screens/navigation and persisted plugin management records.
- Host contract authority and production contract pin publication after owner acceptance.
- Publisher identity verification, signature verification, trust roots and trust decisions.
- Host package admission and policy decisions.
- User consent UI and persisted consent.
- Capability grant/deny/revocation decisions and runtime enforcement.
- Secure package staging, atomic install/activation, rollback, disable and removal.
- Android host runtime, lifecycle, sessions, broker and dispatch.
- Host adapters, host-side Diagnostics invocation, report generation/validation/sanitisation/storage.
- Host integration/security tests and authoritative host evidence.

### Device 2 — plugin-side implementation and qualification
Repository: `PeareMichael/Syntax-plugin-foundation`

Device 2 owns:
- Universal template (complete baseline; preserve it).
- SDK, public plugin APIs and plugin-side lifecycle/message semantics.
- Manifest/package conventions and package build/inspection tooling.
- Minimal non-Diagnostics reference/test plugin.
- Universal Diagnostics as an ordinary template-based plugin.
- Plugin-side capability declarations and request handling.
- Report schema, privacy/redaction contract, fixtures and semantic validators.
- Host publisher/report interface specification and plugin-side conformance tests.
- Positive, negative, boundary, hostile-package, lifecycle and compatibility fixtures.
- Reproducible test package, digest, provenance and handoff reports.
- Compatibility automation and plugin-side CI.

Device 2 must not implement or claim host trust, host consent, Android installation authority, host runtime enforcement, host report storage or physical-device acceptance.

## 4. Device 1 remaining work package

| ID | Device 1 deliverable | Completion evidence |
|---|---|---|
| D1-01 | Recover current host branch/PR/HEAD and reconcile the current PMS source, strict ZIP preflight, trust store, consent and transaction journal | Exact branch/commit, PR inventory, changed-path map and current CI evidence |
| D1-02 | Resolve production contract proposal with Device 2; prepare the owner decision and publish one immutable host-authoritative pin only after explicit acceptance | Accepted contract version, exact source commit and schema/fixture blob hashes in both repos |
| D1-03 | Finish publisher identity and signature verification against host-controlled trust; define safe key lifecycle, rotation/revocation and recovery | Unit/security tests; no real publisher enrolment or trust-root change without approval |
| D1-04 | Complete the host admission decision after independent package, publisher, compatibility, policy and exact-consent checks | Tests prove every gate is independently enforced; eligibility review cannot itself admit a package |
| D1-05 | Complete secure installation transaction: private staging, atomic activation, crash recovery, rollback, disable and removal | Host tests for interruption, corrupt state, rollback idempotence and consistent cleanup |
| D1-06 | Complete actual host runtime, bounded broker/session, lifecycle, timeouts and dispatch | Host tests prove deny-by-default, no capability bypass, bounded messages, stop and revocation enforcement |
| D1-07 | Complete persisted PMS UI and management states, preserving existing SYNTAX browser/updater behaviour and approved layouts | UI/source tests and persisted-state tests; rendered/device checks remain later acceptance |
| D1-08 | Implement host-side Diagnostics invocation and host-owned report generation, validation, privacy filtering, provenance and storage | Host tests against Device 2's pinned schema and positive/negative fixtures |
| D1-09 | Complete host regression/security CI and exact-head evidence | Exact commit, workflow runs, test reports, all failures resolved or explicitly blocked |
| D1-10 | Prepare the integrated APK source candidate and release checklist | Source/CI ready; APK build/signing still requires separate explicit user approval |

**Current known Device 1 issue to carry forward:** the latest recorded PR #23 fingerprint utility increment had two failing JVM tests (165 total, 163 passed, 2 failed) due to strict Ed25519 algorithm-name recognition. Fix and rerun exact-head CI before counting this increment as passing. The latest known PR #23 head in the prior checkpoint was `9331331501b65bf6f0512e784aa0d1cd5ee9a81a`; re-fetch live state before acting.

## 5. Device 2 remaining work package

| ID | Device 2 deliverable | Completion evidence |
|---|---|---|
| D2-01 | Re-audit current branch/PR/HEAD and reconcile five-cycle records; explicitly identify completed local cycle work versus host-blocked acceptance | Cycle-by-cycle evidence ledger with exact commits, recommendations, tests, comparisons and blockers |
| D2-02 | Finish Cycle 3 host-handoff preparation: minimal non-Diagnostics plugin, exact package, lifecycle/interaction test plan, diagnostics/status visibility and failure cases | Reproducible test package and complete host test instructions; actual host lifecycle remains joint/Device 1 evidence |
| D2-03 | Finish Cycle 5 compatibility and hardening: compatibility matrix, version/contract checks, failure recovery, deterministic packaging, onboarding and handoff automation | Tests and reproducible reports across supported contract/package profiles |
| D2-04 | Harden SDK protocol/lifecycle surface against malformed host messages, timeouts, invalid inputs, duplicate/late responses, session closure and error leakage | Plugin-side unit/conformance tests, exact-head CI and negative fixtures |
| D2-05 | Complete reusable package toolchain against the finally accepted host package profile: canonical manifest, inventory, ZIP limits, deterministic bytes, inspection and digest/provenance | Positive, negative and boundary tests plus repeatable package SHA-256 |
| D2-06 | Complete Universal Diagnostics as an ordinary template-based plugin: request only the agreed diagnostics capability, foreground/request limits and safe acknowledgement semantics | Plugin-side conformance tests and exact package; no special host privilege |
| D2-07 | Finalise report v1 schema, privacy/redaction semantics, stable identifiers, valid/invalid fixtures and semantic validator | Schema validation, independent validator checks, privacy-negative tests and version pin |
| D2-08 | Finalise host-mediated publisher interface contract and simulated adapter conformance; keep all credentials and publication authority host-side | Contract tests for allowlisting, consent, privacy, size, idempotency and failure; explicitly simulated |
| D2-09 | Produce minimal example plus Diagnostics package from the same universal template, with full provenance and immutable handoff manifest | Exact source/contract/schema/fixture pins, package digests and CI evidence |
| D2-10 | Close all five improvement-cycle records honestly; do not call host-blocked install/execution passed | Each cycle has test → diagnose → recommendations-before-improvement → implementation → retest → comparison; blocked host tests remain blocked |

**Device 2 must continue active development.** The template itself is not to be redesigned without evidence, but the SDK, packages, examples, Diagnostics, compatibility and test/handoff layers still require work.

## 6. Paired work and dependency exchange

| Shared outcome | Device 1 contribution | Device 2 contribution |
|---|---|---|
| One compatible production contract | Lead host-authoritative proposal and owner-acceptance gate; publish immutable accepted pin | Delta analysis, compatibility impact, candidate schemas/fixtures and consumer conformance |
| Package compatibility | Implement host parser/preflight/admission checks | Implement matching package builder/inspector and hostile/boundary fixtures |
| Publisher identity | Own identity proof, signature verification and trust decisions | Define publisher statement format, key/fingerprint test vectors and package-side validation only |
| Consent/capabilities | Own consent UI/store and grant/deny/revoke enforcement | Declare requested capabilities and supply expected/denied/revoked protocol cases |
| Install/runtime | Own secure installation, rollback, runtime, broker and lifecycle enforcement | Supply minimal plugin, lifecycle client behaviour, test vectors and failure/recovery scenarios |
| Diagnostics | Own host invocation, native report generation, sanitisation, validation and storage | Own Diagnostics plugin, schema, redaction contract, fixtures and plugin-side conformance |
| Reporting/publishing | Own host storage and any authorised host-mediated publisher | Own interface specification and simulated conformance; no plugin credentials |
| Final qualification | Host CI and host-side security evidence | Plugin CI, package digest, conformance and reproducible handoff |
| Joint integration | Execute the actual host-controlled path | Supply exact candidate package and diagnose plugin-side failures |

A dependency exchange must be versioned and read back in both repositories. Neither side should silently change the other side's contract or source.

## 7. Coordinated finish gates

### Gate A — Device 1 host-ready
- [ ] Host package and publisher checks are complete.
- [ ] Trust, admission and consent remain separate and enforced.
- [ ] Installation, rollback, runtime, broker, capabilities and removal are complete.
- [ ] PMS records/UI are integrated and persistent.
- [ ] Host-side Diagnostics/report handling is ready.
- [ ] Exact-head host CI and security regression evidence pass.

### Gate B — Device 2 plugin-ready
- [ ] Universal template baseline preserved.
- [ ] SDK/API and lifecycle hardening complete.
- [ ] Minimal non-Diagnostics plugin and Universal Diagnostics both conform to the same template.
- [ ] Cycles 1–5 evidence is complete; host-dependent portions are explicitly marked blocked until joint testing.
- [ ] Package builder/inspector matches the accepted host package profile.
- [ ] Report schema/privacy fixtures and publisher interface conformance are complete.
- [ ] Exact reproducible packages, digests, pins and handoff report are ready.
- [ ] Exact-head plugin-side CI passes.

### Gate C — joint integration and review
Only after Gates A and B are ready:
1. Freeze and record both exact commits and the accepted contract/schema/fixture pins.
2. Exchange and verify the exact package digest and provenance.
3. Review the cross-repository source/contract/API/package/security deltas.
4. Run the actual host-controlled sequence: package intake → validation → publisher trust → admission → consent/capability decision → install → start → bounded interaction → Diagnostics → host report validation/storage → stop → disable/remove.
5. Run negative cases: malformed/tampered package, untrusted publisher, unsupported contract, denied/revoked capability, malformed messages, timeout, crash/recovery, report privacy violation and failed removal.
6. Repair issues on the owning device and repeat affected tests.
7. Record one joint acceptance report with PASS / FAIL / BLOCKED / NOT RUN and exact evidence.

### Gate D — owner-device acceptance
- No emulator.
- No APK build/signing without separate explicit approval.
- After an approved APK exists, the user personally tests it on the Galaxy A14 (Android 15).
- Device acceptance remains separate from both repositories' CI and joint source integration.

## 8. Synchronisation rule

The target is **matched readiness, not artificial equal percentages**. Estimate effort from remaining evidence-backed tasks and dependencies. Device 2 should work ahead on independent plugin-side tasks while Device 1 closes host foundations. Device 1 should publish stable interface decisions early enough for Device 2 to test against them. Rebalance work only within ownership boundaries.

If one device finishes its independent checklist first, it supports the other through review, fixtures, compatibility diagnosis and test repair; it does not take over the other's security or platform authority.

The two devices are declared ready together only when Gate A and Gate B both pass. Gate C is then a dedicated joint integration/review stage, not hidden inside either local completion percentage.

## 9. Approval and evidence boundaries

- Preserve separate repositories, branches and PRs. No wholesale repository merge.
- Keep PRs draft/open/unmerged unless explicit merge approval is given.
- No production contract migration without explicit owner acceptance.
- No real key enrolment, trust-root changes, production signing, package admission/install or capability grants without the required explicit approval.
- No APK build/signing, physical-device test, release, deployment or external publication without applicable explicit approval.
- No emulator.
- Never treat local simulation, package creation, instrumentation-source compilation or plugin-side CI as real Android host execution.
- Record exact repository, branch, commit, paths, CI run, test totals, artifact digest, contract pin and limitations.
- Read back every saved record before claiming it is authoritative.

## 10. Baseline correction

The earlier Device 2 baseline statement that Device 2 should move into maintenance-only mode is superseded by this plan. The completed template remains a fixed foundation baseline; Device 2 itself remains an active development workstream until Gate B and then Gate C are satisfied.

**Current known checkpoint:** Device 2 SDK suite previously passed 99/99 at commit `b8f53aa953c26c10e36617028c460097fee76862`, CI run [52032005841](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52032005841). This result applies only to that exact tested commit. Re-verify current live branch and CI before claiming present-head status.

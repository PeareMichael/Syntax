# SYNTAX Plugin Host — Contract Reconciliation Record

**Date:** 26 December 2026  
**Workstream:** Device 1 — plugin host preparation  
**Status:** Evidence-backed reconciliation proposal; no contract migration accepted  
**Working branch:** `device-1/plugin-contract-reconciliation-2026-12-26`  
**Base branch:** `integration/syntax-unified-baseline`

## 1. Decision summary

Preserve both existing immutable contract baselines. Do not copy Device 2's 0.2.0 descriptor, catalogue, schemas, fixtures or diagnostics protocol into the current host branch until the owner completes a compatibility review and explicitly accepts a new host pin.

The current branch is still on contract 0.1.0-draft / host API 1.0.0. Device 2 consumes the immutable 0.2.0-draft / host API 1.1.0 snapshot from the exact source commit below. Matching protocol major version and overlapping schema paths do not establish compatibility.

This record is a documentation-only preparation step. It does not approve a runtime, dependency, package installer, publisher trust, APK build, signing, device installation, merge or release.

## 2. Verified source evidence

| Item | Current host integration baseline | Device 2 accepted pin |
|---|---|---|
| Repository | `PeareMichael/Syntax` | `PeareMichael/Syntax` source, consumed by `PeareMichael/Syntax-plugin-foundation` |
| Ref | `integration/syntax-unified-baseline` | immutable source commit `293baa3555d3292b93427fbc203b01d3415c805f` |
| Descriptor blob | `7bd84c02b187a9d630e8c868b68c4be8d67f4e85` | `c51570073d5c203ca487093b20516d99e6742e97` |
| Contract | `syntax.plugin-host 0.1.0-draft` | `syntax.plugin-host 0.2.0-draft` |
| Host API | `1.0.0` | `1.1.0` |
| Capability catalogue | `1.0.0-draft` | `1.1.0-draft` |
| Fixture set | `0.1.0-draft` | `0.2.0-draft` |
| Runtime declaration | `syntax-js-sandbox`, proposed/unverified | same identifier, proposed/unverified |

Additional verified source files:

- Current host capability catalogue blob: `801743cb9babc85a8eec833cae999f2653a77db6`.
- Accepted 0.2 capability catalogue blob: `e19afc4901904523f428f039ab697fdc62e4c095`.
- Accepted diagnostics specification blob: `4f3c7be37d9a9c7bfb303397491edb600cb6ae0d`.
- Device 2 immutable consumer snapshot branch: `contract/0.2.0-draft-snapshot`.
- Device 2 handoff records the exact host source commit as `293baa3555d3292b93427fbc203b01d3415c805f`.

The earlier host status record reviewed `implementation/android-browser-foundation` at `9992ce08b83fcef5e25634d68d5fbcdb9018c65b` and independently documented the same 0.1.0 versus 0.2.0 mismatch. This is corroborating evidence, not a substitute for checking the current head of every candidate branch before implementation.

## 3. Concrete 0.2.0 delta requiring review

The 0.2.0 catalogue adds one capability:

- ID/version: `diagnostics.report.present` v1.
- Default grant: false.
- Purpose: ask the host to display a host-generated, privacy-filtered diagnostics report.
- Data boundary: report contents are not returned to plugin code.
- Copy/export: user-initiated host-owned actions only.

The corresponding draft specification constrains invocation to an explicit foreground plugin launch, allows at most one report request per launch, requires dispatch-time capability checks, and prohibits background or automatic collection. The report is read-only and excludes browsing history, URLs, cookies, credentials, file paths, plugin storage, source code, raw exceptions and other sensitive data.

This is an additive contract feature, but it still changes the descriptor, catalogue, fixture-set version and host API pin. It must not be treated as a no-op version bump.

## 4. Required compatibility review

Before creating a new immutable host pin, Device 1 must:

1. Review the full 0.2.0 descriptor, protocol/schema set, catalogue, fixtures, package specification and diagnostics report specification at the exact source commit.
2. Compare every changed file against the current host baseline and identify semantic changes, not just JSON differences.
3. Confirm that diagnostics remains default-deny and that report data never crosses the plugin protocol boundary.
4. Review foreground-launch binding, one-request limit, dispatch-time revocation, host-owned native rendering, Copy/Export consent and privacy exclusions.
5. Confirm that the capability is represented consistently in the descriptor, catalogue, schemas, protocol rules and positive/negative fixtures.
6. Record migration/compatibility impact for existing 0.1.0 plugins and host consumers. Do not claim forward or backward compatibility without tests.
7. Run the host-owned Draft 2020-12 schema, semantic, fixture and independent-validator checks against the proposed candidate.
8. Record threat/privacy review and owner decision.
9. Only after acceptance, publish a new immutable host contract snapshot and give Device 2 the exact source commit and fixture blob SHA to consume.

No Device 2 copied contract files or immutable pins are to be edited by Device 1.

## 5. Safe host-preparation work after the pin is selected

The canonical two-device plan defines the next dependency-ready host-side stage as a JVM-testable contract consumer/simulator, followed by exact fixture-consumption tests and a pinned artifact-consumption interface.

Preparation requirements:

- Keep the simulator separate from production Android runtime code.
- Consume the exact accepted descriptor, schemas and fixture set by immutable source pin.
- Test request/response shape validation, unknown methods/fields, malformed messages, unsupported versions, duplicate/outstanding request IDs and method/result correspondence where defined by the pinned contract.
- Exercise default-deny capability decisions and revocation semantics as contract tests; do not represent simulator decisions as OS-enforced permissions.
- Clearly label the simulator as a test harness, never a production sandbox or Android runtime.
- Make cross-repository CI consume an explicitly selected immutable Device 2 artifact and verify its digest; never use a floating latest branch.
- Fail closed if either repository's contract commit, fixture version or fixture blob SHA differs from the recorded pin.

Do not start implementation against a guessed or mixed contract. The host simulator's first commit must pin exactly one accepted contract baseline.

## 6. Production implementation boundary

The current records do not establish production package admission, publisher trust, isolated runtime, host broker, lifecycle enforcement, manager UI or a real test-install/removal path. Experimental runtime branches are evidence for future review only; they are not accepted production baselines.

The safe implementation order remains:

1. Accepted contract and threat model.
2. Defensive ZIP admission and bounded extraction.
3. Publisher identity/trust design and signature verification.
4. Explicit host consent and default-deny capability enforcement.
5. Isolated runtime with device-proven termination/resource controls.
6. Session-bound broker with deadlines, cancellation and dispatch-time checks.
7. Host-owned lifecycle, recovery, update/rollback and uninstall.
8. Host manager/consent/diagnostics UI.
9. Cross-repository simulator and artifact compatibility gate.
10. Real host integration and device evidence, only through separately approved test/build gates.

No plugin code may execute during package admission. Website JavaScript receives no plugin API or general-purpose native bridge.

## 7. Verification and change-control record

- [x] Recovered the canonical two-device ownership and contract-change rules.
- [x] Read the current integration-branch host descriptor and capability catalogue.
- [x] Read the accepted 0.2.0 source descriptor, catalogue and diagnostics specification.
- [x] Confirmed the exact contract/API/catalogue/fixture version mismatch.
- [x] Created this isolated Device 1 reconciliation work branch from `integration/syntax-unified-baseline`.
- [x] Full 0.1.0-to-0.2.0 descriptor/schema/protocol/fixture/package semantic diff recorded in the companion review documents.
- [x] Pinned Python, independent Ajv, RFC 8785 and hostile ZIP reference validation passed on the authority and copied Device 2 snapshot (82 Python checks; 10 positive/3 negative Ajv fixtures; six JCS reference and 26 number vectors; 44 hostile ZIP vectors).
- [ ] Threat/privacy review and explicit owner acceptance.
- [ ] New immutable host contract pin.
- [x] Isolated JVM contract consumer/simulator prepared against the exact test-harness pin; 19 CI tests pass. This is not production host integration.
- [x] Initial cross-repository immutable snapshot parity gate: complete `contracts/` and `schemas/` path/blob parity plus selected independent validator/tool blob checks passed again in [run 52001497267](https://github.com/PeareMichael/Syntax/actions/runs/52001497267) on PR head `8d40791b5ef939688881546cce1112ade1697344`.
- [ ] Broader versioned artifact-consumption interface and runtime integration remain future work.

No application source, production dependency, locked UI/layout, signing configuration, immutable Device 2 pin, APK or release artifact was changed. A dedicated read-only CI workflow was added for the isolated JVM test module only. No APK was built; no merge, signing, installation, publication or deployment was performed.

## 8. Next action

Complete the full 0.1.0-to-0.2.0 schema/protocol/fixture semantic diff and record a compatibility decision. If the review confirms the 0.2.0 diagnostics extension is safe and internally consistent, prepare a proposed new immutable host pin for owner acceptance. Until then, keep the host simulator implementation queued rather than binding it to an ambiguous contract.

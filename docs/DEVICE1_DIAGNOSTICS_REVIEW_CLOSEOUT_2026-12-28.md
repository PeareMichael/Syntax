# Device 1 — Universal Diagnostics host review closeout

**Date:** 28 December 2026  
**Repository:** `PeareMichael/Syntax`  
**Review branch:** `device-1/diagnostics-review-closeout-2026-12-28`  
**Review base:** `0cf4ab1b67ed26cc9e3b71986d011105ad0033a1`  
**Related host PR:** [#27](https://github.com/PeareMichael/Syntax/pull/27) — open, draft, unmerged  
**Related contract proposal:** [#20](https://github.com/PeareMichael/Syntax/pull/20) — open, draft, unmerged

## 1. Disposition

**SY-DIAG-01 — Device 1 Diagnostics review and compatibility resolution: REVIEW COMPLETE.**  
**Diagnostics production integration / matched Gate B: BLOCKED BY THE ACCEPTED CONTRACT BOUNDARY.**

The owner-approved Option A decision dated 28 December 2026 is controlling:

- Retain `syntax.plugin-host 0.1.0-draft`.
- Retain Host API `1.0.0`.
- Retain capability catalogue `1.0.0-draft`.
- Retain the existing production package-acceptance profile.
- Do not add `diagnostics.report.present@1`, its API 1.1.0 method, the proposed Diagnostics report schema/provider/UI, or Device 2's stricter package rules to the production host under this decision.

This review does not reopen or reinterpret that decision. Contract-independent host security, lifecycle, package and test work may continue.

## 2. Exact Device 1 host pins reviewed

Source was read from PR #27 head `0cf4ab1b67ed26cc9e3b71986d011105ad0033a1`.

| Host artifact | Exact blob | Finding |
|---|---|---|
| `contracts/host-contract.json` | `7bd84c02b187a9d630e8c868b68c4be8d67f4e85` | Host contract 0.1.0-draft; API 1.0.0 |
| `contracts/plugin-capabilities.json` | `801743cb9babc85a8eec833cae999f2653a77db6` | Catalogue 1.0.0-draft; Diagnostics capability absent |
| `app/src/main/java/com/pearemichael/syntax/plugin/PluginCapabilityCatalog.java` | `f1286cc85887952fe332deea1056429775719736` | Closed supported-capability set; Diagnostics absent |
| `app/src/main/java/com/pearemichael/syntax/plugin/PluginHostOperationBroker.java` | `795eba0aa6b32394cb096bd05fd0941b89acd7ea` | Closed API 1.0.0 method allowlist; Diagnostics unavailable |
| `app/src/main/java/com/pearemichael/syntax/plugin/PluginHostHandlerRegistry.java` | `f15ae731b177e6d3af0a7b030f00e2239689cd73` | Host handlers cover panel, private storage and health summary; no Diagnostics report handler |

The host broker tests include explicit protection that a Diagnostics handler cannot be registered before contract acceptance, and that the Diagnostics method remains unavailable under the current allowlist.

## 3. Exact Device 2 consumer review

Device 2 repository: `PeareMichael/Syntax-plugin-foundation`.

- Current PR #4 head: `c50873187d3100d4b48b048fe856d2c5425ea0d7` (open, draft, unmerged).
- Exact tested source/test head: `52e9c9e27738492019c20918807de096bb0ce168`.
- Exact-head CI #350: [run 52201500704](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52201500704) — **SUCCESS, 169 passed, 0 failed, 0 skipped**.
- Comparison of tested head to current PR head: eight commits, eight documentation/provenance files only; no source, test, workflow, schema or package-tool changes after the tested source head.
- Candidate host descriptor: `syntax.plugin-host 0.2.0-draft`, Host API `1.1.0`, capability catalogue `1.1.0-draft`.
- Candidate Diagnostics capability: `diagnostics.report.present@1`.
- Candidate Diagnostics manifest: `org.example.syntax.universal-diagnostics` version `0.1.0`, with minimum Host API `1.1.0`.
- Candidate contract descriptor blob: `c51570073d5c203ca487093b20516d99e6742e97`.
- Candidate capability catalogue blob: `e19afc4901904523f428f039ab697fdc62e4c095`.
- Candidate manifest blob: `319b084079dd6d680886638b2a221ef97396f7a4`.
- Candidate Diagnostics report schema blob: `88673b2d2ea34ca598b5c73837d7874bb7d58350`.
- Candidate package SHA-256 recorded in Device 2 provenance: `10f76edc7c5ac7a302d4f397ee54be6b4e9b3d3806cdb326a289210f52f4ce0c`.

### Trust and readiness limitations

Device 2's own provenance classifies the Diagnostics package as:

- Signature: `TEST_PLACEHOLDER_NOT_A_SIGNATURE`.
- Publisher trust: `NOT_EVALUATED`.
- Host test: `BLOCKED`.
- `hostInstallable=false`.

The 169 passing tests establish Device 2 contract, SDK/plugin-local, validator and package-tool evidence only. They do not establish Device 1 host admission, publisher trust, consent, Android installation, execution, report storage or physical-device acceptance.

## 4. Compatibility decision matrix

| Area | Review result | Device 1 action |
|---|---|---|
| Host/API version | Incompatible: 1.0.0 vs 1.1.0 | Retain approved 1.0.0 |
| Diagnostics capability/method | Not present in approved host | Keep unavailable; do not add adapter |
| Manifest inventory bound | Candidate reduces 200 files to 61 | Retain existing profile |
| Expanded package payload | Candidate reduces 50 MiB to 25 MiB | Retain existing profile |
| ZIP directory entries | Candidate forbids entries accepted by existing profile | Retain existing profile |
| ZIP data descriptors | Candidate forbids descriptors supported by existing profile | Retain existing profile |
| Diagnostics report schema/provider | Draft candidate only | No production implementation under Option A |
| Publisher trust | Candidate package uses placeholder signature | Must not admit or execute |
| Host report data | Existing sources have documented gaps | Do not fabricate unavailable values |
| SDK/CI evidence | 169 passing plugin-side tests | Accept as producer-side evidence only |

The narrower `health.summary.read` operation is not equivalent to the Diagnostics report capability and must not be substituted for it.

## 5. Device 1 exact-head validation

At host head `0cf4ab1b67ed26cc9e3b71986d011105ad0033a1`:

- Android/JVM workflow [52215425076](https://github.com/PeareMichael/Syntax/actions/runs/52215425076): **SUCCESS**.
- Inspected JUnit artifact: `syntax-browser-unit-test-reports.zip`, artifact ID `18017332879`, SHA-256 `bbf67657d414df7adcbe38ec737c4fc573e43d536ad94d71aedb3935501df484`.
- Parsed report: **350 tests across 29 suites; 0 failures, 0 errors, 0 skipped**.
- Focused suites: capability enforcer 19/19; host operation broker 23/23; runtime lifecycle controller 16/16; strict ZIP inventory preflight 29/29.
- Android instrumentation test sources compiled successfully.
- Plugin contract validation [52215425083](https://github.com/PeareMichael/Syntax/actions/runs/52215425083): **SUCCESS**, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- Release-pipeline source validation [52215432095](https://github.com/PeareMichael/Syntax/actions/runs/52215432095): **SUCCESS**, validating workflow YAML, pinned actionlint, embedded shell, ShellCheck and non-secret validator paths.

These workflows did not assemble or sign an APK, run an emulator, execute instrumentation tests, install or execute a plugin, or perform physical-device acceptance.

## 6. Remaining Device 1 work and gates

1. Continue contract-independent host hardening on the approved API 1.0.0 baseline.
2. Preserve deny-by-default capability checks, host-bound identity, package re-verification, lifecycle fencing, bounded broker resources and safe cleanup.
3. Keep the Diagnostics handler absent until a new explicit contract decision authorizes it.
4. Keep Device 2's placeholder-signed Diagnostics package out of production admission and execution.
5. Complete designated Android-device runtime/sandbox and PMS lifecycle acceptance when the physical device is available to the owner; CI source tests are not a substitute.
6. Keep matched Gate B and joint integration on HOLD until a trusted compatible package, accepted contract pins and real host/device evidence exist.

## 7. Workstream boundaries

The revised two-device plan assigns automated SYNTAX self-update publishing to Device 2. Device 1 retains Android host integration, security, Diagnostics host review and final host acceptance authority. This review does not dispatch signing or publishing workflows, access secrets, create a release, merge a PR, or deploy.

**No production API/capability migration, package-profile change, signing, installation, plugin execution, physical-device test, merge, release or publication was performed by this review.**

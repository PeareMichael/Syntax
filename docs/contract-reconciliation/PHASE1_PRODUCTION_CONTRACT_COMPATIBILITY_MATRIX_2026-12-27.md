# SYNTAX Phase 1 — Production Contract Compatibility and Breaking-Change Matrix

**Review date:** 27 December 2026  
**Owner/authority:** DEVICE_1 — `PeareMichael/Syntax`  
**Consumer reviewer:** DEVICE_2 — `PeareMichael/Syntax-plugin-foundation`  
**Status:** EVIDENCE REVIEW COMPLETE; DEVICE_2 CONSUMER REVIEW AND OWNER ACCEPTANCE PENDING  
**Decision boundary:** No production pin, contract migration, source integration or promotion is authorised by this document.

## 1. Authority and exact immutable baselines

The Device 1 master plan and canonical dual-device ledger remain authoritative. Phase 0 was closed as a baseline/audit gate only; Phase 1 is now active for comparison. This review does not supersede the master plan.

### Device 1 host baseline

- Repository: `PeareMichael/Syntax`
- Host product-source baseline branch: `fix/installer-retained-state-lifecycle`
- Exact branch HEAD rechecked: `0d3045c28aa98aa54447e26b4c11f8924f8a515a`
- Descriptor: `contracts/host-contract.json`, blob `7bd84c02b187a9d630e8c868b68c4be8d67f4e85`
- Capability catalogue: `contracts/plugin-capabilities.json`, blob `801743cb9babc85a8eec833cae999f2653a77db6`
- Fixture index: `contracts/fixtures/fixture-set.json`, blob `8f7fb7e18738bba74f39b3228fa608f25aae237c`
- Contract: `syntax.plugin-host 0.1.0-draft`; Host API `1.0.0`; capability catalogue `1.0.0-draft`; fixture set `0.1.0-draft`.
- Protocol `syntax.plugin/1`; manifest schema v1; package `syntax-plugin-zip/1`; runtime `syntax-js-sandbox/1` remains proposed/unverified.

The host contract baseline is the product-source branch above, not the canonical documentation/control branch. The separate Device 1 PR #22/#23 stack is still OPEN/DRAFT/UNMERGED and does not change this baseline.

### Device 2 immutable candidate

- Candidate authority repository: `PeareMichael/Syntax`
- Exact immutable candidate snapshot: `293baa3555d3292b93427fbc203b01d3415c805f`
- Reproducible validation pin used by the reference workflow: `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`
- Device 2 copied consumer snapshot branch: `PeareMichael/Syntax-plugin-foundation:contract/0.2.0-draft-snapshot`, exact HEAD `1f9d3233befd44851fcf4e8e934891b8f6a022ea`.
- The descriptor, catalogue, protocol schema, capability schema, manifest schema, publisher schema, fixture index, package specification and Diagnostics report specification blobs at the validation pin match the candidate snapshot's recorded core blob identities. The copied Device 2 branch was independently checked for the matching core contract blobs.
- Descriptor: `contracts/host-contract.json`, blob `c51570073d5c203ca487093b20516d99e6742e97`
- Capability catalogue: `contracts/plugin-capabilities.json`, blob `e19afc4901904523f428f039ab697fdc62e4c095`
- Protocol schema: `schemas/plugin-protocol.schema.json`, blob `08988e57d58188472b9187315e78401aa0d803e0`
- Capability schema: `schemas/plugin-capability-catalogue.schema.json`, blob `304502f5aecf701f39c58439dfda49576a1b7a7c`
- Manifest schema: `schemas/plugin-manifest.schema.json`, blob `b840bf6d00a87a78e21b5163f8fd1096f1254233`
- Publisher schema: `schemas/publisher-statement.schema.json`, blob `742c7201bb8c166fc371ec0af3db4c894140f49d`
- Fixture index: `contracts/fixtures/fixture-set.json`, blob `6cd090451842b570551f11acedbfa0e1605712de`
- Contract: `syntax.plugin-host 0.2.0-draft`; Host API `1.1.0`; capability catalogue `1.1.0-draft`; fixture set `0.2.0-draft`.
- Protocol remains `syntax.plugin/1`; manifest schema v1; package `syntax-plugin-zip/1); runtime `syntax-js-sandbox/1` remains proposed/unverified.

The 0.2.0 snapshot is immutable draft evidence, not an accepted production host pin.

## 2. Compatibility and breaking-change matrix

| Surface | 0.1.0 host baseline | 0.2.0 candidate | Compatibility / impact | Disposition |
|---|---|---|---|---|
| Contract descriptor | 0.1.0-draft | 0.2.0-draft | New immutable descriptor and fixture pin required; version string alone is insufficient. | Explicit migration/pin required. |
| Host API | 1.0.0 | 1.1.0 | Minor API increment, but candidate adds a new closed method/capability. Old hosts reject unknown method; no forward compatibility assumed. | Add cross-version tests; no automatic compatibility claim. |
| Protocol | `syntax.plugin/1` | Same major; adds Diagnostics request/result | Existing panel/storage/health envelopes and error codes remain. New request is unknown to 0.1.0 hosts and must fail closed. | Additive only for hosts implementing the new method; old host cannot provide Diagnostics. |
| Capability catalogue | 1.0.0-draft; 3 capabilities | 1.1.0-draft; adds `diagnostics.report.present@1` | New capability is default-deny. Existing three capability IDs/methods and explicit-absence list are preserved. | Safe design direction; host must implement consent and dispatch-time enforcement before use. |
| Diagnostics request/result | Absent | `detailLevel: overview\|detailed`; result `reportId` + `presentation: accepted` | Host-generated native report; no report model/data returned to plugin. Foreground, explicit user launch, one request per launch, dispatch-time grant check and revocation required. | Positive security boundary; currently specification-only. |
| Manifest schema | v1; `files.maxItems=200` | v1; `files.maxItems=61` | Tightens accepted payload inventory while retaining schema version 1. Packages with 62–200 payload files become invalid. | Breaking package acceptance restriction; host validator must change and tests must cover 61/62. |
| Publisher statement schema | Same blob; Ed25519 proposal | Byte-identical schema; Ed25519 proposal | Schema identity does not establish key enrolment, trust anchors, rotation, revocation or real signature verification. | No publisher trust acceptance. |
| Package format/profile | `syntax-plugin-zip/1`; 200 files, 50 MiB expanded; safe directory entries optional; data descriptors allowed when metadata agrees | Same format ID; 61 files, 25 MiB expanded; explicit directory entries forbidden; data-descriptor flag forbidden | Materially stricter acceptance profile under unchanged package major. Existing packages relying on removed allowances must be rejected or migrated. | Breaking profile change; host parser and fixtures must align. |
| Resource ceilings | Host source: 25 MiB archive, 5 MiB/file, 50 MiB total payload, 205 ZIP entries; manifest validator permits 200 payload files | Candidate profile: 25 MiB archive, 5 MiB/file, 25 MiB total payload, 64 total ZIP entries (61 payload + 3 metadata) | Host source does not yet enforce candidate's 61/25 MiB/64-entry limits. | Host implementation mismatch; block pin until aligned. |
| ZIP directory entries | Host prose says safe directory entries may be ignored; current inspector rejects directory entries | Candidate explicitly forbids directory entries | Current inspector behaviour is closer to candidate than host prose, but host docs and code disagree. | Correct host documentation and retain explicit negative test. |
| ZIP data descriptors | Current inspector accepts descriptor flag when local/central metadata and streamed descriptor agree | Candidate forbids descriptor flag | Candidate rejects an archive class current host inspector can accept. | Implement rejection and regression test before pin. |
| Fixture set | 6 positive, 4 negative-schema, 11 negative-semantic; 42 hostile-archive cases | 10 positive, 3 negative-schema, 3 negative-semantic; 44 hostile-archive cases | Four Diagnostics positives and two hostile cases are added, but nine previously indexed negative fixtures disappear (one schema, eight semantic). | Coverage regression/omission; restore or explicitly replace every omitted case before acceptance. |
| Runtime/security | Runtime identifier proposed/unverified; trust/installer/runtime gates open | Same runtime status; trust/installer/runtime gates remain open | Contract validation cannot prove sandbox isolation, host broker enforcement, trust or install transaction. | Keep implementation and device proof as separate acceptance gates. |
| Report/privacy | No Diagnostics host-report capability | Detailed host-generated allowlist, exclusions, copy/export controls | Stronger privacy design, but host native UI and report validation/storage do not exist in reviewed production stack. | Threat/privacy review and host implementation required. |

## 3. Concrete protocol and capability delta

The machine-readable 0.2.0 candidate adds exactly one capability to the existing catalogue:

- `diagnostics.report.present`, version 1, mapped to method of the same name, `defaultGrant=false`.
- Request parameters are closed: `detailLevel` is `overview` or `detailed`.
- Success result is closed: opaque `reportId` and constant `presentation=accepted`.
- The protocol result union adds `diagnosticsReportResult`.
- Lifecycle start granted-capability IDs and permission-changed capability IDs include the Diagnostics capability.
- Existing error-code enum is unchanged.
- The Diagnostics specification prohibits returning report content to plugin code; host owns data collection, native rendering, Copy and Export. Invocation is foreground/user-initiated and limited to one report request per explicit launch.

This is additive at the protocol-method level, but not transparent to an old host: the 0.1.0 method allowlist does not contain the new method and must reject it. The protocol major staying at 1 does not remove the need for exact descriptor/schema/fixture pinning.

## 4. Important host implementation mismatches found

The reviewed Device 1 draft source is PR #22 head `7de009992ab123d6a4daccb73d8f0699d3ba9b7a` plus PR #23 head `fec1df2bc60f653c30aedbd1cb4a502f59cf50ce`; both PRs remain open/draft/unmerged.

- `PluginPackageManifestValidator` blob `a714e148f85b47afeff3e41625e2b86b7f985129` still accepts up to 200 manifest payload files; candidate schema requires at most 61.
- `PluginStrictZipArchiveInspector` blob `8a92a1d90a51aa839b2906b45c67e351669b6b5c` has `MAX_ENTRIES=205` and `MAX_TOTAL_PAYLOAD_BYTES=50 MiB`; candidate profile requires at most 64 total ZIP entries and 25 MiB expanded payload.
- The same inspector accepts data descriptors when the descriptor and local/central metadata agree; candidate 0.2.0 forbids the data-descriptor flag.
- `PluginPackageDescriptor` blob `d878604fc70315e3c4d753f04e285ac4ed3eb27c` allows descriptor size up to 50 MiB while the inspector rejects archives above 25 MiB. This is an internal host-boundary inconsistency to reconcile.
- Host package documentation permits safe directory markers, while the current inspector rejects them. Candidate documentation forbids them.
- Host `PluginRecord` blob `479f9c1e050e638feaf9efe29e2995a6e49846c2` and `PluginPackageDescriptor` require a separate `packageName` field; the plugin manifest instead supplies immutable reverse-domain `id` and `publisher.id`, not `packageName`. The manifest validator binds `manifest.id` to `PluginRecord.id`, but a complete, explicit mapping/ownership rule for the extra host `packageName` field is not defined by the contract. Do not invent a manifest field or silently conflate publisher identity, plugin ID and host package metadata.
- Host manifest schema and candidate manifest schema differ only in the `files.maxItems` bound (200 to 61); publisher-statement schema blobs are identical. Protocol and capability schemas differ to add the Diagnostics method/capability.
- The host preflight path is not production admission: the current audit records `admitted=false`, no production atomic installer/rollback and no integrated runtime/broker. Therefore none of these source validators establishes actual plugin installation or execution.

## 5. Fixture inventory regression requiring disposition

The 0.1.0 fixture index references 4 negative-schema and 11 negative-semantic fixtures. The 0.2.0 index references 3 and 3 respectively.

The 0.2.0 candidate no longer indexes these prior negative cases:
- Schema: `manifest.invalid-runtime-pair.json`.
- Semantic: `manifest.invalid-path-trailing-slash.json`, `manifest.invalid-path-trailing-dot.json`, `manifest.invalid-path-reserved-device-name.json`, `manifest.invalid-path-case-collision.json`, `manifest.invalid-host-api-incompatible.json`, `manifest.invalid-host-api-maximum-exclusive.json`, `manifest.invalid-unknown-capability.json`, `manifest.invalid-unsupported-capability-version.json`.

The candidate snapshot's fixture tree also no longer contains several of these older files. The new 44-case hostile ZIP corpus and Diagnostics positives do not automatically replace manifest-semantic negative coverage. Before acceptance, Device 2 must either restore these fixtures or document each removal with an equivalent named, indexed test and expected rejection result. Add explicit boundary tests for 61/62 files, 25 MiB/over-limit expanded payload, directory entries and data descriptors.

## 6. Existing validation evidence and its limits

- Device 1 reference validation run [51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008): job `schema-and-fixtures` completed SUCCESS. Its log checks out candidate validation snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`, reports 82 Python checks, independent Ajv validation and 44 deterministic hostile ZIP vectors. The workflow identifies the corresponding source ref `293baa3555d3292b93427fbc203b01d3415c805f`.
- Device 2 copied-snapshot validation run [51709366395](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51709366395): job `contract-conformance` completed SUCCESS, checked out copied branch head `1f9d3233befd44851fcf4e8e934891b8f6a022ea`, and reports the same pinned candidate snapshot and 82 checks / 44 hostile vectors.
- These are successful schema, semantic/reference, Ajv/JCS and archive-corpus validation runs. Logs explicitly disclaim production ZIP extraction, cryptographic trust, production broker, plugin execution and Android runtime proof.
- Latest Device 2 PR #4 has since advanced to `116978af8577b0129f247fb04e1233375f2bcdfa`, 14 commits beyond the previously audited `d311a63c00bb05becb95c8e1840782062a407136`. The intervening diff touches SDK source/types/tests and progress/start documentation, not the immutable contract files. No push or pull-request workflow runs were returned for this latest PR head at review time. The immutable 0.2.0 snapshot branch remains separately pinned at `1f9d3233befd44851fcf4e8e934891b8f6a022ea`; do not treat the latest PR source head as a replacement contract pin.
- Device 1 PR #20 remains OPEN/DRAFT/UNMERGED at `7edd3331473f76f55c4aa02b848b81b4951a19e8`; it is an evidence-backed proposal, not owner acceptance or production migration.

## 7. Compatibility conclusions

1. The 0.2.0 Diagnostics extension is conceptually narrow and default-deny. Its request/result shape and report-data boundary are internally understandable and testable.
2. 0.2.0 is not a harmless version-only update. It adds a closed method/capability and materially tightens package acceptance under the same protocol major, manifest schema version and package format ID.
3. No forward/backward compatibility claim is justified by matching major IDs or passing candidate reference CI. A 0.1.0 host must reject the new Diagnostics method; candidate packages must be checked against the host API range and exact immutable contract pin.
4. The current Device 1 source does not yet enforce the 0.2.0 package bounds/data-descriptor rule, and the source model's `packageName` mapping remains unresolved.
5. The candidate fixture index has lost nine prior negative cases. This is a concrete acceptance issue, not merely missing documentation.
6. Publisher trust, production archive admission, install/rollback, runtime/broker enforcement, host Diagnostics rendering/report storage and physical-device proof remain unimplemented or unverified in the audited host stack.

## 8. Recommendation — not an approval

**Do not promote or pin the current 0.2.0 snapshot as the production contract yet.** Retain the existing 0.1.0 host baseline unchanged while the following bounded reconciliation is completed:

1. DEVICE_2 reviews this matrix and responds against the exact immutable candidate; restores or explicitly replaces the nine omitted negative fixtures; adds the package-boundary tests; and republishes a new immutable candidate snapshot only if contract files change.
2. DEVICE_1 resolves the `packageName` source mapping and aligns manifest validator, ZIP inspector, package descriptor limits and host package documentation with the proposed profile. Keep this as a review/implementation plan until owner acceptance; do not alter production contract files now.
3. Both devices run exact-pin cross-consumer tests for the 0.1.0 baseline and revised 0.2.0 candidate, including old plugin compatibility, unknown-method rejection, Diagnostics default-deny/revocation, package boundaries and fixture-index parity.
4. Complete the required threat/privacy, publisher trust, numeric-limit and runtime acceptance reviews. Keep production trust, installer, runtime and device acceptance distinct from reference contract tests.
5. Return the revised matrix and exact immutable file/blob pins for explicit owner acceptance. Only after that acceptance may Device 1 create a new production pin or approve a migration plan.

**Current Phase 1 status:** Contract surfaces compared and matrix recorded. DEVICE_2 consumer response, remediation, cross-consumer verification and explicit owner acceptance remain pending. No production pin or migration has been made.

## 9. Change and approval record

- Documentation-only review; no production contract descriptor, schema, fixture, app source, dependency, workflow, PR state, signing configuration, trust root, APK or release artifact changed.
- No merge, cherry-pick, contract migration, signing, publisher enrolment, APK build/install, external publication or deployment performed.
- Next action: DEVICE_2 independently reviews this matrix and returns a compatibility disposition; DEVICE_1 then updates the evidence and requests owner acceptance.

# SYNTAX Contract Validation Plan

Contract: syntax.plugin-host 0.1.0-draft
Protocol: syntax.plugin/1
Fixture set: syntax.plugin-contract/0.1.0-draft
Status: Initial credential-free schema/fixture validation is implemented. This covers the primary JSON/schema and selected semantic layers only; it does not implement package admission, archive parsing, publisher trust, broker/runtime or device validation.

This plan is normative for preparing contract acceptance evidence. The browser repository remains the single source of truth. A successful schema check is necessary but never sufficient for package admission or runtime trust.

## 1. Validation layers and order

1. Byte and JSON parsing: strict UTF-8; reject BOM; reject malformed JSON, duplicate object keys, invalid Unicode, excessive nesting and over-limit bytes before schema evaluation.
2. Schema conformance: validate all schemas against the official JSON Schema Draft 2020-12 meta-schema; validate every positive and negative fixture with a Draft 2020-12 validator. Enable format assertion explicitly for date-time; the format keyword must not be assumed to assert by default.
3. Semantic contract validation: apply cross-field and cross-file rules in §2.
4. Package/archive validation: validate raw ZIP structures and actual extracted byte inventory using the hostile corpus in §3.
5. Publisher trust: verify canonical statement, exact digest binding, signature bytes and trusted publisher state. Schema validity is not cryptographic trust.
6. Broker protocol: validate session binding, method/result correspondence, capability grant and revocation, request ordering, cancellation and deadlines.
7. Device/runtime: separately prove Android runtime availability, isolation, termination, quotas and recovery on each supported device class.

Each layer must fail closed and produce a bounded, non-sensitive diagnostic code. A later layer must never compensate for a failed earlier layer.

## 2. Semantic validation rules not expressible by schema alone

### 2.1 Manifest parsing and identity

- Input is strict UTF-8 JSON, no BOM, duplicate object keys rejected before object materialization.
- IDs are lowercase reverse-domain identifiers. Manifest id and publisher.id must exactly equal publisher statement pluginId and publisherId.
- Manifest version must exactly equal publisher statement pluginVersion.
- v1 SemVer is deliberately a strict three-number core subset: MAJOR.MINOR.PATCH, no leading zeroes except zero, no prerelease or build metadata. Compare numeric components, never lexicographically.
- Host API range is minimum-inclusive and maximum-exclusive; minimum MUST be numerically lower than maximum. Host API version must satisfy minimum <= host < maximumExclusive.
- The runtime name/version must exactly match the authoritative host-contract descriptor pair. A matching string does not prove that runtime support exists on the device.

### 2.2 Capabilities

- Requested capability IDs are unique by ID, not merely by complete object equality.
- Each ID/version must exist in the pinned capability catalogue.
- Every method listed for a capability must map to exactly one capability; no method may be exposed by an undeclared capability.
- All v1 capabilities have defaultGrant:false. A request never implies a grant.
- Unknown IDs, unsupported versions, duplicate IDs and any attempt to request a catalogue item marked absent reject admission.

### 2.3 Inventory and paths

- files is sorted by ascending ASCII byte order of canonical path.
- Paths are ASCII, relative, forward-slash separated, start with plugin/, contain no empty, dot or dot-dot segments, and have no trailing slash, trailing dot/space segment, reserved device-name segment, colon, backslash, control or NUL. Reject Windows reserved device stems (CON, PRN, AUX, NUL, COM1–COM9 and LPT1–LPT9), including names followed by extensions; do not assume case-sensitive destination filesystems.
- Reject duplicate paths after Unicode NFC normalization and case folding even though v1's accepted path alphabet is ASCII. The current validator enforces ASCII before case-fold collision detection, so NFC is not needed for accepted path values.
- entry exactly equals one declared inventory path.
- Actual archive payload paths equal the inventory exactly: no missing, extra or duplicate entries.
- Every file's streamed byte count and SHA-256 equals its inventory record. Per-file, aggregate and compression-ratio ceilings are enforced while streaming.
- dependencies must be empty in v1.

### 2.4 Publisher statement and signatures

- Publisher statement `pluginId`, `publisherId` and `pluginVersion` must exactly match manifest `id`, `publisher.id` and `version`. These are cross-file semantic bindings; schema-valid documents can still mismatch.
- createdAt is valid RFC 3339 UTC with trailing Z; enforce both date-time format assertion and the UTC-only rule.
- Manifest digest is SHA-256 over exact raw UTF-8 manifest bytes.
- Inventory digest is SHA-256 over RFC 8785 canonical JSON of manifest.files after canonical path sorting.
- Signature input is RFC 8785 canonical UTF-8 bytes of the exact publisher statement object. The detached signature is exactly 64 raw Ed25519 bytes.
- Reject duplicate JSON keys before canonicalization. Enforce I-JSON/JCS input constraints; reject values that cannot be represented canonically.
- Verify signature only against an enrolled, active, non-revoked publisher key and authenticated trust metadata. Enforce key purpose, plugin/publisher binding, validity, revocation and anti-rollback policy once that trust design is approved.

### 2.5 Protocol and broker

- Request IDs are unique while outstanding and scoped to one authenticated runtime session.
- Pending request state binds request ID to method, session and deadline. A response must match all three.
- Successful result shape must match the originating method: panel result, storage get/put/delete result or health summary.
- Every privileged method checks current capability grant at dispatch time. Revocation blocks calls before notification delivery.
- Reject unknown methods, fields, events, error codes, duplicate keys, late replies, cross-session messages, duplicate responses and invalid lifecycle ordering.
- Lifecycle start context is a non-authorizing correlation nonce, never a bearer token.
- Protocol v1 panel actions are always empty. No action callback exists in v1.
- Protocol v1 has no storage migration event. A data-schema version change on update rejects with SCHEMA_MISMATCH.

### 2.6 Storage and privacy

- Enforce actual UTF-8 serialized value bytes: 16 KiB per value, 256 KiB per plugin, 512 keys.
- Enforce maximum nesting depth 16 and 256 immediate members for each array/object.
- Put is atomic. Quota/validation failure preserves old value. Get/delete missing-key responses are deterministic.
- Health summary subsystem IDs are unique and limited to the five schema enum values. No free-form text or browsing/session data is permitted.
- Verify that diagnostic outputs, logs and errors do not contain URLs, origins, tab titles, cookies, download names, filesystem paths, account identifiers, stack traces or private-session content.

## 3. Hostile ZIP corpus design

The case index is contracts/fixtures/package.rejection-cases.json. It currently defines 42 named rejection vectors. The actual binary corpus has not yet been generated.

For each case:
1. Start from a minimal deterministic valid ZIP fixture with fixed timestamps, permissions, file order and compression settings.
2. Apply exactly one mutation named by the case ID.
3. Record generator version, source fixture digest, mutation parameters, resulting archive SHA-256, expected rejection phase and diagnostic class.
4. Assert no code execution, no package/data mutation, no permission grant and safe staging cleanup.
5. Include a positive control for the unmodified archive and ensure each mutation is independently rejected.

Test archive parser edge cases including EOCD/ZIP64/multi-disk, local/central metadata disagreement, duplicate offsets, overlapping ranges, CRC mismatch, unsupported flags/compression, invalid UTF-8 names, path traversal/collisions, file-directory collisions, encrypted entries, symlinks/special files, truncated structures, trailing polyglot data, expansion bombs and inventory/signature mismatches.

Do not create real signed packages or use real publisher keys while the trust design and operation-specific approval remain open. Signature fixtures are shape-only and use fake key IDs.

## 4. Required schema and fixture checks

Schemas to validate:
- schemas/plugin-manifest.schema.json
- schemas/plugin-protocol.schema.json
- schemas/publisher-statement.schema.json
- schemas/plugin-capability-catalogue.schema.json

Catalogue instance:
- contracts/plugin-capabilities.json

Positive fixtures:
- manifest.valid-minimal.json
- protocol.request-panel.json
- protocol.request-storage-put.json
- protocol.response-health-summary.json
- protocol.error-permission-denied.json
- publisher-statement.shape-only.json (shape only; no signature/trust)

Negative schema fixtures:
- manifest.invalid-unknown-field.json
- protocol.invalid-unknown-method.json
- publisher-statement.invalid-non-utc.json
- manifest.invalid-runtime-pair.json

Negative semantic fixtures (all must pass structural schema, then fail Python semantic validation):
- manifest.invalid-duplicate-capability-id.json
- manifest.invalid-api-range.json
- manifest.invalid-entry-not-in-inventory.json
- manifest.invalid-host-api-incompatible.json
- manifest.invalid-host-api-maximum-exclusive.json
- manifest.invalid-path-case-collision.json
- manifest.invalid-path-reserved-device-name.json
- manifest.invalid-path-trailing-dot.json
- manifest.invalid-path-trailing-slash.json
- manifest.invalid-unknown-capability.json
- manifest.invalid-unsupported-capability-version.json

The test runner must record separately: schema pass/fail, semantic pass/fail, package parser result, cryptographic trust result, broker result and device/runtime result. Never collapse them into one "valid" flag.

## 5. Validator reproducibility and evidence

Primary implementation currently in the repository:
- Validator: `jsonschema==4.23.0`, pinned in the isolated CI environment.
- Entry point: `tools/validate_plugin_contract.py`.
- Workflow: `.github/workflows/plugin-contract-validation.yml`, with `contents: read` only and no publisher/signing/publication credentials.
- Draft 2020-12 schemas are checked against the validator's bundled official meta-schema; the configured date-time format checker is enabled, and the publisher/health schemas additionally enforce UTC-Z timestamps.
- JSON input is strict UTF-8, BOM-free, rejects duplicate object keys and non-JSON numeric constants, and is bounded by byte and nesting limits.
- Semantic checks cover capability-ID uniqueness/default-deny, protocol-method and lifecycle-capability mapping, strict API range ordering, host API range compatibility against the descriptor version, exact runtime name/version agreement with the descriptor, capability support, entry/inventory matching, canonical portable inventory paths (including trailing slash/dot, reserved device names and case-fold collisions), manifest-to-publisher-statement identity/version binding, descriptor/catalogue/fixture version references and the 42-case hostile-archive index. Eleven semantic-negative manifest fixtures exercise path constraints, host API compatibility boundaries, duplicate capability IDs, API range ordering, entry/inventory mismatch, and unsupported capability IDs/versions. Three schema-valid cross-file negative publisher fixtures exercise plugin ID, publisher ID and version mismatches; a matching control is included. A runtime-pair mismatch is separately rejected by the manifest schema.
- An independent second schema validator is implemented in `tools/validate_plugin_contract_ajv.cjs` using Ajv 8.17.1 and ajv-formats 3.0.1, installed into the ephemeral CI runner only. It independently compiles all four Draft 2020-12 schemas (including meta-schema validation), checks descriptor-to-fixture-set schema references, contract/protocol/catalogue version and path bindings, the catalogue instance, all positive and negative-schema fixture outcomes, and confirms semantic-negative fixtures remain schema-valid. It does not repeat strict duplicate-key parsing or Python semantic rules. A separately pinned semantic-validator release/version and a pinned ZIP parser/fuzz-corpus toolchain remain future work.

CI validates schema files, positive/negative fixtures, capability mapping and the currently implemented semantic vectors. It receives no publisher keys, signing secrets or publication credentials. The output explicitly says that it establishes schema/fixture semantics only, not package trust or runtime security.

## 6. Acceptance criteria

- All schemas pass the official Draft 2020-12 meta-schema and independent Ajv validator checks; all indexed positive, negative-schema and semantic-negative fixtures have the expected schema-level outcomes in both validators.
- All positive fixtures pass their intended layers; all negative fixtures fail at the expected layer.
- No schema/document/catalogue method or capability mismatch remains.
- All 42 hostile ZIP case definitions have reproducible binary test vectors before parser implementation is accepted.
- Storage, health summary, panel and response semantics match the protocol schema exactly.
- Browser and plugin repositories consume the same immutable contract/fixture snapshot and record the same fixture-set SHA.
- Owner explicitly accepts the contract version; target-device, trust and archive evidence gates remain separate.


## Host API exclusive upper-bound regression — 26 December 2026

- Added `contracts/fixtures/manifest.invalid-host-api-maximum-exclusive.json` to prove the current host API version is rejected when it equals `maximumExclusive`, even though it is greater than or equal to `minimum`.
- The fixture intentionally keeps the manifest schema-valid; rejection belongs to the semantic compatibility check (`minimum <= host < maximumExclusive`), not JSON Schema.
- Indexed as the ninth semantic-negative manifest fixture in `contracts/fixtures/fixture-set.json`.
- The existing positive fixture already exercises equality at the inclusive minimum boundary. Together, the two cases cover inclusive-minimum and exclusive-maximum equality.
- Exact-head validation subsequently passed: contract CI [51975961320](https://github.com/PeareMichael/Syntax/actions/runs/51975961320) on source/test head `0e7c3a2d6c345f267bd0138c52ee264d72fe08b2` confirms Python semantic rejection and independent Ajv schema acceptance for this fixture. See the exact-head validation section below.

## Exact-head host API and publisher-binding validation — 26 December 2026

- The ninth semantic-negative fixture, `manifest.invalid-host-api-maximum-exclusive.json`, is schema-valid and is rejected by the Python semantic rule because the host API equals the exclusive maximum.
- Added cross-file publisher binding checks: manifest plugin ID, plugin version and publisher ID must match the publisher statement. Fixture-set vectors include one matching pair and three schema-valid mismatch rejections (plugin ID, plugin version, publisher ID).
- The Python validator now receives the publisher statement explicitly in `manifest_semantic_errors`; the independent Ajv validator independently checks that both documents in every cross-file vector satisfy their respective schemas. Ajv does not claim to independently implement the semantic binding rule.
- Exact-head contract CI [51975961320](https://github.com/PeareMichael/Syntax/actions/runs/51975961320) passed on `0e7c3a2d6c345f267bd0138c52ee264d72fe08b2`: Python schema/semantic checks and independent Ajv schema/fixture checks all passed.
- Exact-head Android no-emulator CI [51975961331](https://github.com/PeareMichael/Syntax/actions/runs/51975961331) passed on the same SHA: JDK/SDK, Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup passed. No APK assembly, emulator, device or instrumentation execution.
- The earlier pending note for the upper-bound fixture is superseded by this exact-head successful run. Publisher statements remain shape-only test data; no signature verification, publisher trust, key ownership, package admission or runtime security is established.

## Unsupported capability request regressions — 26 December 2026

- Added `manifest.invalid-unknown-capability.json` to prove a schema-valid, syntactically valid capability identifier is rejected when absent from the pinned catalogue.
- Added `manifest.invalid-unsupported-capability-version.json` to prove a known capability ID is rejected when its requested version is not present in the catalogue.
- Both fixtures are indexed as semantic-negative vectors, bringing the manifest semantic-negative fixture count from nine to eleven. The independent Ajv runner must confirm both remain schema-valid; the Python semantic validator must reject each against the pinned catalogue.
- Fixture commits: `2112f3e3273ae877a4268fb7ef8636c298f8acf8` and `582a0d4e24c135e4458519e2f177d9c17323db33`; fixture index commit: `0e900c163603fae0559b013303625b03b29657c8`. Exact-head CI is pending.


## Exact-head queued workflow observation — 26 December 2026

- Contract workflow [51976611773](https://github.com/PeareMichael/Syntax/actions/runs/51976611773) is associated with exact head `87b67f19c1e872c36a09ba83ad6e51bc2ba3daae`. The workflow run API reports `status: pending`, `conclusion: null`; `/actions/runs/51976611773/jobs` and attempt 1 jobs both return `total_count: 0`. The commit's check-runs endpoint contains only the Android `unit-tests` check run; no contract job/check-run exists yet. This is queued/unstarted evidence, not a pass or failure.
- Android no-emulator workflow [51976611708](https://github.com/PeareMichael/Syntax/actions/runs/51976611708) completed successfully on the same exact head. JDK/SDK setup, wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup passed. No APK assembly or instrumentation/emulator/device execution.
- Source read-back confirms the Python semantic validator rejects requested capability `(id, version)` pairs absent from the pinned catalogue. The unknown-ID and unsupported-version fixtures are schema-valid test vectors and remain awaiting exact-head contract CI execution.
- Workflow definition is active, push-triggered on this branch, read-only (`contents: read`), credential-free, and runs Python semantic checks followed by independent Ajv schema/fixture checks. No workflow configuration change or rerun was made; the pending run exposes no job ID to rerun.


## Exact-head CI resolution — 26 December 2026

- Contract workflow [51977125400](https://github.com/PeareMichael/Syntax/actions/runs/51977125400) completed successfully on exact head `8a4057e8f63d1278c57aa19cedef2eb0c5ec2678`. Python Draft 2020-12 schema/semantic validation and independent Ajv schema/fixture cross-check both passed.
- Python output explicitly passed semantic rejection for `manifest.invalid-unknown-capability.json` and `manifest.invalid-unsupported-capability-version.json`; it also passed all 11 semantic-negative manifest fixtures, publisher-binding match/rejection vectors, and the 42-case hostile-archive index. Ajv independently accepted all 11 semantic-negative fixtures as schema-valid and validated the four schemas, catalogue instance, positive/negative-schema fixtures and publisher-binding document schemas.
- Android no-emulator workflow [51977125344](https://github.com/PeareMichael/Syntax/actions/runs/51977125344) completed successfully on the same exact head: JDK/SDK setup, Gradle Wrapper checksum, JVM unit tests, Android instrumentation-source compilation, report upload and cleanup passed.
- Neither workflow assembled an APK or executed instrumentation, emulator or device tests. Contract evidence is schema/semantic-fixture coverage only; the hostile archive corpus is still not generated/executed, and no ZIP parser, publisher trust, package admission, broker, runtime or device security claim is made.
- These exact-head runs supersede the earlier queued/pending observation for run `51976611773`. The workflow queue recovered on the documentation follow-up head; no manual rerun or workflow configuration change was required.


## Installer manifest-boundary regression CI — 26 December 2026

- Added JVM policy regression `rejectsMissingOrMalformedVersionMetadataBeforeDownload()` in `app/src/test/java/com/pearemichael/syntax/BrowserUpdateInstallerPolicyTest.java`. It rejects null manifest, zero/negative version code, missing/empty/path-like version name, blank asset URL and missing digest before download. Production implementation is unchanged.
- Test commit: `aa22f7ca34e020b1c0ce3b62e7737dbb56365a7a`; read-back verified test-file blob `086dbd1d7aaa8116e6faac914f5f5ab64f906e7d`.
- Android no-emulator CI [51977383417](https://github.com/PeareMichael/Syntax/actions/runs/51977383417) passed on exact head `aa22f7ca34e020b1c0ce3b62e7737dbb56365a7a`: JDK/SDK setup, wrapper checksum, JVM unit tests (including the new policy regression), instrumentation-source compilation, report upload and cleanup.
- Contract CI [51977383513](https://github.com/PeareMichael/Syntax/actions/runs/51977383513) also passed on the same exact head: Python schema/semantic validation and independent Ajv schema/fixture cross-check.
- No APK assembly, runtime instrumentation, emulator/device test or package/runtime/trust claim. This is source-level regression coverage only.

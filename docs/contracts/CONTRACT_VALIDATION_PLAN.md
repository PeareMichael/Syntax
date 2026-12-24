# SYNTAX Contract Validation Plan

Contract: syntax.plugin-host 0.2.0-draft
Protocol: syntax.plugin/1
Fixture set: syntax.plugin-contract/0.2.0-draft
Status: Draft 0.2.0 schemas and indexed fixtures passed independent Draft 2020-12 validation; expanded reference semantic checks passed. ZIP parser, publisher trust, production broker and Android runtime remain unimplemented.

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
- The runtime name/version must be the exact supported draft pair. A matching string does not prove that runtime support exists on the device.

### 2.2 Capabilities

- Requested capability IDs are unique by ID, not merely by complete object equality.
- Each ID/version must exist in the pinned capability catalogue.
- Every method listed for a capability must map to exactly one capability; no method may be exposed by an undeclared capability.
- All v1 capabilities have defaultGrant:false. A request never implies a grant.
- Unknown IDs, unsupported versions, duplicate IDs and any attempt to request a catalogue item marked absent reject admission.

### 2.3 Inventory and paths

- files is sorted by ascending ASCII byte order of canonical path.
- Paths are ASCII, relative, forward-slash separated, start with plugin/, contain no empty, dot or dot-dot segments, and have no trailing slash, trailing dot/space segment, reserved device-name segment, colon, backslash, control or NUL.
- Reject duplicate paths after Unicode NFC normalization and case folding even though v1's accepted path alphabet is ASCII.
- entry exactly equals one declared inventory path.
- Actual archive payload paths equal the inventory exactly: no missing, extra or duplicate entries.
- Every file's streamed byte count and SHA-256 equals its inventory record. Per-file, aggregate and compression-ratio ceilings are enforced while streaming.
- dependencies must be empty in v1.

### 2.4 Publisher statement and signatures

- Publisher statement IDs/version exactly match manifest fields.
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

Negative semantic fixtures (expected to pass structural schema where noted, then fail semantic validation):
- manifest.invalid-duplicate-capability-id.json
- manifest.invalid-api-range.json
- manifest.invalid-entry-not-in-inventory.json

The test runner must record separately: schema pass/fail, semantic pass/fail, package parser result, cryptographic trust result, broker result and device/runtime result. Never collapse them into one "valid" flag.

## 5. Validator reproducibility and evidence

Before acceptance, choose and pin:
- primary Draft 2020-12 validator: Python `jsonschema 4.26.0` / `Draft202012Validator`;
- independent schema validator: Ajv `8.17.1` + `ajv-formats 3.0.1`;
- format assertion configuration: `FormatChecker` / Ajv formats enabled;
- strict duplicate-key JSON parser configuration;
- JCS implementations: Python `rfc8785 0.1.4` and Node `canonicalize 5.1.0`, with cross-language vectors;
- semantic validator version;
- ZIP parser implementation/version and fuzz corpus revision.

CI must validate schema files themselves, positive/negative fixtures, capability mapping and semantic vectors. CI validation jobs receive no publisher keys, signing secrets or publication credentials. Store reports with schema/fixture commit SHAs and tool versions. The report must clearly say "schema validated" rather than implying package trust or runtime security.

## 6. Acceptance criteria

- All schemas pass the official Draft 2020-12 meta-schema and independent validator checks.
- All positive fixtures pass their intended layers; all negative fixtures fail at the expected layer.
- No schema/document/catalogue method or capability mismatch remains.
- All 42 hostile ZIP case definitions have reproducible binary test vectors before parser implementation is accepted.
- Storage, health summary, panel and response semantics match the protocol schema exactly.
- Browser and plugin repositories consume the same immutable contract/fixture snapshot and record the same fixture-set SHA.
- Owner explicitly accepts the contract version; target-device, trust and archive evidence gates remain separate.


## 7.1 Draft 0.2.0 diagnostics report semantic checks

- The capability catalogue and protocol request method allowlist must contain exactly one mapping for `diagnostics.report.present` v1; it remains default-deny.
- Request params contain only `detailLevel` with `overview` or `detailed`.
- The host accepts the method only for a granted capability in a foreground session tied to an explicit user launch, with at most one request per launch.
- The successful response is only `{reportId, presentation:"accepted"}`; no report fields are returned to plugin code.
- Host report data is generated by the host, not supplied by plugin code. It is read-only, privacy-filtered and bounded by `DIAGNOSTICS_REPORT_SPECIFICATION.md`.
- Copy is performed only after a user tap; export uses Android's system document picker and explicit user confirmation. The plugin receives no clipboard or file access.
- Test that report generation and export contain no URLs, page content, history, cookies, credentials, private-session data, download names, paths, account identifiers, hardware IDs, network endpoints, raw logs, stack traces or key material.

The report capability is a new, explicitly consented host UI surface required to meet the user's selected full-diagnostics/report decision. It does not expand plugin access to browser internals or expose report contents to plugin code.


## 8. Draft 0.2.0 validation execution

Immutable draft snapshot: `976054894a36e74fc82be4067c90dde6d38aad82`. Python `jsonschema 4.26.0` passed 47 checks; independent Ajv `8.17.1` + `ajv-formats 3.0.1` passed all four schemas, eight positive fixtures and three negative-schema fixtures. GitHub Actions run: [51655578847](https://github.com/PeareMichael/Syntax/actions/runs/51655578847), runner/workflow commit `0a3acfa2f4ad173e6ba701dcea7c05e483fe7613`.

The new diagnostics report request/response is structurally validated and reference tests confirm that the response contains no report model. The report itself remains a host UI/privacy implementation requirement, not a tested feature. Full results and limitations: `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md`.

The remaining layers in §§3–6 are not closed: no binary ZIP corpus/parser, general RFC 8785 implementation, publisher trust/signature lifecycle, production broker, runtime isolation or Android device evidence has been completed.


## 8.1 RFC 8785 implementation checkpoint

The inventory digest reference now uses Python `rfc8785 0.1.4`. The same pinned JSON vector is canonicalized in Node by `canonicalize 5.1.0`; CI compares the resulting UTF-8 bytes exactly. The vector covers Unicode, control characters, nested key ordering and numeric edge values. Successful run: [51656039200](https://github.com/PeareMichael/Syntax/actions/runs/51656039200), pinned snapshot `106ce5d99fb353eb02d017f53f7c941576d7bca3`.

This establishes a selected and cross-checked JCS implementation for the current vector and manifest inventory digest. It does not constitute full certification against every official RFC 8785 vector; that broader suite remains a pre-trust acceptance task.


## 9. Deterministic hostile ZIP vector generation

The 42 indexed hostile archive cases are now generated by `tools/generate_hostile_zip_corpus.py`. The generator builds a positive control plus one ZIP per indexed case, writes a transient corpus manifest with SHA-256 values, regenerates every case and compares hashes to prove deterministic output. The positive control is opened with the standard-library ZIP reader and passes its CRC check. Signature files are zero-filled placeholders; unknown/revoked publisher cases use explicit test-context stubs and create no real keys or signatures.

Successful generation and full validation: GitHub Actions run [51656770770](https://github.com/PeareMichael/Syntax/actions/runs/51656770770), immutable snapshot `17c250fa37a966c8877d43b498a2c2bf46481456`, runner/workflow commit `3f284fe335ea72e68bf94c021f4a7d9cbca5c119`. All 42 cases generated and hash-compared successfully; the same run passed 48 Python checks, all four schemas, eight positive fixtures, three negative-schema fixtures and the Python/Node JCS cross-check. The files existed only in the runner temporary directory and were not uploaded or committed. All 42 cases now pass the two-stage reference probes: 26 structural rejections in the Commons Compress JVM probe and 16 package/streaming rejections in the Python reference probe. The positive control passes structural/package-shape checks only under a signature test stub. The archives remain transient and not persisted. This closes expected-phase coverage in the reference model only; production parser, extraction-bounds enforcement, real signature verification, atomic staging and Android implementation remain open.


## 9.1 Full 42-case reference rejection result

GitHub Actions run [51658121764](https://github.com/PeareMichael/Syntax/actions/runs/51658121764), runner/workflow commit `3b2baea570181d27ac6bc199f35461ec9e744ab2`, passed:
- 26 early-rejection cases in the Commons Compress 1.28.0 structural probe;
- 16 later-stage cases in `tools/validate_generated_packages.py`, including two bounded streaming rejections for size and compression ratio;
- positive control structural and package-shape checks using a signature verifier test stub.

The Python stage streams payloads in memory and verifies CRC, SHA-256, exact inventory, publisher identity/digests, schema/API/capability, timestamp, signature length and trust-state test contexts. It does not write files to disk or verify real Ed25519 signatures. These probes are not production package admission code. All generated ZIPs remain transient CI files.


## 8.2 RFC 8785 reference corpus

The validation suite now includes six verbatim input/output pairs from the `cyberphone/json-canonicalization` reference implementation at commit `32a48195b9b20fe67b1795e39e4509f14d860b45`, linked by RFC 8785 Appendix I. It also includes all 26 number serialization samples from RFC 8785 Appendix B, including minus zero, subnormal values, exponent boundaries, rounding cases and required rejection of NaN/Infinity.

Both Python `rfc8785 0.1.4` and Node `canonicalize 5.1.0` must match all reference output bytes and number serializations. The upstream repository also hosts a 100-million-number dataset exceeding 3 GB; that dataset is intentionally not downloaded or vendored. The curated Appendix B vectors are the bounded committed edge suite.

Sources: RFC 8785 Appendix B/I: https://www.rfc-editor.org/rfc/rfc8785.html#appendix-B and https://www.rfc-editor.org/rfc/rfc8785.html#appendix-I; reference data commit: https://github.com/cyberphone/json-canonicalization/tree/32a48195b9b20fe67b1795e39e4509f14d860b45/testdata.


## 8.3 RFC 8785 reference corpus execution result

GitHub Actions run [51658834316](https://github.com/PeareMichael/Syntax/actions/runs/51658834316), immutable snapshot `6748b0c9f2f159388da0913f5f19c0be0290353b`, runner/workflow commit `d2542e10716155457e422857b5708d22e3871903`, passed all 80 Python checks. Both Python `rfc8785 0.1.4` and Node `canonicalize 5.1.0` matched all six imported reference input/output pairs and all 26 RFC 8785 Appendix B number vectors, including rejection of NaN and Infinity. The 100-million-number upstream dataset (>3 GB) remains intentionally excluded. The same run passed the four schemas, eight positive fixtures, three negative-schema fixtures and both ZIP reference stages (26 structural + 16 later-stage expected rejections).

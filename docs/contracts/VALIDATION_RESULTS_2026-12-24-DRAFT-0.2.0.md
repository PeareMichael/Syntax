# SYNTAX Contract 0.2.0-draft Validation Results — 2026-12-24

**Status:** The immutable draft 0.2.0 schemas and indexed fixtures passed two independent Draft 2020-12 validators. The expanded Python reference semantic suite passed 48 checks, including an RFC 8785 cross-language canonicalization check. This is not owner acceptance and does not establish production broker, package, publisher, runtime or device security.

## Reproducible inputs

- Repository: `PeareMichael/Syntax`
- Draft branch: `contract/diagnostics-report-v1`
- Runner/workflow commit tested: `9c63ff85cefacf7cf890ce7e7378f2b8005b387b`
- Immutable contract/fixture snapshot: `106ce5d99fb353eb02d017f53f7c941576d7bca3`
- GitHub Actions run: [51656039200](https://github.com/PeareMichael/Syntax/actions/runs/51656039200)
- Job: `schema-and-fixtures`
- Result: **success**

## Validators

1. Python `jsonschema 4.26.0`, `Draft202012Validator.check_schema`, `iter_errors` and `FormatChecker`.
2. Python JCS: `rfc8785 0.1.4`.
3. Independent Node JCS: `canonicalize 5.1.0`.
4. Independent schema validator: Ajv `8.17.1` + `ajv-formats 3.0.1`, Draft 2020-12, strict mode, schema validation and format validation.
5. CI: Ubuntu 24.04, CPython 3.12.16 and Node.js 22.23.5.

## Results

### Python primary validator — 48 checks passed

- 4/4 schemas passed Draft 2020-12 meta-schema checking.
- Capability catalogue passed schema validation and exact protocol-method parity; IDs/methods are unique and grants remain default-deny.
- 8/8 positive fixtures passed, including diagnostics report request and response.
- 3/3 negative-schema fixtures were rejected as expected.
- 3/3 indexed semantic-negative manifest fixtures were rejected by the semantic checker.
- Generated semantic vectors rejected unknown/absent capability categories, unsupported capability versions, path collisions and unsorted inventories.
- Strict parsing rejected duplicate keys, BOM, invalid UTF-8 and NaN.
- Publisher identity binding and exact raw-manifest/inventory digest checks passed; a tampered digest was rejected. Inventory canonicalization now uses the pinned RFC 8785 Python implementation rather than a local limited serializer.
- Protocol capability declaration, storage depth/UTF-8 quota, health-summary uniqueness/UTC and broker-model correlation tests passed.
- Diagnostics report tests verified capability declaration, default-deny request gating, response shape and that no report data is returned to plugin code.
- Python RFC 8785 canonicalization vector passed and emitted the canonical UTF-8 bytes for the independent Node comparison.
- Fixture index counts matched the runner inventory; all 42 hostile ZIP case IDs are unique.

### Independent Ajv and JCS validator

- 4/4 schemas passed Draft 2020-12 meta-schema validation/compilation.
- Capability catalogue passed.
- 8/8 positive fixtures passed.
- 3/3 negative-schema fixtures were rejected as expected.
- Node `canonicalize 5.1.0` produced byte-for-byte identical canonical JSON to Python `rfc8785 0.1.4` for the shared vector containing Unicode, control characters, nested object ordering and numeric edge values.

## Interpretation and remaining limitations

**Proven:** the four schemas in immutable draft snapshot `106ce5d99fb353eb02d017f53f7c941576d7bca3` are accepted by two independent Draft 2020-12 implementations. All eight positive and three negative-schema fixtures behave as expected. The current publisher inventory digest uses a standards-based RFC 8785 implementation, and the Python/Node canonicalization outputs match for the shared vector.

**Not proven:**
- The semantic and broker checks are reference validation only, not production package admission or broker implementation.
- The RFC 8785 check is a cross-implementation vector, not a full official RFC test-suite certification.
- No binary hostile ZIP corpus or ZIP parser test exists; the 42 entries remain definitions.
- No cryptographic publisher signature verification, key lifecycle, trust/revocation or anti-rollback implementation exists.
- No Android host app, plugin runtime, isolation/resource enforcement, install/update, emulator or physical-device test exists.
- The diagnostics report is a specification only; its host UI, privacy filtering and user-triggered copy/export are not implemented or device-tested.
- The report fixture contains no diagnostic data; the response intentionally contains only a report handle and presentation status.

## Safety boundary

No signing, key creation/change, publisher enrolment, publication, deployment, merge, release, spending or destructive action occurred. CI has read-only repository permission and no signing or publication secrets. The draft branch is not merged.

## Key files

- Schemas: `schemas/plugin-protocol.schema.json`, `schemas/plugin-capability-catalogue.schema.json`
- Catalogue/descriptor: `contracts/plugin-capabilities.json`, `contracts/host-contract.json`
- Fixtures: `contracts/fixtures/fixture-set.json`, `contracts/fixtures/protocol.request-diagnostics-report.json`, `contracts/fixtures/protocol.response-diagnostics-report.json`, `contracts/fixtures/jcs-cross-language-vector.json`
- Diagnostics spec: `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md`
- Architecture: `docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md`
- Validators: `tools/validate_contracts.py`, `tools/validate_contracts-ajv.mjs`
- Workflow: `.github/workflows/contract-validation.yml`

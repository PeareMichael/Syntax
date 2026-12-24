# SYNTAX Contract 0.2.0-draft Validation Results — 2026-12-24

**Status:** The revised draft 0.2.0 schemas and indexed fixtures passed two independent Draft 2020-12 validators. The expanded Python reference semantic suite passed 47 checks. This is not owner acceptance and does not establish production broker, package, publisher, runtime or device security.

## Reproducible inputs

- Repository: `PeareMichael/Syntax`
- Draft branch: `contract/diagnostics-report-v1`
- Runner/workflow commit tested: `0a3acfa2f4ad173e6ba701dcea7c05e483fe7613`
- Immutable contract/fixture snapshot: `976054894a36e74fc82be4067c90dde6d38aad82`
- GitHub Actions run: [51655578847](https://github.com/PeareMichael/Syntax/actions/runs/51655578847)
- Job: `schema-and-fixtures`
- Result: **success**

## Validators

1. Python `jsonschema 4.26.0`, `Draft202012Validator.check_schema`, `iter_errors` and `FormatChecker`.
2. Ajv `8.17.1` + `ajv-formats 3.0.1`, Draft 2020-12, strict mode, schema validation and format validation.
3. CI: Ubuntu 24.04, CPython 3.12.16 and Node.js 22.23.5.

## Results

### Python primary validator — 47 checks passed

- 4/4 schemas passed Draft 2020-12 meta-schema checking.
- Capability catalogue passed schema validation and exact protocol-method parity; IDs/methods are unique and grants remain default-deny.
- 8/8 positive fixtures passed, including the new diagnostics report request and response.
- 3/3 negative-schema fixtures were rejected as expected.
- 3/3 indexed semantic-negative manifest fixtures were rejected by the semantic checker.
- Generated semantic vectors rejected unknown/absent capability categories, unsupported capability versions, path collisions and unsorted inventories.
- Strict parsing rejected duplicate keys, BOM, invalid UTF-8 and NaN.
- Publisher identity binding and synthetic exact raw-manifest/inventory digest tests passed; a tampered digest was rejected. The limited helper is not a general RFC 8785 implementation.
- Protocol capability declaration, storage depth/UTF-8 quota, health-summary uniqueness/UTC and broker-model correlation tests passed.
- Diagnostics report tests verified capability declaration, default-deny request gating, response shape and that no report data is returned to plugin code.
- Fixture index counts matched the runner inventory; all 42 hostile ZIP case IDs are unique.

### Independent Ajv validator

- 4/4 schemas passed Draft 2020-12 meta-schema validation/compilation.
- Capability catalogue passed.
- 8/8 positive fixtures passed.
- 3/3 negative-schema fixtures were rejected as expected.

## Interpretation and remaining limitations

**Proven:** the four schemas in immutable draft snapshot `976054894a36e74fc82be4067c90dde6d38aad82` are accepted by two independent Draft 2020-12 implementations. All eight positive and three negative-schema fixtures behave as expected. The Python reference suite covers the listed semantic, publisher-shape, storage, health, broker-model and diagnostics no-data response cases.

**Not proven:**
- This is not the production host's package admission or broker implementation.
- The Python canonical JSON helper is limited to the ASCII-key/integer fixture subset, not a general RFC 8785 implementation.
- No binary hostile ZIP corpus or ZIP parser test exists; the 42 entries remain definitions.
- No cryptographic publisher signature verification, key lifecycle, trust/revocation or anti-rollback implementation exists.
- No Android host app, plugin runtime, isolation/resource enforcement, install/update, emulator or physical-device test exists.
- The diagnostics report is a specification only; its host UI, privacy filtering and user-triggered copy/export are not implemented or device-tested.
- The report fixture does not contain actual diagnostic data; the response intentionally contains only a report handle and presentation status.

## Safety boundary

No signing, key creation/change, publisher enrolment, publication, deployment, merge, release, spending or destructive action occurred. CI has read-only repository permission and no signing or publication secrets. The draft branch is not merged.

## Files added/updated on this branch

- `schemas/plugin-protocol.schema.json`
- `schemas/plugin-capability-catalogue.schema.json`
- `contracts/plugin-capabilities.json`
- `contracts/host-contract.json`
- `contracts/fixtures/fixture-set.json`
- `contracts/fixtures/protocol.request-diagnostics-report.json`
- `contracts/fixtures/protocol.response-diagnostics-report.json`
- `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md`
- `docs/contracts/PLUGIN_HOST_CONTRACT.md`
- `docs/contracts/PLUGIN_PROTOCOL.md`
- `docs/contracts/PLUGIN_CAPABILITY_CATALOGUE.md`
- `docs/contracts/PLUGIN_PACKAGE_SPECIFICATION.md`
- `docs/contracts/CONTRACT_VALIDATION_PLAN.md`
- `docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md`
- `tools/validate_contracts.py`
- `tools/validate_contracts-ajv.mjs`
- `.github/workflows/contract-validation.yml`

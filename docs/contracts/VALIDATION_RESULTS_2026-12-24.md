# SYNTAX Contract Validation Results — 2026-12-24 (historical initial snapshot)

**Status:** Historical initial validation snapshot, retained for provenance. The immutable early draft schemas and indexed fixtures passed two independent validators and the expanded Python reference semantic suite passed 43 checks. This result is superseded for current contract status by `VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md` and the later Goal -1 exact-head run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893) (82 checks, 44 hostile ZIP vectors). This is not contract acceptance and does not establish package, publisher, production broker, runtime or device security.

## Reproducible inputs

- Repository: `PeareMichael/Syntax`
- Validation branch: `validation/draft-2020-12`
- Runner commit tested: `c7e4d62f57ab3d0870f800342372b90ee737530b`
- Immutable schema/fixture snapshot: `4daa91791995facc8a329270ec3be495f3f05bfe`
- GitHub Actions run: [51654821792](https://github.com/PeareMichael/Syntax/actions/runs/51654821792)
- Job: `schema-and-fixtures`
- Result: **success**

## Validators

1. Primary: Python `jsonschema 4.26.0`, `Draft202012Validator.check_schema`, `Draft202012Validator.iter_errors`, with `FormatChecker` enabled.
2. Independent cross-check: Ajv `8.17.1` with `ajv-formats 3.0.1`, Draft 2020-12 mode, strict mode, schema validation and format validation enabled.
3. CI runtime: Ubuntu 24.04.5, CPython 3.12.16, Node.js 22.23.5.

## Results

### Python primary validator — 43 checks passed

- 4/4 schemas passed Draft 2020-12 meta-schema checking.
- Capability catalogue passed schema and protocol-method parity checks; capability IDs and methods are unique, all grants default-deny, and active capability categories do not overlap the explicitly absent categories.
- 6/6 indexed positive fixtures passed their intended schemas.
- 3/3 indexed negative-schema fixtures were rejected as expected.
- 3/3 indexed semantic-negative fixtures passed structural schema validation and were rejected by semantic checks:
  - duplicate requested capability ID;
  - reversed/out-of-range host API version range;
  - entry path absent from the declared inventory.
- Generated manifest semantic vectors rejected unknown and explicitly absent capability categories, unsupported capability versions, NFC/case-fold path collisions and unsorted inventory.
- Strict byte/JSON parsing rejected duplicate object keys, UTF-8 BOM, invalid UTF-8 and non-JSON NaN.
- Publisher shape checks verified plugin/publisher identity binding; a mismatched identity was rejected. Synthetic exact raw-manifest and canonical sorted-inventory digest checks passed, and a tampered digest was rejected. The canonical JSON helper is deliberately limited to the ASCII-key/integer fixture subset and is **not** claimed as a general RFC 8785 implementation.
- Protocol request checks verified method-to-capability mapping and rejection when the manifest did not request the method's capability.
- Storage reference checks rejected values deeper than 16 levels and values exceeding 16 KiB after UTF-8 JSON serialization.
- Health-summary reference checks enforced unique subsystem IDs and UTC-Z timestamps.
- Broker-model reference checks covered matching request/response/session, method-specific result correlation, cross-session rejection and duplicate outstanding request IDs.
- A generated duplicate capability-method mapping was rejected.
- Fixture index counts matched the runner inventory; the hostile archive index contained 42 unique case IDs.

### Independent Ajv validator

- 4/4 schemas passed Draft 2020-12 meta-schema validation/compilation.
- Capability catalogue passed schema validation.
- 6/6 positive fixtures passed.
- 3/3 negative-schema fixtures were rejected as expected.

## Interpretation and remaining limitations

**What this proves:** the four pinned schemas are accepted by two independent Draft 2020-12 implementations; all currently indexed schema fixtures behave as expected; and the listed semantic, storage, publisher-shape and broker-model reference vectors are detected by the validation runner.

**What this does not prove:**

- The semantic checker remains a reference validator, not the production host's admission/broker implementation. It does not yet implement every rule in the validation plan.
- The digest helper is not a general RFC 8785/JCS implementation; full canonicalization test vectors and an independently conformant JCS implementation remain required.
- The 42 hostile ZIP case definitions still have no generated binary corpus and no ZIP parser has been tested.
- No publisher signature verification, real key lifecycle, trust/revocation or anti-rollback implementation was tested.
- No production broker, runtime isolation, resource enforcement, Android app, installation, physical device or update behaviour was tested.
- The publisher fixture is shape-only and uses a fake key identifier; no signing or cryptographic operation occurred.

## Safety and change boundary

- The workflow uses read-only repository permission and no publisher keys, signing secrets or release credentials.
- No app/runtime code, signing, key creation/change, publication, deployment, merge, release or destructive operation occurred.
- Validation runner and workflow are isolated on `validation/draft-2020-12`; `main` was not changed by this validation work.
- The branch is not merged. Review/merge remains a separate action.

## Files on the validation branch

- `tools/validate_contracts.py`
- `tools/validate_contracts-ajv.mjs`
- `.github/workflows/contract-validation.yml`
- `docs/contracts/CONTRACT_VALIDATION_PLAN.md`
- `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`
- This result record.

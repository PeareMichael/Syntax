# SYNTAX Contract Validation Results — 2026-12-24

**Status:** Draft 2020-12 schemas and pinned fixtures passed two independent validators. Initial semantic regression coverage also passed. This is not contract acceptance and does not establish package, publisher, runtime or device security.

## Reproducible inputs

- Repository: `PeareMichael/Syntax`
- Validation branch: `validation/draft-2020-12`
- Latest runner commit: `b44b1e377c0d3c0efe5aa0fc6ade9567288cfc73`
- Immutable schema/fixture snapshot: `4daa91791995facc8a329270ec3be495f3f05bfe`
- Latest GitHub Actions run: [51654082422](https://github.com/PeareMichael/Syntax/actions/runs/51654082422)
- Job: `schema-and-fixtures`
- Result: **success**

## Validators

1. Primary: Python `jsonschema 4.26.0`, `Draft202012Validator.check_schema`, `Draft202012Validator.iter_errors`, with `FormatChecker` enabled.
2. Independent cross-check: `Ajv 8.17.1` with `ajv-formats 3.0.1`, Draft 2020-12 mode, strict mode, schema validation and format validation enabled.
3. CI runtime: Ubuntu 24.04.5, CPython 3.12.16, Node.js 22.23.5.

## Results

### Python primary validator — 28 checks passed

- 4/4 schemas passed Draft 2020-12 meta-schema checking.
- Capability catalogue passed schema and semantic checks: unique capability IDs, unique method mapping, default-deny grants, and no overlap between active and explicitly absent capabilities.
- 6/6 positive fixtures passed their intended schemas.
- 3/3 negative-schema fixtures were rejected as expected.
- 3/3 pinned semantic-negative fixtures passed structural schema validation and were rejected by semantic checks:
  - duplicate requested capability ID;
  - reversed host API version range;
  - entry path absent from the declared file inventory.
- 4 generated, schema-valid semantic mutation tests were rejected:
  - unknown requested capability;
  - unsupported capability version;
  - inventory path collision after NFC/case-fold;
  - unsorted inventory.
- Strict JSON parsing rejected duplicate object keys and UTF-8 BOM.
- Publisher-statement shape fixture identity binding passed; a synthetic mismatched publisher identity was rejected. This tests identity-field binding only, not signature or trust.
- A schema-valid catalogue with a method mapped to multiple capabilities was rejected.
- Valid minimal manifest passed semantic checks.
- Fixture index counts matched the runner inventory; the hostile archive index contained 42 unique case IDs.

### Independent Ajv validator

- 4/4 schemas passed Draft 2020-12 meta-schema validation/compilation.
- Capability catalogue passed.
- 6/6 positive fixtures passed.
- 3/3 negative-schema fixtures were rejected as expected.

## Interpretation and remaining limitations

**What this proves:** the four pinned schemas are accepted by two independent Draft 2020-12 implementations; indexed positive and negative schema fixtures behave as expected; the implemented semantic regression subset catches the listed malformed manifests, capability catalogues and publisher identity mismatch.

**What this does not prove:**

- The semantic checker is not yet a complete implementation of every rule in §2 of the validation plan. Cross-document cryptographic digest binding, full publisher proof-of-control, archive byte equality, all path/ZIP interactions, complete storage/protocol semantics and host request/response correlation remain open.
- The hostile ZIP index has 42 case definitions, but no binary corpus was generated or parsed in this run.
- No ZIP parser, package admission, publisher signature verification, key lifecycle, trust/revocation or anti-rollback implementation was tested.
- No broker, plugin runtime isolation, resource enforcement, Android app, installation, physical device or update behaviour was tested.
- The publisher statement fixture is shape-only and uses a fake key identifier; no signing or cryptographic operation occurred.

## Safety and change boundary

- The workflow uses read-only repository permission and no publisher keys, signing secrets or release credentials.
- No app/runtime code, signing, key creation/change, publication, deployment, merge, release or destructive operation occurred.
- Validation runner and workflow are isolated on `validation/draft-2020-12`; `main` was not changed by this validation work.
- The branch is not merged. Review/merge remains a separate action.

## Files added/updated on the validation branch

- `tools/validate_contracts.py`
- `tools/validate_contracts-ajv.mjs`
- `.github/workflows/contract-validation.yml`
- `docs/contracts/CONTRACT_VALIDATION_PLAN.md` — status updated to reflect successful initial validation and remaining gates.
- `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` — §23.3 records the validation checkpoint.
- This result record.

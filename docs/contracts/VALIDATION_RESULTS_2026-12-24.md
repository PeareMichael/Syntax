# SYNTAX Contract Validation Results — 2026-12-24

**Status:** Schema and indexed fixture validation passed on the immutable draft snapshot. This is not contract acceptance and does not establish package, publisher, runtime or device security.

## Reproducible inputs

- Repository: `PeareMichael/Syntax`
- Validation branch: `validation/draft-2020-12`
- Runner/workflow commit tested: `ebdc3dcac9905f0b3ce06af891f09f119ed9e622`
- Immutable schema/fixture snapshot: `4daa91791995facc8a329270ec3be495f3f05bfe`
- GitHub Actions run: [51653419183](https://github.com/PeareMichael/Syntax/actions/runs/51653419183)
- Job: `schema-and-fixtures`
- Result: **success**

## Validators

1. Primary: Python `jsonschema 4.26.0`, `Draft202012Validator.check_schema`, `Draft202012Validator.iter_errors`, with `FormatChecker` enabled for date-time.
2. Independent cross-check: `Ajv 8.17.1` with `ajv-formats 3.0.1`, Draft 2020-12 mode, strict mode, schema validation and format validation enabled.
3. CI runtime: Ubuntu 24.04, CPython 3.12.16, Node.js 22.23.5.

## Results

### Primary Python validator — 19 checks passed

- 4/4 schemas passed Draft 2020-12 meta-schema checking.
- Capability catalogue passed schema validation and targeted semantic checks: unique capability IDs/method mappings and default-deny grants.
- 6/6 positive fixtures passed their intended schemas.
- 3/3 negative-schema fixtures were rejected as expected.
- 3/3 semantic-negative fixtures passed structural schema validation and were rejected by the implemented semantic checks:
  - duplicate requested capability ID;
  - reversed host API version range;
  - entry path absent from the declared file inventory.
- The valid minimal manifest passed the implemented semantic checks.
- Fixture index counts matched the runner inventory, and the hostile archive case index contained the declared 42 cases.

### Independent Ajv validator

- 4/4 schemas passed Draft 2020-12 meta-schema validation/compilation.
- Capability catalogue passed.
- 6/6 positive fixtures passed.
- 3/3 negative-schema fixtures were rejected as expected.

## Interpretation and remaining limitations

**What this proves:** the four pinned schemas are accepted by two independent Draft 2020-12 implementations; the indexed positive and negative schema fixtures behave as expected; the listed semantic regression vectors are caught by the current small semantic checker.

**What this does not prove:**

- The semantic checker is not yet a complete implementation of every rule in §2 of the validation plan. Cross-document publisher binding, full capability/method rules, canonical path/inventory ordering, archive byte equality and complete storage/protocol semantics remain to be implemented and tested.
- The hostile ZIP index has 42 case definitions, but no binary corpus was generated or parsed in this run.
- No ZIP parser, package admission, publisher signature verification, key lifecycle, trust/revocation or anti-rollback implementation was tested.
- No broker, plugin runtime isolation, resource enforcement, Android app, installation, device or update behaviour was tested.
- The publisher statement fixture is shape-only and uses a fake key identifier; no signing or cryptographic operation occurred.

## Safety and change boundary

- The workflow uses read-only repository permission and no publisher keys, signing secrets or release credentials.
- No app/runtime code, signing, key creation/change, publication, deployment, merge, release or destructive operation occurred.
- The validation runner and workflow are isolated on `validation/draft-2020-12`; `main` was not changed by this validation work.
- The branch is not merged. Review/merge remains a separate action.

## Files added/updated on the validation branch

- `tools/validate_contracts.py`
- `tools/validate_contracts-ajv.mjs`
- `.github/workflows/contract-validation.yml`
- `docs/contracts/CONTRACT_VALIDATION_PLAN.md` — status updated to reflect the successful initial validation and remaining gates.
- This result record.

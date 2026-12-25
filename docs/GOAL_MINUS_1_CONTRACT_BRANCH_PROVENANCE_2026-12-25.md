# SYNTAX Goal -1 — Contract Branch Provenance Checkpoint

**Snapshot:** 2026-12-25 01:04 UTC  
**Scope:** Pairwise provenance of the plugin contract/validation branch family. Draft specifications and test harness only; no plugin runtime implementation.

## 1. Direct branch comparison

GitHub compare was run with `contract/diagnostics-report-v1` as base and `fix/zip-probe-maven-invocation` as head:

- Status: `diverged`.
- `fix/zip-probe-maven-invocation`: 2 commits ahead.
- `contract/diagnostics-report-v1`: 2 commits ahead.
- One changed path: `.github/workflows/contract-validation.yml`.
- Merge base: `279d571e084d4ee4a0b5f43b9bdf76338b724296`.

The only tree-path difference reported by this comparison is the contract-validation workflow. The `fix/zip-probe-maven-invocation` variant adds its own branch to the push trigger alongside the original contract branch. Both variants invoke the pinned Maven exec plugin directly for the Commons Compress structural probe. This explains why the two branches have very similar contract/probe contents but different validation workflow history.

## 2. Selected Goal -1 integration disposition

The Goal -1 consolidation branch retains the selected schemas, fixtures, Python/Ajv validators, hostile ZIP generator and Java structural probe. Its current contract workflow is separately updated and pins the immutable contract snapshot to `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`; it runs on pushes to the contract branch, ZIP-probe fix branch and Goal -1 consolidation branch.

Current Goal -1 workflow blob: `7936a78ef3d908919bde00c4f6ca1ddf426d0a26`.

The exact tested runner head `f0eb3c2ba39ff1d902fa5a94d04f347b50b6000f` completed all contract-validation workflow steps successfully in run [51699377255](https://github.com/PeareMichael/Syntax/actions/runs/51699377255), against pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`. That run checked the pinned snapshot, not a claim that every later draft document or runtime behaviour is production-accepted.

The later Goal -1 docs-only commits update evidence indexes and audit records; they do not alter the tested application or contract-validation implementation. The exact successful runner commit remains explicitly identified in the verification checkpoint.

## 3. Disposition

- Preserve both original contract branches and their PR history.
- Treat `fix/zip-probe-maven-invocation` as the more complete probe-workflow lineage relative to the earlier contract branch, but not as a separate production implementation.
- Treat the Goal -1 consolidated workflow and immutable pinned snapshot as the current reproducible reference-validation path.
- Keep the plugin package format, capability catalogue, protocol and diagnostics contract labelled draft.
- Do not infer production archive admission, publisher identity verification, cryptographic signature verification, sandbox isolation, plugin installation or runtime execution from these test harnesses.

## 4. Remaining Goal -1 work

- Complete unique commit and file-level provenance across the full contract family, including all earlier commits not represented by the short pairwise comparison.
- Finish unique commit and file-level provenance across the contract family, including earlier commits not represented by the short pairwise comparison.
- Complete requirements-to-schema-to-validator-to-evidence traceability and the final owner-acceptance review.
- Complete requirements-to-schema-to-validator-to-evidence traceability.
- Preserve all original branches and PRs until the full disposition register and Goal -1 handover are complete.

**No later SYNTAX goal was advanced by this audit.**


## 5. Latest strict-profile verification — 25 December 2026

Run [51699377255](https://github.com/PeareMichael/Syntax/actions/runs/51699377255), job `159816818389`, succeeded on runner commit `f0eb3c2ba39ff1d902fa5a94d04f347b50b6000f` against pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`.

- 82 Python semantic/reference checks.
- Four Draft 2020-12 schemas.
- 10 positive and 3 negative Ajv fixtures.
- 44 deterministic hostile ZIP vectors generated twice and hash-compared.
- 28 structural rejections with exact diagnostic-code assertions; 16 deferred.
- All 16 package-stage cases rejected, including two streaming-stage cases.

The earlier resource-ceiling, directory/data-descriptor, broad-exception, unused-pinned-path, missing-gap and missing-rejection-code findings are resolved at the draft/reference level. No production parser/extractor, real signature verification, publisher trust store, runtime isolation or Android device admission is established.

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

The exact tested runner head `97cb3b4c86028097bead6dfc16b08e2dff4d7f81` completed all contract-validation workflow steps successfully in run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893), against pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`. That run checked the pinned snapshot, not a claim that every later draft document or runtime behaviour is production-accepted.

The later Goal -1 docs-only commits update evidence indexes and audit records; they do not alter the tested application or contract-validation implementation. The exact successful runner commit remains explicitly identified in the verification checkpoint.

## 3. Disposition

- Preserve both original contract branches and their PR history.
- Treat `fix/zip-probe-maven-invocation` as the more complete probe-workflow lineage relative to the earlier contract branch, but not as a separate production implementation.
- Treat the Goal -1 consolidated workflow and immutable pinned snapshot as the current reproducible reference-validation path.
- Keep the plugin package format, capability catalogue, protocol and diagnostics contract labelled draft.
- Do not infer production archive admission, publisher identity verification, cryptographic signature verification, sandbox isolation, plugin installation or runtime execution from these test harnesses.

## 4. Goal -1 completion boundary

The earlier remaining-work bullets in this checkpoint were duplicated and are superseded by the completed provenance and traceability addendum below. The technical audit work recorded here is evidence of consolidation, not owner acceptance of the draft plugin contract or permission to advance to Goal -0.5/Goal 0. Preserve all original branches and PRs.


## 5. Latest strict-profile verification — 25 December 2026

Run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893), job `159824454939`, succeeded on runner commit `97cb3b4c86028097bead6dfc16b08e2dff4d7f81` against pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`.

- 82 Python semantic/reference checks.
- Four Draft 2020-12 schemas.
- 10 positive and 3 negative Ajv fixtures.
- 44 deterministic hostile ZIP vectors generated twice and hash-compared.
- 28 structural rejections with exact diagnostic-code assertions; 16 deferred.
- All 16 package-stage cases rejected, including two streaming-stage cases.

The earlier resource-ceiling, directory/data-descriptor, broad-exception, unused-pinned-path, missing-gap and missing-rejection-code findings are resolved at the draft/reference level. No production parser/extractor, real signature verification, publisher trust store, runtime isolation or Android device admission is established.


## 6. Full contract-family commit and file provenance — 25 December 2026

### 6.1 Complete paginated commit-set comparison

The GitHub commits endpoint was read page-by-page for both branch refs (100 entries on page 1 and 77 on page 2 for each):

- `contract/diagnostics-report-v1`: 177 commit entries.
- `fix/zip-probe-maven-invocation`: 177 commit entries.
- Shared exact commit SHAs: 175.
- Contract-branch-only commits: 2.
- ZIP-probe-fix-branch-only commits: 2.

The four branch-exclusive commits were fetched individually and their changed-file patches inspected:

| Branch | Exact commit | Commit purpose | Changed path | Disposition |
|---|---|---|---|---|
| `contract/diagnostics-report-v1` | `ee9b883222d68df38ed39dedd1d263a45fd3893f` | Invoke the pinned Maven exec-plugin goal explicitly | `.github/workflows/contract-validation.yml` | Preserve the explicit pinned invocation; integrated in the consolidated workflow. |
| `contract/diagnostics-report-v1` | `dd4ce2fcf0653f252877c851a413a2057de51377` | Record successful workflow repair and evidence | `docs/FIRST_TWO_GOALS_ACTION_PLAN.md` | Preserve as historical evidence; the consolidated evidence index carries the current verification record. |
| `fix/zip-probe-maven-invocation` | `c6c53dcba45c3daa6a857e67a3b64d7b75ffbaed` | Apply the same explicit pinned Maven exec-plugin invocation | `.github/workflows/contract-validation.yml` | Same functional fix as the contract branch's workflow commit; preserve original commit lineage. |
| `fix/zip-probe-maven-invocation` | `876ddd560b8ce5bd9b0139c8e763a3b8047b7c68` | Enable validation pushes on the isolated ZIP-probe branch | `.github/workflows/contract-validation.yml` | Branch-specific trigger only; superseded by the consolidated workflow's explicit branch filters. |

The merge base is `279d571e084d4ee4a0b5f43b9bdf76338b724296`. The fresh compare reports two changed paths between the two branch tips: `.github/workflows/contract-validation.yml` and `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`. This corrects the earlier one-path summary. The two workflow histories contain equivalent pinned Maven-goal fixes, while the ZIP-probe branch adds its own push filter and the contract branch adds the successful-run evidence note.

### 6.2 File-level comparison against the Goal -1 consolidation branch

Fresh compares were run from `goal-minus-1/project-consolidation` to each source branch. Both source branches report the same 33 changed paths and the same compare shape (98 commits ahead, 170 behind). This means the contract family is a divergent historical line, not a commit-for-commit descendant of the consolidation branch. The consolidated branch retains the selected current assets; the original source refs remain the provenance record.

The 33 compared paths are:

- **Workflow:** `.github/workflows/contract-validation.yml`.
- **Machine-readable contracts and fixtures:** `contracts/fixtures/README.md`, `contracts/fixtures/fixture-set.json`, `contracts/fixtures/hostile-zip-corpus/README.md`, `contracts/fixtures/jcs-cross-language-vector.json`, `contracts/fixtures/jcs-number-serialization-vectors.json`, `contracts/fixtures/jcs-reference-vectors.json`, `contracts/fixtures/protocol.request-diagnostics-report.json`, `contracts/fixtures/protocol.response-diagnostics-report.json`, `contracts/host-contract.json`, `contracts/plugin-capabilities.json`.
- **Architecture and contract documentation:** `docs/FIRST_TWO_GOALS_ACTION_PLAN.md`, `docs/architecture/BROWSER_AND_PLUGIN_UPDATE_FLOW.md`, `docs/architecture/BROWSER_PRODUCT_DEFAULTS.md`, `docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md`, `docs/contracts/CONTRACT_VALIDATION_PLAN.md`, `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md`, `docs/contracts/PLUGIN_CAPABILITY_CATALOGUE.md`, `docs/contracts/PLUGIN_HOST_CONTRACT.md`, `docs/contracts/PLUGIN_PACKAGE_SPECIFICATION.md`, `docs/contracts/PLUGIN_PROTOCOL.md`, `docs/contracts/PUBLISHER_TRUST_AND_UPDATE_SECURITY.md`, `docs/contracts/README.md`, `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md`, `docs/contracts/ZIP_PARSER_CANDIDATE_AND_STRICT_PROFILE.md`.
- **Schemas:** `schemas/plugin-capability-catalogue.schema.json`, `schemas/plugin-protocol.schema.json`.
- **Reference validation implementation:** `tools/generate_hostile_zip_corpus.py`, `tools/validate_contracts-ajv.mjs`, `tools/validate_contracts.py`, `tools/validate_generated_packages.py`, `tools/zip-parser-probe/pom.xml`, `tools/zip-parser-probe/src/main/java/org/syntax/probe/ZipStructureProbe.java`.

These are compare-path differences, not 33 missing files: the Goal -1 branch contains the selected paths with later reconciled content and a separately pinned immutable validation snapshot. See the file-disposition matrix and plugin contract audit for the selected source-family decisions.

### 6.3 Requirements → schema → validator → evidence traceability

| Requirement area | Authoritative draft source | Machine-readable / fixture coverage | Validator and evidence | Boundary |
|---|---|---|---|---|
| Contract identity and compatibility | `contracts/host-contract.json`; `docs/contracts/PLUGIN_HOST_CONTRACT.md` | Descriptor pins protocol, manifest, package, capability catalogue, fixture-set and acceptance gates | Python validator checks pinned snapshot and semantic relations; independent workflow validates schema/fixtures | Descriptor and contract remain draft; version strings alone do not establish runtime compatibility. |
| Plugin manifest and inventory | `docs/contracts/PLUGIN_PACKAGE_SPECIFICATION.md`; `docs/contracts/CONTRACT_VALIDATION_PLAN.md` | `schemas/plugin-manifest.schema.json`; valid/invalid manifest fixtures; fixture index | Python strict parser and semantic checks; Ajv schema checks; package-stage reference vectors | No production archive extraction, atomic staging or activation. |
| Protocol and capability mapping | `contracts/plugin-capabilities.json`; `schemas/plugin-capability-catalogue.schema.json`; `schemas/plugin-protocol.schema.json` | Request, response, error and diagnostics lifecycle fixtures; positive/negative method cases | Python cross-field checks plus independent Ajv meta-schema/fixture validation | Session binding, broker enforcement, grants/revocation and runtime isolation are not implemented. |
| Publisher statement and digest binding | `schemas/publisher-statement.schema.json`; publisher trust specification | Shape-only positive fixture and invalid non-UTC fixture; JCS cross-language/reference vectors | Python digest/binding checks; Node canonicalization cross-check; Ajv schema validation | Signature fixture is shape-only/test-stub material; no real publisher key, signature trust or revocation system is proven. |
| Hostile archive structure | `contracts/fixtures/package.rejection-cases.json`; strict ZIP profile | 44 indexed vectors generated ephemerally by `tools/generate_hostile_zip_corpus.py` | Java Commons Compress structural probe; Python package-stage checks; exact diagnostic-code assertions | Reference harness only; it does not extract to disk or install packages. |
| Runtime, permissions, quotas and device behaviour | Validation plan §§1, 2.5 and 7; host/runtime design docs | No production runtime/device acceptance fixture set exists | Explicitly deferred to Android host/runtime and device acceptance | Not implemented or validated; must not be inferred from schema/probe success. |

### 6.4 Exact successful and current verification evidence

- Contract/reference run [51701715893](https://github.com/PeareMichael/Syntax/actions/runs/51701715893) succeeded on runner commit `97cb3b4c86028097bead6dfc16b08e2dff4d7f81`, validating the pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`: 82 Python checks, four Draft 2020-12 schemas, 10 positive/3 negative Ajv fixtures, 44 generated ZIP vectors, 28 exact-code structural rejections and 16 package-stage checks.
- Fresh contract/reference run [51703683354](https://github.com/PeareMichael/Syntax/actions/runs/51703683354) succeeded on Goal -1 head `b6427f5e1b42024b488d9e136eebaf41564f56d7); all substantive steps completed, including Python, Ajv, deterministic corpus generation, Commons Compress structural probe and deferred package/streaming checks.
- Fresh JVM-only run [51703683238](https://github.com/PeareMichael/Syntax/actions/runs/51703683238) is still in progress at this addendum's preparation; the JVM test task has completed successfully and JUnit report upload is running. Its final run conclusion must be read back before this evidence is marked complete.

The latest run above is test/reference-only. No APK assembly, signing, emulator launch, install, merge, release, publication, deployment, branch deletion or history rewrite was performed.


## 7. Earlier Draft 2020-12 validation branch provenance — 25 December 2026

A fresh compare from Goal -1 to `validation/draft-2020-12` reports 15 commits ahead, 179 behind and six changed paths. All 15 ahead commits were paginated, identified by exact SHA, fetched and patch-inspected:

- `45d4fd6aa996fedc0f1e79e3660ce0a3db234bec` — initial pinned Python Draft 2020-12 validator.
- `b209f3c2b28f1d122eafc26c77d1683221565d5f` — independent Ajv validator.
- `ebdc3dcac9905f0b3ce06af891f09f119ed9e622` — isolated pinned validation workflow.
- `debf191a1b86a5a337457ed4b1cef8b36d78e5b2` — initial execution status in validation plan.
- `879a2412f680039382e057e49d41aebf62296a6c` — initial validation results record.
- `0f7e7a8bc2e2533d869c7f87d1c06a8712b95a7d` — independent validation checkpoint evidence.
- `b44b1e377c0d3c0efe5aa0fc6ade9567288cfc73` — expanded semantic regression coverage.
- `e8f2037b12aed896cd2fba2d73efc2c1e97b0d22` — expanded validation results.
- `26239e8c59c457e5b29bd8828429ae3ee6bfa244` — semantic validation evidence update.
- `9f4ff339129b26b18d21ea156ce063897ff28cdd` — protocol, storage and publisher semantic vectors.
- `81e817dce09a49d3583b730deaed4c5a2a311249` — correction for explicitly absent capability categories.
- `c7e4d62f57ab3d0870f800342372b90ee737530b` — duplicate health subsystem ID regression.
- `8b5fdeef6832e678e702d6f48c7ddc7929f3d4ac` — 43-check validation results update.
- `27b1afd1e1d55b5332a306d40919b4b00df546a2` — executed validation checkpoint and limits.
- `26c50870987cd4919b977a0e1decceb7805e228f` — action-plan update with 43-check evidence.

### Disposition against the current consolidated candidate

The 15 commits establish the historical 0.1.0-draft validator pipeline pinned to immutable snapshot `4daa91791995facc8a329270ec3be495f3f05bfe`, with 43 Python semantic checks, four schemas, six positive fixtures and three negative fixtures. Preserve the branch and its dated validation record as historical provenance; do not replace the current candidate with this older snapshot.

The Goal -1 branch contains a later 0.2.0-draft reference pipeline and a separately pinned snapshot:

| Current Goal -1 asset | Blob SHA | Selected role |
|---|---|---|
| `.github/workflows/contract-validation.yml` | `7936a78ef3d908919bde00c4f6ca1ddf426d0a26` | Runs the immutable 0.2.0 candidate validation on the source refs and Goal -1 branch; read-only contents permission. |
| `tools/validate_contracts.py` | `de23ca40a5b2f93dd92790027456f0fde2fdff0d` | 82 Python semantic/reference checks, strict JSON parsing, JCS/canonicalization and publisher/package-stage binding checks. |
| `tools/validate_contracts-ajv.mjs` | `518a8c9c559f900dc1da11163a19327ce38a4e0b` | Independent Ajv Draft 2020-12 schema and fixture validation with canonicalization cross-check. |
| `tools/validate_generated_packages.py` | `de06b255ef0a8eae158a07f098f78c8e41348dbf` | Reference package-stage checks for generated hostile ZIP vectors; does not extract to disk, execute plugins or verify real signatures. |
| `docs/contracts/VALIDATION_RESULTS_2026-12-24.md` | `eb800f7b2f32934e1b106d71c2cb8cab60f64841` | Retained and labelled as the historical initial 0.1.0 validation snapshot. |
| `docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md` | `f6edc4d0de050d3e4c4bda418b7afd2d096076b5` | Current 0.2.0 candidate validation record. |

The current 0.2.0 evidence is 82 Python reference checks, four Draft 2020-12 schemas, 10 positive/3 negative Ajv fixtures, 44 deterministic hostile ZIP vectors, 28 exact-code structural rejections and 16 package-stage rejects (including two streaming-stage cases). The latest exact successful current-contract run recorded on Goal -1 is [51704286805](https://github.com/PeareMichael/Syntax/actions/runs/51704286805), on code/test head `ecaf9076ce32778605bd9424424ca2007a47142a`.

### Acceptance boundary

The 0.2.0 candidate remains unaccepted; main's baseline remains 0.1.0-draft. Successful schema/reference tests do not establish production extraction, cryptographic publisher trust, broker/runtime isolation, device acceptance or owner acceptance. Preserve both historical branches and all source evidence. No production plugin implementation, APK build, signing, release or deployment is implied.


## 8. Explicit remaining patch-level limitation — 25 December 2026

The 98 commits reported ahead by the compare from Goal -1 to contract/diagnostics-report-v1 have **not** all been individually fetched and patch-inspected. The 33-path compare, sibling branch pagination and four sibling-exclusive patch reviews provide branch-set and file-level provenance, but do not substitute for reviewing those 98 commit diffs. The 15 unique commits on validation/draft-2020-12 were individually inspected and are historical 0.1.0 validation work; they do not close the 98-commit 0.2.0 branch delta.

Accordingly, the contract-family audit is **partially complete**: sibling branch-set comparison, four exclusive patches, 15 early validation patches, current file-level mapping and requirements/schema/validator/evidence traceability are recorded; the 98 commit patch-level review remains open Goal -1 work. Do not describe the whole contract branch family as fully patch-audited.


## 9. Final 98-commit and 33-path provenance completion — 25 December 2026

This section supersedes the interim limitation in §8. The complete 98-commit unique set reported by the compare from Goal -1 to contract/diagnostics-report-v1 was paginated and **all 98 commits were individually fetched and patch-inspected**. The audit reviewed the contract descriptor/version changes, protocol and capability changes, diagnostics report API/fixtures, RFC 8785 canonicalization vectors, validator evolution, hostile ZIP corpus generator, Commons Compress structural probe, package-stage validator, workflow pinning/invocation fixes and the corresponding evidence/documentation updates.

The 33 changed paths from the branch compare were each checked for presence in the Goal -1 tree. **All 33 are present**; none is missing from the consolidated branch. Their current Goal -1 blob SHAs are:

| Path | Current Goal -1 blob SHA |
|---|---|
| .github/workflows/contract-validation.yml | 7936a78ef3d908919bde00c4f6ca1ddf426d0a26 |
| contracts/fixtures/README.md | ff46de5a4ea5eb2461c1f7c1de1229cb92689024 |
| contracts/fixtures/fixture-set.json | 6cd090451842b570551f11acedbfa0e1605712de |
| contracts/fixtures/hostile-zip-corpus/README.md | 118bee351fa2be98bc2bd3b35a32e3a2a2c5db1b |
| contracts/fixtures/jcs-cross-language-vector.json | f2b577ee26226106b231080ccb444dde61b7a139 |
| contracts/fixtures/jcs-number-serialization-vectors.json | b65ad7d3c8a28a93dc2550509a938038be332b44 |
| contracts/fixtures/jcs-reference-vectors.json | 3faba6bb2e690023f02a6fa550bd8d4ac30e9e57 |
| contracts/fixtures/protocol.request-diagnostics-report.json | 8dbbb941bf55b4385a9b676c7b7691af54f082b1 |
| contracts/fixtures/protocol.response-diagnostics-report.json | 4e8c26a82f0542cfadf67df86cd3287006929b7c |
| contracts/host-contract.json | c51570073d5c203ca487093b20516d99e6742e97 |
| contracts/plugin-capabilities.json | e19afc4901904523f428f039ab697fdc62e4c095 |
| docs/FIRST_TWO_GOALS_ACTION_PLAN.md | 3f4d328ac2d9c9102eba0f95f8ca5aacc3de3499 |
| docs/architecture/BROWSER_AND_PLUGIN_UPDATE_FLOW.md | 802b8fbba1d12c00889a55b6a6346389a143c353 |
| docs/architecture/BROWSER_PRODUCT_DEFAULTS.md | feabe678a1fde26d550f511ce67642e33db42ad8 |
| docs/architecture/REFERENCE_PLUGINS_AND_MASTER_TEMPLATE.md | f59c0691be9f9bd86fd6757c16ea63bfb86884f2 |
| docs/contracts/CONTRACT_VALIDATION_PLAN.md | 83ef18b1480ce972a83d47495e5607287d5bf73e |
| docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md | 4f3c7be37d9a9c7bfb303397491edb600cb6ae0d |
| docs/contracts/PLUGIN_CAPABILITY_CATALOGUE.md | cd5303031bbfbe0e68b18b4f277bfea03b5bc374 |
| docs/contracts/PLUGIN_HOST_CONTRACT.md | 21311cf03e98c9dd1fbd14c57c6ab21dabcf53f9 |
| docs/contracts/PLUGIN_PACKAGE_SPECIFICATION.md | b303e15d68973fdad138a969632daa814d510599 |
| docs/contracts/PLUGIN_PROTOCOL.md | 02acb2a7c0588854c23c7da0c797ce40e0941f8b |
| docs/contracts/PUBLISHER_TRUST_AND_UPDATE_SECURITY.md | 7e64aaa9ad64197961f5941c3c34fd26a5f1d7ed |
| docs/contracts/README.md | 2b5d6e09bea5c329e56cde43a284586eaf38ed8d |
| docs/contracts/VALIDATION_RESULTS_2026-12-24-DRAFT-0.2.0.md | f6edc4d0de050d3e4c4bda418b7afd2d096076b5 |
| docs/contracts/ZIP_PARSER_CANDIDATE_AND_STRICT_PROFILE.md | 5c6f0708ecdaf1d9a2a02c150398cdb32a8ad9de |
| schemas/plugin-capability-catalogue.schema.json | 304502f5aecf701f39c58439dfda49576a1b7a7c |
| schemas/plugin-protocol.schema.json | 08988e57d58188472b9187315e78401aa0d803e0 |
| tools/generate_hostile_zip_corpus.py | d60ae7f3955d679cdfc82edf5cadc1696bfe64bb |
| tools/validate_contracts-ajv.mjs | 518a8c9c559f900dc1da11163a19327ce38a4e0b |
| tools/validate_contracts.py | de23ca40a5b2f93dd92790027456f0fde2fdff0d |
| tools/validate_generated_packages.py | de06b255ef0a8eae158a07f098f78c8e41348dbf |
| tools/zip-parser-probe/pom.xml | 4e006a4d773f303fb4ad1fe8c3bcda4dab1a7073 |
| tools/zip-parser-probe/src/main/java/org/syntax/probe/ZipStructureProbe.java | 81aa2a25247d2203b49fcf38ee96ba28c093360c |

The current Goal -1 versions are the selected later candidates, not blind copies of every historical branch state. The 0.2.0 contract remains unaccepted; main baseline remains 0.1.0-draft. The 15-commit validation/draft-2020-12 branch and four sibling-exclusive commits were separately patch-inspected as recorded in §§6–7.

**Disposition:** the 98-commit patch review and 33-path presence/blob inventory are complete. This closes the contract/validation branch-family patch audit. It does not close Goal -1 overall; browser/recovery historical patch review and final owner acceptance remain open.

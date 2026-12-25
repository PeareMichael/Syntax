# SYNTAX Goal -1 — Plugin Contract and Validation Harness Audit

**Snapshot:** 2026-12-25  
**Source branch:** `fix/zip-probe-maven-invocation`  
**Source head:** `876ddd560b8ce5bd9b0139c8e763a3b8047b7c68`  
**Classification:** Substantial draft contract and validation/reference harness; no production plugin host or runtime.

## 1. Scope and repository disposition

The contract/validation branch has a complete, non-truncated 71-entry tree. It contains:
- Four Draft 2020-12 JSON Schemas.
- A machine-readable capability catalogue.
- Positive, negative and hostile-package fixture indexes.
- A 44-case deterministic hostile ZIP vector generator.
- A Python schema/semantic/protocol reference validator.
- An independent Ajv schema validator and cross-language JCS comparison.
- A Python package-stage/streaming reference validator.
- A disposable Java 17 / Apache Commons Compress 1.28.0 ZIP structural probe.
- Host contract, protocol, capability catalogue, package specification, diagnostics report, parser profile, publisher trust and update design documents.
- Validation plan and result report.

The tree contains no Android app source, production plugin host, runtime adapter, broker, installer, updater, package extraction implementation, publisher trust store, Universal Diagnostics plugin source, second plugin source, plugin template or plugin generator. The branch is not an alternative complete app baseline; its useful contracts and tools must be integrated with the browser branch.

## 2. Immutable validation evidence

### Contract workflow
Workflow: `.github/workflows/contract-validation.yml`, blob `a98439532988fd1d3c7100717acdd777da7a15a7`.

It runs on pushes to the contract/ZIP-probe branches and manual dispatch, with `contents: read`. It checks out:
- A mutable runner checkout containing the validation tools.
- An immutable contract snapshot at `6748b0c9f2f159388da0913f5f19c0be0290353b`.

Pinned tools include Python 3.12, `jsonschema==4.26.0`, `rfc8785==0.1.4`, Node 22, Ajv 8.17.1, ajv-formats 3.0.1 and canonicalize 5.1.0. The Java probe uses Commons Compress 1.28.0 and Jackson Databind 2.23.1. Maven/JDK selection is not explicitly pinned by this workflow.

Successful run **51658834316**, job **159682779451**, tested runner/workflow commit **d2542e10716155457e422857b5708d22e3871903**. The exact job output reports:
- Python semantic/reference validator: **80 checks passed**.
- Four schemas validated with Python Draft 2020-12.
- Independent Ajv Draft 2020-12 validation and positive/negative fixture checks passed.
- Six JCS reference vectors and 26 IEEE-754 number serialization vectors were checked.
- Cross-language Python/JavaScript canonicalization matched.
- 44 deterministic hostile ZIP vectors were generated twice and hash-compared.
- Commons Compress structural probe: 26 rejected before extraction, 16 deferred to later stages.
- Python package-stage reference: 16 rejects, including 2 streaming-stage rejects.

The report explicitly states signature verification is stubbed and the checks do not establish production ZIP parsing, cryptographic trust, production broker or Android runtime.

## 3. Source-level assessment

### Python contract validator
File `tools/validate_contracts.py`, blob `422daf0bd0e67bf369c662d176c5f4bc2bc5c1c6`.

Strengths:
- Strict UTF-8 decoding, BOM rejection, duplicate-key rejection and non-JSON constant rejection.
- Exact pinned checkout check for commit `6748b0c9f2f159388da0913f5f19c0be0290353b`.
- Four schemas and indexed positive/negative fixtures.
- Semantic checks for strict version syntax, API range, immutable capability declarations, canonical ASCII paths, duplicate/casefold collisions, sorted inventory, entry inclusion and empty v1 dependencies.
- Publisher statement identity and digest binding (not signature verification).
- Storage byte/depth/member quotas, health summary shape, request/capability declaration, method-specific response correlation, session match and duplicate outstanding IDs.
- Diagnostics report response shape and no-data-leak checks.
- JCS cross-language/reference and number serialization vectors.
- 80 checks are counted from actual appended result assertions and emitted in the exact CI log.

Limitations:
- This is a test/reference model, not a host broker or runtime.
- Its catalogue parity check compares protocol request methods with capability methods, but does not compare the catalogue's capability IDs/versions with the lifecycle `grantedCapabilities` and `permission_changed` enums in the protocol schema.
- The schema currently omits `diagnostics.report.present` from those lifecycle capability enums even though the catalogue includes it. The current validator does not detect this inconsistency.
- No production message transport, session manager, authorization persistence, cancellation, deadlines or Android storage implementation exists.

### Ajv validator
File `tools/validate_contracts-ajv.mjs`, blob `e9bf0a3bf4496dee1ff42027bfd53c2b55ea8e44`.

Strengths: independent Draft 2020-12 meta-schema/fixture validation and Python-versus-JavaScript JCS comparison with pinned direct package versions.

Limitations: JavaScript `JSON.parse` does not reject duplicate object keys; strict duplicate-key enforcement is provided by the Python reference validator. This script is an independent schema cross-check, not a complete strict protocol parser. It does not independently verify the pinned Git commit.

### Hostile ZIP generator
File `tools/generate_hostile_zip_corpus.py`, blob recorded on the source branch.

It creates a positive control and 44 deterministic malformed/hostile archives in a temporary CI directory, generates each case twice, and compares archive hashes and context. It uses zero-filled 64-byte signature placeholders and explicit test-verifier stubs; it does not create a real key, sign, extract or execute code.

Case coverage includes path traversal, NUL/backslash/drive paths, duplicate and casefold names, non-ASCII names, symlink/special entries, encryption, unsupported compression/flags, local/central mismatch, overlap, duplicate manifest, undeclared/missing/tampered payload, oversized/ratio cases, publisher trust states, API/capability mismatch, ZIP64, multi-disk, truncated/out-of-bounds directory, duplicate offsets, CRC, trailing data, reserved names, file/directory collision, entry mismatch, inventory order, schema migration, statement digest, signature length and timestamp format.

### Python package-stage reference
File `tools/validate_generated_packages.py`, blob `1029e514a1724c4fd2317916437fb823670f3728`.

It validates test archives with Python `zipfile`, schemas, semantic rules, identity/digest binding, stub trust state, exact inventory, payload length/SHA-256, CRC, per-file/total streamed bytes and compression ratio. It does not write extracted files to disk or execute plugin code.

Limitations:
- It relies on the separate Java structural probe to reject path/header/metadata cases before package-stage processing.
- It does not verify real Ed25519 signatures; the signature verifier is explicitly stubbed.
- It is not a production extractor, admission transaction, rollback system or host installer.
- It does not independently verify the pinned checkout commit.

### Java structural probe
File `tools/zip-parser-probe/src/main/java/org/syntax/probe/ZipStructureProbe.java`, 248 lines.

Strengths: file-backed Commons Compress central-directory enumeration; raw EOCD bounds; archive/entry count and central-directory caps; raw UTF-8/ASCII path checks; duplicate/casefold/normalization checks; allowed root/payload prefixes; encryption/flag/compression/platform/special-file checks; local/central header consistency; overflow/range/overlap checks; ZIP64/multi-disk/comment/trailing-data rejection.

Limitations and quality findings:
1. The CLI accepts a `pinned` checkout path but never reads or verifies it. The Python validator verifies the pinned commit, but the Java probe's parameter is currently unused.
2. For cases expected to reject early, the probe catches any generic `Exception` from the parser/library and counts it as a pass. This can hide unexpected runtime/programming failures. It should catch only expected I/O/parser exceptions and fail on unrelated runtime errors.
3. The probe asserts the expected rejection phase, but the case index does not define an expected diagnostic code. A case can pass with a different early rejection reason than its label suggests.
4. The `unicode-normalization-collision` vector is rejected earlier because the strict profile rejects every non-ASCII path. It does not actually exercise the later NFC-collision check. Rename/reword it as a non-ASCII-path rejection or explicitly test NFC only if Unicode paths become permitted.
5. The structural probe does not extract files and must not be described as a production package parser.

### Maven and workflow reproducibility
- The POM pins direct versions for Commons Compress, Jackson, compiler and exec plugins.
- The workflow logs `java -version` and `mvn -version` but does not explicitly select a JDK/Maven toolchain.
- The npm direct package versions and Python package versions are pinned, but no committed npm lockfile is used for this temporary validator installation.
- These are test-harness reproducibility improvements, not blockers to understanding the current evidence.

## 4. Contract-level inconsistencies requiring consolidation

### C-01 — Diagnostics capability omitted from lifecycle grant enums
The capability catalogue includes `diagnostics.report.present` v1. The protocol schema's `lifecycle.start.grantedCapabilities[].id` and `lifecycle.permission_changed.capabilityId` enums include only `ui.panel.present`, `storage.private` and `health.summary.read`. The contract says the protocol schema repeats the closed capability ID set where lifecycle grant events need it, but the validator does not compare these lists. Add the diagnostics capability to both enums and add parity tests before the contract is accepted.

### C-02 — Resource ceilings disagree
The first package-spec draft allowed 200 payload files and 50 MiB total expanded payload. The reconciled profile now uses 64 total ZIP entries (including three fixed root files), at most 61 payload files, 25 MiB compressed archive, 25 MiB total expanded payload, 5 MiB per file, 100:1 expansion ratio, a 64 KiB manifest, a 16 KiB publisher statement, a 64-byte detached signature, a 1 MiB central directory and 240-byte ASCII paths. The manifest schema, package specification, Java structural probe and Python package-stage reference now share these ceilings.

**Resolution — validated at the draft/reference level:** 25 MiB compressed archive; 64 total entries including the three required root files (maximum 61 payload files); 5 MiB per payload file; 25 MiB aggregate payload; 100:1 per-entry expansion ratio; 64 KiB manifest; 16 KiB publisher statement; 64-byte detached signature; 1 MiB central directory; and 240-byte ASCII paths. The manifest schema is reduced to 61 files. CI run [51698080704](https://github.com/PeareMichael/Syntax/actions/runs/51698080704) passed the reconciled schema, reference and 44-case corpus. These remain draft candidate limits, not production enforcement.

### C-03 — Directory entries and data descriptors disagree
**Resolved and validated at the draft/reference level:** the strict parser profile, package specification, Java probe and Python reference probe all reject directory entries and data-descriptor flag bit 3. Only the three required root files and declared regular payload files are permitted. Dedicated directory-entry and data-descriptor-flag vectors pass their expected diagnostic assertions in run [51698080704](https://github.com/PeareMichael/Syntax/actions/runs/51698080704).

### C-04 — Unicode path claim versus ASCII-only rule
The schemas, semantic validator and Java probe require ASCII payload paths. Therefore Unicode normalization collision detection is unreachable for an accepted path. The current Unicode vector proves rejection of non-ASCII names, not a collision after normalization. Make the fixture description accurately state the early ASCII rejection.

### C-05 — Trust-state fixtures use a stub, not a valid signature
The hostile case index describes unknown/revoked publisher cases as if the signature were valid. The generator uses zero-filled placeholder signature bytes and a test-only verifier stub, with `noRealSignature=true`. Update the mutation descriptions to say that the test stub treats the signature as valid for trust-state testing. Do not claim real signature verification.

### C-06 — Health summary scope mismatch
The capability catalogue's prose mentions storage quota usage for the requesting plugin, but the host contract and protocol schema define a fixed coarse status-only summary with no quota field. The strict protocol schema is the machine-readable shape. Defer quota numbers unless a later version explicitly adds and tests them.

### C-07 — Plugin ID mismatch in reference architecture
The reference-plugin document uses provisional IDs `com.pearemichael.syntax.universaldiagnostics` and `com.pearemichael.syntax.sandboxselftest`. The current product defaults and decision register select `com.pearemichael.syntax.plugins.universal-diagnostics` and `com.pearemichael.syntax.plugins.sandbox-self-test`. Update the reference architecture to the canonical planned IDs; keep old IDs only as historical proposals.

## 5. Working decisions for consolidation

1. Keep the plugin contract, schemas and tools as draft reference assets; do not represent them as a production plugin system.
2. Retain Commons Compress 1.28.0 as a parser candidate/probe dependency only; do not add it to the Android app until a separate Android compatibility/dependency proof.
3. Keep the current ASCII-only package path policy.
4. Use the currently implemented strict structural probe behaviour (no directory entries, no data descriptors) and the reconciled conservative limits as the draft v1 candidate profile.
5. Add lifecycle diagnostics capability parity and test it.
6. Correct fixture descriptions so test stubs and ASCII rejection are explicit.
7. Use canonical planned plugin IDs from the current product defaults.
8. Keep Universal Diagnostics as the first future plugin, Sandbox Self-Test as the second, and the reusable template/generator as later work after host/runtime proof.
9. Preserve all 44 hostile vectors and validation tools; do not discard them because they are not production code.
10. Keep publisher trust and production signing as design-only; development key verification is a separate completed fact.

## 6. Next actions

- Re-run contract validation against the reconciled resource-limit schema and package specification; then continue production-host and Android proof as separate future work.
- Update the protocol schema lifecycle enums and Python/JS cross-field checks for diagnostics capability parity.
- Correct ZIP fixture descriptions and expected rejection-code coverage.
- Narrow Java exception handling and make pinned checkout verification explicit.
- Align plugin reference IDs and health-summary documentation.
- Re-run the contract workflow on the exact consolidated contract commit after those changes; no APK build is involved.
- Preserve original branch commits and source files while integrating the reviewed draft assets into the Goal -1 branch.

## 7. Safety and non-acceptance

No plugin runtime, production package parser/extractor, publisher trust store, production key, plugin installer, plugin update system or diagnostics plugin was implemented by this audit. No private key was read. No signing, release, deployment, APK build, merge, branch deletion or history rewrite was performed.


## 8. Correction progress — 25 December 2026

The following findings have been corrected in the Goal -1 branch; the next contract-validation run is still required:

- **C-01 lifecycle diagnostics capability parity — source corrected.** The protocol schema now includes `diagnostics.report.present` in both lifecycle grant/change enums. Two positive lifecycle event fixtures were added. The Python validator now compares catalogue capability IDs with both event allowlists. Fresh Python/Ajv CI evidence passed in run [51695506772](https://github.com/PeareMichael/Syntax/actions/runs/51695506772): 82 Python checks and 10 positive/3 negative Ajv fixtures.
- **C-04 Unicode fixture wording — corrected.** The case now says the non-ASCII paths are rejected by the ASCII-only rule before NFC-collision processing; it no longer claims the NFC collision itself is exercised.
- **C-05 trust-state fixture wording — corrected.** Unknown/revoked cases now explicitly describe the test verifier stub and placeholder signature, not a real valid signature.
- **C-06 health summary — documentation corrected.** The v1 health summary is status-only and does not expose numeric quota or storage values.
- **C-07 plugin IDs — reference architecture corrected.** The canonical planned IDs are now used in the reference-plugin document.

Resolved by the 25 December reconciliation and CI run [51698080704](https://github.com/PeareMichael/Syntax/actions/runs/51698080704): C-02 resource ceilings, C-03 directory/data-descriptor policy, pinned-path verification, narrowed library exception handling, root-file size limits, contiguous local-record/gap checks and exact structural diagnostic assertions.

Still unresolved production gates:
- Production ZIP parser integration and safe extraction/staging/atomic activation.
- Real Ed25519 signature verification, publisher key enrolment, trust/revocation lifecycle and rollback protection.
- Production plugin broker/runtime isolation, permissions enforcement and storage quotas.
- Android host integration, device/emulator compatibility, performance and end-to-end install/update/remove acceptance.
- Final owner acceptance of the draft contract and threat/privacy review.

Historical checkpoint at the time of this audit addendum: `1aa595a409d8dc9ae09599c133ca3f9bc1c6a803`. The current Goal -1 branch head and PR statistics are recorded in `GOAL_MINUS_1_PROJECT_CONSOLIDATION.md`; PR #10 remains open/draft and unmerged.


## 9. Latest contract validation — 25 December 2026

Run [51695506772](https://github.com/PeareMichael/Syntax/actions/runs/51695506772), job `159804077345`, succeeded on runner commit `2761df407b6421a30122c534b452e9158e804b03` with pinned snapshot `e92f3f44001f524fb1ce3f40ef75e1f4d90d0784`.

- 82 Python semantic/reference checks passed.
- Four schemas passed.
- Ajv passed 10 positive fixtures and 3 negative fixtures, including both diagnostics lifecycle events.
- 44 deterministic hostile ZIP vectors were generated twice with matching hashes.
- Structural probe: 26 early rejections; 16 deferred to package-stage checks.
- Package-stage reference checks passed.

C-01, C-02 and C-03 are resolved and validated at the draft contract/reference level. The probe harness corrections are also validated. No production plugin parser, extractor, trust store, runtime or Android device implementation is established by these runs.


### Re-run after browser integration

Run [51696193081](https://github.com/PeareMichael/Syntax/actions/runs/51696193081) succeeded on the Goal -1 integration branch with the same 82 Python checks, four schemas, 10 positive/3 negative Ajv fixtures, 44 deterministic ZIP vectors and 26/16 structural/package-stage split. This is the latest contract-validation confirmation; it does not close C-02/C-03 or production plugin gates.


## 10. Final draft-profile and probe-harness correction — 25 December 2026

Run [51698080704](https://github.com/PeareMichael/Syntax/actions/runs/51698080704), job `159812586015`, succeeded on runner commit `cef3817dbdc9b6cdc5765494569c23ffc013fec4` against pinned snapshot `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`.

- 82 Python semantic/reference checks passed.
- Four Draft 2020-12 schemas passed.
- Ajv passed 10 positive and 3 negative fixtures.
- 44 hostile ZIP vectors were generated twice with matching hashes.
- 28 structural rejections passed exact expected diagnostic-code assertions; 16 were deferred.
- Python package-stage reference checks rejected all 16 deferred cases, including two streaming cases.
- New directory-entry and data-descriptor-flag vectors passed.
- Resource ceilings, root metadata size limits and the 64-entry/61-payload limit are aligned.
- Java probe now verifies the pinned case index, narrows caught library failures to I/O exceptions, asserts diagnostic codes and rejects archive preambles/gaps/unreferenced bytes.

The test harness is still not production admission code. The signature verifier remains a test stub, package-stage checks do not extract to disk, and no real publisher trust, plugin runtime or Android device behaviour is proven.

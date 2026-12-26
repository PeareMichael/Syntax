# JVM Host Contract Consumer — Preparation Plan

**Status:** Isolated JVM consumer CI and independent Device 2 contract validation passed; production host migration remains unaccepted  
**Selected test-harness pin:** `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`  
**Contract:** `syntax.plugin-host 0.2.0-draft` / Host API `1.1.0`  
**Production host migration:** Not accepted; the 0.1.0 host baseline remains unchanged.

## Pin lock

The consumer must refuse to run unless the checkout is exactly `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`. It must also verify these contract blobs before reading fixtures:

- `contracts/host-contract.json`: `c51570073d5c203ca487093b20516d99e6742e97`
- `contracts/plugin-capabilities.json`: `e19afc4901904523f428f039ab697fdc62e4c095`
- `contracts/fixtures/fixture-set.json`: `6cd090451842b570551f11acedbfa0e1605712de`
- `schemas/plugin-protocol.schema.json`: `08988e57d58188472b9187315e78401aa0d803e0`
- `schemas/plugin-capability-catalogue.schema.json`: `304502f5aecf701f39c58439dfda49576a1b7a7c`

A changed SHA, version, missing fixture or unknown schema must fail closed. No branch name or latest-tag lookup may replace the immutable pin.

## Module boundary

The standalone JVM-only test module lives under `tools/jvm-contract-consumer/`. It is deliberately not included in `settings.gradle`, the Android app runtime, production source sets or the app dependency graph. Its pinned test dependencies and validator versions allow it to run without Android SDK, device access, signing credentials or release secrets.

## Initial implementation

The initial consumer includes:

1. **Snapshot loader:** verify the immutable commit and five contract blob SHAs; read artifacts with `git show`.
2. **Schema validation:** Draft 2020-12 validation for indexed positive and negative fixtures.
3. **Contract parity:** compare protocol request methods, capability catalogue methods and lifecycle capability IDs.
4. **Protocol correlation simulator:** test response ID, originating method and session correlation; duplicate, unsolicited, late and cross-session response rejection.
5. **Capability simulator:** test manifest declaration, explicit grant, default-deny and dispatch-time revocation. This is simulation only.
6. **Diagnostics simulator:** test foreground/user-initiated launch gating, one request per launch, revocation and minimal plugin response.
7. **Fixture inventory:** check indexed fixture paths, hostile archive counts and RFC 8785 vector inventory.

These are test-harness checks, not production runtime or security enforcement.

## CI execution

The workflow `.github/workflows/jvm-contract-consumer.yml` runs the standalone Maven test suite on relevant pushes and pull requests, and supports manual workflow dispatch. It checks out complete Git history so the immutable candidate commit is available, provisions JDK 17, and runs:

```sh
mvn --batch-mode --no-transfer-progress -f tools/jvm-contract-consumer/pom.xml test
```

The workflow and corrected branch head were read back from GitHub. Latest run [52001497267](https://github.com/PeareMichael/Syntax/actions/runs/52001497267) completed successfully on head `8d40791b5ef939688881546cce1112ade1697344`. Maven compiled all four test sources and reported **19 tests passed; 0 failures, 0 errors, 0 skipped** (8 schema/fixture tests, 6 diagnostics capability-simulator tests, 5 protocol-correlation tests). The latest source also tightens semantic-fixture assertions to require each fixture's intended failure reason and verifies diagnostics requests reject unknown parameters and unsupported detail levels. An intermediate run exposed an incorrect Jackson `JsonNode` mutation type; it was corrected to use `ObjectNode`, and the final run passed. Earlier failed/cancelled attempts are not counted as passing evidence.

## Independent Device 2 validation evidence

The canonical Device 2 snapshot is in `PeareMichael/Syntax-plugin-foundation`, branch `contract/0.2.0-draft-snapshot`, exact checked head `1f9d3233befd44851fcf4e8e934891b8f6a022ea`. Its copied contract artifacts match the host authority commit `293baa3555d3292b93427fbc203b01d3415c805f`; the JVM test-harness pin `d2ad1276fc4633f06011c1a1e254c1870d80bc8d` is an earlier exact host commit with the same five blob pins and 44-case fixture snapshot.

- Host authority validation: [run 51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008) passed on `293baa3555d3292b93427fbc203b01d3415c805f`.
- Device 2 copied-snapshot validation: [run 51709366395](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51709366395) passed on `1f9d3233befd44851fcf4e8e934891b8f6a022ea`.
- Python validator: 82 checks passed, including Draft 2020-12 meta-schema checks, semantic/capability/protocol checks, strict JSON parsing, diagnostics data-boundary checks, and RFC 8785 Python reference/number vectors.
- Independent Ajv: all four Draft 2020-12 meta-schema checks, catalogue schema, 10 positive and 3 negative fixtures passed; Ajv 8.17.1, ajv-formats 3.0.1.
- RFC 8785: six reference vectors and 26 IEEE-754 number vectors passed in Python and JavaScript; the cross-language canonical output matched between Python rfc8785 0.1.4 and JavaScript canonicalize 5.1.0.
- Hostile ZIP corpus: all 44 deterministic vectors were generated twice and hash-compared. Commons Compress 1.28.0 structurally rejected 28 cases and deferred 16 to package-stage checks. The package-stage reference validator rejected all 16 deferred cases, including two streaming-stage limits; the positive control passed.
- Cross-repository pin gate: the host JVM workflow now checks out Device 2 at immutable commit `1f9d3233befd44851fcf4e8e934891b8f6a022ea`, verifies the host source pin `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`, compares the complete `contracts/` and `schemas/` path inventories and blob SHAs, and verifies the selected independent validator/tool blobs. This gate and the 19-test JVM suite passed again in [run 52001497267](https://github.com/PeareMichael/Syntax/actions/runs/52001497267) on PR head `8d40791b5ef939688881546cce1112ade1697344`.
- Snapshot parity detail: a recursive Git-tree comparison of host source commit `293baa3555d3292b93427fbc203b01d3415c805f` and Device 2 head `1f9d3233befd44851fcf4e8e934891b8f6a022ea` confirms all `contracts/` and `schemas/` blobs match. The Ajv validator, hostile-ZIP generator, package-stage validator and ZIP probe also match their host-source blobs. The Device 2 Python validator is a repository-adapted copy: its only logic differences are replacing the host Git-HEAD pin check with a handoff-pin/descriptor check, because Device 2's Git HEAD is not the host repository's source commit. Four `docs/contracts/` files also differ as Device 2 documentation updates, and two later host-only files are absent from Device 2. Therefore the core normative contract/schema/fixture snapshot is aligned, but the earlier blanket statement that all 45 paths are byte-identical should not be repeated without qualification.
- These are independent contract/reference checks only. The ZIP probe does not extract files or execute plugins; the package validator uses a test-only signature-verifier stub. No production ZIP parser, cryptographic publisher trust, Android broker/runtime or device acceptance is proven.

## Minimum acceptance suite

- Exact commit and five blob-pin checks.
- Descriptor/catalogue/fixture-set version consistency.
- Exact catalogue/protocol method parity and unique method ownership.
- Every positive fixture passes its declared schema; every negative schema fixture fails.
- Manifest semantic negative fixtures fail for the intended reason.
- Diagnostics request accepts only `overview` or `detailed`; unknown parameters fail.
- Diagnostics success response contains only `reportId` and `presentation=accepted`.
- Diagnostics request without manifest declaration or explicit grant is denied.
- Revocation blocks the next dispatch; repeated request in one launch is denied.
- Response ID, originating method and session must match; duplicate outstanding IDs and cross-session replies are rejected.
- Fixture index paths resolve; the independent Device 2 run generated and checked all 44 hostile ZIP vectors, with 28 structural rejections and 16 package-stage reference rejections.
- Six RFC 8785 reference vectors, 26 number-serialization vectors and the Python/JavaScript cross-language vector passed.

## Non-goals

This harness does not implement a ZIP parser, publisher trust, signature verification, Android broker, runtime sandbox, native diagnostics UI, clipboard/export, device permission enforcement or production lifecycle management. Passing tests cannot be represented as production security or device proof.

## Gate

Keep the consumer disconnected from production host code until owner review accepts the contract migration and the independent Python/Ajv/hostile-archive validation results are recorded. Do not build an APK, sign, install, merge, release, publish or deploy as part of this work.

# JVM Host Contract Consumer — Preparation Plan

**Status:** Initial isolated test-only consumer implemented; execution evidence pending  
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

The workflow and corrected branch head were read back from GitHub. Run [51999271858](https://github.com/PeareMichael/Syntax/actions/runs/51999271858) completed successfully on head `51c62e8ba625bd290b9d4b098c7e3350906b7360`. Maven compiled the test sources and reported **19 tests passed; 0 failures, 0 errors, 0 skipped** (8 schema/fixture tests, 6 diagnostics capability-simulator tests, 5 protocol-correlation tests). The first run exposed a missing `InputFormat` import in `ContractSchemaFixtureTest`; the import was added in commit `cf624a388f7afc01d13bd1d0f57ee358f13d1199`, and the successful run validates the corrected source. Earlier cancelled runs are not counted.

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
- Fixture index paths resolve; the current test checks the declared hostile-archive and RFC 8785 inventory counts, but does not yet execute the hostile ZIP corpus or compare canonicalization vectors against an implementation.
- RFC 8785 reference and number vectors match the pinned implementation (still outstanding).

## Non-goals

This harness does not implement a ZIP parser, publisher trust, signature verification, Android broker, runtime sandbox, native diagnostics UI, clipboard/export, device permission enforcement or production lifecycle management. Passing tests cannot be represented as production security or device proof.

## Gate

Keep the consumer disconnected from production host code until owner review accepts the contract migration and the independent Python/Ajv/hostile-archive validation results are recorded. Do not build an APK, sign, install, merge, release, publish or deploy as part of this work.

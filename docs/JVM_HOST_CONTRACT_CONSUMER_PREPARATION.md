# JVM Host Contract Consumer — Preparation Plan

**Status:** Prepared design; implementation not started  
**Selected test-harness pin:** `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`  
**Contract:** `syntax.plugin-host 0.2.0-draft` / Host API `1.1.0`  
**Production host migration:** Not accepted; the 0.1.0 host baseline remains unchanged.

## Pin lock

The consumer must refuse to run unless the checkout is exactly `d2ad1276fc4633f06011c1a1e254c1870d80bc8d`. It must also verify these contract blobs before reading fixtures:

- `contracts/host-contract.json`: `c51570073d5c203ca487093b20516d99e6742e97`
- `contracts/plugin-capabilities.json`: `e19afc4901904523f428f039ab697fdc62e4c095`
- `contracts/fixtures/fixture-set.json`: `6cd090451842b570551f11acedbfa0e1605712de`
- `schemas/plugin-protocol.schema.json`: `08988e57d58188472bba827dac1c1185931d062`
- `schemas/plugin-capability-catalogue.schema.json`: `304502f5aecf701f39c58439dfda49576a1b7a7c`

A changed SHA, version, missing fixture or unknown schema must fail closed. No branch name or latest-tag lookup may replace the immutable pin.

## Module boundary

Create a standalone JVM-only test module under `tools/jvm-contract-consumer/`. It must not be included in the Android app runtime, alter the browser/installer UI, or change the app's Gradle dependency graph. Pin all test dependencies and validator versions. The module must be runnable without Android SDK, device access, signing credentials or release secrets.

## Consumer layers

1. **Snapshot loader:** verify commit and blob SHA allowlist; load descriptor, schemas, catalogue and fixture index.
2. **Schema validator:** Draft 2020-12 meta-schema validation and fixture validation; strict format checking.
3. **Contract parity checker:** compare protocol request method enum, capability catalogue methods, capability IDs, lifecycle capability enums, and descriptor versions.
4. **Protocol model:** typed request, success/error response and lifecycle event parsing with unknown-field rejection.
5. **Session simulator:** outstanding request map keyed by session + ID; method/result correlation; duplicate, late, unsolicited and cross-session response rejection.
6. **Capability simulator:** manifest declaration + explicit grant required; default deny; dispatch-time revocation checked before invocation. Clearly marked simulation only.
7. **Diagnostics simulator:** foreground explicit launch, one request per launch, exact detailLevel enum, no report payload returned, revocation and denial tests.
8. **Fixture runner:** positive and negative fixture inventory, expected rejection reasons, hostile archive case index and RFC 8785 vector inventory.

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
- Fixture index paths resolve; declared counts and hostile archive case IDs are unique and consistent.
- RFC 8785 reference and number vectors match the pinned implementation.

## Non-goals

This harness does not implement a ZIP parser, publisher trust, signature verification, Android broker, runtime sandbox, native diagnostics UI, clipboard/export, device permission enforcement or production lifecycle management. Passing tests cannot be represented as production security or device proof.

## Gate

The design is ready for a test-only implementation. Keep the consumer disconnected from production host code until owner review accepts the contract migration and the independent Python/Ajv/hostile-archive validation results are recorded. Do not build an APK, sign, install, merge, release, publish or deploy as part of this work.

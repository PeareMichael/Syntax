# SYNTAX Plugin Host Contract 0.2.0-draft — Owner Handoff Acceptance

**Decision date:** 25 December 2026  
**Decision:** ACCEPTED for the canonical Device 2 development handoff only.  
**Production status:** Remains draft; no production-runtime, release, trust or Android-device acceptance is implied.

## 1. Explicit owner decision

The owner explicitly approved freezing the existing `syntax.plugin-host 0.2.0-draft` snapshot as the canonical Device 2 handoff and bootstrapping the independent plugin repository.

This acceptance is limited to:
- using the exact immutable contract/schema/fixture snapshot as the development compatibility baseline;
- copying that snapshot without divergent edits into the dedicated Device 2 repository;
- creating independent conformance CI and a plugin-side development baseline;
- using the accepted snapshot to coordinate later cross-repository implementation.

It does not waive any draft contract gate or approve a production runtime, security claims, publisher enrolment, signing, release, publication, deployment, APK build, installation or Goal 0 start.

## 2. Immutable source pin

- Authority: `PeareMichael/Syntax`
- Source branch: `goal-minus-0.5/engineering-readiness`
- Exact source commit: `293baa3555d3292b93427fbc203b01d3415c805f`
- Contract: `syntax.plugin-host 0.2.0-draft`
- Protocol: `syntax.plugin/1`
- Manifest schema: v1, JSON Schema Draft 2020-12
- Package: `syntax-plugin-zip/1`
- Host API: `1.1.0`
- Capability catalogue: `1.1.0-draft`
- Fixture set: `syntax.plugin-contract 0.2.0-draft`

The source commit is the pin. No mutable tag is used as a substitute for the exact commit.

## 3. Device 2 bootstrap and parity

- Repository: `PeareMichael/Syntax-plugin-foundation`
- Branch: `contract/0.2.0-draft-snapshot`
- Final handoff branch commit at this record: `1f9d3233befd44851fcf4e8e934891b8f6a022ea`
- Handoff document: [docs/CONTRACT_HANDOFF.md](https://github.com/PeareMichael/Syntax-plugin-foundation/blob/contract/0.2.0-draft-snapshot/docs/CONTRACT_HANDOFF.md)
- Independent conformance workflow: [run 51709281182](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/51709281182), success on predecessor D2 commit `e584975dcbe44e81ef49da8e0a9e309dc39e5f20).
- Source contract validation: [run 51708715008](https://github.com/PeareMichael/Syntax/actions/runs/51708715008), success on exact source commit.
- Source Android JVM-only workflow: [run 51708715035](https://github.com/PeareMichael/Syntax/actions/runs/51708715035), success on exact source commit; no APK assembly.

Git tree read-back compared the source commit with the Device 2 handoff tree: **45 of 45 copied contract/schema/fixture/validation files had identical Git blob SHAs**. The only common-path mismatch was the repository-specific root README. Two additional D2-only files are the handoff record and independent workflow.

A documentation-only update then advanced the D2 branch to `1f9d3233befd44851fcf4e8e934891b8f6a022ea`; its exact-head conformance rerun was still in progress when this record was created. Record its final outcome in the Goal -0.5 closeout after read-back.

## 4. Boundaries and unresolved production gates

The contract stays a draft. The source documentation and validation evidence explicitly do not prove:
- production ZIP parser/extractor or transactional package admission;
- real Ed25519 signature verification, publisher trust enrolment, rotation or revocation;
- AndroidX JavaScriptSandbox availability, isolation, termination or enforceable resource limits on target devices;
- production host broker, grants, lifecycle, UI, storage or update rollback;
- physical-device compatibility or an end-to-end install/run/update flow.

Device 2 owns plugin-side SDK consumption, package tooling, examples and compatibility tests. Device 1 retains host authority and the canonical contract. Website JavaScript remains separate from plugin code.

## 5. Stop and next-phase boundary

Goal -0.5 may close after exact-head Device 2 conformance succeeds and the combined source/handoff evidence is read back and recorded. At closure, stop and wait. Do not begin Goal 0 until the owner separately instructs continuation.

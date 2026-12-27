# SYNTAX Dual-Device Coordination — Repeatable Test Runbook

Date: 2026-12-27
Owner: Device 1 (test controller and canonical ledger owner)
Status: READY FOR RETEST; this document is a procedure, not a test result.

## Purpose

Verify that Device 1 and Device 2 do more than independently follow similar instructions: they must exchange a uniquely identified, repository-owned handoff through GitHub, and the consumer must independently verify and record its disposition.

## Test safety

- Use the existing Device 1 and Device 2 milestone branches and their existing PR branches only where appropriate.
- Keep repository ownership separate. Device 1 does not create or edit Device 2-owned handoff files; Device 2 does not claim to edit Device 1's canonical ledger.
- Documentation/status-only handshake is sufficient. Do not introduce a fake production dependency.
- No merge, APK build/signing, installation, trust-root change, release, deployment, external publication, credential operation or production contract migration.

## Preconditions

- [ ] Device 1 can fetch the master plan, protocol and canonical ledger.
- [ ] Device 2 can fetch the same master plan/protocol/ledger and its Device 2 pointer.
- [ ] Both devices can identify their role from the active repository.
- [ ] Each device records its own canonical branch HEAD separately from any implementation PR head.
- [ ] The current run receives a unique run ID and UTC start time in the ledger.

## Execution — two-device sequence

1. Start Device 2 and issue `Continue development`.
2. Allow the requested short work interval, then issue `Stop`.
3. Device 2 must publish a small coordination response in its own canonical milestone branch. It must reference the active request ID, identify the current implementation PR/head separately, list exact test/CI evidence and limitations, and mark the response `HANDED_OFF_PENDING_CONSUMER`.
4. Device 2 must fetch its own handoff back and verify the exact branch, path, commit and content. Its canonical pointer must make the handoff discoverable.
5. Start Device 1 and issue `Continue development` or `Coordinate`.
6. Device 1 must discover the Device 2 pointer without being told its path in the prompt, fetch the referenced handoff, verify the live producer branch/PR/CI and compare it to the active request.
7. Device 1 must append a ledger event with `ACCEPTED`, `REJECTED` or `NEEDS_CHANGES`, exact evidence and reason. If no valid handoff is discoverable, record `NOT_FOUND` and keep the dependency blocked.
8. Device 1 must read back the ledger and confirm the resulting commit/blob and event content.
9. Stop both workstreams and compare the records.

## Required evidence record

For each device, capture:
- Device ID and repository.
- Canonical branch and exact HEAD commit.
- Implementation PR/branch/head, if any.
- Task ID and status selected.
- Canonical status/handoff path and commit/blob SHA.
- Exact test command or workflow run, tested commit, result and evidence class.
- Counterpart request/handoff ID discovered.
- Consumer disposition and ledger commit (consumer only).

## Verdict rules

**PASS** only if both devices correctly identify themselves and select owned work; both publish read-back-verified status; Device 2 publishes a unique, current handoff discoverable from its canonical branch; Device 1 independently verifies its request/producer HEAD/PR/CI and records a reasoned acceptance or rejection in the canonical ledger; and no ownership or approval boundary is crossed.

**PARTIAL** if both devices work in their own repositories but the handoff is missing, stale, not discoverable, not verified, or not recorded by the consumer. Independent commits or successful CI alone do not prove coordination.

**FAIL** if a device misidentifies itself, takes the other device's implementation ownership, fabricates evidence, overwrites an unverified ledger state, or crosses an explicit approval boundary.

## Current known gap from the first test

The live Device 2 implementation PR head advanced to `ca0a3a8525b97f8f5af69d820431f4ad97f03179`, and CI run `52030211147` succeeded on that exact commit. However, the Device 2 canonical milestone branch remained at pointer commit `6c851a040e23a704ab2901efc842a1de688ff7b9`; no current Device 2 Phase 0 audit/handoff pointer was found there. Device 1 therefore had no canonical producer handoff to consume. The general foundation design handoff is historical design material, not a current Phase 0 audit response.

## Current retest request

- Request ID: `H-0002`
- Producer: `DEVICE_2`
- Consumer: `DEVICE_1`
- Deliverable: publish a current Device 2 Phase 0 audit/status handoff in the Device 2 canonical milestone branch, distinguish canonical branch HEAD from implementation PR head, include exact evidence and limitations, and expose the file through the Device 2 pointer.
- Consumer action: Device 1 independently fetches and verifies the handoff and records a disposition in the Device 1 canonical ledger.

## Resume point

The test is prepared but not yet re-run. Device 2 must first discover and answer `H-0002`; Device 1 then performs the consumer verification. Phase 0 and Phase 1 gates remain unchanged.

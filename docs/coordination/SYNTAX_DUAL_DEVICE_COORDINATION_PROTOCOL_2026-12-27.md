# SYNTAX Dual-Device Coordination Protocol

**Status:** Permanent operating protocol; subordinate to the SYNTAX PMS Master Plan  
**Authority:** `PeareMichael/Syntax` master-plan branch  
**Applies to:** Device 1 (`PeareMichael/Syntax`) and Device 2 (`PeareMichael/Syntax-plugin-foundation`)  
**Purpose:** Make generic continuation requests device-aware and coordinate work through verified shared records without merging repository ownership.

## 1. Authority and identity

1. The Device 1 SYNTAX PMS Master Plan is the single authority for goals, phases, milestone acceptance, security rules and approval boundaries.
2. Each device must identify itself from its repository and configured workstream before acting. Device 1 must not infer it is Device 2, and vice versa. If the active repository cannot be established, stop before making changes and ask for the repository/role.
3. Device 1 owns the Android host/PMS. Device 2 owns the reusable plugin foundation/SDK/templates and plugin-side reference implementations. The ownership lists in the master plan remain binding.
4. A task marked BOTH requires coordinated contributions, but each device changes only its own repository unless the master plan explicitly assigns otherwise.
5. The Device 2 pointer is an index to the master plan and this protocol, not a second roadmap.

## 2. Generic command routing

Treat these user requests as device-aware commands when issued in either workstream:
- **Continue development / Continue / Development:** recover authority and live state, identify this device's next eligible owned task, then execute the shortest safe path autonomously.
- **Show progress:** report this device's workstream and the reconciled shared milestone state, with evidence classifications.
- **Coordinate / Check coordination:** reconcile both repositories' latest coordination records, dependencies, handoffs and evidence; identify safe parallel work and the next cross-device action.
- **Check the other device:** inspect the other device's published handoff/coordination records; do not assume its local uncommitted work or claim it is complete.
- **Stop / Pause:** stop safely, record exact resume point and blockers, and present the DEVELOPMENT action.

Do not require the user to repeat the device identity, milestone, or ownership instructions when the active repository proves them. If a user explicitly names a phase/milestone, obey it only if it is compatible with the master plan and this device's ownership.

## 3. Mandatory startup/recovery sequence

Before every new development session or generic continuation:
1. Establish device identity from the active repository and confirm the repository name.
2. Fetch the current master plan and this protocol from the authoritative Device 1 branch. Read the Device 2 pointer when operating on Device 2.
3. Fetch the coordination ledger and latest counterpart handoff/status record from the other repository.
4. Inspect this repository's current branch, exact HEAD, working-tree state available to the agent, open relevant PRs, changed paths and latest CI/test evidence.
5. Reconcile all records against live GitHub state. A written claim is not proof of a current branch, merged PR, passing CI or executed test.
6. Determine current phase, tasks owned by this device, prerequisite states, approval gates and safe independent work.
7. Update the coordination ledger/status record before or after meaningful work; verify every saved write by reading it back and confirming repository, branch, path, commit and content.
8. Continue only eligible work. Never wait idly for the other device if safe independent work remains.

If the master plan, protocol or ledger cannot be fetched, do not invent state or proceed with cross-device/contract-dependent changes. Continue only clearly safe local work if its boundaries are independently established; otherwise stop and surface the blocker.

## 4. Task ownership and routing

Every actionable task in shared coordination records must have:
- Stable task ID.
- Master-plan phase/milestone.
- Owner: `DEVICE_1`, `DEVICE_2`, or `BOTH`.
- Repository and relevant branch/commit.
- Status: `NOT_STARTED`, `READY`, `IN_PROGRESS`, `BLOCKED`, `PASS`, `FAIL`, or `NOT_RUN`.
- Prerequisites/dependency task IDs.
- Exact acceptance evidence required.
- Approval gate, if any.
- Next action and responsible device.

A device may autonomously perform only tasks it owns, or explicitly shared tasks within its assigned portion. It must not implement the other device's work as a shortcut. It may review, specify, test against a documented interface, or raise a handoff request without taking ownership.

## 5. Cross-device dependency and handoff protocol

1. The requesting device records a handoff request with a unique ID, requested owner, reason, required input/output, acceptance criteria, priority and blocking status in its repository and the shared coordination ledger.
2. The receiving device discovers the request during startup/recovery, validates it against the master plan and its own ownership, and either accepts it, requests clarification, or records why it is rejected/deferred.
3. The receiving device performs the task in its own repository and publishes a handoff containing exact repository, branch, commit, paths, artifact hashes where relevant, tests actually run, CI links/status, limitations and any required consumer action.
4. The receiving device updates the ledger with the handoff reference and marks the request ready for verification; it does not mark the request accepted merely because it published a result.
5. The requesting/consuming device independently fetches and verifies the handoff, checks compatibility and required evidence, and records `ACCEPTED`, `REJECTED` or `NEEDS_CHANGES` with reasons.
6. A dependency is satisfied only when the consumer records acceptance. A producer's claim of completion alone does not unblock dependent work.
7. If blocked, each device continues safe independent work and records the smallest actionable unblock request.

Use GitHub records as the durable coordination channel. Do not assume direct device-to-device messaging, shared local files, shared working trees or background execution exists.

## 6. Shared coordination ledger

The canonical ledger is:
`PeareMichael/Syntax` → `docs/coordination/SYNTAX_DUAL_DEVICE_COORDINATION_LEDGER_2026-12-27.md`
on the authoritative master-plan branch.

The ledger records:
- Current phase and milestone.
- Latest verified Device 1 and Device 2 repository/branch/HEAD snapshots.
- Owned task queue and statuses.
- Open handoff requests and their acceptance states.
- Cross-device blockers and safe parallel work.
- Latest verified test/CI evidence and evidence class.
- Approval gates and explicit approvals, without treating silence as approval.
- Last reconciliation timestamp and next actions for each device.

Each device must append/update its own status and handoffs through its own authorized repository workflow, and reconcile the canonical ledger. Since the canonical ledger is in Device 1's repository, Device 2 must submit a proposed ledger update in its own handoff/status record; Device 1 incorporates it and reads it back. Device 2 must never claim it directly updated Device 1's repository unless a verified write actually occurred.

Avoid concurrent blind overwrites. Fetch the latest file and blob SHA immediately before updating; if the SHA changed, re-fetch and reconcile before retrying. Preserve history by recording dated snapshots or append-only event entries rather than erasing prior evidence.

## 7. Evidence and truth rules

- Record exact repository, branch, commit, path, PR and workflow run.
- Distinguish plugin-local tests, host JVM/CI tests, instrumentation compilation, executed instrumentation, real host runtime, and owner physical-device checks.
- Mark results PASS / FAIL / BLOCKED / NOT RUN. A missing result is NOT RUN, not PASS.
- Contract drafts/candidates are not production authority until Device 1 records explicit owner acceptance and both repositories pin the accepted version.
- A package is not trusted, admitted, installable or executable because Device 2 built or validated it.
- A test fixture, mock, simulator or plugin-local harness cannot prove host behaviour.
- A saved document does not count as implementation progress.
- Never infer the counterpart's uncommitted state or assume a handoff was consumed.

## 8. Approval and safety boundaries

This protocol does not grant new permissions. All master-plan approval boundaries remain in force, including explicit approval for APK build/signing, merge, release, deployment, external publication, trust-root/key changes, credentials/security-sensitive access, spending and legal commitments. No silence, automated status or cross-device request constitutes approval.

No private signing keys or plugin-held GitHub credentials are transferred. Host trust, consent, install authority, permission enforcement and runtime authority remain Device 1 responsibilities.

## 9. Pause and resume

When pausing, each device records:
- Last verified branch and HEAD.
- Last completed task and evidence.
- In-progress/uncommitted work and whether it is safe to resume.
- Open dependencies and who owns them.
- Exact next action and approval needed.
- A visible **DEVELOPMENT** resume action in its user-facing response.

On resume, repeat the startup/recovery sequence rather than trusting a stale conversational summary.

## 10. Acceptance criteria for this protocol

The protocol is operational when:
- Both repositories contain a clear pointer to the same authoritative protocol and master plan.
- Both devices can identify their role from repository context.
- Generic continuation requests route to the current device's own eligible task.
- Cross-device dependencies use explicit request → producer handoff → consumer verification/acceptance.
- The ledger records evidence and current state without claiming unseen work.
- Approval and repository separation boundaries remain unchanged.


## 11. Enforced coordination handshake and freshness rules

The coordination channel is GitHub, not elapsed time or simultaneous-looking activity. A pair of commits on separate repositories is independent activity until a producer handoff is discovered and a consumer acceptance is recorded.

### 11.1 Canonical record locations

- Device 1 authoritative plan/protocol/ledger: `PeareMichael/Syntax`, branch `milestone/device-1-host-autonomous-remaining-work-2026-12-26`, under `docs/coordination/`.
- Device 2 producer handoffs/status: `PeareMichael/Syntax-plugin-foundation`, branch `milestone/device-2-plugin-foundation-autonomous-remaining-work-2026-12-26`, under `docs/handoffs/` or `docs/coordination/`.
- A feature/PR branch may contain implementation work, but it is not the canonical coordination pointer unless its handoff is explicitly referenced from the Device 2 coordination branch and read back.
- A PR description, commit message, CI run, or old general handoff is not by itself a current coordination handoff.

### 11.2 Required producer handoff envelope

Every cross-device response must include all of:
1. Unique handoff ID and the request ID it answers.
2. Producer and consumer device IDs.
3. Producer repository, exact branch, exact HEAD commit, and canonical handoff file path.
4. Implementation PR and PR head, if relevant, explicitly distinguished from the coordination branch.
5. Summary of deliverables and exact paths.
6. Tests actually executed, command/workflow run IDs, exact tested commit, result, and evidence category.
7. Known limitations, unverified claims, and explicit consumer actions.
8. A proposed ledger event; the producer must not claim consumer acceptance.

The producer first writes the handoff to its own repository, then fetches it back and verifies branch, path, commit and content. It must publish a discoverable pointer from its canonical coordination branch. No cross-repository write is implied.

### 11.3 Consumer discovery and acceptance

On every Continue/Development/Coordinate request, the consumer must:
1. Fetch the canonical counterpart coordination branch and enumerate its current handoff/status records.
2. Fetch the exact referenced handoff file and verify that its recorded producer HEAD and PR head match live GitHub state.
3. Check that the request ID, task ownership, prerequisites and acceptance criteria match the ledger/master plan.
4. Verify CI against the exact commit claimed; never transfer a workflow result to a different commit.
5. Record one of `ACCEPTED`, `REJECTED`, or `NEEDS_CHANGES` in the consumer-owned canonical ledger, with evidence and reason.
6. Only after `ACCEPTED` may the dependent task be marked unblocked. A producer's status remains `HANDED_OFF_PENDING_CONSUMER` until then.

If no current handoff exists, record `NOT_FOUND` or `NOT_SUBMITTED`, keep the dependency blocked, and continue safe independent work.

### 11.4 Stale, missing, and mismatched records

- Record branch HEADs independently from PR heads. Do not assume a feature branch advances the canonical coordination branch.
- A coordination pointer that has not been updated after a new handoff is stale, even if the feature PR has new commits.
- If a referenced file is missing, the ref cannot be fetched, the commit differs, or CI is not tied to the exact source commit, acceptance is `NEEDS_CHANGES` or `NOT_RUN`, not PASS.
- Preserve previous handoff events; append a new event rather than rewriting history to make a test look successful.
- Timestamp records in UTC. Timing is useful for ordering, but a 30-second run duration is not proof of coordination.

### 11.5 Repeatable coordination test outcome

A test run is PASS only when both devices independently identify their roles, select owned work, publish read-back-verified canonical status, one device submits a uniquely identified handoff, the other discovers and verifies it, and the consumer records acceptance/rejection with a reason in the canonical ledger. A run with two independent commits but no consumed handoff is PARTIAL/FAIL for cross-device coordination.

Do not create artificial cross-device dependencies merely to make a test pass. Use a small documentation/status handoff that is safe, owned by the producer, and independently verifiable.

# First PMS Update — Delivery Priority Decision

**Decision date:** 2026-12-29  
**Repository:** `PeareMichael/Syntax`  
**Working branch:** `dev/pms-milestone1-consolidated-integration-2026-12-28`  
**Related pull request:** #45  
**Decision status:** Accepted by the user in chat; recorded here for project continuity.

## 1. Decision

Prioritise delivery of the first usable SYNTAX PMS update as the immediate execution target for the remaining authorised Milestone 1 work.

This is a **delivery-priority and sequencing decision only**. It does not create a new milestone, replace Milestone 1, expand product scope, reduce acceptance requirements, or change the authoritative roadmap/action-plan acceptance criteria.

The existing approved Milestone 1 scope and its acceptance criteria remain authoritative. The first update is the delivery target through which the in-scope Milestone 1 PMS work is completed and evidenced.

## 2. First-update delivery sequence

Work in this order, while continuing independent dependency-ready tasks in parallel where safe:

1. **Stabilise the existing PMS implementation**
   - Complete the already-approved Plugin Manager and PMS behaviour assigned to Milestone 1.
   - Resolve implementation, integration, lifecycle, storage, permissions and recovery defects within the existing scope.
   - Preserve browser-owned management surfaces and the documented plugin/host security boundary.

2. **Resolve validation blockers**
   - Fix genuine application and test defects without weakening assertions.
   - Investigate CI Android/WebView provider compatibility, including missing mandatory JavaScript sandbox capabilities.
   - Keep unsupported or unverified capabilities fail-closed; do not simulate, skip or downgrade required security capabilities to obtain a green build.
   - Run the required JVM and Android instrumentation suites against the exact candidate commit.

3. **Verify the candidate build**
   - Build the authorised CI/debug candidate APK.
   - Verify package metadata, expected application identity, artifact integrity and the applicable debug-signature checks.
   - Verify upgrade/data-preservation and recovery properties to the extent required by existing Milestone 1 acceptance criteria.
   - Record the exact source commit, workflow runs, test results, artifact identifier and checksum.

4. **Prepare first-update handoff**
   - Provide the verified candidate artifact, version/build identity, checksum, concise installation instructions and known limitations.
   - Confirm compatibility and upgrade prerequisites from available evidence.
   - Do not represent a CI/debug APK as a production/release-signed package.

5. **Owner-controlled device acceptance**
   - Physical installation/update on the user's device, any production signing or release-signing operation, and final owner-device acceptance remain separate approval gates.
   - After the user authorises the relevant action, capture real-device installation and operation evidence before marking device acceptance complete.

## 3. Milestone 1 scope and exclusions remain unchanged

This decision does not move later roadmap phases into Milestone 1 and does not defer or remove any requirement already assigned to Milestone 1.

In particular:
- No new Diagnostics product scope, Universal Diagnostics delivery, master-template extraction, second-plugin proof, or later plugin-ecosystem expansion is pulled into this first-update priority unless it is already explicitly required by the authoritative Milestone 1 acceptance criteria.
- No existing Milestone 1 acceptance criterion may be silently waived, reclassified as optional, or marked complete without evidence.
- No security gate, permission requirement, package validation, lifecycle guarantee, recovery requirement or test assertion may be weakened to accelerate delivery.

## 4. Approval boundaries retained

This decision does **not** authorise:
- owner-device installation or update;
- production/release signing or use of production signing credentials;
- merge of PR #45;
- public release, publication or distribution;
- deployment;
- Milestone 2 or later milestones.

PR #45 remains a development pull request until its existing review and acceptance gates are satisfied.

## 5. Evidence and status at decision time

The latest inspected Android workflow was run **#52426578168** on branch head **`bf415b1005fc8c630553f3f7fb97ce5af07ce2bc`**.

- JVM unit tests: **404 passed**.
- API 35 instrumentation: **46 passed, 2 failed**.
- The artifact was uploaded and inspected.
- The remaining failures include an installer assertion mismatch and the mandatory JavaScript sandbox capability `JS_FEATURE_MESSAGE_PORTS` not being exposed by the tested WebView provider.
- Instrumentation enforcement and dedicated APK metadata/signature verification did not complete successfully in that run.

These are the verified starting conditions for the delivery-priority work, not a claim that the candidate is ready to install.

## 6. Reporting rule

Report these states separately:
- **Engineering complete:** all in-scope Milestone 1 implementation and repository acceptance requirements are evidenced.
- **First update candidate verified:** the candidate APK and required automated checks are verified for the exact commit.
- **Owner-device accepted:** the user has separately authorised and completed installation/update and confirmed operation on the actual device.

Never collapse these states into a single “complete” status.

---

**Authority:** User instruction in the 2026-12-29 conversation: adopt the First PMS Update delivery plan as the priority while keeping Milestone 1 scope and acceptance criteria unchanged.

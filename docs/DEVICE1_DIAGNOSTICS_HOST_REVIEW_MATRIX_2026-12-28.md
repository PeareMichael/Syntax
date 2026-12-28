# Device 1 — Diagnostics host review matrix (SY-DIAG-01)

**Review date:** 28 December 2026  
**Repository:** `PeareMichael/Syntax`  
**Review branch:** `device-1/personal-pms-browser-updater-followup-2026-12-27`  
**Device 1 PR:** #27 (draft, open, unmerged)  
**Device 1 reviewed head:** `1e3e5adffa6072162772dd98fc839c2554fc492c`  
**Device 2 repository/PR:** `PeareMichael/Syntax-plugin-foundation` PR #4 (draft, open, unmerged)  
**Device 2 live reviewed head:** `cbc4068b3d54a463fb2538b1417349bcfff8f044`

## 1. Review outcome

**Host integration decision: retain the existing production contract (Option A); defer Diagnostics integration.** Device 2's Diagnostics implementation and report schema remain useful draft contract/reference material, but are not accepted as a production host interface. The host branch reviewed here remains on the 0.1.0-draft / Host API 1.0.0 contract and does not implement the Diagnostics capability, method, report provider, host report persistence or native report UI.

No production contract migration is made by this review. No API downgrade, speculative adapter, capability substitution, trust decision or package-profile relaxation is permitted.

## 2. Evidence pins and freshness

| Evidence | Exact identity | Review treatment |
|---|---|---|
| Device 1 host PR | #27, head `1e3e5adffa6072162772dd98fc839c2554fc492c` | Live PR metadata; authoritative for reviewed host candidate |
| Device 1 contract proposal | PR #20, head `7edd3331473f76f55c4aa02b848b81b4951a19e8` | Draft/test-only reconciliation; not owner acceptance |
| Device 2 Diagnostics PR | #4, head `cbc4068b3d54a463fb2538b1417349bcfff8f044` | Live PR metadata; review source |
| Device 2 last explicitly documented full CI | run `52193478068`, tested commit `59eb7e139423a59e6227df21a5bf116bbe206313` | 164 passed, 0 failed, 0 skipped; this is not evidence for the newer PR head |
| Device 2 report schema | `docs/contracts/diagnostics-report-v1.schema.json` | Draft schema on Device 2 branch |
| Device 2 report specification | `docs/contracts/DIAGNOSTICS_REPORT_SPECIFICATION.md` | Draft; declares Host API 1.1.0 and capability v1 |
| Device 2 report publisher proposal | `docs/contracts/GITHUB_REPORT_PUBLISHER_INTERFACE_V1.md` | Host-only draft port; no production provider or credentials |

A fresh workflow-run lookup by the current Device 2 PR head did not return an exact-head run. Therefore the 164-test result above is retained as the last explicitly documented passing checkpoint only; it is not promoted to current-head CI evidence. Obtain and reconcile a successful run on the live head before relying on newer changes.

## 3. Host source review

The following exact Device 1 source files were read from the live PR #27 branch:

- `app/src/main/java/com/pearemichael/syntax/plugin/PluginHostOperationBroker.java`
- `app/src/main/java/com/pearemichael/syntax/plugin/PluginHostOperationRegistry.java`
- `app/src/main/java/com/pearemichael/syntax/plugin/PluginCapabilityEnforcer.java`

### 3.1 Broker allowlist and dispatch

The broker's method policy is a closed static allowlist containing only:

- `ui.panel.present`
- `storage.get`
- `storage.put`
- `storage.delete`
- `health.summary.read`

The parameter validator and response validator are also method-specific. Unknown methods are rejected; a method without a registered handler returns `HOST_UNAVAILABLE`. The Diagnostics request shape (`detailLevel`) and response shape (`reportId`, `presentation=accepted`) are not implemented. No `diagnostics.report.present` policy exists.

**Disposition:** correct fail-closed behaviour for the current host contract; Diagnostics remains unsupported. Do not add the method in isolation because capability catalogue, descriptor, protocol schemas, consent/foreground binding and host report lifecycle must be accepted and pinned together.

### 3.2 Handler registry and report provider

The production registry currently wires host-owned adapters for private storage, native panel presentation and health summary. It has no Diagnostics report provider, report repository, native report presenter, export flow or report deletion/retention interface.

The health-summary handler is not a substitute for Diagnostics. Its result contract is a different, narrower data model and cannot be used to imply report generation, schema validation or privacy filtering.

**Disposition:** no Diagnostics host handler/provider exists in this reviewed source.

### 3.3 Capability authority

The enforcer re-reads plugin enabled state, installed-package/publisher verification, manifest-declared capability, supported version and current permission grant at each operation. It fails closed when package/trust verification or permission storage fails. This is a suitable existing enforcement seam, but the host's supported capability catalogue and permission UI/store must explicitly include the new capability before it can be used.

The current session model does not itself prove that a request is tied to a foreground, explicit user launch or that only one Diagnostics invocation is permitted per launch. Those are additional host lifecycle/consent obligations, not consequences of a capability grant alone.

**Disposition:** reuse the existing authorization boundary only after an accepted contract decision; add launch-scoped invocation authority and revocation tests as separate host-owned controls.

## 4. Device 2 contract/security review

### 4.1 Plugin-facing boundary

The Device 2 report specification requires a request containing only `detailLevel` and a response containing only an opaque report ID plus accepted acknowledgement. Report contents remain host-owned and must never cross back into plugin code. The report is read-only, foreground/user-initiated, default-deny, one request per explicit launch, and checked at dispatch time.

**Review:** the stated boundary is appropriate as a candidate. The host must enforce it; plugin-side SDK tests cannot establish that enforcement.

### 4.2 Report model and privacy

The report schema is closed to unknown properties and constrains the report sections, plugin metadata, aggregate counts, recent errors and redaction metadata. Device 2 includes valid and negative fixtures and a Python semantic/privacy validator plus independent Ajv validation.

Host acceptance still requires independent validation of every field's source and transformation. In particular:
- no URLs, browsing history, page/search content, cookies, credentials, account/device identifiers, paths, content URIs, network endpoints, plugin storage/source/logs, raw exceptions, stack traces or key material;
- only host-owned enums and bounded metadata for recent errors;
- no fabricated values; unavailable sources map to explicit unknown/unavailable values;
- aggregate totals must reconcile with source snapshots;
- display names and other plugin-controlled strings require strict validation/redaction;
- report content must not be returned by the broker, callbacks, logs or error messages.

**Disposition:** candidate schema/fixtures are suitable inputs for threat/privacy review, not yet an accepted host schema or proven host redactor.

### 4.3 Publisher interface

The publisher proposal is explicitly host-internal and must not become a plugin capability or transport method. It proposes local-first persistence, configured destination aliases, per-report consent receipts, digest binding, idempotency and host-owned credentials.

No actual Device 1 secure credential store, destination allowlist, receipt authority, provider adapter or provider test route has been established by the reviewed host source. The proposal must remain disabled and non-operational until those interfaces receive separate review and approval. Diagnostics report generation itself must not depend on publisher availability.

**Disposition:** publisher proposal is deferred; no credentials, provider calls or publication are authorised by this review.

## 5. Compatibility and contract decision

The current host and Device 2 proposal are materially different:

| Surface | Current host | Device 2 proposal |
|---|---|---|
| Host contract | `0.1.0-draft` | `0.2.0-draft` |
| Host API | `1.0.0` | `1.1.0` |
| Capability catalogue | `1.0.0-draft` | `1.1.0-draft` |
| Fixture set | `0.1.0-draft` | `0.2.0-draft` |
| Diagnostics method | absent | `diagnostics.report.present` |
| Diagnostics capability | absent | `diagnostics.report.present@1`, default deny |
| Manifest payload file bound | 200 | 61 |
| Expanded payload bound | 50 MiB | 25 MiB |
| ZIP directory entries | optional safe entries | forbidden |
| ZIP data descriptors | permitted when metadata/stream checks agree | forbidden |

This is not a safe no-op version update. In addition to the Diagnostics method, package acceptance limits change. Existing package compatibility and migration/rejection impact require explicit owner decision.

**Owner decision — Option A approved on 28 December 2026:** retain host contract `0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft` and the existing package-acceptance profile. Diagnostics capability/method and all API 1.1.0-dependent work remain deferred. Do not adopt Device 2's proposed 61-file / 25 MiB package limits or its ZIP directory/data-descriptor restrictions. PR #20 and PR #4 remain proposals and do not override this decision.

## 6. Host implementation work that can proceed without contract migration

The following work is contract-independent and may continue on Device 1's branch without enabling Diagnostics:

1. Preserve and strengthen existing broker method/parameter/result allowlist tests.
2. Add regression coverage proving unknown methods and Diagnostics requests are rejected by the current host contract with fixed, non-sensitive errors.
3. Add host-owned report-model design notes and data-source inventory without wiring them into production.
4. Identify authoritative source APIs and snapshot boundaries for app/build identity, engine status, Android API, updater verification state, plugin lifecycle aggregates, capability permission states and bounded error categories.
5. Review lifecycle teardown, session revocation and stale-session fencing for the later launch-scoped Diagnostics admission gate.
6. Keep the report/publisher feature entirely absent from production UI and runtime until the contract and interfaces are accepted.

## 7. Acceptance matrix

| Requirement | Current evidence | Status |
|---|---|---|
| Live Device 2 PR/source reviewed | PR #4 head recorded; report spec/schema and handoff read | REVIEWED, draft only |
| Exact-head Device 2 CI | No run returned for live head; last documented run is on older commit | BLOCKED |
| Host contract/API matches Device 2 | API 1.0.0 vs 1.1.0 | DEFERRED — Option A intentionally retains host API 1.0.0 |
| Host capability catalogue includes Diagnostics | Current host catalogue remains 1.0.0-draft; Diagnostics is not accepted | DEFERRED — contract-dependent |
| Broker request/response method | Not implemented | BLOCKED |
| Foreground/user-launch and one-shot gate | Not established for Diagnostics | BLOCKED |
| Host report source aggregator/redactor | Not implemented | BLOCKED |
| Schema/semantic validation in host | Not implemented | BLOCKED |
| Host-controlled report persistence/retention | Not implemented | BLOCKED |
| Native overview/detail, Copy/Export UI | Not implemented | BLOCKED |
| Publisher credential/allowlist/provider boundary | Proposal only | DEFERRED |
| Physical-device install/run/revoke/remove | No accepted evidence in reviewed PR | NOT RUN / BLOCKED |

## 8. Safety and scope

This review does not change the production contract, capability catalogue, runtime, permissions, package profile, signing identity, trust store, release workflow or public state. It does not authorise plugin installation/execution, credentials, signing, publisher enrolment, provider calls, merge, release or deployment. PR #27 remains draft/open/unmerged.

**Next implementation gate:** continue contract-independent host hardening, regression tests and data-source inventory against the owner-approved API 1.0.0 baseline. Do not implement the Diagnostics production method or migrate the package profile. Reopening this decision requires a new explicit owner approval and a matched immutable contract pin.


## 9. Owner decision and continuation update — 28 December 2026

- The owner explicitly approved **Option A**: retain the existing production contract.
- Device 1 remains pinned to host contract `0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft` and the existing package-acceptance profile.
- Device 2's Diagnostics API 1.1.0 proposal and stricter package profile are not accepted for production. Diagnostics-specific method, capability, report persistence and UI remain deferred.
- Contract-independent Device 1 work may continue. No Device 2 reassignment, production contract migration, package-profile migration, merge, APK build/sign, release or publication is authorized by this decision.
- Follow-on hardening: the broker's bounded JSON-shaped input copier now detects cyclic in-process Map/List object graphs using active-container identity tracking. It rejects cycles as fixed `INVALID_PARAMS` rather than risking unbounded recursion/StackOverflowError; repeated non-cyclic references remain accepted by the copier. Regression tests cover both cases.
- This follow-on changes no protocol method, schema, capability, package limit, permission decision or Diagnostics support.
- Exact-head source/test checkpoint: `ea6305fd862a80cb80e7009beca6a5ff42275138`.
- Android/JVM workflow [52202474605](https://github.com/PeareMichael/Syntax/actions/runs/52202474605): **SUCCESS** on that exact head. Parsed artifact `18012402588`: **338 tests across 29 XML suites; 0 failures, 0 errors, 0 skipped**. The broker suite contains 22 tests, including the new cyclic-graph and repeated-reference cases.
- Android instrumentation test-source compilation: **SUCCESS**. The workflow runs JVM unit tests and compiles Android instrumentation test sources only; it does not assemble an APK or execute emulator/physical-device tests.
- Plugin contract validation [52202474572](https://github.com/PeareMichael/Syntax/actions/runs/52202474572): **SUCCESS** on the same exact head, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- Test artifact: `syntax-browser-unit-test-reports`, ID `18012402588`, expires 4 January 2027. No test artifact implies device acceptance.


## 10. Unsupported declared capability snapshot hardening — 28 December 2026

- Defense-in-depth review found that the runtime capability snapshot methods skipped declared capabilities absent from the host's supported catalogue. A plugin with stale/corrupt metadata and a persisted grant for an unsupported capability could therefore receive a partial startup grant snapshot instead of being rejected at the startup boundary.
- Both `grantedCapabilities()` and the alternate `getGrantedCapabilities()` now fail closed with a fixed `IOException` when any declared capability is unsupported. Supported capabilities still require their current explicit grant; no capability is added or granted by this change.
- Regression tests cover both snapshot entry points using a plugin record that declares `diagnostics.report.present` while the approved API 1.0.0 catalogue does not support it. The test deliberately includes a persisted grant to prove that a grant cannot make an unsupported capability acceptable.
- Source commit: `1e7b4623e8c253bdf99932ab3e1fae352f27b8c5`; source blob: `4e05319c8eb331c2ad532cef3830353044bdb46e`.
- Test commit: `4f3fed6d1d1accf8a22967d66efff141da4455f0`; test blob: `7653149c8e9ffde7a234f7d9fa32638fc593c70d`.
- Exact-head Android/JVM workflow [52202806739](https://github.com/PeareMichael/Syntax/actions/runs/52202806739): **SUCCESS** on `4f3fed6d1d1accf8a22967d66efff141da4455f0`. Parsed artifact `18013241996`: **340 tests across 29 XML suites; 0 failures, 0 errors, 0 skipped**. Capability-enforcer suite: 17 tests; broker suite: 22 tests.
- Android instrumentation test-source compilation: **SUCCESS**; no APK assembly or emulator/physical-device execution.
- Plugin contract validation [52202806734](https://github.com/PeareMichael/Syntax/actions/runs/52202806734): **SUCCESS** on the same exact head, including Python Draft 2020-12 semantic validation and independent Ajv cross-check.
- This is contract-independent enforcement of the existing API 1.0.0 capability catalogue. It does not implement Diagnostics, change package acceptance, or alter Device 2's workstream.


## 11. Lifecycle-controller / start-gate integration regression — 28 December 2026

- Added `disableInvalidatesOldStartAndBlocksNewAdmissionUntilStopAndMetadataFinish` to `PluginRuntimeLifecycleControllerTest`.
- The regression composes the actual `PluginRuntimeStartGate` with the lifecycle controller's `beginTransition` / `endTransition` callbacks. It proves that disable invalidates a previously issued start token, rejects a fresh start while the runtime stop and durable metadata update are in progress, releases the fence after completion, and permits a later fresh start.
- Test source commit: `1ad620125dbea79ce14eb3f95075f6dec07473c9`; test blob: `1a2e4bff6559d088a8811d61368d0f3e06a889d1`.
- Branch/PR head read-back matches the test commit. **Exact-head CI is pending**: the GitHub repository integration did not expose a workflow-dispatch action, and the contents-API commit did not produce an automatic push/pull-request run. Do not count this new regression as passed until the Android/JVM workflow is manually dispatched on the Device 1 branch and its JUnit artifact is inspected.
- Previous tested source checkpoint remains `4f3fed6d1d1accf8a22967d66efff141da4455f0`: 340 tests across 29 suites, 0 failures/errors/skips, plus successful plugin contract validation. That evidence predates this new test.
- No production code changed in this continuation; this is additional concurrency regression coverage only. No APK build/signing, device execution, plugin execution, merge, release or publication.


## 12. Lifecycle/start-gate integration coverage extended to revoke and remove — 28 December 2026

- Extended `PluginRuntimeLifecycleControllerTest` with three combined controller/gate concurrency regressions:
  - `disableInvalidatesOldStartAndBlocksNewAdmissionUntilStopAndMetadataFinish`
  - `revokeInvalidatesOldStartAndBlocksNewAdmissionUntilGrantRemovalAndStopFinish`
  - `removeInvalidatesOldStartAndBlocksNewAdmissionUntilMetadataRemovalFinishes`
- Together they exercise the actual `PluginRuntimeStartGate` from lifecycle-controller callbacks. Each test checks that a pre-transition token becomes stale, a fresh start is rejected while stop and durable metadata/permission operations are in progress, and a new token is accepted only after the transition releases its fence.
- Latest test source commit: `1e0f58cca3e1130a86d9b17113cba10c8daf6a47`; test blob: `215f7c66f795b5c44244b74216638ee9b6b594f4`.
- Exact-head CI remains **pending** for these three added tests. The prior 340-test success is on commit `4f3fed6d1d1accf8a22967d66efff141da4455f0` and predates this test-only extension. Manually dispatch the Android/JVM workflow on the Device 1 branch and inspect the resulting JUnit artifact before marking these regressions passed.
- No production source, contract, capability catalogue or package-acceptance profile changed. No APK build/signing, device execution, plugin execution, merge, release or publication.


## 13. Lifecycle/start-gate integration regressions — exact-head CI result, 28 December 2026

- Final test source commit: `e5667de2d8295c0a6258fe838bd78466eeccbbb5`; test blob: `1273e23133aeb6f13c47982a5000363d69ccac75`.
- The three combined disable/revoke/remove lifecycle/start-gate regressions all pass. `PluginRuntimeLifecycleControllerTest` now contains 14 passing tests.
- Android/JVM workflow [52203462942](https://github.com/PeareMichael/Syntax/actions/runs/52203462942): **SUCCESS** on the exact test source commit. JUnit artifact `18013950880` was downloaded and parsed directly: **343 tests across 29 XML suites; 0 failures, 0 errors, 0 skipped**. Instrumentation test-source compilation also passed.
- Plugin contract validation [52203462934](https://github.com/PeareMichael/Syntax/actions/runs/52203462934): **SUCCESS** on the same exact source commit, including Draft 2020-12 schema/fixture/semantic validation and independent Ajv cross-check.
- A first run on the preceding test commit exposed one incorrect expected event sequence in the new remove regression (the test omitted its own `start:blocked` observation). Corrected the assertion in `e5667de2d8295c0a6258fe838bd78466eeccbbb5`; the subsequent exact-head run above passes. No production-code change was needed.
- The workflow ran JVM unit tests and compiled Android instrumentation test sources only. It did not assemble an APK or execute an emulator/physical-device test.
- This exact-head evidence validates source/test behaviour only; physical-device runtime acceptance, protected signing, plugin execution, merge and release remain separate gates.


## 14. Permission persistence failure precedence during runtime stop — 28 December 2026

- Source hardening commit: `010149dd3be81df0aed27afe90249895129d29c4`; `PluginRuntimeLifecycleController.java` blob `67d419d3f7649abb589fd84ca0c479b48b28a62f`.
- Review found that `revoke` and explicit-denial paths used `finally { stopper.stop(...) }`. If durable permission persistence threw `IOException` and runtime shutdown also threw, Java's finally semantics replaced the primary persistence exception with the stop exception. That hid the actual authorization-store failure from callers and diagnostics.
- Updated both paths to preserve the permission persistence exception as primary, attach any runtime-stop `RuntimeException`/`Error` as a suppressed exception, and still release the lifecycle transition in the outer `finally`. When persistence succeeds, a stop failure remains the primary propagated failure. The granted-permission path is unchanged.
- Added regressions `revokePreservesPermissionFailureWhenRuntimeStopAlsoFails` and `explicitDenialPreservesPersistenceFailureWhenRuntimeStopAlsoFails`.
- Test source commit: `7a5607ef8087f5b07e79d7b1a44dba272831da82`; test blob `1af277054cd332df500f402cab9e13f57a395823`.
- Exact-head CI for these new source/tests is **pending**. Trigger/inspect the Android/JVM unit-test workflow on the latest Device 1 branch head and inspect the JUnit artifact before counting these regressions as passed.
- No host API, capability catalogue, package-acceptance rule, Diagnostics implementation, Device 2 task, signing, APK, merge or release was changed.


## 15. Permission persistence failure precedence — exact-head CI result, 28 December 2026

- Tested branch head: `42e59c2dde90d76b7aba623638bc5306756b3edf`. The three commits since the prior checkpoint contain only the lifecycle-controller source fix, its two regression tests and this evidence record.
- Android/JVM workflow [52203834825](https://github.com/PeareMichael/Syntax/actions/runs/52203834825): **SUCCESS** on the exact branch head. JUnit artifact `18014325112` was downloaded and parsed directly: **345 tests across 29 XML suites; 0 failures, 0 errors, 0 skipped**.
- `PluginRuntimeLifecycleControllerTest`: **16/16 passed**, including both new regressions:
  - `revokePreservesPermissionFailureWhenRuntimeStopAlsoFails`
  - `explicitDenialPreservesPersistenceFailureWhenRuntimeStopAlsoFails`
- Android instrumentation test-source compilation: **SUCCESS**. The workflow did not assemble an APK or run an emulator/device.
- Source fix commit: `010149dd3be81df0aed27afe90249895129d29c4`; regression-test commit: `7a5607ef8087f5b07e79d7b1a44dba272831da82`; exact-head workflow/evidence commit: `42e59c2dde90d76b7aba623638bc5306756b3edf`.
- No Host API/catalogue/package-acceptance change, Diagnostics API adoption, Device 2 reassignment, APK build/signing, plugin execution, physical-device acceptance, PR merge or release.


## 16. Session close-listener failure isolation — exact source review and CI dispatch anomaly, 28 December 2026

- Reviewed the current PluginCapabilityEnforcer.Session close-listener lifecycle. Previously, close() invoked listeners sequentially without isolation: one listener throwing a RuntimeException could prevent later listeners from running, leaving their associated broker/session cleanup incomplete even though the session was already marked closed.
- Session.close() now routes each registered callback through notifyCloseListener, which isolates a RuntimeException per callback so subsequent cleanup callbacks still execute. addCloseListener() uses the same helper when a listener is registered after closure, preserving immediate notification without allowing callback failure to escape.
- Added closeNotifiesEveryListenerEvenWhenOneFails: a first listener throws, a second listener is still notified, repeated close remains idempotent, and a late listener is notified immediately.
- Source commit: 18fc7fc3df6fb00a0181f1b5d166fa33355b8192; source blob: 94b12ad14ca88ca0a42d04e7f268a9884526d089.
- Regression test commit: 29a20ac8cc40a0c456e8a5c6756f7c6cce2b30c8; test blob: 2bd1a92c6fccb9b00922c2ed98b5d2e682a7e7f5.
- The regression was read back from the Device 1 branch. Static source inspection confirms the helper is used for both ordinary and late listeners.
- Android/JVM workflow [52203991836](https://github.com/PeareMichael/Syntax/actions/runs/52203991836) was created for exact branch head ba1603000b9f20b0d164fbfdd266cea41f3bd51b, but GitHub reports the run status as pending, with total_count: 0 jobs and total_count: 0 artifacts. No JUnit XML exists to inspect. This is a dispatch/queue anomaly, not a passing test result; the new regression is NOT YET VERIFIED BY CI.
- Plugin contract validation [52203991755](https://github.com/PeareMichael/Syntax/actions/runs/52203991755) completed successfully on the same exact head. It validates the unchanged contract schemas/fixtures, not the Android/JVM regression.
- Do not infer success from the older 345-test result on 42e59c2dde90d76b7aba623638bc5306756b3edf; that run predates this session-close change.
- Next: cause a fresh push-triggered Android/JVM workflow from a documentation-only evidence update, then inspect its run jobs and JUnit artifact. If GitHub again leaves the run pending with no jobs, preserve the failure state and request the user to dispatch the workflow manually rather than claiming a pass.
- No production API, capability catalogue, package-acceptance rule, Diagnostics support, Device 2 assignment, APK build/signing, physical-device execution, merge, release or publication was changed or authorised.

## 17. Broker admission cleanup after a failing close listener — 28 December 2026

- Follow-on source review confirmed that session close listeners are a cleanup boundary: if an earlier listener throws, later broker cleanup must still run. PluginCapabilityEnforcer.Session.close() now isolates each RuntimeException and proceeds through the remaining callbacks; late listeners use the same guarded path.
- Added failingEarlierCloseListenerCannotLeakBrokerSessionAdmissionSlot to PluginHostOperationBrokerTest. It registers a throwing listener before the broker registers its cleanup listener, dispatches once to create broker admission state, closes the session, then admits 128 fresh sessions. This proves the broker's listener still reclaims the first slot rather than leaking capacity.
- Session-enforcer regression: closeNotifiesEveryListenerEvenWhenOneFails.
- Session-enforcer source commit: 18fc7fc3df6fb00a0181f1b5d166fa33355b8192; source blob: 94b12ad14ca88ca0a42d04e7f268a9884526d089.
- Session-enforcer test commit: 29a20ac8cc40a0c456e8a5c6756f7c6cce2b30c8; test blob: 2bd1a92c6fccb9b00922c2ed98b5d2e682a7e7f5.
- Broker integration regression commit: 980de7a0279ba73973a396d7124448c8d450eb2f; test blob: 99d2ae53c01daca9a4e1d95a1a1eb7eeefd0010d. Broker test class now contains 23 test methods.
- Android/JVM workflow 52203991836 for the prior head ba1603000b9f20b0d164fbfdd266cea41f3bd51b remains reported as pending with no jobs and no artifacts; no JUnit XML is available to inspect. The subsequent documentation-only commit cfd8b43bfbf8b1d6c4e80afa8e0522786d5fe08e also created a pending/no-job run 52204219567.
- For exact new source/test head 980de7a0279ba73973a396d7124448c8d450eb2f, Android/JVM workflow 52204257973 is reported pending and has not exposed jobs or artifacts. Do not count either new regression as CI-passed until a real run produces JUnit XML and the artifact is inspected.
- Plugin contract validation workflow 52204258136 was later cancelled by a subsequent push; it is not counted as a validation result.
- No production contract, capability catalogue, package-acceptance profile, Diagnostics implementation, Device 2 workstream, APK build/signing, physical-device execution, merge, release or publication was changed or authorized.

- Added a broker-level regression, failingEarlierCloseListenerCannotLeakBrokerSessionAdmissionSlot, which registers a throwing session listener before the broker registers its cleanup callback. It closes the session and then proves all 128 broker admission slots can be reused; without callback isolation the broker's callback would be skipped and one slot would leak.
- Broker regression test commit: 980de7a0279ba73973a396d7124448c8d450eb2f; broker test blob: 99d2ae53c01daca9a4e1d95a1a1eb7eeefd0010d.
- Follow-up Android/JVM workflow [52204257973](https://github.com/PeareMichael/Syntax/actions/runs/52204257973) also remains pending with zero jobs and zero artifacts. The same repository-level dispatch/queue anomaly persists; the test is present in the exact branch but remains NOT CI-VERIFIED.
- A later exact-head plugin contract validation workflow [52204307123](https://github.com/PeareMichael/Syntax/actions/runs/52204307123) completed **SUCCESS** on branch head 9175b9ec935288684ae77952e5c573ce648c49d0. It validates the unchanged contract only; it does not substitute for JVM regression execution.


- Final status read-back at branch head 9175b9ec935288684ae77952e5c573ce648c49d0: PR #27 remains open/draft/unmerged; source blob 94b12ad14ca88ca0a42d04e7f268a9884526d089 and both regression test blobs are present unchanged from the tested-source candidate 980de7a0279ba73973a396d7124448c8d450eb2f. The two commits after that candidate modify documentation only.
- Latest Android/JVM workflow 52204307112 remains pending with zero reported jobs and zero artifacts. No JUnit report exists for this candidate. Manual dispatch is required to obtain actual test execution evidence; do not mark the session cleanup or broker admission regression as passed.

## 18. Fatal session close-listener isolation — 28 December 2026

- Follow-on review identified a cleanup edge case beyond ordinary RuntimeException: a registered close listener throwing an Error could still abort the listener loop and prevent later cleanup callbacks (including broker admission release).
- Session.close() now continues notifying remaining listeners after an Error, retains the first Error as primary, attaches later Error failures as suppressed, and rethrows the primary Error after all listeners have been attempted. RuntimeException isolation remains unchanged. The session remains terminal and repeated close remains idempotent.
- Added `closeRunsRemainingListenersBeforeRethrowingFatalListenerError`, which verifies the exact Error instance is rethrown only after the later listener has run.
- Source commit: `e0d3f32713ae225deb1f8976ae4e9ddfc5172828`; source blob: `505aa023af0c4502c6a52e96daab03cf382d0263`.
- Test commit: `bd3c2d689c8351e80d4215159957a66d81419d52`; test blob: `e3594915b76308436c61bddad2d5b545027e51a4`.
- This change is contract-independent: no Host API method, capability, schema, package acceptance rule, permission grant or Device 2 assignment changed.
- Android/JVM CI remains blocked by the existing workflow anomaly. Run `52204307112` still reports zero jobs and zero artifacts; older run `52203955554` still has an in-progress `unit-tests` job but no steps/logs, and the connector log endpoint returned 404. The newly added Error-path regression is **not CI-verified**.
- Exact branch read-back and a fresh workflow dispatch are required before counting the new regression as passed. No APK build, signing, plugin execution, physical-device test, merge, release or publication was performed.

## 19. Exact-head CI dispatch blocker after close-listener hardening — 28 December 2026

- Latest Device 1 source/test/evidence branch head: `e02cb75c84f6984435145973c8e3ac52ec679378`. The source and test changes in sections 16–18 are present at this head.
- The Android/JVM workflow cannot be dispatched through the connected GitHub actions available in this session: no workflow-dispatch action is exposed. Commit updates through the repository contents API did not create a new workflow run for this head (`fetch_commit_workflow_runs` returned no runs).
- Prior run [52204307112](https://github.com/PeareMichael/Syntax/actions/runs/52204307112) targets the earlier `9175b9ec935288684ae77952e5c573ce648c49d0` checkpoint, has zero jobs and zero artifacts, and therefore cannot verify this head. Older run [52203955554](https://github.com/PeareMichael/Syntax/actions/runs/52203955554) still exposes one `unit-tests` job in progress with no steps; the job-log endpoint returned 404. It cannot provide JUnit evidence.
- **Required owner action:** manually dispatch [SYNTAX Android browser unit tests](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-unit-tests.yml), selecting branch `device-1/personal-pms-browser-updater-followup-2026-12-27`; there are no inputs. Then inspect the run's JUnit artifact before treating any section 16–18 regression as passed.
- Exact-head JUnit status: **NOT RUN / NOT VERIFIED**. The previously successful 345-test run applies only to the earlier `42e59c2...` checkpoint.
- Contract pin remains Option A: host contract `0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft`, existing package-acceptance profile. No merge, APK build/signing, plugin execution, device test, release or publication occurred.



## 20. Current candidate version alignment and exact-head CI evidence — 28 December 2026

- Current source candidate on Device 1 is versionName `0.2.6`, versionCode `8`; `app/build.gradle` blob `2850fb6020029ac45fcdc797f5d31e3a523b3cbe` was read back from the active branch.
- The manual signed-validation workflow now checks APK metadata for versionName `0.2.6` / versionCode `8`, builds the manifest for tag `v0.2.6`, and names the APK asset `syntax-0.2.6.apk`. Workflow blob: `40e868585502b57e98381944e5772b4570c087f7`.
- `docs/UPDATE_MANIFEST_SPEC.md` now consistently documents version `0.2.6`, code `8`, tag `v0.2.6`, and asset `syntax-0.2.6.apk`. Blob: `23c86afd15cd5d91eb805bc1d42e0264774aad92`.
- Android/JVM workflow [52205157588](https://github.com/PeareMichael/Syntax/actions/runs/52205157588) completed **SUCCESS** on exact source head `ce8c2542ec374c006391c2ca1d59faecdfbd760c`. All job steps passed, including `testDebugUnitTest` and `compileDebugAndroidTestJavaWithJavac`. Inspected JUnit artifact `18014021702`: **348 tests across 29 suites; 0 failures, 0 errors, 0 skipped**. Focused suites: capability enforcer 19/19, host-operation broker 23/23, runtime lifecycle controller 16/16.
- The exact tested source head includes the `0.2.6` / code `8` Gradle version update. The subsequent commits changed only the manual signed-validation workflow, update-manifest specification, PR description and this evidence record; they do not alter Android/JVM production or test source.
- The manual signed-validation workflow was **not dispatched**. No APK was assembled or signed in this continuation; no signing secrets were accessed; no device/plugin execution occurred; no release was created or published. Earlier `0.2.4` signed artifact evidence remains historical only.
- Current PR #27 remains open, draft and unmerged. Host API 1.0.0, capability catalogue 1.0.0-draft, existing package-acceptance profile and approved browser toolbar remain unchanged.


## 21. Strict ZIP end-record boundary regressions — 28 December 2026

- Added two JVM regressions to `PluginZipInventoryPreflightTest` for strict archive framing:
  - `strictInspectorRejectsBytesAfterEndRecord` appends a trailing byte after a valid ZIP end record and expects rejection as `end-record-invalid`.
  - `strictInspectorRejectsTruncatedEndRecord` truncates the final byte of the end record and expects the same fail-closed result.
- These tests protect the strict parser's EOCD framing rule: the end record plus its declared comment must terminate exactly at EOF; trailing or truncated bytes cannot be silently accepted.
- Test commit: `288a22190a6432ba278dac17d88705b7e97398a9`; test blob: `8946055661f1c3c9a8eb6a30beb33b999b9fb230`. Read-back confirms both methods are present; the test class now contains 29 test methods.
- CI for this exact head: **NOT YET RUN / NOT VERIFIED** — the connected GitHub actions expose no workflow-dispatch action, and no run is associated with this commit.
- These are test-only additions. No production parser, host API, capability catalogue, package-acceptance profile, Diagnostics contract, browser UI, Device 2 work, signing, APK build, plugin execution, merge or release was changed or performed.


## 22. Runtime-active status and exact-head validation — 28 December 2026

- Review found that `activeRuntime` is deliberately published during bootstrap so lifecycle cancellation can stop an in-progress start. The public `isRuntimeActive()` status had treated any non-closed published runtime as active, briefly reporting an active plugin before bootstrap and entrypoint evaluation completed.
- Added a separate volatile `startupComplete` state. It is set only after bootstrap, explicit lifecycle-start delivery, entrypoint evaluation, and the final session/generation checks succeed. `isRuntimeActive()` now requires both completed startup and a non-closed runtime. The early runtime publication remains in place so stop/revoke/disable can still cancel startup.
- Source commit: `5db269c7a519e03b51a18076728eb645e5737605`; source blob: `7333efa71e18e99d6b770f4f3f987b207ad2097d`. Exact branch read-back confirmed the field, completion assignment and status guard.
- Exact-head Android/JVM workflow [52216587526](https://github.com/PeareMichael/Syntax/actions/runs/52216587526): **SUCCESS** on `5db269c7a519e03b51a18076728eb645e5737605`. Inspected JUnit artifact [18017194199](https://github.com/PeareMichael/Syntax/actions/runs/52216587526): **350 tests across 29 suites; 0 failures, 0 errors, 0 skipped**. Android instrumentation test sources compiled successfully; this workflow did not assemble an APK or run an emulator or physical device.
- Exact-head plugin contract validation [52216587171](https://github.com/PeareMichael/Syntax/actions/runs/52216587171): **SUCCESS**. Release-pipeline source validation [52216592630](https://github.com/PeareMichael/Syntax/actions/runs/52216592630): **SUCCESS**. Neither workflow reads signing secrets, signs an APK, or publishes a release.
- This is contract-independent host-status hardening. Host API `1.0.0`, contract `0.1.0-draft`, capability catalogue `1.0.0-draft`, package-acceptance profile, Diagnostics deferral and approved browser toolbar are unchanged.
- No APK assembly/signing, install, plugin execution, physical-device acceptance, merge, release or publication occurred.

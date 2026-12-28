# SYNTAX Device 1 — Unified Plugin + App Update Completion Plan

**Decision date:** 28 December 2026  
**Owner:** Device 1 — sole development and production owner for both plugin/PMS host integration and automated SYNTAX self-update delivery.  
**Repository:** `PeareMichael/Syntax`  
**Working branch:** `device-1/personal-pms-browser-updater-followup-2026-12-27`  
**Implementation PR:** [#27](https://github.com/PeareMichael/Syntax/pull/27) (draft, open, unmerged)  
**Plan status:** Active; source/CI work advanced; device acceptance and signed update delivery remain outstanding.

## 1. Ownership decision

Device 1 now owns the complete end-to-end delivery of both workstreams:

1. The SYNTAX plugin management system (PMS), secure package admission, publisher trust, permissions, isolated runtime, host broker, lifecycle and user-facing integration.
2. The SYNTAX Android app self-update system, including the signed update-bundle workflow, approval-gated release publication, and phone-side update verification.

There is no separate Device 2 delivery lane. All former Device 2 update-pipeline responsibilities are consolidated into Device 1. The existing Device 2 repository/candidate may be used only as reference material where compatible; it is not a separate production owner or an acceptance dependency.

## 2. Fixed decisions and boundaries

- Keep the approved production plugin contract unchanged: `syntax.plugin-host 0.1.0-draft`, Host API `1.0.0`, capability catalogue `1.0.0-draft`, and existing package acceptance profile.
- Do not introduce Device 2's Diagnostics API 1.1.0 method/capability, Diagnostics report provider/persistence/UI, or its stricter package rules into production under the current decision.
- Universal Diagnostics candidate integration is therefore deferred until a separately reviewed, compatible contract change is explicitly accepted. It is not a blocker to completing the general PMS/plugin host under the current Option A decision.
- Preserve the approved compact neon-green browser toolbar and existing browser/updater layout.
- Candidate source metadata on this branch: versionName `0.2.6`, versionCode `8`. This is not evidence that an APK has been built, signed, installed or released.
- No signing, key creation/rotation/custody change, public release, publication, merge, deployment, destructive action or paid commitment without the relevant explicit owner approval.
- No plugin execution without a fresh, explicit Run approval for that exact plugin/test case.
- Never claim physical-device acceptance from JVM tests or instrumentation-source compilation.

## 3. Current verified checkpoint

### Plugin/PMS host

Implemented in the current source candidate:
- Private package staging/install and verification, durable install journal/recovery, publisher trust and explicit install consent components.
- Deny-by-default capability enforcement and revalidation at host-operation boundaries.
- Verified entrypoint binding, host operation broker, closed API 1.0.0 allowlist, schema validation, bounded sessions/requests, authorization rechecks and cancellation.
- AndroidX JavaScriptEngine isolated-process adapter with fail-closed feature gating, bounded heap/queues/messages and startup/request deadlines.
- Plugin-private storage protections and lifecycle stop/revoke/disable/remove/shutdown handling.
- Runtime startup status is not reported active until startup has completed successfully.
- A terminated runtime's stale registration/session is cleaned before a later explicit restart.
- PMS UI and app composition-root integration are present in the branch; physical operation still needs device proof.

### Automated updater

Prepared on this same Device 1 branch:
- Signed personal validation-bundle workflow: `.github/workflows/android-browser-personal-release.yml` (U1).
- Approval-gated public release publication workflow: `.github/workflows/android-browser-release-publish.yml` (U2).
- Manifest specification, pinned public-key verification, secret-configuration guidance and operator instructions.
- U1 produces the review bundle; it does not publish a discoverable GitHub Release. U2 is a separate publication gate.

### Exact source/CI evidence

Latest verified source checkpoint: `cf58d56980f6bd1039a0045e7d2d02c5ae0d9f36`.

- Android/JVM workflow [52249624225](https://github.com/PeareMichael/Syntax/actions/runs/52249624225): **SUCCESS**. Downloaded and inspected JUnit artifact [18030444901](https://github.com/PeareMichael/Syntax/actions/runs/52249624225/artifacts/18030444901): **402 tests / 36 suites / 0 failures / 0 errors / 0 skipped**.
- Android instrumentation test-source compilation: **SUCCESS**; no instrumentation tests were executed.
- Plugin contract validation [52249624251](https://github.com/PeareMichael/Syntax/actions/runs/52249624251): **SUCCESS**.
- Release-pipeline source validation [52249630401](https://github.com/PeareMichael/Syntax/actions/runs/52249630401): **SUCCESS**.
- No APK was assembled, signed or installed; no emulator or physical-device test or plugin execution occurred. PR #27 remains draft, open and unmerged; no merge, release, publication or deployment occurred.

## 4. Remaining work — plugin/PMS completion

### P1 — Finish source-level integration review
- [ ] Re-review the complete PMS user journey in the actual app: browse/list, details, package import/admission, trust decision, capability review, install, enable, one-shot Run, stop, disable, revoke, update/rollback and metadata-record removal.
- [x] Source-reviewed removal semantics: the current UI action is explicitly **Remove record**, not uninstall. It stops the matching runtime, removes the metadata record and saved grants, and deliberately does not delete installed package bytes or application data. Keep this distinction explicit in UI and acceptance evidence; do not claim package uninstall or storage cleanup. A future true-uninstall feature would require its own digest-bound, retry-safe package cleanup design and focused approval/tests.
- [x] Implemented the dedicated package-update flow: `PluginPackageCandidateReader` derives the candidate version from the manifest; `PluginPackageUpdateCoordinator` requires a strictly newer candidate, fresh package/signature/current-trust/exact-consent review, same-publisher continuity, re-verification and retention of the previous immutable package, clearing of all prior capability decisions, and a separate host confirmation before switching metadata to `INSTALLED_DISABLED`. Initial installation remains a separate path.
- [x] Added the durable two-version update journal, lifecycle/permission serialization, crash recovery for interrupted updates, idempotent candidate cleanup and retryable cancellation/withdrawal of any pending review consent. Recovery restores only the previous digest- and trust-verified disabled package; it never silently reverses a completed update.
- [x] Added the PMS **Rollback to previous version** action. It requires separate explicit owner confirmation, rechecks the previous package digest/manifest/signature/current trust and publisher continuity, clears capability decisions, restores/read-backs previous disabled metadata, then removes the superseded candidate package. Historical grants are never restored.
- [x] Exact-head no-emulator verification on source commit `4c2862932c1e8de79f779c9b381262031614bb5d`: 388 JVM tests / 34 suites / 0 failures / 0 errors / 0 skipped; instrumentation test-source compilation, plugin contract validation and release-pipeline source validation passed. Evidence is recorded in the durable update/rollback checkpoint below.
- [x] Added a signed-fixture end-to-end success regression: stage and install a signed previous package, review and explicitly consent to a signed newer package, commit the disabled update, then explicitly roll back. The test verifies prior bytes are retained/restored, candidate bytes are removed only after rollback commits, metadata remains disabled, grants are not resurrected, and the update journal reaches `ROLLED_BACK`.
- [x] Added signed-fixture simulated process-death recovery across `PREPARED`, `CANDIDATE_STORED`, `PERMISSIONS_CLEARED`, `METADATA_SWITCHED` and both `ROLLBACK_PENDING` metadata states. Tests verify prior signed bytes and disabled metadata are restored, candidates/staging are cleaned, exact consent is withdrawn, and grants are preserved only when the journal proves the update never crossed the permission-mutation boundary.
- [x] Added a guard proving a completed update is never automatically rolled back during startup recovery; only a separate explicit owner action may reverse a completed update.
- [ ] Android filesystem/process-kill behaviour, live runtime stop/start behaviour and physical-device acceptance remain separate gates. **Do not claim PMS update/rollback device acceptance yet.**
- [x] Added per-plugin runtime status derived from the actual active runtime identity, plus a separate **Stop runtime** action. Stopping leaves enablement metadata unchanged and a fresh explicit Run once approval is required to restart. Metadata `ENABLED` is no longer conflated with a running isolate.
- [x] Closed the pre-install capability-grant gap: PMS hides permission controls until installation; PluginPermissionManager refuses capability decisions for AVAILABLE/INSTALL_FAILED records and does not treat stale grants as effective; initial install clears stale grants before package admission while idempotent recovery preserves legitimate decisions.
- [x] Added a read-only per-installed-package PMS trust summary: exact package bytes/digest, publisher signature/current trust, publisher ID/key ID and original exact install-consent state are shown asynchronously in plugin details. Missing package storage is reported without recreating directories.
- [x] Added publisher trust inventory and explicit trust management: out-of-band fingerprint-verified Ed25519 key enrollment; no raw key material in the inventory; irreversible key-ID revocation; exact publisher+key-ID matching so revoking one key does not invalidate another key from the same publisher.
- [x] Publisher-key revocation fences installed plugin starts, serializes against update/permission transactions, stops affected runtimes, persists the trust revocation before best-effort metadata/grant cleanup, and clears affected one-shot approvals. Failure/partial-cleanup states are reported accurately.
- [x] Added regression coverage for exact-key isolation, trust inventory, revoked-key behaviour, read-only management inspection, and shared transaction-lock serialization.
- [ ] Validate the trust-enrollment/revocation UI, live runtime stop/start behaviour and package trust summary on a physical Android device.
- [ ] Complete the remaining live PMS journey and device crash/recovery acceptance; source-level lifecycle/recovery guards and signed-fixture phase tests are in place.
- [x] Source-level package-update failure and recovery guards preserve the previous metadata/package when the prior package is missing or tampered; the durable journal records the interrupted phase and fails closed. Signed-fixture end-to-end recovery and device proof remain open.
- [x] Browser/updater JVM regression tests passed on the exact source head. No browser toolbar/layout source was changed in this PMS rollback increment; visual device baseline verification remains in P2.
- [x] Exact-head JVM, instrumentation-source compilation, plugin contract and release-pipeline source validation completed; the JUnit artifact was downloaded and inspected before recording counts.

### P2 — Build and device runtime acceptance
- [ ] Reach the separately approved integration point on `main` before using the release workflow; the current PR #27 is draft and targets `device-1/package-inventory-preflight-2026-12-26`, not `main`. The upstream PR chain must be reviewed/integrated in order. No merge or retarget without explicit approval.
- [ ] Obtain the applicable explicit approval for a validation APK build/signing operation. Confirm that required signing secrets are provisioned without reading or exposing their values; secret presence is not currently verified.
- [ ] Build the exact candidate and verify package ID, version/versionCode, signer fingerprint, artifact digest and source commit.
- [ ] Install the approved candidate on the designated Samsung Galaxy A14; capture live Android/API, WebView and JavaScriptSandbox support. If required sandbox features are absent, runtime admission must fail closed.
- [ ] Execute the documented hostile-input, package-integrity, protocol, heap/resource, timeout, cancellation, callback-saturation and cleanup tests on the device.
- [ ] Using a synthetic non-production plugin only, verify install/verify, trust, capability grant/denial/revocation, enable/disable, explicit Run-once, stop, update/rollback, remove, persistence and recovery.
- [ ] Each plugin-execution test requires a separate fresh explicit Run approval for that exact test plugin/version.
- [ ] Record device logs, test IDs, observed outcomes, app responsiveness and toolbar baseline. Do not infer or backfill device results.

### P3 — Plugin acceptance closeout
- [ ] Resolve all device failures or document an explicitly accepted limitation.
- [ ] Re-run final regression on the exact final source candidate and inspect reports.
- [ ] Read back the final source commit, package identity, CI artifacts and device evidence into the acceptance record.
- [ ] Mark PMS/plugin host complete only when all required source, security, functional and device gates pass.

## 5. Remaining work — automated SYNTAX app update

### U0 — Integration and readiness
- [ ] Complete the approved PR integration chain so the reviewed Device 1 source and U1/U2 workflows are on `main`. PR #27 alone does not place them on `main`; its current base is the package-inventory preflight branch.
- [ ] Re-read the integrated `main` app version/versionCode and compare with the latest published signed manifest. Do not assume the branch's `0.2.6` / code `8` remains the next valid release.
- [ ] Confirm the existing Android signing secrets and updater manifest private-key secret are configured, without revealing or copying secret values. Do not generate, rotate or replace keys.
- [ ] Confirm the Android signer certificate and app-pinned updater public key still match the approved pins.
- [ ] Validate the U1/U2 workflow source and permissions on the integrated `main` commit.

### U1 — Signed validation bundle (not public publication)
- [ ] Obtain explicit owner approval for this signed build.
- [ ] Run [SYNTAX signed self-update release bundle](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-personal-release.yml) from `main`, with `authorize_signed_build=true` only after approval.
- [ ] Verify the produced bundle contains exactly `syntax.apk`, `syntax-update.json` and `release-evidence.txt`.
- [ ] Verify APK signer fingerprint, manifest signature, package/version, source commit, APK size/digest and manifest digest; all must match.
- [ ] Record the successful U1 run ID and artifact evidence. U1 is a review artifact only and does not publish a release.

### U2 — Approved release publication
- [ ] Obtain a separate explicit owner approval for public release publication.
- [ ] Run [SYNTAX approved release asset publication](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-release-publish.yml) from `main`, using the exact successful U1 `source_run_id` and `authorize_publication=true` only after approval.
- [ ] Verify the release tag, source commit and exactly three expected assets; verify remote asset digests against the signed bundle evidence.
- [ ] Do not overwrite mismatched assets or manually force a failed publication through.

### U3 — Phone-side update acceptance
- [ ] On the designated phone, verify the installed baseline and update discovery from the published signed manifest.
- [ ] Verify download integrity, signer identity and Android installer handoff; confirm no silent-install promise or behaviour.
- [ ] Complete the user-authorised update installation and verify the resulting app version, startup, browser behaviour and PMS functionality.
- [ ] Verify failure/retry behaviour and that the installed app remains usable if an update is rejected or interrupted.
- [ ] Record exact phone-side evidence and close out the update milestone.

## 6. Unified completion definition

The combined Device 1 delivery is complete only when:
1. PMS/plugin host passes source, security, lifecycle and physical-device acceptance;
2. the signed U1 bundle is verified and the separately approved U2 release is published;
3. the installed phone discovers, verifies and installs the update through the existing Android installer handoff;
4. post-update browser and plugin/PMS regression passes; and
5. exact commits, workflow runs, artifacts, signer/digest checks and device evidence are read back and recorded.

## 7. Current owner action / blocker register

- **No immediate owner input is needed for routine source review, tests or documentation.** Continue those autonomously.
- **Approval gates:** validation APK signing, publisher/signing-key changes, public release publication, merge/integration, deployment and any destructive/external action remain separate approvals.
- **Device-only evidence:** must be obtained from the real designated phone. If no authorised remote device bridge is available, mark device checks pending; do not ask the owner to run ADB or technical commands as a routine workaround.
- **Diagnostics candidate:** blocked/deferred by the accepted API 1.0.0 contract boundary; do not import the incompatible API 1.1.0 proposal into production.
- **No claim of completion:** source and CI are advanced, but neither the plugin host nor the first fully delivered app update is yet accepted as finished.

## Latest exact-head CI confirmation — 28 December 2026

- Current Device 1 branch/PR #27 head at this record: `7e908e084a88530af7ff8e79c4ae310a0cdce078`. This is a documentation/ownership-plan update after the source checkpoint `f86c9a0d93701d667141893011e2d75064675beb`; no production or test source changed in the documentation-only commits.
- Android/JVM workflow [52217306645](https://github.com/PeareMichael/Syntax/actions/runs/52217306645): **SUCCESS** on exact head. Downloaded and inspected artifact [18017644393](https://github.com/PeareMichael/Syntax/actions/runs/52217306645): **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**.
- Plugin contract validation [52217306603](https://github.com/PeareMichael/Syntax/actions/runs/52217306603): **SUCCESS** on exact head.
- U1/U2 release-pipeline source validation [52217312878](https://github.com/PeareMichael/Syntax/actions/runs/52217312878): **SUCCESS** on exact head.
- Instrumentation test sources compiled in the Android/JVM workflow; instrumentation was not executed. No APK was assembled, signed or installed; no emulator/physical-device test, plugin execution, secret access, merge or publication occurred.
- **Matched source-level CI gate is green on the exact current branch head.** Physical-device PMS acceptance, integration to `main`, approved signed U1 bundle, approved U2 publication and phone-side update verification remain open.

## Latest exact-head CI confirmation — 28 December 2026 (Device 1 continuation)

- Branch head: `bee683da470351e91ee1e7b9f1416ef01d9b4a79` (documentation-only update to the completion plan; no production/test source changed from `cb5c6a5e57767fada0a7f65a56093e90dbf95b4d`).
- Android/JVM workflow [52218238900](https://github.com/PeareMichael/Syntax/actions/runs/52218238900): **SUCCESS** on exact head. Downloaded and inspected JUnit artifact [18019421937](https://github.com/PeareMichael/Syntax/actions/runs/52218238900): **350 tests / 29 suites / 0 failures / 0 errors / 0 skipped**.
- Plugin contract validation [52218238892](https://github.com/PeareMichael/Syntax/actions/runs/52218238892): **SUCCESS** on exact head.
- The above workflow does not assemble an APK or execute instrumentation tests. No APK build/signing, emulator or physical-device run, plugin execution, merge or release occurred.


## Latest Device 1 continuation — exact-head verification (28 December 2026)

**Current branch head:** `79d784a4696f695b9b3a3d2ca7bfbbc47de6ce2d`.

### Completed source hardening

- `LocalPluginPermissionStore` now serializes writes across processes with a private lock file, uses unique temporary files, syncs file and directory data, requires atomic replacement, rejects symbolic-link paths, and reclaims only validated abandoned temporary files while holding the lock.
- Added seven permission-store regression tests for persistence/removal, cross-instance reads, corrupt/oversized content, symbolic-link protection, and abandoned temporary-file recovery.
- Found and fixed a PMS startup-recovery defect: an already-completed install journal could rewrite a plugin's later `ENABLED` metadata state to `INSTALLED_DISABLED`. Completed journals now remain read-only during reconciliation; only the still-pending admission-review transaction can complete the interrupted install transition.
- Added a regression test that constructs an installed package and completed journal, runs startup reconciliation, and proves the later `ENABLED` state is preserved.
- Source and test commits: `4a95ea842dc17c2c159caf6b96490b17577ad723`, `96ced843b26491573524a9b67ef31ca5c8a8d807`, `dee62252d124348127c5022976034e73ac07ed0d`, and `79d784a4696f695b9b3a3d2ca7bfbbc47de6ce2d`.

### Exact-head CI

All three checks completed successfully on exact head `79d784a4696f695b9b3a3d2ca7bfbbc47de6ce2d`:

- Android/JVM unit tests and instrumentation-source compilation: [run 52219543905](https://github.com/PeareMichael/Syntax/actions/runs/52219543905) — SUCCESS. Downloaded and inspected artifact [18020360383](https://github.com/PeareMichael/Syntax/actions/runs/52219543905): **358 tests / 31 suites / 0 failures / 0 errors / 0 skipped**.
- Plugin contract validation: [run 52219543979](https://github.com/PeareMichael/Syntax/actions/runs/52219543979) — SUCCESS.
- Release-pipeline source validation: [run 52219549797](https://github.com/PeareMichael/Syntax/actions/runs/52219549797) — SUCCESS.

The Android workflow compiled instrumentation test sources only. It did not execute instrumentation tests, assemble an APK, run an emulator or test a physical device.

### Plugin update and rollback — source implementation in place; device acceptance open

The dedicated disabled-plugin update path and its durable rollback workflow are now implemented at source level:

- `PluginPackageCandidateReader` derives the candidate version from the package manifest; the candidate then passes fresh structural, signature, publisher-trust, exact-consent and admission review. The update path requires publisher continuity with the installed package.
- `PluginPackageUpdateJournal` persists both metadata snapshots and both digest-bound package descriptors, plus the linked admission-review transaction. Its durable phases are `PREPARED`, `CANDIDATE_STORED`, `PERMISSIONS_CLEARED`, `METADATA_SWITCHED`, `COMPLETED`, `ROLLBACK_PENDING` and `ROLLED_BACK`.
- `PluginPackageUpdateCoordinator.updateDisabled` serializes against lifecycle/permission transitions, journals before package mutation, stores the candidate disabled, clears all previous capability decisions, switches metadata only after the package is stored, and verifies the durable review/update completion.
- Installed disabled records expose a separate **Rollback to previous version** action. It requires another explicit owner confirmation, verifies the retained previous package's digest, manifest, publisher signature and current trust, confirms publisher continuity against the original review, clears all capability decisions, restores the previous metadata as `INSTALLED_DISABLED`, reads it back, then removes the superseded candidate package.
- Startup recovery restores the last verified disabled package only for interrupted (not completed) updates. It retries candidate cleanup and withdraws exact package consent/cancels any still-pending admission review. Completed updates are never silently reversed. Historical grants are never restored.
- Recovery fails closed if the previous package is missing/tampered, its signature/trust no longer verifies, journal evidence conflicts, or installed metadata is ambiguous.

**Still open:** process-kill/fault-injection testing at the exact file-sync/atomic-rename boundaries, broader instrumentation/device testing, and physical-device acceptance. JVM coverage now includes a signed end-to-end update and explicit rollback, plus signed interrupted-update recovery simulations at PREPARED, CANDIDATE_STORED, PERMISSIONS_CLEARED, METADATA_SWITCHED and both ROLLBACK_PENDING metadata states. Recovery checks prior-package verification, pending-review cancellation, exact-consent withdrawal, staged/candidate cleanup, metadata restoration and the rule that old grants are preserved only when the update never crossed the permission boundary. These are host/JVM simulations, not physical-device acceptance.

### Boundaries unchanged

PR #27 remains draft, open and unmerged. No merge, signing, APK build, device test, plugin execution, U1 signed bundle or U2 public release was performed. Separate explicit approvals remain required for those actions.


## Exact-head regression verification — 28 December 2026

- Corrected the enabled-plugin regression test to supply the reviewed candidate record as `AVAILABLE`, while the repository still contains the current `ENABLED` record. This exercises the intended active-plugin replacement guard rather than stopping early on a stale-record metadata mismatch.
- Commit: `4d8af7539bd0e0224e48f44fc59597d086c92b2f` on `device-1/personal-pms-browser-updater-followup-2026-12-27`; test file read back by blob SHA `818df4358427229af7f14bebee23a89a42b1c9f3`.
- Android/JVM workflow [52243812971](https://github.com/PeareMichael/Syntax/actions/runs/52243812971): **SUCCESS**. Downloaded and inspected artifact [18028243134](https://github.com/PeareMichael/Syntax/actions/runs/52243812971/artifacts/18028243134): **376 tests / 33 suites / 0 failures / 0 errors / 0 skipped**. The corrected `PluginPackageInstallCoordinatorTest` suite passed (4 tests); `PluginPackageUpdateCoordinatorTest` passed (3 tests).
- Instrumentation test-source compilation: **SUCCESS**; no instrumentation execution, APK assembly, signing, emulator, or physical-device test was performed.
- Plugin contract validation [52243812956](https://github.com/PeareMichael/Syntax/actions/runs/52243812956): **SUCCESS**.
- No merge, release, installation, signing operation, plugin execution, or publication occurred. PR #27 remains draft and unmerged.


## Update/lifecycle serialization checkpoint — 28 December 2026

- `PluginPackageUpdateCoordinator.updateDisabled` now holds the shared `PluginPermissionGate.LOCK` for the complete update decision and replacement sequence. This serializes the update against the existing lifecycle and permission-management transitions instead of relying on an instance-local synchronized method.
- Added `updateWaitsForSharedLifecycleAndPermissionGate` to verify the update worker is actually BLOCKED on the shared monitor while a lifecycle/permission transition owns it, then proceeds to the independent explicit-confirmation guard after release.
- Exact source commit: `84f6a3b1d26173ae44632e498ecc3beb3ad5e18c`; main-source blob `2955739d02739683296f2b375ccf9007f7ec1660`; regression-test blob `171d0e86588258d41c01a161ff0d2bf5b2f18bab`. Both files were read back from the commit.
- Android/JVM workflow [52244208339](https://github.com/PeareMichael/Syntax/actions/runs/52244208339): **SUCCESS** on the exact source commit. Downloaded and inspected artifact [18029741636](https://github.com/PeareMichael/Syntax/actions/runs/52244208339/artifacts/18029741636): **377 tests / 33 suites / 0 failures / 0 errors / 0 skipped**. `PluginPackageUpdateCoordinatorTest` passed all 4 tests, including the shared-gate concurrency regression; `PluginPackageInstallCoordinatorTest` passed all 4 tests.
- Android instrumentation test-source compilation: **SUCCESS**. Plugin contract validation [52244208430](https://github.com/PeareMichael/Syntax/actions/runs/52244208430): **SUCCESS**.
- This is source/JVM/contract verification only. No instrumentation tests were executed, APK was assembled/signed/installed, plugin was executed, or physical-device acceptance claimed. No merge, release, publication or deployment occurred. PR #27 remains draft and unmerged.


## Previous-package integrity regression checkpoint — 28 December 2026

- Added a focused update-coordinator regression proving that a digest-tampered previous installed package blocks an update before metadata or explicit capability grants change; the candidate remains staged and is not promoted into installed storage.
- Exact source/test commit: `b2c79b2660642bc063e0697b6d32d7d04fe66472`; test blob `15df2bf5bd603425191fdcff3f9e2fed912efdfb` read back from that commit.
- Android/JVM workflow [52244454913](https://github.com/PeareMichael/Syntax/actions/runs/52244454913): **SUCCESS** on exact head. Downloaded and inspected artifact [18028629395](https://github.com/PeareMichael/Syntax/actions/runs/52244454913/artifacts/18028629395): **378 tests / 33 suites / 0 failures / 0 errors / 0 skipped**. `PluginPackageUpdateCoordinatorTest` passed all 5 tests, including lifecycle-gate serialization and tampered-previous-package rejection.
- Instrumentation test-source compilation: **SUCCESS**; plugin contract validation [52244454789](https://github.com/PeareMichael/Syntax/actions/runs/52244454789): **SUCCESS**.
- No APK assembly/signing/installation, emulator or physical-device testing, plugin execution, merge, release, publication or deployment occurred. PR #27 remains draft and unmerged. Rollback and device acceptance remain open.


## Durable update/rollback implementation checkpoint — 28 December 2026

- Exact source head: `4c2862932c1e8de79f779c9b381262031614bb5d` on `device-1/personal-pms-browser-updater-followup-2026-12-27`.
- Read-back source blobs: update coordinator `ec9bc6c3d014df74cc50fc5c9ad08ed1b483ab6f`; durable update journal `4bd00e62cc045b28979382bddcfb8b3f5e0b2ac0`; PMS UI `407cf86f1ce63e7f941cf13909c9a042a5873c1a`; update coordinator tests `1273fc0ae2b88447d8209dee545ae96e85ec7fc0`; update journal tests `29bdb2ed4c52be65571831ab46af2ff995428fdc`.
- Android/JVM workflow [52245986668](https://github.com/PeareMichael/Syntax/actions/runs/52245986668): **SUCCESS** on the exact source head. Downloaded and inspected test artifact [18029783076](https://github.com/PeareMichael/Syntax/actions/runs/52245986668/artifacts/18029783076): **388 tests / 34 suites / 0 failures / 0 errors / 0 skipped**. The update coordinator suite passed all 9 tests; the update journal suite passed all 6 tests.
- Android instrumentation test-source compilation: **SUCCESS**. Plugin contract validation [52245986698](https://github.com/PeareMichael/Syntax/actions/runs/52245986698): **SUCCESS**. Release-pipeline source validation [52245992274](https://github.com/PeareMichael/Syntax/actions/runs/52245992274): **SUCCESS**.
- Verification scope is JVM tests, instrumentation-source compilation and source/contract validation only. No instrumentation tests were executed; no APK was assembled, signed or installed; no emulator or physical-device test was performed.
- PR #27 remains draft, open and unmerged. No signing, merge, release, publication, deployment or installation occurred.


## Signed-package update and explicit rollback end-to-end checkpoint — 28 December 2026

- Exact source head: `75dc89bd8ccdbc064587f7e33bd112b94adda863` on `device-1/personal-pms-browser-updater-followup-2026-12-27`.
- Added a synthetic Ed25519-signed publisher/package fixture and an end-to-end JVM test that installs a signed prior package, completes exact candidate review and consent, performs a newer-version update, and then exercises the separate explicit rollback path.
- The test verifies publisher signature/trust, package digest binding, disabled metadata, retention of the previous immutable package, removal of the superseded candidate only after rollback metadata read-back, capability decisions remaining cleared, and durable journal completion to `ROLLED_BACK`. No plugin entrypoint is executed.
- Android/JVM workflow [52246524798](https://github.com/PeareMichael/Syntax/actions/runs/52246524798): **SUCCESS** on exact source head. Downloaded and inspected artifact [18030116624](https://github.com/PeareMichael/Syntax/actions/runs/52246524798/artifacts/18030116624): **389 tests / 34 suites / 0 failures / 0 errors / 0 skipped**. `PluginPackageUpdateCoordinatorTest` passed all 10 tests, including the signed update + explicit rollback test.
- Android instrumentation test-source compilation: **SUCCESS**. Plugin contract validation [52246524863](https://github.com/PeareMichael/Syntax/actions/runs/52246524863): **SUCCESS**. Release-pipeline source validation [52246534642](https://github.com/PeareMichael/Syntax/actions/runs/52246534642): **SUCCESS**.
- This proves the signed-package update/rollback path in JVM tests only. It does not prove Android filesystem crash recovery, physical-device runtime behaviour, or device acceptance. No instrumentation tests were executed; no APK was assembled, signed or installed.
- PR #27 remains draft, open and unmerged. No merge, release, publication, deployment or installation occurred.


## Signed update and explicit rollback end-to-end verification — 28 December 2026

- Exact source/test head: 75dc89bd8ccdbc064587f7e33bd112b94adda863 on device-1/personal-pms-browser-updater-followup-2026-12-27.
- Added signedUpdateAndExplicitRollbackRestorePreviousDisabledPackageWithoutGrants. It creates previous and candidate Ed25519-signed packages, enrolls the test publisher key through the host trust store, runs exact package consent and admission review, performs the disabled update, then exercises the explicit rollback path. Assertions verify old-version metadata and signed package restoration, candidate-package removal after restoration, and fail-closed capability-grant handling.
- Android/JVM workflow [52246524798](https://github.com/PeareMichael/Syntax/actions/runs/52246524798): **SUCCESS** on exact head. Downloaded and inspected artifact [18030116624](https://github.com/PeareMichael/Syntax/actions/runs/52246524798/artifacts/18030116624): **389 tests / 34 suites / 0 failures / 0 errors / 0 skipped**. PluginPackageUpdateCoordinatorTest passed **10/10**, including the signed update-and-rollback end-to-end case; PluginPackageUpdateJournalTest passed **6/6**.
- Android instrumentation test-source compilation: **SUCCESS**. Plugin contract validation [52246524863](https://github.com/PeareMichael/Syntax/actions/runs/52246524863): **SUCCESS**. Release-pipeline source validation [52246534642](https://github.com/PeareMichael/Syntax/actions/runs/52246534642): **SUCCESS**.
- The successful signed fixture is a JVM test. No instrumentation tests were executed; no APK was assembled, signed or installed; no emulator or physical device was tested.
- PR #27 remains draft, open and unmerged. No merge, release, public publication, installation, plugin execution or deployment occurred. Existing signing identity and explicit approval boundaries remain unchanged.


## Signed crash-recovery phase verification — 28 December 2026

- Exact source/test head: 619c9e52810de12b1ddadf75403320478343b299 on device-1/personal-pms-browser-updater-followup-2026-12-27.
- Added startupRecoveryRestoresSignedPreviousPackageAcrossEveryInterruptedUpdatePhase. It uses valid Ed25519-signed previous/candidate packages and exercises interrupted journal states PREPARED, CANDIDATE_STORED, PERMISSIONS_CLEARED, METADATA_SWITCHED, ROLLBACK_PENDING with candidate metadata current, and ROLLBACK_PENDING after previous metadata was already restored. Each case verifies prior package trust/digest, disabled metadata restoration, candidate package cleanup, pending review cancellation, exact consent withdrawal and the correct permission-grant boundary behavior.
- Android/JVM workflow [52246939794](https://github.com/PeareMichael/Syntax/actions/runs/52246939794): **SUCCESS** on exact head. Downloaded and inspected JUnit artifact [18030517317](https://github.com/PeareMichael/Syntax/actions/runs/52246939794/artifacts/18030517317): **391 tests / 34 suites / 0 failures / 0 errors / 0 skipped**. PluginPackageUpdateCoordinatorTest passed **12/12**; PluginPackageUpdateJournalTest passed **6/6**; PluginPackageInstallCoordinatorTest passed **4/4**.
- Android instrumentation test-source compilation: **SUCCESS**. Plugin contract validation [52246939815](https://github.com/PeareMichael/Syntax/actions/runs/52246939815): **SUCCESS**. Release-pipeline source validation [52246946661](https://github.com/PeareMichael/Syntax/actions/runs/52246946661): **SUCCESS**.
- This verifies JVM-level signed package, update, rollback and simulated crash-phase recovery only. No instrumentation tests were executed; no APK was assembled, signed or installed; no emulator or physical device was tested.
- PR #27 remains draft, open and unmerged. No merge, release, publication, installation, plugin execution or deployment occurred.

## Completed-update recovery guard and PMS runtime controls — 28 December 2026

- Exact source/test head: a052f90534ea8d001f64983d4510a4237716be1d.
- Added completedUpdateIsNeverAutomaticallyRolledBackDuringStartupRecovery. It creates signed previous/candidate packages and a completed update journal, simulates a later explicit capability grant, then proves startup recovery leaves the candidate version current, retains both immutable packages, preserves the later grant and exact candidate consent, and leaves the update journal COMPLETED. Only an explicit owner rollback can reverse a completed update.
- PMS details now show whether a plugin runtime is active and expose a per-plugin Stop runtime action only for an active runtime. The stop path targets the selected plugin identity and does not silently alter enabled/disabled metadata. Instrumentation test source also asserts that merely opening PMS does not activate a plugin runtime or mark an unrelated plugin active.
- Read-back source blobs: PluginManagementActivity 4edeb2315939e2b3d49f89c9794125247a49686b; PluginManagementActivityTest 38188d06cf946fc7e9607795f161bbc2860c4c9c; PluginPackageUpdateCoordinatorTest 5f25e6ca675ce5a1fa69a8d5bcc142e570b84e84.
- Android/JVM workflow [52247285003](https://github.com/PeareMichael/Syntax/actions/runs/52247285003): SUCCESS on exact head. Downloaded and inspected artifact [18030023988](https://github.com/PeareMichael/Syntax/actions/runs/52247285003/artifacts/18030023988): 392 tests / 34 suites / 0 failures / 0 errors / 0 skipped. PluginPackageUpdateCoordinatorTest passed 13/13; PluginPackageUpdateJournalTest passed 6/6.
- Android instrumentation test-source compilation: SUCCESS; instrumentation tests were not executed. Plugin contract validation [52247285016](https://github.com/PeareMichael/Syntax/actions/runs/52247285016): SUCCESS. Release-pipeline source validation [52247287537](https://github.com/PeareMichael/Syntax/actions/runs/52247287537): SUCCESS.
- Physical-device acceptance, actual process-kill/fault-injection at filesystem sync boundaries, instrumentation execution and signed device update/rollback remain open. No APK was assembled, signed or installed; no merge, release, publication or deployment occurred. PR #27 remains draft and unmerged.


## Signed crash-recovery matrix and per-plugin runtime-state checkpoint — 28 December 2026

- Exact tested source head: `a052f90534ea8d001f64983d4510a4237716be1d` on `device-1/personal-pms-browser-updater-followup-2026-12-27`.
- Signed-fixture recovery coverage now simulates process death at six durable update/rollback states: before candidate storage (`PREPARED`), after candidate storage, after permission clearing, after metadata switch, and during rollback both before and after previous metadata becomes authoritative. Recovery is asserted to be idempotent, disabled-only, digest/trust-verified, and consent-cleaning. A separate test proves completed updates are not automatically reversed.
- Added per-plugin active-runtime identity probing and a **Stop runtime** PMS action. The stop reason is explicit (`user_stopped`); the plugin remains metadata-enabled and must receive a new one-shot Run approval before restart. Instrumentation source assertions verify opening PMS does not mark unrelated plugins active.
- Android/JVM workflow [52247285003](https://github.com/PeareMichael/Syntax/actions/runs/52247285003): **SUCCESS** on exact source head. Downloaded and inspected artifact [18030023988](https://github.com/PeareMichael/Syntax/actions/runs/52247285003/artifacts/18030023988): **392 tests / 34 suites / 0 failures / 0 errors / 0 skipped**. The update coordinator suite passed all 13 tests.
- Android instrumentation test-source compilation: **SUCCESS**. Plugin contract validation [52247285016](https://github.com/PeareMichael/Syntax/actions/runs/52247285016): **SUCCESS**. Release-pipeline source validation [52247287537](https://github.com/PeareMichael/Syntax/actions/runs/52247287537): **SUCCESS**.
- Verification remains JVM plus instrumentation-source compilation; no instrumentation test was executed and no physical device/emulator, APK assembly, signing, installation, merge or release occurred.
- PR #27 remains draft, open and unmerged.


## Pre-install capability-grant hardening — 28 December 2026

- Exact source/test head: 089d28ee7b62b49b8f3e007dc118216aaad0381e.
- PMS offers Manage permissions only for INSTALLED_DISABLED or ENABLED records. PluginPermissionManager rejects grant/deny/revoke operations before installation and returns false for stale grants attached to AVAILABLE or INSTALL_FAILED metadata.
- Initial installation clears stale capability decisions for a genuinely new admission before copying package bytes or publishing INSTALLED_DISABLED metadata. Idempotent recovery of an already-installed disabled package preserves its current explicit decisions.
- Added PluginPermissionManagerTest for uninstalled/stale-grant fail-closed behaviour and a signed-package install regression proving a stale pre-install grant is cleared before admission.
- Read-back source blobs: PluginPermissionManager 08fbf704270f03263f9ec432024b825c35735f3c; PluginPackageInstallCoordinator c79a9e1f3fa68a105e6798dddd49f218e7b89c8c; PluginManagementActivity 2a9272db544a5e220d9ab95d0f56fd10112c403d; PluginPermissionManagerTest 2507f91434485fb3591efe29e831516104e8c4a4; PluginPackageInstallCoordinatorTest 6668bb49af02b9de5fae4fb9fb11143d48efa396.
- Android/JVM workflow [52247983651](https://github.com/PeareMichael/Syntax/actions/runs/52247983651): SUCCESS on exact head. Downloaded and inspected artifact [18030567665](https://github.com/PeareMichael/Syntax/actions/runs/52247983651/artifacts/18030567665): 398 tests / 35 suites / 0 failures / 0 errors / 0 skipped. PluginPermissionManagerTest passed 2/2; PluginPackageInstallCoordinatorTest passed 5/5; PluginPackageUpdateCoordinatorTest passed 13/13.
- Android instrumentation test-source compilation: SUCCESS; instrumentation tests were not executed. Plugin contract validation [52247983606](https://github.com/PeareMichael/Syntax/actions/runs/52247983606): SUCCESS. Release-pipeline source validation [52247990695](https://github.com/PeareMichael/Syntax/actions/runs/52247990695): SUCCESS.
- Live device trust/admission UI and runtime stop/start validation remain open. No APK was assembled, signed or installed; no merge, release, publication or deployment occurred.


## Publisher trust management, exact-key revocation and transaction serialization checkpoint — 28 December 2026

- Exact source head: cf58d56980f6bd1039a0045e7d2d02c5ae0d9f36 on device-1/personal-pms-browser-updater-followup-2026-12-27.
- PMS details now report verified package bytes, publisher signature/current trust, publisher identity + exact signing-key ID, and the original exact install-consent record. Inspection is read-only with respect to package metadata, grants and runtime; missing package storage is not recreated.
- Publisher trust UI supports out-of-band fingerprint verification before explicit Ed25519 enrollment, and lists stable fingerprints without exposing raw public-key material. Revocation is irreversible for that key ID and scoped to exact publisher + key ID, not every key owned by the same publisher.
- Revocation holds the shared PMS update/permission transaction lock, fences installed plugin starts, stops affected runtimes, revokes the persistent trust anchor before metadata/grant cleanup, clears affected one-shot approvals, and releases lifecycle fences in a finally path. Partial cleanup is surfaced for owner review.
- Android/JVM workflow [52249624225](https://github.com/PeareMichael/Syntax/actions/runs/52249624225): SUCCESS; inspected artifact [18030444901](https://github.com/PeareMichael/Syntax/actions/runs/52249624225/artifacts/18030444901): 402 tests / 36 suites / 0 failures / 0 errors / 0 skipped. LocalInstalledPluginPackageVerifierTest passed 13 tests; LocalPluginPublisherTrustStoreTest passed 9; PluginPermissionGateTest passed its transaction-lock regression; PluginPermissionManagerTest passed both fail-closed grant tests.
- Instrumentation test-source compilation, plugin contract validation [52249624251](https://github.com/PeareMichael/Syntax/actions/runs/52249624251), and release-pipeline source validation [52249630401](https://github.com/PeareMichael/Syntax/actions/runs/52249630401): SUCCESS.
- No instrumentation test was executed; no APK assembly/signing/installation, emulator, physical-device test, plugin execution, merge or release occurred. PR #27 remains draft, open and unmerged.


## Publisher key alias protection and consent identity display — 28 December 2026

- Exact source head: 9346fe8d6fff2d4567901fae74179043fc6a0135.
- Trust enrollment now rejects reuse of the same Ed25519 public-key material under another key ID or another publisher identity. Revocation therefore cannot be bypassed by relabelling the revoked key; legitimate rotation requires a genuinely new key pair and fresh fingerprint verification.
- Install and update consent dialogs now display the exact publisher key ID alongside publisher ID, version and package digest, so the consent boundary identifies the signing key as well as the publisher.
- Added regression coverage for revoked-key alias/cross-publisher reuse rejection and valid new-key rotation.
- Android/JVM workflow [52250223790](https://github.com/PeareMichael/Syntax/actions/runs/52250223790): **SUCCESS** on exact head. Downloaded and inspected artifact [18032435660](https://github.com/PeareMichael/Syntax/actions/runs/52250223790/artifacts/18032435660): **403 tests / 36 suites / 0 failures / 0 errors / 0 skipped**. LocalPluginPublisherTrustStoreTest passed **10/10**; LocalInstalledPluginPackageVerifierTest passed **13/13**; PluginPermissionGateTest passed **1/1**.
- Android instrumentation test-source compilation: **SUCCESS**; no instrumentation tests were executed. Plugin contract validation [52250223824](https://github.com/PeareMichael/Syntax/actions/runs/52250223824): **SUCCESS**. Release-pipeline source validation [52250229186](https://github.com/PeareMichael/Syntax/actions/runs/52250229186): **SUCCESS**.
- Publisher trust management is source-complete; enrollment/revocation UI validation on a physical Android device remains open. No APK was assembled, signed or installed; no emulator, plugin execution, merge, release, publication or deployment occurred. PR #27 remains draft and unmerged.

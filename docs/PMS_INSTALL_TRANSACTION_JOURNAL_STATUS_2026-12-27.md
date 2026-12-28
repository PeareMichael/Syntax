# Device 1 install transaction journal and admission boundary — 27 December 2026

## Scope
This increment adds a durable, journal-only package review state machine and a separate pure host admission-eligibility evaluator. It does not add an installer or an admission writer.

## Durable transaction journal
- Class: `PluginInstallTransactionJournal`.
- Each record is bounded (16 KiB), versioned (`SYNTAX-INSTALL-TX-1`), UUID-addressed and stored in the caller-supplied private directory.
- Binding includes staging ID, SHA-256, size, plugin ID, publisher ID, version, host API version, capability catalogue version and a sorted unique requested-capability set.
- Writes use owner-only temporary files, file-descriptor sync, atomic replacement, owner-only final permissions and parent-directory sync. A no-follow OS file lock serializes cross-process access.
- Recovery opens records with `NOFOLLOW_LINKS` (not merely a prior link check) and reads through a fixed 16 KiB + 1 byte buffer. This closes the symlink check/open race and prevents a concurrently enlarged record from causing an unbounded allocation. Malformed, linked, oversized, unknown-schema or identity-mismatched records fail closed.
- Regression tests cover linked journal rejection and oversized-record rejection in addition to corrupt-record handling.
- Allowed journal transitions: STAGED -> PREFLIGHTED -> CONSENTED -> ADMISSION_REVIEW_PENDING. A journal-only rollback path permits STAGED/PREFLIGHTED/CONSENTED/ADMISSION_REVIEW_PENDING -> ROLLBACK_PENDING -> ROLLED_BACK.
- Repeated rollback requests are idempotent. A restart can read ROLLBACK_PENDING and resume the journal-only completion. No staged bytes are removed by rollback.

## Consent and admission separation
- `recordConsent` requires the existing host consent store to contain an exact plugin ID + publisher ID + version + SHA-256 match. A mismatched digest leaves the transaction PREFLIGHTED.
- `PluginHostAdmissionDecision.evaluate` is a pure host boundary. It rechecks transaction state, staging ID/digest/size, staged-file integrity, current exact consent, current publisher trust, supported host API version and current catalogue version.
- A positive result is named `ELIGIBLE_FOR_EXPLICIT_HOST_DECISION`; it is advisory evidence only. It does not change journal state, grant capabilities, or admit/install/enable/execute the package.
- The journal intentionally has no ADMITTED, INSTALLING, INSTALLED, ENABLED or EXECUTED state or transition.

## Tests added
- Transaction binding survives journal reopen.
- Consent digest mismatch is rejected without advancing state.
- Exact consent advances only to CONSENTED and then ADMISSION_REVIEW_PENDING.
- Out-of-order transitions fail closed.
- Rollback is idempotent and ROLLBACK_PENDING survives journal reopen.
- Corrupt journal fails closed.
- Admission eligibility denies untrusted publisher, unsupported host API and stale catalogue; positive eligibility leaves journal state unchanged.

## Validation boundary
- Run latest-head no-emulator JVM CI and contract validation on the exact commit before claiming tests pass.
- Instrumentation sources may compile in CI; instrumentation tests are not executed.
- No APK assembly/signing, emulator, physical-device validation, production contract migration, PR merge, release, package admission, install, enablement or execution is part of this increment.
- Android-specific directory-fsync, no-follow and cross-process locking behavior remains unverified on the physical target device.


## Follow-up journal-read hardening — 27 December 2026

- Implemented and committed bounded, no-follow journal reads. The reader opens the record itself with `NOFOLLOW_LINKS` and reads at most 16 KiB plus one detection byte; it no longer relies on a check-then-`readAllBytes` sequence.
- Added JVM regressions for a journal path replaced with a symbolic link and for a record larger than the 16 KiB limit.
- Source and test changes are committed on the existing draft PR branch. Exact-head CI is required before this hardening can be marked validated; no APK or device work is included.


## Host review-flow integration — 27 December 2026

- Added `PluginInstallReviewCoordinator` to bind the preflight-accepted staged package to a durable journal transaction. It records plugin/publisher/version, staging ID, exact digest and size, host API version, capability-catalogue version, and the supported versions of the manifest-declared capabilities.
- Wired the built-in Device 1 PMS package-review path to create the `PREFLIGHTED` transaction before showing the explicit consent dialog.
- After the user explicitly consents, the existing exact-digest consent store is checked by the journal coordinator and the transaction advances through `CONSENTED` to `ADMISSION_REVIEW_PENDING`. This is the terminal state of this flow; there is no admission/install action.
- Consent cancellation or journal failure attempts a journal rollback and removes staged bytes. If cleanup fails, the UI reports that recovery is required and does not claim the package was admitted or installed.
- Added lookup by staging ID and coordinator recovery that reopens both the staged package and its journal binding after process restart.
- Added JVM tests for the preflight-to-consent flow, exact staged-package binding, recovery by staging ID, cancellation and unsupported capability rejection.
- Follow-up correction: the staging-ID recovery regex uses the same literal-dot ZIP suffix convention as the staging store. The coordinator's cancellation method changes only journal state; the Activity owns staged-byte deletion.
- Exact-head CI for this integration and correction is pending. Do not reuse the earlier `bbd0035c7726b71def0d5d24128139d681edea74` CI result for these new source changes.

## Exact-head validation evidence

- `bbd0035c7726b71def0d5d24128139d681edea74`: contract workflow `52039755069` SUCCESS; JVM workflow `52039755072` SUCCESS. The JVM job ran the JVM unit-test task and compiled Android instrumentation test sources only; instrumentation tests were not executed. The test-report artifact is `17948045671`.
- Latest integration source commit before this documentation checkpoint: `eec7fa7dd791db1a974d4fa50aaa761399516e49`. Its no-emulator CI must be read from Actions after the documentation push; no results are claimed yet.
- PR #23 remains open, draft and unmerged. No APK build/sign, merge, release, package admission, installation, enablement, execution or capability grant was performed.


## Crash-recovery and read-only admission review hardening — 27 December 2026

- Added `reconcileInterruptedReview` for process-death recovery. It reopens and integrity-checks the staged payload and matching journal binding before reconciling.
- A durable `STAGED` record may be advanced to `PREFLIGHTED` because the review journal is created only after the host preflight has already accepted the package.
- If explicit consent was durably recorded immediately before process death, recovery rechecks the exact consent tuple and advances `PREFLIGHTED -> CONSENTED -> ADMISSION_REVIEW_PENDING`. If no exact consent exists, it remains `PREFLIGHTED`; recovery never invents consent.
- A durable `ROLLBACK_PENDING` state is completed idempotently to `ROLLED_BACK`. Reconciliation does not delete staged bytes; cleanup remains a separate caller-owned action.
- Added simulated process-death JVM cases for the consent-write/journal-update window, interrupted initial state transition, interrupted rollback completion, and absent-consent recovery.
- Expanded read-only admission evaluator coverage for revoked consent and missing evidence. The evaluator remains advisory and leaves the journal unchanged; it has no admission writer or installer integration.
- Exact-head CI is pending for these new source and test changes. Earlier 147-test and contract results apply only to `26323a6c6607ce59dedc71ca951eaa326de9fa3f`.


## Interrupted rollback cleanup hardening — 27 December 2026

- Added PluginPackageStagingStore.deleteAfterRollback, which validates the exact staging ID, digest and size from the transaction binding before deleting staged bytes and the matching staging record.
- Cleanup refuses symlinked entries, unjournalled payloads, mismatched staging records, non-regular payloads and payload digest/size mismatches. The caller can invoke it only after the transaction journal is durably ROLLED_BACK; ROLLBACK_PENDING is first completed through the journal.
- Cleanup can recover the narrow crash window where the payload was removed but its .record remained: it verifies the remaining record against the rollback binding and removes only that orphan record. Repeated cleanup is safe.
- Added no-follow, fixed 128-byte bounded staging-journal reads through FileChannel, replacing check-then-readAllBytes reads in both recovery and rollback cleanup.
- Added two JVM regression cases: rollback-required/idempotent cleanup, and repair after simulated process death between payload and record deletion.
- Source/test checkpoint: af84073cfad60c252bde8266a34e33dad4117d68.
- Exact-head JVM workflow 52041037804: SUCCESS; downloaded XML artifact 17948630565 inspected: 154 tests, 0 failures, 0 errors, 0 skipped (9 review-coordinator tests, 11 journal/admission tests, 10 staging-store tests).
- Exact-head contract workflow 52041037819: SUCCESS.
- Android instrumentation test source compilation completed; instrumentation tests were not executed. No APK assembly, emulator, install, admission, enablement, execution, merge or release occurred.


## Startup recovery integration and exact-head validation — 27 December 2026

- Startup recovery now enumerates active transaction-journal records and invokes `reconcileInterruptedReview` for each non-rollback transaction.
- It verifies the recovered staged payload and exact journal binding before reconciling. It can complete the interrupted `STAGED -> PREFLIGHTED` transition and consume only an exact consent record already durably written by the explicit confirmation UI.
- Missing consent remains `PREFLIGHTED`; revoked consent causes fail-closed recovery. Neither case deletes staged bytes.
- Rollback cleanup is still performed separately and only after the durable rollback state permits digest/size-bound deletion.
- Device 1 startup wiring is in `PluginManagementActivity.startStartupRecovery`.
- Source commit: `3383a8cf3bd7a65d561a5b6b57eab229c510d750`.
- Regression coverage: three additional startup recovery cases; review coordinator suite now has 21 tests.
- Exact-head contract workflow #357 / `52052498587`: SUCCESS.
- Exact-head no-emulator JVM workflow #815 / `52052498611`: SUCCESS. JUnit artifact `17952947350` parsed: 194 tests, 0 failures, 0 errors, 0 skipped (15 XML suites).
- Instrumentation test source compilation passed; instrumentation tests were not executed. No APK assembly, emulator, physical-device test, admission, installation, enablement, execution, merge or release occurred.

This evidence supersedes earlier pending-validation notes in this status record for the bounded source commit above. It does not close Device 1 runtime/device acceptance or the dual-device SM-01 milestone.


## Recovered transaction inspection/cancellation and final exact-head evidence — 27 December 2026

- Latest tested Device 1 source commit: `99d0b541dc87797cb0206800e04c299a07c14501`.
- Startup review reconciliation is transaction-isolated and fail-closed. Exact consent, corrupt consent-store state, and staged/journal evidence failures are classified separately.
- Active pending review transactions are visible in Plugin Management. Cancellation requires explicit confirmation, revokes only the exact package consent tuple, verifies revocation, then records rollback and performs staging-ID/digest/size-bound cleanup.
- If consent withdrawal or staging evidence validation fails, staged bytes are preserved and recovery can be retried.
- The details view explains the safe restart sequence: cancel the existing transaction first, then choose Review package and consent from the matching plugin record.
- Exact-head Android browser unit-test workflow #841 / `52053656353`: SUCCESS. JUnit artifact `17952309938`: 204 tests, 0 failures, 0 errors, 0 skipped (15 XML suites). Review coordinator 31; consent store 10; transaction journal 18; staging store 13.
- Android instrumentation test source compilation passed; instrumentation tests were not executed.
- Exact-head plugin contract validation workflow #383 / `52053656368`: SUCCESS. Draft 2020-12 schema, fixtures, semantic rules and independent Ajv cross-check passed.
- No APK assembly/signing, emulator or physical-device test, admission, install, enablement, execution, capability grant, merge, release or deployment.

This section supersedes the earlier §29–30 test-count and pending-contract checkpoints for the latest source commit above.


## Exact-head rollback-link regression and validation — 27 December 2026

- Corrected two test-only assertions in `PluginInstallReviewCoordinatorTest`: they now match the common `link` wording used by both early staging recovery and rollback cleanup. Production security code was not changed by this correction.
- Exact source/test head: `4ed98415b91c8c0e54d3c867eb1e59ed1f165f81`.
- Exact-head Android browser unit-test workflow #874 [52055889918](https://github.com/PeareMichael/Syntax/actions/runs/52055889918): **SUCCESS**.
- Downloaded and inspected JUnit artifact `17954009757`: **215 tests, 0 failures, 0 errors, 0 skipped** across 15 XML suites. Coverage includes 37 review-coordinator tests, 21 transaction-journal tests, 15 staging-store tests, 27 strict ZIP/preflight tests, 5 publisher trust-store tests and 3 publisher fingerprint tests.
- Exact-head plugin contract validation workflow #416 [52055889926](https://github.com/PeareMichael/Syntax/actions/runs/52055889926): **SUCCESS**; Draft 2020-12 validation, semantic checks and independent Ajv cross-check passed.
- Android instrumentation test sources compiled successfully. Instrumentation tests were not executed. No APK was assembled; no emulator or physical-device test was run.
- No package admission, installation, enablement, execution, capability grant, signing, merge, release or deployment occurred.


## Newer exact-head validation — 27 December 2026 (supersedes the 4ed98415 test totals)

- Exact Device 1 branch head: `2bfcae8b868a7e957a273a087fb6bc16705633de`.
- Added regression test `startupCleanupRepairsOldRollbackOrphanRecordWithoutRevokingNewReviewConsent`, verifying startup cleanup of an old rollback orphan cannot revoke consent for a newer review transaction.
- Android JVM workflow #876 [52056152768](https://github.com/PeareMichael/Syntax/actions/runs/52056152768): **SUCCESS** on the exact head. Downloaded and parsed artifact `17954711213` (`syntax-browser-unit-test-reports.zip`): **216 tests, 0 failures, 0 errors, 0 skipped**, across 15 XML suites.
- Exact suite counts: BrowserAddressResolver 47; BrowserTabSelection 6; BrowserUpdateChecker 8; BrowserUpdateInstallResult 5; BrowserUpdateInstallerPolicy 8; BrowserUpdateManifest 9; LocalPluginInstallConsentStore 10; LocalPluginPublisherTrustStore 5; PluginHostAdmissionReviewService 4; PluginInstallReviewCoordinator 38; PluginInstallTransactionJournal 21; PluginPackageStagingStore 15; PluginPublisherKeyFingerprint 3; PluginRepository 10; PluginZipInventoryPreflight 27.
- Plugin contract validation workflow #418 [52056152760](https://github.com/PeareMichael/Syntax/actions/runs/52056152760): **SUCCESS** on the same exact head.
- Android instrumentation test sources compiled successfully; instrumentation tests were not executed. No APK was assembled, signed, installed or tested on a device. No emulator, admission, installation, enablement, execution, capability grant, contract migration, merge, release or deployment occurred.
- This 216-test exact-head report supersedes the preceding 215-test evidence for commit `4ed98415b91c8c0e54d3c867eb1e59ed1f165f81`.


## Device 2 artifact intake and compatibility boundary audit — 27 December 2026

- Device 1 inspected, but did not modify, Device 2 branch `PeareMichael/Syntax-plugin-foundation:device-2/universal-plugin-foundation-2026-12-26`, exact source head `e3510addf535f24ccbf06615f3d145d9f458dd73`.
- Device 2 contract-conformance workflow [#322 / 52053313878](https://github.com/PeareMichael/Syntax-plugin-foundation/actions/runs/52053313878) completed successfully on that head. The workflow ran Python Draft 2020-12 and semantic validation, Diagnostics privacy fixtures, independent Ajv validation, hostile ZIP corpus generation, Commons Compress structural probe, deferred package/streaming checks, and the complete Goal 1 verification suite. The Node suite reported **154 passed, 0 failed**.
- The Device 2 artifact provenance record remains explicit that its package outputs are local test artifacts only: placeholder signatures, publisher trust not evaluated, host test blocked and `hostInstallable=false`. No package bytes were retained as a host-installable artifact.
- The Universal Diagnostics manifest requests Host API minimum `1.1.0` and capability `diagnostics.report.present@1`. Device 1's current production-development baseline remains Host API `1.0.0`, catalogue `1.0.0-draft`, without that capability.
- Device 1's existing `PluginZipInventoryPreflightTest` already verifies that a manifest requiring API `1.1.0` is rejected by the current `1.0.0` host with `host-api-incompatible`, and that capabilities absent from the authoritative host catalogue are rejected. No contract migration or production capability addition is needed to preserve the current fail-closed boundary.
- Reuse decision: Device 2's SDK/template, plugin implementation, schema/fixture validators, privacy test cases and package-tooling logic are retained as reference material for future reviewed migration. They are not copied into or treated as host-integrated production code. Device 1 remains the sole implementation owner.
- The contract reconciliation decision remains pending owner approval. Do not alter Device 1's production host API, capability catalogue, manifest/package acceptance profile or fixtures before that approval. No Device 2 artifact was admitted, installed, enabled or executed.


## Latest exact-head regression verification — 27 December 2026

- Exact Device 1 branch head tested: `e3a900a69f54f86befcc2900e49517557027641c`.
- Added read-only admission regression `trustedExactConsentReviewIsEligibleButNeverAdmitsAndRevocationIsImmediate`: a test-only signed package is trusted and exactly consented, eligibility is advisory only, journal state remains unchanged, and consent revocation immediately makes the package ineligible without admission or staged-byte deletion.
- The same tested head includes two rollback-cleanup race regressions in `PluginInstallReviewCoordinatorTest`.
- Android JVM workflow #882 [52056453259](https://github.com/PeareMichael/Syntax/actions/runs/52056453259): **SUCCESS**. Downloaded artifact `17954309317` and inspected all 15 JUnit XML suites: **219 tests, 0 failures, 0 errors, 0 skipped**.
- Exact suite counts: BrowserAddressResolver 47; BrowserTabSelection 6; BrowserUpdateChecker 8; BrowserUpdateInstallResult 5; BrowserUpdateInstallerPolicy 8; BrowserUpdateManifest 9; LocalPluginInstallConsentStore 10; LocalPluginPublisherTrustStore 5; PluginHostAdmissionReviewService 5; PluginInstallReviewCoordinator 40; PluginInstallTransactionJournal 21; PluginPackageStagingStore 15; PluginPublisherKeyFingerprint 3; PluginRepository 10; PluginZipInventoryPreflight 27.
- Plugin contract validation workflow #424 [52056453252](https://github.com/PeareMichael/Syntax/actions/runs/52056453252): **SUCCESS** on the same exact head.
- CI compiled Android instrumentation test sources only; instrumentation tests were not executed. No APK was assembled, signed, installed or device-tested. No production contract migration, package admission, installation, enablement, execution, capability grant, merge or release occurred.
- This 219-test report supersedes the earlier 216-test evidence for commit `2bfcae8b868a7e957a273a087fb6bc16705633de`.


## Exact-head verification update — 27 December 2026

- Exact Device 1 branch head: `541eed34f27ffc0d29e914f5f5e7d4b172f3c8c6`.
- Android JVM workflow #889 [run 52056750384](https://github.com/PeareMichael/Syntax/actions/runs/52056750384): **SUCCESS** on this exact head.
- Downloaded and inspected JUnit artifact `17954114236` (`syntax-browser-unit-test-reports`): **220 tests, 0 failures, 0 errors, 0 skipped, across 15 suites**.
- Suite counts: BrowserAddressResolver 47; BrowserTabSelection 6; BrowserUpdateChecker 8; BrowserUpdateInstallResult 5; BrowserUpdateInstallerPolicy 8; BrowserUpdateManifest 9; LocalPluginInstallConsentStore 10; LocalPluginPublisherTrustStore 6; PluginHostAdmissionReviewService 5; PluginInstallReviewCoordinator 40; PluginInstallTransactionJournal 21; PluginPackageStagingStore 15; PluginPublisherKeyFingerprint 3; PluginRepository 10; PluginZipInventoryPreflight 27.
- The trust-store suite includes `symbolicLinkTrustStoreFailsClosed`. The implementation opens the trust-store file with `NOFOLLOW_LINKS`, so a symlink cannot be followed during the read operation.
- Plugin contract validation workflow #431 [run 52056750382](https://github.com/PeareMichael/Syntax/actions/runs/52056750382): **SUCCESS** on the same exact head.
- Instrumentation test sources compiled only; instrumentation tests were not executed. No APK was assembled, signed, installed or device-tested.
- No production contract migration, real publisher enrollment, package admission, installation, enablement, execution, capability grant, merge or release occurred.
- This 220-test report supersedes the 219-test report for commit `e3a900a69f54f86befcc2900e49517557027641c`.


## Trust-store write-path hardening verification — 27 December 2026

- Exact source commit tested: `cc32c301e1ea7bb93ef09ee8bad92a8254bd6a92`.
- Android JVM workflow #893 [run 52056896806](https://github.com/PeareMichael/Syntax/actions/runs/52056896806): **SUCCESS**. Artifact `17955150348` inspected: **221 tests, 0 failures, 0 errors, 0 skipped, 15 suites**.
- Plugin contract validation workflow #435 [run 52056896810](https://github.com/PeareMichael/Syntax/actions/runs/52056896810): **SUCCESS** on the same source commit.
- Suite counts: BrowserAddressResolver 47; BrowserTabSelection 6; BrowserUpdateChecker 8; BrowserUpdateInstallResult 5; BrowserUpdateInstallerPolicy 8; BrowserUpdateManifest 9; LocalPluginInstallConsentStore 10; LocalPluginPublisherTrustStore 7; PluginHostAdmissionReviewService 5; PluginInstallReviewCoordinator 40; PluginInstallTransactionJournal 21; PluginPackageStagingStore 15; PluginPublisherKeyFingerprint 3; PluginRepository 10; PluginZipInventoryPreflight 27.
- Trust-store file reads reject symlinks and use `NOFOLLOW_LINKS` on open. Trust-store writes now create the temporary file exclusively with `CREATE_NEW` and `NOFOLLOW_LINKS`, then sync and atomically replace the destination. Regression `symbolicLinkTemporaryFileCannotRedirectTrustStoreWrite` confirms a pre-existing temporary symlink blocks enrollment and its external target bytes remain unchanged.
- Instrumentation sources compiled only; instrumentation tests were not executed. No APK was assembled, signed, installed or device-tested.
- No real publisher enrollment, production contract migration, package admission, installation, enablement, execution, capability grant, merge or release occurred.
- This 221-test report supersedes the 220-test report for source commit `541eed34f27ffc0d29e914f5f5e7d4b172f3c8c6`.


## Explicit disabled-package installation increment — 27 December 2026

- Added `PluginPackageInstallStore`: copies the exact preflighted staged bytes into app-private installed storage using a temporary file, SHA-256/size recheck, atomic placement, owner-only permissions and final digest verification. It rejects path escape and symbolic-link files.
- Added `PluginPackageInstallCoordinator`: the final install path requires a separate explicit host confirmation after the existing fresh read-only admission review rechecks staged bytes, publisher signature/current trust, exact package consent, host API and capability catalogue.
- Successful installation persists the package metadata as `INSTALLED_DISABLED`. Plugin code is not loaded or executed, and no capabilities are granted. The existing permissions store remains deny-by-default.
- Added durable `INSTALLED_DISABLED` state to the transaction journal. Review cancellation/rollback is rejected for installed packages; they require a separate future uninstall path.
- Added startup reconciliation for the narrow process-death window between the installed package/metadata write and transaction-journal completion. It repairs only when the exact package digest/size, private installed bytes, metadata state and staging binding match.
- The Plugin Management UI now presents a distinct **Install disabled** confirmation after eligibility; declining leaves the review pending. It does not silently install on consent alone.
- Added JVM tests for private package storage, idempotent installation, staged-byte tampering, installed-byte tampering, explicit host-confirmation gating and durable installed-disabled journal state.
- Candidate app version advanced to `0.2.4 (code 6)` so the next PMS-enabled update does not reuse the 0.2.3 browser validation candidate. The manual signed workflow assertions and artifact name were aligned to 0.2.4. No APK build/signing was triggered.
- Exact-head CI for the combined source increment is pending. Do not treat earlier contract/JVM runs as validation of these new changes.
- The implementation remains a disabled package storage/install boundary only. It does not provide a plugin execution runtime, sandbox, capability broker, uninstall workflow or public marketplace. Those remain separate acceptance work.
- No merge, APK build/signing, release publication, deployment, key/trust change or physical-device test occurred.

## Exact-head validation after disabled-install test correction — 27 December 2026

- Exact source head: `4be704752907efb6412be3e16fc190ded5ba4f88`.
- Android no-emulator JVM workflow #52137310016: **SUCCESS**. JVM unit-test task passed; Android instrumentation test-source compilation passed. No emulator or APK assembly was run.
- Plugin contract validation #52137310028: **SUCCESS** on the same exact head.
- The preceding run `52137072078` had 227 tests with one failure in the newly authored tampering test. The test fixture was corrected to mutate the installed package with a same-length byte sequence, so the digest check is what rejects it. The latest exact-head run passed.
- Workflow report artifact: `17987286771` (`syntax-browser-unit-test-reports`), not expired at upload; retention expires 3 January 2027.
- These results validate source/JVM behavior and instrumentation-source compilation only. They do not validate Android filesystem semantics on-device, rendered UI, plugin runtime/execution, app updater publication or physical installation.
- No APK build/signing, merge, release publication, deployment, key/trust changes or device test occurred.
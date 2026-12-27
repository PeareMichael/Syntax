# Device 1 publisher trust-store validation — 27 December 2026

## Scope

This increment adds JVM regression coverage for the existing host-owned `LocalPluginPublisherTrustStore`. It does not enroll a real publisher key, change trust policy, create or import signing keys, or expose trust material in the UI.

## Implementation coverage

The five tests in `LocalPluginPublisherTrustStoreTest` verify:

1. A missing trust store returns no trusted key (deny by default).
2. Corrupt JSON raises an I/O failure rather than being treated as an empty/trusted store.
3. Malformed public-key material in an otherwise shaped entry fails closed.
4. Enrollment without the explicit-confirmation flag is rejected; explicitly confirmed test enrollment can be found and revocation immediately makes it unavailable.
5. A revoked key ID cannot silently be re-enrolled.

All key material is generated ephemerally inside JVM tests and removed with the temporary test directory. No generated private key or trust entry is committed.

## Exact-head validation

- Source/test commit: `c5c37f8cdc539c9d5134a76171040f351cb6f239`.
- Pull request: [#23](https://github.com/PeareMichael/Syntax/pull/23), remains draft, open and unmerged.
- JVM workflow: [52043339938](https://github.com/PeareMichael/Syntax/actions/runs/52043339938) SUCCESS.
- Inspected XML artifact: `17949810124`; **162 tests, 0 failures, 0 errors, 0 skipped**, including all five publisher trust-store tests.
- Android instrumentation source compilation: SUCCESS; instrumentation tests were not executed.
- Contract workflow: [52043339937](https://github.com/PeareMichael/Syntax/actions/runs/52043339937) SUCCESS.

## Boundaries retained

- Publisher trust remains host-owned and deny-by-default.
- A package cannot enroll its own publisher key.
- The tests' explicit-confirmation boolean is not a user-facing enrollment workflow and does not establish out-of-band publisher identity.
- No publisher key was enrolled or revoked in a real app data store.
- No package was admitted, installed, enabled or executed.
- No capability was granted.
- No APK assembly/signing, emulator, physical-device testing, merge or release occurred.

## Next safe Device 1 work

Continue the host PMS critical path with a reviewed publisher-trust enrollment/revocation design: define how the user independently verifies publisher identity and key fingerprints, how key rotation and recovery work, and how the host prevents package-supplied keys from being trusted. Do not build an enrollment action or persist a real trust key until the user-approved identity-verification procedure and trust anchor are explicit. In parallel, continue read-only admission/install-boundary review; keep the installer and runtime inactive.

## Fingerprint and lifecycle design increment — 27 December 2026

- Added `PluginPublisherKeyFingerprint`, which validates bounded X.509 Ed25519 public-key material and returns the full SHA-256 fingerprint as 64 lowercase hexadecimal characters with a `SHA-256:` prefix.
- Added three JVM regression tests: deterministic output and formatting for the same key, distinct output for different keys, and rejection of missing/malformed/non-Ed25519 key material.
- Added `docs/PMS_PUBLISHER_IDENTITY_AND_KEY_LIFECYCLE_DESIGN_2026-12-27.md`, documenting the independent identity verification gate, no package self-enrollment, rotation/recovery/revocation rules, and separation of trust, consent, admission and capabilities.
- Source commit: `fc4714c9592e58561f4d0f323f811a92ad78f965`; test commit: `3b2f258aea04762030d3ec2ffb3210c44607b885`; design commit: `bcfd25161967fb35e1b813d9f22ff56c05e15ae5`.
- Files were read back from the branch after creation. Exact-head CI for the new fingerprint tests is **not yet observed**; do not count these tests as passed until a run on the final branch head succeeds and its JVM XML artifact is inspected.
- No independent identity provider/trust anchor or rotation overlap policy has been approved. No enrollment UI, real key enrollment, package admission, installation, capability grant, APK build/sign, emulator/device test, merge or release occurred.


## Exact-head trust and fingerprint regression verification — 27 December 2026

- Exact Device 1 source/test head: `4ed98415b91c8c0e54d3c867eb1e59ed1f165f81`.
- Android browser unit-test workflow #874 [52055889918](https://github.com/PeareMichael/Syntax/actions/runs/52055889918): **SUCCESS**. Inspected JUnit artifact `17954009757`: **215 tests, 0 failures, 0 errors, 0 skipped** across 15 XML suites.
- The exact-head suite includes all 5 publisher trust-store tests and all 3 `PluginPublisherKeyFingerprintTest` cases. Fingerprint determinism, distinct-key separation and malformed/non-Ed25519 rejection are now validated on this exact source head.
- Plugin contract validation workflow #416 [52055889926](https://github.com/PeareMichael/Syntax/actions/runs/52055889926): **SUCCESS**. Android instrumentation test sources compiled; instrumentation tests were not executed.
- The publisher identity/trust-anchor and rotation-overlap decisions remain unapproved. The trust store remains deny-by-default; no real publisher key was enrolled, rotated, restored or revoked. No enrollment UI, package admission, installation, capability grant, APK build/sign, emulator/device test, merge or release occurred.


## Newer exact-head trust/fingerprint regression verification — 27 December 2026

- Exact Device 1 branch head: `2bfcae8b868a7e957a273a087fb6bc16705633de`.
- Android JVM workflow #876 [52056152768](https://github.com/PeareMichael/Syntax/actions/runs/52056152768): **SUCCESS**. Inspected JUnit artifact `17954711213`: **216 tests, 0 failures, 0 errors, 0 skipped** across 15 XML suites.
- All five publisher trust-store tests and all three publisher fingerprint tests passed on this exact head.
- Plugin contract validation workflow #418 [52056152760](https://github.com/PeareMichael/Syntax/actions/runs/52056152760): **SUCCESS** on the same head.
- Android instrumentation test sources compiled; instrumentation tests were not executed. Publisher identity/trust-anchor and rotation-overlap decisions remain unapproved. Trust remains deny-by-default; no real publisher key was enrolled, rotated, restored or revoked.
- No enrollment UI, package admission, installation, capability grant, APK build/sign, emulator/device test, production contract migration, merge or release occurred.
- This 216-test exact-head report supersedes the preceding 215-test evidence for commit `4ed98415b91c8c0e54d3c867eb1e59ed1f165f81`.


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

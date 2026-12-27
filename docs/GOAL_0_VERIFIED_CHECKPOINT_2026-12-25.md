> **Historical checkpoint — 25 December 2026.** This evidence predates the current Device 1 PMS/runtime branch and candidate. Retained for audit history only; do not use it as the current acceptance checklist. See [PMS runtime device acceptance](PMS_RUNTIME_DEVICE_ACCEPTANCE.md) and [PR #27](https://github.com/PeareMichael/Syntax/pull/27) for current status.

---

# SYNTAX Goal 0 — Verified Checkpoint (25 December 2026)

**Status:** IN PROGRESS — physical-device acceptance and personal-use release APK remain outstanding.  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `implementation/android-browser-foundation`  
**Source commit tested:** `41f4f453995ec29eb435684b754217d920aac857`  
**Package ID:** `com.pearemichael.syntax`

## 1. Latest verified CI evidence

| Evidence | Result |
|---|---|
| Android build workflow | Run `51790885720`, completed / success |
| JVM unit-test workflow | Run `51790885738`, completed / success |
| Android build job | `android-debug`, completed / success |
| JVM test job | `unit-tests`, completed / success |
| JUnit test classes | `BrowserAddressResolverTest` and `BrowserUpdateCheckerTest` |
| JUnit totals | 55 tests, 0 failures, 0 errors, 0 skipped |
| Build artifact | `syntax-browser-physical-device-test-bundle` |
| Artifact ID | `17850187762` |
| Artifact digest | `sha256:6bd298aa403ab8af42055c2c8e540deb07b1cdf61c8fe8a6ae616382b0ef850a` |
| Artifact contents | Debug app APK, debug instrumentation APK, two JUnit XML reports |
| Artifact expiry | 1 January 2027 (GitHub retention: 7 days) |

The build workflow ran `clean testDebugUnitTest assembleDebug assembleDebugAndroidTest`. It verified APK metadata and debug signatures, then uploaded the test bundle. The separate JVM workflow ran `testDebugUnitTest` and uploaded the JUnit reports.

## 2. What this evidence proves — and does not prove

**Proven:** the exact source commit above passed the recorded JVM test suite; debug app and instrumentation APKs were assembled; CI verified their metadata and debug signatures; the artifact was uploaded and subsequently downloaded for inspection.

**Not proven:** release signing, continuity with a pre-existing personal signing identity, physical installation, first launch, browsing on the target phone, runtime permissions, downloads, update handoff, or any physical-device diagnostics. No physical-device result is recorded in this checkpoint.

The uploaded APKs are debug/test APKs. They are not the requested personal-use signed release APK.

## 3. Release readiness blockers

The inspected `app/build.gradle` contains application configuration but no release signing configuration. The inspected Android workflow builds debug variants only and does not run `assembleRelease`. No signing key was created or used in the recorded workflow. No keystore or signing identity was found in the tracked source/configuration inspected for this checkpoint; GitHub secret values and private key material were not accessed.

The next release-preparation task is to establish whether the existing user-controlled SYNTAX signing identity is securely available to the authorised build environment. Do not create, replace, export, print, or commit private signing material. If the existing identity cannot be securely located, stop and report that blocker rather than silently creating a new identity.

## 4. Configuration review findings

The inspected manifest declares Internet, location, camera, microphone and package-install-request permissions, and sets `android:usesCleartextTraffic="true"`. The browser foundation documentation describes cleartext as disabled. This is a documented configuration discrepancy requiring a deliberate policy decision and feature-by-feature permission audit; do not change it blindly because the browser currently accepts HTTP addresses and contains site-permission handling.

The inspected app Gradle configuration uses compile SDK 36, target SDK 35, minimum SDK 26, Java 17, package `com.pearemichael.syntax`, and version `0.1.0-foundation`. The documentation still describes the minimum SDK and browser engine as provisional.

## 5. Next actions

1. Preserve this debug artifact and its exact source/run identifiers.
2. Establish secure availability of the existing personal signing identity without exposing key material.
3. Add/verify a release build path that uses that existing identity only; keep debug and release outputs distinct.
4. Audit manifest permissions and cleartext policy against actual browser features and the documented security model.
5. Build and verify the signed release APK, including package/version metadata and signing-certificate continuity.
6. Obtain the user's physical-device test execution and diagnostic evidence for install, launch, core browsing, permissions, navigation, downloads and recovery/update handoff.
7. Mark Goal 0 complete only after the actual device results and diagnostics have been collected and checked.

## 6. Device 1 / Device 2 integration handoff status

Device 2's V0.6/V0.7 handoff remains recorded in [Syntax issue #11](https://github.com/PeareMichael/Syntax/issues/11). At the time of this checkpoint, the issue is open with zero comments; no Device 1 response is recorded there.

The Device 2 recheck record `docs/V0_7_DEVICE_1_RECHECK_2026-12-25.md` on `device-2/v0.7-host-integration-prep` reports that the inspected Device 1 consolidation branch contains draft/reference contracts and validation assets, but no evidenced production Android plugin host, runtime adapter, broker, installer, updater, publisher trust store, Universal Diagnostics plugin, template or generator. It therefore keeps V0.7 host-specific implementation blocked.

**Gate:** keep Device 2 paused until Goal 0 is complete and Device 1 provides an actual host runtime/API and executable integration test path. Do not invent a host adapter or represent fake-transport tests as host integration.

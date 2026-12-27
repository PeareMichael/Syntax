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

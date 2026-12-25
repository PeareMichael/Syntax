# SYNTAX — Browser Update Signing and Trust Decision

**Status:** Technical proposal for owner review; not an accepted implementation contract.
**Date:** 24 December 2026
**Scope:** Browser APK update security first. Plugin publisher trust is explicitly separate.
**Branch:** `architecture/update-signing-trust`

## 1. Decision to resolve

SYNTAX must be able to accept an update only when it is a compatible update for the already-installed SYNTAX application and is signed by the same trusted Android application signing identity (or a deliberately approved Android signing-certificate rotation lineage).

A checksum proves that downloaded bytes match a stated digest. It does not prove who published those bytes. A GitHub URL, repository owner, tag name or release note is not publisher authentication.

The browser updater must fail closed before showing the Android installer handoff if any identity, signer, version, compatibility, integrity or provenance check fails.

## 2. Keep three key families separate

These are different security identities and must never share private key material:

1. **SYNTAX Android APK signing key.** Android uses this identity to decide whether an APK can update the installed package. Its continuity is essential to normal in-place browser updates.
2. **SYNTAX plugin publisher keys.** The draft plugin package profile uses Ed25519 publisher signatures. These identify plugin publishers and are governed by a separate trust store, enrolment, revocation and recovery process.
3. **Optional release-metadata signing key.** This would authenticate update metadata independently of GitHub transport. It is not required to prove APK signer continuity and must not be introduced until its additional root-key distribution and rotation complexity is justified.

No private key, keystore, password, signature or signing operation is created or authorised by this proposal.

## 3. Recommended browser APK update verification

For the initial personal-use updater, use the following layered checks:

1. Fetch release metadata only from the configured official SYNTAX GitHub repository over HTTPS.
2. Accept the stable channel only. Treat all downloaded metadata and release assets as untrusted input.
3. Parse a strict, versioned release manifest. Reject duplicate JSON keys, unknown critical fields, malformed versions, missing fields and unsupported schema versions.
4. Require a monotonically increasing Android `versionCode`; reject equal or lower versions unless a separately designed, explicit recovery path is approved. Do not use display version strings for ordering.
5. Require the exact expected application ID/package name and supported Android SDK compatibility.
6. Download the APK to private temporary storage with bounded size, cancellation and cleanup.
7. Verify the full APK SHA-256 against the release manifest. This detects corruption and mismatched assets, but is not treated as publisher authentication.
8. Inspect the candidate APK signing certificate(s) using a maintained APK verification library. Compare the candidate signer with the installed SYNTAX package signing identity obtained from Android. Require exact continuity for v1.
9. If signing-key rotation is ever needed, accept only a valid Android proof-of-rotation lineage from the currently trusted signer to the new signer, with a separately approved migration plan. Never trust a new certificate merely because release metadata names it.
10. Check package identity, signer, version and compatibility again immediately before handing the file to Android's supported package installer.
11. Let Android's package installer perform its own signature and package checks and obtain any required user confirmation. Do not claim silent installation.
12. After the user completes installation, re-read the installed package version and signing identity; report success only after verifying them.

Any failed check must prevent installer handoff, clean up the temporary download safely, preserve the installed app and provide a useful non-sensitive error.

## 4. Release manifest and provenance

The release manifest should contain at minimum:
- manifest schema/version;
- application ID;
- human-readable version and integer Android versionCode;
- stable channel;
- minimum/target SDK declarations for the artifact;
- exact APK asset name, byte length and SHA-256;
- immutable Git tag and source commit SHA;
- workflow/run identity and build provenance reference;
- release notes reference.

The release tag must resolve to the exact source commit used for the artifact. CI validation jobs must have no signing or publication credentials. Release provenance should be independently checkable (for example, GitHub artifact attestations) and tied to the repository, workflow identity, source commit and artifact digest. Provenance supplements but does not replace Android signer continuity.

For the first implementation, the installed Android signer is the trust anchor for the APK itself. A separate signed-metadata root is deferred unless a threat review demonstrates that GitHub-hosted manifest tampering remains an unacceptable gap after signer continuity, version monotonicity and provenance checks.

## 5. Android APK signing-key custody requirements

The private Android signing key is a long-lived recovery-critical asset:

- It must be owner-controlled and kept outside GitHub, source files, build artifacts, logs, chat and ordinary CI.
- It must be protected by a strong unique password and encrypted at rest.
- There must be a documented, tested backup and recovery plan before the first personal-use release is signed.
- Backup copies must be independently protected; access and recovery must not depend on a single device.
- The public certificate fingerprint may be recorded in project documentation; private key bytes and passwords must never be recorded there.
- CI must not receive the private key for routine tests. If automated signing is considered later, it requires a separate threat review and explicit approval.
- Losing the private key can prevent ordinary updates to installations signed by it. A different key is not a drop-in replacement.
- Replacing the key or changing its custody arrangement is an explicit owner-approval event.

**Not yet decided:** the actual key-generation environment, physical storage locations, backup custodians, password recovery method and whether signing will remain entirely offline. These are custody choices for the owner to approve before any key is generated.

## 6. Rotation, compromise and recovery

- Do not rotate the APK signing key as routine maintenance.
- A planned rotation must verify Android platform support for the selected API range, the signing lineage, all supported installed versions and the exact recovery path.
- A suspected compromise requires stopping updates, preserving evidence and assessing whether Android-supported signer rotation is possible for the installed base.
- Plugin publisher key revocation/rotation does not rotate the Android app key.
- A plugin publisher key must never be accepted as an APK signer or vice versa.
- Anti-rollback uses integer versionCode enforcement plus authenticated release provenance; plugin anti-rollback remains governed by its separate contract.
- No recovery procedure may silently bypass signer checks.

## 7. Plugin publisher trust remains a separate workstream

The plugin draft proposes Ed25519 detached publisher statements over RFC 8785 canonical JSON. That is a draft profile only. Before plugin implementation, it still needs publisher enrolment/proof of control, trust-anchor distribution, key rotation, revocation, compromise response, recovery and timestamp/rollback policy.

Do not reuse the Android APK signing keystore for plugin signing. Do not treat a valid Ed25519 signature from an untrusted or revoked publisher key as trusted.

## 8. Required tests before implementation acceptance

The updater test plan must include at least:
- correct official APK, exact package ID and current signer accepted;
- changed package ID rejected;
- APK signed by a different key rejected;
- APK with invalid or malformed signature rejected;
- digest mismatch and truncated download rejected;
- equal/lower versionCode rejected;
- malformed/duplicate-key manifest rejected;
- wrong repository, tag, source commit or workflow provenance rejected;
- incompatible SDK/artifact rejected;
- valid approved signing lineage accepted only in a dedicated rotation test;
- invalid, missing or unrelated rotation lineage rejected;
- interrupted download cleanup and installed-app preservation;
- Android installer cancellation and post-install verification;
- no private key or password in repository, CI logs, app logs or diagnostic reports.

Tests must use disposable test keys and test APKs only. They must never require or expose the real owner signing key.

## 9. Approval gates and current status

The user-approved product direction is stable-only GitHub update checking, download and verification, followed by Android installer handoff. The user also selected the strongest practical update verification, including checksums, application identity, signing-certificate continuity and compatibility checks.

This proposal does not approve:
- creating, replacing, exporting or using any real signing key;
- changing key custody or making a signing backup;
- any signing operation;
- publishing, releasing, deploying or merging;
- accepting the draft as the final security contract.

Before the first real release key is created, the owner must explicitly approve the custody plan. Each real signing operation still requires its own explicit approval.

## 10. Recommended next sequence

1. Owner reviews and accepts/revises this trust design.
2. Resolve the owner-controlled APK signing-key custody and recovery plan; do not generate the key yet.
3. Define the strict release-manifest schema and provenance verification contract.
4. Implement the updater verifier with disposable test keys and test APKs only.
5. Test all positive and negative cases, including signer mismatch, rollback and interrupted downloads.
6. Only after the app architecture and release path are ready, seek explicit approval for real key creation/custody and separately for each signing operation.


---

## Goal 0 and current identity status clarification — 25 December 2026

For Goal 0, the minimum browser APK updater should use the installed Android package's accepted signing identity as the update trust anchor, verify package ID, monotonic versionCode, compatibility and locally computed digest, then hand the APK to Android's installer for user confirmation. A separate signed metadata root remains deferred unless a later threat review demonstrates a concrete need.

The development Android keystore has been created and passed read-only validation in run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730), exact commit `a2048666622faca350bfbce7822745f835f12553`. That validation did not sign an APK. The production/personal-use release key and its custody/backup plan remain separate, not yet created, and approval-gated. The plugin publisher identity/trust store is a third, separate identity family.

This document remains a technical proposal, not an owner-accepted production contract. It does not authorize key creation, signing, build, release, publication, deployment or merge.

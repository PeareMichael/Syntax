# SYNTAX — Android Release Signing and Key Custody

**Status:** Permanent signing-identity continuity policy; no key creation or rotation is authorised  
**Scope:** Personal-use Android browser APK signing for SYNTAX  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `main`

## 1. Purpose and security boundary

SYNTAX already has one established Android signing identity. The owner confirmed on 28 December 2026 that only one Android signing key has ever been used for SYNTAX. That exact original key, alias, keystore and certificate are the sole permanent identity for the installed app and every future update. The private key is a high-value recovery asset: anyone who obtains it and its password may be able to sign software that Android accepts as an update, while losing it may prevent normal updates under the same application ID.

This document defines the custody and recovery process only. It does not create a key or authorize a signing operation. SYNTAX must continue using its own already-established original signing identity; never substitute a key belonging to EXTENZA or any other project, and never create a new key to replace the original.

## 2. Identity continuity

- Preserve and reuse the exact original SYNTAX keystore, alias, private key and certificate for every future APK update.
- Never generate, rotate, replace, re-alias, or substitute another signing key for routine builds or updates.
- Verify the original keystore contains the expected private-key entry and its certificate SHA-256 matches the pinned permanent fingerprint before every signing operation.
- Independently verify the resulting APK signer fingerprint after signing.
- Fail closed if the original key is missing, unreadable, invalid, or mismatched. Never create a replacement automatically.
- The existing application ID remains `com.pearemichael.syntax`.

The existing key's format, alias and protected credentials must be reused exactly as already configured. Historical CI secret names containing `DEV` are labels only; they do not authorise or imply a separate development signing identity.

## 3. Key custody

Preferred custody is user-controlled storage, not a key committed to source control or left in a shared build environment.

- Keep the primary keystore in encrypted storage controlled by the user.
- Keep the keystore password and key password in a reputable password manager, separate from the keystore file.
- Do not send private keys or passwords in chat, email, issue trackers, build logs or source-control commits.
- Never include the keystore in an APK, plugin package, repository, CI artifact or diagnostic bundle.
- Restrict access to the key to the user and the explicitly approved signing environment.
- Use a clean, trusted device/environment for signing. Avoid uploading the private key to third-party online signing services.
- Use temporary working copies only when necessary; remove them securely after the operation and verify that no copy remains in the build output or repository.
- Do not reuse an EXTENZA keystore or any unrelated signing identity.

## 4. Backup and recovery

Maintain at least two encrypted backups in separate user-controlled locations, with one backup physically separate from the primary device. The backups must contain the exact same keystore bytes.

For each backup:
1. Copy the keystore using a trusted file-copy method.
2. Compare a SHA-256 hash of the original and backup to confirm byte-for-byte equality.
3. Store the password separately in the password manager, with an appropriate recovery method for that manager.
4. Record the backup date and locations without recording the secret or revealing sensitive storage details in GitHub.
5. Periodically verify that the backup media is readable and that the password manager recovery route remains available.

A backup is not considered verified merely because a file exists. Verification must include hash comparison and a controlled test that the keystore can be opened and its certificate fingerprint matches the recorded public fingerprint. Do not perform a real APK signing operation as part of a backup test unless separately approved.

## 5. Signing workflow

The owner has approved the Milestone 1 design in which future ordinary SYNTAX releases are signed automatically by protected CI using the exact original permanent SYNTAX signing identity. This replaces per-release manual key selection/signing. It does not authorise key creation, key rotation, identity changes, release publication, deployment or installation; those remain separate approval gates.

Before signing:
- Confirm the exact source commit, branch and build variant.
- Confirm the application ID and version code/name.
- Confirm the keystore fingerprint matches the recorded SYNTAX identity.
- Confirm the signing environment is user-controlled and does not expose secrets.
- Confirm the output path and that only the intended release APK will be produced.
- Ensure no private key or password will enter logs, repository files or artifacts.

After signing:
- Verify APK signature validity and signer certificate fingerprint.
- Verify package metadata and version.
- Calculate and record the APK SHA-256 checksum.
- Keep the signed APK private unless the user explicitly authorizes distribution.
- Report the exact commit and verification evidence.

No signing may occur based only on this design document or a general project-continuation instruction.

## 6. Loss, compromise and rotation

- If the key is lost, stop release signing. Restore only from a verified backup; do not generate a replacement and pretend it preserves update compatibility.
- If compromise is suspected, stop signing and assess whether a supported Android signing-key upgrade/rotation mechanism applies to the target Android versions and installation history. Do not assume rotation is possible for every device.
- Document the impact on already-installed copies before proposing any migration.
- Any key replacement, rotation, custody change or recovery action requires explicit user approval.
- Never delete the last known-good key or backup during troubleshooting.

## 7. Secret-handling rules

The following must never be committed to GitHub:
- Keystore files, private keys or private-key exports.
- Keystore/key passwords, recovery codes or password-manager exports.
- Signing configuration containing embedded secrets.
- CI secrets or access tokens.

Use ignored local configuration or a secure secret-injection mechanism if a later build workflow needs signing. Keep sample configuration limited to variable names and placeholders. Scan commits and artifacts for accidental secret exposure before publishing.

## 9. Confirmed SYNTAX application ID

The owner confirmed on 24 December 2026 that the permanent SYNTAX Android application ID is `com.pearemichael.syntax`. The published v0.2.5 baseline uses this ID with versionCode 7. The current integration candidate is v0.2.6 with versionCode 8; it remains an unapproved candidate until the normal review and explicit release approvals are complete. The app project currently declares minSdk 26, targetSdk 35 and compileSdk 36. This documentation records those existing project settings; it does not authorize signing, publication or installation.

## 8. Approval gates and acceptance checklist

- [x] Application ID `com.pearemichael.syntax` is established.
- [x] Owner confirms the original Android signing key is the only key ever used for SYNTAX.
- [ ] Exact original keystore, alias and certificate are independently verified against the installed baseline.
- [ ] Existing protected CI credentials are proven to contain that exact original key; do not expose or copy secret values.
- [ ] Two separate encrypted backups of the original keystore are verified by hash and certificate fingerprint.
- [ ] Recovery route and password access verified.
- [x] Permanent expected certificate fingerprint is pinned in CI and checked against the current official release APK.
- [x] Future automatic signing is configured to fail closed on missing or mismatched original key.
- [ ] A signed candidate APK is independently verified against the original certificate after explicit signing approval.

**Current state:** SYNTAX has a published baseline APK and a pinned expected Android signer fingerprint. The owner confirms this is the only signing identity ever used for SYNTAX. Milestone 1 is configured to reuse that identity and fail closed on any mismatch. CI currently validates the published baseline certificate; it has not yet independently proved that the protected keystore bytes/alias correspond to that baseline, because secret values are intentionally not inspected. The historical secret variable names containing `DEV` are retained for compatibility and must never be treated as evidence of a second, development-only signing key. No signing, release publication, merge or device installation is authorised by this policy.
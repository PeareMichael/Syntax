# SYNTAX — Android Release Signing and Key Custody

**Status:** Foundation design; not an authorization to create or use a key  
**Scope:** Personal-use Android browser APK signing for SYNTAX  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `main`

## 1. Purpose and security boundary

SYNTAX needs one stable Android release-signing identity so compatible future APK updates can be installed over the existing app. The private key is a high-value recovery asset: anyone who obtains it and its password may be able to sign software that Android accepts as an update, while losing it may prevent normal updates under the same application ID.

This document defines the intended custody and recovery process only. It does not create a key, authorize a signing operation, or authorize use of a key belonging to EXTENZA or any other project. SYNTAX must have its own new signing identity.

## 2. Identity continuity

- Choose and freeze the SYNTAX application ID before the first release-signed APK.
- Generate a dedicated Android upload/release keystore for SYNTAX only, using a modern supported key algorithm and parameters compatible with the minimum Android version and current Android tooling.
- Record the certificate's SHA-256 fingerprint and public certificate metadata in a non-secret project record.
- Use the same private signing identity for every future SYNTAX APK update.
- Do not rotate or replace the key casually. A changed signing identity can prevent Android from accepting an APK as an update to the installed app.
- Before any first production installation, test update compatibility with the exact application ID and signing certificate.

The exact algorithm, validity period, alias, passwords and file format are to be selected and documented at the controlled key-creation step. Do not place secret values in this repository.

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

The owner has approved the Milestone 1 design in which future ordinary SYNTAX releases are signed automatically by the protected CI workflow using the already-established SYNTAX signing identity. This replaces per-release manual key selection/signing. It does not authorize key creation, key rotation, identity changes, release publication, deployment or installation; those remain separate approval gates.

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

The owner confirmed on 24 December 2026 that the permanent SYNTAX Android application ID is `com.pearemichael.syntax`. Retain this exact ID for the first release and compatible future updates. This decision does not authorize key creation, APK signing, building, publication or installation. Version code/name and Android API support policy must still be finalised before the first release build.

## 8. Approval gates and acceptance checklist

- [ ] Application ID selected and frozen before first release.
- [ ] Dedicated SYNTAX signing identity parameters agreed.
- [ ] User explicitly approves key creation.
- [ ] Key created in a user-controlled secure environment.
- [ ] Public certificate fingerprint recorded (never the private key).
- [ ] Primary keystore stored encrypted.
- [ ] Two separate encrypted backups created.
- [ ] Backup hashes match the primary keystore.
- [ ] Recovery route and password access verified.
- [ ] No key or password appears in GitHub, logs or build artifacts.
- [ ] Owner approves activation of the automated signing workflow and its protected-secret use (Milestone 1 requirement).
- [ ] Every future automated APK build reuses the exact same keystore, alias and certificate fingerprint; missing/mismatched credentials fail closed.
- [ ] Signed APK signature and fingerprint verified after each approved operation.

**Current state:** This document governs the production/personal-use release-signing identity, which remains design-only. No production release key has been generated, copied, backed up, restored or used, and no release APK has been signed. A separate development-only Android keystore is documented in `docs/keys/SYNTAX_DEV_ANDROID_CERTIFICATE.md`; its GitHub secret presence and format were validated by workflow run [51682328730](https://github.com/PeareMichael/Syntax/actions/runs/51682328730). That validation did not perform an APK signing operation and does not authorise release-key creation or signing.

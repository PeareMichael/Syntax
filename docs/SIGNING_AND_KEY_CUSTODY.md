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

Signing with the already-authorised existing SYNTAX Android development key is covered by the standing owner authorisation recorded in `docs/DEVELOPMENT_RULES.md` sections 7.1 and 8; no operation-by-operation approval is required for this in-scope use. Key creation/replacement, key custody changes, new cryptographic identities, spending, secret exposure and mandatory Android installer confirmations remain outside that authorisation.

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

No new key or key-custody operation may be inferred from this document. Use the already-authorised existing key only in the established secret-isolated workflow, after matching its public certificate fingerprint. The owner’s standing in-scope authorisation applies; never expose the keystore or passwords.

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
- [x] Standing owner authorisation for in-scope signing with the existing development key is recorded in `docs/DEVELOPMENT_RULES.md` sections 7.1 and 8.
- [ ] Signed APK signature and fingerprint verified after each approved operation.

**Current state:** No separate production key has been created. The existing development Android PKCS12 identity is temporarily approved for Goal 0 and was fingerprint-matched and used successfully for a personal-use release validation in workflow [51781960359](https://github.com/PeareMichael/Syntax/actions/runs/51781960359). The validated APK's package/version and signer fingerprint passed; its SHA-256 is `d2b246580ddcc297dc60385d255bd60da3479c10726ef74602b77d6479055dc8`. The APK remained on the ephemeral runner and was not published or delivered. Never use the Android signing key as the browser update-manifest RSA key or the plugin publisher key.

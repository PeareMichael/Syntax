# PMS Publisher Identity and Key Lifecycle — Design Gate

Date: 27 December 2026
Scope: Device 1 host-side publisher trust and read-only admission boundary.

## Status

Design and fingerprint primitive only. This document does not authorize a publisher-enrollment UI, real key enrollment, package admission, installation, capability grants, or plugin execution. The host trust store remains deny-by-default.

## Identity is not a package claim

A package's manifest, publisher statement, display name, publisher ID, key ID, and embedded public key are untrusted input until checked against host-owned trust. A package must never enroll, replace, rotate, restore, or reactivate its own publisher key.

Publisher identity verification must begin with an independently authenticated publisher identity record obtained outside the candidate package. The channel and trust anchor for that record must be selected and approved before a production enrollment workflow exists. A publisher ID alone, a key ID, a package signature, a download URL, or a website linked only from the package is not independent proof.

## Fingerprint representation

Device 1 now provides `PluginPublisherKeyFingerprint.fromX509Ed25519(byte[])`:

- Accepts only bounded X.509 SubjectPublicKeyInfo bytes that parse as Ed25519.
- Computes SHA-256 over the validated public key's canonical encoded bytes.
- Displays the complete digest as `SHA-256:` followed by 64 lowercase hexadecimal characters.
- Does not truncate, normalize publisher identity, enroll trust, or alter the trust store.
- Fingerprint equality is a key-material comparison, not proof that the publisher controls the key or owns a publisher identity.

A future enrollment review must show the full fingerprint and require comparison against a value independently obtained from the approved publisher identity channel. No prefix-only or visually abbreviated comparison is acceptable.

## Required future enrollment ceremony (not implemented)

1. The user selects an expected publisher identity from a host-controlled enrollment surface; package metadata cannot preselect or create a trusted identity.
2. The host obtains the expected publisher identity and expected full key fingerprint from the separately approved trust channel.
3. The host parses the candidate Ed25519 key and calculates its fingerprint locally.
4. The host displays publisher identity, key ID, full local fingerprint, and independently sourced expected fingerprint together. Any mismatch, missing provenance, malformed key, or unavailable verification source denies enrollment.
5. The user explicitly confirms the exact publisher ID + key ID + fingerprint tuple after comparing the values.
6. The host records the key only through a host-owned enrollment action. The package review, package signature verifier, and plugin runtime receive no enrollment authority.
7. The host reads the record back and verifies the exact tuple before reporting enrollment success.

The existing `recordExplicitEnrollment(..., boolean userConfirmed)` method is only a low-level store guard. A boolean supplied by a caller is not an adequate identity-verification ceremony and must not be presented as one.

## Rotation and recovery rules

- A new key is a new key identity. Verify its full fingerprint independently before enrollment; never infer trust from a package signed by the new key.
- Keep the old key active only for the explicitly defined overlap period after the new key is independently verified. The overlap policy and its duration require a product/security decision before implementation.
- Revoke a compromised or retired key promptly. Trust lookup must fail closed immediately after revocation.
- A revoked key ID must remain a tombstone and cannot be silently reactivated. Recovery uses a newly verified key ID and a fresh independent identity check, not restoration of the revoked record.
- Backups and migrations must preserve revocation tombstones. Restoring an older trust-store snapshot must not resurrect revoked keys.
- If the publisher loses every trusted key, recovery must use the approved independent identity channel and a separately reviewed account-recovery procedure. A package, old signature, or local display name is not a recovery authority.
- Key ID reuse with different key material is denied. Key rotation must use a distinct key ID.
- Publisher identity changes, ownership transfers, and publisher-ID reassignment are separate identity lifecycle events; do not silently rewrite existing trust records.

## Admission boundary

Publisher trust is necessary but not sufficient for admission. The current host review rechecks staged package bytes, publisher signature/trust, exact user consent, host API, catalogue version, and requested capability versions. Its positive result remains advisory and is not an admission decision.

A future admission decision must be a separate host-owned action with its own explicit confirmation and durable audit record. It must not be coupled to trust enrollment or package consent. This design does not authorize that implementation.

## Security test requirements before enrollment implementation

- Fingerprint is deterministic for identical validated key bytes and differs for distinct key material.
- Invalid, oversized, empty, non-Ed25519, or malformed public-key data is rejected.
- Package-supplied key material cannot create or update a trust record.
- Missing independent identity evidence, mismatched fingerprint, and interrupted verification all fail closed.
- Key rotation does not overwrite an existing key ID or create implicit trust.
- Revocation survives restart, migration, and recovery; old backups cannot reactivate revoked keys.
- Recovery requires a new independently verified identity/key tuple.
- Trust enrollment, package consent, admission, and capability grants remain separate authorities and records.

## Explicitly not done

- No independent publisher identity provider or trust anchor has been selected.
- No enrollment UI or enrollment ceremony has been implemented.
- No real publisher key has been enrolled, rotated, restored, or revoked.
- No package has been admitted, installed, enabled, or executed.
- No capability has been granted.
- No APK assembly/signing, emulator, physical-device test, merge, or release has occurred.

## Next gate

Before implementing enrollment, the owner must approve the independent publisher identity source/trust anchor and the rotation overlap/recovery policy. Until then, keep the store deny-by-default and continue only read-only review, fingerprinting, and tests.

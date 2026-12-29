# SYNTAX development plugin publisher public key

**Purpose:** Development-only plugin signature verification.  
**Encoding:** SubjectPublicKeyInfo DER, base64.  
**SHA-256 fingerprint (DER bytes):** `252ec5ce1f1d2e7b4f5881281e670b2064a214328d51cf997adad0b23310b4f6`  
**Deterministic publisher key ID:** `ed25519-sha256-252ec5ce1f1d2e7b4f5881281e670b2064a214328d51cf997adad0b23310b4f6`

```text
MCowBQYDK2VwAyEAb/EZt8LLHVr7xHymViNKK/Pvilm92uA6GqjZHtBzsTY=
```

The key ID is derived from the SHA-256 fingerprint of the exact X.509 SubjectPublicKeyInfo DER bytes. The package builder uses this value in `publisher.json`; the host trust store must still receive a separate, explicit user-confirmed enrollment of this publisher/key pair. A matching signature alone does not establish trust.

This is public verification material. The matching PKCS#8 private key is not stored in this repository. Private signing material must remain in the approved GitHub Actions secret and must never be committed, printed or included in an artifact.

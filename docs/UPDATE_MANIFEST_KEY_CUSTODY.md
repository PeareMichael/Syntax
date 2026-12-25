# SYNTAX — Update Manifest RSA Key Custody

**Status:** RSA keypair generated; public key pinned on the feature branch; GitHub Actions secret provisioning pending.  
**Owner approval:** 25 December 2026  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `feature/signed-github-browser-updates`

## Key purpose and separation

This key authenticates the signed JSON update manifest only. It is not the Android APK signing key, not a plugin publisher key, and not a substitute for Android package-signature continuity.

- Algorithm: RSA 3072-bit.
- Signature algorithm: SHA256withRSA.
- Public-key encoding: X.509 SubjectPublicKeyInfo DER, Base64 encoded.
- Public-key DER SHA-256 fingerprint: `b8643df852bcd647ad3faac521147e47914fbb275d1bfb6fedf86ca1f726db14`.
- Android resource: `browser_update_public_key` in `app/src/main/res/values/strings.xml`.
- Intended GitHub Actions secret: `SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64` (Base64-encoded PEM private key).

## Custody rules

- The private key is never committed to the repository, printed in workflow logs, uploaded as an artifact, or embedded in the APK.
- Store the private key only in GitHub Actions encrypted repository secrets for the signing workflow, plus an encrypted owner-controlled backup.
- Workflows that consume the secret must be manually dispatched from a trusted branch, use minimal permissions, never run for untrusted pull requests, and remove temporary key files in an unconditional cleanup step.
- Verify only the derived public-key fingerprint and a sign/verify test; never print private material.
- Do not rotate this key casually. A replacement requires a new app trust-anchor update and a documented transition plan.
- This key must never be reused for Android APK signing or plugin signing.

## Secret provisioning

The repository secret must be created manually because the connected GitHub integration cannot write the Actions-secrets API. Use the generated secure provisioning ZIP supplied separately in this conversation:

1. Open the ZIP locally and read `SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64.txt`.
2. In GitHub, open `PeareMichael/Syntax` → Settings → Secrets and variables → Actions → New repository secret.
3. Set the name exactly to `SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64`.
4. Paste the complete one-line Base64 value as the secret value and save.
5. Keep an encrypted offline backup; remove unencrypted temporary copies after provisioning.

Never paste the secret value into ChatGPT, an issue, a pull request, a workflow input, or a repository file.

## Verification status

- [x] Owner explicitly approved a dedicated RSA update-manifest key.
- [x] RSA 3072-bit keypair generated.
- [x] Public key pinned in the feature branch.
- [x] Public-key fingerprint recorded.
- [ ] Private-key secret added to GitHub Actions by the owner.
- [ ] Redaction-safe workflow confirms the secret derives the pinned public key.
- [ ] Signed test manifest accepted and tampered manifest rejected.
- [ ] A signed APK update is tested on a physical Android device.
- [ ] Public APK distribution separately approved, if ever required.

**Important:** GitHub's public Releases API and downloadable release assets are public for this public repository. This work does not publish an APK or authorise public distribution. Until a distribution route is explicitly approved and configured, the updater cannot be considered end-to-end ready.

# SYNTAX — Browser APK and Plugin Update System

**Status:** Foundation design; not an implementation claim  
**Repository:** `PeareMichael/Syntax`  
**Branch:** `main`

## 1. Purpose and separation of trust

SYNTAX has two updateable product surfaces:
1. The Android browser application (an APK installed by Android).
2. Independently versioned plugins managed by the browser's plugin host.

They may share release discovery, download, hashing, temporary storage and reporting utilities. They must not share the final installation mechanism or identity trust model.

- Browser APK trust is anchored in Android package identity and signing-certificate continuity.
- Plugin trust is anchored in the plugin package format, publisher identity/signature, trust policy, host compatibility and explicit capability grants.
- The Android APK signing key must never be reused as a plugin publisher key.
- A GitHub repository, URL, release page or checksum published beside an artifact is not, by itself, proof of publisher authenticity.

## 2. Shared acquisition services

A shared update service may provide:
- Configured official GitHub repository/release sources.
- Release metadata parsing and strict schema validation.
- Semantic version and numeric version-code comparison.
- Supported release-channel selection (initially stable; other channels require explicit design).
- HTTPS download, progress, cancellation and retry.
- Controlled staging storage with unique temporary filenames.
- SHA-256 calculation and comparison against trusted release metadata.
- Download size limits, timeouts and interrupted-download cleanup.
- Structured, secret-free diagnostics.

Treat remote release metadata and downloaded content as untrusted input. Validate fields, paths, sizes, versions and asset selection. Do not execute downloaded content during validation. Do not follow arbitrary redirects to untrusted hosts without an explicit policy.

A checksum is useful for detecting corruption only when the expected checksum itself comes from an authenticated/trusted source. Where possible, authenticate release metadata or publisher signatures independently of the download transport.

## 3. Browser APK update flow

### Discovery and review
1. Query the configured official SYNTAX GitHub Releases source.
2. Validate the release metadata and supported release channel.
3. Compare the candidate version code with the installed version; reject downgrade or same-version replacement unless a deliberate recovery policy explicitly permits it.
4. Select only the expected APK asset for the device/application build.
5. Display version, release notes, size and relevant compatibility information before proceeding.

### Download and verification
6. Download to app-controlled staging storage, not directly to the install destination.
7. Enforce size/time limits and support safe retry/resume where technically reliable.
8. Verify the downloaded file is a valid APK and inspect its package/application ID.
9. Verify the expected application ID matches the installed SYNTAX app.
10. Verify the APK signing certificate is compatible with the installed app's signing identity and Android's update rules.
11. Verify the SHA-256 checksum against trusted release metadata.
12. Reject tampered, malformed, wrong-package, wrong-signer, incompatible or incomplete artifacts; clean up staging files and report the reason.

### Android installation handoff
13. Present the verified APK to Android's supported package installation flow (for example, PackageInstaller or the appropriate system package-installer handoff).
14. Explain any required Android permission or user confirmation. The app must not claim it can silently install its own update.
15. Observe the install result where the platform API permits.
16. On next launch/resume, verify the installed package version and record the outcome.
17. Preserve application data and plugin data only where the Android update and app migration contracts support it.

If installation is cancelled or fails, retain the currently installed app and report the failure. Do not delete user data or the previous installed version as part of a failed update attempt.

## 4. Browser identity and signing constraints

- Freeze the application ID before the first release installation.
- Every normal update must satisfy Android's package and signer compatibility rules.
- Use the dedicated SYNTAX release-signing identity documented in `SIGNING_AND_KEY_CUSTODY.md`.
- Never use the EXTENZA key or a plugin publisher key to sign the browser APK.
- Any signing-key rotation/recovery strategy must be separately assessed against the supported Android versions and existing installations.
- No signing operation is authorized by this specification.

## 5. Plugin discovery and update flow

### Discovery
1. Discover plugins only from configured registries or user-provided GitHub repository/release sources.
2. Parse a documented, versioned plugin manifest.
3. Validate plugin ID, publisher, version, package asset reference, host API range, Android requirements, permissions/capabilities and release metadata.
4. Treat unknown publishers as untrusted. Do not silently install or enable them.
5. Compare installed and candidate versions and identify whether the update changes requested permissions or capabilities.

### Download and package validation
6. Download the selected package to a staging area with size limits and interruption handling.
7. Verify package hash against authenticated/trusted release metadata.
8. Verify package structure, manifest schema, plugin ID, publisher identity/signature and version consistency.
9. Verify host API and Android compatibility.
10. Validate every declared capability against the host's supported capability catalogue.
11. Reject path traversal, duplicate/ambiguous manifest entries, malformed archives, unexpected executable payloads and undeclared privileged resources.
12. Show publisher/trust status, release notes, compatibility and permission/capability changes to the user.

### Approval and activation
13. Obtain explicit user approval before installing a new plugin or applying an update. Permission increases or publisher-identity changes require renewed, clear approval.
14. Install into a versioned staging location; do not overwrite the active plugin in place.
15. Validate staged files and prepare any declared data migration.
16. Stop the old plugin cleanly and release its resources.
17. Activate the new version atomically where the storage/runtime model permits.
18. Verify startup, host API negotiation, permission grants and health checks.
19. If activation or migration fails, restore the previous known-good version and preserve recoverable plugin data.
20. Report the final active version and any migration/recovery outcome.

Plugin updates must not require a browser APK rebuild when the existing host API is compatible. If the plugin requires a newer host API, block the update or explain the required browser version; do not force an incompatible install.

## 6. Plugin identity, permissions and runtime limits

- Plugin IDs must be stable and unique within the installation.
- Publisher identity must be explicit and cryptographically verifiable where the chosen package format supports it.
- Trust decisions must distinguish trusted, unknown, revoked and invalid publishers.
- Permissions are capability-based and granted by the host, not self-authorized by plugin code.
- Permission changes are surfaced before update activation.
- Plugins receive only the data and operations exposed by the documented host API.
- Privileged browser chrome, address bar, navigation controls and update/install UI remain browser-owned.
- Do not describe plugins as sandboxed unless the selected runtime enforces isolation and tests demonstrate it. Document the actual process boundary and residual risks.
- Plugin storage is namespaced by plugin identity and governed by explicit migration/deletion rules.

## 7. Rollback, recovery and failure handling

### Browser APK
Android controls APK installation and rollback possibilities. SYNTAX should not promise automatic downgrade or guaranteed rollback. A failed update handoff must leave the currently installed version and user data intact. Provide clear recovery instructions and preserve diagnostics without secrets.

### Plugins
Keep the currently active plugin version until the candidate is validated and ready. Use versioned directories or an equivalent atomic activation model. Retain at least one known-good version until the new version passes activation checks, subject to storage constraints and a documented retention policy. Do not roll back across an incompatible or destructive data migration without a compatible reverse/backup strategy.

### Common failure cases
- Network loss, timeout or interrupted download.
- Missing, malformed or ambiguous release metadata.
- Checksum mismatch or invalid publisher signature.
- Wrong APK package ID or signing certificate.
- Plugin manifest/package mismatch.
- Unsupported host API or Android version.
- Newly requested capabilities or changed publisher.
- Insufficient storage.
- User cancellation or Android installer rejection.
- Plugin startup crash or migration failure.
- Corrupt staging/active package.

For every failure, show a useful reason, avoid exposing secrets, clean only temporary artifacts and preserve the last known-good installed state.

## 8. Data and storage policy

- Keep downloaded candidates in a private staging area until verified.
- Use unique filenames and avoid trusting remote filenames as filesystem paths.
- Apply quotas and clean expired partial downloads safely.
- Keep plugin data separate from package files and namespaced by stable plugin ID.
- Define plugin migration contracts before allowing schema changes.
- Make uninstall data retention/deletion explicit to the user.
- Never delete browser data or plugin data merely to make an update succeed.

## 9. Observability and audit trail

Record secret-free events for:
- Release source and candidate version.
- Download start/completion/cancellation and byte counts.
- Hash and signature verification outcomes.
- Compatibility and permission review outcomes.
- User approval/cancellation.
- Android installer handoff and observed result.
- Plugin activation, health check, rollback and migration result.

Do not log keystore contents, passwords, tokens, private keys, private user data or full sensitive URLs. Reports must distinguish discovered, downloaded, verified, handed off, installed and post-install verified states.

## 10. Required tests before implementation is accepted

### Shared acquisition
- Valid release metadata and malformed metadata.
- Missing asset, unexpected asset and oversized asset.
- Interrupted download, retry and cleanup.
- Hash match and hash mismatch.
- Untrusted redirect/source and invalid metadata origin.

### Browser APK
- Correct package ID and expected signer.
- Wrong package ID and wrong signer.
- Corrupt APK and checksum mismatch.
- Older version/downgrade candidate.
- Android installer accepted, cancelled and rejected.
- App update preserves expected user data.
- Post-install version verification.
- Insufficient storage and interrupted download.

### Plugins
- Valid package and invalid archive.
- Manifest missing fields, duplicate IDs and malformed versions.
- Publisher signature valid, invalid, unknown and revoked.
- Hash mismatch and package/manifest identity mismatch.
- Compatible and incompatible host API.
- Permission addition, removal and publisher change.
- User cancellation.
- Successful activation and startup failure.
- Migration success, migration failure and rollback.
- One plugin failure does not disable unrelated plugins or crash the browser.
- Uninstall and explicit data-retention/deletion behaviour.

Tests must run against the exact commit being assessed. Unit tests and simulated installer tests do not replace physical-device acceptance.

## 11. Implementation gates

- [ ] Signing/key custody design reviewed.
- [ ] Application ID and certificate-continuity policy decided before first release.
- [ ] Release metadata and manifest schemas specified.
- [ ] Shared acquisition/staging service specified.
- [ ] Browser APK verification and Android installer handoff specified.
- [ ] Plugin package, publisher trust and capability model specified.
- [ ] Plugin activation, migration and rollback model specified.
- [ ] Failure cases and test matrix agreed.
- [ ] Android platform limitations documented.
- [ ] Architecture reviewed before implementation begins.

**Current state:** Specification only. No updater, downloader, installer, plugin runtime or rollback mechanism is implemented by this document. No APK has been downloaded, installed or signed.


---

## Goal 0 scope clarification — 25 December 2026

Goal 0 implements only the browser APK update path: GitHub official release/controlled-manifest discovery, compatible candidate selection, private download, integrity and package/signing identity verification, and Android installer handoff with explicit user confirmation. This is the minimum update capability required for the first installable core app.

Plugin discovery, publisher-key trust, ZIP package admission, capability consent, plugin installation/update, plugin rollback and plugin data migration remain later plugin-platform work. Their design is preserved in the architecture and contract documents but is not a Goal 0 implementation prerequisite.

The Android development identities have passed read-only verification (run `51682328730`); no APK was signed by that verification. Production release signing and plugin publisher trust remain separate and approval-gated.

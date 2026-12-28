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

- The installed application ID is permanently `com.pearemichael.syntax`; do not change it for updates.
- Every normal update must satisfy Android's package and signer compatibility rules.
- Reuse the exact original permanent SYNTAX signing identity documented in `SIGNING_AND_KEY_CUSTODY.md`; do not create or substitute a separate development or production key.
- Never use the EXTENZA key or a plugin publisher key to sign the browser APK.
- Any signing-key rotation/recovery strategy must be separately assessed against the supported Android versions and existing installations.
- This specification does not authorise a one-off/manual signing or publication. The approved automatic publisher may sign only after its source is integrated to `main` through the separately approved process and every validation gate passes.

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
- [x] Installed application ID and permanent certificate-continuity policy are fixed; preserve both for every update.
- [ ] Release metadata and manifest schemas specified.
- [ ] Shared acquisition/staging service specified.
- [ ] Browser APK verification and Android installer handoff specified.
- [ ] Plugin package, publisher trust and capability model specified.
- [ ] Plugin activation, migration and rollback model specified.
- [ ] Failure cases and test matrix agreed.
- [ ] Android platform limitations documented.
- [ ] Architecture reviewed before implementation begins.

**Current state:** This section records the original design requirements. The Android updater, downloader, verification and installer hand-off implementation is tracked in Milestone 1 below; the plugin runtime and plugin rollback remain separate work. This specification does not authorise a one-off signed build or release.
## 12. Automated APK release pipeline

The coordinated implementation is `.github/workflows/syntax-auto-release.yml`.

- It runs automatically on pushes to `main` that change Android application source or build inputs. It has no per-release manual dispatch input.
- JVM unit tests run before signing credentials are made available.
- A release is attempted only when the app's `versionCode` is strictly greater than the version in the latest published, correctly signed manifest. A same-version plugin or application change runs tests but does not publish an APK.
- Before advancing, CI verifies the latest release tag/manifest relationship, the updater manifest signature, and the SHA-256 of the already-published APK.
- For a new version, CI verifies the existing Android keystore certificate fingerprint and confirms the updater private key matches the public key pinned in the app. It does not create, rotate or replace either key.
- CI assembles the signed APK, verifies package/version/alignment/signing certificate and checksum, creates and verifies the signed update manifest, then publishes the APK, manifest and evidence together in one GitHub Release.
- The release tag must point to the exact source commit. CI downloads the published assets again and compares their SHA-256 values with the build outputs.
- The normal update cycle uses this single automatic publisher. The superseded separately dispatched bundle and publication workflows have been removed from this integration branch; no manual release fallback is part of the supported release architecture.
- Android still controls installation. The app can discover and stage the update, but Android may require the user to confirm installation.

**Activation prerequisites:** this workflow must be merged to `main` alongside the Android application/build source. The `syntax-production-release` Environment must have a trusted required reviewer, Prevent self-review enabled, administrator bypass disabled, deployment branches restricted to `main`, and environment variable `SYNTAX_RELEASE_APPROVAL_GATE_CONFIRMED=true`; the publisher fails closed before checkout/signing if the variable is absent. The existing GitHub Actions secrets must be present and valid: `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64`, `SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD`, `SYNTAX_DEV_ANDROID_KEY_ALIAS`, `SYNTAX_DEV_ANDROID_KEY_PASSWORD`, and either `SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64` or the documented legacy `SYNTAX_UPDATE_PRIVATE_KEY`. Missing or mismatched credentials cause a fail-closed run; CI never creates replacement keys.

**Evidence status:** workflow implementation is committed on the automation branch, but it has not yet run on `main`. The default branch currently does not contain the Android Gradle application source tree, so a successful APK build/publication cannot be claimed until the source integration lands and the first automatic run completes.


---

## 10. Canonical automated release and in-app update baseline (28 December 2026)

The normal release path is automatic. After an approved app change, increment both `versionCode` and `versionName` in `app/build.gradle`, then merge to `main`. The push to `main` starts `.github/workflows/syntax-auto-release.yml`. It runs JVM tests before signing, validates the existing Android signing certificate, builds the release APK, verifies package/version/alignment/signature/checksum, signs the update manifest with the private key matching the public key pinned in the app, publishes the APK + signed manifest + evidence together, then downloads the published assets and verifies their checksums. A source change without a higher version code runs tests but does not publish a duplicate release.

Do not manually dispatch the automatic release workflow for ordinary releases. The separate manual bundle/publication workflows have been retired and removed from this integration branch; there is no manual release fallback.

### Production publisher approval protection

The automatic publisher release job is restricted in source to a direct push event on refs/heads/main in PeareMichael/Syntax; pull-request, feature-branch, fork and manually dispatched runs cannot enter that job. The job also declares the GitHub Environment syntax-production-release. **Repository-owner configuration is mandatory and is enforced twice:** (1) in GitHub repository Settings → Environments → syntax-production-release, add at least one trusted required reviewer, enable Prevent self-review, disable administrator bypass, and restrict deployment branches to main; (2) add environment-level variable `SYNTAX_RELEASE_APPROVAL_GATE_CONFIRMED` with exact value `true`. The publisher's first step checks this variable and fails closed before checkout or any signing-secret use if it is absent or not exactly true. This variable is an owner attestation, not a substitute for the actual required-reviewer rule. Also protect `main` with required pull-request review and required status checks. Do not treat the YAML environment declaration or variable alone as proof that reviewer protection is configured. Verify Environment protection rules in GitHub settings before enabling production automation; if any setting is absent, treat release approval protection as blocked.

**Owner setup checklist:** Settings → Environments → `syntax-production-release` → configure required reviewers, Prevent self-review, administrator-bypass disabled, deployment branch policy limited to `main`, then add environment variable `SYNTAX_RELEASE_APPROVAL_GATE_CONFIRMED=true`. Separately enable branch protection/rulesets for `main` requiring reviewed pull requests and relevant validation checks. Do not set the variable until protection rules have been verified.

The installed app schedules an immediate update check at startup and a network-constrained periodic check every 12 hours. The worker validates the signed manifest, downloads the APK, verifies its digest, package identity and signer continuity, and requires a strict version upgrade before saving it as pending. It then notifies the user that a verified update is ready. Opening the notification enters SYNTAX's installer screen, which revalidates the retained APK before handing it to Android's package installer. The existing in-app **Check for updates** control remains available as a fallback.

**Android security boundary:** an ordinary Android app cannot silently replace its own installed APK. Android requires the system package installer and user confirmation unless the device has privileged device-owner/system installation authority. SYNTAX automates release creation, discovery, verification, download and installer hand-off; the final system installation confirmation remains an Android requirement. Do not claim silent installation.

Never rotate or regenerate either signing key. Keep the pinned public key and CI private key paired. Fail closed on missing credentials, failed tests, invalid signatures, signer mismatches, stale versions or failed release read-back verification. Keep the publisher restricted to `main`; feature branches and pull requests may validate and produce debug artifacts only.


## 13. Milestone 1 — permanent signing identity and zero-touch release administration

The owner has explicitly selected the **Fully Automatic Update System** as the next active milestone. The following requirements are mandatory acceptance criteria:

- Every future SYNTAX APK update must reuse the exact existing Android signing keystore, alias and certificate identity used by the installed SYNTAX baseline. Never generate, rotate, replace or re-alias a key for an ordinary update.
- The automatic publisher uses only the existing protected Actions secrets: `SYNTAX_DEV_ANDROID_KEYSTORE_BASE64`, `SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD`, `SYNTAX_DEV_ANDROID_KEY_ALIAS` and `SYNTAX_DEV_ANDROID_KEY_PASSWORD`. Secret values and private key material must never be logged, committed, exposed in chat or included in artifacts.
- Before signing, CI verifies that the configured alias is a PrivateKeyEntry and its certificate SHA-256 equals the independently recorded SYNTAX Android signer fingerprint. After building, CI independently verifies the APK signer fingerprint. Missing, unreadable, invalid or mismatched key material blocks publication; CI must never generate a replacement key.
- The Android APK signer and update-manifest publisher key are separate identities. Keep the manifest private key paired with the public key pinned in the app; never substitute one key for the other.
- The normal release workflow is push-to-`main` only after the source change has passed the approved integration process. Routine manual workflow dispatch, manual GitHub Release creation, manual APK signing and per-release key handling are not part of the normal update cycle. Pull requests and feature branches must not receive signing secrets or publish releases.
- The single normal publisher (`.github/workflows/syntax-auto-release.yml`) runs JVM unit tests and compiles Android instrumentation test sources before any Android signing credentials are exposed; emulator/device execution is intentionally deferred. The owner performs browser and updater acceptance on the physical phone after an approved compatible update is available. Only a strictly newer version may publish. The workflow validates the latest signed manifest and APK, package/version metadata, APK signer, digest, tag target and all published assets on read-back. Any failed automated gate blocks publication.
- The installed app schedules an immediate network-constrained update check whenever the browser activity resumes, plus a 12-hour network-constrained periodic check. It validates signed metadata and the downloaded APK, rejects stale/downgrade/wrong-signer candidates, and hands the verified APK to Android's package installer. Android may require user confirmation; silent installation is not promised.
- Update discovery requests bypass HTTP caches and send explicit no-cache/no-store request headers so stale release metadata cannot hide a newly published update.

**Bootstrap requirement:** the currently installed v0.2.5 / versionCode 7 baseline contains the manual update dashboard but does not schedule the new background worker. The first upgrade to the updater-enabled v0.2.6 / versionCode 8 build therefore requires the owner to initiate the existing Check for updates → Download and verify update → Android installer flow once. After v0.2.6 is installed, its activity-resume and periodic WorkManager checks provide automatic discovery for later releases. Do not claim that v0.2.5 can autonomously discover the first updater-enabled build.

**Installed-baseline identity gate:** the candidate workflow pins certificate fingerprint `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`. Its read-only validation job now downloads the current official SYNTAX release APK and independently verifies its package and signer fingerprint before any signing job can start. This confirms the published baseline artifact, not the bytes installed on the owner's phone; the app also compares every downloaded candidate's signer against the actual installed package at runtime and fails closed on mismatch. Real-device update/install evidence remains an acceptance requirement.

**Approval boundary:** safe source inspection, reversible implementation, documentation and tests may proceed autonomously. This milestone does not authorize merging, signing/publishing the current candidate, creating a release/tag/assets, deployment or installation on the owner's phone. Those remain separately approval-gated.


### Device acceptance boundary (28 December 2026)

Automated CI must not provision or run Android emulators for browser-engine or updater acceptance. It continues to run JVM regression tests and compile Android instrumentation test sources so source-level regressions are caught. Final browser, download, signer-continuity, Android installer hand-off and post-install version checks are deferred to the owner's physical phone after a separately approved compatible update is available. No emulator result is required or may be represented as phone acceptance evidence. Until that phone test is completed, device acceptance remains pending.


## 14. Physical-phone acceptance runbook (owner execution required)

This runbook is the final device acceptance record for Milestone 1. It must be executed on the owner's normal Galaxy A14 installation, not an emulator and not a CI debug artifact. Do not start it until a separately approved, compatible official update is available and its release tag, manifest signature, APK digest, package ID, version and permanent signer continuity have passed automated checks.

### Before installing

- [ ] Confirm the installed SYNTAX app is the expected baseline and record its displayed version name and version code.
- [ ] Confirm the candidate came from the official SYNTAX in-app update flow / official GitHub release, not a CI artifact or third-party mirror.
- [ ] Open Installer & Updates → Security and confirm publisher trust and APK integrity are reported as verified.
- [ ] Confirm the candidate version code is strictly higher than the installed version.
- [ ] Confirm Android's "install unknown apps" permission for SYNTAX is enabled only if Android asks for it; keep the system confirmation visible and user-controlled.

### Browser acceptance after the compatible update

- [ ] Launch SYNTAX and confirm the browser opens without a crash or blank screen.
- [ ] Load a normal HTTPS website and confirm page rendering and navigation.
- [ ] Exercise address/search, reload, new tab, tab switching and back/forward navigation.
- [ ] Confirm downloads use the browser download UI and a normal file can be opened/saved through Android's supported flow.
- [ ] Background and resume the app; confirm the current page and tab session remain usable.
- [ ] Confirm browser controls remain responsive and the black/green interface renders correctly.

### Updater acceptance

- [ ] Open Installer & Updates and run Check for updates. Confirm the app reports the installed version as current when no higher stable release exists.
- [ ] When a newer approved stable release exists, confirm the displayed version and release notes match that release.
- [ ] Start Download and verify update. Confirm progress/completion and that the dashboard reports the package as verified and retained.
- [ ] Open Security and confirm publisher signature, APK digest, package identity and installed-signer continuity are described as verified.
- [ ] Select Install verified update. Confirm Android's own installer appears and displays SYNTAX; review and explicitly approve or cancel in Android.
- [ ] If approved, allow Android to finish and reopen SYNTAX. Confirm the installed version name and version code equal the approved candidate (or are newer).
- [ ] Reopen Installer & Updates and confirm the pending update is cleared after successful installed-version verification.
- [ ] If cancelled, confirm the current app remains installed and the verified candidate remains available for retry.
- [ ] Confirm the next app resume and later periodic network-connected check do not repeatedly offer the already-installed version.

### Stop conditions

Stop and do not approve installation if Android reports an app conflict, package parse/signature problem, unexpected app identity, downgrade, unexpected version, or any mismatch between the release and dashboard. Do not uninstall the existing app to work around a signer or package failure. Preserve the currently installed app and report the exact displayed error.

### Evidence to record

Record the phone model and Android version, installed version before and after, official release tag, whether browser checks passed, whether the update download and verification passed, whether Android installer hand-off occurred, whether installation was approved or cancelled, and the final installed version. Do not capture or share signing credentials, private keys, tokens or other secrets. A cancelled installation is a valid hand-off test but does not complete installed-version acceptance.

**Acceptance state:** pending owner execution on the physical phone. CI source compilation, JVM tests, static checks and debug APK creation are supporting evidence only; none of them marks these device checks complete.

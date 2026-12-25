# SYNTAX Browser and Plugin Update Flow

**Date:** 2026-12-24  
**Status:** Security/UX design; no APK signing, release or deployment performed  
**Scope:** Goal 1 browser update and Goal 2 independent plugin updates

## 1. Browser update discovery

- Stable channel only for the first implementation.
- Query GitHub Releases metadata for the configured SYNTAX repository and stable release tags.
- Treat repository, tag, release title, asset name, asset size and checksum text as untrusted discovery metadata.
- No GitHub personal access token or other user credential is required for a public release lookup.
- Check on app launch and at most once per 24 hours in the background when network is available; also provide a manual Check now action.
- Store the last check time/result locally. No telemetry or browsing data is sent.
- Do not download or install automatically. Show installed version, available version, release notes and compatibility result; user taps Download.

## 2. Browser update download and verification

Download the exact APK asset to app-private temporary storage. Do not write to shared storage or open the installer until checks pass.

Checks:
1. HTTPS transfer completed; enforce connection and read timeouts.
2. Enforce a bounded APK download size and available-storage check.
3. Compute SHA-256 locally; compare with release metadata to detect transport corruption. The GitHub checksum alone is not an authentication anchor.
4. Inspect APK package metadata without installing.
5. Require exact application ID `com.pearemichael.syntax`.
6. Require candidate versionCode greater than the installed versionCode; reject same-version/different-digest and downgrade.
7. Verify APK signing certificate continuity against the currently installed package's accepted signer/history using Android package-signature verification. Do not trust a signer fingerprint supplied only by GitHub metadata.
8. Require minSdk/ABI/device compatibility and sufficient free storage.
9. Re-check package identity/signature immediately before installer handoff.
10. Delete the temporary APK after cancellation, verification failure or completed installer outcome unless retained for a clearly labelled diagnostic reason.

A SHA-256 match proves bytes match the downloaded metadata, not that the publisher is authentic. APK signature continuity and Android's package installer are the authority for updates to an already-installed app.

## 3. Android installer handoff

- Use Android's supported PackageInstaller/session or ACTION_VIEW installation handoff as appropriate for the selected Android version.
- The user must see and confirm Android's installation UI.
- Handle `STATUS_PENDING_USER_ACTION`, success, cancellation, storage failure, package conflict and signature mismatch explicitly.
- Never claim silent installation, bypass package confirmation, request device-owner privileges or use root.
- If the OS refuses the update, keep the current installed version intact and report a stable error code.
- No automatic rollback or downgrade. Recovery is a separate user-confirmed operation.

## 4. Plugin update discovery

Each plugin has an independent plugin ID, version, package inventory and release stream. The initial source monorepo uses plugin-specific tag prefixes:
- `universal-diagnostics-vX.Y.Z`
- `sandbox-self-test-vX.Y.Z`

The host filters release metadata by the plugin ID and configured channel. It must not interpret the repository's latest release as the latest version of every plugin.

Stable plugin update flow:
1. Check available version and host API compatibility.
2. Show plugin name/ID, installed/available version, publisher/trust state, requested capability changes and release notes.
3. User taps Update.
4. Download to quarantine and validate ZIP structure before extraction.
5. Verify manifest schema, exact inventory, per-entry size/hash, publisher statement JCS digests, Ed25519 signature, key trust/rotation/revocation and anti-rollback state.
6. Compare capability declarations with the installed plugin. New or expanded permissions require a new explicit user grant; update cannot silently acquire them.
7. Stop the plugin runtime and close the isolated session before replacing files.
8. Stage the new version, atomically switch the installed package record, start only after all checks pass, and preserve the prior known-good package for explicit recovery.
9. On failure, restore the prior package state without lowering the anti-rollback high-water mark. Record recovery outcome and preserve plugin data.

Plugin updates do not require a browser APK rebuild when the plugin's declared host API range is compatible.

## 5. Update UX and user control

- Automatic checks are read-only. They never silently download, install, grant permissions or mutate data.
- Downloads, installs and plugin updates start only after the user taps the corresponding action.
- Show progress, pause/resume where supported, cancellation, file size, verification stage and result.
- Do not expose arbitrary filesystem paths. Browser downloads use the host's safe download manager; package staging stays in private app storage.
- Provide a clear update history and current installed version.
- Unknown publishers are labelled. Invalid signatures, identity conflicts, revoked keys and anti-rollback failures are hard blocks.
- The user can defer an update; repeated prompts are rate-limited.

## 6. Recovery and atomicity

- Never overwrite the currently working browser APK; Android's installer handles the package replacement transaction.
- For plugins, stage and verify a complete candidate before swapping active package state.
- Keep prior known-good plugin package bytes in private storage only for a bounded recovery window and storage quota.
- Preserve plugin private data across compatible updates. Data-schema migrations are versioned, bounded and reversible or backed up before mutation.
- On failed migration/start, restore prior package and data snapshot where safe; otherwise disable plugin and request explicit recovery.
- Do not silently delete user data or lower version high-water marks.

## 7. Acceptance tests

- [ ] Automatic launch/24-hour checks and manual check; no credential or telemetry requirement.
- [ ] Missing release, rate limit, offline, timeout, interrupted download and malformed metadata.
- [ ] APK wrong application ID, wrong signer, same version/different digest, downgrade, unsupported minSdk/ABI and insufficient storage all reject.
- [ ] Correct APK reaches Android installer UI and requires user confirmation.
- [ ] Installer cancellation/failure leaves current browser usable.
- [ ] Plugin release discovery is per plugin ID/tag stream.
- [ ] Plugin ZIP path/duplicate/CRC/size/ratio/inventory/publisher/signature/trust/revocation/API/rollback checks reject as expected.
- [ ] New capability request triggers separate consent; existing grants are not silently expanded.
- [ ] Plugin update is independent of browser APK update.
- [ ] Failed plugin update or migration restores the last known-good package state without lowering anti-rollback state.
- [ ] Physical-device tests cover actual Android installer behavior and installed signer continuity.

## 8. Explicit boundaries

This is a design record. No APK was signed, built, downloaded, published or installed. No key was created or changed. No GitHub release, deployment, paid service or destructive operation occurred. Signing and publishing require separate explicit approval.


---

## Goal 0 scope clarification — 25 December 2026

Goal 0 implements only the **browser APK** portion of this design: GitHub release/manifest discovery, compatible version selection, private download, integrity and package/signing identity verification, then Android installer handoff with explicit user confirmation. The exact updater architecture should be kept small and testable.

The plugin update flow, publisher-key trust store, plugin package quarantine/extraction, plugin capability consent and plugin rollback are later plugin-platform work. Their design is preserved here but they are not Goal 0 implementation prerequisites. The existing browser APK signing identity and plugin publisher identity remain separate.

No part of this document authorizes a build, signing operation, release, publication or deployment.

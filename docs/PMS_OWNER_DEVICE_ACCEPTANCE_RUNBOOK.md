# SYNTAX — PMS Owner-Device Acceptance Runbook

**Status:** Prepared; not executed.  
**Date:** 29 December 2026  
**Related records:** [PMS End-to-End Acceptance](PMS_END_TO_END_ACCEPTANCE.md), [Master Roadmap](MASTER_ROADMAP.md), [Issue #37](https://github.com/PeareMichael/Syntax/issues/37), [Secure Plugin Update Issue #25](https://github.com/PeareMichael/Syntax/issues/25).

This is a controlled acceptance procedure, not permission to install, enroll trust, sign, update, roll back or uninstall anything. Obtain the owner's explicit approval for the exact device action and candidate before execution. Prefer a disposable test device or isolated test profile; do not use a primary device for destructive recovery tests.

## 1. Preconditions and identity record

Before touching the device, record and independently verify:

- SYNTAX APK release tag, source commit, package name, version code/name and APK SHA-256.
- APK signing-certificate SHA-256 fingerprint and continuity with the currently installed trusted baseline.
- Device model, Android version/API, available storage and current SYNTAX installed version.
- Backup of browser data and PMS metadata, with a verified restore path.
- Plugin package ID/version, package SHA-256/size, manifest identity, publisher ID, key ID and Ed25519 public-key fingerprint.
- Independent publisher source used to verify the key fingerprint; never use the key embedded in the plugin package as its own trust proof.
- Exact host API and capability catalogue versions.
- Owner approval for each separately gated signing, publisher-trust, installation, update, rollback or uninstall action.

Do not proceed if any identity, digest, signature, compatibility, consent or backup evidence is missing or mismatched.

## 2. Initial package review and disabled installation

1. Launch the approved SYNTAX build and open Plugin Management.
2. Import the exact approved test plugin package.
3. Confirm bounded staging and preflight complete without warnings or identity mismatch.
4. Compare the publisher key fingerprint shown by SYNTAX with the independently obtained publisher fingerprint.
5. Only after explicit owner approval, enroll the exact publisher key. Record the fingerprint and key ID; do not export or disclose private keys.
6. Review the exact package identity, requested capabilities, publisher and package digest.
7. Record explicit package consent for this exact version and digest.
8. Use the separate **Install disabled** confirmation.
9. Verify the record is `INSTALLED_DISABLED`, package bytes are in app-private storage, and no plugin runtime starts.
10. Verify every capability remains denied by default.

**Pass:** exact package and publisher identity are verified; install completes disabled; no plugin code executes and no capability is granted automatically.

## 3. Enablement, capability grants and one-shot Run


### Runtime provider capability precondition

Before attempting **Run once**, inspect the active Android WebView JavaScriptSandbox provider and confirm all mandatory features are available: isolate heap limit, isolate termination, message ports and promise return. Record the provider package/version and the feature result.

- If any mandatory feature is unavailable, SYNTAX must reject runtime startup and leave no active runtime. Record the scenario as **blocked by provider capability**, not as a successful plugin execution.
- Upstream Chromium added native JavaScript Sandbox message-port messaging on 9 October 2025 ([implementation change](https://chromium.googlesource.com/chromium/src/+/af2856ab41d8ac5994e78eedcbe2bbc710da440a)). The CI providers previously inspected (WebView `124.0.6367.219` and `133.0.6943.137`) predate that change. Google's official release notes list WebView v160 rolling out from 9 December 2026 ([release notes](https://support.google.com/product-documentation/answer/14343500?hl=en)); it is a candidate for a disposable emulator test, not a pre-approved or proven provider. Do not assume a version is suitable from its version number alone; confirm the actual `JS_FEATURE_MESSAGE_PORTS` probe on the exact device/provider.
- Do not bypass the feature gate, remove a required feature, substitute an unauthenticated bridge or grant a capability to work around provider limitations.
- Update WebView only through a trusted official device update channel, re-check the provider version and all mandatory features, then repeat the approved test. If the device cannot provide the required features, stop and retain the evidence.


1. Enable the installed plugin only after the owner reviews its declared capability list.
2. Grant only the individual capabilities required for the planned test, one at a time.
3. Verify each grant is recorded against the exact plugin ID and capability.
4. Open plugin details and use the separate **Run once** confirmation.
5. Verify the actual plugin entrypoint starts in the isolated AndroidX runtime.
6. Verify expected host operations are handled by the host broker and host-owned UI; record the observed result.
7. Verify a second Run requires a new explicit confirmation.
8. Leave Plugin Management or use the stop/disable control and verify the runtime closes.

**Pass:** no execution without fresh one-shot approval; no operation without a current explicit grant; stop closes the session and runtime.

## 4. Revocation and disable

1. With the plugin running, explicitly deny or revoke one granted capability.
2. Verify the denial is persisted before the active runtime is stopped.
3. Verify in-flight host operations are cancelled or rejected and the plugin cannot continue using the revoked capability.
4. Disable the plugin and verify it remains disabled after reopening Plugin Management.
5. Verify no automatic restart occurs when the screen or app is reopened.

**Pass:** revocation/disable fences new starts, closes the broker session and stops active code.

## 5. Disabled-only update and explicit rollback

Only execute after separate owner approval and after a verified backup.

1. Confirm the installed plugin is disabled.
2. Select a strictly newer package with the same plugin ID, package name and independently verified publisher identity.
3. Verify the candidate archive, manifest, inventory, digest, signature, host API and requested capabilities.
4. Record fresh consent bound to the exact candidate version and digest.
5. Use the separate **Update disabled** confirmation.
6. Verify the new version is installed as `INSTALLED_DISABLED`.
7. Verify all prior capability decisions are cleared; do not assume a shared capability ID retains its old grant.
8. Verify the previous package remains retained and its digest is unchanged.
9. After separate approval, request explicit rollback.
10. Verify the previous package's digest, signature and current publisher trust are rechecked; verify rollback restores it as `INSTALLED_DISABLED`.
11. Verify capability grants are not restored and must be granted again.

**Pass:** no update while enabled; no execution during update; previous immutable package retained; prior grants cleared; rollback requires explicit confirmation and current trust verification.

## 6. Uninstall

Only execute after separate owner approval and backup confirmation.

1. Request uninstall through Plugin Management.
2. Verify the runtime is stopped before package or metadata removal.
3. Verify all current and retained package files are checked against their recorded digest and size before deletion.
4. Verify any tampered or ambiguous package causes cleanup to stop safely and leaves a disabled recoverable record.
5. On successful uninstall, verify current and retained package bytes, exact consent records, capability decisions and PMS metadata are removed.
6. Reopen Plugin Management and verify no plugin record or runtime remains.

**Pass:** stop-first removal; no unverified package bytes are deleted; successful cleanup removes the complete plugin record and associated package history.

## 7. Startup and interruption recovery

Use only a disposable test profile and only after explicit approval to run interruption scenarios.

- Interrupt a staged review before consent; restart and verify staged evidence is preserved and the review awaits consent.
- Interrupt after consent persistence but before journal advancement; restart and verify exact consent is revalidated without inventing new consent.
- Interrupt an install transaction; restart and verify only exact digest-bound `INSTALLED_DISABLED` state is reconciled.
- Interrupt each update journal phase; restart and verify incomplete updates restore the prior disabled version, preserve evidence on failure and never auto-rollback a completed update.
- Verify startup recovery never enrolls trust, grants capabilities, admits a package, installs a package or executes plugin code.
- Verify corrupt, linked, mismatched or ambiguous journals fail closed and retain evidence for safe review.

Do not deliberately corrupt production data or simulate crashes on the owner's primary device.

## 8. Evidence to retain

For each scenario, record:

- Device/build identity, release tag, source SHA, APK SHA-256 and signer fingerprint.
- Plugin ID/version, archive SHA-256/size, publisher/key ID and public-key fingerprint.
- Exact user action and confirmation shown.
- State before and after, including package state, journal state, capability decisions and runtime status.
- Timestamped result, screenshots of non-sensitive UI state, relevant redacted logcat excerpts and any error code.
- Recovery result and whether any staged or retained bytes remain.
- Clear classification: passed, failed, blocked, skipped or not run.

Never store passwords, private signing keys, authentication tokens or unrelated personal/browsing data in the evidence record.

## 9. Stop conditions

Stop immediately and preserve evidence if:

- APK signer, package identity, release version, plugin digest, manifest or publisher fingerprint differs from the approved record.
- The publisher key cannot be independently verified.
- The app executes code before explicit Run, starts without fresh approval, or accesses an ungranted capability.
- Disable, revoke, update, rollback or uninstall leaves a runtime active unexpectedly.
- Any journal or package mismatch is ambiguous, or recovery proposes deleting unverified bytes.
- The device reports an unexpected state, data loss, install failure or signature conflict.

Do not work around a failed check by disabling verification, reusing an old grant, manually editing private stores or replacing the signing identity.

**Acceptance status:** This runbook is prepared only. No owner-device test, real publisher enrollment, production signing, package installation, update, rollback or uninstall is claimed.

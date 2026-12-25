# SYNTAX Goal 0 — Galaxy A14 physical-device acceptance

Date updated: 25 December 2026
Target device: Samsung Galaxy A14 4G, Android 15 / API 35
Test route: install and operate on the physical phone. No Termux or emulator testing is required for this checklist.

## Candidate under test

- Source commit: `c1e3fc599782935001e2746dfa34be3be489a615`
- Package: `com.pearemichael.syntax`
- Version: `1 (0.1.0-foundation)`
- Personal-use signed validation APK SHA-256: `a6c02c05ad4504784155cde34a2668c1ad6bfeea249adac30839a8c7db79fe8f`
- Existing Android signing certificate SHA-256: `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`
- Artifact classification: signed personal-use **validation build** for physical smoke checks only. It is not Goal 0 acceptance or a final release. Authenticated updater discovery remains disabled because the publisher trust anchor is intentionally unconfigured.

## Physical-device smoke checks

Record each result as PASS, FAIL, or NOT RUN. Do not infer a pass from CI or source inspection.

- [ ] Install the signed personal-use validation APK using Android's normal package installer.
- [ ] Confirm Android reports the expected package and version.
- [ ] Launch SYNTAX; confirm the main browser screen appears without a crash.
- [ ] Open a normal HTTPS website.
- [ ] Enter a URL and a search phrase in the address bar; confirm correct URL/search resolution.
- [ ] Open a second tab, switch between tabs, and close a tab.
- [ ] Verify back, forward, reload, and home navigation.
- [ ] Save and reopen a bookmark.
- [ ] Open browsing history and confirm a visited page is recorded.
- [ ] Start and inspect a normal file download.
- [ ] Rotate the device and background/foreground the app; confirm the current tab remains usable.
- [ ] Inspect the browser settings screen and confirm no layout clipping or inaccessible controls.
- [ ] Confirm the app remains stable after repeated navigation and tab changes.

## Updater-specific checks — BLOCKED until publisher trust is authorized

The production updater trust anchor is intentionally blank under the user's instruction not to create or configure a publisher key. Update discovery must therefore fail closed. Do not mark the updater as accepted or attempt to install an unauthenticated update.

After the publisher trust-anchor decision is explicitly authorized and a signed release exists, perform these physical-device checks:

- [ ] Verify the official manifest is authenticated and tampered manifests are rejected.
- [ ] Download the release APK and confirm digest, package, version and installed signing certificate checks pass.
- [ ] Confirm the non-exported FileProvider URI is readable by Android's package installer and not exposed to unrelated apps.
- [ ] Exercise Android 15 unknown-app-sources permission settings and return to SYNTAX.
- [ ] Cancel the installer; confirm SYNTAX does not report success and offers retry/discard.
- [ ] Retry and accept the update; confirm Android's confirmation UI is shown.
- [ ] On return, confirm SYNTAX verifies the installed package version before reporting success.
- [ ] Rotate/recreate the activity while the installer is pending; confirm pending state is retained.

## Evidence record

- Device model / Android version:
- Test date:
- APK SHA-256 verified on device:
- Smoke-check results:
- Failures / screenshots / diagnostics:
- Updater checks: NOT RUN — publisher trust anchor not configured.
- Tester confirmation:

**Acceptance rule:** Goal 0 is not complete until all required physical smoke checks pass, authenticated updater lifecycle checks pass after the trust-anchor decision, and the signed personal-use APK is verified. A debug APK, successful CI build, or source review alone is not physical-device acceptance.

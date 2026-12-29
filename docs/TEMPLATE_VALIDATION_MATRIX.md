# SYNTAX — Master Template Validation Matrix

**Date:** 29 December 2026  
**Templates:** `docs/templates/MASTER_UPDATE_TEMPLATE.md`, `docs/templates/MASTER_PLUGIN_TEMPLATE.md`  
**Reference baseline:** `docs/SYNTAX_BASELINE.md`

This matrix checks that the templates capture real SYNTAX requirements and make evidence gaps visible. It is a documentation-structure validation, not retrospective acceptance of the PMS or Diagnostics plugin.

## 1. Browser update template validation

| Template requirement | PMS / browser update evidence | Result |
|---|---|---|
| Exact source, version and artifact identity | Main v0.2.8 source tag target `8414f5e...`; application ID `com.pearemichael.syntax`, versionCode 10 | Covered |
| Build toolchain and compatibility | AGP 9.5.0, Gradle 9.6.0, JDK 17, compile SDK 36, min SDK 26, target SDK 35 | Covered |
| Signing identity continuity | Release workflow verifies the pinned official certificate and checks candidate APK signer | Covered by workflow evidence; owner-device continuity for v0.2.8 not confirmed |
| Test-before-signing | Run #52434686602 validate job runs JVM tests and instrumentation-source compilation before release job | Covered by exact CI evidence |
| APK metadata and digest | Release job validates package, version, alignment, signer and checksum | Covered by exact CI evidence |
| Signed update manifest and read-back | Release job generates/verifies manifest and publishes release assets | Covered by workflow evidence; installed-app discovery/handoff remains to be proven |
| Data preservation and rollback | Existing updater source/tests exist; complete physical update/rollback acceptance not evidenced in this audit | Partial |
| Owner-device installation | v0.2.7 owner-confirmed; no v0.2.8 owner installation evidence found | Not evidenced for v0.2.8 |
| Approval boundaries | Release environment gate and Android installer handoff are documented | Covered; keep separate owner gates |

## 2. Plugin template validation

| Template requirement | PMS / Diagnostics evidence | Result |
|---|---|---|
| Immutable identity and contract pins | Draft host contract, manifest and protocol schemas, capability catalogue are in main | Covered as draft baseline |
| Package inventory and strict archive checks | Main contains strict ZIP inspector/preflight and package tests; PR #47 package builder exercises production strict inspector with ephemeral test keys | Partial: package builder is on draft PR, not main |
| Publisher signature/trust | PMS trust store and signature verifier source in main; PR #47 includes public key metadata and test-only package signing | Partial: no owner-confirmed publisher trust enrollment |
| Install consent and disabled state | Main PMS source includes explicit consent and installed-disabled model | Source/test evidence; full production journey not yet accepted |
| Least-privilege capabilities | Main catalogue has three capabilities, default-deny; Diagnostics asks for only health summary and panel presentation | Covered at declared-scope level |
| Runtime and production composition root | Main has AndroidX runtime, composition root, broker and one-shot Run authorizer | Partial: exact end-to-end plugin execution through production composition root is not proven |
| Android runtime test | PR #47 AndroidX integration test uses actual plugin source but test-only in-memory fixtures and bypasses production admission/Run authorization | Partial; limitation explicit |
| Stop/revoke/update/uninstall/recovery | Main contains lifecycle, permission, update and uninstall source/tests | Partial: full integrated owner-device proof remains |
| Privacy | Diagnostics is a read-only health-summary slice using two existing capabilities | Covered for current minimal scope; not full Diagnostics report |
| Owner acceptance | No owner-device Diagnostics acceptance | Not evidenced |

## 3. Template design checks

- [x] Both templates require exact source SHA and immutable contract/package identities.
- [x] Both templates separate implementation, tests, signing, publication, installation and owner acceptance.
- [x] Both templates distinguish source-only, CI, runtime and physical-device evidence.
- [x] Both templates include security/privacy, compatibility, rollback/recovery and known limitations.
- [x] Plugin template separates publisher trust, install consent, capability grants and fresh one-shot Run.
- [x] Update template separates APK signer identity from update-manifest signing identity and plugin publisher identity.
- [x] Missing evidence is explicitly labelled partial or not evidenced; no retrospective acceptance is implied.

## 4. Required use

Use these templates as the starting point for new work. Existing projects are not automatically compliant merely because a template now exists. Apply the relevant template during each subsequent milestone and record gaps before acceptance.

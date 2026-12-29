# SYNTAX — Evidence-backed Product and Engineering Baseline

**Baseline snapshot:** 29 December 2026  
**Repository:** `PeareMichael/Syntax`  
**Default branch:** `main`  
**Audited main head:** `e7a7a00d40cbb3cb89571caf919d0a42579a3250`  
**Roadmap blob at audit start:** `170d87bf3a4838210c60cae5a20042278cf334e2`  
**Status:** Repository/source/release audit recorded; end-to-end and physical-device acceptance remain separate.

This document records what the repository and linked evidence establish at the snapshot. It does not promote a release baseline, certify full product acceptance, or replace historical records.

## 1. Executive state

SYNTAX is a native Android browser with an in-repository Plugin Management System (PMS), a draft versioned plugin host contract, a JavaScript plugin runtime foundation, and a GitHub-based Android update/release pipeline.

The PMS consolidation was merged through PR #45 at main commit `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb`. The main branch subsequently published SYNTAX v0.2.8. The current main head `e7a7a00...` adds documentation only after that release commit.

This establishes substantial shipped source and release automation. It does **not** prove the complete PMS or plugin lifecycle has passed owner-device acceptance. The Universal Diagnostics implementation remains on a separate draft PR (#47), not in main.

## 2. Repository inventory

At audited main head `e7a7a00d40cbb3cb89571caf919d0a42579a3250`, the recursive Git tree contained 181 tracked files:

| Area | Files | Evidence |
|---|---:|---|
| Production Java under `app/src/main/java` | 70 | Browser, updater, installer and PMS source |
| JVM tests under `app/src/test` | 36 | Browser, update, package, trust, permission, runtime and lifecycle tests |
| Android instrumentation tests under `app/src/androidTest` | 8 | Browser, installer, PMS and plugin runtime-related test sources |
| GitHub Actions workflows | 5 | Android build/tests, release, pipeline validation and development-secret verification |
| Contract fixtures | 18 | Valid/invalid manifests, protocol messages and hostile archive corpus |
| Documentation | 18 | Roadmap, contracts, update/security and development records |
| JSON schemas | 4 | Manifest, protocol, capability catalogue and publisher statement |
| Tools | 5 | Contract/release validation and ZIP/runtime support tools |
| Other build/resources | 17 | Gradle, manifest, resources, wrapper and project configuration |

The repository has a large number of historical branches and open draft PRs. The current main tree, not the newest-looking branch name, is the authoritative production source.

## 3. Android application baseline

Read from `app/build.gradle`, `AndroidManifest.xml`, `MainActivity.java` and Gradle configuration:

- Application ID: `com.pearemichael.syntax`.
- Current source version: `0.2.8`; versionCode `10`.
- Compile SDK: 36; target SDK: 35; minimum SDK: 26.
- Java source/target compatibility: 17.
- Android Gradle Plugin: 9.5.0.
- Gradle Wrapper: 9.6.0; distribution SHA-256 is pinned in wrapper properties.
- Main browser uses Android WebView. Source config enables JavaScript and DOM storage, disables file/content access and mixed content, enables Safe Browsing, disables third-party cookies, and limits navigated schemes to HTTP/HTTPS.
- Browser source includes tabs/session persistence, address/search handling, history, downloads, bookmarks/preferences, site permissions and renderer recovery paths.
- Native installer/update surfaces and a Plugin Management Activity are present in main.
- Dependencies visible in `app/build.gradle`: AndroidX Core 1.15.0, WorkManager 2.10.0, AndroidX JavaScriptEngine 1.1.1, JUnit 4.13.2, AndroidX test runner 1.6.2 and AndroidX test ext JUnit 1.2.1.

### Security/configuration review flags

The main manifest currently declares Internet, network state, fine/coarse location, camera, microphone, package-install request and notifications permissions; camera/microphone features are optional. It also sets `android:usesCleartextTraffic="true"`. These are observed configuration facts, not an assertion that every permission is used on every path. The security baseline must map each permission to a user-visible feature, origin/runtime gate and test. Cleartext policy must be explicitly justified against browser HTTP support and update/plugin transport rules. Do not silently change these settings in a documentation milestone.

The product decision record dated 24 December describes a dark interface with restrained purple accents, while current `MainActivity.java` implements a black/green palette. Treat this as a recorded design-baseline discrepancy requiring reconciliation before a broad visual refresh; do not assume the older text or current code alone settles the owner's latest visual intent.

## 4. Browser and update baseline

The current source contains the native WebView browser and browser update components, including `BrowserUpdateChecker`, `BrowserUpdateManifest`, `BrowserUpdateInstaller`, `SyntaxAutoUpdateWorker`, installer UI and update result handling. `docs/UPDATE_SYSTEM.md` describes a trust-separated design: Android APK identity is anchored in signing-certificate continuity; plugin identity uses a separate publisher trust model.

The GitHub Actions workflow `.github/workflows/syntax-auto-release.yml` is the current main-branch production publisher. It validates the exact pushed source before the release job, checks the existing Android signing identity, builds and verifies the APK, creates/verifies the update manifest, publishes the release, and removes temporary signing material. The release job is protected by the `syntax-production-release` environment and the owner-confirmed environment variable described in the workflow. Do not create a competing normal publisher without an explicit migration plan.

## 5. Release and signing baseline

Repository releases/tags read back at audit time:

| Release | Tag target | Published | Assets |
|---|---|---|---|
| v0.2.8 | `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb` | 29 Dec 2026 | `syntax.apk`, `syntax-update.json`, `release-evidence.txt` |
| v0.2.7 | `80bdb03691b65a603bce09d010f533eeb47c1ced` | 28 Dec 2026 | Same three asset classes |
| v0.2.6 | `60104b4c49e8566fbd9418d6fb218e03ffa29c5f` | 28 Dec 2026 | Same three asset classes |
| v0.2.5 | `6171bad791c6df90028c172905f508e7710b2564` | 28 Dec 2026 | Same three asset classes |

Historical owner decision: v0.2.6 remains the accepted production baseline until explicit promotion; v0.2.7 was reported by the owner as installed successfully on 28 December 2026. v0.2.8 is a published release; no owner-device installation confirmation for v0.2.8 was present in the evidence inspected for this audit. Preserve these distinctions. Do not silently promote v0.2.8 or overwrite the v0.2.6 accepted-baseline record.

The release workflow run `52434686602` on merge commit `8414f5e1cc00b9b6bc3b6f38d3edb638497441fb` completed successfully. Both validate and release jobs passed, including the pinned wrapper check, current published signer verification, JVM unit-test step, instrumentation-source compilation, existing signing-identity verification, signed APK build, APK package/version/alignment/signer/checksum verification, signed update-manifest verification and release publication. The workflow run's successful release is evidence of CI/release pipeline execution, not physical installation or owner acceptance.

The Android certificate fingerprint is public verification metadata recorded in the release workflow and key documentation; private keystore/password material must never be copied into this document, issues, artifacts or chat.

## 6. Plugin contract and PMS baseline

Main contains the following contract identifiers:

- Contract ID: `syntax.plugin-host`; contract version `0.1.0-draft`; status `draft`.
- Protocol: `syntax.plugin/1`.
- Manifest schema: version 1.
- Package format: `syntax-plugin-zip/1`.
- Host API: `1.0.0`.
- Capability catalogue: `1.0.0-draft`.
- Runtime identifier: `syntax-js-sandbox`, version `1`; descriptor status `proposed-unverified`.
- Publisher statement/signature algorithm: Ed25519; descriptor status `proposed-unverified`.

The capability catalogue currently lists `ui.panel.present@1`, `storage.private@1` and `health.summary.read@1`; all default to no grant. It explicitly excludes arbitrary network, filesystem, downloads, tabs, history, cookies, page DOM, clipboard, location, camera, microphone, notifications, shell, native code, background execution and automatic repair.

The main source tree includes PMS acquisition/staging, strict ZIP inspection, manifest/package validation, publisher signature/trust stores, consent, capability grants/revocation, disabled-install records, update/uninstall coordinators and journals, admission review, host operation broker/registry, runtime composition root, AndroidX runtime adapter, resource/feature gates and one-shot Run approval.

This is implementation/source evidence. The contract itself remains draft and identifies owner acceptance, threat review, hostile archive tests, Android runtime/device proof and cross-repository fixture tests as acceptance gates. A unit test, fake adapter or isolated runtime test does not prove production package admission and owner-device operation.

## 7. Universal Diagnostics state

Draft PR #47 (`feature/universal-diagnostics-minimal-plugin`) is open, draft and unmerged at exact head `c8c3c3dea91fafac35de20f879a1de58261a3218`.

Verified exact-head plugin CI:
- Push run #52442098942: success.
- PR run #52442103048: success.
- Six plugin JavaScript tests passed.
- Contract/schema/fixture validation passed.
- Six package-builder tests passed, including actual source packaging and production strict ZIP parser acceptance using ephemeral test-only keys.

Android run #52442103015 on the same exact head failed during clean API 35 emulator boot because the device remained unauthorized/unavailable to ADB. The Gradle/JVM/instrumentation steps were skipped. This is an infrastructure failure, not a code-test failure and not a pass.

The AndroidX integration test executes the actual plugin entrypoint through AndroidX JavaScriptEngine and the host broker using in-memory test fixtures. It bypasses production `PluginRuntimeCompositionRoot`, installed-package admission, publisher trust enrollment and the one-shot Run authorizer. Those production-path gates remain unproven. No real development package signing, publisher trust enrollment, install, merge, release, deployment or owner-device acceptance is claimed for PR #47.

## 8. Current branch and pull-request inventory

At audit time main was `e7a7a00...`. The active Diagnostics branch was `c8c3c3d...`. The repository had 29 open PRs, almost all draft and based on historical branch snapshots.

### Active / retain for deliberate follow-up

- **#47 — Universal Diagnostics:** retain as the active plugin implementation candidate. It is 45 commits ahead and 13 behind main (diverged); do not merge or rebase blindly. Reconcile its single main-source modification and unique plugin/build/test files against the baseline, then rerun exact-head checks.
- **#26 and #27 — toolbar/update visual work:** retain only as historical sources for the previously requested toolbar correction. Their branches are substantially stale/diverged; extract only required, still-approved UI changes after a current-source comparison.
- **#35 — automatic browser update milestone:** retain as an acceptance/reconciliation issue, but refresh its old v0.2.6-era starting assumptions against v0.2.8 and the active publisher workflow.
- **#25 — secure Plugin Update:** retain as a feature/acceptance checklist. PMS update coordinator, journal, UI and startup recovery work was merged via #45; re-audit the actual end-to-end implementation before building anything new.
- **#11 — Device 2 plugin-foundation handoff:** retain as historical cross-repository evidence. The old host-absence statements are superseded by main's PMS/runtime foundation; the external V0.6/V0.7 package is still not a production installable SYNTAX plugin. Reconcile its current contract and evidence before reuse.
- **#37 — authoritative execution issue:** use the updated sequence and acceptance criteria in this issue; keep it aligned with this roadmap and baseline.

### Stale/overlapping component PRs — do not merge directly

- **#40 and #41:** old PMS empty-manager and publisher-trust component branches. Both are 159 commits behind main and diverged. Their changed files overlap the PMS Activity/repository/trust code consolidated and merged through #45. Treat as reference only; inspect any unique patch before deciding whether it is already present or should be ported.
- **#23 and #24:** old package preflight and permission-gate slices. Their work was consolidated through the #39–#45 sequence and merged in #45. No direct merge; only recover a demonstrably missing regression or defect fix.
- **#22:** older PMS integration branch; substantially superseded by #45.
- **#21 and #20:** planning/contract reconciliation snapshots; preserve as historical records, but use current main contract and this baseline as authority.
- **#31, #30 and #29:** old two-device/release-planning branches with unrelated or stale bases. Current main contains the active automatic release workflow and integrated PMS. Retain unique findings as references; do not merge whole branches.

### Historical drafts — archive by disposition, not by deletion

- **#19, #17, #16, #15:** old installer, theme and browser UI milestones. Current main includes installer/update surfaces and current browser UI source. Do not reintroduce older whole-branch snapshots; use as provenance for unresolved acceptance items only.
- **#14, #13, #7, #6, #5, #3, #2:** old release, update-signing and CI experiments. Current workflows supersede many earlier approaches; compare before reusing any detail.
- **#10, #9, #8, #4, #1:** historical consolidation, foundation and operating-rule drafts. Preserve records; current main and the current standards govern.

No PR is closed or merged by this audit. A stale PR is not a licence to delete its branch or discard useful evidence.

## 9. Open non-PR issues and dispositions

- **#37:** authoritative active milestone/execution record; must reflect Baseline and Master Standards as the next milestone and the revised remaining sequence.
- **#35:** automatic browser update acceptance issue; update the old baseline assumptions and reconcile acceptance items against v0.2.8 and current updater/release workflow.
- **#25:** secure Plugin Update issue; revalidate merged PMS update backend/UI/recovery against its acceptance list and identify only actual remaining gaps.
- **#18:** SYNTAX 0.2.3 development queue is historical and superseded by current main, releases and roadmap; preserve as provenance, do not treat as the current active milestone.
- **#11:** cross-device plugin handoff remains historical reference; current host state must be sent back only after the baseline and contract mapping are verified.

## 10. Evidence gaps and risks

1. No verified owner-device acceptance for v0.2.8 in the inspected evidence.
2. No full production PMS journey proven from real signed package acquisition through trust, consent, installed-disabled state, permission grants, fresh Run, Android runtime, stop/revoke, update/uninstall and restart recovery on a physical owner device.
3. Universal Diagnostics production admission/trust/one-shot Run integration is unproven; exact-head Android CI failed before build/test execution due to emulator/ADB setup.
4. Plugin contract/runtime descriptor is still draft/proposed-unverified; contract acceptance and threat review remain open.
5. Current manifest permissions and cleartext policy need a permission-to-feature/security review; no config changes are made by this baseline.
6. Product design records conflict on purple versus black/green visual baseline.
7. Historical PRs/branches are numerous and many are heavily diverged; file-level reconciliation is required before any cherry-pick/merge.
8. The exact baseline of any separate plugin repository must be re-fetched before integration; do not treat prior handoff snapshots as current.
9. The v0.2.6 accepted-baseline record and v0.2.7 owner installation report must be preserved; v0.2.8 is published, not owner-device accepted.

## 11. Baseline promotion rules

- Keep v0.2.6 as the historically accepted production baseline unless the owner explicitly promotes another version.
- Keep v0.2.7 labelled owner-installation-confirmed per the 28 December report.
- Keep v0.2.8 labelled published and CI-verified; do not call it owner-device accepted.
- Keep host contract `0.1.0-draft`, API `1.0.0`, capability catalogue `1.0.0-draft` and runtime `proposed-unverified` until their formal gates pass.
- Main source head and released source tag are separate identifiers. The audited main head includes documentation changes after the v0.2.8 release source commit.
- Any future baseline change must state old/new values, compatibility impact, migration, exact commit/artifact and acceptance evidence.

## 12. Next action

Use `docs/MASTER_STANDARDS.md`, `docs/templates/MASTER_UPDATE_TEMPLATE.md` and `docs/templates/MASTER_PLUGIN_TEMPLATE.md` for all new work. Use `docs/SYNTAX_REMAINING_ROADMAP.md` for the reordered dependency sequence. This baseline is a snapshot; refresh it before any later release, contract promotion or major integration.

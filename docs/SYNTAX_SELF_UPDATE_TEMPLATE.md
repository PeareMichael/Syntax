# SYNTAX Self-Update Template

**Status:** DRAFT — source contract audited; no candidate build, signed artifact, published release or physical-device update has been accepted.
**Baseline:** SYNTAX 0.2.4 installed on the owner's physical device (owner-reported).
**Current preparation candidate:** 0.2.5 / versionCode 7 / tag `v0.2.5`.
**Owner:** Device 1 — `PeareMichael/Syntax`.

## 1. Purpose and separation

This template standardises how future SYNTAX Android app updates are prepared so the updater already present in SYNTAX can discover them. It does not rebuild the existing updater or Plugin Management System. App updates are separate from plugin package installation.

The installed 0.2.4 version is the starting baseline, not the next update candidate. The workflow declares `INSTALLED_BASELINE_VERSION_CODE=6`; the secret-free validator requires the candidate versionCode to be strictly greater than that declared baseline. For every future update, advance the baseline to the version currently installed before selecting the next candidate.

## 2. Contract read from the installed updater source

The updater currently:
- Requests `https://api.github.com/repos/PeareMichael/Syntax/releases/latest`.
- Requires a release asset named exactly `syntax-update.json`.
- Verifies the manifest using the RSA public key pinned in the Android app resource `browser_update_public_key`.
- Accepts only the documented manifest fields: `packageName`, `versionCode`, `versionName`, `apkUrl`, `sha256`, `signature`.
- Requires package `com.pearemichael.syntax`, a strictly newer versionCode, a valid versionName, a 64-character SHA-256 digest and an APK URL under the official repository's GitHub release-download path.
- Verifies the RSA-SHA256 signature over the UTF-8 canonical payload: packageName, versionCode, versionName, apkUrl and lowercase sha256, separated by single newlines with no trailing newline.
- Downloads and checks the APK digest, package/version metadata and installed Android signer compatibility before presenting Android's user-confirmed package installer.
- Does not silently install updates.

The release must contain both assets:
- `syntax-update.json`
- The APK asset named exactly `syntax.apk`, matching the installed 0.2.4 updater's redirect allowlist.

## 3. Per-release inputs

For every future update, record and cross-check these values before building:

| Input | Current candidate |
|---|---|
| Application ID | `com.pearemichael.syntax` |
| Installed baseline | `0.2.4 / versionCode 6` |
| Candidate version | `0.2.5 / versionCode 7` |
| Release tag | `v0.2.5` |
| APK asset | `syntax.apk` |
| Manifest asset | `syntax-update.json` |
| Discovery endpoint | GitHub latest release API for PeareMichael/Syntax |
| Android signer | Existing approved SYNTAX certificate only |
| Manifest publisher key | Existing app-pinned key only |

Never reuse a versionCode, publish a candidate that is not newer than the installed baseline, or change the Android signer or updater publisher trust anchor as part of routine release preparation.

## 4. Repeatable preparation checklist

1. Read the installed updater contract and this template at the exact source commit being prepared.
2. Choose a new versionName, strictly increasing versionCode and release tag. Keep the APK asset name exactly `syntax.apk` until the installed updater's allowlist is deliberately migrated.
3. Update Android version metadata and workflow metadata from the same release inputs; check there are no stale version strings.
4. Run source-level and non-signing validation first: package ID, version consistency, manifest schema/canonical payload, asset naming, workflow pinning, release URL and expected artifact pairing.
5. Review the complete diff and exact branch/commit. Do not change the default branch.
6. Obtain separate explicit approval before any APK build or signing workflow. Confirm the existing authorized signing secrets are provisioned without revealing them.
7. On the approved run, verify the existing Android certificate fingerprint, APK package/version, alignment, APK SHA-256 and signed update manifest against the already-pinned public key. Do not generate or rotate keys.
8. Inspect the exact workflow run and artifact. A CI artifact is not a published GitHub Release and is not discoverable by the app.
9. Obtain separate explicit approval before publishing a GitHub Release. Publish the APK and `syntax-update.json` together under the exact tag and filenames.
10. Verify the release appears as the latest release and exposes both expected assets at the URLs signed into the manifest.
11. Obtain the user's physical-device update acceptance. Verify discovery, download, signature/digest checks, Android install prompt, installed version and continuity of app data, settings, browser and plugins.
12. Record exact source commit, workflow run, artifact hashes, release URL, test evidence, owner-reported device outcome and any limitations.

## 5. Required fail-closed checks

- Wrong application ID, reused/lower versionCode, invalid versionName or inconsistent version metadata.
- Missing or duplicate manifest/APK assets; mismatched release tag, filename or manifest URL.
- Missing or invalid updater signing secret; derived public key differs from the existing app-pinned key.
- Invalid manifest signature, unknown manifest fields or malformed canonical payload.
- APK digest mismatch, oversized/corrupt APK, wrong package/version or Android signer mismatch.
- Non-HTTPS, non-official or unexpected release asset URLs.
- Cancelled/failed Android installation must leave the installed version and user data intact.

## 6. Current candidate state — 27 December 2026

- Preparation branch: `device-1/syntax-0.2.5-updater-preparation-2026-12-27`.
- Candidate source commit at initial template preparation: `6f5c17ac877c61458fbcda1d03c2aee63fe0c2c7`.
- The branch prepares versionCode 7 / versionName 0.2.5 and a manual signed validation workflow.
- The workflow is not automatic release publication. It creates a one-day CI artifact containing `syntax.apk`, `syntax-update.json` and `release-evidence.txt`. The upload list must match the generated APK asset and manifest exactly; the metadata validator checks the unique upload step and both artifact paths.
- Signing credentials are step-scoped: Android keystore material is available only to identity verification, and Android keystore password/alias values only to the release build step. The updater private-key secrets are available only to the publisher-key verification step. No signing secrets are placed in job-wide environment variables or exposed to checkout/cache/artifact actions.
- No workflow_dispatch run exists for the recorded candidate commit at the time of this audit.
- The Actions secret values cannot be inspected through repository access; the existing private key's presence and match are not yet proven by a run.
- No 0.2.5 APK build, signed artifact, GitHub Release, updater discovery or physical-device update is evidenced.
- Secret-free metadata validator added at `tools/validate_syntax_update_release_config.py`; CI workflow `.github/workflows/syntax-update-config-validation.yml` runs it independently of signing/build/release.
- Exact-head configuration validation run `52187732821` completed SUCCESS on commit `b9b7805f45c8b375d828a7fe3e341180179a6270`; all 19 checks passed, including package/version/tag/asset/manifest consistency and confirmation that the validation workflow does not build, sign or publish.
- The network redirect allowlist in `BrowserUpdateChecker.isTrustedFinalUrl` permits only the literal `syntax.apk` path on `github.com`, even though the manifest parser accepts broader `.apk` paths. The release workflow and template now use `syntax.apk`, and a regression test explicitly rejects the versioned `syntax-0.2.5.apk` path. This preserves compatibility with the installed 0.2.4 updater without changing production updater code.
- The template remains DRAFT until the complete owner-device flow in section 4 succeeds.

## 7. Approval boundaries

No build/signing, release publication, merge, deployment, key change or physical installation is authorised by this template. Obtain separate explicit approval for each protected action. Never put private key material in source, logs, ChatGPT, issues or workflow inputs.


## 8. Additional non-signing audit — 27 December 2026

- The signed workflow's generated APK is copied to `release-evidence/syntax.apk`; the artifact upload now includes that exact file, `release-evidence/syntax-update.json` and `release-evidence/release-evidence.txt`. The prior stale upload path `syntax-0.2.5.apk` was corrected before any signed workflow was run.
- Signing secrets are step-scoped rather than job-scoped. The Android keystore Base64 secret is exposed only to the identity-verification step; the keystore password/alias values are exposed to identity verification and the release build step only; updater private-key secrets are exposed only to the publisher-key verification step. Checkout, Gradle setup/cache and artifact-upload actions do not receive those secret environment variables.
- The no-secrets metadata validator now checks the unique artifact upload step, exact APK and manifest artifact paths, absence of the stale versioned APK path, and absence of a job-level environment block. It also retains package/version/baseline/tag/asset/manifest consistency checks and confirms the release workflow remains manual-only and non-publishing.
- Final exact-head configuration validation: **SUCCESS**, run `52188712183`, commit `d0410310ab5a291a96988fd1a73a7efb24980756`.
- Final exact-head no-emulator JVM workflow: **SUCCESS**, run `52188712229`, same commit. JVM unit tests passed, instrumentation test sources compiled, and report artifact `18008265144` was uploaded (SHA-256 `aebce4a040f717fa209174df69759000c00a101a09e0ab3dff64aeeb02ce1ac8`). This did not assemble an APK, run an emulator, sign, publish, install or deploy.
- Validator failures during this audit were caused by the validator's first implementation checking for a shell variable reference where the artifact upload correctly contains the concrete asset path, and by a regex indentation matcher. Both validator defects were corrected; the final exact-head validation passed. The initial artifact upload path mismatch was a genuine workflow defect and is now fixed.
- Current Device 1 branch head at this checkpoint: `d0410310ab5a291a96988fd1a73a7efb24980756`.
- The template remains DRAFT. No signed build workflow was run, no release was published, and no physical-device update acceptance has occurred.


## 9. Publisher trust-anchor continuity and final non-signing checkpoint — 27 December 2026

- The metadata validator now reads the app resource `browser_update_public_key` and requires both workflow copies of `EXPECTED_UPDATE_PUBLIC_KEY` to match it byte-for-byte. It also requires the signed validation workflow to be manual-trigger-only (no push, pull-request or schedule trigger).
- Code-level exact-head configuration validation: **SUCCESS**, run `52189005344`, commit `d9a3d0c30d800c14b908fc908ab320f168ab3c50`.
- Code-level exact-head no-emulator JVM workflow: **SUCCESS**, run `52189005360`, same commit. JVM tests passed, Android instrumentation sources compiled, and report artifact `18006874806` was uploaded (SHA-256 `803c5d911d4d26665e13b3016458dff6111ab8db6b8b76a5e2010a6998fb712e`).
- Final documentation-head configuration validation: **SUCCESS**, run `52189316944`, commit `1f8a7b6a6392adfdce35894e0629597b01d91915`.
- Final documentation-head no-emulator JVM workflow: **SUCCESS**, run `52189316966`, same commit. JVM tests passed, instrumentation test sources compiled, and report artifact `18007097789` was uploaded (SHA-256 `011eb77850a105493e0a5b11b281d88a4864cca4746aa84b8ea1b1dbc6af99c5`).
- The final static validator covers package/version/baseline/tag/asset consistency, stable updater-compatible APK filename, signed APK URL derivation, unique upload step and exact APK/manifest artifact pairing, no stale versioned APK path, app-pinned publisher key continuity, manual-only trigger, no job-wide environment, and no release-publication command/action.
- An intermediate validator run failed because the new publisher-key regex was over-escaped; the matcher was corrected and the exact final commit passed. This was a validator implementation error, not evidence of a changed publisher key or release workflow execution.
- Latest Device 1 branch head at this revision: `1f8a7b6a6392adfdce35894e0629597b01d91915`.
- No signed build workflow was run. No APK was assembled or signed, no release was published, no app was installed, and no physical-device update was accepted. The template remains DRAFT pending separately approved signed validation and owner-device acceptance.


## 10. Least-privilege build-step separation — 27 December 2026

- The release workflow separates unprivileged JVM unit tests from signed APK assembly. JVM tests run before any Android signing credentials are injected; only the dedicated `assembleRelease` step receives the keystore password, alias and key password. The keystore Base64 secret remains limited to identity verification, and updater private-key secrets remain limited to publisher-key verification.
- Added regression coverage for the canonical manifest payload's exact field order, lowercase digest and no trailing newline, plus zero, negative and out-of-range version codes.
- The no-secrets validator now asserts that JVM tests execute without any Android signing environment and that only the dedicated release assembly step receives the three required signing values.
- These changes remain source-only until the exact-head non-signing CI workflows pass. No signed workflow is dispatched.


## 11. Canonical-payload regression test correction — 27 December 2026

- The first JVM run after the least-privilege test separation completed with one failing test: `BrowserUpdateManifestTest.canonicalPayloadUsesExactFieldOrderAndNoTrailingNewline`. The production canonical-payload implementation was correct; the test's expected Java string used escaped backslash-n text rather than newline characters.
- Corrected only the test expectation to use actual newline escape sequences. No production updater code, release workflow, signing configuration, or runtime behaviour changed in this correction.
- Exact source commit: `34f77749e16def8befe8b45d26870f1862603acf`; test file blob: `6e94b3d0cf7a9769cb11d1fc6fbcb63349e8a861`.
- Exact-head Android/JVM workflow [#52189968752](https://github.com/PeareMichael/Syntax/actions/runs/52189968752): **SUCCESS**. JVM unit tests passed; Android instrumentation test sources compiled; no APK was assembled and no emulator/device was run.
- Downloaded and inspected report artifact `18008031812`: **327 tests across 28 XML suites; 0 failures, 0 errors, 0 skipped**. Artifact SHA-256: `483acc29f4a46bc19d0b25ee9ac2ada5c1bf317ee1c1cc9e539e85408bb6c4f9`.
- The earlier failed run remains in Actions history as an honest test-failure record; the corrected exact-head run is green. This does not authorise a signed build, release publication, merge, deployment or device installation.

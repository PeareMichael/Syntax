# SYNTAX updater integration readiness

**Status:** Updater source integration is improved and the current JVM regression workflow passes. The updater is **not end-to-end or release ready**. No APK was built, no signing operation was performed, and no publisher key was generated or configured.

## Implemented source behaviour

- `BrowserUpdateChecker` discovers the latest official GitHub release and validates trusted HTTPS endpoints and the signed manifest against the pinned publisher public-key resource.
- `BrowserUpdateManifest` performs strict manifest parsing, RSA/SHA-256 signature verification, package/version checks and APK digest verification. Digest reads support cooperative cancellation.
- `BrowserUpdateInstaller` downloads through Android DownloadManager, reports progress, supports cooperative cancellation during polling and staged-file copying, and checks APK digest, package/version and installed signing certificate before returning a content URI.
- Before showing the verified-update confirmation, `MainActivity` persists the staged URI, version code/name and creation timestamp. Recovery accepts only complete metadata within a 30-minute window. Incomplete, invalid or expired state is cleared; a staged URI is discarded when it can be safely identified.
- The unknown-source permission flow retains the verified update across Activity/process recreation and resumes when permission is granted. A settings-launch failure clears the pending verified update and reports the failure.
- Before launching Android's package installer, the expected version, staged URI, handoff time and monotonically advancing handoff generation are synchronously persisted. A persistence failure prevents launch.
- Installer launch failures (`ActivityNotFoundException`, `SecurityException` and `IllegalArgumentException`) are handled by clearing handoff state and cleaning the staged download.
- Installer results and delayed verification carry a handoff generation. Verification ignores callbacks whose generation no longer matches the active handoff. Installed-version inspection, not the Activity result alone, determines success.
- Terminal installer outcomes clear persisted handoff state and discard the staged download. The shared verified-state cleanup also removes the permission-wait flag.

## Current JVM test evidence

Latest GitHub Actions workflow **#119** (run ID `51815327747`) completed successfully on branch `syntax/goal0-tab-address-updater-prep`, exact source commit `a3c5805cffb9953ae748607fd2112cf4ca2af3a8`. Its JUnit XML artifact (artifact ID `17859344142`) was downloaded and inspected.

**Exact result: 81 tests, 81 passed, 0 failures, 0 errors, 0 skipped.**

| JUnit suite | Tests | Passed |
|---|---:|---:|
| `BrowserAddressResolverTest` | 50 | 50 |
| `BrowserTabSelectionTest` | 8 | 8 |
| `BrowserUpdateCheckerTest` | 9 | 9 |
| `BrowserUpdateHandoffStateTest` | 5 | 5 |
| `BrowserUpdateInstallStateTest` | 5 | 5 |
| `BrowserUpdateManifestCancellationTest` | 4 | 4 |
| **Total** | **81** | **81** |

The tab-selection suite now covers valid and invalid indexes, closing a tab before/at/after the selected tab, closing the final selected tab, empty-tab state, and restored-index clamping. `MainActivity.closeTab` uses the same tested selection helper. The resolver suite retains 50 cases, including case-insensitive single-label hostname handling, IDN/port parsing, malformed inputs and search fallback.

This workflow ran JVM unit tests only. It did **not** assemble an APK, run an emulator, install an app, or perform physical-phone testing. The earlier 75/75 result on commit `3f838c31b792446a5d5f102791532a02b262475c` remains historical evidence; the 81/81 result above supersedes it for the current tab-selection source.

## Remaining validation and acceptance work

1. **Physical-phone lifecycle validation:** test verified-update recovery after Activity recreation/process death, permission settings return/denial, installer launch failure, installer cancellation and delayed package replacement on the Android device. No Termux or emulator testing is required for this acceptance path.
2. **Android installer integration:** confirm Android's user-facing install confirmation, URI read access, package replacement behaviour, app-data continuity and post-install version verification. The JVM workflow is not a substitute for this.
3. **Worker/lifecycle review:** the download worker and Activity-bound progress/completion handling still need real lifecycle validation for rotation, Activity destruction and rapid repeated actions. Confirm no callback touches a destroyed Activity and no staged download is removed while Android is consuming it.
4. **Cleanup verification:** exercise cancellation, permission denial, process death, installer cancellation, timeout and all failure paths on-device; confirm DownloadManager records and staged files are not orphaned or removed prematurely.
5. **Publisher trust setup:** the public resource `browser_update_public_key` remains intentionally empty. Signed update verification remains fail-closed until the owner explicitly approves the dedicated publisher identity and public-key configuration.
6. **Signed personal-use release:** only after source review, owner approval of publisher-key setup, and successful device acceptance may a personal-use signed APK be built. Android's confirmation UI remains mandatory; silent installation is not intended.

## Security boundary

The updater publisher RSA identity is separate from Android APK signing and any future plugin-publisher identity. Do not generate, store, configure, rotate or expose a private publisher key without the owner's explicit approval. A checksum without an authenticated manifest is not publisher authentication. Do not bypass Android's installer confirmation.

## Acceptance checklist

- [x] Pre-installer verified state is persisted and has bounded recovery.
- [x] Installer handoff state is persisted before launch.
- [x] Expected installer-launch failures clear pending state and staged downloads.
- [x] Stale delayed callbacks are fenced by handoff generation.
- [x] Latest JVM workflow passes with inspected JUnit XML: 81/81 on `a3c5805cffb9953ae748607fd2112cf4ca2af3a8`.
- [ ] Physical-phone Activity/process lifecycle and permission recovery verified.
- [ ] Android installer confirmation, package replacement and app-data continuity verified.
- [ ] Publisher identity/public key explicitly approved and configured.
- [ ] Signed personal-use release reviewed, approved and built.


## Latest verification on the Chrome-inspired layout commit — 25 December 2026

- Exact branch/commit: `syntax/goal0-tab-address-updater-prep` / `abd7294b96ded2e4a6b406a6c3e3c0ebab8aa38a`.
- GitHub Actions workflow run [51816981993](https://github.com/PeareMichael/Syntax/actions/runs/51816981993), run #122, completed with conclusion **success**.
- Job log confirms `./gradlew --no-daemon --stacktrace testDebugUnitTest` completed with `BUILD SUCCESSFUL`. This workflow is JVM unit tests only; it did not assemble an APK, run instrumentation, install on a phone, or validate the updater end-to-end.
- The dedicated App updates menu/screen and Chrome-inspired toolbar are present in the source read-back for this commit.
- This evidence supersedes the earlier workflow reference as the latest successful JVM workflow for the active branch. The prior inspected 81/81 JUnit breakdown remains the last explicitly counted report; the latest run's success log was checked, but its JUnit XML was not separately downloaded and recounted here.

## Release-readiness review notes — 25 December 2026

- The active branch's Android build workflow `.github/workflows/android-browser-build.yml` is currently configured to push-trigger only on `implementation/android-browser-foundation`; it also supports manual dispatch. Its documented artifact is a **debug** APK plus instrumentation APK and test reports, not a signed personal-use release.
- `app/build.gradle` still identifies version `0.1.0-foundation` (versionCode 1). The app resource `browser_update_public_key` remains empty, so signed in-app update verification intentionally fails closed.
- The repository has no published GitHub releases at this checkpoint.
- Earlier isolated release validation documented in the Goal 0 checkpoint used the existing authorised Android signing identity and verified signer continuity. That is distinct from the updater's dedicated RSA manifest-signing identity. Preserve the existing Android signing identity; do not generate or configure the updater private key without explicit owner approval.
- No APK was built or published as part of this checkpoint. Physical-phone acceptance remains outstanding; do not substitute JVM success for device evidence.

## Personal-use release pipeline preparation — 25 December 2026

- Current active branch now restores the fail-closed Android release signing configuration in app/build.gradle. It accepts only the existing authorised PKCS12 keystore path injected at build time; missing signing inputs point to a deliberately nonexistent keystore, so the release build cannot silently fall back to an unsigned or debug identity.
- Added .github/workflows/android-personal-release.yml. It supports manual dispatch and a push to the active branch only when the commit message contains the explicit token [SYNTAX_PERSONAL_RELEASE]; ordinary pushes skip the signing job. This push-token route also works while the workflow file is not yet on the repository default branch. It verifies the existing keystore's private-key entry and recorded SHA-256 certificate fingerprint before Gradle can sign; runs JVM tests and assembleRelease; checks package/version metadata, zip alignment, APK signature and signer fingerprint; calculates SHA-256; uploads only the verified APK as a short-retention personal-use artifact; and removes the temporary keystore.
- Workflow permissions are read-only for repository contents. It does not create a GitHub Release, publish a public asset, create or configure an updater publisher key, or include signing material in the artifact.
- Release-configuration commit: 37be565f36b840d497f4fd25507646b48eba27d9; subsequent guarded-workflow commit: 3f72b619377e10cae9cf3b5ed80b208eafda5cbd. Read-back verified app/build.gradle blob 2ea7dbe180da655fa3109ab2c66f447063ded085 and workflow blob 5f5b42236e6391d27640961fdebefc0b281643ab.
- The new release workflow has not been dispatched. No current-branch signed APK has been built or delivered. This preserves the earlier instruction not to build an APK yet while source review and release readiness are being completed.
- The previous successful signed release validation remains historical evidence only: it ran on older commit 3cf30f6340dac3c0ea77278056ad51fd6ddc0b71; it does not validate this current source tree.
- Remaining gates before a current-branch signed APK: complete source/release workflow review; ensure the four existing GitHub Actions signing secrets are available without exposing them; then run the one deliberate manual release workflow. Physical-phone installation and Goal 0 acceptance remain separate and outstanding.

## Focused release-readiness session — verified evidence

- Latest source checkpoint: b2db86b07285504e335b9130753780fd097abe99.
- Current-branch CI run 51818141147 completed successfully on that exact commit. The Gradle log confirms testDebugUnitTest and BUILD SUCCESSFUL.
- Downloaded and inspected the JUnit XML artifact (17861800171): 81 tests, 0 failures, 0 errors, 0 skipped. Breakdown: address/download resolver 50; tab selection 8; update checker 9; update handoff state 5; update install state 5; manifest cancellation 4.
- Reinstated the previously proven release signing configuration from historical validated commit 3cf30f6340dac3c0ea77278056ad51fd6ddc0b71 without changing its certificate fingerprint or secret names. The historical run used the same four GitHub Actions secret names and verified the existing authorised certificate, package metadata, zip alignment and APK signature; this remains historical evidence, not current-branch release validation.
- The new current-branch personal-release workflow has a manual trigger and a guarded push trigger. The push job only runs when the commit message includes [SYNTAX_PERSONAL_RELEASE]. Ordinary documentation/source pushes skip the signing job. The repository is public, so any uploaded artifact should be treated as accessible to repository readers; do not upload private signing material.
- Current blocking gate remains the empty updater publisher public-key resource. The updater intentionally fails closed; no publisher key has been created or configured. The secure sequence is to obtain explicit approval, generate/protect the private publisher key outside the repository, pin only its public key, add signed-manifest verification tests, then perform one deliberate signed personal-use APK build.
- Work-session recommendation: (1) complete current-branch release workflow review and static checks; (2) finish updater trust-anchor preparation without creating keys; (3) obtain the user's explicit approval for the publisher-key operation; (4) execute the one signed build only after the trust anchor and source checks pass; (5) validate installation/update handoff on the physical Android phone. Do not use Termux or emulator testing as a substitute for physical-device acceptance.

## Safe signing-identity preflight

- Added .github/workflows/android-signing-preflight.yml. It checks that the four existing Android signing secrets are present, decodes the existing PKCS12 keystore into a runner-temporary file with restrictive permissions, verifies a private-key entry and the previously recorded certificate fingerprint, then deletes the temporary keystore. It does not assemble, sign, upload or publish an APK and does not create or change any key.
- The preflight is guarded by a dedicated [SYNTAX_SIGNING_PREFLIGHT] push-message token (or manual dispatch). Ordinary pushes skip it. This checkpoint is being used to verify that the existing signer secrets are still available to the current branch before any release build is considered.
- Latest fully successful current-source JVM test run remains 51818141147 on b2db86b07285504e335b9130753780fd097abe99: 81/81 tests passed, zero failures/errors/skips. Subsequent commits changed release workflow checks and documentation only; run 131 on the newest preflight-workflow commit is still queued at the time of this note.

# Next milestone: Signed SYNTAX APK with secure in-app updates

**Owner-approved goal (25 December 2026):** deliver a working, personal-use, signed Android APK that can check for future SYNTAX updates from inside the app and hand verified updates to Android for installation. The user should not have to repeatedly find and manually download APK files. Android's normal installation confirmation remains required; silent installation or bypassing Android security is explicitly out of scope.

## Work plan and gates

1. **Lock the current baseline**
   - Reconfirm the exact branch/commit and review the browser, tab/address, updater, manifest and install-handoff source.
   - Run the current-commit JVM regression suite; record the actual JUnit counts and failures from its artifact.
   - Resolve any release-blocking source or test defects before packaging.
   - Keep physical-phone validation as the acceptance route; do not use Termux or emulator testing as a substitute.

2. **Complete the updater trust foundation**
   - Review manifest schema, canonical signed payload, package/version checks, HTTPS source policy, APK SHA-256 verification, signer-certificate continuity, downgrade/replay rejection, cancellation and interrupted-download cleanup.
   - Add focused tests for valid signatures, tampered fields/signatures, wrong package, invalid versions, malformed hashes/URLs, downgrade, checksum mismatch and cancellation.
   - The updater currently fails closed because browser_update_public_key is empty.
   - **Approval gate:** ask the owner before generating or configuring the separate updater publisher key. Protect the private key outside the public repository and CI logs; commit only the public verification key. Never reuse or alter the Android APK signing keystore for this purpose.

3. **Prove the release pipeline without exposing secrets**
   - Keep the existing Android signing identity; its current-branch preflight has passed and confirmed the recorded certificate fingerprint.
   - Keep the personal-release workflow manual/explicitly guarded. Before a real build, review workflow permissions, secret handling, dependency/action pins, artifact visibility and cleanup.
   - Because this repository is public, treat workflow artifacts as accessible to repository readers; never upload the keystore, passwords, private updater key or other signing material.
   - Do not run the release build until source review, tests and the updater trust-anchor approval/configuration are complete.

4. **Build and verify one personal-use release**
   - Run tests and assembleRelease using the existing authorised Android signing identity.
   - Verify application ID, version code/name, APK alignment, apksigner signature and exact expected certificate fingerprint.
   - Calculate and record the APK SHA-256 and source commit.
   - Deliver the signed APK as a private/personal-use handoff where feasible; do not create a public GitHub Release or publish the APK without separate approval.

5. **Install and validate on the physical phone**
   - Install the signed release on the user's Android phone and confirm launch, browser navigation, tab selection and core controls.
   - Verify update check, manifest signature validation, download integrity and Android's confirmation/install handoff using a later test version signed with the same Android app-signing identity.
   - Confirm app data/settings survive an update and that failed, cancelled, invalid or interrupted updates leave the installed app usable.
   - Capture diagnostic evidence; do not mark device acceptance complete until results are actually collected and checked.

6. **Close the milestone**
   - Record source commit, workflow run, test counts, signer fingerprint, APK SHA-256, installed version, device diagnostics and any remaining limitations.
   - Confirm the in-app update path can discover subsequent compatible releases, so routine future updates do not require manual APK hunting/downloading.

## Acceptance checklist

- [ ] Current-commit regression tests pass and are recorded.
- [ ] Updater trust anchor approved, configured and reviewed.
- [ ] Signed-manifest and APK integrity/security tests pass.
- [ ] Existing Android signing identity is preserved and verified.
- [ ] Personal-use release APK is assembled, signed and independently verified.
- [ ] APK is delivered to the owner.
- [ ] Physical-phone installation and browser smoke checks pass.
- [ ] In-app discovery, verified download and Android-confirmed update installation pass.
- [ ] Diagnostics and final evidence are saved to this record.

**Current status:** milestone approved as the next SYNTAX milestone. Existing Android signer preflight has passed. The latest explicitly counted JVM run is 81/81 on commit b2db86b07285504e335b9130753780fd097abe99; newer source commits need their own completed run and count. The updater publisher public key remains empty, the current-branch signed APK has not been built, and physical-phone validation is outstanding.


## Autonomous 45-minute delivery session — 25 December 2026

- User confirmed the deliverable: a personal-use signed release APK using the Chrome-inspired SYNTAX browser UI and existing updater foundation, with the intended ongoing ability to discover, download, verify and hand future updates to Android from inside SYNTAX. Work is restricted to this outcome; unrelated features are deferred.
- Active delivery branch: `syntax/goal0-tab-address-updater-prep`. The branch contains the Chrome-inspired compact toolbar, tab switcher, three-dot menu, dedicated **App updates** menu item/screen, browser fixes, updater integration and regression tests. This is the correct delivery branch; do not revert to the older `implementation/android-browser-foundation` branch for this milestone.
- Source review confirms the updater flow is already substantially implemented: official GitHub latest-release lookup, signed manifest verification, APK SHA-256 validation, package/version and installed signer continuity checks, private verified-file staging, restricted FileProvider handoff, Android install permission handling, installer cancellation/retry and result verification. MainActivity connects the App updates screen to the flow.
- Latest inspected JVM evidence: workflow #119 / run `51815327747`, exact source commit `a3c5805cffb9953ae748607fd2112cf4ca2af3a8`, **81/81 tests passed**, no failures/errors/skips. A later JVM run on the Chrome-inspired layout commit `abd7294b96ded2e4a6b406a6c3e3c0ebab8aa38a` also completed successfully (run `51816981993`). JVM tests do not prove Android installer/device acceptance.
- The release workflow `.github/workflows/android-personal-release.yml` is present and guarded: a push to this branch runs its signed-release job only when the commit message contains `[SYNTAX_PERSONAL_RELEASE]`; it verifies the existing authorized Android PKCS12 identity against the recorded certificate fingerprint, runs JVM tests and `assembleRelease`, verifies package/version/alignment/signature/fingerprint and checksum, uploads a three-day personal-use APK artifact, and removes the temporary keystore. It does not create a GitHub Release or publish a permanent release asset. Because the repository is public, anyone able to access repository Actions artifacts may be able to access this short-lived artifact; do not describe it as private distribution.
- The pinned updater resource `browser_update_public_key` is blank. Authenticated in-app update discovery is therefore intentionally fail-closed until the user explicitly approves creation/configuration of the separate updater publisher identity. The Android APK signing identity is not the updater publisher key and must not be reused for that purpose. No publisher private key may be generated/configured in this session without explicit approval.
- No physical-phone install or actual signed update is yet evidenced. Physical Galaxy A14 validation remains required; do not use Termux testing or claim acceptance without device evidence. Android's user confirmation remains mandatory.
- Session checkpoint: recovery, branch reconciliation and source/workflow review complete. Next: trigger the existing guarded personal-use release workflow on this exact branch using the approved existing Android signing identity; inspect workflow result and APK artifact; record exact commit, signer and SHA-256. Then report the separate publisher-key approval and physical-phone validation gates clearly.


## Autonomous session build result — 25 December 2026

- Signed personal-use release workflow: [run 51819962591](https://github.com/PeareMichael/Syntax/actions/runs/51819962591), exact source commit `1bee468e1e28fb913d8dc31428305ba4f651b342`, completed successfully. The workflow reused the existing authorised Android signing identity; its private-key entry and recorded SHA-256 certificate fingerprint matched. No new Android signing key was generated.
- Gradle result: `clean testDebugUnitTest assembleRelease` — **BUILD SUCCESSFUL**. APK metadata check passed for package `com.pearemichael.syntax`, versionCode `1`, versionName `0.1.0-foundation`. Zip alignment verification passed. `apksigner verify --verbose --print-certs` passed and the workflow compared the APK signer certificate fingerprint to the existing authorised fingerprint `03:27:C1:6D:DF:E9:4A:05:F8:D9:07:CB:51:52:2E:DB:02:B1:12:EF:B5:48:0C:11:EE:EF:EB:08:17:E4:D3:BC`.
- Downloaded and inspected personal-use artifact [17862081265](https://github.com/PeareMichael/Syntax/actions/runs/51819962591/artifacts/17862081265), name `syntax-personal-use-signed-release`, containing `app-release.apk` (688,814 bytes; artifact expires 28 December 2026). Extracted the APK for user handoff as `SYNTAX-personal-use-release.apk`; local SHA-256: `5c7b6aa84147d7e10d6b8e781e7ffe869706a35af08dc6bf2f757c97f27de502`.
- Companion JVM workflow [51819962614](https://github.com/PeareMichael/Syntax/actions/runs/51819962614) completed successfully on the same exact source commit. Downloaded and parsed all six JUnit XML reports: `BrowserAddressResolverTest` 50/50, `BrowserTabSelectionTest` 8/8, `BrowserUpdateCheckerTest` 9/9, `BrowserUpdateHandoffStateTest` 5/5, `BrowserUpdateInstallStateTest` 5/5, `BrowserUpdateManifestCancellationTest` 4/4; **81/81 passed, zero failures/errors/skips**.
- This is a signed personal-use release APK, not a public GitHub Release. The GitHub Actions artifact is short-retention and the repository is public, so artifact access is not private distribution. No GitHub Release was created.
- **Self-update activation remains blocked:** the pinned `browser_update_public_key` is blank and no GitHub release currently exists. The app's updater correctly fails closed until the user explicitly approves the separate publisher-key creation/configuration, after which a signed manifest and first official release asset must be prepared. Do not reuse the Android APK signing key for manifest signing.
- Physical-phone installation and the first real update cycle have not been tested. The user must install the APK and complete Android's confirmation on the physical phone; no Termux substitute. Do not claim the app is already self-updating or Goal 0 complete.


## Dedicated updater publisher identity — 25 December 2026

- Owner explicitly approved creation of a dedicated updater publisher identity.
- Generated an RSA 3072-bit key pair for the updater manifest protocol. This identity is separate from the existing Android APK signing certificate and must never be reused for APK signing.
- Pinned the public key (X.509 SubjectPublicKeyInfo DER, Base64) in `app/src/main/res/values/strings.xml` as `browser_update_public_key`.
- Public-key pin commit: `779a016ee3bac5b8eda6ac868d5ade1c38c0cd7b`.
- Private key is not committed, uploaded as an artifact, or placed in the repository. Owner must add the PEM private-key contents to GitHub Actions repository secret `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM`.
- The current GitHub integration cannot create repository secrets. Do not attempt to work around this by committing the private key.
- After the owner confirms the secret is saved, wire the release workflow to consume this secret without logging it, sign the exact canonical manifest payload expected by `BrowserUpdateManifest.canonicalPayload`, and validate signature verification against the pinned public key.
- No first signed update manifest or public GitHub release has been created. Physical-phone install/update validation remains outstanding.


## Publisher secret supplied and signing preflight — 25 December 2026

- Owner confirmed the repository Actions secret `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM` has been added. The private-key value is not read back, printed, committed or uploaded.
- Added guarded workflow `.github/workflows/updater-signing-preflight.yml`. It checks the secret is present, validates the PEM private key, derives its public key and compares the exact DER bytes with the app-pinned `browser_update_public_key`, then signs a canonical test manifest payload using RSA/SHA-256 and verifies that signature with the pinned public key.
- The preflight uses only runner-temporary key material with restrictive permissions and removes it at job end. It has read-only repository permissions, creates no release, uploads no artifact and does not build an APK.
- The workflow is triggered by manual dispatch or by a push commit message containing `[SYNTAX_UPDATER_SIGNING_PREFLIGHT]`; ordinary pushes do not run the job.
- The preflight result is not yet verified. Do not treat the secret as confirmed usable or the keypair as matched until the GitHub Actions run completes successfully.
- After the preflight passes, next work is to integrate signing into the controlled update-manifest/release process, test tamper rejection against the Android verifier, and then continue physical-phone update acceptance. Android's installation confirmation remains mandatory.


## Publisher preflight diagnostic — 25 December 2026

- First preflight run [51821464792](https://github.com/PeareMichael/Syntax/actions/runs/51821464792) confirmed the secret is non-empty but OpenSSL could not parse its value as a PEM private key. The secret value was not printed or exposed in logs.
- Updated the preflight to normalize common pasted PEM line endings/BOM and literal newline separators, while rejecting non-PEM values with a safe instruction that does not display the secret.
- The preflight must pass both the private/public key byte comparison and RSA/SHA-256 sign/verify check before the publisher identity is accepted. A new run is required on the latest commit.


## Latest preflight and regression checkpoint — 25 December 2026

- JVM unit-test workflow [51821543708](https://github.com/PeareMichael/Syntax/actions/runs/51821543708) completed successfully on exact commit `e6021d9d99c3ac972d49dc77364a24c71de1b1c9`; the JUnit report artifact was uploaded. This was JVM-only and did not assemble or install an APK.
- Updater publisher preflight [51821543662](https://github.com/PeareMichael/Syntax/actions/runs/51821543662) failed safely: the repository secret exists but its value does not contain a complete PEM private key. The workflow did not print the value and cleaned its temporary key file.
- **Current blocker:** replace the value of `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM` with the complete unencrypted private-key PEM contents, including the matching PRIVATE KEY BEGIN/END lines. The filename, public key, or a redacted placeholder is not a valid value. Then rerun the guarded preflight.
- Do not generate a new publisher identity or change the pinned public key unless the original private key is genuinely unavailable and the owner explicitly confirms a key rotation.


## Publisher preflight retry — 25 December 2026

- Retried the failed publisher preflight run [51821543662](https://github.com/PeareMichael/Syntax/actions/runs/51821543662) after the owner indicated they would re-enter the repository secret.
- Latest attempt job ID: `160212725538`; the key-validation step failed again at `openssl pkey -in ... -check -noout` with “Could not read key”. The secret value remained masked and was not printed. Temporary key material was removed by the workflow cleanup step.
- This confirms the current secret value is still not parseable as an unencrypted PEM private key. Presence/header validation alone is insufficient.
- Do not attempt manifest signing, create a release, or build another APK on the basis of this failed check. Do not generate a replacement key or change the pinned public key without explicit owner approval for key rotation.
- Next action: owner must replace the secret value with the complete original `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY.pem` file contents, preserving the actual PEM body and matching END line. The illustrative placeholder text is not valid key material. Then rerun this preflight.


## Updater publisher-key rotation — 25 December 2026

- User explicitly approved replacing the unrecoverable updater publisher key pair.
- Generated a fresh 3072-bit RSA key pair. The private key was not committed to the repository and was not written to workflow logs.
- Replaced only the app-pinned updater public key resource `browser_update_public_key` in `app/src/main/res/values/strings.xml` on branch `syntax/goal0-tab-address-updater-prep`.
- Rotation commit: `4975420052e3b3052cdf20603241b38b8fb774ad`.
- Read-back verified the public-key resource at blob `f0f14eb51781292badda4f83aea99db0e39c5aa9`; local public-key derivation from the new private key matches the pinned value exactly.
- Android app-signing identity and release configuration were not changed. No APK build, signing, release, or deployment was run.
- Next: user sets the complete new unencrypted PKCS#8 PEM private key as GitHub Actions secret `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM`; then rerun the guarded publisher preflight. Continue only after the preflight passes.


Preflight trigger commit: publisher-key rotation is installed and the owner has confirmed the matching GitHub Actions secret was updated. Run the guarded signing preflight only; no APK build or release.


## Corrected updater key generation — 25 December 2026

- The first replacement PEM value supplied during handoff failed the guarded OpenSSL parser. It must not be used.
- Generated a new 3072-bit RSA key pair using OpenSSL; private-key self-check passed.
- Installed the newly derived public key in `browser_update_public_key` in `app/src/main/res/values/strings.xml`.
- Commit: `3e86bad15b7062e1616556091de4709ce1e071a2`; read-back confirmed the pinned value exactly matches the newly generated public key.
- Android app-signing identity remains unchanged. No APK build/release was run.
- Owner must replace the Actions secret `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM` with the complete latest PKCS#8 PEM handoff. After the owner confirms, trigger guarded preflight. Do not treat earlier key handoffs as valid.


Owner confirmed replacement secret updated after corrected 3072-bit key handoff. Trigger guarded updater signing preflight only; do not build or release APK.


### Publisher key rotation — 25 December 2026 (verified locally)

- Replaced the updater publisher RSA key pair after the prior GitHub Actions secret failed PEM parsing.
- Generated a fresh 3072-bit RSA private key locally; OpenSSL `pkey -check` reported `Key is valid`.
- Derived the public key from that private key and verified a SHA-256 signature round-trip locally (`Verified OK`).
- Updated app-pinned `browser_update_public_key` on this branch; GitHub read-back exactly matches the locally derived public key (commit `d985145413a9876bc475fc8b1db8c9ffcc5bd89c`).
- Android application signing identity unchanged. No APK build, release, or deployment performed.
- Next gate: owner must replace GitHub Actions secret `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM` with the complete new PEM value, then rerun guarded preflight. Do not proceed to APK build until the preflight passes.


## Latest owner-confirmed updater secret preflight trigger — 25 December 2026

- Owner confirmed the latest supplied updater publisher private-key PEM has been saved in GitHub Actions secret `SYNTAX_UPDATE_PUBLISHER_PRIVATE_KEY_PEM`.
- Triggering the guarded updater publisher preflight only on this commit. It checks PEM parsing, exact match to the app-pinned public key, and RSA/SHA-256 signature verification of the updater canonical payload.
- This trigger does not build or release an APK and does not upload key material.

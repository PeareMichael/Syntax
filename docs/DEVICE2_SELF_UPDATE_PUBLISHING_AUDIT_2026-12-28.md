# Device 2 — SYNTAX self-update publishing baseline audit

**Date:** 28 December 2026  
**Workstream:** SY-UPD-01 — Automated self-update publishing  
**Repository:** `PeareMichael/Syntax`  
**Implementation branch:** `device-2/automated-self-update-publishing-2026-12-28`  
**Base source checkpoint:** `device-1/personal-pms-browser-updater-followup-2026-12-27` at `7f8829b195a70118e632b445119d135b4aa9c6b8`

## 1. Verified release baseline

Latest release read back from GitHub:

- [v0.2.5](https://github.com/PeareMichael/Syntax/releases/tag/v0.2.5).
- APK `syntax.apk`: 2,689,884 bytes; SHA-256 `4826eac2118f23ec77c5c3620a6fc06c6a412867d4be2033040451b1df00f1c4`.
- Manifest `syntax-update.json`: 794 bytes; GitHub asset digest `sha256:2fa39c31fa63e879923c4142e36cff67d2cfb11aa459a67ed6ac5fb21f8af83d`.
- Evidence `release-evidence.txt`: 845 bytes; GitHub asset digest `sha256:61774754f12556e8f13ec38e924597bad893c1b7420beb49a27072c1f2cec90c`.
- Package `com.pearemichael.syntax`, version `0.2.5`, versionCode `7`.
- Tag target commit `6171bad791c6df90028c172905f508e7710b2564`; signed workflow blob `8ffd07c37b2710d725b744e24534126fe01d031c`.
- Successful signed-workflow runs for that exact commit: [52192683766](https://github.com/PeareMichael/Syntax/actions/runs/52192683766) and [52190595265](https://github.com/PeareMichael/Syntax/actions/runs/52190595265).

These runs establish successful signed-bundle preparation for v0.2.5, not automated release-asset publication.

## 2. Current source and process gap

The implementation base is Device 1 branch `device-1/personal-pms-browser-updater-followup-2026-12-27`, commit `7f8829b195a70118e632b445119d135b4aa9c6b8`. Its Gradle version remains `0.2.4` / code `6`, older than published `0.2.5` / code `7`. A signed-bundle run on this unchanged source must fail closed until Device 1 advances the source version.

The prior workflow pins the candidate version and creates a short-lived Actions artifact; it does not publish a GitHub Release. The final v0.2.5 release assets were attached manually. The pipeline must derive version data from the selected immutable source commit and preserve a separate approval boundary for publication.

## 3. Security and approval model

- Reuse only the existing Android signing identity and app-pinned updater publisher key.
- Inspect secret names/references only; never read, print, export or change secret values.
- No key generation/rotation, trust-anchor change or publisher enrolment.
- JVM tests run before signing credentials are injected.
- Keystore secrets are step-scoped; updater private-key secrets are limited to manifest generation/verification.
- Bundle workflow token is read-only and cannot publish releases.
- A required, false-by-default boolean explicitly authorizes each signed build.
- U1 produces a review artifact only. U2 publication requires separate explicit approval.

## 4. Pipeline contract

The workflow reads package/version from the selected source commit, compares versionCode with the latest published signed manifest, and rejects an already-used tag. It then verifies the existing Android signer, runs JVM tests, builds the release APK, checks package/version/alignment/signer/size/digest, verifies the existing updater key against the app-pinned public key, signs and verifies the canonical manifest, and uploads one seven-day artifact containing `syntax.apk`, `syntax-update.json` and `release-evidence.txt`. Temporary signing files are removed.

## 5. Audit outcome

- [x] Latest release and asset names/digests read back.
- [x] v0.2.5 signed workflow and successful run references identified.
- [x] Current source version mismatch identified.
- [x] Manual release-asset upload gap confirmed.
- [x] Secret references reviewed without accessing secret values.
- [x] Exact-head secret-free workflow validation CI — run [52199150454](https://github.com/PeareMichael/Syntax/actions/runs/52199150454), commit `36e3b5b67bacd91a491bb56fa4420515f67b7bc5`, SUCCESS; validation and Python compile steps passed.
- [ ] Device 1 review.
- [ ] Explicitly approved signed-bundle run and artifact verification.
- [x] U2 approval-gated publishing workflow implemented on the Device 2 branch; no publication dispatch or release mutation performed.
- [x] Exact-head CI for both U1 and U2 static validators — final-tree PR run [52200234453](https://github.com/PeareMichael/Syntax/actions/runs/52200234453), SUCCESS.
- [ ] Updater discovery/update rehearsal and owner-device acceptance.

**U0:** Complete. **U1:** Workflow and secret-free exact-head CI validation pass. Signed-build evidence remains pending separate explicit approval, and the current source version is intentionally ineligible against v0.2.5 until Device 1 advances it.

## 6. Exact-head validation checkpoint

- Workflow: `.github/workflows/syntax-release-pipeline-validation.yml`.
- Run: [52199150454](https://github.com/PeareMichael/Syntax/actions/runs/52199150454), event `push`, branch `device-2/automated-self-update-publishing-2026-12-28`.
- Exact tested commit: `36e3b5b67bacd91a491bb56fa4420515f67b7bc5`.
- Job `validate-release-pipeline`: SUCCESS. Steps for source validation and Python compilation both completed successfully.
- This run used no signing secrets, did not assemble an APK, did not sign a manifest and did not publish or alter a release.


## 7. U2 — approval-gated release asset publisher

Implemented at `.github/workflows/android-browser-release-publish.yml` with secret-free structural checks in `tools/validate_syntax_release_publish.py`.

- Manual dispatch only; publication requires the explicit `authorize_publication=true` input (default false) and a specific successful U1 workflow run ID.
- Both the publisher dispatch and source bundle run must be on `main`; the source run must be successful and originate from `.github/workflows/android-browser-personal-release.yml`.
- The workflow downloads only the verified source run's versioned bundle, checks exact source SHA/run provenance, package/version, APK size/digest/signing certificate, manifest signature against the source commit's pinned key, and the exact three asset names.
- `contents: write` is scoped to the gated publication job. No release is created by U1.
- First publication creates the release tag against the exact source commit and attaches the three expected files. A retry verifies the existing tag target and matching digests, uploads only missing assets, refuses conflicting assets, and never uses overwrite/clobber.
- Final release metadata and all three asset SHA-256 digests are read back before the workflow reports success.

**U2 execution status:** Source implementation and exact-head secret-free validation are complete. The publisher workflow has not been dispatched. No release, tag or asset has been created or modified by this workstream.

## 8. Exact-head U1 + U2 validation

- Draft PR: [#30](https://github.com/PeareMichael/Syntax/pull/30).
- Validation workflow: `.github/workflows/syntax-release-pipeline-validation.yml`.
- PR validation run: [52199547014](https://github.com/PeareMichael/Syntax/actions/runs/52199547014), event `pull_request`, exact head `c30ff8291d1e480216276a172da355c9dde5a233`.
- Job `validate-release-pipeline`: SUCCESS.
- U1 static validator: all 21 reported checks passed, including false-by-default signing approval, read-only token, latest-version monotonicity, tag uniqueness, APK signer/metadata/alignment, manifest trust-anchor verification, step-scoped secrets, exact artifact names and cleanup.
- U2 static validator: all 14 reported checks passed, including main-only source-run provenance, explicit publication approval, scoped write permission, independent artifact/signature verification, no-clobber retry logic and final API/digest read-back.
- Both Python validators compiled successfully.
- The CI run used no signing secrets and made no release/tag/asset changes. It did not build or sign an APK or execute the publisher.


## 9. Final code-tree validation and correction record

- The validated implementation tree is `d6d0b6ab14adead4ed05fa4e4dd20f1851a7c7d3`, at Device 2 code commit `53ee3b4a133bb0d4aa26b28ebf07dc4297f21e4b`. The current PR head is `9ccc6046166bbb9fb00a44716d147a9971104693`; its only changes after the validated code commit update the audit evidence.
- Final code-tree PR validation: [52200234453](https://github.com/PeareMichael/Syntax/actions/runs/52200234453), SUCCESS on code commit `53ee3b4a133bb0d4aa26b28ebf07dc4297f21e4b`.
- U1 secret-free validator: 23 checks passed.
- U2 secret-free publisher validator: 17 checks passed.
- Ruby YAML parsing succeeded for all three workflow files; both Python validators compiled successfully.
- Two earlier CI attempts failed because the YAML-parser command was authored as an invalid/unquoted plain scalar. The command was moved into a YAML literal block and the exact final tree passed. These were CI-definition syntax corrections only; no signing secrets, APKs, release tags, or release assets were touched.
- This validation remains source/structure evidence only. It is not evidence of an APK build, signing operation, release publication or physical-device update.

## 10. U3 operator handoff preparation

- [x] Operator guide drafted with exact workflow pages, branch, required input values, approvals, artifact checks, retry and recovery behaviour.
- [ ] Approved U1 signed-bundle rehearsal on an eligible source version.
- [ ] Approved U2 non-production/test publication rehearsal.
- [ ] Independent read-back of a published rehearsal release and asset digests.
- [ ] Separately approved updater discovery and physical-device acceptance.


## 11. Follow-up hardening — exact latest-manifest trust and version typing

- Review tightened the signed-bundle workflow's U1 guard: the manual signed job runs only when explicit authorization is true and the workflow ref is exactly `refs/heads/main`. This prevents a manually dispatched feature-branch workflow definition from receiving signing credentials.
- U1 now rejects a published manifest whose `versionCode` is not a positive integer before using it in the monotonicity comparison.
- U2's existing latest-release trust path cryptographically verifies the latest manifest signature against the app-pinned public key before trusting its version; it now also requires the latest `versionCode` to be a positive integer. The U2 structural validator was strengthened to assert the actual signature-verification command and integer/digest checks, rather than only checking for marker strings.
- U1 structural validation was similarly strengthened to assert the actual latest-manifest signature verification and positive-integer/digest checks.
- Exact-head validation: [52203314454](https://github.com/PeareMichael/Syntax/actions/runs/52203314454), SUCCESS on `681adabe197eae581dbb868cdfabf40f3a173cb3`.
- Evidence from the completed job log: U1 all 24 checks passed; U2 all 21 checks passed; all three workflow YAML files parsed; both validators compiled successfully.
- Two intermediate CI failures were caught during this work because the new stricter U2 assertion exposed a missing integer guard, then the expected guard was added and exact-head CI passed. No signing, build, release, tag, asset, merge or deployment operation occurred.
- Read-back of the PR head and workflow result confirms the exact tested commit. This is static/structural CI evidence only, not signed-bundle execution or release acceptance.


## 12. Publisher manifest-download origin hardening

- A final source review found that U2 selected the latest release's `syntax-update.json` asset URL from GitHub release metadata and followed it before constraining the destination. The manifest signature prevented an unsigned payload from being trusted, but the download origin itself was not independently pinned.
- U2 now derives the only permitted manifest URL from the API-reported release tag and requires an exact match to `https://github.com/PeareMichael/Syntax/releases/download/$LATEST_TAG/syntax-update.json` before downloading. Curl is explicitly restricted to HTTPS for both initial and redirected requests, with TLS 1.2 and a 30-second timeout.
- The secret-free publisher validator now asserts the canonical URL equality check and HTTPS-only curl options.
- Exact-head push CI: [52203885556](https://github.com/PeareMichael/Syntax/actions/runs/52203885556), SUCCESS on code head `f7cd5c7072a834630266c745bc69c98ee1665624`; 48 checks passed, including the new URL-origin assertion, YAML parsing of all three workflow files, and Python compilation.
- No signing/build, manifest signing, release publication, tag/asset mutation, merge or deployment was performed. This is static workflow/validator evidence only.


## 13. Signed-bundle manifest-download origin hardening

- Extended the canonical download-origin control to U1, not only U2. The signed-bundle workflow now derives the expected `syntax-update.json` URL from the API-reported latest release tag, requires exact equality with the asset URL, and downloads only that canonical URL.
- Initial and redirected requests remain HTTPS-only, TLS 1.2+, and bounded by a 30-second timeout.
- The U1 structural validator now asserts the canonical URL derivation, equality guard, and HTTPS-only curl options. This complements the matching U2 assertion.
- Exact-head push CI: [52204142951](https://github.com/PeareMichael/Syntax/actions/runs/52204142951), SUCCESS on validator head `2ce9349ebd7fc43875ea4b57d36a3341e8c5e59a`; 49 checks passed, including both U1/U2 origin assertions, parsing all three workflow YAML files, and Python compilation.
- No build/signing, manifest signing, release publication, tag/asset mutation, merge or deployment was performed. Validation was secret-free and static.


## 14. Embedded workflow Bash syntax validation

- Source review identified a CI blind spot: YAML parsing and Python compilation did not syntax-check the Bash scripts embedded in the U1/U2 workflow `run:` blocks.
- The secret-free validation workflow now extracts every `run:` block from U1, U2 and the validation workflow itself, writes each to a temporary script, and runs `bash -n` against it. This is syntax-only; it does not execute release workflow commands or access signing secrets.
- The U1 structural validator asserts that this CI guard remains present.
- An initial CI attempt on the intermediate workflow commit exposed a missing Ruby `tmpdir` require; that CI failure was corrected before acceptance. The exact final validator head passed both push and PR CI.
- Exact-head PR CI: [52204315237](https://github.com/PeareMichael/Syntax/actions/runs/52204315237), SUCCESS on `5d750120de175ac67e3779adcda8949013a22d89`; 52 checks passed, 20 embedded Bash scripts syntax-checked, all three YAML files parsed, both Python validators compiled.
- No workflow release job was dispatched; no build, signing, publication, merge or deployment occurred.


## 15. Immutable workflow action pin enforcement

- Extended source validation to inspect every external `uses:` reference in U1 and U2 and require a full 40-character lowercase commit SHA. This prevents mutable tag references from entering the release/signing/publishing workflows unnoticed.
- The check covers all currently referenced actions in both workflows; each is pinned to an immutable commit SHA.
- Exact-head push CI: [52204403382](https://github.com/PeareMichael/Syntax/actions/runs/52204403382), SUCCESS on `8c16fcdf9ec6aa65535545a60a69bcad434a5337`; 53 checks passed, including immutable action pin enforcement and the 20 embedded Bash syntax checks.
- Exact-head PR CI: [52204409435](https://github.com/PeareMichael/Syntax/actions/runs/52204409435), SUCCESS on the same commit; 53 checks passed.
- No signing, publishing, merge or deployment was performed.


## 16. Release-tag race and target verification

- Source review identified a narrow race in U2's first-publication path: checking that a release tag was absent and then calling `gh release create --target` did not independently guarantee that a tag created concurrently would point to the verified source commit. The release could otherwise be created against a pre-existing concurrent tag before a later check noticed the mismatch.
- U2 now explicitly creates the Git tag ref at the verified `SOURCE_SHA` through the GitHub Git References API before release creation. If another actor wins the tag-creation race, the workflow fetches the resulting tag and proceeds only if its peeled commit exactly matches `SOURCE_SHA`; otherwise it fails closed.
- Release creation now uses `gh release create --verify-tag`, preventing the CLI from silently auto-creating a tag at another target. The workflow also fetches and verifies the final tag target after both first-publication and retry paths.
- The secret-free U2 validator asserts both the pre-release tag creation/verification guard and final tag-target read-back.
- Exact-head push CI: [52204821261](https://github.com/PeareMichael/Syntax/actions/runs/52204821261), SUCCESS on `ae454cd86e992a78c3c6e4eb622ca091bf56c747`; 57 checks passed, including tag-race assertions and syntax checks for all 21 embedded Bash scripts.
- Exact-head PR CI: [52204831765](https://github.com/PeareMichael/Syntax/actions/runs/52204831765), SUCCESS on the same commit; 57 checks passed.
- These checks are secret-free static validation. The publication workflow was not dispatched; no tag, release, asset, signature, merge or deployment was created or changed.


## 17. Shell linting and serialized publication dispatch

- Added ShellCheck to the secret-free CI pipeline for every extracted Bash `run:` script. CI uses the runner's ShellCheck 0.9.0 in Bash mode with error-severity findings.
- Serialized U2 publication dispatches with a dedicated concurrency group and `cancel-in-progress: false`, preventing two authorized release attempts on the same ref from executing concurrently.
- The U2 validator asserts that the publication concurrency guard remains configured.
- Initial actionlint integration exposed ShellCheck style finding SC2129 in the U1/U2 workflow-output writes. These writes were grouped into single redirections and the full pipeline then passed. The earlier actionlint attempts are retained in CI history as detected-and-corrected failures.
- Exact-head push CI: [52204999124](https://github.com/PeareMichael/Syntax/actions/runs/52204999124), SUCCESS on `0e98c8ca71947ccc2aa6ef2212bba4d6e818a3fc`; 58 checks passed, 22 embedded Bash scripts syntax-checked, ShellCheck and actionlint passed, all workflow YAML parsed and both validators compiled.
- Exact-head PR CI: [52205001447](https://github.com/PeareMichael/Syntax/actions/runs/52205001447), SUCCESS on the same commit with the same 58 checks and shell-analysis results.
- These are static/secret-free checks. No U1 signing run, U2 publication dispatch, release mutation, merge or deployment was performed.


## 18. Source-version dependency resolved on both working branches

- Device 1 source branch `device-1/personal-pms-browser-updater-followup-2026-12-27` now declares `versionName '0.2.6'` and `versionCode 8`, committed as `ce8c2542ec374c006391c2ca1d59faecdfbd760c`.
- Device 2 implementation branch carries the same source-version values, committed as `9d40b79b8c2cc14bbd415c1a245fb3eb4b155c1a`.
- Both changes were read back from GitHub; both files have the same blob SHA `2850fb6020029ac45fcdc797f5d31e3a523b3cbe`.
- This candidate is strictly newer than the verified published v0.2.5 / versionCode 7 baseline. It makes the source eligible for U1's monotonic-version check once the reviewed workflow and source are available on the required default branch.
- No APK was assembled or signed, no release tag or asset was created or changed, and no merge or deployment was performed.
- Remaining integration condition: Device 2 branch still diverges from the current Device 1 branch (38 commits behind at this checkpoint). Do not treat the version bump as branch synchronization or main-branch readiness; reconcile the source histories before any signed workflow run.


## 19. Exact source metadata and parser hardening

- Device 1 confirmed the candidate source bump on `device-1/personal-pms-browser-updater-followup-2026-12-27`: package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`. The latest published release remains v0.2.5 / code 7. Device 2 independently read back the same Gradle source file on its branch.
- Further source review found that the U1 shell parser extracted package/version values with `sed` but did not reject multiple matching declarations. Ambiguous Gradle metadata could therefore be reduced to multi-line shell values and lead to confusing downstream comparisons.
- U1 now requires exactly one literal `applicationId`, `versionCode` and `versionName` declaration in `app/build.gradle` before trusting the extracted values. The secret-free U1 validator asserts all three uniqueness guards.
- Workflow change commit: `280a69c212bab3018bcaa8f2f08037d568becfe2`; validator change commit and current Device 2 head: `d921855aea050d9be840343d85b5689dbac51243`.
- Exact-head push CI for workflow change: [52205737518](https://github.com/PeareMichael/Syntax/actions/runs/52205737518), SUCCESS. Exact-head push CI for final validator head: [52205745877](https://github.com/PeareMichael/Syntax/actions/runs/52205745877), SUCCESS. Both runs completed U1/U2 structural validators, YAML parsing, pinned actionlint, Bash syntax checks, ShellCheck and Python compilation.
- No signing secrets were used; no APK was assembled or signed; no release workflow was dispatched; no tag, release or asset was created or changed; no merge or deployment was performed.
- The source-version increment is now present on both Device 1 and Device 2 working branches. This does not itself integrate the branch into `main` or authorize signing/publication; the main-branch and explicit approval gates remain mandatory.


## 20. Bounded HTTPS release-existence lookup

- U2's release-tag lookup now explicitly restricts the request to HTTPS and applies a 30-second maximum transfer time. The endpoint is fixed to the repository's GitHub API release-by-tag path; this closes an unbounded network-wait path inside the approval-gated publisher.
- The secret-free U2 validator asserts both the HTTPS-only protocol option and timeout.
- Workflow change commit: `a69df05e22090049603de1236d190aed49a25863`; validator commit/current code head: `46a71eecf2116309e04631825e08bdbb1a7b8759`.
- Exact-head push CI: [52205861971](https://github.com/PeareMichael/Syntax/actions/runs/52205861971), SUCCESS. U1/U2 structural validators, YAML parsing, pinned actionlint, all embedded Bash syntax checks, ShellCheck and Python compilation passed.
- No signing secrets, APK build/signing, release dispatch, tag/release/asset mutation, merge or deployment occurred.


## 21. U2 tag-only retry recovery

- Review identified a recoverability gap in first publication: U2 created the release tag before creating the GitHub Release, but rejected every pre-existing tag when the release lookup returned 404. If a prior approved attempt created the correct tag and then failed before the Release existed, a safe retry could not recover.
- U2 now distinguishes an absent tag from a tag left by an interrupted attempt. An existing tag is fetched and accepted only when its peeled commit exactly equals the verified source SHA. A tag at any other commit remains a hard failure. The final remote tag-target verification and `gh release create --verify-tag` remain in place.
- The secret-free publisher validator now asserts both branches of this guard, including the exact source-commit comparison.
- Workflow commit: `8bd4eb6cce979a89cea1a0bf467d8fe739029600`; validator/current code head: `82271dc3a4a18ba3ef839dac9f5874ae55f85a4c`.
- Exact-head push CI: [52206569253](https://github.com/PeareMichael/Syntax/actions/runs/52206569253), SUCCESS on `82271dc3a4a18ba3ef839dac9f5874ae55f85a4c`. Both structural validators, all three YAML parses, pinned actionlint, embedded Bash syntax checks, ShellCheck and Python compilation passed. Workflow-only commit CI [52206558006](https://github.com/PeareMichael/Syntax/actions/runs/52206558006) also passed.
- No signing secrets were used; no APK was built or signed; no release workflow was dispatched; no tag, release or asset was created or changed; no merge or deployment occurred.

## 22. Device 1 source branch read-back

- The live Device 1 branch `device-1/personal-pms-browser-updater-followup-2026-12-27` now resolves to commit `3a4cb72f77aacf62f4a851a43b54f21f250272fd`.
- Its `app/build.gradle` read-back matches Device 2's source metadata: package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`. This is newer than published v0.2.5 / code 7 and satisfies the source-version monotonicity prerequisite at the Device 1 working-branch level.
- PR #30's API snapshot still reports base SHA `7f8829b195a70118e632b445119d135b4aa9c6b8`. The newer Device 1 branch tip is recorded separately; this read-back does not establish that Device 1 has been integrated into `main`.
- No signing, publication, merge or deployment was performed. The U1 and U2 explicit approval gates remain mandatory.


## 23. Single-signer APK enforcement — exact-head validation

- U1 signed-bundle verification and U2 publication verification now require exactly one signer certificate fingerprint in the `apksigner --print-certs` output. A multi-signer APK cannot pass merely because signer #1 matches the established Android certificate.
- The U1 and U2 secret-free structural validators both assert the single-signer guard.
- U1 workflow change: `8e91b070eadd5c7727574e0d6c315354af1819da`; U2 workflow change: `2c9608abd0d901e99ec5ce1ddfe41a60f6694d97`; U1 validator: `f7230b19e836eede06629854e730e294609e544f`; final U2 validator / exact code head: `2eb7e8478676141e303231abd5f3db84cea5bb5e`.
- Exact-head secret-free validation: [52206814112](https://github.com/PeareMichael/Syntax/actions/runs/52206814112), **SUCCESS** on `2eb7e8478676141e303231abd5f3db84cea5bb5e`. U1 validator: 31 checks passed; U2 validator: 26 checks passed; all three workflow YAML files parsed; pinned actionlint, embedded Bash syntax checks, ShellCheck 0.9.0 and Python validator compilation completed successfully.
- This is static/secret-free validation only. No signing secrets were accessed, no APK was assembled or signed, no U1/U2 release workflow was dispatched, no tag/release/asset was created or changed, and no merge or deployment occurred.


## 23. Single-signer enforcement and read-only branch integration reconciliation

- Security review found that the existing certificate digest check selected signer #1 but did not reject an APK verification report containing additional signer certificate entries. U1 and U2 now require exactly one signer certificate SHA-256 digest line before accepting the configured Android signer fingerprint.
- U1 workflow and U2 publisher both fail closed unless the APK verifier reports exactly one signer certificate. The secret-free U1 and U2 validators assert the count guard and signer report path.
- Exact-head push CI:
  - [52206800089](https://github.com/PeareMichael/Syntax/actions/runs/52206800089) — SUCCESS on workflow commit `8e91b070eadd5c7727574e0d6c315354af1819da`.
  - [52206804255](https://github.com/PeareMichael/Syntax/actions/runs/52206804255) — SUCCESS on U1 validator commit `2c9608abd0d901e99ec5ce1ddfe41a60f6694d97`.
  - [52206810080](https://github.com/PeareMichael/Syntax/actions/runs/52206810080) — SUCCESS on U2 workflow commit `f7230b19e836eede06629854e730e294609e544f`.
  - [52206814112](https://github.com/PeareMichael/Syntax/actions/runs/52206814112) — SUCCESS on U2 validator commit `2eb7e8478676141e303231abd5f3db84cea5bb5e`.
- Each run completed the secret-free U1/U2 structural validators, YAML parsing, pinned actionlint, embedded Bash syntax checks, ShellCheck and Python compilation. Documentation-only head is `6dbef8bc502ad7c8f8c066ec935983f75f24da5a`.
- Read-only branch comparison:
  - Device 1 working branch tip: `3a4cb72f77aacf62f4a851a43b54f21f250272fd`; app metadata read-back is package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`.
  - PR #30 still reports base SHA `7f8829b195a70118e632b445119d135b4aa9c6b8`, which is 45 commits behind the current Device 1 branch tip. GitHub compare reports Device 1 is 45 commits ahead of that recorded base.
  - Comparing Device 1 tip to Device 2 head `6dbef8bc502ad7c8f8c066ec935983f75f24da5a` reports diverged histories: Device 1 is 85 commits ahead and 45 commits behind Device 2. Do not infer that the branches are synchronized or that a simple fast-forward is possible.
  - Device 1 vs `main` also reports diverged history (1,219 ahead / 27 behind); this does not establish integration of the candidate source into `main`.
- Integration remains a read-only blocker pending an explicitly reviewed reconciliation path. No branch retarget, rebase, merge, cherry-pick or main update was performed.
- No signing secrets were used; no APK was built or signed; no release workflow was dispatched; no tag, release or asset was created or changed; no merge or deployment was performed.


## 24. Device 1 / Device 2 branch alignment checkpoint

- Live Device 1 branch: `device-1/personal-pms-browser-updater-followup-2026-12-27` at `3a4cb72f77aacf62f4a851a43b54f21f250272fd`.
- Live Device 2 branch: `device-2/automated-self-update-publishing-2026-12-28` at `6dbef8bc502ad7c8f8c066ec935983f75f24da5a`.
- GitHub compare reports the branches are **diverged** from common ancestor `7f8829b195a70118e632b445119d135b4aa9c6b8`: Device 2 is 80 commits ahead and 45 commits behind Device 1.
- Both branches still carry matching package/version metadata: `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`. This satisfies the source-version monotonicity prerequisite relative to published v0.2.5 / code 7, but does not establish branch integration or main-branch readiness.
- PR #30 remains open/draft and targets the Device 1 branch at the older common-ancestor checkpoint. No branch merge, PR merge, rebase, force-push or retarget was performed. These operations remain outside the current approval boundary.
- U1 signing and U2 publication workflows remain explicitly restricted to `main`; neither workflow was dispatched. Static validation on the Device 2 branch does not constitute a signed bundle, published release or matched device acceptance.


## 25. Default-branch execution readiness — owner integration gate

- The live default branch `main` is not yet carrying the Device 2 release pipeline: `.github/workflows/android-browser-release-publish.yml` and `app/build.gradle` are absent on `main`.
- The `main` version of `.github/workflows/android-browser-personal-release.yml` is still the older Goal 0 validation workflow (blob `525c0564f48e568f993224c741a938f2fb2d5609`), not the Device 2 U1 workflow. It checks out a fixed historical source commit and is not the current source-derived, main-gated U1 pipeline.
- Latest published release read-back remains v0.2.5 / versionCode 7. Device 1 and Device 2 working branches both contain package `com.pearemichael.syntax`, versionName `0.2.6`, versionCode `8`; however, the version bump and hardened U1/U2 workflows are not integrated into `main`.
- Therefore the signed U1 and publishing U2 workflows must **not** be dispatched yet. The operator guide's precondition—Device 1 review and integration of the Device 2 pipeline into `main`—is not met.
- No merge or retarget was performed. PR #30 remains open/draft; branch synchronization and default-branch integration remain owner approval gates. No signing, build, release or publication was performed.


## 26. Publisher least-privilege permissions and legacy main workflow warning

- Strengthened the U2 secret-free validator to inspect permissions by job, rather than merely checking that `contents: write` appears somewhere in the workflow.
- The validator now requires the workflow default to remain `contents: read`, the source-run verification job to have exactly `actions: read` and `contents: read`, and the only occurrence of `contents: write` to be inside the approval-gated publish job.
- The first CI run after this validator addition, [52207080461](https://github.com/PeareMichael/Syntax/actions/runs/52207080461), failed because the new Python structural test used an over-escaped newline delimiter. This was a validator implementation defect, not a workflow permission failure. The delimiter was corrected and exact-head CI [52207130580](https://github.com/PeareMichael/Syntax/actions/runs/52207130580) passed on `dfe07a942923a3d3120022ddccd7366edd6072df`.
- Exact-head CI log read-back confirms the new checks passed: source verification is read-only; only the approval-gated publish job receives `contents: write`; workflow default remains read-only. Both U1/U2 validators, all three YAML parses, pinned actionlint, embedded Bash syntax, ShellCheck and Python compilation passed.
- Additional read-only main-branch review: at main commit `0199b485569537a8b4a1adbe5388021ea46b2414`, the existing `.github/workflows/android-browser-personal-release.yml` is the legacy Goal 0 workflow (blob `525c0564f48e568f993224c741a938f2fb2d5609`). It exposes signing secrets at job scope, has no explicit boolean approval input or main-ref job guard, checks out fixed historical source commit `0d3045c28aa98aa54447e26b4c11f8924f8a515a`, and hardcodes version 0.2.2 / code 4. It is not the new U1 pipeline and must not be dispatched as a substitute.
- No workflow was dispatched, no secrets were accessed, and no signing/build/publishing action was performed. Updating or disabling the legacy main workflow is outside this read-only reconciliation and requires the approved main-branch integration process.


## 27. Current Device 1 / Device 2 divergence read-back

- Current Device 2 branch head at this read-back: `c943fb9e925c2cc28be1083caa8b6de6d1935398`.
- Device 1 branch head remains `3a4cb72f77aacf62f4a851a43b54f21f250272fd`.
- GitHub compare from Device 1 to current Device 2 reports **diverged**, with Device 2 91 commits ahead and 45 commits behind Device 1; merge base remains `7f8829b195a70118e632b445119d135b4aa9c6b8`.
- PR #30 remains open/draft/unmerged and still reports that merge-base SHA as its base SHA. This is not a fast-forward integration.
- This newer comparison supersedes earlier branch-distance counts in sections 23 and 24; those sections remain historical checkpoints. No rebase, retarget, merge, force-push or cherry-pick was performed.

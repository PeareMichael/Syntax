# SYNTAX automated release operator guide

**Status:** Draft operational instructions for SY-UPD-01. This guide does not authorize a build, signing run, release publication or physical-device installation.

## Preconditions

1. Device 2 is stopped. The consolidated U1/U2 pipeline is now maintained on Device 1 branch `device-1/personal-pms-browser-updater-followup-2026-12-27` in PR [#27](https://github.com/PeareMichael/Syntax/pull/27), which currently targets `device-1/package-inventory-preflight-2026-12-26`, not `main`. The `main` branch still contains the legacy Goal 0 workflow, not the reviewed U1/U2 pipeline. The complete Device 1 integration chain must reach `main` through the separately approved repository integration process before either new workflow can be dispatched from `main`. Do not merge, retarget or bypass the PR chain without explicit owner approval; merging PR #27 alone is not equivalent to integrating it into `main`.
2. The source on `main` contains the reviewed app project and `app/build.gradle` with a versionName and versionCode greater than the latest published signed manifest (currently 7 / v0.2.5). The Device 1 candidate on PR #27 is `0.2.6` / versionCode `8`; re-read the actual integrated `main` metadata after the approved integration rather than assuming the branch candidate is already on `main`.
3. The existing authorized Android signing secrets and updater publisher private-key secret are provisioned in GitHub Actions. Confirm presence in GitHub settings without revealing or copying any secret value.
4. The pinned Android certificate and app-pinned updater public key have not changed.
5. Device 1/user has explicitly approved the signed-bundle run. A separate explicit approval is required for public release publication. The current `main` branch still has a legacy Goal 0 workflow rather than the new U1 pipeline; do not dispatch that legacy workflow as a substitute.

## U1 — build and verify a signed review bundle

Workflow: [SYNTAX signed self-update release bundle](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-personal-release.yml)

1. Open the workflow page above.
2. Select branch `main`.
3. Choose **Run workflow**.
4. Set `authorize_signed_build` to `true` only after the signed-build approval has been granted.
5. Start the workflow. The workflow derives package/version from that exact source commit, checks the latest signed manifest and rejects a reused tag or non-increasing versionCode.
6. On success, open the workflow run's Artifacts section and download the single `syntax-release-bundle-VERSION` artifact. APK verification must report exactly one signer certificate matching the pinned Android certificate.
7. Confirm the artifact contains exactly:
   - `syntax.apk`
   - `syntax-update.json`
   - `release-evidence.txt`
8. Check the evidence's source commit, run ID, package, version, APK size/digest, manifest digest and signer fingerprint. The APK digest must match the manifest.

U1 uploads a short-lived review artifact only. It does not create a tag or GitHub Release, and the installed updater cannot discover this artifact.

## U2 — publish the approved release assets

Workflow: [SYNTAX approved release asset publication](https://github.com/PeareMichael/Syntax/actions/workflows/android-browser-release-publish.yml)

1. Obtain a separate explicit approval for public release publication.
2. Open the workflow page above and select branch `main`.
3. Enter `source_run_id` as the exact successful U1 workflow run ID from the main branch.
4. Set `authorize_publication` to `true` only after publication approval has been granted.
5. Start the workflow. It verifies the source run, downloads its bundle, independently verifies APK/manifest signatures and digests, and publishes only the three expected files.
6. After success, open the release URL shown in the workflow summary and confirm the tag is `vVERSION_NAME` and the only assets are `syntax.apk`, `syntax-update.json` and `release-evidence.txt`.
7. Verify the GitHub asset digests match the local SHA-256 values in the signed bundle evidence.

The U2 workflow is restricted to a dispatch from `main` and a successful U1 run from `main`. Its `contents: write` permission exists only in the explicitly gated publishing job; the source-run verification job remains read-only.

## Retry and recovery

- If U2 is rerun for the same source run and release, it verifies the existing tag points to the exact source commit, accepts already-uploaded assets only when their digests match, and uploads only missing assets.
- It never overwrites or clobbers an existing asset. A same-name asset with a different digest causes a fail-closed stop.
- If a tag exists but its release is missing, the workflow may recover only when the fetched tag resolves to the exact verified source commit. A tag pointing to any other commit fails closed; the workflow never repoints or replaces it.
- If a release contains unexpected extra assets, a draft state, a different tag target, or mismatched digests, stop and request Device 1 review. Do not manually replace assets to force the workflow through.
- No automated rollback or deletion is performed. A published release may be discoverable by the installed updater; any withdrawal, draft conversion, tag deletion or asset removal requires a separate explicit owner/Device 1 decision.
- If U1 fails before bundle upload, inspect the failing check. A source version not greater than the latest published version is an expected fail-closed result; Device 1 must advance the source version before retrying.
- If signing material is missing or does not match the pinned public key/certificate, do not generate or rotate keys. Stop for the authorized owner to verify the existing Actions secret configuration.

## Device acceptance boundary

A successful U1/U2 workflow is not physical-device acceptance. The updater discovery, manifest signature/digest checks, Android install confirmation, installed version, and app-data/browser/plugin continuity must be separately approved and verified on the owner's device. No silent install is permitted.

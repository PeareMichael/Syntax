#!/usr/bin/env python3
"""Secret-free structural checks for approval-gated SYNTAX release publication."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = ROOT / ".github/workflows/android-browser-release-publish.yml"


def check(condition, label):
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)


def main():
    text = WORKFLOW.read_text(encoding="utf-8")
    triggers = text.split("permissions:", 1)[0]
    check("workflow_dispatch:" in triggers and "authorize_publication:" in triggers
          and "type: boolean" in triggers and "default: false" in triggers and "required: true" in triggers,
          "publication requires false-by-default explicit boolean approval")
    check("source_run_id:" in triggers and "type: string" in triggers,
          "publication requires exact source workflow run ID")
    check("concurrency:" in text
          and "group: syntax-release-publish-${{ github.ref }}" in text
          and "cancel-in-progress: false" in text,
          "approved publication runs are serialized without cancelling an in-flight release")
    check("if: ${{ inputs.authorize_publication }}" in text,
          "publication jobs are approval-gated")
    check('test "$GITHUB_REF" = "refs/heads/main"' in text
          and 'test "$(jq -r \'.head_branch\' <<<"$RUN")" = "main"' in text,
          "publication and source bundle must both be from main")
    check('test "$(jq -r \'.path\' <<<"$RUN")" = ".github/workflows/android-browser-personal-release.yml"' in text
          and 'test "$(jq -r \'.conclusion\' <<<"$RUN")" = "success"' in text,
          "only successful signed-bundle workflow runs are accepted")
    check("actions: read" in text and "contents: write" in text,
          "publication requires artifact-read and release-write permissions")
    verify_job = text.split("  verify-source-run:\\n", 1)[1].split("  publish:\\n", 1)[0]
    publish_job = text.split("  publish:\\n", 1)[1]
    check("permissions:\\n      actions: read\\n      contents: read" in verify_job
          and "contents: write" not in verify_job,
          "source verification job has read-only repository permissions")
    check("permissions:\\n      actions: read\\n      contents: write" in publish_job
          and text.count("contents: write") == 1
          and "permissions:\\n  contents: read" in text,
          "only the approval-gated publish job receives contents: write; workflow default remains read-only")
    check("gh run download" in text and "SOURCE_SHA" in text,
          "publisher downloads the artifact from the verified exact source run")
    check("syntax.apk" in text and "syntax-update.json" in text and "release-evidence.txt" in text,
          "only the exact three updater bundle assets are published")
    check("apksigner verify" in text and "zipalign -c -v 4" in text and "aapt dump badging" in text,
          "APK package, signer and alignment are independently verified")
    check("grep -Ec" in text and "Signer #[0-9]+ certificate SHA-256 digest:" in text
          and "eq 1" in text and "publish-apk-signature.txt" in text,
          "published APK must contain exactly one verified signing certificate")
    check("openssl dgst -sha256 -verify" in text and "browser_update_public_key" in text,
          "manifest signature is verified against source commit trust anchor")
    latest_check = text.split('LATEST_SIGNATURE="$(jq -er', 1)[1].split('test "$VERSION_CODE" -gt "$LATEST_CODE"', 1)[0]
    check("latest-signature.bin" in latest_check
          and 'openssl dgst -sha256 -verify "$RUNNER_TEMP/publisher-public.pem"' in latest_check
          and '[[ "$LATEST_CODE" =~ ^[1-9][0-9]*$ ]]' in latest_check
          and '[[ "$LATEST_SHA" =~ ^[0-9a-f]{64}$ ]]' in latest_check,
          "latest published manifest signature, integer version and digest are verified before monotonicity is trusted")
    check('keys == ["apkUrl","packageName","sha256","signature","versionCode","versionName"]' in text,
          "latest manifest schema is exact before publication")
    check('EXPECTED_MANIFEST_URL="https://github.com/PeareMichael/Syntax/releases/download/$LATEST_TAG/syntax-update.json"' in text
          and 'test "$LATEST_MANIFEST_URL" = "$EXPECTED_MANIFEST_URL"' in text
          and 'curl --fail --silent --show-error --location --proto \'=https\' --proto-redir \'=https\'' in text,
          "latest manifest download is pinned to the canonical HTTPS release asset URL")
    check('git rev-parse "$TAG^{commit}"' in text and "LOCAL_HASH" in text and "REMOTE_HASH" in text,
          "retry path verifies tag target and refuses asset replacement on digest mismatch")
    tag_creation = text.split('TAG_REF="$(git ls-remote --tags origin "refs/tags/$TAG")"', 1)[1].split('gh release create "$TAG"', 1)[0]
    check('gh api --method POST repos/PeareMichael/Syntax/git/refs' in tag_creation
          and '-f "ref=refs/tags/$TAG" -f "sha=$SOURCE_SHA"' in tag_creation
          and 'if [ -z "$TAG_REF" ]; then' in tag_creation
          and 'else' in tag_creation
          and 'test "$(git rev-parse "$TAG^{commit}")" = "$SOURCE_SHA"' in tag_creation
          and "gh release create" in text and "--verify-tag" in text,
          "tag creation and tag-only retry are permitted only after verifying the exact source commit")
    check('git fetch --no-tags origin "refs/tags/$TAG:refs/tags/$TAG"' in text
          and 'FINAL_TAG_COMMIT="$(git rev-parse "$TAG^{commit}")"' in text
          and 'test "$FINAL_TAG_COMMIT" = "$SOURCE_SHA"' in text,
          "remote release tag is fetched and its commit target is verified after both creation and retry paths")
    check("gh release create" in text and "gh release upload" in text
          and 'gh api "repos/PeareMichael/Syntax/releases/tags/$TAG"' in text,
          "release is created/uploaded and then read back through the API")
    check("--proto '=https' --max-time 30" in text
          and 'https://api.github.com/repos/PeareMichael/Syntax/releases/tags/$TAG' in text,
          "release-existence lookup is HTTPS-only and bounded by a 30-second timeout")
    check("--clobber" not in text,
          "publisher never overwrites existing release assets")
    check("FINAL_NAMES" in text and 'test "$REMOTE_HASH" = "$LOCAL_HASH"' in text,
          "final release asset set and each SHA-256 digest are verified")
    check(".prerelease" in text and 'test "$(jq -r \'.prerelease\' <<<"$FINAL")" = "false"' in text,
          "published release is stable and discoverable by the updater")
    check("Manifest SHA-256: $MANIFEST_SHA256" in text and "APK bytes: $APK_SIZE" in text,
          "release evidence metadata is independently bound to artifact files")
    cleanup = text.split("      - name: Remove temporary publisher verification files", 1)[1]
    check(all(name in cleanup for name in (
        "publisher-public.der", "publisher-public.pem", "manifest-signature.bin",
        "manifest-payload.txt", "latest-manifest.json", "latest-signature.bin",
        "latest-payload.txt", "existing-release.json", "publish-apk-signature.txt",
    )), "always-run publisher cleanup removes temporary trust and verification files")
    check("workflow_call:" not in triggers
          and re.search(r"^\s{2}(push|pull_request|schedule):", triggers, re.M) is None,
          "publication cannot run automatically or as an unreviewed reusable workflow")
    print("All secret-free publication workflow checks passed; no release was published.")


if __name__ == "__main__":
    main()

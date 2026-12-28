#!/usr/bin/env python3
"""Secret-free structural acceptance checks for the automatic SYNTAX release workflow."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = ROOT / ".github/workflows/syntax-auto-release.yml"
GRADLE = ROOT / "app/build.gradle"
CHECKER = ROOT / "app/src/main/java/com/pearemichael/syntax/BrowserUpdateChecker.java"
CHECKER_TEST = ROOT / "app/src/test/java/com/pearemichael/syntax/BrowserUpdateCheckerTest.java"


def check(condition: bool, label: str) -> None:
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)


def main() -> None:
    workflow = WORKFLOW.read_text(encoding="utf-8")
    gradle = GRADLE.read_text(encoding="utf-8")
    checker = CHECKER.read_text(encoding="utf-8")
    checker_test = CHECKER_TEST.read_text(encoding="utf-8")
    triggers = workflow.split("permissions:", 1)[0]
    check("push:" in triggers and "branches: [main]" in triggers,
          "automatic publisher runs on main-branch source integration")
    check("workflow_dispatch:" not in triggers and "pull_request:" not in triggers,
          "normal publisher has no manual dispatch or pull-request trigger")
    check("android-browser-personal-release.yml" not in workflow
          and "android-browser-release-publish.yml" not in workflow,
          "automatic publisher is the sole supported release path; retired manual paths are not dependencies")
    check("environment:\\n      name: syntax-production-release" in workflow
          and "vars.SYNTAX_RELEASE_APPROVAL_GATE_CONFIRMED" in workflow,
          "production publishing remains behind the owner-confirmed protected Environment gate")
    check("-memory 1536 -cores 2" in workflow,
          "API 35 emulator guest resources are bounded for hosted TCG runners")
    check(re.search(r"^\s{2}workflow_dispatch:", triggers, re.M) is None,
          "manual release dispatch is absent")
    check("permissions:\n  contents: read" in workflow
          and "  validate:\n" in workflow
          and "    permissions:\n      contents: read" in workflow,
          "workflow defaults and validation job are read-only")
    release_job = workflow.split("  release:\n", 1)[1] if "  release:\n" in workflow else ""
    validation_job = workflow.split("  release:\n", 1)[0].split("jobs:\n", 1)[1]
    check("    if: github.event_name == 'push' && github.ref == 'refs/heads/main' && github.repository == 'PeareMichael/Syntax'" in release_job,
          "production publisher is restricted to direct pushes on this repository main branch")
    check("    needs: validate" in release_job
          and "    permissions:\n      contents: write" in release_job
          and "contents: write" not in validation_job,
          "only the post-validation release job receives contents: write")
    release_steps = release_job.split("    steps:\n", 1)[1] if "    steps:\n" in release_job else ""
    gate_position = release_steps.find("- name: Require owner-confirmed production environment protection")
    checkout_position = release_steps.find("- name: Checkout exact source commit that passed validation")
    secret_positions = [release_steps.find(token) for token in (
        "${{ secrets.SYNTAX_DEV_ANDROID_KEYSTORE_BASE64 }}",
        "${{ secrets.SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64 }}",
        "${{ secrets.SYNTAX_UPDATE_PRIVATE_KEY }}",
    )]
    secret_positions = [position for position in secret_positions if position >= 0]
    check("environment:\n      name: syntax-production-release" in release_job
          and release_steps.lstrip().startswith("- name: Require owner-confirmed production environment protection") and checkout_position > gate_position
          and secret_positions and min(secret_positions) > checkout_position
          and "vars.SYNTAX_RELEASE_APPROVAL_GATE_CONFIRMED" in release_steps
          and '!= "true"' in release_steps,
          "owner-confirmed protected Environment gate is first and fails closed before checkout or signing secrets")
    tests = workflow.split("      - name: Run JVM unit tests before any signing operation", 1)
    signing = workflow.split("      - name: Verify existing Android signing identity without generating or rotating keys", 1)
    check(len(tests) == 2 and len(signing) == 2 and workflow.index(
        "Run JVM unit tests before any signing operation") < workflow.index(
        "Verify existing Android signing identity without generating or rotating keys"),
        "JVM tests precede all Android signing-secret use")
    check("Run API 35 Android instrumentation tests before any signing operation" in workflow
          and "connectedDebugAndroidTest" in workflow
          and workflow.index("connectedDebugAndroidTest") < workflow.index(
              "Verify existing Android signing identity without generating or rotating keys"),
          "API 35 Android instrumentation tests complete before signing credentials are used")
    check("Independently verify the current published SYNTAX baseline signer" in validation_job
          and "syntax-installed-baseline.apk" in validation_job
          and "apksigner verify --verbose --print-certs" in validation_job
          and "test \"$ACTUAL\" = \"$EXPECTED\"" in validation_job,
          "current official baseline APK signer is independently verified in the read-only job")
    check('"emulator" "system-images;android-35;google_apis;x86_64"' in workflow
          and "emulator -avd syntax-release-api35" in workflow,
          "automatic release validation provisions and runs a pinned API 35 emulator")
    for secret in (
        "SYNTAX_DEV_ANDROID_KEYSTORE_BASE64",
        "SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD",
        "SYNTAX_DEV_ANDROID_KEY_ALIAS",
        "SYNTAX_DEV_ANDROID_KEY_PASSWORD",
        "SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64",
        "SYNTAX_UPDATE_PRIVATE_KEY",
    ):
        check(secret in release_job and secret not in validation_job,
              "existing permanent Android signing secret is confined to release job: " + secret)
    check("EXPECTED_CERT_SHA256" in workflow and "keytool -list -v" in workflow
          and "PrivateKeyEntry" in workflow,
          "existing keystore alias and certificate fingerprint are verified before signing")
    check("apksigner verify --verbose --print-certs" in workflow
          and "Signer #1 certificate SHA-256 digest:" in workflow
          and "test \"$ACTUAL\" = \"$EXPECTED\"" in workflow,
          "built APK signer must match the permanent certificate fingerprint")
    check("SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64" in workflow
          and "browser_update_public_key" in workflow
          and "openssl dgst -sha256 -verify" in workflow,
          "separate update-manifest key is matched to the app-pinned public key")
    check("keytool -genkey" not in workflow and "openssl genpkey" not in workflow
          and "keytool -genseckey" not in workflow,
          "workflow never generates or rotates signing keys")
    check('if [ "$VERSION_CODE" -le "$LATEST_CODE" ]; then' in workflow
          and "publish=false" in workflow,
          "same or lower version code cannot publish")
    check("gh release create" in workflow and "--target \"$SOURCE_SHA\"" in workflow
          and "gh release download" in workflow,
          "verified build is automatically published and downloaded for read-back")
    check("LOCAL_SHA" in workflow and "REMOTE_SHA" in workflow
          and 'test "$LOCAL_SHA" = "$REMOTE_SHA"' in workflow,
          "published APK, manifest and evidence must match build-output hashes")
    check("curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https'" in workflow,
          "latest release metadata and APK downloads require HTTPS")
    check("Remove temporary signing and verification material" in workflow
          and "rm -f" in workflow and "syntax-dev-android.p12" in workflow
          and "update-private.pem" in workflow,
          "temporary keystore and updater private-key files are removed on all outcomes")
    check("manifestAssetCount != 1" in checker
          and "assetSize > MAX_MANIFEST_BYTES" in checker
          and "validateManifestAssetUrl(manifestUrl, releaseTag)" in checker,
          "update discovery rejects missing, duplicate, oversized or wrong-release manifest assets")
    check("validateManifestReleaseBinding(manifest, releaseTag)" in checker
          and 'releaseTag.equals("v" + manifest.versionName)' in checker
          and 'releaseTag + "/syntax.apk"' in checker,
          "signed manifest APK URL and version must match the exact published release")
    check("manifestAssetMustBelongToTheExactLatestReleaseTag" in checker_test
          and "signedManifestMustMatchTheExactPublishedReleaseTagAndApk" in checker_test,
          "unit tests cover release tag and APK binding failures")
    check("storeFile" in gradle and "SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD" in gradle
          and "SYNTAX_DEV_ANDROID_KEY_ALIAS" in gradle,
          "Gradle release signing is injected from the existing protected CI identity")
    check("missing-release-keystore.p12" in gradle,
          "Gradle fails closed when the existing keystore path is not supplied")
    print("All secret-free automatic release workflow checks passed; no signing or publication was run.")


if __name__ == "__main__":
    main()

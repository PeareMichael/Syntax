#!/usr/bin/env python3
"""Secret-free structural checks for the SYNTAX signed release-bundle workflow."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
WORKFLOW = ROOT / ".github/workflows/android-browser-personal-release.yml"
GRADLE = ROOT / "app/build.gradle"
STRINGS = ROOT / "app/src/main/res/values/strings.xml"
CI_WORKFLOW = ROOT / ".github/workflows/syntax-release-pipeline-validation.yml"
PUBLISH_WORKFLOW = ROOT / ".github/workflows/android-browser-release-publish.yml"


def check(condition, label):
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)


def main():
    workflow = WORKFLOW.read_text(encoding="utf-8")
    gradle = GRADLE.read_text(encoding="utf-8")
    strings = STRINGS.read_text(encoding="utf-8")
    ci_workflow = CI_WORKFLOW.read_text(encoding="utf-8")
    publish_workflow = PUBLISH_WORKFLOW.read_text(encoding="utf-8")
    triggers = workflow.split("permissions:", 1)[0]
    check("workflow_dispatch:" in triggers, "manual dispatch only")
    check("authorize_signed_build:" in triggers and "type: boolean" in triggers
          and "required: true" in triggers and "default: false" in triggers,
          "signed-build authorization is required and false by default")
    check("if: ${{ inputs.authorize_signed_build && github.ref == 'refs/heads/main' }}" in workflow,
          "signed job requires explicit approval and the reviewed main branch")
    check(re.search(r"^\s{2}(push|pull_request|schedule|workflow_call):", triggers, re.M) is None,
          "no automatic or reusable signed-build trigger")
    check(re.search(r"permissions:\s*\n\s+contents:\s*read\b", workflow) is not None
          and "contents: write" not in workflow,
          "workflow token is read-only")
    check("gh release create" not in workflow and "gh release upload" not in workflow
          and "softprops/action-gh-release" not in workflow,
          "bundle workflow cannot publish a GitHub Release")
    check("app/build.gradle" in workflow and "versionCode" in workflow and "versionName" in workflow,
          "version metadata is read from selected source")
    check(workflow.count("grep -Ec") >= 3
          and "applicationId[[:space:]]+" in workflow
          and "versionCode[[:space:]]+" in workflow
          and "versionName[[:space:]]+" in workflow,
          "source package and version fields must each have exactly one literal declaration")
    check("gh api repos/PeareMichael/Syntax/releases/latest" in workflow
          and 'test "$VERSION_CODE" -gt "$LATEST_CODE"' in workflow,
          "versionCode must exceed latest published manifest")
    check("git ls-remote --tags origin" in workflow and 'test -z "$TAG_REF"' in workflow,
          "existing release tags are rejected")
    check('syntax.apk' in workflow and 'syntax-update.json' in workflow,
          "updater-compatible asset names are fixed")
    check("EXPECTED_CERT_SHA256" in workflow and "apksigner verify" in workflow
          and "zipalign -c -v 4" in workflow and "aapt dump badging" in workflow,
          "APK identity, signer and alignment are verified")
    check("grep -Ec" in workflow and "Signer #[0-9]+ certificate SHA-256 digest:" in workflow
          and "eq 1" in workflow and "apk-signature.txt" in workflow,
          "APK must contain exactly one verified signing certificate")
    check("browser_update_public_key" in workflow and "openssl dgst -sha256 -verify" in workflow,
          "manifest signature is verified against the app-pinned key")
    latest_check = workflow.split('LATEST_SIGNATURE="$(jq -er', 1)[1].split('test "$VERSION_CODE" -gt "$LATEST_CODE"', 1)[0]
    check("latest-signature.bin" in latest_check
          and 'openssl dgst -sha256 -verify "$RUNNER_TEMP/latest-public.pem"' in latest_check
          and '[[ "$LATEST_CODE" =~ ^[1-9][0-9]*$ ]]' in latest_check
          and '[[ "$LATEST_SHA" =~ ^[0-9a-f]{64}$ ]]' in latest_check,
          "latest published manifest signature, integer version and digest are verified before monotonicity is trusted")
    check('keys == ["apkUrl","packageName","sha256","signature","versionCode","versionName"]' in workflow,
          "latest manifest schema is exact before version comparison")
    check('EXPECTED_MANIFEST_URL="https://github.com/PeareMichael/Syntax/releases/download/$LATEST_TAG/syntax-update.json"' in workflow
          and 'test "$MANIFEST_URL" = "$EXPECTED_MANIFEST_URL"' in workflow
          and 'curl --fail --silent --show-error --location --proto \'=https\' --proto-redir \'=https\'' in workflow,
          "signed-bundle manifest download is pinned to the canonical HTTPS release asset URL")
    check(re.search(r"^\s{4}env:\s*$", workflow, re.M) is None,
          "no job-level environment leaks secrets across steps")
    tests = workflow.split("      - name: Run JVM tests without signing credentials", 1)[1].split(
        "      - name: Assemble signed APK with minimum required credentials", 1)[0]
    check("./gradlew --no-daemon clean testDebugUnitTest" in tests and "secrets." not in tests,
          "JVM tests run without signing credentials")
    build = workflow.split("      - name: Assemble signed APK with minimum required credentials", 1)[1].split(
        "      - name: Verify APK identity", 1)[0]
    check("assembleRelease" in build and "SYNTAX_DEV_ANDROID_KEYSTORE_PASSWORD: ${{ secrets." in build,
          "only APK assembly receives scoped Android signing credentials")
    manifest = workflow.split("      - name: Generate and verify signed manifest", 1)[1].split(
        "      - name: Upload one versioned review artifact only", 1)[0]
    check("SYNTAX_UPDATE_MANIFEST_PRIVATE_KEY_BASE64: ${{ secrets." in manifest
          and "SYNTAX_UPDATE_PRIVATE_KEY_LEGACY: ${{ secrets." in manifest,
          "updater private key is scoped to manifest generation")
    check("retention-days: 7" in workflow and "release-evidence/syntax.apk" in workflow
          and "release-evidence/syntax-update.json" in workflow
          and "release-evidence/release-evidence.txt" in workflow,
          "single seven-day review artifact contains exact bundle files")
    cleanup = workflow.split("      - name: Remove temporary signing material", 1)[1]
    check(all(name in cleanup for name in (
        "syntax-dev-android.p12", "update-private.pem", "update-public.der",
        "update-public.pem", "update-signature.bin", "update-payload.txt",
        "latest-update.json", "latest-public.der", "latest-public.pem",
        "latest-signature.bin", "latest-payload.txt",
    )), "always-run cleanup removes temporary keystore and updater signing material")
    check("No GitHub Release was created or changed." in workflow
          and "Remove temporary signing material" in workflow,
          "no publication claim and temporary signing files are cleaned")
    action_refs = re.findall(r"^\s*uses:\s*[^@\s]+@([^\s#]+)", workflow + "\\n" + publish_workflow, re.M)
    check(bool(action_refs) and all(re.fullmatch(r"[0-9a-f]{40}", ref) for ref in action_refs),
          "all third-party workflow actions are pinned to immutable full commit SHAs")
    check("ShellCheck embedded Bash workflow scripts" in ci_workflow
          and "shellcheck --severity=error --shell=bash" in ci_workflow,
          "CI runs ShellCheck on all extracted workflow Bash scripts")
    check("Validate GitHub Actions workflow semantics with pinned actionlint" in ci_workflow
          and "github.com/rhysd/actionlint/cmd/actionlint@v1.7.7" in ci_workflow,
          "CI runs a pinned actionlint version against all release and validation workflows")
    check("Syntax-check embedded Bash workflow scripts" in ci_workflow
          and 'system("bash", "-n", script)' in ci_workflow
          and 'require "tmpdir"' in ci_workflow,
          "CI extracts every workflow run block and validates embedded Bash syntax")
    check("keytool -genkey" not in workflow and "openssl genpkey" not in workflow,
          "no signing key generation or rotation")
    app_id = re.search(r"applicationId\s+'([^']+)'", gradle)
    pinned = re.search(r'<string name="browser_update_public_key">([^<]+)</string>', strings)
    check(app_id is not None and app_id.group(1) == "com.pearemichael.syntax",
          "package identity matches established SYNTAX application ID")
    check(pinned is not None and len(pinned.group(1).strip()) > 100,
          "app-pinned updater public key is present")
    print("All secret-free release pipeline checks passed; no build, signing or publication was run.")


if __name__ == "__main__":
    main()

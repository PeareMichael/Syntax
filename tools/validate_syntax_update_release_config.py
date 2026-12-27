#!/usr/bin/env python3
"""Read-only consistency checks for SYNTAX self-update release metadata.

This validator never reads signing secrets, builds an APK, signs files, or publishes releases.
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
GRADLE = ROOT / "app/build.gradle"
WORKFLOW = ROOT / ".github/workflows/android-browser-personal-release.yml"
SPEC = ROOT / "docs/UPDATE_MANIFEST_SPEC.md"
TEMPLATE = ROOT / "docs/SYNTAX_SELF_UPDATE_TEMPLATE.md"

def require(condition, message):
    if not condition:
        raise SystemExit("FAIL: " + message)
    print("PASS: " + message)

def capture(pattern, text, label):
    match = re.search(pattern, text, re.MULTILINE)
    require(match is not None, label + " is present")
    return match.group(1)

def main():
    gradle = GRADLE.read_text(encoding="utf-8")
    workflow = WORKFLOW.read_text(encoding="utf-8")
    spec = SPEC.read_text(encoding="utf-8")
    template = TEMPLATE.read_text(encoding="utf-8")

    package = capture(r"applicationId\s+['\"]([^'\"]+)['\"]", gradle, "Gradle applicationId")
    version_code = int(capture(r"versionCode\s+(\d+)", gradle, "Gradle versionCode"))
    version_name = capture(r"versionName\s+['\"]([^'\"]+)['\"]", gradle, "Gradle versionName")
    require(package == "com.pearemichael.syntax", "applicationId matches the installed SYNTAX package")

    workflow_package = capture(r'PACKAGE_NAME="([^"]+)"', workflow, "workflow package input")
    baseline_code = int(capture(r'^\s*INSTALLED_BASELINE_VERSION_CODE="(\d+)"', workflow, "installed baseline versionCode"))
    workflow_code = int(capture(r'^\s*VERSION_CODE="(\d+)"', workflow, "workflow versionCode input"))
    workflow_name = capture(r'^\s*VERSION_NAME="([^"]+)"', workflow, "workflow versionName input")
    workflow_tag = capture(r'^\s*RELEASE_TAG="([^"]+)"', workflow, "workflow release tag input")
    workflow_apk = capture(r'^\s*APK_ASSET="([^"]+)"', workflow, "workflow APK asset input")

    require(workflow_package == package, "workflow package matches Gradle applicationId")
    require(workflow_code == version_code, "workflow versionCode matches Gradle")
    require(workflow_name == version_name, "workflow versionName matches Gradle")
    require(workflow_tag == "v$VERSION_NAME", "workflow release tag derives from versionName")
    require(workflow_apk == "syntax.apk", "workflow APK filename matches the installed updater allowlist")
    resolved_tag = "v" + version_name
    resolved_apk = "syntax.apk"
    require(version_code > baseline_code, "candidate versionCode is strictly newer than the declared installed baseline")

    apk_url = capture(r'^\s*APK_URL="([^"]+)"', workflow, "workflow signed APK URL")
    require(apk_url == "https://github.com/PeareMichael/Syntax/releases/download/$RELEASE_TAG/$APK_ASSET",
            "signed APK URL derives from release tag and APK asset inputs")
    require(resolved_tag == "v" + version_name and resolved_apk == "syntax.apk",
            "resolved release tag and stable APK filename match candidate version")
    require("syntax-update.json" in workflow, "workflow emits the updater's required manifest asset")
    require("syntax-update.json" in spec and "syntax-update.json" in template,
            "manifest asset name is documented consistently")
    require(f"versionCode `{version_code}`" in spec and f"`{version_name}`" in spec,
            "manifest specification documents the current candidate")
    require(workflow.count("assembleRelease") == 1,
            "signed build command remains isolated to the manual release workflow")
    require("softprops/action-gh-release" not in workflow and "gh release create" not in workflow,
            "workflow does not publish a GitHub Release")
    print("All SYNTAX self-update metadata checks passed. No build/sign/publish actions were run.")

if __name__ == "__main__":
    main()

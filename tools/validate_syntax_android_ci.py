#!/usr/bin/env python3
"""Secret-free structural checks for SYNTAX Android emulator CI."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
DEBUG = (ROOT / ".github/workflows/android-browser-build.yml").read_text(encoding="utf-8")
RELEASE = (ROOT / ".github/workflows/syntax-auto-release.yml").read_text(encoding="utf-8")
CHECKER = (ROOT / "tools/verify_syntax_android_instrumentation.py").read_text(encoding="utf-8")
TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java").read_text(encoding="utf-8")
def check(condition: bool, label: str) -> None:
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)
def main() -> None:
    for label, workflow in (("debug", DEBUG), ("release validation", RELEASE)):
        check("settings put global package_verifier_enable 0" in workflow and "settings put global verifier_verify_adb_installs 0" in workflow,
              label + " emulator disables slow package verification for CI-only APK installs")
        check("tools/verify_syntax_android_instrumentation.py" in workflow and "connectedDebugAndroidTest" in workflow,
              label + " workflow enforces executed API 35 instrumentation results")
    check('totals["tests"] < 4' in CHECKER and 'totals["failures"]' in CHECKER and 'totals["errors"]' in CHECKER and 'totals["skipped"]' in CHECKER,
          "instrumentation result validator rejects missing, failed, errored or skipped tests")
    check(TESTS.count("@Test") >= 4, "browser smoke-test source contains at least four executable tests")
    check("adb logcat -d -v threadtime" in DEBUG and "syntax-emulator.log" in DEBUG,
          "debug CI preserves unfiltered logcat and emulator diagnostics")
    check('service check settings' in DEBUG and 'cmd package path android' in DEBUG and 'services_ready' in DEBUG,
          "debug CI waits for Settings and Package Manager after the boot-completed property")
    check('Android boot property completed but Settings/Package Manager services did not become ready.' in DEBUG,
          "debug CI fails closed with diagnostics when Android system services never become ready")
    check("-memory 1536 -cores 2" in DEBUG and "-memory 1536 -cores 2" in RELEASE,
          "debug and production API 35 emulators bound guest RAM and CPU on TCG runners")
    print("All secret-free Android CI structure checks passed.")
if __name__ == "__main__":
    main()

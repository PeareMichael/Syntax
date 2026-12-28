#!/usr/bin/env python3
"""Secret-free structural checks for SYNTAX Android CI and phone acceptance boundary."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
DEBUG = (ROOT / ".github/workflows/android-browser-build.yml").read_text(encoding="utf-8")
UNIT = (ROOT / ".github/workflows/android-browser-unit-tests.yml").read_text(encoding="utf-8")
RELEASE = (ROOT / ".github/workflows/syntax-auto-release.yml").read_text(encoding="utf-8")
CHECKER = (ROOT / "tools/verify_syntax_android_instrumentation.py").read_text(encoding="utf-8")
TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java").read_text(encoding="utf-8")
def check(condition: bool, label: str) -> None:
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)
def main() -> None:
    check("connectedDebugAndroidTest" not in DEBUG and "emulator -avd" not in DEBUG and "system-images;android-35" not in DEBUG,
          "debug CI does not provision or run emulator acceptance tests")
    check("testDebugUnitTest" in DEBUG and "testDebugUnitTest" in UNIT
          and "compileDebugAndroidTestJavaWithJavac" in UNIT,
          "debug and unit CI run JVM tests and compile instrumentation sources without executing device tests")
    check("connectedDebugAndroidTest" not in RELEASE and "emulator -avd" not in RELEASE and "system-images;android-35" not in RELEASE,
          "automatic release validation defers device acceptance to the owner's phone")
    check("testDebugUnitTest" in RELEASE,
          "automatic release validation retains JVM regression tests before any signing operation")
    check("phone" in RELEASE.lower() or "phone" in (ROOT / "docs/UPDATE_SYSTEM.md").read_text(encoding="utf-8").lower(),
          "phone acceptance is explicitly documented as the device-level validation route")
    check('totals["tests"] < 4' in CHECKER and 'totals["failures"]' in CHECKER and 'totals["errors"]' in CHECKER and 'totals["skipped"]' in CHECKER,
          "retained instrumentation result validator rejects missing, failed, errored or skipped tests")
    check(TESTS.count("@Test") >= 4, "browser smoke-test source remains available for later phone/device acceptance")
    print("All secret-free Android CI checks passed; emulator execution is intentionally deferred to phone acceptance.")
if __name__ == "__main__":
    main()

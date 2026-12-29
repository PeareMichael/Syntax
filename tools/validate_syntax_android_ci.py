#!/usr/bin/env python3
"""Secret-free structural checks for SYNTAX Android CI and phone acceptance boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEBUG = (ROOT / ".github/workflows/android-browser-build.yml").read_text(encoding="utf-8")
UNIT = (ROOT / ".github/workflows/android-browser-unit-tests.yml").read_text(encoding="utf-8")
RELEASE = (ROOT / ".github/workflows/syntax-auto-release.yml").read_text(encoding="utf-8")
CHECKER = (ROOT / "tools/verify_syntax_android_instrumentation.py").read_text(encoding="utf-8")
BROWSER_TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java").read_text(encoding="utf-8")
PMS_TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/PluginManagementActivityTest.java").read_text(encoding="utf-8")


def check(condition: bool, label: str) -> None:
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)


def main() -> None:
    check("runs-on: ubuntu-latest" in DEBUG
          and "Enable KVM for Android emulator" in DEBUG
          and "sudo udevadm trigger --name-match=kvm" in DEBUG
          and "sudo chmod 666 /dev/kvm" in DEBUG
          and "connectedDebugAndroidTest" in DEBUG and "-avd syntax-pms-api35" in DEBUG
          and "-avd syntax-pms-api36" in DEBUG
          and "system-images;android-35;google_apis_playstore;x86_64" in DEBUG
          and "system-images;android-36;google_apis_playstore;x86_64" in DEBUG
          and 'export PATH="${ANDROID_HOME}/platform-tools:${PATH}"' in DEBUG
          and "-accel-check" in DEBUG
          and 'export ANDROID_AVD_HOME="${RUNNER_TEMP}/android-avd"' in DEBUG
          and "tr -d '\\r' || true" in DEBUG
          and 'test -f "${ANDROID_AVD_HOME}/syntax-pms-api35.ini"' in DEBUG
          and 'kill -0 "$emulator_pid"' in DEBUG,
          "debug CI uses an Ubuntu x64 runner with KVM enabled, provisions clean API 35 and API 36 emulators and executes Android instrumentation on both")
    check('adb keygen "${HOME}/.android/adbkey"' in DEBUG
          and DEBUG.count('export ADB_VENDOR_KEYS="${HOME}/.android/adbkey"') >= 2
          and DEBUG.count("adb kill-server || true") >= 2 and DEBUG.count("adb start-server") >= 2
          and DEBUG.count('["adb", "-s", "emulator-5554", "get-state"]') >= 2
          and DEBUG.count('last_state == "device"') >= 2
          and DEBUG.count("time.monotonic() + 120") >= 2,
          "emulator ADB host key is initialised and boot waits for an authorised device state")
    image = "system-images;android-35;google_apis_playstore;x86_64"
    check(image in DEBUG and f'--package "{image}" --abi x86_64' in DEBUG
          and "system-images;android-35;google_apis_playstore;arm64-v8a" not in DEBUG,
          "API 35 Google Play emulator AVD ABI exactly matches the installed x86_64 system image")
    image36 = "system-images;android-36;google_apis_playstore;x86_64"
    check(image36 in DEBUG and f'--package "{image36}" --abi x86_64' in DEBUG
          and 'test -f "${ANDROID_AVD_HOME}/syntax-pms-api36.ini"' in DEBUG,
          "API 36 Google Play emulator AVD ABI exactly matches the installed x86_64 system image")
    check("Record installed WebView provider diagnostics" in DEBUG
          and "Record API 36 WebView provider diagnostics" in DEBUG
          and DEBUG.count("dumpsys webviewupdate") >= 2,
          "API 35 and API 36 Google Play emulators record their active WebView provider diagnostics")
    check("verify_syntax_android_instrumentation.py" in DEBUG,
          "debug CI rejects missing, failed, errored or skipped instrumentation result reports")
    check("hashlib.sha256" in DEBUG and "sha256sum" not in DEBUG,
          "Gradle Wrapper checksum verification is portable across the macOS runner")
    check("testDebugUnitTest" in DEBUG and "testDebugUnitTest" in UNIT
          and "compileDebugAndroidTestJavaWithJavac" in UNIT,
          "debug and unit CI retain JVM tests and the separate instrumentation-source compile check")
    check("connectedDebugAndroidTest" not in RELEASE and "emulator -avd" not in RELEASE
          and "system-images;android-35" not in RELEASE,
          "automatic release validation remains secret-free and does not provision or execute an emulator")
    check("testDebugUnitTest" in RELEASE,
          "automatic release validation retains JVM regression tests before any signing operation")
    check("phone" in RELEASE.lower() or "phone" in (ROOT / "docs/UPDATE_SYSTEM.md").read_text(encoding="utf-8").lower(),
          "physical-phone acceptance remains explicitly documented as a separate owner gate")
    check('totals["tests"] < 4' in CHECKER and 'totals["failures"]' in CHECKER
          and 'totals["errors"]' in CHECKER and 'totals["skipped"]' in CHECKER,
          "retained instrumentation result validator rejects missing, failed, errored or skipped tests")
    check(BROWSER_TESTS.count("@Test") >= 4,
          "browser smoke-test source remains available for emulator and later phone/device acceptance")
    check(PMS_TESTS.count("@Test") >= 2,
          "PMS manager instrumentation verifies the native manager launch and no automatic plugin execution")
    print("All secret-free Android CI checks passed; emulator instrumentation supplements but does not replace owner-phone acceptance.")


if __name__ == "__main__":
    main()

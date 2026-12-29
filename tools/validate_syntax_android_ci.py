#!/usr/bin/env python3
"""Secret-free structural checks for SYNTAX Android CI and phone acceptance boundary."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEBUG = (ROOT / ".github/workflows/android-browser-build.yml").read_text(encoding="utf-8")
UNIT = (ROOT / ".github/workflows/android-browser-unit-tests.yml").read_text(encoding="utf-8")
RELEASE = (ROOT / ".github/workflows/syntax-auto-release.yml").read_text(encoding="utf-8")
CHECKER = (ROOT / "tools/verify_syntax_android_instrumentation.py").read_text(encoding="utf-8")
ANDROIDX_RUNTIME = (ROOT / "app/src/main/java/com/pearemichael/syntax/plugin/AndroidXPluginRuntime.java").read_text(encoding="utf-8")
BOOTSTRAP_TEST = (ROOT / "app/src/test/java/com/pearemichael/syntax/plugin/AndroidXPluginRuntimeBootstrapTest.java").read_text(encoding="utf-8")
WEBVIEW_UPDATER = (ROOT / "tools/update_webview_from_play_store.py").read_text(encoding="utf-8")
BROWSER_TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/BrowserEngineSmokeTest.java").read_text(encoding="utf-8")
PMS_TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/PluginManagementActivityTest.java").read_text(encoding="utf-8")
CAPABILITY_TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/plugin/PluginJavaScriptSandboxCapabilityTest.java").read_text(encoding="utf-8")
COMPOSITION_ROOT_TESTS = (ROOT / "app/src/androidTest/java/com/pearemichael/syntax/plugin/PluginRuntimeCompositionRootTest.java").read_text(encoding="utf-8")


def check(condition: bool, label: str) -> None:
    if not condition:
        raise SystemExit("FAIL: " + label)
    print("PASS: " + label)


def main() -> None:
    compile(WEBVIEW_UPDATER, "tools/update_webview_from_play_store.py", "exec")
    check("runs-on: ubuntu-latest" in DEBUG
          and "Enable KVM for Android emulator" in DEBUG
          and "sudo udevadm trigger --name-match=kvm" in DEBUG
          and "sudo chmod 666 /dev/kvm" in DEBUG
          and "connectedDebugAndroidTest" in DEBUG and "-avd syntax-pms-api35" in DEBUG
          and "system-images;android-35;google_apis_playstore;x86_64" in DEBUG
          and 'export PATH="${ANDROID_HOME}/platform-tools:${PATH}"' in DEBUG
          and "-accel-check" in DEBUG
          and 'export ANDROID_AVD_HOME="${RUNNER_TEMP}/android-avd"' in DEBUG
          and "tr -d '\\r' || true" in DEBUG
          and 'test -f "${ANDROID_AVD_HOME}/syntax-pms-api35.ini"' in DEBUG
          and 'kill -0 "$emulator_pid"' in DEBUG,
          "debug CI uses an Ubuntu x64 runner with KVM enabled, provisions a clean API 35 emulator and executes Android instrumentation")
    check('adb keygen "${HOME}/.android/adbkey"' in DEBUG
          and 'export ADB_VENDOR_KEYS="${HOME}/.android/adbkey"' in DEBUG
          and "adb kill-server || true" in DEBUG and "adb start-server" in DEBUG
          and '["adb", "-s", "emulator-5554", "get-state"]' in DEBUG
          and 'last_state == "device"' in DEBUG and "time.monotonic() + 120" in DEBUG,
          "emulator ADB host key is initialised and boot waits for an authorised device state")
    image = "system-images;android-35;google_apis_playstore;x86_64"
    check(image in DEBUG and f'--package "{image}" --abi x86_64' in DEBUG
          and "system-images;android-35;google_apis_playstore;arm64-v8a" not in DEBUG,
          "API 35 Google Play emulator AVD ABI exactly matches the installed x86_64 system image")
    check("Record installed WebView provider diagnostics" in DEBUG and "dumpsys webviewupdate" in DEBUG,
          "API 35 Google Play emulator records its active WebView provider diagnostics")
    check("Update disposable API 35 WebView through official Google Play" in DEBUG
          and "update_webview_from_play_store.py --expected-major 160" in DEBUG
          and "market://details?id=com.google.android.webview" in WEBVIEW_UPDATER
          and "com.google.android.webview" in WEBVIEW_UPDATER
          and "No APK was sideloaded" in WEBVIEW_UPDATER
          and "--diagnostics-file" in DEBUG
          and "webview-update-diagnostics.json" in DEBUG
          and "safe_ui_summary" in WEBVIEW_UPDATER
          and "exact_clickable_update_count" in WEBVIEW_UPDATER
          and "network_snapshot" in WEBVIEW_UPDATER
          and "\\bVALIDATED\\b" in WEBVIEW_UPDATER
          and "Google Play is presenting a sign-in prompt" in WEBVIEW_UPDATER
          and "Unattended account sign-in is not attempted" in WEBVIEW_UPDATER
          and "sign_in_prompt_detected" in WEBVIEW_UPDATER
          and "Play Store sign-in state detected" in WEBVIEW_UPDATER
          and "arbitrary UI text or account data" in WEBVIEW_UPDATER,
          "API 35 test obtains official WebView 160 through Play Store only, without sideloading")
    check("id: webview_update" in DEBUG and "continue-on-error: true" in DEBUG
          and "steps.webview_update.outcome" in DEBUG
          and "Probe official API 37.2 Google Play WebView provider" in DEBUG
          and "system-images;android-37.2;google_apis_playstore;x86_64" in DEBUG
          and "api37_probe.outputs.webview160_active" in DEBUG
          and "Enforce WebView 160 and successful production runtime acceptance" in DEBUG
          and DEBUG.index("Run unit tests and assemble debug APK through the verified Wrapper")
              < DEBUG.index("Enforce WebView 160 and successful production runtime acceptance")
          and DEBUG.index("Probe official API 37.2 Google Play WebView provider")
              < DEBUG.index("Enforce WebView 160 and successful production runtime acceptance"),
          "API 35 tests continue after Play Store blockage; official API 37.2 Google Play is probed and final acceptance remains gated")
    check('catch(_){ }}}}}),' in ANDROIDX_RUNTIME
          and "events.set(event,handler)" in ANDROIDX_RUNTIME
          and 'bootstrap.contains("catch(_){ }}}}}),writable:false")' in BOOTSTRAP_TEST,
          "production JavaScript host-bridge bootstrap has balanced callback delimiters with a JVM regression guard")
    check("SYNTAX_PMS_FEATURE_PROBE" in COMPOSITION_ROOT_TESTS
          and "RESULT=FAIL_CLOSED" in COMPOSITION_ROOT_TESTS
          and "RESULT=PRODUCTION_RUNTIME_STARTED" in COMPOSITION_ROOT_TESTS
          and "RESULT=HOST_BROKER_ROUND_TRIP_PASSED" in COMPOSITION_ROOT_TESTS
          and "RESULT=RUNTIME_STOPPED" in COMPOSITION_ROOT_TESTS
          and "PASS: runtime stop closed the session and consumed one-shot approval cannot be reused." in COMPOSITION_ROOT_TESTS
          and "SYNTAX_PMS_CAPABILITIES" in CAPABILITY_TESTS,
          "Instrumentation emits explicit provider feature, fail-closed, production startup, broker round-trip and stop evidence")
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
    check("SYNTAX_PMS_CAPABILITIES" in CAPABILITY_TESTS
          and "JS_FEATURE_ISOLATE_MAX_HEAP_SIZE" in CAPABILITY_TESTS
          and "JS_FEATURE_ISOLATE_TERMINATION" in CAPABILITY_TESTS
          and "JS_FEATURE_MESSAGE_PORTS" in CAPABILITY_TESTS
          and "JS_FEATURE_PROMISE_RETURN" in CAPABILITY_TESTS,
          "Android capability instrumentation logs each of the four mandatory JavaScriptSandbox feature results")
    check("SYNTAX_PMS_RUNTIME" in COMPOSITION_ROOT_TESTS
          and "FAIL_CLOSED: missing mandatory features=" in COMPOSITION_ROOT_TESTS
          and "host-broker health-summary/panel round trip" in COMPOSITION_ROOT_TESTS
          and "runtime stop closed the session" in COMPOSITION_ROOT_TESTS,
          "production composition-root instrumentation distinguishes fail-closed results from successful broker execution and stop")
    print("All secret-free Android CI checks passed; emulator instrumentation supplements but does not replace owner-phone acceptance.")


if __name__ == "__main__":
    main()

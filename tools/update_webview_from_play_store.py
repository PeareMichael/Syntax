#!/usr/bin/env python3
"""Update the disposable API 35 Google Play emulator's WebView from Play Store.

Only the official com.google.android.webview provider is touched. The script
never sideloads APKs, changes signing, or interacts with a physical device.
"""
from __future__ import annotations

import argparse
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET


ADB = ["adb", "-s", "emulator-5554"]


def adb(*args: str, timeout: int = 30, check: bool = True) -> str:
    result = subprocess.run(
        ADB + list(args), text=True, stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT, timeout=timeout,
    )
    if check and result.returncode:
        raise RuntimeError(f"adb {' '.join(args)} failed ({result.returncode}): {result.stdout}")
    return result.stdout.strip()


def provider_version() -> str | None:
    output = adb("shell", "dumpsys", "package", "com.google.android.webview", check=False)
    match = re.search(r"(?m)^\s*versionName=([^\s]+)", output)
    return match.group(1) if match else None


def update_button_bounds(xml_text: str) -> tuple[int, int] | None:
    try:
        root = ET.fromstring(xml_text)
    except ET.ParseError:
        return None
    for node in root.iter("node"):
        text = (node.attrib.get("text") or "").strip().casefold()
        desc = (node.attrib.get("content-desc") or "").strip().casefold()
        if (text == "update" or desc == "update") and node.attrib.get("clickable") == "true":
            bounds = node.attrib.get("bounds", "")
            match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
            if match:
                left, top, right, bottom = map(int, match.groups())
                return ((left + right) // 2, (top + bottom) // 2)
    return None


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--expected-major", type=int, default=160)
    parser.add_argument("--timeout-seconds", type=int, default=360)
    args = parser.parse_args()

    serial = adb("get-serialno")
    if serial != "emulator-5554":
        raise RuntimeError(f"Refusing non-disposable target: {serial}")
    before = provider_version()
    print(f"Disposable emulator serial: {serial}")
    print(f"Initial official WebView package version: {before or 'not installed'}")

    if before and before.split(".", 1)[0] == str(args.expected_major):
        print("Expected WebView major already installed; checking active provider.")
    else:
        adb("shell", "am", "start", "-a", "android.intent.action.VIEW",
            "-d", "market://details?id=com.google.android.webview",
            "-p", "com.android.vending")
        deadline = time.monotonic() + args.timeout_seconds
        tapped = False
        last_version = before
        while time.monotonic() < deadline:
            current = provider_version()
            if current != last_version:
                print(f"WebView package version now: {current or 'unavailable'}")
                last_version = current
            if current and current.split(".", 1)[0] == str(args.expected_major):
                break
            adb("shell", "uiautomator", "dump", "/sdcard/syntax-play-store.xml", check=False)
            xml_text = adb("shell", "cat", "/sdcard/syntax-play-store.xml", check=False)
            bounds = update_button_bounds(xml_text)
            if bounds and not tapped:
                print("Play Store exposes the official WebView Update action; tapping it.")
                adb("shell", "input", "tap", str(bounds[0]), str(bounds[1]))
                tapped = True
            elif bounds and tapped:
                # Play Store can show a second confirmation button; only tap
                # the exact accessible Update control, never arbitrary UI.
                adb("shell", "input", "tap", str(bounds[0]), str(bounds[1]))
            time.sleep(10)
        current = provider_version()
        if not current or current.split(".", 1)[0] != str(args.expected_major):
            raise RuntimeError(
                f"Official Play Store update did not provide WebView major "
                f"{args.expected_major} within {args.timeout_seconds}s; observed {current!r}. "
                "No APK was sideloaded."
            )

    active = adb("shell", "dumpsys", "webviewupdate")
    print("Active WebView provider diagnostics:")
    print(active)
    if "com.google.android.webview" not in active:
        raise RuntimeError("Google's official WebView package is not shown by provider diagnostics.")
    if not re.search(r"(?<!\d)160\.\d+\.\d+\.\d+", active):
        raise RuntimeError(
            "WebView package version is 160, but active-provider diagnostics do not confirm "
            "an active 160.x build. Runtime feature probes remain authoritative."
        )
    print("PASS: official Google WebView 160 is the active provider on the disposable emulator.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"ERROR: {error}", file=sys.stderr)
        raise SystemExit(1)

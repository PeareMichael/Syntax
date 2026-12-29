#!/usr/bin/env python3
"""Update disposable API 35 Google Play emulator WebView through Play Store only.

Diagnostics are deliberately allow-listed: package versions, activity/package
identifiers, and counts of exact generic UI action labels. No screenshots,
arbitrary UI text, account identifiers, or personal data are collected.
"""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ADB = ["adb", "-s", "emulator-5554"]
SAFE_LABELS = {
    "update", "install", "open", "pending", "waiting", "retry", "try again",
    "sign in", "continue", "not now", "accept", "download",
    "check your connection", "something went wrong", "app not available",
}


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


def exact_update_nodes(xml_text: str) -> list[tuple[int, int]]:
    """Return bounds only for clickable nodes whose exact label is Update."""
    try:
        root = ET.fromstring(xml_text)
    except ET.ParseError:
        return []
    matches = []
    for node in root.iter("node"):
        text = (node.attrib.get("text") or "").strip().casefold()
        desc = (node.attrib.get("content-desc") or "").strip().casefold()
        if (text == "update" or desc == "update") and node.attrib.get("clickable") == "true":
            match = re.fullmatch(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]",
                                 node.attrib.get("bounds", ""))
            if match:
                left, top, right, bottom = map(int, match.groups())
                matches.append(((left + right) // 2, (top + bottom) // 2))
    return matches


def safe_ui_summary(xml_text: str) -> dict[str, int]:
    counts = {label: 0 for label in sorted(SAFE_LABELS)}
    try:
        root = ET.fromstring(xml_text)
    except ET.ParseError:
        return counts
    for node in root.iter("node"):
        for raw in (node.attrib.get("text") or "", node.attrib.get("content-desc") or ""):
            label = raw.strip().casefold()
            if label in counts:
                counts[label] += 1
    return counts


def network_snapshot() -> dict[str, bool]:
    output = adb("shell", "dumpsys", "connectivity", check=False)
    # dumpsys labels the record "NetworkCapabilities", not necessarily
    # "Capabilities" at the beginning of a line. Match capability tokens
    # independent of the diagnostic prefix.
    return {
        "internet_capability": bool(re.search(r"\bINTERNET\b", output)),
        "validated_network": bool(re.search(r"\bVALIDATED\b", output)),
    }


def activity_snapshot() -> dict[str, str | bool | None]:
    activities = adb("shell", "dumpsys", "activity", "activities", check=False)
    windows = adb("shell", "dumpsys", "window", "windows", check=False)
    resumed = re.search(r"(?m)^\s*(?:topResumedActivity|mResumedActivity)[:=].*?\s([A-Za-z0-9_.]+)/", activities)
    focus = re.search(r"(?m)^\s*mCurrentFocus=.*?\s([A-Za-z0-9_.]+)/", windows)
    play_version = adb("shell", "dumpsys", "package", "com.android.vending", check=False)
    version = re.search(r"(?m)^\s*versionName=([^\s]+)", play_version)
    return {
        "resumed_package": resumed.group(1) if resumed else None,
        "focused_package": focus.group(1) if focus else None,
        "play_store_version": version.group(1) if version else None,
    }


def write_diagnostics(path: str | None, serial: str, before: str | None,
                      current: str | None, snapshots: list[dict]) -> None:
    if not path:
        return
    payload = {
        "device_serial": serial,
        "provider_package": "com.google.android.webview",
        "initial_provider_version": before,
        "final_provider_version": current,
        "samples": snapshots,
        "privacy_note": "Allow-listed package/activity metadata and generic action-label counts only; no arbitrary UI text or account data.",
    }
    target = Path(path)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(payload, indent=2, sort_keys=True) + "\n", encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--expected-major", type=int, default=160)
    parser.add_argument("--timeout-seconds", type=int, default=360)
    parser.add_argument("--diagnostics-file")
    args = parser.parse_args()

    serial = adb("get-serialno")
    if serial != "emulator-5554":
        raise RuntimeError(f"Refusing non-disposable target: {serial}")
    before = provider_version()
    print(f"Disposable emulator serial: {serial}")
    print(f"Initial official WebView package version: {before or 'not installed'}")
    snapshots: list[dict] = []
    current = before
    sample_index = 0
    try:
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
                adb("shell", "uiautomator", "dump", "/sdcard/syntax-play-store.xml", check=False)
                xml_text = adb("shell", "cat", "/sdcard/syntax-play-store.xml", check=False)
                buttons = exact_update_nodes(xml_text)
                action_counts = safe_ui_summary(xml_text)
                if sample_index % 3 == 0:
                    snap = {"elapsed_seconds": round(args.timeout_seconds -
                            max(0, deadline - time.monotonic()))}
                    snap.update(activity_snapshot())
                    snap["safe_action_counts"] = action_counts
                    snap["network"] = network_snapshot()
                    snap["exact_clickable_update_count"] = len(buttons)
                    snapshots.append(snap)
                    print("Play Store state sample: " + json.dumps(snap, sort_keys=True))
                sample_index += 1
                if action_counts.get("sign in", 0) and not buttons:
                    sign_in_snapshot = {"elapsed_seconds": round(args.timeout_seconds -
                            max(0, deadline - time.monotonic())),
                        "sign_in_prompt_detected": True,
                        "safe_action_counts": action_counts,
                        "network": network_snapshot(),
                        "exact_clickable_update_count": len(buttons)}
                    sign_in_snapshot.update(activity_snapshot())
                    snapshots.append(sign_in_snapshot)
                    print("Play Store sign-in state detected: " +
                          json.dumps(sign_in_snapshot, sort_keys=True))
                    raise RuntimeError(
                        "Google Play is presenting a sign-in prompt and no exact Update action. "
                        "Unattended account sign-in is not attempted; provide an authorised "
                        "signed-in disposable test environment to continue official delivery."
                    )
                if buttons and not tapped:
                    print("Play Store exposes an exact clickable Update action; tapping it once.")
                    adb("shell", "input", "tap", str(buttons[0][0]), str(buttons[0][1]))
                    tapped = True
                time.sleep(10)
        current = provider_version()
        write_diagnostics(args.diagnostics_file, serial, before, current, snapshots)
        if not current or current.split(".", 1)[0] != str(args.expected_major):
            raise RuntimeError(
                f"Official Play Store update did not provide WebView major "
                f"{args.expected_major} within {args.timeout_seconds}s; observed {current!r}. "
                "No APK was sideloaded."
            )
    except Exception:
        current = provider_version()
        write_diagnostics(args.diagnostics_file, serial, before, current, snapshots)
        raise

    active = adb("shell", "dumpsys", "webviewupdate")
    print("Active WebView provider diagnostics:")
    print(active)
    if "com.google.android.webview" not in active:
        raise RuntimeError("Google's official WebView package is not shown by provider diagnostics.")
    if not re.search(r"(?<!\d)160\.\d+\.\d+\.\d+", active):
        raise RuntimeError("Active-provider diagnostics do not confirm an active 160.x build.")
    print("PASS: official Google WebView 160 is the active provider on the disposable emulator.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as error:
        print(f"ERROR: {error}", file=sys.stderr)
        raise SystemExit(1)

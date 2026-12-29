#!/usr/bin/env python3
"""Fail closed when Android instrumentation did not execute the expected smoke tests."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

def main() -> None:
    results_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("app/build/outputs/androidTest-results/connected/debug")
    reports = sorted(results_dir.glob("*.xml"))
    if not reports:
        raise SystemExit(f"FAIL: no Android instrumentation XML reports in {results_dir}")
    totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
    for report in reports:
        root = ET.parse(report).getroot()
        for key in totals:
            totals[key] += int(root.attrib.get(key, "0"))
    print("Android instrumentation result totals:", totals)
    if totals["tests"] < 4:
        raise SystemExit(f"FAIL: expected at least 4 executed Android instrumentation tests; found {totals['tests']}")
    if totals["failures"] or totals["errors"] or totals["skipped"]:
        raise SystemExit("FAIL: Android instrumentation tests must complete with zero failures, errors and skips")
    print("PASS: Android instrumentation executed at least four tests with no failures, errors or skips")

if __name__ == "__main__":
    main()

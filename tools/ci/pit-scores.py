#!/usr/bin/env python3
"""Scores the mutation reports of PIT and holds them against the thresholds.

The score of a module is the share of its mutations that a test killed, in whole percent, rounded down. A mutation that
no test reaches counts as not killed. The script writes `scores.properties` into --out; when the thresholds file exists,
it fails if a module has no report or scores below its threshold.
"""
import argparse
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

MODULES = ("login", "network", "contract")


def score(report: Path):
    total = killed = 0
    for _, element in ET.iterparse(report, events=("end",)):
        if element.tag == "mutation":
            total += 1
            if element.get("status") == "KILLED":
                killed += 1
            element.clear()
    return killed, total


def read_properties(path: Path):
    values = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            key, value = line.split("=", 1)
            values[key.strip()] = int(value.strip())
    return values


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", required=True)
    parser.add_argument("--thresholds", required=True)
    parser.add_argument("--out", required=True)
    args = parser.parse_args()

    root = Path(args.root)
    scores = {}
    for module in MODULES:
        report = root / module / "target" / "pit-reports" / "mutations.xml"
        if not report.is_file():
            print(f"{module}: no mutation report", file=sys.stderr)
            continue
        killed, total = score(report)
        scores[module] = (killed * 100 // total) if total else 0
        print(f"{module}: {killed} of {total} mutations killed, score {scores[module]}")

    out = Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    (out / "scores.properties").write_text(
        "".join(f"{module}={value}\n" for module, value in sorted(scores.items())), encoding="utf-8")

    thresholds_file = Path(args.thresholds)
    if not thresholds_file.is_file():
        print("no thresholds file: the scores are only recorded")
        return 0
    thresholds = read_properties(thresholds_file)
    failed = False
    for module, threshold in sorted(thresholds.items()):
        if module not in scores:
            print(f"::error::{module} has no mutation report")
            failed = True
        elif scores[module] < threshold:
            print(f"::error::{module} scores {scores[module]}, the threshold is {threshold}")
            failed = True
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())

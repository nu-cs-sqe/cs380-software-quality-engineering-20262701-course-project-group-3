"""Generate a raw killed-mutant badge from a completed PIT XML report."""

import argparse
import json
from pathlib import Path
import xml.etree.ElementTree as ET


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("report", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()

    root = ET.parse(args.report).getroot()
    mutations = root.findall("mutation")
    if root.tag != "mutations" or not mutations:
        raise ValueError("No mutations found in the PIT report")
    if any(not mutation.get("status") for mutation in mutations):
        raise ValueError("Mutation status missing from PIT report")

    total = len(mutations)
    killed = sum(mutation.get("status") == "KILLED" for mutation in mutations)
    score = 100 * killed / total
    if killed == total:
        color = "brightgreen"
    elif score >= 90:
        color = "green"
    elif score >= 75:
        color = "yellow"
    else:
        color = "red"
    badge = {
        "schemaVersion": 1,
        "label": "PIT killed",
        "message": f"{score:.2f}% ({killed}/{total})",
        "color": color,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(badge) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()

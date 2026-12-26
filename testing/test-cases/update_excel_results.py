"""Update Complete_Software_Testing_Suite.xlsx with actual execution results.

Reads JSON result files produced by the Mobile, Website, Security, and Performance
runners and updates matching Test Case IDs without altering unexecuted cases.
"""

from __future__ import annotations

import json
import pathlib
from typing import Any, Dict

import openpyxl

ROOT = pathlib.Path(__file__).resolve().parent.parent
WORKBOOK_PATH = ROOT / "test-cases" / "Complete_Software_Testing_Suite.xlsx"

RESULT_FILES = {
    "Mobile Application Testing": ROOT / "mobile" / "reports" / "mobile_results.json",
    "Website Testing": ROOT / "website" / "reports" / "website_mapped_results.json",
    "Security Testing": ROOT / "security" / "reports" / "security_results.json",
    "Load and Performance Testing": ROOT / "performance" / "reports" / "performance_results.json",
}


def load_results(path: pathlib.Path) -> Dict[str, Dict[str, Any]]:
    if not path.exists():
        return {}
    data = json.loads(path.read_text(encoding="utf-8"))
    return {item["id"]: item for item in data.get("cases", []) if "id" in item}


def main() -> None:
    if not WORKBOOK_PATH.exists():
        raise FileNotFoundError(f"Workbook not found: {WORKBOOK_PATH}")

    wb = openpyxl.load_workbook(WORKBOOK_PATH)
    total_updated = 0

    for sheet_name, json_path in RESULT_FILES.items():
        if sheet_name not in wb.sheetnames:
            continue
        results_map = load_results(json_path)
        if not results_map:
            continue

        ws = wb[sheet_name]
        for row in range(2, ws.max_row + 1):
            tc_id = ws.cell(row=row, column=1).value
            if tc_id in results_map:
                res = results_map[tc_id]
                ws.cell(row=row, column=10).value = res.get("actual", "Executed")
                ws.cell(row=row, column=11).value = res.get("status", "Not Executed")
                ws.cell(row=row, column=15).value = res.get("evidence", "")
                if res.get("remarks"):
                    ws.cell(row=row, column=16).value = res["remarks"]
                total_updated += 1

    wb.save(WORKBOOK_PATH)
    print(f"Updated {total_updated} test case rows in {WORKBOOK_PATH.name}.")


if __name__ == "__main__":
    main()

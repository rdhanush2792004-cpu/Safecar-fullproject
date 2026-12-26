"""Map Playwright JSON test results to Excel Test Case IDs (WEB-XXX)."""

from __future__ import annotations

import json
import pathlib
import re

REPORT_DIR = pathlib.Path(__file__).resolve().parent / "reports"
PW_JSON = REPORT_DIR / "playwright-results.json"
OUT_JSON = REPORT_DIR / "website_mapped_results.json"

ID_RE = re.compile(r"\[(WEB-\d{3})\]")


def walk_suites(suites, out_cases):
    for suite in suites:
        for spec in suite.get("specs", []):
            title = spec.get("title", "")
            ids = ID_RE.findall(title)
            ok = spec.get("ok", False)
            tests = spec.get("tests", [])
            status = "Passed" if ok else "Failed"
            if tests and all(t.get("status") == "skipped" for t in tests):
                status = "Skipped"
            for tc_id in ids:
                out_cases.append(
                    {
                        "id": tc_id,
                        "status": status,
                        "actual": f"Playwright executed '{title}' -> {status}",
                        "evidence": "testing/website/reports/playwright-results.json",
                        "remarks": "Executed against Vite preview server with mocked PHP API routes",
                    }
                )
        walk_suites(suite.get("suites", []), out_cases)


def main() -> None:
    if not PW_JSON.exists():
        print(f"No Playwright JSON found at {PW_JSON}")
        return
    data = json.loads(PW_JSON.read_text(encoding="utf-8"))
    cases = []
    walk_suites(data.get("suites", []), cases)
    OUT_JSON.write_text(json.dumps({"suite": "Website Testing", "cases": cases}, indent=2), encoding="utf-8")
    print(f"Mapped {len(cases)} Playwright website test results to {OUT_JSON.name}.")


if __name__ == "__main__":
    main()

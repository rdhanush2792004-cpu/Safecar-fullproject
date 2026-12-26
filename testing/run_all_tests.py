"""Master test orchestrator for SafeCar Testing Framework.

Runs all supported automated suites (Mobile contracts, Website Playwright E2E,
Security SAST/audit, and Performance benchmarks), maps results to
Complete_Software_Testing_Suite.xlsx, and prints a summary report.
"""

from __future__ import annotations

import pathlib
import subprocess
import sys

TESTING_ROOT = pathlib.Path(__file__).resolve().parent
PYTHON_EXE = sys.executable


def run_step(label: str, cmd: list[str], cwd: pathlib.Path) -> int:
    print(f"\n=== {label} ===")
    proc = subprocess.run(cmd, cwd=str(cwd), check=False)
    print(f"Exit code: {proc.returncode}")
    return proc.returncode


def main() -> int:
    codes = []

    # 1. Mobile contract tests
    codes.append(
        run_step(
            "Mobile Contract & Manifest Tests",
            [
                PYTHON_EXE,
                "-m",
                "pytest",
                "mobile/tests/appium/test_mobile_contracts.py",
                "-v",
                "--junitxml=mobile/reports/mobile_junit.xml",
                "--html=mobile/reports/mobile_report.html",
                "--self-contained-html",
            ],
            TESTING_ROOT,
        )
    )

    # 2. Website Playwright E2E tests
    codes.append(
        run_step(
            "Website Playwright E2E Tests",
            ["npx.cmd", "playwright", "test"],
            TESTING_ROOT / "website",
        )
    )
    run_step(
        "Map Playwright Results to Excel IDs",
        [PYTHON_EXE, "website/map_playwright_to_excel.py"],
        TESTING_ROOT,
    )

    # 3. Security audit tests
    codes.append(
        run_step(
            "Security & Vulnerability Audit Tests",
            [
                PYTHON_EXE,
                "-m",
                "pytest",
                "security/scanners/test_security_suite.py",
                "-v",
                "--junitxml=security/reports/security_junit.xml",
                "--html=security/reports/security_report.html",
                "--self-contained-html",
            ],
            TESTING_ROOT,
        )
    )

    # 4. Performance benchmark tests
    codes.append(
        run_step(
            "Load & Performance Benchmark Tests",
            [
                PYTHON_EXE,
                "-m",
                "pytest",
                "performance/scripts/test_performance_suite.py",
                "-v",
                "--junitxml=performance/reports/performance_junit.xml",
                "--html=performance/reports/performance_report.html",
                "--self-contained-html",
            ],
            TESTING_ROOT,
        )
    )

    # 5. Update Excel Workbook
    run_step(
        "Update Complete_Software_Testing_Suite.xlsx",
        [PYTHON_EXE, "test-cases/update_excel_results.py"],
        TESTING_ROOT,
    )

    return 0 if all(c == 0 for c in codes) else 1


if __name__ == "__main__":
    raise SystemExit(main())

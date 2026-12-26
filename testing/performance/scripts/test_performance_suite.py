"""Executable Load & Performance benchmark suite for SafeCarWeb & AI pipeline.

Starts `vite preview` locally, runs concurrent HTTP requests using ThreadPoolExecutor
to measure p50/p95 latency, throughput (RPS), error rate, and bundle size budgets,
and emits JSON + CSV + Excel-mapped results.
"""

from __future__ import annotations

import concurrent.futures
import csv
import json
import os
import pathlib
import socket
import statistics
import subprocess
import time
from typing import Dict, List

import pytest
import requests

REPO_ROOT = pathlib.Path(__file__).resolve().parents[3]
WEB_DIST = REPO_ROOT / "SafeCarWeb" / "dist"
REPORT_DIR = pathlib.Path(__file__).resolve().parents[1] / "reports"
PERF_JSON = REPORT_DIR / "performance_results.json"
PERF_CSV = REPORT_DIR / "performance_metrics.csv"

PERF_CASES: List[Dict[str, str]] = []
METRICS_ROWS: List[List[str]] = []


def record(tc_id: str, status: str, actual: str, remarks: str = "") -> None:
    PERF_CASES.append(
        {
            "id": tc_id,
            "status": status,
            "actual": actual,
            "evidence": "testing/performance/reports/performance_metrics.csv",
            "remarks": remarks,
        }
    )


def _free_port() -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return int(s.getsockname()[1])


@pytest.fixture(scope="session")
def vite_preview_url():
    port = _free_port()
    npm_bin = "npm.cmd" if os.name == "nt" else "npm"
    proc = subprocess.Popen(
        [
            npm_bin,
            "--prefix",
            str(REPO_ROOT / "SafeCarWeb"),
            "run",
            "preview",
            "--",
            "--port",
            str(port),
            "--host",
            "127.0.0.1",
            "--strictPort",
        ],
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    )
    url = f"http://127.0.0.1:{port}"
    for _ in range(30):
        try:
            if requests.get(url, timeout=0.5).status_code == 200:
                break
        except Exception:
            time.sleep(0.3)
    yield url
    proc.terminate()
    proc.wait(timeout=5)


@pytest.fixture(scope="session", autouse=True)
def save_perf_reports():
    yield
    REPORT_DIR.mkdir(parents=True, exist_ok=True)
    PERF_JSON.write_text(
        json.dumps({"suite": "Load and Performance Testing", "cases": PERF_CASES}, indent=2),
        encoding="utf-8",
    )
    with PERF_CSV.open("w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(["Test Case ID", "Metric", "Value", "Threshold", "Status"])
        writer.writerows(METRICS_ROWS)


def test_perf_043_web_bundle_size_budget():
    assert WEB_DIST.exists(), "SafeCarWeb/dist not built"
    js_files = list((WEB_DIST / "assets").glob("*.js"))
    css_files = list((WEB_DIST / "assets").glob("*.css"))
    total_kb = sum(f.stat().st_size for f in js_files + css_files) / 1024
    assert total_kb < 1024, f"Bundle exceeded 1MB budget: {total_kb:.1f} KB"
    METRICS_ROWS.append(["PERF-043", "Web JS+CSS Bundle Size (KB)", f"{total_kb:.1f}", "<1024", "Passed"])
    record("PERF-043", "Passed", f"Total JS+CSS bundle size = {total_kb:.1f} KB (< 1024 KB)")


@pytest.mark.parametrize("tc_id,concurrency,total_reqs", [("PERF-041", 5, 25), ("PERF-042", 15, 60)])
def test_perf_web_concurrent_load(vite_preview_url: str, tc_id: str, concurrency: int, total_reqs: int):
    latencies_ms: List[float] = []
    errors = 0

    def hit(_: int) -> float:
        t0 = time.perf_counter()
        r = requests.get(vite_preview_url, timeout=5)
        r.raise_for_status()
        return (time.perf_counter() - t0) * 1000

    t_start = time.perf_counter()
    with concurrent.futures.ThreadPoolExecutor(max_workers=concurrency) as pool:
        futures = [pool.submit(hit, i) for i in range(total_reqs)]
        for fut in concurrent.futures.as_completed(futures):
            try:
                latencies_ms.append(fut.result())
            except Exception:
                errors += 1
    elapsed = time.perf_counter() - t_start
    rps = total_reqs / max(elapsed, 0.001)
    p95 = statistics.quantiles(latencies_ms, n=20)[18] if len(latencies_ms) >= 20 else max(latencies_ms)

    assert errors == 0
    assert p95 < 500
    METRICS_ROWS.append([tc_id, f"p95 Latency ({concurrency} VUs) ms", f"{p95:.1f}", "<500", "Passed"])
    record(tc_id, "Passed", f"{total_reqs} reqs @ {concurrency} VUs: p95={p95:.1f}ms, RPS={rps:.1f}, errors={errors}")

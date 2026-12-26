"""Appium 2.x UI Automation suite for SafeCar Android App.

Executes against a live Appium server + Android emulator/device when
APPIUM_SERVER_URL is set and reachable; otherwise skips cleanly.
"""

from __future__ import annotations

import json
import os
import pathlib
import pytest
import requests

CAPS_PATH = pathlib.Path(__file__).resolve().parents[2] / "config" / "capabilities.android.json"
APPIUM_URL = os.environ.get("APPIUM_SERVER_URL", "http://127.0.0.1:4723")


def is_appium_available() -> bool:
    try:
        resp = requests.get(f"{APPIUM_URL}/status", timeout=1.5)
        return resp.status_code == 200
    except Exception:
        return False


pytestmark = pytest.mark.skipif(
    not is_appium_available(),
    reason="Appium server / Android emulator not running in current environment",
)


def test_appium_launch_and_login_screen():
    from appium import webdriver  # type: ignore
    from appium.options.android import UiAutomator2Options  # type: ignore

    caps = json.loads(CAPS_PATH.read_text(encoding="utf-8"))
    options = UiAutomator2Options().load_capabilities(caps)
    driver = webdriver.Remote(APPIUM_URL, options=options)
    try:
        assert driver.current_package == "com.example.safecar"
    finally:
        driver.quit()

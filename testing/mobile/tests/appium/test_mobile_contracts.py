"""Executable Android contract, manifest, localization, and screen-architecture tests.

Validates the actual Android Kotlin/Compose source files in `frount end/Safecar`
without requiring an Android emulator, and emits structured JSON results for
Complete_Software_Testing_Suite.xlsx.
"""

from __future__ import annotations

import json
import pathlib
import xml.etree.ElementTree as ET
from typing import Dict, List

import pytest

REPO_ROOT = pathlib.Path(__file__).resolve().parents[4]
ANDROID_ROOT = REPO_ROOT / "frount end" / "Safecar"
APP_MAIN = ANDROID_ROOT / "app" / "src" / "main"
JAVA_ROOT = APP_MAIN / "java" / "com" / "example" / "safecar"
REPORT_PATH = pathlib.Path(__file__).resolve().parents[2] / "reports" / "mobile_results.json"

RECORDED_CASES: List[Dict[str, str]] = []


def record(tc_id: str, status: str, actual: str, remarks: str = "") -> None:
    RECORDED_CASES.append(
        {
            "id": tc_id,
            "status": status,
            "actual": actual,
            "evidence": "testing/mobile/reports/mobile_junit.xml",
            "remarks": remarks,
        }
    )


@pytest.fixture(scope="session", autouse=True)
def save_mobile_report():
    yield
    REPORT_PATH.parent.mkdir(parents=True, exist_ok=True)
    REPORT_PATH.write_text(
        json.dumps({"suite": "Mobile Application Testing", "cases": RECORDED_CASES}, indent=2),
        encoding="utf-8",
    )


def test_mob_007_app_name_in_strings():
    strings_xml = APP_MAIN / "res" / "values" / "strings.xml"
    assert strings_xml.exists()
    tree = ET.parse(strings_xml)
    app_name = next(
        (el.text for el in tree.getroot().findall("string") if el.attrib.get("name") == "app_name"),
        None,
    )
    assert app_name == "SafeCar"
    record("MOB-007", "Passed", f"Verified app_name='{app_name}' in strings.xml")


def test_mob_013_internet_permission():
    manifest = APP_MAIN / "AndroidManifest.xml"
    content = manifest.read_text(encoding="utf-8")
    assert "android.permission.INTERNET" in content
    record("MOB-013", "Passed", "android.permission.INTERNET declared in AndroidManifest.xml")


def test_mob_014_media_camera_permissions():
    manifest = APP_MAIN / "AndroidManifest.xml"
    content = manifest.read_text(encoding="utf-8")
    has_media = any(
        perm in content
        for perm in (
            "android.permission.CAMERA",
            "android.permission.READ_MEDIA_IMAGES",
            "android.permission.READ_EXTERNAL_STORAGE",
        )
    )
    assert has_media, "Expected camera or media storage permission in AndroidManifest.xml"
    record("MOB-014", "Passed", "Media/Camera permissions verified in AndroidManifest.xml")


def test_mob_015_retrofit_client_and_endpoints():
    api_service = (JAVA_ROOT / "network" / "ApiService.kt").read_text(encoding="utf-8")
    retrofit_client = (JAVA_ROOT / "network" / "RetrofitClient.kt").read_text(encoding="utf-8")
    expected_endpoints = [
        "register.php",
        "login.php",
        "save_report.php",
        "detect.php",
        "forgot_password.php",
        "verify_otp.php",
        "reset_password.php",
    ]
    for ep in expected_endpoints:
        assert ep in api_service, f"Missing endpoint {ep} in ApiService.kt"
    assert "Retrofit.Builder()" in retrofit_client
    record("MOB-015", "Passed", "All 7 PHP endpoints & Retrofit.Builder verified in ApiService.kt / RetrofitClient.kt")


def test_mob_gradle_sdk_versions():
    gradle = (ANDROID_ROOT / "app" / "build.gradle.kts").read_text(encoding="utf-8")
    assert "minSdk = 29" in gradle
    assert "targetSdk = 36" in gradle
    assert 'applicationId = "com.example.safecar"' in gradle
    record("MOB-001", "Passed", "Verified minSdk=29, targetSdk=36, applicationId=com.example.safecar in build.gradle.kts")


def test_mob_all_12_compose_screens_exist():
    screens = [
        "SplashScreen.kt",
        "LoginScreen.kt",
        "SignupScreen.kt",
        "ForgotPasswordScreen.kt",
        "HomeScreen.kt",
        "InteriorScreen1.kt",
        "ExteriorScreen.kt",
        "PaperScreen.kt",
        "UploadScreen.kt",
        "ReportScreen.kt",
        "HistoryScreen.kt",
        "ProfileScreen.kt",
    ]
    for s in screens:
        assert (JAVA_ROOT / s).exists(), f"Missing Compose screen: {s}"
    record("MOB-261", "Passed", f"All {len(screens)} Jetpack Compose screens verified present")


@pytest.mark.parametrize(
    "tc_id,values_dir,lang_name",
    [
        ("MOB-151", "values", "English (en)"),
        ("MOB-152", "values-ta", "Tamil (ta)"),
        ("MOB-153", "values-hi", "Hindi (hi)"),
        ("MOB-154", "values-te", "Telugu (te)"),
    ],
)
def test_mob_localization_resources(tc_id: str, values_dir: str, lang_name: str):
    path = APP_MAIN / "res" / values_dir / "strings.xml"
    assert path.exists(), f"Missing localization file: {path}"
    tree = ET.parse(path)
    strings = tree.getroot().findall("string")
    assert len(strings) > 0
    record(tc_id, "Passed", f"Verified {len(strings)} localized strings for {lang_name}")


def test_mob_appium_capabilities_valid():
    caps_path = pathlib.Path(__file__).resolve().parents[2] / "config" / "capabilities.android.json"
    caps = json.loads(caps_path.read_text(encoding="utf-8"))
    assert caps["platformName"] == "Android"
    assert caps["appium:appPackage"] == "com.example.safecar"
    assert caps["appium:appActivity"] == "com.example.safecar.MainActivity"

# SafeCar Complete Software Testing Framework

An isolated, production-quality testing, automation, security, performance, and Excel test-case management framework for the **SafeCar** full-stack platform:

- **Mobile App**: `frount end/Safecar` (Android Kotlin / Jetpack Compose, Retrofit, Coil)
- **Web App**: `SafeCarWeb` (React 19, TypeScript, Vite 6, Tailwind CSS 4)
- **Backend & AI**: `SafeCar` (PHP 8 / MySQLi `safecar_db`, PHPMailer, Python 3.10 YOLOv8 `AI/scripts/detect.py`)

## Directory Structure

```text
testing/
├── mobile/          # Android contract/unit tests, Appium configs & Compose page objects
├── website/         # Playwright E2E tests, Page Object Models & Excel result mapper
├── security/        # SAST (Bandit), secret/SQLi/IDOR/MASVS audits & ZAP baseline config
├── performance/     # k6, Locust, and Python concurrent load & bundle benchmarks
├── test-cases/      # 1,200-case Excel workbook + generator + result updater
├── test-data/       # Non-production test users and vehicle datasets
├── documentation/   # Defects & security findings log
├── run_all_tests.py # Master orchestrator
└── requirements.txt
```

## Setup & Installation

### 1. Python Testing Environment
```powershell
python -m venv testing\.venv
testing\.venv\Scripts\python.exe -m pip install -r testing\requirements.txt
```

### 2. Website Testing (Playwright + SafeCarWeb)
```powershell
npm --prefix SafeCarWeb ci
npm --prefix SafeCarWeb run build
npm --prefix testing\website ci
```
*(In CI/Linux, run `npx playwright install --with-deps chromium` inside `testing/website`.)*

## Running Tests

### Run Entire Supported Suite + Update Excel Workbook
```powershell
testing\.venv\Scripts\python.exe testing\run_all_tests.py
```

### Run Individual Suites
- **Mobile Contract & Localization Suite**:
  ```powershell
  testing\.venv\Scripts\python.exe -m pytest testing\mobile\tests\appium\test_mobile_contracts.py -v
  ```
- **Mobile Appium E2E** *(requires running Appium 2.x server & Android emulator/device)*:
  ```powershell
  $env:APPIUM_SERVER_URL="http://127.0.0.1:4723"
  testing\.venv\Scripts\python.exe -m pytest testing\mobile\tests\appium\test_mobile_e2e_appium.py -v
  ```
- **Website Playwright E2E**:
  ```powershell
  npm --prefix testing\website test
  ```
- **Security & Vulnerability Audit**:
  ```powershell
  testing\.venv\Scripts\python.exe -m pytest testing\security\scanners\test_security_suite.py -v
  ```
- **Load & Performance Benchmarks**:
  ```powershell
  testing\.venv\Scripts\python.exe -m pytest testing\performance\scripts\test_performance_suite.py -v
  ```
  *(Optional k6 / Locust against local XAMPP):*
  ```powershell
  k6 run testing\performance\scripts\k6_safecar_load.js
  testing\.venv\Scripts\locust.exe -f testing\performance\scripts\locustfile.py --headless -u 10 -r 2 -t 30s --host http://127.0.0.1:4173
  ```

## Excel Test Case Management
- Workbook: [Complete_Software_Testing_Suite.xlsx](test-cases/Complete_Software_Testing_Suite.xlsx)
- Contains **1,200 unique test cases** (`MOB-001`–`MOB-300`, `WEB-001`–`WEB-300`, `SEC-001`–`SEC-300`, `PERF-001`–`PERF-300`) plus a formula-driven **Summary Dashboard**.
- Regenerate clean workbook: `testing\.venv\Scripts\python.exe testing\test-cases\generate_test_suite.py`
- Sync latest test results: `testing\.venv\Scripts\python.exe testing\test-cases\update_excel_results.py`

## GitHub Actions Workflows
- `.github/workflows/mobile-tests.yml` — Android Gradle build, unit tests & mobile contract suite
- `.github/workflows/website-tests.yml` — SafeCarWeb build & Playwright E2E tests
- `.github/workflows/security-tests.yml` — Bandit SAST, `npm audit`, and security audit suite
- `.github/workflows/performance-tests.yml` — Manual (`workflow_dispatch`) performance benchmarks

## Known Limitations
- **Android Emulator / APK**: Java/Gradle and Android Emulator are not on the local PATH in this environment; full APK build & Espresso/Appium device execution run in GitHub Actions (`mobile-tests.yml`) or on a local Android Studio machine.
- **PHP / MySQL (XAMPP)**: PHP/MySQL are not installed on the local CLI PATH; Playwright tests use `page.route()` deterministic API mocks for PHP endpoints so all UI/state workflows execute cleanly without a live DB.

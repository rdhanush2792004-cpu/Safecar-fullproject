# SafeCar Application Defects & Security Findings (Observed Without Modifying App Source)

Per strict project protection rules, no existing application source code, business logic, or database schemas were altered. The following verified findings were discovered during inspection and automated security auditing:

## 1. Critical / High Security Findings

| ID | File | Severity | Finding | Recommendation |
|----|------|----------|---------|----------------|
| **SEC-001** | `SafeCar/forgot_password.php` (lines 48-49) | **Critical** | Hardcoded Gmail SMTP username and app password in PHP source (`$mail->Username`, `$mail->Password`). | Move SMTP credentials to environment variables (`getenv()`) or a `.env` file outside the webroot and rotate the exposed app password. |
| **SEC-071** | `SafeCar/debug_otp.php`, `get_latest_otp.php`, `list_users.php`, `wipe_history.php`, `reset_db.php` | **Critical** | Unauthenticated debug/admin scripts are present directly in the webroot and can expose OTPs, user emails, or wipe database tables. | Remove all debug/admin scripts from production webroot or gate them behind admin CLI/authentication. |
| **SEC-061 / SEC-066** | `SafeCar/get_history.php`, `SafeCar/save_report.php`, `SafeCar/login.php` | **High** | `login.php` returns JSON success without issuing a server-side session or JWT; `get_history.php` and `save_report.php` trust the `email` parameter without session/token verification (IDOR). | Issue a signed JWT or PHP `$_SESSION` token in `login.php` and validate it on every protected endpoint. |
| **SEC-191** | `SafeCar/detect.php` | **High** | File uploads are moved to `uploads/` without validating MIME magic bytes or maximum file size, and `AI/scripts/detect.py` uses hardcoded `C:/xampp/htdocs/SafeCar/...` paths. | Validate `finfo_file()` MIME type (`image/jpeg`, `image/png`), enforce file size limits, and resolve paths relative to `__DIR__`. |
| **SEC-005** | `SafeCar/api_log.txt` | **Medium** | Plain-text log file in the webroot records user emails and upload paths, potentially accessible via HTTP. | Move logs outside the public webroot and restrict `.txt` access in `.htaccess`. |

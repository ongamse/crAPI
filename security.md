# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sqli-django-cursor -->
### sqli-django-cursor — Bind SQL parameters in the workshop service

ApplyCouponView.post concatenated the user id and coupon_code into a raw cursor.execute string. It now passes request values as %s bound params. Always pass request values as params to cursor.execute in this Django workshop service.
<!-- /harness-remediation -->

<!-- harness-remediation:path-traversal-reports -->
### path-traversal-reports — Confine report file access with resolve_report_path

DownloadReportView joined a user filename into the reports dir with only abspath and a regex. crapi/mechanic/views.py now has resolve_report_path (realpath + commonpath confinement to BASE_DIR/reports, rejecting escapes and symlinks), used for both download and PDF write. Route any new file access under reports through it.
<!-- /harness-remediation -->

<!-- harness-remediation:cors-explicit-origins -->
### cors-explicit-origins — Configure CORS through one allowlist, not per-controller wildcards

Identity controllers used per-class @CrossOrigin (allow all) and workshop used CORS_ORIGIN_ALLOW_ALL plus csrf_exempt on mechanic signup. Replaced with one CorsConfigurationSource bean in WebSecurityConfig fed by app.cors.allowed-origins (CORS_ALLOWED_ORIGINS, default empty = same-origin, wildcard ignored, no credentials) and Django CORS_ALLOWED_ORIGINS from the same env var. Add legitimate origins there rather than annotating controllers.
<!-- /harness-remediation -->

<!-- harness-remediation:ssrf-outbound-url-allowlist -->
### ssrf-outbound-url-allowlist — Validate outbound URLs before server-side requests

merchant/views.py now checks user-supplied URLs with is_safe_outbound_url in utils/helper.py before any server-side request. Run new outbound fetches through the same helper.
<!-- /harness-remediation -->

<!-- harness-remediation:secrets-out-of-source -->
### secrets-out-of-source — Keep credentials, private keys and tokens out of the repo

Hardcoded passwords, server.key files, jwks.json private keys and a Postman JWT were removed in favour of environment variables and runtime or ephemeral key and cert generation. Any credential that was committed must be rotated, since git history still contains it.
<!-- /harness-remediation -->

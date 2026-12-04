# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Workshop raw queries pass request values through the params argument of cursor.execute, never string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-confine -->
### sec-path-confine — Confine file paths

Report files are resolved with resolve_report_path in crapi/mechanic/views.py, which rejects separators and requires the real path to sit directly in the reports directory. Use it for any new file access under reports/.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures

JwtProvider verifies every token as RS256 against the server's own public key before reading claims. Never trust token-supplied keys, key URLs or algorithms.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-allowlist -->
### sec-outbound-allowlist — Allowlist outbound requests

ContactMechanicView only calls hosts in settings.MECHANIC_API_ALLOWED_HOSTS, with redirects off, and rejects control characters in forwarded headers. Add new callback hosts to that setting instead of loosening the check.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secrets-env -->
### sec-secrets-env — Keep secrets out of git

Passwords, TLS private keys and the JWKS private key come from environment variables, Kubernetes Secrets or mounted files, and the services fail closed when they are missing. Never commit key material, and rotate anything that was previously committed.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS verification on

Workshop outbound calls use settings.OUTBOUND_TLS_VERIFY and identity uses a default HttpClient5 client. Supply a private CA through TLS_CA_BUNDLE or the Java truststore properties rather than disabling verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-ownership-check -->
### sec-ownership-check — Check object ownership

Identity services resolve the caller with userService.getUserFromToken and compare ownership before acting on a client-supplied video or vehicle id, with admin access only where intended.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-validate -->
### sec-mail-validate — Validate mail inputs

SMTPMailServer rejects control characters in recipient, subject and body and validates each address, and MailBody HTML-escapes form values. Validate new mail-bound values there.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-hosts -->
### sec-cors-hosts — Use explicit CORS and host lists

CORS origins come from CORS_ALLOWED_ORIGINS and Django ALLOWED_HOSTS from the ALLOWED_HOSTS env var, with no wildcards. Add origins and hostnames through env or helm values.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-securerandom -->
### sec-securerandom — Seed PRNGs securely

InitialDataConfig uses a default-seeded SecureRandom. Do not call setSeed with a constant.
<!-- /harness-remediation -->

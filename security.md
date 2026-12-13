# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Pass request values to cursor.execute as a params list with %s placeholders; never concatenate user.id or request fields into the SQL string.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-report-path-confine -->
### sec-report-path-confine — Confine file paths under reports/

Route any file access under reports/ through resolve_report_path in mechanic/views.py, which rejects separators and NUL and enforces realpath plus commonpath containment.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify-first -->
### sec-jwt-verify-first — Verify JWT signatures before reading claims

JwtProvider must validate the signature (existing JWKS/JKU resolution) before returning any claim, and unsigned or unparseable tokens must be rejected, never accepted as PlainJWT.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-ssrf-allowlist -->
### sec-ssrf-allowlist — Allowlist outbound request targets

User-supplied URLs go through is_allowed_mechanic_api (http/https only, no userinfo, no link-local IPs, host:port must be this server or in MECHANIC_API_ALLOWED_HOSTS) with redirects disabled. Add legitimate targets to the env var instead of loosening the check.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-header-crlf -->
### sec-header-crlf — Validate request data placed in outbound headers

Reject CR/LF and control characters (is_safe_header_value) before forwarding any request-derived value such as Authorization into an outbound HTTP header.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-injection -->
### sec-mail-injection — Validate mail headers and escape mail bodies

Validate recipients strictly and reject CR/LF in recipient and subject at SMTPMailServer.sendMail, and HTML-escape user data interpolated into mail bodies with HtmlUtils.htmlEscape.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-ownership-checks -->
### sec-ownership-checks — Check object ownership against the JWT user

Resolve the caller with userService.getUserFromToken(request) and compare owner ids before returning or changing a vehicle or video fetched by a client-supplied id, failing closed. Pass the HttpServletRequest into any service method that takes an object id.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS certificate verification on

Never use verify=False or a trust-all SSLContext. Use REQUESTS_CA_BUNDLE for Python and the JVM trust store for Java when a private CA is needed.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Configure CORS through one origin allowlist

CORS origins come from CORS_ALLOWED_ORIGINS (empty means same-origin) via the single CorsConfigurationSource bean in identity and CORS_ALLOWED_ORIGINS in Django. Do not add per-controller @CrossOrigin or allow-all settings.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-allowed-hosts -->
### sec-allowed-hosts — Never use a wildcard ALLOWED_HOSTS

Workshop ALLOWED_HOSTS is read from an env var with wildcards ignored. Add new hostnames there instead of using '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secrets-env -->
### sec-secrets-env — Load credentials from env or Secrets, not source

Do not commit credentials, default passwords in env lookups, private keys, or JWKS private components. Supply them through required env vars, the crapi-credentials Secret, a mounted /app/keys/jwks.json, or TLS_KEY/TLS_CERTIFICATE, and fail closed when missing. Rotate any value already in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom without a fixed seed

Generate random values in InitialDataConfig with java.security.SecureRandom and never call setSeed with a constant.
<!-- /harness-remediation -->

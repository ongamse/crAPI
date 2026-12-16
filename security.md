# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Raw cursor queries in the workshop service pass request values as bound %s parameters, never through string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-containment -->
### sec-path-containment — Contain user-derived file paths

Resolve request-derived file names with realpath and check commonpath against the intended directory (resolve_report_path in mechanic/views.py) before opening them.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures before use

Read claims only after JwtProvider.verifySignature succeeds, and reject unsigned and HS256 tokens. Never parse token claims without verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-requests -->
### sec-outbound-requests — Validate outbound URLs, headers and TLS

Outbound calls allowlist the destination host and path, reject control characters in forwarded headers, disable redirects, and keep certificate validation on (REQUESTS_VERIFY, optional TLS_CA_BUNDLE or TLS_TRUSTSTORE).
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-secrets -->
### sec-no-committed-secrets — Supply secrets and keys at runtime

Passwords, SECRET_KEY, TLS private keys and JWKS private members are never committed. Supply them through env vars, Kubernetes Secrets or mounted files, and fail closed when they are unset. Anything once committed must be rotated.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-owner-scoped-lookups -->
### sec-owner-scoped-lookups — Scope object lookups to the caller

Look up vehicles and videos by id together with the authenticated owner (for example findByUuidAndOwner_id) so another user's id returns the normal not-found response.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-config-allowlists -->
### sec-config-allowlists — Use explicit allowlists for CORS and hosts

CORS origins and Django ALLOWED_HOSTS come from comma-separated env allowlists with restrictive defaults, and wildcard entries are ignored.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-input -->
### sec-mail-input — Validate mail recipients and subjects

SMTPMailServer.sendMail rejects CR/LF and control characters and parses recipients with strict InternetAddress validation. Callers should not bypass it.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom for generated data

Do not seed java.util.Random with a constant. Use SecureRandom for generated values.
<!-- /harness-remediation -->

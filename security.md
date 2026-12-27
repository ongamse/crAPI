# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Request values reach cursor.execute as %s-bound parameters, never through string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-report-path -->
### sec-report-path — Resolve report paths with resolve_report_path

Use resolve_report_path in workshop mechanic views for any access to the reports directory; it rejects separators and requires the real path to stay inside that directory.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-url -->
### sec-outbound-url — Validate user-supplied URLs and headers before outbound requests

Use is_allowed_mechanic_api before server-side fetches (http/https only, no userinfo, no link-local/metadata/reserved targets, no redirects) and reject CR/LF in client values copied into outbound headers or mail headers.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS verification on

Workshop requests use verify=settings.TLS_VERIFY (optional TLS_CA_BUNDLE) and identity uses the JVM default trust store; supply a private CA by configuration, never by disabling verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures against the server key

JwtProvider accepts only RS256 verified with the server's own public key before any claim is read; never let the token header choose the verifier or key source.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-object-ownership -->
### sec-object-ownership — Scope object lookups to the token user

Identity services resolve the caller from the JWT and require the video or vehicle to belong to them (admins excepted) instead of looking records up by client-supplied id.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Use an explicit CORS origin allowlist

CORS is centralised and driven by CORS_ALLOWED_ORIGINS (empty by default, wildcard ignored); do not add @CrossOrigin or CORS_ORIGIN_ALLOW_ALL.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-allowed-hosts -->
### sec-allowed-hosts — Never use a wildcard ALLOWED_HOSTS

Add new workshop host names through the ALLOWED_HOSTS env var wired into compose, helm and k8s rather than '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secrets-out-of-git -->
### sec-secrets-out-of-git — Keep keys, passwords and tokens out of git

Connection credentials come from environment variables, TLS private keys are generated per environment (server.key is gitignored), and Postman requests use the {{token}} variable; anything already committed stays in history and must be rotated.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom for random data

Do not seed java.util.Random with a constant; use an unseeded java.security.SecureRandom.
<!-- /harness-remediation -->

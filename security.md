# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Coupon lookup now passes user values to cursor.execute as bound %s params instead of string concatenation. Always pass request values as bound params to connection.cursor() queries.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-confine -->
### sec-path-confine — Confine file paths to their directory

Report download and PDF writes go through resolve_report_path(), which rejects separators and NUL and requires the realpath to sit directly inside the reports dir. Reuse it for any new file access under reports/.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-requests -->
### sec-outbound-requests — Validate outbound requests and keep TLS verification on

User-supplied URLs go through utils.helper.validate_outbound_url (http/https only, no userinfo, global IPs only, redirects off), request-derived headers through validate_bearer_auth_header, and verify=False / trust-all SSL contexts were removed. Configure custom CAs via REQUESTS_CA_BUNDLE or the JVM trust store, never by disabling checks.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures before trusting claims

JwtProvider.parseAndVerify enforces RS256 and verifies against the server's own public key; never take key material from token headers (jku/kid) or read claims before verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-object-ownership -->
### sec-object-ownership — Check object ownership on id lookups

Profile video and vehicle lookups by client-supplied id/uuid now compare the owner to the JWT user (or ROLE_ADMIN) before acting. Derive the caller from the token and compare owner ids before touching any object fetched by id.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secrets-env -->
### sec-secrets-env — Keep credentials and key material out of source

DB/Mongo passwords, SECRET_KEY, the JWT signing JWK and TLS private keys are supplied via env vars, gen-secrets.sh / gen-jwks.sh, k8s/helm Secrets or runtime mounts with no literal fallback. Never commit server.key, jwks.json or captured tokens; use {{token}} in Postman collections. Credentials that were in git history must be rotated.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-origin-host-allowlist -->
### sec-origin-host-allowlist — Use explicit CORS and host allowlists

CORS is a single allowlist (CORS_ALLOWED_ORIGINS, empty means same-origin) and Django ALLOWED_HOSTS comes from env without wildcards. Add new controllers without @CrossOrigin and list extra hosts/origins explicitly.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-input -->
### sec-mail-input — Sanitise user data in mail and random generation

SMTPMailServer.validatedRecipients rejects control characters and parses addresses strictly, subjects are stripped of control characters and body values HTML-escaped; seeded data uses SecureRandom without a fixed seed. Reuse these helpers for any new mail path or generated data.
<!-- /harness-remediation -->

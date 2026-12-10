# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Request values reach the database through cursor.execute placeholders with a params list, never string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-confine -->
### sec-path-confine — Confine request-derived file paths

Resolve paths with realpath and verify commonpath confinement to the intended base directory before reading or writing; coerce numeric ids with int().
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-ssrf -->
### sec-outbound-ssrf — Validate outbound destinations and headers

User-supplied URLs go through an allowlist helper (scheme, host, path, no userinfo, no reserved IPs, no redirects), and request-derived header values are rejected if they contain control characters.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures with server-held keys

Pin the algorithm (RS256) and verify with the server's own public key; never trust header-supplied key material (jku) or accept unsigned tokens.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secrets-runtime -->
### sec-secrets-runtime — Keep secrets and private keys out of the repo

Passwords, JWKS and TLS private keys are supplied at runtime via env, Kubernetes/Helm Secrets or mounted files and the app fails closed when they are missing. Never place password values in ConfigMaps or Postman collections; anything that was committed must be rotated because it remains in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS verification on

Outbound HTTPS verifies certificates by default; for private CAs configure a CA bundle or truststore through env vars instead of disabling verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-authz-ownership -->
### sec-authz-ownership — Check object ownership on every id lookup

Resources looked up by a client-supplied id are checked against the token user (owner or admin) and fail closed with 404.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-hosts-central -->
### sec-cors-hosts-central — Allowlist origins and hosts centrally

CORS is one central configuration driven by CORS_ALLOWED_ORIGINS and Django ALLOWED_HOSTS comes from DJANGO_ALLOWED_HOSTS; wildcards are ignored and new consumers are added through those env vars.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom for random values

Use java.security.SecureRandom rather than a seeded java.util.Random for any value that must not be predictable.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-injection -->
### sec-mail-injection — Reject control characters in mail headers

Recipient and subject values are validated and checked for CR/LF before building a MimeMessage.
<!-- /harness-remediation -->

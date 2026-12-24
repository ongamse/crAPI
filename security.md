# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Request values reach SQL only as bound parameters: pass them as the second argument to cursor.execute with %s placeholders, never by string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Configure CORS centrally with an allowlist

CORS is set in one place per service (CorsConfig in identity, CORS_ALLOWED_ORIGINS in the workshop settings), driven by an env-configurable origin list that rejects wildcards. Add origins there, never with per-controller @CrossOrigin.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-credentials-from-env -->
### sec-credentials-from-env — Supply credentials from env or Secrets

Passwords and keys come from required environment variables or the crapi-credentials Secret in k8s and Helm. Do not put them in ConfigMaps, committed .env files or source defaults.
<!-- /harness-remediation -->

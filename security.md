# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-jwt-verify-first -->
### sec-jwt-verify-first — Verify JWT signatures before trusting claims

JwtProvider accepts only RS256-signed tokens whose signature verifies; unsigned tokens and HS256 keyed with the public key are rejected. JKU key sources are used only when listed in app.jwkAllowedUrls (empty by default).
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-literal-credentials -->
### sec-no-literal-credentials — Read credentials from the environment

DB, Mongo, JWT, Django SECRET_KEY, gateway and seed passwords come from env vars, compose ${VAR:?}, helm required values or the crapi-secrets Kubernetes Secret. Never add literal fallback credentials to os.environ.get or properties defaults; removed values remain in git history and must be rotated.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-keys -->
### sec-no-committed-keys — Never commit private keys or JWKS private parameters

Per-service server.key files and JWKS files with private RSA parameters were removed and gitignored. Services load keys from a mount or env (TLS_KEY, JWKS) or generate an ephemeral key at start; do not commit output of services/gencert.sh.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom for generated data

Use java.security.SecureRandom for any random data in the identity service and never call setSeed with a constant.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-owner-scoped-lookups -->
### sec-owner-scoped-lookups — Scope every id lookup to the authenticated user

Resolve the caller with userService.getUserFromToken and look up videos and vehicles by id only through owner-scoped queries (e.g. findOwnedProfileVideo); admin-only paths check ROLE_ADMIN explicitly and fail closed with 404.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-validate-outgoing-headers -->
### sec-validate-outgoing-headers — Validate request data before it enters headers or mail

Forward Authorization through get_safe_authorization_header (Bearer plus visible ASCII only). Route mail recipients, subject and body through SMTPMailServer validation, which rejects CR/LF and control characters.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS certificate verification on

Outgoing HTTPS in workshop uses settings.OUTGOING_TLS_VERIFY (TLS_CA_BUNDLE path or True) and identity uses the JVM trust store unless API_GATEWAY_TRUSTSTORE is set. Never reintroduce verify=False or trust-all managers; point private CAs at the bundle or truststore instead.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-ssrf-allowlist -->
### sec-ssrf-allowlist — Allowlist outbound request destinations

ContactMechanicView only calls http/https URLs without userinfo whose host is in MECHANIC_API_ALLOWED_HOSTS, with redirects disabled. Add deployment hostnames through that env var.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-containment -->
### sec-path-containment — Canonicalize paths after decoding

Report downloads and writes resolve the decoded path with os.path.realpath and check os.path.commonpath against the reports directory; validating before URL-decoding lets encoded traversal through.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Raw cursor queries such as the coupon lookup pass request values as %s parameters instead of concatenating them into the statement.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Configure CORS from one origin allowlist

Identity CORS is a single CorsConfigurationSource in WebSecurityConfig driven by CORS_ALLOWED_ORIGINS; wildcard entries are ignored and credentials stay off. Do not add per-controller @CrossOrigin annotations.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-allowed-hosts -->
### sec-allowed-hosts — Restrict Django ALLOWED_HOSTS

Workshop reads ALLOWED_HOSTS from the environment with defaults for localhost and the crapi service names; deployments under another hostname must set it.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-captured-tokens -->
### sec-no-captured-tokens — Do not paste captured tokens into Postman collections

Authorization headers in the Postman collection use the {{token}} variable set by the login request; rotate any token that was previously committed.
<!-- /harness-remediation -->

# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Pass request values to cursor.execute as a params list with %s placeholders, never by string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-containment -->
### sec-path-containment — Contain user-supplied file paths

Resolve filenames with resolve_report_path (realpath plus commonpath containment) instead of os.path.join on decoded user input.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures before reading claims

JwtProvider.parseAndVerify pins RS256 and verifies with the server RSA public key, failing closed. Do not read claims from a JWT before calling it, and never select keys or algorithms from token headers.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-url-allowlist -->
### sec-outbound-url-allowlist — Allowlist outbound URLs and headers

Validate request-derived outbound URLs with is_allowed_mechanic_api (scheme, path, host allowlist, no reserved addresses, no redirects) and forward only validated Authorization headers.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secrets-from-env -->
### sec-secrets-from-env — Load credentials from env or Secrets

Credentials come from environment variables, Kubernetes Secrets or required helm values, and services fail closed when they are missing. Never add credentials, private keys or JWKS private material as literals; rotate any value that reached git history.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom

Use java.security.SecureRandom for random data in the identity service and never call setSeed with a constant.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-object-ownership -->
### sec-object-ownership — Check ownership of client-supplied ids

Resolve every client-supplied object id against the authenticated user (for example ProfileServiceImpl.findOwnedProfileVideo) and return 404 when it is not theirs; only admins may use unscoped lookups.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS verification on

Outbound HTTPS calls verify certificates using settings.TLS_VERIFY or the JVM trust store. Supply a private CA through TLS_CA_BUNDLE or javax.net.ssl.trustStore instead of disabling verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-header-injection -->
### sec-mail-header-injection — Validate mail recipients and subjects

Route mail through SMTPMailServer.sendMail, which rejects CR/LF in recipients, strictly parses addresses and strips CR/LF from subjects.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Configure CORS centrally

Add allowed origins through CORS_ALLOWED_ORIGINS (WebSecurityConfig and workshop settings), never with per-controller @CrossOrigin or a wildcard.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-allowed-hosts -->
### sec-allowed-hosts — Restrict allowed hosts

Set the workshop ALLOWED_HOSTS env var to the hostnames the service is reached on; wildcard entries are dropped.
<!-- /harness-remediation -->

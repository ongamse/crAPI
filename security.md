# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Pass request values to cursor.execute through the params argument (%s placeholders), never by string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-path-confine -->
### sec-path-confine — Confine file paths

Build report file paths with resolve_report_path() in mechanic/views.py, which canonicalizes and requires the result to stay inside BASE_DIR/reports. Use it for any new file access driven by request input.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWT signatures first

Read claims only through JwtProvider.getVerifiedClaims, which pins RS256, verifies with the server's own key and checks expiry. Never trust jku, kid or alg headers from the token.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-requests -->
### sec-outbound-requests — Constrain server-side requests

Validate user-supplied URLs with utils.helper.is_allowed_outbound_url, build outbound headers with build_outbound_headers (explicit allowlist, no CR/LF), and keep redirects off. Do not forward request headers wholesale.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS verification on

Workshop requests use settings.OUTBOUND_TLS_VERIFY (True, or the CA bundle in OUTBOUND_CA_BUNDLE); identity uses the JVM default truststore. Trust a private CA through configuration, never by disabling verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-owner-check -->
### sec-owner-check — Check object ownership

Compare the resolved object's owner with the authenticated user server-side (ProfileServiceImpl.isOwner, VehicleServiceImpl.getVehicleLocation) and return 404 for non-owners instead of confirming the id exists.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-input -->
### sec-mail-input — Sanitize mail input

Send mail through SMTPMailServer.parseRecipient and sanitizeHeaderValue, and HTML-escape user values in MailBody, so recipients, subjects and bodies cannot carry injected headers or markup.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Use the shared CORS allowlist

CORS origins come from CORS_ALLOWED_ORIGINS through the shared CorsConfig bean (identity) and Django settings (workshop). Add new frontend origins there, never per-controller @CrossOrigin or allow-all.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-allowed-hosts -->
### sec-allowed-hosts — Keep ALLOWED_HOSTS explicit

The workshop reads ALLOWED_HOSTS from the environment and ignores a bare wildcard. Add new hostnames to that variable instead of using '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-secrets -->
### sec-no-committed-secrets — Do not commit secrets or keys

Credentials, private keys and JWKS private components are supplied through the environment or a mounted secret (for example MONGO_DB_PASSWORD, JWKS), not committed. Rotate anything that was already committed, since it remains in git history.
<!-- /harness-remediation -->

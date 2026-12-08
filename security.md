# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-secrets-by-reference -->
### sec-secrets-by-reference — Supply secrets by reference, never in git

Database/Mongo passwords, the gateway password, SECRET_KEY, TLS private keys and the JWT signing JWK are read from env vars, mounted files or Secrets (compose ${VAR:?}, k8s Secret, Helm credentials.*/existingSecret) and services fail closed when they are missing. Do not add literal credentials or key files to the repo, and rotate any value that was committed before.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Pass request values to cursor.execute as bound %s params, never by string concatenation (see ApplyCouponView).
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-requests -->
### sec-outbound-requests — Constrain outbound requests

Client-supplied callback URLs go through utils.helper.validate_outbound_url (scheme, host allowlist, path, no credentials, no link-local/metadata addresses), request-derived headers are rebuilt from a strict pattern, and TLS verification stays on via settings.OUTBOUND_TLS_VERIFY; never pass verify=False or a trust-all client.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-file-confinement -->
### sec-file-confinement — Confine file access to its directory

Use mechanic.views.resolve_report_path for anything under reports/: plain basename only, realpath plus commonpath containment, fail closed.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-jwt-verify -->
### sec-jwt-verify — Verify JWTs through one helper

JwtProvider.parseAndVerify pins RS256 and verifies with the server's own public key; read claims only from its result and never from an unverified or unsigned parse.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-object-ownership -->
### sec-object-ownership — Check object ownership before use

Compare the referenced entity's owner to userService.getUserFromToken(request) before using any client-supplied id (video_id, carId) and return 404 when it does not match.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-header-injection -->
### sec-mail-header-injection — Validate values bound for mail headers

SMTPMailServer rejects CR/LF in recipients and subject and MailBody HTML-escapes interpolated emails; apply the same checks at any new mail sink.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-hosts-allowlist -->
### sec-cors-hosts-allowlist — Use explicit CORS and host allowlists

CORS comes from one allowlist (CORS_ALLOWED_ORIGINS, wired through WebSecurityConfig.corsConfigurationSource and Django settings) and Django ALLOWED_HOSTS is an env-configurable list with no wildcard; do not add per-controller @CrossOrigin or '*' entries.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom for generators

Use java.security.SecureRandom instead of seeding java.util.Random with a constant in this service.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-captured-tokens -->
### sec-no-captured-tokens — Keep captured tokens out of Postman collections

Use the collection variable Bearer {{token}} in request headers instead of pasted JWTs, and rotate any live token.
<!-- /harness-remediation -->

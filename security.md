# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

In the workshop service, pass request values as the second argument to cursor.execute with %s placeholders instead of concatenating them into the SQL string.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-object-ownership -->
### sec-object-ownership — Check object ownership on id lookups

Identity-service endpoints that take a client-supplied id (videoId, carId) resolve the caller with userService.getUserFromToken(request) and act only when the object's owner matches; admin-only paths additionally require ROLE_ADMIN. New id-based lookups should do the same.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-header-validation -->
### sec-outbound-header-validation — Validate client data before outbound headers

Do not copy request headers such as Authorization into outbound requests as-is. Extract the Bearer token, validate it against a strict pattern, rebuild the header, and reject on mismatch.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Use a central CORS allowlist

Do not use bare @CrossOrigin, CORS_ORIGIN_ALLOW_ALL or csrf_exempt. Identity uses one CorsConfigurationSource driven by CORS_ALLOWED_ORIGINS and workshop reads the same variable; add origins there, never '*'.
<!-- /harness-remediation -->

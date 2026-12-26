# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-idor-ownership -->
### sec-idor-ownership — Check object ownership in the identity service

Lookups by a client-supplied id (profile videos, vehicle location) must compare the resource owner with the token user and fail closed. Do the same for any new id-based lookup.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-workshop-path-containment -->
### sec-workshop-path-containment — Contain file paths in the workshop service

A decoded user filename must be a plain basename, and its realpath must stay inside the realpath of the reports directory (os.path.commonpath). Apply the same check on write paths.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-allowlist -->
### sec-cors-allowlist — Configure CORS through an origin allowlist

Identity uses one CorsConfigurationSource bean and workshop uses CORS_ALLOWED_ORIGINS, both read from the CORS_ALLOWED_ORIGINS env var (empty means same-origin). Add origins through the env var, never with per-controller annotations or allow-all.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-ssrf-host-allowlist -->
### sec-ssrf-host-allowlist — Allowlist outbound request targets

User-supplied URLs must be http/https with a hostname in the allowlist (localhost plus MECHANIC_API_ALLOWED_HOSTS), must not resolve to link-local or reserved addresses, and are fetched with redirects disabled.
<!-- /harness-remediation -->

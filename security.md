# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-config-secrets -->
### sec-config-secrets — Keep credentials out of config files

Database, JWT, Django and gateway passwords come from CRAPI_* environment variables, a Helm credentials Secret or the k8s crapi-credentials Secret, never literals in compose, Helm values, .env or manifests. The gateway reads API_GATEWAY_PASSWORD and compares in constant time.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-key-material -->
### sec-key-material — Mount keys at runtime, never commit them

TLS private keys and the identity jwks.json (RSA private parameters) are mounted at /app/tls and /app/keys (or via TLS_KEY and JWKS_FILE). Generate them locally with services/gencert.sh and never commit them; startup fails closed when TLS is enabled and the key is missing.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-cors-central -->
### sec-cors-central — Configure CORS centrally with an allowlist

Identity CORS is set in com.crapi.config.CorsConfig from CORS_ALLOWED_ORIGINS and workshop reads the same variable, with no wildcard and no credentials. Add origins through the environment variable instead of per-controller @CrossOrigin.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-validation -->
### sec-outbound-validation — Validate outbound requests and mail input

Workshop validates the mechanic API URL against an allowlist and blocks link-local and reserved addresses, forwards only a validated Authorization header, and keeps TLS verification on. Identity mail sending rejects control characters and parses recipients with strict InternetAddress parsing.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-object-ownership -->
### sec-object-ownership — Check ownership on object IDs

Video and vehicle endpoints in identity resolve the object from the authenticated user and return not-found when the ID is not theirs; only admins may delete another user's video. JWTs are only trusted after signature verification, and unsigned tokens are rejected.
<!-- /harness-remediation -->

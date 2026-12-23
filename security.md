# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-no-fixed-prng-seed -->
### sec-no-fixed-prng-seed — Use unseeded SecureRandom

Do not call setSeed with a constant on Random/SecureRandom; use a plain SecureRandom for any generated values, as InitialDataConfig now does.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS verification on

Outbound calls must not disable certificate checks (no verify=False, no trust-all RestTemplate); supply a private CA via REQUESTS_CA_BUNDLE or the JVM trust store instead.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-ssrf-url-check -->
### sec-ssrf-url-check — Validate outbound URLs

Request-supplied URLs go through is_safe_mechanic_api_url in crapi/merchant/views.py (http/https only, no link-local or metadata addresses) with redirects disabled before any requests call.
<!-- /harness-remediation -->

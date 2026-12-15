# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:jwt-verify-signature -->
### jwt-verify-signature — Verify JWT signatures with a fixed algorithm and key

JwtProvider parsed attacker-supplied JWTs without signature checks (JWTParser.parse) and let jku/kid/alg headers choose the verification key (HS256 with the public key, remote JWKS, PlainJWT accepted). Both getUserNameFromJwtToken and validateJwtToken now go through one parseAndVerify that accepts only RS256 and verifies with the server RSASSAVerifier(publicRSAKey); never read claims from an unverified token.
<!-- /harness-remediation -->

<!-- harness-remediation:chatbot-mongo-password -->
### chatbot-mongo-password — No literal fallback for the chatbot Mongo password

chatbot dbconnections.py had a hardcoded fallback password for MONGO_DB_PASSWORD embedded in the Mongo URI. The password is now read with os.environ[...] (fail closed, already provided by docker-compose, helm, k8s config and services/chatbot/.env) and credentials are URL-quoted with quote_plus when building the URI; do not add literal fallbacks for credentials.
<!-- /harness-remediation -->

<!-- harness-remediation:externalize-secrets -->
### externalize-secrets — Keep shared passwords out of config files

Shared DB/Mongo passwords, the Django SECRET_KEY, the vendor gateway password and the identity JWT_SECRET (unused by the code) were hardcoded across compose, k8s, helm and .env files. They are now read from env (compose ${VAR:?}), Kubernetes Secret crapi-secrets (created by deploy.sh from env) and a helm secrets.yaml with required values; workshop uses get_env_value and the Go gateway uses constant-time compare of API_GATEWAY_PASSWORD (fail closed). Do not add literal credential fallbacks; CI generates throwaway values per run.
<!-- /harness-remediation -->

<!-- harness-remediation:secure-random -->
### secure-random — Use SecureRandom, never a fixed PRNG seed

InitialDataConfig seeded java.util.Random with a fixed static seed (0) to pick seed-vehicle models and profile video bytes, making output predictable. Replaced with an unseeded java.security.SecureRandom (Random subtype, so call sites are unchanged) and removed the fixed seed field; do not call setSeed with a constant on any PRNG here.
<!-- /harness-remediation -->

<!-- harness-remediation:object-ownership -->
### object-ownership — Scope object lookups to the authenticated user

Video/vehicle endpoints took client ids (video_id, carId) and loaded them via findById/findByUuid with no ownership check. Now ProfileServiceImpl.findOwnedProfileVideo resolves the id only through profileVideoRepository.findByUser_id(token user) and compares ids (admin delete keeps findById only for ERole.ROLE_ADMIN), VehicleServiceImpl.getVehicleLocation compares owner id to the token user, and ApplyCouponView credits the server-side Coupon.amount instead of the client value; always scope object lookups to the authenticated user.
<!-- /harness-remediation -->

<!-- harness-remediation:header-injection -->
### header-injection — Validate values copied into outgoing headers

ContactMechanicView forwarded the raw request Authorization header into an outgoing requests.get header (CWE-113). It now rebuilds the header via build_authorization_header(), which requires 'Bearer ' plus a token matching a header-safe charset (no CR/LF/whitespace), and returns 401 otherwise. Never copy request.META values into outgoing headers without validating them.
<!-- /harness-remediation -->

<!-- harness-remediation:sql-bound-params -->
### sql-bound-params — Bind SQL parameters instead of concatenating

ApplyCouponView.post built a raw applied_coupon SELECT by concatenating the request coupon_code; it now uses cursor.execute with %s bound parameters for user_id and coupon_code. Always pass params as the second argument to cursor.execute.
<!-- /harness-remediation -->

<!-- harness-remediation:report-path-confinement -->
### report-path-confinement — Confine user-supplied filenames to the reports dir

DownloadReportView joined a user-supplied (URL-decoded) filename onto the reports dir with only abspath, so %2e%2e-style input could escape it. Added resolve_report_path() in mechanic/views.py, which uses realpath plus commonpath confinement to the reports dir, and use it for both the download and the PDF write path; reuse it for any new report file access.
<!-- /harness-remediation -->

<!-- harness-remediation:tls-verification -->
### tls-verification — Keep TLS certificate validation on

Outbound HTTPS calls disabled certificate validation (requests verify=False in workshop jwt/shop/merchant/seed_database, TrustAllStrategy + NoopHostnameVerifier in identity VehicleOwnershipServiceImpl). Workshop now passes verify=settings.TLS_CA_BUNDLE (env TLS_CA_BUNDLE path or True) and identity builds a default-verifying Apache HttpClient5 socket factory, optionally trusting the PEM bundle in tls.ca.bundle (TLS_CA_BUNDLE); never use verify=False or trust-all, point TLS_CA_BUNDLE at the private CA instead.
<!-- /harness-remediation -->

<!-- harness-remediation:mail-injection -->
### mail-injection — Validate and escape mail recipients, subject and body

SMTPMailServer.sendMail passed user-supplied recipient/subject/body straight to JavaMail. Now it rejects CR/LF recipients, parses recipients strictly and validate()s them (reusing the parsed InternetAddress[]), strips CR/LF from the subject, and MailBody HTML-escapes user-controlled form fields with Spring HtmlUtils.htmlEscape; keep new mail templates escaping any request data.
<!-- /harness-remediation -->

<!-- harness-remediation:no-committed-private-keys -->
### no-committed-private-keys — Never commit TLS private keys

Per-service TLS private keys (server.key) were committed under services/*/certs, the identity resources and the gateway dir. They are removed and git-ignored; keys now come from services/gencert.sh (or a mounted TLS_KEY path) at deploy time, and are never to be committed. The committed keys remain in git history and must be rotated.
<!-- /harness-remediation -->

<!-- harness-remediation:cors-allowlist -->
### cors-allowlist — Use one CORS allowlist, not allow-all

Identity controllers carried per-class @CrossOrigin (allow all origins) and workshop used CORS_ORIGIN_ALLOW_ALL plus a no-op @csrf_exempt. Identity now has one CorsConfig CorsConfigurationSource (wired through http.cors) driven by cors.allowed-origins / CORS_ALLOWED_ORIGINS with wildcards dropped and credentials off; workshop uses CORS_ALLOWED_ORIGINS in settings.py. Add new web origins via that env var, never with @CrossOrigin or allow-all.
<!-- /harness-remediation -->

<!-- harness-remediation:ssrf-host-allowlist -->
### ssrf-host-allowlist — Allowlist hosts for user-supplied URLs

ContactMechanicView.post passed the user-supplied mechanic_api straight to requests.get (SSRF). Added is_allowed_mechanic_api in crapi/merchant/views.py (http/https only, no userinfo, hostname must be in settings.MECHANIC_API_ALLOWED_HOSTS, configurable via the MECHANIC_API_ALLOWED_HOSTS env var) and disabled redirects; never request a user-supplied URL without checking its host against a configured allowlist.
<!-- /harness-remediation -->

<!-- harness-remediation:allowed-hosts -->
### allowed-hosts — Do not use a wildcard ALLOWED_HOSTS

services/workshop/crapi_site/settings.py used ALLOWED_HOSTS = ['*']; it now reads a comma separated ALLOWED_HOSTS env var (wildcard entries dropped) with a default allowlist of localhost, 127.0.0.1, [::1], crapi-workshop, crapi-web and cluster service suffixes. Add any extra public hostname through the ALLOWED_HOSTS env var instead of using '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:postman-tokens -->
### postman-tokens — Keep tokens out of the Postman collection

The crAPI Postman collection had hardcoded Bearer JWTs in Authorization headers; replaced with the collection's existing {{token}} variable (already used by the request-level bearer auth). Use {{token}} populated by the login request or environment, never paste captured tokens; rotate the exposed signing material/tokens since they remain in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:no-committed-jwks -->
### no-committed-jwks — Do not commit private JWKS material

A full RSA JWKS (private d/p/q/dp/dq/qi) was committed in services/identity/jwks.json, deploy/{docker,k8s,helm}/keys/jwks.json and keys.md; JwtProvider now takes the key from the JWKS env / mounted keys/jwks.json (entrypoint.sh) and otherwise generates an ephemeral RSA key with nimbus RSAKeyGenerator. Supply persistent keys at runtime from a secrets manager and rotate the old key, which remains in git history.
<!-- /harness-remediation -->

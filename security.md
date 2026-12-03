# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:jwt-verify -->
### jwt-verify — Never derive JWT verification algorithm or key from token headers

JwtProvider parsed JWTs without verifying the signature (JWTParser) and validateJwtToken trusted attacker-controlled alg/kid/jku headers (HS256 with public key secret, JKU key fetch, plain JWT accepted). getUserNameFromJwtToken and validateJwtToken now share isSignatureValid, which accepts only RS256 signed with the server's own public key (nimbus RSASSAVerifier); next time never derive the verification key or algorithm from token headers.
<!-- /harness-remediation -->

<!-- harness-remediation:chatbot-db-secrets -->
### chatbot-db-secrets — No literal DB passwords in code or ConfigMaps

chatbot dbconnections.py hard-coded the DB password as an os.environ.get default; it now uses a _require_env helper that fails closed, and the k8s chatbot deployment supplies DB_PASSWORD/MONGO_DB_PASSWORD via valueFrom.secretKeyRef to an externally provisioned Secret (crapi-chatbot-db-secret) so no literal password is added to the ConfigMap or repo. Never put credential values in ConfigMap data; rotate the old password because it remains in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:deploy-secrets -->
### deploy-secrets — No default passwords in compose, helm, k8s or .env

Committed DB, Mongo, keystore, chatbot API and Django SECRET_KEY values lived in compose, helm values, k8s ConfigMaps and .env files. Compose now uses ${DB_PASSWORD:?...}, helm uses required() on empty values, k8s uses secretKeyRef to externally provisioned Secrets (same pattern as the chatbot deployment), and .env files use required-env checks. Do not add default passwords to these files, and supply them at deploy time.
<!-- /harness-remediation -->

<!-- harness-remediation:secure-random -->
### secure-random — Do not seed PRNGs with constants

InitialDataConfig seeded java.util.Random with a fixed seed (0), making seeded vehicle model choice and profile video bytes predictable. It now uses an unseeded java.security.SecureRandom; do not call setSeed with a constant on PRNGs, and note seeded vehicle-model assignment is no longer deterministic.
<!-- /harness-remediation -->

<!-- harness-remediation:idor-ownership -->
### idor-ownership — Scope id lookups to the authenticated user

Identity service looked up cars (VehicleServiceImpl.getVehicleLocation) and profile videos (ProfileServiceImpl update/delete/convert) purely by client-supplied id. Now the current user is resolved via userService.getUserFromToken(request) and the record owner id must match (private isOwner helper in ProfileServiceImpl; owner id compare in VehicleServiceImpl), failing closed with 404/empty; the admin delete also allows ERole.ROLE_ADMIN. New resource lookups by id must always be scoped to the authenticated user.
<!-- /harness-remediation -->

<!-- harness-remediation:header-injection -->
### header-injection — Validate request values before outbound headers

ContactMechanicView.post forwarded request.META HTTP_AUTHORIZATION straight into the outgoing requests.get headers; it now goes through get_safe_authorization_header (crapi/merchant/views.py), which forwards only printable ASCII values and drops values with CR/LF or control characters. Validate any request-derived value with a strict fullmatch before putting it in an outbound header.
<!-- /harness-remediation -->

<!-- harness-remediation:sql-bind-params -->
### sql-bind-params — Bind values in Django raw cursor queries

ApplyCouponView.post built a raw applied_coupon SELECT by concatenating the request coupon_code; it now uses cursor.execute(sql, [user.id, coupon_code]) with %s bound parameters. Always bind values in Django raw cursor queries, and the test_sql_injection test now asserts the payload is treated as an unknown coupon.
<!-- /harness-remediation -->

<!-- harness-remediation:path-containment -->
### path-containment — Contain file access under the reports directory

DownloadReportView and service_report_pdf built reports paths from user-influenced names with os.path.join/abspath and no containment check. Added resolve_report_path in mechanic/views.py, which rejects separators and null bytes, realpaths, and enforces os.path.commonpath under the reports dir. Use it for any new file access under reports/.
<!-- /harness-remediation -->

<!-- harness-remediation:tls-verification -->
### tls-verification — Never disable TLS verification

Workshop requests calls (utils/jwt.py, merchant/shop views, seed_database) used verify=False and the identity VehicleOwnershipServiceImpl used a trust-all SSLContext plus NoopHostnameVerifier; now requests uses its default verification (private CA via REQUESTS_CA_BUNDLE, exposed in docker-compose) and the Java RestTemplate uses the default JVM trust store (private CA via -Djavax.net.ssl.trustStore in JAVA_TOOL_OPTIONS). Never pass verify=False or a trust-all manager; configure a CA bundle instead.
<!-- /harness-remediation -->

<!-- harness-remediation:mail-injection -->
### mail-injection — Validate mail recipients and escape mail HTML

SMTPMailServer.sendMail passed raw recipient/subject (user-supplied emails, phone-change forms) to InternetAddress.parse/setSubject and MailBody concatenated user fields into HTML. Now the recipient is strictly parsed as one validated address (control chars and lists rejected, fail closed), the subject has CR/LF/control chars stripped, and MailBody escapes every dynamic field via Spring HtmlUtils; new dynamic mail fields should go through MailBody.escape.
<!-- /harness-remediation -->

<!-- harness-remediation:tls-private-keys -->
### tls-private-keys — Do not commit TLS private keys

Self-signed TLS private keys (server.key) were committed in six service dirs and baked into images. Removed them; services now read TLS_CERTIFICATE/TLS_KEY from runtime mounts (compose TLS_CERT_DIR volume, helm tlsSecretName secret) and TLS only turns on when TLS_ENABLED is set and a key is readable. Generate keys locally with services/gencert.sh (git-ignored) and rotate the old key, which remains in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:cors-allowlist -->
### cors-allowlist — Use an explicit CORS allowlist, not wildcards

Identity controllers used bare @CrossOrigin (wildcard) and workshop used CORS_ORIGIN_ALLOW_ALL plus @csrf_exempt on SignUpView.post. Replaced with one CorsConfigurationSource bean in WebSecurityConfig (origins from app.cors.allowed-origins / CORS_ALLOWED_ORIGINS, no credentials) and django-cors-headers CORS_ALLOWED_ORIGINS from the same env var; the web client is same-origin via nginx so defaults are the localhost web ports. Set CORS_ALLOWED_ORIGINS (compose, helm corsAllowedOrigins) when serving the UI from another host, and do not add per-controller @CrossOrigin.
<!-- /harness-remediation -->

<!-- harness-remediation:ssrf-allowlist -->
### ssrf-allowlist — Check user-supplied URLs before server-side fetch

ContactMechanicView.post fetched the user-supplied mechanic_api URL with requests.get and no destination checks (SSRF). Added is_allowed_mechanic_api in crapi/merchant/views.py: http/https only, no embedded credentials, and the host must be in settings.MECHANIC_API_ALLOWED_HOSTS (default: the workshop service) or resolve only to globally routable IPs; redirects are disabled. Any new server-side fetch of a user URL should go through this check.
<!-- /harness-remediation -->

<!-- harness-remediation:allowed-hosts -->
### allowed-hosts — No wildcard ALLOWED_HOSTS

Workshop settings.py used ALLOWED_HOSTS=['*'] (DNS rebinding / Host header risk). It now reads a comma-separated DJANGO_ALLOWED_HOSTS (wildcard entries dropped) defaulting to crapi-workshop, localhost, 127.0.0.1, 0.0.0.0 (health.sh) and [::1]; compose, k8s and helm workshop configs set it explicitly, so add any new proxy or service hostname there instead of reopening the wildcard.
<!-- /harness-remediation -->

<!-- harness-remediation:postman-tokens -->
### postman-tokens — No literal JWTs in Postman collections

The crAPI Postman collection had signed HS512 JWTs pasted into literal Authorization headers on some requests (one token repeated in three places). Replaced them with 'Bearer {{token}}', the same variable the collection's bearer auth blocks already use; the tokens remain in git history and should be treated as compromised and rotated. Use the {{token}} variable for auth headers in future collection edits.
<!-- /harness-remediation -->

<!-- harness-remediation:jwks-private-key -->
### jwks-private-key — Do not commit the identity JWT private key

The identity JWT RSA private key (n/d/p/q/dp/dq/qi) was committed as jwks.json in services/identity and deploy/{docker,helm,k8s}/keys and baked into the image via Dockerfile. Removed all copies; JwtProvider now reads app.jwksJson (env JWKS or mounted keys/jwks.json via entrypoint.sh) and generates an ephemeral RS256 key via nimbus RSAKeyGenerator when none is supplied. Developers should supply their own key per deployment (git-ignored keys/jwks.json or JWKS env) and rotate: the old key stays in git history.
<!-- /harness-remediation -->

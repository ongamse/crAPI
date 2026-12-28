# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:2xwtkvh_bK7Xa6UOOz5iGa -->
### 2xwtkvh_bK7Xa6UOOz5iGa — Verify JWT signature before reading claims

JwtProvider.getUserNameFromJwtToken used JWTParser.parse and trusted the subject without checking the signature, and validateJwtToken accepted HS256 keyed by the RSA public key, jku-supplied keys, and unsigned PlainJWTs. Both now go through one private hasValidSignature(SignedJWT) that allows only RS256/384/512 and verifies with the server's own RSASSAVerifier(publicRSAKey), and validateJwtToken also checks expiry after the signature check. Never read claims before verifying, and never take key material from token headers.
<!-- /harness-remediation -->

<!-- harness-remediation:542wVQcVYFb0XRlk0pAkFD -->
### 542wVQcVYFb0XRlk0pAkFD — Read DB credentials from the environment

The chatbot service hardcoded a default MongoDB password in dbconnections.py; it now reads MONGO_DB_PASSWORD from the environment and fails closed if unset. The k8s base chatbot Deployment sources it via valueFrom.secretKeyRef (Secret crapi-chatbot-secret, key MONGO_DB_PASSWORD) instead of a committed ConfigMap value; the Secret must be created out of band, and the helm chart still supplies it through its ConfigMap template. Do not re-add the literal to a ConfigMap or Secret manifest.
<!-- /harness-remediation -->

<!-- harness-remediation:D5EBmhI64agCI2tMQASpjL -->
### D5EBmhI64agCI2tMQASpjL — No committed passwords or secret keys

The DB/Mongo/Django SECRET_KEY/gateway vendor passwords were committed in .env files, docker-compose, helm values and k8s ConfigMaps; they now come from env (compose ${VAR:?}), helm `required` values, and a k8s crapi-credentials Secret created by deploy.sh from exported env vars, while the Go gateway, Django settings and Spring properties read API_GATEWAY_PASSWORD from env and fail closed. Never add default credentials to config/compose/values; export them (CI generates them with openssl rand) and rotate the old values since they remain in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:F7GWMB4T9y5-Gkpv4l-PR1 -->
### F7GWMB4T9y5-Gkpv4l-PR1 — Use SecureRandom without a fixed seed

InitialDataConfig.setup seeded java.util.Random with a fixed constant (0), making seed-time vehicle model choice and profile video bytes predictable. It now uses java.security.SecureRandom with no seed and the unused static seed field was removed; do not call setSeed with a constant on PRNGs here.
<!-- /harness-remediation -->

<!-- harness-remediation:KIhmKilariFK8-L23jMC98 -->
### KIhmKilariFK8-L23jMC98 — Check object ownership on every request

Identity service used client-supplied ids (video_id path/query, vehicle carId) without comparing them to the authenticated principal (IDOR/BOLA). Now ProfileServiceImpl.isOwnerOrAdmin and an owner/admin check in VehicleServiceImpl.getVehicleLocation derive the user via userService.getUserFromToken(request) and fail closed (CRAPIExceptionHandler 404 / null -> 404); updateProfileVideo now takes and verifies the path videoId. Always pass the HttpServletRequest into services and verify ownership before using a request-supplied id.
<!-- /harness-remediation -->

<!-- harness-remediation:Okl8GtVopGlT2RgaaIAwyK -->
### Okl8GtVopGlT2RgaaIAwyK — Sanitize forwarded HTTP headers

ContactMechanicView.post copied the client's raw Authorization header into the outgoing requests.get headers. It now goes through get_safe_authorization_header in crapi/merchant/views.py, which accepts only a 'Bearer ' value of printable ASCII (no CR/LF or other control characters) and otherwise returns 400 (messages.INVALID_AUTHORIZATION_HEADER) before any request is made. Validate any client value placed in an outgoing header the same way.
<!-- /harness-remediation -->

<!-- harness-remediation:PE6tioYvlHHDl3ttC3tICg -->
### PE6tioYvlHHDl3ttC3tICg — Bind SQL parameters

ApplyCouponView.post concatenated user.id and the request coupon_code into a raw cursor.execute string; now uses cursor.execute with %s placeholders and a params list. Always bind params for raw SQL; the SQLi regression test now asserts the payload yields COUPON_NOT_FOUND.
<!-- /harness-remediation -->

<!-- harness-remediation:XTRkC2YjTB_rMPkT7fQf4b -->
### XTRkC2YjTB_rMPkT7fQf4b — Keep TLS certificate validation on

Outbound HTTPS calls (workshop requests.* with verify=False, identity RestTemplate with TrustAllStrategy + NoopHostnameVerifier) disabled certificate validation. Workshop now passes settings.OUTBOUND_TLS_VERIFY (TLS_CA_BUNDLE / REQUESTS_CA_BUNDLE path, else True) and identity builds a client5 SSLContext from the JVM default trust store or an optional TLS_TRUSTSTORE with the default hostname verifier; never reintroduce verify=False or trust-all, configure a CA bundle/truststore via env for self-signed internal certs (e.g. the gateway-service cert).
<!-- /harness-remediation -->

<!-- harness-remediation:oEf-scmVYnZuYjaLHQEf_V -->
### oEf-scmVYnZuYjaLHQEf_V — Do not commit private keys

services/gencert.sh copied a generated private key (certs/server.key) into every service directory and each Dockerfile COPYed it into the image. Private keys are now git-ignored and removed from the tree; services read the key from a runtime mount via TLS_KEY (compose ./tls -> /run/tls, helm secret crapi-tls-key), and fail closed with a clear error if TLS is on and the key is missing. Developers should run gencert.sh locally, keep services/certs/server.key out of git, and rotate the previously committed key.
<!-- /harness-remediation -->

<!-- harness-remediation:rsB-gCiajYBkdDyVJDU_fd -->
### rsB-gCiajYBkdDyVJDU_fd — Use an explicit CORS origin allowlist

Per-controller @CrossOrigin (allow-all) in the identity service and CORS_ORIGIN_ALLOW_ALL in workshop settings permitted any origin; replaced with one central CorsConfigurationSource bean in WebSecurityConfig (cors.allowed.origins / CORS_ALLOWED_ORIGINS, no wildcard, no credentials) and django-cors-headers CORS_ALLOWED_ORIGINS from env. Add new controllers without @CrossOrigin and extend the env allowlist instead.
<!-- /harness-remediation -->

<!-- harness-remediation:tN6VEEO_NcqeTH-xWZ-76H -->
### tN6VEEO_NcqeTH-xWZ-76H — Allowlist outbound request URLs

ContactMechanicView.post passed the client-supplied mechanic_api straight to requests.get (SSRF). Added is_allowed_mechanic_api_url in crapi/merchant/views.py: http(s) only, no userinfo, hostname parsed with urlsplit must equal the request host or be in settings.MECHANIC_API_ALLOWED_HOSTS (env MECHANIC_API_ALLOWED_HOSTS); redirects are disabled. Validate outbound URLs with a parsed-hostname allowlist and mock requests.get in tests rather than calling external sites.
<!-- /harness-remediation -->

<!-- harness-remediation:vm04F3uzOcT1cPLF2p2A6r -->
### vm04F3uzOcT1cPLF2p2A6r — Restrict ALLOWED_HOSTS

workshop settings.py used ALLOWED_HOSTS=['*'] (DNS rebinding / Host header). It now reads a comma-separated ALLOWED_HOSTS env var (wildcards dropped) defaulting to localhost,127.0.0.1,[::1],crapi-workshop, wired in docker-compose (WORKSHOP_ALLOWED_HOSTS), k8s configmap and helm configmap; add any new public hostname the gateway forwards as Host to that env var, never '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:yHTwW1wjFHOVBfqEhY2Ali -->
### yHTwW1wjFHOVBfqEhY2Ali — No hardcoded bearer tokens in collections

crAPI.postman_collection.json had hardcoded 'Authorization: Bearer <JWT>' headers on some requests, while the collection already declares a 'token' collection variable populated by the login test script. Use 'Bearer {{token}}' (or {{mechanicToken}}/{{adminToken}}) in headers instead of pasting captured tokens from Postman/Burp.
<!-- /harness-remediation -->

<!-- harness-remediation:z6uUznqYpadcyMq9etJjAM -->
### z6uUznqYpadcyMq9etJjAM — Load signing keys at runtime

Committed jwks.json files (identity service, deploy/{docker,helm,k8s}/keys) and chatbot keys.md embedded a live RS256 private key (d,p,q,dp,dq,qi) and the Docker image baked a default copy; they were removed, entrypoint.sh now fails closed unless /app/keys/jwks.json is mounted, helm/k8s mount the secret at /app/keys, and deploy/docker/scripts/gen-jwks.sh generates a fresh key at runtime (git-ignored output). The old key must be rotated since it remains in git history; UserMessage/EmailTokenGenerator/GenerateVIN hits are charset/message constants (false positives).
<!-- /harness-remediation -->

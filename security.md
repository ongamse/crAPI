# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:2xwtkvh_bK7Xa6UOOz5iGa -->
### 2xwtkvh_bK7Xa6UOOz5iGa — Verify JWT signatures with server key only

JwtProvider.getUserNameFromJwtToken parsed attacker-supplied JWTs without checking the signature, and validateJwtToken accepted PlainJWT, HS256 with a public-key secret, and jku-supplied keys. Both now go through one private parseAndVerify helper (SignedJWT + RSASSAVerifier with the server's own public JWK, RSA algorithms only); never select verification keys from token headers and never read claims before verifying.
<!-- /harness-remediation -->

<!-- harness-remediation:542wVQcVYFb0XRlk0pAkFD -->
### 542wVQcVYFb0XRlk0pAkFD — Chatbot DB password from Secret, not code

The chatbot hardcoded DB passwords in dbconnections.py; it now reads DB_PASSWORD / MONGO_DB_PASSWORD via a fail-closed _required_env helper, and the k8s deployment injects them with secretKeyRef from an operator-provisioned Secret (crapi-chatbot-db-secret). Never put the password in the ConfigMap or any manifest, and rotate the old credential since it remains in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:D5EBmhI64agCI2tMQASpjL -->
### D5EBmhI64agCI2tMQASpjL — No hardcoded credentials in config and deploy files

Hardcoded DB, Mongo, JWT, Django SECRET_KEY and gateway basic-auth credentials were committed in compose, k8s configmaps, helm values, .env files, settings.py, application.properties and gateway-service/main.go. They now load from env (compose ${VAR:?}, k8s secretKeyRef to crapi-secrets, helm required values, Django get_env_value, Spring ${API_GATEWAY_PASSWORD}, Go os.Getenv with constant-time compare); supply values at deploy time and rotate the old ones since they remain in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:F7GWMB4T9y5-Gkpv4l-PR1 -->
### F7GWMB4T9y5-Gkpv4l-PR1 — Use SecureRandom, never a fixed seed

InitialDataConfig seeded java.util.Random with a fixed constant (0), making seed-data randomness predictable. Replaced with java.security.SecureRandom (no fixed seed); use SecureRandom for any random value in this service and never call setSeed with a constant.
<!-- /harness-remediation -->

<!-- harness-remediation:KIhmKilariFK8-L23jMC98 -->
### KIhmKilariFK8-L23jMC98 — Enforce object ownership on identity lookups

Identity service looked up vehicles/profile videos by client-supplied id (carId, video_id) without comparing the owner to the token user. Fixed by resolving the caller via userService.getUserFromToken(request) and requiring owner id equality (admin role allowed only for the admin video delete); pass HttpServletRequest into service methods that take object ids and return the existing not-found response for non-owners.
<!-- /harness-remediation -->

<!-- harness-remediation:Okl8GtVopGlT2RgaaIAwyK -->
### Okl8GtVopGlT2RgaaIAwyK — Validate inbound headers before forwarding

ContactMechanicView.post forwarded the raw request Authorization header to a user-chosen mechanic_api URL. It now rejects (400, messages.INVALID_AUTHORIZATION_HEADER) any value containing CR/LF or other control characters before calling requests.get. Validate any inbound header value before reflecting it into an outbound request.
<!-- /harness-remediation -->

<!-- harness-remediation:PE6tioYvlHHDl3ttC3tICg -->
### PE6tioYvlHHDl3ttC3tICg — Bind SQL parameters in crapi views

ApplyCouponView.post built a raw SQL string by concatenating coupon_code from the request body; it now uses cursor.execute with %s placeholders and a params list (user.id, coupon_code). Always pass user data as bound params to connection.cursor().execute in crapi views.
<!-- /harness-remediation -->

<!-- harness-remediation:Pume8qY5D8LUn5sm8O-Owx -->
### Pume8qY5D8LUn5sm8O-Owx — Canonicalize and confine file paths

DownloadReportView.get joined a user-supplied (URL-decoded) filename into the reports dir, so %2e%2e%2f could escape it; it now requires a bare basename and verifies the realpath stays under the reports dir via os.path.commonpath. service_report_pdf now coerces report_id with int() and re-checks containment before writing. Always canonicalize and confine after any unquote/decoding step.
<!-- /harness-remediation -->

<!-- harness-remediation:XTRkC2YjTB_rMPkT7fQf4b -->
### XTRkC2YjTB_rMPkT7fQf4b — Never disable TLS certificate validation

Outbound HTTPS calls disabled certificate validation (requests verify=False in workshop, Java TrustAllStrategy/NoopHostnameVerifier in identity). Now workshop uses verify=True or the env-configurable settings.IDENTITY_CA_BUNDLE / API_GATEWAY_CA_BUNDLE (PEM path, wired in docker-compose and helm), and identity RestTemplate uses the JVM default trust store (private CA via javax.net.ssl.trustStore). Never re-add verify=False; supply a CA bundle instead.
<!-- /harness-remediation -->

<!-- harness-remediation:oEf-scmVYnZuYjaLHQEf_V -->
### oEf-scmVYnZuYjaLHQEf_V — Never commit private keys

The same RSA private key (server.key, plus the identity server.p12/server.keystore built from it) was committed in six services and baked into images. Keys are now removed from git and loaded at runtime from TLS_KEY / TLS_KEYSTORE paths (compose volume ${TLS_DIR:-./tls}, helm Secret tlsSecretName mounted at /app/tls); services/gencert.sh now writes the key to a git-ignored dir and only copies the public server.crt. Never commit *.key/*.p12 and rotate the exposed key.
<!-- /harness-remediation -->

<!-- harness-remediation:rsB-gCiajYBkdDyVJDU_fd -->
### rsB-gCiajYBkdDyVJDU_fd — Restrict CORS to configured origins

Identity controllers used bare @CrossOrigin (allow all origins) and workshop used CORS_ORIGIN_ALLOW_ALL plus @csrf_exempt on mechanic SignUpView. Removed the per-controller annotations; WebSecurityConfig now exposes a CorsConfigurationSource driven by CORS_ALLOWED_ORIGINS (app.cors.allowed-origins), and workshop settings use CORS_ALLOWED_ORIGINS; both default to same-origin only, so add trusted origins via that env var rather than wildcards.
<!-- /harness-remediation -->

<!-- harness-remediation:tN6VEEO_NcqeTH-xWZ-76H -->
### tN6VEEO_NcqeTH-xWZ-76H — Validate user-supplied outbound URLs

ContactMechanicView.post passed the user-supplied mechanic_api straight to requests.get (SSRF). Added utils.helper.validate_outbound_url (http/https only, no userinfo, host must be in the MECHANIC_API_ALLOWED_HOSTS setting or resolve only to globally routable IPs) and disabled redirects on the call; any new outbound fetch of user URLs in workshop should use that helper, and internal targets must be added to MECHANIC_API_ALLOWED_HOSTS.
<!-- /harness-remediation -->

<!-- harness-remediation:vm04F3uzOcT1cPLF2p2A6r -->
### vm04F3uzOcT1cPLF2p2A6r — Restrict ALLOWED_HOSTS

workshop settings.py used ALLOWED_HOSTS=['*'] (DNS rebinding / Host header risk); it now reads a comma separated ALLOWED_HOSTS env var (wildcard entries dropped) defaulting to localhost, loopback and the crapi-workshop service names, and compose, k8s and helm configs set it so the web proxy (Host: crapi-workshop:8000) keeps working. Add any new public/proxy hostnames via WORKSHOP_ALLOWED_HOSTS (compose) or workshop.config.allowedHosts (helm) instead of re-adding '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:yHTwW1wjFHOVBfqEhY2Ali -->
### yHTwW1wjFHOVBfqEhY2Ali — No captured JWTs in Postman collection

The crAPI Postman collection had hardcoded JWTs in Authorization headers of saved requests. Replaced them with the collection's existing {{token}} variable (already used by the bearer auth blocks). Use {{token}} for any new request headers and never commit captured JWTs; rotate/expire the exposed tokens since they remain in git history.
<!-- /harness-remediation -->

<!-- harness-remediation:z6uUznqYpadcyMq9etJjAM -->
### z6uUznqYpadcyMq9etJjAM — No private JWK committed

A full RSA private JWK (d,p,q,dp,dq,qi) was committed as jwks.json in identity, deploy/{docker,helm,k8s}/keys and copied into chatbot keys.md, and was baked into the identity image as default_jwks.json. JwtProvider now accepts an optional JWKS (env/mounted file via entrypoint.sh) and otherwise generates an ephemeral RSAKeyGenerator key at startup; deploy scripts create the jwt-key-secret only from a user-supplied keys/jwks.json, which is git-ignored. The previously committed key remains in git history and must be rotated.
<!-- /harness-remediation -->

# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:2xwtkvh_bK7Xa6UOOz5iGa -->
### 2xwtkvh_bK7Xa6UOOz5iGa — Verify JWT signatures with the server key only

JwtProvider parsed tokens without verifying them (getUserNameFromJwtToken) and validateJwtToken accepted HS256 with the public key, JKU/kid-chosen keys and unsigned PlainJWT. Both now go through one private verifySignature that requires RS256 and verifies only with the server RSA public key (RSASSAVerifier); any new token-reading code should call it rather than JWTParser.
<!-- /harness-remediation -->

<!-- harness-remediation:542wVQcVYFb0XRlk0pAkFD -->
### 542wVQcVYFb0XRlk0pAkFD — No literal fallback credentials for DB settings

chatbot dbconnections.py embedded a default Mongo password in os.environ.get(); it now requires MONGO_DB_PASSWORD from the environment (already set in docker-compose, helm, k8s configs and services/chatbot/.env). Do not add literal fallback credentials for DB settings.
<!-- /harness-remediation -->

<!-- harness-remediation:D5EBmhI64agCI2tMQASpjL -->
### D5EBmhI64agCI2tMQASpjL — Pass passwords through env or Secrets, not config files

DB/Mongo passwords, Django SECRET_KEY, the unused JWT_SECRET and the gateway vendor password (Pa$$4Vendor_1 in identity application.properties, workshop settings.py and gateway-service main.go) were committed in compose, helm, k8s and .env files. They now come from env: compose uses ${VAR:?required} interpolation from deploy/docker/.env or the shell, k8s uses a crapi-secrets Secret created by deploy.sh scripts with secretKeyRef, helm renders templates/secrets.yaml (explicit value, then existing cluster value via lookup, then randAlphaNum). Do not put literal passwords in configmaps/values; add
<!-- /harness-remediation -->

<!-- harness-remediation:F7GWMB4T9y5-Gkpv4l-PR1 -->
### F7GWMB4T9y5-Gkpv4l-PR1 — Use SecureRandom without constant seeds

InitialDataConfig seeded java.util.Random with a fixed constant, making seed-data model/video bytes predictable; now uses java.security.SecureRandom with no seed. Do not call setSeed with constants for generated data here.
<!-- /harness-remediation -->

<!-- harness-remediation:KIhmKilariFK8-L23jMC98 -->
### KIhmKilariFK8-L23jMC98 — Check object ownership against the token user

Identity service looked up objects by client-supplied ids (video_id path var ignored in updateProfileVideo; findById in convertVideo/delete*; findByUuid in getVehicleLocation) without checking ownership. Now ProfileServiceImpl.isOwner(...) and a token-user owner check in VehicleServiceImpl.getVehicleLocation compare the referenced object's owner id to userService.getUserFromToken(request); always verify the referenced object belongs to the token user before use.
<!-- /harness-remediation -->

<!-- harness-remediation:Okl8GtVopGlT2RgaaIAwyK -->
### Okl8GtVopGlT2RgaaIAwyK — Forward only validated allowlisted headers

ContactMechanicView forwarded the raw request Authorization META value as an outbound header; it now goes through utils.helper.get_forwardable_auth_header, which forwards only Authorization and rejects any non-printable-ASCII value (CR/LF) with a 400. Forward only allowlisted, validated headers in future outbound requests.
<!-- /harness-remediation -->

<!-- harness-remediation:PE6tioYvlHHDl3ttC3tICg -->
### PE6tioYvlHHDl3ttC3tICg — Bind SQL parameters in cursor.execute

ApplyCouponView.post built the applied_coupon SELECT by concatenating the request coupon_code; now uses cursor.execute with %s bound parameters for user_id and coupon_code. Always pass user input as params to cursor.execute in this repo.
<!-- /harness-remediation -->

<!-- harness-remediation:Pume8qY5D8LUn5sm8O-Owx -->
### Pume8qY5D8LUn5sm8O-Owx — Confine the final resolved path

DownloadReportView validated the filename before unquote(), so %2e%2e%2f decoded into a traversal after the check; the path is now resolved with os.path.realpath and confined to BASE_DIR/reports via os.path.commonpath, and service_report_pdf builds its file name from int(report_id) with the same confinement. Always confine the final resolved path, not just the pre-decoded input.
<!-- /harness-remediation -->

<!-- harness-remediation:XTRkC2YjTB_rMPkT7fQf4b -->
### XTRkC2YjTB_rMPkT7fQf4b — Never disable TLS certificate validation

Workshop requests calls (seed_database, merchant/shop views, utils/jwt) used verify=False and identity VehicleOwnershipServiceImpl used a TrustAll/NoopHostnameVerifier HttpClient; now requests uses verify=True (custom CAs via the standard REQUESTS_CA_BUNDLE env) and the Java RestTemplate uses the JVM default trust store (custom CAs via javax.net.ssl.trustStore). Never disable cert validation for internal calls; supply the CA bundle through env instead.
<!-- /harness-remediation -->

<!-- harness-remediation:oEf-scmVYnZuYjaLHQEf_V -->
### oEf-scmVYnZuYjaLHQEf_V — Do not commit private keys

A shared RSA TLS private key was committed as server.key in six services; the keys are removed from the tree and git-ignored, and services/gencert.sh (the in-repo generator that copies certs into each service) must be run at build/deploy time, or TLS_KEY/TLS_CERTIFICATE pointed at a mounted secret (gateway-service now honors those env vars like community's routes.go). Never commit generated server.key files; rotate the exposed key.
<!-- /harness-remediation -->

<!-- harness-remediation:rsB-gCiajYBkdDyVJDU_fd -->
### rsB-gCiajYBkdDyVJDU_fd — Use a CORS origin allowlist, never wildcards

Identity controllers used bare @CrossOrigin (allow all origins) and workshop used CORS_ORIGIN_ALLOW_ALL=True. Replaced with one shared CorsConfigurationSource bean (com.crapi.config.CorsConfig, picked up by http.cors(withDefaults())) and Django CORS_ALLOWED_ORIGINS, both fed by the CORS_ALLOWED_ORIGINS env var with a localhost web-UI default; set that var to the public UI origin(s) in compose/helm. Never add wildcards or per-controller @CrossOrigin.
<!-- /harness-remediation -->

<!-- harness-remediation:tN6VEEO_NcqeTH-xWZ-76H -->
### tN6VEEO_NcqeTH-xWZ-76H — Validate user-controlled outbound URLs

ContactMechanicView.post passed the user-supplied mechanic_api straight to requests.get (SSRF). Added utils.helper.is_safe_outbound_url (http/https only, no userinfo, all resolved IPs must be global, explicit hosts via MECHANIC_API_ALLOWED_HOSTS env) and disabled redirects; reuse this helper for any other user-controlled outbound URL.
<!-- /harness-remediation -->

<!-- harness-remediation:vm04F3uzOcT1cPLF2p2A6r -->
### vm04F3uzOcT1cPLF2p2A6r — Set ALLOWED_HOSTS explicitly

Workshop settings.py had ALLOWED_HOSTS=['*'] (DNS rebinding / Host header risk); it now reads a comma separated ALLOWED_HOSTS env var (wildcard entries dropped) defaulting to localhost, loopback and the crapi-workshop service name, and compose, helm and k8s workshop config pass it explicitly. Add any new public hostname via WORKSHOP_ALLOWED_HOSTS (compose) or workshop.config.extraAllowedHosts (helm), never '*'.
<!-- /harness-remediation -->

<!-- harness-remediation:yHTwW1wjFHOVBfqEhY2Ali -->
### yHTwW1wjFHOVBfqEhY2Ali — Use {{token}} instead of pasted tokens in Postman

Two requests in the crAPI Postman collection carried literal HS512 JWTs in Authorization headers; replaced with 'Bearer {{token}}', the collection variable the login request sets via pm.collectionVariables.set('token', ...). Never paste captured tokens into Postman headers; use the {{token}} collection variable. The old tokens remain in git history and should be treated as compromised (expired, demo user).
<!-- /harness-remediation -->

<!-- harness-remediation:z6uUznqYpadcyMq9etJjAM -->
### z6uUznqYpadcyMq9etJjAM — Do not commit JWKS private key material

Committed jwks.json copies (services/identity, deploy/docker|helm|k8s keys) held the RSA private key parameters d/p/q/dp/dq/qi and were baked into the identity image as a default. JwtProvider now loads the JWKS from the mounted keys/jwks.json (or JWKS env) via entrypoint.sh and otherwise generates an ephemeral RS256 key with nimbus RSAKeyGenerator; do not commit jwks.json (now gitignored) and rotate the old key because it remains in git history.
<!-- /harness-remediation -->

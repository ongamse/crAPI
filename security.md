# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:issue-2xwtkvh_bK7Xa6UOOz5iGa -->
### issue-2xwtkvh_bK7Xa6UOOz5iGa — Verify JWT signatures before trusting claims

JwtProvider.getUserNameFromJwtToken parsed claims with JWTParser without verifying the signature, and validateJwtToken accepted HS256 (public-key confusion), header jku/kid keys and unsigned PlainJWT. Both now go through one private hasValidSignature() that only accepts RS256 verified with the service's own RSASSAVerifier(publicRSAKey); getUserNameFromJwtToken throws ParseException on a bad signature (fail closed). Never trust header-supplied key material, and verify before reading claims.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-542wVQcVYFb0XRlk0pAkFD -->
### issue-542wVQcVYFb0XRlk0pAkFD — Chatbot Mongo password comes from a Secret

chatbot dbconnections.py had a hardcoded Mongo password default; it now requires MONGO_DB_PASSWORD from the environment. The k8s chatbot Deployment reads it via secretKeyRef from the crapi-mongodb-credentials Secret, which deploy.sh creates from the operator-supplied MONGO_DB_PASSWORD env var. Never put the live value in a ConfigMap or manifest, and rotate the old password.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-D5EBmhI64agCI2tMQASpjL -->
### issue-D5EBmhI64agCI2tMQASpjL — Credentials come from the environment, never from committed files

Shared DB/Mongo/JWT/gateway/seed credentials were committed in .env files, k8s ConfigMaps, helm values, compose files, Django settings, seed scripts and test helpers. Credentials now come from env: compose uses ${VAR:?msg}, helm uses required() with no committed defaults, k8s uses secretKeyRef to Secrets created in deploy/k8s/base/deploy.sh from operator env, gateway/workshop/identity read API_GATEWAY_PASSWORD (gateway fails closed, constant-time compare), seeded mechanic password is MECHANIC_SEED_PASSWORD or a random secrets.token_urlsafe, and unit-test helpers generate random passwords. Neve
<!-- /harness-remediation -->

<!-- harness-remediation:issue-F7GWMB4T9y5-Gkpv4l-PR1 -->
### issue-F7GWMB4T9y5-Gkpv4l-PR1 — Use SecureRandom, never a seeded PRNG

InitialDataConfig seeded java.util.Random with a constant (0), making seed-time vehicle model choice and profile video bytes predictable. Replaced with an unseeded java.security.SecureRandom (field type stays Random); do not call setSeed on PRNGs, and use SecureRandom for any generated data.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-KIhmKilariFK8-L23jMC98 -->
### issue-KIhmKilariFK8-L23jMC98 — Check resource ownership against the token user

identity service handlers took client-supplied video_id/carId and hit repositories (findById/findByUuid) without comparing the owner to userService.getUserFromToken(request). Added an ownership filter (ProfileServiceImpl.isOwner, Objects.equals on user ids) to convertVideo/deleteProfileVideo/deleteAdminProfileVideo (admin role also allowed), made updateProfileVideo require the path video_id to match the caller's own video, and made getVehicleLocation require the token user to own the car; failures reuse the existing 404/null-to-404 paths. In new endpoints always resolve the current user via us
<!-- /harness-remediation -->

<!-- harness-remediation:issue-Okl8GtVopGlT2RgaaIAwyK -->
### issue-Okl8GtVopGlT2RgaaIAwyK — Validate inbound headers before forwarding them

ContactMechanicView forwarded the raw request.META HTTP_AUTHORIZATION value into an outbound requests.get header. It now goes through get_safe_authorization_header in crapi/merchant/views.py, which fullmatches a Bearer token regex that excludes CR/LF, whitespace and control characters, and returns 401 otherwise. Validate any inbound header value this way before copying it to an outbound request.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-PE6tioYvlHHDl3ttC3tICg -->
### issue-PE6tioYvlHHDl3ttC3tICg — Bind SQL parameters

ApplyCouponView.post built a raw SQL string by concatenating coupon_code from the request body; it now uses cursor.execute with %s placeholders and a params list. Always bind user input via cursor.execute(sql, params); the test_sql_injection test now asserts the payload is treated as an unknown coupon.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-Pume8qY5D8LUn5sm8O-Owx -->
### issue-Pume8qY5D8LUn5sm8O-Owx — Contain report file paths

DownloadReportView and service_report_pdf built report paths from request data with os.path.join/abspath and no containment check. Added resolve_report_path() in mechanic/views.py, which accepts only a plain basename, resolves it with realpath and checks os.path.commonpath against the reports dir, and both sinks now use it. Route any new file access under reports/ through this helper.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-XTRkC2YjTB_rMPkT7fQf4b -->
### issue-XTRkC2YjTB_rMPkT7fQf4b — Keep TLS verification on for outbound calls

Outbound requests in workshop used verify=False and identity's RestTemplate used a trust-all SSL context; workshop now passes settings.OUTBOUND_TLS_VERIFY (True, or the PEM path from TLS_CA_BUNDLE) and identity uses the default JVM trust store (private CAs via -Djavax.net.ssl.trustStore). Never add a verify=False default; supply a CA bundle instead.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-BU3dZ96NK4EHj-FQr1F_0 -->
### issue-BU3dZ96NK4EHj-FQr1F_0 — Reject header injection and escape mail HTML

SMTPMailServer.sendMail passed user-supplied recipient/subject straight to jakarta.mail and MailBody interpolated form values into HTML unescaped. Now sendMail rejects CR/LF/control chars in recipient and subject, parses recipients strictly (InternetAddress.parse(..., true) + validate()) and reuses the parsed addresses; MailBody escapes form values with Spring HtmlUtils.htmlEscape. Validate header-bound values in sendMail and HTML-escape any user data added to mail bodies.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-oEf-scmVYnZuYjaLHQEf_V -->
### issue-oEf-scmVYnZuYjaLHQEf_V — TLS private keys are supplied at run time

The same RSA TLS private key was committed as server.key in six services and baked into images via COPY certs. Keys are now git-ignored and supplied at run time through TLS_KEY (compose bind mount via TLS_KEY_FILE, optional k8s/Helm Secret crapi-tls-key mounted at /run/tls); entrypoints fail closed if TLS is on and the key is missing, and gencert.sh keeps the key out of service dirs. The key remains in git history and must be rotated.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-rsB-gCiajYBkdDyVJDU_fd -->
### issue-rsB-gCiajYBkdDyVJDU_fd — Configure CORS in one place with explicit origins

Identity controllers each carried a bare @CrossOrigin (wildcard origins) and the workshop SignUpView had a method-level @csrf_exempt. CORS is now one CorsConfigurationSource bean in WebSecurityConfig driven by cors.allowed-origins (CORS_ALLOWED_ORIGINS env, empty = same-origin only, wired in docker-compose, helm and k8s identity config); add new origins there, never per controller. The csrf_exempt decorator was removed from the DRF post method (DRF as_view already exempts and no session auth is used, so no behaviour change).
<!-- /harness-remediation -->

<!-- harness-remediation:issue-tN6VEEO_NcqeTH-xWZ-76H -->
### issue-tN6VEEO_NcqeTH-xWZ-76H — Allowlist outbound request destinations (SSRF)

ContactMechanicView.post passed the client-supplied mechanic_api straight to requests.get (SSRF). It now goes through get_allowed_mechanic_api_url in crapi/merchant/views.py, which allows only http/https destinations whose host and port are in settings.MECHANIC_API_ALLOWED_HOSTS (localhost/127.0.0.1 gateway ports plus the MECHANIC_API_ALLOWED_HOSTS env var), rejects userinfo URLs, and disables redirects. Add any new deployment hostname to that env var, and mock requests.get in tests rather than calling external sites.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-vm04F3uzOcT1cPLF2p2A6r -->
### issue-vm04F3uzOcT1cPLF2p2A6r — Restrict Django ALLOWED_HOSTS

Workshop Django settings used ALLOWED_HOSTS = ['*'], enabling Host header / DNS rebinding abuse. Replaced with an explicit default list (localhost, 127.0.0.1, [::1], 0.0.0.0 for health.sh, crapi-workshop, workshop) extended via the comma separated ALLOWED_HOSTS env var (a bare '*' is ignored); set that env var for any other hostname the service is reached by.
<!-- /harness-remediation -->

<!-- harness-remediation:issue-yHTwW1wjFHOVBfqEhY2Ali -->
### issue-yHTwW1wjFHOVBfqEhY2Ali — No captured tokens in Postman headers

Two requests in crAPI.postman_collection.json carried a hardcoded Authorization Bearer JWT header; replaced with Bearer {{token}}, the collection variable already set by the login test script. Never paste captured tokens into Postman headers; reference the runtime collection variable (the same token is also still hardcoded at two other occurrences that belong to separate issues).
<!-- /harness-remediation -->

<!-- harness-remediation:issue-z6uUznqYpadcyMq9etJjAM -->
### issue-z6uUznqYpadcyMq9etJjAM — Never commit private JWKS

The identity RS256 private JWKS (d/p/q/dp/dq/qi) was committed in four jwks.json copies and baked into the image as a default. The files are removed and git-ignored. The key is now supplied at run time (JWKS_FILE for compose and deploy.sh, --set-file identity.jwtKeySecret.jwks with a helm required check), the entrypoint fails closed without /app/keys/jwks.json, and services/gen_jwks.py makes a fresh key. The old key remains in git history and must be rotated; never commit a private JWK.
<!-- /harness-remediation -->

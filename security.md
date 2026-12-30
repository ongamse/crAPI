# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-secrets-from-env -->
### sec-secrets-from-env — Keep credentials out of source and deploy config

Database passwords, Django SECRET_KEY and the gateway password come from one runtime source: compose uses ${VAR:?} fed by deploy/docker/generate-secrets.sh, k8s and helm use a crapi-secrets Secret, and services read environment variables. Add new credentials there, not to ConfigMaps, .env files or code defaults.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-signing-keys-runtime -->
### sec-signing-keys-runtime — Supply signing keys at runtime

Never commit private keys or JWKS files with private members (d/p/q/dp/dq/qi). The identity service reads the key from the JWKS env var or a mounted keys/jwks.json, and these keys must be rotated if they ever reach git history.
<!-- /harness-remediation -->

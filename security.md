# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-secrets-from-env -->
### sec-secrets-from-env — Keep credentials out of the repository

Database, Mongo, SECRET_KEY and gateway passwords are read from environment variables or a Kubernetes/Helm Secret, never committed in compose, ConfigMaps or .env files. Rotate any value that was previously committed.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-keys -->
### sec-no-committed-keys — Mount signing keys and TLS keys at runtime

Private keys (server.key, the identity service JWKS) are not committed; services load them from a mounted secret or env and start without TLS or with an ephemeral key when none is provided. Rotate keys that were ever in git history.
<!-- /harness-remediation -->

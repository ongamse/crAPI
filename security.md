# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Pass request values to cursor.execute as bound parameters (%s placeholders with a params list), never by string concatenation.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-secure-random -->
### sec-secure-random — Use SecureRandom for generated data

Use java.security.SecureRandom without a fixed seed for any random selection or bytes, including seed-data code.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-keys -->
### sec-no-committed-keys — Never commit signing keys

Supply JWKS and TLS private keys at runtime through env or a mounted secret (for example jwt-key-secret at /app/keys), and rotate any key that was committed.
<!-- /harness-remediation -->

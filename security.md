# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-ownership-checks -->
### sec-ownership-checks — Check object ownership before use

Video ids and vehicle ids from the request are checked against the token user (isVideoOwnedBy, vehicle owner id) and fail closed with the existing 404 path. Apply the same check to any new id-based endpoint.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-header-validation -->
### sec-mail-header-validation — Validate mail recipients and subjects

SMTPMailServer.sendMail rejects control characters in the recipient, parses it strictly with InternetAddress and strips control characters from the subject. Validate any new header-bound mail value the same way.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-keys -->
### sec-no-committed-keys — Keep private keys out of the repo

TLS server.key files and JWKS private keys are not committed. Generate TLS keys with services/gencert.sh or mount them at runtime. The identity service loads a JWKS from the JWKS env or generates a key at startup.
<!-- /harness-remediation -->

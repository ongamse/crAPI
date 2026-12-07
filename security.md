# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-sql-bind -->
### sec-sql-bind — Bind SQL parameters

Pass request values as the params argument of cursor.execute instead of concatenating them into SQL strings.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-contain-paths -->
### sec-contain-paths — Contain user-derived file paths

Decode the user-supplied name, resolve it with realpath, and require commonpath containment under the base directory before opening or writing a file.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-verify-jwt -->
### sec-verify-jwt — Verify JWT signatures with the service key

Never choose the algorithm or key from token headers (alg, jku, kid); verify every token as RS256 against the service's own public key and fail closed.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-outbound-allowlist -->
### sec-outbound-allowlist — Allowlist outbound request targets and headers

Outbound URLs from user input must be http/https with a hostname in MECHANIC_API_ALLOWED_HOSTS and no redirects; request-derived header values must be printable ASCII without CR/LF.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-tls-verify -->
### sec-tls-verify — Keep TLS validation on

Use verify=True and the default JVM SSL context; supply private CAs through REQUESTS_CA_BUNDLE or the JVM trust store rather than disabling verification.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-authz-ownership -->
### sec-authz-ownership — Scope object lookups to the authenticated user

Resolve the token user first and check ownership (or query by user id) before loading a car or video by a client-supplied id.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-mail-input -->
### sec-mail-input — Validate and escape mail inputs

Reject CR/LF in recipients and subjects, parse addresses strictly, and HTML-escape user values placed in mail bodies.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-csrf-hosts -->
### sec-csrf-hosts — Keep CSRF and host validation enabled

CSRF stays on with exemptions limited to Authorization-header requests and permitAll auth paths; ALLOWED_HOSTS is an explicit list extended through the env var, never a wildcard.
<!-- /harness-remediation -->

<!-- harness-remediation:sec-no-committed-keys -->
### sec-no-committed-keys — Keep keys and credentials out of git

Private keys, JWKS private material and passwords are supplied by env or generated locally (gencert.sh); ephemeral keys are the fallback, and any key already in history must be rotated.
<!-- /harness-remediation -->

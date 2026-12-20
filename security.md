# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-allowed-hosts -->
### sec-allowed-hosts — Keep Django ALLOWED_HOSTS an allowlist

The workshop service lists loopback and its internal service names in ALLOWED_HOSTS and reads extra hostnames from the ALLOWED_HOSTS env var. Add new public hostnames there instead of using a wildcard.
<!-- /harness-remediation -->

# Security

Security rules for this repository. Marked blocks are maintained by Harness remediation. Text outside those blocks is left as written.


<!-- harness-remediation:sec-outbound-header-validation -->
### sec-outbound-header-validation — Validate values used in outbound HTTP headers

Request-derived values forwarded as outbound headers (for example the Authorization value in the merchant contact-mechanic flow) go through get_safe_header_value, which rejects CR/LF and other control characters before the call.
<!-- /harness-remediation -->

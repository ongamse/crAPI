import ipaddress
import socket
from base64 import b64encode
from urllib.parse import urlsplit


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


def is_safe_header_value(value):
    """
    Check that a request derived value may be forwarded in an HTTP header
    (header injection guard): None is accepted (header omitted), otherwise
    the value must be a string without CR/LF or other control characters.
    :param value: header value to be checked
    :returns True if the value is safe to use as a header value, False otherwise
    """
    if value is None:
        return True
    if not isinstance(value, str):
        return False
    return all(ord(ch) >= 32 and ord(ch) != 127 for ch in value)


def is_safe_outbound_url(url, allowed_hosts=()):
    """
    Check that a user supplied URL is safe to request from the server (SSRF guard).
    - only http/https schemes with a hostname are accepted
    - every address the host resolves to must not be link-local (cloud metadata),
      multicast, reserved or unspecified
    - loopback / private addresses are only accepted when the hostname is in
      allowed_hosts (explicit operator allowlist)
    :param url: url to be checked
    :param allowed_hosts: iterable of hostnames allowed to be internal
    :returns True if the url may be requested, False otherwise
    """
    try:
        parts = urlsplit(url)
        hostname = parts.hostname
        port = parts.port
    except (ValueError, TypeError, AttributeError):
        return False
    if parts.scheme not in ("http", "https") or not hostname:
        return False
    allowed = {h.strip().lower() for h in allowed_hosts if h and h.strip()}
    internal_allowed = hostname.lower() in allowed
    try:
        addr_infos = socket.getaddrinfo(
            hostname, port or (443 if parts.scheme == "https" else 80)
        )
    except (socket.gaierror, UnicodeError):
        return False
    if not addr_infos:
        return False
    for info in addr_infos:
        try:
            ip = ipaddress.ip_address(info[4][0].split("%")[0])
        except ValueError:
            return False
        if isinstance(ip, ipaddress.IPv6Address) and ip.ipv4_mapped:
            ip = ip.ipv4_mapped
        if ip.is_loopback or ip.is_private:
            # note: ::1 is also inside the IPv6 reserved block, so decide
            # loopback/private before the reserved check
            if ip.is_link_local or ip.is_unspecified or not internal_allowed:
                return False
            continue
        if (
            ip.is_link_local
            or ip.is_multicast
            or ip.is_reserved
            or ip.is_unspecified
        ):
            return False
    return True

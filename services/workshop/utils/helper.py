import ipaddress
import re
import socket
from base64 import b64encode
from urllib.parse import urlsplit


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


_BEARER_AUTH_HEADER_RE = re.compile(r"Bearer [\x21-\x7e]+")


def validate_bearer_auth_header(value):
    """
    Validate an Authorization header value before it is forwarded in an
    outbound request header (header injection guard).
    Only "Bearer <token>" is accepted; the token must be printable, non-space
    ASCII, so CR/LF and other control characters are rejected.
    :raises ValueError: when the value must not be forwarded
    """
    if not isinstance(value, str) or not _BEARER_AUTH_HEADER_RE.fullmatch(value):
        raise ValueError("Invalid Authorization header.")
    return value


def validate_outbound_url(url, trusted_hosts=()):
    """
    Validate a user supplied URL before the server requests it (SSRF guard).
    - only http/https, no embedded credentials, a hostname is required
    - every address the host resolves to must be a public (global) address
    - hosts in trusted_hosts may resolve to loopback/private addresses, but
      link-local (cloud metadata), unspecified and multicast addresses are
      always rejected
    :raises ValueError: when the URL must not be requested
    """
    if not isinstance(url, str):
        raise ValueError("Invalid URL.")
    try:
        parts = urlsplit(url.strip())
        hostname = parts.hostname
        port = parts.port
    except ValueError:
        raise ValueError("Invalid URL.")
    if parts.scheme not in ("http", "https") or not hostname:
        raise ValueError("Invalid URL.")
    if parts.username is not None or parts.password is not None:
        raise ValueError("Invalid URL.")

    trusted = hostname.lower() in {h.lower() for h in trusted_hosts}
    try:
        addr_infos = socket.getaddrinfo(
            hostname, port or (443 if parts.scheme == "https" else 80)
        )
    except socket.gaierror:
        raise ValueError("Invalid URL.")
    if not addr_infos:
        raise ValueError("Invalid URL.")
    for info in addr_infos:
        ip = ipaddress.ip_address(info[4][0].split("%")[0])
        if getattr(ip, "ipv4_mapped", None):
            ip = ip.ipv4_mapped
        if ip.is_link_local or ip.is_unspecified or ip.is_multicast:
            raise ValueError("Invalid URL.")
        if not trusted and not ip.is_global:
            raise ValueError("Invalid URL.")
    return url

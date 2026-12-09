import ipaddress
import socket
from base64 import b64encode
from urllib.parse import urlparse


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


def validate_outbound_url(url, allowed_hosts=()):
    """
    Validates a user supplied URL before the server requests it (SSRF guard).
    - only http/https URLs with a hostname and no embedded credentials
    - hosts listed in allowed_hosts (hostname or hostname:port) are permitted
    - any other host must resolve only to globally routable addresses, so
      loopback, private, link-local (cloud metadata) etc. targets are rejected
    :raises ValueError: if the URL is not allowed
    """
    if not isinstance(url, str):
        raise ValueError("Invalid URL")
    try:
        parsed = urlparse(url.strip())
        port = parsed.port
    except ValueError:
        raise ValueError("Invalid URL")
    if parsed.scheme not in ("http", "https"):
        raise ValueError("Invalid URL scheme")
    if not parsed.hostname or parsed.username or parsed.password:
        raise ValueError("Invalid URL")

    hostname = parsed.hostname.lower()
    allowed = {h.strip().lower() for h in allowed_hosts if h and h.strip()}
    if hostname in allowed or (port and f"{hostname}:{port}" in allowed):
        return url

    try:
        addr_infos = socket.getaddrinfo(
            hostname, port or (443 if parsed.scheme == "https" else 80)
        )
    except socket.gaierror:
        # Unresolvable host: nothing internal to reach, the request will fail
        return url
    for addr_info in addr_infos:
        ip = ipaddress.ip_address(addr_info[4][0].split("%")[0])
        if getattr(ip, "ipv4_mapped", None):
            ip = ip.ipv4_mapped
        if not ip.is_global:
            raise ValueError("URL host is not allowed")
    return url

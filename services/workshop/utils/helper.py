import ipaddress
import re
import socket
from base64 import b64encode
from urllib.parse import urlsplit


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


def get_forwardable_auth_header(request_meta):
    """
    Header injection (CWE-113) guard for the Authorization header that is
    forwarded on outbound requests. Only the Authorization header is ever
    forwarded; its value must be printable ASCII without CR/LF or any other
    control character.
    :param request_meta: the incoming request META dict
    :returns dict with the Authorization header (empty if none was supplied)
    :raises ValueError: if the supplied value is not a safe header value
    """
    value = request_meta.get("HTTP_AUTHORIZATION")
    if value is None:
        return {}
    if not isinstance(value, str) or not re.fullmatch(r"[\x20-\x7e]*", value):
        raise ValueError("Invalid Authorization header value")
    return {"Authorization": value}


def is_safe_outbound_url(url, allowed_hosts=()):
    """
    SSRF guard for user supplied URLs.
    Accepts only http/https URLs with a host. Every address the host resolves
    to must be a public one (no loopback, private, link-local/metadata,
    multicast, reserved or unspecified ranges), unless the host name is
    explicitly listed in allowed_hosts.
    :param url: user supplied url
    :param allowed_hosts: iterable of explicitly trusted host names
    :returns True if the url may be requested, False otherwise
    """
    if not isinstance(url, str):
        return False
    try:
        parsed = urlsplit(url.strip())
        port = parsed.port
    except ValueError:
        return False
    if parsed.scheme not in ("http", "https") or not parsed.hostname:
        return False
    if parsed.username or parsed.password:
        return False
    host = parsed.hostname.lower()
    if host in {h.strip().lower() for h in allowed_hosts if h and h.strip()}:
        return True
    try:
        addr_infos = socket.getaddrinfo(
            host,
            port or (443 if parsed.scheme == "https" else 80),
            proto=socket.IPPROTO_TCP,
        )
    except (socket.gaierror, UnicodeError):
        return False
    if not addr_infos:
        return False
    for addr_info in addr_infos:
        try:
            ip = ipaddress.ip_address(addr_info[4][0].split("%")[0])
        except ValueError:
            return False
        if isinstance(ip, ipaddress.IPv6Address) and ip.ipv4_mapped:
            ip = ip.ipv4_mapped
        if not ip.is_global or ip.is_multicast:
            return False
    return True

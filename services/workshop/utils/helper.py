import ipaddress
import os
import socket
from base64 import b64encode
from urllib.parse import urlsplit

# Path of the in-app endpoint the web client asks the workshop to call back.
RECEIVE_REPORT_PATH = "/workshop/api/mechanic/receive_report"


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


def _is_public_ip(address):
    """
    True only for globally routable addresses. Rejects loopback, private,
    link-local (incl. cloud metadata 169.254.169.254), reserved, multicast
    and unspecified addresses.
    """
    try:
        ip = ipaddress.ip_address(address.split("%", 1)[0])
    except ValueError:
        return False
    if isinstance(ip, ipaddress.IPv6Address) and ip.ipv4_mapped is not None:
        ip = ip.ipv4_mapped
    return ip.is_global and not ip.is_multicast


def is_safe_outbound_url(url, own_host=None):
    """
    Validate a user supplied URL before the server requests it (SSRF guard).

    Allowed:
      * http/https URLs without embedded credentials whose host resolves
        only to public IP addresses
      * the app's own receive_report endpoint (same host as the incoming
        request) used by the contact mechanic feature
      * hosts listed in the comma separated MECHANIC_API_ALLOWED_HOSTS
        environment variable (host or host:port)
    :param url: url supplied by the client
    :param own_host: host[:port] of the incoming request
    :returns bool
    """
    if not isinstance(url, str):
        return False
    try:
        parts = urlsplit(url.strip())
        hostname = parts.hostname
        port = parts.port
    except ValueError:
        return False
    if parts.scheme not in ("http", "https") or not hostname:
        return False
    if parts.username is not None or parts.password is not None:
        return False

    netloc = parts.netloc.lower()
    if own_host and netloc == own_host.lower():
        if parts.path.rstrip("/") == RECEIVE_REPORT_PATH:
            return True

    allowed_hosts = {
        h.strip().lower()
        for h in os.environ.get("MECHANIC_API_ALLOWED_HOSTS", "").split(",")
        if h.strip()
    }
    if netloc in allowed_hosts or hostname.lower() in allowed_hosts:
        return True

    try:
        infos = socket.getaddrinfo(
            hostname, port or (443 if parts.scheme == "https" else 80)
        )
    except (socket.gaierror, UnicodeError):
        return False
    addresses = {info[4][0] for info in infos}
    return bool(addresses) and all(_is_public_ip(a) for a in addresses)

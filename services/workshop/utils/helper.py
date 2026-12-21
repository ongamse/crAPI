import ipaddress
import socket
from base64 import b64encode
from urllib.parse import urlsplit


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


def is_safe_outbound_url(url, allowed_hosts):
    """
    Validate a user supplied URL before the server requests it (SSRF guard).
    The URL must be http(s), carry no credentials, target a host present in
    allowed_hosts, and must not resolve to a link-local (cloud metadata),
    unspecified, multicast or reserved address.
    :param url: url supplied by the client
    :param allowed_hosts: iterable of permitted hostnames (case-insensitive)
    :returns True if the url may be requested, False otherwise
    """
    try:
        parts = urlsplit(url)
        hostname = parts.hostname
        port = parts.port
    except ValueError:
        return False
    if parts.scheme not in ("http", "https") or not hostname:
        return False
    if parts.username is not None or parts.password is not None:
        return False
    allowed = {host.strip().lower() for host in allowed_hosts if host}
    if hostname.lower() not in allowed:
        return False
    try:
        addr_infos = socket.getaddrinfo(
            hostname, port or (443 if parts.scheme == "https" else 80)
        )
    except (socket.gaierror, UnicodeError):
        return False
    for addr_info in addr_infos:
        try:
            ip = ipaddress.ip_address(addr_info[4][0].split("%")[0])
        except ValueError:
            return False
        if ip.version == 6 and ip.ipv4_mapped:
            ip = ip.ipv4_mapped
        if (
            ip.is_link_local
            or ip.is_unspecified
            or ip.is_multicast
            or ip.is_reserved
        ):
            return False
    return True

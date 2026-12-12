import ipaddress
import socket
from base64 import b64encode
from urllib.parse import urlsplit


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


def is_safe_header_value(value):
    """
    True when `value` is a non-empty str made only of printable ASCII
    (0x20-0x7E, plus horizontal tab). Rejects CR, LF and every other control
    character so the value cannot split or inject HTTP headers.
    """
    if not isinstance(value, str) or not value.strip():
        return False
    return all(ch == "\t" or " " <= ch <= "~" for ch in value)


def build_outbound_headers(source_headers, allowed_names):
    """
    Build outbound HTTP headers from an explicit allowlist of header names.
    Only names in `allowed_names` are copied from `source_headers` (a mapping
    keyed by the allowed name); anything else is dropped. Fails closed: returns
    None if an allowlisted header is missing or its value is unsafe.
    :param source_headers: mapping of header name -> untrusted value
    :param allowed_names: iterable of allowed header names
    :returns dict of headers or None
    """
    headers = {}
    for name in allowed_names:
        value = source_headers.get(name)
        if not is_safe_header_value(value):
            return None
        headers[name] = value.strip()
    return headers


def _is_forbidden_address(address):
    """
    True for addresses that must never be an outbound request target:
    link-local (includes cloud metadata 169.254.169.254), unspecified,
    multicast, reserved and the IPv6 equivalents.
    """
    try:
        ip = ipaddress.ip_address(address.split("%", 1)[0])
    except ValueError:
        return True
    if ip.version == 6 and ip.ipv4_mapped is not None:
        ip = ip.ipv4_mapped
    return (
        ip.is_link_local
        or ip.is_loopback
        or ip.is_unspecified
        or ip.is_multicast
        or ip.is_reserved
    )


def is_allowed_outbound_url(url, allowed_netlocs, own_netloc=None, own_path=None):
    """
    Validate an untrusted URL before the server requests it (SSRF guard).

    The URL must be http/https without embedded credentials, and its
    host[:port] must be in `allowed_netlocs`, or equal `own_netloc` with
    exactly the path `own_path` (the application's own endpoint; the host
    must then resolve only to private addresses). Every address the host
    resolves to must also not be loopback, link-local (cloud metadata),
    unspecified, multicast or reserved. Fails closed.
    :param url: untrusted url string
    :param allowed_netlocs: iterable of configured allowed "host" or "host:port"
    :param own_netloc: host[:port] of the current request (optional)
    :param own_path: only path permitted on own_netloc (optional)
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

    netloc = hostname.lower() if port is None else f"{hostname.lower()}:{port}"
    allowed = {item.strip().lower() for item in allowed_netlocs if item.strip()}
    own_ok = bool(
        own_netloc
        and own_path
        and netloc == own_netloc.strip().lower()
        and parts.path == own_path
    )
    explicitly_allowed = netloc in allowed or hostname.lower() in allowed
    if not explicitly_allowed and not own_ok:
        return False

    try:
        infos = socket.getaddrinfo(
            hostname, port or (443 if parts.scheme == "https" else 80)
        )
    except (socket.gaierror, UnicodeError):
        return False
    if not infos:
        return False
    addresses = [info[4][0] for info in infos]
    if any(_is_forbidden_address(address) for address in addresses):
        return False
    if not explicitly_allowed:
        # The own-endpoint exemption is derived from the (client supplied) Host
        # header, so it may only ever point at the internal network.
        return all(
            ipaddress.ip_address(address.split("%", 1)[0]).is_private
            for address in addresses
        )
    return True

import binascii
import ipaddress
import json
import os
import re
import socket
from base64 import b64encode, urlsafe_b64decode, urlsafe_b64encode
from urllib.parse import quote, urlparse, urlunparse


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


_BEARER_PREFIX = "Bearer "
_B64URL_SEGMENT_RE = re.compile(r"[A-Za-z0-9_-]+={0,2}")


def _reserialize_b64url_segment(segment):
    """
    Decode one base64url JWT segment and encode the decoded bytes again.
    :returns the canonical unpadded base64url text, or None if the segment is
        not canonical base64url
    """
    if not _B64URL_SEGMENT_RE.fullmatch(segment):
        return None
    unpadded = segment.rstrip("=")
    try:
        raw = urlsafe_b64decode(unpadded + "=" * (-len(unpadded) % 4))
    except (ValueError, binascii.Error):
        return None
    canonical = urlsafe_b64encode(raw).decode("ascii").rstrip("=")
    # Reject non-canonical encodings so the re-serialized token is identical
    # to the token the identity service signed.
    if canonical != unpadded:
        return None
    return canonical, raw


def _parse_jwt(token):
    """
    Parse a compact JWT into its re-serialized segments.
    :returns "header.payload.signature" built from the decoded parts, or None
    """
    parts = token.split(".")
    if len(parts) != 3:
        return None
    rebuilt = []
    for index, part in enumerate(parts):
        result = _reserialize_b64url_segment(part)
        if result is None:
            return None
        canonical, raw = result
        if index < 2:
            # header and payload must be JSON objects
            try:
                if not isinstance(json.loads(raw.decode("utf-8")), dict):
                    return None
            except (ValueError, UnicodeDecodeError):
                return None
        elif not raw:
            return None
        rebuilt.append(canonical)
    return ".".join(rebuilt)


def get_safe_bearer_header(value):
    """
    Build the Authorization header to send to another service from the
    caller's (already authenticated) Bearer JWT (header injection guard).
    The token is parsed as a compact JWT: every segment is base64url decoded,
    header and payload are checked to be JSON objects, and the value that is
    returned is re-serialized from the decoded bytes. The raw header text is
    never returned, so CR/LF, spaces or any other non-base64url character can
    not reach the outbound header.
    :param value: raw Authorization header value
    :returns "Bearer <jwt>" built from the parsed token, or None if the value
        is not a well formed Bearer JWT
    """
    if not isinstance(value, str) or not value.startswith(_BEARER_PREFIX):
        return None
    token = _parse_jwt(value[len(_BEARER_PREFIX) :])
    if token is None:
        return None
    return _BEARER_PREFIX + token


# Ranges that must never be reachable from a user-supplied outbound URL
# (cloud metadata endpoints, carrier-grade NAT used by some metadata services).
_BLOCKED_NETWORKS = (
    ipaddress.ip_network("169.254.0.0/16"),
    ipaddress.ip_network("100.64.0.0/10"),
    ipaddress.ip_network("fd00:ec2::/32"),
)


def _is_blocked_ip(ip):
    if isinstance(ip, ipaddress.IPv6Address) and ip.ipv4_mapped:
        ip = ip.ipv4_mapped
    if ip.is_link_local or ip.is_multicast or ip.is_unspecified or ip.is_reserved:
        return True
    return any(ip in network for network in _BLOCKED_NETWORKS)


_ALLOWED_SCHEMES = {"http": "http", "https": "https"}

# A single URL path segment accepted from the request: unreserved characters
# only, so quoting it is a no-op and it cannot smuggle separators, encoded
# slashes, credentials or query/fragment delimiters.
_PATH_SEGMENT_RE = re.compile(r"[A-Za-z0-9._~-]+")


def resolve_configured_mechanic_url(url, configured_urls):
    """
    Select the outbound destination from a server-side allowlist (SSRF guard).
    The request value is only used as a lookup key: it must be a plain
    http/https URL without credentials, params, query or fragment, whose path
    consists of unreserved-character segments (no "." / ".." segments; the
    path is URL-encoded before comparing). The value returned is the matching
    entry of ``configured_urls`` (settings), never request-derived text.
    :param url: mechanic_api value taken from the request
    :param configured_urls: iterable of trusted full URLs, e.g.
        "http://localhost:8888/workshop/api/mechanic/receive_report"
    :returns the matching configured URL, or None if the request value does
        not select a configured destination
    """
    if not isinstance(url, str):
        return None
    try:
        parsed = urlparse(url)
        parsed.port  # raises ValueError on a malformed port
    except ValueError:
        return None
    if parsed.scheme not in _ALLOWED_SCHEMES or not parsed.hostname:
        return None
    if parsed.username is not None or parsed.password is not None:
        return None
    if parsed.params or parsed.query or parsed.fragment:
        return None

    path = parsed.path
    encoded_path = ""
    if path:
        if not path.startswith("/"):
            return None
        segments = path[1:].split("/")
        for index, segment in enumerate(segments):
            if segment == "" and index == len(segments) - 1:
                continue
            if segment in (".", "..") or not _PATH_SEGMENT_RE.fullmatch(segment):
                return None
        encoded_path = "/" + "/".join(quote(segment, safe="") for segment in segments)

    # Compare the validated request value with every configured destination and
    # return the configured entry itself: the fetched URL is server-side data.
    requested = f"{parsed.scheme}://{parsed.netloc.lower()}{encoded_path}"
    for configured in configured_urls:
        if configured.lower() == requested.lower():
            return configured
    return None


def resolve_safe_outbound_url(url):
    """
    Validate a user supplied URL and return the URL that may be fetched,
    rebuilt from validated components (SSRF guard). Callers must request the
    returned value, never the raw user input.
    - scheme is mapped through a fixed http/https allowlist
    - if MECHANIC_API_ALLOWED_HOSTS is set, the host in the returned URL is
      the matching entry of that server-side allowlist
    - see is_safe_outbound_url for the full list of checks
    :param url: url taken from the request
    :returns rebuilt url string, or None if the url must not be fetched
    """
    if not is_safe_outbound_url(url):
        return None
    parsed = urlparse(url)
    scheme = _ALLOWED_SCHEMES.get(parsed.scheme)
    hostname = parsed.hostname
    if scheme is None or not hostname:
        return None
    allowed_hosts = [
        host.strip().lower()
        for host in os.environ.get("MECHANIC_API_ALLOWED_HOSTS", "").split(",")
        if host.strip()
    ]
    if allowed_hosts:
        matches = [host for host in allowed_hosts if host == hostname.lower()]
        if not matches:
            return None
        hostname = matches[0]
    if ":" in hostname:
        hostname = f"[{hostname}]"
    netloc = hostname if parsed.port is None else f"{hostname}:{parsed.port}"
    return urlunparse((scheme, netloc, parsed.path, "", parsed.query, ""))


def is_safe_outbound_url(url):
    """
    Validate a user supplied URL before the server fetches it (SSRF guard).
    - only http/https, with a host and without embedded credentials
    - if MECHANIC_API_ALLOWED_HOSTS (comma separated host names) is set, the
      host must be one of them
    - every address the host resolves to must not be link-local / metadata /
      multicast / unspecified / reserved
    :param url: url taken from the request
    :returns True if the url may be fetched, else False
    """
    if not isinstance(url, str):
        return False
    try:
        parsed = urlparse(url)
        hostname = parsed.hostname
        port = parsed.port
    except ValueError:
        return False
    if parsed.scheme not in ("http", "https") or not hostname:
        return False
    if parsed.username is not None or parsed.password is not None:
        return False

    allowed_hosts = [
        host.strip().lower()
        for host in os.environ.get("MECHANIC_API_ALLOWED_HOSTS", "").split(",")
        if host.strip()
    ]
    if allowed_hosts and hostname.lower() not in allowed_hosts:
        return False

    try:
        addr_infos = socket.getaddrinfo(
            hostname, port or (443 if parsed.scheme == "https" else 80)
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
        if _is_blocked_ip(ip):
            return False
    return True

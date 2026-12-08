import ipaddress
import socket
from base64 import b64encode
from urllib.parse import urlsplit


def basic_auth(username, password=""):
    token = b64encode(f"{username}:{password}".encode("utf-8")).decode("ascii")
    return f"Basic {token}"


DEFAULT_OUTBOUND_PORTS = {"http": 80, "https": 443}


def _parse_host_port(value):
    """
    parses 'host' or 'host:port' into (lowercase host, port or None)
    """
    parts = urlsplit("//" + value.strip())
    return (parts.hostname or "").lower(), parts.port


def validate_outbound_url(url, allowed_hosts, required_path_suffix=None):
    """
    validates a user supplied url before the server makes a request to it
    :param url: url supplied by the client
    :param allowed_hosts: iterable of 'host' or 'host:port' entries that are
        permitted destinations; an entry without a port allows any port on
        that host
    :param required_path_suffix: if given, the url path must end with it
    :raises ValueError: when the destination is not permitted
    """
    parts = urlsplit(url)
    if parts.scheme not in DEFAULT_OUTBOUND_PORTS:
        raise ValueError("Only http and https URLs are allowed")
    if parts.username is not None or parts.password is not None:
        raise ValueError("Credentials in URL are not allowed")
    host = (parts.hostname or "").lower()
    if not host:
        raise ValueError("URL has no host")
    try:
        port = parts.port or DEFAULT_OUTBOUND_PORTS[parts.scheme]
    except ValueError:
        raise ValueError("Invalid port in URL")

    permitted = False
    for entry in allowed_hosts:
        if not entry or not entry.strip():
            continue
        allowed_host, allowed_port = _parse_host_port(entry)
        if host != allowed_host:
            continue
        permitted = allowed_port is None or port == allowed_port
        if permitted:
            break
    if not permitted:
        raise ValueError("Destination host is not allowed")

    if required_path_suffix is not None:
        path = parts.path
        if (
            not path.endswith(required_path_suffix)
            or ".." in path.split("/")
            or parts.query
            or parts.fragment
        ):
            raise ValueError("Destination path is not allowed")

    try:
        addresses = {
            info[4][0]
            for info in socket.getaddrinfo(host, port, proto=socket.IPPROTO_TCP)
        }
    except socket.gaierror:
        raise ValueError("Destination host could not be resolved")
    for address in addresses:
        ip = ipaddress.ip_address(address.split("%")[0])
        if ip.is_link_local or ip.is_multicast or ip.is_unspecified:
            raise ValueError("Destination address is not allowed")
    return url

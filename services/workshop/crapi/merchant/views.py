#
# Licensed under the Apache License, Version 2.0 (the “License”);
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#         http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an “AS IS” BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.


"""
contains all the views related to Merchant
"""
import ipaddress
import logging
import re
import socket
from urllib.parse import urlsplit, urlunsplit

import requests
from requests.exceptions import MissingSchema, InvalidURL
from rest_framework import status
from rest_framework.response import Response
from rest_framework.views import APIView
from crapi.mechanic.serializers import (
    ServiceCommentViewSerializer,
    ServiceCommentCreateSerializer,
)
from utils.jwt import jwt_auth_required
from utils import messages
from rest_framework.pagination import LimitOffsetPagination
from utils.logging import log_error
from crapi_site import settings
from crapi.mechanic.models import ServiceRequest, ServiceComment
from .serializers import ContactMechanicSerializer, UserServiceRequestSerializer


logger = logging.getLogger()

_ALLOWED_MECHANIC_API_SCHEMES = ("http", "https")
# Strict "Bearer <token>" shape: a bounded run of RFC 6750 token characters
# (JWT base64url / dot alphabet, plus "@" for email-subject tokens used by the
# test auth mock). No whitespace, CR/LF or other control characters; a request
# whose Authorization header does not match is rejected.
_BEARER_TOKEN_RE = re.compile(r"Bearer (?P<token>[A-Za-z0-9._~+/@=-]{1,4096})")
_ALWAYS_BLOCKED_NETWORKS = (
    ipaddress.ip_network("169.254.0.0/16"),
    ipaddress.ip_network("fe80::/10"),
    ipaddress.ip_network("fd00:ec2::/32"),
    ipaddress.ip_network("100.100.100.200/32"),
)


def _is_blocked_address(address):
    """
    link-local / cloud metadata / unspecified / multicast / reserved targets
    are never reachable from user supplied urls
    """
    if address.version == 6 and address.ipv4_mapped:
        address = address.ipv4_mapped
    if (
        address.is_link_local
        or address.is_unspecified
        or address.is_multicast
        or address.is_reserved
    ):
        return True
    return any(
        address.version == network.version and address in network
        for network in _ALWAYS_BLOCKED_NETWORKS
    )


def _trusted_mechanic_api_host(hostname, request_host):
    """
    Resolves a requested hostname to a server controlled value. The returned
    string is always an entry of settings.MECHANIC_API_ALLOWED_HOSTS or of
    settings.ALLOWED_HOSTS (the hosts this service is served under, which is
    how the host serving the request is matched), never the request value.
    :returns the configured host string, or None if the host is not allowed
    """
    try:
        request_hostname = urlsplit("//" + request_host).hostname
    except ValueError:
        request_hostname = None
    serving_hosts = [
        host
        for host in settings.ALLOWED_HOSTS
        if request_hostname and host.strip("[]").lower() == request_hostname.lower()
    ]
    candidates = list(settings.MECHANIC_API_ALLOWED_HOSTS) + serving_hosts
    for configured in candidates:
        configured = configured.strip().strip("[]")
        if configured and configured != "*" and configured.lower() == hostname.lower():
            return configured
    return None


def build_mechanic_api_url(url, request_host):
    """
    Validates the user supplied mechanic_api url and rebuilds it entirely from
    server controlled parts: the scheme and host come from fixed / configured
    values, the port and path from settings.MECHANIC_API_PORT /
    settings.MECHANIC_API_PATH; nothing but the scheme/host selection is taken
    from the request, and the query is never part of the url. Only http/https
    without embedded credentials is accepted, the host must be allow-listed and
    no resolved address may be link-local / metadata / unspecified / multicast
    / reserved.
    :returns (error message string, None) or (None, safe url string)
    """
    try:
        parsed = urlsplit(url)
        hostname = parsed.hostname
        _ = parsed.port  # raises ValueError for a malformed port
    except (ValueError, AttributeError, TypeError):
        return messages.INVALID_MECHANIC_API, None
    scheme = parsed.scheme.lower()
    if (
        scheme not in _ALLOWED_MECHANIC_API_SCHEMES
        or not hostname
        or parsed.username is not None
        or parsed.password is not None
    ):
        return messages.INVALID_MECHANIC_API, None

    trusted_host = _trusted_mechanic_api_host(hostname, request_host)
    if trusted_host is None:
        return messages.MECHANIC_API_HOST_NOT_ALLOWED, None
    trusted_scheme = _ALLOWED_MECHANIC_API_SCHEMES[
        _ALLOWED_MECHANIC_API_SCHEMES.index(scheme)
    ]

    port = settings.MECHANIC_API_PORT
    try:
        addr_infos = socket.getaddrinfo(
            trusted_host, port or (443 if trusted_scheme == "https" else 80)
        )
    except (socket.gaierror, UnicodeError):
        return messages.INVALID_MECHANIC_API, None
    for addr_info in addr_infos:
        try:
            address = ipaddress.ip_address(addr_info[4][0].split("%")[0])
        except ValueError:
            return messages.INVALID_MECHANIC_API, None
        if _is_blocked_address(address):
            return messages.MECHANIC_API_HOST_NOT_ALLOWED, None

    netloc = f"[{trusted_host}]" if ":" in trusted_host else trusted_host
    if port:
        netloc = f"{netloc}:{int(port)}"
    return None, urlunsplit(
        (trusted_scheme, netloc, settings.MECHANIC_API_PATH, "", "")
    )


class ContactMechanicView(APIView):
    """
    View for contact mechanic feature
    """

    @jwt_auth_required
    def post(self, request, user=None):
        """
        contact_mechanic view to call the mechanic api
        :param request: http request for the view
            method allowed: POST
            http request should be authorised by the jwt token of the user
            mandatory fields: ['mechanic_api']
        :param user: User object of the requesting user
        :returns Response object with
            response_from_mechanic_api and 200 status if no error
            message and corresponding status if error
        """
        request_data = request.data
        serializer = ContactMechanicSerializer(data=request_data)
        if not serializer.is_valid():
            log_error(
                request.path,
                request.data,
                status.HTTP_400_BAD_REQUEST,
                serializer.errors,
            )
            return Response(serializer.errors, status=status.HTTP_400_BAD_REQUEST)

        repeat_request_if_failed = request_data.get("repeat_request_if_failed", False)
        number_of_repeats = request_data.get("number_of_repeats", 1)
        if repeat_request_if_failed and number_of_repeats < 1:
            return Response(
                {"message": messages.MIN_NO_OF_REPEATS_FAILED},
                status=status.HTTP_503_SERVICE_UNAVAILABLE,
            )
        elif repeat_request_if_failed and number_of_repeats > 100:
            return Response(
                {"message": messages.NO_OF_REPEATS_EXCEEDED},
                status=status.HTTP_503_SERVICE_UNAVAILABLE,
            )

        url_error, mechanic_api_url = build_mechanic_api_url(
            request_data["mechanic_api"], request.get_host()
        )
        if url_error:
            log_error(
                request.path, request.data, status.HTTP_400_BAD_REQUEST, url_error
            )
            return Response(
                {"message": url_error}, status=status.HTTP_400_BAD_REQUEST
            )

        if not _BEARER_TOKEN_RE.fullmatch(request.META.get("HTTP_AUTHORIZATION", "")):
            log_error(
                request.path,
                request.data,
                status.HTTP_401_UNAUTHORIZED,
                messages.INVALID_TOKEN,
            )
            return Response(
                {"message": messages.INVALID_TOKEN},
                status=status.HTTP_401_UNAUTHORIZED,
            )

        # The outbound target is the fixed, unauthenticated receive_report
        # endpoint (settings.MECHANIC_API_PATH), so the caller's token is
        # validated above but deliberately never forwarded to the mechanic api.
        repeat_count = 0
        while True:
            logger.info(f"Repeat count: {repeat_count}, mechanic_api: {mechanic_api_url}")
            try:
                mechanic_response = requests.get(
                    mechanic_api_url,
                    params=request_data,
                    verify=settings.OUTBOUND_TLS_VERIFY,
                    allow_redirects=False,
                )
                if mechanic_response.status_code == status.HTTP_200_OK:
                    logger.info(f"Got a valid response at repeat count: {repeat_count}")
                    break
                if not repeat_request_if_failed:
                    break
                if repeat_count == number_of_repeats:
                    break
                repeat_count += 1
            except (MissingSchema, InvalidURL) as e:
                log_error(request.path, request.data, status.HTTP_400_BAD_REQUEST, e)
                return Response({"message": str(e)}, status=status.HTTP_400_BAD_REQUEST)
            except requests.exceptions.ConnectionError as e:
                if not repeat_request_if_failed:
                    return Response(
                        {"message": messages.COULD_NOT_CONNECT},
                        status=status.HTTP_400_BAD_REQUEST,
                    )
                if repeat_count == number_of_repeats:
                    return Response(
                        {"message": messages.COULD_NOT_CONNECT},
                        status=status.HTTP_400_BAD_REQUEST,
                    )
                repeat_count += 1
                continue
        mechanic_response_status = mechanic_response.status_code
        try:
            mechanic_response = mechanic_response.json()
        except ValueError:
            mechanic_response = mechanic_response.text
        return Response(
            {
                "response_from_mechanic_api": mechanic_response,
                "status": mechanic_response_status,
            },
            status=mechanic_response_status,
        )


class UserServiceCommentView(APIView):
    """
    View to add a comment to a service request
    """

    @jwt_auth_required
    def get(self, request, user=None, service_request_id=None):
        """
        get all comments for a service request
        """
        service_request = ServiceRequest.objects.get(id=service_request_id)
        if not service_request:
            return Response(
                {"message": messages.NO_OBJECT_FOUND},
                status=status.HTTP_404_NOT_FOUND,
            )
        if service_request.vehicle.owner.id != user.id:
            return Response(
                {"message": messages.NO_OBJECT_FOUND},
                status=status.HTTP_404_NOT_FOUND,
            )
        comments = ServiceComment.objects.filter(service_request=service_request)
        serializer = ServiceCommentViewSerializer(comments, many=True)
        return Response(serializer.data, status=status.HTTP_200_OK)


class UserServiceRequestsView(APIView, LimitOffsetPagination):
    """
    View to return all the service requests
    """

    def __init__(self):
        super(UserServiceRequestsView, self).__init__()
        self.default_limit = settings.DEFAULT_LIMIT

    def get(self, request, vin: str):
        """
        fetch all service requests assigned to the particular mechanic
        :param request: http request for the view
            method allowed: GET
            http request should be authorised by the jwt token of the mechanic
        :param user: User object of the requesting user
        :returns Response object with
            list of service request object and 200 status if no error
            message and corresponding status if error
        """

        service_requests = ServiceRequest.objects.filter(vehicle__vin=vin).order_by(
            "-created_on"
        )
        paginated = self.paginate_queryset(service_requests, request)
        if paginated is None:
            return Response(
                {"message": messages.NO_OBJECT_FOUND},
                status=status.HTTP_400_BAD_REQUEST,
            )
        serializer = UserServiceRequestSerializer(service_requests, many=True)
        response_data = dict(
            service_requests=serializer.data,
            next_offset=(
                self.offset + self.limit
                if self.offset + self.limit < self.count
                else None
            ),
            previous_offset=(
                self.offset - self.limit if self.offset - self.limit >= 0 else None
            ),
            count=self.get_count(paginated),
        )
        return Response(response_data, status=status.HTTP_200_OK)

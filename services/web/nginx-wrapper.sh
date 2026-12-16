#!/bin/sh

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

# if TLS_ENABLED is true or 1 then use https, otherwise use http
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
    export HTTP_PROTOCOL=https
    export NGINX_TEMPLATE=/etc/nginx/conf.d/default.ssl.conf.template
else
    export HTTP_PROTOCOL=http
    export NGINX_TEMPLATE=/etc/nginx/conf.d/default.conf.template
fi
# The private key is not stored in the image or in git. Use the runtime
# supplied TLS_CERTIFICATE / TLS_KEY (default: /app/certs/server.{crt,key}).
# If they are missing (e.g. TLS disabled) generate an ephemeral self-signed
# pair so the 443 listener can still start.
export TLS_CERTIFICATE="${TLS_CERTIFICATE:-/app/certs/server.crt}"
export TLS_KEY="${TLS_KEY:-/app/certs/server.key}"
if [ ! -f "$TLS_CERTIFICATE" ] || [ ! -f "$TLS_KEY" ]; then
    if [ "$HTTP_PROTOCOL" = "https" ]; then
        echo "WARNING: TLS_CERTIFICATE/TLS_KEY not found, generating an ephemeral self-signed certificate"
    fi
    mkdir -p /tmp/tls
    openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 365 -subj "/CN=localhost" \
        -keyout /tmp/tls/server.key -out /tmp/tls/server.crt 2>/dev/null
    chmod 600 /tmp/tls/server.key
    export TLS_CERTIFICATE=/tmp/tls/server.crt
    export TLS_KEY=/tmp/tls/server.key
fi
envsubst '${HTTP_PROTOCOL} ${TLS_CERTIFICATE} ${TLS_KEY} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
openresty
exec "$@"
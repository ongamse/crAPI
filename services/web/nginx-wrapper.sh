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
# No TLS key material is shipped in the image. Mount a certificate and key at
# /app/certs/server.crt and /app/certs/server.key (for example from a Secret).
# If they are not supplied, generate an ephemeral self-signed pair at start-up.
if [ ! -s /app/certs/server.crt ] || [ ! -s /app/certs/server.key ]; then
    echo "No TLS certificate supplied, generating an ephemeral self-signed certificate"
    mkdir -p /app/certs
    ( umask 077 && openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 365 \
        -keyout /app/certs/server.key -out /app/certs/server.crt \
        -subj "/CN=$(hostname)" -addext "subjectAltName=DNS:$(hostname),DNS:localhost" ) || exit 1
fi
ls -al /app/certs
envsubst '${HTTP_PROTOCOL} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
openresty
exec "$@"
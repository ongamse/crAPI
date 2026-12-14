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

# The TLS private key is never baked into the image. The operator supplies it
# at run time (mounted file / Kubernetes Secret) and points TLS_KEY at it.
# TLS_CERTIFICATE is the public certificate shipped in the image by default.
TLS_CERTIFICATE=${TLS_CERTIFICATE:-/app/certs/server.crt}
TLS_KEY=${TLS_KEY:-/app/certs/server.key}
if [ ! -s "$TLS_KEY" ] || [ ! -s "$TLS_CERTIFICATE" ]; then
    if [ "$HTTP_PROTOCOL" = "https" ]; then
        echo "TLS is ENABLED but no private key was supplied at TLS_KEY=$TLS_KEY" >&2
        exit 1
    fi
    # TLS is disabled: the 443 listener in the nginx template still needs a
    # key pair to start, so generate a throwaway self-signed pair at startup.
    echo "No TLS private key supplied; generating an ephemeral self-signed pair"
    mkdir -p /tmp/tls
    openssl req -x509 -newkey rsa:2048 -nodes -sha256 -days 30 \
        -keyout /tmp/tls/server.key -out /tmp/tls/server.crt -subj "/CN=crapi-web" || exit 1
    chmod 600 /tmp/tls/server.key
    TLS_CERTIFICATE=/tmp/tls/server.crt
    TLS_KEY=/tmp/tls/server.key
fi
export TLS_CERTIFICATE TLS_KEY

ls -al /app/certs
env
envsubst '${HTTP_PROTOCOL} ${TLS_CERTIFICATE} ${TLS_KEY} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
openresty
exec "$@"
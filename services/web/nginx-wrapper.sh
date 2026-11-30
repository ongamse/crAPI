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
# The private key is not shipped in the image. Mount it and set TLS_KEY (and optionally TLS_CERTIFICATE).
export TLS_CERTIFICATE="${TLS_CERTIFICATE:-/app/certs/server.crt}"
export TLS_KEY="${TLS_KEY:-/app/certs/server.key}"
if [ "$HTTP_PROTOCOL" = "https" ] && { [ ! -r "$TLS_KEY" ] || [ ! -r "$TLS_CERTIFICATE" ]; }; then
    echo "TLS is enabled but the certificate/key is not readable. Mount them and set TLS_CERTIFICATE/TLS_KEY, or set TLS_ENABLED=false."
    exit 1
fi
ls -al /app/certs
env
envsubst '${HTTP_PROTOCOL} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE} ${TLS_CERTIFICATE} ${TLS_KEY}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
if [ "$HTTP_PROTOCOL" != "https" ]; then
    # Plain HTTP mode: drop the leading 443 server block, which needs the private key.
    awk 'skip == 0 && $0 == "}" { skip = 1; next } skip == 1 { print }' /etc/nginx/conf.d/default.conf > /etc/nginx/conf.d/default.conf.http
    mv /etc/nginx/conf.d/default.conf.http /etc/nginx/conf.d/default.conf
fi
openresty
exec "$@"
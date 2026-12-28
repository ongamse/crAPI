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

# The TLS private key is not baked into the image. Mount it at runtime and,
# if it is not at the default location, point TLS_KEY at it.
if [ -z "$TLS_KEY" ]; then
    export TLS_KEY=/app/certs/server.key
fi

# if TLS_ENABLED is true or 1 then use https, otherwise use http
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
    export HTTP_PROTOCOL=https
    export NGINX_TEMPLATE=/etc/nginx/conf.d/default.ssl.conf.template
    if [ ! -r "$TLS_KEY" ]; then
        echo "TLS is enabled but the private key '$TLS_KEY' is missing or unreadable. Mount it (set TLS_KEY) or set TLS_ENABLED=false. Exiting."
        exit 1
    fi
else
    export HTTP_PROTOCOL=http
    export NGINX_TEMPLATE=/etc/nginx/conf.d/default.conf.template
fi
ls -al /app/certs
env
if [ -r "$TLS_KEY" ]; then
    envsubst '${HTTP_PROTOCOL} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE} ${TLS_KEY}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
else
    # No private key available (TLS disabled): serve plain HTTP only by dropping
    # the leading "listen 443 ssl" server block, which cannot start without a key.
    envsubst '${HTTP_PROTOCOL} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE} ${TLS_KEY}' < $NGINX_TEMPLATE \
        | awk 'skip == 0 && /^server \{/ && !done { skip = 1 } skip == 1 { if ($0 == "}") { skip = 2; done = 1 } next } { print }' \
        > /etc/nginx/conf.d/default.conf
fi
openresty
exec "$@"

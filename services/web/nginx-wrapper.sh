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

# The TLS private key is not stored in the image or in git. It is provided at
# runtime (mounted file / Secret) and its path is given by TLS_KEY.
if [ -z "$TLS_KEY" ]; then
    export TLS_KEY=/app/certs/server.key
fi

# if TLS_ENABLED is true or 1 then use https, otherwise use http
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
    export HTTP_PROTOCOL=https
    export NGINX_TEMPLATE=/etc/nginx/conf.d/default.ssl.conf.template
    if [ ! -s "$TLS_KEY" ]; then
        echo "TLS is enabled but no private key was found at $TLS_KEY. Provide it at runtime (see TLS_KEY)." >&2
        exit 1
    fi
else
    export HTTP_PROTOCOL=http
    export NGINX_TEMPLATE=/etc/nginx/conf.d/default.conf.template
fi
ls -al /app/certs
env
envsubst '${HTTP_PROTOCOL} ${TLS_KEY} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
if [ "$HTTP_PROTOCOL" = "http" ] && [ ! -s "$TLS_KEY" ]; then
    # TLS disabled and no key provided: drop the first (443 ssl) server block so nginx can start.
    awk 'BEGIN{skip=1} skip&&/^}/{skip=0; next} !skip{print}' /etc/nginx/conf.d/default.conf > /etc/nginx/conf.d/default.conf.tmp \
        && mv /etc/nginx/conf.d/default.conf.tmp /etc/nginx/conf.d/default.conf
fi
openresty
exec "$@"

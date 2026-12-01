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
ls -al /app/certs
env
TLS_KEY_FILE=/app/certs/server.key
TLS_CRT_FILE=/app/certs/server.crt
if [ ! -r "$TLS_KEY_FILE" ] || [ ! -r "$TLS_CRT_FILE" ]; then
    if [ "$HTTP_PROTOCOL" = "https" ]; then
        echo "TLS is enabled but $TLS_CRT_FILE or $TLS_KEY_FILE is not readable. Mount the TLS certificate and key at /app/certs." >&2
        exit 1
    fi
    echo "TLS key material not mounted at /app/certs; HTTPS listener on 443 is disabled."
    NO_TLS_LISTENER=1
fi
envsubst '${HTTP_PROTOCOL} ${COMMUNITY_SERVICE} ${IDENTITY_SERVICE} ${WORKSHOP_SERVICE} ${CHATBOT_SERVICE} ${MAILHOG_WEB_SERVICE}' < $NGINX_TEMPLATE > /etc/nginx/conf.d/default.conf
if [ "$NO_TLS_LISTENER" = "1" ]; then
    # Drop the leading "listen 443 ssl" server block (it ends at the first line that is exactly "}").
    awk 'BEGIN{skip=1} skip&&/^}$/{skip=0;next} !skip{print}' /etc/nginx/conf.d/default.conf > /tmp/default.conf && mv /tmp/default.conf /etc/nginx/conf.d/default.conf
fi
openresty
exec "$@"
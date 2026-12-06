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

if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
  # Same defaults as api/router/routes.go
  if [ "$TLS_CERTIFICATE" = "" ]; then
    TLS_CERTIFICATE=certs/server.crt
  fi
  if [ "$TLS_KEY" = "" ]; then
    TLS_KEY=certs/server.key
  fi
  export TLS_CERTIFICATE TLS_KEY
  if [ ! -s "$TLS_KEY" ]; then
    # No private key is committed to the repo: mount one at $TLS_KEY (with its
    # certificate at $TLS_CERTIFICATE) or let the container generate a throwaway one.
    echo "TLS key not found at $TLS_KEY, generating a self-signed certificate"
    mkdir -p "$(dirname "$TLS_KEY")" "$(dirname "$TLS_CERTIFICATE")"
    (umask 077 && openssl req -x509 -newkey rsa:2048 -keyout "$TLS_KEY" -out "$TLS_CERTIFICATE" -sha256 -days 365 -nodes -subj "/CN=localhost") || exit 1
  fi
fi
exec /app/main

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

# Get script directory
DIR="$( cd "$( dirname "$0" )" >/dev/null 2>&1 && pwd )"

# Outbound HTTPS calls (identity, API gateway) are verified against the system CA bundle.
# When TLS is enabled and no TLS_CA_BUNDLE is given, also trust the deployment's own
# certificate by building a bundle from the system CAs plus that certificate.
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
  if [ "$TLS_CA_BUNDLE" = "" ]; then
    CA_CERT=${TLS_CERTIFICATE:-$DIR/certs/server.crt}
    SYSTEM_CA=$(python3 -c 'import certifi; print(certifi.where())' 2>/dev/null)
    if [ -f "$CA_CERT" ] && [ -f "$SYSTEM_CA" ]; then
      cat "$SYSTEM_CA" "$CA_CERT" > /tmp/ca-bundle.crt
      export TLS_CA_BUNDLE=/tmp/ca-bundle.crt
    fi
  fi
fi

# Load the data
echo "Check Django models"
python3 manage.py migrate

python3 manage.py check &&\
python3 manage.py health_check
if [ $? -ne 0 ]; then
  echo "Django database check failed. Exiting."
  exit 1
fi

echo "Seeding the database"
python3 manage.py seed_database
if [ $? -ne 0 ]; then
  echo "Django database seeding failed. Exiting."
  exit 1
fi

echo "Starting Django server"
if [ "$TLS_ENABLED" = "true" ] || [ "$TLS_ENABLED" = "1" ]; then
  echo "TLS is ENABLED"
  # if $TLS_CERTIFICATE and $TLS_KEY are not set, use the default ones
  if [ "$TLS_CERTIFICATE" = "" ]; then
    TLS_CERTIFICATE=$DIR/certs/server.crt
  fi
  if [ "$TLS_KEY" = "" ]; then
    TLS_KEY=$DIR/certs/server.key
  fi
  if [ ! -f "$TLS_KEY" ]; then
    echo "TLS private key not found at $TLS_KEY. Mount it (or run services/gencert.sh) and set TLS_KEY, or disable TLS." >&2
    exit 1
  fi
  echo "TLS_CERTIFICATE: $TLS_CERTIFICATE"
  echo "TLS_KEY: $TLS_KEY"
  # python3 manage.py runserver_plus --cert-file $TLS_CERTIFICATE --key-file $TLS_KEY --noreload 0.0.0.0:${SERVER_PORT}
  gunicorn --workers=1 --threads=20  --timeout 60 --bind 0.0.0.0:${SERVER_PORT} --certfile $TLS_CERTIFICATE --keyfile $TLS_KEY --log-level=debug crapi_site.wsgi
else
  echo "TLS is DISABLED"
  # python3 manage.py runserver 0.0.0.0:${SERVER_PORT} --noreload
  gunicorn --workers=1 --threads=20  --timeout 60 --bind 0.0.0.0:${SERVER_PORT} --log-level=debug crapi_site.wsgi
fi

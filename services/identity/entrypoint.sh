#!/bin/sh
set -e

# The signing key is never baked into the image. Mount a JWKS file at
# /app/keys/jwks.json (or set JWKS to its base64 form); otherwise the service
# generates an ephemeral key at startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
else
  echo "No JWKS key file mounted, using JWKS env or an ephemeral generated key."
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson="${JWKS:-}"

exec "$@"

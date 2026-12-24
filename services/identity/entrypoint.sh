#!/bin/sh
set -e

# The signing key is never baked into the image. Provide it at runtime by mounting a
# jwks.json at /app/keys/jwks.json (or exporting JWKS as base64). If none is supplied the
# identity service generates an ephemeral RSA key at startup.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -n "${JWKS:-}" ]; then
  echo "Using JWKS from environment."
else
  echo "No JWKS key supplied, an ephemeral signing key will be generated."
  JWKS=""
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson="$JWKS"

exec "$@"

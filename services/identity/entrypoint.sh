#!/bin/sh
set -e

# The JWT signing key (JWKS with private components) is never stored in git or
# baked into the image. Supply it either as a mounted file (/app/keys/jwks.json)
# or as a base64 encoded JWKS in the JWKS environment variable.
if [ -f /app/keys/jwks.json ]; then
  echo "Loading JWKS key file /app/keys/jwks.json"
  JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
elif [ -n "${JWKS:-}" ]; then
  echo "Loading JWKS from the JWKS environment variable."
else
  echo "No JWKS key provided. Mount a jwks.json at /app/keys/jwks.json or set JWKS." >&2
  exit 1
fi
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"

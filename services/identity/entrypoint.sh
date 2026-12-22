#!/bin/sh
set -e

# The RSA signing key (JWKS with private parameters) is not baked into the image.
# Mount it at /app/keys/jwks.json (or set JWKS_FILE to another mounted path).
JWKS_FILE="${JWKS_FILE:-/app/keys/jwks.json}"
if [ ! -f "$JWKS_FILE" ]; then
  echo "JWKS key file $JWKS_FILE not found. Mount your own jwks.json (see docs/setup.md)." >&2
  exit 1
fi
echo "Loading JWKS key file $JWKS_FILE"
JWKS=$(openssl base64 -in "$JWKS_FILE" -A)
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"

#!/bin/sh
set -e

# The JWKS signing key (RSA private key) is never stored in git or baked into the image.
# The operator must mount it at /app/keys/jwks.json.
if [ ! -f /app/keys/jwks.json ]; then
  echo "ERROR: JWKS key file /app/keys/jwks.json not found. Mount an operator-generated JWKS (RS256) file there." >&2
  exit 1
fi
echo "Loading JWKS key file /app/keys/jwks.json"
JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"

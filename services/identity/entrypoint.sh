#!/bin/sh
set -e

# The RSA signing key (JWKS) is never baked into the image. The operator must mount it at run time
# (generate one with services/gen_jwks.py).
if [ ! -f /app/keys/jwks.json ]; then
  echo "ERROR: /app/keys/jwks.json not found. Mount a private JWKS file there (see docs/setup.md)." >&2
  exit 1
fi
echo "Loading JWKS key file /app/keys/jwks.json"
JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"

#!/bin/sh
set -e

if [ ! -f /app/keys/jwks.json ]; then
  echo "ERROR: JWKS key file /app/keys/jwks.json not found. Mount a jwks.json containing an RS256 RSA key at /app/keys." >&2
  exit 1
fi
echo "Loading JWKS key file /app/keys/jwks.json"
JWKS=$(openssl base64 -in /app/keys/jwks.json -A)
java -jar /app/identity-service-1.0-SNAPSHOT.jar --app.jwksJson=$JWKS

exec "$@"
